"""Verify the local production component preview with Chromium and axe-core."""
import argparse
import shutil
from pathlib import Path

from playwright.sync_api import expect, sync_playwright

AXE = Path(__file__).resolve().parents[1] / "frontend/node_modules/axe-core/axe.min.js"


def check(condition, message):
    if not condition:
        raise RuntimeError(message)


def check_fonts(page):
    session = page.context.new_cdp_session(page)
    session.send("DOM.enable")
    session.send("CSS.enable")
    root = session.send("DOM.getDocument")["root"]["nodeId"]
    for selector, expected in [
        ("h1", {"Kantumruy Pro"}),
        ("header span", {"Inter"}),
        ("input:not([readonly])", {"Kantumruy Pro", "Inter"}),
    ]:
        node = session.send("DOM.querySelector", {"nodeId": root, "selector": selector})
        fonts = session.send("CSS.getPlatformFontsForNode", node)["fonts"]
        actual = {f["familyName"] for f in fonts if f["isCustomFont"] and f["glyphCount"]}
        check(actual == expected, f"Unexpected fonts on {selector}: {actual}")
    session.detach()


def check_layout(page, width, language, scale):
    page.evaluate("(scale) => document.documentElement.style.fontSize = scale", scale)
    overflow = page.evaluate("""() => {
      const elements = document.querySelectorAll('html,main,section,div,h1,h2,p,button,a,dl');
      return Array.from(elements)
        .filter(el => el.scrollWidth > el.clientWidth + 1)
        .map(el => el.tagName + ' ' + el.textContent.slice(0, 20));
    }""")
    check(not overflow, f"Overflow at {width}px {language} {scale}: {overflow}")


def check_preview(page, url, width, output):
    page.set_viewport_size({"width": width, "height": 900})
    check(page.goto(url, wait_until="networkidle").ok, "Preview did not load")
    page.evaluate("document.fonts.ready")
    check_fonts(page)
    page.add_script_tag(path=str(AXE))
    expect(page.locator("html")).to_have_attribute("lang", "km")
    busy = page.locator('[aria-busy="true"]')
    expect(busy).to_be_disabled()
    expect(busy.locator("svg")).to_have_css("animation-name", "none")
    expect(page.get_by_role("button", name="បន្ត", exact=True)).to_be_disabled()
    accent = page.get_by_role("button", name="រក្សាទុក", exact=True)
    expect(accent).to_have_css("background-color", "rgb(255, 190, 71)")
    expect(accent).to_have_css("color", "rgb(20, 47, 50)")
    page.keyboard.press("Tab")
    language = page.get_by_role("button", name="ខ្មែរ")
    expect(language).to_be_focused()
    expect(language).to_have_css("outline-width", "3px")
    page.keyboard.press("Tab")
    page.keyboard.press("Enter")
    expect(page.locator("html")).to_have_attribute("lang", "en")

    for code in ["en", "km"]:
        page.locator(f"button[lang={code}]").click()
        expect(page.locator("html")).to_have_attribute("lang", code)
        page.mouse.move(0, 0)
        for scale in ["200%", "100%"]:
            check_layout(page, width, code, scale)
        if width in [390, 1440]:
            issues = page.evaluate("""async () => (await axe.run()).violations.map(
              v => [v.id, v.nodes.map(n => n.target)])""")
            check(not issues, f"axe {width}px {code}: {issues}")
            if output:
                device = "Desktop" if width == 1440 else "Mobile"
                page.screenshot(path=output / f"SF-050A-{device}-{code}.png", full_page=True)

    page.get_by_role("link").first.click()
    expect(page).to_have_url(url + "#tokens")
    page.get_by_role("link").last.click()
    expect(page).to_have_url(url + "#top")
    accent.click()
    expect(page.get_by_role("status").first).to_contain_text("រក្សាទុក")
    classroom = page.get_by_label("ថ្នាក់រៀន")
    classroom.fill("ថ្នាក់ទី ៨ខ / Grade 8B")
    page.get_by_role("button", name="English").click()
    classroom = page.get_by_label("Class", exact=True)
    expect(classroom).to_have_value("ថ្នាក់ទី ៨ខ / Grade 8B")
    year = page.get_by_role("combobox", name="School year (required)")
    validate = page.get_by_role("button", name="Validate")
    validate.click()
    expect(year).to_be_focused()
    expect(year).to_have_attribute("aria-invalid", "true")
    expect(year).to_have_accessible_description("Select a school year to continue.")
    year.select_option(index=1)
    validate.click()
    expect(page.get_by_role("status").last).to_have_text("The form is valid.")
    page.get_by_role("button", name="Reset").click()
    expect(year).to_have_value("")
    expect(classroom).to_have_value("ថ្នាក់ទី ៧ក  /  Grade 7A")
    print(f"PASS {width}px • km/en • 100/200% • keyboard, fonts, controls and layout")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, default=3000)
    parser.add_argument("--screenshots", type=Path)
    args = parser.parse_args()
    url = f"http://127.0.0.1:{args.port}"
    if args.screenshots:
        args.screenshots.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(executable_path=shutil.which("chromium"))
        page = browser.new_page(reduced_motion="reduce")
        errors = []
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
        check(page.goto(url).ok, "Home page did not load")
        expect(page.get_by_role("heading", name="SalaFlow")).to_be_visible()
        for width in [320, 390, 768, 1024, 1440]:
            check_preview(page, url + "/components", width, args.screenshots)
        check(not errors, f"Browser errors: {errors}")
        browser.close()
        print("PASS home, reduced motion and four axe scans across desktop and mobile")


if __name__ == "__main__":
    main()
