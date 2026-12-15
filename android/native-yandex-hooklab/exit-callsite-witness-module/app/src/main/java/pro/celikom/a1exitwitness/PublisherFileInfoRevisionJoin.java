package pro.celikom.a1exitwitness;

import java.util.List;

/**
 * Read-only, exact-identity join for one existing FileInfo Request.
 * A MATCH requires both independent proof legs and a live current source.
 * This class never mutates NativeCurrentSong or authorizes a publisher ID.
 */
final class PublisherFileInfoRevisionJoin {
    static final String MATCH="MATCH";
    static final String UNAVAILABLE="UNAVAILABLE";
    static final String DIFFERENT="DIFFERENT";
    static final String STALE="STALE";
    static final String AMBIGUOUS="AMBIGUOUS";
    static final String PREFETCH="PREFETCH";

    static final class Context {
        final Object selectedSession;
        final long ownerEpoch,metadataSequence,songRevision;
        final long callbackSequence,metadataCallbackSequence;
        final boolean controllerTokenAvailable,controllerTokenMatches;
        final boolean metadataRevisionProven,sourceMediaItemProven,sourcePeriodLive;
        final Object track,wrapper,album,source,mediaItem,periodId;
        final long sourceGeneration;

        Context(Object selectedSession,long ownerEpoch,long metadataSequence,
                long songRevision,long callbackSequence,long metadataCallbackSequence,
                boolean controllerTokenAvailable,boolean controllerTokenMatches,
                boolean metadataRevisionProven,boolean sourceMediaItemProven,
                boolean sourcePeriodLive,Object track,Object wrapper,Object album,
                Object source,Object mediaItem,long sourceGeneration,Object periodId) {
            this.selectedSession=selectedSession;
            this.ownerEpoch=ownerEpoch;
            this.metadataSequence=metadataSequence;
            this.songRevision=songRevision;
            this.callbackSequence=callbackSequence;
            this.metadataCallbackSequence=metadataCallbackSequence;
            this.controllerTokenAvailable=controllerTokenAvailable;
            this.controllerTokenMatches=controllerTokenMatches;
            this.metadataRevisionProven=metadataRevisionProven;
            this.sourceMediaItemProven=sourceMediaItemProven;
            this.sourcePeriodLive=sourcePeriodLive;
            this.track=track;
            this.wrapper=wrapper;
            this.album=album;
            this.source=source;
            this.mediaItem=mediaItem;
            this.sourceGeneration=sourceGeneration;
            this.periodId=periodId;
        }
    }

    static final class Candidate {
        final String creatorTrackId;
        final Object track,wrapper,album,source,mediaItem,periodId;
        final long sourceGeneration;
        final boolean creatorOwnerAtBirth,creatorFileInfoSemanticProven;
        final boolean sourceLinkExact,mediaItemLinkExact,conflicted;

        Candidate(String creatorTrackId,Object track,Object wrapper,Object album,
                Object source,Object mediaItem,long sourceGeneration,Object periodId,
                boolean creatorOwnerAtBirth,boolean creatorFileInfoSemanticProven,
                boolean sourceLinkExact,boolean mediaItemLinkExact,boolean conflicted) {
            this.creatorTrackId=creatorTrackId;
            this.track=track;
            this.wrapper=wrapper;
            this.album=album;
            this.source=source;
            this.mediaItem=mediaItem;
            this.sourceGeneration=sourceGeneration;
            this.periodId=periodId;
            this.creatorOwnerAtBirth=creatorOwnerAtBirth;
            this.creatorFileInfoSemanticProven=creatorFileInfoSemanticProven;
            this.sourceLinkExact=sourceLinkExact;
            this.mediaItemLinkExact=mediaItemLinkExact;
            this.conflicted=conflicted;
        }
    }

    private PublisherFileInfoRevisionJoin() {}

