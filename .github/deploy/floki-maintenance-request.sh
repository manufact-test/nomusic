#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
SITE=/etc/nginx/sites-available/celikom-site-https
DIR=/srv/celikom-product-analytics
LOG_DIR=/var/log/celikom-product
LOG="$LOG_DIR/downloads.log"
BACKUP=/root/celikom-product-analytics-enable-5e611a4422a7ccbcb427ba7fa54dba50a7b7fae2
STAGE=$(mktemp -d /root/celikom-product-enable-XXXXXXXX)
HTTP=/etc/nginx/conf.d/celikom-product-analytics.conf
SNIPPET=/etc/nginx/snippets/celikom-product-analytics-site.conf
ROTATE=/etc/logrotate.d/celikom-product-analytics
SERVICE=/etc/systemd/system/celikom-product-analytics.service
TIMER=/etc/systemd/system/celikom-product-analytics.timer
applied=0
ok=0
rollback(){
 rc=$?
 if [[ "$ok" != 1 && "$applied" == 1 ]]; then
   echo PRODUCT_ANALYTICS_ENABLE_ROLLBACK
   systemctl disable --now celikom-product-analytics.timer >/dev/null 2>&1 || true
   systemctl stop celikom-product-analytics.service >/dev/null 2>&1 || true
   cp -a -- "$BACKUP/api.env" "$APP/.env" || true
   cp -a -- "$BACKUP/site.conf" "$SITE" || true
   for f in "$HTTP" "$SNIPPET" "$ROTATE" "$SERVICE" "$TIMER"; do if [[ -f "$f" && ! -L "$f" ]]; then rm -f -- "$f"; fi; done
   systemctl daemon-reload || true
   if nginx -t; then systemctl reload nginx.service || true; fi
   systemctl reload php8.3-fpm.service || true
   echo PRODUCT_ANALYTICS_ENABLE_ROLLBACK_ATTEMPTED
 fi
 rm -rf -- "$STAGE"
 exit "$rc"
}
trap rollback EXIT
[[ $(id -u) == 0 && -d "$APP" && ! -L "$APP" && -f "$SITE" && ! -L "$SITE" ]]
exec 9>/run/lock/celikom-product-analytics-stage.lock
flock -n 9
[[ ! -e "$BACKUP" && ! -L "$BACKUP" ]]
[[ "$(sha256sum "$SITE" | cut -d' ' -f1)" == 92aab61e845fe76898a7a285866c9f4feebbca0ef424e85cf2d06a97ea9e1ce0 ]]
for f in "$HTTP" "$SNIPPET" "$ROTATE" "$SERVICE" "$TIMER" "$DIR" "$LOG_DIR"; do [[ ! -e "$f" && ! -L "$f" ]] || { echo PRODUCT_ANALYTICS_ENABLE_EXISTING_PATH_REVIEW; exit 65; }; done
# Exact deployed source pins, including the two deliberately preserved live-only hotfix files.
while read -r f expected; do [[ -f "$APP/$f" && ! -L "$APP/$f" && "$(git hash-object "$APP/$f")" == "$expected" ]] || { echo "PRODUCT_ANALYTICS_ENABLE_SOURCE_DRIFT $f"; exit 65; }; done <<'PINS'
config/app.php 1a031a799b56db93508bad4118bbee1f356380ab
src/Application.php 4668d8af5056f1c3730af26e82b1c88e2ac0cbd7
src/Auth/AuthService.php 9f4e94bfa0d8082b8437082711ee5ea2fdd59a74
src/Admin/AdminPanel.php e864e5d8a81096ef4dd952dcdbd2de35575351be
src/ProductAnalytics/ActivitySpool.php 6be042baaa521afbde273d450ee742e484fe9aaf
src/ProductAnalytics/AdminView.php f826c1636f0385c314be0c0768a526bb873f3ffd
src/ProductAnalytics/ArchiveStore.php 5768a76cd3e7fce7d153dd6222a65bf7f333d8eb
src/ProductAnalytics/Collector.php 7296e5b86a48691bfa8fe4f5fbd82db4fc1cf9e6
src/ProductAnalytics/HourlyJob.php c2fafc3c137d5de0f76795b1ffe0ca06201eb9cd
src/ProductAnalytics/Metrics.php 4cf2cc6a6107c5ad07e9dbd0663bd2791e40e12c
cron/product-analytics-hourly.php 10dbc4a45b5f6b9f36ebf9431130c76e7b6fdbb1
migrations/024_product_analytics.sql df23e028bc355d14118a7f20045141aed9645347
PINS
base64 -d <<'REVIEWED_FILE' > "$STAGE/http.conf"
IyBJbnN0YWxsIGluIHRoZSBleGlzdGluZyBOZ2lueCBodHRwIGNvbnRleHQgb25seS4gTm8gcmF3IFVSTCwgSVAsIGNvb2tpZSwgYWdlbnQgb3IgcmVmZXJyZXIuCm1hcCAiJHJlcXVlc3RfbWV0aG9kfCR1cmkiICRjZWxpa29tX3Byb2R1Y3RfZG93bmxvYWRfa2luZCB7CiAgICBkZWZhdWx0ICIiOwogICAgIn5eR0VUW3xdL2Rvd25sb2Fkcy93aW5kb3dzL0NFTElLT00tV2luZG93cy1zdGFibGVbLl1leGUkIiB3aW5kb3dzX3NpdGU7CiAgICAifl5HRVRbfF0vZG93bmxvYWRzL2FuZHJvaWQvQ0VMSUtPTS1BbmRyb2lkLXN0YWJsZVsuXWFwayQiIGFuZHJvaWRfc2l0ZTsKICAgICJ+XkdFVFt8XS9yZWxlYXNlcy9hbmRyb2lkL2ExL1sxLTldWzAtOV17Nyw5fS1bYS1mMC05XXs2NH1bLl1hcGskIiBhbmRyb2lkX3JlbGVhc2U7CiAgICB+XkdFVFt8XS9DRUxJS09NL1dpbmRvd3MvVXBkYXRlcy9zdGFibGUvWzAtOV0rWy5dWzAtOV0rWy5dWzAtOV0rL0NFTElLT00tV2luZG93cy1bMC05XStbLl1bMC05XStbLl1bMC05XStbLl1leGUkIHdpbmRvd3NfcmVsZWFzZTsKfQptYXAgJGNlbGlrb21fcHJvZHVjdF9kb3dubG9hZF9raW5kICRjZWxpa29tX3Byb2R1Y3RfZG93bmxvYWRfbG9nZ2FibGUgewogICAgIiIgMDsKICAgIGRlZmF1bHQgMTsKfQpsb2dfZm9ybWF0IGNlbGlrb21fcHJvZHVjdF9kb3dubG9hZF92MSAnJG1zZWN8JGNlbGlrb21fcHJvZHVjdF9kb3dubG9hZF9raW5kfCRzdGF0dXN8JGJvZHlfYnl0ZXNfc2VudHwkc2VudF9odHRwX2NvbnRlbnRfbGVuZ3RofCRyZXF1ZXN0X2NvbXBsZXRpb24nOwo=
REVIEWED_FILE
printf '%s  %s\n' 'a85be9b74292fdf8c8779ccf84328169eb58397162ae75904fabb051d2748b28' "$STAGE/http.conf" | sha256sum -c
base64 -d <<'REVIEWED_FILE' > "$STAGE/site-log.conf"
IyBJbnNlcnQgYWxvbmdzaWRlIChOT1QgaW4gcGxhY2Ugb2YpIHRoZSBleGlzdGluZyBlZmZlY3RpdmUgc2l0ZSBhY2Nlc3NfbG9nIGRpcmVjdGl2ZShzKS4KIyBEbyBub3QgaW5zdGFsbCBpbnNpZGUgYXVkaW8sIEFQSSBvciBwcml2YXRlIHJlbGVhc2UgbG9jYXRpb25zLgphY2Nlc3NfbG9nIC92YXIvbG9nL2NlbGlrb20tcHJvZHVjdC9kb3dubG9hZHMubG9nIGNlbGlrb21fcHJvZHVjdF9kb3dubG9hZF92MSBidWZmZXI9MzJrIGZsdXNoPTVtIGlmPSRjZWxpa29tX3Byb2R1Y3RfZG93bmxvYWRfbG9nZ2FibGU7Cg==
REVIEWED_FILE
printf '%s  %s\n' '2dd54dee29eb5f1d8b480c90157f94f91b41f12a44d395f6eee70409ec06280b' "$STAGE/site-log.conf" | sha256sum -c
base64 -d <<'REVIEWED_FILE' > "$STAGE/logrotate.conf"
L3Zhci9sb2cvY2VsaWtvbS1wcm9kdWN0L2Rvd25sb2Fkcy5sb2cgewogICAgZGFpbHkKICAgIG1heHNpemUgMTZNCiAgICByb3RhdGUgMTQKICAgIG1pc3NpbmdvawogICAgbm90aWZlbXB0eQogICAgbm9jb21wcmVzcwogICAgY3JlYXRlIDA2NDAgcm9vdCB3d3ctZGF0YQogICAgc2hhcmVkc2NyaXB0cwogICAgcG9zdHJvdGF0ZQogICAgICAgIGlmIHRlc3QgLXMgL3J1bi9uZ2lueC5waWQ7IHRoZW4ga2lsbCAtVVNSMSAiJChjYXQgL3J1bi9uZ2lueC5waWQpIjsgZmkKICAgIGVuZHNjcmlwdAp9Cg==
REVIEWED_FILE
printf '%s  %s\n' '76959bd922fdd2220bfb0054a7e97371b22b80fa61d3ef8166448b36df25be0d' "$STAGE/logrotate.conf" | sha256sum -c
base64 -d <<'REVIEWED_FILE' > "$STAGE/celikom-product-analytics.service"
W1VuaXRdCkRlc2NyaXB0aW9uPUNFTElLT00gcHJpdmF0ZSBob3VybHkgcHJvZHVjdCBhbmFseXRpY3MKQWZ0ZXI9bmV0d29yay50YXJnZXQKCltTZXJ2aWNlXQpUeXBlPW9uZXNob3QKVXNlcj13d3ctZGF0YQpHcm91cD13d3ctZGF0YQpVTWFzaz0wMDc3CiMgTWF0Y2ggdGhlIGN1cnJlbnRseSB2ZXJpZmllZCBBUEkgYXBwIHJvb3Q7IHJlZnVzZSB0byBlbmFibGUgb24gYSBkaWZmZXJlbnQgZGVwbG95bWVudC4KV29ya2luZ0RpcmVjdG9yeT0vc3J2L2NlbGlrb20vYXBwL3N0YWdpbmctMjAyNjExMjIKRXhlY1N0YXJ0PS91c3IvYmluL3BocCAvc3J2L2NlbGlrb20vYXBwL3N0YWdpbmctMjAyNjExMjIvY3Jvbi9wcm9kdWN0LWFuYWx5dGljcy1ob3VybHkucGhwCk5pY2U9MTAKSU9TY2hlZHVsaW5nQ2xhc3M9aWRsZQpUaW1lb3V0U3RhcnRTZWM9MjQwCk5vTmV3UHJpdmlsZWdlcz10cnVlClByaXZhdGVUbXA9dHJ1ZQpQcm90ZWN0U3lzdGVtPXN0cmljdApQcm90ZWN0SG9tZT10cnVlClJlYWRXcml0ZVBhdGhzPS9zcnYvY2VsaWtvbS1wcm9kdWN0LWFuYWx5dGljcwo=
REVIEWED_FILE
printf '%s  %s\n' '91d29626b3f84e677f12d5d547a82b09c4bd49e392884e878e870531ee09ebe9' "$STAGE/celikom-product-analytics.service" | sha256sum -c
base64 -d <<'REVIEWED_FILE' > "$STAGE/celikom-product-analytics.timer"
W1VuaXRdCkRlc2NyaXB0aW9uPUNFTElLT00gcHJvZHVjdCBhbmFseXRpY3Mgb25jZSBlYWNoIGhvdXIKCltUaW1lcl0KT25DYWxlbmRhcj0qLSotKiAqOjEwOjAwClBlcnNpc3RlbnQ9dHJ1ZQpBY2N1cmFjeVNlYz0zMHMKCltJbnN0YWxsXQpXYW50ZWRCeT10aW1lcnMudGFyZ2V0Cg==
REVIEWED_FILE
printf '%s  %s\n' '667642fec223897f7648da4fd1ddfd3ab94bccd8a41d85a36ad1446ab849b70b' "$STAGE/celikom-product-analytics.timer" | sha256sum -c
# Verify ordinary access log inheritance and exact public paths before touching Nginx.
nginx -t
[[ $(grep -Ec '^[[:space:]]*access_log /var/log/nginx/access.log;[[:space:]]*$' /etc/nginx/nginx.conf) == 1 ]]
[[ $(grep -Ec '^[[:space:]]*include /etc/nginx/conf.d/\*\.conf;[[:space:]]*$' /etc/nginx/nginx.conf) == 1 ]]
python3 - "$SITE" "$STAGE/site-new.conf" <<'SITE_PATCH'
import pathlib,sys,re
p=pathlib.Path(sys.argv[1]);s=p.read_text();marker='    location = /downloads/windows/CELIKOM-Windows-stable.exe {'
# The exact preflight file has one celikom.com server and no direct server-level log.
assert s.count(marker)==1,'unique download location'
prev=list(re.finditer(r'^\s*server\s*\{',s[:s.index(marker)],re.M));assert prev,'server block'
assert 'server_name celikom.com;' in s[prev[-1].start():s.index(marker)],'exact site server'
assert not re.search(r'^    access_log\b',s,re.M),'server inherited log'
for title in ('location = /downloads/windows/CELIKOM-Windows-stable.exe {','location = /downloads/android/CELIKOM-Android-stable.apk {','location ~ "^/releases/android/a1/','location ~ "^/CELIKOM/Windows/Updates/stable/'):
    assert s.count(title)==1,title
    block=s[s.index(title):];end=block.index('\n    }');assert 'access_log' not in block[:end],title
