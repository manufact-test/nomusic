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


def audit(lines):
    seen = {"main": Counter(), "passport": Counter()}
    part = "main"
    invalid = 0
    trim = Counter()
    summary = Counter()
    runs = []
    dropped = []
    markers = 0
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
    return {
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
