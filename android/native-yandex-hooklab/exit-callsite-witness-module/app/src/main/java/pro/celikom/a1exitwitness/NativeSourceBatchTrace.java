package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * BETA57 read-only, bounded eight-stage source-first diagnostic.
 *
 * Only the owner-selected publisher ID for "Как в 2010" is reportable.
 * Earlier signed publisher setter, descriptor, factory, child and renderer
 * witnesses are reused; this adds NO player, hooks, seek, audio reads or
 * source mutation. A Stage SEEN is never promoted to SAME_SELECTION without
 * the identical publisher Track + original Player source Java references.
 * Multiple live frames sharing one Track are AMBIGUOUS, never "latest wins".
 */
final class NativeSourceBatchTrace {
    static final String TARGET_PUBLISHER_TRACK_ID="132465315";
    enum Stage {
        S01_FILEINFO, S02_DESCRIPTOR, S03_FACTORY, S04_CHILD_SOURCE,
        S05_PLAYER_SETTER, S06_PERIOD_PREPARE, S07_DATASOURCE_OPEN,
        S08_RENDERER
    }
    private enum State { MISSING, SEEN, SAME_SELECTION, AMBIGUOUS, ERROR }
    // Read-only differential evidence, never admission or audio routing.
    enum BuilderCause { NO_WRAPPER_SCOPE, NULL_DESCRIPTOR, NO_WRAPPER_LINK,
        SOURCE_SCOPE_MISSING, EXACT_REOBSERVED, NEW_DESCRIPTOR,
        CHILD_DESCRIPTOR_EXACT_BOUND, SOURCE_IDENTITY_CONFLICT }
    private final int[] builderCounts=new int[BuilderCause.values().length];
    private int currentReadNoSetter;
    synchronized void builderCause(BuilderCause cause) {
        if(cause!=null && builderCounts[cause.ordinal()]<64)builderCounts[cause.ordinal()]++;
    }
    synchronized void noCurrentSetter() { if(currentReadNoSetter<64)currentReadNoSetter++; }
    private static String volume(int n) { return n==0?"NONE":n<=3?"FEW":"MANY"; }
    private static final int MAX_SELECTIONS=12;
    private static final int MAX_PRESETTER_EVENTS=32;
    private static final class PreSetterEvent {
        final Stage stage;
        final WeakReference<Object> track,source;
        PreSetterEvent(Stage stage,Object track,Object source) {
            this.stage=stage;
            this.track=new WeakReference<>(track);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<PreSetterEvent> preSetterEvents=new ArrayList<>();
    private static final class Frame {
        final long epoch;
        WeakReference<Object> track,album,source;
        final State[] stages=new State[Stage.values().length];
        boolean target,identified,successful,invalid;
        String currentCreator="MISSING";
        Frame(long epoch) {
            this.epoch=epoch;
            for(int i=0;i<stages.length;i++)stages[i]=State.MISSING;
        }
    }
    private final ArrayList<Frame> frames=new ArrayList<>();
    private void noteBeforeSetter(Stage stage,Object track,Object source) {
        if(stage!=Stage.S02_DESCRIPTOR && stage!=Stage.S03_FACTORY
                && stage!=Stage.S04_CHILD_SOURCE)return;
        for(int i=preSetterEvents.size()-1;i>=0;i--) {
            PreSetterEvent p=preSetterEvents.get(i);
            if(p.track.get()==null)preSetterEvents.remove(i);
            else if(p.stage==stage && p.track.get()==track && p.source.get()==source)
                return;
        }
        if(preSetterEvents.size()>=MAX_PRESETTER_EVENTS) {
            preSetterEvents.remove(0);
            rejectedOverCapacity++;
        }
        preSetterEvents.add(new PreSetterEvent(stage,track,source));
    }
    private static void setEvidence(Frame f,Stage stage,Object source) {
        State prev=f.stages[stage.ordinal()];
        if(prev==State.AMBIGUOUS || prev==State.ERROR)return;
        Object expected=f.source==null?null:f.source.get();
        State incoming=source==null || expected==null?State.SEEN
            :source==expected?State.SAME_SELECTION:State.AMBIGUOUS;
        if(incoming==State.AMBIGUOUS || prev!=State.SAME_SELECTION)
            f.stages[stage.ordinal()]=incoming;
    }
    private long rejectedOverCapacity;
    private Frame frame(long epoch) {
        for(int i=frames.size()-1;i>=0;i--)
            if(frames.get(i).epoch==epoch)return frames.get(i);
        return null;
    }
    synchronized void begin(long epoch) {
        if(epoch<0)return;
        if(frame(epoch)!=null) {
            frame(epoch).invalid=true;
            return;
        }
        // Never allow an evicted generation to inherit subsequent evidence.
        if(frames.size()>=MAX_SELECTIONS) {
            frames.remove(0);
            rejectedOverCapacity++;
        }
        frames.add(new Frame(epoch));
    }
    synchronized void pending(long epoch,Object track,Object album,Object source) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || track==null || album==null || source==null)return;
        if(f.track!=null && (f.track.get()!=track || f.album.get()!=album
                || f.source.get()!=source)) {
            f.invalid=true;
            return;
        }
        f.track=new WeakReference<>(track);
        f.album=new WeakReference<>(album);
        f.source=new WeakReference<>(source);
        // Builder and Exo factory may run before original Player source
        // setter. Retain only bounded weak same-Track observations and
        // resolve their exact source identity now; NEVER pick "last seen".
        for(int i=preSetterEvents.size()-1;i>=0;i--) {
            PreSetterEvent p=preSetterEvents.get(i);
            Object observedTrack=p.track.get();
            if(observedTrack==null) {
                preSetterEvents.remove(i);
            } else if(observedTrack==track) {
                setEvidence(f,p.stage,p.source.get());
                preSetterEvents.remove(i);
            }
        }
    }
    synchronized void completed(long epoch,boolean succeeded) {
        Frame f=frame(epoch);
        if(f==null)return;
        if(!succeeded || f.invalid || f.track==null || f.source==null
                || f.track.get()==null || f.source.get()==null) {
            f.invalid=true;
            return;
        }
        f.successful=true;
        f.stages[Stage.S05_PLAYER_SETTER.ordinal()]=State.SAME_SELECTION;
        if(f.identified && f.target)
            f.stages[Stage.S01_FILEINFO.ordinal()]=State.SAME_SELECTION;
    }
    synchronized void identified(long epoch,String exactPublisherId) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || exactPublisherId==null)return;
        if(f.identified && f.target!=TARGET_PUBLISHER_TRACK_ID.equals(exactPublisherId)) {
            f.invalid=true;
            return;
        }
        f.identified=true;
        f.target=TARGET_PUBLISHER_TRACK_ID.equals(exactPublisherId);
        if(f.target) {
            f.stages[Stage.S01_FILEINFO.ordinal()]=f.successful
                ?State.SAME_SELECTION:State.SEEN;
        }
    }
    synchronized void rejected(long epoch) {
        Frame f=frame(epoch);
        if(f!=null)f.invalid=true;
    }
    /**
     * Only exact original objects. No guesses based on trackId alone, title,
     * a sibling source, global counters or previous playback generations.
     * Null source means the stage was seen for the same Track but its actual
     * source binding was not proven; this is SEEN, not SAME_SELECTION.
     */
    synchronized void observe(Stage stage,Object track,Object originalPlayerSource) {
        if(stage==null || stage==Stage.S01_FILEINFO
                || stage==Stage.S05_PLAYER_SETTER || track==null)return;
        Frame match=null;
        int matches=0;
        for(Frame f:frames) {
            if(f.invalid || f.track==null || f.track.get()!=track)continue;
            matches++;
            match=f;
        }
        if(match==null) {
            noteBeforeSetter(stage,track,originalPlayerSource);
            return;
        }
        if(matches!=1) {
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.stages[stage.ordinal()]=State.AMBIGUOUS;
            return;
        }
        setEvidence(match,stage,originalPlayerSource);
    }
    /** Separate from S08: exact current source and successful setter, no late Flow claim. */
    synchronized void currentCreator(Object track,Object album,Object source,int albumReason) {
        if(track==null || album==null || source==null)return;
        Frame one=null;int n=0;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            one=f;n++;
        }
        if(n==0)return;
        if(n>1) {
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.currentCreator="AMBIGUOUS_EPOCH";
            return;
        }
        if(one.album==null || one.source==null
                || one.album.get()!=album || one.source.get()!=source) {
            one.currentCreator="DIFFERENT_SOURCE_OR_ALBUM";
            return;
        }
        String reason;
        switch(albumReason) {
            case 16: case 20: reason="FLOW_SAME";break;
            case 5: case 17: reason="ALBUM_UNSET";break;
            case 7: reason="FLOW_MISSING";break;
            case 18: reason="ALBUM_DIFFERENT";break;
            case 19: reason="REFERENCE_LOST";break;
            case 0: reason="CLASSIFIER_UNAVAILABLE";break;
            default: reason="FLOW_UNRESOLVED";break;
        }
        String status="CURRENT_SETTER_"+reason;
        if(one.currentCreator.equals("MISSING") || one.currentCreator.equals(status))
            one.currentCreator=status;
        else one.currentCreator="MIXED_READS";
    }

    synchronized void observePeriod(long epoch,Object track,Object album,
            Object originalPlayerSource) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || f.track==null || f.album==null
                || f.track.get()!=track || f.album.get()!=album)return;
        observe(Stage.S06_PERIOD_PREPARE,track,originalPlayerSource);
    }
    private static String label(Frame f,Stage stage) {
        State state=f.stages[stage.ordinal()];
        if(f.invalid)return "ERROR";
        return state.name();
    }
    synchronized String[] exportLines() {
        ArrayList<String> out=new ArrayList<>();
        int count=0;
        for(Frame f:frames)if(f.target)count++;
        out.add("event=A1_SOURCE_BATCH;origin=TARGET_2010;error="
            +(count==0?"NO_EXACT_TARGET_ID":count==1?"ONE_SESSION":"MULTIPLE_SESSIONS")
            +";thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=CAPACITY;error="
            +(rejectedOverCapacity==0?"OK":"HISTORY_EVICTED")
            +";thread=OTHER");
        int session=0;
        for(Frame f:frames) {
            if(!f.target)continue; // do not export other songs or their IDs
            session++;
            for(Stage stage:Stage.values()) {
                out.add("event=A1_SOURCE_BATCH;origin=SESSION_"+session+"_"+stage.name()
                    +";error="+label(f,stage)+";thread=OTHER");
            }
            out.add("event=A1_SOURCE_PROBE;origin=SESSION_"+session+"_CURRENT_CREATOR;error="
                +(f.invalid?"ERROR":f.currentCreator)+";thread=OTHER");
        }
        // If publisher ID was never attested, still export the two newest
        // unidentified scoped selections. These are NEVER labeled "2010";
        // this prevents the exact diagnostic we need from being empty merely
        // because FileInfo/Flow identity is the broken upstream boundary.
        if(count==0) {
            int unknown=0;
            for(int i=frames.size()-1;i>=0 && unknown<2;i--) {
                Frame f=frames.get(i);
                if(f.identified || f.track==null)continue; // other proven ID hidden
                unknown++;
                for(Stage stage:Stage.values()) {
                    out.add("event=A1_SOURCE_BATCH;origin=UNVERIFIED_SESSION_"
                        +unknown+"_"+stage.name()+";error="+label(f,stage)
                        +";thread=OTHER");
                }
                out.add("event=A1_SOURCE_PROBE;origin=UNVERIFIED_SESSION_"+unknown+
                    "_CURRENT_CREATOR;error="+(f.invalid?"ERROR":f.currentCreator)
                    +";thread=OTHER");
            }
        }
        // Process-wide builder callback reasons must never become selected-track proof.
        for(BuilderCause cause:BuilderCause.values()) {
            out.add("event=A1_SOURCE_PROBE;origin=BUILDER_"+cause.name()
                +";error="+volume(builderCounts[cause.ordinal()])+";thread=OTHER");
        }
        out.add("event=A1_SOURCE_PROBE;origin=CURRENT_READ_NO_EXACT_SETTER;error="
            +volume(currentReadNoSetter)+";thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=SOURCE_FIRST;error=NOT_CONNECTED;thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=SEEK;error=NOT_VERIFIED;thread=OTHER");
        return out.toArray(new String[0]);
    }
}
