#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.116","source_commit":"0141b2926e673873ce6e62b137008c88274029be","run_id":"50683626875","attempt":"1","name":"celikom-extension-0.4.116.zip","size":2526298,"sha256":"a050e201398a4899e21778c4959261a2c4ffc67b845bbc6c4f509c20ef1769bb"}''')
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION116_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
