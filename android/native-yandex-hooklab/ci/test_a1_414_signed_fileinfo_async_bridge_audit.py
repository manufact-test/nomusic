#!/usr/bin/env python3
"""A1-414 no-vendor-input tests for safe coroutine-signature classification."""
import unittest
import a1_414_signed_fileinfo_async_bridge_audit as target


class AsyncBridgeRolesTest(unittest.TestCase):
    def test_api_boundary_is_not_a_player(self):
        self.assertEqual(target.owner_method_role((
            target.base.FILEINFO,"fetch",
            "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")),
            "FILEINFO_API_CALL")
        self.assertEqual(target.category_descriptor("LOf6;"),"SIGNED_MEDIA_ITEM")
        self.assertEqual(target.category_descriptor("LtCa;"),"SIGNED_TRACK_WRAPPER")

    def test_suspend_class_is_not_direct_source_commit(self):
        self.assertEqual(target.owner_method_role((
            "Lunknown;","invokeSuspend","(Ljava/lang/Object;)Ljava/lang/Object;")),
            "INVOKE_SUSPEND")
        self.assertEqual(target.category_descriptor(
            "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),"CONTINUATION")
        self.assertNotEqual(target.owner_method_role((
            "Lunknown;","run","()V")),"INVOKE_SUSPEND")

    def test_positional_return_and_constructor_distinct(self):
        self.assertEqual(target.owner_method_role((
            "Lunknown;","<init>","(Lkotlin/coroutines/Continuation;)V")),
            "CONSTRUCTOR")
        self.assertEqual(target.category_descriptor(
            "Landroid/media/session/MediaSession;"),"MEDIASESSION")


if __name__=="__main__":
    unittest.main()
