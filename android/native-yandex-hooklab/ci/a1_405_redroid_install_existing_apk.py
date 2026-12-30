#!/usr/bin/env python3
"""Install and launch the exact owner-signed A1-405 APK on a clean Redroid 13 guest.

This gate tests only Android 13 installation and foreground resume. The clean
guest has no owner's Yandex account, so it must never be reported as an
Account/Passport prompt PASS. It reads no account names, tokens, cookies,
passwords, notifications, or UI text.
"""
from __future__ import annotations

import argparse
import json
import os
import platform
import re
import shutil
import subprocess
import time
from pathlib import Path

BRANCH = "experiment/android-a1-405-combined-owner-honor50-20261214"
PACKAGE = "pro.celikom.yandex.nativeclonelab"
OWNER_SIGNER_SHA256 = "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
CONTAINER = "celikom-native-arm-android13"
MAIN_ACTION = "android.intent.action.MAIN"
LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"
GRANT_ACTIVITY_MARKERS = (
    "GrantCredentialsPermissionActivity",
    "com.android.server.accounts.GrantCredentialsPermissionActivity",
)
_COMPONENT_LINE = re.compile(
    r"^(?P<package>[A-Za-z_][A-Za-z0-9_]*(?:\.[A-Za-z_][A-Za-z0-9_]*)+)/"
    r"(?P<class>(?:\.[A-Za-z_$][A-Za-z0-9_.$]*|"
    r"[A-Za-z_$][A-Za-z0-9_.$]*\.[A-Za-z_$][A-Za-z0-9_.$]*))$"
)


class GateError(RuntimeError):
    pass


def parse_gate_report_line(line: str) -> dict:
    prefix = "A1_405_REDROID_OWNER_APK_GATE "
    if not line.startswith(prefix):
        raise GateError("REDROID_GATE_REPORT_INVALID")
    try:
        report = json.loads(line[len(prefix):])
    except (TypeError, ValueError) as exc:
        raise GateError("REDROID_GATE_REPORT_INVALID") from exc
    if not isinstance(report, dict):
        raise GateError("REDROID_GATE_REPORT_INVALID")
    return report


def resumed_activity_seen(activity_dump: str, package: str = PACKAGE) -> bool:
    for line in activity_dump.splitlines():
        if ("mResumedActivity" in line or "topResumedActivity" in line) and package in line:
            return True
    return False


def grant_activity_seen(activity_dump: str) -> bool:
    return any(marker in activity_dump for marker in GRANT_ACTIVITY_MARKERS)


def process_seen(process_dump: str, package: str = PACKAGE) -> bool:
    return package in process_dump


def package_manager_activity_args(command: str, package: str = PACKAGE) -> list[str]:
    if command not in ("query-activities", "resolve-activity"):
        raise ValueError("unsupported PackageManager activity command")
    return [
        "/system/bin/cmd",
        "package",
        command,
        "--components",
        "--user",
        "0",
        "-a",
        MAIN_ACTION,
        "-c",
        LAUNCHER_CATEGORY,
        "-p",
        package,
    ]


def parse_package_manager_components(
    output: str,
    no_result_marker: str,
    package: str = PACKAGE,
) -> list[str]:
    lines = [line.strip() for line in output.splitlines() if line.strip()]
    if not lines:
        raise GateError("PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID")
    if len(lines) == 1 and lines[0] == no_result_marker:
        return []

    components: list[str] = []
    for line in lines:
        match = _COMPONENT_LINE.fullmatch(line)
        if not match:
            raise GateError("PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID")
        if match.group("package") == package:
            components.append(line)
    return list(dict.fromkeys(components))


def resolve_launcher_component(
    query_output: str,
    resolve_output: str,
    package: str = PACKAGE,
) -> str | None:
    query_components = parse_package_manager_components(
        query_output,
        "No activities found",
        package,
    )
    resolved_components = parse_package_manager_components(
        resolve_output,
        "No activity found",
        package,
    )

    if not query_components and not resolved_components:
        return None
    if not query_components or len(resolved_components) != 1:
        raise GateError("PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID")

    component = resolved_components[0]
    if component not in query_components:
        raise GateError("PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID")
    return component


