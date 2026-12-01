#!/usr/bin/env python3
import csv
import json
import os
import re
import time
import unicodedata
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[2]
MAPPING = ROOT / "docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv"
OUT = Path("fkcensor-yandex-album-tracklists")
RAW = OUT / "raw"
OUT.mkdir(parents=True, exist_ok=True)
RAW.mkdir(parents=True, exist_ok=True)

API_HOSTS = ["https://api.music.yandex.ru", "https://api.music.yandex.net"]
PAGE_HOSTS = ["https://music.yandex.ru", "https://music.yandex.com"]
TOKEN = os.environ.get("YANDEX_OAUTH_TOKEN", "").strip()
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36"

def norm(value):
    value = unicodedata.normalize("NFKC", str(value or "")).casefold().replace("ё", "е")
    value = re.sub(r"[^\w]+", " ", value, flags=re.UNICODE)
    return " ".join(value.split())

def token_overlap(expected, actual):
    left = {x for x in norm(expected).split() if len(x) > 1}
    right = {x for x in norm(actual).split() if len(x) > 1}
    if not left:
        return 0.0
    return len(left & right) / len(left)

def artists_text(value):
    if not isinstance(value, list):
        return str(value or "")
    names = []
    for item in value:
        if isinstance(item, dict):
            name = item.get("name") or item.get("title") or ""
        else:
            name = str(item or "")
        if name:
            names.append(name)
    return ", ".join(names)

def save_raw(name, body):
    path = RAW / name
    path.write_bytes(body[:8_000_000])
    return str(path)

def request_bytes(url, headers, method="GET", data=None, timeout=22):
    req = Request(url, data=data, headers=headers, method=method)
    try:
        with urlopen(req, timeout=timeout) as response:
            body = response.read(8_000_001)
            return response.status, dict(response.headers.items()), body, ""
    except HTTPError as exc:
        try:
            body = exc.read(8_000_001)
        except Exception:
            body = b""
        return exc.code, dict(exc.headers.items()) if exc.headers else {}, body, "HTTPError"
    except (URLError, TimeoutError, OSError) as exc:
        return 0, {}, b"", f"{type(exc).__name__}:{str(exc)[:240]}"
    except Exception as exc:
        return 0, {}, b"", f"{type(exc).__name__}:{str(exc)[:240]}"

def base_headers(album_id, accept="application/json"):
    headers = {
        "User-Agent": UA,
        "Accept": accept,
        "Origin": "https://music.yandex.ru",
        "Referer": f"https://music.yandex.ru/album/{album_id}",
        "X-Requested-With": "XMLHttpRequest",
        "X-Retpath-Y": f"https://music.yandex.ru/album/{album_id}",
        "X-Yandex-Music-Client": "YandexMusicWebNext/1.0.0",
        "X-Yandex-Music-Without-Invocation-Info": "1",
        "Accept-Language": "ru-RU,ru;q=0.9,en;q=0.8",
    }
    if TOKEN:
        headers["Authorization"] = "OAuth " + TOKEN
    return headers

def extract_album(payload):
    if not isinstance(payload, dict):
        return None, []
    result = payload.get("result", payload)
    if not isinstance(result, dict):
        return None, []
    volumes = result.get("volumes")
    tracks = []
    if isinstance(volumes, list):
        for volume_index, volume in enumerate(volumes, 1):
            if isinstance(volume, list):
                for position, track in enumerate(volume, 1):
                    if isinstance(track, dict):
                        row = dict(track)
                        row["_volume_index"] = volume_index
                        row["_volume_position"] = position
                        tracks.append(row)
    if not tracks:
        value = result.get("tracks")
        if isinstance(value, list):
            for position, track in enumerate(value, 1):
                if isinstance(track, dict):
                    row = dict(track)
                    row["_volume_index"] = 1
                    row["_volume_position"] = position
                    tracks.append(row)
        elif isinstance(value, dict):
            value = value.get("results") or value.get("items") or []
            for position, track in enumerate(value, 1):
                if isinstance(track, dict):
                    row = dict(track)
                    row["_volume_index"] = 1
                    row["_volume_position"] = position
                    tracks.append(row)
    meta = {
        "id": str(result.get("id") or ""),
        "title": str(result.get("title") or ""),
        "artists": artists_text(result.get("artists") or []),
        "track_count": result.get("trackCount") or result.get("track_count"),
        "year": result.get("year"),
        "type": result.get("type"),
        "error": result.get("error"),
    }
    return meta, tracks

