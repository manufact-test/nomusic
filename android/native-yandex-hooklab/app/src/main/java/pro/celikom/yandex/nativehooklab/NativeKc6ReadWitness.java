package pro.celikom.yandex.nativehooklab;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Read-only exact original Kc6.Factory->Kg8.DataSource I/O witness.
 * This only records the real factory product / mutable delegate / first
 * positive read on the SAME DataSource. It deliberately does not claim
 * this DataSource belongs to the active Ledj SampleStream or selected song.
 */
public final class NativeKc6ReadWitness {
    private static final int CAP=32;
    private static final class Link {
        final WeakReference<Object> source,factory;
        WeakReference<Object> current=new WeakReference<>(null);
        boolean opened,conflicted,positiveRead;
        Link(Object factory,Object source) {
            this.factory=new WeakReference<>(factory);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<Link> links=new ArrayList<>();
    private int factoryProducts,rejectedProducts,opens,positiveReads;
    private int rejects,delegateChanges,closed;
    private synchronized Link find(Object source) {
        Link exact=null;
        for(int i=links.size()-1;i>=0;i--) {
            Link item=links.get(i);
            Object sourceRef=item.source.get();
            if(sourceRef==null){links.remove(i);continue;}
            if(sourceRef==source) {
                if(exact!=null)return null; // duplicate ownership
                exact=item;
            }
        }
        return exact;
    }

    /** Called AFTER exact original Kc6.a() returns Kg8, not a proxy. */
    public synchronized void factoryCreated(Object factory,Object source) {
        if(factory==null || source==null || find(source)!=null
                || links.size()>=CAP) {
            rejectedProducts++;
            return;
        }
        links.add(new Link(factory,source));
        factoryProducts++;
    }

    /** Called only after original Kg8.b(DataSpec) returns normally. */
    public synchronized void opened(Object source,Object currentDelegate,
            Object originalBase) {
        Link link=find(source);
        if(link==null || link.conflicted
                || currentDelegate==null || originalBase==null) {
            rejects++;
            return;
        }
        if(link.opened) {
            link.conflicted=true;
            rejects++;
            return;
        }
        link.current=new WeakReference<>(currentDelegate);
        link.opened=true;
        opens++;
    }

    /** Positive bytes only after that same exact Kg8 and delegate open. */
    public synchronized void read(Object source,Object delegate,int bytes) {
        if(bytes<=0)return;
        Link link=find(source);
        if(link==null || link.conflicted || !link.opened
                || delegate==null || link.current.get()==null) {
            rejects++;
            return;
        }
        if(link.current.get()!=delegate) {
            link.conflicted=true;
            delegateChanges++;
            return;
        }
        link.positiveRead=true;
        positiveReads++;
    }

    /**
     * Exactly one live original Kg8 created by this SAME Kc6/Le48 Factory,
     * opened under one stable delegate and positively read. Merely a
     * factory-scoped CANDIDATE: the publisher may prefetch with this Factory.
     * Multiple Kg8 objects for one factory are unassignable even if one
     * happened to read; never pick a "last active" data source.
     */
    public synchronized Object uniqueFactoryScopedPositiveReadCandidate(
            Object exactFactory) {
        if(exactFactory==null)return null;
        Link match=null;
        int seen=0;
        for(Link link:links) {
            if(link.factory.get()!=exactFactory)continue;
            if(++seen>1)return null;
            match=link;
        }
        return match!=null && !match.conflicted && match.opened
                && match.positiveRead && match.current.get()!=null
                ?match.source.get():null;
    }

    /**
     * Strict reference-equality join for an ORIGINAL Kg8 found inside an
     * exact selected child period's typed original DataSource field. Unlike
     * factory-only candidate selection, multiple prefetch products are fine:
     * this checks the actual period-held object, not "last" or "first".
     * Still not codec/renderer or non-EOS proof.
     */
    public synchronized boolean exactPeriodSourceHadPositiveRead(
            Object exactFactory,Object exactSource) {
        if(exactFactory==null || exactSource==null)return false;
        Link link=find(exactSource);
        return link!=null && !link.conflicted && link.opened
                && link.positiveRead && link.current.get()!=null
                && link.factory.get()==exactFactory;
    }

    /** Original close is not evidence that audio played. */
    public synchronized void closed(Object source) {
        Link link=find(source);
        if(link==null)return;
        link.opened=false;
        link.positiveRead=false;
        link.current=new WeakReference<>(null);
        closed++;
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(factoryProducts,rejectedProducts,opens,positiveReads,
                rejects,delegateChanges,closed);
    }
    public static final class Snapshot {
        public final int factoryProducts,rejectedProducts,opens,positiveReads;
        public final int rejects,delegateChanges,closed;
        Snapshot(int products,int rejected,int opens,int reads,int rejects,
                int changes,int closed) {
            factoryProducts=products;rejectedProducts=rejected;this.opens=opens;
            positiveReads=reads;this.rejects=rejects;delegateChanges=changes;
            this.closed=closed;
        }
    }
}
