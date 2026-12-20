#!/usr/bin/env python3
"""Offline proof of conditional Wzi identity from Lyzt setter to M0.

Consumes only retained sanitized #170gpr reports. It does not download the
publisher package, inspect media content, access a device, or activate hooks.
"""
from __future__ import annotations
import argparse
import json
import zipfile
from pathlib import Path


def require(condition: bool, label: str) -> None:
    if not condition:
        raise ValueError("STATIC_WZI_EDGE_MISSING:" + label)


def load_json(path: Path, expected_name: str) -> dict:
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if name.endswith(".json")]
        require(expected_name in names, "retained-report:" + expected_name)
        return json.loads(archive.read(expected_name))


def load_boundary(path: Path) -> dict:
    return load_json(path, "170gpr-source-renderer-boundary.json")


def load_expanded(path: Path) -> dict:
    return load_json(path, "chromasync-identity-edges.json")


def raw_method(report: dict, owner: str, name: str, descriptor: str) -> dict:
    rows = report["coverage"]["method_traces"]
    found = [row for row in rows
             if row.get("method", {}).get("owner") == owner
             and row.get("method", {}).get("name") == name
             and row.get("method", {}).get("descriptor") == descriptor]
    require(len(found) == 1, f"raw-method:{owner}.{name}{descriptor}")
    return found[0]


def methods(report: dict, owner: str, name: str) -> list[dict]:
    return [row for row in report["focused_trace"]["methods"]
            if row.get("method", {}).get("owner") == owner
            and row.get("method", {}).get("method") == name]


def one_method(report: dict, owner: str, name: str) -> dict:
    found = methods(report, owner, name)
    require(len(found) == 1, f"method:{owner}.{name}")
    return found[0]


def callsites(report: dict, caller_owner: str, caller_name: str,
              callee_owner: str | None = None,
              callee_name: str | None = None) -> list[dict]:
    result = []
    for row in report["focused_trace"]["callsites"]:
        caller = row.get("caller", {})
        callee = row.get("callee", {})
        if caller.get("owner") != caller_owner or caller.get("method") != caller_name:
            continue
        if callee_owner is not None and callee.get("owner") != callee_owner:
            continue
        if callee_name is not None and callee.get("method") != callee_name:
            continue
        result.append(row)
    return result


def has_method_return(origin_rows: list[dict], owner: str, method: str) -> bool:
    return any(x.get("kind") == "METHOD_RETURN"
               and x.get("callee", {}).get("owner") == owner
               and x.get("callee", {}).get("method") == method
               for x in origin_rows)


