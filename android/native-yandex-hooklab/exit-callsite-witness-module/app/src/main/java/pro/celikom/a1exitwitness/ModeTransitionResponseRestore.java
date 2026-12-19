package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * A1-478 reversible, bounded Stop-only revocation.
 *
 * The GOLDEN FileInfo patcher already snapshots the original vendor fields and
 * restores ONLY still-exact owner-patched objects. Retain weak references to
 * successful response bodies so explicit Stop can call that existing safe
 * restoration immediately, rather than only when the vendor reissues a DTO.
 *
 * No player, source, queue, audio URL or vendor cache is directly touched.
 * Never retains track IDs, URIs or audio bytes.
 */
final class ModeTransitionResponseRestore {
    private static final int MAX_RETAINED_BODIES=64;
    private final ArrayDeque<WeakReference<Object>> pending=new ArrayDeque<>();

    synchronized void noteSuccessfulPatch(Object body) {
        if(body==null)return;
        for(Iterator<WeakReference<Object>> it=pending.iterator();it.hasNext();) {
            Object present=it.next().get();
            if(present==null)it.remove();
            else if(present==body)return; // same DTO can be repatched safely
        }
        if(pending.size()>=MAX_RETAINED_BODIES)pending.removeFirst();
        pending.addLast(new WeakReference<>(body));
    }

    /**
     * Called on the owner's *explicit Stop* after mode/epoch are revoked.
     * Each body is restored only through the GOLDEN identity+field guard.
     * On a supplier-owned DTO that changed independently, it does nothing.
     */
    synchronized int restoreAtStop() {
        int restored=0;
        while(!pending.isEmpty()) {
            Object body=pending.removeFirst().get();
            if(body==null)continue;
            try {
                restored+=CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body);
            } catch(Throwable ignored) {
                // A failed observation cannot interrupt or reverse Stop.
            }
        }
        return restored;
    }
}
