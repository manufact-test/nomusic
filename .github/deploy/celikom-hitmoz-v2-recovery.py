#!/usr/bin/env python3
import asyncio,csv,hashlib,json,os,re,unicodedata
from pathlib import Path
from urllib.parse import urljoin
import httpx
from mutagen.mp3 import MP3
INPUT=Path("docs/music/CELIKOM-MUSIC-HITMOZ-V2-INPUT-20261201.json")
OUT=Path("hitmoz-v2-recovery");RAW=OUT/"raw";AUDIO=OUT/"audio"
for p in (OUT,RAW,AUDIO):p.mkdir(parents=True,exist_ok=True)
API="https://bakha.me/hitmoz/search";BASE="https://ru.hitmox.com/"
UA="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
BASE_HEADERS={"User-Agent":UA,"Accept":"application/json,text/plain,*/*","Accept-Language":"ru-RU,ru;q=0.9,en;q=0.8","Referer":"https://bakha.me/hitmoz/docs"}
PROXY=os.environ.get("HITMOZ_PROXY","").strip()
def norm(x):
 s=unicodedata.normalize("NFKC",str(x or "")).casefold().replace("ё","е")
 s="".join(ch for ch in unicodedata.normalize("NFKD",s) if unicodedata.category(ch)!="Mn")
 s=re.sub(r"\b(feat(?:uring)?|ft)\b"," ",s)
 return " ".join(re.sub(r"[^\w]+"," ",s,flags=re.UNICODE).split())
def ratio(a,b):
 aa=set(norm(a).split());bb=set(norm(b).split())
 return len(aa&bb)/max(len(aa),len(bb)) if aa and bb else 0.0
def score(q,song):
 ts=max([(ratio(t,song.get("title","")),t) for t in [q.get("title","")]+q.get("title_aliases",[]) if t],default=(0.0,""))
 ars=max([(ratio(a,song.get("artist","")),a) for a in [q.get("artist","")]+q.get("artist_aliases",[]) if a],default=(0.0,""))
 rv=max([(ratio(t,song.get("title","")),t) for t in q.get("review_title_aliases",[]) if t],default=(0.0,""))
 exact=(ts[0]>=0.95 and ars[0]>=0.5) or (ts[0]>=0.85 and ars[0]>=0.75)
 review=(rv[0]>=0.95 and ars[0]>=0.9)
 possible=exact or review or (ts[0]>=0.65 and ars[0]>=0.65)
 return {"title_score":round(ts[0],4),"artist_score":round(ars[0],4),"review_title_score":round(rv[0],4),
 "matched_title_variant":ts[1],"matched_artist_variant":ars[1],"matched_review_title_variant":rv[1],
 "exact_match":exact,"review_only_candidate":review,"possible_match":possible}
def write_csv(path,rows):
 if not rows:path.write_text("",encoding="utf-8");return
 keys=list(dict.fromkeys(k for r in rows for k in r))
 with path.open("w",encoding="utf-8-sig",newline="") as f:
  w=csv.DictWriter(f,fieldnames=keys,extrasaction="ignore");w.writeheader();w.writerows(rows)
