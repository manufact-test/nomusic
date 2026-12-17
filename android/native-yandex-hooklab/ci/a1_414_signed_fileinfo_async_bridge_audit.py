#!/usr/bin/env python3
"""A1-414: resolve EXACT signed FileInfo upstream state machine and coroutine constructor entry.

Read-only, bounded trace. Emits anonymous hashes and fixed role/shape categories;
never exports original code, names, URL, track/album IDs, media or credentials.
Direct invokes/allocations/ctor linkage are source-level evidence only, not a
selected-song refresh or a guarantee of seamless sound.
"""
from __future__ import annotations
import argparse
from collections import defaultdict, Counter, deque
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
import a1_414_signed_current_mediaitem_reload_audit as base
import a1_414_signed_fileinfo_upstream_audit as upstream

MAX_EDGES=2000000
MAX_CTOR_SITES=50
MAX_NODE_REPORT=50
MAX_METHOD_INVOKES=2000
CONTINUATIONS=("Lkotlin/coroutines/Continuation;",
 "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
 "Lkotlin/coroutines/jvm/internal/SuspendLambda;",
 "Lkotlin/coroutines/jvm/internal/BaseContinuationImpl;")

def field_read_cfg_alias(cfg,source_pc,target_pc,required_reg):
    """Prove one concrete no-overwrite path between exact signed field reads.

    Existence is NOT all-path dominance or a proof of selected runtime Source.
    Return both a clean and an overwritten path flag, fail closed on ambiguity.
    """
    if source_pc not in cfg["by_pc"] or target_pc not in cfg["by_pc"]:
        return {"clean_path_exists":False,"overwritten_path_exists":False,
                "same_dex_method":False}
    stack=[(next_pc,False) for next_pc in cfg["successors"][source_pc]]
    seen=set()
    clean=False
    dirty=False
    while stack:
        pc,was_written=stack.pop()
        if (pc,was_written) in seen:continue
        seen.add((pc,was_written))
        if len(seen)>40000:raise ValueError("A1414_ALIAS_CFG_BOUND")
        if pc==target_pc:
            if was_written:dirty=True
            else:clean=True
            continue
        op,words=cfg["by_pc"][pc]
        now=was_written or audit.written_register(op,words)==required_reg
        for successor in cfg["successors"].get(pc,()):
            stack.append((successor,now))
    return {"clean_path_exists":clean,"overwritten_path_exists":dirty,
            "same_dex_method":True}


def category_descriptor(desc):
    if desc in CONTINUATIONS or "Continuation;" in desc:
        return "CONTINUATION"
    if desc.endswith("CoroutineScope;") or desc.endswith("CoroutineContext;"):
        return "COROUTINE_SCOPE_OR_CONTEXT"
    if desc=="Ljava/lang/String;":
        return "STRING"
    if desc in ("I","J","Z","F","D","B","S"):
        return "PRIMITIVE"
    if desc=="LOf6;":
        return "SIGNED_MEDIA_ITEM"
    if desc=="LtCa;":
        return "SIGNED_TRACK_WRAPPER"
    if desc=="Lru/yandex/music/data/audio/o;":
        return "SIGNED_TRACK_MODEL"
    if desc=="Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;":
        return "REAL_FILEINFO_API"
    if desc in ("LSl6;","LiLb;"):
        return "EXOPLAYER_SOURCE"
    if desc in base.PLAYER_ROOTS:
        return "EXOPLAYER"
    if desc=="Landroid/media/session/MediaSession;":
        return "MEDIASESSION"
    if "FileInfoDto;" in desc:
        return "FILEINFO_DTO"
    if desc.startswith("Lkotlin/") or desc.startswith("Lkotlinx/"):
        return "KOTLIN_RUNTIME"
    if desc.startswith("Ljava/") or desc.startswith("Landroid/"):
        return "FRAMEWORK_OR_JAVA"
    return "UNKNOWN_SIGNED_TYPE"

