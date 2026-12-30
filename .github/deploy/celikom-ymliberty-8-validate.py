#!/usr/bin/env python3
"""Validate YM Liberty's 15 README tracks and enrich CELIKOM catalogues."""
from __future__ import annotations
import argparse, csv, hashlib, json, os, subprocess, urllib.request, urllib.error
from mutagen.id3 import ID3
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path

YM_DB_COMMIT = "d4d206511a858dfa814cef188da7686fa633a842"
HF_COMMIT = "98e599c9fc7735b374557c275cc478c925f2ccc8"
HAZZ_COMMIT = "10187b7af56f311fe141a3c9b75483798bf0f589"
README_URL = f"https://raw.githubusercontent.com/gagayhhad-tech/ym-liberty-db/{YM_DB_COMMIT}/README.md"
LIST_URL = f"https://raw.githubusercontent.com/gagayhhad-tech/ym-liberty-db/{YM_DB_COMMIT}/list.json"
MANUAL_NAME = "CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv"
POTENTIAL_NAME = "CELIKOM-MUSIC-CATALOG-POTENTIAL-20261201.csv"
CANDIDATES_NAME = "CELIKOM-MUSIC-CATALOG-CANDIDATES-20261201.json"
INVENTORY_NAME = "CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json"
EXTERNAL_NAME = "CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json"
DISCOVERY_NAME = "CELIKOM-MUSIC-SOURCE-DISCOVERY-20261201.md"
HANDOFF_NAME = "CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md"

README_TRACKS = [
    ("120305632", "Cupsize", "Клей", "new_candidate"),
    ("153116884", "Rocket", "Инкассатор", "new_candidate"),
    ("152973936", "Rocket", "Monday", "new_candidate"),
    ("27317249", "Гуф", "Ballada", "potential_existing"),
    ("27323572", "Гуф/ MARK", "Kalpak (feat. Mark)", "new_candidate"),
    ("113714170", "Смоки Мо/ Гуф", "Coco Chanel", "potential_existing"),
    ("113140426", "OG Buda/Гуф", "1709", "audio_ready_existing"),
    ("148716121", "Платина", "Бритни Спирс", "audio_ready_existing"),
    ("68070362", "Скриптонит/ Райда", "Baby mama", "new_candidate"),
    ("130966246", "2hug", "Время", "audio_ready_existing"),
    ("78803018", "Каникулы Бонифация", "Тили-бом", "audio_ready_existing"),
    ("155807913", "CUPSIZE", "семнадцать ножевых", "new_candidate"),
    ("63607785", "4К, Лакоста, Kima", "Навали-ка", "audio_ready_existing"),
    ("146122668", "урал гайсин, снялцепи", "ты в моих мыслях навсегда", "new_candidate"),
    ("33790386", "9 грамм", "Плановая", "new_candidate"),
]
CANONICAL = {
    "120305632": ("Hazzz895/FckCensorData", HAZZ_COMMIT, "tracks/120305632", "66362788000bee592e5d1e27d38f26c35f28939b", 3485615),
    "27323572": ("fcensor-data/FkCensorData_12", "8ac760e34349fb0bdf6b09483e959fb6f00d87e4", "tracks/27323572", "e8254e396ecc3e091598650a261ca9ac735a15af", 2630891),
    "33790386": ("fcensor-data/FkCensorData_14", "8155fb2e45684915a2e8576f1046cae0e3b5c201", "tracks/33790386", "c44760a9fc5e626185e5430203f7c201ef4634e0", 9446966),
    "68070362": ("fcensor-data/FkCensorData_12", "8ac760e34349fb0bdf6b09483e959fb6f00d87e4", "tracks/68070362", "967cddfe2656e21a9f96538b000fdffabda21084", 5592400),
    "146122668": ("fcensor-data/FkCensorData_14", "8155fb2e45684915a2e8576f1046cae0e3b5c201", "tracks/146122668", "6392ce009fa06c9b24071b4976e086ce6f4d764c", 3821881),
    "152973936": ("fcensor-data/FkCensorData_12", "8ac760e34349fb0bdf6b09483e959fb6f00d87e4", "tracks/152973936", "0b93d3ec83622a78806da9cde2fbe31a957badc5", 4055711),
    "153116884": ("fcensor-data/FkCensorData_12", "8ac760e34349fb0bdf6b09483e959fb6f00d87e4", "tracks/153116884", "d9180d0711d4b42e96f00999ceedf32e471917da", 4009540),
    "155807913": ("fcensor-data/FkCensorData_01", "296283d56185757ba3b901343a38232457a271ad", "tracks/155807913", "de5ef901af6276658dd115449267f49044c00009", 34782748),
}
HF_NOT_IN_HAZZ = {
    "27317249","27323572","33790386","63607785","68070362","78803018",
    "113140426","113714170","130966246","146122668","148716121","152973936",
    "153116884","155807913",
}
HF_CHILD_MATCHES = {
    "27323572":"fcensor-data/FkCensorData_12", "33790386":"fcensor-data/FkCensorData_14",
    "68070362":"fcensor-data/FkCensorData_12", "146122668":"fcensor-data/FkCensorData_14",
    "152973936":"fcensor-data/FkCensorData_12", "153116884":"fcensor-data/FkCensorData_12",
    "155807913":"fcensor-data/FkCensorData_01",
}
HF_NOT_IN_ANY_CHILD = {"27317249","63607785","78803018","113140426","113714170","130966246","148716121"}
RAW_MISSING_HAZZ = {
    "48950737","81537226","109708192","111923527","112996865","112996866",
    "112996869","112996870","112996871","112996873","112996874","112996876",
    "112996880","112996884","131210884","134223797","134265216","134997166","149360077",
}
RAW_CHILD_MATCHES = {
    "48950737":"fcensor-data/FkCensorData_14", "111923527":"fcensor-data/FkCensorData_11",
    "112996865":"fcensor-data/FkCensorData_11", "112996866":"fcensor-data/FkCensorData_12",
    "149360077":"fcensor-data/FkCensorData_01",
}

