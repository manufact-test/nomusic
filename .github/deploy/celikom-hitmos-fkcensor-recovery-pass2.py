#!/usr/bin/env python3
"""Read-only Hitmos.fm-only recovery for CELIKOM FkCensorData unresolved records."""
from __future__ import annotations
import csv, hashlib, json, os, re, time, unicodedata
from pathlib import Path
import requests
from mutagen.mp3 import MP3

OUT = Path("hitmos-fkcensor-recovery-pass2")
RAW = OUT / "raw"
AUDIO = OUT / "audio"
for p in (OUT, RAW, AUDIO):
    p.mkdir(parents=True, exist_ok=True)
INPUT = Path(os.environ.get("CELIKOM_HITMOS_INPUT", "docs/music/CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-INPUT-20261201.json"))
DOCS = Path("docs/music")
DOCS.mkdir(parents=True, exist_ok=True)
UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
SESSION = requests.Session()
SESSION.headers.update({
    "User-Agent": UA,
    "Accept": "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8",
    "Accept-Language": "ru-RU,ru;q=0.9,en;q=0.8",
    "Referer": "https://rus.hitmos.fm/",
})

def norm(value):
    s = unicodedata.normalize("NFKD", str(value or "")).casefold().replace("ё", "е")
    s = "".join(ch for ch in s if unicodedata.category(ch) != "Mn")
    s = re.sub(r"\b(feat(?:uring)?|ft)\b", " ", s)
    s = re.sub(r"[^\w]+", " ", s, flags=re.UNICODE)
    return " ".join(s.split())

def tokens(value, keep_short=False):
    parts = norm(value).split()
    if keep_short:
        return {x for x in parts if x}
    return {x for x in parts if len(x) > 1 and x not in {"the", "and", "prod"}}

def ratio(a, b, keep_short=False):
    aa, bb = tokens(a, keep_short), tokens(b, keep_short)
    if not aa or not bb:
        return 0.0
    return len(aa & bb) / max(len(aa), len(bb))

def parse_hitmos_rsc(page):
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

def search_hitmos(term):
    response = SESSION.get("https://rus.hitmos.fm/search", params={"q": term}, timeout=30)
    if response.status_code != 200:
        return [], f"HTTP_{response.status_code}", response.text
    rows = []
    for obj in parse_hitmos_rsc(response.text):
        rows.append({
            "id": str(obj.get("id", "")),
            "artist": str(obj.get("artist", "")).strip(),
            "title": str(obj.get("title", "")).strip(),
            "duration_ms": int(obj.get("duration", 0) or 0) * 1000,
            "download_url": str(obj.get("download", "")),
            "page_url": f"https://rus.hitmos.fm/song/{obj.get('id')}",
        })
    return rows, "ok", response.text

def score_candidate(candidate, found):
    artist_options = [candidate.get("artist", "")] + candidate.get("artist_aliases", [])
    title_options = [candidate.get("title", "")] + candidate.get("title_aliases", [])
    title_scores = [(ratio(a, found.get("title", ""), True), a) for a in title_options if a]
    artist_scores = [(ratio(a, found.get("artist", ""), False), a) for a in artist_options if a]
    ts, title_variant = max(title_scores, default=(0.0, ""))
    ars, artist_variant = max(artist_scores, default=(0.0, ""))
    exact = (ts >= 0.95 and ars >= 0.50) or (ts >= 0.85 and ars >= 0.75)
    review_title_scores = [(ratio(a, found.get("title", ""), True), a) for a in candidate.get("review_title_aliases", []) if a]
    review_ts, review_variant = max(review_title_scores, default=(0.0, ""))
    review_only_candidate = (review_ts >= 0.95 and ars >= 0.90)
    possible = exact or (ts >= 0.65 and ars >= 0.75) or (ts >= 0.75 and ars >= 0.65) or review_only_candidate
    return {
        "title_score": round(ts, 4), "artist_score": round(ars, 4),
        "match_score": round(ts * 0.60 + ars * 0.40, 4),
        "exact_match": exact, "possible_match": possible,
        "matched_title_variant": title_variant,
        "matched_artist_variant": artist_variant,
        "review_only_candidate": review_only_candidate,
        "matched_review_title_variant": review_variant,
    }

def safe_name(value):
    s = re.sub(r"[^A-Za-z0-9._-]+", "_", str(value or ""))
    return s.strip("._-")[:70] or "track"

