package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** Explicit support submission only. Never forwards diagnostic lines, IDs,
 * timestamps, source fingerprints, URLs, credentials or other songs. */
final class NativeSupportEvidence {
    private static final long MAX_AGE_MS=300000L;
    private static final int MAX_STATUS=16,MAX_MODE=6,MAX_PAYLOAD=7500;
    private static Set<String> codes(String values) {
        return new HashSet<>(Arrays.asList(values.split(" ")));
    }
    private static final Set<String> STAGES=codes(
        "AUTH AUTH_REFRESH HTTP FILEINFO_BIND FILEINFO_CAPTURE FILEINFO_IDENTITY_WAIT "
        +"PRESENCE_CALLBACK PRESENCE_DECISION PRESENCE_REQUEST WINDOW_EXACT_QUERY "
        +"WINDOW_EXACT_RESULT WINDOW_MATCHED_ID WINDOW_IDENTITY_AUDIT "
        +"METADATA_QUERY_STARTED METADATA_QUERY_RESULT A1_603_UI_PLAYBACK_GATE "
        +"A1_607_UI_PLAYBACK_RECHECK A1_611_UI_PROVEN_PLAYBACK_OVERRIDE "
        +"IDB_PRESENCE_RESPONSE IDB_PRESENCE_STORE IDB_PRESENCE_GET IDB_PRESENCE_ID_RESOLVE "
        +"IDB_PRESENCE_IDENTITY_CHECK IDB_PRESENCE_PROVIDER IDB_PRESENCE_REFRESH "
        +"SUGGEST_GATE SUGGEST_IDB_REUSE SUGGEST_POST SUGGEST_RESULT SUGGEST_RECEIPT UPLOAD_IDB_REUSE");
    private static final Set<String> OUTCOMES=codes(
        "READY STARTED COMPLETED FAILED REJECTED BOUND NO_MATCH PENDING CAPTURED "
        +"MEASURED APPLIED CANCELLED STALE_DROP CACHE_HIT DEDUPED SKIPPED VERIFIED "
        +"OBSERVED CONFIRMED WAITING APPROVED NONE UNKNOWN ERROR SUCCESS DELIVERED "
        +"QUEUED STORED REUSED CURRENT_MATCH GET_VERIFIED IGNORED ACCEPTED AMBIGUOUS "
        +"FOUND NOT_FOUND RESOLVED EXACT UNAVAILABLE");
    private static final Set<String> REASONS=codes(
        "TOKEN_READY ACCESS_TOKEN_EXPIRING TOKEN_REFRESHED REFRESH_FAILED PRESENCE_QUERY "
        +"JSON_RESPONSE LOGIN_REQUIRED HTTP_404 HTTP_429 HTTP_5XX HTTP_REJECTED "
        +"NETWORK_OR_RESPONSE_ERROR INVALID_STATUS INVALID_REQUEST TRACK_CHANGED "
        +"NO_EXACT_IDB_PROOF NO_EXACT_PUBLISHER_TRACK_ID NO_UNIQUE_CANDIDATE "
        +"NO_UNIQUE_CURRENT_REVISION_CANDIDATE SELECTED_EXACT_CELIKOM_READ_AND_PLAYING "
        +"SIGNED_READ_NOT_JOINED UI_READ_NO_SOURCE_RECORD UI_READ_NO_CURRENT_OPEN "
        +"UI_READ_CONFLICT UI_READ_OTHER_PUBLISHER UI_READ_CHILD_NOT_CURRENT_POSITIVE "
        +"UI_READ_EXACT_OPEN_NOT_POSITIVE UI_READ_NO_EXACT_OPEN_RESOURCE "
        +"CATALOGUE_UNKNOWN CATALOGUE_NONE IDB_SOURCE_GAP TRACK_OR_ACCOUNT_CHANGED "
        +"UI_IDENTITY_MISMATCH INVALID_REQUEST_CORRELATION REQUEST_ALREADY_ACTIVE "
        +"SAME_SONG_ACCOUNT_REVISION NONE_NONE AUDIO_NONE TRACK_REQUEST_SUBMITTED "
        +"TRACK_ALREADY_APPROVED VERIFIED_GET_FINAL_IDB_CHECK METADATA_MISSING_ARTIST "
        +"NO_EXACT_CURRENT_OWNER OWNER_TUPLE_MISMATCH EXACT_SOURCE_TRACK_NO_FILEINFO "
        +"APPROVED PENDING NONE UNKNOWN AMBIGUOUS NOT_FOUND FOUND REJECTED OWNER_DISABLED "
        +"SESSION_NOT_READY CURRENT_OWNER_CHANGED TRACK_CHANGED_DURING_REQUEST");
    private static final Set<String> MODE_STAGES=codes(
        "START_TAP START_MODE_APPLIED STOP_TAP STOP_CONTROL_COMMITTED STOP_RESTART_REQUEST "
        +"PROCESS_MODE_LOADED RESTART_GATE RESTART_REQUEST");
    private static final Set<String> MODE_DETAILS=codes(
        "EXPLICIT RESTART_PENDING NO_RESTART PRIVATE_PREF MODE_PERSIST_FAILED "
        +"PERSISTED_AND_AUTHORIZED PERSISTED RESTART_REQUESTED");
    private static final Pattern READ=Pattern.compile(
        "^READ_SRC_([0-9]+)_SEL_([0-9]+)_OPEN_(START|STOP)_OPEN_EPOCH_([0-9]+)"
        +"_BIRTH_EPOCH_-?[0-9]+_READ_(START|STOP)_READ_EPOCH_([0-9]+)"
        +"_KIND_(CELIKOM|UNKNOWN)_PATCH_[0-9]+_PATCH_EPOCH_-?[0-9]+_JOIN_EXACT"
        +"_A615_R_(OWN_NET|OTHER_NET|FILE|CONTENT|OTHER|UNKNOWN)"
        +"_U([A-F0-9]{12}|NONE)_K([SPX])([A-F0-9]{12}|NONE)$");
    private static final Pattern KEY=Pattern.compile(
        "^U([A-F0-9]{12}|NONE)_I(?:[A-F0-9]{12}|NONE)_O([A-F0-9]{12}|NONE)$");
    private static final Set<String> KEY_DECISIONS=codes(
        "START_SCOPED START_UNCHANGED STOP_SCOPED STOP_UNCHANGED");
    private NativeSupportEvidence() {}

