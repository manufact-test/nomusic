#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
MIRROR=/home/celikom-mirror/github-mirror.git
SOURCE=5e611a4422a7ccbcb427ba7fa54dba50a7b7fae2
BASE=2f53a167e3c071132aef0eda358a7fa13eced598
BACKUP="/root/celikom-product-analytics-$SOURCE"
STAGE=$(mktemp -d /root/celikom-product-stage-XXXXXXXX)
applied=0
ok=0
old=(config/app.php src/Application.php src/Auth/AuthService.php src/Admin/AdminPanel.php)
new=(src/ProductAnalytics/ActivitySpool.php src/ProductAnalytics/AdminView.php src/ProductAnalytics/ArchiveStore.php src/ProductAnalytics/Collector.php src/ProductAnalytics/HourlyJob.php src/ProductAnalytics/Metrics.php cron/product-analytics-hourly.php migrations/024_product_analytics.sql)
mirror(){ runuser -u celikom-mirror -- git --git-dir="$MIRROR" "$@"; }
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
[[ ! -e "$BACKUP" && ! -L "$BACKUP" ]]
nginx -t
nginx -T > "$STAGE/nginx.txt" 2>/dev/null
grep -Fq "root $APP/public;" "$STAGE/nginx.txt"
grep -Fq 'fastcgi_pass unix:/run/php/php8.3-fpm.sock;' "$STAGE/nginx.txt"
systemctl is-active --quiet nginx.service
systemctl is-active --quiet php8.3-fpm.service
smoke
cp "$STAGE/config.json" "$STAGE/config-before.json"
for attempt in {1..12}; do if mirror cat-file -e "$SOURCE^{commit}" 2>/dev/null; then break; fi; sleep 5; done
mirror cat-file -e "$SOURCE^{commit}"
mirror cat-file -e "$BASE^{commit}"
# Never clobber a production-only patch. Check the exact old and new paths first.
for f in "${old[@]}"; do
 [[ -f "$APP/$f" && ! -L "$APP/$f" ]]
 expected=$(mirror rev-parse "$BASE:server/$f")
 actual=$(git hash-object "$APP/$f")
 if [[ "$actual" != "$expected" ]]; then echo "PRODUCT_ANALYTICS_BASE_DRIFT $f $actual $expected"; exit 65; fi
done
for f in "${new[@]}"; do [[ ! -e "$APP/$f" && ! -L "$APP/$f" ]] || { echo "PRODUCT_ANALYTICS_UNEXPECTED_EXISTING $f"; exit 65; }; done
[[ ! -e "$APP/src/ProductAnalytics" && ! -L "$APP/src/ProductAnalytics" ]]
if grep -Eq '^\s*(FEATURE_PRODUCT_ANALYTICS|PRODUCT_ANALYTICS_DIR|PRODUCT_ANALYTICS_DOWNLOAD_LOG)\s*=' "$APP/.env"; then
 echo PRODUCT_ANALYTICS_EXISTING_ENV_REVIEW; exit 65
fi
for f in "${old[@]}" "${new[@]}"; do
 mkdir -p "$STAGE/files/$(dirname "$f")"
 mirror show "$SOURCE:server/$f" > "$STAGE/files/$f"
 [[ "$(git hash-object "$STAGE/files/$f")" == "$(mirror rev-parse "$SOURCE:server/$f")" ]]
 if [[ "$f" == *.php ]]; then php -l "$STAGE/files/$f"; fi
