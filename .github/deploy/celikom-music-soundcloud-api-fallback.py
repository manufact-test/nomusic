#!/usr/bin/env python3
"""SoundCloud-only direct API fallback for previously found track IDs; no new search."""
import csv
import hashlib
import json
import os
import re
import subprocess
import time
from pathlib import Path

from mutagen.mp3 import MP3
from yt_dlp import YoutubeDL

OUT = Path("soundcloud-api-fallback")
DOWNLOADS = OUT / "downloads"
OUT.mkdir(exist_ok=True)
DOWNLOADS.mkdir(exist_ok=True)
INPUT = Path(os.environ.get(
    "CELIKOM_SOUNDCLOUD_API_INPUT",
    "docs/music/CELIKOM-MUSIC-SOUNDCLOUD-API-FALLBACK-INPUT-20261201.json",
))
READY = Path("docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv")
MIN_BYTES = 100_000
MIN_DURATION_MS = 30_000


def read_ready_hashes():
    hashes = set()
    if READY.exists():
        with READY.open(encoding="utf-8-sig", newline="") as f:
            for row in csv.DictReader(f):
                if row.get("audio_sha256"):
                    hashes.add(row["audio_sha256"].lower())
    return hashes


def safe_name(value):
    return re.sub(r"[^A-Za-z0-9._-]+", "_", str(value or "")).strip("._-")[:70] or "track"


def sha256_file(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def validate_mp3(path):
    if not path.exists() or path.stat().st_size < MIN_BYTES:
        raise ValueError("file_too_small_or_missing")
    audio = MP3(path)
    mutagen_ms = int(round(audio.info.length * 1000))
    if mutagen_ms < MIN_DURATION_MS:
        raise ValueError("duration_under_30s")
    p = subprocess.run(
        ["ffprobe", "-v", "error", "-select_streams", "a:0",
         "-show_entries", "stream=codec_name,bit_rate",
         "-show_entries", "format=duration,size", "-of", "json", str(path)],
        capture_output=True, text=True, timeout=60,
    )
    if p.returncode:
        raise ValueError("ffprobe_failed:" + (p.stderr or "")[-200:])
    info = json.loads(p.stdout or "{}")
    streams = info.get("streams") or []
    if not streams or streams[0].get("codec_name") != "mp3":
        raise ValueError("not_mp3_codec")
    duration_ms = int(round(float((info.get("format") or {}).get("duration") or 0) * 1000))
    if duration_ms < MIN_DURATION_MS:
        raise ValueError("ffprobe_duration_under_30s")
    d = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", str(path), "-map", "0:a:0", "-f", "null", "-"],
        capture_output=True, text=True, timeout=300,
    )
    if d.returncode:
        raise ValueError("ffmpeg_decode_failed:" + (d.stderr or "")[-300:])
    return {
        "bytes": path.stat().st_size,
        "duration_ms": duration_ms,
        "mutagen_duration_ms": mutagen_ms,
        "bitrate_bps": int(getattr(audio.info, "bitrate", 0) or 0),
        "sha256": sha256_file(path),
        "codec": streams[0].get("codec_name", ""),
        "ffmpeg_decode_ok": True,
    }


def audio_formats(info):
    result = []
    for f in info.get("formats") or []:
        if f.get("acodec") in (None, "none"):
            continue
        result.append({
            "format_id": f.get("format_id", ""),
            "ext": f.get("ext", ""),
            "protocol": f.get("protocol", ""),
            "acodec": f.get("acodec", ""),
            "abr": f.get("abr"),
            "filesize": f.get("filesize") or f.get("filesize_approx"),
            "format_note": f.get("format_note", ""),
            "url": f.get("url", ""),
        })
    return result


def error_kind(message):
    s = str(message or "").casefold()
    if "drm protected" in s or "drm" in s:
        return "DRM_PROTECTED"
    if "http error 403" in s or "403 forbidden" in s:
        return "HTTP_403"
    if "http error 401" in s or "401 unauthorized" in s:
        return "HTTP_401"
    if "http error 429" in s or "too many requests" in s:
        return "HTTP_429"
    if "geo" in s or "region" in s:
        return "GEO_RESTRICTED"
    return "API_EXTRACTION_FAILED"