def validate_mp3(path):
    if not path.exists() or path.stat().st_size < 100_000:
        raise ValueError("file_too_small_or_missing")
    audio = MP3(path)
    duration_ms = int(round(audio.info.length * 1000))
    if duration_ms < 30_000:
        raise ValueError("duration_under_30s")
    return {
        "bytes": path.stat().st_size,
        "duration_ms": duration_ms,
        "bitrate": getattr(audio.info, "bitrate", None),
        "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
    }

def download_mp3(candidate, found, review_only=False):
    url = found.get("download_url") or ""
    if not url:
        return None, "no_download_url"
    dest = AUDIO / f"{safe_name(candidate['query_id'])}_hitmos_{safe_name(found.get('id'))}.mp3"
    tmp = dest.with_suffix(".part")
    try:
        with SESSION.get(url, stream=True, timeout=(15, 90), allow_redirects=True) as resp:
            if resp.status_code != 200:
                return None, f"HTTP_{resp.status_code}"
            ctype = resp.headers.get("content-type", "").split(";")[0].lower()
            if ctype and not (ctype.startswith("audio/") or ctype == "application/octet-stream"):
                return None, "not_audio:" + ctype
            with tmp.open("wb") as f:
                for chunk in resp.iter_content(128 * 1024):
                    if chunk:
                        f.write(chunk)
        meta = validate_mp3(tmp)
        tmp.replace(dest)
        return {"file_path": str(dest), **meta, "downloaded_from": url,
                "review_only": bool(review_only)}, "downloaded_mp3_valid"
    except Exception as exc:
        tmp.unlink(missing_ok=True)
        return None, type(exc).__name__ + ":" + str(exc)[:180]

def write_csv(path, rows):
    if not rows:
        path.write_text("", encoding="utf-8")
        return
    keys = list(dict.fromkeys(k for row in rows for k in row.keys()))
    with path.open("w", newline="", encoding="utf-8-sig") as f:
        writer = csv.DictWriter(f, fieldnames=keys, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)

