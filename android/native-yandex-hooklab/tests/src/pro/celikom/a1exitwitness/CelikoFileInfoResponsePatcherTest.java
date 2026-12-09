package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

        GetFileInfoDto untouched=new GetFileInfoDto();
        CelikoFileInfoResponsePatcher.Result rejected=
            CelikoFileInfoResponsePatcher.patch(untouched,
                "https://example.invalid/audio/123?token=bad");
        check(!rejected.applied,"FOREIGN_HOST_REJECTED");
        check("aac".equals(untouched.downloadInfo.codec),"REJECTED_BODY_UNCHANGED");

        System.out.println("CELIKOM_FILEINFO_RESPONSE_REPLACEMENT_PASS");
    }
}
