import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.NativeDeferredDataSourceFactory;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * Staged class-backed #120 original-vs-local source-first Factory.
 * Source lives in authorized-integration and is now COMPILED into the
 * existing #120 diagnostic module. It remains fail-closed in the live hook:
 * no verified selected Track+Album+edition+queue/grant, no replacement.
 * The module-only debug build is NOT a ready CELIKOM owner APK.
 *
 * The source decision occurs exactly once per DataSource at its first
 * CC2.if(UC2). No title/latest lookup, no mid-stream source switching.
 * The alternate is a REAL fB0 subclass and sends original VJa callbacks
 * through its final publisher methods. It is not a second player.
 *
 * This does not install a hook/replace the publisher app or provide a
 * permitted native Yandex host; HOST-0 and every live decoder gate stay OPEN.
 */
public final class CelikomOriginalFB0Factory120 {
    private CelikomOriginalFB0Factory120() {}

    private static final Method MAKE;
    static {
        try {
            MAKE=CC2.a.class.getMethod("for");
            MAKE.setAccessible(true);
        } catch(NoSuchMethodException unavailable) {
            throw new ExceptionInInitializerError(unavailable);
        }
    }

    private static CC2 original(CC2.a originalFactory) throws Throwable {
        try {
            Object value=MAKE.invoke(originalFactory);
            if(!(value instanceof CC2))
                throw new IOException("NATIVE120_ORIGINAL_FACTORY_WRONG_SOURCE_TYPE");
            return (CC2)value;
        } catch(InvocationTargetException problem) {
            throw problem.getCause();
        }
    }

    public static CC2.a prepare(
            CC2.a exactOriginalFactory,
            Native120SourceFirstAdapter.Selected expected,
            Native120SourceFirstAdapter.LiveSelection current,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(exactOriginalFactory==null || expected==null || current==null
                || ranges==null || uriFactory==null
                || expected.factory!=exactOriginalFactory)
            throw new IllegalArgumentException("NATIVE120_EXACT_FACTORY_REQUIRED");

        // Deferred first-open adapter supplies one stable source object per
        // DataSource and propagates transfer listener calls to that object.
        // On the alternate path this is our real fB0 instance, not a generic
        // Java Proxy pretending to be the original signed listener source.
        return (CC2.a)NativeDeferredDataSourceFactory
                .createWithVerifiedSourceSelector(
                        CC2.a.class.getClassLoader(),
                        CC2.a.class,CC2.class,UC2.class,originalSpec -> {
                            // A provider can throw while the queue is
                            // being replaced; never turn that into an
                            // alternate admission or unhandled runtime error.
                            if(!(originalSpec instanceof UC2)
                                    || !stillSame(expected,current))
                                return original(exactOriginalFactory);
                            Native120SourceFirstAdapter.SignedAsset signed;
                            try {
                                signed=current.verifiedSignedAsset(expected);
                            } catch(RuntimeException denied) {
                                return original(exactOriginalFactory);
                            }
                            if(!approved(signed,expected)
                                    || !stillSame(expected,current))
                                return original(exactOriginalFactory);
                            final NativeProxyDataSourceFactory.Range first;
                            try {
                                first=ranges.map(originalSpec,expected,signed);
                            } catch(IOException | RuntimeException
                                    unsupported) {
                                // No ALT has been chosen. Invalid original
                                // byte ranges or a stale source/mapper must
                                // leave the entire stream to publisher bytes.
                                return original(exactOriginalFactory);
                            }
                            if(first==null || !validRange(first,signed.bytes))
                                return original(exactOriginalFactory);
                            if(!stillSame(expected,current))
                                return original(exactOriginalFactory);

                            // One verified mapping for the FIRST byte open.
                            // Future seeks must recheck the selected source
                            // and exact signed range; they cannot switch a
                            // committed alternate DataSource into original.
                            final Object pinnedSpec=originalSpec;
                            final boolean[] firstRead={true};
                            NativeProxyDataSourceFactory.DataSpecRangeReader
                                    pinnedRange=spec -> {
                                if(firstRead[0]) {
                                    firstRead[0]=false;
                                    if(spec!=pinnedSpec)
                                        throw new NativeProxyDataSourceFactory
                                                .IncompatibleLocalDataSpec();
                                    return first;
                                }
                                if(!stillSame(expected,current)
                                        || !approved(signed,expected))
                                    throw new IOException(
                                            "NATIVE120_SIGNED_SOURCE_SUPERSEDED");
                                NativeProxyDataSourceFactory.Range next=
                                        ranges.map(spec,expected,signed);
                                if(next==null || !validRange(next,signed.bytes))
                                    throw new NativeProxyDataSourceFactory
                                            .IncompatibleLocalDataSpec();
                                return next;
                            };
                            NativeProxyDataSourceFactory.Binding b=signed.binding;
                            NativeProxyDataSourceFactory.Binding currentBinding=
                                    new NativeProxyDataSourceFactory.Binding(
                                            b.file,b.generation,b.trackId,b.albumId,
                                            b.edition,()->{
                                                try {
                                                    return stillSame(expected,current)
                                                            && b.isCurrent()
                                                            && System.currentTimeMillis()
                                                               < signed.expiresAtMs;
                                                } catch(RuntimeException unavailable) {
                                                    return false;
                                                }
                                            });
                            // Never select local bytes if selection changed
                            // between mapping and constructing the subclass.
                            if(!stillSame(expected,current))
                                return original(exactOriginalFactory);
                            try {
                                return new CelikomLocalFB0DataSource120(
                                        currentBinding,pinnedRange,uriFactory);
                            } catch(RuntimeException unavailable) {
                                // Only precommit construction failure may
                                // return publisher's whole original stream.
                                return original(exactOriginalFactory);
                            }
                        });
    }

    // Each live identity probe can fail when Next/Prev invalidates the
    // selected Java owner. BEFORE choosing ALT that is a normal ORIGINAL
    // fallback, never an exception that cuts publisher playback.
    private static boolean stillSame(Native120SourceFirstAdapter.Selected expected,
            Native120SourceFirstAdapter.LiveSelection current) {
        try {
            return expected!=null && current!=null
                    && expected.same(current.current());
        } catch(RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean approved(Native120SourceFirstAdapter.SignedAsset asset,
            Native120SourceFirstAdapter.Selected expected) {
        try {
            return Native120SourceFirstAdapter.approvedSignedAsset(asset,expected);
        } catch(RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean validRange(NativeProxyDataSourceFactory.Range range,
            long bytes) {
        return range!=null && range.position>=0 && range.position<=bytes
                && range.length>=-1L
                && (range.length==-1L || range.length<=bytes-range.position);
    }
}
