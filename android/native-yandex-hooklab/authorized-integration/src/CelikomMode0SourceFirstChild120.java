import pro.celikom.a1exitwitness.Native120Mode0Ir8ChildBridge;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.Native120WholeFileRangeMap;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * CELIKOM-owned ChromaSync MODE-0 architectural handoff on issuer #120.
 *
 * One original selected child Ir8 -> exact original CC2$a ->
 * class-backed fB0 deferred Factory -> same Ir8 constructor with ONLY
 * CC2$a replaced. No new player, audio renderer, source identity guess,
 * publisher code copy, signature change or DRM/auth bypass.
 *
 * This is the first source-level joining of the previously separate #120
 * signed-mode0 constructor and CELIKOM's tested fB0 source-first Factory.
 * The product hook must still supply an independently verified real
 * Track/Album/edition+queue selection and approved private asset. Without
 * that proof the method returns the unchanged original child.
 */
public final class CelikomMode0SourceFirstChild120 {
    private CelikomMode0SourceFirstChild120() {}

    /**
     * Build the *same* original Ir8 + deferred original/local Factory BEFORE
     * independent issuer AlbumId/edition/queue proof is available.
     *
     * The exact original successful setter source/Track/generation and Child
     * must be independently established by the original host here. On the
     * FIRST actual DataSource.open(), a separate source-bound issuer/queue
     * resolver may supply the fully verified Selected, or the Factory pins
     * the ENTIRE publisher ORIGINAL. Staging never grants ALT by itself.
     *
     * This is the existing #120 source-first path, not a second player.
     */
    /**
     * The host must provide INDEPENDENT issuer semantic identity and current
     * queue evidence AT FIRST OPEN, not at the earlier Child callback.
     * The exact rebuilt Child and its installed deferred Factory are supplied
     * by this coordinator. Neither value can be guessed from the old donor.
     *
     * Returning null keeps the entire publisher original DataSource.
     */
    @FunctionalInterface
    public interface VerifiedIssuerAtFirstOpen {
        CelikomOriginalFB0Factory120.SourceBoundSelected resolve(
                Object exactReturnedChild,Object exactReturnedFactory);
    }

