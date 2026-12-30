#!/usr/bin/env python3
import csv,json
from pathlib import Path
D=Path("docs/music")
def J(n): return json.loads((D/n).read_text(encoding="utf-8"))
def C(n):
    with (D/n).open("r",encoding="utf-8-sig",newline="") as f: return list(csv.DictReader(f))
def WJ(n,x): (D/n).write_text(json.dumps(x,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
def WC(n,rows):
    p=D/n
    if not rows: p.write_text("",encoding="utf-8"); return
    h=list(dict.fromkeys(k for r in rows for k in r))
    with p.open("w",encoding="utf-8-sig",newline="") as f:
        w=csv.DictWriter(f,fieldnames=h,extrasaction="ignore"); w.writeheader(); w.writerows(rows)

def main():
    repo="manufact-test/nomusic"
    base=J("CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-20261201.json")
    i1=J("CELIKOM-MUSIC-HITMOS-FKCENSOR-INPUT-20261201.json")
    i2=J("CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-INPUT-20261201.json")
    manual=C("CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv")
    old=[x for x in C("CELIKOM-MUSIC-DYNAMIC-AUDIO-DOWNLOADS-101-20261201.csv") if x.get("provider")=="hitmos_fm" and x.get("query_id") in {"q027","q049","q052","q054","q055"}]
    a1=C("CELIKOM-MUSIC-HITMOS-FKCENSOR-SEARCH-RESULTS-20261201.csv")
    d1=C("CELIKOM-MUSIC-HITMOS-FKCENSOR-DOWNLOADS-20261201.csv")
    a2=C("CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-SEARCH-RESULTS-20261201.csv")
    d2=C("CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-DOWNLOADS-20261201.csv")
    f2=C("CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-FAILURES-20261201.csv")
    queue_path=D/"CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md"; queue=queue_path.read_text(encoding="utf-8")
    inv=J("CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json")
    hp=Path("docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md"); handoff=hp.read_text(encoding="utf-8")
    oldrun,oldart=46694760770,15514322382
    r1,art1=46730649572,15532927867
    r2,art2=46731399172,15531723662
    sha1="aacf8009808634172059ff2164220df027c8e527344b9c1eba0e149d27c6fb8d"
    sha2="3bfb6395f99a3d90fb86d17532fc4be2a5f802b8fdc0942864c997e7ef63f314"
    qsid={str(s):q for q in base["queries"] for s in q.get("source_track_ids",[])}
    qmap={q["query_id"]:q for q in base["queries"]}
    terms={}; counts={}
    for q in i1["queries"]+i2["queries"]: terms[q["query_id"]]=terms.get(q["query_id"],0)+len(q.get("search_terms",[]))
    for x in a1+a2: counts[x["query_id"]]=counts.get(x["query_id"],0)+1
    om={x["query_id"]:x for x in old}; m1={x["query_id"]:x for x in d1}; m2={x["query_id"]:x for x in d2}
    def norm(x,passname,run,art,review=False):
        tid=str(x.get("provider_track_id") or "")
        return {"query_id":x.get("query_id",""),"source_track_ids":x.get("source_track_ids",""),
        "target_yandex_ids":x.get("target_yandex_ids",""),"wanted_artist":x.get("wanted_artist",""),
        "wanted_title":x.get("wanted_title",""),"provider":"hitmos_fm","provider_track_id":tid,
        "found_artist":x.get("found_artist",""),"found_title":x.get("found_title",""),
        "duration_ms":x.get("duration_ms",""),"bitrate_bps":x.get("bitrate",x.get("bitrate_bps","")),
        "bytes":x.get("bytes",""),"sha256":x.get("sha256",""),
        "page_url":x.get("page_url") or "https://rus.hitmos.fm/song/"+tid,
        "download_url":x.get("download_url",""),"file_path":x.get("file_path",""),
        "exact_match":"false" if review else "true","review_only":"true" if review else "false",
        "validation_status":"MP3_VALIDATED_REVIEW_ONLY" if review else "MP3_VALIDATED_EXACT_METADATA_MATCH",
        "scan_pass":passname,"github_run_id":str(run),"artifact_id":str(art),
        "artifact_url":f"https://github.com/{repo}/actions/runs/{run}/artifacts/{art}",
        "downloaded_from":x.get("downloaded_from") or x.get("download_url","")}
    prev=[norm(x,"EXISTING_CORRECTED_101_PASS",oldrun,oldart) for x in old]
    exact=[norm(x,"FKCENSOR_PASS1",r1,art1) for x in d1]
    review=[norm(x,"FKCENSOR_PASS2_REVIEW",r2,art2,True) for x in d2]
    dl=prev+exact+review
    allrows=[{**x,"scan_pass":"FKCENSOR_PASS1","github_run_id":str(r1)} for x in a1]+[{**x,"scan_pass":"FKCENSOR_PASS2","github_run_id":str(r2)} for x in a2]
    cand=[{k:x.get(k,"") for k in ["query_id","source_track_ids","target_yandex_ids","wanted_artist","wanted_title","provider","provider_track_id","found_artist","found_title","duration_ms","bitrate_bps","bytes","sha256","page_url","download_url","file_path","validation_status","exact_match","review_only","scan_pass","github_run_id","artifact_id"]} for x in dl]
    reasons={
      "q026":"11 phrases / 147 deduplicated results; Team Spirit hits belonged to other artists and Серега Пират results had other titles.",
      "q028":"11 phrases / 168 results; Ivan Dorn base Стыцамэн and other remixes appeared, but no SkyOffice Remix match.",
      "q080":"10 phrases / 133 results; no 3 track by Валентин Стрыкало was present.",
      "q092":"13 phrases / 264 results; title-only candidates belonged to unrelated artists (artist overlap 0.5) and were rejected.",
      "q097":"10 phrases / 196 results; GUF tracks were found but not Три нити.",
      "q098":"13 phrases / 124 results; no Подруга by кис-кис match."
    }
    failures=[]
    for x in f2:
        q=qmap[x["query_id"]]
        n1=len(next((z.get("search_terms",[]) for z in i1["queries"] if z["query_id"]==x["query_id"]),[]))
        n2=len(next((z.get("search_terms",[]) for z in i2["queries"] if z["query_id"]==x["query_id"]),[]))
        failures.append({"query_id":x["query_id"],"source_track_ids":";".join(q.get("source_track_ids",[])),
          "target_yandex_ids":";".join(q.get("target_yandex_ids",[])),"artist":q.get("artist",""),"title":q.get("title",""),
          "source_urls":";".join(q.get("source_urls",[])),"yandex_urls":";".join(q.get("yandex_urls",[])),
          "pass1_search_terms":n1,"pass2_search_terms":n2,"total_search_terms":n1+n2,
          "unique_result_rows_after_dedup":counts.get(x["query_id"],0),"status":"NO_VERIFIED_HITMOS_MATCH",
          "reason":reasons.get(x["query_id"],x.get("reason","")),"search_errors":0,"artifact_runs":f"{r1};{r2}"})
    # Enrich 22 named MANUAL_RECOVERY rows.
    extra=["hitmos_fkcensor_query_id","hitmos_fkcensor_status","hitmos_fkcensor_candidate_ids","hitmos_fkcensor_search_passes",
      "hitmos_fkcensor_search_terms_attempted","hitmos_fkcensor_unique_result_rows","hitmos_fkcensor_failure_reason",
      "hitmos_fkcensor_artifact_runs","hitmos_fkcensor_note"]
    mh=list(manual[0].keys())
    for k in extra:
        if k not in mh: mh.append(k)
    updated=0
    for row in manual:
        sid=str(row.get("source_track_id",""))
        if not row.get("artist") or not row.get("title") or sid.startswith("600000001"): continue
        q=qsid.get(sid)
        if not q: continue
        qid=q["query_id"]; ox=om.get(qid); x1=m1.get(qid); x2=m2.get(qid); found=ox or x1 or x2
        if ox:
            status="EXISTING_VALIDATED_MP3_TARGET_MAPPING_AMBIGUOUS"; ids=[str(ox["provider_track_id"])]
            passes=["PREVIOUS_CORRECTED_101_PASS"]; note="Reused prior corrected 101-pass Hitmos MP3; two target Yandex IDs remain possible, so mapping stays manual."
            run,art,pn=oldrun,oldart,"EXISTING_CORRECTED_101_PASS"
        elif x1:
            status="EXACT_MP3_VALIDATED"; ids=[str(x1["provider_track_id"])]; passes=["FKCENSOR_PASS1"]
            note="Exact artist/title match; MP3 passed MP3/size/duration/SHA-256 validation; not imported."
            run,art,pn=r1,art1,"FKCENSOR_PASS1"
        elif x2:
            status="REVIEW_ONLY_MP3_VALIDATED_TITLE_MISMATCH"; ids=[str(x2["provider_track_id"])]; passes=["FKCENSOR_PASS2"]
            note="Review-only: Hitmos result is 9mice — Imya, while source title is imya2. MP3 is valid but title match is not exact; do not promote."
            run,art,pn=r2,art2,"FKCENSOR_PASS2_REVIEW"
        else:
            status="NO_VERIFIED_MATCH"; ids=["11159464","15042435"] if qid=="q092" else []
            passes=["FKCENSOR_PASS1","FKCENSOR_PASS2"]
            note=next((z["reason"] for z in failures if z["query_id"]==qid),"No verified Hitmos candidate after targeted passes.")
            run,art,pn=None,None,None
        row.update({"hitmos_fkcensor_query_id":qid,"hitmos_fkcensor_status":status,
          "hitmos_fkcensor_candidate_ids":";".join(ids),"hitmos_fkcensor_search_passes":";".join(passes),
          "hitmos_fkcensor_search_terms_attempted":str(terms.get(qid,"previous_101_pass_reused")),
          "hitmos_fkcensor_unique_result_rows":str(counts.get(qid,"previous_101_pass_reused")),
          "hitmos_fkcensor_failure_reason":note if status=="NO_VERIFIED_MATCH" else "",
          "hitmos_fkcensor_artifact_runs":str(run) if run else f"{r1};{r2}","hitmos_fkcensor_note":note})
        if found:
            n=norm(found,pn,run,art,bool(x2))
            row.update({"dynamic_audio_query_id":qid,"dynamic_audio_candidate_count":"1","dynamic_audio_providers":"hitmos_fm",
              "dynamic_audio_provider_track_ids":n["provider_track_id"],"dynamic_audio_found_artist_titles":n["found_artist"]+" — "+n["found_title"],
              "dynamic_audio_page_urls":n["page_url"],"dynamic_audio_download_urls":n["download_url"],
              "dynamic_audio_duration_ms":n["duration_ms"],"dynamic_audio_bitrate_bps":n["bitrate_bps"],
              "dynamic_audio_bytes":n["bytes"],"dynamic_audio_sha256":n["sha256"],
              "dynamic_audio_artifact_files":f"run:{run};artifact:{art};{n['file_path']}",
              "dynamic_audio_validation":n["validation_status"]+(";TARGET_YANDEX_MAPPING_AMBIGUOUS" if ox else "")+(";TITLE_MISMATCH_REVIEW_ONLY" if x2 else "")})
        else:
            row["dynamic_audio_query_id"]=qid; row["dynamic_audio_candidate_count"]="0"
            row["dynamic_audio_validation"]="NO_VALIDATED_HITMOS_MP3;SEARCH_COMPLETE;NO_IMPORT"
        append="Hitmos.fm backlog 2026-12-01: "+note
        if "Hitmos.fm backlog 2026-12-01:" not in (row.get("manual_reason") or ""):
            row["manual_reason"]="; ".join(z for z in [row.get("manual_reason",""),append] if z)
        if "dynamic_source_scan_hitmos_fkcensor" not in (row.get("source_type") or ""):
            row["source_type"]="; ".join(z for z in [row.get("source_type",""),"dynamic_source_scan_hitmos_fkcensor"] if z)
        updated+=1
    if updated!=22: raise RuntimeError(f"Expected 22 named rows to update, got {updated}")
    # Durable combined results.
    WC("CELIKOM-MUSIC-HITMOS-FKCENSOR-ALL-RESULTS-20261201.csv",allrows)
    WC("CELIKOM-MUSIC-HITMOS-FKCENSOR-CANDIDATES-20261201.csv",cand)
    WC("CELIKOM-MUSIC-HITMOS-FKCENSOR-DOWNLOADS-20261201.csv",dl)
    WC("CELIKOM-MUSIC-HITMOS-FKCENSOR-FAILURES-20261201.csv",failures)
    WC("CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv",manual)
    receipt={"source":"Hitmos.fm","previous_101_run":oldrun,"previous_101_artifact":oldart,
      "pass1":{"run_id":r1,"artifact_id":art1,"artifact_url":f"https://github.com/{repo}/actions/runs/{r1}/artifacts/{art1}",
        "files":64,"bytes":51257255,"sha256":sha1,"terms":52,"raw_pages":52,"deduplicated_rows":971,"validated_mp3s":5,"retention_days":14},
      "pass2":{"run_id":r2,"artifact_id":art2,"artifact_url":f"https://github.com/{repo}/actions/runs/{r2}/artifacts/{art2}",
        "files":57,"bytes":20994829,"sha256":sha2,"terms":49,"raw_pages":49,"deduplicated_rows":729,"validated_mp3s":1,"retention_days":14},
      "total_raw_pages":101,"note":"Raw HTML and MP3 binaries remain in Actions artifacts; metadata and SHA-256 are committed."}
    summary={"source":"Hitmos.fm","source_status":"CLOSED","named_manual_recovery_rows":22,"unique_queries":17,
      "previous_validated_mp3s_reused":len(prev),"previous_source_rows_covered":sum(len(x.get("source_track_ids","").split(";")) for x in old),
      "new_queries_searched":12,"search_terms":101,"raw_html_pages":101,"deduplicated_result_rows":len(allrows),
      "search_errors":0,"new_exact_mp3s":len(exact),"review_only_mp3s":len(review),"unresolved_queries":len(failures),
      "unnamed_rows_without_artist_title_not_searched":94,"total_available_audio_files":len(dl),
      "production_db_touched":False,"imports_or_approvals":False,"other_providers_started":False,
      "next_queue_item":5,"next_source":"HitMoz","query_stats":[
        {"query_id":q["query_id"],"artist":q.get("artist",""),"title":q.get("title",""),
         "search_terms":terms.get(q["query_id"],0),"deduplicated_rows":counts.get(q["query_id"],0)}
        for q in i1["queries"]]}
    WJ("CELIKOM-MUSIC-HITMOS-FKCENSOR-RECOVERY-SUMMARY-20261201.json",summary)
    WJ("CELIKOM-MUSIC-HITMOS-FKCENSOR-RAW-ARTIFACT-RECEIPTS-20261201.json",receipt)
    report="""# CELIKOM — Hitmos.fm named MANUAL_RECOVERY closeout

Status: CLOSED for 22 named MANUAL_RECOVERY rows (17 unique artist/title queries). The 94 rows without artist/title were not sent as blind searches.

Five previously validated Hitmos MP3s from corrected 101-pass run 46694760770 were reused, not repeated. They cover ten source rows, with two possible target Yandex IDs per track still requiring manual mapping.

New Hitmos-only passes:
- Pass 1: 12 queries, 52 search phrases, 52 raw HTML pages, 971 deduplicated result rows, five exact MP3s validated.
- Pass 2: seven queries, 49 phrases, 49 raw pages, 729 deduplicated result rows, one review-only MP3.
- Total: 101 phrases, 101 raw pages, 1,700 deduplicated results, zero search errors.

Five new exact MP3s:
- Kai Angel, 9mice — щ; Hitmos ID 12274329; 146.469 s; SHA-256 79e881cdb343ab1fc2c143544889403c3765ed4e11b1fa8f9e23b73f24c27df8.
- Zavet — 1; ID 11876503; 204.042 s; SHA-256 0fc5eebf8b8433a9e25f45543ad6d97bb5bd15eeb86b0b280013f35f280ac247.
- Иван Дорн — Синими, Жёлтыми, Красными (Apolo Monkeys Version); ID 10197064; 213.267 s; SHA-256 a0bb9f258d949fa6ff6efb68478c24e631de926b33eb6ac433c9d218be4d470b.
- CUPSIZE — ты уебалась головой; ID 16968405; 145.711 s; SHA-256 1a49a069f3e8a691d6948f0d1dd861b307fc6bcc3e49bbcac4057cac9568bc9b.
- WOKAWÓNA — Он гениален; ID 14134791; 107.755 s; SHA-256 fe3c874b72098af0be5b1a0d923852b8563975c6fce64e0d0cfbe7ffb88f33e6.
All five are 320 kbps MP3s and passed file-size, decoder, duration and SHA-256 checks. No production import was made.

Review-only candidate: source 144713884 expects 9mice — imya2; Hitmos ID 12274348 is 9mice — Imya. Valid MP3, but title mismatch; not promoted.

Six unresolved queries, all preserved in the failure CSV:
- Серега Пират — TEAM SPIRIT (11 phrases, 147 results).
- Иван Дорн — Стыцамэн (SkyOffice Remix) (11, 168); base track and other remixes are not the requested remix.
- Валентин Стрыкало — 3 (10, 133).
- DJ NARODNII — Ты моя... (13, 264); title-only results by unrelated artists were rejected.
- GUF — Три нити (10, 196).
- кис-кис — Подруга (13, 124).

Durable files: ALL-RESULTS (1,700 rows), CANDIDATES (11 audio candidates), DOWNLOADS (11 validated files), FAILURES (six unresolved queries), RECOVERY-SUMMARY, RAW-ARTIFACT-RECEIPTS and updated MANUAL_RECOVERY.

Raw artifacts:
- Pass 1: https://github.com/manufact-test/nomusic/actions/runs/46730649572/artifacts/15532927867 (64 files, 51,257,255 bytes, SHA-256 aacf8009808634172059ff2164220df027c8e527344b9c1eba0e149d27c6fb8d; 14-day retention).
- Pass 2: https://github.com/manufact-test/nomusic/actions/runs/46731399172/artifacts/15531723662 (57 files, 20,994,829 bytes, SHA-256 3bfb6395f99a3d90fb86d17532fc4be2a5f802b8fdc0942864c997e7ef63f314; 14-day retention).
- Previously validated 101-pass audio: https://github.com/manufact-test/nomusic/actions/runs/46694760770/artifacts/15514322382.

All 22 named rows were merged into MANUAL_RECOVERY. The 94 unnamed rows remain for metadata recovery. Previously completed 101/230 scans were not repeated. HitMoz, SoundCloud, YouTube and Yandex API were not started. Production DB, AUDIO_READY, IMPORTABLE, approvals and ledgers were not changed.

Source #4 Hitmos.fm is CLOSED. Next queue item is #5 HitMoz; do not start SoundCloud or YouTube until HitMoz is closed.
"""
    (D/"CELIKOM-MUSIC-HITMOS-FKCENSOR-RECOVERY-REPORT-20261201.md").write_text(report,encoding="utf-8")

    lines=queue.splitlines()
    ix=next((i for i,x in enumerate(lines) if x.startswith("| 4 | ") and "Hitmos.fm" in x),None)
    if ix is None: raise RuntimeError("Hitmos queue row #4 not found")
    lines[ix]="| 4 | Hitmos.fm — rus.hitmos.fm, direct files dwc1.hitmos.fm | **CLOSED — 22 NAMED MANUAL_RECOVERY ROWS ПРОЙДЕНЫ** | 22 named rows / 17 queries. Reused 5 validated MP3s from corrected 101-pass (covering 10 rows with ambiguous target mappings). Remaining 12 queries searched Hitmos-only in two passes: 101 search phrases, 101 raw HTML pages, 1,700 deduplicated result rows, 0 search errors. 5 new exact MP3s validated; 1 review-only MP3; 6 unresolved queries have failure rows. | Do not repeat this Hitmos backlog. Six failures and one review-only candidate are preserved in MANUAL_RECOVERY. 94 rows without artist/title remain outside this search and require metadata recovery. Reopen Hitmos only for a new source snapshot or new evidence. |"
    sec3=next((i for i,x in enumerate(lines) if x.startswith("## 3. Очередь")),None)
    if sec3 is None: raise RuntimeError("Queue section 3 not found")
    lines[sec3:sec3]=[
      "- Hitmos.fm named MANUAL_RECOVERY backlog is now CLOSED: 22 rows / 17 queries. Five previously validated MP3s from corrected 101-pass were reused (cover 10 rows with ambiguous target Yandex mappings); the remaining 12 queries were searched in two Hitmos-only passes.",
      "- New Hitmos passes: 101 search phrases / 101 raw HTML pages / 1,700 deduplicated search rows / 0 search errors. Five new exact MP3s passed validation; one review-only candidate (9mice — Imya vs expected imya2) was retained; six queries remain unresolved with per-query failure rows.",
      "- The six unresolved Hitmos queries and the review-only candidate remain in MANUAL_RECOVERY. The 94 unnamed rows without artist/title were not blindly searched and remain a separate metadata-recovery task.",
      "- Hitmos raw artifacts: runs 46730649572 and 46731399172; audio and raw HTML are in Actions artifacts (14-day retention), with URLs, IDs, sizes, durations and SHA-256 in the repository. No production imports or DB writes."
    ]
    queue="\n".join(lines)+"\n"
    marker="\n## 9. Первый активный шаг следующего чата"
    if marker not in queue: raise RuntimeError("Queue section 9 not found")
    queue=queue.split(marker)[0]+marker+"""

Источник №4 Hitmos.fm CLOSED для всех 22 именованных строк MANUAL_RECOVERY. Не повторять два новых Hitmos-прохода и не перезапускать завершённые 101/230 scans. Шесть неразрешённых запросов и один review-only MP3 сохранены в failure/candidate CSV и MANUAL_RECOVERY.

Следующий пункт очереди — №5 HitMoz. Начать отдельный HitMoz-only проход по тому же именованному остатку; текущие HTTP 403 не считать доказательством отсутствия песен. Использовать только новый обоснованный маршрут, не повторять тот же набор зеркал и запросов. SoundCloud и YouTube не запускать до полного закрытия HitMoz.
"""
    queue_path.write_text(queue,encoding="utf-8")

    proto=inv.setdefault("source_by_source_protocol",{})
    proto.update({"active_source_number":5,"active_source":"HitMoz — следующий пункт очереди; ещё не запускался",
      "last_closed_source_number":4,"last_closed_source_status":"CLOSED",
      "last_closed_source_summary":"Hitmos.fm closed for 22 named MANUAL_RECOVERY rows / 17 queries. Reused 5 previous validated MP3s covering 10 rows with ambiguous target mappings; searched remaining 12 queries with 101 phrases / 101 raw pages / 1,700 deduplicated results; 5 new exact MP3s, 1 review-only MP3, 6 unresolved; 0 search errors.",
      "last_closed_source_run_ids":[r1,r2],"last_closed_source_artifact_ids":[art1,art2],"last_closed_source_manual_recovery_rows":22})
    inv.setdefault("dynamic_audio_sources",{}).setdefault("hitmos_fm",{})["fkcensor_manual_recovery_20261201"]={
      "status":"CLOSED","named_manual_recovery_rows":22,"unique_queries":17,"previous_validated_mp3_files_reused":len(prev),
      "previous_source_rows_covered":sum(len(x.get("source_track_ids","").split(";")) for x in old),
      "new_search_queries":12,"search_terms":101,"raw_html_pages":101,"deduplicated_result_rows":len(allrows),
      "search_errors":0,"new_exact_validated_mp3_files":len(exact),"review_only_validated_mp3_files":len(review),
      "unresolved_queries":len(failures),"unnamed_rows_without_metadata_not_searched":94,
      "pass1_run_id":r1,"pass1_artifact_id":art1,"pass2_run_id":r2,"pass2_artifact_id":art2,
      "production_db_touched":False,"other_providers_started":False}
    newdocs=["docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-ALL-RESULTS-20261201.csv",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-CANDIDATES-20261201.csv",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-DOWNLOADS-20261201.csv",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-FAILURES-20261201.csv",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-RECOVERY-SUMMARY-20261201.json",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-RECOVERY-REPORT-20261201.md",
      "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-RAW-ARTIFACT-RECEIPTS-20261201.json"]
    for name in newdocs:
        if name not in inv.setdefault("files",[]): inv["files"].append(name)
    inv.setdefault("notes",[]).append("2026-12-01: Hitmos.fm backlog of 22 named MANUAL_RECOVERY rows closed after two Hitmos-only passes; see CELIKOM-MUSIC-HITMOS-FKCENSOR-RECOVERY-REPORT-20261201.md. Six failures and one review-only candidate remain documented; no production writes.")
    WJ("CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json",inv)

    marker="## Update 2026-12-01 — Hitmos.fm named MANUAL_RECOVERY backlog"
    if marker not in handoff:
        handoff += """

## Update 2026-12-01 — Hitmos.fm named MANUAL_RECOVERY backlog

Source #4 Hitmos.fm is now CLOSED for the 22 named MANUAL_RECOVERY rows (17 unique queries). The completed 101-position scan was not repeated; five previously validated Hitmos MP3s were reused for ten source rows, with two possible target Yandex IDs per track still requiring manual mapping.

The remaining 12 unresolved queries were searched in two Hitmos-only passes:
- Pass 1: 12 queries, 52 search phrases, 52 raw HTML pages, 971 deduplicated result rows, five exact MP3s validated.
- Pass 2: seven queries, 49 phrases, 49 raw HTML pages, 729 deduplicated result rows, one review-only MP3.
- Combined: 101 phrases, 101 raw pages, 1,700 deduplicated result rows, zero search errors.
- Five new exact matches: q006 (Hitmos 12274329), q008 (11876503), q032 (10197064), q091 (16968405), q100 (14134791).
- Review-only: source 144713884 expects 9mice — imya2; Hitmos 12274348 is 9mice — Imya. Valid MP3, but not an exact title match; do not promote without manual review.
- Six unresolved queries: q026, q028, q080, q092, q097, q098. Their failure reasons and per-query counts are in CELIKOM-MUSIC-HITMOS-FKCENSOR-FAILURES-20261201.csv.
- The other 94 MANUAL_RECOVERY rows have no artist/title and were not sent as blind searches.

All 22 named rows were updated in MANUAL_RECOVERY with Hitmos status, IDs, URLs, durations, sizes, SHA-256, artifact paths, and explicit review/failure notes. Combined search results, candidate/download CSVs, report, summary and artifact receipts are committed in docs/music/.

Artifacts:
- Pass 1 run 46730649572, artifact 15532927867 (64 files, 51,257,255 bytes, SHA-256 aacf8009808634172059ff2164220df027c8e527344b9c1eba0e149d27c6fb8d, 14-day retention).
- Pass 2 run 46731399172, artifact 15531723662 (57 files, 20,994,829 bytes, SHA-256 3bfb6395f99a3d90fb86d17532fc4be2a5f802b8fdc0942864c997e7ef63f314, 14-day retention).
- Prior corrected 101-pass audio run 46694760770, artifact 15514322382.

No HitMoz, SoundCloud, YouTube or Yandex API requests were made in these passes. Production DB, AUDIO_READY, IMPORTABLE, approvals and ledgers were not changed.

The next queue item is #5 HitMoz. Use a new access route for the prior HTTP 403; do not repeat the same mirrors. SoundCloud and YouTube remain untouched until HitMoz is closed.
"""
        hp.write_text(handoff,encoding="utf-8")
    print(json.dumps({"manual_named_rows_updated":updated,"previous_files_reused":len(prev),
      "new_exact_files":len(exact),"review_only_files":len(review),"unresolved_queries":len(failures),
      "combined_search_result_rows":len(allrows),"queue":"Hitmos CLOSED; next HitMoz","production_db_touched":False},ensure_ascii=False))

if __name__=="__main__": main()
