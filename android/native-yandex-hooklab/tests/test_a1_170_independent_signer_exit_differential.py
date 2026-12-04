"""Privacy-safe, no-device tests for original-namespace ARM13 exit evidence."""
from __future__ import annotations

import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
sys.path.insert(0, str(ROOT / "ci"))

from original_package_independent_signer_ab import classify_fresh_main_termination


def exit_record(pid: int, package: str = "ru.yandex.music",
                reason: int = 1, status: int = 0) -> str:
    return (
        "ApplicationExitInfo #0:\n"
        f" processName={package}\n pid={pid}\n"
        f" reason={reason}\n status={status}\n"
    )


class FreshExitDifferentialTests(unittest.TestCase):
    def test_exact_fresh_exit_self_zero(self) -> None:
        result = classify_fresh_main_termination(
            "", exit_record(5001), "", "")
        self.assertTrue(result["new_main_exit_record_seen"])
        self.assertEqual(result["new_main_exit_reason"], "EXIT_SELF")
        self.assertEqual(result["new_main_exit_status"], "ZERO")
        self.assertEqual(result["main_crash_category"], "NOT_OBSERVED")

    def test_prior_main_exit_does_not_contaminate_new_launch(self) -> None:
        old = exit_record(5001)
        result = classify_fresh_main_termination(old, old, "", "")
        self.assertFalse(result["new_main_exit_record_seen"])
        self.assertEqual(result["new_main_exit_reason"], "NOT_OBSERVED")

    def test_helper_or_other_package_cannot_be_main(self) -> None:
        result = classify_fresh_main_termination(
            "", exit_record(6001, "ru.yandex.music:helper") +
            exit_record(6002, "com.other.app"), "", "")
        self.assertFalse(result["new_main_exit_record_seen"])

    def test_fresh_main_fatal_categorized_without_leaking_logs(self) -> None:
        log = (
            "12-04 10:11:12.123  7001  7001 E AndroidRuntime: FATAL EXCEPTION: main\n"
            "12-04 10:11:12.124  7001  7001 E AndroidRuntime: "
            "java.lang.IllegalStateException: secret user account trace\n"
        )
        result = classify_fresh_main_termination(
            "", exit_record(7001, reason=4, status=1), log, "")
        self.assertEqual(result["new_main_exit_reason"], "JAVA_CRASH")
        self.assertEqual(result["main_crash_category"], "APPLICATION_STATE")
        self.assertTrue(result["android_runtime_fatal_main_seen"])
        self.assertNotIn("7001", json.dumps(result))
        self.assertNotIn("secret", json.dumps(result))

    def test_logs_from_unrelated_pid_are_not_attributed(self) -> None:
        log = (
            "12-04 10:11:12.123  9000  9000 E AndroidRuntime: FATAL EXCEPTION: main\n"
            "12-04 10:11:12.124  9000  9000 E AndroidRuntime: "
            "java.lang.SecurityException: unrelated\n"
        )
        result = classify_fresh_main_termination(
            "", exit_record(7001), log, "")
        self.assertFalse(result["android_runtime_fatal_main_seen"])
        self.assertEqual(result["main_crash_category"], "NOT_OBSERVED")


if __name__ == "__main__":
    unittest.main()