def extract_preloaded_album(page_text):
    markers = ['"preloadedAlbum":', '\\"preloadedAlbum\\":']
    decoder = json.JSONDecoder()
    for marker in markers:
        start = page_text.find(marker)
        if start >= 0:
            pos = start + len(marker)
            candidate = page_text[pos:]
            try:
                obj, _ = decoder.raw_decode(candidate)
                if isinstance(obj, dict):
                    return obj
            except Exception:
                pass
    # Next.js RSC payload stores escaped chunks inside self.__next_f.push([1, "..."]).
    for match in re.finditer(r'self\.__next_f\.push\(\[1,("(?:\\.|[^"\\])*")\]\)', page_text):
        try:
            chunk = json.loads(match.group(1))
        except Exception:
            continue
        for marker in ['"preloadedAlbum":', '\\"preloadedAlbum\\":']:
            start = chunk.find(marker)
            if start >= 0:
                try:
                    obj, _ = decoder.raw_decode(chunk[start + len(marker):])
                    if isinstance(obj, dict):
                        return obj
                except Exception:
                    pass
    return None

def write_csv(path, rows, fields):
    with open(path, "w", encoding="utf-8-sig", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)

def album_request(album_id):
    attempts = []
    for host in API_HOSTS:
        url = f"{host}/albums/{album_id}/with-tracks?page-size=1000"
        status, headers, body, error = request_bytes(url, base_headers(album_id))
        raw_name = f"album-{album_id}-{host.split('//',1)[1].replace('.','-')}.body"
        raw_path = save_raw(raw_name, body) if body else ""
        attempt = {
            "url": url, "route": "album_with_tracks_api", "http_status": status,
            "error": error, "body_bytes": len(body), "raw_file": raw_path,
            "content_type": headers.get("Content-Type", ""),
        }
        attempts.append(attempt)
        if status == 200:
            try:
                payload = json.loads(body.decode("utf-8", "replace"))
                meta, tracks = extract_album(payload)
                attempt["json_valid"] = True
                attempt["track_count_returned"] = len(tracks)
                if tracks:
                    return meta, tracks, attempts, "API_TRACKLIST_OK"
                attempt["empty_reason"] = str((payload.get("result") or {}).get("error") or "HTTP_200_WITHOUT_TRACKS")
            except Exception as exc:
                attempt["json_valid"] = False
                attempt["parse_error"] = f"{type(exc).__name__}:{str(exc)[:180]}"
        time.sleep(0.25)

    for host in PAGE_HOSTS:
        url = f"{host}/album/{album_id}?lang=ru"
        headers = base_headers(album_id, "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
        status, response_headers, body, error = request_bytes(url, headers, accept if False else "GET") if False else request_bytes(url, headers)
        raw_name = f"album-{album_id}-{host.split('//',1)[1].replace('.','-')}-page.html"
        raw_path = save_raw(raw_name, body) if body else ""
        attempt = {
            "url": url, "route": "album_page_rsc", "http_status": status,
            "error": error, "body_bytes": len(body), "raw_file": raw_path,
            "content_type": response_headers.get("Content-Type", ""),
        }
        attempts.append(attempt)
        if status == 200 and body:
            text = body.decode("utf-8", "replace")
            album = extract_preloaded_album(text)
            if album:
                meta, tracks = extract_album({"result": album})
                attempt["preloaded_album_found"] = True
                attempt["track_count_returned"] = len(tracks)
                if tracks:
                    return meta, tracks, attempts, "PAGE_RSC_TRACKLIST_OK"
            if "not available in your region" in text.lower() or "недоступна в вашем регионе" in text.lower():
                attempt["empty_reason"] = "REGION_RESTRICTED_PAGE"
            else:
                attempt["empty_reason"] = "PAGE_200_WITHOUT_PRELOADED_TRACKLIST"
        time.sleep(0.25)
    return None, [], attempts, "ALL_ROUTES_FAILED"

def multipart_track_ids(track_ids):
    boundary = "----CELIKOMYandexTrackIds20261201"
    chunks = []
    for track_id in track_ids:
        chunks.append(
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="trackIds"\r\n\r\n'
            f"{track_id}\r\n"
        )
    chunks.append(f"--{boundary}--\r\n")
    return boundary, "".join(chunks).encode("utf-8")

def extract_track_objects(payload):
    if isinstance(payload, list):
        return [x for x in payload if isinstance(x, dict)]
    if not isinstance(payload, dict):
        return []
    result = payload.get("result", payload)
    if isinstance(result, list):
        return [x for x in result if isinstance(x, dict)]
    if isinstance(result, dict):
        tracks = result.get("tracks") or result.get("results") or result.get("items") or []
        if isinstance(tracks, list):
            return [x for x in tracks if isinstance(x, dict)]
    return []

def verify_candidate_tracks(candidate_ids):
    attempts = []
    objects = {}
    if not candidate_ids:
        return objects, attempts
    boundary, body = multipart_track_ids(candidate_ids)
    for host in API_HOSTS:
        url = host + "/tracks"
        headers = base_headers("0")
        headers["Content-Type"] = "multipart/form-data; boundary=" + boundary
        status, response_headers, raw, error = request_bytes(url, headers, method="POST", data=body)
        raw_name = f"candidate-tracks-{host.split('//',1)[1].replace('.','-')}.json"
        raw_path = save_raw(raw_name, raw) if raw else ""
        attempt = {
            "url": url, "route": "post_tracks_batch", "http_status": status,
            "error": error, "body_bytes": len(raw), "raw_file": raw_path,
            "content_type": response_headers.get("Content-Type", ""),
        }
        attempts.append(attempt)
        if status == 200:
            try:
                payload = json.loads(raw.decode("utf-8", "replace"))
                tracks = extract_track_objects(payload)
                attempt["json_valid"] = True
                attempt["track_count_returned"] = len(tracks)
                for track in tracks:
                    tid = str(track.get("id") or track.get("realId") or "")
                    if tid:
                        objects[tid] = track
                if objects:
                    return objects, attempts
            except Exception as exc:
                attempt["parse_error"] = f"{type(exc).__name__}:{str(exc)[:180]}"
        time.sleep(0.25)
    return objects, attempts

def main():
    if not MAPPING.is_file():
        raise SystemExit(f"mapping_csv_missing:{MAPPING}")
    with MAPPING.open(encoding="utf-8-sig", newline="") as handle:
        mappings = list(csv.DictReader(handle))

    album_rows = [row for row in mappings if row.get("yandex_album_id")]
    album_ids = sorted({row["yandex_album_id"] for row in album_rows}, key=lambda x: int(x))
    track_candidate_rows = [row for row in mappings if row.get("yandex_track_id")]
    candidate_ids = sorted({row["yandex_track_id"] for row in track_candidate_rows}, key=lambda x: int(x))

    album_results = []
    track_rows = []
    album_failures = []
    album_matches = []

    for index, album_id in enumerate(album_ids, 1):
        meta, tracks, attempts, status = album_request(album_id)
        album_result = {
            "album_id": album_id,
            "album_url": f"https://music.yandex.ru/album/{album_id}",
            "status": status,
            "metadata": meta,
            "track_count": len(tracks),
            "tracks": tracks,
            "attempts": attempts,
            "mapping_rows": [
                {
                    "query_id": row["query_id"],
                    "source_track_ids": row["source_track_ids"],
                    "artist": row["query_artist"],
                    "title": row["query_title"],
                }
                for row in album_rows if row["yandex_album_id"] == album_id
            ],
        }
        album_results.append(album_result)
        if not tracks:
            album_failures.append({
                "album_id": album_id,
                "album_url": album_result["album_url"],
                "status": status,
                "attempted_urls": " | ".join(x["url"] for x in attempts),
                "http_statuses": " | ".join(str(x["http_status"]) for x in attempts),
                "reason": "; ".join(
                    x.get("empty_reason") or x.get("error") or f"HTTP_{x['http_status']}"
                    for x in attempts
                ) or "NO_RESPONSE",
            })
        for row in album_rows:
            if row["yandex_album_id"] != album_id:
                continue
            expected_artist = row["query_artist"]
            expected_title = row["query_title"]
            found = []
            for track in tracks:
                title = str(track.get("title") or "")
                artists = artists_text(track.get("artists") or [])
                title_exact = bool(norm(expected_title) and norm(expected_title) == norm(title))
                overlap = token_overlap(expected_artist, artists)
                artist_exact = bool(norm(expected_artist) and norm(expected_artist) == norm(artists))
                if title_exact or (overlap >= 0.5 and norm(expected_title) == norm(title)):
                    found.append({
                        "track_id": str(track.get("id") or track.get("realId") or ""),
                        "title": title,
                        "artists": artists,
                        "title_exact": title_exact,
                        "artist_exact": artist_exact,
                        "artist_token_overlap": round(overlap, 4),
                        "track_url": f"https://music.yandex.ru/album/{album_id}/track/{track.get('id')}",
                    })
            album_matches.append({
                "query_id": row["query_id"],
                "source_track_ids": row["source_track_ids"],
                "expected_artist": expected_artist,
                "expected_title": expected_title,
                "album_id": album_id,
                "album_status": status,
                "album_track_count": len(tracks),
                "candidate_count": len(found),
                "candidates": found,
                "match_status": "TRACK_CANDIDATE_FOUND" if found else ("ALBUM_UNAVAILABLE" if not tracks else "NO_EXACT_TITLE_IN_ALBUM"),
            })
            for track in tracks:
                track_rows.append({
                    "album_id": album_id,
                    "album_title": (meta or {}).get("title", ""),
                    "album_artists": (meta or {}).get("artists", ""),
                    "volume_index": track.get("_volume_index", ""),
                    "position_in_volume": track.get("_volume_position", ""),
                    "track_id": str(track.get("id") or track.get("realId") or ""),
                    "title": track.get("title", ""),
                    "artists": artists_text(track.get("artists") or []),
                    "duration_ms": track.get("durationMs") or track.get("duration_ms") or "",
                    "available": track.get("available", ""),
                    "track_url": f"https://music.yandex.ru/album/{album_id}/track/{track.get('id')}",
                })
        print(json.dumps({
            "progress": f"{index}/{len(album_ids)}",
            "album_id": album_id,
            "status": status,
            "tracks": len(tracks),
            "mapping_rows": sum(1 for x in album_rows if x["yandex_album_id"] == album_id),
        }, ensure_ascii=False))
        time.sleep(0.3)

    track_objects, track_attempts = verify_candidate_tracks(candidate_ids)
    candidate_verification = []
    candidate_failures = []
    for row in track_candidate_rows:
        track_id = row["yandex_track_id"]
        obj = track_objects.get(track_id)
        actual_title = str(obj.get("title") or "") if obj else ""
        actual_artists = artists_text(obj.get("artists") or []) if obj else ""
        title_exact = bool(obj and norm(row["query_title"]) == norm(actual_title))
        overlap = token_overlap(row["query_artist"], actual_artists) if obj else 0.0
        artist_exact = bool(obj and norm(row["query_artist"]) == norm(actual_artists))
        if obj and title_exact and artist_exact:
            status = "VERIFIED_EXACT_TITLE_AND_ARTIST"
        elif obj and title_exact and overlap >= 0.5:
            status = "VERIFIED_TITLE_AND_ARTIST_TOKEN_OVERLAP"
        elif obj and title_exact:
            status = "TITLE_ONLY_ARTIST_MISMATCH"
        elif obj:
            status = "TRACK_METADATA_TITLE_MISMATCH"
        else:
            status = "TRACK_METADATA_UNAVAILABLE"
            candidate_failures.append({
                "query_id": row["query_id"],
                "source_track_ids": row["source_track_ids"],
                "expected_artist": row["query_artist"],
                "expected_title": row["query_title"],
                "candidate_track_id": track_id,
                "yandex_url": row["yandex_url"],
                "reason": "Yandex /tracks endpoint returned no metadata for this ID",
                "attempted_urls": " | ".join(x["url"] for x in track_attempts),
                "http_statuses": " | ".join(str(x["http_status"]) for x in track_attempts),
            })
        candidate_verification.append({
            "query_id": row["query_id"],
            "source_track_ids": row["source_track_ids"],
            "expected_artist": row["query_artist"],
            "expected_title": row["query_title"],
            "candidate_track_id": track_id,
            "candidate_url": row["yandex_url"],
            "readme_match_type": row["match_type"],
            "verified_title": actual_title,
            "verified_artists": actual_artists,
            "title_exact": str(title_exact).lower(),
            "artist_exact": str(artist_exact).lower(),
            "artist_token_overlap": round(overlap, 4),
            "verification_status": status,
        })

    (OUT / "album-tracklists.json").write_text(
        json.dumps({
            "schema": 1,
            "source_repository": "fcensor-data/FkCensorData",
            "source_commit": "552238465cbd51f39e95c6b8745cf1719c51c230",
            "mapping_file": str(MAPPING.relative_to(ROOT)),
            "album_reference_rows": len(album_rows),
            "unique_album_ids": len(album_ids),
            "albums": album_results,
            "album_mapping_matches": album_matches,
            "candidate_track_verification_attempts": track_attempts,
            "candidate_track_verification": candidate_verification,
        }, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    write_csv(OUT / "album-tracklists.csv", track_rows, [
        "album_id","album_title","album_artists","volume_index","position_in_volume",
        "track_id","title","artists","duration_ms","available","track_url"
    ])
    write_csv(OUT / "album-failures.csv", album_failures, [
        "album_id","album_url","status","attempted_urls","http_statuses","reason"
    ])
    write_csv(OUT / "album-mapping-matches.csv", album_matches, [
        "query_id","source_track_ids","expected_artist","expected_title","album_id",
        "album_status","album_track_count","candidate_count","candidates","match_status"
    ])
    write_csv(OUT / "candidate-track-verification.csv", candidate_verification, [
        "query_id","source_track_ids","expected_artist","expected_title","candidate_track_id",
        "candidate_url","readme_match_type","verified_title","verified_artists",
        "title_exact","artist_exact","artist_token_overlap","verification_status"
    ])
    write_csv(OUT / "candidate-track-failures.csv", candidate_failures, [
        "query_id","source_track_ids","expected_artist","expected_title","candidate_track_id",
        "yandex_url","reason","attempted_urls","http_statuses"
    ])

    success_albums = sum(1 for x in album_results if x["track_count"] > 0)
    summary = {
        "source_repository": "fcensor-data/FkCensorData",
        "source_commit": "552238465cbd51f39e95c6b8745cf1719c51c230",
        "mapping_rows_total": len(mappings),
        "album_reference_rows": len(album_rows),
        "unique_album_ids": len(album_ids),
        "albums_with_tracklists": success_albums,
        "albums_failed": len(album_failures),
        "total_track_rows": len(track_rows),
        "album_mapping_rows_checked": len(album_matches),
        "album_mapping_rows_with_track_candidate": sum(1 for x in album_matches if x["candidate_count"] > 0),
        "album_mapping_rows_without_exact_title": sum(1 for x in album_matches if x["match_status"] == "NO_EXACT_TITLE_IN_ALBUM"),
        "candidate_track_id_rows": len(track_candidate_rows),
        "unique_candidate_track_ids": len(candidate_ids),
        "candidate_track_metadata_rows_returned": len(track_objects),
        "candidate_track_verification_rows": len(candidate_verification),
        "candidate_track_verification_failures": len(candidate_failures),
        "oauth_token_present": bool(TOKEN),
        "read_only": True,
        "production_database_touched": False,
        "other_dynamic_providers_started": False,
    }
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("FKCENSOR_YANDEX_ALBUM_TRACKLIST_SUMMARY " + json.dumps(summary, ensure_ascii=False))

if __name__ == "__main__":
    main()
