#!/usr/bin/env python3
"""Read-only SoundCloud-only recovery for the named CELIKOM MANUAL_RECOVERY backlog."""
from __future__ import annotations

import csv
import hashlib
import json
import os
import re
import subprocess
import time
import unicodedata
from pathlib import Path

from mutagen.mp3 import MP3
from yt_dlp import YoutubeDL

ROOT = Path(".")
OUT = ROOT / "soundcloud-only-scan"
DOWNLOADS = OUT / "downloads"
OUT.mkdir(exist_ok=True)
DOWNLOADS.mkdir(exist_ok=True)
INPUT = Path(os.environ.get(
    "CELIKOM_SOUNDCLOUD_INPUT",
    "docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-INPUT-20261201.json",
))
READY = Path("docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv")
SEARCH_LIMIT = int(os.environ.get("CELIKOM_SOUNDCLOUD_SEARCH_LIMIT", "50"))
MIN_BYTES = 100_000
MIN_DURATION_MS = 30_000


def norm(value: str) -> str:
    value = unicodedata.normalize("NFKC", str(value or "")).casefold().replace("ё", "е")
    value = re.sub(r"\b(feat(?:uring)?|ft)\b", " ", value)
    value = re.sub(r"[^\w]+", " ", value, flags=re.UNICODE)
    return " ".join(value.split())


def tokens(value: str) -> set[str]:
    return {t for t in norm(value).split() if len(t) > 1 and t not in {"the", "and", "prod"}}


def ratio(a: str, b: str) -> float:
    aa, bb = tokens(a), tokens(b)
    if not aa or not bb:
        return 0.0
    return len(aa & bb) / max(len(aa), len(bb))


def score_match(wanted_artist: str, wanted_title: str, found_artist: str, found_title: str):
    title_score = ratio(wanted_title, found_title)
    artist_score = ratio(wanted_artist, found_artist)
    score = title_score * 0.60 + artist_score * 0.40
    if title_score >= 0.95 and artist_score >= 0.50:
        status = "EXACT_MATCH"
    elif title_score >= 0.85 and artist_score >= 0.75:
        status = "STRONG_MATCH"
    elif title_score >= 0.70 and artist_score >= 0.30:
        status = "POSSIBLE_MATCH"
    else:
        status = "NONMATCH"
    return title_score, artist_score, score, status


def split_ids(values):
    if isinstance(values, list):
        return [str(x) for x in values if str(x).strip()]
    return [x for x in str(values or "").split(";") if x.strip()]


def read_ready_catalog():
    ready_ids, ready_hashes, ready_meta = set(), set(), set()
    if not READY.exists():
        return ready_ids, ready_hashes, ready_meta
    with READY.open(encoding="utf-8-sig", newline="") as f:
        for row in csv.DictReader(f):
            if row.get("yandex_track_id"):
                ready_ids.add(str(row["yandex_track_id"]))
            if row.get("audio_sha256"):
                ready_hashes.add(str(row["audio_sha256"]).lower())
            key = norm(row.get("artist", "")) + "|" + norm(row.get("title", ""))
            if key != "|":
                ready_meta.add(key)
    return ready_ids, ready_hashes, ready_meta


def already_ready(query, ready_ids, ready_meta):
    ids = set(split_ids(query.get("source_track_ids"))) | set(split_ids(query.get("target_yandex_ids")))
    key = norm(query.get("artist", "")) + "|" + norm(query.get("title", ""))
    return bool(ids & ready_ids) or key in ready_meta


def safe_name(value):
    value = re.sub(r"[^A-Za-z0-9._-]+", "_", str(value or ""))
    return value.strip("._-")[:70] or "track"


