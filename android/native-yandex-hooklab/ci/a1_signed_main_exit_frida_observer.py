#!/usr/bin/env python3
"""Read-only Frida witness on the untouched publisher-signed Yandex original.

Runs only inside the disposable ARM64-hosted Android 13 Redroid CI guest.
All hooks are pass-through: original overload is invoked exactly once.
Only allowlisted mode integers, booleans and bounded counters are emitted.
No APK patch, signature/DRM/auth bypass, account access or binary artifact.
"""
from __future__ import annotations

import contextlib
import io
import json
import os
import socket
import sys
import tempfile
import threading
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
sys.path.insert(0, str(ROOT / "tools" / "android-native-gate1"))
sys.path.insert(0, str(HERE.parent))
import clone_native_splits_ephemeral as source
import native_arm13_signed_original_control as control
from clone_main_crash_buffer import classify_main_exit_status
from native_arm13_startup_observer import only_new_main_exit_info

PACKAGE = "ru.yandex.music"
MAIN = "ru.yandex.music.main.MainScreenActivity"
FRIDA_VERSION = "16.7.19"
ALLOWED_EVENTS = {
    "observer_script_loaded", "observer_java_unavailable",
    "java_perform_invocation", "java_perform_enter",
    "observer_error", "observer_ready",
    "xx0_ctor", "xx0_run_enter", "xx0_run_exit",
    "prefix_guard", "running_processes", "system_exit", "runtime_exit",
    "kill_process",
}
ALLOWED_HOOKS = {
    "XX0:OK", "XX0:UNAVAILABLE", "PREFIX:OK", "PREFIX:UNAVAILABLE",
    "RUNNING_PROCESSES:OK", "RUNNING_PROCESSES:UNAVAILABLE",
    "SYSTEM_EXIT:OK", "SYSTEM_EXIT:UNAVAILABLE",
    "PROCESS_KILL:OK", "PROCESS_KILL:UNAVAILABLE",
    "RUNTIME_EXIT:OK", "RUNTIME_EXIT:UNAVAILABLE",
}


def require_ci() -> None:
    if (os.getenv("GITHUB_ACTIONS") != "true"
            or os.uname().machine != "aarch64"
            or os.getenv("CELIKOM_FRIDA_PASSIVE_OBSERVER") != "1"):
        raise ValueError("PASSIVE_OBSERVER_CI_ONLY")
    control.check_guest_container()
    if control.adb(["shell", "getprop", "sys.boot_completed"]).strip() != "1":
        raise ValueError("ANDROID_GUEST_NOT_BOOTED")
    if control.adb(["shell", "getprop", "ro.build.version.sdk"]).strip() != "33":
        raise ValueError("ANDROID_13_REQUIRED")
    abis = set(control.adb(
        ["shell", "getprop", "ro.product.cpu.abilist"]).strip().split(","))
    if "arm64-v8a" not in abis or "x86" in abis or "x86_64" in abis:
        raise ValueError("NATIVE_ARM64_GUEST_REQUIRED")
    if control.adb(["shell", "pm", "path", PACKAGE], allow=True).strip():
        raise ValueError("GUEST_MUST_START_WITHOUT_YANDEX")