    public static Object chooseDeferredIdentityAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Object originalTrack,Object originalSource,long originalGeneration,
            Supplier<CelikomOriginalFB0Factory120.SourceBoundSelected> atFirstOpen,
            BooleanSupplier sameOriginalSource,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        return chooseDeferredIdentityInternal(originalHostLoader,originalChild,
            exactOf6,originalTrack,originalSource,originalGeneration,
            atFirstOpen,null,sameOriginalSource,liveSelection,ranges,uriFactory);
    }

    public static Object chooseDeferredVerifiedIssuerAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Object originalTrack,Object originalSource,long originalGeneration,
            VerifiedIssuerAtFirstOpen verifiedIssuerAtOpen,
            BooleanSupplier sameOriginalSource,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(verifiedIssuerAtOpen==null)return originalChild;
        return chooseDeferredIdentityInternal(originalHostLoader,originalChild,
            exactOf6,originalTrack,originalSource,originalGeneration,
            null,verifiedIssuerAtOpen,sameOriginalSource,liveSelection,
            ranges,uriFactory);
    }

    private static Object chooseDeferredIdentityInternal(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Object originalTrack,Object originalSource,long originalGeneration,
            Supplier<CelikomOriginalFB0Factory120.SourceBoundSelected> atFirstOpen,
            VerifiedIssuerAtFirstOpen verifiedIssuerAtOpen,
            BooleanSupplier sameOriginalSource,
            Native120SourceFirstAdapter.LiveSelection liveSelection,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(originalChild==null)return null;
        if(originalHostLoader==null || exactOf6==null
                || originalTrack==null || originalSource==null
                || originalGeneration<0
                || (atFirstOpen==null && verifiedIssuerAtOpen==null)
                || sameOriginalSource==null || liveSelection==null)
            return originalChild;
        try {
            // A selected publisher Child can exist before independent issuer
            // metadata arrives. The ORIGINAL Field/ABI and current setter
            // source must already be exact before changing its Factory ref.
            if(!sameOriginalSource.getAsBoolean())
                return originalChild;
            Object original=Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                    originalHostLoader,originalChild,exactOf6);
            if(!(original instanceof CC2.a))
                return originalChild;

            Native120SourceFirstAdapter.LocalRangeMap verifiedRanges=
                    ranges==null?Native120WholeFileRangeMap.resolve(
                            originalHostLoader):ranges;
            NativeProxyDataSourceFactory.UriFactory verifiedUri=
                    uriFactory!=null?uriFactory:
                    file->android.net.Uri.parse(file.toURI().toString());
            // The original donor and the returned Ir8 are different Java
            // objects. First-open queue evidence must refer to the ACTUAL
            // child that the host received, not the obsolete donor. This
            // slot is assigned once, only after signed-shape reconstruction.
            final java.util.concurrent.atomic.AtomicReference<Object> returnedChild=
                    new java.util.concurrent.atomic.AtomicReference<>();
            final java.util.concurrent.atomic.AtomicReference<Object> returnedFactory=
                    new java.util.concurrent.atomic.AtomicReference<>();
            CC2.a factory=CelikomOriginalFB0Factory120.prepareDeferredIdentity(
                    (CC2.a)original,originalTrack,originalSource,
                    originalChild,originalGeneration,
                    () -> {
                        if(verifiedIssuerAtOpen==null)return atFirstOpen.get();
                        Object selectedChild=returnedChild.get();
                        Object installedFactory=returnedFactory.get();
                        if(selectedChild==null || installedFactory==null)return null;
                        try {
                            return verifiedIssuerAtOpen.resolve(
                                selectedChild,installedFactory);
                        } catch(RuntimeException invalidIssuer) {
                            return null; // original only, never backend guess
                        }
                    },
                    returnedChild::get,returnedFactory::get,
                    sameOriginalSource,liveSelection,verifiedRanges,verifiedUri);
            returnedFactory.set(factory);
            if(factory==null || factory==original
                    || !sameOriginalSource.getAsBoolean())
                return originalChild;
            Native120Mode0Ir8ChildBridge.Result rebuilt=
                Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                    originalHostLoader,originalChild,exactOf6,factory,
                    sameOriginalSource);
            if(rebuilt.verdict!=Native120Mode0Ir8ChildBridge.Verdict.REBUILT_EXACT_CHILD)
                return originalChild;
            returnedChild.set(rebuilt.child);
            return rebuilt.child;
        } catch(Exception | LinkageError unprovedOriginalScope) {
            return originalChild;
        }
    }

    public static Object chooseAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.LiveSelection live,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(originalChild==null)return null;
        if(originalHostLoader==null || exactOf6==null || selected==null
                || live==null || selected.child!=originalChild)
            return originalChild;
        try {
            // The original Factory is read from THIS exact Ir8 child, never
            // inferred from a title/URI or current whole-app source.
            Object original=Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                    originalHostLoader,originalChild,exactOf6);
            if(!(original instanceof CC2.a) || selected.factory!=original
                    || !selected.same(live.current()))
                return originalChild;

            // The child is constructed BEFORE Exo first open. A verified
            // selection may install the DEFERRED original-or-local Factory
            // while owner file materialization is still in progress.
            // This does not grant ALT: CelikomOriginalFB0Factory120 queries
            // verifiedSignedAsset only at the FIRST actual DataSource.open()
            // and then pins exactly one full ORIGINAL or ALT source.
            // Requiring the file HERE would irreversibly lose valid grants
            // that finish between child construction and first open.
            boolean stillSelected;
            try {
                stillSelected=selected.same(live.current());
            } catch(RuntimeException ownerUnavailable) {
                stillSelected=false;
            }
            if(!stillSelected)return originalChild;

            // The original #120 UC2 mapping is now available without
            // guessing positions or borrowing a #170 descriptor. It admits
            // ONLY an original zero-offset/full-file request; seek remains
            // NO-GO until local byte-time mapping is independently proven.
            // A caller may still supply a stronger separately verified map.
            final Native120SourceFirstAdapter.LocalRangeMap checkedRanges;
            try {
                checkedRanges=ranges==null
                        ?Native120WholeFileRangeMap.resolve(originalHostLoader)
                        :ranges;
            } catch(Exception unverifiedUc2) {
                return originalChild;
            }
            NativeProxyDataSourceFactory.UriFactory checkedUri=
                    uriFactory!=null?uriFactory:
                    file->android.net.Uri.parse(file.toURI().toString());
            CC2.a replacement=CelikomOriginalFB0Factory120.prepare(
                    (CC2.a)original,selected,live,checkedRanges,checkedUri);
            if(replacement==null || replacement==original)
                return originalChild;

            Native120Mode0Ir8ChildBridge.Result rebuilt=
                Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                    originalHostLoader,originalChild,exactOf6,replacement,
                    () -> selected.same(live.current()));
            return rebuilt.verdict==Native120Mode0Ir8ChildBridge.Verdict.REBUILT_EXACT_CHILD
                    ?rebuilt.child:originalChild;
        } catch(RuntimeException | LinkageError incompatible) {
            return originalChild;
        }
    }
}
