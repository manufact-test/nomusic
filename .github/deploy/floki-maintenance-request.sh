#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
python3 <<'PY'
import subprocess,json,re,datetime
from pathlib import Path
r=subprocess.run(['journalctl','-u','nginx.service','--since','2026-12-15 21:00:00 UTC','--until','2026-12-16 21:00:00 UTC','--no-pager','-o','json','-n','100'],capture_output=True,text=True,timeout=20)
rows=[]
for line in r.stdout.splitlines():
 try:x=json.loads(line)
 except ValueError:continue
 msg=x.get('MESSAGE','');kind=next((k for k in ['Main process exited','Failed','Starting','Started','Stopping','Stopped','Reloading','Reloaded','Deactivated'] if k.lower() in msg.lower()),'other')
 if kind=='other':continue
 rows.append({'utc':datetime.datetime.fromtimestamp(int(x.get('__REALTIME_TIMESTAMP','0'))/1000000,datetime.timezone.utc).isoformat(),'kind':kind,'result':re.findall(r'(?:status|code|result)=[A-Za-z0-9_/-]+',msg)})
print(json.dumps({'check':'nginx_today_lifecycle','journal_exit':r.returncode,'events':rows}))
for p in [Path('/var/log/dpkg.log'),Path('/var/log/dpkg.log.1')]:
 if not p.is_file():continue
 matches=[]
 with p.open('r',errors='replace') as f:
  for line in f:
   if line.startswith('2026-12-16 ') and re.search(r' (?:upgrade|install|remove|configure|status installed) (?:nginx|libnginx|openssl|libssl|php8\.3|linux-image)',line):matches.append(line.strip())
 print(json.dumps({'check':'today_web_package_events','file':p.name,'events':matches[:80]}))
for p in [Path('/usr/sbin/nginx'),Path('/usr/sbin/php-fpm8.3')]:
 if p.is_file():print(json.dumps({'check':'server_binary_time','binary':p.name,'modified_utc':datetime.datetime.fromtimestamp(p.stat().st_mtime,datetime.timezone.utc).isoformat()}))
r=subprocess.run(['nginx','-v'],capture_output=True,text=True,timeout=10)
print(json.dumps({'check':'nginx_version','version':(r.stdout+r.stderr).strip()[:100]}))
print('EXTENSION_1612_SYSTEM_HISTORY_READONLY_COMPLETE')
PY
