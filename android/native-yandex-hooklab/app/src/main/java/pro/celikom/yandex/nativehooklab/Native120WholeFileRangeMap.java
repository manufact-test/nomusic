package pro.celikom.yandex.nativehooklab;

import java.io.IOException;

/**
 * Strict #120 UC2 -> LOCAL whole-file range mapping for a future approved
 * single-source owner trial. This is a mapper, NOT a hook, identity resolver,
 * grant issuer, or evidence that alternative audio is installed.
 *
 * The publisher's encoded-byte offsets belong to a DIFFERENT recording.
 * Reusing them as positions in a local MP3 would produce incorrect seeks or
 * mix byte streams. Only an original zero-offset, unbounded, whole-resource
 * open can safely map to local offset zero WITHOUT an independently proven
 * time-to-local-byte mapping. Seeks / finite network chunks are rejected.
 *
 * The caller must still pass independently verified current publisher
 * Track/Album/edition+queue and the approved signed local file. No alternate
 * is authorized merely by resolving this class.
 */
public final class Native120WholeFileRangeMap
        implements Native120SourceFirstAdapter.LocalRangeMap {
    private final NativeDataSpecRangeReader originalUc2;

    private Native120WholeFileRangeMap(NativeDataSpecRangeReader reader) {
        if(reader==null || !reader.hasUriPositionOffsetField())
            throw new IllegalArgumentException("NATIVE120_UC2_OFFSET_NOT_ATTESTED");
        originalUc2=reader;
    }

    /** Resolve the exact original UC2 class, never an untrusted module shadow. */
    public static Native120WholeFileRangeMap resolve(ClassLoader originalHostLoader)
            throws Exception {
        if(originalHostLoader==null)
            throw new IllegalArgumentException("NATIVE120_ORIGINAL_LOADER_REQUIRED");
        Class<?> uc2=Class.forName("UC2",false,originalHostLoader);
        if(uc2.getClassLoader()!=originalHostLoader)
            throw new IllegalArgumentException("NATIVE120_HOST_UC2_CLASS_MISMATCH");
        return new Native120WholeFileRangeMap(
                NativeDataSpecRangeReader.resolve(originalHostLoader,uc2));
    }

    // Only for the JVM shape fixture with independent synthetic UC2 objects.
    static Native120WholeFileRangeMap fromCalibratedReader(
            NativeDataSpecRangeReader reader) {
        return new Native120WholeFileRangeMap(reader);
    }

    @Override public NativeProxyDataSourceFactory.Range map(
            Object exactOriginalDataSpec,
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.SignedAsset signed) throws IOException {
        // The real #120 class-backed factory rechecks selection before/after
        // this call; repeat the file guard to reject a swapped/expired asset.
        if(selected==null || signed==null
                || !"audio/mpeg".equals(signed.mime)
                || !Native120SourceFirstAdapter.approvedSignedAsset(signed,selected))
            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
        NativeProxyDataSourceFactory.Range original=originalUc2.read(exactOriginalDataSpec);
        if(original.position!=0 || original.length!=-1L)
            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
        return new NativeProxyDataSourceFactory.Range(0,-1L);
    }
}
