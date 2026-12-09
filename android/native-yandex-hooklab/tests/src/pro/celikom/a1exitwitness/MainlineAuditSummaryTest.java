package pro.celikom.a1exitwitness;
public final class MainlineAuditSummaryTest {
    private static void check(boolean condition,String name) {
        if(!condition)throw new AssertionError(name);
    }
    public static void main(String[] args) {
        MainlineAuditSummary s=new MainlineAuditSummary();
        check(s.summaryLines(true)[0].contains("JOIN_UNPROVEN"),"NO_FALSE_EXACT_JOIN");
        s.playback("DTO_PATCH","APPLIED",true);
        s.playback("CIPHER_MARKER_INIT","AMBIGUOUS_PATCHED_TRACKS",false);
        s.playback("CIPHER_PASSTHROUGH","FIRST",false);
        s.playback("CIPHER_PASSTHROUGH","REPEAT",false);
        s.playback("CODEC_CONFIG","MPEG_NO_RECENT_CIPHER",false);
        s.playback("CODEC_START","CODEC_NOT_CORRELATED",false);
        s.playback("AUDIOTRACK_PLAY","NO_RECENT_CODEC",false);
        s.playback("AUDIOTRACK_PAUSE","AUDIOTRACK_NOT_CORRELATED",false);
        s.playback("PLAYER_CONTROL","PAUSE",false);
        s.playback("PLAYER_CONTROL","NEXT",true);
        s.setCallbackHooked();s.setCallbackCalled();s.callbackHooked();
        s.rendererAttached();s.stageBOpened();s.childObserved();
        s.deferredAttempt();s.returnedDifferentChild();
        s.alternateExoOpened();s.alternateExoRead();
        String[] result=s.summaryLines(true);
        check(result.length==4,"BOUNDED_LINES");
        check(result[1].contains("DTO_PATCH_1"),"ONE_PATCH");
        check(result[1].contains("FIRST_PASSTHROUGH_1"),"COUNT_FIRST_ONLY");
        check(result[1].contains("TRACK_PLAY_1"),"PLATFORM_PLAY_SEPARATE");
        check(result[2].contains("CALLBACK_ACTUAL_CALLS_2_TEMPORAL_CONTEXT_1_UNBOUND_1"),
            "ACTUAL_CONTROL_INVOCATIONS");
        check(result[2].contains("PAUSE_1") && result[2].contains("NEXT_1"),"ACTIONS");
        check(result[3].contains("DIFFERENT_CHILD_RETURN_1"),"ALTERNATE_CHILD_VISIBLE");
        check(result[3].contains("ALT_EXO_READ_1"),"ALTERNATE_SOURCE_VISIBLE");
        check(!String.join("",result).contains("https://"),"NO_URLS");
        System.out.println("MAINLINE_AUDIT_SUMMARY_PASS");
    }
}
