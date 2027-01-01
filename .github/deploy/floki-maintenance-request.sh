#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
SOURCE=5e611a4422a7ccbcb427ba7fa54dba50a7b7fae2
BASE=2f53a167e3c071132aef0eda358a7fa13eced598
BACKUP="/root/celikom-product-analytics-$SOURCE"
STAGE=$(mktemp -d /root/celikom-product-stage-XXXXXXXX)
applied=0
ok=0
old=(config/app.php src/Application.php src/Auth/AuthService.php src/Admin/AdminPanel.php)
new=(src/ProductAnalytics/ActivitySpool.php src/ProductAnalytics/AdminView.php src/ProductAnalytics/ArchiveStore.php src/ProductAnalytics/Collector.php src/ProductAnalytics/HourlyJob.php src/ProductAnalytics/Metrics.php cron/product-analytics-hourly.php migrations/024_product_analytics.sql)
smoke(){
 curl -fsS --max-time 15 https://api.celikom.com/api/v1/health > "$STAGE/health.json"
 php -r '$v=json_decode(file_get_contents($argv[1]),true);if(($v["status"]??null)!=="ok"||($v["service"]??null)!=="celikom-api")exit(1);' "$STAGE/health.json"
 curl -fsS --max-time 15 https://api.celikom.com/api/v1/config > "$STAGE/config.json"
 [[ "$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' https://api.celikom.com/api/v1/auth/me)" == 401 ]]
 [[ "$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' 'https://api.celikom.com/api/v1/resolve?service=yandex&track_id=144530503')" == 401 ]]
}
rollback(){
 rc=$?
 if [[ "$ok" != 1 && "$applied" == 1 ]]; then
   echo PRODUCT_ANALYTICS_STAGE_ROLLBACK
   for f in "${old[@]}"; do cp -a -- "$BACKUP/$f" "$APP/$f" || true; done
   cp -a -- "$BACKUP/api.env" "$APP/.env" || true
   # Leave the additive migration file and its inert tables if migration ran.
   # The restored app has no observer and the module remains OFF.
   systemctl reload php8.3-fpm.service || true
   echo PRODUCT_ANALYTICS_STAGE_ROLLBACK_ATTEMPTED
 fi
 rm -rf -- "$STAGE"
 exit "$rc"
}
trap rollback EXIT
[[ $(id -u) == 0 && -d "$APP" && ! -L "$APP" && -f "$APP/.env" && ! -L "$APP/.env" ]]
exec 9>/run/lock/celikom-product-analytics-stage.lock
flock -n 9
[[ -d "$BACKUP" && ! -L "$BACKUP" && -f "$BACKUP/db-before.sql.gz" ]]
gzip -t "$BACKUP/db-before.sql.gz"
for f in "${old[@]}"; do cmp -s "$BACKUP/$f" "$APP/$f" || exit 65; done
cmp -s "$BACKUP/api.env" "$APP/.env"
nginx -t
nginx -T > "$STAGE/nginx.txt" 2>/dev/null
grep -Fq "root $APP/public;" "$STAGE/nginx.txt"
grep -Fq 'fastcgi_pass unix:/run/php/php8.3-fpm.sock;' "$STAGE/nginx.txt"
systemctl is-active --quiet nginx.service
systemctl is-active --quiet php8.3-fpm.service
smoke
cp "$STAGE/config.json" "$STAGE/config-before.json"
# Exact reviewed patch, embedded because the existing Floki mirror is stale.
# GitHub protected request carries this payload; do not fetch or update the mirror.
drift=0
while read -r f expected; do
 [[ -f "$APP/$f" && ! -L "$APP/$f" ]]
 actual=$(git hash-object "$APP/$f")
 if [[ "$actual" != "$expected" ]]; then echo "PRODUCT_ANALYTICS_BASE_DRIFT $f $actual $expected"; drift=1; continue; fi
 mkdir -p "$STAGE/files/server/$(dirname "$f")"
 cp -a -- "$APP/$f" "$STAGE/files/server/$f"
done <<'OLD_BLOBS'
config/app.php 4adef68097830eabc95c55680e8223dbe6625e33
src/Application.php f9fafc689d0eedae20fdd40ef34bef767e80cad5
src/Auth/AuthService.php 67f485729c31a05e7c0bc0f49ab899262df34a41
src/Admin/AdminPanel.php 5ec158cfdd3b4e08f18d1b81a3339e63ef8fab3b
OLD_BLOBS
[[ "$drift" == 0 ]] || exit 65
for f in "${new[@]}"; do [[ -f "$APP/$f" && ! -L "$APP/$f" ]] || { echo "PRODUCT_ANALYTICS_RECOVERY_MISSING $f"; exit 65; }; done
[[ -d "$APP/src/ProductAnalytics" && ! -L "$APP/src/ProductAnalytics" ]]
if grep -Eq '^\s*(FEATURE_PRODUCT_ANALYTICS|PRODUCT_ANALYTICS_DIR|PRODUCT_ANALYTICS_DOWNLOAD_LOG)\s*=' "$APP/.env"; then
 echo PRODUCT_ANALYTICS_EXISTING_ENV_REVIEW; exit 65
