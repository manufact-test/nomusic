#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.107 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.107","source_commit":"d4d27366b6a8e12fbf396b94e3af208b10f05360","run_id":"50146991240","attempt":"1","name":"celikom-extension-0.4.107.zip","size":2517039,"sha256":"ccecde412a33e8f35306be95f0cc06e195c0806c345570d6b90222176fe7bdba"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_107_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
