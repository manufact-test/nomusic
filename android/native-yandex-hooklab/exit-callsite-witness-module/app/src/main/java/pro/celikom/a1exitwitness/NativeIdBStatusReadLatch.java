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
        // Bounded to three generations: keep the session fences STRONG so
        // GC of the old session snapshot cannot strand a legitimately
        // captured B until the next session revision.
        Object snapshotAtCapture,confirmedSnapshot;
        long revisionAtCapture=-1L,minimumSessionRevision=-1L;
        boolean awaitNewSessionRevision;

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

    // A1-585: remember an original renderer Source even when A1-513's
    // selected MediaItem is not ready. An observation is NOT an ID-B proof.
    // It may only tighten the session-order fence for a later exact proof.
    private static final class SeenSource {
        final long ownerEpoch,setterEpoch,revision,minimumRevision;
        final WeakReference<Object> source;
        final Object snapshot;
        final String creatorId;
        SeenSource(long epoch,long setter,long rev,long minimum,
                Object liveSource,Object sessionSnapshot,String creatorId) {
            ownerEpoch=epoch;setterEpoch=setter;revision=rev;
            minimumRevision=minimum;
            source=new WeakReference<>(liveSource);
            snapshot=sessionSnapshot;
            this.creatorId=creatorId;
        }
        boolean same(long epoch,long setter,Object liveSource) {
            return epoch==ownerEpoch&&setter==setterEpoch
                &&source.get()!=null&&source.get()==liveSource;
        }
    }
    private final java.util.ArrayDeque<SeenSource> observedSources=
        new java.util.ArrayDeque<>();

    /** Read-only observation from the EXISTING guarded renderer callback. */
    synchronized boolean observeSourceGeneration(long ownerEpoch,long setterEpoch,
            Object[] owner,Object sessionSnapshot,long sessionRevision) {
        return observeSourceGeneration(ownerEpoch,setterEpoch,owner,
            sessionSnapshot,sessionRevision,null);
    }

    synchronized boolean observeSourceGeneration(long ownerEpoch,long setterEpoch,
            Object[] owner,Object sessionSnapshot,long sessionRevision,
            String creatorId) {
        if(ownerEpoch<0L||setterEpoch<0L||!validOwner(owner,setterEpoch))
            return false;
        SeenSource previous=observedSources.peekFirst();
        if(previous!=null&&previous.same(ownerEpoch,setterEpoch,owner[1]))
            return false;
        long minimum=Math.max(0L,sessionRevision);
        String exactCreator=creatorId!=null
            &&creatorId.matches("[1-9][0-9]{0,23}")?creatorId:null;
        boolean sameCreator=previous!=null&&exactCreator!=null
            &&exactCreator.equals(previous.creatorId);
        if(previous!=null&&previous.ownerEpoch==ownerEpoch&&!sameCreator) {
            // If A was unproved, B must not silently become the first
            // captured Source and consume A's still-displayed revision.
            boolean advanced=previous.revision>=0L
                &&sessionSnapshot!=null&&sessionSnapshot!=previous.snapshot
                &&sessionRevision>previous.minimumRevision;
            if(!advanced)
                minimum=Math.max(minimum,previous.minimumRevision)+1L;
        }
        observedSources.addFirst(new SeenSource(ownerEpoch,setterEpoch,
            sessionRevision,minimum,owner[1],sessionSnapshot,exactCreator));
        while(observedSources.size()>MAX_SOURCE_GENERATIONS)
            observedSources.removeLast();
        return true;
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
     * A1-584: the current original renderer Source was A1-513 verified at
     * capture(), but protected FileInfo->MediaSession publisher binding can
     * remain null forever even while the exact current source is playing.
     * Record the displayed snapshot as an ORDERING FENCE, never as an ID.
     * If next-source B arrives while last-source A still owns that snapshot,
     * B is held until the session actually advances. No titles or media IDs.
     */
    synchronized boolean captureForStatus(String id,long ownerEpoch,long setterEpoch,
            Object[] owner,Object selectedMediaItem,
            Object sessionSnapshot,long sessionRevision) {
        if(sessionSnapshot==null||sessionRevision<0L
                ||owner==null||owner.length<8)return false;
        SourceEvidence previous=sourceEvidence.peekFirst();
        // A previously source-first B may have captured the stale A
        // snapshot, then been confirmed by the newer B snapshot. For the
        // NEXT A transition the confirmed B snapshot is authoritative.
        // Comparing only the capture-time A snapshot caused a real
        // A->B->A cross-song status association in the JVM regression.
        Object previousVisibleSession=previous==null?null:
            previous.confirmedSnapshot!=null
                ?previous.confirmedSnapshot:previous.snapshotAtCapture;
        boolean newDistinctSource=previous!=null
            &&previous.ownerEpoch==ownerEpoch&&previous.source.get()!=owner[1]
            &&!previous.id.equals(id);
        boolean previousStillDisplayed=previousVisibleSession==sessionSnapshot;
        // A->B->C may reach three exact original Sources while MediaSession
        // still displays A or only B. Count ALL unconfirmed transitions,
        // never associate C with the first B metadata revision.
        boolean waitForSession=newDistinctSource
            &&(previousStillDisplayed||!previous.verified);
        long minimumRevision=sessionRevision;
        if(waitForSession) {
            long afterCurrent=previousStillDisplayed?sessionRevision+1L:sessionRevision;
            long afterPrevious=Math.max(0L,previous.minimumSessionRevision)+1L;
            minimumRevision=Math.max(afterCurrent,afterPrevious);
        }
        // A1-585: the last *captured* source may be absent even though an
        // earlier real renderer Source played without exact MediaItem proof.
        // Never allow the next captured B onto that earlier A revision.
        SeenSource seen=observedSources.peekFirst();
        if((previous==null||newDistinctSource)&&seen!=null
                &&seen.same(ownerEpoch,setterEpoch,owner[1])
                &&seen.minimumRevision>sessionRevision) {
            waitForSession=true;
            minimumRevision=Math.max(minimumRevision,seen.minimumRevision);
        }
        if(!capture(id,ownerEpoch,setterEpoch,owner,selectedMediaItem))
            return false;
        SourceEvidence current=sourceEvidence.peekFirst();
        current.snapshotAtCapture=sessionSnapshot;
        current.revisionAtCapture=sessionRevision;
        current.minimumSessionRevision=minimumRevision;
        current.awaitNewSessionRevision=waitForSession;
        if(waitForSession)note("NEXT_SOURCE_AWAIT_SESSION_ADVANCE",current);
        return true;
    }

    /**
     * Read-only GET identity: A1-513 exact live original Source + saved
     * selected MediaItem, checked against the session's revision transitions.
     * The MediaSession snapshot and numeric ID NEVER become track IDs.
     * If a separately bound publisher ID exists, contradiction rejects.
     * This method grants NO action/POST/Upload rights.
     */
    synchronized String resolveCurrentStatusId(Object sessionSnapshot,
            long sessionRevision,long ownerEpoch,Object[] liveOwner,
            String boundPublisherId) {
        if(sessionSnapshot==null||sessionRevision<0L||ownerEpoch<0L
                ||liveOwner==null)return null;
        for(SourceEvidence candidate:sourceEvidence) {
            if(candidate.conflicted||!candidate.matches(ownerEpoch,liveOwner)
                    ||candidate.snapshotAtCapture==null
                    ||candidate.revisionAtCapture<0L)continue;
            Object atCapture=candidate.snapshotAtCapture;
            if(atCapture==null||sessionRevision<candidate.revisionAtCapture)
                return null;
            boolean sameSnapshot=sessionSnapshot==atCapture;
            if(candidate.awaitNewSessionRevision
                    &&(sameSnapshot||sessionRevision<candidate.minimumSessionRevision)) {
                if(!candidate.rejectLogged) {
                    candidate.rejectLogged=true;
                    note("NEXT_SOURCE_OLD_SESSION_REJECTED",candidate);
                }
                return null;
            }
            if(!candidate.awaitNewSessionRevision&&
                    ((sessionRevision==candidate.revisionAtCapture&&!sameSnapshot)
                      ||(sessionRevision>candidate.revisionAtCapture&&sameSnapshot)))
                return null;
            Object confirmed=candidate.confirmedSnapshot;
            if(candidate.verified&&(confirmed==null||confirmed!=sessionSnapshot))
                return null;
            if(boundPublisherId!=null&&!candidate.id.equals(boundPublisherId)) {
                if(!candidate.rejectLogged) {
                    candidate.rejectLogged=true;
                    note("JOIN_REJECTED_PUBLISHER_MISMATCH",candidate);
                }
                return null;
            }
            // Source/current-holder/track/wrapper/album/setter were rechecked
            // by matches() and will be checked again against StageBAudioEvidence.
            candidate.verified=true;
            if(candidate.confirmedSnapshot==null)
                candidate.confirmedSnapshot=sessionSnapshot;
            if(!candidate.joinLogged) {
                candidate.joinLogged=true;
                note("SESSION_JOIN_CONFIRMED_SOURCE_REVISION",candidate);
            }
            return candidate.id;
        }
        return null;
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
                        &&liveOwner!=null&&liveOwner.length>=8
                        &&liveOwner[5] instanceof Long
                        &&validOwner(liveOwner,((Long)liveOwner[5]).longValue())) {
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


    /**
     * A1-591 READ-ONLY: correlate the already-active original Yandex Source
     * creator ID-B with the currently displayed ID-A MediaSession revision.
     * Unlike a POST proof, a status GET does not need FileInfo issuer,
     * selected MediaItem or an audio-read replay.
     *
     * The owner has ALREADY been proven to be the live SLOT_B / PeriodID by
     * the caller. Source-generation observations fence next-track prefetch:
     * a DIFFERENT creator ID cannot use the previous song snapshot.
     * Same creator ID across a new Source is an ordinary seek/reprepare.
     */
    synchronized String resolveActiveOriginalSourceStatusIdB(
            String creatorId,long ownerEpoch,long setterEpoch,Object[] liveOwner,
            Object sessionSnapshot,long sessionRevision) {
        if(creatorId==null||!creatorId.matches("[1-9][0-9]{0,23}")
                ||ownerEpoch<0L||sessionSnapshot==null||sessionRevision<0L
                ||!validOwner(liveOwner,setterEpoch))return null;

        SeenSource currentObservation=null;
        for(SeenSource seen:observedSources) {
            if(seen.same(ownerEpoch,setterEpoch,liveOwner[1])) {
                currentObservation=seen;
                break;
            }
        }
        ActiveStatusRead previous=activeStatusRead;
        if(previous!=null&&previous.ownerEpoch!=ownerEpoch)previous=null;
        boolean sameSongAndCreator=previous!=null
            &&previous.sessionSnapshot==sessionSnapshot
            &&previous.id.equals(creatorId);
        // B/C original Source may become current while MediaSession still
        // displays A/B. The existing renderer-source observation carries
        // the minimum real metadata revision required for that generation.
        if(currentObservation!=null
                &&(sessionRevision<currentObservation.revision
                    ||sessionRevision<currentObservation.minimumRevision)
                &&!sameSongAndCreator)return null;
        if(previous!=null&&!previous.id.equals(creatorId)
                &&(previous.sessionSnapshot==sessionSnapshot
                    ||sessionRevision<=previous.sessionRevision))return null;

        activeStatusRead=new ActiveStatusRead(
            creatorId,sessionSnapshot,sessionRevision,ownerEpoch);
        return creatorId;
    }

    private static final class ActiveStatusRead {
        final String id;
        final Object sessionSnapshot;
        final long sessionRevision,ownerEpoch;
        ActiveStatusRead(String id,Object sessionSnapshot,long sessionRevision,
                long ownerEpoch) {
            this.id=id;
            this.sessionSnapshot=sessionSnapshot;
            this.sessionRevision=sessionRevision;
            this.ownerEpoch=ownerEpoch;
        }
    }

    private ActiveStatusRead activeStatusRead;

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