def safe(s):return re.sub(r"[^A-Za-z0-9._-]+","_",str(s or ""))[:70] or "track"
async def main():
 data=json.loads(INPUT.read_text(encoding="utf-8"));queries=data["queries"]
 api_sem=asyncio.Semaphore(4)
 async with httpx.AsyncClient(http2=True,follow_redirects=True,timeout=httpx.Timeout(40,connect=12),headers=BASE_HEADERS) as api:
  async def search_one(q):
   async with api_sem:
    try:
     r=await api.get(API,params={"q":q.get("search_query") or (q["artist"]+" "+q["title"]),"limit":400})
     (RAW/f"{safe(q['query_id'])}-api.json").write_text(r.text,encoding="utf-8",errors="replace")
     if r.status_code!=200:return {"query":q,"status":r.status_code,"error":f"HTTP_{r.status_code}","songs":[],"payload":{}}
     payload=r.json()
     return {"query":q,"status":200,"error":"","songs":payload.get("songs") or [],"payload":payload}
    except Exception as e:return {"query":q,"status":0,"error":type(e).__name__+":"+str(e)[:220],"songs":[],"payload":{}}
  searches=await asyncio.gather(*(search_one(q) for q in queries))
 allrows=[];candidates=[];exact=[]
 qsummary=[];failures=[]
 for res in searches:
  q=res["query"];songs=res["songs"];payload=res["payload"];ec=pc=0
  for song in songs:
   sc=score(q,song);tid=str(song.get("id") or "")
   page=urljoin(BASE,song.get("link") or (f"/song/{tid}" if tid else ""))
   dl=urljoin(BASE,song.get("download") or "")
   stream=urljoin(BASE,song.get("stream") or "")
   row={"query_id":q["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
    "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),"wanted_artist":q.get("artist",""),
    "wanted_title":q.get("title",""),"search_query":q.get("search_query",""),"api_status":res["status"],
    "api_source":payload.get("source",""),"api_result_count":payload.get("count",len(songs)),
    "hitmoz_track_id":tid,"found_artist":song.get("artist",""),"found_title":song.get("title",""),
    "duration_seconds":song.get("duration",song.get("seconds","")),"title_score":sc["title_score"],
    "artist_score":sc["artist_score"],"review_title_score":sc["review_title_score"],
    "exact_match":sc["exact_match"],"review_only_candidate":sc["review_only_candidate"],
    "possible_match":sc["possible_match"],"matched_title_variant":sc["matched_title_variant"],
    "matched_artist_variant":sc["matched_artist_variant"],"matched_review_title_variant":sc["matched_review_title_variant"],
    "page_url":page,"download_url":dl,"stream_url":stream,"cover_url":song.get("cover",""),
    "api_cached":payload.get("cached",""),"api_took_ms":payload.get("took_ms","")}
   allrows.append(row)
   if sc["possible_match"]:candidates.append(row);pc+=1
   if sc["exact_match"] and dl:exact.append({"query":q,"song":song,"row":row,"score":sc});ec+=1
  qsummary.append({"query_id":q["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
   "artist":q.get("artist",""),"title":q.get("title",""),"api_status":res["status"],
   "api_result_count":payload.get("count",len(songs)),"songs_returned":len(songs),
   "exact_candidates":ec,"possible_candidates":pc,"error":res["error"],"search_query":q.get("search_query","")})
  if res["status"]!=200 or not songs or ec==0:
   failures.append({"failure_type":"SEARCH_NO_EXACT_MATCH" if res["status"]==200 else "API_SEARCH_FAILED",
    "query_id":q["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
    "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),"artist":q.get("artist",""),
    "title":q.get("title",""),"api_status":res["status"],"api_result_count":payload.get("count",len(songs)),
    "reason":"API returned no exact artist/title candidate" if res["status"]==200 else res["error"],
    "download_url":"","page_url":"","download_status":"","download_error":""})
 sem=asyncio.Semaphore(3);dlrows=[];dlfails=[];proxy=PROXY or None
 async with httpx.AsyncClient(http2=True,proxy=proxy,follow_redirects=True,
  timeout=httpx.Timeout(70,connect=15),headers={"User-Agent":UA,"Accept":"text/html,application/xhtml+xml,*/*","Accept-Language":"ru-RU,ru;q=0.9"}) as dlclient:
  async def get_file(item):
   async with sem:
    q=item["query"];song=item["song"];row=item["row"];tid=str(song.get("id") or "")
    page=urljoin(BASE,song.get("link") or f"/song/{tid}");url=urljoin(BASE,song.get("download") or "")
    a={"query_id":q["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
     "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),"wanted_artist":q.get("artist",""),
     "wanted_title":q.get("title",""),"hitmoz_track_id":tid,"found_artist":song.get("artist",""),
     "found_title":song.get("title",""),"page_url":page,"download_url":url,"stream_url":row["stream_url"],
     "proxy_configured":bool(proxy),"page_status":"","download_status":"","download_error":""}
    try:
     p=await dlclient.get(page,headers={"Referer":BASE})
     a["page_status"]=p.status_code;a["page_final_url"]=str(p.url)
     (RAW/f"song-{safe(q['query_id'])}-{safe(tid)}.html").write_text(p.text,encoding="utf-8",errors="replace")
    except Exception as e:a["page_status"]="ERROR";a["page_error"]=type(e).__name__+":"+str(e)[:180]
    try:
     async with dlclient.stream("GET",url,headers={"Accept":"audio/*,application/octet-stream;q=0.8,*/*;q=0.5",
      "Referer":page,"Sec-Fetch-Dest":"audio","Sec-Fetch-Mode":"no-cors","Sec-Fetch-Site":"same-origin"}) as r:
      a["download_status"]=r.status_code;a["download_final_url"]=str(r.url)
      a["content_type"]=r.headers.get("content-type","");a["content_length"]=r.headers.get("content-length","")
      if r.status_code==200:
       dest=AUDIO/f"{safe(q['query_id'])}_hitmoz_{safe(tid)}.mp3";size=0
       with dest.open("wb") as f:
        async for chunk in r.aiter_bytes(131072):f.write(chunk);size+=len(chunk)
       try:
        mp=MP3(dest);a.update({"downloaded":True,"file_path":str(dest),"bytes":size,
         "duration_ms":round(mp.info.length*1000),"bitrate_bps":getattr(mp.info,"bitrate",None),
         "sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"validation":"MP3 decoder passed"})
       except Exception as e:a.update({"downloaded":False,"download_error":"invalid_mp3:"+str(e)[:180]})
      else:
       body=await r.aread();a["download_error"]=body[:400].decode("utf-8","replace")
       (RAW/f"download-error-{safe(q['query_id'])}-{safe(tid)}.body").write_bytes(body[:50000])
    except Exception as e:a["download_error"]=type(e).__name__+":"+str(e)[:220]
    if a.get("downloaded"):dlrows.append({**row,**a})
    else:dlfails.append(a)
    return a
  attempts=await asyncio.gather(*(get_file(x) for x in exact))
 amap={(x["query_id"],str(x["hitmoz_track_id"])):x for x in attempts}
 for row in candidates:
  a=amap.get((row["query_id"],str(row["hitmoz_track_id"])))
  if a:row.update({"download_status":a.get("download_status",""),"page_status":a.get("page_status",""),
   "downloaded":a.get("downloaded",False),"download_error":a.get("download_error","")})
 for item in exact:
  key=(item["query"]["query_id"],str(item["song"].get("id") or ""));a=amap.get(key,{})
  if not a.get("downloaded"):
   failures.append({"failure_type":"EXACT_METADATA_DOWNLOAD_BLOCKED","query_id":item["query"]["query_id"],
    "source_track_ids":";".join(item["query"].get("source_track_ids",[])),
    "target_yandex_ids":";".join(item["query"].get("target_yandex_ids",[])),
    "artist":item["query"].get("artist",""),"title":item["query"].get("title",""),
    "api_status":200,"api_result_count":"","reason":"Exact metadata candidate exists, but direct MP3 retrieval did not validate.",
    "download_url":item["song"].get("download",""),"page_url":item["song"].get("link",""),
    "download_status":a.get("download_status",""),"download_error":a.get("download_error",""),
    "hitmoz_track_id":str(item["song"].get("id") or "")})
 summary={"source":"HitMoz v2 REST API + direct URLs","source_queue_item":5,
  "named_manual_recovery_rows":22,"unique_queries":len(queries),"api_search_pages":len(queries),
  "api_search_errors":sum(1 for x in qsummary if x["api_status"]!=200),
  "songs_returned":sum(x["songs_returned"] for x in qsummary),"exact_metadata_candidates":len(exact),
  "possible_metadata_candidates":len(candidates),"direct_download_attempts":len(attempts),
  "validated_mp3_files":len(dlrows),"direct_download_failures":len(dlfails),"proxy_configured":bool(proxy),
  "proxy_note":"HITMOZ_PROXY supplied by repository secret" if proxy else "No HITMOZ_PROXY secret present; direct HTTP/2 route tested.",
  "search_route":API,"download_client":"httpx HTTP/2; visit song page for cookies/session before direct MP3 GET",
  "previous_route_status":"prior configured mirrors returned HTTP 403; this pass did not retry the old mirror list",
  "production_db_touched":False,"imports_or_approvals_performed":False,"other_providers_started":False,
  "query_summary":qsummary,"download_failure_samples":dlfails[:100]}
 write_csv(OUT/"all-results.csv",allrows);write_csv(OUT/"candidates.csv",candidates)
 write_csv(OUT/"downloads.csv",dlrows);write_csv(OUT/"failures.csv",failures)
 (OUT/"summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
 (OUT/"download-failures.json").write_text(json.dumps(dlfails,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
 (OUT/"query-summary.json").write_text(json.dumps(qsummary,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
 print("HITMOZ_SUMMARY "+json.dumps(summary,ensure_ascii=False))
asyncio.run(main())
