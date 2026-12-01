#!/usr/bin/env python3
"""Reconcile an already-completed CELIKOM dynamic scan artifact; never performs source searches."""
import csv
import hashlib
import json
import os
import re
import shutil
import subprocess
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path.cwd()
DOCS = ROOT / "docs" / "music"
RECOVERED = ROOT / "recovered"
REPACK_META = ROOT / "repack" / "metadata"
RUN_ID = os.environ.get("RECOVERY_RUN_ID", "unknown")
SOURCE_RUN_ID = "46694760770"
SOURCE_RUN_URL = f"https://github.com/manufact-test/nomusic/actions/runs/{SOURCE_RUN_ID}"
RECOVERY_RUN_URL = f"https://github.com/manufact-test/nomusic/actions/runs/{RUN_ID}"


def read_csv(path):
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        return list(reader), list(reader.fieldnames or [])


def write_csv(path, rows, fields):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def split_existing_urls(value):
    if not value:
        return []
    return [x.strip() for x in re.split(r"\s*\|\s*", value) if x.strip()]


def combine_urls(existing, extra):
    out = split_existing_urls(existing)
    seen = set(out)
    for value in extra:
        if value and value not in seen:
            out.append(value)
            seen.add(value)
    return " | ".join(out)


def append_text(existing, note):
    existing = existing or ""
    if not note or note in existing:
        return existing
    return existing + ("; " if existing else "") + note


def sha256_file(path):
    digest = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def probe_mp3(path):
    proc = subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration,bit_rate",
         "-of", "json", str(path)],
        check=True, capture_output=True, text=True,
    )
    fmt = json.loads(proc.stdout).get("format", {})
    return round(float(fmt.get("duration", 0)) * 1000), round(int(fmt.get("bit_rate", 0) or 0) / 1000)


def append_section(path, heading, body):
    old = path.read_text(encoding="utf-8")
    if heading in old:
        return
    path.write_text(old.rstrip() + "\n\n" + heading + "\n\n" + body.strip() + "\n", encoding="utf-8")


def add_unique_field(fields, extra):
    return fields + [x for x in extra if x not in fields]


input_data = read_json(DOCS / "CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-20261201.json")
queries = input_data["queries"]
query_by_id = {q["query_id"]: q for q in queries}
source_to_queries = defaultdict(list)
target_to_queries = defaultdict(list)
for q in queries:
    for source_id in q.get("source_track_ids", []):
        source_to_queries[str(source_id)].append(q)
    for target_id in q.get("target_yandex_ids", []):
        target_to_queries[str(target_id)].append(q)

downloads, download_fields = read_csv(RECOVERED / "downloadable_audio.csv")
raw_matches, raw_fields = read_csv(RECOVERED / "all_source_matches.csv")
summary = read_json(RECOVERED / "summary.json")
manifest = read_json(REPACK_META / "repack-manifest.json")

downloads_by_query = defaultdict(list)
for row in downloads:
    downloads_by_query[row["query_id"]].append(row)
raw_by_query = defaultdict(list)
for row in raw_matches:
    raw_by_query[row["query_id"]].append(row)

downloaded_query_ids = set(downloads_by_query)
resolved_queries = [
    q for q in queries
    if q["query_id"] in downloaded_query_ids and len(q.get("target_yandex_ids", [])) == 1
]
ambiguous_queries = [
    q for q in queries
    if q["query_id"] in downloaded_query_ids and len(q.get("target_yandex_ids", [])) > 1
]
no_audio_queries = [q for q in queries if q["query_id"] not in downloaded_query_ids]
resolved_query_ids = {q["query_id"] for q in resolved_queries}
ambiguous_query_ids = {q["query_id"] for q in ambiguous_queries}
no_audio_query_ids = {q["query_id"] for q in no_audio_queries}

