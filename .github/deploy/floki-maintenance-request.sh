#!/bin/bash
set -Eeuo pipefail
# Independently verify the existing 0.4.106 private spool; no publication yet.
python3 <<'PY'
from pathlib import Path
import runpy,stat,json
a=json.loads('{"version":"0.4.106","source_commit":"e3e05c8105a637d2df0e0bb03544b4ec49ce19da","run_id":"50048286493","attempt":"1","name":"celikom-extension-0.4.106.zip","size":2517011,"sha256":"74d0c589abdea1317a527f35f05c76bb8321bde5cfbe6ce0046112a37d6c7bba"}')
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
data=trusted["verify_spool"](a)
assert len(data)==a["size"]
print("EXTENSION_106_INDEPENDENT_PRIVATE_SPOOL_VERIFIED",json.dumps(a,sort_keys=True))
PY