    static String evaluate(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            Context context,List<Candidate> candidates) {
        if(request==null||context==null)return UNAVAILABLE;
        if(request.responseCorrelationConflicted)return UNAVAILABLE;
        Object requestSession=request.mediaSession==null?null:request.mediaSession.get();
        if(requestSession==null||context.selectedSession==null)return UNAVAILABLE;
        if(requestSession!=context.selectedSession)return DIFFERENT;
        if(request.prefetchProven)return PREFETCH;
        if(request.ownerEpoch!=context.ownerEpoch
                ||request.metadataSequence!=context.metadataSequence
                ||request.songRevision!=context.songRevision
                ||request.metadataCallbackSequence!=context.metadataCallbackSequence
                ||request.callbackSequence!=context.callbackSequence)
            return STALE;
        if(request.ownerEpoch<0L||request.metadataSequence<=0L
                ||request.songRevision<0L||request.callbackSequence<=0L
                ||request.metadataCallbackSequence<=0L)
            return UNAVAILABLE;
        if(!context.controllerTokenAvailable)return UNAVAILABLE;
        if(!context.controllerTokenMatches)return DIFFERENT;
        if(!context.metadataRevisionProven||!context.sourceMediaItemProven
                ||!context.sourcePeriodLive)return UNAVAILABLE;
        if(context.track==null||context.wrapper==null||context.album==null
                ||context.source==null||context.mediaItem==null
                ||context.periodId==null||context.sourceGeneration<0L)
            return UNAVAILABLE;
        if(candidates==null)return UNAVAILABLE;

        Candidate selected=null;
        int matches=0;
        for(Candidate candidate:candidates) {
            if(candidate==null||candidate.creatorTrackId==null
                    ||!candidate.creatorTrackId.equals(request.publisherTrackId))continue;
            matches++;
            if(matches>1)return AMBIGUOUS;
            selected=candidate;
        }
        if(selected==null)return UNAVAILABLE;
        if(selected.conflicted||!selected.creatorOwnerAtBirth)return DIFFERENT;
        // tCa(String) creator key is not a generic Publisher Track ID without
        // a separate signed-original semantic join to FileInfo @Query(trackId).
        if(!selected.creatorFileInfoSemanticProven
                ||!hasExactMediaItemWitness(request,selected.mediaItem))
            return UNAVAILABLE;
        if(selected.track==null||selected.wrapper==null||selected.album==null
                ||selected.source==null||selected.mediaItem==null
                ||selected.periodId==null||selected.sourceGeneration<0L)
            return UNAVAILABLE;
        if(selected.track!=context.track||selected.wrapper!=context.wrapper
                ||selected.album!=context.album||selected.source!=context.source
                ||selected.mediaItem!=context.mediaItem)
            return DIFFERENT;
        if(selected.sourceGeneration!=context.sourceGeneration
                ||selected.periodId!=context.periodId)return STALE;
        if(!selected.sourceLinkExact||!selected.mediaItemLinkExact)return UNAVAILABLE;
        return MATCH;
    }

    /**
     * The exact FileInfo @Query(trackId) request must carry the same MediaItem
     * reference from the signed MediaItem-session producer call frame that is
     * independently linked to the original Track/creator source. This is a
     * runtime identity witness, not callback timing or value proximity.
     */
    static boolean hasExactMediaItemWitness(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            Object expectedMediaItem) {
        return request!=null && expectedMediaItem!=null
            &&request.mediaItem!=null
            &&request.mediaItem.get()==expectedMediaItem
            &&!request.mediaItemConflicted
            &&request.mediaItemOwnerEpoch>=0L
            &&request.mediaItemOwnerEpoch==request.ownerEpoch
            &&request.mediaItemCallSequence>0L;
    }

    /** Framework Token.equals() semantics: UID plus Binder endpoint, not object identity. */
    static boolean sameSessionToken(Object controllerToken,Object selectedSessionToken) {
        return controllerToken!=null&&selectedSessionToken!=null
            &&controllerToken.equals(selectedSessionToken);
    }

    /** Local app-process reuse only. Never use this across a Binder/Parcel boundary. */
    static boolean sameLocalMetadataReference(Object readback,Object setterCandidate) {
        return readback!=null&&readback==setterCandidate;
    }

    /** Exact same-process MediaController readback -> selected MediaSession setter edge. */
    static boolean matchesMetadataReadback(
            Object controllerToken,Object selectedSessionToken,
            Object readbackSession,Object setterSession,
            Object readbackMetadata,Object setterCandidate,
            long readbackOwnerEpoch,long currentOwnerEpoch,
            long readbackMetadataSequence,long currentMetadataSequence,
            long readbackSongRevision,long currentSongRevision,
            long readbackMetadataCallbackSequence,long currentMetadataCallbackSequence,
            boolean selected,boolean active) {
        return selected&&active
            &&readbackSession!=null&&readbackSession==setterSession
            &&sameSessionToken(controllerToken,selectedSessionToken)
            &&sameLocalMetadataReference(readbackMetadata,setterCandidate)
            &&readbackOwnerEpoch>=0L&&readbackOwnerEpoch==currentOwnerEpoch
            &&readbackMetadataSequence>0L
            &&readbackMetadataSequence==currentMetadataSequence
            &&readbackSongRevision>=0L&&readbackSongRevision==currentSongRevision
            &&readbackMetadataCallbackSequence>0L
            &&readbackMetadataCallbackSequence==currentMetadataCallbackSequence;
    }

    /** Revalidation of a previously proven readback/setter receipt at bind time. */
    static boolean matchesMetadataRevisionReceipt(
            Object witnessSession,Object selectedSession,
            Object witnessToken,Object selectedToken,
            long witnessOwnerEpoch,long currentOwnerEpoch,
            long witnessMetadataSequence,long currentMetadataSequence,
            long witnessSongRevision,long currentSongRevision,
            long witnessMetadataCallbackSequence,long currentMetadataCallbackSequence,
            boolean selected,boolean active,boolean metadataObjectAvailable) {
        return selected&&active&&metadataObjectAvailable
            &&witnessSession!=null&&witnessSession==selectedSession
            &&sameSessionToken(witnessToken,selectedToken)
            &&witnessOwnerEpoch>=0L&&witnessOwnerEpoch==currentOwnerEpoch
            &&witnessMetadataSequence>0L
            &&witnessMetadataSequence==currentMetadataSequence
            &&witnessSongRevision>=0L&&witnessSongRevision==currentSongRevision
            &&witnessMetadataCallbackSequence>0L
            &&witnessMetadataCallbackSequence==currentMetadataCallbackSequence;
    }
}
