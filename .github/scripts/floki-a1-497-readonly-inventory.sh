#!/usr/bin/env bash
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
