#!/usr/bin/env python3
"""Read-only A1-564 decoder-gap audit of an existing CELIKOM diagnostic TXT.

This never inspects audio, hooks a decoder or treats A1-481's hard-coded
UNPROVEN verdict as evidence of playback failure. It reports exactly where
already-observed A1-512/A1-513 records stop proving a same-source chain.
"""

import argparse
import json
from pathlib import Path
import re
import sys

JOIN_EVENT = "A1_562_IDB_CURRENT_READ_A1512_JOIN"
MEDIA_EVENT = "A1_513_IDB_CURRENT_PERIOD_MEDIAITEM"
COVERAGE_JOIN = "A1_CURRENT_PERIOD_TRACK_ID_JOIN_COVERAGE"
COVERAGE_MEDIA = "A1_513_IDB_READONLY_COVERAGE"
ID_PATTERN = re.compile(r"[1-9][0-9]{0,23}\Z")
MAX_INPUT_BYTES = 8 * 1024 * 1024
MAX_PAIR_DISTANCE_MS = 30 * 60 * 1000
KEY_PAIRS = (
    ("source_token", "source_token"),
    ("holder_token", "period_token"),
    ("track_token", "track_token"),
    ("wrapper_token", "wrapper_token"),
    ("album_token", "album_token"),
    ("read_ds_token", "data_source_token"),
    ("setter_epoch", "setter_epoch"),
    ("idb_id", "idb_id"),
)


def fields(line: str) -> dict[str, str]:
    """Consume only event-style fields, not free-form log text."""
    marker = line.find("event=")
    if marker < 0 or marker > 200 or len(line) > 16000:
        return {}
    result = {}
    for piece in line[marker:].strip().split(";"):
        if "=" in piece:
            key, value = piece.split("=", 1)
            if key and key not in result:
                result[key] = value
    return result


def is_valid_token(value: str | None) -> bool:
    return bool(value) and value not in {
        "NONE", "NULL", "UNAVAILABLE", "UNKNOWN", "NOT_OBSERVED", "-1",
    }


def complete(event: dict[str, str], side: str) -> bool:
    if event.get("idb_complete") != "YES":
        return False
    if not ID_PATTERN.fullmatch(event.get("idb_id", "")):
        return False
    if not event.get("observed_at_ms", "").isdecimal():
        return False
    return all(is_valid_token(event.get(k)) for pair in KEY_PAIRS
               for k in (pair[0] if side == "join" else pair[1],))


def inspect(lines) -> dict[str, object]:
    joins, media, summaries = [], [], {}
    hardcoded_a1481 = 0
    for line in lines:
        event = fields(line)
        name = event.get("event")
        if name == JOIN_EVENT:
            joins.append(event)
        elif name == MEDIA_EVENT:
            media.append(event)
        elif name in (COVERAGE_JOIN, COVERAGE_MEDIA):
            summaries[name] = event
        elif name == "A1_481_FORENSIC_SUMMARY":
            hardcoded_a1481 += 1

    valid_joins = [x for x in joins if complete(x, "join")]
    valid_media = [x for x in media if complete(x, "media")]
    # Match the actual eight-field tuple, never title, artist, MediaSession ID,
    # aggregate counters or a nearby track's public ID.
    media_index = {}
    for item in valid_media:
        key = tuple(item[right] for _, right in KEY_PAIRS)
        media_index.setdefault(key, []).append(int(item["observed_at_ms"]))
    matched = sum(
        any(abs(int(join["observed_at_ms"]) - observed_ms) <= MAX_PAIR_DISTANCE_MS
            for observed_ms in media_index.get(
                tuple(join[left] for left, _ in KEY_PAIRS), ()))
        for join in valid_joins
    )

    if matched:
        edge = "PROVEN_AT_OBSERVATION"
        detail = "EXACT_A1512_A1513_SAME_SOURCE_AND_DATASOURCE"
    elif valid_joins and valid_media:
        edge = "UNPROVEN"
        detail = "JOIN_AND_MEDIAITEM_DIFFERENT_OR_UNPAIRED"
    elif valid_joins:
        edge = "UNPROVEN"
        detail = "A1513_MEDIAITEM_PROOF_MISSING"
    elif valid_media:
        edge = "UNPROVEN"
        detail = "A1512_SAME_READ_JOIN_MISSING"
    elif joins or media:
        edge = "UNPROVEN"
        detail = "INCOMPLETE_OR_REJECTED_EXACT_RECORDS"
    else:
        edge = "UNPROVEN"
        detail = "NO_EXACT_EVENT_RECORDS_IN_THIS_EXPORT"

    def aggregate(event, key):
        raw = summaries.get(event, {}).get(key)
        return int(raw) if raw is not None and raw.isdecimal() else None

    return {
        "event": "A1_564_DECODER_GAP_PROBE",
        "source_period_mediaitem_datasource": edge,
        "source_detail": detail,
        "exact_paired_observations": matched,
        "a1512_exact_records": len(valid_joins),
        "a1513_exact_records": len(valid_media),
        "a1512_total_records": len(joins),
        "a1513_total_records": len(media),
        "a1512_aggregate_joins": aggregate(COVERAGE_JOIN, "idb_join_successes"),
        "a1513_aggregate_complete": aggregate(COVERAGE_MEDIA, "complete_successes"),
        "a1481_hardcoded_summaries": hardcoded_a1481,
        "source_to_decoder": "UNPROVEN_NO_EXACT_DECODER_OUTPUT_WITNESS",
        "decoder_to_audio_output": "UNPROVEN_NO_OUTPUT_WITNESS",
        "audio_broken": "NOT_DETERMINED",
    }


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("diagnostic_txt", type=Path, help="Existing CELIKOM-A1-Diagnostics TXT")
    parser.add_argument("--json", action="store_true", help="Print redacted machine-readable report")
    args = parser.parse_args(argv)
    try:
        if args.diagnostic_txt.stat().st_size > MAX_INPUT_BYTES:
            raise ValueError("diagnostic file exceeds 8 MiB limit")
        with args.diagnostic_txt.open("r", encoding="utf-8", errors="replace") as stream:
            report = inspect(stream)
    except (OSError, ValueError) as error:
        print(f"A1_564_INPUT_ERROR: {error}", file=sys.stderr)
        return 2
    if args.json:
        print(json.dumps(report, ensure_ascii=False, indent=2, sort_keys=True))
    else:
        print("A1_564_DECODER_GAP_PROBE " + " ".join(
            f"{key}={value if value is not None else 'UNKNOWN'}"
            for key, value in report.items() if key != "event"))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