def owner_method_role(method):
    if method[1]=="invokeSuspend":
        return "INVOKE_SUSPEND"
    if method[1]=="invoke":
        return "INVOKE"
    if method[1]=="resumeWith":
        return "RESUME_WITH"
    if method[1]=="run":
        return "RUN"
    if method[1]=="<init>":
        return "CONSTRUCTOR"
    if method[1]=="create":
        return "CREATE"
    if method[1]=="call":
        return "CALL"
    if method[1] in ("getFileInfo","get","post","send","execute","launch","async","withContext"):
        return "NAMED_ASYNC_OR_API_CALL"
    if method[0]==base.FILEINFO:
        return "FILEINFO_API_CALL"
    return "OBFUSCATED_OR_OTHER"

def concrete_class_relations(dex):
    parents={}
    for i in range(dex.class_count):
        baseoff=dex.class_offset+i*32
        owner=dex.descriptor(dex.u32(baseoff))
        edges=[]
        sup=dex.u32(baseoff+8)
        if sup!=0xffffffff:
            edges.append(dex.descriptor(sup))
        interfaces_off=dex.u32(baseoff+12)
        if interfaces_off:
            size=dex.u32(interfaces_off)
            if size>128:raise ValueError("A1414_INTERFACE_PARENT_LIMIT")
            for j in range(size):
                edges.append(dex.descriptor(dex.u16(interfaces_off+4+j*2)))
        parents[owner]=edges
    return parents


def signed_is_subtype(owner, target, relations):
    if owner==target:return True
    seen=set()
    todo=[owner]
    while todo:
        current=todo.pop()
        if current in seen:continue
        seen.add(current)
        if len(seen)>256:
            raise ValueError("A1414_CLASS_ANCESTRY_LIMIT")
        for parent in relations.get(current,()):
            if parent==target:return True
            if parent not in seen:todo.append(parent)
    return False


def previous_cfg_register_writers(cfg,target_pc,reg):
    """Enumerate all reaching DEX register definitions, not nearest by text."""
    predecessors=defaultdict(set)
    for source,targets in cfg["successors"].items():
        for dest in targets:
            predecessors[dest].add(source)
    pending=list(predecessors.get(target_pc,()))
    visited=set()
    writers=[]
    while pending:
        pc=pending.pop()
        if pc in visited:continue
        visited.add(pc)
        if len(visited)>20000:raise ValueError("A1414_CFG_DEF_USE_BOUND")
        op,words=cfg["by_pc"][pc]
        if audit.written_register(op,words)==reg:
            entry={"pc":pc,"opcode_family":"FIELD_READ" if
                   op in (0x52,0x54,0x60,0x62) else
                   "MOVE_OR_CONST" if op in (0x01,0x02,0x03,0x07,0x08,0x09,0x12,0x13,0x14) else
                   "OTHER_ASSIGNMENT"}
            if op in (0x52,0x54,0x60,0x62) and len(words)>1:
                field=audit.field_id(cfg["dex"],words[1])
                entry["field_role"]=category_descriptor(field[2])
                entry["field_token"]=base.token(field)
            writers.append(entry)
            if len(writers)>60:raise ValueError("A1414_CFG_WRITER_COUNT_BOUND")
        else:
            pending.extend(predecessors.get(pc,()))
    return {"writer_count":len(writers),
            "writers":sorted(writers,key=lambda x:x["pc"])}


def field_reads_writes(dex,code):
    reads=Counter();writes=Counter()
    for _pc,op,words in audit.instructions(dex,code):
        if 0x52<=op<=0x58 or 0x60<=op<=0x66:
            reads[category_descriptor(audit.field_id(dex,words[1])[2])]+=1
        elif 0x59<=op<=0x5f or 0x67<=op<=0x6d:
            writes[category_descriptor(audit.field_id(dex,words[1])[2])]+=1
    return dict(sorted(reads.items())),dict(sorted(writes.items()))

def class_parents(dex):
    out={}
    for i in range(dex.class_count):
        pos=dex.class_offset+i*32
        owner=dex.descriptor(dex.u32(pos))
        sup=dex.u32(pos+8)
        out[owner]=dex.descriptor(sup) if sup!=0xffffffff else None
    return out

