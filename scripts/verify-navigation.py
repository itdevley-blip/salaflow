"""Exercise the synthetic SF-050B shell on a local production build."""
import argparse
import shutil
from pathlib import Path

from playwright.sync_api import expect, sync_playwright

AXE = Path(__file__).resolve().parents[1] / "frontend/node_modules/axe-core/axe.min.js"


def check(ok, label):
    if not ok:
        raise RuntimeError(label)


def scan(page, label):
    issues = page.evaluate("""async () => (await axe.run()).violations.map(
        v => [v.id, v.nodes.map(n => n.target)])""")
    check(not issues, f"{label}: {issues}")


def check_accessibility_tree(page, language, school):
    session = page.context.new_cdp_session(page)
    session.send("Accessibility.enable")
    nodes = session.send("Accessibility.getFullAXTree")["nodes"]
    session.detach()
    choices = [
        (node["name"]["value"], node["value"]["value"])
        for node in nodes
        if not node["ignored"] and node["role"]["value"] == "combobox"
    ]
    check(sorted(choices) == sorted([language, school]), f"Unexpected accessible choices: {choices}")
    visible = [node["role"]["value"] for node in nodes if not node["ignored"]]
    check(visible.count("navigation") == 1, "Expected one navigation landmark")
    if "dialog" in visible:
        check("main" not in visible, "The modal exposed background content")


def capture(page, directory, name, full=True):
    if directory:
        page.screenshot(path=directory / f"{name}.png", full_page=full)


def fit(page, width):
    page.set_viewport_size({"width": width, "height": 844})
    for scale in ["200%", "100%"]:
        page.evaluate("size => document.documentElement.style.fontSize = size", scale)
        check(page.evaluate("document.documentElement.scrollWidth") <= width,
              f"Horizontal overflow at {width}px, font size {scale}")


def desktop(page, url, output):
    fit(page, 1440)
    nav = page.get_by_role("navigation", name="ម៉ឺនុយចម្បង")
    expect(nav.get_by_role("link")).to_have_count(7)
    expect(nav.locator('[aria-current="page"]')).to_have_text("ទំព័រដើម")
    capture(page, output, "desktop-km")
    check_accessibility_tree(page, ("ភាសា", "ខ្មែរ"), ("សាលាបច្ចុប្បន្ន", "សាលាឈូក"))
    scan(page, "desktop km")
    page.keyboard.press("Tab")
    expect(page.get_by_role("link", name="រំលងទៅមាតិកា")).to_be_focused()
    page.keyboard.press("Enter")
    expect(page.get_by_role("main")).to_be_focused()
    school = page.get_by_role("banner").get_by_role("combobox").first
    school.select_option("sunrise")
    expect(page.get_by_role("main")).not_to_contain_text("សាលាឈូក")
    page.get_by_role("combobox", name="ភាសា").select_option("en")
    expect(page.locator("html")).to_have_attribute("lang", "en")
    expect(school).to_have_value("sunrise")
    expect(page.get_by_role("status")).to_contain_text("Sunrise School")
    check_accessibility_tree(page, ("Language", "English"), ("Current school", "Sunrise School"))
    scan(page, "desktop en")
    capture(page, output, "desktop-en")
    fit(page, 1024)
    nav = page.get_by_role("navigation", name="Main navigation")
    for title in ["Students", "Teachers", "Classes", "Attendance", "Reports", "Help"]:
        link = nav.get_by_role("link", name=title)
        link.focus()
        page.keyboard.press("Enter")
        expect(page).to_have_url(f"{url}/{title.lower()}")
        expect(link).to_have_attribute("aria-current", "page")
        expect(page.get_by_role("heading", level=1)).to_have_text(title)
        expect(school).to_have_value("sunrise")
        check(page.locator("header").bounding_box()["height"] < 100, "Header wrapped")
    page.go_back()
    expect(page.get_by_role("heading", level=1)).to_have_text("Reports")
    page.go_forward()
    expect(page.get_by_role("heading", level=1)).to_have_text("Help")
    page.get_by_role("link", name="Back to home").click()
    expect(page).to_have_url(url)
    page.get_by_role("main").get_by_role("link", name="Students Student directory").click()
    expect(page).to_have_url(url + "/students")
    print("PASS desktop, keyboard, skip link, routes, history, two languages and school selection")


def change_membership(page, value):
    trigger = page.get_by_role("button", name="Account")
    trigger.click()
    account = page.get_by_role("dialog", name="Account")
    expect(account.get_by_role("combobox", name="Sample school memberships")).to_be_focused()
    account.get_by_role("combobox").select_option(value)
    if value == "none":
        scan(page, "account")
        page.keyboard.press("Escape")
    else:
        account.get_by_role("button", name="Close").click()
    expect(account).to_be_hidden()
    expect(trigger).to_be_focused()