    private static Map<String,String> fields(String line) {
        Map<String,String> fields=new HashMap<>();
        if(line==null||line.length()>4096)return fields;
        for(String part:line.split(";")) {
            int p=part.indexOf('=');
            if(p>0&&fields.put(part.substring(0,p),part.substring(p+1))!=null)
                return new HashMap<>();
        }
        return fields;
    }
    private static long number(String value) {
        try{return Long.parseLong(value);}catch(Exception absent){return -1L;}
    }
    private static boolean recent(long now,long then,long age) {
        return then>=0&&then<=now&&now-then<=age;
    }
    private static String category(String value,String choices) {
        return value!=null&&codes(choices).contains(value)?value:"unknown";
    }
    private static String allowed(String value,Set<String> choices) {
        return value!=null&&choices.contains(value)?value:"OTHER";
    }
    private static void retain(ArrayList<JSONObject> rows,JSONObject row,int max) {
        rows.add(row);if(rows.size()>max)rows.remove(0);
    }
    private static boolean isCurrent(Map<String,String> row,long revision,long epoch,String digest) {
        return digest!=null&&!"NONE".equals(digest)&&digest.equals(row.get("media_digest"))
            &&revision==number(row.get("revision"))&&epoch==number(row.get("owner_epoch"))
            &&"0".equals(row.get("prefetch_proven"));
    }

