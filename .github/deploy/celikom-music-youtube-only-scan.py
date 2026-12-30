#!/usr/bin/env python3
"""Read-only YouTube-only recovery for the 22 named CELIKOM MANUAL_RECOVERY rows."""
from __future__ import annotations
import csv, hashlib, json, os, re, subprocess, sys, time, unicodedata
from collections import defaultdict
from pathlib import Path
from mutagen.mp3 import MP3

OUT=Path("youtube-only-scan")
DL=OUT/"downloads"
META=OUT/"video_metadata"
for p in (OUT,DL,META): p.mkdir(parents=True,exist_ok=True)
INPUT=Path(os.environ.get("CELIKOM_YOUTUBE_INPUT","docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-INPUT-20261202.json"))
PREV=Path(os.environ.get("CELIKOM_YOUTUBE_PREVIOUS_101_CSV","docs/music/CELIKOM-MUSIC-DYNAMIC-SOURCE-MATCHES-101-20261201.csv"))
PRIOR=Path(os.environ.get("CELIKOM_YOUTUBE_PRIOR_EVIDENCE","docs/music/CELIKOM-MUSIC-YOUTUBE-PRIOR-EVIDENCE-20261202.json"))
READY=Path(os.environ.get("CELIKOM_YOUTUBE_READY_CSV","docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv"))
SC=Path(os.environ.get("CELIKOM_YOUTUBE_SOUNDCLOUD_CSV","docs/music/CELIKOM-MUSIC-SOUNDCLOUD-VALIDATED-AUDIO-CANDIDATES-20261202.csv"))
LIMIT=int(os.environ.get("CELIKOM_YOUTUBE_SEARCH_LIMIT","10"))
RUN=os.environ.get("GITHUB_RUN_ID","local")
ARTIFACT="celikom-youtube-named-backlog-"+RUN

def norm(v):
    v=unicodedata.normalize("NFKC",str(v or "")).casefold().replace("ё","е")
    v=re.sub(r"\s*-\s*topic\b"," ",v)
    v=re.sub(r"\b(official|audio|video|music video|lyrics?|visuali[sz]er|hd|4k|clip)\b"," ",v,flags=re.I)
    return " ".join(re.sub(r"[^\w]+"," ",v,flags=re.UNICODE).split())

def toks(v): return {x for x in norm(v).split() if len(x)>1 and x not in {"the","and","prod"}}
def ratio(a,b):
    aa,bb=toks(a),toks(b)
    return len(aa&bb)/max(len(aa),len(bb)) if aa and bb else 0.0

def clean_title(title,artist):
    s=str(title or "")
    s=re.sub(r"[\[(].{0,80}(official|lyrics?|visuali[sz]er|audio|4k|hd).{0,80}[\])]"," ",s,flags=re.I)
    s=re.sub(r"\s*[-|]\s*(official\s*)?(audio|video|lyrics?|visuali[sz]er)\s*$"," ",s,flags=re.I)
    if artist: s=re.sub(r"^\s*"+re.escape(str(artist).strip())+r"\s*[-–—:|]\s*","",s,flags=re.I)
    return s.strip()

def classify(q,e):
    artist=e.get("artist") or e.get("creator") or e.get("uploader") or e.get("channel") or ""
    artist=re.sub(r"\s*-\s*Topic\s*$","",str(artist),flags=re.I)
    title=str(e.get("title") or "")
    ts=max(ratio(q["title"],clean_title(title,q["artist"])),ratio(q["title"],title))
    ars=ratio(q["artist"],artist) or ratio(q["artist"],title)
    if ts>=.95 and ars>=.50: cls="exact"
    elif (ts>=.85 and ars>=.40) or (ts>=.75 and ars>=.70): cls="strong"
    elif (ts>=.65 and ars>=.35) or (ts>=.85 and ars==0): cls="possible"
    else: cls="nonmatch"
    return cls,round(ts,4),round(ars,4),artist

def command(cmd,timeout):
    try: return subprocess.run(cmd,capture_output=True,text=True,timeout=timeout), ""
    except subprocess.TimeoutExpired: return None,"TIMEOUT after "+str(timeout)+" seconds"
    except Exception as e: return None,type(e).__name__+": "+str(e)[:250]

def parse_json(s):
    s=(s or "").strip()
    if not s: return None
    try: return json.loads(s)
    except Exception:
        for m in reversed(list(re.finditer(r"(?m)^\s*\{",s))):
            try: return json.loads(s[m.start():])
            except Exception: pass
    return None

