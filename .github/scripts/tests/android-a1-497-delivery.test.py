#!/usr/bin/env python3
"""A1-497 fail-closed Android release tests, no network/Floki access."""
import base64
import importlib.util
import hashlib
import json
import os
from pathlib import Path
import tempfile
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
spool=load("a1497spool","floki-a1-497-spool.py")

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
           "install_mode":"UPDATE_EXISTING","product_release":False,
           "source_version_code":str(code),"apk_sha256":digest,
           "apk_size":m["sizeBytes"],
           "apk":f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"}
    return m,proof

class A1ReleaseTests(unittest.TestCase):
    def test_stage_workflows_reject_pre_1009_candidates(self):
        owner_stage=(ROOT.parent/"workflows/android-a1-497-owner-stage.yml").read_text()
        floki_stage=(ROOT.parent/"workflows/android-a1-497-floki-owner.yml").read_text()
        floor="24025637<=data['version_code']<=24025799"
        self.assertIn(floor,owner_stage)
        self.assertIn(floor,floki_stage)

    def test_owner_signed_manifest_accepts_exact_package(self):
        m,proof=fixture()
        self.assertEqual(root.validate(m,proof),(24025626,"a"*64,proof["apk"]))
        self.assertEqual(spool.validate(m,proof,proof["apk"]),(24025626,"a"*64))
    def test_legacy_feature_receipt_remains_accepted_for_existing_1005(self):
        m,proof=fixture(24025633)
        proof["source_branch"]="feature/android-main-update-center-20261220"
        self.assertEqual(root.validate(m,proof),(24025633,"a"*64,proof["apk"]))
        self.assertEqual(spool.validate(m,proof,proof["apk"]),(24025633,"a"*64))
    def test_friendly_100_2_manifest_is_accepted_by_root_and_spool(self):
        m,proof=fixture(24025630)
        self.assertEqual(m["versionName"],"100.2")
        self.assertEqual(root.validate(m,proof),(24025630,"a"*64,proof["apk"]))
        self.assertEqual(spool.validate(m,proof,proof["apk"]),(24025630,"a"*64))
    def test_main_100_6_manifest_is_accepted_by_root_and_spool(self):
        m,proof=fixture(24025634)
        proof["source_branch"]="main"
        self.assertEqual(m["versionName"],"100.6")
        self.assertEqual(root.validate(m,proof),(24025634,"a"*64,proof["apk"]))
        self.assertEqual(spool.validate(m,proof,proof["apk"]),(24025634,"a"*64))
    def test_retired_v24025624_cannot_enter_private_staging(self):
        m,proof=fixture()
        m["versionCode"]=24025624
        m["versionName"]="24025624"
        m["apkUrl"]=root.ORIGIN+"/releases/android/a1/24025624-"+m["apkSha256"]+".apk"
        proof["source_version_code"]="24025624"
        proof["apk"]="CELIKOM-A1-497-24025624-UPDATE-CENTER-OWNER-CANDIDATE.apk"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,proof)
        with self.assertRaisesRegex(ValueError,"MANIFEST_IDENTITY"):spool.validate(m,proof,proof["apk"])
    def test_owner_manifest_not_a_stable_feed(self):
        m,_=fixture()
        owner=root.make_owner_manifest(m)
        self.assertEqual(owner["channel"],"owner")
        self.assertEqual(owner["apkUrl"],f'https://celikom.com/downloads/android/a1-owner/24025626-{"a"*64}.apk')
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):
            root.validate(owner,fixture()[1])
    def test_legacy_package_never_accepted(self):
        m,p=fixture();m["packageName"]="pro.celikom.nativeprobe"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
        with self.assertRaisesRegex(ValueError,"MANIFEST_IDENTITY"):spool.validate(m,p,p["apk"])
    def test_unknown_signer_rejected(self):
        m,p=fixture();m["signerSha256"]="f"*64
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_wrong_immutable_url_rejected(self):
        m,p=fixture();m["apkUrl"]="https://example.com/evil.apk"
        with self.assertRaisesRegex(RuntimeError,"MANIFEST_IDENTITY"):root.validate(m,p)
    def test_unsigned_or_public_build_rejected(self):
        m,p=fixture();p["product_release"]=True
        with self.assertRaisesRegex(RuntimeError,"BUILD_PROVENANCE"):root.validate(m,p)
        with self.assertRaisesRegex(ValueError,"PROVENANCE"):spool.validate(m,p,p["apk"])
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
        request={"schema":2,"channel":"stable","publish":True,
                 "version_code":24025637,"sha256":"a"*64,
                 "source_run":12345,"source_commit":"b"*40,
                 "baseline_version_code":24025630,
                 "baseline_source_commit":approval.BASELINE_SOURCE_COMMIT,
                 "ota_test_after_promotion":True}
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

    def test_root_requires_real_manufact_test_approval_event(self):
        marker={"version_code":24025637,"sha256":"a"*64,"source_run":50666379093,
                "approval_run":123456789,"owner_accepted":True}
        source_commit="f"*40
        run={"head_repository":{"full_name":"manufact-test/nomusic"},
             "head_branch":approval.APPROVAL_BRANCH,
             "path":".github/workflows/android-a1-497-protected-promotion.yml@refs/heads/"+approval.APPROVAL_BRANCH,
             "event":"push","status":"in_progress","conclusion":None,"head_sha":"1"*40}
        approvals=[{"state":"approved","user":{"login":"manufact-test"},
                    "environments":[{"name":"android-stable-production"}]}]
        environment={"protection_rules":[{"type":"required_reviewers",
                       "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}]}
        requested={"schema":2,"channel":"stable","publish":True,
                   "version_code":marker["version_code"],"sha256":marker["sha256"],
                   "source_run":marker["source_run"],"source_commit":source_commit,
                   "baseline_version_code":24025630,
                   "baseline_source_commit":approval.BASELINE_SOURCE_COMMIT,
                   "ota_test_after_promotion":True}
        class Reply:
            status=200
            def __init__(self,url,body,limits):self.url=url;self.body=body;self.limits=limits
            def __enter__(self):return self
            def __exit__(self,*args):return False
            def geturl(self):return self.url
            def read(self,limit):
                self.limits.append((self.url,limit))
                return json.dumps(self.body).encode()[:limit]
        class FakeOpener:
            def __init__(self,approval,request=None,comparison=None):
                self.approval=approval
                self.request=request if request is not None else requested
                self.comparison=comparison if comparison is not None else {
                    "status":"ahead","ahead_by":521,"behind_by":0,"total_commits":521,
                    "base_commit":{"sha":root.BASELINE_SOURCE_COMMIT},
                    "merge_base_commit":{"sha":root.BASELINE_SOURCE_COMMIT}}
                self.limits=[]
            def open(self,request,timeout=0):
                url=request.full_url
                if url.endswith("/approvals"):result=self.approval
                elif url.endswith("/environments/android-stable-production"):result=environment
                elif "/compare/" in url:result=self.comparison
                elif "/contents/.github/release/android-a1-497-promotion-request.json?" in url:
                    result={"encoding":"base64","content":base64.b64encode(
                        json.dumps(self.request).encode()).decode()}
                else:result=run
                return Reply(url,result,self.limits)
        with patch.dict(os.environ, {"CELIKOM_A1_GH_READ_TOKEN":
                     "test.private-github_actions_token_12345"}):
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener(approvals)):
                root.check_real_github_approval(marker,source_commit)
                wrong=[{"state":"approved","user":{"login":"not-manufact-test"},
                        "environments":[{"name":"android-stable-production"}]}]
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener(wrong)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_OWNER_APPROVAL_NOT_FOUND"):
                        root.check_real_github_approval(marker,source_commit)
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener([])):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_OWNER_APPROVAL_NOT_FOUND"):
                        root.check_real_github_approval(marker,source_commit)
                wrong_request=dict(requested,sha256="b"*64)
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener(approvals,wrong_request)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_APPROVED_APK_NOT_PINNED_TO_RUN"):
                        root.check_real_github_approval(marker,source_commit)
            wrong_baseline=dict(requested,baseline_source_commit="f"*40)
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener(approvals,wrong_baseline)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_APPROVED_APK_NOT_PINNED_TO_RUN"):
                        root.check_real_github_approval(marker,source_commit)
            old_candidate=dict(requested,version_code=24025636)
            with patch.object(root.urllib.request,"build_opener",return_value=FakeOpener(approvals,old_candidate)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_APPROVED_APK_NOT_PINNED_TO_RUN"):
                        root.check_real_github_approval(marker,source_commit)
            valid=FakeOpener(approvals)
            with patch.object(root.urllib.request,"build_opener",return_value=valid):
                root.check_real_github_approval(marker,source_commit)
            compare_limits=[limit for url,limit in valid.limits if "/compare/" in url]
            self.assertEqual(compare_limits,[2_000_001])
            self.assertTrue(all(limit==32769 for url,limit in valid.limits if "/compare/" not in url))
            diverged={"status":"diverged","ahead_by":521,"behind_by":1,"total_commits":522,
                      "base_commit":{"sha":root.BASELINE_SOURCE_COMMIT},
                      "merge_base_commit":{"sha":root.BASELINE_SOURCE_COMMIT}}
            with patch.object(root.urllib.request,"build_opener",
                              return_value=FakeOpener(approvals,requested,comparison=diverged)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_APPROVAL_BASELINE_NOT_ANCESTOR"):
                    root.check_real_github_approval(marker,source_commit)
            wrong_merge={"status":"ahead","ahead_by":521,"behind_by":0,"total_commits":521,
                         "base_commit":{"sha":root.BASELINE_SOURCE_COMMIT},
                         "merge_base_commit":{"sha":"f"*40}}
            with patch.object(root.urllib.request,"build_opener",
                              return_value=FakeOpener(approvals,requested,comparison=wrong_merge)):
                with self.assertRaisesRegex(RuntimeError,"GITHUB_APPROVAL_BASELINE_NOT_ANCESTOR"):
                    root.check_real_github_approval(marker,source_commit)
    def test_root_rejects_control_characters_in_github_token(self):
        marker={"version_code":24025626,"sha256":"a"*64,"source_run":50672518214,
                "approval_run":50684355573,"owner_accepted":True}
        for token in ("bad-token-with-newline"+chr(10), "bad-token-with-carriage"+chr(13)):
            with patch.dict(os.environ, {"CELIKOM_A1_GH_READ_TOKEN":token}):
                with self.assertRaisesRegex(RuntimeError,"AUTHENTICATED_GITHUB_API_TOKEN_REQUIRED"):
                    root.check_real_github_approval(marker,"f"*40)

    def test_spool_copy_and_tamper(self):
        with tempfile.TemporaryDirectory() as d:
            base=Path(d)
            sp=base/"spool"
            m,p=fixture()
            apk=base/p["apk"]
            apk.write_bytes(b"X"*1048576)
            digest=hashlib.sha256(apk.read_bytes()).hexdigest()
            p["apk_sha256"]=digest;m["apkSha256"]=digest
            m["apkUrl"]=root.ORIGIN+f'/releases/android/a1/24025626-{digest}.apk'
            man=base/"manifest.json";proof=base/"BUILD-PROVENANCE.json"
            man.write_text(json.dumps(m));proof.write_text(json.dumps(p))
            target=spool.stage(apk,man,proof,sp)
            self.assertTrue((target/apk.name).is_file())
            self.assertEqual(spool.stage(apk,man,proof,sp),target)
            apk.write_bytes(b"Y"*1048576)
            with self.assertRaisesRegex(ValueError,"SIGNED_APK_HASH"):
                spool.stage(apk,man,proof,sp)
    def test_installer_embedded_python_syntax(self):
        import subprocess
        installer=(ROOT/"floki-a1-497-install.sh").read_text()
        for start,end in (("python3 - <<'PYOWNER'", "\nPYOWNER"),
                          ("python3 - \"$REAL\" <<'PY'", "\nPY")):
            self.assertEqual(installer.count(start),1)
            embedded=installer.split(start,1)[1].split(end,1)[0]
            compile(embedded,"floki installer embedded Python","exec")
        result=subprocess.run(["bash","-n",str(ROOT/"floki-a1-497-install.sh")],capture_output=True,text=True)
        self.assertEqual(result.returncode,0,result.stderr)
    def test_no_windows_or_legacy_nginx_mutation(self):
        installer=(ROOT/"floki-a1-497-install.sh").read_text()
        self.assertIn("A1-497 ISOLATED OWNER AND STABLE ROUTES",installer)
        self.assertIn("auth_basic off;",installer)
        self.assertIn("auth_basic_user_file",installer)
        self.assertEqual(installer.count('auth_basic "CELIKOM Android manual owner APK";'),2)
        self.assertEqual(installer.count("auth_basic_user_file /etc/nginx/celikom-a1-owner.htpasswd;"),2)
        self.assertIn("A1_497_UNAPPROVED_STABLE_FEED_VISIBLE",installer)
        self.assertIn("location = /downloads/windows/CELIKOM-Windows-latest.exe",installer)
        self.assertNotIn("location = /updates/android/a1-owner.json {",installer)

if __name__=="__main__":unittest.main()
