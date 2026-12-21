#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
: "${CELIKOM_A1_GH_READ_TOKEN:?A1 protected approval token missing}"
[[ "$(id -u)" == 0 ]]
MIRROR=/home/celikom-mirror/github-mirror.git
CONSUMER=/usr/local/lib/celikom-android-a1/consumer.py
EXPECTED_BLOB=dcd5420d5470c254f584adefdb50863847f83422
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
[[ -f "$CONSUMER" && ! -L "$CONSUMER" ]]
[[ "$(stat -c '%u' "$CONSUMER")" == 0 ]]
[[ "$(git hash-object "$CONSUMER")" == "$EXPECTED_BLOB" ]]
[[ -d /srv/celikom/ci-runner/runner/celikom-a1-497-spool ]]
systemctl start celikom-mirror-sync.service
python3 - <<'PY'
import json,subprocess
mirror='/home/celikom-mirror/github-mirror.git'
raw=subprocess.run([
 '/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,
 'show','refs/heads/main:.github/release/android-a1-customer-stable.json'
],check=True,capture_output=True,timeout=30).stdout
marker=json.loads(raw)
expected=json.loads(r'''{"schema":1,"channel":"stable","approved":{"version_code":24025629,"sha256":"59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228","source_run":50803471921,"approval_run":50811633469,"owner_accepted":true}}''')
assert marker==expected, 'A1_497_ROOT_MARKER_NOT_EXACT'
print('A1_497_ROOT_MAIN_MARKER_EXACTLY_PINNED')
PY
CELIKOM_A1_GH_READ_TOKEN="$CELIKOM_A1_GH_READ_TOKEN" /usr/bin/python3 "$CONSUMER"
unset CELIKOM_A1_GH_READ_TOKEN
echo A1_497_ROOT_PROMOTION_INVOCATION_COMPLETE
