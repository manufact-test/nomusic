#!/usr/bin/env python3
"""A1-497: one user-facing Stable OTA channel; signed build artifacts stay inside the release pipeline."""
import json
from pathlib import Path
import re
import subprocess
import textwrap
import unittest

ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")
REPO_ROOT=Path(__file__).resolve().parents[3]
OWNER_WORKFLOW=(REPO_ROOT/".github/workflows/android-a1-497-owner-private.yml").read_text(encoding="utf-8")
OWNER_STAGE_WORKFLOW=(REPO_ROOT/".github/workflows/android-a1-497-owner-stage.yml").read_text(encoding="utf-8")
UPDATE_CHECK_WORKFLOW=(REPO_ROOT/".github/workflows/android-a1-497-owner-update-check.yml").read_text(encoding="utf-8")
BUILDER=(ROOT/"ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")

class SingleStableUpdateSafety(unittest.TestCase):
    def test_owner_provenance_python_block_compiles(self):
        command=OWNER_WORKFLOW.index('python3 - "$RUNNER_TEMP/a1-405-build-report.json"')
        marker=OWNER_WORKFLOW.index("<<'PY'",command)
        start=OWNER_WORKFLOW.index(chr(10),marker)+1
        body=[]
        for line in OWNER_WORKFLOW[start:].splitlines():
            if line.strip()=="PY":
                break
            body.append(line)
        source=textwrap.dedent(chr(10).join(body))
        compile(source,"owner_release_provenance.py","exec")

    def test_only_accepted_stable_feed_in_app(self):
        for needle in ('/updates/android/a1-stable.json','"stable".equals(j.getString("channel"))',
                       '"/releases/android/a1/"','HttpsURLConnection',
                       'http.setInstanceFollowRedirects(false)',
                       'SIGNER="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"'):
            self.assertIn(needle,UPDATER,needle)
        for forbidden in ('a1-owner.json','ownerAuthorization','ownerMode','ownerCheck',
                          'privateTest','Authorization','/downloads/android/a1-owner/'):
            self.assertNotIn(forbidden,UPDATER,forbidden)

    def test_one_user_facing_update_flow(self):
        for needle in ('data-update-panel','data-update-check','data-update-download',
                       'post(\\\"update-check\\\")','case "update-check":',
                       'updateCenter.check();','updateCenter.download();'):
            self.assertIn(needle,WEB,needle)
        for forbidden in ('Закрытые тестовые обновления','data-update-owner','data-update-stable',
                          'update-owner-check','update-stable-check','updateCenter.ownerCheck',
                          'updateCenter.stableCheck'):
            self.assertNotIn(forbidden,WEB,forbidden)
        self.assertEqual(WEB.count('case "update-check":'),1)
        self.assertEqual(WEB.count('case "update-download":'),1)

    def test_signing_hash_and_system_install(self):
        for needle in ('verifyArchive(app,staging,target);','ensureSigner(app);',
                       'getPackageArchiveInfo','hasSigningCertificate',
                       'new ApkVerifier.Builder(apk).build().verify()',
                       'verifyApkSigner(file)','SIGNER.equals(actual)',
                       'bytes!=target.size','target.sha.equals(hex(hash.digest()))',
                       'ACTION_VIEW','FLAG_GRANT_READ_URI_PERMISSION'):
            self.assertIn(needle,UPDATER,needle)
        self.assertNotIn('getApkContentsSigners',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNING_CERTIFICATES',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNATURES',UPDATER)

    def test_javascript_syntax(self):
        match=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(match)
        js=json.loads(match.group(1))
        result=subprocess.run(["node","--check","-"],input=js,text=True,capture_output=True,timeout=20)
        self.assertEqual(result.returncode,0,result.stderr)

    def test_first_install_is_an_explicit_private_build_only_path(self):
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'", OWNER_WORKFLOW)
        self.assertIn("contains(github.event.head_commit.message, '[first-install-a1-497]')", OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL=1", OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_FIRST_INSTALL_PRIVATE=1", OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_INSTALLED_CERT_SHA256=", OWNER_WORKFLOW)
        self.assertIn('"FRESH_INSTALL_AUTHORIZED"', OWNER_WORKFLOW)
        self.assertIn('test "$CELIKOM_A1_SOURCE_VERSION_CODE" = "24025702"', OWNER_WORKFLOW)
        self.assertIn('VERSION!="24025702"', BUILDER)
        self.assertIn('CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk', OWNER_WORKFLOW)
        self.assertIn("FRESH_INSTALL_PRIVATE_SCOPE_INVALID", BUILDER)
        self.assertIn('not build_only', BUILDER)
        self.assertIn('os.getenv("GITHUB_REF_NAME")!="main"', BUILDER)
        self.assertIn('"install_mode": expected_install_mode', OWNER_WORKFLOW)
        self.assertNotIn("gh release create", OWNER_WORKFLOW)
        self.assertNotIn("android-a1-497-promotion-request.json", OWNER_WORKFLOW)

    def test_a1_556_signed_track_field_is_generated_and_packaged(self):
        for needle in ("a1_private_track_id_api_provenance.py",
                       "test_a1_private_track_id_api_provenance.py",
                       "PrivateFileInfoTrackIdSourceTarget.java",
                       "AVAILABLE = true",
                       'b"PrivateFileInfoTrackIdSourceTarget"',
                       "CELIKOM_A1_SOURCE_VERSION_CODE: '24025702'"):
            self.assertIn(needle,OWNER_WORKFLOW,needle)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025659),',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025665),',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025666),',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025667),',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025670),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025671),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025673),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025676),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025677),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025678),',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025679),',BUILDER)  # previous candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025680),',BUILDER)  # A1-586 private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025681),',BUILDER)  # A1-587 private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025682),',BUILDER)  # previous A1-588 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025683),',BUILDER)  # prior A1-589 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025684),',BUILDER)  # previous A1-591 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025685),',BUILDER)  # prior A1-592 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025686),',BUILDER)  # prior A1-593 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025687),',BUILDER)  # prior A1-594 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025688),',BUILDER)  # previous A1-598 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025691),',BUILDER)  # previous A1-601 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025692),',BUILDER)  # previous A1-602 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025693),',BUILDER)  # previous A1-603 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025694),',BUILDER)  # previous A1-604 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025696),',BUILDER)  # previous A1-607/608 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025697),',BUILDER)  # previous A1-609/610 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025698),',BUILDER)  # previous A1-611 owner candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025699),',BUILDER)  # previous A1-612 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025700),',BUILDER)  # previous A1-613 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025701),',BUILDER)  # previous A1-614 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025702),',BUILDER)  # current A1-615 candidate
        version_guard=next(line for line in BUILDER.splitlines() if 'int(VERSION) in (' in line)
        self.assertIn('24025666',version_guard)
        self.assertIn('24025667',version_guard)
        self.assertIn('24025668',version_guard)
        self.assertIn('24025670',version_guard)
        self.assertIn('24025671',version_guard)
        self.assertIn('24025673',version_guard)
        self.assertIn('24025676',version_guard)
        self.assertIn('24025677',version_guard)
        self.assertIn('24025678',version_guard)
        self.assertIn('24025679',version_guard)
        self.assertIn('24025680',version_guard)
        self.assertIn('24025681',version_guard)
        self.assertIn('24025682',version_guard)
        self.assertIn('24025683',version_guard)
        self.assertIn('24025684',version_guard)
        self.assertIn('24025685',version_guard)
        self.assertIn('24025686',version_guard)
        self.assertIn('24025687',version_guard)
        self.assertIn('24025688',version_guard)
        self.assertIn('24025691',version_guard)
        self.assertIn('24025692',version_guard)
        self.assertIn('24025693',version_guard)
        self.assertIn('24025694',version_guard)
        self.assertIn('24025695',version_guard)
        self.assertIn('24025696',version_guard)
        self.assertIn('24025697',version_guard)
        self.assertIn('24025698',version_guard)
        self.assertIn('24025699',version_guard)
        self.assertIn('24025700',version_guard)
        self.assertIn('24025702',version_guard)

    def test_a1_615_source_origin_rehearsal_uses_the_next_candidate_version(self):
        self.assertIn("Rehearse exact main A1-615 100.74 source-origin diagnostic prebuild gate (no APK)", UPDATE_CHECK_WORKFLOW)
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025702'", UPDATE_CHECK_WORKFLOW)

    def test_a1_615_private_actions_artifact_is_encrypted_and_contains_no_plain_apk(self):
        self.assertIn("openssl cms -encrypt -binary -aes-256-cbc", OWNER_WORKFLOW)
        self.assertIn("celikom-a1-private-delivery", OWNER_WORKFLOW)
        self.assertIn("10074-24025702-first-install-private-encrypted", OWNER_WORKFLOW)
        self.assertIn("CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk", OWNER_WORKFLOW)
        self.assertNotIn("CELIKOM-A1-497-24025694-UPDATE-CENTER-OWNER-CANDIDATE.apk", OWNER_WORKFLOW)
        self.assertNotIn("CELIKOM-A1-497-24025693-UPDATE-CENTER-OWNER-CANDIDATE.apk", OWNER_WORKFLOW)
        self.assertIn("name: celikom-a1-615-", OWNER_WORKFLOW)
        self.assertIn("path: ${{ runner.temp }}/celikom-a1-private-delivery/*", OWNER_WORKFLOW)
        self.assertNotIn("path: ${{ runner.temp }}/celikom-a1-owner-phone-test/*", OWNER_WORKFLOW)
        self.assertIn("PRIVATE-DELIVERY-MANIFEST.txt", OWNER_WORKFLOW)
        self.assertIn("celikom-a1-615-10074-24025702-first-install-private-encrypted", OWNER_STAGE_WORKFLOW)
        self.assertIn("--transport-dir", OWNER_STAGE_WORKFLOW)
        self.assertIn("--release-id A1-615", OWNER_STAGE_WORKFLOW)
        self.assertIn("receive-a1-apk", OWNER_WORKFLOW)
        self.assertIn("environment: floki-deploy", OWNER_WORKFLOW)
        self.assertIn("PUBLIC_ARTIFACT_CONTAINS_PLAINTEXT_APK=NO", OWNER_WORKFLOW)
        self.assertIn("PLAINTEXT_APK_MUST_NOT_BE_UPLOADED", OWNER_WORKFLOW)
        self.assertNotIn("BEGIN PRIVATE KEY", OWNER_WORKFLOW)
        self.assertIn("GH_ACTIONS_NO_RELEASE_PERMISSION", OWNER_WORKFLOW)

    def test_audio_boundary_is_untouched(self):
        for marker in ('NativeModeAudioCacheKeyScope','CelikoFileInfoResponsePatcher',
                       'NativeOwnerControlPlane','onTrackChanged','song_status'):
            self.assertNotIn(marker,UPDATER)

if __name__=="__main__":unittest.main()
