"""Exact native MAIN PID-owned LibXposed event decoder: only static enums.

Never return logcat message, thread, PID, package string, stack or any values
from the tested Yandex app. No telemetry or account access.
"""
from __future__ import annotations
import re
import sys
from pathlib import Path

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from clone_main_crash_buffer import main_exit_pids, LOG

def mode0_packaged_source_startup_status(raw_logcat: str) -> str:
    """Only finite CELIKOM #120 own-class ABI verdict, never raw logcat."""
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    values = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}'
        r'event=AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP;'
        r'origin=HOST0;error=([A-Z0-9_]{3,110})(?:;|\s)',
        raw_logcat)
    if not values:
        return "NOT_OBSERVED"
    # No ambiguous wins when multiple startups disagree about loaded ABI.
    unique = set(values)
    return next(iter(unique)) if len(unique) == 1 else "MULTIPLE_DISTINCT_RESULTS"


EVENTS={"ARMED","HI2_EXCEPTION","METRICA_EXCEPTION","APP_CONTEXT","LOADEDAPK_RESDIR","OWN_RES_ROUTE","MEDIA_DS_HOOK","MEDIA_DS_READ","MEDIA_DS_SOURCE","MEDIA_DS_EXTRACTOR_LINK","MEDIA_EXTRACTOR_HOOK","MEDIA_EXTRACTOR_SOURCE","MEDIA_EXTRACTOR_CALL",
        "AUDIO_FILEINFO_HOOK","AUDIO_DOWNLOADINFO_HOOK","AUDIO_EXO_FACTORY_HOOK",
        "AUDIO_EXO_OPEN_HOOK","AUDIO_EXO_READ_HOOK","AUDIO_EXO_DESCRIPTOR_HOOK",
        "AUDIO_EXO_DATASOURCE_HOOK","AUDIO_EXO_SOURCE_INSTANCE_HOOK","AUDIO_EXO_CLOSE_HOOK",
        "AUDIO_NATIVE_TRACK_ALBUM_HOOK","AUDIO_NATIVE_TRACK_ALBUM_COPY_HOOK",
        "AUDIO_NATIVE_TRACK_FLOW_HOOK","AUDIO_NATIVE_TRACK_REQUEST_HOOK",
        "AUDIO_NATIVE_TRACK_CONTINUATION_HOOK",
        "AUDIO_NATIVE_TRACK_RESUME_HOOK","AUDIO_NATIVE_MAIN_RESUME_HOOK",
        "AUDIO_ISSUER_PROXY_HOOK","AUDIO_FCK_RESPONSE_HOOK","AUDIO_FCK_REQUEST",
        "AUDIO_FCK_RESPONSE","AUDIO_FCK_RESPONSE_TRACK",
        "AUDIO_FCK_RESPONSE_JOIN","AUDIO_FCK_PARSE_RESPONSE_HOOK",
        "AUDIO_FCK_PARSE_RESPONSE","AUDIO_FCK_PARSE_RESPONSE_CALLS",
        "AUDIO_FCK_RESPONSE_BODY_HOOK","AUDIO_FCK_RESPONSE_BODY_GETTER",
        "AUDIO_FCK_RESPONSE_BODY_GETTER_CALLS","AUDIO_FCK_CIPHER_HOOK",
        "AUDIO_FCK_REPLACEMENT","AUDIO_FCK_RESPONSE_OBSERVATIONS",
        "AUDIO_FCK_FILEINFO_REPLACEMENT","AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES",
        "AUDIO_FCK_CIPHER_PASSTHROUGH","AUDIO_FCK_CIPHER_MARKER_INIT",
        "AUDIO_FCK_CIPHER_UNSUPPORTED",
        "AUDIO_NATIVE_TRACK_WRAPPER_HOOK","AUDIO_NATIVE_TCA_CREATOR_HOOK","AUDIO_NATIVE_MAIN_CONTINUATION_HOOK",
        "AUDIO_NATIVE_MAIN_SOURCE_HOOK","AUDIO_NATIVE_RENDERER_HOOK",
        "AUDIO_ORIGINAL_MEDIAITEM_HOOK","AUDIO_CHROMA120_MODE1_HOOK",
        "AUDIO_CHROMA120_MODE2_HOOK","UNCAUGHT",
        "FATAL_HOOK","FATAL_DISPATCH","METRICA_DETAIL","FATAL_DETAIL",
        "LAB_METRICA_FAILOPEN","PREFIX_HOOK","APP_LIFECYCLE",
         "METRICA_ACTIVATE","METRICA_CONTEXT","METRICA_LOADER","METRICA_PHASE",
         "ACTIVATION_HOOK","METRICA_STATE_HOOK","METRICA_API_HOOK",
         "METRICA_STATE","METRICA_API","REPORTER_HOOK","REPORTER_CALL",
         "METRICA_THROW_SITE","METRICA_THROW_EXEC","METRICA_THROW_LOADER",
         "METRICA_THROW_HINT","FATAL_THROW_SITE","FATAL_THROW_HINT",
         "SDK_CLASS","SDK_ACTIVATE_SIGNATURE","MODULES_HOOK",
         "MODULES_IS_ACTIVATED","PUSH_ACTIVATE","PUSH_ACTIVATE_HOOK","PUSH_INIT","PUSH_INIT_HOOK",
          "PUSH_HELPER_HOOK","PUSH_HELPER_BOOL",
          "PUSH_GUARD_HOOK","PUSH_GUARD_VALUE","PUSH_GUARD_INPUT",
          "PUSH_FATAL_HOOK","PUSH_FATAL_CALL",
          "PUSH_FATAL_OBJECT_HOOK","PUSH_FATAL_OBJECT","PUSH_FATAL_OBJECT_LOADER",
          "PUSH_FATAL_OBJECT_OUTCOME","PUSH_FATAL_GUARD_RETURN",
          "PUSH_FATAL_GUARD_THROW","PUSH_FATAL_CONSTRUCTOR_ORDER",
          "PUSH_FATAL_READ_FIELD_ENTER",
          "PUSH_FATAL_READ_FIELD_THROW",
          "PUSH_NEAR_GUARD_HOOK","PUSH_NEAR_GUARD_VALUE",
          "PUSH_ALL_FATAL_GUARD_HOOK","PUSH_ALL_FATAL_GUARD_VALUE",
          "METRICA_PROVIDER_RESOLVE","METRICA_PROVIDER_QUERY_HOOK",
          "METRICA_PROVIDER_QUERY","METRICA_SERVICE_HOOK",
          "METRICA_SERVICE_CALL",
         "PUSH_SERVICE_HOOK","PUSH_SERVICE_CALL","PUSH_SERVICE_PHASE","PUSH_SERVICE_ERROR",
         "PUSH_PROVIDER_HOOK","PUSH_PROVIDER_CALL","PUSH_PROVIDER_PHASE","PUSH_PROVIDER_ERROR",
         "PUSH_PROVIDER_REASON","PUSH_FATAL_PROVIDER_LINK",
         "PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER_CONFIG_DEFAULT",
         "PUSH_PROVIDER_CONFIG_RESOURCE",
         "PUSH_PROVIDER_CONFIG_CLONE_ID","PUSH_PROVIDER_CONFIG_STOCK_ID",
         "PUSH_PROVIDER_CONFIG_STOCK_VALUE",
         "METRICA_PUSH_THROW_CLASS","METRICA_PUSH_THROW_METHOD",
        "RUN_HOOK","RUN_ENTER","PREFIX_CHECK"}
