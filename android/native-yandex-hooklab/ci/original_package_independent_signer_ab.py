#!/usr/bin/env python3
"""CI-only #170 Android ARM13 package-namespace vs certificate A/B.

Test a lab-signed, unchanged-package five-split copy on a pristine Android13
container, then uninstall it and launch the original publisher-signed five
splits. This changes neither vendor DEX/resources/manifest/native bytes nor
Android signing/DRM/auth checks. No login, music, device or APK distribution.

A lab-signer PASS would show ONLY launcher startup compatibility for the
original package namespace. It would NOT prove publisher permissions,
Passport, playback, authorized hooks, DRM, update signing or product GO.
"""
from __future__ import annotations

import contextlib
import io
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile
import time
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import clone_native_splits_ephemeral as source
import clone_native_splits_arsclib_ephemeral as arsc
from native_arm13_signed_original_control import (
    adb, check_guest_container, pm_session_install, private_process,
)
from clone_native_arm13_redroid_gate import snapshot
from native_arm13_platform_contract import (
    classify_installed_permission_state,
    classify_public_system_denials,
)
from clone_main_crash_buffer import (
    EXIT_BLOCK, main_exit_pids, classify_main_crash_buffer,
    classify_main_exit_status,
)

ORIGINAL = source.SOURCE
CLONE = source.DEST
MAIN = "ru.yandex.music.main.MainScreenActivity"

def fail(reason: str) -> None:
    if not re.fullmatch(r"[A-Z][A-Z0-9_]{5,96}", reason):
        reason = "INDEPENDENT_SIGNER_AB_UNKNOWN_FAILURE"
    raise ValueError(reason)


def assert_disposable_guest() -> None:
    if (os.getenv("GITHUB_ACTIONS") != "true"
            or os.getenv("CELIKOM_170_INDEPENDENT_PACKAGE_AB") != "1"
            or os.uname().machine != "aarch64"):
        fail("INDEPENDENT_SIGNER_AB_PRIVATE_ARM_CI_ONLY")
    check_guest_container()
    if adb(["shell", "getprop", "sys.boot_completed"]).strip() != "1":
        fail("INDEPENDENT_SIGNER_AB_GUEST_NOT_READY")
    if adb(["shell", "getprop", "ro.build.version.sdk"]).strip() != "33":
        fail("INDEPENDENT_SIGNER_AB_NOT_ANDROID13")
    for package in (ORIGINAL, CLONE):
        if adb(["shell", "pm", "path", package], allow=True).strip():
            fail("INDEPENDENT_SIGNER_AB_GUEST_NOT_EMPTY")


def make_lab_key(work: Path) -> Path:
    key = work / "one-time-private-lab.jks"
    arsc.run([
        "keytool", "-genkeypair", "-storetype", "JKS",
        "-keystore", str(key), "-storepass", "ephemeral-private-170",
        "-keypass", "ephemeral-private-170", "-alias", "lab",
        "-keyalg", "RSA", "-keysize", "2048", "-validity", "1",
        "-dname", "CN=CELIKOM Disposable ARM13 Signing A-B, O=CELIKOM, C=XX",
    ], "INDEPENDENT_SIGNER_AB_KEY_GENERATION", 90)
    return key


