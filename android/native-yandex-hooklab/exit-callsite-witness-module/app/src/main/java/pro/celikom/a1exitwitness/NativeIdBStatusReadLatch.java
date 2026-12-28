package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;

/**
 * A1-582. Read-only A1-513 exact-ID-B evidence, isolated from action proofs.
 * The renderer must have validated its exact selected child and signed issuer.
 * It survives only while the same song, owner and live renderer source persist.
 */
final class NativeIdBStatusReadLatch {
    private static final class Evidence {
        final String id;
        final long revision,ownerEpoch,setterEpoch;
        final WeakReference<Object> song,holder,source,wrapper,track,album;
        Evidence(String id,Object song,long revision,long ownerEpoch,long setterEpoch,
                Object[] owner) {
            this.id=id;this.revision=revision;this.ownerEpoch=ownerEpoch;
            this.setterEpoch=setterEpoch;
            this.song=new WeakReference<>(song);
            this.holder=new WeakReference<>(owner[7]);
            this.source=new WeakReference<>(owner[1]);
            this.wrapper=new WeakReference<>(owner[2]);
            this.track=new WeakReference<>(owner[3]);
            this.album=new WeakReference<>(owner[4]);
        }
        boolean matches(Object expectedSong,long expectedRevision,long expectedEpoch,
                Object[] owner) {
            return owner!=null&&owner.length>=8&&"MATCH".equals(owner[0])
                &&owner[7]!=null&&owner[1]!=null&&owner[2]!=null
                &&owner[3]!=null&&owner[4]!=null&&owner[5] instanceof Long
                &&song.get()==expectedSong&&expectedSong!=null
                &&revision==expectedRevision&&ownerEpoch==expectedEpoch
                &&holder.get()==owner[7]&&source.get()==owner[1]
                &&wrapper.get()==owner[2]&&track.get()==owner[3]
                &&album.get()==owner[4]
                &&((Long)owner[5]).longValue()==setterEpoch;
        }
    }

    /**
     * A1-583: source-first, read-only status proof.
     *
     * A renderer callback may occur while MediaSession still displays the old
     * song. Therefore these entries deliberately hold NO song or revision.
     * resolve() is allowed only with an independently bound FileInfo publisher
     * ID of the exact published MediaSession revision, never metadata text or
     * MediaSession's numeric id.
     */
    private static final int MAX_SOURCE_GENERATIONS=3;
    private static final class SourceEvidence {
        final String id;
        final long ownerEpoch,setterEpoch;
        final WeakReference<Object> holder,source,wrapper,track,album,item;
        boolean conflicted,verified,joinLogged,rejectLogged,retainLogged,switchLogged;

        SourceEvidence(String id,long ownerEpoch,long setterEpoch,
                Object[] owner,Object selectedItem) {
            this.id=id;this.ownerEpoch=ownerEpoch;this.setterEpoch=setterEpoch;
            holder=new WeakReference<>(owner[7]);
            source=new WeakReference<>(owner[1]);
            wrapper=new WeakReference<>(owner[2]);
            track=new WeakReference<>(owner[3]);
            album=new WeakReference<>(owner[4]);
            item=new WeakReference<>(selectedItem);
        }

        boolean matches(long epoch,Object[] owner) {
            return epoch==ownerEpoch&&validOwner(owner,setterEpoch)
                &&holder.get()!=null&&holder.get()==owner[7]
                &&source.get()!=null&&source.get()==owner[1]
                &&wrapper.get()!=null&&wrapper.get()==owner[2]
                &&track.get()!=null&&track.get()==owner[3]
                &&album.get()!=null&&album.get()==owner[4];
        }

        boolean sameGeneration(long epoch,Object[] owner) {
            return epoch==ownerEpoch&&validOwner(owner,setterEpoch)
                &&source.get()!=null&&source.get()==owner[1]
                &&setterEpoch==((Long)owner[5]).longValue();
        }
    }

    private final java.util.ArrayDeque<SourceEvidence> sourceEvidence=
        new java.util.ArrayDeque<>();
    private static final int MAX_TRANSITIONS=30;
    private final java.util.ArrayDeque<String> transitionRing=
        new java.util.ArrayDeque<>();
    private long transitionsRecorded,transitionsReported;

    private void note(String stage,SourceEvidence e) {
        if(e==null)return;
        // Never save public ID, account, original URL, token or title.
        String record=stage+"@e"+e.ownerEpoch+"s"+e.setterEpoch
            +"h"+Integer.toHexString(e.id.hashCode());
        transitionRing.addLast(record);
        while(transitionRing.size()>MAX_TRANSITIONS)transitionRing.removeFirst();
        transitionsRecorded++;
    }

    /**
     * A1-583: export one compact 30-transition ring after each new identity
     * event. This snapshot repeats the last transitions in the next source
     * generation, so even a bounded log tail has useful causal history.
     */
    synchronized String consumeCompactTransitionSummary() {
        if(transitionsRecorded==transitionsReported)return null;
        transitionsReported=transitionsRecorded;
        StringBuilder out=new StringBuilder("seq=").append(transitionsRecorded)
            .append(";ring_count=").append(transitionRing.size())
            .append(";entries=");
        for(String event:transitionRing) {
            if(out.charAt(out.length()-1)!='=')out.append(',');
            out.append(event);
        }
        return out.toString();
    }

