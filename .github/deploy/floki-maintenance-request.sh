#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery using the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.109","source_commit":"21174517c26798f483eb7999fc9434af2dda9b48","run_id":"50363036093","attempt":"1","name":"celikom-extension-0.4.109.zip","size":2518559,"sha256":"2d50e81e6ef200337be13a60ea900f7a0164a34dbf2928fc2fa4fa6833a11551"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_109_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_109_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
