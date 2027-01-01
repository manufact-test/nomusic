"""Exercise the exact Nginx snippets with synthetic bytes, not real APKs/audio."""
import http.client
import pathlib
import socket
import subprocess
import tempfile
import time

root = pathlib.Path(__file__).resolve().parents[1]
http_config = root / 'deploy/product-analytics/http.conf'
site = root / 'deploy/product-analytics/site-log.conf'
with tempfile.TemporaryDirectory(prefix='pa-nginx-') as name:
    work = pathlib.Path(name)
    data = b'fixture-not-an-application' * 100
    paths = ['/downloads/windows/CELIKOM-Windows-stable.exe', '/downloads/android/CELIKOM-Android-stable.apk', '/releases/android/a1/24025702-'+'a'*64+'.apk','/CELIKOM/Windows/Updates/stable/0.24.99/CELIKOM-Windows-0.24.99.exe']
    for path in paths+['/health','/api/v1/audio/7','/downloads/android/a1-owner/latest.apk']:
        f=work/path.lstrip('/'); f.parent.mkdir(parents=True,exist_ok=True); f.write_bytes(data)
    port_sock = socket.socket(); port_sock.bind(('127.0.0.1', 0)); port = port_sock.getsockname()[1]; port_sock.close()
    include = site.read_text().replace('/var/log/celikom-product/downloads.log', str(work/'product.log')).replace('flush=5m', 'flush=1s')
    (work/'site-log.conf').write_text(include)
    config = work/'nginx.conf'
    config.write_text(f'''pid {work}/nginx.pid;
error_log {work}/error.log;
worker_processes 1;
events {{ worker_connections 64; }}
http {{
    client_body_temp_path {work}/client;
    proxy_temp_path {work}/proxy;
    fastcgi_temp_path {work}/fastcgi;
    uwsgi_temp_path {work}/uwsgi;
    scgi_temp_path {work}/scgi;
    include {http_config};
    server {{
        listen 127.0.0.1:{port};
        access_log {work}/ordinary.log combined;
        include {work}/site-log.conf;
        location / {{ root {work}; }}
    }}
}}
''')
    cmd = ['nginx', '-p', name, '-c', str(config)]
    subprocess.run(cmd+['-t'], check=True)
    process = subprocess.Popen(cmd+['-g', 'daemon off;'])
    try:
        def request(method, path, headers=None):
            c=http.client.HTTPConnection('127.0.0.1', port, timeout=3)
            c.request(method,path,headers=headers or {})
            r=c.getresponse(); result=(r.status,r.read()); c.close(); return result
        for _ in range(50):
            try:
                request('HEAD','/health'); break
            except OSError: time.sleep(.1)
        for path in paths:
            assert request('GET',path,{'User-Agent':'PRIVATE-UA','Cookie':'private-cookie=secret'}) == (200,data)
        assert request('GET',paths[1],{'Range':'bytes=0-9'}) == (206,data[:10])
        assert request('HEAD',paths[1]) == (200,b'')
        assert request('GET','/api/v1/audio/7?secret=PRIVATE') == (200,data)
        assert request('GET','/downloads/android/a1-owner/latest.apk') == (200,data)
        time.sleep(1.5)
        lines=(work/'product.log').read_text().splitlines()
        assert len(lines)==5,lines
        expected=['windows_site','android_site','android_release','windows_release']
        for row,kind in zip(lines,expected):
            _,actual,status,sent,length,complete=row.split('|')
            assert (actual,status,int(sent),int(length),complete)==(kind,'200',len(data),len(data),'OK'),row
        assert lines[-1].split('|')[2]=='206',lines[-1]
        assert 'PRIVATE' not in '\n'.join(lines) and 'secret' not in '\n'.join(lines)
        assert len((work/'ordinary.log').read_text().splitlines())>=8,'existing access log preserved'
        print('PASS actual Nginx static download filter, ranges, HEAD, privacy and ordinary logging')
    finally:
        process.terminate();process.wait(timeout=10)
