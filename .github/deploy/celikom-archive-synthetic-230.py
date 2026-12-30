#!/usr/bin/env python3
"""Archive and reconcile the completed CELIKOM synthetic-230 dynamic scan."""
from __future__ import annotations
import argparse, csv, hashlib, json, shutil
from collections import Counter, defaultdict
from datetime import datetime, timezone
from pathlib import Path

RUN_ID = "46703879342"
RUN_URL = f"https://github.com/manufact-test/nomusic/actions/runs/{RUN_ID}"
ARTIFACT_IDS = {
    "metadata": 15519127770, "audio-01": 15518942867, "audio-02": 15519846033,
    "audio-03": 15518658268, "audio-04": 15520195760, "audio-05": 15518848165,
    "audio-06": 15518538432, "audio-07": 15520435561, "audio-08": 15520020981,
}
RAW_MAP = {
    "all_source_matches.csv": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-ALL-SOURCE-MATCHES-20261201.csv",
    "downloadable_audio.csv": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-DOWNLOADABLE-AUDIO-20261201.csv",
    "exact_source_matches.csv": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-EXACT-SOURCE-MATCHES-20261201.csv",
    "repack-manifest.json": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-REPACK-MANIFEST-20261201.json",
    "summary.json": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-SUMMARY-20261201.json",
    "yandex-enriched-input.json": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-ENRICHED-INPUT-20261201.json",
    "yandex-id-candidates.csv": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-ID-CANDIDATES-20261201.csv",
    "yandex-search-status.csv": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-SEARCH-STATUS-20261201.csv",
    "yandex-search-summary.json": "CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-SEARCH-SUMMARY-20261201.json",
}
MANUAL_NAME = "CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv"
INVENTORY_NAME = "CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json"
EXTERNAL_NAME = "CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json"
SUMMARY_NAME = "CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-SUMMARY-20261201.json"
REPORT_NAME = "CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-20261201.md"
CANDIDATES_NAME = "CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv"
RECEIPT_NAME = "CELIKOM-MUSIC-SYNTHETIC-230-ARTIFACT-RECEIPT-20261201.json"

def read_json(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))

def read_csv(path):
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        return reader.fieldnames or [], list(reader)

def write_csv(path, fields, rows):
    with path.open("w", encoding="utf-8", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)

def append_once(existing, note):
    existing = (existing or "").strip()
    return existing if note in existing else (f"{existing}; {note}" if existing else note)

def join_values(values):
    return " || ".join(str(v) for v in values if v not in (None, ""))

