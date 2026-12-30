package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Bounded weak handoff from the signed MediaItem producer to later async
 * FileInfo/MediaSession callbacks. Resolution requires the exact same object
 * to be independently present in the existing live renderer source witness.
 */
final class MediaItemProducerWitnessRegistry {
    static final int MAX_LINKS=32;
    static final long TTL_MS=30000L;

    static final class Witness {
        final Object mediaItem;
        final long ownerEpoch,callSequence,capturedAtMs;
        Witness(Object mediaItem,long ownerEpoch,long callSequence,long capturedAtMs) {
            this.mediaItem=mediaItem;
            this.ownerEpoch=ownerEpoch;
            this.callSequence=callSequence;
            this.capturedAtMs=capturedAtMs;
        }
    }

    private static final class Link {
        final WeakReference<Object> mediaItem;
        final long ownerEpoch,callSequence,capturedAtMs;
        boolean conflicted;
        Link(Object mediaItem,long ownerEpoch,long callSequence,long capturedAtMs) {
            this.mediaItem=new WeakReference<>(mediaItem);
            this.ownerEpoch=ownerEpoch;
            this.callSequence=callSequence;
            this.capturedAtMs=capturedAtMs;
        }
    }

    private final ArrayList<Link> links=new ArrayList<>();

    synchronized boolean remember(Object mediaItem,long ownerEpoch,
            long callSequence,long nowMs) {
        if(mediaItem==null || ownerEpoch<0L || callSequence<=0L || nowMs<0L)
            return false;
        prune(nowMs,ownerEpoch);
        for(Link link:links) {
            if(link.mediaItem.get()!=mediaItem)continue;
            if(link.conflicted || link.ownerEpoch!=ownerEpoch)return false;
            // Re-observing the same object in the same owner epoch is still
            // one exact identity; preserve its original positive call sequence.
            return true;
        }
        if(links.size()>=MAX_LINKS)links.remove(0);
        links.add(new Link(mediaItem,ownerEpoch,callSequence,nowMs));
        return true;
    }

    synchronized Witness findExact(Object currentMediaItem,long ownerEpoch,long nowMs) {
        if(currentMediaItem==null || ownerEpoch<0L || nowMs<0L)return null;
        prune(nowMs,ownerEpoch);
        Link selected=null;
        for(Link link:links) {
            if(link.mediaItem.get()!=currentMediaItem)continue;
            if(link.conflicted || link.ownerEpoch!=ownerEpoch)return null;
            if(selected!=null) {
                selected.conflicted=true;
                link.conflicted=true;
                return null;
            }
            selected=link;
        }
        return selected==null?null:new Witness(currentMediaItem,selected.ownerEpoch,
            selected.callSequence,selected.capturedAtMs);
    }

    private void prune(long nowMs,long ownerEpoch) {
        for(int i=links.size()-1;i>=0;i--) {
            Link link=links.get(i);
            long age=nowMs-link.capturedAtMs;
            if(link.mediaItem.get()==null || age<0L || age>TTL_MS
                    || link.ownerEpoch!=ownerEpoch)
                links.remove(i);
        }
    }
}
