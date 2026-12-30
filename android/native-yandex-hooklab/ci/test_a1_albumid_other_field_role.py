#!/usr/bin/env python3
"""Synthetic bounded @albumId direct-field owner role audit, no publisher APK."""
from a1_private_album_semantic_accessor_candidates import (
    other_annotated_album_id_field_role, MODELS, audit
)
# The real signed-Dex parser is exercised by the separate pinned-XAPK job;
# this synthetic unit supplies only the field table for one bounded opcode.
_real_field_id=audit.field_id
audit.field_id=lambda dex,index: dex.field_id(index)

class Dex:
    def __init__(self, owner): self.owner=owner
    def field_id(self,index):
        assert index==3
        return (self.owner, "private_obfuscated_never_print", "Ljava/lang/String;")

def iget(dest=1,receiver=2):
    return (0,0x54,(0x54|(dest<<8)|(receiver<<12),3))

def copied(dst=3,src=1):
    return (2,0x07,(0x07|(dst<<8)|(src<<12),))

def one(owner):
    return other_annotated_album_id_field_role(
        Dex(owner),[iget(),(2,0x71,(0x71,0))],1,1)

assert one(MODELS["album"])=="PUBLISHER_ALBUM_MODEL"
assert one(MODELS["track"])=="PUBLISHER_TRACK_MODEL"
assert one("Lcom/yandex/music/shared/player/x;")=="OTHER_PUBLISHER_PLAYER_MODEL"
assert one("Lru/yandex/music/data/audio/x;")=="OTHER_PUBLISHER_AUDIO_MODEL"
assert one("LXyz;")=="OTHER_OWNER_NOT_SOURCE_BOUND"

source=other_annotated_album_id_field_role(
    Dex("LiLb;"),[iget(),copied(),(4,0x71,(0x71,0))],2,3)
assert source=="EXACT_SOURCE_ROLE_MEDIA_SOURCE",source
branch=other_annotated_album_id_field_role(
    Dex("LiLb;"),[iget(),(2,0x38,(0x38,1)),(4,0x71,(0x71,0))],2,1)
assert branch=="BRANCH_PATH_UNPROVEN",branch
assert "private_obfuscated" not in str([one(MODELS["album"]),source,branch])
print("A1_ANNOTATED_ALBUM_ID_FIELD_ROLE_SYNTHETIC_PASS")

audit.field_id=_real_field_id
