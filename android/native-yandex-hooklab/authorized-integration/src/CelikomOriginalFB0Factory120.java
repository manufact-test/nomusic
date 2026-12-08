import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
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

    /**
     * Full issuer selection was already available at original Ir8 return:
     * preserve the old exact-snapshot entrypoint.
     */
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
        return prepareWithFirstOpenResolver(
                exactOriginalFactory,()->expected,()->exactOriginalFactory,
                current,ranges,uriFactory);
    }

    /**
     * Original source/Track/Child are known at child birth, but the
     * independent issuer album/edition and current queue may become
     * provable only LATER at first actual original DataSource.open().
     * This defers full admission, not the current-source validity test.
     *
     * A SourceBoundSelected can ONLY be furnished by an independently
     * verified original issuer/queue/current-source producer. No publisher
     * IDs, period, queue or signed file are fabricated by this class.
     */
    public static final class SourceBoundSelected {
        public final Object exactOriginalSource;
        public final Native120SourceFirstAdapter.Selected selected;
        public SourceBoundSelected(Object originalSource,
                Native120SourceFirstAdapter.Selected current) {
            if(originalSource==null || current==null)
                throw new IllegalArgumentException(
                        "NATIVE120_SOURCE_BOUND_SELECTED_REQUIRED");
            exactOriginalSource=originalSource;
            selected=current;
        }
    }

    public static CC2.a prepareDeferredIdentity(
            CC2.a exactOriginalFactory,
            Object exactOriginalTrack,Object exactOriginalSource,
            Object exactOriginalChild,long originalSetterGeneration,
            Supplier<SourceBoundSelected> selectedAtFirstOpen,
            BooleanSupplier sameOriginalSourceAtFirstOpen,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        // Old fixture path: the selected proof may explicitly retain the
        // original donor child rather than a returned replacement child.
        return prepareDeferredIdentity(exactOriginalFactory,
                exactOriginalTrack,exactOriginalSource,exactOriginalChild,
                originalSetterGeneration,selectedAtFirstOpen,
                ()->exactOriginalChild,()->exactOriginalFactory,
                sameOriginalSourceAtFirstOpen,liveSelection,ranges,uriFactory);
    }

    /**
     * Production first-open source proof must reference the actual Ir8 child
     * RETURNED to the host. A rebuilt Ir8 is a DIFFERENT object from the
     * original donor; treating the donor as the current queue item would
     * authorize a stale/prefetched source. The verified child getter must be
     * supplied by the replacement boundary itself, never guessed.
     */
    public static CC2.a prepareDeferredIdentity(
            CC2.a exactOriginalFactory,
            Object exactOriginalTrack,Object exactOriginalSource,
            Object exactOriginalChild,long originalSetterGeneration,
            Supplier<SourceBoundSelected> selectedAtFirstOpen,
            Supplier<Object> exactReturnedChildAtFirstOpen,
            BooleanSupplier sameOriginalSourceAtFirstOpen,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        return prepareDeferredIdentity(exactOriginalFactory,exactOriginalTrack,
                exactOriginalSource,exactOriginalChild,originalSetterGeneration,
                selectedAtFirstOpen,exactReturnedChildAtFirstOpen,
                ()->exactOriginalFactory,sameOriginalSourceAtFirstOpen,
                liveSelection,ranges,uriFactory);
    }

    /**
     * In a real replaced Ir8, the child owns the INSTALLED deferred CC2$a,
     * not the original donor's CC2$a. The returned host Factory must match
     * the same immutable Factory created by this coordinator. A fabricated
     * old donor factory or sibling prefetch can never satisfy current scope.
     */
    public static CC2.a prepareDeferredIdentity(
            CC2.a exactOriginalFactory,
            Object exactOriginalTrack,Object exactOriginalSource,
            Object exactOriginalChild,long originalSetterGeneration,
            Supplier<SourceBoundSelected> selectedAtFirstOpen,
            Supplier<Object> exactReturnedChildAtFirstOpen,
            Supplier<Object> exactReturnedFactoryAtFirstOpen,
            BooleanSupplier sameOriginalSourceAtFirstOpen,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(exactReturnedChildAtFirstOpen==null
                || exactReturnedFactoryAtFirstOpen==null
                || exactOriginalFactory==null || exactOriginalTrack==null
                || exactOriginalSource==null || exactOriginalChild==null
                || originalSetterGeneration<0 || selectedAtFirstOpen==null
                || sameOriginalSourceAtFirstOpen==null || liveSelection==null
                || ranges==null || uriFactory==null)
            throw new IllegalArgumentException(
                    "NATIVE120_FIRST_OPEN_SOURCE_SCOPE_REQUIRED");

        // All post-ALT binding/read/seek calls MUST revoke access when the
        // live source setter epoch is lost, even if a buggy source provider
        // returns an equal Selected snapshot after Next/Prev.
        Native120SourceFirstAdapter.LiveSelection checkedLive=
                new Native120SourceFirstAdapter.LiveSelection() {
                    @Override public Native120SourceFirstAdapter.Selected current() {
                        return sameOriginalSourceAtFirstOpen.getAsBoolean()
                                ?liveSelection.current():null;
                    }
                    @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected selected) {
                        return sameOriginalSourceAtFirstOpen.getAsBoolean()
                                ?liveSelection.verifiedSignedAsset(selected):null;
                    }
                };
        return prepareWithFirstOpenResolver(exactOriginalFactory,()->{
            if(!sameOriginalSourceAtFirstOpen.getAsBoolean())return null;
            SourceBoundSelected proven=selectedAtFirstOpen.get();
            if(proven==null || proven.exactOriginalSource!=exactOriginalSource)
                return null;
            Native120SourceFirstAdapter.Selected expected=proven.selected;
            Object returnedChild=exactReturnedChildAtFirstOpen.get();
            Object returnedFactory=exactReturnedFactoryAtFirstOpen.get();
            return expected!=null && returnedChild!=null
                    && returnedFactory!=null
                    && expected.track==exactOriginalTrack
                    && expected.child==returnedChild
                    && expected.factory==returnedFactory
                    && expected.generation==originalSetterGeneration
                    ?expected:null;
        },exactReturnedFactoryAtFirstOpen,checkedLive,ranges,uriFactory);
    }

    private static CC2.a prepareWithFirstOpenResolver(
            CC2.a exactOriginalFactory,
            Supplier<Native120SourceFirstAdapter.Selected> resolver,
            Supplier<Object> exactSelectedFactoryAtOpen,
            Native120SourceFirstAdapter.LiveSelection current,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        return (CC2.a)NativeDeferredDataSourceFactory
                .createWithVerifiedSourceSelector(
                        CC2.a.class.getClassLoader(),
                        CC2.a.class,CC2.class,UC2.class,originalSpec -> {
                            final Native120SourceFirstAdapter.Selected expected;
                            try {
                                expected=resolver.get();
                            } catch(RuntimeException unavailable) {
                                return original(exactOriginalFactory);
                            }
                            Object selectedFactory;
                            try {
                                selectedFactory=exactSelectedFactoryAtOpen.get();
                            } catch(RuntimeException unavailable) {
                                return original(exactOriginalFactory);
                            }
                            if(expected==null || selectedFactory==null
                                    || expected.factory!=selectedFactory)
                                return original(exactOriginalFactory);
                            return atFirstOpen(
                                    originalSpec,exactOriginalFactory,expected,
                                    current,ranges,uriFactory);
                        });
    }

    private static CC2 atFirstOpen(
            Object originalSpec,CC2.a exactOriginalFactory,
            Native120SourceFirstAdapter.Selected expected,
            Native120SourceFirstAdapter.LiveSelection current,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) throws Throwable {
        if(!(originalSpec instanceof UC2) || !stillSame(expected,current))
            return original(exactOriginalFactory);
        Native120SourceFirstAdapter.SignedAsset signed;
        try {
            signed=current.verifiedSignedAsset(expected);
        } catch(RuntimeException denied) {
            return original(exactOriginalFactory);
        }
        if(!approved(signed,expected) || !stillSame(expected,current))
            return original(exactOriginalFactory);
        final NativeProxyDataSourceFactory.Range first;
        try {
            first=ranges.map(originalSpec,expected,signed,false);
        } catch(IOException | RuntimeException unsupported) {
            // No ALT was chosen. Incorrect original byte positions,
            // Source/queue changes or a stale mapper preserve ORIGINAL.
            return original(exactOriginalFactory);
        }
        if(first==null || !validRange(first,signed.bytes))
            return original(exactOriginalFactory);
        if(!stillSame(expected,current))
            return original(exactOriginalFactory);

        final Object pinnedSpec=originalSpec;
        NativeProxyDataSourceFactory.DataSpecRangeReader pinnedRange=
                new NativeProxyDataSourceFactory.DataSpecRangeReader() {
            private boolean firstRead=true;
            private boolean localCoordinatesConfirmed;
            @Override public synchronized NativeProxyDataSourceFactory.Range read(
                    Object spec) throws IOException {
                if(firstRead) {
                    firstRead=false;
                    if(spec!=pinnedSpec)
                        throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                    return first;
                }
                if(!stillSame(expected,current) || !approved(signed,expected))
                    throw new IOException("NATIVE120_SIGNED_SOURCE_SUPERSEDED");
                NativeProxyDataSourceFactory.Range next=
                        ranges.map(spec,expected,signed,localCoordinatesConfirmed);
                if(next==null || !validRange(next,signed.bytes))
                    throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                return next;
            }
            @Override public synchronized void onPositiveReadDeliveredToHost() {
                localCoordinatesConfirmed=true;
            }
        };
        NativeProxyDataSourceFactory.Binding b=signed.binding;
        NativeProxyDataSourceFactory.Binding currentBinding=
                new NativeProxyDataSourceFactory.Binding(
                        b.file,b.generation,b.trackId,b.albumId,b.edition,
                        () -> stillSame(expected,current)
                                && b.isCurrent()
                                && System.currentTimeMillis()<signed.expiresAtMs);
        if(!stillSame(expected,current))
            return original(exactOriginalFactory);
        try {
            return new CelikomLocalFB0DataSource120(
                    currentBinding,pinnedRange,uriFactory);
        } catch(RuntimeException unavailable) {
            // Only a precommit constructor error may choose whole ORIGINAL.
            return original(exactOriginalFactory);
        }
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
