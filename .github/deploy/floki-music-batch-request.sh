#!/bin/bash
# Owner-authorized upload of 91 validated MP3 candidates as pending admin replacements.
# No automatic approval, activation, or rights confirmation.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || { echo CELIKOM_READY91_REQUEST_ROOT_REQUIRED; exit 64; }

MODE=IMPORT_READY_91
EXPECTED=91
ENGINE_COMMIT=d7d6e28e2ac67da3e10520fa36125dcb866076f3
ENGINE_BLOB=2648c2efb0a07a6902a70995cd7984a2ecb7c74d
ENGINE_PATH=.github/deploy/celikom-music-ready-91-engine-20261202.sh
ENGINE_URL="https://raw.githubusercontent.com/manufact-test/nomusic/$ENGINE_COMMIT/$ENGINE_PATH"

tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
ok=0
for ip in 185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133; do
  rm -f -- "$tmp/engine.sh"
  if curl --fail --silent --show-error --location --retry 1 --connect-timeout 10 --max-time 90 \
    --resolve "raw.githubusercontent.com:443:$ip" "$ENGINE_URL" -o "$tmp/engine.sh"; then
    ok=1
    break
  fi
done
[[ "$ok" == 1 && -f "$tmp/engine.sh" && ! -L "$tmp/engine.sh" ]] || { echo CELIKOM_READY91_ENGINE_FETCH_FAILED; exit 1; }
python3 - "$tmp/engine.sh" "$ENGINE_BLOB" <<'PY'
import hashlib,sys
data=open(sys.argv[1],"rb").read()
actual=hashlib.sha1(b"blob "+str(len(data)).encode("ascii")+b"\0"+data).hexdigest()
if actual!=sys.argv[2]: raise SystemExit("CELIKOM_READY91_ENGINE_BLOB_MISMATCH")
print("CELIKOM_READY91_ENGINE_PIN_OK")
PY
chmod 700 "$tmp/engine.sh"
bash -n "$tmp/engine.sh"
echo CELIKOM_READY91_ENGINE_SYNTAX_OK
bash "$tmp/engine.sh" "$MODE" "$EXPECTED"