def read_csv(path):
    if not path.exists(): return []
    with path.open("r",newline="",encoding="utf-8-sig") as f: return list(csv.DictReader(f))

def write_csv(path,rows):
    if not rows: path.write_text("",encoding="utf-8"); return
    fields=list(dict.fromkeys(k for r in rows for k in r))
    with path.open("w",newline="",encoding="utf-8-sig") as f:
        w=csv.DictWriter(f,fieldnames=fields,extrasaction="ignore"); w.writeheader(); w.writerows(rows)

def safe(v):
    return re.sub(r"[^A-Za-z0-9._-]+","_",str(v or "")).strip("._-")[:70] or "item"

def search(q,variant):
    query=(q["artist"]+" "+q["title"]).strip() if variant=="artist_title" else (q["title"]+" "+q["artist"]).strip()
    spec="ytsearch"+str(LIMIT)+":"+query
    cmd=[sys.executable,"-m","yt_dlp","--flat-playlist","--dump-single-json","--skip-download","--no-warnings","--no-progress","--ignore-errors",spec]
    p,err=command(cmd,90)
    if p is None: return [],query,err
    data=parse_json(p.stdout)
    if data is None: return [],query,"SEARCH_ERROR: "+((p.stderr or p.stdout or "no JSON")[-600:])
    entries=data.get("entries") if isinstance(data,dict) else None
    if entries is None and isinstance(data,dict): entries=[data]
    rows=[]
    for n,e in enumerate(entries or [],1):
        if not isinstance(e,dict): continue
        vid=str(e.get("id") or "")
        url=e.get("webpage_url") or e.get("original_url") or e.get("url") or ""
        if vid and (not url or not str(url).startswith("http")): url="https://www.youtube.com/watch?v="+vid
        cls,ts,ars,artist=classify(q,e)
        try: duration=int(float(e.get("duration"))*1000) if e.get("duration") is not None else ""
        except Exception: duration=""
        rows.append({
            "query_id":q["query_id"],"wanted_artist":q["artist"],"wanted_title":q["title"],
            "source_track_ids":";".join(q.get("source_track_ids",[])),
            "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),
            "provider":"youtube","source_pass":"fresh_youtube_search","search_variant":variant,
            "search_query":query,"result_index":n,"provider_track_id":vid,
            "found_artist":artist,"found_title":e.get("title",""),"duration_ms":duration,
            "page_url":url,"download_url":url,"uploader":e.get("uploader") or e.get("channel") or "",
            "upload_date":e.get("upload_date") or "","candidate_class":cls,
            "title_score":ts,"artist_score":ars,
            "status":"candidate_"+cls if cls!="nonmatch" else "nonmatch","error":""
        })
    return rows,query,""

def prior_rows(query_ids):
    rows=[r for r in read_csv(PREV) if str(r.get("provider","")).lower()=="youtube"]
    current=[]
    for r in rows:
        qid=str(r.get("query_id") or "")
        vid=str(r.get("provider_track_id") or "")
        if qid not in query_ids or not vid: continue
        current.append({
            "query_id":qid,"wanted_artist":r.get("wanted_artist",""),"wanted_title":r.get("wanted_title",""),
            "source_track_ids":"","target_yandex_ids":"","provider":"youtube","source_pass":"prior_101_evidence",
            "search_variant":"prior_101","search_query":"","result_index":"","provider_track_id":vid,
            "found_artist":r.get("found_artist",""),"found_title":r.get("found_title",""),
            "duration_ms":r.get("duration_ms",""),"page_url":r.get("page_url",""),
            "download_url":r.get("download_url",""),"uploader":"","upload_date":"",
            "candidate_class":"exact","title_score":1.0,"artist_score":1.0,
            "status":"prior_101_"+str(r.get("status") or "match"),"error":"",
            "prior_status":r.get("status","")
        })
    return rows,current

def extract_info(vid,url,qids):
    p,err=command([sys.executable,"-m","yt_dlp","--dump-single-json","--skip-download","--no-warnings","--no-progress","--no-playlist",url],120)
    if p is None: return None,[],err
    data=parse_json(p.stdout)
    if data is None: return None,[], "METADATA_ERROR: "+((p.stderr or p.stdout or "no JSON")[-700:])
    (META/(safe(vid)+".json")).write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding="utf-8")
    formats=[]
    for f in data.get("formats") or []:
        if str(f.get("acodec") or "none")=="none" or not f.get("url"): continue
        formats.append({
            "video_id":vid,"query_ids":";".join(qids),"page_url":url,
            "format_id":f.get("format_id",""),"ext":f.get("ext",""),
            "format_note":f.get("format_note",""),"abr":f.get("abr",""),
            "asr":f.get("asr",""),"acodec":f.get("acodec",""),
            "vcodec":f.get("vcodec",""),"filesize":f.get("filesize",""),
            "filesize_approx":f.get("filesize_approx",""),"protocol":f.get("protocol",""),
            "audio_url":f.get("url","")
        })
    return data,formats,""

