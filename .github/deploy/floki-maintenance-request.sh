#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || { echo FLOKI_PREFLIGHT_NOT_ROOT; exit 64; }
echo FLOKI_A1_616_READ_ONLY_PREFLIGHT_START
for unit in nginx php8.3-fpm; do
  systemctl is-active --quiet "$unit"
  echo "SERVICE_ACTIVE $unit"
done
nginx -t
echo NGINX_CONFIG_OK
nginx -T 2>/dev/null | awk '
  /server_name api.celikom.com/ { print; remaining=24; next }
  remaining>0 && /(root |fastcgi_param SCRIPT_FILENAME|fastcgi_pass|include )/ { print }
  remaining>0 { remaining-- }
'
echo API_APP_ROOT_CANDIDATES
if [[ -d /srv/celikom/app && ! -L /srv/celikom/app ]]; then
  find /srv/celikom/app -maxdepth 6 -type f -path '*/src/Support/SupportService.php' -print
else
  echo CELIKOM_APP_DIRECTORY_NOT_FOUND
fi
echo API_SUPPORT_FILE_HASHES
for root in /srv/celikom/app/staging-20261122; do
  if [[ -d "$root" && ! -L "$root" ]]; then
    for name in AndroidSupportDiagnostics.php SongReport.php SupportService.php; do
      file="$root/src/Support/$name"
      if [[ -f "$file" && ! -L "$file" ]]; then
        stat -c 'FILE %n owner=%u:%g mode=%a size=%s' "$file"
        sha256sum "$file"
      else
        echo "FILE_MISSING_OR_LINK $file"
      fi
    done
  fi
done
health="$(curl -fsS --max-time 15 https://api.celikom.com/api/v1/health)"
printf '%s' "$health" | php -r '$v=json_decode(stream_get_contents(STDIN),true); if(!is_array($v)||($v["status"]??null)!=="ok"||($v["service"]??null)!=="celikom-api") exit(1); echo "API_HEALTH_JSON_OK\n";'
curl -fsS --max-time 15 https://api.celikom.com/api/v1/config >/dev/null
echo API_CONFIG_HTTP_200
auth="$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' https://api.celikom.com/api/v1/auth/me)"
[[ "$auth" == 401 ]] && echo API_AUTH_BOUNDARY_HTTP_401
resolve="$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' 'https://api.celikom.com/api/v1/resolve?service=yandex&track_id=144530503')"
[[ "$resolve" == 401 ]] && echo API_RESOLVE_BOUNDARY_HTTP_401
echo FLOKI_A1_616_READ_ONLY_PREFLIGHT_COMPLETE