def resign_without_publisher_payload_changes(
        apk: Path, work: Path, key: Path, number: int) -> tuple[Path, str]:
    aligned = work / ("lab-direct-only-" + str(number) + ".apk")
    expected = source.apkmeta(apk)
    if expected.get("name") != ORIGINAL or expected.get("versionCode") != "24026531":
        fail("INDEPENDENT_SIGNER_AB_ORIGINAL_PACKAGE_CHANGED")
    # No decoded ZIP, no reassembly, no zipalign. Exact original APK ZIP
    # layout is preserved as far as apksigner permits while changing the
    # independently owned signing block/certificate. Source Stamp records
    # the original publisher certificate and MUST NOT be forged or retained.
    shutil.copyfile(apk, aligned)
    arsc.run([source.sdk_tool("apksigner"), "sign",
              "--ks", str(key), "--ks-pass", "pass:ephemeral-private-170",
              "--ks-key-alias", "lab", "--key-pass", "pass:ephemeral-private-170",
              "--min-sdk-version", "28", "--v4-signing-enabled", "false",
              str(aligned)], "INDEPENDENT_SIGNER_AB_SIGN", 90)
    verified = arsc.run([source.sdk_tool("apksigner"), "verify", "--print-certs",
                         str(aligned)], "INDEPENDENT_SIGNER_AB_VERIFY", 90)
    hashes = [
        re.sub(r"[^a-f0-9]", "", x.lower())
        for x in re.findall(
            r"certificate SHA-256 digest:\s*([0-9a-fA-F:]+)", verified)
    ]
    if len(hashes) != 1 or len(hashes[0]) != 64:
        fail("INDEPENDENT_SIGNER_AB_SIGNER_UNVERIFIED")
    if hashes[0] == source.RUSTORE_SHA256_CERT:
        fail("INDEPENDENT_SIGNER_AB_MUST_NOT_IMPERSONATE_PUBLISHER")
    if source.apkmeta(aligned) != expected:
        fail("INDEPENDENT_SIGNER_AB_MANIFEST_METADATA_DRIFT")
    if source.native_payload_hashes(aligned) != source.native_payload_hashes(apk):
        fail("INDEPENDENT_SIGNER_AB_DEX_NATIVE_PAYLOAD_DRIFT")
    try:
        with zipfile.ZipFile(apk) as original, zipfile.ZipFile(aligned) as lab:
            original_names=set(original.namelist())
            lab_names=set(lab.namelist())
            for name in ("AndroidManifest.xml", "resources.arsc"):
                # Some configuration splits have no resources.
                if (name in original_names) != (name in lab_names):
                    fail("INDEPENDENT_SIGNER_AB_RESOURCE_ENTRY_SET_DRIFT")
                if name in original_names and original.read(name)!=lab.read(name):
                    fail("INDEPENDENT_SIGNER_AB_PACKAGE_RESOURCE_DRIFT")
            old_bytes={name:original.read(name) for name in original_names
                       if not name.startswith("META-INF/")}
            lab_bytes={name:lab.read(name) for name in lab_names
                       if not name.startswith("META-INF/")}
            removed=set(old_bytes)-set(lab_bytes)
            # apksigner must remove a publisher Source Stamp when resigning
            # with a different certificate. This is the ONLY permitted
            # non-signature member change, with no arbitrary payload edits.
            if removed not in (set(), {"stamp-cert-sha256"}):
                fail("INDEPENDENT_SIGNER_AB_UNEXPECTED_REMOVED_PAYLOAD")
            if set(lab_bytes)-set(old_bytes):
                fail("INDEPENDENT_SIGNER_AB_UNEXPECTED_ADDED_PAYLOAD")
            if any(lab_bytes[name]!=old_bytes[name]
                   for name in set(old_bytes)&set(lab_bytes)):
                fail("INDEPENDENT_SIGNER_AB_NON_SIGNING_PAYLOAD_CHANGED")
    except (OSError, zipfile.BadZipFile):
        fail("INDEPENDENT_SIGNER_AB_PACKAGE_PARITY_UNAVAILABLE")
    return aligned, hashes[0]



