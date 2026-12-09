#!/usr/bin/env python3
"""Read-only, reproducible MAINLINE-1 source/CI reference inventory.

No declaration of UNUSED_PROVEN is made from zero textual references.
Tracks static class names and reflective/dynamic loader risk separately.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
from pathlib import Path

MODULE = Path("android/native-yandex-hooklab/exit-callsite-witness-module")
PKG = MODULE / "app/src/main/java/pro/celikom/a1exitwitness"
NATIVE_ENTRY = Path("android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeHookEntry.java")
HOOKSPEC = Path("android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/HookSpec.java")
ENTRY_LIST = MODULE / "app/src/main/resources/META-INF/xposed/java_init.list"
WORKFLOW = Path(".github/workflows/android-a1-metrica-init-state-observer-arm13.yml")
EXTENSIONS = {".java", ".kt", ".kts", ".py", ".yml", ".yaml", ".xml", ".list", ".gradle"}
MAX_SOURCE_BYTES = 2_000_000


def git_paths(root: Path) -> list[Path]:
    result = subprocess.run(
        ["git", "-C", str(root), "ls-files", "-z"],
        check=True, stdout=subprocess.PIPE,
    )
    return [Path(name.decode("utf-8")) for name in result.stdout.split(b"\x00") if name]


def strip_java_comments(text: str) -> str:
    """Conservative token scan; this is NOT a Java parser or dead-code proof."""
    return re.sub(r"/\*.*?\*/|//[^\n]*", " ", text, flags=re.DOTALL)


def reference_summary(name: str, candidate_files: dict[str, str]) -> dict:
    token = re.compile(r"\b" + re.escape(name) + r"\b")
    callsite = re.compile(
        r"\bnew\s+" + re.escape(name) + r"\s*\("
        r"|\b" + re.escape(name) + r"\s*\."
        r"|\b(?:extends|implements|instanceof)\s+" + re.escape(name) + r"\b"
    )
    literal = re.compile(r"['\"][^'\"\n]*\b" + re.escape(name) + r"\b[^'\"\n]*['\"]")
    sections = {"production": [], "tests": [], "ci": [], "config": []}
    concrete_callers = []
    reflective_or_literal_candidates = []
    for path, code in candidate_files.items():
        if not token.search(code):
            continue
        if "/tests/" in path or "/test/" in path or Path(path).name.startswith("test_"):
            section = "tests"
        elif "/ci/" in path:
            section = "ci"
        elif path.startswith(".github/") or path.endswith((".xml", ".list", ".kts", ".yml")):
            section = "config"
        else:
            section = "production"
        sections[section].append(path)
        java = strip_java_comments(code) if path.endswith((".java", ".kt")) else code
        if path.endswith((".java", ".kt")) and callsite.search(java):
            concrete_callers.append(path)
        if literal.search(java):
            reflective_or_literal_candidates.append(path)
    return {
        "references": {key: sorted(set(paths)) for key, paths in sections.items()},
        "class_callsite_candidates": sorted(set(concrete_callers)),
        "literal_or_reflection_candidates": sorted(set(reflective_or_literal_candidates)),
        "unused_proven": False,
    }


def inventory(root: Path) -> dict:
    selected = git_paths(root)
    classes = sorted(p.stem for p in selected if p.parent == PKG and p.suffix == ".java")
    files: dict[str, str] = {}
    for rel in selected:
        if rel.suffix not in EXTENSIONS:
            continue
        # Documentation is historical, not a production caller; exclude it.
        if rel.parts and rel.parts[0] == "docs":
            continue
        path = root / rel
        try:
            if not path.is_file() or path.stat().st_size > MAX_SOURCE_BYTES:
                continue
            files[rel.as_posix()] = path.read_text(encoding="utf-8")
        except (UnicodeError, OSError):
            continue
    results = {}
    for name in classes:
        other = {p: text for p, text in files.items() if p != (PKG / (name + ".java")).as_posix()}
        results[name] = reference_summary(name, other)
    entry = (root / ENTRY_LIST).read_text(encoding="utf-8")
    mainline = (root / PKG / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
    native = (root / NATIVE_ENTRY).read_text(encoding="utf-8")
    spec = (root / HOOKSPEC).read_text(encoding="utf-8")
    assert len(classes) == 29, f"RUNTIME_CLASS_COUNT_CHANGED:{len(classes)}"
    assert "pro.celikom.a1exitwitness.ExitCallsiteWitness" in entry
    assert "pro.celikom.yandex.nativehooklab.NativeHookEntry" in entry
    assert "SOURCE_FIRST_BATCH_READ_ONLY = true" in mainline
    assert "HookSpec.isApprovedHost" in native
    assert "24026531L" in spec
    assert (root / WORKFLOW).is_file()
    return {
        "snapshot": "MAINLINE_1_STATIC_REFERENCE_AUDIT_20261210",
        "scope": "tracked sources/config, not runtime/Dex proof",
        "root_runtime_class_count": len(classes),
        "dual_xposed_entrypoints": True,
        "audio_route_gate_source_read_only": True,
        "native_170_version_guard_present": True,
        "classes": results,
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[3])
    parser.add_argument("--json", action="store_true", help="Full classified references")
    args = parser.parse_args()
    result = inventory(args.root.resolve())
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        for name, info in sorted(result["classes"].items()):
            counts = {key: len(value) for key, value in info["references"].items()}
            print(f"{name}: production={counts['production']} test={counts['tests']} ci={counts['ci']} config={counts['config']} direct={len(info['class_callsite_candidates'])} literal={len(info['literal_or_reflection_candidates'])}")
        print("MAINLINE_RUNTIME_INVENTORY_PASS;no_unused_proven_auto_classification=true")


if __name__ == "__main__":
    main()
