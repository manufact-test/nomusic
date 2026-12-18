#!/usr/bin/env python3
"""A1-414: READ-ONLY survey of original upper-level playback refresh commands.

Searches the exact publisher-signed original for high-level quality/refresh/
network-recovery/MediaSession actions rather than altering CELIKOM playback.
Reports opaque tokens, fixed roles and direct signed FileInfo/Player edges,
never vendor code, original member names, URLs, track data or APK bytes.
A static call graph is *not* an acoustic or same-song proof.
"""
from __future__ import annotations
import argparse
from collections import Counter, defaultdict
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_current_mediaitem_reload_audit as original
import a1_414_signed_item_fileinfo_reachability_audit as reach

CATEGORIES={
    "QUALITY": ("quality", "bitrate", "lossless", "hifi", "hires", "flac", "soundquality"),
    "REFRESH": ("refresh", "reload", "revalidate", "invalidate", "renew"),
    "RECOVERY": ("reconnect", "retry", "recovery", "recover", "fallback"),
    "NETWORK": ("networkchange", "connectivitychange", "onavailable", "onlost"),
}
SESSION_COMMANDS={
    "onCustomAction", "onCommand", "sendCommand", "sendCustomAction",
    "onPrepareFromMediaId", "onPlayFromMediaId",
}
MAX_CANDIDATE_BODIES=2500
MAX_REPORT_ROWS=30
MAX_CALLS_PER_METHOD=2000
MAX_SEMANTIC_DIRECTED_EDGES=200000
MAX_METHODS=300000
PINNED_RECOVERY_TRACK_REFRESH_CANDIDATES={"99aaedcb40e45c42","b8867c6d18dcb0dc"}
# Hashes above describe observed signed candidate callsite identity, never
# arbitrary obfuscated name strings or private account data.

def semantic_categories(method):
    owner,name,_=method
    search=owner.lower()+" "+name.lower()
    # Restrict obfuscated method names to owners in explicit playback or
    # publisher packages; broad generic runtime "retry" is not a candidate.
    if not (owner.startswith(("Lcom/yandex/music/","Lru/yandex/music/"))
            or owner in original.PLAYER_ROOTS
            or name in SESSION_COMMANDS):
        return []
    flags=[category for category,words in CATEGORIES.items()
           if any(word in search for word in words)]
    if name in SESSION_COMMANDS:
        flags.append("MEDIASESSION")
    return flags

def invocation_profile(dex, code):
    calls=Counter()
    for _pc,op,words in audit.instructions(dex,code):
        if op not in audit.INVOKES:continue
        target=dex.method(words[1])
        calls[target]+=1
        if sum(calls.values())>MAX_CALLS_PER_METHOD:
            raise ValueError("A1414_OUTER_METHOD_INVOKE_LIMIT")
    return calls

def classify_custom_literal(value):
    """Fixed labels only. Never print original signed string values."""
    if not isinstance(value,str) or len(value)>256:
        return None
    s=value.lower()
    if any(w in s for w in ("refresh","reload","revalidate","renew")):
        return "REFRESH"
    if any(w in s for w in ("retry","reconnect","recover","recovery")):
        return "RECOVERY"
    if any(w in s for w in ("soundquality","bitrate","lossless","audio_quality","audiotrack")):
        return "QUALITY"
    if "fileinfo" in s:
        return "FILEINFO"
    if any(w in s for w in ("seek","skip","queue","stop","pause")):
        return "DISRUPTIVE_TRANSPORT"
    return None


def custom_action_literal_roles(dex, code):
    roles=Counter()
    for _pc,op,words in audit.instructions(dex,code):
        if op==0x1a and len(words)>=2:
            index=words[1]
        elif op==0x1b and len(words)>=3:
            index=words[1]|(words[2]<<16)
        else:
            continue
        label=classify_custom_literal(dex.string(index))
        if label:
            roles[label]+=1
    return dict(sorted(roles.items()))