def validate(path):
    if not path.exists() or path.stat().st_size<100000: raise ValueError("file_too_small_or_missing")
    audio=MP3(path); duration=int(round(audio.info.length*1000))
    if duration<30000: raise ValueError("duration_under_30_seconds")
    probe,err=command(["ffprobe","-v","error","-show_entries","format=duration,size,bit_rate:stream=codec_name,codec_type,bit_rate","-of","json",str(path)],60)
    if probe is None or probe.returncode!=0: raise ValueError("ffprobe_failed: "+(err or (probe.stderr if probe else ""))[-250:])
    pdata=json.loads(probe.stdout or "{}")
    if not any(s.get("codec_type")=="audio" and s.get("codec_name")=="mp3" for s in pdata.get("streams",[])):
        raise ValueError("ffprobe_codec_not_mp3")
    dec,derr=command(["ffmpeg","-v","error","-i",str(path),"-f","null","-"],180)
    if dec is None or dec.returncode!=0: raise ValueError("full_decode_failed: "+(derr or (dec.stderr if dec else ""))[-250:])
    return {"bytes":path.stat().st_size,"duration_ms":duration,
            "bitrate_kbps":int(audio.info.bitrate/1000) if audio.info.bitrate else "",
            "sha256":hashlib.sha256(path.read_bytes()).hexdigest(),
            "codec":"mp3","ffprobe_verified":True,"full_decode_verified":True}

def download(c):
    vid=c["video_id"]; qid=c["query_ids"][0]; stem=safe(qid)+"_"+safe(vid)
    template=str(DL/(stem+".%(ext)s"))
    cmd=[sys.executable,"-m","yt_dlp","--no-warnings","--no-progress","--no-playlist",
         "--extract-audio","--audio-format","mp3","--audio-quality","0","--write-info-json",
         "-o",template,c["page_url"]]
    p,err=command(cmd,300)
    files=sorted(DL.glob(stem+"*.mp3"))
    if not files:
        reason=err or ((p.stderr or p.stdout) if p else "yt-dlp download failed")
        return None,"DOWNLOAD_FAILED",str(reason)[-900:]
    path=files[-1]
    try: meta=validate(path)
    except Exception as e: return None,"VALIDATION_FAILED",type(e).__name__+": "+str(e)[:500]
    return {
        "query_ids":c["query_ids"],"query_id":qid,"video_id":vid,"page_url":c["page_url"],
        "wanted_artist":c["wanted_artist"],"wanted_title":c["wanted_title"],
        "found_artist":c.get("found_artist",""),"found_title":c.get("found_title",""),
        "candidate_class":c.get("candidate_class",""),"file_path":str(path),**meta
    },"DOWNLOADED_MP3_VALID",""

def duplicate_refs():
    refs=[]
    for r in read_csv(READY):
        refs.append({"reference_type":"AUDIO_READY","reference_id":r.get("yandex_track_id",""),
                     "artist":r.get("artist",""),"title":r.get("title",""),
                     "duration_ms":r.get("audio_duration_ms",""),"sha256":r.get("audio_sha256","")})
    for r in read_csv(SC):
        refs.append({"reference_type":"SOUNDCLOUD_VALIDATED_CANDIDATE","reference_id":r.get("soundcloud_track_id",""),
                     "artist":r.get("expected_artist") or r.get("provider_artist",""),
                     "title":r.get("provider_title",""),"duration_ms":r.get("duration_ms",""),
                     "sha256":r.get("sha256","")})
    return refs

