#!/bin/bash
# Re-run with Yandex Web API, HitMoz mirrors, Hitmos.fm, and duration-matched audio sources.
# Pin scanner and manifest from the same immutable main commit; retry after prior pin mismatch.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin

[[ "$(id -u)" == "0" ]] || { echo CELIKOM_CATALOG_SCAN_ROOT_REQUIRED; exit 70; }

APP="/srv/celikom/app/staging-20261122"
DATA_DIR="/srv/celikom/data"
LEDGER_DIR="$DATA_DIR/celikom-music-import-ledger"
LOCK_DIR="/run/lock"
SCAN_COMMIT="ded0fc101bbad07c5ceb1f25791c978a52addddb"
SCANNER_BLOB="5a56a3546857484975fffc9ad41387e20923e5a9"
MANIFEST_BLOB="54b9ed3f08a87cc8aca5c104eb8b5532d89a617f"

mkdir -p "$LOCK_DIR"
exec 8>"$LOCK_DIR/celikom-music-batch-import.lock"
flock -n 8 || { echo CELIKOM_CATALOG_SCAN_BATCH_IMPORT_BUSY; exit 75; }
exec 9>"$LOCK_DIR/celikom-music-catalog-readonly.lock"
flock -n 9 || { echo CELIKOM_CATALOG_SCAN_ALREADY_RUNNING; exit 75; }

[[ -d "$APP" && ! -L "$APP" && -f "$APP/bootstrap.php" && ! -L "$APP/bootstrap.php" ]] || {
  echo CELIKOM_CATALOG_SCAN_APP_NOT_FOUND
  exit 71
}
[[ -d "$DATA_DIR" && ! -L "$DATA_DIR" ]] || { echo CELIKOM_CATALOG_SCAN_DATA_DIR_INVALID; exit 72; }
[[ -d "$LEDGER_DIR" && ! -L "$LEDGER_DIR" ]] || { echo CELIKOM_CATALOG_SCAN_LEDGER_DIR_INVALID; exit 73; }
for file in exceptions.json batches.json remaining.json initialized.flag; do
  [[ -f "$LEDGER_DIR/$file" && ! -L "$LEDGER_DIR/$file" ]] || {
    echo "CELIKOM_CATALOG_SCAN_LEDGER_FILE_MISSING=$file"
    exit 74
  }
done

free_kb="$(df -Pk "$DATA_DIR" | awk 'NR==2 {print $4}')"
[[ "$free_kb" =~ ^[0-9]+$ && "$free_kb" -ge 1000000 ]] || {
  echo CELIKOM_CATALOG_SCAN_INSUFFICIENT_FREE_SPACE
  exit 76
}

stage="$(mktemp -d "$DATA_DIR/.celikom-music-catalog-readonly.XXXXXXXX")"
cleanup() {
  if [[ -n "$stage" && "$stage" == "$DATA_DIR"/.celikom-music-catalog-readonly.* ]]; then
    rm -rf -- "$stage"
  fi
}
trap cleanup EXIT
chmod 700 "$stage"

fetch_verified_raw() {
  local url="$1" destination="$2" expected="$3" ip actual
  for ip in 185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133; do
    rm -f -- "$destination"
    if /usr/bin/curl --silent --show-error --location --max-redirs 8 \
      --connect-timeout 12 --max-time 60 --proto =https --proto-redir =https \
      --resolve "raw.githubusercontent.com:443:$ip" \
      --output "$destination" --fail "$url" 2>"$destination.stderr"; then
      actual="$(python3 - "$destination" <<'PY'
import hashlib, pathlib, sys
p = pathlib.Path(sys.argv[1])
data = p.read_bytes()
print(hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest())
PY
)"
      if [[ "$actual" == "$expected" ]]; then
        rm -f -- "$destination.stderr"
        return 0
      fi
    fi
  done
  echo "CELIKOM_CATALOG_SCAN_PINNED_DOWNLOAD_FAILED=$url"
  return 1
}

fetch_verified_raw \
  "https://raw.githubusercontent.com/manufact-test/nomusic/$SCAN_COMMIT/.github/deploy/celikom-music-catalog-readonly-scan.php" \
  "$stage/scanner.php" "$SCANNER_BLOB"
fetch_verified_raw \
  "https://raw.githubusercontent.com/manufact-test/nomusic/$SCAN_COMMIT/docs/music/CELIKOM-MUSIC-CATALOG-SCAN-REQUEST-20261201.json" \
  "$stage/manifest.json" "$MANIFEST_BLOB"

cp -- "$LEDGER_DIR/exceptions.json" "$stage/exceptions.json"
cp -- "$LEDGER_DIR/batches.json" "$stage/batches.json"
cp -- "$LEDGER_DIR/remaining.json" "$stage/remaining.json"
chown -R www-data:www-data "$stage"
chmod 600 "$stage/"*.json "$stage/scanner.php"

php -l "$stage/scanner.php"
echo CELIKOM_CATALOG_SCAN_READ_ONLY_BEGIN
runuser -u www-data -- php "$stage/scanner.php" "$APP" "$stage" \
  "$stage/manifest.json" "$stage/exceptions.json" "$stage/batches.json" "$stage/remaining.json"
echo CELIKOM_CATALOG_SCAN_READ_ONLY_END