def classify_fresh_main_termination(
        old_exit_info: str, new_exit_info: str,
        crash_buffer: str, main_buffer: str) -> dict:
    """Safe read-only A/B evidence for precisely this launch, not stale exits.

    Only enums/booleans are returned. The raw dumpsys and logcat buffers
    never leave the disposable Android guest. This cannot identify the
    vendor call site or establish signature-check causation.
    """
    prior_pids = main_exit_pids(old_exit_info, ORIGINAL)
    blocks = EXIT_BLOCK.split(new_exit_info[:250000])
    if len(blocks) == 1:
        blocks = new_exit_info[:250000].splitlines()
    fresh = []
    for block in blocks[:100]:
        process = re.search(
            r"\b(?:processName|process|process name)\s*[=:]\s*"
            r"([A-Za-z0-9_.:]+)", block, re.I)
        pid = re.search(r"\bpid\s*[=:]\s*(\d{1,8})\b", block, re.I)
        if process is None or process.group(1) != ORIGINAL or pid is None:
            continue
        if int(pid.group(1)) not in prior_pids:
            fresh.append(block)
    filtered = "\n".join(fresh)
    status = classify_main_exit_status(filtered, ORIGINAL)
    crash = classify_main_crash_buffer(
        filtered, crash_buffer + "\n" + main_buffer, ORIGINAL)
    return {
        "new_main_exit_record_seen": status["exact_main_exit_record_seen"],
        "new_main_exit_reason": status["latest_main_exit_reason"],
        "new_main_exit_status": status["latest_main_exit_status"],
        "fresh_main_exit_records_bounded": status["main_exit_record_count_bounded"],
        "android_runtime_fatal_main_seen": crash["android_runtime_fatal_main_seen"],
        "main_crash_category": crash["fatal_category"],
        "native_main_signal": crash["native_main_signal"],
        "crash_main_pid_evidence_available": crash["crash_main_pid_evidence_available"],
        "crash_buffer_main_pid_lines_seen": crash["crash_buffer_main_pid_lines_seen"],
        "raw_logs_or_exit_text_exposed": False,
        "vendor_exit_callsite_or_causality_proven": False,
    }


def try_launch() -> dict:
    # Do not attribute a previous failed session's ApplicationExitInfo
    # to the launch currently being compared.
    previous_exit = adb(["shell", "dumpsys", "activity", "exit-info", ORIGINAL],
                        timeout=45, allow=True)
    adb(["shell", "logcat", "-b", "all", "-c"])
    output = adb(["shell", "am", "start", "--user", "0",
                  "-n", ORIGINAL + "/" + MAIN], timeout=60, allow=True)
    time.sleep(8)
    early = snapshot(ORIGINAL)
    time.sleep(68)
    late = snapshot(ORIGINAL)
    current_exit = adb(["shell", "dumpsys", "activity", "exit-info", ORIGINAL],
                       timeout=45, allow=True)
    crash_buffer = adb(["shell", "logcat", "-d", "-b", "crash",
                        "-v", "threadtime", "-t", "10000"],
                       timeout=45, allow=True)
    main_buffer = adb(["shell", "logcat", "-d", "-b", "main",
                       "-v", "threadtime", "-t", "12000"],
                      timeout=45, allow=True)
    termination = classify_fresh_main_termination(
        previous_exit, current_exit, crash_buffer, main_buffer)
    return {
        "bounded_main_termination": termination,
        "launch_intent_accepted": "Starting:" in output
            or "Warning: Activity not started" in output,
        "early_main_alive": early["main_alive"],
        "early_activity_resumed": early["activity_resumed"],
        "main_alive_after_75s": late["main_alive"],
        "activity_resumed_after_75s": late["activity_resumed"],
        "window_focus_after_75s": late["window_focus"],
    }


