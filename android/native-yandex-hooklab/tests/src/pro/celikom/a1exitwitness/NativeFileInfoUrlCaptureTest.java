package pro.celikom.a1exitwitness;
import java.util.Arrays;
import java.util.List;

public final class NativeFileInfoUrlCaptureTest {
    private static final class AudioDto {
        List<String> urls;
        String codec="mp3";
        AudioDto(String... urls){this.urls=Arrays.asList(urls);}
    }
    private static final class Wrapper {
        AudioDto info;
        Wrapper back;
        Wrapper(AudioDto info){this.info=info;this.back=this;}
    }
    private static void assertEquals(int expected,int actual) {
        if(expected!=actual)throw new AssertionError(expected+" != "+actual);
    }
    public static void main(String[] args) {
        String origin="https://audio.music.yandex.net/download/1?token=redacted";
        String[] result=NativeFileInfoUrlCapture.exactOriginalUrls(
            new Wrapper(new AudioDto(origin,"https://audio2.music.yandex.net/download/1")));
        assertEquals(2,result.length);
        if(!origin.equals(result[0]))throw new AssertionError("URL changed");
        assertEquals(0,NativeFileInfoUrlCapture.exactOriginalUrls(new Wrapper(
            new AudioDto("not a URL"))).length);
        assertEquals(0,NativeFileInfoUrlCapture.exactOriginalUrls(null).length);
        System.out.println("NATIVE_FILEINFO_URL_CAPTURE_PASS");
    }
}
