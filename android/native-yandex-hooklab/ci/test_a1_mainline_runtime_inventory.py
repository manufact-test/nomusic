#!/usr/bin/env python3
"""Regression for broad MAINLINE-1 source-reference census (not dead-code proof)."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from a1_mainline_runtime_inventory import inventory, reference_summary, strip_java_comments


class MainlineRuntimeInventoryTest(unittest.TestCase):
    def test_java_comments_do_not_count_as_concrete_calls(self):
        clean = strip_java_comments(
            '// new NativePcmProbe()\n'
            '/* NativePcmProbe.armOnce() */\n'
            'final NativePcmProbe probe = new NativePcmProbe();\n'
        )
        self.assertEqual(clean.count('new NativePcmProbe()'), 1)

    def test_production_test_ci_and_reflection_classified_separately(self):
        files = {
            'android/production/Owner.java':
                'class Owner { void run() { new NativePcmProbe(); } }',
            'android/native-yandex-hooklab/tests/src/NativePcmProbeTest.java':
                'class NativePcmProbeTest { NativePcmProbe probe; }',
            'android/native-yandex-hooklab/ci/test_dummy.py':
                'assert "NativePcmProbe" in source',
            '.github/workflows/example.yml':
                'run: echo NativePcmProbe',
            'android/production/Dynamic.java':
                'Class.forName("pro.celikom.a1exitwitness.NativePcmProbe");',
        }
        got = reference_summary('NativePcmProbe', files)
        self.assertFalse(got['unused_proven'])
        self.assertEqual(len(got['references']['production']), 2)
        self.assertEqual(len(got['references']['tests']), 2)
        self.assertEqual(len(got['references']['config']), 1)
        self.assertEqual(len(got['class_callsite_candidates']), 1)
        self.assertIn('android/production/Dynamic.java',
                      got['literal_or_reflection_candidates'])
        self.assertIn('android/production/Dynamic.java',
                      got['production_literal_or_reflection_candidates'])

    def test_negative_reference_does_not_prove_unused(self):
        got = reference_summary('UnusedLookingClass', {
            'android/production/Other.java': 'final class Other { }',
        })
        self.assertFalse(got['unused_proven'])
        self.assertEqual(got['references']['production'], [])

    def test_live_repository_invariants(self):
        root = Path(__file__).resolve().parents[3]
        got = inventory(root)
        self.assertEqual(got['root_runtime_class_count'], 39)
        self.assertEqual(got['shared_runtime_class_count'], 28)
        self.assertEqual(got['authorized_120_class_count'], 3)
        self.assertEqual(got['total_source_root_class_count'], 70)
        self.assertEqual(got['total_included_source_class_count'], 67)
        self.assertEqual(got['build_excluded_candidates'], sorted([
            'NativePcmProbe', 'NativeProductionFactoryProxyGate',
            'NativeSourceInstanceFence']))
        self.assertTrue(got['build_exclusions_have_no_production_references'])
        self.assertEqual(len(got['shared_classes']), 28)
        self.assertEqual(len(got['authorized_classes']), 3)
        self.assertIn('NativeHookEntry', got['shared_classes'])
        self.assertIn('CelikomMode0SourceFirstChild120', got['authorized_classes'])
        self.assertNotIn('CelikomLocalG73DataSource170', got['authorized_classes'])
        self.assertTrue(got['dual_xposed_entrypoints'])
        self.assertTrue(got['audio_route_gate_source_read_only'])
        self.assertTrue(got['native_170_version_guard_present'])
        self.assertIn('NativePcmProbe', got['classes'])
        self.assertIn('MainlineAuditSummary', got['classes'])
        self.assertIn('NativeDiagnosticAccess', got['classes'])
        self.assertIn('NativeYandexTrackLink', got['classes'])
        self.assertIn('NativeCustomerUpload', got['classes'])
        self.assertIn('NativeCustomerScreens', got['classes'])
        self.assertIn('NativeCustomerFilePicker', got['classes'])
        self.assertIn('NativeCelikomWebPanel', got['classes'])
        self.assertIn('NativeCurrentSong', got['classes'])
        self.assertIn('NativeCelikomNotification', got['classes'])
        self.assertIn('NativePublisherTransport', got['classes'])
        self.assertFalse(got['classes']['NativePcmProbe']['unused_proven'])
        self.assertGreater(len(got['classes']['NativePcmProbe']['references']['tests']), 0)
        candidate_info = {**got['classes'], **got['shared_classes']}
        for name in got['build_excluded_candidates']:
            self.assertEqual(candidate_info[name]['references']['production'], [])
            self.assertEqual(candidate_info[name]['production_callsite_candidates'], [])
            self.assertEqual(candidate_info[name]['production_literal_or_reflection_candidates'], [])
            self.assertFalse(candidate_info[name]['unused_proven'])


if __name__ == '__main__':
    unittest.main()
