#!/usr/bin/env python3
"""Publish the completed read-only YouTube artifact into CELIKOM metadata files."""
from __future__ import annotations
import csv, hashlib, json, shutil, sys
from pathlib import Path

src=Path(sys.argv[1])
docs=Path("docs/music")
docs.mkdir(parents=True,exist_ok=True)

def read_csv(path):
    with path.open("r",newline="",encoding="utf-8-sig") as f:
        return list(csv.DictReader(f))

def write_csv(path,rows):
    fields=list(dict.fromkeys(k for r in rows for k in r))
    with path.open("w",newline="",encoding="utf-8-sig") as f:
        w=csv.DictWriter(f,fieldnames=fields,extrasaction="ignore")
        w.writeheader()
        w.writerows(rows)

summary=json.loads((src/"summary.json").read_text(encoding="utf-8"))
assert summary["source"]=="YouTube" and summary["providers_started"]==["youtube"]
assert summary["other_providers_started"] is False
assert summary["named_manual_recovery_rows"]==22 and summary["unique_queries"]==17
assert summary["production_db_changed"] is False and summary["importable"]==0

# One additional YouTube-indexed result was found for q091 via a domain-restricted
# YouTube search. It is a long compilation with the requested track timestamped.
video_id="wSBuQCpeQBg"
page_url="https://www.youtube.com/watch?v="+video_id
timestamp_url=page_url+"&t=1943s"
web_candidate={
    "query_id":"q091","wanted_artist":"CUPSIZE","wanted_title":"ты уебалась головой",
    "source_track_ids":"151855585","target_yandex_ids":"","provider":"youtube",
    "source_pass":"youtube_domain_search_fallback","search_variant":"site_youtube_index",
    "search_query":"site:youtube.com/watch CUPSIZE ты уебалась головой",
    "result_index":"","provider_track_id":video_id,"found_artist":"Гуртик",
    "found_title":"Гоэль слушает- CUPSIZE змп, плм я щас под энергосом, Валентин Стрыкало Кладбище самолётов",
    "duration_ms":"","page_url":timestamp_url,"download_url":timestamp_url,
    "uploader":"Гуртик","upload_date":"2026-05-30","candidate_class":"possible_segment",
    "title_score":"","artist_score":"","status":"POSSIBLE_SEGMENT_IN_COMPILATION",
    "error":"YouTube description identifies CUPSIZE — ты уебалась головой at 32:23 (1943s); compilation, not standalone track."
}
all_rows=read_csv(src/"all_source_matches.csv")
if not any(r.get("provider_track_id")==video_id for r in all_rows):
    all_rows.append(web_candidate)
write_csv(src/"all_source_matches.csv",all_rows)

candidate_rows=read_csv(src/"candidate_videos.csv")
if not any(r.get("video_id")==video_id for r in candidate_rows):
    candidate_rows.append({
        "video_id":video_id,"query_ids":"q091","wanted_artist":"CUPSIZE",
        "wanted_title":"ты уебалась головой","found_artist":"Гуртик",
        "found_title":web_candidate["found_title"],"candidate_class":"possible_segment",
        "page_url":timestamp_url,"title_score":"","artist_score":"",
        "audio_format_count":0,"audio_urls":"","metadata_status":"PAGE_FOUND_BY_YOUTUBE_INDEX",
        "metadata_error":"oEmbed fetch disabled; direct watch-page fetch throttled.",
        "download_status":"BLOCKED_NOT_DOWNLOADED",
        "download_error":"No audio stream URL could be resolved; standard yt-dlp extraction was blocked by YouTube bot verification.",
        "validated_mp3":False,"source_pass":"youtube_domain_search_fallback",
        "segment_start_seconds":1943,"segment_note":"Description timestamp 32:23."
    })
write_csv(src/"candidate_videos.csv",candidate_rows)

failures=read_csv(src/"failures.csv")
if not any(r.get("video_id")==video_id for r in failures):
    failures.append({
        "query_id":"q091","wanted_artist":"CUPSIZE","wanted_title":"ты уебалась головой",
        "provider":"youtube","video_id":video_id,"page_url":timestamp_url,
        "status":"AUDIO_UNAVAILABLE_PAGE_FETCH_THROTTLED",
        "reason":"YouTube-indexed description identifies the track at 32:23 in a compilation. oEmbed fetch was disabled and direct watch-page fetch was throttled; no audio URL resolved."
    })
