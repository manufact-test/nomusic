#!/usr/bin/env python3
"""Read-only, evidence-first verification of all 874 candidates; no downloads or imports."""
import csv
import datetime
import json
import os
import re
import sys
import time
import unicodedata
import urllib.error
import urllib.request
import uuid
from collections import Counter
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path
from urllib.parse import urlparse

ROOT=Path("music-evidence-output")
ROOT.mkdir(exist_ok=True)
INPUT=Path("music-competitor-audit-input/01-candidates-for-validation.csv")
TOKEN=os.environ.get("GH_TOKEN","")
UA="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/158.0.0.0 Safari/537.36"

def http(url, method="GET", body=None, hdr=None, timeout=30):
    headers={"User-Agent":UA,"Accept":"application/json"}
    if hdr: headers.update(hdr)
    req=urllib.request.Request(url,method=method,data=body,headers=headers)
    try:
        with urllib.request.urlopen(req,timeout=timeout) as resp:
            content=resp.read(9_000_001)
            return (resp.status,content.decode("utf-8","replace"))
    except urllib.error.HTTPError as ex:
        return (ex.code,ex.read(3000).decode("utf-8","replace"))
    except Exception as ex:
        return (0,type(ex).__name__+":"+str(ex)[:110])

def clean(s):
    return " ".join(re.findall(r"[\w]+",unicodedata.normalize("NFKC",str(s or "")).lower(),re.U))
def asint(x):
    try:return int(x)
    except:return None
def repo_and_file(url):
    m=re.match(r"^https://raw\.githubusercontent\.com/([^/]+)/([^/]+)/refs/heads/main/(tracks/[0-9]+)$",url)
    if not m: return (None,None)
    return (m.group(1)+"/"+m.group(2),m.group(3))

def get_tree(repo):
    headers={"Authorization":"Bearer "+TOKEN} if TOKEN else {}
    u="https://api.github.com/repos/"+repo+"/git/trees/main?recursive=1"
    status,txt=http(u,hdr=headers,timeout=25)
    if status!=200:
        return repo,{}, "http_"+str(status)
    data=json.loads(txt)
    if data.get("truncated"):
        return repo,{}, "truncated"
    result={entry.get("path"):entry for entry in data.get("tree",[]) if entry.get("type")=="blob"}
    return repo,result,"ok"

def yandex_multipart(ids):
    boundary="----CelikomMeta"+uuid.uuid4().hex
    b=b""
    for id in ids:
        b+=("--"+boundary+"\r\nContent-Disposition: form-data; name=\"trackIds\"\r\n\r\n"+str(id)+"\r\n").encode("ascii")
    b+=("--"+boundary+"--\r\n").encode("ascii")
    headers={
      "Content-Type":"multipart/form-data; boundary="+boundary,
      "Accept":"application/json",
      "Origin":"https://music.yandex.ru",
      "Referer":"https://music.yandex.ru/",
      "X-Requested-With":"XMLHttpRequest",
      "X-Retpath-Y":"https://music.yandex.ru/",
      "x-request-id":str(uuid.uuid4()),
      "x-yandex-music-client":"YandexMusicWebNext/1.0.0",
      "x-yandex-music-without-invocation-info":"1",
      "Accept-Language":"ru-RU,ru;q=0.9"
    }
    status,body=http("https://api.music.yandex.ru/tracks",method="POST",body=b,hdr=headers,timeout=30)
    if status!=200:
        return status,{},body[:150]
    try:
        val=json.loads(body)
        if isinstance(val,dict):
            val=val.get("result") or val.get("tracks") or val.get("data") or []
        if not isinstance(val,list):
            return 200,{}, "unexpected_json_shape"
        tracks={}
        for item in val:
            if isinstance(item,dict) and str(item.get("id","")).isdigit():
                tracks[str(item["id"])]=item
        return 200,tracks,"ok"
    except Exception as ex:
        return 200,{}, "json_error_"+type(ex).__name__

def metadata_for(ids):
    # Probe current Yandex Music API without authentication. Avoid hammering it if access is blocked.
    probe=list(dict.fromkeys(ids[:3]+[id for id in ids if id in {"21926766","592389","672687"}]))[:6]
    code,rows,detail=yandex_multipart(probe)
    codes=[{"method":"POST /tracks","http":code,"detail":detail,"returned":len(rows)}]
    if code!=200 or not rows:
        # Legacy endpoint and user-visible Yandex pages are deliberately not used to invent metadata.
        return {},codes
    alltracks=dict(rows)
    remaining=[id for id in ids if id not in alltracks]
    for i in range(0,len(remaining),40):
        chunk=remaining[i:i+40]
        c,data,msg=yandex_multipart(chunk)
        codes.append({"method":"POST /tracks","http":c,"detail":msg,"returned":len(data),"requested":len(chunk)})
        if c==200: alltracks.update(data)
        elif c in (401,403,429,451):
            break
        time.sleep(0.15)
    return alltracks,codes

