"""A1-432: fail-closed early activation before publisher Application.onCreate.

Static regression guard only; a passing test does NOT assert audible CELIKOM.
"""
from pathlib import Path
import unittest

REPO = Path(__file__).resolve().parents[3]
ENTRY = REPO / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"


class EarlyOwnerActivation(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.src = ENTRY.read_text(encoding="utf-8")
        cls.early = cls.src.split(
            "private synchronized void tryEarlyOwnerActivation(Application app)", 1
        )[1].split(
            "private synchronized void prepareOwnerDiagnostics(Application app)", 1
        )[0]

    def test_runs_before_original_application_oncreate(self):
        observe = self.src.split(
            "private boolean observeApplicationOnCreate()", 1
        )[1].split("private boolean prefixHookInstalled;", 1)[0]
        self.assertLess(observe.index("prepareOwnerDiagnostics((Application) candidate);"),
                        observe.index("Object result=chain.proceed();"))
        prepare = self.src.split(
            "private synchronized void prepareOwnerDiagnostics(Application app)", 1
        )[1].split("if (diagnosticUiReady) return;", 1)[0]
        self.assertIn("tryEarlyOwnerActivation(app);", prepare)

    def test_manual_stop_session_and_process_gates_precede_start(self):
        early = self.early
        for expected in (
            "PACKAGE.equals(app.getPackageName())",
            "PACKAGE.equals(Application.getProcessName())",
            "ownerAutoStartInFlight",
            "ownerManualLoginInFlight",
            "ownerStartRequiresLogin",
            "ownerControl(app)",
            "ownerManualStopped || control.enabled() || !control.hasSession()",
            'ownerManualStopped ? "MANUAL_STOP_PRESERVED"',
            "ownerAutoStartInFlight = true;",
            "control.start(code ->",
        ):
            with self.subTest(expected=expected):
                self.assertIn(expected, early)
        self.assertLess(early.index("ownerManualStopped || control.enabled()"),
                        early.index("control.start(code ->"))
        self.assertIn('ownerAutoStartStatus = "enabled".equals(code) ? "ВКЛ"', early)
        self.assertIn('ownerStartRequiresLogin = "login_required".equals(code)', early)

    def test_no_player_hooks_restarts_or_cache_clear(self):
        early = self.early
        for forbidden in (
            "MediaSession", "seekTo(", "reprepare", "Player.stop", ".stop()",
            "clearCache", "Cipher.", "ExoPlayer", "DataSource",
            "CelikoFileInfoResponsePatcher.patch", "setMobileManualStop(",
        ):
            with self.subTest(forbidden=forbidden):
                self.assertNotIn(forbidden, early)
        self.assertIn("processFckFileInfoResponse(", self.src)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(", self.src)
        self.assertIn("grantForFileInfoResponse(", self.src)


if __name__ == "__main__":
    unittest.main()
