#!/usr/bin/env bash
# A1-only first activation. Root operator reviews and pins exact consumer bytes.
# No Windows route/release or legacy Android release is modified.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ "$#" == 2 ]] || { echo "Usage: $0 trusted-root-consumer.py expected-sha256" >&2; exit 2; }
source_file=$1
expected=$2
[[ "$expected" =~ ^[a-f0-9]{64}$ ]]
[[ -f "$source_file" && ! -L "$source_file" ]]
[[ "$(sha256sum "$source_file" | awk '{print $1}')" == "$expected" ]]
python3 -m py_compile "$source_file"
ROOT=/srv/celikom-releases/private/android-a1
PUBLIC=/srv/celikom-releases/public/android-a1-stable
OWNER=/srv/celikom-releases/owner-downloads
SPOOL=/srv/celikom/ci-runner/runner/celikom-a1-497-spool
SITE=/etc/nginx/sites-enabled/celikom-site-https
DEST=/usr/local/lib/celikom-android-a1/consumer.py
SERVICE=/etc/systemd/system/celikom-android-a1-497.service
TIMER=/etc/systemd/system/celikom-android-a1-497.timer
[[ -d /srv/celikom-releases && ! -L /srv/celikom-releases ]]
[[ -d /srv/celikom-releases/public && ! -L /srv/celikom-releases/public ]]
[[ -d "$OWNER" && ! -L "$OWNER" ]]
[[ -d "$SPOOL" && ! -L "$SPOOL" ]]
[[ "$(stat -c '%a' "$SPOOL")" == 700 ]]
[[ "$(stat -c '%u' "$SPOOL")" != 0 ]]
[[ ! -e "$DEST" && ! -e "$SERVICE" && ! -e "$TIMER" ]]
[[ -L "$SITE" ]]
REAL=$(readlink -f "$SITE")
[[ "$REAL" == /etc/nginx/sites-available/* && -f "$REAL" && ! -L "$REAL" ]]
for executable in /usr/bin/apksigner /usr/bin/aapt /usr/bin/python3 /usr/bin/git /usr/sbin/nginx; do
  [[ -x "$executable" ]]
done
grep -Fq '    # END CELIKOM OWNER DOWNLOADS' "$REAL"
grep -Fq 'auth_basic "CELIKOM private review";' "$REAL"
grep -Fq 'auth_basic_user_file' "$REAL"
grep -Fq 'location = /downloads/windows/CELIKOM-Windows-latest.exe' "$REAL"
work=$(mktemp -d /root/celikom-a1-497-install.XXXXXXXX)
ready=0
cp -a "$REAL" "$work/site.conf"
cleanup() {
  result=$?
  if [[ "$ready" != 1 ]]; then
    cp -a "$work/site.conf" "$REAL"
    nginx -t && systemctl reload nginx || true
    systemctl disable --now celikom-android-a1-497.timer >/dev/null 2>&1 || true
    rm -f "$SERVICE" "$TIMER" "$DEST"
    systemctl daemon-reload || true
    echo A1_497_NGINX_AND_SERVICE_ROLLBACK >&2
  fi
  rm -rf -- "$work"
  return "$result"
}
trap cleanup EXIT
for folder in /srv/celikom-releases/private "$ROOT" "$ROOT/versions" "$PUBLIC" "$PUBLIC/versions"; do
  if [[ -e "$folder" || -L "$folder" ]]; then
    [[ -d "$folder" && ! -L "$folder" && "$(stat -c '%u' "$folder")" == 0 ]]
    permissions=$(stat -c '%a' "$folder")
    (( (8#$permissions & 022) == 0 )) || exit 3
  else
    install -d -o root -g root -m 0755 "$folder"
  fi
done
# The private tree isn't traversed by Nginx; owner-downloads and public tree already are.
chmod 0750 "$ROOT" "$ROOT/versions"
chmod 0755 "$PUBLIC" "$PUBLIC/versions"
install -d -o root -g root -m 0755 "$SPOOL/receipts"
[[ "$(stat -c '%u:%a' "$SPOOL/receipts")" == 0:755 ]]
install -d -o root -g root -m 0755 /usr/local/lib/celikom-android-a1
install -o root -g root -m 0644 "$source_file" "$DEST"
# Dedicated high-entropy test-only Basic credential. Do not reuse the website owner password.
python3 - <<'PYOWNER'
import grp,os,pathlib,re,secrets,stat,subprocess,tempfile
secrets_dir=pathlib.Path('/root/celikom-secrets')
s=secrets_dir.lstat()
assert stat.S_ISDIR(s.st_mode) and s.st_uid==0 and not stat.S_IMODE(s.st_mode)&0o077
credential=secrets_dir/'celikom-a1-owner-basic-verification.txt'
htpasswd=pathlib.Path('/etc/nginx/celikom-a1-owner.htpasswd')
username='celikom-a1-owner'
if credential.exists() or credential.is_symlink():
    st=credential.lstat()
    assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and stat.S_IMODE(st.st_mode)==0o600
    pairs={}
    for line in credential.read_text().splitlines():
        match=re.fullmatch(r'\s*(HTTP Basic username|HTTP Basic password)\s*[:=]\s*(.*?)\s*',line,re.I)
        if match:pairs[match[1].lower()]=match[2]
    assert set(pairs)=={'http basic username','http basic password'} and pairs['http basic username']==username
    password=pairs['http basic password']
    assert len(password)>=32
else:
    password=secrets.token_urlsafe(36)
    fd,tmp=tempfile.mkstemp(prefix='.a1-owner-secret-',dir=secrets_dir)
    try:
        with os.fdopen(fd,'w') as stream:
            stream.write('HTTP Basic username: '+username+'\nHTTP Basic password: '+password+'\n')
            stream.flush();os.fsync(stream.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o600)
        os.link(tmp,credential)
    finally:
        if os.path.lexists(tmp):os.unlink(tmp)
hashed=subprocess.run(['/usr/bin/openssl','passwd','-apr1','-stdin'],
    input=(password+'\n').encode(),check=True,capture_output=True,timeout=10).stdout.decode().strip()
assert hashed.startswith('$apr1
import os,pathlib,stat,sys,tempfile
p=pathlib.Path(sys.argv[1])
s=p.read_text()
marker="    # END CELIKOM OWNER DOWNLOADS\n"
start="    # CELIKOM A1-497 ISOLATED OWNER AND STABLE ROUTES"
assert s.count(marker)==1 and start not in s
assert 'auth_basic "CELIKOM private review";' in s and "auth_basic_user_file" in s
for route in ("location = /updates/android/a1-stable.json",
              "location = /updates/android/a1-owner.json",
              "location = /downloads/android/CELIKOM-Android-stable.apk"):
    assert route not in s,route
routes=r'''    # CELIKOM A1-497 ISOLATED OWNER AND STABLE ROUTES
    # Owner endpoints inherit site's existing Basic auth; never disable it.
    location = /updates/android/a1-owner.json {
        auth_basic "CELIKOM Android owner test";
        auth_basic_user_file /etc/nginx/celikom-a1-owner.htpasswd;
        alias /srv/celikom-releases/owner-downloads/a1-owner.json;
        default_type application/json;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    location ~ "^/downloads/android/a1-owner/(?<celikoma1private>[1-9][0-9]{7,9}-[a-f0-9]{64}\.apk)$" {
        auth_basic "CELIKOM Android owner test";
        auth_basic_user_file /etc/nginx/celikom-a1-owner.htpasswd;
        alias /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-$celikoma1private;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    location = /downloads/android/a1-owner/latest.apk {
        auth_basic "CELIKOM Android owner test";
        auth_basic_user_file /etc/nginx/celikom-a1-owner.htpasswd;
        alias /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    # Stable only: nobody can see an A1 test version at these routes.
    location = /updates/android/a1-stable.json {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/a1-stable.json;
        default_type application/json;
        add_header Cache-Control "no-store" always;
        limit_except GET { deny all; }
    }
    location ~ "^/releases/android/a1/(?<celikoma1public>[1-9][0-9]{7,9}-[a-f0-9]{64}\.apk)$" {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/versions/$celikoma1public;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "public, max-age=31536000, immutable" always;
        limit_except GET { deny all; }
    }
    location = /downloads/android/CELIKOM-Android-stable.apk {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/CELIKOM-Android-stable.apk;
        default_type application/vnd.android.package-archive;
        add_header Content-Disposition 'attachment; filename="CELIKOM-Android-stable.apk"' always;
        add_header Cache-Control "no-store" always;
        limit_except GET { deny all; }
    }
'''
st=p.stat();fd,temporary=tempfile.mkstemp(prefix=".a1-497-nginx-",dir=p.parent)
try:
    with os.fdopen(fd,"w") as out:
        out.write(s.replace(marker,routes+marker))
        out.flush();os.fsync(out.fileno())
    os.chown(temporary,st.st_uid,st.st_gid)
    os.chmod(temporary,stat.S_IMODE(st.st_mode))
    os.replace(temporary,p)
finally:
    if os.path.lexists(temporary):os.unlink(temporary)
PY
nginx -t
systemctl reload nginx
# Release routes must be fail-closed before any file is staged.
for path in /updates/android/a1-owner.json /downloads/android/a1-owner/latest.apk; do
  code=$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' "https://celikom.com$path")
  [[ "$code" == 401 ]] || { echo "A1_497_PRIVATE_ROUTE_NOT_401 $path $code" >&2; exit 1; }
done
status=$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' https://celikom.com/updates/android/a1-stable.json)
[[ "$status" == 404 ]] || { echo "A1_497_UNAPPROVED_STABLE_FEED_VISIBLE $status" >&2; exit 1; }
# Before a signed owner candidate is imported, the public feed must not exist.
[[ ! -e "$PUBLIC/a1-stable.json" && ! -e "$PUBLIC/accepted.json" ]]
cat > "$SERVICE" <<'UNIT'
[Unit]
Description=CELIKOM Android A1 immutable private import and explicitly approved stable promotion
After=local-fs.target
[Service]
Type=oneshot
User=root
Group=root
UMask=0077
ExecStart=/usr/bin/python3 /usr/local/lib/celikom-android-a1/consumer.py
TimeoutStartSec=600
NoNewPrivileges=yes
PrivateTmp=yes
ProtectSystem=full
ProtectKernelTunables=yes
ProtectKernelModules=yes
ProtectControlGroups=yes
RestrictSUIDSGID=yes
LockPersonality=yes
UNIT
cat > "$TIMER" <<'UNIT'
[Unit]
Description=CELIKOM Android A1 isolated signed release importer
[Timer]
OnBootSec=120s
OnUnitInactiveSec=120s
RandomizedDelaySec=15s
Persistent=yes
Unit=celikom-android-a1-497.service
[Install]
WantedBy=timers.target
UNIT
chmod 0644 "$SERVICE" "$TIMER"
systemctl daemon-reload
systemctl start celikom-android-a1-497.service
systemctl enable --now celikom-android-a1-497.timer
systemctl is-active celikom-android-a1-497.timer
ready=1
echo A1_497_PRIVATE_OWNER_AND_APPROVAL_GATED_PUBLIC_ROOT_IMPORTER_READY
)
if htpasswd.exists() or htpasswd.is_symlink():
    st=htpasswd.lstat()
    assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and stat.S_IMODE(st.st_mode)==0o640
    assert htpasswd.read_text().startswith(username+':')
else:
    fd,tmp=tempfile.mkstemp(prefix='.a1-owner-htpasswd-',dir=htpasswd.parent)
    try:
        with os.fdopen(fd,'w') as stream:
            stream.write(username+':'+hashed+'\n')
            stream.flush();os.fsync(stream.fileno())
        os.chown(tmp,0,grp.getgrnam('www-data').gr_gid)
        os.chmod(tmp,0o640)
        os.link(tmp,htpasswd)
    finally:
        if os.path.lexists(tmp):os.unlink(tmp)
print('A1_497_SEPARATE_OWNER_TEST_BASIC_AUTH_CONFIGURED_NO_CREDENTIAL_LOGGING')
PYOWNER
python3 - "$REAL" <<'PY'
import os,pathlib,stat,sys,tempfile
p=pathlib.Path(sys.argv[1])
s=p.read_text()
marker="    # END CELIKOM OWNER DOWNLOADS\n"
start="    # CELIKOM A1-497 ISOLATED OWNER AND STABLE ROUTES"
assert s.count(marker)==1 and start not in s
assert 'auth_basic "CELIKOM private review";' in s and "auth_basic_user_file" in s
for route in ("location = /updates/android/a1-stable.json",
              "location = /updates/android/a1-owner.json",
              "location = /downloads/android/CELIKOM-Android-stable.apk"):
    assert route not in s,route
routes=r'''    # CELIKOM A1-497 ISOLATED OWNER AND STABLE ROUTES
    # Owner endpoints inherit site's existing Basic auth; never disable it.
    location = /updates/android/a1-owner.json {
        alias /srv/celikom-releases/owner-downloads/a1-owner.json;
        default_type application/json;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    location ~ "^/downloads/android/a1-owner/(?<celikoma1private>[1-9][0-9]{7,9}-[a-f0-9]{64}\.apk)$" {
        alias /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-$celikoma1private;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    location = /downloads/android/a1-owner/latest.apk {
        alias /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "private, no-store" always;
        add_header X-Robots-Tag "noindex, nofollow" always;
        limit_except GET { deny all; }
    }
    # Stable only: nobody can see an A1 test version at these routes.
    location = /updates/android/a1-stable.json {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/a1-stable.json;
        default_type application/json;
        add_header Cache-Control "no-store" always;
        limit_except GET { deny all; }
    }
    location ~ "^/releases/android/a1/(?<celikoma1public>[1-9][0-9]{7,9}-[a-f0-9]{64}\.apk)$" {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/versions/$celikoma1public;
        default_type application/vnd.android.package-archive;
        add_header Cache-Control "public, max-age=31536000, immutable" always;
        limit_except GET { deny all; }
    }
    location = /downloads/android/CELIKOM-Android-stable.apk {
        auth_basic off;
        allow all;
        alias /srv/celikom-releases/public/android-a1-stable/CELIKOM-Android-stable.apk;
        default_type application/vnd.android.package-archive;
        add_header Content-Disposition 'attachment; filename="CELIKOM-Android-stable.apk"' always;
        add_header Cache-Control "no-store" always;
        limit_except GET { deny all; }
    }
'''
st=p.stat();fd,temporary=tempfile.mkstemp(prefix=".a1-497-nginx-",dir=p.parent)
try:
    with os.fdopen(fd,"w") as out:
        out.write(s.replace(marker,routes+marker))
        out.flush();os.fsync(out.fileno())
    os.chown(temporary,st.st_uid,st.st_gid)
    os.chmod(temporary,stat.S_IMODE(st.st_mode))
    os.replace(temporary,p)
finally:
    if os.path.lexists(temporary):os.unlink(temporary)
PY
nginx -t
systemctl reload nginx
# Release routes must be fail-closed before any file is staged.
for path in /updates/android/a1-owner.json /downloads/android/a1-owner/latest.apk; do
  code=$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' "https://celikom.com$path")
  [[ "$code" == 401 ]] || { echo "A1_497_PRIVATE_ROUTE_NOT_401 $path $code" >&2; exit 1; }
done
status=$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' https://celikom.com/updates/android/a1-stable.json)
[[ "$status" == 404 ]] || { echo "A1_497_UNAPPROVED_STABLE_FEED_VISIBLE $status" >&2; exit 1; }
# Before a signed owner candidate is imported, the public feed must not exist.
[[ ! -e "$PUBLIC/a1-stable.json" && ! -e "$PUBLIC/accepted.json" ]]
cat > "$SERVICE" <<'UNIT'
[Unit]
Description=CELIKOM Android A1 immutable private import and explicitly approved stable promotion
After=local-fs.target
[Service]
Type=oneshot
User=root
Group=root
UMask=0077
ExecStart=/usr/bin/python3 /usr/local/lib/celikom-android-a1/consumer.py
TimeoutStartSec=600
NoNewPrivileges=yes
PrivateTmp=yes
ProtectSystem=full
ProtectKernelTunables=yes
ProtectKernelModules=yes
ProtectControlGroups=yes
RestrictSUIDSGID=yes
LockPersonality=yes
UNIT
cat > "$TIMER" <<'UNIT'
[Unit]
Description=CELIKOM Android A1 isolated signed release importer
[Timer]
OnBootSec=120s
OnUnitInactiveSec=120s
RandomizedDelaySec=15s
Persistent=yes
Unit=celikom-android-a1-497.service
[Install]
WantedBy=timers.target
UNIT
chmod 0644 "$SERVICE" "$TIMER"
systemctl daemon-reload
systemctl start celikom-android-a1-497.service
systemctl enable --now celikom-android-a1-497.timer
systemctl is-active celikom-android-a1-497.timer
ready=1
echo A1_497_PRIVATE_OWNER_AND_APPROVAL_GATED_PUBLIC_ROOT_IMPORTER_READY