# Verify every downloaded copy against both CSV and repack manifest, then decode with ffprobe.
manifest_by_name = {Path(x["path"]).name: x for x in manifest["audio_files"]}
validated = {}
for row in downloads:
    filename = Path(row["file_path"]).name
    path = RECOVERED / "downloads" / filename
    if not path.is_file():
        raise SystemExit(f"Missing downloaded MP3: {filename}")
    digest = sha256_file(path)
    size = path.stat().st_size
    entry = manifest_by_name.get(filename)
    if not entry:
        raise SystemExit(f"Missing artifact manifest entry: {filename}")
    if digest != row["sha256"] or digest != entry["sha256"]:
        raise SystemExit(f"SHA-256 mismatch: {filename}")
    if size != int(row["bytes"]) or size != int(entry["bytes"]):
        raise SystemExit(f"Byte-size mismatch: {filename}")
    duration_ms, bitrate_kbps = probe_mp3(path)
    validated[filename] = {
        "path": path,
        "sha256": digest,
        "bytes": size,
        "duration_ms": duration_ms,
        "bitrate_kbps": bitrate_kbps,
        "manifest": entry,
    }

if len(downloads) != 93 or len(validated) != 93:
    raise SystemExit(f"Expected 93 verified audio files; got {len(validated)}")
if len(resolved_queries) != 82 or len(ambiguous_queries) != 5 or len(no_audio_queries) != 14:
    raise SystemExit(
        f"Unexpected query split: resolved={len(resolved_queries)}, "
        f"ambiguous={len(ambiguous_queries)}, no_audio={len(no_audio_queries)}"
    )

# 1) Reconcile AUDIO_READY. Keep every distinct downloaded MP3 version for single-target queries.
ready_path = DOCS / "CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv"
ready_old, ready_fields_old = read_csv(ready_path)
ready_old = [r for r in ready_old if not r.get("source_query_id") and not str(r.get("artifact_name", "")).startswith("celikom-dynamic-scan-46694760770-")]
ready_extra = [
    "source_query_id", "source_track_ids", "provider_track_id", "found_artist", "found_title",
    "source_duration_ms", "audio_bitrate_kbps", "target_mapping_status",
    "artifact_name", "artifact_member_path", "artifact_download_url",
]
ready_fields = add_unique_field(ready_fields_old, ready_extra)
ready_rows = [{k: row.get(k, "") for k in ready_fields} for row in ready_old]
existing_ready_ids = {str(r.get("yandex_track_id", "")).strip() for r in ready_rows}
new_ready_rows = []
for row in downloads:
    q = query_by_id[row["query_id"]]
    if len(q.get("target_yandex_ids", [])) != 1:
        continue
    target_id = str(q["target_yandex_ids"][0])
    filename = Path(row["file_path"]).name
    check = validated[filename]
    manifest_entry = check["manifest"]
    provider = row["provider"]
    provider_label = "Hitmos.fm" if provider == "hitmos_fm" else "SoundCloud" if provider == "soundcloud" else provider
    yandex_urls = q.get("yandex_urls", [])
    out = {k: "" for k in ready_fields}
    out.update({
        "yandex_track_id": target_id,
        "artist": q.get("artist") or row.get("wanted_artist", ""),
        "title": q.get("title") or row.get("wanted_title", ""),
        "audio_duration_ms": str(check["duration_ms"]),
        "audio_size_bytes": str(check["bytes"]),
        "audio_sha256": check["sha256"],
        "audio_source_provider": provider_label,
        "source_repository": provider_label,
        "source_commit": "",
        "source_file": f'artifact:{manifest_entry["artifact"]}::{manifest_entry["path"]}',
        "direct_audio_download_url": row.get("download_url", "") if provider == "hitmos_fm" else "",
        "alternate_source_download_url": row.get("download_url", "") if provider != "hitmos_fm" else "",
        "source_track_page_url": row.get("page_url", ""),
        "yandex_track_url": yandex_urls[0] if yandex_urls else f"https://music.yandex.ru/track/{target_id}",
        "celikom_duplicate_check": "NOT_CHECKED",
        "audio_validation": (
            "MP3 decoded by ffprobe; byte size and SHA-256 verified against CSV and artifact manifest; "
            "target Yandex ID remains a single candidate pending independent verification"
        ),
        "status": "AUDIO_READY_PENDING_FINAL_YANDEX_AND_CELIKOM_CHECK",
        "source_query_id": row["query_id"],
        "source_track_ids": ";".join(str(x) for x in q.get("source_track_ids", [])),
        "provider_track_id": row.get("provider_track_id", ""),
        "found_artist": row.get("found_artist", ""),
        "found_title": row.get("found_title", ""),
        "source_duration_ms": row.get("duration_ms", ""),
        "audio_bitrate_kbps": str(check["bitrate_kbps"]),
        "target_mapping_status": "SINGLE_TARGET_ID_CANDIDATE_PENDING_INDEPENDENT_VERIFICATION",
        "artifact_name": manifest_entry["artifact"],
        "artifact_member_path": manifest_entry["path"],
        "artifact_download_url": RECOVERY_RUN_URL,
    })
    new_ready_rows.append(out)

