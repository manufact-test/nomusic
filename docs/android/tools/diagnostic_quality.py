#!/usr/bin/env python3
"""Offline quality audit of CELIKOM enum-only diagnostic exports. No network."""
import argparse
from collections import Counter
import json
from pathlib import Path
import re
import unittest

ROW = re.compile(r"event=([A-Z0-9_]+);origin=([A-Z0-9_.$#():<>]+);error=([A-Z0-9_.$#():<>]+);thread=(MAIN|OTHER)")
RUN = re.compile(r"SEQ_([1-9][0-9]*)_COUNT_([1-9][0-9]*)")
BUCKETS = {"NONE", "ONE", "FEW", "MANY"}
SNAPSHOT = re.compile(r"RETAINED_(\d+)_PREFIX_(\d+)_TAIL_(\d+)_UNREAD_(\d+)")
QUALITY = re.compile(r"WRITE_FAILURES_(\d+)_CONTEXT_MISSING_(\d+)_FILTERED_(\d+)")


def audit(lines):
    seen = {"main": Counter(), "passport": Counter()}
    part = "main"
    invalid = 0
    trim = Counter()
    summary = Counter()
    runs = []
    dropped = []
    markers = 0
    snapshots = {"main": [], "passport": []}
    snapshot_bytes = {"main": [], "passport": []}
    export_quality = {"main": [], "passport": []}
    for line in lines:
        line = line.strip()
        if not line:
            continue
        match = ROW.fullmatch(line)
        if not match:
            invalid += 1
            continue
        event, origin, outcome, thread = match.groups()
        if event == "PASSPORT_LOG_SECTION":
            part = "passport"
        seen[part][line] += 1
        if event == "LOG_TRIMMED":
            trim[part] += 1
        if event == "DIAGNOSTIC_FILE_SNAPSHOT" and origin == part.upper():
            snapshots[part].append(outcome if outcome in {"OK", "MISSING", "IO_ERROR", "SHORT_READ"} else "UNKNOWN")
        if event == "DIAGNOSTIC_FILE_SNAPSHOT_BYTES" and origin == part.upper():
            m = SNAPSHOT.fullmatch(outcome)
            snapshot_bytes[part].append(dict(zip(("retained", "prefix", "tail", "unread"), map(int, m.groups()))) if m else None)
        if event == "DIAGNOSTIC_EXPORT_QUALITY" and origin == part.upper() + "_PROCESS_LOCAL":
            m = QUALITY.fullmatch(outcome)
            export_quality[part].append(dict(zip(("write_failures", "context_missing", "filtered"), map(int, m.groups()))) if m else None)
        if part != "main":
            continue
        if event == "DIAGNOSTIC_BETA_BUILD":
            markers += 1
        if event.endswith("_SUMMARY") or event == "AUDIO_TRACKID_BETA":
            if outcome in BUCKETS:
                summary[outcome] += 1
        if event == "AUDIO_ORDERED_TRACE":
            if origin == "DROPPED_EVENTS" and outcome.isdecimal():
                dropped.append(int(outcome))
            elif (m := RUN.fullmatch(outcome)):
                runs.append(tuple(map(int, m.groups())))
            else:
                invalid += 1
    expected = dropped[0] + 1 if len(dropped) == 1 else 1
    gaps = 0
    for start, count in runs:
        if start != expected:
            gaps += 1
        expected = start + count
    # A complete retained sequence is not a complete process history.
    # Missing, duplicate or unrecognized quality fields remain unknown.
    def single(values):
        return values[0] if len(values) == 1 else None
    local_exports = {}
    for p in seen:
        status = single(snapshots[p])
        counts = single(snapshot_bytes[p])
        quality = single(export_quality[p])
        local_exports[p] = {
            "snapshot_state": status,
            "snapshot_bytes": counts,
            "export_counters": quality,
            "known_loss": bool(trim[p] or (counts and any(counts[k] for k in ("prefix", "tail", "unread")))
                               or (quality and any(quality.values())) or status in {"MISSING", "IO_ERROR", "SHORT_READ"}),
            "metadata_complete": status == "OK" and counts is not None and quality is not None,
        }
    return {
        "local_exports": local_exports,
        "sections": {p: {"rows": sum(c.values()), "distinct_rows": len(c),
                         "repeated_rows": sum(c.values()) - len(c),
                         "trim_markers": trim[p]} for p, c in seen.items()},
        "malformed_rows": invalid,
        "build_marker_rows": markers,
        "bucketed_summary_rows": dict(sorted(summary.items())),
        "ordered_runs": len(runs),
        "ordered_retained_events": sum(n for _, n in runs),
        "ordered_dropped_events": dropped[0] if len(dropped) == 1 else None,
        "ordered_discontinuities": gaps,
        "ordered_retained_sequence_contiguous": bool(runs) and len(dropped) == 1 and gaps == 0,
        "global_completeness_proven": False,
        "operation_correlation_proven": False,
    }


