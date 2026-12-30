package pro.celikom.a1exitwitness;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A1-530: bounded, read-only ID-B evidence. Never used to accept an ID,
 * select a track, control audio, change buttons or call publisher methods.
 * It records observations only from an already-selected renderer Period.
 * A1-532 signed-source helpers are exclusively for ID-B proof; audio, ID-A,
 * statuses, button visibility and server behavior are unaffected.
 */
final class A1530IdBSessionAudit {
    private static final int MAX_FRAMES = 192;
    private static final int MAX_CHILD_EVIDENCE = 256;
    private static final int MAX_PLAYBACK_CONTEXTS = 192;
    private static final int MAX_FIELDS_PER_OBJECT = 24;
    private static final int MAX_GRAPH_EDGES = 48;
    private static final LinkedHashMap<String, Frame> FRAMES = new LinkedHashMap<>();
    private static long reads, selectedReads, factoryProbes, framesEvicted, graphScanErrors, frameSequence;
    private static long childEvents, childEvictions, childDuplicateSuppressed, preparedEvents;
    private static final LinkedHashMap<String, String> CHILD_EVIDENCE = new LinkedHashMap<>();
    private static final LinkedHashMap<String, PlaybackContext> PLAYBACK_CONTEXTS = new LinkedHashMap<>();
    private static long playbackContextEvents, playbackContextEvicted;
    private static final LinkedHashMap<String, Long> FAILURES = new LinkedHashMap<>();

    private static final class PlaybackContext {
        final String key,period,source,session;
        final long epoch;
        long reads;
        boolean firstActive,lastActive,firstSelected,lastSelected;
        int firstState=-1,lastState=-1;
        long firstPosition=-1L,lastPosition=-1L;
        long firstPositionUpdate=-1L,lastPositionUpdate=-1L;
        long firstObserved=-1L,lastObserved=-1L;
        long firstDuration=-1L,lastDuration=-1L;
        float firstSpeed,lastSpeed;
        String firstReadStatus="NONE",lastReadStatus="NONE";
        String firstMediaId="NONE",lastMediaId="NONE";
        String firstTitle="NONE",lastTitle="NONE";
        String firstArtist="NONE",lastArtist="NONE";
        String firstAlbum="NONE",lastAlbum="NONE";
        PlaybackContext(Object p,Object s,long e,Object mediaSession) {
            period=token(p);source=token(s);epoch=e;session=token(mediaSession);
            key=e+":"+period+":"+source+":"+session;
        }
        String result() {
            return "event=A1_548_IDB_PLAYBACK_CONTEXT;origin=MEDIASESSION_PLAYBACK_SNAPSHOT"
                +";epoch="+epoch+";period="+period+";source="+source+";session_token="+session
                +";read_count="+reads
                +";first_session_active="+yes(firstActive)+";last_session_active="+yes(lastActive)
                +";first_session_selected="+yes(firstSelected)+";last_session_selected="+yes(lastSelected)
                +";first_state="+stateName(firstState)+";last_state="+stateName(lastState)
                +";first_state_code="+firstState+";last_state_code="+lastState
                +";first_position_ms="+firstPosition+";last_position_ms="+lastPosition
                +";first_position_update_ms="+firstPositionUpdate+";last_position_update_ms="+lastPositionUpdate
                +";first_position_age_ms="+positionAge(firstObserved,firstPositionUpdate)
                +";last_position_age_ms="+positionAge(lastObserved,lastPositionUpdate)
                +";first_observed_ms="+firstObserved+";last_observed_ms="+lastObserved
                +";first_speed="+firstSpeed+";last_speed="+lastSpeed
                +";first_duration_ms="+firstDuration+";last_duration_ms="+lastDuration
                +";first_media_id="+firstMediaId+";last_media_id="+lastMediaId
                +";first_title="+firstTitle+";last_title="+lastTitle
                +";first_artist="+firstArtist+";last_artist="+lastArtist
                +";first_album="+firstAlbum+";last_album="+lastAlbum
                +";first_read_status="+firstReadStatus+";last_read_status="+lastReadStatus
                +";source_device=UNKNOWN;proof=SESSION_CONTEXT_ONLY_NOT_IDB;thread=OTHER";
        }
    }

    private static String stateName(int state) {
        switch(state) {
            case 0:return "NONE";
            case 1:return "STOPPED";
            case 2:return "PAUSED";
            case 3:return "PLAYING";
            case 4:return "FAST_FORWARDING";
            case 5:return "REWINDING";
            case 6:return "BUFFERING";
            case 7:return "ERROR";
            case 8:return "CONNECTING";
            case 9:return "SKIPPING_TO_PREVIOUS";
            case 10:return "SKIPPING_TO_NEXT";
            case 11:return "SKIPPING_TO_QUEUE_ITEM";
            default:return "UNKNOWN";
        }
    }
    private static long positionAge(long observed,long updated) {
        return observed>=0L&&updated>=0L&&observed>=updated?observed-updated:-1L;
    }