new_ready_ids = {r["yandex_track_id"] for r in new_ready_rows}
if len(new_ready_rows) != 88 or len(new_ready_ids) != 82:
    raise SystemExit(f"Unexpected AUDIO_READY additions: files={len(new_ready_rows)}, ids={len(new_ready_ids)}")
if new_ready_ids & existing_ready_ids:
    raise SystemExit(f"New audio IDs overlap current AUDIO_READY: {sorted(new_ready_ids & existing_ready_ids)}")
ready_rows.extend(new_ready_rows)
write_csv(ready_path, ready_rows, ready_fields)
ready_distinct_ids = len({str(r.get("yandex_track_id", "")).strip() for r in ready_rows if r.get("yandex_track_id")})

# 2) Reconcile MANUAL_RECOVERY. Move 80 resolved records out; retain 5 ambiguous mappings and 14 no-audio queries.
manual_path = DOCS / "CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv"
manual_old, manual_fields = read_csv(manual_path)


def query_for_manual_row(row):
    source_id = str(row.get("source_track_id", "")).strip()
    candidates = source_to_queries.get(source_id, [])
    if len(candidates) == 1:
        return candidates[0]
    target_id = str(row.get("target_yandex_id_candidate", "")).strip()
    candidates = target_to_queries.get(target_id, [])
    if row.get("artist") and row.get("title"):
        candidates = [
            q for q in candidates
            if (q.get("artist", "").strip().casefold() == row["artist"].strip().casefold()
                and q.get("title", "").strip().casefold() == row["title"].strip().casefold())
        ]
    return candidates[0] if len(candidates) == 1 else None


def discovered_urls(query_id):
    values = []
    for item in raw_by_query.get(query_id, []):
        values.extend([item.get("page_url", ""), item.get("download_url", "")])
    for item in downloads_by_query.get(query_id, []):
        values.extend([item.get("page_url", ""), item.get("download_url", "")])
    return values


manual_rows = []
removed_manual_rows = []
represented_query_ids = set()
updated_ambiguous_rows = 0
updated_no_audio_rows = 0
for old in manual_old:
    row = dict(old)
    q = query_for_manual_row(row)
    if q:
        qid = q["query_id"]
        represented_query_ids.add(qid)
        if qid in resolved_query_ids:
            removed_manual_rows.append(row)
            continue
        if qid in ambiguous_query_ids:
            urls = discovered_urls(qid)
            row["source_urls"] = combine_urls(row.get("source_urls", ""), urls)
            artifacts = [
                f'artifact:{validated[Path(x["file_path"]).name]["manifest"]["artifact"]}::'
                f'{validated[Path(x["file_path"]).name]["manifest"]["path"]}'
                for x in downloads_by_query[qid]
            ]
            row["source_files"] = combine_urls(row.get("source_files", ""), artifacts)
            row["source_type"] = append_text(row.get("source_type", ""), "dynamic_audio_found; ambiguous_target_mapping")
            row["manual_reason"] = append_text(
                row.get("manual_reason", ""),
                "Hitmos.fm MP3 downloaded and validated; two target Yandex IDs remain possible"
            )
            row["manual_action"] = (
                "Resolve the play_id mapping between the candidate Yandex IDs. The MP3 is already downloaded "
                "and validated; do not repeat this source search."
            )
            updated_ambiguous_rows += 1
        elif qid in no_audio_query_ids:
            row["source_urls"] = combine_urls(row.get("source_urls", ""), discovered_urls(qid))
            row["source_type"] = append_text(row.get("source_type", ""), "dynamic_source_scan_101")
            row["manual_reason"] = append_text(
                row.get("manual_reason", ""),
                "No valid MP3 was downloaded in the corrected 101-position scan; raw source matches are retained"
            )
            row["manual_action"] = (
                "Continue searching for a downloadable MP3 using the saved source links and raw scan CSV; "
                "do not repeat the same 101 queries."
            )
            updated_no_audio_rows += 1
    manual_rows.append(row)

