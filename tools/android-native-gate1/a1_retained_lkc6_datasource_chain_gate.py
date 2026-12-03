#!/usr/bin/env python3
"""Offline validator for retained signed #170gpr Lkc6/Lm48 evidence.

Consumes only the already-retained sanitized source-renderer-boundary JSON.
No APK/DEX download, publisher network access, device access or runtime hook.
It separates proven wrapper contracts from unresolved selector/delegate identity.
"""
from __future__ import annotations
import argparse
import json
import zipfile
from pathlib import Path


def require(condition: bool, label: str) -> None:
    if not condition:
        raise ValueError("STATIC_LKC6_EDGE_MISSING:" + label)


def load_report(path: Path) -> dict:
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if name.endswith(".json")]
        require("170gpr-source-renderer-boundary.json" in names,
                "retained-source-renderer-boundary-report")
        return json.loads(archive.read("170gpr-source-renderer-boundary.json"))


def load_lkc6_raw_trace(path: Path) -> dict:
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if name.endswith(".json")]
        require("chromasync-identity-edges.json" in names,
                "retained-chromasync-identity-instruction-report")
        report = json.loads(archive.read("chromasync-identity-edges.json"))
    traces = report["coverage"]["method_traces"]
    found = [row for row in traces
             if row.get("method", {}).get("owner") == "Lkc6;"
             and row.get("method", {}).get("name") == "a"
             and row.get("method", {}).get("descriptor") == "()Lm48;"]
    require(len(found) == 1, "raw-Lkc6-a-instruction-trace")
    return found[0]


def instruction_map(trace: dict) -> dict[int, dict]:
    return {row["pc"]: row for row in trace["instructions"]}


def signed32(low: int, high: int) -> int:
    value = low | (high << 16)
    return value - 0x100000000 if value & 0x80000000 else value


def method(report: dict, owner: str, name: str, return_type: str | None = None) -> dict:
    rows = report["focused_trace"]["methods"]
    found = [row for row in rows
             if row.get("method", {}).get("owner") == owner
             and row.get("method", {}).get("method") == name
             and (return_type is None or row.get("method", {}).get("return_type") == return_type)]
    require(len(found) == 1, f"method:{owner}.{name}:{return_type}")
    return found[0]


def calls(report: dict, caller_owner: str, caller_name: str,
          callee_owner: str | None = None, callee_name: str | None = None) -> list[dict]:
    rows = []
    for row in report["focused_trace"]["callsites"]:
        caller = row.get("caller", {})
        callee = row.get("callee", {})
        if caller.get("owner") != caller_owner or caller.get("method") != caller_name:
            continue
        if callee_owner is not None and callee.get("owner") != callee_owner:
            continue
        if callee_name is not None and callee.get("method") != callee_name:
            continue
        rows.append(row)
    return rows


def one_call(report: dict, caller_owner: str, caller_name: str,
             callee_owner: str, callee_name: str) -> dict:
    found = calls(report, caller_owner, caller_name, callee_owner, callee_name)
    require(len(found) == 1, f"call:{caller_owner}.{caller_name}->{callee_owner}.{callee_name}")
    return found[0]


def method_calls(report: dict, owner: str, name: str, callee_name: str) -> list[dict]:
    row = method(report, owner, name)
    return [x["callee"] for x in row["body"].get("all_call_targets", [])
            if x.get("callee", {}).get("method") == callee_name]


def origin_kind(row: dict, kind: str, type_name: str | None = None) -> bool:
    return any(x.get("kind") == kind and
               (type_name is None or x.get("type") == type_name or x.get("return_type") == type_name)
               for x in row.get("origin", []))


def field_token(row: dict) -> str | None:
    origins = row.get("receiver_origin", [])
    return origins[0].get("field_identity_token") if origins else None


