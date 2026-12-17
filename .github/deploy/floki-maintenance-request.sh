#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.108 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.108","source_commit":"bc24aeca44e82c97ee3ac06679bceee0fc67f814","run_id":"50153412557","attempt":"1","name":"celikom-extension-0.4.108.zip","size":2517676,"sha256":"aa776dc04ecd9d3da5ad2c14270fedb03c2b17c06157e61f94aa8b9a8e4f8aec"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_108_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
