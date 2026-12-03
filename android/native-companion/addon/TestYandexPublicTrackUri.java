package pro.celikom.nativeprobe.identitydiag;

public final class TestYandexPublicTrackUri {
    public static void main(String[] args) {
        accept("https://music.yandex.ru/album/17497301/track/78608850",
                "17497301", "78608850");
        accept("https://music.yandex.com/album/1/track/2?utm_source=test#share",
                "1", "2");
        reject(null);
        reject("");
        reject("http://music.yandex.ru/album/1/track/2");
        reject("https://evil.example/album/1/track/2");
        reject("https://user@music.yandex.ru/album/1/track/2");
        reject("https://music.yandex.ru:443/album/1/track/2");
        reject("https://music.yandex.ru/album/0/track/2");
        reject("https://music.yandex.ru/album/1/track/0");
        reject("https://music.yandex.ru/track/2");
        reject("https://music.yandex.ru/album/%31/track/2");
        reject("https://music.yandex.ru/album/1/track/2/extra");
        reject("https://music.yandex.ru/album/1234567890123456789012345/track/2");
        reject("https://music.yandex.ru/album/1/track/2\n");
        System.out.println("PASS: public Yandex track URL candidates remain bounded and host/path pinned");
    }

    private static void accept(String url, String album, String track) {
        YandexPublicTrackUri.Candidate result = YandexPublicTrackUri.parse(url);
        if (result == null || !album.equals(result.albumId) || !track.equals(result.trackId))
            throw new AssertionError("Expected candidate " + album + "/" + track + " for " + url);
    }

    private static void reject(String url) {
        if (YandexPublicTrackUri.parse(url) != null)
            throw new AssertionError("Unexpected public track candidate for " + url);
    }
}
