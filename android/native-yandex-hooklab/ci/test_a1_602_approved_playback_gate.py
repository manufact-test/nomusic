"""A1-602: execute the shipped WebPanel read+PLAYING latch as pure Java.

Compiles only the exact presentation proof block extracted from the Android
WebPanel, using the existing pure-JVM current-song source. No audio-core mocks,
network calls or CI gates are modified.
"""
from pathlib import Path
import subprocess
import tempfile


ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"

webpanel = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
start = webpanel.index("    private static final Object APPROVED_AUDIO_READ_LOCK=")
end = webpanel.index("    private final Handler ui=", start)
proof = webpanel[start:end]
assert "approvedAudioPlayingConfirmed" in proof
assert '"playing".equals(state.playbackStatus)' in proof
assert "accountScope.equals(approvedAudioReadAccountScope)" in proof
assert "ModeTransitionSourceReadWitness.setUiStatusListener" not in webpanel

runner = r'''package pro.celikom.a1exitwitness;
public final class ApprovedAudioProofRunner {
    static void check(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }
    static NativeCurrentSong.Snapshot song(String id,long revision) {
        return new NativeCurrentSong.Snapshot(id,"Title","Artist","Album",180000L,revision);
    }
    static NativeCurrentSong.State state(NativeCurrentSong.Snapshot s,String publisherId,
            long owner,long sequence,String playback) {
        return new NativeCurrentSong.State(s,publisherId,"approved","","working",
            playback,true,false,s.revision,owner,sequence,owner,false);
    }
    static boolean active(NativeCurrentSong.State state,String account) {
        return ApprovedAudioProofHarness.approvedAudioPlaybackConfirmed(
            state,account,true,true,true);
    }
    public static void main(String[] args) {
        NativeCurrentSong.Snapshot a=song("A",1L),b=song("B",2L);
        NativeCurrentSong.State playing=state(a,"111111111",5L,1L,"playing");
        check(!active(playing,"account-A"),"APPROVED without positive read");
        check(!active(playing,"account-A"),"selected Source without positive read");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!active(state(a,"111111111",5L,2L,"paused"),"account-A"),
            "positive bytes while PAUSED");
        check(!active(state(a,"111111111",5L,3L,"buffering"),"account-A"),
            "positive bytes while BUFFERING");
        check(active(state(a,"111111111",5L,4L,"playing"),"account-A"),
            "positive bytes and PLAYING");
        check(active(state(a,"111111111",5L,5L,"paused"),"account-A"),
            "latched first PLAYING remains confirmed during later pause");
        check(!active(state(b,"222222222",5L,6L,"playing"),"account-A"),"song change");
        check(!active(state(a,"111111111",5L,7L,"playing"),"account-A"),
            "returning to old song has no stale proof");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!active(state(a,"111111111",5L,8L,"paused"),"account-B"),"account change");
        check(!active(state(a,"111111111",5L,9L,"playing"),"account-A"),
            "returning to old account has no stale proof");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!active(state(a,"111111111",6L,10L,"playing"),"account-A"),"owner change");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!active(state(song("A",2L),"111111111",5L,11L,"playing"),"account-A"),
            "revision change");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!active(state(a,"222222222",5L,12L,"playing"),"account-A"),
            "Publisher ID change");
        ApprovedAudioProofHarness.markApprovedAudioReadProof(a,"111111111",5L,"account-A");
        check(!ApprovedAudioProofHarness.approvedAudioPlaybackConfirmed(
                state(a,"111111111",5L,13L,"playing"),"account-A",true,true,false),
            "Stop invalidates proof");
        check(!active(state(a,"111111111",5L,14L,"playing"),"account-A"),
            "old proof cannot reappear after Stop");
        System.out.println("A1_602_APPROVED_AUDIO_PROOF_JVM_PASS");
    }
}
'''
with tempfile.TemporaryDirectory(prefix="celikom-a1-602-") as work:
    temp = Path(work)
    harness = temp / "ApprovedAudioProofHarness.java"
    harness.write_text(
        "package pro.celikom.a1exitwitness;\nclass ApprovedAudioProofHarness {\n"
        + proof + "\n}\n", encoding="utf-8"
    )
    entrypoint = temp / "ApprovedAudioProofRunner.java"
    entrypoint.write_text(runner, encoding="utf-8")
    subprocess.run(
        [
            "javac", "-encoding", "UTF-8", "--release", "17", "-d", str(temp),
            str(JAVA / "NativeYandexTrackLink.java"),
            str(JAVA / "NativeCurrentSong.java"),
            str(harness), str(entrypoint),
        ],
        check=True,
    )
    subprocess.run(
        ["java", "-cp", str(temp), "pro.celikom.a1exitwitness.ApprovedAudioProofRunner"],
        check=True,
    )
