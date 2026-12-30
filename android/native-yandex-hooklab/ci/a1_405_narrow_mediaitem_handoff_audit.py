#!/usr/bin/env python3
"""Narrow, read-only check for the exact MediaItem -> shared MediaSession owner identity edge."""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import sys
import tempfile
import zipfile

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))

import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_405_signed_mediasession_source_producer_audit as producer_audit
import a1_trackid_cfg_track_alias as cfg


TARGET_METHOD_TOKEN = "612d87030ce047ac"
CALLER_METHOD_TOKEN = "ba2e9f9cf849929d"
HANDOFF_METHOD_TOKEN = "c9b4a0f46919f22b"
MEDIAITEM_FIELD_TOKENS = (
    "8a81464e326e7094",
    "bf2746eb474abf27",
)
METADATA_FIELD_TOKEN = "5f874dbaf22b436d"
PRODUCER_METHOD_TOKENS = (
    "beab4e920ad4fd30",
    "fc09e5c56de6d2f7",
    "9e6423003e8ae104",
    "1a91dbb0f782c210",
    "9e42d8abe5e918ba",
)


def classify_handoff(item_field, nested_field, metadata_field_owner,
                     producer_receiver_matches):
    """Classify only an exact typed object path into the shared metadata owner."""
    if not item_field or item_field[0] != producer_audit.ITEM:
        return "MEDIAITEM_FIELD_OWNER_NOT_PROVEN"
    if not nested_field or nested_field[0] != item_field[2]:
        return "NESTED_FIELD_OWNER_NOT_PROVEN"
    if nested_field[2] != metadata_field_owner:
        return "NESTED_OBJECT_NOT_SHARED_METADATA_OWNER"
    if producer_receiver_matches < 1:
        return "PRODUCER_THIS_IDENTITY_NOT_PROVEN"
    return "EXACT_SHARED_METADATA_OWNER_OBJECT_HANDOFF"


def is_dex_member(name: str) -> bool:
    return name == "classes.dex" or (
        name.startswith("classes") and name.endswith(".dex")
        and name[7:-4].isdigit() and int(name[7:-4]) >= 2
    )