done
# Verify all previous migrations are already applied byte-for-byte; never run unforeseen migrations.
read -r DB_NAME < <(runuser -u www-data -- php -r 'require $argv[1]."/bootstrap.php";$p=Celikom\Database\Connection::open(require $argv[1]."/config/app.php");echo $p->query("SELECT DATABASE()")->fetchColumn(),PHP_EOL;' "$APP")
[[ "$DB_NAME" == celikom_cutover_20261124 ]]
runuser -u www-data -- php -r '
 require $argv[1]."/bootstrap.php";$p=Celikom\Database\Connection::open(require $argv[1]."/config/app.php");
 foreach(glob($argv[1]."/migrations/*.sql") as $f){$q=$p->prepare("SELECT sha256 FROM schema_migrations WHERE version=?");$q->execute([basename($f)]);$h=$q->fetchColumn();if(!is_string($h)||!hash_equals($h,hash_file("sha256",$f)))exit(4);}
 $q=$p->query("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name IN (\x27product_activity_days\x27,\x27product_download_days\x27,\x27product_download_offsets\x27)");if((int)$q->fetchColumn()!==0)exit(5);
 echo "PRIOR_MIGRATIONS_AND_NEW_TABLE_ABSENCE_PASS\n";
' "$APP"
# Exact old files and private consistent database backup.
mkdir -m 700 "$BACKUP"
for f in "${old[@]}"; do mkdir -p "$BACKUP/$(dirname "$f")"; cp -a -- "$APP/$f" "$BACKUP/$f"; done
cp -a -- "$APP/.env" "$BACKUP/api.env"
CTR=celikom-mdb-check-20261122
[[ "$(docker inspect --format '{{.State.Running}}' "$CTR")" == true ]]
docker exec "$CTR" sh -c '
 if [ -n "${MARIADB_ROOT_PASSWORD_FILE:-}" ]; then MYSQL_PWD=$(cat "$MARIADB_ROOT_PASSWORD_FILE")
 elif [ -n "${MYSQL_ROOT_PASSWORD_FILE:-}" ]; then MYSQL_PWD=$(cat "$MYSQL_ROOT_PASSWORD_FILE")
 elif [ -n "${MARIADB_ROOT_PASSWORD:-}" ]; then MYSQL_PWD=$MARIADB_ROOT_PASSWORD
 else exit 2; fi
 export MYSQL_PWD
 exec mariadb-dump --single-transaction --quick --skip-lock-tables --routines --events --triggers -uroot "$1"
' sh "$DB_NAME" | gzip -c > "$BACKUP/db-before.sql.gz"
gzip -t "$BACKUP/db-before.sql.gz"
test -s "$BACKUP/db-before.sql.gz"
echo PRODUCT_ANALYTICS_PRIVATE_BACKUP_VERIFIED
applied=1
# Install new class files and migration before changing any existing caller.
ref="$APP/src/Auth/AuthService.php"
install -d -o "$(stat -c %u "$APP/src/Auth")" -g "$(stat -c %g "$APP/src/Auth")" -m "$(stat -c %a "$APP/src/Auth")" "$APP/src/ProductAnalytics"
for f in "${new[@]}" "${old[@]}"; do
 target="$APP/$f"
 mode=$(stat -c %a "$ref"); uid=$(stat -c %u "$ref"); gid=$(stat -c %g "$ref")
 if [[ -f "$target" ]]; then mode=$(stat -c %a "$target"); uid=$(stat -c %u "$target"); gid=$(stat -c %g "$target"); fi
 temp=$(mktemp "$(dirname "$target")/.product-install-XXXXXXXX")
 install -o "$uid" -g "$gid" -m "$mode" "$STAGE/files/$f" "$temp"
 mv -fT -- "$temp" "$target"
 [[ "$(git hash-object "$target")" == "$(mirror rev-parse "$SOURCE:server/$f")" ]]
done
# Append only the new independent OFF flag. Preserve the existing env and mode atomically.
temp=$(mktemp "$APP/.product-env-XXXXXXXX")
cp -a -- "$APP/.env" "$temp"
printf '\nFEATURE_PRODUCT_ANALYTICS=0\nPRODUCT_ANALYTICS_DIR=/srv/celikom-product-analytics\nPRODUCT_ANALYTICS_DOWNLOAD_LOG=/var/log/celikom-product/downloads.log\n' >> "$temp"
mv -fT "$temp" "$APP/.env"
runuser -u www-data -- php "$APP/bin/migrate.php"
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