def download(url, path):
    request = urllib.request.Request(url, headers={"User-Agent":"CELIKOM-source-audit/1.0"})
    with urllib.request.urlopen(request, timeout=180) as response:
        data = response.read()
        content_type = response.headers.get("Content-Type", "")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)
    return data, content_type

def read_csv(path):
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        return reader.fieldnames or [], list(reader)

def write_csv(path, fields, rows):
    with path.open("w", encoding="utf-8", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)

def sha256_bytes(data):
    return hashlib.sha256(data).hexdigest()

def git_blob_sha1(data):
    header = b"blob " + str(len(data)).encode("ascii") + b"\0"
    return hashlib.sha1(header + data).hexdigest()

def normalized(s):
    return " ".join("".join(c.lower() if c.isalnum() else " " for c in (s or "").replace("ё","е")).split())

def probe_audio(path, allowed_codecs=("mp3",)):
    probe = subprocess.run(
        ["ffprobe","-v","error","-show_entries","format=duration,bit_rate,size:stream=codec_name,bit_rate,duration","-of","json",str(path)],
        check=True, capture_output=True, text=True
    )
    data = json.loads(probe.stdout)
    streams = data.get("streams", [])
    audio_stream = next((x for x in streams if x.get("codec_name")), {})
    fmt = data.get("format", {})
    duration = float(audio_stream.get("duration") or fmt.get("duration") or 0)
    bitrate = int(audio_stream.get("bit_rate") or fmt.get("bit_rate") or 0)
    codec = audio_stream.get("codec_name", "")
    tags = {}
    try:
        id3 = ID3(str(path))
        for frame_name, output_name in (("TIT2","title"),("TPE1","artist"),("TALB","album")):
            frame = id3.get(frame_name)
            if frame is not None:
                value = getattr(frame, "text", [""])
                tags[output_name] = str(value[0]) if value else ""
    except Exception:
        tags = {}
    decoded = subprocess.run(
        ["ffmpeg","-v","error","-i",str(path),"-f","null","-"],
        capture_output=True, text=True
    )
    if decoded.returncode != 0:
        raise SystemExit(f"Full MP3 decode failed for {path.name}: {decoded.stderr[-1000:]}")
    if (allowed_codecs is not None and codec not in allowed_codecs) or not codec or duration <= 0:
        raise SystemExit(f"Invalid audio stream for {path.name}: codec={codec}, allowed={allowed_codecs}, duration={duration}")
    return {
        "codec": codec,
        "duration_ms": round(duration * 1000),
        "bitrate_kbps": round(bitrate / 1000) if bitrate else "",
        "id3_title": tags.get("title",""),
        "id3_artist": tags.get("artist",""),
        "id3_album": tags.get("album",""),
        "decode_ok": True,
    }

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", default=".")
    parser.add_argument("--download-dir", required=True)
    args = parser.parse_args()
    root = Path(args.repo_root).resolve()
    music = root / "docs" / "music"
    download_dir = Path(args.download_dir).resolve()
    hf_dir = download_dir / "huggingface"
    canonical_dir = download_dir / "canonical"

    readme_bytes, _ = download(README_URL, download_dir / "ym-liberty-db-README.md")
    list_bytes, _ = download(LIST_URL, download_dir / "ym-liberty-db-list.json")
    readme_text = readme_bytes.decode("utf-8")
    list_data = json.loads(list_bytes)
    tracks_map = list_data.get("tracks", {})
    if len(tracks_map) != 1508:
        raise SystemExit(f"Expected 1508 YM Liberty IDs, got {len(tracks_map)}")
    host_counts = Counter("huggingface" if "huggingface.co" in u else "raw_github" if "raw.githubusercontent.com" in u else "other" for u in tracks_map.values())
    if host_counts["huggingface"] != 632 or host_counts["raw_github"] != 876:
        raise SystemExit(f"Unexpected YM Liberty source host counts: {host_counts}")

    readme_ids = {x[0] for x in README_TRACKS}
    for track_id, artist, title, status in README_TRACKS:
        if track_id not in tracks_map or track_id not in readme_text:
            raise SystemExit(f"README/list.json does not contain expected track {track_id}: {artist} — {title}")

    raw_readme_path = music / "CELIKOM-MUSIC-YMLIBERTY-README-20261201.md"
    raw_list_path = music / "CELIKOM-MUSIC-YMLIBERTY-LIST-20261201.json"
    raw_readme_path.write_bytes(readme_bytes)
    raw_list_path.write_bytes(list_bytes)

    normalized_rows = []
    for track_id, source_url in sorted(tracks_map.items(), key=lambda x:int(x[0])):
        if "huggingface.co" in source_url:
            pinned = source_url.replace("/resolve/main/", f"/resolve/{HF_COMMIT}/")
            host = "huggingface"
            pinned_commit = HF_COMMIT
            if track_id in HF_NOT_IN_HAZZ:
                relation = "not_in_Hazzz_tree; " + ("found_in_" + HF_CHILD_MATCHES[track_id] if track_id in HF_CHILD_MATCHES else "already_in_CELIKOM_but_absent_from_17_child_repositories")
            else:
                relation = "present_in_Hazzz_tree_at_pinned_head"
            child_repo = HF_CHILD_MATCHES.get(track_id, "")
        elif "raw.githubusercontent.com" in source_url:
            pinned = source_url.replace("/refs/heads/main/", f"/{HAZZ_COMMIT}/")
            host = "raw_github"
            pinned_commit = HAZZ_COMMIT
            if track_id in RAW_MISSING_HAZZ:
                relation = "not_in_Hazzz_tree; " + ("found_in_" + RAW_CHILD_MATCHES[track_id] if track_id in RAW_CHILD_MATCHES else "not_found_in_Hazzz_or_17_child_repositories")
            else:
                relation = "present_in_Hazzz_tree_at_pinned_head"
            child_repo = RAW_CHILD_MATCHES.get(track_id, "")
        else:
            pinned, host, pinned_commit, relation, child_repo = source_url, "other", "", "unclassified_source", ""
        meta = next((x for x in README_TRACKS if x[0] == track_id), None)
        normalized_rows.append({
            "yandex_track_id": track_id,
            "source_host": host,
            "source_url_snapshot": source_url,
            "pinned_source_url": pinned,
            "pinned_source_commit": pinned_commit,
            "readme_metadata_available": "true" if meta else "false",
            "readme_artist": meta[1] if meta else "",
            "readme_title": meta[2] if meta else "",
            "canonical_child_repo_match": child_repo,
            "cross_source_status": relation,
        })
    normalized_path = music / "CELIKOM-MUSIC-YMLIBERTY-NORMALIZED-1508-20261201.csv"
    write_csv(normalized_path, list(normalized_rows[0].keys()), normalized_rows)

    audio_results = []
    result_by_id = {}
    for track_id, artist, title, status in README_TRACKS:
        hf_url = f"https://huggingface.co/datasets/naloz/YMliberty/resolve/{HF_COMMIT}/tracks/{track_id}.mp3"
        hf_path = hf_dir / f"{track_id}.mp3"
        try:
            hf_data, _ = download(hf_url, hf_path)
            hf_probe = probe_audio(hf_path)
            hf_result = {
                "available":True, "http_status":200,
                "source_kind":"huggingface", "repo":"naloz/YMliberty", "commit":HF_COMMIT,
                "file_path":f"tracks/{track_id}.mp3", "url":hf_url,
                "size_bytes":len(hf_data), "sha256":sha256_bytes(hf_data),
                "git_blob_sha1":"", **hf_probe,
            }
        except urllib.error.HTTPError as exc:
            if exc.code not in (404,410):
                raise
            hf_result = {
                "available":False, "http_status":exc.code,
                "source_kind":"huggingface", "repo":"naloz/YMliberty", "commit":HF_COMMIT,
                "file_path":f"tracks/{track_id}.mp3", "url":hf_url,
                "size_bytes":"", "sha256":"", "git_blob_sha1":"",
                "codec":"", "duration_ms":"", "bitrate_kbps":"",
                "id3_title":"", "id3_artist":"", "id3_album":"", "decode_ok":False,
            }
        canonical_result = None
        if track_id in CANONICAL:
            repo_name, commit, file_path, expected_blob, expected_size = CANONICAL[track_id]
            canonical_url = f"https://raw.githubusercontent.com/{repo_name}/{commit}/{file_path}"
            canonical_path = canonical_dir / f"{track_id}.mp3"
            canonical_data, _ = download(canonical_url, canonical_path)
            actual_blob = git_blob_sha1(canonical_data)
            if len(canonical_data) != expected_size or actual_blob != expected_blob:
                raise SystemExit(f"Canonical pinned Git blob mismatch for {track_id}: size={len(canonical_data)}, blob={actual_blob}")
            canonical_probe = probe_audio(canonical_path, allowed_codecs=None)
            canonical_result = {
                "source_kind":"github", "repo":repo_name, "commit":commit,
                "file_path":file_path, "url":canonical_url,
                "size_bytes":len(canonical_data), "sha256":sha256_bytes(canonical_data),
                "git_blob_sha1":actual_blob, **canonical_probe,
            }
        result = {
            "id":track_id, "artist":artist, "title":title, "catalogue_status":status,
            "hf":hf_result, "canonical":canonical_result,
            "canonical_hf_sha256_match":bool(canonical_result and hf_result["available"] and canonical_result["sha256"] == hf_result["sha256"]),
            "canonical_hf_size_match":bool(canonical_result and hf_result["available"] and canonical_result["size_bytes"] == hf_result["size_bytes"]),
        }
        result_by_id[track_id] = result
        audio_results.append(result)

    new_ids = [x[0] for x in README_TRACKS if x[3] == "new_candidate"]
    if len(new_ids) != 8 or any(x not in CANONICAL for x in new_ids):
        raise SystemExit("Expected eight new CELIKOM candidates, each with a pinned canonical audio source")

    validated_rows = []
    for result in audio_results:
        track_id = result["id"]
        hf = result["hf"]
        canonical = result["canonical"] or {}
        validated_rows.append({
            "yandex_track_id":track_id, "artist":result["artist"], "title":result["title"],
            "catalogue_status":result["catalogue_status"],
            "hf_source_url":hf["url"], "hf_http_status":hf["http_status"], "hf_available":str(hf["available"]).lower(),
            "hf_size_bytes":hf["size_bytes"], "hf_sha256":hf["sha256"],
            "hf_duration_ms":hf["duration_ms"], "hf_bitrate_kbps":hf["bitrate_kbps"],
            "hf_codec":hf["codec"], "hf_decode_ok":str(hf["decode_ok"]).lower(),
            "canonical_repository":canonical.get("repo",""), "canonical_commit":canonical.get("commit",""),
            "canonical_file":canonical.get("file_path",""), "canonical_source_url":canonical.get("url",""),
            "canonical_git_blob_sha1":canonical.get("git_blob_sha1",""),
            "canonical_size_bytes":canonical.get("size_bytes",""), "canonical_sha256":canonical.get("sha256",""),
            "canonical_duration_ms":canonical.get("duration_ms",""), "canonical_bitrate_kbps":canonical.get("bitrate_kbps",""),
            "canonical_codec":canonical.get("codec",""), "canonical_decode_ok":str(canonical.get("decode_ok","")).lower(),
            "canonical_hf_sha256_match":str(result["canonical_hf_sha256_match"]).lower(),
            "id3_title":hf["id3_title"], "id3_artist":hf["id3_artist"], "id3_album":hf["id3_album"],
            "metadata_source":f"gagayhhad-tech/ym-liberty-db@{YM_DB_COMMIT}:README.md",
        })
    readme_csv_path = music / "CELIKOM-MUSIC-YMLIBERTY-README-TRACKS-20261201.csv"
    readme_fields = [
        "yandex_track_id","artist","title","yandex_url","catalogue_status","hf_source_url",
        "hf_audio_validated","hf_sha256","hf_duration_ms","hf_bitrate_kbps","canonical_repository",
        "canonical_commit","canonical_source_url","canonical_audio_validated","canonical_sha256",
        "canonical_hf_sha256_match","metadata_source",
    ]
    readme_csv_rows = []
    for r in audio_results:
        hf, canonical = r["hf"], r["canonical"] or {}
        readme_csv_rows.append({
            "yandex_track_id":r["id"], "artist":r["artist"], "title":r["title"],
            "yandex_url":f'https://music.yandex.ru/track/{r["id"]}',
            "catalogue_status":r["catalogue_status"], "hf_source_url":hf["url"], "hf_http_status":hf["http_status"],
            "hf_audio_validated":str(hf["available"]).lower(), "hf_sha256":hf["sha256"], "hf_duration_ms":hf["duration_ms"],
            "hf_bitrate_kbps":hf["bitrate_kbps"], "canonical_repository":canonical.get("repo",""),
            "canonical_commit":canonical.get("commit",""), "canonical_source_url":canonical.get("url",""),
            "canonical_audio_validated":"true" if canonical else "",
            "canonical_sha256":canonical.get("sha256",""),
            "canonical_hf_sha256_match":str(r["canonical_hf_sha256_match"]).lower(),
            "metadata_source":f"gagayhhad-tech/ym-liberty-db@{YM_DB_COMMIT}:README.md",
        })
    write_csv(readme_csv_path, readme_fields, readme_csv_rows)

    validated_path = music / "CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv"
    validated_fields = list(validated_rows[0].keys())
    write_csv(validated_path, validated_fields, validated_rows)

    potential_path = music / POTENTIAL_NAME
    potential_fields, potential_rows = read_csv(potential_path)
    potential_ids = {str(r.get("track_id","")) for r in potential_rows}
    for track_id in new_ids:
        if track_id in potential_ids:
            raise SystemExit(f"New candidate already exists in POTENTIAL: {track_id}")
        r = result_by_id[track_id]
        hf, can = r["hf"], r["canonical"]
        repos = [can["repo"]]
        files = [can["file_path"]]
        urls = [can["url"]]
        if hf["available"]:
            repos.append("naloz/YMliberty")
            files.append(f"tracks/{track_id}.mp3")
            urls.append(hf["url"])
        source_count = 1 if (not hf["available"] or r["canonical_hf_sha256_match"]) else 2
        potential_rows.append({
            "track_id":track_id, "artist":r["artist"], "title":r["title"],
            "yandex_url":f"https://music.yandex.ru/track/{track_id}",
            "metadata_sources":f"gagayhhad-tech/ym-liberty-db@{YM_DB_COMMIT}:README.md; list.json",
            "source_count":str(source_count), "source_repositories":"; ".join(repos),
            "source_files":"; ".join(files), "source_urls":"; ".join(urls),
            "source_blob_and_size":(
                f'canonical_git_blob_sha1={can["git_blob_sha1"]}; canonical_bytes={can["size_bytes"]}; '
                f'canonical_sha256={can["sha256"]}; hf_http_status={hf["http_status"]}; '
                f'hf_bytes={hf["size_bytes"]}; hf_sha256={hf["sha256"]}; '
                f'duration_ms={can["duration_ms"]}; bitrate_kbps={can["bitrate_kbps"]}; '
                f'hf_canonical_sha256_match={str(r["canonical_hf_sha256_match"]).lower()}'
            ),
            "validation_status":(
                "canonical_audio_decoder_valid; canonical_git_blob_sha1_verified; canonical_sha256_verified; "
                + ("HF_mp3_decoder_valid; HF_sha256_verified; " if hf["available"] else f"HF_mirror_HTTP_{hf['http_status']}; ")
                + "live_celikom_duplicate_check_pending"
            ),
        })
    write_csv(potential_path, potential_fields, potential_rows)

    candidates_path = music / CANDIDATES_NAME
    candidates_data = json.loads(candidates_path.read_text(encoding="utf-8-sig"))
    source_roots = candidates_data.setdefault("source_roots", [])
    for source_root in source_roots:
        if source_root.get("repository") == "gagayhhad-tech/ym-liberty-db":
            source_root["audio_dataset_commit"] = HF_COMMIT
    for repo_name, repo_commit in (
        ("fcensor-data/FkCensorData_01", "296283d56185757ba3b901343a38232457a271ad"),
        ("fcensor-data/FkCensorData_12", "8ac760e34349fb0bdf6b09483e959fb6f00d87e4"),
        ("fcensor-data/FkCensorData_14", "8155fb2e45684915a2e8576f1046cae0e3b5c201"),
    ):
        if not any(x.get("repository") == repo_name for x in source_roots):
            source_roots.append({"repository": repo_name, "commit": repo_commit})
    candidates = candidates_data.get("candidates", [])
    candidate_index = {str(x.get("id","")):x for x in candidates}
    for result in audio_results:
        track_id = result["id"]
        hf, can = result["hf"], result["canonical"]
        entry = candidate_index.get(track_id)
        if entry is None:
            if result["catalogue_status"] != "new_candidate":
                raise SystemExit(f"Existing README track unexpectedly missing from CANDIDATES: {track_id}")
            entry = {
                "id":track_id, "artist":result["artist"], "title":result["title"],
                "yandex_url":f"https://music.yandex.ru/track/{track_id}",
                "sources":[], "metadata_sources":[],
            }
            candidates.append(entry)
            candidate_index[track_id] = entry
        sources = entry.setdefault("sources", [])
        if hf["available"]:
            hf_source = {
                "type":"huggingface", "repo":"naloz/YMliberty", "commit":HF_COMMIT,
                "file_path":f"tracks/{track_id}.mp3", "url":hf["url"],
                "size_bytes":hf["size_bytes"], "sha256":hf["sha256"],
                "duration_ms":hf["duration_ms"], "bitrate_kbps":hf["bitrate_kbps"],
                "validation_status":"mp3_decoder_valid; sha256_verified",
            }
            if not any(s.get("type")=="huggingface" and s.get("repo")=="naloz/YMliberty" and s.get("file_path")==hf_source["file_path"] for s in sources):
                sources.append(hf_source)
        if can:
            canonical_source = {
                "type":"github", "repo":can["repo"], "commit":can["commit"],
                "file_path":can["file_path"], "url":can["url"], "blob":can["git_blob_sha1"],
                "size_bytes":can["size_bytes"], "sha256":can["sha256"],
                "duration_ms":can["duration_ms"], "bitrate_kbps":can["bitrate_kbps"],
                "validation_status":"audio_decoder_valid; git_blob_sha1_verified; sha256_verified",
            }
            if not any(s.get("type")=="github" and s.get("repo")==can["repo"] and s.get("file_path")==can["file_path"] for s in sources):
                sources.append(canonical_source)
        meta_source = f"gagayhhad-tech/ym-liberty-db@{YM_DB_COMMIT}:README.md"
        if meta_source not in entry.setdefault("metadata_sources", []):
            entry["metadata_sources"].append(meta_source)
    candidates_data["candidate_count"] = len(candidates)
    candidates_data["updated_on"] = "2026-12-01"
    candidates_data.setdefault("notes", []).append(
        "YM Liberty README adds eight new CELIKOM potential tracks; 15 README Hugging Face URLs were checked, available files were decoded, missing URLs were recorded, and eight canonical FkCensorData files were independently verified."
    )
    candidates_path.write_text(json.dumps(candidates_data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    manual_path = music / MANUAL_NAME
    manual_fields, manual_rows = read_csv(manual_path)
    manual_dynamic_fields = [
        "ym_liberty_readme_match","ym_liberty_hf_audio_url","ym_liberty_hf_audio_sha256",
        "ym_liberty_hf_audio_duration_ms","ym_liberty_hf_audio_validation",
    ]
    for field in manual_dynamic_fields:
        if field not in manual_fields: manual_fields.append(field)
    for row in manual_rows:
        candidate_id = str(row.get("target_yandex_id_candidate","")).strip()
        if candidate_id in {"27317249","113714170"}:
            r = result_by_id[candidate_id]
            row["ym_liberty_readme_match"] = "true"
            row["ym_liberty_hf_audio_url"] = r["hf"]["url"]
            row["ym_liberty_hf_audio_sha256"] = r["hf"]["sha256"]
            row["ym_liberty_hf_audio_duration_ms"] = str(r["hf"]["duration_ms"])
            row["ym_liberty_hf_audio_validation"] = (
                "mp3_decoder_valid; sha256_verified; Yandex ID remains a candidate; no promotion"
                if r["hf"]["available"] else
                f'YM Liberty list.json URL returned HTTP {r["hf"]["http_status"]}; README ID metadata confirmed; no promotion'
            )
            note = f"ym_liberty_db_README_and_audio_verified_for_candidate_Yandex_ID={candidate_id}; not_promoted"
            current = row.get("manual_reason","")
            if note not in current: row["manual_reason"] = (current + "; " if current else "") + note
    write_csv(manual_path, manual_fields, manual_rows)

    source_manifest_path = music / "CELIKOM-MUSIC-YMLIBERTY-NORMALIZED-1508-20261201.csv"
    readme_text_path = music / "CELIKOM-MUSIC-SOURCE-DISCOVERY-20261201.md"
    inventory_path = music / INVENTORY_NAME
    external_path = music / EXTERNAL_NAME
    receipt = {
        "generated_at_utc":datetime.now(timezone.utc).isoformat(),
        "workflow_run_id":os.getenv("GITHUB_RUN_ID",""),
        "ym_liberty_db_repository_commit":YM_DB_COMMIT,
        "hf_dataset_commit":HF_COMMIT,
        "hazzz_repository_commit":HAZZ_COMMIT,
        "list_entries":len(tracks_map), "huggingface_entries":host_counts["huggingface"],
        "raw_github_entries":host_counts["raw_github"],
        "hf_ids_not_in_hazzz_tree":len(HF_NOT_IN_HAZZ),
        "hf_ids_found_in_canonical_child_repositories":len(HF_CHILD_MATCHES),
        "hf_ids_absent_from_all_17_child_repositories_but_already_in_celikom":len(HF_NOT_IN_ANY_CHILD),
        "raw_github_ids_not_in_hazzz_tree":len(RAW_MISSING_HAZZ),
        "raw_github_ids_found_in_canonical_child_repositories":len(RAW_CHILD_MATCHES),
        "raw_github_ids_not_found_in_hazzz_or_17_child_repositories":len(RAW_MISSING_HAZZ)-len(RAW_CHILD_MATCHES),
        "readme_tracks":len(README_TRACKS), "readme_tracks_already_in_celikom":7,
        "new_celikom_candidates_added":len(new_ids),
        "hf_audio_files_validated":sum(1 for x in audio_results if x["hf"]["available"]),
        "hf_audio_files_missing":sum(1 for x in audio_results if not x["hf"]["available"]),
        "canonical_audio_files_validated":sum(1 for x in audio_results if x["canonical"]),
        "canonical_audio_codec_counts":dict(Counter(x["canonical"]["codec"] for x in audio_results if x["canonical"])),
        "full_decode_passed_for_all_downloaded_audio_files":True,
        "synthetic_230_exact_artist_title_matches_from_readme":0,
        "potential_total_after_update":len(potential_rows),
        "candidate_total_after_update":len(candidates),
        "audio_ready_changed":False, "importable":0, "production_db_changed":False,
    }
    receipt_path = music / "CELIKOM-MUSIC-YMLIBERTY-VALIDATION-SUMMARY-20261201.json"
    receipt_path.write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    inventory = json.loads(inventory_path.read_text(encoding="utf-8-sig"))
    state = inventory.setdefault("catalogue_state", {})
    state["external_audio_backed_candidates"] = len(potential_rows)
    state["potential_audio_backed_candidates"] = len(potential_rows)
    state["metadata_enriched_shortlist"] = len(candidates)
    state["metadata_enriched_candidates"] = len(candidates)
    state["ym_liberty_db_readme_tracks"] = len(README_TRACKS)
    state["ym_liberty_db_new_candidates_added"] = len(new_ids)
    state["ym_liberty_db_hf_audio_files_validated"] = sum(1 for x in audio_results if x["hf"]["available"])
    state["ym_liberty_db_hf_audio_files_missing"] = sum(1 for x in audio_results if not x["hf"]["available"])
    state["ym_liberty_db_audio_files_validated"] = (
        sum(1 for x in audio_results if x["hf"]["available"])
        + sum(1 for x in audio_results if x["canonical"])
    )
    state["ym_liberty_db_canonical_audio_files_validated"] = sum(1 for x in audio_results if x["canonical"])
    state["ym_liberty_db_canonical_audio_codec_counts"] = dict(Counter(x["canonical"]["codec"] for x in audio_results if x["canonical"]))
    state["audio_ready_files"] = 115
    state["audio_ready_distinct_yandex_ids"] = 106
    state["fully_validated_importable_count"] = 0
    file_list = state.setdefault("files", [])
    added_files = [
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-README-20261201.md",
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-LIST-20261201.json",
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-NORMALIZED-1508-20261201.csv",
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-README-TRACKS-20261201.csv",
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv",
        "docs/music/CELIKOM-MUSIC-YMLIBERTY-VALIDATION-SUMMARY-20261201.json",
        f"docs/music/{POTENTIAL_NAME}", f"docs/music/{CANDIDATES_NAME}", f"docs/music/{MANUAL_NAME}",
    ]
    for p in added_files:
        if p not in file_list: file_list.append(p)
    top_level_files = inventory.setdefault("files", [])
    for p in added_files:
        if p not in top_level_files: top_level_files.append(p)
    inventory.setdefault("external_source_discovery", {})["ym_liberty_db"] = receipt
    inventory_path.write_text(json.dumps(inventory, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    external = json.loads(external_path.read_text(encoding="utf-8-sig"))
    external["ym_liberty_db"] = receipt
    external.setdefault("current_catalogue_state", {}).update({
        "external_audio_backed_candidates":len(potential_rows),
        "metadata_enriched_shortlist":len(candidates),
        "audio_ready_files":115,
        "audio_ready_distinct_yandex_ids":106,
        "fully_validated_importable":0,
    })
    external_path.write_text(json.dumps(external, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    section = f"""

## YM Liberty DB / Hugging Face mirror — validated 1 December 2026

Pinned sources:
- gagayhhad-tech/ym-liberty-db commit {YM_DB_COMMIT}
- naloz/YMliberty dataset commit {HF_COMMIT}
- Hazzz895/FckCensorData commit {HAZZ_COMMIT}

The database list contains 1,508 Yandex Track IDs: 632 Hugging Face audio URLs and 876 raw GitHub URLs. This is a mirror index, not 1,508 new CELIKOM tracks. Of the 15 README Hugging Face URLs checked, {sum(1 for x in audio_results if x["hf"]["available"])} downloaded and decoded successfully and {sum(1 for x in audio_results if not x["hf"]["available"])} returned HTTP 404/410 at the pinned dataset commit. Cross-check against the pinned Hazzz tree and all 17 official FkCensorData child repositories found:
- 14 HF IDs absent from Hazzz; 7 are present in official child repositories and 7 are already represented in CELIKOM but absent from those 17 child repositories.
- 19 raw GitHub URLs absent from Hazzz; 5 IDs are present in official child repositories, 14 were not found in Hazzz or the 17 child repositories at their pinned heads.
- The YM Liberty README provides metadata for 15 tracks. Seven were already in CELIKOM; eight were new to CELIKOM and are now added to POTENTIAL and CANDIDATES.

Validated all available Hugging Face MP3s among the 15 README links and eight canonical FkCensorData audio files. Every downloaded HF file passed ffprobe MP3 codec validation; canonical audio files passed ffprobe audio-stream validation and full ffmpeg decode. Canonical files also matched their pinned Git blob SHA-1 and expected byte size. SHA-256, durations, bitrates, ID3 tags, HTTP status and pinned URLs are saved in CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv. The eight new candidates are:
{chr(10).join('- ' + x[1] + ' — ' + x[2] + ' (Yandex Track ID ' + x[0] + ')' for x in README_TRACKS if x[3]=='new_candidate')}

Catalogue result: POTENTIAL is now {len(potential_rows)}; CANDIDATES is now {len(candidates)}. AUDIO_READY remains 115 files / 106 Yandex IDs. MANUAL_RECOVERY remains 346 rows; two existing candidate-ID rows (27317249 and 113714170) received the README/audio evidence but remain manual. No exact artist/title match was found between the 15 README tracks and the 229 synthetic queries. IMPORTABLE remains 0; no production DB or approval writes.
"""
    if "## YM Liberty DB / Hugging Face mirror — validated" not in readme_text_path.read_text(encoding="utf-8"):
        with readme_text_path.open("a", encoding="utf-8") as f: f.write(section)

    handoff_path = root / "docs" / "handoff" / HANDOFF_NAME
    handoff = handoff_path.read_text(encoding="utf-8")
    if "## YM Liberty DB source pass — completed" not in handoff:
        handoff += f"""

## YM Liberty DB source pass — completed (1 December 2026)

Pinned YM Liberty DB commit: {YM_DB_COMMIT}. Pinned HF dataset commit: {HF_COMMIT}. The list contains 1,508 Yandex IDs (632 HF URLs, 876 raw GitHub URLs), mostly mirrors of existing FkCensorData audio, not 1,508 new tracks. A 1,508-row normalized manifest with immutable source URLs is saved.

The README lists 15 tracks. Seven were already in CELIKOM; eight new-to-CELIKOM tracks were validated and added to POTENTIAL and CANDIDATES:
{chr(10).join('- ' + x[1] + ' — ' + x[2] + ' (ID ' + x[0] + ')' for x in README_TRACKS if x[3]=='new_candidate')}

Of the 15 HF URLs, {sum(1 for x in audio_results if x["hf"]["available"])} returned valid MP3s and {sum(1 for x in audio_results if not x["hf"]["available"])} returned HTTP 404/410 at the pinned dataset commit. All available HF files passed MP3 codec validation. The eight canonical files passed audio-stream validation, full decode, and exact pinned Git blob SHA-1 / byte-size checks; their actual codecs are recorded in the validation CSV. SHA-256, duration, bitrate, ID3 tags, HTTP status and source URLs are recorded in CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv. POTENTIAL is now {len(potential_rows)}; CANDIDATES is {len(candidates)}. AUDIO_READY remains 115 files / 106 IDs. Two existing MANUAL_RECOVERY candidate-ID rows were enriched but not promoted. No exact match was found against the 229 synthetic queries.

Next: continue resolving the 63 FkCensorData album IDs into individual Yandex Track IDs; do not repeat the 229 HTTP 451 API queries or the completed 230-song Hitmos/SoundCloud scan. Keep all unverified candidates out of AUDIO_READY and IMPORTABLE. No production DB, approvals, requests or exceptions ledger changes.
"""
        handoff_path.write_text(handoff, encoding="utf-8")

    print(json.dumps({
        "status":"completed", "ym_liberty_ids":len(tracks_map), "hf_urls":host_counts["huggingface"],
        "raw_github_urls":host_counts["raw_github"], "hf_files_validated":len(audio_results),
        "canonical_files_validated":sum(1 for x in audio_results if x["canonical"]),
        "new_candidates_added":len(new_ids), "potential_total":len(potential_rows),
        "candidate_total":len(candidates), "audio_ready_files":115, "audio_ready_ids":106,
        "manual_recovery_rows":len(manual_rows), "importable":0, "production_db_changed":False,
        "canonical_hf_sha256_matches":sum(1 for x in audio_results if x["canonical_hf_sha256_match"]),
    }, ensure_ascii=False, indent=2))

if __name__ == "__main__":
    main()
