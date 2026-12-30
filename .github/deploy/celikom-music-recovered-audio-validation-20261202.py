#!/usr/bin/env python3
"""Read-only validation of 15 already-collected, pinned CELIKOM audio files."""
from __future__ import annotations
import argparse, csv, hashlib, json, re, subprocess, tempfile, unicodedata, urllib.request
from datetime import datetime, timezone
from pathlib import Path

CANDIDATES = [
 {"id":"40498611","artist":"GONE.Fludd","title":"СКВАД","repo":"Hazzz895/FckCensorData","commit":"10187b7af56f311fe141a3c9b75483798bf0f589","path":"tracks/40498611","size":4240637,"blob":"f901471adb8939be21a22184c6dcb62d8e204cf8"},
 {"id":"57340475","artist":"гнилаялирика","title":"Кодеиновый рай","repo":"Hazzz895/FckCensorData","commit":"10187b7af56f311fe141a3c9b75483798bf0f589","path":"tracks/57340475","size":7982020,"blob":"f082c4d8c2113c56755e8cea0b57f82fadfcf47b"},
 {"id":"103080185","artist":"CUPREOUS","title":"Nicotine","repo":"Hazzz895/FckCensorData","commit":"10187b7af56f311fe141a3c9b75483798bf0f589","path":"tracks/103080185","size":6128115,"blob":"647cb141958bd99668bc12eab018decae69e2ec1"},
 {"id":"106844308","artist":"Роки","title":"Чтобы девочки плакали","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/106844308","size":6146927,"blob":"fe43d0a7034d0a99ec5c7ca79c1f0f57f4e776c7"},
 {"id":"107482028","artist":"Джизус","title":"Твои глаза","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/107482028","size":3798456,"blob":"52131b4643c3960479f39f89a082ce31382e1c1d"},
 {"id":"107827233","artist":"курящих нет","title":"Очнись","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/107827233","size":3779520,"blob":"deac934e74153c33bd27807ae6ff0f601ce47458"},
 {"id":"111888125","artist":"f0lk","title":"крутятся","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/111888125","size":6230885,"blob":"a8686e25de5c833450d7493695b2d8bb6e8c1dce"},
 {"id":"112873872","artist":"LUFNAEL","title":"Выродок трапа","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/112873872","size":6622683,"blob":"56427bc25076458ff9bac193b62e41ed3f5bb9d0"},
 {"id":"126054904","artist":"SLIMUS","title":"Эмбраер","repo":"Hazzz895/FckCensorData","commit":"10187b7af56f311fe141a3c9b75483798bf0f589","path":"tracks/126054904","size":7024956,"blob":"195043606c9bd75f0551c22c82744b4c6aa7c05b"},
 {"id":"131240179","artist":"нэнси холод","title":"Тату","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/131240179","size":4113930,"blob":"b46ffd1f35f4b9bf179746d0a135f3eae7fee3f4"},
 {"id":"132521805","artist":"паранойя","title":"домокун <3","repo":"d1343243423234/FckCensorData","commit":"d897323eaba8fc77333b8f2368b47460f51a79cf","path":"tracks/132521805","size":1577610,"blob":"c7cff71ca55ba03d9a88f96f9476fb828aa05781"},
 {"id":"144998587","artist":"NEXTIME","title":"СВЕТЛАНА!","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/144998587","size":1674805,"blob":"d05b9e3544e823acc214955f3041f7c3d2bbc3ed"},
 {"id":"145242788","artist":"паранойя","title":"ALASKA PUFFER 2","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/145242788","size":1751252,"blob":"3fc460141b93ef5fb1c1ce77886e7bb5308ac98d"},
 {"id":"146150936","artist":"NEXTIME","title":"АНТИСВЕТЛАНА","repo":"kotzillac/FckCensorData","commit":"7789d954c802727e98ae72f1c4929dec590e0d01","path":"tracks/146150936","size":1708187,"blob":"2e34272e5c81bf796304e639bafdb604c51a2c9d"},
 {"id":"108484223","artist":"Элджей","title":"Нелегал","repo":"fcensor-data/FkCensorData_12","commit":"8ac760e34349fb0bdf6b09483e959fb6f00d87e4","path":"tracks/108484223","size":6838775,"blob":"373cf3acd612a48c888bc5cd38d0c62d7ce44db0"},
 {"id":"105628871","artist":"noLuvv.47","title":"РАССВЕТ","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/105628871","size":5821346,"blob":"8fc001f83c9a8997376131d1bf0c14e149301235"},
 {"id":"113903143","artist":"NEEL feat. Logmarin & Nebezao","title":"Заплаканный Лондон","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/113903143","size":5857198,"blob":"20aa66fb5efcade3aa608ebbf81da5d525bd0364"},
 {"id":"116665949","artist":"2kizz","title":"Напиться","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/116665949","size":4940194,"blob":"b91a5c38da36d562563119f2a9bc9845048dad2f"},
 {"id":"72676433","artist":"курящих нет","title":"Hellboy","repo":"seuyh/FckCensorDataAdditional","commit":"ee1a28a535db578ceba4fab2347fb0aafec7646b","path":"tracks/72676433","size":6153248,"blob":"9552b68d8feb6069c168496c533d57440f1b0896"},
]

def git_blob_sha1(data):
    return hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()