# Add external audio candidates that were in the 101-query scan but not yet represented in MANUAL_RECOVERY.
added_manual_rows = []
for q in no_audio_queries:
    if q["query_id"] in represented_query_ids:
        continue
    source_ids = [str(x) for x in q.get("source_track_ids", [])]
    target_ids = [str(x) for x in q.get("target_yandex_ids", [])]
    source_id = source_ids[0] if source_ids else ""
    target_id = target_ids[0] if len(target_ids) == 1 else ""
    added = {k: "" for k in manual_fields}
    added.update({
        "source_track_id": source_id,
        "target_yandex_id_candidate": target_id,
        "play_id": target_id if source_id.startswith("990") else "",
        "artist": q.get("artist", ""),
        "title": q.get("title", ""),
        "source_type": q.get("source_kind", "external_audio_candidate"),
        "manual_reason": "No valid MP3 downloaded in corrected 101-position scan; preserve all search results and continue",
        "source_count": str(max(1, len(q.get("source_repositories", [])))),
        "source_repositories": " | ".join(q.get("source_repositories", [])),
        "source_files": "",
        "source_urls": combine_urls("", list(q.get("source_urls", [])) + discovered_urls(q["query_id"])),
        "yandex_url": (q.get("yandex_urls") or [""])[0],
        "manual_action": (
            "Continue searching for a downloadable MP3; all 101-position source matches are saved in "
            "CELIKOM-MUSIC-DYNAMIC-SOURCE-MATCHES-101-20261201.csv."
        ),
    })
    added_manual_rows.append(added)
manual_rows.extend(added_manual_rows)
write_csv(manual_path, manual_rows, manual_fields)
manual_unique_ids = len({str(r.get("source_track_id", "")).strip() for r in manual_rows if r.get("source_track_id")})

if len(removed_manual_rows) not in (0, 80) or len(added_manual_rows) not in (0, 3) or len(manual_rows) != 346:
    raise SystemExit(
        f"Unexpected MANUAL_RECOVERY reconciliation: removed={len(removed_manual_rows)}, "
        f"added={len(added_manual_rows)}, remaining={len(manual_rows)}"
    )

# 3) Produce compact exact ledger and durable copies of every raw result.
exact_map = {}
for row in raw_matches:
    if row.get("status") in ("match", "match_link_only"):
        exact_map[(row.get("provider", ""), row.get("provider_track_id", ""))] = row
for row in downloads:
    exact_map[(row.get("provider", ""), row.get("provider_track_id", ""))] = row
exact_rows = list(exact_map.values())

write_csv(DOCS / "CELIKOM-MUSIC-DYNAMIC-SOURCE-MATCHES-101-20261201.csv", raw_matches, raw_fields)
write_csv(DOCS / "CELIKOM-MUSIC-DYNAMIC-AUDIO-DOWNLOADS-101-20261201.csv", downloads, download_fields)
exact_fields = list(dict.fromkeys(k for row in exact_rows for k in row.keys()))
write_csv(DOCS / "CELIKOM-MUSIC-DYNAMIC-EXACT-SOURCE-MATCHES-101-20261201.csv", exact_rows, exact_fields)

# 4) Update the existing five-case ambiguous play_id ledger with the new verified MP3 details.
ambiguous_path = DOCS / "CELIKOM-MUSIC-PLAYID-MAPPING-AMBIGUOUS-20261201.csv"
ambiguous_old, ambiguous_fields_old = read_csv(ambiguous_path)
ambiguous_extra = [
    "source_query_id", "download_status", "audio_size_bytes", "audio_sha256",
    "audio_duration_ms", "audio_bitrate_kbps", "artifact_name", "artifact_member_path",
    "artifact_download_url",
]
ambiguous_fields = add_unique_field(ambiguous_fields_old, ambiguous_extra)
ambiguous_rows = [{k: r.get(k, "") for k in ambiguous_fields} for r in ambiguous_old]
downloads_by_provider_id = {r.get("provider_track_id", ""): r for r in downloads}
for row in ambiguous_rows:
    provider_id = str(row.get("hitmos_track_id", "")).strip()
    downloaded = downloads_by_provider_id.get(provider_id)
    if not downloaded:
        row["download_status"] = row.get("download_status") or "SOURCE_VARIANT_NOT_DOWNLOADED_IN_CORRECTED_101_SCAN"
        continue
    filename = Path(downloaded["file_path"]).name
    check = validated[filename]
    entry = check["manifest"]
    row["source_query_id"] = downloaded["query_id"]
    row["download_status"] = "DOWNLOADED_MP3_VALID_AND_FFPROBE_VERIFIED"
    row["audio_size_bytes"] = str(check["bytes"])
    row["audio_sha256"] = check["sha256"]
    row["audio_duration_ms"] = str(check["duration_ms"])
    row["audio_bitrate_kbps"] = str(check["bitrate_kbps"])
    row["artifact_name"] = entry["artifact"]
    row["artifact_member_path"] = entry["path"]
    row["artifact_download_url"] = RECOVERY_RUN_URL
