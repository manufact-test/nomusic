#!/usr/bin/env python3
"""A1-405 bounded original-signed MediaSession producer audit; counts only.

Proximity to Track/Source never implies Publisher ID or current-song proof.
No raw track IDs, class/method names, media or signed bytes are exported.
"""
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
ITEM = "LOf6;"
SOURCES = {
    "LGp0;": "TRACK_REQUEST", "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW", "LcA9;": "MAIN_SOURCE",
    "LRAa;": "SOURCE_CONTINUATION", "LiLb;": "MEDIAITEM_SOURCE",
    TRACK: "TRACK_MODEL",
}
READ_FIELD_OPS = {0x52, 0x53, 0x54, 0x55, 0x60, 0x61, 0x62}
MAX_METHODS = 800000
MAX_PRODUCERS = 128
MAX_UPSTREAM = 4096


def is_metadata_setter(target):
    owner, name, proto = target
    return (name == "setMetadata"
            and ("MediaMetadata;" in proto or "MediaMetadataCompat;" in proto)
            and ("MediaSession" in owner or "/session/" in owner.lower()))


def kind(target):
    if target[0] == "Landroid/media/session/MediaSession;":
        return "ANDROID_MEDIASESSION"
    if "MediaSessionCompat" in target[0]:
        return "SUPPORT_MEDIASESSION_COMPAT"
    return "OTHER_SESSION"


def inspect(splits):
    producers = {}
    visited = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if not code:
                        continue
                    visited += 1
                    if visited > MAX_METHODS:
                        raise ValueError("A1_405_MEDIA_PRODUCER_METHOD_BOUND")
                    targets = []
                    source_calls = set()
                    track_fields = track_calls = item_calls = builder_puts = media_keys = 0
                    for _pc, op, words in audit.instructions(dex, code):
                        if op in (0x1a, 0x1b):
                            index = words[1] if op == 0x1a else words[1] | (words[2] << 16)
                            if dex.string(index) in ("android.media.metadata.MEDIA_ID", "MEDIA_ID"):
                                media_keys += 1
                        if op in READ_FIELD_OPS:
                            owner, _name, field_type = audit.field_id(dex, words[1])
                            if owner == TRACK or field_type == TRACK:
                                track_fields += 1
                        if op not in audit.INVOKES:
                            continue
                        callee = dex.method(words[1])
                        if is_metadata_setter(callee):
                            targets.append(kind(callee))
                        if callee[0] == "Landroid/media/MediaMetadata$Builder;" and callee[1] == "putString":
                            builder_puts += 1
                        if callee[0] == TRACK:
                            track_calls += 1
                        if callee[0] == ITEM:
                            item_calls += 1
                        if callee[0] in SOURCES:
                            source_calls.add(SOURCES[callee[0]])
                    if targets:
                        if method in producers or len(producers) >= MAX_PRODUCERS:
                            raise ValueError("A1_405_MEDIA_PRODUCER_DUPLICATE_OR_BOUND")
                        producers[method] = {
                            "targets": targets,
                            "track_formal": TRACK in audit.parse_types(method[2]),
                            "item_formal": ITEM in audit.parse_types(method[2]),
                            "track_fields": track_fields,
                            "track_calls": track_calls,
                            "item_calls": item_calls,
                            "builder_puts": builder_puts,
                            "media_keys": media_keys,
                            "source_calls": len(source_calls),
                            "role": SOURCES.get(method[0], "OTHER"),
                        }

    onehop = 0
    onehop_track = 0
    onehop_item = 0
    onehop_roles = {}
    if producers:
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    dex = audit.Dex(archive.read(entry.filename))
                    for caller, _flags, code in audit.method_definitions_with_flags(dex):
                        if not code:
                            continue
                        for _pc, op, words in audit.instructions(dex, code):
                            if op not in audit.INVOKES or dex.method(words[1]) not in producers:
                                continue
                            onehop += 1
                            if onehop > MAX_UPSTREAM:
                                raise ValueError("A1_405_MEDIA_PRODUCER_UPSTREAM_BOUND")
                            onehop_track += int(TRACK in audit.parse_types(caller[2]))
                            onehop_item += int(ITEM in audit.parse_types(caller[2]))
                            role = SOURCES.get(caller[0], "OTHER")
                            onehop_roles[role] = onehop_roles.get(role, 0) + 1

    types = {}
    roles = {}
    for value in producers.values():
        for label in value["targets"]:
            types[label] = types.get(label, 0) + 1
        roles[value["role"]] = roles.get(value["role"], 0) + 1
    facts = {
        "signed_methods_scanned": visited,
        "mediasession_metadata_setter_call_count": sum(map(len, (v["targets"] for v in producers.values()))),
        "direct_producer_method_count": len(producers),
        "direct_target_categories": dict(sorted(types.items())),
        "direct_producer_owner_categories": dict(sorted(roles.items())),
        "direct_producer_track_formal_count": sum(v["track_formal"] for v in producers.values()),
        "direct_producer_mediaitem_formal_count": sum(v["item_formal"] for v in producers.values()),
        "direct_producer_track_field_read_count": sum(v["track_fields"] for v in producers.values()),
        "direct_producer_track_model_call_count": sum(v["track_calls"] for v in producers.values()),
        "direct_producer_mediaitem_model_call_count": sum(v["item_calls"] for v in producers.values()),
        "direct_producer_metadata_builder_put_count": sum(v["builder_puts"] for v in producers.values()),
        "direct_producer_media_id_literal_count": sum(v["media_keys"] for v in producers.values()),
        "direct_producer_source_role_count": sum(v["source_calls"] for v in producers.values()),
        "onehop_caller_count": onehop,
        "onehop_track_formal_count": onehop_track,
        "onehop_mediaitem_formal_count": onehop_item,
        "onehop_owner_role_categories": dict(sorted(onehop_roles.items())),
        "exact_source_to_mediasession_revision_proven": False,
        "raw_original_identity_or_binary_exported": False,
        "verdict": ("PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN"
                    if producers else "NO_DIRECT_SIGNED_MEDIASESSION_METADATA_CALLSITE"),
    }
    return facts


def run(xapk):
    if (os.environ.get("GITHUB_ACTIONS") != "true"
            or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_405_MEDIA_PRODUCER_PRIVATE_CI_ONLY")
    if (not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_405_PINNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-405-producer-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_405_SIGNED_SPLITS_REQUIRED")
        bases = [apk for apk in splits if not trusted.package_metadata(apk).get("split")]
        if (len(bases) != 1
                or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256):
            raise ValueError("A1_405_SIGNED_BASE_REQUIRED")
        return inspect(splits)


def selftest():
    assert is_metadata_setter(("Landroid/media/session/MediaSession;",
                              "setMetadata", "(Landroid/media/MediaMetadata;)V"))
    assert not is_metadata_setter(("Landroid/media/session/MediaSession;",
                                  "setPlaybackState", "(Ljava/lang/Object;)V"))
    assert kind(("Landroid/media/session/MediaSession;", "setMetadata", "")) == "ANDROID_MEDIASESSION"
    assert SOURCES["LGp0;"] == "TRACK_REQUEST"
    print("A1_405_MEDIA_PRODUCER_SELFTEST_PASS")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path)
    parser.add_argument("--selftest", action="store_true")
    args = parser.parse_args()
    if args.selftest:
        selftest()
    else:
        if args.xapk is None:
            parser.error("--xapk required")
        print("A1_405_SIGNED_MEDIA_PRODUCER=" + json.dumps(
            run(args.xapk), sort_keys=True, separators=(",", ":")))
