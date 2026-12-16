#!/usr/bin/env python3
"""Actual authenticated HTTP routes, disposable CI database only."""
from html import unescape
import http.client, os, re, socket, subprocess, tempfile, time
from pathlib import Path
from urllib.parse import urlencode

assert os.getenv("CI")=="true" and os.getenv("CELIKOM_SITE_DB_NAME")=="celikom_commercial_test"
assert os.getenv("CELIKOM_SITE_DB_HOST")=="127.0.0.1"
root=Path(__file__).resolve().parents[1]
with socket.socket() as sock:
    sock.bind(("127.0.0.1",0)); port=sock.getsockname()[1]
with tempfile.TemporaryDirectory(prefix="celikom-legal-http-") as temp:
    env=dict(os.environ,CELIKOM_LOCAL_ADMIN="1",CELIKOM_SITE_AUTH_HMAC_KEY="K"*40,
        CELIKOM_SITE_MEDIA_DIR=temp,CELIKOM_SITE_WRITE_GATE_FILE=temp+"/.celikom-cms-writes.lock")
    server=subprocess.Popen(["php","-S",f"127.0.0.1:{port}","-t",str(root/"public")],
        env=env,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
    cookie=""
    def get(method,path,form=None,authenticated=True):
        global cookie
        conn=http.client.HTTPConnection("127.0.0.1",port,timeout=8)
        headers={"Cookie":cookie} if cookie and authenticated else {}
        body=None
        if form is not None:
            body=urlencode(form);headers["Content-Type"]="application/x-www-form-urlencoded"
        conn.request(method,path,body=body,headers=headers)
        r=conn.getresponse();data=r.read().decode("utf-8");status=r.status
        new=r.getheader("Set-Cookie")
        if new and new.startswith("celikom_site_admin=") and authenticated:cookie=new.split(";",1)[0]
        result=(status,data,r.getheader("X-Robots-Tag",""),r.getheader("Cache-Control",""))
        conn.close();return result
    try:
        for i in range(40):
            try: status,body,_,_=get("GET","/admin/");break
            except OSError:
                if i==39:raise
                time.sleep(.1)
        assert status==200 and "Вход администратора" in body
        for key in ["privacy","terms","payment","contacts"]:
            assert get("GET","/admin/?view=legal&doc="+key,authenticated=False)[0]==404
        csrf=unescape(re.search(r'name="csrf" value="([^"]+)"',body).group(1))
        assert get("POST","/admin/",{"action":"login","csrf":csrf,"username":"fixture","password":"fixture-only-password"})[0]==303
        status,body,_,_=get("GET","/admin/")
        assert status==200 and "Сохранить черновик" in body
        csrf=unescape(re.search(r'name="csrf" value="([^"]+)"',body).group(1))
        for key in ["privacy","terms","payment","contacts"]:
            status,body,robots,cache=get("GET","/admin/?view=legal&doc="+key)
            assert status==200 and "Закрытый черновик" in body and "Перед публикацией необходимо подтвердить" in body
            assert robots.startswith("noindex") and "no-store" in cache
        assert get("GET","/admin/?view=legal&doc=unknown")[0]==404
        assert get("GET","/admin/?view=legal&doc[]=privacy")[0]==404
        # A legal preview URL is never a CMS mutation endpoint.
        assert get("POST","/admin/?view=legal&doc=privacy",{"action":"logout","csrf":csrf})[0]==404
        status,body,_,_=get("GET","/admin/?view=preview")
        assert status==200 and "celikom-legal-footer" in body
        assert "faq-question-37" in body
        assert get("GET","/")[0]==503
        print("LEGAL_AUTHENTICATED_HTTP_PREVIEW_AND_MUTATION_REJECTION_PASS")
    finally:
        server.terminate();server.wait(timeout=5)
