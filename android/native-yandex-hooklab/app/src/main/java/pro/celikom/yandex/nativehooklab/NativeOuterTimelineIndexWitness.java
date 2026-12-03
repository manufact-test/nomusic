package pro.celikom.yandex.nativehooklab;

/**
 * Passive #170 original Lavn.m -> Lxkw.d outer timeline child-index probe.
 * The outer timeline source index has no valid numeric correspondence to
 * the inner Gdj/Ledj SampleStream child index.
 */
public final class NativeOuterTimelineIndexWitness {
    public static final class Frame {
        final Frame parent;
        final Object owner,mapping;
        final int count;
        int calls,child=-1;
        boolean invalid;
        Frame(Frame parent,Object owner,Object mapping,int count) {
            this.parent=parent;this.owner=owner;this.mapping=mapping;this.count=count;
            invalid=parent!=null || owner==null ||
                    !(mapping instanceof int[]) || count<1 || count>128;
        }
    }

    private final ThreadLocal<Frame> active=new ThreadLocal<>();
    private int entered,selected,unavailable,ambiguous,nested,unscoped;

    public Frame begin(Object owner,Object mapping,int childCount) {
        Frame parent=active.get();
        if(parent!=null) {
            parent.invalid=true;
            nested++;
        }
        Frame frame=new Frame(parent,owner,mapping,childCount);
        active.set(frame);
        entered++;
        return frame;
    }

    /** Called AFTER exact original static Lxkw.d returns, no mutation. */
    public void indexReturned(Object actualMapping,int returned) {
        Frame frame=active.get();
        if(frame==null){unscoped++;return;}
        frame.calls++;
        if(frame.calls!=1 || frame.invalid
                || actualMapping!=frame.mapping
                || returned<0 || returned>=frame.count) {
            frame.invalid=true;
            ambiguous++;
            return;
        }
        frame.child=returned;
    }

    /** Original Lavn.m must return once, and its mapping may not be rebound. */
    public void finish(Frame frame,boolean returned,Object currentMapping,int childCount) {
        if(frame==null)return;
        try {
            if(active.get()!=frame || !returned || frame.invalid
                    || frame.calls!=1 || frame.child<0
                    || frame.mapping!=currentMapping || frame.count!=childCount) {
                unavailable++;
                return;
            }
            selected++;
        } finally {
            if(active.get()==frame) {
                if(frame.parent==null)active.remove();
                else active.set(frame.parent);
            }
        }
    }

    public Snapshot snapshot() {
        return new Snapshot(entered,selected,unavailable,ambiguous,nested,unscoped);
    }

    public static final class Snapshot {
        public final int entered,selected,unavailable,ambiguous,nested,unscoped;
        Snapshot(int entered,int selected,int unavailable,int ambiguous,
                int nested,int unscoped) {
            this.entered=entered;this.selected=selected;this.unavailable=unavailable;
            this.ambiguous=ambiguous;this.nested=nested;this.unscoped=unscoped;
        }
    }
}
