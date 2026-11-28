#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
echo WINDOWS_OWNER_DELIVERY_INVENTORY_BEGIN
for base in /usr/local/lib/celikom-windows-intake /root/celikom-release-import /srv/celikom-releases/windows/stable /root/celikom-cutover-prepared; do
  if [[ -d "$base" && ! -L "$base" ]]; then
    stat -c 'WIN_DIRECTORY %n %U:%a' "$base"
  fi
done
for f in /usr/local/lib/celikom-windows-intake/windows-stable-publish-floki.mjs /root/celikom-release-import/windows-0.24.56/manifest-public-key.der /root/celikom-release-import/windows-0.24.56/0.24.56/manifest.json /root/celikom-cutover-prepared/windows-stable-locations.conf; do
  [[ ! -f "$f" ]] || stat -c 'WIN_FILE %n %U:%a %s' "$f"
done
if [[ -L /srv/celikom-releases/windows/stable/current ]]; then
  echo "WIN_CURRENT=$(readlink /srv/celikom-releases/windows/stable/current)"
fi
for root in /etc/nginx/sites-enabled /etc/nginx/conf.d /root/celikom-cutover-prepared; do
  if [[ -d "$root" ]]; then
    grep -RnE -m 4 'downloads/windows|CELIKOM-Windows-0\.24\.55\.exe|windows/stable/current' "$root" 2>/dev/null | grep -v -E 'password|secret|htpasswd' | head -n 24 || true
  fi
done

ROOT=/srv/celikom-releases/windows/stable
OWNER=/srv/celikom-releases/owner-downloads
SPOOL=/srv/celikom/ci-runner/runner/celikom-windows-signed-spool
echo WINDOWS_ROOT_CONSUMER_STATE_BEGIN
for unit in celikom-windows-signed-owner.timer celikom-windows-signed-owner.service; do
  printf 'WIN_SYSTEMD %s ' "$unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p UnitFileState --no-pager 2>/dev/null | tr '\n' ' ' || true
  echo
done
if [[ -L "$ROOT/current" ]]; then
  printf 'WIN_STABLE_CURRENT_TARGET='
  readlink "$ROOT/current" || true
  printf 'WIN_STABLE_CURRENT_REALPATH='
  readlink -f "$ROOT/current" || true
else
  echo WIN_STABLE_CURRENT=missing
fi
if [[ -f "$ROOT/current/manifest.json" && ! -L "$ROOT/current/manifest.json" ]]; then
  python3 - "$ROOT/current/manifest.json" <<'PY'
import json,sys
try:
    d=json.load(open(sys.argv[1],encoding="utf-8"))
    print("WIN_STABLE_CURRENT_MANIFEST",
          "version="+str(d.get("version","")),
          "sequence="+str(d.get("sequence","")),
          "sha256="+str(d.get("sha256","")),
          "packageSize="+str(d.get("packageSize","")))
except Exception:
    print("WIN_STABLE_CURRENT_MANIFEST_PARSE_FAILED")
PY
else
  echo WIN_STABLE_CURRENT_MANIFEST=missing
fi
for f in "$ROOT/owner-verified.json" "$OWNER/CELIKOM-Windows-latest.exe"; do
  if [[ -f "$f" && ! -L "$f" ]]; then
    stat -c 'WIN_OWNER_RELEASE_FILE %n %U:%a %s' "$f"
    if [[ "$f" == "$ROOT/owner-verified.json" ]]; then
      python3 - "$f" <<'PY'
import json,sys
try:
    d=json.load(open(sys.argv[1],encoding="utf-8"))
    print("WIN_OWNER_VERIFIED_RECEIPT",
          "version="+str(d.get("version","")),
          "sequence="+str(d.get("sequence","")),
          "sha256="+str(d.get("sha256","")),
          "https_verified="+str(d.get("https_verified","")))
except Exception:
    print("WIN_OWNER_VERIFIED_RECEIPT_PARSE_FAILED")
PY
    fi
  else
    echo "WIN_OWNER_RELEASE_FILE_MISSING $f"
  fi
done
if [[ -d "$SPOOL" && ! -L "$SPOOL" ]]; then
  find "$SPOOL" -maxdepth 1 -type f -printf 'WIN_SPOOL_FILE %f %s bytes\n' | sort
else
  echo WIN_SPOOL_DIRECTORY=missing
fi
echo WIN_PUBLIC_DNS_BEGIN
getent ahostsv4 celikom.com 2>/dev/null | awk '{print "WIN_CELIKOM_DNS "$1}' | sort -u || true
echo WIN_PUBLIC_STABLE_HTTP_BEGIN
curl -sS -I --max-time 12 https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json 2>&1 | sed -n '1,12p' || true
echo WIN_PUBLIC_OWNER_ROUTE_HTTP_BEGIN
curl -sS -I --max-time 12 https://celikom.com/downloads/windows/CELIKOM-Windows-latest.exe 2>&1 | sed -n '1,12p' || true
echo WIN_NGINX_WINDOWS_ROUTE_CONFIG_BEGIN
for root in /etc/nginx/sites-enabled /etc/nginx/conf.d /root/celikom-cutover-prepared; do
  if [[ -d "$root" ]]; then
    grep -RnE -m 8 'CELIKOM/Windows/Updates/stable|downloads/windows|/srv/celikom-releases/windows/stable|owner-downloads|proxy_pass' "$root" 2>/dev/null |
      grep -v -E 'password|secret|htpasswd|authorization|basic_auth' | head -n 40 || true
  fi
done
echo WIN_NGINX_WINDOWS_ROUTE_CONFIG_END
echo WINDOWS_ROOT_CONSUMER_STATE_END

echo WINDOWS_CUSTOMER_STABLE_CONSUMER_STATE_BEGIN
MIRROR=/home/celikom-mirror/github-mirror.git
for unit in celikom-mirror-sync.timer celikom-mirror-sync.service; do
  printf 'WIN_MIRROR_SYSTEMD %s ' "$unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p UnitFileState -p LastTriggerUSec -p ExecMainStatus --no-pager 2>/dev/null | tr '\n' ' ' || true
  echo
done
echo WIN_MIRROR_SYNC_UNIT_DETAILS_BEGIN
systemctl show celikom-mirror-sync.service -p FragmentPath -p DropInPaths -p ExecStart -p User -p Group -p WorkingDirectory --no-pager 2>/dev/null |
  sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(token|password|secret|private[_-]?key|api[_-]?key|authorization|extraheader|credential|bearer|passphrase)([[:space:]]*[:=][[:space:]]*).*$#\1\2[redacted]#Ig' || true
unit_file=$(systemctl show celikom-mirror-sync.service -p FragmentPath --value 2>/dev/null || true)
if [[ -n "$unit_file" && -f "$unit_file" ]]; then
  grep -nE '^[[:space:]]*(User|Group|WorkingDirectory|ExecStart|ExecStartPre|ExecStartPost|EnvironmentFile)=' "$unit_file" |
    sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(token|password|secret|private[_-]?key|api[_-]?key|authorization|extraheader|credential|bearer|passphrase)([[:space:]]*[:=][[:space:]]*).*$#\1\2[redacted]#Ig' || true
fi
exec_path=$(systemctl show celikom-mirror-sync.service -p ExecStart --value 2>/dev/null |
  sed -n 's/.*path=\([^ ;]*\).*/\1/p' | head -n 1)
