#!/usr/bin/env python3
"""BETA82 follow-up: bounded signed-original RF2 EOS getter shape (read only).

Never reads audio samples, runtime data, account information or private fields.
Candidate methods here are NOT a verified EOS semantic contract.
"""
from __future__ import annotations
import argparse
import json
import os
import re
import tempfile
import zipfile
from pathlib import Path
import lft2_class_inspection as trusted

audit=trusted.audit
TARGET="LRF2;"
MAX_ANCESTRY=12
MAX_CANDIDATES=50


def literal_four(op,words):
    # Dalvik const/4, const/16, and-int/lit16, and-int/lit8 only.
    if op==0x12:
        return (words[0] >> 12) & 15 == 4
    if op in (0x13,0xd5) and len(words)>1:
        return words[1]==4
    if op==0xdd and len(words)>1:
        return (words[1] >> 8) & 255 == 4
    return False


def method_shape(dex,off):
    instructions=list(audit.instructions(dex,off))
    if len(instructions)>150:
        return {"bounded":False}
    invokes=[]
    for _pc,op,words in instructions:
        if op in audit.INVOKES and len(words)>1:
            callee=dex.method(words[1])
            # Signatures only; no private fields, method arguments or values.
            if len(invokes)<8:
                invokes.append({"owner":callee[0],"descriptor":callee[2]})
    return {"bounded":True,"instructions":len(instructions),
            "contains_literal_four":any(literal_four(op,words)
                for _pc,op,words in instructions),
            "reads_int_field":any(op==0x52 for _pc,op,_words in instructions),
            "returns_boolean":any(op==0x0f for _pc,op,_words in instructions),
            "invokes":invokes}



def pinned_flag_predicate_instructions(dex,off):
    """Only hX0.catch(I)Z signed bytecode; field names and values are redacted."""
    instructions=list(audit.instructions(dex,off))
    if len(instructions)>16:raise ValueError("EOS_FLAG_PREDICATE_TOO_COMPLEX")
    rows=[]
    for pc,op,words in instructions:
        row={"pc":pc,"opcode":hex(op)}
        if 0x52<=op<=0x6d:
            owner,_private_name,typ=audit.field_id(dex,words[1])
            row["field_owner"]=owner
            row["field_type"]=typ
            row["reg0"]=(words[0]>>8)&15
            row["reg1"]=(words[0]>>12)&15
        else:
            row["encoded_words"]=list(words)
        rows.append(row)
    return rows



def verify_exact_signed_has_mask_predicate(dex,off):
    """Pinned hX0.catch(I)Z: return (own int flags & incoming mask)==mask.

    A Java receiver must be exact RF2 -> hX0. This verifies ONLY mask
    semantics on the unchanged issuer DEX, never an EOS/audio sample claim.
    """
    insns=list(audit.instructions(dex,off))
    pcs=[pc for pc,_op,_words in insns]
    ops=[op for _pc,op,_words in insns]
    if pcs!=[0,2,3,5,6,7,8] or ops!=[0x52,0xb5,0x33,0x12,0x0f,0x12,0x0f]:
        raise ValueError("EOS_SIGNED_HASMASK_CODE_SHAPE_CHANGED")
    registers=dex.u16(off)
    incoming=dex.u16(off+2)
    if incoming!=2 or registers<3:
        raise ValueError("EOS_SIGNED_HASMASK_ABI_CHANGED")
    receiver=registers-incoming
    arg=registers-1
    iget=insns[0][2]
    owner,_private,typ=audit.field_id(dex,iget[1])
    if owner!="LhX0;" or typ!="I" or ((iget[0]>>8)&15)!=0 \\
            or ((iget[0]>>12)&15)!=receiver:
        raise ValueError("EOS_SIGNED_HASMASK_FLAGS_FIELD_CHANGED")
    and_word=insns[1][2][0]
    if ((and_word>>8)&15)!=0 or ((and_word>>12)&15)!=arg:
        raise ValueError("EOS_SIGNED_HASMASK_AND_REGISTER_CHANGED")
    branch=insns[2][2]
    if ((branch[0]>>8)&15)!=0 or ((branch[0]>>12)&15)!=arg \\
            or insns[2][0]+branch[1]!=insns[5][0]:
        raise ValueError("EOS_SIGNED_HASMASK_EQUALITY_BRANCH_CHANGED")
    first=insns[3][2][0];ret_true=insns[4][2][0]
    second=insns[5][2][0];ret_false=insns[6][2][0]
    if ((first>>8)&15)!=arg or ((first>>12)&15)!=1 \\
            or ((ret_true>>8)&255)!=arg \\
            or ((second>>8)&15)!=arg or ((second>>12)&15)!=0 \\
            or ((ret_false>>8)&255)!=arg:
        raise ValueError("EOS_SIGNED_HASMASK_RETURN_CHANGED")
    return {"signed_hX0_has_mask_equality_semantics_proven":True,
            "buffer_flag_contents_or_field_names_exported":False,
            "live_decoder_or_audio_proven":False}

