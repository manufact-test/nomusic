#!/usr/bin/env python3
"""A1-450: signed bounded register handoff into the seven internal T0 callers.

Direct unmodified typed formal -> T0 list/index argument is still not evidence
that T0 does not reset current playback, or that original N+1 FileInfo refetches.
Only private in-process methods are scanned; emit aggregate counts, no names.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import tempfile
import zipfile
import re

import a1_449_t0_future_only_internal_paths as prev
import a1_442_coroutine_field_handoff_audit as alias

audit=prev.audit
original=prev.original
OWNER=prev.OWNER
COMMIT=prev.COMMIT
MAX_METHODS=2000
SAFE_NO_WRITE = (alias.NO_DEST_FIELD_STORES | audit.INVOKES
    | frozenset((0x00,0x0e,0x0f,0x10,0x11,0x1d,0x1e,0x1f,0x26,0x27))
    | frozenset(range(0x28,0x3e))
    | frozenset(range(0x4b,0x52)))


def without_local_overwrite(ins, call_pc, reg):
    """Fail closed on unknown opcodes/ambiguous writes before T0."""
    for pc, op, words in ins:
        if pc>=call_pc:
            return True
        if op in SAFE_NO_WRITE:
            continue
        write=audit.written_register(op,words)
        if write is None or write == reg:
            return False
    return False


def inspect_caller(dex,method,flags,off):
    rows=[]
    ins=list(audit.instructions(dex,off))
    list_regs=set(audit.typed_parameter_registers(
        dex,method,flags,off,"Ljava/util/List;"))
    int_regs=set(audit.typed_parameter_registers(
        dex,method,flags,off,"I"))
    for pc,op,words in ins:
        if op not in audit.INVOKES or dex.method(words[1])!=COMMIT:
            continue
        regs=audit.invoke_registers(op,words)
        # T0 is an instance method d.T0(List, int, long, boolean)
        if len(regs)!=6:
            raise ValueError("A1_450_EXACT_T0_REGISTER_ARITY_CHANGED")
        same_list = (regs[1] in list_regs and
            without_local_overwrite(ins,pc,regs[1]))
        same_index = (regs[2] in int_regs and
            without_local_overwrite(ins,pc,regs[2]))
        rows.append({
            "known_whole_source_setter":method in prev.SETTERS,
            "typed_list_parameter_present":bool(list_regs),
            "typed_int_parameter_present":bool(int_regs),
            "unmodified_list_register_to_t0":same_list,
            "unmodified_int_register_to_t0":same_index,
        })
    return rows


def assess(rows):
    if len(rows)!=7:
        raise ValueError("A1_450_SEVEN_ORIGINAL_T0_INVOCATIONS_REQUIRED")
    others=[x for x in rows if not x["known_whole_source_setter"]]
    return {
        "verdict":"A1_450_TYPED_T0_ARGUMENT_NOT_FUTURE_ONLY_LIFECYCLE_PROOF",
        "original_t0_invoke_sites":len(rows),
        "other_than_whole_source_setter_t0_invokes":len(others),
        "other_t0_callers_with_typed_list_param":sum(
            x["typed_list_parameter_present"] for x in others),
        "other_t0_callers_with_typed_index_param":sum(
            x["typed_int_parameter_present"] for x in others),
        "other_unmodified_list_param_to_t0_count":sum(
            x["unmodified_list_register_to_t0"] for x in others),
        "other_unmodified_index_param_to_t0_count":sum(
            x["unmodified_int_register_to_t0"] for x in others),
        "other_both_unmodified_list_and_index_count":sum(
            x["unmodified_list_register_to_t0"] and
            x["unmodified_int_register_to_t0"] for x in others),
        "t0_source_list_commit_is_future_only_proven":False,
        "signed_original_selected_future_holder_proven":False,
        "current_player_position_and_period_untouched_proven":False,
        "fresh_original_fileinfo_on_future_rebind_proven":False,
        "signed_celikom_admission_before_first_open_proven":False,
        "may_install_variant3_fix":False,
        "may_request_phone_test":False,
        "runtime_or_apk_modified":False,
        "signed_private_identifiers_exported":False,
    }


def scan_signed(splits):
    rows=[]
    n=0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(container.read(entry.filename))
                for method,flags,off in audit.method_definitions_with_flags(dex):
                    if method[0]!=OWNER or not off:
                        continue
                    n+=1
                    if n>MAX_METHODS:
                        raise ValueError("A1_450_EXO_METHOD_LIMIT")
                    rows.extend(inspect_caller(dex,method,flags,off))
    return assess(rows)


def run(xapk:Path):
    if (original.os.getenv("GITHUB_ACTIONS")!="true"
            or original.os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"):
        raise RuntimeError("A1_450_SIGNED_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != original.trusted.PINNED_XAPK_BYTES
            or original.trusted.sha256_file(xapk) != original.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_450_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-450-t0-registers-") as temp:
        splits=audit.unbundle_candidate(xapk,Path(temp))
        if (len(splits)!=16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1_450_SIGNED_SPLITS_REQUIRED")
        return scan_signed(splits)


if __name__=="__main__":
    cli=argparse.ArgumentParser()
    cli.add_argument("--xapk",required=True,type=Path)
    opt=cli.parse_args()
    print("A1_450_EXACT_T0_ARG_HANDOFF="+json.dumps(
        run(opt.xapk),sort_keys=True,separators=(",",":")))
