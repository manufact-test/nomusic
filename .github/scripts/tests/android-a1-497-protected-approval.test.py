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
    return {"schema":2,"channel":"stable","version_code":24025637,
            "sha256":"a"*64,"source_run":12345,
            "source_commit":"b"*40,"baseline_version_code":24025630,
            "baseline_source_commit":a.BASELINE_SOURCE_COMMIT,
            "ota_test_after_promotion":True,"publish":True}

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
        self.assertEqual(self.parse()["version_code"],24025637)
        self.assertTrue(a.approval_record(self.parse(),approval_run=777)["approved"]["owner_accepted"])
    def test_only_the_owner_accepted_1002_baseline_is_allowed(self):
        self.data["baseline_version_code"]=24025625;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
        self.data=request();self.data["baseline_source_commit"]="f"*40;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_post_promotion_ota_requirement(self):
        self.data["ota_test_after_promotion"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_no_published_candidate_denied(self):
        self.data["publish"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_wrong_version_and_hash_denied(self):
        self.data["version_code"]=24025636;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
        self.data=request();self.data["sha256"]="f"*63;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_source_must_descend_from_exact_1002_baseline(self):
        r=request()
        run={"status":"completed","conclusion":"success","head_sha":r["source_commit"],
             "head_branch":"main","head_repository":{"full_name":"manufact-test/nomusic"},
             "path":".github/workflows/android-a1-497-owner-private.yml@refs/heads/main"}
        good={"status":"ahead","ahead_by":521,"behind_by":0,"total_commits":521,
              "base_commit":{"sha":a.BASELINE_SOURCE_COMMIT},
              "merge_base_commit":{"sha":a.BASELINE_SOURCE_COMMIT}}
        with patch.object(a,"api",side_effect=[run,good]) as mocked_api:
            a.verify_source(r,"mock")
        mocked_api.assert_any_call(f"/repos/{a.REPO}/actions/runs/{r['source_run']}","mock")
        mocked_api.assert_any_call(
            f"/repos/{a.REPO}/compare/{a.BASELINE_SOURCE_COMMIT}...{r['source_commit']}?per_page=1",
            "mock")

    def test_compare_api_rejects_diverged_or_wrong_merge_base(self):
        base=a.BASELINE_SOURCE_COMMIT
        head="b"*40
        good={"status":"ahead","ahead_by":521,"behind_by":0,"total_commits":521,
              "base_commit":{"sha":base},"merge_base_commit":{"sha":base}}
        cases=[
            ({**good,"base_commit":{"sha":"f"*40}},"COMMIT_COMPARE_INVALID"),
            ({**good,"merge_base_commit":{"sha":"f"*40}},"COMMIT_COMPARE_INVALID"),
            ({**good,"status":"diverged"},"BASELINE_SOURCE_NOT_ANCESTOR"),
            ({**good,"behind_by":1},"BASELINE_SOURCE_NOT_ANCESTOR"),
            ({**good,"ahead_by":0,"total_commits":0,"status":"identical"},
             "BASELINE_SOURCE_NOT_ANCESTOR"),
            ({**good,"total_commits":520},"BASELINE_SOURCE_NOT_ANCESTOR"),
        ]
        for payload,expected in cases:
            with self.subTest(expected=expected,payload=payload):
                with patch.object(a,"api",return_value=payload):
                    with self.assertRaisesRegex(RuntimeError,expected):
                        a.is_ancestor(base,head,"mock")
        with self.assertRaisesRegex(RuntimeError,"COMMIT_COMPARE_IDENTITY"):
            a.is_ancestor("not-a-commit",head,"mock")
    def test_compare_api_uses_separate_bounded_size_limit(self):
        class Response:
            def __init__(self,body):self.body=body
            def __enter__(self):return self
            def __exit__(self,*args):return False
            def read(self,limit):return self.body[:limit]
        body=json.dumps("x"*160_000).encode()
        compare=f"/repos/{a.REPO}/compare/{a.BASELINE_SOURCE_COMMIT}...{'b'*40}?per_page=1"
        with patch.object(a.urllib.request,"urlopen",return_value=Response(body)):
            self.assertEqual(len(a.api(compare,"mock")),160_000)
        normal=f"/repos/{a.REPO}/actions/runs/123"
        with patch.object(a.urllib.request,"urlopen",return_value=Response(body)):
            with self.assertRaisesRegex(RuntimeError,"API_OVERSIZE"):
                a.api(normal,"mock")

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
    def test_environment_branch_allowlist_must_include_approval_branch(self):
        env={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}],
            "deployment_branch_policy":{"custom_branch_policies":True}}
        branch={"protected":False}
        policies={"branch_policies":[{"name":"main","type":"branch"}]}
        with patch.object(a,"api",side_effect=[env,branch,policies]):
            with self.assertRaisesRegex(RuntimeError,"APPROVAL_BRANCH_NOT_ALLOWED"):
                a.verify_environment("mock")
    def test_environment_allows_exact_approval_branch(self):
        env={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}],
            "deployment_branch_policy":{"custom_branch_policies":True}}
        branch={"protected":False}
        policies={"branch_policies":[{"name":a.APPROVAL_BRANCH,"type":"branch"}]}
        with patch.object(a,"api",side_effect=[env,branch,policies]):
            self.assertEqual(a.verify_environment("mock"),env)
    def test_downgrade_and_changed_same_code_denied(self):
        new=a.approval_record(self.parse(),approval_run=777)
        older={"approved":{"version_code":24025638,"sha256":"a"*64,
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
