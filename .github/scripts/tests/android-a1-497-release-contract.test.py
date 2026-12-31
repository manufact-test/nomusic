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
            "owner_signer_sha256":module.CERT,"install_mode":"UPDATE_EXISTING","first_install_authorized":False,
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
    def test_fresh_install_authorized_provenance_is_not_a_stable_update_candidate(self):
        self.proof["install_mode"]="FRESH_INSTALL_AUTHORIZED"
        self.proof["first_install_authorized"]=True
        self.dump()
        with self.assertRaisesRegex(ValueError,"PROVENANCE_INVALID"):
            self.verify()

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


    def make_transport_bundle(self):
        bundle=Path(self.temp.name)/"transport"
        bundle.mkdir()
        code=24025703
        apk_name=f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"
        source_commit="b"*40
        apk_sha="d"*64
        cert_sha="ab"*32
        cms_name=apk_name+".cms"
        (bundle/cms_name).write_bytes(b"c"*1048577)
        (bundle/"PRIVATE-DELIVERY-CERT.pem").write_text("test-cert")
        proof={
            "schema":1,"distribution_only":True,
            "source_repository":"manufact-test/nomusic","source_branch":"main",
            "source_commit":source_commit,"workflow_run_id":987,"workflow_run_attempt":1,
            "owner_signer_verified":True,"owner_signer_sha256":module.CERT,
            "install_mode":"UPDATE_EXISTING","native_runtime_tested":False,
            "product_release":False,"single_apk":True,"first_install_authorized":False,
            "package_name":module.PKG,"version_code":str(code),"source_version_code":str(code),
            "apk":apk_name,"apk_size":1048576,"apk_sha256":apk_sha,"min_sdk":29
        }
        (bundle/"BUILD-PROVENANCE.json").write_text(json.dumps(proof))
        manifest={
            "CELIKOM_PRIVATE_APK_TRANSPORT":"ENCRYPTED",
            "CELIKOM_RELEASE":"A1-616 / 100.75 / 24025703",
            "PACKAGE":module.PKG,"INSTALL_MODE":"UPDATE_EXISTING",
            "BASE_VERSION":"100.74 / 24025702","PLAINTEXT_APK":apk_name,
            "PLAINTEXT_APK_SIZE_BYTES":"1048576","PLAINTEXT_APK_SHA256":apk_sha,
            "ENCRYPTED_FILE":cms_name,"ENCRYPTED_FILE_SHA256":hashlib.sha256((bundle/cms_name).read_bytes()).hexdigest(),
            "ENCRYPTION":"CMS_EnvelopedData_AES-256-CBC_RSA-3072",
            "RECIPIENT_CERT_SHA256":cert_sha,"SOURCE_COMMIT":source_commit,
            "WORKFLOW_RUN_ID":"987","OWNER_SIGNER_SHA256":module.CERT,
            "PUBLIC_ARTIFACT_CONTAINS_PLAINTEXT_APK":"NO"
        }
        (bundle/"PRIVATE-DELIVERY-MANIFEST.txt").write_text(
            "".join(f"{k}={v}\n" for k,v in manifest.items()))
        sums=[]
        for path in sorted(bundle.iterdir()):
            if path.name=="SHA256SUMS.txt": continue
            sums.append(f"{hashlib.sha256(path.read_bytes()).hexdigest()}  ./{path.name}")
        (bundle/"SHA256SUMS.txt").write_text("\n".join(sums)+"\n")
        return bundle,source_commit,apk_sha,cert_sha

    def test_exact_encrypted_transport_metadata(self):
        bundle,source,sha,cert_sha=self.make_transport_bundle()
        fingerprint=":".join(cert_sha[i:i+2] for i in range(0,64,2))
        with patch.object(module.subprocess,"run",return_value=types.SimpleNamespace(
                stdout="sha256 Fingerprint="+fingerprint+"\n")):
            metadata=module.verify_transport(bundle,987,1,sha,source,24025703,"A1-616")
        self.assertEqual(metadata["versionCode"],24025703)
        self.assertEqual(metadata["versionName"],"100.75")
        self.assertEqual(metadata["sizeBytes"],1048576)
        self.assertEqual(metadata["minSdk"],29)

    def test_encrypted_transport_rejects_tampered_cms(self):
        bundle,source,sha,cert_sha=self.make_transport_bundle()
        cms=next(bundle.glob("*.cms"))
        cms.write_bytes(cms.read_bytes()+b"tamper")
        fingerprint=":".join(cert_sha[i:i+2] for i in range(0,64,2))
        with patch.object(module.subprocess,"run",return_value=types.SimpleNamespace(
                stdout="sha256 Fingerprint="+fingerprint+"\n")):
            with self.assertRaisesRegex(ValueError,"CMS_SHA256"):
                module.verify_transport(bundle,987,1,sha,source,24025703,"A1-616")

    def test_encrypted_transport_rejects_plaintext_apk(self):
        bundle,source,sha,cert_sha=self.make_transport_bundle()
        (bundle/"unexpected.apk").write_bytes(b"x")
        fingerprint=":".join(cert_sha[i:i+2] for i in range(0,64,2))
        with patch.object(module.subprocess,"run",return_value=types.SimpleNamespace(
                stdout="sha256 Fingerprint="+fingerprint+"\n")):
            with self.assertRaisesRegex(ValueError,"PLAINTEXT_APK_PRESENT"):
                module.verify_transport(bundle,987,1,sha,source,24025703,"A1-616")

if __name__=="__main__":unittest.main()
