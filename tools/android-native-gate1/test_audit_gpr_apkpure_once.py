import importlib.util
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path
from urllib.parse import parse_qs, urlsplit

SCRIPT = Path(__file__).with_name("audit_gpr_apkpure_once.py")
SPEC = importlib.util.spec_from_file_location("audit_gpr_apkpure_once", SCRIPT)
gpr = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = gpr
SPEC.loader.exec_module(gpr)


class ApkPureExactTargetTests(unittest.TestCase):
    def test_target_url_is_exactly_version_and_arch_pinned(self):
        parsed = urlsplit(gpr.metadata())
        query = parse_qs(parsed.query)
        self.assertEqual(parsed.hostname, "d.apkpure.net")
        self.assertEqual(query["versionCode"], [str(gpr.CODE)])
        self.assertEqual(query["nc"], [gpr.ARCH])
        self.assertEqual(gpr.PKG, "ru.yandex.music")
        self.assertEqual(gpr.VERSION, "2026.10.3 #170gpr")

    def test_redirect_guard_accepts_only_the_two_observed_https_hosts(self):
        self.assertEqual(
            gpr.guarded_url("https://data.winudf.com/XAPK/example"),
            "https://data.winudf.com/XAPK/example",
        )
        with self.assertRaisesRegex(ValueError, "APKPURE_URL_INVALID"):
            gpr.guarded_url("http://d.apkpure.net/file")
        with self.assertRaisesRegex(ValueError, "APKPURE_REDIRECT_HOST_NOT_ALLOWED"):
            gpr.guarded_url("https://unknown.example/file")

    def test_xapk_layout_requires_exact_base_and_four_expected_splits(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "fixture.xapk"
            with zipfile.ZipFile(path, "w") as archive:
                for name in sorted(gpr.EXPECTED_APK_ENTRY_BASENAMES):
                    archive.writestr(name, b"fixture")
            with zipfile.ZipFile(path) as archive:
                names = gpr.apk_entry_basenames(archive)
            self.assertEqual(set(names), gpr.EXPECTED_APK_ENTRY_BASENAMES)

    def test_xapk_layout_rejects_missing_or_unexpected_splits(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "fixture.xapk"
            with zipfile.ZipFile(path, "w") as archive:
                archive.writestr("ru.yandex.music.apk", b"fixture")
                archive.writestr("config.arm64_v8a.apk", b"fixture")
            with zipfile.ZipFile(path) as archive:
                with self.assertRaisesRegex(
                    ValueError, "APKPURE_XAPK_SPLIT_COUNT_MISMATCH"
                ):
                    gpr.apk_entry_basenames(archive)

    def test_manifest_parser_returns_exact_identity_fields(self):
        parsed = gpr.parse_manifest_output(
            "package: name='ru.yandex.music' versionCode='24026531' "
            "versionName='2026.10.3 #170gpr'\n"
        )
        self.assertEqual(parsed["package"], gpr.PKG)
        self.assertEqual(parsed["version_code"], gpr.CODE)
        self.assertEqual(parsed["version"], gpr.VERSION)

    def test_manifest_parser_rejects_unrecognized_output(self):
        with self.assertRaisesRegex(
            ValueError, "APK_MANIFEST_PACKAGE_VERSION_MISSING"
        ):
            gpr.parse_manifest_output("package: name='ru.yandex.music'\n")


if __name__ == "__main__":
    unittest.main()
