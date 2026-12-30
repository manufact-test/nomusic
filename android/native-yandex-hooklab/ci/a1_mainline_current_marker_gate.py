#!/usr/bin/env python3
"""Fail early on obsolete owner-diagnostic build-marker expectations.

Searches the *entire* tracked active A1 test tree. Historical documents,
examples and old beta source remain untouched. Only current tests that could
falsely reject the comprehensive read-only build are checked.
"""
from pathlib import Path
import json
import subprocess

OLD_MARKER = "MAINLINE_1_FILEINFO_CIPHER_" + "CORRELATED_SESSION_20261209"
NEW_MARKER = "MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210"
TEST_ROOTS = (
    "android/native-yandex-hooklab/ci/",
    "android/native-yandex-hooklab/tests/",
)


def is_current_test(path: str) -> bool:
    if path.startswith(TEST_ROOTS[0]):
        return Path(path).name.startswith("test_") and path.endswith(".py")
    if path.startswith(TEST_ROOTS[1]):
        return path.endswith((".java", ".py"))
    return False


def stale_tests(root: Path) -> list[str]:
    tracked = subprocess.run(
        ["git", "-C", str(root), "ls-files", "-z"],
        stdout=subprocess.PIPE, check=True,
    ).stdout
    offenders = []
    for raw in tracked.split(b"\0"):
        if not raw:
            continue
        path = raw.decode("utf-8")
        if not is_current_test(path):
            continue
        try:
            content = (root / path).read_text(encoding="utf-8")
        except (UnicodeError, OSError):
            continue
        if OLD_MARKER in content:
            offenders.append(path)
    return sorted(offenders)


def main():
    root = Path(__file__).resolve().parents[3]
    paths = stale_tests(root)
    print(json.dumps({
        "event": "A1_CURRENT_DIAGNOSTIC_MARKER_PREFLIGHT",
        "verdict": "CURRENT_TEST_MARKERS_OK" if not paths else "STALE_TEST_ASSERTIONS_FOUND",
        "stale_test_file_count": len(paths),
        "stale_test_paths": paths,
        "source_audio_modified": False,
    }, sort_keys=True))
    return 2 if paths else 0


if __name__ == "__main__":
    raise SystemExit(main())
