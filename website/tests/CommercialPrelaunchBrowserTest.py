#!/usr/bin/env python3
"""Read-only local Chromium test of commercial copy through the current runtime."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import subprocess
import threading
from playwright.sync_api import sync_playwright

base = Path(__file__).resolve().parents[1]
html = subprocess.check_output(["php", str(base / "tests/CommercialPrelaunchDraftTest.php"), "--html"])

class Handler(SimpleHTTPRequestHandler):
    def log_message(self, *_):
        pass
    def do_GET(self):
        if self.path != "/":
            return super().do_GET()
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Length", str(len(html)))
        self.end_headers()
        self.wfile.write(html)

with ThreadingHTTPServer(("127.0.0.1", 0), partial(Handler, directory=str(base / "public"))) as server:
    threading.Thread(target=server.serve_forever, daemon=True).start()
    with sync_playwright() as pw:
        browser = pw.chromium.launch()
        for width in [320, 390, 768, 1440]:
            page = browser.new_page(viewport={"width": width, "height": 900})
            page.goto(f"http://127.0.0.1:{server.server_port}/", wait_until="load")
            page.evaluate("document.fonts.ready")
            assert page.locator("#rewards").get_by_text("Подписка — $2,99 в месяц после запуска оплаты.", exact=True).is_visible()
            assert page.locator("main section[id]").count() == 11
            assert page.locator("#faq details.faq-item").count() == 37
            assert page.evaluate("document.documentElement.scrollWidth <= innerWidth + 1"), f"Page overflow at {width}"
            page.locator('#faq button[data-filter="rewards"]').click()
            assert page.locator("#faq-question-29").is_visible()
            assert page.locator("#faq-question-30").is_visible()
            assert not page.locator("#faq-question-31").is_visible()
            page.locator("#faq-question-29 summary").click()
            assert page.locator("#faq-question-29").get_attribute("open") is not None
            page.locator("#faq-question-29 .answer").wait_for(state="visible", timeout=3000)
            assert "50% на 12 месяцев" in page.locator("#faq-question-29 .answer").inner_text()
            page.wait_for_function('!document.querySelector("#faq-question-29 .answer").classList.contains("celikom-answer-animating")')
            page.locator('#faq button[data-filter="start"]').click()
            assert page.locator("#faq-question-31").is_visible()
            for id in (32, 33, 34):
                assert page.locator(f"#faq-question-{id}").is_visible()
            assert page.locator('#install a[href="/downloads/windows/CELIKOM-Windows-stable.exe"]').is_visible()
            page.close()
            print(f"COMMERCIAL_CHROMIUM_{width}_PASS")
        browser.close()
    server.shutdown()
