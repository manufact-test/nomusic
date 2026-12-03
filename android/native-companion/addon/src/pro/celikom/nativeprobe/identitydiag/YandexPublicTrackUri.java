package pro.celikom.nativeprobe.identitydiag;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses only public Yandex track-link identity candidates. Never returns a raw URL. */
final class YandexPublicTrackUri {
    private static final Pattern PATH = Pattern.compile(
        "^/album/([1-9][0-9]{0,23})/track/([1-9][0-9]{0,23})/?$"
    );

    static final class Candidate {
        final String albumId;
        final String trackId;
        Candidate(String albumId, String trackId) {
            this.albumId = albumId;
            this.trackId = trackId;
        }
    }

    private YandexPublicTrackUri() {}

    static Candidate parse(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 2048) return null;
        try {
            URI uri = new URI(raw);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || !scheme.equalsIgnoreCase("https")) return null;
            if (host == null || !(host.equalsIgnoreCase("music.yandex.ru")
                    || host.equalsIgnoreCase("music.yandex.com"))) return null;
            if (uri.getRawUserInfo() != null || uri.getPort() != -1) return null;
            Matcher match = PATH.matcher(uri.getRawPath() == null ? "" : uri.getRawPath());
            if (!match.matches()) return null;
            return new Candidate(match.group(1), match.group(2));
        } catch (Exception ignored) {
            return null;
        }
    }
}
