#!/usr/bin/env python3
"""Offline negative and positive checks for exact owner signed artifact contract."""
import hashlib
import importlib.util
import json
from pathlib import Path
import tempfile
import types
import unittest
from unittest.mock import patch

SOURCE=Path(__file__).resolve().parents[1]/"android-a1-497-release-contract.py"
spec=importlib.util.spec_from_file_location("a1497contract",SOURCE)
module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)

class ReleaseContractTest(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        root=Path(self.temp.name)
        self.apk=root/"CELIKOM-A1-497-24025637-UPDATE-CENTER-OWNER-CANDIDATE.apk"
        self.apk.write_bytes(b"a"*1048576)
        self.sha=hashlib.sha256(self.apk.read_bytes()).hexdigest()
        self.provenance=root/"BUILD-PROVENANCE.json"
        self.proof={
            "schema":1,"distribution_only":True,"source_repository":"manufact-test/nomusic",
            "source_branch":module.BRANCH,"source_commit":"a"*40,"workflow_run_id":123,
            "workflow_run_attempt":1,"owner_signer_verified":True,
            "owner_signer_sha256":module.CERT,"install_mode":"UPDATE_EXISTING",
            "native_runtime_tested":False,"product_release":False,"apk":self.apk.name,
            "apk_size":self.apk.stat().st_size,"apk_sha256":self.sha,
            "version_code":"24025637","source_version_code":"24025637"
        }
        self.dump()
    def dump(self):
        self.provenance.write_text(json.dumps(self.proof))
    def fake_run(self,args,**kwargs):
        if "apksigner" in args[0]:
            return types.SimpleNamespace(stdout="Signer #1 certificate SHA-256 digest: "+module.CERT+
                 "\nVerified using v2 scheme (APK Signature Scheme v2): true\n")
        return types.SimpleNamespace(stdout="package: name='"+module.PKG+
              "' versionCode='24025637' versionName='2025.10.4'\nsdkVersion:'29'\n")
    def verify(self):
        with patch.object(module.subprocess,"run",side_effect=self.fake_run):
            return module.verify(self.apk,self.provenance,123,self.sha,"apksigner","aapt")
    def test_exact_signed_candidate(self):
        m=self.verify()
        self.assertEqual(m["versionCode"],24025637)
        self.assertEqual(m["versionName"],"100.9")
        self.assertEqual(m["notesRu"],"")
        self.assertEqual(m["apkUrl"],f"https://celikom.com/releases/android/a1/24025637-{self.sha}.apk")
        self.assertEqual(m["channel"],"stable")
    def test_wrong_digest(self):
        with self.assertRaisesRegex(ValueError,"APK_HASH"):
            with patch.object(module.subprocess,"run",side_effect=self.fake_run):
                module.verify(self.apk,self.provenance,123,"f"*64,"apksigner","aapt")
    def test_old_legacy_package(self):
        def wrong(args,**kwargs):
            result=self.fake_run(args,**kwargs)
            return types.SimpleNamespace(stdout=result.stdout.replace(module.PKG,"pro.celikom.nativeprobe"))
        with patch.object(module.subprocess,"run",side_effect=wrong):
            with self.assertRaisesRegex(ValueError,"WRONG_PACKAGE"):
                module.verify(self.apk,self.provenance,123,self.sha,"apksigner","aapt")
    def test_wrong_signer(self):
        def wrong(args,**kwargs):
            result=self.fake_run(args,**kwargs)
            return types.SimpleNamespace(stdout=result.stdout.replace(module.CERT,"f"*64))
        with patch.object(module.subprocess,"run",side_effect=wrong):
            with self.assertRaisesRegex(ValueError,"CERTIFICATE"):
                module.verify(self.apk,self.provenance,123,self.sha,"apksigner","aapt")
    def test_public_provenance(self):
        self.proof["product_release"]=True;self.dump()
        with self.assertRaisesRegex(ValueError,"PROVENANCE_INVALID"):self.verify()
    def test_wrong_source(self):
        self.proof["source_branch"]="feature/android-main-update-center-20261220";self.dump()
        with self.assertRaisesRegex(ValueError,"PROVENANCE_INVALID"):self.verify()
    def test_wrong_run(self):
        self.proof["workflow_run_id"]=456;self.dump()
        with self.assertRaisesRegex(ValueError,"PROVENANCE_INVALID"):self.verify()
    def test_legacy_version(self):
        self.proof["version_code"]="24025629";self.dump()
        with self.assertRaisesRegex(ValueError,"WRONG_PROVENANCE_VERSION"):self.verify()
    def test_corrupted_apk(self):
        self.apk.write_bytes(b"b"*1048576)
        with self.assertRaisesRegex(ValueError,"APK_HASH"):self.verify()

    def test_friendly_version_sequence(self):
        self.assertEqual(module.friendly_version(24025629),"100.1")
        self.assertEqual(module.friendly_version(24025630),"100.2")
        self.assertEqual(module.friendly_version(24025631),"100.3")
        self.assertEqual(module.friendly_version(24025632),"100.4")
        self.assertEqual(module.friendly_version(24025633),"100.5")
        self.assertEqual(module.friendly_version(24025634),"100.6")
        self.assertEqual(module.friendly_version(24025635),"100.7")
        self.assertEqual(module.friendly_version(24025636),"100.8")
        self.assertEqual(module.friendly_version(24025637),"100.9")

if __name__=="__main__":unittest.main()
