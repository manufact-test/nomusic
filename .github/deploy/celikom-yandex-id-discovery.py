#!/usr/bin/env python3
"""Read-only Yandex Music catalog ID discovery for CELIKOM synthetic audio records."""
import csv
import json
import re
import time
import unicodedata
from pathlib import Path
from urllib.parse import urlencode

import requests

INPUT = Path("docs/music/CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-SYNTHETIC-230-20261201.json")
OUT = Path("dynamic-source-scan")
OUT.mkdir(parents=True, exist_ok=True)

ENDPOINTS = [
    (
        "https://api.music.yandex.net/search",
        {
            "User-Agent": "Yandex-Music-API",
            "Accept": "application/json",
            "X-Yandex-Music-Client": "YandexMusicAndroid/24023621",
            "Accept-Language": "ru",
        },
    ),
    (
        "https://api.music.yandex.ru/search",
        {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131.0.0.0 Safari/537.36",
            "Accept": "application/json",
            "Origin": "https://music.yandex.ru",
            "Referer": "https://music.yandex.ru/",
            "X-Requested-With": "XMLHttpRequest",
            "X-Yandex-Music-Client": "YandexMusicWebNext/1.0.0",
            "X-Retpath-Y": "https://music.yandex.ru/",
            "Accept-Language": "ru-RU,ru;q=0.9,en;q=0.8",
        },
    ),
]

def norm(value):
    value = unicodedata.normalize("NFKC", str(value or "")).casefold().replace("ё", "е")
    value = re.sub(r"[^\w]+", " ", value, flags=re.UNICODE)
    return " ".join(value.split())

def tokens(value):
    return {x for x in norm(value).split() if len(x) > 1}

def extract_items(payload):
    root = payload.get("result", payload) if isinstance(payload, dict) else {}
    tracks = root.get("tracks", {}) if isinstance(root, dict) else {}
    if isinstance(tracks, dict):
        items = tracks.get("results") or tracks.get("items") or []
    else:
        items = []
    if not items and isinstance(payload, dict):
        tracks = payload.get("tracks", {})
        if isinstance(tracks, dict):
            items = tracks.get("results") or tracks.get("items") or []
    return [x for x in items if isinstance(x, dict)]

def request_search(session, text):
    errors = []
    statuses = []
    last_endpoint = ""
    response_seen = False
    for endpoint, headers in ENDPOINTS:
        last_endpoint = endpoint
        try:
            response = session.get(
                endpoint,
                params={
                    "text": text,
                    "type": "track",
                    "page": 0,
                    "nocorrect": "true",
                    "playlist-in-best": "false",
                },
                headers=headers,
                timeout=(5, 9),
            )
            response_seen = True
            statuses.append(response.status_code)
            if response.status_code != 200:
                errors.append(f"{endpoint}:HTTP_{response.status_code}")
                continue
            try:
                payload = response.json()
            except Exception as exc:
                errors.append(f"{endpoint}:invalid_json:{type(exc).__name__}")
                continue
            items = extract_items(payload)
            if items:
                return items, endpoint, response.status_code, "", response_seen, statuses
        except Exception as exc:
            errors.append(f"{endpoint}:{type(exc).__name__}:{str(exc)[:120]}")
    if 200 in statuses:
        return [], last_endpoint, 200, "", response_seen, statuses
    return [], "", (statuses[-1] if statuses else 0), ";".join(errors), response_seen, statuses

