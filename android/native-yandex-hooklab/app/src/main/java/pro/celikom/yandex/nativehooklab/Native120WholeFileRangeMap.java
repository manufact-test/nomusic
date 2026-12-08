package pro.celikom.yandex.nativehooklab;

import java.io.IOException;

/**
 * Strict #120 UC2 -> local-file mapping for the class-backed source-first path.
 *
 * Before the first positive local read reaches the original host, only a
 * zero-offset, byte-zero request can select the complete signed MP3. A
 * positive publisher length describes the ORIGINAL encoding, not the distinct
 * local MP3, so it must not truncate that file.
 *
 * Once this exact DataSource has delivered positive local bytes through the
 * publisher fB0 callbacks, the extractor's subsequent DataSpec positions and
 * lengths are local-file coordinates. They may be mapped directly, but remain
 * bounded by the signed file size. Nonzero URI-position offsets are always
 * rejected by NativeDataSpecRangeReader.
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
        return map(exactOriginalDataSpec,selected,signed,false);
    }

    @Override public NativeProxyDataSourceFactory.Range map(
            Object exactOriginalDataSpec,
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.SignedAsset signed,
            boolean localCoordinatesConfirmed) throws IOException {
        // The real #120 class-backed factory rechecks selection before/after
        // this call; repeat the file guard to reject a swapped/expired asset.
        if(selected==null || signed==null
                || !"audio/mpeg".equals(signed.mime)
                || !Native120SourceFirstAdapter.approvedSignedAsset(signed,selected))
            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();

        NativeProxyDataSourceFactory.Range original=
                originalUc2.read(exactOriginalDataSpec);
        if(original.position<0 || original.length < -1L)
            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();

        if(!localCoordinatesConfirmed) {
            // The first request belongs to the publisher's different encoding.
            // Ignore its positive finite length and expose the complete signed
            // local resource. A nonzero/invalid first offset cannot be mapped.
            if(original.position!=0
                    || (original.length!=-1L && original.length<=0))
                throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
            return new NativeProxyDataSourceFactory.Range(0,-1L);
        }

        // A positive local read has reached the original host. Subsequent
        // ranges now come from the local MP3 extractor/SeekMap, not publisher
        // byte offsets. Preserve exact range semantics and reject overrun.
        if(original.position>signed.bytes
                || (original.length!=-1L
                    && original.length>signed.bytes-original.position))
            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
        return new NativeProxyDataSourceFactory.Range(
                original.position,original.length);
    }
}
