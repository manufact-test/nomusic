#!/usr/bin/env python3
"""Read-only publisher-signed DEX register audit of native source factory handoff.

Provable local facts, and nothing more:
  Lcq7.i0 result of Lcq7.A -> exact primary Le48 field on Lga4;
  Lga4.d primary Le48.a result -> Lha4 constructor source argument;
  Lha4 source interface.open and parent.read callsites;
  direct (and possibly asynchronous) callers of these methods.
No current track identity, decoded sound, URL, bytecode, account or hook.
"""
from __future__ import annotations

from collections import Counter, defaultdict
import hashlib
import json
import os
import re
import sys
import tempfile
import zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[1]/"tools"/"android-native-gate1"))
from inspect_android_host import Dex,DexError,DEX_MAX
from trace_native_callers import method_definitions,INVOKES
from audit_native_register_bridge import (
    instructions, invoke_registers, move_object_registers, instruction_successors
)
from audit_native_typed_wrapper_coroutines import method_profile,brief_type
from audit_native_ga4_field_receiver import field_key, field_identity_token
from audit_native_ga4_field2_value_origins import discover_read_slot,source_register
from trace_native_model_to_decoder import bounded_obfuscated
import clone_native_splits_ephemeral as exact

# Full method descriptors also checked at runtime; never rely on bare names.
SOURCE_CANDIDATES={
    ("Lcq7;","A"),("Lcq7;","i0"),
    ("Lga4;","a"),("Lga4;","b"),("Lga4;","c"),("Lga4;","d"),
    ("Lha4;","<init>"),("Lha4;","b"),("Lha4;","f"),("Lha4;","read"),
    ("Lz3f;","a"),("Lz3f;","b"),
    ("Luiq;","a"),("Lygv;","r"),
    ("Locv;","i0"),("Lw4y;","z"),("Lfwm;","M"),
    ("Lero;","<init>"),("Lnro;","<init>"),("Llky;","<init>"),
    ("Locv;","t"),("Locv;","remove"),
    ("Lemb;","t"),("Lemb;","remove"),
}
MAX_CALLER_METHODS=75
MAX_FOCUSED_BODY_LENGTH=5000
MAX_RESULT_ROWS=40
MAX_EVENTS=20
MAX_BODIES=230600

def candidate(m):
    return (m[0],m[1]) in SOURCE_CANDIDATES

def concrete_invoke_result_to_field(dex, code_off, producer_owner, producer_name, exact_slot):
    """Straight-line local def/use only, fail closed when branches intervene.

    Object identity can be asserted *within a basic block* if the result register
    is not reassigned. Cross-method/heap/async identity is never asserted.
    """
    ins=list(instructions(dex,code_off))
    witness=[]
    for i,(pc,op,w) in enumerate(ins):
        if op not in INVOKES:continue
        target=dex.method(w[1])
        if (target[0],target[1])!=(producer_owner,producer_name):continue
        if i+1>=len(ins) or ins[i+1][1]!=0x0c:continue
        traced={ins[i+1][2][0]>>8}
        steps=[]
        for j in range(i+2,min(i+100,len(ins))):
            ip,nextop,words=ins[j]
            if nextop in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=nextop<=0x3d or nextop in (0x0e,0x0f,0x10,0x11):
                break
            if nextop==0x5b and field_key(dex,words[1])==exact_slot:
                src=(words[0]>>8)&15
                if src in traced:
                    steps.append({"sink":"exact_primary_le48_iput",
                                  "relative_instruction_count":j-i,
                                  "same_register_value":True})
            move=move_object_registers(nextop,words)
            if move:
                dst,src=move
                was=src in traced
                traced.discard(dst)
                if was:traced.add(dst)
            # These opcodes define the register and destroy a previous object.
            elif nextop in (0x0a,0x0b,0x0c,0x12,0x13,0x14,0x15,
                           0x16,0x17,0x18,0x19,0x1a,0x1b,0x1c,0x22,0x62):
                traced.discard(words[0]>>8)
            elif nextop==0x54:
                traced.discard((words[0]>>8)&15)
        witness.append({
            "invoke":bounded_obfuscated(target),
            "direct_primary_store_candidates":steps,
            "basic_block_register_link_observed":len(steps)>0,
            "across_coroutine_and_decoder_proven":False,
        })
    return witness[:MAX_RESULT_ROWS]