def normalize_item(item, query, variant, endpoint, status):
    if isinstance(item.get("data"), dict):
        item = item["data"]
    artists = item.get("artists") or []
    albums = item.get("albums") or []
    artist_names = [str(x.get("name") or "") for x in artists if isinstance(x, dict)]
    artist_text = ", ".join(x for x in artist_names if x)
    title = str(item.get("title") or "")
    track_id = str(item.get("id") or item.get("realId") or "")
    album = albums[0] if albums and isinstance(albums[0], dict) else {}
    album_id = str(album.get("id") or "")
    album_title = str(album.get("title") or "")
    q_artist_tokens = tokens(query.get("artist", ""))
    r_artist_tokens = tokens(artist_text)
    artist_overlap = len(q_artist_tokens & r_artist_tokens) / max(1, len(q_artist_tokens))
    title_exact = bool(norm(query.get("title", "")) and norm(query.get("title", "")) == norm(title))
    artist_match = bool(q_artist_tokens and artist_overlap >= 0.5)
    artist_exact = bool(norm(query.get("artist", "")) == norm(artist_text))
    if title_exact and artist_match:
        candidate_type = "exact_title_artist_candidate"
    elif title_exact:
        candidate_type = "exact_title_artist_unconfirmed"
    else:
        candidate_type = "possible_search_result"
    track_url = (
        f"https://music.yandex.ru/album/{album_id}/track/{track_id}"
        if album_id and track_id else f"https://music.yandex.ru/track/{track_id}"
        if track_id else ""
    )
    return {
        "query_id": query["query_id"],
        "source_track_ids": ";".join(str(x) for x in query.get("source_track_ids", [])),
        "query_artist": query.get("artist", ""),
        "query_title": query.get("title", ""),
        "search_variant": variant,
        "yandex_track_id": track_id,
        "yandex_artist": artist_text,
        "yandex_title": title,
        "duration_ms": item.get("durationMs") or item.get("duration_ms") or "",
        "album_id": album_id,
        "album_title": album_title,
        "track_url": track_url,
        "title_exact": str(title_exact).lower(),
        "artist_exact": str(artist_exact).lower(),
        "artist_match": str(artist_match).lower(),
        "artist_token_overlap": round(artist_overlap, 4),
        "available": item.get("available", ""),
        "version": item.get("version") or "",
        "candidate_type": candidate_type,
        "endpoint": endpoint,
        "http_status": status,
    }

def write_csv(path, rows, fields):
    with path.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)

