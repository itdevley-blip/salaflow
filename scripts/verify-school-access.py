"""Run against the local test realm and a fresh, disposable Compose project only."""
import os
import runpy
import secrets
import shutil
import socket
import subprocess
import sys
import time
from contextlib import contextmanager
from pathlib import Path
from tempfile import TemporaryDirectory
from threading import Thread
from urllib.error import URLError
from urllib.request import urlopen
from uuid import UUID

from playwright.sync_api import Error, sync_playwright

ROOT = Path(__file__).resolve().parents[1]
LOGIN = runpy.run_path(str(ROOT / "scripts/verify-keycloak.py"))
APP = "http://localhost:8090/auth/"
PROJECT = "salaflow-check-" + secrets.token_hex(12)


def compose(*args, stdin=None):
    return subprocess.run(
        ["docker", "compose", "-p", PROJECT, *args], cwd=ROOT, check=True, input=stdin,
        text=True, stdout=subprocess.PIPE, env={**os.environ, "SALAFLOW_POSTGRES_PORT": "0"}
    ).stdout.strip()


def sql(statement, actor=None):
    args = ["-v", f"actor={UUID(actor)}"] if actor else []
    compose("exec", "-T", "postgres", "sh", "-ec", """
        export PGPASSWORD="$(cat "$POSTGRES_PASSWORD_FILE")"
        exec psql -X -w -h 127.0.0.1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -v ON_ERROR_STOP=1 "$@"
    """, "sh", *args, stdin=statement)


@contextmanager
def server(tmp, *, dashboard=False):
    with socket.socket() as port_check:
        port_check.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        port_check.bind(("127.0.0.1", 8090))
    compose("up", "-d", "--wait", "--wait-timeout", "90", "postgres")
    host, port = compose("port", "postgres", "5432").split(":")
    if host != "127.0.0.1" or not port.isdigit():
        raise SystemExit("Expected loopback PostgreSQL")
    sql("CREATE TABLE sf020_probe (marker integer PRIMARY KEY); INSERT INTO sf020_probe VALUES (1);")
    sql((ROOT / "backend/db/local/V001__school_access.sql").read_text())
    sql("DO $$ BEGIN ASSERT (SELECT count(*) FROM sf020_probe WHERE marker=1)=1; END $$;")
    password = secrets.token_hex(32)
    secret = tmp / "password"
    secret.write_text(password)
    secret.chmod(0o600)
    # psql encrypts the password before sending it. Never put it in process arguments.
    sql("\\password sf_access\n" + password + "\n" + password + "\n")
    jar, = (ROOT / "backend/target").glob("salaflow-backend-*.jar")
    profiles = "keycloak-local,school-local" + (",dashboard-local" if dashboard else "")
    with (tmp / "server.log").open("w") as log:
        process = subprocess.Popen(
            ["java", "-jar", str(jar), f"--spring.profiles.active={profiles}",
             "--server.servlet.session.timeout=1m"],
            cwd=ROOT / "backend", stdout=log, stderr=log,
            env={**os.environ, "SF_DB_PORT": port, "SF_DB_PASSWORD_FILE": str(secret)}
        )
        try:
            for _ in range(90):
                if process.poll() is not None:
                    raise SystemExit("Backend exited. Check Keycloak and port 8090.")
                try:
                    with urlopen("http://127.0.0.1:8090/actuator/health", timeout=2) as health:
                        if health.status == 200:
                            break
                except URLError:
                    pass
                time.sleep(1)
            else:
                raise SystemExit("Backend did not become ready")
            yield
        finally:
            process.terminate()
            process.wait(timeout=30)


def test_subject(page):
    with LOGIN["ThreadingHTTPServer"](("127.0.0.1", 8181), LOGIN["Callback"]) as callback:
        Thread(target=callback.serve_forever, daemon=True).start()
        try:
            tokens = LOGIN["authorize"](page)
            actor = LOGIN["request"](LOGIN["OIDC"] + "/userinfo", bearer=tokens["access_token"])["sub"]
        finally:
            callback.shutdown()
    return actor


