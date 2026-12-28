"""Exercise the Spring-owned session with Chromium and real Keycloak."""
import shutil
import time
from pathlib import Path

from playwright.sync_api import Error, sync_playwright

ROOT = "http://localhost:8090/auth/"
PASSWORD = Path(__file__).resolve().parents[1] / ".secrets/keycloak-test-password"


def check(ok, label):
    if not ok:
        raise RuntimeError(label)


def cookie(context):
    return next(c for c in context.cookies(ROOT) if c["name"] == "__Host-SalaFlow")


def login(context):
    page = context.new_page()
    page.set_default_timeout(8000)
    page.goto(ROOT)
    page.locator("a").click()
    page.locator("#username").wait_for()
    check(page.url.startswith("http://127.0.0.1:8180/realms/salaflow-local/"), "issuer")
    before = cookie(context)
    page.fill("#username", "sf030-check")
    page.fill("#password", PASSWORD.read_text().strip())
    page.click("#kc-login")
    page.wait_for_url(ROOT)
    page.locator("button").wait_for()
    after = cookie(context)
    check(before["value"] != after["value"], "session fixation")
    check(after["secure"] and after["httpOnly"] and after["sameSite"] == "Lax"
          and after["path"] == "/" and after["domain"] == "localhost", "cookie flags")
    check(page.evaluate("!document.cookie && !localStorage.length && !sessionStorage.length"),
          "script-visible credentials")
    check("eyJ" not in page.content(), "token in HTML")
    return page, before, after


def replay(browser, old):
    isolated = browser.new_context()
    isolated.add_cookies([old])
    page = isolated.new_page()
    page.goto(ROOT)
    check(page.locator("a").count() == 1, "old session accepted")
    isolated.close()


def verify(browser):
    idle = browser.new_context()
    idle_page, _, expired = login(idle)
    started = time.monotonic()
    context = browser.new_context(viewport={"width": 360, "height": 740})
    page, before, after = login(context)
    replay(browser, before)
    check(page.evaluate("document.documentElement.scrollWidth <= innerWidth"), "overflow")
    print("PASS session rotation, cookie attributes, storage and pre-login replay")
    for body in ("", "_csrf=invalid"):
        status = page.evaluate("""async body => (await fetch('/auth/logout', {
            method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body
        })).status""", body)
        check(status == 403, f"CSRF denial {status}")
    page.reload()
    check(page.locator("button").count() == 1, "session lost after CSRF denial")
    print("PASS missing and incorrect CSRF rejected")
    time.sleep(22)
    check(page.evaluate("""async () => (await Promise.all([fetch('/auth/'),fetch('/auth/')]
        .map(async r => (await (await r).text()).includes('<button')))).every(Boolean)"""),
          "concurrent refresh")
    print("PASS session survived concurrent requests after access expiry")
    page.locator("button").click()
    page.locator("a").wait_for()
    check(page.url == ROOT and not context.cookies(ROOT), "logout incomplete")
    replay(browser, after)
    page.locator("a").click()
    page.locator("#username").wait_for()
    print("PASS CSRF logout, cookie deletion, replay denial and SSO termination")
    time.sleep(max(0, started + 65 - time.monotonic()))
    idle_page.reload()
    check(idle_page.locator("a").count() == 1, "run with --server.servlet.session.timeout=1m")
    replay(browser, expired)
    print("PASS idle session expired")


with sync_playwright() as playwright:
    chromium = playwright.chromium.launch(executable_path=shutil.which("chromium"))
    try:
        verify(chromium)
    except Error:
        # Playwright diagnostics may contain authorization codes.
        raise SystemExit("Browser verification failed. Check local services and redirects.") from None
    finally:
        chromium.close()