class AuditTest(unittest.TestCase):
    @staticmethod
    def row(event, origin, outcome):
        return f"event={event};origin={origin};error={outcome};thread=OTHER"

    def test_loss_and_repeat(self):
        r = self.row
        rows = [r("LOG_TRIMMED", "LOCAL_FILE", "KEEP_LAST_32KB"),
                r("AUDIO_ORDERED_TRACE", "DROPPED_EVENTS", "3"),
                r("AUDIO_ORDERED_TRACE", "BEGIN", "SEQ_4_COUNT_2"),
                r("AUDIO_ORDERED_TRACE", "END", "SEQ_6_COUNT_1"),
                r("PASSPORT_LOG_SECTION", "CLONE_PASSPORT", "START"),
                r("CHECK", "OWN", "OK"), r("CHECK", "OWN", "OK")]
        a = audit(rows)
        self.assertEqual(a["sections"]["main"]["trim_markers"], 1)
        self.assertEqual(a["sections"]["passport"]["repeated_rows"], 1)
        self.assertEqual(a["ordered_dropped_events"], 3)
        self.assertTrue(a["ordered_retained_sequence_contiguous"])
        self.assertFalse(a["global_completeness_proven"])

    def test_local_loss_despite_contiguous_trace(self):
        r = self.row
        a = audit([r("DIAGNOSTIC_FILE_SNAPSHOT", "MAIN", "OK"),
                   r("DIAGNOSTIC_FILE_SNAPSHOT_BYTES", "MAIN", "RETAINED_100_PREFIX_0_TAIL_0_UNREAD_0"),
                   r("DIAGNOSTIC_EXPORT_QUALITY", "MAIN_PROCESS_LOCAL", "WRITE_FAILURES_0_CONTEXT_MISSING_101_FILTERED_0"),
                   r("AUDIO_ORDERED_TRACE", "DROPPED_EVENTS", "0"),
                   r("AUDIO_ORDERED_TRACE", "BEGIN", "SEQ_1_COUNT_1"),
                   r("PASSPORT_LOG_SECTION", "CLONE_PASSPORT", "START"),
                   r("LOG_TRIMMED", "LOCAL_FILE", "KEEP_LAST_32KB"),
                   r("DIAGNOSTIC_FILE_SNAPSHOT", "PASSPORT", "OK"),
                   r("DIAGNOSTIC_FILE_SNAPSHOT_BYTES", "PASSPORT", "RETAINED_42_PREFIX_0_TAIL_0_UNREAD_0"),
                   r("DIAGNOSTIC_EXPORT_QUALITY", "PASSPORT_PROCESS_LOCAL", "COUNTERS_NOT_OBSERVED")])
        self.assertTrue(a["ordered_retained_sequence_contiguous"])
        self.assertTrue(a["local_exports"]["main"]["known_loss"])
        self.assertEqual(a["local_exports"]["main"]["export_counters"]["context_missing"], 101)
        self.assertTrue(a["local_exports"]["passport"]["known_loss"])
        self.assertIsNone(a["local_exports"]["passport"]["export_counters"])
        self.assertFalse(a["local_exports"]["passport"]["metadata_complete"])

    def test_duplicate_or_missing_quality_never_assumed_zero(self):
        r = self.row
        a = audit([r("DIAGNOSTIC_EXPORT_QUALITY", "MAIN_PROCESS_LOCAL", "WRITE_FAILURES_0_CONTEXT_MISSING_0_FILTERED_0")] * 2)
        self.assertIsNone(a["local_exports"]["main"]["export_counters"])
        self.assertFalse(a["local_exports"]["main"]["metadata_complete"])
        self.assertFalse(a["global_completeness_proven"])

    def test_gap(self):
        r = self.row
        a = audit([r("AUDIO_ORDERED_TRACE", "DROPPED_EVENTS", "0"),
                   r("AUDIO_ORDERED_TRACE", "BEGIN", "SEQ_2_COUNT_1")])
        self.assertEqual(a["ordered_discontinuities"], 1)
        self.assertFalse(a["ordered_retained_sequence_contiguous"])

    def test_missing_and_malformed(self):
        a = audit(["secret-looking malformed line"])
        self.assertEqual(a["malformed_rows"], 1)
        self.assertIsNone(a["ordered_dropped_events"])
        self.assertFalse(a["operation_correlation_proven"])
        self.assertNotIn("secret-looking", json.dumps(a))

    def test_duplicate_loss_marker(self):
        r = self.row
        a = audit([r("AUDIO_ORDERED_TRACE", "DROPPED_EVENTS", "0")] * 2)
        self.assertIsNone(a["ordered_dropped_events"])
        self.assertFalse(a["ordered_retained_sequence_contiguous"])


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("report", nargs="?", type=Path)
    p.add_argument("--self-test", action="store_true")
    args = p.parse_args()
    if args.self_test:
        unittest.main(argv=[__file__], verbosity=2)
    elif args.report:
        with args.report.open(encoding="utf-8-sig", errors="replace") as f:
            print(json.dumps(audit(f), indent=2))
    else:
        p.error("provide report or --self-test")