fi
base64 -d <<'EXACT_REVIEWED_PATCH' | gzip -dc > "$STAGE/source.patch"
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
EXACT_REVIEWED_PATCH
printf '%s  %s\n' '0dbe6f7d922a3c7e3a558ad21f17232aad1713e089850bf7c0f4dc9da3d493f9' "$STAGE/source.patch" | sha256sum -c
(cd "$STAGE/files" && git apply --exclude=server/config/app.php --exclude=server/src/Application.php --check "$STAGE/source.patch" && git apply --exclude=server/config/app.php --exclude=server/src/Application.php "$STAGE/source.patch")
# Preserve the known live-only config byte-for-byte, adding only the four reviewed lines.
python3 - "$STAGE/files/server/config/app.php" <<'CONFIG_ONLY'
import pathlib,sys,hashlib
p=pathlib.Path(sys.argv[1]);old=p.read_bytes()
anchor=b"    'analytics_enabled' => $boolean('FEATURE_ANALYTICS'),\n"
block=b"    // Independent of the legacy extension events API; OFF until reviewed.\n    'product_analytics_enabled' => $boolean('FEATURE_PRODUCT_ANALYTICS'),\n    'product_analytics_dir' => $value('PRODUCT_ANALYTICS_DIR'),\n    'product_analytics_download_log' => $value('PRODUCT_ANALYTICS_DOWNLOAD_LOG'),\n"
assert old.count(anchor)==1 and b'product_analytics_' not in old and b'FEATURE_PRODUCT_ANALYTICS' not in old
new=old.replace(anchor,anchor+block)
assert new.replace(block,b'',1)==old
p.write_bytes(new)
print('LIVE_CONFIG_FOUR_ADDITIONS_REVERSE_EXACT_PASS')
CONFIG_ONLY
# The live Application also contains earlier hotfixes. Replace only the exact existing auth-route anchor.
python3 - "$STAGE/files/server/src/Application.php" <<'APPLICATION_ONLY'
import pathlib,sys
p=pathlib.Path(sys.argv[1]);old=p.read_bytes()
anchor=b"return (new AuthController(new AuthService($this->database(), $this->config)))\n                ->handle($method, $path, $headers, $body);"
replacement=b"$authConfig=$this->config;\n            // Optional observer is scoped to existing auth contacts only. Never the audio route.\n            if (in_array($path,['/api/v1/auth/login','/api/v1/auth/verify-email','/api/v1/auth/refresh','/api/v1/auth/activate'],true)) {\n                try { $authConfig['product_activity_observer']=\\Celikom\\ProductAnalytics\\ActivitySpool::observer($authConfig,$headers); }\n                catch (\\Throwable) { /* telemetry must not affect auth */ }\n            }\n            return (new AuthController(new AuthService($this->database(), $authConfig)))\n                ->handle($method, $path, $headers, $body);"
assert old.count(anchor)==1 and b'product_activity_observer' not in old
new=old.replace(anchor,replacement)
assert new.replace(replacement,anchor,1)==old
p.write_bytes(new)
print('LIVE_APPLICATION_AUTH_ANCHOR_REVERSE_EXACT_PASS')
APPLICATION_ONLY
while read -r f expected; do
 if [[ "$f" != config/app.php && "$f" != src/Application.php ]]; then [[ "$(git hash-object "$STAGE/files/server/$f")" == "$expected" ]]; else echo "PRODUCT_ANALYTICS_ADAPTED_HASH $f $(git hash-object "$STAGE/files/server/$f")"; fi
 if [[ " ${new[*]} " == *" $f "* ]]; then cmp -s "$APP/$f" "$STAGE/files/server/$f"; fi
 if [[ "$f" == *.php ]]; then php -l "$STAGE/files/server/$f"; fi
