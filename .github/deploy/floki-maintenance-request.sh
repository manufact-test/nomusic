#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Release metadata only: preserve the website and its access controls.
f=/srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php
[[ -f "$f" && ! -L "$f" ]]
backup=$(mktemp -d /root/celikom-w220-site-version.XXXXXXXX)
cp -p "$f" "$backup/CmsV10OwnerMotion.php"
finished=0
rollback(){ if [[ "$finished" != 1 ]]; then cp -p "$backup/CmsV10OwnerMotion.php" "$f"; echo W220_SITE_VERSION_ROLLED_BACK; fi; }
trap rollback EXIT
python3 - "$f" <<'PY'
from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
if s.count('0.24.92')==3 and '0.24.91' not in s:pass
else:
 assert s.count('0.24.91')==3 and '0.24.92' not in s
 p.write_text(s.replace('0.24.91','0.24.92'))
PY
php -l "$f"
sleep 3
python3 <<'PY'
from pathlib import Path
import re,urllib.request,base64,json
secret={}
for line in Path('/root/celikom-secrets/celikom-owner-basic-verification.txt').read_text().splitlines():
 m=re.fullmatch(r'\s*(HTTP Basic username|HTTP Basic password)\s*[:=]\s*(.*?)\s*',line,re.I)
 if m:secret[m[1].lower()]=m[2]
auth=base64.b64encode((secret['http basic username']+':'+secret['http basic password']).encode()).decode()
with urllib.request.urlopen(urllib.request.Request('https://celikom.com/?windows-release=0.24.92',headers={'Authorization':'Basic '+auth}),timeout=30) as r:
 assert r.status==200
 s=r.read(1500000).decode('utf8')
assert 'CELIKOM Windows 0.24.92' in s and '0.24.92 · Основная версия' in s and '0.24.91' not in s
assert s.count('href="/downloads/windows/CELIKOM-Windows-stable.exe"')==1
with urllib.request.urlopen('https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json',timeout=30) as r:m=json.load(r)
assert m['version']=='0.24.92' and m['sequence']==39 and m['sha256']=='5273829294b3bb40004d4198eada09b4f7e5b3831a5fdbb0483b3734bf451446'
print('W220_LIVE_SITE_SINGLE_02492_DOWNLOAD_MATCHES_PUBLIC_STABLE_PASS')
PY
finished=1
trap - EXIT
echo W220_WEBSITE_RELEASE_VERSION_UPDATED_ONLY
