#!/usr/bin/env python3
"""A1-439: fail-closed read-only classification of the pinned signed queue census.

Input is the existing independently signed NAV17 exo_queue_slot_role_exact
JSON. This NEVER writes to the original queue, exposes private field names,
assumes a Playlist/MediaItem ABI, or equates queue movement with FileInfo reload.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path


def opaque_method_token(signature: object) -> str:
    if not isinstance(signature, list) or len(signature) != 3:
        raise ValueError("A1_439_METHOD_SIGNATURE_INVALID")
    return hashlib.sha256(
        json.dumps(signature, separators=(",", ":"), ensure_ascii=True).encode()
    ).hexdigest()[:16]


def evaluate(report: dict) -> dict:
    if report.get("verdict") != "NATIVE_QUEUE_SLOT_ROLE_MAP_STATIC_ONLY":
        raise ValueError("A1_439_EXACT_SIGNED_NAV17_VERDICT_REQUIRED")
    if report.get("verified_six_signed_dex") != 6:
        raise ValueError("A1_439_SIX_SIGNED_DEX_REQUIRED")
    if report.get("slot_aliases_have_no_exported_private_field_names") is not True:
        raise ValueError("A1_439_PRIVATE_FIELD_NAMES_NOT_REDACTED")
    if report.get("replacement_audio_connected") is not False:
        raise ValueError("A1_439_QUEUE_CENSUS_CANNOT_ATTEST_SOUND")
    front = report.get("exact_queue_front_successor", {})
    if front.get("old_front_to_exact_holder_successor_to_new_front") is not True:
        raise ValueError("A1_439_EXACT_FRONT_SUCCESSOR_UNPROVEN")

    rows = report.get("queue_holder_role_rows")
    if not isinstance(rows, list) or len(rows) > 100:
        raise ValueError("A1_439_QUEUE_ROWS_INVALID")
    microtraces = report.get("bounded_queue_register_microtraces", {})
    if not isinstance(microtraces, dict):
        raise ValueError("A1_439_QUEUE_MICROTRACES_INVALID")
    forbidden, possible, holder_mutation, no_mutation = [], [], [], []
    candidate_shapes = []
    for row in rows:
        signature = row.get("method")
        token = opaque_method_token(signature)
        events = row.get("events", [])
        if not isinstance(events, list) or len(events) > 160:
            raise ValueError("A1_439_QUEUE_EVENTS_INVALID")
        writes = {
            event.get("slot") for event in events
            if event.get("action") == "WRITE"
        }
        if any(not isinstance(slot, str) or
               not slot.startswith("SLOT_") or len(slot) != 6
               for slot in writes):
            raise ValueError("A1_439_QUEUE_SLOT_ALIAS_INVALID")
        trace = microtraces.get("".join(signature), [])
        if not isinstance(trace, list) or len(trace) > 160:
            raise ValueError("A1_439_QUEUE_TRACE_INVALID")
        touching_holder_next = any(
            x.get("action") == "HOLDER_NEXT_TYPED_FIELD"
            and x.get("operation") == "WRITE"
            for x in trace
        )
        if "SLOT_A" in writes or "SLOT_B" in writes:
            forbidden.append(token)
        elif writes or touching_holder_next:
            if writes: possible.append(token)
            else: holder_mutation.append(token)
            if len(candidate_shapes) < 20:
                prototype = signature[2]
                args = prototype.split(")", 1)[0]
                candidate_shapes.append({
                    "token": token,
                    "takes_holder_argument": "Lxh6;" in args,
                    "returns_boolean": prototype.endswith("Z"),
                    "returns_holder": prototype.endswith("Lxh6;"),
                    "writes_bounded_holder_successor": touching_holder_next,
                    "has_direct_queue_or_holder_call": any(
                        "call" in event for event in events
                    ),
                    "other_opaque_slot_write_count": sum(
                        1 for event in events
                        if event.get("action") == "WRITE"
                    ),
                    "instruction_count": row.get("instruction_count", -1)
                })
        else:
            no_mutation.append(token)
    if len(set(forbidden + possible + holder_mutation + no_mutation)) != len(rows):
        raise ValueError("A1_439_QUEUE_METHOD_COLLISION")

    # SLOT_C/D/etc are OPAQUE aliases, not demonstrated future-only slots.
    # An otherwise promising queue method still needs: exact noncurrent holder,
    # no current player/period mutation, *new real FileInfo* and source read.
    # None of that can be inferred from this static queue census.
    return {
        "verdict": "A1_439_NO_PROVEN_FUTURE_ONLY_REBIND",
        "queue_methods_examined": len(rows),
        "unsafe_front_or_selected_slot_writers": len(forbidden),
        "opaque_other_slot_writer_candidates": len(possible),
        "bounded_holder_next_mutator_candidates": len(holder_mutation),
        "pure_read_or_no_direct_holder_write": len(no_mutation),
        "opaque_candidate_tokens": sorted(possible)[:20],
        "opaque_holder_link_candidate_tokens": sorted(holder_mutation)[:20],
        "opaque_candidate_shapes": sorted(candidate_shapes, key=lambda x:x["token"]),
        "selected_queue_not_mutated_by_audit": True,
        "future_only_scope_proven": False,
        "fresh_original_fileinfo_request_proven": False,
        "new_selected_source_and_position_proven": False,
        "private_method_names_or_field_names_emitted": False,
        "can_install_owner_audio_fix": False,
    }


def main() -> None:
    cli = argparse.ArgumentParser()
    cli.add_argument("--signed-queue-json", type=Path, required=True)
    args = cli.parse_args()
    payload = json.loads(args.signed_queue_json.read_text(encoding="utf-8"))
    print("A1_439_FUTURE_QUEUE_AUDIT=" +
          json.dumps(evaluate(payload), sort_keys=True, separators=(",", ":")))


if __name__ == "__main__":
    main()
