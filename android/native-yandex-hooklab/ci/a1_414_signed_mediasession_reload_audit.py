#!/usr/bin/env python3
"""A1-414: read-only signed MediaSession current-ID reload callback audit.

Checks actual callback declarations and up to four concrete invoke hops for
FileInfo and Source creation. A Bundle transport command or callback does NOT
prove preservation of current position, selected period or gapless playback.
"""
from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_item_fileinfo_reachability_audit as reach
import a1_414_signed_current_mediaitem_reload_audit as item_audit

CALLBACK_NAMES={"onPlayFromMediaId","onPrepareFromMediaId"}
CALLBACK_SIGNATURE="(Ljava/lang/String;Landroid/os/Bundle;)V"
MAX_CALLBACKS=64
MAX_DEFINITIONS=300000

def callback_category(method):
    if method[1] not in CALLBACK_NAMES:
        return None
    if method[2]!=CALLBACK_SIGNATURE:
        return "ABI_SHAPE_MISMATCH"
    return "PLAY_FROM_ID" if method[1]=="onPlayFromMediaId" else "PREPARE_FROM_ID"


def local_reload_reads(dex,code_off):
    read_position=0
    read_media_session=0
    read_seek=0
    request_fileinfo=0
    for _pc,op,words in audit.instructions(dex,code_off):
        if op not in audit.INVOKES:
            continue
        target=dex.method(words[1])
        if target[0]=="Landroid/os/Bundle;" and target[1] in ("getLong","getInt"):
            read_position+=1
        if target[1]=="getPosition":
            read_media_session+=1
        if target[1]=="seekTo":
            read_seek+=1
        if target[0]==reach.FILEINFO:
            request_fileinfo+=1
    return {"direct_bundle_numeric_reads":read_position,
            "direct_position_getter_calls":read_media_session,
            "direct_seek_calls":read_seek,
            "direct_fileinfo_calls":request_fileinfo}


def inspect(splits):
    definitions={}
    callback_rows=[]
    wrong_shape=0
    count=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                count+=1
                dex=audit.Dex(archive.read(entry.filename))
                for method,flags,code_off in audit.method_definitions_with_flags(dex):
                    if method in definitions:
                        raise ValueError("A1414_SESSION_DUPLICATE_DEFINITION")
                    definitions[method]=(dex,code_off)
                    if len(definitions)>MAX_DEFINITIONS:
                        raise ValueError("A1414_SESSION_METHOD_BOUND")
                    category=callback_category(method)
                    if category=="ABI_SHAPE_MISMATCH":
                        wrong_shape+=1
                    elif category:
                        if len(callback_rows)>=MAX_CALLBACKS:
                            raise ValueError("A1414_SESSION_CALLBACK_LIMIT")
                        callback_rows.append((method,dex,code_off,category))
    if count!=6:
        raise ValueError("A1414_SESSION_DEX_COUNT")
    rows=[]
    for method,dex,code,category in callback_rows:
        rows.append({
            "token":item_audit.token(method),
            "callback_category":category,
            **local_reload_reads(dex,code),
            **reach.bounded_forward(method,definitions),
        })
    return {
        "verdict":"A1414_SIGNED_MEDIASESSION_RELOAD_CALLBACK_READONLY",
        "dex_count":count,
        "callback_with_exact_abi_count":len(callback_rows),
        "other_abi_shape_count":wrong_shape,
        "callback_profiles":rows,
        "callback_alone_proves_new_fileinfo":False,
        "callback_alone_proves_same_current_mediaid_session":False,
        "callback_alone_proves_position_continuity":False,
        "safe_to_invoke_without_stop_and_seek":False,
        "no_original_code_or_account_media_exported":True,
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get(
        "GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_SESSION_PRIVATE_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_SESSION_ORIGINAL_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-session-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if (len(splits)!=16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_SESSION_SIGNED_SPLITS_UNAVAILABLE")
        return inspect(splits)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    print("A1414_SIGNED_SESSION_RELOAD="+json.dumps(run(args.xapk),sort_keys=True))


if __name__=="__main__":
    main()
