#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery using the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.108","source_commit":"bc24aeca44e82c97ee3ac06679bceee0fc67f814","run_id":"50153412557","attempt":"1","name":"celikom-extension-0.4.108.zip","size":2517676,"sha256":"aa776dc04ecd9d3da5ad2c14270fedb03c2b17c06157e61f94aa8b9a8e4f8aec"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_108_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_108_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