def _method_parameter_at_word(proto, word_index):
    """Return a parameter descriptor at a DEX invoke word index (receiver excluded)."""
    if not proto.startswith("(") or ")" not in proto:
        return None
    body=proto[1:proto.index(")")]
    params=[]
    i=0
    while i<len(body):
        start=i
        while i<len(body) and body[i]=="[":
            i+=1
        if i>=len(body):return None
        if body[i]=="L":
            end=body.find(";",i)
            if end<0:return None
            i=end+1
        else:
            i+=1
        descriptor=body[start:i]
        params.append((descriptor,2 if descriptor in ("J","D") else 1))
    current=0
    for descriptor,width in params:
        if current==word_index:return descriptor
        if current<word_index<current+width:return descriptor
        current+=width
    return None



def _written_registers(op, words):
    """Destination registers for bounded DEX alias invalidation."""
    if op in (0x01, 0x04):
        base=(words[0]>>8)&15
        return (base,base+1) if op==0x04 else (base,)
    if op in (0x02,0x05):
        base=(words[0]>>8)&255
        return (base,base+1) if op==0x05 else (base,)
    if op in (0x03,0x06):
        base=words[1]
        return (base,base+1) if op==0x06 else (base,)
    if op in (0x0a,0x0b,0x0c,0x0d,0x13,0x14,0x15,0x16,0x17,0x18,0x19,
              0x1a,0x1b,0x1c,0x20,0x21,0x22,0x23,0x2d,0x2e,0x2f,0x30,0x31,
              0x44,0x45,0x46,0x47,0x48,0x49,0x4a,
              0x52,0x53,0x54,0x55,0x56,0x57,0x58,
              0x60,0x61,0x62,0x63,0x64,0x65,0x66,
              *range(0x90,0xb0),*range(0xd0,0xe3)):
        base=(words[0]>>8)&255
        if op in (0x16,0x17,0x18,0x19,0x45,0x47,0x49,0x53,0x61):
            return (base,base+1)
        return (base,)
    if op in (*range(0x7b,0x90),*range(0xb0,0xd0)):
        return ((words[0]>>8)&15,)
    return None


def factory_object_returned_field_stores(dex, code_off, factory_type="Lga4;"):
    """Find factory objects stored in a field on the exact returned wrapper.

    The proof is intentionally same-basic-block and fail-closed. It joins
    field identity only; it does not claim runtime invocation or active track.
    """
    ins=list(instructions(dex,code_off))
    factory_aliases=set()
    candidates=[]
    for i,(_,op,w) in enumerate(ins):
        if op in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=op<=0x3d:
            break
        if op==0x22:
            dest=(w[0]>>8)&255
            factory_aliases.discard(dest)
            if dex.descriptor(w[1])==factory_type:
                factory_aliases.add(dest)
            continue
        moved=move_object_registers(op,w)
        if moved:
            dest,source=moved
            present=source in factory_aliases
            factory_aliases.discard(dest)
            if present:factory_aliases.add(dest)
            continue
        if op==0x5b:
            source=(w[0]>>8)&15
            target=(w[0]>>12)&15
            if source in factory_aliases:
                aliases={target}
                for j in range(i+1,len(ins)):
                    _,nextop,nw=ins[j]
                    if nextop in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=nextop<=0x3d:
                        break
                    if nextop==0x11:
                        returned=(nw[0]>>8)&255
                        if returned in aliases:
                            key=field_key(dex,w[1])
                            candidates.append({
                                "factory_type":factory_type,
                                "field_identity_token":field_identity_token(dex,w[1]),
                                "field_owner_type":[brief_type(key[0]),brief_type(key[1])],
                                "factory_value_register":source,
                                "wrapper_object_register":target,
                                "returned_wrapper_register":returned,
                                "same_returned_wrapper_field_store":True,
                                "same_basic_block":True,
                            })
                        break
                    moved2=move_object_registers(nextop,nw)
                    if moved2:
                        dest2,source2=moved2
                        present=source2 in aliases
                        aliases.discard(dest2)
                        if present:aliases.add(dest2)
                        continue
                    if nextop in (0x0e,0x0f,0x10):
                        break
                    written=_written_registers(nextop,nw)
                    if written is None:
                        break
                    for reg in written:aliases.discard(reg)
            continue
        # These instructions have no register destination and preserve aliases.
        if (op in INVOKES or op in (0x00,0x1d,0x1e,0x1f,0x24,0x25,0x26)
                or 0x59<=op<=0x5f or 0x67<=op<=0x6d):
            continue
        written=_written_registers(op,w)
        if written is None:
            factory_aliases.clear()
            break
        for reg in written:factory_aliases.discard(reg)
    return candidates[:MAX_RESULT_ROWS]



