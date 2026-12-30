package pro.celikom.a1exitwitness;

import java.net.URI;

/** Exact Yandex Music track link or numeric ID; never infer identity from title. */
final class NativeYandexTrackLink {
    private NativeYandexTrackLink() {}

    static String trackId(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (exactId(value)) return value;
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || !"music.yandex.ru".equalsIgnoreCase(uri.getHost())
                    || uri.getRawUserInfo() != null || uri.getPort() != -1) return null;
            String path = uri.getPath();
            if (path == null) return null;
            String[] parts = path.split("/");
            if (parts.length == 3 && parts[0].isEmpty() && "track".equals(parts[1])
                    && exactId(parts[2])) return parts[2];
            if (parts.length == 5 && parts[0].isEmpty() && "album".equals(parts[1])
                    && exactId(parts[2]) && "track".equals(parts[3]) && exactId(parts[4])) {
                return parts[4];
            }
        } catch (Exception ignored) { /* Fail closed for noncanonical links. */ }
        return null;
    }

    static String publicTrackId(String raw) {
        String id=trackId(raw);
        return isPublicTrackId(id)?id:null;
    }

    static boolean isPublicTrackId(String value) {
        return value!=null&&value.matches("[1-9][0-9]{4,23}");
    }

    /** Only a canonical Yandex URL in MediaMetadata is proof of a public URI ID. */
    static String publicTrackIdFromUri(String raw) {
        if(raw==null)return null;
        String value=raw.trim();
        if(!value.startsWith("https://"))return null;
        return publicTrackId(value);
    }

    private static boolean exactId(String value) {
        return value != null && value.matches("[1-9][0-9]{0,23}");
    }
}
