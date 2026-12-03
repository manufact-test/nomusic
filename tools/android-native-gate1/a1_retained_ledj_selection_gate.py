#!/usr/bin/env python3
"""Offline validator for retained sanitized Yandex #170gpr Ledj selection evidence.

Consumes only the already-retained JSON reports (no APK/XAPK/DEX acquisition).
Proves static index alignment from Lgdj source children to Ledj child periods,
then SampleStream -> child-index mapping in Ledj.a. It deliberately does not
claim a runtime-selected child, active Factory/DataSource, or audible playback.
"""
from __future__ import annotations
import argparse, json, zipfile
from pathlib import Path


def load_json_zip(path: Path, expected_name: str):
    with zipfile.ZipFile(path) as z:
        names=[n for n in z.namelist() if n.endswith(".json")]
        if expected_name not in names:
            raise ValueError(f"missing retained report: {expected_name}")
        return json.loads(z.read(expected_name))


def require(ok, label):
    if not ok:
        raise ValueError("STATIC_LEDJ_SELECTION_EDGE_MISSING:"+label)


def trace(report, owner, name, descriptor):
    rows=report["coverage"]["method_traces"]
    matches=[x for x in rows if x.get("method",{}).get("owner")==owner
             and x.get("method",{}).get("name")==name
             and x.get("method",{}).get("descriptor")==descriptor]
    require(len(matches)==1, f"trace:{owner}.{name}:{descriptor}")
    return matches[0]


def ins_at(t, pc):
    rows=[x for x in t["instructions"] if x.get("pc")==pc]
    require(len(rows)==1, f"instruction:{t['method']['owner']}.{t['method']['name']}@{pc}")
    return rows[0]


def call(report, caller_owner, caller_name, pc, callee_owner, callee_name, callee_desc=None):
    rows=[]
    for x in report["focused_trace"]["callsites"]:
        c=x.get("caller",{}); sig=x.get("callee_signature",[])
        if c.get("owner")==caller_owner and c.get("method")==caller_name \
           and x.get("callsite_pc")==pc and len(sig)>=3 \
           and sig[0]==callee_owner and sig[1]==callee_name \
           and (callee_desc is None or sig[2]==callee_desc):
            rows.append(x)
    require(len(rows)==1, f"call:{caller_owner}.{caller_name}@{pc}->{callee_owner}.{callee_name}")
    return rows[0]


def decode_aput_object(row):
    require(row.get("opcode")=="4d", "Lgdj.o aput-object opcode")
    words=row.get("words",[])
    require(len(words)>=2, "Lgdj.o aput-object words")
    # Dalvik 23x: AA | opcode; BB | CC
    return {
        "value_register": (words[0] >> 8) & 0xff,
        "array_register": words[1] & 0xff,
        "index_register": (words[1] >> 8) & 0xff,
    }


def decode_move_result_object(row):
    require(row.get("opcode")=="0c", "move-result-object opcode")
    words=row.get("words",[])
    require(bool(words), "move-result-object words")
    return (words[0] >> 8) & 0xff


