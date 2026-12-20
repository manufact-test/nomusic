#!/usr/bin/env python3
"""A1-485: freeze A1-484 audio and restart; restore GOLDEN status and CTA semantics."""
import json, re, subprocess, unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
BASE="a612abd8b87fefbbb50348b7b7fbdd188058e499"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
REL="android/native-yandex-hooklab/exit-callsite-witness-module/"
JAVA=ROOT/REL/"app/src/main/java/pro/celikom/a1exitwitness"
PROTECTED=(
 "CelikoFileInfoResponsePatcher.java","CelikoCipherPassthrough.java",
 "FileInfoGrantCache.java","NativeFileInfoReplacementPolicy.java",
 "FckResponseConstructorContract.java","FckResponseBodyContract.java",
 "FileInfoPlaybackCorrelation.java","NativeRendererStreamEvidence.java",
 "NativePublisherTransport.java","NativeModeAudioCacheKeyScope.java",
 "NativeFileInfoUrlCapture.java","CelikomModeBootstrapLease.java",
 "CelikomOwnedRestartRequest.java","ModeTransitionSourceReadWitness.java",
 "NativeOwnerControlPlane.java","NativeCustomerUpload.java",
 "NativeCurrentSong.java","CelikomRestartTrampolineActivity.java",
)
def source(file,rev):
 return subprocess.check_output(["git","show",str(rev)+":"+str(file.relative_to(ROOT))],cwd=ROOT)
def block(t,a,b):
 return t[t.index(a):t.index(b,t.index(a))]
class A1485Contract(unittest.TestCase):
 def test_byte_exact_original_audio_and_restart_helper(self):
  for name in PROTECTED:
   with self.subTest(name=name):
    f=JAVA/name
    self.assertEqual(f.read_bytes(),source(f,BASE))
   # The first nine GOLDEN decoder contracts remain unchanged.
  for name in PROTECTED[:9]:
   f=JAVA/name
   self.assertEqual(f.read_bytes(),source(f,GOLDEN))
  for name in ("ExitCallsiteWitness.java","NativeWindowSongPresence.java"):
   f=JAVA/name
   self.assertEqual(f.read_bytes(),source(f,BASE))
  manifest=ROOT/"android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py"
  self.assertEqual(manifest.read_bytes(),source(manifest,BASE))
 def test_scope_and_single_owner_build_only(self):
  changed=set(subprocess.check_output(["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
  allow={
    REL+"app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
    REL+"tests/webpanel-current-song.test.mjs",
    "android/native-yandex-hooklab/ci/test_a1_485_golden_status_and_contribution_gates.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
    ".github/workflows/android-a1-485-golden-status-windows-contributions-private.yml",
    "docs/android/A1-485-GOLDEN-STATUS-WINDOWS-CONTRIBUTIONS-OWNER-TEST-20261220.md",
    "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
  }
  self.assertFalse(changed-allow,"UNREVIEWED_FILES:"+repr(changed-allow))
 def test_exact_golden_status_and_windows_pending_vs_proposal_gates(self):
  f=JAVA/"NativeCelikomWebPanel.java"
  src=f.read_text()
  golden=source(f,GOLDEN).decode()
  pat=r'private static final String NATIVE_JS\s*=\s*("(?:\\.|[^"\\])*")\s*;'
  m=re.search(pat,src,re.S)
  self.assertIsNotNone(m)
  js=json.loads(m.group(1))
  self.assertIn('"versionLabel",presence.label(control.hasSession())',src)
  self.assertIn('"versionLabel",presence.label(control.hasSession())',golden)
  self.assertIn('let version=refreshing?"Проверяем наличие версии CELIKOM…":(currentSongState.versionLabel||"")',js)
  self.assertIn('const approved=effectiveStatus==="approved"||requestState==="approved"',js)
  self.assertIn('const duplicate=!refreshing&&["pending"].includes(presence)',js)
  self.assertIn('canOpenSuggest=!approved&&(canSuggest||canViewPending)',js)
  self.assertIn('canOpenUpload=!approved&&(canUpload||canViewPending)',js)
  self.assertIn('const suggestDuplicate=duplicate||requestState==="pending"||requestState==="approved"',js)
  self.assertIn('show("[data-upload-form]",!duplicate&&(canUpload||uploading))',js)
  self.assertIn('submit.disabled=!canUpload||!chosen||checkingFile||uploading',js)
  self.assertNotIn('sourceLabel=',js)
  self.assertNotIn('catalogueLabel=',js)
  self.assertNotIn('Режим CELIKOM включён · воспроизведение идёт',js)
  self.assertNotIn('["pending","approved"].includes(currentSongState.versionStatus)',js)
  self.assertIn('uploadingIdentity=suggestionIdentity()',js)
  self.assertIn('acceptedUploadIdentity=uploadingIdentity',js)
  self.assertIn('\u00a0администраторов',js)
  presence=(JAVA/"NativeWindowSongPresence.java").read_text()
  for phrase in ("Версия песни CELIKOM доступна для подмены",
                 "Версия песни CELIKOM на проверке",
                 "Версия песни CELIKOM ещё не загружена"):
   self.assertIn(phrase,presence)
  # The Windows main branch contract was reviewed before this patch; the
  # frozen Android source snapshot does not contain its newest C# helper.
  self.assertIn('requestState==="pending"',js)
  self.assertIn('canOpenUpload=!approved&&(canUpload||canViewPending)',js)
 def test_owner_signer_version_guard(self):
  f=ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
  text=f.read_text()
  self.assertIn('A1_485_BRANCH="work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220"',text)
  self.assertIn("(A1_485_BRANCH, 24025611)",text)
  self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',text)
  self.assertIn("UPDATE_EXISTING",text)
  prev=source(f,BASE).decode()
  self.assertEqual(text,prev.replace(
    'A1_484_BRANCH="work/android-a1-484-restore-playback-status-and-upload-card-20261220"',
    'A1_484_BRANCH="work/android-a1-484-restore-playback-status-and-upload-card-20261220"\nA1_485_BRANCH="work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220"').replace(
    "                (A1_484_BRANCH, 24025610),",
    "                (A1_484_BRANCH, 24025610),\n                (A1_485_BRANCH, 24025611),"))
if __name__=="__main__": unittest.main()
