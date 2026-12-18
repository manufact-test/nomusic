#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.109 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.109","source_commit":"21174517c26798f483eb7999fc9434af2dda9b48","run_id":"50363036093","attempt":"1","name":"celikom-extension-0.4.109.zip","size":2518559,"sha256":"2d50e81e6ef200337be13a60ea900f7a0164a34dbf2928fc2fa4fa6833a11551"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_109_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