block='    # CELIKOM PRODUCT ANALYTICS — preserve inherited ordinary log\n    access_log /var/log/nginx/access.log;\n    include /etc/nginx/snippets/celikom-product-analytics-site.conf;\n'
new=s.replace(marker,block+marker);assert new.replace(block,'',1)==s
pathlib.Path(sys.argv[2]).write_text(new)
print('PRODUCT_ANALYTICS_NGINX_LOG_ONLY_REVERSE_EXACT_PASS')
SITE_PATCH
# Same existing routes must still respond; HEAD does not download the applications.
probe(){
 curl -fsS --max-time 15 https://api.celikom.com/api/v1/health > "$STAGE/health.json"
 php -r '$v=json_decode(file_get_contents($argv[1]),true);if(($v["status"]??null)!=="ok")exit(1);' "$STAGE/health.json"
 curl -fsS --max-time 15 https://api.celikom.com/api/v1/config > "$STAGE/config.json"
 [[ "$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' https://api.celikom.com/api/v1/auth/me)" == 401 ]]
 [[ "$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' 'https://api.celikom.com/api/v1/resolve?service=yandex&track_id=144530503')" == 401 ]]
 for url in 'https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe' 'https://celikom.com/downloads/android/CELIKOM-Android-stable.apk'; do
  curl -fsSI --max-time 15 "$url" | awk 'BEGIN{IGNORECASE=1} /^HTTP\/|^content-length:/{print tolower($0)}'
 done
 curl -sS --max-time 15 -o /dev/null -w '%{http_code}' https://celikom.com/
}
probe > "$STAGE/probe-before";cp "$STAGE/config.json" "$STAGE/config-before.json"
mkdir -m 700 "$BACKUP";cp -a "$SITE" "$BACKUP/site.conf";cp -a "$APP/.env" "$BACKUP/api.env"
[[ $(grep -c '^FEATURE_PRODUCT_ANALYTICS=0$' "$APP/.env") == 1 ]]
applied=1
install -d -o www-data -g www-data -m 0700 "$DIR"
install -d -o root -g www-data -m 0750 "$LOG_DIR"
install -o root -g www-data -m 0640 /dev/null "$LOG"
install -o root -g root -m 0644 "$STAGE/http.conf" "$HTTP"
install -o root -g root -m 0644 "$STAGE/site-log.conf" "$SNIPPET"
install -o root -g root -m 0644 "$STAGE/logrotate.conf" "$ROTATE"
install -o root -g root -m 0644 "$STAGE/celikom-product-analytics.service" "$SERVICE"
install -o root -g root -m 0644 "$STAGE/celikom-product-analytics.timer" "$TIMER"
tmp=$(mktemp /etc/nginx/sites-available/.product-XXXXXXXX)
install -o "$(stat -c %u "$SITE")" -g "$(stat -c %g "$SITE")" -m "$(stat -c %a "$SITE")" "$STAGE/site-new.conf" "$tmp"
mv -fT "$tmp" "$SITE"
nginx -t
logrotate -d "$ROTATE" > "$STAGE/logrotate-test.txt" 2>&1
systemd-analyze verify "$SERVICE" "$TIMER"
systemctl reload nginx.service
probe > "$STAGE/probe-after";cmp -s "$STAGE/probe-before" "$STAGE/probe-after"
# Exact OFF->ON change only after live API and stable file headers were compared.
tmp=$(mktemp "$APP/.product-env-XXXXXXXX");cp -a "$APP/.env" "$tmp"
python3 - "$tmp" <<'ENV_ENABLE'
import pathlib,sys
p=pathlib.Path(sys.argv[1]);s=p.read_bytes();old=b'FEATURE_PRODUCT_ANALYTICS=0\n';new=b'FEATURE_PRODUCT_ANALYTICS=1\n';assert s.count(old)==1 and new not in s;p.write_bytes(s.replace(old,new))
ENV_ENABLE
mv -fT "$tmp" "$APP/.env"
systemctl reload php8.3-fpm.service
systemctl daemon-reload
systemctl start celikom-product-analytics.service
[[ -f "$DIR/snapshot.json" && -f "$DIR/heartbeat" ]]
runuser -u www-data -- php -r '$v=json_decode(file_get_contents($argv[1]),true);if(($v["schema"]??null)!==1||time()-($v["generated_at"]??0)>120)exit(1);echo "PRODUCT_ANALYTICS_INITIAL_SNAPSHOT_PASS\n";' "$DIR/snapshot.json"
systemctl enable --now celikom-product-analytics.timer
systemctl is-active --quiet celikom-product-analytics.timer
probe > "$STAGE/probe-enabled";cmp -s "$STAGE/probe-before" "$STAGE/probe-enabled"
php -r '$a=json_decode(file_get_contents($argv[1]),true);$b=json_decode(file_get_contents($argv[2]),true);if(($a["features"]??null)!==($b["features"]??null))exit(1);' "$STAGE/config-before.json" "$STAGE/config.json"
code=$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' 'https://api.celikom.com/admin/analytics/archive?month=2026-12&kind=accounts')
[[ "$code" == 303 || "$code" == 401 || "$code" == 403 ]]
ok=1
echo PRODUCT_ANALYTICS_ENABLED_TIMER_HEALTH_DOWNLOAD_HEADERS_AND_PRIVACY_PASS
