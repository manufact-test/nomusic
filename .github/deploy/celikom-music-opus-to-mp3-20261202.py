#!/usr/bin/env python3
"""Create MP3 derivatives from three already-collected pinned Opus files."""
from __future__ import annotations
import argparse, csv, hashlib, json, re, subprocess, tempfile, unicodedata, urllib.request
from datetime import datetime, timezone
from pathlib import Path

CANDIDATES = [
 {"id":"144998587","artist":"NEXTIME","title":"СВЕТЛАНА!","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/144998587","size":1674805,"blob":"d05b9e3544e823acc214955f3041f7c3d2bbc3ed","sha256":"708c4f3665f29344d411320810f12b863663d1024a7a86ea11616934e1942efc","duration_ms":96101},
 {"id":"145242788","artist":"паранойя","title":"ALASKA PUFFER 2","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/145242788","size":1751252,"blob":"3fc460141b93ef5fb1c1ce77886e7bb5308ac98d","sha256":"77413a967deffd718b771680b62c9d72e4f0f2730f543de65b85d5e562af0e99","duration_ms":108921},
 {"id":"146150936","artist":"NEXTIME","title":"АНТИСВЕТЛАНА","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/146150936","size":1708187,"blob":"2e34272e5c81bf796304e639bafdb604c51a2c9d","sha256":"134e86e9c08791354c613bdfffb376105602b4a5e2d0a2e0399406682ee10085","duration_ms":98081},
]

def git_blob_sha1(data):
    return hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()

def norm(value):
    value=unicodedata.normalize("NFKC",value or "").casefold().replace("ё","е")
    return " ".join(re.sub(r"[^\w]+"," ",value,flags=re.UNICODE).split())

