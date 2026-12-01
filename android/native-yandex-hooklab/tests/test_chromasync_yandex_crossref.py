import importlib.util
import sys
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parents[1] / "ci" / "audit_chromasync_yandex_crossref.py"
SPEC = importlib.util.spec_from_file_location("audit_chromasync_yandex_crossref", SCRIPT)
crossref = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = crossref
SPEC.loader.exec_module(crossref)


class ChromasyncDualHostCrossrefTests(unittest.TestCase):
    def valid_module_report(self):
        return {
            "verdict": "CHROMASYNC_MODULE_STATIC_AUDIT_COMPLETE",
            "outer_artifact": {"sha256": crossref.PINNED_OUTER_SHA256},
            "module_metadata": {
                "scope": ["app.chromasync.yamclone"],
                "entrypoints": ["app.mywave.injector.MainHook"],
            },
            "dex_reports": [{
                "lsparanoid_decoded_strings": [
                    "lLb", "dA9", "QAa", "Of6", "gA9", "if",
                    "mediaItem", "dataSourceFactory", "uS9",
                ]
            }],
        }

    def test_module_report_is_bound_to_exact_competitor_binary(self):
        crossref.validate_module_report(self.valid_module_report())

    def test_module_report_rejects_different_outer_binary(self):
        report = self.valid_module_report()
        report["outer_artifact"]["sha256"] = "0" * 64
        with self.assertRaisesRegex(ValueError, "MODULE_REPORT_OUTER_APK_MISMATCH"):
            crossref.validate_module_report(report)

    def test_module_report_rejects_wrong_scope(self):
        report = self.valid_module_report()
        report["module_metadata"]["scope"] = ["ru.yandex.music"]
        with self.assertRaisesRegex(ValueError, "MODULE_SCOPE_MISMATCH"):
            crossref.validate_module_report(report)

    def test_candidate_extraction_excludes_plain_words(self):
        names = crossref.module_candidate_names(self.valid_module_report())
        self.assertIn("lLb", names)
        self.assertIn("dA9", names)
        self.assertIn("uS9", names)
        self.assertNotIn("if", names)
        self.assertNotIn("mediaItem", names)
        self.assertIn("QAa$a", names)

    def test_method_signature_comparison_reports_common_and_deltas(self):
        embedded = {
            "method_signatures": {
                "LCC2$a;->for()LCC2;",
                "LCC2;->close()V",
                "LlLb;->if()V",
            },
            "fixed_candidate_classes_found": ["LCC2;", "LCC2$a;", "LlLb;"],
            "exact_child_media_item_method_match": [{"name": "if"}],
            "exact_factory_method_match": [{"name": "for"}],
            "data_source_factory_contract_matches": True,
            "dex_hash_rows": [{"entry": "classes.dex", "sha256": "same"}],
            "method_body_hashes": {
                "LCC2;->close()V": {"sha256": "body1", "dex": "classes.dex"},
                "LlLb;->if()V": {"sha256": "body2", "dex": "classes4.dex"},
            },
            "candidate_field_references": ["LCC2;->state:I"],
        }
        publisher = {
            "method_signatures": {
                "LCC2$a;->for()LCC2;",
                "LCC2;->close()V",
                "LlLb;->if(Ljava/lang/Object;)V",
            },
            "fixed_candidate_classes_found": ["LCC2;", "LCC2$a;", "LlLb;"],
            "exact_child_media_item_method_match": [{"name": "if"}],
            "exact_factory_method_match": [{"name": "for"}],
            "data_source_factory_contract_matches": True,
            "dex_hash_rows": [{"entry": "classes.dex", "sha256": "same"}],
            "method_body_hashes": {
                "LCC2;->close()V": {"sha256": "body1", "dex": "classes.dex"},
                "LlLb;->if()V": {"sha256": "body2", "dex": "classes4.dex"},
            },
            "candidate_field_references": ["LCC2;->state:I"],
        }
        result = crossref.compare_method_signatures(embedded, publisher)
        self.assertEqual(result["common_method_signature_count"], 2)
        self.assertEqual(result["embedded_only_method_signature_count"], 1)
        self.assertEqual(result["publisher_only_method_signature_count"], 1)
        self.assertTrue(result["data_source_factory_contract_present_in_both"])
        self.assertTrue(result["all_dex_byte_identical"])
        self.assertTrue(result["all_candidate_method_instruction_bodies_identical"])
        self.assertTrue(result["candidate_field_reference_sets_identical"])

    def test_dex_hash_mismatch_is_not_reported_as_identical(self):
        embedded = {
            "method_signatures": set(),
            "fixed_candidate_classes_found": [],
            "exact_child_media_item_method_match": [],
            "exact_factory_method_match": [],
            "data_source_factory_contract_matches": False,
            "dex_hash_rows": [{"entry": "classes.dex", "sha256": "aaa"}],
            "method_body_hashes": {
                "LCC2;->close()V": {"sha256": "body-left", "dex": "classes.dex"}
            },
            "candidate_field_references": ["LCC2;->state:I"],
        }
        publisher = {
            "method_signatures": set(),
            "fixed_candidate_classes_found": [],
            "exact_child_media_item_method_match": [],
            "exact_factory_method_match": [],
            "data_source_factory_contract_matches": False,
            "dex_hash_rows": [{"entry": "classes.dex", "sha256": "bbb"}],
            "method_body_hashes": {
                "LCC2;->close()V": {"sha256": "body-right", "dex": "classes.dex"}
            },
            "candidate_field_references": ["LCC2;->state:I", "LCC2;->extra:I"],
        }
        result = crossref.compare_method_signatures(embedded, publisher)
        self.assertFalse(result["all_dex_byte_identical"])
        self.assertEqual(result["dex_hash_match_count"], 0)
        self.assertEqual(result["changed_candidate_method_body_count"], 1)
        self.assertFalse(result["all_candidate_method_instruction_bodies_identical"])
        self.assertFalse(result["candidate_field_reference_sets_identical"])


if __name__ == "__main__":
    unittest.main()
