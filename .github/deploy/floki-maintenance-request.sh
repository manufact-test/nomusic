#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
python3 <<'PY'
from pathlib import Path
import re,json,subprocess,datetime,collections

def emit(k,**kw):print(json.dumps({'check':k,**kw},sort_keys=True),flush=True)
conf=subprocess.run(['nginx','-T'],capture_output=True,text=True,timeout=15).stdout
for line in conf.splitlines():
 if re.match(r'^\s*(access_log|error_log|log_format)\s',line):
  emit('log_setting',directive=line.strip()[:300])
start=datetime.datetime(2026,12,16,19,26,tzinfo=datetime.timezone.utc)
stop=datetime.datetime(2026,12,16,19,29,tzinfo=datetime.timezone.utc)
rows=[];counts=collections.Counter();errors=collections.Counter()
paths=sorted(Path('/var/log/nginx').glob('*'))
for p in paths:
 if not p.is_file() or p.is_symlink() or p.name.endswith('.gz') or not re.search(r'\.log(?:\.1)?$',p.name):continue
 with p.open('rb') as f:
  size=p.stat().st_size;offset=max(0,size-16*1024*1024);f.seek(offset)
  if offset:f.readline()
  lines=f.read().decode('utf-8','replace').splitlines()
 matched=0
 for line in lines:
  m=re.search(r'\[([^]]+)\]\s+"(GET|HEAD|POST|OPTIONS) ([^ ]+) HTTP/[^\"]+"\s+(\d{3})\s+(\d+)\s+"[^\"]*"\s+"([^\"]*)"(.*)$',line)
  if not m:
   if '2026/12/16 19:2' in line:
    for key in ['upstream timed out','client prematurely closed','upstream prematurely closed','limiting requests','limiting connections','connect() failed','too many open files','no space left']:
     if key in line.lower():errors[key]+=1
   continue
  try:t=datetime.datetime.strptime(m[1],'%d/%b/%Y:%H:%M:%S %z')
  except ValueError:continue
  if not start<=t<=stop:continue
  path=m[3].split('?',1)[0]
  if not path.startswith('/api/v1/'):continue
  matched+=1;status=int(m[4]);length=int(m[5]);agent=m[6].lower()
  kind='audit' if 'readonly-audit' in agent else 'windows' if 'celikom' in agent and 'windows' in agent else 'browser' if 'chrome' in agent or 'brave' in agent else 'other'
  category='audio' if re.fullmatch('/api/v1/audio/[0-9]+',path) else path
  counts[(category,status,kind)]+=1
  if category=='audio' and len(rows)<100:
   # No query/token, remote IP, exact user agent or authentication information.
   tail=m[7].strip();timings=tail if re.fullmatch(r'[0-9. /-]{1,80}',tail) else None
   rows.append({'utc':t.astimezone(datetime.timezone.utc).isoformat(),'status':status,'sent_bytes':length,'client':kind,'timing_suffix':timings})
 emit('incident_log_scan',file=p.name,window_matches=matched,tail_limited=size>16*1024*1024)
emit('incident_api_summary',rows=[{'route':k[0],'status':k[1],'client':k[2],'count':v} for k,v in sorted(counts.items())])
emit('incident_audio_transfers',rows=rows)
emit('incident_nginx_error_counts',counts=dict(errors))
for p in sorted(Path('/var/log').glob('php*-fpm.log*')):
 if p.is_file() and not p.is_symlink() and not p.name.endswith('.gz'):
  with p.open('rb') as f:
   f.seek(max(0,p.stat().st_size-2*1024*1024));lines=f.read().decode('utf-8','replace').splitlines()
  selected=[line for line in lines if re.search(r'16-Dec-2026 19:2[6-9]',line)]
  emit('incident_fpm',file=p.name,records=len(selected),max_children=sum('max_children' in line for line in selected),slow=sum('slow' in line.lower() for line in selected),errors=sum('ERROR' in line or 'WARNING' in line for line in selected))
print('EXTENSION_1612_READONLY_INCIDENT_LOG_AUDIT_COMPLETE')
PY
