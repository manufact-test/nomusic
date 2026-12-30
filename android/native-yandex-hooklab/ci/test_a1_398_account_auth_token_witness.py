from pathlib import Path
import unittest

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
GATE = (BASE / "clone_native_arm13_redroid_gate.py").read_text(encoding="utf-8")


class A1398AccountAuthTokenWitnessTests(unittest.TestCase):
    def test_auth_token_witness_is_installed_in_existing_clone_bridge(self):
        bridge = EXIT.split("private synchronized void installCloneAccountTypeBridge()", 1)[1].split(
            "private void installAccountAuthTokenRequestWitness()", 1)[0]
        self.assertIn("observeOwnedPasswordReturn();", bridge)
        self.assertIn("installAccountAuthTokenRequestWitness();", bridge)

    def test_witness_covers_the_accountmanager_apis_that_can_request_credentials(self):
        hook = EXIT.split("private synchronized void installAccountAuthTokenRequestWitness()", 1)[1].split(
            "private static String accountAuthTokenCallerPackage()", 1)[0]
        self.assertIn("AccountManager.class.getDeclaredMethods()", hook)
        self.assertIn('"getAuthToken".equals(method.getName())', hook)
        self.assertIn('"getAuthTokenByFeatures".equals(method.getName())', hook)
        self.assertIn("ACCOUNT_AUTH_TOKEN_API", hook)
        self.assertIn("ACCOUNT_AUTH_TOKEN_REQUESTER", hook)
        self.assertIn("ACCOUNT_AUTH_TOKEN_CALLER_PACKAGE", hook)
        self.assertIn("ACCOUNT_AUTH_TOKEN_CALLER", hook)
        self.assertIn("ownAccountTypeCategory", hook)

    def test_witness_is_strictly_pass_through_and_does_not_change_account_ownership(self):
        hook = EXIT.split("private synchronized void installAccountAuthTokenRequestWitness()", 1)[1].split(
            "private static String accountAuthTokenCallerPackage()", 1)[0]
        self.assertIn("XposedInterface.ExceptionMode.PROTECTIVE", hook)
        self.assertIn("return chain.proceed()", hook)
        self.assertNotIn("chain.setResult", hook)
        self.assertNotIn("chain.proceed(new Object", hook)
        self.assertNotIn("addAccountExplicitly", hook)
        self.assertNotIn("setAccountVisibility", hook)
        self.assertNotIn("getPassword", hook)

    def test_caller_capture_is_bounded_and_does_not_dump_raw_stack(self):
        self.assertIn("Thread.currentThread().getStackTrace()", EXIT)
        self.assertIn("safeDiagnosticToken", EXIT)
        self.assertIn("NO_YANDEX_CALLER", EXIT)
        self.assertNotIn("printStackTrace", EXIT)

    def test_redroid_gate_reports_only_finite_account_witness_and_grant_screen_categories(self):
        self.assertIn("summarize_account_auth_token_witness", GATE)
        self.assertIn("ACCOUNT_GRANT", GATE)
        self.assertIn("ACCOUNT_PICKER", GATE)
        self.assertIn('"account_auth_token_witness"', GATE)
        self.assertIn('"clone_account_grant_screen_seen"', GATE)
        self.assertIn('"clone_account_picker_seen"', GATE)


if __name__ == "__main__":
    unittest.main()