def main():
    data = json.loads(INPUT.read_text(encoding="utf-8"))
    queries = data["queries"]
    all_rows, candidate_rows, downloads, failures, errors = [], [], [], [], []
    raw_count = 0
    for qi, candidate in enumerate(queries, 1):
        terms = list(dict.fromkeys(candidate.get("search_terms") or [
            " ".join([candidate.get("artist", ""), candidate.get("title", "")]).strip()
        ]))
        found_by_id = {}
        term_errors = []
        for ti, term in enumerate(terms, 1):
            try:
                items, status, body = search_hitmos(term)
                raw_path = RAW / f"{safe_name(candidate['query_id'])}_{ti:02d}.html"
                raw_path.write_text(body or "", encoding="utf-8", errors="replace")
                raw_count += 1
                if status != "ok":
                    term_errors.append({"search_term": term, "error": status})
                    errors.append({"query_id": candidate["query_id"], "search_term": term, "error": status})
                for item in items:
                    item["search_term"] = term
                    found_by_id.setdefault(item["id"], item)
                print(json.dumps({
                    "query_id": candidate["query_id"], "term": f"{ti}/{len(terms)}",
                    "results": len(items), "unique_candidates": len(found_by_id),
                }, ensure_ascii=False))
            except Exception as exc:
                err = type(exc).__name__ + ":" + str(exc)[:180]
                term_errors.append({"search_term": term, "error": err})
                errors.append({"query_id": candidate["query_id"], "search_term": term, "error": err})
            time.sleep(0.8)

        ranked = []
        for item in found_by_id.values():
            score = score_candidate(candidate, item)
            row = {
                "query_id": candidate["query_id"],
                "source_track_ids": ";".join(candidate.get("source_track_ids", [])),
                "target_yandex_ids": ";".join(candidate.get("target_yandex_ids", [])),
                "wanted_artist": candidate.get("artist", ""),
                "wanted_title": candidate.get("title", ""),
                "provider": "hitmos_fm",
                "provider_track_id": item["id"],
                "found_artist": item["artist"],
                "found_title": item["title"],
                "duration_ms": item["duration_ms"],
                "match_score": score["match_score"],
                "title_score": score["title_score"],
                "artist_score": score["artist_score"],
                "exact_match": score["exact_match"],
                "possible_match": score["possible_match"],
                "matched_title_variant": score["matched_title_variant"],
                "matched_artist_variant": score["matched_artist_variant"],
                "review_only_candidate": score.get("review_only_candidate", False),
                "matched_review_title_variant": score.get("matched_review_title_variant", ""),
                "search_term": item["search_term"],
                "page_url": item["page_url"],
                "download_url": item["download_url"],
                "status": "exact_match" if score["exact_match"] else ("possible_match" if score["possible_match"] else "low_similarity"),
            }
            all_rows.append(row)
            if score["possible_match"]:
                candidate_rows.append(row)
                ranked.append((score, item, row))
        ranked.sort(key=lambda x: (not x[0]["exact_match"], -x[0]["match_score"], -x[0]["title_score"]))

        downloaded_ids = set()
        # Download only independently strong matches. The censored CUPSIZE title is retained as a review-only audio candidate.
        for score, item, row in ranked:
            review_only = bool(score.get("review_only_candidate")) or (candidate["query_id"] == "q091" and not score["exact_match"]
                           and score["artist_score"] >= 0.9 and score["title_score"] >= 0.7)
            if not score["exact_match"] and not review_only:
                continue
            if item["id"] in downloaded_ids:
                continue
            meta, status = download_mp3(candidate, item, review_only=review_only)
            if meta:
                downloads.append({**row, **meta, "download_status": status})
                downloaded_ids.add(item["id"])
            else:
                failures.append({
                    "query_id": candidate["query_id"], "wanted_artist": candidate.get("artist", ""),
                    "wanted_title": candidate.get("title", ""), "provider_track_id": item["id"],
                    "found_artist": item["artist"], "found_title": item["title"],
                    "page_url": item["page_url"], "download_url": item["download_url"],
                    "reason": status, "exact_match": score["exact_match"],
                    "match_score": score["match_score"],
                })
            if len(downloaded_ids) >= 3:
                break

        if not any(x["query_id"] == candidate["query_id"] for x in downloads):
            failures.append({
                "query_id": candidate["query_id"], "wanted_artist": candidate.get("artist", ""),
                "wanted_title": candidate.get("title", ""), "provider_track_id": "",
                "found_artist": "", "found_title": "", "page_url": "", "download_url": "",
                "reason": "no_validated_exact_mp3" if ranked else "no_possible_match_found",
                "search_errors": json.dumps(term_errors, ensure_ascii=False),
            })
        print(json.dumps({
            "progress": f"{qi}/{len(queries)}", "query_id": candidate["query_id"],
            "unique_hits": len(found_by_id), "possible_matches": len(ranked),
            "downloaded": sum(1 for x in downloads if x["query_id"] == candidate["query_id"]),
        }, ensure_ascii=False))

    unique = {}
    for row in downloads:
        unique.setdefault(row["sha256"], row)
    summary = {
        "source": "Hitmos.fm only",
        "source_queue_item": 4,
        "input_file": str(INPUT),
        "query_count": len(queries),
        "search_terms_attempted": sum(len(q.get("search_terms", [])) for q in queries),
        "raw_search_pages_saved": raw_count,
        "all_search_result_rows": len(all_rows),
        "possible_candidate_rows": len(candidate_rows),
        "queries_with_possible_candidates": len({x["query_id"] for x in candidate_rows}),
        "downloaded_valid_mp3_copies": len(downloads),
        "unique_downloaded_mp3_files": len(unique),
        "queries_with_downloaded_mp3": len({x["query_id"] for x in downloads}),
        "query_failures": len(failures),
        "search_errors": len(errors),
        "error_samples": errors[:100],
        "github_run_id": os.environ.get("GITHUB_RUN_ID", ""),
        "read_only": True,
        "production_db_touched": False,
        "other_providers_started": False,
        "note": "Search hits and validated MP3 copies only; no imports, approvals or production writes.",
    }
    write_csv(DOCS / "CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-SEARCH-RESULTS-20261201.csv", all_rows)
    write_csv(DOCS / "CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-CANDIDATES-20261201.csv", candidate_rows)
    write_csv(DOCS / "CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-DOWNLOADS-20261201.csv", downloads)
    write_csv(DOCS / "CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-FAILURES-20261201.csv", failures)
    (DOCS / "CELIKOM-MUSIC-HITMOS-FKCENSOR-PASS2-SUMMARY-20261201.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (OUT / "search_errors.json").write_text(json.dumps(errors, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("FINAL_SUMMARY " + json.dumps(summary, ensure_ascii=False))

if __name__ == "__main__":
    main()