write_csv(src/"failures.csv",failures)

queries=read_csv(src/"query-summary.csv")
for q in queries:
    if q.get("query_id")=="q091":
        q["candidate_video_count"]="1"
        q["candidate_video_ids"]=video_id
        q["candidate_page_urls"]=timestamp_url
        q["status"]="CANDIDATES_FOUND_DOWNLOAD_BLOCKED"
        q["failure_count"]=str(int(q.get("failure_count") or 0)+1)
        q["failure_summary"]=(q.get("failure_summary","")+" | "+failures[-1]["status"]+": compilation candidate at 32:23; no audio stream").strip(" |")
write_csv(src/"query-summary.csv",queries)

manual=read_csv(src/"updated-manual-recovery.csv")
for row in manual:
    if row.get("youtube_named_backlog_query_id")=="q091":
        row["youtube_named_backlog_status"]="CANDIDATES_FOUND_DOWNLOAD_BLOCKED"
        row["youtube_named_backlog_candidate_count"]="1"
        ids=[x for x in row.get("youtube_named_backlog_video_ids","").split(";") if x]
        if video_id not in ids: ids.append(video_id)
        row["youtube_named_backlog_video_ids"]=";".join(ids)
        urls=[x.strip() for x in row.get("youtube_named_backlog_page_urls","").split("|") if x.strip()]
        if timestamp_url not in urls: urls.append(timestamp_url)
        row["youtube_named_backlog_page_urls"]=" | ".join(urls)
        note="YouTube indexed compilation candidate "+timestamp_url+"; target song segment begins at 32:23; audio stream unavailable."
        row["youtube_named_backlog_failure_summary"]=(row.get("youtube_named_backlog_failure_summary","")+" | "+note).strip(" |")
        row["youtube_named_backlog_note"]=(row.get("youtube_named_backlog_note","")+" "+note).strip()
write_csv(src/"updated-manual-recovery.csv",manual)

summary["youtube_domain_search_additional_candidates"]=1
summary["candidate_video_count"]=len(candidate_rows)
summary["candidate_classes"]["possible_segment"]=1
summary["failure_rows"]=len(failures)
summary["audio_urls_saved"]=0
summary["validated_mp3_files"]=0
summary["note"]="YouTube-only pass closed BLOCKED for current scope: public search metadata found, but YouTube bot verification prevented all audio extraction. One indexed compilation candidate for q091 is retained with a 32:23 timestamp."
(src/"summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")

manifest_files=[]
for p in sorted(src.rglob("*")):
    if p.is_file() and p.name!="manifest.json":
        manifest_files.append({"path":str(p.relative_to(src)),"bytes":p.stat().st_size,
                               "sha256":hashlib.sha256(p.read_bytes()).hexdigest()})
manifest={"schema":"celikom-youtube-named-backlog-manifest/v1",
          "run_id":summary["run_id"],"artifact_name":summary["artifact_name"],
          "source":"YouTube","source_queue_item":7,"files":manifest_files,"summary":summary}
(src/"manifest.json").write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding="utf-8")

mapping={
    "updated-manual-recovery.csv":"CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv",
    "all_source_matches.csv":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-ALL-RESULTS-20261202.csv",
    "candidate_videos.csv":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-CANDIDATES-20261202.csv",
    "failures.csv":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-FAILURES-20261202.csv",
    "query-summary.csv":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-QUERY-SUMMARY-20261202.csv",
    "prior_youtube_evidence.csv":"CELIKOM-MUSIC-YOUTUBE-PRIOR-RESULTS-20261202.csv",
    "summary.json":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-SUMMARY-20261202.json",
    "manifest.json":"CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-MANIFEST-20261202.json",
}
for source,dest in mapping.items():
    shutil.copy2(src/source,docs/dest)
print(json.dumps({"published_files":mapping,"summary":summary},ensure_ascii=False))
