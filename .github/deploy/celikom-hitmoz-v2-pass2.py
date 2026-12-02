#!/usr/bin/env python3
import asyncio,csv,hashlib,json,os,re,unicodedata
from pathlib import Path
from urllib.parse import urljoin,urlparse
import httpx
from mutagen.mp3 import MP3
D=Path("docs/music");OUT=Path("hitmoz-v2-pass2");RAW=OUT/"raw";AUDIO=OUT/"audio"
for p in (OUT,RAW,AUDIO):p.mkdir(parents=True,exist_ok=True)
API="https://bakha.me/hitmoz/search";BASE="https://ru.hitmox.com/"
UA="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
PROXY=os.environ.get("HITMOZ_PROXY","").strip() or None
VARIANTS={
 "q005":["9mice Imya","9mice"],
 "q006":["Kai Angel 9mice","9mice щ","Kai Angel щ"],
 "q032":["Иван Дорн Синими Жёлтыми Красными","Иван Дорн Apolo Monkeys","Синими Жёлтыми Красными Apolo Monkeys Version"],
 "q080":["Валентин Стрыкало три","Valentin Strikalo 3"],
 "q091":["CUPSIZE","CUPSIZE ты уебалась","CUPSIZE ты у*****сь головой"],
 "q092":["DJ NARODNII","DJ NARODNII Ты моя","DJ Narodnii Ты моя"],
 "q097":["GUF Три нити","Гуф Три нити","Три нити GUF"],
 "q098":["кис-кис Подруга","Kis-Kis Подруга","кис кис Подруга"]
}
def norm(x):
 s=unicodedata.normalize("NFKC",str(x or "")).casefold().replace("ё","е")
 s="".join(ch for ch in unicodedata.normalize("NFKD",s) if unicodedata.category(ch)!="Mn")
 return " ".join(re.sub(r"[^\w]+"," ",s,flags=re.UNICODE).split())
def ratio(a,b):
 x=set(norm(a).split());y=set(norm(b).split())
 return len(x&y)/max(len(x),len(y)) if x and y else 0
def score(q,s):
 ts=max([ratio(q.get("title",""),s.get("title",""))]+[ratio(x,s.get("title","")) for x in q.get("title_aliases",[])])
 ars=max([ratio(q.get("artist",""),s.get("artist",""))]+[ratio(x,s.get("artist","")) for x in q.get("artist_aliases",[])])
 return round(ts,4),round(ars,4)
def readcsv(path):
 with path.open("r",encoding="utf-8-sig",newline="") as f:return list(csv.DictReader(f))
def writecsv(path,rows):
 if not rows:path.write_text("",encoding="utf-8");return
 keys=list(dict.fromkeys(k for r in rows for k in r))
 with path.open("w",encoding="utf-8-sig",newline="") as f:
  w=csv.DictWriter(f,fieldnames=keys,extrasaction="ignore");w.writeheader();w.writerows(rows)
