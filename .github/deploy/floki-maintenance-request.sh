#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
app=/srv/celikom/app/staging-20261122
one="$app/src/Application.php"
two="$app/src/Application/TrackUploadStatusService.php"
for p in "$app" "$app/src" "$app/src/Application" "$one" "$two"; do
  [[ ! -L "$p" && -e "$p" ]] || { echo STATUS_PREFLIGHT_BAD_PATH; exit 64; }
done
[[ -f "$one" && -f "$two" ]] || exit 64
php -l "$one" >/dev/null
php -l "$two" >/dev/null
echo "STATUS_PREFLIGHT_APP_GIT_BLOB=$(git hash-object "$one")"
echo "STATUS_PREFLIGHT_SERVICE_GIT_BLOB=$(git hash-object "$two")"
python3 - "$one" "$two" <<'PY'
from pathlib import Path
import sys
a=Path(sys.argv[1]).read_text()
b=Path(sys.argv[2]).read_text()
assert "class Application" in a and "TrackUploadStatusService" in a
assert a.count("if ($method === 'GET' && $path === '/api/v1/tracks/version-status') {")==1
assert a.count("if ($method === 'GET' && $path === '/api/v1/tracks/upload-status') {")==1
assert b.count("public function state(string $service, string $trackId): array")==1
print("STATUS_PREFLIGHT_VERSION_ROUTE_PRESENT")
print("STATUS_PREFLIGHT_METADATA_ROUTE_EXISTS=", "/api/v1/tracks/version-status-by-metadata" in a)
print("STATUS_PREFLIGHT_METADATA_METHOD_EXISTS=", "function resolveMetadata" in b)
print("STATUS_PREFLIGHT_AUDIO_AND_REQUEST_STATUS_PRESENT=", "request_status" in b)
PY
for path in '/api/v1/health' '/api/v1/tracks/version-status?service=yandex&track_id=1' '/api/v1/tracks/version-status-by-metadata?service=yandex&title=Test&artist=Test&album=Test&duration_ms=180000'; do
  code=$(curl -sS --max-time 12 -o /dev/null -w '%{http_code}' "https://api.celikom.com$path")
  echo "STATUS_PREFLIGHT_HTTP=$code"
done
echo STATUS_PREFLIGHT_READONLY_PASS
