#!/bin/bash
# A1-497: read-only audit of existing Floki server (no secrets or APK bytes).
# A1-506: post-owner-approval read-only audit of mirror, root receipt, consumer and public stable state.
set -Eeuo pipefail
for path in /srv/celikom-releases /srv/celikom-releases/public /srv/celikom-releases/owner-downloads /srv/celikom-releases/public/windows-customer-stable /srv/celikom-releases/public/android-a1-stable /srv/celikom-releases/public/android-ota-stable /etc/nginx/sites-enabled/celikom-site-https; do
  if test -e "$path"; then
    stat -c "A1_497_REMOTE_PRESENT path=%n type=%F uid=%u mode=%a" "$path"
  else
    printf 'A1_497_REMOTE_MISSING path=%s\n' "$path"
  fi
done
conf=/etc/nginx/sites-enabled/celikom-site-https
if test -r "$conf"; then
  for name in 'windows-stable-production' 'CELIKOM OWNER DOWNLOADS' 'LEGACY ANDROID' 'windows-customer-stable' 'location = /downloads/android/' 'location = /updates/android/' 'location = /downloads/windows/'; do
    if grep -Fq "$name" "$conf"; then echo "A1_497_REMOTE_NGINX_MARKER_PRESENT $name"; else echo "A1_497_REMOTE_NGINX_MARKER_MISSING $name"; fi
  done
fi
for svc in celikom-android-customer-stable.timer celikom-android-stable-owner.timer celikom-windows-signed-root-consumer.timer; do
  printf 'A1_497_REMOTE_TIMER %s %s\n' "$svc" "$(systemctl is-active "$svc" 2>/dev/null || true)"
done

echo A1_497_DEEP_PREFLIGHT_START
/usr/sbin/nginx -t >/dev/null 2>&1 && echo A1_497_NGINX_SYNTAX_PASS
for p in \
  /srv/celikom/ci-runner/runner \
  /srv/celikom/ci-runner/runner/celikom-a1-497-spool \
  /srv/celikom-releases/private \
  /srv/celikom-releases/private/android-a1 \
  /srv/celikom-releases/public/android-a1-stable \
  /root/celikom-secrets \
  /etc/nginx/celikom-a1-owner.htpasswd \
  /usr/local/lib/celikom-android-a1/consumer.py \
  /etc/systemd/system/celikom-android-a1-497.timer \
  /srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php \
  /srv/celikom-site/public_html/admin/index.php; do
  if test -e "$p" || test -L "$p"; then
    stat -c 'A1_497_GATE path=%n kind=%F owner=%U:%G mode=%a' "$p"
  else
    printf 'A1_497_GATE_MISSING path=%s\n' "$p"
  fi
done
conf=/etc/nginx/sites-available/celikom-site-https
for marker in \
  '    # END CELIKOM OWNER DOWNLOADS' \
  'auth_basic "CELIKOM private review";' \
  'auth_basic_user_file' \
  'location = /downloads/windows/CELIKOM-Windows-latest.exe'; do
  if grep -Fq "$marker" "$conf"; then echo A1_497_INSTALL_MARKER_PRESENT; else echo A1_497_INSTALL_MARKER_MISSING; fi
done
if test -e /srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php; then
  sha256sum /srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php | awk '{print "A1_497_LIVE_RENDERER_SHA256="$1}'
fi
if test -e /srv/celikom-site/public_html/admin/index.php; then
  sha256sum /srv/celikom-site/public_html/admin/index.php | awk '{print "A1_497_LIVE_ADMIN_SHA256="$1}'
fi
for endpoint in \
  / \
  /downloads/android/a1-owner/latest.apk \
  /updates/android/a1-stable.json \
  /downloads/windows/CELIKOM-Windows-stable.exe; do
  code=$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' "https://celikom.com$endpoint" || true)
  printf 'A1_497_LOCAL_HTTPS path=%s status=%s\n' "$endpoint" "$code"
done
printf 'A1_497_MIRROR_FEATURE_SHA='
git -c safe.directory=/home/celikom-mirror/github-mirror.git --git-dir=/home/celikom-mirror/github-mirror.git rev-parse --verify refs/heads/feature/android-main-update-center-20261220
echo A1_497_DEEP_PREFLIGHT_DONE

echo A1_497_NGINX_ERROR_DIRECTIVES
sed -n '1,240p' /etc/nginx/sites-available/celikom-site-https | grep -nE '(^|[[:space:]])(error_page|try_files|auth_basic|listen|server_name|root|alias|location)[[:space:]]|location[[:space:]]~' || true
for endpoint in /updates/android/a1-stable.json /downloads/windows/CELIKOM-Windows-stable.exe; do
  code=$(curl -sS --max-time 12 --resolve celikom.com:443:127.0.0.1 -o /dev/null -w '%{http_code}' "https://celikom.com$endpoint" || true)
  printf 'A1_497_LOOPBACK_HTTPS path=%s status=%s\n' "$endpoint" "$code"
done

echo A1_497_SITE_AND_MIRROR_PREFLIGHT
BASE=63bbdad596a6255f78f6632d1e3930e0f85583af
MIRROR=/home/celikom-mirror/github-mirror.git
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$BASE^{commit}" 2>/dev/null; then
  git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$BASE:website/public/admin/index.php" | sha256sum | awk '{print "A1_497_REVIEWED_BASELINE_ADMIN_SHA256="$1}'
fi
if runuser -u celikom-site -- test -r /srv/celikom-releases/owner-downloads/a1-owner.json; then
  echo A1_497_SITE_OWNER_METADATA_READABLE