def duplicate_check(downloads,refs):
    out=[]
    for d in downloads:
        for r in refs:
            exact=bool(d.get("sha256") and r.get("sha256") and d["sha256"]==r["sha256"])
            title_ok=ratio(d.get("wanted_title",""),r.get("title",""))>=.90
            artist_ok=ratio(d.get("wanted_artist",""),r.get("artist",""))>=.50
            try: delta=abs(int(d.get("duration_ms") or 0)-int(r.get("duration_ms") or 0))
            except Exception: delta=None
            if exact: status="EXACT_SHA256_DUPLICATE"
            elif title_ok and artist_ok and delta is not None and delta<=2000:
                status="POSSIBLE_SAME_RECORDING_METADATA_AND_DURATION"
            else: continue
            out.append({"youtube_video_id":d["video_id"],"youtube_page_url":d["page_url"],
                "youtube_artist":d.get("wanted_artist",""),"youtube_title":d.get("wanted_title",""),
                "youtube_duration_ms":d.get("duration_ms",""),"youtube_sha256":d.get("sha256",""),
                "reference_type":r["reference_type"],"reference_id":r["reference_id"],
                "reference_artist":r["artist"],"reference_title":r["title"],
                "reference_duration_ms":r["duration_ms"],"reference_sha256":r["sha256"],
                "duration_delta_ms":delta if delta is not None else "",
                "duplicate_status":status,"action":"RETAIN_BOTH_FOR_REVIEW"})
    return out