def run(boundary_zip: Path, expanded_zip: Path, output: Path) -> dict:
    boundary = load_boundary(boundary_zip)
    expanded = load_expanded(expanded_zip)
    focus = boundary["focused_trace"]
    raw_lal8 = raw_method(expanded, "Lal8;", "c", "(Lwzi;)Lt9j;")
    raw_lezi = raw_method(expanded, "Lezi;", "a", "()Lwzi;")
    lal8 = {x["pc"]: x for x in raw_lal8["instructions"]}
    lezi = {x["pc"]: x for x in raw_lezi["instructions"]}

    # Lal8.c compares the incoming Wzi's Lnzi field with a configured Lnzi.
    # if-nez at PC164 jumps directly to the provider call at PC180.
    compare_ctor = lal8.get(155, {}).get("invoke", {})
    original_lnzi_read = lal8.get(158, {}).get("field", {})
    equals_call = lal8.get(160, {}).get("invoke", {})
    branch = lal8.get(164, {})
    require(compare_ctor.get("owner") == "Lnzi;"
            and compare_ctor.get("method") == "<init>"
            and compare_ctor.get("registers") == [6, 4],
            "Lal8-builds-configured-Lnzi")
    require(original_lnzi_read.get("owner") == "Lwzi;"
            and original_lnzi_read.get("type") == "Lnzi;"
            and original_lnzi_read.get("role") == "INSTANCE_READ",
            "Lal8-reads-input-Wzi-Lnzi-field")
    require(equals_call.get("owner") == "Lnzi;"
            and equals_call.get("method") == "equals"
            and equals_call.get("registers") == [6, 4],
            "Lal8-compares-configured-and-input-Lnzi")
    require(branch.get("opcode") == "39"
            and branch.get("successors") == [166, 180]
            and branch.get("words", [0, 0])[1] == 16,
            "Lnzi-equal-branch-jumps-to-original-Wzi-provider-call")

    # The fall-through path creates a Lezi adapter from the original Wzi,
    # replaces its Lnzi configuration, then materializes a NEW Wzi object.
    wzi_to_lezi = lal8.get(166, {}).get("invoke", {})
    lezi_rebuild = lal8.get(176, {}).get("invoke", {})
    provider_call = lal8.get(180, {}).get("invoke", {})
    require(wzi_to_lezi.get("owner") == "Lwzi;"
            and wzi_to_lezi.get("method") == "a"
            and wzi_to_lezi.get("registers") == [1],
            "clone-branch-wraps-original-Wzi-in-Lezi")
    require(lezi_rebuild.get("owner") == "Lezi;"
            and lezi_rebuild.get("method") == "a"
            and lezi_rebuild.get("registers") == [1],
            "clone-branch-materializes-new-Wzi-from-Lezi")
    require(provider_call.get("owner") == "Lq9j;"
            and provider_call.get("method") == "c"
            and provider_call.get("registers") == [2, 1],
            "provider-receives-Wzi-from-v1-after-normalization")

    new_wzi_allocations = [x for x in raw_lezi["instructions"]
                           if x.get("type_ref") == "Lwzi;"
                           and x.get("opcode") == "22"]
    new_wzi_ctor = [x for x in raw_lezi["instructions"]
                    if x.get("invoke", {}).get("owner") == "Lwzi;"
                    and x.get("invoke", {}).get("method") == "<init>"]
    return_object = [x for x in raw_lezi["instructions"] if x.get("opcode") == "11"]
    require(len(new_wzi_allocations) == 1 and new_wzi_allocations[0].get("pc") == 60,
            "Lezi-a-allocates-new-Wzi")
    require(len(new_wzi_ctor) == 1 and new_wzi_ctor[0].get("pc") == 102,
            "Lezi-a-initializes-new-Wzi")
    require(len(return_object) == 1 and return_object[0].get("pc") == 105,
            "Lezi-a-returns-new-Wzi")

    # The callsite summary records both possible origins for the same provider
    # argument: original setter parameter on the equal branch, or Lezi.a() on
    # the normalization branch.
    q9j_calls = callsites(boundary, "Lal8;", "c", "Lq9j;", "c")
    require(len(q9j_calls) == 1, "single-Lal8-to-provider-call")
    provider_arg = q9j_calls[0].get("arguments", [{}])[0]
    origins = provider_arg.get("origin", [])
    require(any(x.get("kind") == "METHOD_PARAMETER" and x.get("parameter_index") == 0
                and x.get("type") == "Lwzi;" for x in origins),
            "provider-argument-can-be-original-setter-Wzi")
    require(has_method_return(origins, "Lezi;", "a"),
            "provider-argument-can-be-rebuilt-Lezi-Wzi")

    # Each supported source implementation stores the exact Wzi constructor
    # parameter and its e() getter returns that same field reference.
    providers = {}
    for owner in ("Lf7f;", "Lp28;", "Lllt;", "Lgpq;"):
        ctor_writes = [x for x in focus.get("constructor_field_writes", [])
                       if x.get("field_owner") == owner
                       and x.get("field_type") == "Lwzi;"
                       and x.get("method", {}).get("method") == "<init>"
                       and any(v.get("kind") == "METHOD_PARAMETER"
                               and v.get("parameter_index") == 0
                               and v.get("type") == "Lwzi;"
                               for v in x.get("value_origin", []))]
        require(len(ctor_writes) == 1, f"{owner}-stores-Wzi-ctor-param0")
        token = ctor_writes[0]["field_identity_token"]
        getter = one_method(boundary, owner, "e")
        getter_reads = [x for x in getter["body"].get("all_field_accesses", [])
                        if x.get("operation") == "READ"
                        and x.get("field_type") == "Lwzi;"
                        and x.get("field_identity_token") == token]
        require(len(getter_reads) == 1, f"{owner}-e-reads-same-Wzi-field")
        require(any(any(o.get("kind") == "INSTANCE_FIELD_READ"
                        and o.get("field_identity_token") == token
                        for o in site.get("origin", []))
                    for site in getter["body"].get("return_object_sites", [])),
                f"{owner}-e-returns-same-Wzi-field")
        factory_calls = [x for x in focus.get("callsites", [])
                         if x.get("callee", {}).get("owner") == owner
                         and x.get("callee", {}).get("method") == "<init>"
                         and x.get("caller", {}).get("owner") == "public-media3-type"]
        require(any(any(a.get("parameter_index") == 0 and a.get("type") == "Lwzi;"
                        and any(o.get("kind") == "METHOD_PARAMETER"
                                and o.get("parameter_index") == 0
                                and o.get("type") == "Lwzi;"
                                for o in a.get("origin", []))
                        for a in x.get("arguments", []))
                    for x in factory_calls),
                f"{owner}-factory-passes-exact-Wzi-param0")
        providers[owner] = token

    # HLS, SmoothStreaming and RTSP build Lnts timeline windows from the
    # provider's e() result. Lnts.m passes its stored Wzi to Lg5v.b; that
    # method writes the same Wzi field which Ls93.M0 reads and Lyzt.M0 returns.
    timeline_provider_edges = {}
    for owner, method_name in (("Lf7f;", "B"), ("Lllt;", "z"), ("Lgpq;", "B")):
        rows = callsites(boundary, owner, method_name, "Lnts;", "<init>")
        matches = []
        for row in rows:
            for arg in row.get("arguments", []):
                if arg.get("type") == "Lwzi;" and has_method_return(
                    arg.get("origin", []), owner, "e"
                ):
                    matches.append(row)
        require(bool(matches), f"{owner}-{method_name}-passes-e-Wzi-to-Lnts")
        timeline_provider_edges[owner] = len(matches)

    lnts_writes = [x for x in focus.get("constructor_field_writes", [])
                   if x.get("field_owner") == "Lnts;"
                   and x.get("field_type") == "Lwzi;"
                   and x.get("method", {}).get("method") == "<init>"
                   and any(v.get("kind") == "METHOD_PARAMETER"
                           and v.get("type") == "Lwzi;"
                           for v in x.get("value_origin", []))]
    require(bool(lnts_writes), "Lnts-stores-constructor-Wzi")
    lnts_token = lnts_writes[0]["field_identity_token"]

    lnts_to_lg5v = [x for x in callsites(boundary, "Lnts;", "m", "Lg5v;", "b")
                    if any(o.get("kind") == "INSTANCE_FIELD_READ"
                           and o.get("field_identity_token") == lnts_token
                           for o in x.get("arguments", [{}, {}])[1].get("origin", []))]
    require(len(lnts_to_lg5v) == 1, "Lnts-m-passes-stored-Wzi-to-Lg5v-b")

    lg5v_b = one_method(boundary, "Lg5v;", "b")
    m0_wzi_writes = [x for x in lg5v_b["body"].get("all_field_accesses", [])
                     if x.get("operation") == "WRITE" and x.get("field_type") == "Lwzi;"]
    require(len(m0_wzi_writes) == 1, "Lg5v-b-writes-one-Wzi-field")
    m0_field_token = m0_wzi_writes[0]["field_identity_token"]
    raw_lg5v_b = raw_method(
        expanded, "Lg5v;", "b", "(JAVALwzi;JAVAJJJZZLnzi;JJIIJ)V"
    )
    lg5v_ins = {x["pc"]: x for x in raw_lg5v_b["instructions"]}
    wzi_null_check = lg5v_ins.get(2, {})
    wzi_nonnull_move = lg5v_ins.get(4, {})
    wzi_field_store = lg5v_ins.get(8, {})
    require(wzi_null_check.get("opcode") == "38"
            and ((wzi_null_check.get("words", [0])[0] >> 8) & 0xFF) == 2
            and wzi_null_check.get("successors") == [4, 6],
            "Lg5v-builder-tests-Wzi-parameter1-for-null")
    require(wzi_nonnull_move.get("opcode") == "07"
            and wzi_nonnull_move.get("words") == [8455],
            "Lg5v-builder-copies-nonnull-Wzi-v2-to-v1")
    require(wzi_field_store.get("field", {}).get("field_index")
            == m0_wzi_writes[0]["field_slot_index"]
            and wzi_field_store.get("field", {}).get("role") == "INSTANCE_WRITE"
            and wzi_field_store.get("opcode") == "5b"
            and wzi_field_store.get("words") == [347, m0_wzi_writes[0]["field_slot_index"]],
            "Lg5v-builder-stores-nonnull-Wzi-param1-into-M0-field")

    ls93_m0 = one_method(boundary, "Ls93;", "M0")
    ls93_reads = [x for x in ls93_m0["body"].get("all_field_accesses", [])
                  if x.get("operation") == "READ"
                  and x.get("field_type") == "Lwzi;"
                  and x.get("field_identity_token") == m0_field_token]
    require(len(ls93_reads) == 1, "Ls93-M0-reads-Lg5v-Wzi-field-written-by-builder")
    require(any(any(o.get("kind") == "INSTANCE_FIELD_READ"
                    and o.get("field_identity_token") == m0_field_token
                    for o in site.get("origin", []))
                for site in ls93_m0["body"].get("return_object_sites", [])),
            "Ls93-M0-returns-same-Lg5v-Wzi-field")

    lyzt_m0 = one_method(boundary, "Lyzt;", "M0")
    require(any(has_method_return(site.get("origin", []), "Ls93;", "M0")
                for site in lyzt_m0["body"].get("return_object_sites", [])),
            "Lyzt-M0-returns-Ls93-M0-Wzi")

    result = {
        "verdict": "STATIC_WZI_IDENTITY_CONDITIONAL_ON_LAL8_NORMALIZATION",
        "retained_boundary_input": "#15607792063:170gpr-source-renderer-boundary.json",
        "retained_instruction_input": "#15645969107:chromasync-identity-edges.json",
        "proven_static_edges": [
            "Lal8.c-compares-configured-Lnzi-with-input-Wzi-Lnzi",
            "Lnzi-equal-branch-passes-original-Wzi-to-provider",
            "Lnzi-unequal-branch-runs-Lezi.a-and-allocates-a-new-Wzi",
            "provider-call-argument-has-exactly-these-two-conditional-origins",
            "HLS-DASH-Smooth-RTSP-source-constructors-store-the-exact-Wzi-parameter",
            "HLS-DASH-Smooth-RTSP-source-e-getters-return-the-stored-Wzi-reference",
            "HLS-Smooth-RTSP-timeline-windows-store-source-e-Wzi-in-Lnts",
            "Lnts.m-passes-stored-Wzi-to-Lg5v-builder",
            "Lg5v-builder-writes-the-Wzi-field-read-by-Ls93.M0",
            "Lyzt.M0-returns-the-Wzi-from-Ls93.M0",
        ],
        "provider_e_field_tokens": providers,
        "lnts_wzi_field_token": lnts_token,
        "m0_lg5v_wzi_field_token": m0_field_token,
        "timeline_provider_edges": timeline_provider_edges,
        "setter_input_reference_reused_when_lnzi_equal": True,
        "new_wzi_allocated_when_lnzi_differs": True,
        "runtime_lnzi_equal_branch_for_test_track": "UNKNOWN",
        "runtime_selected_provider": "UNKNOWN",
        "dash_timeline_wzi_to_m0_path": "NOT_CLOSED",
        "runtime_m0_vs_setter_reference_identity": "UNKNOWN_CONDITIONAL",
        "runtime_selected_lavn_child": "UNKNOWN",
        "runtime_selected_ledj_child": "UNKNOWN",
        "track_queue_local_file_identity": "UNKNOWN",
        "proxy_activation": "NO_GO",
        "publisher_binary_downloaded": False,
        "owner_phone_touched": False,
        "official_yandex_modified": False,
    }
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, sort_keys=True, ensure_ascii=False), encoding="utf-8")
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--boundary", required=True, type=Path)
    parser.add_argument("--expanded", required=True, type=Path)
    parser.add_argument("--out", required=True, type=Path)
    args = parser.parse_args()
    try:
        result = run(args.boundary, args.expanded, args.out)
        print(json.dumps({
            "verdict": result["verdict"],
            "proven_edges": len(result["proven_static_edges"]),
            "runtime_identity": result["runtime_m0_vs_setter_reference_identity"],
            "proxy_activation": result["proxy_activation"],
        }, sort_keys=True))
    except (ValueError, KeyError, IndexError, TypeError, zipfile.BadZipFile, OSError) as exc:
        detail = {"missing_key": str(exc)} if isinstance(exc, KeyError) else {}
        print(json.dumps({"verdict": "STATIC_WZI_IDENTITY_GATE_INCOMPLETE",
                          "error_class": type(exc).__name__, **detail}, sort_keys=True))
        raise SystemExit(2)
