"""Synthetic tests for the prebuilt owner APK Redroid gate."""
import unittest

from a1_405_redroid_install_existing_apk import (
    PACKAGE,
    grant_activity_seen,
    process_seen,
    resumed_activity_seen,
)


class A1405RedroidOwnerApkTests(unittest.TestCase):
    def test_only_clone_resumed_activity_counts(self):
        dump = (
            "mResumedActivity: ActivityRecord{123 u0 "
            + PACKAGE
            + "/ru.yandex.music.MainActivity t12}"
        )
        self.assertTrue(resumed_activity_seen(dump))
        self.assertFalse(resumed_activity_seen("mResumedActivity: ActivityRecord{u0 com.android.settings/.Settings}"))

    def test_top_resumed_activity_is_supported(self):
        dump = "topResumedActivity=ActivityRecord{u0 " + PACKAGE + "/.MainActivity}"
        self.assertTrue(resumed_activity_seen(dump))

    def test_grant_credentials_activity_is_detected(self):
        self.assertTrue(grant_activity_seen(
            "mResumedActivity: ActivityRecord{u0 com.android.server.accounts.GrantCredentialsPermissionActivity}"
        ))
        self.assertFalse(grant_activity_seen("mResumedActivity: ActivityRecord{u0 " + PACKAGE + "/.MainActivity}"))

    def test_process_check_requires_clone_package(self):
        self.assertTrue(process_seen("u0_a123  1234  1  pro.celikom.yandex.nativeclonelab"))
        self.assertFalse(process_seen("u0_a123  1234  1  com.yandex.music"))


if __name__ == "__main__":
    unittest.main()
