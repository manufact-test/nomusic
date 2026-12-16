#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.104 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.104","source_commit":"d30505ac246736cea094acfee0f8d5273a7d1939","run_id":"49906043376","attempt":"1","name":"celikom-extension-0.4.104.zip","size":2516422,"sha256":"9a06138c5863990b12f275f80f52e85a605fb2a4f505694b295ca8c63a54d806"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_104_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
