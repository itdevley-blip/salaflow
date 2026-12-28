#!/usr/bin/env python3
"""Exercise only the disposable SF-030 realm and local backend. Never log OAuth data."""

import base64
import hashlib
import json
import secrets
import shutil
import sys
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
from urllib.parse import parse_qs, urlencode, urlsplit
from urllib.request import HTTPRedirectHandler, ProxyHandler, Request, build_opener
from urllib.error import HTTPError

import jwt
from playwright.sync_api import sync_playwright

ISSUER = "http://127.0.0.1:8180/realms/salaflow-local"
OIDC = ISSUER + "/protocol/openid-connect"
CLIENT = "salaflow-check"
CALLBACK = "http://127.0.0.1:8181/callback"
SIGNED_OUT = "http://127.0.0.1:8181/signed-out"
API = "http://127.0.0.1:8090/api/auth/status"
PASSWORD = Path(__file__).resolve().parents[1] / ".secrets/keycloak-test-password"


class Callback(BaseHTTPRequestHandler):
    def do_GET(self):
        self.send_response(200 if urlsplit(self.path).path in ("/callback", "/signed-out") else 404)
        self.send_header("Cache-Control", "no-store")
        self.send_header("Referrer-Policy", "no-referrer")
        self.end_headers()

    def log_message(self, *args):
        # Callback URLs contain single-use authorization codes.
        pass


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


http = build_opener(ProxyHandler({}), NoRedirect())


def check(condition, message):
    if not condition:
        raise SystemExit("FAIL: " + message)


def request(url, *, form=None, bearer=None, expected=200):
    body = urlencode(form).encode() if form else None
    headers = {"Authorization": "Bearer " + bearer} if bearer else {}
    try:
        response = http.open(Request(url, body, headers), timeout=10)
    except HTTPError as error:
        response = error
    with response:
        check(response.status == expected, f"{urlsplit(url).path} HTTP {response.status}, expected {expected}")
        payload = response.read()
        if url == API:
            check("Set-Cookie" not in response.headers, "API created a session")
            check(not bearer or bearer.encode() not in payload, "API echoed a token")
            if expected == 401:
                check(not payload and response.headers.get("WWW-Authenticate") == "Bearer", "unsafe denial")
            else:
                check(json.loads(payload) == {"authenticated": True}, "unexpected identity data")
            return
        return json.loads(payload) if payload else None


def authorize(page, *, silent=False, bad_password=False):
    state, nonce, verifier = (secrets.token_urlsafe(48) for _ in range(3))
    challenge = base64.urlsafe_b64encode(hashlib.sha256(verifier.encode()).digest()).rstrip(b"=").decode()
    params = dict(client_id=CLIENT, redirect_uri=CALLBACK, response_type="code", scope="openid",
                  state=state, nonce=nonce, code_challenge=challenge, code_challenge_method="S256")
    if silent:
        params["prompt"] = "none"
    page.goto(OIDC + "/auth?" + urlencode(params))
    if not silent:
        check(page.url.startswith(ISSUER + "/"), "unexpected login origin")
        if bad_password:
            page.fill("#username", "sf030-check")
            page.fill("#password", secrets.token_urlsafe(32))
            page.click("#kc-login")
            page.get_by_text("Invalid username or password.", exact=True).wait_for()
            print("PASS wrong password rejected")
        page.fill("#username", "sf030-check")
        page.fill("#password", PASSWORD.read_text().strip())
        page.click("#kc-login")
    page.wait_for_url(CALLBACK + "?**")
    result = parse_qs(urlsplit(page.url).query)
    check(result.get("state") == [state], "OAuth state mismatch")
    if silent:
        check(result.get("error") == ["login_required"] and "code" not in result, "SSO still active")
        return
    tokens = request(OIDC + "/token", form=dict(grant_type="authorization_code", client_id=CLIENT,
                     code=result["code"][0], redirect_uri=CALLBACK, code_verifier=verifier))
    key_set = jwt.PyJWKSet.from_dict(request(OIDC + "/certs"))
    kid = jwt.get_unverified_header(tokens["id_token"])["kid"]
    identity = jwt.decode(tokens["id_token"], key_set[kid].key, algorithms=["RS256"],
                          issuer=ISSUER, audience=CLIENT, options={"require": ["exp", "iat", "sub"]})
    check(identity.get("nonce") == nonce, "OIDC nonce mismatch")
    return tokens


