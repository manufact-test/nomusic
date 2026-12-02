#!/usr/bin/env python3
"""Read-only CELIKOM music source discovery: HitMoz mirrors, Hitmos.fm, SoundCloud and YouTube."""
from __future__ import annotations

import asyncio
import csv
import hashlib
import html
import json
import os
import re
import subprocess
import sys
import time
import unicodedata
from pathlib import Path
from urllib.parse import urljoin, urlsplit, urlunsplit

import requests
from mutagen.mp3 import MP3

MIRRORS = [
    "https://ru.hitmoz.org",
    "https://ru.hitmox.net",
    "https://rus.hitmotop.com",
    "https://hitmos.me",
    "https://eu.hitmoz.com",
    "https://ru.hitmox.com",
    "https://hitmoz.com",
    "https://hitmo.me",
]
os.environ["HITMOZ_MIRRORS"] = ",".join(MIRRORS)
os.environ["HITMOZ_CACHE_TTL"] = "0"

from hitmoz import HitMoz  # noqa: E402

ROOT = Path(".")
OUT = ROOT / "dynamic-source-scan"
DOWNLOADS = OUT / "downloads"
OUT.mkdir(exist_ok=True)
DOWNLOADS.mkdir(exist_ok=True)
UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
HEADERS = {
    "User-Agent": UA,
    "Accept": "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8",
    "Accept-Language": "ru-RU,ru;q=0.9,en;q=0.8",
}
SESSION = requests.Session()
SESSION.headers.update(HEADERS)

def norm(s: str) -> str:
    s = unicodedata.normalize("NFKC", str(s or "")).casefold().replace("ё", "е")
    s = re.sub(r"\b(feat(?:uring)?|ft)\b", " ", s)
    s = re.sub(r"[^\w]+", " ", s, flags=re.UNICODE)
    return " ".join(s.split())

def tokens(s: str) -> set[str]:
    return {x for x in norm(s).split() if len(x) > 1 and x not in {"the", "and", "prod"}}

def ratio(a: str, b: str) -> float:
    aa, bb = tokens(a), tokens(b)
    if not aa or not bb:
        return 0.0
    return len(aa & bb) / max(len(aa), len(bb))

def match_result(want_artist: str, want_title: str, got_artist: str, got_title: str) -> tuple[float, float, float]:
    # Compare title and artist independently. The previous version appended the
    # title to the artist field, artificially lowering exact artist matches.
    ts = ratio(want_title, got_title)
    ars = ratio(want_artist, got_artist)
    return ts, ars, ts * 0.60 + ars * 0.40

def duration_delta(expected_ms, actual_ms):
    if not expected_ms or not actual_ms:
        return None
    return abs(int(expected_ms) - int(actual_ms))

def duration_ok(expected_ms, actual_ms):
    d = duration_delta(expected_ms, actual_ms)
    return True if d is None else d <= 5000

def safe_name(s: str) -> str:
    s = re.sub(r"[^A-Za-z0-9._-]+", "_", s or "")
    return s.strip("._-")[:80] or "track"

def read_input():
    path = Path(os.environ.get("CELIKOM_MUSIC_INPUT", "docs/music/CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-20261201.json"))
    return json.loads(path.read_text(encoding="utf-8"))["queries"]

def row_for(candidate, provider, result=None, status="no_match", error=""):
    result = result or {}
    return {
        "query_id": candidate["query_id"],
        "source_track_ids": ";".join(candidate.get("source_track_ids", [])),
        "target_yandex_ids": ";".join(candidate.get("target_yandex_ids", [])),
        "wanted_artist": candidate.get("artist", ""),
        "wanted_title": candidate.get("title", ""),
        "provider": provider,
        "provider_track_id": result.get("id", ""),
        "found_artist": result.get("artist", ""),
        "found_title": result.get("title", ""),
        "duration_ms": result.get("duration_ms", ""),
        "duration_delta_ms": result.get("duration_delta_ms", ""),
        "match_score": result.get("match_score", ""),
        "page_url": result.get("page_url", ""),
        "download_url": result.get("download_url", ""),
        "status": status,
        "error": error,
    }

def parse_hitmos_rsc(page: str):
    dec = json.JSONDecoder()
    chunks = []
    for m in re.finditer(r"self\.__next_f\.push\(", page):
        try:
            arr, _ = dec.raw_decode(page, m.end())
        except Exception:
            continue
        if isinstance(arr, list) and len(arr) > 1 and isinstance(arr[1], str):
            chunks.append(arr[1])
    payload = "".join(chunks)
    found = {}
    for m in re.finditer(r'\{"id":\d+,', payload):
        try:
            obj, _ = dec.raw_decode(payload, m.start())
        except Exception:
            continue
        if isinstance(obj, dict) and obj.get("download"):
            sid = str(obj.get("id") or "")
            if sid and sid not in found:
                found[sid] = obj
    return list(found.values())

