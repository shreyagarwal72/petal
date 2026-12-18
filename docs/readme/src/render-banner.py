"""Re-render docs/readme/banner-m3e-{light,dark}.png from banner-m3e.html.
Usage: pip install playwright && playwright install chromium && python docs/readme/src/render-banner.py
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
here = Path(__file__).resolve().parent
with sync_playwright() as p:
    b = p.chromium.launch()
    for mode in ("light", "dark"):
        pg = b.new_page(viewport={"width": 1200, "height": 420}, device_scale_factor=2)
        pg.goto((here / "banner-m3e.html").as_uri())
        pg.evaluate(f"document.documentElement.setAttribute('data-theme-mode','{mode}')")
        pg.wait_for_timeout(700)
        pg.locator("#b").screenshot(path=str(here.parent / f"banner-m3e-{mode}.png"), omit_background=True)
    b.close()
