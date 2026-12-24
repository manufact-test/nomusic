#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import hashlib,json
root=Path('/srv/celikom/app/staging-20261122')
files=['src/Application.php','src/Admin/AdminPanel.php','src/Support/SupportService.php','src/Support/SupportAdminView.php','src/Support/SongReport.php','src/Support/SupportClient.php','bootstrap.php','config/app.php']
for name in files:
 p=root/name
 print('SUPPORT117_READONLY_FILE',name,hashlib.sha256(p.read_bytes()).hexdigest() if p.is_file() else 'ABSENT')
print('SUPPORT117_READONLY_INVENTORY_COMPLETE')
PY
