#!/usr/bin/env python3
"""Synthetic tests for the privacy-bounded signed #120 Player control audit."""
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
)


class PlayerControlDispatchAuditTest(unittest.TestCase):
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