def write_csv(path, rows):
    if not rows:
        path.write_text("", encoding="utf-8-sig")
        return
    keys = list(dict.fromkeys(k for row in rows for k in row))
    with path.open("w", encoding="utf-8-sig", newline="") as f:
        w = csv.DictWriter(f, fieldnames=keys)
        w.writeheader()
        w.writerows(rows)


def main():
    source = json.loads(INPUT.read_text(encoding="utf-8"))
    candidates = source["candidates"]
    existing_hashes = read_ready_hashes()
    seen_hashes = {h: "AUDIO_READY" for h in existing_hashes}
    rows, downloads, failures = [], [], []
    info_opts = {
        "quiet": True, "no_warnings": True, "skip_download": True,
        "noplaylist": True, "socket_timeout": 30, "retries": 2,
        "extractor_retries": 2, "cachedir": str(OUT / "yt-dlp-cache"),
        "http_headers": {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36",
            "Referer": "https://soundcloud.com/",
        },
    }
    print(json.dumps({
        "scope": "SoundCloud direct API only",
        "candidate_count": len(candidates),
        "download_candidates": sum(1 for c in candidates if c.get("should_download")),
        "no_new_search": True,
        "no_other_providers": True,
    }, ensure_ascii=False))

    for index, candidate in enumerate(candidates, 1):
        track_id = str(candidate["provider_track_id"])
        api_url = f"https://api-v2.soundcloud.com/tracks/{track_id}"
        row = {
            **candidate,
            "provider": "soundcloud",
            "api_url": api_url,
            "api_route": "api-v2.soundcloud.com/tracks/{track_id}",
            "api_status": "",
            "api_failure_reason": "",
            "audio_stream_urls": "",
            "audio_formats_json": "",
            "download_status": "",
            "downloaded_file": "",
            "bytes": "",
            "duration_ms_validated": "",
            "bitrate_bps": "",
            "sha256": "",
            "codec": "",
            "ffmpeg_decode_ok": "",
            "duplicate_of": "",
        }
        try:
            with YoutubeDL(info_opts) as ydl:
                info = ydl.extract_info(api_url, download=False)
            formats = audio_formats(info or {})
            urls = list(dict.fromkeys(f["url"] for f in formats if f.get("url")))
            row.update({
                "api_status": "OK",
                "api_found_artist": (info or {}).get("artist") or (info or {}).get("uploader") or "",
                "api_found_title": (info or {}).get("title") or "",
                "api_duration_ms": int(round(float((info or {}).get("duration") or 0) * 1000)),
                "audio_stream_urls": " | ".join(urls),
                "audio_formats_json": json.dumps(formats, ensure_ascii=False),
            })
            if not urls:
                row["download_status"] = "NO_PUBLIC_AUDIO_FORMAT"
                row["api_failure_reason"] = "direct API returned no non-DRM audio formats"
            elif not candidate.get("should_download"):
                row["download_status"] = "REVIEW_ONLY_OTHER_ARTIST"
                row["api_failure_reason"] = "candidate retained for review; artist does not match target"
            else:
                prefix = f"{safe_name(candidate.get('query_id'))}_soundcloud_api_{safe_name(track_id)}"
                outtmpl = str(DOWNLOADS / (prefix + ".%(ext)s"))
                download_opts = {
                    **info_opts,
                    "skip_download": False,
                    "format": "bestaudio/best",
                    "outtmpl": outtmpl,
                    "postprocessors": [{
                        "key": "FFmpegExtractAudio",
                        "preferredcodec": "mp3",
                        "preferredquality": "0",
                    }],
                }
                with YoutubeDL(download_opts) as ydl:
                    result_code = ydl.download([api_url])
                files = sorted(DOWNLOADS.glob(prefix + "*.mp3"))
                if result_code != 0 or not files:
                    raise RuntimeError(f"yt_dlp_direct_api_download_failed_return_code_{result_code}")
                path = files[-1]
                meta = validate_mp3(path)
                if meta["sha256"] in seen_hashes:
                    row["download_status"] = "DUPLICATE_AUDIO_SHA256"
                    row["duplicate_of"] = seen_hashes[meta["sha256"]]
                    row["api_failure_reason"] = "identical_sha256_already_present"
                    path.unlink(missing_ok=True)
                else:
                    rel = str(path.relative_to(OUT))
                    row.update({
                        "download_status": "DOWNLOADED_VALID",
                        "downloaded_file": rel,
                        "bytes": meta["bytes"],
                        "duration_ms_validated": meta["duration_ms"],
                        "bitrate_bps": meta["bitrate_bps"],
                        "sha256": meta["sha256"],
                        "codec": meta["codec"],
                        "ffmpeg_decode_ok": meta["ffmpeg_decode_ok"],
                    })
                    downloads.append({
                        **row,
                        "artifact_member_path": rel,
                        "mutagen_duration_ms": meta["mutagen_duration_ms"],
                        "downloaded_from": api_url,
                    })
                    seen_hashes[meta["sha256"]] = rel
        except Exception as exc:
            reason = str(exc)[:700]
            row["api_status"] = row["api_status"] or error_kind(reason)
            row["download_status"] = error_kind(reason)
            row["api_failure_reason"] = reason
            prefix = f"{safe_name(candidate.get('query_id'))}_soundcloud_api_{safe_name(track_id)}"
            for path in DOWNLOADS.glob(prefix + "*"):
                path.unlink(missing_ok=True)

        rows.append(row)
        if row["download_status"] != "DOWNLOADED_VALID":
            failures.append({
                "query_id": candidate.get("query_id"),
                "source_track_ids": candidate.get("source_track_ids"),
                "target_yandex_ids": candidate.get("target_yandex_ids"),
                "wanted_artist": candidate.get("wanted_artist"),
                "wanted_title": candidate.get("wanted_title"),
                "provider_track_id": track_id,
                "found_artist": candidate.get("found_artist"),
                "found_title": candidate.get("found_title"),
                "page_url": candidate.get("page_url"),
                "api_url": api_url,
                "candidate_class": candidate.get("candidate_class"),
                "status": row["download_status"],
                "reason": row["api_failure_reason"],
            })
        print(json.dumps({
            "progress": f"{index}/{len(candidates)}",
            "track_id": track_id,
            "query_id": candidate.get("query_id"),
            "api_status": row["api_status"],
            "download_status": row["download_status"],
            "valid_downloads": len(downloads),
        }, ensure_ascii=False))
        time.sleep(0.35)

    write_csv(OUT / "all-results.csv", rows)
    write_csv(OUT / "downloads.csv", downloads)
    write_csv(OUT / "failures.csv", failures)
    manifest = [{
        "path": d["artifact_member_path"],
        "bytes": d["bytes"],
        "duration_ms": d["duration_ms_validated"],
        "bitrate_bps": d["bitrate_bps"],
        "sha256": d["sha256"],
        "provider_track_id": d["provider_track_id"],
        "page_url": d["page_url"],
        "api_url": d["api_url"],
        "query_id": d["query_id"],
    } for d in downloads]
    (OUT / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    summary = {
        "scope": "SoundCloud direct API fallback only",
        "source_run_id": source.get("source_run_id"),
        "source_artifact_id": source.get("source_artifact_id"),
        "candidate_count": len(candidates),
        "download_candidate_count": sum(1 for c in candidates if c.get("should_download")),
        "api_success_count": sum(1 for r in rows if r.get("api_status") == "OK"),
        "api_failure_count": sum(1 for r in rows if r.get("api_status") != "OK"),
        "validated_mp3_files": len(downloads),
        "failure_rows": len(failures),
        "drm_blocked_rows": sum(1 for f in failures if f.get("status") == "DRM_PROTECTED"),
        "http_403_rows": sum(1 for f in failures if f.get("status") == "HTTP_403"),
        "production_db_changed": False,
        "imports_or_approvals_performed": False,
        "exceptions_ledger_changed": False,
        "providers_started": ["soundcloud"],
        "no_new_search": True,
        "note": "Direct public SoundCloud API track-ID route. No DRM circumvention; encrypted CTR/CBC formats are not downloaded.",
    }
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print("FINAL_SUMMARY " + json.dumps(summary, ensure_ascii=False))


if __name__ == "__main__":
    main()