def sha256_file(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", default=".")
    parser.add_argument("--artifact-root", required=True)
    args = parser.parse_args()
    root = Path(args.repo_root).resolve()
    artifact_root = Path(args.artifact_root).resolve()
    music = root / "docs" / "music"

    metadata_dirs = [p for p in artifact_root.iterdir() if p.is_dir() and p.name.endswith("-metadata")]
    if len(metadata_dirs) != 1:
        raise SystemExit(f"Expected one metadata artifact directory, found {len(metadata_dirs)}")
    metadata_dir = metadata_dirs[0]
    for name in RAW_MAP:
        if not (metadata_dir / name).is_file():
            raise SystemExit(f"Missing raw metadata file: {name}")

    manifest = read_json(metadata_dir / "repack-manifest.json")
    enriched = read_json(metadata_dir / "yandex-enriched-input.json")
    if str(manifest.get("run_id")) != RUN_ID or int(manifest.get("audio_file_count", -1)) != 226:
        raise SystemExit("Unexpected run ID or audio-file count in repack manifest")
    manifest_files = manifest.get("audio_files", [])
    if len(manifest_files) != 226:
        raise SystemExit(f"Expected 226 manifest entries, got {len(manifest_files)}")

    verified, missing, mismatches = [], [], []
    manifest_by_basename = {}
    total_bytes = 0
    for item in manifest_files:
        path = artifact_root / item["artifact_name"] / item["path"]
        if not path.is_file():
            missing.append(f'{item["artifact_name"]}/{item["path"]}')
            continue
        size = path.stat().st_size
        digest = sha256_file(path)
        total_bytes += size
        if size != int(item["bytes"]) or digest != item["sha256"]:
            mismatches.append(item["path"])
            continue
        verified.append(item)
        basename = Path(item["path"]).name
        if basename in manifest_by_basename:
            raise SystemExit(f"Duplicate manifest audio basename: {basename}")
        manifest_by_basename[basename] = item
    if missing or mismatches or len(verified) != 226:
        raise SystemExit(f"Audio verification failed: verified={len(verified)}, missing={len(missing)}, mismatches={len(mismatches)}")

    _, downloads = read_csv(metadata_dir / "downloadable_audio.csv")
    _, all_matches = read_csv(metadata_dir / "all_source_matches.csv")
    _, exact_matches = read_csv(metadata_dir / "exact_source_matches.csv")
    _, yandex_status = read_csv(metadata_dir / "yandex-search-status.csv")
    if len(downloads) != 226 or len(all_matches) != 6686 or len(exact_matches) != 241:
        raise SystemExit(f"Unexpected raw counts: downloads={len(downloads)}, all={len(all_matches)}, exact={len(exact_matches)}")
    if len(yandex_status) != 229 or Counter(r.get("http_status", "") for r in yandex_status) != Counter({"451": 229}):
        raise SystemExit("Expected 229 Yandex HTTP 451 rows")

    queries = enriched.get("queries", [])
    if len(queries) != 229 or int(enriched.get("source_track_ids_count", 0)) != 230:
        raise SystemExit("Expected 229 unique queries / 230 synthetic source IDs")
    query_by_id, source_to_query = {}, {}
    for q in queries:
        qid = q["query_id"]
        query_by_id[qid] = q
        if q.get("target_yandex_ids"):
            raise SystemExit(f"Unverified target Yandex IDs unexpectedly present in {qid}")
        for sid in q.get("source_track_ids", []):
            sid = str(sid)
            if sid in source_to_query:
                raise SystemExit(f"Duplicate synthetic source ID: {sid}")
            source_to_query[sid] = qid
    if len(source_to_query) != 230:
        raise SystemExit(f"Expected 230 unique source IDs, got {len(source_to_query)}")

    candidates_by_query = defaultdict(list)
    candidate_rows = []
    for item in downloads:
        qid = item["query_id"]
        if qid not in query_by_id:
            raise SystemExit(f"Unknown download query: {qid}")
        basename = Path(item.get("file_path", "")).name
        manifest_item = manifest_by_basename.get(basename)
        if not manifest_item:
            raise SystemExit(f"Download missing from manifest: {basename}")
        if int(item["bytes"]) != int(manifest_item["bytes"]) or item["sha256"] != manifest_item["sha256"]:
            raise SystemExit(f"Download CSV / manifest mismatch: {basename}")
        q = query_by_id[qid]
        source_ids = [str(x) for x in q.get("source_track_ids", [])]
        for sid in source_ids:
            candidate_rows.append({
                "source_track_id": sid, "query_id": qid,
                "source_track_ids_json": json.dumps(source_ids, ensure_ascii=False),
                "artist": q.get("artist", ""), "title": q.get("title", ""),
                "provider": item.get("provider", ""), "provider_track_id": item.get("provider_track_id", ""),
                "found_artist": item.get("found_artist", ""), "found_title": item.get("found_title", ""),
                "duration_ms": item.get("duration_ms", ""), "match_score": item.get("match_score", ""),
                "page_url": item.get("page_url", ""), "download_url": item.get("download_url", ""),
                "file_path": item.get("file_path", ""), "artifact_name": manifest_item["artifact_name"],
                "artifact_relative_path": manifest_item["path"], "bytes": item.get("bytes", ""),
                "sha256": item.get("sha256", ""), "bitrate_bps": item.get("bitrate", ""),
                "downloaded_from": item.get("downloaded_from", ""),
                "source_repositories": join_values(q.get("source_repositories", [])),
                "source_urls": join_values(q.get("source_urls", [])),
                "scanner_status": item.get("status", ""), "manifest_sha256_size_verified": "true",
            })
        candidates_by_query[qid].append(item)
    if len(candidate_rows) != 226 or len(candidates_by_query) != 212:
        raise SystemExit(f"Unexpected candidate mapping: rows={len(candidate_rows)}, queries={len(candidates_by_query)}")

    raw_destinations = []
    for source_name, dest_name in RAW_MAP.items():
        dest = music / dest_name
        shutil.copy2(metadata_dir / source_name, dest)
        raw_destinations.append(f"docs/music/{dest_name}")

    candidates_path = music / CANDIDATES_NAME
    candidate_fields = [
        "source_track_id", "query_id", "source_track_ids_json", "artist", "title", "provider",
        "provider_track_id", "found_artist", "found_title", "duration_ms", "match_score",
        "page_url", "download_url", "file_path", "artifact_name", "artifact_relative_path",
        "bytes", "sha256", "bitrate_bps", "downloaded_from", "source_repositories", "source_urls",
        "scanner_status", "manifest_sha256_size_verified",
    ]
    write_csv(candidates_path, candidate_fields, candidate_rows)

    manual_path = music / MANUAL_NAME
    manual_fields, manual_rows = read_csv(manual_path)
    dynamic_fields = [
        "dynamic_audio_query_id", "dynamic_audio_candidate_count", "dynamic_audio_providers",
        "dynamic_audio_provider_track_ids", "dynamic_audio_found_artist_titles", "dynamic_audio_page_urls",
        "dynamic_audio_download_urls", "dynamic_audio_duration_ms", "dynamic_audio_bitrate_bps",
        "dynamic_audio_bytes", "dynamic_audio_sha256", "dynamic_audio_artifact_files", "dynamic_audio_validation",
    ]
    for field in dynamic_fields:
        if field not in manual_fields:
            manual_fields.append(field)
    manual_index = {}
    for row in manual_rows:
        sid = str(row.get("source_track_id", "")).strip()
        if sid in manual_index:
            raise SystemExit(f"Duplicate MANUAL_RECOVERY source ID: {sid}")
        manual_index[sid] = row

    updated = with_audio = without_audio = 0
    for sid, qid in source_to_query.items():
        row = manual_index.get(sid)
        if row is None:
            raise SystemExit(f"Synthetic ID missing from MANUAL_RECOVERY: {sid}")
        q = query_by_id[qid]
        items = candidates_by_query.get(qid, [])
        updated += 1
        if items: with_audio += 1
        else: without_audio += 1
        row["dynamic_audio_query_id"] = qid
        row["dynamic_audio_candidate_count"] = str(len(items))
        row["dynamic_audio_providers"] = join_values(sorted({x.get("provider", "") for x in items}))
        row["dynamic_audio_provider_track_ids"] = join_values([f'{x.get("provider", "")}:{x.get("provider_track_id", "")}' for x in items])
        row["dynamic_audio_found_artist_titles"] = join_values([f'{x.get("found_artist", "")} — {x.get("found_title", "")}' for x in items])
        row["dynamic_audio_page_urls"] = join_values([x.get("page_url", "") for x in items])
        row["dynamic_audio_download_urls"] = join_values([x.get("download_url", "") for x in items])
        row["dynamic_audio_duration_ms"] = join_values([x.get("duration_ms", "") for x in items])
        row["dynamic_audio_bitrate_bps"] = join_values([x.get("bitrate", "") for x in items])
        row["dynamic_audio_bytes"] = join_values([x.get("bytes", "") for x in items])
        row["dynamic_audio_sha256"] = join_values([x.get("sha256", "") for x in items])
        artifact_paths = []
        for x in items:
            m = manifest_by_basename[Path(x["file_path"]).name]
            artifact_paths.append(f'{m["artifact_name"]}/{m["path"]}')
        row["dynamic_audio_artifact_files"] = join_values(artifact_paths)
        row["dynamic_audio_validation"] = (
            "scanner=downloaded_mp3_valid; manifest_size_sha256=verified"
            if items else "no_valid_mp3_downloaded_in_run_46703879342"
        )
        row["manual_reason"] = append_once(
            row.get("manual_reason", ""),
            f"synthetic_230_dynamic_scan_audio_candidates={len(items)}; Yandex_public_API_HTTP_451; real_Yandex_Track_ID_unresolved",
        )
        row["manual_action"] = (
            "Recover a real Yandex Track ID through FkCensorData album tracklists and other public catalogues; "
            "retain all provider audio variants; keep in MANUAL_RECOVERY until the real Yandex Track ID is independently verified."
        )
        if not row.get("artist"): row["artist"] = q.get("artist", "")
        if not row.get("title"): row["title"] = q.get("title", "")

    if updated != 230 or with_audio != 212 or without_audio != 18 or len(manual_rows) != 346:
        raise SystemExit(f"Unexpected MANUAL_RECOVERY merge: updated={updated}, with_audio={with_audio}, without_audio={without_audio}, total={len(manual_rows)}")
    write_csv(manual_path, manual_fields, manual_rows)

    receipt = {
        "generated_at_utc": datetime.now(timezone.utc).isoformat(),
        "workflow_run_id": RUN_ID, "workflow_run_url": RUN_URL, "artifact_ids": ARTIFACT_IDS,
        "metadata_artifact_directory": metadata_dir.name, "metadata_raw_files": raw_destinations,
        "audio_artifact_count": 8, "audio_file_count": len(verified), "audio_bytes_verified": total_bytes,
        "manifest_sha256_size_verified_files": len(verified), "missing_audio_files": 0, "audio_hash_or_size_mismatches": 0,
        "download_rows": len(downloads), "raw_source_match_rows": len(all_matches), "exact_source_match_rows": len(exact_matches),
        "yandex_queries_http_451": len(yandex_status), "synthetic_source_ids_enriched": updated,
        "synthetic_source_ids_with_audio": with_audio, "synthetic_source_ids_without_audio": without_audio,
        "audio_candidates_csv": f"docs/music/{CANDIDATES_NAME}", "manual_recovery_csv": f"docs/music/{MANUAL_NAME}",
        "audio_binary_policy": "MP3 binaries are not committed to git; direct provider URLs, provider IDs, sizes, durations, bitrates, SHA-256 values and original artifact paths are preserved in candidate CSV and MANUAL_RECOVERY.",
    }
    (music / RECEIPT_NAME).write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    inventory_path = music / INVENTORY_NAME
    inventory = read_json(inventory_path)
    inventory_files = inventory.setdefault("files", [])
    for p in raw_destinations + [f"docs/music/{CANDIDATES_NAME}", f"docs/music/{RECEIPT_NAME}"]:
        if p not in inventory_files: inventory_files.append(p)
    state = inventory.setdefault("catalogue_state", {})
    state.update({
        "synthetic_audio_candidate_files": len(downloads),
        "synthetic_queries_with_downloads": len(candidates_by_query),
        "synthetic_queries_without_download": 229 - len(candidates_by_query),
        "synthetic_audio_manifest_verified_files": len(verified),
        "synthetic_audio_raw_results_persisted": True,
        "manual_recovery_audio_merge_status": "completed",
        "manual_recovery_rows": len(manual_rows),
        "fully_validated_importable_count": 0,
    })
    state["checks_still_required"] = [
        x for x in state.get("checks_still_required", [])
        if "download and preserve all metadata" not in x and "merge the 226 validated MP3" not in x
    ]
    inventory_path.write_text(json.dumps(inventory, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    external_path = music / EXTERNAL_NAME
    external = read_json(external_path)
    discovery = external.setdefault("synthetic_audio_id_discovery", {})
    discovery.update({
        "raw_results_persisted_in_repository": True, "manual_recovery_audio_merge_status": "completed",
        "audio_artifact_downloaded_ids": [ARTIFACT_IDS[f"audio-{i:02d}"] for i in range(1, 9)],
        "metadata_artifact_downloaded_id": ARTIFACT_IDS["metadata"],
        "manifest_verified_files": len(verified), "manifest_missing_files": 0, "manifest_hash_or_size_mismatches": 0,
        "audio_candidates_csv": f"docs/music/{CANDIDATES_NAME}", "artifact_receipt": f"docs/music/{RECEIPT_NAME}",
    })
    external.setdefault("current_catalogue_state", {}).update({
        "synthetic_queries_with_downloads": len(candidates_by_query),
        "synthetic_valid_mp3_candidates": len(downloads),
        "synthetic_audio_raw_results_persisted": True,
        "manual_recovery_audio_merge_status": "completed",
        "fully_validated_importable": 0,
    })
    external_path.write_text(json.dumps(external, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    summary_path = music / SUMMARY_NAME
    summary = read_json(summary_path)
    summary["archive_and_merge"] = {
        "status": "completed", "artifact_ids": ARTIFACT_IDS, "raw_metadata_files": raw_destinations,
        "audio_artifacts_downloaded": 8, "audio_files_manifest_verified": len(verified),
        "audio_bytes_verified": total_bytes, "audio_candidate_rows": len(downloads),
        "queries_with_audio": len(candidates_by_query), "queries_without_audio": 229 - len(candidates_by_query),
        "synthetic_manual_recovery_rows_enriched": updated, "synthetic_rows_with_audio": with_audio,
        "synthetic_rows_without_audio": without_audio, "manual_recovery_total_rows": len(manual_rows),
        "audio_candidates_csv": f"docs/music/{CANDIDATES_NAME}", "artifact_receipt": f"docs/music/{RECEIPT_NAME}",
        "audio_binary_policy": receipt["audio_binary_policy"],
    }
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    report_path = music / REPORT_NAME
    report_text = report_path.read_text(encoding="utf-8")
    heading = "## Artifact recovery and MANUAL_RECOVERY enrichment — completed"
    if heading not in report_text:
        report_text += f"""

{heading}

- Downloaded metadata artifact {ARTIFACT_IDS['metadata']} and all eight audio artifacts from run {RUN_ID}.
- Preserved all nine raw metadata files under docs/music/CELIKOM-MUSIC-SYNTHETIC-230-RAW-*.
- Independently checked every extracted MP3 against the repack manifest: **{len(verified)}/226 files passed size and SHA-256**, total {total_bytes:,} bytes; no missing files or mismatches.
- Preserved 6,686 raw source-match rows, 241 exact-match rows, 226 downloadable-audio rows and all 229 HTTP 451 Yandex responses.
- Enriched all **230 synthetic MANUAL_RECOVERY rows**: {with_audio} rows have one or more validated external audio candidates; {without_audio} rows have no downloaded MP3 in this pass.
- Added {CANDIDATES_NAME} with provider IDs, titles, direct/page URLs, duration, bitrate, bytes, SHA-256 and artifact paths.
- No synthetic record was moved to AUDIO_READY; AUDIO_READY remains 115 files / 106 real Yandex IDs. IMPORTABLE remains 0.
- MP3 binaries are not committed to git because the batch is approximately 1.5 GB; direct provider URLs and verification metadata are preserved. Original Actions artifacts retain their 14-day expiry.
- No production DB, approvals, requests, tombstones or exceptions ledger were changed.
"""
        report_path.write_text(report_text, encoding="utf-8")

    handoff_path = root / "docs" / "handoff" / "CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md"
    handoff_text = handoff_path.read_text(encoding="utf-8")
    heading = "## Synthetic 230 artifact recovery — completed"
    if heading not in handoff_text:
        handoff_text += f"""

{heading} (1 December 2026)

Metadata artifact {ARTIFACT_IDS['metadata']} and all eight audio artifacts from run {RUN_ID} were downloaded. Every extracted MP3 independently matched the repack manifest byte size and SHA-256: 226/226 verified, 0 missing, 0 mismatches, {total_bytes:,} bytes total.

Raw files are preserved in docs/music:
{chr(10).join('- ' + Path(p).name for p in raw_destinations)}

Additional records:
- {CANDIDATES_NAME} — 226 audio candidates with expanded synthetic source IDs, query IDs, provider IDs, artist/title, page/direct URLs, duration, bitrate, bytes, SHA-256, source links and artifact paths.
- {RECEIPT_NAME} — artifact IDs and verification receipt.
- {MANUAL_NAME} — all 230 synthetic rows enriched with audio candidate counts, provider IDs, links, durations, bitrates, byte sizes, SHA-256 and artifact file paths.

Merge result: 212 synthetic source rows have one or more validated external MP3 candidates; 18 rows have no downloaded MP3 in this pass (17 query groups, because one query groups two source IDs). All 230 remain in MANUAL_RECOVERY. AUDIO_READY remains 115 files / 106 real Yandex Track IDs. IMPORTABLE remains 0. No production DB, approvals, requests, tombstones or exceptions ledger changes.

MP3 binaries are not committed to git (about 1.5 GB); direct provider URLs and cryptographic verification metadata are preserved. Original Actions artifacts have 14-day retention.

### Next work — do not repeat completed scans

1. Recover real Yandex Track IDs for the 230 synthetic records. Start with the 63 FkCensorData album-ID candidates in CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv; fetch each album tracklist and match exact artist/title. Album IDs are not track IDs.
2. Resolve the one direct track-ID candidate and review the 16 title-only README matches separately.
3. Continue other public catalogue and mirror discovery; do not repeat the 229 Yandex API calls or completed Hitmos/SoundCloud/YouTube scan without a new route or source.
4. Then continue the 22 other named MANUAL_RECOVERY rows and recover artist/title for the 94 rows still missing metadata.
5. Keep all records in MANUAL_RECOVERY until a real Yandex Track ID is independently verified. Do not promote synthetic IDs to AUDIO_READY and do not touch production DB, approvals or exceptions ledger.
"""
        handoff_path.write_text(handoff_text, encoding="utf-8")

    print(json.dumps({
        "status": "completed", "run_id": RUN_ID, "raw_metadata_files": len(raw_destinations),
        "all_source_matches": len(all_matches), "exact_source_matches": len(exact_matches),
        "download_rows": len(downloads), "audio_manifest_verified": len(verified),
        "audio_bytes_verified": total_bytes, "manual_recovery_rows": len(manual_rows),
        "synthetic_rows_enriched": updated, "synthetic_rows_with_audio": with_audio,
        "synthetic_rows_without_audio": without_audio, "audio_ready_changed": False,
        "importable": 0, "production_db_changed": False,
    }, ensure_ascii=False, indent=2))

if __name__ == "__main__":
    main()
