#!/usr/bin/env python3
"""A1-446: source-backed fail-closed dual future candidate feasibility guards."""
import unittest

import a1_446_dual_future_candidate_feasibility as target


class DualFutureFeasibility(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.sources = target.read_sources()

    def test_exact_current_only_contracts_and_no_unsupported_go(self):
        checks = target.evaluate_contracts(self.sources)
        self.assertEqual(set(checks), set(target.REQUIRED))
        self.assertTrue(all(checks.values()))
        row = target.decide(checks)
        self.assertFalse(row["two_independently_staged_future_candidates_proven"])
        self.assertFalse(row["publisher_future_album_edition_proven"])
        self.assertFalse(row["ready_for_phone_test"])
        self.assertFalse(row["ready_for_main_branch_audio_change"])
        self.assertFalse(row["variant_two_fully_ruled_out"])
        self.assertEqual(len(row["next_gates"]), 4)

    def test_stop_must_invalidate_single_current_ready_cache(self):
        changed = dict(self.sources)
        changed["owner"] = changed["owner"].replace(
            "Native120LiveChildFactory120.invalidate();",
            "/* old cached file survives Stop by accident */")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["stop_clears_prefetch_and_issuer_bridge"])
        with self.assertRaisesRegex(ValueError, "SOURCE_CONTRACT_CHANGED"):
            target.decide(checks)

    def test_future_fileinfo_cannot_be_falsely_certified_current(self):
        changed = dict(self.sources)
        changed["join"] = changed["join"].replace(
            "if(request.prefetchProven)return PREFETCH;",
            "if(request.prefetchProven)return MATCH;")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["fileinfo_prefetch_not_treated_as_current_selection"])
        with self.assertRaises(ValueError):
            target.decide(checks)

    def test_fileinfo_capture_without_proven_future_must_not_fake_it(self):
        changed = dict(self.sources)
        changed["fileinfo_hook"] = changed["fileinfo_hook"].replace(
            "capturedAtMs,false);", "capturedAtMs,true);")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["fileinfo_request_explicit_future_proof_missing"])
        with self.assertRaises(ValueError):
            target.decide(checks)

    def test_stop_cannot_leave_issuer_unscoped_grant_alive(self):
        changed = dict(self.sources)
        changed["owner"] = changed["owner"].replace(
            "fileInfoGrantCache.clear();", "/* unsafe previous grant */")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["stop_clears_signed_fileinfo_grants"])
        with self.assertRaises(ValueError):
            target.decide(checks)

    def test_missing_first_open_selector_is_not_two_candidate_support(self):
        changed = dict(self.sources)
        changed["deferred"] = changed["deferred"].replace(
            "sourceAtFirstOpen.select(",
            "sourceAtFirstOpen.NOTSELECT(")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["one_source_chosen_at_first_open_scaffold"])
        with self.assertRaises(ValueError):
            target.decide(checks)

    def test_issuer_mint_caller_cannot_be_synthesized_from_store(self):
        changed = dict(self.sources)
        changed["issuer"] += "\n// onCertifiedOriginalSourceWithDuration( now has a caller\n"
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["issuer_provenance_mint_has_no_installed_caller"])
        with self.assertRaises(ValueError):
            target.decide(checks)

    def test_remove_exact_current_scope_cannot_authorize_future_download(self):
        changed = dict(self.sources)
        changed["store"] = changed["store"].replace(
            "return selected!=null && live!=null && selected.same(live.current());",
            "return selected!=null && live!=null;")
        checks = target.evaluate_contracts(changed)
        self.assertFalse(checks["store_admission_requires_live_current"])
        with self.assertRaises(ValueError):
            target.decide(checks)


if __name__ == "__main__":
    unittest.main()
