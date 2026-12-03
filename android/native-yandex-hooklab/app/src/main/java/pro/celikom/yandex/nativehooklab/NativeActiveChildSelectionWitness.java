package pro.celikom.yandex.nativehooklab;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Read-only #170 original Gdj.o() -> Ledj.a() SampleStream identity witness.
 *
 * The outer Lavn timeline child index is an independent index space and is
 * NEVER compared with these inner Ledj child indices. This is a structural
 * selected-stream witness, not audio-type/codec/decoder/entitlement proof.
 * Nothing here mutates the Yandex player or opens any source.
 */
public final class NativeActiveChildSelectionWitness {
    private static final int CAPACITY=16;

    private static final class PeriodLink {
        final WeakReference<Object> composite,period;
        final long sourceEpoch;
        final int childCount;
        int selectedChild=-1;
        WeakReference<Object> selectedStream=new WeakReference<>(null);
        boolean conflicted;
        int originalReadStatuses;
        PeriodLink(Object composite,Object period,long sourceEpoch,int childCount) {
            this.composite=new WeakReference<>(composite);
            this.period=new WeakReference<>(period);
            this.sourceEpoch=sourceEpoch;
            this.childCount=childCount;
        }
    }

    private final NativeCurrentSourceIdentityWitness currentSource;
    private final ArrayList<PeriodLink> periods=new ArrayList<>();
    private int periodBound,periodRejected,periodAmbiguous;
    private int selectedChildStructural,selectedChildCurrent,selectedChildRejected;
    private int selectedChildConflict;
    // Predecoder readData returns a status code, not rendered audio bytes.
    // -4 may be end-of-stream: decoder/format/EOS proof remains absent.
    private int selectedStreamBound,selectedStreamConflicts;
    private int selectedReadBufferStatus,selectedReadFormatStatus,
            selectedReadRejected;

    public NativeActiveChildSelectionWitness(
            NativeCurrentSourceIdentityWitness originalSource) {
        if(originalSource==null)throw new IllegalArgumentException(
                "EXACT_ORIGINAL_SOURCE_WITNESS_REQUIRED");
        currentSource=originalSource;
    }

    /**
     * Called AFTER exact original Gdj.o returns a real Ledj instance.
     * Only the same original selection epoch from the source setter is kept.
     */
    public synchronized void periodCreated(Object gdj,Object ledj,int children) {
        if(gdj==null || ledj==null || children<1 || children>8) {
            periodRejected++;
            return;
        }
        long epoch=currentSource.originalEpochForComposite(gdj);
        if(epoch<0) {
            periodRejected++;
            return;
        }
        for(int i=periods.size()-1;i>=0;i--) {
            PeriodLink prior=periods.get(i);
            Object p=prior.period.get(),c=prior.composite.get();
            if(p==null || c==null) {
                periods.remove(i);
                continue;
            }
            if(p==ledj) {
                if(c!=gdj || prior.sourceEpoch!=epoch
                        || prior.childCount!=children) {
                    prior.conflicted=true;
                    periodAmbiguous++;
                }
                return;
            }
        }
        if(periods.size()>=CAPACITY) {
            periodRejected++; // fail closed: never evict a live period to make room
            return;
        }
        periods.add(new PeriodLink(gdj,ledj,epoch,children));
        periodBound++;
    }

    public synchronized int childCountForPeriod(Object period) {
        PeriodLink found=find(period);
        return found==null || found.conflicted?-1:found.childCount;
    }

    /**
     * Only a unique Ledj IdentityHashMap SampleStream->child index may be
     * reported. A different selected child on the same live period is an
     * ambiguous switch, not proof of a later decoder source.
     */
    public synchronized boolean streamChildSelected(Object period,Integer child) {
        PeriodLink link=find(period);
        if(link==null || link.conflicted || child==null
                || child<0 || child>=link.childCount) {
            selectedChildRejected++;
            return false;
        }
        if(link.selectedChild>=0 && link.selectedChild!=child.intValue()) {
            link.conflicted=true;
            selectedChildConflict++;
            return false;
        }
        link.selectedChild=child;
        selectedChildStructural++;
        Object source=link.composite.get();
        if(source==null || currentSource.originalEpochForComposite(source)
                !=link.sourceEpoch
                || !currentSource.isVerifiedComposite(source)) {
            selectedChildRejected++;
            return false;
        }
        selectedChildCurrent++;
        return true;
    }

    /**
     * Observe EXACT ONE non-null stream returned by original Ledj.a.
     * Retain its identity even when M0/queue proof has not completed yet;
     * do not count a current read until that same original epoch confirms.
     * A period rebinding to a different stream is permanently ambiguous.
     */
    public synchronized boolean selectedStreamObserved(
            Object period,Object stream,Integer child) {
        PeriodLink link=find(period);
        if(link==null || link.conflicted || stream==null || child==null
                || child<0 || child>=link.childCount) {
            selectedReadRejected++;
            return false;
        }
        Object former=link.selectedStream.get();
        if(former!=null && former!=stream) {
            link.conflicted=true;
            selectedStreamConflicts++;
            return false;
        }
        if(link.selectedChild>=0 && link.selectedChild!=child.intValue()) {
            link.conflicted=true;
            selectedStreamConflicts++;
            return false;
        }
        if(former==null) {
            link.selectedStream=new WeakReference<>(stream);
            selectedStreamBound++;
        }
        return streamChildSelected(period,child);
    }

