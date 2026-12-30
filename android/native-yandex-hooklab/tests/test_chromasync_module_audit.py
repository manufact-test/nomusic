import importlib.util
import sys
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parents[1] / "ci" / "audit_chromasync_module.py"
SPEC = importlib.util.spec_from_file_location("audit_chromasync_module", SCRIPT)
audit = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = audit
SPEC.loader.exec_module(audit)


class FakeDex:
    def __init__(self, data):
        self.data = memoryview(data)

    def bounds(self, offset, size):
        if offset < 0 or size < 0 or offset + size > len(self.data):
            raise audit.DexError("OUT_OF_BOUNDS")


class ChromasyncModuleAuditTests(unittest.TestCase):
    def test_entry_descriptor_from_dotted_name(self):
        self.assertEqual(
            audit.entry_descriptor("app.mywave.injector.MainHook"),
            "Lapp/mywave/injector/MainHook;",
        )

    def test_entry_descriptor_preserves_descriptor(self):
        self.assertEqual(
            audit.entry_descriptor("Lapp/mywave/injector/MainHook;"),
            "Lapp/mywave/injector/MainHook;",
        )

    def test_method_families(self):
        self.assertEqual(
            audit.method_family(("Lio/github/libxposed/api/XposedInterface;", "hook", "()V")),
            "xposed",
        )
        self.assertEqual(
            audit.method_family(("Landroidx/media3/exoplayer/source/MediaSource;", "createPeriod", "()V")),
            "audio",
        )
        self.assertEqual(
            audit.method_family(("Ljava/lang/reflect/Method;", "invoke", "()V")),
            "reflection",
        )
        self.assertEqual(
            audit.method_family(("Lokhttp3/OkHttpClient;", "newCall", "()V")),
            "network",
        )

    def test_url_is_reduced_to_hostname(self):
        self.assertEqual(
            audit.safe_string("https://updates.example.test/private/path?token=abc"),
            "https://updates.example.test/[path-redacted]",
        )

    def test_secret_like_strings_are_redacted(self):
        self.assertEqual(
            audit.safe_string("Authorization: Bearer abc123"),
            "<redacted-secret-like-string>",
        )

    def test_domain_extraction_discards_paths(self):
        self.assertEqual(
            audit.domains_from_strings([
                "https://cdn.example.test/audio/file.mp3?sig=secret",
                "https://updates.example.test/v1/module",
                "not a url",
            ]),
            ["cdn.example.test", "updates.example.test"],
        )

    def test_uleb128_reader(self):
        # 624485 encoded as E5 8E 26.
        self.assertEqual(audit.read_uleb(FakeDex(bytes([0xE5, 0x8E, 0x26])), 0), (624485, 3))

    def test_uleb128_rejects_truncated_input(self):
        with self.assertRaises(audit.DexError):
            audit.read_uleb(FakeDex(bytes([0x80])), 0)

    def test_lsparanoid_string_round_trip(self):
        seed = 0x12345678
        original = "app.mywave.injector.MainHook"
        mask64 = (1 << 64) - 1
        state = audit.lsparanoid_seed(seed)
        state = audit.lsparanoid_next(state)
        mask = state & 0xffff00000000
        state = audit.lsparanoid_next(state)
        mask |= (state & 0xffff00000000) << 16
        string_id = (seed | mask) & mask64
        state = audit.lsparanoid_next(state)
        encoded = [chr(((state >> 32) & 0xffff) ^ len(original))]
        for char in original:
            state = audit.lsparanoid_next(state)
            encoded.append(chr(((state >> 32) & 0xffff) ^ ord(char)))
        chunks = ["".join(encoded)]
        self.assertEqual(audit.lsparanoid_decode(string_id, chunks), original)

    def test_deobfuscated_url_redacts_path(self):
        self.assertEqual(
            audit.safe_deobfuscated_string("https://cdn.example.test/audio/private.mp3"),
            "https://cdn.example.test/[path-redacted]",
        )

    def test_hypothesis_rejects_unknown_status(self):
        with self.assertRaises(ValueError):
            audit.hypothesis("MAYBE", "point", "evidence", "next")


if __name__ == "__main__":
    unittest.main()
