#!/usr/bin/env python3
"""A1-414 static FileInfo reverse provenance scope smoke tests."""
import unittest
import a1_414_signed_fileinfo_upstream_audit as target


class UpstreamClassificationTest(unittest.TestCase):
    def test_exact_publisher_source_selector_is_distinct_from_mediaitem(self):
        self.assertEqual(target.source_category(target.item.SIGNED_SELECTOR),
                         "SIGNED_SOURCE_SELECTOR")
        self.assertEqual(target.source_category(target.reach.QUEUE_UPDATE),
                         "PLAYLIST_UPDATE")
        self.assertEqual(target.source_category(target.item.SOURCE_SETTER),
                         "EXOPLAYER_SOURCE_SETTER")

    def test_exact_session_callback_signature_required(self):
        self.assertEqual(target.source_category((
            "Lvendor/Callback;","onPrepareFromMediaId",
            "(Ljava/lang/String;Landroid/os/Bundle;)V")),
                         "MEDIASESSION_CURRENT_ID_CALLBACK")
        self.assertIsNone(target.source_category((
            "Lvendor/Callback;","onPrepareFromMediaId","()V")))

    def test_unrelated_method_must_not_look_like_a_reload(self):
        self.assertIsNone(target.source_category((
            "Lvendor/DataSource;","read","([BII)I")))
        self.assertEqual(target.MAX_REVERSE_HOPS,6)


if __name__=="__main__":
    unittest.main()
