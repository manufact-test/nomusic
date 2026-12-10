#!/bin/bash
set -Eeuo pipefail
# Existing trusted consumer: exact owner package, full HTTPS hashes, own temp cleanup.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.101","source_commit":"e36b87fefb94d84b33ef83beda47abf7568c3f47","run_id":"48545368764","attempt":"1","name":"celikom-extension-0.4.101.zip","size":2510151,"sha256":"c27a78bddcf959a93334401aad5f607b4810aa45f03cb17fd596fffe8e818911"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_101_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_101_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
location=json.loads('{"directory":"/home/runner/celikom-build-spool/.work-extension101-owner.FQ0XP8yb","node":"/home/runner/_work/_tool/node/24.22.3/x64/bin/node","source":"e36b87fefb94d84b33ef83beda47abf7568c3f47"}')
assert location["directory"].startswith("/home/runner/celikom-build-spool/.work-extension101-owner.") and location["directory"].count("/")==4
uid=str(Path("/srv/celikom/ci-runner/runner/celikom-build-spool").stat().st_uid);assert uid!="0"
subprocess.run(["docker","exec","--user",uid,"celikom-floki-ci01","rm","-rf","--",location["directory"]],check=True,capture_output=True,timeout=30)
print("EXTENSION_101_OWN_ISOLATED_BUILD_DIRECTORY_CLEANED")

old="/home/runner/celikom-build-spool/.work-extension101-owner.Mh7IzBjF"
assert old.startswith("/home/runner/celikom-build-spool/.work-extension101-owner.") and old.count("/")==4
subprocess.run(["docker","exec","--user",uid,"celikom-floki-ci01","rm","-rf","--",old],check=True,capture_output=True,timeout=30)
print("EXTENSION_101_SUPERSEDED_UNRELEASED_BUILD_CLEANED")
PY
