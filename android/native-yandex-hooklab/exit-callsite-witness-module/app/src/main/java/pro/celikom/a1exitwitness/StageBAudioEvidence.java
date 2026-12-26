package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import java.util.concurrent.atomic.AtomicLong;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Session-local privacy-safe Stage B evidence from the *actual scoped native
 * module*, not the separate B42 JS / Java models. It records only finite,
 * categorised framework source-reader observations; never bytes, offsets,
 * source addresses, account values, identifiers, signed URLs or file paths.
 *
 * A reader invocation, even one linked by Java identity to MediaExtractor,
 * is NOT proof of the audible current track or an applied CELIKOM replacement.
 * Export runs only when the owner explicitly saves diagnostics.
 */
final class StageBAudioEvidence {
    // Android's Retrofit executor invokes the signed FileInfoApi method on a
    // DIFFERENT thread from the issuer's Gp0/Track request. Bind that exact
    // issuer-supplied numeric key only to a same-key signed tCa creator and
    // exact original player source setter, never to a guessed current track.
    private static final long ASYNC_ISSUER_MAX_AGE_MS = 30_000L;
    private final java.util.function.LongSupplier issuerClock;
    private final A1513IdBReadOnlyWitness a1513IdbReadOnlyWitness = new A1513IdBReadOnlyWitness();
    // Exact signed Track.album field witness. The field is used only when the
    // constructor/copy identity map has no link; disagreement is fail-closed.
    private volatile Field exactNativeTrackAlbumField;
    private volatile Class<?> exactNativeTrackAlbumClass;

    // The existing source observers feed one bounded read-only 2010 diagnostic.
    private NativeSourceBatchTrace sourceBatchTrace;
    synchronized void setSourceBatchTrace(NativeSourceBatchTrace trace) {
        sourceBatchTrace=trace;
    }

