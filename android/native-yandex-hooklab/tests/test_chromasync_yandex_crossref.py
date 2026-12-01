import importlib.util
import sys
import tempfile
import unittest
import zipfile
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

    def test_hook_target_semantics_accepts_child_trace_when_instruction_hash_differs(self):
        embedded = [
            {"method": "LVN7;->if(LaC7;)LAA4$d;", "instruction_body_sha256": "player-hook"},
            {"method": "LOxa;->goto(LyEa;)Ljava/lang/Object;", "instruction_body_sha256": "shared-hook"},
            {"method": "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;", "instruction_body_sha256": "child-rur"},
        ]
        publisher = [
            {"method": "LVN7;->if(LaC7;)LAA4$d;", "instruction_body_sha256": "player-hook"},
            {"method": "LOxa;->goto(LyEa;)Ljava/lang/Object;", "instruction_body_sha256": "shared-hook"},
            {"method": "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;", "instruction_body_sha256": "child-gpr"},
        ]
        traces = {
            "methods": [{
                "method": "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;",
                "status": "TRACED",
                "code_shape_identical": True,
                "embedded_trace_truncated": False,
                "publisher_trace_truncated": False,
                "semantic_event_sequence_identical": True,
            }]
        }
        result = crossref.evaluate_hook_target_method_semantics(embedded, publisher, traces)
        self.assertTrue(result["expected_hook_target_method_signatures_present_in_both"])
        self.assertTrue(result["hook_target_method_semantics_identical"])
        self.assertEqual(
            [row["status"] for row in result["hook_target_method_semantic_statuses"]],
            ["PASS_BYTE_IDENTICAL", "PASS_BYTE_IDENTICAL", "PASS_SEMANTICALLY_IDENTICAL"],
        )

    def test_hook_target_semantics_fails_when_child_trace_differs(self):
        embedded = [
            {"method": sig, "instruction_body_sha256": "same"}
            for sig in crossref.EXPECTED_HOOK_TARGET_SIGNATURES
        ]
        publisher = [
            {"method": sig, "instruction_body_sha256": "changed" if sig.startswith("LlLb;") else "same"}
            for sig in crossref.EXPECTED_HOOK_TARGET_SIGNATURES
        ]
        traces = {
            "methods": [{
                "method": "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;",
                "status": "TRACED",
                "code_shape_identical": True,
                "embedded_trace_truncated": False,
                "publisher_trace_truncated": False,
                "semantic_event_sequence_identical": False,
            }]
        }
        result = crossref.evaluate_hook_target_method_semantics(embedded, publisher, traces)
        self.assertFalse(result["hook_target_method_semantics_identical"])
        self.assertEqual(
            result["hook_target_method_semantic_statuses"][-1]["status"],
            "FAIL_SEMANTIC_DIFFERENCE",
        )

    def test_apk_dex_loader_reads_sorted_dex_entries_only(self):
        with tempfile.TemporaryDirectory() as temp:
            apk = Path(temp) / "host.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("classes2.dex", b"dex-two")
                archive.writestr("resources.arsc", b"resource")
                archive.writestr("classes.dex", b"dex-one")
            rows = crossref.read_apk_dex_blobs(apk)
        self.assertEqual([name for name, _ in rows], ["host.apk:classes.dex", "host.apk:classes2.dex"])
        self.assertEqual([blob for _, blob in rows], [b"dex-one", b"dex-two"])

    def test_apk_dex_loader_rejects_archive_without_dex(self):
        with tempfile.TemporaryDirectory() as temp:
            apk = Path(temp) / "empty.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("resources.arsc", b"resource")
            with self.assertRaisesRegex(ValueError, "PUBLISHER_APK_NO_DEX"):
                crossref.read_apk_dex_blobs(apk)

    def test_full_datasource_factory_contract_requires_inherited_read_and_uri(self):
        signatures = set(crossref.DATA_SOURCE_CONTRACT)
        profiles = [
            {"class": "LCC2;", "access_flags": 1537, "interfaces": ["LvC2;"]},
            {"class": "LCC2$a;", "access_flags": 1537, "interfaces": []},
            {"class": "LvC2;", "access_flags": 1537, "interfaces": []},
            {"class": "LOr2$a;", "access_flags": 17, "interfaces": ["LCC2$a;"]},
        ]
        rows = [
            {"owner": "LOr2$a;", "name": "for", "signature": "()LCC2;", "has_code": True}
        ]
        self.assertTrue(crossref.has_datasource_factory_contract(signatures, profiles, rows))
        self.assertFalse(crossref.has_datasource_factory_contract(
            signatures - {"LvC2;->read([BII)I"}, profiles, rows
        ))
        broken_profiles = [
            {**row, "interfaces": []} if row["class"] == "LOr2$a;" else row
            for row in profiles
        ]
        self.assertFalse(crossref.has_datasource_factory_contract(signatures, broken_profiles, rows))

    def valid_yandex_170_source_report(self):
        return {
            "verdict": "SIGNED_OBFUSCATED_NATIVE_DATASOURCE_SIGNATURE_AND_CALLERS_ONLY",
            "obfuscated_native_source_api": {
                "types": {
                    "Le48;": {"flags": 1537, "parents": ["java-object"]},
                    "Lm48;": {"flags": 1537, "parents": ["java-object", "Lv38;"]},
                    "Lv38;": {"flags": 1537, "parents": ["java-object"]},
                    "Lga4;": {"flags": 17, "parents": ["java-object", "Le48;"]},
                    "Lha4;": {"flags": 17, "parents": ["java-object", "Lm48;"]},
                },
                "inherited_source_plus_reader_contract": {
                    "data_source_like_signature_complete": True
                },
                "ha4_is_implementor": True,
            },
            "six_dex_direct_source_interface_callers": {
                "interface_callsite_hints": [
                    {"interface_method": {
                        "owner": "Le48;", "method": "a", "param_count": 0,
                        "param_types": [], "return_type": "Lm48;"
                    }},
                    {"interface_method": {
                        "owner": "Lm48;", "method": "b", "param_count": 1,
                        "param_types": ["La58;"], "return_type": "J"
                    }},
                    {"interface_method": {
                        "owner": "Lv38;", "method": "read", "param_count": 3,
                        "param_types": ["array", "I", "I"], "return_type": "I"
                    }},
                    {"interface_method": {
                        "owner": "Lm48;", "method": "close", "param_count": 0,
                        "param_types": [], "return_type": "V"
                    }},
                    {"interface_method": {
                        "owner": "Lm48;", "method": "getUri", "param_count": 0,
                        "param_types": [], "return_type": "other-object"
                    }},
                    {"interface_method": {
                        "owner": "Lm48;", "method": "p", "param_count": 1,
                        "param_types": ["Lcuv;"], "return_type": "V"
                    }},
                ]
            },
        }

    def test_role_equivalent_datasource_contract_matches_170_obfuscated_api(self):
        result = crossref.evaluate_role_equivalent_datasource_contract(
            True, self.valid_yandex_170_source_report()
        )
        self.assertTrue(result["role_equivalent"])
        self.assertEqual(result["status"], "ROLE_EQUIVALENT_DATASOURCE_CONTRACT")
        self.assertFalse(result["direct_descriptor_equality"])
        self.assertFalse(result["current_track_to_datasource_identity_proven"])
        self.assertFalse(result["runtime_playback_verified"])

    def test_role_equivalent_datasource_contract_fails_closed_without_read(self):
        report = self.valid_yandex_170_source_report()
        report["six_dex_direct_source_interface_callers"]["interface_callsite_hints"] = [
            row for row in report["six_dex_direct_source_interface_callers"]["interface_callsite_hints"]
            if row["interface_method"]["method"] != "read"
        ]
        result = crossref.evaluate_role_equivalent_datasource_contract(True, report)
        self.assertFalse(result["role_equivalent"])
        self.assertFalse(result["checks"]["target_read_contract_matches"])

    def test_role_equivalent_datasource_contract_requires_chromasync_contract(self):
        result = crossref.evaluate_role_equivalent_datasource_contract(
            False, self.valid_yandex_170_source_report()
        )
        self.assertFalse(result["role_equivalent"])
        self.assertFalse(result["checks"]["chromasync_factory_datasource_contract_present"])

    def test_hook_target_method_bodies_are_compared_independently(self):
        embedded = {
            "method_signatures": {"LVN7;->if()V", "LOxa;->goto()V"},
            "fixed_candidate_classes_found": [],
            "exact_child_media_item_method_match": [],
            "exact_factory_method_match": [],
            "data_source_factory_contract_matches": True,
            "hook_target_method_rows": [
                {"method": "LVN7;->if()V", "instruction_body_sha256": "body-a"},
                {"method": "LOxa;->goto()V", "instruction_body_sha256": "body-b"},
            ],
        }
        publisher = {
            **embedded,
            "hook_target_method_rows": [
                {"method": "LVN7;->if()V", "instruction_body_sha256": "body-a"},
                {"method": "LOxa;->goto()V", "instruction_body_sha256": "body-b"},
            ],
        }
        result = crossref.compare_method_signatures(embedded, publisher)
        self.assertTrue(result["hook_target_method_signatures_present_in_both"])
        self.assertEqual(result["hook_target_method_signature_count"], 2)
        self.assertTrue(result["hook_target_method_bodies_identical"])

        publisher["hook_target_method_rows"][1]["instruction_body_sha256"] = "changed"
        changed = crossref.compare_method_signatures(embedded, publisher)
        self.assertFalse(changed["hook_target_method_bodies_identical"])
        self.assertEqual(len(changed["changed_hook_target_method_body_samples"]), 1)

    def test_branch_offset_decodes_if_and_if_zero_formats(self):
        self.assertEqual(crossref.branch_offset(0x32, (0x0032, 0xfffc)), -4)
        self.assertEqual(crossref.branch_offset(0x38, (0x0038, 0x0005)), 5)
        self.assertEqual(crossref.branch_offset(0x28, (0xf928,)), -7)
        self.assertEqual(crossref.branch_offset(0x2a, (0x002a, 0xfffe, 0xffff)), -2)

    def test_semantic_trace_comparison_ignores_pc_but_detects_call_changes(self):
        left = {
            "trace_truncated": False,
            "events": [
                {"pc": 1, "kind": "invoke", "target": "LFactory;->for()V", "argument_word_count": 2},
                {"pc": 5, "kind": "branch", "opcode": "0x28", "offset": 3},
            ],
        }
        same_semantics = {
            "trace_truncated": False,
            "events": [
                {"pc": 9, "kind": "invoke", "target": "LFactory;->for()V", "argument_word_count": 2},
                {"pc": 15, "kind": "branch", "opcode": "0x28", "offset": 3},
            ],
        }
        changed_call = {
            "trace_truncated": False,
            "events": [
                {"pc": 9, "kind": "invoke", "target": "LFactory;->new()V", "argument_word_count": 2},
                {"pc": 15, "kind": "branch", "opcode": "0x28", "offset": 3},
            ],
        }
        result = crossref.compare_semantic_traces(left, same_semantics)
        self.assertTrue(result["semantic_event_sequence_identical"])
        self.assertTrue(result["call_and_field_sequence_identical"])
        self.assertTrue(result["control_flow_and_constant_sequence_identical"])

        changed = crossref.compare_semantic_traces(left, changed_call)
        self.assertFalse(changed["semantic_event_sequence_identical"])
        self.assertFalse(changed["call_and_field_sequence_identical"])
        self.assertTrue(changed["control_flow_and_constant_sequence_identical"])

    def test_semantic_trace_comparison_fails_closed_when_truncated(self):
        trace = {"trace_truncated": True, "events": []}
        result = crossref.compare_semantic_traces(trace, trace)
        self.assertIsNone(result["semantic_event_sequence_identical"])
        self.assertIsNone(result["call_and_field_sequence_identical"])
        self.assertIsNone(result["control_flow_and_constant_sequence_identical"])
        self.assertIsNone(result["type_reference_sequence_identical"])

    def test_structural_contract_deltas_are_reported(self):
        embedded = {
            "method_signatures": set(),
            "fixed_candidate_classes_found": [],
            "exact_child_media_item_method_match": [],
            "exact_factory_method_match": [],
            "data_source_factory_contract_matches": False,
            "candidate_class_profiles": [
                {"class": "LCC2;", "access_flags": 1537, "superclass": "Ljava/lang/Object;", "interfaces": ["LvC2;"]}
            ],
            "candidate_declared_fields": {
                "LCC2;": ["LCC2;->factory:LCC2$a;"]
            },
            "candidate_method_access_flags": {
                "LCC2$a;->for()LCC2;": {"access_flags": 1025, "has_code": False, "dex": "classes.dex"}
            },
        }
        publisher = {
            "method_signatures": set(),
            "fixed_candidate_classes_found": [],
            "exact_child_media_item_method_match": [],
            "exact_factory_method_match": [],
            "data_source_factory_contract_matches": False,
            "candidate_class_profiles": [
                {"class": "LCC2;", "access_flags": 1537, "superclass": "Ljava/lang/Object;", "interfaces": ["LvC2;", "LExtra;"]}
            ],
            "candidate_declared_fields": {
                "LCC2;": ["LCC2;->factory:LCC2$a;", "LCC2;->state:I"]
            },
            "candidate_method_access_flags": {
                "LCC2$a;->for()LCC2;": {"access_flags": 1, "has_code": False, "dex": "classes.dex"}
            },
        }
        result = crossref.compare_method_signatures(embedded, publisher)
        self.assertFalse(result["candidate_class_profiles_identical"])
        self.assertEqual(result["changed_candidate_class_profile_count"], 1)
        self.assertFalse(result["candidate_declared_field_sets_identical"])
        self.assertEqual(result["publisher_only_candidate_declared_field_count"], 1)
        self.assertFalse(result["candidate_method_access_flags_identical"])
        self.assertEqual(result["changed_candidate_method_access_flag_count"], 1)

    def test_changed_method_trace_limit_is_enforced(self):
        with self.assertRaisesRegex(ValueError, "CHANGED_METHOD_TRACE_LIMIT"):
            crossref.trace_changed_candidate_methods([], [], [{"method": f"LTest;->m{i}()V"} for i in range(25)])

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