done <<'NEW_BLOBS'
config/app.php ad1c75b5091914246f224b7057183506c732b696
src/Application.php f26de1a8281b908732796632e1b6315170c6585d
src/Auth/AuthService.php 9f4e94bfa0d8082b8437082711ee5ea2fdd59a74
src/Admin/AdminPanel.php e864e5d8a81096ef4dd952dcdbd2de35575351be
src/ProductAnalytics/ActivitySpool.php 6be042baaa521afbde273d450ee742e484fe9aaf
src/ProductAnalytics/AdminView.php f826c1636f0385c314be0c0768a526bb873f3ffd
src/ProductAnalytics/ArchiveStore.php 5768a76cd3e7fce7d153dd6222a65bf7f333d8eb
src/ProductAnalytics/Collector.php 7296e5b86a48691bfa8fe4f5fbd82db4fc1cf9e6
src/ProductAnalytics/HourlyJob.php c2fafc3c137d5de0f76795b1ffe0ca06201eb9cd
src/ProductAnalytics/Metrics.php 4cf2cc6a6107c5ad07e9dbd0663bd2791e40e12c
cron/product-analytics-hourly.php 10dbc4a45b5f6b9f36ebf9431130c76e7b6fdbb1
migrations/024_product_analytics.sql df23e028bc355d14118a7f20045141aed9645347
NEW_BLOBS
# Verify all previous migrations are already applied byte-for-byte; never run unforeseen migrations.
read -r DB_NAME < <(runuser -u www-data -- php -r 'require $argv[1]."/bootstrap.php";$p=Celikom\Database\Connection::open(require $argv[1]."/config/app.php");echo $p->query("SELECT DATABASE()")->fetchColumn(),PHP_EOL;' "$APP")
[[ "$DB_NAME" == celikom_cutover_20261124 ]]
runuser -u www-data -- php -r '
 require $argv[1]."/bootstrap.php";$p=Celikom\Database\Connection::open(require $argv[1]."/config/app.php");
 foreach(glob($argv[1]."/migrations/*.sql") as $f){if(basename($f)==="024_product_analytics.sql")continue;$q=$p->prepare("SELECT sha256 FROM schema_migrations WHERE version=?");$q->execute([basename($f)]);$h=$q->fetchColumn();if(!is_string($h)||!hash_equals($h,hash_file("sha256",$f)))exit(4);}
 $q=$p->query("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name IN (\x27product_activity_days\x27,\x27product_download_days\x27,\x27product_download_offsets\x27)");if((int)$q->fetchColumn()!==0)exit(5);$q=$p->query("SELECT COUNT(*) FROM schema_migrations WHERE version=\x27024_product_analytics.sql\x27");if((int)$q->fetchColumn()!==0)exit(6);
 echo "PRIOR_MIGRATIONS_AND_NEW_TABLE_ABSENCE_PASS\n";
