package pro.celikom.a1exitwitness;

import android.content.Context;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongSupplier;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;

/**
 * Live #120 mode-0 Child return -> exact host-linked class-backed deferred
 * Factory. Mirrors the *role* of ChromaSync mode-0, not its binary implementation.
 * Nothing here synthesizes publisher AlbumId/edition, permits prefetch or
 * downloads on the player thread. An unproved first open remains ORIGINAL.
 */
final class Native120LiveChildFactory120 {
    private static volatile Object ownerStore;
    private static volatile ClassLoader storeLoader;
    private static final ArrayList<DeferredBinding> deferredBindings=new ArrayList<>();

    private static final class DeferredBinding {
        final WeakReference<Object> source,track,album,item,deferred;
        final long generation;
        DeferredBinding(Object source,Object track,Object album,Object item,
                Object deferred,long generation) {
            this.source=new WeakReference<>(source);
            this.track=new WeakReference<>(track);
            this.album=new WeakReference<>(album);
            this.item=new WeakReference<>(item);
            this.deferred=new WeakReference<>(deferred);
            this.generation=generation;
        }
    }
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
                || signedProof==null || signedProof.item!=derivedOf6
                || signedProof.descriptor==null || !(setter[4] instanceof Long)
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
                Object.class,Object.class,Object.class,long.class,String.class,
                String.class,String.class,Object.class);
            // Recompute the source-bound CELIKOM grant plus current
            // PeriodID/SLOT_B holder and exact MediaItem on EVERY call.
            BiFunction<Object,Object,Object> selectedProvider=(child,factory)->{
                try {
                    if(child==null || factory==null || !exactSource.getAsBoolean())
                        return null;
                    Object period=early.originalPeriodCandidateForFactoryFirstOpen(
                        epoch,track,album,source);
                    if(period==null)return null;
                    NativeEarlySourceLifecycleBridge.CertifiedCurrentOwnerGrantQueue q=
                        early.ownerGrantCurrentQueueAtFirstOpen(epoch,track,album,
                            source,period,renderer);
                    if(q==null || q.ownerGrant==null || q.holder==null
                            || q.period!=period || q.track!=track
                            || q.album!=album || q.source!=source
                            || q.generation!=epoch
                            || !early.authorizedOwnerGrantTrack(q.ownerGrant.trackId)
                            || !renderer.exactCurrentOriginalMediaItemForPeriod(
                                period,source,derivedOf6))
                        return null;
                    return selectedConstructor.newInstance(
                        track,album,q.ownerGrant,q.holder,q.period,child,factory,epoch,
                        q.ownerGrant.trackId,q.ownerGrant.albumId,
                        q.ownerGrant.editionId,source);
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
                BooleanSupplier.class,rangesType,uriType,Runnable.class);
            Runnable closeGrantWindow=()->early.closeOwnerGrantWindow(
                epoch,track,album,source);
            Object result=prepare.invoke(null,originalLoader,originalChild,
                derivedOf6,track,source,epoch,selectedProvider,approvedAsset,
                exactSource,null,null,closeGrantWindow);
            if(result==null)
                return result(originalChild,"DEFERRED_COORDINATOR_REJECTED");
            Object returned=result.getClass().getMethod("child").invoke(result);
            Object factory=result.getClass().getMethod("factory").invoke(result);
            if(returned==null || returned==originalChild || factory==null
                    || factory==originalFactory || !exactSource.getAsBoolean()
                    || Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                        originalLoader,returned,derivedOf6)!=factory)
                return result(originalChild,"DEFERRED_RETURNED_FACTORY_UNPROVEN");
            boolean stale=false;
            synchronized(Native120LiveChildFactory120.class) {
                for(int i=deferredBindings.size()-1;i>=0;i--) {
                    DeferredBinding prior=deferredBindings.get(i);
                    if(prior.source.get()==null || prior.track.get()==null
                            || prior.album.get()==null || prior.item.get()==null
                            || prior.deferred.get()==null
                            || prior.generation!=epoch || prior.source.get()!=source) {
                        deferredBindings.remove(i);
                        stale=true;
                    }
                }
                if(deferredBindings.size()>=16)deferredBindings.remove(0);
                deferredBindings.add(new DeferredBinding(
                    source,track,album,derivedOf6,result,epoch));
            }
            if(stale)invalidateStoreOnly();
            return result(returned,"DEFERRED_LIVE_CHILD_FACTORY_INSTALLED_ORIGINAL_UNTIL_OWNER_GRANT_FILE");
        } catch(Throwable unavailable) {
            return result(originalChild,"DEFERRED_HOST_LINKED_ABI_UNAVAILABLE");
        }
    }

    /**
     * Called only by NativeOwnerControlPlane's existing network executor.
     * Resolves one unique live DeferredResult and materializes its complete MP3
     * through the existing owner file store. No work is done on Child/Factory/
     * DataSource/read callbacks. Any ambiguity or Next leaves ORIGINAL intact.
     */
    static String downloadApprovedFile(long generation,Object originalTrack,
            Object originalAlbum,Object originalSource,String trackId,
            NativeGrantContract.Grant grant,String ownerSessionId,
            NativeEarlySourceLifecycleBridge early,
            NativeRendererStreamEvidence renderer) {
        ClassLoader linked=storeLoader;
        Object store=ownerStore;
        if(linked==null || store==null || early==null || renderer==null
                || originalTrack==null || originalAlbum==null || originalSource==null
                || generation<0 || early.generation()!=generation
                || !NativeGrantContract.isExactTrackId(trackId)
                || grant==null || !trackId.equals(grant.trackId)
                || grant.albumId==null || grant.albumId.isEmpty()
                || grant.editionId==null || grant.editionId.isEmpty()
                || grant.durationMs<=0 || grant.version<=0
                || !grant.approved || !grant.entitled
                || grant.audioUrl==null || grant.expiresAtMs<=0
                || !"audio/mpeg".equals(grant.mimeType))
            return "OWNER_STORE_OR_SIGNED_GRANT_NOT_READY";
        if(ownerSessionId==null
                || !ownerSessionId.matches("[1-9][0-9]{0,17}"))
            return "CURRENT_OWNER_SESSION_ID_MISSING";
        Object[] setter=renderer.exactOriginalSetterGenerationAtMode0(originalSource);
        if(setter==null || setter.length!=5 || setter[0]==null
                || setter[1]!=originalTrack || setter[2]!=originalAlbum
                || setter[3]!=originalSource || !(setter[4] instanceof Long)
                || ((Long)setter[4]).longValue()!=generation
                || !early.isSuccessfulOriginalSource(generation,originalTrack,
                    originalAlbum,originalSource)
                || !early.hasExactOwnerGrant(generation,originalTrack,
                    originalAlbum,originalSource,grant))
            return "ORIGINAL_SOURCE_GENERATION_NOT_CURRENT";
        try {
            Class<?> selectedType=Class.forName(
                "pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter$Selected",
                false,linked);
            Class<?> liveType=Class.forName(
                "pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter$LiveSelection",
                false,linked);
            Object[] chosen=null;
            boolean firstOpenWon=false;
            for(int attempt=0;attempt<40;attempt++) {
                final ArrayList<DeferredBinding> snapshot;
                synchronized(Native120LiveChildFactory120.class) {
                    snapshot=new ArrayList<>(deferredBindings);
                }
                ArrayList<Object[]> matches=new ArrayList<>();
                for(DeferredBinding binding:snapshot) {
                    Object boundSource=binding.source.get();
                    Object track=binding.track.get(),album=binding.album.get();
                    Object item=binding.item.get(),deferred=binding.deferred.get();
                    if(boundSource!=originalSource || track!=originalTrack
                            || album!=originalAlbum || item==null || deferred==null
                            || binding.generation!=generation)continue;
                    Object child=deferred.getClass().getMethod("child").invoke(deferred);
                    Object factory=deferred.getClass().getMethod("factory").invoke(deferred);
                    if(child==null || factory==null)continue;
                    Object live=deferred.getClass().getMethod("downloadLiveSelection").invoke(deferred);
                    if(live==null || !liveType.isInstance(live))continue;
                    Object selected=liveType.getMethod("current").invoke(live);
                    if(selected==null) {
                        Object opened=deferred.getClass().getMethod(
                            "firstOpenAttempted").invoke(deferred);
                        firstOpenWon|=Boolean.TRUE.equals(opened);
                        continue;
                    }
                    if(!selectedType.isInstance(selected))continue;
                    Object currentPeriod=early.originalPeriodCandidateForFactoryFirstOpen(
                        generation,originalTrack,originalAlbum,originalSource);
                    if(currentPeriod==null)continue;
                    NativeEarlySourceLifecycleBridge.CertifiedCurrentOwnerGrantQueue queue=
                        early.ownerGrantCurrentQueueAtFirstOpen(generation,
                            originalTrack,originalAlbum,originalSource,currentPeriod,renderer);
                    if(queue==null || queue.period!=currentPeriod
                            || queue.track!=originalTrack || queue.album!=originalAlbum
                            || queue.source!=originalSource || queue.generation!=generation
                            || queue.ownerGrant==null || queue.ownerGrant.grant!=grant)
                        continue;
                    if(!renderer.exactCurrentOriginalMediaItemForPeriod(
                            currentPeriod,originalSource,item))continue;
                    NativeEarlySourceLifecycleBridge.CertifiedCurrentOwnerGrantQueue
                        stableQueue=early.ownerGrantCurrentQueueAtFirstOpen(generation,
                            originalTrack,originalAlbum,originalSource,currentPeriod,renderer);
                    if(stableQueue==null || stableQueue.period!=queue.period
                            || stableQueue.holder!=queue.holder
                            || stableQueue.ownerGrant!=queue.ownerGrant)continue;
                    Class<?> selectedClass=selected.getClass();
                    if(selectedClass.getField("track").get(selected)!=originalTrack
                            || selectedClass.getField("album").get(selected)!=originalAlbum
                            || selectedClass.getField("source").get(selected)!=originalSource
                            || selectedClass.getField("editionObject").get(selected)!=queue.ownerGrant
                            || selectedClass.getField("queueItem").get(selected)!=queue.holder
                            || selectedClass.getField("period").get(selected)!=queue.period
                            || selectedClass.getField("child").get(selected)!=child
                            || selectedClass.getField("factory").get(selected)!=factory
                            || selectedClass.getField("generation").getLong(selected)!=generation
                            || !trackId.equals(selectedClass.getField("trackId").get(selected))
                            || !grant.albumId.equals(selectedClass.getField("albumId").get(selected))
                            || !grant.editionId.equals(selectedClass.getField("editionId").get(selected)))
                        continue;
                    matches.add(new Object[]{selected,live});
                }
                if(matches.size()>1)return "AMBIGUOUS_CURRENT_CHILD_FACTORY";
                if(firstOpenWon)return "FIRST_OPEN_BEAT_FILE_READY";
                if(matches.size()==1) {
                    chosen=matches.get(0);
                    break;
                }
                if(early.generation()!=generation
                        || !early.isSuccessfulOriginalSource(generation,
                            originalTrack,originalAlbum,originalSource)
                        || !early.hasExactOwnerGrant(generation,originalTrack,
                            originalAlbum,originalSource,grant))
                    return "NEXT_OR_SOURCE_GENERATION_CHANGED";
                if(attempt<39)Thread.sleep(50L);
            }
            if(chosen==null)return "NO_UNIQUE_CURRENT_CHILD_MEDIAITEM_BEFORE_FIRST_OPEN";
            if(early.generation()!=generation
                    || !early.isSuccessfulOriginalSource(generation,originalTrack,
                        originalAlbum,originalSource)
                    || !early.hasExactOwnerGrant(generation,originalTrack,
                        originalAlbum,originalSource,grant))
                return "NEXT_OR_SOURCE_GENERATION_CHANGED";
            Class<?> grantType=Class.forName(
                "pro.celikom.yandex.nativehooklab.NativeGrantContract$Grant",
                false,linked);
            Object storeGrant=grant;
            if(!grantType.isInstance(storeGrant)) {
                storeGrant=grantType.getConstructor(String.class,String.class,
                    String.class,long.class,long.class,boolean.class,boolean.class,
                    String.class,long.class,String.class).newInstance(
                        grant.trackId,grant.albumId,grant.editionId,grant.durationMs,
                        grant.version,grant.approved,grant.entitled,grant.audioUrl,
                        grant.expiresAtMs,grant.mimeType);
            }
            Method download=store.getClass().getMethod("download",selectedType,
                liveType,grantType,long.class,String.class);
            Object outcome=download.invoke(store,chosen[0],chosen[1],
                storeGrant,grant.durationMs,ownerSessionId);
            return Boolean.TRUE.equals(outcome)
                ?"SEALED_MP3_READY":"FILE_STORE_REJECTED_OR_CANCELLED";
        } catch(InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return "WORKER_INTERRUPTED";
        } catch(Throwable unavailable) {
            return "REFLECTION_OR_FILE_STORE_FAILURE";
        }
    }

    private static void invalidateStoreOnly() {
        Object store=ownerStore;
        if(store!=null)try {
            store.getClass().getMethod("invalidate").invoke(store);
        } catch(Throwable ignored) { }
    }

    /** Owner Stop invalidates the only retained signed local asset. */
    static void invalidate() {
        synchronized(Native120LiveChildFactory120.class) {
            deferredBindings.clear();
        }
        invalidateStoreOnly();
    }

    private static Object[] result(Object child,String status) {
        return new Object[]{child,status};
    }
}