    private static final class Frame {
        final String key, period, source;
        final long epoch, sequence;
        long reads, selectedItemChanges, selectedDataSourceEvents;
        String firstStatus = "NONE", lastStatus = "NONE", candidate = "NONE", setter = "NONE";
        String firstCreator="NONE", lastCreator="NONE", firstSetter="NONE", lastSetter="NONE";
        String firstSelectedItemToken="NONE", lastSelectedItemToken="NONE";
        String firstSelectedMediaId="NONE", lastSelectedMediaId="NONE";
        String firstSelectedTitle="NONE", lastSelectedTitle="NONE";
        String firstSelectedArtist="NONE", lastSelectedArtist="NONE";
        String firstSelectedAlbum="NONE", lastSelectedAlbum="NONE";
        String firstSnapshotTitle="NONE", lastSnapshotTitle="NONE";
        String firstSnapshotArtist="NONE", lastSnapshotArtist="NONE";
        String firstSnapshotAlbum="NONE", lastSnapshotAlbum="NONE";
        String sourceTrackToken="NONE", sourceAlbumToken="NONE";
        String firstSelectedDataSource="NONE", firstSelectedDataSourceStatus="NOT_REACHED";
        boolean selectedDataSourceConflict;
        String selected = "NONE", selectedMediaId = "NONE";
        String selectedTitle = "NONE", selectedArtist = "NONE", selectedAlbum = "NONE";
        String signedMediaId = "NONE", signedTitle = "NONE", signedArtist = "NONE", signedAlbum = "NONE";
        String signedMetadataStatus = "NOT_OBSERVED";
        String snapshotTitle = "NONE", snapshotArtist = "NONE", snapshotAlbum = "NONE";
        String topology = "NOT_REACHED";
        // A1-535: diagnostic-only. Never authorizes an ID-B.
        String parentStatus = "NOT_REACHED", parentId = "NONE", parentTitle = "NONE";
        String parentArtist = "NONE", parentAlbum = "NONE", parentSameAsDerived = "UNKNOWN";
        String selectedShape = "NOT_REACHED", selectedMetadataShape = "NOT_REACHED";
        String trackShape = "NOT_REACHED", albumShape = "NOT_REACHED";
        String sourceTrackStatus = "NOT_REACHED", sourceTrackId = "NONE";
        String sourceTrackTitle = "NONE", sourceTrackArtist = "NONE", sourceTrackAlbum = "NONE";
        String sourceArtistShape = "NOT_REACHED", sourceIdMatches = "UNKNOWN";
        String sourceArtistFirstType = "NOT_REACHED", sourceArtistFirstFields = "NOT_REACHED";
        String selectedDataSource = "NONE", selectedDataSourceStatus = "NOT_REACHED";
        Frame(Object p, Object s, long e, long seq) {
            period = token(p); source = token(s); epoch = e; sequence=seq;
            key = e + ":" + period + ":" + source;
        }
        String result() {
            return "event=A1_530_IDB_PERIOD_EVIDENCE;origin=SELECTED_RENDERER_READ"
                + ";frame_seq=" + sequence + ";epoch=" + epoch + ";period=" + period + ";source=" + source
                + ";read_count=" + reads + ";first_gate=" + firstStatus
                + ";last_gate=" + lastStatus + ";candidate=" + candidate
                + ";setter=" + setter
                + ";first_creator=" + firstCreator + ";last_creator=" + lastCreator
                + ";first_setter=" + firstSetter + ";last_setter=" + lastSetter
                + ";first_selected_item=" + firstSelectedItemToken
                + ";last_selected_item=" + lastSelectedItemToken
                + ";selected_item_changes=" + selectedItemChanges
                + ";selected_item=" + selected
                + ";first_selected_media_id=" + firstSelectedMediaId
                + ";last_selected_media_id=" + lastSelectedMediaId
                + ";first_selected_title=" + firstSelectedTitle
                + ";last_selected_title=" + lastSelectedTitle
                + ";first_selected_artist=" + firstSelectedArtist
                + ";last_selected_artist=" + lastSelectedArtist
                + ";first_selected_album=" + firstSelectedAlbum
                + ";last_selected_album=" + lastSelectedAlbum
                + ";selected_ds_events=" + selectedDataSourceEvents
                + ";first_selected_ds=" + firstSelectedDataSource
                + ";last_selected_ds=" + selectedDataSource
                + ";first_selected_ds_status=" + firstSelectedDataSourceStatus
                + ";last_selected_ds_status=" + selectedDataSourceStatus
                + ";selected_ds_conflict=" + yes(selectedDataSourceConflict)
                + ";selected_ds=" + selectedDataSource
                + ";selected_ds_status=" + selectedDataSourceStatus
                + ";selected_media_id=" + selectedMediaId
                + ";selected_title=" + selectedTitle
                + ";selected_artist=" + selectedArtist
                + ";selected_album=" + selectedAlbum
                + ";source_track_token=" + sourceTrackToken
                + ";source_album_token=" + sourceAlbumToken
                + ";a1532_signed_media_id=" + signedMediaId
                + ";a1532_signed_title=" + signedTitle
                + ";a1532_signed_artist=" + signedArtist
                + ";a1532_signed_album=" + signedAlbum
                + ";a1532_signed_status=" + signedMetadataStatus
                + ";a1535_selected_slots=" + slotFlags(signedMediaId,signedTitle,signedArtist,signedAlbum)
                + ";a1535_parent_status=" + parentStatus
                + ";a1535_parent_id=" + parentId
                + ";a1535_parent_title=" + parentTitle
                + ";a1535_parent_artist=" + parentArtist
                + ";a1535_parent_album=" + parentAlbum
                + ";a1535_parent_slots=" + slotFlags(parentId,parentTitle,parentArtist,parentAlbum)
                + ";a1535_parent_same_as_derived=" + parentSameAsDerived
                + ";a1535_selected_shape=" + selectedShape
                + ";a1535_selected_metadata_shape=" + selectedMetadataShape
                + ";a1535_track_shape=" + trackShape
                + ";a1535_album_shape=" + albumShape
                + ";a1537_source_track_status=" + sourceTrackStatus
                + ";a1537_source_track_id=" + sourceTrackId
                + ";a1537_source_track_title=" + sourceTrackTitle
                + ";a1537_source_track_artist=" + sourceTrackArtist
                + ";a1537_source_track_album=" + sourceTrackAlbum
                + ";a1537_source_artist_shape=" + sourceArtistShape
                + ";a1537_source_id_matches_creator_setter=" + sourceIdMatches
                + ";a1542_source_artist_first_type=" + sourceArtistFirstType
                + ";a1542_source_artist_first_fields=" + sourceArtistFirstFields
                + ";a1542_original_title_vs_display=" + originalTitleDisplayRelation()
                + ";snapshot_title=" + snapshotTitle
                + ";snapshot_artist=" + snapshotArtist
                + ";snapshot_album=" + snapshotAlbum
                + ";metadata_relation=" + metadataRelation()
                + ";metadata_proof=UNATTRIBUTED_UNTIL_FULL_IDB_GATE"
                + ";thread=OTHER";
        }
        String originalTitleDisplayRelation() {
            if ("NONE".equals(sourceTrackTitle)||"NONE".equals(snapshotTitle))
                return "UNKNOWN_NOT_PROOF";
            return sourceTrackTitle.equals(snapshotTitle)
                ? "TITLE_MATCH_NOT_PROOF" : "TITLE_DIFFERS_NOT_PROOF";
        }
        String metadataRelation() {
            if ("NONE".equals(selectedTitle) || "NONE".equals(selectedArtist)
                || "NONE".equals(snapshotTitle) || "NONE".equals(snapshotArtist)) return "INSUFFICIENT";
            return selectedTitle.equals(snapshotTitle) && selectedArtist.equals(snapshotArtist)
                ? "DISPLAY_MATCH_NOT_PROOF" : "DISPLAY_DIFFERENT_NOT_PROOF";
        }
        String graph() {
            return "event=A1_530_IDB_FACTORY_TOPOLOGY;origin=READ_ONLY_REFERENCE_SCAN"
                + ";epoch=" + epoch + ";period=" + period + ";source=" + source
                + ";" + topology + ";proof=NONE;thread=OTHER";
        }
    }

    private A1530IdBSessionAudit() { }

    private static String token(Object x) {
        return x == null ? "NONE" : Integer.toHexString(System.identityHashCode(x)).toUpperCase(java.util.Locale.ROOT);
    }
    private static String word(String x) {
        if (x == null || x.isEmpty()) return "NONE";
        String clipped = x.length() > 120 ? x.substring(0, 120) : x;
        return clipped.replaceAll("[^A-Za-z0-9_.$-]", "_");
    }
    private static String label(String x) {
        if (x == null || x.isEmpty()) return "NONE";
        String clipped = x.length() > 80 ? x.substring(0, 80) : x;
        try { return URLEncoder.encode(clipped, "UTF-8"); }
        catch (java.io.UnsupportedEncodingException unavailable) { return "NONE"; }
    }
    private static String slotFlags(String id,String title,String artist,String album) {
        return ("NONE".equals(id)?"0":"1") + ("NONE".equals(title)?"0":"1")
            + ("NONE".equals(artist)?"0":"1") + ("NONE".equals(album)?"0":"1");
    }
    private static String yes(boolean value) { return value ? "YES" : "NO"; }