def search_hitmos(candidate):
    q = " ".join([candidate.get("artist", ""), candidate.get("title", "")]).strip()
    if not q:
        return [], "empty_query"
    try:
        r = SESSION.get("https://rus.hitmos.fm/search", params={"q": q}, timeout=25)
        if r.status_code != 200:
            return [], f"HTTP_{r.status_code}"
        out = []
        for obj in parse_hitmos_rsc(r.text):
            out.append({
                "id": str(obj.get("id", "")),
                "artist": str(obj.get("artist", "")).strip(),
                "title": str(obj.get("title", "")).strip(),
                "duration_ms": int(obj.get("duration", 0) or 0) * 1000,
                "download_url": str(obj.get("download", "")),
                "page_url": f"https://rus.hitmos.fm/song/{obj.get('id')}",
            })
        return out, "ok"
    except Exception as e:
        return [], type(e).__name__ + ":" + str(e)[:160]

def candidate_match(candidate, found, provider):
    ts, ars, score = match_result(
        candidate.get("artist", ""), candidate.get("title", ""),
        found.get("artist", ""), found.get("title", ""),
    )
    expected = candidate.get("duration_ms") or None
    delta = duration_delta(expected, found.get("duration_ms") or None)
    found.update({
        "match_score": round(score, 4),
        "title_score": round(ts, 4),
        "artist_score": round(ars, 4),
        "duration_delta_ms": delta if delta is not None else "",
        "provider": provider,
    })
    # Exact title + at least half of the requested artist tokens is a valid
    # candidate, including multi-artist credits and punctuation/case variants.
    found["match"] = (ts >= 0.95 and ars >= 0.50) or (ts >= 0.85 and ars >= 0.75)
    found["duration_ok"] = duration_ok(expected, found.get("duration_ms") or None)
    return found

def alternate_hitmoz_urls(raw):
    if not raw:
        return []
    p = urlsplit(raw)
    path = p.path + (("?" + p.query) if p.query else "")
    urls = [raw]
    for base in MIRRORS:
        u = base.rstrip("/") + path
        if u not in urls:
            urls.append(u)
    return urls

def validate_mp3(path: Path):
    if not path.exists() or path.stat().st_size < 100_000:
        raise ValueError("file_too_small_or_missing")
    audio = MP3(path)
    duration_ms = int(round(audio.info.length * 1000))
    if duration_ms < 30_000:
        raise ValueError("duration_under_30s")
    h = hashlib.sha256(path.read_bytes()).hexdigest()
    return {"bytes": path.stat().st_size, "duration_ms": duration_ms, "sha256": h, "bitrate": getattr(audio.info, "bitrate", None)}

def download_direct(result, candidate, provider):
    raw = result.get("download_url")
    if not raw:
        return None, "no_download_url"
    urls = alternate_hitmoz_urls(raw) if provider == "hitmoz" else [raw]
    last = "download_failed"
    dest = DOWNLOADS / f"{safe_name(candidate['query_id'])}_{provider}_{safe_name(result.get('id',''))}.mp3"
    for url in urls[:8]:
        tmp = dest.with_suffix(".part")
        try:
            with SESSION.get(url, stream=True, timeout=(15, 90), allow_redirects=True) as resp:
                if resp.status_code != 200:
                    last = f"HTTP_{resp.status_code}"
                    continue
                ctype = resp.headers.get("content-type", "").split(";")[0].lower()
                if ctype and not (ctype.startswith("audio/") or ctype == "application/octet-stream"):
                    last = "not_audio:" + ctype
                    continue
                with tmp.open("wb") as f:
                    for chunk in resp.iter_content(128 * 1024):
                        if chunk:
                            f.write(chunk)
            try:
                meta = validate_mp3(tmp)
            except Exception as e:
                last = "mp3_invalid:" + str(e)
                tmp.unlink(missing_ok=True)
                continue
            tmp.replace(dest)
            return {"file_path": str(dest), **meta, "downloaded_from": url}, "downloaded_mp3_valid"
        except Exception as e:
            last = type(e).__name__ + ":" + str(e)[:160]
            tmp.unlink(missing_ok=True)
    return None, last

