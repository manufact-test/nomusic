#!/usr/bin/env python3
"""A1-414 synthetic callback/position boundary tests; no Android runtime mutation."""
import unittest
from unittest.mock import patch
import a1_414_signed_mediasession_reload_audit as target


class FakeDex:
    def __init__(self,methods):
        self.methods=methods
    def method(self,index):
        return self.methods[index]


class SignedMediaSessionReloadTests(unittest.TestCase):
    def test_exact_callbacks_only(self):
        self.assertEqual(target.callback_category((
            "Lissuer/Callback;","onPlayFromMediaId",
            "(Ljava/lang/String;Landroid/os/Bundle;)V")),"PLAY_FROM_ID")
        self.assertEqual(target.callback_category((
            "Lissuer/Callback;","onPrepareFromMediaId",
            "(Ljava/lang/String;Landroid/os/Bundle;)V")),"PREPARE_FROM_ID")
        self.assertEqual(target.callback_category((
            "Lissuer/Callback;","onPlayFromMediaId","()V")),"ABI_SHAPE_MISMATCH")
        self.assertIsNone(target.callback_category((
            "Lissuer/Callback;","onSkipToNext","()V")))

    def test_direct_evidence_is_separately_classified(self):
        methods={
            1:("Landroid/os/Bundle;","getLong","(Ljava/lang/String;)J"),
            2:("Lpublisher/Controller;","seekTo","(J)V"),
            3:(target.reach.FILEINFO,"fetch","(Ljava/lang/String;)V"),
        }
        dex=FakeDex(methods)
        with patch.object(target.audit,"instructions",
                          return_value=iter([(0,0x6e,[0,1]),(1,0x6e,[0,2]),(2,0x6e,[0,3])])):
            evidence=target.local_reload_reads(dex,1)
        self.assertEqual(evidence["direct_bundle_numeric_reads"],1)
        self.assertEqual(evidence["direct_seek_calls"],1)
        self.assertEqual(evidence["direct_fileinfo_calls"],1)

    def test_no_direct_fileinfo_does_not_make_an_audio_pass(self):
        dex=FakeDex({1:("Landroid/os/Bundle;","getLong","(Ljava/lang/String;)J")})
        with patch.object(target.audit,"instructions",
                          return_value=iter([(0,0x6e,[0,1])])):
            evidence=target.local_reload_reads(dex,1)
        self.assertEqual(evidence["direct_fileinfo_calls"],0)
        self.assertEqual(evidence["direct_bundle_numeric_reads"],1)


if __name__=="__main__":
    unittest.main()
