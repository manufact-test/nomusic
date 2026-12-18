#!/usr/bin/env python3
"""A1-417: read-only signed-original FileInfoApi Call-result consumer audit.

Does not instrument or alter Android, publish signed code, or expose original
symbols, TrackIDs, URLs, credentials or bytecode. Prints only whitelisted
categories, small positional counts, and digest tokens of relevant methods.
A static call site is NOT evidence that its Retrofit response played on-device.
"""
from __future__ import annotations
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE = Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_current_mediaitem_reload_audit as base
import a1_414_signed_fileinfo_async_bridge_audit as async_audit

MAX_INSTRUCTIONS = 20000
MAX_OUTPUT_INVOKES = 48
MOVE_RESULT_OBJECT = 0x0c

def return_kind(descriptor):
    if descriptor in ("Lretrofit2/Call;","Lretrofit2/Response;"):
        return "RETROFIT_CALL" if descriptor.endswith("/Call;") else "RETROFIT_RESPONSE"
    if descriptor in ("Lkotlin/coroutines/Continuation;","Lkotlin/Unit;"):
        return "KOTLIN_CONTINUATION_OR_UNIT"
    if descriptor == "V": return "VOID"
    if descriptor.startswith("L") and "Flow;" in descriptor:return "KOTLIN_FLOW"
    if descriptor.startswith("L") and "Deferred;" in descriptor:return "KOTLIN_DEFERRED"
    if descriptor.startswith("L") and "String;" in descriptor:return "STRING"
    if descriptor.startswith("L") or descriptor.startswith("["): return "OTHER_OBJECT"
    return "PRIMITIVE"

def owner_kind(descriptor):
    if descriptor == base.FILEINFO: return "EXACT_ORIGINAL_FILEINFO_API"
    if descriptor.startswith("Lretrofit2/"): return "RETROFIT_LIB"
    if descriptor.startswith("Lokhttp3/"): return "OKHTTP_LIB"
    if descriptor.startswith("Lkotlin/") or descriptor.startswith("Lkotlinx/"):
        return "KOTLIN_LIB"
    if descriptor.startswith("Landroid/") or descriptor.startswith("Ljava/"):
        return "PLATFORM_LIB"
    return "SIGNED_APP_OR_OTHER"

def summarize_call_result(ins, direct_index):
    """Fixed bounded positional snapshot after original invoke."""
    pc,op,words = ins[direct_index]
    after = ins[direct_index+1:]
    result_reg = None
    if after and after[0][1] == MOVE_RESULT_OBJECT:
        result_reg = (after[0][2][0] >> 8) & 0xff
    return result_reg