def sha256_file(path: Path):
    digest = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def validate_mp3(path: Path):
    if not path.exists() or path.stat().st_size < MIN_BYTES:
        raise ValueError("file_too_small_or_missing")
    audio = MP3(path)
    mutagen_duration_ms = int(round(audio.info.length * 1000))
    if mutagen_duration_ms < MIN_DURATION_MS:
        raise ValueError("duration_under_30s")
    probe = subprocess.run(
        [
            "ffprobe", "-v", "error", "-select_streams", "a:0",
            "-show_entries", "stream=codec_name,bit_rate",
            "-show_entries", "format=duration,size",
            "-of", "json", str(path),
        ],
        capture_output=True, text=True, timeout=60,
    )
    if probe.returncode != 0:
        raise ValueError("ffprobe_failed:" + (probe.stderr or "")[-200:])
    probe_data = json.loads(probe.stdout or "{}")
    streams = probe_data.get("streams") or []
    if not streams or streams[0].get("codec_name") != "mp3":
        raise ValueError("not_mp3_codec")
    ffprobe_duration_ms = int(round(float((probe_data.get("format") or {}).get("duration") or 0) * 1000))
    if ffprobe_duration_ms < MIN_DURATION_MS:
        raise ValueError("ffprobe_duration_under_30s")
    decode = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", str(path), "-map", "0:a:0", "-f", "null", "-"],
        capture_output=True, text=True, timeout=300,
    )
    if decode.returncode != 0:
        raise ValueError("ffmpeg_decode_failed:" + (decode.stderr or "")[-300:])
    return {
        "bytes": path.stat().st_size,
        "duration_ms": ffprobe_duration_ms,
        "mutagen_duration_ms": mutagen_duration_ms,
        "bitrate_bps": int(getattr(audio.info, "bitrate", 0) or 0),
        "sha256": sha256_file(path),
        "ffprobe_codec": streams[0].get("codec_name", ""),
        "ffmpeg_decode_ok": True,
    }


def audio_formats(info):
    result = []
    for fmt in info.get("formats") or []:
        acodec = fmt.get("acodec")
        vcodec = fmt.get("vcodec")
        if acodec in (None, "none") and vcodec != "none":
            continue
        if acodec in (None, "none") and vcodec == "none":
            continue
        result.append({
            "format_id": fmt.get("format_id", ""),
            "ext": fmt.get("ext", ""),
            "protocol": fmt.get("protocol", ""),
            "acodec": acodec or "",
            "vcodec": vcodec or "",
            "abr": fmt.get("abr"),
            "filesize": fmt.get("filesize") or fmt.get("filesize_approx"),
            "url": fmt.get("url", ""),
            "format_note": fmt.get("format_note", ""),
        })
    return result


def error_kind(message):
    low = str(message or "").casefold()
    if "drm protected" in low or "drm" in low:
        return "DRM_PROTECTED"
    if "http error 403" in low or "403 forbidden" in low:
        return "HTTP_403"
    if "http error 401" in low or "401 unauthorized" in low:
        return "HTTP_401"
    if "http error 429" in low or "too many requests" in low:
        return "HTTP_429"
    return "EXTRACTION_FAILED"


def make_row(query, rank, source, entry, info=None):
    info = info or {}
    found_artist = (
        info.get("artist") or info.get("uploader") or info.get("creator")
        or entry.get("artist") or entry.get("uploader") or entry.get("creator") or ""
    )
    found_title = info.get("title") or entry.get("title") or ""
    duration = info.get("duration") or entry.get("duration")
    duration_ms = int(round(float(duration) * 1000)) if duration else 0
    ts, ars, score, match_status = score_match(
        query.get("artist", ""), query.get("title", ""), found_artist, found_title,
    )
    expected = query.get("duration_ms") or query.get("expected_duration_ms")
    duration_delta = abs(int(expected) - duration_ms) if expected and duration_ms else ""
    duration_ok = not expected or not duration_ms or int(duration_delta) <= 5000
    page_url = (
        info.get("webpage_url") or info.get("original_url")
        or entry.get("webpage_url") or entry.get("original_url") or entry.get("url") or ""
    )
    track_id = str(info.get("id") or entry.get("id") or "")
    formats = audio_formats(info)
    urls = list(dict.fromkeys(x["url"] for x in formats if x.get("url")))
    return {
        "query_id": query.get("query_id", ""),
        "source_track_ids": ";".join(split_ids(query.get("source_track_ids"))),
        "target_yandex_ids": ";".join(split_ids(query.get("target_yandex_ids"))),
        "wanted_artist": query.get("artist", ""),
        "wanted_title": query.get("title", ""),
        "search_rank": rank,
        "search_source": source,
        "provider": "soundcloud",
        "provider_track_id": track_id,
        "found_artist": found_artist,
        "found_title": found_title,
        "duration_ms": duration_ms,
        "expected_duration_ms": expected or "",
        "duration_delta_ms": duration_delta,
        "duration_ok": duration_ok,
        "title_score": round(ts, 4),
        "artist_score": round(ars, 4),
        "match_score": round(score, 4),
        "match_status": match_status,
        "page_url": page_url,
        "audio_stream_urls": " | ".join(urls),
        "audio_formats_json": json.dumps(formats, ensure_ascii=False),
        "download_status": "",
        "failure_reason": "",
        "downloaded_file": "",
        "bytes": "",
        "bitrate_bps": "",
        "sha256": "",
        "ffprobe_codec": "",
        "ffprobe_duration_ms": "",
        "ffmpeg_decode_ok": "",
        "already_audio_ready": "",
        "duplicate_of": "",
    }


