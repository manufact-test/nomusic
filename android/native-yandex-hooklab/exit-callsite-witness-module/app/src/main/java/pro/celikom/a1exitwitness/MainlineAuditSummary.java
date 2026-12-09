package pro.celikom.a1exitwitness;

/** Owner-only bounded audit. Never reads audio, DTO contents, keys or track IDs.
 * All track correlations currently remain TEMPORAL, not object-identity proof.
 */
final class MainlineAuditSummary {
    private static final long CAP=1000000L;
    private static final String[] ACTIONS={"PLAY","PAUSE","STOP","NEXT","PREVIOUS",
        "SEEK","FAST_FORWARD","REWIND","QUEUE_ITEM","PLAY_FROM_MEDIA_ID",
        "PLAY_FROM_SEARCH","PLAY_FROM_URI","SELECT"};
    private final long[] actionCounts=new long[ACTIONS.length+1];
    private long patched,cipherInit,cipherFirst,codecConfigure,codecStart,codecFlush;
    private long trackPlay,trackPause,trackFlush,trackStop,trackRelease;
    private long controlCalls,controlUnbound,controlTemporal,callbackSetHooks,callbackSets,callbackHooks;
    private long rendererAttach,stageBOriginalOpen,childObserved,deferredAttempt,differentChildReturned;
    private long altExoOpen,altExoPositiveRead,temporalEvents,unboundEvents;

    private static long plus(long v){return v<CAP?v+1:CAP;}
    synchronized void playback(String stage,String status,boolean temporal) {
        if(stage==null)return;
        if(temporal)temporalEvents=plus(temporalEvents);
        else unboundEvents=plus(unboundEvents);
        switch(stage) {
            case "DTO_PATCH":
                if("APPLIED".equals(status))patched=plus(patched);
                break;
            case "CIPHER_MARKER_INIT":cipherInit=plus(cipherInit);break;
            case "CIPHER_PASSTHROUGH":
                if("FIRST".equals(status))cipherFirst=plus(cipherFirst);
                break;
            case "CODEC_CONFIG":codecConfigure=plus(codecConfigure);break;
            case "CODEC_START":codecStart=plus(codecStart);break;
            case "CODEC_FLUSH":codecFlush=plus(codecFlush);break;
            case "AUDIOTRACK_PLAY":trackPlay=plus(trackPlay);break;
            case "AUDIOTRACK_PAUSE":trackPause=plus(trackPause);break;
            case "AUDIOTRACK_FLUSH":trackFlush=plus(trackFlush);break;
            case "AUDIOTRACK_STOP":trackStop=plus(trackStop);break;
            case "AUDIOTRACK_RELEASE":trackRelease=plus(trackRelease);break;
            case "PLAYER_CONTROL":
                controlCalls=plus(controlCalls);
                if(temporal)controlTemporal=plus(controlTemporal);
                else controlUnbound=plus(controlUnbound);
                int ix=ACTIONS.length;
                for(int i=0;i<ACTIONS.length;i++)
                    if(ACTIONS[i].equals(status)){ix=i;break;}
                actionCounts[ix]=plus(actionCounts[ix]);
                break;
            default:break;
        }
    }

    synchronized void setCallbackHooked(){callbackSetHooks=plus(callbackSetHooks);}
    synchronized void setCallbackCalled(){callbackSets=plus(callbackSets);}
    synchronized void callbackHooked(){callbackHooks=plus(callbackHooks);}
    synchronized void rendererAttached(){rendererAttach=plus(rendererAttach);}
    synchronized void stageBOpened(){stageBOriginalOpen=plus(stageBOriginalOpen);}
    synchronized void childObserved(){childObserved=plus(childObserved);}
    synchronized void deferredAttempt(){deferredAttempt=plus(deferredAttempt);}
    synchronized void returnedDifferentChild(){differentChildReturned=plus(differentChildReturned);}
    synchronized void alternateExoOpened(){altExoOpen=plus(altExoOpen);}
    synchronized void alternateExoRead(){altExoPositiveRead=plus(altExoPositiveRead);}

    synchronized String[] summaryLines(boolean sourceReadOnly) {
        StringBuilder actions=new StringBuilder("CALLBACK_ACTUAL_CALLS_"+controlCalls
            +"_TEMPORAL_CONTEXT_"+controlTemporal+"_UNBOUND_"+controlUnbound);
        for(int i=0;i<ACTIONS.length;i++)
            if(actionCounts[i]>0)actions.append('_').append(ACTIONS[i]).append('_')
                .append(actionCounts[i]);
        if(actionCounts[ACTIONS.length]>0)
            actions.append("_OTHER_").append(actionCounts[ACTIONS.length]);
        return new String[] {
            line("MAINLINE_AUDIT_PROOF","BOUNDARIES",
                "EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY_SOURCE_FIRST_READ_ONLY_"
                +(sourceReadOnly?"YES":"NO")),
            line("MAINLINE_AUDIT_CORE","COUNTERS",
                "DTO_PATCH_"+patched+"_MARKER_INIT_"+cipherInit+"_FIRST_PASSTHROUGH_"
                +cipherFirst+"_CODEC_CONFIG_"+codecConfigure+"_CODEC_START_"+codecStart
                +"_CODEC_FLUSH_"+codecFlush+"_TRACK_PLAY_"+trackPlay
                +"_TRACK_PAUSE_"+trackPause+"_TRACK_FLUSH_"+trackFlush
                +"_TRACK_STOP_"+trackStop+"_TRACK_RELEASE_"+trackRelease
                +"_TEMPORAL_EVENTS_"+temporalEvents+"_UNBOUND_EVENTS_"+unboundEvents),
            line("MAINLINE_AUDIT_CONTROL","CALLBACKS",
                "SET_CALLBACK_HOOKS_"+callbackSetHooks+"_SET_CALLBACK_CALLS_"+callbackSets
                +"_CALLBACK_HOOKS_"+callbackHooks+"_"+actions),
            line("MAINLINE_AUDIT_LEGACY","RUNTIME",
                "RENDER_ATTACH_"+rendererAttach+"_ORIGINAL_EXO_OPEN_"+stageBOriginalOpen
                +"_CHILD_OBSERVED_"+childObserved+"_DEFERRED_ATTEMPT_"+deferredAttempt
                +"_DIFFERENT_CHILD_RETURN_"+differentChildReturned
                +"_ALT_EXO_OPEN_"+altExoOpen+"_ALT_EXO_READ_"+altExoPositiveRead
                +"_SOURCE_BATCH_PCM_NATIVE170_DETAILS_IN_SEPARATE_SECTIONS")
        };
    }

    private static String line(String event,String origin,String info){
        return "event="+event+";origin="+origin+";error="+info+";thread=OTHER";
    }
}
