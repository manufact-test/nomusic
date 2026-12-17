#!/bin/bash
set -Eeuo pipefail
# Owner-authorized private extension delivery using the existing trusted consumer.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat
a=json.loads('{"version":"0.4.106","source_commit":"e3e05c8105a637d2df0e0bb03544b4ec49ce19da","run_id":"50048286493","attempt":"1","name":"celikom-extension-0.4.106.zip","size":2517011,"sha256":"74d0c589abdea1317a527f35f05c76bb8321bde5cfbe6ce0046112a37d6c7bba"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_106_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_106_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
PY
