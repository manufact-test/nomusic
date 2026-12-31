#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin

APP=/srv/celikom/app/staging-20261122
SUPPORT="$APP/src/Support"
MIRROR=/home/celikom-mirror/github-mirror.git
SOURCE_COMMIT=06c57225dc50fad0133e34f0974d49152cd9b660
BASE_COMMIT=c95c837f77e85bc8c6e986b6babe1acc89894023
BACKUP="/root/celikom-a1-616-backup-$SOURCE_COMMIT"
STAGE="$(mktemp -d /root/celikom-a1-616-stage-XXXXXXXX)"
ok=0

rollback() {
  rc=$?
  if [[ "$ok" != 1 ]]; then
    echo A1_616_DEPLOY_ROLLBACK_START
    if [[ -d "$BACKUP" ]]; then
      cp -a "$BACKUP/SongReport.php" "$SUPPORT/SongReport.php" || true
      cp -a "$BACKUP/SupportService.php" "$SUPPORT/SupportService.php" || true
      if [[ -f "$BACKUP/AndroidSupportDiagnostics.was-absent" ]]; then
        rm -f -- "$SUPPORT/AndroidSupportDiagnostics.php" || true
      elif [[ -f "$BACKUP/AndroidSupportDiagnostics.php" ]]; then
        cp -a "$BACKUP/AndroidSupportDiagnostics.php" "$SUPPORT/AndroidSupportDiagnostics.php" || true
      fi
      systemctl reload-or-restart php8.3-fpm.service || true
      echo A1_616_DEPLOY_ROLLBACK_ATTEMPTED
    fi
  fi
  rm -rf -- "$STAGE"
  exit "$rc"
}
trap rollback EXIT

[[ "$(id -u)" == 0 ]] || { echo A1_616_DEPLOY_NOT_ROOT; exit 64; }
[[ -d "$APP" && ! -L "$APP" && -d "$SUPPORT" && ! -L "$SUPPORT" ]]
[[ -d "$APP/public" && ! -L "$APP/public" ]]
nginx -t
nginx -T 2>/dev/null | grep -Fq "listen 127.0.0.1:8081;"
nginx -T 2>/dev/null | grep -Fq "root $APP/public;"
nginx -T 2>/dev/null | grep -Fq "fastcgi_pass unix:/run/php/php8.3-fpm.sock;"
systemctl is-active --quiet nginx.service
systemctl is-active --quiet php8.3-fpm.service

# Refuse to overwrite any live drift. The two existing files must still be the
# exact pre-PR main blobs; the new class must not already exist.
[[ "$(git hash-object "$SUPPORT/SongReport.php")" == 6df9b8baf4549046c72a349d1255b6feace46356 ]]
[[ "$(git hash-object "$SUPPORT/SupportService.php")" == 3cb62a374f1cc7cf8987b2a617b047ace17c7d39 ]]
[[ ! -e "$SUPPORT/AndroidSupportDiagnostics.php" && ! -L "$SUPPORT/AndroidSupportDiagnostics.php" ]]
[[ ! -e "$BACKUP" && ! -L "$BACKUP" ]]

# Pull only the three reviewed blobs from the exact merged PR commit.
runuser -u celikom-mirror -- git --git-dir="$MIRROR" cat-file -e "$SOURCE_COMMIT^{commit}"
while read -r name expected; do
  path="server/src/Support/$name"
  actual="$(runuser -u celikom-mirror -- git --git-dir="$MIRROR" rev-parse "$SOURCE_COMMIT:$path")"
  [[ "$actual" == "$expected" ]] || { echo "A1_616_SOURCE_BLOB_MISMATCH $name"; exit 65; }
  runuser -u celikom-mirror -- git --git-dir="$MIRROR" show "$SOURCE_COMMIT:$path" > "$STAGE/$name"
  [[ "$(git hash-object "$STAGE/$name")" == "$expected" ]] || { echo "A1_616_STAGED_BLOB_MISMATCH $name"; exit 65; }
  php -l "$STAGE/$name"
done <<'FILES'
AndroidSupportDiagnostics.php b7ddf0fd5395701c5754b3b7f1e94e5416acdd84
SongReport.php 8d35af7e1a904ff1d48f43dbbb61941df988a8b5
SupportService.php b5c778440a7a5b75f4199af0fd526c16007e6043
FILES

