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
        boolean conflicted;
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
                selectedChildRejected,selectedChildConflict);
    }

    public static final class Snapshot {
        public final int periodBound,periodRejected,periodAmbiguous;
        public final int selectedChildStructural,selectedChildCurrent,
                selectedChildRejected,selectedChildConflict;
        private Snapshot(int b,int r,int a,int s,int c,int sr,int conflict) {
            periodBound=b;
            periodRejected=r;
            periodAmbiguous=a;
            selectedChildStructural=s;
            selectedChildCurrent=c;
            selectedChildRejected=sr;
            selectedChildConflict=conflict;
        }
    }
}