    synchronized String setExactNativeTrackAlbumField(Field field,Class<?> albumClass) {
        if(field==null || albumClass==null
                || !"ru.yandex.music.data.audio.o".equals(
                    field.getDeclaringClass().getName())
                || !"ru.yandex.music.data.audio.Album".equals(albumClass.getName())
                || field.getType()!=albumClass)
            return "TRACK_ALBUM_FIELD_OWNER_OR_TYPE_MISMATCH";
        try {
            field.setAccessible(true);
        } catch(Throwable inaccessible) {
            return "TRACK_ALBUM_FIELD_NOT_ACCESSIBLE";
        }
        exactNativeTrackAlbumField=field;
        exactNativeTrackAlbumClass=albumClass;
        return "UNIQUE_FINAL_TYPED_FIELD";
    }
    private Object exactAlbumForLink(NativeTrackSourceLink link) {
        if(link==null || link.track==null || link.wrapper==null)return null;
        Object track=link.track.get(),wrapper=link.wrapper.get();
        if(track==null || wrapper==null)return null;
        Object linkedAlbum=link.albumInstance==null?null:link.albumInstance.get();
        Object creatorAlbum=null,flowAlbum=null;
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator!=null) {
            if(creator.length!=2 || creator[0]!=track || creator[1]==null)return null;
            creatorAlbum=creator[1];
        }
        Object[] flow=exactOriginalTrackAlbumForWrapper(wrapper);
        if(flow!=null) {
            if(flow.length!=2 || flow[0]!=track || flow[1]==null)return null;
            flowAlbum=flow[1];
        }
        if(linkedAlbum!=null && creatorAlbum!=null && linkedAlbum!=creatorAlbum)return null;
        if(linkedAlbum!=null && flowAlbum!=null && linkedAlbum!=flowAlbum)return null;
        if(creatorAlbum!=null && flowAlbum!=null && creatorAlbum!=flowAlbum)return null;
        return linkedAlbum!=null?linkedAlbum:creatorAlbum!=null?creatorAlbum:flowAlbum;
    }
    /**
     * A Track can be reused by the publisher while its Album association is
     * invalidated. Keep the creator's exact birth pair, but reuse it only when
     * this same wrapper is bound to the exact original Player Source and the
     * read-only setter ledger proves one successful Track+Album+Source tuple.
     */
    private WrapperBirth exactFlowCreatorBirthForLiveSource(Object wrapper) {
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        if(birth==null || birth.conflicted || !birth.creatorOwnerAtBirth
                || (birth.scopeAtBirth!=12 && birth.scopeAtBirth!=14)
                || birth.scopeAtBirth==12 && !birth.laterFlowEmitted
                || birth.creatorTrack==null || birth.albumAtBirth==null
                || birth.observedTrack==null)return null;
        Object track=birth.creatorTrack.get(),album=birth.albumAtBirth.get();
        if(track==null || album==null || birth.observedTrack.get()!=track
                || !wasNativeTrackFlowItem(track))return null;
        NativeTrackSourceLink link=null;
        for(NativeTrackSourceLink candidate:nativeTrackSourceLinks) {
            if(candidate.wrapper==null || candidate.wrapper.get()!=wrapper)continue;
            if(link!=null)return null;
            link=candidate;
        }
        // Do not call findByWrapper(): it may restore an evicted link and
        // change the historical classifier result as a side effect.
        if(link==null || link.playerSourceConflicted || link.track==null
                || link.track.get()!=track || link.playerSource==null)return null;
        Object source=link.playerSource.get();
        // On signed #120, this ORIGINAL setter can carry wrapper as a
        // token where the creator/Flow still has the independent real Album.
        // Requiring the impossible Track+realAlbum+Source setter tuple made
        // exactFlowCreatorBirthForLiveSource permanently unavailable for
        // that route. Require the exact latest successful setter instead,
        // with its ACTUAL Album-or-token and unique original source.
        if(source==null || sourceBatchTrace==null
                || !sourceBatchTrace.hasCurrentOriginalSetterForIndependentAlbum(
                    wrapper,track,album,source))return null;
        Object linkedAlbum=link.albumInstance==null?null:link.albumInstance.get();
        if(linkedAlbum!=null && linkedAlbum!=album)return null;
        return birth;
    }
    private void traceStage(NativeSourceBatchTrace.Stage stage,NativeTrackSourceLink link) {
        if(sourceBatchTrace==null || link==null || link.track==null)return;
        if(link.playerSourceConflicted)return;
        Object track=link.track.get();
        Object playerSource=link.playerSource==null?null:link.playerSource.get();
        sourceBatchTrace.observe(stage,track,exactAlbumForLink(link),playerSource);
    }
    StageBAudioEvidence() { this(() -> System.nanoTime()/1_000_000L); }
    StageBAudioEvidence(java.util.function.LongSupplier clock) {
        if(clock==null) throw new IllegalArgumentException("ISSUER_CLOCK_REQUIRED");
        issuerClock=clock;
    }
    // Up to 16 real descriptor objects weakly held, reference (==) only.
    // Neither source identity, URL nor track fields are ever serialized.
    private final ArrayList<WeakReference<Object>> nativeDescriptors = new ArrayList<>();
    private final ArrayList<WeakReference<Object>> exoSourceInstances = new ArrayList<>();
    // NAV88: finite weak one-shot first positive read per successful vendor OPEN.
    // Independent of the legacy process-wide 16-read sampling limit.
    private static final int MAX_PENDING_FIRST_READS=16;
    private static final class PendingFirstRead {
        final WeakReference<Object> ds,track,album,playerSource;
        PendingFirstRead(Object d,Object t,Object a,Object s) {
            ds=new WeakReference<>(d);track=new WeakReference<>(t);
            album=a==null?null:new WeakReference<>(a);
            playerSource=new WeakReference<>(s);
        }
    }
    private final ArrayList<PendingFirstRead> pendingFirstReads=new ArrayList<>();
    private volatile boolean hasPendingFirstReads;
    private final AtomicLong firstReadProofRegistered=new AtomicLong();
    private final AtomicLong firstReadProofMatched=new AtomicLong();
    private final AtomicLong firstReadProofExpired=new AtomicLong();
    private final AtomicLong firstReadProofEvicted=new AtomicLong();
    private final AtomicLong firstReadProofInvalidated=new AtomicLong();
    private final AtomicLong firstReadProofIdentityLost=new AtomicLong();
    private final AtomicLong firstReadProofConflict=new AtomicLong();
    // True distinct source *instances*, even after rebind/retry. This bounded
    // weak identity set is independent of track-link generations.
    private final ArrayList<WeakReference<Object>> distinctLinkedReadSources =
        new ArrayList<>();
    private final AtomicLong exoSourceReadProbeBudget = new AtomicLong();
    private final AtomicLong exoSourceInstancesCreated = new AtomicLong();
    private final AtomicLong exoSourceInstancesOpened = new AtomicLong();
    private final AtomicLong exoSourceInstancesRead = new AtomicLong();
    private final AtomicLong exoDescriptorResults = new AtomicLong();
    private final AtomicLong exoFactorySameDescriptor = new AtomicLong();
    private final AtomicLong exoFactoryResults = new AtomicLong();
    private final AtomicLong originalMediaItemAnchors = new AtomicLong();
    private final AtomicLong originalMediaItemDescriptors = new AtomicLong();
    private final AtomicLong originalMediaItemConflicts = new AtomicLong();
    // BETA15: finite labels only, never MediaItem values, identities or URLs.
    // These split the unlinked BETA14 child-factory seam into exact reasons.
    private final AtomicLong originalChildHookRegistered = new AtomicLong();
    private final AtomicLong originalChildEntered = new AtomicLong();
    private final AtomicLong originalChildCreatorMatched = new AtomicLong();
    private final AtomicLong originalChildCreatorMissing = new AtomicLong();
    private final AtomicLong originalChildSetterMatched = new AtomicLong();
    private final AtomicLong originalChildSetterMissing = new AtomicLong();
    private final AtomicLong originalChildSetterSourceDifferent = new AtomicLong();
    // BETA16: bounded nonsecret reason buckets. All original Java identity,
    // scope and grant gates remain fail-closed; no values/IDs/URLs emitted.
    private final AtomicLong childNullItem = new AtomicLong();
    private final AtomicLong childNoAnchors = new AtomicLong();
    private final AtomicLong childLiveDifferentItem = new AtomicLong();
    private final AtomicLong childOnlyExpiredItems = new AtomicLong();
    private final AtomicLong childDuplicateItemAnchor = new AtomicLong();
    private final AtomicLong childConflictedItemAnchor = new AtomicLong();
    private final AtomicLong childWeakWrapperLost = new AtomicLong();
    private final AtomicLong childWeakSourceLost = new AtomicLong();
    private final AtomicLong childWrapperLinkMissing = new AtomicLong();
    private final AtomicLong childWrapperLinkAmbiguous = new AtomicLong();
    private final AtomicLong childOriginalCreatorRejected = new AtomicLong();
    private final AtomicLong childBetaCreatorRejected = new AtomicLong();
    // BETA17: read-only, identity-only comparison of the caller dA9/gA9
    // objects in signed iLb.<init> and lLb.if. NOT an approval/binding gate.
    private final AtomicLong childCallerContextUnavailable = new AtomicLong();
    private final AtomicLong childCallerPairSameItem = new AtomicLong();
    private final AtomicLong childCallerPairDifferentItem = new AtomicLong();
    private final AtomicLong childCallerPairAmbiguous = new AtomicLong();
    private final AtomicLong childCallerOwnerOnly = new AtomicLong();
    private final AtomicLong childCallerConfigOnly = new AtomicLong();
    private final AtomicLong childCallerNoMatch = new AtomicLong();
    private final AtomicLong childCoroutineScopeMatch = new AtomicLong();
    private final AtomicLong childCoroutineScopeReject = new AtomicLong();
    private final AtomicLong childCoroutineDescriptorLinks = new AtomicLong();
    // BETA107: exact Child identity may live in an outer still-active resume frame.
    private final AtomicLong childCoroutineItemExactCurrentScope = new AtomicLong();
    private final AtomicLong childCoroutineItemExactNestedScope = new AtomicLong();
    private final AtomicLong childCoroutineItemAmbiguous = new AtomicLong();
    private final AtomicLong childCoroutineItemMissing = new AtomicLong();
    private final AtomicLong childCoroutineItemConflict = new AtomicLong();
    private final AtomicLong childCallProofPinned = new AtomicLong();
    private final AtomicLong childCallProofAccepted = new AtomicLong();
    private final AtomicLong childCallProofRejected = new AtomicLong();
    private final AtomicLong exoOpenResults = new AtomicLong();
    private final AtomicLong exoPositiveReads = new AtomicLong();
    private final AtomicLong exoEndOfSource = new AtomicLong();
    private final AtomicLong exoFailures = new AtomicLong();
    private final AtomicLong fileInfoResults = new AtomicLong();
    private final AtomicLong directDownloadInfoResults = new AtomicLong();
    private final AtomicLong reader0 = new AtomicLong();
    private final AtomicLong reader1 = new AtomicLong();
    private final AtomicLong extractor0 = new AtomicLong();
    private final AtomicLong extractor1 = new AtomicLong();
    private final AtomicLong extractorOther = new AtomicLong();
    private final AtomicLong sameObjectReads = new AtomicLong();
    private final AtomicLong positiveReads = new AtomicLong();
    private final AtomicLong endOfSourceReads = new AtomicLong();
    private final AtomicLong failedReads = new AtomicLong();

    // Exact selected-track Flow -> native wrapper -> descriptor -> Exo factory
    // continuity. All identities are compared only with ==. The exact
    // descriptor is temporarily retained after the factory handoff.
    private static final class NativeTrackSourceLink {
        WeakReference<Object> track;
        WeakReference<Object> wrapper;
        WeakReference<Object> descriptor;
        // BETA27: bounded lineage-local retention, not an alternative identity
        // or approval path. Keep the witnessed descriptor alive through first
        // OPEN; release on touch or descriptor rebind.
        Object firstOpenDescriptorPin;
        WeakReference<Object> factoryResult;
        WeakReference<Object> sourceInstance;
        WeakReference<Object> pendingFirstOpenSource;
        WeakReference<Object> playerSource;
        WeakReference<Object> albumInstance;
        boolean playerSourceConflicted;
        // True only for the signed creator-owned tCa born BEFORE its Track
        // entered Flow. Keep NAV40 historical 12/16 verdicts unchanged,
        // while allowing exact original Exo descriptor continuity.
        boolean creatorOnlyAtBirth;
        // A positive read is only attributable after open() succeeded on
        // THIS source and THIS lineage. Never rely on aggregate read counts.
        boolean sourceOpened;
        boolean sourceEverTouched;
        boolean sourceReadAfterOpen;
        boolean sourceAlbumReadAfterOpen;
        // Durable, value-free proof that sourceInstance was linked through the
        // exact descriptor -> factory identity chain. Vendor descriptor/factory
        // objects may be collected after first OPEN; this bit remains bound to
        // the current weak sourceInstance and resets on every lineage rebind.
        boolean factorySourceIdentityBound;
        // NAV53: only a DataSource whose deferred route arm succeeded is
        // committed for this descriptor generation. Pending arm is protected
        // separately so concurrent sibling products cannot race the decision.
        boolean firstOpenSourceCommitted;
    }
    // NAV60: the wrapper may be rebuilt/collected while the exact Player Source,
    // Track and Album (or owner-consented track-only token) still identify lineage.
    private static final class CommittedDataSourceLink {
        final WeakReference<Object> wrapper,track,album,playerSource,dataSource;
        final boolean betaOnly;
        boolean conflicted;
        CommittedDataSourceLink(Object wrapper,Object track,Object album,boolean betaOnly,
                Object playerSource,Object dataSource,boolean conflicted) {
            this.wrapper=new WeakReference<>(wrapper);
            this.track=new WeakReference<>(track);
            this.album=new WeakReference<>(album);
            this.betaOnly=betaOnly;
            this.playerSource=new WeakReference<>(playerSource);
            this.dataSource=new WeakReference<>(dataSource);
            this.conflicted=conflicted;
        }
    }
    private static final class TrackAlbumLink {
        WeakReference<Object> track;
        WeakReference<Object> album;
        boolean conflicted;
    }
    private static final class TrackContinuationLink {
        WeakReference<Object> continuation;
        WeakReference<Object> track;
        boolean conflicted;
    }
    // Exact Fp0 continuation instances only; no reads of Track or coroutine fields.
    private final ArrayList<TrackContinuationLink> trackContinuations = new ArrayList<>();
    private static final class MainSourceContinuationLink {
        WeakReference<Object> continuation;
        WeakReference<Object> wrapper;
        boolean conflicted;
    }
    private final ArrayList<MainSourceContinuationLink> mainSourceContinuations =
        new ArrayList<>();
    private final ArrayList<WeakReference<Object>> nativeTrackFlowItems = new ArrayList<>();
    private final ArrayList<TrackAlbumLink> nativeTrackAlbumLinks = new ArrayList<>();
    private final ArrayList<NativeTrackSourceLink> nativeTrackSourceLinks = new ArrayList<>();
    /**
     * Factory products are not necessarily opened in creation order.
     * Preserve every bounded original instance identity independently of
     * the link's latest construction witness. Never select by newest item.
     */
    private static final class ExactFactorySourceBirth {
        final WeakReference<Object> source;
        final WeakReference<Object> factory;
        final WeakReference<Object> nestedFactory;
        final WeakReference<Object> descriptor;
        final NativeTrackSourceLink link;
        boolean conflicted;
        ExactFactorySourceBirth(Object source,Object factory,
                NativeTrackSourceLink link,Object nestedFactory) {
            this.source=new WeakReference<>(source);
            this.factory=new WeakReference<>(factory);
            this.descriptor=new WeakReference<>(
                link.descriptor==null?null:link.descriptor.get());
            this.nestedFactory=nestedFactory==null
                ?null:new WeakReference<>(nestedFactory);
            this.link=link;
        }
    }
    private final ArrayList<ExactFactorySourceBirth> exactFactorySourceBirths=
        new ArrayList<>();
    private boolean exactFactoryBirthsSaturated;

    private static final class PendingNestedFactorySourceBirth {
        final WeakReference<Object> source;
        final WeakReference<Object> nestedFactory;
        PendingNestedFactorySourceBirth(Object source,Object nestedFactory) {
            this.source=new WeakReference<>(source);
            this.nestedFactory=new WeakReference<>(nestedFactory);
        }
    }
    // A scope exists only while the exact signed outer c.for factory is
    // executing. Its nested $b.for products are held briefly until c.for
    // returns and onExoFactoryCreated() has installed the descriptor link.
    static final class ExactNestedFactorySourceScope {
        final ExactNestedFactorySourceScope previous;
        final ArrayList<PendingNestedFactorySourceBirth> births=
            new ArrayList<>();
        boolean saturated;
        ExactNestedFactorySourceScope(ExactNestedFactorySourceScope previous) {
            this.previous=previous;
        }
    }
    private final ThreadLocal<ExactNestedFactorySourceScope>
        activeExactNestedFactorySourceScope=new ThreadLocal<>();

    // BETA25: finite first-open rejection evidence. These counters never
    // export object identities, IDs, URLs, source addresses or audio bytes.
    private final AtomicLong firstOpenHookEntered = new AtomicLong();
    private final AtomicLong firstOpenCandidateRejected = new AtomicLong();
    private final AtomicLong firstOpenSourceNull = new AtomicLong();
    private final AtomicLong firstOpenFactoryBirthsSaturated = new AtomicLong();
    private final AtomicLong firstOpenTouchedHistorySaturated = new AtomicLong();
    private final AtomicLong firstOpenSourceAlreadyTouched = new AtomicLong();
    private final AtomicLong firstOpenBirthNotFound = new AtomicLong();
    private final AtomicLong firstOpenBirthAmbiguous = new AtomicLong();
    private final AtomicLong firstOpenBirthConflicted = new AtomicLong();
    private final AtomicLong firstOpenFactoryWeakLost = new AtomicLong();
    private final AtomicLong firstOpenLinkMissing = new AtomicLong();
    private final AtomicLong firstOpenFactoryLinkMismatch = new AtomicLong();
    private final AtomicLong firstOpenDescriptorLost = new AtomicLong();
    private final AtomicLong firstOpenTrackLost = new AtomicLong();
    private final AtomicLong firstOpenWrapperLost = new AtomicLong();
    private final AtomicLong firstOpenAlreadyOpened = new AtomicLong();
    private final AtomicLong firstOpenAlreadyTouched = new AtomicLong();
    private final AtomicLong firstOpenReadAfterOpen = new AtomicLong();
    private final AtomicLong firstOpenSiblingTouched = new AtomicLong();
    private final AtomicLong firstOpenWrapperLinkMissing = new AtomicLong();
    private final AtomicLong firstOpenWrapperLinkAmbiguous = new AtomicLong();
    private final AtomicLong firstOpenWrapperLinkRebound = new AtomicLong();
    private final AtomicLong firstOpenFactoryLinkMissing = new AtomicLong();
    private final AtomicLong firstOpenFactoryLinkAmbiguous = new AtomicLong();
    private final AtomicLong firstOpenFactoryLinkRebound = new AtomicLong();
    private final AtomicLong firstOpenOriginalCreatorMissing = new AtomicLong();
    private final AtomicLong firstOpenBetaCreatorMissing = new AtomicLong();
    private final AtomicLong firstOpenCreatorTrackMismatch = new AtomicLong();
    private final AtomicLong firstOpenCreatorTokenMissing = new AtomicLong();
    private final AtomicLong firstOpenAlbumMismatch = new AtomicLong();
    private final AtomicLong firstOpenCandidateAccepted = new AtomicLong();
    private final AtomicLong firstOpenSetterMatch = new AtomicLong();
    private final AtomicLong firstOpenSetterMissing = new AtomicLong();
    private final AtomicLong firstOpenDeferredArmCalled = new AtomicLong();
    private final AtomicLong firstOpenDeferredArmAccepted = new AtomicLong();
    private final AtomicLong firstOpenDeferredArmRejected = new AtomicLong();
    private final AtomicLong firstOpenArmExceptions = new AtomicLong();

    // Original iLb source anchor; child Of6 may be a different Java object.
    // No global/latest wrapper, value-based equality or vendor fields.
    private static final class OriginalMediaSourceItemLink {
        final WeakReference<Object> source,item,wrapper,owner,configuration;
        boolean conflicted;
        OriginalMediaSourceItemLink(Object source,Object item,Object wrapper,
                Object owner,Object configuration) {
            this.source=new WeakReference<>(source);
            this.item=new WeakReference<>(item);
            this.wrapper=new WeakReference<>(wrapper);
            this.owner=new WeakReference<>(owner);
            this.configuration=new WeakReference<>(configuration);
        }
    }
    private final ArrayList<OriginalMediaSourceItemLink>
        originalMediaSourceItems = new ArrayList<>();
    private static final int MAX_ORIGINAL_CHILD_MEDIAITEMS_PER_COROUTINE=16;
    private static final class OriginalChildMediaItemIdentity {
        final WeakReference<Object> item,wrapper,descriptor;
        boolean conflicted;
        OriginalChildMediaItemIdentity(Object item,Object wrapper,Object descriptor) {
            this.item=new WeakReference<>(item);
            this.wrapper=new WeakReference<>(wrapper);
            this.descriptor=new WeakReference<>(descriptor);
        }
    }
    /**
     * BETA108: a strictly local proof held by ONE signed original Child hook
     * invocation across chain.proceed(). No global promotion, no weak coroutine
     * lookup after return, and no authority beyond this exact setter generation.
     */
    static final class OriginalChildCallProof {
        final Object item,wrapper,track,albumOrToken,source,descriptor;
        final long generation;
        private OriginalChildCallProof(Object item,Object wrapper,Object track,
                Object albumOrToken,Object source,Object descriptor,long generation) {
            this.item=item;
            this.wrapper=wrapper;
            this.track=track;
            this.albumOrToken=albumOrToken;
            this.source=source;
            this.descriptor=descriptor;
            this.generation=generation;
        }
    }

    private static final class OriginalChildCoroutineCapture {
        final WeakReference<Object> coroutine,source;
        final ArrayList<OriginalChildMediaItemIdentity> childMediaItems=new ArrayList<>();
        boolean conflict,childIdentitySaturated;
        OriginalChildCoroutineCapture(Object coroutine,Object source) {
            this.coroutine=new WeakReference<>(coroutine);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<OriginalChildCoroutineCapture> originalChildCaptures =
        new ArrayList<>();
    private final ThreadLocal<ArrayList<OriginalChildCoroutineCapture>>
        activeOriginalChildSourceScopes = new ThreadLocal<>();
    // First open/read/close permanently disqualifies this Java instance as a
    // *fresh* candidate even if a later factory links that SAME instance.
    // Weak, bounded, identity-only; saturation fails closed.
    private final ArrayList<WeakReference<Object>> touchedSourceInstances =
        new ArrayList<>();
    private WeakReference<Object> lastTouchedSource;
    private boolean touchedHistorySaturated;
    private static final int MAX_TOUCHED_SOURCE_INSTANCES = 256;
    private boolean wasSourceTouched(Object source) {
        if(source==null || touchedHistorySaturated)return true;
        if(lastTouchedSource!=null && lastTouchedSource.get()==source)return true;
        for(int i=touchedSourceInstances.size()-1;i>=0;i--) {
            Object prior=touchedSourceInstances.get(i).get();
            if(prior==source) {
                lastTouchedSource=touchedSourceInstances.get(i);
                return true;
            }
            if(prior==null)touchedSourceInstances.remove(i);
        }
        return false;
    }
    private void markSourceTouched(Object source) {
        if(source==null)return;
        // Touching begins the open/read lifecycle, it does NOT finish it.
        // Keep the exact descriptor strongly reachable until this exact
        // factory-produced DataSource closes or its open throws; otherwise
        // its weak S02 identity can disappear between open-attempt and
        // successful-open callbacks.
        if(wasSourceTouched(source))return;
        if(touchedSourceInstances.size()>=MAX_TOUCHED_SOURCE_INSTANCES) {
            // No evicted live source may ever be accidentally treated as
            // a new unopened DataSource on a future factory rebind.
            if(touchedSourceInstances.get(0).get()!=null)
                touchedHistorySaturated=true;
            touchedSourceInstances.remove(0);
        }
        lastTouchedSource=new WeakReference<>(source);
        touchedSourceInstances.add(lastTouchedSource);
    }

    private void releaseFirstOpenDescriptorPinForSource(Object source) {
        if(source==null)return;
        NativeTrackSourceLink link=findBySource(source);
        if(link==null || link.sourceInstance==null
                || link.sourceInstance.get()!=source
                || link.factoryResult==null || link.factoryResult.get()==null)return;
        Object pending=link.pendingFirstOpenSource==null
            ?null:link.pendingFirstOpenSource.get();
        boolean exactPending=pending==source;
        boolean exactCommitted=link.firstOpenSourceCommitted
            && link.sourceInstance.get()==source;
        // An unselected sibling product must never release the selected
        // descriptor pin. Only the exact pending/committed first-open source
        // owns this lifetime transition.
        if(!exactPending && !exactCommitted)return;
        link.firstOpenDescriptorPin=null;
    }
    // NAV40: exact original tCa creator-owned Track + Album, weak only.
    private static final class WrapperBirth {
        final WeakReference<Object> wrapper;
        // Observed Track is diagnostic identity only. Only creatorTrack below
        // can authorize a Track/Album lineage.
        final WeakReference<Object> observedTrack;
        final WeakReference<Object> creatorTrack;
        final WeakReference<Object> albumAtBirth;
        final int scopeAtBirth;
        final boolean creatorOwnerAtBirth;
        final String originalConstructorKey;
        final long bornElapsedMs;
        boolean laterFlowEmitted;
        boolean conflicted;
        NativeSourceBatchTrace.IdOrigin candidateOrigin=NativeSourceBatchTrace.IdOrigin.UNKNOWN;
        void noteCandidateOrigin(NativeSourceBatchTrace.IdOrigin origin) {
            if(candidateOrigin==NativeSourceBatchTrace.IdOrigin.UNKNOWN)candidateOrigin=origin;
            else if(candidateOrigin!=origin)candidateOrigin=NativeSourceBatchTrace.IdOrigin.MIXED;
        }
        WrapperBirth(Object wrapper,int scopeAtBirth,Object observedTrack,Object track,
                Object album,String constructorKey,boolean creatorOwnerAtBirth,long bornElapsedMs) {
            this.wrapper=new WeakReference<>(wrapper);
            this.scopeAtBirth=scopeAtBirth;
            this.creatorOwnerAtBirth=creatorOwnerAtBirth;
            this.observedTrack=observedTrack==null?null:new WeakReference<>(observedTrack);
            this.creatorTrack=track==null?null:new WeakReference<>(track);
            this.albumAtBirth=album==null?null:new WeakReference<>(album);
            this.originalConstructorKey=constructorKey;
            this.bornElapsedMs=bornElapsedMs;
        }
    }
    private final ArrayList<WrapperBirth> wrapperBirths = new ArrayList<>();
    // Same Request object created by ExitCallsiteWitness; weak and bounded.
    // FileInfo never enters the unscoped/time-window issuer observation path.
    private final ArrayList<WeakReference<
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request>>
        pendingPublisherFileInfoRequests = new ArrayList<>();
    // Provenance must originate from the issuer-annotated trackId method on
    // a REAL concrete Retrofit proxy, inside the exact Gp0 Track request.
    // String IDs are never included in exported diagnostics or saved files.
    private static final class PublisherTrackIdLink {
        WeakReference<Object> track,album;
        String id;
        boolean conflict;
        NativeSourceBatchTrace.IdOrigin origin=NativeSourceBatchTrace.IdOrigin.ISSUER_SCOPED;
    }
    private final ArrayList<PublisherTrackIdLink> publisherTrackIds=new ArrayList<>();
    // Issuer annotation-proven IDs waiting for an exact signed original
    // tCa(String) creator. In-memory only; IDs never leave in diagnostic TXT.
    private static final class AsyncIssuerObservation {
        final String id;
        long observedElapsedMs;
        AsyncIssuerObservation(String value,long now) {
            id=value;observedElapsedMs=now;
        }
    }
    private final ArrayList<AsyncIssuerObservation> unscopedIssuerObservations =
        new ArrayList<>();
    private static boolean inIssuerWindow(long a,long b) {
        if(a<0 || b<0)return false;
        long delta=a>=b?a-b:b-a;
        return delta<=ASYNC_ISSUER_MAX_AGE_MS;
    }
    private void noteUnscopedPublisherId(String id) {
        // Preserve the publisher's *actual* annotated numeric ID, even when
        // this edition is absent from CELIKOM's small owner-trial allowlist.
        // This is a bounded issuer observation ONLY: no prefetch, grant or
        // alternate route is ever authorized for an unknown ID.
        if(!NativeGrantContract.isExactTrackId(id))return;
        long now=issuerClock.getAsLong();
        for(int i=unscopedIssuerObservations.size()-1;i>=0;i--) {
            AsyncIssuerObservation previous=unscopedIssuerObservations.get(i);
            if(!inIssuerWindow(now,previous.observedElapsedMs)
                    || now<previous.observedElapsedMs)
                unscopedIssuerObservations.remove(i);
            else if(id.equals(previous.id)) {
                previous.observedElapsedMs=now;
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_ID_OBSERVED);
                return;
            }
        }
        // One selected source can be prepared among several original
        // concurrent FileInfo prefetch requests. Keep a small, bounded set of
        // ORIGINAL issuer IDs so the selected key is not silently discarded
        // merely because three unrelated preloads arrived first. No eviction
        // or guessing while tickets are still fresh.
        if(unscopedIssuerObservations.size()>=16)return;
        unscopedIssuerObservations.add(new AsyncIssuerObservation(id,now));
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_ID_OBSERVED);
    }
    // An expired issuer ticket is a hard rejection: it must never turn into
    // a weaker constructor-only fallback when the callback arrived too late.
    private boolean hasObservedPublisherTicket(String id) {
        for(AsyncIssuerObservation observed:unscopedIssuerObservations)
            if(id!=null && id.equals(observed.id))return true;
        return false;
    }
    private boolean issuerTicketMatchesCreator(WrapperBirth birth) {
        if(birth==null || !NativeGrantContract.isExactTrackId(
                birth.originalConstructorKey))return false;
        long now=issuerClock.getAsLong();
        for(AsyncIssuerObservation ticket:unscopedIssuerObservations) {
            if(!birth.originalConstructorKey.equals(ticket.id))continue;
            if(now<ticket.observedElapsedMs
                    || !inIssuerWindow(now,ticket.observedElapsedMs)
                    || !inIssuerWindow(birth.bornElapsedMs,ticket.observedElapsedMs)) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_CREATOR_STALE);
                return false;
            }
            return true;
        }
        return false;
    }
    private WrapperBirth uniqueOriginalCreatorBirth(Object wrapper) {
        if(wrapper==null)return null;
        WrapperBirth birth=null;
        for(WrapperBirth item:wrapperBirths) {
            if(item.wrapper.get()!=wrapper)continue;
            if(birth!=null)return null;
            birth=item;
        }
        return birth;
    }
    // 10AGE/Ramil' beta: publisher-annotated trackId was observed inside
    // exact native Gp0(Track) request, but the publisher's Album Java object
    // was not observed on the owner handset. Separate from strict triple IDs.
    private static final class BetaTrackIdLink {
        final WeakReference<Object> track;
        final String signedId;
        boolean conflict;
        NativeSourceBatchTrace.IdOrigin origin=NativeSourceBatchTrace.IdOrigin.ISSUER_SCOPED;
        BetaTrackIdLink(Object track,String id) {
            this.track=new WeakReference<>(track);
            signedId=id;
        }
    }
    private final ArrayList<BetaTrackIdLink> betaTrackIds=new ArrayList<>();
    interface AuthenticatedPublisherTrackPrefetch {void warm(String id);}
    private AuthenticatedPublisherTrackPrefetch ownerTrackPrefetch;
    synchronized void setAuthenticatedPublisherTrackPrefetch(
            AuthenticatedPublisherTrackPrefetch prefetch) {
        ownerTrackPrefetch=prefetch;
        if(prefetch!=null)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_CALLBACK_BOUND);
    }
    /**
     * A creator can precede owner activation. Replay it only when its exact
     * publisher key matches the ID bound to the current original source setter.
     * MediaSession IDs and recent sibling/queue-prefetch keys are not substitutes.
     */
    // Accept only the publisher TrackID captured from the exact current source
    // setter. Never pass NativeCurrentSong/MediaSession Snapshot.id here.
    synchronized int prefetchCurrentCreatorKey(String exactPublisherTrackId) {
        AuthenticatedPublisherTrackPrefetch prefetch=ownerTrackPrefetch;
        if(prefetch==null) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_CALLBACK_MISSING);
            return 0;
        }
        if(exactPublisherTrackId==null
                || !NativeGrantContract.isExactTrackId(exactPublisherTrackId)) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_REPLAY_EMPTY);
            return 0;
        }
        long now=issuerClock.getAsLong();
        int warmed=0;
        for(int i=wrapperBirths.size()-1;i>=0 && warmed<1;i--) {
            WrapperBirth birth=wrapperBirths.get(i);
            if(birth.wrapper==null || birth.wrapper.get()==null) {
                wrapperBirths.remove(i);
                continue;
            }
            if(!birth.creatorOwnerAtBirth || birth.conflicted
                    || now<birth.bornElapsedMs
                    || now-birth.bornElapsedMs>120000L)continue;
            String key=birth.originalConstructorKey;
            if(!isPinnedCurrentTrackKey(key,exactPublisherTrackId))continue;
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_REPLAYED);
            prefetch.warm(key);
            warmed=1;
        }
        if(warmed==0)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_REPLAY_EMPTY);
        return warmed;
    }

    static boolean isPinnedCurrentTrackKey(String candidate,String pinnedTrackId) {
        return candidate!=null && pinnedTrackId!=null
            && NativeGrantContract.isExactTrackId(candidate)
            && NativeGrantContract.isExactTrackId(pinnedTrackId)
            && pinnedTrackId.equals(candidate);
    }
    private static String numericOriginalId(Object raw) {
        if(!(raw instanceof String) && !(raw instanceof Long)
                && !(raw instanceof Integer))return null;
        String id=String.valueOf(raw);
        return id.matches("[1-9][0-9]{0,23}")?id:null;
    }
    synchronized void onPublisherAnnotatedTrackId(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if(request==null || !NativeGrantContract.isExactTrackId(request.publisherTrackId)
                || request.mediaSession==null || request.mediaSession.get()==null)return;
        for(int i=pendingPublisherFileInfoRequests.size()-1;i>=0;i--) {
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request previous=
                pendingPublisherFileInfoRequests.get(i).get();
            if(previous==null)pendingPublisherFileInfoRequests.remove(i);
            else if(previous==request)return;
        }
        if(pendingPublisherFileInfoRequests.size()>=32)
            pendingPublisherFileInfoRequests.remove(0);
        pendingPublisherFileInfoRequests.add(new WeakReference<>(request));
    }

    synchronized void onPublisherAnnotatedTrackId(Object raw) {
        // Metadata-only issuer argument witness. Never persist the actual ID,
        // titles, request parameters, selected objects or network URLs.
        if(raw==null) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_NULL);
            return;
        }
        String id=numericOriginalId(raw);
        if(id==null) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_NONNUMERIC);
            return;
        }
        final boolean allowed=NativeTrackIdBetaPolicy.allows(id);
        if(allowed)
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_TARGET_ALLOWLISTED);
        else if("38436680".equals(id)) // known *other* Ramil' edition, NOT allowed
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_KNOWN_OTHER_VERSION);
        else
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_OTHER_NUMERIC);
        Object track=currentScope(activeTrackScopes);
        if(track==null) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_SCOPE_ABSENT);
            // Even the non-allowlisted ID may be the real publisher key for
            // the currently played edition. Do not lose that original proof
            // merely because our owner-trial registry has an older ID.
            noteUnscopedPublisherId(id);
            // A Retrofit callback can arrive AFTER the original setter and
            // even after first open. Reconcile this exact late publisher key
            // against the current successful source, not a global prefetch.
            reconcileLateIssuerForSelectedSource(id);
            if(allowed) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.ISSUER_TRACK_SCOPE_MISSING);
                // Trial prefetch is intentionally still allowlist-only.
                AuthenticatedPublisherTrackPrefetch prefetch=ownerTrackPrefetch;
                if(prefetch!=null)prefetch.warm(id);
            }
            return;
        }
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.ISSUER_VALUE_SCOPE_PRESENT);
        Object album=findTrackAlbum(track);
        if(NativeTrackIdBetaPolicy.allows(id)) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.ISSUER_TRACKID);
            BetaTrackIdLink known=null;
            for(int i=betaTrackIds.size()-1;i>=0;i--) {
                BetaTrackIdLink previous=betaTrackIds.get(i);
                if(previous.track.get()==null)betaTrackIds.remove(i);
                else if(previous.track.get()==track) {
                    if(known!=null) {known.conflict=true;previous.conflict=true;}
                    else known=previous;
                }
            }
            if(known==null) {
                if(betaTrackIds.size()>=32)betaTrackIds.remove(0);
                betaTrackIds.add(new BetaTrackIdLink(track,id));
            } else if(!id.equals(known.signedId)) known.conflict=true;
            else if(!known.conflict && known.origin!=NativeSourceBatchTrace.IdOrigin.ISSUER_SCOPED)
                known.origin=NativeSourceBatchTrace.IdOrigin.MIXED;
            AuthenticatedPublisherTrackPrefetch prefetch=ownerTrackPrefetch;
            if(prefetch!=null)prefetch.warm(id);
        }
        // Existing strict triple remains untouched by the beta-only ledger.
        if(album==null)return;
        PublisherTrackIdLink match=null;
        for(int i=publisherTrackIds.size()-1;i>=0;i--) {
            PublisherTrackIdLink link=publisherTrackIds.get(i);
            if(link.track.get()==null || link.album.get()==null)
                publisherTrackIds.remove(i);
            else if(link.track.get()==track) {
                if(match!=null) {
                    match.conflict=true;
                    link.conflict=true;
                    return;
                }
                match=link;
            }
        }
        if(match!=null) {
            if(match.album.get()!=album || !id.equals(match.id))
                match.conflict=true;
            return;
        }
        if(publisherTrackIds.size()>=32)publisherTrackIds.remove(0);
        PublisherTrackIdLink link=new PublisherTrackIdLink();
        link.track=new WeakReference<>(track);
        link.album=new WeakReference<>(album);
        link.id=id;
        publisherTrackIds.add(link);
        AuthenticatedPublisherTrackPrefetch prefetch=ownerTrackPrefetch;
        if(prefetch!=null)prefetch.warm(id);
    }
    /** Exact creator Track+Album + signed tCa(String) key + API trackId. */
    synchronized String exactPublisherTrackIdForCreator(
            Object wrapper,Object originalTrack,Object originalAlbum) {
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator==null || creator[0]!=originalTrack
                || creator[1]!=originalAlbum)return null;
        WrapperBirth birthMatch=null;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.wrapper.get()!=wrapper)continue;
            if(birthMatch!=null)return null;
            birthMatch=birth;
        }
        if(birthMatch==null || birthMatch.originalConstructorKey==null)
            return null;
        PublisherTrackIdLink matchingId=null;
        for(PublisherTrackIdLink link:publisherTrackIds) {
            if(link.track.get()!=originalTrack)continue;
            if(matchingId!=null)return null;
            matchingId=link;
        }
        return matchingId!=null && !matchingId.conflict
            && matchingId.album.get()==originalAlbum
            && birthMatch.originalConstructorKey.equals(matchingId.id)
            ?matchingId.id:null;
    }
    /**
     * Owner-approved trackId-only route: exact original tCa birth with
     * original concrete Track reference + its ORIGINAL numeric constructor
     * key equal to the real issuer @Query("trackId") in Gp0(Track) scope.
     * Return the *wrapper itself* as explicit beta scope token in the
     * pair's second slot, NEVER pretend that it is the original Album.
     */
    synchronized Object[] exactBetaCreatorWithoutAlbum(Object wrapper) {
        if(wrapper==null)return null;
        WrapperBirth birth=null;
        for(WrapperBirth item:wrapperBirths) {
            if(item.wrapper.get()!=wrapper)continue;
            if(birth!=null)return null;
            birth=item;
        }
        if(birth==null || birth.creatorTrack==null
                || (birth.scopeAtBirth!=12 && birth.scopeAtBirth!=13)
                || !NativeTrackIdBetaPolicy.allows(birth.originalConstructorKey))
            return null;
        Object track=birth.creatorTrack.get();
        if(track==null)return null;
        BetaTrackIdLink match=null;
        for(BetaTrackIdLink item:betaTrackIds) {
            if(item.track.get()!=track)continue;
            if(match!=null)return null;
            match=item;
        }
        if(match==null) {
            // Cached original audio can skip the Retrofit FileInfo call.
            // The unchanged publisher tCa(String) constructor is an alternate
            // source of the SAME allowlisted track key, but ONLY for its exact
            // creator-owned Track, subsequently seen in original Flow.
            if((birth.scopeAtBirth==12 && !birth.laterFlowEmitted)
                    || !wasNativeTrackFlowItem(track))return null;
            boolean hadIssuer=issuerTicketMatchesCreator(birth);
            if(!hadIssuer && hasObservedPublisherTicket(birth.originalConstructorKey))
                return null; // stale ticket, never weaken its window
            match=new BetaTrackIdLink(track,birth.originalConstructorKey);
            match.origin=hadIssuer?NativeSourceBatchTrace.IdOrigin.ISSUER_ASYNC:
                NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY;
            if(betaTrackIds.size()>=32)betaTrackIds.remove(0);
            betaTrackIds.add(match);
            NativeTrackIdBetaPolicy.mark(hadIssuer
                ?NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_CREATOR_BOUND
                :NativeTrackIdBetaPolicy.Step.ORIGINAL_CREATOR_KEY_CONFIRMED);
            if(hadIssuer)NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_TRACKID);
        }
        if(match.conflict
                || !birth.originalConstructorKey.equals(match.signedId))return null;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.EXACT_BETA_CREATOR);
        return new Object[]{track,wrapper};
    }
    synchronized Object[] exactCreatorTrackAlbumOrBetaBeforeSourceSet(Object wrapper) {
        Object[] original=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        return original!=null?original:exactBetaCreatorWithoutAlbum(wrapper);
    }

    /**
     * Bounded pre-prepare wait is justified only for this exact album-present
     * tCa creator birth whose allowlisted Track has not yet emitted its same
     * original Flow item. Stale unscoped issuer tickets never extend the wait.
     */
    synchronized boolean mayResolvePublisherTrackIdAfterFlow(
            Object wrapper,Object track,Object album) {
        if(wrapper==null || track==null || album==null)return false;
        WrapperBirth birth=null;
        for(WrapperBirth item:wrapperBirths) {
            if(item.wrapper.get()!=wrapper)continue;
            if(birth!=null)return false;
            birth=item;
        }
        if(birth==null || birth.scopeAtBirth!=12 || birth.laterFlowEmitted
                || birth.creatorTrack==null || birth.creatorTrack.get()!=track
                || !NativeTrackIdBetaPolicy.allows(birth.originalConstructorKey))
            return false;
        Object albumAtBirth=birth.albumAtBirth==null?null:birth.albumAtBirth.get();
        if(albumAtBirth!=album || findTrackAlbum(track)!=album)return false;
        return !hasObservedPublisherTicket(birth.originalConstructorKey)
            || issuerTicketMatchesCreator(birth);
    }

    // Late unscoped FileInfo @Query may arrive after the only creator and
    // first-open callbacks. Those callbacks cannot be expected to run again.
    // Reconcile on this existing API event, requiring original creator/Flow,
    // real Album Java identity, exact current setter and original player source.
    // This ONLY upgrades privacy-safe read-only evidence; never owner grant.
    private boolean reconcileLateIssuerForSelectedSource(String issuerId) {
        if(sourceBatchTrace==null || issuerId==null)return false;
        boolean joined=false;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.conflicted || !issuerId.equals(birth.originalConstructorKey)
                    || !issuerTicketMatchesCreator(birth))continue;
            Object wrapper=birth.wrapper.get();
            Object track=birth.creatorTrack==null?null:birth.creatorTrack.get();
            Object album=birth.albumAtBirth==null?null:birth.albumAtBirth.get();
            if(wrapper==null || track==null || album==null)continue;
            Object[] exact=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
            if(exact==null || exact[0]!=track || exact[1]!=album)continue;
            NativeTrackSourceLink link=findByWrapper(wrapper);
            if(link==null || link.playerSourceConflicted || link.wrapper==null
                    || link.wrapper.get()!=wrapper || link.track==null
                    || link.track.get()!=track || link.albumInstance==null
                    || link.albumInstance.get()!=album || link.playerSource==null)
                continue;
            Object source=link.playerSource.get();
            if(source==null || !sourceBatchTrace.hasCurrentOriginalSetterForIndependentAlbum(
                    wrapper,track,album,source))continue;
            if(noteExactIssuerTicketAtSelectedSource(wrapper,track,album,issuerId)) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_CREATOR_BOUND);
                joined=true;
            }
        }
        return joined;
    }

    /**
     * A genuine 2xx FileInfo response matched to its own issuer invocation
     * only rechecks existing original creator/selected-source identity.
     * It does not mint a new ticket or authorize alternate audio.
     */
    /**
     * Owner-accepted MAINLINE-1 source/creator reconciliation at a genuine
     * eligible original FileInfo response. Read-only evidence: this does NOT
     * mint a signed grant, authorize alternate audio or claim UI identity.
     * Keep it independent of the newer strict MediaItem/status join.
     */
    synchronized boolean onAcceptedOriginalFileInfoResponseForAudio(String issuerId) {
        return NativeGrantContract.isExactTrackId(issuerId)
            && reconcileLateIssuerForSelectedSource(issuerId);
    }

    synchronized String classifyConfirmedFileInfoCurrentSourceId(String issuerId) {
        return sourceBatchTrace==null?"CURRENT_SOURCE_ID_UNAVAILABLE":
            sourceBatchTrace.classifyCurrentSourceIssuerRelation(issuerId);
    }

    private boolean hasExactPendingFileInfoRequest(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        for(int i=pendingPublisherFileInfoRequests.size()-1;i>=0;i--) {
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request candidate=
                pendingPublisherFileInfoRequests.get(i).get();
            if(candidate==null)pendingPublisherFileInfoRequests.remove(i);
            else if(candidate==request)return true;
        }
        return false;
    }

    private NativeTrackSourceLink uniqueTrackSourceLinkForWrapper(Object wrapper) {
        if(wrapper==null)return null;
        NativeTrackSourceLink found=null;
        for(NativeTrackSourceLink candidate:nativeTrackSourceLinks) {
            if(candidate.wrapper==null || candidate.wrapper.get()!=wrapper)continue;
            if(found!=null)return null;
            found=candidate;
        }
        return found;
    }

    private NativeTrackSourceLink uniqueTrackSourceLinkForSource(Object source) {
        if(source==null)return null;
        NativeTrackSourceLink found=null;
        for(NativeTrackSourceLink candidate:nativeTrackSourceLinks) {
            if(candidate.playerSource==null || candidate.playerSource.get()!=source)continue;
            if(found!=null)return null;
            found=candidate;
        }
        return found;
    }

    /**
     * Exact creator Track/Album -> original source -> MediaItem identity for
     * the currently selected source. No ID or title matching is used.
     */
    synchronized Object[] exactCurrentSourceIdentity(
            Object source,Object expectedMediaItem) {
        if(source==null||expectedMediaItem==null)return null;
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted||link.wrapper==null
                ||link.track==null||link.albumInstance==null)return null;
        Object wrapper=link.wrapper.get();
        Object track=link.track.get();
        Object album=link.albumInstance.get();
        if(wrapper==null||track==null||album==null)return null;
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator==null||creator.length<2||creator[0]!=track||creator[1]!=album)
            return null;
        if(sourceBatchTrace==null
                ||!sourceBatchTrace.hasCurrentOriginalSetterForIndependentAlbum(
                    wrapper,track,album,source))return null;
        OriginalMediaSourceItemLink itemLink=
            uniqueOriginalMediaSourceItemLink(wrapper,source);
        Object item=itemLink==null||itemLink.item==null?null:itemLink.item.get();
        if(itemLink==null||itemLink.conflicted||itemLink.wrapper==null
                ||itemLink.wrapper.get()!=wrapper||itemLink.source==null
                ||itemLink.source.get()!=source||item!=expectedMediaItem)return null;
        return new Object[]{track,wrapper,album,source,item};
    }

    /**
     * A1-511 read-only ID-B inspection for the exact Source supplied by the
     * existing current-Period/SLOT_B renderer callback. Resolve the unique
     * TrackSourceLink, exact tCa creator birth and the successful setter frame
     * for THIS Source, not the most recently created setter. The creator key
     * and source-frame ID must agree. This method has no admission or audio
     * side effects and does not require or inspect a MediaItem.
     */
    static final class CurrentPeriodSourceTrackId {
        String status="UNRESOLVED";
        String candidateId,creatorKey,setterId,setterAlbumKind,idOrigin;
        String setterFrameStatus="NOT_OBSERVED";
        Object track,wrapper,album,source;
        long setterEpoch=-1L;
        int creatorScope=-1;
    }


    static final class A1513IdBMediaItemIdentity {
        final String status,issuerEvidenceStatus,producerFrameStatus,factoryChainStatus;
        final Object period,source,track,wrapper,album,selectedMediaItem,parentItem,originalChild;
        final Object descriptor,childFactory,outerFactory,nestedFactory,dataSource;
        final long setterEpoch,creatorBornElapsedMs;
        final String issuerId,setterId,setterIdSource,sourceSetterFrameStatus;
        final boolean issuerEvidenceExact,producerFrameExact;
        A1513IdBMediaItemIdentity(String status,Object period,Object source,Object track,Object wrapper,Object album,
                Object selectedMediaItem,Object parentItem,Object originalChild,Object descriptor,Object childFactory,
                Object outerFactory,Object nestedFactory,Object dataSource,long setterEpoch,long creatorBornElapsedMs,
                String issuerId,String setterId,String setterIdSource,String sourceSetterFrameStatus,
                boolean issuerEvidenceExact,boolean producerFrameExact,String issuerEvidenceStatus,
                String producerFrameStatus,String factoryChainStatus) {
            this.status=status;this.period=period;this.source=source;this.track=track;this.wrapper=wrapper;this.album=album;
            this.selectedMediaItem=selectedMediaItem;this.parentItem=parentItem;this.originalChild=originalChild;
            this.descriptor=descriptor;this.childFactory=childFactory;this.outerFactory=outerFactory;
            this.nestedFactory=nestedFactory;this.dataSource=dataSource;this.setterEpoch=setterEpoch;
            this.creatorBornElapsedMs=creatorBornElapsedMs;this.issuerId=issuerId;this.setterId=setterId;this.setterIdSource=setterIdSource;
            this.sourceSetterFrameStatus=sourceSetterFrameStatus;this.issuerEvidenceExact=issuerEvidenceExact;
            this.producerFrameExact=producerFrameExact;this.issuerEvidenceStatus=issuerEvidenceStatus;
            this.producerFrameStatus=producerFrameStatus;this.factoryChainStatus=factoryChainStatus;
        }
    }

    /**
     * A1-558: validate the exact A1-513 resolution from the same renderer read.
     * The selected MediaItem is the derived child; it is not required to be
     * the separate original parent MediaItem linked directly to the Source.
     * The resolution itself must retain every exact reference and issuer gate.
     */
    static boolean isExactA1513IdBResolutionForCurrentPeriod(
            A1513IdBMediaItemIdentity resolution,Object period,Object source,
            CurrentPeriodSourceTrackId identity,Object selectedMediaItem) {
        if(resolution==null||identity==null||period==null||source==null
                ||selectedMediaItem==null||identity.source!=source
                ||identity.track==null||identity.wrapper==null||identity.album==null
                ||identity.setterEpoch<0L
                ||!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)
                    ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status))
                ||!isExactNumericTrackId(identity.creatorKey)
                ||(identity.candidateId!=null&&!identity.creatorKey.equals(identity.candidateId))
                ||(identity.setterId!=null&&!identity.creatorKey.equals(identity.setterId)))
            return false;
        boolean exactFileInfo="EXACT".equals(resolution.status)
            &&resolution.issuerEvidenceExact
            &&A1513IdBReadOnlyWitness.isExactSameTrackIssuerEvidence(
                resolution.issuerEvidenceStatus);
        boolean exactSignedSourceWithoutFileInfo="EXACT_SOURCE_TRACK_ONLY".equals(resolution.status)
            &&!resolution.issuerEvidenceExact
            &&resolution.issuerId==null
            &&resolution.issuerEvidenceStatus!=null
            &&resolution.issuerEvidenceStatus.startsWith("NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT;")
            &&("ORIGINAL_SOURCE_SETTER_ID".equals(resolution.setterIdSource)
                ||"SIGNED_ORIGINAL_TRACK_ID_EXACT_SOURCE_GENERATION".equals(resolution.setterIdSource))
            &&A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(
                identity.track,identity.album).matches(identity.creatorKey,resolution.setterId);
        return (exactFileInfo||exactSignedSourceWithoutFileInfo)
            &&resolution.period==period
            &&resolution.source==source
            &&resolution.track==identity.track
            &&resolution.wrapper==identity.wrapper
            &&resolution.album==identity.album
            &&resolution.selectedMediaItem==selectedMediaItem
            &&resolution.setterEpoch==identity.setterEpoch
            &&resolution.parentItem!=null
            &&resolution.originalChild!=null
            &&resolution.descriptor!=null
            &&resolution.dataSource!=null
            &&resolution.creatorBornElapsedMs>=0L
            &&(exactFileInfo?isExactNumericTrackId(resolution.issuerId):resolution.issuerId==null)
            &&isExactNumericTrackId(resolution.setterId)
            &&identity.creatorKey.equals(resolution.setterId)
            &&("EXACT_SOURCE_SETTER".equals(resolution.sourceSetterFrameStatus)
                ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(resolution.sourceSetterFrameStatus))
            &&(exactFileInfo||exactSignedSourceWithoutFileInfo);
    }


    /**
     * A1-562 independent ID-B evidence for the *actually read* current Source.
     * This is not a MediaItem/FileInfo resolution and never enters ID-A.
     */
    static final class A1562SourceReadProof {
        final String status,id,signedStatus;
        final Object source,wrapper,track,album,dataSource;
        final long epoch;
        A1562SourceReadProof(String status,String id,String signedStatus,
                Object source,Object wrapper,Object track,Object album,Object dataSource,long epoch) {
            this.status=status;this.id=id;this.signedStatus=signedStatus;
            this.source=source;this.wrapper=wrapper;this.track=track;
            this.album=album;this.dataSource=dataSource;this.epoch=epoch;
        }
    }

    private static A1562SourceReadProof a1562Rejected(String reason) {
        return new A1562SourceReadProof(reason,null,"NOT_CONFIRMED",
            null,null,null,null,null,-1L);
    }

    synchronized A1562SourceReadProof inspectA1562SignedCurrentSourceRead(
            Object source,Object wrapper,Object track,Object album,Object justReadDataSource,
            long ownerEpoch,String ownerSetterId) {
        if(source==null||wrapper==null||track==null||album==null
                ||justReadDataSource==null||ownerEpoch<0L)
            return a1562Rejected("SOURCE_READ_INPUT_INCOMPLETE");
        CurrentPeriodSourceTrackId current=inspectCurrentPeriodSourceTrackId(source);
        if(current==null||!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(current.status)
                ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(current.status)))
            return a1562Rejected("SOURCE_CREATOR_OR_SETTER_UNPROVEN");
        if(current.source!=source||current.wrapper!=wrapper||current.track!=track
                ||current.album!=album||current.setterEpoch!=ownerEpoch)
            return a1562Rejected("SOURCE_OWNER_REFERENCE_OR_EPOCH_MISMATCH");
        String id=current.creatorKey;
        if(!isExactNumericTrackId(id)||current.candidateId!=null&&!id.equals(current.candidateId)
                ||current.setterId!=null&&!id.equals(current.setterId)
                ||ownerSetterId!=null&&!id.equals(ownerSetterId))
            return a1562Rejected("SOURCE_TRACK_ID_CONFLICT");
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted||!link.factorySourceIdentityBound
                ||link.wrapper==null||link.wrapper.get()!=wrapper
                ||link.track==null||link.track.get()!=track
                ||link.albumInstance==null||link.albumInstance.get()!=album
                ||link.playerSource==null||link.playerSource.get()!=source
                ||link.sourceInstance==null||link.sourceInstance.get()!=justReadDataSource
                ||link.descriptor==null||link.descriptor.get()==null
                ||link.factoryResult==null||link.factoryResult.get()==null)
            return a1562Rejected("SOURCE_DESCRIPTOR_AND_DATASOURCE_NOT_EXACT");
        if(linkedSourceInstanceForCreatorOrBeta(wrapper,source)!=justReadDataSource)
            return a1562Rejected("COMMITTED_CURRENT_DATASOURCE_NOT_EXACT");
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        if(birth==null||birth.conflicted||!birth.creatorOwnerAtBirth
                ||(birth.scopeAtBirth!=12&&birth.scopeAtBirth!=14)
                ||(birth.scopeAtBirth==12&&!birth.laterFlowEmitted)
                ||birth.creatorTrack==null||birth.creatorTrack.get()!=track
                ||birth.observedTrack==null||birth.observedTrack.get()!=track
                ||birth.albumAtBirth==null||birth.albumAtBirth.get()!=album
                ||!id.equals(birth.originalConstructorKey)||!wasNativeTrackFlowItem(track))
            return a1562Rejected("SOURCE_CREATOR_BIRTH_NOT_EXACT");
        Object[] originalPair=exactOriginalTrackAlbumForWrapper(wrapper);
        if(originalPair==null||originalPair.length<2
                ||originalPair[0]!=track||originalPair[1]!=album)
            return a1562Rejected("SIGNED_TRACK_ALBUM_GRAPH_NOT_EXACT");
        if(sourceBatchTrace==null
                ||!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(
                    ownerEpoch,wrapper,track,album,source))
            return a1562Rejected("SOURCE_SETTER_GENERATION_NOT_EXACT");
        NativeSourceBatchTrace.SourceSetterIdentity setter=
            sourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(wrapper,track,album,source);
        if(setter==null||setter.epoch!=ownerEpoch
                ||!("EXACT_SOURCE_SETTER".equals(setter.status)
                    ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(setter.status))
                ||setter.publisherTrackId!=null&&!id.equals(setter.publisherTrackId))
            return a1562Rejected("SOURCE_SETTER_FRAME_ID_OR_EPOCH_CONFLICT");
        // A separate FileInfo API key may differ from public Track ID; reject
        // only an exact same-Track issuer contradiction, never a global candidate.
        if(a1513IdbReadOnlyWitness.hasExactTrackIssuerConflict(track))
            return a1562Rejected("EXACT_TRACK_FILEINFO_EVIDENCE_CONFLICT");
        String boundIssuer=a1513IdbReadOnlyWitness.exactIssuerIdForTrack(track);
        if(boundIssuer!=null) {
            String originalFileField=PrivateFileInfoTrackIdSourceTarget.targetAvailable()
                ?PrivateFileInfoTrackIdSourceTarget.readTrackId(track):null;
            if(!isExactNumericTrackId(originalFileField)
                    ||!boundIssuer.equals(originalFileField))
                return a1562Rejected("EXACT_TRACK_FILEINFO_FIELD_CONFLICT");
        }
        A1530IdBSessionAudit.SignedOriginalTrackMetadata original=
            A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(track,album);
        if(!original.matches(id,id))
            return a1562Rejected("INDEPENDENT_SIGNED_ORIGINAL_TRACK_ID_NOT_CONFIRMED");
        return new A1562SourceReadProof("EXACT_SIGNED_CURRENT_SOURCE_READ",
            id,original.status,source,wrapper,track,album,justReadDataSource,ownerEpoch);
    }

    /** A scope-12 creator birth waits for the same Track's later original Flow emission. */
    static String a1562PendingCreatorFlowGate(boolean birthIdentityExact,int scopeAtBirth,
            boolean laterFlowEmitted,boolean trackFlowObserved) {
        if(!birthIdentityExact||(scopeAtBirth!=12&&scopeAtBirth!=14))
            return "PENDING_SOURCE_CREATOR_BIRTH_NOT_EXACT";
        if(scopeAtBirth==12&&!laterFlowEmitted)
            return "PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED";
        if(!trackFlowObserved)
            return "PENDING_SOURCE_CREATOR_FLOW_NOT_EXACT";
        return "EXACT";
    }

    /** Only these proof states are transient; identity and owner conflicts remain terminal. */
    static boolean isA1562PendingProofWaitStatus(String status) {
        return status!=null&&(status.startsWith("PENDING_SIGNED_TRACK_ID_NOT_READY")
            ||status.startsWith("PENDING_SIGNED_TRACK_METADATA_NOT_READY")
            ||"PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED".equals(status));
    }

    /**
     * A1-562 pending retry: re-read only the original signed Track object retained
     * by the first positive Source read. A TCA constructor key is optional here;
     * if present, it is a consistency check, never the ID source.
     */
    synchronized A1562SourceReadProof inspectA1562SignedPendingSourceRead(
            Object source,Object wrapper,Object track,Object album,Object pendingDataSource,
            long ownerEpoch,String ownerSetterId) {
        if(source==null||wrapper==null||track==null||album==null
                ||pendingDataSource==null||ownerEpoch<0L)
            return a1562Rejected("PENDING_SOURCE_READ_INPUT_INCOMPLETE");
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted||!link.factorySourceIdentityBound
                ||link.wrapper==null||link.wrapper.get()!=wrapper
                ||link.track==null||link.track.get()!=track
                ||link.albumInstance==null||link.albumInstance.get()!=album
                ||link.playerSource==null||link.playerSource.get()!=source
                ||link.sourceInstance==null||link.sourceInstance.get()!=pendingDataSource
                ||link.descriptor==null||link.descriptor.get()==null
                ||link.factoryResult==null||link.factoryResult.get()==null)
            return a1562Rejected("PENDING_SOURCE_LINK_OR_DATASOURCE_NOT_EXACT");
        if(linkedSourceInstanceForCreatorOrBeta(wrapper,source)!=pendingDataSource)
            return a1562Rejected("PENDING_DATASOURCE_MISMATCH");
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        boolean birthIdentityExact=birth!=null&&!birth.conflicted
            &&birth.creatorOwnerAtBirth
            &&(birth.scopeAtBirth==12||birth.scopeAtBirth==14)
            &&birth.creatorTrack!=null&&birth.creatorTrack.get()==track
            &&birth.observedTrack!=null&&birth.observedTrack.get()==track
            &&birth.albumAtBirth!=null&&birth.albumAtBirth.get()==album;
        boolean trackFlowObserved=birthIdentityExact&&wasNativeTrackFlowItem(track);
        String creatorFlowStatus=a1562PendingCreatorFlowGate(
            birthIdentityExact,birth==null?-1:birth.scopeAtBirth,
            birth!=null&&birth.laterFlowEmitted,trackFlowObserved);
        if("PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED".equals(creatorFlowStatus))
            return new A1562SourceReadProof(creatorFlowStatus,null,
                "SAME_CREATOR_TRACK_FLOW_NOT_YET_EMITTED",
                source,wrapper,track,album,pendingDataSource,ownerEpoch);
        if(!"EXACT".equals(creatorFlowStatus))
            return a1562Rejected(creatorFlowStatus);
        Object[] originalPair=exactOriginalTrackAlbumForWrapper(wrapper);
        if(originalPair==null||originalPair.length<2
                ||originalPair[0]!=track||originalPair[1]!=album)
            return a1562Rejected("PENDING_SIGNED_TRACK_ALBUM_GRAPH_NOT_EXACT");
        if(sourceBatchTrace==null
                ||!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(
                    ownerEpoch,wrapper,track,album,source))
            return a1562Rejected("PENDING_SOURCE_SETTER_GENERATION_NOT_EXACT");
        NativeSourceBatchTrace.SourceSetterIdentity setter=
            sourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(wrapper,track,album,source);
        if(setter==null||setter.epoch!=ownerEpoch
                ||!("EXACT_SOURCE_SETTER".equals(setter.status)
                    ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(setter.status)))
            return a1562Rejected("PENDING_SOURCE_SETTER_FRAME_OR_EPOCH_CONFLICT");
        if(a1513IdbReadOnlyWitness.hasExactTrackIssuerConflict(track))
            return a1562Rejected("PENDING_EXACT_TRACK_FILEINFO_EVIDENCE_CONFLICT");
        String boundIssuer=a1513IdbReadOnlyWitness.exactIssuerIdForTrack(track);
        if(boundIssuer!=null) {
            String originalFileField=PrivateFileInfoTrackIdSourceTarget.targetAvailable()
                ?PrivateFileInfoTrackIdSourceTarget.readTrackId(track):null;
            if(!isExactNumericTrackId(originalFileField)
                    ||!boundIssuer.equals(originalFileField))
                return a1562Rejected("PENDING_EXACT_TRACK_FILEINFO_FIELD_CONFLICT");
        }
        A1530IdBSessionAudit.SignedOriginalTrackMetadata original=
            A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(track,album);
        if(original==null)
            return new A1562SourceReadProof("PENDING_SIGNED_TRACK_METADATA_NOT_READY",
                null,"SIGNED_ORIGINAL_TRACK_METADATA_UNAVAILABLE",
                source,wrapper,track,album,pendingDataSource,ownerEpoch);
        if("ORIGINAL_TRACK_ALBUM_INSTANCE_MISMATCH".equals(original.status))
            return a1562Rejected("PENDING_SIGNED_TRACK_ALBUM_INSTANCE_MISMATCH");
        if(original.id==null||original.id.trim().isEmpty())
            return new A1562SourceReadProof("PENDING_SIGNED_TRACK_ID_NOT_READY",
                null,original.status,source,wrapper,track,album,pendingDataSource,ownerEpoch);
        if(!isExactNumericTrackId(original.id))
            return a1562Rejected("PENDING_SIGNED_TRACK_ID_INVALID");
        String id=original.id;
        if(ownerSetterId!=null&&!id.equals(ownerSetterId))
            return a1562Rejected("PENDING_SIGNED_TRACK_OWNER_SETTER_ID_CONFLICT");
        if(setter.publisherTrackId!=null&&!id.equals(setter.publisherTrackId))
            return a1562Rejected("PENDING_SIGNED_TRACK_SOURCE_SETTER_ID_CONFLICT");
        if(birth.originalConstructorKey!=null&&!id.equals(birth.originalConstructorKey))
            return a1562Rejected("PENDING_SIGNED_TRACK_CREATOR_KEY_CONFLICT");
        if(!"SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE".equals(original.status))
            return new A1562SourceReadProof("PENDING_SIGNED_TRACK_METADATA_NOT_READY",
                null,original.status,source,wrapper,track,album,pendingDataSource,ownerEpoch);
        return new A1562SourceReadProof("EXACT_SIGNED_CURRENT_SOURCE_READ",
            id,original.status,source,wrapper,track,album,pendingDataSource,ownerEpoch);
    }

    synchronized CurrentPeriodSourceTrackId inspectCurrentPeriodSourceTrackId(
            Object source) {
        CurrentPeriodSourceTrackId result=new CurrentPeriodSourceTrackId();
        result.source=source;
        if(source==null) {
            result.status="CURRENT_SOURCE_NULL";
            return result;
        }
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null) {
            result.status="SOURCE_LINK_MISSING_OR_AMBIGUOUS";
            return result;
        }
        if(link.playerSourceConflicted) {
            result.status="SOURCE_LINK_CONFLICT";
            return result;
        }
        if(link.wrapper==null || link.track==null) {
            result.status="SOURCE_LINK_WEAK_REFERENCE_MISSING";
            return result;
        }
        Object wrapper=link.wrapper.get();
        Object track=link.track.get();
        Object linkedAlbum=link.albumInstance==null?null:link.albumInstance.get();
        result.wrapper=wrapper;
        result.track=track;
        result.album=linkedAlbum;
        if(wrapper==null || track==null) {
            result.status="SOURCE_LINK_WEAK_REFERENCE_LOST";
            return result;
        }
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        if(birth==null) {
            result.status="CREATOR_BIRTH_MISSING_OR_AMBIGUOUS";
            return result;
        }
        result.creatorScope=birth.scopeAtBirth;
        if(!birth.creatorOwnerAtBirth) {
            result.status="NOT_EXACT_CREATOR_OWNER";
            return result;
        }
        if(birth.scopeAtBirth!=12 && birth.scopeAtBirth!=13
                && birth.scopeAtBirth!=14) {
            result.status="CREATOR_BIRTH_SCOPE_UNSUPPORTED";
            return result;
        }
        Object creatorTrack=birth.creatorTrack==null?null:birth.creatorTrack.get();
        Object observedTrack=birth.observedTrack==null?null:birth.observedTrack.get();
        if(creatorTrack==null || observedTrack==null) {
            result.status="CREATOR_TRACK_WEAK_REFERENCE_LOST";
            return result;
        }
        if(creatorTrack!=track || observedTrack!=track) {
            result.status="CREATOR_TRACK_REFERENCE_MISMATCH";
            return result;
        }
        if(!wasNativeTrackFlowItem(track)) {
            result.status="TRACK_FLOW_NOT_OBSERVED";
            return result;
        }
        if(birth.scopeAtBirth==12 && !birth.laterFlowEmitted) {
            result.status="CREATOR_FLOW_AFTER_BIRTH_NOT_OBSERVED";
            return result;
        }
        Object birthAlbum=birth.albumAtBirth==null?null:birth.albumAtBirth.get();
        if(birth.albumAtBirth!=null && birthAlbum==null) {
            result.status="CREATOR_ALBUM_WEAK_REFERENCE_LOST";
            return result;
        }
        if(birthAlbum!=null && linkedAlbum!=null && birthAlbum!=linkedAlbum) {
            result.status="CREATOR_SOURCE_ALBUM_REFERENCE_MISMATCH";
            return result;
        }
        Object independentAlbum=linkedAlbum!=null?linkedAlbum:birthAlbum;
        if((birth.scopeAtBirth==12 || birth.scopeAtBirth==14)
                && independentAlbum==null) {
            result.status="CREATOR_ALBUM_UNAVAILABLE";
            return result;
        }
        result.album=independentAlbum;
        result.creatorKey=birth.originalConstructorKey;
        result.idOrigin=birth.candidateOrigin==null
            ?"UNKNOWN":birth.candidateOrigin.name();
        if(!NativeGrantContract.isExactTrackId(result.creatorKey)) {
            result.status="CREATOR_KEY_NOT_PUBLIC_TRACK_ID";
            return result;
        }
        NativeSourceBatchTrace trace=sourceBatchTrace;
        if(trace==null) {
            result.status="SOURCE_SETTER_TRACE_UNAVAILABLE";
            return result;
        }
        NativeSourceBatchTrace.SourceSetterIdentity setter=
            trace.inspectSuccessfulSetterForSourceReadOnly(
                wrapper,track,independentAlbum,source);
        result.setterEpoch=setter.epoch;
        result.setterId=setter.publisherTrackId;
        result.setterFrameStatus=setter.status;
        result.setterAlbumKind=setter.albumKind;
        if(!"EXACT_SOURCE_SETTER".equals(setter.status)) {
            result.status=setter.status;
            return result;
        }
        if(!result.creatorKey.equals(setter.publisherTrackId)) {
            result.status="CREATOR_KEY_SETTER_ID_MISMATCH";
            return result;
        }
        result.candidateId=result.creatorKey;
        result.status="EXACT_CURRENT_PERIOD_CREATOR_ID";
        return result;
    }


    synchronized String recordA1513IdBIssuerEvidence(Object rawId) {
        if (!(rawId instanceof String)) return "ISSUER_API_ARGUMENT_NOT_STRING";
        String id=(String)rawId;
        long at=issuerClock.getAsLong();
        if(!isExactNumericTrackId(id)) return a1513IdbReadOnlyWitness.recordIssuerEvidence(id,at);
        int matchingCreatorBirths=0;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth!=null&&!birth.conflicted&&birth.creatorOwnerAtBirth
                    &&(birth.scopeAtBirth==12||birth.scopeAtBirth==14)
                    &&id.equals(birth.originalConstructorKey)) matchingCreatorBirths++;
        }
        String stored=a1513IdbReadOnlyWitness.recordIssuerEvidence(id,at);
        return stored+";TCA_CREATOR_BIRTH_MATCHES="+matchingCreatorBirths
                +";TRACK_BINDING=DEFERRED_TO_EXACT_SIGNED_TRACK_FIELD";
    }

    synchronized String bindA1513IdBIssuerEvidenceForExactTrackField(Object exactTrack) {
        if(exactTrack==null)return "ISSUER_TRACK_FIELD_SOURCE_TRACK_UNAVAILABLE";
        if(!PrivateFileInfoTrackIdSourceTarget.targetAvailable())
            return "ISSUER_TRACK_FIELD_TARGET_UNAVAILABLE";
        String id=PrivateFileInfoTrackIdSourceTarget.readTrackId(exactTrack);
        if(!isExactNumericTrackId(id))return "ISSUER_TRACK_FIELD_VALUE_UNAVAILABLE";
        return a1513IdbReadOnlyWitness.bindUnscopedIssuerEvidenceForVerifiedTrackField(
                id,issuerClock.getAsLong(),exactTrack);
    }
    synchronized String recordA1513IdBProducerFrame(Object mediaItem,long ownerEpoch,long callSequence) {
        return a1513IdbReadOnlyWitness.recordProducerItem(mediaItem,ownerEpoch,callSequence);
    }
    synchronized String recordA1513IdBPreparedPeriod(Object period,Object source,Object track,Object album,
            Object dataSource,long generation) {
        if(period==null||source==null||track==null||album==null||dataSource==null||generation<0L)
            return "PREPARED_PERIOD_INPUT_INCOMPLETE";
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted)return "PREPARED_PERIOD_SOURCE_LINK_NOT_UNIQUE";
        Object wrapper=link.wrapper==null?null:link.wrapper.get();
        if(wrapper==null||link.playerSource.get()!=source||link.track.get()!=track||link.albumInstance.get()!=album
                ||link.sourceInstance.get()!=dataSource||!link.factorySourceIdentityBound
                ||link.descriptor.get()==null||link.factoryResult.get()==null)
            return "PREPARED_PERIOD_DATASOURCE_LINK_NOT_EXACT";
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        if(birth==null||birth.conflicted||!birth.creatorOwnerAtBirth||(birth.scopeAtBirth!=12&&birth.scopeAtBirth!=14)
                ||(birth.scopeAtBirth==12&&!birth.laterFlowEmitted)||birth.creatorTrack==null||birth.albumAtBirth==null
                ||birth.observedTrack==null||birth.creatorTrack.get()!=track||birth.observedTrack.get()!=track
                ||!wasNativeTrackFlowItem(track))return "PREPARED_PERIOD_CREATOR_BIRTH_NOT_UNIQUE";
        Object setterAlbum=birth.albumAtBirth.get();
        if(setterAlbum==null||sourceBatchTrace==null)return "PREPARED_PERIOD_SETTER_ALBUM_UNAVAILABLE";
        NativeSourceBatchTrace.SourceSetterIdentity setter=
            sourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(wrapper,track,setterAlbum,source);
        if(setter==null||setter.epoch!=generation
                ||!("EXACT_SOURCE_SETTER".equals(setter.status)||"SOURCE_SETTER_ID_UNAVAILABLE".equals(setter.status)))
            return "PREPARED_PERIOD_SETTER_EPOCH_NOT_EXACT";
        if(!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(generation,wrapper,track,setterAlbum,source))
            return "PREPARED_PERIOD_HISTORICAL_SETTER_TUPLE_NOT_EXACT";
        Object[] realAlbum=exactOriginalTrackAlbumForWrapper(wrapper);
        if(realAlbum==null||realAlbum.length<2||realAlbum[0]!=track||realAlbum[1]!=album)
            return "PREPARED_PERIOD_REAL_ALBUM_FLOW_NOT_EXACT";
        return a1513IdbReadOnlyWitness.recordPreparedPeriod(period,source,track,album,dataSource,generation);
    }
    // A1-516: before-prepare may legitimately have no DataSource yet.
    // Reobserve the exact current Period/Source at a qualified renderer read,
    // after the existing source-instance hook has had a chance to run. This
    // ledger is ID-B only; it cannot grant audio or infer a prefetch identity.
    synchronized Object[] recordA1513IdBSelectedCurrentPeriodRead(
            Object period,Object source,CurrentPeriodSourceTrackId identity) {
        if(period==null||source==null||identity==null||identity.source!=source
                ||identity.track==null||identity.wrapper==null||identity.album==null
                ||identity.setterEpoch<0L)
            return new Object[]{"SELECTED_READ_IDENTITY_INCOMPLETE",null};
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted||link.wrapper==null
                ||link.wrapper.get()!=identity.wrapper||link.track==null
                ||link.track.get()!=identity.track||link.playerSource==null
                ||link.playerSource.get()!=source)
            return new Object[]{"SELECTED_READ_SOURCE_LINK_NOT_EXACT",null};
        Object dataSource=link.sourceInstance==null?null:link.sourceInstance.get();
        if(dataSource==null)
            return new Object[]{"SELECTED_READ_DATASOURCE_NOT_OBSERVED",null};
        return new Object[]{recordA1513IdBPreparedPeriod(
            period,source,identity.track,identity.album,dataSource,identity.setterEpoch),
            dataSource};
    }

    synchronized A1513IdBReadOnlyWitness.PendingSourceRead recordA1562PendingSourceRead(
            Object source,Object wrapper,Object track,Object album,Object dataSource,Object holder,
            long epoch,String setterId,String readEvidence,long observedAtMs) {
        return a1513IdbReadOnlyWitness.recordPendingSourceRead(
            source,wrapper,track,album,dataSource,holder,epoch,setterId,readEvidence,observedAtMs);
    }
    synchronized A1513IdBReadOnlyWitness.PendingSourceRead findA1562PendingSourceRead(
            Object source,Object wrapper,Object track,Object album,Object dataSource,Object holder,
            long epoch,String currentSetterId,long now) {
        return a1513IdbReadOnlyWitness.findPendingSourceRead(
            source,wrapper,track,album,dataSource,holder,epoch,currentSetterId,now);
    }
    synchronized boolean consumeA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending) {
        return a1513IdbReadOnlyWitness.consumePendingSourceRead(pending);
    }
    synchronized boolean discardA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending) {
        return a1513IdbReadOnlyWitness.discardPendingSourceRead(pending);
    }

    synchronized A1513IdBReadOnlyWitness.PendingSourceRead[] snapshotA1562PendingSourceReads(
            long now) {
        return a1513IdbReadOnlyWitness.snapshotPendingSourceReads(now);
    }
    synchronized boolean isA1562PendingSourceReadRetained(
            A1513IdBReadOnlyWitness.PendingSourceRead pending) {
        return a1513IdbReadOnlyWitness.isPendingSourceReadRetained(pending);
    }
    synchronized String pendingA1562SourceReadOwnerStatus(
            A1513IdBReadOnlyWitness.PendingSourceRead pending,Object[] owner,
            Object linkedDataSource,long now) {
        return A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
            pending,owner,linkedDataSource,now);
    }
    synchronized String resolveA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending,Object[] before,
            Object[] after,A1562SourceReadProof proof,Object actualDataSource,long now) {
        return A1513IdBReadOnlyWitness.resolvePendingSourceRead(
            pending,before,after,proof,actualDataSource,now);
    }
    synchronized boolean expireA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending,String reason,long now) {
        return a1513IdbReadOnlyWitness.expirePendingSourceRead(pending,reason,now);
    }
    synchronized boolean rejectA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending,String reason,long now) {
        return a1513IdbReadOnlyWitness.rejectPendingSourceRead(pending,reason,now);
    }
    synchronized String[] drainA1562PendingSourceReadDiagnostics() {
        return a1513IdbReadOnlyWitness.drainPendingSourceReadDiagnostics();
    }

    synchronized A1513IdBMediaItemIdentity classifyA1513IdBCurrentPeriodItem(Object period,Object source,
            Object selectedMediaItem,CurrentPeriodSourceTrackId identity) {
        if(identity==null)return idbMediaItemFailure("NO_CURRENT_PERIOD_SOURCE_IDENTITY");
        if(selectedMediaItem==null)return idbMediaItemFailure("SELECTED_MEDIAITEM_UNAVAILABLE");
        if(!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)||"SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status)))
            return idbMediaItemFailure("CURRENT_PERIOD_CREATOR_OR_SETTER_IDENTITY_NOT_EXACT");
        if(identity.source!=source||identity.track==null||identity.wrapper==null||identity.album==null
                ||identity.setterEpoch<0L||!isExactNumericTrackId(identity.creatorKey))
            return idbMediaItemFailure("CURRENT_PERIOD_IDENTITY_FIELDS_INCOMPLETE");
        if(identity.candidateId!=null&&!identity.creatorKey.equals(identity.candidateId))
            return idbMediaItemFailure("CREATOR_KEY_AND_SETTER_CANDIDATE_DISAGREE");
        WrapperBirth birth=uniqueWrapperBirth(identity.wrapper);
        if(birth==null||birth.conflicted||!birth.creatorOwnerAtBirth||(birth.scopeAtBirth!=12&&birth.scopeAtBirth!=14)
                ||(birth.scopeAtBirth==12&&!birth.laterFlowEmitted)||birth.creatorTrack==null||birth.albumAtBirth==null
                ||birth.observedTrack==null||birth.creatorTrack.get()!=identity.track||birth.observedTrack.get()!=identity.track
                ||!identity.creatorKey.equals(birth.originalConstructorKey)||!wasNativeTrackFlowItem(identity.track))
            return idbMediaItemFailure("EXACT_CREATOR_BIRTH_NOT_UNIQUE");
        Object setterAlbum=birth.albumAtBirth.get();
        if(setterAlbum==null)return idbMediaItemFailure("EXACT_SETTER_ALBUM_UNAVAILABLE");
        Object[] realAlbum=exactOriginalTrackAlbumForWrapper(identity.wrapper);
        if(realAlbum==null||realAlbum.length<2||realAlbum[0]!=identity.track||realAlbum[1]!=identity.album)
            return idbMediaItemFailure("REAL_TRACK_ALBUM_FLOW_NOT_EXACT");
        NativeSourceBatchTrace.SourceSetterIdentity setter=
            sourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(identity.wrapper,identity.track,setterAlbum,source);
        if(setter==null||setter.epoch!=identity.setterEpoch
                ||!("EXACT_SOURCE_SETTER".equals(setter.status)||"SOURCE_SETTER_ID_UNAVAILABLE".equals(setter.status)))
            return idbMediaItemFailure("HISTORICAL_SOURCE_SETTER_FRAME_UNAVAILABLE");
        if(identity.setterAlbumKind!=null&&setter.albumKind!=null&&!identity.setterAlbumKind.equals(setter.albumKind))
            return idbMediaItemFailure("SETTER_ALBUM_KIND_MISMATCH");
        if("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)&&!identity.creatorKey.equals(setter.publisherTrackId))
            return idbMediaItemFailure("EXACT_SETTER_ID_DOES_NOT_MATCH_CREATOR_KEY");
        if("SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status)&&setter.publisherTrackId!=null)
            return idbMediaItemFailure("SETTER_ID_STATUS_CONTRADICTS_FRAME");
        if(!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(identity.setterEpoch,identity.wrapper,
                identity.track,setterAlbum,source))return idbMediaItemFailure("HISTORICAL_SETTER_TUPLE_NOT_EXACT");

        // The FileInfo API key is a distinct Track string field in the signed
        // source. Read that field from this exact selected Track object, then
        // bind only an unscoped API observation with the same value to this
        // exact object. It is not required to equal the public Track ID.
        String trackFieldIssuerId=PrivateFileInfoTrackIdSourceTarget.targetAvailable()
                ?PrivateFileInfoTrackIdSourceTarget.readTrackId(identity.track):null;
        boolean exactTrackFieldIssuerId=isExactNumericTrackId(trackFieldIssuerId);
        String fileInfoIssuerId=exactTrackFieldIssuerId?trackFieldIssuerId:identity.creatorKey;
        String issuerBindStatus=exactTrackFieldIssuerId
                ?a1513IdbReadOnlyWitness.bindUnscopedIssuerEvidenceForVerifiedTrackField(
                    trackFieldIssuerId,issuerClock.getAsLong(),identity.track)
                :"ISSUER_TRACK_FIELD_TARGET_UNAVAILABLE_OR_INVALID";

        // Public Track ID confirmation remains separate from the FileInfo API
        // key. If the original setter ID is absent, the creator key can stand
        // in only after the exact FileInfo field has been bound to this Track.
        A1530IdBSessionAudit.SignedOriginalTrackMetadata original=
            A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(identity.track,identity.album);
        String idbSetterId=setter.publisherTrackId;
        String idbSetterIdSource=idbSetterId!=null?"ORIGINAL_SOURCE_SETTER_ID":"NONE";
        if(idbSetterId==null) {
            String trackBoundIssuer=a1513IdbReadOnlyWitness.exactIssuerIdForTrack(identity.track);
            if(trackBoundIssuer!=null&&trackBoundIssuer.equals(fileInfoIssuerId)) {
                idbSetterId=identity.creatorKey;
                idbSetterIdSource="CREATOR_KEY_CONFIRMED_BY_EXACT_TRACK_FIELD_FILEINFO_ISSUER";
            } else if(trackBoundIssuer!=null) {
                idbSetterIdSource="TRACK_BOUND_FILEINFO_ISSUER_ID_MISMATCH";
            }
        }

        A1513IdBReadOnlyWitness.Resolution r=a1513IdbReadOnlyWitness.resolve(period,source,identity.track,
                identity.wrapper,identity.album,selectedMediaItem,identity.setterEpoch,fileInfoIssuerId,birth.bornElapsedMs);
        // FileInfo can be absent (notably first/current cached tracks). Allow
        // original signed Track ID only when the exact renderer-selected graph
        // already exists and there is no conflicting FileInfo observation.
        boolean cleanMissingIssuer=r!=null
            &&"NO_EXACT_ISSUER_EVIDENCE".equals(r.status)
            &&"NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT".equals(r.issuerStatus)
            &&("NO_UNSCOPED_ISSUER_FOR_TRACK_FIELD_ID".equals(issuerBindStatus)
                ||"ISSUER_TRACK_FIELD_TARGET_UNAVAILABLE_OR_INVALID".equals(issuerBindStatus));
        if(cleanMissingIssuer&&original.matches(identity.creatorKey,identity.creatorKey)
                &&(setter.publisherTrackId==null||identity.creatorKey.equals(setter.publisherTrackId))) {
            r=a1513IdbReadOnlyWitness.resolveWithOriginalSourceTrackFallback(
                period,source,identity.track,identity.wrapper,identity.album,
                selectedMediaItem,identity.setterEpoch,fileInfoIssuerId,birth.bornElapsedMs,identity.creatorKey);
        }
        boolean originalTrackFallback=r!=null&&"EXACT_SOURCE_TRACK_ONLY".equals(r.status)
                &&!r.issuerExact;
        if(originalTrackFallback&&idbSetterId==null) {
            idbSetterId=identity.creatorKey;
            idbSetterIdSource="SIGNED_ORIGINAL_TRACK_ID_EXACT_SOURCE_GENERATION";
        }
        if(r==null||!("EXACT".equals(r.status)||originalTrackFallback))
            return idbMediaItemFailure(r==null?"IDB_REFERENCE_RESOLUTION_UNAVAILABLE":r.status,
                    idbSetterId,idbSetterIdSource,setter.status,r==null?"NOT_CONFIRMED":r.issuerStatus);
        if(!r.issuerExact&&!originalTrackFallback)
            return idbMediaItemFailure("NO_EXACT_IDB_ISSUER_AFTER_REFERENCE_JOIN",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        if(r.child==null||r.prepared==null||r.child.albumOrToken!=setterAlbum||r.prepared.period!=period
                ||r.prepared.dataSource==null||r.child.derivedItem!=selectedMediaItem)
            return idbMediaItemFailure("CHILD_OR_PREPARED_PERIOD_REFERENCE_MISMATCH",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        OriginalMediaSourceItemLink parentLink=uniqueOriginalMediaSourceItemLink(identity.wrapper,source);
        if(parentLink==null||parentLink.conflicted||parentLink.item.get()!=r.child.parentItem
                ||parentLink.source.get()!=source||parentLink.wrapper.get()!=identity.wrapper)
            return idbMediaItemFailure("ORIGINAL_PARENT_MEDIAITEM_LINK_NOT_EXACT",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        NativeTrackSourceLink link=uniqueTrackSourceLinkForSource(source);
        if(link==null||link.playerSourceConflicted||link.playerSource.get()!=source||link.wrapper.get()!=identity.wrapper
                ||link.track.get()!=identity.track||link.albumInstance.get()!=identity.album
                ||link.descriptor.get()!=r.child.descriptor||link.sourceInstance.get()!=r.prepared.dataSource
                ||!link.factorySourceIdentityBound)
            return idbMediaItemFailure("TRACK_SOURCE_DESCRIPTOR_OR_DATASOURCE_LINK_NOT_EXACT",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        // A1-544: ID-B is already tied to the exact selected Period, Source,
        // child MediaItem, prepared DataSource, creator/setter generation and
        // FileInfo issuer argument. Nested Factory display metadata is not a gate.
        String chain="NOT_REQUIRED_FOR_IDB_CORE";
        if(idbSetterId==null)
            return idbMediaItemFailure("IDB_SETTER_ID_UNAVAILABLE_NO_EXACT_TRACK_BOUND_ISSUER",
                    null,idbSetterIdSource,setter.status,r.issuerStatus);
        if(!identity.creatorKey.equals(idbSetterId))
            return idbMediaItemFailure("IDB_SETTER_ID_DOES_NOT_MATCH_CREATOR_KEY",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        boolean publicIdExact=originalTrackFallback
                ?A1513IdBReadOnlyWitness.confirmsOriginalTrackIdWithoutFileInfo(
                    r,identity.creatorKey,original.id)
                :A1513IdBReadOnlyWitness.confirmsPublicTrackId(
                    r,identity.creatorKey,idbSetterId,original.id);
        if(!publicIdExact)
            return idbMediaItemFailure("ORIGINAL_SELECTED_TRACK_ID_DOES_NOT_MATCH_CREATOR_SETTER",
                    idbSetterId,idbSetterIdSource,setter.status,r.issuerStatus);
        return new A1513IdBMediaItemIdentity(originalTrackFallback?"EXACT_SOURCE_TRACK_ONLY":"EXACT",
            period,source,identity.track,identity.wrapper,identity.album,
            selectedMediaItem,r.child.parentItem,r.child.child,r.child.descriptor,null,null,null,
            r.prepared.dataSource,identity.setterEpoch,birth.bornElapsedMs,
            originalTrackFallback?null:fileInfoIssuerId,idbSetterId,idbSetterIdSource,
            setter.status,r.issuerExact,r.producerExact,
            r.issuerStatus+";TRACK_FIELD_BIND="+issuerBindStatus,r.producerStatus,chain);
    }
private A1513IdBMediaItemIdentity idbMediaItemFailure(String status) {
        return idbMediaItemFailure(status,null,"NONE","NOT_OBSERVED","NOT_CONFIRMED");
    }
    private A1513IdBMediaItemIdentity idbMediaItemFailure(String status,String setterId,
            String setterIdSource,String sourceSetterFrameStatus,String issuerEvidenceStatus) {
        return new A1513IdBMediaItemIdentity(status,null,null,null,null,null,null,null,null,null,null,null,null,null,
            -1L,-1L,null,setterId,setterIdSource,sourceSetterFrameStatus,false,false,
            issuerEvidenceStatus,"NOT_CONFIRMED","NOT_CONFIRMED");
    }
private static boolean isExactNumericTrackId(String value) {
        if(value==null||value.length()==0||value.length()>20||"0".equals(value))return false;
        for(int i=0;i<value.length();i++)if(value.charAt(i)<'0'||value.charAt(i)>'9')return false;
        return true;
    }
    synchronized String a1513IdbReadOnlySummary(){return a1513IdbReadOnlyWitness.summary();}

    private OriginalMediaSourceItemLink uniqueOriginalMediaSourceItemLink(
            Object wrapper,Object source) {
        if(wrapper==null || source==null)return null;
        OriginalMediaSourceItemLink found=null;
        for(OriginalMediaSourceItemLink candidate:originalMediaSourceItems) {
            if(candidate.wrapper==null || candidate.wrapper.get()!=wrapper
                    || candidate.source==null || candidate.source.get()!=source)continue;
            if(found!=null)return null;
            found=candidate;
        }
        return found;
    }

    private ArrayList<PublisherFileInfoRevisionJoin.Candidate>
            publisherFileInfoCandidates(
                NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
                PublisherFileInfoRevisionJoin.Context context) {
        ArrayList<PublisherFileInfoRevisionJoin.Candidate> result=new ArrayList<>();
        if(request==null)return result;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth==null || birth.originalConstructorKey==null
                    || !birth.originalConstructorKey.equals(request.publisherTrackId))continue;
            Object wrapper=birth.wrapper==null?null:birth.wrapper.get();
            Object track=birth.creatorTrack==null?null:birth.creatorTrack.get();
            Object album=birth.albumAtBirth==null?null:birth.albumAtBirth.get();
            NativeTrackSourceLink link=uniqueTrackSourceLinkForWrapper(wrapper);
            Object linkedTrack=link==null || link.track==null?null:link.track.get();
            Object linkedAlbum=link==null || link.albumInstance==null
                ?null:link.albumInstance.get();
            Object source=link==null || link.playerSource==null
                ?null:link.playerSource.get();
            Object[] creator=wrapper==null?null:exactCreatorTrackAlbumBeforeSourceSet(wrapper);
            boolean creatorExact=creator!=null && creator.length>=2
                && creator[0]==track && creator[1]==album;
            boolean sourceLinkExact=creatorExact && link!=null
                && !link.playerSourceConflicted && link.wrapper!=null
                && link.wrapper.get()==wrapper && linkedTrack==track
                && linkedAlbum==album && source!=null
                && sourceBatchTrace!=null
                && sourceBatchTrace.hasCurrentOriginalSetterForIndependentAlbum(
                    wrapper,track,album,source);
            OriginalMediaSourceItemLink itemLink=
                uniqueOriginalMediaSourceItemLink(wrapper,source);
            Object mediaItem=itemLink==null || itemLink.item==null
                ?null:itemLink.item.get();
            boolean requestMediaItemExact=
                PublisherFileInfoRevisionJoin.hasExactMediaItemWitness(request,mediaItem);
            boolean mediaItemLinkExact=itemLink!=null && !itemLink.conflicted
                && itemLink.wrapper!=null && itemLink.wrapper.get()==wrapper
                && itemLink.source!=null && itemLink.source.get()==source
                && mediaItem!=null && requestMediaItemExact;
            boolean sameCurrentSource=context!=null && source!=null
                && source==context.source;
            long generation=sourceLinkExact && sameCurrentSource
                ?context.sourceGeneration:-1L;
            Object period=generation>=0L && context!=null?context.periodId:null;
            // Semantic proof is granted only when the exact annotated FileInfo
            // request carries the same MediaItem from the signed producer call
            // frame, and that item is independently linked to this creator's
            // exact Track/Album/source and current source revision.
            boolean creatorFileInfoSemanticProven=requestMediaItemExact
                &&creatorExact && birth.creatorOwnerAtBirth && !birth.conflicted
                &&sourceLinkExact && mediaItemLinkExact && sameCurrentSource
                &&context!=null && context.sourceMediaItemProven
                &&context.sourcePeriodLive && context.track==track
                &&context.wrapper==wrapper && context.album==album
                &&context.source==source && context.mediaItem==mediaItem
                &&context.sourceGeneration==generation && context.periodId==period
                &&request.ownerEpoch==context.ownerEpoch
                &&request.metadataSequence==context.metadataSequence
                &&request.songRevision==context.songRevision
                &&request.callbackSequence==context.callbackSequence
                &&request.metadataCallbackSequence==context.metadataCallbackSequence
                &&request.publisherTrackId.equals(birth.originalConstructorKey);
            result.add(new PublisherFileInfoRevisionJoin.Candidate(
                birth.originalConstructorKey,track,wrapper,album,source,mediaItem,
                generation,period,birth.creatorOwnerAtBirth,creatorFileInfoSemanticProven,
                sourceLinkExact,mediaItemLinkExact,birth.conflicted));
        }
        return result;
    }

    /**
     * Strict read-only per-revision join. The same Request object must have
     * been registered at the FileInfo proxy. No unscoped issuer ticket,
     * callback-time window, or reconstructed Request is accepted here.
     */
    synchronized String joinPublisherFileInfoRequest(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            PublisherFileInfoRevisionJoin.Context context) {
        if(!hasExactPendingFileInfoRequest(request))
            return PublisherFileInfoRevisionJoin.UNAVAILABLE;
        ArrayList<PublisherFileInfoRevisionJoin.Candidate> candidates=
            publisherFileInfoCandidates(request,context);
        String before=PublisherFileInfoRevisionJoin.evaluate(request,context,candidates);
        if(!PublisherFileInfoRevisionJoin.MATCH.equals(before))return before;
        PublisherFileInfoRevisionJoin.Candidate selected=null;
        for(PublisherFileInfoRevisionJoin.Candidate candidate:candidates) {
            if(candidate!=null && request.publisherTrackId.equals(candidate.creatorTrackId)) {
                if(selected!=null)return PublisherFileInfoRevisionJoin.AMBIGUOUS;
                selected=candidate;
            }
        }
        if(selected==null || !noteExactIssuerTicketAtSelectedSource(
                selected.wrapper,selected.track,selected.album,request.publisherTrackId))
            return PublisherFileInfoRevisionJoin.UNAVAILABLE;
        ArrayList<PublisherFileInfoRevisionJoin.Candidate> afterCandidates=
            publisherFileInfoCandidates(request,context);
        String after=PublisherFileInfoRevisionJoin.evaluate(request,context,afterCandidates);
        return PublisherFileInfoRevisionJoin.MATCH.equals(after)
            ?PublisherFileInfoRevisionJoin.MATCH:PublisherFileInfoRevisionJoin.STALE;
    }

    synchronized boolean onConfirmedOriginalFileInfoResponse(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            String responseTrackId,PublisherFileInfoRevisionJoin.Context context) {
        return request!=null && NativeGrantContract.isExactTrackId(responseTrackId)
            && responseTrackId.equals(request.publisherTrackId)
            && PublisherFileInfoRevisionJoin.MATCH.equals(
                joinPublisherFileInfoRequest(request,context));
    }

    // Read-only, selected-source-scoped issuer provenance. The API's
    // unscoped trackId may describe an unrelated prefetch: it must NEVER
    // promote another selection's original creator key or enable ALT.
    private boolean noteExactIssuerTicketAtSelectedSource(Object wrapper,
            Object track,Object album,String issuerId) {
        if(sourceBatchTrace==null || issuerId==null || wrapper==null
                || track==null || album==null)return false;
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=track || link.albumInstance==null
                || link.albumInstance.get()!=album || link.playerSource==null)
            return false;
        Object source=link.playerSource.get();
        if(source==null)return false;
        return sourceBatchTrace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,issuerId);
    }

    synchronized String exactPublisherTrackIdForCreatorOrBeta(
            Object wrapper,Object track,Object albumOrBetaToken) {
        if(albumOrBetaToken==wrapper) {
            Object[] exact=exactBetaCreatorWithoutAlbum(wrapper);
            if(exact==null || exact[0]!=track)return null;
            WrapperBirth birth=null;
            for(WrapperBirth item:wrapperBirths) {
                if(item.wrapper.get()==wrapper) {
                    if(birth!=null)return null;
                    birth=item;
                }
            }
            if(birth!=null && !birth.conflicted) {
                for(BetaTrackIdLink candidate:betaTrackIds)
                    if(candidate.track.get()==track && !candidate.conflict
                            && candidate.signedId.equals(birth.originalConstructorKey))
                        birth.noteCandidateOrigin(candidate.origin);
            }
            return birth==null?null:birth.originalConstructorKey;
        }
        String strict=exactPublisherTrackIdForCreator(
            wrapper,track,albumOrBetaToken);
        if(strict!=null) {
            WrapperBirth birth=uniqueOriginalCreatorBirth(wrapper);
            if(birth!=null && !birth.conflicted)
                for(PublisherTrackIdLink candidate:publisherTrackIds)
                    if(candidate.track.get()==track && candidate.album.get()==albumOrBetaToken
                            && !candidate.conflict && strict.equals(candidate.id)) {
                        birth.noteCandidateOrigin(candidate.origin);
                        if(candidate.origin==NativeSourceBatchTrace.IdOrigin.ISSUER_ASYNC)
                            noteExactIssuerTicketAtSelectedSource(
                                wrapper,track,albumOrBetaToken,strict);
                    }
            return strict;
        }
        // The album-present route has the issuer's REAL original Album Java
        // identity, so bind within that stronger original creator chain.
        Object[] exact=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(exact==null || exact[0]!=track || exact[1]!=albumOrBetaToken)
            return null;
        WrapperBirth birth=uniqueOriginalCreatorBirth(wrapper);
        if(birth==null || !NativeGrantContract.isExactTrackId(
                birth.originalConstructorKey))return null;
        // An unknown publisher ID is admissible as read-only identity only
        // after it independently matches a fresh issuer-annotated API ticket
        // AND the exact original Track+Album+source creator. Never let a
        // constructor-only fallback promote an unknown ID.
        final boolean issuerExact=issuerTicketMatchesCreator(birth);
        if(!NativeTrackIdBetaPolicy.allows(birth.originalConstructorKey)
                && !issuerExact)return null;
        for(PublisherTrackIdLink existing:publisherTrackIds)
            if(existing.track.get()==track)return null; // conflict never overwritten
        for(BetaTrackIdLink existing:betaTrackIds)
            if(existing.track.get()==track)return null;
        if(!issuerExact) {
            if(hasObservedPublisherTicket(birth.originalConstructorKey)
                    || !wasNativeTrackFlowItem(track)
                    || (birth.scopeAtBirth==12 && !birth.laterFlowEmitted))
                return null;
            // Original signed tCa(String), same Track+Album+wrapper and Flow.
            // No guessed latest ID, UI title, network rewriting or second player.
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ORIGINAL_CREATOR_KEY_CONFIRMED);
            if(!birth.conflicted)birth.noteCandidateOrigin(
                NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
            return birth.originalConstructorKey;
        }
        if(publisherTrackIds.size()>=32)publisherTrackIds.remove(0);
        PublisherTrackIdLink linked=new PublisherTrackIdLink();
        linked.track=new WeakReference<>(track);
        linked.album=new WeakReference<>(albumOrBetaToken);
        linked.id=birth.originalConstructorKey;
        linked.origin=NativeSourceBatchTrace.IdOrigin.ISSUER_ASYNC;
        publisherTrackIds.add(linked);
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.ISSUER_ASYNC_CREATOR_BOUND);
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.ISSUER_TRACKID);
        String verified=exactPublisherTrackIdForCreator(
            wrapper,track,albumOrBetaToken);
        if(verified!=null && !birth.conflicted) {
            birth.noteCandidateOrigin(linked.origin);
            noteExactIssuerTicketAtSelectedSource(
                wrapper,track,albumOrBetaToken,verified);
        }
        return verified;
    }
    private final ThreadLocal<ArrayList<WeakReference<Object>>> activeTrackScopes = new ThreadLocal<>();
    private final ThreadLocal<ArrayList<WeakReference<Object>>> activeWrapperScopes = new ThreadLocal<>();
    private final ThreadLocal<ArrayList<WeakReference<Object>>> activePlayerSourceScopes = new ThreadLocal<>();
    // NAV37: exact signed tCa creator method -> owner parameter -> Track field scope.
    private final ThreadLocal<ArrayList<WeakReference<Object>>> activeTcaCreatorOwners =
        new ThreadLocal<>();
    private final AtomicLong nativeTrackFlowEmits = new AtomicLong();
    private final AtomicLong nativeTrackAlbumConstructorLinks = new AtomicLong();
    private final AtomicLong nativeTrackAlbumFlowLinks = new AtomicLong();
    private final AtomicLong nativeTrackAlbumConflicts = new AtomicLong();
    private final AtomicLong trackWrapperAlbumLinks = new AtomicLong();
    private final AtomicLong trackDescriptorAlbumLinks = new AtomicLong();
    private final AtomicLong trackFactoryAlbumLinks = new AtomicLong();
    private final AtomicLong trackSourceAlbumLinks = new AtomicLong();
    private final AtomicLong trackSourceAlbumOpenLinks = new AtomicLong();
    private final AtomicLong trackSourceAlbumReadLinks = new AtomicLong();
    private final AtomicLong nativeTrackSourceRequests = new AtomicLong();
    private final AtomicLong flowTrackSourceSameObject = new AtomicLong();
    private final AtomicLong nativeTrackWrapperLinks = new AtomicLong();
    private final AtomicLong nativeTrackWrapperLinksRestored = new AtomicLong();
    // NAV49 / BETA24 owner export: one Track may own several live tCa wrappers. Keep each wrapper's
    // descriptor/factory/source chain independent; never rebind by Track alone.
    private final AtomicLong nativeTrackWrapperSameTrackParallel = new AtomicLong();
    private final AtomicLong nativeTrackWrapperSameIdentityRefresh = new AtomicLong();
    private final AtomicLong nativeTrackWrapperIdentityConflict = new AtomicLong();
    private final AtomicLong nativeTrackWrapperRestoredWithSameTrackSibling = new AtomicLong();
    private final AtomicLong nativeTrackWrapperConstructed = new AtomicLong();
    private final AtomicLong tcaCreatorOwnerEnter = new AtomicLong();
    private final AtomicLong tcaCreatorOwnerNull = new AtomicLong();
    private final AtomicLong tcaCreatorTrackFieldRead = new AtomicLong();
    private final AtomicLong tcaCreatorTrackFieldNull = new AtomicLong();
    private final AtomicLong tcaCreatorTrackFieldFailed = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperConstructed = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperNoTrack = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperNotFlow = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperFlowMatch = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperNoAlbum = new AtomicLong();
    private final AtomicLong tcaCreatorWrapperAlbumLink = new AtomicLong();
    // NAV38: last 32 weak exact creator-owned Track refs not in Flow at birth.
    private final ArrayList<WeakReference<Object>> creatorAwaitingFlow = new ArrayList<>();
    private final AtomicLong creatorNotFlowAlbumObserved = new AtomicLong();
    private final AtomicLong creatorNotFlowAlbumUnobserved = new AtomicLong();
    private final AtomicLong creatorFlowLaterSameTrack = new AtomicLong();
    private final AtomicLong creatorFlowLaterAlbumObserved = new AtomicLong();
    private final AtomicLong nativeMainSourceEnters = new AtomicLong();
    private final AtomicLong nativeTrackContinuationConstructed = new AtomicLong();
    private final AtomicLong trackContinuationRecovered = new AtomicLong();
    private final AtomicLong trackContinuationConflict = new AtomicLong();
    private final AtomicLong mainContinuationConstructed = new AtomicLong();
    private final AtomicLong mainContinuationRecovered = new AtomicLong();
    private final AtomicLong mainContinuationConflict = new AtomicLong();
    private final AtomicLong wrapperMainSourceRequests = new AtomicLong();
    private final AtomicLong wrapperDescriptorLinks = new AtomicLong();
    private final AtomicLong trackDescriptorFactoryLinks = new AtomicLong();
    private final AtomicLong trackFactorySourceLinks = new AtomicLong();
    private final AtomicLong trackSourceOpenLinks = new AtomicLong();
    private final AtomicLong trackSourceReadLinks = new AtomicLong();
    private final AtomicLong trackSourceUnopenedReads = new AtomicLong();
    private final AtomicLong trackSourceDistinctPositiveReads = new AtomicLong();
    private final AtomicLong trackSourceReadProbeBudget = new AtomicLong();
    private final AtomicLong trackSourceUnopenedProbeBudget = new AtomicLong();
    // At most 256 positive read identity scans per linked source window.
    private final AtomicLong trackSourceReadInspectionBudget = new AtomicLong();
    private final AtomicLong trackSourceInspectionExhausted = new AtomicLong();
    private final AtomicLong linkedSourceCloseCalls = new AtomicLong();
    private final AtomicLong liveLinkedSourceLookups = new AtomicLong();
    private final AtomicLong liveLinkedSourceCreatorMatched = new AtomicLong();
    private final AtomicLong liveLinkedSourceCreatorMissing = new AtomicLong();
    private final AtomicLong liveLinkedSourceWrapperLinkMissing = new AtomicLong();
    private final AtomicLong liveLinkedSourceLinkMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceFactorySourceUnbound = new AtomicLong();
    private final AtomicLong liveLinkedSourceInstanceNotLinked = new AtomicLong();
    private final AtomicLong liveLinkedSourceInstanceWeakLost = new AtomicLong();
    private final AtomicLong liveLinkedSourceReverseLinkMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceBetaRecheckFailed = new AtomicLong();
    private final AtomicLong liveLinkedSourceAlbumMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceResolved = new AtomicLong();
    private final ArrayList<CommittedDataSourceLink> committedDataSourceLinks =
        new ArrayList<>();
    private final AtomicLong firstOpenCommittedLinkSaved = new AtomicLong();
    private final AtomicLong firstOpenCommittedLinkMissing = new AtomicLong();
    private final AtomicLong descriptorPlayerSourceBound = new AtomicLong();
    private final AtomicLong descriptorPlayerSourceMissing = new AtomicLong();
    private final AtomicLong descriptorPlayerSourceConflict = new AtomicLong();
    private final AtomicLong firstOpenPlayerSourceBindingMatch = new AtomicLong();
    private final AtomicLong firstOpenPlayerSourceBindingMissing = new AtomicLong();
    private final AtomicLong firstOpenPlayerSourceBindingMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedMatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedAmbiguous = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedWrapperReboundMatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedWrapperReboundMismatch = new AtomicLong();
    private final AtomicLong liveLinkedSourceCommittedPlayerSourceMissing = new AtomicLong();
    private volatile boolean hasTrackSourceLink;

    // Bounded without storing URLs, media bytes, offsets or returned sizes.
    private static void mark(AtomicLong bucket) {
        for (;;) {
            long old = bucket.get();
            if (old >= 32) return;
            if (bucket.compareAndSet(old, old + 1)) return;
        }
    }


    private static void pushScope(
            ThreadLocal<ArrayList<WeakReference<Object>>> local, Object value) {
        // A null nested frame must shadow its parent rather than expose a
        // stale outer selected track/wrapper. The weak ref may hold null.
        ArrayList<WeakReference<Object>> stack = local.get();
        if (stack == null) {
            stack = new ArrayList<>();
            local.set(stack);
        }
        stack.add(new WeakReference<>(value));
    }

    private static Object currentScope(
            ThreadLocal<ArrayList<WeakReference<Object>>> local) {
        ArrayList<WeakReference<Object>> stack = local.get();
        if (stack == null || stack.isEmpty()) return null;
        // Never fall back to an outer frame if a nested frame was null or GC'd.
        return stack.get(stack.size()-1).get();
    }

    private static void popScope(
            ThreadLocal<ArrayList<WeakReference<Object>>> local) {
        ArrayList<WeakReference<Object>> stack = local.get();
        if (stack == null) return;
        if (!stack.isEmpty()) stack.remove(stack.size()-1);
        if (stack.isEmpty()) local.remove();
    }

    private static boolean hasScope(
            ThreadLocal<ArrayList<WeakReference<Object>>> local) {
        ArrayList<WeakReference<Object>> stack=local.get();
        return stack!=null && !stack.isEmpty();
    }

    void enterNativeTcaCreatorOwner(Object owner) {
        pushScope(activeTcaCreatorOwners,owner);
        mark(tcaCreatorOwnerEnter);
        if(owner==null)mark(tcaCreatorOwnerNull);
    }

    boolean hasNativeTcaCreatorOwnerScope() {
        return hasScope(activeTcaCreatorOwners);
    }

    Object currentNativeTcaCreatorOwner() {
        return currentScope(activeTcaCreatorOwners);
    }

    void exitNativeTcaCreatorOwner() {
        popScope(activeTcaCreatorOwners);
    }

    // status: 1 exact Track-typed field read, 2 null field/owner, 3 failed or
    // mismatched field. A null frame deliberately shadows any outer Gp0 scope.
    void enterNativeTcaCreatorTrackScope(Object track,int status) {
        pushScope(activeTrackScopes,track);
        if(status==1 && track!=null)mark(tcaCreatorTrackFieldRead);
        else if(status==2 || track==null)mark(tcaCreatorTrackFieldNull);
        else mark(tcaCreatorTrackFieldFailed);
    }

    void exitNativeTcaCreatorTrackScope() {
        popScope(activeTrackScopes);
    }

    private static Object readExactNativeTrackAlbumField(
            Field field,Class<?> albumClass,Object track) {
        if(field==null || albumClass==null || track==null
                || !field.getDeclaringClass().isInstance(track)
                || field.getType()!=albumClass)return null;
        try {
            Object first=field.get(track);
            if(first==null || !albumClass.isInstance(first))return null;
            Object second=field.get(track);
            return first==second?first:null;
        } catch(Throwable unavailable) {
            return null;
        }
    }

    private Object findTrackAlbum(Object track) {
        if (track==null) return null;
        TrackAlbumLink match=null;
        boolean ambiguous=false;
        for (int i=nativeTrackAlbumLinks.size()-1;i>=0;i--) {
            TrackAlbumLink link=nativeTrackAlbumLinks.get(i);
            Object linkedTrack=link.track==null ? null : link.track.get();
            if (linkedTrack==null) {
                nativeTrackAlbumLinks.remove(i);
                continue;
            }
            if (linkedTrack==track) {
                if (match!=null) {
                    ambiguous=true;
                    break;
                }
                match=link;
            }
        }
        if(ambiguous || (match!=null && match.conflicted))return null;
        Object linkedAlbum=match==null || match.album==null
            ?null:match.album.get();
        Object fieldAlbum=readExactNativeTrackAlbumField(
            exactNativeTrackAlbumField,exactNativeTrackAlbumClass,track);
        if(linkedAlbum!=null && fieldAlbum!=null && linkedAlbum!=fieldAlbum)
            return null;
        return linkedAlbum!=null?linkedAlbum:fieldAlbum;
    }

    synchronized void onNativeTrackAlbumConstructed(Object track,Object album) {
        if (track==null || album==null) return;
        for (int i=nativeTrackAlbumLinks.size()-1;i>=0;i--) {
            TrackAlbumLink link=nativeTrackAlbumLinks.get(i);
            Object linkedTrack=link.track==null ? null : link.track.get();
            if (linkedTrack==null) {
                nativeTrackAlbumLinks.remove(i);
                continue;
            }
            if (linkedTrack==track) {
                if (link.conflicted || link.album==null || link.album.get()!=album) {
                    link.conflicted=true;
                    link.album=null;
                    mark(nativeTrackAlbumConflicts);
                    for (NativeTrackSourceLink source:nativeTrackSourceLinks) {
                        if (source.track!=null && source.track.get()==track) {
                            source.albumInstance=null;
                            source.sourceAlbumReadAfterOpen=false;
                        }
                    }
                }
                return;
            }
        }
        if (nativeTrackAlbumLinks.size()>=32) nativeTrackAlbumLinks.remove(0);
        TrackAlbumLink link=new TrackAlbumLink();
        link.track=new WeakReference<>(track);
        link.album=new WeakReference<>(album);
        nativeTrackAlbumLinks.add(link);
        mark(nativeTrackAlbumConstructorLinks);
    }

    // NAV35: resolve NAV34's real-phone NO_LINK=MANY, without selecting a
    // guessed Track/Album. All checks use weak == Java refs only.
    // 1 exact historical Flow/Track/Album/tCa, -1 explicit different album;
    // 2 exact tCa missing, 3 multiple tracks share tCa, 4 track weak-lost,
    // 5 no album captured at wrapper creation, 6 album weak-lost,
    // 7 Flow track not retained, 8 constructor album absent/conflicted.
    // Even MATCH is historical structural identity, NEVER selected edition
    // or queue generation and NEVER permission to replace original audio.
    synchronized int classifyNativeTrackAlbumForWrapper(Object wrapper) {
        if(wrapper==null)return 2;
        NativeTrackSourceLink found=null;
        for(NativeTrackSourceLink candidate:nativeTrackSourceLinks) {
            if(candidate.wrapper==null || candidate.wrapper.get()!=wrapper)continue;
            if(found!=null)return 3;
            found=candidate;
        }
        WrapperBirth sourceBoundBirth=exactFlowCreatorBirthForLiveSource(wrapper);
        if(sourceBoundBirth!=null) {
            Object birthTrack=sourceBoundBirth.creatorTrack.get();
            Object birthAlbum=sourceBoundBirth.albumAtBirth.get();
            Object linkedAlbum=found==null || found.albumInstance==null
                ?null:found.albumInstance.get();
            if(linkedAlbum!=null && linkedAlbum!=birthAlbum)return -1;
            if(linkedAlbum==null || findTrackAlbum(birthTrack)!=birthAlbum)return 21;
        }
        if(found==null || found.creatorOnlyAtBirth)
            return classifyMissingWrapperBirth(wrapper);
        Object track=found.track==null?null:found.track.get();
        if(track==null)return 4;
        if(found.albumInstance==null)return 5;
        Object album=found.albumInstance.get();
        if(album==null)return 6;
        if(!wasNativeTrackFlowItem(track))return 7;
        Object observed=findTrackAlbum(track);
        if(observed==null)return 8;
        return observed==album?1:-1;
    }

    /**
     * Resolves only the exact original Track + Album Java objects already
     * proven for this wrapper. Called synchronously from the live original
     * source/PeriodID renderer gate; no names, IDs, fields or sound bytes read.
     *
     * A holder from a different track/Flow, any ambiguous wrapper, a changed
     * Album association or an expired weak link fails closed. Returning these
     * objects does NOT by itself prove edition, replay generation or PCM.
     * Caller must never cache the returned pair across Play/Next/reopen.
     */
    synchronized Object[] exactOriginalTrackAlbumForWrapper(Object wrapper) {
        int status=classifyNativeTrackAlbumForWrapper(wrapper);
        if(status!=1 && status!=16 && status!=20 && status!=21)return null;
        Object track=null,album=null;
        if(status==21) {
            WrapperBirth matched=exactFlowCreatorBirthForLiveSource(wrapper);
            if(matched==null || matched.creatorTrack==null || matched.albumAtBirth==null)
                return null;
            track=matched.creatorTrack.get();
            album=matched.albumAtBirth.get();
        } else if(status==1) {
            NativeTrackSourceLink matched=null;
            for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
                if(link.wrapper==null || link.wrapper.get()!=wrapper)continue;
                if(matched!=null)return null;
                matched=link;
            }
            if(matched==null || matched.track==null
                    || matched.albumInstance==null)return null;
            track=matched.track.get();
            album=matched.albumInstance.get();
        } else {
            WrapperBirth matched=null;
            for(WrapperBirth birth:wrapperBirths) {
                if(birth.wrapper.get()!=wrapper)continue;
                if(matched!=null)return null;
                matched=birth;
            }
            if(matched==null || matched.creatorTrack==null
                    || matched.albumAtBirth==null
                    || status==16 && (matched.scopeAtBirth!=12 || !matched.laterFlowEmitted)
                    || status==20 && matched.scopeAtBirth!=14)return null;
            track=matched.creatorTrack.get();
            album=matched.albumAtBirth.get();
        }
        if(track==null || album==null || !wasNativeTrackFlowItem(track)
                || status!=21 && findTrackAlbum(track)!=album)return null;
        // Recheck within the same monitor: no stale positive classification
        // can be turned into a handle after an object identity conflict.
        if(classifyNativeTrackAlbumForWrapper(wrapper)!=status)return null;
        return new Object[]{track,album};
    }

    /**
     * Original creator-owned Track + Album BEFORE the player source setter.
     * This is NOT the later Flow/renderer proof and is not a semantic ID.
     * Only one exact wrapper birth and the unchanged original Album are valid.
     * No strings, vendor ID fields, cached source, or media values are read.
     */
    synchronized Object[] exactCreatorTrackAlbumBeforeSourceSet(Object wrapper) {
        if(wrapper==null)return null;
        WrapperBirth found=null;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.wrapper.get()!=wrapper)continue;
            if(found!=null)return null;
            found=birth;
        }
        if(found==null || (found.scopeAtBirth!=12 && found.scopeAtBirth!=14))
            return null;
        Object track,album;
        if(found.creatorTrack!=null && found.albumAtBirth!=null) {
            // Both creator paths retain their exact weak Track+Album birth
            // references. Scope 12 later enters Flow; scope 14 was already
            // in Flow at birth. Neither depends on the shorter 16-link ring.
            track=found.creatorTrack.get();
            album=found.albumAtBirth.get();
        } else {
            NativeTrackSourceLink linked=findByWrapper(wrapper);
            if(linked==null || linked.track==null || linked.albumInstance==null)
                return null;
            track=linked.track.get();
            album=linked.albumInstance.get();
        }
        if(found.scopeAtBirth==14 && !wasNativeTrackFlowItem(track))return null;
        if(track==null || album==null || findTrackAlbum(track)!=album)return null;
        // A rebinding or conflicting later Flow cannot recycle creator proof.
        for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
            if(link.wrapper==null || link.wrapper.get()!=wrapper)continue;
            if(link.track==null || link.track.get()!=track)return null;
            if(link.albumInstance!=null && link.albumInstance.get()!=album)return null;
        }
        return new Object[]{track,album};
    }

    synchronized void onNativeTrackFlowEmission(Object track) {
        if (track == null) return;
        // Exact same Track emitted after THIS tCa birth; never bind player.
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.scopeAtBirth==12 && birth.creatorTrack!=null
                    && birth.creatorTrack.get()==track)
                birth.laterFlowEmitted=true;
        }
        // Exact == of previously weak-held creator Track; no selected queue claim.
        for(int i=creatorAwaitingFlow.size()-1;i>=0;i--) {
            Object prior=creatorAwaitingFlow.get(i).get();
            if(prior==null)creatorAwaitingFlow.remove(i);
            else if(prior==track) {
                mark(creatorFlowLaterSameTrack);
                if(findTrackAlbum(track)!=null)mark(creatorFlowLaterAlbumObserved);
                creatorAwaitingFlow.remove(i);
            }
        }
        mark(nativeTrackFlowEmits);
        if (findTrackAlbum(track)!=null) mark(nativeTrackAlbumFlowLinks);
        for (int i=nativeTrackFlowItems.size()-1;i>=0;i--) {
            if (nativeTrackFlowItems.get(i).get()==null)
                nativeTrackFlowItems.remove(i);
        }
        if (nativeTrackFlowItems.size()>=32) nativeTrackFlowItems.remove(0);
        nativeTrackFlowItems.add(new WeakReference<>(track));
    }

    private synchronized boolean wasNativeTrackFlowItem(Object track) {
        if (track == null) return false;
        for (WeakReference<Object> item:nativeTrackFlowItems)
            if (item.get()==track) return true;
        return false;
    }

    private TrackContinuationLink findTrackContinuation(Object continuation) {
        if (continuation == null) return null;
        for (int i=trackContinuations.size()-1;i>=0;i--) {
            TrackContinuationLink link=trackContinuations.get(i);
            if (link.continuation==null || link.continuation.get()==null) {
                trackContinuations.remove(i);
                continue;
            }
            if (link.continuation.get()==continuation) return link;
        }
        return null;
    }

    synchronized void onNativeTrackContinuationConstructed(Object continuation) {
        Object track=currentScope(activeTrackScopes);
        if (continuation==null || track==null || !wasNativeTrackFlowItem(track))
            return;
        TrackContinuationLink prior=findTrackContinuation(continuation);
        if (prior!=null) {
            // A continuation reused for a different track is permanently
            // ambiguous for its lifetime, even if called again with null.
            if (prior.track==null || prior.track.get()!=track) {
                prior.conflicted=true;
                prior.track=null;
                mark(trackContinuationConflict);
            }
            return;
        }
        if (trackContinuations.size()>=16) trackContinuations.remove(0);
        TrackContinuationLink link=new TrackContinuationLink();
        link.continuation=new WeakReference<>(continuation);
        link.track=new WeakReference<>(track);
        trackContinuations.add(link);
        mark(nativeTrackContinuationConstructed);
    }

    synchronized void enterNativeTrackSourceRequest(Object track, Object continuation) {
        Object scopedTrack=track;
        TrackContinuationLink link=findTrackContinuation(continuation);
        if (link!=null) {
            Object remembered=link.track==null ? null : link.track.get();
            if (link.conflicted || remembered==null) {
                scopedTrack=null;
            } else if (track==null) {
                // Generated coroutine resume may pass null as its track arg.
                // Recover ONLY by exact instance == of a prior Fp0 constructor.
                scopedTrack=remembered;
                mark(trackContinuationRecovered);
            } else if (track!=remembered) {
                scopedTrack=null;
                link.conflicted=true;
                link.track=null;
                mark(trackContinuationConflict);
            }
        }
        pushScope(activeTrackScopes,scopedTrack); // balanced even for null
        mark(nativeTrackSourceRequests);
        // This counter means the exact Track object was an actual Gp0.new
        // argument. A recovered Fp0 continuation is a different evidence
        // category and must NEVER inflate FLOW_TRACK_SAME_OBJECT.
        if (scopedTrack!=null && scopedTrack==track
                && wasNativeTrackFlowItem(scopedTrack))
            mark(flowTrackSourceSameObject);
    }

    void exitNativeTrackSourceRequest() {
        popScope(activeTrackScopes);
    }

    // NAV40: 16 = same original creator Track/Album entered Flow AFTER birth;
    // 20 = same exact Track/Album was already in Flow AT birth. Both remain
    // historical structural identity only, never selected edition or PCM.
    // 17 absent/conflicted Album; 18 different Album; 19 weak Track/Flow lost.
    private WrapperBirth uniqueWrapperBirth(Object wrapper) {
        if(wrapper==null)return null;
        WrapperBirth found=null;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.wrapper.get()!=wrapper)continue;
            if(found!=null || birth.conflicted)return null;
            found=birth;
        }
        return found;
    }

    // BETA63: ten finite, reference-only ctor/selected-child birth discriminators.
    // These are NEVER used for issuer identity, album/edition or source admission.
    private static String birthScopeCategory(WrapperBirth birth) {
        if(birth==null)return "UNOBSERVED_OR_AMBIGUOUS";
        if(birth.conflicted)return "CONFLICT";
        switch(birth.scopeAtBirth) {
            case 11:return "NO_TRACK_SCOPE_11";
            case 12:return "PRE_FLOW_12";
            case 13:return "FLOW_NO_ALBUM_13";
            case 14:return "FLOW_WITH_ALBUM_14";
            default:return "OTHER_BIRTH_SCOPE";
        }
    }
    private static String birthCreatorCategory(WrapperBirth birth) {
        return birth==null?"UNOBSERVED_OR_AMBIGUOUS":birth.conflicted?"CONFLICT":
            birth.creatorOwnerAtBirth?"EXACT_CREATOR_SCOPE":"OTHER_CREATOR_SCOPE";
    }
    private static String birthTrackCategory(WrapperBirth birth,Object selectedTrack) {
        if(birth==null)return "UNOBSERVED_OR_AMBIGUOUS";
        if(birth.conflicted)return "CONFLICT";
        Object observed=birth.observedTrack==null?null:birth.observedTrack.get();
        return observed==null?"NO_BIRTH_TRACK":observed==selectedTrack
            ?"SAME_SELECTED_REFERENCE":"DIFFERENT_REFERENCE";
    }
    private static String birthLaterFlowCategory(WrapperBirth birth) {
        return birth==null?"UNOBSERVED_OR_AMBIGUOUS":birth.conflicted?"CONFLICT":
            birth.laterFlowEmitted?"LATER_FLOW_OBSERVED":"NO_LATER_FLOW_WITNESS";
    }
    private static String birthPairCategory(WrapperBirth ctor,WrapperBirth child) {
        if(ctor==null || child==null)return "UNOBSERVED_OR_AMBIGUOUS";
        if(ctor.conflicted || child.conflicted)return "CONFLICT";
        Object a=ctor.observedTrack==null?null:ctor.observedTrack.get();
        Object b=child.observedTrack==null?null:child.observedTrack.get();
        return a==null || b==null?"ONE_OR_BOTH_TRACKS_MISSING":
            a==b?"SAME_BIRTH_TRACK_REFERENCE":"DIFFERENT_BIRTH_TRACK_REFERENCE";
    }

    private int classifyMissingWrapperBirth(Object wrapper) {
        if(wrapper==null)return 10;
        WrapperBirth found=null;
        for(WrapperBirth birth:wrapperBirths) {
            if(birth.wrapper.get()!=wrapper)continue;
            if(found!=null)return 15;
            found=birth;
        }
        if(found==null)return 10;
        if(found.conflicted)return 15;
        WrapperBirth sourceBoundBirth=exactFlowCreatorBirthForLiveSource(wrapper);
        if(sourceBoundBirth!=null) {
            Object track=sourceBoundBirth.creatorTrack.get();
            Object album=sourceBoundBirth.albumAtBirth.get();
            if(track!=null && album!=null)
                return findTrackAlbum(track)==album
                    ?(sourceBoundBirth.scopeAtBirth==12?16:20):21;
        }
        if(found.scopeAtBirth==14) {
            // Non-tCa wrappers retain the historical missing-link result;
            // only exact creator births carry the Track+Album proof for 20.
            if(found.creatorTrack==null || found.albumAtBirth==null)return 14;
            Object track=found.creatorTrack.get();
            if(track==null || !wasNativeTrackFlowItem(track))return 19;
            Object album=found.albumAtBirth==null?null:found.albumAtBirth.get();
            Object observed=findTrackAlbum(track);
            if(album==null || observed==null)return 17;
            return album==observed?20:18;
        }
        if(found.scopeAtBirth!=12 || !found.laterFlowEmitted)
            return found.scopeAtBirth;
        Object track=found.creatorTrack==null?null:found.creatorTrack.get();
        if(track==null || !wasNativeTrackFlowItem(track))return 19;
        Object album=found.albumAtBirth==null?null:found.albumAtBirth.get();
        Object observed=findTrackAlbum(track);
        if(album==null || observed==null)return 17;
        return album==observed?16:18;
    }

    /**
     * Restore only a lost bounded Track->wrapper link from the unique signed
     * tCa creator birth. The original Track+Album must still be the same live
     * Flow objects. A sibling wrapper for the same Track is a separate lineage,
     * not a conflict; only a duplicate or mismatched identity for THIS wrapper
     * is rejected.
     */
    private NativeTrackSourceLink restoreWrapperLinkFromCreatorBirth(Object wrapper) {
        WrapperBirth birth=uniqueWrapperBirth(wrapper);
        if(birth==null || (birth.scopeAtBirth!=12 && birth.scopeAtBirth!=14)
                || birth.creatorTrack==null || birth.albumAtBirth==null)
            return null;
        if(birth.scopeAtBirth==12 && !birth.laterFlowEmitted)return null;
        Object track=birth.creatorTrack.get(),album=birth.albumAtBirth.get();
        if(track==null || album==null || !wasNativeTrackFlowItem(track)
                || findTrackAlbum(track)!=album)return null;
        boolean siblingSameTrack=false;
        for(int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink existing=nativeTrackSourceLinks.get(i);
            Object existingTrack=existing.track==null?null:existing.track.get();
            Object existingWrapper=existing.wrapper==null?null:existing.wrapper.get();
            if(existingTrack==null || existingWrapper==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if(existingWrapper==wrapper) {
                if(existingTrack!=track)return null;
                return existing;
            }
            if(existingTrack==track)siblingSameTrack=true;
        }
        if(nativeTrackSourceLinks.size()>=16)nativeTrackSourceLinks.remove(0);
        NativeTrackSourceLink restored=new NativeTrackSourceLink();
        restored.track=new WeakReference<>(track);
        restored.wrapper=new WeakReference<>(wrapper);
        restored.albumInstance=new WeakReference<>(album);
        restored.creatorOnlyAtBirth=birth.scopeAtBirth==12;
        nativeTrackSourceLinks.add(restored);
        mark(nativeTrackWrapperLinksRestored);
        if(siblingSameTrack)mark(nativeTrackWrapperRestoredWithSameTrackSibling);
        return restored;
    }
    synchronized void onNativeTrackWrapperCreated(Object wrapper) {
        onNativeTrackWrapperCreated(wrapper,null);
    }
    synchronized void onNativeTrackWrapperCreated(Object wrapper,Object originalConstructorArg) {
        mark(nativeTrackWrapperConstructed);
        boolean fromExactTcaCreator=hasNativeTcaCreatorOwnerScope();
        if(fromExactTcaCreator)mark(tcaCreatorWrapperConstructed);
        Object track=currentScope(activeTrackScopes);
        if(fromExactTcaCreator) {
            if(track==null)mark(tcaCreatorWrapperNoTrack);
            else if(!wasNativeTrackFlowItem(track)) {
                mark(tcaCreatorWrapperNotFlow);
                if(findTrackAlbum(track)!=null)mark(creatorNotFlowAlbumObserved);
                else mark(creatorNotFlowAlbumUnobserved);
                // Only bounded historical observation, never a source/player link.
                if(wrapper!=null) {
                    boolean seen=false;
                    for(int i=creatorAwaitingFlow.size()-1;i>=0;i--) {
                        Object prior=creatorAwaitingFlow.get(i).get();
                        if(prior==null)creatorAwaitingFlow.remove(i);
                        else if(prior==track)seen=true;
                    }
                    if(!seen) {
                        if(creatorAwaitingFlow.size()>=32)creatorAwaitingFlow.remove(0);
                        creatorAwaitingFlow.add(new WeakReference<>(track));
                    }
                }
            }
            else {
                mark(tcaCreatorWrapperFlowMatch);
                if(findTrackAlbum(track)==null)mark(tcaCreatorWrapperNoAlbum);
                else mark(tcaCreatorWrapperAlbumLink);
            }
        }
        boolean wrapperBirthIdentityConflict=false;
        if(wrapper!=null) {
            int atBirth=track==null?11:!wasNativeTrackFlowItem(track)?12:
                findTrackAlbum(track)==null?13:14;
            Object birthTrack=fromExactTcaCreator
                && (atBirth==12 || atBirth==13 || atBirth==14)?track:null;
            Object birthAlbum=fromExactTcaCreator && (atBirth==12 || atBirth==14)
                ?findTrackAlbum(track):null;
            String birthKey=fromExactTcaCreator
                ?numericOriginalId(originalConstructorArg):null;
            WrapperBirth prior=uniqueWrapperBirth(wrapper);
            boolean wrapperSeen=false;
            if(prior==null) {
                for(WrapperBirth existing:wrapperBirths) {
                    if(existing.wrapper.get()!=wrapper)continue;
                    wrapperSeen=true;
                    existing.conflicted=true;
                }
            }
            if(prior==null && !wrapperSeen) {
                if(wrapperBirths.size()>=64)wrapperBirths.remove(0);
                wrapperBirths.add(new WrapperBirth(wrapper,atBirth,track,birthTrack,
                    birthAlbum,birthKey,fromExactTcaCreator,issuerClock.getAsLong()));
            } else if(prior==null) {
                wrapperBirthIdentityConflict=true;
            } else {
                Object priorObservedTrack=prior.observedTrack==null
                    ?null:prior.observedTrack.get();
                Object priorTrack=prior.creatorTrack==null?null:prior.creatorTrack.get();
                Object priorAlbum=prior.albumAtBirth==null?null:prior.albumAtBirth.get();
                boolean sameKey=prior.originalConstructorKey==null
                    ?birthKey==null:prior.originalConstructorKey.equals(birthKey);
                if(prior.scopeAtBirth!=atBirth || priorObservedTrack!=track
                        || priorTrack!=birthTrack || priorAlbum!=birthAlbum || !sameKey) {
                    prior.conflicted=true;
                    wrapperBirthIdentityConflict=true;
                }
            }
        }
        // Start the FileInfo grant prefetch from the exact original TCA creator key.
        // FileInfo grant prefetch is independent of Track/Wrapper lineage.
        // A TCA creator can be observed before the Track scope is populated;
        // dispatch from its exact original constructor key before any early return.
        // This is only a bounded prefetch. The response still requires a valid
        // signed MP3 grant for the exact request TrackId; no source route is admitted.
        if(fromExactTcaCreator) {
            String key=numericOriginalId(originalConstructorArg);
            if(NativeGrantContract.isExactTrackId(key)) {
                AuthenticatedPublisherTrackPrefetch prefetch=ownerTrackPrefetch;
                if(prefetch!=null) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_DIRECT);
                    prefetch.warm(key);
                } else {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.FILEINFO_CREATOR_PREFETCH_CALLBACK_MISSING);
                }
            }
        }
        if (track==null || wrapper==null) return;
        // In the issuer-signed creator, Track may reach Flow AFTER tCa
        // construction. Preserve the creator's exact Album/source lineage
        // without falsely promoting historical NAV40 Flow status.
        // atBirth is local to the weak birth-record branch above;
        // equivalent immutable birth condition is verified here again.
        boolean creatorOnlyAtBirth=fromExactTcaCreator
            && !wasNativeTrackFlowItem(track)
            && (findTrackAlbum(track)!=null || NativeTrackIdBetaPolicy.allows(
                numericOriginalId(originalConstructorArg)));
        if(!wasNativeTrackFlowItem(track) && !creatorOnlyAtBirth)return;
        NativeTrackSourceLink link=null;
        boolean sameTrackSibling=false;
        boolean existingSameWrapperConflict=false;
        for (int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink candidate=nativeTrackSourceLinks.get(i);
            Object candidateTrack=candidate.track==null?null:candidate.track.get();
            Object candidateWrapper=candidate.wrapper==null?null:candidate.wrapper.get();
            if (candidateTrack==null || candidateWrapper==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if(candidateWrapper==wrapper) {
                if(wrapperBirthIdentityConflict || candidateTrack!=track) {
                    // Preserve both conflicting identities in the bounded
                    // registry. findByWrapper() will now see two exact wrapper
                    // entries and reject them as ambiguous (status 3).
                    existingSameWrapperConflict=true;
                    mark(nativeTrackWrapperIdentityConflict);
                    continue;
                }
                // A duplicate observation of the SAME wrapper is not a new
                // lineage generation. Preserve its descriptor/factory/source
                // and all touched/open state; never make it fresh again.
                mark(nativeTrackWrapperSameIdentityRefresh);
                Object album=findTrackAlbum(track);
                Object priorAlbum=candidate.albumInstance==null
                    ?null:candidate.albumInstance.get();
                if(priorAlbum!=null && album!=null && priorAlbum!=album) {
                    existingSameWrapperConflict=true;
                    mark(nativeTrackWrapperIdentityConflict);
                    continue;
                }
                if(candidate.albumInstance==null && album!=null)
                    candidate.albumInstance=new WeakReference<>(album);
                if(album!=null)mark(trackWrapperAlbumLinks);
                return;
            }
            if(candidateTrack==track)sameTrackSibling=true;
        }
        if(wrapperBirthIdentityConflict && !existingSameWrapperConflict) {
            mark(nativeTrackWrapperIdentityConflict);
            return;
        }
        if (link==null) {
            if (nativeTrackSourceLinks.size()>=16) nativeTrackSourceLinks.remove(0);
            link=new NativeTrackSourceLink();
            link.track=new WeakReference<>(track);
            link.wrapper=new WeakReference<>(wrapper);
            nativeTrackSourceLinks.add(link);
            if(sameTrackSibling)mark(nativeTrackWrapperSameTrackParallel);
        }
        Object album=findTrackAlbum(track);
        link.albumInstance=album==null ? null : new WeakReference<>(album);
        if (album!=null) mark(trackWrapperAlbumLinks);
        link.creatorOnlyAtBirth=creatorOnlyAtBirth;
        link.descriptor=null;
        link.firstOpenDescriptorPin=null;
        link.factoryResult=null;
        link.sourceInstance=null;
        link.factorySourceIdentityBound=false;
        link.sourceOpened=false;
        link.sourceEverTouched=false;
        link.sourceReadAfterOpen=false;
        link.sourceAlbumReadAfterOpen=false;
        if(!creatorOnlyAtBirth)mark(nativeTrackWrapperLinks);
    }

    private MainSourceContinuationLink findMainSourceContinuation(Object continuation) {
        if (continuation==null) return null;
        for (int i=mainSourceContinuations.size()-1;i>=0;i--) {
            MainSourceContinuationLink link=mainSourceContinuations.get(i);
            if (link.continuation==null || link.continuation.get()==null) {
                mainSourceContinuations.remove(i);
                continue;
            }
            if (link.continuation.get()==continuation) return link;
        }
        return null;
    }

    synchronized void onNativeMainContinuationConstructed(Object continuation) {
        Object wrapper=currentScope(activeWrapperScopes);
        if (continuation==null || wrapper==null || !hasWrapperLink(wrapper)) return;
        MainSourceContinuationLink prior=findMainSourceContinuation(continuation);
        if (prior!=null) {
            if (prior.wrapper==null || prior.wrapper.get()!=wrapper) {
                prior.conflicted=true;
                prior.wrapper=null;
                mark(mainContinuationConflict);
            }
            return;
        }
        if (mainSourceContinuations.size()>=16) mainSourceContinuations.remove(0);
        MainSourceContinuationLink link=new MainSourceContinuationLink();
        link.continuation=new WeakReference<>(continuation);
        link.wrapper=new WeakReference<>(wrapper);
        mainSourceContinuations.add(link);
        mark(mainContinuationConstructed);
    }

    synchronized void enterNativeMainSourceRequest(Object wrapper,Object continuation) {
        Object scopedWrapper=wrapper;
        MainSourceContinuationLink link=findMainSourceContinuation(continuation);
        if (link!=null) {
            Object remembered=link.wrapper==null ? null : link.wrapper.get();
            if (link.conflicted || remembered==null) {
                scopedWrapper=null;
            } else if (wrapper==null) {
                // Signed RAa.invokeSuspend re-enters o.for with null wrapper,
                // and the SAME RAa continuation. No vendor fields are read.
                scopedWrapper=remembered;
                mark(mainContinuationRecovered);
            } else if (wrapper!=remembered) {
                scopedWrapper=null;
                link.conflicted=true;
                link.wrapper=null;
                mark(mainContinuationConflict);
            }
        }
        pushScope(activeWrapperScopes,scopedWrapper);
        mark(nativeMainSourceEnters);
        // Direct exact argument and recovered coroutine identity are distinct.
        if (scopedWrapper!=null && scopedWrapper==wrapper
                && hasWrapperLink(scopedWrapper))
            mark(wrapperMainSourceRequests);
    }

    void exitNativeMainSourceRequest() {
        popScope(activeWrapperScopes);
    }

    /**
     * The signed cA9.extends selection call is the exact TrackWrapper-bearing
     * caller of the original Player source setter. Keep that same wrapper in
     * scope while the vendor builds its source descriptor; this is distinct
     * from claiming that download2.o.for was entered.
     */
    synchronized void enterNativePlayerSourceSelection(Object wrapper) {
        enterNativePlayerSourceSelection(wrapper,null);
    }

    synchronized void enterNativePlayerSourceSelection(Object wrapper,Object playerSource) {
        Object scopedWrapper=wrapper;
        if(scopedWrapper==null || !hasWrapperLink(scopedWrapper))
            scopedWrapper=null;
        pushScope(activeWrapperScopes,scopedWrapper);
        pushScope(activePlayerSourceScopes,scopedWrapper==null?null:playerSource);
    }

    void exitNativePlayerSourceSelection() {
        popScope(activePlayerSourceScopes);
        popScope(activeWrapperScopes);
    }

    private synchronized boolean hasWrapperLink(Object wrapper) {
        return findByWrapper(wrapper)!=null;
    }

    /**
     * Runs only AFTER the signed iLb constructor completed under cA9's
     * original TrackWrapper source-selection scope. This is a structural
     * candidate, not an approved source, a current MediaItem or a ticket.
     */
    synchronized void onOriginalMediaSourceConstructed(Object source,Object item) {
        onOriginalMediaSourceConstructed(source,item,null,null);
    }
    synchronized void onOriginalMediaSourceConstructed(Object source,Object item,
            Object owner,Object configuration) {
        Object wrapper=currentScope(activeWrapperScopes);
        if(source==null || item==null || wrapper==null
                || findByWrapper(wrapper)==null)return;
        for(int i=originalMediaSourceItems.size()-1;i>=0;i--) {
            OriginalMediaSourceItemLink old=originalMediaSourceItems.get(i);
            Object oldSource=old.source.get(),oldItem=old.item.get();
            if(oldSource==null || oldItem==null || old.wrapper.get()==null) {
                originalMediaSourceItems.remove(i);
                continue;
            }
            if(oldSource==source || oldItem==item) {
                old.conflicted=true;
                mark(originalMediaItemConflicts);
                return; // multiple originals may never share a selection
            }
        }
        if(originalMediaSourceItems.size()>=16)return; // fail closed, no live eviction
        originalMediaSourceItems.add(new OriginalMediaSourceItemLink(
            source,item,wrapper,owner,configuration));
        mark(originalMediaItemAnchors);
    }

    /**
     * Passive identity diagnostic only. The original strict MediaItem == gate
     * below is unchanged even for a unique owner/config match. This reveals
     * whether the constructor and coroutine child share an exact caller
     * context without using equals(), IDs, values or leaked source details.
     */
    synchronized void onOriginalChildContextComparison(
            Object owner,Object configuration,Object item) {
        if(owner==null || configuration==null || item==null) {
            mark(childCallerContextUnavailable);
            return;
        }
        int exact=0,ownerOnly=0,configOnly=0;
        boolean sameItem=false;
        for(OriginalMediaSourceItemLink link:originalMediaSourceItems) {
            // Dead source/wrapper anchors never become valid witnesses.
            if(link.source.get()==null || link.wrapper.get()==null
                    || link.item.get()==null)continue;
            Object anchoredOwner=link.owner.get();
            Object anchoredConfig=link.configuration.get();
            if(anchoredOwner==null || anchoredConfig==null)continue;
            if(anchoredOwner==owner && anchoredConfig==configuration) {
                exact++;
                if(link.item.get()==item)sameItem=true;
            } else if(anchoredOwner==owner) ownerOnly++;
            else if(anchoredConfig==configuration) configOnly++;
        }
        if(exact>1) mark(childCallerPairAmbiguous);
        else if(exact==1)
            mark(sameItem?childCallerPairSameItem:childCallerPairDifferentItem);
        else if(ownerOnly>0)mark(childCallerOwnerOnly);
        else if(configOnly>0)mark(childCallerConfigOnly);
        else mark(childCallerNoMatch);
    }

    /**
     * MediaItem == across original iLb constructor and later lLb.if.
     * Returns the *actual iLb source object* too: caller MUST require == with
     * the source that the successful original Player setter accepted.
     */
    synchronized Object[] exactOriginalMediaItemCreator(Object item) {
        if(item==null) {
            mark(childNullItem);
            return null;
        }
        OriginalMediaSourceItemLink unique=null;
        boolean liveItem=false,expiredItem=false;
        for(OriginalMediaSourceItemLink candidate:originalMediaSourceItems) {
            Object stored=candidate.item.get();
            if(stored==null)expiredItem=true;
            else liveItem=true;
            if(stored!=item)continue; // no equals(), IDs or last-seen fallback
            if(unique!=null) {
                mark(childDuplicateItemAnchor);
                return null;
            }
            unique=candidate;
        }
        if(unique==null) {
            // Context only: a collected item cannot be attributed to this child.
            mark(liveItem?childLiveDifferentItem:
                expiredItem?childOnlyExpiredItems:childNoAnchors);
            return null;
        }
        return originalCreatorFromAnchor(unique);
    }

    private Object[] originalCreatorFromAnchor(OriginalMediaSourceItemLink unique) {
        if(unique.conflicted) {
            mark(childConflictedItemAnchor);
            return null;
        }
        Object wrapper=unique.wrapper.get(),source=unique.source.get();
        if(wrapper==null) {
            mark(childWeakWrapperLost);
            return null;
        }
        if(source==null) {
            mark(childWeakSourceLost);
            return null;
        }
        if(findByWrapper(wrapper)==null) {
            int live=0;
            for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
                if(link.wrapper!=null && link.wrapper.get()==wrapper
                        && link.track!=null && link.track.get()!=null)
                    live++;
            }
            mark(live>1?childWrapperLinkAmbiguous:childWrapperLinkMissing);
            return null;
        }
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator==null) {
            // The beta path still requires its own exact issuer/Track/Flow proof.
            mark(childOriginalCreatorRejected);
            creator=exactBetaCreatorWithoutAlbum(wrapper);
            if(creator==null) {
                mark(childBetaCreatorRejected);
                return null;
            }
        }
        return new Object[]{wrapper,creator[0],creator[1],source};
    }

    // Actual constructor argument must be the identical final source field.
    synchronized void onOriginalChildCoroutineConstructed(Object coroutine,
            Object argument,Object captured) {
        if(coroutine==null)return;
        for(int i=originalChildCaptures.size()-1;i>=0;i--) {
            OriginalChildCoroutineCapture prior=originalChildCaptures.get(i);
            Object instance=prior.coroutine.get();
            if(instance==null) {originalChildCaptures.remove(i);continue;}
            if(instance==coroutine) {prior.conflict=true;return;}
        }
        if(originalChildCaptures.size()>=32)return;
        boolean valid=argument!=null && argument==captured;
        OriginalChildCoroutineCapture witness=
            new OriginalChildCoroutineCapture(coroutine,valid?argument:null);
        witness.conflict=!valid;
        originalChildCaptures.add(witness);
    }

    synchronized void enterOriginalChildCoroutineResume(Object coroutine,Object captured) {
        OriginalChildCoroutineCapture witness=null;
        if(coroutine!=null && captured!=null) {
            for(OriginalChildCoroutineCapture prior:originalChildCaptures) {
                if(prior.coroutine.get()!=coroutine)continue;
                if(!prior.conflict && prior.source.get()==captured)witness=prior;
                break;
            }
        }
        ArrayList<OriginalChildCoroutineCapture> stack=activeOriginalChildSourceScopes.get();
        if(stack==null) {
            stack=new ArrayList<>();
            activeOriginalChildSourceScopes.set(stack);
        }
        stack.add(witness); // a null inner frame masks the outer frame
        mark(witness!=null?childCoroutineScopeMatch:childCoroutineScopeReject);
    }

    void exitOriginalChildCoroutineResume() {
        ArrayList<OriginalChildCoroutineCapture> stack=activeOriginalChildSourceScopes.get();
        if(stack==null)return;
        if(!stack.isEmpty())stack.remove(stack.size()-1);
        if(stack.isEmpty())activeOriginalChildSourceScopes.remove();
    }

    synchronized Object[] exactOriginalChildCoroutineCreator(Object item) {
        ArrayList<OriginalChildCoroutineCapture> stack=activeOriginalChildSourceScopes.get();
        if(stack==null || stack.isEmpty() || item==null)return null;
        OriginalChildCoroutineCapture witness=stack.get(stack.size()-1);
        if(witness==null || witness.conflict || witness.coroutine.get()==null)return null;
        Object source=witness.source.get();
        if(source==null)return null;
        OriginalMediaSourceItemLink unique=null;
        for(OriginalMediaSourceItemLink anchor:originalMediaSourceItems) {
            Object anchoredSource=anchor.source.get(),anchoredItem=anchor.item.get();
            if(anchoredItem==item && anchoredSource!=source)return null;
            if(anchoredSource!=source)continue;
            if(unique!=null || anchoredItem==null)return null;
            unique=anchor;
        }
        return unique==null?null:originalCreatorFromAnchor(unique);
    }

    /**
     * Pin the exact derived MediaItem delivered by the active original Child
     * callback. One coroutine can execute nested/sibling Child callbacks
     * before an outer Child returns, so retain a bounded weak tuple per item:
     * a sibling must not poison an already exact item. Reuse of one item by a
     * different wrapper/descriptor, or one descriptor across different
     * wrappers, remains fail-closed. The later Mode0 birth ledger still
     * rejects multiple same-Track/Source child callbacks/births as ambiguous.
     */
    private boolean recordExactOriginalChildMediaItem(Object item,Object wrapper,
            Object descriptor,Object source) {
        ArrayList<OriginalChildCoroutineCapture> stack=activeOriginalChildSourceScopes.get();
        if(stack==null || stack.isEmpty() || item==null || wrapper==null
                || descriptor==null || source==null)return false;
        OriginalChildCoroutineCapture witness=stack.get(stack.size()-1);
        if(witness==null || witness.conflict || witness.coroutine.get()==null
                || witness.source.get()!=source)return false;
        for(int i=witness.childMediaItems.size()-1;i>=0;i--) {
            OriginalChildMediaItemIdentity prior=witness.childMediaItems.get(i);
            Object priorItem=prior.item.get(),priorWrapper=prior.wrapper.get(),
                priorDescriptor=prior.descriptor.get();
            if(priorItem==null && priorWrapper==null && priorDescriptor==null) {
                witness.childMediaItems.remove(i);
                continue;
            }
            if(priorItem==item) {
                if(!prior.conflicted && priorWrapper==wrapper
                        && priorDescriptor==descriptor)return true;
                prior.conflicted=true;
                return false;
            }
            // A shared descriptor may serve sibling MediaItems under the same
            // exact wrapper/source. A descriptor crossing wrappers is not safe.
            if(priorDescriptor==descriptor && priorWrapper!=wrapper) {
                prior.conflicted=true;
                return false;
            }
        }
        if(witness.childIdentitySaturated
                || witness.childMediaItems.size()>=MAX_ORIGINAL_CHILD_MEDIAITEMS_PER_COROUTINE) {
            witness.childIdentitySaturated=true;
            return false;
        }
        witness.childMediaItems.add(
            new OriginalChildMediaItemIdentity(item,wrapper,descriptor));
        return true;
    }

    /**
     * BETA107: a signed Child callback can re-enter another same-source
     * coroutine before the outer Child returns. The exact weak tuple remains
     * owned by its coroutine, but lookup must search every currently-active
     * resume frame, not only the top frame. The top frame must still be a
     * valid scope for this exact source; null/foreign inner frames mask outer
     * frames. Exactly one item+wrapper+descriptor+source tuple is required.
     * Duplicate active captures and cross-source/identity conflicts fail closed.
     */
    private boolean hasExactOriginalChildMediaItem(Object item,Object wrapper,
            Object descriptor,Object source) {
        ArrayList<OriginalChildCoroutineCapture> stack=activeOriginalChildSourceScopes.get();
        if(stack==null || stack.isEmpty() || item==null || wrapper==null
                || descriptor==null || source==null)return false;
        OriginalChildCoroutineCapture active=stack.get(stack.size()-1);
        if(active==null || active.conflict || active.coroutine.get()==null
                || active.source.get()!=source)return false;
        int matches=0;
        boolean matchedTop=false;
        for(int i=0;i<stack.size();i++) {
            OriginalChildCoroutineCapture witness=stack.get(i);
            if(witness==null)continue;
            // Re-entrant invokeSuspend on the same coroutine pushes the same
            // witness more than once; it is still one identity owner.
            boolean duplicateFrame=false;
            for(int j=0;j<i;j++) {
                if(stack.get(j)==witness) {duplicateFrame=true;break;}
            }
            if(duplicateFrame)continue;
            Object frameSource=witness.source.get();
            for(OriginalChildMediaItemIdentity child:witness.childMediaItems) {
                if(child.item.get()!=item)continue;
                Object childWrapper=child.wrapper.get();
                Object childDescriptor=child.descriptor.get();
                if(witness.conflict || witness.coroutine.get()==null
                        || frameSource!=source || child.conflicted
                        || childWrapper!=wrapper || childDescriptor!=descriptor) {
                    mark(childCoroutineItemConflict);
                    return false;
                }
                matches++;
                if(witness==active)matchedTop=true;
            }
        }
        if(matches!=1) {
            mark(matches>1?childCoroutineItemAmbiguous:childCoroutineItemMissing);
            return false;
        }
        mark(matchedTop?childCoroutineItemExactCurrentScope:
            childCoroutineItemExactNestedScope);
        return true;
    }

    /**
     * Called BEFORE the unchanged original Child invocation, only after the
     * exact original setter/Album bridge returned SUCCESS. Carry this evidence
     * as a local value across that same invocation, never in a global cache.
     */
    synchronized OriginalChildCallProof pinExactOriginalChildCallProof(
            String verifiedBridge,Object item,Object descriptor,Object[] setter) {
        if(!"EXACT_SUCCESSFUL_SETTER_ALBUM".equals(verifiedBridge)
                || item==null || descriptor==null || setter==null
                || setter.length!=5 || !(setter[4] instanceof Long))return null;
        Object wrapper=setter[0],track=setter[1],album=setter[2],source=setter[3];
        long epoch=((Long)setter[4]).longValue();
        if(wrapper==null || track==null || album==null || source==null || epoch<0
                || source!=exactOriginalChildCoroutineSource()
                || !hasExactOriginalChildMediaItem(item,wrapper,descriptor,source)
                || sourceBatchTrace==null
                || !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    epoch,wrapper,track,album,source))
            return null;
        mark(childCallProofPinned);
        return new OriginalChildCallProof(
            item,wrapper,track,album,source,descriptor,epoch);
    }

    private boolean matchesExactOriginalChildCallProof(
            Object item,Object wrapper,Object track,Object albumOrToken,
            Object source,Object descriptor,long generation,
            OriginalChildCallProof proof) {
        if(proof==null)return false;
        boolean exact=proof.item==item && proof.wrapper==wrapper
            && proof.track==track && proof.albumOrToken==albumOrToken
            && proof.source==source && proof.descriptor==descriptor
            && proof.generation==generation && sourceBatchTrace!=null
            && sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                generation,wrapper,track,albumOrToken,source);
        mark(exact?childCallProofAccepted:childCallProofRejected);
        return exact;
    }

    synchronized boolean onOriginalChildCoroutineDescriptor(Object item,
            Object wrapper,Object descriptor) {
        Object[] creator=exactOriginalChildCoroutineCreator(item);
        if(creator==null || creator[0]!=wrapper || descriptor==null)return false;
        if(!bindOriginalDescriptor(wrapper,descriptor))return false;
        mark(childCoroutineDescriptorLinks);
        return true;
    }

    synchronized boolean onOriginalChildCoroutineDescriptor(Object item,
            Object wrapper,Object descriptor,Object playerSource) {
        Object[] creator=exactOriginalChildCoroutineCreator(item);
        if(creator==null || creator.length<4 || creator[0]!=wrapper
                || descriptor==null || playerSource==null || creator[3]!=playerSource)
            return false;
        if(!bindOriginalDescriptor(wrapper,descriptor,playerSource))return false;
        if(!recordExactOriginalChildMediaItem(item,wrapper,descriptor,playerSource))return false;
        noteExactChildContract(item,wrapper,descriptor,playerSource,creator[2]);
        mark(childCoroutineDescriptorLinks);
        return true;
    }

    /** Validated immutable child coroutine iLb source identity only. */
    synchronized Object exactOriginalChildCoroutineSource() {
        ArrayList<OriginalChildCoroutineCapture> scopes=activeOriginalChildSourceScopes.get();
        if(scopes==null || scopes.isEmpty())return null;
        OriginalChildCoroutineCapture frame=scopes.get(scopes.size()-1);
        return frame==null || frame.conflict || frame.coroutine.get()==null
            ?null:frame.source.get();
    }

    /**
     * The signed child receives an Of6 produced by another original method,
     * not the parent iLb constructor Of6. Only the exact immutable iLb
     * source + successful original Player setter + constructor owner/config
     * + creator-owned Track/Album-or-beta references can bridge it.
     * Never choose by title, latest playing item or inferred track ID.
     */
    synchronized boolean onOriginalChildSelectedSetterDescriptor(
            Object owner,Object configuration,Object item,Object source,
            Object wrapper,Object track,Object childAlbumOrBeta,Object descriptor,
            Object setterWrapper,Object setterTrack,Object setterAlbum,Object setterSource) {
        if(owner==null || configuration==null || item==null || source==null ||
                source!=exactOriginalChildCoroutineSource() ||
                wrapper==null || track==null || childAlbumOrBeta==null ||
                descriptor==null || setterWrapper!=wrapper || setterTrack!=track ||
                setterAlbum==null || setterSource!=source)return false;
        Object[] childCreator=exactOriginalChildCoroutineCreator(item);
        if(childCreator==null || childCreator.length<4 || childCreator[0]!=wrapper ||
                childCreator[1]!=track || childCreator[2]!=childAlbumOrBeta ||
                childCreator[3]!=source)return false;
        OriginalMediaSourceItemLink unique=null;
        for(OriginalMediaSourceItemLink candidate:originalMediaSourceItems) {
            if(candidate.source.get()!=source)continue;
            if(unique!=null)return false;
            unique=candidate;
        }
        // The Source anchor owns the original parent MediaItem. The Child
        // callback may carry a distinct derived MediaItem, pinned separately
        // in the active coroutine witness below.
        if(unique==null || unique.conflicted || unique.wrapper.get()!=wrapper ||
                unique.owner.get()!=owner || unique.configuration.get()!=configuration ||
                unique.item.get()==null)return false;
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.track==null || link.track.get()!=track)return false;
        Object[] creator=exactCreatorTrackAlbumOrBetaBeforeSourceSet(wrapper);
        if(creator==null || creator.length!=2 || creator[0]!=track ||
                creator[1]!=childAlbumOrBeta)return false;
        if(!bindOriginalDescriptor(wrapper,descriptor,source))return false;
        if(!recordExactOriginalChildMediaItem(item,wrapper,descriptor,source))return false;
        noteExactChildContract(item,wrapper,descriptor,source,childAlbumOrBeta);
        mark(childCoroutineDescriptorLinks);
        return true;
    }

    /**
     * Run after either direct Child Descriptor binding or the selected-setter
     * fallback. It joins the exact child creator token to the separate real
     * Album from the successful original setter tuple. Read-only only.
     */
    synchronized String onOriginalChildSetterAlbumBridge(
            Object owner,Object configuration,Object item,Object source,
            Object wrapper,Object track,Object childAlbumOrBeta,Object descriptor,
            Object setterWrapper,Object setterTrack,Object setterAlbum,Object setterSource) {
        if(sourceBatchTrace==null)return "SOURCE_BATCH_TRACE_UNAVAILABLE";
        if(owner==null || configuration==null)return "CHILD_OWNER_CONFIG_UNAVAILABLE";
        if(item==null || source==null || wrapper==null || track==null ||
                childAlbumOrBeta==null || descriptor==null)
            return "CHILD_CONTEXT_UNAVAILABLE";
        if(source!=exactOriginalChildCoroutineSource())return "CHILD_SOURCE_SCOPE_MISMATCH";
        if(setterWrapper!=wrapper || setterTrack!=track || setterAlbum==null ||
                setterSource!=source)return "SETTER_TUPLE_ARGUMENT_MISMATCH";
        Object[] childCreator=exactOriginalChildCoroutineCreator(item);
        if(childCreator==null || childCreator.length<4)return "CHILD_CREATOR_UNAVAILABLE";
        if(childCreator[0]!=wrapper || childCreator[1]!=track ||
                childCreator[2]!=childAlbumOrBeta || childCreator[3]!=source)
            return "CHILD_CREATOR_IDENTITY_MISMATCH";
        OriginalMediaSourceItemLink unique=null;
        for(OriginalMediaSourceItemLink candidate:originalMediaSourceItems) {
            if(candidate.source.get()!=source)continue;
            if(unique!=null)return "SOURCE_ANCHOR_AMBIGUOUS";
            unique=candidate;
        }
        if(unique==null)return "SOURCE_ANCHOR_UNAVAILABLE";
        if(unique.conflicted)return "SOURCE_ANCHOR_CONFLICT";
        if(unique.wrapper.get()!=wrapper)return "SOURCE_ANCHOR_WRAPPER_MISMATCH";
        if(unique.owner.get()!=owner)return "SOURCE_ANCHOR_OWNER_MISMATCH";
        if(unique.configuration.get()!=configuration)
            return "SOURCE_ANCHOR_CONFIGURATION_MISMATCH";
        if(unique.item.get()==null)return "SOURCE_ANCHOR_ITEM_WEAK_LOST";
        if(!hasExactOriginalChildMediaItem(item,wrapper,descriptor,source))
            return "CHILD_MEDIAITEM_IDENTITY_MISMATCH";
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.track==null || link.track.get()!=track ||
                link.playerSourceConflicted || link.playerSource==null ||
                link.playerSource.get()!=source || findByDescriptor(descriptor)!=link)
            return "TRACK_SOURCE_DESCRIPTOR_LINK_MISMATCH";
        return sourceBatchTrace.sourceSetterAlbumBridge(track,source,wrapper,descriptor,
            exactAlbumForLink(link),childAlbumOrBeta,setterWrapper,setterAlbum);
    }


    /**
     * At original mode-0 child creation, reject wrapper tokens masquerading
     * as the real Album, stale setter generations and speculative siblings.
     * This is identity evidence only, not queue/edition/decoder admission.
     */
    synchronized String classifyMode0OriginalSetterAtChild(
            Object item,Object descriptor,Object[] originalSetter) {
        return classifyMode0OriginalSetterAtChild(item,descriptor,originalSetter,null);
    }

    synchronized String classifyMode0OriginalSetterAtChild(
            Object item,Object descriptor,Object[] originalSetter,
            OriginalChildCallProof invocationProof) {
        if(item==null || descriptor==null)return "CHILD_ITEM_DESCRIPTOR_MISSING";
        if(originalSetter==null || originalSetter.length!=5)
            return "ORIGINAL_SETTER_GENERATION_MISSING";
        Object wrapper=originalSetter[0],track=originalSetter[1],
            album=originalSetter[2],source=originalSetter[3];
        if(!(originalSetter[4] instanceof Long)
                || ((Long)originalSetter[4]).longValue()<0)
            return "ORIGINAL_GENERATION_INVALID";
        if(wrapper==null || track==null || album==null || source==null)
            return "ORIGINAL_SETTER_TUPLE_INCOMPLETE";
        // The early #120 setter can contain an explicit wrapper token in
        // its Album slot. This does NOT turn the token into an Album: only
        // the independent original Track constructor may supply that object.
        Object realAlbum=findTrackAlbum(track);
        if(realAlbum==null || realAlbum==wrapper)
            return "REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING";
        if(album!=wrapper && album!=realAlbum)
            return "SETTER_ALBUM_NOT_REAL_TRACK_ALBUM";
        if(source!=exactOriginalChildCoroutineSource())
            return "COROUTINE_SOURCE_NOT_SELECTED_SETTER";
        Object[] creator=exactOriginalChildCoroutineCreator(item);
        if(creator==null || creator.length<4 || creator[0]!=wrapper
                || creator[1]!=track || creator[3]!=source)
            return "CHILD_CREATOR_NOT_SELECTED_SETTER";
        // Creator token is allowed only as a token, not as the real Album.
        if(creator[2]!=wrapper && creator[2]!=realAlbum)
            return "CHILD_CREATOR_ALBUM_TOKEN_CONFLICT";
        if(!matchesExactOriginalChildCallProof(item,wrapper,track,album,source,
                descriptor,((Long)originalSetter[4]).longValue(),invocationProof)
                && !hasExactOriginalChildMediaItem(item,wrapper,descriptor,source))
            return "CHILD_MEDIAITEM_IDENTITY_MISSING";
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=track || link.playerSource==null
                || link.playerSource.get()!=source)
            return "CHILD_DESCRIPTOR_SOURCE_NOT_EXACT";
        if(exactAlbumForLink(link)!=realAlbum)
            return "CHILD_DESCRIPTOR_REAL_ALBUM_MISSING";
        // Distinguish the successful original setter's explicit WRAPPER
        // TOKEN from the independently witnessed REAL Track constructor
        // Album. The historical #120 setter can never produce a real-Album
        // tuple when its actual recorded Album is the wrapper itself.
        // Requiring that impossible second tuple would discard the genuine
        // constructor reference established above. A real Album is STILL
        // NOT an issuer albumId, editionId, selected queue or S02/S08.
        if(sourceBatchTrace==null)
            return "SOURCE_SETTER_LEDGER_NOT_BOUND";
        boolean originalRealTuple=
            sourceBatchTrace.hasUniqueSuccessfulTuple(track,realAlbum,source);
        long originalGeneration=((Long)originalSetter[4]).longValue();
        if(album==wrapper) {
            if(!sourceBatchTrace.hasUniqueSuccessfulTuple(track,wrapper,source))
                return "SETTER_WRAPPER_TUPLE_NOT_SUCCESSFUL";
            // Replaying the same objects in a different Next/replay epoch
            // MUST NOT inherit a historically successful wrapper-token
            // setter. Demand the same epoch and original scoped wrapper.
            if(!sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    originalGeneration,wrapper,track,wrapper,source))
                return "SETTER_WRAPPER_TUPLE_GENERATION_MISMATCH";
            // A second real-Album setter for the SAME track/source is an
            // ambiguous epoch, not a way to silently upgrade token evidence.
            if(originalRealTuple)
                return "SETTER_TOKEN_AND_REAL_ALBUM_EPOCH_AMBIGUOUS";
            return "REAL_ALBUM_CONSTRUCTOR_WITH_SETTER_TOKEN_NO_EDITION_QUEUE";
        }
        if(!originalRealTuple)
            return "SUCCESSFUL_REAL_ALBUM_SOURCE_TUPLE_MISSING";
        if(!sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                originalGeneration,wrapper,track,realAlbum,source))
            return "SETTER_REAL_ALBUM_TUPLE_GENERATION_MISMATCH";
        return "TRACK_ALBUM_SOURCE_CHILD_ONLY_NO_EDITION_QUEUE";
    }

    /**
     * Links the already observed ORIGINAL Ir8 CC2$a factory to the prior
     * exact Track->descriptor->Exo factory product, if that product exists.
     * No equivalence is inferred when build order differs or only a wrapper
     * token has been observed. Never authorizes selected decoder/alternate.
     */
    synchronized String classifyMode0OriginalFactoryCandidate(
            Object descriptor,Object originalIr8Factory) {
        if(descriptor==null || originalIr8Factory==null)
            return "IR8_FACTORY_OR_DESCRIPTOR_MISSING";
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted)
            return "ORIGINAL_FACTORY_DESCRIPTOR_NOT_BOUND";
        if(link.track==null || link.track.get()==null
                || link.wrapper==null || link.wrapper.get()==null
                || link.playerSource==null || link.playerSource.get()==null)
            return "ORIGINAL_FACTORY_OWNER_WEAK_LOST";
        Object observed=link.factoryResult==null?null:link.factoryResult.get();
        if(observed==null)return "ORIGINAL_EXO_FACTORY_NOT_YET_OBSERVED";
        if(observed==originalIr8Factory)
            return "IR8_FACTORY_DIRECT_SAME_REFERENCE";
        try {
            if(NativeExoFactoryProductWitness.uniquelyReferencesNestedFactory(
                    observed,originalIr8Factory))
                return "IR8_FACTORY_UNIQUE_NESTED_IN_OUTER_EXO_FACTORY";
            return NativeExoFactoryProductWitness.referencesNestedFactory(
                    observed,originalIr8Factory)
                ?"IR8_FACTORY_NESTED_PATH_AMBIGUOUS"
                :"IR8_FACTORY_NOT_REACHABLE_FROM_OUTER";
        } catch(Throwable unavailable) {
            return "IR8_FACTORY_NESTED_REFLECTION_UNAVAILABLE";
        }
    }


    /**
     * At the actual first DataSource open, compare the exact original Ir8
     * factory retained at child birth with the nested factory that created
     * THIS exact DataSource from THIS descriptor's outer Exo factory.
     *
     * This is a read-only identity witness. It does not infer edition,
     * selected queue, grant, or permission to replace any source.
     */
    private String classifyMode0PreOpenChildFactorySourceChain(
            Mode0OriginalChildBirth chosen,NativeTrackSourceLink link,
            Object dataSource,Object outerFactory,Object nestedFactory) {
        if(sourceBatchTrace==null)
            return "MODE0_PREOPEN_CHAIN_SOURCE_BATCH_UNAVAILABLE";
        if(chosen==null || link==null || dataSource==null
                || outerFactory==null || nestedFactory==null)
            return "MODE0_PREOPEN_CHAIN_LINK_INCOMPLETE";
        Object wrapper=link.wrapper==null?null:link.wrapper.get();
        Object track=link.track==null?null:link.track.get();
        Object album=exactAlbumForLink(link);
        Object playerSource=link.playerSource==null?null:link.playerSource.get();
        Object descriptor=link.descriptor==null?null:link.descriptor.get();
        Object token=chosen.albumOrToken==null?null:chosen.albumOrToken.get();
        if(wrapper==null || track==null || album==null || playerSource==null
                || descriptor==null || token==null
                || chosen.wrapper.get()!=wrapper || chosen.track.get()!=track
                || chosen.source.get()!=playerSource
                || chosen.descriptor.get()!=descriptor)
            return "MODE0_PREOPEN_CHAIN_OWNER_LINK_NOT_EXACT";
        // This narrow fallback is only for a real publisher Album token.
        // Wrapper-token-only births remain on the older direct proof path.
        if(token!=album)
            return "MODE0_PREOPEN_CHAIN_CHILD_ALBUM_TOKEN_NOT_REAL_ALBUM";
        if(link.playerSourceConflicted || link.sourceInstance==null
                || link.sourceInstance.get()!=dataSource
                || !link.factorySourceIdentityBound)
            return "MODE0_PREOPEN_CHAIN_DATASOURCE_NOT_EXACT";
        if(link.factoryResult==null || link.factoryResult.get()!=outerFactory)
            return "MODE0_PREOPEN_CHAIN_OUTER_FACTORY_NOT_EXACT";
        return sourceBatchTrace.classifyMode0PreOpenChildFactorySourceChain(
            chosen.generation,wrapper,track,album,playerSource,descriptor,
            outerFactory,nestedFactory,dataSource);
    }

    synchronized String classifyMode0OriginalFactoryAtExactSourceOpen(
            Object source) {
        if(source==null)return "MODE0_FACTORY_SOURCE_OPEN_INSTANCE_MISSING";
        NativeTrackSourceLink link=findBySource(source);
        if(link==null)return "MODE0_FACTORY_SOURCE_LINK_MISSING";
        if(link.sourceInstance==null || link.sourceInstance.get()!=source
                || !link.factorySourceIdentityBound)
            return "MODE0_FACTORY_SOURCE_INSTANCE_NOT_EXACT";
        if(link.playerSourceConflicted)
            return "MODE0_FACTORY_SOURCE_PLAYER_SOURCE_CONFLICT";
        if(link.descriptor==null || link.descriptor.get()==null)
            return "MODE0_FACTORY_SOURCE_DESCRIPTOR_MISSING";
        if(link.factoryResult==null || link.factoryResult.get()==null)
            return "MODE0_FACTORY_SOURCE_OUTER_FACTORY_MISSING";
        if(link.wrapper==null || link.wrapper.get()==null
                || link.track==null || link.track.get()==null
                || link.playerSource==null || link.playerSource.get()==null)
            return "MODE0_FACTORY_SOURCE_OWNER_WEAK_LOST";

        Object descriptor=link.descriptor.get();
        Object wrapper=link.wrapper.get();
        Object track=link.track.get();
        Object playerSource=link.playerSource.get();
        Mode0OriginalChildBirth chosen=null;
        for(Mode0OriginalChildBirth birth:mode0OriginalChildBirths) {
            if(birth.descriptor.get()!=descriptor
                    || birth.wrapper.get()!=wrapper
                    || birth.track.get()!=track
                    || birth.source.get()!=playerSource)continue;
            if(chosen!=null)
                return "MODE0_FACTORY_SOURCE_CHILD_BIRTH_AMBIGUOUS";
            chosen=birth;
        }
        if(chosen==null)
            return "MODE0_FACTORY_SOURCE_CHILD_BIRTH_NOT_FOUND";
        if(chosen.generation!=mode0BirthGeneration)
            return "MODE0_FACTORY_SOURCE_CHILD_GENERATION_NOT_CURRENT";
        Object childFactory=chosen.originalFactory.get();
        Object token=chosen.albumOrToken.get();
        if(childFactory==null || token==null)
            return "MODE0_FACTORY_SOURCE_CHILD_FACTORY_WEAK_LOST";
        if(sourceBatchTrace==null
                || !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    chosen.generation,wrapper,track,token,playerSource))
            return "MODE0_FACTORY_SOURCE_CHILD_SETTER_EPOCH_REVOKED";

        Object outerFactory=link.factoryResult.get();
        Object[] nested=exactNestedFactoryForOpenedSource(
            source,outerFactory,link);
        if(nested==null || nested.length<2 || nested[0]==null
                || !"SAME_REF".equals(nested[1])) {
            String status=nested==null || nested.length<2
                ? "UNAVAILABLE" : (String)nested[1];
            if("CONFLICT".equals(status))
                return "MODE0_FACTORY_SOURCE_NESTED_FACTORY_CONFLICT";
            if("WEAK_LOST".equals(status))
                return "MODE0_FACTORY_SOURCE_NESTED_FACTORY_WEAK_LOST";
            if("BIRTH_REGISTRY_SATURATED".equals(status))
                return "MODE0_FACTORY_SOURCE_NESTED_FACTORY_REGISTRY_SATURATED";
            return "MODE0_FACTORY_SOURCE_NESTED_FACTORY_NOT_EXACT";
        }
        if(childFactory==nested[0])
            return "MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY";
        if(NativeExoFactoryProductWitness
                .uniquelyReferencesOriginalChildFactory(nested[0],childFactory))
            return "MODE0_CHILD_FACTORY_IS_UNIQUE_ACTIVE_NESTED_FACTORY_FIELD";
        String sourceChain=classifyMode0PreOpenChildFactorySourceChain(
            chosen,link,source,outerFactory,nested[0]);
        if("MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT"
                .equals(sourceChain))
            return "MODE0_CHILD_FACTORY_EXACT_DESCRIPTOR_NESTED_SOURCE_CHAIN";
        return "MODE0_CHILD_FACTORY_SOURCE_CHAIN_REJECTED_"+sourceChain;
    }

    // Original ChromaSync mode 1 returns a generic Object. Retain ONLY
    // returns already typed by the issuer loader as Of6, and compare by ==
    // against mode0's exact Of6. This is a bounded cross-mode reference
    // witness, NEVER evidence of selected queue, edition or audio.
    private final ArrayList<WeakReference<Object>> originalMode1Of6Returns=
        new ArrayList<>();
    synchronized void onOriginalMode1Of6Return(Object originalOf6) {
        if(originalOf6==null)return;
        for(int i=originalMode1Of6Returns.size()-1;i>=0;i--) {
            Object old=originalMode1Of6Returns.get(i).get();
            if(old==originalOf6)return;
            if(old==null)originalMode1Of6Returns.remove(i);
        }
        if(originalMode1Of6Returns.size()>=64)
            originalMode1Of6Returns.remove(0);
        originalMode1Of6Returns.add(new WeakReference<>(originalOf6));
    }
    synchronized String classifyOriginalMode1ReturnAtMode0(Object originalOf6) {
        if(originalOf6==null)return "MODE1_TO_MODE0_OF6_MISSING";
        if(originalMode1Of6Returns.isEmpty())
            return "MODE1_TO_MODE0_NO_ORIGINAL_OF6_RETURN";
        for(WeakReference<Object> ref:originalMode1Of6Returns)
            if(ref.get()==originalOf6)
                return "MODE1_TO_MODE0_SAME_OBJECT_REF_ONLY_NO_SELECTION";
        return "MODE1_TO_MODE0_OF6_REFERENCE_DIFFERENT";
    }

    // BETA105: retain bounded weak identity for every original mode-1 source
    // return, including the non-Of6 shape. A strict live PeriodID/SLOT_B read
    // may compare its active period Source by ==. This is diagnostic only:
    // it cannot select a child, grant audio, or change any source.
    private static final class Mode1SourceReturn {
        final WeakReference<Object> source;
        final boolean of6;
        boolean conflicted;
        Mode1SourceReturn(Object source,boolean of6) {
            this.source=new WeakReference<>(source);
            this.of6=of6;
        }
    }
    private final ArrayList<Mode1SourceReturn> originalMode1SourceReturns=
        new ArrayList<>();
    private boolean originalMode1SourceReturnsSaturated;

    synchronized void onOriginalMode1Return(Object original,boolean isOf6) {
        if(original==null)return;
        for(Mode1SourceReturn entry:originalMode1SourceReturns) {
            Object prior=entry.source.get();
            if(prior==original) {
                if(entry.of6!=isOf6)entry.conflicted=true;
                return;
            }
        }
        if(originalMode1SourceReturns.size()>=64) {
            originalMode1SourceReturnsSaturated=true;
            return;
        }
        originalMode1SourceReturns.add(new Mode1SourceReturn(original,isOf6));
        if(isOf6)onOriginalMode1Of6Return(original);
    }

    synchronized String classifyMode1CurrentPeriodSource(Object source) {
        if(source==null)return "MODE1_CURRENT_PERIOD_SOURCE_NULL";
        int live=0,matches=0;
        boolean weakLost=false,matchedOf6=false,matchedConflict=false;
        for(Mode1SourceReturn entry:originalMode1SourceReturns) {
            Object prior=entry.source.get();
            if(prior==null) {
                weakLost=true;
                continue;
            }
            live++;
            if(prior==source) {
                matches++;
                matchedOf6=entry.of6;
                matchedConflict=entry.conflicted;
            }
        }
        if(matches>1 || matchedConflict)return "MODE1_RETURN_IDENTITY_AMBIGUOUS";
        if(matches==1)
            return matchedOf6
                ?"MODE1_RETURN_SAME_CURRENT_PERIOD_SOURCE_OF6"
                :"MODE1_RETURN_SAME_CURRENT_PERIOD_SOURCE_NON_OF6";
        if(originalMode1SourceReturnsSaturated)
            return "MODE1_RETURN_HISTORY_SATURATED";
        if(live==0)
            return weakLost?"MODE1_RETURN_WEAK_HISTORY_LOST":"MODE1_RETURN_NOT_SEEN";
        return weakLost
            ?"MODE1_RETURN_OTHER_OR_WEAK_HISTORY_LOST"
            :"MODE1_RETURN_DIFFERENT_CURRENT_PERIOD_SOURCE";
    }

    /**
     * One weak, immutable, original Ir8/Of6/CC2$a candidate born at the
     * EXISTING #120 mode-0 callback. A source setter may be a prefetch:
     * storing a birth never selects it, opens it, or upgrades S02/S08.
     * Multiple distinct original child descriptors may exist for one
     * source epoch (prefetch); reject selection only when the CURRENT Track
     * and Source would match more than one live child.
     */
    static final class Mode0OriginalChildBirth {
        final long generation;
        final WeakReference<Object> child,item,derivedItem,descriptor,wrapper,track;
        final WeakReference<Object> source,originalFactory,albumOrToken;
        // Preserve the established fixture constructor for ordinary
        // parent-equals-derived cases. Real #120 may have two Of6 objects.
        Mode0OriginalChildBirth(long generation,Object child,Object item,
                Object descriptor,Object wrapper,Object track,Object source,
                Object originalFactory,Object albumOrToken) {
            this(generation,child,item,item,descriptor,wrapper,track,
                source,originalFactory,albumOrToken);
        }
        Mode0OriginalChildBirth(long generation,Object child,Object item,
                Object derivedItem,Object descriptor,Object wrapper,Object track,
                Object source,Object originalFactory,Object albumOrToken) {
            this.generation=generation;
            this.child=new WeakReference<>(child);
            this.item=new WeakReference<>(item);
            this.derivedItem=new WeakReference<>(derivedItem);
            this.descriptor=new WeakReference<>(descriptor);
            this.wrapper=new WeakReference<>(wrapper);
            this.track=new WeakReference<>(track);
            this.source=new WeakReference<>(source);
            this.originalFactory=new WeakReference<>(originalFactory);
            this.albumOrToken=new WeakReference<>(albumOrToken);
        }
    }
    /**
     * The child-coroutine ThreadLocal belongs ONLY to the synchronous
     * birth callback. At a later original MediaPeriod.prepare (possibly on a
     * different thread) that scope is already closed: re-reading it would
     * reject every genuine child. The successful birth is instead pinned
     * here as a bounded tuple of WEAK original Java references. All later
     * checks still require exact current setter generation, real Album Flow
     * and unchanged descriptor->Factory->Source lineage. No audio admission.
     */
    static boolean sameRetainedOriginalMode0ChildBirth(
            Mode0OriginalChildBirth birth,long epoch,Object child,
            Object item,Object descriptor,Object wrapper,Object track,
            Object source,Object originalFactory,Object token) {
        return sameRetainedOriginalMode0ChildBirth(birth,epoch,child,item,item,
            descriptor,wrapper,track,source,originalFactory,token);
    }

    static boolean sameRetainedOriginalMode0ChildBirth(
            Mode0OriginalChildBirth birth,long epoch,Object child,
            Object item,Object derivedItem,Object descriptor,Object wrapper,
            Object track,Object source,Object originalFactory,Object token) {
        return birth!=null && birth.generation==epoch && child!=null
            && item!=null && derivedItem!=null && descriptor!=null
            && wrapper!=null && track!=null && source!=null
            && originalFactory!=null && token!=null
            && birth.child.get()==child && birth.item.get()==item
            && birth.derivedItem.get()==derivedItem
            && birth.descriptor.get()==descriptor
            && birth.wrapper.get()==wrapper && birth.track.get()==track
            && birth.source.get()==source
            && birth.originalFactory.get()==originalFactory
            && birth.albumOrToken.get()==token;
    }

    private static final int MAX_MODE0_CHILD_BIRTHS=64;
    private final ArrayList<Mode0OriginalChildBirth> mode0OriginalChildBirths=
        new ArrayList<>();
    private long mode0BirthGeneration=-1;
    private boolean mode0BirthConflicted;


    synchronized OriginalChildCallProof pinA1513IdBOriginalChildCallProof(
            Object item,Object descriptor,Object[] setter) {
        return pinA1513IdBOriginalChildCallProof(item,descriptor,setter,null);
    }

    // A1-516: exact same ID-B proof gate, with a reason for each rejected
    // prerequisite. Diagnostics must never turn a failed reference gate into
    // an accepted ID or modify the original Child callback.
    private static void a1513IdBProofReason(String[] result,String reason) {
        if(result!=null&&result.length>0)result[0]=reason;
    }

    synchronized OriginalChildCallProof pinA1513IdBOriginalChildCallProof(
            Object item,Object descriptor,Object[] setter,String[] reason) {
        if(item==null||descriptor==null||setter==null||setter.length<5
                ||!(setter[4] instanceof Long)) {
            a1513IdBProofReason(reason,"CHILD_PROOF_INPUT_INCOMPLETE");return null;
        }
        Object wrapper=setter[0],track=setter[1],albumOrToken=setter[2],source=setter[3];
        long epoch=((Long)setter[4]).longValue();
        if(wrapper==null||track==null||albumOrToken==null||source==null||epoch<0L) {
            a1513IdBProofReason(reason,"HISTORICAL_SETTER_INPUT_INCOMPLETE");return null;
        }
        Object[] creator=exactOriginalChildCoroutineCreator(item);
        if(creator==null||creator.length<4||creator[0]!=wrapper||creator[1]!=track
                ||creator[3]!=source) {
            a1513IdBProofReason(reason,"CHILD_CREATOR_REFERENCE_NOT_EXACT");return null;
        }
        if(!hasExactOriginalChildMediaItem(item,wrapper,descriptor,source)) {
            a1513IdBProofReason(reason,"CHILD_MEDIAITEM_REFERENCE_NOT_EXACT");return null;
        }
        if(sourceBatchTrace==null
                ||!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(
                    epoch,wrapper,track,albumOrToken,source)) {
            a1513IdBProofReason(reason,"HISTORICAL_SETTER_TUPLE_NOT_EXACT");return null;
        }
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null||link.track==null||link.track.get()!=track||link.playerSourceConflicted
                ||link.playerSource==null||link.playerSource.get()!=source
                ||findByDescriptor(descriptor)!=link) {
            a1513IdBProofReason(reason,"TRACK_SOURCE_DESCRIPTOR_REFERENCE_NOT_EXACT");return null;
        }
        Object linkAlbum=exactAlbumForLink(link);
        if(linkAlbum==null) {
            a1513IdBProofReason(reason,"REAL_LINK_ALBUM_UNAVAILABLE");return null;
        }
        String idbAlbumBridge=sourceBatchTrace.sourceSetterAlbumBridgeForA1513IdB(
            epoch,track,source,wrapper,descriptor,linkAlbum,creator[2],wrapper,albumOrToken);
        boolean exactSameCtor="A1513_IDB_EXACT_SUCCESSFUL_SETTER_ALBUM".equals(idbAlbumBridge);
        boolean exactDistinctCtor="A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR"
            .equals(idbAlbumBridge);
        if(!exactSameCtor&&!exactDistinctCtor) {
            a1513IdBProofReason(reason,idbAlbumBridge);return null;
        }
        // A distinct ctor wrapper permits a provisional ID-B-only child
        // witness, NOT audio admission or an ID-B result. At selected Period
        // read the resolver must still prove every Factory/DataSource reference.
        a1513IdBProofReason(reason,exactDistinctCtor
            ?"PROVISIONAL_IDB_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR"
            :"EXACT_IDB_CHILD_CALL_PROOF");
        return new OriginalChildCallProof(item,wrapper,track,albumOrToken,source,descriptor,epoch);
    }

    /**
     * A1-522 ID-B only: the original Source constructor's parent MediaItem and
     * the authenticated Child invocation's item can be DISTINCT objects.
     * Require the exact Source, Wrapper, caller owner and configuration instead
     * of incorrectly requiring those two MediaItem references to be equal.
     * No value/title/time matches, audio admission or ID-A writes.
     */
    static String classifyA1522IdbSourceParent(
            Object source,Object wrapper,Object childCallItem,Object callerOwner,
            Object callerConfiguration,Object anchoredSource,Object anchoredWrapper,
            Object anchoredItem,Object anchoredOwner,Object anchoredConfiguration,
            boolean anchorConflicted) {
        if(source==null||wrapper==null||childCallItem==null
                ||callerOwner==null||callerConfiguration==null
                ||anchoredSource==null||anchoredWrapper==null||anchoredItem==null
                ||anchoredOwner==null||anchoredConfiguration==null)
            return "CHILD_BIRTH_SOURCE_PARENT_CONTEXT_INCOMPLETE";
        if(anchorConflicted)return "CHILD_BIRTH_SOURCE_PARENT_ANCHOR_CONFLICT";
        if(anchoredSource!=source)return "CHILD_BIRTH_SOURCE_PARENT_SOURCE_NOT_EXACT";
        if(anchoredWrapper!=wrapper)return "CHILD_BIRTH_SOURCE_PARENT_WRAPPER_NOT_EXACT";
        if(anchoredOwner!=callerOwner||anchoredConfiguration!=callerConfiguration)
            return "CHILD_BIRTH_SOURCE_PARENT_CALLER_CONTEXT_NOT_EXACT";
        return anchoredItem==childCallItem
            ?"CHILD_BIRTH_SOURCE_PARENT_SAME_ITEM_EXACT"
            :"CHILD_BIRTH_SOURCE_PARENT_DISTINCT_ITEM_EXACT";
    }

    synchronized String recordA1513IdBChildBirth(Object originalChild,Object parentItem,Object derivedMediaItem,
            Object descriptor,Object originalFactory,Object[] setter,OriginalChildCallProof proof,
            Object callerOwner,Object callerConfiguration) {
        if(originalChild==null||parentItem==null||derivedMediaItem==null||descriptor==null||originalFactory==null
                ||setter==null||setter.length<5||proof==null||!(setter[4] instanceof Long))
            return "CHILD_BIRTH_PROOF_OR_RETURN_INCOMPLETE";
        Object wrapper=proof.wrapper,track=proof.track,albumOrToken=proof.albumOrToken,source=proof.source;
        long epoch=proof.generation;
        if(proof.item!=parentItem||proof.descriptor!=descriptor||setter[0]!=wrapper||setter[1]!=track
                ||setter[2]!=albumOrToken||setter[3]!=source||((Long)setter[4]).longValue()!=epoch)
            return "CHILD_BIRTH_CALL_PROOF_REFERENCE_MISMATCH";
        if(sourceBatchTrace==null||!sourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration(epoch,wrapper,track,albumOrToken,source))
            return "CHILD_BIRTH_HISTORICAL_SETTER_TUPLE_NOT_EXACT";
        if(!hasExactOriginalChildMediaItem(parentItem,wrapper,descriptor,source))
            return "CHILD_BIRTH_PARENT_MEDIAITEM_NOT_EXACT";
        // Source owns its own original parent item. The Child invocation
        // carries a separately authenticated item (proof.item); storing the
        // latter as the Source parent made all 13 exact 100.16 Child births fail.
        OriginalMediaSourceItemLink parentLink=uniqueOriginalMediaSourceItemLink(wrapper,source);
        if(parentLink==null)return "CHILD_BIRTH_SOURCE_PARENT_ANCHOR_MISSING_OR_AMBIGUOUS";
        Object sourceParentItem=parentLink.item.get();
        String parentRelation=classifyA1522IdbSourceParent(
            source,wrapper,parentItem,callerOwner,callerConfiguration,
            parentLink.source.get(),parentLink.wrapper.get(),sourceParentItem,
            parentLink.owner.get(),parentLink.configuration.get(),parentLink.conflicted);
        if(!"CHILD_BIRTH_SOURCE_PARENT_SAME_ITEM_EXACT".equals(parentRelation)
                &&!"CHILD_BIRTH_SOURCE_PARENT_DISTINCT_ITEM_EXACT".equals(parentRelation))
            return parentRelation;
        String stored=a1513IdbReadOnlyWitness.recordChildBirth(
            originalChild,sourceParentItem,derivedMediaItem,descriptor,
            originalFactory,source,track,wrapper,albumOrToken,epoch,issuerClock.getAsLong());
        return "CHILD_BIRTH_STORED".equals(stored)
                &&"CHILD_BIRTH_SOURCE_PARENT_DISTINCT_ITEM_EXACT".equals(parentRelation)
            ?"CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT":stored;
    }

    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(
            Object child,Object item,Object descriptor,Object exactOriginalFactory,
            Object[] setter) {
        return rememberOriginalMode0ChildForLaterCurrentRead(
            child,item,item,descriptor,exactOriginalFactory,setter);
    }

    // Only the signed original Ir8 field reader supplies derivedChildItem to
    // this overload. All existing parent coroutine, Track, setter, source,
    // descriptor and Factory checks still authenticate that same original
    // birth; the derived ref is never accepted on its own as selection.
    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(
            Object child,Object item,Object derivedChildItem,Object descriptor,
            Object exactOriginalFactory,Object[] setter) {
        return rememberOriginalMode0ChildForLaterCurrentRead(
            child,item,derivedChildItem,descriptor,exactOriginalFactory,setter,null);
    }

    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(
            Object child,Object item,Object derivedChildItem,Object descriptor,
            Object exactOriginalFactory,Object[] setter,
            OriginalChildCallProof invocationProof) {
        if(child==null || item==null || derivedChildItem==null
                || descriptor==null || exactOriginalFactory==null
                || setter==null || setter.length!=5
                || !(setter[4] instanceof Long))
            return "MODE0_BIRTH_INCOMPLETE";
        long epoch=((Long)setter[4]).longValue();
        if(epoch<0)return "MODE0_BIRTH_INVALID_GENERATION";
        // Child callbacks may finish out of order across a Next/prefetch
        // race. Never let a superseded generation erase the NEWER live
        // generation's distinct Ir8 births.
        if(mode0BirthGeneration>=0 && epoch<mode0BirthGeneration)
            return "MODE0_BIRTH_SUPERSEDED_GENERATION";
        Object wrapper=setter[0],track=setter[1],albumOrToken=setter[2],
               source=setter[3];
        if(wrapper==null || track==null || albumOrToken==null || source==null)
            return "MODE0_BIRTH_SETTER_INCOMPLETE";
        if(epoch!=mode0BirthGeneration) {
            mode0BirthGeneration=epoch;
            mode0OriginalChildBirths.clear();
            mode0BirthConflicted=false;
        }
        if(mode0BirthConflicted)return "MODE0_BIRTH_GENERATION_AMBIGUOUS";
        if(source!=exactOriginalChildCoroutineSource())
            return "MODE0_BIRTH_COROUTINE_NOT_SETTER";
        Object[] creator=exactOriginalChildCoroutineCreator(item);
        if(creator==null || creator.length<4 || creator[0]!=wrapper
                || creator[1]!=track || creator[3]!=source)
            return "MODE0_BIRTH_CHILD_CREATOR_MISMATCH";
        // The signed #120 setter can carry wrapper itself as a token.
        // The independently constructed real Album is a DIFFERENT object:
        // accepting only (wrapper || albumOrToken) here discarded genuine
        // real Album children before their original Ir8 birth was recorded.
        Object realAlbum=findTrackAlbum(track);
        // Original #120 can create its Ir8 Child before Track construction
        // and Flow have linked the independently real Album to this Track.
        // Retain a strictly authenticated, immutable original birth *only*
        // when the issuer setter and Child creator both carry the same
        // wrapper token. This does NOT invent an Album or grant a source:
        // the later original prepare/Timeline/renderer gates must establish
        // the independent real Album and exact wrapper/Factory linkage.
        boolean realAlbumPresent=realAlbum!=null && realAlbum!=wrapper;
        if(!realAlbumPresent) {
            if(albumOrToken!=wrapper || creator[2]!=wrapper)
                return "MODE0_BIRTH_INDEPENDENT_REAL_ALBUM_MISSING";
        } else {
            if(albumOrToken!=wrapper && albumOrToken!=realAlbum)
                return "MODE0_BIRTH_SETTER_ALBUM_OR_TOKEN_CONFLICT";
            if(creator[2]!=wrapper && creator[2]!=realAlbum)
                return "MODE0_BIRTH_CHILD_CREATOR_ALBUM_CONFLICT";
        }
        Object[] linked=realAlbumPresent
            ?exactOriginalTrackAlbumForWrapper(wrapper):null;
        boolean albumFlowExact=realAlbumPresent && linked!=null
            && linked.length==2 && linked[0]==track && linked[1]==realAlbum;
        // A missing Flow join at birth stays pending; a contradictory
        // original Track/Album association is never accepted as pending.
        if(realAlbumPresent && linked!=null && !albumFlowExact)
            return "MODE0_BIRTH_REAL_ALBUM_WRAPPER_CONTINUITY_CONFLICT";
        if(!matchesExactOriginalChildCallProof(item,wrapper,track,albumOrToken,
                source,descriptor,epoch,invocationProof)
                && !hasExactOriginalChildMediaItem(item,wrapper,descriptor,source))
            return "MODE0_BIRTH_MEDIAITEM_NOT_PINNED";
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=track || link.playerSource==null
                || link.playerSource.get()!=source)
            return "MODE0_BIRTH_DESCRIPTOR_SOURCE_NOT_EXACT";
        // An identical Track/Source from a previous successful Next/replay
        // is not this child's original setter. Only the exact generation,
        // wrapper and actual token/Album stored by THAT setter may qualify.
        if(sourceBatchTrace==null
                || !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    epoch,wrapper,track,albumOrToken,source))
            return "MODE0_BIRTH_SUCCESSFUL_SETTER_GENERATION_MISMATCH";
        // Do not call another child "conflicting" merely because prefetch
        // spawned a sibling with its own descriptor. Remember ALL bounded
        // original references. A single descriptor or child reused with
        // different owners is a real conflict and invalidates this epoch.
        for(Mode0OriginalChildBirth old:mode0OriginalChildBirths) {
            Object oldChild=old.child.get(),oldDescriptor=old.descriptor.get();
            if(oldChild==null || oldDescriptor==null) {
                mode0BirthConflicted=true;
                return "MODE0_BIRTH_PRIOR_IDENTITY_EXPIRED";
            }
            if(oldChild!=child && oldDescriptor!=descriptor)continue;
            if(oldChild!=child || oldDescriptor!=descriptor
                    || old.item.get()!=item || old.derivedItem.get()!=derivedChildItem
                    || old.wrapper.get()!=wrapper
                    || old.track.get()!=track || old.source.get()!=source
                    || old.originalFactory.get()!=exactOriginalFactory
                    || old.albumOrToken.get()!=albumOrToken) {
                mode0BirthConflicted=true;
                return "MODE0_BIRTH_CHILD_DESCRIPTOR_REBOUND";
            }
            return "MODE0_BIRTH_SAME_CHILD_REOBSERVED";
        }
        if(mode0OriginalChildBirths.size()>=MAX_MODE0_CHILD_BIRTHS) {
            mode0BirthConflicted=true;
            return "MODE0_BIRTH_CAPACITY_SATURATED";
        }
        mode0OriginalChildBirths.add(new Mode0OriginalChildBirth(
            epoch,child,item,derivedChildItem,descriptor,wrapper,track,source,
            exactOriginalFactory,albumOrToken));
        return albumFlowExact
            ?"MODE0_BIRTH_EXACT_ORIGINAL_SOURCE_ONLY"
            :"MODE0_BIRTH_PENDING_REAL_ALBUM_FLOW_READ_ONLY";
    }

    /**
     * The same original publisher Timeline Of6 and native MediaSource Of6
     * were reference-equal BEFORE original period.prepare, with verified
     * original Player setter generation and exact p96 factory PeriodID.
     * Join that reference ONLY to an already captured mode0 original child
     * belonging to the same current Track/Source and original setter tuple.
     * No publisher albumId/edition, signed owner grant or decoded audio.
     */
    synchronized String classifyMode0OriginalChildAtCurrentTimelineItem(
            long epoch,Object track,Object originalAlbumOrToken,
            Object source,Object selectedOriginalOf6) {
        return classifyMode0OriginalChildAtCurrentTimelineItem(
            epoch,track,originalAlbumOrToken,source,selectedOriginalOf6,null);
    }

    synchronized String classifyMode0OriginalChildAtCurrentTimelineItem(
            long epoch,Object track,Object originalAlbumOrToken,
            Object source,Object selectedOriginalOf6,Object dataSource) {
        if(epoch<0 || track==null || originalAlbumOrToken==null
                || source==null || selectedOriginalOf6==null)
            return "MODE0_CURRENT_ITEM_ORIGINAL_TUPLE_INCOMPLETE";
        if(mode0BirthConflicted)return "MODE0_CURRENT_ITEM_CHILD_LEDGER_CONFLICT";
        if(epoch!=mode0BirthGeneration)
            return "MODE0_CURRENT_ITEM_SETTER_GENERATION_MISMATCH";
        Mode0OriginalChildBirth chosen=null;
        for(Mode0OriginalChildBirth birth:mode0OriginalChildBirths) {
            if(birth.generation!=epoch)
                return "MODE0_CURRENT_ITEM_MIXED_GENERATIONS";
            if(birth.track.get()==track && birth.source.get()==source) {
                if(chosen!=null)
                    return "MODE0_CURRENT_ITEM_PREFETCH_CHILD_AMBIGUOUS";
                chosen=birth;
            }
        }
        if(chosen==null)return "MODE0_CURRENT_ITEM_NO_ORIGINAL_CHILD";
        Object item=chosen.item.get(),wrapper=chosen.wrapper.get(),
            token=chosen.albumOrToken.get(),descriptor=chosen.descriptor.get();
        if(item==null || wrapper==null || token==null || descriptor==null
                || chosen.child.get()==null || chosen.originalFactory.get()==null)
            return "MODE0_CURRENT_ITEM_CHILD_WEAK_LOST";
        // The signed Ir8 can carry a DERIVED Of6 distinct from its parent.
        // Match only the authenticated returned Child's own Of6 with the
        // CURRENT Timeline object, never the parent or a prefetch sibling.
        if(chosen.derivedItem.get()!=selectedOriginalOf6)
            return "MODE0_CURRENT_ITEM_SELECTED_OF6_NOT_ORIGINAL_CHILD";
        if(token!=originalAlbumOrToken)
            return "MODE0_CURRENT_ITEM_ORIGINAL_SETTER_TOKEN_CHANGED";
        if(sourceBatchTrace==null
                || !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    epoch,wrapper,track,token,source))
            return "MODE0_CURRENT_ITEM_ORIGINAL_SETTER_REVOKED";
        Object realAlbum=findTrackAlbum(track);
        Object[] original=exactOriginalTrackAlbumForWrapper(wrapper);
        if(original==null || original.length!=2 || original[0]!=track
                || original[1]==null || original[1]==wrapper
                || realAlbum!=null && realAlbum!=original[1]
                || token!=wrapper && token!=original[1])
            return "MODE0_CURRENT_ITEM_REAL_ALBUM_FLOW_NOT_ATTESTED";
        if(realAlbum==null) {
            // A missing late Track->Album Flow observation is acceptable
            // only when the exact original creator birth still proves this
            // same Track+real Album+Source under the current successful setter.
            WrapperBirth birth=exactFlowCreatorBirthForLiveSource(wrapper);
            if(birth==null || birth.creatorTrack==null || birth.albumAtBirth==null
                    || birth.creatorTrack.get()!=track
                    || birth.albumAtBirth.get()!=original[1])
                return "MODE0_CURRENT_ITEM_REAL_ALBUM_FLOW_NOT_ATTESTED";
        }
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=track || link.playerSource==null
                || link.playerSource.get()!=source)
            return "MODE0_CURRENT_ITEM_DESCRIPTOR_SOURCE_REBOUND";
        // A retained birth was originally admitted only after the real
        // original child-coroutine frame authenticated its item/descriptor.
        // That ThreadLocal cannot be required again at original prepare.
        // Recheck the COMPLETE immutable weak birth tuple here instead.
        if(!sameRetainedOriginalMode0ChildBirth(chosen,epoch,
                chosen.child.get(),item,selectedOriginalOf6,descriptor,
                wrapper,track,source,chosen.originalFactory.get(),token))
            return "MODE0_CURRENT_ITEM_CHILD_BIRTH_SNAPSHOT_REVOKED";
        // Require the SAME #120 original factory product relationship; a
        // selected MediaItem ref alone can still be an unrelated child.
        Object outer=link.factoryResult==null?null:link.factoryResult.get();
        Object factory=chosen.originalFactory.get();
        if(outer==null || factory==null)
            return "MODE0_CURRENT_ITEM_EXO_FACTORY_NOT_YET_PROVEN";
        boolean exactFactoryLink=outer==factory;
        if(!exactFactoryLink) {
            try {
                exactFactoryLink=NativeExoFactoryProductWitness
                    .uniquelyReferencesNestedFactory(outer,factory);
            } catch(Throwable ignored) {
                return "MODE0_CURRENT_ITEM_FACTORY_REFLECTION_UNAVAILABLE";
            }
        }
        if(!exactFactoryLink) {
            if(dataSource==null)
                return "MODE0_CURRENT_ITEM_FACTORY_NOT_UNIQUE_OR_REBOUND";
            Object[] nested=exactNestedFactoryForOpenedSource(dataSource,outer,link);
            if(nested==null || nested.length<2 || nested[0]==null
                    || !"SAME_REF".equals(nested[1]))
                return "MODE0_CURRENT_ITEM_FACTORY_NOT_UNIQUE_OR_REBOUND";
            String sourceChain=classifyMode0PreOpenChildFactorySourceChain(
                chosen,link,dataSource,outer,nested[0]);
            if(!"MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT"
                    .equals(sourceChain))
                return "MODE0_CURRENT_ITEM_FACTORY_NOT_UNIQUE_OR_REBOUND";
        }
        return "MODE0_CURRENT_ITEM_EXACT_CHILD_FACTORY_SELECTED_OF6_NO_ISSUER_EDITION";
    }

    /**
     * Real original #120 MediaPeriod BEFORE prepare. The native source setter
     * AND this period have already matched by reference in the existing
     * NativeRendererStreamEvidence code; do not infer current selected queue
     * from a prefetch source. Return finite private status, never a grant.
     */
    synchronized String classifyMode0BirthAtOriginalPeriodPrepare(
            long epoch,Object originalTrack,Object originalAlbumOrToken,
            Object originalSource,Object originalPeriod,Object dataSourceCandidate) {
        if(epoch<0 || originalTrack==null || originalAlbumOrToken==null
                || originalSource==null || originalPeriod==null)
            return "MODE0_PREPARE_ORIGINAL_TUPLE_INCOMPLETE";
        if(mode0BirthConflicted)return "MODE0_PREPARE_BIRTH_CONFLICTED";
        if(mode0OriginalChildBirths.isEmpty())
            return "MODE0_PREPARE_NO_CHILD_BIRTH";
        if(epoch!=mode0BirthGeneration)
            return "MODE0_PREPARE_SETTER_GENERATION_CHANGED";
        Mode0OriginalChildBirth chosen=null;
        int n=0;
        for(Mode0OriginalChildBirth birth:mode0OriginalChildBirths) {
            if(birth.generation!=epoch)
                return "MODE0_PREPARE_MIXED_BIRTH_GENERATION";
            if(birth.track.get()==originalTrack
                    && birth.source.get()==originalSource) {
                if(++n>1)return "MODE0_PREPARE_SIBLING_CHILD_AMBIGUOUS";
                chosen=birth;
            }
        }
        if(chosen==null)return "MODE0_PREPARE_NO_CHILD_FOR_SETTER_SOURCE";
        Object wrapper=chosen.wrapper.get(),desc=chosen.descriptor.get(),
               factory=chosen.originalFactory.get(),token=chosen.albumOrToken.get();
        if(wrapper==null || desc==null || factory==null || token==null
                || chosen.child.get()==null || chosen.item.get()==null
                || chosen.derivedItem.get()==null)
            return "MODE0_PREPARE_CHILD_IDENTITY_WEAK_LOST";
        if(token!=originalAlbumOrToken)
            return "MODE0_PREPARE_SETTER_ALBUM_TOKEN_CHANGED";
        // Birth was originally admitted only at a successful source setter.
        // Confirm the SAME immutable generation is still successful now;
        // a rejected/rebound setter must revoke the historical child.
        if(sourceBatchTrace==null ||
                !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    epoch,wrapper,originalTrack,token,originalSource))
            return "MODE0_PREPARE_ORIGINAL_SETTER_EPOCH_REVOKED";
        Object realAlbum=findTrackAlbum(originalTrack);
        if(realAlbum==null || realAlbum==wrapper)
            return "MODE0_PREPARE_INDEPENDENT_REAL_ALBUM_MISSING";
        if(token!=wrapper && token!=realAlbum)
            return "MODE0_PREPARE_ALBUM_NOT_ORIGINAL";
        Object[] real=exactOriginalTrackAlbumForWrapper(wrapper);
        if(real==null || real.length!=2 || real[0]!=originalTrack
                || real[1]!=realAlbum)
            return "MODE0_PREPARE_REAL_ALBUM_NO_WRAPPER_CONTINUITY";
        NativeTrackSourceLink link=findByDescriptor(desc);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=originalTrack || link.playerSource==null
                || link.playerSource.get()!=originalSource)
            return "MODE0_PREPARE_DESCRIPTOR_SOURCE_CHANGED";
        Object outer=link.factoryResult==null?null:link.factoryResult.get();
        if(outer==null)return "MODE0_PREPARE_OUTER_FACTORY_UNAVAILABLE";
        if(outer!=factory) {
            try {
                if(!NativeExoFactoryProductWitness.uniquelyReferencesNestedFactory(
                        outer,factory))
                    return "MODE0_PREPARE_INNER_FACTORY_NOT_UNIQUE";
            } catch(Throwable ignored) {
                return "MODE0_PREPARE_FACTORY_REFLECTION_UNAVAILABLE";
            }
        }
        // Exo factory may create a DataSource later than the period. A
        // missing candidate is ordinary incomplete evidence, not an opening.
        if(dataSourceCandidate==null)
            return "MODE0_PREPARE_SOURCE_FACTORY_ONLY_NO_DATASOURCE";
        if(link.sourceInstance==null
                || link.sourceInstance.get()!=dataSourceCandidate
                || !link.factorySourceIdentityBound)
            return "MODE0_PREPARE_DATASOURCE_NOT_EXACT_FACTORY_PRODUCT";
        return token==wrapper
            ?"MODE0_PREPARE_FACTORY_DATASOURCE_REAL_ALBUM_TOKEN_NO_EDITION_QUEUE"
            :"MODE0_PREPARE_FACTORY_DATASOURCE_REAL_ALBUM_NO_EDITION_QUEUE";
    }

    /**
     * Call ONLY from the already guarded original state=STARTED, track-type
     * audio -4 live SLOT_B / same PlaybackInfo PeriodID renderer read. This
     * retrospective proof can distinguish a prefetched Ir8 from the now
     * selected original source. It is intentionally TOO LATE to authorize
     * a source switch for an already active decoder.
     */
    synchronized String classifyMode0BirthAtCurrentRendererRead(
            Object originalTrack,Object originalAlbum,Object originalSource,
            long liveSetterGeneration) {
        if(mode0OriginalChildBirths.isEmpty())return null;
        if(mode0BirthConflicted)return "MODE0_LATE_BIRTH_CONFLICTED";
        if(liveSetterGeneration!=mode0BirthGeneration)
            return "MODE0_LATE_SETTER_GENERATION_CHANGED";
        if(originalTrack==null || originalAlbum==null || originalSource==null)
            return "MODE0_LATE_CURRENT_SOURCE_MISSING";
        Mode0OriginalChildBirth b=null;
        int candidateCount=0;
        for(Mode0OriginalChildBirth birth:mode0OriginalChildBirths) {
            if(birth.generation!=liveSetterGeneration)
                return "MODE0_LATE_BIRTH_GENERATION_MIXED";
            if(birth.track.get()==originalTrack
                    && birth.source.get()==originalSource) {
                candidateCount++;
                if(candidateCount>1)return "MODE0_LATE_MULTIPLE_CHILDREN_FOR_SELECTED_SOURCE";
                b=birth;
            }
        }
        if(b==null)return "MODE0_LATE_CURRENT_SOURCE_NOT_MODE0_CHILD";
        Object wrapper=b.wrapper.get(),descriptor=b.descriptor.get(),
               factory=b.originalFactory.get(),token=b.albumOrToken.get();
        if(wrapper==null || descriptor==null || factory==null || token==null
                || b.child.get()==null || b.item.get()==null)
            return "MODE0_LATE_CHILD_IDENTITY_WEAK_LOST";
        if(sourceBatchTrace==null ||
                !sourceBatchTrace.hasCurrentSuccessfulTupleInSetterGeneration(
                    liveSetterGeneration,wrapper,originalTrack,token,originalSource))
            return "MODE0_LATE_ORIGINAL_SETTER_EPOCH_REVOKED";
        Object[] real=exactOriginalTrackAlbumForWrapper(wrapper);
        if(real==null || real.length!=2 || real[0]!=originalTrack
                || real[1]!=originalAlbum)
            return "MODE0_LATE_REAL_TRACK_ALBUM_NOT_LINKED";
        // A replayed/reused Track may carry a historical birth Album. Do
        // not call it the CURRENT Album merely because refs match the old
        // setter: demand the independent present Track->Album association.
        if(findTrackAlbum(originalTrack)!=originalAlbum)
            return "MODE0_LATE_REUSED_TRACK_ALBUM_NOT_CURRENT";
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted || link.wrapper==null
                || link.wrapper.get()!=wrapper || link.track==null
                || link.track.get()!=originalTrack || link.playerSource==null
                || link.playerSource.get()!=originalSource)
            return "MODE0_LATE_CHILD_DESCRIPTOR_REBOUND";
        // Token in the original successful setter is not a real Album.
        // Require independent current Flow pairing even if the token matches.
        if(token!=wrapper && token!=originalAlbum)
            return "MODE0_LATE_SETTER_ALBUM_TOKEN_CONFLICT";
        Object produced=link.factoryResult==null?null:link.factoryResult.get();
        if(produced==null)return "MODE0_LATE_EXO_FACTORY_NOT_OBSERVED";
        // The signed 2025 c.for returns OUTER Or2$a, whereas Ir8 owns the
        // INNER CC2$a. Comparing them directly would ALWAYS reject a
        // legitimate two-layer factory. Follow only the same bounded exact
        // nested-object identity helper already used by the source witness.
        boolean same=produced==factory;
        if(!same) {
            try {
                same=NativeExoFactoryProductWitness
                    .uniquelyReferencesNestedFactory(produced,factory);
                if(!same && NativeExoFactoryProductWitness
                        .referencesNestedFactory(produced,factory))
                    return "MODE0_LATE_NESTED_FACTORY_AMBIGUOUS";
            } catch(Throwable unavailable) {
                return "MODE0_LATE_NESTED_FACTORY_REFLECTION_UNAVAILABLE";
            }
        }
        if(!same)return "MODE0_LATE_INNER_FACTORY_NOT_IN_OUTER";
        return token==wrapper
            ?"MODE0_LATE_CURRENT_NESTED_FACTORY_REAL_ALBUM_TOKEN_NO_EDITION"
            :"MODE0_LATE_CURRENT_NESTED_FACTORY_REAL_ALBUM_NO_EDITION";
    }

    synchronized void onOriginalChildHookRegistered() {
        mark(originalChildHookRegistered);
    }
    synchronized void onOriginalChildEntered() {
        mark(originalChildEntered);
    }
    synchronized void onOriginalChildCreatorMatch(boolean matched) {
        mark(matched?originalChildCreatorMatched:originalChildCreatorMissing);
    }
    synchronized void onOriginalChildSetterMatch(boolean matched) {
        mark(matched?originalChildSetterMatched:originalChildSetterMissing);
    }
    synchronized void onOriginalChildSetterSourceDifferent() {
        mark(originalChildSetterSourceDifferent);
    }

    /** Only the exact original iLb MediaItem matched by == may bind QAa. */
    synchronized boolean onOriginalMediaItemDescriptor(Object item,
            Object wrapper,Object descriptor) {
        Object[] creator=exactOriginalMediaItemCreator(item);
        if(creator==null || creator[0]!=wrapper || descriptor==null)return false;
        return bindOriginalDescriptor(wrapper,descriptor);
    }

    synchronized boolean onOriginalMediaItemDescriptor(Object item,
            Object wrapper,Object descriptor,Object playerSource) {
        Object[] creator=exactOriginalMediaItemCreator(item);
        if(creator==null || creator.length<4 || creator[0]!=wrapper
                || descriptor==null || playerSource==null || creator[3]!=playerSource)
            return false;
        if(!bindOriginalDescriptor(wrapper,descriptor,playerSource))return false;
        noteExactChildContract(item,wrapper,descriptor,playerSource,creator[2]);
        return true;
    }

    /** BETA59: bridge thread-local builder gap only by exact same descriptor ref. */
    private void noteExactChildContract(Object item,Object wrapper,Object descriptor,
            Object source,Object albumOrToken) {
        if(sourceBatchTrace==null || item==null || descriptor==null || source==null)return;
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.playerSourceConflicted || link.playerSource==null
                || link.playerSource.get()!=source || findByDescriptor(descriptor)!=link
                || link.track==null)return;
        Object track=link.track.get();
        if(track==null)return;
        boolean actualBuilderRef=false;
        for(WeakReference<Object> observed:nativeDescriptors)
            if(observed.get()==descriptor) {actualBuilderRef=true;break;}
        Object parentItem=null;
        int anchors=0;
        for(OriginalMediaSourceItemLink anchor:originalMediaSourceItems)
            if(!anchor.conflicted && anchor.source.get()==source && anchor.wrapper.get()==wrapper) {
                anchors++;parentItem=anchor.item.get();
            }
        NativeSourceBatchTrace.ItemRelation itemRelation=anchors!=1 || parentItem==null
            ?NativeSourceBatchTrace.ItemRelation.UNRESOLVED:parentItem==item
            ?NativeSourceBatchTrace.ItemRelation.SAME_PARENT_ITEM
            :NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM;
        Object selectedAlbum=exactAlbumForLink(link);
        NativeSourceBatchTrace.AlbumScope scope=albumOrToken==wrapper
            ?NativeSourceBatchTrace.AlbumScope.WRAPPER_TOKEN_ONLY
            :albumOrToken!=null && selectedAlbum==albumOrToken
            ?NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF
            :NativeSourceBatchTrace.AlbumScope.UNRESOLVED;
        WrapperBirth birth=uniqueOriginalCreatorBirth(wrapper);
        NativeSourceBatchTrace.IdOrigin origin=birth==null || birth.conflicted
            ?NativeSourceBatchTrace.IdOrigin.UNKNOWN:birth.candidateOrigin;
        // NAV86: independent exact Source / Album observer. No gate, routing,
        // new hook, byte access or promotion to the active renderer.
        WrapperBirth sourceBoundChildBirth=exactFlowCreatorBirthForLiveSource(wrapper);
        boolean exactChildTrackAlbumBirth=sourceBoundChildBirth!=null
            && sourceBoundChildBirth.creatorTrack.get()==track
            && sourceBoundChildBirth.albumAtBirth.get()==selectedAlbum;
        // The signed #120 setter may store WRAPPER as the Album token,
        // so the normal Track+realAlbum+Source ledger does not exist.
        // Observe the actual independent Flow Album only in this strict
        // original child/source scope. Never promote it to S02/S08, semantic
        // albumId/editionId, selected queue or alternate bytes.
        sourceBatchTrace.observeCurrentOriginalTokenIndependentAlbumAtChild(
            wrapper,track,selectedAlbum,source,descriptor,
            exactChildTrackAlbumBirth && hasExactOriginalChildMediaItem(
                item,wrapper,descriptor,source));
        sourceBatchTrace.sourceScopedChild(track,source,selectedAlbum,
            albumOrToken,wrapper,actualBuilderRef,descriptor,exactChildTrackAlbumBirth);
        sourceBatchTrace.exactChild(track,selectedAlbum,source,descriptor,
            actualBuilderRef,itemRelation,scope,origin);
        sourceBatchTrace.exactDescriptorChild(track,selectedAlbum,source,wrapper,descriptor);
        // The signed constructor may have received a *different* TrackWrapper
        // from the selected child. Resolve both historical creator and strict
        // Flow/Track/Album links independently; never infer equivalence from ID.
        Object ctorWrapper=sourceBatchTrace.constructorWrapperFor(descriptor);
        if(ctorWrapper!=null) {
            // Trace only existing weak births for the already validated exact
            // selected child. This cannot grant, bind or change playback.
            WrapperBirth ctorBirth=uniqueWrapperBirth(ctorWrapper);
            WrapperBirth childBirth=uniqueWrapperBirth(wrapper);
            String ctorScope=birthScopeCategory(ctorBirth),
                ctorOwner=birthCreatorCategory(ctorBirth),
                ctorTrack=birthTrackCategory(ctorBirth,track),
                ctorFlowStatus=birthLaterFlowCategory(ctorBirth),
                childScope=birthScopeCategory(childBirth),
                childOwner=birthCreatorCategory(childBirth),
                childTrack=birthTrackCategory(childBirth,track),
                childFlow=birthLaterFlowCategory(childBirth),
                pair=birthPairCategory(ctorBirth,childBirth);
            // Capture the exact scoped original child independent of a reused
            // Track spanning multiple setter epochs. No stage is promoted.
            sourceBatchTrace.scopedCtorChildBirth(track,source,wrapper,descriptor,
                ctorScope,ctorOwner,ctorTrack,ctorFlowStatus,
                childScope,childOwner,childTrack,childFlow,pair);
            sourceBatchTrace.exactCtorChildBirth(track,selectedAlbum,source,
                ctorScope,ctorOwner,ctorTrack,ctorFlowStatus,
                childScope,childOwner,childTrack,childFlow,pair);
            Object[] ctorCreator=exactCreatorTrackAlbumBeforeSourceSet(ctorWrapper);
            Object[] ctorFlow=exactOriginalTrackAlbumForWrapper(ctorWrapper);
            Object selectedLinkAlbum=selectedAlbum;
            int flowReason=classifyNativeTrackAlbumForWrapper(ctorWrapper);
            sourceBatchTrace.exactCtorLineage(track,selectedAlbum,source,descriptor,
                ctorCreator==null?null:ctorCreator[0],
                ctorCreator==null?null:ctorCreator[1],
                ctorFlow==null?null:ctorFlow[0],
                ctorFlow==null?null:ctorFlow[1],
                selectedLinkAlbum,flowReason);
        }
    }

    private boolean bindOriginalDescriptor(Object wrapper,Object descriptor) {
        return bindOriginalDescriptor(wrapper,descriptor,null);
    }

    private boolean bindOriginalDescriptor(Object wrapper,Object descriptor,Object playerSource) {
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.factoryResult!=null || link.sourceInstance!=null
                || link.descriptor!=null && link.descriptor.get()!=descriptor)
            return false;
        if(link.descriptor==null) {
            link.descriptor=new WeakReference<>(descriptor);
            mark(wrapperDescriptorLinks);
            if(link.albumInstance!=null && link.albumInstance.get()!=null)
                mark(trackDescriptorAlbumLinks);
        }
        if(playerSource!=null && !bindDescriptorPlayerSource(link,playerSource))
            return false;
        mark(originalMediaItemDescriptors);
        if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
            NativeSourceBatchTrace.BuilderCause.CHILD_DESCRIPTOR_EXACT_BOUND);
        if(playerSource!=null)traceStage(
            NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,link);
        return true;
    }

    private boolean bindDescriptorPlayerSource(NativeTrackSourceLink link,Object playerSource) {
        if(link==null || playerSource==null || link.playerSourceConflicted)return false;
        if(link.playerSource!=null) {
            Object prior=link.playerSource.get();
            if(prior==null || prior!=playerSource) {
                link.playerSourceConflicted=true;
                mark(descriptorPlayerSourceConflict);
                return false;
            }
            mark(descriptorPlayerSourceBound);
            return true;
        }
        link.playerSource=new WeakReference<>(playerSource);
        mark(descriptorPlayerSourceBound);
        return true;
    }

    synchronized void onNativeExoDescriptorBuiltForCurrentWrapper(Object descriptor) {
        Object wrapper=currentScope(activeWrapperScopes);
        Object playerSource=currentScope(activePlayerSourceScopes);
        if(descriptor==null) {
            if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                NativeSourceBatchTrace.BuilderCause.NULL_DESCRIPTOR);
            return;
        }
        if(wrapper==null) {
            if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                NativeSourceBatchTrace.BuilderCause.NO_WRAPPER_SCOPE);
            return;
        }
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null) {
            if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                NativeSourceBatchTrace.BuilderCause.NO_WRAPPER_LINK);
            return;
        }
        if(sourceBatchTrace!=null && playerSource==null)sourceBatchTrace.builderCause(
            NativeSourceBatchTrace.BuilderCause.SOURCE_SCOPE_MISSING);
        {
            Object priorDescriptor=link.descriptor==null?null:link.descriptor.get();
            boolean descriptorChanged=priorDescriptor!=descriptor;
            // Re-observing the identical descriptor is not a new generation.
            // Do not erase a sibling worker's pending first-open witness.
            if(!descriptorChanged) {
                if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                    NativeSourceBatchTrace.BuilderCause.EXACT_REOBSERVED);
                if(playerSource!=null && !bindDescriptorPlayerSource(link,playerSource)
                        && sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                    NativeSourceBatchTrace.BuilderCause.SOURCE_IDENTITY_CONFLICT);
                // The exact original builder returned this descriptor. Preserve
                // idempotence without suppressing the actual S02 observation.
                traceStage(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,link);
                return;
            }
            if(sourceBatchTrace!=null)sourceBatchTrace.builderCause(
                NativeSourceBatchTrace.BuilderCause.NEW_DESCRIPTOR);
            link.descriptor=new WeakReference<>(descriptor);
            if(descriptorChanged) {
                link.playerSource=null;
                link.playerSourceConflicted=false;
            }
            link.firstOpenDescriptorPin=null;
            link.factoryResult=null;
            link.sourceInstance=null;
            link.pendingFirstOpenSource=null;
            link.factorySourceIdentityBound=false;
            link.firstOpenSourceCommitted=false;
            link.sourceOpened=false;
            link.sourceReadAfterOpen=false;
            link.sourceAlbumReadAfterOpen=false;
            if(playerSource!=null) {
                bindDescriptorPlayerSource(link,playerSource);
            } else if(descriptorChanged) {
                mark(descriptorPlayerSourceMissing);
            }
            if (link.albumInstance!=null && link.albumInstance.get()!=null)
                mark(trackDescriptorAlbumLinks);
            mark(wrapperDescriptorLinks);
            traceStage(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,link);
        }
    }


    /**
     * The already observed original creator Track + Album -> wrapper ->
     * descriptor -> factory -> un-opened Exo DataSource instance.
     * This only nominates a possible future byte source in the SAME
     * original wrapper lineage; it is NOT selected decoder/PCM or an
     * alternate entitlement. If the instance is opened/read, ambiguous,
     * absent or rebound, never reuse it for a pre-prepare candidate.
     */
    synchronized Object exactFreshSourceInstanceForCreator(
            Object wrapper,Object expectedTrack,Object expectedAlbum) {
        if(expectedTrack==null || expectedAlbum==null)return null;
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator==null || creator[0]!=expectedTrack || creator[1]!=expectedAlbum)
            return null;
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.track==null || link.track.get()!=expectedTrack
                || link.albumInstance==null || link.albumInstance.get()!=expectedAlbum
                || link.descriptor==null || link.factoryResult==null
                || link.sourceInstance==null || link.sourceOpened
                || link.sourceEverTouched || link.sourceReadAfterOpen)return null;
        Object descriptor=link.descriptor.get(),factory=link.factoryResult.get();
        Object dataSource=link.sourceInstance.get();
        if(dataSource==null || wasSourceTouched(dataSource)
                || findBySource(dataSource)!=link)return null;
        return descriptor!=null && factory!=null ? dataSource : null;
    }

    /**
     * The SAME original Track/Album/tCa -> descriptor -> factory -> FRESH
     * DataSource identity that the original publisher just constructed.
     * Never claim current playback, audio rights or edition from this alone.
     */
    synchronized Object[] exactFreshCreatorForDataSource(Object dataSource) {
        if(dataSource==null || touchedHistorySaturated
                || wasSourceTouched(dataSource))return null;
        NativeTrackSourceLink link=findBySource(dataSource);
        if(link==null || link.sourceInstance==null
                || link.sourceInstance.get()!=dataSource
                || link.sourceOpened || link.sourceEverTouched
                || link.sourceReadAfterOpen || link.descriptor==null
                || link.descriptor.get()==null || link.factoryResult==null
                || link.factoryResult.get()==null || link.wrapper==null
                || link.track==null || link.albumInstance==null)return null;
        Object wrapper=link.wrapper.get(),track=link.track.get();
        Object album=link.albumInstance.get();
        if(wrapper==null || track==null || album==null)return null;
        Object[] original=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        return original!=null && original.length==2
            && original[0]==track && original[1]==album
            ?new Object[]{wrapper,track,album}:null;
    }

    /**
     * Fresh native Exo source for exact same issuer Track/tCa when original
     * Album was absent. Requires the full original descriptor/factory/source
     * object chain; no guessed global newest source or prefetch object.
     */
    synchronized Object exactFreshSourceInstanceForCreatorOrBeta(
            Object wrapper,Object track,Object albumOrBetaToken) {
        if(albumOrBetaToken!=wrapper)
            return exactFreshSourceInstanceForCreator(wrapper,track,albumOrBetaToken);
        Object[] creator=exactBetaCreatorWithoutAlbum(wrapper);
        if(creator==null || creator[0]!=track)return null;
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null || link.track==null || link.track.get()!=track
                || link.descriptor==null || link.factoryResult==null
                || link.sourceInstance==null || link.sourceOpened
                || link.sourceEverTouched || link.sourceReadAfterOpen)
            return null;
        Object instance=link.sourceInstance.get();
        if(instance==null || wasSourceTouched(instance)
                || findBySource(instance)!=link
                || link.descriptor.get()==null || link.factoryResult.get()==null)
            return null;
        return instance;
    }

    /**
     * Retain only the exact DataSource whose first-open route was committed,
     * keyed by the original Player Source object. This survives a later
     * descriptor rebuild without borrowing a sibling source for the wrapper.
     */
    private void rememberCommittedDataSourceTombstone(Object wrapper,
            Object originalPlayerSource,Object expectedTrack,Object expectedAlbumOrBetaToken) {
        if(wrapper==null || originalPlayerSource==null || expectedTrack==null) {
            mark(firstOpenCommittedLinkMissing);
            return;
        }
        boolean betaOnly=expectedAlbumOrBetaToken==wrapper;
        Object album=betaOnly?null:expectedAlbumOrBetaToken;
        if(!betaOnly && album==null) {
            mark(firstOpenCommittedLinkMissing);
            return;
        }
        for(int i=committedDataSourceLinks.size()-1;i>=0;i--) {
            CommittedDataSourceLink old=committedDataSourceLinks.get(i);
            Object oldPlayerSource=old.playerSource.get();
            if(oldPlayerSource==null) {
                committedDataSourceLinks.remove(i);
                continue;
            }
            if(oldPlayerSource==originalPlayerSource) {
                old.conflicted=true;
                mark(firstOpenCommittedLinkMissing);
                return;
            }
        }
        if(committedDataSourceLinks.size()>=32)
            committedDataSourceLinks.remove(0);
        committedDataSourceLinks.add(new CommittedDataSourceLink(
            wrapper,expectedTrack,album,betaOnly,originalPlayerSource,null,true));
        mark(firstOpenCommittedLinkMissing);
    }

    /** Exact owner-approved track-only creator token; independent of whether
     * the original Track had already entered Flow when its tCa wrapper was born.
     * This proves the same allowlisted Track identity, not Album/Edition.
     */
    private boolean committedBetaCreatorMatches(Object wrapper,Object track) {
        if(wrapper==null || track==null)return false;
        Object[] beta=exactBetaCreatorWithoutAlbum(wrapper);
        return beta!=null && beta.length==2
            && beta[0]==track && beta[1]==wrapper;
    }

    private void rememberCommittedDataSourceLink(NativeTrackSourceLink link,
            Object originalPlayerSource,Object expectedWrapper,Object expectedTrack,
            Object expectedAlbumOrBetaToken) {
        Object wrapper=link==null || link.wrapper==null?null:link.wrapper.get();
        Object dataSource=link==null || link.sourceInstance==null
            ?null:link.sourceInstance.get();
        Object track=link==null || link.track==null?null:link.track.get();
        boolean betaOnly=expectedAlbumOrBetaToken==expectedWrapper;
        Object album=betaOnly?null:expectedAlbumOrBetaToken;
        if(expectedWrapper==null || wrapper!=expectedWrapper || track==null
                || track!=expectedTrack || dataSource==null
                || (!betaOnly && album==null)
                || (betaOnly && !committedBetaCreatorMatches(expectedWrapper,expectedTrack))
                || link.playerSourceConflicted || link.playerSource==null
                || link.playerSource.get()!=originalPlayerSource
                || !link.factorySourceIdentityBound || !link.firstOpenSourceCommitted) {
            rememberCommittedDataSourceTombstone(expectedWrapper,originalPlayerSource,
                expectedTrack,expectedAlbumOrBetaToken);
            return;
        }
        Object linkedAlbum=link.albumInstance==null?null:link.albumInstance.get();
        if(!betaOnly && linkedAlbum!=null && linkedAlbum!=album) {
            rememberCommittedDataSourceTombstone(expectedWrapper,originalPlayerSource,
                expectedTrack,expectedAlbumOrBetaToken);
            return;
        }
        for(int i=committedDataSourceLinks.size()-1;i>=0;i--) {
            CommittedDataSourceLink old=committedDataSourceLinks.get(i);
            Object oldPlayerSource=old.playerSource.get();
            if(oldPlayerSource==null) {
                committedDataSourceLinks.remove(i);
                continue;
            }
            if(oldPlayerSource!=originalPlayerSource)continue;
            Object oldTrack=old.track==null?null:old.track.get();
            Object oldAlbum=old.album==null?null:old.album.get();
            Object oldSource=old.dataSource==null?null:old.dataSource.get();
            boolean sameLineage=oldTrack==track && old.betaOnly==betaOnly
                && (betaOnly || oldAlbum==album);
            if(sameLineage && !old.conflicted && oldSource==dataSource) {
                mark(firstOpenCommittedLinkSaved);
                return;
            }
            old.conflicted=true;
            if(committedDataSourceLinks.size()>=32)
                committedDataSourceLinks.remove(0);
            committedDataSourceLinks.add(new CommittedDataSourceLink(
                wrapper,track,album,betaOnly,originalPlayerSource,dataSource,true));
            mark(firstOpenCommittedLinkMissing);
            return;
        }
        if(committedDataSourceLinks.size()>=32)
            committedDataSourceLinks.remove(0);
        committedDataSourceLinks.add(new CommittedDataSourceLink(
            wrapper,track,album,betaOnly,originalPlayerSource,dataSource,false));
        mark(firstOpenCommittedLinkSaved);
    }

    private boolean committedLineageMatchesCurrent(CommittedDataSourceLink saved,
            NativeTrackSourceLink current) {
        if(saved==null || current==null || current.track==null)return false;
        Object savedTrack=saved.track==null?null:saved.track.get();
        Object currentTrack=current.track.get();
        if(savedTrack==null || currentTrack==null || savedTrack!=currentTrack)return false;
        if(saved.betaOnly) {
            // A committed creator-only link already carries this exact Track
            // proof even if its transient wrapper birth is later evicted.
            // A rebuilt scope-13 wrapper has no creatorOnlyAtBirth bit, so
            // require its own exact tCa/Track-only token instead.
            if(current.creatorOnlyAtBirth)return true;
            Object currentWrapper=current.wrapper==null?null:current.wrapper.get();
            return committedBetaCreatorMatches(currentWrapper,currentTrack);
        }
        Object currentAlbum=current.albumInstance==null?null:current.albumInstance.get();
        if(currentAlbum==null)currentAlbum=findTrackAlbum(currentTrack);
        Object savedAlbum=saved.album==null?null:saved.album.get();
        return savedAlbum!=null && currentAlbum==savedAlbum;
    }

    /**
     * NAV60: first prefer exact wrapper + exact Player Source. If the wrapper
     * has been rebuilt or collected, allow a rebound only for the exact same
     * Player Source AND exact same Track/Album (or track-only BETA birth).
     * Ambiguous or different lineage remains fail-closed.
     */
    synchronized Object linkedSourceInstanceForCreatorOrBeta(
            Object wrapper,Object originalPlayerSource) {
        if(wrapper==null || originalPlayerSource==null) {
            mark(liveLinkedSourceCommittedMismatch);
            return null;
        }
        mark(liveLinkedSourceLookups);
        NativeTrackSourceLink current=findByWrapper(wrapper);
        boolean hasCommittedWrapper=false;
        CommittedDataSourceLink exact=null,sourceMatch=null;
        int exactCount=0,sourceCount=0;
        boolean ambiguous=false;
        for(int i=committedDataSourceLinks.size()-1;i>=0;i--) {
            CommittedDataSourceLink saved=committedDataSourceLinks.get(i);
            Object savedPlayerSource=saved.playerSource.get();
            if(savedPlayerSource==null) {
                committedDataSourceLinks.remove(i);
                continue;
            }
            Object savedWrapper=saved.wrapper==null?null:saved.wrapper.get();
            if(savedWrapper==wrapper) {
                hasCommittedWrapper=true;
                if(savedPlayerSource==originalPlayerSource) {
                    exact=saved;
                    exactCount++;
                }
            }
            if(savedPlayerSource==originalPlayerSource) {
                sourceMatch=saved;
                sourceCount++;
                if(saved.conflicted)ambiguous=true;
            }
        }
        if(exactCount>1 || sourceCount>1)ambiguous=true;
        if(ambiguous) {
            mark(liveLinkedSourceCommittedAmbiguous);
            return null;
        }
        if(exactCount==1) {
            Object dataSource=exact.dataSource==null?null:exact.dataSource.get();
            if(exact.conflicted || dataSource==null) {
                mark(liveLinkedSourceCommittedAmbiguous);
                return null;
            }
            mark(liveLinkedSourceCommittedMatch);
            mark(liveLinkedSourceResolved);
            return dataSource;
        }
        if(sourceCount==1) {
            Object dataSource=sourceMatch.dataSource==null?null:sourceMatch.dataSource.get();
            Object currentDataSource=current==null || current.sourceInstance==null
                ?null:current.sourceInstance.get();
            // The committed record itself is the durable first-open proof.
            // Requiring the old NativeTrackSourceLink to remain current would
            // reintroduce the descriptor-rebuild/weak-wrapper failure NAV60 fixes.
            if(sourceMatch.conflicted || dataSource==null
                    || currentDataSource!=null && currentDataSource!=dataSource
                    || !committedLineageMatchesCurrent(sourceMatch,current)) {
                mark(liveLinkedSourceCommittedWrapperReboundMismatch);
                mark(liveLinkedSourceCommittedMismatch);
                return null;
            }
            mark(liveLinkedSourceCommittedWrapperReboundMatch);
            mark(liveLinkedSourceResolved);
            return dataSource;
        }
        if(hasCommittedWrapper || current!=null && current.firstOpenSourceCommitted) {
            // A committed wrapper with a different/missing Player Source must
            // never fall through to the wrapper-only legacy lookup.
            mark(liveLinkedSourceCommittedMismatch);
            return null;
        }
        mark(liveLinkedSourceCommittedPlayerSourceMissing);
        return linkedSourceInstanceForCreatorOrBeta(wrapper);
    }

    /**
     * Read-only live-period lookup: resolve the exact DataSource already linked
     * to this original Track wrapper, even after open/read. Unlike the
     * exactFresh* admission helpers, this never nominates or arms a source.
     * Full creator Track+Album and the owner-consented track-only BETA token
     * remain separate, exact identity paths.
     */
    synchronized Object linkedSourceInstanceForCreatorOrBeta(Object wrapper) {
        mark(liveLinkedSourceLookups);
        NativeTrackSourceLink link=findByWrapper(wrapper);
        if(link==null) {
            mark(liveLinkedSourceWrapperLinkMissing);
            return null;
        }
        if(link.wrapper==null || link.wrapper.get()!=wrapper
                || link.track==null || link.track.get()==null) {
            mark(liveLinkedSourceLinkMismatch);
            return null;
        }
        // NAV56: a successful first-open arm already validated the exact
        // creator Track/Album-or-BETA token, player setter, descriptor,
        // factory and this DataSource identity. Keep that admission proof on
        // this exact wrapper/source link. Do not re-run the bounded creator,
        // TrackAlbum or Flow registries on every renderer read: they can be
        // evicted after admission even while this committed source is alive.
        boolean committed=link.firstOpenSourceCommitted;
        Object[] creator=null;
        if(committed) {
            mark(liveLinkedSourceCreatorMatched);
        } else {
            creator=exactCreatorTrackAlbumOrBetaBeforeSourceSet(wrapper);
            if(creator==null || creator.length!=2
                    || creator[0]==null || creator[1]==null) {
                mark(liveLinkedSourceCreatorMissing);
                return null;
            }
            if(link.track.get()!=creator[0]) {
                mark(liveLinkedSourceLinkMismatch);
                return null;
            }
            mark(liveLinkedSourceCreatorMatched);
        }
        // Do not require the vendor descriptor/factory weak references to stay
        // alive after OPEN. Their exact identity chain was already verified
        // when this very sourceInstance was attached to the link.
        if(!link.factorySourceIdentityBound) {
            mark(liveLinkedSourceFactorySourceUnbound);
            return null;
        }
        if(link.sourceInstance==null) {
            mark(liveLinkedSourceInstanceNotLinked);
            return null;
        }
        Object instance=link.sourceInstance.get();
        if(instance==null) {
            mark(liveLinkedSourceInstanceWeakLost);
            return null;
        }
        if(findBySource(instance)!=link) {
            mark(liveLinkedSourceReverseLinkMismatch);
            return null;
        }
        // Before commit, retain the original strict creator recheck. After
        // commit, firstOpenSourceCommitted is the durable result of that same
        // check and is scoped to this exact DataSource on this exact link.
        if(!committed && creator[1]==wrapper) {
            Object[] beta=exactBetaCreatorWithoutAlbum(wrapper);
            if(beta==null || beta.length!=2
                    || beta[0]!=creator[0] || beta[1]!=wrapper) {
                mark(liveLinkedSourceBetaRecheckFailed);
                return null;
            }
        } else if(!committed && (link.albumInstance==null
                || link.albumInstance.get()!=creator[1])) {
            mark(liveLinkedSourceAlbumMismatch);
            return null;
        }
        mark(liveLinkedSourceResolved);
        return instance;
    }

    synchronized Object[] exactFreshCreatorOrBetaForDataSource(Object dataSource) {
        Object[] original=exactFreshCreatorForDataSource(dataSource);
        if(original!=null)return original;
        if(dataSource==null || touchedHistorySaturated
                || wasSourceTouched(dataSource))return null;
        NativeTrackSourceLink link=findBySource(dataSource);
        if(link==null || link.sourceInstance==null
                || link.sourceInstance.get()!=dataSource
                || link.sourceOpened || link.sourceEverTouched
                || link.sourceReadAfterOpen || link.descriptor==null
                || link.descriptor.get()==null || link.factoryResult==null
                || link.factoryResult.get()==null || link.wrapper==null
                || link.track==null)return null;
        Object wrapper=link.wrapper.get(),track=link.track.get();
        Object[] token=exactBetaCreatorWithoutAlbum(wrapper);
        return token!=null && token[0]==track
            ?new Object[]{wrapper,track,token[1]}:null;
    }

    private NativeTrackSourceLink findByWrapper(Object wrapper) {
        if (wrapper==null) return null;
        NativeTrackSourceLink match=null;
        for (int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink link=nativeTrackSourceLinks.get(i);
            if (link.track==null || link.track.get()==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if (link.wrapper!=null && link.wrapper.get()==wrapper) {
                // Multiple active tracks sharing one object is ambiguous.
                if (match!=null) return null;
                match=link;
            }
        }
        return match!=null?match:restoreWrapperLinkFromCreatorBirth(wrapper);
    }

    private NativeTrackSourceLink findByDescriptor(Object descriptor) {
        if (descriptor==null) return null;
        NativeTrackSourceLink match=null;
        for (int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink link=nativeTrackSourceLinks.get(i);
            if (link.track==null || link.track.get()==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if (link.descriptor!=null && link.descriptor.get()==descriptor) {
                // Multiple active tracks sharing one object is ambiguous.
                if (match!=null) return null;
                match=link;
            }
        }
        return match;
    }

    private NativeTrackSourceLink findByFactory(Object factory) {
        if (factory==null) return null;
        NativeTrackSourceLink match=null;
        for (int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink link=nativeTrackSourceLinks.get(i);
            if (link.track==null || link.track.get()==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if (link.factoryResult!=null && link.factoryResult.get()==factory) {
                // Multiple active tracks sharing one object is ambiguous.
                if (match!=null) return null;
                match=link;
            }
        }
        return match;
    }

    private NativeTrackSourceLink findBySource(Object source) {
        if (source==null) return null;
        NativeTrackSourceLink match=null;
        for (int i=nativeTrackSourceLinks.size()-1;i>=0;i--) {
            NativeTrackSourceLink link=nativeTrackSourceLinks.get(i);
            if (link.track==null || link.track.get()==null) {
                nativeTrackSourceLinks.remove(i);
                continue;
            }
            if (link.sourceInstance!=null && link.sourceInstance.get()==source) {
                // Multiple active tracks sharing one object is ambiguous.
                if (match!=null) return null;
                match=link;
            }
        }
        return match;
    }

    private boolean hasLiveFirstOpenSource(NativeTrackSourceLink link) {
        if(link==null)return false;
        if(link.firstOpenSourceCommitted) {
            if(link.sourceInstance!=null && link.sourceInstance.get()!=null)
                return true;
            link.firstOpenSourceCommitted=false;
        }
        if(link.pendingFirstOpenSource!=null) {
            if(link.pendingFirstOpenSource.get()!=null)return true;
            link.pendingFirstOpenSource=null;
        }
        return false;
    }

    synchronized void onExoDescriptorConstructed(Object descriptor,Object wrapper) {
        // Capture the immutable creator-owned Track + Album pair at the exact
        // descriptor constructor callback. Weak refs only; never infer later.
        if(sourceBatchTrace!=null) {
            Object scopedTrack=currentScope(activeTrackScopes);
            Object scopedWrapper=currentScope(activeWrapperScopes);
            Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
            sourceBatchTrace.descriptorConstructed(descriptor,wrapper,
                classifyNativeTrackAlbumForWrapper(wrapper),
                scopedTrack==null?"NO_TRACK_SCOPE":"HAS_TRACK_SCOPE",
                scopedWrapper==null?"NO_WRAPPER_SCOPE":
                    scopedWrapper==wrapper?"SAME_WRAPPER_SCOPE":"OTHER_WRAPPER_SCOPE",
                creator==null?null:creator[0],creator==null?null:creator[1]);
        }
    }

    synchronized void onExoDescriptorBuilt(Object source) {
        if (source == null) return;
        if(sourceBatchTrace!=null)sourceBatchTrace.descriptorBuilderReturned(source);
        // Identity comparisons never invoke vendor equals, hashCode or toString.
        for (int i=nativeDescriptors.size()-1; i>=0; i--) {
            Object prior=nativeDescriptors.get(i).get();
            if (prior==source) return;
            if (prior==null) nativeDescriptors.remove(i);
        }
        if (nativeDescriptors.size()>=16) nativeDescriptors.remove(0);
        nativeDescriptors.add(new WeakReference<>(source));
        mark(exoDescriptorResults);
    }

    synchronized void onExoFactoryEntering(Object descriptor) {
        if(sourceBatchTrace==null || descriptor==null)return;
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if(link==null || link.playerSourceConflicted || link.track==null || link.playerSource==null)return;
        Object track=link.track.get(),playerSource=link.playerSource.get();
        if(track==null || playerSource==null)return;
        sourceBatchTrace.sourceScopedFactoryEntry(track,playerSource,descriptor,exactAlbumForLink(link));
    }

    synchronized void onExoFactoryCreated(Object descriptor) {
        onExoFactoryCreated(descriptor,null);
    }

    synchronized void onExoFactoryCreated(Object descriptor,Object factoryResult) {
        mark(exoFactoryResults);
        if (descriptor == null) return;
        for (WeakReference<Object> ref:nativeDescriptors) {
            if (ref.get()==descriptor) {
                mark(exoFactorySameDescriptor);
                break;
            }
        }
        NativeTrackSourceLink link=findByDescriptor(descriptor);
        if (link!=null && factoryResult!=null) {
            // findByDescriptor already verified exact Java identity. A strong
            // pin here prevents GC between this handoff and source first OPEN.
            // Once a first-open source is pending or committed, a later
            // factory callback on this descriptor is not a new selected lineage.
            if(hasLiveFirstOpenSource(link)) {
                // A later duplicate factory callback cannot create a new
                // lineage, but must not drop the descriptor pin while the
                // already selected DataSource is still alive.
            } else if(link.factoryResult==null || link.factoryResult.get()!=factoryResult) {
                // Duplicate observations of the same factory are idempotent.
                link.firstOpenDescriptorPin=link.sourceEverTouched?null:descriptor;
                link.factoryResult=new WeakReference<>(factoryResult);
                link.sourceInstance=null;
                link.factorySourceIdentityBound=false;
                link.sourceOpened=false;
                link.sourceReadAfterOpen=false;
                link.sourceAlbumReadAfterOpen=false;
            }
            if (link.albumInstance!=null && link.albumInstance.get()!=null)
                mark(trackFactoryAlbumLinks);
            mark(trackDescriptorFactoryLinks);
            traceStage(NativeSourceBatchTrace.Stage.S03_FACTORY,link);
            if(sourceBatchTrace!=null && !link.playerSourceConflicted && link.track!=null
                    && link.playerSource!=null) {
                Object track=link.track.get(),selectedSource=link.playerSource.get();
                // NAV89: reference-only exact factory descriptor vs the same
                // Source-qualified original child. No audio or S02 grant.
                Object album=exactAlbumForLink(link);
                sourceBatchTrace.sourceScopedFactory(track,selectedSource,descriptor,album,factoryResult);
                sourceBatchTrace.exactDescriptorFactory(track,album,selectedSource,descriptor,factoryResult);
            }
        }
    }

    private static boolean firstAtMost(AtomicLong count, int limit) {
        for (;;) {
            long old = count.get();
            if (old >= limit) return false;
            if (count.compareAndSet(old, old+1)) return true;
        }
    }

    synchronized void onExoSourceInstanceCreated(Object source) {
        if (source == null) return;
        for (int i=exoSourceInstances.size()-1;i>=0;i--) {
            Object item = exoSourceInstances.get(i).get();
            if (item == source) return;
            if (item == null) exoSourceInstances.remove(i);
        }
        if (exoSourceInstances.size()>=16) exoSourceInstances.remove(0);
        exoSourceInstances.add(new WeakReference<>(source));
        mark(exoSourceInstancesCreated);
    }

    synchronized void onExoSourceInstanceCreated(Object source,Object factoryObject) {
        onExoSourceInstanceCreated(source,factoryObject,null);
    }

    synchronized void onExoSourceInstanceCreated(Object source,Object factoryObject,
            Object nestedFactory) {
        onExoSourceInstanceCreated(source);
        NativeTrackSourceLink link=findByFactory(factoryObject);
        if (link!=null && source!=null) {
            ExactFactorySourceBirth existing=null;
            for(int i=exactFactorySourceBirths.size()-1;i>=0;i--) {
                ExactFactorySourceBirth birth=exactFactorySourceBirths.get(i);
                Object older=birth.source.get();
                if(older==null)exactFactorySourceBirths.remove(i);
                else if(older==source) {
                    boolean sameNestedFactory=birth.nestedFactory==null
                        ?nestedFactory==null
                        :birth.nestedFactory.get()==nestedFactory;
                    if(existing!=null || birth.link!=link
                            || birth.factory.get()!=factoryObject
                            || birth.descriptor.get()!=(link.descriptor==null
                                 ?null:link.descriptor.get())
                             || !sameNestedFactory) {
                        birth.conflicted=true;
                        exactFactoryBirthsSaturated=true; // never guess
                    } else existing=birth;
                }
            }
            if(existing==null && !exactFactoryBirthsSaturated) {
                if(exactFactorySourceBirths.size()>=64)
                    exactFactoryBirthsSaturated=true;
                else exactFactorySourceBirths.add(
                    new ExactFactorySourceBirth(source,factoryObject,link,
                        nestedFactory));
            }
            // Keep recording exact factory births for every sibling, but do
            // not let a later product replace the source committed at first
            // open. A descriptor rebind is the only reset boundary.
            if(!hasLiveFirstOpenSource(link)) {
                link.sourceInstance=new WeakReference<>(source);
                link.factorySourceIdentityBound=true;
                link.sourceOpened=false;
                link.sourceEverTouched=wasSourceTouched(source);
                if(link.sourceEverTouched || exactFactoryBirthsSaturated)
                    link.firstOpenDescriptorPin=null;
                link.sourceReadAfterOpen=false;
                link.sourceAlbumReadAfterOpen=false;
            }
            trackSourceReadInspectionBudget.set(0);
            hasTrackSourceLink=true;
            if (link.albumInstance!=null && link.albumInstance.get()!=null)
                mark(trackSourceAlbumLinks);
            mark(trackFactorySourceLinks);
            if(sourceBatchTrace!=null && !link.playerSourceConflicted
                    && link.track!=null && link.playerSource!=null) {
                Object track=link.track.get(),playerSource=link.playerSource.get();
                Object album=exactAlbumForLink(link);
                sourceBatchTrace.sourceScopedNestedFactoryBirth(track,album,playerSource,
                    factoryObject,nestedFactory,source,
                    hasExactFactorySourceBirth(source,factoryObject,nestedFactory));
            }
        }
    }

    private boolean hasExactFactorySourceBirth(Object source,Object factoryObject,
            Object nestedFactory) {
        NativeTrackSourceLink link=findByFactory(factoryObject);
        if(link==null)return false;
        for(ExactFactorySourceBirth birth:exactFactorySourceBirths) {
            if(birth.source.get()==source && birth.factory.get()==factoryObject
                    && birth.nestedFactory!=null
                    && birth.nestedFactory.get()==nestedFactory
                    && birth.link==link && !birth.conflicted)return true;
        }
        return false;
    }
    private Object[] exactNestedFactoryForOpenedSource(Object source,Object factoryObject,
            NativeTrackSourceLink link) {
        if(source==null || factoryObject==null || link==null)return new Object[]{null,"UNAVAILABLE"};
        if(exactFactoryBirthsSaturated)return new Object[]{null,"BIRTH_REGISTRY_SATURATED"};
        Object nested=null;int matches=0;boolean conflict=false,weakLost=false;
        for(ExactFactorySourceBirth birth:exactFactorySourceBirths) {
            Object bornSource=birth.source.get();
            if(bornSource==null || bornSource!=source)continue;
            Object bornFactory=birth.factory.get();
            Object bornNested=birth.nestedFactory==null?null:birth.nestedFactory.get();
            if(birth.conflicted || bornFactory!=factoryObject || birth.link!=link)conflict=true;
            if(bornNested==null)weakLost=true;
            else {matches++;if(nested!=null && nested!=bornNested)conflict=true;nested=bornNested;}
        }
        if(conflict)return new Object[]{null,"CONFLICT"};
        if(weakLost)return new Object[]{null,"WEAK_LOST"};
        if(matches!=1 || !hasExactFactorySourceBirth(source,factoryObject,nested))
            return new Object[]{null,"NOT_EXACT"};
        return new Object[]{nested,"SAME_REF"};
    }


    /**
     * The signed c.for result is an outer wrapper. The pinned nested
     * $b.for source factory must be Java-identity reachable by one unique
     * bounded path from that exact descriptor's outer factory result.
     * Do not pass an unbound DataSource to the playback admission gate.
     */
    synchronized Object exactOuterFactoryForNested(Object nestedFactory,
            java.util.function.BiPredicate<Object,Object> uniquePath,
            java.util.function.BiPredicate<Object,Object> anyPath) {
        if(nestedFactory==null || uniquePath==null || anyPath==null)return null;
        Object result=null;
        for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
            if(link.track==null || link.track.get()==null ||
                    link.wrapper==null || link.wrapper.get()==null ||
                    link.descriptor==null || link.descriptor.get()==null ||
                    link.factoryResult==null)continue;
            Object outer=link.factoryResult.get();
            if(outer==null)continue;
            boolean referenced,unique;
            try {
                referenced=anyPath.test(outer,nestedFactory);
                if(!referenced)continue;
                unique=uniquePath.test(outer,nestedFactory);
            } catch(Throwable ignored) {return null;}
            if(!unique)return null; // a possibly related but ambiguous outer blocks admission
            if(result!=null)return null;
            result=outer;
        }
        return result;
    }

    synchronized ExactNestedFactorySourceScope beginExactNestedFactorySourceScope() {
        ExactNestedFactorySourceScope scope=new ExactNestedFactorySourceScope(
            activeExactNestedFactorySourceScope.get());
        activeExactNestedFactorySourceScope.set(scope);
        return scope;
    }

    /**
     * The pinned nested $b.for hook can run while the outer signed c.for
     * method is still inside chain.proceed(). In that call order the exact
     * descriptor -> outer-factory link does not exist yet. Keep only the
     * exact source + nested-factory identities in that invocation's bounded
     * scope; do not nominate or arm anything until the outer hook returns.
     */
    synchronized boolean onExoNestedSourceInstanceCreated(Object source,
            Object nestedFactory,
            java.util.function.BiPredicate<Object,Object> uniquePath,
            java.util.function.BiPredicate<Object,Object> anyPath) {
        onExoSourceInstanceCreated(source);
        if(source==null || nestedFactory==null || uniquePath==null
                || anyPath==null)return false;
        ExactNestedFactorySourceScope scope=
            activeExactNestedFactorySourceScope.get();
        if(scope!=null) {
            for(int i=scope.births.size()-1;i>=0;i--) {
                PendingNestedFactorySourceBirth prior=scope.births.get(i);
                Object priorSource=prior.source.get();
                if(priorSource==null) {
                    scope.births.remove(i);
                    continue;
                }
                if(priorSource==source) {
                    if(prior.nestedFactory.get()!=nestedFactory) {
                        scope.saturated=true;
                        exactFactoryBirthsSaturated=true;
                    }
                    return false;
                }
            }
            if(scope.births.size()>=64) {
                scope.saturated=true;
                exactFactoryBirthsSaturated=true;
                return false;
            }
            scope.births.add(
                new PendingNestedFactorySourceBirth(source,nestedFactory));
            return false; // exact outer binding is deliberately deferred
        }
        Object outer=exactOuterFactoryForNested(nestedFactory,uniquePath,anyPath);
        if(outer==null || findByFactory(outer)==null)return false;
        onExoSourceInstanceCreated(source,outer,nestedFactory);
        return hasExactFactorySourceBirth(source,outer,nestedFactory);
    }

    /**
     * Complete the same c.for invocation after its exact descriptor/factory
     * link has been recorded. The nested factory must still be reachable by
     * one unique bounded Java-identity path from this exact outer object.
     * A later outer factory that shares the nested object invalidates the
     * earlier nested birth instead of allowing ambiguous lineage selection.
     */
    synchronized int finishExactNestedFactorySourceScope(
            ExactNestedFactorySourceScope scope,Object outerFactory,
            java.util.function.BiPredicate<Object,Object> uniquePath,
            java.util.function.BiPredicate<Object,Object> anyPath) {
        if(scope==null)return 0;
        if(activeExactNestedFactorySourceScope.get()!=scope) {
            exactFactoryBirthsSaturated=true;
            activeExactNestedFactorySourceScope.remove();
            return 0;
        }
        if(scope.previous==null)activeExactNestedFactorySourceScope.remove();
        else activeExactNestedFactorySourceScope.set(scope.previous);
        if(outerFactory==null || uniquePath==null
                || anyPath==null || findByFactory(outerFactory)==null)return 0;
        if(scope.saturated) {
            exactFactoryBirthsSaturated=true;
            invalidateNestedFactoryBirthsSharedWithOuter(outerFactory,anyPath);
            return 0;
        }
        int linked=0;
        for(PendingNestedFactorySourceBirth pending:scope.births) {
            Object source=pending.source.get();
            Object nestedFactory=pending.nestedFactory.get();
            if(source==null || nestedFactory==null)continue;
            if(exactOuterFactoryForNested(nestedFactory,uniquePath,anyPath)!=outerFactory)
                continue;
            onExoSourceInstanceCreated(source,outerFactory,nestedFactory);
            if(hasExactFactorySourceBirth(source,outerFactory,nestedFactory))linked++;
        }
        invalidateNestedFactoryBirthsSharedWithOuter(outerFactory,anyPath);
        return linked;
    }

    private void invalidateNestedFactoryBirthsSharedWithOuter(Object outerFactory,
            java.util.function.BiPredicate<Object,Object> anyPath) {
        for(ExactFactorySourceBirth birth:exactFactorySourceBirths) {
            if(birth.nestedFactory==null)continue;
            Object nestedFactory=birth.nestedFactory.get();
            Object priorOuter=birth.factory.get();
            if(nestedFactory==null || priorOuter==null) {
                birth.conflicted=true;
                continue;
            }
            if(priorOuter==outerFactory)continue;
            boolean shared;
            try {shared=anyPath.test(outerFactory,nestedFactory);}
            catch(Throwable ignored) {shared=true;}
            if(shared)birth.conflicted=true;
        }
    }

    /**
     * Called BEFORE the first actual native Exo open(), not at factory
     * construction. The first created object can be an unopened prefetch;
     * later factory products may be the instance that actually loads audio.
     *
     * Only the exact original wrapper/descriptor/factory identity and the
     * original creator's Track/Album-or-allowlisted-beta token are accepted.
     * A sibling already touched by ANY vendor open/read/close means the
     * family cannot be switched without mixing bytes: fail closed.
     */
    synchronized void onExoFirstOpenHookEnter() {
        mark(firstOpenHookEntered);
    }
    synchronized void onExoFirstOpenSetterResult(boolean matched) {
        mark(matched?firstOpenSetterMatch:firstOpenSetterMissing);
    }

    synchronized String onExoFirstOpenSourceDecision(Object source,long setterGeneration,
            String factoryGate,String currentGate,String publisherPeriodGate,
            String publisherItemGate,String uidChildRelation,
            String uidParentPair,String specGate,String armGate) {
        if(sourceBatchTrace==null)return "SOURCE_BATCH_TRACE_UNAVAILABLE";
        NativeTrackSourceLink link=findBySource(source);
        if(link==null || link.playerSourceConflicted || link.sourceInstance==null
                || link.sourceInstance.get()!=source || link.track==null
                || link.track.get()==null || link.playerSource==null
                || link.playerSource.get()==null)
            return "SOURCE_LINK_NOT_EXACT";
        Object track=link.track.get();
        Object playerSource=link.playerSource.get();
        Object album=exactAlbumForLink(link);
        Object descriptor=link.descriptor==null?null:link.descriptor.get();
        Object outerFactory=link.factoryResult==null?null:link.factoryResult.get();
        Object[] nested=exactNestedFactoryForOpenedSource(source,outerFactory,link);
        Object nestedFactory=nested==null || nested.length<1?null:nested[0];
        String nestedRelation=nested==null || nested.length<2
            ?"UNAVAILABLE":(String)nested[1];
        return sourceBatchTrace.sourceScopedFirstOpenAttempt(setterGeneration,
            track,album,playerSource,source,descriptor,outerFactory,nestedFactory,
            nestedRelation,factoryGate,currentGate,publisherPeriodGate,
            publisherItemGate,uidChildRelation,uidParentPair,specGate,armGate);
    }

    synchronized boolean verifyFirstOpenPlayerSourceBinding(
            Object source,Object expectedWrapper,Object originalPlayerSource) {
        NativeTrackSourceLink link=findBySource(source);
        if(link==null || link.wrapper==null || link.wrapper.get()==null
                || originalPlayerSource==null) {
            mark(firstOpenPlayerSourceBindingMissing);
            return false;
        }
        if(link.wrapper.get()!=expectedWrapper || link.playerSourceConflicted) {
            mark(firstOpenPlayerSourceBindingMismatch);
            return false;
        }
        Object bound=link.playerSource==null?null:link.playerSource.get();
        if(bound==null) {
            mark(firstOpenPlayerSourceBindingMissing);
            return false;
        }
        if(bound!=originalPlayerSource) {
            mark(firstOpenPlayerSourceBindingMismatch);
            return false;
        }
        // One final read-only reconciliation at the ACTUAL source open:
        // the issuer @Query ticket often arrives after the descriptor/Child
        // callback. Do not copy any globally observed ID to this source;
        // require the exact same original wrapper, Track, Album, publisher
        // creator key, time-bounded issuer ticket and successful setter.
        Object track=link.track==null?null:link.track.get();
        Object album=link.albumInstance==null?null:link.albumInstance.get();
        WrapperBirth creator=uniqueOriginalCreatorBirth(expectedWrapper);
        if(track!=null && album!=null && creator!=null && !creator.conflicted
                && creator.creatorTrack!=null
                && creator.creatorTrack.get()==track
                && creator.albumAtBirth!=null
                && creator.albumAtBirth.get()==album
                && issuerTicketMatchesCreator(creator)) {
            // The late FileInfo ticket may predate the descriptor but follow
            // the setter, with no scoped PublisherTrackIdLink ever created.
            // Exact source/epoch/ID is still enforced inside the trace.
            noteExactIssuerTicketAtSelectedSource(
                expectedWrapper,track,album,creator.originalConstructorKey);
        }
        mark(firstOpenPlayerSourceBindingMatch);
        return true;
    }

    synchronized void onExoFirstOpenSourceBindingRejected(Object source) {
        NativeTrackSourceLink link=findBySource(source);
        if(link==null || link.pendingFirstOpenSource==null
                || link.pendingFirstOpenSource.get()!=source)return;
        link.pendingFirstOpenSource=null;
        link.firstOpenSourceCommitted=false;
        link.factorySourceIdentityBound=false;
    }
    synchronized void onExoFirstOpenDeferredArmCalled() {
        mark(firstOpenDeferredArmCalled);
    }
    synchronized void onExoFirstOpenDeferredArmResult(boolean armed,Object source,
            Object originalPlayerSource,Object expectedWrapper,Object expectedTrack,
            Object expectedAlbumOrBetaToken) {
        NativeTrackSourceLink link=findBySource(source);
        boolean exactPending=link!=null && link.pendingFirstOpenSource!=null
            && link.pendingFirstOpenSource.get()==source;
        if(exactPending) {
            link.pendingFirstOpenSource=null;
            if(armed)link.firstOpenSourceCommitted=true;
        }
        if(armed) {
            if(exactPending)
                rememberCommittedDataSourceLink(link,originalPlayerSource,expectedWrapper,
                    expectedTrack,expectedAlbumOrBetaToken);
            else rememberCommittedDataSourceTombstone(expectedWrapper,originalPlayerSource,
                expectedTrack,expectedAlbumOrBetaToken);
        }
        mark(armed?firstOpenDeferredArmAccepted:firstOpenDeferredArmRejected);
    }
    synchronized void onExoFirstOpenArmException() {
        mark(firstOpenArmExceptions);
    }
    private Object[] rejectFirstOpenCandidate(AtomicLong reason) {
        mark(firstOpenCandidateRejected);
        mark(reason);
        return null;
    }
    private int liveWrapperLinkCount(Object wrapper) {
        int count=0;
        for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
            Object candidateWrapper=link.wrapper==null?null:link.wrapper.get();
            Object candidateTrack=link.track==null?null:link.track.get();
            if(candidateWrapper==wrapper && candidateTrack!=null)count++;
        }
        return count;
    }
    private int liveFactoryLinkCount(Object factory) {
        int count=0;
        for(NativeTrackSourceLink link:nativeTrackSourceLinks) {
            Object candidateFactory=link.factoryResult==null
                ?null:link.factoryResult.get();
            Object candidateTrack=link.track==null?null:link.track.get();
            if(candidateFactory==factory && candidateTrack!=null)count++;
        }
        return count;
    }

    /**
     * Called BEFORE the first actual native Exo open(), not at factory
     * construction. The first created object can be an unopened prefetch;
     * later factory products may be the instance that actually loads audio.
     *
     * This preserves every existing fail-closed condition while naming the
     * first rejection, so a missing arm is no longer an unexplained zero.
     */
    synchronized Object[] exactFreshCreatorOrBetaAtFirstOpen(Object source) {
        if(source==null)
            return rejectFirstOpenCandidate(firstOpenSourceNull);
        if(exactFactoryBirthsSaturated)
            return rejectFirstOpenCandidate(firstOpenFactoryBirthsSaturated);
        if(touchedHistorySaturated)
            return rejectFirstOpenCandidate(firstOpenTouchedHistorySaturated);
        if(wasSourceTouched(source))
            return rejectFirstOpenCandidate(firstOpenSourceAlreadyTouched);
        ExactFactorySourceBirth found=null;
        for(int i=exactFactorySourceBirths.size()-1;i>=0;i--) {
            ExactFactorySourceBirth birth=exactFactorySourceBirths.get(i);
            Object candidate=birth.source.get();
            if(candidate==null) {
                exactFactorySourceBirths.remove(i);
                continue;
            }
            if(candidate==source) {
                if(found!=null)
                    return rejectFirstOpenCandidate(firstOpenBirthAmbiguous);
                found=birth;
            }
        }
        if(found==null)
            return rejectFirstOpenCandidate(firstOpenBirthNotFound);
        if(found.conflicted)
            return rejectFirstOpenCandidate(firstOpenBirthConflicted);
        Object factory=found.factory.get();
        if(factory==null)
            return rejectFirstOpenCandidate(firstOpenFactoryWeakLost);
        NativeTrackSourceLink link=found.link;
        if(link==null)
            return rejectFirstOpenCandidate(firstOpenLinkMissing);
        if(link.factoryResult==null || link.factoryResult.get()!=factory)
            return rejectFirstOpenCandidate(firstOpenFactoryLinkMismatch);
        if(link.descriptor==null || link.descriptor.get()==null)
            return rejectFirstOpenCandidate(firstOpenDescriptorLost);
        // A reused factory is not proof that an old product belongs to a
        // new descriptor generation.
        if(found.descriptor.get()!=link.descriptor.get())
            return rejectFirstOpenCandidate(firstOpenFactoryLinkMismatch);
        Object track=link.track==null?null:link.track.get();
        if(track==null)
            return rejectFirstOpenCandidate(firstOpenTrackLost);
        Object wrapper=link.wrapper==null?null:link.wrapper.get();
        if(wrapper==null)
            return rejectFirstOpenCandidate(firstOpenWrapperLost);
        if(link.sourceOpened)
            return rejectFirstOpenCandidate(firstOpenAlreadyOpened);
        if(link.sourceReadAfterOpen)
            return rejectFirstOpenCandidate(firstOpenReadAfterOpen);
        if(link.sourceEverTouched)
            return rejectFirstOpenCandidate(firstOpenAlreadyTouched);
        // A previous original read/open from any member of this factory's
        // source family forbids a late alternate switch on a sibling.
        for(ExactFactorySourceBirth birth:exactFactorySourceBirths) {
            if(birth.link!=link)continue;
            Object sibling=birth.source.get();
            if(sibling!=null && sibling!=source && wasSourceTouched(sibling))
                return rejectFirstOpenCandidate(firstOpenSiblingTouched);
        }
        NativeTrackSourceLink wrapperLink=findByWrapper(wrapper);
        if(wrapperLink!=link) {
            int matches=liveWrapperLinkCount(wrapper);
            return rejectFirstOpenCandidate(matches>1
                ?firstOpenWrapperLinkAmbiguous
                :matches==1?firstOpenWrapperLinkRebound:firstOpenWrapperLinkMissing);
        }
        NativeTrackSourceLink factoryLink=findByFactory(factory);
        if(factoryLink!=link) {
            int matches=liveFactoryLinkCount(factory);
            return rejectFirstOpenCandidate(matches>1
                ?firstOpenFactoryLinkAmbiguous
                :matches==1?firstOpenFactoryLinkRebound:firstOpenFactoryLinkMissing);
        }
        Object[] creator=exactCreatorTrackAlbumBeforeSourceSet(wrapper);
        if(creator==null) {
            mark(firstOpenOriginalCreatorMissing);
            creator=exactBetaCreatorWithoutAlbum(wrapper);
            if(creator==null)
                return rejectFirstOpenCandidate(firstOpenBetaCreatorMissing);
        }
        if(creator.length!=2 || creator[1]==null)
            return rejectFirstOpenCandidate(firstOpenCreatorTokenMissing);
        if(creator[0]!=track)
            return rejectFirstOpenCandidate(firstOpenCreatorTrackMismatch);
        if(creator[1]!=wrapper && link.albumInstance!=null
                && link.albumInstance.get()!=creator[1])
            return rejectFirstOpenCandidate(firstOpenAlbumMismatch);
        if(hasLiveFirstOpenSource(link)) {
            Object selected=link.pendingFirstOpenSource!=null
                ?link.pendingFirstOpenSource.get()
                :(link.sourceInstance==null?null:link.sourceInstance.get());
            if(selected!=source)
                return rejectFirstOpenCandidate(firstOpenAlreadyOpened);
        }
        // The birth above proves that THIS source came from THIS exact
        // signed factory. Protect it while the deferred arm is in flight;
        // promote to committed only if the route arm succeeds.
        link.sourceInstance=new WeakReference<>(source);
        link.pendingFirstOpenSource=new WeakReference<>(source);
        link.factorySourceIdentityBound=true;
        link.sourceOpened=false;
        link.sourceEverTouched=false;
        link.sourceReadAfterOpen=false;
        link.sourceAlbumReadAfterOpen=false;
        mark(firstOpenCandidateAccepted);
        return new Object[]{wrapper,track,creator[1]};
    }
    private synchronized boolean sameExoSource(Object source) {
        if (source == null) return false;
        for (WeakReference<Object> item:exoSourceInstances)
            if (item.get()==source) return true;
        return false;
    }

    // Internal package-private entry also serves exact JVM negative controls;
    // production invokes it ONLY after unchanged vendor open() returns.
    synchronized void rememberPendingFirstRead(Object ds,Object track,Object playerSource) {
        rememberPendingFirstRead(ds,track,null,playerSource);
    }
    synchronized void rememberPendingFirstRead(Object ds,Object track,Object album,Object playerSource) {
        if(sourceBatchTrace==null || ds==null || track==null || playerSource==null)return;
        for(int i=pendingFirstReads.size()-1;i>=0;i--) {
            PendingFirstRead p=pendingFirstReads.get(i);
            Object prior=p.ds.get();
            if(prior==null) {pendingFirstReads.remove(i);mark(firstReadProofExpired);}
            else if(prior==ds) {
                Object priorAlbum=p.album==null?null:p.album.get();
                if(p.track.get()!=track || p.playerSource.get()!=playerSource
                        || priorAlbum!=album) {
                    pendingFirstReads.remove(i);mark(firstReadProofConflict);
                    hasPendingFirstReads=!pendingFirstReads.isEmpty();
                }
                return;
            }
        }
        if(pendingFirstReads.size()>=MAX_PENDING_FIRST_READS) {
            pendingFirstReads.remove(0);mark(firstReadProofEvicted);
        }
        pendingFirstReads.add(new PendingFirstRead(ds,track,album,playerSource));
        mark(firstReadProofRegistered);
        hasPendingFirstReads=true;
    }
    private synchronized void discardPendingFirstRead(Object ds) {
        if(ds==null || !hasPendingFirstReads)return;
        for(int i=pendingFirstReads.size()-1;i>=0;i--) {
            Object prior=pendingFirstReads.get(i).ds.get();
            if(prior==null) {pendingFirstReads.remove(i);mark(firstReadProofExpired);}
            else if(prior==ds) {pendingFirstReads.remove(i);mark(firstReadProofInvalidated);}
        }
        hasPendingFirstReads=!pendingFirstReads.isEmpty();
    }
    private synchronized void witnessFirstPositiveRead(Object ds) {
        if(ds==null || !hasPendingFirstReads)return;
        for(int i=pendingFirstReads.size()-1;i>=0;i--) {
            PendingFirstRead p=pendingFirstReads.get(i);
            Object prior=p.ds.get();
            if(prior==null) {pendingFirstReads.remove(i);mark(firstReadProofExpired);continue;}
            if(prior!=ds)continue;
            pendingFirstReads.remove(i);
            Object track=p.track.get(),album=p.album==null?null:p.album.get(),source=p.playerSource.get();
            if(track==null || source==null || sourceBatchTrace==null)
                mark(firstReadProofIdentityLost);
            else {
                // Exact Album is optional for Track+Source attribution but required
                // for the stronger creator tuple and S08 current-renderer proof.
                sourceBatchTrace.originalPositiveRead(track,album,source,ds);
                mark(firstReadProofMatched);
            }
            break;
        }
        hasPendingFirstReads=!pendingFirstReads.isEmpty();
    }

    void onExoSourceInstanceOpenAttempt(Object source) {
        synchronized(this) {
            discardPendingFirstRead(source);
            markSourceTouched(source);
            NativeTrackSourceLink link=findBySource(source);
            if (link!=null) {
                // Leave the first publisher open outcome PENDING until the
                // actual vendor call RETURNS or THROWS. Preserve fail-closed
                // source lifecycle state on attempt entry.
                link.sourceOpened=false;
                link.sourceEverTouched=true;
                link.sourceAlbumReadAfterOpen=false;
                trackSourceReadInspectionBudget.set(0);
            }
            // An open attempt that throws must revoke earlier proof. A
            // successful attempt separately restores it after proceed().
        }
    }

    void onExoSourceInstanceOpenFailure(Object source) {
        // A failed open is not a fresh source; do not rewind after failure.
        synchronized(this) {
            discardPendingFirstRead(source);
            markSourceTouched(source);
            NativeTrackSourceLink link=findBySource(source);
            if (link!=null) {
                // Only an ACTUAL thrown publisher open is an open failure.
                if(sourceBatchTrace!=null && !link.playerSourceConflicted
                        && link.track!=null && link.playerSource!=null) {
                    Object track=link.track.get(),selectedSource=link.playerSource.get();
                    if(track!=null && selectedSource!=null)
                        sourceBatchTrace.sourceScopedFirstOpenOutcome(track,
                            exactAlbumForLink(link),selectedSource,source,"ORIGINAL_OPEN_THROWN");
                }
                link.sourceOpened=false;
                link.sourceEverTouched=true;
            }
            releaseFirstOpenDescriptorPinForSource(source);
        }
    }

    void onExoSourceInstanceClose(Object source) {
        // Fail closed before the unmodified vendor close(), even if it throws.
        synchronized(this) {
            discardPendingFirstRead(source);
            markSourceTouched(source);
            NativeTrackSourceLink link=findBySource(source);
            if (link!=null) {
                link.sourceOpened=false;
                link.sourceEverTouched=true;
                mark(linkedSourceCloseCalls);
            }
            releaseFirstOpenDescriptorPinForSource(source);
        }
    }

    void onExoSourceInstanceOpen(Object source) {
        onExoSourceInstanceOpen(source,null,null,null);
    }

    void onExoSourceInstanceOpen(Object source,Long position,Long length,Long returnedLength) {
        if (sameExoSource(source)) mark(exoSourceInstancesOpened);
        synchronized(this) {
            markSourceTouched(source);
            NativeTrackSourceLink link=findBySource(source);
            if (link!=null) {
                // Called after the original vendor open() returned normally.
                link.sourceOpened=true;
                link.sourceEverTouched=true;
                link.sourceAlbumReadAfterOpen=false;
                if (link.albumInstance!=null && link.albumInstance.get()!=null)
                    mark(trackSourceAlbumOpenLinks);
                mark(trackSourceOpenLinks);
                traceStage(NativeSourceBatchTrace.Stage.S07_DATASOURCE_OPEN,link);
                if(sourceBatchTrace!=null && !link.playerSourceConflicted
                        && link.track!=null && link.playerSource!=null)
                    {
                        Object track=link.track.get(),selectedSource=link.playerSource.get();
                        Object album=exactAlbumForLink(link);
                        sourceBatchTrace.sourceScopedFirstOpenOutcome(track,album,
                            selectedSource,source,"ORIGINAL_OPEN_RETURNED");
                        Object descriptor=link.descriptor==null?null:link.descriptor.get();
                        Object outerFactory=link.factoryResult==null?null:link.factoryResult.get();
                        Object[] nested=exactNestedFactoryForOpenedSource(source,outerFactory,link);
                        sourceBatchTrace.originalOpen(track,album,selectedSource,
                            source,position,length,returnedLength);
                        sourceBatchTrace.sourceScopedFirstOpenDescriptor(track,album,selectedSource,
                            descriptor,outerFactory,nested[0],(String)nested[1],source,
                            link.sourceInstance!=null && link.sourceInstance.get()==source);
                        rememberPendingFirstRead(source,track,album,selectedSource);
                    }
            }
        }
    }

    private void markDistinctLinkedReadSource(Object source) {
        if (source==null) return;
        for (int i=distinctLinkedReadSources.size()-1;i>=0;i--) {
            Object prior=distinctLinkedReadSources.get(i).get();
            if (prior==source) return;
            if (prior==null) distinctLinkedReadSources.remove(i);
        }
        if (distinctLinkedReadSources.size()>=16)
            distinctLinkedReadSources.remove(0);
        distinctLinkedReadSources.add(new WeakReference<>(source));
        mark(trackSourceDistinctPositiveReads);
    }

    /** Invoked before publisher read(), not after its first bytes. */
    synchronized void onExoSourceInstanceReadAttempt(Object source) {
        NativeTrackSourceLink link=findBySource(source);
        if(link!=null && link.sourceEverTouched)return;
        markSourceTouched(source);
        if(link!=null)link.sourceEverTouched=true;
    }

    void onExoSourceInstanceRead(Object source,int count) {
        onExoSourceInstanceReadAttempt(source);
        // No additional hot-path scan when the finite successful-open window is empty.
        if(count>0 && hasPendingFirstReads)witnessFirstPositiveRead(source);
        // Privacy-safe, bounded first reads only. No buffers, offsets,
        // DataSpec, titles, URLs, content or vendor toString() are inspected.
        if (count > 0 && firstAtMost(exoSourceReadProbeBudget,16)
                && sameExoSource(source))
            mark(exoSourceInstancesRead);
        if (count > 0 && hasTrackSourceLink
                && (trackSourceReadProbeBudget.get()<16
                    || trackSourceUnopenedProbeBudget.get()<16)) {
            if (!firstAtMost(trackSourceReadInspectionBudget,256)) {
                firstAtMost(trackSourceInspectionExhausted,1);
                return; // bounded weak-link scan, not indefinite on read()
            }
            synchronized(this) {
                NativeTrackSourceLink link=findBySource(source);
                if (link==null) return;
                if (link.sourceOpened) {
                    if (firstAtMost(trackSourceReadProbeBudget,16)) {
                        mark(trackSourceReadLinks);
                        // Source-qualified first read now comes from the
                        // independent successful-open one-shot witness above.
                        // Keep this legacy process-wide link counter unchanged.
                        if (!link.sourceReadAfterOpen) {
                            link.sourceReadAfterOpen=true;
                            markDistinctLinkedReadSource(source);
                        }
                        if (!link.sourceAlbumReadAfterOpen
                                && link.albumInstance!=null
                                && link.albumInstance.get()!=null) {
                            link.sourceAlbumReadAfterOpen=true;
                            mark(trackSourceAlbumReadLinks);
                        }
                    }
                } else if (firstAtMost(trackSourceUnopenedProbeBudget,16)) {
                    // A positive read without our observed successful open
                    // is an UNVERIFIED source/lineage, not chain proof.
                    mark(trackSourceUnopenedReads);
                }
            }
        }
    }

    void onExoOpen() { mark(exoOpenResults); }
    void onExoReadResult(int result) {
        if (result > 0) mark(exoPositiveReads);
        else if (result == -1) mark(exoEndOfSource);
    }
    void onExoFailure() { mark(exoFailures); }

    void onFileInfoResult() { fileInfoResults.incrementAndGet(); }

    void onDirectDownloadInfoResult() { directDownloadInfoResults.incrementAndGet(); }

    void onReader(int candidate, boolean wasPassedToExtractor) {
        if (candidate == 0) reader0.incrementAndGet();
        else if (candidate == 1) reader1.incrementAndGet();
        if (wasPassedToExtractor) sameObjectReads.incrementAndGet();
    }

    void onExtractorSource(int candidate) {
        if (candidate == 0) extractor0.incrementAndGet();
        else if (candidate == 1) extractor1.incrementAndGet();
        else extractorOther.incrementAndGet();
    }

    void onReadReturn(int count) {
        if (count > 0) positiveReads.incrementAndGet();
        else if (count < 0 && count != Integer.MIN_VALUE)
            endOfSourceReads.incrementAndGet();
    }

    void onReadException() {
        failedReads.incrementAndGet();
    }

    private static String band(long count) {
        if (count <= 0) return "NONE";
        if (count == 1) return "ONE";
        if (count <= 8) return "FEW";
        return "MANY";
    }

    private static String event(String category, AtomicLong counter) {
        return "event=AUDIO_STAGE_B_SUMMARY;origin=" + category
            + ";error=" + band(counter.get()) + ";thread=OTHER";
    }

    String[] exportLines() {
        return new String[] {
            event("FILEINFO_DTO", fileInfoResults),
            event("DOWNLOADINFO_DTO", directDownloadInfoResults),
            event("READER_0", reader0),
            event("READER_1", reader1),
            event("EXTRACTOR_0", extractor0),
            event("EXTRACTOR_1", extractor1),
            event("EXTRACTOR_OTHER", extractorOther),
            event("SAME_SOURCE_OBJECT", sameObjectReads),
            event("POSITIVE_READS", positiveReads),
            event("SOURCE_END", endOfSourceReads),
            event("READ_EXCEPTIONS", failedReads),
            event("EXO_FACTORY_CREATED", exoFactoryResults),
            event("EXO_OPEN_OK", exoOpenResults),
            event("EXO_READ_POSITIVE", exoPositiveReads),
            event("EXO_SOURCE_END", exoEndOfSource),
            event("EXO_IO_FAILURE", exoFailures),
            event("EXO_DESCRIPTOR_BUILT", exoDescriptorResults),
            event("EXO_SAME_DESCRIPTOR", exoFactorySameDescriptor),
            event("EXO_SOURCE_INSTANCE", exoSourceInstancesCreated),
            event("EXO_INSTANCE_OPENED", exoSourceInstancesOpened),
            event("EXO_INSTANCE_READ", exoSourceInstancesRead),
            event("NATIVE_TRACK_FLOW_EMIT", nativeTrackFlowEmits),
            event("NATIVE_TRACK_SOURCE_REQUEST", nativeTrackSourceRequests),
            event("FLOW_TRACK_SAME_OBJECT", flowTrackSourceSameObject),
            event("TRACK_WRAPPER_LINK", nativeTrackWrapperLinks),
            event("TRACK_WRAPPER_LINK_RESTORED", nativeTrackWrapperLinksRestored),
            event("TRACK_WRAPPER_SAME_TRACK_PARALLEL",nativeTrackWrapperSameTrackParallel),
            event("TRACK_WRAPPER_SAME_IDENTITY_REFRESH",nativeTrackWrapperSameIdentityRefresh),
            event("TRACK_WRAPPER_IDENTITY_CONFLICT",nativeTrackWrapperIdentityConflict),
            event("TRACK_WRAPPER_LINK_RESTORED_WITH_SAME_TRACK_SIBLING",
                nativeTrackWrapperRestoredWithSameTrackSibling),
            event("WRAPPER_MAIN_SOURCE", wrapperMainSourceRequests),
            event("WRAPPER_DESCRIPTOR_LINK", wrapperDescriptorLinks),
            event("ORIGINAL_MEDIAITEM_SOURCE_ANCHOR", originalMediaItemAnchors),
            event("ORIGINAL_MEDIAITEM_DESCRIPTOR_LINK", originalMediaItemDescriptors),
            event("ORIGINAL_MEDIAITEM_IDENTITY_CONFLICT", originalMediaItemConflicts),
            event("ORIGINAL_CHILD_HOOK_REGISTERED", originalChildHookRegistered),
            event("ORIGINAL_CHILD_ENTER", originalChildEntered),
            event("ORIGINAL_CHILD_CREATOR_MATCH", originalChildCreatorMatched),
            event("ORIGINAL_CHILD_CREATOR_MISSING", originalChildCreatorMissing),
            event("ORIGINAL_CHILD_ITEM_NULL", childNullItem),
            event("ORIGINAL_CHILD_NO_ITEM_ANCHORS", childNoAnchors),
            event("ORIGINAL_CHILD_LIVE_OTHER_ITEM_ANCHOR", childLiveDifferentItem),
            event("ORIGINAL_CHILD_ONLY_EXPIRED_ITEM_ANCHORS", childOnlyExpiredItems),
            event("ORIGINAL_CHILD_ITEM_ANCHOR_DUPLICATE", childDuplicateItemAnchor),
            event("ORIGINAL_CHILD_ITEM_ANCHOR_CONFLICT", childConflictedItemAnchor),
            event("ORIGINAL_CHILD_WEAK_WRAPPER_LOST", childWeakWrapperLost),
            event("ORIGINAL_CHILD_WEAK_SOURCE_LOST", childWeakSourceLost),
            event("ORIGINAL_CHILD_WRAPPER_LINK_MISSING", childWrapperLinkMissing),
            event("ORIGINAL_CHILD_WRAPPER_LINK_AMBIGUOUS", childWrapperLinkAmbiguous),
            event("ORIGINAL_CHILD_ORIGINAL_TRACK_ALBUM_REJECT", childOriginalCreatorRejected),
            event("ORIGINAL_CHILD_BETA_CREATOR_REJECT", childBetaCreatorRejected),
            event("ORIGINAL_CHILD_CALLER_CONTEXT_UNAVAILABLE",
                childCallerContextUnavailable),
            event("ORIGINAL_CHILD_CALLER_PAIR_SAME_ITEM", childCallerPairSameItem),
            event("ORIGINAL_CHILD_CALLER_PAIR_DIFFERENT_ITEM",
                childCallerPairDifferentItem),
            event("ORIGINAL_CHILD_CALLER_PAIR_AMBIGUOUS",
                childCallerPairAmbiguous),
            event("ORIGINAL_CHILD_CALLER_OWNER_ONLY", childCallerOwnerOnly),
            event("ORIGINAL_CHILD_CALLER_CONFIG_ONLY", childCallerConfigOnly),
            event("ORIGINAL_CHILD_CALLER_NO_MATCH", childCallerNoMatch),
            event("ORIGINAL_CHILD_COROUTINE_SOURCE_SCOPE_MATCH", childCoroutineScopeMatch),
            event("ORIGINAL_CHILD_COROUTINE_SOURCE_SCOPE_REJECT", childCoroutineScopeReject),
            event("ORIGINAL_CHILD_COROUTINE_DESCRIPTOR_LINK", childCoroutineDescriptorLinks),
            event("ORIGINAL_CHILD_COROUTINE_ITEM_EXACT_CURRENT_SCOPE",
                childCoroutineItemExactCurrentScope),
            event("ORIGINAL_CHILD_COROUTINE_ITEM_EXACT_NESTED_SCOPE",
                childCoroutineItemExactNestedScope),
            event("ORIGINAL_CHILD_COROUTINE_ITEM_AMBIGUOUS",childCoroutineItemAmbiguous),
            event("ORIGINAL_CHILD_COROUTINE_ITEM_MISSING",childCoroutineItemMissing),
            event("ORIGINAL_CHILD_COROUTINE_ITEM_CONFLICT",childCoroutineItemConflict),
            event("B108_CHILD_CALL_PROOF_PINNED",childCallProofPinned),
            event("B108_CHILD_CALL_PROOF_ACCEPTED",childCallProofAccepted),
            event("B108_CHILD_CALL_PROOF_REJECTED",childCallProofRejected),
            event("ORIGINAL_CHILD_SETTER_MATCH", originalChildSetterMatched),
            event("ORIGINAL_CHILD_SETTER_MISSING", originalChildSetterMissing),
            event("ORIGINAL_CHILD_SETTER_SOURCE_DIFFERENT",
                originalChildSetterSourceDifferent),
            event("TRACK_DESCRIPTOR_FACTORY_LINK", trackDescriptorFactoryLinks),
            event("TRACK_FACTORY_SOURCE_LINK", trackFactorySourceLinks),
            event("TRACK_SOURCE_OPEN_LINK", trackSourceOpenLinks),
            event("TRACK_SOURCE_READ_LINK", trackSourceReadLinks),
            event("FIRST_READ_PROOF_REGISTERED", firstReadProofRegistered),
            event("FIRST_READ_PROOF_MATCHED", firstReadProofMatched),
            event("FIRST_READ_PROOF_EXPIRED", firstReadProofExpired),
            event("FIRST_READ_PROOF_EVICTED", firstReadProofEvicted),
            event("FIRST_READ_PROOF_INVALIDATED", firstReadProofInvalidated),
            event("FIRST_READ_PROOF_IDENTITY_LOST", firstReadProofIdentityLost),
            event("FIRST_READ_PROOF_CONFLICT", firstReadProofConflict),
            event("NATIVE_TRACK_WRAPPER_CONSTRUCTED", nativeTrackWrapperConstructed),
            event("TCA_CREATOR_OWNER_ENTER", tcaCreatorOwnerEnter),
            event("TCA_CREATOR_OWNER_NULL", tcaCreatorOwnerNull),
            event("TCA_CREATOR_TRACK_FIELD_READ", tcaCreatorTrackFieldRead),
            event("TCA_CREATOR_TRACK_FIELD_NULL", tcaCreatorTrackFieldNull),
            event("TCA_CREATOR_TRACK_FIELD_FAILED", tcaCreatorTrackFieldFailed),
            event("TCA_CREATOR_WRAPPER_CONSTRUCTED", tcaCreatorWrapperConstructed),
            event("TCA_CREATOR_WRAPPER_NO_TRACK", tcaCreatorWrapperNoTrack),
            event("TCA_CREATOR_WRAPPER_NOT_FLOW", tcaCreatorWrapperNotFlow),
            event("TCA_CREATOR_WRAPPER_FLOW_MATCH", tcaCreatorWrapperFlowMatch),
            event("TCA_CREATOR_WRAPPER_NO_ALBUM", tcaCreatorWrapperNoAlbum),
            event("TCA_CREATOR_WRAPPER_ALBUM_LINK", tcaCreatorWrapperAlbumLink),
            event("NATIVE_MAIN_SOURCE_ENTER", nativeMainSourceEnters),
            event("NATIVE_TRACK_CONTINUATION_CONSTRUCTED", nativeTrackContinuationConstructed),
            event("TRACK_CONTINUATION_RECOVERED", trackContinuationRecovered),
            event("TRACK_CONTINUATION_CONFLICT", trackContinuationConflict),
            event("NATIVE_MAIN_CONTINUATION_CONSTRUCTED", mainContinuationConstructed),
            event("MAIN_CONTINUATION_RECOVERED", mainContinuationRecovered),
            event("MAIN_CONTINUATION_CONFLICT", mainContinuationConflict),
            event("TRACK_SOURCE_UNOPENED_READ", trackSourceUnopenedReads),
            event("TRACK_SOURCE_DISTINCT_POSITIVE_READ", trackSourceDistinctPositiveReads),
            event("TRACK_SOURCE_CLOSE_LINK", linkedSourceCloseCalls),
            event("TRACK_SOURCE_READ_SCAN_EXHAUSTED", trackSourceInspectionExhausted),
            event("TRACK_ALBUM_CONSTRUCTOR_LINK", nativeTrackAlbumConstructorLinks),
            event("FLOW_TRACK_ALBUM_LINK", nativeTrackAlbumFlowLinks),
            event("TRACK_WRAPPER_ALBUM_LINK", trackWrapperAlbumLinks),
            event("TRACK_DESCRIPTOR_ALBUM_LINK", trackDescriptorAlbumLinks),
            event("TRACK_FACTORY_ALBUM_LINK", trackFactoryAlbumLinks),
            event("TRACK_SOURCE_ALBUM_LINK", trackSourceAlbumLinks),
            event("TRACK_SOURCE_ALBUM_OPEN_LINK", trackSourceAlbumOpenLinks),
            event("TRACK_SOURCE_ALBUM_READ_LINK", trackSourceAlbumReadLinks),
            event("TRACK_ALBUM_IDENTITY_CONFLICT", nativeTrackAlbumConflicts),
            event("TCA_CREATOR_NOT_FLOW_ALBUM_OBSERVED", creatorNotFlowAlbumObserved),
            event("TCA_CREATOR_NOT_FLOW_ALBUM_UNOBSERVED", creatorNotFlowAlbumUnobserved),
            event("TCA_CREATOR_FLOW_LATER_SAME_TRACK", creatorFlowLaterSameTrack),
            event("TCA_CREATOR_FLOW_LATER_ALBUM_OBSERVED", creatorFlowLaterAlbumObserved),
            // Strict triple-proof legacy status remains intentionally read-only;
            // separate BETA stage counters below make real audio proof explicit.
            "event=AUDIO_STAGE_B_STATUS;origin=CELIKOM_REPLACEMENT;error=NOT_CONNECTED;thread=OTHER",
            event("FIRST_OPEN_HOOK_ENTERED",firstOpenHookEntered),
            event("FIRST_OPEN_CANDIDATE_REJECTED",firstOpenCandidateRejected),
            event("FIRST_OPEN_SOURCE_NULL",firstOpenSourceNull),
            event("FIRST_OPEN_FACTORY_BIRTHS_SATURATED",firstOpenFactoryBirthsSaturated),
            event("FIRST_OPEN_TOUCHED_HISTORY_SATURATED",firstOpenTouchedHistorySaturated),
            event("FIRST_OPEN_SOURCE_ALREADY_TOUCHED",firstOpenSourceAlreadyTouched),
            event("FIRST_OPEN_BIRTH_NOT_FOUND",firstOpenBirthNotFound),
            event("FIRST_OPEN_BIRTH_AMBIGUOUS",firstOpenBirthAmbiguous),
            event("FIRST_OPEN_BIRTH_CONFLICTED",firstOpenBirthConflicted),
            event("FIRST_OPEN_FACTORY_WEAK_LOST",firstOpenFactoryWeakLost),
            event("FIRST_OPEN_LINK_MISSING",firstOpenLinkMissing),
            event("FIRST_OPEN_FACTORY_LINK_MISMATCH",firstOpenFactoryLinkMismatch),
            event("FIRST_OPEN_DESCRIPTOR_LOST",firstOpenDescriptorLost),
            event("FIRST_OPEN_TRACK_LOST",firstOpenTrackLost),
            event("FIRST_OPEN_WRAPPER_LOST",firstOpenWrapperLost),
            event("FIRST_OPEN_ALREADY_OPENED",firstOpenAlreadyOpened),
            event("FIRST_OPEN_ALREADY_TOUCHED",firstOpenAlreadyTouched),
            event("FIRST_OPEN_READ_AFTER_OPEN",firstOpenReadAfterOpen),
            event("FIRST_OPEN_SIBLING_TOUCHED",firstOpenSiblingTouched),
            event("FIRST_OPEN_WRAPPER_LINK_MISSING",firstOpenWrapperLinkMissing),
            event("FIRST_OPEN_WRAPPER_LINK_AMBIGUOUS",firstOpenWrapperLinkAmbiguous),
            event("FIRST_OPEN_WRAPPER_LINK_REBOUND",firstOpenWrapperLinkRebound),
            event("FIRST_OPEN_FACTORY_LINK_MISSING",firstOpenFactoryLinkMissing),
            event("FIRST_OPEN_FACTORY_LINK_AMBIGUOUS",firstOpenFactoryLinkAmbiguous),
            event("FIRST_OPEN_FACTORY_LINK_REBOUND",firstOpenFactoryLinkRebound),
            event("FIRST_OPEN_ORIGINAL_CREATOR_MISSING",firstOpenOriginalCreatorMissing),
            event("FIRST_OPEN_BETA_CREATOR_MISSING",firstOpenBetaCreatorMissing),
            event("FIRST_OPEN_CREATOR_TRACK_MISMATCH",firstOpenCreatorTrackMismatch),
            event("FIRST_OPEN_CREATOR_TOKEN_MISSING",firstOpenCreatorTokenMissing),
            event("FIRST_OPEN_ALBUM_MISMATCH",firstOpenAlbumMismatch),
            event("FIRST_OPEN_CANDIDATE_ACCEPTED",firstOpenCandidateAccepted),
            event("FIRST_OPEN_SETTER_MATCH",firstOpenSetterMatch),
            event("FIRST_OPEN_SETTER_MISSING",firstOpenSetterMissing),
            event("FIRST_OPEN_DEFERRED_ARM_CALLED",firstOpenDeferredArmCalled),
            event("FIRST_OPEN_DEFERRED_ARM_ACCEPTED",firstOpenDeferredArmAccepted),
            event("FIRST_OPEN_DEFERRED_ARM_REJECTED",firstOpenDeferredArmRejected),
            event("FIRST_OPEN_COMMITTED_LINK_SAVED",firstOpenCommittedLinkSaved),
            event("FIRST_OPEN_COMMITTED_LINK_MISSING",firstOpenCommittedLinkMissing),
            event("FIRST_OPEN_ARM_EXCEPTION",firstOpenArmExceptions),
            event("LIVE_PERIOD_SOURCE_LOOKUP_CALL",liveLinkedSourceLookups),
            event("LIVE_PERIOD_SOURCE_CREATOR_MATCH",liveLinkedSourceCreatorMatched),
            event("LIVE_PERIOD_SOURCE_CREATOR_MISSING",liveLinkedSourceCreatorMissing),
            event("LIVE_PERIOD_SOURCE_WRAPPER_LINK_MISSING",liveLinkedSourceWrapperLinkMissing),
            event("LIVE_PERIOD_SOURCE_LINK_MISMATCH",liveLinkedSourceLinkMismatch),
            event("LIVE_PERIOD_SOURCE_FACTORY_LINK_UNBOUND",liveLinkedSourceFactorySourceUnbound),
            event("LIVE_PERIOD_SOURCE_INSTANCE_NOT_LINKED",liveLinkedSourceInstanceNotLinked),
            event("LIVE_PERIOD_SOURCE_INSTANCE_WEAK_LOST",liveLinkedSourceInstanceWeakLost),
            event("LIVE_PERIOD_SOURCE_REVERSE_LINK_MISMATCH",liveLinkedSourceReverseLinkMismatch),
            event("LIVE_PERIOD_SOURCE_BETA_RECHECK_FAILED",liveLinkedSourceBetaRecheckFailed),
            event("LIVE_PERIOD_SOURCE_ALBUM_MISMATCH",liveLinkedSourceAlbumMismatch),
            event("LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH",liveLinkedSourceCommittedMatch),
            event("LIVE_PERIOD_SOURCE_COMMITTED_LINK_MISMATCH",liveLinkedSourceCommittedMismatch),
            event("LIVE_PERIOD_SOURCE_COMMITTED_LINK_AMBIGUOUS",liveLinkedSourceCommittedAmbiguous),
            event("LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH",
                liveLinkedSourceCommittedWrapperReboundMatch),
            event("LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MISMATCH",
                liveLinkedSourceCommittedWrapperReboundMismatch),
            event("LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING",
                liveLinkedSourceCommittedPlayerSourceMissing),
            event("LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED",liveLinkedSourceResolved),
            event("DESCRIPTOR_PLAYER_SOURCE_BOUND",descriptorPlayerSourceBound),
            event("DESCRIPTOR_PLAYER_SOURCE_MISSING",descriptorPlayerSourceMissing),
            event("DESCRIPTOR_PLAYER_SOURCE_CONFLICT",descriptorPlayerSourceConflict),
            event("FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH",firstOpenPlayerSourceBindingMatch),
            event("FIRST_OPEN_PLAYER_SOURCE_BINDING_MISSING",firstOpenPlayerSourceBindingMissing),
            event("FIRST_OPEN_PLAYER_SOURCE_BINDING_MISMATCH",firstOpenPlayerSourceBindingMismatch)
        };
    }
}