def verify(page):
    def probe(path, expected):
        response = page.request.get(APP + "access/" + path, max_redirects=0)
        if response.status != expected:
            raise SystemExit(f"FAIL {path}: expected {expected}, received {response.status}")
        if expected == 404:
            body = response.json()
            if set(body) != {"code", "correlationId"} or body["code"] != "NOT_FOUND":
                raise SystemExit("Denial leaked details")
            UUID(body["correlationId"])
        if expected == 204 and response.body():
            raise SystemExit("Unexpected data in decision")

    def school(tenant, action, target, expected):
        probe(f"{UUID(int=tenant)}/{action}/{UUID(int=target)}", expected)

    probe("provision", 401)
    actor = test_subject(page)
    page.goto(APP + "login/keycloak")
    page.wait_for_url(APP)
    page.locator("button").wait_for()
    probe("provision", 404)
    sql("INSERT INTO school_access.provisioner VALUES (:'actor', true);", actor)
    probe("provision", 204)
    school(1, "READ_LINKED", 34, 404)
    sql((ROOT / "scripts/check-school-isolation.sql").read_text(), actor)
    print("PASS PostgreSQL RLS, missing context, commit/rollback reuse, writes and tenant foreign keys")
    school(1, "RECORD_ATTENDANCE", 30, 204)
    school(1, "RECORD_ATTENDANCE", 31, 404)
    school(1, "RECORD_MARK", 33, 204)
    school(1, "RECORD_MARK", 32, 404)
    school(1, "RECORD_MARK", 30, 404)
    school(1, "MANAGE_SETTINGS", 50, 204)
    school(1, "MANAGE_STAFF", 51, 404)
    sql("INSERT INTO school_access.permission VALUES "
        "('00000000-0000-0000-0000-000000000001', :'actor', 'ADMIN', 'MANAGE_STAFF');", actor)
    school(1, "MANAGE_STAFF", 51, 204)
    school(1, "REVIEW_OUTCOMES", 52, 204)
    school(1, "REVIEW_ATTENDANCE", 53, 404)
    school(1, "READ_LINKED", 34, 204)
    school(1, "READ_LINKED", 35, 404)
    school(1, "READ_LINKED", 36, 404)
    school(2, "READ_OWN", 40, 204)
    school(2, "READ_OWN", 41, 404)
    school(2, "READ_OWN", 42, 404)
    print("PASS six roles, missing/wrong grants, assignment, eligibility, ownership and separate releases")
    school(2, "RECORD_ATTENDANCE", 30, 404)
    school(1, "READ_OWN", 40, 404)
    school(1, "RECORD_ATTENDANCE", 40, 404)
    school(3, "RECORD_ATTENDANCE", 30, 404)
    school(1, "UNKNOWN", 30, 400)
    probe("invalid/READ_OWN/invalid", 400)
    school(1, "RECORD_ATTENDANCE", 30, 204)
    sql("UPDATE school_access.guardian_link SET active=false WHERE subject=:'actor';", actor)
    school(1, "READ_LINKED", 34, 404)
    sql("DELETE FROM school_access.permission WHERE subject=:'actor' AND action='MANAGE_SETTINGS';", actor)
    school(1, "MANAGE_SETTINGS", 50, 404)
    sql("UPDATE school_access.membership SET active=false WHERE subject=:'actor' "
        "AND school_id='00000000-0000-0000-0000-000000000001';", actor)
    school(1, "RECORD_ATTENDANCE", 30, 404)
    school(2, "READ_OWN", 40, 204)
    probe("provision", 204)
    sql("UPDATE school_access.provisioner SET enabled=false WHERE subject=:'actor';", actor)
    probe("provision", 404)
    page.locator("button").click()
    page.wait_for_url(APP)
    probe("provision", 401)
    print("PASS school switches, revoked link/grant/membership in the same session and logout")


if __name__ == "__main__":
    try:
        with TemporaryDirectory() as directory, server(Path(directory)), sync_playwright() as playwright:
            browser = playwright.chromium.launch(executable_path=shutil.which("chromium"))
            try:
                verify(browser.new_page(locale="en-US"))
            finally:
                browser.close()
    except Error:
        sys.exit("Browser check failed. Check local services. Callback URLs suppressed.")
    finally:
        compose("down", "--volumes")
