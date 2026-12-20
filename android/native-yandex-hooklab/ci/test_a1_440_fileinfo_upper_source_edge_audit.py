#!/usr/bin/env python3
"""A1-440 negative conformance: a callgraph adjacency is never audio proof."""
import unittest
from a1_440_fileinfo_upper_source_edge_audit import assess


class FileInfoSourceEdgeAuditTests(unittest.TestCase):
    def test_direct_and_parent_adjacent_paths_remain_unproven(self):
        f={("Lfoo;","load","()V"),("Lboth;","fetch","()V")}
        s={("Lboth;","fetch","()V"),("Lsource;","new","()V")}
        r=assess(f,s,{("Lparent;","go","()V")},{("Lparent;","go","()V")})
        self.assertEqual(r["same_method_direct_fileinfo_and_source_count"],1)
        self.assertEqual(r["single_hop_common_parent_count"],1)
        self.assertEqual(len(r["candidate_direct_tokens"]),1)
        self.assertEqual(len(r["candidate_common_parent_tokens"]),1)
        self.assertNotIn("Lboth;",str(r))
        self.assertNotIn("Lsource;",str(r))
        self.assertFalse(r["a_refetch_callsite_proven"])
        self.assertFalse(r["may_install_audio_fix"])

    def test_no_root_fails_closed(self):
        r=assess(set(),set(),set(),set())
        self.assertFalse(r["fileinfo_api_referenced"])
        self.assertFalse(r["new_selected_publisher_source_proven"])
        self.assertEqual(r["verdict"],"A1_440_NO_VERIFIED_FUTURE_FILEINFO_REBIND")


if __name__=="__main__":
    unittest.main()
