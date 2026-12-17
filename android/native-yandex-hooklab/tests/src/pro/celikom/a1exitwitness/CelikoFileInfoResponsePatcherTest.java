package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.lang.ref.WeakReference;

public final class CelikoFileInfoResponsePatcherTest {
    private static void check(boolean value,String label) {
        if(!value)throw new AssertionError(label);
    }

    private static final class GetFileInfoDto {
        private FileInfoDto downloadInfo=new FileInfoDto();
    }

    private static final class FileInfoDto {
        private List<String> urls=new ArrayList<>(Arrays.asList(
            "https://storage.yandex.net/original-a","https://storage.yandex.net/original-b"));
        private String url="https://storage.yandex.net/original-a";
        private String codec="aac";
        private String key="0123456789abcdef0123456789abcdef";
        private Integer bitrate=Integer.valueOf(192);
        private String trackId="132465315";
        private String label="keep";
    }

    // Deliberately obfuscated names: the competitor locates this DTO by shape.
    private static final class z2e {
        private List<String> u=new ArrayList<>(Arrays.asList(
            "https://storage.yandex.net/obfuscated"));
        private String c="aac";
        private String k="abcdef0123456789abcdef0123456789";
        private Integer b=Integer.valueOf(128);
    }
    private static final class q1 {
        private z2e p=new z2e();
    }

