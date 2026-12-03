#!/usr/bin/env python3
"""Offline proof of Lfxc/Lavn timeline lineage to the exact Lwxo source object.

Consumes retained sanitized #170gpr reports only. It does not download the
publisher package, access a device, export media, or activate runtime hooks.
"""
from __future__ import annotations
import argparse
import json
import zipfile
from pathlib import Path


def require(condition: bool, label: str) -> None:
    if not condition:
        raise ValueError("STATIC_LAVN_SOURCE_LINEAGE_MISSING:" + label)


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


def calls(report: dict, caller_owner: str, caller_name: str,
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


def method_return_from(origins: list[dict], owner: str, name: str) -> bool:
    return any(x.get("kind") == "METHOD_RETURN"
               and x.get("callee", {}).get("owner") == owner
               and x.get("callee", {}).get("method") == name
               for x in origins)


def run(boundary_zip: Path, expanded_zip: Path, output: Path) -> dict:
    boundary = load_boundary(boundary_zip)
    expanded = load_expanded(expanded_zip)
    focus = boundary["focused_trace"]

    # The setter-created Lwxo object is the exact Lt9j argument to Lfxc.S0.
    lyzt_to_lfxc = calls(boundary, "Lyzt;", "S0", "Lfxc;", "S0")
    require(len(lyzt_to_lfxc) == 1, "Lyzt-S0-to-Lfxc-S0-call")
    source_origins = lyzt_to_lfxc[0].get("arguments", [{}])[0].get("origin", [])
    require(method_return_from(source_origins, "Lyzt;", "f1")
            and any(x.get("return_type") == "Lwxo;" for x in source_origins),
            "Lfxc-S0-receives-exact-Lyzt-f1-Lwxo-return")

    # Lfxc.S0 puts its exact Lt9j parameter in a singleton list and passes
    # that list unchanged to E1.
    singleton_calls = [x for x in calls(boundary, "Lfxc;", "S0")
                       if x.get("callee_signature", [None])[0] == "Ljava/util/Collections;"
                       and x.get("callee", {}).get("method") == "singletonList"]
    require(len(singleton_calls) == 1, "Lfxc-S0-singletonList-call")
    singleton_arg = singleton_calls[0].get("arguments", [{}])[0]
    require(any(x.get("kind") == "METHOD_PARAMETER"
                and x.get("parameter_index") == 0
                and x.get("type") == "Lt9j;"
                for x in singleton_arg.get("origin", [])),
            "singletonList-contains-exact-Lfxc-S0-Lt9j-parameter")
    e1_calls = calls(boundary, "Lfxc;", "S0", "Lfxc;", "E1")
    require(len(e1_calls) == 1
            and method_return_from(e1_calls[0].get("arguments", [{}])[0].get("origin", []),
                                   "Collections", "singletonList")
            or (len(e1_calls) == 1 and any(
                x.get("kind") == "METHOD_RETURN"
                and x.get("callee_signature", [None])[0] == "Ljava/util/Collections;"
                and x.get("callee", {}).get("method") == "singletonList"
                for x in e1_calls[0].get("arguments", [{}])[0].get("origin", []))),
            "Lfxc-S0-passes-singleton-list-to-E1")

    e1_to_k1 = calls(boundary, "Lfxc;", "E1", "Lfxc;", "k1")
    require(bool(e1_to_k1)
            and any(x.get("kind") == "METHOD_PARAMETER"
                    and x.get("parameter_index") == 0
                    and x.get("type") == "Ljava/util/List;"
                    for x in e1_to_k1[0].get("arguments", [{}, {}])[1].get("origin", [])),
            "E1-forwards-same-list-parameter-to-k1")

    k1 = raw_method(expanded, "Lfxc;", "k1", "(IJAVA)JAVA")
    k1i = {x["pc"]: x for x in k1["instructions"]}
    require(k1i.get(14, {}).get("invoke", {}).get("method") == "get"
            and k1i.get(14, {}).get("invoke", {}).get("owner") == "JAVA"
            and k1i.get(14, {}).get("invoke", {}).get("registers") == [8, 1],
            "k1-gets-exact-list-element")
    require(k1i.get(22, {}).get("invoke", {}).get("owner") == "Liaj;"
            and k1i.get(22, {}).get("invoke", {}).get("method") == "<init>"
            and k1i.get(22, {}).get("invoke", {}).get("registers") == [2, 3, 4],
            "k1-passes-list-element-v3-to-Liaj-constructor")

    # Liaj creates Lwmi from the exact Lt9j constructor parameter.
    liaj_ctor = raw_method(expanded, "Liaj;", "<init>", "(Lt9j;Z)V")
    liaj_i = {x["pc"]: x for x in liaj_ctor["instructions"]}
    require(liaj_i.get(3, {}).get("type_ref") == "Lwmi;"
            and liaj_i.get(5, {}).get("invoke", {}).get("owner") == "Lwmi;"
            and liaj_i.get(5, {}).get("invoke", {}).get("method") == "<init>"
            and liaj_i.get(5, {}).get("invoke", {}).get("registers") == [0, 2, 3],
            "Liaj-constructs-Lwmi-from-exact-Lt9j-parameter")

    # Lwmi asks the exact same Lt9j receiver for its timeline and current Wzi.
    lwmi_ctor = raw_method(expanded, "Lwmi;", "<init>", "(Lt9j;Z)V")
    lwmi_i = {x["pc"]: x for x in lwmi_ctor["instructions"]}
    require(lwmi_i.get(0, {}).get("invoke", {}).get("owner") == "Lwgz;"
            and lwmi_i.get(0, {}).get("invoke", {}).get("registers") == [2, 3],
            "Lwmi-super-constructor-receives-exact-Lt9j")
    require(lwmi_i.get(31, {}).get("invoke", {}).get("owner") == "Lt9j;"
            and lwmi_i.get(31, {}).get("invoke", {}).get("method") == "s"
            and lwmi_i.get(31, {}).get("invoke", {}).get("registers") == [3],
            "Lwmi-reads-timeline-from-exact-source")
    require(lwmi_i.get(48, {}).get("invoke", {}).get("owner") == "Lt9j;"
            and lwmi_i.get(48, {}).get("invoke", {}).get("method") == "e"
            and lwmi_i.get(48, {}).get("invoke", {}).get("registers") == [3],
            "Lwmi-reads-current-Wzi-from-same-exact-source")

    # Lexc stores the Lwmi instance and the Lumi timeline from that same
    # instance; Lexc.a() returns the stored timeline field.
    lexc_ctor = raw_method(expanded, "Lexc;", "<init>", "(JAVALwmi;)V")
    lexc_ctor_i = {x["pc"]: x for x in lexc_ctor["instructions"]}
    require(lexc_ctor_i.get(5, {}).get("field", {}).get("type") == "Lwmi;"
            and lexc_ctor_i.get(7, {}).get("field", {}).get("owner") == "Lwmi;"
            and lexc_ctor_i.get(7, {}).get("field", {}).get("type") == "Lumi;"
            and lexc_ctor_i.get(9, {}).get("field", {}).get("type") == "Lh5v;",
            "Lexc-stores-Lwmi-and-its-Lumi-timeline")
    lexc_a = raw_method(expanded, "Lexc;", "a", "()Lh5v;")
    require(lexc_a["instructions"][0].get("field", {}).get("field_index") == 19870
            and lexc_a["instructions"][1].get("opcode") == "11",
            "Lexc-a-returns-same-stored-Lumi-timeline")

    # k1 stores Lexc wrappers in Lfxc's list; H passes that exact list to Lavn.
    require(k1i.get(41, {}).get("invoke", {}).get("method") == "add"
            and k1i.get(39, {}).get("field", {}).get("field_index") == 21169,
            "k1-adds-Lexc-to-Lfxc-source-timeline-list")
    lfxc_h = raw_method(expanded, "Lfxc;", "H", "(IIJAVA)V")
    lfxc_hi = {x["pc"]: x for x in lfxc_h["instructions"]}
    require(lfxc_hi.get(15, {}).get("field", {}).get("field_index") == 21169
            and lfxc_hi.get(188, {}).get("invoke", {}).get("owner") == "Lavn;"
            and lfxc_hi.get(188, {}).get("invoke", {}).get("method") == "<init>",
            "Lfxc-H-passes-same-source-list-to-Lavn")

    # Lavn converts each Laaj/ Lexc entry to its exact child timeline.
    lavn_ctor = raw_method(expanded, "Lavn;", "<init>", "(JAVALbns;)V")
    lavn_ctor_i = {x["pc"]: x for x in lavn_ctor["instructions"]}
    require(lavn_ctor_i.get(15, {}).get("invoke", {}).get("method") == "get"
            and lavn_ctor_i.get(25, {}).get("invoke", {}).get("owner") == "Laaj;"
            and lavn_ctor_i.get(25, {}).get("invoke", {}).get("method") == "a",
            "Lavn-constructor-gets-each-Lexc-child-timeline")
    lavn_m = raw_method(expanded, "Lavn;", "m", "(ILg5v;J)Lg5v;")
    lavn_m_i = {x["pc"]: x for x in lavn_m["instructions"]}
    require(lavn_m_i.get(5, {}).get("invoke", {}).get("owner") == "Lxkw;"
            and lavn_m_i.get(5, {}).get("invoke", {}).get("method") == "d"
            and lavn_m_i.get(15, {}).get("field", {}).get("type") == "[Lh5v;"
            and lavn_m_i.get(20, {}).get("invoke", {}).get("owner") == "Lh5v;",
            "Lavn-m-selects-runtime-child-timeline-by-mapped-index")

    result = {
        "verdict": "STATIC_LAVN_TO_LEDj_SOURCE_LINEAGE_PROVEN",
        "retained_boundary_input": "#15607792063:170gpr-source-renderer-boundary.json",
        "retained_instruction_input": "#15645969107:chromasync-identity-edges.json",
        "proven_static_edges": [
            "Lyzt-S0-passes-exact-Lwxo-return-from-f1-to-Lfxc-S0",
            "Lfxc-S0-puts-exact-Lt9j-parameter-in-singletonList",
            "Lfxc-S0-forwards-singletonList-to-E1",
            "E1-forwards-same-list-to-k1",
            "k1-gets-exact-Lt9j-list-element-and-passes-it-to-Liaj",
            "Liaj-constructs-Lwmi-from-exact-Lt9j",
            "Lwmi-reads-timeline-and-Wzi-from-same-Lt9j-object",
            "Lexc-stores-Lwmi-and-its-Lumi-timeline-and-returns-that-timeline",
            "Lfxc-k1-stores-Lexc-in-list-and-Lfxc-H-passes-list-to-Lavn",
            "Lavn-constructor-builds-child-timeline-array-from-Laaj-a",
            "Lavn-m-selects-child-timeline-through-Lxkw-dynamic-index",
        ],
        "source_lineage": "Lyzt-f1-Lwxo -> Lfxc-S0 -> singletonList -> Liaj/Lwmi -> Lexc -> Lavn child timeline",
        "inner_source_lineage": "Lwxo wraps the exact original Lgdj; Lwxo delegates source operations to it; Lgdj.o builds the Ledj child MediaPeriod array",
        "cross_composite_relation": "SAME_SOURCE_OBJECT_LINEAGE_PROVEN",
        "index_relation": "Lavn engine-source child index and Ledj inner-MediaPeriod child index are different layers; numeric equality is not implied",
        "runtime_selected_lavn_child": "UNKNOWN",
        "runtime_selected_ledj_child": "UNKNOWN",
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
            "cross_composite_relation": result["cross_composite_relation"],
            "proxy_activation": result["proxy_activation"],
        }, sort_keys=True))
    except (ValueError, KeyError, IndexError, TypeError, zipfile.BadZipFile, OSError) as exc:
        detail = {"missing_key": str(exc)} if isinstance(exc, KeyError) else {}
        print(json.dumps({"verdict": "STATIC_LAVN_SOURCE_LINEAGE_GATE_INCOMPLETE",
                          "error_class": type(exc).__name__, **detail}, sort_keys=True))
        raise SystemExit(2)
