#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery using the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.105","source_commit":"233c9611f95055417536daa4eb3d8b6d404e6f8e","run_id":"50012472505","attempt":"1","name":"celikom-extension-0.4.105.zip","size":2516785,"sha256":"ec81d9084506e4f128aafb3168efe55ca730b1e11b0d7c79ade6edce1c9b0163"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_105_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_105_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
