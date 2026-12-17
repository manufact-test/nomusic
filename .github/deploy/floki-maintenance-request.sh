#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.105 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.105","source_commit":"233c9611f95055417536daa4eb3d8b6d404e6f8e","run_id":"50012472505","attempt":"1","name":"celikom-extension-0.4.105.zip","size":2516785,"sha256":"ec81d9084506e4f128aafb3168efe55ca730b1e11b0d7c79ade6edce1c9b0163"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_105_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