def safe_event(payload: object) -> dict | None:
    if not isinstance(payload, dict):
        return None
    kind = payload.get("type")
    if kind not in ALLOWED_EVENTS:
        return None
    result = {"type": kind}
    if kind == "observer_script_loaded":
        pointer_size = payload.get("pointer_size")
        if (type(payload.get("java_bridge_defined")) is not bool
                or type(payload.get("java_available")) is not bool
                or type(payload.get("java_perform_now_available")) is not bool
                or pointer_size not in (4, 8)
                or type(payload.get("libart_loaded")) is not bool):
            return None
        result["java_bridge_defined"] = payload["java_bridge_defined"]
        result["java_available"] = payload["java_available"]
        result["java_perform_now_available"] = payload["java_perform_now_available"]
        result["pointer_size"] = pointer_size
        result["libart_loaded"] = payload["libart_loaded"]
    elif kind == "java_perform_invocation":
        mode = payload.get("mode")
        if mode not in ("NOW", "ASYNC"):
            return None
        result["mode"] = mode
    elif kind == "observer_error":
        category = payload.get("category")
        if category not in {
            "JAVA_BRIDGE_MISSING", "JAVA_CLASS_NOT_FOUND",
            "JAVA_PERFORM_ERROR", "JS_TYPE_ERROR", "JS_NOT_CALLABLE",
            "JS_REFERENCE_ERROR", "JS_SYNTAX_ERROR", "FRIDA_SCRIPT_ERROR",
        }:
            return None
        result["category"] = category
        line = payload.get("line")
        if isinstance(line, int) and 1 <= line <= 2000:
            result["line"] = line
    elif kind == "observer_ready":
        hooks = payload.get("hooks")
        if not isinstance(hooks, list):
            return None
        result["hooks"] = [x for x in hooks if x in ALLOWED_HOOKS][:12]
    elif kind in ("xx0_ctor", "xx0_run_enter", "xx0_run_exit"):
        mode = payload.get("mode")
        if type(mode) is not int or mode not in range(-1, 8):
            mode = "UNKNOWN"
        result["mode"] = mode
    elif kind == "prefix_guard":
        mode = payload.get("mode")
        if type(mode) is not int or mode not in range(-1, 8):
            mode = "UNKNOWN"
        if type(payload.get("result")) is not bool:
            return None
        result.update(mode=mode, result=payload["result"])
    elif kind == "running_processes":
        mode = payload.get("mode")
        if type(mode) is not int or mode not in range(-1, 8):
            mode = "UNKNOWN"
        total = payload.get("total")
        matches = payload.get("package_prefix_matches")
        self_present = payload.get("self_pid_present")
        if (type(total) is not int or not 0 <= total <= 10000
                or type(matches) is not int or not 0 <= matches <= 10000
                or type(self_present) is not bool):
            return None
        result.update(mode=mode, total=total,
                      package_prefix_matches=matches,
                      self_pid_present=self_present)
    elif kind in ("system_exit", "runtime_exit"):
        status = payload.get("status")
        mode = payload.get("mode")
        if type(status) is not int or not -1 <= status <= 255:
            return None
        if type(mode) is not int or mode not in range(-1, 8):
            mode = "UNKNOWN"
        result.update(status=status, mode=mode)
    elif kind == "kill_process":
        mode = payload.get("mode")
        if type(mode) is not int or mode not in range(-1, 8):
            mode = "UNKNOWN"
        if type(payload.get("self_pid")) is not bool:
            return None
        result.update(mode=mode, self_pid=payload["self_pid"])
    return result


def wait_for_frida(port: int = 27042, timeout: float = 12.0) -> None:
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            with socket.create_connection(("127.0.0.1", port), timeout=0.5):
                return
        except OSError:
            time.sleep(0.2)
    raise ValueError("FRIDA_SERVER_NOT_REACHABLE")


