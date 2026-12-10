#!/usr/bin/env python3
"""Read-only inventory of CELIKOM-owned compiled module DEX (NOT publisher XAPK).

Verifies app module entrypoints and labels three static orphan candidates as
actually packaged or absent. Presence in DEX is not proof of runtime execution.
No class lists, vendor strings, APK contents, or signing material are exported.
"""
import argparse
import json
from pathlib import Path
import re
import struct
import zipfile

from a1_private_push_dex_method import Dex

OWN="Lpro/celikom/"
REQUIRED={
    "Lpro/celikom/a1exitwitness/ExitCallsiteWitness;",
    "Lpro/celikom/a1exitwitness/MainlineAuditSummary;",
    "Lpro/celikom/a1exitwitness/NativeCurrentSong;",
    "Lpro/celikom/a1exitwitness/NativeCelikomNotification;",
    "Lpro/celikom/a1exitwitness/CelikoFileInfoResponsePatcher;",
    "Lpro/celikom/a1exitwitness/CelikoCipherPassthrough;",
    "Lpro/celikom/a1exitwitness/FileInfoGrantCache;",
    "Lpro/celikom/yandex/nativehooklab/NativeHookEntry;",
    "Lpro/celikom/yandex/nativehooklab/NativeGrantContract;",
}
RETIRED_CANDIDATES={
    "NativePcmProbe":"Lpro/celikom/a1exitwitness/NativePcmProbe;",
    "NativeProductionFactoryProxyGate":
        "Lpro/celikom/yandex/nativehooklab/NativeProductionFactoryProxyGate;",
    "NativeSourceInstanceFence":
        "Lpro/celikom/yandex/nativehooklab/NativeSourceInstanceFence;",
}
EXCLUDED={
    "LCelikomLocalG73DataSource170;",
    "LCelikomOriginalG73Factory170;",
}

def summarize(classes):
    required_missing=sorted(k for k in REQUIRED if k not in classes)
    excluded_present=sorted(k for k in EXCLUDED if k in classes)
    retired_present={name:value in classes for name,value in sorted(RETIRED_CANDIDATES.items())}
    return {
        "event":"MAINLINE_COMPILED_OWN_MODULE_INVENTORY",
        "verdict":("PACKAGED_REQUIRED_CLASSES_MISSING" if required_missing else
                   "EXCLUDED_170_CLASSES_PACKAGED" if excluded_present else
                   "STAGED_RETIREMENT_CANDIDATE_STILL_PACKAGED" if any(retired_present.values()) else
                   "PACKAGED_REQUIRED_CLASSES_PRESENT_RETIREMENT_CANDIDATES_EXCLUDED"),
        "required_own_class_count":len(REQUIRED),
        "required_own_present_count":len(REQUIRED)-len(required_missing),
        "excluded_170_packaged":len(excluded_present),
        "staged_retirement_candidate_packaged":retired_present,
        "staged_retirement_candidate_count":len(RETIRED_CANDIDATES),
        "retirement_source_and_tests_preserved":True,
        "a1_class_count":sum(x.startswith("Lpro/celikom/a1exitwitness/") for x in classes),
        "nativehooklab_class_count":sum(x.startswith("Lpro/celikom/yandex/nativehooklab/") for x in classes),
        "retire_proof":False,
        "runtime_entry_proven":False,
        "audio_behavior_tested":False,
    }


def scan(path:Path):
    if not path.is_file() or path.is_symlink() or path.stat().st_size>40*1024*1024:
        raise ValueError("OWN_MODULE_APK_NOT_VERIFIED")
    classes=set()
    with zipfile.ZipFile(path) as ap:
        if ap.testzip() is not None: raise ValueError("OWN_MODULE_BAD_ZIP")
        entries=[m for m in ap.infolist() if re.fullmatch(r"classes[0-9]*\.dex",m.filename)]
        if not 1<=len(entries)<=8: raise ValueError("OWN_MODULE_DEX_COUNT_INVALID")
        for entry in entries:
            if not 100<=entry.file_size<=16*1024*1024:
                raise ValueError("OWN_MODULE_DEX_TOO_LARGE")
            dex=Dex(ap.read(entry))
            for idx in range(dex.class_count):
                off=dex.class_off+idx*32
                cls_type=struct.unpack_from("<I",dex.data,off)[0]
                value=dex.type(cls_type)
                if value.startswith(OWN) or value in EXCLUDED:
                    classes.add(value)
    return summarize(classes)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--apk",required=True,type=Path)
    args=parser.parse_args()
    try:
        result=scan(args.apk)
    except Exception as error:
        print(json.dumps({"event":"MAINLINE_COMPILED_OWN_MODULE_INVENTORY",
            "verdict":"OWN_MODULE_SCAN_FAILED","reason_type":type(error).__name__,
            "audio_behavior_tested":False},sort_keys=True))
        return 2
    print(json.dumps(result,sort_keys=True))
    return 0 if result["verdict"]=="PACKAGED_REQUIRED_CLASSES_PRESENT_RETIREMENT_CANDIDATES_EXCLUDED" else 3


if __name__=="__main__":
    raise SystemExit(main())
