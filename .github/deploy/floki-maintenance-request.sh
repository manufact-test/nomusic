#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 && $# == 0 ]] || exit 64

TARGET=/usr/local/sbin/celikom-mirror-sync
R=/home/celikom-mirror/github-mirror.git
S=/home/celikom-mirror/.ssh
BACKUP_DIR=/var/backups/celikom-mirror-sync
EXPECTED_SHA256=356c513eb76079220e08c4b822616404a46405f43a276691333534e17aef790a
FG="ssh -i $S/forgejo-write -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$S/forgejo_known_hosts -o BatchMode=yes"

[[ -f "$TARGET" && ! -L "$TARGET" && "$(stat -c '%u:%a' "$TARGET")" == 0:755 ]]
[[ -d "$R" && ! -L "$R" ]]
systemctl is-active --quiet celikom-mirror-sync.timer
if systemctl is-active --quiet celikom-mirror-sync.service; then
  echo FLOKI_MIRROR_SERVICE_ALREADY_ACTIVE
  exit 75
fi

tmp=$(mktemp -d /tmp/celikom-mirror-w208.XXXXXXXX)
trap 'rm -rf -- "$tmp"' EXIT
cat > "$tmp/new-script" <<'SYNC_SCRIPT'
#!/bin/bash
set -Eeuo pipefail
export GIT_TERMINAL_PROMPT=0
DRY_RUN=0
if [[ $# -eq 1 && "$1" == "--dry-run" ]]; then
  DRY_RUN=1
elif [[ $# -ne 0 ]]; then
  echo MIRROR_INVALID_ARGUMENTS
  exit 64
fi

R=/home/celikom-mirror/github-mirror.git
S=/home/celikom-mirror/.ssh
ANDROID_REF=refs/heads/experiment/android-a1-metrica-init-state-observer-arm13-20261112
GH="ssh -i $S/github-readonly -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$S/known_hosts -o BatchMode=yes"
FG="ssh -i $S/forgejo-write -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$S/forgejo_known_hosts -o BatchMode=yes"

[[ "$(id -un)" == celikom-mirror ]] || { echo MIRROR_WRONG_SERVICE_USER; exit 1; }
[[ -d "$R" && ! -L "$R" ]] || { echo MIRROR_REPO_MISSING; exit 1; }
[[ "$(git --git-dir="$R" remote get-url origin)" == 'git@github.com:manufact-test/nomusic.git' ]] || { echo MIRROR_GITHUB_REMOTE_MISMATCH; exit 1; }
[[ "$(git --git-dir="$R" remote get-url forgejo)" == 'git@127.0.0.1:celadmin/nomusic.git' ]] || { echo MIRROR_FORGEJO_REMOTE_MISMATCH; exit 1; }

exec 9>"$R/.celikom-sync.lock"
flock -w 30 9 || { echo MIRROR_LOCK_BUSY; exit 75; }
T=$(mktemp -d /tmp/celikom-mirror-sync.XXXXXXXX)
trap 'rm -rf -- "$T"' EXIT

LOCAL="$T/local.refs"
REMOTE="$T/remote.refs"
PUSH_REFS="$T/push-refspecs"
ANDROID_BEFORE="$T/android-before.txt"

printf '%s\n' '=== FETCH GITHUB ==='
GIT_SSH_COMMAND="$GH" timeout --kill-after=15s 240 git --git-dir="$R" fetch --quiet --no-prune origin

git --git-dir="$R" for-each-ref --format='%(objectname) %(refname)' refs/heads refs/tags | LC_ALL=C sort > "$LOCAL"
GIT_SSH_COMMAND="$FG" timeout --kill-after=15s 240 git --git-dir="$R" ls-remote --heads --tags forgejo |
  awk '$2 !~ /\^\{\}$/ {print $1 " " $2}' | LC_ALL=C sort > "$REMOTE"

local_heads=$(awk '$2 ~ /^refs\/heads\// {n++} END {print n+0}' "$LOCAL")
remote_heads=$(awk '$2 ~ /^refs\/heads\// {n++} END {print n+0}' "$REMOTE")
[[ "$local_heads" -ge 1400 && "$remote_heads" -ge 1400 ]] || { echo MIRROR_REF_INVENTORY_INCOMPLETE; exit 1; }

echo "MIRROR_GITHUB_HEADS=$local_heads"
echo "MIRROR_FORGEJO_HEADS=$remote_heads"

python3 - "$LOCAL" "$REMOTE" "$R" "$PUSH_REFS" "$ANDROID_REF" "$ANDROID_BEFORE" <<'PY'
import pathlib, subprocess, sys
local_file, remote_file, repo, push_file, android_ref, android_before_file = sys.argv[1:]

def parse(path):
    result = {}
    for line in pathlib.Path(path).read_text().splitlines():
        fields = line.split()
        if len(fields) == 2:
            sha, ref = fields
            result[ref] = sha
    return result

local = parse(local_file)
remote = parse(remote_file)
push = []

for ref in sorted(set(local) | set(remote)):
    lsha, rsha = local.get(ref), remote.get(ref)
    if ref == android_ref:
        print(f"MIRROR_PRESERVED_ANDROID_REF github={lsha or 'missing'} forgejo={rsha or 'missing'}")
        continue
    if lsha is None:
        print(f"MIRROR_UNEXPECTED_REMOTE_ONLY ref={ref} forgejo={rsha}")
        sys.exit(1)
    if rsha is None:
        push.append(ref)
        continue
    if lsha == rsha:
        continue
    if ref.startswith("refs/tags/"):
        print(f"MIRROR_TAG_MISMATCH_REFUSED ref={ref} github={lsha} forgejo={rsha}")
        sys.exit(1)
    check = subprocess.run(
        ["git", f"--git-dir={repo}", "merge-base", "--is-ancestor", rsha, lsha],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
    )
    if check.returncode != 0:
        print(f"MIRROR_NON_FAST_FORWARD_REFUSED ref={ref} github={lsha} forgejo={rsha}")
        sys.exit(1)
    push.append(ref)

pathlib.Path(push_file).write_text("".join(f"{ref}:{ref}\n" for ref in push))
pathlib.Path(android_before_file).write_text((remote.get(android_ref) or "missing") + "\n")
print("MIRROR_PUSH_REF_COUNT=" + str(len(push)))
for ref in push:
    print("MIRROR_PUSH_REF=" + ref)
print("MIRROR_PREFLIGHT_SAFE=true")
PY

if [[ -s "$PUSH_REFS" ]]; then
  plan_bytes=$(wc -c < "$PUSH_REFS")
  [[ "$plan_bytes" -le 1048576 ]] || { echo MIRROR_PUSH_PLAN_TOO_LARGE; exit 1; }
  echo "MIRROR_PUSH_PLAN_BYTES=$plan_bytes"
  echo MIRROR_DRY_RUN_BEGIN
  GIT_SSH_COMMAND="$FG" timeout --kill-after=15s 240 xargs -s 1048576 -r -d '\n' git --git-dir="$R" push --dry-run --atomic forgejo < "$PUSH_REFS"
  echo MIRROR_DRY_RUN_OK
  if (( DRY_RUN )); then
    echo MIRROR_DRY_RUN_ONLY_OK=true
    exit 0
  fi
  GIT_SSH_COMMAND="$FG" timeout --kill-after=15s 240 xargs -s 1048576 -r -d '\n' git --git-dir="$R" push --atomic forgejo < "$PUSH_REFS"
  echo MIRROR_PUSH_OK
else
  echo MIRROR_NO_PUSH_NEEDED
  if (( DRY_RUN )); then
    echo MIRROR_DRY_RUN_ONLY_OK=true
    exit 0
  fi
fi

echo '=== REFRESH GITHUB BEFORE FINAL VERIFICATION ==='
GIT_SSH_COMMAND="$GH" timeout --kill-after=15s 240 git --git-dir="$R" fetch --quiet --no-prune origin
LOCAL_AFTER="$T/local-after.refs"
REMOTE_AFTER="$T/remote-after.refs"
git --git-dir="$R" for-each-ref --format='%(objectname) %(refname)' refs/heads refs/tags | LC_ALL=C sort > "$LOCAL_AFTER"
GIT_SSH_COMMAND="$FG" timeout --kill-after=15s 240 git --git-dir="$R" ls-remote --heads --tags forgejo |
  awk '$2 !~ /\^\{\}$/ {print $1 " " $2}' | LC_ALL=C sort > "$REMOTE_AFTER"
python3 - "$LOCAL_AFTER" "$REMOTE_AFTER" "$ANDROID_REF" "$ANDROID_BEFORE" <<'PY'
import pathlib, sys
local_file, remote_file, android_ref, android_before_file = sys.argv[1:]
def parse(path):
    result = {}
    for line in pathlib.Path(path).read_text().splitlines():
        fields = line.split()
        if len(fields) == 2:
            sha, ref = fields
            result[ref] = sha
    return result
local, remote = parse(local_file), parse(remote_file)
android_before = pathlib.Path(android_before_file).read_text().strip()
android_after = remote.get(android_ref) or "missing"
if android_after != android_before:
    print(f"MIRROR_ANDROID_FORGEJO_REF_CHANGED_UNEXPECTEDLY before={android_before} after={android_after}")
    sys.exit(1)
print("MIRROR_ANDROID_FORGEJO_SHA_PRESERVED=true")
diffs = []
for ref in sorted(set(local) | set(remote)):
    lsha, rsha = local.get(ref), remote.get(ref)
    if lsha == rsha:
        continue
    if ref == android_ref:
        print(f"MIRROR_VERIFIED_PRESERVED_ANDROID_DIVERGENCE github={lsha or 'missing'} forgejo={rsha or 'missing'}")
        diffs.append(ref)
        continue
    print(f"MIRROR_POST_PUSH_MISMATCH ref={ref} github={lsha or 'missing'} forgejo={rsha or 'missing'}")
    sys.exit(1)
if diffs:
    if len(diffs) != 1:
        print("MIRROR_UNEXPECTED_EXCEPTION_COUNT=" + str(len(diffs)))
        sys.exit(1)
    print("MIRROR_PARITY_EXACT_EXCEPT_ANDROID=true")
else:
    print("MIRROR_REFS_PARITY=EXACT")
print("MIRROR_POST_PUSH_GITHUB_REF_COUNT=" + str(len(local)))
print("MIRROR_POST_PUSH_FORGEJO_REF_COUNT=" + str(len(remote)))
print("CELIKOM_MIRROR_SYNC_OK")
PY
SYNC_SCRIPT
chmod 755 "$tmp" "$tmp/new-script"
bash -n "$tmp/new-script"
actual_sha=$(sha256sum "$tmp/new-script" | cut -d' ' -f1)
echo "FLOKI_MIRROR_SCRIPT_SHA256=$actual_sha"
[[ "$actual_sha" == "$EXPECTED_SHA256" ]] || {
  echo FLOKI_MIRROR_SCRIPT_SHA256_MISMATCH
  exit 1
}

install -d -o root -g root -m 700 "$BACKUP_DIR"
stamp=$(date -u +%Y%m%dT%H%M%SZ)
backup_script="$BACKUP_DIR/celikom-mirror-sync.pre-w208.$stamp"
cp -p -- "$TARGET" "$backup_script"
chmod 600 "$backup_script"

echo FLOKI_MIRROR_DRY_RUN_BEGIN
runuser -u celikom-mirror -- test -x "$tmp/new-script" || {
  echo FLOKI_MIRROR_TEMP_SCRIPT_NOT_ACCESSIBLE
  exit 1
}
runuser -u celikom-mirror -- "$tmp/new-script" --dry-run | tee "$tmp/preflight.log"
grep -Fq 'MIRROR_DRY_RUN_ONLY_OK=true' "$tmp/preflight.log" || {
  echo FLOKI_MIRROR_DRY_RUN_NOT_CONFIRMED
  exit 1
}
install -m 600 "$tmp/preflight.log" "$BACKUP_DIR/preflight.$stamp.log"

runuser -u celikom-mirror -- git --git-dir="$R" for-each-ref \
  --format='%(objectname) %(refname)' refs/heads refs/tags |
  LC_ALL=C sort > "$BACKUP_DIR/github-refs.pre-w208.$stamp"
runuser -u celikom-mirror -- env GIT_SSH_COMMAND="$FG" git --git-dir="$R" \
  ls-remote --heads --tags forgejo |
  awk '$2 !~ /\^\{\}$/ {print $1 " " $2}' | LC_ALL=C sort \
  > "$BACKUP_DIR/forgejo-refs.pre-w208.$stamp"
sha256sum "$backup_script" "$BACKUP_DIR/preflight.$stamp.log" \
  "$BACKUP_DIR/github-refs.pre-w208.$stamp" "$BACKUP_DIR/forgejo-refs.pre-w208.$stamp" \
  > "$BACKUP_DIR/SHA256SUMS.pre-w208.$stamp"

install -o root -g root -m 755 "$tmp/new-script" "$TARGET"
echo "FLOKI_MIRROR_INSTALLED_SHA256=$(sha256sum "$TARGET" | cut -d' ' -f1)"
echo "FLOKI_MIRROR_BACKUP=$backup_script"

started=$(date +%s)
set +e
systemctl start celikom-mirror-sync.service
start_rc=$?
set -e
service_result=$(systemctl show celikom-mirror-sync.service -p Result --value)
service_status=$(systemctl show celikom-mirror-sync.service -p ExecMainStatus --value)
timer_active=$(systemctl is-active celikom-mirror-sync.timer)
timer_enabled=$(systemctl is-enabled celikom-mirror-sync.timer)
journalctl -u celikom-mirror-sync.service --since "@$started" -n 120 --no-pager -o cat \
  > "$tmp/service.log" 2>/dev/null || true
cat "$tmp/service.log"
echo "FLOKI_MIRROR_SERVICE_RESULT=$service_result"
echo "FLOKI_MIRROR_SERVICE_STATUS=$service_status"
echo "FLOKI_MIRROR_TIMER_ACTIVE=$timer_active"
echo "FLOKI_MIRROR_TIMER_ENABLED=$timer_enabled"

[[ "$start_rc" == 0 && "$service_result" == success && "$service_status" == 0 ]] || {
  echo FLOKI_MIRROR_SERVICE_RUN_FAILED
  exit 1
}
[[ "$timer_active" == active && "$timer_enabled" == enabled ]] || {
  echo FLOKI_MIRROR_TIMER_NOT_HEALTHY
  exit 1
}
grep -Fq 'CELIKOM_MIRROR_SYNC_OK' "$tmp/service.log" || {
  echo FLOKI_MIRROR_SUCCESS_MARKER_MISSING
  exit 1
}
if ! grep -Fq 'MIRROR_PARITY_EXACT_EXCEPT_ANDROID=true' "$tmp/service.log" &&
   ! grep -Fq 'MIRROR_REFS_PARITY=EXACT' "$tmp/service.log"; then
  echo FLOKI_MIRROR_PARITY_MARKER_MISSING
  exit 1
fi

echo FLOKI_MIRROR_W208_REPAIR_OK