    private static boolean validOwner(Object[] owner,long setterEpoch) {
        return owner!=null&&owner.length>=8&&"MATCH".equals(owner[0])
            &&owner[7]!=null&&owner[1]!=null&&owner[2]!=null
            &&owner[3]!=null&&owner[4]!=null&&owner[5] instanceof Long
            &&((Long)owner[5]).longValue()==setterEpoch;
    }

    synchronized boolean capture(String id,long ownerEpoch,long setterEpoch,
            Object[] owner,Object selectedMediaItem) {
        if(id==null||!id.matches("[1-9][0-9]{0,23}")
                ||ownerEpoch<0L||setterEpoch<0L||selectedMediaItem==null
                ||!validOwner(owner,setterEpoch))return false;
        java.util.Iterator<SourceEvidence> iterator=sourceEvidence.iterator();
        while(iterator.hasNext()) {
            SourceEvidence previous=iterator.next();
            if(previous.sameGeneration(ownerEpoch,owner)) {
                if(!previous.id.equals(id)||!previous.matches(ownerEpoch,owner)
                        ||(previous.item.get()!=null
                            &&previous.item.get()!=selectedMediaItem)) {
                    // Contradictory claims for the same source generation must
                    // never be silently replaced by the latest callback.
                    previous.conflicted=true;
                    previous.verified=false;
                    note("JOIN_REJECTED_CONFLICT",previous);
                    return false;
                }
                return false; // identical repeated evidence: no new wake
            }
        }
        SourceEvidence next=new SourceEvidence(
            id,ownerEpoch,setterEpoch,owner,selectedMediaItem);
        sourceEvidence.addFirst(next);
        note("SOURCE_PROOF_CAPTURED",next);
        note("SESSION_JOIN_PENDING",next);
        while(sourceEvidence.size()>MAX_SOURCE_GENERATIONS)
            sourceEvidence.removeLast();
        return true;
    }

    /**
     * The caller supplies only an independently corroborated publisher ID that
     * is already bound to the displayed MediaSession snapshot and owner epoch.
     * A newly captured next-source ID cannot be applied to an old snapshot.
     */
    synchronized String resolve(String boundPublisherId,long ownerEpoch,
            Object[] liveOwner,Object currentSelectedItem) {
        if(boundPublisherId==null||!boundPublisherId.matches("[1-9][0-9]{0,23}"))
            return null;
        for(SourceEvidence candidate:sourceEvidence) {
            if(candidate.conflicted)continue;
            if(!candidate.matches(ownerEpoch,liveOwner)) {
                if(candidate.verified&&!candidate.switchLogged
                        &&ownerEpoch==candidate.ownerEpoch
                        &&validOwner(liveOwner,((Long)liveOwner!=null
                            &&liveOwner.length>5&&liveOwner[5] instanceof Long
                            ?(Long)liveOwner[5]:Long.valueOf(-1L)).longValue())) {
                    candidate.switchLogged=true;
                    note("PROOF_INVALIDATED_TRUE_SWITCH",candidate);
                }
                continue;
            }
            if(!candidate.id.equals(boundPublisherId)) {
                if(!candidate.rejectLogged) {
                    candidate.rejectLogged=true;
                    note("JOIN_REJECTED_PUBLISHER_MISMATCH",candidate);
                }
                continue;
            }
            Object savedItem=candidate.item.get();
            // The exact selected item was already proven at renderer read.
            // A missing later MediaItem witness may be a transient cache/GC
            // gap; the live original Source + setter + independent publisher
            // still form a complete same-source proof for read-only GET.
            // A newly visible but unequal item remains a hard conflict.
            if(currentSelectedItem!=null
                    &&(savedItem==null||savedItem!=currentSelectedItem)) {
                if(!candidate.rejectLogged) {
                    candidate.rejectLogged=true;
                    note("JOIN_REJECTED_SELECTED_ITEM",candidate);
                }
                return null;
            }
            candidate.verified=true;
            if(!candidate.joinLogged) {
                candidate.joinLogged=true;
                note("SESSION_JOIN_CONFIRMED",candidate);
            }
            return candidate.id;
        }
        return null;
    }

    /**
     * Continuity is NOT permission for a fresh GET or POST. It only permits a
     * previously verified server status / already dispatched GET to survive
     * a brief proof gap while the identical live source tuple still exists.
     */
    synchronized String continuousVerifiedSourceId(long ownerEpoch,Object[] liveOwner) {
        for(SourceEvidence candidate:sourceEvidence) {
            if(candidate.verified&&!candidate.conflicted
                    &&candidate.matches(ownerEpoch,liveOwner)) {
                if(!candidate.retainLogged) {
                    candidate.retainLogged=true;
                    note("PROOF_RETAINED_SAME_SOURCE",candidate);
                }
                return candidate.id;
            }
        }
        return null;
    }

    private Evidence evidence;

    synchronized void record(String id,Object song,long revision,long ownerEpoch,
            long setterEpoch,Object[] owner) {
        if(id==null||!id.matches("[1-9][0-9]{0,23}")
                ||song==null||revision<0L||ownerEpoch<0L||setterEpoch<0L
                ||owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]==null||owner[1]==null||owner[2]==null
                ||owner[3]==null||owner[4]==null||!(owner[5] instanceof Long)
                ||((Long)owner[5]).longValue()!=setterEpoch)return;
        evidence=new Evidence(id,song,revision,ownerEpoch,setterEpoch,owner);
    }

    synchronized String currentId(Object song,long revision,long ownerEpoch,Object[] owner) {
        return evidence!=null&&evidence.matches(song,revision,ownerEpoch,owner)
            ?evidence.id:null;
    }
}
