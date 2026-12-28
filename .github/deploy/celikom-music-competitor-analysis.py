#!/usr/bin/env python3
"""Read-only comparison of current FlokiNET Yandex catalogue with pinned competitor snapshots."""
import csv
import datetime
import html
import json
import re
import sys
import unicodedata
import urllib.request
from collections import Counter
from pathlib import Path

OUT = Path("music-competitor-audit-output")
OUT.mkdir(exist_ok=True)
SOURCES = [
    ("fcensor-data/FkCensorData", "f2d1f43e3d9f0e5e64ccbaf9a1c0afba74e9391e", "main"),
    ("Hazzz895/FckCensorData", "93bac6e483ba7dc20d4ccfa282d6daf441834ad5", "legacy"),
]

def fetch(repo, commit, file):
    url = f"https://raw.githubusercontent.com/{repo}/{commit}/{file}"
    req = urllib.request.Request(url, headers={"User-Agent": "CELIKOM-readonly-catalogue-audit", "Accept": "*/*"})
    with urllib.request.urlopen(req, timeout=35) as res:
        data = res.read(5_000_001)
    if len(data) > 5_000_000:
        raise ValueError(f"source_too_large:{repo}/{file}")
    return data.decode("utf-8")

def norm(value):
    s = unicodedata.normalize("NFKC", html.unescape(str(value or ""))).lower().strip()
    return " ".join(re.findall(r"[\w]+", s, re.UNICODE))

def key(row):
    return norm(row.get("artist")) + "|" + norm(row.get("title"))

def clean(value):
    return html.unescape(re.sub(r"\\([\\*_[\]])", r"\1", str(value or ""))).strip()

def main_names(readme):
    names = {}
    for line in readme.splitlines():
        if "music.yandex.ru/track/" not in line: continue
        m = re.search(r"\[([^\]]+)\]\(https://music\.yandex\.ru/track/([0-9]+)\)", line)
        if not m: continue
        tail = line[m.end():]
        artists = re.findall(r"\[([^\]]+)\]\(https://music\.yandex\.ru/artist/[0-9]+\)",tail)
        names[m.group(2)] = (", ".join(clean(x) for x in artists), clean(m.group(1)))
    return names

def legacy_names(readme):
    names = {}
    for row in re.findall(r"<tr\b[^>]*>[\s\S]*?</tr>", readme, re.I):
        m = re.search(r'<a\s+href="https://music\.yandex\.ru/track/([0-9]+)">([^<]+)</a>', row)
        if not m: continue
        artists = re.findall(r'<a\s+href="https://music\.yandex\.ru/artist/[0-9]+">([^<]+)</a>',row)
        names[m.group(1)] = (", ".join(clean(x) for x in artists), clean(m.group(2)))
    return names

def csv_write(name, records, fields):
    with (OUT/name).open("w",encoding="utf-8-sig",newline="") as fp:
        writer=csv.DictWriter(fp,fieldnames=fields,extrasaction="ignore")
        writer.writeheader()
        writer.writerows(records)

