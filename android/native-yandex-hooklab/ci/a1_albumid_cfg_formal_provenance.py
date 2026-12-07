#!/usr/bin/env python3
"""Must-origin CFG for the ten signed original @albumId API callsites.

Preserve ONLY formal original Album/Track-to-field lineage on every possible
branch. Unknown writes, exception handlers, alias disagreements and unsupported
control flow are fail-closed. A semantic API @albumId parameter is NOT proof
that the source is the current playback Track/Album/edition.
"""
from collections import deque
from a1_trackid_cfg_track_alias import (
    _successors, WIDE_WRITERS, IF_BRANCHES, GOTOS, SWITCHES, TERMINATORS
)

ALBUM="Lru/yandex/music/data/audio/Album;"
TRACK="Lru/yandex/music/data/audio/o;"
ID_TYPES={"Ljava/lang/String;","Ljava/lang/Long;",
          "Ljava/lang/Integer;","J","I"}
MAX_REGISTERS=256
MAX_INSTRUCTIONS=768
MAX_RELAXATIONS=15000
SAFE_NO_WRITE = IF_BRANCHES|GOTOS|SWITCHES|TERMINATORS|set(
    list(range(0x4b,0x52)) + list(range(0x59,0x60))
    + list(range(0x67,0x6e)) + list(range(0x6e,0x79))
    + [0x00,0x24,0x25,0x26,0x1d,0x1e,0xfa,0xfb,0xfc,0xfd])

# Signed Dalvik has distinct destination shapes. The pre-existing generic
# audit helper masks most destinations to four bits and must not be used for
# 23x/21c/22b destination-vAA opcodes with registers above v15.
DESTINATION_8 = (set(range(0x2d,0x32)) | set(range(0x44,0x4b))
                 | set(range(0x60,0x67)) | set(range(0x90,0xb0))
                 | set(range(0xd8,0xe3)))
def exact_written_register(op,words,audit):
    # 11n const/4 uses vA in the high nibble, NOT the whole high byte.
    # 11n const/4 and the listed 22c/12x destinations use vA nibble.
    if op==0x12 or op in (0x20,0x21,0x23,0x52,0x53,0x54,0x55,0x56,0x57,0x58,0x8f,0xcf):
        return (words[0]>>8)&15
    # 21c const-method-handle/type have an eight-bit vAA destination.
    if op in (0xfe,0xff):
        return (words[0]>>8)&255
    if op in (0x24,0x25):
        return None  # filled-new-array has ONLY an invoke-style result
    if op in DESTINATION_8:
        return (words[0]>>8)&255
    return audit.written_register(op,words)

