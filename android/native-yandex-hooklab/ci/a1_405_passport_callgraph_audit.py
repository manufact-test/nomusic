#!/usr/bin/env python3
"""Privacy-safe static call-site inventory for the pinned Yandex Music XAPK.

Only API names, package/class names and enclosing method names are emitted.
No decompiled source, arguments, string constants, account identifiers,
credentials, tokens, cookies, or raw stack traces are emitted.
"""
from __future__ import annotations

import argparse
import json
import re
from collections import Counter
from pathlib import Path


API_NAMES = (
    "getAuthTokenByFeatures",
    "getAuthToken",
    "blockingGetAuthToken",
    "addAccountExplicitly",
    "addAccount",
    "confirmCredentials",
    "updateCredentials",
    "getAuthTokenLabel",
    "hasFeatures",
    "getAccountsByTypeAndFeatures",
    "getAccountsByTypeForPackage",
    "getAccountsByType",
    "getAccounts",
    "getAuthenticatorTypes",
    "peekAuthToken",
    "invalidateAuthToken",
    "getPassword",
    "setPassword",
    "removeAccountExplicitly",
    "removeAccount",
)
CALL_PATTERNS = {
    name: re.compile(r"\b" + re.escape(name) + r"\s*\(")
    for name in API_NAMES
}
PACKAGE_RE = re.compile(r"(?m)^\s*package\s+([A-Za-z0-9_$.]+)\s*;")
CLASS_RE = re.compile(
    r"\b(?:class|interface|enum|record)\s+([A-Za-z_$][A-Za-z0-9_$]*)"
)
METHOD_RE = re.compile(
    r"^\s*(?:(?:public|protected|private|static|final|synchronized|abstract|native|strictfp|default)\s+)*"
    r"[A-Za-z0-9_.$<>?, \[\]]+\s+([A-Za-z_$][A-Za-z0-9_$]*)\s*\([^;]*\)\s*(?:throws\b.*)?\s*\{?\s*$"
)


def _enclosing_method(lines: list[str], line_index: int) -> str:
    lower = max(-1, line_index - 100)
    for index in range(line_index, lower, -1):
        match = METHOD_RE.match(lines[index])
        if match:
            name = match.group(1)
            if name not in API_NAMES:
                return name
    return "UNKNOWN"


def _class_name(text: str, path: Path) -> str:
    match = CLASS_RE.search(text)
    if match:
        return match.group(1)
    return path.stem


def _package_group(package: str) -> str:
    if package == "ru.yandex" or package.startswith("ru.yandex."):
        return "RU_YANDEX"
    if package == "com.yandex" or package.startswith("com.yandex."):
        return "COM_YANDEX"
    return "OTHER"


def scan_source_tree(source_dir: Path, max_sites: int = 100, decompilation_status: str = "UNKNOWN", decompilation_failed_split_count: int = 0, decompilation_error_line_count: int = 0) -> dict:
    if not source_dir.is_dir():
        raise ValueError("PASSPORT_CALLGRAPH_SOURCE_DIR_MISSING")

    java_files = sorted(source_dir.rglob("*.java"))
    if not java_files:
        raise ValueError("PASSPORT_CALLGRAPH_NO_JAVA_OUTPUT")

    account_files = 0
    grant_files = 0
    iaccount_files = 0
    grant_refs = 0
    iaccount_refs = 0
    access_action_refs = 0
    sites: list[dict] = []
    counts: Counter[str] = Counter()
    package_groups: Counter[str] = Counter()

    for path in java_files:
        try:
            text = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue

        has_account_manager = (
            "AccountManager" in text or "android.accounts" in text
        )
        has_grant_activity = "GrantCredentialsPermissionActivity" in text
        has_iaccount_manager = "IAccountManager" in text
        if has_account_manager:
            account_files += 1
        if has_grant_activity:
            grant_files += 1
            grant_refs += text.count("GrantCredentialsPermissionActivity")
        if has_iaccount_manager:
            iaccount_files += 1
            iaccount_refs += text.count("IAccountManager")
        access_action_refs += text.count("android.accounts.action.")

        if not has_account_manager:
            continue

        package_match = PACKAGE_RE.search(text)
        package = package_match.group(1) if package_match else "UNKNOWN"
        class_name = _class_name(text, path)
        package_groups[_package_group(package)] += 1
        lines = text.splitlines()

        for line_index, line in enumerate(lines):
            for api, pattern in CALL_PATTERNS.items():
                if not pattern.search(line):
                    continue
                declaration = re.search(
                    r"^\s*(?:(?:public|protected|private|static|final|synchronized|abstract|native)\s+)+"
                    r".+\s+" + re.escape(api) + r"\s*\(",
                    line,
                )
                if declaration:
                    continue
                counts[api] += 1
                if len(sites) < max_sites:
                    sites.append({
                        "package": package,
                        "class": class_name,
                        "method": _enclosing_method(lines, line_index),
                        "api": api,
                        "package_group": _package_group(package),
                    })

    sites.sort(key=lambda item: (
        item["package_group"], item["package"], item["class"],
        item["method"], item["api"]
    ))
    total_sites = sum(counts.values())
    return {
        "scanner_version": 1,
        "decompilation_status": decompilation_status,
        "decompilation_failed_split_count": decompilation_failed_split_count,
        "decompilation_error_line_count": decompilation_error_line_count,
        "decompiled_java_file_count": len(java_files),
        "files_with_account_manager_reference": account_files,
        "files_with_grant_activity_reference": grant_files,
        "grant_activity_reference_count": grant_refs,
        "files_with_iaccount_manager_reference": iaccount_files,
        "iaccount_manager_reference_count": iaccount_refs,
        "account_access_action_reference_count": access_action_refs,
        "account_manager_reference_package_groups": dict(sorted(package_groups.items())),
        "account_manager_api_callsite_count": total_sites,
        "api_callsite_counts": dict(sorted(counts.items())),
        "call_sites": sites,
        "call_sites_truncated": total_sites > len(sites),
        "source_code_emitted": False,
        "credential_values_emitted": False,
        "runtime_prompt_observed": False,
        "evidence_class": "STATIC_DECOMPILED_CALLSITE_INVENTORY_ONLY",
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-dir", required=True, type=Path)
    parser.add_argument("--output", type=Path)
    parser.add_argument("--decompilation-status", choices=("COMPLETE", "PARTIAL", "UNKNOWN"), default="UNKNOWN")
    parser.add_argument("--decompilation-failed-split-count", type=int, default=0)
    parser.add_argument("--decompilation-error-line-count", type=int, default=0)
    args = parser.parse_args()
    try:
        report = scan_source_tree(args.source_dir, decompilation_status=args.decompilation_status, decompilation_failed_split_count=args.decompilation_failed_split_count, decompilation_error_line_count=args.decompilation_error_line_count)
        rendered = json.dumps(report, sort_keys=True)
        if args.output:
            args.output.write_text(rendered + "\n", encoding="utf-8")
        print("A1_405_PASSPORT_CALLGRAPH_AUDIT " + rendered, flush=True)
        return 0
    except (OSError, ValueError):
        print("A1_405_PASSPORT_CALLGRAPH_AUDIT " + json.dumps({
            "status": "INCONCLUSIVE",
            "reason": "PASSPORT_CALLGRAPH_SCAN_FAILED",
            "source_code_emitted": False,
            "credential_values_emitted": False,
        }, sort_keys=True), flush=True)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
