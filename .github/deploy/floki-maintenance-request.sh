#!/bin/bash
# A1-509 read-only inspection of Floki mirror configuration.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
MIRROR="/home/celikom-mirror/github-mirror.git"
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
remote=$(/usr/bin/git --git-dir="$MIRROR" config --get remote.origin.url)
case "$remote" in
  *github.com/manufact-test/nomusic*) echo "A1_509_MIRROR_REMOTE=GITHUB" ;;
  *) echo "A1_509_MIRROR_REMOTE=OTHER" ;;
esac
echo "A1_509_MIRROR_FETCH_REFSPEC_BEGIN"
/usr/bin/git --git-dir="$MIRROR" config --get-all remote.origin.fetch
echo "A1_509_MIRROR_FETCH_REFSPEC_END"
echo "A1_509_MIRROR_HEAD=$(/usr/bin/git --git-dir="$MIRROR" rev-parse refs/heads/main)"
