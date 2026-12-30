#!/usr/bin/env python3
import json, hashlib, re
from pathlib import Path
import requests
from mutagen.mp3 import MP3
OUT=Path("hitmoz-v2-probe"); OUT.mkdir(parents=True,exist_ok=True)
data=json.loads(Path("docs/music/CELIKOM-MUSIC-HITMOZ-V2-PROBE-INPUT-20261201.json").read_text(encoding="utf-8"))
q=data["query"]
headers={"User-Agent":"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36","Accept":"application/json,text/plain,*/*","Accept-Language":"ru-RU,ru;q=0.9,en;q=0.8","Referer":"https://bakha.me/hitmoz/docs"}
s=requests.Session(); s.headers.update(headers)
result={"source":"HitMoz v2 public API","query":q,"api_url":"https://bakha.me/hitmoz/search","api_status":None,"api_content_type":"","api_error":"","songs":[],"download_attempts":[]}
try:
 r=s.get("https://bakha.me/hitmoz/search",params={"q":q["artist"]+" "+q["title"],"limit":48},timeout=(10,35))
 result["api_status"]=r.status_code; result["api_content_type"]=r.headers.get("content-type",""); result["api_final_url"]=r.url
 result["api_headers"]={k:v for k,v in r.headers.items() if k.lower() in {"server","via","cache-control","x-cache","cf-ray"}}
 (OUT/"api-response.json").write_text(r.text,encoding="utf-8",errors="replace")
 if r.status_code==200:
  payload=r.json(); songs=payload.get("songs") or []
  result.update({"api_success":payload.get("success"),"api_source":payload.get("source"),"api_count":payload.get("count"),"api_cached":payload.get("cached"),"api_took_ms":payload.get("took_ms")})
  def norm(x):
   x=str(x or "").casefold().replace("ё","е")
   return " ".join(re.sub(r"[^0-9a-zа-я]+"," ",x).split())
  def score(song):
   tt=set(norm(q["title"]).split()); ft=set(norm(song.get("title")).split())
   at=set(norm(q["artist"]).split()); fa=set(norm(song.get("artist")).split())
   ts=len(tt&ft)/max(len(tt),len(ft)) if tt and ft else 0
   ars=len(at&fa)/max(len(at),len(fa)) if at and fa else 0
   return ts,ars
  ranked=[]
  for song in songs:
   ts,ars=score(song)
   row={k:song.get(k) for k in ["id","title","artist","duration","seconds","download","stream","link","cover"]}
   row.update({"title_score":round(ts,4),"artist_score":round(ars,4),"exact":bool((ts>=0.95 and ars>=0.5) or (ts>=0.85 and ars>=0.75))})
   result["songs"].append(row)
   if row["exact"] and row.get("download"): ranked.append(row)
  ranked.sort(key=lambda x:(-x["title_score"],-x["artist_score"]))
  for song in ranked[:3]:
   url=song["download"]
   attempt={"hitmoz_track_id":song["id"],"title":song["title"],"artist":song["artist"],"download_url":url}
   try:
    dh={"User-Agent":headers["User-Agent"],"Accept":"audio/ogg,audio/*;q=0.9,application/octet-stream;q=0.8,*/*;q=0.5","Accept-Language":headers["Accept-Language"],"Referer":song.get("link") or "https://ru.hitmox.com/"}
    dr=s.get(url,headers=dh,stream=True,timeout=(12,60),allow_redirects=True)
    attempt.update({"status":dr.status_code,"final_url":dr.url,"content_type":dr.headers.get("content-type",""),"content_length":dr.headers.get("content-length","")})
    if dr.status_code==200:
     dest=OUT/f"q027_hitmoz_{song['id']}.mp3"
     with dest.open("wb") as f:
      for chunk in dr.iter_content(128*1024):
       if chunk:f.write(chunk)
     try:
      mp3=MP3(dest); duration=int(round(mp3.info.length*1000))
      attempt.update({"downloaded":True,"file_path":str(dest),"bytes":dest.stat().st_size,"duration_ms":duration,"bitrate_bps":getattr(mp3.info,"bitrate",None),"sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"validation":"MP3 decoder passed"})
     except Exception as e: attempt.update({"downloaded":False,"validation":"invalid_mp3:"+str(e)[:160]})
    else: attempt["body_prefix"]=dr.text[:300] if "text" in dr.headers.get("content-type","") else ""
    dr.close()
   except Exception as e: attempt.update({"downloaded":False,"error":type(e).__name__+":"+str(e)[:180]})
   result["download_attempts"].append(attempt)
 else: result["api_error"]=r.text[:1000]
except Exception as e: result["api_error"]=type(e).__name__+":"+str(e)[:300]
(OUT/"probe-summary.json").write_text(json.dumps(result,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
print(json.dumps(result,ensure_ascii=False))