def _method_identity_token(method):
    raw="\0".join(method).encode("utf-8")
    return hashlib.sha256(raw).hexdigest()[:20]


def _return_object_alias(ins, start_index, register):
    aliases={register}
    for j in range(start_index+1,len(ins)):
        _,op,w=ins[j]
        if op in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=op<=0x3d:
            return False,None
        if op==0x11:
            source=(w[0]>>8)&255
            return source in aliases,(j if source in aliases else None)
        if op in (0x0e,0x0f,0x10):
            return False,None
        moved=move_object_registers(op,w)
        if moved:
            dest,source=moved
            present=source in aliases
            aliases.discard(dest)
            if present:aliases.add(dest)
            continue
        if op in INVOKES or op in (0x00,0x1d,0x1e,0x1f,0x24,0x25,0x26) or 0x59<=op<=0x5f or 0x67<=op<=0x6d:
            continue
        written=_written_registers(op,w)
        if written is None:
            return False,None
        for dest in written:aliases.discard(dest)
    return False,None


def factory_constructor_parameter_field_stores(apks, handoffs):
    """Trace the exact Lga4 constructor argument into fields on wrapper this."""
    wanted={}
    for handoff in handoffs:
        token=handoff.get("constructor_identity_token")
        word=handoff.get("constructor_parameter_word")
        if token and isinstance(word,int):
            wanted[token]=word
    if not wanted:
        return []
    found={}
    scanned=0
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            for entry in z.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                if entry.file_size>DEX_MAX:raise ValueError("DEX_SIZE_LIMIT")
                dex=Dex(z.read(entry.filename))
                for mid,off in method_definitions(dex):
                    method=dex.method(mid)
                    token=_method_identity_token(method)
                    if token not in wanted:continue
                    if token in found:raise ValueError("DUPLICATE_WRAPPER_CONSTRUCTOR")
                    registers=dex.u16(off)
                    ins_size=dex.u16(off+2)
                    this_reg=registers-ins_size
                    parameter_reg=this_reg+1+wanted[token]
                    if this_reg<0 or parameter_reg>=registers:
                        raise ValueError("WRAPPER_CONSTRUCTOR_PARAM_REGISTER_INVALID")
                    ins=list(instructions(dex,off))
                    positions={pc:i for i,(pc,_,_) in enumerate(ins)}
                    if not ins:
                        found[token]={"constructor":bounded_obfuscated(method),
                                      "status":"EMPTY_CONSTRUCTOR_BODY",
                                      "field_stores":[]}
                        continue
                    stack=[(ins[0][0],frozenset({parameter_reg}),
                            frozenset({this_reg}),0)]
                    visited=set()
                    stores={}
                    truncated=False
                    while stack:
                        pc,factory_aliases,this_aliases,depth=stack.pop()
                        state=(pc,factory_aliases,this_aliases)
                        if state in visited:continue
                        visited.add(state)
                        if len(visited)>12000 or depth>240:
                            truncated=True
                            continue
                        idx=positions.get(pc)
                        if idx is None:continue
                        at,op,w=ins[idx]
                        factory_regs=set(factory_aliases)
                        this_regs=set(this_aliases)
                        if op==0x5b:
                            source=(w[0]>>8)&15
                            target=(w[0]>>12)&15
                            if source in factory_regs and target in this_regs:
                                key=field_key(dex,w[1])
                                token_field=field_identity_token(dex,w[1])
                                stores[token_field]={
                                    "field_identity_token":token_field,
                                    "field_owner_type":[brief_type(key[0]),brief_type(key[1])],
                                    "factory_parameter_register":parameter_reg,
                                    "wrapper_this_register":this_reg,
                                    "stored_value_register":source,
                                    "target_object_register":target,
                                    "same_factory_parameter_to_this_field":True,
                                }
                        moved=move_object_registers(op,w)
                        if moved:
                            dest,source=moved
                            has_factory=source in factory_regs
                            has_this=source in this_regs
                            factory_regs.discard(dest);this_regs.discard(dest)
                            if has_factory:factory_regs.add(dest)
                            if has_this:this_regs.add(dest)
                        elif op in INVOKES or op in (0x00,0x1d,0x1e,0x1f,0x24,0x25,0x26) or op==0x5b or 0x59<=op<=0x5f or 0x67<=op<=0x6d:
                            pass
                        else:
                            written=_written_registers(op,w)
                            if written is None:
                                continue
                            for dest in written:
                                factory_regs.discard(dest);this_regs.discard(dest)
                        if not factory_regs or not this_regs or idx+1>=len(ins):continue
                        for successor in instruction_successors(at,op,w,ins[idx+1][0]):
                            if successor in positions:
                                stack.append((successor,frozenset(factory_regs),
                                              frozenset(this_regs),depth+1))
                    found[token]={
                        "constructor":bounded_obfuscated(method),
                        "constructor_identity_token":token,
                        "factory_parameter_word":wanted[token],
                        "factory_parameter_register":parameter_reg,
                        "wrapper_this_register":this_reg,
                        "status":"WRAPPER_THIS_FIELD_STORE_CONFIRMED" if stores else "NO_DIRECT_THIS_FIELD_STORE_OBSERVED",
                        "field_stores":list(stores.values())[:MAX_RESULT_ROWS],
                        "bounded_cfg_truncated":truncated,
                    }
                    scanned+=1
                    if scanned>MAX_RESULT_ROWS:raise ValueError("WRAPPER_CONSTRUCTOR_AUDIT_LIMIT")
    return [found.get(token,{"constructor_identity_token":token,
                             "status":"CONSTRUCTOR_BODY_NOT_FOUND",
                             "field_stores":[]}) for token in wanted]



