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
        NativeProxyDataSourceFactory.Binding binding=null;
        try {
            binding=approvedCurrent.resolve();
            if(binding!=null && binding.isCurrent()
                    && binding.file.isFile() && binding.file.canRead()
                    && binding.file.length()>0) {
                // Local source extends signed g73, so byte notifications
                // have the exact concrete source class instead of a Proxy.
                return new CelikomLocalG73DataSource170(binding,reader,uri);
            }
        } catch(RuntimeException unavailable) {
            // Approved file is absent/changed. Do not retry an original
            // Factory creation in this catch; delegate exactly once below.
        }
        // Selection is pinned at FIRST factory product creation. A later
        // grant cannot flip this original DataSource to local bytes.
        return originalFactory.a();
    }
}
