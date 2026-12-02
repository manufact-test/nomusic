#!/usr/bin/env python3
"""Offline, fail-closed #170gpr Wzi identity analysis of retained sanitized CI JSON.
No publisher downloads, runtime changes, HookSpec, Proxy, or APK builds.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import zipfile


def load(path: Path) -> dict:
    if path.suffix == ".zip":
        with zipfile.ZipFile(path) as archive:
            items = [name for name in archive.namelist() if name.endswith(".json")]
            if len(items) != 1:
                raise ValueError("EXPECTED_ONE_JSON")
            return json.loads(archive.read(items[0]))
    return json.loads(path.read_text(encoding="utf-8"))


def require(condition, label):
    if not condition:
        raise ValueError("FAIL_CLOSED:" + label)


def trace(report, owner, name):
    hits = [entry for entry in report["coverage"]["method_traces"]
            if entry["method"]["owner"] == owner and entry["method"]["name"] == name]
    require(len(hits) == 1, "MISSING_OR_AMBIGUOUS_METHOD:" + owner + "." + name)
    return {entry["pc"]: entry for entry in hits[0]["instructions"]}


def calls(row, owner, name, registers=None):
    value = row.get("invoke", {})
    return (value.get("owner") == owner and value.get("method") == name
            and (registers is None or value.get("registers") == registers))


def summary(report, owner, name, params=None):
    hits = [m["body"] for m in report["focused_trace"]["methods"]
            if m["method"]["owner"] == owner
            and m["method"]["method"] == name
            and (params is None or m["method"]["param_types"] == params)]
    require(len(hits) == 1, "MISSING_OR_AMBIGUOUS_SUMMARY:" + owner + "." + name)
    return hits[0]


def validate(latest, expanded, caller):
    packages = [r["publisher_target"] for r in (latest, expanded, caller)]
    require(all(p.get("publisher_signature_verified") is True for p in packages),
            "UNVERIFIED_SIGNATURE")
    require(len({p["official_signer_sha256"] for p in packages}) == 1,
            "SIGNER_MISMATCH")
    require(len({p["base_apk_sha256"] for p in packages}) == 1,
            "SIGNED_BASE_MISMATCH")

    for name in ("U", "y"):
        require(calls(trace(expanded, "Lyzt;", name)[5],
                      "Lq9j;", "c", [0, 2]), "SETTER_PARAMETER:" + name)

    router = trace(latest, "Lal8;", "c")
    require(calls(router[160], "Lnzi;", "equals"), "ROUTER_GUARD")
    require(router[164].get("successors") == [166, 180], "ROUTER_BRANCH")
    require(calls(router[166], "Lwzi;", "a", [1]), "DIRECT_WZI_BUILDER")
    require(calls(router[176], "Lezi;", "a", [1]), "RECONSTRUCTION_CALL")
    require(router[179].get("result_register") == 1, "RECONSTRUCTED_REGISTER")
    require(calls(router[180], "Lq9j;", "c", [2, 1]), "ROUTER_FACTORY_REGISTER")
    require(calls(router[456], "Lgdj;", "<init>", [2, 6]),
            "LAL8_COMPOSITE_CONSTRUCTION")
    require(calls(router[484], "Lnc5;", "<init>", [3, 2]),
            "OPTIONAL_LNC5_WRAPPER")
    require(calls(router[550], "Lqc5;", "<init>", [2, 3]),
            "OPTIONAL_LQC5_WRAPPER")

    slot0 = [row for row in caller["focused_trace"]["array_writes"]
             if row["method"]["owner"] == "Lal8;"
             and row["method"]["method"] == "c"
             and row["index_origin"] == [
                 {"branch_crossed": True, "kind": "CONST_INT", "value": 0}
             ]]
    require(len(slot0) == 1 and slot0[0]["value_register"] == 2,
            "COMPOSITE_CHILD0_INDEX")
    require(any(x.get("kind") == "METHOD_RETURN"
                and x.get("callee_signature")
                == ["Lq9j;", "c", "(Lwzi;)Lt9j;"]
                for x in slot0[0]["value_origin"]),
            "COMPOSITE_CHILD0_FACTORY_ORIGIN")

    composite = trace(latest, "Lgdj;", "e")
    require(composite[0]["field"]["type"] == "[Lt9j;",
            "COMPOSITE_SOURCE_ARRAY_TYPE")
    require(composite[5].get("literal") == 0, "COMPOSITE_CHILD0_LITERAL")
    require(composite[6].get("array_access") == {
        "role": "READ", "value_register": 1,
        "array_register": 1, "index_register": 0
    }, "COMPOSITE_CHILD0_READ")
    require(calls(composite[8], "Lt9j;", "e", [1])
            and composite[11].get("result_register") == 1
            and composite[12]["opcode"] == "11",
            "COMPOSITE_CHILD0_E_RETURN")

    # Lal8 may return a Lqc5 wrapper rather than bare Lgdj.
    require("Lwgz;" in caller["focused_trace"]["class_relations"]
            ["Lqc5;"]["direct_parents"], "LQC5_HIERARCHY")
    qc5_methods = [x["method"]["method"]
                   for x in caller["focused_trace"]["methods"]
                   if x["method"]["owner"] == "Lqc5;"]
    require("e" not in qc5_methods, "LQC5_OVERRIDE_OF_E")
    saved_token = "7368499ca32c334a98af"
    read = summary(caller, "Lwgz;", "e")
    ctor = summary(caller, "Lwgz;", "<init>")
    require(any(f.get("field_identity_token") == saved_token
                and f.get("operation") == "READ"
                for f in read["all_field_accesses"]), "WRAPPED_E_FIELD_READ")
    require(any(f.get("field_identity_token") == saved_token
                and f.get("operation") == "WRITE"
                for f in ctor["all_field_accesses"]), "WRAPPED_E_FIELD_STORE")
    require(any(x["callee"]["owner"] == "Lt9j;" and x["callee"]["method"] == "e"
                for x in read["all_call_targets"]), "WRAPPED_E_DELEGATION")
    need_nc5 = "0e9b264d69b021fd7365"
    require(any(f.get("field_identity_token") == need_nc5
                and f.get("operation") == "WRITE"
                for f in summary(caller, "Lnc5;", "<init>",
                                 ["Lt9j;"])["all_field_accesses"]),
            "LNC5_SAVED_SOURCE")
    require(any(f.get("field_identity_token") == need_nc5
                and f.get("operation") == "READ"
                for f in summary(caller, "Lqc5;", "<init>",
                                 ["Lnc5;"])["all_field_accesses"]),
            "LQC5_SAVED_SOURCE")

    wrapper = trace(latest, "Lwxo;", "e")
    require(wrapper[0]["field"]["type"] == "Lt9j;"
            and calls(wrapper[2], "Lt9j;", "e"),
            "EXACT_LWXO_E_DELEGATION")
    initial = trace(latest, "Lwmi;", "<init>")
    require(calls(initial[48], "Lt9j;", "e")
            and calls(initial[56], "Lvmi;", "<init>", [0, 3]),
            "INITIAL_LVMI_FROM_SOURCE_E")
    require(trace(latest, "Lvmi;", "m")[8]["field"]["type"] == "Lwzi;",
            "LVMI_WZI_FIELD")
    getter = trace(latest, "Ls93;", "M0")
    require(calls(getter[20], "Lh5v;", "m")
            and getter[24]["field"]["type"] == "Lwzi;",
            "CURRENT_WZI_RETURN_FROM_TIMELINE")

    return {
        "verdict": "CONDITIONAL_WZI_IDENTITY_WITH_UNRESOLVED_RUNTIME_GATES",
        "publisher_version_code": packages[0]["version_code"],
        "proven_static_edges": [
            "setter_Wzi_parameter_reaches_Lal8",
            "Lal8_equals_true_retains_input_Wzi",
            "Lal8_equals_false_constructs_new_Wzi",
            "Lal8_factory_result_to_Lgdj_child0",
            "Lgdj_e_returns_child0_source_e",
            "Lqc5_inherits_Lwgz_e_delegation_through_Lnc5",
            "Lwxo_e_exact_source_delegate",
            "initial_Lwmi_to_Lvmi_from_source_e",
            "M0_reads_selected_timeline_Wzi"
        ],
        "not_proven": [
            "runtime_Lal8_equals_branch_for_selected_track",
            "runtime_M0_selected_playlist_entry_equals_setter_entry",
            "post_prepare_Lwmi_G_timeline_delegate",
            "selected_inner_factory_source_e_Wzi_instance_for_current_track",
            "runtime_selected_Ledj_audio_period_and_first_open_read",
            "ChromaSync_Track_queue_local_file_binding",
        ],
        "same_object_M0_to_setter": "UNKNOWN",
        "hook_proxy_apk": "NO_GO"
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--latest", required=True, type=Path)
    parser.add_argument("--expanded", required=True, type=Path)
    parser.add_argument("--caller", required=True, type=Path)
    parser.add_argument("--out", type=Path)
    args = parser.parse_args()
    verdict = validate(load(args.latest), load(args.expanded), load(args.caller))
    result = json.dumps(verdict, ensure_ascii=False, sort_keys=True, indent=2)
    if args.out:
        args.out.write_text(result + "\n", encoding="utf-8")
    print(result)


if __name__ == "__main__":
    main()
