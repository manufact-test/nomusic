#!/bin/bash
# A1-497: read-only audit of existing Floki server (no secrets or APK bytes).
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
if test -f /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk; then
  sha256sum /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk | awk '{print "A1_497_PRIVATE_OWNER_LATEST_SHA256="$1}'
fi

echo A1_497_SITE_INSTALL_BLOCKER_INVENTORY
for cmd in getfacl setfacl runuser php; do if command -v "$cmd" >/dev/null; then echo "A1_497_CMD_PRESENT $cmd"; else echo "A1_497_CMD_MISSING $cmd"; fi; done
MIRROR=/home/celikom-mirror/github-mirror.git
SOURCE=1e7d3a20ca6a74b46cd1865d89e5912e5d0e45ad
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$SOURCE^{commit}"; then echo A1_497_SITE_SOURCE_PRESENT; else echo A1_497_SITE_SOURCE_MISSING; fi
if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" merge-base --is-ancestor "$SOURCE" refs/heads/feature/android-main-update-center-20261220; then echo A1_497_SITE_SOURCE_TRUSTED

echo A1_542_ROOT_POST_APPROVAL_AUDIT
id
MIRROR=/home/celikom-mirror/github-mirror.git
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main | sed 's/^/A1_542_MIRROR_MAIN_SHA=/'
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/release/android-a1-customer-stable.json' | python3 -c 'import json,sys; d=json.load(sys.stdin); a=d.get("approved"); print("A1_542_MIRROR_APPROVAL", "null" if a is None else json.dumps(a,sort_keys=True))'
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/scripts/floki-a1-497-release-root.py' | sha256sum | awk '{print "A1_542_GITHUB_ROOT_SCRIPT_SHA256="$1}'
sha256sum /usr/local/lib/celikom-android-a1/consumer.py | awk '{print "A1_542_INSTALLED_ROOT_SCRIPT_SHA256="$1}'
for unit in celikom-android-a1-497.timer celikom-android-a1-497.service; do
  systemctl show "$unit" -p Id -p ActiveState -p Result -p ExecMainStatus -p ExecMainStartTimestamp -p ExecMainExitTimestamp --no-pager
done
echo A1_542_ROOT_SPOOL_MEMBERS
find /srv/celikom/ci-runner/runner/celikom-a1-497-spool -mindepth 1 -maxdepth 2 -printf 'A1_542_ROOT_SPOOL %p owner=%u:%g mode=%m size=%s\\n' 2>/dev/null | sort
candidate=24025651-6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373
for p in \
  "/srv/celikom-releases/private/android-a1/versions/$candidate.apk" \
  "/srv/celikom-releases/private/android-a1/manifest-$candidate.json" \
  "/srv/celikom-releases/private/android-a1/source-$candidate.json" \
  "/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-$candidate.json" \
  "/srv/celikom-releases/public/android-a1-stable/versions/$candidate.apk" \
  "/srv/celikom-releases/public/android-a1-stable/a1-stable.json" \
  "/srv/celikom-releases/public/android-a1-stable/accepted.json"; do
  if test -f "$p" && test ! -L "$p"; then
    stat -c 'A1_542_RELEASE_FILE %n owner=%u:%g mode=%a size=%s' "$p"
    case "$p" in *.apk) sha256sum "$p" | awk '{print "A1_542_RELEASE_APK_SHA256="$1}';; esac
    case "$p" in *manifest-*.json|*source-*.json|*a1-stable.json|*accepted.json|*a1-24025651-*.json)
      python3 - "$p" <<'PYJSON'
import json,sys
d=json.load(open(sys.argv[1]))
for k in ("versionCode","versionName","apkSha256","source_run","sourceRun","source_commit","sha256","https_verified","owner_accepted","approval_run"):
    if k in d: print("A1_542_RELEASE_FIELD",k,d[k])
PYJSON
      ;;
    esac
  else
    echo "A1_542_RELEASE_FILE_MISSING $p"
  fi
done
echo A1_542_ROOT_CONSUMER_JOURNAL
journalctl -u celikom-android-a1-497.service --no-pager -n 35 2>/dev/null | tail -35
echo A1_542_DEPLOY_USER
getent passwd celikom-deploy | cut -d: -f1,6,7
stat -c 'A1_542_AUTHORIZED_KEYS owner=%u:%g mode=%a size=%s' /home/celikom-deploy/.ssh/authorized_keys 2>/dev/null || true
python3 - <<'PYAUTH'
import pathlib,re
p=pathlib.Path('/home/celikom-deploy/.ssh/authorized_keys')
if p.is_file():
    for line in p.read_text(errors='replace').splitlines():
        m=re.search(r'command="((?:[^"\\\\]|\\\\.)*)"',line)
        if m: print("A1_542_AUTHORIZED_FORCED_COMMAND",m.group(1))
PYAUTH
echo A1_542_DEPLOY_WRAPPER_FILES
for d in /usr/local/sbin /usr/local/bin /opt/celikom /home/celikom-deploy/bin; do
  if test -d "$d"; then find "$d" -maxdepth 3 -type f -perm /111 -printf 'A1_542_WRAPPER %p owner=%u:%g mode=%m size=%s\\n' 2>/dev/null; fi
done
echo A1_542_MAINTENANCE_WRAPPER_SOURCE
for f in /usr/local/sbin/celikom-floki-maintenance /usr/local/sbin/celikom-deploy-gateway /usr/local/sbin/celikom-floki-ops; do
  if test -f "$f"; then
    echo "A1_542_WRAPPER_BEGIN $f"
    sed -n '1,240p' "$f"
    echo "A1_542_WRAPPER_END $f"
  fi
done
echo A1_542_AUTHORIZED_COMMAND_SOURCES
for f in /root/.ssh/authorized_keys /home/*/.ssh/authorized_keys /var/lib/*/.ssh/authorized_keys; do
  if test -f "$f"; then
    stat -c 'A1_542_AUTHORIZED_KEYS_FILE %n owner=%u:%g mode=%a size=%s' "$f"
    python3 - "$f" <<'PYKEYS'
import pathlib,re,sys
for line in pathlib.Path(sys.argv[1]).read_text(errors='replace').splitlines():
    m=re.search(r'command="((?:[^"\\\\]|\\\\.)*)"',line)
    if m: print("A1_542_FORCED_COMMAND",m.group(1))
PYKEYS
  fi
done
echo A1_542_MAINTENANCE_WRAPPER_MATCHES
grep -R -l 'FLOKI_MAINTENANCE_REQUEST_SHA256' /usr/local/sbin /usr/local/bin /opt/celikom /home/celikom-deploy 2>/dev/null | head -20 || true
grep -R -l 'maintenance' /usr/local/sbin /usr/local/bin /opt/celikom /home/celikom-deploy/bin 2>/dev/null | head -20 || true
echo A1_542_MAINTENANCE_ENABLE_STATE
if test -f /var/lib/celikom-maintenance/enabled && test ! -L /var/lib/celikom-maintenance/enabled; then
  stat -c 'A1_542_MAINTENANCE_ENABLE owner=%u:%g mode=%a size=%s' /var/lib/celikom-maintenance/enabled
  cat /var/lib/celikom-maintenance/enabled
else
  echo A1_542_MAINTENANCE_ENABLE_ABSENT
fi
echo A1_542_APK_RECEIVER_SOURCE
sed -n '1,260p' /usr/local/sbin/celikom-a1-apk-receive
echo A1_542_ROOT_POST_APPROVAL_AUDIT_DONE; else echo A1_497_SITE_SOURCE_NOT_TRUSTED; fi
