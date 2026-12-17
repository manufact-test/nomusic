#!/usr/bin/env python3
"""Read-only bounded observation; never authorizes or installs a vendor build."""
import json, os, re, tempfile, urllib.request
from pathlib import Path
from datetime import datetime, timezone
ROOT='https://raw.githubusercontent.com/manufact-test/nomusic/'
URLS={'pipeline':ROOT+'windows-yandex-status/status.json','catalog':ROOT+'main/windows-companion/w24/compatibility/official-yandex-builds-v3.json','vendor':'https://music-desktop-application.s3.yandex.net/stable/latest.yml','celikom':'https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json'}
VERSION=re.compile(r'5\.[0-9]{1,4}\.[0-9]{1,3}\Z')
def snapshot(vendor, pipeline, catalog, now, celikom_version=None):
    if not VERSION.fullmatch(vendor):raise ValueError('OFFICIAL_VERSION_INVALID')
    if pipeline.get('schema')!=1 or pipeline.get('state') not in ('discovered','downloading','checking','publishing','ready','failed'):raise ValueError('PIPELINE_INVALID')
    if not VERSION.fullmatch(str(pipeline.get('vendorVersion',''))):raise ValueError('PIPELINE_VERSION_INVALID')
    if not re.fullmatch(r'[A-Z0-9_]{0,80}',str(pipeline.get('reasonCode',''))):raise ValueError('PIPELINE_REASON_INVALID')
    updated=datetime.fromisoformat(pipeline['updatedAt'].replace('Z','+00:00'))
    if updated.tzinfo is None or updated.timestamp()>now.timestamp()+120:raise ValueError('PIPELINE_TIME_INVALID')
    if catalog.get('schema')!=1 or catalog.get('purpose')!='celikom-windows-yandex-official-baselines':raise ValueError('CATALOG_INVALID')
    builds=[b for b in catalog.get('builds',[]) if b.get('status')=='verified' and re.fullmatch(r'5\.\d{1,4}\.\d{1,3}\.(?:r\d{5,12}|[a-f0-9]{20,64})',str(b.get('version',''))) and all(re.fullmatch(r'[a-f0-9]{64}',str(b.get(k,''))) for k in ('exeSha256','asarSha256'))]
    latest=max(builds,key=lambda b:tuple(map(int,b['version'].split('.')[:3])),default=None)
    ready=any(b['version'].startswith(vendor+'.') for b in builds)
    minimum=catalog.get('minimumCompanionVersion','')
    if minimum and not re.fullmatch(r'0\.\d{1,4}\.\d{1,4}',str(minimum)):raise ValueError('MINIMUM_VERSION_INVALID')
    if celikom_version is not None and not re.fullmatch(r'0\.\d{1,4}\.\d{1,4}',str(celikom_version)):raise ValueError('CELIKOM_VERSION_INVALID')
    app_ready=not minimum or celikom_version is not None and tuple(map(int,celikom_version.split('.')))>=tuple(map(int,minimum.split('.')))
    same=pipeline['vendorVersion']==vendor
    state=('ready' if app_ready else 'waiting_celikom') if ready else pipeline['state'] if same and pipeline['state']!='ready' else 'discovered'
    return {'schema':1,'observedAt':now.isoformat(),'lastSuccessfulPollAt':now.isoformat(),'officialVersion':vendor,'lastReadyVersion':latest['version'] if latest else None,'pipelineState':state,'pipelineUpdatedAt':pipeline['updatedAt'],'reasonCode':pipeline.get('reasonCode','') if same and not ready else '', 'schedulerLate':not ready and (now-updated).total_seconds()>900,'minimumCompanionVersion':minimum,'publishedCompanionVersion':celikom_version,'fetchError':False}

def fetch(url):
    with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'CELIKOM-update-monitor/1'}),timeout=10) as r:
        if r.status!=200:raise ValueError('HTTP_STATUS')
        data=r.read(65537)
        if len(data)>65536:raise ValueError('RESPONSE_TOO_LARGE')
        return data

def main():
    target=Path('/var/lib/celikom-yandex-monitor/status.json');now=datetime.now(timezone.utc)
    try:
        raw=fetch(URLS['vendor']).decode('utf8');m=re.search(r'^version:\s*(5\.\d{1,4}\.\d{1,3})[ \t]*\r?$',raw,re.M)
        if not m:raise ValueError('OFFICIAL_VERSION_INVALID')
        result=snapshot(m[1],json.loads(fetch(URLS['pipeline'])),json.loads(fetch(URLS['catalog'])),now,json.loads(fetch(URLS['celikom'])).get('version'))
    except Exception:
        try:result=json.loads(target.read_text())
        except Exception:result={'schema':1,'lastSuccessfulPollAt':None}
        result.update(observedAt=now.isoformat(),fetchError=True)
    target.parent.mkdir(mode=0o755,parents=True,exist_ok=True)
    fd,name=tempfile.mkstemp(prefix='.status-',dir=target.parent)
    try:
        with os.fdopen(fd,'w') as f:json.dump(result,f);f.write('\n');f.flush();os.fsync(f.fileno())
        os.chmod(name,0o644);os.replace(name,target)
    finally:
        if os.path.exists(name):os.unlink(name)
    print('W218_YANDEX_MONITOR_POLL', 'unavailable' if result['fetchError'] else result['pipelineState'])
if __name__=='__main__':main()