def audit_signed(splits):
    definitions={}
    candidates=[]
    callbacks=[]
    defined_count=0
    six_dex=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",ent.filename):continue
                if ent.file_size>audit.DEX_MAX:
                    raise ValueError("A1414_OUTER_DEX_LIMIT")
                six_dex+=1
                dex=audit.Dex(archive.read(ent.filename))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    if method in definitions:raise ValueError("A1414_OUTER_DUPLICATE_DEFINITION")
                    definitions[method]=(dex,code)
                    defined_count+=1
                    if defined_count>MAX_METHODS:
                        raise ValueError("A1414_OUTER_METHOD_COUNT_LIMIT")
                    categories=semantic_categories(method)
                    if method[1] in SESSION_COMMANDS and method[2].endswith(")V"):
                        callbacks.append((method,dex,code))
                    if not categories or not code:continue
                    if len(candidates)>=MAX_CANDIDATE_BODIES:
                        raise ValueError("A1414_OUTER_TOO_MANY_CANDIDATES")
                    candidates.append((method,categories,dex,code))
    if six_dex!=6:
        raise ValueError("A1414_OUTER_SIGNED_SIX_DEX_REQUIRED")
    category_totals=Counter()
    interesting=[]
    for method,roles,dex,code in candidates:
        category_totals.update(roles)
        calls=invocation_profile(dex,code)
        direct_roles=Counter()
        for target,n in calls.items():
            if target[0]==original.FILEINFO:direct_roles["FILEINFO_API"]+=n
            if target==original.SIGNED_SELECTOR:direct_roles["SIGNED_SOURCE_SELECTOR"]+=n
            if target==original.SOURCE_SETTER:direct_roles["EXOPLAYER_SOURCE_SETTER"]+=n
            if target[1] in ("stop","seekTo","clearMediaItems") and (
                target[0] in original.PLAYER_ROOTS):direct_roles["DISRUPTIVE_PLAYER_COMMAND"]+=n
            if target[1]=="prepare" and target[0] in original.PLAYER_ROOTS:
                direct_roles["PLAYER_PREPARE"]+=n
            if original.typed_item_abi(target):direct_roles["MEDIAITEM_TYPED_PLAYER"]+=n
            if "LtCa;" in target[2]:direct_roles["ORIGINAL_TRACK_WRAPPER"]+=n
            if target[1] in SESSION_COMMANDS:direct_roles["SESSION_COMMAND"]+=n
        parameters=audit.parse_types(method[2])
        track_arg=("LtCa;" in parameters)
        item_arg=("LOf6;" in parameters)
        source_arg=any(x in ("LSl6;","LiLb;") for x in parameters)
        count=sum(direct_roles.values())
        if count or (len(roles)>=2 and len(interesting)<MAX_REPORT_ROWS):
            interesting.append({
                "token":original.token(method),
                "roles":roles,
                "track_parameter":track_arg,
                "media_item_parameter":item_arg,
                "source_parameter":source_arg,
                "direct_edges":dict(sorted(direct_roles.items())),
                "exact_source_returned":method[2].endswith((")LSl6;",")LiLb;")),
                "just_static_indicators":True,
            })
    interesting.sort(key=lambda x:(
        -(x["direct_edges"].get("FILEINFO_API",0)+
          x["direct_edges"].get("SIGNED_SOURCE_SELECTOR",0)),
        -sum(x["direct_edges"].values()),
        x["token"],
    ))
    # Only the two original retry/recovery methods that directly pass the
    # publisher TrackWrapper are inspected one level deeper. Others remain
    # untouched. Structural call reachability never guarantees active audio.
    selected_methods=[(method,roles,dex,code)
                      for method,roles,dex,code in candidates
                      if original.token(method) in PINNED_RECOVERY_TRACK_REFRESH_CANDIDATES]
    if len(selected_methods)!=len(PINNED_RECOVERY_TRACK_REFRESH_CANDIDATES):
        raise ValueError("A1414_OUTER_RECOVERY_CANDIDATE_DRIFT")
    focused=[]
    for method,roles,dex,code in selected_methods:
        invokes=invocation_profile(dex,code)
        track_calls=[]
        for callee,n in invokes.items():
            if "LtCa;" not in callee[2]:continue
            call_roles={
                "accepts_exact_track_wrapper":"LtCa;" in audit.parse_types(callee[2]),
                "returns_track_wrapper":callee[2].endswith(")LtCa;"),
                "returns_fileinfo_dto":"FileInfoDto;" in callee[2].split(")")[-1],
                "has_continuation_parameter":
                    "Lkotlin/coroutines/Continuation;" in callee[2],
                "is_fileinfo_owner":callee[0]==original.FILEINFO,
                "is_exact_signed_source_selector":callee==original.SIGNED_SELECTOR,
            }
            case=reach.bounded_forward(callee,definitions,depth=8,limit=2500)
            track_calls.append({
                "callee_token":original.token(callee),
                "call_count":n,
                "shape":call_roles,
                "downstream":case,
                "callee_owner_family":
                    "PUBLISHER_NAMED" if callee[0].startswith(
                        ("Lcom/yandex/music/","Lru/yandex/music/")) else
                    "OTHER_OBFUSCATED_OR_LIB",
            })
        nearby_calls=[
            {"callee_token":original.token(m),
             "callee_kind":"SESSION_CONTROL" if m[1] in SESSION_COMMANDS else
                           "CURRENT_AUDIO_SOURCE" if m==original.SOURCE_SETTER else
                           "FILEINFO_API" if m[0]==original.FILEINFO else
                           "SIGNED_SOURCE_SELECTION" if m==original.SIGNED_SELECTOR else
                           "OTHER",
             "accepts_mediaitem":"LOf6;" in m[2],
             "accepts_track":"LtCa;" in m[2],
             "accepts_position":"J" in audit.parse_types(m[2]),
             "is_async":"Lkotlin/coroutines/Continuation;" in m[2]}
            for m in invokes
        ]
        focused.append({
            "token":original.token(method),
            "owner_named_publisher":method[0].startswith(
                ("Lcom/yandex/music/","Lru/yandex/music/")),
            "signature_accepts_track":"LtCa;" in method[2],
            "signature_accepts_player":"LA14;" in method[2],
            "signature_accepts_position":"J" in audit.parse_types(method[2]),
            "invoke_count":sum(invokes.values()),
            "all_target_invoke_shapes":nearby_calls[:40],
            "track_related_calls":track_calls[:20],
        })
    callback_roles=Counter()
    cb_profiles=[]
    callback_deep=[]
    for method,dex,code in callbacks:
        callback_roles[method[1]]+=1
        if code==0:continue
        calls=invocation_profile(dex,code)
        outbound={
            "FILEINFO_API":sum(n for k,n in calls.items() if k[0]==original.FILEINFO),
            "SIGNED_SELECTOR":sum(n for k,n in calls.items() if k==original.SIGNED_SELECTOR),
            "SOURCE_SETTER":sum(n for k,n in calls.items() if k==original.SOURCE_SETTER),
            "STOP_OR_SEEK":sum(n for k,n in calls.items()
                if k[1] in ("stop","seekTo") and k[0] in original.PLAYER_ROOTS),
            "TRACK_WRAPPER":sum(n for k,n in calls.items() if "LtCa;" in k[2]),
        }
        if any(outbound.values()):
            cb_profiles.append({
                "token":original.token(method),
                "callback_type":"SESSION_RELOAD" if "MediaId" in method[1] else "CUSTOM",
                "edges":outbound,
            })
        # MediaSession custom commands are the only externally dispatchable
        # candidates under investigation. Trace concrete method-body calls;
        # do not mutate a live session based on static flags or string hints.
        if method[1] in ("onCustomAction","onCommand","sendCustomAction","sendCommand"):
            profile=reach.bounded_forward(method,definitions,depth=8,limit=2600)
            callback_deep.append({
                "token":original.token(method),
                "kind":method[1],
                "exact_action_bundle_abi":
                    method[2]=="(Ljava/lang/String;Landroid/os/Bundle;)V",
                "publisher_owner":method[0].startswith(
                    ("Lcom/yandex/music/","Lru/yandex/music/")),
                "literal_role_census":custom_action_literal_roles(dex,code),
                "audio_edges":outbound,
                "forward_bounds":profile,
            })
    return {
        "verdict":"A1414_SIGNED_PUBLISHER_OUTER_CONTROL_CANDIDATE_CENSUS",
        "dex_count":six_dex,
        "defined_count":defined_count,
        "outer_command_method_count":len(candidates),
        "categories":dict(sorted(category_totals.items())),
        "session_command_counts":dict(sorted(callback_roles.items())),
        "top_outer_control_candidates":interesting[:MAX_REPORT_ROWS],
        "session_callbacks_with_audio_edges":cb_profiles[:MAX_REPORT_ROWS],
        "session_custom_action_deep_profiles":callback_deep[:MAX_REPORT_ROWS],
        "exact_signed_recovery_track_candidates":focused,
        "reference_not_live_current_track":True,
        "same_song_fresh_fileinfo_source_continuity_proven":False,
        "no_original_code_or_user_private_data_exported":True,
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    p=parser.parse_args()
    xapk=p.xapk
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get(
        "GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_OUTER_PRIVATE_ACTIONS_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_OUTER_EXACT_ISSUER_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-outer-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if (len(splits)!=16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_OUTER_SIGNATURE_OR_SPLIT_MISMATCH")
        result=audit_signed(splits)
    print("A1414_OUTER_CONTROL="+json.dumps(result,sort_keys=True))

if __name__=="__main__":
    main()
