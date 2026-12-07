#!/usr/bin/env python3
"""Synthetic original Album @albumId CFG must-path test (no signed APK data)."""
from a1_albumid_cfg_formal_provenance import (
    must_original_album_field,exact_written_register,ALBUM,TRACK
)
import lft2_class_inspection as trusted
from audit_native_register_bridge import move_object_registers

class FakeDex:
    def __init__(self,fields,registers,params,tries=0):
        self.fields=fields
        self.registers=registers
        self.params=params
        self.tries=tries
    def u16(self,at):
        return {100:self.registers,102:self.params,106:self.tries}[at]

class FakeAudit:
    parse_types=staticmethod(trusted.audit.parse_types)
    written_register=staticmethod(trusted.audit.written_register)
    @staticmethod
    def field_id(dex,idx):
        return dex.fields[idx]

def iget(dest,receiver,field,pc):
    return (pc,0x54,(0x54|(dest<<8)|(receiver<<12),field))

def invoke(pc):
    return (pc,0x71,(0x71,0))

def ret(pc):
    return (pc,0x0e,(0x0e,))

def test(dex,signature,ins,index,arg):
    return must_original_album_field(
        dex,("LX;","run",signature),0x8,100,ins,index,arg,
        FakeAudit,move_object_registers)

fields={
    7:(TRACK,"obfuscated_album","Lru/yandex/music/data/audio/Album;"),
    8:(ALBUM,"obfuscated_string","Ljava/lang/String;"),
    9:("LUnrelated;","other_string","Ljava/lang/String;"),
}
track=Dex=FakeDex(fields,4,1)
direct=[iget(2,3,7,0),iget(1,2,8,2),invoke(4),ret(7)]
assert test(track,"("+TRACK+")V",direct,2,1)==(
    "CFG_ALBUM_FIELD_FROM_TRACK_FORMAL_NOT_CURRENT_SOURCE")

album=FakeDex(fields,3,1)
simple=[iget(1,2,8,0),invoke(2),ret(5)]
assert test(album,"("+ALBUM+")V",simple,1,1)==(
    "CFG_ALBUM_FIELD_FROM_FORMAL_NOT_CURRENT_SOURCE")
other=[iget(1,2,9,0),invoke(2),ret(5)]
assert test(album,"("+ALBUM+")V",other,1,1)==(
    "CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED")

# One control-flow route skips the Album getter entirely: the join must
# invalidate the apparent direct field even though another route has it.
branch=[
    (0,0x38,(0x38,5)),
    iget(1,2,8,1),
    (3,0x28,(0x28|(2<<8),)),
    invoke(5),ret(8)
]
assert test(album,"("+ALBUM+")V",branch,3,1)==(
    "CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED")
assert test(FakeDex(fields,3,1,tries=1),
            "("+ALBUM+")V",simple,1,1)=="CFG_UNSUPPORTED_BOUNDARY"
# Packed vB source bits in new-array 22c must not look like a huge vA.
# filled-new-array never writes a destination register at all.
array_preface=[
    (0,0x23,(0x23|(3<<12),0)),
    (2,0x24,(0x24,0,0)),
    iget(1,3,8,5),invoke(7),ret(10)
]
assert test(FakeDex(fields,4,1),
            "("+ALBUM+")V",array_preface,3,1)==(
    "CFG_ALBUM_FIELD_FROM_FORMAL_NOT_CURRENT_SOURCE")
# 11n const/4 has a four-bit destination and an independent four-bit
# literal. The old generic helper treated both nibbles as a register.
const4=(0x12|(2<<8)|(0xb<<12),)
assert exact_written_register(0x12,const4,FakeAudit)==2
const4_then_read=[
    (0,0x12,const4),
    iget(1,2,8,1),invoke(3),ret(6)
]
assert test(FakeDex(fields,3,1),"("+ALBUM+")V",
            const4_then_read,2,1)==(
    "CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED")
assert exact_written_register(0xfe,(0xfe|(201<<8),0),FakeAudit)==201
assert exact_written_register(0xff,(0xff|(199<<8),0),FakeAudit)==199
assert exact_written_register(0x8f,(0x8f|(3<<8)|(1<<12),),FakeAudit)==3
assert exact_written_register(0xcf,(0xcf|(3<<8)|(1<<12),),FakeAudit)==3

# A v20 destination is eight-bit in 23x; treating it as v4 would
# accidentally preserve a stale original Album alias on a different path.
assert exact_written_register(0x90,(0x90|(20<<8),0),FakeAudit)==20
assert exact_written_register(0x44,(0x44|(17<<8),0),FakeAudit)==17
assert exact_written_register(0x60,(0x60|(18<<8),0),FakeAudit)==18
assert exact_written_register(0xd8,(0xd8|(25<<8),0),FakeAudit)==25
assert exact_written_register(0x23,(0x23|(3<<12),0),FakeAudit)==0
assert exact_written_register(0x24,(0x24,0,0),FakeAudit) is None
print("A1_ANNOTATED_ALBUM_ID_CFG_MUST_PROVENANCE_SYNTHETIC_PASS")
