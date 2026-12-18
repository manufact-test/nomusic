package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A1-451: strictly diagnostic original FileInfo response URL -> FIRST DataSource
 * open match. This code NEVER patches DTO, replaces a source, or grants audio.
 *
 * It tests a different early/late handoff than the failed current-only
 * Track/Album/Edition/Period selector. A same-URL observation is just the
 * existence of an original transport join, NOT proof of future/first-open or
 * codec compatibility. Never export URLs, TrackId, session or identity hashes.
 */
final class NativeOriginalFileInfoUrlOpenWitness {
    static final long TTL_MS=120000L;
    static final int MAX_TICKETS=48, MAX_URLS_PER_RESPONSE=16;
    static final int MAX_SEEN_SOURCES=128;

    private static final class Ticket {
        final String publisherTrackId;
        final ArrayList<String> originalUrls;
        final long epoch, capturedAtMs;
        final boolean ownerWasEnabled;
        Ticket(String trackId,List<String> urls,long generation,long atMs,
               boolean enabled) {
            publisherTrackId=trackId;
            originalUrls=new ArrayList<>(urls);
            epoch=generation;
            capturedAtMs=atMs;
            ownerWasEnabled=enabled;
        }
    }

    private final ArrayList<Ticket> tickets=new ArrayList<>();
    private final ArrayList<WeakReference<Object>> seenOpenSources=new ArrayList<>();
    private boolean seenSaturated;

    static boolean acceptableOriginalUrl(String text) {
        if(text==null || text.isEmpty() || text.length()>4096)return false;
        try {
            URI uri=new URI(text);
            String scheme=uri.getScheme();
            return uri.isAbsolute()
                && ("https".equalsIgnoreCase(scheme)
                    || "http".equalsIgnoreCase(scheme))
                && uri.getHost()!=null && !uri.getHost().isEmpty()
                && uri.getRawUserInfo()==null && uri.getRawFragment()==null;
        }catch(Exception invalid) {return false;}
    }

    /**
     * Called on the exact signed original Retrofit @Query(trackId) response
     * only, BEFORE any CELIKOM DTO patch. Original URL strings remain in RAM.
     * Disabled owner epoch is preserved through Start, not through next Stop.
     */
    synchronized String observeOriginalFileInfo(
            String trackId,List<String> urls,boolean exactOriginalRequest,
            int httpStatus,long ownerEpoch,boolean ownerEnabled,long nowMs) {
        if(!exactOriginalRequest || trackId==null
                || !trackId.matches("[1-9][0-9]{0,17}")
                || httpStatus<200 || httpStatus>=300
                || ownerEpoch<0L || nowMs<0L)
            return "RESPONSE_NOT_ATTESTED";
        if(urls==null || urls.isEmpty() || urls.size()>MAX_URLS_PER_RESPONSE)
            return "ORIGINAL_URLS_UNAVAILABLE";
        Set<String> unique=new HashSet<>();
        for(String url:urls)
            if(!acceptableOriginalUrl(url) || !unique.add(url))
                return "ORIGINAL_URLS_INVALID_OR_DUPLICATED";
        prune(nowMs);
        if(tickets.size()>=MAX_TICKETS)
            return "TICKETS_SATURATED";
        tickets.add(new Ticket(trackId,urls,ownerEpoch,nowMs,ownerEnabled));
        return ownerEnabled?"ORIGINAL_URLS_CAPTURED_WHILE_START"
            :"ORIGINAL_URLS_CAPTURED_WHILE_STOP";
    }

    private void prune(long now) {
        // Never allow a stale ticket to become a positive candidate.
        for(int i=tickets.size()-1;i>=0;i--) {
            Ticket ticket=tickets.get(i);
            if(now<ticket.capturedAtMs || now-ticket.capturedAtMs>TTL_MS)
                tickets.remove(i);
        }
        // Already-observed sources must remain terminally consumed. If
        // weak-ref ledger saturates, fail closed for EVERY subsequent open.
        for(int i=seenOpenSources.size()-1;i>=0;i--)
            if(seenOpenSources.get(i).get()==null)
                seenOpenSources.remove(i);
    }

    /** Called BEFORE original DataSource.open; returns a safe status only. */
    synchronized String observeOriginalFirstOpen(
            Object exactDataSource,String originalDataSpecUri,
            long ownerEpoch,boolean ownerEnabled,long nowMs) {
        if(exactDataSource==null || nowMs<0L)
            return "SOURCE_UNAVAILABLE";
        prune(nowMs);
        if(seenSaturated)return "FIRST_OPEN_LEDGER_SATURATED";
        for(WeakReference<Object> ref:seenOpenSources)
            if(ref.get()==exactDataSource)return "SOURCE_ALREADY_OPEN_ATTEMPTED";
        if(seenOpenSources.size()>=MAX_SEEN_SOURCES) {
            seenSaturated=true;
            return "FIRST_OPEN_LEDGER_SATURATED";
        }
        seenOpenSources.add(new WeakReference<>(exactDataSource));
        if(!acceptableOriginalUrl(originalDataSpecUri))
            return "FIRST_OPEN_URI_UNAVAILABLE";
        if(ownerEpoch<0L)return "OWNER_EPOCH_UNAVAILABLE";
        int eligibleMatch=0;
        int otherEpochMatch=0;
        int sameEpochStartCaptureMatch=0;
        for(Ticket ticket:tickets) {
            if(!ticket.originalUrls.contains(originalDataSpecUri))continue;
            if(ticket.epoch!=ownerEpoch) {
                otherEpochMatch++;
                continue;
            }
            if(ticket.ownerWasEnabled) {
                sameEpochStartCaptureMatch++;
                continue;
            }
            eligibleMatch++;
        }
        if(otherEpochMatch>0)return "STALE_EPOCH_ORIGINAL_URL_COLLISION";
        if(eligibleMatch>1)return "AMBIGUOUS_ORIGINAL_URL";
        if(eligibleMatch==0) {
            return sameEpochStartCaptureMatch>0
                ?"START_ERA_ORIGINAL_URL_ONLY"
                :"ORIGINAL_URL_NO_EXACT_MATCH";
        }
        if(sameEpochStartCaptureMatch>0)
            return "START_STOP_URL_COLLISION";
        return ownerEnabled
            ?"STOP_FILEINFO_TO_START_FIRST_OPEN_URI_MATCH"
            :"STOP_FILEINFO_TO_STOP_FIRST_OPEN_URI_MATCH";
    }
}
