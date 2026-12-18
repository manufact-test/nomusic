#!/usr/bin/env python3
"""A1-414: read-only, privacy-limited active MediaSession capability probe.

Does NOT install, pause, seek, issue any MediaSession command or change app data.
Only runs 'adb shell dumpsys media_session'. Never persists the raw dump.
Does NOT establish FileInfo reentry, active original bytes or seamless switching.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys

DEFAULT_PACKAGE = "pro.celikom.yandex.nativeclonelab"
ALLOWED_PACKAGES = {DEFAULT_PACKAGE, "ru.yandex.music"}
MAX_RAW_BYTES = 2_000_000
# Android PlaybackState official action mask constants; no commands dispatched.
ACTION_BITS = {
    "STOP": 1, "PAUSE": 2, "PLAY": 4, "SEEK_TO": 256,
    "PLAY_FROM_MEDIA_ID": 1024, "PLAY_FROM_SEARCH": 2048,
    "PLAY_FROM_URI": 8192, "PREPARE": 16384,
    "PREPARE_FROM_MEDIA_ID": 32768, "PREPARE_FROM_SEARCH": 65536,
    "PREPARE_FROM_URI": 131072,
}


def parse_session_dump(raw: str, package: str = DEFAULT_PACKAGE) -> dict:
    if package not in ALLOWED_PACKAGES:
        raise ValueError("PACKAGE_NOT_ALLOWED")
    if len(raw.encode("utf-8")) > MAX_RAW_BYTES:
        raise ValueError("DUMP_LIMIT_EXCEEDED")
    sessions = []
    # Isolate each real MediaSessionRecord to avoid mixing another app's actions.
    for block in re.split(r"(?=MediaSessionRecord\{)", raw):
        if not block.startswith("MediaSessionRecord{"):
            continue
        owner = re.search(r"(?m)^\s*package=([a-zA-Z0-9._]+)\s*$", block)
        if not owner or owner.group(1) != package:
            continue
        state = re.search(r"state=PlaybackState\s*\{([^\r\n]*)", block)
        if not state:
            sessions.append({"playback_state_present": False, "action_bitmask": None,
                             "standard_actions": [], "custom_action_count": None})
            continue
        line = state.group(1)
        mask_match = re.search(r"\bactions=(\d+)\b", line)
        state_match = re.search(r"\bstate=(\d+)\b", line)
        mask = int(mask_match.group(1)) if mask_match else None
        if mask is not None and mask > 2**63 - 1:
            raise ValueError("INVALID_ACTION_MASK")
        empty = "custom actions=[]" in line
        visible = "custom actions=[" in line
        custom_count = (0 if empty else
                        len(re.findall(r"Action:mName=", line)) or None if visible else None)
        sessions.append({
            "playback_state_present": True,
            "state_code": int(state_match.group(1)) if state_match else None,
            "action_bitmask": mask,
            "standard_actions": sorted(k for k, bit in ACTION_BITS.items()
                                       if mask is not None and mask & bit),
            "custom_action_count": custom_count,
            "custom_action_presence": ("NONE" if empty else
                                        "YES_OR_UNPARSED" if visible else "NOT_REPORTED"),
        })
    return {
        "verdict": ("OBSERVATION_ONLY_NO_AUDIO_SWITCH_PROVEN" if sessions
                    else "TARGET_ACTIVE_SESSION_NOT_OBSERVED"),
        "target_package": package, "matching_session_count": len(sessions),
        "sessions": sessions, "no_media_commands_sent": True,
        "no_app_modifications": True, "current_fileinfo_refetch_proven": False,
        "gapless_audio_change_proven": False,
    }


def run_on_device(serial: str | None, package: str) -> dict:
    if serial is not None and not re.fullmatch(r"[A-Za-z0-9._:-]{1,128}", serial):
        raise ValueError("INVALID_DEVICE_SELECTOR")
    if package not in ALLOWED_PACKAGES:
        raise ValueError("PACKAGE_NOT_ALLOWED")
    argv = ["adb"] + (["-s", serial] if serial else []) + [
        "shell", "dumpsys", "media_session"]
    result = subprocess.run(argv, timeout=20, stdout=subprocess.PIPE,
                            stderr=subprocess.PIPE, check=False)
    if result.returncode != 0:
        raise RuntimeError("ADB_READ_FAILED")
    if len(result.stdout) > MAX_RAW_BYTES:
        raise RuntimeError("ADB_DUMP_LIMIT_EXCEEDED")
    return parse_session_dump(result.stdout.decode("utf-8", errors="replace"), package)


def main() -> int:
    parser = argparse.ArgumentParser(description="Read MediaSession capabilities without dispatch")
    parser.add_argument("--serial", default=None)
    parser.add_argument("--package", default=DEFAULT_PACKAGE, choices=sorted(ALLOWED_PACKAGES))
    args = parser.parse_args()
    try:
        report = run_on_device(args.serial, args.package)
    except (ValueError, RuntimeError, FileNotFoundError, subprocess.TimeoutExpired) as exc:
        print(json.dumps({
            "verdict": "READONLY_OBSERVATION_UNAVAILABLE",
            "reason": str(exc).split(":")[0],
            "no_media_commands_sent": True,
            "current_fileinfo_refetch_proven": False,
            "gapless_audio_change_proven": False,
        }, sort_keys=True))
        return 2
    print(json.dumps(report, sort_keys=True))
    return 0


if __name__ == "__main__":
    sys.exit(main())
