#!/usr/bin/env python3
"""A1-492 source scope: retain A1-487 audio and A1-491 status, allow only five A1-492 Java diagnostics/status files."""
import subprocess
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
BASE = "f54cb32711ae50d95a9e7706f433f9d68b318bf5"
PREFIX = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
WEB = PREFIX + "NativeCelikomWebPanel.java"
PRESENCE = PREFIX + "NativeWindowSongPresence.java"
NOTIFY = PREFIX + "NativeCelikomNotification.java"
TEST = "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java"

def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True)
def source(path):
    return (ROOT / path).read_text(encoding="utf-8")

class A1492Source(unittest.TestCase):
    def test_exact_frozen_audio(self):
        self.assertEqual(git("merge-base", BASE, "HEAD").strip(), BASE)
        paths = git("ls-tree", "-r", "--name-only", BASE, PREFIX).splitlines()
        approved_diff={WEB, PRESENCE,
            PREFIX+"NativeOwnerControlPlane.java",
            PREFIX+"NativeCurrentSongStatusTrace.java",
            PREFIX+"DiagnosticSessionBuffer.java"}
        protected = [p for p in paths if p not in approved_diff]
        self.assertGreater(len(protected), 45)
        for path in protected:
            with self.subTest(path=path):
                self.assertEqual((ROOT / path).read_bytes(),
                    subprocess.check_output(["git", "show", f"{BASE}:{path}"],cwd=ROOT))
        for path in (
            "server/src/Application/TrackUploadStatusService.php",
            "server/src/Application/UploadService.php",
            "server/src/Application/TrackRequestService.php",
            "server/src/Reward/RewardService.php",
            "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py",
        ):
            self.assertEqual((ROOT/path).read_bytes(),
                subprocess.check_output(["git","show",f"{BASE}:{path}"],cwd=ROOT))

    def test_actual_status_source_priority(self):
        panel = source(WEB)
        presence = source(PRESENCE)
        self.assertIn("NativeWindowSongPresence.selectedVersionStatus(",panel)
        self.assertIn("songState.hasSignedGrantApproval(",panel)
        self.assertIn("state.hasPublisherIdentity()",panel)
        self.assertIn("state.ownerEpoch==control.ownerEpoch()",panel)
        self.assertIn('&&!"approved".equals(displayedStatus)',panel)
        self.assertIn('new NativeWindowSongPresence.View(',panel)
        self.assertIn('"versionLabel",new NativeWindowSongPresence.View(',panel)
        self.assertIn("if(selectedSignedGrant)return \"approved\";",presence)
        self.assertIn("if(exactPublisherCurrent",presence)
        self.assertIn("return catalogueStatus;",presence)
        self.assertIn("allowsSuggest(",presence)
        self.assertIn('"none".equals(status)',presence)
        self.assertNotIn("dispatchExactOwnerPlayerStop",panel)
        self.assertNotIn("setPublisherTrackId(",panel)

    def test_ordered_metadata_candidates_and_edition_invariants(self):
        presence=source(PRESENCE)
        tests=source(TEST)
        self.assertIn('verifiedAlternativeEditionBaseTitle(title,album)',presence)
        self.assertIn('title.trim().equals(album.trim())',presence)
        self.assertIn('addMetadataForArtistOrders(paths,title,artist,"",durationMs)',presence)
        self.assertIn('addMetadataForArtistOrders(paths,alternateBase,artist,album,durationMs)',presence)
        for name in ("Ау","Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ",
                     "Live","Крылья","My Wave","A1-488"):
            self.assertIn(name,tests)
        self.assertNotIn("currentTrackFallbackId",presence)
        self.assertIn("safeUnqualifiedDisplayTitle(title)",presence)
        self.assertIn("return exactTrackId!=null?exactTrackId:metadataTrackId;",presence)

    def test_a1_487_exact_js_css_cards_and_signer_persist(self):
        old=git("show",f"{BASE}:{WEB}")
        now=source(WEB)
        # All original HTML, styles, cards, rights, benefit JS remain byte-exact.
        for key in ("ORIGINAL_HTML","EXTENSION_CSS","MOBILE_CSS","NATIVE_JS"):
            prefix="    private static final String "+key+" = "
            previous=[line for line in old.splitlines() if line.startswith(prefix)]
            current=[line for line in now.splitlines() if line.startswith(prefix)]
            self.assertEqual(len(previous),1,key)
            self.assertEqual(previous,current,"Unapproved WebPanel asset change: "+key)
        builder="android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
        original=git("show",f"{BASE}:{builder}")
        revised=source(builder)
        expected=original.replace(
            'A1_487_BRANCH="work/android-a1-487-notification-benefits-copy-20261220"',
            'A1_487_BRANCH="work/android-a1-487-notification-benefits-copy-20261220"'
            +chr(10)+'A1_488_BRANCH="investigate/android-a1-488-false-none-root-cause-20261220"'
        ).replace(
            '                (A1_487_BRANCH, 24025613),',
            '                (A1_487_BRANCH, 24025613),'
            +chr(10)+'                (A1_488_BRANCH, 24025614),'
        )
        # A1-489 adds another owner-private version allowlist, without changing
        # any signing, extraction, mode lease or stock-Yandex packaging path.
        expected=expected.replace(
            'A1_488_BRANCH="investigate/android-a1-488-false-none-root-cause-20261220"',
            'A1_488_BRANCH="investigate/android-a1-488-false-none-root-cause-20261220"'
            +chr(10)+'A1_489_BRANCH="work/android-a1-489-status-resolution-20261220"'
        ).replace(
            '                (A1_488_BRANCH, 24025614),',
            '                (A1_488_BRANCH, 24025614),'
            +chr(10)+'                (A1_489_BRANCH, 24025615),'
        )
        # A1-491 is only one further pinned owner-signed update-existing version.
        expected=expected.replace(
            'A1_489_BRANCH="work/android-a1-489-status-resolution-20261220"',
            'A1_489_BRANCH="work/android-a1-489-status-resolution-20261220"'
            +chr(10)+'A1_491_BRANCH="fix/android-a1-491-floki-catalogue-identity-20261220"'
        ).replace(
            '                (A1_489_BRANCH, 24025615),',
            '                (A1_489_BRANCH, 24025615),'
            +chr(10)+'                (A1_491_BRANCH, 24025616),'
        )
        expected=expected.replace(
            'A1_491_BRANCH="fix/android-a1-491-floki-catalogue-identity-20261220"',
            'A1_491_BRANCH="fix/android-a1-491-floki-catalogue-identity-20261220"'
            +chr(10)+'A1_492_BRANCH="fix/android-a1-492-diagnostics-krylya-20261220"'
        ).replace(
            '                (A1_491_BRANCH, 24025616),',
            '                (A1_491_BRANCH, 24025616),'
            +chr(10)+'                (A1_492_BRANCH, 24025617),'
        )
        self.assertEqual(revised,expected,"Only owner build branch/version gate can change")

    def test_notification_identical_a1_487(self):
        self.assertEqual((ROOT/NOTIFY).read_bytes(),
            subprocess.check_output(["git","show",f"{BASE}:{NOTIFY}"],cwd=ROOT))
        # A1-492 edits are strictly status-only, no native audio hooks.
        owner=source(PREFIX+"NativeOwnerControlPlane.java")
        self.assertIn("newFixedThreadPool(6)",owner)
        self.assertIn("statusOnly?metadataStatusNetwork:customerNetwork",owner)
        self.assertIn('if(!customerGetAllowed(path))',owner)
        trace=source(PREFIX+"NativeCurrentSongStatusTrace.java")
        self.assertIn('NO_UNIQUE_CURRENT_REVISION_CANDIDATE',trace)
        buffer=source(PREFIX+"DiagnosticSessionBuffer.java")
        self.assertIn("512 * 1024",buffer)
        self.assertIn("MAINLINE_DIAGNOSTIC_COMPACT_SUMMARY",buffer)
        self.assertIn("METRICA_API",buffer)
        self.assertIn("MAINLINE_SWITCH_PRIORITY_SECTION",buffer)
        notification=source(NOTIFY)
        self.assertIn('boolean positiveEvidence="approved".equals(state.versionStatus)',notification)
        self.assertIn('songState.hasSignedGrantApproval(state.song,state.ownerEpoch)',notification)
        self.assertIn('boolean actions=showActions(state,view,matched,positiveEvidence,',notification)

if __name__=="__main__":
    unittest.main()
