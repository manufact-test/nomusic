#!/usr/bin/env python3
"""NAV17 signed 2025 read-only bounded consumer audit of exact Exo factory.

Counts exact invoke sites of Yandex download2.exo.c.for and typed uses of its
LOr2$a return. This is a *static* factory-consumer locator, not active playback
or same-object proof. It never reads private values, media, data specs or audio.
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

EXO_FACTORY = ("Lcom/yandex/music/shared/player/download2/exo/c;", "for",
               "(LdA9;LQAa;Lmu3;LgA9;)LOr2$a;")
SOURCE_FACTORY_INTERFACE = "LOr2$a;"
SOURCE_INSTANCE_INTERFACE = "LCC2;"
RDS_FACTORY = (
    "Lcom/yandex/music/shared/player/download2/exo/RetryingBalancingDataSource$b;",
    "for", "()LCC2;",
)
MAX_TYPED_REFERENCES = 192
MAX_EXACT_FACTORY_CALLS = 48
MAX_REFERENCE_CALLS = 128
MAX_CALLERS_REPORTED = 56
MAX_CLASS_METHODS = 64


def related_method(method):
    """Only exact factory/typed interface contract; no inferred signatures."""
    owner, _name, signature = method
    params = audit.parse_types(signature)
    result = signature.split(")", 1)[1]
    return (
        method == EXO_FACTORY or method == RDS_FACTORY
        or owner == SOURCE_FACTORY_INTERFACE
        or SOURCE_FACTORY_INTERFACE in params
        or result == SOURCE_FACTORY_INTERFACE
    )


def class_metadata(dex, cls):
    for i in range(dex.class_count):
        pos = dex.class_offset + 32 * i
        name = dex.descriptor(dex.u32(pos))
        if name == cls:
            sup_idx = dex.u32(pos + 8)
            parent = None if sup_idx == 0xFFFFFFFF else dex.descriptor(sup_idx)
            off = dex.u32(pos + 12)
            interfaces = []
            if off:
                count = dex.u32(off)
                if count > 64:
                    raise ValueError("EXO_FACTORY_INTERFACE_ANCESTRY_LIMIT")
                interfaces = [dex.descriptor(dex.u16(off + 4 + 2 * j)) for j in range(count)]
            return {"defined": True, "superclass": parent, "interfaces": interfaces,
                    "access_flags": dex.u32(pos + 4)}
    return {"defined": False}


def scan_signed(apks):
    dexes = []
    profile = {}
    typed_methods = set()
    defined = set()
    for apk in apks:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("EXO_FACTORY_DEX_SIZE_LIMIT")
                dex = audit.Dex(archive.read(entry.filename))
                dexes.append(dex)
                for cls in (
                    SOURCE_FACTORY_INTERFACE, SOURCE_INSTANCE_INTERFACE,
                    EXO_FACTORY[0], RDS_FACTORY[0],
                ):
                    meta = class_metadata(dex, cls)
                    if meta["defined"]:
                        if cls in defined:
                            raise ValueError("EXO_FACTORY_DUPLICATE_CLASS")
                        defined.add(cls)
                        profile[cls] = meta
                for i in range(dex.method_count):
                    method = dex.method(i)
                    if related_method(method):
                        typed_methods.add(method)
                        if len(typed_methods) > MAX_TYPED_REFERENCES:
                            raise ValueError("EXO_FACTORY_TYPED_REFERENCE_LIMIT")

    if len(dexes) != 6:
        raise ValueError("EXPECTED_EXACT_SIX_SIGNED_DEX")
    if EXO_FACTORY not in typed_methods:
        raise ValueError("EXPECTED_EXO_FACTORY_REFERENCE_ABSENT")
    if RDS_FACTORY not in typed_methods:
        raise ValueError("EXPECTED_RDS_FACTORY_REFERENCE_ABSENT")

    direct_sites = []
    typed_sites = []
    exact_count = 0
    rds_count = 0
    typed_count = 0
    for dex in dexes:
        for caller, _flags, code_off in audit.method_definitions_with_flags(dex):
            for ordinal, op, words in audit.instructions(dex, code_off):
                if op not in audit.INVOKES or not 0x6E <= op <= 0x78:
                    continue
                callee = dex.method(words[1])
                if callee == EXO_FACTORY or callee == RDS_FACTORY:
                    if callee == EXO_FACTORY:
                        exact_count += 1
                    else:
                        rds_count += 1
                    if exact_count + rds_count > MAX_EXACT_FACTORY_CALLS:
                        raise ValueError("EXO_FACTORY_EXACT_CALL_LIMIT")
                    direct_sites.append({
                        "caller_owner": caller[0], "caller_method": caller[1],
                        "caller_signature": caller[2],
                        "ordinal": ordinal, "callee_kind": (
                            "EXO_FACTORY" if callee == EXO_FACTORY else "RDS_FACTORY"),
                        "invoke_opcode": op,
                    })
                elif callee in typed_methods:
                    typed_count += 1
                    if typed_count > MAX_REFERENCE_CALLS:
                        raise ValueError("EXO_FACTORY_TYPED_CALL_LIMIT")
                    if len(typed_sites) < MAX_CALLERS_REPORTED:
                        typed_sites.append({
                            "caller_owner": caller[0], "caller_method": caller[1],
                            "caller_signature": caller[2],
                            "ordinal": ordinal, "callee_owner": callee[0],
                            "callee_method": callee[1],
                            "callee_signature": callee[2],
                        })

    # The returned factory or same typed formal parameter is a candidate
    # only: do NOT infer runtime object selection from a method ref.
    return {
        "verdict": "SIGNED_EXO_FACTORY_TYPED_CONSUMER_CANDIDATES_ONLY",
        "six_signed_dex": len(dexes),
        "exact_factory_defined": EXO_FACTORY[0] in defined,
        "source_factory_interface_defined": SOURCE_FACTORY_INTERFACE in defined,
        "source_instance_interface_defined": SOURCE_INSTANCE_INTERFACE in defined,
        "source_factory_interface_profile": profile.get(SOURCE_FACTORY_INTERFACE),
        "source_instance_interface_profile": profile.get(SOURCE_INSTANCE_INTERFACE),
        "source_factory_direct_callsites": exact_count,
        "retrying_datasource_factory_direct_callsites": rds_count,
        "typed_factory_related_method_refs": len(typed_methods),
        "typed_factory_related_direct_callsites": typed_count,
        "exact_factory_calls": direct_sites,
        "typed_method_references": [
            {"owner": m[0], "method": m[1], "signature": m[2]}
            for m in sorted(typed_methods)[:MAX_TYPED_REFERENCES]
        ],
        "typed_callsites": typed_sites,
        "typed_callsites_truncated": typed_count > len(typed_sites),
        "runtime_dispatch_or_same_return_object_to_player_proven": False,
        "active_selected_track_or_decoder_proven": False,
        "stage_b_replacement_or_audio_proven": False,
        "private_values_ids_urls_tokens_or_audio_read": False,
    }



LG_LB_BUILD = ("LgLb;", "for", "()V")
LL_LB_ADAPT = ("LlLb;", "if", "(LdA9;LQAa;LOf6;LgA9;)LIr8;")
AS2_CONSTRUCTOR = ("Las2;", "<init>", "(LOf6;LOr2$a;)V")
LIr8_CONSTRUCTOR = ("LIr8;", "<init>", "(LOf6;LCC2$a;LlC2;LPF3;LNP5;ILSr4;)V")
EXACT_DIRECT_TARGETS = frozenset({LG_LB_BUILD, LL_LB_ADAPT, AS2_CONSTRUCTOR, LIr8_CONSTRUCTOR})


def _exact_call_events(events, target):
    return [
        event for event in events
        if event.get("kind") == "CALL_ARGUMENT_PROVENANCE"
        and (
            event.get("callee", {}).get("owner"),
            event.get("callee", {}).get("method"),
            event.get("callee", {}).get("signature"),
        ) == target
    ]


def _reference_argument(event, position):
    return next((
        argument for argument in event.get("reference_arguments", ())
        if argument.get("argument_position") == position
    ), None)


def _has_parameter_identity(argument, identity_type):
    if not argument:
        return False
    return any(
        row.get("identity_type") == identity_type
        and "CALLER_TYPED_PARAMETER" in row.get("origins", ())
        for row in argument.get("identity_origins", ())
    )


def _is_exact_call_producer(producer, target, ordinal):
    return (
        isinstance(producer, dict)
        and producer.get("owner") == target[0]
        and producer.get("method") == target[1]
        and producer.get("signature") == target[2]
        and producer.get("ordinal") == ordinal
    )


def source_adapter_entry_child_return_order(events):
    """Prove the exact LlLb.if entry -> Las2 child -> LlLb.if return chain.

    The inner c.for result must be the exact factory argument consumed by Las2,
    the exact Of6 child parameter must reach that constructor, and the same
    Las2 instance must be returned through the adapter's Ir8 result.
    """
    factory_calls = _exact_call_events(events, EXO_FACTORY)
    child_constructors = _exact_call_events(events, LIr8_CONSTRUCTOR)
    if len(factory_calls) != 1 or len(child_constructors) != 1:
        return {
            "status": "EXACT_CALLSITE_COUNT_UNPROVEN",
            "factory_call_count": len(factory_calls),
            "child_constructor_count": len(child_constructors),
        }

    factory_call = factory_calls[0]
    child_constructor = child_constructors[0]
    factory_ordinal = factory_call.get("ordinal")
    child_ordinal = child_constructor.get("ordinal")
    if not isinstance(factory_ordinal, int) or not isinstance(child_ordinal, int):
        return {"status": "CALLSITE_ORDINAL_MISSING"}
    if factory_ordinal >= child_ordinal:
        return {
            "status": "INNER_FACTORY_NOT_BEFORE_CHILD",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    descriptor_argument = next((
        argument for argument in factory_call.get("reference_arguments", ())
        if argument.get("declared_argument_type") == "LQAa;"
    ), None)
    if not _has_parameter_identity(descriptor_argument, "EXTRA_OBJECT:LQAa;"):
        return {
            "status": "DESCRIPTOR_PARAMETER_IDENTITY_MISSING",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    child_receiver = _reference_argument(child_constructor, 0)
    child_item = _reference_argument(child_constructor, 1)
    child_factory = _reference_argument(child_constructor, 2)
    if not _has_parameter_identity(child_item, "EXTRA_OBJECT:LOf6;"):
        return {
            "status": "CHILD_ITEM_PARAMETER_IDENTITY_MISSING",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    if not _is_exact_call_producer(
        child_factory.get("producer") if child_factory else None,
        EXO_FACTORY, factory_ordinal
    ):
        return {
            "status": "EXACT_FACTORY_RESULT_NOT_PASSED_TO_CHILD",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    child_producer = child_receiver.get("producer") if child_receiver else None
    if not (
        isinstance(child_producer, dict)
        and child_producer.get("kind") == "NEW_INSTANCE"
        and child_producer.get("type") == "LIr8;"
        and isinstance(child_producer.get("ordinal"), int)
        and child_producer.get("ordinal") < child_ordinal
    ):
        return {
            "status": "EXACT_CHILD_INSTANCE_NOT_PROVEN",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    matching_returns = [
        event for event in events
        if event.get("kind") == "RETURN_TYPED_IDENTITY"
        and event.get("identity_type") == "EXTRA_OBJECT:LIr8;"
        and event.get("producer") == child_producer
        and isinstance(event.get("ordinal"), int)
        and event.get("ordinal") > child_ordinal
    ]
    if not matching_returns:
        return {
            "status": "EXACT_CHILD_NOT_RETURNED_BY_ADAPTER",
            "inner_factory_call_ordinal": factory_ordinal,
            "child_constructor_call_ordinal": child_ordinal,
        }

    return {
        "status": "ENTRY_CHILD_RETURN",
        "outer_adapter_method": "LlLb.if",
        "child_source_class": "LIr8;",
        "outer_adapter_entry_before_body": True,
        "inner_factory_call_ordinal": factory_ordinal,
        "child_constructor_call_ordinal": child_ordinal,
        "outer_adapter_return_ordinal": min(
            event["ordinal"] for event in matching_returns
        ),
        "same_descriptor_parameter_reaches_inner_factory": True,
        "same_child_item_parameter_reaches_constructor": True,
        "same_inner_factory_result_reaches_child_constructor": True,
        "same_constructed_child_instance_returned": True,
    }


def inspect_exact_source_adapter(apks):
    """One already-grounded Exo->Las2/LIr8 junction and exact callers only."""
    target_defs = {}
    class_profiles = {}
    direct_calls = []
    call_count = 0
    for apk in apks:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for cls in ("LgLb;", "LlLb;", "Las2;", "LIr8;"):
                    metadata = class_metadata(dex, cls)
                    if metadata["defined"]:
                        if cls in class_profiles:
                            raise ValueError("EXO_ADAPTER_CLASS_DUPLICATE")
                        class_profiles[cls] = metadata
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    if method in EXACT_DIRECT_TARGETS:
                        if method in target_defs:
                            raise ValueError("EXO_ADAPTER_METHOD_DUPLICATE")
                        target_defs[method] = (dex, flags, code_off)
                    for ordinal, op, words in audit.instructions(dex, code_off):
                        if op not in audit.INVOKES or not 0x6E <= op <= 0x78:
                            continue
                        callee = dex.method(words[1])
                        if callee not in EXACT_DIRECT_TARGETS:
                            continue
                        call_count += 1
                        if call_count > 80:
                            raise ValueError("EXO_ADAPTER_CALLSITE_LIMIT")
                        if len(direct_calls) < 48:
                            direct_calls.append({
                                "caller_owner": method[0], "caller_method": method[1],
                                "caller_signature": method[2],
                                "callee_owner": callee[0], "callee_method": callee[1],
                                "callee_signature": callee[2], "ordinal": ordinal,
                                "invoke_opcode": op,
                            })
    focused_traces = []
    for target in (LG_LB_BUILD, LL_LB_ADAPT, AS2_CONSTRUCTOR):
        row = target_defs.get(target)
        if row is None:
            focused_traces.append({
                "owner": target[0], "method": target[1],
                "body_found": False,
            })
            continue
        dex, flags, code_off = row
        if not code_off:
            focused_traces.append({
                "owner": target[0], "method": target[1],
                "body_found": False,
            })
            continue
        try:
            trace = audit.trace_identity_method(
                dex, target, flags, code_off,
                extra_identity_types=("LOr2$a;", "LOf6;", "Las2;", "LQAa;", "LIr8;"),
                capture_argument_provenance_targets={
                    EXO_FACTORY, AS2_CONSTRUCTOR,
                },
                track_fields_from_any_receiver=True,
            )
            selected_events = [
                ev for ev in trace.get("events", ())
                if (
                    ev.get("kind") == "CALL_ARGUMENT_PROVENANCE"
                    and (ev["callee"]["owner"], ev["callee"]["method"],
                         ev["callee"]["signature"])
                    in {EXO_FACTORY, AS2_CONSTRUCTOR}
                ) or (
                    ev.get("kind") in {
                        "MOVE_RESULT_TYPED_IDENTITY", "FIELD_STORE_TYPED_IDENTITY",
                        "FIELD_READ_TYPED_IDENTITY", "CONSTRUCTOR_TYPED_IDENTITY",
                        "NEW_INSTANCE_TYPED_IDENTITY", "RETURN_TYPED_IDENTITY",
                    }
                    and ("EXTRA_OBJECT:LOr2$a;" in str(ev)
                         or "EXTRA_OBJECT:LOf6;" in str(ev)
                         or "EXTRA_OBJECT:Las2;" in str(ev)
                         or "EXTRA_OBJECT:LIr8;" in str(ev))
                )
            ]
            focused_traces.append({
                "owner": target[0], "method": target[1],
                "body_found": True,
                "branch_seen_aliases_cleared": trace.get(
                    "branch_seen_aliases_cleared"),
                "outer_source_adapter_chain": (
                    source_adapter_entry_child_return_order(trace.get("events", ()))
                    if target == LL_LB_ADAPT else None
                ),
                "selected_events": selected_events[:48],
                "selected_events_truncated": len(selected_events) > 48,
            })
        except (audit.DexError, ValueError) as exc:
            code = str(exc)
            focused_traces.append({
                "owner": target[0], "method": target[1],
                "body_found": True, "trace_complete": False,
                "safe_error": code if re.fullmatch("[A-Z0-9_]{1,80}", code) else None,
            })
    return {
        "exact_adapter_class_profiles": class_profiles,
        "exact_adapter_direct_call_count": call_count,
        "exact_adapter_direct_calls": direct_calls,
        "exact_adapter_callers_truncated": call_count > len(direct_calls),
        "exact_adapter_method_traces": focused_traces,
        "outer_source_adapter_entry_child_return": next((
            row["outer_source_adapter_chain"]
            for row in focused_traces
            if row.get("owner") == LL_LB_ADAPT[0]
            and row.get("method") == LL_LB_ADAPT[1]
            and row.get("outer_source_adapter_chain") is not None
        ), {"status": "ADAPTER_TRACE_NOT_AVAILABLE"}),
        "runtime_owner_selection_or_decoder_proven": False,
    }


MEDIA_SOURCE_CANDIDATE = "LZB3;"
SOURCE_RELEVANT = frozenset({
    "LgLb;", "Las2;", "LlLb;", "LZB3;", "LZB3$a;", "LIr8;",
    "LOr2$a;", "LOf6;", "LWT1;", "LsO7;", "LBs4;",
    "LfH7;", "LrD0;", "LA14;", "Lp24;", "Lwq2;",
})


def inspect_exact_media_source_interface(apks):
    """Inspect *only* the exact LZB3 interface now proven on Las2 and LgLb."""
    profiles = {}
    declared_methods = {}
    typed_refs = set()
    owner_ref_counts = {}
    typed_direct_call_count = 0
    typed_direct_callers = []
    max_refs = 384
    max_callsites = 512
    targets = {"LZB3;", "LZB3$a;", "Las2;", "LgLb;", "LIr8;", "LdC0;"}
    dexes = []
    for apk in apks:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                dexes.append(dex)
                for cls in targets:
                    meta = class_metadata(dex, cls)
                    if meta["defined"]:
                        if cls in profiles:
                            raise ValueError("MEDIA_SOURCE_CANDIDATE_CLASS_DUPLICATE")
                        profiles[cls] = meta
                for i in range(dex.method_count):
                    method = dex.method(i)
                    if method[0] == MEDIA_SOURCE_CANDIDATE or MEDIA_SOURCE_CANDIDATE in (
                        *audit.parse_types(method[2]), method[2].split(")", 1)[1]
                    ):
                        typed_refs.add(method)
                        if len(typed_refs) > max_refs:
                            raise ValueError("MEDIA_SOURCE_CANDIDATE_TYPED_REF_LIMIT")
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    if method[0] not in targets:
                        continue
                    rows = declared_methods.setdefault(method[0], [])
                    if len(rows) >= 72:
                        raise ValueError("MEDIA_SOURCE_CANDIDATE_DECLARED_METHOD_LIMIT")
                    rows.append({
                        "method": method[1], "signature": method[2],
                        "access_flags": flags, "has_body": bool(code_off),
                    })
    for method in typed_refs:
        owner_ref_counts[method[0]] = owner_ref_counts.get(method[0], 0) + 1
    for dex in dexes:
        for caller, _flags, code_off in audit.method_definitions_with_flags(dex):
            for ordinal, op, words in audit.instructions(dex, code_off):
                if op not in audit.INVOKES or not 0x6E <= op <= 0x78:
                    continue
                callee = dex.method(words[1])
                if callee not in typed_refs:
                    continue
                typed_direct_call_count += 1
                if typed_direct_call_count > max_callsites:
                    raise ValueError("MEDIA_SOURCE_CANDIDATE_TYPED_CALL_LIMIT")
                # Only these grounded known Player/source owners; never all caller values.
                if caller[0] in SOURCE_RELEVANT and len(typed_direct_callers) < 36:
                    typed_direct_callers.append({
                        "caller_owner": caller[0], "caller_method": caller[1],
                        "caller_signature": caller[2], "callee_owner": callee[0],
                        "callee_method": callee[1], "callee_signature": callee[2],
                        "ordinal": ordinal,
                    })
    referenced_player_owners = sorted(
        owner for owner in owner_ref_counts if owner in SOURCE_RELEVANT
    )
    return {
        "exact_source_candidate_interface": MEDIA_SOURCE_CANDIDATE,
        "candidate_class_profiles": profiles,
        "candidate_declared_methods": declared_methods,
        "candidate_typed_method_reference_count": len(typed_refs),
        "candidate_typed_method_owners": [
            {"owner": owner, "method_ref_count": count}
            for owner, count in sorted(owner_ref_counts.items())
        ][:90],
        "candidate_typed_method_owners_truncated": len(owner_ref_counts) > 90,
        "candidate_exact_typed_method_refs": [
            {"owner": m[0], "method": m[1], "signature": m[2]}
            for m in sorted(typed_refs) if m[0] in SOURCE_RELEVANT
        ][:90],
        "candidate_typed_direct_callsite_count": typed_direct_call_count,
        "candidate_source_or_player_side_direct_calls": typed_direct_callers,
        "grounded_player_or_source_typed_owners": referenced_player_owners,
        "actual_selected_player_source_or_decoder_proven": False,
    }

def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("EPHEMERAL_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES:
        raise ValueError("EXO_FACTORY_XAPK_SIZE_MISMATCH")
    if trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("EXO_FACTORY_XAPK_SHA_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-exo-factory-consumer-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("EXO_FACTORY_SPLIT_COUNT_MISMATCH")
        signed = audit.verify_split_set(splits)
        if signed.get("verified_issuer_signed_splits") != 16:
            raise ValueError("EXO_FACTORY_ISSUER_SIGNATURE_MISMATCH")
        bases = []
        for apk in splits:
            meta = trusted.package_metadata(apk)
            if (meta.get("name") != trusted.EXPECTED_PACKAGE
                    or meta.get("versionCode") != trusted.EXPECTED_VERSION_CODE):
                raise ValueError("EXO_FACTORY_VERSION_MISMATCH")
            if not meta.get("split"):
                bases.append(apk)
        if len(bases) != 1 or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("EXO_FACTORY_NAV17_BASE_MISMATCH")
        report = scan_signed(splits)
        adapter_report = inspect_exact_source_adapter(splits)
        media_source_report = inspect_exact_media_source_interface(splits)
    return {**report, **adapter_report, **media_source_report, "verified_exact_nav17_signed_original": True, "ephemeral_read_only": True}


if __name__ == "__main__":
    args = argparse.ArgumentParser(description=__doc__)
    args.add_argument("--xapk", type=Path, required=True)
    parsed = args.parse_args()
    try:
        print(json.dumps(run(parsed.xapk), ensure_ascii=False, sort_keys=True))
    except (RuntimeError, ValueError, audit.DexError, OSError, zipfile.BadZipFile) as exc:
        code = str(exc)
        print(json.dumps({
            "verdict": "EXO_FACTORY_TYPED_AUDIT_INCOMPLETE",
            "error_class_only": type(exc).__name__,
            "safe_error_code": code if re.fullmatch("[A-Z0-9_]{1,80}", code) else None,
            "stage_b_replacement_or_audio_proven": False,
        }))
        raise SystemExit(2)