def main():
    with INPUT.open(encoding="utf-8-sig",newline="") as fp:
        rows=list(csv.DictReader(fp))
    if len(rows)!=874 or len(set(r["yandex_track_id"] for r in rows))!=874:
        raise RuntimeError("expected_exactly_874_unique_ids")
    repos=sorted(set(repo_and_file(r["source_file_url"])[0] for r in rows))
    if None in repos: raise RuntimeError("invalid_repo_url")
    trees={}
    statusmap={}
    with ThreadPoolExecutor(max_workers=8) as pool:
        futures=[pool.submit(get_tree,repo) for repo in repos]
        for fut in as_completed(futures):
            repo,entries,status=fut.result()
            trees[repo]=entries
            statusmap[repo]=status
    metadata,attempts=metadata_for([x["yandex_track_id"] for x in rows])
    out=[]
    for row in rows:
        id=row["yandex_track_id"]
        repo,path=repo_and_file(row["source_file_url"])
        ent=trees.get(repo,{}).get(path,{})
        size=asint(ent.get("size")) or 0
        source_ok=bool(ent.get("sha")) and size>100000
        source_state="file_present_metadata_only" if source_ok else ("repo_tree_unavailable" if statusmap[repo]!="ok" else "file_missing_or_too_small")
        y=metadata.get(id)
        avail=y.get("available") if isinstance(y,dict) else None
        ytitle=(y.get("title") or "") if isinstance(y,dict) else ""
        ya=", ".join(a.get("name","") for a in (y.get("artists") or []) if isinstance(a,dict)) if isinstance(y,dict) else ""
        duration_y=asint(y.get("durationMs")) if isinstance(y,dict) else None
        duration_src=asint(row.get("source_duration_ms"))
        diff=abs(duration_src-duration_y) if duration_y is not None and duration_src is not None else None
        matches=bool(y) and clean(ytitle)==clean(row["title"])
        reasons=[]
        if not source_ok: reasons.append("Нет подтверждения, что аудиофайл существует и имеет нормальный размер.")
        if y is None: reasons.append("Не получены независимые метаданные Яндекс Музыки.")
        else:
            if not matches: reasons.append("Название в Яндексе отличается от списка конкурента — проверить ID.")
            if diff is not None and diff>2000: reasons.append("Длительности из каталогов отличаются более чем на 2 секунды.")
            if avail is False: reasons.append("Оригинал помечен как недоступный для текущего запроса; причина и регион неизвестны.")
            elif avail is True: reasons.append("Оригинал помечен как доступный, но фактическое наличие цензуры не проверено.")
            else: reasons.append("Яндекс не вернул однозначный статус доступности.")
        if source_ok and y and matches and (diff is None or diff<=2000) and avail is False:
            category="СПОРНЫЙ — возможная недоступность оригинала"
            priority=1
        elif not source_ok or (y and (not matches or (diff is not None and diff>2000))):
            category="СПОРНЫЙ — техническая проблема или несовпадение"
            priority=2
        else:
            category="СПОРНЫЙ — не доказана необходимость подмены"
            priority=3
        res={
            "ID Яндекс":id,"Исполнитель":row["artist"],"Песня":row["title"],
            "Яндекс Музыка":row["yandex_url"],"Источник аудио":row["source_file_url"],
            "Категория":category,"Приоритет":priority,"Причина": " ".join(reasons),
            "Файл в GitHub":source_state,"Размер файла, байт":size if size else "",
            "Название в Яндексе":ytitle,"Исполнитель в Яндексе":ya,
            "Доступен в Яндексе": ("да" if avail is True else "нет" if avail is False else "нет данных"),
            "Длительность конкурента, мс":duration_src or "",
            "Длительность Яндекса, мс":duration_y or "",
            "Разница длительности, мс":diff if diff is not None else "",
            "Метаданные Яндекса получены":bool(y),
            "Факт цензуры доказан":"нет",
            "Аудио декодировано и прослушано":"нет",
            "Права на публикацию подтверждены":"нет"
        }
        out.append(res)
    out.sort(key=lambda r:(r["Приоритет"],int(r["ID Яндекс"])))
    path=ROOT/"full-874-evidence.csv"
    with path.open("w",encoding="utf-8-sig",newline="") as file:
        w=csv.DictWriter(file,fieldnames=list(out[0].keys()))
        w.writeheader();w.writerows(out)
    (ROOT/"provider-status.json").write_text(json.dumps({"repos":statusmap,"yandex_calls":attempts},ensure_ascii=False,indent=2),encoding="utf-8")
    report={
      "checked_utc":datetime.datetime.now(datetime.timezone.utc).isoformat(),
      "count":len(out),"source_tree_status":statusmap,
      "source_present":sum("file_present" in r["Файл в GitHub"] for r in out),
      "source_missing_or_unproven":sum("file_present" not in r["Файл в GitHub"] for r in out),
      "yandex_metadata_obtained":len(metadata),
      "yandex_marked_unavailable":sum(r["Доступен в Яндексе"]=="нет" for r in out),
      "yandex_marked_available":sum(r["Доступен в Яндексе"]=="да" for r in out),
      "yandex_api_http_counts":dict(Counter(str(a["http"]) for a in attempts)),
      "category_counts":dict(Counter(r["Категория"] for r in out)),
      "production_confirmed":0,
      "cannot_confirm_without":["a proven censorship/unavailability basis rather than mere replacement presence",
        "audio decoding, identity and duration check",
        "rights to distribute"],
      "live_db_untouched":True
    }
    (ROOT/"summary.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
    print("CELIKOM_EVIDENCE_SUMMARY "+json.dumps(report,ensure_ascii=False,separators=(",",":")))

if __name__=="__main__":
    try: main()
    except Exception as exc:
        print("CELIKOM_EVIDENCE_FAILED "+repr(exc),file=sys.stderr)
        raise
