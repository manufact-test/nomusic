#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Release metadata only: preserve the website and its access controls.
f=/srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php
[[ -f "$f" && ! -L "$f" ]]
backup=$(mktemp -d /root/celikom-w222-site-version.XXXXXXXX)
cp -p "$f" "$backup/CmsV10OwnerMotion.php"
finished=0
rollback(){ if [[ "$finished" != 1 ]]; then cp -p "$backup/CmsV10OwnerMotion.php" "$f"; echo W222_SITE_VERSION_ROLLED_BACK; fi; }
trap rollback EXIT
python3 - "$f" <<'PY'
from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
if s.count('0.24.94')==3 and '0.24.93' not in s:pass
else:
 assert s.count('0.24.93')==3 and '0.24.94' not in s
 p.write_text(s.replace('0.24.93','0.24.94'))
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
with urllib.request.urlopen(urllib.request.Request('https://celikom.com/?windows-release=0.24.94',headers={'Authorization':'Basic '+auth}),timeout=30) as r:
 assert r.status==200
 s=r.read(1500000).decode('utf8')
assert 'CELIKOM Windows 0.24.94' in s and '0.24.94 · Основная версия' in s and '0.24.93' not in s
assert s.count('href="/downloads/windows/CELIKOM-Windows-stable.exe"')==1
with urllib.request.urlopen('https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json',timeout=30) as r:m=json.load(r)
assert m['version']=='0.24.94' and m['sequence']==41 and m['sha256']=='337963c6bccbeca18b1972cfd8d1e30c9202b479dbd0c298d38f503e40b9b516'
print('W222_LIVE_SITE_SINGLE_02494_DOWNLOAD_MATCHES_PUBLIC_STABLE_PASS')
PY
finished=1
trap - EXIT
echo W222_WEBSITE_RELEASE_VERSION_UPDATED_ONLY

# Read-only confirmation that signed-in clients delivered the verified .94 outcome.
php <<'PHP_OUTCOME'
<?php
declare(strict_types=1);
ini_set('display_errors','0');ini_set('log_errors','0');
require '/srv/celikom/app/staging-20261122/bootstrap.php';
$config=require '/srv/celikom/app/staging-20261122/config/app.php';
$pdo=Celikom\Database\Connection::open($config);
$pdo->exec('SET TRANSACTION READ ONLY');$pdo->beginTransaction();
try {
 $q=$pdo->prepare("SELECT current_version,target_version,stage,reason,attempts,failures,updated_at,last_contact_at FROM update_deliveries WHERE kind='celikom' AND target_version IN ('0.24.94','0.24.94.0') AND identity_hash=?");
 $q->execute(['337963c6bccbeca18b1972cfd8d1e30c9202b479dbd0c298d38f503e40b9b516']);
 $rows=$q->fetchAll(PDO::FETCH_ASSOC);
 echo 'W222_LIVE_094_DELIVERY_OUTCOMES ',json_encode($rows,JSON_THROW_ON_ERROR),PHP_EOL;
}finally{$pdo->rollBack();}
PHP_OUTCOME