write_csv(ambiguous_path, ambiguous_rows, ambiguous_fields)

ambiguous_summary_rows = []
for q in ambiguous_queries:
    for row in downloads_by_query[q["query_id"]]:
        filename = Path(row["file_path"]).name
        check = validated[filename]
        entry = check["manifest"]
        ambiguous_summary_rows.append({
            "query_id": q["query_id"],
            "source_track_ids": ";".join(str(x) for x in q.get("source_track_ids", [])),
            "target_yandex_id_candidates": ";".join(str(x) for x in q.get("target_yandex_ids", [])),
            "yandex_urls": ";".join(q.get("yandex_urls", [])),
            "artist": q.get("artist", ""),
            "title": q.get("title", ""),
            "provider": row.get("provider", ""),
            "provider_track_id": row.get("provider_track_id", ""),
            "found_artist": row.get("found_artist", ""),
            "found_title": row.get("found_title", ""),
            "source_duration_ms": row.get("duration_ms", ""),
            "audio_duration_ms": str(check["duration_ms"]),
            "audio_size_bytes": str(check["bytes"]),
            "audio_sha256": check["sha256"],
            "hitmos_page_url": row.get("page_url", ""),
            "direct_mp3_url": row.get("download_url", ""),
            "artifact_name": entry["artifact"],
            "artifact_member_path": entry["path"],
            "artifact_download_url": RECOVERY_RUN_URL,
            "mapping_status": "AMBIGUOUS_TARGET_ID; KEEP_IN_MANUAL_RECOVERY",
        })
ambiguous_summary_fields = list(ambiguous_summary_rows[0].keys()) if ambiguous_summary_rows else []
write_csv(DOCS / "CELIKOM-MUSIC-DYNAMIC-AMBIGUOUS-MAPPINGS-101-20261201.csv",
          ambiguous_summary_rows, ambiguous_summary_fields)

# 5) Update summary and manifest with the verified reconciliation counts.
provider_downloads = Counter(r["provider"] for r in downloads)
provider_matches = Counter(r["provider"] for r in raw_matches)
hitmos_exact_rows = [
    r for r in raw_matches
    if r.get("provider") == "hitmos_fm" and r.get("status") == "match"
]
hitmos_exact_query_ids = {r["query_id"] for r in hitmos_exact_rows}
hitmos_target_ids = {
    str(tid)
    for q in queries if q["query_id"] in hitmos_exact_query_ids
    for tid in q.get("target_yandex_ids", [])
}
reconciliation = {
    "source_run_id": int(SOURCE_RUN_ID),
    "source_run_url": SOURCE_RUN_URL,
    "recovery_run_id": RUN_ID,
    "recovery_run_url": RECOVERY_RUN_URL,
    "query_count": len(queries),
    "downloaded_queries": len(downloaded_query_ids),
    "single_target_queries_with_audio": len(resolved_queries),
    "ambiguous_target_queries_with_audio": len(ambiguous_queries),
    "queries_without_downloaded_audio": len(no_audio_queries),
    "downloaded_valid_audio_files": len(downloads),
    "downloaded_audio_by_provider": dict(provider_downloads),
    "raw_source_match_rows": len(raw_matches),
    "raw_source_matches_by_provider": dict(provider_matches),
    "hitmos_exact_match_rows": len(hitmos_exact_rows),
    "hitmos_exact_match_queries": len(hitmos_exact_query_ids),
    "hitmos_exact_target_id_candidates": len(hitmos_target_ids),
    "audio_ready_rows_added": len(new_ready_rows),
    "audio_ready_track_ids_added": len(new_ready_ids),
    "audio_ready_total_rows": len(ready_rows),
    "audio_ready_total_distinct_yandex_ids": ready_distinct_ids,
    "manual_recovery_rows_removed": len(removed_manual_rows),
    "manual_recovery_rows_added": len(added_manual_rows),
    "manual_recovery_total_rows": len(manual_rows),
    "manual_recovery_distinct_source_ids": manual_unique_ids,
    "ambiguous_manual_rows_updated": updated_ambiguous_rows,
    "no_audio_manual_rows_updated": updated_no_audio_rows,
    "ffprobe_verified_mp3_files": len(validated),
    "all_sha256_and_size_checks_passed": True,
    "production_db_changed": False,
    "imports_or_approvals_performed": False,
    "exceptions_ledger_changed": False,
}
summary["reconciliation"] = reconciliation
write_json(DOCS / "CELIKOM-MUSIC-DYNAMIC-SCAN-SUMMARY-101-20261201.json", summary)
write_json(DOCS / "CELIKOM-MUSIC-DYNAMIC-REPACK-MANIFEST-101-20261201.json", manifest)