def main():
    data=json.loads(INPUT.read_text(encoding="utf-8"))
    queries=data["queries"]; qids={q["query_id"] for q in queries}
    prior_all,prior_current=prior_rows(qids)
    write_csv(OUT/"prior_youtube_evidence.csv",prior_all)
    all_rows=list(prior_current); failures=[]; errors=defaultdict(list); counts=defaultdict(int)
    cmap={}
    for q in queries:
        for variant in ("artist_title","title_artist"):
            rows,query,error=search(q,variant)
            counts[q["query_id"]]+=len(rows); all_rows.extend(rows)
            if error:
                errors[q["query_id"]].append(variant+": "+error)
                failures.append({"query_id":q["query_id"],"wanted_artist":q["artist"],"wanted_title":q["title"],
                    "provider":"youtube","video_id":"","page_url":"","status":"SEARCH_FAILED","reason":variant+": "+error})
            elif not rows:
                failures.append({"query_id":q["query_id"],"wanted_artist":q["artist"],"wanted_title":q["title"],
                    "provider":"youtube","video_id":"","page_url":"","status":"NO_SEARCH_RESULTS",
                    "reason":"No entries for query variant "+variant})
            for r in rows:
                if r["candidate_class"] not in ("exact","strong","possible") or not r["provider_track_id"]: continue
                vid=r["provider_track_id"]
                c=cmap.setdefault(vid,{"video_id":vid,"query_ids":[],"wanted_artist":r["wanted_artist"],
                    "wanted_title":r["wanted_title"],"found_artist":r["found_artist"],"found_title":r["found_title"],
                    "candidate_class":r["candidate_class"],"page_url":r["page_url"],
                    "title_score":r["title_score"],"artist_score":r["artist_score"]})
                if r["query_id"] not in c["query_ids"]: c["query_ids"].append(r["query_id"])
                rank={"exact":3,"strong":2,"possible":1}
                if rank[r["candidate_class"]]>rank[c["candidate_class"]]:
                    for k in ("wanted_artist","wanted_title","found_artist","found_title","candidate_class","page_url","title_score","artist_score"): c[k]=r[k]
            time.sleep(.7)
    for r in prior_current:
        vid=r["provider_track_id"]
        c=cmap.setdefault(vid,{"video_id":vid,"query_ids":[],"wanted_artist":r["wanted_artist"],
            "wanted_title":r["wanted_title"],"found_artist":r["found_artist"],"found_title":r["found_title"],
            "candidate_class":"exact","page_url":r["page_url"],"title_score":1.0,"artist_score":1.0})
        if r["query_id"] not in c["query_ids"]: c["query_ids"].append(r["query_id"])

    candidate_rows=[]; formats=[]; downloads=[]
    for vid,c in cmap.items():
        info,fs,meta_error=extract_info(vid,c["page_url"],c["query_ids"])
        formats.extend(fs); c["audio_format_count"]=len(fs)
        c["audio_urls"]=";".join(f["audio_url"] for f in fs)
        c["metadata_status"]="METADATA_OK" if info else "METADATA_FAILED"
        c["metadata_error"]=meta_error
        result,status,reason=download(c)
        c["download_status"]=status; c["download_error"]=reason
        if result:
            downloads.append(result); c["validated_mp3"]=True
            for k in ("sha256","bytes","duration_ms","file_path"): c[k]=result[k]
        else:
            c["validated_mp3"]=False
            failures.append({"query_id":";".join(c["query_ids"]),"wanted_artist":c["wanted_artist"],
                "wanted_title":c["wanted_title"],"provider":"youtube","video_id":vid,
                "page_url":c["page_url"],"status":status,"reason":reason or meta_error})
        candidate_rows.append(c)

    dups=duplicate_check(downloads,duplicate_refs())
    dupmap=defaultdict(list)
    for r in dups: dupmap[r["youtube_video_id"]].append(r["duplicate_status"])
    for r in downloads:
        r["duplicate_status"]=";".join(sorted(set(dupmap[r["video_id"]]))) if dupmap[r["video_id"]] else "NO_MATCH_FOUND_IN_AUDIO_READY_OR_SOUNDCLOUD"
        r["artifact_name"]=ARTIFACT

    write_csv(OUT/"all_source_matches.csv",all_rows)
    write_csv(OUT/"candidate_videos.csv",candidate_rows)
    write_csv(OUT/"video_audio_formats.csv",formats)
    write_csv(OUT/"downloadable_audio.csv",downloads)
    write_csv(OUT/"failures.csv",failures)
    write_csv(OUT/"duplicate-review.csv",dups)

    bm=defaultdict(list); bc=defaultdict(list); bd=defaultdict(list); bf=defaultdict(list); bfmt=defaultdict(list)
    for r in all_rows:
        if r.get("query_id") in qids: bm[r["query_id"]].append(r)
    for r in candidate_rows:
        for qid in r["query_ids"]: bc[qid].append(r)
    for r in downloads:
        for qid in r["query_ids"]: bd[qid].append(r)
    for r in failures:
        for qid in str(r.get("query_id") or "").split(";"):
            if qid in qids: bf[qid].append(r)
    for r in formats:
        for qid in str(r.get("query_ids") or "").split(";"):
            if qid in qids: bfmt[qid].append(r)

    qsummary=[]
    for q in queries:
        qid=q["query_id"]; cand=bc[qid]; got=bd[qid]; errs=bf[qid]
        qsummary.append({"query_id":qid,"artist":q["artist"],"title":q["title"],
            "source_track_ids":";".join(q.get("source_track_ids",[])),
            "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),
            "search_result_rows":counts[qid],
            "unique_result_video_ids":len({r.get("provider_track_id") for r in bm[qid] if r.get("provider_track_id")}),
            "candidate_video_count":len({r["video_id"] for r in cand}),
            "candidate_video_ids":";".join(dict.fromkeys(r["video_id"] for r in cand)),
            "candidate_page_urls":" | ".join(dict.fromkeys(r["page_url"] for r in cand if r.get("page_url"))),
            "audio_url_count":len({r.get("audio_url") for r in bfmt[qid] if r.get("audio_url")}),
            "audio_urls":" | ".join(dict.fromkeys(r["audio_url"] for r in bfmt[qid] if r.get("audio_url"))),
            "validated_mp3_count":len({r["video_id"] for r in got}),
            "validated_video_ids":";".join(dict.fromkeys(r["video_id"] for r in got)),
            "failure_count":len(errs),
            "failure_summary":" | ".join(dict.fromkeys(str(r.get("status"))+": "+str(r.get("reason",""))[:160] for r in errs)),
            "status":"VALIDATED_MP3_FOUND" if got else ("CANDIDATES_FOUND_DOWNLOAD_BLOCKED" if cand else ("SEARCH_ERROR" if errors[qid] else "NO_EXACT_OR_POSSIBLE_CANDIDATE"))})
    write_csv(OUT/"query-summary.csv",qsummary)

    manual=read_csv(Path(data["source_file"]))
    fields=list(manual[0].keys()) if manual else []
    new_fields=["youtube_named_backlog_query_id","youtube_named_backlog_status","youtube_named_backlog_search_result_rows",
        "youtube_named_backlog_candidate_count","youtube_named_backlog_video_ids","youtube_named_backlog_page_urls",
        "youtube_named_backlog_audio_urls","youtube_named_backlog_validated_mp3_count",
        "youtube_named_backlog_validated_audio_json","youtube_named_backlog_failure_summary",
        "youtube_named_backlog_artifact_refs","youtube_named_backlog_note"]
    for f in new_fields:
        if f not in fields: fields.append(f)
    source_to_q={}
    for q in queries:
        for sr in q.get("source_rows",[]): source_to_q[str(sr.get("source_track_id") or "")]=q["query_id"]
    qby={r["query_id"]:r for r in qsummary}
    for row in manual:
        qid=source_to_q.get(str(row.get("source_track_id") or ""))
        if not qid: continue
        s=qby[qid]; cand=bc[qid]; got=bd[qid]
        pages=[r.get("page_url","") for r in bm[qid] if r.get("page_url")]
        audios=[r.get("audio_url","") for r in bfmt[qid] if r.get("audio_url")]
        row["youtube_named_backlog_query_id"]=qid
        row["youtube_named_backlog_status"]=s["status"]
        row["youtube_named_backlog_search_result_rows"]=str(s["search_result_rows"])
        row["youtube_named_backlog_candidate_count"]=str(s["candidate_video_count"])
        row["youtube_named_backlog_video_ids"]=";".join(dict.fromkeys(r["video_id"] for r in cand))
        row["youtube_named_backlog_page_urls"]=" | ".join(dict.fromkeys(pages))
        row["youtube_named_backlog_audio_urls"]=" | ".join(dict.fromkeys(audios))
        row["youtube_named_backlog_validated_mp3_count"]=str(s["validated_mp3_count"])
        row["youtube_named_backlog_validated_audio_json"]=json.dumps([
            {k:d.get(k) for k in ("video_id","page_url","file_path","bytes","duration_ms","bitrate_kbps","sha256","duplicate_status")}
            for d in got],ensure_ascii=False)
        row["youtube_named_backlog_failure_summary"]=s["failure_summary"]
        row["youtube_named_backlog_artifact_refs"]="run:"+RUN+";artifact_name:"+ARTIFACT
        row["youtube_named_backlog_note"]="YouTube-only named backlog; two query orders; prior 101-pass IDs reused; no other providers, cookies or access-control bypass."
    write_csv(OUT/"updated-manual-recovery.csv",manual)

    total=sum(counts.values())
    summary={"schema":"celikom-youtube-named-backlog-summary/v1","generated_on":"2026-12-02",
        "repository":"manufact-test/nomusic","branch":"main","source_queue_item":7,"source":"YouTube",
        "run_id":RUN,"artifact_name":ARTIFACT,"named_manual_recovery_rows":data["source_manual_recovery_rows"],
        "unique_queries":len(queries),"search_variants_per_query":2,"search_limit_per_variant":LIMIT,
        "search_calls":len(queries)*2,"fresh_search_result_rows":total,
        "unique_fresh_video_ids":len({r.get("provider_track_id") for r in all_rows if r.get("source_pass")=="fresh_youtube_search" and r.get("provider_track_id")}),
        "prior_101_youtube_evidence_rows":len(prior_all),"prior_101_current_scope_evidence_rows":len(prior_current),
        "candidate_video_count":len(candidate_rows),
        "candidate_classes":{c:sum(1 for r in candidate_rows if r.get("candidate_class")==c) for c in ("exact","strong","possible")},
        "audio_format_rows":len(formats),"audio_urls_saved":len({r.get("audio_url") for r in formats if r.get("audio_url")}),
        "validated_mp3_files":len(downloads),"unique_validated_sha256":len({r.get("sha256") for r in downloads}),
        "total_validated_bytes":sum(int(r.get("bytes") or 0) for r in downloads),"failure_rows":len(failures),
        "duplicate_review_rows":len(dups),"providers_started":["youtube"],"other_providers_started":False,
        "unnamed_manual_recovery_rows_searched":0,"synthetic_230_rows_searched":0,
        "production_db_changed":False,"imports_or_approvals_performed":False,
        "requests_tombstones_exceptions_ledger_changed":False,"importable":0,
        "prior_synthetic_230_evidence":json.loads(PRIOR.read_text(encoding="utf-8"))["prior_synthetic_230_pass"],
        "note":"Read-only YouTube-only recovery. No AUDIO_READY promotion or production import."}
    (OUT/"summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")
    files=[]
    for p in sorted(OUT.rglob("*")):
        if p.is_file() and p.name!="manifest.json":
            files.append({"path":str(p.relative_to(OUT)),"bytes":p.stat().st_size,
                "sha256":hashlib.sha256(p.read_bytes()).hexdigest()})
    manifest={"schema":"celikom-youtube-named-backlog-manifest/v1","run_id":RUN,
        "artifact_name":ARTIFACT,"source":"YouTube","source_queue_item":7,"files":files,"summary":summary}
    (OUT/"manifest.json").write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding="utf-8")
    print("FINAL_SUMMARY "+json.dumps(summary,ensure_ascii=False))

if __name__=="__main__": main()
