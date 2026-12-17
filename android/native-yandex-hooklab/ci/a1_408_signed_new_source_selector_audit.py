#!/usr/bin/env python3
"""A1-408: bounded, read-only 2025 issuer-signed native source-selection call graph.

Never emits or persists original bytecode, original class/method names, URLs,
track identifiers or a synthetic replacement. Output is finite counters only.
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

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted

SELECTOR = ("LcA9;", "extends",
            "(LcA9;LA14;LtCa;Ljava/lang/Long;JJZLn26;Lnk0;Ljava/lang/String;)V")
SETTER = ("Landroidx/media3/exoplayer/d;", "e", "(LSl6;J)V")
# The signed selector forwards through its LA14 Player wrapper, not directly
# to the concrete d.e method. Exact 2025 signed ABI, already separately audited.
PLAYER_WRAPPER_SETTER = ("LA14;", "e", "(LSl6;J)V")
MEDIA_SOURCE_HOLDER_CTOR = ("LiLb;", "<init>",
    "(LdA9;LgA9;LJI7;LOf6;LFq1;LHy9$a;LPAa;)V")
MAX_TARGET_EDGES = 240
MAX_FIRST_HOP_EDGES = 3200
MAX_SECOND_HOP_EDGES = 6400


def inspect(splits):
    definitions = {}
    selector = None
    dex_count = 0
    # Keep one bounded callgraph from a signed method, not the whole APK.
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1408_DEX_LIMIT")
                dex_count += 1
                dex = audit.Dex(archive.read(entry.filename))
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if code and method == SELECTOR:
                        if selector is not None:
                            raise ValueError("A1408_NON_UNIQUE_SELECTOR")
                        selector = (apk, entry.filename, code)
    if dex_count != 6 or selector is None:
        raise ValueError("A1408_SIGNED_SELECTOR_SHAPE_UNAVAILABLE")

    def calls(where):
        apk, entry, code = where
        with zipfile.ZipFile(apk) as archive:
            dex = audit.Dex(archive.read(entry))
        edges = []
        for _pc, op, words in audit.instructions(dex, code):
            if op in audit.INVOKES:
                edges.append(dex.method(words[1]))
        return edges

    wrapper_definitions=[]
    wrapper_owner_flags=[]
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(archive.read(entry.filename))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    if method==PLAYER_WRAPPER_SETTER:
                        wrapper_definitions.append((apk,entry.filename,flags,code))
                for i in range(dex.class_count):
                    off=dex.class_offset+i*32
                    if dex.descriptor(dex.u32(off))=="LA14;":
                        wrapper_owner_flags.append(dex.u32(off+4))

    # The selector invokes LA14.e. Prove that e has executable code even
    # if LA14 itself is an abstract class, and inspect its one-hop forwarding
    # to the signed ExoPlayer contract. Do not assume hooking abstract stubs
    # reaches an implementation.
    wrapper_forwarding=[]
    for apk,entry,flags,code in wrapper_definitions:
        if not code:continue
        with zipfile.ZipFile(apk) as archive:
            wdex=audit.Dex(archive.read(entry))
        setter_words=wdex.u16(code)
        setter_ins=wdex.u16(code+2)
        formal_position_reg=setter_words-setter_ins+2
        for pc,op,words in audit.instructions(wdex,code):
            if op not in audit.INVOKES:continue
            callee=wdex.method(words[1])
            if callee[2]=="(LSl6;J)V":
                regs=audit.invoke_registers(op,words)
                wrapper_forwarding.append({
                    "signed_exoplayer_target":callee[0].startswith(
                        ("Landroidx/media3/exoplayer/","Landroidx/media3/common/")),
                    "callee_is_exoplayer":callee[0] in (
                        "Landroidx/media3/exoplayer/ExoPlayer;",
                        "Landroidx/media3/exoplayer/d;"),
                    "position_source_reg_matches_formal":(
                        len(regs)==4 and regs[2]==formal_position_reg),
                    "call_opcode":op,
                })
    if len(wrapper_forwarding)>12:
        raise ValueError("A1408_WRAPPER_FORWARDING_LIMIT")
    # Count direct subclasses declaring their own e(LSl6;J): a concrete
    # override would bypass a hook installed on the abstract parent's e.
    subclasses=set()
    override_count=0
    wrapper_descriptor="LA14;"
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(archive.read(entry.filename))
                for i in range(dex.class_count):
                    off=dex.class_offset+i*32
                    owner=dex.descriptor(dex.u32(off))
                    super_index=dex.u32(off+8)
                    if owner!=wrapper_descriptor and super_index!=0xffffffff:
                        if dex.descriptor(super_index)==wrapper_descriptor:
                            subclasses.add(owner)
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    if method[0] in subclasses and method[1:]==PLAYER_WRAPPER_SETTER[1:]:
                        override_count+=1

    # Position semantics must be checked at the actual wrapper Source
    # setter, not guessed from Long/long names. Expose register indices and
    # opcode categories only: no signed payload or any runtime user data.
    apk,entry,code=selector
    with zipfile.ZipFile(apk) as archive:
        dex=audit.Dex(archive.read(entry))
    instructions=list(audit.instructions(dex,code))
    source_calls=[]
    source_constructs=0
    total_registers=dex.u16(code)
    incoming_words=dex.u16(code+2)
    incoming_start=total_registers-incoming_words
    formals=audit.expand_invoke_register_types(
        SELECTOR[0],audit.parse_types(SELECTOR[2]),True)
    formal_map={}
    for word_index,typ in enumerate(formals):
        if typ is not None:
            formal_map[f"formal_{word_index}_{'wide' if typ=='J' else 'object' if typ.startswith('L') else 'primitive'}"]=incoming_start+word_index
    for ordinal,(pc,op,words) in enumerate(instructions):
        if op not in audit.INVOKES:continue
        callee=dex.method(words[1])
        if callee==MEDIA_SOURCE_HOLDER_CTOR:source_constructs+=1
        if callee==PLAYER_WRAPPER_SETTER:
            regs=audit.invoke_registers(op,words)
            if len(regs)!=4:raise ValueError("A1408_WRAPPER_SETTER_ARGS_NOT_FOUR")
            before=instructions[max(0,ordinal-32):ordinal]
            literal_writes=[]
            for old_pc,old_op,old_words in before:
                if old_op==0x18 and old_words[0]>>8==regs[2]:
                    literal_writes.append({
                        "distance_from_setter":pc-old_pc,
                        "is_signed_literal_zero":not any(old_words[1:5]),
                    })
            source_calls.append({
                "position_sink_reg":regs[2],
                "const_wide_position_writes":literal_writes,
                "source_object_reg":regs[1],
                "native_player_reg":regs[0],
                "position_wide_matches_original_arg_4":regs[2]==incoming_start+4,
                "position_wide_matches_original_arg_5":regs[2]==incoming_start+6,
                "local_prior_opcodes_no_data":[x[1] for x in instructions[max(0,ordinal-24):ordinal]],
                "local_prior_pc_distances":[pc-x[0] for x in instructions[max(0,ordinal-12):ordinal]]
            })
    if len(source_calls)!=1 or source_constructs!=1:
        raise ValueError("A1408_SIGNED_SOURCE_CREATOR_DISPATCH_NOT_UNIQUE")

    direct = calls(selector)
    if len(direct) > MAX_TARGET_EDGES:
        raise ValueError("A1408_SELECTOR_EDGE_LIMIT")
    unique = set(direct)

    # Count direct callsite kinds. Treat indirect/unknown as NOT safe for replay.
    direct_setter = sum(target == SETTER for target in direct)
    direct_source_returns = sum(
        m[2].endswith(")LSl6;") for m in direct)
    direct_source_arguments = sum(
        "LSl6;" in m[2].split(")", 1)[0] for m in direct)
    direct_exoplayer_calls = sum(
        m[0] == "Landroidx/media3/exoplayer/d;" for m in direct)

    # Only direct first-hop method definitions are inspected, never recursive
    # arbitrary reachability. Detect whether a publisher original Source can
    # be minted on a synchronous, same-call selection path.
    first_hop = {}
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if code and method in unique:
                        if method in first_hop:
                            raise ValueError("A1408_DUPLICATE_CHILD_DEFINITION")
                        first_hop[method] = (apk, entry.filename, code)
    child_edges = 0
    child_source_returns = 0
    child_native_setters = 0
    second_hop_refs = set()
    for where in first_hop.values():
        edges = calls(where)
        second_hop_refs.update(edges)
        child_edges += len(edges)
        if child_edges > MAX_FIRST_HOP_EDGES:
            raise ValueError("A1408_FIRST_HOP_EDGE_LIMIT")
        child_source_returns += sum(
            m[2].endswith(")LSl6;") for m in edges)
        child_native_setters += sum(m == SETTER for m in edges)

    # A third source-setting edge cannot be inferred merely from a method
    # name. Inspect only the next exact original definitions and their direct
    # invocation references, bound by MAX_SECOND_HOP_EDGES.
    second_hop_refs.difference_update(unique)
    second_hop_definitions = {}
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if code and method in second_hop_refs:
                        if method in second_hop_definitions:
                            raise ValueError("A1408_SECOND_HOP_DEFINITION_CONFLICT")
                        second_hop_definitions[method] = (apk, entry.filename, code)

    second_invokes = 0
    second_native_setters = 0
    second_source_returns = 0
    second_source_arguments = 0
    for where in second_hop_definitions.values():
        edges = calls(where)
        second_invokes += len(edges)
        if second_invokes > MAX_SECOND_HOP_EDGES:
            raise ValueError("A1408_SECOND_HOP_EDGE_LIMIT")
        second_native_setters += sum(target == SETTER for target in edges)
        second_source_returns += sum(
            m[2].endswith(")LSl6;") for m in edges)
        second_source_arguments += sum(
            "LSl6;" in m[2].split(")", 1)[0] for m in edges)

    return {
        "verdict": "A1_408_SOURCE_SELECTOR_READONLY_AUDIT",
        "target_definition_unique": True,
        "signed_dex_count": dex_count,
        "original_selector_direct_invoke_count": len(direct),
        "exact_signed_wrapper_setter_invokes":len(source_calls),
        "exact_signed_source_holder_constructor_invokes":source_constructs,
        "signed_selector_formal_registers":formal_map,
        "signed_position_callsite":source_calls[0],
        "wrapper_owner_declaration_count":len(wrapper_owner_flags),
        "wrapper_is_abstract_or_interface":(
            any(flags&0x600 for flags in wrapper_owner_flags)),
        "wrapper_source_setter_declarations":len(wrapper_definitions),
        "wrapper_source_setter_has_concrete_body":any(
            code!=0 and not flags&0x400
            for _apk,_entry,flags,code in wrapper_definitions),
        "wrapper_forward_source_setter_invokes":wrapper_forwarding,
        "direct_subclasses_of_wrapper":len(subclasses),
        "direct_subclass_e_override_definitions":override_count,
        "original_selector_direct_native_setter_count": direct_setter,
        "original_selector_direct_source_return_count": direct_source_returns,
        "original_selector_direct_source_argument_count": direct_source_arguments,
        "original_selector_direct_exoplayer_call_count": direct_exoplayer_calls,
        "direct_child_definitions": len(first_hop),
        "direct_child_native_setter_invokes": child_native_setters,
        "direct_child_source_returns": child_source_returns,
        "second_hop_definition_count": len(second_hop_definitions),
        "second_hop_native_setter_invokes": second_native_setters,
        "second_hop_source_return_invokes": second_source_returns,
        "second_hop_source_argument_invokes": second_source_arguments,
        "selector_position_semantics_proven": False,
        "active_media_session_binding_proven": False,
        "safe_to_reinvoke_original_selector": False,
        "working_source_switch_proven": False,
        "private_code_or_identifiers_exported": False
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("A1408_EPHEMERAL_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size != audit.PINNED_XAPK_BYTES:
        raise ValueError("A1408_PINNED_XAPK_SIZE")
    if trusted.sha256_file(xapk) != audit.PINNED_XAPK_SHA256:
        raise ValueError("A1408_PINNED_XAPK_HASH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-408-selector-") as temp:
        splits = audit.unbundle_candidate(xapk, Path(temp))
        if len(splits) != 16 or audit.verify_split_set(splits).get(
                "verified_issuer_signed_splits") != 16:
            raise ValueError("A1408_SIGNED_SPLITS_UNAVAILABLE")
        return inspect(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except (OSError, ValueError, RuntimeError, audit.DexError,
            zipfile.BadZipFile) as exc:
        error = str(exc)
        print(json.dumps({
            "verdict": "A1_408_SOURCE_SELECTOR_UNAVAILABLE",
            "error_code": error if re.fullmatch(r"[A-Z0-9_]{1,80}", error) else None,
            "safe_to_reinvoke_original_selector": False
        }, sort_keys=True))
        raise SystemExit(2)
