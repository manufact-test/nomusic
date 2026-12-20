package pro.celikom.a1exitwitness;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Scoped, read-only FileInfo URL lineage for a later exact CacheKeyFactory
 * return value. The original signed FileInfo request, HTTP 2xx and owner epoch
 * are checked before registering an entry. Never stores audio or raw URL.
 *
 * A miss returns the original Yandex key unchanged (fail open).
 * A match produces a separate, stable per-audio-resource mode namespace,
 * leaving all old Yandex cache entries and all media objects untouched.
 */
final class NativeModeAudioCacheKeyScope {
    private static final long MAX_AGE_MS=120_000L;
    private static final int MAX=64;
    private static final String PREFIX="celikom-a1-mode-cache-v1-";
    private static final ArrayDeque<Entry> entries=new ArrayDeque<>();

    private static final class Entry {
        final byte[] uriHash;
        final String trackId, contentId;
        final boolean enabled;
        final long ownerEpoch,createdAt;
        Entry(byte[] uriHash,String trackId,String contentId,
                boolean enabled,long ownerEpoch,long createdAt) {
            this.uriHash=uriHash;this.trackId=trackId;this.contentId=contentId;
            this.enabled=enabled;this.ownerEpoch=ownerEpoch;this.createdAt=createdAt;
        }
    }

    private NativeModeAudioCacheKeyScope() {}

    static synchronized void remember(String url,String exactTrackId,
            boolean enabled,long ownerEpoch,long now) {
        if(!isExactTrackId(exactTrackId)||ownerEpoch<0||now<0)return;
        String version=contentId(url,enabled);
        if(version==null)return;
        byte[] digest=hash(url);
        if(digest==null)return;
        expire(now);
        entries.removeIf(e->Arrays.equals(e.uriHash,digest));
        entries.addLast(new Entry(digest,exactTrackId,version,enabled,
                ownerEpoch,now));
        while(entries.size()>MAX)entries.removeFirst();
    }

    static synchronized String scopedKey(String exactUri,String originalKey,
            boolean enabled,long ownerEpoch,long now) {
        if(originalKey==null||originalKey.isEmpty()||originalKey.length()>4096
                ||ownerEpoch<0||now<0)return originalKey;
        // Two issuer-attested factories may nest. A key already scoped by
        // this exact module is FINAL: never hash it again on a wrapper call.
        if(originalKey.startsWith(PREFIX))return originalKey;
        byte[] uri=hash(exactUri);
        if(uri==null)return originalKey;
        expire(now);
        for(Entry entry:entries) {
            if(entry.enabled!=enabled||entry.ownerEpoch!=ownerEpoch
                    ||!Arrays.equals(entry.uriHash,uri))continue;
            String payload=(enabled?"START":"STOP")+"|"+entry.trackId
                +"|"+entry.contentId+"|"+originalKey;
            byte[] fingerprint=hash(payload);
            return fingerprint==null?originalKey:PREFIX+hex(fingerprint);
        }
        return originalKey;
    }

    static synchronized void clear() {entries.clear();}

    private static void expire(long now) {
        entries.removeIf(e->now<e.createdAt||now-e.createdAt>MAX_AGE_MS);
    }

    private static String contentId(String raw,boolean enabled) {
        if(raw==null||raw.length()>2048)return null;
        try {
            URI uri=new URI(raw);
            String scheme=uri.getScheme(),host=uri.getHost(),path=uri.getRawPath();
            if(!"https".equalsIgnoreCase(scheme)||host==null||path==null
                    ||uri.getRawUserInfo()!=null||uri.getRawFragment()!=null)return null;
            boolean our="api.celikom.com".equalsIgnoreCase(host);
            if(enabled) {
                if(!our || !path.matches("/api/v1/audio/[1-9][0-9]{0,17}"))
                    return null;
                return path; // stable content ID; never use bearer token query
            }
            if(our||host.length()>255)return null;
            // Keep the entire canonical URI digest for publisher editions and
            // CDN tokenized originals; do not infer album/edition from a filename.
            byte[] signedSourceHash=hash(uri.toASCIIString());
            return signedSourceHash==null?null:hex(signedSourceHash);
        }catch(Exception invalid){return null;}
    }

    private static boolean isExactTrackId(String trackId) {
        return trackId!=null&&trackId.matches("[1-9][0-9]{0,23}");
    }
    private static byte[] hash(String text) {
        if(text==null||text.length()>4096)return null;
        try{return MessageDigest.getInstance("SHA-256")
                .digest(text.getBytes(StandardCharsets.UTF_8));}
        catch(Exception unavailable){return null;}
    }
    private static String hex(byte[] value) {
        char[] chars="0123456789abcdef".toCharArray(),out=new char[value.length*2];
        for(int i=0;i<value.length;i++) {
            out[i*2]=chars[(value[i]>>4)&15];
            out[i*2+1]=chars[value[i]&15];
        }
        return new String(out);
    }
}
