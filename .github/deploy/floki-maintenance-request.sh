#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.114","source_commit":"e4d763d54c697615242c85fd3ef4544a42847210","run_id":"50671516965","attempt":"1","name":"celikom-extension-0.4.114.zip","size":2522696,"sha256":"ee38634a2bee1319e8832025aa20490fb4c57e66a70cd0a7e72de567e8b8fa48"}''')
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION114_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