def run() -> dict:
    assert_disposable_guest()
    with tempfile.TemporaryDirectory(prefix="celikom-a1-package-name-ab-") as directory:
        work = Path(directory)
        archive = work / "pinned-original.xapk"
        size, digest = source.gpr.download(archive)
        if size != 60433885 or digest != source.ARCHIVE_SHA:
            fail("INDEPENDENT_SIGNER_AB_PINNED_VENDOR_INPUT_CHANGED")
        publisher_apks = source.gpr.split_apks(archive, work)
        if len(publisher_apks) != 5:
            fail("INDEPENDENT_SIGNER_AB_PUBLISHER_SPLIT_COUNT_INVALID")
        with contextlib.redirect_stdout(io.StringIO()):
            source.gpr.inspect_publisher(publisher_apks)
        key=make_lab_key(work)
        lab_apks=[]
        signer=None
        for i, original in enumerate(publisher_apks):
            lab, certificate=resign_without_publisher_payload_changes(
                original, work, key, i)
            if signer is not None and signer != certificate:
                fail("INDEPENDENT_SIGNER_AB_INCONSISTENT_SIGNER")
            signer=certificate
            lab_apks.append(lab)
        lab_result=pm_session_install(
            [str(x) for x in lab_apks], expected_package=ORIGINAL)
        lab_launch=None
        lab_permissions={"snapshot":"NOT_INSTALLED"}
        lab_os_denials={"system_buffer_available":False}
        if lab_result=="Success":
            if sum(x.startswith("package:") for x in
                    adb(["shell", "pm", "path", ORIGINAL]).splitlines()) != 5:
                fail("INDEPENDENT_SIGNER_AB_LAB_SPLITS_NOT_INSTALLED")
            lab_permissions=classify_installed_permission_state(
                adb(["shell","dumpsys","package",ORIGINAL],
                    timeout=45,allow=True),ORIGINAL)
            lab_launch=try_launch()
            lab_os_denials=classify_public_system_denials(
                adb(["shell","logcat","-d","-b","system",
                     "-v","threadtime","-t","12000"],timeout=45,allow=True),
                ORIGINAL)
            removal=private_process(
                ["docker", "exec", "celikom-native-arm-android13",
                 "pm", "uninstall", ORIGINAL], timeout=90)
            if removal.returncode or "Success" not in removal.stdout:
                fail("INDEPENDENT_SIGNER_AB_LAB_UNINSTALL_FAILED")
            if adb(["shell", "pm", "path", ORIGINAL], allow=True).strip():
                fail("INDEPENDENT_SIGNER_AB_LAB_PACKAGE_REMAINS")
        original_result=pm_session_install(
            [str(x) for x in publisher_apks], expected_package=ORIGINAL)
        if original_result!="Success":
            fail("INDEPENDENT_SIGNER_AB_SIGNED_CONTROL_INSTALL_FAILED")
        if sum(x.startswith("package:") for x in
                adb(["shell", "pm", "path", ORIGINAL]).splitlines()) != 5:
            fail("INDEPENDENT_SIGNER_AB_SIGNED_CONTROL_SPLITS_MISSING")
        control_permissions=classify_installed_permission_state(
            adb(["shell","dumpsys","package",ORIGINAL],
                timeout=45,allow=True),ORIGINAL)
        control=try_launch()
        if not (control["main_alive_after_75s"]
                and control["activity_resumed_after_75s"]):
            fail("INDEPENDENT_SIGNER_AB_SIGNED_CONTROL_NOT_LIVE")
        lab_ok=bool(lab_launch and lab_launch["main_alive_after_75s"]
                    and lab_launch["activity_resumed_after_75s"])
        return {
            "verdict": ("LAB_SIGNED_ORIGINAL_PACKAGE_MAIN_ALIVE_NOT_AUTH_AUDIO"
                        if lab_ok else
                        "LAB_SIGNED_ORIGINAL_PACKAGE_MAIN_NO_GO"),
            "lab_install_accepted": lab_result=="Success",
            "lab_install_failure_category": ("NONE" if lab_result=="Success"
                else lab_result[:92]),
            "same_package_namespace_preserved": True,
            "direct_sign_only_no_zip_repack_or_zipalign": True,
            "publisher_source_stamp_not_spoofed": True,
            "vendor_manifest_resources_dex_native_unchanged": True,
            "independent_lab_cert_distinct_from_publisher": True,
            "lab_launch": lab_launch,
            "lab_permission_snapshot": lab_permissions,
            "lab_public_os_denials": lab_os_denials,
            "publisher_signed_control": control,
            "publisher_permission_snapshot": control_permissions,
            "permission_snapshots_are_not_exit_causation": True,
            "no_signature_bypass": True,
            "publisher_signed_original_bytes_untouched": True,
            "no_owner_device": True,
            "no_login_or_music_test": True,
            "no_apk_export": True,
        }


if __name__=="__main__":
    try:
        print(json.dumps(run(), sort_keys=True))
    except Exception as exc:
        reason=str(exc)
        if not re.fullmatch(r"[A-Z][A-Z0-9_]{5,96}", reason):
            reason="INDEPENDENT_SIGNER_AB_RUN_FAILED"
        print(json.dumps({"result":reason,"no_apk_export":True,
                          "no_owner_device":True}))
        raise SystemExit(2)
