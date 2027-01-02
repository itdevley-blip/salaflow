"""Local end-to-end checks with real Keycloak, Spring and disposable PostgreSQL."""
import runpy
import shutil
import sys
import time
import traceback
from pathlib import Path
from tempfile import TemporaryDirectory
from uuid import UUID

from playwright.sync_api import Error, expect, sync_playwright

ROOT = Path(__file__).resolve().parents[1]
ACCESS = runpy.run_path(str(ROOT / "scripts/verify-school-access.py"))
ORIGIN = "http://localhost:3000"
ME = ORIGIN + "/api/me"
APP = ORIGIN + "/app"
A, B = (str(UUID(int=n)) for n in (1, 2))


def check(condition, message):
    if not condition:
        raise SystemExit(message)


def metadata(response, expected):
    check(response.status == expected, f"Expected HTTP {expected}, received {response.status}")
    cache = response.headers.get("cache-control", "")
    check("private" in cache and "no-store" in cache, "Context must not be cached")


def login(page):
    page.goto(APP)
    page.get_by_role("link", name="ចូលប្រើ").click()
    page.locator("#username").wait_for()
    check(page.url.startswith(ACCESS["LOGIN"]["ISSUER"] + "/"), "Unexpected login origin")
    page.fill("#username", "sf030-check")
    page.fill("#password", ACCESS["LOGIN"]["PASSWORD"].read_text().strip())
    page.click("#kc-login")
    page.wait_for_url(APP)
    page.locator("header").wait_for()
    check(page.evaluate("!document.cookie && !localStorage.length && !sessionStorage.length"),
          "Script-visible credentials")
    check(any(c["name"] == "__Host-SalaFlow" and c["secure"] and c["httpOnly"]
              and c["sameSite"] == "Lax" for c in page.context.cookies(APP)), "Session cookie")


def verify(browser):
    setup = browser.new_page()
    actor = ACCESS["test_subject"](setup)
    setup.close()
    # A separate browser context must expire without activity in the other tabs keeping it alive.
    idle = browser.new_context().new_page()
    login(idle)
    idle_since = time.monotonic()
    sql = ACCESS["sql"]
    page = browser.new_context().new_page()
    page.set_default_timeout(12000)
    api = page.request
    metadata(api.get(ME), 401)
    login(page)
    expect(page.get_by_role("heading", level=1)).to_have_text("គ្មានសមាជិកភាពសាលា")
    response = api.get(ME)
    metadata(response, 200)
    user = response.json()
    check(set(user) == {"id", "label", "schools", "csrf", "idleSeconds"}
          and user["schools"] == [] and actor not in response.text(), "Directory scope")
    sql((ROOT / "scripts/check-school-isolation.sql").read_text(), actor)
    page.get_by_role("button", name="ផ្ទៀងផ្ទាត់សិទ្ធិឡើងវិញ").click()
    page.get_by_role("link", name="វត្តមាន", exact=True).wait_for()
    page.get_by_role("combobox", name="ភាសា").select_option("en")
    school = page.get_by_role("combobox", name="Current school")
    expect(school).to_have_value(A)
    print("PASS same-origin login, protected directory, no membership and two active schools")

    def context(school_id, status=200):
        response = api.get(f"{ORIGIN}/api/schools/{school_id}/context")
        metadata(response, status)
        data = response.json()
        if status == 404:
            check(set(data) == {"code", "correlationId"} and data["code"] == "NOT_FOUND",
                  "School denial leaked details")
            return
        check(set(data) == {"accountId", "school", "capabilities"}
              and data["accountId"] == user["id"] and data["school"]["id"] == school_id,
              "Unexpected school context")
        return set(data["capabilities"])

    check(context(A) == {"attendance", "reports"} and context(B) == {"reports"}, "Grant mapping")
    context(str(UUID(int=3)), 404)
    context("invalid", 404)
    tab = page.context.new_page()
    tab.goto(APP)
    expect(tab.locator("main")).to_contain_text("សាលាឈូក")
    page.bring_to_front()
    school.select_option(B)
    expect(page.locator("main")).to_contain_text("Sunrise School")
    expect(page.get_by_role("navigation").get_by_role("link", name="Attendance")).to_have_count(0)
    expect(tab.locator("main")).to_contain_text("សាលាឈូក")
    sql("UPDATE school_access.permission SET role_name='ADMIN' WHERE subject=:'actor' "
        "AND action='READ_OWN';", actor)
    check(not context(B), "Invalid role produced a grant")
    page.get_by_role("button", name="Refresh access").click()
    expect(page.get_by_role("heading", level=1)).to_have_text("Access unavailable")
    sql(f"UPDATE school_access.membership SET active=false WHERE subject=:'actor' AND school_id='{B}';", actor)
    context(B, 404)
    page.get_by_role("button", name="Refresh access").click()
    expect(school.locator("option[value='" + B + "']")).to_have_count(0)
    expect(page.locator("main")).not_to_contain_text("Sunrise School")
    school.select_option(A)
    expect(page.locator("main")).to_contain_text("Lotus School")
    expect(school).to_be_disabled()
    print("PASS separate tabs, overlapping targets, active role change, membership revocation and non-disclosure")
    for fields in [{}, {"_csrf": "incorrect"}]:
        check(api.post(ORIGIN + "/auth/logout", form=fields).status == 403, "CSRF denial")
    time.sleep(22)
    page.get_by_role("button", name="Refresh access").click()
    expect(page.get_by_role("link", name="Attendance", exact=True)).to_be_visible()
    check(context(A) == {"attendance", "reports"}, "Renewal failed")
    page.get_by_role("button", name="Account").click()
    page.get_by_role("button", name="Sign out").click()
    expect(page.get_by_role("link", name="Sign in")).to_be_visible()
    expect(tab.get_by_role("link", name="ចូលប្រើ")).to_be_visible()
    metadata(api.get(ME), 401)
    check(not page.context.cookies(APP), "Session cookie retained")
    print("PASS token renewal, invalid CSRF denial, sign-out, cross-tab clearance and session invalidation")
    time.sleep(max(0, idle_since + 65 - time.monotonic()))
    expect(idle.get_by_role("link", name="ចូលប្រើ")).to_be_visible()
    expect(idle.locator("header")).to_have_count(0)
    metadata(idle.request.get(ME), 401)
    print("PASS idle dashboard cleared and expired session refused by Spring")


if __name__ == "__main__":
    try:
        with TemporaryDirectory() as directory, ACCESS["server"](Path(directory), dashboard=True), sync_playwright() as p:
            browser = p.chromium.launch(executable_path=shutil.which("chromium"))
            try:
                verify(browser)
            finally:
                browser.close()
    except Error as error:
        # Keep callback URLs, tokens and page contents out of diagnostics.
        frame = [f for f in traceback.extract_tb(error.__traceback__) if f.filename == __file__][-1]
        sys.exit(f"Browser verification failed at line {frame.lineno}. Details suppressed.")
    finally:
        ACCESS["compose"]("down", "--volumes")
