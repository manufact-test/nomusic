#!/usr/bin/env python3
"""A1-497 fail-closed Android release tests, no network/Floki access."""
import base64
import importlib.util
import json
import os
from pathlib import Path
import unittest
from unittest.mock import patch
import types

ROOT=Path(__file__).resolve().parents[1]
def load(name,filename):
    spec=importlib.util.spec_from_file_location(name,ROOT/filename)
    obj=importlib.util.module_from_spec(spec);spec.loader.exec_module(obj)
    return obj

root=load("a1497root","floki-a1-497-release-root.py")
approval=load("a1497approval","android-a1-497-protected-approval.py")

def fixture(code=24025626):
    digest="a"*64
    m={"schemaVersion":1,"enabled":True,"channel":"stable",
       "packageName":root.PKG,"signerSha256":root.CERT,
       "versionCode":code,"versionName":root.friendly_version(code) if code>=24025630 else str(code),"sizeBytes":1048576,
       "apkSha256":digest,"minSdk":29,
       "apkUrl":root.ORIGIN+f"/releases/android/a1/{code}-{digest}.apk",
       "notesRu":"Обновление CELIKOM"}
    proof={"schema":1,"distribution_only":True,
           "source_repository":"manufact-test/nomusic",
           "source_branch":"main",
           "workflow_run_id":50664336133,"workflow_run_attempt":1,
           "source_commit":"5e3f120d9be58deba6332ab343a5590823ae5671",
           "owner_signer_verified":True,"owner_signer_sha256":root.CERT,
           "install_mode":"UPDATE_EXISTING","first_install_authorized":False,"product_release":False,
           "source_version_code":str(code),"apk_sha256":digest,
           "apk_size":m["sizeBytes"],
           "apk":f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"}
    return m,proof

class A1ReleaseTests(unittest.TestCase):
    def test_owner_verification_workflow_accepts_normal_release_range(self):
        owner_stage=(ROOT.parent/"workflows/android-a1-497-owner-stage.yml").read_text()
        self.assertIn("24025626<=data['version_code']<=2147483647",owner_stage)
        self.assertNotIn("24025799",owner_stage)

    def test_owner_signed_manifest_accepts_exact_package(self):
        m,proof=fixture()
        self.assertEqual(root.validate(m,proof),(24025626,"a"*64,proof["apk"]))
    def test_root_rejects_fresh_install_provenance_for_stable_release(self):
        m,proof=fixture(24025702)
        proof["install_mode"]="FRESH_INSTALL_AUTHORIZED"
        proof["first_install_authorized"]=True
        with self.assertRaisesRegex(RuntimeError,"BUILD_PROVENANCE"):
            root.validate(m,proof)
    def test_feature_branch_build_provenance_is_no_longer_accepted(self):
        m,proof=fixture(24025633)
        proof["source_branch"]="feature/android-main-update-center-20261220"
        with self.assertRaisesRegex(RuntimeError,"BUILD_PROVENANCE"):
            root.validate(m,proof)

    def test_future_version_code_is_not_limited_to_the_old_release_band(self):
        m,proof=fixture(24025800)
        self.assertEqual(root.validate(m,proof),(24025800,"a"*64,proof["apk"]))

    def test_floki_transport_uses_the_general_android_version_range(self):
        helper=(ROOT/"floki-a1-497-root-promote.sh").read_text()
        self.assertIn('[[ "$A1_497_VERSION_CODE" =~ ^[0-9]{8,10}$ ]]',helper)
        self.assertIn('(( A1_497_VERSION_CODE >= 24025626 && A1_497_VERSION_CODE <= 2147483647 ))',helper)
        self.assertNotIn("24025637",helper)
        self.assertNotIn("24025799",helper)
        import subprocess
        result=subprocess.run(["bash","-n",str(ROOT/"floki-a1-497-root-promote.sh")],
                              capture_output=True,text=True)
        self.assertEqual(result.returncode,0,result.stderr)
    def test_friendly_100_2_manifest_is_accepted_by_root(self):
        m,proof=fixture(24025630)
        self.assertEqual(m["versionName"],"100.2")
        self.assertEqual(root.validate(m,proof),(24025630,"a"*64,proof["apk"]))
    def test_main_100_6_manifest_is_accepted_by_root(self):
        m,proof=fixture(24025634)
        proof["source_branch"]="main"
        self.assertEqual(m["versionName"],"100.6")
        self.assertEqual(root.validate(m,proof),(24025634,"a"*64,proof["apk"]))
    def test_retired_v24025624_cannot_enter_private_staging(self):
        m,proof=fixture()
        m["versionCode"]=24025624
        m["versionName"]="24025624"
        m["apkUrl"]=root.ORIGIN+"/releases/android/a1/24025624-"+m["apkSha256"]+".apk"
        proof["source_version_code"]="24025624"
        proof["apk"]="CELIKOM-A1-497-24025624-UPDATE-CENTER-OWNER-CANDIDATE.apk"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,proof)
    def test_no_private_owner_download_or_basic_auth_gate(self):
        source=(ROOT/"floki-a1-497-release-root.py").read_text()
        for obsolete in ("owner_https_check","owner_authorization","make_owner_manifest",
                         "atomic_link(user_apk,latest)"):
            self.assertNotIn(obsolete,source)
        self.assertIn("cleanup_legacy_owner_channel()",source)
        self.assertIn('"channel":"root-verified"',source)

    def test_root_cleans_only_verified_older_spool_entries(self):
        source=(ROOT/"floki-a1-497-release-root.py").read_text()
        self.assertIn("remove_stale_spool(folder,spool.st_uid,code,digest)",source)
        self.assertIn('if code<a["version_code"]:',source)
        self.assertIn('elif code==a["version_code"]:',source)
        self.assertIn('A1_497_FUTURE_UNAPPROVED_SPOOL_IGNORED',source)
        self.assertNotIn("SPOOL_TOO_MANY",source)
        cleanup=source.split("def remove_stale_spool",1)[1].split("def main",1)[0]
        self.assertNotIn("validate(m,proof)",cleanup)

    def test_legacy_package_never_accepted(self):
        m,p=fixture();m["packageName"]="pro.celikom.nativeprobe"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_unknown_signer_rejected(self):
        m,p=fixture();m["signerSha256"]="f"*64
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_wrong_immutable_url_rejected(self):
        m,p=fixture();m["apkUrl"]="https://example.com/evil.apk"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_unsigned_or_public_build_rejected(self):
        m,p=fixture();p["product_release"]=True
        with self.assertRaisesRegex(RuntimeError,"BUILD_PROVENANCE"):root.validate(m,p)
    def test_wrong_source_commit_and_older_code_rejected(self):
        m,p=fixture();p["source_version_code"]="24025621"
        with self.assertRaisesRegex(RuntimeError,"BUILD_PROVENANCE"):root.validate(m,p)
        m,p=fixture();m["versionCode"]=24025625
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_approved_marker_requires_exact_fields(self):
        with patch.object(root.subprocess,"run",return_value=types.SimpleNamespace(
                returncode=0,stdout=json.dumps({"schema":1,"channel":"stable","approved":None}).encode())):
            self.assertIsNone(root.approved())
        marker={"schema":1,"channel":"stable","approved":{
            "version_code":24025626,"sha256":"a"*64,"source_run":50664336133,
            "approval_run":123456789,"owner_accepted":True}}
        with patch.object(root.subprocess,"run",return_value=types.SimpleNamespace(
                returncode=0,stdout=json.dumps(marker).encode())):
            self.assertEqual(root.approved()["sha256"],"a"*64)
        marker["approved"]["owner_accepted"]=False
        with patch.object(root.subprocess,"run",return_value=types.SimpleNamespace(
                returncode=0,stdout=json.dumps(marker).encode())):
            with self.assertRaisesRegex(RuntimeError,"APPROVAL_FIELDS"):root.approved()
    def test_protected_record_sets_exact_approval_marker_after_real_owner_review(self):
        request={"schema":3,"channel":"stable","publish":True,
                 "version_code":24025659,"sha256":"a"*64,
                 "build_run":12345,"verify_run":23456,"source_commit":"b"*40}
        stored={}
        event={"state":"approved","user":{"login":"manufact-test"},
               "environments":[{"name":"android-stable-production"}]}
        def api_mock(path,token,method="GET",value=None):
            if path.endswith("/approvals"):return [event]
            self.assertEqual(method,"PUT")
            self.assertIn("/contents/.github/release/android-a1-customer-stable.json",path)
            marker=json.loads(base64.b64decode(value["content"]))
            stored["marker"]=marker
            return {}
        with patch.dict(os.environ,{"GITHUB_REPOSITORY":"manufact-test/nomusic",
                                    "GITHUB_REF_NAME":approval.APPROVAL_BRANCH,
                                    "GITHUB_EVENT_NAME":"push","GITHUB_RUN_ID":"50683904616"}):
            with patch.object(approval,"verify_source",return_value=None), \
                 patch.object(approval,"verify_environment",return_value=None), \
                 patch.object(approval,"get_approval",side_effect=lambda token:(stored.get("marker"),None)), \
                 patch.object(approval,"api",side_effect=api_mock):
                approval.record(request,"mocked_readonly_token")
                self.assertEqual(stored["marker"],approval.approval_record(request))
                self.assertEqual(stored["marker"]["approved"]["approval_run"],50683904616)
                approval.record(request,"mocked_readonly_token")
                self.assertEqual(stored["marker"]["approved"]["source_run"],12345)

    def test_root_verifies_approved_source_against_trusted_main_mirror(self):
        marker={"version_code":24025637,"sha256":"a"*64,"source_run":50666379093,
                "approval_run":123456789,"owner_accepted":True}
        source_commit="f"*40
        main_commit="1"*40
        calls=[]
        def successful_git(args,**kwargs):
            calls.append(args)
            if args[-3:]==["rev-parse","--verify","refs/heads/main"]:
                return types.SimpleNamespace(returncode=0,stdout=(main_commit+chr(10)).encode())
            return types.SimpleNamespace(returncode=0,stdout=b"")
        with patch.object(root.subprocess,"run",side_effect=successful_git):
            root.verify_approved_source_in_mirror(marker,source_commit)
        self.assertEqual(len(calls),2)
        self.assertEqual(calls[1][-3:],["--is-ancestor",source_commit,main_commit])

    def test_root_rejects_unapproved_or_unreachable_source(self):
        marker={"version_code":24025637,"sha256":"a"*64,"source_run":50666379093,
                "approval_run":123456789,"owner_accepted":True}
        source_commit="f"*40
        main_commit="1"*40
        with self.assertRaisesRegex(RuntimeError,"OWNER_APPROVAL_MARKER_INVALID"):
            root.verify_approved_source_in_mirror(dict(marker,owner_accepted=False),source_commit)
        with self.assertRaisesRegex(RuntimeError,"SOURCE_COMMIT_INVALID"):
            root.verify_approved_source_in_mirror(marker,"not-a-commit")
        def source_not_in_main(args,**kwargs):
            if args[-3:]==["rev-parse","--verify","refs/heads/main"]:
                return types.SimpleNamespace(returncode=0,stdout=(main_commit+chr(10)).encode())
            if args[-3:]==["--is-ancestor",source_commit,main_commit]:
                return types.SimpleNamespace(returncode=1,stdout=b"")
            return types.SimpleNamespace(returncode=0,stdout=b"")
        with patch.object(root.subprocess,"run",side_effect=source_not_in_main):
            with self.assertRaisesRegex(RuntimeError,"SOURCE_COMMIT_NOT_IN_MAIN"):
                root.verify_approved_source_in_mirror(marker,source_commit)

    def test_installer_embedded_python_syntax(self):
        import subprocess
        installer=(ROOT/"floki-a1-497-install.sh").read_text()
        for start,end in (("python3 - \"$REAL\" <<'PY'", "\nPY"),):
            self.assertEqual(installer.count(start),1)
            embedded=installer.split(start,1)[1].split(end,1)[0]
            compile(embedded,"floki installer embedded Python","exec")
        result=subprocess.run(["bash","-n",str(ROOT/"floki-a1-497-install.sh")],capture_output=True,text=True)
        self.assertEqual(result.returncode,0,result.stderr)
    def test_no_windows_or_legacy_nginx_mutation(self):
        installer=(ROOT/"floki-a1-497-install.sh").read_text()
        self.assertIn("A1-497 STABLE ROUTES",installer)
        self.assertIn("auth_basic off;",installer)
        self.assertNotIn("a1-owner",installer)
        self.assertNotIn("celikom-a1-owner",installer)
        self.assertNotIn("owner-downloads",installer)
        self.assertNotIn("PYOWNER",installer)
        self.assertIn("A1_497_UNAPPROVED_STABLE_FEED_VISIBLE",installer)
        self.assertIn("location = /downloads/windows/CELIKOM-Windows-latest.exe",installer)
        self.assertNotIn("location = /updates/android/a1-owner.json {",installer)


    def test_owner_build_stages_plaintext_only_in_restricted_floki_intake(self):
        owner=(ROOT.parent/"workflows/android-a1-497-owner-private.yml").read_text()
        self.assertIn("environment: floki-deploy",owner)
        self.assertIn("receive-a1-apk",owner)
        self.assertIn("A1_497_RESTRICTED_FLOKI_PRIVATE_INTAKE_SHA256_VERIFIED_NO_PUBLICATION",owner)
        self.assertIn("PUBLIC_ARTIFACT_CONTAINS_PLAINTEXT_APK=NO",owner)
        # A1-615 100.74 is an already-built, signed baseline; the current
        # owner workflow now builds A1-616 100.75. The root promotion must pin
        # the exact historical A1-615 transport artifact instead of expecting
        # that older artifact name inside the newer build workflow.
        promotion=(ROOT.parent/"workflows/android-a1-497-root-promotion.yml").read_text()
        self.assertIn("celikom-a1-615-10074-24025702-update-existing-private-encrypted",promotion)

    def test_root_promotion_uses_the_pre_staged_intake_receipt(self):
        workflow=(ROOT.parent/"workflows/android-a1-497-root-promotion.yml").read_text()
        helper=(ROOT/"floki-a1-497-root-promote.sh").read_text()
        self.assertIn("pre-staged private intake candidate",workflow)
        self.assertNotIn("receive-a1-apk",workflow)
        self.assertIn("A1_497_UPLOAD_TOKEN=$(python3",helper)
        self.assertIn('token=receipt.get("token")',helper)
        self.assertIn('if [[ "$promotion_succeeded" == "1" ]]',helper)
        self.assertNotIn(': "$A1_497_UPLOAD_TOKEN"',helper)

if __name__=="__main__":unittest.main()
