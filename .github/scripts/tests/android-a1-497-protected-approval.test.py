#!/usr/bin/env python3
"""Offline negative cases for GitHub approval-gated Android A1 promotion."""
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

SRC=Path(__file__).resolve().parents[1]/"android-a1-497-protected-approval.py"
spec=importlib.util.spec_from_file_location("a1497approval",SRC)
a=importlib.util.module_from_spec(spec);spec.loader.exec_module(a)

def request():
    return {"schema":1,"channel":"stable","version_code":24025634,
            "sha256":"a"*64,"source_run":50666379093,
            "source_commit":"b"*40,"baseline_24025625_ui_checked":True,"ota_test_after_promotion":True,"publish":True}

class ApprovalSafety(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.file=Path(self.temp.name)/"approval-request.json"
        self.data=request()
        self.write()
    def write(self):self.file.write_text(json.dumps(self.data))
    def parse(self):return a.parse_request(self.file)
    def test_owner_accepted_explicit_request(self):
        self.assertEqual(self.parse()["version_code"],24025634)
        self.assertTrue(a.approval_record(self.parse(),approval_run=777)["approved"]["owner_accepted"])
    def test_no_verified_baseline_denied(self):
        self.data["baseline_24025625_ui_checked"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_post_promotion_ota_requirement(self):
        self.data["ota_test_after_promotion"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_no_published_candidate_denied(self):
        self.data["publish"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_wrong_version_and_hash_denied(self):
        self.data["version_code"]=24025625;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
        self.data=request();self.data["sha256"]="f"*63;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_unprotected_environment_denied(self):
        with patch.object(a,"api",return_value={"protection_rules":[]}):
            with self.assertRaisesRegex(RuntimeError,"REQUIRED_OWNER_REVIEWER_MISSING"):
                a.verify_environment("mock")
    def test_wrong_reviewer_denied(self):
        wrong={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"someone-else"}}]}]}
        with patch.object(a,"api",return_value=wrong):
            with self.assertRaisesRegex(RuntimeError,"REQUIRED_OWNER_REVIEWER_MISSING"):
                a.verify_environment("mock")
    def test_explicit_owner_rule_needed(self):
        good={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}]}
        with patch.object(a,"api",return_value=good):
            self.assertEqual(a.verify_environment("mock"),good)
    def test_downgrade_and_changed_same_code_denied(self):
        new=a.approval_record(self.parse(),approval_run=777)
        older={"approved":{"version_code":24025627,"sha256":"a"*64,
            "source_run":123,"owner_accepted":True}}
        with self.assertRaisesRegex(RuntimeError,"PUBLIC_VERSION_DOWNGRADE"):
            a.check_monotonic(older,new)
        same={"approved":dict(new["approved"])}
        same["approved"]["sha256"]="f"*64
        with self.assertRaisesRegex(RuntimeError,"SAME_CODE_CHANGED"):
            a.check_monotonic(same,new)
    def test_no_implicit_publish_marker(self):
        self.assertEqual(a.approval_record(self.parse(),approval_run=777)["channel"],"stable")
        self.assertEqual(a.approval_record(self.parse(),approval_run=777)["approved"]["sha256"],"a"*64)

if __name__=="__main__":unittest.main()
