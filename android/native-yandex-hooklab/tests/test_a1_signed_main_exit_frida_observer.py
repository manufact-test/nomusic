"""Privacy-safe allowlist tests for the passive publisher-signed runtime observer."""
import importlib.util
import pathlib
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "ci"))
sys.path.insert(0, str(ROOT.parents[1] / "tools" / "android-native-gate1"))
spec = importlib.util.spec_from_file_location(
    "a1_signed_main_exit_frida_observer",
    ROOT / "ci" / "a1_signed_main_exit_frida_observer.py")
module = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = module
spec.loader.exec_module(module)


class SafeEventTests(unittest.TestCase):
    def test_constructor_mode_only_small_integer(self):
        self.assertEqual(module.safe_event({"type": "xx0_ctor", "mode": 2}),
                         {"type": "xx0_ctor", "mode": 2})
        self.assertEqual(module.safe_event({"type": "xx0_ctor", "mode": 99}),
                         {"type": "xx0_ctor", "mode": "UNKNOWN"})
        invalid = module.safe_event({
            "type": "xx0_ctor", "mode": "private package or text"})
        self.assertEqual(invalid, {"type": "xx0_ctor", "mode": "UNKNOWN"})
        self.assertNotIn("private package", repr(invalid))

    def test_prefix_boolean_does_not_export_operands(self):
        item = module.safe_event({
            "type": "prefix_guard", "mode": 2, "result": False,
            "value": "ru.yandex.music", "prefix": "private"
        })
        self.assertEqual(item, {
            "type": "prefix_guard", "mode": 2, "result": False
        })
        self.assertNotIn("ru.yandex.music", repr(item))
        self.assertNotIn("private", repr(item))

    def test_running_process_snapshot_is_bounded_and_aggregate_only(self):
        item = module.safe_event({
            "type": "running_processes", "mode": 2, "total": 3,
            "self_pid_present": True, "package_prefix_matches": 1,
            "process_names": ["private"]
        })
        self.assertEqual(item, {
            "type": "running_processes", "mode": 2, "total": 3,
            "package_prefix_matches": 1, "self_pid_present": True
        })
        self.assertNotIn("private", repr(item))
        self.assertIsNone(module.safe_event({
            "type": "running_processes", "mode": 2, "total": 3,
            "self_pid_present": True, "package_prefix_matches": -1
        }))

    def test_exit_event_is_status_and_mode_only(self):
        item = module.safe_event({
            "type": "system_exit", "status": 0, "mode": 2,
            "stack": "private stack", "package": "ru.yandex.music"
        })
        self.assertEqual(item, {
            "type": "system_exit", "status": 0, "mode": 2
        })
        self.assertNotIn("private", repr(item))
        self.assertNotIn("ru.yandex.music", repr(item))

    def test_kill_event_rejects_non_boolean_self_marker(self):
        self.assertIsNone(module.safe_event({
            "type": "kill_process", "mode": 2, "self_pid": "1234"
        }))
        self.assertEqual(module.safe_event({
            "type": "kill_process", "mode": 2, "self_pid": True
        }), {"type": "kill_process", "mode": 2, "self_pid": True})

    def test_script_startup_state_is_explicit_and_bounded(self):
        self.assertEqual(module.safe_event({
            "type": "observer_script_loaded", "java_bridge_defined": True,
            "java_available": False, "java_perform_now_available": True,
            "pointer_size": 4, "libart_loaded": True
        }), {"type": "observer_script_loaded", "java_bridge_defined": True,
             "java_available": False, "java_perform_now_available": True,
             "pointer_size": 4, "libart_loaded": True})
        self.assertEqual(module.safe_event({
            "type": "observer_error", "category": "JAVA_CLASS_NOT_FOUND"
        }), {"type": "observer_error", "category": "JAVA_CLASS_NOT_FOUND"})
        self.assertEqual(module.safe_event({
            "type": "observer_error", "category": "JS_TYPE_ERROR"
        }), {"type": "observer_error", "category": "JS_TYPE_ERROR"})
        self.assertEqual(module.safe_event({
            "type": "java_perform_invocation", "mode": "NOW"
        }), {"type": "java_perform_invocation", "mode": "NOW"})
        self.assertEqual(module.safe_event({
            "type": "observer_error", "category": "JS_NOT_CALLABLE", "line": 42
        }), {"type": "observer_error", "category": "JS_NOT_CALLABLE", "line": 42})
        self.assertIsNone(module.safe_event({
            "type": "observer_error", "category": "private exception text"
        }))

    def test_unknown_events_are_dropped(self):
        self.assertIsNone(module.safe_event({
            "type": "arbitrary_log", "message": "secret"
        }))
        self.assertIsNone(module.safe_event("secret"))

    def test_hook_allowlist_drops_unexpected_names(self):
        item = module.safe_event({
            "type": "observer_ready",
            "hooks": ["XX0:OK", "PREFIX:OK", "SECRET:VALUE"]
        })
        self.assertEqual(item, {
            "type": "observer_ready", "hooks": ["XX0:OK", "PREFIX:OK"]
        })


if __name__ == "__main__":
    unittest.main()
