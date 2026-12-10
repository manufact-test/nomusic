package pro.celikom.a1exitwitness;

public final class NativeYandexTrackLinkTest {
    private static int cases;
    private static void equal(String input, String expected) {
        cases++;
        String got=NativeYandexTrackLink.trackId(input);
        if (!java.util.Objects.equals(got, expected)) {
            throw new AssertionError("link parse: expected "+expected+" got "+got);
        }
    }

    public static void main(String[] args) {
        equal("12345","12345");
        equal(" https://music.yandex.ru/track/12345 ","12345");
        equal("https://music.yandex.ru/album/999/track/12345?utm_source=share","12345");
        equal("https://music.yandex.ru/track/12345#playlist","12345");
        equal("0",null);
        equal("-123",null);
        equal("1".repeat(25),null);
        equal("https://music.yandex.ru/track/0",null);
        equal("https://music.yandex.ru/album/999",null);
        equal("https://music.yandex.ru/album/x/track/12345",null);
        equal("http://music.yandex.ru/track/12345",null);
        equal("https://music.yandex.ru.evil.test/track/12345",null);
        equal("https://evil.test/?next=https://music.yandex.ru/track/12345",null);
        equal("https://user@music.yandex.ru/track/12345",null);
        equal("not-a-track",null);
        equal(null,null);
        System.out.println("PASS: "+cases+" strict Yandex Track ID link cases");
    }
}