def main():
    source = json.loads(INPUT.read_text(encoding="utf-8"))
    queries = source["queries"]
    session = requests.Session()
    all_rows = []
    status_rows = []
    enriched_queries = []
    endpoint_counts = {}
    exact_query_count = 0
    single_exact_count = 0
    multiple_exact_count = 0
    zero_exact_count = 0
    error_count = 0
    blocked_streak = 0
    network_failure_streak = 0
    circuit_breaker_triggered = False

    for index, query in enumerate(queries, 1):
        if circuit_breaker_triggered:
            enriched = dict(query)
            enriched["target_yandex_ids"] = []
            enriched["yandex_urls"] = []
            enriched_queries.append(enriched)
            status_rows.append({
                "query_id": query["query_id"],
                "artist": query.get("artist", ""),
                "title": query.get("title", ""),
                "primary_result_count": 0,
                "exact_candidate_count": 0,
                "exact_yandex_ids": "",
                "endpoint": "",
                "http_status": 0,
                "error": "Yandex search circuit breaker opened after repeated endpoint failures; raw query retained",
            })
            error_count += 1
            continue

        primary_text = " ".join(x for x in [query.get("artist", ""), query.get("title", "")] if x).strip()
        items, endpoint, http_status, error, response_seen, response_statuses = request_search(session, primary_text)
        if response_seen:
            network_failure_streak = 0
        else:
            network_failure_streak += 1
        if response_statuses and all(status in (401, 403, 404, 429) for status in response_statuses):
            blocked_streak += 1
        else:
            blocked_streak = 0
        if blocked_streak >= 3 or network_failure_streak >= 3:
            circuit_breaker_triggered = True
        endpoint_counts[endpoint or "unavailable"] = endpoint_counts.get(endpoint or "unavailable", 0) + 1
        query_rows = [
            normalize_item(item, query, "artist_title", endpoint, http_status)
            for item in items
        ]
        exact_rows = [r for r in query_rows if r["title_exact"] == "true" and r["artist_match"] == "true"]

        # If the combined search did not return an exact artist/title candidate, retry by title alone.
        fallback_error = ""
        if not exact_rows and query.get("title") and http_status == 200 and not error:
            fallback_items, fallback_endpoint, fallback_status, fallback_error, fallback_seen, fallback_statuses = request_search(session, query["title"])
            endpoint_counts[fallback_endpoint or "unavailable"] = endpoint_counts.get(fallback_endpoint or "unavailable", 0) + 1
            fallback_rows = [
                normalize_item(item, query, "title_only_fallback", fallback_endpoint, fallback_status)
                for item in fallback_items
            ]
            query_rows.extend(fallback_rows)
            exact_rows.extend(
                r for r in fallback_rows
                if r["title_exact"] == "true" and r["artist_match"] == "true"
            )
            if fallback_error and not error:
                error = fallback_error
            if fallback_seen:
                network_failure_streak = 0
            elif not response_seen:
                network_failure_streak += 1
            if fallback_statuses and all(status in (401, 403, 404, 429) for status in fallback_statuses):
                blocked_streak += 1
            elif fallback_statuses:
                blocked_streak = 0
            if blocked_streak >= 3 or network_failure_streak >= 3:
                circuit_breaker_triggered = True

        # Preserve every result row, deduplicated only by Yandex track ID within this query.
        by_id = {}
        for row in query_rows:
            key = row["yandex_track_id"] or (row["search_variant"], row["yandex_title"], row["yandex_artist"])
            if key not in by_id:
                by_id[key] = row
            else:
                prior = by_id[key]
                prior["search_variant"] = ";".join(sorted(set(prior["search_variant"].split(";") + [row["search_variant"]])))
        query_rows = list(by_id.values())
        all_rows.extend(query_rows)

        exact_ids = sorted({r["yandex_track_id"] for r in exact_rows if r["yandex_track_id"]})
        exact_url_by_id = {r["yandex_track_id"]: r["track_url"] for r in exact_rows if r["yandex_track_id"]}
        enriched = dict(query)
        enriched["target_yandex_ids"] = exact_ids
        enriched["yandex_urls"] = [exact_url_by_id[x] for x in exact_ids if exact_url_by_id.get(x)]
        if exact_ids:
            enriched["manual_reasons"] = list(dict.fromkeys(
                list(enriched.get("manual_reasons", [])) +
                [f"Yandex catalog search returned {len(exact_ids)} exact-title/artist candidate ID(s); independent verification pending"]
            ))
        enriched_queries.append(enriched)

        if exact_ids:
            exact_query_count += 1
            if len(exact_ids) == 1:
                single_exact_count += 1
            else:
                multiple_exact_count += 1
        else:
            zero_exact_count += 1
        if error:
            error_count += 1

        status_rows.append({
            "query_id": query["query_id"],
            "artist": query.get("artist", ""),
            "title": query.get("title", ""),
            "primary_result_count": len(items),
            "exact_candidate_count": len(exact_ids),
            "exact_yandex_ids": ";".join(exact_ids),
            "endpoint": endpoint,
            "http_status": http_status,
            "error": error,
        })
        if index % 25 == 0 or index == len(queries):
            print(json.dumps({
                "progress": f"{index}/{len(queries)}",
                "yandex_result_rows": len(all_rows),
                "queries_with_exact_id_candidates": exact_query_count,
                "queries_without_exact_id_candidates": zero_exact_count,
                "errors": error_count,
            }, ensure_ascii=False))
        time.sleep(0.10)

    all_fields = list(dict.fromkeys(k for row in all_rows for k in row.keys()))
    status_fields = list(status_rows[0].keys()) if status_rows else []
    write_csv(OUT / "yandex-id-candidates.csv", all_rows, all_fields)
    write_csv(OUT / "yandex-search-status.csv", status_rows, status_fields)
    enriched_input = dict(source)
    enriched_input["purpose"] = (
        source.get("purpose", "") +
        " Yandex search was run read-only; only exact title + artist candidates were copied into target_yandex_ids. "
        "All raw Yandex results are preserved separately; every candidate ID remains pending independent verification."
    )
    enriched_input["yandex_search_summary"] = {
        "query_count": len(queries),
        "result_rows": len(all_rows),
        "queries_with_exact_id_candidates": exact_query_count,
        "single_exact_id_candidate_queries": single_exact_count,
        "multiple_exact_id_candidate_queries": multiple_exact_count,
        "queries_without_exact_id_candidates": zero_exact_count,
        "query_errors": error_count,
        "endpoint_counts": endpoint_counts,
    }
    enriched_input["queries"] = enriched_queries
    (OUT / "yandex-enriched-input.json").write_text(
        json.dumps(enriched_input, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    summary = {
        "query_count": len(queries),
        "result_rows": len(all_rows),
        "queries_with_exact_id_candidates": exact_query_count,
        "single_exact_id_candidate_queries": single_exact_count,
        "multiple_exact_id_candidate_queries": multiple_exact_count,
        "queries_without_exact_id_candidates": zero_exact_count,
        "query_errors": error_count,
        "endpoint_counts": endpoint_counts,
        "auth_token_used": False,
        "read_only": True,
        "circuit_breaker_triggered": circuit_breaker_triggered,
    }
    (OUT / "yandex-search-summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print("YANDEX_DISCOVERY_SUMMARY " + json.dumps(summary, ensure_ascii=False))

if __name__ == "__main__":
    main()