    /** Bounded passive shape scan: names/types and nullness, never arbitrary values. */
    private static String fieldShape(Object value) {
        if (value == null) return "NULL_OBJECT";
        StringBuilder out = new StringBuilder();
        int seen = 0;
        for (Class<?> c=value.getClass(); c!=null && c!=Object.class; c=c.getSuperclass()) {
            for (Field f:c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                if (seen++ >= MAX_FIELDS_PER_OBJECT) return out.append("|TRUNCATED").toString();
                if (out.length()>0) out.append('|');
                out.append(word(f.getName())).append(':').append(word(f.getType().getName())).append(':');
                try {
                    f.setAccessible(true);
                    out.append(f.getType().isPrimitive()?"PRIMITIVE":f.get(value)==null?"NULL":"SET");
                } catch (Throwable unavailable) { out.append("UNREADABLE"); }
            }
        }
        return out.length()==0?"NO_FIELDS":out.toString();
    }
    private static String signedMetadataShape(Object item) {
        if (item == null) return "NO_ITEM";
        try {
            ClassLoader loader=item.getClass().getClassLoader();
            if (loader==null) return "NO_LOADER";
            Class<?> of6=Class.forName("Of6",false,loader);
            Class<?> gg6=Class.forName("gg6",false,loader);
            if (item.getClass()!=of6) return "NOT_SIGNED_OF6";
            return fieldShape(declaredFieldValue(item,"case",gg6));
        } catch(Throwable unavailable) { return "SIGNED_METADATA_FIELDS_UNREADABLE"; }
    }
    private static String name(Object x) {
        return x == null ? "NONE" : word(x.getClass().getName());
    }
    private static Frame frame(Object period, Object source, long epoch) {
        Frame probe = new Frame(period, source, epoch, 0L);
        Frame result = FRAMES.get(probe.key);
        if (result != null) return result;
        if (FRAMES.size() >= MAX_FRAMES) {
            FRAMES.remove(FRAMES.keySet().iterator().next());
            framesEvicted++;
        }
        result = new Frame(period, source, epoch, ++frameSequence);
        FRAMES.put(result.key, result);
        return result;
    }

    /** Data from the actually selected read; metadata remains unverified. */
    static synchronized void observeSelected(Object period, Object source, Object selected,
        long epoch, String creator, String setterId, String gate, String mediaId,
        String title, String artist, String album,
        String snapshotTitle, String snapshotArtist, String snapshotAlbum) {
        reads++;
        if (selected != null) selectedReads++;
        Frame f = frame(period, source, epoch);
        f.reads++;
        String creatorValue=word(creator), setterValue=word(setterId), selectedToken=token(selected);
        String mediaIdValue=label(mediaId), titleValue=label(title), artistValue=label(artist),
            albumValue=label(album), snapshotTitleValue=label(snapshotTitle),
            snapshotArtistValue=label(snapshotArtist), snapshotAlbumValue=label(snapshotAlbum);
        if (f.reads == 1) {
            f.firstStatus = word(gate);
            f.firstCreator=creatorValue;
            f.firstSetter=setterValue;
            f.firstSelectedItemToken=selectedToken;
            f.firstSelectedMediaId=mediaIdValue;
            f.firstSelectedTitle=titleValue;
            f.firstSelectedArtist=artistValue;
            f.firstSelectedAlbum=albumValue;
            f.firstSnapshotTitle=snapshotTitleValue;
            f.firstSnapshotArtist=snapshotArtistValue;
            f.firstSnapshotAlbum=snapshotAlbumValue;
        } else if(!f.lastSelectedItemToken.equals(selectedToken)) {
            f.selectedItemChanges++;
        }
        f.lastStatus = word(gate);
        f.candidate = creatorValue;
        f.setter = setterValue;
        f.lastCreator=creatorValue;
        f.lastSetter=setterValue;
        f.lastSelectedItemToken=selectedToken;
        f.lastSelectedMediaId=mediaIdValue;
        f.lastSelectedTitle=titleValue;
        f.lastSelectedArtist=artistValue;
        f.lastSelectedAlbum=albumValue;
        f.lastSnapshotTitle=snapshotTitleValue;
        f.lastSnapshotArtist=snapshotArtistValue;
        f.lastSnapshotAlbum=snapshotAlbumValue;
        if (selected != null) {
            f.selected = selectedToken;
            f.selectedMediaId = mediaIdValue;
            f.selectedTitle = titleValue;
            f.selectedArtist = artistValue;
            f.selectedAlbum = albumValue;
            if ("NOT_OBSERVED".equals(f.signedMetadataStatus)) {
                SignedOf6Metadata signed = exactSignedOf6Metadata(selected);
                f.signedMetadataStatus = word(signed.status);
                f.signedMediaId = label(signed.mediaId);
                f.signedTitle = label(signed.title);
                f.signedArtist = label(signed.artist);
                f.signedAlbum = label(signed.album);
                f.selectedShape = fieldShape(selected);
                f.selectedMetadataShape = signedMetadataShape(selected);
            }
        }
        f.snapshotTitle = snapshotTitleValue;
        f.snapshotArtist = snapshotArtistValue;
        f.snapshotAlbum = snapshotAlbumValue;
        String category = word(gate);
        FAILURES.put(category, FAILURES.getOrDefault(category, 0L) + 1);
        if (FAILURES.size() > 24)
            FAILURES.remove(FAILURES.keySet().iterator().next());
    }

    /** A1-542: bounded signed artist-list shape; records NO object values. */
    private static Object firstSignedArtist(Object track) {
        if(track==null)return null;
        try {
            Object list=declaredFieldValue(track,"continue",java.util.List.class);
            if(!(list instanceof java.util.List))return null;
            java.util.List<?> artists=(java.util.List<?>)list;
            return artists.isEmpty()?null:artists.get(0);
        }catch(Throwable failure){return null;}
    }

    /** Exact original creator objects: field names/types/nullness only. */
    static synchronized void observeTrackShape(Object period,Object source,long epoch,
            Object track,Object album) {
        Frame f=frame(period,source,epoch);
        if ("NOT_REACHED".equals(f.trackShape)) {
            f.trackShape=fieldShape(track);
            f.sourceTrackToken=token(track);
        }
        if ("NOT_REACHED".equals(f.albumShape)) {
            f.albumShape=fieldShape(album);
            f.sourceAlbumToken=token(album);
        }
        if ("NOT_REACHED".equals(f.sourceTrackStatus)) {
            SignedOriginalTrackMetadata original=exactSignedOriginalTrackMetadata(track,album);
            f.sourceTrackStatus=word(original.status);
            f.sourceTrackId=label(original.id);
            f.sourceTrackTitle=label(original.title);
            f.sourceTrackArtist=label(original.artist);
            f.sourceTrackAlbum=label(original.album);
            f.sourceArtistShape=word(original.artistShape);
            Object firstArtist=firstSignedArtist(track);
            f.sourceArtistFirstType=name(firstArtist);
            String firstShape=fieldShape(firstArtist);
            f.sourceArtistFirstFields=firstShape.length()>320
                ?firstShape.substring(0,320)+"_TRUNCATED":firstShape;
            f.sourceIdMatches=(original.id!=null&&original.id.equals(f.candidate)
                &&original.id.equals(f.setter))?"YES":"NO";
        }
    }

