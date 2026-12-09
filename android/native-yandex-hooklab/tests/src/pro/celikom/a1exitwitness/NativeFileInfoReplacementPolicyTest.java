package pro.celikom.a1exitwitness;

import java.util.HashMap;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;

/** The FileInfo route is request-scoped and server-grant-scoped, not legacy-allowlist-scoped. */
public final class NativeFileInfoReplacementPolicyTest {
    private static final long NOW=1796800000000L;
    private static final String ORIGIN="https://api.celikom.com";
    private static final String TOKEN=
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String TRACK="987654321012345678901234";

    private static void check(boolean value,String label) {
        if(!value)throw new AssertionError(label);
    }

    private static Map<String,Object> legacyResponse() {
        Map<String,Object> fields=new HashMap<>();
        fields.put("found",true);
        fields.put("replacement_id",42);
        fields.put("audio_url","/api/v1/audio/42?token="+TOKEN
            +"&expires="+((NOW+300000L)/1000L)+"&sid=8");
        fields.put("duration_ms",180000);
        fields.put("mime_type","audio/mpeg");
        fields.put("version",2);
        fields.put("gain_db",0.0);
        fields.put("gain_applied",false);
        fields.put("expires_at",(NOW+300000L)/1000L);
        fields.put("cache_ttl_seconds",120);
        return fields;
    }

    public static void main(String[] args) {
        check(NativeFileInfoReplacementPolicy.allowsTrackId(TRACK),
            "ANY_EXACT_NUMERIC_FILEINFO_TRACKID_ACCEPTED");
        check(!NativeTrackIdBetaPolicy.allows(TRACK),
            "NEW_FILEINFO_PATH_IS_NOT_LEGACY_ALLOWLIST");
        check(!NativeFileInfoReplacementPolicy.allowsTrackId("0")
            && !NativeFileInfoReplacementPolicy.allowsTrackId("0123")
            && !NativeFileInfoReplacementPolicy.allowsTrackId("track"),
            "MALFORMED_TRACKID_REJECTED");

        Map<String,Object> response=legacyResponse();
        NativeGrantContract.Grant parsed=NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,response,ORIGIN);
        check(parsed!=null && TRACK.equals(parsed.trackId)
            && parsed.albumId==null && parsed.editionId==null,
            "SIGNED_RESOLVE_BOUND_TO_EXACT_REQUEST_TRACKID");
        NativeGrantContract.Grant signed=NativeFileInfoReplacementPolicy.signedGrant(
            TRACK,parsed,ORIGIN,NOW);
        check(signed!=null && TRACK.equals(signed.trackId)
            && "audio/mpeg".equals(signed.mimeType),
            "FILEINFO_SIGNED_MP3_GRANT_ACCEPTED");
        check(NativeFileInfoReplacementPolicy.signedGrant(
            "123456789",parsed,ORIGIN,NOW)==null,
            "GRANT_CANNOT_MIGRATE_TO_ANOTHER_TRACK");
        check(NativeTrackIdBetaPolicy.parseTrialResolve(
            TRACK,response,ORIGIN)==null,
            "OLD_CHILD_FACTORY_TRIAL_ALLOWLIST_REMAINS_SEPARATE");

        Map<String,Object> mismatch=new HashMap<>(response);
        mismatch.put("track_id","123456789");
        check(NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,mismatch,ORIGIN)==null,
            "PRESENT_MISMATCHED_TRACK_ID_REJECTED");
        Map<String,Object> noEntitlement=new HashMap<>(response);
        noEntitlement.put("entitled",false);
        check(NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,noEntitlement,ORIGIN)==null,
            "EXPLICIT_FALSE_ENTITLEMENT_REJECTED");
        Map<String,Object> wrongMime=new HashMap<>(response);
        wrongMime.put("mime_type","audio/mp4");
        check(NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,wrongMime,ORIGIN)==null,
            "MP4_NOT_RELABELLED_AS_MP3");
        Map<String,Object> noSession=new HashMap<>(response);
        noSession.put("audio_url",((String)response.get("audio_url")).replace("&sid=8",""));
        check(NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,noSession,ORIGIN)==null,
            "UNBOUND_AUDIO_TICKET_REJECTED");
        Map<String,Object> wrongExpiry=new HashMap<>(response);
        wrongExpiry.put("expires_at",((NOW+301000L)/1000L));
        NativeGrantContract.Grant expiryGrant=NativeFileInfoReplacementPolicy.parseResolve(
            TRACK,wrongExpiry,ORIGIN);
        check(NativeFileInfoReplacementPolicy.signedGrant(
            TRACK,expiryGrant,ORIGIN,NOW)==null,
            "URL_EXPIRY_MUST_MATCH_GRANT_EXPIRY");

        System.out.println("CELIKOM_FILEINFO_ANY_TRACKID_SIGNED_GRANT_PASS");
    }
}