def factory_wrapper_constructor_handoff(dex, code_off, factory_type="Lga4;"):
    """Trace a concrete Factory object into a constructor after earlier branches."""
    ins=list(instructions(dex,code_off))
    aliases=set()
    handoffs=[]
    for i,(_,op,w) in enumerate(ins):
        if op in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=op<=0x3d:
            if aliases:
                break
            continue
        if op==0x22:
            destination=(w[0]>>8)&0xff
            aliases.discard(destination)
            if dex.descriptor(w[1])==factory_type:
                aliases.add(destination)
            continue
        if op in INVOKES:
            callee=dex.method(w[1])
            registers=invoke_registers(op,w)
            if callee[1]=="<init>" and callee[0]!=factory_type:
                for word_index,register in enumerate(registers):
                    if register not in aliases or word_index==0:
                        continue
                    explicit_word=word_index-1
                    parameter_descriptor=_method_parameter_at_word(
                        callee[2],explicit_word
                    )
                    receiver=registers[0] if registers else None
                    returned,return_ordinal=(
                        _return_object_alias(ins,i,receiver)
                        if receiver is not None else (False,None)
                    )
                    handoffs.append({
                        "factory_type":factory_type,
                        "constructor":bounded_obfuscated(callee),
                        "constructor_identity_token":_method_identity_token(callee),
                        "constructor_argument_word":word_index,
                        "constructor_parameter_word":explicit_word,
                        "constructor_parameter_descriptor":brief_type(parameter_descriptor or "other-object"),
                        "constructor_accepts_factory_interface":parameter_descriptor=="Le48;",
                        "factory_argument_register":register,
                        "wrapper_receiver_register":receiver,
                        "same_basic_block_register_link":True,
                        "returned_wrapper_instance_proven":returned,
                        "return_object_ordinal":return_ordinal,
                    })
            continue
        move=move_object_registers(op,w)
        if move:
            destination,source=move
            was_factory=source in aliases
            aliases.discard(destination)
            if was_factory:aliases.add(destination)
            continue
        if op in (0x0a,0x0b,0x0c,0x12,0x13,0x14,0x15,0x16,0x17,0x18,
                  0x19,0x1a,0x1b,0x1c,0x20,0x21,0x22,0x23,0x54,0x62):
            aliases.discard((w[0]>>8)&0xff)
    return handoffs[:MAX_RESULT_ROWS]


