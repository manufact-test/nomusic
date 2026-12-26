#!/usr/bin/env python3
"""Regression cases for A1-564: no accidental decoder or ID-B claims."""
import io
import unittest
from a1_564_decoder_gap_probe import inspect, fields

COMMON = {
    "source_token": "S1", "track_token": "T1", "wrapper_token": "W1",
    "album_token": "A1", "setter_epoch": "300", "idb_id": "56016655",
    "idb_complete": "YES", "observed_at_ms": "80000",
}


def event(name, **kwargs):
    return "event=" + name + ";" + ";".join(
        f"{key}={value}" for key, value in kwargs.items()) + ";thread=OTHER\n"


def join(**changes):
    data = dict(COMMON, holder_token="P1", read_ds_token="D1")
    data.update(changes)
    return event("A1_562_IDB_CURRENT_READ_A1512_JOIN", **data)


def media(**changes):
    data = dict(COMMON, period_token="P1", data_source_token="D1")
    data.update(changes)
    return event("A1_513_IDB_CURRENT_PERIOD_MEDIAITEM", **data)


class DecoderGapProbeTest(unittest.TestCase):
    def analyze(self, *rows):
        return inspect(io.StringIO("".join(rows)))

    def test_exact_join_reaches_source_boundary_not_decoder(self):
        r = self.analyze(join(), media())
        self.assertEqual("PROVEN_AT_OBSERVATION", r["source_period_mediaitem_datasource"])
        self.assertEqual(1, r["exact_paired_observations"])
        self.assertEqual("UNPROVEN_NO_EXACT_DECODER_OUTPUT_WITNESS", r["source_to_decoder"])
        self.assertEqual("UNPROVEN_NO_OUTPUT_WITNESS", r["decoder_to_audio_output"])
        self.assertEqual("NOT_DETERMINED", r["audio_broken"])

    def test_media_and_join_are_independent(self):
        for change in (
            {"source_token": "S2"}, {"period_token": "P2"},
            {"data_source_token": "D2"}, {"setter_epoch": "301"},
            {"idb_id": "77777777"}, {"track_token": "T2"},
            {"wrapper_token": "W2"}, {"album_token": "A2"},
            {"observed_at_ms": "5000000"},
        ):
            with self.subTest(change=change):
                r = self.analyze(join(), media(**change))
                self.assertEqual(0, r["exact_paired_observations"])
                self.assertEqual("UNPROVEN", r["source_period_mediaitem_datasource"])

    def test_no_fallback_to_aggregate_or_hardcoded_a1481(self):
        r = self.analyze(
            event("A1_CURRENT_PERIOD_TRACK_ID_JOIN_COVERAGE", idb_join_successes=25),
            event("A1_513_IDB_READONLY_COVERAGE", complete_successes=19),
            event("A1_481_FORENSIC_SUMMARY", verdict="UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN"),
        )
        self.assertEqual("UNPROVEN", r["source_period_mediaitem_datasource"])
        self.assertEqual(0, r["exact_paired_observations"])
        self.assertEqual(25, r["a1512_aggregate_joins"])
        self.assertEqual(19, r["a1513_aggregate_complete"])
        self.assertEqual(1, r["a1481_hardcoded_summaries"])

    def test_missing_and_incomplete_records_fail_closed(self):
        for rows, reason in (
            ((join(),), "A1513_MEDIAITEM_PROOF_MISSING"),
            ((media(),), "A1512_SAME_READ_JOIN_MISSING"),
            ((join(idb_complete="NO"), media()), "A1512_SAME_READ_JOIN_MISSING"),
            ((join(idb_id="NONE"), media()), "A1512_SAME_READ_JOIN_MISSING"),
            ((join(observed_at_ms=""), media()), "A1512_SAME_READ_JOIN_MISSING"),
            ((join(), media(data_source_token="NONE")), "A1513_MEDIAITEM_PROOF_MISSING"),
            ((join(idb_complete="NO"), media(idb_complete="NO")), "INCOMPLETE_OR_REJECTED_EXACT_RECORDS"),
        ):
            with self.subTest(reason=reason):
                r = self.analyze(*rows)
                self.assertEqual("UNPROVEN", r["source_period_mediaitem_datasource"])
                self.assertEqual(reason, r["source_detail"])

    def test_multiple_songs_never_mix_ids(self):
        r = self.analyze(
            join(source_token="S1", idb_id="56016655"),
            media(source_token="S2", idb_id="77777777"),
            join(source_token="S3", idb_id="99999999"),
            media(source_token="S1", idb_id="56016655"),
        )
        self.assertEqual(1, r["exact_paired_observations"])
        self.assertNotIn("56016655", str(r))
        self.assertNotIn("77777777", str(r))

    def test_strict_line_parser(self):
        self.assertEqual({}, fields("not a diagnostic event"))
        self.assertEqual({}, fields("x" * 201 + "event=BAD;field=foo"))
        self.assertEqual("GOOD", fields("I tag event=GOOD;reason=SAFE\n")["event"])


if __name__ == "__main__":
    unittest.main()