# Also include the exact-match ledger in the downloadable metadata artifact.
shutil.copy2(
    DOCS / "CELIKOM-MUSIC-DYNAMIC-EXACT-SOURCE-MATCHES-101-20261201.csv",
    REPACK_META / "exact_source_matches.csv",
)
shutil.copy2(
    DOCS / "CELIKOM-MUSIC-DYNAMIC-SCAN-SUMMARY-101-20261201.json",
    REPACK_META / "reconciled-summary.json",
)

# 6) Update inventory and external source scan checkpoints.
inventory_path = DOCS / "CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json"
inventory = read_json(inventory_path)
catalogue = inventory.setdefault("catalogue_state", {})
catalogue.update({
    "audio_ready_files": len(ready_rows),
    "audio_ready_distinct_yandex_ids": ready_distinct_ids,
    "manual_recovery_unique_track_ids": manual_unique_ids,
    "manual_recovery_source_records": len(manual_rows),
    "hitmos_fm_full_scan_queries": len(queries),
    "hitmos_fm_full_scan_results": summary.get("provider_result_counts", {}).get("hitmos_fm", 0),
    "hitmos_fm_exact_rows": len(hitmos_exact_rows),
    "hitmos_fm_exact_queries": len(hitmos_exact_query_ids),
    "hitmos_fm_exact_yandex_ids": len(hitmos_target_ids),
    "dynamic_scan_downloaded_audio_files": len(downloads),
    "dynamic_scan_single_target_queries": len(resolved_queries),
    "dynamic_scan_ambiguous_target_queries": len(ambiguous_queries),
    "dynamic_scan_no_audio_queries": len(no_audio_queries),
    "dynamic_scan_raw_source_match_rows": len(raw_matches),
})
external = inventory.setdefault("external_source_discovery", {})
dynamic_sources = external.setdefault("dynamic_audio_sources", {})
hitmos_state = dynamic_sources.setdefault("hitmos_fm", {})
hitmos_state.update({
    "full_scan_queries": len(queries),
    "full_scan_search_results": summary.get("provider_result_counts", {}).get("hitmos_fm", 0),
    "full_scan_exact_metadata_rows": len(hitmos_exact_rows),
    "full_scan_exact_queries": len(hitmos_exact_query_ids),
    "full_scan_exact_target_id_candidates": len(hitmos_target_ids),
    "full_scan_corrected_download_run": SOURCE_RUN_ID,
    "full_scan_corrected_run_status": "success",
    "full_scan_corrected_valid_downloads": provider_downloads.get("hitmos_fm", 0),
    "full_scan_corrected_run_url": SOURCE_RUN_URL,
})
soundcloud_state = dynamic_sources.setdefault("soundcloud", {})
soundcloud_state.update({
    "full_scan_search_results": summary.get("provider_result_counts", {}).get("soundcloud", 0),
    "full_scan_corrected_valid_downloads": provider_downloads.get("soundcloud", 0),
})
youtube_state = dynamic_sources.setdefault("youtube", {})
youtube_state.update({
    "full_scan_search_results": summary.get("provider_result_counts", {}).get("youtube", 0),
    "full_scan_corrected_valid_downloads": provider_downloads.get("youtube", 0),
})
hitmoz_state = dynamic_sources.setdefault("hitmoz", {})
hitmoz_state.update({
    "full_scan_queries": len(queries),
    "full_scan_search_results": summary.get("provider_result_counts", {}).get("hitmoz", 0),
    "full_scan_download_errors": summary.get("errors", 0),
    "full_scan_error_status": "HTTP 403 on all configured mirrors",
})
inventory_notes = inventory.setdefault("notes", [])
new_note = ("Corrected 101-position dynamic scan completed: 93 MP3 files validated (82 Hitmos.fm, 11 SoundCloud); "
             "82 single-target queries moved to AUDIO_READY, five ambiguous mappings retained in MANUAL_RECOVERY, "
             "14 queries had no valid MP3. All raw matches are archived; no production writes.")
