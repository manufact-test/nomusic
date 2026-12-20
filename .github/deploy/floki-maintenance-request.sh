#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,re,collections,datetime,gzip
from pathlib import Path
assert os.geteuid()==0
root=Path('/var/log/nginx')
cut=datetime.datetime(2026,12,20,21,55,tzinfo=datetime.timezone.utc)
route='/updates/android/a1-stable.json'
paths=sorted(p for p in root.glob('*access*.log*') if p.is_file() and not p.is_symlink() and p.stat().st_size<120*1024*1024)
print('A1497_NGINX_ACCESS_LOG_FILES_COUNT',len(paths))
hits=collections.Counter()
timestamps={}
for p in paths:
 try:
  with (gzip.open(p,'rt',errors='replace') if p.suffix=='.gz' else p.open('rt',errors='replace')) as inp:
   for line in inp:
    if route not in line:continue
    try:
     stamp_text=line.split('[',1)[1].split(']',1)[0]
     when=datetime.datetime.strptime(stamp_text,'%d/%b/%Y:%H:%M:%S %z')
    except (IndexError,ValueError):continue
    if when<cut:continue
    method='GET' if ('"GET '+route) in line else ('HEAD' if ('"HEAD '+route) in line else None)
    if method is None:continue
    try:status=line.split('"',2)[2].strip().split()[0]
    except IndexError:continue
    if status not in ('200','304','400','401','403','404','429','500','502','503','504'):continue
    ip=line.split(' ',1)[0]
    group='SELF' if ip in ('95.133.160.111','127.0.0.1','::1') else 'EXTERNAL'
    key=(group,method,status)
    hits[key]+=1
    timestamps[key]=max(stamp_text,timestamps.get(key,''))
 except (OSError,PermissionError) as e:
  print('A1497_LOG_READ_UNAVAILABLE',p.name,type(e).__name__)
for key,count in sorted(hits.items()):
 print('A1497_FEED_REQUEST_AGGREGATE',*key,'count',count,'last',timestamps[key])
print('A1497_FEED_TOTAL_REQUESTS_SINCE_RELEASE',sum(hits.values()))
print('A1497_LOG_AGGREGATE_ONLY_NO_IP_NO_PAYLOAD_NO_FILES_CHANGED')
PY