def membership(page):
    school = page.get_by_role("banner").get_by_role("combobox", name="Current school")
    main = page.get_by_role("main")
    change_membership(page, "single")
    expect(school).to_be_disabled()
    expect(school.get_by_role("option")).to_have_count(1)
    expect(main).not_to_contain_text("Sunrise School")
    expect(main).to_contain_text("Lotus School")
    change_membership(page, "none")
    expect(main.get_by_role("heading", level=1)).to_have_text("No school membership")
    expect(main).not_to_contain_text("Lotus School")
    expect(main).not_to_contain_text("Student directory")
    expect(page.get_by_role("link", name="Students")).to_have_count(0)
    expect(school).to_have_value("")
    scan(page, "no membership")
    change_membership(page, "multiple")
    expect(school).to_be_enabled()
    expect(school.get_by_role("option")).to_have_count(2)
    for new, old in [("sunrise", "Lotus School"), ("lotus", "Sunrise School")]:
        school.select_option(new)
        check(old not in main.inner_text(), f"Stale content for {old}")
    print("PASS zero, one and multiple memberships, account focus and school replacement")


def mobile(page, url, output):
    fit(page, 320)
    expect(page.get_by_role("navigation")).to_have_count(0)
    fit(page, 390)
    button = page.get_by_role("button", name="បើកម៉ឺនុយ")
    capture(page, output, "mobile-km")
    scan(page, "mobile km")
    button.tap()
    drawer = page.get_by_role("dialog", name="ម៉ឺនុយចម្បង")
    expect(drawer.get_by_role("button", name="បិទ")).to_be_focused()
    expect(drawer.get_by_role("link")).to_have_count(7)
    check(page.evaluate("!!document.querySelector('#drawer:modal')"), "Drawer is not modal")
    capture(page, output, "drawer-km", full=False)
    check_accessibility_tree(page, ("ភាសា", "ខ្មែរ"), ("សាលាបច្ចុប្បន្ន", "សាលាឈូក"))
    scan(page, "drawer km")
    page.keyboard.press("Escape")
    expect(button).to_be_focused()
    button.tap()
    drawer.get_by_role("combobox", name="សាលាបច្ចុប្បន្ន").select_option("sunrise")
    drawer.get_by_role("combobox", name="ភាសា").select_option("en")
    drawer = page.get_by_role("dialog", name="Main navigation")
    expect(drawer.get_by_role("combobox", name="Current school")).to_have_value("sunrise")
    check_accessibility_tree(page, ("Language", "English"), ("Current school", "Sunrise School"))
    scan(page, "drawer en")
    drawer.get_by_role("link", name="Attendance").tap()
    expect(page).to_have_url(url + "/attendance")
    expect(drawer).to_be_hidden()
    expect(page.get_by_role("main")).to_contain_text("Sunrise School")
    scan(page, "mobile en")
    trigger = page.get_by_role("button", name="Open navigation")
    trigger.tap()
    expect(drawer.locator('[aria-current="page"]')).to_have_text("Attendance")
    drawer.get_by_role("button", name="Close").tap()
    expect(trigger).to_be_focused()
    fit(page, 768)
    trigger.tap()
    fit(page, 1024)
    expect(drawer).to_be_hidden()
    expect(page.get_by_role("main")).to_be_focused()
    fit(page, 390)
    print("PASS touch, drawer, Escape, focus restoration, resize and mobile school selection")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, default=3000)
    parser.add_argument("--screenshots", type=Path)
    args = parser.parse_args()
    url = f"http://127.0.0.1:{args.port}/app"
    if args.screenshots:
        args.screenshots.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(executable_path=shutil.which("chromium"))
        errors = []
        for touch in [False, True]:
            page = browser.new_page(has_touch=touch, is_mobile=touch, reduced_motion="reduce")
            page.on("pageerror", lambda error: errors.append(str(error)))
            page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
            page.on("request", lambda req: errors.append("Unexpected API request")
                    if "/api/" in req.url or "/auth/" in req.url else None)
            check(page.goto(url, wait_until="networkidle").ok, "Could not load shell")
            page.add_script_tag(path=str(AXE))
            if touch:
                mobile(page, url, args.screenshots)
            else:
                desktop(page, url, args.screenshots)
            membership(page)
            page.close()
        check(browser.new_page().goto(url + "/unknown").status == 404, "Unknown section")
        check(not errors, f"Browser errors: {errors}")
        browser.close()
        print("PASS 10 axe scans, unknown route and no authentication or data requests")


if __name__ == "__main__":
    main()