ORIGINS={"METRICA_SDK","MUSIC_APP","NO_METRICA_FRAME",
         "CLONE","ORIGINAL","MISSING","OTHER",
         "STATIC_COROUTINE","VENDOR","REGISTERED","NO_HOOK",
         "STATIC_RUN_B","OWN_MAIN","OWN_AUX","ORIGINAL_MAIN","ORIGINAL_AUX",
         "THREAD_DISPATCH","THREAD_GROUP","RUNTIME_KILL_HANDLER",
         "RUNTIME_LOG_HANDLER","RUNTIME_LOOKUP",
         "UNKNOWN","NONE","APPLICATION","METRICA_LEGACY","METRICA_MODERN",
         "STOCK_AUTH","CLONE_AUTH","OTHER_AUTH","UNKNOWN_AUTH",
          "STOCK_TARGET","CLONE_TARGET","IMPLICIT_TARGET",
          "OTHER_TARGET","UNKNOWN_TARGET",
          "PUSH_MODERN","PUSH_LEGACY","PUSH_HELPER","PUSH_GUARD","PUSH_FATAL","PUSH_NEAR_GUARD","PUSH_SERVICE","PUSH_PROVIDER",
          "MEDIA_DATA_SOURCE","MEDIA_EXTRACTOR",
           "FILEINFO_DTO","DOWNLOADINFO_DTO","RETROFIT_RESPONSE","FILE_INFO_API",
            "RETROFIT_APP_LOADER","RETROFIT_API_LOADER","RETROFIT_CALL_LOADER",
            "RETROFIT_HANDLER_LOADER","RETROFIT_PROXY_LOADER","RETROFIT_OKHTTP_CALL",
             "RETROFIT_CALL_INSTANCE","HTTP_STATUS","BODY_CLASS",
            "EXPORT_SUMMARY","INIT","UPDATE_DOFINAL","OWNER_GRANT","EXO_FACTORY","EXO_DATASOURCE","EXO_DESCRIPTOR",
           "TRACK_ALBUM","TRACK_ALBUM_COPY","TRACK_FLOW","TRACK_REQUEST","TRACK_CONTINUATION","TRACK_WRAPPER","TRACK_CREATOR",
           "TRACK_CONTINUATION_RESUME","MAIN_CONTINUATION_RESUME","ISSUER_TRACKID_PROXY",
           "MAIN_CONTINUATION","MAIN_SOURCE",
          "CHILD_DESCRIPTOR","ORIGINAL_SOURCE","ORIGINAL_GATE",
          "TRACK_PLAYER_SOURCE_SCOPE","NATIVE_PLAYER_SOURCE_SETTER",
          "NATIVE_PERIOD_ADAPTER","NATIVE_PERIOD_FACTORY",
          "ORIGINAL_PERIOD_PREPARE","CURRENT_MEDIAITEM_SOURCE",
          "LIVE_PERIOD_ORIGINAL_SOURCE","QUEUE_SCOPE",
          "PUSH_ARG","ARG_ENTER","ARG_THROW","RECEIVER_ENTER","RECEIVER_THROW",
          "CASE_0","CASE_1","CASE_2","CASE_3",
          "CASE_4","CASE_5","CASE_6","CASE_7",
          "STATE_MARK_ACTIVATED","STATE_MARK_FULL","STATE_KILL",
          "STATE_CHECK_ACTIVATED","STATE_CHECK_FULL","STATE_CHECK_APP",
          "API_GET_REPORTER","API_ACTIVATE_REPORTER","API_REPORT_EVENT",
          "API_REPORT_ERROR","API_REPORT_FATAL","API_ACTIVITY_TRACK","API_DEVICE_ID",
          "REPORTER_EVENT","REPORTER_ERROR","REPORTER_FATAL",
          "REPORTER_SESSION","REPORTER_REVENUE","REPORTER_DATA"}
ERRORS={"EXC_UNKNOWN","EXC_SIGN_AND_AUTH","EXC_SIGNATURE","EXC_AUTH",
        "EXC_SDK_INIT","EXC_CONFIG","EXC_ASYNC",
        "APPINFO_CLONE","APPINFO_ORIGINAL","APPINFO_MISSING","APPINFO_OTHER",
        "INNER_CACHE","OUTER_OWN","OTHER_PATH","UNKNOWN_PATH",
        "HOOKED","HOOK_UNAVAILABLE","APPLIED","GUARD_REJECTED","LATE_ALREADY_CACHED",
        "TWO_REGISTERED","CANDIDATE_0","CANDIDATE_1","OTHER_SOURCE","NULL_SOURCE",
        "ILLEGAL_STATE","SECURITY","LINK","OTHER_THROWABLE",
        "DIRECT_METRICA","CAUSE_METRICA","NOT_METRICA","NON_THROWABLE",
        "DETAIL_UNKNOWN","DETAIL_NOT_INITIALIZED","DETAIL_ALREADY_ACTIVE",
        "DETAIL_API_KEY","DETAIL_PACKAGE_CONTEXT","DETAIL_ANDROID_COMPONENT",
        "DETAIL_CONFIG","DETAIL_PERMISSION","DETAIL_CRASH_HANDLER",
        "DETAIL_OTHER","DETAIL_UNOBSERVED",
        "EXC_PERMISSION","EXC_LOCALE","EXC_LIFECYCLE","EXC_OTHER",
        "REGISTERED","NOT_REGISTERED","NO_HOOK","NONE","ONE","FEW","MANY",
        "BODY","RETURNED_NULL","RETURNED_RESPONSE","CALL_CLASS_MISSING",
         "HTTP_2XX","HTTP_NON_2XX","HTTP_UNKNOWN",
        "NO_MATCHING_METHOD","FILEINFO_SHAPE","PENDING_OR_UNAVAILABLE",
        "PATCHED","DTO_SHAPE_OR_FIELD_MISMATCH",
        "RESPONSE_CLASS_MISSING","CLASS_LOOKUP_FAILED",
        "NO_MATCHING_CONSTRUCTOR","HOOK_REGISTRATION_FAILED",
        "TRACK_ID_RECORDED","TRACK_ID_UNAVAILABLE",
        "CASE_0","CASE_1","CASE_2",
        "CASE_3","CASE_4","CASE_5","CASE_6","CASE_7","CASE_OTHER",
        "CASE_UNKNOWN","MATCH_TRUE","MATCH_FALSE",
         "ENTER","RETURN","THROW","TRUE","FALSE","NON_BOOLEAN",
         "OTHER_THROW","EMPTY","NONEMPTY","NULL","OTHER_INPUT",
         "OBJECT_NULL","OBJECT_NULL_DEPENDENCY","OBJECT_NO_REFERENCE_FIELDS",
         "OBJECT_ALL_REFERENCES_SET","OBJECT_TOO_MANY_FIELDS","OBJECT_FIELDS_UNREADABLE",
         "FIELD_NULL","FIELD_SET","FIELD_UNREADABLE",
         "AFTER_TRUE","BEFORE_TRUE","OUTSIDE_FATAL_CALL",
         "PROVIDER_MESSAGE_ABSENT","PROVIDER_DEFAULT_META_PAIR",
         "PROVIDER_CUSTOM_META_PAIR","PROVIDER_GOOGLE_RESOURCE_PAIR",
         "PROVIDER_IDENTIFIERS_GENERIC","PROVIDER_FIREBASE_OTHER",
         "PROVIDER_REASON_OTHER","PROVIDER_REASON_UNKNOWN",
         "PROVIDER_NO_VALID_CONTROLLER","PAIR_BOTH","PAIR_APP_ONLY",
         "PAIR_SENDER_ONLY","PAIR_NONE","PAIR_UNKNOWN",
         "SAME_CALL_PROVIDER_THROW","NO_PROVIDER_THROW_OBSERVED",
         "GUARD_THROW","GUARD_MIXED","GUARD_TRUE_ONLY","GUARD_FALSE_ONLY",
         "GUARD_NONBOOLEAN","GUARD_NOT_IN_CALL",
         "CTOR_AFTER_TRUE","CTOR_BEFORE_TRUE","CTOR_NOT_IN_SCOPE",
         "CTOR_OTHER_IDENTITY",
         "ABSENT","STOCK_OWNER","CLONE_OWNER","OTHER_OWNER","PROBE_ERROR",
         "NULL_RESULT","NONNULL_RESULT","FALSE_RESULT","SUCCESS_RESULT",
         "CLONE","ORIGINAL","MISSING","OTHER",
         "LOADER_MATCH","LOADER_DIFFERENT","LOADER_NULL","LOADER_UNKNOWN",
         "SDK_LEGACY","SDK_LEGACY_PUBLIC","SDK_LEGACY_IMPL","SDK_LEGACY_OTHER",
         "SDK_COMMON_UTILS","SDK_COMMON_API","SDK_IDENTIFIERS","SDK_PUSH",
         "SDK_NETWORK","SDK_PLUGINS","SDK_BILLING","SDK_ANALYTICS",
         "SDK_COMMON_INTERNAL","SDK_UTILS",
         "SDK_CRASH","SDK_SERVICE","SDK_STARTUP","SDK_PROXY",
         "SDK_REPORTER","SDK_INTERNAL","SDK_PUBLIC","SDK_NO_FRAME",
         "EXEC_COROUTINE","EXEC_EXECUTOR","EXEC_HANDLER","EXEC_OTHER",
         "HINT_LEGACY_API","HINT_MODERN_API","HINT_METRICA_GENERAL","HINT_NONE",
         "CLASS_PRESENT","CLASS_MISSING","ACTIVATE_PRESENT","ACTIVATE_ABSENT",
         "PUSH_NONE","PUSH_IMPL","PUSH_COMMON","PUSH_SERVICE","PUSH_FIREBASE",
         "PUSH_CORE","PUSH_OTHER","PUSH_METHOD_NONE","PUSH_METHOD_INIT",
         "PUSH_METHOD_ACTIVATE","PUSH_METHOD_OBFUSCATED_A",
         "PUSH_METHOD_OBFUSCATED_L","PUSH_METHOD_OTHER",
         "BEFORE_ONCREATE","DURING_ONCREATE","AFTER_ONCREATE",
         "AMBIGUOUS_CONSTRUCTOR","GET_FILE_INFO_DTO","FILE_INFO_DTO",
         "BODY_NULL","BODY_OTHER","TRACK_ID_ABSENT",
         "REQUEST_TRACKID_MATCH","REQUEST_TRACKID_UNSEEN",
         "JOINED_CURRENT_SOURCE","NO_CURRENT_SOURCE","RESPONSE_NOT_ELIGIBLE"}
