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
    list(range(0x6e,0x79))+[0x00,0x24,0x25,0x26,0x1d,0x1e,
                            0xfa,0xfb,0xfc,0xfd])

# Signed Dalvik has distinct destination shapes. The pre-existing generic
# audit helper masks most destinations to four bits and must not be used for
# 23x/21c/22b destination-vAA opcodes with registers above v15.
DESTINATION_8 = (set(range(0x2d,0x32)) | set(range(0x44,0x4b))
                 | set(range(0x60,0x67)) | set(range(0x90,0xb0))
                 | set(range(0xd8,0xe3)))
def exact_written_register(op,words,audit):
    # 11n const/4 uses vA in the high nibble, NOT the whole high byte.
    if op==0x12 or op in (0x20,0x21,0x23,0x8f,0xcf):
        return (words[0]>>8)&15
    # 22c/12x array/object and final unary/2addr opcodes use vA nibble.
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