def must_original_album_field(dex,caller,flags,off,ins,call_index,arg_reg,
                              audit,move_object):
    if (arg_reg is None or call_index<0 or call_index>=len(ins)
            or not ins or len(ins)>MAX_INSTRUCTIONS
            or dex.u16(off+6)!=0):
        return "CFG_UNSUPPORTED_BOUNDARY"
    size,params=dex.u16(off),dex.u16(off+2)
    if not 0<params<=size<=MAX_REGISTERS or not 0<=arg_reg<size:
        return "CFG_INVALID_REGISTER_WINDOW"
    graph=_successors(ins)
    if graph is None:
        return "CFG_UNSUPPORTED_CONTROL_FLOW"
    start=[""]*size
    cursor=size-params
    if not flags&0x8:
        # A this receiver is not the selected original Track by definition.
        cursor+=1
    formals=audit.parse_types(caller[2])
    if sum(t==ALBUM for t in formals)>1 or sum(t==TRACK for t in formals)>1:
        return "CFG_AMBIGUOUS_MODEL_FORMALS"
    for typ in formals:
        if cursor>=size:
            return "CFG_INVALID_FORMAL_LAYOUT"
        if typ==ALBUM:start[cursor]="ALBUM_FORMAL"
        if typ==TRACK:start[cursor]="TRACK_FORMAL"
        cursor+=2 if typ in ("J","D") else 1
    if cursor!=size:
        return "CFG_FORMAL_LAYOUT_MISMATCH"
    states={0:tuple(start)}
    todo=deque([0])
    count=0
    while todo:
        i=todo.popleft()
        count+=1
        if count>MAX_RELAXATIONS:
            return "CFG_BUDGET_EXCEEDED"
        _pc,op,words=ins[i]
        tags=list(states[i])
        moved=move_object(op,words)
        if moved is not None:
            dst,src=moved
            if dst>=size or src>=size:return "CFG_MOVE_REGISTER_INVALID"
            tags[dst]=tags[src]
        elif op==0x54:
            dst=(words[0]>>8)&15
            receiver=(words[0]>>12)&15
            if dst>=size or receiver>=size:return "CFG_FIELD_REGISTER_INVALID"
            owner,_name,typ=audit.field_id(dex,words[1])
            tag=tags[receiver]
            if owner==TRACK and typ==ALBUM and tag=="TRACK_FORMAL":
                tags[dst]="ALBUM_FROM_TRACK_FORMAL"
            elif owner==ALBUM and typ in ID_TYPES and tag=="ALBUM_FORMAL":
                tags[dst]="ALBUM_FIELD_FROM_FORMAL"
            elif owner==ALBUM and typ in ID_TYPES and tag=="ALBUM_FROM_TRACK_FORMAL":
                tags[dst]="ALBUM_FIELD_FROM_TRACK_FORMAL"
            elif owner==TRACK and typ in ID_TYPES and tag=="TRACK_FORMAL":
                tags[dst]="TRACK_FIELD_FROM_FORMAL_NOT_ALBUM_ID"
            else:
                tags[dst]=""
        elif op==0x1f: # check-cast retains the exact object
            pass
        else:
            written=exact_written_register(op,words,audit)
            if written is not None:
                if written>=size:return "CFG_WRITE_REGISTER_INVALID_OPCODE_%02X"%op
                tags[written]=""
                if op in WIDE_WRITERS and written+1<size:
                    tags[written+1]=""
            elif op not in SAFE_NO_WRITE:
                # Any unknown opcode may overwrite a register; do not infer
                # an original Album reference through an unhandled operation.
                tags=[""]*size
        state=tuple(tags)
        for nxt in graph[i]:
            old=states.get(nxt)
            merged=state if old is None else tuple(
                x if x==y else "" for x,y in zip(old,state))
            if old!=merged:
                states[nxt]=merged
                todo.append(nxt)
    found=states.get(call_index)
    if found is None:
        return "CFG_API_CALL_UNREACHABLE"
    result=found[arg_reg]
    if result in ("ALBUM_FIELD_FROM_FORMAL","ALBUM_FIELD_FROM_TRACK_FORMAL"):
        return "CFG_"+result+"_NOT_CURRENT_SOURCE"
    if result=="TRACK_FIELD_FROM_FORMAL_NOT_ALBUM_ID":
        return "CFG_FORMAL_TRACK_FIELD_ONLY_NOT_ALBUM_ID"
    return "CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED"




def class_relations_for_dex(dex):
    """Build only descriptor-to-super/interface edges; never serialize them."""
    relations={}
    for class_index in range(dex.class_count):
        base=dex.class_offset+class_index*32
        owner=dex.descriptor(dex.u32(base))
        direct=set()
        superclass=dex.u32(base+8)
        if superclass not in (0,0xffffffff):
            direct.add(dex.descriptor(superclass))
        interfaces_off=dex.u32(base+12)
        if interfaces_off:
            count=dex.u32(interfaces_off)
            if count>256:
                raise ValueError("SIGNED_CLASS_INTERFACE_LIMIT")
            dex.bounds(interfaces_off,4+2*count)
            for i in range(count):
                direct.add(dex.descriptor(dex.u16(interfaces_off+4+2*i)))
        relations[owner]=direct
    return relations


def _is_assignable_to(owner,target,relations,seen=None):
    if owner==target:
        return True
    if seen is None:
        seen=set()
    if owner in seen or len(seen)>=16:
        return False
    seen.add(owner)
    return any(_is_assignable_to(parent,target,relations,seen)
               for parent in relations.get(owner,()))