    /** Exact Child lifecycle observations are retained per distinct reference tuple. */
    static synchronized void observeChild(Object source,long epoch,Object child,
        Object parent,Object derived,Object descriptor,Object factory,
        String birthStatus,boolean callProofExact) {
        observeChildLifecycleContext(source,epoch,null,child,parent,derived,descriptor,factory,
            "POST_RETURN","NOT_CAPTURED","NOT_CAPTURED","NOT_CAPTURED","NOT_CAPTURED",
            birthStatus,callProofExact);
    }

    static synchronized void observeChildLifecycleContext(Object source, long epoch,
        Object creatorWrapper, Object child, Object parent, Object derived,
        Object descriptor, Object factory, String phase, String preProofStatus,
        String preProofReason, String postProofStatus, String postProofReason,
        String birthStatus, boolean callProofExact) {
        childEvents++;
        String creatorWrapperToken=token(creatorWrapper), childToken=token(child),
            parentToken=token(parent), derivedToken=token(derived),
            descriptorToken=token(descriptor), factoryToken=token(factory);
        String phaseValue=word(phase), preStatus=word(preProofStatus), preReason=word(preProofReason),
            postStatus=word(postProofStatus), postReason=word(postProofReason), birth=word(birthStatus);
        String key=epoch+":"+token(source)+":"+creatorWrapperToken+":"+childToken+":"+parentToken
            +":"+derivedToken+":"+descriptorToken+":"+factoryToken+":"+phaseValue+":"+preStatus
            +":"+preReason+":"+postStatus+":"+postReason+":"+birth+":"+callProofExact;
        if(CHILD_EVIDENCE.containsKey(key)) {
            childDuplicateSuppressed++;
            return;
        }
        if(CHILD_EVIDENCE.size()>=MAX_CHILD_EVIDENCE) {
            CHILD_EVIDENCE.remove(CHILD_EVIDENCE.keySet().iterator().next());
            childEvictions++;
        }
        CHILD_EVIDENCE.put(key,"event=A1_548_IDB_CHILD_CONTEXT;epoch="+epoch
            +";source="+token(source)+";creator_wrapper="+creatorWrapperToken
            +";child_phase="+phaseValue+";child="+childToken
            +";parent="+parentToken+";derived="+derivedToken
            +";descriptor="+descriptorToken+";factory="+factoryToken
            +";pre_proof_status="+preStatus+";pre_proof_reason="+preReason
            +";post_proof_status="+postStatus+";post_proof_reason="+postReason
            +";birth_status="+birth+";call_proof_exact="+callProofExact
            +";proof=OBSERVED_ONLY;thread=OTHER");
    }

    /** Read-only snapshot of the current/selected MediaSession playback state. */
    static synchronized void observePlaybackContext(Object period,Object source,long epoch,
        Object session,boolean active,boolean selected,int state,long positionMs,long positionUpdateMs,
        float speed,String mediaId,String title,String artist,String album,long durationMs,
        long observedAtMs,String readStatus) {
        playbackContextEvents++;
        PlaybackContext probe=new PlaybackContext(period,source,epoch,session);
        PlaybackContext context=PLAYBACK_CONTEXTS.get(probe.key);
        if(context==null) {
            if(PLAYBACK_CONTEXTS.size()>=MAX_PLAYBACK_CONTEXTS) {
                PLAYBACK_CONTEXTS.remove(PLAYBACK_CONTEXTS.keySet().iterator().next());
                playbackContextEvicted++;
            }
            context=probe;
            PLAYBACK_CONTEXTS.put(context.key,context);
        }
        if(context.reads==0L) {
            context.firstActive=active;
            context.firstSelected=selected;
            context.firstState=state;
            context.firstPosition=positionMs;
            context.firstPositionUpdate=positionUpdateMs;
            context.firstObserved=observedAtMs;
            context.firstSpeed=speed;
            context.firstDuration=durationMs;
            context.firstMediaId=label(mediaId);
            context.firstTitle=label(title);
            context.firstArtist=label(artist);
            context.firstAlbum=label(album);
            context.firstReadStatus=word(readStatus);
        }
        context.reads++;
        context.lastActive=active;
        context.lastSelected=selected;
        context.lastState=state;
        context.lastPosition=positionMs;
        context.lastPositionUpdate=positionUpdateMs;
        context.lastObserved=observedAtMs;
        context.lastSpeed=speed;
        context.lastDuration=durationMs;
        context.lastMediaId=label(mediaId);
        context.lastTitle=label(title);
        context.lastArtist=label(artist);
        context.lastAlbum=label(album);
        context.lastReadStatus=word(readStatus);
    }

    /** Dedicated source/Period/DataSource state, separate from the noisy main trace. */
    static synchronized void observeSelectedDataSource(Object period, Object source, long epoch,
        Object dataSource, String status) {
        preparedEvents++;
        Frame f = frame(period, source, epoch);
        String dataSourceToken=token(dataSource), statusValue=word(status);
        if(f.selectedDataSourceEvents==0) {
            f.firstSelectedDataSource=dataSourceToken;
            f.firstSelectedDataSourceStatus=statusValue;
        } else if(!f.selectedDataSource.equals(dataSourceToken)) {
            f.selectedDataSourceConflict=true;
        }
        f.selectedDataSourceEvents++;
        f.selectedDataSource=dataSourceToken;
        f.selectedDataSourceStatus=statusValue;
    }

