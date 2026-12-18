#!/usr/bin/env python3
"""A1-414: independent publisher transition event-scope and graph tests."""
import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).parent))
import a1_414_signed_publisher_transition_channels_audit as t

class TransitionTests(unittest.TestCase):
    def test_publisher_download_crossfade_cast_are_distinct(self):
        self.assertIn("OFFLINE_DOWNLOAD_AVAILABILITY",
                      t.channels_for(("Lcom/yandex/music/player/OfflinePlaybackManager;","onDownloaded","()V")))
        self.assertIn("PUBLISHER_CROSSFADE",
                      t.channels_for(("Lcom/yandex/music/player/CrossfadeTransition;","start","()V")))
        self.assertIn("PUBLISHER_CAST_HANDOFF",
                      t.channels_for(("Lru/yandex/music/player/DeviceHandoff;","onSessionChange","()V")))

    def test_signed_download2_is_stream_fetch_not_offline_switch(self):
        method=("Lcom/yandex/music/shared/player/download2/o;",
                "while", "(LtCa;)Ljava/lang/Object;")
        self.assertEqual(t.channels_for(method), [])
        self.assertEqual(t.owner_family(method), "PUBLISHER_STREAM_DOWNLOAD2")

    def test_existing_retries_quality_and_session_are_excluded(self):
        for klass,method in [("RefreshManager","refresh"),("Player","onCustomAction"),
                             ("AudioQuality","setQuality"),("Connectivity","onAvailable"),
                             ("AudioFocus","onAudioFocusChange"),("SourceReplay","onResume")]:
            self.assertEqual(t.channels_for(("Lcom/yandex/music/"+klass+";",method,"()V")), [])

    def test_unrelated_library_not_publisher(self):
        self.assertEqual(t.channels_for(("Lother/OfflineMusic;","download","()V")), [])

    def test_bounded_graph_detects_compatible_targets(self):
        a,b,c = ("La;","a","()V"),("Lb;","b","()V"),("Lc;","c","()V")
        hit,complete=t.bounded_forward_call_graph([a],{a:{b},b:{c}},
            {"FILEINFO":{c},"SOURCE":{("Lmissing;","x","()V")}})
        self.assertTrue(complete)
        self.assertEqual(hit["FILEINFO"],2)
        self.assertNotIn("SOURCE",hit)

    def test_exact_typed_shortest_path(self):
        a,b,c = ("La;","a","()V"), ("Lb;","b","(LtCa;)V"), \
                ("Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;","get","()Ljava/lang/Object;")
        path=t.shortest_exact_path(a,{a:{b},b:{c}}, {c})
        self.assertEqual(path,(a,b,c))
        self.assertTrue(t.describe_hop(b)["has_original_track_wrapper_parameter"])
        self.assertTrue(t.describe_hop(c)["fileinfo_api"])
        self.assertFalse(t.describe_hop(a)["player_source_setter"])

    def test_graph_cycle_and_negative(self):
        a,b=("La;","a","()V"),("Lb;","b","()V")
        hit,complete=t.bounded_forward_call_graph([a],{a:{b},b:{a}},{"FILEINFO":set()})
        self.assertTrue(complete)
        self.assertEqual(hit,{})
if __name__=="__main__":
    unittest.main()