    public static void main(String[] args) {
        String replacement="https://api.celikom.com/api/v1/audio/123456?token=abc&expires=1900000000&sid=7";
        GetFileInfoDto body=new GetFileInfoDto();
        CelikoFileInfoResponsePatcher.Result result=
            CelikoFileInfoResponsePatcher.patch(body,replacement);
        check(result.applied,"NESTED_FILEINFO_PATCHED");
        check(result.objects==1,"ONE_FILEINFO_OBJECT");
        check(body.downloadInfo.urls.size()==1
            && replacement.equals(body.downloadInfo.urls.get(0)),"URL_LIST_REPLACED");
        check(replacement.equals(body.downloadInfo.url),"URL_FIELD_REPLACED");
        check("mp3".equals(body.downloadInfo.codec),"CODEC_REPLACED");
        check(CelikoCipherPassthrough.markerKey().equals(body.downloadInfo.key),
            "MARKER_KEY_REPLACED");
        check(Integer.valueOf(320).equals(body.downloadInfo.bitrate),"BITRATE_REPLACED");
        check("132465315".equals(body.downloadInfo.trackId),"TRACK_ID_PRESERVED");
        check("keep".equals(body.downloadInfo.label),"UNRELATED_FIELD_PRESERVED");

        q1 obfuscated=new q1();
        check(CelikoFileInfoResponsePatcher.hasFileInfoCandidate(obfuscated),
            "OBFUSCATED_DTO_FOUND_BY_SHAPE");
        check(FckResponseConstructorContract.eligibleForAudioReplacement(
            "123456789012345678901234",true,200,"FILEINFO_SHAPE"),
            "OBFUSCATED_DTO_RESPONSE_ELIGIBLE");
        CelikoFileInfoResponsePatcher.Result obfuscatedResult=
            CelikoFileInfoResponsePatcher.patch(obfuscated,replacement);
        check(obfuscatedResult.applied && obfuscatedResult.objects==1,
            "OBFUSCATED_DTO_PATCHED");
        check("mp3".equals(obfuscated.p.c)
            && CelikoCipherPassthrough.markerKey().equals(obfuscated.p.k)
            && replacement.equals(obfuscated.p.u.get(0))
            && Integer.valueOf(320).equals(obfuscated.p.b),
            "OBFUSCATED_FIELDS_REWRITTEN");

        GetFileInfoDto untouched=new GetFileInfoDto();
        CelikoFileInfoResponsePatcher.Result rejected=
            CelikoFileInfoResponsePatcher.patch(untouched,
                "https://example.invalid/audio/123?token=bad");
        check(!rejected.applied,"FOREIGN_HOST_REJECTED");
        check("aac".equals(untouched.downloadInfo.codec),"REJECTED_BODY_UNCHANGED");

        // A1-411: the original DTO must stay reachable after the Retrofit
        // callback returns. The bounded owner snapshot is responsible for it.
        String gcId="123456789012345678901233";
        GetFileInfoDto onlyTemporary=new GetFileInfoDto();
        WeakReference<GetFileInfoDto> weak=new WeakReference<>(onlyTemporary);
        check(CelikoFileInfoResponsePatcher.patch(
            onlyTemporary,replacement,gcId).applied,"TEMPORARY_DTO_PATCHED");
        onlyTemporary=null;
        System.gc();
        System.runFinalization();
        check(weak.get()!=null,"BOUNDED_CURRENT_DTO_STRONGLY_RETAINED");
        check(CelikoFileInfoResponsePatcher.restoreOriginalForCurrentTrack(
            gcId)==1,"GARBAGE_COLLECTABLE_RETROFIT_DTO_RESTORABLE");
        check(CelikoFileInfoResponsePatcher.reapplyAlternateForCurrentTrack(
            gcId,replacement)==1,"GARBAGE_COLLECTABLE_RETROFIT_DTO_REAPPLIED");

        // A1-410: exact signed publisher TrackID is the ONLY owner toggle key.
        // Show that a Stop can reverse the previous in-place mutation without
        // ever guessing a new original URL, and Start can reapply a NEW grant.
        String exactId="123456789012345678901234";
        GetFileInfoDto playing=new GetFileInfoDto();
        check(CelikoFileInfoResponsePatcher.patch(
            playing,replacement,exactId).applied,"OWNER_SNAPSHOT_PATCHED");
        check(CelikoFileInfoResponsePatcher.restoreOriginalForCurrentTrack(
            "999999999") == 0,"WRONG_TRACK_CANNOT_RESTORE");
        check("NO_SNAPSHOT_FOR_CURRENT_SIGNED_TRACK".equals(
            CelikoFileInfoResponsePatcher.currentTrackToggleFailureReason(
                "999999999",false)),"WRONG_TRACK_REASON_FIXED");
        check(replacement.equals(playing.downloadInfo.url),
            "WRONG_TRACK_DID_NOT_MUTATE");
        check(CelikoFileInfoResponsePatcher.restoreOriginalForCurrentTrack(
            exactId)==1,"OWNER_STOP_ORIGINAL_RESTORED");
        check("https://storage.yandex.net/original-a".equals(playing.downloadInfo.url)
                &&playing.downloadInfo.urls.size()==2
                &&"aac".equals(playing.downloadInfo.codec)
                &&"0123456789abcdef0123456789abcdef".equals(playing.downloadInfo.key)
                &&Integer.valueOf(192).equals(playing.downloadInfo.bitrate),
            "ALL_ORIGINAL_FIELDS_RESTORED");
        check(CelikoFileInfoResponsePatcher.restoreOriginalForCurrentTrack(
            exactId)==0,"REPEATED_STOP_IS_IDEMPOTENT");
        check("DTO_ALREADY_IN_TARGET_MODE".equals(
            CelikoFileInfoResponsePatcher.currentTrackToggleFailureReason(
                exactId,false)),"REPEATED_STOP_REASON_FIXED");
        String newer="https://api.celikom.com/api/v1/audio/123456?token=def&expires=1900000001&sid=8";
        check(CelikoFileInfoResponsePatcher.reapplyAlternateForCurrentTrack(
            exactId,"https://other.invalid/file.mp3")==0,
            "UNSIGNED_URL_CANNOT_REAPPLY");
        check(CelikoFileInfoResponsePatcher.reapplyAlternateForCurrentTrack(
            exactId,newer)==1,"OWNER_START_REPATCHED");
        check(newer.equals(playing.downloadInfo.url)
                &&newer.equals(playing.downloadInfo.urls.get(0))
                &&"mp3".equals(playing.downloadInfo.codec)
                &&CelikoCipherPassthrough.markerKey().equals(playing.downloadInfo.key),
            "START_APPLIES_CURRENT_SIGNED_URL");
        check(CelikoFileInfoResponsePatcher.reapplyAlternateForCurrentTrack(
            exactId,newer)==0,"REPEATED_START_IDEMPOTENT");
        check(CelikoFileInfoResponsePatcher.restoreOriginalForCurrentTrack(
            exactId)==1,"SECOND_STOP_STILL_REVERSIBLE");
        playing.downloadInfo.codec="opus"; // Publisher mutation must veto, never clobber.
        check(CelikoFileInfoResponsePatcher.reapplyAlternateForCurrentTrack(
            exactId,newer)==0,"MUTATED_PUBLISHER_DTO_REJECTED");
        check("opus".equals(playing.downloadInfo.codec)
                &&"https://storage.yandex.net/original-a"
                    .equals(playing.downloadInfo.url),
            "FAILED_REAPPLY_HAS_NO_PARTIAL_WRITES");
        check("DTO_FIELDS_CHANGED_AFTER_PATCH".equals(
            CelikoFileInfoResponsePatcher.currentTrackToggleFailureReason(
                exactId,true)),"PUBLISHER_DIVERGENCE_REASON_FIXED");
                System.out.println("CELIKOM_FILEINFO_RESPONSE_REPLACEMENT_PASS");
    }
}