def ytdlp_search(prefix, query):
    spec = f"{prefix}5:{query}"
    cmd = [sys.executable, "-m", "yt_dlp", "--flat-playlist", "--dump-single-json",
           "--skip-download", "--no-warnings", "--no-progress", spec]
    try:
        p = subprocess.run(cmd, capture_output=True, text=True, timeout=55)
        if p.returncode != 0 and not p.stdout.strip():
            return [], (p.stderr or p.stdout or "yt_dlp_failed")[-300:]
        data = json.loads(p.stdout)
        entries = data.get("entries") if isinstance(data, dict) else None
        if entries is None and isinstance(data, dict):
            entries = [data]
        out = []
        for e in entries or []:
            if not isinstance(e, dict):
                continue
            url = e.get("webpage_url") or e.get("original_url") or e.get("url") or ""
            if prefix == "ytsearch" and url and not url.startswith("http") and e.get("id"):
                url = "https://www.youtube.com/watch?v=" + str(e["id"])
            artist = e.get("artist") or e.get("creator") or e.get("uploader") or e.get("channel") or ""
            out.append({
                "id": str(e.get("id") or ""),
                "artist": str(artist),
                "title": str(e.get("title") or ""),
                "duration_ms": int(float(e.get("duration") or 0) * 1000),
                "page_url": url,
                "download_url": url,
                "upload_date": e.get("upload_date") or "",
                "uploader": e.get("uploader") or e.get("channel") or "",
            })
        return out, "ok"
    except subprocess.TimeoutExpired:
        return [], "yt_dlp_timeout"
    except Exception as e:
        return [], type(e).__name__ + ":" + str(e)[:180]

def download_ytdlp(result, candidate, provider):
    url = result.get("page_url") or result.get("download_url")
    if not url:
        return None, "no_page_url"
    outtmpl = str(DOWNLOADS / f"{safe_name(candidate['query_id'])}_{provider}.%(ext)s")
    cmd = [sys.executable, "-m", "yt_dlp", "--no-warnings", "--no-progress",
           "--no-playlist", "-x", "--audio-format", "mp3", "--audio-quality", "0",
           "-o", outtmpl, url]
    try:
        p = subprocess.run(cmd, capture_output=True, text=True, timeout=180)
        files = sorted(DOWNLOADS.glob(f"{safe_name(candidate['query_id'])}_{provider}.*"))
        files = [x for x in files if x.suffix.lower() == ".mp3" and x.exists()]
        if p.returncode != 0 or not files:
            return None, (p.stderr or p.stdout or "yt_dlp_download_failed")[-300:]
        dest = files[-1]
        meta = validate_mp3(dest)
        return {"file_path": str(dest), **meta, "downloaded_from": url}, "downloaded_mp3_valid"
    except subprocess.TimeoutExpired:
        return None, "yt_dlp_download_timeout"
    except Exception as e:
        return None, type(e).__name__ + ":" + str(e)[:180]

