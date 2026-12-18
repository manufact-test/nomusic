"""A1-423 owner-audible normal route parity; *not* an acoustic PASS.

Read-only regression guard comparing whole hooked methods against the signed
24025567 source. Historical git fetch required (CI fetch-depth: 0).
"""
from pathlib import Path
import subprocess
import unittest

SRC=Path("android/native-yandex-hooklab/exit-callsite-witness-module/"
         "app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java")
AUDIBLE="ecfd55ba08dd5496d0bcc580c540270433104a66"
STOP_GUARD='''        // A1-423: only the explicit user Stop may deny a future FileInfo.
        // The entire normal enabled path below is the owner-audible A1-407/24025567 implementation.
        if (ownerManualStopped) {
            emitFileInfoCorrelation(trackId,"DTO_PATCH","EXPLICIT_STOP_ORIGINAL_UNMODIFIED");
            return;
        }
'''
EXACT_BASELINE_HOOKS=(
    "private synchronized void hookConcretePublisherTrackIdProxy(",
    "private synchronized void installFckFileInfoResponseWitness(",
    "private synchronized void installFckResponseBodyGetterWitness(",
    "private synchronized void installExactNativeExoSourceWitness(",
)
PROCESS="private void processFckFileInfoResponse("

def method(src,signature):
    at=src.index(signature)
    begin=src.rfind("\n",0,at)+1
    pos=src.index("{",at)
    level=0
    for i in range(pos,len(src)):
        if src[i]=="{": level+=1
        elif src[i]=="}":
            level-=1
            if level==0:return src[begin:i+1]
    raise AssertionError("method body missing "+signature)

class A1423OwnerAudioPathParity(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.old=subprocess.run(["git","show",f"{AUDIBLE}:{SRC.as_posix()}"],
            check=True,capture_output=True,text=True,encoding="utf-8").stdout
        cls.new=SRC.read_text(encoding="utf-8")

    def test_exact_original_proxy_response_and_original_read_hooks(self):
        for sig in EXACT_BASELINE_HOOKS:
            with self.subTest(sig=sig):
                self.assertEqual(method(self.old,sig),method(self.new,sig))

    def test_fileinfo_normal_path_differs_only_by_manual_stop_guard(self):
        old=method(self.old,PROCESS)
        new=method(self.new,PROCESS)
        self.assertIn(STOP_GUARD,new)
        self.assertEqual(old,new.replace(STOP_GUARD,""))
        self.assertLess(new.index(STOP_GUARD),new.index("markFckRawResponseProcessed("))
        self.assertLess(new.index("markFckRawResponseProcessed("),
                        new.index("CelikoFileInfoResponsePatcher.patch("))

    def test_modern_ui_and_manual_stop_are_not_rolled_back(self):
        start=self.new.split("@Override public void start() {",1)[1].split(
            "@Override public void stop() {",1)[0]
        stop=self.new.split("@Override public void stop() {",1)[1].split(
            "@Override public String modeStatus()",1)[0]
        self.assertIn("setMobileManualStop(activity,false);",start)
        self.assertIn("autoStartOwnerIfSession(activity);",start)
        self.assertIn("setMobileManualStop(activity,true);",stop)
        self.assertIn("control.stop();",stop)
        self.assertIn("NEXT_FILEINFO_ONLY_CURRENT_STREAM_UNCHANGED",stop)
        self.assertIn("ownerManualStartMediaSession=null;",start)
        for part in (start,stop):
            for forbidden in ("launchOwnerFreshSourceReplay(",
                              "reapplyAlternateForCurrentTrack(",
                              "restoreOriginalForCurrentTrack(",
                              "dispatchExactOwnerPlayerStop(",
                              "seekTo("):
                self.assertNotIn(forbidden,part)

    def test_audio_source_and_player_internals_not_replaced(self):
        self.assertIn("try { return chain.proceed(); }",self.new)
        self.assertNotIn("hook(setNewSource)",self.new)
        self.assertNotIn("nav29FreshSourcePositionHooked=true;",self.new)
        self.assertNotIn("recordOwnerOpenedFileInfoDataSource(",self.new)
        self.assertNotIn("onOwnerPositiveOriginalRead(",self.new)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);",
                      method(self.new,PROCESS))

if __name__=="__main__":
    unittest.main()