# The owner already embeds all of these inside ONE Android13 runtime.
# These are registration claims only; playback still requires later evidence.
HOST0_EXACT_CHAIN_MODES=(
    ("AUDIO_ORIGINAL_MEDIAITEM_HOOK","CHILD_DESCRIPTOR"),
    ("AUDIO_CHROMA120_MODE1_HOOK","ORIGINAL_SOURCE"),
    ("AUDIO_CHROMA120_MODE2_HOOK","ORIGINAL_GATE"),
)
HOST0_REQUIRED_NATIVE_HOOKS=(
    "TRACK_PLAYER_SOURCE_SCOPE",
    "NATIVE_PLAYER_SOURCE_SETTER",
    "NATIVE_PERIOD_ADAPTER",
    "NATIVE_PERIOD_FACTORY",
    "ORIGINAL_PERIOD_PREPARE",
    "CURRENT_MEDIAITEM_SOURCE",
)

def host0_complete_original_harness_registration(witness:dict)->bool:
    """Exact CURRENT Android MAIN runtime only, not a standalone JVM test.

    Do not report a live integrated host if the CELIKOM #120 native renderer,
    original audio source chain or original Track creator hooks failed to
    register inside that SAME assembled APK/PID. Runtime playback remains a
    separate unverified criterion; no grant/source mutation occurs here.
    """
    return bool(
        witness.get("host0_current_apk_all_mode0_hooks_registered")
        and witness.get("read_only_witness_arm_marker_seen")
        and witness.get("host0_original_chromasync_three_modes_registered")
        and all(value=="REGISTERED" for value in
            witness.get("stage_b_pinned_source_registration",{}).values())
        and len(witness.get("stage_b_pinned_source_registration",{}))==8
        and all(value=="REGISTERED" for value in
            witness.get("stage_b_native_track_source_hooks",{}).values())
        and len(witness.get("stage_b_native_track_source_hooks",{}))==12
        and not witness.get("lab_only_metrica_fatal_suppression_observed",True)
    )


MARKER=re.compile(r"^event=([A-Z_0-9]+);origin=([A-Z_0-9]+);"
                  r"error=([A-Z_0-9]+);thread=(MAIN|OTHER)$")


