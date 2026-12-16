#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing runner spool; no publication in this step.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.102","source_commit":"3399130600eb2c69ba27963b7211828249ec57ab","run_id":"49899271535","attempt":"1","name":"celikom-extension-0.4.102.zip","size":2515404,"sha256":"8129a89a6ac52b8fadcf29c3470bb9b101963d44e9043042cae9098ef80041ee"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py")
s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_102_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