def source_constructor_argument_flow(dex, code_off):
    """Trace the Lm48 returned by primary Le48.a into Lha4.<init> argument.

    Return of the interface may be polymorphic: don't assert which concrete
    source or which async instance produced it.
    """
    ins=list(instructions(dex,code_off))
    results=[]
    for i,(_,op,w) in enumerate(ins):
        if op not in INVOKES or i+1>=len(ins) or ins[i+1][1]!=0x0c:
            continue
        method=dex.method(w[1])
        if method[0]!="Le48;" or method[1]!="a":
            continue
        source=ins[i+1][2][0]>>8
        aliases={source}
        sinks=[]
        for j in range(i+2,min(i+70,len(ins))):
            _,hop,words=ins[j]
            if hop in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=hop<=0x3d or hop in (0x0e,0x0f,0x10,0x11):
                break
            if hop in INVOKES:
                callee=dex.method(words[1])
                if callee[0]=="Lha4;" and callee[1]=="<init>":
                    for idx,reg in enumerate(invoke_registers(hop,words)):
                        if reg in aliases:
                            sinks.append({"constructor_argument_word":idx,
                                          "callee":bounded_obfuscated(callee)})
            move=move_object_registers(hop,words)
            if move:
                dst,src=move
                current=src in aliases
                aliases.discard(dst)
                if current:aliases.add(dst)
            elif hop in (0x0a,0x0b,0x0c,0x12,0x13,0x14,0x15,
                        0x16,0x17,0x18,0x19,0x1a,0x1b,0x1c,0x22,0x62):
                aliases.discard(words[0]>>8)
            elif hop==0x54:
                aliases.discard((words[0]>>8)&15)
        results.append({
            "producer":bounded_obfuscated(method),
            "same_basic_block_construction_argument_sites":sinks[:MAX_EVENTS],
            "polymorphic_receiver_class_proven":False,
        })
    return results[:MAX_RESULT_ROWS]


def source_method_callers(apks):
    """Whole six-DEX direct invoke-site census, bounded selected methods only."""
    rows=defaultdict(set)
    focused=[]
    scanned=0
    dex_count=0
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            for e in z.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",e.filename):continue
                if e.file_size>DEX_MAX:raise ValueError("DEX_SIZE_LIMIT")
                d=Dex(z.read(e.filename))
                dex_count+=1
                for mid,off in method_definitions(d):
                    scanned+=1
                    if scanned>MAX_BODIES:raise ValueError("METHOD_BODY_BOUND")
                    caller=d.method(mid)
                    ins=list(instructions(d,off))
                    if len(ins)>MAX_FOCUSED_BODY_LENGTH and candidate(caller):
                        raise ValueError("FOCUSED_SOURCE_METHOD_TOO_LARGE")
                    found=set()
                    for _,op,w in ins:
                        if op not in INVOKES:continue
                        callee=d.method(w[1])
                        if candidate(callee):found.add(callee)
                    for item in found:rows[item].add(caller)
    if dex_count!=6:
        raise ValueError("PINNED_SIX_DEX_EXPECTED")
    summaries=[{
        "method":method_profile(target),
        "callers":len(callers),
        "caller_hints":[bounded_obfuscated(m) for m in sorted(callers)[:MAX_RESULT_ROWS]],
        "runtime_same_track_proven":False,
    } for target,callers in sorted(rows.items())]
    return {
        "signed_defined_method_bodies_scanned":scanned,
        "target_callee_descriptors":len(summaries),
        "candidate_direct_callers":summaries,
        "callback_dispatch_and_coroutine_resumption_not_modelled":True,
    }


def source_local_witness(apks,primary):
    target={
        ("Lcq7;","i0"),("Lga4;","d"),("Lha4;","f"),
        ("Lha4;","read"),("Lz3f;","a"),("Luiq;","a"),
    }
    found={}
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            for e in z.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",e.filename):continue
                d=Dex(z.read(e.filename))
                for mid,off in method_definitions(d):
                    method=d.method(mid)
                    if (method[0],method[1]) not in target:continue
                    if method in found:raise ValueError("DUPLICATE_METHOD")
                    ins=list(instructions(d,off))
                    direct=[{
                        "method":bounded_obfuscated(d.method(w[1])),
                        "callee_profile":method_profile(d.method(w[1])),
                    } for _,op,w in ins if op in INVOKES and
                        d.method(w[1])[0] in ("Le48;","Lm48;","Lv38;","Lha4;","Lz3f;")]
                    rec={
                        "method":method_profile(method),
                        "instruction_count":len(ins),
                        "focused_source_interface_invokes":direct[:MAX_EVENTS],
                        "exact_current_track_or_decoder_proven":False,
                    }
                    if method[0]=="Lcq7;" and method[1]=="i0":
                        rec["factory_wrapper_constructor_handoffs"] = factory_wrapper_constructor_handoff(d,off)
                        rec["factory_object_returned_field_stores"] = factory_object_returned_field_stores(d,off)
                        # Every matching (DEX-private) field slot has SAME
                        # logical key across splits, unlike raw field index.
                        rec["source_factory_result_to_primary_field"] = concrete_invoke_result_to_field(
                            d,off,"Lcq7;","A",next(iter(primary)))
                    if method[0]=="Lga4;" and method[1]=="d":
                        rec["primary_factory_result_to_source_constructor"]=source_constructor_argument_flow(d,off)
                    found[method]=rec
    if not any(m[0]=="Lcq7;" and m[1]=="i0" for m in found):
        raise ValueError("SOURCE_FACTORY_NOT_FOUND")
    if not any(m[0]=="Lga4;" and m[1]=="d" for m in found):
        raise ValueError("SOURCE_WRAPPER_NOT_FOUND")
    builder=next(v for m,v in found.items() if m[0]=="Lcq7;" and m[1]=="i0")
    handoffs=builder.get("factory_wrapper_constructor_handoffs",[])
    builder["wrapper_constructor_field_stores"]=factory_constructor_parameter_field_stores(apks,handoffs)
    return {
        "focused_source_methods":len(found),
        "method_witnesses":[v for _,v in sorted(found.items())],
        "same_current_track_identity_not_proven":True,
    }


