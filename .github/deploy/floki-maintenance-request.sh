#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery through the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.104","source_commit":"d30505ac246736cea094acfee0f8d5273a7d1939","run_id":"49906043376","attempt":"1","name":"celikom-extension-0.4.104.zip","size":2516422,"sha256":"9a06138c5863990b12f275f80f52e85a605fb2a4f505694b295ca8c63a54d806"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_104_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_104_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
