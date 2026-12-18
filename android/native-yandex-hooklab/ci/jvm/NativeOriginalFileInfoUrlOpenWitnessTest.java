package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class NativeOriginalFileInfoUrlOpenWitnessTest {
    private static final String ORIGINAL_A =
        "https://music.example.test/get-mp3/asset-a?token=private";
    private static final String ORIGINAL_B =
        "https://music.example.test/get-mp3/asset-b?token=private";
    private static final class OriginalFileInfo {
        final List<String> urls;
        final String codec;
        OriginalFileInfo(String... originalUrls) {
            urls=Arrays.asList(originalUrls);
            codec="aac";
        }
    }
    private static final class OriginalResponse {
        final OriginalFileInfo result;
        OriginalResponse(String url) {result=new OriginalFileInfo(url);}
    }
    private static void eq(String expected,String actual) {
        if(!expected.equals(actual))
            throw new AssertionError("Expected "+expected+" found "+actual);
    }
    private static void truth(boolean value) {
        if(!value)throw new AssertionError("Expected true");
    }
    private static NativeOriginalFileInfoUrlOpenWitness stage(long t) {
        NativeOriginalFileInfoUrlOpenWitness probe=
            new NativeOriginalFileInfoUrlOpenWitness();
        List<String> urls=CelikoFileInfoResponsePatcher.originalUrlCandidates(
            new OriginalResponse(ORIGINAL_A));
        truth(urls.size()==1 && urls.contains(ORIGINAL_A));
        eq("ORIGINAL_URLS_CAPTURED_WHILE_STOP",
            probe.observeOriginalFileInfo("120001",urls,true,200,7,false,t));
        return probe;
    }
    private static void stopToStartFirstOpen() {
        NativeOriginalFileInfoUrlOpenWitness probe=stage(100);
        Object source=new Object();
        eq("STOP_FILEINFO_TO_START_FIRST_OPEN_URI_MATCH",
           probe.observeOriginalFirstOpen(source,ORIGINAL_A,7,true,200));
        eq("SOURCE_ALREADY_OPEN_ATTEMPTED",
           probe.observeOriginalFirstOpen(source,ORIGINAL_A,7,true,201));
        eq("ORIGINAL_URL_NO_EXACT_MATCH",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_B,7,true,202));
    }
    private static void stopToStopUsesOriginal() {
        NativeOriginalFileInfoUrlOpenWitness probe=stage(100);
        eq("STOP_FILEINFO_TO_STOP_FIRST_OPEN_URI_MATCH",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,false,200));
    }
    private static void startEpochAndExpiryReject() {
        NativeOriginalFileInfoUrlOpenWitness probe=stage(100);
        eq("STALE_EPOCH_ORIGINAL_URL_COLLISION",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,8,true,200));
        eq("ORIGINAL_URL_NO_EXACT_MATCH",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,true,
               100+NativeOriginalFileInfoUrlOpenWitness.TTL_MS+1));
    }
    private static void requestAndResponseMustBePublisherSigned() {
        NativeOriginalFileInfoUrlOpenWitness probe=
            new NativeOriginalFileInfoUrlOpenWitness();
        List<String> urls=Arrays.asList(ORIGINAL_A);
        eq("RESPONSE_NOT_ATTESTED",
           probe.observeOriginalFileInfo("120001",urls,false,200,7,false,100));
        eq("RESPONSE_NOT_ATTESTED",
           probe.observeOriginalFileInfo("120001",urls,true,500,7,false,100));
        eq("RESPONSE_NOT_ATTESTED",
           probe.observeOriginalFileInfo("foo",urls,true,200,7,false,100));
        eq("ORIGINAL_URL_NO_EXACT_MATCH",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,true,200));
    }
    private static void ambiguousOriginalUrlsFailClosed() {
        NativeOriginalFileInfoUrlOpenWitness probe=stage(100);
        eq("ORIGINAL_URLS_CAPTURED_WHILE_STOP",
           probe.observeOriginalFileInfo("120002",Arrays.asList(ORIGINAL_A),
               true,200,7,false,101));
        eq("AMBIGUOUS_ORIGINAL_URL",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,true,200));
    }
    private static void startCaptureDoesNotBecomeStopCandidate() {
        NativeOriginalFileInfoUrlOpenWitness probe=
            new NativeOriginalFileInfoUrlOpenWitness();
        eq("ORIGINAL_URLS_CAPTURED_WHILE_START",
           probe.observeOriginalFileInfo("120001",Arrays.asList(ORIGINAL_A),
               true,200,7,true,100));
        eq("START_ERA_ORIGINAL_URL_ONLY",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,true,200));
    }
    private static void stopStartUrlCollisionFailsClosed() {
        NativeOriginalFileInfoUrlOpenWitness probe=stage(100);
        eq("ORIGINAL_URLS_CAPTURED_WHILE_START",
           probe.observeOriginalFileInfo("120001",Arrays.asList(ORIGINAL_A),
               true,200,7,true,102));
        eq("START_STOP_URL_COLLISION",
           probe.observeOriginalFirstOpen(new Object(),ORIGINAL_A,7,true,200));
    }
    private static void invalidUrlsCannotEnter() {
        NativeOriginalFileInfoUrlOpenWitness probe=
            new NativeOriginalFileInfoUrlOpenWitness();
        eq("ORIGINAL_URLS_INVALID_OR_DUPLICATED",
           probe.observeOriginalFileInfo("120001",
               Arrays.asList("file:///data/local/secret"),
               true,200,7,false,100));
        eq("ORIGINAL_URLS_INVALID_OR_DUPLICATED",
           probe.observeOriginalFileInfo("120001",
               Arrays.asList(ORIGINAL_A,ORIGINAL_A),
               true,200,7,false,100));
        eq("FIRST_OPEN_URI_UNAVAILABLE",
           probe.observeOriginalFirstOpen(new Object(),
               "file:///data/local/secret",7,true,200));
    }
    private static void responseExtractorDoesNotModifyOriginal() {
        OriginalResponse body=new OriginalResponse(ORIGINAL_A);
        List<String> urls=CelikoFileInfoResponsePatcher.originalUrlCandidates(body);
        truth(urls.equals(Arrays.asList(ORIGINAL_A)));
        truth(body.result.urls.get(0).equals(ORIGINAL_A));
        truth(body.result.codec.equals("aac"));
        truth(CelikoFileInfoResponsePatcher.originalUrlCandidates(null).isEmpty());
    }
    public static void main(String[] args) {
        stopToStartFirstOpen();
        stopToStopUsesOriginal();
        startEpochAndExpiryReject();
        requestAndResponseMustBePublisherSigned();
        ambiguousOriginalUrlsFailClosed();
        startCaptureDoesNotBecomeStopCandidate();
        stopStartUrlCollisionFailsClosed();
        invalidUrlsCannotEnter();
        responseExtractorDoesNotModifyOriginal();
        System.out.println("A1_451_ORIGINAL_FILEINFO_URL_FIRST_OPEN_9_TESTS_PASS");
    }
}
