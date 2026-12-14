from pathlib import Path
import unittest


SCRIPT = Path(__file__).with_name("native_arm_redroid_boot_only.sh").read_text(
    encoding="utf-8"
)


class A1405RedroidBootOnlyTests(unittest.TestCase):
    def test_guest_requires_disposable_arm64_and_4k_host(self):
        self.assertIn('GITHUB_ACTIONS:-', SCRIPT)
        self.assertIn('uname -m', SCRIPT)
        self.assertIn('aarch64', SCRIPT)
        self.assertIn('getconf PAGESIZE', SCRIPT)
        self.assertIn('UNSUPPORTED_HOST_PAGE_SIZE', SCRIPT)

    def test_uses_pinned_official_arm64_redroid_image(self):
        self.assertIn(
            'redroid/redroid@sha256:41e5f0c1ff27a4a474c474e5595168cedf6c40fc5dd102c5617f48c80f511e9e',
            SCRIPT,
        )
        self.assertIn('--platform linux/arm64', SCRIPT)

    def test_starts_guest_with_interactive_stdin_and_pty(self):
        self.assertIn('docker run -itd --privileged', SCRIPT)
        self.assertIn('--mount type=bind,source=/dev/binderfs,target=/dev/binderfs', SCRIPT)

    def test_boot_gate_keeps_bounded_clean_retries_and_fails_closed(self):
        self.assertIn('for boot_attempt in 1; do', SCRIPT)
        self.assertIn('GUEST_EXITED_BEFORE_BOOT', SCRIPT)
        self.assertIn('CONTAINER_ARM_ANDROID_ONE_CLEAN_BOOT_ATTEMPT_FAILED', SCRIPT)
        self.assertIn('NATIVE_ARM_HOST_KERNEL_FEATURES_INCOMPLETE', SCRIPT)
        self.assertIn('CONFIG_ANDROID_BINDERFS', SCRIPT)
        self.assertIn('CONFIG_DMABUF_HEAPS_SYSTEM_OR_ION', SCRIPT)
        self.assertIn('if [ "$boot" != "true" ]; then', SCRIPT)
        self.assertIn('exit 2', SCRIPT)

    def test_host_dmesg_is_reduced_to_bounded_categories(self):
        self.assertIn('sudo dmesg --color=never', SCRIPT)
        self.assertIn('dmesg_before_lines', SCRIPT)
        self.assertIn('ANDROID_BOOT_INIT_FATAL_SIGNAL_7', SCRIPT)
        self.assertIn('ANDROID_BOOT_PROPERTY_AREA_INIT_FAILURE', SCRIPT)
        self.assertIn('host_dmesg_delta_lines', SCRIPT)
        self.assertIn('host_dmesg_init_lines', SCRIPT)
        self.assertIn('host_dmesg_init_uevent_lines', SCRIPT)
        self.assertIn('host_dmesg_init_binder_lines', SCRIPT)
        self.assertIn('host_dmesg_init_property_lines', SCRIPT)
        self.assertIn('host_dmesg_init_mount_lines', SCRIPT)
        self.assertIn('host_dmesg_uevent_lines', SCRIPT)
        self.assertIn('host_dmesg_binder_lines', SCRIPT)
        self.assertIn('host_dmesg_fatal_signal', SCRIPT)
        self.assertIn('rm -f "$dmesg_before" "$dmesg_after" "$dmesg_delta"', SCRIPT)
        self.assertNotIn('cat "$dmesg_delta"', SCRIPT)
        self.assertNotIn('echo "$dmesg_delta"', SCRIPT)

    def test_boot_only_harness_never_installs_an_apk(self):
        self.assertNotIn('pm install', SCRIPT)
        self.assertNotIn('adb install', SCRIPT)
        self.assertNotIn('docker cp', SCRIPT)
        self.assertNotIn('ru.yandex.music', SCRIPT)
        self.assertIn('"vendor_apk_installed":false', SCRIPT)


if __name__ == "__main__":
    unittest.main()