mkdir -m 700 "$BACKUP"
cp -a "$SUPPORT/SongReport.php" "$BACKUP/SongReport.php"
cp -a "$SUPPORT/SupportService.php" "$BACKUP/SupportService.php"
printf 'absent-before-A1-616\n' > "$BACKUP/AndroidSupportDiagnostics.was-absent"
chmod 600 "$BACKUP/AndroidSupportDiagnostics.was-absent"

owner="$(stat -c %u "$SUPPORT/SongReport.php")"
group="$(stat -c %g "$SUPPORT/SongReport.php")"
mode="$(stat -c %a "$SUPPORT/SongReport.php")"
install_one() {
  source="$1"
  target="$2"
  tmp="$(mktemp "$SUPPORT/.a1-616-install-XXXXXXXX")"
  if ! install -o "$owner" -g "$group" -m "$mode" "$source" "$tmp"; then
    rm -f -- "$tmp"
    return 1
  fi
  if ! mv -f -- "$tmp" "$target"; then
    rm -f -- "$tmp"
    return 1
  fi
}

echo A1_616_DEPLOY_EXACT_THREE_SUPPORT_FILES_START
# Add the new class first, then the compatible normalizer, then activate it
# from SupportService last. All are backed up and rolled back as one operation.
install_one "$STAGE/AndroidSupportDiagnostics.php" "$SUPPORT/AndroidSupportDiagnostics.php"
install_one "$STAGE/SongReport.php" "$SUPPORT/SongReport.php"
install_one "$STAGE/SupportService.php" "$SUPPORT/SupportService.php"

for item in   "AndroidSupportDiagnostics.php b7ddf0fd5395701c5754b3b7f1e94e5416acdd84"   "SongReport.php 8d35af7e1a904ff1d48f43dbbb61941df988a8b5"   "SupportService.php b5c778440a7a5b75f4199af0fd526c16007e6043"; do
  read -r name expected <<< "$item"
  file="$SUPPORT/$name"
  [[ -f "$file" && ! -L "$file" ]]
  [[ "$(git hash-object "$file")" == "$expected" ]] || { echo "A1_616_LIVE_BLOB_MISMATCH $name"; exit 66; }
  php -l "$file"
  [[ "$(stat -c '%u:%g:%a' "$file")" == "$owner:$group:$mode" ]]
done

systemctl reload-or-restart php8.3-fpm.service
systemctl is-active --quiet php8.3-fpm.service
nginx -t

health_code="$(curl -sS --max-time 15 -o "$STAGE/health.json" -w '%{http_code}' https://api.celikom.com/api/v1/health)"
[[ "$health_code" == 200 ]] || { echo "A1_616_API_HEALTH_HTTP_$health_code"; exit 67; }
php -r '$v=json_decode(file_get_contents($argv[1]),true); if(!is_array($v)||($v["status"]??null)!=="ok"||($v["service"]??null)!=="celikom-api") exit(1); echo "A1_616_API_HEALTH_JSON_OK\n";' "$STAGE/health.json"

config_code="$(curl -sS --max-time 15 -o "$STAGE/config.json" -w '%{http_code}' https://api.celikom.com/api/v1/config)"
[[ "$config_code" == 200 ]] || { echo "A1_616_API_CONFIG_HTTP_$config_code"; exit 68; }
auth_code="$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' https://api.celikom.com/api/v1/auth/me)"
[[ "$auth_code" == 401 ]] || { echo "A1_616_API_AUTH_BOUNDARY_HTTP_$auth_code"; exit 69; }
resolve_code="$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' 'https://api.celikom.com/api/v1/resolve?service=yandex&track_id=144530503')"
[[ "$resolve_code" == 401 ]] || { echo "A1_616_API_RESOLVE_BOUNDARY_HTTP_$resolve_code"; exit 70; }

ok=1
trap - EXIT
rm -rf -- "$STAGE"
echo A1_616_DB_MIGRATIONS_NOT_RUN
echo A1_616_EXISTING_TICKETS_AND_DATABASE_UNTOUCHED
echo A1_616_API_HEALTH_CONFIG_AUTH_RESOLVE_SMOKE_PASS
echo "A1_616_ROLLBACK_BACKUP=$BACKUP"
echo FLOKI_A1_616_SERVER_DEPLOY_OK
