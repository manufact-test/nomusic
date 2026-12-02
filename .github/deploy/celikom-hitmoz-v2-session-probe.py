#!/usr/bin/env python3
import asyncio,json,hashlib
from pathlib import Path
import httpx
from mutagen.mp3 import MP3
D=json.loads(Path("docs/music/CELIKOM-MUSIC-HITMOZ-V2-SESSION-PROBE-INPUT-20261201.json").read_text(encoding="utf-8"))
OUT=Path("hitmoz-v2-session-probe");OUT.mkdir(parents=True,exist_ok=True)
UA="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
async def main():
 result={"input":D,"http2":True,"page":{},"download":{}}
 headers={"User-Agent":UA,"Accept":"text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8","Accept-Language":"ru-RU,ru;q=0.9,en;q=0.8","Sec-Fetch-Dest":"document","Sec-Fetch-Mode":"navigate","Sec-Fetch-Site":"none"}
 async with httpx.AsyncClient(headers=headers,http2=True,follow_redirects=True,timeout=httpx.Timeout(35,connect=10)) as client:
  try:
   page=await client.get(D["page_url"])
   result["page"]={"status":page.status_code,"http_version":page.http_version,"final_url":str(page.url),"content_type":page.headers.get("content-type",""),"cookies":{k:v for k,v in client.cookies.items()}}
   (OUT/"song-page.html").write_text(page.text,encoding="utf-8",errors="replace")
   dlheaders={"User-Agent":UA,"Accept":"audio/ogg,audio/*;q=0.9,application/octet-stream;q=0.8,*/*;q=0.5","Accept-Language":"ru-RU,ru;q=0.9","Referer":str(page.url),"Sec-Fetch-Dest":"audio","Sec-Fetch-Mode":"no-cors","Sec-Fetch-Site":"same-origin"}
   async with client.stream("GET",D["download_url"],headers=dlheaders) as r:
    result["download"]={"status":r.status_code,"http_version":r.http_version,"final_url":str(r.url),"content_type":r.headers.get("content-type",""),"content_length":r.headers.get("content-length","")}
    if r.status_code==200:
     dest=OUT/f"hitmoz_{D['hitmoz_track_id']}.mp3"
     size=0
     with dest.open("wb") as f:
      async for chunk in r.aiter_bytes(131072):
       f.write(chunk);size+=len(chunk)
     try:
      mp=MP3(dest)
      result["download"].update({"downloaded":True,"file_path":str(dest),"bytes":size,"duration_ms":round(mp.info.length*1000),"bitrate_bps":getattr(mp.info,"bitrate",None),"sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"validation":"MP3 decoder passed"})
     except Exception as e:result["download"].update({"downloaded":False,"validation":"invalid_mp3:"+str(e)[:200]})
    else:
     result["download"]["body_prefix"]=(await r.aread())[:500].decode("utf-8","replace")
  except Exception as e:
   result["error"]=type(e).__name__+":"+str(e)[:300]
 (OUT/"summary.json").write_text(json.dumps(result,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
 print(json.dumps(result,ensure_ascii=False))
asyncio.run(main())
