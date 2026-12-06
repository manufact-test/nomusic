#!/usr/bin/env python3
"""Regression checks for bounded pre-Application diagnostic event retention."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
SOURCE = (MODULE / "ExitCallsiteWitness.java").read_text(encoding="utf-8")


class PreContextDiagnosticBufferTest(unittest.TestCase):
    def test_owner_and_passport_context_activate_the_same_buffer(self):
        self.assertIn("new NativePendingDiagnosticEvents(256)", SOURCE)
        self.assertIn("PENDING_DIAGNOSTIC_EVENTS.activate(", SOURCE)
        self.assertIn("PENDING_DIAGNOSTIC_EVENTS.append(line)", SOURCE)
        self.assertIn("activateDiagnosticContext(c == null ? app : c);", SOURCE)
        self.assertIn("activateDiagnosticContext(appContext == null ? app : appContext);", SOURCE)

    def test_export_reports_buffered_dropped_and_pending_counts(self):
        self.assertIn('"_CONTEXT_BUFFERED_" + PENDING_DIAGNOSTIC_EVENTS.bufferedCount()', SOURCE)
        self.assertIn('"_CONTEXT_MISSING_" + PENDING_DIAGNOSTIC_EVENTS.droppedCount()', SOURCE)
        self.assertIn('"_CONTEXT_PENDING_" + PENDING_DIAGNOSTIC_EVENTS.pendingCount()', SOURCE)
        self.assertNotIn("diagnosticContextMissing.incrementAndGet()", SOURCE)

    def test_timeline_capability_remains_diagnostic_only_and_audio_stays_read_only(self):
        self.assertIn("SOURCE_FIRST_BATCH_READ_ONLY = true", SOURCE)
        start = SOURCE.index("Method periodIndexByUid=resolveUniqueTimelinePeriodIndexByUid(timeline);")
        end = SOURCE.index('NATIVE_RENDERER_EVIDENCE.onHookRegistration(\n                        "CURRENT_MEDIAITEM_SOURCE"', start)
        timeline_block = SOURCE[start:end]
        self.assertIn('"CURRENT_PERIOD_UID_INDEX","REGISTERED"', timeline_block)
        self.assertIn('"CURRENT_PERIOD_UID_INDEX","NO_HOOK"', timeline_block)
        self.assertNotIn("onHookRegistration(", timeline_block)
        self.assertIn("NativePendingDiagnosticEvents(256)", SOURCE)


if __name__ == "__main__":
    unittest.main()
