#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]]
echo FLOKI_A1_616_INTERNAL_API_NGINX_MAP_START
nginx -T 2>/dev/null | grep -n -B 6 -A 30 'listen 127.0.0.1:8081'
echo FLOKI_A1_616_INTERNAL_API_NGINX_MAP_COMPLETE
