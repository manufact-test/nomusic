package pro.celikom.yandex.nativehooklab;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Passive #170 original Factory -> Q9j -> child0 source lineage.
 * This is only object identity evidence, never authority to mutate playback.
 * In particular, the original Lal8.f builder call does not itself prove a
 * decoder-selected child, Album, grant, or an active DataSource.
 */
public final class NativeFactorySourceLineageWitness {
    private static final int CAPACITY=24;

    private static final class Builder {
        final WeakReference<Object> factory,provider;
        Builder(Object factory,Object provider) {
            this.factory=new WeakReference<>(factory);
            this.provider=new WeakReference<>(provider);
        }
    }

    private static final class Child {
        final WeakReference<Object> factory,provider,item,child;
        WeakReference<Object> composite=new WeakReference<>(null);
        boolean conflicted;
        Child(Object factory,Object provider,Object item,Object child) {
            this.factory=new WeakReference<>(factory);
            this.provider=new WeakReference<>(provider);
            this.item=new WeakReference<>(item);
            this.child=new WeakReference<>(child);
        }
    }

    private final List<Builder> builders=new ArrayList<>();
    private final List<Child> children=new ArrayList<>();
    // Permanent deny for any provider observed with two different factories.
    // Bound weak references avoid retaining the original player indefinitely.
    private final List<WeakReference<Object>> conflictedProviders=new ArrayList<>();
    // Never age out a LIVE conflict and later reapprove its ambiguous Factory.
    // Once the bounded conflict identity registry fills, deny this witness
    // permanently instead of silently evicting an unsafe historical identity.
    private boolean conflictCapacityExhausted;

    private boolean poisoned(Object provider) {
        if(conflictCapacityExhausted)return true;
        for(int i=conflictedProviders.size()-1;i>=0;i--) {
            Object value=conflictedProviders.get(i).get();
            if(value==null)conflictedProviders.remove(i);
            else if(value==provider)return true;
        }
        return false;
    }

    private static <T> void appendBounded(List<T> entries,T value) {
        if(entries.size()>=CAPACITY)entries.remove(0);
        entries.add(value);
    }

    /** Called only AFTER original Lal8.f returned without mutation. */
    public synchronized void builderReturned(Object originalFactory,Object provider) {
        if(originalFactory==null || provider==null || poisoned(provider))return;
        // A reused provider must never silently change its original Factory.
        for(Builder b:builders) {
            if(b.provider.get()==provider) {
                if(b.factory.get()==originalFactory)return;
                // Ambiguous provider identity is irrevocably ineligible:
                // clear related candidates and do not silently relink.
                for(Child c:children)if(c.provider.get()==provider)c.conflicted=true;
                if(conflictedProviders.size()>=CAPACITY)
                    conflictCapacityExhausted=true;
                else conflictedProviders.add(new WeakReference<>(provider));
                return;
            }
        }
        appendBounded(builders,new Builder(originalFactory,provider));
    }

    /**
     * Called AFTER the exact concrete Q9j.c(Wzi) original implementation.
     * This is a child candidate; it is NOT automatically Gdj child0.
     */
    public synchronized void childCreated(Object provider,Object item,Object child) {
        if(provider==null || item==null || child==null
                || poisoned(provider))return;
        Object factory=null;
        int matches=0;
        for(Builder b:builders) {
            if(b.provider.get()!=provider)continue;
            Object old=b.factory.get();
            if(old==null)return;
            factory=old;matches++;
        }
        if(matches!=1)return;
        for(Child c:children) {
            if(c.child.get()==child) {
                // A second creation/reused child object cannot prove which
                // original invocation owns the selected composite.
                c.conflicted=true;
                return;
            }
        }
        appendBounded(children,new Child(factory,provider,item,child));
    }

    /** Original Lal8.c returned Gdj with a uniquely typed original child[0]. */
    public synchronized void compositeReturned(Object composite,Object childZero) {
        if(composite==null || childZero==null)return;
        Child match=null;
        for(Child c:children) {
            if(c.child.get()!=childZero)continue;
            if(match!=null) {
                match.conflicted=true;c.conflicted=true;return;
            }
            match=c;
        }
        if(match==null || match.conflicted)return;
        Object previous=match.composite.get();
        if(previous!=null && previous!=composite)match.conflicted=true;
        else match.composite=new WeakReference<>(composite);
    }

    /**
     * The same original Factory may be considered only when the actually
     * selected ORIGINAL queue/Gdj proof still holds, the original Q9j.c item
     * is the Gdj timeline item and its return is the exact Gdj child0 object.
     * No equals(), URI/title, or approximate class-name matching.
     */
    /**
     * A bounded same-original-Factory CANDIDATE bridge:
     * Lal8.f(Kc6/Le48) -> Q9j.c -> Gdj child0 AND selected Ledj.a
     * child0 SampleStream readData status AND one Kg8 created/open/read by
     * the SAME Kc6 object. The last relationship is FACTORY-SCOPED ONLY.
     * It does NOT prove that this Kg8 fed that SampleStream or a decoder.
     * Never use this observation as a replacement/admission credential.
     */
    public synchronized Object factoryScopedPositiveReadCandidate(
            NativeCurrentSourceIdentityWitness original,
            NativeActiveChildSelectionWitness selected,
            NativeKc6ReadWitness dataSources) {
        if(original==null || selected==null || dataSources==null)return null;
        Object composite=selected.uniqueCurrentChildZeroCompositeWithReadStatus();
        if(composite==null)return null;
        Child match=null;
        for(Child child:children) {
            if(child.composite.get()!=composite)continue;
            if(match!=null)return null;
            match=child;
        }
        if(match==null || match.conflicted || match.child.get()==null
                || match.factory.get()==null || match.provider.get()==null
                || poisoned(match.provider.get())
                || !original.isVerifiedTimelineItem(composite,match.item.get()))
            return null;
        return dataSources.uniqueFactoryScopedPositiveReadCandidate(
                match.factory.get());
    }

    public synchronized Object originalFactoryForSelected(
            NativeCurrentSourceIdentityWitness witness,
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
            Object queueItem,Object timelineItem,Object composite,Object childZero) {
        if(witness==null || proof==null || queueItem==null
                || timelineItem==null || composite==null || childZero==null
                || !proof.sameOriginalQueueAndSource(queueItem,composite)
                || !proof.sameOriginalTimelineItem(timelineItem)
                || !witness.stillVerified(proof))return null;
        Object factory=null;
        int matches=0;
        for(Child c:children) {
            if(c.composite.get()!=composite || c.child.get()!=childZero)
                continue;
            if(c.conflicted || c.item.get()!=timelineItem
                    || c.provider.get()==null || c.factory.get()==null
                    || poisoned(c.provider.get()))return null;
            factory=c.factory.get();
            matches++;
        }
        return matches==1?factory:null;
    }
}