if new_note not in inventory_notes:
    inventory_notes.append(new_note)
write_json(inventory_path, inventory)

external_path = DOCS / "CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json"
external_scan = read_json(external_path)
external_scan["latest_dynamic_search"] = reconciliation
write_json(external_path, external_scan)

# 7) Update handoff and source notes with the new durable checkpoint.
status_text = f"""
Full corrected run по 101 позиции завершён успешно: {SOURCE_RUN_URL}

- Hitmos.fm: {summary.get("provider_result_counts", {}).get("hitmos_fm", 0)} результатов; {len(hitmos_exact_rows)} строк exact match по {len(hitmos_exact_query_ids)} запросам; {provider_downloads.get("hitmos_fm", 0)} MP3 скачаны.
- SoundCloud: {summary.get("provider_result_counts", {}).get("soundcloud", 0)} результатов; {provider_downloads.get("soundcloud", 0)} MP3 скачаны.
- YouTube: {summary.get("provider_result_counts", {}).get("youtube", 0)} результатов; скачиваний нет.
- Всего: {len(raw_matches)} сырых строк поиска; {len(downloads)} уникальных MP3; {len(downloaded_query_ids)} запросов с аудио.
- {len(resolved_queries)} запросов имеют один target Yandex ID candidate; {len(ambiguous_queries)} запросов имеют неоднозначный mapping и остаются в MANUAL_RECOVERY; {len(no_audio_queries)} запросов не получили валидный MP3.
- Все {len(validated)} файлов независимо прошли ffprobe; SHA-256 и размер совпали с CSV и repack manifest.
- AUDIO_READY: {len(ready_rows)} файлов / {ready_distinct_ids} разных Yandex ID. Из нового прохода добавлено {len(new_ready_rows)} файлов для {len(new_ready_ids)} target ID candidates.
- MANUAL_RECOVERY: {len(manual_rows)} записей; {len(removed_manual_rows)} восстановленных записей сняты с ручного поиска, {len(added_manual_rows)} отсутствовавших no-audio кандидата добавлены.
- IMPORTABLE остаётся 0 до отдельной проверки Yandex ID и read-only duplicate/status check в CELIKOM.

Большой исходный artifact был разделён без изменения MP3 на три аудио-artifact и один metadata-artifact. Recovery run: {RECOVERY_RUN_URL}. Имена: celikom-dynamic-scan-46694760770-audio-01, -audio-02, -audio-03, -metadata.

Следующий этап: не повторять эти 101 запроса; расширить Hitmos.fm на оставшиеся записи MANUAL_RECOVERY с artist/title, сохранить новые raw results и MP3, отдельно разбирать пять неоднозначных play_id mapping. Production DB, approvals и exceptions ledger не менялись.
"""
handoff_path = ROOT / "docs" / "handoff" / "CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md"
append_section(handoff_path, "## Актуальное состояние после corrected 101-position scan — 1 декабря 2026", status_text)

