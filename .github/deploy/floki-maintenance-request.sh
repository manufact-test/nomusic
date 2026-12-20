#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.115","source_commit":"14a9b7157d93a64b1852f715ef6fa4244b329780","run_id":"50672874815","attempt":"1","name":"celikom-extension-0.4.115.zip","size":2523219,"sha256":"2481c3f7c42d73ecaec90ac5ff10a76efad9c8d50d7d3bbc7d8977ade403c968"}''')
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION115_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