def write_csv(path: Path, rows):
    if not rows:
        path.write_text("", encoding="utf-8-sig")
        return
    keys = list(dict.fromkeys(k for row in rows for k in row.keys()))
    with path.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=keys)
        writer.writeheader()
        writer.writerows(rows)


def main():
    source = json.loads(INPUT.read_text(encoding="utf-8"))
    queries = source["queries"]
    ready_ids, ready_hashes, ready_meta = read_ready_catalog()
    all_rows, failures, downloads, query_rows = [], [], [], []
    details_cache = {}
    downloaded_pages = {}
    downloaded_hashes = {h: "AUDIO_READY" for h in ready_hashes}
    search_opts = {
        "quiet": True, "no_warnings": True, "skip_download": True,
        "extract_flat": "in_playlist", "socket_timeout": 30,
        "retries": 2, "extractor_retries": 2,
        "cachedir": str(OUT / "yt-dlp-cache"),
    }
    detail_opts = {
        "quiet": True, "no_warnings": True, "skip_download": True,
        "noplaylist": True, "socket_timeout": 30,
        "retries": 2, "extractor_retries": 2,
        "cachedir": str(OUT / "yt-dlp-cache"),
    }
    print(json.dumps({
        "scope": "SoundCloud only",
        "named_manual_recovery_rows": source.get("source_manual_recovery_rows"),
        "unique_queries": len(queries),
        "search_limit_per_query": SEARCH_LIMIT,
        "ready_catalog_ids": len(ready_ids),
    }, ensure_ascii=False))

    with YoutubeDL(search_opts) as search_ydl, YoutubeDL(detail_opts) as detail_ydl:
        for query_index, query in enumerate(queries, 1):
            query_id = query.get("query_id", f"q{query_index:03d}")
            search_text = " ".join([query.get("artist", ""), query.get("title", "")]).strip()
            spec = f"scsearch{SEARCH_LIMIT}:{search_text}"
            query_results = []
            search_error = ""
            try:
                search_info = search_ydl.extract_info(spec, download=False)
                entries = list((search_info or {}).get("entries") or [])
                for rank, entry in enumerate(entries, 1):
                    if isinstance(entry, dict):
                        query_results.append((rank, "soundcloud_search", entry))
            except Exception as exc:
                search_error = str(exc)[:500]
                failures.append({
                    "query_id": query_id,
                    "source_track_ids": ";".join(split_ids(query.get("source_track_ids"))),
                    "target_yandex_ids": ";".join(split_ids(query.get("target_yandex_ids"))),
                    "wanted_artist": query.get("artist", ""),
                    "wanted_title": query.get("title", ""),
                    "provider": "soundcloud",
                    "provider_track_id": "",
                    "page_url": "",
                    "status": error_kind(search_error),
                    "reason": search_error,
                })

            known_urls = query.get("known_soundcloud_urls") or []
            if not query_results and not known_urls and not search_error:
                failures.append({
                    "query_id": query_id,
                    "source_track_ids": ";".join(split_ids(query.get("source_track_ids"))),
                    "target_yandex_ids": ";".join(split_ids(query.get("target_yandex_ids"))),
                    "wanted_artist": query.get("artist", ""),
                    "wanted_title": query.get("title", ""),
                    "provider": "soundcloud",
                    "provider_track_id": "",
                    "page_url": "",
                    "status": "NO_SEARCH_RESULTS",
                    "reason": "SoundCloud search returned no results for this query",
                })
            seen_urls = {
                str(e.get("webpage_url") or e.get("url") or "").rstrip("/")
                for _, _, e in query_results
            }
            next_rank = len(query_results) + 1
            for known_url in known_urls:
                if known_url.rstrip("/") not in seen_urls:
                    query_results.append((next_rank, "known_manual_url", {"url": known_url, "webpage_url": known_url}))
                    next_rank += 1
                    seen_urls.add(known_url.rstrip("/"))

            query_candidates = 0
            query_valid = 0
            ready_match = already_ready(query, ready_ids, ready_meta)
            for rank, search_source, entry in query_results:
                page_url = entry.get("webpage_url") or entry.get("original_url") or entry.get("url") or ""
                if not page_url:
                    row = make_row(query, rank, search_source, entry)
                    row["download_status"] = "NO_PAGE_URL"
                    row["failure_reason"] = "search_result_has_no_page_url"
                    all_rows.append(row)
                    failures.append({**row, "status": row["download_status"], "reason": row["failure_reason"]})
                    continue

                cache_key = page_url.rstrip("/")
                info = details_cache.get(cache_key)
                if info is None:
                    try:
                        info = detail_ydl.extract_info(page_url, download=False) or {}
                        details_cache[cache_key] = info
                    except Exception as exc:
                        info = {"_extraction_error": str(exc)[:500]}
                        details_cache[cache_key] = info
                    time.sleep(0.20)

                if info.get("_extraction_error"):
                    reason = info["_extraction_error"]
                    row = make_row(query, rank, search_source, entry)
                    row["page_url"] = page_url
                    row["provider_track_id"] = str(entry.get("id") or "")
                    row["download_status"] = error_kind(reason)
                    row["failure_reason"] = reason
                    row["already_audio_ready"] = ready_match
                    all_rows.append(row)
                    failures.append({**row, "status": row["download_status"], "reason": reason})
                    continue

                row = make_row(query, rank, search_source, entry, info)
                row["already_audio_ready"] = ready_match
                if row["match_status"] in ("EXACT_MATCH", "STRONG_MATCH"):
                    query_candidates += 1

                if row["match_status"] == "NONMATCH":
                    row["download_status"] = "NOT_A_MATCH"
                    row["failure_reason"] = "artist_title_below_match_threshold"
                elif row["match_status"] == "POSSIBLE_MATCH":
                    row["download_status"] = "REVIEW_ONLY"
                    row["failure_reason"] = "possible_match_below_download_threshold"
                elif not row["duration_ok"]:
                    row["download_status"] = "DURATION_MISMATCH"
                    row["failure_reason"] = "duration_delta_over_5000ms"
                elif ready_match:
                    row["download_status"] = "SKIPPED_ALREADY_AUDIO_READY"
                    row["failure_reason"] = "matching_audio_already_exists_in_AUDIO_READY"
                elif not row["audio_stream_urls"]:
                    row["download_status"] = "NO_PUBLIC_AUDIO_FORMAT"
                    row["failure_reason"] = "no_non_drm_public_audio_format_exposed_by_soundcloud"
                elif cache_key in downloaded_pages:
                    previous = downloaded_pages[cache_key]
                    row["download_status"] = "REUSED_SAME_TRACK_DOWNLOAD"
                    row["duplicate_of"] = previous.get("downloaded_file") or previous.get("sha256") or "same_page_url"
                    for key in ("downloaded_file", "bytes", "bitrate_bps", "sha256", "ffprobe_codec", "ffprobe_duration_ms", "ffmpeg_decode_ok"):
                        row[key] = previous.get(key, "")
                else:
                    track_id = row["provider_track_id"] or "unknown"
                    prefix = f"{safe_name(query_id)}_soundcloud_{safe_name(track_id)}"
                    outtmpl = str(DOWNLOADS / (prefix + ".%(ext)s"))
                    download_opts = {
                        "quiet": True, "no_warnings": True, "noplaylist": True,
                        "format": "bestaudio/best", "outtmpl": outtmpl,
                        "socket_timeout": 30, "retries": 2, "fragment_retries": 2,
                        "extractor_retries": 2, "cachedir": str(OUT / "yt-dlp-cache"),
                        "postprocessors": [{
                            "key": "FFmpegExtractAudio",
                            "preferredcodec": "mp3",
                            "preferredquality": "0",
                        }],
                    }
                    try:
                        with YoutubeDL(download_opts) as download_ydl:
                            result_code = download_ydl.download([page_url])
                        possible_files = sorted(DOWNLOADS.glob(prefix + "*.mp3"))
                        if result_code != 0 or not possible_files:
                            raise RuntimeError(f"yt_dlp_download_failed_return_code_{result_code}")
                        audio_path = possible_files[-1]
                        meta = validate_mp3(audio_path)
                        if meta["sha256"] in downloaded_hashes:
                            duplicate = downloaded_hashes[meta["sha256"]]
                            audio_path.unlink(missing_ok=True)
                            row["download_status"] = "DUPLICATE_AUDIO_SHA256"
                            row["failure_reason"] = "identical_sha256_already_present:" + str(duplicate)
                            row["duplicate_of"] = str(duplicate)
                        else:
                            rel = str(audio_path.relative_to(OUT))
                            row.update({
                                "download_status": "DOWNLOADED_VALID",
                                "downloaded_file": rel,
                                "bytes": meta["bytes"],
                                "bitrate_bps": meta["bitrate_bps"],
                                "sha256": meta["sha256"],
                                "ffprobe_codec": meta["ffprobe_codec"],
                                "ffprobe_duration_ms": meta["duration_ms"],
                                "ffmpeg_decode_ok": meta["ffmpeg_decode_ok"],
                            })
                            downloads.append({
                                **row,
                                "mutagen_duration_ms": meta["mutagen_duration_ms"],
                                "artifact_member_path": rel,
                                "downloaded_from": page_url,
                            })
                            downloaded_hashes[meta["sha256"]] = rel
                            downloaded_pages[cache_key] = row.copy()
                            query_valid += 1
                    except Exception as exc:
                        reason = str(exc)[:500]
                        row["download_status"] = error_kind(reason)
                        row["failure_reason"] = reason
                        for path in DOWNLOADS.glob(prefix + "*"):
                            path.unlink(missing_ok=True)

                all_rows.append(row)
                if row["download_status"] not in ("DOWNLOADED_VALID", "REUSED_SAME_TRACK_DOWNLOAD"):
                    failures.append({**row, "status": row["download_status"], "reason": row["failure_reason"]})

            query_rows.append({
                "query_id": query_id,
                "source_track_ids": ";".join(split_ids(query.get("source_track_ids"))),
                "target_yandex_ids": ";".join(split_ids(query.get("target_yandex_ids"))),
                "wanted_artist": query.get("artist", ""),
                "wanted_title": query.get("title", ""),
                "search_spec": spec,
                "search_results": len([x for x in query_results if x[1] == "soundcloud_search"]),
                "known_seed_urls": len(known_urls),
                "search_error": search_error,
                "exact_or_strong_candidates": query_candidates,
                "valid_downloads": query_valid,
                "already_audio_ready": ready_match,
            })
            print(json.dumps({
                "progress": f"{query_index}/{len(queries)}",
                "query_id": query_id,
                "results": len(query_results),
                "exact_or_strong_candidates": query_candidates,
                "valid_downloads": query_valid,
                "total_valid_downloads": len(downloads),
            }, ensure_ascii=False))

    write_csv(OUT / "all-results.csv", all_rows)
    write_csv(OUT / "downloads.csv", downloads)
    write_csv(OUT / "failures.csv", failures)
    write_csv(OUT / "query-summary.csv", query_rows)
    manifest = [{
        "path": row["artifact_member_path"],
        "bytes": row["bytes"],
        "duration_ms": row["ffprobe_duration_ms"],
        "bitrate_bps": row["bitrate_bps"],
        "sha256": row["sha256"],
        "provider_track_id": row["provider_track_id"],
        "page_url": row["page_url"],
        "query_id": row["query_id"],
    } for row in downloads]
    (OUT / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    summary = {
        "scope": "SoundCloud only; named MANUAL_RECOVERY backlog only",
        "input_file": str(INPUT),
        "source_manual_recovery_rows": source.get("source_manual_recovery_rows"),
        "unique_queries": len(queries),
        "search_limit_per_query": SEARCH_LIMIT,
        "search_results": sum(int(x["search_results"]) for x in query_rows),
        "known_seed_urls": sum(int(x["known_seed_urls"]) for x in query_rows),
        "all_result_rows": len(all_rows),
        "exact_or_strong_candidate_rows": sum(1 for x in all_rows if x["match_status"] in ("EXACT_MATCH", "STRONG_MATCH")),
        "possible_match_rows": sum(1 for x in all_rows if x["match_status"] == "POSSIBLE_MATCH"),
        "nonmatch_rows": sum(1 for x in all_rows if x["match_status"] == "NONMATCH"),
        "validated_mp3_files": len(downloads),
        "failure_rows": len(failures),
        "drm_blocked_rows": sum(1 for x in failures if x.get("status") == "DRM_PROTECTED"),
        "already_audio_ready_queries": sum(1 for x in query_rows if x["already_audio_ready"]),
        "all_validated_files_full_decoded": all(bool(x.get("ffmpeg_decode_ok")) for x in downloads),
        "all_validated_files_have_sha256_and_size": all(bool(x.get("sha256")) and int(x.get("bytes") or 0) > 0 for x in downloads),
        "production_db_changed": False,
        "imports_or_approvals_performed": False,
        "exceptions_ledger_changed": False,
        "providers_started": ["soundcloud"],
        "note": "No DRM circumvention. Only public, non-DRM formats exposed by SoundCloud/yt-dlp were downloaded.",
    }
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print("FINAL_SUMMARY " + json.dumps(summary, ensure_ascii=False))


if __name__ == "__main__":
    main()