    static JSONObject collect(int sdk,boolean enabled,boolean signed,boolean bootstrap,
            String requestedMode,NativeCurrentSong.State state,NativeCurrentSong.Snapshot pinned,
            long ownerEpoch,String mediaDigest,String main,String[] reads,String modeLog,
            long elapsed,long wall) throws Exception {
        boolean song=pinned!=null;
        JSONObject out=new JSONObject().put("schemaVersion",1).put("scope",song?"song":"general")
            .put("sdk",sdk).put("enabled",enabled).put("signedIn",signed)
            .put("bootstrapPending",bootstrap)
            .put("requestedMode",category(requestedMode,"start stop unknown"));
        if(state!=null&&state.ownerEpoch==ownerEpoch) {
            out.put("connection",category(state.connectionStatus,"working connecting error original"))
                .put("sessionSuspended",state.sessionSuspended);
        }
        ArrayList<JSONObject> modeRows=new ArrayList<>();
        if(modeLog!=null)for(String line:modeLog.split("\n")) {
            Map<String,String> f=fields(line);
            long at=number(f.get("wall_ms"));
            if(!"CELIKOM_MODE_SWITCH".equals(f.get("event"))||!"MAIN_CONTROL".equals(f.get("origin"))
                    ||!MODE_STAGES.contains(f.get("stage"))||!recent(wall,at,600000L))continue;
            String mode=f.get("mode"),on=f.get("enabled");
            if(!("START".equals(mode)||"STOP".equals(mode))||!("YES".equals(on)||"NO".equals(on)))continue;
            retain(modeRows,new JSONObject().put("stage",f.get("stage")).put("mode",mode)
                .put("enabled","YES".equals(on)).put("ageMs",wall-at)
                .put("reason",allowed(f.get("detail"),MODE_DETAILS)),MAX_MODE);
        }
        out.put("modes",new JSONArray(modeRows));
        // General tickets never include a song identity, playback state or song history.
        if(!song)return out;
        if(state==null||state.song==null||state.revision!=pinned.revision
                ||!pinned.id.equals(state.song.id)||state.ownerEpoch!=ownerEpoch)return out;
        out.put("playback",category(state.playbackStatus,"playing paused buffering unknown"))
            .put("catalogue",category(state.versionStatus,"approved pending rejected none unknown"))
            .put("catalogueFailure",category(state.versionFailure,
                "login_required http_404 http_429 http_5xx http_rejected invalid_status network_or_response_error"))
            .put("refreshing",state.versionStatusRefreshing)
            .put("publisherIdentity",state.hasPublisherIdentity());
        ArrayList<JSONObject> status=new ArrayList<>();
        ArrayList<String> joins=new ArrayList<>();
        ArrayList<Map<String,String>> cache=new ArrayList<>();
        if(main!=null)for(String line:main.split("\n")) {
            Map<String,String> f=fields(line);
            String event=f.get("event");
            // Priority section duplicates already retained rows; do not treat it as later history.
            if("MAINLINE_SWITCH_PRIORITY_SECTION".equals(event))break;
            if("CELIKOM_SONG_STATUS_TRACE".equals(event)) {
                long at=number(f.get("elapsed_ms"));
                if(!isCurrent(f,pinned.revision,ownerEpoch,mediaDigest)
                        ||!recent(elapsed,at,MAX_AGE_MS)||!STAGES.contains(f.get("stage")))continue;
                JSONObject row=new JSONObject().put("stage",f.get("stage"))
                    .put("result",allowed(f.get("outcome"),OUTCOMES))
                    .put("reason",allowed(f.get("reason"),REASONS)).put("ageMs",elapsed-at);
                long duration=number(f.get("duration_ms"));
                if(duration>=0&&duration<=MAX_AGE_MS)row.put("durationMs",duration);
                retain(status,row,MAX_STATUS);
            } else if("A1_561_FIRST_POSITIVE_READ_OWNER_JOIN".equals(event)
                    &&pinned.id.equals(f.get("media_session_id"))
                    &&pinned.revision==number(f.get("metadata_revision"))
                    &&recent(elapsed,number(f.get("observed_at_ms")),MAX_AGE_MS)
                    &&"MATCH".equals(f.get("owner_selection"))&&"SAME".equals(f.get("data_source_relation"))) {
                String prefix=f.get("source_read");
                // Legacy log truncates read evidence to a 64-character prefix.
                // Match only the exact recorded positive read, never a neighbouring source.
                if(prefix!=null&&prefix.matches("SRC_[0-9]+_SEL_[0-9]+_OPEN_[A-Z0-9_]+")) {
                    joins.add(prefix);if(joins.size()>16)joins.remove(0);
                }
            } else if("A1_615_CACHE_KEY_DECISION".equals(event)&&KEY_DECISIONS.contains(f.get("origin"))) {
                cache.add(f);if(cache.size()>12)cache.remove(0);
            }
        }
        out.put("status",new JSONArray(status));
        // A1-615 key/URI fingerprints are used ONLY for an in-memory join and never emitted.
        if(reads!=null&&!joins.isEmpty())for(int n=joins.size()-1;n>=0;n--) {
            String prefix=joins.get(n);
            String match=null;boolean conflict=false;
            for(String read:reads)if(read!=null&&read.startsWith("READ_")) {
                String observed=read.substring(5).replaceAll("[^A-Z0-9_]","_");
                if(!observed.substring(0,Math.min(64,observed.length())).equals(prefix))continue;
                Matcher m=READ.matcher(read);
                if(!m.matches()||number(m.group(6))!=ownerEpoch)continue;
                if(match!=null&&!match.equals(read)){conflict=true;break;}
                match=read;
            }
            if(conflict||match==null)continue;
            Matcher m=READ.matcher(match);if(!m.matches())continue;
            JSONObject src=new JSONObject().put("scope","joined_positive_read")
                .put("openMode",m.group(3)).put("readMode",m.group(5))
                .put("kind",m.group(7)).put("route",m.group(8))
                .put("keyKind",m.group(10));
            String decision=null;boolean keyConflict=false;
            if(!"NONE".equals(m.group(9))&&!"NONE".equals(m.group(11)))
                for(Map<String,String> row:cache) {
                    Matcher k=KEY.matcher(row.getOrDefault("error",""));
                    if(k.matches()&&k.group(1).equals(m.group(9))&&k.group(2).equals(m.group(11))) {
                        String observed=row.get("origin");
                        if(decision!=null&&!decision.equals(observed)){keyConflict=true;break;}
                        decision=observed;
                    }
                }
            if(!keyConflict&&decision!=null)src.put("keyDecision",decision);
            out.put("source",src);break;
        }
        return out;
    }