def locate_methods(splits, wanted_tokens):
    found = {token: [] for token in wanted_tokens}
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not is_dex_member(entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    token = producer_audit.method_token(method)
                    if token in found:
                        found[token].append((dex, method, flags, code_off))
    result = {}
    for token, rows in found.items():
        if len(rows) != 1:
            raise ValueError("A1_405_NARROW_METHOD_NOT_UNIQUE")
        result[token] = rows[0]
    return result


def field_read_sites(dex, method, code_off, prefix, wanted_token):
    rows = []
    for index, (pc, op, words) in enumerate(audit.instructions(dex, code_off)):
        if op not in (0x54, 0x62):
            continue
        field_ref = audit.field_id(dex, words[1])
        if producer_audit.token_parts(prefix, *field_ref) != wanted_token:
            continue
        if op == 0x54:
            destination = (words[0] >> 8) & 0x0F
            receiver = (words[0] >> 12) & 0x0F
        else:
            destination = (words[0] >> 8) & 0xFF
            receiver = None
        rows.append({
            "index": index,
            "pc": pc,
            "field": field_ref,
            "destination": destination,
            "receiver": receiver,
            "static": op == 0x62,
        })
    return rows


def register_alias_to(instructions, before_index, register, target_register,
                      stop_after_index=-1):
    current = register
    for index in range(before_index - 1, stop_after_index, -1):
        _pc, op, words = instructions[index]
        move = audit.move_object_registers(op, words)
        if move is not None and move[0] == current:
            current = move[1]
            continue
        if cfg.exact_written_register(op, words, audit) == current:
            return False
    return current == target_register


def first_parameter_register(dex, method, flags, code_off, parameter_index):
    params = audit.parse_types(method[2])
    if parameter_index < 0 or parameter_index >= len(params):
        return None
    base = dex.u16(code_off) - dex.u16(code_off + 2)
    if not (flags & audit.ACC_STATIC):
        base += 1
    for descriptor in params[:parameter_index]:
        base += 2 if descriptor in ("J", "D") else 1
    return base


def this_register(dex, flags, code_off):
    if flags & audit.ACC_STATIC:
        return None
    return dex.u16(code_off) - dex.u16(code_off + 2)


def parameter_origin_for_register(dex, method, flags, code_off,
                                  instructions, before_index, register):
    params = audit.parse_types(method[2])
    for parameter_index, descriptor in enumerate(params):
        parameter_register = first_parameter_register(
            dex, method, flags, code_off, parameter_index
        )
        if register_alias_to(
            instructions, before_index, register, parameter_register
        ):
            return parameter_index, descriptor
    return None


def inspect_handoff(splits):
    wanted = (
        TARGET_METHOD_TOKEN,
        CALLER_METHOD_TOKEN,
        HANDOFF_METHOD_TOKEN,
        *PRODUCER_METHOD_TOKENS,
    )
    methods = locate_methods(splits, wanted)
    target_dex, target_method, target_flags, target_code = methods[TARGET_METHOD_TOKEN]
    target_params = audit.parse_types(target_method[2])
    media_item_parameter_indices = [
        index for index, descriptor in enumerate(target_params)
        if descriptor == producer_audit.ITEM
    ]
    if len(media_item_parameter_indices) != 1:
        raise ValueError("A1_405_NARROW_MEDIAITEM_FORMAL_MISMATCH")

    item_field_sites = []
    for token in MEDIAITEM_FIELD_TOKENS:
        sites = field_read_sites(
            target_dex, target_method, target_code, "MEDIA_ITEM_FIELD", token
        )
        if len(sites) != 1:
            raise ValueError("A1_405_NARROW_MEDIAITEM_FIELD_NOT_UNIQUE")
        item_field_sites.append(sites[0])

    item_field, nested_field = (site["field"] for site in item_field_sites)
    target_instructions = list(audit.instructions(target_dex, target_code))
    item_parameter = first_parameter_register(
        target_dex, target_method, target_flags, target_code,
        media_item_parameter_indices[0]
    )
    target_this = this_register(target_dex, target_flags, target_code)
    first_field_receiver_is_this = (
        target_this is not None
        and register_alias_to(
            target_instructions,
            item_field_sites[0]["index"],
            item_field_sites[0]["receiver"],
            target_this,
        )
    )
    first_field_receiver_is_parameter = (
        item_field_sites[0]["receiver"] is not None
        and register_alias_to(
            target_instructions,
            item_field_sites[0]["index"],
            item_field_sites[0]["receiver"],
            item_parameter,
        )
    )
    item_receiver_is_parameter = (
        item_field_sites[0]["receiver"] is not None
        and register_alias_to(
            target_instructions,
            item_field_sites[0]["index"],
            item_field_sites[0]["receiver"],
            item_parameter,
        )
    )
    nested_receiver_is_field_value = (
        nested_field[0] == item_field[2]
        and item_field_sites[1]["receiver"] is not None
        and register_alias_to(
            target_instructions,
            item_field_sites[1]["index"],
            item_field_sites[1]["receiver"],
            item_field_sites[0]["destination"],
            stop_after_index=item_field_sites[0]["index"],
        )
    )

    metadata_fields = []
    producer_receiver_matches = 0
    producer_owner_matches = 0
    producer_this_receiver_matches = 0
    producer_receiver_parameter_matches_nested_type = 0
    producer_receiver_parameter_matches_metadata_owner = 0
    producer_metadata_reads = 0
    for token in PRODUCER_METHOD_TOKENS:
        dex, method, flags, code_off = methods[token]
        sites = field_read_sites(
            dex, method, code_off, "MEDIA_METADATA_FIELD", METADATA_FIELD_TOKEN
        )
        for site in sites:
            metadata_fields.append(site["field"])
            producer_metadata_reads += 1
            owner_is_field_owner = method[0] == site["field"][0]
            if owner_is_field_owner:
                producer_owner_matches += 1
            current_this = this_register(dex, flags, code_off)
            receiver_is_this = (
                not site["static"]
                and current_this is not None
                and register_alias_to(
                    list(audit.instructions(dex, code_off)),
                    site["index"],
                    site["receiver"],
                    current_this,
                )
            )
            if receiver_is_this:
                producer_this_receiver_matches += 1
            receiver_parameter = None
            if site["receiver"] is not None:
                receiver_parameter = parameter_origin_for_register(
                    dex, method, flags, code_off,
                    list(audit.instructions(dex, code_off)),
                    site["index"], site["receiver"],
                )
            if receiver_parameter is not None:
                if receiver_parameter[1] == nested_field[2]:
                    producer_receiver_parameter_matches_nested_type += 1
                if receiver_parameter[1] == site["field"][0]:
                    producer_receiver_parameter_matches_metadata_owner += 1
            if owner_is_field_owner and receiver_is_this:
                producer_receiver_matches += 1

    unique_metadata_fields = set(metadata_fields)
    if len(unique_metadata_fields) != 1:
        raise ValueError("A1_405_NARROW_METADATA_FIELD_NOT_UNIQUE")
    metadata_field = next(iter(unique_metadata_fields))
    metadata_owner = metadata_field[0]

    handoff_dex, handoff_method, _handoff_flags, handoff_code = methods[HANDOFF_METHOD_TOKEN]
    handoff_params = audit.parse_types(handoff_method[2])
    handoff_param0_matches_nested_type = (
        bool(handoff_params) and handoff_params[0] == nested_field[2]
    )
    handoff_instructions = list(audit.instructions(handoff_dex, handoff_code))
    handoff_field_reads = []
    for index, (pc, op, words) in enumerate(handoff_instructions):
        if op not in (0x52, 0x54, 0x55, 0x56, 0x57, 0x58, 0x60, 0x62, 0x63, 0x64, 0x65, 0x66):
            continue
        field_ref = audit.field_id(handoff_dex, words[1])
        receiver = (words[0] >> 12) & 0x0F if 0x52 <= op <= 0x58 else None
        handoff_field_reads.append({
            "field": field_ref,
            "index": index,
            "receiver": receiver,
            "static": 0x60 <= op <= 0x66,
        })
    handoff_this = this_register(handoff_dex, _handoff_flags, handoff_code)
    handoff_field_read_type_matches_metadata_owner = any(
        site["field"][2] == metadata_owner for site in handoff_field_reads
    )
    handoff_field_read_owner_matches_metadata_owner = any(
        site["field"][0] == metadata_owner for site in handoff_field_reads
    )
    handoff_field_read_receiver_is_this = any(
        not site["static"] and handoff_this is not None
        and register_alias_to(
            handoff_instructions, site["index"], site["receiver"], handoff_this
        )
        for site in handoff_field_reads
    )
    handoff_field_read_receiver_is_param0 = any(
        not site["static"] and handoff_params
        and register_alias_to(
            handoff_instructions, site["index"], site["receiver"],
            first_parameter_register(handoff_dex, handoff_method,
                                     _handoff_flags, handoff_code, 0)
        )
        for site in handoff_field_reads
    )
    handoff_invoke_count = sum(1 for _pc, op, _words in handoff_instructions
                               if op in audit.INVOKES)
    handoff_field_read_count = sum(
        1 for _pc, op, _words in handoff_instructions
        if 0x52 <= op <= 0x58 or 0x60 <= op <= 0x66
    )
    handoff_field_write_count = sum(
        1 for _pc, op, _words in handoff_instructions
        if 0x59 <= op <= 0x5F or 0x67 <= op <= 0x6D
    )
    handoff_return_object_count = sum(
        1 for _pc, op, _words in handoff_instructions if op == 0x11
    )
    handoff_call_present = any(
        op in audit.INVOKES
        and producer_audit.method_token(target_dex.method(words[1])) == HANDOFF_METHOD_TOKEN
        for _pc, op, words in audit.instructions(target_dex, target_code)
    )
    caller_dex, _caller_method, _caller_flags, caller_code = methods[CALLER_METHOD_TOKEN]
    caller_producer_call_count = 0
    for _pc, op, words in audit.instructions(caller_dex, caller_code):
        if op in audit.INVOKES and producer_audit.method_token(
            caller_dex.method(words[1])
        ) in PRODUCER_METHOD_TOKENS:
            caller_producer_call_count += 1
    target_producer_call_count = 0
    for _pc, op, words in audit.instructions(target_dex, target_code):
        if op in audit.INVOKES and producer_audit.method_token(
            target_dex.method(words[1])
        ) in PRODUCER_METHOD_TOKENS:
            target_producer_call_count += 1

    verdict = classify_handoff(
        item_field,
        nested_field,
        metadata_owner,
        producer_receiver_matches,
    )
    if not item_receiver_is_parameter or not nested_receiver_is_field_value:
        verdict = "MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN"

    return {
        "target_method_found": True,
        "caller_method_found": True,
        "handoff_method_found": True,
        "producer_methods_found": len(PRODUCER_METHOD_TOKENS),
        "target_method_static": bool(target_flags & audit.ACC_STATIC),
        "target_method_mediaitem_formal_index": media_item_parameter_indices[0],
        "target_method_owner_matches_metadata_owner": target_method[0] == metadata_owner,
        "target_method_first_field_owner_is_mediaitem_type": item_field[0] == producer_audit.ITEM,
        "target_method_first_field_owner_matches_target_owner": item_field[0] == target_method[0],
        "target_method_first_field_receiver_is_this": first_field_receiver_is_this,
        "mediaitem_first_field_receiver_is_exact_formal": item_receiver_is_parameter,
        "mediaitem_first_field_receiver_register_is_exact_formal": first_field_receiver_is_parameter,
        "nested_field_receiver_is_exact_first_field_value": nested_receiver_is_field_value,
        "nested_object_type_is_shared_metadata_owner": nested_field[2] == metadata_owner,
        "producer_metadata_field_read_count": producer_metadata_reads,
        "producer_methods_with_metadata_field_owner": producer_owner_matches,
        "producer_metadata_field_reads_using_this_receiver": producer_this_receiver_matches,
        "producer_methods_reading_shared_field_from_this": producer_receiver_matches,
        "producer_metadata_receiver_parameters_matching_nested_type": producer_receiver_parameter_matches_nested_type,
        "producer_metadata_receiver_parameters_matching_metadata_owner": producer_receiver_parameter_matches_metadata_owner,
        "caller_direct_producer_call_count": caller_producer_call_count,
        "target_direct_producer_call_count": target_producer_call_count,
        "handoff_call_present": handoff_call_present,
        "handoff_method_owner_matches_nested_object_type": handoff_method[0] == nested_field[2],
        "handoff_method_owner_matches_metadata_owner": handoff_method[0] == metadata_owner,
        "handoff_method_first_parameter_matches_nested_object_type": handoff_param0_matches_nested_type,
        "handoff_method_field_read_owner_matches_metadata_owner": handoff_field_read_owner_matches_metadata_owner,
        "handoff_method_field_read_type_matches_metadata_owner": handoff_field_read_type_matches_metadata_owner,
        "handoff_method_field_read_receiver_is_this": handoff_field_read_receiver_is_this,
        "handoff_method_field_read_receiver_is_param0": handoff_field_read_receiver_is_param0,
        "handoff_method_invoke_count": handoff_invoke_count,
        "handoff_method_field_read_count": handoff_field_read_count,
        "handoff_method_field_write_count": handoff_field_write_count,
        "handoff_method_return_object_count": handoff_return_object_count,
        "verdict": verdict,
        "raw_original_identity_or_binary_exported": False,
        "raw_original_method_or_field_names_exported": False,
    }


def run(xapk: Path):
    if (os.environ.get("GITHUB_ACTIONS") != "true"
            or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_405_NARROW_HANDOFF_PRIVATE_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk) != audit.PINNED_XAPK_SHA256):
        raise ValueError("A1_405_NARROW_HANDOFF_PINNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-405-narrow-handoff-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("A1_405_NARROW_HANDOFF_SPLIT_COUNT_MISMATCH")
        signer = audit.verify_split_set(splits)
        if signer.get("verified_issuer_signed_splits") != 16:
            raise ValueError("A1_405_NARROW_HANDOFF_SIGNER_MISMATCH")
        bases = []
        for apk in splits:
            meta = trusted.package_metadata(apk)
            if meta.get("name") != "ru.yandex.music" or meta.get("versionCode") != "24025542":
                raise ValueError("A1_405_NARROW_HANDOFF_PACKAGE_VERSION_MISMATCH")
            if not meta.get("split"):
                bases.append(apk)
        if len(bases) != 1 or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("A1_405_NARROW_HANDOFF_BASE_APK_MISMATCH")
        return inspect_handoff(splits)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    report = run(args.xapk)
    print("A1_405_MEDIAITEM_HANDOFF_AUDIT=" + json.dumps(
        report, sort_keys=True, separators=(",", ":")
    ))


if __name__ == "__main__":
    main()