def refresh(tokens, expected=200):
    return request(OIDC + "/token", expected=expected, form=dict(
        grant_type="refresh_token", client_id=CLIENT, refresh_token=tokens["refresh_token"]))


def logout(page):
    state = secrets.token_urlsafe(32)
    page.goto(OIDC + "/logout?" + urlencode(dict(client_id=CLIENT, post_logout_redirect_uri=SIGNED_OUT, state=state)))
    page.click("#kc-logout")
    page.wait_for_url(SIGNED_OUT + "?**")
    check(parse_qs(urlsplit(page.url).query).get("state") == [state], "logout state mismatch")
    authorize(page, silent=True)


def verify(page):
    request(API, expected=401)
    request(API, bearer="invalid", expected=401)
    print("PASS missing and malformed tokens denied")
    tokens = authorize(page, bad_password=True)
    access = tokens["access_token"]
    request(API, bearer=access)
    request(API, bearer=tokens["id_token"], expected=401)
    request(API, bearer=tokens["refresh_token"], expected=401)
    prefix, signature = access.rsplit(".", 1)
    changed = ("A" if signature[0] != "A" else "B") + signature[1:]
    request(API, bearer=prefix + "." + changed, expected=401)
    print("PASS code + PKCE login, ID token nonce, active access, wrong token types and bad signature")

    check(0 < tokens["expires_in"] <= 20, "unexpected local access lifetime")
    time.sleep(tokens["expires_in"] + 1)
    request(API, bearer=access, expected=401)
    renewed_at = time.monotonic()
    renewed = refresh(tokens)
    check(renewed["refresh_token"] != tokens["refresh_token"], "refresh token was not rotated")
    request(API, bearer=renewed["access_token"])
    print("PASS real expiry, refresh rotation and renewed access")

    logout(page)
    request(API, bearer=renewed["access_token"], expected=401)
    check(time.monotonic() - renewed_at < renewed["expires_in"] - 1, "logout test ran past token expiry")
    check(refresh(renewed, 400).get("error") == "invalid_grant", "refresh after logout")
    print("PASS browser logout, silent sign-in denied, access and refresh denied")

    issued_at = time.monotonic()
    fresh = authorize(page)
    request(API, bearer=fresh["access_token"])
    request(OIDC + "/revoke", form=dict(client_id=CLIENT, token=fresh["refresh_token"],
                                         token_type_hint="refresh_token"))
    check(refresh(fresh, 400).get("error") == "invalid_grant", "refresh after revocation")
    request(API, bearer=fresh["access_token"], expected=401)
    check(time.monotonic() - issued_at < fresh["expires_in"] - 1, "revocation test ran past token expiry")
    print("PASS explicit revocation denied refresh and access")


def main():
    with ThreadingHTTPServer(("127.0.0.1", 8181), Callback) as server, sync_playwright() as playwright:
        Thread(target=server.serve_forever, daemon=True).start()
        browser = playwright.chromium.launch(executable_path=shutil.which("chromium"))
        try:
            page = browser.new_page(locale="en-US")
            page.set_default_timeout(10000)
            verify(page)

            # Reuse can invalidate a session, so check it separately from logout.
            separate = browser.new_page(locale="en-US")
            original = authorize(separate)
            rotated = refresh(original)
            request(API, bearer=rotated["access_token"])
            check(refresh(original, 400).get("error") == "invalid_grant", "old refresh was accepted")
            print("PASS rotated refresh token cannot be reused")
        finally:
            browser.close()
            server.shutdown()


if __name__ == "__main__":
    # Playwright exceptions can embed callback URLs containing authorization codes.
    def safe_error(kind, error, traceback):
        line = traceback.tb_lineno
        while traceback:
            if traceback.tb_frame.f_code.co_filename == __file__:
                line = traceback.tb_lineno
            traceback = traceback.tb_next
        print(f"FAIL: {kind.__name__} at line {line}. Check the local services.", file=sys.stderr)
    sys.excepthook = safe_error
    main()