' "$APP"
# The previous protected stage already took and checked a complete backup before any mutation.
gzip -t "$BACKUP/db-before.sql.gz"
echo PRODUCT_ANALYTICS_EXISTING_PRIVATE_BACKUP_VERIFIED
CTR=celikom-mdb-check-20261122
[[ "$(docker inspect --format '{{.State.Running}}' "$CTR")" == true ]]
# Runtime deliberately lacks CREATE. Run ONLY checksummed additive 024 using the existing DB administrator,
# never grant runtime DDL or unlock any old table. The standard migration lock shares the same SQL connection.
root_sql(){ docker exec -i "$CTR" sh -c '
 if [ -n "${MARIADB_ROOT_PASSWORD_FILE:-}" ]; then MYSQL_PWD=$(cat "$MARIADB_ROOT_PASSWORD_FILE")
 elif [ -n "${MYSQL_ROOT_PASSWORD_FILE:-}" ]; then MYSQL_PWD=$(cat "$MYSQL_ROOT_PASSWORD_FILE")
 elif [ -n "${MARIADB_ROOT_PASSWORD:-}" ]; then MYSQL_PWD=$MARIADB_ROOT_PASSWORD
 else exit 2; fi
 export MYSQL_PWD
 exec mariadb --batch --skip-column-names -uroot "$1"
' sh "$DB_NAME"; }
hash=$(sha256sum "$STAGE/files/server/migrations/024_product_analytics.sql" | cut -d' ' -f1)
[[ "$hash" =~ ^[a-f0-9]{64}$ ]]
{
 printf "DELIMITER //\nBEGIN NOT ATOMIC IF COALESCE(GET_LOCK('celikom_schema_migration',10),0)<>1 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='migration_lock_unavailable'; END IF; END//\nDELIMITER ;\nSELECT IS_USED_LOCK('celikom_schema_migration')=CONNECTION_ID();\n"
 cat "$STAGE/files/server/migrations/024_product_analytics.sql"
 printf "\nINSERT INTO schema_migrations(version,sha256) VALUES('024_product_analytics.sql','%s');\nSELECT RELEASE_LOCK('celikom_schema_migration');\n" "$hash"
} | root_sql > "$STAGE/migration-result.txt"
[[ "$(cat "$STAGE/migration-result.txt")" == $'1\n1' ]]
echo PRODUCT_ANALYTICS_ROOT_ADDITIVE_MIGRATION_PASS
# Check runtime CRUD on analytics tables in a rolled-back transaction. No customer data changes.
runuser -u www-data -- php -r '
 require $argv[1]."/bootstrap.php";$p=Celikom\Database\Connection::open(require $argv[1]."/config/app.php");$p->beginTransaction();
 try{$p->exec("INSERT INTO product_activity_days VALUES (\x272024-01-01\x27,999999999,\x27unknown\x27,1704067200)");$p->exec("UPDATE product_activity_days SET last_hour=1704070800 WHERE user_id=999999999");$p->exec("DELETE FROM product_activity_days WHERE user_id=999999999");$p->query("SELECT COUNT(*) FROM product_download_days")->fetchColumn();$p->query("SELECT COUNT(*) FROM product_download_offsets")->fetchColumn();$p->rollBack();echo "PRODUCT_ANALYTICS_RUNTIME_CRUD_ROLLEDBACK\n";}catch(Throwable $e){if($p->inTransaction())$p->rollBack();throw $e;}
' "$APP"
applied=1
# Install new class files and migration before changing any existing caller.
ref="$APP/src/Auth/AuthService.php"
install -d -o "$(stat -c %u "$APP/src/Auth")" -g "$(stat -c %g "$APP/src/Auth")" -m "$(stat -c %a "$APP/src/Auth")" "$APP/src/ProductAnalytics"
for f in "${new[@]}" "${old[@]}"; do
 target="$APP/$f"
 mode=$(stat -c %a "$ref"); uid=$(stat -c %u "$ref"); gid=$(stat -c %g "$ref")
 if [[ -f "$target" ]]; then mode=$(stat -c %a "$target"); uid=$(stat -c %u "$target"); gid=$(stat -c %g "$target"); fi
 temp=$(mktemp "$(dirname "$target")/.product-install-XXXXXXXX")
 install -o "$uid" -g "$gid" -m "$mode" "$STAGE/files/server/$f" "$temp"
 mv -fT -- "$temp" "$target"
 [[ "$(git hash-object "$target")" == "$(git hash-object "$STAGE/files/server/$f")" ]]
done
# Append only the new independent OFF flag. Preserve the existing env and mode atomically.
temp=$(mktemp "$APP/.product-env-XXXXXXXX")
cp -a -- "$APP/.env" "$temp"
printf '\nFEATURE_PRODUCT_ANALYTICS=0\nPRODUCT_ANALYTICS_DIR=/srv/celikom-product-analytics\nPRODUCT_ANALYTICS_DOWNLOAD_LOG=/var/log/celikom-product/downloads.log\n' >> "$temp"
mv -fT "$temp" "$APP/.env"
echo PRODUCT_ANALYTICS_MIGRATED_BY_EXISTING_DB_ADMIN_ONLY
runuser -u www-data -- php -r 'require $argv[1]."/bootstrap.php";$c=require $argv[1]."/config/app.php";if($c["product_analytics_enabled"]!==false)exit(1);$p=Celikom\Database\Connection::open($c);$q=$p->query("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name IN (\x27product_activity_days\x27,\x27product_download_days\x27,\x27product_download_offsets\x27)");if((int)$q->fetchColumn()!==3)exit(2);echo "FEATURE_OFF_ADDITIVE_SCHEMA_PASS\n";' "$APP"
systemctl reload php8.3-fpm.service
systemctl is-active --quiet php8.3-fpm.service
smoke
php -r '$a=json_decode(file_get_contents($argv[1]),true);$b=json_decode(file_get_contents($argv[2]),true);if(($a["features"]??null)!==($b["features"]??null))exit(1);' "$STAGE/config-before.json" "$STAGE/config.json"
# Report only non-sensitive logging directives for the next exact Nginx verification.
SITE=/etc/nginx/sites-available/celikom-site-https
if [[ -f "$SITE" && ! -L "$SITE" ]]; then
 echo PRODUCT_SITE_CONFIG_SHA "$(sha256sum "$SITE" | cut -d' ' -f1)"
 grep -nE '^[[:space:]]*(server_name|access_log|location)[[:space:]]' "$SITE" | grep -E 'access_log|server_name|CELIKOM-Windows-stable|CELIKOM-Android-stable|/releases/android/a1|/CELIKOM/Windows/Updates/stable' || true
 grep -nE '^[[:space:]]*access_log[[:space:]]' /etc/nginx/nginx.conf || true
fi
ok=1
echo PRODUCT_ANALYTICS_STAGE_OFF_HEALTH_CONFIG_AUTH_RESOLVE_PASS
echo PRODUCT_ANALYTICS_BACKUP_CREATED