def inspect(splits):
    hits=[]
    target_profiles=[]
    target_tokens={"121d2ca261b492b7"}
    dex_count=0
    for part in splits:
        with zipfile.ZipFile(part) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex_count += 1
                dex=audit.Dex(archive.read(entry.filename))
                for caller, flags, code in audit.method_definitions_with_flags(dex):
                    ins=list(audit.instructions(dex,code))
                    if len(ins)>MAX_INSTRUCTIONS:
                        continue
                    if base.token(caller) in target_tokens:
                        invokes=[]
                        reg_count=dex.u16(code)
                        in_words=dex.u16(code+2)
                        exact_call_argument_reg=reg_count-in_words
                        for pc,op,words in ins:
                            if op not in audit.INVOKES:continue
                            method=dex.method(words[1])
                            invocation_args=audit.invoke_registers(op,words)
                            parameters=audit.parse_types(method[2])
                            if len(invokes)<80:
                                invokes.append({
                                    "method_token":base.token(method),
                                    "owner_is_exact_retrofit_call":
                                        method[0]=="Lretrofit2/Call;",
                                    "declared_parameter_is_retrofit_callback":
                                        "Lretrofit2/Callback;" in parameters,
                                    "declared_parameter_is_retrofit_callback_only":
                                        parameters==["Lretrofit2/Callback;"],
                                    "callee_parameter_count":len(parameters),
                                    "callee_parameter_kinds":[
                                        "RETROFIT_CALLBACK" if typ=="Lretrofit2/Callback;" else
                                        "RETROFIT_CALL" if typ=="Lretrofit2/Call;" else
                                        "KOTLIN_CONTINUATION" if typ=="Lkotlin/coroutines/Continuation;" else
                                        "OTHER_REFERENCE" if typ.startswith("L") else
                                        "PRIMITIVE_OR_ARRAY" for typ in parameters],
                                    "is_void_return_with_one_object_param":
                                        method[2].endswith(")V") and
                                        len(parameters)==1 and
                                        parameters[0].startswith("L"),
                                    "method_name_is_cancel":method[1]=="cancel",
                                    "original_fileinfo_call_arg_is_receiver":
                                        bool(invocation_args) and
                                        invocation_args[0]==exact_call_argument_reg,
                                    "method_invoke_interface":op in (0x72,0x78),
                                    "method_invoke_virtual":op in (0x6e,0x74),
                                    "owner_kind":owner_kind(method[0]),
                                    "argument_retrofit_call": "Lretrofit2/Call;" in method[2],
                                    "argument_kotlin_continuation":
                                        "Lkotlin/coroutines/Continuation;" in method[2],
                                    "method_name_is_enqueue":method[1]=="enqueue",
                                    "method_name_is_execute":method[1]=="execute",
                                    "method_name_is_body":method[1]=="body",
                                    "method_name_is_resumeWith":method[1]=="resumeWith",
                                    "return_kind":return_kind(method[2].split(")")[-1]),
                                })
                        target_profiles.append({
                            "method_token":base.token(caller),
                            "method_is_static":bool(flags&0x8),
                            "method_fileinfo_call_parameter_is_first":
                                bool(flags&0x8) and
                                audit.parse_types(caller[2])[0]=="Lretrofit2/Call;",
                            "parameter_types":[
                                "RETROFIT_CALL" if t=="Lretrofit2/Call;" else
                                "CONTINUATION" if t=="Lkotlin/coroutines/Continuation;" else
                                async_audit.category_descriptor(t)
                                for t in audit.parse_types(caller[2])],
                            "method_owner_kind":owner_kind(caller[0]),
                            "number_of_instructions":len(ins),
                            "invocations":invokes,
                        })
                    for idx,(pc,op,words) in enumerate(ins):
                        if op not in audit.INVOKES: continue
                        callee=dex.method(words[1])
                        if callee[0] != base.FILEINFO: continue
                        if len(hits)>=8: raise ValueError("A1417_TOO_MANY_DIRECT_API_INVOKES")
                        rtype=callee[2].split(")")[-1]
                        result_reg=summarize_call_result(ins,idx)
                        follows=[]
                        usage_count=0
                        for j in range(idx+1,min(len(ins),idx+101)):
                            _,next_op,next_words=ins[j]
                            if next_op not in audit.INVOKES:continue
                            target=dex.method(next_words[1])
                            regs=audit.invoke_registers(next_op,next_words)
                            uses_return=result_reg is not None and result_reg in regs
                            if uses_return:usage_count+=1
                            if len(follows)<MAX_OUTPUT_INVOKES:
                                params=audit.parse_types(target[2])
                                prior=ins[idx+2:j]
                                overwritten=any(
                                    audit.written_register(earlier_op,earlier_words)==result_reg
                                    for _,earlier_op,earlier_words in prior)
                                branched=any(
                                    earlier_op in (0x27,0x28,0x29,0x2a,0x2b,0x2c)
                                    or 0x32<=earlier_op<=0x3d
                                    for _,earlier_op,_ in prior)
                                follows.append({
                                    "invoke_offset":j-idx,
                                    "uses_fileinfo_call_result_register_directly":bool(uses_return),
                                    "result_register_not_rewritten_on_linear_path":not overwritten,
                                    "branch_before_invoke":branched,
                                    "arg_slot_of_result_register":[k for k,r in enumerate(regs)
                                                                if result_reg is not None and r==result_reg],
                                    "is_static_invoke":next_op in (0x71,0x77),
                                    "exact_retrofit_call_parameter_positions":[k for k,a in enumerate(params)
                                         if a=="Lretrofit2/Call;"],
                                    "exact_continuation_parameter_positions":[k for k,a in enumerate(params)
                                         if a=="Lkotlin/coroutines/Continuation;"],
                                    "owner_kind":owner_kind(target[0]),
                                    "return_kind":return_kind(target[2].split(")")[-1]),
                                    "exact_method_token":base.token(target),
                                    "arg_kind_buckets":dict(sorted(Counter(
                                        async_audit.category_descriptor(k)
                                        for k in params).items())),
                                })
                        hits.append({
                            "caller_method_token":base.token(caller),
                            "caller_method_role":async_audit.owner_method_role(caller),
                            "fileinfo_method_return_kind":return_kind(rtype),
                            "fileinfo_method_return_is_retrofit_call":rtype=="Lretrofit2/Call;",
                            "immediate_move_result_object":result_reg is not None,
                            "further_direct_register_use_count_upper_bound":usage_count,
                            "following_invoke_count_reported":len(follows),
                            "following_invokes_bounded":follows,
                        })
    if dex_count != 6: raise ValueError("A1417_DEX_COUNT_DRIFT")
    if len(hits) != 1: raise ValueError("A1417_ORIGINAL_FILEINFO_SITE_DRIFT")
    return {
        "verdict":"A1417_SIGNED_ORIGINAL_FILEINFO_CALL_CONSUMER_STATIC_ONLY",
        "dex_count":dex_count,
        "true_original_fileinfo_direct_invokes":len(hits),
        "callers":hits,
        "target_method_profiles":target_profiles,
        "consumer_reached_runtime_attested":False,
        "same_playback_source_attested":False,
        "mutated_original":False,
        "personal_data_exported":False,
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1417_PRIVATE_SIGNED_ORIGINAL_ACTIONS_ONLY")
    if (not args.xapk.is_file()
        or args.xapk.stat().st_size != audit.PINNED_XAPK_BYTES
        or trusted.sha256_file(args.xapk) != audit.PINNED_XAPK_SHA256):
        raise ValueError("A1417_PINNED_SIGNED_INPUT_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-a1417-call-consumer-") as directory:
        splits=audit.unbundle_candidate(args.xapk,Path(directory))
        if (len(splits)!=16 or
            audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1417_ORIGINAL_16_SPLITS_NOT_VERIFIED")
        result=inspect(splits)
    print("A1417_FILEINFO_CALL_CONSUMER="+json.dumps(result,sort_keys=True))

if __name__=="__main__":
    main()
