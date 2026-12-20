#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.113","source_commit":"6de86c8936beb04b46dd79d4c831534a393b4210","run_id":"50669702771","attempt":"1","name":"celikom-extension-0.4.113.zip","size":2519785,"sha256":"93f4d78911ad4de07cae74700072b8a255409a1c3e9870f92adb8c32e0a0caa2"}''')
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION113_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