def probe(path):
    p=subprocess.run(["ffprobe","-v","error","-show_entries","format=duration,bit_rate:format_tags=artist,title:stream=codec_name,codec_type,bit_rate,duration","-of","json",str(path)],check=True,capture_output=True,text=True)
    data=json.loads(p.stdout)
    stream=next((x for x in data.get("streams",[]) if x.get("codec_type")=="audio"),None)
    if not stream: raise RuntimeError("no_audio_stream")
    fmt=data.get("format",{})
    duration=float(stream.get("duration") or fmt.get("duration") or 0)
    bitrate=int(stream.get("bit_rate") or fmt.get("bit_rate") or 0)
    decoded=subprocess.run(["ffmpeg","-nostdin","-v","error","-i",str(path),"-map","0:a:0","-f","null","-"],capture_output=True,text=True)
    if decoded.returncode: raise RuntimeError("full_decode_failed: "+decoded.stderr[-1000:])
    return {"codec":str(stream.get("codec_name") or ""),"duration_ms":round(duration*1000),"bitrate_kbps":round(bitrate/1000) if bitrate else "","tags":fmt.get("tags",{})}

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--output-dir",required=True)
    args=parser.parse_args()
    output=Path(args.output_dir); mp3_dir=output/"mp3_derivatives"; mp3_dir.mkdir(parents=True,exist_ok=True)
    rows=[]
    with tempfile.TemporaryDirectory(prefix="celikom-opus-convert-") as temp:
        temp_dir=Path(temp)
        for c in CANDIDATES:
            url=f"https://raw.githubusercontent.com/{c['repo']}/{c['commit']}/{c['path']}"
            row={"track_id":c["id"],"artist":c["artist"],"title":c["title"],"source_url":url,"source_repo":c["repo"],"source_commit":c["commit"],"source_file":c["path"],"expected_size_bytes":c["size"],"expected_git_blob_sha1":c["blob"],"expected_source_sha256":c["sha256"]}
            try:
                req=urllib.request.Request(url,headers={"User-Agent":"CELIKOM-pinned-opus-converter/1.0"})
                with urllib.request.urlopen(req,timeout=180) as response:
                    data=response.read(); row["http_status"]=response.status
                row["actual_size_bytes"]=len(data)
                row["actual_git_blob_sha1"]=git_blob_sha1(data)
                row["source_git_blob_matches"]=(len(data)==c["size"] and row["actual_git_blob_sha1"]==c["blob"])
                row["source_sha256"]=hashlib.sha256(data).hexdigest()
                row["source_sha256_matches"]=row["source_sha256"]==c["sha256"]
                if not row["source_git_blob_matches"] or not row["source_sha256_matches"]: raise RuntimeError("pinned_source_integrity_mismatch")
                source=temp_dir/(c["id"]+".opus"); source.write_bytes(data)
                original=probe(source)
                row.update({"source_codec":original["codec"],"source_duration_ms":original["duration_ms"],"source_bitrate_kbps":original["bitrate_kbps"],"source_decode_ok":True})
                if original["codec"]!="opus": raise RuntimeError("expected_opus_source")
                target=mp3_dir/(c["id"]+".mp3")
                cmd=["ffmpeg","-nostdin","-y","-v","error","-i",str(source),"-map","0:a:0","-vn","-c:a","libmp3lame","-b:a","192k","-map_metadata","-1","-id3v2_version","3","-write_id3v1","1","-metadata",f"artist={c['artist']}","-metadata",f"title={c['title']}",str(target)]
                subprocess.run(cmd,check=True,capture_output=True,text=True)
                converted=probe(target)
                if converted["codec"]!="mp3": raise RuntimeError("converted_output_not_mp3")
                row.update({"mp3_codec":converted["codec"],"mp3_duration_ms":converted["duration_ms"],"mp3_bitrate_kbps":converted["bitrate_kbps"],"mp3_duration_delta_ms":abs(converted["duration_ms"]-original["duration_ms"]),"mp3_full_decode_ok":True,"mp3_tags":converted.get("tags",{}),"mp3_size_bytes":target.stat().st_size,"mp3_sha256":hashlib.sha256(target.read_bytes()).hexdigest(),"mp3_artifact_path":f"mp3_derivatives/{c['id']}.mp3","conversion_status":"MP3_DERIVATIVE_VALID"})
                if row["mp3_duration_delta_ms"]>500: raise RuntimeError("converted_duration_mismatch")
                if norm(converted.get("tags",{}).get("artist",""))!=norm(c["artist"]) or norm(converted.get("tags",{}).get("title",""))!=norm(c["title"]): raise RuntimeError("converted_id3_tags_mismatch")
            except Exception as exc:
                row["conversion_status"]="FAILED"
                row["error"]=f"{type(exc).__name__}: {exc}"
            rows.append(row); print(json.dumps(row,ensure_ascii=False))
    fields=sorted({key for row in rows for key in row})
    with (output/"results.csv").open("w",encoding="utf-8",newline="") as f:
        writer=csv.DictWriter(f,fieldnames=fields,extrasaction="ignore",lineterminator="\n"); writer.writeheader(); writer.writerows(rows)
    counts={}
    for row in rows: counts[row["conversion_status"]]=counts.get(row["conversion_status"],0)+1
    report={"schema":"celikom-opus-to-mp3-derivatives/v1","generated_at_utc":datetime.now(timezone.utc).isoformat(),"scope":"3 already-collected pinned Opus sources; MP3 derivatives only","encoding":"libmp3lame CBR 192 kbps","original_opus_preserved":True,"no_provider_searches":True,"no_yandex_api_requests":True,"no_database_access":True,"no_database_writes":True,"no_imports":True,"no_approvals":True,"candidate_count":len(rows),"status_counts":counts,"results":rows}
    (output/"report.json").write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    print("CELIKOM_OPUS_CONVERSION_SUMMARY "+json.dumps({"candidate_count":len(rows),"status_counts":counts},ensure_ascii=False))
    return 0 if len(rows)==3 and counts.get("MP3_DERIVATIVE_VALID")==3 else 1

if __name__=="__main__": raise SystemExit(main())
