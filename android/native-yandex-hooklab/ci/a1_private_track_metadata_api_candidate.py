#!/usr/bin/env python3
"""Bounded read-only audit of the exact signed #120 Track metadata API route.

This is deliberately separate from FileInfo/DownloadInfo and from the closed
Track/Album model, queue, Window and AlbumId-CFG audits. It asks one question:
does the pinned publisher-signed app expose a Retrofit track-metadata endpoint
whose response is the exact original audio Track model, and is that endpoint
called from an already-known source-role method?

No raw vendor method/field names, values, URLs, credentials, account data,
signed binaries or media are exported. No runtime hook or audio route changes.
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

audit = trusted.audit
TRACK = "Lru/yandex/music/data/audio/o;"
ALBUM = "Lru/yandex/music/data/audio/Album;"
HTTP_ANNOTATIONS = {
    "Lretrofit2/http/GET;",
    "Lretrofit2/http/POST;",
    "Lretrofit2/http/PUT;",
    "Lretrofit2/http/PATCH;",
    "Lretrofit2/http/DELETE;",
    "Lretrofit2/http/HTTP;",
}
SIGNATURE_ANNOTATION = "Ldalvik/annotation/Signature;"
SOURCE_ROLE_OWNERS = {
    "LGp0;": "SOURCE_TRACK_CREATOR",
    "LFp0;": "SOURCE_TRACK_CONTINUATION",
    "LDp0;": "FLOW_TRACK",
    "LcA9;": "ORIGINAL_SOURCE_SETTER",
    "LRAa;": "SOURCE_BUILDER_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "SOURCE_DESCRIPTOR_BUILDER",
    TRACK: "TRACK_MODEL",
    ALBUM: "ALBUM_MODEL",
    "LiLb;": "ORIGINAL_MEDIA_ITEM_SOURCE",
}
TRACK_ID_LABELS = {"trackid", "trackids", "track_id", "track_ids", "track-id", "track-ids"}
MAX_ANNOTATED_METHODS = 4096
MAX_ANNOTATIONS_PER_SET = 64
MAX_ANNOTATION_ELEMENTS = 64
MAX_TRACK_ENDPOINTS = 128
MAX_CALLS = 4096


def read_uleb(dex, offset: int):
    value = 0
    shift = 0
    for _ in range(5):
        dex.bounds(offset, 1)
        byte = dex.data[offset]
        offset += 1
        value |= (byte & 0x7f) << shift
        if byte < 0x80:
            return value, offset
        shift += 7
    raise ValueError("TRACK_METADATA_ULEB128_INVALID")


def read_encoded_value(dex, offset: int, depth: int = 0):
    if depth > 8:
        raise ValueError("TRACK_METADATA_ANNOTATION_RECURSION_LIMIT")
    dex.bounds(offset, 1)
    header = dex.data[offset]
    offset += 1
    value_type, arg = header & 0x1f, header >> 5
    width = arg + 1
    if value_type == 0x17:  # VALUE_STRING
        dex.bounds(offset, width)
        index = int.from_bytes(dex.data[offset:offset + width], "little")
        return dex.string(index), offset + width
    if value_type in (0x00, 0x02, 0x03, 0x04, 0x06, 0x10, 0x11,
                      0x15, 0x16, 0x18, 0x19, 0x1a, 0x1b):
        dex.bounds(offset, width)
        return None, offset + width
    if value_type == 0x1c:  # VALUE_ARRAY
        count, offset = read_uleb(dex, offset)
        if count > 256:
            raise ValueError("TRACK_METADATA_ANNOTATION_ARRAY_LIMIT")
        values = []
        for _ in range(count):
            value, offset = read_encoded_value(dex, offset, depth + 1)
            values.append(value)
        return values, offset
    if value_type == 0x1d:  # VALUE_ANNOTATION
        _, offset = read_uleb(dex, offset)
        count, offset = read_uleb(dex, offset)
        if count > MAX_ANNOTATION_ELEMENTS:
            raise ValueError("TRACK_METADATA_NESTED_ANNOTATION_LIMIT")
        values = {}
        for _ in range(count):
            name_index, offset = read_uleb(dex, offset)
            name = dex.string(name_index)
            value, offset = read_encoded_value(dex, offset, depth + 1)
            values[name] = value
        return values, offset
    if value_type == 0x1e:  # VALUE_NULL
        return None, offset
    if value_type == 0x1f:  # VALUE_BOOLEAN
        return bool(arg), offset
    raise ValueError("TRACK_METADATA_ANNOTATION_VALUE_UNSUPPORTED")


def parse_annotation_set(dex, set_offset: int):
    if not set_offset:
        return []
    count = dex.u32(set_offset)
    if count > MAX_ANNOTATIONS_PER_SET:
        raise ValueError("TRACK_METADATA_ANNOTATION_SET_LIMIT")
    dex.bounds(set_offset + 4, count * 4)
    result = []
    for index in range(count):
        annotation_offset = dex.u32(set_offset + 4 + index * 4)
        dex.bounds(annotation_offset, 2)
        cursor = annotation_offset + 1  # visibility byte
        type_index, cursor = read_uleb(dex, cursor)
        annotation_type = dex.descriptor(type_index)
        element_count, cursor = read_uleb(dex, cursor)
        if element_count > MAX_ANNOTATION_ELEMENTS:
            raise ValueError("TRACK_METADATA_ANNOTATION_ELEMENT_LIMIT")
        elements = {}
        for _ in range(element_count):
            name_index, cursor = read_uleb(dex, cursor)
            name = dex.string(name_index)
            value, cursor = read_encoded_value(dex, cursor)
            elements[name] = value
        result.append((annotation_type, elements))
    return result


def method_annotation_sets(dex):
    emitted = 0
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(base))
        class_flags = dex.u32(base + 4)
        # Retrofit service interfaces live in the signed Yandex remote API
        # namespace. Exclude app models, UI and unrelated annotation-heavy code.
        if not (class_flags & 0x0200) or "/remote/" not in owner.lower():
            continue
        directory = dex.u32(base + 20)
        if not directory:
            continue
        field_count = dex.u32(directory + 4)
        method_count = dex.u32(directory + 8)
        parameter_count = dex.u32(directory + 12)
        if max(field_count, method_count, parameter_count) > MAX_ANNOTATED_METHODS:
            raise ValueError("TRACK_METADATA_ANNOTATION_DIRECTORY_LIMIT")
        method_base = directory + 16 + field_count * 8
        dex.bounds(method_base, method_count * 8)
        for index in range(method_count):
            method_index = dex.u32(method_base + index * 8)
            set_offset = dex.u32(method_base + index * 8 + 4)
            method = dex.method(method_index)
            if method[0] != owner:
                raise ValueError("TRACK_METADATA_ANNOTATION_OWNER_DRIFT")
            emitted += 1
            if emitted > MAX_ANNOTATED_METHODS:
                raise ValueError("TRACK_METADATA_ANNOTATED_METHOD_LIMIT")
            yield method, set_offset


def annotation_strings(annotations):
    """Return only exact Retrofit HTTP method/path annotations."""
    paths = []
    signature_parts = []
    for annotation_type, elements in annotations:
        if annotation_type in HTTP_ANNOTATIONS:
            path = elements.get("value")
            if annotation_type.endswith("/HTTP;"):
                path = elements.get("path", path)
            if isinstance(path, str) and len(path) <= 200:
                paths.append(path)
        elif annotation_type == SIGNATURE_ANNOTATION:
            raw = elements.get("value")
            if isinstance(raw, list):
                signature_parts.extend(x for x in raw if isinstance(x, str))
    return paths, "".join(signature_parts)


def is_track_metadata_path(path: str) -> bool:
    if not isinstance(path, str) or not path or len(path) > 200:
        return False
    clean = path.split("?", 1)[0].strip("/")
    parts = [part for part in clean.split("/") if part]
    if not parts or parts[0].lower() not in ("track", "tracks"):
        return False
    # Keep only the primary track resource and its full-info representation.
    # Exclude download, file-info, lyrics, similar, trailer and other subroutes.
    if len(parts) == 1:
        return True
    if len(parts) == 2 and (
            re.fullmatch(r"\{[A-Za-z0-9_]+\}", parts[1])
            or re.fullmatch(r"[0-9]+", parts[1])):
        return True
    if len(parts) == 3 and parts[2].lower() == "full-info":
        return True
    return False


def method_return_descriptor(proto: str) -> str:
    close = proto.find(")")
    return proto[close + 1:] if close >= 0 else ""


def has_track_response(method, generic_signature: str) -> bool:
    return (method_return_descriptor(method[2]) == TRACK
            or TRACK in generic_signature)


def has_album_response(method, generic_signature: str) -> bool:
    return (method_return_descriptor(method[2]) == ALBUM
            or ALBUM in generic_signature)


def parse_signed_archive(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("TRACK_METADATA_AUDIT_PRIVATE_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES:
        raise ValueError("TRACK_METADATA_PINNED_XAPK_SIZE")
    if trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("TRACK_METADATA_PINNED_XAPK_HASH")
    with tempfile.TemporaryDirectory(prefix="celikom-track-metadata-api-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("TRACK_METADATA_SIGNED_16_SPLITS_REQUIRED")
        verified = audit.verify_split_set(splits)
        if verified.get("verified_issuer_signed_splits") != 16:
            raise ValueError("TRACK_METADATA_PUBLISHER_SIGNATURE_REQUIRED")
        bases = []
        dexes = []
        for apk in splits:
            metadata = trusted.package_metadata(apk)
            if (metadata.get("name") != trusted.EXPECTED_PACKAGE
                    or metadata.get("versionCode") != trusted.EXPECTED_VERSION_CODE):
                raise ValueError("TRACK_METADATA_SIGNED_PACKAGE_VERSION")
            if not metadata.get("split"):
                bases.append(apk)
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        continue
                    if member.file_size > audit.DEX_MAX:
                        raise ValueError("TRACK_METADATA_DEX_SIZE_LIMIT")
                    dexes.append(audit.Dex(archive.read(member.filename)))
        if len(bases) != 1 or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("TRACK_METADATA_SIGNED_BASE_REQUIRED")
        if len(dexes) != 6:
            raise ValueError("TRACK_METADATA_EXACT_SIX_DEX_REQUIRED")
        return inspect_dexes(dexes)


def inspect_dexes(dexes):
    endpoint_methods = {}
    track_response_methods = {}
    album_response_methods = {}
    for dex in dexes:
        for method, set_offset in method_annotation_sets(dex):
            annotations = parse_annotation_set(dex, set_offset)
            paths, generic_signature = annotation_strings(annotations)
            matched_paths = [path for path in paths if is_track_metadata_path(path)]
            if not matched_paths:
                continue
            if len(matched_paths) > 1:
                raise ValueError("TRACK_METADATA_MULTIPLE_HTTP_PATH_ANNOTATIONS")
            if method in endpoint_methods:
                raise ValueError("TRACK_METADATA_DUPLICATE_ENDPOINT_METHOD")
            endpoint_methods[method] = matched_paths[0]
            if has_track_response(method, generic_signature):
                track_response_methods[method] = matched_paths[0]
            if has_album_response(method, generic_signature):
                album_response_methods[method] = matched_paths[0]
    if len(endpoint_methods) > MAX_TRACK_ENDPOINTS:
        raise ValueError("TRACK_METADATA_ENDPOINT_BOUND")

    callers = {method: set() for method in endpoint_methods}
    callsite_count = 0
    for dex in dexes:
        for caller, _flags, code_offset in audit.method_definitions_with_flags(dex):
            if not code_offset:
                continue
            for _pc, opcode, words in audit.instructions(dex, code_offset):
                if opcode not in audit.INVOKES:
                    continue
                target = dex.method(words[1])
                if target not in callers:
                    continue
                callers[target].add(caller)
                callsite_count += 1
                if callsite_count > MAX_CALLS:
                    raise ValueError("TRACK_METADATA_CALLSITE_BOUND")

    caller_role_counts = {}
    caller_track_formal_count = 0
    caller_album_formal_count = 0
    response_callsite_count = 0
    response_source_role_callers = set()
    for method in track_response_methods:
        for caller in callers.get(method, ()):
            role = SOURCE_ROLE_OWNERS.get(caller[0], "OTHER")
            caller_role_counts[role] = caller_role_counts.get(role, 0) + 1
            types = audit.parse_types(caller[2])
            if TRACK in types:
                caller_track_formal_count += 1
            if ALBUM in types:
                caller_album_formal_count += 1
            if role != "OTHER":
                response_source_role_callers.add((method, caller))
            response_callsite_count += 1

    summary = {
        "signed_dex_count": len(dexes),
        "primary_track_metadata_endpoint_method_count": len(endpoint_methods),
        "endpoint_response_exact_track_model_method_count": len(track_response_methods),
        "endpoint_response_exact_album_model_method_count": len(album_response_methods),
        "track_model_response_direct_callsite_count": response_callsite_count,
        "track_model_response_direct_caller_method_count": sum(
            len(callers.get(method, ())) for method in track_response_methods),
        "track_model_response_known_source_role_caller_count": len(response_source_role_callers),
        "track_model_response_caller_with_track_formal_count": caller_track_formal_count,
        "track_model_response_caller_with_album_formal_count": caller_album_formal_count,
        "track_model_response_caller_role_categories": dict(sorted(caller_role_counts.items())),
        "private_vendor_method_field_names_values_and_paths_disclosed": False,
        "verdict": (
            "SIGNED_TRACK_METADATA_ENDPOINT_RETURNS_EXACT_TRACK_MODEL"
            if track_response_methods
            else "NO_EXACT_TRACK_MODEL_RESPONSE_ON_PRIMARY_TRACK_ENDPOINT"
            if endpoint_methods
            else "NO_PRIMARY_TRACK_METADATA_ENDPOINT_IN_SIGNED_120"
        ),
    }
    return summary


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    summary = parse_signed_archive(args.xapk)
    print("A1_SIGNED_TRACK_METADATA_API=" + json.dumps(summary, sort_keys=True))
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as output:
            output.write("\n### Exact signed #120 Track metadata API route\n\n")
            output.write("| Check | Result |\n|---|---:|\n")
            for key, value in summary.items():
                if isinstance(value, (str, int, bool)):
                    output.write(f"| {key} | {value} |\n")
            output.write("\nThis is a static endpoint/response-shape audit only; it is not a current-selection or issuer receipt.\n")


if __name__ == "__main__":
    main()
