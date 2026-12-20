#!/usr/bin/env python3
import unittest
from unittest.mock import patch
import holder_stream_origin_exact as bridge
from holder_stream_origin_exact import scope_owner, scope_call, strict_scoped_alias_transition, verify_exact_direct_lo96_stream_delegate

class ExactHolderStreamScopeTest(unittest.TestCase):
    def test_exact_owner_scope(self):
        self.assertTrue(scope_owner("Lxh6;"))
        self.assertTrue(scope_owner("Lup1;"))
        self.assertFalse(scope_owner("Landroidx/media3/exoplayer/e;"))
        self.assertFalse(scope_owner("Ljava/lang/Object;"))
    def test_exact_register_move_retains_alias_and_field_store_does_not_clobber(self):
        before = frozenset((0,))
        moved = strict_scoped_alias_transition(None, 0x07, [0x0107], before)
        self.assertEqual(moved, frozenset((0, 1)))
        stored = strict_scoped_alias_transition(None, 0x5b, [0x105b, 0], moved)
        self.assertEqual(stored, moved)

    def test_branch_keeps_alias_but_instructions_with_dest_overwrite(self):
        before = frozenset((0,))
        after_branch = strict_scoped_alias_transition(None, 0x32, [0x0032, 0], before)
        self.assertEqual(after_branch, before)
        # const/4 writes v0: it must invalidate v0's identity alias.
        after_write = strict_scoped_alias_transition(None, 0x12, [0x0012], before)
        self.assertEqual(after_write, frozenset())

    def test_no_blanket_byte_sink_or_mediaitem(self):
        self.assertFalse(scope_call(("Lx;","read","(Ljava/nio/ByteBuffer;)I")))
        self.assertFalse(scope_call(("Lx;","getItem","()LOf6;")))
        self.assertTrue(scope_call(("Lwh6;","class","([LR29;)V")))
        self.assertTrue(scope_call(("Lxh6;","case","()J")))

class ExactDirectLo96StreamDelegationTest(unittest.TestCase):
    class FakeDex:
        def __init__(self, incoming=7):
            self.incoming=incoming
        def u16(self, offset):
            return 12 if offset==4 else self.incoming if offset==6 else 0
        def method(self, index):
            return bridge.PERIOD_INTERFACE_SELECT

    def prove(self, selected_stream_register=8, incoming=7):
        dex=self.FakeDex(incoming)
        # Exact bytecode shape is supplied by the signed-original CI audit;
        # fake CFG only tests preservation/rejection semantics in isolation.
        graph={"by_pc":{0:(0x1f,[0,0]),32:(0x72,[0,10])},
               "successors":{0:[32],32:[]}}
        args=[4,5,6,selected_stream_register,7,9,10]
        with patch.object(bridge.audit,"build_dex_control_flow",return_value=graph), \
             patch.object(bridge.audit,"invoke_registers",return_value=args):
            return verify_exact_direct_lo96_stream_delegate({
                bridge.ORIGINAL_PERIOD_SELECT:(dex,0,4)
            })

    def test_exact_native_child_receives_same_holder_stream_array(self):
        result=self.prove()
        self.assertTrue(result[
            "signed_direct_Lo96_child_selection_passes_incoming_holder_stream_array"])
        self.assertFalse(result["live_selected_SampleStream_or_decoder_proven"])

    def test_different_stream_array_rejected(self):
        with self.assertRaisesRegex(ValueError,
                                    "DIRECT_LO96_HOLDER_STREAM_ARRAY_NOT_PRESERVED"):
            self.prove(selected_stream_register=9)

    def test_changed_incoming_signature_rejected(self):
        with self.assertRaisesRegex(ValueError,
                                    "DIRECT_LO96_SELECT_INCOMING_ABI_CHANGED"):
            self.prove(incoming=8)


if __name__=="__main__":unittest.main()
