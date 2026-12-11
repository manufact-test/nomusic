#!/usr/bin/env python3
"""Synthetic tests for the privacy-bounded signed #120 Player control audit."""
import struct
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from a1_signed_120_player_control_dispatch_audit import (
    EXOPLAYER_OWNER,
    _action_for_player_method,
    _caller_family,
    _discover_player_roots,
    _decoded_invokes,
    _platform_transport_action,
    _media3_transport_action,
    _named_control_action,
    _compact_control_path,
    _reachable_player_actions,
    _owner_family,
    _owner_kind,
    _proto_shape,
    _invoke_kind,
    _decoded_invoke_edges,
    _build_interface_implementor_index,
    _target_resolution,
    _media_command_category,
    _proto_descriptor,
    _reachable_player_actions_bounded,
    _global_method_action_index,
    _summarize_callback_implementor_body,
    _invoke_registers,
    _receiver_flow_summary,
    _known_dispatch_contract,
    _bounded_reachable_nodes,
    _exact_fingerprinted_runnable_nodes,
    _bounded_player_path_witnesses,
    _safe_type_fingerprint,
    MAX_PROTO_PARAMETERS,
    MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
)


class PlayerControlDispatchAuditTest(unittest.TestCase):
    def test_bounded_player_path_witnesses_preserve_shortest_chain_and_truncation(self):
        forward = {(0, 1): {(0, 2), (0, 4)}, (0, 2): {(1, 3)}}
        found, truncated = _bounded_player_path_witnesses(
            (0, 1), forward, {(1, 3): "PAUSE"}, max_depth=3
        )
        self.assertEqual(found["PAUSE"], ((0, 1), (0, 2), (1, 3)))
        self.assertFalse(truncated)
        found, truncated = _bounded_player_path_witnesses(
            (0, 1), forward, {}, max_depth=3, truncated_nodes={(0, 2)}
        )
        self.assertEqual(found, {})
        self.assertTrue(truncated)

    def test_receiver_provenance_reports_exact_instance_field_fingerprint(self):
        class FakeDex:
            method_count = 2

            def __init__(self):
                self.data = bytearray(144)
                struct.pack_into("<II", self.data, 72, 1, 112)
                struct.pack_into("<III", self.data, 112, 0, 0, 0)
                struct.pack_into("<II", self.data, 80, 1, 128)
                struct.pack_into("<HHI", self.data, 128, 1, 2, 1)

            @staticmethod
            def method_signature(method_id):
                return {
                    0: ("Lsynthetic/Holder;", "run", 0),
                    1: ("Lsynthetic/Command;", "dispatch", 0),
                }[method_id]

            @staticmethod
            def method(method_id):
                owner, name, _proto = FakeDex.method_signature(method_id)
                return owner, name

            @staticmethod
            def type(type_index):
                return {
                    0: "V",
                    1: "Lsynthetic/Holder;",
                    2: "Lsynthetic/Command;",
                }[type_index]

            @staticmethod
            def string(_index):
                return "callback"

        dex = FakeDex()
        code = bytes([
            0x54, 0x10, 0x00, 0x00,
            0x72, 0x10, 0x01, 0x00, 0x00, 0x00,
            0x0E, 0x00,
        ])
        flow = _receiver_flow_summary(
            dex, code, 0, 0,
            {"registers_size": 2, "ins_size": 1, "access_flags": 0},
            set(), {}, {}, {},
            {"Lsynthetic/Command;": 0x200},
            {"Lsynthetic/Command;"},
            [dex],
        )
        self.assertEqual(len(flow), 1)
        self.assertEqual(flow[0]["receiver_origin"], "FIELD")
        self.assertIsNotNone(flow[0]["receiver_field_fingerprint"])
        self.assertEqual(
            flow[0]["receiver_field_type_fingerprint"],
            _safe_type_fingerprint("Lsynthetic/Command;"),
        )
        self.assertNotIn("callback", str(flow))
        self.assertNotIn("Lsynthetic/Command;", str(flow))

    def test_exact_concrete_runnable_selector_never_expands_all_implementors(self):
        owner = "Lsynthetic/ConcreteRunnable;"
        index = {
            (owner, "run", "()V"): [(2, 41)],
            ("Lsynthetic/OtherRunnable;", "run", "()V"): [(0, 5)],
            (owner, "other", "()V"): [(2, 42)],
        }
        nodes, status = _exact_fingerprinted_runnable_nodes(
            index, _safe_type_fingerprint(owner)
        )
        self.assertEqual(nodes, ((2, 41),))
        self.assertEqual(status, "EXACT_CONCRETE_RUN_BODY")
        nodes, status = _exact_fingerprinted_runnable_nodes(index, "000000000000")
        self.assertEqual(nodes, ())
        self.assertEqual(status, "MISSING")

    def test_exact_runnable_selector_rejects_duplicate_body(self):
        owner = "Lsynthetic/ConcreteRunnable;"
        index = {(owner, "run", "()V"): [(1, 2), (2, 3)]}
        nodes, status = _exact_fingerprinted_runnable_nodes(
            index, _safe_type_fingerprint(owner)
        )
        self.assertEqual(nodes, ())
        self.assertEqual(status, "NO_UNIQUE_BODY")


    def test_discovers_player_interface_from_stable_exoplayer_ancestry(self):
        relations = {
            EXOPLAYER_OWNER: {"Lsynthetic/PlayerContract;", "Lsynthetic/Other;"},
        }
        declared = {
            "Lsynthetic/PlayerContract;": {
                "play",
                "pause",
                "seekTo",
            },
            "Lsynthetic/Other;": {
                "load",
            },
        }
        roots, verdict = _discover_player_roots(relations, declared)
        self.assertEqual(verdict, "UNIQUE_EXOPLAYER_CONTROL_INTERFACE_CANDIDATE")
        self.assertIn("Lsynthetic/PlayerContract;", roots)

    def test_player_control_action_requires_player_ancestry_and_exact_contract(self):
        roots = {"Lsynthetic/PlayerContract;"}
        relations = {
            "Lsynthetic/ConcretePlayer;": {"Lsynthetic/PlayerContract;"},
        }
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "play", "()V", roots, relations
            ),
            "PLAY_RESUME",
        )
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "pause", "()V", roots, relations
            ),
            "PAUSE",
        )
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "resume", "()V", roots, relations
            ),
            "RESUME",
        )
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "seekTo", "(J)V", roots, relations
            ),
            "SEEK",
        )
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "seekToNextMediaItem", "()V", roots, relations
            ),
            "NEXT",
        )
        self.assertEqual(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "seekToPreviousMediaItem", "()V", roots, relations
            ),
            "PREVIOUS",
        )
        self.assertIsNone(
            _action_for_player_method(
                "Lsynthetic/Unrelated;", "play", "()V", roots, relations
            )
        )
        self.assertIsNone(
            _action_for_player_method(
                "Lsynthetic/ConcretePlayer;", "setPlayWhenReady", "()V", roots, relations
            )
        )

    def test_classifies_media_session_and_ui_listener_ancestors(self):
        relations = {
            "Lsynthetic/SessionCallback;": {
                "Landroid/media/session/MediaSession$Callback;"
            },
            "Lsynthetic/ClickHandler;": {
                "Landroid/view/View$OnClickListener;"
            },
            "Lsynthetic/Lambda;": {
                "Lkotlin/jvm/functions/Function0;"
            },
        }
        self.assertEqual(
            _caller_family(
                "Lsynthetic/SessionCallback;", "onPlay", set(), relations
            ),
            "PLATFORM_MEDIA_SESSION_CALLBACK",
        )
        self.assertEqual(
            _caller_family(
                "Lsynthetic/ClickHandler;", "onClick", set(), relations
            ),
            "ANDROID_UI_LISTENER",
        )
        self.assertEqual(
            _caller_family(
                "Lsynthetic/Lambda;", "invoke", set(), relations
            ),
            "KOTLIN_LAMBDA_OR_COROUTINE",
        )

    def test_decodes_only_real_invoke_method_operands(self):
        # invoke-interface method@3; return-void
        code = bytes([0x72, 0x10, 0x03, 0x00, 0x00, 0x00, 0x0e, 0x00])
        self.assertEqual(list(_decoded_invokes(code)), [3])


    def test_platform_transport_controls_are_classified_by_exact_action(self):
        self.assertEqual(
            _platform_transport_action(
                "Landroid/media/session/MediaController$TransportControls;", "seekTo"
            ),
            "SEEK",
        )
        self.assertEqual(
            _platform_transport_action(
                "Landroid/media/session/MediaController$TransportControls;", "skipToNext"
            ),
            "NEXT",
        )
        self.assertEqual(
            _platform_transport_action(
                "Landroid/media/session/MediaController$TransportControls;", "skipToPrevious"
            ),
            "PREVIOUS",
        )
        self.assertIsNone(
            _platform_transport_action("Lsynthetic/Other;", "skipToNext")
        )

    def test_media3_transport_controls_are_classified_by_exact_action(self):
        self.assertEqual(
            _media3_transport_action(
                "Landroidx/media3/session/MediaController;", "seekToNextMediaItem"
            ),
            "NEXT",
        )
        self.assertEqual(
            _media3_transport_action(
                "Landroidx/media3/session/MediaController;", "seekToPreviousMediaItem"
            ),
            "PREVIOUS",
        )
        self.assertIsNone(
            _media3_transport_action("Lsynthetic/Other;", "seekTo")
        )

    def test_named_control_methods_and_path_compaction_remain_candidates(self):
        self.assertEqual(_named_control_action("seekTo"), "SEEK")
        self.assertEqual(_named_control_action("seekToNextMediaItem"), "NEXT")
        self.assertEqual(_named_control_action("resume"), "RESUME")
        self.assertIsNone(_named_control_action("unrelated"))
        self.assertEqual(
            _compact_control_path([
                "ANDROID_UI_LISTENER",
                "OTHER",
                "KOTLIN_LAMBDA_OR_COROUTINE",
                "KOTLIN_LAMBDA_OR_COROUTINE",
            ]),
            "ANDROID_UI_LISTENER->KOTLIN_LAMBDA_OR_COROUTINE->PLAYER_API",
        )


    def test_callback_forward_graph_finds_bounded_player_calls(self):
        forward = {
            10: {11},
            11: {12},
            12: {13},
        }
        method_actions = {13: "NEXT"}
        self.assertEqual(
            _reachable_player_actions(10, forward, method_actions, max_depth=3),
            {"NEXT": 3},
        )
        self.assertEqual(
            _reachable_player_actions(10, forward, method_actions, max_depth=2),
            {},
        )


    def test_reachability_includes_start_method_and_bounded_wrapper_calls(self):
        self.assertEqual(
            _reachable_player_actions(13, {}, {13: "SEEK"}, max_depth=1),
            {"SEEK": 0},
        )
        self.assertEqual(
            _reachable_player_actions(
                10, {10: {11}, 11: {13}}, {13: "SEEK"}, max_depth=2
            ),
            {"SEEK": 2},
        )

    def test_proto_descriptor_accepts_parameter_count_above_old_guard(self):
        class FakeDex:
            def __init__(self, count):
                proto_off = 112
                parameters_off = proto_off + 12
                self.data = bytearray(parameters_off + 4 + count * 2)
                struct.pack_into("<II", self.data, 72, 1, proto_off)
                struct.pack_into("<III", self.data, proto_off, 0, 0, parameters_off)
                struct.pack_into("<I", self.data, parameters_off, count)
                for index in range(count):
                    struct.pack_into("<H", self.data, parameters_off + 4 + index * 2, 0)

            @staticmethod
            def type(_index):
                return "I"

        self.assertEqual(MAX_PROTO_PARAMETERS, 255)
        self.assertEqual(
            _proto_descriptor(FakeDex(65), 0),
            "(" + ("I" * 65) + ")I",
        )
        with self.assertRaisesRegex(ValueError, "PROTO_PARAMETER_COUNT_BOUND"):
            _proto_descriptor(FakeDex(256), 0)

    def test_global_method_action_index_keeps_dex_identity(self):
        self.assertEqual(
            _global_method_action_index(2, {7: "SEEK", 9: "PAUSE"}),
            {(2, 7): "SEEK", (2, 9): "PAUSE"},
        )

    def test_global_reachability_uses_eight_edge_bound(self):
        forward = {index: {index + 1} for index in range(8)}
        actions, truncated = _reachable_player_actions_bounded(
            0, forward, {8: "NEXT"},
            max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
        )
        self.assertEqual(MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH, 8)
        self.assertEqual(actions, {"NEXT": 8})
        self.assertFalse(truncated)

        longer = {index: {index + 1} for index in range(9)}
        actions, truncated = _reachable_player_actions_bounded(
            0, longer, {9: "NEXT"},
            max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
        )
        self.assertEqual(actions, {})
        self.assertFalse(truncated)

    def test_cross_dex_reachability_traverses_tuple_nodes(self):
        start = (0, 10)
        middle = (1, 20)
        target = (2, 30)
        forward = {start: {middle}, middle: {target}}
        actions, truncated = _reachable_player_actions_bounded(
            start, forward, {target: "SEEK"}, max_depth=3
        )
        self.assertEqual(actions, {"SEEK": 2})
        self.assertFalse(truncated)
        actions, truncated = _reachable_player_actions_bounded(
            start, forward, {}, max_depth=3, truncated_nodes={middle}
        )
        self.assertEqual(actions, {})
        self.assertTrue(truncated)

    def test_android_owner_families_and_position_proto_are_distinguished(self):
        self.assertEqual(_owner_family("Landroid/media/MediaPlayer;"), "ANDROID_MEDIA_PLAYER")
        self.assertEqual(_owner_family("Landroid/os/Handler;"), "ANDROID_OS")
        self.assertEqual(_owner_family("Landroid/media/session/MediaController$TransportControls;"),
                         "PLATFORM_MEDIA_SESSION")
        self.assertEqual(_proto_shape("(JII)V"), "POSITION_WITH_EXTRA_ARGS")
        self.assertEqual(_proto_shape("(J)V"), "POSITION_ONLY")
        self.assertEqual(_proto_shape("(I)V"), "SINGLE_INT_ARG_VOID")

    def test_java_dispatch_contract_and_generic_proto_shapes(self):
        self.assertEqual(_known_dispatch_contract("Ljava/lang/Runnable;"), "JAVA_RUNNABLE")
        self.assertEqual(_known_dispatch_contract("Ljava/util/function/Consumer;"), "JAVA_CONSUMER")
        self.assertEqual(_proto_shape("(Ljava/lang/Object;)V"), "ONE_OBJECT_ARG_VOID")
        self.assertEqual(
            _proto_shape("(Ljava/lang/Object;Ljava/lang/Object;)V"),
            "TWO_OBJECT_ARGS_VOID",
        )
        self.assertEqual(
            _proto_shape("(Ljava/lang/Object;)Ljava/lang/Object;"),
            "ONE_OBJECT_ARG_OBJECT_RETURN",
        )

    def test_invoke_registers_decode_35c_and_range_forms(self):
        invoke_35c = bytes([0x72, 0x21, 0x01, 0x00, 0x21, 0x00])
        self.assertEqual(_invoke_registers(invoke_35c, 0, 0x72), [1, 2])
        invoke_range = bytes([0x78, 0x02, 0x01, 0x00, 0x03, 0x00])
        self.assertEqual(_invoke_registers(invoke_range, 0, 0x78), [3, 4])

    def test_receiver_provenance_narrows_runnable_to_exact_new_instance(self):
        class FakeDex:
            method_count = 3

            def __init__(self):
                self.data = bytearray(124)
                struct.pack_into("<II", self.data, 72, 1, 112)
                struct.pack_into("<III", self.data, 112, 0, 0, 0)

            @staticmethod
            def method_signature(method_id):
                return {
                    0: ("Lsynthetic/Caller;", "a", 0),
                    1: ("Ljava/lang/Runnable;", "run", 0),
                    2: ("Lsynthetic/ConcreteRunnable;", "run", 0),
                }[method_id]

            @staticmethod
            def method(method_id):
                owner, name, _proto = FakeDex.method_signature(method_id)
                return owner, name

            @staticmethod
            def type(type_index):
                return {
                    0: "V",
                    2: "Lsynthetic/ConcreteRunnable;",
                }.get(type_index, "V")

        dex = FakeDex()
        # new-instance v0, ConcreteRunnable; invoke-interface {v0}, Runnable.run(); return-void
        code = bytes([
            0x22, 0x00, 0x02, 0x00,
            0x72, 0x10, 0x01, 0x00, 0x00, 0x00,
            0x0E, 0x00,
        ])
        flow = _receiver_flow_summary(
            dex, code, 0, 0,
            {"registers_size": 1, "ins_size": 0, "access_flags": 0x8},
            set(),
            {"Lsynthetic/ConcreteRunnable;": {"Ljava/lang/Runnable;"}},
            {("Lsynthetic/ConcreteRunnable;", "run", "()V"): {(0, 2)}},
            {("Ljava/lang/Runnable;", "run", "()V"): {(0, 2)}},
            {"Lsynthetic/ConcreteRunnable;": 0},
            {"Ljava/lang/Runnable;"},
            [dex],
        )
        self.assertEqual(len(flow), 1)
        self.assertEqual(flow[0]["target_contract"], "JAVA_RUNNABLE")
        self.assertEqual(flow[0]["receiver_origin"], "NEW_INSTANCE")
        self.assertEqual(flow[0]["receiver_type_kind"], "CLASS")
        self.assertEqual(flow[0]["receiver_exact_target_body_count"], 1)
        self.assertEqual(len(flow[0]["receiver_exact_target_body_fingerprints"]), 1)
        self.assertNotIn("ConcreteRunnable", str(flow))

    def test_bounded_callback_reachable_nodes_tracks_depth_and_truncation(self):
        starts = {(0, 1)}
        forward = {
            (0, 1): {(1, 2)},
            (1, 2): {(2, 3)},
            (2, 3): {(3, 4)},
        }
        depths, truncated, interface_truncated = _bounded_reachable_nodes(
            starts, forward, max_depth=3, truncated_nodes={(1, 2)}
        )
        self.assertEqual(depths, {
            (0, 1): 0, (1, 2): 1, (2, 3): 2, (3, 4): 3,
        })
        self.assertFalse(truncated)
        self.assertTrue(interface_truncated)

    def test_callback_implementor_summary_reports_only_safe_handler_categories(self):
        class FakeDex:
            method_count = 2

            def __init__(self):
                self.data = bytearray(124)
                struct.pack_into("<II", self.data, 72, 1, 112)
                struct.pack_into("<III", self.data, 112, 0, 0, 0)

            @staticmethod
            def method_signature(method_id):
                if method_id == 0:
                    return "Lsynthetic/Implementation;", "a", 0
                return "Landroid/os/Handler;", "post", 0

            @staticmethod
            def method(method_id):
                if method_id == 0:
                    return "Lsynthetic/Implementation;", "a"
                return "Landroid/os/Handler;", "post"

            @staticmethod
            def type(_index):
                return "V"

        # invoke-virtual {v0, v1}, method@1; return-void
        code = bytes([0x6E, 0x20, 0x01, 0x00, 0x01, 0x00, 0x0E, 0x00])
        summary = _summarize_callback_implementor_body(
            FakeDex(), code, 0, [FakeDex()], 0, set(), {}, {}, {}, {}, set()
        )
        self.assertTrue(summary["decoded"])
        self.assertEqual(summary["direct_invoke_count"], 1)
        self.assertIn("ANDROID_HANDLER_HANDOFF", str(summary))
        self.assertNotIn("post", str(summary))
        self.assertNotIn("synthetic/Implementation", str(summary))

    def test_callback_body_summary_exposes_nested_implementors_as_hashes(self):
        class FakeDex:
            method_count = 3

            def __init__(self):
                self.data = bytearray(124)
                struct.pack_into("<II", self.data, 72, 1, 112)
                struct.pack_into("<III", self.data, 112, 0, 0, 0)

            @staticmethod
            def method_signature(method_id):
                return {
                    0: ("Lsynthetic/Caller;", "a", 0),
                    1: ("Lsynthetic/Api;", "dispatch", 0),
                    2: ("Lsynthetic/Implementation;", "run", 0),
                }[method_id]

            @staticmethod
            def method(method_id):
                owner, name, _proto = FakeDex.method_signature(method_id)
                return owner, name

            @staticmethod
            def type(_index):
                return "V"

        dex = FakeDex()
        # invoke-interface {v0}, method@1; return-void
        code = bytes([0x72, 0x10, 0x01, 0x00, 0x00, 0x00, 0x0E, 0x00])
        summary = _summarize_callback_implementor_body(
            dex, code, 0, [dex], 0, set(), {}, {},
            {("Lsynthetic/Api;", "dispatch", "()V"): {(0, 2)}},
            {}, {"Lsynthetic/Api;"},
        )
        self.assertEqual(len(summary["nested_dispatch_targets"]), 1)
        nested = summary["nested_dispatch_targets"][0]
        self.assertEqual(nested["resolved_target_body_count"], 1)
        self.assertEqual(nested["target_owner_kind"], "EXTERNAL_INTERFACE")
        self.assertEqual(nested["target_resolution"], "INTERFACE_IMPLEMENTOR_BODIES_IN_PACKAGE")
        self.assertEqual(len(nested["resolved_target_body_fingerprints"]), 1)
        self.assertNotIn("Lsynthetic/Api;", str(summary))
        self.assertNotIn("Lsynthetic/Implementation;", str(summary))
        self.assertNotIn("\"run\"", str(summary))

    def test_external_seek_target_family_and_proto_are_safe_categories(self):
        owner = "Landroid/support/v4/media/session/MediaControllerCompat$TransportControls;"
        self.assertEqual(_owner_family(owner), "ANDROID_SUPPORT_MEDIA_COMPAT")
        self.assertEqual(_owner_kind(owner, {}, set()), "EXTERNAL_OWNER")
        self.assertEqual(_proto_shape("(J)V"), "POSITION_ONLY")
        summary = _target_resolution(
            owner, "seekTo", "(J)V", 0, {}, {}, {}, set()
        )
        self.assertEqual(summary["resolution"], "EXTERNAL_OWNER_NO_IN_PACKAGE_BODY")
        self.assertEqual(summary["owner_kind"], "EXTERNAL_OWNER")
        self.assertEqual(summary["proto_shape"], "POSITION_ONLY")
        self.assertNotIn(owner, str(summary))

    def test_interface_implementor_inventory_resolves_cross_dex_bodies(self):
        interface = "Lsynthetic/CommandContract;"
        implementation = "Lsynthetic/CommandImplementation;"
        relations = {implementation: {interface}}
        body_index = {
            (implementation, "seekTo", "(J)V"): [(2, 7)],
        }
        interface_owners = {interface}
        implementors = _build_interface_implementor_index(
            body_index, relations, interface_owners
        )
        summary = _target_resolution(
            interface, "seekTo", "(J)V", 0,
            body_index, implementors, {}, interface_owners,
        )
        self.assertEqual(summary["owner_kind"], "EXTERNAL_INTERFACE")
        self.assertEqual(summary["resolution"], "INTERFACE_IMPLEMENTOR_BODIES_IN_PACKAGE")
        self.assertEqual(summary["implementor_same_dex_bodies"], 0)
        self.assertEqual(summary["implementor_cross_dex_bodies"], 1)

    def test_invoke_edge_retains_interface_dispatch_kind(self):
        # invoke-interface method@3; return-void
        code = bytes([0x72, 0x10, 0x03, 0x00, 0x00, 0x00, 0x0e, 0x00])
        self.assertEqual(list(_decoded_invoke_edges(code)), [(3, 0x72)])
        self.assertEqual(_invoke_kind(0x72), "INTERFACE")
        self.assertEqual(_invoke_kind(0x6E), "VIRTUAL")

    def test_media_queue_and_command_method_categories_are_separate(self):
        self.assertEqual(
            _media_command_category("onSkipToQueueItem", "INTERFACE"),
            "QUEUE_COMMAND",
        )
        self.assertEqual(
            _media_command_category("onCustomAction", "INTERFACE"),
            "CUSTOM_COMMAND",
        )
        self.assertEqual(
            _media_command_category("dispatch", "INTERFACE", "OTHER"),
            "GENERIC_COMMAND_DISPATCH",
        )
        self.assertEqual(
            _media_command_category("setQueue", "INTERFACE", "OTHER"),
            "MEDIA_SESSION_STATE_COMMAND",
        )
        self.assertEqual(
            _media_command_category("dispatchCommand", "INTERFACE"),
            "GENERIC_COMMAND_DISPATCH",
        )
        self.assertEqual(
            _media_command_category("post", "EXTERNAL_OWNER", "ANDROID_OS"),
            "ANDROID_HANDLER_HANDOFF",
        )
        self.assertEqual(
            _media_command_category("postDelayed", "EXTERNAL_OWNER", "ANDROID_OS"),
            "ANDROID_HANDLER_HANDOFF",
        )
        self.assertEqual(
            _media_command_category("execute", "EXTERNAL_INTERFACE", "JAVA_RUNTIME"),
            "EXECUTOR_HANDOFF",
        )
        self.assertEqual(
            _media_command_category("resumeWith", "INTERFACE", "KOTLIN_RUNTIME"),
            "KOTLIN_COROUTINE_HANDOFF",
        )
        self.assertEqual(
            _media_command_category("invoke", "INTERFACE", "KOTLIN_RUNTIME"),
            "KOTLIN_CALLBACK_DISPATCH",
        )

    def test_ambiguous_player_interface_fails_closed(self):
        relations = {
            EXOPLAYER_OWNER: {
                "Lsynthetic/PlayerContractA;",
                "Lsynthetic/PlayerContractB;",
            },
        }
        declared = {
            "Lsynthetic/PlayerContractA;": {"play", "pause"},
            "Lsynthetic/PlayerContractB;": {"play", "pause"},
        }
        roots, verdict = _discover_player_roots(relations, declared)
        self.assertEqual(verdict, "PLAYER_INTERFACE_AMBIGUOUS")
        self.assertNotIn("Lsynthetic/PlayerContractA;", roots)
        self.assertNotIn("Lsynthetic/PlayerContractB;", roots)


if __name__ == "__main__":
    unittest.main()
