#!/usr/bin/env python3
"""Read-only issuer-signed #120 Album/Track semantic accessor candidate audit.

Whitelisted original getter/field NAMES and exact DEX register/type shapes
only. A getter candidate is NOT an albumId/edition/current-source proof.
Never emit vendor method descriptors, field names outside allowlist, values,
private media, signatures, or any bundled APK data.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import tempfile
import zipfile
from pathlib import Path

import lft2_class_inspection as trusted

audit = trusted.audit
MODELS = {
    "album": "Lru/yandex/music/data/audio/Album;",
    "track": "Lru/yandex/music/data/audio/o;",
}
FIELD_LABELS = {
    "id": "id", "albumid": "albumid", "editionid": "editionid",
    "versionid": "versionid", "realid": "realid",
    "trackid": "trackid", "generation": "generation",
}
GETTER_LABELS = {
    "getId": "id", "getAlbumId": "albumid",
    "getEditionId": "editionid", "getVersionId": "versionid",
    "getRealId": "realid", "getTrackId": "trackid",
    "getGeneration": "generation",
}
ID_TYPES = {"J", "I", "Ljava/lang/String;", "Ljava/lang/Long;",
            "Ljava/lang/Integer;"}
MAX_MEMBER_CANDIDATES = 256
# Exact already-known #120 source chain owners only. This is a bounded
# callsite proximity audit, NOT ID semantics or active source proof.
SOURCE_ROLES = {
    "LGp0;": "TRACK_CREATOR",
    "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW",
    "LcA9;": "PLAYER_SOURCE_SETTER",
    "LRAa;": "DESCRIPTOR_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "DESCRIPTOR_BUILDER",
    MODELS["track"]: "TRACK_MODEL",
    "LiLb;": "MEDIA_SOURCE",
    "LlLb;": "CHILD_FACTORY",
    "LOf6;": "CHILD_ITEM",
}
ALBUM_STRING_GETTER = (MODELS["album"], "if", "()Ljava/lang/String;")


def direct_getter_field(dex, code_off, owner, return_type):
    """Only direct this.iget -> same register return; no branch/invoke."""
    if not code_off:
        return None
    size = dex.u16(code_off)
    params = dex.u16(code_off + 2)
    if params != 1 or size < params:
        return None
    this_reg = size - params
    ins = list(audit.instructions(dex, code_off))
    # Exact two-instruction getter avoids conflating a computed value with ID.
    if len(ins) != 2:
        return None
    _, op, words = ins[0]
    _, ret_op, ret_words = ins[1]
    if op not in (0x52, 0x53, 0x54):
        return None
    if ((words[0] >> 12) & 0x0F) != this_reg:
        return None
    dest = (words[0] >> 8) & 0x0F
    if (ret_words[0] >> 8) != dest:
        return None
    if return_type == "J":
        if op != 0x53 or ret_op != 0x10:
            return None
    elif return_type == "I":
        if op != 0x52 or ret_op != 0x0f:
            return None
    elif return_type.startswith("L"):
        if op != 0x54 or ret_op != 0x11:
            return None
    else:
        return None
    field_owner, field_name, field_type = audit.field_id(dex, words[1])
    if field_owner != owner or field_type != return_type:
        return None
    return FIELD_LABELS.get(re.sub(r"[_-]", "", field_name.lower())), field_type


def scan(splits):
    rows = {
        label: {"model_definition_count": 0, "whitelisted_field_labels": [],
                "whitelisted_getter_shapes": [],
                "candidate_numeric_field_type_count": 0,
                "candidate_numeric_zero_arg_method_count": 0}
        for label in MODELS
    }
    album_string_getter_exact_direct_field = False
    album_getter_role_calls = {role: 0 for role in SOURCE_ROLES.values()}
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("SIGNED_MODEL_ACCESSOR_DEX_BOUND")
                dex_count += 1
                dex = audit.Dex(archive.read(entry.filename))
                for label, owner in MODELS.items():
                    found = audit.declared_fields_for_owner(dex, owner)
                    if found:
                        rows[label]["model_definition_count"] += 1
                        if len(found) > MAX_MEMBER_CANDIDATES:
                            raise ValueError("SIGNED_MODEL_ACCESSOR_FIELD_BOUND")
                        for _owner, name, typ in found:
                            if typ in ID_TYPES:
                                rows[label]["candidate_numeric_field_type_count"] += 1
                            semantic = FIELD_LABELS.get(
                                re.sub(r"[_-]", "", name.lower()))
                            if semantic and typ in ID_TYPES:
                                item = {"label": semantic, "type": typ}
                                if item not in rows[label]["whitelisted_field_labels"]:
                                    rows[label]["whitelisted_field_labels"].append(item)
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    owner, name, signature = method
                    if method == ALBUM_STRING_GETTER:
                        album_string_getter_exact_direct_field = bool(
                            direct_getter_field(dex, code_off, owner, "Ljava/lang/String;"))
                    if owner in SOURCE_ROLES:
                        for _pc, opcode, words in audit.instructions(dex, code_off):
                            if opcode in audit.INVOKES and dex.method(words[1]) == ALBUM_STRING_GETTER:
                                role = SOURCE_ROLES[owner]
                                album_getter_role_calls[role] += 1
                                if album_getter_role_calls[role] > 64:
                                    raise ValueError("SIGNED_ALBUM_GETTER_CALLER_LIMIT")
                    label = next((name_key for name_key, owner_ref in MODELS.items()
                                  if owner == owner_ref), None)
                    if label is None or not signature.startswith("()"):
                        continue
                    return_type = signature[2:]
                    if return_type not in ID_TYPES:
                        continue
                    rows[label]["candidate_numeric_zero_arg_method_count"] += 1
                    getter = GETTER_LABELS.get(name)
                    if getter is None:
                        continue
                    field = direct_getter_field(dex, code_off, owner, return_type)
                    item = {
                        "label": getter, "type": return_type,
                        "same_this_field_return_unmodified": bool(field),
                        "underlying_whitelisted_field_label":
                            field[0] if field else None,
                        "candidate_only_not_selected_original_source": True,
                    }
                    if item not in rows[label]["whitelisted_getter_shapes"]:
                        rows[label]["whitelisted_getter_shapes"].append(item)
    if dex_count != 6 or any(v["model_definition_count"] != 1 for v in rows.values()):
        raise ValueError("SIGNED_MODEL_ACCESSOR_EXACT_SIX_DEX_TWO_MODELS")
    for result in rows.values():
        result["whitelisted_field_labels"].sort(key=lambda row: row["label"])
        result["whitelisted_getter_shapes"].sort(key=lambda row: row["label"])
    album = rows["album"]
    track = rows["track"]
    return {
        "verdict": "WHITELISTED_SIGNED_ACCESSOR_CANDIDATES_ONLY",
        "album_if_string_direct_original_field_getter": album_string_getter_exact_direct_field,
        "album_if_string_source_role_callsite_census": album_getter_role_calls,
        "album_if_string_semantics_proven": False,
        "album_semantic_id_candidate": any(x["label"] in ("id", "albumid")
                                           for x in album["whitelisted_field_labels"] +
                                           album["whitelisted_getter_shapes"]),
        "independent_edition_candidate": any(x["label"] in ("editionid", "versionid")
                                             for data in (album, track)
                                             for x in data["whitelisted_field_labels"] +
                                                      data["whitelisted_getter_shapes"]),
        "current_selected_source_bound": False,
        "signed_publisher_id_value_observed": False,
        "audio_replacement_connected": False,
        "private_vendor_member_names_or_values_exported": False,
        "models": rows,
    }


def run(xapk):
    if (os.getenv("GITHUB_ACTIONS") != "true" or
            os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("SIGNED_ACCESSOR_EPHEMERAL_GITHUB_ONLY")
    if (xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or
            trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("SIGNED_ACCESSOR_XAPK_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-signed-accessor-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("SIGNED_ACCESSOR_ISSUER_SPLITS_NOT_VERIFIED")
        return scan(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except Exception as exc:
        print(json.dumps({"verdict": "SIGNED_ACCESSOR_AUDIT_FAILED",
                          "error_type": type(exc).__name__,
                          "audio_replacement_connected": False}, sort_keys=True))
        raise SystemExit(2)