    private static final class Refs {
        final ArrayList<Object> values = new ArrayList<>();
        int matching, visited, unavailable;
        String sample = "NONE";
    }
    private static Refs references(Object owner, Object expected, int cap) {
        Refs r = new Refs();
        if (owner == null) return r;
        int edges = 0;
        StringBuilder sample = new StringBuilder();
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                    || field.getType().isPrimitive()) continue;
                if (++edges > cap) { r.unavailable++; break; }
                r.visited++;
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (value == expected && expected != null) r.matching++;
                    if (value != null && value != owner && r.values.size() < cap) r.values.add(value);
                    if (sample.length() < 490) {
                        if (sample.length() > 0) sample.append(',');
                        sample.append(word(field.getName())).append(':').append(token(value));
                    }
                } catch (Throwable ignored) { r.unavailable++; }
            }
            if (edges > cap) break;
        }
        if (sample.length() > 0) r.sample = sample.toString();
        return r;
    }

    /** Inspects only recorded, exact-source reference witnesses; no method calls on vendor objects. */
    static synchronized void observeFactory(Object period, Object source, long epoch,
        Object nested, Object childFactory, Object outer, Object descriptor,
        Object dataSource, Object parentItem, Object derivedItem,
        boolean issuerExact, boolean producerExact) {
        factoryProbes++;
        Frame f = frame(period, source, epoch);
        if (!"NOT_REACHED".equals(f.topology)) return;
        // Already recorded same-Source original Child parent. Parent never grants ID-B.
        SignedOf6Metadata parent=exactSignedOf6Metadata(parentItem);
        f.parentStatus=word(parent.status);
        f.parentId=label(parent.mediaId); f.parentTitle=label(parent.title);
        f.parentArtist=label(parent.artist); f.parentAlbum=label(parent.album);
        f.parentSameAsDerived=yes(parentItem==derivedItem);
        String signedAudit=signedFactoryPredicateAudit(childFactory,outer,nested);
        Object typedTarget = null;
        int typedFields = 0;
        int inaccessible = 0;
        try {
            ClassLoader loader = nested == null ? null : nested.getClass().getClassLoader();
            Class<?> contract = loader == null ? null : Class.forName("CC2$a", false, loader);
            if (contract != null) {
                for (Class<?> c=nested.getClass(); c != null && c != Object.class; c=c.getSuperclass()) {
                    for (Field field : c.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                            || field.getType() != contract) continue;
                        if (++typedFields > 1) break;
                        try { field.setAccessible(true); typedTarget = field.get(nested); }
                        catch (Throwable ignored) { inaccessible++; }
                    }
                    if (typedFields > 1) break;
                }
            }
        } catch (Throwable ignored) { inaccessible++; }
        Refs nestedRefs = references(nested, childFactory, MAX_FIELDS_PER_OBJECT);
        Refs outerRefs = references(outer, nested, MAX_FIELDS_PER_OBJECT);
        Refs targetRefs = references(typedTarget, childFactory, MAX_FIELDS_PER_OBJECT);
        int depth2Paths = 0, depth2Inspected = 0, depth2Truncated = 0;
        for (Object neighbor : nestedRefs.values) {
            if (depth2Inspected >= MAX_GRAPH_EDGES) { depth2Truncated++; break; }
            if (neighbor == childFactory || neighbor == nested) continue;
            Refs second = references(neighbor, childFactory,
                Math.min(12, MAX_GRAPH_EDGES - depth2Inspected));
            depth2Inspected += second.visited;
            depth2Paths += second.matching;
            depth2Truncated += second.unavailable;
        }
        graphScanErrors += inaccessible + nestedRefs.unavailable + outerRefs.unavailable
            + targetRefs.unavailable + depth2Truncated;
        f.topology = "nested=" + token(nested) + ";nested_type=" + name(nested)
            + ";child_factory=" + token(childFactory) + ";child_type=" + name(childFactory)
            + ";outer=" + token(outer) + ";outer_type=" + name(outer)
            + ";typed_target=" + token(typedTarget) + ";typed_target_type=" + name(typedTarget)
            + ";typed_fields=" + typedFields + ";typed_equals_child=" + (typedTarget == childFactory)
            + ";nested_direct_child_edges=" + nestedRefs.matching
            + ";typed_target_direct_child_edges=" + targetRefs.matching
            + ";nested_two_hop_child_paths=" + depth2Paths
            + ";outer_direct_nested_edges=" + outerRefs.matching
            + ";nested_sample=" + nestedRefs.sample + ";typed_sample=" + targetRefs.sample
            + ";outer_sample=" + outerRefs.sample
            + ";descriptor=" + token(descriptor) + ";data_source=" + token(dataSource)
            + ";parent_item=" + token(parentItem) + ";derived_item=" + token(derivedItem)
            + ";issuer_exact=" + issuerExact + ";producer_exact=" + producerExact
            + ";" + signedAudit
            + ";unreadable_or_truncated=" + (inaccessible + nestedRefs.unavailable
                + outerRefs.unavailable + targetRefs.unavailable + depth2Truncated)
            + ";reference_scope=BOUNDED_DEPTH_2_NOT_ACCEPTANCE";
    }

    /**
     * A1-532: signed #120 has two distinct factory branches for an original
     * source. Ir8 child is u24 -> t24 -> RetryingBalancingDataSource$b;
     * selected opened-source outer is Or2$a -> another Retrying factory
     * whose CC2$a target is Kf4$a. Their instances must not be conflated.
     * Caller MUST first prove exact Period/Source/Child/descriptor/DataSource.
     * This routine uses only field reads and may accept ID-B, never playback.
     */
    static boolean signedSourceFactoryBranchesExact(Object child, Object outer, Object nested) {
        if (child == null || outer == null || nested == null) return false;
        ClassLoader loader = child.getClass().getClassLoader();
        if (loader == null || outer.getClass().getClassLoader() != loader
                || nested.getClass().getClassLoader() != loader) return false;
        try {
            Class<?> cc2 = Class.forName("CC2$a", false, loader);
            Class<?> childClass = Class.forName("u24", false, loader);
            Class<?> delegateClass = Class.forName("t24", false, loader);
            Class<?> retryClass = Class.forName(
                "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                false, loader);
            Class<?> outerClass = Class.forName("Or2$a", false, loader);
            Class<?> targetClass = Class.forName("Kf4$a", false, loader);
            return signedBranchesByTypedIdentity(child,outer,nested,cc2,childClass,
                delegateClass,retryClass,outerClass,targetClass);
        } catch (Throwable unavailable) { return false; }
    }

    /** A1-535: enumerate every signed factory predicate without changing acceptance. */
    private static String signedFactoryPredicateAudit(Object child,Object outer,Object nested) {
        if (child==null||outer==null||nested==null) return "a1535_factory_gate=INPUT_MISSING";
        ClassLoader loader=child.getClass().getClassLoader();
        if (loader==null||outer.getClass().getClassLoader()!=loader
                ||nested.getClass().getClassLoader()!=loader)
            return "a1535_factory_gate=LOADER_MISMATCH";
        try {
            return signedBranchPredicateAudit(child,outer,nested,
                Class.forName("CC2$a",false,loader),
                Class.forName("u24",false,loader),
                Class.forName("t24",false,loader),
                Class.forName(
                    "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                    false,loader),
                Class.forName("Or2$a",false,loader),
                Class.forName("Kf4$a",false,loader));
        } catch(Throwable unavailable) { return "a1535_factory_gate=SIGNED_CLASSES_UNAVAILABLE"; }
    }
    static String signedBranchPredicateAudit(Object child,Object outer,Object nested,
            Class<?> cc2,Class<?> childClass,Class<?> delegateClass,
            Class<?> retryClass,Class<?> outerClass,Class<?> targetClass) {
        if (child==null||outer==null||nested==null||cc2==null||childClass==null
                ||delegateClass==null||retryClass==null||outerClass==null||targetClass==null)
            return "a1535_factory_gate=INPUT_MISSING";
        TypedState childState=exactTypedState(child,cc2);
        Object delegate=childState.value;
        TypedState retryState=exactTypedState(delegate,retryClass);
        Object upstream=retryState.value;
        Object opened=uniqueDeclaredReference(outer,cc2);
        Object target=uniqueDeclaredReference(nested,cc2);
        boolean types=child.getClass()==childClass&&outer.getClass()==outerClass
            &&nested.getClass()==retryClass;
        boolean interfaces=cc2.isInstance(child)&&cc2.isInstance(outer)&&cc2.isInstance(nested);
        boolean delegateOk=delegate!=null&&delegate.getClass()==delegateClass;
        boolean upstreamOk=upstream!=null&&cc2.isInstance(upstream);
        boolean openedOk=opened==nested;
        boolean targetOk=target!=null&&target.getClass()==targetClass&&cc2.isInstance(target);
        return "a1535_factory_gate="+(types&&interfaces&&delegateOk&&upstreamOk&&openedOk&&targetOk
                ?"PREDICATES_PASS":"PREDICATE_FAILED")
            +";a1535_class_types="+yes(types)
            +";a1535_interface_types="+yes(interfaces)
            +";a1535_child_delegate="+yes(delegateOk)
            +";a1535_child_delegate_runtime="+name(delegate)
            +";a1537_child_typed_field_state="+word(childState.status)
            +";a1537_child_retry_field_state="+word(retryState.status)
            +";a1542_child_t24_field_state="+word(exactTypedState(child,delegateClass).status)
            +";a1542_child_factory_fields="+word(fieldShape(child))
            +";a1535_delegate_retry="+yes(upstreamOk)
            +";a1535_delegate_retry_runtime="+name(upstream)
            +";a1535_outer_nested_same="+yes(openedOk)
            +";a1535_outer_nested_runtime="+name(opened)
            +";a1535_nested_target="+yes(targetOk)
            +";a1535_nested_target_runtime="+name(target)
            +";a1537_source_locked_independent_branch="
            +yes(typedSourceLockedIndependentBranchesExact(child,outer,nested,
                cc2,childClass,delegateClass,retryClass,outerClass,targetClass));
    }

    /** Testable exact-field contract; production supplies only signed classes. */
    static boolean signedBranchesByTypedIdentity(Object child, Object outer, Object nested,
            Class<?> cc2, Class<?> childClass, Class<?> delegateClass,
            Class<?> retryClass, Class<?> outerClass, Class<?> targetClass) {
        if (child==null||outer==null||nested==null||cc2==null||childClass==null
                ||delegateClass==null||retryClass==null||outerClass==null||targetClass==null)
            return false;
        if (child.getClass()!=childClass||outer.getClass()!=outerClass
                ||nested.getClass()!=retryClass||!cc2.isInstance(child)
                ||!cc2.isInstance(outer)||!cc2.isInstance(nested))return false;
        Object delegate=uniqueDeclaredReference(child,cc2);
        if (delegate==null||delegate.getClass()!=delegateClass)return false;
        Object childUpstream=uniqueDeclaredReference(delegate,retryClass);
        if (childUpstream==null||!cc2.isInstance(childUpstream))return false;
        if (uniqueDeclaredReference(outer,cc2)!=nested)return false;
        Object target=uniqueDeclaredReference(nested,cc2);
        return target!=null&&target.getClass()==targetClass&&cc2.isInstance(target);
    }

    private static Object uniqueDeclaredReference(Object owner,Class<?> expectedType) {
        if (owner==null||expectedType==null)return null;
        Field match=null;
        for (Field f:owner.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())||f.isSynthetic()
                    ||f.getType()!=expectedType)continue;
            if(match!=null)return null;
            match=f;
        }
        if(match==null)return null;
        try {match.setAccessible(true);return match.get(owner);}
        catch(Throwable denied){return null;}
    }


    /** Signed DEX Track.default=id; Track.finally=title; Track.continue=artists;
     * Track.d=Album, audio.b.finally=name, audio.c.extends=artistTitle,
     * Album.finally=title. The current pinned Yandex Track artist list uses audio.c;
     * audio.b remains an exact supported signed Artist model. No display fallback.
     * This never reads or alters display/current-song logic.
     */
    static final class SignedOriginalTrackMetadata {
        final String status,id,title,artist,album,artistShape;
        SignedOriginalTrackMetadata(String s,String i,String t,String a,String b,String shape){
            status=s;id=i;title=t;artist=a;album=b;artistShape=shape;
        }
        boolean full(){return "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE".equals(status);}
        boolean matches(String creator,String setter){
            return full()&&id!=null&&id.equals(creator)&&id.equals(setter);
        }
    }
    private static SignedOriginalTrackMetadata trackUnavailable(String status){
        return new SignedOriginalTrackMetadata(status,null,null,null,null,"UNAVAILABLE");
    }
    static SignedOriginalTrackMetadata exactSignedOriginalTrackMetadata(Object track,Object album){
        if(track==null||album==null)return trackUnavailable("ORIGINAL_TRACK_OR_ALBUM_UNAVAILABLE");
        ClassLoader loader=track.getClass().getClassLoader();
        if(loader==null||album.getClass().getClassLoader()!=loader)
            return trackUnavailable("ORIGINAL_TRACK_ALBUM_LOADER_MISMATCH");
        try{
            return typedSignedOriginalTrackMetadata(track,album,
                Class.forName("ru.yandex.music.data.audio.o",false,loader),
                Class.forName("ru.yandex.music.data.audio.Album",false,loader),
                Class.forName("ru.yandex.music.data.audio.b",false,loader),
                "default","finally","continue","d","finally","finally",
                Class.forName("ru.yandex.music.data.audio.c",false,loader),
                "extends");
        }catch(Throwable failure){return trackUnavailable("SIGNED_ORIGINAL_TRACK_CLASSES_UNAVAILABLE");}
    }
    /** Reads only the signed artist-name field on its signed inheritance chain. */
    private static Object exactSignedArtistName(Object artist,Class<?> signedArtist,String fieldName)
            throws ReflectiveOperationException {
        if(artist==null||signedArtist==null||!signedArtist.isInstance(artist)
                ||artist.getClass().getClassLoader()!=signedArtist.getClassLoader())return null;
        Field unique=null;
        for(Class<?> c=artist.getClass();c!=null;c=c.getSuperclass()){
            try {
                Field f=c.getDeclaredField(fieldName);
                if(f.getType()!=String.class||Modifier.isStatic(f.getModifiers())
                        ||f.isSynthetic()||unique!=null)return null;
                unique=f;
            }catch(NoSuchFieldException absent){/* only exact signed field name */}
            if(c==signedArtist)break;
        }
        if(unique==null)return null;
        unique.setAccessible(true);
        return unique.get(artist);
    }
    static SignedOriginalTrackMetadata typedSignedOriginalTrackMetadata(
        Object track,Object album,Class<?> trackClass,Class<?> albumClass,Class<?> artistClass,
        String idField,String titleField,String artistsField,String trackAlbumField,
        String albumTitleField,String artistNameField){
        return typedSignedOriginalTrackMetadata(track,album,trackClass,albumClass,artistClass,
            idField,titleField,artistsField,trackAlbumField,albumTitleField,artistNameField,
            null,null);
    }
    static SignedOriginalTrackMetadata typedSignedOriginalTrackMetadata(
        Object track,Object album,Class<?> trackClass,Class<?> albumClass,Class<?> artistClass,
        String idField,String titleField,String artistsField,String trackAlbumField,
        String albumTitleField,String artistNameField,Class<?> artistSummaryClass,
        String artistSummaryNameField){
        if(track==null||album==null||trackClass==null||albumClass==null||artistClass==null
            ||track.getClass()!=trackClass||album.getClass()!=albumClass)
            return trackUnavailable("SIGNED_ORIGINAL_TRACK_TYPE_MISMATCH");
        if(artistSummaryClass!=null
                &&artistSummaryClass.getClassLoader()!=artistClass.getClassLoader())
            return trackUnavailable("SIGNED_ORIGINAL_ARTIST_LOADER_MISMATCH");
        try{
            Object id=declaredFieldValue(track,idField,String.class);
            Object title=declaredFieldValue(track,titleField,String.class);
            Object artists=declaredFieldValue(track,artistsField,java.util.List.class);
            Object linkedAlbum=declaredFieldValue(track,trackAlbumField,albumClass);
            Object albumTitle=declaredFieldValue(album,albumTitleField,String.class);
            if(linkedAlbum!=null&&linkedAlbum!=album)
                return trackUnavailable("ORIGINAL_TRACK_ALBUM_INSTANCE_MISMATCH");
            String artist=null,shape="NONE";
            if(artists instanceof java.util.List){
                java.util.List<?> list=(java.util.List<?>)artists;
                if(!list.isEmpty()&&list.size()<=8){
                    StringBuilder names=new StringBuilder();boolean valid=true;int modelMask=0;
                    for(Object part:list){
                        Class<?> model=null;String field=null;
                        if(part!=null&&artistClass.isInstance(part)
                                &&part.getClass().getClassLoader()==artistClass.getClassLoader()){
                            model=artistClass;field=artistNameField;modelMask|=1;
                        }else if(part!=null&&artistSummaryClass!=null
                                &&artistSummaryClass.isInstance(part)
                                &&part.getClass().getClassLoader()==artistSummaryClass.getClassLoader()){
                            model=artistSummaryClass;field=artistSummaryNameField;modelMask|=2;
                        }else{
                            valid=false;shape="ARTIST_ITEM_NOT_SIGNED_TYPE";break;
                        }
                        Object name=exactSignedArtistName(part,model,field);
                        if(!(name instanceof String)||((String)name).trim().isEmpty()){
                            valid=false;shape="SIGNED_ARTIST_NAME_UNAVAILABLE";break;
                        }
                        if(names.length()>0)names.append(", ");
                        names.append((String)name);
                    }
                    if(valid)artist=names.toString();
                    if(valid){
                        String model=modelMask==1?"B":modelMask==2?"C":"MIXED_B_C";
                        shape="SIGNED_ARTIST_LIST_"+model+"_"+list.size();
                    }
                }else shape=list.isEmpty()?"ARTIST_LIST_EMPTY":"ARTIST_LIST_OVER_LIMIT";
            }else shape="ARTIST_LIST_UNAVAILABLE";
            String i=id instanceof String?(String)id:null;
            String t=title instanceof String?(String)title:null;
            String b=albumTitle instanceof String?(String)albumTitle:null;
            boolean ready=i!=null&&!i.trim().isEmpty()&&t!=null&&!t.trim().isEmpty()
                &&artist!=null&&!artist.trim().isEmpty()&&b!=null&&!b.trim().isEmpty();
            return new SignedOriginalTrackMetadata(
                ready?"SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE":
                    "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_PARTIAL",i,t,artist,b,shape);
        }catch(Throwable failure){return trackUnavailable("SIGNED_ORIGINAL_TRACK_FIELDS_UNREADABLE");}
    }

    private static final class TypedState{
        final String status;final Object value;
        TypedState(String s,Object v){status=s;value=v;}
    }
    /** Distinguish an exactly typed null from unreadable, missing and ambiguous. */
    private static TypedState exactTypedState(Object owner,Class<?> fieldType){
        if(owner==null||fieldType==null)return new TypedState("MISSING_OBJECT",null);
        Field unique=null;
        // Scan signed inheritance, never arbitrary object graphs. Two candidates
        // anywhere in the class chain are ambiguous and fail closed.
        for(Class<?> c=owner.getClass();c!=null&&c!=Object.class;c=c.getSuperclass()){
            for(Field f:c.getDeclaredFields()){
                if(Modifier.isStatic(f.getModifiers())||f.isSynthetic()
                    ||f.getType()!=fieldType)continue;
                if(unique!=null)return new TypedState("AMBIGUOUS_TYPED_FIELDS",null);
                unique=f;
            }
        }
        if(unique==null)return new TypedState("NO_TYPED_FIELD",null);
        try{
            unique.setAccessible(true);
            Object value=unique.get(owner);
            return new TypedState(value==null?"EXACT_TYPED_NULL":"EXACT_TYPED_SET",value);
        }catch(Throwable denied){return new TypedState("TYPED_FIELD_UNREADABLE",null);}
    }
    /** ONLY after caller authenticates exact selected Period/Source/Child/DataSource.
     * These signed original factories form separate branches, not one object.
     */
    static boolean signedSourceLockedIndependentBranchesExact(Object child,Object outer,Object nested){
        if(child==null||outer==null||nested==null)return false;
        ClassLoader loader=child.getClass().getClassLoader();
        if(loader==null||outer.getClass().getClassLoader()!=loader
            ||nested.getClass().getClassLoader()!=loader)return false;
        try{
            return typedSourceLockedIndependentBranchesExact(child,outer,nested,
                Class.forName("CC2$a",false,loader),Class.forName("u24",false,loader),
                Class.forName("t24",false,loader),
                Class.forName("com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                    false,loader),
                Class.forName("Or2$a",false,loader),Class.forName("Kf4$a",false,loader));
        }catch(Throwable denied){return false;}
    }
    static boolean typedSourceLockedIndependentBranchesExact(
        Object child,Object outer,Object nested,Class<?> contract,Class<?> childClass,
        Class<?> delegateClass,Class<?> retryClass,Class<?> outerClass,Class<?> targetClass){
        if(child==null||outer==null||nested==null||contract==null||childClass==null
            ||delegateClass==null||retryClass==null||outerClass==null||targetClass==null)
            return false;
        if(child.getClass()!=childClass||outer.getClass()!=outerClass
            ||nested.getClass()!=retryClass||!contract.isInstance(child)
            ||!contract.isInstance(outer)||!contract.isInstance(nested))return false;
        TypedState childRef=exactTypedState(child,contract);
        TypedState concreteRef=exactTypedState(child,delegateClass);
        Object delegate=null;
        if("EXACT_TYPED_SET".equals(childRef.status)){
            // Exactly one witnessed path. Never silently pick among two fields.
            if(!"NO_TYPED_FIELD".equals(concreteRef.status))return false;
            delegate=childRef.value;
        }else if("EXACT_TYPED_NULL".equals(childRef.status)){
            // The documented null-only independent branch is still permitted,
            // but another concrete member, if present, MUST be attested below.
            if("EXACT_TYPED_SET".equals(concreteRef.status))delegate=concreteRef.value;
            else if(!"NO_TYPED_FIELD".equals(concreteRef.status))return false;
        }else if("NO_TYPED_FIELD".equals(childRef.status)){
            // A1-542: signed u24 may own t24 directly rather than declaring a
            // CC2$a field. Accept only the unique EXACT t24 -> Retry typed path.
            if(!"EXACT_TYPED_SET".equals(concreteRef.status))return false;
            delegate=concreteRef.value;
        }else return false; // unreadable, ambiguous or missing object
        if(delegate!=null){
            if(delegate.getClass()!=delegateClass||!contract.isInstance(delegate))return false;
            TypedState upstream=exactTypedState(delegate,retryClass);
            if(!"EXACT_TYPED_SET".equals(upstream.status)
                ||upstream.value==null||!contract.isInstance(upstream.value)
                ||upstream.value.getClass()!=retryClass)return false;
        }
        TypedState opened=exactTypedState(outer,contract);
        if(!"EXACT_TYPED_SET".equals(opened.status)||opened.value!=nested)return false;
        TypedState target=exactTypedState(nested,contract);
        return "EXACT_TYPED_SET".equals(target.status)
            &&target.value.getClass()==targetClass&&contract.isInstance(target.value);
    }

    /** Selected signed Of6's gg6 metadata, never a MediaSession display guess. */
    static final class SignedOf6Metadata {
        final String status,mediaId,title,artist,album;
        SignedOf6Metadata(String status,String mediaId,String title,String artist,String album){
            this.status=status;this.mediaId=mediaId;this.title=title;
            this.artist=artist;this.album=album;
        }
        boolean full(){return "SIGNED_SELECTED_OF6_GG6_COMPLETE".equals(status);}
    }
    private static SignedOf6Metadata unavailable(String status){
        return new SignedOf6Metadata(status,null,null,null,null);
    }
    private static Object declaredFieldValue(Object obj,String name,Class<?> type)
            throws ReflectiveOperationException {
        Field f=obj.getClass().getDeclaredField(name);
        if(f.getType()!=type||Modifier.isStatic(f.getModifiers()))return null;
        f.setAccessible(true);
        return f.get(obj);
    }
    static SignedOf6Metadata exactSignedOf6Metadata(Object selected){
        if(selected==null)return unavailable("SELECTED_ITEM_UNAVAILABLE");
        ClassLoader loader=selected.getClass().getClassLoader();
        if(loader==null)return unavailable("SELECTED_ITEM_LOADER_UNAVAILABLE");
        try {
            Class<?> of6=Class.forName("Of6",false,loader);
            Class<?> gg6=Class.forName("gg6",false,loader);
            if(selected.getClass()!=of6)return unavailable("SELECTED_ITEM_NOT_SIGNED_OF6");
            Object metadata=declaredFieldValue(selected,"case",gg6);
            if(metadata==null||metadata.getClass()!=gg6)
                return unavailable("SIGNED_OF6_GG6_UNAVAILABLE");
            Object mediaId=declaredFieldValue(selected,"if",String.class);
            // Signed gg6.new()->Bundle: fields 0/1/2 = title/artist/albumTitle.
            Object title=declaredFieldValue(metadata,"if",CharSequence.class);
            Object artist=declaredFieldValue(metadata,"for",CharSequence.class);
            Object album=declaredFieldValue(metadata,"new",CharSequence.class);
            String t=title instanceof CharSequence?title.toString():null;
            String a=artist instanceof CharSequence?artist.toString():null;
            String b=album instanceof CharSequence?album.toString():null;
            boolean ok=t!=null&&!t.isEmpty()&&a!=null&&!a.isEmpty()
                &&b!=null&&!b.isEmpty();
            return new SignedOf6Metadata(ok?"SIGNED_SELECTED_OF6_GG6_COMPLETE"
                :"SIGNED_SELECTED_OF6_GG6_PARTIAL",
                mediaId instanceof String?(String)mediaId:null,t,a,b);
        } catch(Throwable failure){return unavailable("SIGNED_OF6_METADATA_INSPECTION_FAILED");}
    }

    /** Export bypasses the routine log tail and priority-ring eviction. */
    static void writeTo(OutputStream out) throws IOException {
        ArrayList<String> copy = new ArrayList<>();
        synchronized (A1530IdBSessionAudit.class) {
            copy.add("event=A1_530_IDB_AUDIT_SECTION;origin=OWNER_EXPORT;status=BEGIN;thread=OTHER");
            copy.add("event=A1_530_IDB_AUDIT_SUMMARY;reads=" + reads
                + ";selected_reads=" + selectedReads + ";factory_probes=" + factoryProbes
                + ";child_events=" + childEvents + ";child_retained=" + CHILD_EVIDENCE.size()
                + ";child_duplicate_suppressed=" + childDuplicateSuppressed
                + ";child_evicted=" + childEvictions + ";child_capacity=" + MAX_CHILD_EVIDENCE
                + ";selected_ds_events=" + preparedEvents
                + ";retained_frames=" + FRAMES.size() + ";frame_capacity=" + MAX_FRAMES
                + ";evicted_frames=" + framesEvicted
                + ";graph_scan_inaccessible=" + graphScanErrors
                + ";playback_context_events=" + playbackContextEvents
                + ";playback_contexts_retained=" + PLAYBACK_CONTEXTS.size()
                + ";playback_contexts_evicted=" + playbackContextEvicted
                + ";playback_context_capacity=" + MAX_PLAYBACK_CONTEXTS
                + ";proof=NONE_UNTIL_EXISTING_EXACT_GATE;thread=OTHER");
            for (Map.Entry<String, Long> failure : FAILURES.entrySet())
                copy.add("event=A1_530_IDB_GATE_HISTOGRAM;gate=" + failure.getKey()
                    + ";calls=" + failure.getValue() + ";thread=OTHER");
            for (String child : CHILD_EVIDENCE.values()) copy.add(child);
            for (PlaybackContext playback : PLAYBACK_CONTEXTS.values())
                copy.add(playback.result());
            ArrayList<Frame> ordered=new ArrayList<>(FRAMES.values());
            for(int i=0;i<ordered.size();i++) {
                Frame f=ordered.get(i);
                Frame preceding=i>0?ordered.get(i-1):null;
                Frame following=i+1<ordered.size()?ordered.get(i+1):null;
                // A1-542 transition lag and A1-548 adjacent observed Period context are
                // diagnostic only. They never supply an ID, select a track or prove a join.
                String previous="UNKNOWN_NOT_PROOF";
                if(preceding!=null && preceding.epoch!=f.epoch
                        &&!"NONE".equals(preceding.sourceTrackTitle)
                        &&!"NONE".equals(f.snapshotTitle))
                    previous=preceding.sourceTrackTitle.equals(f.snapshotTitle)
                        ?"YES_NOT_PROOF":"NO_NOT_PROOF";
                copy.add(f.result()+";a1542_display_matches_previous_source_title="+previous);
                copy.add("event=A1_548_IDB_PERIOD_NEIGHBOR;origin=OBSERVED_PERIOD_FRAME_ORDER"
                    +";frame_seq="+f.sequence
                    +";current_epoch="+f.epoch+";current_period="+f.period+";current_source="+f.source
                    +";current_source_track_id="+f.sourceTrackId
                    +";current_source_track_token="+f.sourceTrackToken
                    +";previous_frame_seq="+(preceding==null?"NONE":String.valueOf(preceding.sequence))
                    +";previous_epoch="+(preceding==null?"NONE":String.valueOf(preceding.epoch))
                    +";previous_period="+(preceding==null?"NONE":preceding.period)
                    +";previous_source="+(preceding==null?"NONE":preceding.source)
                    +";previous_source_track_id="+(preceding==null?"NONE":preceding.sourceTrackId)
                    +";previous_source_track_token="+(preceding==null?"NONE":preceding.sourceTrackToken)
                    +";previous_source_track_title="+(preceding==null?"NONE":preceding.sourceTrackTitle)
                    +";next_frame_seq="+(following==null?"NONE":String.valueOf(following.sequence))
                    +";next_epoch="+(following==null?"NONE":String.valueOf(following.epoch))
                    +";next_period="+(following==null?"NONE":following.period)
                    +";next_source="+(following==null?"NONE":following.source)
                    +";next_source_track_id="+(following==null?"NONE":following.sourceTrackId)
                    +";next_source_track_token="+(following==null?"NONE":following.sourceTrackToken)
                    +";next_source_track_title="+(following==null?"NONE":following.sourceTrackTitle)
                    +";proof=CONTEXT_ONLY;thread=OTHER");
                copy.add(f.graph());
            }
            copy.add("event=A1_530_IDB_AUDIT_SECTION;origin=OWNER_EXPORT;status=END;thread=OTHER");
        }
        for (String line : copy) out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
    }
}
