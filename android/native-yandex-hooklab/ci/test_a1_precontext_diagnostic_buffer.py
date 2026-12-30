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

    def test_mainline_playback_session_preserves_prefix_and_tail_in_memory(self):
        self.assertIn("new DiagnosticSessionBuffer()", SOURCE)
        self.assertIn("MAINLINE_DIAGNOSTIC_SESSION.start()", SOURCE)
        self.assertIn('MAINLINE_DIAGNOSTIC_SESSION.writeTo(output,"MAIN")', SOURCE)
        self.assertIn("MAINLINE_DIAGNOSTIC_SESSION.append(line)", SOURCE)
        self.assertIn("MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210", SOURCE)
        append_start = SOURCE.index("private static void appendLocalDiagnosticEventNow")
        append_end = SOURCE.index("static void emitFileInfoCorrelation", append_start)
        append_block = SOURCE[append_start:append_end]
        main_branch = append_block.split("if(!isPassportProcess())", 1)[1].split("try {", 1)[0]
        self.assertIn("MAINLINE_DIAGNOSTIC_SESSION.append(line)", main_branch)
        self.assertNotIn("FileOutputStream", main_branch)
        self.assertNotIn("DiagnosticFileSnapshot.rotate", main_branch)
        self.assertNotIn("DIAGNOSTIC_BETA_BUILD", SOURCE)
        self.assertNotIn("BETA_BUILD", SOURCE)

    def test_fileinfo_cipher_decoder_and_transport_are_correlated_read_only(self):
        for marker in (
            "MAINLINE_PLAYBACK_TRACE", "CORRELATION_GENERATION", "CIPHER_MARKER_INIT",
            "CIPHER_PASSTHROUGH", "CODEC_CONFIG", "CODEC_START", "CODEC_FLUSH",
            "AUDIOTRACK_PLAY", "PLAYER_CONTROL", "MEDIASESSION_SET_CALLBACK",
            "elapsed_ms="
        ):
            self.assertIn(marker, SOURCE)
        self.assertIn("FILEINFO_CORRELATION.summaryLines()", SOURCE)
        self.assertIn("MAINLINE_AUDIT.summaryLines(SOURCE_FIRST_BATCH_READ_ONLY)", SOURCE)
        self.assertIn("MAINLINE_AUDIT.playback(stage,outcome,correlationId!=null)", SOURCE)
        self.assertIn("boundedMetricaUnknownSite()", SOURCE)
        self.assertIn("FILEINFO_CORRELATION.beginDiagnosticSession()", SOURCE)
        self.assertIn('"CALLBACK_METHODS"', SOURCE)
        self.assertIn('"TOTAL_"+total+"_NEW_"+added', SOURCE)
        self.assertIn("SOURCE_FIRST_BATCH_READ_ONLY = true", SOURCE)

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
