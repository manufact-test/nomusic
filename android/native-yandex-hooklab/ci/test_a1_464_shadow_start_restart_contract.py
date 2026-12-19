"""A1-464: static fail-closed regression contracts, never an acoustic PASS."""
import pathlib
import re
import unittest

ROOT=pathlib.Path(__file__).resolve().parents[2]
SRC=ROOT/"native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
CI=ROOT/"native-yandex-hooklab/ci"

def java(name):
    return (SRC/name).read_text(encoding="utf-8")

class ManualStopStartSafetyContracts(unittest.TestCase):
    def test_signed_backend_and_audible_state_separated(self):
        src=java("NativeOwnerControlPlane.java")
        self.assertIn("private volatile boolean audibleRequested = true;",src)
        self.assertIn("boolean audibleEnabled() {return enabled && audibleRequested;}",src)
        self.assertIn("void requestAudible(boolean requested)",src)
        self.assertIn("if(requested) {\n            bridge.startForAuthenticatedOwner();",src)
        self.assertIn("bridge.stopForAuthenticatedOwner();",src)
        self.assertIn("Native120LiveChildFactory120.invalidate();",src)
        self.assertIn("if(audibleRequested)bridge.startForAuthenticatedOwner();",src)
        grant=src.split("NativeGrantContract.Grant grantForFileInfoResponse(",1)[1]
        self.assertLess(grant.index("if(!audibleRequested)"),
                        grant.index("fileInfoGrantCache.get("))
        # A manual Stop never has to wipe prefetch or invalidate entitlement.
        self.assertNotIn("clearWarmPrefetchState()",grant.split("ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,\n                \"RESPONSE_GRANT\",\"SHADOW_READY_ORIGINAL_AUDIO\");")[0])

    def test_original_fileinfo_url_unchanged_under_stop(self):
        src=java("ExitCallsiteWitness.java")
        self.assertIn("owner!=null&&owner.audibleEnabled(),",src)
        self.assertIn("owner.grantForFileInfoResponse(trackId)",src)
        self.assertIn("private volatile boolean ownerManualStopped;",src)
        self.assertIn("loadNextTrackManualStop((Context)earlyContext);",src)
        self.assertIn('.edit().putBoolean("manual_stop",stop).commit();',src)
        self.assertIn("FAILED_RESTART_CANCELLED",src)
        failed_persist = src.split("if(!committed) {",1)[1].split("\n                }",1)[0]
        self.assertIn("ownerManualRestartRequested=false;",failed_persist)
        self.assertIn("ownerManualStopped=true;",failed_persist)
        self.assertIn("nativeOwnerControl.requestAudible(false);",failed_persist)

    def test_manual_stop_does_not_revoke_authenticated_engine(self):
        src=java("ExitCallsiteWitness.java")
        stop=src.split("@Override public void stop() {",1)[1].split(
            "@Override public void restore()",1)[0]
        self.assertIn("setNextTrackManualStop(activity,true);",stop)
        self.assertIn("control.requestAudible(false);",stop)
        self.assertIn("CelikomOwnedRestartRequest.cancel(activity);",stop)
        self.assertNotIn("control.stop();",stop)

    def test_explicit_tap_only_restarts_no_login_replay(self):
        panel=java("NativeCelikomWebPanel.java")
        self.assertIn("commands.startFromOwnerTap();",panel)
        self.assertEqual(panel.count("commands.start();"),2)
        hook=java("ExitCallsiteWitness.java")
        self.assertIn("@Override public void startFromOwnerTap()",hook)
        manual = hook.split("@Override public void startFromOwnerTap() {",1)[1].split(
            "@Override public void start() {",1)[0]
        auto = hook.split("@Override public void start() {",1)[1].split(
            "@Override public void stop() {",1)[0]
        self.assertIn("ownerManualRestartRequested=ownerManualStopped;",manual)
        self.assertIn("setNextTrackManualStop(activity,false);",manual)
        self.assertLess(manual.index("ownerManualRestartRequested=ownerManualStopped;"),
                        manual.index("setNextTrackManualStop(activity,false);"))
        self.assertNotIn("setNextTrackManualStop(activity,false);",auto)
        self.assertIn('ownerManualStopped?"ВЫКЛ"',auto)
        self.assertIn("if(!ownerManualRestartRequested || ownerManualStopped || control==null",hook)
        self.assertIn("ownerManualRestartRequested=false;",hook)
        self.assertIn("requestAfterExplicitAuthorizedStart(",hook)
        self.assertIn("ownerManualRestartRequested=false; // never replay after later login",hook)
        self.assertIn("ownerManualRestartRequested=false; // no delayed surprise restarts",hook)
        self.assertIn('if(!"enabled".equals(code))ownerManualRestartRequested=false;',hook)
        self.assertIn("maybeRestartAfterExplicitManualStart(activity,control);",hook)

    def test_helper_targets_only_exact_own_main_pid(self):
        own=java("CelikomRestartTrampolineActivity.java")
        self.assertIn("info.uid == Process.myUid()",own)
        self.assertIn("pkg.equals(info.processName)",own)
        self.assertIn("Process.killProcess(mainPid);",own)
        self.assertIn("terminateOnlyVerifiedHelper(long delayMs)",own)
        self.assertIn("Process.killProcess(helperPid);",own)
        self.assertIn("Intent.FLAG_ACTIVITY_SINGLE_TOP",own)
        self.assertNotIn("forceStopPackage",own)
        self.assertNotIn("System.exit(",own)
        self.assertNotIn("getRunningTasks(",own)

    def test_host_builder_branch_and_extra_dex_are_opt_in(self):
        builder=(CI/"owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(
            encoding="utf-8")
        self.assertIn('RESTART_TRIAL=(os.getenv("CELIKOM_A1_RESTART_TRIAL")=="1")',builder)
        self.assertIn('int(VERSION)<=24025589',builder)
        self.assertIn('RESTART_BRANCH="experiment/android-a1-trampoline-feasibility-20261219"',builder)
        self.assertIn("append_restart_activity(changed,base_split=True)",builder)
        self.assertIn("append_owned_dex(single,owned_dex.read_bytes(),unsigned",builder)
        self.assertIn("A1_463_SIGNED_OUTER_OR_VENDOR_MEMBER_DRIFT",builder)
        self.assertIn('meta.get("name")!=DEST',builder)

if __name__=="__main__":
    unittest.main()