def run(expanded_zip: Path, caller_zip: Path, out: Path):
    expanded=load_json_zip(expanded_zip,"chromasync-identity-edges.json")
    boundary=load_json_zip(caller_zip,"170gpr-source-renderer-boundary.json")

    gdj=trace(expanded,"Lgdj;","o","(Lr9j;Lud8;J)Lv1j;")
    ledj_ctor=trace(expanded,"Ledj;","<init>","(Lr47;[J[Lv1j;)V")
    ledj_select=trace(expanded,"Ledj;","a","([Liyc;[Z[Ltuq;[ZJ)J")

    # Lgdj.o invokes Lt9j.o on sources[i], stores the returned Lv1j at periods[i],
    # and passes that exact periods array to the Ledj constructor.
    source_period_call=call(boundary,"Lgdj;","o",38,"Lt9j;","o","(Lr9j;Lud8;J)Lv1j;")
    receiver=source_period_call["receiver_origin"][0]
    require(receiver.get("kind")=="ARRAY_ELEMENT_READ", "source array element receiver")
    src_array=receiver.get("array_origin",[{}])[0]
    require(src_array.get("field_owner")=="Lgdj;" and src_array.get("field_type")=="[Lt9j;",
            "Lgdj source child array")
    source_index_reg=receiver.get("index_register")

    move_result=ins_at(gdj,41)
    aput=decode_aput_object(ins_at(gdj,42))
    require(decode_move_result_object(move_result)==aput["value_register"],
            "Lt9j.o result stored into period array")
    require(source_index_reg==aput["index_register"],
            "same loop index for source read and period write")

    ledj_call=call(boundary,"Lgdj;","o",73,"Ledj;","<init>","(Lr47;[J[Lv1j;)V")
    period_arg=ledj_call["arguments"][2]
    require(period_arg.get("type")=="[Lv1j;" and period_arg.get("register")==aput["array_register"],
            "same period array passed into Ledj")

    # Ledj stores constructor argument 2 as its all-child period array.
    child_array_writes=[x for x in ledj_ctor["instructions"]
                        if x.get("pc")==5 and x.get("field",{}).get("type")=="[Lv1j;"
                        and x.get("field",{}).get("role")=="INSTANCE_WRITE"]
    require(len(child_array_writes)==1, "Ledj stores constructor child-period array")
    child_field_index=child_array_writes[0]["field"]["field_index"]

    # Ledj.a invokes each child period using an element from that same field.
    child_call=call(boundary,"Ledj;","a",172,"Lv1j;","a","([Liyc;[Z[Ltuq;[ZJ)J")
    child_receiver=child_call["receiver_origin"][0]
    child_origin=child_receiver.get("array_origin",[{}])[0]
    require(child_origin.get("field_owner")=="Ledj;"
            and child_origin.get("field_type")=="[Lv1j;"
            and child_origin.get("field_slot_index")==child_field_index,
            "Ledj.a invokes an element of constructor child-period array")

    # The IdentityHashMap maps each output SampleStream object to child index i.
    map_put=call(boundary,"Ledj;","a",208,"Ljava/util/IdentityHashMap;","put",
                 "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    map_field=map_put["receiver_origin"][0]
    require(map_field.get("field_owner")=="Ledj;"
            and map_field.get("field_type")=="Ljava/util/IdentityHashMap;",
            "Ledj identity map field")
    stream_key=map_put["arguments"][0]["origin"][0]
    require(stream_key.get("kind")=="ARRAY_ELEMENT_READ"
            and stream_key.get("array_register")==14,
            "identity map key from selectTracks SampleStream[] argument")
    value_origin=map_put["arguments"][1]["origin"][0]
    require(value_origin.get("kind")=="METHOD_RETURN"
            and value_origin.get("callee_signature",[])[:2]==["Ljava/lang/Integer;","valueOf"],
            "identity map value is child index Integer")
    int_value_call=next((x for x in boundary["focused_trace"]["callsites"]
                         if x.get("invoke_ordinal")==value_origin.get("callsite_ordinal")
                         and x.get("caller",{}).get("owner")=="Ledj;"
                         and x.get("caller",{}).get("method")=="a"),None)
    require(int_value_call is not None, "Integer child-index callsite")
    int_arg=int_value_call["arguments"][0]["origin"][0]
    require(int_arg.get("kind")=="ADD_INT_LITERAL", "Integer value derives from loop index")
    child_index_source_reg=int_arg.get("source_register")

    # Same child index selects the period object added to active-child list.
    list_add=call(boundary,"Ledj;","a",233,"Ljava/util/ArrayList;","add",
                  "(Ljava/lang/Object;)Z")
    active_child_origin=list_add["arguments"][0]["origin"][0]
    active_array_origin=active_child_origin.get("array_origin",[{}])[0]
    active_index=active_child_origin.get("index_origin",[{}])[0]
    require(active_array_origin.get("field_owner")=="Ledj;"
            and active_array_origin.get("field_type")=="[Lv1j;"
            and active_array_origin.get("field_slot_index")==child_field_index,
            "active-child list uses exact child-period array")
    require(active_index.get("source_register")==child_index_source_reg,
            "stream-to-child map and active period list use same child index")

    # ArrayList.toArray is persisted as a separate active-child-period array.
    call(boundary,"Ledj;","a",258,"Ljava/util/ArrayList;","toArray",
         "([Ljava/lang/Object;)[Ljava/lang/Object;")
    selected_array_writes=[x for x in ledj_select["instructions"]
                           if x.get("pc")==264 and x.get("field",{}).get("type")=="[Lv1j;"
                           and x.get("field",{}).get("role")=="INSTANCE_WRITE"]
    require(len(selected_array_writes)==1, "Ledj stores active child-period array")
    selected_field_index=selected_array_writes[0]["field"]["field_index"]
    require(selected_field_index!=child_field_index,
            "active child array distinct from all-child period array")
    move_selected=ins_at(ledj_select,261)
    cast_selected=ins_at(ledj_select,262)
    write_selected=ins_at(ledj_select,264)
    selected_register=decode_move_result_object(move_selected)
    require(cast_selected.get("opcode")=="1f"
            and cast_selected.get("type_ref")=="[Lv1j;"
            and ((cast_selected.get("words",[0])[0] >> 8) & 0xff)==selected_register,
            "toArray result cast to Lv1j[]")
    require(write_selected.get("field",{}).get("field_index")==selected_field_index
            and ((write_selected.get("words",[0])[0] >> 8) & 0x0f)==selected_register,
            "toArray result stored as selected child-period array")

    result={
        "verdict":"STATIC_LEDj_SAMPLESTREAM_TO_CHILD_PERIOD_INDEX_PROVEN",
        "proven_static_edges":[
            "Lgdj_source_array_element_i_invokes_Lt9j_o",
            "Lt9j_o_return_stored_in_Lv1j_period_array_same_i",
            "same_Lv1j_period_array_passed_to_Ledj_constructor",
            "Ledj_a_invokes_child_period_from_constructor_array",
            "IdentityHashMap_maps_SampleStream_identity_to_child_index",
            "same_child_index_selects_active_child_period_list",
            "Ledj_stores_separate_active_child_period_array",
        ],
        "runtime_selected_child":"UNKNOWN",
        "runtime_active_factory":"UNKNOWN",
        "first_datasource_open_read_identity":"UNKNOWN",
        "selected_track_queue_local_file_identity":"UNKNOWN",
        "pre_decoder_boundary":"UNKNOWN",
        "proxy_activation":"NO_GO",
        "owner_phone_touched":False,
        "publisher_binary_downloaded":False,
        "publisher_binary_uploaded":False,
        "private_strings_or_media_exported":False,
    }
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(result,sort_keys=True,ensure_ascii=False),encoding="utf-8")
    return result


if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--expanded",required=True,type=Path)
    p.add_argument("--caller",required=True,type=Path)
    p.add_argument("--out",required=True,type=Path)
    a=p.parse_args()
    try:
        r=run(a.expanded,a.caller,a.out)
        print(json.dumps({"verdict":r["verdict"],"proven_edges":len(r["proven_static_edges"]),
                          "runtime_selected_child":r["runtime_selected_child"],
                          "proxy_activation":r["proxy_activation"]},sort_keys=True))
    except (ValueError,KeyError,IndexError,zipfile.BadZipFile,OSError) as exc:
        print(json.dumps({"verdict":"STATIC_LEDj_SELECTION_GATE_INCOMPLETE",
                          "error_class_only":type(exc).__name__},sort_keys=True))
        raise SystemExit(2)