def main() -> dict:
    require_ci()
    wait_for_frida()
    with tempfile.TemporaryDirectory(prefix="celikom-a1-signed-frida-") as tmp:
        folder = Path(tmp)
        archive = folder / "publisher-original.xapk"
        size, digest = source.gpr.download(archive)
        if size != 60433885 or digest != source.ARCHIVE_SHA:
            raise ValueError("PINNED_PUBLISHER_ARCHIVE_DRIFT")
        splits = source.gpr.split_apks(archive, folder)
        if len(splits) != 5:
            raise ValueError("PUBLISHER_SPLIT_COUNT_CHANGED")
        with contextlib.redirect_stdout(io.StringIO()):
            source.gpr.inspect_publisher(splits)
        installed = control.adb(
            ["install-multiple", *[str(p) for p in splits]],
            timeout=210, allow=True)
        if installed != "Success":
            raise ValueError("PUBLISHER_ORIGINAL_INSTALL_FAILED")
        paths = control.adb(["shell", "pm", "path", PACKAGE])
        if sum(x.startswith("package:") for x in paths.splitlines()) != 5:
            raise ValueError("PUBLISHER_ORIGINAL_FIVE_SPLITS_NOT_PRESENT")

        before = control.adb(
            ["shell", "dumpsys", "activity", "exit-info", PACKAGE],
            timeout=40, allow=True)
        control.adb(["shell", "logcat", "-b", "all", "-c"], allow=True)

        import frida
        manager = frida.get_device_manager()
        device = manager.add_remote_device("127.0.0.1:27042")
        # Validate the Frida RPC handshake before attaching to MAIN.
        device.enumerate_processes()
        events: list[dict] = []
        lock = threading.Lock()

        def on_message(message, _data):
            if message.get("type") == "send":
                item = safe_event(message.get("payload"))
            elif message.get("type") == "error":
                description = str(message.get("description", "")).lower()
                if "java is not defined" in description:
                    category = "JAVA_BRIDGE_MISSING"
                elif "classnotfound" in description or "class not found" in description:
                    category = "JAVA_CLASS_NOT_FOUND"
                elif "not a function" in description:
                    category = "JS_NOT_CALLABLE"
                elif "typeerror" in description:
                    category = "JS_TYPE_ERROR"
                elif "referenceerror" in description:
                    category = "JS_REFERENCE_ERROR"
                elif "syntaxerror" in description:
                    category = "JS_SYNTAX_ERROR"
                elif "perform" in description:
                    category = "JAVA_PERFORM_ERROR"
                else:
                    category = "FRIDA_SCRIPT_ERROR"
                line_number = message.get("lineNumber")
                item = safe_event({"type": "observer_error", "category": category,
                                   "line": line_number})
            else:
                item = None
            if item is not None:
                with lock:
                    if len(events) < 160:
                        events.append(item)
            # Never persist Frida error text, stack traces or arbitrary script text.

        # Launch through Android first, then attach to the actual resumed
        # MAIN process. Frida-spawned package stubs may not yet host ART.
        control.adb(["shell", "am", "start", "--user", "0", "-n",
                     PACKAGE + "/" + MAIN], timeout=45, allow=True)
        pid_text = ""
        deadline = time.monotonic() + 12
        while time.monotonic() < deadline:
            pid_text = control.adb(["shell", "pidof", PACKAGE], allow=True).strip()
            if pid_text and all(x.isdigit() for x in pid_text.split()):
                break
            time.sleep(0.1)
        if not pid_text:
            raise ValueError("PUBLISHER_MAIN_PID_NOT_FOUND")
        pid = int(pid_text.split()[0])
        js_path = HERE / "a1_signed_main_exit_frida_observer.js"
        frida_server_arch_used = "arm64"
        session = device.attach(pid)
        script = session.create_script(js_path.read_text(encoding="utf-8"))
        script.on("message", on_message)
        script.load()

        def wait_observer_ready(seconds: float = 18) -> bool:
            deadline = time.monotonic() + seconds
            while time.monotonic() < deadline:
                with lock:
                    if any(x["type"] == "observer_ready" for x in events):
                        return True
                time.sleep(0.1)
            return False

        first_ready = wait_observer_ready()
        with lock:
            initial_probe = next(
                (x for x in events if x["type"] == "observer_script_loaded"), None)
        # A 64-bit Frida server can report Java.available for a 32-bit target
        # yet fail to execute Java.perform. Retry every non-ready 32-bit target
        # with the matching ARM32 server.
        if (not first_ready and initial_probe
                and initial_probe.get("pointer_size") == 4):
            try:
                script.unload()
            except Exception:
                pass
            try:
                session.detach()
            except Exception:
                pass
            wait_for_frida(27043)
            device = manager.add_remote_device("127.0.0.1:27043")
            # ARM32 server cannot enumerate the guest's 64-bit system
            # processes; attach directly to the already identified 32-bit app.
            with lock:
                events.clear()
            session = device.attach(pid)
            script = session.create_script(js_path.read_text(encoding="utf-8"))
            script.on("message", on_message)
            script.load()
            frida_server_arch_used = "arm32"
            wait_observer_ready()

        time.sleep(24)

        pid_text = control.adb(["shell", "pidof", PACKAGE], allow=True).strip()
        main_alive = bool(pid_text) and all(x.isdigit() for x in pid_text.split())
        activity = control.adb(
            ["shell", "dumpsys", "activity", "activities"],
            timeout=35, allow=True)
        resumed = any(PACKAGE + "/" in line and
                      ("mResumedActivity" in line or "topResumedActivity" in line)
                      for line in activity.splitlines())
        after = control.adb(
            ["shell", "dumpsys", "activity", "exit-info", PACKAGE],
            timeout=40, allow=True)
        filtered, fresh = only_new_main_exit_info(before, after)
        safe_exit = classify_main_exit_status(filtered)

        with lock:
            captured = list(events)
        try:
            script.unload()
        except Exception:
            pass
        try:
            session.detach()
        except Exception:
            pass
        modes = [x["mode"] for x in captured
                 if x["type"] == "xx0_ctor"]
        runs = [x["mode"] for x in captured
                if x["type"] == "xx0_run_enter"]
        result = {
            "verdict": "SIGNED_ORIGINAL_PASSIVE_EXIT_OBSERVER_COMPLETE",
            "publisher_signed_original_verified": True,
            "original_five_splits_installed": 5,
            "main_alive_after_24s": main_alive,
            "main_activity_resumed": resumed,
            "fresh_main_exit": fresh,
            "main_exit_classification": safe_exit,
            "xx0_constructor_modes": modes[:40],
            "xx0_run_modes": runs[:40],
            "bounded_runtime_events": captured,
            "frida_version": FRIDA_VERSION,
            "frida_server_arch_used": frida_server_arch_used,
            "initial_runtime_probe": initial_probe,
            "publisher_app_binary_modified": False,
            "signature_drm_auth_bypassed": False,
            "return_values_changed": False,
            "owner_device_touched": False,
            "apk_or_vendor_binary_uploaded": False,
            "raw_strings_pids_stacks_or_logs_exposed": False,
        }
        return result