def safe(x):return re.sub(r"[^A-Za-z0-9._-]+","_",str(x or ""))[:80] or "x"
async def main():
 inp=json.loads((D/"CELIKOM-MUSIC-HITMOZ-V2-INPUT-20261201.json").read_text(encoding="utf-8"))
 qmap={q["query_id"]:q for q in inp["queries"]}
 variants=[(qid,term) for qid,terms in VARIANTS.items() for term in terms]
 sem=asyncio.Semaphore(4);rows=[];search_errors=[]
 async with httpx.AsyncClient(http2=True,follow_redirects=True,timeout=httpx.Timeout(40,connect=12),
  headers={"User-Agent":UA,"Accept":"application/json,text/plain,*/*","Accept-Language":"ru-RU,ru;q=0.9"}) as api:
  async def search_one(qid,term):
   async with sem:
    q=qmap[qid]
    try:
     r=await api.get(API,params={"q":term,"limit":400})
     (RAW/f"{safe(qid)}-{hashlib.sha1(term.encode('utf-8')).hexdigest()[:8]}.json").write_text(r.text,encoding="utf-8",errors="replace")
     if r.status_code==404:return {"query_id":qid,"term":term,"status":404,"songs":[],"error":"Nothing found"}
     if r.status_code!=200:return {"query_id":qid,"term":term,"status":r.status_code,"songs":[],"error":f"HTTP_{r.status_code}"}
     payload=r.json()
     return {"query_id":qid,"term":term,"status":200,"songs":payload.get("songs") or [],"error":""}
    except Exception as e:return {"query_id":qid,"term":term,"status":0,"songs":[],"error":type(e).__name__+":"+str(e)[:160]}
  results=await asyncio.gather(*(search_one(qid,term) for qid,term in variants))
 for res in results:
  q=qmap[res["query_id"]]
  for song in res["songs"]:
   ts,ars=score(q,song);tid=str(song.get("id") or "")
   row={"query_id":q["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
    "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),"wanted_artist":q.get("artist",""),
    "wanted_title":q.get("title",""),"variant_query":res["term"],"api_status":res["status"],
    "hitmoz_track_id":tid,"found_artist":song.get("artist",""),"found_title":song.get("title",""),
    "duration_seconds":song.get("duration",song.get("seconds","")),"title_score":ts,"artist_score":ars,
    "exact_match":bool(ts>=0.95 and ars>=0.5 or ts>=0.85 and ars>=0.75),
    "possible_match":bool(ts>=0.65 and ars>=0.65),
    "page_url":urljoin(BASE,song.get("link") or f"/song/{tid}"),
    "download_url":urljoin(BASE,song.get("download") or ""),
    "stream_url":urljoin(BASE,song.get("stream") or "")}
   rows.append(row)
  if res["status"] not in (200,404):search_errors.append(res)
 # Probe every unique /get/cuts/ URL that differs from its full download URL.
 existing=readcsv(D/"CELIKOM-MUSIC-HITMOZ-V2-CANDIDATES-20261201.csv")
 streams={}
 for x in existing:
  u=x.get("stream_url","");dl=x.get("download_url","")
  if u and "/get/cuts/" in u and u!=dl:
   streams.setdefault(u,x)
 stream_rows=[];sem2=asyncio.Semaphore(3)
 async with httpx.AsyncClient(http2=True,proxy=PROXY,follow_redirects=True,
  timeout=httpx.Timeout(60,connect=15),headers={"User-Agent":UA,"Accept":"text/html,*/*","Accept-Language":"ru-RU,ru;q=0.9"}) as client:
  async def probe(url,x):
   async with sem2:
    qid=x.get("query_id","");tid=x.get("hitmoz_track_id","");page=x.get("page_url","")
    a={"query_id":qid,"hitmoz_track_id":tid,"found_artist":x.get("found_artist",""),
      "found_title":x.get("found_title",""),"page_url":page,"stream_url":url,
      "proxy_configured":bool(PROXY),"page_status":"","stream_status":"","stream_error":""}
    try:
     p=await client.get(page,headers={"Referer":BASE});a["page_status"]=p.status_code
     (RAW/f"stream-page-{safe(qid)}-{safe(tid)}.html").write_text(p.text,encoding="utf-8",errors="replace")
    except Exception as e:a["page_status"]="ERROR";a["page_error"]=type(e).__name__+":"+str(e)[:120]
    try:
     async with client.stream("GET",url,headers={"Accept":"audio/*,*/*;q=0.5","Referer":page}) as r:
      a["stream_status"]=r.status_code;a["final_url"]=str(r.url);a["content_type"]=r.headers.get("content-type","")
      if r.status_code==200:
       dest=AUDIO/f"{safe(qid)}_{safe(tid)}_preview.mp3";size=0
       with dest.open("wb") as f:
        async for chunk in r.aiter_bytes(131072):f.write(chunk);size+=len(chunk)
       try:
        mp=MP3(dest);a.update({"downloaded":True,"file_path":str(dest),"bytes":size,
          "duration_ms":round(mp.info.length*1000),"bitrate_bps":getattr(mp.info,"bitrate",None),
          "sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"validation":"MP3 decoder passed; preview endpoint"})
       except Exception as e:a["stream_error"]="invalid_mp3:"+str(e)[:150]
      else:
       body=await r.aread();a["stream_error"]=body[:250].decode("utf-8","replace")
       (RAW/f"stream-error-{safe(qid)}-{safe(tid)}.body").write_bytes(body[:30000])
    except Exception as e:a["stream_error"]=type(e).__name__+":"+str(e)[:160]
    return a
  stream_rows=await asyncio.gather(*(probe(u,x) for u,x in streams.items()))
 summary={"source":"HitMoz v2 targeted second pass","variant_queries":len(variants),
  "variant_results":len(rows),"variant_search_404":sum(1 for x in results if x["status"]==404),
  "variant_search_errors":len(search_errors),"new_exact_rows":sum(1 for x in rows if x["exact_match"]),
  "new_possible_rows":sum(1 for x in rows if x["possible_match"]),
  "unique_stream_preview_urls":len(streams),"stream_attempts":len(stream_rows),
  "stream_successes":sum(1 for x in stream_rows if x.get("downloaded")),
  "stream_403":sum(1 for x in stream_rows if x.get("stream_status")==403),
  "proxy_configured":bool(PROXY),"production_db_touched":False,"other_providers_started":False,
  "query_variant_status":[{"query_id":x["query_id"],"term":x["term"],"status":x["status"],"songs":len(x["songs"]),"error":x["error"]} for x in results],
  "stream_results":stream_rows}
 writecsv(OUT/"variant-results.csv",rows);writecsv(OUT/"stream-probe-results.csv",stream_rows)
 (OUT/"summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
 print("HITMOZ_PASS2 "+json.dumps(summary,ensure_ascii=False))
asyncio.run(main())
