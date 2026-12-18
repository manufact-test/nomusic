"""A1-422: immutable sound-path bisect, not a phone acoustic test.

Compare the *whole historical methods*, rather than asserting merely that
DTO_PATCH exists. This test never reads owner logs, downloads XAPKs, edits
player internals, or assembles an APK.

Run from repository root with complete git history (CI fetch-depth: 0).
"""
from pathlib import Path
import subprocess
import unittest

APP = Path("android/native-yandex-hooklab/exit-callsite-witness-module/"
           "app/src/main/java/pro/celikom/a1exitwitness")
BASE_67 = "ecfd55ba08dd5496d0bcc580c540270433104a66"
BASE_73 = "5cfda0de5a98cd46f0856ce34fa2f95536bfee43"
BASE_74 = "ea4bda0409029ed346b407169520e7318ae30166"

EXIT = APP / "ExitCallsiteWitness.java"
RENDERER = APP / "NativeRendererStreamEvidence.java"
PATCHER = APP / "CelikoFileInfoResponsePatcher.java"


def historical(ref, path):
    return subprocess.run(
        ["git", "show", f"{ref}:{path.as_posix()}"],
        check=True, capture_output=True, text=True, encoding="utf-8"
    ).stdout


def body(source, signature):
    """Extract one complete, explicitly named Java method by balanced braces."""
    start = source.index(signature)
    opening = source.index("{", start)
    depth = 0
    for pos in range(opening, len(source)):
        if source[pos] == "{":
            depth += 1
        elif source[pos] == "}":
            depth -= 1
            if depth == 0:
                return source[start:pos + 1]
    raise AssertionError(f"Unclosed Java method: {signature}")


class A1422AudioChainBisect(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.before_67 = {p: historical(BASE_67, p) for p in (EXIT, RENDERER, PATCHER)}
        cls.before_73 = {p: historical(BASE_73, p) for p in (EXIT, RENDERER, PATCHER)}
        cls.before_74 = {p: historical(BASE_74, p) for p in (EXIT, RENDERER, PATCHER)}
        cls.current = {p: p.read_text(encoding="utf-8") for p in (EXIT, RENDERER, PATCHER)}

    def test_73_to_74_did_not_change_renderer_or_fileinfo_patcher(self):
        for path in (RENDERER, PATCHER):
            with self.subTest(path=path.name):
                self.assertEqual(self.before_73[path], self.before_74[path])

    def test_73_to_74_did_not_change_automatic_playback_functions(self):
        methods = (
            "private synchronized NativeOwnerControlPlane ownerControl(Context context)",
            "private synchronized void autoStartOwnerIfSession(Activity activity)",
            "private synchronized void installFckFileInfoResponseWitnessFromApi(ClassLoader appLoader)",
            "private synchronized void installFckFileInfoResponseWitness(",
            "private void processFckFileInfoResponse(",
            "private synchronized void installFckRetrofitCallResponseWitness(",
        )
        for signature in methods:
            with self.subTest(signature=signature):
                self.assertEqual(
                    body(self.before_73[EXIT], signature),
                    body(self.before_74[EXIT], signature),
                    "A1-415's first owner acoustic FAIL must not be falsely "
                    "ascribed to an unchanged automatic playback method",
                )

    def test_owner_control_construction_same_as_audible_67(self):
        signature = "private synchronized NativeOwnerControlPlane ownerControl(Context context)"
        self.assertEqual(
            body(self.before_67[EXIT], signature),
            body(self.current[EXIT], signature),
        )

    def test_response_constructor_pre_proceed_mainline_still_identical_to_67(self):
        signature = "private synchronized void installFckFileInfoResponseWitness("
        marker = "Object retrofitResponse=chain.proceed();"
        old = body(self.before_67[EXIT], signature)
        current = body(self.current[EXIT], signature)
        self.assertIn(marker, old)
        self.assertIn(marker, current)
        self.assertEqual(
            old[:old.index(marker) + len(marker)],
            current[:current.index(marker) + len(marker)],
            "The original patch-before-Retrofit-constructor path has changed",
        )

    def test_selected_source_id_witness_is_same_as_audible_67(self):
        for signature in (
            "synchronized void onNativePlayerSourceSetter(Object source)",
            "synchronized String currentExactPublisherTrackIdForSource()",
        ):
            with self.subTest(signature=signature):
                self.assertEqual(
                    body(self.before_67[RENDERER], signature),
                    body(self.current[RENDERER], signature),
                )

    def test_original_dto_recognition_and_url_validation_are_unchanged(self):
        for signature in (
            "private static boolean isCelikoAudioUrl(String value)",
            "private static void find(Object value,int depth,List<Object> out,",
            "private static boolean looksLikeFileInfo(Object value)",
            "private static boolean isUrlList(List<?> values)",
            "private static List<Field> fields(Class<?> type)",
        ):
            with self.subTest(signature=signature):
                self.assertEqual(
                    body(self.before_67[PATCHER], signature),
                    body(self.current[PATCHER], signature),
                )

    def test_two_argument_patch_is_active_but_no_selected_audio_claim(self):
        response = body(
            self.current[EXIT], "private void processFckFileInfoResponse("
        )
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(trackId)", response)
        self.assertIn("owner.grantForFileInfoResponse(trackId)", response)
        self.assertIn("patch=CelikoFileInfoResponsePatcher.patch(\n"
                      "                    body,grant.audioUrl);", response)
        self.assertIn("synchronized(ownerRestoreLock)", response)
        self.assertIn("stoppedBeforePatch=ownerManualStopped;", response)
        self.assertNotIn("reapplyAlternateForCurrentTrack(", response)
        self.assertNotIn("restoreOriginalForCurrentTrack(", response)
        # A DTO mutation is not a test of selected Source / audio bytes.

    def test_73_to_74_actual_stop_start_behavior_changed(self):
        before = self.before_73[EXIT]
        after = self.before_74[EXIT]
        self.assertIn("ownerManualStartSong=pinned;", before)
        self.assertIn("ownerManualStartSong=null;", after)
        self.assertIn("restoreOriginalForCurrentTrack(currentPublisher)", before)
        self.assertIn(
            "NEXT_FILEINFO_ONLY_CURRENT_STREAM_UNCHANGED", after
        )
        self.assertNotIn(
            "NEXT_FILEINFO_ONLY_CURRENT_STREAM_UNCHANGED", before
        )


if __name__ == "__main__":
    unittest.main()
