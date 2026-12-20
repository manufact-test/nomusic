#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
roots=sorted(Path('/srv/celikom/migration/backups').glob('bonus110-20261220-*'),key=lambda p:p.stat().st_mtime)
p=roots[-1]/'operation.log';assert p.is_file() and not p.is_symlink() and p.stat().st_uid==0
s=p.read_text(errors='replace')
for code in ['song_policy_differs_from_owner_rule','unexpected_database','migration_lock_unavailable','applied_migration_changed','Access denied','1044','1045','1142','CREATE command denied','CREATE TABLE command denied','REFERENCES command denied','SQLSTATE']:
 if code in s:print('BONUS110_PRIVATE_ERROR_CLASS',code)
if 'SQLSTATE[' in s:print('BONUS110_PRIVATE_SQLSTATE',s.partition('SQLSTATE[')[2].partition(']')[0][:10])
PY
runuser -u www-data -- php -r 'require "/srv/celikom/app/staging-20261122/bootstrap.php";$c=require "/srv/celikom/app/staging-20261122/config/app.php";$p=Celikom\Database\Connection::open($c);$s=(new Celikom\Reward\RewardPolicyService($p))->read();echo "BONUS110_SONG_POLICY ",json_encode(array_intersect_key($s,array_flip(["enabled","upload_discount_percent","max_discount_percent","version"]))),"\n";'
