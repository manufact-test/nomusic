#!/usr/bin/env python3
"""Read-only static integrity check for two locally-built *module* APKs.

This script never publishes or builds an outer CELIKOM application. A passing
result proves ONLY packaging and partial name shrinking, not runtime audio.
"""
from __future__ import annotations
import argparse
import hashlib
from pathlib import Path
import re
import struct
import sys
import zipfile

EXPECTED_ENTRY = (
    "pro.celikom.a1exitwitness.ExitCallsiteWitness",
    "pro.celikom.yandex.nativehooklab.NativeHookEntry",
)
EXPECTED_RESOURCE = "META-INF/xposed/java_init.list"
CHECKED_DESCRIPTORS = (
    b"Lpro/celikom/a1exitwitness/ExitCallsiteWitness;",
    b"Lpro/celikom/yandex/nativehooklab/NativeHookEntry;",
    b"Lpro/celikom/a1exitwitness/CelikomRestartTrampolineActivity;",
    b"LCelikomLocalFB0DataSource120;",
    b"LCelikomOriginalFB0Factory120;",
    b"LCelikomMode0SourceFirstChild120;",
)

def audit(path: Path) -> dict:
    if not path.is_file():
        raise ValueError(f"MODULE_APK_NOT_FOUND: {path}")
    with zipfile.ZipFile(path) as ap:
        names=set(ap.namelist())
        if EXPECTED_RESOURCE not in names:
            raise ValueError("XPOSED_ENTRY_RESOURCE_MISSING")
        entries=[x.strip() for x in ap.read(EXPECTED_RESOURCE).decode("utf-8").splitlines() if x.strip()]
        if entries != list(EXPECTED_ENTRY):
            raise ValueError("XPOSED_ENTRY_RESOURCE_INCORRECT")
        dex_names=sorted(x for x in names if re.fullmatch(r"classes\d*\.dex", x))
        if not dex_names:
            raise ValueError("DEX_NOT_FOUND")
        dexes=[ap.read(n) for n in dex_names]
        for d in dexes:
            if len(d)<112 or d[:4] != b"dex\n":
                raise ValueError("DEX_HEADER_INVALID")
        all_dex=b"".join(dexes)
        for desc in CHECKED_DESCRIPTORS:
            if desc not in all_dex:
                raise ValueError(f"RUNTIME_ENTRY_CLASS_STRIPPED: {desc!r}")
        classes=sum(struct.unpack_from("<I", d,0x60)[0] for d in dexes)
        # Rough exposure metric. Descriptive names in DEX are not Java source.
        human_names=len(re.findall(rb"(?:Celikom|Celiko|Native)[A-Za-z0-9_]{5,}",all_dex))
        return {"sha256":hashlib.sha256(path.read_bytes()).hexdigest(),
                "bytes":path.stat().st_size,"dex_count":len(dexes),
                "class_definitions":classes,"readable_celikom_name_occurrences":human_names}

def main() -> int:
    arg=argparse.ArgumentParser()
    arg.add_argument("baseline",type=Path)
    arg.add_argument("trial",type=Path)
    v=arg.parse_args()
    baseline=audit(v.baseline)
    trial=audit(v.trial)
    print("BASELINE",baseline)
    print("TRIAL",trial)
    if baseline["sha256"]==trial["sha256"]:
        raise ValueError("TRIAL_IDENTICAL_TO_BASELINE")
    if trial["readable_celikom_name_occurrences"] >= baseline["readable_celikom_name_occurrences"]:
        raise ValueError("NO_OBFUSCATION_PROGRESS")
    print("STATIC_OBFUSCATION_PROGRESS_ONLY_NOT_RUNTIME_APPROVAL")
    return 0
if __name__=="__main__":
    try:
        sys.exit(main())
    except (ValueError,zipfile.BadZipFile) as e:
        print("OBFUSCATION_TRIAL_FAILED",e,file=sys.stderr)
        sys.exit(1)