def scoped_metrica_witness(exit_info:str,logcat:str,
                           stable_live_main_pid:int|str|None=None)->dict:
    owned=main_exit_pids(exit_info,"pro.celikom.yandex.nativeclonelab")
    # Successful 75-second MAIN has no ApplicationExitInfo. Accept only the
    # separately verified CURRENT pidof MAIN, never helper/aux processes or
    # arbitrary PIDs. This number remains private inside the runner.
    admitted=False
    if stable_live_main_pid is not None:
        value=str(stable_live_main_pid)
        if re.fullmatch(r"[1-9][0-9]{0,8}",value):
            owned.add(int(value))
            admitted=True
    seen=[]
    exact_service_events=[] # bounded separate capture; original 250-event gate unchanged
    resource_route_events=[] # one exact runtime witness, independent 250-event gate
    own_route_trial_events=[] # strictly finite opt-in own loader experiment
    media_read_events=[] # separately capped exact 2025 MediaDataSource readAt
    media_reader_candidates=[] # separately capped first 12 source-class labels
    media_extractor_identity_links=[] # first 8 exact Java object identity matches
    extractor_events=[] # one bounded source-to-Android-extractor observation
    audio_source_hooks=[] # independently capped finite registrations
    fck_response_events=[] # exact #120 Retrofit response boundary, independent cap
    fck_request_events=[] # exact #120 FileInfoApi invocation, independent cap
    mode0_hooks={} # last bounded true original hook registrations, not 250-event prefix
    chain_hooks={} # original Chroma mode0/1/2 exact signed roles
    for line in logcat.splitlines()[-25000:]:
        parsed=LOG.match(line)
        if parsed is None or int(parsed.group(1)) not in owned:
            continue
        _,severity,tag,msg=parsed.groups()
        if tag.strip()!="CELIKOM_A1_EXIT_WITNESS" or severity not in ("I","D"):
            continue
        match=MARKER.fullmatch(msg.strip())
        if match is None:
            continue
        event,origin,error,thread=match.groups()
        dynamic_body_class = (
            event == "AUDIO_FCK_RESPONSE" and origin == "BODY_CLASS"
            and re.fullmatch(r"BODY_CLASS_[A-Z0-9_]{1,48}", error) is not None
        )
        if event not in EVENTS or origin not in ORIGINS or (
                error not in ERRORS and not dynamic_body_class):
            continue
        if (event=="AUDIO_NATIVE_RENDERER_HOOK"
                and origin in HOST0_REQUIRED_NATIVE_HOOKS
                and error in ("REGISTERED","NO_HOOK")):
            # Latest exact hook status wins. A late NO_HOOK revokes an
            # earlier registration; a sibling/foreign PID cannot count.
            mode0_hooks[origin]=error
        if (event,origin) in HOST0_EXACT_CHAIN_MODES and error in (
                "REGISTERED","NO_HOOK"):
            chain_hooks[(event,origin)]=error
        if event in ("PUSH_SERVICE_HOOK","PUSH_SERVICE_CALL","PUSH_SERVICE_PHASE","PUSH_SERVICE_ERROR",
                     "PUSH_PROVIDER_HOOK","PUSH_PROVIDER_CALL","PUSH_PROVIDER_PHASE","PUSH_PROVIDER_ERROR",
                     "PUSH_PROVIDER_REASON","PUSH_FATAL_PROVIDER_LINK",
                     "PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER_CONFIG_DEFAULT",
                     "PUSH_PROVIDER_CONFIG_RESOURCE","PUSH_PROVIDER_CONFIG_CLONE_ID",
                     "PUSH_PROVIDER_CONFIG_STOCK_ID",
                     "PUSH_PROVIDER_CONFIG_STOCK_VALUE") and len(exact_service_events)<96:
            exact_service_events.append((event,origin,error,thread))
        if event=="LOADEDAPK_RESDIR" and origin=="CLONE" and len(resource_route_events)<12:
            resource_route_events.append(error)
        if event=="OWN_RES_ROUTE" and origin=="CLONE" and len(own_route_trial_events)<16:
            own_route_trial_events.append(error)
        if event in ("MEDIA_DS_HOOK","MEDIA_DS_READ") and origin=="MEDIA_DATA_SOURCE" and len(media_read_events)<32:
            media_read_events.append((event,error))
        if event=="MEDIA_DS_SOURCE" and origin=="MEDIA_DATA_SOURCE" and error in ("CANDIDATE_0","CANDIDATE_1") and len(media_reader_candidates)<12:
            media_reader_candidates.append(error)
        if event=="MEDIA_DS_EXTRACTOR_LINK" and origin=="MEDIA_DATA_SOURCE" and error in ("CANDIDATE_0","CANDIDATE_1") and len(media_extractor_identity_links)<8:
            media_extractor_identity_links.append(error)
        if event in ("MEDIA_EXTRACTOR_HOOK","MEDIA_EXTRACTOR_SOURCE","MEDIA_EXTRACTOR_CALL") and origin=="MEDIA_EXTRACTOR" and len(extractor_events)<32:
            extractor_events.append((event,error))
        if event=="AUDIO_FCK_REQUEST" and len(fck_request_events)<64:
            fck_request_events.append((event,origin,error))
        if event in ("AUDIO_FCK_RESPONSE_HOOK","AUDIO_FCK_RESPONSE",
                      "AUDIO_FCK_RESPONSE_TRACK","AUDIO_FCK_RESPONSE_JOIN",
                      "AUDIO_FCK_PARSE_RESPONSE_HOOK","AUDIO_FCK_PARSE_RESPONSE",
                      "AUDIO_FCK_PARSE_RESPONSE_CALLS","AUDIO_FCK_RESPONSE_BODY_HOOK",
                      "AUDIO_FCK_RESPONSE_BODY_GETTER",
                      "AUDIO_FCK_RESPONSE_BODY_GETTER_CALLS","AUDIO_FCK_CIPHER_HOOK",
        "AUDIO_FCK_REPLACEMENT","AUDIO_FCK_RESPONSE_OBSERVATIONS",
        "AUDIO_FCK_FILEINFO_REPLACEMENT","AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES",
        "AUDIO_FCK_CIPHER_PASSTHROUGH","AUDIO_FCK_CIPHER_MARKER_INIT",
        "AUDIO_FCK_CIPHER_UNSUPPORTED") and len(fck_response_events)<128:
            fck_response_events.append((event,origin,error))
        if (event in ("AUDIO_FILEINFO_HOOK","AUDIO_DOWNLOADINFO_HOOK",
                      "AUDIO_EXO_FACTORY_HOOK","AUDIO_EXO_OPEN_HOOK",
                      "AUDIO_EXO_READ_HOOK","AUDIO_EXO_DESCRIPTOR_HOOK",
                      "AUDIO_EXO_DATASOURCE_HOOK","AUDIO_EXO_SOURCE_INSTANCE_HOOK","AUDIO_EXO_CLOSE_HOOK",
                      "AUDIO_NATIVE_TRACK_ALBUM_HOOK","AUDIO_NATIVE_TRACK_ALBUM_COPY_HOOK",
        "AUDIO_NATIVE_TRACK_FLOW_HOOK","AUDIO_NATIVE_TRACK_REQUEST_HOOK",
                      "AUDIO_NATIVE_TRACK_CONTINUATION_HOOK",
                      "AUDIO_NATIVE_TRACK_RESUME_HOOK","AUDIO_NATIVE_MAIN_RESUME_HOOK",
                      "AUDIO_ISSUER_PROXY_HOOK",
                      "AUDIO_NATIVE_TRACK_WRAPPER_HOOK","AUDIO_NATIVE_TCA_CREATOR_HOOK","AUDIO_NATIVE_MAIN_CONTINUATION_HOOK",
                      "AUDIO_NATIVE_MAIN_SOURCE_HOOK")
                and len(audio_source_hooks)<32):
            audio_source_hooks.append((event,origin,error))
        if len(seen)<250:
            seen.append((event,origin,error,thread))
        # Keep scanning finite 25k log lines solely for this exact source
        # witness, even if existing diagnostics consumed their 250 slots.
    metrica=[x for x in seen if x[0]=="METRICA_EXCEPTION"]
    contexts=[x for x in seen if x[0]=="APP_CONTEXT"]
    uncaught=[x for x in seen if x[0]=="UNCAUGHT"]
    dispatch=[x for x in seen if x[0]=="FATAL_DISPATCH"]
    installed=[x for x in seen if x[0]=="FATAL_HOOK"]
    same=[x for x in dispatch if x[2] in ("DIRECT_METRICA","CAUSE_METRICA")]
    constructor_details=[x for x in seen if x[0]=="METRICA_DETAIL"]
    fatal_details=[x for x in seen if x[0]=="FATAL_DETAIL"]
    failopen=[x for x in seen if x[0]=="LAB_METRICA_FAILOPEN"]
    activation=[x for x in seen if x[0]=="METRICA_ACTIVATE"]
    phases=[x for x in seen if x[0]=="METRICA_PHASE"]
    loaders=[x for x in seen if x[0]=="METRICA_LOADER"]
    sdk_context=[x for x in seen if x[0]=="METRICA_CONTEXT"]
    lifecycle=[x for x in seen if x[0]=="APP_LIFECYCLE"]
    sdk_state=[x for x in seen if x[0]=="METRICA_STATE"]
    sdk_api=[x for x in seen if x[0]=="METRICA_API"]
    reporter_calls=[x for x in seen if x[0]=="REPORTER_CALL"]
    throw_sites=[x for x in seen if x[0]=="METRICA_THROW_SITE"]
    throw_execution=[x for x in seen if x[0]=="METRICA_THROW_EXEC"]
    throw_loaders=[x for x in seen if x[0]=="METRICA_THROW_LOADER"]
    exact_fatal_sites=[x for x in seen if x[0]=="FATAL_THROW_SITE"]
    exact_fatal_hints=[x for x in seen if x[0]=="FATAL_THROW_HINT"]
    sdk_class=[x for x in seen if x[0]=="SDK_CLASS"]
    sdk_activate_signature=[x for x in seen if x[0]=="SDK_ACTIVATE_SIGNATURE"]
    module_checks=[x for x in seen if x[0]=="MODULES_IS_ACTIVATED"]
    module_hooks=[x for x in seen if x[0]=="MODULES_HOOK"]
    push_activations=[x for x in seen if x[0]=="PUSH_ACTIVATE"]
    push_inits=[x for x in seen if x[0]=="PUSH_INIT"]
    push_init_hooks=[x for x in seen if x[0]=="PUSH_INIT_HOOK"]
    push_hooks=[x for x in seen if x[0]=="PUSH_ACTIVATE_HOOK"]
    service_call=[x for x in seen if x[0]=="METRICA_SERVICE_CALL"]
    exact_push_service_hook=[x for x in exact_service_events if x[0]=="PUSH_SERVICE_HOOK"]
    exact_push_service_call=[x for x in exact_service_events if x[0]=="PUSH_SERVICE_CALL"]
    exact_push_service_phase=[x for x in exact_service_events if x[0]=="PUSH_SERVICE_PHASE"]
    exact_push_service_error=[x for x in exact_service_events if x[0]=="PUSH_SERVICE_ERROR"]
    exact_push_provider_hook=[x for x in exact_service_events if x[0]=="PUSH_PROVIDER_HOOK"]
    exact_push_provider_call=[x for x in exact_service_events if x[0]=="PUSH_PROVIDER_CALL"]
    exact_push_provider_phase=[x for x in exact_service_events if x[0]=="PUSH_PROVIDER_PHASE"]
    exact_push_provider_error=[x for x in exact_service_events if x[0]=="PUSH_PROVIDER_ERROR"]
    exact_push_provider_reason=[x for x in exact_service_events if x[0]=="PUSH_PROVIDER_REASON"]
    exact_push_provider_link=[x for x in exact_service_events if x[0]=="PUSH_FATAL_PROVIDER_LINK"]
    exact_push_provider_config=[
        x for x in exact_service_events if x[0] in (
            "PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER_CONFIG_DEFAULT",
            "PUSH_PROVIDER_CONFIG_RESOURCE","PUSH_PROVIDER_CONFIG_CLONE_ID",
            "PUSH_PROVIDER_CONFIG_STOCK_ID","PUSH_PROVIDER_CONFIG_STOCK_VALUE")]
    service_hook=[x for x in seen if x[0]=="METRICA_SERVICE_HOOK"]
    provider_resolve=[x for x in seen if x[0]=="METRICA_PROVIDER_RESOLVE"]
    provider_query=[x for x in seen if x[0]=="METRICA_PROVIDER_QUERY"]
    provider_query_hook=[x for x in seen if x[0]=="METRICA_PROVIDER_QUERY_HOOK"]
    private_helper=[x for x in seen if x[0]=="PUSH_HELPER_BOOL"]
    private_helper_hook=[x for x in seen if x[0]=="PUSH_HELPER_HOOK"]
    all_guard=[x for x in seen if x[0]=="PUSH_ALL_FATAL_GUARD_VALUE"]
    all_guard_hook=[x for x in seen if x[0]=="PUSH_ALL_FATAL_GUARD_HOOK"]
    near_guard=[x for x in seen if x[0]=="PUSH_NEAR_GUARD_VALUE"]
    near_guard_hook=[x for x in seen if x[0]=="PUSH_NEAR_GUARD_HOOK"]
    exact_guard=[x for x in seen if x[0]=="PUSH_GUARD_VALUE"]
    exact_input=[x for x in seen if x[0]=="PUSH_GUARD_INPUT"]
    exact_guard_hook=[x for x in seen if x[0]=="PUSH_GUARD_HOOK"]
    exact_fatal=[x for x in seen if x[0]=="PUSH_FATAL_CALL"]
    exact_fatal_hook=[x for x in seen if x[0]=="PUSH_FATAL_HOOK"]
    obj_hook=[x for x in seen if x[0]=="PUSH_FATAL_OBJECT_HOOK"]
    obj_state=[x for x in seen if x[0]=="PUSH_FATAL_OBJECT"]
    obj_loader=[x for x in seen if x[0]=="PUSH_FATAL_OBJECT_LOADER"]
    obj_outcome=[x for x in seen if x[0]=="PUSH_FATAL_OBJECT_OUTCOME"]
    guard_correlated=[x for x in seen if x[0] in (
        "PUSH_FATAL_GUARD_RETURN","PUSH_FATAL_GUARD_THROW")]
    constructor_correlated=[x for x in seen if x[0]=="PUSH_FATAL_CONSTRUCTOR_ORDER"]
    direct_field=[x for x in seen if x[0] in ("PUSH_FATAL_READ_FIELD_ENTER",
                                             "PUSH_FATAL_READ_FIELD_THROW")]
    push_throw_classes=[x for x in seen if x[0]=="METRICA_PUSH_THROW_CLASS"]
    push_throw_methods=[x for x in seen if x[0]=="METRICA_PUSH_THROW_METHOD"]
    focus_events={"METRICA_ACTIVATE","MODULES_IS_ACTIVATED","PUSH_ACTIVATE","PUSH_INIT",
                  "METRICA_PROVIDER_QUERY","METRICA_SERVICE_CALL",
                  "PUSH_NEAR_GUARD_VALUE","PUSH_ALL_FATAL_GUARD_VALUE",
                  "METRICA_PUSH_THROW_CLASS","METRICA_PUSH_THROW_METHOD",
                  "APP_LIFECYCLE"}
    sequence=[(event,origin,category) for event,origin,category,_thread
              in seen if event in focus_events][:65]
    first_metrica=next((i for i,x in enumerate(seen) if x[0]=="METRICA_EXCEPTION"),None)
    first_uncaught=next((i for i,x in enumerate(seen) if x[0]=="UNCAUGHT"),None)
    return {
        "stable_live_main_pid_admitted_without_disclosure":admitted,
        "read_only_loadedapk_runtime_resource_route_categories":resource_route_events,
        "own_resource_path_trial_bounded_events":own_route_trial_events,
        "read_only_mediadatasource_two_hooks_registered":(
            ("MEDIA_DS_HOOK","TWO_REGISTERED") in media_read_events),
        "read_only_mediadatasource_readat_states":{
            state:sum(event=="MEDIA_DS_READ" and value==state
                      for event,value in media_read_events)
            for state in ("ENTER","RETURN","THROW")},
        "read_only_mediadatasource_readat_candidate_labels":sorted(set(media_reader_candidates)),
        "read_only_extractor_readat_same_object_candidates":sorted(set(media_extractor_identity_links)),
        "read_only_extractor_readat_same_object_event_count_bounded":len(media_extractor_identity_links),
        "read_only_extractor_readat_same_object_proves_music_playback":False,
        "read_only_extractor_readat_same_object_proves_track_album_edition":False,
        "read_only_mediadatasource_no_source_bytes_disclosed":True,
        "read_only_extractor_source_hook_registered":(
            ("MEDIA_EXTRACTOR_HOOK","REGISTERED") in extractor_events),
        "read_only_extractor_source_candidates_observed":sorted({
            val for event,val in extractor_events if event=="MEDIA_EXTRACTOR_SOURCE"}),
        "read_only_extractor_source_call_states":{
            state:sum(event=="MEDIA_EXTRACTOR_CALL" and val==state
                      for event,val in extractor_events)
            for state in ("ENTER","RETURN","THROW")},
        "read_only_extractor_no_source_values_disclosed":True,
        "host0_original_chromasync_chain_registration":{
            label:chain_hooks.get((event,origin),"NOT_SEEN")
            for label,(event,origin) in zip(
                ("MODE0_CHILD","MODE1_SOURCE","MODE2_PLAYER"),
                HOST0_EXACT_CHAIN_MODES)
        },
        "host0_original_chromasync_three_modes_registered":all(
            chain_hooks.get((event,origin))=="REGISTERED"
            for event,origin in HOST0_EXACT_CHAIN_MODES
        ),
        "host0_current_apk_mode0_native_registration":{
            name:mode0_hooks.get(name,"NOT_SEEN")
            for name in HOST0_REQUIRED_NATIVE_HOOKS
        },
        "host0_current_apk_all_mode0_hooks_registered":all(
            mode0_hooks.get(name)=="REGISTERED"
            for name in HOST0_REQUIRED_NATIVE_HOOKS
        ),
        "host0_verified_same_runtime_playback":False,
        "host0_product_done":False,
        "stage_b_pinned_source_registration":{
            name:("REGISTERED" if (name,origin,"REGISTERED") in audio_source_hooks
                  else "NO_HOOK" if (name,origin,"NO_HOOK") in audio_source_hooks
                  else "NOT_SEEN")
            for name,origin in (
                ("AUDIO_FILEINFO_HOOK","FILEINFO_DTO"),
                ("AUDIO_DOWNLOADINFO_HOOK","DOWNLOADINFO_DTO"),
                ("AUDIO_EXO_FACTORY_HOOK","EXO_FACTORY"),
                ("AUDIO_EXO_DESCRIPTOR_HOOK","EXO_DESCRIPTOR"),
                ("AUDIO_EXO_SOURCE_INSTANCE_HOOK","EXO_DATASOURCE"),
                ("AUDIO_EXO_OPEN_HOOK","EXO_DATASOURCE"),
                ("AUDIO_EXO_READ_HOOK","EXO_DATASOURCE"),
                ("AUDIO_EXO_CLOSE_HOOK","EXO_DATASOURCE"))
        },
        "stage_b_native_track_source_hooks":{
            name:("REGISTERED" if (name,origin,"REGISTERED") in audio_source_hooks
                  else "NO_HOOK" if (name,origin,"NO_HOOK") in audio_source_hooks
                  else "NOT_SEEN")
            for name,origin in (
                ("AUDIO_NATIVE_TRACK_ALBUM_HOOK","TRACK_ALBUM"),
                ("AUDIO_NATIVE_TRACK_ALBUM_COPY_HOOK","TRACK_ALBUM_COPY"),
                ("AUDIO_NATIVE_TRACK_FLOW_HOOK","TRACK_FLOW"),
                ("AUDIO_NATIVE_TRACK_REQUEST_HOOK","TRACK_REQUEST"),
                ("AUDIO_NATIVE_TRACK_CONTINUATION_HOOK","TRACK_CONTINUATION"),
                ("AUDIO_NATIVE_TRACK_WRAPPER_HOOK","TRACK_WRAPPER"),
                ("AUDIO_NATIVE_TCA_CREATOR_HOOK","TRACK_CREATOR"),
                ("AUDIO_NATIVE_MAIN_CONTINUATION_HOOK","MAIN_CONTINUATION"),
                ("AUDIO_NATIVE_TRACK_RESUME_HOOK","TRACK_CONTINUATION_RESUME"),
                ("AUDIO_NATIVE_MAIN_RESUME_HOOK","MAIN_CONTINUATION_RESUME"),
                ("AUDIO_ISSUER_PROXY_HOOK","ISSUER_TRACKID_PROXY"),
                ("AUDIO_NATIVE_MAIN_SOURCE_HOOK","MAIN_SOURCE"))
        },
        "fck_response_hook_status":(
            "REGISTERED" if any(
                event=="AUDIO_FCK_RESPONSE_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                } and error=="REGISTERED"
                for event,origin,error in fck_response_events) else
            "NO_HOOK" if any(
                event=="AUDIO_FCK_RESPONSE_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                }
                for event,origin,_ in fck_response_events) else "NOT_SEEN"),
        "fck_response_hook_failure_reasons":sorted({
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE_HOOK" and origin in {
                "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                "RETROFIT_PROXY_LOADER","EXPORT_SUMMARY"
            } and error not in ("REGISTERED","NO_HOOK")}),
        "fck_parse_response_hook_status":(
            "REGISTERED" if any(
                event=="AUDIO_FCK_PARSE_RESPONSE_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                } and error=="REGISTERED"
                for event,origin,error in fck_response_events) else
            "NO_HOOK" if any(
                event=="AUDIO_FCK_PARSE_RESPONSE_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                }
                for event,origin,_ in fck_response_events) else "NOT_SEEN"),
        "fck_parse_response_hook_failure_reasons":sorted({
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_PARSE_RESPONSE_HOOK" and origin in {
                "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                "RETROFIT_PROXY_LOADER","EXPORT_SUMMARY"
            } and error not in ("REGISTERED","NO_HOOK")}),
        "fck_response_http_statuses":sorted({
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE" and origin=="HTTP_STATUS"
        }),
        "fck_response_body_class_tokens":sorted({
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE" and origin=="BODY_CLASS"
        }),
        "fck_parse_response_call_count":sum(
            event=="AUDIO_FCK_PARSE_RESPONSE" for event,_,_ in fck_response_events),
        "fck_parse_response_calls_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_PARSE_RESPONSE_CALLS" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_response_body_hook_status":(
            "REGISTERED" if any(
                event=="AUDIO_FCK_RESPONSE_BODY_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                } and error=="REGISTERED"
                for event,origin,error in fck_response_events) else
            "NO_HOOK" if any(
                event=="AUDIO_FCK_RESPONSE_BODY_HOOK" and origin in {
                    "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                    "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                    "RETROFIT_PROXY_LOADER","RETROFIT_CALL_INSTANCE","EXPORT_SUMMARY"
                }
                for event,origin,_ in fck_response_events) else "NOT_SEEN"),
        "fck_response_body_hook_failure_reasons":sorted({
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE_BODY_HOOK" and origin in {
                "RETROFIT_APP_LOADER","RETROFIT_API_LOADER",
                "RETROFIT_CALL_LOADER","RETROFIT_HANDLER_LOADER",
                "RETROFIT_PROXY_LOADER","EXPORT_SUMMARY"
            } and error not in ("REGISTERED","NO_HOOK")}),
        "fck_response_body_getter_call_count":sum(
            event=="AUDIO_FCK_RESPONSE_BODY_GETTER"
            for event,_,_ in fck_response_events),
        "fck_response_body_getter_calls_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE_BODY_GETTER_CALLS" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_cipher_hook_status":(
            "REGISTERED" if any(
                event=="AUDIO_FCK_CIPHER_HOOK" and origin=="EXPORT_SUMMARY"
                and error=="REGISTERED" for event,origin,error in fck_response_events)
            else "NO_HOOK" if any(
                event=="AUDIO_FCK_CIPHER_HOOK" and origin=="EXPORT_SUMMARY"
                for event,origin,_ in fck_response_events) else "NOT_SEEN"),
        "fck_cipher_passthrough_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_CIPHER_PASSTHROUGH" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_cipher_marker_init_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_CIPHER_MARKER_INIT" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_cipher_unsupported_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_CIPHER_UNSUPPORTED" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_fileinfo_replacement_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_FILEINFO_REPLACEMENT" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_fileinfo_replacement_misses_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_replacement_success_count":sum(
            event=="AUDIO_FCK_REPLACEMENT" and error=="PATCHED"
            for event,_,error in fck_response_events),
        "fck_replacement_miss_count":sum(
            event=="AUDIO_FCK_REPLACEMENT" and error in {
                "PENDING_OR_UNAVAILABLE","DTO_SHAPE_OR_FIELD_MISMATCH"
            } for event,_,error in fck_response_events),
        "fck_response_observations_bucket":next((
            error for event,origin,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE_OBSERVATIONS" and origin=="EXPORT_SUMMARY"),
            "NOT_SEEN"),
        "fck_file_info_request_count":sum(
            event=="AUDIO_FCK_REQUEST" for event,_,_ in fck_request_events),
        "fck_file_info_request_trackid_recorded_count":sum(
            error=="TRACK_ID_RECORDED" for _,_,error in fck_request_events),
        "fck_file_info_request_trackid_unavailable_count":sum(
            error=="TRACK_ID_UNAVAILABLE" for _,_,error in fck_request_events),
        "fck_file_info_response_count":sum(
            event=="AUDIO_FCK_RESPONSE" for event,_,_ in fck_response_events),
        "fck_file_info_response_body_categories":sorted({
            error for event,_,error in fck_response_events
            if event=="AUDIO_FCK_RESPONSE"}),
        "fck_response_request_trackid_match_count":sum(
            event=="AUDIO_FCK_RESPONSE_TRACK" and error=="REQUEST_TRACKID_MATCH"
            for event,_,error in fck_response_events),
        "fck_response_request_trackid_unseen_count":sum(
            event=="AUDIO_FCK_RESPONSE_TRACK" and error=="REQUEST_TRACKID_UNSEEN"
            for event,_,error in fck_response_events),
        "fck_response_trackid_absent_count":sum(
            event=="AUDIO_FCK_RESPONSE_TRACK" and error=="TRACK_ID_ABSENT"
            for event,_,error in fck_response_events),
        "fck_response_joined_current_source_count":sum(
            event=="AUDIO_FCK_RESPONSE_JOIN" and error=="JOINED_CURRENT_SOURCE"
            for event,_,error in fck_response_events),
        "fck_response_join_no_current_source_count":sum(
            event=="AUDIO_FCK_RESPONSE_JOIN" and error=="NO_CURRENT_SOURCE"
            for event,_,error in fck_response_events),
        "fck_response_join_ineligible_count":sum(
            event=="AUDIO_FCK_RESPONSE_JOIN" and error=="RESPONSE_NOT_ELIGIBLE"
            for event,_,error in fck_response_events),
        "stage_b_registered_hooks_are_not_audio_replacement":True,
        "stage_b_current_player_album_edition_attested":False,
        "sdk_exception_throw_sites":sorted({x[2] for x in throw_sites}),
        "sdk_exception_exec_contexts":sorted({x[2] for x in throw_execution}),
        "sdk_exception_thread_loader_categories":sorted({x[2] for x in throw_loaders}),
        "exact_fatal_sdk_throw_sites":sorted({x[2] for x in exact_fatal_sites}),
        "fatal_throw_site_observed":bool(exact_fatal_sites),
        "fatal_sdk_init_message_hints":sorted({x[2] for x in exact_fatal_hints}),
        "push_throw_subpackage_categories":sorted({x[2] for x in push_throw_classes}),
        "push_throw_method_categories":sorted({x[2] for x in push_throw_methods}),
        "activation_push_order_bounded":sequence,
        "exact_post_true_push_service_hook_registered":any(
            x[2]=="REGISTERED" for x in exact_push_service_hook),
        "exact_post_true_push_service_states":{
            state:sum(x[2]==state for x in exact_push_service_call)
            for state in ("ENTER","RETURN","THROW")},
        "exact_post_true_push_service_phase":[x[2] for x in exact_push_service_phase[:12]],
        "exact_post_true_push_service_error":[x[2] for x in exact_push_service_error[:12]],
        "exact_post_true_push_service_original_execution_preserved":True,
        "exact_post_true_push_provider_hook_registered":any(
            x[2]=="REGISTERED" for x in exact_push_provider_hook),
        "exact_post_true_push_provider_states":{
            state:sum(x[2]==state for x in exact_push_provider_call)
            for state in ("ENTER","RETURN","THROW")},
        "exact_post_true_push_provider_phase":[x[2] for x in exact_push_provider_phase[:12]],
        "exact_post_true_push_provider_error":[x[2] for x in exact_push_provider_error[:12]],
        "exact_post_true_push_provider_reason":[x[2] for x in exact_push_provider_reason[:12]],
        "exact_post_true_push_provider_same_fatal_call":[x[2] for x in exact_push_provider_link[:12]],
        "exact_post_true_provider_config_presence":{
            family:[x[2] for x in exact_push_provider_config if x[0]==event][:12]
            for family,event in (
                ("CUSTOM_META","PUSH_PROVIDER_CONFIG_CUSTOM"),
                ("DEFAULT_META","PUSH_PROVIDER_CONFIG_DEFAULT"),
                ("GOOGLE_RESOURCE","PUSH_PROVIDER_CONFIG_RESOURCE"))},
        "exact_post_true_provider_namespace_lookup":{
            family:[x[2] for x in exact_push_provider_config if x[0]==event][:12]
            for family,event in (
                ("CLONE_RESOURCE_ID","PUSH_PROVIDER_CONFIG_CLONE_ID"),
                ("PUBLISHER_NAMESPACE_ID","PUSH_PROVIDER_CONFIG_STOCK_ID"),
                ("PUBLISHER_NAMESPACE_VALUE","PUSH_PROVIDER_CONFIG_STOCK_VALUE"))},
        "service_hook_registered":any(x[2]=="REGISTERED" for x in service_hook),
        "service_sdk_target_states":{
            name:{state:sum(x[1]==name and x[2]==state for x in service_call)
                  for state in ("ENTER","NULL_RESULT","FALSE_RESULT",
                                "SUCCESS_RESULT","THROW")}
            for name in ("STOCK_TARGET","CLONE_TARGET","IMPLICIT_TARGET",
                         "OTHER_TARGET","UNKNOWN_TARGET")},
        "service_sdk_timeline":[(x[1],x[2]) for x in service_call[:48]],
        "provider_metadata_owners":{
            name:sorted({x[2] for x in provider_resolve if x[1]==name})
            for name in ("STOCK_AUTH","CLONE_AUTH")},
        "provider_query_hook_registered":any(
            x[2]=="REGISTERED" for x in provider_query_hook),
        "provider_query_sdk_states":{
            name:{state:sum(x[1]==name and x[2]==state for x in provider_query)
                  for state in ("ENTER","NULL_RESULT","NONNULL_RESULT","THROW")}
            for name in ("STOCK_AUTH","CLONE_AUTH","OTHER_AUTH","UNKNOWN_AUTH")},
        "provider_query_sdk_timeline":[(x[1],x[2]) for x in provider_query[:48]],
        "private_all_exact_guard_hook_registered":any(
            x[2]=="REGISTERED" for x in all_guard_hook),
        "private_all_exact_guard_case_states":{
            case:{state:sum(x[1]==case and x[2]==state for x in all_guard)
                  for state in ("ENTER","TRUE","FALSE","THROW")}
            for case in ("CASE_0","CASE_1","CASE_2","CASE_3",
                         "CASE_4","CASE_5","CASE_6","CASE_7")},
        "private_all_exact_guard_timeline":[(x[1],x[2]) for x in all_guard[:64]],
        "private_push_near_fatal_guard_hook_registered":any(
            x[2]=="REGISTERED" for x in near_guard_hook),
        "private_push_near_fatal_guard_states":{
            state:sum(x[2]==state for x in near_guard)
            for state in ("ENTER","TRUE","FALSE","NON_BOOLEAN","OTHER_THROW")},
        "private_push_near_fatal_guard_timeline":[x[2] for x in near_guard[:48]],
        "private_push_guard_hook_registered":any(x[2]=="REGISTERED" for x in exact_guard_hook),
        "private_push_guard_input_states":{
            state:sum(x[2]==state for x in exact_input)
            for state in ("NULL","EMPTY","NONEMPTY","OTHER_INPUT")},
        "private_push_guard_input_timeline":[x[2] for x in exact_input[:48]],
        "private_push_guard_result_states":{state:sum(x[2]==state for x in exact_guard)
            for state in ("ENTER","TRUE","FALSE","NON_BOOLEAN","OTHER_THROW")},
        "private_push_guard_timeline":[x[2] for x in exact_guard[:48]],
        "private_push_fatal_hook_registered":any(x[2]=="REGISTERED" for x in exact_fatal_hook),
        "private_push_fatal_result_states":{state:sum(x[2]==state for x in exact_fatal)
            for state in ("ENTER","RETURN","DIRECT_METRICA","OTHER_THROW")},
        "private_push_fatal_timeline":[x[2] for x in exact_fatal[:48]],
        "exact_push_object_hook_registered":any(x[2]=="REGISTERED" for x in obj_hook),
        "exact_push_object_state_timeline":[(x[1],x[2]) for x in obj_state[:32]],
        "exact_push_object_loader_categories":sorted({x[2] for x in obj_loader}),
        "exact_push_object_outcome_timeline":[x[2] for x in obj_outcome[:16]],
        "exact_push_same_call_guard_states":[(x[0],x[2])
                                             for x in guard_correlated[:16]],
        "exact_push_same_call_constructor_order":[x[2]
                                                  for x in constructor_correlated[:16]],
        "exact_push_direct_receiver_field_states":[(x[0],x[1],x[2]) for x in direct_field[:64]],
        "exact_push_object_raw_fields_or_values_disclosed":False,
        "private_push_helper_bool_hook_registered":any(
            x[2]=="REGISTERED" for x in private_helper_hook),
        "private_push_helper_bool_call_states":{
            state:sum(x[2]==state for x in private_helper)
            for state in ("ENTER","TRUE","FALSE","THROW")},
        "private_push_helper_bool_timeline": [x[2] for x in private_helper[:48]],
        "private_push_target_names_disclosed":False,
        "modules_activation_predicate_checks": {
            family:{state:sum(x[1]==family and x[2]==state for x in module_checks)
                    for state in ("TRUE","FALSE","THROW")}
            for family in ("METRICA_MODERN","METRICA_LEGACY")},
        "modules_activation_predicate_hook": {
            family:sorted({x[2] for x in module_hooks if x[1]==family})
            for family in ("METRICA_MODERN","METRICA_LEGACY")},
        "push_init_callbacks": {
            family:{state:sum(x[1]==family and x[2]==state for x in push_inits)
                    for state in ("ENTER","RETURN","THROW")}
            for family in ("PUSH_MODERN","PUSH_LEGACY")},
        "push_init_hook":{
            family:sorted({x[2] for x in push_init_hooks if x[1]==family})
            for family in ("PUSH_MODERN","PUSH_LEGACY")},
        "push_activation_callbacks": {
            family:{state:sum(x[1]==family and x[2]==state for x in push_activations)
                    for state in ("ENTER","RETURN","THROW")}
            for family in ("PUSH_MODERN","PUSH_LEGACY")},
        "push_activation_hook": {
            family:sorted({x[2] for x in push_hooks if x[1]==family})
            for family in ("PUSH_MODERN","PUSH_LEGACY")},
        "sdk_public_class_probe": {
            family:sorted({x[2] for x in sdk_class if x[1]==family})
            for family in ("METRICA_LEGACY","METRICA_MODERN")},
        "sdk_activate_method_probe": {
            family:sorted({x[2] for x in sdk_activate_signature if x[1]==family})
            for family in ("METRICA_LEGACY","METRICA_MODERN")},
        "reporter_hook_registered":any(
            x[0]=="REPORTER_HOOK" and x[2]=="REGISTERED" for x in seen),
        "reporter_calls_bounded":len(reporter_calls),
        "reporter_call_timeline":[(x[1],x[2]) for x in reporter_calls[:70]],
        "reporter_throw_categories":sorted({
            x[1] for x in reporter_calls if x[2]=="THROW"}),
        "sdk_internal_hook_registered":any(
            x[0]=="METRICA_STATE_HOOK" and x[2]=="REGISTERED" for x in seen),
        "sdk_public_hook_registered":any(
            x[0]=="METRICA_API_HOOK" and x[2]=="REGISTERED" for x in seen),
        "sdk_internal_state_timeline": [(x[1],x[2]) for x in sdk_state[:55]],
        "sdk_public_api_timeline": [(x[1],x[2]) for x in sdk_api[:55]],
        "sdk_internal_mark_full_returned":any(
            x[1]=="STATE_MARK_FULL" and x[2]=="RETURN" for x in sdk_state),
        "sdk_internal_kill_returned":any(
            x[1]=="STATE_KILL" and x[2]=="RETURN" for x in sdk_state),
        "sdk_public_throw_categories":sorted({
            x[1] for x in sdk_api if x[2]=="THROW"}),
        "metrica_activation_by_sdk": {
            family:{state:sum(x[1]==family and x[2]==state for x in activation)
                    for state in ("ENTER","RETURN","THROW")}
            for family in ("METRICA_LEGACY","METRICA_MODERN")},
        "metrica_activation_hook_registered":any(
            x[0]=="ACTIVATION_HOOK" and x[2]=="REGISTERED" for x in seen),
        "metrica_context_categories":sorted({x[2] for x in sdk_context}),
        "metrica_loader_categories":sorted({x[2] for x in loaders}),
        "metrica_activation_phases":sorted({x[2] for x in phases}),
        "app_oncreate_enter_seen":any(x[2]=="ENTER" for x in lifecycle),
        "app_oncreate_return_seen":any(x[2]=="RETURN" for x in lifecycle),
        "read_only_application_attach_context_seen":bool(contexts),
        "read_only_attach_context_identity_categories":sorted({x[1] for x in contexts}),
        "read_only_attach_appinfo_identity_categories":sorted({x[2] for x in contexts}),
        "uncaught_exception_observed":bool(uncaught),
        "fatal_handler_hook_registration":sorted({
            x[1] for x in installed if x[2]=="REGISTERED"}),
        "fatal_handler_hook_missing":sorted({
            x[1] for x in installed if x[2]=="NO_HOOK"}),
        "fatal_dispatch_observed":bool(dispatch),
        "fatal_dispatch_paths":sorted({x[1] for x in dispatch}),
        "bounded_metrica_constructor_detail_categories":sorted({
            x[2] for x in constructor_details}),
        "bounded_fatal_metrica_detail_categories":sorted({
            x[2] for x in fatal_details}),
        "fatal_metrica_detail_observed":bool(fatal_details),
        "lab_only_metrica_fatal_suppression_observed":bool(failopen),
        "lab_only_metrica_fatal_suppression_count_bounded":len(failopen),
        "fatal_dispatch_event_count_bounded":len(dispatch),
        "fatal_throwable_metrica_direct_identity_seen":any(
            x[2]=="DIRECT_METRICA" for x in dispatch),
        "fatal_throwable_metrica_cause_identity_seen":any(
            x[2]=="CAUSE_METRICA" for x in dispatch),
        "fatal_throwable_link_verdict":(
            "DIRECT_IDENTITY" if any(x[2]=="DIRECT_METRICA" for x in dispatch)
            else "CAUSE_IDENTITY" if any(x[2]=="CAUSE_METRICA" for x in dispatch)
            else "FATAL_SEEN_NO_CONSTRUCTOR_IDENTITY" if dispatch
            else "FATAL_DISPATCH_NOT_OBSERVED"),

        "uncaught_illegal_state_observed":any(x[2]=="ILLEGAL_STATE" for x in uncaught),
        "metrica_exception_precedes_uncaught": (
            first_metrica is not None and first_uncaught is not None
            and first_metrica < first_uncaught),

        "read_only_witness_arm_marker_seen":any(x[0]=="ARMED" for x in seen),
        "read_only_metrica_exception_marker_seen":bool(metrica),
        "metrica_exception_callsite_origins":sorted({x[1] for x in metrica}),
        "metrica_exception_message_categories":sorted({x[2] for x in metrica}),
        "metrica_exception_thread_roles":sorted({x[3] for x in metrica}),
        "metrica_exception_event_count_bounded":len(metrica),
        "all_witness_events_bounded":len(seen),
        "raw_logcat_disclosed":False,"pid_disclosed":False,
        "message_or_vendor_symbol_disclosed":False,
    }
