package pro.celikom.a1exitwitness;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * Live #120 mode-0 Child return -> exact host-linked class-backed deferred
 * Factory. Mirrors the *role* of ChromaSync mode-0, not its binary implementation.
 * Nothing here synthesizes publisher AlbumId/edition, permits prefetch or
 * downloads on the player thread. An unproved first open remains ORIGINAL.
 */
final class Native120LiveChildFactory120 {
    private static volatile Object ownerStore;
    private static volatile ClassLoader storeLoader;
    private Native120LiveChildFactory120() {}

    /** At hook installation only, never on a DataSource/read/decoder callback. */
    static synchronized void initializeFileStore(Context context, ClassLoader linked) {
        if(ownerStore!=null || context==null || linked==null
                || !"pro.celikom.yandex.nativeclonelab".equals(context.getPackageName()))
            return;
        try {
            Class<?> type=Class.forName(
                "pro.celikom.yandex.nativehooklab.Native120OwnerApprovedFileStore",
                false,linked);
            LongSupplier clock=System::currentTimeMillis;
            Object instance=type.getConstructor(File.class,String.class,
                    LongSupplier.class).newInstance(context.getCacheDir(),
                        "https://api.celikom.com",clock);
            storeLoader=linked;
            ownerStore=instance;
        } catch(Throwable unavailable) {
            // Without a complete owner-approved file, all opens remain ORIGINAL.
        }
    }

    /** Returns { exact chosen Child (or original), finite status code }. */
    static Object[] prepare(ClassLoader originalLoader, ClassLoader linked,
            Object originalChild, Object derivedOf6, Object[] setter,
            StageBAudioEvidence.OriginalChildCallProof signedProof,
            NativeEarlySourceLifecycleBridge early,
            NativeRendererStreamEvidence renderer) {
        if(originalLoader==null || linked==null || originalChild==null
                || derivedOf6==null || setter==null || setter.length!=5
                || signedProof==null || !(setter[4] instanceof Long)
                || setter[0]==null || setter[1]==null || setter[2]==null
                || setter[3]==null || early==null || renderer==null)
            return result(originalChild,"DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING");
        final Object wrapper=setter[0],track=setter[1],album=setter[2],
                source=setter[3];
        final long epoch=((Long)setter[4]).longValue();
        if(epoch<0 || signedProof.wrapper!=wrapper || signedProof.track!=track
                || signedProof.albumOrToken!=album || signedProof.source!=source
                || signedProof.generation!=epoch)
            return result(originalChild,"DEFERRED_SIGNED_CALL_PROOF_MISMATCH");
        BooleanSupplier exactSource=()->{
            Object[] now=renderer.exactOriginalSetterGenerationAtMode0(source);
            if(now==null || now.length!=5 || now[0]!=wrapper
                    || now[1]!=track || now[2]!=album || now[3]!=source
                    || !(now[4] instanceof Long)
                    || ((Long)now[4]).longValue()!=epoch
                    || early.generation()!=epoch)
                return false;
            return early.isSuccessfulOriginalSource(epoch,track,album,source);
        };
        try {
            if(!exactSource.getAsBoolean())
                return result(originalChild,"DEFERRED_ORIGINAL_EPOCH_NOT_CURRENT");
            Object originalFactory=Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                originalLoader,originalChild,derivedOf6);
            if(originalFactory==null)
                return result(originalChild,"DEFERRED_ORIGINAL_FACTORY_NOT_PROVEN");
            Class<?> coordinator=Class.forName("CelikomMode0SourceFirstChild120",
                false,linked);
            Class<?> selectedType=Class.forName(
                "pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter$Selected",
                false,linked);
            Class<?> rangesType=Class.forName(
                "pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter$LocalRangeMap",
                false,linked);
            Class<?> uriType=Class.forName(
                "pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory$UriFactory",
                false,linked);
            Constructor<?> selectedConstructor=selectedType.getConstructor(
                Object.class,Object.class,Object.class,Object.class,
                Object.class,Object.class,long.class,String.class,
                String.class,String.class);
            // Recompute the independent issuer + original current PeriodID/SLOT_B
            // witness on EVERY call. A stale Child, queue or Next never inherits it.
            BiFunction<Object,Object,Object> selectedProvider=(child,factory)->{
                try {
                    if(child==null || factory==null || !exactSource.getAsBoolean())
                        return null;
                    Object period=early.originalPeriodCandidateForFactoryFirstOpen(
                        epoch,track,album,source);
                    if(period==null)return null;
                    NativeEarlySourceLifecycleBridge.CertifiedCurrentOriginalQueue q=
                        early.certifiedCurrentQueueAtFirstOpen(epoch,track,album,
                            source,period,renderer);
                    if(q==null || q.publisher==null || q.holder==null
                            || q.period!=period || q.track!=track
                            || q.album!=album || q.source!=source
                            || q.generation!=epoch
                            || !NativeTrackIdBetaPolicy.allows(q.publisher.trackId))
                        return null;
                    // The independently certified original publisher receipt is
                    // the identity of this edition; no server placeholder.
                    return selectedConstructor.newInstance(
                        track,album,q.publisher,q.holder,child,factory,epoch,
                        q.publisher.trackId,q.publisher.albumId,q.publisher.editionId);
                } catch(Throwable unavailable) {
                    return null;
                }
            };
            Function<Object,Object> approvedAsset=selected->{
                Object store=ownerStore;
                if(store==null || storeLoader!=linked || selected==null
                        || !selectedType.isInstance(selected))return null;
                try {
                    return store.getClass().getMethod(
                        "verifiedSignedAsset",selectedType).invoke(store,selected);
                } catch(Throwable unavailable) {
                    return null;
                }
            };
            Method prepare=coordinator.getMethod(
                "prepareDeferredVerifiedIssuerAtOriginalChild",
                ClassLoader.class,Object.class,Object.class,Object.class,
                Object.class,long.class,BiFunction.class,Function.class,
                BooleanSupplier.class,rangesType,uriType);
            Object result=prepare.invoke(null,originalLoader,originalChild,
                derivedOf6,track,source,epoch,selectedProvider,approvedAsset,
                exactSource,null,null);
            if(result==null)
                return result(originalChild,"DEFERRED_COORDINATOR_REJECTED");
            Object returned=result.getClass().getMethod("child").invoke(result);
            Object factory=result.getClass().getMethod("factory").invoke(result);
            if(returned==null || returned==originalChild || factory==null
                    || factory==originalFactory || !exactSource.getAsBoolean()
                    || Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                        originalLoader,returned,derivedOf6)!=factory)
                return result(originalChild,"DEFERRED_RETURNED_FACTORY_UNPROVEN");
            return result(returned,"DEFERRED_LIVE_CHILD_FACTORY_INSTALLED_ORIGINAL_UNTIL_ISSUER_FILE");
        } catch(Throwable unavailable) {
            return result(originalChild,"DEFERRED_HOST_LINKED_ABI_UNAVAILABLE");
        }
    }

    private static Object[] result(Object child,String status) {
        return new Object[]{child,status};
    }
}
