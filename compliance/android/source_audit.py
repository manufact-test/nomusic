#!/usr/bin/env python3
"""Read-only Android source inventory and public export hygiene check.

This is NOT a legal determination or an automatic GPL source release.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
# Production module, shared hook sources, packaging dependencies, release workflows.
WATCH = (
    "android/native-yandex-hooklab/exit-callsite-witness-module/",
    "android/native-yandex-hooklab/app/src/",
    "android/native-yandex-hooklab/app/build.gradle.kts",
    "android/native-yandex-hooklab/authorized-integration/src/",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_resigned_native_arm13.py",
    "android/native-yandex-hooklab/clone_lspatch_loader_zero.py",
    "android/native-yandex-hooklab/ci/a1_463_own_dex_additive.py",
    "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py",
    ".github/workflows/android-a1-",
)
TEXT_SUFFIXES = {".md", ".txt", ".json", ".java", ".kt", ".kts", ".xml",
                 ".py", ".sh", ".gradle", ".properties", ".yml", ".yaml",
                 ".toml", ".c", ".h", ".patch", ".diff", ".license", ".list", ".prop"}
IDENTITY_PATTERN = re.compile(r"(?:manufactory|manufact[\s._/-]*test|\bmanufact\b|мануфакт)", re.IGNORECASE)
# All public-facing files must be portable and must not identify a local Git
# user, personal home account, or a development commit in the old repository.
LOCAL_USER_PATH = re.compile(r"(?i)(?:[A-Z]:\\(?:Users|Documents and Settings)\\[^\\/\s]+|/(?:users|home)/[a-z0-9._-]+/)")
OLD_PROJECT_COMMIT = re.compile(r"912db04859785b414d94b40e32ced8d468d28e3a")
EMAIL_ADDRESS = re.compile(r"\b[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}\b", re.IGNORECASE)



def tracked(path: str) -> bool:
    return any(path.startswith(prefix) if prefix.endswith(("/", "-"))
               else path == prefix for prefix in WATCH)


def git(args: list[str]) -> bytes:
    return subprocess.check_output(["git", "-C", str(ROOT), *args])


def collect() -> list[dict[str, str]]:
    paths = (name.decode("utf-8") for name in git(["ls-files", "-z"]).split(b"\0") if name)
    records = []
    for name in sorted(p for p in paths if tracked(p)):
        target = ROOT / name
        if not target.is_file() or target.is_symlink():
            raise ValueError(f"WATCHED_SOURCE_UNAVAILABLE:{name}")
        records.append({"path": name, "sha256": hashlib.sha256(target.read_bytes()).hexdigest()})
    if not records:
        raise ValueError("NO_ANDROID_SOURCES_FOUND")
    return records


def report() -> dict:
    entries = collect()
    blob = json.dumps(entries, sort_keys=True, separators=(",", ":")).encode("utf-8")
    return {
        "schema": 1,
        "type": "PRIVATE_REVIEW_REPORT_NOT_FOR_EXPORT",
        "source_commit": git(["rev-parse", "HEAD"]).decode().strip(),
        "source_fingerprint_sha256": hashlib.sha256(blob).hexdigest(),
        "watched_file_count": len(entries),
        "files": entries,
        "review_status": "REVIEW_REQUIRED",
        "public_export_ready": False,
        "note": "The public export must be complete, license-reviewed and approved per binary release.",
    }


def check_export(directory: Path) -> list[str]:
    failures = []
    if not directory.is_dir():
        return ["EXPORT_DIRECTORY_NOT_FOUND"]
    files = sorted(p for p in directory.rglob("*") if p.is_file() or p.is_symlink())
    if not files:
        return ["EXPORT_DIRECTORY_EMPTY"]
    for path in files:
        rel = path.relative_to(directory)
        if path.is_symlink() or any(part in (".git", ".github", "__pycache__") for part in rel.parts):
            failures.append(f"FORBIDDEN_PATH:{rel}")
            continue
        if path.suffix.lower() not in TEXT_SUFFIXES and path.name.lower() not in ("license", "copying", "notice", "makefile"):
            failures.append(f"UNKNOWN_OR_BINARY_TYPE:{rel}")
            continue
        if path.stat().st_size > 2_000_000:
            failures.append(f"OVERSIZED_EXPORT_FILE:{rel}")
            continue
        try:
            content = path.read_text(encoding="utf-8").lower()
        except UnicodeError:
            failures.append(f"NON_UTF8_EXPORT:{rel}")
            continue
        if IDENTITY_PATTERN.search(content) or IDENTITY_PATTERN.search(rel.as_posix()):
            failures.append(f"COMPANY_IDENTITY_IN_EXPORT:{rel}")
        if LOCAL_USER_PATH.search(content):
            failures.append(f"LOCAL_HOME_PATH_IN_EXPORT:{rel}")
        if OLD_PROJECT_COMMIT.search(content):
            failures.append(f"OLD_DEVELOPMENT_SOURCE_COMMIT_IN_EXPORT:{rel}")

        if rel.parts and rel.parts[0] != "LICENSES":
            for address in EMAIL_ADDRESS.findall(content):
                if not (rel.as_posix() == "README.md"
                        and address == "celikom.music@proton.me"):
                    failures.append(f"UNAPPROVED_EMAIL_IN_EXPORT:{rel}")
        if "compliance/android" in content or "native-yandex-hooklab" in content:
            failures.append(f"INTERNAL_PROJECT_PATH_IN_EXPORT:{rel}")
        if re.search(r"(?i)(-----BEGIN [A-Z ]*PRIVATE KEY-----|gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,})", content):
            failures.append(f"SECRET_PATTERN_IN_EXPORT:{rel}")
    return failures



def release_gate(directory: Path) -> list[str]:
    """Fail closed: technical prerequisites only, never a legal opinion."""
    failures = check_export(directory)
    manifest_path = ROOT / "compliance/android/SOURCE_RELEASE_REVIEW.json"
    if not manifest_path.is_file():
        return failures + ["RELEASE_MANIFEST_MISSING"]
    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (ValueError, UnicodeError):
        return failures + ["RELEASE_MANIFEST_INVALID"]
    if manifest.get("release_gate") != "PASS":
        failures.append("RELEASE_NOT_APPROVED")
    if manifest.get("corresponding_source_complete") is not True:
        failures.append("CORRESPONDING_SOURCE_NOT_VERIFIED")
    if manifest.get("module_license_scope") not in ("INDEPENDENT_CONFIRMED", "COMBINED_SOURCE_INCLUDED"):
        failures.append("MODULE_LICENSE_SCOPE_UNRESOLVED")
    if manifest.get("source_version_alignment") != "VERIFIED":
        failures.append("SOURCE_BINARY_VERSION_MISMATCH")
    if manifest.get("upstream_full_source_delivered") is not True:
        failures.append("UPSTREAM_SOURCE_DELIVERY_NOT_VERIFIED")
    if manifest.get("required_build_install_materials_verified") is not True:
        failures.append("REQUIRED_BUILD_INSTALL_MATERIALS_NOT_VERIFIED")
    if not (directory / "THIRD_PARTY_NOTICES.md").is_file() or not (directory / "LICENSES/GPL-3.0.txt").is_file():
        failures.append("REQUIRED_LICENSE_NOTICES_MISSING")
    if manifest.get("module_license_scope") == "COMBINED_SOURCE_INCLUDED":
        source_dir = directory / "src"
        if not source_dir.is_dir() or not any(p.is_file() for p in source_dir.rglob("*")):
            failures.append("COMBINED_MODULE_SOURCE_FILES_MISSING")
    return failures


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path)
    parser.add_argument("--check-export", type=Path)
    parser.add_argument("--release-gate", type=Path)
    args = parser.parse_args()
    if args.release_gate is not None:
        failures = release_gate(args.release_gate)
        if failures:
            for failure in failures:
                print(failure, file=sys.stderr)
            return 3
        print("TECHNICAL_SOURCE_GATE_PASS_LEGAL_REVIEW_STILL_REQUIRED")
        return 0
    if args.check_export is not None:
        failures = check_export(args.check_export)
        for failure in failures:
            print(failure, file=sys.stderr)
        if failures:
            return 2
        print("EXPORT_HYGIENE_OK_LEGAL_SCOPE_NOT_VERIFIED")
        return 0
    data = report()
    payload = json.dumps(data, ensure_ascii=False, indent=2, sort_keys=True) + "\n"
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(payload, encoding="utf-8")
    else:
        sys.stdout.write(payload)
    print("SOURCE_DISCLOSURE_REVIEW_REQUIRED", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