    /**
     * Called AFTER the unchanged selected concrete SampleStream.readData.
     * This observes Exo read statuses only. -4 MAY BE EOS or metadata;
     * neither status proves audio bytes, renderer consumption or decoder.
     */
    public synchronized void streamReadReturned(Object selectedStream,
            int readReturn) {
        if(readReturn!=-4 && readReturn!=-5)return;
        if(selectedStream==null){selectedReadRejected++;return;}
        PeriodLink match=null;
        for(int i=periods.size()-1;i>=0;i--) {
            PeriodLink link=periods.get(i);
            if(link.selectedStream.get()!=selectedStream)continue;
            if(match!=null) {
                selectedReadRejected++;
                return;
            }
            match=link;
        }
        if(match==null || match.conflicted || match.selectedChild<0
                || match.selectedChild>=match.childCount
                || match.composite.get()==null
                || currentSource.originalEpochForComposite(
                        match.composite.get())!=match.sourceEpoch
                || !currentSource.isVerifiedComposite(match.composite.get())) {
            selectedReadRejected++;
            return;
        }
        match.originalReadStatuses++;
        if(readReturn==-4)selectedReadBufferStatus++;
        else selectedReadFormatStatus++;
    }

    public static final class OriginalChildSelection {
        public final Object composite,originalCompositePeriod;
        public final int innerChildIndex;
        private OriginalChildSelection(
                Object composite,Object period,int index) {
            this.composite=composite;
            this.originalCompositePeriod=period;
            this.innerChildIndex=index;
        }
    }

    /**
     * Unique verified Gdj/Ledj selected SampleStream with a readData status,
     * not proven non-EOS audio. This is the dynamic INNER child index only.
     */
    public synchronized OriginalChildSelection uniqueCurrentChildWithReadStatus() {
        PeriodLink match=null;
        for(PeriodLink link:periods) {
            Object composite=link.composite.get();
            if(composite==null || link.period.get()==null || link.conflicted
                    || link.selectedChild<0
                    || link.selectedChild>=link.childCount
                    || link.selectedStream.get()==null
                    || link.originalReadStatuses<=0
                    || currentSource.originalEpochForComposite(composite)
                       !=link.sourceEpoch
                    || !currentSource.isVerifiedComposite(composite))continue;
            if(match!=null)return null;
            match=link;
        }
        return match==null?null:new OriginalChildSelection(
                match.composite.get(),match.period.get(),match.selectedChild);
    }

    /**
     * A single verified Gdj period has an original selected SampleStream
     * mapped to INNER child 0 and an observed original readData status.
     * Not sufficient to claim audio/decoder: -4 may be EOS and different
     * media-periods cannot be conflated.
     */
    public synchronized Object uniqueCurrentChildZeroCompositeWithReadStatus() {
        Object found=null;
        int matches=0;
        for(PeriodLink link:periods) {
            Object composite=link.composite.get();
            if(composite==null || link.period.get()==null
                    || link.conflicted || link.selectedChild!=0
                    || link.selectedStream.get()==null
                    || link.originalReadStatuses<=0
                    || currentSource.originalEpochForComposite(composite)
                        !=link.sourceEpoch
                    || !currentSource.isVerifiedComposite(composite))
                continue;
            if(++matches>1)return null;
            found=composite;
        }
        return matches==1?found:null;
    }

    private PeriodLink find(Object period) {
        if(period==null)return null;
        PeriodLink found=null;
        for(int i=periods.size()-1;i>=0;i--) {
            PeriodLink link=periods.get(i);
            if(link.period.get()==null || link.composite.get()==null) {
                periods.remove(i);
                continue;
            }
            if(link.period.get()==period) {
                if(found!=null)return null;
                found=link;
            }
        }
        return found;
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(periodBound,periodRejected,periodAmbiguous,
                selectedChildStructural,selectedChildCurrent,
                selectedChildRejected,selectedChildConflict,
                selectedStreamBound,selectedStreamConflicts,
                selectedReadBufferStatus,selectedReadFormatStatus,
                selectedReadRejected);
    }

    public static final class Snapshot {
        public final int periodBound,periodRejected,periodAmbiguous;
        public final int selectedChildStructural,selectedChildCurrent,
                selectedChildRejected,selectedChildConflict;
        public final int selectedStreamBound,selectedStreamConflicts,
                selectedReadBufferStatus,selectedReadFormatStatus,
                selectedReadRejected;
        private Snapshot(int b,int r,int a,int s,int c,int sr,int conflict,
                int streamBound,int streamConflicts,int bufferStatus,
                int formatStatus,int readRejected) {
            periodBound=b;
            periodRejected=r;
            periodAmbiguous=a;
            selectedChildStructural=s;
            selectedChildCurrent=c;
            selectedChildRejected=sr;
            selectedChildConflict=conflict;
            selectedStreamBound=streamBound;
            selectedStreamConflicts=streamConflicts;
            selectedReadBufferStatus=bufferStatus;
            selectedReadFormatStatus=formatStatus;
            selectedReadRejected=readRejected;
        }
    }
}