async def main():
    queries = read_input()
    downloadable = []
    manual = []
    provider_counts = {"hitmoz": 0, "hitmos_fm": 0, "soundcloud": 0, "youtube": 0}
    errors = []
    async with HitMoz(timeout=18, cache_ttl=0, concurrency=1) as hm:
        for i, candidate in enumerate(queries, 1):
            q = " ".join([candidate.get("artist", ""), candidate.get("title", "")]).strip()
            found_all = []
            if q:
                try:
                    res = await hm.search(q, 48)
                    for song in res.songs:
                        item = {
                            "id": str(song.id), "artist": song.artist, "title": song.title,
                            "duration_ms": int(song.seconds or 0) * 1000,
                            "download_url": song.download, "page_url": song.link,
                        }
                        found_all.append(candidate_match(candidate, item, "hitmoz"))
                    provider_counts["hitmoz"] += len(res.songs)
                except Exception as e:
                    errors.append({"query_id": candidate["query_id"], "provider": "hitmoz", "error": str(e)[:200]})
                await asyncio.sleep(0.65)

            hitmos, hitmos_status = search_hitmos(candidate)
            if hitmos_status == "ok":
                for item in hitmos:
                    found_all.append(candidate_match(candidate, item, "hitmos_fm"))
                provider_counts["hitmos_fm"] += len(hitmos)
            elif hitmos_status != "empty_query":
                errors.append({"query_id": candidate["query_id"], "provider": "hitmos_fm", "error": hitmos_status})
            await asyncio.sleep(0.65)

            # Keep all useful search hits for manual review, even when no file can be downloaded.
            for item in found_all:
                manual.append(row_for(candidate, item["provider"], item, "match" if item["match"] else "possible_match"))
            good = [x for x in found_all if x["match"] and x["duration_ok"] and x.get("download_url")]
            good.sort(key=lambda x: (
                0 if x.get("duration_delta_ms") == "" else int(x.get("duration_delta_ms") or 0),
                -float(x.get("match_score") or 0),
            ))
            downloaded_any = False
            provider_downloads = {"hitmoz": 0, "hitmos_fm": 0}
            attempted_urls = set()
            for item in good:
                provider = item["provider"]
                if provider not in provider_downloads:
                    continue
                if provider_downloads[provider] >= 5:
                    continue
                url = item.get("download_url") or ""
                if not url or url in attempted_urls:
                    continue
                attempted_urls.add(url)
                provider_downloads[provider] += 1
                meta, status = download_direct(item, candidate, provider)
                if meta:
                    downloadable.append({
                        **row_for(candidate, provider, item, status),
                        **meta,
                    })
                    downloaded_any = True
                else:
                    manual.append(row_for(candidate, provider, item, status))

            # If no direct MP3 was acquired, search SoundCloud and YouTube re-uploads.
            if not downloaded_any and q:
                for prefix, provider in (("scsearch", "soundcloud"), ("ytsearch", "youtube")):
                    entries, status = ytdlp_search(prefix, q)
                    if status == "ok":
                        provider_counts[provider] += len(entries)
                    else:
                        errors.append({"query_id": candidate["query_id"], "provider": provider, "error": status})
                    ranked = []
                    for entry in entries:
                        item = candidate_match(candidate, entry, provider)
                        if item["match"]:
                            ranked.append(item)
                            manual.append(row_for(candidate, provider, item, "match_link_only"))
                    ranked.sort(key=lambda x: (
                        0 if x.get("duration_delta_ms") == "" else int(x.get("duration_delta_ms") or 0),
                        -float(x.get("match_score") or 0),
                    ))
                    best = next((x for x in ranked if x["duration_ok"]), None)
                    if best:
                        meta, dl_status = download_ytdlp(best, candidate, provider)
                        if meta:
                            downloadable.append({
                                **row_for(candidate, provider, best, dl_status),
                                **meta,
                            })
                            downloaded_any = True
                        else:
                            manual.append(row_for(candidate, provider, best, dl_status))
                    await asyncio.sleep(0.5)

            if i % 10 == 0 or i == len(queries):
                print(json.dumps({
                    "progress": f"{i}/{len(queries)}",
                    "downloadable": len(downloadable),
                    "manual_hits": len(manual),
                    "provider_counts": provider_counts,
                }, ensure_ascii=False))

    # Deduplicate downloadable copies by SHA-256, while retaining every source row in CSV.
    unique_hashes = {}
    for row in downloadable:
        unique_hashes.setdefault(row["sha256"], row)
    unique_files = list(unique_hashes.values())

    def write_csv(path, rows):
        if not rows:
            path.write_text("", encoding="utf-8")
            return
        keys = list(dict.fromkeys(k for row in rows for k in row.keys()))
        with path.open("w", newline="", encoding="utf-8-sig") as f:
            w = csv.DictWriter(f, fieldnames=keys)
            w.writeheader()
            w.writerows(rows)

    write_csv(OUT / "downloadable_audio.csv", unique_files)
    write_csv(OUT / "all_source_matches.csv", manual)
    # Keep a compact exact-match ledger alongside the noisy raw search results.
    exact_by_provider_id = {}
    for row in manual:
        if row.get("status") in ("match", "match_link_only"):
            exact_by_provider_id[(row.get("provider"), row.get("provider_track_id"))] = row
    for row in downloadable:
        exact_by_provider_id[(row.get("provider"), row.get("provider_track_id"))] = row
    exact_rows = list(exact_by_provider_id.values())
    write_csv(OUT / "exact_source_matches.csv", exact_rows)
    summary = {
        "query_count": len(queries),
        "exact_match_rows": len(exact_rows),
        "exact_match_queries": len({row.get("query_id") for row in exact_rows}),
        "exact_match_target_ids": len({row.get("target_yandex_ids") for row in exact_rows}),
        "provider_result_counts": provider_counts,
        "downloaded_valid_audio_copies": len(downloadable),
        "unique_downloaded_audio_files": len(unique_files),
        "manual_source_matches": len(manual),
        "errors": len(errors),
        "error_samples": errors[:80],
        "note": "Read-only discovery only. No imports, production DB writes, approvals, or ledger changes.",
    }
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print("FINAL_SUMMARY " + json.dumps(summary, ensure_ascii=False))

if __name__ == "__main__":
    asyncio.run(main())
