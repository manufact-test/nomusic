"""Synthetic only: MAIN-exit PID bounded events, no user data leak."""
import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from a1_metrica_witness_private_parser import scoped_metrica_witness
PKG="pro.celikom.yandex.nativeclonelab"
EXIT=f"ApplicationExitInfo #0: pid=431 process={PKG} reason=4 status=0\n"

def log(pid,s):
    return f"11-12 12:00:01.123 {pid} {pid} I CELIKOM_A1_EXIT_WITNESS: {s}\n"


class Mode0SourceAbiPreflightTest(unittest.TestCase):
    def test_exact_finite_owned_runtime_event_only(self):
        from a1_metrica_witness_private_parser import mode0_packaged_source_startup_status
        target="AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP"
        safe=log(431,f"event={target};origin=HOST0;error=MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_MODULE_FB0;thread=MAIN")
        self.assertEqual(mode0_packaged_source_startup_status(safe),
            "MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_MODULE_FB0")
        self.assertEqual(mode0_packaged_source_startup_status(""),"NOT_OBSERVED")
        self.assertEqual(mode0_packaged_source_startup_status(None),"UNAVAILABLE")
        self.assertEqual(mode0_packaged_source_startup_status(
            log(431,f"event={target};origin=HOST0;error=unsafe/path/with/token;thread=MAIN")),
            "NOT_OBSERVED")
        self.assertEqual(mode0_packaged_source_startup_status(
            safe+log(431,f"event={target};origin=HOST0;error=MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED;thread=MAIN")),
            "MULTIPLE_DISTINCT_RESULTS")
        self.assertEqual(mode0_packaged_source_startup_status(
            log(431,f"event={target};origin=FOREIGN;error=MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED;thread=MAIN")),
            "NOT_OBSERVED")