if [[ -n "$exec_path" && -f "$exec_path" ]]; then
  exec_path=$(readlink -f "$exec_path" 2>/dev/null || printf '%s' "$exec_path")
  stat -c 'WIN_MIRROR_EXEC_FILE %n %U:%a %s' "$exec_path" || true
  sha256sum "$exec_path" | sed 's#  .*#  [service-script]#' || true
  echo WIN_MIRROR_EXEC_SCRIPT_BEGIN
  sed -n '1,160p' "$exec_path" 2>/dev/null |
    sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(ssh://)[^/@ ]+@#\1[redacted]@#g; s#(token|password|secret|private[_-]?key|api[_-]?key|authorization|extraheader|credential|bearer|passphrase)([[:space:]]*[:=][[:space:]]*).*$#\1\2[redacted]#Ig' || true
  echo WIN_MIRROR_EXEC_SCRIPT_END
else
  echo WIN_MIRROR_EXEC_FILE=not_resolved
fi
echo WIN_MIRROR_SYNC_UNIT_DETAILS_END
if [[ -d "$MIRROR" && ! -L "$MIRROR" ]]; then
  mirror_head=$(runuser -u celikom-mirror -- git --git-dir="$MIRROR" rev-parse refs/heads/main 2>/dev/null || true)
  echo "WIN_MIRROR_MAIN_COMMIT=$mirror_head"
  runuser -u celikom-mirror -- git --git-dir="$MIRROR" show refs/heads/main:.github/release/windows-customer-stable.json 2>/dev/null |
    python3 -c 'import json,sys; d=json.load(sys.stdin); a=d.get("approved") or {}; print("WIN_MIRROR_CUSTOMER_APPROVAL", "version="+str(a.get("version","none")), "sequence="+str(a.get("sequence","")), "sha256="+str(a.get("sha256","")), "owner_accepted="+str(a.get("owner_accepted","")))' || true
  echo WIN_MIRROR_REMOTES_BEGIN
  SOURCE_REMOTE=""
  SOURCE_FETCH_URL=""
  TARGET_REMOTE=""
  TARGET_PUSH_URL=""
  MIRROR_SSH_DIR=/home/celikom-mirror/.ssh
  MIRROR_GITHUB_SSH="ssh -i $MIRROR_SSH_DIR/github-readonly -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$MIRROR_SSH_DIR/known_hosts -o BatchMode=yes"
  MIRROR_FORGEJO_SSH="ssh -i $MIRROR_SSH_DIR/forgejo-write -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$MIRROR_SSH_DIR/forgejo_known_hosts -o BatchMode=yes"
  while IFS= read -r remote; do
    fetch_url=$(runuser -u celikom-mirror -- git --git-dir="$MIRROR" remote get-url "$remote" 2>/dev/null || true)
    push_url=$(runuser -u celikom-mirror -- git --git-dir="$MIRROR" remote get-url --push "$remote" 2>/dev/null || true)
    safe_fetch=$(printf '%s' "$fetch_url" | sed -E 's#(https?://)[^/@]+@#\1[redacted]@#g; s#(ssh://)[^/@]+@#\1[redacted]@#g; s#^[^/@]+@#[redacted]@#; s#([?&](token|key|password|secret)=)[^& ]+#\1[redacted]#Ig')
    safe_push=$(printf '%s' "$push_url" | sed -E 's#(https?://)[^/@]+@#\1[redacted]@#g; s#(ssh://)[^/@]+@#\1[redacted]@#g; s#^[^/@]+@#[redacted]@#; s#([?&](token|key|password|secret)=)[^& ]+#\1[redacted]#Ig')
    echo "WIN_MIRROR_REMOTE name=$remote fetch=$safe_fetch push=$safe_push"
    if [[ "$fetch_url" == *github.com:manufact-test/nomusic.git* ||
          "$fetch_url" == *github.com/manufact-test/nomusic.git* ]]; then
      SOURCE_REMOTE="$remote"
      SOURCE_FETCH_URL="$fetch_url"
    fi
    if [[ "$push_url" == *127.0.0.1:celadmin/nomusic.git* ||
          "$push_url" == *127.0.0.1/celadmin/nomusic.git* ]]; then
      TARGET_REMOTE="$remote"
      TARGET_PUSH_URL="$push_url"
    fi
  done < <(runuser -u celikom-mirror -- git --git-dir="$MIRROR" remote 2>/dev/null || true)
  echo "WIN_MIRROR_SOURCE_REMOTE=$SOURCE_REMOTE"
  echo "WIN_MIRROR_TARGET_REMOTE=$TARGET_REMOTE"
  [[ -n "$SOURCE_REMOTE" && -n "$TARGET_REMOTE" && -n "$SOURCE_FETCH_URL" && -n "$TARGET_PUSH_URL" ]] || {
    echo WIN_MIRROR_REMOTE_DISCOVERY_FAILED
    exit 1
  }
  MIRROR_AUDIT_TMP=$(mktemp -d /tmp/celikom-mirror-audit.XXXXXXXX)
  trap 'rm -rf -- "$MIRROR_AUDIT_TMP"' EXIT
  FORGEJO_CANDIDATES="$MIRROR_AUDIT_TMP/forgejo-repo-candidates.txt"
  find /var/lib /home /srv -maxdepth 8 -type d -path '*/celadmin/nomusic.git' -print 2>/dev/null | LC_ALL=C sort -u > "$FORGEJO_CANDIDATES"
  candidate_count=$(awk 'END { print NR+0 }' "$FORGEJO_CANDIDATES")
  echo "WIN_MIRROR_FORGEJO_REPO_CANDIDATE_COUNT=$candidate_count"
  if [[ "$candidate_count" -ne 1 ]]; then
    sed -n '1,10p' "$FORGEJO_CANDIDATES" | sed 's#^#WIN_MIRROR_FORGEJO_REPO_CANDIDATE=#'
    echo WIN_MIRROR_FORGEJO_REPO_PATH_AMBIGUOUS
    exit 1
  fi
  FORGEJO_GIT_DIR=$(head -n 1 "$FORGEJO_CANDIDATES")
  [[ -d "$FORGEJO_GIT_DIR" ]] || {
    echo WIN_MIRROR_FORGEJO_REPO_PATH_MISSING
    exit 1
  }
  is_bare=$(git --git-dir="$FORGEJO_GIT_DIR" rev-parse --is-bare-repository 2>/dev/null || true)
  [[ "$is_bare" == true ]] || {
    echo WIN_MIRROR_FORGEJO_REPO_NOT_BARE
    exit 1
  }
  echo "WIN_MIRROR_FORGEJO_REPO_PATH=$FORGEJO_GIT_DIR"
  echo WIN_MIRROR_FORGEJO_ENTRYPOINT_BEGIN
  for unit in forgejo.service gitea.service; do
    systemctl show "$unit" -p LoadState -p ActiveState -p FragmentPath -p User -p Group -p ExecStart --no-pager 2>/dev/null |
      sed -E 's/--token=[^ ]+/--token=[redacted]/g; s/--password=[^ ]+/--password=[redacted]/g' |
      sed "s#^#WIN_MIRROR_FORGEJO_UNIT $unit #"
  done
  sshd -T 2>/dev/null | grep -Ei '^authorizedkeys(command|commanduser|file) ' |
    sed 's#^#WIN_MIRROR_SSHD #'
  git_home=$(getent passwd git | cut -d: -f6 || true)
  echo "WIN_MIRROR_GIT_ACCOUNT_HOME=$git_home"
  if [[ -n "$git_home" && -f "$git_home/.ssh/authorized_keys" ]]; then
    awk '{
      if (match($0, /command="[^"]+"/)) {
        command = substr($0, RSTART, RLENGTH)
        gsub(/--hash=[^ ]+/, "--hash=[redacted]", command)
        gsub(/--token=[^ ]+/, "--token=[redacted]", command)
        print "WIN_MIRROR_GIT_AUTHORIZED_COMMAND=" command
      }
    }' "$git_home/.ssh/authorized_keys"
  else
    echo WIN_MIRROR_GIT_AUTHORIZED_KEYS_NOT_FOUND
  fi
  while IFS= read -r config_file; do
    [[ -n "$config_file" ]] || continue
    awk -v config_path="$config_file" '
      /^\[repository\][[:space:]]*$/ { section="repository"; next }
      /^\[server\][[:space:]]*$/ { section="server"; next }
      /^\[/ { section=""; next }
      section=="repository" && /^[[:space:]]*ROOT[[:space:]]*=/ {
        value=substr($0, index($0, "=")+1); gsub(/^[[:space:]]+|[[:space:]]+$/, "", value)
        print "WIN_MIRROR_FORGEJO_CONFIG path=" config_path " repository_ROOT=" value
      }
      section=="server" && /^[[:space:]]*APP_DATA_PATH[[:space:]]*=/ {
        value=substr($0, index($0, "=")+1); gsub(/^[[:space:]]+|[[:space:]]+$/, "", value)
        print "WIN_MIRROR_FORGEJO_CONFIG path=" config_path " APP_DATA_PATH=" value
      }
    ' "$config_file"
  done < <(find /etc /var/lib/forgejo /var/lib/gitea -maxdepth 5 -type f -name app.ini -print 2>/dev/null | LC_ALL=C sort -u)
  echo WIN_MIRROR_FORGEJO_ENTRYPOINT_END
  GITHUB_REFS="$MIRROR_AUDIT_TMP/github.refs"
  FORGEJO_REFS="$MIRROR_AUDIT_TMP/forgejo.refs"
  GITHUB_ERROR="$MIRROR_AUDIT_TMP/github.error"
  git --git-dir="$FORGEJO_GIT_DIR" for-each-ref --format='%(objectname) %(refname)' refs/heads refs/tags > "$FORGEJO_REFS"
  if timeout --kill-after=15s 240s runuser -u celikom-mirror -- env GIT_SSH_COMMAND="$MIRROR_GITHUB_SSH" git --git-dir="$MIRROR" ls-remote --heads --tags "$SOURCE_FETCH_URL" > "$GITHUB_REFS" 2> "$GITHUB_ERROR"; then
    :
  else
    ls_status=$?
    echo "WIN_MIRROR_REMOTE_ENUMERATION_FAILED remote=$SOURCE_REMOTE status=$ls_status"
    exit 1
  fi
  FORGEJO_OBJECTS=$(realpath -e "$FORGEJO_GIT_DIR/objects")
  MIRROR_OBJECTS=$(realpath -e "$MIRROR/objects")
  TEMP_OBJECT_REPO="$MIRROR_AUDIT_TMP/objects.git"
  git init --bare "$TEMP_OBJECT_REPO" >/dev/null
  printf '%s\n%s\n' "$FORGEJO_OBJECTS" "$MIRROR_OBJECTS" > "$TEMP_OBJECT_REPO/objects/info/alternates"
  python3 - "$GITHUB_REFS" "$FORGEJO_REFS" "$TEMP_OBJECT_REPO" "$SOURCE_FETCH_URL" "$MIRROR_GITHUB_SSH" <<'PY'
import os, pathlib, subprocess, sys

github_file, forgejo_file, object_repo, github_url, github_ssh = sys.argv[1:]

def parse_refs(path):
    heads, tags = {}, {}
    for raw in pathlib.Path(path).read_text(encoding="utf-8").splitlines():
        fields = raw.split()
        if len(fields) != 2:
            continue
        sha, ref = fields
        if ref.endswith("^{}"):
            continue
        if ref.startswith("refs/heads/"):
            heads[ref] = sha
        elif ref.startswith("refs/tags/"):
            tags[ref] = sha
    return heads, tags

def run_git(args, timeout=240, ssh=None):
    env = os.environ.copy()
    env["GIT_TERMINAL_PROMPT"] = "0"
    if ssh:
        env["GIT_SSH_COMMAND"] = ssh
    return subprocess.run(args, env=env, text=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=timeout)

github_heads, github_tags = parse_refs(github_file)
forgejo_heads, forgejo_tags = parse_refs(forgejo_file)
print("WIN_MIRROR_GITHUB_HEAD_COUNT=" + str(len(github_heads)))
print("WIN_MIRROR_FORGEJO_HEAD_COUNT=" + str(len(forgejo_heads)))
print("WIN_MIRROR_GITHUB_TAG_COUNT=" + str(len(github_tags)))
print("WIN_MIRROR_FORGEJO_TAG_COUNT=" + str(len(forgejo_tags)))
if not github_heads or not forgejo_heads:
    print("WIN_MIRROR_REMOTE_INVENTORY_EMPTY")
    sys.exit(1)

head_mismatches = [
    ref for ref in sorted(set(github_heads) | set(forgejo_heads))
    if github_heads.get(ref) != forgejo_heads.get(ref)
]
branch_mismatches = [
    ref for ref in head_mismatches
    if ref in github_heads and ref in forgejo_heads
]
if branch_mismatches:
    github_specs = [
        "+" + ref + ":refs/inspect/github/" + ref[len("refs/heads/"):]
        for ref in branch_mismatches
    ]
    fetched = run_git(
        ["git", "--git-dir=" + object_repo, "fetch", "--no-tags", "--no-write-fetch-head", github_url, *github_specs],
        ssh=github_ssh,
    )
    if fetched.returncode != 0:
        print("WIN_MIRROR_ANCESTRY_FETCH_FAILED side=github status=" + str(fetched.returncode))
        sys.exit(1)

difference_count = 0
for ref in head_mismatches:
    github_sha = github_heads.get(ref, "missing")
    forgejo_sha = forgejo_heads.get(ref, "missing")
    if github_sha == "missing":
        relation = "FORGEJO_ONLY"
    elif forgejo_sha == "missing":
        relation = "GITHUB_ONLY"
    else:
        branch = ref[len("refs/heads/"):]
        github_ref = "refs/inspect/github/" + branch
        fetched_sha = run_git(["git", "--git-dir=" + object_repo, "rev-parse", github_ref], timeout=30)
        if fetched_sha.returncode != 0 or fetched_sha.stdout.strip() != github_sha:
            print("WIN_MIRROR_GITHUB_REF_MOVED_DURING_AUDIT ref=" + ref)
            sys.exit(1)
        exists = run_git(["git", "--git-dir=" + object_repo, "cat-file", "-e", forgejo_sha + "^{commit}"], timeout=30)
        if exists.returncode != 0:
            print("WIN_MIRROR_FORGEJO_OBJECT_MISSING ref=" + ref)
            sys.exit(1)
        gh_ancestor = run_git(["git", "--git-dir=" + object_repo, "merge-base", "--is-ancestor", github_ref, forgejo_sha], timeout=30)
        fj_ancestor = run_git(["git", "--git-dir=" + object_repo, "merge-base", "--is-ancestor", forgejo_sha, github_ref], timeout=30)
        if gh_ancestor.returncode == 0:
            relation = "FORGEJO_AHEAD_FAST_FORWARD"
        elif fj_ancestor.returncode == 0:
            relation = "GITHUB_AHEAD_FAST_FORWARD"
        elif gh_ancestor.returncode == 1 and fj_ancestor.returncode == 1:
            relation = "DIVERGED"
        else:
            print("WIN_MIRROR_ANCESTRY_CHECK_FAILED ref=" + ref)
            sys.exit(1)
    difference_count += 1
    print("WIN_MIRROR_REF_COMPARE ref=" + ref + " github_sha=" + github_sha + " forgejo_sha=" + forgejo_sha + " relation=" + relation)

tag_mismatches = [
    ref for ref in sorted(set(github_tags) | set(forgejo_tags))
    if github_tags.get(ref) != forgejo_tags.get(ref)
]
for ref in tag_mismatches:
    github_sha = github_tags.get(ref, "missing")
    forgejo_sha = forgejo_tags.get(ref, "missing")
    if github_sha == "missing":
        relation = "FORGEJO_TAG_ONLY"
    elif forgejo_sha == "missing":
        relation = "GITHUB_TAG_ONLY"
    else:
        relation = "TAG_OBJECT_MISMATCH"
    difference_count += 1
    print("WIN_MIRROR_REF_COMPARE ref=" + ref + " github_sha=" + github_sha + " forgejo_sha=" + forgejo_sha + " relation=" + relation)

print("WIN_MIRROR_REF_DIFFERENCE_COUNT=" + str(difference_count))
print("WIN_MIRROR_REFS_PARITY=" + ("EXACT" if difference_count == 0 else "DIFFERENT"))
PY
  FEATURE_REF=refs/heads/feature/api-range
  FEATURE_GITHUB_SHA=$(git --git-dir="$TEMP_OBJECT_REPO" rev-parse --verify "refs/inspect/github/feature/api-range" 2>/dev/null || true)
  FEATURE_FORGEJO_SHA=$(git --git-dir="$FORGEJO_GIT_DIR" rev-parse --verify "$FEATURE_REF^{commit}" 2>/dev/null || true)
  if [[ -n "$FEATURE_GITHUB_SHA" && -n "$FEATURE_FORGEJO_SHA" ]]; then
    FEATURE_MERGE_BASE=$(git --git-dir="$TEMP_OBJECT_REPO" merge-base "$FEATURE_GITHUB_SHA" "$FEATURE_FORGEJO_SHA")
    echo "WIN_MIRROR_FEATURE_API_RANGE_GITHUB_SHA=$FEATURE_GITHUB_SHA"
    echo "WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_SHA=$FEATURE_FORGEJO_SHA"
    echo "WIN_MIRROR_FEATURE_API_RANGE_MERGE_BASE=$FEATURE_MERGE_BASE"
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_COMMITS_BEGIN
    git --git-dir="$TEMP_OBJECT_REPO" log --format='%H %ad %s' --date=short "$FEATURE_MERGE_BASE..$FEATURE_FORGEJO_SHA"
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_COMMITS_END
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_FILES_BEGIN
    git --git-dir="$TEMP_OBJECT_REPO" diff --name-status "$FEATURE_MERGE_BASE..$FEATURE_FORGEJO_SHA"
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_FILES_END
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_STAT_BEGIN
    git --git-dir="$TEMP_OBJECT_REPO" diff --stat "$FEATURE_MERGE_BASE..$FEATURE_FORGEJO_SHA"
    echo WIN_MIRROR_FEATURE_API_RANGE_FORGEJO_ONLY_STAT_END
  else
    echo WIN_MIRROR_FEATURE_API_RANGE_HISTORY_UNAVAILABLE
  fi
  echo WIN_MIRROR_REMOTE_INVENTORY_END
  echo WIN_MIRROR_REMOTES_END
else
  echo WIN_MIRROR_DIRECTORY=missing
fi
journalctl -u celikom-mirror-sync.service -n 25 --no-pager -o cat 2>/dev/null | tail -n 50 || true
CUSTOMER=/srv/celikom-releases/public/windows-customer-stable
for unit in celikom-windows-customer-stable.timer celikom-windows-customer-stable.service; do
  printf 'WIN_CUSTOMER_SYSTEMD %s ' "$unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p UnitFileState -p LastTriggerUSec -p ExecMainStatus --no-pager 2>/dev/null | tr '\n' ' ' || true
  echo
done
if [[ -d "$CUSTOMER" && ! -L "$CUSTOMER" ]]; then
  for f in latest.json accepted.json; do
    if [[ -f "$CUSTOMER/$f" && ! -L "$CUSTOMER/$f" ]]; then
      python3 - "$CUSTOMER/$f" "$f" <<'PY'
import json,sys
d=json.load(open(sys.argv[1],encoding='utf-8'))
if sys.argv[2]=='latest.json':
    print('WIN_CUSTOMER_LATEST', 'version='+str(d.get('version','')), 'sequence='+str(d.get('sequence','')), 'sha256='+str(d.get('sha256','')))
else:
    print('WIN_CUSTOMER_ACCEPTED', 'version='+str(d.get('version','')), 'sequence='+str(d.get('sequence','')), 'sha256='+str(d.get('sha256','')), 'https_verified='+str(d.get('https_verified','')))
PY
    else
      echo "WIN_CUSTOMER_FILE_MISSING $CUSTOMER/$f"
    fi
  done
else
  echo WIN_CUSTOMER_DIRECTORY=missing
fi
journalctl -u celikom-windows-customer-stable.service -n 25 --no-pager -o cat 2>/dev/null | tail -n 50 || true
echo WIN_CUSTOMER_PUBLIC_LATEST_BEGIN
curl --proto '=https' -fsS --max-time 15 https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json 2>&1 |
  python3 -c 'import json,sys; d=json.load(sys.stdin); print("WIN_CUSTOMER_PUBLIC_LATEST", "version="+str(d.get("version","")), "sequence="+str(d.get("sequence","")), "sha256="+str(d.get("sha256","")))' || true
for url in https://celikom.com/CELIKOM/Windows/Updates/stable/0.24.64/manifest.json https://celikom.com/CELIKOM/Windows/Updates/stable/0.24.64/CELIKOM-Windows-0.24.64.exe https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe; do
  printf 'WIN_CUSTOMER_PUBLIC_HEAD %s ' "$url"
  curl --proto '=https' -sSI --max-time 15 "$url" 2>&1 | sed -n '1,5p' | tr '\n' ' '
  echo
done
echo WINDOWS_CUSTOMER_STABLE_CONSUMER_STATE_END

echo WINDOWS_GITHUB_RUNNER_AGENT_STATE_BEGIN
RUNNER_ROOT=/srv/celikom/ci-runner/runner
RUNNER_HOME=/home/runner
for path in "$RUNNER_HOME" "$RUNNER_ROOT" "$RUNNER_HOME/celikom-windows-signed-spool" "$RUNNER_ROOT/celikom-windows-signed-spool"; do
  if [[ -e "$path" || -L "$path" ]]; then
    stat -c 'WIN_RUNNER_PATH %n type=%F owner=%U:%G mode=%a size=%s' "$path" 2>/dev/null || true
    printf 'WIN_RUNNER_REALPATH %s=' "$path"
    readlink -f "$path" 2>/dev/null || true
  else
    echo "WIN_RUNNER_PATH_MISSING $path"
  fi
done
for path in "$RUNNER_HOME/celikom-windows-signed-spool" "$RUNNER_ROOT/celikom-windows-signed-spool"; do
  if [[ -d "$path" && ! -L "$path" ]]; then
    find "$path" -maxdepth 1 -type f -printf 'WIN_RUNNER_SPOOL_FILE %p %s bytes %TY-%Tm-%TdT%TH:%TM:%TS\n' | sort
  elif [[ -d "$path" ]]; then
    real=$(readlink -f "$path" 2>/dev/null || true)
    if [[ -n "$real" && -d "$real" ]]; then
      find "$real" -maxdepth 1 -type f -printf 'WIN_RUNNER_SPOOL_FILE %p %s bytes %TY-%Tm-%TdT%TH:%TM:%TS\n' | sort
    fi
  fi
done

mapfile -t RUNNER_UNITS < <(
  {
    systemctl list-unit-files --type=service --no-legend 2>/dev/null | awk '{print $1}'
    systemctl list-units --all --type=service --no-legend 2>/dev/null | awk '{print $1}'
  } | awk 'tolower($0) ~ /runner/' | sort -u
)
if [[ ${#RUNNER_UNITS[@]} -eq 0 ]]; then
  echo WIN_GITHUB_RUNNER_SERVICE_UNITS=not_found
else
  for unit in "${RUNNER_UNITS[@]}"; do
    echo "WIN_GITHUB_RUNNER_UNIT_BEGIN $unit"
    systemctl show "$unit" -p LoadState -p ActiveState -p SubState -p UnitFileState -p Result -p ExecMainStatus -p NRestarts -p ExecMainStartTimestamp -p ExecMainExitTimestamp --no-pager 2>/dev/null | sed 's/^/WIN_GITHUB_RUNNER_STATE /' || true
    echo WIN_GITHUB_RUNNER_JOURNAL_20261128_193840_194841_UTC_BEGIN
    journalctl -u "$unit" --since '2026-11-28 19:38:30 UTC' --until '2026-11-28 19:49:00 UTC' -n 220 --no-pager -o short-iso-precise 2>/dev/null |
      sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
      tail -n 220 || true
    echo WIN_GITHUB_RUNNER_JOURNAL_20261128_193840_194841_UTC_END
    echo "WIN_GITHUB_RUNNER_UNIT_END $unit"
  done
fi

for diag in "$RUNNER_ROOT/_diag" "$RUNNER_HOME/_diag"; do
  if [[ -d "$diag" && ! -L "$diag" ]]; then
    echo "WIN_GITHUB_RUNNER_DIAG_DIR $diag"
    find "$diag" -maxdepth 1 -type f \( -name 'Runner_*.log' -o -name 'Worker_*.log' \) -printf 'WIN_RUNNER_DIAG_FILE %f %s bytes %TY-%Tm-%TdT%TH:%TM:%TS\n' | sort
    while IFS= read -r file; do
      [[ -f "$file" && ! -L "$file" ]] || continue
      echo "WIN_RUNNER_DIAG_MATCHES_BEGIN $(basename "$file")"
      grep -hEi '2026-11-28[T ]19:(3[89]|4[0-8])' "$file" 2>/dev/null |
        grep -Ei 'error|fatal|exception|disconnect|offline|lost|shutdown|timeout|signal|failed|cancel|job|listener|message|runner|service' |
        sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
        tail -n 120 || true
      echo "WIN_RUNNER_DIAG_MATCHES_END $(basename "$file")"
    done < <(find "$diag" -maxdepth 1 -type f \( -name 'Runner_*.log' -o -name 'Worker_*.log' \) -print | sort)
  else
    echo "WIN_GITHUB_RUNNER_DIAG_DIR_MISSING $diag"
  fi
done
echo WINDOWS_GITHUB_RUNNER_AGENT_STATE_END

echo WINDOWS_SIGNED_ROOT_CONSUMER_DETAILED_STATE_BEGIN
for unit in celikom-windows-signed-owner.timer celikom-windows-signed-owner.service; do
  echo "WIN_SIGNED_OWNER_UNIT_BEGIN $unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p SubState -p UnitFileState -p Result -p ExecMainStatus -p ExecMainStartTimestamp -p ExecMainExitTimestamp -p NRestarts -p LastTriggerUSec -p NextElapseUSecRealtime --no-pager 2>/dev/null | sed 's/^/WIN_SIGNED_OWNER_STATE /' || true
  echo "WIN_SIGNED_OWNER_UNIT_END $unit"
done
systemctl list-timers --all --no-pager celikom-windows-signed-owner.timer 2>/dev/null | sed 's/^/WIN_SIGNED_OWNER_TIMER_LIST /' || true
echo WIN_SIGNED_OWNER_JOURNAL_20261128_193840_194841_UTC_BEGIN
journalctl -u celikom-windows-signed-owner.service --since '2026-11-28 19:38:30 UTC' --until '2026-11-28 19:49:00 UTC' -n 160 --no-pager -o short-iso-precise 2>/dev/null |
  sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
  tail -n 160 || true
echo WIN_SIGNED_OWNER_JOURNAL_20261128_193840_194841_UTC_END
echo WIN_SIGNED_OWNER_RECENT_JOURNAL_BEGIN
journalctl -u celikom-windows-signed-owner.service -n 80 --no-pager -o short-iso-precise 2>/dev/null |
  sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
  tail -n 80 || true
echo WIN_SIGNED_OWNER_RECENT_JOURNAL_END

RELEASE_02465="$ROOT/versions/0.24.65"
if [[ -d "$RELEASE_02465" && ! -L "$RELEASE_02465" ]]; then
  stat -c 'WIN_IMMUTABLE_02465_DIRECTORY %n %U:%G %a' "$RELEASE_02465"
  for f in manifest.json manifest.json.sig manifest-public-key.der CELIKOM-Windows-0.24.65.exe; do
    path="$RELEASE_02465/$f"
    if [[ -f "$path" && ! -L "$path" ]]; then
      stat -c 'WIN_IMMUTABLE_02465_FILE %n %U:%G %a %s bytes' "$path"
      sha256sum "$path" | sed 's#  .*#  [file]#'
    else
      echo "WIN_IMMUTABLE_02465_FILE_MISSING $f"
    fi
  done
  if [[ -f "$RELEASE_02465/manifest.json" && ! -L "$RELEASE_02465/manifest.json" ]]; then
    python3 - "$RELEASE_02465/manifest.json" <<'PY'
import json,sys
try:
    d=json.load(open(sys.argv[1],encoding="utf-8"))
    print("WIN_IMMUTABLE_02465_MANIFEST",
          "version="+str(d.get("version","")),
          "sequence="+str(d.get("sequence","")),
          "sha256="+str(d.get("sha256","")),
          "packageSize="+str(d.get("packageSize","")))
except Exception:
    print("WIN_IMMUTABLE_02465_MANIFEST_PARSE_FAILED")
PY
  fi
else
  echo WIN_IMMUTABLE_02465_DIRECTORY=missing
fi
echo WINDOWS_SIGNED_ROOT_CONSUMER_DETAILED_STATE_END


echo WINDOWS_RUNNER_NAMESPACE_AND_DISPATCH_BEGIN
for unit in celikom-ci-runner.service celikom-ci-runner2.service; do
  echo "WIN_RUNNER_SERVICE_DETAIL_BEGIN $unit"
  systemctl show "$unit" -p MainPID -p LoadState -p ActiveState -p SubState -p NRestarts -p ExecMainStartTimestamp -p ExecMainStatus -p FragmentPath -p User -p Group -p WorkingDirectory --no-pager 2>/dev/null | sed 's/^/WIN_RUNNER_SERVICE_DETAIL /' || true
  fragment=$(systemctl show "$unit" -p FragmentPath --value 2>/dev/null || true)
  if [[ -n "$fragment" && -f "$fragment" && ! -L "$fragment" ]]; then
    grep -E '^(User|Group|WorkingDirectory|ExecStart)=' "$fragment" |
      sed -E 's/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s#https?://[^[:space:]]+#https://[URL_REDACTED]#g' |
      sed 's/^/WIN_RUNNER_SERVICE_FILE /' || true
  fi
  echo "WIN_RUNNER_SERVICE_DETAIL_END $unit"
done

for RUNNER_ROOT in /srv/celikom/ci-runner/runner /srv/celikom/ci-runner2/runner; do
  if [[ -d "$RUNNER_ROOT" && ! -L "$RUNNER_ROOT" ]]; then
    echo "WIN_RUNNER_ROOT_BEGIN $RUNNER_ROOT"
    stat -c 'WIN_RUNNER_ROOT_STAT %n %u:%g %a' "$RUNNER_ROOT"
    if [[ -f "$RUNNER_ROOT/.runner" && ! -L "$RUNNER_ROOT/.runner" ]]; then
      python3 - "$RUNNER_ROOT/.runner" <<'PY'
import json,sys
try:
    d=json.load(open(sys.argv[1],encoding="utf-8"))
    for k in ("agentId","agentName","ephemeral","poolId","workFolder"):
        if k in d: print("WIN_RUNNER_AGENT_CONFIG",k+"="+str(d[k]))
except Exception:
    print("WIN_RUNNER_AGENT_CONFIG_PARSE_FAILED")
PY
    else
      echo WIN_RUNNER_AGENT_CONFIG_MISSING
    fi
    spool="$RUNNER_ROOT/celikom-windows-signed-spool"
    if [[ -d "$spool" ]]; then
      stat -Lc 'WIN_RUNNER_HOST_SPOOL_STAT %n devino=%d:%i uidgid=%u:%g mode=%a' "$spool"
      find "$spool" -maxdepth 1 -type f -printf 'WIN_RUNNER_HOST_SPOOL_FILE %f %s bytes %TY-%Tm-%TdT%TH:%TM:%TS\n' | sort
    else
      echo WIN_RUNNER_HOST_SPOOL_MISSING
    fi
    diag="$RUNNER_ROOT/_diag"
    if [[ -d "$diag" ]]; then
      latest=$(find "$diag" -maxdepth 1 -type f -name 'Runner_*.log' -printf '%T@ %p\n' | sort -nr | head -n 1 | cut -d' ' -f2-)
      if [[ -n "$latest" && -f "$latest" ]]; then
        echo "WIN_RUNNER_LATEST_DIAG_FILE $(basename "$latest")"
        grep -m 5 -Ei "Current runner version|Listening for Jobs" "$latest" | sed 's/^/WIN_RUNNER_VERSION /' || true
        echo WIN_RUNNER_EXACT_DISPATCH_WINDOW_BEGIN
        grep -E '2026-11-28 19:(3[89]|4[0-8]):' "$latest" |
          sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
          tail -n 220 || true
        echo WIN_RUNNER_EXACT_DISPATCH_WINDOW_END
      else
        echo WIN_RUNNER_LATEST_DIAG_FILE=missing
      fi
    fi
    echo "WIN_RUNNER_ROOT_END $RUNNER_ROOT"
  else
    echo "WIN_RUNNER_ROOT_MISSING $RUNNER_ROOT"
  fi
done

echo WIN_RUNNER_LISTENER_PROCESS_MAP_BEGIN
while IFS= read -r pid; do
  [[ -n "$pid" && -d "/proc/$pid" ]] || continue
  ps -p "$pid" -o pid=,ppid=,lstart=,etime=,user=,comm= | sed 's/^/WIN_RUNNER_LISTENER_PROCESS /' || true
  exe=$(readlink -f "/proc/$pid/exe" 2>/dev/null || true)
  echo "WIN_RUNNER_LISTENER_EXE pid=$pid path=$exe"
  proc_spool="/proc/$pid/root/home/runner/celikom-windows-signed-spool"
  if [[ -d "$proc_spool" ]]; then
    stat -Lc 'WIN_RUNNER_PROCESS_SPOOL_STAT devino=%d:%i uidgid=%u:%g mode=%a' "$proc_spool"
    host_spool=""
    case "$exe" in
      /srv/celikom/ci-runner/runner/*) host_spool=/srv/celikom/ci-runner/runner/celikom-windows-signed-spool ;;
      /srv/celikom/ci-runner2/runner/*) host_spool=/srv/celikom/ci-runner2/runner/celikom-windows-signed-spool ;;
    esac
    if [[ -n "$host_spool" && -d "$host_spool" ]]; then
      host_id=$(stat -Lc '%d:%i' "$host_spool" 2>/dev/null || true)
      proc_id=$(stat -Lc '%d:%i' "$proc_spool" 2>/dev/null || true)
      if [[ -n "$host_id" && "$host_id" == "$proc_id" ]]; then
        echo "WIN_RUNNER_PROCESS_SPOOL_MAPPING pid=$pid result=SAME devino=$host_id"
      else
        echo "WIN_RUNNER_PROCESS_SPOOL_MAPPING pid=$pid result=DIFFERENT host=$host_id process=$proc_id"
      fi
    else
      echo "WIN_RUNNER_PROCESS_SPOOL_HOST_COUNTERPART_NOT_FOUND pid=$pid"
    fi
  else
    echo "WIN_RUNNER_PROCESS_SPOOL_MISSING pid=$pid"
  fi
done < <(pgrep -f '[R]unner.Listener' || true)
echo WIN_RUNNER_LISTENER_PROCESS_MAP_END

echo WIN_RUNNER_WORKER_PROCESS_LIST_BEGIN
ps -eo pid,ppid,lstart,etime,user,comm | awk '$6 ~ /^Runner.Worker$/ {print "WIN_RUNNER_WORKER_PROCESS " $0}' || true
echo WIN_RUNNER_WORKER_PROCESS_LIST_END
echo WINDOWS_RUNNER_NAMESPACE_AND_DISPATCH_END


echo WINDOWS_RUNNER_DISPATCH_CORRELATION_BEGIN
JOB_REQUEST_ID=5b4ee677-b6ad-54a3-a1db-609c8644633e

echo WIN_RUNNER_DOCKER_CONTAINERS_BEGIN
if command -v docker >/dev/null 2>&1; then
  while IFS='|' read -r cid cname cimage cstatus; do
    [[ -n "$cid" ]] || continue
    echo "WIN_RUNNER_DOCKER_CONTAINER id=$cid name=$cname image=$cimage status=$cstatus"
    docker inspect --format 'WIN_RUNNER_DOCKER_DETAIL name={{.Name}} image={{.Config.Image}} state={{.State.Status}} pid={{.State.Pid}} restart={{.HostConfig.RestartPolicy.Name}} mounts={{range .Mounts}}{{.Source}}=>{{.Destination}};{{end}}' "$cid" 2>/dev/null || true
    docker inspect --format '{{range .Mounts}}{{if eq .Destination "/home/runner"}}{{.Source}}{{"\n"}}{{end}}{{end}}' "$cid" 2>/dev/null |
      while IFS= read -r root; do
        [[ -n "$root" && -d "$root" && ! -L "$root" ]] || continue
        stat -Lc "WIN_RUNNER_DOCKER_HOME_SOURCE $root devino=%d:%i uidgid=%u:%g mode=%a" "$root" 2>/dev/null || true
      done
  done < <(docker ps --no-trunc --format '{{.ID}}|{{.Names}}|{{.Image}}|{{.Status}}' 2>/dev/null | grep -Ei 'runner|celikom' || true)
else
  echo WIN_RUNNER_DOCKER_COMMAND_MISSING
fi
echo WIN_RUNNER_DOCKER_CONTAINERS_END

echo WIN_RUNNER_SERVICE_EXEC_BEGIN
for unit in celikom-ci-runner.service celikom-ci-runner2.service; do
  systemctl show "$unit" -p MainPID -p FragmentPath -p ExecStart --no-pager 2>/dev/null |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig' |
    sed "s/^/WIN_RUNNER_SERVICE_EXEC $unit /" || true
done
echo WIN_RUNNER_SERVICE_EXEC_END

echo WIN_RUNNER_PROCESS_HOME_MAPPING_BEGIN
mapfile -t HOST_RUNNER_ROOTS < <(
  for unit in celikom-ci-runner.service celikom-ci-runner2.service; do
    systemctl show "$unit" -p ExecStart --value --no-pager 2>/dev/null
  done |
  grep -oE '/srv/[^[:space:]"]+' |
  while IFS= read -r path; do
    [[ -d "$path" && ! -L "$path" ]] && printf '%s\n' "$path"
  done |
  sort -u
)
for pid in $(pgrep -f '[R]unner.Listener' || true); do
  [[ -d "/proc/$pid" ]] || continue
  proc_home="/proc/$pid/root/home/runner"
  proc_id=$(stat -Lc '%d:%i' "$proc_home" 2>/dev/null || true)
  cgroup_id=$(grep -oE '[0-9a-f]{64}' "/proc/$pid/cgroup" 2>/dev/null | head -n 1 || true)
  echo "WIN_RUNNER_LISTENER_HOME pid=$pid home_devino=$proc_id cgroup_container_id=$cgroup_id"
  for root in "\${HOST_RUNNER_ROOTS[@]}"; do
    root_id=$(stat -Lc '%d:%i' "$root" 2>/dev/null || true)
    if [[ -n "$root_id" && "$root_id" == "$proc_id" ]]; then
      echo "WIN_RUNNER_LISTENER_HOME_MATCH pid=$pid host_root=$root result=SAME devino=$root_id"
    fi
  done
  proc_spool="/proc/$pid/root/home/runner/celikom-windows-signed-spool"
  proc_spool_id=$(stat -Lc '%d:%i' "$proc_spool" 2>/dev/null || true)
  echo "WIN_RUNNER_LISTENER_SPOOL pid=$pid devino=$proc_spool_id"
done
echo WIN_RUNNER_PROCESS_HOME_MAPPING_END

echo WIN_RUNNER_PROCESS_TREE_BEGIN
ps -eo pid,ppid,etimes,user,comm |
  awk '$5=="Runner.Listener" || $5=="Runner.Worker" {print "WIN_RUNNER_PROCESS " $0}' || true
echo WIN_RUNNER_PROCESS_TREE_END

echo WIN_RUNNER_JOB_REQUEST_REFERENCE_BEGIN
for diag in /srv/celikom/ci-runner/runner/_diag /srv/celikom/ci-runner/runner2/_diag /srv/celikom/ci-runner2/runner/_diag; do
  [[ -d "$diag" && ! -L "$diag" ]] || continue
  echo "WIN_RUNNER_JOB_REQUEST_DIAG_DIR $diag"
  grep -nH -F "$JOB_REQUEST_ID" "$diag"/Runner_*.log "$diag"/Worker_*.log 2>/dev/null |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    head -n 60 || true
  find "$diag" -maxdepth 1 -type f -name 'Worker_*.log' -newermt '2026-11-28 19:38:00 UTC' \
    -printf 'WIN_RUNNER_WORKER_LOG_AFTER_STAGE %f %s bytes %TY-%Tm-%TdT%TH:%TM:%TS\n' | sort
  grep -hE 'JobState: Busy|Cancel running worker|Send job cancellation message|TaskAgentJobNotFoundException|Successfully renew job|Running job:|Job .* completed' "$diag"/Runner_*.log 2>/dev/null |
    tail -n 80 |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    sed 's/^/WIN_RUNNER_DISPATCH_HISTORY /'
done
echo WIN_RUNNER_JOB_REQUEST_REFERENCE_END
echo WINDOWS_RUNNER_DISPATCH_CORRELATION_END

echo WIN_RUNNER_DISPATCH_FULL_CONTEXT_BEGIN
for diag in /srv/celikom/ci-runner/runner/_diag /srv/celikom/ci-runner/runner2/_diag /srv/celikom/ci-runner2/runner/_diag; do
  [[ -d "$diag" && ! -L "$diag" ]] || continue
  echo "WIN_RUNNER_DISPATCH_FULL_CONTEXT_DIR $diag"
  grep -nH -E '2026-11-28 19:(3[0-9]|4[0-8]):.*(Job request|Pull OrchestrationId|Running job:|completed with result|Cancel running worker|JobState: Busy|TaskAgentJobNotFoundException)' "$diag"/Runner_*.log "$diag"/Worker_*.log 2>/dev/null |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    head -n 260 || true
  echo WIN_RUNNER_DISPATCH_REQUEST_CONTEXT_BEGIN
  grep -nH -B 12 -A 24 -F "$JOB_REQUEST_ID" "$diag"/Runner_*.log "$diag"/Worker_*.log 2>/dev/null |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    head -n 180 || true
  echo WIN_RUNNER_DISPATCH_REQUEST_CONTEXT_END
done
if command -v docker >/dev/null 2>&1; then
  echo WIN_RUNNER_DOCKER_LOG_CONTEXT_BEGIN
  docker logs --since '2026-11-28T19:38:00Z' --until '2026-11-28T19:49:30Z' celikom-floki-ci01 2>&1 |
    grep -Ei 'error|failed|exception|job|worker|cancel|busy|listener|runner' |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    tail -n 160 || true
  echo WIN_RUNNER_DOCKER_LOG_CONTEXT_END
fi
echo WIN_RUNNER_DISPATCH_FULL_CONTEXT_END

echo WIN_RUNNER_GUARD_INTAKE_FS_BEGIN
for path in \
  /root \
  /root/celikom-windows-runner-guard-intake \
  /root/celikom-windows-runner-guard-intake/celikom_windows_runner_dispatch_guard.py \
  /root/celikom-windows-runner-guard-intake/windows-runner-guard-install.sh \
  /usr/local/sbin/celikom-windows-runner-dispatch-guard.py \
  /etc/systemd/system/celikom-windows-runner-dispatch-guard.service \
  /etc/systemd/system/celikom-windows-runner-dispatch-guard.timer; do
  if [[ -L "$path" ]]; then
    printf 'WIN_RUNNER_GUARD_PATH symlink '
    stat -c '%n uidgid=%u:%g mode=%a' "$path" 2>&1 || true
    readlink "$path" 2>&1 | sed 's/^/WIN_RUNNER_GUARD_LINK /'
  elif [[ -e "$path" ]]; then
    stat -c 'WIN_RUNNER_GUARD_PATH %n type=%F uidgid=%u:%g mode=%a nlink=%h size=%s' "$path" 2>&1 || true
    printf 'WIN_RUNNER_GUARD_ACCESS %s read=%s write=%s execute=%s\n' "$path" \
      "$([[ -r "$path" ]] && echo yes || echo no)" \
      "$([[ -w "$path" ]] && echo yes || echo no)" \
      "$([[ -x "$path" ]] && echo yes || echo no)"
  else
    echo "WIN_RUNNER_GUARD_PATH_MISSING $path"
  fi
done
if command -v namei >/dev/null 2>&1; then
  namei -l /root/celikom-windows-runner-guard-intake/celikom_windows_runner_dispatch_guard.py 2>&1 |
    sed 's/^/WIN_RUNNER_GUARD_NAMEI /' || true
fi
if command -v findmnt >/dev/null 2>&1; then
  for path in /root /root/celikom-windows-runner-guard-intake /usr/local/sbin /etc/systemd/system; do
    findmnt -T "$path" -n -o TARGET,SOURCE,FSTYPE,OPTIONS 2>&1 |
      sed -E 's/(password|secret|token|key)=([^, ]+)/\1=[REDACTED]/Ig; s/^/WIN_RUNNER_GUARD_MOUNT /' || true
  done
fi
if command -v getfacl >/dev/null 2>&1; then
  getfacl -cp /root /root/celikom-windows-runner-guard-intake 2>&1 |
    sed 's/^/WIN_RUNNER_GUARD_ACL /' | head -n 40 || true
fi
if command -v lsattr >/dev/null 2>&1; then
  lsattr -d /root /root/celikom-windows-runner-guard-intake \
    /root/celikom-windows-runner-guard-intake/celikom_windows_runner_dispatch_guard.py 2>&1 |
    sed 's/^/WIN_RUNNER_GUARD_ATTR /' || true
fi
if command -v getenforce >/dev/null 2>&1; then
  echo "WIN_RUNNER_GUARD_SELINUX $(getenforce 2>&1)"
fi
echo WIN_RUNNER_GUARD_INTAKE_FS_END





echo WINDOWS_RUNNER_GUARD_SYSTEMD_STATE_BEGIN
for unit in celikom-windows-runner-dispatch-guard.service celikom-windows-runner-dispatch-guard.timer; do
  echo "WIN_RUNNER_GUARD_SYSTEMD_UNIT_BEGIN $unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p SubState -p UnitFileState \
    -p Result -p ExecMainStatus -p FragmentPath -p LastTriggerUSec \
    -p NextElapseUSecRealtime --no-pager 2>/dev/null |
    sed 's/^/WIN_RUNNER_GUARD_SYSTEMD_STATE /' || true
  systemctl list-timers --all --no-pager "$unit" 2>/dev/null |
    sed 's/^/WIN_RUNNER_GUARD_TIMER_LIST /' || true
  echo "WIN_RUNNER_GUARD_SYSTEMD_UNIT_END $unit"
done
echo WINDOWS_RUNNER_GUARD_SYSTEMD_STATE_END

echo WINDOWS_MAINTENANCE_ENTRYPOINT_BEGIN
DEPLOY_HOME=$(getent passwd celikom-deploy | cut -d: -f6 || true)
echo "WIN_MAINTENANCE_USER_HOME=${DEPLOY_HOME:-missing}"
if [[ -n "$DEPLOY_HOME" && -d "$DEPLOY_HOME/.ssh" && ! -L "$DEPLOY_HOME/.ssh" ]]; then
  auth="$DEPLOY_HOME/.ssh/authorized_keys"
  if [[ -f "$auth" && ! -L "$auth" ]]; then
    stat -c 'WIN_MAINTENANCE_AUTHORIZED_KEYS %n %U:%G %a %s bytes' "$auth"
    command_option=$(awk '
      {
        if (match($0, /command="[^"]+"/)) {
          value = substr($0, RSTART, RLENGTH)
          gsub(/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)[^"]*/, "[REDACTED]", value)
          print value
        }
      }
    ' "$auth" | head -n 1)
    if [[ -n "$command_option" ]]; then
      echo "WIN_MAINTENANCE_AUTHORIZED_COMMAND $command_option"
      wrapper=$(printf '%s\n' "$command_option" |
        grep -oE '/(usr/local/(sbin|libexec|bin)|opt/celikom|home/celikom-deploy)/[^[:space:]"]+' |
        head -n 1 || true)
      if [[ -n "$wrapper" && -f "$wrapper" && ! -L "$wrapper" ]]; then
        stat -c 'WIN_MAINTENANCE_WRAPPER %n %U:%G %a %s bytes' "$wrapper"
        sha256sum "$wrapper" | sed 's#  .*#  [wrapper]#'
        echo WIN_MAINTENANCE_WRAPPER_SOURCE_BEGIN
        grep -nEi 'assert|stdin|maintenance|allow|payload|subprocess|command|hash|sha256|python|argv|exec|authorized|runuser|sudo' "$wrapper" |
          head -n 160 |
          sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(ssh://)[^/@ ]+@#\1[redacted]@#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g'
        echo WIN_MAINTENANCE_WRAPPER_SOURCE_END
      fi
    else
      echo WIN_MAINTENANCE_AUTHORIZED_COMMAND=not_found
    fi
  else
    echo WIN_MAINTENANCE_AUTHORIZED_KEYS=missing
  fi
else
  echo WIN_MAINTENANCE_SSH_DIRECTORY=missing
fi
sshd -T -C user=celikom-deploy,host=localhost,addr=127.0.0.1 2>/dev/null |
  grep -Ei '^(authorizedkeyscommand|authorizedkeyscommanduser|authorizedkeysfile|forcecommand|permituserenvironment) ' |
  sed 's/^/WIN_MAINTENANCE_SSHD /' || true
for unit in ssh.service sshd.service; do
  journalctl -u "$unit" --since '2026-11-28 22:11:50 UTC' --until '2026-11-28 22:12:10 UTC' \
    -n 100 --no-pager -o short-iso-precise 2>/dev/null |
    grep -Ei 'celikom-deploy|maintenance|assert|python|forced|command|accepted|publickey' |
    sed -E 's#https?://[^[:space:]]+#https://[URL_REDACTED]#g; s/(token|password|secret|private[_-]?key|api[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g' |
    sed "s/^/WIN_MAINTENANCE_SSH_LOG $unit /" | tail -n 100 || true
done
echo WINDOWS_MAINTENANCE_ENTRYPOINT_END


echo WINDOWS_MAINTENANCE_VALIDATOR_SOURCE_BEGIN
wrapper=/usr/local/sbin/celikom-floki-maintenance
if [[ -L "$wrapper" ]]; then
  echo "WIN_MAINTENANCE_VALIDATOR_SYMLINK $wrapper -> $(readlink "$wrapper")"
  wrapper=$(readlink -f "$wrapper" 2>/dev/null || true)
fi
if [[ -n "$wrapper" && -f "$wrapper" && ! -L "$wrapper" ]]; then
  stat -c 'WIN_MAINTENANCE_VALIDATOR_FILE %n %U:%G %a %s bytes' "$wrapper"
  sha256sum "$wrapper" | sed 's#  .*#  [maintenance-validator]#'
  size=$(stat -c %s "$wrapper")
  echo WIN_MAINTENANCE_VALIDATOR_SOURCE_BEGIN
  if [[ "$size" -le 16384 ]]; then
    sed -n '1,260p' "$wrapper"
  else
    grep -nEi 'assert|stdin|maintenance|allow|payload|subprocess|command|hash|sha256|python|argv|exec|authorized|runuser|sudo|base64|install|mkdir|chmod|chown' "$wrapper" |
      head -n 200 || true
  fi |
    sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(ssh://)[^/@ ]+@#\1[redacted]@#g; s/(token|password|secret|private[_-]?key|api[_-]?key|ssh[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g'
  echo WIN_MAINTENANCE_VALIDATOR_SOURCE_END

  while IFS= read -r candidate; do
    [[ -n "$candidate" && "$candidate" != "$wrapper" && -f "$candidate" && ! -L "$candidate" ]] || continue
    stat -c 'WIN_MAINTENANCE_VALIDATOR_DEPENDENCY %n %U:%G %a %s bytes' "$candidate"
    sha256sum "$candidate" | sed 's#  .*#  [validator-dependency]#'
    size=$(stat -c %s "$candidate")
    echo "WIN_MAINTENANCE_VALIDATOR_DEPENDENCY_SOURCE_BEGIN $candidate"
    if [[ "$size" -le 16384 ]]; then
      sed -n '1,260p' "$candidate"
    else
      grep -nEi 'assert|stdin|maintenance|allow|payload|subprocess|command|hash|sha256|python|argv|exec|authorized|runuser|sudo|base64|install|mkdir|chmod|chown' "$candidate" |
        head -n 200 || true
    fi |
      sed -E 's#(https?://)[^/@ ]+@#\1[redacted]@#g; s#(ssh://)[^/@ ]+@#\1[redacted]@#g; s/(token|password|secret|private[_-]?key|api[_-]?key|ssh[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig; s/[A-Za-z0-9_+/=-]{48,}/[LONG_VALUE_REDACTED]/g'
    echo "WIN_MAINTENANCE_VALIDATOR_DEPENDENCY_SOURCE_END $candidate"
  done < <(grep -oE '/(usr/local/(sbin|libexec|bin|lib)|usr/libexec|opt/celikom)/[A-Za-z0-9._/-]+' "$wrapper" | sort -u)
else
  echo WIN_MAINTENANCE_VALIDATOR_FILE=missing
fi
echo WINDOWS_MAINTENANCE_SUDOERS_BEGIN
for sudoers in /etc/sudoers /etc/sudoers.d/*; do
  [[ -f "$sudoers" && ! -L "$sudoers" ]] || continue
  grep -nF 'celikom-floki-maintenance' "$sudoers" |
    sed -E 's/(token|password|secret|private[_-]?key|api[_-]?key|ssh[_-]?key|authorization|bearer|passphrase)([[:space:]]*[:=][[:space:]]*)[^[:space:]]+/\1\2[REDACTED]/Ig' |
    sed "s#^#WIN_MAINTENANCE_SUDOERS $sudoers #" || true
done
echo WINDOWS_MAINTENANCE_SUDOERS_END
echo WINDOWS_MAINTENANCE_VALIDATOR_SOURCE_END

echo WINDOWS_OWNER_DELIVERY_INVENTORY_END
