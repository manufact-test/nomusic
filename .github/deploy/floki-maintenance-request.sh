#!/bin/bash
set -Eeuo pipefail
umask 077
set -- c101a1dd05df2f151d9b0f41d8c9af49408a630b
# Operator-only, read-only preflight. Run through an authorized maintenance window.
# No Git fetch, service restart, production data copy, or CMS write.
[[ "$(id -u)" == 0 && "$#" == 1 && "$1" =~ ^[0-9a-f]{40}$ ]] || { echo WEBSITE_PREFLIGHT_USAGE_PINNED_COMMIT; exit 2; }
source_sha="$1"
mirror=/home/celikom-mirror/github-mirror.git
[[ -d "$mirror" && ! -L "$mirror" ]] || { echo WEBSITE_MIRROR_UNAVAILABLE; exit 1; }
[[ "$(git --git-dir="$mirror" cat-file -t "$source_sha")" == commit ]] || { echo WEBSITE_PINNED_COMMIT_NOT_IN_MIRROR; exit 1; }
app=''
for path in /srv/celikom-site/celikom-private/app /srv/celikom-site/private/app; do
    if [[ -f "$path/bootstrap.php" && ! -L "$path" ]]; then
        [[ -z "$app" ]] || { echo WEBSITE_MULTIPLE_APP_ROOTS_REFUSED; exit 1; }
        app="$path"
    fi
done
[[ -n "$app" ]] || { echo WEBSITE_APP_ROOT_UNAVAILABLE; exit 1; }
public=''
for path in /srv/celikom-site/public_html /srv/celikom-site/public; do
    if [[ -f "$path/index.php" && -f "$path/admin/index.php" && ! -L "$path" ]]; then
        [[ -z "$public" ]] || { echo WEBSITE_MULTIPLE_PUBLIC_ROOTS_REFUSED; exit 1; }
        public="$path"
    fi
done
[[ -n "$public" ]] || { echo WEBSITE_PUBLIC_ROOT_UNAVAILABLE; exit 1; }
cfg="$(dirname "$app")/staging-config.php"
[[ -f "$cfg" && ! -L "$cfg" ]] || { echo WEBSITE_PRIVATE_CONFIG_UNAVAILABLE; exit 1; }
uid="$(stat -c %u "$cfg")"; gid="$(stat -c %g "$cfg")"
[[ "$uid" -gt 0 ]] || { echo WEBSITE_NONROOT_CMS_ACTOR_REQUIRED; exit 1; }
actor="$(getent passwd "$uid" | cut -d: -f1)"
[[ -n "$actor" ]] || { echo WEBSITE_CMS_USER_UNAVAILABLE; exit 1; }
tmp="$(mktemp -d /tmp/celikom-website-readonly.XXXXXXXX)"
trap 'rm -rf -- "$tmp"' EXIT
classes=(CmsEditor CmsV10OwnerMotion CmsDraftStore CmsRevisions CmsWriteQuiescence CmsStagingGate CmsConfig Database)
files=(website/tools/stage-commercial-draft.php website/app/src/CommercialDraftMerge.php website/app/src/CommercialDraftStage.php website/app/Config/commercial-prelaunch-draft.json website/app/Templates/site-v10.html website/app/Config/content-fields-v10.json website/database/seeds/faq-v10.json)
for name in "${classes[@]}"; do files+=("website/app/src/$name.php"); done
git --git-dir="$mirror" archive "$source_sha" "${files[@]}" | tar -xf - -C "$tmp" --no-same-owner
[[ -z "$(find "$tmp" -type l -print -quit)" ]] || { echo WEBSITE_UNEXPECTED_SOURCE_SYMLINK; exit 1; }
for name in "${classes[@]}"; do
    [[ -f "$app/src/$name.php" && ! -L "$app/src/$name.php" ]] || { echo "WEBSITE_LIVE_CLASS_MISSING $name"; exit 1; }
    cmp -s "$app/src/$name.php" "$tmp/website/app/src/$name.php" || { echo "WEBSITE_LIVE_CLASS_DIFFERS $name"; exit 1; }
done
php -l "$tmp/website/tools/stage-commercial-draft.php" >/dev/null
# Grant only the temporary source copy to the existing nonroot CMS config owner.
find "$tmp" -type d -exec chmod 0700 {} +
find "$tmp" -type f -exec chmod 0600 {} +
chown -R -- "$uid:$gid" "$tmp"
# Isolated environment: use only the already-installed protected CMS bootstrap.
runuser -u "$actor" -- env -i PATH=/usr/bin:/bin php -d display_errors=0 -d log_errors=0 "$tmp/website/tools/stage-commercial-draft.php" --plan-preserve "$app" "$public"
echo WEBSITE_READONLY_PREFLIGHT_COMPLETE
