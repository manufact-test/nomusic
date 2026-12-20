import sys
import json
import copy
import unittest
from unittest.mock import patch
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from audit_native_source_real_callers import (relevant,invocation_windows,
    class_ancestry,source_wrapper_field_projections,model_input_to_i0_windows,
    classify_semantic_hook_candidates,exact_type_assignability,
    trace_lo4y_wzi_argument_to_lnro,classify_wrapper_field_identity_join)


class FakeDex:
    def __init__(self,methods):
        self.methods=methods
    def method(self,i):return self.methods[i]



class CodeDex(FakeDex):
    def __init__(self,code,methods):
        super().__init__(methods)
        self.words=[0]*8+list(code)
        self.words[6]=len(code)
    def bounds(self,offset,size):
        if offset<0 or offset+size>2*len(self.words):
            raise ValueError("DEX_BOUNDS")
    def u16(self,offset):return self.words[offset//2]
    def u32(self,offset):return self.u16(offset)|(self.u16(offset+2)<<16)
    def descriptor(self,i):return {1:"Lga4;"}[i]


class ActualSignedCallersAuditTests(unittest.TestCase):
    def test_wzi_input_to_lnro_parameter_is_only_method_local(self):
        target=("Lnro;","<init>","(Lwzi;Le48;)V")
        dex=CodeDex([0xa107,0x3070,0,0x0513,0x000e],[target])
        dex.words[0]=12  # register file
        dex.words[1]=4   # four explicit reference parameters
        row=trace_lo4y_wzi_argument_to_lnro(
            dex,0,["Lxfs;","Ljgv;","Lwzi;","Lbgs;"])
        self.assertEqual(row["status"],"METHOD_LOCAL_CFG_MAY_FLOW")
        self.assertEqual(row["wzi_entry_register"],10)
        self.assertEqual(row["constructor_sink_sites"],
                         [{"invoke_ordinal":1,"conditional_branch_crossed":False}])
        self.assertFalse(row["selected_track_proven"])
        self.assertFalse(row["same_active_runtime_mediaitem_proven"])

    def test_wzi_reassignment_prevents_fake_constructor_identity(self):
        target=("Lnro;","<init>","(Lwzi;Le48;)V")
        dex=CodeDex([0xa107,0x0112,0x3070,0,0x0513,0x000e],[target])
        dex.words[0]=12
        dex.words[1]=4
        row=trace_lo4y_wzi_argument_to_lnro(
            dex,0,["Lxfs;","Ljgv;","Lwzi;","Lbgs;"])
        self.assertEqual(row["status"],"NO_METHOD_LOCAL_FLOW_OBSERVED")
        self.assertEqual(row["constructor_sink_sites"],[])

    def test_wzi_unknown_parameter_layout_fails_closed(self):
        target=("Lnro;","<init>","(Lwzi;Le48;)V")
        dex=CodeDex([0x000e],[target])
        dex.words[0]=12
        dex.words[1]=7
        row=trace_lo4y_wzi_argument_to_lnro(
            dex,0,["Lxfs;","Ljgv;","Lwzi;","Lbgs;"])
        self.assertEqual(row["status"],"UNKNOWN_ENTRY_REGISTER_LAYOUT")
        self.assertFalse(row["selected_track_proven"])

    def test_exact_factory_type_relation_requires_real_hierarchy(self):
        rel={
            "Lkq7;": (0, ("Ldl8;",)),
            "Ldl8;": (0, ("Ljava/lang/Object;", "Le48;")),
            "Le48;": (0x200, ("Ljava/lang/Object;",)),
            "Lga4;": (0, ("Ljava/lang/Object;", "Le48;")),
        }
        self.assertEqual(
            exact_type_assignability(rel,"Lkq7;","Le48;"),
            "ASSIGNABLE_BY_DEX_HIERARCHY")
        self.assertEqual(
            exact_type_assignability(rel,"Lga4;","Le48;"),
            "ASSIGNABLE_BY_DEX_HIERARCHY")
        self.assertEqual(
            exact_type_assignability(rel,"Le48;","Le48;"),
            "EXACT_DESCRIPTOR")

    def test_factory_contract_missing_definition_fails_closed(self):
        rel={"Lga4;":(0,("Le48;",))}
        self.assertEqual(
            exact_type_assignability(rel,"Lkq7;","Le48;"),
            "UNKNOWN_CHILD_DEFINITION_MISSING")
        self.assertEqual(
            exact_type_assignability({"Lkq7;":(0,("Lmissing;",))},
                                     "Lkq7;","Le48;"),
            "UNKNOWN_PARENT_DEFINITION_MISSING")

    def test_factory_contract_distinct_types_are_not_conflated(self):
        rel={"Lkq7;":(0,("Ljava/lang/Object;",)),
             "Le48;":(0x200,("Ljava/lang/Object;",))}
        self.assertEqual(
            exact_type_assignability(rel,"Lkq7;","Le48;"),
            "NOT_ASSIGNABLE_BY_DEX_HIERARCHY")
        self.assertEqual(
            exact_type_assignability(
                {"Lkq7;":(0,("Lcycle;",)),
                 "Lcycle;":(0,("Lkq7;","Le48;"))},
                "Lkq7;","Le48;"),
            "ASSIGNABLE_BY_DEX_HIERARCHY")

    def test_selected_methods_match_exact_owner_and_name(self):
        self.assertTrue(relevant(("Lo4y;","c","(Ljgv;)Lkq7;")))
        self.assertTrue(relevant(("Locv;","i0","()Ljava/lang/Object;")))
        self.assertFalse(relevant(("Lother;","i0","()Ljava/lang/Object;")))
        self.assertFalse(relevant(("Lo4y;","x","()V")))

    def test_direct_call_site_no_runtime_audio_claim(self):
        target=("Lcq7;","i0","(Lxfs;Ljgv;Lacb;)Ljava/lang/Object;")
        dex=FakeDex([target])
        instructions=[
            (0,0x71,(0x2071,0,0x0010)),
            (3,0x0c,(0x050c,)),
            (4,0x11,(0x0511,)),
        ]
        row=invocation_windows(dex,instructions,{("Lcq7;","i0")})[0]
        self.assertEqual(row["called"],"Lcq7;->i0")
        self.assertEqual(row["argument_register_coordinates"],[0,1])
        self.assertEqual(row["opcode_window"][0]["argument_register_coordinates"],[0,1])
        self.assertTrue(row["may_cross_branch_or_async_execution"])

    def test_called_method_name_without_correct_owner_excluded(self):
        dex=FakeDex([("Lstranger;","i0","()V")])
        ins=[(0,0x71,(0x0071,0,0))]
        self.assertEqual(invocation_windows(dex,ins,{("Lcq7;","i0")}),[])

    def test_exact_wrapper_iget_field_projection_to_lero_conditional_path(self):
        producer=("Lcq7;","i0","()Ljava/lang/Object;")
        sink=("Lero;","<init>","(Ljava/lang/Object;Lga4;)V")
        # invoke, result v1, iget-object v1,v1, check-cast Lga4,
        # if-eqz v1 skip, invoke-direct {v7,v4,v1} constructor, return
        code=[0x0071,0,0,0x010c,0x1154,0,
              0x011f,1,0x0138,5,0x3070,1,0x0147,0x000e]
        key=("LoriginalWrapper;","Lga4;","private_not_exported")
        with patch("audit_native_source_real_callers.field_key",return_value=key), patch("audit_native_source_real_callers.field_identity_token",return_value="opaque-token"):
            rows=source_wrapper_field_projections(CodeDex(code,[producer,sink]),0)
        self.assertEqual(len(rows),1)
        row=rows[0]
        self.assertTrue(row["distinct_object_identity_from_wrapper"])
        self.assertEqual(row["projection_cast_types"],["Lga4;"])
        self.assertEqual(row["field_identity_token"],"opaque-token")
        event=row["projected_field_may_flow_events"][0]
        self.assertEqual(event["callee"],"Lero;-><init>")
        self.assertEqual(event["argument_word"],2)
        self.assertTrue(event["conditional_branch_crossed"])
        self.assertFalse(event["actual_runtime_call_proven"])

    def test_wrong_iget_receiver_does_not_prove_wrapper_projection(self):
        producer=("Lcq7;","i0","()Ljava/lang/Object;")
        code=[0x0071,0,0,0x010c,0x2154,0,0x000e]
        key=("Lwrapper;","Lga4;","hidden")
        with patch("audit_native_source_real_callers.field_key",return_value=key):
            self.assertEqual(source_wrapper_field_projections(
                CodeDex(code,[producer]),0),[])

    def test_shared_register_wrapper_and_field_are_distinct_objects(self):
        producer=("Lcq7;","i0","()Ljava/lang/Object;")
        sink=("Lero;","<init>","(Lga4;)V")
        code=[0x0071,0,0,0x010c,0x1154,0,0x1070,1,0x0001,0x000e]
        key=("Lwrapper;","Lga4;","private")
        with patch("audit_native_source_real_callers.field_key",return_value=key), patch("audit_native_source_real_callers.field_identity_token",return_value="opaque-token"):
            result=source_wrapper_field_projections(
                CodeDex(code,[producer,sink]),0)
        self.assertEqual(result[0]["field_identity_token"],"opaque-token")
        self.assertTrue(result[0]["distinct_object_identity_from_wrapper"])
        self.assertEqual(result[0]["projected_field_may_flow_events"][0]
                         ["argument_word"],0)

    def test_returned_wrapper_field_token_joins_factory_slot_without_runtime_claim(self):
        profiles=[{"method":{"owner":"Lo4y;","method":"c"},
                   "wrapper_field_projection":[{
                       "field_identity_token":"same-field",
                       "projected_field_may_flow_events":[{
                           "callee":"Lnro;-><init>","argument_word":2
                       }]
                   }]}]
        factory={"source_local_flow":{"method_witnesses":[{
            "method":{"owner":"Lcq7;","method":"i0"},
            "factory_wrapper_constructor_handoffs":[{
                "constructor_identity_token":"ctor-1",
                "returned_wrapper_instance_proven":True
            }],
            "wrapper_constructor_field_stores":[{
                "constructor_identity_token":"ctor-1",
                "status":"WRAPPER_THIS_FIELD_STORE_CONFIRMED",
                "field_stores":[{
                    "field_identity_token":"same-field",
                    "same_factory_parameter_to_this_field":True
                }]
            }]
        }]}}
        row=classify_wrapper_field_identity_join(profiles,factory)
        self.assertEqual(row["status"],"SAME_RETURNED_WRAPPER_FIELD_SLOT_JOINED")
        self.assertTrue(row["same_field_slot_join_proven"])
        self.assertFalse(row["same_runtime_wrapper_instance_proven"])
        self.assertFalse(row["active_track_or_runtime_call_proven"])

    def test_returned_wrapper_field_join_rejects_different_field(self):
        profiles=[{"method":{"owner":"Lo4y;","method":"c"},
                   "wrapper_field_projection":[{
                       "field_identity_token":"consumer-field",
                       "projected_field_may_flow_events":[{
                           "callee":"Lnro;-><init>","argument_word":2
                       }]
                   }]}]
        factory={"source_local_flow":{"method_witnesses":[{
            "method":{"owner":"Lcq7;","method":"i0"},
            "factory_wrapper_constructor_handoffs":[{
                "constructor_identity_token":"ctor-1",
                "returned_wrapper_instance_proven":True
            }],
            "wrapper_constructor_field_stores":[{
                "constructor_identity_token":"ctor-1",
                "status":"WRAPPER_THIS_FIELD_STORE_CONFIRMED",
                "field_stores":[{
                    "field_identity_token":"producer-field",
                    "same_factory_parameter_to_this_field":True
                }]
            }]
        }]}}
        row=classify_wrapper_field_identity_join(profiles,factory)
        self.assertEqual(row["status"],"WRAPPER_FIELD_IDENTITY_JOIN_NOT_PROVEN")
        self.assertFalse(row["same_field_slot_join_proven"])

    def test_structural_i0_input_registers_are_not_current_track_proof(self):
        producer=("Lcq7;","i0","(Lxfs;Ljgv;Lacb;)Ljava/lang/Object;")
        dex=FakeDex([producer])
        rows=model_input_to_i0_windows(
            dex,[(0,0x71,(0x3071,0,0x0321))])
        self.assertEqual(rows[0]["i0_argument_registers"],[1,2,3])
        self.assertEqual(rows[0]["i0_invoke_ordinal"],0)
        self.assertFalse(rows[0]["proven_current_music_track"])

    def test_ancestry_cannot_prove_decoder(self):
        self.assertFalse(class_ancestry({"Lmir;":(17,("Lbase;",))},"Lmir;")
                         ["runtime_player_instance_proven"])
        self.assertEqual(class_ancestry({"Lmir;":(17,("Lbase;",))},"Lmir;")
                         ["direct_parents"],["Lbase;"])


    def _signed_170_fixture(self):
        fixture_path = (
            Path(__file__).resolve().parent
            / "fixtures"
            / "yandex_170gpr_semantic_hook_candidate_fixture.json"
        )
        return json.loads(fixture_path.read_text(encoding="utf-8"))

    def test_signed_170_fixture_confirms_only_bounded_candidate_roles(self):
        fixture = self._signed_170_fixture()
        self.assertTrue(fixture["provenance"]["all_dex_bytes_identical"])
        matrix = classify_semantic_hook_candidates(
            fixture["method_profiles"], fixture["factory_handoff"]
        )
        roles = matrix["role_mapping"]
        self.assertEqual(
            roles["factory_construction"]["status"],
            "LOCAL_REGISTER_FLOW_CONFIRMED"
        )
        self.assertEqual(
            roles["factory_to_datasource"]["status"],
            "LOCAL_REGISTER_FLOW_CONFIRMED"
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["candidate_target"],
            "Lnro;-><init>"
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["candidate_callsite_selected"],
            None
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["status"],
            "MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF"
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["observed_may_flow_callsites"],
            ["Lo4y;->c"]
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["unprofiled_direct_constructor_callers"],
            []
        )
        self.assertTrue(
            roles["chain_factory_argument_replacement"]["all_direct_constructor_callers_profiled"]
        )
        self.assertEqual(
            roles["chain_factory_argument_replacement"]["alternate_factory_path_observations"],
            [
                {
                    "caller": "Lo4y;->a",
                    "callee": "Lcq7;->D",
                    "kind": "ALTERNATE_FACTORY_BUILDER_CALL",
                    "callee_return_type": "Lkq7;",
                    "factory_parameter_index": None,
                    "callsite_register_windows": [],
                    "callsite_argument_registers_proven": False,
                    "factory_argument_word": None,
                    "factory_argument_registers": [],
                    "flow_to_lnro_argument_proven": False,
                    "selected_track_identity_proven": False
                },
                {
                    "caller": "Lo4y;->b",
                    "callee": "Luiq;-><init>",
                    "kind": "CONSTRUCTOR_SIGNATURE_ACCEPTS_FACTORY",
                    "callee_return_type": "V",
                    "factory_parameter_index": 2,
                    "callsite_register_windows": [],
                    "callsite_argument_registers_proven": False,
                    "factory_argument_word": 3,
                    "factory_argument_registers": [],
                    "flow_to_lnro_argument_proven": False,
                    "selected_track_identity_proven": False
                }
            ]
        )
        self.assertTrue(
            roles["chain_factory_argument_replacement"]["conditional_branch_crossed"]
        )
        self.assertFalse(
            roles["chain_factory_argument_replacement"]["actual_runtime_call_proven"]
        )
        self.assertEqual(
            roles["child_player_preparation_callsite"]["secondary_lifecycle_callsite"],
            "Locv;->i0"
        )
        self.assertFalse(matrix["proof_limits"]["selected_track_or_mediaitem_identity_proven"])
        self.assertFalse(matrix["proof_limits"]["pre_decoder_prepare_binding_proven"])
        self.assertFalse(matrix["proof_limits"]["continuous_hook_to_decoder_chain_proven"])

    def test_missing_le48_constructor_parameter_removes_primary_candidate(self):
        fixture = self._signed_170_fixture()
        profiles = copy.deepcopy(fixture["method_profiles"])
        sink = next(
            row for row in profiles
            if row["method"]["owner"] == "Lnro;"
            and row["method"]["method"] == "<init>"
        )
        sink["method"]["param_types"] = ["Lwzi;", "Lkyi;", "Lftb;", "Lioh;", "I", "Loxd;"]
        matrix = classify_semantic_hook_candidates(
            profiles, fixture["factory_handoff"]
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertIsNone(candidate["candidate_target"])
        self.assertEqual(candidate["status"], "NOT_FOUND")

    def test_wrong_constructor_sink_does_not_promote_may_flow(self):
        fixture = self._signed_170_fixture()
        profiles = copy.deepcopy(fixture["method_profiles"])
        source = next(
            row for row in profiles
            if row["method"]["owner"] == "Lo4y;"
            and row["method"]["method"] == "c"
        )
        source["wrapper_field_projection"][0]["projected_field_may_flow_events"][0]["callee"] = "Lother;-><init>"
        matrix = classify_semantic_hook_candidates(
            profiles, fixture["factory_handoff"]
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertIsNone(candidate["candidate_target"])
        self.assertEqual(candidate["status"], "NO_FACTORY_ARGUMENT_MAY_FLOW_OBSERVED")
        self.assertIsNone(candidate["candidate_callsite_selected"])

    def test_without_register_report_call_names_are_not_local_flow_proof(self):
        fixture = self._signed_170_fixture()
        matrix = classify_semantic_hook_candidates(fixture["method_profiles"])
        roles = matrix["role_mapping"]
        self.assertEqual(
            roles["factory_construction"]["status"],
            "FACTORY_CONSTRUCTION_CANDIDATE_ONLY"
        )
        self.assertEqual(
            roles["factory_to_datasource"]["status"],
            "API_CALLS_OBSERVED_ONLY"
        )
        self.assertFalse(matrix["proof_limits"]["pre_decoder_prepare_binding_proven"])

    def test_registration_role_is_not_fabricated_in_yandex_host(self):
        fixture = self._signed_170_fixture()
        matrix = classify_semantic_hook_candidates(
            fixture["method_profiles"], fixture["factory_handoff"]
        )
        registration = matrix["role_mapping"]["target_registration_preparation"]
        self.assertIsNone(registration["yandex_host_equivalent"])
        self.assertEqual(registration["status"], "NO_DIRECT_HOST_REGISTRATION_ANALOG")
        self.assertFalse(matrix["proof_limits"]["host_hook_registration_proven"])



    def test_producer_return_cfg_mayflow_to_factory_sink_is_reported_not_selected(self):
        fixture=self._signed_170_fixture()
        profiles=copy.deepcopy(fixture["method_profiles"])
        source=next(
            row for row in profiles
            if row["method"]["owner"]=="Lo4y;"
            and row["method"]["method"]=="a"
        )
        source["producer_result_mayflow"]=[{
            "producer":"Lcq7;->D",
            "events":[
                {"action":"invoke","target":"Leyc;->a","arg_word":0},
                {"action":"invoke","target":"Lnro;-><init>","arg_word":2}
            ],
            "bounded_search_truncated":False,
            "proven_exact_track":False
        }]
        source["callee_windows"]=[
            {
                "called":"Lcq7;->D",
                "invoke_ordinal":12,
                "argument_register_coordinates":[11,12,0,14],
                "opcode_window":[
                    {"kind":"move_result_object","result_register":14}
                ]
            },
            {
                "called":"Lnro;-><init>",
                "invoke_ordinal":101,
                "argument_register_coordinates":[3,4,5,6,7,8,9,10],
                "opcode_window":[]
            }
        ]
        matrix=classify_semantic_hook_candidates(
            profiles,fixture["factory_handoff"])
        candidate=matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertEqual(
            candidate["observed_may_flow_callsites"],
            ["Lo4y;->a","Lo4y;->c"])
        self.assertEqual(
            candidate["observed_wrapper_field_may_flow_callsites"],
            ["Lo4y;->c"])
        self.assertEqual(
            candidate["producer_return_may_flow_callsites"],
            ["Lo4y;->a"])
        observation=candidate["producer_return_may_flow_observations"][0]
        self.assertEqual(observation["producer"],"Lcq7;->D")
        self.assertEqual(observation["sink"],"Lnro;-><init>")
        self.assertEqual(observation["factory_argument_word"],2)
        self.assertEqual(
            observation["producer_callsite_windows"][0]["result_registers"],
            [14])
        self.assertEqual(
            observation["sink_callsite_windows"][0]["factory_argument_register"],
            5)
        self.assertTrue(observation["method_local_cfg_may_flow_observed"])
        self.assertFalse(observation["same_factory_object_across_methods_proven"])
        self.assertFalse(observation["selected_track_identity_proven"])
        self.assertIsNone(candidate["candidate_callsite_selected"])
        self.assertTrue(
            matrix["proof_limits"]["factory_producer_return_mayflow_to_constructor_observed"])
        self.assertFalse(matrix["proof_limits"]["factory_argument_origin_traced"])

    def test_missing_exact_constructor_registers_remains_fail_closed(self):
        fixture=self._signed_170_fixture()
        matrix=classify_semantic_hook_candidates(
            fixture["method_profiles"],fixture["factory_handoff"])
        candidate=matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertFalse(candidate["all_direct_constructor_callsite_registers_captured"])
        self.assertEqual(
            candidate["missing_constructor_register_callers"],
            ["Lal8;->c","Lmro;->c","Lo4y;->a","Lo4y;->b","Lo4y;->c"])
        self.assertIsNone(candidate["candidate_callsite_selected"])

    def test_all_five_callsite_registers_can_be_recorded_without_selecting_hook(self):
        fixture=self._signed_170_fixture()
        profiles=copy.deepcopy(fixture["method_profiles"])
        callers={"Lal8;->c","Lmro;->c","Lo4y;->a","Lo4y;->b","Lo4y;->c"}
        for row in profiles:
            method=row.get("method",{})
            caller=method.get("owner","")+"->"+method.get("method","")
            if caller in callers:
                row["callee_windows"]=[{
                    "called":"Lnro;-><init>",
                    "invoke_ordinal":77,
                    "argument_register_coordinates":[0,1,2,3,4,5,6,7]
                }]
        matrix=classify_semantic_hook_candidates(
            profiles,fixture["factory_handoff"])
        candidate=matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertTrue(candidate["all_direct_constructor_callsite_registers_captured"])
        self.assertEqual(candidate["missing_constructor_register_callers"],[])
        self.assertEqual(len(candidate["direct_constructor_callsite_registers"]),5)
        self.assertTrue(all(
            row["factory_argument_word"]==2
            and row["factory_argument_register"]==2
            and row["factory_argument_register_captured"]
            for row in candidate["direct_constructor_callsite_registers"]))
        self.assertIsNone(candidate["candidate_callsite_selected"])
        self.assertFalse(matrix["proof_limits"]["factory_argument_origin_traced"])
        self.assertFalse(matrix["proof_limits"]["selected_track_or_mediaitem_identity_proven"])

    def test_all_five_direct_constructor_callers_are_required_before_selection(self):
        fixture = self._signed_170_fixture()
        missing = {"Lal8;->c", "Lmro;->c", "Lo4y;->a", "Lo4y;->b"}
        fixture["method_profiles"] = [
            row for row in fixture["method_profiles"]
            if row["method"]["owner"] + "->" + row["method"]["method"] not in missing
        ]
        matrix = classify_semantic_hook_candidates(
            fixture["method_profiles"], fixture["factory_handoff"]
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertEqual(
            candidate["direct_constructor_callers"],
            ["Lal8;->c", "Lmro;->c", "Lo4y;->a", "Lo4y;->b", "Lo4y;->c"]
        )
        self.assertEqual(candidate["expected_direct_constructor_callers"], 5)
        self.assertEqual(
            candidate["unprofiled_direct_constructor_callers"],
            ["Lal8;->c", "Lmro;->c", "Lo4y;->a", "Lo4y;->b"]
        )
        self.assertIsNone(candidate["candidate_callsite_selected"])
        self.assertEqual(candidate["status"], "INCOMPLETE_CALLER_CENSUS_NOT_SELECTED")

    def test_complete_five_caller_profiles_still_require_track_identity_proof(self):
        fixture = self._signed_170_fixture()
        profiles = copy.deepcopy(fixture["method_profiles"])
        matrix = classify_semantic_hook_candidates(
            profiles, fixture["factory_handoff"]
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertTrue(candidate["all_direct_constructor_callers_profiled"])
        self.assertEqual(candidate["unprofiled_direct_constructor_callers"], [])
        self.assertEqual(
            candidate["status"],
            "MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF"
        )
        self.assertIsNone(candidate["candidate_callsite_selected"])
        self.assertEqual(candidate["observed_may_flow_callsites"], ["Lo4y;->c"])
        self.assertFalse(
            matrix["proof_limits"]["selected_track_or_mediaitem_identity_proven"]
        )
        self.assertFalse(
            matrix["proof_limits"]["continuous_hook_to_decoder_chain_proven"]
        )

    def test_census_count_mismatch_fails_closed(self):
        fixture = self._signed_170_fixture()
        altered = copy.deepcopy(fixture["factory_handoff"])
        row = altered["six_dex_callers"]["candidate_direct_callers"][0]
        row["callers"] = 6
        matrix = classify_semantic_hook_candidates(
            fixture["method_profiles"], altered
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        self.assertEqual(candidate["status"], "INCOMPLETE_CALLER_CENSUS_NOT_SELECTED")
        self.assertIsNone(candidate["candidate_callsite_selected"])



    def test_alternate_factory_shaped_calls_are_exposed_but_never_promoted(self):
        fixture = self._signed_170_fixture()
        matrix = classify_semantic_hook_candidates(
            fixture["method_profiles"], fixture["factory_handoff"]
        )
        candidate = matrix["role_mapping"]["chain_factory_argument_replacement"]
        paths = candidate["alternate_factory_path_observations"]
        self.assertEqual(
            [(row["caller"], row["callee"]) for row in paths],
            [("Lo4y;->a", "Lcq7;->D"), ("Lo4y;->b", "Luiq;-><init>")]
        )
        self.assertFalse(any(row["callsite_argument_registers_proven"] for row in paths))
        self.assertFalse(any(row["flow_to_lnro_argument_proven"] for row in paths))
        self.assertIsNone(candidate["candidate_callsite_selected"])
        self.assertFalse(matrix["proof_limits"]["alternate_factory_path_argument_identity_proven"])



if __name__=="__main__":
    unittest.main()