def _run(args: list[str], timeout: int = 60, stage: str = "HOST_COMMAND") -> str:
    try:
        result = subprocess.run(args, capture_output=True, text=True, check=False, timeout=timeout)
    except subprocess.TimeoutExpired as exc:
        raise GateError(f"{stage}_COMMAND_TIMEOUT") from exc
    if result.returncode != 0:
        # Keep host stderr/stdout private; report only a fixed stage and exit code.
        raise GateError(f"{stage}_COMMAND_FAILED_RC_{result.returncode}")
    return result.stdout


def _guest(stage: str, *args: str, timeout: int = 30) -> str:
    return _run(["docker", "exec", CONTAINER, *args], timeout=timeout, stage=stage)


def _verify_apk(apk: Path) -> dict:
    if not apk.is_file() or apk.is_symlink() or apk.stat().st_size <= 1_000_000:
        raise GateError("OWNER_APK_MISSING_OR_INVALID")
    runner_temp = Path(os.environ["RUNNER_TEMP"]).resolve()
    if not apk.resolve().is_relative_to(runner_temp):
        raise GateError("APK_PATH_OUTSIDE_RUNNER_TEMP")

    badging = _run(["aapt", "dump", "badging", str(apk)], timeout=60, stage="APK_BADGING")
    match = re.search(
        r"(?m)^package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'",
        badging,
    )
    if not match or match.group(1) != PACKAGE or not match.group(2).isdigit():
        raise GateError("PACKAGE_IDENTITY_MISMATCH")

    signature = _run(["apksigner", "verify", "--verbose", "--print-certs", str(apk)], timeout=90, stage="APK_SIGNATURE_VERIFY")
    cert = re.search(
        r"(?m)^Signer #1 certificate SHA-256 digest:\s*([0-9a-fA-F:]+)\s*$",
        signature,
    )
    if not cert:
        raise GateError("OWNER_SIGNER_NOT_READABLE")
    signer = cert.group(1).replace(":", "").lower()
    if signer != OWNER_SIGNER_SHA256:
        raise GateError("OWNER_SIGNER_MISMATCH")
    return {
        "package": PACKAGE,
        "version_code": match.group(2),
        "version_name": match.group(3),
        "owner_signer_verified": True,
        "owner_signer_sha256": signer,
        "apk_size_bytes": apk.stat().st_size,
    }


def _resolve_installed_launcher_component() -> str:
    query_output = _guest(
        "PACKAGE_MANAGER_QUERY_ACTIVITIES",
        *package_manager_activity_args("query-activities"),
        timeout=30,
    )
    resolve_output = _guest(
        "PACKAGE_MANAGER_RESOLVE_ACTIVITY",
        *package_manager_activity_args("resolve-activity"),
        timeout=30,
    )
    component = resolve_launcher_component(query_output, resolve_output)
    if component is None:
        raise GateError("PACKAGE_MANAGER_LAUNCHER_ACTIVITY_NOT_FOUND")
    return component


def start_resolved_activity(component: str) -> None:
    if not component.startswith(f"{PACKAGE}/"):
        raise GateError("PACKAGE_MANAGER_COMPONENT_PACKAGE_MISMATCH")
    launch_output = _guest(
        "APP_LAUNCH",
        "/system/bin/am",
        "start",
        "-W",
        "-n",
        component,
        timeout=60,
    )
    if not re.search(r"(?m)^Status:\s*ok\s*$", launch_output):
        raise GateError("APP_LAUNCH_NOT_CONFIRMED")