class ReadOnlyMetricaWitnessTest(unittest.TestCase):
    def test_host0_chromasync_mode0_mode1_mode2_are_one_real_main(self):
        from a1_metrica_witness_private_parser import HOST0_EXACT_CHAIN_MODES
        events=""
        for event,origin in HOST0_EXACT_CHAIN_MODES:
            events+=log(431,f"event={event};origin={origin};error=REGISTERED;thread=MAIN")
        got=scoped_metrica_witness(EXIT,events)
        self.assertTrue(got["host0_original_chromasync_three_modes_registered"])
        self.assertEqual(got["host0_original_chromasync_chain_registration"],{
            "MODE0_CHILD":"REGISTERED",
            "MODE1_SOURCE":"REGISTERED",
            "MODE2_PLAYER":"REGISTERED",
        })
        outsider=events.replace(
            log(431,"event=AUDIO_CHROMA120_MODE2_HOOK;origin=ORIGINAL_GATE;error=REGISTERED;thread=MAIN"),
            log(432,"event=AUDIO_CHROMA120_MODE2_HOOK;origin=ORIGINAL_GATE;error=REGISTERED;thread=MAIN"))
        self.assertFalse(scoped_metrica_witness(EXIT,outsider)[
            "host0_original_chromasync_three_modes_registered"])
        revoked=events+log(431,"event=AUDIO_ORIGINAL_MEDIAITEM_HOOK;origin=CHILD_DESCRIPTOR;error=NO_HOOK;thread=MAIN")
        self.assertFalse(scoped_metrica_witness(EXIT,revoked)[
            "host0_original_chromasync_three_modes_registered"])

    def test_host0_complete_harness_requires_all_existing_components(self):
        from a1_metrica_witness_private_parser import (
            HOST0_REQUIRED_NATIVE_HOOKS,host0_complete_original_harness_registration
        )
        expected={
            "host0_current_apk_all_mode0_hooks_registered":True,
            "host0_original_chromasync_three_modes_registered":True,
            "read_only_witness_arm_marker_seen":True,
            "stage_b_pinned_source_registration":{str(i):"REGISTERED" for i in range(8)},
            "stage_b_native_track_source_hooks":{str(i):"REGISTERED" for i in range(12)},
            "lab_only_metrica_fatal_suppression_observed":False,
        }
        self.assertTrue(host0_complete_original_harness_registration(expected))
        for key in ("host0_current_apk_all_mode0_hooks_registered",
                    "host0_original_chromasync_three_modes_registered",
                    "read_only_witness_arm_marker_seen"):
            changed={**expected,key:False}
            self.assertFalse(host0_complete_original_harness_registration(changed))
        for key in ("stage_b_pinned_source_registration",
                    "stage_b_native_track_source_hooks"):
            changed={**expected,key:{**expected[key],"0":"NO_HOOK"}}
            self.assertFalse(host0_complete_original_harness_registration(changed))
            missing={**expected,key:{k:v for k,v in expected[key].items() if k!="0"}}
            self.assertFalse(host0_complete_original_harness_registration(missing))
        self.assertFalse(host0_complete_original_harness_registration({
            **expected,"lab_only_metrica_fatal_suppression_observed":True
        }))
        self.assertFalse(host0_complete_original_harness_registration({
            **expected,"stage_b_pinned_source_registration":{}
        }))

    def test_host0_selected_native_mode0_hooks_all_require_same_main(self):
        from a1_metrica_witness_private_parser import HOST0_REQUIRED_NATIVE_HOOKS
        events=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")
        for hook in HOST0_REQUIRED_NATIVE_HOOKS:
            events+=log(431,f"event=AUDIO_NATIVE_RENDERER_HOOK;origin={hook};error=REGISTERED;thread=OTHER")
        good=scoped_metrica_witness(EXIT,events)
        self.assertTrue(good["host0_current_apk_all_mode0_hooks_registered"])
        self.assertFalse(good["host0_product_done"])
        self.assertFalse(good["host0_verified_same_runtime_playback"])
        self.assertEqual(len(good["host0_current_apk_mode0_native_registration"]),
                         len(HOST0_REQUIRED_NATIVE_HOOKS))
        foreign=events.replace(
            log(431,"event=AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_MEDIAITEM_SOURCE;error=REGISTERED;thread=OTHER"),
            log(432,"event=AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_MEDIAITEM_SOURCE;error=REGISTERED;thread=OTHER"))
        self.assertFalse(scoped_metrica_witness(EXIT,foreign)[
            "host0_current_apk_all_mode0_hooks_registered"])
        revoked=events+log(431,"event=AUDIO_NATIVE_RENDERER_HOOK;origin=NATIVE_PERIOD_FACTORY;error=NO_HOOK;thread=MAIN")
        result=scoped_metrica_witness(EXIT,revoked)
        self.assertFalse(result["host0_current_apk_all_mode0_hooks_registered"])
        self.assertEqual(result["host0_current_apk_mode0_native_registration"][
            "NATIVE_PERIOD_FACTORY"],"NO_HOOK")
        # A long prior SDK startup trace may exhaust the old generic
        # 250-event list, but must NOT hide actual late native registration.
        noise=log(431,"event=PUSH_INIT;origin=PUSH_LEGACY;error=ENTER;thread=MAIN")*300
        self.assertTrue(scoped_metrica_witness(EXIT,noise+events)[
            "host0_current_apk_all_mode0_hooks_registered"])

    def test_own_main_exact_events_return_enums_and_redact(self):
        value=(
            log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")
            +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_OTHER;thread=OTHER")
            +log(431,"event=METRICA_EXCEPTION;origin=MUSIC_APP;error=EXC_AUTH;thread=OTHER")
            +log(432,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SIGNATURE;thread=OTHER")
            +"secret access_token=PRIVATESECRET\n")
        result=scoped_metrica_witness(EXIT,value)
        self.assertTrue(result["read_only_witness_arm_marker_seen"])
        self.assertTrue(result["read_only_metrica_exception_marker_seen"])
        self.assertEqual(result["metrica_exception_event_count_bounded"],2)
        self.assertEqual(result["metrica_exception_message_categories"],["EXC_AUTH","EXC_OTHER"])
        for secret in ("PRIVATESECRET","432","431","access_token"):
            self.assertNotIn(secret,str(result))

    def test_bounded_context_identity_and_metrica_before_uncaught(self):
        events=(
            log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")
            +log(431,"event=APP_CONTEXT;origin=CLONE;error=APPINFO_CLONE;thread=MAIN")
            +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
            +log(431,"event=UNCAUGHT;origin=VENDOR;error=ILLEGAL_STATE;thread=OTHER")
            +log(433,"event=APP_CONTEXT;origin=ORIGINAL;error=APPINFO_ORIGINAL;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["read_only_attach_context_identity_categories"],["CLONE"])
        self.assertEqual(x["read_only_attach_appinfo_identity_categories"],["APPINFO_CLONE"])
        self.assertTrue(x["metrica_exception_precedes_uncaught"])
        self.assertTrue(x["uncaught_illegal_state_observed"])
        self.assertEqual(x["metrica_exception_message_categories"],["EXC_SDK_INIT"])
        self.assertNotIn("433",str(x))

    def test_push_origin_and_order_bounded_privacy(self):
        sample=(
            log(431,"event=APP_LIFECYCLE;origin=APPLICATION;error=ENTER;thread=MAIN")
            +log(431,"event=MODULES_IS_ACTIVATED;origin=METRICA_MODERN;error=FALSE;thread=OTHER")
            +log(431,"event=METRICA_ACTIVATE;origin=METRICA_MODERN;error=RETURN;thread=MAIN")
            +log(431,"event=METRICA_PUSH_THROW_CLASS;origin=METRICA_SDK;error=PUSH_IMPL;thread=OTHER")
            +log(431,"event=METRICA_PUSH_THROW_METHOD;origin=METRICA_SDK;error=PUSH_METHOD_OBFUSCATED_A;thread=OTHER")
            +log(432,"event=METRICA_PUSH_THROW_CLASS;origin=METRICA_SDK;error=PUSH_CORE;thread=OTHER")
            +log(431,"event=METRICA_PUSH_THROW_CLASS;origin=METRICA_SDK;error=private_api;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(got["push_throw_subpackage_categories"],["PUSH_IMPL"])
        self.assertEqual(got["push_throw_method_categories"],["PUSH_METHOD_OBFUSCATED_A"])
        self.assertEqual([x[0] for x in got["activation_push_order_bounded"]],
                         ["APP_LIFECYCLE","MODULES_IS_ACTIVATED",
                          "METRICA_ACTIVATE","METRICA_PUSH_THROW_CLASS",
                          "METRICA_PUSH_THROW_METHOD"])
        self.assertNotIn("private_api",str(got))
        self.assertNotIn("432",str(got))

    def test_ephemeral_private_push_bool_results_are_bounded_readonly(self):
        rows=(
            log(431,"event=PUSH_HELPER_HOOK;origin=PUSH_HELPER;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_HELPER_BOOL;origin=PUSH_HELPER;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_HELPER_BOOL;origin=PUSH_HELPER;error=FALSE;thread=OTHER")
            +log(431,"event=PUSH_HELPER_BOOL;origin=PUSH_HELPER;error=TRUE;thread=OTHER")
            +log(999,"event=PUSH_HELPER_BOOL;origin=PUSH_HELPER;error=TRUE;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,rows)
        self.assertTrue(result["private_push_helper_bool_hook_registered"])
        self.assertEqual(result["private_push_helper_bool_call_states"],
                         {"ENTER":1,"TRUE":1,"FALSE":1,"THROW":0})
        self.assertFalse(result["private_push_target_names_disclosed"])
        self.assertNotIn("999",str(result))


    def test_private_exact_push_guard_and_crash_enums_only(self):
        rows=(
            log(431,"event=PUSH_GUARD_HOOK;origin=PUSH_GUARD;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_FATAL_HOOK;origin=PUSH_FATAL;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_GUARD_VALUE;origin=PUSH_GUARD;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_GUARD_INPUT;origin=PUSH_GUARD;error=EMPTY;thread=OTHER")
            +log(431,"event=PUSH_GUARD_VALUE;origin=PUSH_GUARD;error=FALSE;thread=OTHER")
            +log(431,"event=PUSH_FATAL_CALL;origin=PUSH_FATAL;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_FATAL_CALL;origin=PUSH_FATAL;error=DIRECT_METRICA;thread=OTHER")
            +log(432,"event=PUSH_GUARD_VALUE;origin=PUSH_GUARD;error=TRUE;thread=OTHER")
            +log(431,"event=PUSH_GUARD_VALUE;origin=private.sdk;error=FALSE;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,rows)
        self.assertTrue(result["private_push_guard_hook_registered"])
        self.assertEqual(result["private_push_guard_result_states"]["FALSE"],1)
        self.assertEqual(result["private_push_guard_input_states"]["EMPTY"],1)
        self.assertTrue(result["private_push_fatal_hook_registered"])
        self.assertEqual(result["private_push_fatal_result_states"]["DIRECT_METRICA"],1)
        self.assertNotIn("private.sdk",str(result))
        self.assertNotIn("432",str(result))






    def test_metrica_service_routing_owner_enums_no_intent_data(self):
        sample=(
            log(431,"event=METRICA_SERVICE_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_SERVICE_CALL;origin=STOCK_TARGET;error=ENTER;thread=OTHER")
            +log(431,"event=METRICA_SERVICE_CALL;origin=STOCK_TARGET;error=FALSE_RESULT;thread=OTHER")
            +log(431,"event=METRICA_SERVICE_CALL;origin=CLONE_TARGET;error=ENTER;thread=MAIN")
            +log(431,"event=METRICA_SERVICE_CALL;origin=CLONE_TARGET;error=SUCCESS_RESULT;thread=MAIN")
            +log(432,"event=METRICA_SERVICE_CALL;origin=STOCK_TARGET;error=THROW;thread=OTHER")
            +log(431,"event=METRICA_SERVICE_CALL;origin=PRIVATE_INTENT;error=THROW;thread=OTHER"))
        report=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(report["service_hook_registered"])
        self.assertEqual(report["service_sdk_target_states"]["STOCK_TARGET"]["FALSE_RESULT"],1)
        self.assertEqual(report["service_sdk_target_states"]["STOCK_TARGET"]["THROW"],0)
        self.assertEqual(report["service_sdk_target_states"]["CLONE_TARGET"]["SUCCESS_RESULT"],1)
        self.assertNotIn("PRIVATE_INTENT",str(report))
        self.assertNotIn("432",str(report))

    def test_provider_authority_metadata_and_sdk_query_are_bounded_enums(self):
        sample=(
            log(431,"event=METRICA_PROVIDER_RESOLVE;origin=STOCK_AUTH;error=STOCK_OWNER;thread=MAIN")
            +log(431,"event=METRICA_PROVIDER_RESOLVE;origin=CLONE_AUTH;error=CLONE_OWNER;thread=MAIN")
            +log(431,"event=METRICA_PROVIDER_QUERY_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_PROVIDER_QUERY;origin=STOCK_AUTH;error=ENTER;thread=OTHER")
            +log(431,"event=METRICA_PROVIDER_QUERY;origin=STOCK_AUTH;error=NULL_RESULT;thread=OTHER")
            +log(999,"event=METRICA_PROVIDER_QUERY;origin=STOCK_AUTH;error=THROW;thread=OTHER")
            +log(431,"event=METRICA_PROVIDER_QUERY;origin=PRIVATE_DATA;error=NONNULL_RESULT;thread=OTHER"))
        report=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(report["provider_metadata_owners"],
                         {"STOCK_AUTH":["STOCK_OWNER"],"CLONE_AUTH":["CLONE_OWNER"]})
        self.assertTrue(report["provider_query_hook_registered"])
        self.assertEqual(report["provider_query_sdk_states"]["STOCK_AUTH"]["ENTER"],1)
        self.assertEqual(report["provider_query_sdk_states"]["STOCK_AUTH"]["NULL_RESULT"],1)
        self.assertEqual(report["provider_query_sdk_states"]["STOCK_AUTH"]["THROW"],0)
        self.assertNotIn("PRIVATE_DATA",str(report))
        self.assertNotIn("999",str(report))

    def test_all_exact_fatal_guard_boolean_cases_and_pid_privacy(self):
        sample=(
            log(431,"event=PUSH_ALL_FATAL_GUARD_HOOK;origin=PUSH_GUARD;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=CASE_0;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=CASE_0;error=FALSE;thread=OTHER")
            +log(431,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=CASE_1;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=CASE_1;error=TRUE;thread=OTHER")
            +log(999,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=CASE_1;error=THROW;thread=OTHER")
            +log(431,"event=PUSH_ALL_FATAL_GUARD_VALUE;origin=PRIVATE_CLASS;error=FALSE;thread=OTHER"))
        report=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(report["private_all_exact_guard_hook_registered"])
        self.assertEqual(report["private_all_exact_guard_case_states"]["CASE_0"]["FALSE"],1)
        self.assertEqual(report["private_all_exact_guard_case_states"]["CASE_1"]["TRUE"],1)
        self.assertEqual(report["private_all_exact_guard_case_states"]["CASE_1"]["THROW"],0)
        self.assertNotIn("PRIVATE_CLASS",str(report))
        self.assertNotIn("999",str(report))

    def test_near_fatal_boolean_guard_is_pid_scoped_no_argv(self):
        sample=(
            log(431,"event=PUSH_INIT;origin=PUSH_LEGACY;error=ENTER;thread=MAIN")
            +log(431,"event=PUSH_NEAR_GUARD_HOOK;origin=PUSH_NEAR_GUARD;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_NEAR_GUARD_VALUE;origin=PUSH_NEAR_GUARD;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_NEAR_GUARD_VALUE;origin=PUSH_NEAR_GUARD;error=FALSE;thread=OTHER")
            +log(431,"event=METRICA_PUSH_THROW_CLASS;origin=METRICA_SDK;error=PUSH_IMPL;thread=OTHER")
            +log(999,"event=PUSH_NEAR_GUARD_VALUE;origin=PUSH_NEAR_GUARD;error=TRUE;thread=OTHER")
            +log(431,"event=PUSH_NEAR_GUARD_VALUE;origin=SECRET;error=TRUE;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(result["private_push_near_fatal_guard_hook_registered"])
        self.assertEqual(result["private_push_near_fatal_guard_states"]["FALSE"],1)
        self.assertEqual(result["private_push_near_fatal_guard_states"]["TRUE"],0)
        self.assertIn(("PUSH_NEAR_GUARD_VALUE","PUSH_NEAR_GUARD","FALSE"),
                      result["activation_push_order_bounded"])
        self.assertNotIn("999",str(result))
        self.assertNotIn("SECRET",str(result))

    def test_actual_legacy_push_init_is_observed_without_any_mutation(self):
        rows=(
            log(431,"event=PUSH_INIT_HOOK;origin=PUSH_LEGACY;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_INIT;origin=PUSH_LEGACY;error=ENTER;thread=MAIN")
            +log(431,"event=PUSH_INIT;origin=PUSH_LEGACY;error=RETURN;thread=MAIN")
            +log(431,"event=METRICA_PUSH_THROW_CLASS;origin=METRICA_SDK;error=PUSH_IMPL;thread=OTHER")
            +log(999,"event=PUSH_INIT;origin=PUSH_LEGACY;error=THROW;thread=MAIN"))
        result=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(result["push_init_hook"]["PUSH_LEGACY"],["REGISTERED"])
        self.assertEqual(result["push_init_callbacks"]["PUSH_LEGACY"],
                         {"ENTER":1,"RETURN":1,"THROW":0})
        self.assertEqual([x[0] for x in result["activation_push_order_bounded"]],
                         ["PUSH_INIT","PUSH_INIT","METRICA_PUSH_THROW_CLASS"])
        self.assertNotIn("999",str(result))

    def test_push_sdk_modules_predicate_and_activation_are_readonly(self):
        sample=(
            log(431,"event=MODULES_HOOK;origin=METRICA_MODERN;error=REGISTERED;thread=MAIN")
            +log(431,"event=MODULES_IS_ACTIVATED;origin=METRICA_MODERN;error=FALSE;thread=OTHER")
            +log(431,"event=MODULES_IS_ACTIVATED;origin=METRICA_MODERN;error=TRUE;thread=OTHER")
            +log(431,"event=PUSH_ACTIVATE_HOOK;origin=PUSH_MODERN;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_ACTIVATE;origin=PUSH_MODERN;error=ENTER;thread=MAIN")
            +log(431,"event=PUSH_ACTIVATE;origin=PUSH_MODERN;error=THROW;thread=MAIN")
            +log(999,"event=MODULES_IS_ACTIVATED;origin=METRICA_LEGACY;error=TRUE;thread=OTHER")
            +log(431,"event=PUSH_ACTIVATE;origin=BAD_EXTERNAL_TOKEN;error=THROW;thread=MAIN"))
        got=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(got["modules_activation_predicate_checks"]["METRICA_MODERN"],
                         {"TRUE":1,"FALSE":1,"THROW":0})
        self.assertEqual(got["modules_activation_predicate_checks"]["METRICA_LEGACY"],
                         {"TRUE":0,"FALSE":0,"THROW":0})
        self.assertEqual(got["push_activation_callbacks"]["PUSH_MODERN"],
                         {"ENTER":1,"RETURN":0,"THROW":1})
        self.assertEqual(got["push_activation_hook"]["PUSH_MODERN"],["REGISTERED"])
        self.assertNotIn("BAD_EXTERNAL_TOKEN",str(got))

    def test_metrica_sdk_component_families_only_bounded_enums(self):
        sample=(
            log(431,"event=METRICA_THROW_SITE;origin=METRICA_SDK;error=SDK_COMMON_API;thread=OTHER")
            +log(431,"event=FATAL_THROW_SITE;origin=RUNTIME_KILL_HANDLER;error=SDK_PUSH;thread=OTHER")
            +log(432,"event=FATAL_THROW_SITE;origin=RUNTIME_KILL_HANDLER;error=SDK_IDENTIFIERS;thread=OTHER"))
        out=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(out["sdk_exception_throw_sites"],["SDK_COMMON_API"])
        self.assertEqual(out["exact_fatal_sdk_throw_sites"],["SDK_PUSH"])

    def test_legacy_namespace_subfamily_public_api_presence_and_message_hint(self):
        sample=(
            log(431,"event=FATAL_THROW_SITE;origin=RUNTIME_KILL_HANDLER;error=SDK_LEGACY_IMPL;thread=OTHER")
            +log(431,"event=FATAL_THROW_HINT;origin=RUNTIME_KILL_HANDLER;error=HINT_LEGACY_API;thread=OTHER")
            +log(431,"event=SDK_CLASS;origin=METRICA_MODERN;error=CLASS_PRESENT;thread=MAIN")
            +log(431,"event=SDK_CLASS;origin=METRICA_LEGACY;error=CLASS_MISSING;thread=MAIN")
            +log(431,"event=SDK_ACTIVATE_SIGNATURE;origin=METRICA_MODERN;error=ACTIVATE_PRESENT;thread=MAIN")
            +log(432,"event=SDK_CLASS;origin=METRICA_LEGACY;error=CLASS_PRESENT;thread=MAIN")
            +log(431,"event=FATAL_THROW_HINT;origin=RUNTIME_KILL_HANDLER;error=API_KEY_PRIVATE;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(x["exact_fatal_sdk_throw_sites"],["SDK_LEGACY_IMPL"])
        self.assertEqual(x["fatal_sdk_init_message_hints"],["HINT_LEGACY_API"])
        self.assertEqual(x["sdk_public_class_probe"]["METRICA_LEGACY"],["CLASS_MISSING"])
        self.assertEqual(x["sdk_public_class_probe"]["METRICA_MODERN"],["CLASS_PRESENT"])
        self.assertEqual(x["sdk_activate_method_probe"]["METRICA_MODERN"],["ACTIVATE_PRESENT"])
        self.assertNotIn("PRIVATE",str(x))

    def test_exact_sdk_throw_site_exec_loader_and_pid_privacy(self):
        sample=(
            log(431,"event=METRICA_THROW_SITE;origin=METRICA_SDK;error=SDK_LEGACY;thread=OTHER")
            +log(431,"event=METRICA_THROW_EXEC;origin=METRICA_SDK;error=EXEC_COROUTINE;thread=OTHER")
            +log(431,"event=METRICA_THROW_LOADER;origin=METRICA_SDK;error=LOADER_DIFFERENT;thread=OTHER")
            +log(431,"event=FATAL_THROW_SITE;origin=RUNTIME_KILL_HANDLER;error=SDK_LEGACY;thread=OTHER")
            +log(432,"event=FATAL_THROW_SITE;origin=RUNTIME_KILL_HANDLER;error=SDK_INTERNAL;thread=OTHER")
            +log(431,"event=METRICA_THROW_SITE;origin=METRICA_SDK;error=private.vendor.Class;thread=OTHER"))
        out=scoped_metrica_witness(EXIT,sample)
        self.assertEqual(out["sdk_exception_throw_sites"],["SDK_LEGACY"])
        self.assertEqual(out["sdk_exception_exec_contexts"],["EXEC_COROUTINE"])
        self.assertEqual(out["sdk_exception_thread_loader_categories"],["LOADER_DIFFERENT"])
        self.assertEqual(out["exact_fatal_sdk_throw_sites"],["SDK_LEGACY"])
        self.assertTrue(out["fatal_throw_site_observed"])
        for secret in ("private.vendor.Class","431","432"):
            self.assertNotIn(secret,str(out))

    def test_actual_reporter_calls_must_be_scoped_enum_only(self):
        events=(
            log(431,"event=REPORTER_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=REPORTER_CALL;origin=REPORTER_EVENT;error=ENTER;thread=OTHER")
            +log(431,"event=REPORTER_CALL;origin=REPORTER_EVENT;error=THROW;thread=OTHER")
            +log(432,"event=REPORTER_CALL;origin=REPORTER_FATAL;error=THROW;thread=OTHER")
            +log(431,"event=REPORTER_CALL;origin=SECRET_VENDOR;error=THROW;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,events)
        self.assertTrue(result["reporter_hook_registered"])
        self.assertEqual(result["reporter_throw_categories"],["REPORTER_EVENT"])
        self.assertEqual(result["reporter_calls_bounded"],2)
        self.assertNotIn("SECRET_VENDOR",str(result))
        self.assertNotIn("432",str(result))

    def test_readonly_metrica_internal_state_and_public_failure_categories(self):
        sample=(
            log(431,"event=METRICA_STATE_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_API_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_STATE;origin=STATE_MARK_FULL;error=ENTER;thread=MAIN")
            +log(431,"event=METRICA_STATE;origin=STATE_MARK_FULL;error=RETURN;thread=MAIN")
            +log(431,"event=METRICA_STATE;origin=STATE_CHECK_APP;error=FALSE;thread=OTHER")
            +log(431,"event=METRICA_API;origin=API_GET_REPORTER;error=ENTER;thread=OTHER")
            +log(431,"event=METRICA_API;origin=API_GET_REPORTER;error=THROW;thread=OTHER")
            +log(431,"event=METRICA_STATE;origin=STATE_KILL;error=RETURN;thread=OTHER")
            +log(777,"event=METRICA_STATE;origin=STATE_CHECK_APP;error=TRUE;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(x["sdk_internal_hook_registered"])
        self.assertTrue(x["sdk_public_hook_registered"])
        self.assertTrue(x["sdk_internal_mark_full_returned"])
        self.assertTrue(x["sdk_internal_kill_returned"])
        self.assertEqual(x["sdk_public_throw_categories"],["API_GET_REPORTER"])
        self.assertEqual(x["sdk_internal_state_timeline"][-1],("STATE_KILL","RETURN"))
        self.assertNotIn("777",str(x))

    def test_sdk_activation_order_loader_context_and_pid_sanitization(self):
        sample=(
            log(431,"event=APP_LIFECYCLE;origin=APPLICATION;error=ENTER;thread=MAIN")
            +log(431,"event=ACTIVATION_HOOK;origin=METRICA_SDK;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_CONTEXT;origin=METRICA_MODERN;error=CLONE;thread=MAIN")
            +log(431,"event=METRICA_LOADER;origin=METRICA_MODERN;error=LOADER_MATCH;thread=MAIN")
            +log(431,"event=METRICA_PHASE;origin=METRICA_MODERN;error=DURING_ONCREATE;thread=MAIN")
            +log(431,"event=METRICA_ACTIVATE;origin=METRICA_MODERN;error=ENTER;thread=MAIN")
            +log(431,"event=METRICA_ACTIVATE;origin=METRICA_MODERN;error=RETURN;thread=MAIN")
            +log(431,"event=APP_LIFECYCLE;origin=APPLICATION;error=RETURN;thread=MAIN")
            +log(888,"event=METRICA_ACTIVATE;origin=METRICA_LEGACY;error=THROW;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(result["metrica_activation_hook_registered"])
        self.assertEqual(result["metrica_activation_by_sdk"]["METRICA_MODERN"],
                         {"ENTER":1,"RETURN":1,"THROW":0})
        self.assertEqual(result["metrica_activation_by_sdk"]["METRICA_LEGACY"],
                         {"ENTER":0,"RETURN":0,"THROW":0})
        self.assertEqual(result["metrica_context_categories"],["CLONE"])
        self.assertEqual(result["metrica_loader_categories"],["LOADER_MATCH"])
        self.assertEqual(result["metrica_activation_phases"],["DURING_ONCREATE"])
        self.assertTrue(result["app_oncreate_enter_seen"])
        self.assertTrue(result["app_oncreate_return_seen"])
        self.assertNotIn("888",str(result))

    def test_exact_exception_object_observed_at_android_fatal_dispatch(self):
        events=(
            log(431,"event=FATAL_HOOK;origin=THREAD_DISPATCH;error=REGISTERED;thread=MAIN")
            +log(431,"event=FATAL_HOOK;origin=RUNTIME_KILL_HANDLER;error=REGISTERED;thread=MAIN")
            +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
            +log(431,"event=FATAL_DISPATCH;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
            +log(432,"event=FATAL_DISPATCH;origin=RUNTIME_KILL_HANDLER;error=NOT_METRICA;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["fatal_throwable_link_verdict"],"DIRECT_IDENTITY")
        self.assertTrue(x["fatal_throwable_metrica_direct_identity_seen"])
        self.assertFalse(x["fatal_throwable_metrica_cause_identity_seen"])
        self.assertEqual(x["fatal_dispatch_paths"],["RUNTIME_KILL_HANDLER"])
        self.assertEqual(x["fatal_dispatch_event_count_bounded"],1)
        self.assertEqual(x["fatal_handler_hook_registration"],
                         ["RUNTIME_KILL_HANDLER","THREAD_DISPATCH"])
        self.assertNotIn("432",str(x))

    def test_fatal_sdk_detail_only_whitelisted_error_category(self):
        events=(
            log(431,"event=METRICA_DETAIL;origin=METRICA_SDK;error=DETAIL_NOT_INITIALIZED;thread=OTHER")
            +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
            +log(431,"event=FATAL_DISPATCH;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
            +log(431,"event=FATAL_DETAIL;origin=RUNTIME_KILL_HANDLER;error=DETAIL_NOT_INITIALIZED;thread=OTHER")
            +log(433,"event=FATAL_DETAIL;origin=RUNTIME_KILL_HANDLER;error=DETAIL_API_KEY;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["fatal_throwable_link_verdict"],"DIRECT_IDENTITY")
        self.assertEqual(x["bounded_fatal_metrica_detail_categories"],["DETAIL_NOT_INITIALIZED"])
        self.assertEqual(x["bounded_metrica_constructor_detail_categories"],["DETAIL_NOT_INITIALIZED"])
        self.assertTrue(x["fatal_metrica_detail_observed"])
        self.assertNotIn("433",str(x))

    def test_only_direct_metrica_crash_suppression_is_counted(self):
        events=(
            log(431,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
            +log(432,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
            +log(431,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_LOG_HANDLER;error=UNRELATED;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,events)
        self.assertTrue(result["lab_only_metrica_fatal_suppression_observed"])
        self.assertEqual(result["lab_only_metrica_fatal_suppression_count_bounded"],1)

    def test_live_stable_main_events_without_any_exit_record(self):
        logcat=(log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")
                +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
                +log(431,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
                +log(432,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER"))
        result=scoped_metrica_witness("",logcat,stable_live_main_pid="431")
        self.assertTrue(result["stable_live_main_pid_admitted_without_disclosure"])
        self.assertTrue(result["read_only_witness_arm_marker_seen"])
        self.assertTrue(result["lab_only_metrica_fatal_suppression_observed"])
        self.assertEqual(result["lab_only_metrica_fatal_suppression_count_bounded"],1)
        self.assertNotIn("431",str(result))
        self.assertNotIn("432",str(result))

    def test_malformed_live_pid_never_joins_witness_scope(self):
        text=log(431,"event=LAB_METRICA_FAILOPEN;origin=RUNTIME_KILL_HANDLER;error=DIRECT_METRICA;thread=OTHER")
        for invalid in ("431 432","0","-1","abc","000431","123456789012345"):
            out=scoped_metrica_witness("",text,stable_live_main_pid=invalid)
            self.assertFalse(out["stable_live_main_pid_admitted_without_disclosure"])
            self.assertFalse(out["lab_only_metrica_fatal_suppression_observed"])

    def test_arbitrary_sensitive_fatal_message_category_is_rejected(self):
        events=(log(431,"event=FATAL_DETAIL;origin=RUNTIME_KILL_HANDLER;error=API_KEY_SECRET;thread=OTHER")
                +log(431,"event=FATAL_DETAIL;origin=RUNTIME_KILL_HANDLER;error=DETAIL_CONFIG;thread=OTHER path=/private"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertFalse(x["fatal_metrica_detail_observed"])
        self.assertEqual(x["bounded_fatal_metrica_detail_categories"],[])

    def test_exact_cause_not_constructor_time_nearby(self):
        events=(
            log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
            +log(431,"event=FATAL_DISPATCH;origin=THREAD_GROUP;error=CAUSE_METRICA;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["fatal_throwable_link_verdict"],"CAUSE_IDENTITY")
        self.assertTrue(x["fatal_throwable_metrica_cause_identity_seen"])

    def test_no_equality_claim_when_no_dispatch_hook_fires(self):
        events=(
            log(431,"event=FATAL_HOOK;origin=THREAD_DISPATCH;error=NO_HOOK;thread=MAIN")
            +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["fatal_throwable_link_verdict"],"FATAL_DISPATCH_NOT_OBSERVED")
        self.assertFalse(x["fatal_dispatch_observed"])
        self.assertEqual(x["fatal_handler_hook_missing"],["THREAD_DISPATCH"])

    def test_not_matched_is_inconclusive_not_exonerating(self):
        events=(
            log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_SDK_INIT;thread=OTHER")
            +log(431,"event=FATAL_DISPATCH;origin=THREAD_GROUP;error=NOT_METRICA;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,events)
        self.assertEqual(x["fatal_throwable_link_verdict"],
                         "FATAL_SEEN_NO_CONSTRUCTOR_IDENTITY")
        self.assertFalse(x["fatal_throwable_metrica_direct_identity_seen"])
        self.assertFalse(x["fatal_throwable_metrica_cause_identity_seen"])

    def test_exact_push_object_state_only_bounded_enums(self):
        events=(
            log(431,"event=PUSH_FATAL_OBJECT_HOOK;origin=PUSH_ARG;error=REGISTERED;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT;origin=ARG_ENTER;error=OBJECT_NULL_DEPENDENCY;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT;origin=RECEIVER_ENTER;error=OBJECT_ALL_REFERENCES_SET;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT_LOADER;origin=PUSH_ARG;error=LOADER_MATCH;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT_OUTCOME;origin=PUSH_ARG;error=DIRECT_METRICA;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT;origin=ARG_THROW;error=OBJECT_NULL_DEPENDENCY;thread=OTHER")
            +log(431,"event=PUSH_FATAL_OBJECT;origin=ARG_THROW;error=secret_field_value;thread=OTHER")
            +log(432,"event=PUSH_FATAL_OBJECT;origin=ARG_THROW;error=OBJECT_ALL_REFERENCES_SET;thread=OTHER")
        )
        got=scoped_metrica_witness(EXIT,events)
        self.assertTrue(got["exact_push_object_hook_registered"])
        self.assertEqual(got["exact_push_object_state_timeline"],[
            ("ARG_ENTER","OBJECT_NULL_DEPENDENCY"),
            ("RECEIVER_ENTER","OBJECT_ALL_REFERENCES_SET"),
            ("ARG_THROW","OBJECT_NULL_DEPENDENCY")])
        self.assertEqual(got["exact_push_object_loader_categories"],["LOADER_MATCH"])
        self.assertEqual(got["exact_push_object_outcome_timeline"],["DIRECT_METRICA"])
        self.assertFalse(got["exact_push_object_raw_fields_or_values_disclosed"])
        self.assertNotIn("secret_field_value",str(got))

    def test_exact_fatal_direct_receiver_field_read_is_enum_only(self):
        events=(
            log(431,"event=PUSH_FATAL_READ_FIELD_ENTER;origin=CASE_0;error=FIELD_NULL;thread=OTHER")
            +log(431,"event=PUSH_FATAL_READ_FIELD_THROW;origin=CASE_0;error=FIELD_SET;thread=OTHER")
            +log(432,"event=PUSH_FATAL_READ_FIELD_THROW;origin=CASE_0;error=FIELD_NULL;thread=OTHER")
            +log(431,"event=PUSH_FATAL_READ_FIELD_THROW;origin=CASE_0;error=private_field;thread=OTHER"))
        out=scoped_metrica_witness(EXIT,events)
        self.assertEqual(out["exact_push_direct_receiver_field_states"],[
            ("PUSH_FATAL_READ_FIELD_ENTER","CASE_0","FIELD_NULL"),
            ("PUSH_FATAL_READ_FIELD_THROW","CASE_0","FIELD_SET")])
        self.assertNotIn("private_field",str(out))

    def test_exact_push_guard_correlation_is_scoped_and_private(self):
        events=(
            log(431,"event=PUSH_FATAL_GUARD_THROW;origin=PUSH_ARG;error=GUARD_TRUE_ONLY;thread=OTHER")
            +log(431,"event=PUSH_FATAL_GUARD_RETURN;origin=PUSH_ARG;error=GUARD_NOT_IN_CALL;thread=OTHER")
            +log(432,"event=PUSH_FATAL_GUARD_THROW;origin=PUSH_ARG;error=GUARD_FALSE_ONLY;thread=OTHER")
            +log(431,"event=PUSH_FATAL_GUARD_THROW;origin=PUSH_ARG;error=VENDOR_PRIVATE;thread=OTHER")
        )
        result=scoped_metrica_witness(EXIT,events)
        self.assertEqual(result["exact_push_same_call_guard_states"],[
            ("PUSH_FATAL_GUARD_THROW","GUARD_TRUE_ONLY"),
            ("PUSH_FATAL_GUARD_RETURN","GUARD_NOT_IN_CALL")])
        self.assertNotIn("VENDOR_PRIVATE",str(result))

    def test_exact_push_constructor_phase_is_identity_only_and_main_scoped(self):
        events=(
            log(431,"event=PUSH_FATAL_CONSTRUCTOR_ORDER;origin=PUSH_ARG;error=CTOR_AFTER_TRUE;thread=OTHER")
            +log(431,"event=PUSH_FATAL_CONSTRUCTOR_ORDER;origin=PUSH_ARG;error=CTOR_OTHER_IDENTITY;thread=OTHER")
            +log(432,"event=PUSH_FATAL_CONSTRUCTOR_ORDER;origin=PUSH_ARG;error=CTOR_BEFORE_TRUE;thread=OTHER")
            +log(431,"event=PUSH_FATAL_CONSTRUCTOR_ORDER;origin=PUSH_ARG;error=secret_private_throw;thread=OTHER")
        )
        result=scoped_metrica_witness(EXIT,events)
        self.assertEqual(result["exact_push_same_call_constructor_order"],
                         ["CTOR_AFTER_TRUE","CTOR_OTHER_IDENTITY"])
        self.assertNotIn("secret_private_throw",str(result))

    def test_exact_post_true_push_service_witness_only_finite_main_events(self):
        rows=(
            log(431,"event=PUSH_SERVICE_HOOK;origin=PUSH_SERVICE;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_SERVICE_PHASE;origin=PUSH_SERVICE;error=AFTER_TRUE;thread=OTHER")
            +log(431,"event=PUSH_SERVICE_CALL;origin=PUSH_SERVICE;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_SERVICE_CALL;origin=PUSH_SERVICE;error=THROW;thread=OTHER")
            +log(431,"event=PUSH_SERVICE_ERROR;origin=PUSH_SERVICE;error=ILLEGAL_STATE;thread=OTHER")
            +log(432,"event=PUSH_SERVICE_CALL;origin=PUSH_SERVICE;error=RETURN;thread=OTHER")
            +log(431,"event=PUSH_SERVICE_ERROR;origin=PUSH_SERVICE;error=PRIVATE_THROWABLE_NAME;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,rows)
        self.assertTrue(result["exact_post_true_push_service_hook_registered"])
        self.assertEqual(result["exact_post_true_push_service_states"],
                         {"ENTER":1,"RETURN":0,"THROW":1})
        self.assertEqual(result["exact_post_true_push_service_phase"],["AFTER_TRUE"])
        self.assertEqual(result["exact_post_true_push_service_error"],["ILLEGAL_STATE"])
        self.assertNotIn("PRIVATE_THROWABLE_NAME",str(result))
        self.assertNotIn("432",str(result))

    def test_exact_pushservice_events_survive_existing_250_legacy_cap(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=OTHER")*260
        suffix=(log(431,"event=PUSH_SERVICE_HOOK;origin=PUSH_SERVICE;error=REGISTERED;thread=OTHER")
                +log(431,"event=PUSH_SERVICE_PHASE;origin=PUSH_SERVICE;error=AFTER_TRUE;thread=OTHER")
                +log(431,"event=PUSH_SERVICE_CALL;origin=PUSH_SERVICE;error=RETURN;thread=OTHER"))
        result=scoped_metrica_witness(EXIT,prefix+suffix)
        self.assertTrue(result["exact_post_true_push_service_hook_registered"])
        self.assertEqual(result["exact_post_true_push_service_states"]["RETURN"],1)
        self.assertEqual(result["exact_post_true_push_service_phase"],["AFTER_TRUE"])
        self.assertEqual(result["all_witness_events_bounded"],250)

    def test_exact_provider_return_throw_and_main_pid(self):
        sample=(
            log(431,"event=PUSH_PROVIDER_HOOK;origin=PUSH_PROVIDER;error=REGISTERED;thread=MAIN")
            +log(431,"event=PUSH_PROVIDER_PHASE;origin=PUSH_PROVIDER;error=AFTER_TRUE;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=THROW;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_ERROR;origin=PUSH_PROVIDER;error=ILLEGAL_STATE;thread=OTHER")
            +log(432,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=RETURN;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_ERROR;origin=PUSH_PROVIDER;error=SECRET;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,sample)
        self.assertTrue(got["exact_post_true_push_provider_hook_registered"])
        self.assertEqual(got["exact_post_true_push_provider_states"],
                         {"ENTER":1,"RETURN":0,"THROW":1})
        self.assertEqual(got["exact_post_true_push_provider_phase"],["AFTER_TRUE"])
        self.assertEqual(got["exact_post_true_push_provider_error"],["ILLEGAL_STATE"])
        self.assertNotIn("SECRET",str(got))
        self.assertNotIn("432",str(got))

    def test_provider_events_survive_legacy_cap(self):
        old=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=OTHER")*260
        nxt=(log(431,"event=PUSH_PROVIDER_HOOK;origin=PUSH_PROVIDER;error=REGISTERED;thread=OTHER")
             +log(431,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=RETURN;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,old+nxt)
        self.assertTrue(got["exact_post_true_push_provider_hook_registered"])
        self.assertEqual(got["exact_post_true_push_provider_states"]["RETURN"],1)
        self.assertEqual(got["all_witness_events_bounded"],250)

    def test_provider_failure_reason_categorized_only_and_correlated(self):
        rows=(
            log(431,"event=PUSH_PROVIDER_REASON;origin=PUSH_PROVIDER;error=PROVIDER_CUSTOM_META_PAIR;thread=OTHER")
            +log(431,"event=PUSH_FATAL_PROVIDER_LINK;origin=PUSH_ARG;error=SAME_CALL_PROVIDER_THROW;thread=OTHER")
            +log(432,"event=PUSH_PROVIDER_REASON;origin=PUSH_PROVIDER;error=PROVIDER_REASON_OTHER;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_REASON;origin=PUSH_PROVIDER;error=TOKEN_123;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(got["exact_post_true_push_provider_reason"],["PROVIDER_CUSTOM_META_PAIR"])
        self.assertEqual(got["exact_post_true_push_provider_same_fatal_call"],
                         ["SAME_CALL_PROVIDER_THROW"])
        self.assertNotIn("TOKEN_123",str(got))

    def test_exact_provider_config_presence_finite_owned_pid_only(self):
        events=(
            log(431,"event=PUSH_PROVIDER_REASON;origin=PUSH_PROVIDER;error=PROVIDER_NO_VALID_CONTROLLER;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_CUSTOM;origin=PUSH_PROVIDER;error=PAIR_NONE;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_DEFAULT;origin=PUSH_PROVIDER;error=PAIR_SENDER_ONLY;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_RESOURCE;origin=PUSH_PROVIDER;error=PAIR_BOTH;thread=OTHER")
            +log(432,"event=PUSH_PROVIDER_CONFIG_CUSTOM;origin=PUSH_PROVIDER;error=PAIR_BOTH;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_RESOURCE;origin=PUSH_PROVIDER;error=SECRET_SENDER;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,events)
        self.assertEqual(got["exact_post_true_push_provider_reason"],
                         ["PROVIDER_NO_VALID_CONTROLLER"])
        self.assertEqual(got["exact_post_true_provider_config_presence"],
            {"CUSTOM_META":["PAIR_NONE"],"DEFAULT_META":["PAIR_SENDER_ONLY"],
             "GOOGLE_RESOURCE":["PAIR_BOTH"]})
        self.assertNotIn("SECRET_SENDER",str(got))
        self.assertNotIn("432",str(got))

    def test_firebase_namespace_resource_probe_only_enums(self):
        rows=(log(431,"event=PUSH_PROVIDER_CONFIG_CLONE_ID;origin=PUSH_PROVIDER;error=PAIR_NONE;thread=OTHER")
              +log(431,"event=PUSH_PROVIDER_CONFIG_STOCK_ID;origin=PUSH_PROVIDER;error=PAIR_BOTH;thread=OTHER")
              +log(431,"event=PUSH_PROVIDER_CONFIG_STOCK_VALUE;origin=PUSH_PROVIDER;error=PAIR_BOTH;thread=OTHER")
              +log(432,"event=PUSH_PROVIDER_CONFIG_STOCK_VALUE;origin=PUSH_PROVIDER;error=PAIR_UNKNOWN;thread=OTHER")
              +log(431,"event=PUSH_PROVIDER_CONFIG_STOCK_VALUE;origin=PUSH_PROVIDER;error=SECRET_VALUE;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,rows)["exact_post_true_provider_namespace_lookup"]
        self.assertEqual(got["CLONE_RESOURCE_ID"],["PAIR_NONE"])
        self.assertEqual(got["PUBLISHER_NAMESPACE_ID"],["PAIR_BOTH"])
        self.assertEqual(got["PUBLISHER_NAMESPACE_VALUE"],["PAIR_BOTH"])
        self.assertNotIn("SECRET_VALUE",str(got))


    def test_loadedapk_runtime_resource_route_is_pid_owned_and_enum_only(self):
        rows=(
            log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=INNER_CACHE;thread=OTHER")
            +log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=OUTER_OWN;thread=MAIN")
            +log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=OTHER_PATH;thread=OTHER")
            +log(432,"event=LOADEDAPK_RESDIR;origin=CLONE;error=INNER_CACHE;thread=OTHER")
            +log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=/private/cache.apk;thread=OTHER")
            +log(431,"event=LOADEDAPK_RESDIR;origin=ORIGINAL;error=INNER_CACHE;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(got["read_only_loadedapk_runtime_resource_route_categories"],
                         ["INNER_CACHE","OUTER_OWN","OTHER_PATH"])
        self.assertNotIn("432",str(got))
        self.assertNotIn("private/cache",str(got))

    def test_own_resource_trial_event_is_bounded_clone_only_and_redacted(self):
        rows=(
            log(431,"event=OWN_RES_ROUTE;origin=CLONE;error=HOOKED;thread=MAIN")
            +log(431,"event=OWN_RES_ROUTE;origin=CLONE;error=APPLIED;thread=MAIN")
            +log(431,"event=OWN_RES_ROUTE;origin=CLONE;error=GUARD_REJECTED;thread=MAIN")
            +log(432,"event=OWN_RES_ROUTE;origin=CLONE;error=APPLIED;thread=MAIN")
            +log(431,"event=OWN_RES_ROUTE;origin=ORIGINAL;error=APPLIED;thread=MAIN")
            +log(431,"event=OWN_RES_ROUTE;origin=CLONE;error=/raw/path;thread=MAIN"))
        x=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(x["own_resource_path_trial_bounded_events"],
                         ["HOOKED","APPLIED","GUARD_REJECTED"])
        self.assertNotIn("/raw/path",str(x))
        self.assertNotIn("432",str(x))

    def test_loadedapk_route_survives_existing_250_event_limit(self):
        old=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=OTHER")*260
        extra=log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=INNER_CACHE;thread=OTHER")
        got=scoped_metrica_witness(EXIT,old+extra)
        self.assertEqual(got["read_only_loadedapk_runtime_resource_route_categories"],["INNER_CACHE"])
        self.assertEqual(got["all_witness_events_bounded"],250)

    def test_successful_provider_resource_lookup_and_outer_route(self):
        rows=(
            log(431,"event=OWN_RES_ROUTE;origin=CLONE;error=APPLIED;thread=MAIN")
            +log(431,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=ENTER;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CALL;origin=PUSH_PROVIDER;error=RETURN;thread=OTHER")
            +log(431,"event=LOADEDAPK_RESDIR;origin=CLONE;error=OUTER_OWN;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_CLONE_ID;origin=PUSH_PROVIDER;error=PAIR_BOTH;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_STOCK_ID;origin=PUSH_PROVIDER;error=PAIR_NONE;thread=OTHER")
            +log(431,"event=PUSH_PROVIDER_CONFIG_STOCK_VALUE;origin=PUSH_PROVIDER;error=PAIR_NONE;thread=OTHER")
            +log(432,"event=LOADEDAPK_RESDIR;origin=CLONE;error=INNER_CACHE;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(x["own_resource_path_trial_bounded_events"],["APPLIED"])
        self.assertEqual(x["read_only_loadedapk_runtime_resource_route_categories"],["OUTER_OWN"])
        self.assertEqual(x["exact_post_true_push_provider_states"],
                         {"ENTER":1,"RETURN":1,"THROW":0})
        self.assertEqual(x["exact_post_true_provider_namespace_lookup"],
                         {"CLONE_RESOURCE_ID":["PAIR_BOTH"],
                          "PUBLISHER_NAMESPACE_ID":["PAIR_NONE"],
                          "PUBLISHER_NAMESPACE_VALUE":["PAIR_NONE"]})

    def test_exact_2025_mediadatasource_readat_is_readonly_pid_scoped(self):
        lines=(
            log(431,"event=MEDIA_DS_HOOK;origin=MEDIA_DATA_SOURCE;error=TWO_REGISTERED;thread=MAIN")
            +log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER")
            +log(431,"event=MEDIA_DS_READ;origin=MEDIA_DATA_SOURCE;error=ENTER;thread=OTHER")
            +log(431,"event=MEDIA_DS_READ;origin=MEDIA_DATA_SOURCE;error=RETURN;thread=OTHER")
            +log(432,"event=MEDIA_DS_READ;origin=MEDIA_DATA_SOURCE;error=THROW;thread=OTHER")
            +log(431,"event=MEDIA_DS_READ;origin=MEDIA_DATA_SOURCE;error=/SECRET_PATH;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,lines)
        self.assertTrue(got["read_only_mediadatasource_two_hooks_registered"])
        self.assertEqual(got["read_only_mediadatasource_readat_states"],
                         {"ENTER":1,"RETURN":1,"THROW":0})
        self.assertEqual(got["read_only_mediadatasource_readat_candidate_labels"],
                         ["CANDIDATE_0"])
        self.assertTrue(got["read_only_mediadatasource_no_source_bytes_disclosed"])
        self.assertNotIn("SECRET_PATH",str(got))
        self.assertNotIn("432",str(got))

    def test_media_source_labels_only_main_and_privacy_no_raw_classes(self):
        records=(
            log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_1;thread=OTHER")
            +log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER")
            +log(433,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_1;thread=OTHER")
            +log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=Lvendor/class/path;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,records)
        self.assertEqual(got["read_only_mediadatasource_readat_candidate_labels"],
                         ["CANDIDATE_0","CANDIDATE_1"])
        self.assertNotIn("Lvendor/class/path",str(got))
        self.assertNotIn("433",str(got))

    def test_media_source_labels_survive_startup_cap(self):
        previous=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        got=scoped_metrica_witness(
            EXIT,previous+
            log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER"))
        self.assertEqual(got["all_witness_events_bounded"],250)
        self.assertEqual(got["read_only_mediadatasource_readat_candidate_labels"],
                         ["CANDIDATE_0"])

    def test_media_readat_events_survive_existing_250_event_cap(self):
        prev=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        more=log(431,"event=MEDIA_DS_HOOK;origin=MEDIA_DATA_SOURCE;error=TWO_REGISTERED;thread=MAIN")
        got=scoped_metrica_witness(EXIT,prev+more)
        self.assertEqual(got["all_witness_events_bounded"],250)
        self.assertTrue(got["read_only_mediadatasource_two_hooks_registered"])

    def test_exact_2025_mediaextractor_source_witness_pid_scoped(self):
        data=(
            log(431,"event=MEDIA_EXTRACTOR_HOOK;origin=MEDIA_EXTRACTOR;error=REGISTERED;thread=MAIN")
            +log(431,"event=MEDIA_EXTRACTOR_SOURCE;origin=MEDIA_EXTRACTOR;error=CANDIDATE_1;thread=OTHER")
            +log(431,"event=MEDIA_EXTRACTOR_CALL;origin=MEDIA_EXTRACTOR;error=ENTER;thread=OTHER")
            +log(431,"event=MEDIA_EXTRACTOR_CALL;origin=MEDIA_EXTRACTOR;error=RETURN;thread=OTHER")
            +log(432,"event=MEDIA_EXTRACTOR_SOURCE;origin=MEDIA_EXTRACTOR;error=CANDIDATE_0;thread=OTHER")
            +log(431,"event=MEDIA_EXTRACTOR_SOURCE;origin=MEDIA_EXTRACTOR;error=/private/track;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,data)
        self.assertTrue(x["read_only_extractor_source_hook_registered"])
        self.assertEqual(x["read_only_extractor_source_candidates_observed"],["CANDIDATE_1"])
        self.assertEqual(x["read_only_extractor_source_call_states"],
                         {"ENTER":1,"RETURN":1,"THROW":0})
        self.assertTrue(x["read_only_extractor_no_source_values_disclosed"])
        for secret in ("/private/track","431","432"):
            self.assertNotIn(secret,str(x))

    def test_media_extractor_reader_identity_requires_dedicated_exact_marker(self):
        data=(
            log(431,"event=MEDIA_EXTRACTOR_HOOK;origin=MEDIA_EXTRACTOR;error=REGISTERED;thread=MAIN")
            +log(431,"event=MEDIA_EXTRACTOR_SOURCE;origin=MEDIA_EXTRACTOR;error=CANDIDATE_0;thread=OTHER")
            +log(431,"event=MEDIA_DS_SOURCE;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER")
            +log(431,"event=MEDIA_DS_READ;origin=MEDIA_DATA_SOURCE;error=ENTER;thread=OTHER"))
        before=scoped_metrica_witness(EXIT,data)
        self.assertEqual(before["read_only_extractor_readat_same_object_candidates"],[])
        self.assertEqual(before["read_only_extractor_readat_same_object_event_count_bounded"],0)
        after=scoped_metrica_witness(
            EXIT,data+log(431,
                "event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER"))
        self.assertEqual(after["read_only_extractor_readat_same_object_candidates"],
                         ["CANDIDATE_0"])
        self.assertEqual(after["read_only_extractor_readat_same_object_event_count_bounded"],1)
        self.assertFalse(after["read_only_extractor_readat_same_object_proves_music_playback"])
        self.assertFalse(after["read_only_extractor_readat_same_object_proves_track_album_edition"])
        self.assertTrue(after["read_only_mediadatasource_no_source_bytes_disclosed"])

    def test_identity_link_is_pid_scoped_enum_only_and_survives_250_events(self):
        old=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        good=log(431,"event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_1;thread=OTHER")
        bad=(log(431,"event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_DATA_SOURCE;error=/private/song;thread=OTHER")
             +log(432,"event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER")
             +log(431,"event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_EXTRACTOR;error=CANDIDATE_0;thread=OTHER"))
        got=scoped_metrica_witness(EXIT,old+good+bad)
        self.assertEqual(got["all_witness_events_bounded"],250)
        self.assertEqual(got["read_only_extractor_readat_same_object_candidates"],
                         ["CANDIDATE_1"])
        self.assertEqual(got["read_only_extractor_readat_same_object_event_count_bounded"],1)
        for secret in ("/private/song","432"):
            self.assertNotIn(secret,str(got))

    def test_identity_link_events_have_independent_bounded_cap(self):
        rows=log(431,"event=MEDIA_DS_EXTRACTOR_LINK;origin=MEDIA_DATA_SOURCE;error=CANDIDATE_0;thread=OTHER")*40
        got=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(got["read_only_extractor_readat_same_object_event_count_bounded"],8)
        self.assertEqual(got["read_only_extractor_readat_same_object_candidates"],
                         ["CANDIDATE_0"])

    def test_mediaextractor_events_beyond_250_startup_records(self):
        old=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        new=(
            log(431,"event=MEDIA_EXTRACTOR_HOOK;origin=MEDIA_EXTRACTOR;error=REGISTERED;thread=MAIN")
            +log(431,"event=MEDIA_EXTRACTOR_SOURCE;origin=MEDIA_EXTRACTOR;error=OTHER_SOURCE;thread=OTHER")
            +log(431,"event=MEDIA_EXTRACTOR_CALL;origin=MEDIA_EXTRACTOR;error=THROW;thread=OTHER"))
        x=scoped_metrica_witness(EXIT,old+new)
        self.assertEqual(x["all_witness_events_bounded"],250)
        self.assertTrue(x["read_only_extractor_source_hook_registered"])
        self.assertEqual(x["read_only_extractor_source_candidates_observed"],["OTHER_SOURCE"])
        self.assertEqual(x["read_only_extractor_source_call_states"]["THROW"],1)

    def test_disallow_arbitrary_event_or_injected_message(self):
        bad=(log(431,"event=METRICA_EXCEPTION;origin=SECRET_VENDOR;error=EXC_OTHER;thread=OTHER")
             +log(431,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_OTHER;thread=OTHER token=secret"))
        out=scoped_metrica_witness(EXIT,bad)
        self.assertFalse(out["read_only_metrica_exception_marker_seen"])
        self.assertEqual(out["all_witness_events_bounded"],0)

    def test_unknown_main_exit_cannot_attach_helper_events(self):
        out=scoped_metrica_witness(f"process={PKG}:Metrica pid=432 reason=4",
                log(432,"event=METRICA_EXCEPTION;origin=METRICA_SDK;error=EXC_OTHER;thread=OTHER"))
        self.assertEqual(out["metrica_exception_event_count_bounded"],0)
        self.assertFalse(out["read_only_witness_arm_marker_seen"])


    def test_stage_b_pinned_source_registration_beyond_250_and_pid_scoped(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        parts=[("AUDIO_FILEINFO_HOOK","FILEINFO_DTO"),
               ("AUDIO_DOWNLOADINFO_HOOK","DOWNLOADINFO_DTO"),
               ("AUDIO_EXO_FACTORY_HOOK","EXO_FACTORY"),
               ("AUDIO_EXO_DESCRIPTOR_HOOK","EXO_DESCRIPTOR"),
               ("AUDIO_EXO_SOURCE_INSTANCE_HOOK","EXO_DATASOURCE"),
               ("AUDIO_EXO_OPEN_HOOK","EXO_DATASOURCE"),
               ("AUDIO_EXO_READ_HOOK","EXO_DATASOURCE"),
               ("AUDIO_EXO_CLOSE_HOOK","EXO_DATASOURCE")]
        good="".join(log(431,f"event={event};origin={origin};error=REGISTERED;thread=MAIN")
                     for event,origin in parts)
        false=log(999,"event=AUDIO_EXO_FACTORY_HOOK;origin=EXO_FACTORY;error=NO_HOOK;thread=MAIN")
        bad=log(431,"event=AUDIO_EXO_READ_HOOK;origin=secret.url;error=NO_HOOK;thread=MAIN")
        r=scoped_metrica_witness(EXIT,prefix+good+false+bad)
        self.assertEqual(set(r["stage_b_pinned_source_registration"].values()),{"REGISTERED"})
        self.assertFalse(r["stage_b_current_player_album_edition_attested"])
        self.assertTrue(r["stage_b_registered_hooks_are_not_audio_replacement"])
        self.assertNotIn("secret.url",str(r))


    def test_stage_b_native_track_flow_to_exo_identity_hooks_are_pid_scoped(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        parts=[("AUDIO_NATIVE_TRACK_ALBUM_HOOK","TRACK_ALBUM"),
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
               ("AUDIO_NATIVE_MAIN_SOURCE_HOOK","MAIN_SOURCE")]
        good="".join(log(431,f"event={event};origin={origin};error=REGISTERED;thread=MAIN")
                     for event,origin in parts)
        false=log(999,"event=AUDIO_NATIVE_TRACK_FLOW_HOOK;origin=TRACK_FLOW;error=NO_HOOK;thread=MAIN")
        bad=log(431,"event=AUDIO_NATIVE_MAIN_SOURCE_HOOK;origin=secret.url;error=NO_HOOK;thread=MAIN")
        r=scoped_metrica_witness(EXIT,prefix+good+false+bad)
        self.assertEqual(set(r["stage_b_native_track_source_hooks"].values()),{"REGISTERED"})
        self.assertFalse(r["stage_b_current_player_album_edition_attested"])
        self.assertTrue(r["stage_b_registered_hooks_are_not_audio_replacement"])


    def test_stage_b_exact_tca_creator_hook_registration_is_pid_scoped(self):
        rows=(
            log(431,"event=AUDIO_NATIVE_TCA_CREATOR_HOOK;origin=TRACK_CREATOR;error=REGISTERED;thread=MAIN")
            +log(999,"event=AUDIO_NATIVE_TCA_CREATOR_HOOK;origin=TRACK_CREATOR;error=NO_HOOK;thread=MAIN")
            +log(431,"event=AUDIO_NATIVE_TCA_CREATOR_HOOK;origin=private.url;error=NO_HOOK;thread=MAIN"))
        parsed=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(parsed["stage_b_native_track_source_hooks"][
            "AUDIO_NATIVE_TCA_CREATOR_HOOK"],"REGISTERED")
        self.assertFalse(parsed["stage_b_current_player_album_edition_attested"])
        self.assertTrue(parsed["stage_b_registered_hooks_are_not_audio_replacement"])
        self.assertNotIn("private.url",str(parsed))
        self.assertNotIn("999",str(parsed))

        missing=scoped_metrica_witness(EXIT,
            log(431,"event=AUDIO_NATIVE_TCA_CREATOR_HOOK;origin=TRACK_CREATOR;error=NO_HOOK;thread=MAIN"))
        self.assertEqual(missing["stage_b_native_track_source_hooks"][
            "AUDIO_NATIVE_TCA_CREATOR_HOOK"],"NO_HOOK")

    def test_unknown_or_other_pid_continuation_registration_not_accepted(self):
        rows=(
            log(999,"event=AUDIO_NATIVE_TRACK_CONTINUATION_HOOK;origin=TRACK_CONTINUATION;error=REGISTERED;thread=MAIN")
            +log(431,"event=AUDIO_NATIVE_TRACK_CONTINUATION_HOOK;origin=private.url;error=REGISTERED;thread=MAIN"))
        parsed=scoped_metrica_witness(EXIT,rows)
        self.assertEqual(parsed["stage_b_native_track_source_hooks"][
            "AUDIO_NATIVE_TRACK_CONTINUATION_HOOK"],"NOT_SEEN")
        self.assertEqual(parsed["stage_b_native_track_source_hooks"][
            "AUDIO_NATIVE_MAIN_CONTINUATION_HOOK"],"NOT_SEEN")
        self.assertNotIn("private.url",str(parsed))

    def test_stage_b_missing_registration_fail_closed(self):
        r=scoped_metrica_witness(EXIT,
              log(431,"event=AUDIO_EXO_FACTORY_HOOK;origin=EXO_FACTORY;error=NO_HOOK;thread=MAIN"))
        self.assertEqual(r["stage_b_pinned_source_registration"]["AUDIO_EXO_FACTORY_HOOK"],"NO_HOOK")
        self.assertEqual(r["stage_b_pinned_source_registration"]["AUDIO_EXO_OPEN_HOOK"],"NOT_SEEN")

    def test_fck_response_hook_failure_reason_is_bounded_and_pid_scoped(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        rows=(
            log(431,"event=AUDIO_FCK_RESPONSE_HOOK;origin=RETROFIT_CALL_LOADER;error=NO_MATCHING_CONSTRUCTOR;thread=MAIN")
            +log(432,"event=AUDIO_FCK_RESPONSE_HOOK;origin=RETROFIT_CALL_LOADER;error=HOOK_REGISTRATION_FAILED;thread=MAIN")
        )
        got=scoped_metrica_witness(EXIT,prefix+rows)
        self.assertEqual(got["fck_response_hook_status"],"NO_HOOK")
        self.assertEqual(got["fck_response_hook_failure_reasons"],["NO_MATCHING_CONSTRUCTOR"])
        self.assertEqual(got["fck_file_info_response_count"],0)


    def test_fck_response_fallback_boundaries_are_pid_scoped(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        rows=(
            log(431,"event=AUDIO_FCK_PARSE_RESPONSE_HOOK;origin=RETROFIT_APP_LOADER;error=REGISTERED;thread=MAIN")
            +log(431,"event=AUDIO_FCK_RESPONSE_BODY_HOOK;origin=RETROFIT_APP_LOADER;error=REGISTERED;thread=MAIN")
            +log(431,"event=AUDIO_FCK_PARSE_RESPONSE;origin=RETROFIT_OKHTTP_CALL;error=RETURNED_RESPONSE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_BODY_GETTER;origin=RETROFIT_RESPONSE;error=BODY;thread=OTHER")
            +log(431,"event=AUDIO_FCK_PARSE_RESPONSE_CALLS;origin=EXPORT_SUMMARY;error=FEW;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_BODY_GETTER_CALLS;origin=EXPORT_SUMMARY;error=ONE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_CIPHER_HOOK;origin=EXPORT_SUMMARY;error=REGISTERED;thread=OTHER")
            +log(431,"event=AUDIO_FCK_CIPHER_PASSTHROUGH;origin=EXPORT_SUMMARY;error=FEW;thread=OTHER")
            +log(431,"event=AUDIO_FCK_CIPHER_MARKER_INIT;origin=EXPORT_SUMMARY;error=ONE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_FILEINFO_REPLACEMENT;origin=EXPORT_SUMMARY;error=ONE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES;origin=EXPORT_SUMMARY;error=NONE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_REPLACEMENT;origin=FILEINFO_DTO;error=PATCHED;thread=OTHER")
            +log(431,"event=AUDIO_FCK_REPLACEMENT;origin=OWNER_GRANT;error=PENDING_OR_UNAVAILABLE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_PARSE_RESPONSE_HOOK;origin=RETROFIT_CALL_INSTANCE;error=REGISTERED;thread=MAIN")
            +log(432,"event=AUDIO_FCK_PARSE_RESPONSE_HOOK;origin=RETROFIT_APP_LOADER;error=NOT_REGISTERED;thread=MAIN")
            +log(432,"event=AUDIO_FCK_RESPONSE_BODY_HOOK;origin=RETROFIT_APP_LOADER;error=NO_MATCHING_METHOD;thread=MAIN")
            +log(431,"event=AUDIO_FCK_RESPONSE;origin=HTTP_STATUS;error=HTTP_2XX;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE;origin=BODY_CLASS;error=BODY_CLASS_KQM;thread=OTHER")
        )
        got=scoped_metrica_witness(EXIT,prefix+rows)
        self.assertEqual(got["fck_parse_response_hook_status"],"REGISTERED")
        self.assertEqual(got["fck_response_http_statuses"],["HTTP_2XX"])
        self.assertEqual(got["fck_response_body_class_tokens"],["BODY_CLASS_KQM"])
        self.assertEqual(got["fck_parse_response_call_count"],1)
        self.assertEqual(got["fck_parse_response_calls_bucket"],"FEW")
        self.assertEqual(got["fck_response_body_hook_status"],"REGISTERED")
        self.assertEqual(got["fck_response_body_getter_call_count"],1)
        self.assertEqual(got["fck_response_body_getter_calls_bucket"],"ONE")
        self.assertEqual(got["fck_cipher_hook_status"],"REGISTERED")
        self.assertEqual(got["fck_cipher_passthrough_bucket"],"FEW")
        self.assertEqual(got["fck_cipher_marker_init_bucket"],"ONE")
        self.assertEqual(got["fck_fileinfo_replacement_bucket"],"ONE")
        self.assertEqual(got["fck_fileinfo_replacement_misses_bucket"],"NONE")
        self.assertEqual(got["fck_replacement_success_count"],1)
        self.assertEqual(got["fck_replacement_miss_count"],1)

    def test_fck_fileinfo_request_events_are_pid_scoped(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        rows=(
            log(431,"event=AUDIO_FCK_REQUEST;origin=FILE_INFO_API;error=TRACK_ID_RECORDED;thread=OTHER")
            +log(431,"event=AUDIO_FCK_REQUEST;origin=FILE_INFO_API;error=TRACK_ID_UNAVAILABLE;thread=OTHER")
            +log(432,"event=AUDIO_FCK_REQUEST;origin=FILE_INFO_API;error=TRACK_ID_RECORDED;thread=OTHER")
        )
        got=scoped_metrica_witness(EXIT,prefix+rows)
        self.assertEqual(got["fck_file_info_request_count"],2)
        self.assertEqual(got["fck_file_info_request_trackid_recorded_count"],1)
        self.assertEqual(got["fck_file_info_request_trackid_unavailable_count"],1)

    def test_fck_response_boundary_witness_is_pid_scoped_and_not_audio_proof(self):
        prefix=log(431,"event=ARMED;origin=REGISTERED;error=NONE;thread=MAIN")*260
        rows=(
            log(431,"event=AUDIO_FCK_RESPONSE_HOOK;origin=RETROFIT_CALL_LOADER;error=REGISTERED;thread=MAIN")
            +log(431,"event=AUDIO_FCK_REQUEST;origin=FILE_INFO_API;error=TRACK_ID_RECORDED;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE;origin=FILEINFO_DTO;error=GET_FILE_INFO_DTO;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_TRACK;origin=RETROFIT_RESPONSE;error=REQUEST_TRACKID_MATCH;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE;origin=FILEINFO_DTO;error=BODY_NULL;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE;origin=FILEINFO_DTO;error=BODY_OTHER;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_TRACK;origin=RETROFIT_RESPONSE;error=TRACK_ID_ABSENT;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_JOIN;origin=RETROFIT_RESPONSE;error=NO_CURRENT_SOURCE;thread=OTHER")
            +log(431,"event=AUDIO_FCK_RESPONSE_JOIN;origin=RETROFIT_RESPONSE;error=RESPONSE_NOT_ELIGIBLE;thread=OTHER")
            +log(432,"event=AUDIO_FCK_RESPONSE_JOIN;origin=RETROFIT_RESPONSE;error=JOINED_CURRENT_SOURCE;thread=OTHER")
            +log(432,"event=AUDIO_FCK_RESPONSE_TRACK;origin=RETROFIT_RESPONSE;error=REQUEST_TRACKID_UNSEEN;thread=OTHER")
        )
        got=scoped_metrica_witness(EXIT,prefix+rows)
        self.assertEqual(got["fck_response_hook_status"],"REGISTERED")
        self.assertEqual(got["fck_file_info_request_count"],1)
        self.assertEqual(got["fck_file_info_request_trackid_recorded_count"],1)
        self.assertEqual(got["fck_file_info_response_count"],3)
        self.assertEqual(got["fck_file_info_response_body_categories"],
                         ["BODY_NULL","BODY_OTHER","GET_FILE_INFO_DTO"])
        self.assertEqual(got["fck_response_request_trackid_match_count"],1)
        self.assertEqual(got["fck_response_request_trackid_unseen_count"],0)
        self.assertEqual(got["fck_response_trackid_absent_count"],1)
        self.assertEqual(got["fck_response_joined_current_source_count"],0)
        self.assertEqual(got["fck_response_join_no_current_source_count"],1)
        self.assertEqual(got["fck_response_join_ineligible_count"],1)
        self.assertFalse(got["stage_b_current_player_album_edition_attested"])
        self.assertFalse(got["host0_verified_same_runtime_playback"])

if __name__=="__main__":
    unittest.main()
