#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]]
echo FLOKI_A1_616_ACTIVE_ENTRYPOINT_MAP_START
nginx -T 2>/dev/null | grep -n -B 5 -A 35 'server_name api.celikom.com' | grep -E 'server_name|listen |root |alias |try_files|fastcgi|proxy_pass|include |index |return |location '
echo NGINX_API_CONFIG_MAP_END
echo API_PUBLIC_FILES
find /var/www/celikom-acme -maxdepth 2 -type f -printf '%u:%g %m %p\n' | sort | head -n 60
for file in /var/www/celikom-acme/index.php /srv/celikom/app/staging-20261122/public/index.php; do
  if [[ -f "$file" && ! -L "$file" ]]; then
    echo "ENTRYPOINT $file"
    grep -nE 'staging-20261122|bootstrap|require|include|SCRIPT_FILENAME|SupportService|public/index' "$file" | head -n 40 || true
    sha256sum "$file"
  fi
done
echo FLOKI_A1_616_ACTIVE_ENTRYPOINT_MAP_COMPLETE