else
  echo A1_497_SITE_OWNER_METADATA_NOT_READABLE
fi
for target in celikom-mirror-sync.service celikom-android-a1-497.service celikom-android-a1-497.timer; do
  systemctl show "$target" -p Id -p ActiveState -p Result -p ExecMainStatus --no-pager
done

echo A1_497_ROOT_CANDIDATE_INSPECTION
consumer=/usr/local/lib/celikom-android-a1/consumer.py
if test -f "$consumer" && test ! -L "$consumer"; then
  stat -c 'A1_497_ROOT_CONSUMER owner=%u:%g mode=%a size=%s' "$consumer"
  sha256sum "$consumer" | awk '{print "A1_497_ROOT_CONSUMER_SHA256="$1}'
else
  echo A1_497_ROOT_CONSUMER_MISSING
fi
for unit in celikom-android-a1-497.service celikom-android-a1-497.timer; do
  printf 'A1_497_ROOT_UNIT_ACTIVE %s %s\n' "$unit" "$(systemctl is-active "$unit" 2>/dev/null || true)"
done
MIRROR=/home/celikom-mirror/github-mirror.git
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e 'refs/heads/main:.github/scripts/floki-a1-497-release-root.py' 2>/dev/null; then
  git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/scripts/floki-a1-497-release-root.py' | sha256sum | awk '{print "A1_497_MIRROR_MAIN_ROOT_CONSUMER_SHA256="$1}'
else
  echo A1_497_MIRROR_MAIN_ROOT_CONSUMER_MISSING
fi
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main | sed 's/^/A1_497_MIRROR_MAIN_COMMIT=/'
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/release/android-a1-customer-stable.json' | python3 -c 'import json,sys; d=json.load(sys.stdin); a=d.get("approved"); print("A1_497_MIRROR_APPROVAL_MARKER", "null" if a is None else str(a.get("version_code"))+" "+str(a.get("source_run")))'
echo A1_497_ROOT_SPOOL_ALL_MEMBERS
find /srv/celikom/ci-runner/runner/celikom-a1-497-spool -mindepth 1 -maxdepth 1 ! -name receipts -printf 'A1_497_ROOT_SPOOL_MEMBER %f %u:%g %m\\n'
find /srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts -mindepth 1 -maxdepth 1 -type f -printf 'A1_497_ROOT_RECEIPT_MEMBER %f %u:%g %m %s bytes\\n'
candidate='a1-24025637-2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d'
receipt="/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/$candidate.json"
if test -f "$receipt" && test ! -L "$receipt"; then
  stat -c 'A1_497_ROOT_RECEIPT owner=%u:%g mode=%a size=%s' "$receipt"
  python3 - "$receipt" <<'PYRECEIPT'
import json,sys
d=json.load(open(sys.argv[1]))
for k in ('schema','channel','https_verified','version_code','sha256','size','source_run','source_commit'):
 print('A1_497_ROOT_RECEIPT_FIELD',k,d.get(k))
PYRECEIPT
else
  echo A1_497_ROOT_RECEIPT_MISSING
fi
folder="/srv/celikom/ci-runner/runner/celikom-a1-497-spool/$candidate"
if test -d "$folder" && test ! -L "$folder"; then
  stat -c 'A1_497_ROOT_SPOOL_FOLDER owner=%u:%g mode=%a' "$folder"
  find "$folder" -maxdepth 1 -type f -printf 'A1_497_ROOT_SPOOL_FILE %f %u:%g %m %s bytes\\n'
else
  echo A1_497_ROOT_SPOOL_FOLDER_MISSING
fi
runner_folder="/home/runner/celikom-a1-497-spool/$candidate"
if test -d "$runner_folder" && test ! -L "$runner_folder"; then
  stat -c 'A1_497_HOST_RUNNER_SPOOL_FOLDER owner=%u:%g mode=%a' "$runner_folder"
  find "$runner_folder" -maxdepth 1 -type f -printf 'A1_497_HOST_RUNNER_SPOOL_FILE %f %u:%g %m %s bytes\\n'
else
  echo A1_497_HOST_RUNNER_SPOOL_FOLDER_MISSING
fi
runner_receipt="/home/runner/celikom-a1-497-spool/receipts/$candidate.json"
if test -f "$runner_receipt" && test ! -L "$runner_receipt"; then
  stat -c 'A1_497_HOST_RUNNER_RECEIPT owner=%u:%g mode=%a size=%s' "$runner_receipt"
else
  echo A1_497_HOST_RUNNER_RECEIPT_MISSING
fi
if test -f /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk; then
  sha256sum /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk | awk '{print "A1_497_PRIVATE_OWNER_LATEST_SHA256="$1}'
fi

echo A1_497_SITE_INSTALL_BLOCKER_INVENTORY
for cmd in getfacl setfacl runuser php; do if command -v "$cmd" >/dev/null; then echo "A1_497_CMD_PRESENT $cmd"; else echo "A1_497_CMD_MISSING $cmd"; fi; done
MIRROR=/home/celikom-mirror/github-mirror.git
SOURCE=1e7d3a20ca6a74b46cd1865d89e5912e5d0e45ad
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$SOURCE^{commit}"; then echo A1_497_SITE_SOURCE_PRESENT; else echo A1_497_SITE_SOURCE_MISSING; fi
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" merge-base --is-ancestor "$SOURCE" refs/heads/feature/android-main-update-center-20261220; then echo A1_497_SITE_SOURCE_TRUSTED; else echo A1_497_SITE_SOURCE_NOT_TRUSTED; fi

echo A1_497_POST_ROOT_CONSUMER_UPDATE_HASH_AUDIT