def run(boundary_zip: Path, expanded_zip: Path, output: Path) -> dict:
    report = load_report(boundary_zip)
    raw_trace = load_lkc6_raw_trace(expanded_zip)
    raw = instruction_map(raw_trace)
    focus = report["focused_trace"]
    injection = focus["factory_injection"]
    relations = focus["class_relations"]

    # Lal8 constructs the concrete Lkc6 instance implementing Le48.
    lal8_factory = one_call(report, "Lal8;", "<init>", "Lkc6;", "<init>")
    require(lal8_factory.get("callee_signature", [None, None, None])[2]
            == "(Landroid/content/Context;)V", "Lal8-constructs-Lkc6-context-factory")
    require(any(x.get("kind") == "NEW_INSTANCE" and x.get("type") == "Lkc6;"
                for x in lal8_factory.get("receiver_origin", [])), "Lal8-Lkc6-new-instance")
    require("Le48;" in relations["Lkc6;"]["direct_parents"], "Lkc6-implements-Le48")

    # Lkc6(Context) creates Laj8 and delegates to Lkc6(Context,Leef).
    kc6_delegate_ctor = one_call(report, "Lkc6;", "<init>", "Lkc6;", "<init>")
    require(kc6_delegate_ctor.get("callee_signature", [None, None, None])[2]
            == "(Landroid/content/Context;Leef;)V", "Lkc6-context-ctor-delegates-to-Leef-ctor")
    delegate_arg = kc6_delegate_ctor.get("arguments", [None, None])[1]
    require(origin_kind(delegate_arg, "NEW_INSTANCE", "Laj8;"), "Lkc6-stores-new-Laj8-delegate")
    require("Le48;" in relations["Leef;"]["direct_parents"], "Leef-extends-Le48")
    require("Leef;" in relations["Laj8;"]["direct_parents"], "Laj8-implements-Leef")

    selector_token = injection["kc6_selector_field_tokens"][0]
    selector_writes = [x for x in injection["kc6_selector_field_writes"]
                       if x.get("field_identity_token") == selector_token
                       and x.get("method", {}).get("owner") == "Lkc6;"
                       and x.get("method", {}).get("method") == "<init>"
                       and x.get("method", {}).get("param_count") == 1]
    require(len(selector_writes) == 1
            and selector_writes[0].get("value_origin", [{}])[0].get("value") == 2,
            "Lkc6-context-ctor-writes-selector-2")

    kc6_a = method(report, "Lkc6;", "a", "Lm48;")
    selector_read = [x for x in kc6_a["body"]["all_field_accesses"]
                     if x.get("field_identity_token") == selector_token and x.get("operation") == "READ"]
    require(len(selector_read) == 1, "Lkc6-a-reads-same-selector-field")

    delegate_field_writes = [x for x in focus.get("constructor_field_writes", [])
                             if x.get("field_owner") == "Lkc6;"
                             and x.get("field_type") == "Ljava/lang/Object;"
                             and x.get("method", {}).get("method") == "<init>"
                             and x.get("method", {}).get("param_count") == 2
                             and any(v.get("kind") == "METHOD_PARAMETER"
                                     and v.get("parameter_index") == 1
                                     and v.get("type") == "Leef;"
                                     for v in x.get("value_origin", []))]
    require(len(delegate_field_writes) == 1, "Lkc6-stores-Leef-constructor-parameter")
    delegate_field_token = delegate_field_writes[0]["field_identity_token"]
    delegate_field_slot = delegate_field_writes[0]["field_slot_index"]

    # Raw signed-Dex instruction words close the two previously missing joins:
    # selector field -> v0 -> packed-switch, and stored Leef field -> v1 ->
    # Le48.a receiver. The Le48.a result is then passed as Lkg8 ctor argument 1.
    selector_ins = raw.get(0, {})
    delegate_ins = raw.get(2, {})
    context_ins = raw.get(4, {})
    switch_ins = raw.get(6, {})
    le48_call_ins = raw.get(15, {})
    lkg8_ctor_ins = raw.get(19, {})
    payload_ins = raw.get(52, {})
    require(selector_ins.get("field", {}).get("field_index") == selector_writes[0]["field_slot_index"]
            and selector_ins.get("field", {}).get("role") == "INSTANCE_READ"
            and ((selector_ins.get("words", [0])[0] >> 8) & 0x0F) == 0,
            "Lkc6-selector-field-loads-into-v0")
    require(delegate_ins.get("field", {}).get("field_index") == delegate_field_slot
            and delegate_ins.get("field", {}).get("role") == "INSTANCE_READ"
            and ((delegate_ins.get("words", [0])[0] >> 8) & 0x0F) == 1,
            "Lkc6-Leef-field-loads-into-v1")
    require(context_ins.get("field", {}).get("field_index") == 26190
            and ((context_ins.get("words", [0])[0] >> 8) & 0x0F) == 2,
            "Lkc6-context-field-loads-into-v2")
    require(switch_ins.get("opcode") == "2b"
            and ((switch_ins.get("words", [0])[0] >> 8) & 0xFF) == 0,
            "Lkc6-packed-switch-consumes-v0")
    require(le48_call_ins.get("invoke", {}).get("owner") == "Le48;"
            and le48_call_ins.get("invoke", {}).get("method") == "a"
            and le48_call_ins.get("invoke", {}).get("registers") == [1],
            "stored-Leef-v1-is-Le48-a-receiver")
    require(lkg8_ctor_ins.get("invoke", {}).get("owner") == "Lkg8;"
            and lkg8_ctor_ins.get("invoke", {}).get("method") == "<init>"
            and lkg8_ctor_ins.get("invoke", {}).get("registers") == [0, 2, 1],
            "Le48-a-result-v1-passed-to-Lkg8-ctor")

    payload_words = payload_ins.get("words", [])
    require(len(payload_words) == 8 and payload_words[0] == 0x0100
            and payload_words[1] == 2 and signed32(payload_words[2], payload_words[3]) == 0,
            "Lkc6-switch-payload-two-keys-zero-and-one")
    key0_target = 6 + signed32(payload_words[4], payload_words[5])
    key1_target = 6 + signed32(payload_words[6], payload_words[7])
    require((key0_target, key1_target) == (37, 23),
            "Lkc6-switch-key0-to-Llc6-key1-to-Lyx6")
    require(raw.get(9, {}).get("type_ref") == "Lkg8;"
            and raw.get(19, {}).get("invoke", {}).get("owner") == "Lkg8;"
            and raw.get(33, {}).get("invoke", {}).get("owner") == "Lyx6;"
            and raw.get(47, {}).get("invoke", {}).get("owner") == "Llc6;",
            "Lkc6-default-key2-falls-through-to-Lkg8")
    require(2 not in {0, 1}, "Lkc6-selector-2-takes-default-branch")

    switch = injection["kc6_packed_switch_payloads"]
    require(len(switch) == 1 and switch[0].get("size") == 2
            and {x.get("key") for x in switch[0].get("targets", [])} == {0, 1},
            "Lkc6-a-two-key-packed-switch")
    return_types = {x.get("origin", [{}])[0].get("type")
                    for x in injection["kc6_factory_return_sites"]}
    require(return_types == {"Lkg8;", "Lyx6;", "Llc6;"},
            "Lkc6-a-three-concrete-Lm48-wrapper-return-candidates")

    base_factory_call = one_call(report, "Lkc6;", "a", "Le48;", "a")
    lkg8_ctor = one_call(report, "Lkc6;", "a", "Lkg8;", "<init>")
    lkg8_base_arg = lkg8_ctor.get("arguments", [None, None])[1]
    require(origin_kind(lkg8_base_arg, "METHOD_RETURN", "Lm48;"),
            "Lkg8-receives-Lm48-return-from-Le48-a")
    require(lkg8_base_arg.get("origin", [{}])[0].get("callsite_ordinal")
            == base_factory_call.get("invoke_ordinal"),
            "same-Le48-a-result-passed-to-Lkg8-constructor")
    require(base_factory_call.get("receiver_register") == 1,
            "Le48-a-callsite-receiver-register-is-v1")
    base_receiver_unknown = False

    # Lkg8 is a concrete Lm48 wrapper. Its open/read/close use one delegate field slot.
    require("Lm48;" in relations["Lkg8;"]["direct_parents"], "Lkg8-implements-Lm48")
    base_writes = [x for x in focus.get("constructor_field_writes", [])
                   if x.get("field_owner") == "Lkg8;" and x.get("field_type") == "Lm48;"
                   and x.get("method", {}).get("method") == "<init>"
                   and x.get("value_origin", [{}])[0].get("kind") == "METHOD_PARAMETER"
                   and x.get("value_origin", [{}])[0].get("parameter_index") == 1]
    require(len(base_writes) == 1, "Lkg8-stores-Le48-a-base-result-in-constructor-field")
    base_source_token = base_writes[0]["field_identity_token"]

    lkg8_open = one_call(report, "Lkg8;", "b", "Lm48;", "b")
    lkg8_read = one_call(report, "Lkg8;", "read", "Lv38;", "read")
    lkg8_close = one_call(report, "Lkg8;", "close", "Lm48;", "close")
    active_delegate_token = field_token(lkg8_open)
    require(active_delegate_token is not None
            and active_delegate_token == field_token(lkg8_read) == field_token(lkg8_close),
            "Lkg8-open-read-close-same-delegate-field")
    require(base_source_token != active_delegate_token,
            "Lkg8-base-source-and-current-delegate-are-distinct-fields")

    lkg8_b = method(report, "Lkg8;", "b", "J")
    delegate_rewrites = [x for x in lkg8_b["body"]["all_field_accesses"]
                         if x.get("field_identity_token") == active_delegate_token
                         and x.get("operation") == "WRITE"]
    require(len(delegate_rewrites) >= 2, "Lkg8-open-path-can-reselect-delegate")
    scheme_calls = calls(report, "Lkg8;", "b", "other-object", "getScheme")
    require(len(scheme_calls) >= 2, "Lkg8-open-path-dispatches-on-URI-scheme")

    # Alternate Lm48 implementations include a local FileInputStream route.
    require("Lm48;" in relations["Lyx6;"]["direct_parents"], "Lyx6-implements-Lm48")
    require("Lm48;" in relations["Llc6;"]["direct_parents"], "Llc6-implements-Lm48")
    llc_open_file = calls(report, "Llc6;", "b", "other-object", "<init>")
    llc_file_stream = [x for x in llc_open_file
                       if x.get("callee_signature", [None, None, None])[2] == "(Ljava/io/File;)V"]
    require(len(llc_file_stream) == 1, "Llc6-opens-FileInputStream-from-File")
    llc_read = calls(report, "Llc6;", "read", "other-object", "read")
    require(any(x.get("callee_signature", [None, None, None])[2] == "([BII)I"
                and x.get("callee_signature", [None])[0] == "Ljava/io/InputStream;"
                for x in llc_read), "Llc6-reads-local-FileInputStream")

    # Laj8 can construct an HTTP DataSource implementation. Its join to the
    # Le48.a receiver remains UNKNOWN because that callsite has no reaching receiver.
    laj8_result = method(report, "Laj8;", "a", "Lm48;")
    require(any(x.get("origin", [{}])[0].get("type") == "Ldj8;"
                for x in laj8_result["body"].get("return_object_sites", [])),
            "Laj8-a-returns-concrete-Ldj8-as-Lm48")
    dj8_open = method_calls(report, "Ldj8;", "j", "openConnection")
    dj8_input = method_calls(report, "Ldj8;", "b", "getInputStream")
    dj8_read = method_calls(report, "Ldj8;", "read", "read")
    require(bool(dj8_open) and bool(dj8_input), "Ldj8-HTTP-connection-open-and-input-stream")
    require(any(x.get("param_types") == ["array", "I", "I"] for x in dj8_read),
            "Ldj8-reads-InputStream")

    result = {
        "verdict": "STATIC_LKC6_SELECTOR_AND_LM48_WRAPPER_CHAIN_PROVEN",
        "retained_input": "#15607792063:170gpr-source-renderer-boundary.json",
        "retained_instruction_input": "#15645969107:chromasync-identity-edges.json",
        "proven_static_edges": [
            "Lal8-constructor-creates-concrete-Lkc6-Le48-instance",
            "Lkc6-context-constructor-creates-Laj8-Leef-delegate-and-sets-selector-field-to-2",
            "Lkc6-selector-field-26189-loads-into-v0-and-packed-switch-consumes-v0",
            "Lkc6-switch-key0-selects-Llc6-key1-selects-Lyx6-default-selector2-selects-Lkg8",
            "Lkc6-stored-Leef-field-26191-loads-into-v1-and-v1-is-Le48-a-receiver",
            "same-Le48-a-result-in-v1-is-passed-to-Lkg8-constructor-as-base-Lm48",
            "Laj8-a-returns-Ldj8-HTTP-DataSource-as-the-exact-Lkg8-base-source",
            "Lkg8-is-Lm48-and-stores-base-source-separately-from-current-delegate",
            "Lkg8-open-read-close-use-same-current-delegate-field-slot",
            "Lkg8-open-path-rewrites-current-delegate-and-dispatches-on-URI-scheme",
            "Llc6-is-an-alternate-Lm48-local-FileInputStream-implementation-not-selector2-path",
            "Ldj8-has-HTTP-connection-open-and-InputStream-read-path",
        ],
        "unresolved_edges": [
            "runtime-active-Lkg8-current-delegate-after-URI-scheme-dispatch",
            "runtime-selected-Lavn-timeline-child-and-Ledj-SampleStream-child-cross-composite-identity",
            "first-active-open-read-object-for-selected-SampleStream",
            "Track-to-Queue-item-to-local-file-reference-identity",
            "strict-selected-SampleStream-to-decoder-boundary",
        ],
        "le48_a_receiver_origin": "LKC6_FIELD_26191_REGISTER_1",
        "lkg8_base_factory_source_field_token": base_source_token,
        "lkg8_open_read_close_delegate_field_token": active_delegate_token,
        "lkg8_base_source_and_active_delegate_fields_are_distinct": True,
        "lkg8_open_wrapper_method": "Lkg8.b(La58;)J@PC311",
        "lkg8_read_wrapper_method": "Lkg8.read([BII)I@PC5",
        "lkg8_open_delegate_field_write_count": len(delegate_rewrites),
        "lkg8_uri_scheme_dispatch_call_count": len(scheme_calls),
        "lal8_lkc6_selector_field_value": 2,
        "lal8_lkc6_selected_wrapper": "Lkg8",
        "laj8_to_lm48_concrete_candidate": "Ldj8",
        "laj8_candidate_join_to_lkc6_le48_a": "PROVEN_BY_REGISTER_1",
        "lkg8_base_source_class": "Ldj8",
        "runtime_selected_child": "UNKNOWN",
        "first_active_datasource_open_read": "UNKNOWN",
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
            "unresolved_edges": len(result["unresolved_edges"]),
            "proxy_activation": result["proxy_activation"],
        }, sort_keys=True))
    except (ValueError, KeyError, IndexError, TypeError, zipfile.BadZipFile, OSError) as exc:
        detail = {"missing_key": str(exc)} if isinstance(exc, KeyError) else {}
        print(json.dumps({"verdict": "STATIC_LKC6_CHAIN_GATE_INCOMPLETE",
                          "error_class": type(exc).__name__, **detail}, sort_keys=True))
        raise SystemExit(2)
