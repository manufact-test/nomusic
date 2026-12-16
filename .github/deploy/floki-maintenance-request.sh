#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.103 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.103","source_commit":"2a1a7d9bec668bc217c561634cc2f5ee8460f02c","run_id":"49903256907","attempt":"1","name":"celikom-extension-0.4.103.zip","size":2516172,"sha256":"0c9744d316143095e2d6c756205303615b007c3f12a7f0f6f785e369cf6492c9"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_103_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
