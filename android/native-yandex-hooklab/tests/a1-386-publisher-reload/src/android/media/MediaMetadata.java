package android.media;
import java.util.HashMap;
public final class MediaMetadata {
    public static final String METADATA_KEY_MEDIA_ID="media_id";
    public static final String METADATA_KEY_MEDIA_URI="media_uri";
    public static final String METADATA_KEY_TITLE="title";
    public static final String METADATA_KEY_DURATION="duration";
    private final HashMap<String,String> strings=new HashMap<>();
    public MediaMetadata put(String key,String value){strings.put(key,value);return this;}
    public String getString(String key){return strings.get(key);}
}
