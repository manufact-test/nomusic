package pro.celikom.a1exitwitness;

/** Pure JVM regression: no Android, Yandex package, network or audio required. */
public final class NativeModeAudioCacheKeyScopeTest {
    private static void equal(Object a,Object b) {
        if(!java.util.Objects.equals(a,b))
            throw new AssertionError("Expected "+a+" but got "+b);
    }
    private static void distinct(Object a,Object b) {
        if(java.util.Objects.equals(a,b))
            throw new AssertionError("Cache identities unexpectedly aliased");
    }
    private static void check(boolean value,String reason) {
        if(!value)throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        final String original="https://audio.music.yandex.net/get-mp3/track-2010?x=abc";
        final String another="https://audio.music.yandex.net/get-mp3/track-2010?x=def";
        final String signed="https://api.celikom.com/api/v1/audio/777?token=redacted";
        final String renewed="https://api.celikom.com/api/v1/audio/777?token=renewed";
        final String changed="https://api.celikom.com/api/v1/audio/778?token=renewed";
        final String key="original-edition-2010-2";
        NativeModeAudioCacheKeyScope.clear();
        // Without exact publisher FileInfo evidence: strict unchanged fallback.
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(original,key,false,2,1000));
        NativeModeAudioCacheKeyScope.remember(original,"2010",false,2,1000);
        String stop=NativeModeAudioCacheKeyScope.scopedKey(original,key,false,2,1001);
        check(stop.startsWith("celikom-a1-mode-cache-v1-"),"Stop should be namespaced");
        equal(stop,NativeModeAudioCacheKeyScope.scopedKey(original,key,false,2,1500));
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(original,key,true,2,1500));
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(original,key,false,3,1500));
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(another,key,false,2,1500));
        NativeModeAudioCacheKeyScope.remember(another,"2010",false,2,1500);
        distinct(stop,NativeModeAudioCacheKeyScope.scopedKey(another,key,false,2,1501));
        NativeModeAudioCacheKeyScope.remember(signed,"2010",true,2,1500);
        String start=NativeModeAudioCacheKeyScope.scopedKey(signed,key,true,2,1501);
        distinct(stop,start);
        // Same factory called directly or nested through a second issuer
        // wrapper: one exact mode namespace, not a second hash.
        equal(start,NativeModeAudioCacheKeyScope.scopedKey(signed,start,true,2,1502));
        equal(stop,NativeModeAudioCacheKeyScope.scopedKey(original,stop,false,2,1502));
        NativeModeAudioCacheKeyScope.remember(renewed,"2010",true,2,1600);
        equal(start,NativeModeAudioCacheKeyScope.scopedKey(renewed,key,true,2,1601));
        NativeModeAudioCacheKeyScope.remember(changed,"2010",true,2,1650);
        distinct(start,NativeModeAudioCacheKeyScope.scopedKey(changed,key,true,2,1651));
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(original,key,false,2,121002));
        NativeModeAudioCacheKeyScope.remember(signed,"0",true,2,200000);
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(signed,key,true,2,200001));
        NativeModeAudioCacheKeyScope.clear();
        equal(key,NativeModeAudioCacheKeyScope.scopedKey(original,key,false,2,200002));
        System.out.println("NATIVE_MODE_AUDIO_CACHE_SCOPE_PASS");
    }
}
