package pro.celikom.a1exitwitness;

import java.util.Objects;

/**
 * One-shot, current-source-only approval transition. Never authorizes a
 * playback command by itself: the caller must independently verify owner,
 * signed grant, exact selected MediaSession/ID-B and supported transport.
 */
final class NativeApprovedSongSourceRefreshGate {
    private String identity;
    private Object source;
    private long sourceGeneration=-1L;
    private boolean observedUnavailable;
    private boolean dispatched;

    synchronized boolean observe(String currentIdentity,Object selectedSource,
            long generation,String audioStatus) {
        if(currentIdentity==null||currentIdentity.isEmpty()
                ||selectedSource==null||generation<0L) {
            clear();
            return false;
        }
        if(!Objects.equals(identity,currentIdentity)
                ||source!=selectedSource||sourceGeneration!=generation) {
            identity=currentIdentity;
            source=selectedSource;
            sourceGeneration=generation;
            observedUnavailable=false;
            dispatched=false;
        }
        // Only a genuinely observed, same-source unavailable -> approved
        // change can initiate a reprepare. Cached APPROVED at startup cannot.
        if("none".equals(audioStatus)||"pending".equals(audioStatus)
                ||"reviewed".equals(audioStatus)||"rejected".equals(audioStatus)) {
            observedUnavailable=true;
            return false;
        }
        if("approved".equals(audioStatus)&&observedUnavailable&&!dispatched) {
            dispatched=true;
            return true;
        }
        return false;
    }

    synchronized void clear() {
        identity=null;
        source=null;
        sourceGeneration=-1L;
        observedUnavailable=false;
        dispatched=false;
    }
}
