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
    private static final int MAX_SELECTIONS=12;
    private static final class Frame {
        final long epoch;
        WeakReference<Object> track,album,source;
        final State[] stages=new State[Stage.values().length];
        boolean target,identified,successful,invalid;
        Frame(long epoch) {
            this.epoch=epoch;
            for(int i=0;i<stages.length;i++)stages[i]=State.MISSING;
        }
    }
    private final ArrayList<Frame> frames=new ArrayList<>();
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
        if(match==null)return;
        if(matches!=1) {
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.stages[stage.ordinal()]=State.AMBIGUOUS;
            return;
        }
        State previous=match.stages[stage.ordinal()];
        if(previous==State.AMBIGUOUS || previous==State.ERROR)return;
        Object expected=match.source==null?null:match.source.get();
        State incoming=originalPlayerSource==null || expected==null
            ? State.SEEN
            : originalPlayerSource==expected ? State.SAME_SELECTION : State.AMBIGUOUS;
        if(incoming==State.AMBIGUOUS
                || previous!=State.SAME_SELECTION)
            match.stages[stage.ordinal()]=incoming;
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
        }
        out.add("event=A1_SOURCE_BATCH;origin=SOURCE_FIRST;error=NOT_CONNECTED;thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=SEEK;error=NOT_VERIFIED;thread=OTHER");
        return out.toArray(new String[0]);
    }
}
