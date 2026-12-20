#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import hashlib,stat
root=Path("/srv/celikom/app/staging-20261122")
assert root.is_dir()
for rel in ["src/Referral/ReferralBonusService.php","src/Referral/ReferralBonusPolicyService.php","src/Reward/RewardService.php","src/Reward/AutomaticRewardService.php","src/Reward/RewardAdminView.php","src/Admin/AdminPanel.php","migrations/023_referral_bonus_policy.sql"]:
 p=root/rel
 if not p.exists():print("BONUS110_BASE",rel,"ABSENT");continue
 assert p.is_file() and not p.is_symlink()
 print("BONUS110_BASE",rel,hashlib.sha256(p.read_bytes()).hexdigest())
key=Path("/srv/celikom/migration/secrets/celikom-offsite-20261122.key")
s=key.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and stat.S_IMODE(s.st_mode) in (0o400,0o600)
print("BONUS110_BACKUP_SECRET_PERMISSION_OK")
PY
df -B1 --output=avail /srv/celikom/migration | tail -1
docker inspect --format '{{.State.Running}} {{.Image}}' celikom-mdb-check-20261122
echo BONUS110_SCOPED_DEPLOY_PREFLIGHT_COMPLETE_NO_MUTATION