def scan(apks):
    parent_by_class={}
    declared={}
    count=0
    for apk in apks:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(archive.read(entry.filename))
                count+=1
                for index in range(dex.class_count):
                    off=dex.class_offset+index*32
                    owner=dex.descriptor(dex.u32(off))
                    if owner==TARGET or owner not in parent_by_class:
                        superclass=dex.u32(off+8)
                        parent_by_class[owner]=(None if superclass==0xffffffff
                            else dex.descriptor(superclass))
                for method,flags,off in audit.method_definitions_with_flags(dex):
                    # Only signed RF2 and its exact observed hX0 parent.
                    # No broad Android internals or media data scan.
                    if method[0] in ("LRF2;","LhX0;") and off:
                        declared.setdefault(method,[]).append((dex,flags,off))
    if count!=6 or TARGET not in parent_by_class:
        raise ValueError("EOS_SIGNED_RF2_OR_BASE_DEX_UNAVAILABLE")
    chain=[]
    seen=set()
    cur=TARGET
    while cur and cur not in seen and len(chain)<MAX_ANCESTRY:
        chain.append(cur)
        seen.add(cur)
        cur=parent_by_class.get(cur)
    if cur is not None and cur not in ("Ljava/lang/Object;",):
        raise ValueError("EOS_ANCESTRY_UNRESOLVED")
    candidates=[]
    all_methods=[]
    verified_has_mask=None
    for (owner,name,descriptor),definitions in sorted(declared.items()):
        if owner not in chain:continue
        if len(definitions)!=1:
            raise ValueError("EOS_DUPLICATE_DECLARED_METHOD")
        dex,flags,off=definitions[0]
        shape=method_shape(dex,off)
        if (owner,name,descriptor)==("LhX0;","catch","(I)Z"):
            if not (flags & 0x01) or flags & 0x08:
                raise ValueError("EOS_SIGNED_HASMASK_METHOD_ACCESS_CHANGED")
            verified_has_mask=verify_exact_signed_has_mask_predicate(dex,off)
            shape["pinned_flag_predicate_bytecode"] = pinned_flag_predicate_instructions(dex,off)
        # Exact signed ancestor method structure, not an EOS assertion.
        all_methods.append({"owner":owner,"method":name,"descriptor":descriptor,
                            "public":bool(flags & 0x01),"static":bool(flags & 0x08),
                            **shape})
        if descriptor=="()Z" and not flags & 0x08:
            candidates.append({"owner":owner,"method":name,**shape})
    if len(all_methods)>90 or len(candidates)>MAX_CANDIDATES:
        raise ValueError("EOS_ANCESTOR_METHOD_COUNT_LIMIT")
    if verified_has_mask is None:
        raise ValueError("EOS_SIGNED_HASMASK_PREDICATE_MISSING")
    return {"verdict":"SIGNED_RF2_EOS_SHAPE_OBSERVATION_ONLY",
            "signed_dex_count":count,"rf2_ancestry":chain,
            "signed_rf2_ancestor_methods":all_methods,
            "signed_has_mask_proof":verified_has_mask,
            "zero_arg_boolean_candidates":candidates,
            "private_field_names_values_exported":False,
            "non_eos_decoder_audio_proven":False,
            "altered_runtime_or_audio":False}


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS")!="true":
        raise RuntimeError("EOS_EPHEMERAL_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size!=trusted.PINNED_XAPK_BYTES:
        raise ValueError("EOS_PINNED_SIZE_MISMATCH")
    if trusted.sha256_file(xapk)!=trusted.PINNED_XAPK_SHA256:
        raise ValueError("EOS_PINNED_SHA_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-eos-") as tmp:
        apks=audit.unbundle_candidate(xapk,Path(tmp))
        if len(apks)!=16:raise ValueError("EOS_SIGNED_SPLITS_REQUIRED")
        sig=audit.verify_split_set(apks)
        if sig.get("verified_issuer_signed_splits")!=16:
            raise ValueError("EOS_PUBLISHER_SIGNER_MISMATCH")
        base=[apk for apk in apks if not trusted.package_metadata(apk).get("split")]
        if len(base)!=1 or trusted.sha256_file(base[0])!=trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("EOS_PINNED_BASE_MISMATCH")
        result=scan(apks)
    return {**result,"signed_original_ephemeral_only":True}


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",type=Path,required=True)
    args=parser.parse_args()
    try:print(json.dumps(run(args.xapk),sort_keys=True))
    except (RuntimeError,ValueError,audit.DexError,OSError,zipfile.BadZipFile) as exc:
        msg=str(exc)
        print(json.dumps({"verdict":"EOS_SHAPE_INCOMPLETE",
            "safe_error_code":msg if re.fullmatch(r"[A-Z0-9_]{1,90}",msg) else None}))
        raise SystemExit(2)