if __name__ == "__main__":
    try:
        print(json.dumps(main(), sort_keys=True))
    except (ValueError, OSError, RuntimeError, TimeoutError) as error:
        allowed = {
            "PASSIVE_OBSERVER_CI_ONLY", "ANDROID_GUEST_NOT_BOOTED",
            "ANDROID_13_REQUIRED", "NATIVE_ARM64_GUEST_REQUIRED",
            "GUEST_MUST_START_WITHOUT_YANDEX",
            "FRIDA_SERVER_NOT_REACHABLE", "PINNED_PUBLISHER_ARCHIVE_DRIFT",
            "PUBLISHER_SPLIT_COUNT_CHANGED", "PUBLISHER_ORIGINAL_INSTALL_FAILED",
            "PUBLISHER_ORIGINAL_FIVE_SPLITS_NOT_PRESENT",
            "PUBLISHER_MAIN_PID_NOT_FOUND",
        }
        reason = str(error)
        print(json.dumps({
            "verdict": "SIGNED_ORIGINAL_PASSIVE_EXIT_OBSERVER_BLOCKED",
            "reason": reason if reason in allowed else "UNKNOWN_PRIVATE_OBSERVER_ERROR",
            "publisher_app_binary_modified": False,
            "signature_drm_auth_bypassed": False,
            "owner_device_touched": False,
            "apk_or_vendor_binary_uploaded": False,
        }, sort_keys=True))
        sys.exit(2)
