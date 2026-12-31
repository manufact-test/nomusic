#!/usr/bin/env python3
"""Offline negative cases for the single main-branch Android A1 approval gate."""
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
    return {"schema":3,"channel":"stable","version_code":24025659,
            "sha256":"a"*64,"build_run":12345,"verify_run":23456,
            "source_commit":"b"*40,"publish":True}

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
        r=self.parse()
        marker=a.approval_record(r,approval_run=777)
        self.assertEqual(marker["approved"]["source_run"],r["build_run"])
        self.assertTrue(marker["approved"]["owner_accepted"])
    def test_old_baseline_and_post_ota_fields_are_not_required(self):
        self.assertEqual(set(self.parse()),set(request()))
        self.data["baseline_source_commit"]="f"*40
        self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_SCHEMA"):self.parse()
    def test_no_published_candidate_denied(self):
        self.data["publish"]=False;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_wrong_version_and_hash_denied(self):
        self.data["version_code"]=24025625;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
        self.data=request();self.data["sha256"]="f"*63;self.write()
        with self.assertRaisesRegex(RuntimeError,"REQUEST_IDENTITY"):self.parse()
    def test_build_and_verify_runs_must_be_exact_successful_workflows(self):
        r=request()
        build={"status":"completed","conclusion":"success","head_sha":r["source_commit"],
               "head_branch":"main","head_repository":{"full_name":a.REPO},
               "path":".github/workflows/android-a1-497-owner-private.yml@refs/heads/main"}
        verify={"status":"completed","conclusion":"success","head_branch":"main",
                "head_repository":{"full_name":a.REPO},
                "path":".github/workflows/android-a1-497-owner-stage.yml@refs/heads/main"}
        with patch.object(a,"api",side_effect=[build,verify]) as mocked:
            a.verify_source(r,"mock")
        mocked.assert_any_call(f"/repos/{a.REPO}/actions/runs/{r['build_run']}","mock")
        mocked.assert_any_call(f"/repos/{a.REPO}/actions/runs/{r['verify_run']}","mock")
        bad=dict(verify,conclusion="failure")
        with patch.object(a,"api",side_effect=[build,bad]):
            with self.assertRaisesRegex(RuntimeError,"VERIFY_RUN_MISMATCH"):
                a.verify_source(r,"mock")
    def test_wrong_build_commit_or_branch_denied(self):
        r=request()
        build={"status":"completed","conclusion":"success","head_sha":"c"*40,
               "head_branch":"main","head_repository":{"full_name":a.REPO},
               "path":".github/workflows/android-a1-497-owner-private.yml@refs/heads/main"}
        with patch.object(a,"api",return_value=build):
            with self.assertRaisesRegex(RuntimeError,"SOURCE_RUN_MISMATCH"):
                a.verify_source(r,"mock")
    def test_unprotected_environment_denied(self):
        with patch.object(a,"api",side_effect=[{"protection_rules":[]} ]):
            with self.assertRaisesRegex(RuntimeError,"REQUIRED_OWNER_REVIEWER_MISSING"):
                a.verify_environment("mock")
    def test_wrong_reviewer_denied(self):
        wrong={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"someone-else"}}]}]}
        with patch.object(a,"api",side_effect=[wrong]):
            with self.assertRaisesRegex(RuntimeError,"REQUIRED_OWNER_REVIEWER_MISSING"):
                a.verify_environment("mock")
    def test_explicit_owner_rule_needed(self):
        good={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}]}
        with patch.object(a,"api",side_effect=[good]):
            self.assertEqual(a.verify_environment("mock"),good)
    def test_environment_requires_the_exact_allowlisted_approval_branch(self):
        env={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}],
            "deployment_branch_policy":{"custom_branch_policies":True}}
        policies={"branch_policies":[{"name":a.APPROVAL_BRANCH,"type":"branch"}]}
        with patch.object(a,"api",side_effect=[env,policies]) as mocked:
            self.assertEqual(a.verify_environment("mock"),env)
        mocked.assert_any_call(f"/repos/{a.REPO}/environments/{a.ENVIRONMENT}","mock")
        mocked.assert_any_call(
            f"/repos/{a.REPO}/environments/{a.ENVIRONMENT}/deployment-branch-policies?per_page=100",
            "mock")
    def test_environment_rejects_main_when_only_approval_branch_is_allowlisted(self):
        env={"protection_rules":[{"type":"required_reviewers",
            "reviewers":[{"type":"User","reviewer":{"login":"manufact-test"}}]}],
            "deployment_branch_policy":{"custom_branch_policies":True}}
        policies={"branch_policies":[{"name":"main","type":"branch"}]}
        with patch.object(a,"api",side_effect=[env,policies]):
            with self.assertRaisesRegex(RuntimeError,"APPROVAL_BRANCH_NOT_ALLOWED"):
                a.verify_environment("mock")
    def test_downgrade_and_changed_same_code_denied(self):
        new=a.approval_record(self.parse(),approval_run=777)
        older={"approved":{"version_code":24025660,"sha256":"a"*64,
            "source_run":123,"owner_accepted":True}}
        with self.assertRaisesRegex(RuntimeError,"PUBLIC_VERSION_DOWNGRADE"):
            a.check_monotonic(older,new)
        same={"approved":dict(new["approved"])}
        same["approved"]["sha256"]="f"*64
        with self.assertRaisesRegex(RuntimeError,"SAME_CODE_CHANGED"):
            a.check_monotonic(same,new)
    def test_no_implicit_publish_marker(self):
        marker=a.approval_record(self.parse(),approval_run=777)
        self.assertEqual(marker["channel"],"stable")
        self.assertEqual(marker["approved"]["sha256"],"a"*64)

if __name__=="__main__":unittest.main()