def inspect(splits):
    definitions={}
    reverse=defaultdict(set)
    ctor_invokers=defaultdict(set)
    fileinfo_callers=set()
    owner_super={}
    relations={}
    count=0;edges=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",ent.filename):continue
                count+=1
                dex=audit.Dex(archive.read(ent.filename))
                owner_super.update(class_parents(dex))
                relations.update(concrete_class_relations(dex))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    definitions[method]=(dex,flags,code)
                    invokes=0
                    for _pc,op,words in audit.instructions(dex,code):
                        if op not in audit.INVOKES:continue
                        invokes+=1
                        if invokes>MAX_METHOD_INVOKES:raise ValueError("A1414_ASYNC_METHOD_EDGE_LIMIT")
                        callee=dex.method(words[1])
                        reverse[callee].add(method)
                        edges+=1
                        if edges>MAX_EDGES:raise ValueError("A1414_ASYNC_GLOBAL_EDGE_LIMIT")
                        if callee[0]==base.FILEINFO:fileinfo_callers.add(method)
                        if callee[1]=="<init>" and callee[0].startswith("L"):
                            ctor_invokers[callee[0]].add(method)
    if count!=6 or len(fileinfo_callers)!=1:
        raise ValueError("A1414_ASYNC_SIGNED_FILEINFO_CALLER_UNEXPECTED")

    seen=set();depths={}
    frontier=deque((m,0) for m in fileinfo_callers)
    while frontier:
        m,depth=frontier.popleft()
        if m in seen:continue
        seen.add(m);depths[m]=depth
        if depth>=6:continue
        for parent in reverse.get(m,()):
            frontier.append((parent,depth+1))
        if len(seen)>50:raise ValueError("A1414_ASYNC_UPSTREAM_TOO_MANY")
    # Coroutine invokeSuspend has no direct app-level caller. Its freshly
    # allocated state-machine class is scheduled through constructor + invoke;
    # walk those edges separately, never promote them to a selected Source.
    construction_closure=set()
    construction_depth={}
    construction_queue=deque((method,0) for method in seen)
    while construction_queue:
        method,depth=construction_queue.popleft()
        if method in construction_closure or depth>5:continue
        construction_closure.add(method)
        construction_depth[method]=depth
        if len(construction_closure)>256:
            raise ValueError("A1414_ASYNC_CONSTRUCTION_CLOSURE_BOUND")
        for parent in reverse.get(method,()):
            if parent not in construction_closure:
                construction_queue.append((parent,depth+1))
        if method[1] in ("invokeSuspend","create","invoke"):
            for creator in ctor_invokers.get(method[0],()):
                if creator not in construction_closure:
                    construction_queue.append((creator,depth+1))
    creator_rows=[]
    for method in sorted(construction_closure-seen,
                         key=lambda k:(construction_depth[k],base.token(k))):
        dex,flags,code=definitions[method]
        direct=Counter()
        for _pc,op,words in audit.instructions(dex,code):
            if op not in audit.INVOKES:continue
            call=dex.method(words[1])
            if call==base.SIGNED_SELECTOR:direct["SIGNED_SELECTOR"]+=1
            if call==base.SOURCE_SETTER:direct["SIGNED_SOURCE_SETTER"]+=1
            if call[0]==base.FILEINFO:direct["REAL_FILEINFO"]+=1
            if base.typed_item_abi(call):direct["ITEM_TYPED_PLAYER"]+=1
            if call[0]=="LiLb;" and call[1]=="<init>":direct["NEW_SIGNED_SOURCE"]+=1
            if call[1] in ("onPlayFromMediaId","onPrepareFromMediaId"):
                direct["MEDIA_SESSION_RELOAD"]+=1
        args=audit.parse_types(method[2])
        read,write=field_reads_writes(dex,code)
        creator_rows.append({
            "token":base.token(method),
            "constructor_or_direct_upstream_depth":construction_depth[method],
            "role":owner_method_role(method),
            "arg_roles":[category_descriptor(x) for x in args],
            "owner_super_role":category_descriptor(owner_super.get(method[0]) or ""),
            "field_read_types":read,
            "field_write_types":write,
            "direct_audio_control_edges":dict(sorted(direct.items())),
            "is_newly_connected_to_exact_track_wrapper":
                "LtCa;" in method[2] or read.get("SIGNED_TRACK_WRAPPER",0)>0,
        })
    rows=[]
    for method in sorted(seen,key=lambda k:(depths[k],base.token(k))):
        dex,flags,code=definitions[method]
        invokes=[];direct_roles=Counter()
        for _pc,op,words in audit.instructions(dex,code):
            if op not in audit.INVOKES:continue
            call=dex.method(words[1])
            direct_roles[owner_method_role(call)]+=1
            if call[0]==base.FILEINFO: direct_roles["TRUE_FILEINFO_DIRECT"]+=1
        read,write=field_reads_writes(dex,code)
        owner=method[0]
        ctor_calls=ctor_invokers.get(owner,set())
        ctor_roles=Counter(owner_method_role(x) for x in ctor_calls)
        params=audit.parse_types(method[2])
        rows.append({
            "token":base.token(method),
            "upstream_depth":depths[method],
            "role":owner_method_role(method),
            "is_abstract":bool(flags&0x400),
            "is_static":bool(flags&0x8),
            "method_arg_types":[category_descriptor(x) for x in params],
            "returns":category_descriptor(method[2].split(")")[-1]),
            "owner_superclass":category_descriptor(owner_super.get(owner) or ""),
            "owner_superclass_is_kotlin_continuation":(
                owner_super.get(owner) in CONTINUATIONS),
            "direct_invoke_roles":dict(sorted(direct_roles.items())),
            "field_read_types":read,
            "field_write_types":write,
            "same_owner_constructor_caller_count":len(ctor_calls),
            "same_owner_constructor_caller_kinds":dict(sorted(ctor_roles.items())),
            "same_owner_constructor_callers_with_signed_mediaitem":
                sum("LOf6;" in x[2] for x in ctor_calls),
            "same_owner_constructor_callers_with_signed_track":
                sum("LtCa;" in x[2] or "Lru/yandex/music/data/audio/o;" in x[2] for x in ctor_calls),
            "same_owner_constructor_callers_with_current_session":
                sum("MediaSession;" in x[2] for x in ctor_calls),
            "direct_upstream_caller_tokens":[base.token(x) for x in sorted(reverse.get(method,()))[:MAX_CTOR_SITES]],
        })
    # Two discovered concrete coroutine/owner candidates carry original
    # TrackWrapper + current MediaItem + source-shaped fields. Compare exact
    # field references and direct register receivers before any hook design.
    focus={"d95ba9e2c0c79179","954e24276250dbd0"}
    focused=[]
    for method,(dex,flags,code) in definitions.items():
        marker=base.token(method)
        if marker not in focus:continue
        regs=dex.u16(code)
        incoming=dex.u16(code+2)
        this_reg=None if flags&0x8 else regs-incoming
        ins=list(audit.instructions(dex,code))
        important={"SIGNED_TRACK_WRAPPER","SIGNED_MEDIA_ITEM","EXOPLAYER_SOURCE"}
        reads=[];field_types=Counter()
        for ordinal,(pc,op,words) in enumerate(ins):
            if op not in (0x54,0x52,0x62,0x60):
                continue
            if len(words)<2:continue
            field=audit.field_id(dex,words[1])
            role=category_descriptor(field[2])
            if role not in important:continue
            receiver=(words[0]>>12)&0x0f if op in (0x54,0x52) else None
            if op in (0x54,0x52):
                dest=(words[0]>>8)&0x0f
            else:
                dest=(words[0]>>8)&0xff
            field_types[role]+=1
            reads.append({
                "pc":pc,
                "role":role,
                "field_token":base.token(field),
                "field_owner_is_method_owner":field[0]==method[0],
                "receiver_is_exact_this":receiver is not None and receiver==this_reg,
                "register_destination":dest,
                "receiver_register":receiver,
                "related_typed_calls_in_next_8_instructions":[
                    {"callee_token":base.token(dex.method(nwords[1])),
                     "type":category_descriptor(dex.method(nwords[1])[2].split(")")[-1])}
                    for _,nop,nwords in ins[ordinal+1:ordinal+9]
                    if nop in audit.INVOKES and
                        any(typ in dex.method(nwords[1])[2]
                            for typ in ("LtCa;","LOf6;","LSl6;","LiLb;"))
                ][:4],
            })
        field_flow={}
        if marker=="d95ba9e2c0c79179":
            cfg=audit.build_dex_control_flow(dex,code)
            cfg["dex"]=dex
            source_to_item=field_read_cfg_alias(cfg,11,82,8)
            item_to_track=field_read_cfg_alias(cfg,82,122,2)
            item_to_async_track=field_read_cfg_alias(cfg,82,229,2)
            field_by_pc={x["pc"]:x for x in reads}
            field_flow={
                "captured_source_to_item":source_to_item,
                "item_to_track_wrapper":item_to_track,
                "item_to_async_track_wrapper":item_to_async_track,
                "item_register_writers_at_first_track_read":
                    previous_cfg_register_writers(cfg,122,2),
                "item_to_track_container_conversion_receipt":
                    (lambda current_ins: (
                        {"pc95_opcode":current_ins[0][1] if current_ins else -1,
                         "previous_invoke_method_token":
                            base.token(dex.method(current_ins[1][2][1]))
                            if current_ins and current_ins[1][1] in audit.INVOKES
                            else None,
                         "previous_invoke_parameter_roles":
                            [category_descriptor(x) for x in
                                audit.parse_types(dex.method(current_ins[1][2][1])[2])]
                            if current_ins and current_ins[1][1] in audit.INVOKES
                            else [],
                         "previous_invoke_return_role":
                            category_descriptor(dex.method(current_ins[1][2][1])[2].split(")")[-1])
                            if current_ins and current_ins[1][1] in audit.INVOKES
                            else None,
                         "previous_invoke_argument_registers":
                            audit.invoke_registers(
                                current_ins[1][1],current_ins[1][2])
                            if current_ins and current_ins[1][1] in audit.INVOKES
                            else [],
                         "passed_prior_mediaitem_register_2_cleanly":
                            field_read_cfg_alias(cfg,82,current_ins[1][0],2)
                            if current_ins and current_ins[1][1] in audit.INVOKES
                            else {},
                         "return_register_2_after_original_invoke":
                            current_ins[0][1]==0x0c and
                            ((current_ins[0][2][0]>>8)&0xff)==2
                            if current_ins else False,
                        }
                    ))(next((
                        (ins[i],ins[i-1])
                        for i in range(1,len(ins)) if ins[i][0]==95
                    ),None)),
                "item_register_writers_at_async_track_read":
                    previous_cfg_register_writers(cfg,229,2),
                "source_field_reread_is_same_field_reference":
                    field_by_pc.get(11,{}).get("field_token")==
                    field_by_pc.get(403,{}).get("field_token"),
                "source_item_track_are_single_runtime_selected_objects_proven":False,
            }
        invokes=[]
        for _pc,op,words in ins:
            if op not in audit.INVOKES:continue
            callee=dex.method(words[1])
            params=audit.parse_types(callee[2])
            roles=[category_descriptor(p) for p in params]
            if any(r in important for r in roles) or category_descriptor(callee[2].split(")")[-1]) in important:
                invokes.append({
                    "callee_token":base.token(callee),
                    "owner_role":category_descriptor(callee[0]),
                    "parameter_roles":roles,
                    "return_role":category_descriptor(callee[2].split(")")[-1]),
                    "is_source_factory_constructor":callee[0]=="LiLb;" and callee[1]=="<init>",
                    "is_source_selector":callee==base.SIGNED_SELECTOR,
                    "is_original_player_setter":callee==base.SOURCE_SETTER,
                })
        focused.append({
            "token":marker,
            "instance_field_receivers_from_same_this":{
                role:sum(1 for x in reads if x["role"]==role and x["receiver_is_exact_this"])
                for role in sorted(important)},
            "typed_field_reads":reads[:40],
            "source_item_track_cfg_alias_evidence":field_flow,
            "typed_direct_invokes":invokes[:40],
            "bounded_all_selected_fields":len(reads)<=40,
            "bounded_all_selected_invokes":len(invokes)<=40,
        })
    if len(focused)!=2:
        raise ValueError("A1414_ASYNC_FOCUSED_OWNER_SIGNATURE_DRIFT")
    # Trace the concrete signed downstream calls from the source-backed
    # coroutine, rather than assuming a FileInfo/API or source setter.
    downstream_tokens={
        "d95ba9e2c0c79179",
        "954e24276250dbd0",
        "ffd7144f322f2583",
        "9ef7c74bde2c482e",
        "1b9d42c7d3bffbdb",
        "81f447cbe9ccc367",
        "b341fb149caf24c4",
        "e82ee2d2649ba15b",
        "76a3d37849903c04",
    }
    # Reuse actual signed method bodies already collected in this pass.
    import a1_414_signed_item_fileinfo_reachability_audit as reach
    forward_definitions={m:(dex,code) for m,(dex,flags,code) in definitions.items()}
    forwarded=[]
    for m in definitions:
        tk=base.token(m)
        if tk not in downstream_tokens:continue
        report=reach.bounded_forward(
            m,forward_definitions,depth=6,limit=1200)
        forwarded.append({
            "token":tk,
            "source_or_fileinfo_boundaries":report,
        })
    missing_downstream_tokens=sorted(
        downstream_tokens-{r["token"] for r in forwarded})
    dynamic_dispatch_candidates=[]
    d95=next((m for m in definitions if base.token(m)=="d95ba9e2c0c79179"),None)
    if d95 is None:raise ValueError("A1414_SOURCE_COROUTINE_GONE")
    dex,flags,code=definitions[d95]
    for _pc,op,words in audit.instructions(dex,code):
        if op not in audit.INVOKES:continue
        ref=dex.method(words[1])
        if base.token(ref) not in missing_downstream_tokens:continue
        implementors=[
            method for method in definitions
            if method[1:]==ref[1:] and method[0]!=ref[0]
            and signed_is_subtype(method[0],ref[0],relations)
        ]
        if len(implementors)>48:
            raise ValueError("A1414_FILEINFO_INTERFACE_IMPL_BOUND")
        profiles=[]
        for impl in implementors:
            report=reach.bounded_forward(
                impl,forward_definitions,depth=7,limit=1800)
            profiles.append({
                "token":base.token(impl),
                "forward_boundaries":report,
                "same_signature_virtual_candidate_not_runtime_dispatch":True,
            })
        dynamic_dispatch_candidates.append({
            "interface_call_token":base.token(ref),
            "exact_parameter_roles":[category_descriptor(x)
                for x in audit.parse_types(ref[2])],
            "interface_declaring_owner_class_defined":ref[0] in relations,
            "implementation_count":len(profiles),
            "implementations":profiles,
        })
    # Missing bodies are often interface/virtual references. Do not equate
    # their absence with a negative call path. The next audit resolves them
    # through signed class ancestry and dispatch overrides.
    shared_fields={}
    for role in ("SIGNED_TRACK_WRAPPER","SIGNED_MEDIA_ITEM","EXOPLAYER_SOURCE"):
        sets=[{x["field_token"] for x in target["typed_field_reads"] if x["role"]==role}
              for target in focused]
        shared_fields[role]=len(sets[0].intersection(sets[1]))
    return {
        "verdict":"A1414_REAL_FILEINFO_ASYNC_ENTRY_PROVENANCE_CATEGORIES_ONLY",
        "focused_owner_field_and_call_signatures":focused,
        "source_coroutine_downstream_callgraph":forwarded,
        "typed_downstream_missing_direct_bodies":missing_downstream_tokens,
        "exact_signed_interface_dispatch_candidates":dynamic_dispatch_candidates,
        "shared_exact_field_reference_counts":shared_fields,
        "same_selected_player_period_and_continuous_audio_proven":False,
        "dex_count":count,
        "true_fileinfo_direct_caller_count":len(fileinfo_callers),
        "async_upstream_node_count":len(rows),
        "state_machine_roles":rows,
        "constructor_and_invoke_parent_count":len(creator_rows),
        "constructor_parent_profiles":creator_rows,
        "any_constructor_parent_with_direct_source_selector":any(
            r["direct_audio_control_edges"].get("SIGNED_SELECTOR",0)>0
            for r in creator_rows),
        "any_constructor_parent_with_direct_new_source":any(
            r["direct_audio_control_edges"].get("NEW_SIGNED_SOURCE",0)>0
            for r in creator_rows),
        "code_or_media_exported":False,
        "same_current_mediaitem_and_gapless_source_refetch_proven":False,
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    xapk=args.xapk
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_ASYNC_PRIVATE_CI_ONLY")
    if (not xapk.is_file() or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES or
        trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_ASYNC_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-async-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if len(splits)!=16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16:
            raise ValueError("A1414_ASYNC_SIGNED_SPLITS_UNAVAILABLE")
        result=inspect(splits)
    print("A1414_SIGNED_ASYNC_BRIDGE="+json.dumps(result,sort_keys=True))

if __name__=="__main__":
    main()
