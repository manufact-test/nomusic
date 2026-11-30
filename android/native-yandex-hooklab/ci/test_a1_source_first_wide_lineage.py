#!/usr/bin/env python3
"""Local synthetic-only tests. Signed-original regression runs in CI."""
import unittest
from a1_source_first_wide_lineage import access, role, class_fields, hypotheses, constructor_param_registers, field_consumer_edges, semantic_type_group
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