def scan_signed(apks):
    primary=discover_read_slot(apks,reader_method="d")
    secondary=discover_read_slot(apks,reader_method="c")
    if not primary or primary==secondary:raise ValueError("PRIMARY_LE48_FIELD_UNSAFE")
    local=source_local_witness(apks,primary)
    exact=next(row for row in local["method_witnesses"] if
               row["method"]["owner"]=="Lcq7;" and row["method"]["method"]=="i0")
    factory=exact["source_factory_result_to_primary_field"]
    if not any(x["basic_block_register_link_observed"] for x in factory):
        raise ValueError("NO_SIGNED_PRIMARY_FACTORY_REGISTER_LINK")
    wrapper=next(row for row in local["method_witnesses"] if
               row["method"]["owner"]=="Lga4;" and row["method"]["method"]=="d")
    if not any(x["same_basic_block_construction_argument_sites"] for x in
               wrapper["primary_factory_result_to_source_constructor"]):
        raise ValueError("NO_SIGNED_SOURCE_WRAPPER_REGISTER_LINK")
    return {
        "original_signed_apk_count":5,
        "original_signed_dex_count":6,
        "exact_source_factory_basic_block_witness":True,
        "exact_source_interface_return_to_wrapper_constructor_witness":True,
        "source_local_flow":local,
        "six_dex_callers":source_method_callers(apks),
        "no_vendor_apk_modified_or_exported":True,
        "actual_audio_source_for_active_track_identified":False,
        "pre_decoder_prepare_binding_proven":False,
    }


def run():
    if os.environ.get("GITHUB_ACTIONS")!="true":
        raise RuntimeError("SIGNED_PUBLISHER_CI_ONLY")
    with tempfile.TemporaryDirectory(prefix="celikom-pinned-source-obj-handoff-") as td:
        tmp=Path(td)
        original=tmp/"original-signed-unchanged.xapk"
        length,sha=exact.gpr.download(original)
        if length!=60433885 or sha!=exact.ARCHIVE_SHA:
            raise ValueError("SIGNED_APK_HASH_MISMATCH")
        apks=exact.gpr.split_apks(original,tmp)
        if len(apks)!=5:raise ValueError("EXPECTED_FIVE_SPLITS")
        exact.gpr.inspect_publisher(apks)
        report=scan_signed(apks)
    return {
        "verdict":"SIGNED_NATIVE_BASIC_BLOCK_SOURCE_FACTORY_AND_OBFUSCATED_OPEN_WITNESSES",
        "publisher_original":"2026.10.3 #170gpr",
        **report,
        "no_drm_signature_playprotect_workaround":True,
        "no_current_live_audio_or_user_media_access":True,
    }


if __name__=="__main__":
    try:
        print(json.dumps(run(),sort_keys=True,ensure_ascii=False))
    except (RuntimeError,ValueError,OSError,DexError,zipfile.BadZipFile) as exc:
        print(json.dumps({
            "verdict":"SIGNED_SOURCE_FACTORY_LOCAL_FLOW_INCOMPLETE",
            "error_class_only":type(exc).__name__,
            "actual_audio_source_for_active_track_identified":False,
        }))
        sys.exit(2)
