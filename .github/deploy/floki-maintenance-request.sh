#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# W217 read-only inventory of website Windows download presentation.
python3 <<'PY'
from pathlib import Path
import re,urllib.request,base64,json
conf=Path('/etc/nginx/sites-enabled/celikom-site-https').read_text()
for line in conf.splitlines():
 if re.search(r'\b(root|proxy_pass|include|index)\s',line):print('W217_WEB_ROUTE',line.strip())
p=Path('/root/celikom-secrets/celikom-owner-basic-verification.txt')
secret={}
for line in p.read_text().splitlines():
 m=re.fullmatch(r'\s*(HTTP Basic username|HTTP Basic password)\s*[:=]\s*(.*?)\s*',line,re.I)
 if m:secret[m[1].lower()]=m[2]
auth=base64.b64encode((secret['http basic username']+':'+secret['http basic password']).encode()).decode()
r=urllib.request.urlopen(urllib.request.Request('https://celikom.com/',headers={'Authorization':'Basic '+auth}),timeout=30)
s=r.read(1500000).decode('utf-8');print('W217_HOME_STATUS',r.status)
print('W217_HOME_TITLE',re.findall(r'<title>(.*?)</title>',s,re.S))
print('W217_HOME_TEXT',re.sub(r'<[^>]+>',' ',re.sub(r'<(?:script|style)\b.*?</(?:script|style)>','',s,flags=re.S))[:9000])
for m in re.finditer(r'<(?:a|script)\b[^>]*(?:href|src)=[\"\']([^\"\']+)[\"\'][^>]*>',s):print('W217_HOME_LINK',m[1])
for m in re.finditer(r'.{0,180}(?:Windows|0\.24\.[0-9]+|CELIKOM-Windows|downloads/windows).{0,240}',s):print('W217_HOME_WINDOWS',m.group())
for root in re.findall(r'^\s*root\s+([^;]+);',conf,re.M):
 p=Path(root)
 for f in p.iterdir():
  if f.is_file() and f.suffix in ('.html','.php'):
   data=f.read_text(errors='replace')
   print('W217_ROOT_FILE',str(f),'WINDOWS_MATCH',bool(re.search(r'Windows|downloads/windows',data)))
   for m in re.finditer(r'.{0,100}(?:Windows|0\.24\.[0-9]+|downloads/windows).{0,180}',data):print('W217_FILE_WINDOWS',m.group())
print('W217_READONLY_WEBSITE_INVENTORY_OK')
PY
