#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
APP=/srv/celikom/app/staging-20261122
MIRROR=/home/celikom-mirror/github-mirror.git
BASE=c95c837f77e85bc8c6e986b6babe1acc89894023
echo FLOKI_A1_616_LIVE_SOURCE_COMPARE_START
printf 'API_PUBLIC_ROOT_REALPATH='
readlink -f /var/www/celikom-acme || true
stat -c 'API_PUBLIC_ROOT %F owner=%u:%g mode=%a path=%n' /var/www/celikom-acme 2>/dev/null || true
printf 'MIRROR_BASE_COMMIT='
git --git-dir="$MIRROR" rev-parse --verify "$BASE^{commit}"
for name in AndroidSupportDiagnostics.php SongReport.php SupportService.php; do
  file="$APP/src/Support/$name"
  if [[ -f "$file" && ! -L "$file" ]]; then
    live="$(git hash-object "$file")"
    printf 'LIVE_GIT_BLOB %s %s\n' "$name" "$live"
    if git --git-dir="$MIRROR" cat-file -e "$BASE:server/src/Support/$name" 2>/dev/null; then
      base="$(git --git-dir="$MIRROR" rev-parse "$BASE:server/src/Support/$name")"
      printf 'BASE_GIT_BLOB %s %s\n' "$name" "$base"
      if [[ "$live" == "$base" ]]; then
        echo "BASE_MATCH $name"
      else
        echo "BASE_DIFF $name"
        if [[ "$name" != AndroidSupportDiagnostics.php ]]; then
          git --git-dir="$MIRROR" show "$BASE:server/src/Support/$name" > "/tmp/a1-616-base-$name"
          diff -u "/tmp/a1-616-base-$name" "$file" | head -n 180 || true
          rm -f "/tmp/a1-616-base-$name"
        fi
      fi
    else
      echo "BASE_FILE_ABSENT $name"
    fi
  else
    echo "LIVE_FILE_ABSENT $name"
    if git --git-dir="$MIRROR" cat-file -e "$BASE:server/src/Support/$name" 2>/dev/null; then
      echo "BASE_FILE_PRESENT $name"
    else
      echo "BASE_FILE_ABSENT $name"
    fi
  fi
done
echo FLOKI_A1_616_LIVE_SOURCE_COMPARE_COMPLETE
