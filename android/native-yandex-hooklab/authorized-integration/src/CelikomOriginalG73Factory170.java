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
        boolean admitted=false;
        try {
            binding=approvedCurrent.resolve();
            admitted=binding!=null && binding.isCurrent()
                    && binding.file.isFile() && binding.file.canRead()
                    && binding.file.length()>0;
            if(admitted && originalSpec!=null) {
                NativeProxyDataSourceFactory.Range exactRange=null;
                try {
                    exactRange=reader.read(originalSpec);
                } catch(NativeProxyDataSourceFactory.IncompatibleLocalDataSpec
                        publisherOnly) {
                    // A valid ORIGINAL DataSpec may have URI-relative
                    // coordinates that cannot address a local audio file.
                    admitted=false;
                } catch(IOException invalid) {
                    throw new IllegalStateException(
                            "ORIGINAL_LOCAL_DATASPEC_UNREADABLE",invalid);
                } catch(RuntimeException invalid) {
                    // Range constructor invalidity is never grounds to
                    // switch malformed source coordinates to publisher.
                    throw new IllegalStateException(
                            "ORIGINAL_LOCAL_DATASPEC_MALFORMED",invalid);
                }
                if(admitted) {
                    if(exactRange==null)throw new IllegalStateException(
                            "ORIGINAL_LOCAL_DATASPEC_UNAVAILABLE");
                    long physicalLength=binding.file.length();
                    if(exactRange.position>physicalLength
                            || (exactRange.length
                                !=NativeProxyDataSourceFactory.Range.LENGTH_UNSET
                                && exactRange.length
                                   >physicalLength-exactRange.position))
                        admitted=false;
                }
            }
        } catch(RuntimeException unavailable) {
            // A malformed DataSpec is NOT a valid reason to delegate bytes.
            if(unavailable instanceof IllegalStateException
                    && unavailable.getMessage()!=null
                    && unavailable.getMessage().startsWith(
                            "ORIGINAL_LOCAL_DATASPEC_"))
                throw unavailable;
            admitted=false;
        }

        if(admitted) {
            try {
                // A REAL g73 instance satisfies publisher's concrete bytes
                // callback. The selected local asset is again checked by
                // the source's own binding before every read.
                return new CelikomLocalG73DataSource170(binding,reader,uri);
            } catch(RuntimeException localNotReady) {
                // The ready asset may disappear between Factory admission and
                // source construction; fallback only before source creation.
            }
        }
        // Never call publisher Factory.a INSIDE the admission catch.
        // If publisher creation throws, exactly one call must propagate
        // without retrying and duplicating native player source creation.
        return originalFactory.a();
    }
}