    /** Preserve message, ticket identity and actual app version. Diagnostics
     * shrink before the existing 8 KiB request bound; never make extra calls. */
    static void attach(JSONObject request,JSONObject evidence,boolean song,String version) throws Exception {
        if(version==null)return;
        request.put("client",new JSONObject().put("platform","android").put("version",version));
        JSONObject holder=song?request.getJSONObject("report"):new JSONObject()
            .put("schema_version",1).put("version",version);
        String legacyVersion=song?holder.optString("version","1.0.0"):null;
        if(song)holder.put("version",version);
        JSONObject diagnostics=holder.optJSONObject("diagnostics");
        if(diagnostics==null){diagnostics=new JSONObject();holder.put("diagnostics",diagnostics);}
        if(evidence!=null)diagnostics.put("android",evidence);
        if(!song&&evidence!=null)request.put("support_diagnostics",holder);
        while(evidence!=null&&bytes(request)>MAX_PAYLOAD
                &&(dropFirst(evidence,"status")||dropFirst(evidence,"modes")))evidence.put("truncated",true);
        if(bytes(request)>MAX_PAYLOAD) {
            diagnostics.remove("android");
            if(!song)request.remove("support_diagnostics");
        }
        // Extremely escaped legacy-sized messages must not become unsendable.
        if(bytes(request)>8192) {
            request.remove("client");
            if(song)holder.put("version",legacyVersion);
        }
    }
    private static boolean dropFirst(JSONObject object,String key) throws Exception {
        JSONArray before=object.optJSONArray(key);
        if(before==null||before.length()==0)return false;
        JSONArray retained=new JSONArray();
        for(int i=1;i<before.length();i++)retained.put(before.get(i));
        object.put(key,retained);return true;
    }
    private static int bytes(JSONObject request) {
        return request.toString().getBytes(StandardCharsets.UTF_8).length;
    }
}