hitmos_doc = DOCS / "CELIKOM-MUSIC-HITMOS-DYNAMIC-SCAN-20261201.md"
append_section(
    hitmos_doc,
    "## Corrected full scan completed — 1 December 2026",
    f"""
Run: {SOURCE_RUN_URL}

- 101 queries completed.
- Hitmos.fm: {summary.get("provider_result_counts", {}).get("hitmos_fm", 0)} raw results; {len(hitmos_exact_rows)} exact match rows across {len(hitmos_exact_query_ids)} queries; {provider_downloads.get("hitmos_fm", 0)} MP3 files downloaded and validated.
- SoundCloud: {summary.get("provider_result_counts", {}).get("soundcloud", 0)} search results; {provider_downloads.get("soundcloud", 0)} valid MP3 files.
- YouTube: {summary.get("provider_result_counts", {}).get("youtube", 0)} search results; no valid MP3 downloads.
- Total: {len(raw_matches)} raw source-match rows; {len(downloads)} unique valid MP3 files; {len(downloaded_query_ids)} queries with downloaded audio.
- {len(resolved_queries)} queries have one target Yandex ID candidate; {len(ambiguous_queries)} have ambiguous play_id mapping; {len(no_audio_queries)} have no downloaded audio.
- All 93 MP3s passed ffprobe; CSV and manifest byte counts and SHA-256 values match.
- Raw results and downloaded-audio metadata are stored in CELIKOM-MUSIC-DYNAMIC-SOURCE-MATCHES-101-20261201.csv, CELIKOM-MUSIC-DYNAMIC-AUDIO-DOWNLOADS-101-20261201.csv, and CELIKOM-MUSIC-DYNAMIC-EXACT-SOURCE-MATCHES-101-20261201.csv.
- The original artifact was split into three audio artifacts and one metadata artifact in recovery run {RECOVERY_RUN_URL}. No source search was repeated.
- No production DB, imports, approvals, or exceptions ledger changes.
"""
)

discovery_path = DOCS / "CELIKOM-MUSIC-SOURCE-DISCOVERY-20261201.md"
append_section(
    discovery_path,
    "## Corrected 101-position dynamic source scan — 1 December 2026",
    f"""
The corrected full scan is complete: {SOURCE_RUN_URL}

- 101 candidate queries; {len(raw_matches)} raw source-match rows.
- Hitmos.fm returned {summary.get("provider_result_counts", {}).get("hitmos_fm", 0)} results; {len(hitmos_exact_rows)} exact match rows; {provider_downloads.get("hitmos_fm", 0)} validated MP3 downloads.
- SoundCloud returned {summary.get("provider_result_counts", {}).get("soundcloud", 0)} results and produced {provider_downloads.get("soundcloud", 0)} validated MP3 downloads.
- YouTube returned {summary.get("provider_result_counts", {}).get("youtube", 0)} results; no MP3 was downloaded.
- 93 unique MP3 files passed ffprobe and SHA-256/size verification. 82 single-target queries produced 88 AUDIO_READY files; five ambiguous play_id mappings remain in MANUAL_RECOVERY; 14 queries had no valid download.
- AUDIO_READY now contains {len(ready_rows)} files for {ready_distinct_ids} Yandex ID candidates. MANUAL_RECOVERY contains {len(manual_rows)} records. IMPORTABLE remains 0.
- The raw source results, download ledger, exact matches, and split audio artifacts are preserved. No production writes or approvals were made.
"""
)

# Save a machine-readable run summary in the repack metadata artifact as well.
write_json(REPACK_META / "reconciled-summary.json", summary)
write_json(REPACK_META / "reconciliation.json", reconciliation)

print(json.dumps({
    "source_run_id": SOURCE_RUN_ID,
    "recovery_run_id": RUN_ID,
    "queries": len(queries),
    "raw_source_matches": len(raw_matches),
    "downloads": len(downloads),
    "downloaded_by_provider": dict(provider_downloads),
    "resolved_queries": len(resolved_queries),
    "ambiguous_queries": len(ambiguous_queries),
    "no_audio_queries": len(no_audio_queries),
    "ready_added": len(new_ready_rows),
    "ready_total": len(ready_rows),
    "ready_unique_yandex_ids": ready_distinct_ids,
    "manual_removed": len(removed_manual_rows),
    "manual_added": len(added_manual_rows),
    "manual_total": len(manual_rows),
    "ffprobe_verified": len(validated),
    "exact_ledger_rows": len(exact_rows),
    "recovery_run_url": RECOVERY_RUN_URL,
}, ensure_ascii=False))