def main():
    live=json.loads(Path("celikom-live-catalog.json").read_text(encoding="utf-8"))
    if live.get("database")!="celikom_cutover_20261124" or live.get("no_database_writes") is not True:
        raise ValueError("unexpected_live_catalogue")
    existing={}
    byname={}
    for source in ["tracks","requests","tombstones","exceptions"]:
        for row in live.get(source,[]):
            i=str(row.get("service_track_id") or "")
            if i.isdecimal() and i not in existing: existing[i]=source
            k=key(row)
            if k!="|" and k not in byname: byname[k]=source
    for source in ["batch_ids","remaining_ids"]:
        for id in live.get(source,[]):
            i=str(id)
            if i.isdecimal() and i not in existing: existing[i]=source
    tracks={str(row["service_track_id"]) for row in live.get("tracks",[])}

    found={}
    sourcecounts={}
    for repo,commit,kind in SOURCES:
        j=json.loads(fetch(repo,commit,"list_v2.json"))
        names=main_names(fetch(repo,commit,"README.md")) if kind=="main" else legacy_names(fetch(repo,commit,"README.md"))
        stores=j["sources"][0]["tracksStorages"]
        n=0
        for storage in stores:
            template=str(storage.get("urlTemplate") or "")
            for item in storage.get("trackIds",[]):
                i=str(item.get("id") if isinstance(item,dict) else item)
                if not i.isdecimal() or int(i)>=1_000_000_000:
                    continue
                n+=1
                artist,title=names.get(i,("",""))
                sourceurl=("https://"+template.replace("%%",i)) if template.startswith("raw.githubusercontent.com/") else ""
                if i not in found:
                    found[i]=dict(yandex_track_id=i,artist=artist,title=title,
                        yandex_url=f"https://music.yandex.ru/track/{i}",source_repo=repo,
                        source_file_url=sourceurl,source_count=1,
                        source_duration_ms=(item.get("durationMs") if isinstance(item,dict) else None))
                else:
                    found[i]["source_count"]+=1
                    if not found[i]["artist"] and artist: found[i]["artist"]=artist
                    if not found[i]["title"] and title: found[i]["title"]=title
        sourcecounts[repo]={"source_audio_track_ids":n,"readme_metadata_rows":len(names)}
    candidates=[]
    issues=[]
    own_names={}
    allrows=sorted(found.values(),key=lambda x:int(x["yandex_track_id"]))
    for row in allrows:
        i=row["yandex_track_id"]
        k=key(row)
        reasons=[]
        if i in existing: reasons.append("id_already_in_"+existing[i])
        if not row["artist"] or not row["title"]: reasons.append("missing_artist_or_title")
        if k!="|" and k in byname: reasons.append("artist_title_already_in_"+byname[k])
        if k!="|" and k in own_names: reasons.append("same_artist_title_as_other_competitor_id_"+own_names[k])
        if k!="|" and k not in own_names: own_names[k]=i
        if not row["source_file_url"]: reasons.append("audio_source_url_missing")
        if reasons:
            issues.append(dict(row,reason=";".join(reasons)))
        else:
            candidates.append(dict(row,status="REQUIRES_AUDIO_ID_AND_RIGHTS_VALIDATION"))
    fields=["yandex_track_id","artist","title","yandex_url","source_repo","source_file_url","source_duration_ms","source_count","status","reason"]
    csv_write("01-candidates-for-validation.csv",candidates,fields)
    csv_write("02-first-batch-100-for-validation.csv",candidates[:100],fields)
    csv_write("03-issues-and-exclusions.csv",issues,fields)
    summary={
        "checked_utc": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "live_snapshot_utc":live["snapshot_utc"],
        "live_db":live["database"],
        "live_tracks_yandex":len(live["tracks"]),
        "live_unique_track_ids":len(tracks),
        "live_requests_yandex":len(live["requests"]),
        "live_tombstones_yandex":len(live["tombstones"]),
        "live_exception_entries":len(live["exceptions"]),
        "live_batch_ids":len(live["batch_ids"]),
        "live_remaining_ids":len(live["remaining_ids"]),
        "sources":sourcecounts,
        "unique_competitor_audio_ids_valid_format":len(allrows),
        "candidates_absent_from_live_catalog_and_exclusions":len(candidates),
        "issues_and_exclusions":len(issues),
        "issue_reason_counts":dict(Counter(reason for r in issues for reason in r["reason"].split(";"))),
        "first_batch_size":min(100,len(candidates)),
        "production_import_ready":0,
        "not_yet_checked":["source MP3 full download and decoding","exact duration and audio hash","independent Yandex live ID metadata","rights to distribute source audio"],
        "no_database_writes":True,"no_imports":True,"no_approvals":True
    }
    (OUT/"00-summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")
    print("CELIKOM_MUSIC_COMPETITOR_AUDIT_SUMMARY "+json.dumps(summary,ensure_ascii=False,separators=(",",":")))

if __name__=="__main__":
    try: main()
    except Exception as err:
        print("CELIKOM_MUSIC_COMPETITOR_AUDIT_FAILED "+repr(err),file=sys.stderr)
        raise