def diagnose_original_album_argument(dex,caller,flags,off,ins,call_index,arg_reg,
                                     audit,move_object,caller_role="OTHER_CALLER",
                                     source_roles=None,class_relations=None):
    """Emit only finite, non-sensitive origin categories for one signed @albumId callsite.

    This is a may-origin explanation, not a proof or admission. Branches union
    possible origins; the existing must-origin verifier remains authoritative.
    No vendor member names, descriptors, strings, values or bytes are emitted.
    """
    base = {
        "caller_role": caller_role,
        "formal_counts": {"album": 0, "track": 0, "string": 0, "other": 0},
        "formal_type_roles": [],
        "caller_layer": "OTHER",
        "implicit_this_role": "NONE",
        "branch_instruction_count": 0,
        "switch_instruction_count": 0,
        "origin_categories": [],
        "unknown_opcode_effects": [],
        "try_item_count": 0,
        "boundary_reason": None,
    }
    def stopped(reason):
        row=dict(base)
        row["boundary_reason"]=reason
        return row
    owner=caller[0]
    if owner in (source_roles or {}):
        base["caller_layer"]="KNOWN_SOURCE_ROLE"
    elif owner==ALBUM:
        base["caller_layer"]="ALBUM_MODEL"
    elif owner==TRACK:
        base["caller_layer"]="TRACK_MODEL"
    elif owner.startswith("Lru/yandex/music/data/audio/"):
        base["caller_layer"]="PUBLISHER_AUDIO_DATA"
    elif owner.startswith("Lcom/yandex/music/shared/player/"):
        base["caller_layer"]="PUBLISHER_PLAYER"
    elif owner.startswith("Lcom/yandex/"):
        base["caller_layer"]="PUBLISHER_YANDEX"
    elif owner.startswith("Lkotlin/"):
        base["caller_layer"]="KOTLIN_RUNTIME"
    elif owner.startswith("Landroid/"):
        base["caller_layer"]="ANDROID"
    if arg_reg is None:
        return stopped("ARGUMENT_REGISTER_UNAVAILABLE")
    if call_index<0 or call_index>=len(ins):
        return stopped("CALLSITE_INDEX_INVALID")
    if not ins or len(ins)>MAX_INSTRUCTIONS:
        return stopped("METHOD_INSTRUCTION_LIMIT")
    size,params=dex.u16(off),dex.u16(off+2)
    if not 0<params<=size<=MAX_REGISTERS or not 0<=arg_reg<size:
        return stopped("REGISTER_WINDOW_INVALID")
    base["try_item_count"]=dex.u16(off+6)
    if base["try_item_count"]!=0:
        return stopped("TRY_CATCH_HANDLER_PRESENT")
    graph=_successors(ins)
    if graph is None:
        return stopped("CONTROL_FLOW_UNSUPPORTED")
    start=[frozenset({"UNINITIALIZED"}) for _ in range(size)]
    cursor=size-params
    if not flags&0x8:
        if caller[0]==ALBUM:
            this_role="ALBUM_THIS"
        elif class_relations and _is_assignable_to(caller[0],ALBUM,class_relations):
            this_role="ALBUM_SUBTYPE_THIS"
        elif caller[0]==TRACK:
            this_role="TRACK_THIS"
        elif class_relations and _is_assignable_to(caller[0],TRACK,class_relations):
            this_role="TRACK_SUBTYPE_THIS"
        else:
            this_role="OTHER_THIS"
        base["implicit_this_role"]=this_role
        start[cursor]=frozenset({this_role})
        cursor+=1
    formals=audit.parse_types(caller[2])
    album_refs={"ALBUM_THIS","ALBUM_SUBTYPE_THIS","ALBUM_OBJECT_FROM_TRACK"}
    track_refs={"TRACK_THIS","TRACK_SUBTYPE_THIS"}
    for formal_index,typ in enumerate(formals):
        if cursor>=size:
            return stopped("FORMAL_LAYOUT_INVALID")
        if typ==ALBUM:
            label="ALBUM_FORMAL_%d"%formal_index
            album_refs.add(label)
            base["formal_counts"]["album"]+=1
            type_role="ALBUM_MODEL"
        elif typ==TRACK:
            label="TRACK_FORMAL_%d"%formal_index
            track_refs.add(label)
            base["formal_counts"]["track"]+=1
            type_role="TRACK_MODEL"
        elif typ=="Ljava/lang/String;":
            label="STRING_FORMAL_%d"%formal_index
            base["formal_counts"]["string"]+=1
            type_role="STRING"
        else:
            label="OTHER_FORMAL_%d"%formal_index
            base["formal_counts"]["other"]+=1
            if typ=="Ljava/lang/Object;":
                type_role="JAVA_OBJECT"
            elif typ.startswith("Lru/yandex/music/data/audio/"):
                type_role="PUBLISHER_AUDIO_MODEL"
            elif typ.startswith("Lcom/yandex/music/shared/player/"):
                type_role="PUBLISHER_PLAYER_MODEL"
            elif typ.startswith("Lcom/yandex/"):
                type_role="PUBLISHER_YANDEX_MODEL"
            elif typ.startswith("Lkotlin/"):
                type_role="KOTLIN_RUNTIME"
            elif typ.startswith("Landroid/"):
                type_role="ANDROID_OBJECT"
            elif typ.startswith(("L","[")):
                type_role="OTHER_REFERENCE"
            elif typ in ("Z","B","C","S","I","J","F","D"):
                type_role="PRIMITIVE"
            else:
                type_role="OTHER"
        base["formal_type_roles"].append({
            "index":formal_index,"role":type_role,
            "reference":typ.startswith(("L","["))})
        start[cursor]=frozenset({label})
        width=2 if typ in ("J","D") else 1
        if width==2 and cursor+1<size:
            start[cursor+1]=frozenset({"WIDE_FORMAL_UPPER"})
        cursor+=width
    if cursor!=size:
        return stopped("FORMAL_LAYOUT_MISMATCH")
    base["branch_instruction_count"]=sum(
        1 for _,op,_ in ins[:call_index] if op in IF_BRANCHES or op in GOTOS)
    base["switch_instruction_count"]=sum(
        1 for _,op,_ in ins[:call_index] if op in SWITCHES)
    states={0:tuple(start)}
    todo=deque([0])
    count=0
    album_values={"ALBUM_ID_FIELD_FROM_ALBUM","ALBUM_NUMERIC_FIELD_FROM_ALBUM",
                  "ALBUM_ID_STRING_CONVERSION"}
    track_values={"TRACK_ID_FIELD_FROM_TRACK"}
    unknown_opcodes=set()
    while todo:
        i=todo.popleft()
        count+=1
        if count>MAX_RELAXATIONS:
            return stopped("DATAFLOW_BUDGET_EXCEEDED")
        _pc,op,words=ins[i]
        tags=list(states[i])
        moved=move_object(op,words)
        if moved is not None:
            dst,src=moved
            if dst>=size or src>=size:
                return stopped("MOVE_REGISTER_INVALID")
            tags[dst]=tags[src]
        elif op==0x1f:
            reg=(words[0]>>8)&255
            if reg>=size:
                return stopped("CHECK_CAST_REGISTER_INVALID")
            cast_type=dex.descriptor(words[1])
            if cast_type==ALBUM:
                tags[reg]=frozenset("ALBUM_CAST_FROM_"+tag for tag in tags[reg])
            elif cast_type==TRACK:
                tags[reg]=frozenset("TRACK_CAST_FROM_"+tag for tag in tags[reg])
        elif op in (0x01,0x04,0x02,0x05,0x03,0x06):
            if op in (0x01,0x04):
                dst=(words[0]>>8)&15
                src=(words[0]>>12)&15
            elif op in (0x02,0x05):
                dst=(words[0]>>8)&255
                src=words[1]
            else:
                dst=words[1]
                src=words[2]
            width=2 if op in (0x04,0x05,0x06) else 1
            if dst+width>size or src+width>size:
                return stopped("PRIMITIVE_MOVE_REGISTER_INVALID")
            for delta in range(width):
                tags[dst+delta]=tags[src+delta]
        elif 0x52<=op<=0x58:
            dst=(words[0]>>8)&15
            receiver=(words[0]>>12)&15
            if dst>=size or receiver>=size:
                return stopped("FIELD_REGISTER_INVALID")
            owner,_name,typ=audit.field_id(dex,words[1])
            result=set()
            for receiver_tag in tags[receiver]:
                if owner==ALBUM:
                    result.add("ALBUM_FIELD_RECEIVER_TAG_"+receiver_tag)
                if receiver_tag.startswith("OTHER_FORMAL_"):
                    result.add("FIELD_RECEIVER_FORMAL_"+receiver_tag[len("OTHER_FORMAL_"):])
                elif receiver_tag.startswith("ALBUM_CAST_FROM_OTHER_FORMAL_"):
                    result.add("FIELD_RECEIVER_FORMAL_"+receiver_tag[len("ALBUM_CAST_FROM_OTHER_FORMAL_"):])
                elif receiver_tag.startswith("TRACK_CAST_FROM_OTHER_FORMAL_"):
                    result.add("FIELD_RECEIVER_FORMAL_"+receiver_tag[len("TRACK_CAST_FROM_OTHER_FORMAL_"):])
                if owner==TRACK and typ==ALBUM and receiver_tag in track_refs:
                    result.add("ALBUM_OBJECT_FROM_TRACK")
                elif owner==ALBUM and typ in ID_TYPES and receiver_tag in album_refs:
                    if typ in ("J","I","Ljava/lang/Long;","Ljava/lang/Integer;"):
                        result.add("ALBUM_NUMERIC_FIELD_FROM_ALBUM")
                    else:
                        result.add("ALBUM_ID_FIELD_FROM_ALBUM")
                elif owner==TRACK and typ in ID_TYPES and receiver_tag in track_refs:
                    result.add("TRACK_ID_FIELD_FROM_TRACK")
                elif owner==ALBUM and typ in ID_TYPES:
                    if receiver_tag.startswith("ALBUM_CAST_FROM_OTHER_FORMAL_"):
                        formal_suffix=receiver_tag[len("ALBUM_CAST_FROM_"):]
                        result.add("ALBUM_ID_FIELD_FROM_CAST_"+formal_suffix)
                    elif receiver_tag.startswith("OTHER_FORMAL_"):
                        formal_suffix=receiver_tag[len("OTHER_FORMAL_"):]
                        result.add("ALBUM_ID_FIELD_FROM_UNTYPED_FORMAL_"+formal_suffix)
                    elif receiver_tag=="OTHER_THIS":
                        result.add("ALBUM_ID_FIELD_FROM_UNTYPED_THIS")
                        result.add("FIELD_RECEIVER_THIS")
                    elif receiver_tag in ("METHOD_RESULT","ALBUM_OBJECT_METHOD_RESULT",
                                          "ALBUM_OBJECT_FROM_TRACK_METHOD_RESULT"):
                        result.add("ALBUM_ID_FIELD_FROM_METHOD_RESULT")
                    else:
                        result.add("ALBUM_FIELD_UNBOUND_RECEIVER")
                elif owner==ALBUM:
                    result.add("ALBUM_FIELD_UNBOUND_RECEIVER")
                elif owner==TRACK and typ in ID_TYPES and receiver_tag.startswith("OTHER_FORMAL_"):
                    formal_suffix=receiver_tag[len("OTHER_FORMAL_"):]
                    result.add("TRACK_ID_FIELD_FROM_UNTYPED_FORMAL_"+formal_suffix)
                elif owner==TRACK:
                    result.add("TRACK_FIELD_UNBOUND_RECEIVER")
                elif source_roles and owner in source_roles:
                    result.add("SOURCE_ROLE_FIELD_"+source_roles[owner])
                elif owner.startswith("Lru/yandex/music/data/audio/"):
                    result.add("OTHER_PUBLISHER_AUDIO_MODEL_FIELD")
                elif owner.startswith("Lcom/yandex/music/shared/player/"):
                    result.add("OTHER_PUBLISHER_PLAYER_MODEL_FIELD")
                elif owner.startswith("Lcom/yandex/"):
                    result.add("OTHER_PUBLISHER_YANDEX_MODEL_FIELD")
                else:
                    result.add("OTHER_OBJECT_FIELD")
            tags[dst]=frozenset(result or {"FIELD_READ_ORIGIN_UNKNOWN"})
            if op in WIDE_WRITERS and dst+1<size:
                tags[dst+1]=frozenset({"WIDE_UPPER_HALF"})
        elif 0x60<=op<=0x66:
            dst=(words[0]>>8)&255
            if dst>=size:
                return stopped("STATIC_FIELD_REGISTER_INVALID")
            tags[dst]=frozenset({"STATIC_FIELD"})
            if op in WIDE_WRITERS and dst+1<size:
                tags[dst+1]=frozenset({"WIDE_UPPER_HALF"})
        elif 0x44<=op<=0x4a:
            dst=(words[0]>>8)&255
            if dst>=size:
                return stopped("ARRAY_REGISTER_INVALID")
            tags[dst]=frozenset({"ARRAY_ELEMENT"})
            if op in WIDE_WRITERS and dst+1<size:
                tags[dst+1]=frozenset({"WIDE_UPPER_HALF"})
        elif op in (0x0a,0x0b,0x0c):
            dst=(words[0]>>8)&255
            if dst>=size:
                return stopped("MOVE_RESULT_REGISTER_INVALID")
            result={"MOVE_RESULT_UNBOUND"}
            if i>0 and ins[i-1][1] in audit.INVOKES:
                prev_op,prev_words=ins[i-1][1],ins[i-1][2]
                callee=dex.method(prev_words[1])
                return_type=callee[2].rsplit(")",1)[-1]
                try:
                    input_regs=audit.invoke_registers(prev_op,prev_words)
                except Exception:
                    input_regs=[]
                input_tags=set()
                for reg in input_regs:
                    if 0<=reg<size:
                        input_tags.update(tags[reg])
                has_album_value=bool(input_tags & album_values)
                has_track_value=bool(input_tags & track_values)
                if (callee[0]=="Ljava/lang/String;" and callee[1]=="valueOf"
                        and return_type=="Ljava/lang/String;" and has_album_value):
                    result={"ALBUM_ID_STRING_CONVERSION"}
                elif (callee[0] in ("Ljava/lang/Long;","Ljava/lang/Integer;")
                        and callee[1]=="toString"
                        and return_type=="Ljava/lang/String;" and has_album_value):
                    result={"ALBUM_ID_STRING_CONVERSION"}
                elif (callee[0]=="Ljava/lang/String;" and callee[1]=="valueOf"
                        and return_type=="Ljava/lang/String;" and has_track_value):
                    result={"TRACK_ID_STRING_CONVERSION_NOT_ALBUM"}
                elif callee[0]==ALBUM and return_type in ID_TYPES:
                    result={"ALBUM_METHOD_RESULT_UNKNOWN_SEMANTICS"}
                elif callee[0]==TRACK and return_type in ID_TYPES:
                    result={"TRACK_METHOD_RESULT_UNKNOWN_SEMANTICS"}
                elif callee[0]==ALBUM and return_type==ALBUM:
                    result={"ALBUM_OBJECT_METHOD_RESULT"}
                elif callee[0]==TRACK and return_type==ALBUM:
                    result={"ALBUM_OBJECT_FROM_TRACK_METHOD_RESULT"}
                elif has_album_value:
                    result={"METHOD_RESULT_FROM_ALBUM_ORIGIN_UNKNOWN_SEMANTICS"}
                else:
                    result={"METHOD_RESULT"}
            tags[dst]=frozenset(result)
            if op==0x0b and dst+1<size:
                tags[dst+1]=frozenset({"WIDE_RESULT_UPPER_HALF"})
        elif op in (0x1a,0x1b):
            dst=(words[0]>>8)&255
            if dst>=size:
                return stopped("CONST_STRING_REGISTER_INVALID")
            tags[dst]=frozenset({"CONSTANT_STRING"})
        elif op in (0x12,0x13,0x14,0x15,0x16,0x17,0x18,0x19):
            dst=exact_written_register(op,words,audit)
            if dst is None or dst>=size:
                return stopped("CONSTANT_REGISTER_INVALID")
            tags[dst]=frozenset({"CONSTANT_VALUE"})
            if op in WIDE_WRITERS and dst+1<size:
                tags[dst+1]=frozenset({"WIDE_UPPER_HALF"})
        else:
            written=exact_written_register(op,words,audit)
            if written is not None:
                if written>=size:
                    return stopped("WRITE_REGISTER_INVALID")
                tags[written]=frozenset({"REGISTER_WRITE_OPCODE_%02X"%op})
                if op in WIDE_WRITERS and written+1<size:
                    tags[written+1]=frozenset({"WIDE_UPPER_HALF"})
            elif op not in SAFE_NO_WRITE:
                unknown_opcodes.add(op)
                tags=[frozenset({"UNKNOWN_OPCODE_EFFECT_%02X"%op}) for _ in range(size)]
        state=tuple(tags)
        for nxt in graph[i]:
            old=states.get(nxt)
            merged=state if old is None else tuple(
                left|right for left,right in zip(old,state))
            if old!=merged:
                states[nxt]=merged
                todo.append(nxt)
    found=states.get(call_index)
    if found is None:
        return stopped("API_CALL_UNREACHABLE")
    if arg_reg>=len(found):
        return stopped("API_ARGUMENT_REGISTER_OUT_OF_RANGE")
    base["origin_categories"]=sorted(found[arg_reg])
    base["unknown_opcode_effects"]=sorted("%02X"%op for op in unknown_opcodes)
    return base