def norm(value):
    value=unicodedata.normalize("NFKC", value or "").casefold().replace("ё","е")
    return " ".join(re.sub(r"[^\w]+"," ",value,flags=re.UNICODE).split())

def probe(path):
    p=subprocess.run(["ffprobe","-v","error","-show_entries","format=duration,bit_rate:stream=codec_name,codec_type,bit_rate,duration","-of","json",str(path)],check=True,capture_output=True,text=True)
    data=json.loads(p.stdout)
    stream=next((x for x in data.get("streams",[]) if x.get("codec_type")=="audio"),None)
    if not stream: raise RuntimeError("no_audio_stream")
    fmt=data.get("format",{})
    duration=float(stream.get("duration") or fmt.get("duration") or 0)
    bitrate=int(stream.get("bit_rate") or fmt.get("bit_rate") or 0)
    decoded=subprocess.run(["ffmpeg","-nostdin","-v","error","-i",str(path),"-map","0:a:0","-f","null","-"],capture_output=True,text=True)
    return {"codec":str(stream.get("codec_name") or ""),"duration_ms":round(duration*1000),"bitrate_kbps":round(bitrate/1000) if bitrate else "","decode_ok":decoded.returncode==0,"decode_error":decoded.stderr[-1200:] if decoded.returncode else ""}

def get_tags(path):
    from mutagen import File as MutagenFile
    result={}
    try:
        audio=MutagenFile(str(path),easy=True)
        if audio and audio.tags:
            for key in ("artist","title","album"):
                values=audio.tags.get(key,[])
                if values: result[key]=" / ".join(str(x) for x in values)
    except Exception as exc:
        result["_parse_error"]=f"{type(exc).__name__}: {exc}"
    return result

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--output-dir",required=True)
    args=parser.parse_args()
    output=Path(args.output_dir); output.mkdir(parents=True,exist_ok=True)
    rows=[]; failures=0
    with tempfile.TemporaryDirectory(prefix="celikom-recovered-audio-") as temp:
        temp_dir=Path(temp)
        for c in CANDIDATES:
            url=f"https://raw.githubusercontent.com/{c['repo']}/{c['commit']}/{c['path']}"
            row={"track_id":c["id"],"artist":c["artist"],"title":c["title"],"source_repo":c["repo"],"source_commit":c["commit"],"source_file":c["path"],"source_url":url,"expected_size_bytes":c["size"],"expected_git_blob_sha1":c["blob"]}
            try:
                req=urllib.request.Request(url,headers={"User-Agent":"CELIKOM-pinned-audio-validation/1.0"})
                with urllib.request.urlopen(req,timeout=180) as response:
                    data=response.read(); row["http_status"]=response.status; row["content_type"]=response.headers.get("Content-Type","")
                row["actual_size_bytes"]=len(data)
                row["source_size_matches"]=len(data)==c["size"]
                row["actual_git_blob_sha1"]=git_blob_sha1(data)
                row["source_git_blob_matches"]=row["actual_git_blob_sha1"]==c["blob"]
                row["sha256"]=hashlib.sha256(data).hexdigest()
                if not row["source_size_matches"] or not row["source_git_blob_matches"]: raise RuntimeError("pinned_source_blob_mismatch")
                path=temp_dir/(c["id"]+".audio"); path.write_bytes(data)
                row.update(probe(path)); row["id3_tags"]=get_tags(path)
                row["id3_artist_match"]=norm(row["id3_tags"].get("artist",""))==norm(c["artist"]) if row["id3_tags"].get("artist") else None
                row["id3_title_match"]=norm(row["id3_tags"].get("title",""))==norm(c["title"]) if row["id3_tags"].get("title") else None
                if not row["decode_ok"] or row["duration_ms"]<30000:
                    row["validation_status"]="INVALID_AUDIO"; failures+=1
                elif row["codec"]!="mp3": row["validation_status"]="VALID_AUDIO_NON_MP3_HOLD"
                else: row["validation_status"]="VALID_MP3"
            except Exception as exc:
                row["validation_status"]="FAILED"; row["error"]=f"{type(exc).__name__}: {exc}"; failures+=1
            rows.append(row); print(json.dumps(row,ensure_ascii=False))
    fields=sorted({key for row in rows for key in row})
    with (output/"results.csv").open("w",encoding="utf-8",newline="") as f:
        writer=csv.DictWriter(f,fieldnames=fields,extrasaction="ignore",lineterminator="\n"); writer.writeheader()
        for row in rows:
            flat=dict(row); flat["id3_tags"]=json.dumps(row.get("id3_tags",{}),ensure_ascii=False,sort_keys=True); writer.writerow(flat)
    statuses={}
    for row in rows: statuses[row["validation_status"]]=statuses.get(row["validation_status"],0)+1
    report={"schema":"celikom-pinned-recovered-audio-validation/v1","generated_at_utc":datetime.now(timezone.utc).isoformat(),"scope":"19 already-collected pinned GitHub source files only","no_provider_searches":True,"no_yandex_api_requests":True,"no_database_access":True,"no_database_writes":True,"no_imports":True,"no_approvals":True,"candidate_count":len(rows),"status_counts":statuses,"results":rows}
    (output/"report.json").write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    print("CELIKOM_RECOVERED_AUDIO_SUMMARY "+json.dumps({"candidate_count":len(rows),"status_counts":statuses,"failures":failures},ensure_ascii=False))
    return 1 if failures else 0

if __name__=="__main__": raise SystemExit(main())
