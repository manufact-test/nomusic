import pro.celikom.a1exitwitness.Native120Mode0Ir8ChildBridge;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.Native120WholeFileRangeMap;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;
import java.util.function.BooleanSupplier;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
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


    /**
     * Live, fail-closed binding between the exact returned #120 Child/Factory,
     * the current publisher queue witness and the private signed local file.
     *
     * The selected provider must return null until the independent publisher
     * receipt and current queue/Child join are both proven. The download view
     * is deliberately stricter than the runtime view: if first-open wins the
     * race before the complete file is ready, the download is cancelled and
     * the original publisher Factory remains pinned for that Child.
     */
    public static final class DeferredResult implements VerifiedIssuerAtFirstOpen,
            Native120SourceFirstAdapter.LiveSelection {
        private final Object originalSource;
        private final long originalGeneration;
        private final BiFunction<Object,Object,Native120SourceFirstAdapter.Selected>
                selectedProvider;
        private final Function<Native120SourceFirstAdapter.Selected,
                Native120SourceFirstAdapter.SignedAsset> assetProvider;
        private final BooleanSupplier sameOriginalSource;
        private final Runnable firstOpenCallback;
        private final AtomicReference<Native120SourceFirstAdapter.Selected>
                cachedSelected=new AtomicReference<>();
        private final AtomicReference<Object> returnedChild=new AtomicReference<>();
        private final AtomicReference<Object> returnedFactory=new AtomicReference<>();
        private final AtomicBoolean firstOpenAttempted=new AtomicBoolean(false);
        private final AtomicBoolean assetReady=new AtomicBoolean(false);
        private final Native120SourceFirstAdapter.LiveSelection downloadLive=
                new DownloadLiveSelection();
        private volatile Object child;
        private volatile Object factory;

        private DeferredResult(Object originalSource,long originalGeneration,
                BiFunction<Object,Object,Native120SourceFirstAdapter.Selected>
                        selectedProvider,
                Function<Native120SourceFirstAdapter.Selected,
                        Native120SourceFirstAdapter.SignedAsset> assetProvider,
                BooleanSupplier sameOriginalSource,Runnable firstOpenCallback) {
            this.originalSource=originalSource;
            this.originalGeneration=originalGeneration;
            this.selectedProvider=selectedProvider;
            this.assetProvider=assetProvider;
            this.sameOriginalSource=sameOriginalSource;
            this.firstOpenCallback=firstOpenCallback;
        }

        private void setResult(Object exactChild,Object exactFactory) {
            child=exactChild;
            factory=exactFactory;
            returnedChild.set(exactChild);
            returnedFactory.set(exactFactory);
        }

        public Object child() { return child; }
        public Object factory() { return factory; }

        /** Build/cache the exact selection before first-open, if all proofs exist. */
        public Native120SourceFirstAdapter.Selected prepareSelection() {
            if(firstOpenAttempted.get()) return null;
            return refresh(child,factory);
        }

        /** Runtime view used by the deferred Factory and its byte-read binding. */
        @Override public Native120SourceFirstAdapter.Selected current() {
            return refresh(returnedChild.get(),returnedFactory.get());
        }

        @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                Native120SourceFirstAdapter.Selected expected) {
            Native120SourceFirstAdapter.Selected now=current();
            if(now==null || now!=expected || assetProvider==null) return null;
            try { return assetProvider.apply(expected); }
            catch(Throwable ignored) { return null; }
        }

        /** File-download view. It is revoked if first-open happens before download completes. */
        public Native120SourceFirstAdapter.LiveSelection downloadLiveSelection() {
            return downloadLive;
        }

        public boolean firstOpenAttempted() { return firstOpenAttempted.get(); }

        public void markAssetReady() { assetReady.set(true); }

        @Override public CelikomOriginalFB0Factory120.SourceBoundSelected resolve(
                Object exactReturnedChild,Object exactReturnedFactory) {
            if(firstOpenAttempted.compareAndSet(false,true) && firstOpenCallback!=null) {
                try {firstOpenCallback.run();} catch(Throwable ignored) {}
            }
            if(exactReturnedChild==null || exactReturnedFactory==null
                    || exactReturnedChild!=child || exactReturnedFactory!=factory)
                return null;
            Native120SourceFirstAdapter.Selected selected=
                    refresh(exactReturnedChild,exactReturnedFactory);
            if(selected==null) return null;
            return new CelikomOriginalFB0Factory120.SourceBoundSelected(
                    originalSource,selected);
        }

        private Native120SourceFirstAdapter.Selected refresh(
                Object exactChild,Object exactFactory) {
            if(exactChild==null || exactFactory==null
                    || sameOriginalSource==null || selectedProvider==null) {
                cachedSelected.set(null);
                return null;
            }
            boolean sourceCurrent;
            try { sourceCurrent=sameOriginalSource.getAsBoolean(); }
            catch(Throwable ignored) { sourceCurrent=false; }
            if(!sourceCurrent) {
                cachedSelected.set(null);
                return null;
            }
            Native120SourceFirstAdapter.Selected candidate;
            try { candidate=selectedProvider.apply(exactChild,exactFactory); }
            catch(Throwable ignored) { candidate=null; }
            if(candidate==null || candidate.child!=exactChild
                    || candidate.factory!=exactFactory
                    || candidate.generation!=originalGeneration) {
                cachedSelected.set(null);
                return null;
            }
            Native120SourceFirstAdapter.Selected old=cachedSelected.get();
            if(old!=null && old.same(candidate)) return old;
            cachedSelected.set(candidate);
            return candidate;
        }

        private final class DownloadLiveSelection implements
                Native120SourceFirstAdapter.LiveSelection,
                pro.celikom.yandex.nativehooklab.Native120OwnerApprovedFileStore
                        .DownloadReadyListener {
            @Override public Native120SourceFirstAdapter.Selected current() {
                if(firstOpenAttempted.get() && !assetReady.get()) return null;
                return DeferredResult.this.current();
            }
            @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                    Native120SourceFirstAdapter.Selected expected) {
                return DeferredResult.this.verifiedSignedAsset(expected);
            }
            @Override public void onDownloadReady() {
                assetReady.set(true);
            }
        }
    }

    /**
     * Installs the real class-backed deferred Factory and returns its exact
     * Child/Factory context. No source is admitted until selectedProvider and
     * assetProvider can prove the live publisher identity and signed file.
     */
    public static DeferredResult prepareDeferredVerifiedIssuerAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Object originalTrack,Object originalSource,long originalGeneration,
            BiFunction<Object,Object,Native120SourceFirstAdapter.Selected>
                    selectedProvider,
            Function<Native120SourceFirstAdapter.Selected,
                    Native120SourceFirstAdapter.SignedAsset> assetProvider,
            BooleanSupplier sameOriginalSource,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        return prepareDeferredVerifiedIssuerAtOriginalChild(originalHostLoader,
            originalChild,exactOf6,originalTrack,originalSource,originalGeneration,
            selectedProvider,assetProvider,sameOriginalSource,ranges,uriFactory,null);
    }

    public static DeferredResult prepareDeferredVerifiedIssuerAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Object originalTrack,Object originalSource,long originalGeneration,
            BiFunction<Object,Object,Native120SourceFirstAdapter.Selected>
                    selectedProvider,
            Function<Native120SourceFirstAdapter.Selected,
                    Native120SourceFirstAdapter.SignedAsset> assetProvider,
            BooleanSupplier sameOriginalSource,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory,
            Runnable firstOpenCallback) {
        if(originalHostLoader==null || originalChild==null
                || selectedProvider==null || assetProvider==null
                || sameOriginalSource==null) return null;
        DeferredResult result=new DeferredResult(originalSource,originalGeneration,
                selectedProvider,assetProvider,sameOriginalSource,firstOpenCallback);
        Object child=chooseDeferredVerifiedIssuerAtOriginalChild(
                originalHostLoader,originalChild,exactOf6,originalTrack,
                originalSource,originalGeneration,result,sameOriginalSource,
                result,ranges,uriFactory);
        Object factory=child==null?null:
                Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                        originalHostLoader,child,exactOf6);
        result.setResult(child,factory);
        return result;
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
