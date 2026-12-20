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
    stamp=re.search(r'\\[([^]]+)\\]',line)
    if stamp:
     try:when=datetime.datetime.strptime(stamp.group(1),'%d/%b/%Y:%H:%M:%S %z')
     except ValueError:continue
     if when<cut:continue
    else:continue
    m=re.search(r'"(GET|HEAD) /updates/android/a1-stable\\.json(?:\\?[^ ]*)? HTTP/[0-9.]+" ([0-9]{3})',line)
    if not m:continue
    ip=line.split(' ',1)[0]
    group='SELF' if ip in ('95.133.160.111','127.0.0.1','::1') else 'EXTERNAL'
    key=(group,m.group(1),m.group(2))
    hits[key]+=1
    timestamps[key]=max(stamp.group(1),timestamps.get(key,''))
 except (OSError,PermissionError) as e:
  print('A1497_LOG_READ_UNAVAILABLE',p.name,type(e).__name__)
for key,count in sorted(hits.items()):
 print('A1497_FEED_REQUEST_AGGREGATE',*key,'count',count,'last',timestamps[key])
print('A1497_FEED_TOTAL_REQUESTS_SINCE_RELEASE',sum(hits.values()))
print('A1497_LOG_AGGREGATE_ONLY_NO_IP_NO_PAYLOAD_NO_FILES_CHANGED')
PY
