import java.io.IOException;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * #193: SIGNED-ABI-COMPATIBLE but DORMANT source-first *factory admission*.
 *
 * The original 2026 #170 e48.a() interface returns m48. Only when an exact
 * authorized current CELIKOM local binding ALREADY exists may it create our
 * genuine g73 subclass. Otherwise it returns the publisher Factory's original
 * m48.a() product exactly once. No original player/source is ever duplicated
 * or mutated; no late switch once a DataSource was returned.
 *
 * Do not substitute this Factory into Yandex without an issuer-authorized host,
 * verified original current Factory/Track/Album/edition+grant lineage and a
 * real selected decoder proof. It is not in the Android app sourceSet.
 */
public final class CelikomOriginalG73Factory170 implements e48 {
    private final e48 originalFactory;
    private final NativeProxyDataSourceFactory.BindingResolver approvedCurrent;
    private final NativeProxyDataSourceFactory.DataSpecRangeReader reader;
    private final NativeProxyDataSourceFactory.UriFactory uri;

    public CelikomOriginalG73Factory170(
            e48 signedOriginalFactory,
            NativeProxyDataSourceFactory.BindingResolver exactCurrentSource,
            NativeProxyDataSourceFactory.DataSpecRangeReader rangeReader,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(signedOriginalFactory==null || exactCurrentSource==null
                || rangeReader==null || uriFactory==null)
            throw new IllegalArgumentException("ORIGINAL_G73_FACTORY_REQUIREMENTS");
        originalFactory=signedOriginalFactory;
        approvedCurrent=exactCurrentSource;
        reader=rangeReader;
        uri=uriFactory;
    }

    @Override public m48 a() {
        // Pre-open product admission remains supported when the exact original
        // DataSpec is not yet available. For strict source-first timing, the
        // authorized caller should use selectForOriginalDataSpec(...) below.
        return choose(null);
    }

    /**
     * Called once by NativeDeferredDataSourceFactory on the exact first open.
     * Validate the ORIGINAL DataSpec against the approved file BEFORE
     * selecting a concrete g73 local source. Unsupported original URI offsets
     * and fixed ranges too long for the local audio delegate the entire
     * publisher source, not a byte mixture or silently clipped song.
     */
    public m48 selectForOriginalDataSpec(a58 originalSpec) throws IOException {
        if(originalSpec==null)throw new IOException("ORIGINAL_DATASPEC_REQUIRED");
        return choose(originalSpec);
    }

    private m48 choose(a58 originalSpec) {
        NativeProxyDataSourceFactory.Binding binding=null;
        try {
            binding=approvedCurrent.resolve();
            if(binding!=null && binding.isCurrent()
                    && binding.file.isFile() && binding.file.canRead()
                    && binding.file.length()>0) {
                if(originalSpec!=null) {
                    NativeProxyDataSourceFactory.Range exactRange;
                    try {
                        exactRange=reader.read(originalSpec);
                    } catch(NativeProxyDataSourceFactory.IncompatibleLocalDataSpec
                            validPublisherOnly) {
                        // The publisher's URI-relative DataSpec is valid for
                        // its own source but cannot address our local file.
                        return originalFactory.a();
                    } catch(IOException invalid) {
                        throw new IllegalStateException(
                                "ORIGINAL_LOCAL_DATASPEC_UNREADABLE",invalid);
                    }
                    if(exactRange==null)throw new IllegalStateException(
                            "ORIGINAL_LOCAL_DATASPEC_UNAVAILABLE");
                    long physicalLength=binding.file.length();
                    if(exactRange.position>physicalLength
                            || (exactRange.length
                                !=NativeProxyDataSourceFactory.Range.LENGTH_UNSET
                                && exactRange.length
                                   >physicalLength-exactRange.position))
                        return originalFactory.a();
                }
                // Local source extends signed g73, so the byte callbacks
                // carry the actual concrete subclass instead of an m48 Proxy.
                return new CelikomLocalG73DataSource170(binding,reader,uri);
            }
        } catch(RuntimeException unavailable) {
            // Missing/changed authorized file: delegate exactly one original
            // Factory after this catch. A malformed DataSpec is NOT a valid
            // publisher/local selection decision and must not silently
            // downgrade by swallowing it.
            if(unavailable instanceof IllegalStateException
                    && unavailable.getMessage()!=null
                    && unavailable.getMessage().startsWith("ORIGINAL_LOCAL_DATASPEC_"))
                throw unavailable;
        }
        // Selection is pinned at FIRST factory product creation. A later
        // grant cannot flip this original DataSource to local bytes.
        return originalFactory.a();
    }
}
