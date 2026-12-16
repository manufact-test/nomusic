#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery through the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.102","source_commit":"3399130600eb2c69ba27963b7211828249ec57ab","run_id":"49899271535","attempt":"1","name":"celikom-extension-0.4.102.zip","size":2515404,"sha256":"8129a89a6ac52b8fadcf29c3470bb9b101963d44e9043042cae9098ef80041ee"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_102_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_102_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
