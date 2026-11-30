#!/usr/bin/env python3
"""Local synthetic-only tests. Signed-original regression runs in CI."""
import unittest
from a1_source_first_wide_lineage import access, role, class_fields, hypotheses, constructor_param_registers, field_consumer_edges, semantic_type_group
from a1_source_first_wide_lineage import descriptor_method_kind, producer_method_shape, local_descriptor_flow, summarize_descriptor_flows, normal_cfg_descriptor_flow, merge_descriptor_states
from a1_source_first_descriptor_proof import BUILDER, CHILD_FACTORY, FACTORY

class WideLineageTests(unittest.TestCase):
    def test_exact_opcode_access(self):
        for op in (0x52, 0x58, 0x60, 0x66):
            self.assertEqual(access(op), "read")
        for op in (0x59, 0x5f, 0x67, 0x6d):
            self.assertEqual(access(op), "write")
        for op in (0x00, 0x51, 0x6e):
            self.assertIsNone(access(op))

    def test_only_exact_methods_promote_field_provenance(self):
        self.assertEqual(role(BUILDER), "builder")
        self.assertEqual(role(FACTORY), "factory")
        self.assertEqual(role(CHILD_FACTORY), "child")
        self.assertEqual(role(("LQAa;", "<init>", "()V")), "descriptor_ctor")
        self.assertEqual(role(("Lother;", "a", "()V")), "scoped_other")

    def test_unknown_never_approved(self):
        rows = hypotheses(6, 1, 2, 3, 1, True, True)
        self.assertEqual(len(rows), 16)
        self.assertEqual([x["status"] for x in rows[:6]], ["PASS_STATIC"]*6)
        self.assertEqual(rows[10]["status"], "PASS_STATIC")
        self.assertTrue(all(x["status"] == "UNKNOWN" for x in rows[11:]))
        self.assertEqual(hypotheses(6,0,2,3,1,True,False)[1]["status"], "FAIL_STATIC")

    def test_constructor_registers_count_wide_args_without_values(self):
        class SignedDexStub:
            def u16(self, offset):
                return {100: 8, 102: 5}[offset]
        receiver, params = constructor_param_registers(
            SignedDexStub(), ("LQAa;", "<init>", "(LQBa;JI)V"), 0, 100)
        self.assertEqual(receiver, 3)
        self.assertEqual([x[0] for x in params.values()], [1, 2, 3])
        self.assertEqual(list(params), [4, 5, 7])
        self.assertEqual(params[4][1], "NATIVE_BUILDER_INPUT")
        self.assertEqual(params[5][1], "PRIMITIVE")

    def test_constructor_parameter_shape_fail_closed(self):
        class Stub:
            def u16(self, offset):
                return {100: 3, 102: 5}[offset]
        with self.assertRaisesRegex(ValueError, "A1_CTOR_REGISTER_SHAPE"):
            constructor_param_registers(Stub(), ("LQAa;", "<init>", "(J)V"), 0, 100)

    def test_direct_field_origin_not_parameter_only_or_possible(self):
        def arg(origin, possible=False):
            return {"identity_type":"FIELD_VALUE","argument_position":1,
                    "declared_argument_type":"Lsource;",
                    "possible_origins" if possible else "origins":[origin]}
        callee={"owner":"Lsource;", "method":"get", "signature":"()J"}
        trace={"events":[
            {"kind":"CALL_WITH_TYPED_IDENTITY","callee":callee,
             "identity_is_common_to_all_incoming_paths":True,
             "identity_arguments":[arg("FIELD_VALUE_FROM_TRACKED_RECEIVER_FIELD")]},
            {"kind":"CALL_WITH_TYPED_IDENTITY","callee":callee,
             "identity_is_common_to_all_incoming_paths":True,
             "identity_arguments":[arg("FIELD_VALUE_PARAMETER")]},
            {"kind":"CALL_WITH_POSSIBLE_IDENTITY","callee":callee,
             "identity_is_common_to_all_incoming_paths":False,
             "possible_identity_arguments":[arg("FIELD_VALUE_FROM_THIS_FIELD",True)]},
            {"kind":"RETURN_TYPED_IDENTITY","identity_type":"FIELD_VALUE",
             "origins":["FIELD_VALUE_FROM_THIS_FIELD"]},
        ]}
        result=field_consumer_edges(trace,{"Lsource;":"FIELD_TYPE_01"})
        self.assertEqual(len(result["all_path_field_call_edges"]),1)
        self.assertEqual(result["all_path_field_call_edges"][0]["return_type"],"LONG")
        self.assertEqual(result["possible_path_field_arguments"],1)
        self.assertEqual(result["all_path_field_returns"],1)
        self.assertEqual(semantic_type_group("Landroid/media/MediaFormat;",{}),
                         "PLATFORM_MEDIA_FORMAT")
        self.assertNotIn("Lsource;",str(result))

    def test_producer_shape_keeps_other_returns_separate(self):
        self.assertEqual(descriptor_method_kind(BUILDER), "EXACT_BUILDER")
        self.assertEqual(descriptor_method_kind(FACTORY), "EXACT_FACTORY")
        self.assertEqual(descriptor_method_kind(CHILD_FACTORY), "EXACT_CHILD")
        self.assertEqual(descriptor_method_kind(("LQAa;", "<init>", "()V")), "DESCRIPTOR_CTOR")
        self.assertEqual(descriptor_method_kind(("Lother;", "a", "()LQAa;")), "OTHER_DESCRIPTOR_RETURN")
        self.assertEqual(descriptor_method_kind(("Lother;", "a", "(LQAa;)V")), "OTHER_DESCRIPTOR_PARAMETER")
        self.assertIsNone(descriptor_method_kind(("Lother;", "a", "()[LQAa;")))

    def test_adjacent_result_return_requires_same_register(self):
        refs = {1:"EXACT_BUILDER", 2:"OTHER_DESCRIPTOR_RETURN", 3:"EXACT_CHILD"}
        steps = [(0,0x71,[0x71,1,0]), (3,0x0c,[0x030c]), (4,0x11,[0x0311]),
                 (5,0x74,[0x74,2,0]), (8,0x0c,[0x040c]), (9,0x11,[0x0511]),
                 (10,0x71,[0x71,2,0]), (13,0x0c,[0x040c]), (14,0x00,[0]),
                 (15,0x11,[0x0411]), (16,0x71,[0x71,3,0]),
                 (19,0x54,[0x54,8]), (21,0x5b,[0x5b,8]),
                 (23,0x22,[0x22,9]), (25,0x54,[0x54,10])]
        out=producer_method_shape(steps,refs,{9},{8})
        self.assertEqual(out["EXACT_BUILDER_ADJACENT_RETURN"],1)
        self.assertEqual(out["OTHER_DESCRIPTOR_RETURN"],2)
        self.assertNotIn("OTHER_DESCRIPTOR_RETURN_ADJACENT_RETURN",out)
        self.assertEqual(out["DESCRIPTOR_FIELD_READ"],1)
        self.assertEqual(out["DESCRIPTOR_FIELD_WRITE"],1)
        self.assertEqual(out["DESCRIPTOR_NEW_INSTANCE"],1)
        self.assertEqual(out["EXACT_CHILD"],1)

    def test_local_reference_constructor_store_and_field_child(self):
        field=("Lowner;","a","LQAa;")
        ctor=("LQAa;","<init>","()V")
        refs={1:ctor,2:CHILD_FACTORY}
        # new-instance v0; invoke-direct {v0}; move-object v1,v0;
        # iput-object v1,v7; iget-object v2,v7; invoke-static {v3,v2,v4,v5};
        # return-object v2
        steps=[(0,0x22,[0x22,9]),(2,0x70,[0x1070,1,0]),
               (5,0x07,[0x0107]),(6,0x5b,[0x715b,8]),
               (8,0x54,[0x7254,8]),(10,0x71,[0x4071,2,0x5423]),
               (13,0x11,[0x0211])]
        preds={steps[i][0]:{steps[i-1][0]} for i in range(1,len(steps))}
        rows=local_descriptor_flow(steps,preds,{},refs.__getitem__,{9},{8:field})
        self.assertEqual([(e["boundary"],e["origin"]) for e in rows],
            [("CONSTRUCTOR_RECEIVER","NEW"),("FIELD_STORE","CONSTRUCTED"),
             ("FIELD_READ","FIELD"),("CHILD_ARGUMENT","FIELD"),("RETURN","FIELD")])
        self.assertEqual(rows[1]["field"],rows[3]["origin_field"])
        result=summarize_descriptor_flows([("OTHER",rows)])
        self.assertEqual(result["constructed_reference_destinations"]["OTHER_FIELD_STORE"],1)
        self.assertEqual(result["exact_storage_field_edges"]["DESCRIPTOR_STORAGE_01"]["ORIGIN_CHILD_ARGUMENT_FIELD"],1)
        self.assertFalse(result["heap_identity_or_selected_session_proven"])

    def test_local_reference_join_and_register_clobber_never_promote(self):
        field=("Lowner;","a","LQAa;")
        refs={2:CHILD_FACTORY}
        base=[(0,0x54,[0x7254,8]),(2,0x71,[0x4071,2,0x5423])]
        joined=local_descriptor_flow(base,{2:{0,99}}, {},refs.__getitem__,set(),{8:field})
        self.assertEqual(joined[-1]["origin"],"UNKNOWN")
        clobber=[base[0],(2,0x12,[0x9212]),(3,0x71,[0x4071,2,0x5423])]
        cleared=local_descriptor_flow(clobber,{2:{0},3:{2}}, {},refs.__getitem__,set(),{8:field})
        self.assertEqual(cleared[-1]["origin"],"UNKNOWN")

    def test_builder_result_does_not_alias_other_return(self):
        refs={1:BUILDER,2:("Lother;","get","()LQAa;")}
        steps=[(0,0x71,[0x0071,1,0]),(3,0x0c,[0x000c]),(4,0x11,[0x0011]),
               (5,0x71,[0x0071,2,0]),(8,0x0c,[0x010c]),(9,0x11,[0x0111])]
        preds={steps[i][0]:{steps[i-1][0]} for i in range(1,len(steps))}
        rows=local_descriptor_flow(steps,preds,{},refs.__getitem__,set(),{})
        self.assertEqual([e["origin"] for e in rows],["BUILDER_RESULT","OTHER_RETURN"])

    def test_cfg_requires_same_static_origin_across_both_branches(self):
        field=("Lowner;","a","LQAa;")
        other=("Lowner;","b","LQAa;")
        refs={2:CHILD_FACTORY}
        by_pc={0:(0x54,[0x7254,8]),2:(0x38,[0x38,4]),
               4:(0x12,[0x1112]),6:(0x00,[0]),8:(0x71,[0x4071,2,0x5423])}
        successors={0:[2],2:[4,6],4:[8],6:[8],8:[]}
        cfg={"entry":0,"by_pc":by_pc,"successors":successors}
        rows=normal_cfg_descriptor_flow(cfg,{},refs.__getitem__,set(),{8:field,9:other})
        self.assertEqual(rows[-1]["origin_field"],field)
        self.assertEqual(rows[-1]["origin"],"FIELD")
        # A distinct read site/field in one arm is not the same origin.
        by_pc[6]=(0x54,[0x7254,9])
        rows=normal_cfg_descriptor_flow(cfg,{},refs.__getitem__,set(),{8:field,9:other})
        self.assertEqual(rows[-1]["origin"],"UNKNOWN")

    def test_cfg_loop_clobber_and_distinct_parameters(self):
        field=("Lowner;","a","LQAa;")
        refs={2:CHILD_FACTORY}
        cfg={"entry":0,"by_pc":{0:(0x54,[0x7254,8]),
             2:(0x71,[0x4071,2,0x5423]),5:(0x12,[0x1212])},
             "successors":{0:[2],2:[5],5:[2]}}
        rows=normal_cfg_descriptor_flow(cfg,{},refs.__getitem__,set(),{8:field})
        self.assertEqual(rows[-1]["origin"],"UNKNOWN")
        self.assertEqual(merge_descriptor_states(({2:("PARAMETER",None,2)},None),
            ({2:("PARAMETER",None,3)},None)),({},None))

    def test_empty_class_has_no_fields(self):
        class Empty:
            class_offset = 100
            def u32(self, at):
                self.assert_called = at
                return 0
        d = Empty()
        self.assertEqual(class_fields(d, 1), [])
        self.assertEqual(d.assert_called, 156)

if __name__=="__main__":
    unittest.main()