def run_gate(apk: Path) -> dict:
    if (
        os.getenv("GITHUB_ACTIONS") != "true"
        or os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"
        or os.getenv("GITHUB_REF_NAME") != BRANCH
        or platform.machine() != "aarch64"
    ):
        raise GateError("REDROID_GATE_ISOLATION")

    if shutil.which("docker") is None or shutil.which("aapt") is None or shutil.which("apksigner") is None:
        raise GateError("REDROID_GATE_TOOLS_MISSING")

    verified = _verify_apk(apk)
    guest_kernel = _guest("GUEST_KERNEL_QUERY", "uname", "-m")
    sdk = _guest("GUEST_API_QUERY", "getprop", "ro.build.version.sdk")
    abi = _guest("GUEST_ABI_QUERY", "getprop", "ro.product.cpu.abilist")
    if guest_kernel.strip() != "aarch64" or sdk.strip() != "33" or "arm64-v8a" not in abi:
        raise GateError("ANDROID13_NATIVE_ARM64_GUEST_MISMATCH")

    remote = "/data/local/tmp/celikom-a1-405-owner.apk"
    _run(["docker", "cp", str(apk), f"{CONTAINER}:{remote}"], timeout=90, stage="APK_COPY_TO_GUEST")
    install = _guest("APK_INSTALL", "/system/bin/pm", "install", "-r", remote, timeout=180)
    if "Success" not in install:
        raise GateError("OWNER_APK_INSTALL_FAILED")

    package_path = _guest("PACKAGE_PATH_QUERY", "/system/bin/pm", "path", PACKAGE)
    if not package_path.strip().startswith("package:"):
        raise GateError("CLONE_PACKAGE_PATH_MISSING")

    # The fresh Redroid guest has no owner account and no publisher app installed.
    publisher_packages = _guest("PUBLISHER_ABSENCE_QUERY", "/system/bin/pm", "list", "packages", "ru.yandex.music")
    if "package:ru.yandex.music" in publisher_packages:
        raise GateError("UNEXPECTED_PUBLISHER_APP_IN_CLEAN_GUEST")

    launch_component = _resolve_installed_launcher_component()
    verified["launch_component"] = launch_component
    start_resolved_activity(launch_component)

    resumed = False
    process = False
    grant_seen = False
    for _ in range(35):
        activity_dump = _guest("ACTIVITY_DUMP_INITIAL", "/system/bin/dumpsys", "activity", "activities", timeout=30)
        process_dump = _guest("PROCESS_DUMP_INITIAL", "/system/bin/ps", "-A", timeout=30)
        grant_seen = grant_seen or grant_activity_seen(activity_dump)
        resumed = resumed_activity_seen(activity_dump)
        process = process_seen(process_dump)
        if grant_seen or (resumed and process):
            break
        time.sleep(2)

    # Re-check after a short settling period; a transient splash is not a PASS.
    time.sleep(5)
    activity_dump = _guest("ACTIVITY_DUMP_SETTLE", "/system/bin/dumpsys", "activity", "activities", timeout=30)
    process_dump = _guest("PROCESS_DUMP_SETTLE", "/system/bin/ps", "-A", timeout=30)
    grant_seen = grant_seen or grant_activity_seen(activity_dump)
    resumed = resumed_activity_seen(activity_dump)
    process = process_seen(process_dump)

    if grant_seen:
        raise GateError("ACCOUNT_GRANT_ACTIVITY_SEEN_ON_CLEAN_GUEST")
    if not resumed or not process:
        raise GateError("CLONE_NOT_RESUMED_NOT_TESTED")

    return {
        **verified,
        "redroid_api_level": 33,
        "redroid_native_arm64": True,
        "owner_apk_installed": True,
        "clone_process_present": True,
        "clone_resumed_after_settle": True,
        "account_grant_activity_seen": False,
        "account_prompt_test_status": "NOT_TESTED_NO_OWNER_ACCOUNT_ON_CLEAN_REDROID",
        "owner_phone_touched": False,
        "product_release": False,
        "verdict": "REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED",
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", required=True, type=Path)
    args = parser.parse_args()
    try:
        report = run_gate(args.apk)
        print("A1_405_REDROID_OWNER_APK_GATE " + json.dumps(report, sort_keys=True), flush=True)
        return 0
    except (GateError, OSError, subprocess.TimeoutExpired) as exc:
        reason = str(exc) if isinstance(exc, GateError) else "REDROID_GATE_IO_FAILED"
        print("A1_405_REDROID_OWNER_APK_GATE " + json.dumps({
            "verdict": "NOT_TESTED_OR_FAILED",
            "reason": reason,
            "owner_phone_touched": False,
            "product_release": False,
            "account_prompt_test_status": "NOT_TESTED",
        }, sort_keys=True), flush=True)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
