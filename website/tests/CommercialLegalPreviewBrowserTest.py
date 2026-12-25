#!/usr/bin/env python3
"""Offline review of footer and four owner-only pages, no live server or DB."""
from functools import partial
from http.server import SimpleHTTPRequestHandler,ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse,parse_qs
import subprocess,threading
from playwright.sync_api import sync_playwright
base=Path(__file__).resolve().parents[1]
keys=["privacy","terms","payment","contacts"]
pages={key:subprocess.check_output(["php",str(base/"tests/CommercialLegalPreviewTest.php"),key]) for key in ["home"]+keys}
class Handler(SimpleHTTPRequestHandler):
    def log_message(self,*_): pass
    def do_GET(self):
        path=urlparse(self.path)
        if path.path not in ["/","/admin/"]:return super().do_GET()
        params=parse_qs(path.query)
        key=params.get("doc",["home"])[0]
        if key not in pages:self.send_error(404);return
        body=pages[key]
        self.send_response(200);self.send_header("Content-Type","text/html; charset=utf-8");self.end_headers();self.wfile.write(body)
with ThreadingHTTPServer(("127.0.0.1",0),partial(Handler,directory=str(base/"public"))) as server:
    threading.Thread(target=server.serve_forever,daemon=True).start()
    with sync_playwright() as pw:
        browser=pw.chromium.launch()
        for width in [320,390,768,1440]:
            page=browser.new_page(viewport={"width":width,"height":900})
            page.goto(f"http://127.0.0.1:{server.server_port}/admin/?view=preview")
            assert page.locator(".celikom-legal-footer a").count()==7
            assert page.locator("#subscription .celikom-sub-card").count()==3
            assert page.locator("#subscription").get_by_text("$2,99",exact=True).is_visible()
            assert page.locator("#install .install-card").count()==3
            assert page.locator("#install a[href='/downloads/windows/CELIKOM-Windows-stable.exe']").count()==1
            assert page.locator("#install").get_by_text("Ссылка после публикации",exact=True).is_visible()
            assert page.locator("#subscription a[href='#install']").count()==1
            # All internal fragment destinations are real, without following download/payment links.
            assert page.evaluate("""() => [...document.querySelectorAll('a[href^="#"]')].every(a => a.getAttribute('href') === '#' || !!document.getElementById(a.getAttribute('href').slice(1)))""")
            assert page.evaluate("document.documentElement.scrollWidth <= innerWidth+1"),f"footer overflow {width}"
            page.locator('.celikom-legal-footer a[href$="doc=privacy"]').click()
            for key in keys:
                if key!="privacy":page.locator(f'nav a[href$="doc={key}"]').click()
                assert page.locator("h1").is_visible()
                assert page.locator(".notice").is_visible()
                assert page.locator("article section").count()>=4
                if key=="contacts":
                    for url in ["mailto:celikom.music@proton.me","https://www.instagram.com/celikom.music/","https://t.me/celikom_music"]:
                        assert page.locator(f'article a[href="{url}"]').is_visible()
                assert page.evaluate("document.documentElement.scrollWidth <= innerWidth+1"),f"{key} overflow {width}"
            page.locator("a.back").click()
            assert page.locator(".celikom-legal-footer").is_visible()
            page.close()
            print(f"LEGAL_PREVIEW_CHROMIUM_{width}_PASS")
        browser.close()
    server.shutdown()
