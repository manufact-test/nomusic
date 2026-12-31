package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.ComponentName;
import android.content.pm.ProviderInfo;
import android.content.pm.ApplicationInfo;
import dalvik.system.DexClassLoader;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * CELIKOM's independently signed Yandex clone module. The owner-approved audio
 * experiment follows the F_ckCensor FileInfo route: a successful, correlated
 * FileInfo response receives a signed CELIKOM MP3 URL and a marker key whose
 * Cipher operations pass the MP3 bytes through unchanged. Unrelated Cipher
 * instances and unrelated tracks keep their original behavior. The module
 * remains scoped only to the CELIKOM clone package.
 */
public final class ExitCallsiteWitness extends XposedModule {
    private static final String PACKAGE = "pro.celikom.yandex.nativeclonelab";
    private static final String TAG = "CELIKOM_A1_EXIT_WITNESS";
    // Manifest source is rewritten only on the disposable own clone, never stock.
    private static final String STOCK_AUTHORITY =
        "com.yandex.preinstallsatellite.appmetrica.provider";
    private static final String CLONE_AUTHORITY =
        PACKAGE + ".provider.7e1ef82da0d52923";
    private static final String PASSPORT_DIAGNOSTIC_FILE = "celikom-a1-passport-diagnostics.txt";
    private static final String PASSPORT_PROCESS = PACKAGE + ":passport";
    // The matching resource in authenticator.xml and sync-adapter XML is
    // exclusively rewritten on the own clone; never claim stock's account type.
    private static final String STOCK_ACCOUNT_TYPE = "com.yandex.passport";
    // Own distinct type must follow the verified 2025 Passport SDK's
    // startsWith("com.yandex.passport") accountType validator contract.
    // Never equal the publisher's authenticator type itself.
    private static final String OWN_ACCOUNT_TYPE =
        STOCK_ACCOUNT_TYPE + "." + PACKAGE;
    private static final String DIAGNOSTIC_BUTTON_TAG = "celikom_a1_diagnostic_export";
    private static volatile NativeOwnerControlPlane nativeOwnerControl;
    private static final Map<javax.crypto.Cipher,Boolean> FCK_PASSTHROUGH_CIPHERS =
        Collections.synchronizedMap(new WeakHashMap<javax.crypto.Cipher,Boolean>());
    private static final FileInfoPlaybackCorrelation FILEINFO_CORRELATION =
        new FileInfoPlaybackCorrelation();
    private static final MainlineAuditSummary MAINLINE_AUDIT = new MainlineAuditSummary();
    private static final DiagnosticSessionBuffer MAINLINE_DIAGNOSTIC_SESSION =
        new DiagnosticSessionBuffer();
    private static final NativeCurrentSongStatusTrace CUSTOMER_SONG_STATUS_TRACE =
        new NativeCurrentSongStatusTrace();
    // MAINLINE-1 is the owner-accepted FileInfo/Cipher replacement path.
    // Historical PCM, Renderer and Child/Factory experiments remain read-only.
    private static final String DIAGNOSTIC_BUILD =
        "MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210";
    private static final boolean SOURCE_FIRST_BATCH_READ_ONLY = true;
    // A1-509: bounded owner-only diagnostics for existing public Track ID candidates.
    // These records observe existing values only; no candidate is fed back into ID-A.
    private static final String PUBLIC_TRACK_ID_DIAGNOSTIC_BUILD =
        "A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223";
    private static final Object PUBLIC_TRACK_ID_DIAGNOSTIC_LOCK = new Object();
    private static final java.util.LinkedHashSet<String> PUBLIC_TRACK_ID_DIAGNOSTIC_KEYS =
        new java.util.LinkedHashSet<>();
    private static int publicTrackIdDiagnosticEvents;
    private static final int MAX_PUBLIC_TRACK_ID_DIAGNOSTIC_EVENTS = 384;
    // A1-511: exact current Period -> Source -> creator Track -> public ID.
    // Read-only, bounded and separate from ID-A/status/CTA state.
    private static final String CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_BUILD =
        "A1_511_CURRENT_PERIOD_SOURCE_CREATOR_ID_20261223";
    private static final Object CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_LOCK = new Object();
    private static final Set<String> CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_KEYS =
        new HashSet<>();
    private static int currentPeriodSourceIdDiagnosticEvents;
    private static final int MAX_CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_EVENTS = 192;
    // A1-512 critical owner-only archive survives the bounded session's
    // middle-tail truncation. It contains only the capped ID-B join and
    // exact FileInfo/TCA candidate records; no new runtime hook is added.
    private static final Object A1_512_CRITICAL_ARCHIVE_LOCK = new Object();
    private static final ArrayList<String> A1_512_CRITICAL_ARCHIVE = new ArrayList<>();
    private static final int MAX_A1_512_CRITICAL_ARCHIVE_EVENTS = 768;
    private static long a1_512CriticalArchiveDropped;

    private static void archiveA1512CriticalEvent(String line) {
        if(line==null)return;
        synchronized(A1_512_CRITICAL_ARCHIVE_LOCK) {
            if(A1_512_CRITICAL_ARCHIVE.size()>=MAX_A1_512_CRITICAL_ARCHIVE_EVENTS) {
                a1_512CriticalArchiveDropped++;
                return;
            }
            A1_512_CRITICAL_ARCHIVE.add(line);
        }
    }

    // A1-585 owner-only status trace is independent of the general journal
    // and the A1-512 archive. First-song evidence is retained if its tail drops.
    // Only bounded stage, reason and ephemeral object tokens are stored.

    // A1-586: candidate references observed by the EXISTING original
    // period-prepare and signed child-birth callbacks. This is NOT an ID-B
    // detector and cannot authorize GET or an action. Each candidate is
    // independently revalidated against the exact currently selected live
    // Timeline/Source by the frozen original renderer witness, then against
    // the unchanged A1-513 child/period/DataSource/issuer proof.
    private static final class A1586CandidateRef {
        final java.lang.ref.WeakReference<Object> source,value;
        final long epoch;
        A1586CandidateRef(Object s,Object v,long e) {
            source=new java.lang.ref.WeakReference<>(s);
            value=new java.lang.ref.WeakReference<>(v);
            epoch=e;
        }
    }
    private static final Object A1_586_STATUS_REFS_LOCK=new Object();
    private static final java.util.ArrayDeque<A1586CandidateRef>
        A1_586_PERIOD_REFS=new java.util.ArrayDeque<>(),
        A1_586_CHILD_REFS=new java.util.ArrayDeque<>();
    private static final int MAX_A1_586_STATUS_REFERENCES=24;

    private static void rememberA1586Reference(
            java.util.ArrayDeque<A1586CandidateRef> list,
            Object source,Object value,long epoch) {
        if(source==null||value==null||epoch<0L)return;
        synchronized(A1_586_STATUS_REFS_LOCK) {
            for(A1586CandidateRef prior:list) {
                if(prior.epoch==epoch&&prior.source.get()==source
                        &&prior.value.get()==value)return;
            }
            list.addLast(new A1586CandidateRef(source,value,epoch));
            while(list.size()>MAX_A1_586_STATUS_REFERENCES)
                list.removeFirst();
        }
        if(epoch==1L) {
            NativeCurrentSong.State current=CURRENT_CUSTOMER_SONG.state();
            recordA1585Status(list==A1_586_CHILD_REFS
                    ?"A1587_FIRST_CHILD_OBSERVED":"A1587_FIRST_PERIOD_OBSERVED",
                "OBSERVED","PASSIVE_ORIGINAL_GRAPH",
                current==null?-1L:current.ownerEpoch,epoch,
                current==null?-1L:current.revision,source,true);
            wakeA1587FirstLateStatus("ORIGINAL_GRAPH");
        }
    }

    private static Object[] selectedA1586OriginalStatusCandidate(
            Object source,long epoch) {
        if(source==null||epoch<0L)return null;
        final java.util.ArrayList<Object> periods=new java.util.ArrayList<>();
        final java.util.ArrayList<Object> children=new java.util.ArrayList<>();
        synchronized(A1_586_STATUS_REFS_LOCK) {
            for(A1586CandidateRef ref:A1_586_PERIOD_REFS)
                if(ref.epoch==epoch&&ref.source.get()==source
                        &&ref.value.get()!=null)
                    periods.add(ref.value.get());
            for(A1586CandidateRef ref:A1_586_CHILD_REFS)
                if(ref.epoch==epoch&&ref.source.get()==source
                        &&ref.value.get()!=null)
                    children.add(ref.value.get());
        }
        Object selectedPeriod=null,selectedItem=null;
        for(Object period:periods)for(Object item:children) {
            if(!NATIVE_RENDERER_EVIDENCE.exactCurrentOriginalMediaItemForPeriod(
                    period,source,item))continue;
            if(selectedPeriod!=null&&(selectedPeriod!=period||selectedItem!=item))
                return null; // ambiguous candidate graph: FAIL CLOSED
            selectedPeriod=period;selectedItem=item;
        }
        return selectedPeriod==null?null:new Object[]{selectedPeriod,source,selectedItem};
    }


    // A1-587: one bounded first-original-source status-only continuation.
    // The A1-562 signed proof must already be fully accepted. These weak
    // references never create an ID or grant GET/POST eligibility.
    private static final Object A1_587_FIRST_STATUS_LOCK=new Object();
    private static java.lang.ref.WeakReference<Object> a1587FirstSource,
        a1587FirstHolder,a1587FirstDataSource;
    private static long a1587FirstSetterEpoch=-1L,a1587FirstOwnerEpoch=-1L,
        a1587FirstSessionRevision=-1L;

    private static void stageA1587FirstLateStatus(
            Object source,Object holder,Object dataSource,long setterEpoch,
            long ownerEpoch,long revision,String reason) {
        if(setterEpoch!=1L||source==null||holder==null||dataSource==null
                ||ownerEpoch<0L||revision<0L||reason==null
                ||!("CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN".equals(reason)
                    ||"SESSION_NOT_READY".equals(reason)
                    ||"PREPARED_SELECTED_DATASOURCE_NOT_EXACT".equals(reason)))
            return;
        synchronized(A1_587_FIRST_STATUS_LOCK) {
            a1587FirstSource=new java.lang.ref.WeakReference<>(source);
            a1587FirstHolder=new java.lang.ref.WeakReference<>(holder);
            a1587FirstDataSource=new java.lang.ref.WeakReference<>(dataSource);
            a1587FirstSetterEpoch=setterEpoch;
            a1587FirstOwnerEpoch=ownerEpoch;
            a1587FirstSessionRevision=revision;
        }
        recordA1585Status("A1587_FIRST_LATE_STATUS","WAITING",
            reason,ownerEpoch,setterEpoch,revision,source,true);
    }

    private static void clearA1587FirstLateStatus() {
        synchronized(A1_587_FIRST_STATUS_LOCK) {
            a1587FirstSource=null;
            a1587FirstHolder=null;
            a1587FirstDataSource=null;
            a1587FirstSetterEpoch=-1L;
            a1587FirstOwnerEpoch=-1L;
            a1587FirstSessionRevision=-1L;
        }
    }

    /**
     * Called only by existing original Period/selected-child and song-state
     * events. Never schedules a timer. Only the exact original signed
     * first-read tuple can eventually reach the existing A1-513 proof.
     */
    static void wakeA1587FirstLateStatus(String event) {
        synchronized(A1_587_FIRST_STATUS_LOCK) {
            if(a1587FirstSource==null)return;
        }
        A1562_PENDING_READ_HANDLER.post(()->{
            Object source,holder,dataSource;
            long setterEpoch,ownerEpoch,revision;
            synchronized(A1_587_FIRST_STATUS_LOCK) {
                if(a1587FirstSource==null)return;
                source=a1587FirstSource.get();
                holder=a1587FirstHolder==null?null:a1587FirstHolder.get();
                dataSource=a1587FirstDataSource==null?null:a1587FirstDataSource.get();
                setterEpoch=a1587FirstSetterEpoch;
                ownerEpoch=a1587FirstOwnerEpoch;
                revision=a1587FirstSessionRevision;
            }
            NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
            if(source==null||holder==null||dataSource==null||state==null
                    ||state.ownerEpoch!=ownerEpoch||state.revision!=revision
                    ||!state.signedIn||state.song==null
                    ||state.song.revision!=revision) {
                recordA1585Status("A1587_FIRST_LATE_WAKE","REJECTED",
                    "WEAK_REFERENCE_OR_SESSION_CHANGED",ownerEpoch,setterEpoch,
                    revision,source,true);
                clearA1587FirstLateStatus();
                return;
            }
            Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                    ||owner[1]!=source||owner[7]!=holder
                    ||!(owner[5] instanceof Long)
                    ||((Long)owner[5]).longValue()!=setterEpoch) {
                recordA1585Status("A1587_FIRST_LATE_WAKE","REJECTED",
                    "CURRENT_ORIGINAL_SOURCE_CHANGED",ownerEpoch,setterEpoch,
                    revision,source,true);
                clearA1587FirstLateStatus();
                return;
            }
            Object[] selected=selectedA1586OriginalStatusCandidate(source,setterEpoch);
            if(selected==null) {
                recordA1585Status("A1587_FIRST_LATE_WAKE","WAITING",
                    "SELECTED_CHILD_NOT_READY",ownerEpoch,setterEpoch,revision,source,true);
                return;
            }
            String ownerSetterId=owner[6] instanceof String?(String)owner[6]:null;
            StageBAudioEvidence.A1562SourceReadProof signed=
                STAGE_B_AUDIO.inspectA1562SignedPendingSourceRead(
                    source,owner[2],owner[3],owner[4],dataSource,
                    setterEpoch,ownerSetterId);
            if(signed==null||!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(signed.status)) {
                String reason=signed==null?"SIGNED_PROOF_MISSING":signed.status;
                recordA1585Status("A1587_FIRST_LATE_WAKE",
                    StageBAudioEvidence.isA1562PendingProofWaitStatus(reason)
                        ?"WAITING":"REJECTED",
                    reason,ownerEpoch,setterEpoch,revision,source,true);
                if(!StageBAudioEvidence.isA1562PendingProofWaitStatus(reason))
                    clearA1587FirstLateStatus();
                return;
            }
            String outcome=completeA1586LateExactStatusProof(
                signed,source,holder,dataSource,setterEpoch);
            if("EXACT_PROOF_CAPTURED".equals(outcome)
                    ||"DUPLICATE_OR_CONFLICT".equals(outcome))
                clearA1587FirstLateStatus();
            recordA1585Status("A1587_FIRST_LATE_WAKE",
                "EXACT_PROOF_CAPTURED".equals(outcome)?"ACCEPTED":"REJECTED",
                outcome,ownerEpoch,setterEpoch,revision,source,true);
        });
    }

    private static final Object A1_585_STATUS_ARCHIVE_LOCK=new Object();
    private static final java.util.LinkedHashSet<String> A1_585_STATUS_KEYS=
        new java.util.LinkedHashSet<>();
    private static final ArrayList<String> A1_585_STATUS_ARCHIVE=new ArrayList<>();
    private static final int MAX_A1_585_STATUS_EVENTS=384;
    private static long a1_585StatusRecorded,a1_585StatusDropped,a1_585StatusDeduped;

    static void recordA1585Status(String stage,String outcome,String reason,
            long ownerEpoch,long setterEpoch,long revision,Object source,boolean direct) {
        String sourceToken=source==null?"NONE":
            Integer.toHexString(System.identityHashCode(source));
        String key=stage+"|"+outcome+"|"+reason+"|"
            +ownerEpoch+"|"+setterEpoch+"|"+revision+"|"+sourceToken;
        String line=null;
        synchronized(A1_585_STATUS_ARCHIVE_LOCK) {
            a1_585StatusRecorded++;
            if(A1_585_STATUS_KEYS.contains(key)) {
                a1_585StatusDeduped++;
                return;
            }
            if(A1_585_STATUS_ARCHIVE.size()>=MAX_A1_585_STATUS_EVENTS) {
                a1_585StatusDropped++;
                return;
            }
            A1_585_STATUS_KEYS.add(key);
            line="event=A1_585_STATUS_TRACE"
                +";stage="+safeDiagnosticToken(stage)
                +";outcome="+safeDiagnosticToken(outcome)
                +";reason="+safeDiagnosticToken(reason)
                +";owner_epoch="+ownerEpoch
                +";setter_epoch="+setterEpoch
                +";revision="+revision
                +";source_token="+sourceToken
                +";first_source_since_launch="+(setterEpoch==1L?"YES":"NO")
                +";observed_at_ms="+android.os.SystemClock.elapsedRealtime();
            A1_585_STATUS_ARCHIVE.add(line);
        }
        if(direct) {
            Log.i(TAG,line);
            appendLocalDiagnosticEvent(line);
        }
    }

    private static void writeA1585StatusArchive(OutputStream output) throws IOException {
        final String[] lines;
        final long recorded,dropped,deduped;
        synchronized(A1_585_STATUS_ARCHIVE_LOCK) {
            lines=A1_585_STATUS_ARCHIVE.toArray(new String[0]);
            recorded=a1_585StatusRecorded;
            dropped=a1_585StatusDropped;
            deduped=a1_585StatusDeduped;
        }
        output.write(("event=A1_585_STATUS_ARCHIVE;phase=BEGIN;entries="
            +lines.length+";recorded="+recorded+";dropped="+dropped
            +";deduped="+deduped+"\n").getBytes(StandardCharsets.UTF_8));
        for(String line:lines)
            output.write((line+";archive_copy=YES\n").getBytes(StandardCharsets.UTF_8));
        output.write(("event=A1_585_STATUS_ARCHIVE;phase=END;entries="
            +lines.length+"\n").getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isA1512CriticalCandidateSource(String source) {
        return "FILEINFO_API_ARGUMENT".equals(source)
            ||"FILEINFO_RESPONSE_URL".equals(source)
            ||"TCA_CREATOR_CONSTRUCTOR_KEY".equals(source)
            ||"ORIGINAL_TRACK_SOURCE_CREATOR_ID".equals(source);
    }

    private static void writeA1512CriticalArchive(OutputStream output) throws IOException {
        final String[] lines;
        final long dropped;
        synchronized(A1_512_CRITICAL_ARCHIVE_LOCK) {
            lines=A1_512_CRITICAL_ARCHIVE.toArray(new String[0]);
            dropped=a1_512CriticalArchiveDropped;
        }
        output.write(("event=A1_512_CRITICAL_ARCHIVE;origin=IDB;error=BEGIN;events="
            +lines.length+";dropped="+dropped+"\n").getBytes(StandardCharsets.UTF_8));
        for(String line:lines)
            output.write((line+";archive_copy=YES\n").getBytes(StandardCharsets.UTF_8));
        output.write(("event=A1_512_CRITICAL_ARCHIVE;origin=IDB;error=END;events="
            +lines.length+";dropped="+dropped+"\n").getBytes(StandardCharsets.UTF_8));
        // A1-585 has a separate bounded journal; export it alongside A1-512.
        writeA1585StatusArchive(output);
    }

    private static final Object A1_512_ISSUER_CANDIDATE_LOCK = new Object();
    private static final ArrayList<A1512IssuerCandidate> A1_512_ISSUER_CANDIDATES =
        new ArrayList<>();
    private static final int MAX_A1_512_ISSUER_CANDIDATES = 16;
    private static final long A1_512_ISSUER_MAX_AGE_MS = 30_000L;
    private static long a1_512IssuerCandidateObserved;
    private static long a1_512IssuerCandidateEvicted;
    private static long a1_512IdbBindAttempts;
    private static long a1_512IdbBindSuccesses;
    private static long a1_512IdbBindRejected;
    private static long a1_512IssuerKeyMismatches;
    private static long a1_512IssuerCandidatesExpired;

    private static final class A1512IssuerCandidate {
        final String id;
        final long observedAtMs;
        A1512IssuerCandidate(String id,long observedAtMs) {
            this.id=id;
            this.observedAtMs=observedAtMs;
        }
    }

    private static final Object A1_512_IDB_JOIN_LOCK = new Object();
    private static final ArrayList<A1512IdBJoin> A1_512_IDB_JOINS = new ArrayList<>();
    private static final int MAX_A1_512_IDB_JOINS = 192;
    private static long a1_512IdbJoinAttempts;
    private static long a1_512IdbJoinSuccesses;
    private static long a1_512IdbJoinEvicted;
    private static long a1_512IdbJoinExpired;

    private static final Object CURRENT_IDB_SUBMISSION_PROOF_LOCK = new Object();
    private static NativeIdBCurrentSongIdentity.Proof currentIdBSubmissionProof;
    private static long currentIdBSubmissionProofAtMs;
    private static final NativeIdBStatusReadLatch CURRENT_IDB_STATUS_READ =
        new NativeIdBStatusReadLatch();

    private static final class A1512IdBJoin {
        // A1-562 read joins store the owner-selected SLOT_B holder here;
        // A1-513 MediaItem joins store the renderer Period here.
        final Object periodOrHolder,source,track,wrapper,album,mediaItem,dataSource;
        final long setterEpoch,observedAtMs;
        final String creatorKey,idbId,fileInfoStatus,fileInfoId;
        A1512IdBJoin(Object periodOrHolder,Object source,Object track,Object wrapper,Object album,
                Object mediaItem,long setterEpoch,String creatorKey,String idbId,
                String fileInfoStatus,String fileInfoId,long observedAtMs) {
            this(periodOrHolder,source,track,wrapper,album,mediaItem,setterEpoch,creatorKey,idbId,
                fileInfoStatus,fileInfoId,null,observedAtMs);
        }
        A1512IdBJoin(Object periodOrHolder,Object source,Object track,Object wrapper,Object album,
                Object mediaItem,long setterEpoch,String creatorKey,String idbId,
                String fileInfoStatus,String fileInfoId,Object dataSource,long observedAtMs) {
            this.periodOrHolder=periodOrHolder;
            this.source=source;
            this.track=track;
            this.wrapper=wrapper;
            this.album=album;
            this.mediaItem=mediaItem;
            this.dataSource=dataSource;
            this.setterEpoch=setterEpoch;
            this.creatorKey=creatorKey;
            this.idbId=idbId;
            this.fileInfoStatus=fileInfoStatus;
            this.fileInfoId=fileInfoId;
            this.observedAtMs=observedAtMs;
        }
    }


    /**
     * A1-562 independent A1-512 ID-B join. This is intentionally a separate
     * route from the strict A1-513 FileInfo/MediaItem join: the owner-selected
     * holder (with its live PeriodID predicate) is the key, never a fake item.
     */
    private static A1512IdBJoin findA1562SignedReadJoin(
            Object[] owner,StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object selectedReadDataSource) {
        if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]==null||!(owner[5] instanceof Long)||identity==null
                ||selectedReadDataSource==null
                ||identity.source!=owner[1]||identity.wrapper!=owner[2]
                ||identity.track!=owner[3]||identity.album!=owner[4]
                ||identity.setterEpoch>=0L
                    &&identity.setterEpoch!=((Long)owner[5]).longValue()
                ||identity.creatorKey!=null&&owner[6]!=null
                    &&!identity.creatorKey.equals(owner[6]))return null;
        long now=android.os.SystemClock.elapsedRealtime();
        long ownerEpoch=((Long)owner[5]).longValue();
        synchronized(A1_512_IDB_JOIN_LOCK) {
            for(int i=A1_512_IDB_JOINS.size()-1;i>=0;i--) {
                A1512IdBJoin join=A1_512_IDB_JOINS.get(i);
                if(!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(join.fileInfoStatus))
                    continue;
                long age=now-join.observedAtMs;
                if(age<0||age>A1_512_ISSUER_MAX_AGE_MS){
                    A1_512_IDB_JOINS.remove(i);a1_512IdbJoinExpired++;continue;
                }
                boolean idMatches=identity.creatorKey==null
                    ?join.creatorKey!=null&&join.idbId!=null
                        &&join.creatorKey.equals(join.idbId)
                        &&(owner[6]==null||join.idbId.equals(owner[6]))
                    :join.creatorKey!=null&&join.idbId!=null
                        &&join.creatorKey.equals(identity.creatorKey)
                        &&join.idbId.equals(identity.creatorKey);
                if(join.periodOrHolder==owner[7]&&join.source==identity.source
                        &&join.track==identity.track&&join.wrapper==identity.wrapper
                        &&join.album==identity.album&&join.mediaItem==null
                        &&join.setterEpoch==ownerEpoch&&idMatches
                        &&join.dataSource==selectedReadDataSource
                        &&join.fileInfoId==null)return join;
            }
        }
        return null;
    }

    /**
     * Read-only ID-B contribution identity. Requires the same current owner
     * Period/Source/Track/Wrapper/Album/Setter generation in:
     *   (1) A1-512 signed Source/DataSource read join, and
     *   (2) A1-513 exact selected MediaItem resolution.
     *
     * The returned ID is always the ID-B from the A1-512 join. No MediaSession
     * ID, publisherTrackId/ID-A, title, artist or neighbouring item is used.
     */
    static NativeIdBCurrentSongIdentity.Proof captureCurrentIdBContributionProof(
            NativeCurrentSong.State state) {
        return takeCurrentIdBContributionProof(state);
    }

    static NativeIdBCurrentSongIdentity.Proof takeCurrentIdBContributionProof(
            NativeCurrentSong.State state) {
        NativeIdBCurrentSongIdentity.Proof cached=null;
        synchronized(CURRENT_IDB_SUBMISSION_PROOF_LOCK) {
            long age=android.os.SystemClock.elapsedRealtime()-currentIdBSubmissionProofAtMs;
            if(currentIdBSubmissionProof!=null
                    &&age>=0L&&age<=A1_512_ISSUER_MAX_AGE_MS)
                cached=currentIdBSubmissionProof;
            currentIdBSubmissionProof=null;
            currentIdBSubmissionProofAtMs=0L;
        }
        if(cached!=null&&cached.matches(state)
                &&isCurrentIdBContributionProof(cached,state))return cached;
        return captureCurrentIdBContributionProofFromLive(state);
    }

    private static boolean rememberCurrentIdBSubmissionProof(
            NativeIdBCurrentSongIdentity.Proof candidate) {
        if(candidate==null)return false;
        synchronized(CURRENT_IDB_SUBMISSION_PROOF_LOCK) {
            if(currentIdBSubmissionProof!=null
                    &&currentIdBSubmissionProof.sameProof(candidate)) {
                currentIdBSubmissionProofAtMs=android.os.SystemClock.elapsedRealtime();
                return false;
            }
            currentIdBSubmissionProof=candidate;
            currentIdBSubmissionProofAtMs=android.os.SystemClock.elapsedRealtime();
            return true;
        }
    }

    private static NativeIdBCurrentSongIdentity.Proof captureCurrentIdBContributionProofFromLive(
            NativeCurrentSong.State state) {
        try {
            if(state==null||!state.signedIn||state.song==null
                    ||state.revision<0L||state.revision!=state.song.revision
                    ||state.ownerEpoch<0L)return null;
            NativeOwnerControlPlane control=nativeOwnerControl;
            if(control==null||!control.hasSession()
                    ||control.ownerEpoch()!=state.ownerEpoch)return null;
            NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
            if(live==null||!live.signedIn||live.song!=state.song
                    ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)
                return null;

            Object[] mediaWitness=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness();
            if(mediaWitness==null||mediaWitness.length<3
                    ||mediaWitness[0]==null||mediaWitness[1]==null||mediaWitness[2]==null)
                return null;
            Object period=mediaWitness[0];
            Object source=mediaWitness[1];
            Object mediaItem=mediaWitness[2];
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
                STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
            if(identity==null)return null;
            StageBAudioEvidence.A1513IdBMediaItemIdentity resolution=
                STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(
                    period,source,mediaItem,identity);
            Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            Object dataSource=identity.wrapper==null?null:
                STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(identity.wrapper,source);
            A1512IdBJoin readJoin=findA1562SignedReadJoin(owner, identity, dataSource);
            return captureCurrentIdBContributionProofAtRendererRead(
                state,period,source,identity,mediaItem,resolution,owner,readJoin);
        } catch(RuntimeException ignored) {
            return null;
        }
    }

    private static NativeIdBCurrentSongIdentity.Proof captureCurrentIdBContributionProofAtRendererRead(
            NativeCurrentSong.State state,
            Object period,
            Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object mediaItem,
            StageBAudioEvidence.A1513IdBMediaItemIdentity resolution,
            Object[] owner,
            A1512IdBJoin readJoin) {
        try {
            if(state==null||!state.signedIn||state.song==null
                    ||state.revision<0L||state.revision!=state.song.revision
                    ||state.ownerEpoch<0L||period==null||source==null
                    ||identity==null||mediaItem==null||resolution==null
                    ||owner==null||owner.length<8||!"MATCH".equals(owner[0])
                    ||!(owner[5] instanceof Long)||owner[7]==null
                    ||owner[1]!=source||owner[2]!=identity.wrapper
                    ||owner[3]!=identity.track||owner[4]!=identity.album)
                return null;

            NativeOwnerControlPlane control=nativeOwnerControl;
            if(control==null||!control.hasSession()
                    ||control.ownerEpoch()!=state.ownerEpoch)return null;
            NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
            if(live==null||!live.signedIn||live.song!=state.song
                    ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)
                return null;

            long setterEpoch=((Long)owner[5]).longValue();
            if(identity.setterEpoch!=setterEpoch
                    ||!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)
                        ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status))
                    ||identity.source!=source||identity.wrapper!=owner[2]
                    ||identity.track!=owner[3]||identity.album!=owner[4]
                    ||!NativeYandexTrackLink.isPublicTrackId(identity.creatorKey)
                    ||(identity.candidateId!=null
                        &&!identity.creatorKey.equals(identity.candidateId))
                    ||(identity.setterId!=null
                        &&!identity.creatorKey.equals(identity.setterId)))
                return null;

            Object dataSource=STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
                identity.wrapper,source);
            if(dataSource==null||readJoin==null
                    ||!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(readJoin.fileInfoStatus)
                    ||readJoin.periodOrHolder!=owner[7]||readJoin.source!=source
                    ||readJoin.track!=identity.track||readJoin.wrapper!=identity.wrapper
                    ||readJoin.album!=identity.album||readJoin.mediaItem!=null
                    ||readJoin.dataSource!=dataSource||readJoin.fileInfoId!=null
                    ||readJoin.setterEpoch!=setterEpoch
                    ||!NativeYandexTrackLink.isPublicTrackId(readJoin.idbId)
                    ||!readJoin.idbId.equals(identity.creatorKey)
                    ||!readJoin.idbId.equals(readJoin.creatorKey))
                return null;

            if(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
                    resolution,period,source,identity,mediaItem)
                    ||resolution.period!=period||resolution.source!=source
                    ||resolution.track!=identity.track
                    ||resolution.wrapper!=identity.wrapper
                    ||resolution.album!=identity.album
                    ||resolution.selectedMediaItem!=mediaItem
                    ||resolution.dataSource!=dataSource
                    ||resolution.setterEpoch!=setterEpoch
                    ||!readJoin.idbId.equals(resolution.setterId))
                return null;

            // Revalidate the live owner and account-bound song snapshot, but do
            // not re-read the transient selected MediaItem from the renderer.
            Object[] ownerAfter=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            NativeCurrentSong.State latest=CURRENT_CUSTOMER_SONG.state();
            if(ownerAfter==null||ownerAfter.length<8||!"MATCH".equals(ownerAfter[0])
                    ||ownerAfter[7]!=owner[7]||ownerAfter[1]!=source
                    ||ownerAfter[2]!=identity.wrapper||ownerAfter[3]!=identity.track
                    ||ownerAfter[4]!=identity.album||!(ownerAfter[5] instanceof Long)
                    ||((Long)ownerAfter[5]).longValue()!=setterEpoch
                    ||latest==null||!latest.signedIn||latest.song!=state.song
                    ||latest.revision!=state.revision||latest.ownerEpoch!=state.ownerEpoch
                    ||control.ownerEpoch()!=state.ownerEpoch)
                return null;

            return new NativeIdBCurrentSongIdentity.Proof(
                readJoin.idbId,state.song,state.revision,state.ownerEpoch,
                period,source,identity.track,identity.wrapper,identity.album,
                mediaItem,dataSource,setterEpoch);
        } catch(RuntimeException ignored) {
            return null;
        }
    }

    /**
     * A1-589 status-only completion from independent, already established
     * evidence. Unlike a read-data-source lookup, an A1-562 signed same-read
     * join proves that this exact Source and DataSource ACTUALLY returned
     * positive bytes. A1-513 still independently proves the exact current
     * Timeline MediaItem, child, prepared period and issuer. Fail closed if
     * either side is absent. Never grant submission rights here.
     */
    private static String attemptA1589CurrentExactStatusRead(
            NativeCurrentSong.State pinned,Object[] initialOwner) {
        if(pinned==null||pinned.song==null||initialOwner==null
                ||initialOwner.length<8||!"MATCH".equals(initialOwner[0])
                ||!(initialOwner[5] instanceof Long))
            return "NO_EXACT_CURRENT_OWNER";
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(control==null||!control.hasSession()
                ||control.ownerEpoch()!=pinned.ownerEpoch||live==null
                ||!live.signedIn||live.song!=pinned.song
                ||live.revision!=pinned.revision||live.ownerEpoch!=pinned.ownerEpoch)
            return "STATUS_SESSION_CHANGED";
        long epoch=((Long)initialOwner[5]).longValue();
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]!=initialOwner[7]||owner[1]!=initialOwner[1]
                ||owner[2]!=initialOwner[2]||owner[3]!=initialOwner[3]
                ||owner[4]!=initialOwner[4]||!(owner[5] instanceof Long)
                ||((Long)owner[5]).longValue()!=epoch)
            return "CURRENT_ORIGINAL_OWNER_CHANGED";
        Object[] selected=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness();
        if(selected==null||selected.length<3
                ||selected[0]==null||selected[1]!=owner[1]||selected[2]==null)
            selected=selectedA1586OriginalStatusCandidate(owner[1],epoch);
        if(selected==null||selected.length<3||selected[0]==null
                ||selected[1]!=owner[1]||selected[2]==null
                ||!NATIVE_RENDERER_EVIDENCE.exactCurrentOriginalMediaItemForPeriod(
                    selected[0],owner[1],selected[2]))
            return "CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN";
        Object period=selected[0],source=selected[1],item=selected[2];
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        if(identity==null||identity.source!=source
                ||identity.wrapper!=owner[2]||identity.track!=owner[3]
                ||identity.album!=owner[4]||identity.setterEpoch!=epoch
                ||!NativeYandexTrackLink.isPublicTrackId(identity.creatorKey))
            return "EXACT_SOURCE_IDENTITY_NOT_PROVEN";
        Object dataSource=STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
            identity.wrapper,source);
        // Actual recorded positive DataSource.read. No fabricated read proof.
        A1512IdBJoin readJoin=findA1562SignedReadJoin(owner,identity,dataSource);
        if(readJoin==null||!identity.creatorKey.equals(readJoin.idbId))
            return "NO_CURRENT_ACCEPTED_SIGNED_READ_JOIN";
        StageBAudioEvidence.A1513IdBMediaItemIdentity resolution=
            STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(
                period,source,item,identity);
        if(resolution!=null&&"NO_EXACT_ISSUER_EVIDENCE".equals(resolution.status))
            recordA1585Status("A1589_ISSUER_GATE","REJECTED",
                safeDiagnosticToken(resolution.issuerEvidenceStatus),
                pinned.ownerEpoch,epoch,pinned.revision,source,true);
        live=CURRENT_CUSTOMER_SONG.state();
        if(live==null||!live.signedIn||live.song!=pinned.song
                ||live.revision!=pinned.revision||live.ownerEpoch!=pinned.ownerEpoch)
            return "STATUS_SESSION_CHANGED_DURING_REPLAY";
        return rememberA1513StatusReadIdentity(
            pinned,period,source,identity,item,resolution);
    }

    static boolean isCurrentIdBContributionProof(
            NativeIdBCurrentSongIdentity.Proof proof,
            NativeCurrentSong.State state) {
        if(proof==null||!proof.matches(state))return false;
        try {
            NativeOwnerControlPlane control=nativeOwnerControl;
            if(control==null||!control.hasSession()
                    ||control.ownerEpoch()!=state.ownerEpoch)return false;
            NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
            if(live==null||!live.signedIn||live.song!=state.song
                    ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)
                return false;

            Object period=proof.period.get();
            Object source=proof.source.get();
            Object track=proof.track.get();
            Object wrapper=proof.wrapper.get();
            Object album=proof.album.get();
            Object dataSource=proof.dataSource.get();
            if(period==null||source==null||track==null||wrapper==null
                    ||album==null||dataSource==null)return false;

            Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                    ||owner[7]==null||owner[1]!=source||owner[2]!=wrapper
                    ||owner[3]!=track||owner[4]!=album||!(owner[5] instanceof Long)
                    ||((Long)owner[5]).longValue()!=proof.setterEpoch)
                return false;

            StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
                STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
            if(identity==null
                    ||!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)
                        ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status))
                    ||identity.source!=source||identity.wrapper!=wrapper
                    ||identity.track!=track||identity.album!=album
                    ||identity.setterEpoch!=proof.setterEpoch
                    ||!proof.id.equals(identity.creatorKey)
                    ||(identity.candidateId!=null&&!proof.id.equals(identity.candidateId))
                    ||(identity.setterId!=null&&!proof.id.equals(identity.setterId)))
                return false;

            Object liveDataSource=STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
                wrapper,source);
            if(liveDataSource!=dataSource)return false;
            A1512IdBJoin readJoin=findA1562SignedReadJoin(owner,identity,liveDataSource);
            if(readJoin==null
                    ||!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(readJoin.fileInfoStatus)
                    ||readJoin.periodOrHolder!=owner[7]||readJoin.source!=source
                    ||readJoin.track!=track||readJoin.wrapper!=wrapper
                    ||readJoin.album!=album||readJoin.mediaItem!=null
                    ||readJoin.dataSource!=liveDataSource||readJoin.fileInfoId!=null
                    ||readJoin.setterEpoch!=proof.setterEpoch
                    ||!proof.id.equals(readJoin.idbId)
                    ||!proof.id.equals(readJoin.creatorKey))
                return false;

            Object[] ownerAfter=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            NativeCurrentSong.State latest=CURRENT_CUSTOMER_SONG.state();
            return ownerAfter!=null&&ownerAfter.length>=8
                    &&"MATCH".equals(ownerAfter[0])
                    &&ownerAfter[7]==owner[7]&&ownerAfter[1]==source
                    &&ownerAfter[2]==wrapper&&ownerAfter[3]==track
                    &&ownerAfter[4]==album&&ownerAfter[5] instanceof Long
                    &&((Long)ownerAfter[5]).longValue()==proof.setterEpoch
                    &&latest!=null&&latest.signedIn&&latest.song==state.song
                    &&latest.revision==state.revision
                    &&latest.ownerEpoch==state.ownerEpoch
                    &&control.ownerEpoch()==state.ownerEpoch;
        } catch(RuntimeException ignored) {
            return false;
        }
    }


    /**
     * A1-583 STATUS-ONLY source-first capture. A1-513 already proved the exact
     * selected MediaItem, producer and original source. At this instant
     * MediaSession may still display the PREVIOUS song, so no song/revision
     * identity is recorded here and no submission proof is altered.
     */
    private static String rememberA1513StatusReadIdentity(NativeCurrentSong.State state,
            Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object selectedMediaItem,
            StageBAudioEvidence.A1513IdBMediaItemIdentity resolution) {
        if(state==null||!state.signedIn||state.song==null
                ||state.revision!=state.song.revision)return "SESSION_NOT_READY";
        if(selectedMediaItem==null)return "SELECTED_MEDIAITEM_PENDING";
        if(identity==null||resolution==null)return "A1513_RESOLUTION_UNAVAILABLE";
        if(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
                    resolution,period,source,identity,selectedMediaItem))
            return "A1513_NON_EXACT_"+safeDiagnosticToken(resolution.status);
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(control==null||!control.hasSession()
                ||control.ownerEpoch()!=state.ownerEpoch
                ||live==null||!live.signedIn
                ||live.ownerEpoch!=state.ownerEpoch)return "OWNER_EPOCH_MISMATCH";
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]==null||owner[1]!=source||owner[2]!=identity.wrapper
                ||owner[3]!=identity.track||owner[4]!=identity.album
                ||!(owner[5] instanceof Long)
                ||((Long)owner[5]).longValue()!=identity.setterEpoch)
            return "OWNER_TUPLE_MISMATCH";
        if(CURRENT_IDB_STATUS_READ.captureForStatus(
                resolution.setterId,state.ownerEpoch,identity.setterEpoch,
                owner,selectedMediaItem,state.song,state.revision)) {
            emitA1513IdBDiagnostic("A1_583_SOURCE_PROOF_CAPTURED",
                "id_hash="+Integer.toHexString(resolution.setterId.hashCode())
                +";setter_epoch="+identity.setterEpoch
                +";owner_epoch="+state.ownerEpoch);
            emitA1583CompactStatusIdentitySummary();
            NativeCelikomBackgroundPresence.notifyExactStatusSourceCaptured();
            return "EXACT_PROOF_CAPTURED";
        }
        return "DUPLICATE_OR_CONFLICT";
    }

    private static void emitA1583CompactStatusIdentitySummary() {
        String compact=CURRENT_IDB_STATUS_READ.consumeCompactTransitionSummary();
        if(compact!=null)
            emitA1513IdBDiagnostic("A1_583_IDB_SOURCE_TRANSITIONS",compact);
    }

    /**
     * A1-584 status-only SOURCE→SESSION JOIN.
     * Exact ID-B comes ONLY from the already proven selected original source.
     * Session snapshot/revision is an ordering fence, NEVER an ID source.
     * Existing protected FileInfo/publisher bind stays unchanged and may
     * remain null. Its absence cannot suppress an independently exact GET.
     * POST/Upload use their completely separate frozen action proofs.
     */
    static String currentA1513IdBForStatusRead(NativeCurrentSong.State state) {
        if(state==null||!state.signedIn||state.song==null
                ||state.revision!=state.song.revision)return null;
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(control==null||!control.hasSession()
                ||control.ownerEpoch()!=state.ownerEpoch
                ||live==null||!live.signedIn||live.song!=state.song
                ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)return null;
        // The recorded exact selected MediaItem is the primary proof.
        // A1-589 may only revalidate a live original Timeline graph against
        // the independently signed positive Source read. Never use session
        // display metadata as a substitute for that selected graph.
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        String boundPublisher=state.publisherTrackIdOwnerEpoch==state.ownerEpoch
            ?state.publisherTrackId:null;
        String id=CURRENT_IDB_STATUS_READ.resolveCurrentStatusId(
            state.song,state.revision,state.ownerEpoch,owner,boundPublisher);
        if(id==null)
            id=currentA1591SelectedSourceCreatorForStatus(state,owner);
        if(id==null) {
            // A1-589: revalidate only an already signed, actually-read exact
            // original Source on this EXISTING status wake. No guessed ID,
            // added timer, audio route or administrative POST side effect.
            String replay=attemptA1589CurrentExactStatusRead(state,owner);
            recordA1585Status("A1589_STATUS_READ_REPLAY",
                "EXACT_PROOF_CAPTURED".equals(replay)?"ACCEPTED":"REJECTED",
                replay,state.ownerEpoch,
                owner!=null&&owner.length>5&&owner[5] instanceof Long
                    ?((Long)owner[5]).longValue():-1L,
                state.revision,owner==null||owner.length<2?null:owner[1],true);
            if("EXACT_PROOF_CAPTURED".equals(replay))
                id=CURRENT_IDB_STATUS_READ.resolveCurrentStatusId(
                    state.song,state.revision,state.ownerEpoch,owner,boundPublisher);
            // The first Source's previously confirmed positive read can
            // independently finish after the selected child becomes ready.
            // Never expire its pending proof on a transient null owner.
            if(id==null&&owner!=null&&owner.length>5
                    &&"MATCH".equals(owner[0])&&owner[5] instanceof Long
                    &&((Long)owner[5]).longValue()==1L)
                wakeA1587FirstLateStatus("STATUS_IDENTITY_READ");
        }
        emitA1583CompactStatusIdentitySummary();
        if(id==null)return null;
        Object source=owner[1];
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        return identity!=null&&identity.source==source
                &&identity.wrapper==owner[2]&&identity.track==owner[3]
                &&identity.album==owner[4]
                &&identity.setterEpoch==((Long)owner[5]).longValue()
                &&id.equals(identity.creatorKey)
                &&(identity.candidateId==null||id.equals(identity.candidateId))
                &&(identity.setterId==null||id.equals(identity.setterId))
                ?id:null;
    }

    /**
     * A1-591: active original Source -> creator ID-B -> displayed ID-A song,
     * for the authenticated version-status GET only. Exact current owner,
     * source/track/setter identity and song revision are reread, so a newer
     * prefetch or stale callback cannot substitute the prior session.
     * Never called by administrative POST / Upload or an audio hook.
     */
    private static String currentA1591SelectedSourceCreatorForStatus(
            NativeCurrentSong.State state,Object[] owner) {
        if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]==null||owner[1]==null||owner[5]==null
                ||!(owner[5] instanceof Long))return null;
        long setterEpoch=((Long)owner[5]).longValue();
        Object source=owner[1];
        StageBAudioEvidence.CurrentPeriodSourceTrackId selected=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        if(selected==null||selected.source!=source
                ||selected.track!=owner[3]||selected.wrapper!=owner[2]
                ||selected.album!=owner[4]||selected.setterEpoch!=setterEpoch
                ||(!"EXACT_CURRENT_PERIOD_CREATOR_ID".equals(selected.status)
                    &&!"SOURCE_SETTER_ID_UNAVAILABLE".equals(selected.status))
                ||!NativeYandexTrackLink.isPublicTrackId(selected.creatorKey)
                ||(selected.setterId!=null
                    &&!selected.creatorKey.equals(selected.setterId))
                ||(selected.candidateId!=null
                    &&!selected.creatorKey.equals(selected.candidateId)))
            return null;
        Object[] after=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        NativeCurrentSong.State latest=CURRENT_CUSTOMER_SONG.state();
        NativeOwnerControlPlane control=nativeOwnerControl;
        if(after==null||after.length<8||!"MATCH".equals(after[0])
                ||after[7]!=owner[7]||after[1]!=source
                ||after[2]!=owner[2]||after[3]!=owner[3]
                ||after[4]!=owner[4]||!(after[5] instanceof Long)
                ||((Long)after[5]).longValue()!=setterEpoch
                ||control==null||!control.hasSession()
                ||control.ownerEpoch()!=state.ownerEpoch||latest==null
                ||latest.song!=state.song||latest.revision!=state.revision
                ||latest.ownerEpoch!=state.ownerEpoch||!latest.signedIn)
            return null;
        String id=CURRENT_IDB_STATUS_READ.resolveActiveOriginalSourceStatusIdB(
            selected.creatorKey,state.ownerEpoch,setterEpoch,after,
            state.song,state.revision);
        if(id!=null)recordA1585Status("A1591_ACTIVE_SOURCE_STATUS",
            "ACCEPTED","CURRENT_SELECTED_ORIGINAL_SOURCE_CREATOR",
            state.ownerEpoch,setterEpoch,state.revision,source,true);
        return id;
    }

    /** Exact contribution-action source anchor; the caller must already hold
     * the live ID-B result of an existing status read. Not a new ID resolver. */
    static NativeRendererStreamEvidence.ContributionSelection captureContributionSelection(
            NativeCurrentSong.State state,String exactId) {
        if(!NativeYandexTrackLink.isPublicTrackId(exactId)
                ||!sameContributionSelectionState(state))return null;
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(owner==null||owner.length<8||owner[6]!=null&&!exactId.equals(owner[6]))return null;
        NativeRendererStreamEvidence.ContributionSelection anchor=
            NATIVE_RENDERER_EVIDENCE.captureContributionSelection(owner);
        return currentContributionSelectionMatches(state,exactId,anchor)?anchor:null;
    }

    private static boolean sameContributionSelectionState(NativeCurrentSong.State state) {
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        return state!=null&&state.song!=null&&state.revision==state.song.revision
            &&state.signedIn&&control!=null&&control.hasSession()
            &&control.ownerEpoch()==state.ownerEpoch&&live!=null&&live.signedIn
            &&live.song==state.song&&live.revision==state.revision
            &&live.ownerEpoch==state.ownerEpoch;
    }

    static boolean currentContributionSelectionMatches(NativeCurrentSong.State state,
            String exactId,NativeRendererStreamEvidence.ContributionSelection anchor) {
        if(anchor==null||!NativeYandexTrackLink.isPublicTrackId(exactId)
                ||!sameContributionSelectionState(state)
                ||!NATIVE_RENDERER_EVIDENCE.currentContributionSelectionMatches(anchor))return false;
        Object source=anchor.source.get();
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        if(identity==null||identity.source!=source||source==null
                ||identity.wrapper!=anchor.wrapper.get()||identity.track!=anchor.track.get()
                ||identity.album!=anchor.album.get()||identity.setterEpoch!=anchor.setterEpoch
                ||!("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)
                   ||"SOURCE_SETTER_ID_UNAVAILABLE".equals(identity.status))
                ||!exactId.equals(identity.creatorKey)
                ||identity.candidateId!=null&&!exactId.equals(identity.candidateId)
                ||identity.setterId!=null&&!exactId.equals(identity.setterId))return false;
        return NATIVE_RENDERER_EVIDENCE.currentContributionSelectionMatches(anchor)
            &&sameContributionSelectionState(state);
    }

    /**
     * Previously resolved live source, for retaining an existing GET/view
     * across short proof gaps ONLY. Never used to initiate a new GET or POST.
     */
    static String continuousA1513StatusSourceForRetention(NativeCurrentSong.State state) {
        if(state==null||!state.signedIn||state.song==null
                ||state.revision!=state.song.revision)return null;
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(control==null||!control.hasSession()
                ||control.ownerEpoch()!=state.ownerEpoch
                ||live==null||!live.signedIn||live.song!=state.song
                ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)return null;
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        String id=CURRENT_IDB_STATUS_READ.continuousVerifiedSourceId(
            state.ownerEpoch,owner);
        emitA1583CompactStatusIdentitySummary();
        if(id==null)return null;
        Object source=owner[1];
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        return identity!=null&&identity.source==source
                &&identity.wrapper==owner[2]&&identity.track==owner[3]
                &&identity.album==owner[4]
                &&identity.setterEpoch==((Long)owner[5]).longValue()
                &&id.equals(identity.creatorKey)
                &&(identity.candidateId==null||id.equals(identity.candidateId))
                &&(identity.setterId==null||id.equals(identity.setterId))
                ?id:null;
    }

    private static String recordA1562SignedReadJoin(Object[] before,Object[] after,
            StageBAudioEvidence.A1562SourceReadProof proof,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object justReadDataSource,String proofPhase) {
        if(!"EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(
                A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
                    before,after,proof,justReadDataSource))
                ||identity==null||proof==null||!proof.id.equals(identity.creatorKey)
                ||identity.source!=proof.source||identity.wrapper!=proof.wrapper
                ||identity.track!=proof.track||identity.album!=proof.album
                ||identity.setterEpoch!=proof.epoch)return "A1512_SOURCE_READ_PROOF_REJECTED";
        A1512IdBJoin existing=findA1562SignedReadJoin(after,identity,justReadDataSource);
        if(existing!=null)return "IDB_ALREADY_CONFIRMED_SIGNED_CURRENT_SOURCE_READ";
        long now=android.os.SystemClock.elapsedRealtime();
        A1512IdBJoin join=new A1512IdBJoin(after[7],proof.source,proof.track,
            proof.wrapper,proof.album,null,proof.epoch,proof.id,proof.id,
            "EXACT_SIGNED_CURRENT_SOURCE_READ",null,justReadDataSource,now);
        synchronized(A1_512_IDB_JOIN_LOCK) {
            a1_512IdbJoinAttempts++;
            a1_512IdbBindAttempts++;
            if(A1_512_IDB_JOINS.size()>=MAX_A1_512_IDB_JOINS) {
                A1_512_IDB_JOINS.remove(0);a1_512IdbJoinEvicted++;
            }
            A1_512_IDB_JOINS.add(join);
            a1_512IdbJoinSuccesses++;a1_512IdbBindSuccesses++;
        }
        emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_A1512_JOIN",
            "outcome=EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK"
            +";idb_complete=YES;idb_id="+publicTrackIdDiagnosticText(proof.id)
            +";source_token="+currentPeriodObjectToken(proof.source)
            +";holder_token="+currentPeriodObjectToken(after[7])
            +";track_token="+currentPeriodObjectToken(proof.track)
            +";wrapper_token="+currentPeriodObjectToken(proof.wrapper)
            +";album_token="+currentPeriodObjectToken(proof.album)
            +";read_ds_token="+currentPeriodObjectToken(justReadDataSource)
            +";setter_epoch="+proof.epoch
            +";proof_phase="+safeDiagnosticToken(proofPhase)
            +";fileinfo_status=NOT_ASSERTED"
            +";proof_source=SIGNED_ORIGINAL_TRACK_AND_LIVE_OWNER_DATASOURCE");
        return "IDB_CONFIRMED_SIGNED_CURRENT_SOURCE_READ";
    }

    private static String recordA1562PendingSignedReadJoin(Object[] before,Object[] after,
            StageBAudioEvidence.A1562SourceReadProof proof,
            A1513IdBReadOnlyWitness.PendingSourceRead pending,
            Object dataSource,String proofPhase,String wakeSource) {
        long now=android.os.SystemClock.elapsedRealtime();
        String resolution=STAGE_B_AUDIO.resolveA1562PendingSourceRead(
            pending,before,after,proof,dataSource,now);
        if(!"EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(resolution))
            return "A1512_PENDING_SOURCE_PROOF_REJECTED_"+safeDiagnosticToken(resolution);
        if(!STAGE_B_AUDIO.isA1562PendingSourceReadRetained(pending))
            return "PENDING_SOURCE_READ_NOT_RETAINED";
        Object source=pending.source.get(),wrapper=pending.wrapper.get();
        Object track=pending.track.get(),album=pending.album.get();
        if(source==null||wrapper==null||track==null||album==null
                ||proof==null||!NativeYandexTrackLink.isPublicTrackId(proof.id))
            return "PENDING_SIGNED_TRACK_ID_OR_REFERENCE_INVALID";
        if(pending.setterId!=null&&!pending.setterId.equals(proof.id))
            return "PENDING_SIGNED_ID_SETTER_CONFLICT";
        if(after[6] instanceof String&&!proof.id.equals(after[6]))
            return "PENDING_SIGNED_ID_OWNER_SETTER_CONFLICT";
        synchronized(A1_512_IDB_JOIN_LOCK) {
            for(int i=A1_512_IDB_JOINS.size()-1;i>=0;i--) {
                A1512IdBJoin existing=A1_512_IDB_JOINS.get(i);
                if(!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(existing.fileInfoStatus))
                    continue;
                long age=now-existing.observedAtMs;
                if(age<0L||age>A1_512_ISSUER_MAX_AGE_MS) {
                    A1_512_IDB_JOINS.remove(i);a1_512IdbJoinExpired++;continue;
                }
                if(existing.periodOrHolder==after[7]&&existing.source==source
                        &&existing.track==track&&existing.wrapper==wrapper
                        &&existing.album==album&&existing.mediaItem==null
                        &&existing.setterEpoch==pending.setterEpoch
                        &&existing.dataSource==dataSource
                        &&proof.id.equals(existing.creatorKey)
                        &&proof.id.equals(existing.idbId)
                        &&existing.fileInfoId==null)
                    return "IDB_ALREADY_CONFIRMED_SIGNED_CURRENT_SOURCE_READ";
            }
            if(A1_512_IDB_JOINS.size()>=MAX_A1_512_IDB_JOINS) {
                A1_512_IDB_JOINS.remove(0);a1_512IdbJoinEvicted++;
            }
            A1_512_IDB_JOINS.add(new A1512IdBJoin(after[7],source,track,
                wrapper,album,null,pending.setterEpoch,proof.id,proof.id,
                "EXACT_SIGNED_CURRENT_SOURCE_READ",null,dataSource,now));
            a1_512IdbJoinAttempts++;
            a1_512IdbBindAttempts++;
            a1_512IdbJoinSuccesses++;
            a1_512IdbBindSuccesses++;
        }
        emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_A1512_JOIN",
            "outcome=EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK"
            +";idb_complete=YES;idb_id="+publicTrackIdDiagnosticText(proof.id)
            +";source_token="+currentPeriodObjectToken(source)
            +";holder_token="+currentPeriodObjectToken(after[7])
            +";track_token="+currentPeriodObjectToken(track)
            +";wrapper_token="+currentPeriodObjectToken(wrapper)
            +";album_token="+currentPeriodObjectToken(album)
            +";read_ds_token="+currentPeriodObjectToken(dataSource)
            +";setter_epoch="+pending.setterEpoch
            +";proof_phase="+safeDiagnosticToken(proofPhase)
            +";wake_source="+safeDiagnosticToken(wakeSource)
            +";fileinfo_status=NOT_ASSERTED"
            +";proof_source=SIGNED_ORIGINAL_TRACK_AND_LIVE_OWNER_DATASOURCE");
        return "IDB_CONFIRMED_SIGNED_CURRENT_SOURCE_READ";
    }

    private static String a1512IssuerCandidateContext(String creatorKey,long now) {
        int count=0,matching=0,mismatching=0;
        StringBuilder sample=new StringBuilder();
        synchronized(A1_512_ISSUER_CANDIDATE_LOCK) {
            for(int i=A1_512_ISSUER_CANDIDATES.size()-1;i>=0;i--) {
                A1512IssuerCandidate candidate=A1_512_ISSUER_CANDIDATES.get(i);
                long age=now-candidate.observedAtMs;
                if(age<0L || age>A1_512_ISSUER_MAX_AGE_MS) {
                    A1_512_ISSUER_CANDIDATES.remove(i);
                    a1_512IssuerCandidatesExpired++;
                }
            }
            for(A1512IssuerCandidate candidate:A1_512_ISSUER_CANDIDATES) {
                long age=now-candidate.observedAtMs;
                count++;
                if(creatorKey!=null && creatorKey.equals(candidate.id))matching++;
                else mismatching++;
                if(sample.length()<600) {
                    if(sample.length()>0)sample.append(',');
                    sample.append(candidate.id).append('@').append(age);
                }
            }
        }
        return "unbound_candidate_count="+count
            +";unbound_candidate_creator_match_count="+matching
            +";unbound_candidate_creator_mismatch_count="+mismatching
            +";unbound_candidate_sample="+(sample.length()==0?"NONE":sample.toString())
            +";candidate_authority=DIAGNOSTIC_ONLY_UNBOUND";
    }

    private static void recordA1512IssuerCandidate(Object raw) {
        if(raw==null)return;
        String id=publicTrackIdDiagnosticCandidate(raw);
        if(id==null || !NativeYandexTrackLink.isPublicTrackId(id))return;
        long now=android.os.SystemClock.elapsedRealtime();
        synchronized(A1_512_ISSUER_CANDIDATE_LOCK) {
            for(int i=A1_512_ISSUER_CANDIDATES.size()-1;i>=0;i--) {
                A1512IssuerCandidate known=A1_512_ISSUER_CANDIDATES.get(i);
                long age=now-known.observedAtMs;
                if(age<0L || age>A1_512_ISSUER_MAX_AGE_MS) {
                    A1_512_ISSUER_CANDIDATES.remove(i);
                    a1_512IssuerCandidatesExpired++;
                } else if(known.id.equals(id)) {
                    A1_512_ISSUER_CANDIDATES.set(i,new A1512IssuerCandidate(id,now));
                    a1_512IssuerCandidateObserved++;
                    return;
                }
            }
            if(A1_512_ISSUER_CANDIDATES.size()>=MAX_A1_512_ISSUER_CANDIDATES) {
                A1_512_ISSUER_CANDIDATES.remove(0);
                a1_512IssuerCandidateEvicted++;
            }
            A1_512_ISSUER_CANDIDATES.add(new A1512IssuerCandidate(id,now));
            a1_512IssuerCandidateObserved++;
        }
    }

    private static A1512IdBJoin findA1512IdBJoin(Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,Object mediaItem,
            String fileInfoId) {
        if(identity==null || mediaItem==null)return null;
        long now=android.os.SystemClock.elapsedRealtime();
        synchronized(A1_512_IDB_JOIN_LOCK) {
            for(int i=A1_512_IDB_JOINS.size()-1;i>=0;i--) {
                A1512IdBJoin join=A1_512_IDB_JOINS.get(i);
                long age=now-join.observedAtMs;
                if(age<0L || age>A1_512_ISSUER_MAX_AGE_MS) {
                    A1_512_IDB_JOINS.remove(i);
                    a1_512IdbJoinExpired++;
                    continue;
                }
                if(join.periodOrHolder==period && join.source==source
                        && join.track==identity.track && join.wrapper==identity.wrapper
                        && join.album==identity.album && join.mediaItem==mediaItem
                        && join.setterEpoch==identity.setterEpoch
                        && identity.creatorKey!=null
                        && join.creatorKey.equals(identity.creatorKey)
                        && join.idbId.equals(identity.creatorKey)
                        && (("EXACT_TRACK_BOUND_MATCH".equals(join.fileInfoStatus)
                              &&fileInfoId!=null&&fileInfoId.equals(join.fileInfoId))
                            ||("EXACT_SOURCE_TRACK_NO_FILEINFO".equals(join.fileInfoStatus)
                              &&fileInfoId==null&&join.fileInfoId==null)))return join;
            }
        }
        return null;
    }

    private static String recordA1512IdBJoin(Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,Object mediaItem,
            String idbId,String fileInfoStatus,String fileInfoId) {
        boolean exactFileInfo="EXACT_TRACK_BOUND_MATCH".equals(fileInfoStatus)&&fileInfoId!=null;
        boolean exactOriginalSource="EXACT_SOURCE_TRACK_NO_FILEINFO".equals(fileInfoStatus)
                &&fileInfoId==null;
        if(identity==null || identity.creatorKey==null || !identity.creatorKey.equals(idbId)
                || !(exactFileInfo||exactOriginalSource)) {
            synchronized(A1_512_IDB_JOIN_LOCK) { a1_512IdbBindRejected++; }
            return "IDB_REJECTED_UNBOUND_OR_MISMATCHED_FILEINFO_ISSUER";
        }
        A1512IdBJoin existing=findA1512IdBJoin(period,source,identity,mediaItem,fileInfoId);
        if(existing!=null)return "IDB_ALREADY_CONFIRMED";
        long now=android.os.SystemClock.elapsedRealtime();
        A1512IdBJoin join=new A1512IdBJoin(period,source,identity.track,identity.wrapper,
            identity.album,mediaItem,identity.setterEpoch,identity.creatorKey,idbId,
            fileInfoStatus,fileInfoId,now);
        synchronized(A1_512_IDB_JOIN_LOCK) {
            if(A1_512_IDB_JOINS.size()>=MAX_A1_512_IDB_JOINS) {
                A1_512_IDB_JOINS.remove(0);
                a1_512IdbJoinEvicted++;
            }
            A1_512_IDB_JOINS.add(join);
            a1_512IdbJoinSuccesses++;
            a1_512IdbBindSuccesses++;
        }
        String line="event=A1_IDB_EXACT_CURRENT_TRACK_CREATOR_JOIN"
            +";build="+A1_548_IDB_BUILD
            +";outcome=EXACT_CURRENT_PERIOD_TRACK_ID"
            +";idb_id="+idbId
            +";creator_key="+identity.creatorKey
            +";fileinfo_issuer_status="+fileInfoStatus
            +";fileinfo_issuer_id="+(fileInfoId==null?"NONE":publicTrackIdDiagnosticText(fileInfoId))
            +";period_token="+currentPeriodObjectToken(period)
            +";source_token="+currentPeriodObjectToken(source)
            +";track_token="+currentPeriodObjectToken(identity.track)
            +";wrapper_token="+currentPeriodObjectToken(identity.wrapper)
            +";album_token="+currentPeriodObjectToken(identity.album)
            +";media_item_token="+currentPeriodObjectToken(mediaItem)
            +";setter_epoch="+identity.setterEpoch
            +";setter_id="+publicTrackIdDiagnosticText(identity.setterId)
            +";setter_status="+safeDiagnosticToken(identity.status)
            +";proof=EXACT_CURRENT_PERIOD_SOURCE_TRACK_CREATOR_KEY_AND_MEDIAITEM_LINK"
            +";observed_at_ms="+now;
        archiveA1512CriticalEvent(line);
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
        return exactOriginalSource?"IDB_CONFIRMED_SIGNED_ORIGINAL_SOURCE_NO_FILEINFO":
            "IDB_CONFIRMED_FILEINFO_"+fileInfoStatus;
    }

    private static String tryBindA1512LateIdBForCurrentSource(Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,Object selectedMediaItem,
            StageBAudioEvidence.A1513IdBMediaItemIdentity resolution) {
        if(identity==null)return "IDENTITY_UNAVAILABLE";
        if(identity.setterEpoch<0L || identity.creatorKey==null
                || !NativeYandexTrackLink.isPublicTrackId(identity.creatorKey)
                || (identity.candidateId!=null
                    && !identity.creatorKey.equals(identity.candidateId))
                || identity.track==null || identity.wrapper==null
                || identity.album==null || identity.source!=source)
            return "EXACT_CREATOR_SOURCE_UNAVAILABLE";
        if(selectedMediaItem==null)return "MEDIAITEM_WITNESS_UNAVAILABLE";
        // A1-558: the renderer-selected MediaItem is the derived child. The
        // exact A1-513 resolution already links it to its original parent,
        // descriptor, prepared DataSource and same Track/Wrapper/Album/Source.
        // Do not compare the selected child to the separate original-parent link.
        if(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
                resolution,period,source,identity,selectedMediaItem))
            return "IDB_RESOLUTION_NOT_EXACT_FOR_CURRENT_MEDIAITEM";
        A1512IdBJoin existing=findA1512IdBJoin(
            period,source,identity,selectedMediaItem,resolution.issuerId);
        if(existing!=null)return "IDB_ALREADY_CONFIRMED";
        synchronized(A1_512_IDB_JOIN_LOCK) {
            a1_512IdbJoinAttempts++;
            a1_512IdbBindAttempts++;
        }
        long now=android.os.SystemClock.elapsedRealtime();
        String issuerEvidenceStatus=resolution.issuerEvidenceStatus;
        boolean exactTrackBoundIssuer=resolution.issuerEvidenceExact
            &&A1513IdBReadOnlyWitness.isExactSameTrackIssuerEvidence(issuerEvidenceStatus);
        boolean exactOriginalSourceWithoutFileInfo=
            "EXACT_SOURCE_TRACK_ONLY".equals(resolution.status)
            &&!resolution.issuerEvidenceExact&&resolution.issuerId==null
            &&issuerEvidenceStatus!=null
            &&issuerEvidenceStatus.startsWith("NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT;");
        String fileInfoStatus=exactTrackBoundIssuer?"EXACT_TRACK_BOUND_MATCH":
            exactOriginalSourceWithoutFileInfo?"EXACT_SOURCE_TRACK_NO_FILEINFO":
            "TRACK_BOUND_ISSUER_ID_MISMATCH".equals(issuerEvidenceStatus)
                ?"TRACK_BOUND_ISSUER_ID_MISMATCH":"NO_EXACT_TRACK_BOUND_ISSUER";
        String fileInfoId=exactTrackBoundIssuer?resolution.issuerId:null;
        String candidateContext=a1512IssuerCandidateContext(identity.creatorKey,now);
        String candidateLine="event=A1_548_IDB_CANDIDATE_CONTEXT"
            +";build="+A1_548_IDB_BUILD
            +";creator_key="+publicTrackIdDiagnosticText(identity.creatorKey)
            +";classification_status="+safeDiagnosticToken(resolution.status)
            +";issuer_evidence_status="+safeDiagnosticToken(issuerEvidenceStatus)
            +";issuer_evidence_exact="+(exactTrackBoundIssuer?"YES":"NO")
            +";track_bound_status="+safeDiagnosticToken(fileInfoStatus)
            +";"+candidateContext
            +";proof=UNBOUND_CANDIDATES_NEVER_AUTHORIZE_IDB";
        archiveA1512CriticalEvent(candidateLine);
        Log.i(TAG,candidateLine);
        appendLocalDiagnosticEvent(candidateLine);
        if(!exactTrackBoundIssuer&&!exactOriginalSourceWithoutFileInfo) {
            synchronized(A1_512_IDB_JOIN_LOCK) { a1_512IdbBindRejected++; }
            if("TRACK_BOUND_ISSUER_ID_MISMATCH".equals(fileInfoStatus)) {
                synchronized(A1_512_ISSUER_CANDIDATE_LOCK) { a1_512IssuerKeyMismatches++; }
            }
            return "NO_EXACT_TRACK_BOUND_FILEINFO_ISSUER";
        }
        return recordA1512IdBJoin(period,source,identity,selectedMediaItem,identity.creatorKey,
            fileInfoStatus,fileInfoId);
    }

    private static String reconcileA1512LateIdBForLiveCurrentSource() {
        Object[] witness;
        try {
            witness=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness();
        } catch(Throwable ignored) {
            return "MEDIAITEM_WITNESS_READ_FAILED";
        }
        if(witness==null || witness.length<2 || witness[0]==null || witness[1]==null)
            return "MEDIAITEM_WITNESS_UNAVAILABLE";
        if(witness.length<8 || witness[2]==null)
            return "MEDIAITEM_WITNESS_UNAVAILABLE";
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(witness[1]);
        StageBAudioEvidence.A1513IdBMediaItemIdentity resolution=
            STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(
                witness[0],witness[1],witness[2],identity);
        return tryBindA1512LateIdBForCurrentSource(
            witness[0],witness[1],identity,witness[2],resolution);
    }

    private static final String A1_512_IDB_BUILD =
        "A1_558_IDB_SAME_READ_DERIVED_CHILD_JOIN_20261225";
    private static final String A1_548_IDB_BUILD =
        "A1_548_STRICT_TRACK_BOUND_IDB_WIDE_CONTEXT_20261225";
    private static long currentPeriodSourceIdProbeCalls;
    private static long currentPeriodSourceIdDuplicateSuppressions;
    private static long currentPeriodSourceIdCapSuppressions;
    private static long currentPeriodSourceIdMediaItemExact;
    private static long currentPeriodSourceIdMediaItemUnavailable;
    private static long currentPeriodSourceIdMediaItemMismatch;
    private static long currentPeriodSourceIdMetadataUnavailable;

    // Media3 Timeline's signed contract is getIndexOfPeriod(Object):int.
    // Resolve by the exact method shape, never by calling UID.equals() or
    // guessing an obfuscated method name. Ambiguity fails closed.
    private static Method resolveUniqueTimelinePeriodIndexByUid(Class<?> timeline) {
        if(timeline==null)return null;
        Method found=null;
        for(Method candidate:timeline.getMethods()) {
            if(candidate.getReturnType()!=int.class
                    || candidate.getParameterCount()!=1
                    || candidate.getParameterTypes()[0]!=Object.class
                    || java.lang.reflect.Modifier.isStatic(candidate.getModifiers()))
                continue;
            if(found!=null)return null;
            found=candidate;
        }
        return found;
    }
    private static final Object DIAGNOSTIC_FILE_LOCK = new Object();
    private static final long MAX_DIAGNOSTIC_FILE_BYTES = 64L * 1024L;
    private static final java.util.concurrent.atomic.AtomicLong diagnosticWriteFailures =
        new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicLong diagnosticFiltered =
        new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicBoolean diagnosticSessionStarted =
        new java.util.concurrent.atomic.AtomicBoolean();
    // Early finite-enum events can be emitted during PackageLoaded/attach,
    // before callApplicationOnCreate supplies an Application context.
    // Retain a bounded prefix and flush it once the process-local sink exists.
    private static final NativePendingDiagnosticEvents PENDING_DIAGNOSTIC_EVENTS =
        new NativePendingDiagnosticEvents(256);
    private static volatile Context diagnosticContext;
    private boolean diagnosticUiReady;
    private boolean ownerAutoStartInFlight;
    private boolean ownerManualLoginInFlight;
    private boolean accountMenuOpening;
    private volatile boolean ownerManualStopped;
    private volatile boolean ownerManualRestartRequested; // A1-470: explicit Start only
    // Explicit, per-install next-track mode preference. Never read old
    // button-era manual_stop keys from failed A1-406/A1-407 builds.
    private boolean ownerNextTrackStopLoaded;
    private volatile long ownerNextTrackIntentGeneration;
    private NativeCurrentSong.Snapshot ownerManualStartSong;
    private static final NativeCurrentSong CURRENT_CUSTOMER_SONG=new NativeCurrentSong();

    static void markCurrentCustomerSongVersionApproved(NativeOwnerControlPlane control,
            String trackId,long revision,long ownerEpoch) {
        if(control==null||control!=nativeOwnerControl||!control.enabled()
                ||control.ownerEpoch()!=ownerEpoch||trackId==null||revision<0L)return;
        NativeCurrentSong.Snapshot current=CURRENT_CUSTOMER_SONG.snapshot();
        if(current!=null&&trackId.equals(current.id)&&current.revision==revision)
            CURRENT_CUSTOMER_SONG.setVersionApprovedFromSignedGrant(current,ownerEpoch);
    }

    static void markCurrentCustomerSongVersionApprovedForRevision(
            NativeOwnerControlPlane control,long revision,long ownerEpoch) {
        if(control==null||control!=nativeOwnerControl||!control.enabled()
                ||control.ownerEpoch()!=ownerEpoch||revision<0L)return;
        NativeCurrentSong.Snapshot current=CURRENT_CUSTOMER_SONG.snapshot();
        if(current!=null&&current.revision==revision)
            CURRENT_CUSTOMER_SONG.setVersionApprovedFromSignedGrant(current,ownerEpoch);
    }

    static NativeCurrentSongStatusTrace.Context customerSongStatusTraceContext(
            long correlationId, NativeCurrentSong.Snapshot snapshot, long ownerEpoch,
            long stateSequence, Object mediaSession, long metadataSequence,
            long callbackSequence, long metadataCallbackSequence, String publisherTrackId,
            boolean prefetchProven, long startedAtElapsedMs) {
        return CUSTOMER_SONG_STATUS_TRACE.context(correlationId,
            snapshot == null ? -1L : snapshot.revision, ownerEpoch, stateSequence,
            metadataSequence, callbackSequence, metadataCallbackSequence, mediaSession,
            snapshot == null ? null : snapshot.id, publisherTrackId,
            prefetchProven, startedAtElapsedMs);
    }

    static void emitCustomerSongStatusTrace(NativeCurrentSongStatusTrace.Context context,
            String stage, String outcome, long durationMs, String reason) {
        if (context == null
                || !CUSTOMER_SONG_STATUS_TRACE.shouldEmit(context, stage, outcome, reason)) return;
        String thread = "OTHER";
        try {
            if (Looper.getMainLooper() != null
                    && Thread.currentThread() == Looper.getMainLooper().getThread())
                thread = "MAIN";
            else if (Thread.currentThread().getName().startsWith("pool-"))
                thread = "WORKER";
        } catch (Throwable ignored) { }
        String line = CUSTOMER_SONG_STATUS_TRACE.format(context, stage, outcome,
            android.os.SystemClock.elapsedRealtime(), durationMs, reason, thread);
        if (line.isEmpty()) return;
        Log.i(TAG, line);
        appendLocalDiagnosticEvent(line);
    }

    /** Explicit support worker only: take a bounded copy of existing evidence.
     * No live hooks, file writes, export of TXT or consumption of a witness. */
    static org.json.JSONObject collectSupportEvidence(Context context,
            NativeOwnerControlPlane control,NativeCurrentSong.Snapshot pinned,long generation)
            throws Exception {
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        if(generation!=control.ownerEpoch())return null;
        java.io.ByteArrayOutputStream mode=new java.io.ByteArrayOutputStream();
        DiagnosticFileSnapshot.read(new java.io.File(context.getFilesDir(),
            CelikomModeSwitchTrace.FILE_NAME),32*1024)
            .write(mode,DiagnosticFileSnapshot.Section.MODE);
        String requestedMode="unknown";
        try {
            requestedMode=context.getSharedPreferences("celikom_next_track_buttons_v1",
                Context.MODE_PRIVATE).getBoolean("manual_stop",false)?"stop":"start";
        }catch(RuntimeException ignored) { }
        String main=null,digest=null;
        String[] reads=null;
        if(pinned!=null&&CURRENT_CUSTOMER_SONG.same(pinned,false)
                &&state.ownerEpoch==generation) {
            java.io.ByteArrayOutputStream snapshot=new java.io.ByteArrayOutputStream();
            MAINLINE_DIAGNOSTIC_SESSION.writeTo(snapshot,"SUPPORT");
            main=new String(snapshot.toByteArray(),java.nio.charset.StandardCharsets.UTF_8);
            digest=CUSTOMER_SONG_STATUS_TRACE.digest("MEDIA_TRACK",pinned.id);
            reads=MODE_TRANSITION_READ_WITNESS.snapshotForSupportReport();
        }
        org.json.JSONObject evidence=NativeSupportEvidence.collect(Build.VERSION.SDK_INT,
            control.enabled(),control.hasSession(),control.needsBootstrapRecheck(),requestedMode,
            state,pinned,generation,digest,main,reads,
            new String(mode.toByteArray(),java.nio.charset.StandardCharsets.UTF_8),
            android.os.SystemClock.elapsedRealtime(),System.currentTimeMillis());
        if(generation!=control.ownerEpoch()
                ||pinned!=null&&!CURRENT_CUSTOMER_SONG.same(pinned,false))return null;
        return evidence;
    }

    static void emitCurrentSongStatusTrace(NativeCurrentSong.State state,
            String stage, String outcome, long durationMs, String reason) {
        NativeCurrentSong.Snapshot snapshot = state == null ? null : state.song;
        long ownerEpoch = state == null ? -1L : state.ownerEpoch;
        long stateSequence = state == null ? -1L : state.stateSequence;
        String publisherTrackId = state == null ? null : state.publisherTrackId;
        long now = android.os.SystemClock.elapsedRealtime();
        NativeCurrentSongStatusTrace.Context context = customerSongStatusTraceContext(
            state == null ? 0L : state.stateSequence, snapshot, ownerEpoch, stateSequence,
            null, 0L, 0L, 0L, publisherTrackId, false, now);
        emitCustomerSongStatusTrace(context, stage, outcome, durationMs, reason);
    }

    private static final long CUSTOMER_METADATA_WITNESS_TTL_MS=30000L;

    private static final class MediaItemProducerCallFrame {
        final Object mediaItem;
        final long ownerEpoch,callSequence;
        MediaItemProducerCallFrame(Object mediaItem,long ownerEpoch,long callSequence) {
            this.mediaItem=mediaItem;this.ownerEpoch=ownerEpoch;this.callSequence=callSequence;
        }
    }

    private static final class MediaItemSourceJoinCapture {
        final java.lang.ref.WeakReference<Object> engine,holder,period,source,mediaItem;
        final java.lang.ref.WeakReference<Object> playbackId,holderId,track,wrapper,album;
        final long sourceGeneration,ownerEpoch,callSequence,capturedAtMs;
        MediaItemSourceJoinCapture(Object engine,Object holder,Object period,Object source,
                Object mediaItem,Object playbackId,Object holderId,Object track,Object wrapper,
                Object album,long sourceGeneration,long ownerEpoch,long callSequence,long capturedAtMs) {
            this.engine=new java.lang.ref.WeakReference<>(engine);
            this.holder=new java.lang.ref.WeakReference<>(holder);
            this.period=new java.lang.ref.WeakReference<>(period);
            this.source=new java.lang.ref.WeakReference<>(source);
            this.mediaItem=new java.lang.ref.WeakReference<>(mediaItem);
            this.playbackId=new java.lang.ref.WeakReference<>(playbackId);
            this.holderId=new java.lang.ref.WeakReference<>(holderId);
            this.track=new java.lang.ref.WeakReference<>(track);
            this.wrapper=new java.lang.ref.WeakReference<>(wrapper);
            this.album=new java.lang.ref.WeakReference<>(album);
            this.sourceGeneration=sourceGeneration;
            this.ownerEpoch=ownerEpoch;
            this.callSequence=callSequence;
            this.capturedAtMs=capturedAtMs;
        }
    }

    private static final class MediaMetadataReadbackCapture {
        final Object session,sessionToken;
        final long ownerEpoch,metadataSequence,metadataCallbackSequence;
        final NativeCurrentSong.Snapshot snapshot;
        final NativeCurrentSong.Metadata sessionMetadata;
        MediaMetadataReadbackCapture(Object session,Object sessionToken,long ownerEpoch,
                long metadataSequence,long metadataCallbackSequence,
                NativeCurrentSong.Snapshot snapshot,
                NativeCurrentSong.Metadata sessionMetadata) {
            this.session=session;this.sessionToken=sessionToken;this.ownerEpoch=ownerEpoch;
            this.metadataSequence=metadataSequence;
            this.metadataCallbackSequence=metadataCallbackSequence;
            this.snapshot=snapshot;this.sessionMetadata=sessionMetadata;
        }
    }

    private static final class MediaMetadataReadbackWitness {
        final java.lang.ref.WeakReference<Object> session,metadata;
        final Object sessionToken;
        final long ownerEpoch,metadataSequence,metadataCallbackSequence;
        final long snapshotRevision,capturedAtMs;
        MediaMetadataReadbackWitness(MediaMetadataReadbackCapture capture,Object metadata,
                long capturedAtMs) {
            this.session=new java.lang.ref.WeakReference<>(capture.session);
            this.metadata=new java.lang.ref.WeakReference<>(metadata);
            this.sessionToken=capture.sessionToken;
            this.ownerEpoch=capture.ownerEpoch;
            this.metadataSequence=capture.metadataSequence;
            this.metadataCallbackSequence=capture.metadataCallbackSequence;
            this.snapshotRevision=capture.snapshot.revision;
            this.capturedAtMs=capturedAtMs;
        }
    }

    private static final class MediaMetadataRevisionWitness {
        final java.lang.ref.WeakReference<Object> session,metadata;
        final Object sessionToken;
        final long ownerEpoch,metadataSequence,metadataCallbackSequence;
        final long callbackSequence,snapshotRevision,capturedAtMs;
        final MediaItemSourceJoinCapture sourceJoinCapture;
        MediaMetadataRevisionWitness(MediaMetadataReadbackWitness readback,
                long metadataSequence,long metadataCallbackSequence,long callbackSequence,
                long snapshotRevision,long capturedAtMs,
                MediaItemSourceJoinCapture sourceJoinCapture) {
            this.session=new java.lang.ref.WeakReference<>(readback.session.get());
            this.metadata=new java.lang.ref.WeakReference<>(readback.metadata.get());
            this.sessionToken=readback.sessionToken;
            this.ownerEpoch=readback.ownerEpoch;
            this.metadataSequence=metadataSequence;
            this.metadataCallbackSequence=metadataCallbackSequence;
            this.callbackSequence=callbackSequence;
            this.snapshotRevision=snapshotRevision;
            this.capturedAtMs=capturedAtMs;
            this.sourceJoinCapture=sourceJoinCapture;
        }
    }

    private boolean customerMetadataHookReady;
    private boolean customerControllerMetadataHookReady;
    private boolean mediaItemSessionProducerHookReady;
    private final java.util.concurrent.atomic.AtomicLong mediaItemProducerCallSequence=
        new java.util.concurrent.atomic.AtomicLong();
    private final ThreadLocal<java.util.ArrayDeque<MediaItemProducerCallFrame>>
        mediaItemProducerCallStack=new ThreadLocal<>();
    // Weak, bounded producer evidence survives the producer return and is
    // consumed only after the existing renderer proves the exact current item.
    private final MediaItemProducerWitnessRegistry mediaItemProducerWitnessRegistry =
        new MediaItemProducerWitnessRegistry();
    private final Object customerMetadataWitnessLock=new Object();
    private final java.util.ArrayList<MediaMetadataReadbackWitness>
        customerMetadataReadbackWitnesses=new java.util.ArrayList<>();
    private final java.util.ArrayList<MediaMetadataRevisionWitness>
        customerMetadataRevisionWitnesses=new java.util.ArrayList<>();

    private boolean customerActiveHookReady;
    private boolean customerReleaseHookReady;
    private boolean customerPlaybackStateHookReady;
    private final Object customerMediaSessionLock=new Object();
    // Read-only, revision-scoped latency anchor. No timer or source-ID inference.
    private final Object customerIdentityTimingLock=new Object();
    private long customerIdentityTimingRevision=-1L;
    private long customerIdentityTimingStartedMs=-1L;
    private final Map<Object,NativeCurrentSong.Metadata> customerSessionMetadata=new WeakHashMap<>();
    // Per-session metadata generation and the callback sequence that last published it.
    private final Map<Object,Long> customerSessionMetadataSequences=new WeakHashMap<>();
    private final Map<Object,Long> customerSessionMetadataCallbackSequences=new WeakHashMap<>();
    private final Map<Object,Long> customerActiveMediaSessions=new WeakHashMap<>();
    private final Map<Object,Integer> customerSessionPlaybackStates=
        new java.util.WeakHashMap<>();
    private final Map<Object,java.lang.ref.WeakReference<Object>>
        mediaSessionCallbackOwners=new WeakHashMap<>();
    private Object currentCustomerMediaSession;
    private long customerMediaSessionSequence;
    private final java.util.Set<Method> customerNotificationIntentHooks=
        Collections.synchronizedSet(new java.util.HashSet<>());
    private volatile String customerVersionStatusRequestPublisherTrackId;
    private volatile String customerVersionStatusRequestMediaSessionId;
    private volatile java.lang.ref.WeakReference<Object> customerVersionStatusRequestMediaSession =
        new java.lang.ref.WeakReference<>(null);
    private volatile long customerVersionStatusRequestMetadataSequence;
    private volatile long customerVersionStatusRequestRevision;
    private volatile long customerVersionStatusRequestOwnerEpoch=-1L;
    private volatile long customerVersionStatusVerifiedAt;
    private volatile long customerVersionStatusVerifiedOwnerEpoch=-1L;
    private final java.util.concurrent.atomic.AtomicLong customerSongStatusRefreshEvents =
        new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicBoolean customerSongStatusRefreshQueued =
        new java.util.concurrent.atomic.AtomicBoolean();
    private final java.util.concurrent.atomic.AtomicBoolean
        customerSongStatusRefreshNeedsInvalidation=new java.util.concurrent.atomic.AtomicBoolean();
    private final java.util.concurrent.atomic.AtomicLong customerVersionStatusRequestSequence =
        new java.util.concurrent.atomic.AtomicLong();
    private final java.util.ArrayList<java.util.function.Consumer<String>>
        customerVersionStatusWaiters=new java.util.ArrayList<>();
    private NativeCelikomNotification customerNotification;
    private boolean customerSuggestionInFlight;
    private boolean ownerStartRequiresLogin;
    private long ownerAutoStartRetryAfterMs;
    private volatile String ownerAutoStartStatus = "ОЖИДАНИЕ";
    // Limit high-volume MUSIC_APP exception witness records: never change the
    // exception or vendor behavior, and preserve count category on owner export.
    private static final java.util.concurrent.atomic.AtomicInteger musicMetricaExceptions =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger activityPhasesLogged =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger onboardingReads =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean onboardingWriterHooked;
    private final java.util.concurrent.atomic.AtomicInteger onboardingWriterEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final Map<Object, Boolean> onboardingPreferenceStores =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Object, Boolean> yandexMusicPreferenceEditors =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Object, Boolean> onboardingPreferenceEditors =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final java.util.concurrent.atomic.AtomicInteger newIntentObserved =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean newIntentObserverArmed;
    private final java.util.concurrent.atomic.AtomicInteger activityFinishesLogged =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger activityStartsLogged =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean armed;
    private boolean passportArmed;
    private boolean accountCtorHooked;
    private boolean accountQueryHooked;
    private boolean accountAddHooked;
    private boolean accountAuthTokenWitnessHooked;
    private final java.util.concurrent.atomic.AtomicInteger accountAuthTokenWitnessEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean authenticatorTypesHooked;
    private boolean activityResultHooked;
    private boolean activityResultDeliveryHooked;
    private final java.util.concurrent.atomic.AtomicInteger activityResultProducerObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger activityResultDeliveryObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger accountSnapshots =
        new java.util.concurrent.atomic.AtomicInteger();
    // Independent event quotas: a long login cannot exhaust the budget
    // before the decisive account-add result.
    private final java.util.concurrent.atomic.AtomicInteger accountCtorObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger accountQueryObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger accountAddObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger accountRegistryObservations =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger ownAccountCtorRemaps =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger ownAccountQueryRemaps =
        new java.util.concurrent.atomic.AtomicInteger();
    // Real AccountManager result categories only. Never retain, print or
    // transmit master-token contents, password, names, uid or extras.
    private boolean ownedPasswordReturnHooked;
    private final java.util.concurrent.atomic.AtomicInteger ownedPasswordReturnEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    // The real vendor decryptor returns a result object with an exception field.
    // Only that exception's presence is observed. No encrypted or decrypted
    // master-token value, length, account or error message is inspected.
    // Original vendor key-generation is only brought forward before the first
    // Passport subprocess. No existing account, key or token is overwritten.
    // No vendor cryptography implementation or signature checks are replaced.
    private boolean masterKeyPreinitAttempted;
    private boolean passportDecryptOutcomeHooked;
    private final java.util.concurrent.atomic.AtomicInteger passportDecryptOutcomeEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean postLoginPipelineHooked;
    private final java.util.concurrent.atomic.AtomicInteger postLoginPipelineEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger postLoginPipelineSourceEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger postLoginTokenOutcomeEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean postLoginFlowHooked;
    private final java.util.concurrent.atomic.AtomicInteger postLoginFlowEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean postLoginPublishHooked;
    private boolean postLoginConsumeHooked;
    private boolean postLoginNativeRouteHooked;
    private final java.util.concurrent.atomic.AtomicInteger postLoginHookAttempts =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger postLoginStageEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean passportDiagnosticCallbacksReady;
    private final java.util.concurrent.atomic.AtomicInteger passportCrashCaptured = new java.util.concurrent.atomic.AtomicInteger();
    private boolean exitCtorHooked;
    private boolean exitRunHooked;
    private final Map<Object, Integer> constructorModes =
        Collections.synchronizedMap(new WeakHashMap<>());
    // Identity-only linkage. No message, raw exception, stack, class name,
    // PID, thread ID or token ever leaves the process or the map.
    private final Map<Throwable, Boolean> metricaConstructed =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Throwable, String> metricaDetailByThrowable =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Throwable, String> sdkThrowSourceByObject =
        Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Throwable, String> sdkMessageHintByObject =
        Collections.synchronizedMap(new WeakHashMap<>());
    private volatile ClassLoader cloneAppClassLoader;
    private volatile Context exactCloneRuntimeContext;
    // The Xposed module loader cannot see the host's obfuscated publisher ABI.
    // Load only source-first support classes from this same module APK under a
    // child loader whose parent is the exact original host loader. This keeps
    // CC2/fB0 Class identity without changing host, LSPatch or player topology.
    private volatile ClassLoader native120HostLinkedModuleLoader;
    private volatile String native120HostLinkedModuleLoaderStatus =
        "MODE0_HOST_LINKED_MODULE_LOADER_NOT_ATTEMPTED";
    private boolean mediaDataReadWitnessReady;
    private boolean exactFileInfoGetterWitnessReady;
    private boolean exactDirectDownloadGetterWitnessReady;
    private boolean exactExoFactoryWitnessReady;
    private boolean exactExoDescriptorWitnessReady;
    private boolean exactExoDescriptorConstructorWitnessReady;
    private boolean exactExoSourceInstanceHookReady;
    // Hook methods are selected from the exact descriptor-returned factory instance.
    private static final java.util.Set<Method> exactExoFactoryProductMethods =
        Collections.synchronizedSet(new java.util.HashSet<Method>());
    private boolean originalMediaItemSourceAnchorHookReady;
    private boolean originalMediaItemChildDescriptorHookReady;
    // ChromaSync mode 0 is an Ir8 child/Factory construction boundary.
    // Inspect only the ORIGINAL child shape; NEVER authorize an alternate
    // from a read-only observation or construct a replacement without
    // selected Track+Album+edition+queue and approved signed local file.
    private final java.util.concurrent.atomic.AtomicInteger mode0OriginalChildShapeEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    // ChromaSync's two OTHER original #120 callsites, observed in the SAME
    // existing host module. Each original call always proceeds exactly once.
    private boolean originalMode1SourceHookReady;
    private boolean originalMode2PlayerTypeHookReady;
    private final java.util.concurrent.atomic.AtomicInteger mode1OriginalSourceEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger mode2OriginalPlayerEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    // Observe every real Ir8 child, including a target selected after long
    // sessions/prefetch. Bound LOGS by distinct finite enums instead of
    // incorrectly disabling identity collection after eight child births.
    private final java.util.Set<String> mode0EmittedWitnessEnums =
        java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    private void emitMode0Once(String event,String origin,String reason) {
        if(event==null || reason==null)return;
        String key=event+"|"+reason;
        synchronized(mode0EmittedWitnessEnums) {
            if(mode0EmittedWitnessEnums.size()>=64
                    || !mode0EmittedWitnessEnums.add(key))return;
        }
        emit(event,origin,reason);
    }
    private boolean originalChildCoroutineConstructorHookReady;
    private volatile boolean originalChildCoroutineSourceHookReady;
    private boolean exactExoDataOpenWitnessReady;
    // Methods already observed by the pinned wrapper or a dynamically resolved
    // exact nested publisher DataSource. The latter is READ-ONLY and never
    // calls NativeExoAlternateByteRoute.
    private final java.util.Set<Method> exactNestedSourceReadOnlyObserverMethods =
        Collections.synchronizedSet(new java.util.HashSet<Method>());
    // Original signed UC2 DataSpec constructor stores position in the
    // SECOND post-header long, private field "else" (strict 2025 gate).
    // If the pinned structural contract drifts, use publisher original.
    private volatile Field originalUc2PositionField;
    private volatile Field originalUc2LengthField;
    private volatile Field originalUc2UriOffsetField;
    private static final NativeExoAlternateByteRoute NATIVE_ALT_EXO_BYTES=
        new NativeExoAlternateByteRoute();
    private boolean exactExoDataReadWitnessReady;
    private boolean exactExoDataCloseWitnessReady;
    private boolean nativeTrackAlbumHookAttempted;
    private boolean nativeTrackAlbumFieldAttempted;
    private boolean nativeTrackAlbumHookReady;
    private boolean nativeTrackAlbumCopyHookAttempted;
    private boolean nativeTrackAlbumCopyHookReady;
    private boolean nativeTrackFlowHookReady;
    private boolean nativeTrackRequestHookReady;
    private boolean nativeTrackContinuationHookReady;
    private boolean nativeTrackWrapperHookReady;
    private boolean issuerTrackIdProxyHookReady;
    // BETA114: select the exact Retrofit Response ABI and discover the actual
    // returned Call instance's parse boundary before Retrofit delivers it.
    private volatile boolean fckResponseConstructorHookReady;
    private volatile boolean fckOkHttpCallFactoryHookReady;
    private volatile boolean fckOkHttpResponseHookReady;
    private final java.util.Set<Method> fckOkHttpCallFactoryHookedMethods =
        new java.util.HashSet<>();
    private final java.util.Set<Method> fckOkHttpEnqueueHookedMethods =
        new java.util.HashSet<>();
    private final java.util.Set<Method> fckOkHttpExecuteHookedMethods =
        new java.util.HashSet<>();
    private final java.util.Set<Method> fckRetrofitEnqueueHookedMethods =
        new java.util.HashSet<>();
    private final java.util.Set<Method> fckRetrofitExecuteHookedMethods =
        new java.util.HashSet<>();
    private final java.util.Set<Method> fckOkHttpCallbackResponseHookedMethods =
        new java.util.HashSet<>();
    private final java.util.concurrent.atomic.AtomicInteger fckOkHttpCallFactoryEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckOkHttpResponseLinkEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private volatile boolean fckResponseBodyGetterHookReady;
    private final java.util.Set<Method> fckResponseBodyGetterHookedMethods =
        new java.util.HashSet<>();
    private final java.util.concurrent.atomic.AtomicInteger fckResponseBodyGetterCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    private volatile boolean fckOkHttpParseResponseHookReady;
    private final java.util.Set<Method> fckOkHttpParseResponseHookedMethods =
        new java.util.HashSet<>();
    private final java.util.concurrent.atomic.AtomicInteger fckOkHttpParseResponseCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.IdentityHashMap<Object,Boolean> fckProcessedRawResponses =
        new java.util.IdentityHashMap<>();
    private final java.util.ArrayDeque<Object> fckProcessedRawResponseOrder =
        new java.util.ArrayDeque<>();
    private volatile boolean fckCipherHooksReady;
    private final java.util.Set<Method> fckCipherHookedMethods =
        new java.util.HashSet<>();
    private final java.util.concurrent.atomic.AtomicInteger fckCipherInitHooksRegistered =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckCipherTransformHooksRegistered =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckCipherMarkerInitEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckCipherPassThroughCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckCipherUnsupportedCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoReplacementEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoReplacementMisses =
        new java.util.concurrent.atomic.AtomicInteger();
    // Retrofit Response may be defined by more than one runtime loader.
    // Keep class identity, not loader-name equality, as the de-duplication key.
    private final List<Class<?>> fckResponseHookedClasses = new java.util.ArrayList<>();
    private volatile boolean fckResponsePinnedHost;
    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoResponseEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoRequestEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger customerMediaUriIdentityEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    // Restored owner-accepted MAINLINE-1 audio-only FileInfo request evidence.
    // UI status still uses the separate exact Request/MediaSession correlation.
    private final java.util.LinkedHashMap<String,Long> playbackFileInfoRequestTrackIds =
        new java.util.LinkedHashMap<>();
    // Existing FileInfo hook requests are correlated with existing MediaSession callbacks.
    // This state is not part of the audio grant/DTO pipeline.
    private final NativeCurrentSong.PublisherFileInfoRevisionCorrelation recentFileInfoRequests =
        new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
    private boolean nativeTrackContinuationResumeHookReady;
    private boolean nativeMainContinuationResumeHookReady;
    private final java.util.HashSet<Method> issuerTrackIdProxyMethods =
        new java.util.HashSet<>();
    private boolean nativeTcaCreatorHookAttempted;
    private boolean nativeTcaCreatorHookReady;
    private volatile java.lang.reflect.Field nativeTcaCreatorTrackField;
    private boolean nativeMainContinuationHookReady;
    private boolean nativeMainSourceHookReady;
    private final java.util.concurrent.atomic.AtomicInteger mediaDataReadCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean mediaExtractorSourceHookReady;
    private final java.util.concurrent.atomic.AtomicInteger mediaExtractorSourceCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    // Max 8 weak references; identity (==) only. NEVER hashCode(), equals(),
    // toString(), leak an identity hash, emit a vendor name or retain audio.
    // A successful match proves only framework source-object continuity.
    private final java.util.List<java.lang.ref.WeakReference<Object>>
        mediaExtractorObservedSources = new java.util.ArrayList<>();
    private final java.util.concurrent.atomic.AtomicInteger mediaReaderIdentityMatches =
        new java.util.concurrent.atomic.AtomicInteger();
    // Only finite source/read/extractor categories are kept in memory.
    // Export on explicit owner action; never write from the audio readAt hot path.
    // This is NOT audible replacement, current-track identity or grant proof.
    private static final StageBAudioEvidence STAGE_B_AUDIO = new StageBAudioEvidence();
    // Uses the existing canonical NativeReplacementLifecycle model, in the
    // real source setter observer. Default is DISABLED: only ORIGINAL audio.
    private static final NativeEarlySourceLifecycleBridge NATIVE_EARLY_ADMISSION =
        new NativeEarlySourceLifecycleBridge(
            () -> System.nanoTime()/1_000_000L,
            NATIVE_ALT_EXO_BYTES,System::currentTimeMillis);
    static {
        // Re-publish the existing current-song event when the exact original
        // source generation is invalidated, confirmed, or receives its ID.
        NATIVE_EARLY_ADMISSION.setCurrentSongUiRefresh(CURRENT_CUSTOMER_SONG::refresh);
        // Keep the original READ_ONLY source-batch diagnostic/PCM baseline.
        // On this single PRIVATE owner branch, exactly one allowlisted
        // original 2010 source is eligible for a separately authenticated
        // signed-MPEG native Exo trial. The trial is fail-closed until
        // owner activate + exact setter/Child/Factory + current Timeline
        // PeriodID + DataSource first-open have all been confirmed.
        // All other songs, account states and PCM paths stay read-only.
        if(SOURCE_FIRST_BATCH_READ_ONLY) {
            NATIVE_EARLY_ADMISSION.enableSourceBatchReadOnly();
            // Deliberately do not enable the old native Exo substitution path:
            // this build tests the competitor-style FileInfo/Cipher route alone.
        }
    }

    // Signed original embedded in owner-accepted NAV17 only: 2025.10.4
    // code 24025542. Counters are exported on owner tap; no hot-path disk I/O.
    private static final NativeRendererStreamEvidence NATIVE_RENDERER_EVIDENCE =
        new NativeRendererStreamEvidence();
    // A1-562: one bounded main-loop scheduler rechecks only weak pending ID-B tuples.
    // It never observes or changes audio, and stops when the bounded pending set is empty.
    private static final android.os.Handler A1562_PENDING_READ_HANDLER =
        new android.os.Handler(android.os.Looper.getMainLooper());
    private static final A1562PendingSourceReadWakeup A1562_PENDING_READ_WAKEUP =
        new A1562PendingSourceReadWakeup(
            (task,delayMs)->A1562_PENDING_READ_HANDLER.postDelayed(task,delayMs),
            ()->android.os.SystemClock.elapsedRealtime(),
            now->{
                A1513IdBReadOnlyWitness.PendingSourceRead[] pending=
                    STAGE_B_AUDIO.snapshotA1562PendingSourceReads(now);
                emitA1562PendingReadLedgerDiagnostics();
                return pending;
            },
            (pending,now)->recheckA1562PendingSourceRead(
                pending,now,"BOUNDED_HANDLER_RECHECK"));
    // A1-476: passive first positive audio read / exact successful FileInfo URL
    // correlation. No playback mutation, and no URLs in diagnostic exports.
    private static final ModeTransitionSourceReadWitness MODE_TRANSITION_READ_WITNESS =
        new ModeTransitionSourceReadWitness();
    // A1-478: only exact own FileInfo DTOs, weak and bounded. No Exo mutations.
    private static final ModeTransitionResponseRestore MODE_TRANSITION_RESPONSE_RESTORE =
        new ModeTransitionResponseRestore();

    private static String a1476ExactUc2Uri(Object spec) {
        if(spec==null)return null;
        try {
            Field match=null;
            for(Field candidate:spec.getClass().getDeclaredFields()) {
                if(candidate.getType()!=android.net.Uri.class
                        ||java.lang.reflect.Modifier.isStatic(candidate.getModifiers()))
                    continue;
                if(match!=null)return null; // ambiguous signed type: UNKNOWN
                match=candidate;
            }
            if(match==null)return null;
            match.setAccessible(true);
            Object uri=match.get(spec);
            return uri instanceof android.net.Uri ? uri.toString() : null;
        } catch(Throwable ignored) {return null;}
    }
    // A1-610 read-only DataSpec cache-key field; signed UC2 has one String
    // key. Shape drift/ambiguity fails closed; no DataSpec mutation.
    private static String a1610ExactUc2Key(Object spec) {
        if(spec==null||!"UC2".equals(spec.getClass().getName()))return null;
        try {
            Field match=null;
            for(Field candidate:spec.getClass().getDeclaredFields()) {
                if(candidate.getType()!=String.class
                        ||java.lang.reflect.Modifier.isStatic(candidate.getModifiers()))continue;
                if(match!=null)return null;
                match=candidate;
            }
            if(match==null)return null;
            match.setAccessible(true);
            Object key=match.get(spec);
            return key instanceof String?(String)key:null;
        }catch(Throwable ignored){return null;}
    }

    // BETA49: only a real signed owner grant can start an off-thread decoder.
    // The existing AudioTrack remains the sole renderer/output clock.
    private static final NativePcmAlternateDecoder OWNER_ALT_PCM =
        new NativePcmAlternateDecoder();
    static void approvedOwnerDecodedAudio(
            pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant grant,
            long generation) {
        if(!SOURCE_FIRST_BATCH_READ_ONLY)
            OWNER_ALT_PCM.approved(grant,generation);
    }
    static void revokeOwnerDecodedAudio() {OWNER_ALT_PCM.revoke();}
    static void warmOwnerDecodedAudio(
            pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant grant) {
        if(!SOURCE_FIRST_BATCH_READ_ONLY)OWNER_ALT_PCM.warm(grant);
    }
    private boolean rendererAttachScopeHooked;
    private boolean rendererStreamSetHooked;
    private boolean rendererSampleReadHooked;
    private boolean rendererComparatorHooked;
    private boolean rendererDetachHooked;
    private boolean rendererSecondaryCallerHooked;
    private boolean rendererEngineHolderScopeHooked;
    private boolean nav29TrackPlayerScopeHooked;
    private boolean nav29NativeSourceSetterHooked;
    private boolean a1OriginalPeriodPrepareHookAttempted;
    private boolean nav29PeriodFieldsReady;
    private boolean nav52PeriodConstructorHooked;
    private boolean nav47PeriodStreamAdapterFieldsReady;
    private boolean nav30PeriodAdapterHooked;
    private boolean nav30PeriodFactoryHooked;
    private boolean nav31HolderSelectHooked;


    private void rememberMediaExtractorSource(Object obj) {
        if (obj == null) return;
        synchronized (mediaExtractorObservedSources) {
            for (java.lang.ref.WeakReference<Object> link : mediaExtractorObservedSources)
                if (link.get() == obj) return;
            if (mediaExtractorObservedSources.size() < 8)
                mediaExtractorObservedSources.add(new java.lang.ref.WeakReference<>(obj));
        }
    }

    private boolean readerWasPassedToExtractor(Object obj) {
        if (obj == null) return false;
        synchronized (mediaExtractorObservedSources) {
            for (java.lang.ref.WeakReference<Object> link : mediaExtractorObservedSources)
                if (link.get() == obj) return true;
        }
        return false;
    }
    private boolean ownRouteHooked;
    private final java.util.concurrent.atomic.AtomicInteger ownRouteEvents =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean privatePushBoolWitnessReady;
    private boolean exactPushProviderReady;
    private final java.util.concurrent.atomic.AtomicInteger exactPushProviderHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean metricaProviderQueryHookReady;
    private boolean metricaServiceHookReady;
    private final java.util.concurrent.atomic.AtomicInteger metricaServiceHitCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger metricaProviderQueryHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean privatePushSitesReady;
    private boolean allFatalGuardsReady;
    private boolean exactFatalObjectReady;
    private static final class ExactPushFrame {
        int yes, no, other, failed;
        boolean providerThrewAfterTrue;
        // In-memory throwable identity only; never expose or stringify object.
        final java.util.IdentityHashMap<Throwable,String> constructed =
            new java.util.IdentityHashMap<>();
    }
    private final ThreadLocal<ExactPushFrame> scopedPushCall=new ThreadLocal<>();
    private static String frameCategory(ExactPushFrame f) {
        if (f.failed>0) return "GUARD_THROW";
        if (f.yes>0 && f.no>0) return "GUARD_MIXED";
        if (f.yes>0) return "GUARD_TRUE_ONLY";
        if (f.no>0) return "GUARD_FALSE_ONLY";
        if (f.other>0) return "GUARD_NONBOOLEAN";
        return "GUARD_NOT_IN_CALL";
    }
    private final java.util.concurrent.atomic.AtomicInteger exactFatalObjectHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger allFatalGuardHitCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger privatePushSiteHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger privatePushBoolHits =
        new java.util.concurrent.atomic.AtomicInteger();

    @Override public void onModuleLoaded(ModuleLoadedParam param) { }

    @Override public void onPackageLoaded(PackageLoadedParam param) {
        if (!PACKAGE.equals(param.getPackageName())) return;
        // A1-474: the auxiliary process must NOT arm vendor hooks. LSPatch's
        // Activity ClassLoader resolves only its inner origin APK. Use the
        // framework Activity already visible on the boot classpath and run
        // exclusively this owner module's validated restart callback.
        if (isOwnRestartHelperProcess()) {
            installOwnFrameworkRestartHelperHook();
            return;
        }
        // Exact prior ordering for every NON-helper clone process.
        installOnboardingWriterWitness();
        installOwnedResourceRouteTrial();
        installCloneAccountTypeBridge();
        if (isPassportProcess()) armPassport();
        else {
            NATIVE_EARLY_ADMISSION.setCurrentSongUiRefresh(
                this::scheduleCustomerSongVersionStatusRefresh);
            arm();
        }
    }

    @Override public void onPackageReady(PackageReadyParam param) {
        if (!PACKAGE.equals(param.getPackageName())) return;
        if (isOwnRestartHelperProcess()) return; // A1-474: isolated helper
        installCloneAccountTypeBridge();
        if (isPassportProcess()) armPassport();
        else if (PACKAGE.equals(Application.getProcessName())) arm();
    }


    // A1-474: only an Android framework class can be resolved from the
    // LSPatch-origin ClassLoader that Android uses for manifest components.
    // The restart algorithm remains in this already-loaded owner Xposed module.
    private static boolean isOwnRestartHelperProcess() {
        return (PACKAGE + ":celikom_restart").equals(Application.getProcessName());
    }

    private boolean ownFrameworkRestartHookInstalled;

    private synchronized void installOwnFrameworkRestartHelperHook() {
        if (ownFrameworkRestartHookInstalled || !isOwnRestartHelperProcess()) return;
        try {
            Method onCreate = Activity.class.getDeclaredMethod("onCreate", Bundle.class);
            onCreate.setAccessible(true);
            hook(onCreate).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object original = chain.proceed(); // never suppress framework lifecycle
                    Object current = chain.getThisObject();
                    if (current instanceof Activity
                            && current.getClass() == Activity.class
                            && isOwnRestartHelperProcess()) {
                        try {
                            onOwnFrameworkHelperCreated((Activity) current);
                        } catch (Throwable ignored) {
                            // Fail-closed: no unverified MAIN process may be killed.
                        }
                    }
                    return original;
                });
            ownFrameworkRestartHookInstalled = true;
        } catch (Throwable ignored) {
            // The MAIN watchdog reports missing acknowledgement. No fallback
            // to a vendor component or class not present in the origin loader.
        }
    }

    private static void noteOwnFrameworkHelper(Activity activity, String step) {
        if (activity == null || !isOwnRestartHelperProcess()) return;
        try {
            String safe = step == null ? "UNKNOWN" :
                    step.replaceAll("[^A-Z0-9_]", "_");
            String line = "event=CELIKOM_MODE_SWITCH;origin=OWN_HELPER;stage=" + safe
                    + ";wall_ms=" + System.currentTimeMillis()
                    + ";elapsed_ms=" + android.os.SystemClock.elapsedRealtime()
                    + ";pid=" + android.os.Process.myPid()
                    + ";task_id=" + activity.getTaskId()
                    + ";main_mode_stop=" + activity.getSharedPreferences(
                        "celikom_next_track_buttons_v1", Context.MODE_PRIVATE)
                        .getBoolean("manual_stop", false)
                    + ";thread=MAIN\n";
            try (FileOutputStream stream = new FileOutputStream(
                    new File(activity.getFilesDir(),
                        "celikom_mode_switch_trace_v1.log"), true)) {
                stream.write(line.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) { }
    }

    /** A1-479: enforce mode/generation/TTL in the ACTUAL framework helper
     * used by the installed clone (host Activity DEX is not the launcher). */
    private static boolean verifiedOwnFrameworkTransition(
            Activity activity,android.content.SharedPreferences prefs) {
        if(activity==null || prefs==null)return false;
        String mode=prefs.getString("requested_mode","");
        long generation=prefs.getLong("requested_generation",0L);
        long at=prefs.getLong("requested_at_wall_ms",0L);
        long now=System.currentTimeMillis();
        android.content.SharedPreferences intent=activity.getSharedPreferences(
            "celikom_next_track_buttons_v1",Context.MODE_PRIVATE);
        boolean stopped=intent.getBoolean("manual_stop",false);
        return (("START".equals(mode) && !stopped)
                ||("STOP".equals(mode) && stopped))
            && generation>0L
            && generation==intent.getLong("mode_generation",-1L)
            && at>0L && now>=at && now-at<=CelikomModeBootstrapLease.MAX_AGE_MS;
    }


    /**
     * A1-483: the runtime component is Android's own Activity, NOT the
     * standalone host-Dex CelikomRestartTrampolineActivity. This is the only
     * visual cover actually reached through the installed LSPatch helper hook.
     * Do not change any restart authorization, PID, delay or launch operation.
     */
    private static void showOwnFrameworkRestartCover(Activity activity,String mode) {
        final int bg=android.graphics.Color.rgb(11,16,19);
        final int mint=android.graphics.Color.rgb(93,219,179);
        final int fg=android.graphics.Color.rgb(239,246,244);
        final float density=activity.getResources().getDisplayMetrics().density;
        final android.view.Window window=activity.getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bg));
        window.setStatusBarColor(bg);
        window.setNavigationBarColor(bg);
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        android.widget.FrameLayout root=new android.widget.FrameLayout(activity);
        root.setBackgroundColor(bg);
        android.widget.LinearLayout column=new android.widget.LinearLayout(activity);
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        column.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        int pad=Math.round(28*density);
        column.setPadding(pad,pad,pad,pad);
        TextView brand=new TextView(activity);
        brand.setText("●  CELIKOM");
        brand.setTextSize(26f);
        brand.setTypeface(null,android.graphics.Typeface.BOLD);
        brand.setTextColor(mint);
        brand.setGravity(android.view.Gravity.CENTER);
        column.addView(brand);
        TextView title=new TextView(activity);
        title.setText("STOP".equals(mode)
            ?"Возвращаем оригинальный звук":"Включаем CELIKOM");
        title.setTextSize(20f);
        title.setTextColor(fg);
        title.setGravity(android.view.Gravity.CENTER);
        android.widget.LinearLayout.LayoutParams titleLayout=
            new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLayout.topMargin=Math.round(32*density);
        column.addView(title,titleLayout);
        android.widget.ProgressBar spinner=new android.widget.ProgressBar(activity);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(mint));
        android.widget.LinearLayout.LayoutParams spinLayout=
            new android.widget.LinearLayout.LayoutParams(
                Math.round(42*density),Math.round(42*density));
        spinLayout.topMargin=Math.round(28*density);
        column.addView(spinner,spinLayout);
        TextView status=new TextView(activity);
        status.setText("Обновляем воспроизведение…");
        status.setTextSize(15f);
        status.setTextColor(android.graphics.Color.rgb(171,194,187));
        status.setGravity(android.view.Gravity.CENTER);
        android.widget.LinearLayout.LayoutParams statusLayout=
            new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLayout.topMargin=Math.round(18*density);
        column.addView(status,statusLayout);
        android.widget.FrameLayout.LayoutParams center=
            new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER);
        root.addView(column,center);
        activity.setContentView(root);
        noteOwnFrameworkHelper(activity,"BRANDED_RESTART_COVER_SHOWN");
    }

    private static void onOwnFrameworkHelperCreated(Activity activity) {
        if (!isOwnRestartHelperProcess() || activity.getClass() != Activity.class
                || !PACKAGE.equals(activity.getPackageName())) return;
        Intent intent = activity.getIntent();
        if (intent == null) { activity.finish(); return; }
        final int mainPid = intent.getIntExtra("main_pid", -1);
        final long token = intent.getLongExtra("restart_nonce", 0L);
        if (mainPid <= 1 || mainPid == android.os.Process.myPid() || token <= 0L) {
            noteOwnFrameworkHelper(activity, "ABORT_IDENTITY_REJECTED");
            activity.finish();
            return;
        }
        android.content.SharedPreferences prefs = activity.getSharedPreferences(
                "celikom_restart_trial_v1", Context.MODE_PRIVATE);
        if (prefs.getLong("requested_token", -1L) != token
                || prefs.getLong("authorized_token", -1L) != token
                || prefs.getLong("consumed_token", -1L) == token) {
            noteOwnFrameworkHelper(activity, "ABORT_ONESHOT_AUTHORIZATION_REJECTED");
            activity.finish();
            return;
        }
        if (!verifiedOwnFrameworkTransition(activity,prefs)) {
            noteOwnFrameworkHelper(activity,"ABORT_MODE_GENERATION_OR_TTL_REJECTED");
            activity.finish();
            return;
        }
        if (!prefs.edit().putLong("helper_ack_token", token).commit()) {
            noteOwnFrameworkHelper(activity, "ABORT_ACK_COMMIT_REJECTED");
            activity.finish();
            return;
        }
        noteOwnFrameworkHelper(activity, "HELPER_ONCREATE_ACK");
        NativeA1481ForensicJournal.authorizedModeBoundary(activity,
            prefs.getString("requested_mode",""),prefs.getLong("requested_generation",0L));
        // This live framework hook owns the visible cover. Keep the 300ms
        // restart scheduling below even if OEM UI rendering throws.
        noteOwnFrameworkHelper(activity,"A1483_COVER_RENDER_ENTER");
        try {
            showOwnFrameworkRestartCover(activity,prefs.getString("requested_mode",""));
        } catch (Throwable visualFailure) {
            noteOwnFrameworkHelper(activity,"A1483_COVER_RENDER_FAILED");
            TextView fallback=new TextView(activity);
            fallback.setText("Обновляем CELIKOM…");
            fallback.setTextSize(18f);
            fallback.setPadding(24,48,24,24);
            activity.setContentView(fallback);
        }
        new android.os.Handler(Looper.getMainLooper()).postDelayed(
                () -> performOwnFrameworkHelperRestart(activity, mainPid, token), 300L);
    }

    private static void performOwnFrameworkHelperRestart(
            Activity activity, int mainPid, long token) {
        if (activity == null || activity.isFinishing()
                || !isOwnRestartHelperProcess()
                || mainPid <= 1 || mainPid == android.os.Process.myPid()) return;
        android.content.SharedPreferences prefs = activity.getSharedPreferences(
                "celikom_restart_trial_v1", Context.MODE_PRIVATE);
        if (prefs.getLong("requested_token", -1L) != token
                || prefs.getLong("authorized_token", -1L) != token
                || prefs.getLong("consumed_token", -1L) == token) {
            noteOwnFrameworkHelper(activity, "ABORT_ONESHOT_AUTHORIZATION_REJECTED");
            activity.finish();
            return;
        }
        if (!verifiedOwnFrameworkTransition(activity,prefs)) {
            noteOwnFrameworkHelper(activity,"ABORT_MODE_GENERATION_OR_TTL_REJECTED");
            activity.finish();
            return;
        }
        ActivityManager am = (ActivityManager) activity.getSystemService(
                Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> running =
                am == null ? null : am.getRunningAppProcesses();
        int exactMainCount = 0;
        if (running != null) {
            for (ActivityManager.RunningAppProcessInfo info : running) {
                if (info != null && info.pid == mainPid
                        && info.uid == android.os.Process.myUid()
                        && PACKAGE.equals(info.processName)) exactMainCount++;
            }
        }
        noteOwnFrameworkHelper(activity,
                exactMainCount == 1 ? "MAIN_PID_VERIFIED" : "MAIN_PID_REJECTED");
        if (exactMainCount != 1) {
            activity.finish(); // fail-closed, never terminate an ambiguous PID
            return;
        }
        Intent launcher = activity.getPackageManager()
                .getLaunchIntentForPackage(PACKAGE);
        if (launcher == null || !prefs.edit()
                .putLong("consumed_token", token).commit()) {
            noteOwnFrameworkHelper(activity, "ABORT_LAUNCHER_OR_CONSUME");
            activity.finish();
            return;
        }
        try {
            noteOwnFrameworkHelper(activity, "MAIN_TERMINATION_REQUESTED");
            android.os.Process.killProcess(mainPid);
            final int helperPid = android.os.Process.myPid();
            android.os.Handler handler = new android.os.Handler(Looper.getMainLooper());
            handler.postDelayed(() -> {
                if (!isOwnRestartHelperProcess()
                        || android.os.Process.myPid() != helperPid) return;
                try {
                    launcher.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(launcher);
                    noteOwnFrameworkHelper(activity, "LAUNCHER_START_ACTIVITY_RETURNED");
                    handler.postDelayed(() -> {
                        if (isOwnRestartHelperProcess()
                                && android.os.Process.myPid() == helperPid) {
                            noteOwnFrameworkHelper(activity,
                                    "HELPER_FINISH_AFTER_RELAUNCH");
                            activity.finish();
                            android.os.Process.killProcess(helperPid);
                        }
                    }, 1400L);
                } catch (RuntimeException failed) {
                    noteOwnFrameworkHelper(activity, "USER_LAUNCH_REQUIRED");
                    TextView fallback = new TextView(activity);
                    fallback.setText("Не удалось автоматически открыть CELIKOM.");
                    activity.setContentView(fallback);
                    // No destructive retry; user can open app manually.
                }
            }, 600L);
        } catch (RuntimeException failed) {
            noteOwnFrameworkHelper(activity, "ABORT_MAIN_TERMINATION_REJECTED");
            activity.finish();
        }
    }

    /**
     * Clone-owned account compatibility. Android's real AccountManager
     * authenticator ownership check remains fully enforced: after the paired
     * resource change the clone owns only PACKAGE+".passport", not the
     * publisher's "com.yandex.passport" type. Never borrow publisher accounts.
     *
     * Hooking the public Account(String,String) constructor catches the
     * issuer SDK's hardcoded compile-time account type without modifying
     * any signed issuer bytecode. No credentials, cookies, names or tokens are
     * observed. Do not simulate AccountManager success or handle exceptions.
     */
    private static String ownAccountTypeCategory(String value) {
        if (OWN_ACCOUNT_TYPE.equals(value)) return "CLONE_OWN";
        if (STOCK_ACCOUNT_TYPE.equals(value)) return "PUBLISHER_TYPE";
        if (value != null && value.startsWith(STOCK_ACCOUNT_TYPE + "."))
            return "PASSPORT_OTHER";
        return "OTHER_TYPE";
    }

    private static String ownAccountCountCategory(Object value) {
        if (!(value instanceof Account[])) return "NON_ARRAY";
        int n=((Account[])value).length;
        return n == 0 ? "ZERO" : n == 1 ? "ONE" : "MULTIPLE";
    }

    /** Diagnostic account-ownership snapshot only. Never reads account names,
     * tokens, numbers, account extras, cookies or passwords. */
    private void observeAccountSnapshot(Activity activity) {
        if (activity == null || accountSnapshots.incrementAndGet() > 16) return;
        try {
            AccountManager am=AccountManager.get(activity);
            if (am == null) {
                emit("ACCOUNT_STATE", "ANDROID", "NO_MANAGER");
                return;
            }
            android.accounts.AuthenticatorDescription[] all=am.getAuthenticatorTypes();
            boolean owned=false, stock=false;
            if (all != null) {
                for (android.accounts.AuthenticatorDescription a : all) {
                    if (a != null && OWN_ACCOUNT_TYPE.equals(a.type)
                            && PACKAGE.equals(a.packageName)) owned=true;
                    if (a != null && STOCK_ACCOUNT_TYPE.equals(a.type)) stock=true;
                }
            }
            emit("ACCOUNT_OWNER", owned ? "OWN_PRESENT" : "OWN_ABSENT",
                stock ? "PUBLISHER_PRESENT" : "PUBLISHER_ABSENT");
            emit("ACCOUNT_STATE", "CLONE_OWN",
                ownAccountCountCategory(am.getAccountsByType(OWN_ACCOUNT_TYPE)));
        } catch (SecurityException e) {
            emit("ACCOUNT_STATE", "CLONE_OWN", "DENIED");
        } catch (Throwable ignored) {
            emit("ACCOUNT_STATE", "CLONE_OWN", "UNAVAILABLE");
        }
    }


    /**
     * The original 2025 Passport account-store code invokes
     * AccountManager.getPassword(account) to recover its own encrypted master
     * token. Observe existence only on clone-owned accounts. In particular,
     * REAL AccountManager return/exception stays completely unchanged.
     */
    private synchronized void observeOwnedPasswordReturn() {
        if (ownedPasswordReturnHooked) return;
        try {
            Method m = AccountManager.class.getDeclaredMethod("getPassword", Account.class);
            hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object candidate = chain.getArg(0);
                    boolean ours = candidate instanceof Account
                        && OWN_ACCOUNT_TYPE.equals(((Account) candidate).type);
                    Object result;
                    try {
                        result = chain.proceed();
                    } catch (Throwable failure) {
                        if (ours && ownedPasswordReturnEvents.incrementAndGet() <= 16)
                            emit("MASTER_TOKEN_READ", isPassportProcess() ? "PASSPORT" : "MAIN",
                                "THREW");
                        throw failure;
                    }
                    if (ours && ownedPasswordReturnEvents.incrementAndGet() <= 16)
                        emit("MASTER_TOKEN_READ", isPassportProcess() ? "PASSPORT" : "MAIN",
                            result instanceof String && !((String) result).isEmpty()
                                ? "PRESENT" : "NULL_OR_EMPTY");
                    return result;
                });
            ownedPasswordReturnHooked = true;
            emit("MASTER_TOKEN_HOOK", "ANDROID", "REGISTERED");
        } catch (Throwable ignored) {
            emit("MASTER_TOKEN_HOOK", "ANDROID", "NO_HOOK");
        }
    }

    private synchronized void installCloneAccountTypeBridge() {
        String process;
        try { process=Application.getProcessName(); }
        catch (Throwable ignored) { return; }
        if (!PACKAGE.equals(process) && !PASSPORT_PROCESS.equals(process)) return;

        if (!accountCtorHooked) {
            try {
                Constructor<Account> ctor=Account.class.getDeclaredConstructor(
                    String.class, String.class);
                hook(ctor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        if (STOCK_ACCOUNT_TYPE.equals(chain.getArg(1))) {
                            // Preserve the actual account name untouched and
                            // pass the new owned type to the REAL constructor.
                            Object value=chain.proceed(new Object[]{
                                chain.getArg(0), OWN_ACCOUNT_TYPE});
                            if (ownAccountCtorRemaps.getAndIncrement()<8)
                                emit("ACCOUNT_BRIDGE", "CONSTRUCTOR", "STOCK_TO_OWN");
                            return value;
                        }
                        Object value=chain.proceed();
                        if (accountCtorObservations.incrementAndGet()<=16)
                            emit("ACCOUNT_CTOR", ownAccountTypeCategory(
                                chain.getArg(1) instanceof String
                                    ? (String)chain.getArg(1) : null), "REAL_RETURN");
                        return value;
                    });
                accountCtorHooked=true;
            } catch (Throwable ignored) { }
        }

        if (!accountQueryHooked) {
            try {
                Method query=AccountManager.class.getDeclaredMethod(
                    "getAccountsByType", String.class);
                hook(query).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean remap=STOCK_ACCOUNT_TYPE.equals(chain.getArg(0));
                        String type=chain.getArg(0) instanceof String
                            ? (String)chain.getArg(0) : null;
                        try {
                            // Preserve the original NAV7 scoped remap; observe
                            // only the returned array length (never its content).
                            Object value=remap
                                ? chain.proceed(new Object[]{OWN_ACCOUNT_TYPE})
                                : chain.proceed();
                            if (remap && ownAccountQueryRemaps.getAndIncrement()<8)
                                emit("ACCOUNT_BRIDGE", "QUERY", "STOCK_TO_OWN");
                            if (accountQueryObservations.incrementAndGet()<=32)
                                emit("ACCOUNT_QUERY",
                                    ownAccountTypeCategory(type),
                                    ownAccountCountCategory(value));
                            return value;
                        } catch (Throwable failure) {
                            if (accountQueryObservations.incrementAndGet()<=32)
                                emit("ACCOUNT_QUERY",
                                    ownAccountTypeCategory(type),
                                    failure instanceof SecurityException
                                        ? "DENIED" : "THREW");
                            throw failure;
                        }
                    });
                accountQueryHooked=true;
            } catch (Throwable ignored) { }
        }

        // Exactly the system API that reported the owner's original
        // authorizeByCookie denial. Always forward the REAL operation
        // and boolean, without reading any password or Bundle value.
        if (!accountAddHooked) {
            try {
                Method add=AccountManager.class.getDeclaredMethod("addAccountExplicitly",
                    Account.class,String.class,Bundle.class);
                hook(add).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object raw=chain.getArg(0);
                        String type=raw instanceof Account ? ((Account)raw).type : null;
                        String family=ownAccountTypeCategory(type);
                        try {
                            Object result=chain.proceed();
                            if (accountAddObservations.incrementAndGet()<=16)
                                emit("ACCOUNT_ADD", family,
                                    Boolean.TRUE.equals(result) ? "ADDED"
                                        : "NOT_ADDED");
                            return result;
                        } catch (Throwable failure) {
                            if (accountAddObservations.incrementAndGet()<=16)
                                emit("ACCOUNT_ADD", family,
                                    failure instanceof SecurityException
                                        ? "DENIED" : "THREW");
                            throw failure;
                        }
                    });
                accountAddHooked=true;
            } catch (Throwable ignored) { }
        }
        if (!authenticatorTypesHooked) {
            try {
                Method types=AccountManager.class.getDeclaredMethod(
                    "getAuthenticatorTypes");
                hook(types).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed();
                        // Account types only: snapshot above performs the
                        // explicit unique owned-vs-stock registry checks.
                        if (accountRegistryObservations.incrementAndGet()<=16)
                            emit("ACCOUNT_REGISTRY", "ANDROID",
                                result instanceof android.accounts.AuthenticatorDescription[]
                                    ? "RETURN" : "UNAVAILABLE");
                        return result;
                    });
                authenticatorTypesHooked=true;
            } catch (Throwable ignored) { }
        }
        observeOwnedPasswordReturn();
        installAccountAuthTokenRequestWitness();
        emit("ACCOUNT_BRIDGE", "REGISTERED",
            accountCtorHooked && accountQueryHooked && accountAddHooked
                ? "BOTH_PLUS_ADD_OBS" : accountCtorHooked && accountQueryHooked
                ? "BOTH" : accountCtorHooked ? "CTOR_ONLY"
                : accountQueryHooked ? "QUERY_ONLY" : "NO_HOOK");
    }

    /**
     * Read-only witness for AccountManager APIs that can open Android's
     * credential-grant UI. It records only the caller package/class/method,
     * API overload, process and account-type category. The real API call,
     * arguments, return value and exception are passed through unchanged.
     */
    private synchronized void installAccountAuthTokenRequestWitness() {
        if(accountAuthTokenWitnessHooked)return;
        int hooked=0;
        for(Method method:AccountManager.class.getDeclaredMethods()){
            Class<?>[] parameterTypes=method.getParameterTypes();
            boolean getAuthToken="getAuthToken".equals(method.getName())
                    &&parameterTypes.length>=2
                    &&Account.class.isAssignableFrom(parameterTypes[0])
                    &&parameterTypes[1]==String.class;
            boolean getAuthTokenByFeatures="getAuthTokenByFeatures".equals(method.getName())
                    &&parameterTypes.length>=3
                    &&parameterTypes[0]==String.class
                    &&parameterTypes[1]==String.class;
            if(!getAuthToken&&!getAuthTokenByFeatures)continue;
            try{
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        int event=accountAuthTokenWitnessEvents.incrementAndGet();
                        if(event<=32){
                            String process=isPassportProcess()?"CLONE_PASSPORT":"CLONE_MAIN";
                            String accountType;
                            if(getAuthToken){
                                Object raw=chain.getArg(0);
                                accountType=ownAccountTypeCategory(
                                    raw instanceof Account?((Account)raw).type:null);
                            }else{
                                Object raw=chain.getArg(0);
                                accountType=ownAccountTypeCategory(
                                    raw instanceof String?(String)raw:null);
                            }
                            boolean activityContext=false;
                            String notifyAuthFailure="NA";
                            StringBuilder signature=new StringBuilder(method.getName());
                            for(int i=0;i<parameterTypes.length;i++){
                                Class<?> parameterType=parameterTypes[i];
                                Object arg=chain.getArg(i);
                                signature.append('_').append(parameterType.getSimpleName());
                                if(Activity.class.isAssignableFrom(parameterType)&&arg!=null)
                                    activityContext=true;
                                if(parameterType==boolean.class||parameterType==Boolean.class)
                                    notifyAuthFailure=Boolean.TRUE.equals(arg)?"TRUE":"FALSE";
                            }
                            emit("ACCOUNT_AUTH_TOKEN_API",process,signature.toString());
                            emit("ACCOUNT_AUTH_TOKEN_REQUESTER",process,PACKAGE);
                            emit("ACCOUNT_AUTH_TOKEN_TYPE",process,accountType);
                            emit("ACCOUNT_AUTH_TOKEN_CALLER_PACKAGE",process,
                                accountAuthTokenCallerPackage());
                            emit("ACCOUNT_AUTH_TOKEN_CALLER",process,accountAuthTokenCaller());
                            emit("ACCOUNT_AUTH_TOKEN_FLAGS",process,
                                (activityContext?"ACTIVITY_PRESENT":"NO_ACTIVITY")
                                    +"_NOTIFY_"+notifyAuthFailure);
                        }
                        return chain.proceed();
                    });
                hooked++;
            }catch(Throwable ignored){}
        }
        accountAuthTokenWitnessHooked=true;
        emit("ACCOUNT_AUTH_TOKEN_HOOK",isPassportProcess()?"CLONE_PASSPORT":"CLONE_MAIN",
            hooked>0?"REGISTERED":"NO_METHOD");
    }

    private static String accountAuthTokenCallerPackage() {
        for(StackTraceElement frame:Thread.currentThread().getStackTrace()){
            String className=frame.getClassName();
            if(className.startsWith("com.yandex.")||className.startsWith("ru.yandex.")){
                int separator=className.lastIndexOf('.');
                return safeDiagnosticToken(separator>0?className.substring(0,separator):className);
            }
        }
        return "NO_YANDEX_PACKAGE";
    }

    private static String accountAuthTokenCaller() {
        for(StackTraceElement frame:Thread.currentThread().getStackTrace()){
            String className=frame.getClassName();
            if(className.startsWith("com.yandex.")||className.startsWith("ru.yandex.")){
                int separator=className.lastIndexOf('.');
                String simpleClass=separator>=0?className.substring(separator+1):className;
                return safeDiagnosticToken(frame.getMethodName()+"_"+simpleClass);
            }
        }
        return "NO_YANDEX_CALLER";
    }

    private static boolean isPassportProcess() {
        try { return PASSPORT_PROCESS.equals(Application.getProcessName()); }
        catch (Throwable ignored) { return false; }
    }

    /** Minimal clone-only auxiliary process observation; never modify Passport. */
    private synchronized void armPassport() {
        if (passportArmed || !isPassportProcess()) return;
        passportArmed = true;
        int count = 0;
        count += observeApplicationOnCreate() ? 1 : 0;
        // Attach runs before content providers and Passport UI; ensure the
        // clone-owned account bridge is armed before SDK initialization.
        count += hookApplicationAttach() ? 1 : 0;
        count += observeOwnActivityFinish("finish") ? 1 : 0;
        count += observeOwnActivityLaunch("startActivity",
            new Class<?>[]{Intent.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivity",
            new Class<?>[]{Intent.class,Bundle.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivityForResult",
            new Class<?>[]{Intent.class,int.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivityForResult",
            new Class<?>[]{Intent.class,int.class,Bundle.class}) ? 1 : 0;
        count += observePassportResultDelivery() ? 1 : 0;
        count += observe(Thread.class, "dispatchUncaughtException",
            new Class<?>[]{Throwable.class}, "UNCAUGHT") ? 1 : 0;
        count += observe(System.class, "exit",
            new Class<?>[]{int.class}, "SYSTEM_EXIT") ? 1 : 0;
        count += observe(Runtime.class, "exit",
            new Class<?>[]{int.class}, "RUNTIME_EXIT") ? 1 : 0;
        count += observe(android.os.Process.class, "killProcess",
            new Class<?>[]{int.class}, "PROCESS_KILL") ? 1 : 0;
        count += observeFatalDispatches();
        emit("PASSPORT_OBSERVER", "CLONE_PASSPORT", count > 0 ? "REGISTERED" : "NO_HOOK");
    }

    private synchronized void arm() {
        if (armed || !PACKAGE.equals(Application.getProcessName())) return;
        armed = true;
        int count = 0;
        count += observe(Thread.class, "dispatchUncaughtException",
            new Class<?>[] {Throwable.class}, "UNCAUGHT") ? 1 : 0;
        count += observe(System.class, "exit",
            new Class<?>[] {int.class}, "SYSTEM_EXIT") ? 1 : 0;
        count += observe(Runtime.class, "exit",
            new Class<?>[] {int.class}, "RUNTIME_EXIT") ? 1 : 0;
        count += observe(android.os.Process.class, "killProcess",
            new Class<?>[] {int.class}, "PROCESS_KILL") ? 1 : 0;
        count += hookApplicationAttach() ? 1 : 0;
        count += observeApplicationOnCreate() ? 1 : 0;
        count += observeOwnActivityFinish("finish") ? 1 : 0;
        count += observeOwnActivityFinish("finishAffinity") ? 1 : 0;
        count += observeOwnActivityFinish("finishAfterTransition") ? 1 : 0;
        count += observeOwnActivityFinish("finishAndRemoveTask") ? 1 : 0;
        count += observeOwnActivityLaunch("startActivity",
            new Class<?>[]{Intent.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivity",
            new Class<?>[]{Intent.class,Bundle.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivityForResult",
            new Class<?>[]{Intent.class,int.class}) ? 1 : 0;
        count += observeOwnActivityLaunch("startActivityForResult",
            new Class<?>[]{Intent.class,int.class,Bundle.class}) ? 1 : 0;
        count += observePassportResultDelivery() ? 1 : 0;
        count += observeEntryActivityResultDelivery() ? 1 : 0;
        count += observeLoginResultNewIntent() ? 1 : 0;
        count += observeHi2IllegalStateConstructor() ? 1 : 0;
        count += observeFatalDispatches();
        // Arms only tell us that a hook was registered, not that it ran.
        emit("ARMED", count > 0 ? "REGISTERED" : "NO_HOOK", "NONE");
    }

    /** Passport subprocess fatal-only observer. Never logs exception text,
     * source names, account details, URLs, tokens or raw stack. */
    private static String passportThrowableFamily(Throwable t) {
        if (t == null) return "NONE";
        if (t instanceof IllegalStateException) return "ILLEGAL_STATE";
        if (t instanceof SecurityException) return "SECURITY";
        if (t instanceof IllegalArgumentException) return "ILLEGAL_ARGUMENT";
        if (t instanceof NullPointerException) return "NULL_POINTER";
        if (t instanceof ClassNotFoundException) return "CLASS_NOT_FOUND";
        if (t instanceof NoClassDefFoundError) return "NO_CLASS_DEF";
        if (t instanceof LinkageError) return "LINKAGE";
        if (t instanceof java.io.IOException) return "IO";
        if (t instanceof RuntimeException) return "RUNTIME_OTHER";
        if (t instanceof Error) return "ERROR_OTHER";
        return "OTHER_THROWABLE";
    }

    private static String passportMessageHint(Throwable t) {
        if (t == null) return "NONE";
        try {
            String msg = t.getMessage();
            if (msg == null || msg.length() == 0) return "EMPTY";
            String s = msg.toLowerCase(java.util.Locale.ROOT);
            if (s.contains("signature") || s.contains("certificate") ||
                    s.contains("signing") || s.contains("fingerprint"))
                return "SIGNATURE";
            if (s.contains("not initialized") || s.contains("not initialised") ||
                    s.contains("not been initialized")) return "NOT_INITIALIZED";
            if (s.contains("already initialized") || s.contains("already initialised"))
                return "ALREADY_INITIALIZED";
            if (s.contains("main thread") || s.contains("ui thread"))
                return "THREAD_REQUIREMENT";
            if (s.contains("account") || s.contains("passport") ||
                    s.contains("authentication") || s.contains("authorization") ||
                    s.contains("login") || s.contains("credential") ||
                    s.contains("token")) return "PASSPORT_AUTH";
            if (s.contains("package") || s.contains("application id"))
                return "PACKAGE_ID";
            if (s.contains("activity") || s.contains("fragment") ||
                    s.contains("intent")) return "ACTIVITY_NAV";
            if (s.contains("provider") || s.contains("authority"))
                return "PROVIDER";
            if (s.contains("firebase")) return "FIREBASE";
            if (s.contains("resource") || s.contains("theme"))
                return "RESOURCES";
            if (s.contains("config") || s.contains("property"))
                return "CONFIG";
            if (s.contains("permission") || s.contains("denied"))
                return "PERMISSION";
            if (s.contains("service") || s.contains("bind"))
                return "SERVICE_BIND";
            if (s.contains("coroutine") || s.contains("dispatcher"))
                return "COROUTINE";
            if (s.contains("context")) return "CONTEXT";
            if (s.contains("not registered") || s.contains("unregistered"))
                return "UNREGISTERED";
            if (s.contains("not found") || s.contains("missing"))
                return "MISSING";
            if (s.contains("unsupported") || s.contains("not supported"))
                return "UNSUPPORTED";
            if (s.contains("expected")) return "EXPECTED";
            return "OTHER_MESSAGE";
        } catch (Throwable ignored) { return "MESSAGE_UNAVAILABLE"; }
    }

    private static String passportFrameFamily(String n) {
        if (n == null) return "UNKNOWN";
        if (n.startsWith("com.yandex.passport") ||
                n.startsWith("ru.yandex.passport")) return "PASSPORT";
        if (n.startsWith("ru.yandex.music")) return "MUSIC";
        if (n.startsWith("com.yandex.") || n.startsWith("ru.yandex."))
            return "YANDEX_OTHER";
        if (n.startsWith("android.") || n.startsWith("com.android."))
            return "ANDROID";
        if (n.startsWith("java.") || n.startsWith("javax.")) return "JAVA";
        if (n.startsWith("kotlin.") || n.startsWith("kotlinx."))
            return "KOTLIN";
        if (n.startsWith("io.github.libxposed") ||
                n.startsWith("org.lsposed")) return "HOOK_RUNTIME";
        return "OTHER";
    }

    // Privacy-safe source location grouping for a bounded unknown exception.
    // Called at most eight times in the MUSIC_APP branch, never from audio IO.
    private static String boundedMetricaUnknownSite() {
        try {
            StackTraceElement[] frames=Thread.currentThread().getStackTrace();
            for(int i=0;i<Math.min(32,frames.length);i++) {
                String name=frames[i].getClassName();
                if(name.startsWith("ru.yandex.music.")
                        || name.startsWith("com.yandex.music.")
                        || name.startsWith("io.appmetrica.")) {
                    return passportFrameFingerprint(frames[i]);
                }
            }
        } catch(Throwable ignored) { }
        return "VENDOR_FRAME_NOT_OBSERVED";
    }

    private static String passportFrameFingerprint(StackTraceElement frame) {
        if (frame == null) return "NO_FRAME";
        try {
            String symbol = frame.getClassName() + "#" + frame.getMethodName();
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(symbol.getBytes(StandardCharsets.UTF_8));
            char[] digits = "0123456789ABCDEF".toCharArray();
            char[] hex = new char[16];
            for (int i = 0; i < 8; i++) {
                int b = digest[i] & 255;
                hex[2 * i] = digits[b >>> 4];
                hex[2 * i + 1] = digits[b & 15];
            }
            return "SYM_" + new String(hex);
        } catch (Throwable ignored) { return "SYMBOL_UNAVAILABLE"; }
    }

    private void capturePassportUncaught(Throwable failure) {
        if (!isPassportProcess() || failure == null ||
                passportCrashCaptured.incrementAndGet() > 1) return;
        try {
            Throwable c = failure;
            for (int depth = 0; c != null && depth < 3; depth++) {
                emit("PASSPORT_FATAL_TYPE", "CAUSE_" + depth,
                    passportThrowableFamily(c));
                emit("PASSPORT_FATAL_HINT", "CAUSE_" + depth,
                    passportMessageHint(c));
                StackTraceElement[] stack = c.getStackTrace();
                if (stack != null) for (int i = 0; i < Math.min(10, stack.length); i++) {
                    StackTraceElement e = stack[i];
                    emit("PASSPORT_FATAL_FRAME",
                        "D" + depth + "_F" + i + "_" +
                            passportFrameFamily(e.getClassName()),
                        passportFrameFingerprint(e));
                }
                Throwable next = c.getCause();
                if (next == c) break;
                c = next;
            }
        } catch (Throwable ignored) { }
    }

    private boolean observe(Class<?> clazz, String name, Class<?>[] parameters,
                            String event) {
        try {
            Method method = clazz.getDeclaredMethod(name, parameters);
            method.setAccessible(true);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        String category = "NONE";
                        if ("UNCAUGHT".equals(event)) {
                            Object value = chain.getArg(0);
                            if (value instanceof SecurityException) category = "SECURITY";
                            else if (value instanceof IllegalStateException) category = "ILLEGAL_STATE";
                            else if (value instanceof LinkageError) category = "LINK";
                            else if (value instanceof Throwable) category = "OTHER_THROWABLE";
                            if (isPassportProcess() && value instanceof Throwable)
                                capturePassportUncaught((Throwable) value);
                        } else if ("PROCESS_KILL".equals(event)) {
                            Object value = chain.getArg(0);
                            if (value instanceof Integer) {
                                category = ((Integer) value).intValue()
                                        == android.os.Process.myPid()
                                        ? "KILL_TARGET_SELF" : "KILL_TARGET_OTHER";
                            } else {
                                category = "KILL_TARGET_UNKNOWN";
                            }
                        }
                        emit(event, callerGroup(), category);
                    } catch (Throwable ignored) { }
                    // Unmodified original method, args and throw semantics.
                    return chain.proceed();
                });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }



    /**
     * Observe the message CLASSIFICATION of a normal IllegalStateException
     * constructed inside the exact signed hi2.j coroutine. The constructor,
     * its arguments and exception behavior are not modified. Raw message
     * text (which might include secrets) is NEVER logged or stored.
     */
    private boolean observeHi2IllegalStateConstructor() {
        try {
            Constructor<IllegalStateException> ctor =
                IllegalStateException.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            hook(ctor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    // Exactly ONE original execution. Observers cannot cause a
                    // constructor to run twice if an instrumentation API fails.
                    String metrica = "NO_METRICA_FRAME";
                    String category = "EXC_UNKNOWN";
                    String detail = "DETAIL_UNKNOWN";
                    String sdkThrowSource = "SDK_NO_FRAME";
                    String sdkMessageHint = "HINT_NONE";
                    String sdkExecution = "EXEC_OTHER";
                    String sdkThreadLoader = "LOADER_UNKNOWN";
                    String pushClassGroup = "PUSH_NONE";
                    String pushMethodGroup = "PUSH_METHOD_NONE";
                    boolean exactHi2 = false;
                    try {
                        Object message = chain.getArg(0);
                        category = redactedErrorCategory(message);
                        detail = redactedMetricaDetail(message);
                        sdkMessageHint = sdkInitializationHint(message);
                        exactHi2 = callerIsExactHi2Coroutine();
                        metrica = callerMetricaFrameGroup();
                        sdkThrowSource = sdkThrowSourceCategory();
                        sdkExecution = sdkThrowExecutionCategory();
                        pushClassGroup = pushThrowableClassGroup();
                        pushMethodGroup = pushThrowableMethodGroup();
                        ClassLoader mainLoader = cloneAppClassLoader;
                        if (mainLoader != null) {
                            ClassLoader threadLoader = Thread.currentThread().getContextClassLoader();
                            sdkThreadLoader = threadLoader == null ? "LOADER_NULL"
                                : threadLoader == mainLoader ? "LOADER_MATCH" : "LOADER_DIFFERENT";
                        }
                    } catch (Throwable ignored) { }
                    Object result = chain.proceed();
                    try {
                        if (exactHi2)
                            emit("HI2_EXCEPTION", "STATIC_COROUTINE", category);
                        if (!"NO_METRICA_FRAME".equals(metrica)) {
                            Object constructed = chain.getThisObject();
                            if ("METRICA_SDK".equals(metrica) &&
                                    constructed instanceof Throwable) {
                                Throwable object = (Throwable) constructed;
                                metricaConstructed.put(object, Boolean.TRUE);
                                // Exact same-call constructor order versus the
                                // already-proven TRUE guard. Observe, never alter.
                                ExactPushFrame frame=scopedPushCall.get();
                                if (frame!=null && frame.constructed.size()<8)
                                    frame.constructed.put(object,
                                        frame.yes>0 ? "CTOR_AFTER_TRUE"
                                                   : "CTOR_BEFORE_TRUE");
                                metricaDetailByThrowable.put(object, detail);
                                sdkThrowSourceByObject.put(object, sdkThrowSource);
                                sdkMessageHintByObject.put(object, sdkMessageHint);
                                emit("METRICA_DETAIL", metrica, detail);
                                emit("METRICA_THROW_HINT", "METRICA_SDK", sdkMessageHint);
                                emit("METRICA_THROW_SITE", "METRICA_SDK", sdkThrowSource);
                                emit("METRICA_THROW_EXEC", "METRICA_SDK", sdkExecution);
                                emit("METRICA_THROW_LOADER", "METRICA_SDK", sdkThreadLoader);
                                emit("METRICA_PUSH_THROW_CLASS", "METRICA_SDK", pushClassGroup);
                                emit("METRICA_PUSH_THROW_METHOD", "METRICA_SDK", pushMethodGroup);
                            }
                            // Main-thread Yandex exception construction can be very
                            // frequent; writing every duplicate has trimmed away
                            // our diagnostic build/renderer events on real phones.
                            if (!"MUSIC_APP".equals(metrica) ||
                                    musicMetricaExceptions.incrementAndGet() <= 8) {
                                emit("METRICA_EXCEPTION", metrica, category);
                                // The class/method fingerprint has no raw stack,
                                // message, URL or account data; sample only the
                                // first eight MUSIC_APP unknown occurrences.
                                if("MUSIC_APP".equals(metrica)
                                        && "EXC_OTHER".equals(category))
                                    emit("METRICA_UNKNOWN_SITE","MUSIC_APP",
                                        boundedMetricaUnknownSite());
                            }
                        }
                    } catch (Throwable ignored) { }
                    return result;
                });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Native Android 13 has multiple uncaught-exception dispatch paths.
     * These hooks are independent, read-only witnesses. They never handle,
     * replace, suppress or change exceptions, system kills or user data.
     * Hook registration is an observation, not evidence of a callback.
     */
    private int observeFatalDispatches() {
        int count = 0;
        if (observeFatalMethod(Thread.class, "dispatchUncaughtException",
                new Class<?>[]{Throwable.class}, 0, "THREAD_DISPATCH"))
            count++;
        if (observeFatalMethod(ThreadGroup.class, "uncaughtException",
                new Class<?>[]{Thread.class, Throwable.class}, 1, "THREAD_GROUP"))
            count++;
        for (String handler : new String[]{
                "com.android.internal.os.RuntimeInit$KillApplicationHandler",
                "com.android.internal.os.RuntimeInit$LoggingHandler"}) {
            try {
                Class<?> cls = Class.forName(handler);
                String origin = handler.endsWith("KillApplicationHandler")
                    ? "RUNTIME_KILL_HANDLER" : "RUNTIME_LOG_HANDLER";
                if (observeFatalMethod(cls, "uncaughtException",
                        new Class<?>[]{Thread.class, Throwable.class}, 1, origin))
                    count++;
            } catch (Throwable ignored) {
                emit("FATAL_HOOK", "RUNTIME_LOOKUP", "NO_HOOK");
            }
        }
        return count;
    }

    private boolean observeFatalMethod(Class<?> cls, String methodName,
            Class<?>[] args, int throwableIndex, String origin) {
        try {
            Method m = cls.getDeclaredMethod(methodName, args);
            m.setAccessible(true);
            hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        Object arg = chain.getArg(throwableIndex);
                        if (arg instanceof Throwable) {
                            Throwable thrown=(Throwable) arg;
                            String category=throwableIdentityCategory(thrown);
                            emit("FATAL_DISPATCH", origin, category);
                            if ("DIRECT_METRICA".equals(category) ||
                                    "CAUSE_METRICA".equals(category))
                                emit("FATAL_DETAIL", origin,
                                    throwableDetailCategory(thrown));
                            if ("DIRECT_METRICA".equals(category)) {
                                String source = sdkThrowSourceByObject.get(thrown);
                                emit("FATAL_THROW_SITE", origin,
                                    source == null ? "SDK_NO_FRAME" : source);
                                String hint = sdkMessageHintByObject.get(thrown);
                                emit("FATAL_THROW_HINT", origin,
                                    hint == null ? "HINT_NONE" : hint);
                            }
                        } else emit("FATAL_DISPATCH", origin, "NON_THROWABLE");
                    } catch (Throwable ignored) { }
                    return chain.proceed();
                });
            emit("FATAL_HOOK", origin, "REGISTERED");
            return true;
        } catch (Throwable ignored) {
            emit("FATAL_HOOK", origin, "NO_HOOK");
            return false;
        }
    }

    private String throwableIdentityCategory(Throwable failure) {
        try {
            if (metricaConstructed.containsKey(failure))
                return "DIRECT_METRICA";
            Throwable step = failure.getCause();
            for (int i = 0; step != null && i < 8; i++) {
                if (metricaConstructed.containsKey(step))
                    return "CAUSE_METRICA";
                if (step == step.getCause())
                    break;
                step = step.getCause();
            }
        } catch (Throwable ignored) { }
        return "NOT_METRICA";
    }

    /**
     * Error detail can include credentials and identifiers: process it ONLY
     * into these hard-coded categories. Never emit the actual input text.
     */
    private static String redactedMetricaDetail(Object value) {
        if (!(value instanceof String)) return "DETAIL_UNKNOWN";
        String s=((String)value).toLowerCase(java.util.Locale.ROOT);
        if (s.contains("not initialized") || s.contains("not initialised") ||
                s.contains("isn't initialized") || s.contains("not activated") ||
                s.contains("not activate") || s.contains("not been activated") ||
                s.contains("not been initialized"))
            return "DETAIL_NOT_INITIALIZED";
        if (s.contains("already initialized") || s.contains("already activated") ||
                s.contains("already initialised"))
            return "DETAIL_ALREADY_ACTIVE";
        if (s.contains("api key") || s.contains("apikey") ||
                s.contains("api_key") || s.contains("invalid key"))
            return "DETAIL_API_KEY";
        if (s.contains("package") || s.contains("application id") ||
                s.contains("applicationid") || s.contains("context"))
            return "DETAIL_PACKAGE_CONTEXT";
        if (s.contains("service") || s.contains("provider") ||
                s.contains("component") || s.contains("manifest"))
            return "DETAIL_ANDROID_COMPONENT";
        if (s.contains("configuration") || s.contains("config"))
            return "DETAIL_CONFIG";
        if (s.contains("permission") || s.contains("denied"))
            return "DETAIL_PERMISSION";
        if (s.contains("crash") || s.contains("handler") || s.contains("report"))
            return "DETAIL_CRASH_HANDLER";
        return "DETAIL_OTHER";
    }

    private String throwableDetailCategory(Throwable thrown) {
        try {
            String direct=metricaDetailByThrowable.get(thrown);
            if (direct!=null) return direct;
            Throwable next=thrown.getCause();
            for (int i=0;next!=null&&i<8;i++) {
                String category=metricaDetailByThrowable.get(next);
                if (category!=null) return category;
                if (next==next.getCause()) break;
                next=next.getCause();
            }
        } catch (Throwable ignored) { }
        return "DETAIL_UNOBSERVED";
    }

    // The first SDK frame closest to an IllegalStateException constructor.
    // Never transmit raw class/method names or an actual stack trace.
    private static String sdkThrowSourceCategory() {
        try {
            for (StackTraceElement frame:Thread.currentThread().getStackTrace()) {
                String cls=frame.getClassName();
                if (cls.equals("com.yandex.metrica.YandexMetrica"))
                    return "SDK_LEGACY_PUBLIC";
                if (cls.startsWith("com.yandex.metrica.impl."))
                    return "SDK_LEGACY_IMPL";
                if (cls.startsWith("com.yandex.metrica.coreutils."))
                    return "SDK_COMMON_UTILS";
                if (cls.startsWith("com.yandex.metrica.coreapi."))
                    return "SDK_COMMON_API";
                if (cls.startsWith("com.yandex.metrica.identifiers."))
                    return "SDK_IDENTIFIERS";
                if (cls.startsWith("com.yandex.metrica.push."))
                    return "SDK_PUSH";
                if (cls.startsWith("com.yandex.metrica.network."))
                    return "SDK_NETWORK";
                if (cls.startsWith("com.yandex.metrica.plugins."))
                    return "SDK_PLUGINS";
                if (cls.startsWith("com.yandex.metrica.billing."))
                    return "SDK_BILLING";
                if (cls.startsWith("com.yandex.metrica.analytics."))
                    return "SDK_ANALYTICS";
                if (cls.startsWith("com.yandex.metrica.internal."))
                    return "SDK_COMMON_INTERNAL";
                if (cls.startsWith("com.yandex.metrica.utils.")
                    || cls.startsWith("com.yandex.metrica.util."))
                    return "SDK_UTILS";
                if (cls.startsWith("com.yandex.metrica."))
                    return "SDK_LEGACY_OTHER";
                if (!cls.startsWith("io.appmetrica.analytics.")) continue;
                if (cls.startsWith("io.appmetrica.analytics.impl.crash.")) return "SDK_CRASH";
                if (cls.startsWith("io.appmetrica.analytics.impl.service.")) return "SDK_SERVICE";
                if (cls.startsWith("io.appmetrica.analytics.impl.startup.")) return "SDK_STARTUP";
                if (cls.startsWith("io.appmetrica.analytics.impl.proxy.")) return "SDK_PROXY";
                if (cls.startsWith("io.appmetrica.analytics.impl.reporter.")) return "SDK_REPORTER";
                if (cls.startsWith("io.appmetrica.analytics.impl.")) return "SDK_INTERNAL";
                return "SDK_PUBLIC";
            }
        } catch (Throwable ignored) { }
        return "SDK_NO_FRAME";
    }

    // The exception message is never persisted, only one fixed category.
    private static String sdkInitializationHint(Object value) {
        if (!(value instanceof String)) return "HINT_NONE";
        String s=((String)value).toLowerCase(java.util.Locale.ROOT);
        if (s.contains("yandexmetrica")) return "HINT_LEGACY_API";
        if (s.contains("appmetrica")) return "HINT_MODERN_API";
        if (s.contains("metrica")) return "HINT_METRICA_GENERAL";
        return "HINT_NONE";
    }


    // Classify only the nearest push frame. No class/method name is logged.
    private static String pushThrowableClassGroup() {
        try {
            for (StackTraceElement f : Thread.currentThread().getStackTrace()) {
                String name=f.getClassName();
                if (!name.startsWith("com.yandex.metrica.push.")) continue;
                if (name.startsWith("com.yandex.metrica.push.impl.")) return "PUSH_IMPL";
                if (name.startsWith("com.yandex.metrica.push.common.")) return "PUSH_COMMON";
                if (name.startsWith("com.yandex.metrica.push.service.")) return "PUSH_SERVICE";
                if (name.startsWith("com.yandex.metrica.push.firebase.")) return "PUSH_FIREBASE";
                if (name.startsWith("com.yandex.metrica.push.core.")) return "PUSH_CORE";
                return "PUSH_OTHER";
            }
        } catch (Throwable ignored) { }
        return "PUSH_NONE";
    }

    private static String pushThrowableMethodGroup() {
        try {
            for (StackTraceElement f : Thread.currentThread().getStackTrace()) {
                if (!f.getClassName().startsWith("com.yandex.metrica.push."))
                    continue;
                String name=f.getMethodName();
                if ("init".equals(name)) return "PUSH_METHOD_INIT";
                if ("activate".equals(name)) return "PUSH_METHOD_ACTIVATE";
                if ("a".equals(name)) return "PUSH_METHOD_OBFUSCATED_A";
                if ("l".equals(name)) return "PUSH_METHOD_OBFUSCATED_L";
                return "PUSH_METHOD_OTHER";
            }
        } catch (Throwable ignored) { }
        return "PUSH_METHOD_NONE";
    }

    private static String sdkThrowExecutionCategory() {
        try {
            boolean coroutine=false, executor=false, handler=false;
            for (StackTraceElement frame:Thread.currentThread().getStackTrace()) {
                String cls=frame.getClassName();
                if (cls.startsWith("kotlinx.coroutines.")) coroutine=true;
                if (cls.startsWith("java.util.concurrent.")) executor=true;
                if (cls.startsWith("android.os.Handler")
                    || cls.startsWith("android.os.Looper")) handler=true;
            }
            return coroutine ? "EXEC_COROUTINE" : executor ? "EXEC_EXECUTOR"
                : handler ? "EXEC_HANDLER" : "EXEC_OTHER";
        } catch (Throwable ignored) { return "EXEC_OTHER"; }
    }

    /** Only fixed framework labels, no vendor class, method, thread or text. */
    private static String callerMetricaFrameGroup() {
        try {
            boolean sdk = false;
            boolean app = false;
            for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
                String name = frame.getClassName();
                if (name.startsWith("com.yandex.metrica.")
                        || name.startsWith("io.appmetrica.analytics."))
                    sdk = true;
                if (name.startsWith("ru.yandex.music."))
                    app = true;
            }
            return sdk ? "METRICA_SDK" : app ? "MUSIC_APP" : "NO_METRICA_FRAME";
        } catch (Throwable ignored) {
            return "NO_METRICA_FRAME";
        }
    }

    private static boolean callerIsExactHi2Coroutine() {
        try {
            for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
                if ("hi2".equals(frame.getClassName())
                        && "j".equals(frame.getMethodName()))
                    return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private static String packageIdentityCategory(String value) {
        if (PACKAGE.equals(value)) return "CLONE";
        if ("ru.yandex.music".equals(value)) return "ORIGINAL";
        if (value == null || value.isEmpty()) return "MISSING";
        return "OTHER";
    }

    private static String redactedErrorCategory(Object value) {
        if (!(value instanceof String)) return "EXC_UNKNOWN";
        String s = ((String) value).toLowerCase(java.util.Locale.ROOT);
        // Fixed small lexical enum, not a transcript or hash of secrets.
        boolean signing = s.contains("signature") || s.contains("certificate")
            || s.contains("signing") || s.contains("sha256");
        boolean identity = s.contains("passport") || s.contains("auth")
            || s.contains("account") || s.contains("credential")
            || s.contains("login") || s.contains("token");
        if (signing && identity) return "EXC_SIGN_AND_AUTH";
        if (signing) return "EXC_SIGNATURE";
        if (identity) return "EXC_AUTH";
        if (s.contains("permission") || s.contains("denied") || s.contains("grant"))
            return "EXC_PERMISSION";
        if (s.contains("locale") || s.contains("language"))
            return "EXC_LOCALE";
        if (s.contains("process") || s.contains("package")
                || s.contains("component") || s.contains("restart"))
            return "EXC_LIFECYCLE";
        if (s.contains("appmetrica") || s.contains("metrica")
                || s.contains("sdk") || s.contains("activate"))
            return "EXC_SDK_INIT";
        if (s.contains("invalid") || s.contains("unsupported")
                || s.contains("configuration") || s.contains("api key"))
            return "EXC_CONFIG";
        if (s.contains("coroutine") || s.contains("dispatcher")
                || s.contains("concurrent"))
            return "EXC_ASYNC";
        return "EXC_OTHER";
    }

    // Observe SDK activation on our own clone ONLY. No config/API keys are
    // logged, SDK results/exception behavior are never changed.
    private boolean metricaActivationHookReady;
    private boolean modulesActivationObserverReady;
    private boolean pushActivationObserverReady;
    private final java.util.concurrent.atomic.AtomicInteger modulesObservationCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger pushActivationCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private boolean metricaStateProbeReady;
    private boolean metricaPublicProbeReady;
    private final java.util.Set<Class<?>> reporterClasses =
        Collections.synchronizedSet(Collections.newSetFromMap(
            new WeakHashMap<Class<?>, Boolean>()));
    private final java.util.concurrent.atomic.AtomicInteger reporterHitCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger stateHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger publicHits =
        new java.util.concurrent.atomic.AtomicInteger();
    private volatile boolean appOnCreateEntered;
    private volatile boolean appOnCreateReturned;

    private synchronized void installMetricaActivationWitness(ClassLoader appLoader) {
        if (metricaActivationHookReady || appLoader == null) return;
        int registered=0;
        for (String className : new String[]{
                "com.yandex.metrica.YandexMetrica",
                "io.appmetrica.analytics.AppMetrica"}) {
            final String family=className.startsWith("com.yandex.")
                ? "METRICA_LEGACY" : "METRICA_MODERN";
            try {
                Class<?> sdk=Class.forName(className, false, appLoader);
                emit("SDK_CLASS",family,"CLASS_PRESENT");
                final ClassLoader sdkLoader=sdk.getClassLoader();
                int activationSignatures=0;
                for (Method method : sdk.getDeclaredMethods()) {
                    if (!"activate".equals(method.getName()) ||
                            !java.lang.reflect.Modifier.isStatic(method.getModifiers()))
                        continue;
                    Class<?>[] parameters=method.getParameterTypes();
                    if (parameters.length<1 ||
                            !Context.class.isAssignableFrom(parameters[0]))
                        continue;
                    activationSignatures++;
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            String contextType="MISSING";
                            try {
                                Object context=chain.getArg(0);
                                if (context instanceof Context)
                                    contextType=packageIdentityCategory(
                                        ((Context) context).getPackageName());
                                emit("METRICA_CONTEXT",family,contextType);
                                String loaderState="MISSING";
                                Object ctx=chain.getArg(0);
                                if (ctx instanceof Context)
                                    loaderState=((Context)ctx).getClassLoader()==sdkLoader
                                        ? "LOADER_MATCH" : "LOADER_DIFFERENT";
                                emit("METRICA_LOADER",family,loaderState);
                                emit("METRICA_PHASE",family,
                                    !appOnCreateEntered ? "BEFORE_ONCREATE"
                                    : appOnCreateReturned ? "AFTER_ONCREATE"
                                    : "DURING_ONCREATE");
                                emit("METRICA_ACTIVATE",family,"ENTER");
                            } catch (Throwable ignored) { }
                            try {
                                Object result=chain.proceed();
                                emit("METRICA_ACTIVATE", family, "RETURN");
                                return result;
                            } catch (Throwable problem) {
                                emit("METRICA_ACTIVATE", family, "THROW");
                                throw problem;
                            }
                        });
                    registered++;
                }
                emit("SDK_ACTIVATE_SIGNATURE",family,
                    activationSignatures>0 ? "ACTIVATE_PRESENT" : "ACTIVATE_ABSENT");
            } catch (Throwable ignored) {
                emit("SDK_CLASS",family,"CLASS_MISSING");
            }
        }
        metricaActivationHookReady=registered>0;
        emit("ACTIVATION_HOOK","METRICA_SDK",
            registered>0 ? "REGISTERED":"NO_HOOK");
    }



    // Read-only observation of exactly the predicate used by AppMetrica Push
    // before throwing "isn't initialized"; does NOT call the predicate itself.
    private synchronized void installModulesActivationObserver(ClassLoader loader) {
        if (modulesActivationObserverReady || loader==null) return;
        int registered=0;
        for (String clsName : new String[]{
                "io.appmetrica.analytics.ModulesFacade",
                "com.yandex.metrica.ModulesFacade"}) {
            final String family=clsName.startsWith("io.")
                ? "METRICA_MODERN" : "METRICA_LEGACY";
            try {
                Class<?> cls=Class.forName(clsName,false,loader);
                Method method=cls.getDeclaredMethod("isActivatedForApp");
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            Object result=chain.proceed();
                            if (modulesObservationCount.incrementAndGet()<=48)
                                emit("MODULES_IS_ACTIVATED",family,
                                    Boolean.TRUE.equals(result) ? "TRUE":"FALSE");
                            return result;
                        } catch (Throwable fail) {
                            if (modulesObservationCount.incrementAndGet()<=48)
                                emit("MODULES_IS_ACTIVATED",family,"THROW");
                            throw fail;
                        }
                    });
                registered++;
                emit("MODULES_HOOK",family,"REGISTERED");
            } catch (Throwable ignored) {
                emit("MODULES_HOOK",family,"NO_HOOK");
            }
        }
        modulesActivationObserverReady=registered>0;
    }

    // Only observe actual public Push.activate calls if vendor class names
    // have survived minification. No fake/reordered initialization is added.

    // Read-only observation of the actual legacy Push.init, not just activate.
    // Original arguments, return values, and exception semantics are untouched.
    private final java.util.concurrent.atomic.AtomicInteger pushInitCount =
        new java.util.concurrent.atomic.AtomicInteger();
    private synchronized void installPushActivationObserver(ClassLoader loader) {
        if (pushActivationObserverReady || loader==null) return;
        int registered=0;
        for (String clsName : new String[]{
                "io.appmetrica.analytics.push.AppMetricaPush",
                "com.yandex.metrica.push.YandexMetricaPush",
                "com.yandex.metrica.push.AppMetricaPush"}) {
            final String family=clsName.startsWith("io.")
                ? "PUSH_MODERN" : "PUSH_LEGACY";
            int initRegistered=0, activationRegistered=0;
            try {
                Class<?> cls=Class.forName(clsName,false,loader);
                for (Method method:cls.getDeclaredMethods()) {
                    boolean init="init".equals(method.getName());
                    boolean activate="activate".equals(method.getName());
                    if ((!init && !activate) ||
                        !java.lang.reflect.Modifier.isStatic(method.getModifiers()))
                        continue;
                    final String event=init ? "PUSH_INIT":"PUSH_ACTIVATE";
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            int hit=(init ? pushInitCount : pushActivationCount)
                                .incrementAndGet();
                            if (hit<=32)emit(event,family,"ENTER");
                            try {
                                Object result=chain.proceed();
                                if (hit<=32)emit(event,family,"RETURN");
                                return result;
                            } catch (Throwable fail) {
                                if (hit<=32)emit(event,family,"THROW");
                                throw fail;
                            }
                        });
                    registered++;
                    if (init) initRegistered++; else activationRegistered++;
                }
                emit("PUSH_INIT_HOOK",family,
                    initRegistered>0 ? "REGISTERED":"NO_HOOK");
                emit("PUSH_ACTIVATE_HOOK",family,
                    activationRegistered>0 ? "REGISTERED":"NO_HOOK");
            } catch (Throwable ignored) {
                emit("PUSH_INIT_HOOK",family,"NO_HOOK");
                emit("PUSH_ACTIVATE_HOOK",family,"NO_HOOK");
            }
        }
        pushActivationObserverReady=registered>0;
    }


    // Ephemeral-only read-only hooks. PrivatePushTargets.java is generated
    // inside CI from the exact verified publisher XAPK and NEVER committed,
    // logged, uploaded or shipped. This module builds without that class.
    private synchronized void installPrivatePushBoolWitness(ClassLoader loader) {
        if (privatePushBoolWitnessReady || loader == null) return;
        int registered=0;
        try {
            Class<?> targets=Class.forName(
                "pro.celikom.a1exitwitness.PrivatePushTargets",false,
                ExitCallsiteWitness.class.getClassLoader());
            Method get=targets.getDeclaredMethod("getTargets");
            Object result=get.invoke(null);
            if (!(result instanceof String[][])) {
                emit("PUSH_HELPER_HOOK","PUSH_HELPER","NO_HOOK");
                return;
            }
            String[][] pairs=(String[][])result;
            java.util.Set<Method> unique=new java.util.HashSet<>();
            for (int i=0; i<pairs.length && i<24; i++) {
                String[] pair=pairs[i];
                if (pair==null || pair.length!=2 || pair[0]==null ||
                        pair[1]==null) continue;
                try {
                    Class<?> cls=Class.forName(pair[0],false,loader);
                    for (Method m:cls.getDeclaredMethods()) {
                        if (!pair[1].equals(m.getName()) ||
                                m.getReturnType()!=boolean.class ||
                                !unique.add(m)) continue;
                        m.setAccessible(true);
                        hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept(chain -> {
                                int hit=privatePushBoolHits.incrementAndGet();
                                if (hit<=24)
                                    emit("PUSH_HELPER_BOOL","PUSH_HELPER","ENTER");
                                try {
                                    Object value=chain.proceed();
                                    if (hit<=24)
                                        emit("PUSH_HELPER_BOOL","PUSH_HELPER",
                                            Boolean.TRUE.equals(value)
                                                ? "TRUE":"FALSE");
                                    return value;
                                } catch (Throwable failure) {
                                    if (hit<=24)
                                        emit("PUSH_HELPER_BOOL","PUSH_HELPER","THROW");
                                    throw failure;
                                }
                            });
                        registered++;
                    }
                } catch (Throwable ignored) {
                    // One unavailable class does not disable other exact targets.
                }
            }
        } catch (Throwable ignored) {
            // Public source intentionally does not include private Java targets.
        }
        privatePushBoolWitnessReady=registered>0;
        emit("PUSH_HELPER_HOOK","PUSH_HELPER",
            registered>0 ? "REGISTERED":"NO_HOOK");
    }


    // Exact privately generated callsites. Lab-only, forwards every result/throw.
    private synchronized void installPrivatePushSiteWitness(ClassLoader loader) {
        if (privatePushSitesReady || loader == null) return;
        int guardCount=0, fatalCount=0, nearCount=0;
        try {
            Class<?> targets=Class.forName("pro.celikom.a1exitwitness.PrivatePushTargets",
                false,ExitCallsiteWitness.class.getClassLoader());
            for (String accessor:new String[]{"getGuardTargets","getFatalTargets","getNearFatalGuardTargets"}) {
                final boolean fatal="getFatalTargets".equals(accessor);
                final boolean near="getNearFatalGuardTargets".equals(accessor);
                Object returned=targets.getDeclaredMethod(accessor).invoke(null);
                if (!(returned instanceof String[][])) continue;
                java.util.Set<Method> unique=new java.util.HashSet<>();
                String[][] pairs=(String[][])returned;
                for (int i=0;i<pairs.length && i<16;i++) {
                    String[] pair=pairs[i];
                    if (pair==null || pair.length!=2 || pair[0]==null
                        || pair[1]==null) continue;
                    try {
                        Class<?> cls=Class.forName(pair[0],false,loader);
                        for (Method method:cls.getDeclaredMethods()) {
                            if (!pair[1].equals(method.getName())
                                || !unique.add(method)) continue;
                            if (!fatal && !near && (method.getReturnType()!=boolean.class
                                    || method.getParameterTypes().length!=1
                                    || method.getParameterTypes()[0]!=String.class))
                                continue;
                            if (near && method.getReturnType()!=boolean.class)
                                continue;
                            method.setAccessible(true);
                            hook(method).setExceptionMode(
                                XposedInterface.ExceptionMode.PROTECTIVE)
                                .intercept(chain -> {
                                    int hit=privatePushSiteHits.incrementAndGet();
                                    String event=fatal ? "PUSH_FATAL_CALL"
                                        : near ? "PUSH_NEAR_GUARD_VALUE" : "PUSH_GUARD_VALUE";
                                    String source=fatal ? "PUSH_FATAL"
                                        : near ? "PUSH_NEAR_GUARD" : "PUSH_GUARD";
                                    if (hit<=72) {
                                        emit(event,source,"ENTER");
                                        if (!fatal && !near) {
                                            String state="OTHER_INPUT";
                                            try {
                                                Object input=chain.getArg(0);
                                                state=input==null ? "NULL"
                                                    : input instanceof String
                                                    ? (((String)input).isEmpty()
                                                        ? "EMPTY":"NONEMPTY")
                                                    : "OTHER_INPUT";
                                            } catch (Throwable ignored) { }
                                            emit("PUSH_GUARD_INPUT","PUSH_GUARD",state);
                                        }
                                    }
                                    try {
                                        Object value=chain.proceed();
                                        if (near) {
                                            ExactPushFrame frame=scopedPushCall.get();
                                            if (frame!=null) {
                                                if (Boolean.TRUE.equals(value)) frame.yes++;
                                                else if (Boolean.FALSE.equals(value)) frame.no++;
                                                else frame.other++;
                                            }
                                        }
                                        if (hit<=72) emit(event,source,
                                            fatal ? "RETURN"
                                            : Boolean.TRUE.equals(value) ? "TRUE"
                                            : Boolean.FALSE.equals(value) ? "FALSE"
                                            : "NON_BOOLEAN");
                                        return value;
                                    } catch (Throwable failure) {
                                        if (near) {
                                            ExactPushFrame frame=scopedPushCall.get();
                                            if (frame!=null) frame.failed++;
                                        }
                                        if (hit<=72) emit(event,source,
                                            fatal && "DIRECT_METRICA".equals(
                                                throwableIdentityCategory(failure))
                                                ? "DIRECT_METRICA":"OTHER_THROW");
                                        throw failure;
                                    }
                                });
                            if (fatal) fatalCount++;
                            else if (near) nearCount++;
                            else guardCount++;
                        }
                    } catch (Throwable ignored) { }
                }
            }
        } catch (Throwable ignored) { }
        privatePushSitesReady=guardCount>0 || fatalCount>0 || nearCount>0;
        emit("PUSH_GUARD_HOOK","PUSH_GUARD",guardCount>0?"REGISTERED":"NO_HOOK");
        emit("PUSH_FATAL_HOOK","PUSH_FATAL",fatalCount>0?"REGISTERED":"NO_HOOK");
        emit("PUSH_NEAR_GUARD_HOOK","PUSH_NEAR_GUARD",
            nearCount>0?"REGISTERED":"NO_HOOK");
    }


    // Two exact private DEX-derived Boolean targets (or fewer/more up to 8).
    // Only generated in disposable CI. No method names/argument values logged.
    private static String privateMethodParameterSignature(Method method) {
        StringBuilder key=new StringBuilder();
        Class<?>[] parameters=method.getParameterTypes();
        for (int i=0;i<parameters.length;i++) {
            if (i>0) key.append(',');
            key.append(parameters[i].getName());
        }
        return key.toString();
    }

    private synchronized void installAllFatalGuardWitness(ClassLoader loader) {
        if (allFatalGuardsReady || loader==null) return;
        int registered=0;
        try {
            Class<?> source=Class.forName(
                "pro.celikom.a1exitwitness.PrivatePushTargets",
                false, ExitCallsiteWitness.class.getClassLoader());
            Object targets=source.getDeclaredMethod(
                "getAllFatalGuardExactTargets").invoke(null);
            if (targets instanceof String[][]) {
                String[][] methods=(String[][])targets;
                for (int i=0;i<methods.length && i<8;i++) {
                    String[] row=methods[i];
                    if (row==null || row.length!=3 || row[0]==null
                        || row[1]==null || row[2]==null) continue;
                    final String caseLabel="CASE_"+i;
                    try {
                        Class<?> type=Class.forName(row[0],false,loader);
                        for (Method method:type.getDeclaredMethods()) {
                            if (!method.getName().equals(row[1])
                                || method.getReturnType()!=boolean.class
                                || !privateMethodParameterSignature(method).equals(row[2]))
                                continue;
                            method.setAccessible(true);
                            hook(method).setExceptionMode(
                                XposedInterface.ExceptionMode.PROTECTIVE)
                                .intercept(chain -> {
                                    int hit=allFatalGuardHitCount.incrementAndGet();
                                    if (hit<=64)
                                        emit("PUSH_ALL_FATAL_GUARD_VALUE",caseLabel,"ENTER");
                                    try {
                                        Object result=chain.proceed();
                                        if (hit<=64)
                                            emit("PUSH_ALL_FATAL_GUARD_VALUE",caseLabel,
                                                Boolean.TRUE.equals(result) ? "TRUE":"FALSE");
                                        return result;
                                    } catch (Throwable failure) {
                                        if (hit<=64)
                                            emit("PUSH_ALL_FATAL_GUARD_VALUE",caseLabel,"THROW");
                                        throw failure;
                                    }
                                });
                            registered++;
                        }
                    } catch (Throwable ignored) { }
                }
            }
        } catch (Throwable ignored) { }
        allFatalGuardsReady=registered>0;
        emit("PUSH_ALL_FATAL_GUARD_HOOK","PUSH_GUARD",
            registered>0 ? "REGISTERED":"NO_HOOK");
    }

    // Targeted read-only test: is the exact failing Push.a argument/receiver
    // missing a direct object reference? No field names, values or classes logged.
    private static String directReferenceReadiness(Object object) {
        if (object==null) return "OBJECT_NULL";
        int checked=0;
        try {
            for (Class<?> cls=object.getClass(),depthClass=cls; depthClass!=null
                    && depthClass!=Object.class && checked<=16;
                 depthClass=depthClass.getSuperclass()) {
                for (Field field:depthClass.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            || field.isSynthetic() || field.getType().isPrimitive())
                        continue;
                    if (++checked>16) return "OBJECT_TOO_MANY_FIELDS";
                    field.setAccessible(true);
                    if (field.get(object)==null) return "OBJECT_NULL_DEPENDENCY";
                }
            }
            return checked==0 ? "OBJECT_NO_REFERENCE_FIELDS" : "OBJECT_ALL_REFERENCES_SET";
        } catch (Throwable ignored) { return "OBJECT_FIELDS_UNREADABLE"; }
    }

    private static String exactReceiverFieldState(Object receiver, String[] ref) {
        if (receiver==null) return "FIELD_UNREADABLE";
        try {
            Class<?> owner=Class.forName(ref[0],false,receiver.getClass().getClassLoader());
            Field field=owner.getDeclaredField(ref[1]);
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || field.getType().isPrimitive()) return "FIELD_UNREADABLE";
            field.setAccessible(true);
            return field.get(receiver)==null ? "FIELD_NULL":"FIELD_SET";
        } catch (Throwable ignored) { return "FIELD_UNREADABLE"; }
    }

    private synchronized void installExactFatalObjectWitness(ClassLoader loader) {
        if (exactFatalObjectReady || loader==null) return;
        int registered=0;
        try {
            Class<?> source=Class.forName("pro.celikom.a1exitwitness.PrivatePushTargets",
                false,ExitCallsiteWitness.class.getClassLoader());
            Object target=source.getDeclaredMethod("getFatalExactObjectTargets").invoke(null);
            Object fieldRefs=source.getDeclaredMethod("getFatalReceiverFieldTargets").invoke(null);
            final String[][] directFields=fieldRefs instanceof String[][]
                ? (String[][])fieldRefs:new String[0][];
            if (target instanceof String[][]) {
                for (String[] row:(String[][])target) {
                    if (row==null || row.length!=3) continue;
                    try {
                        Class<?> cls=Class.forName(row[0],false,loader);
                        for (Method method:cls.getDeclaredMethods()) {
                            if (!method.getName().equals(row[1])
                                    || method.getParameterTypes().length!=1
                                    || !privateMethodParameterSignature(method).equals(row[2]))
                                continue;
                            method.setAccessible(true);
                            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                                .intercept(chain -> {
                                    int hit=exactFatalObjectHits.incrementAndGet();
                                    if (hit<=8) {
                                        Object arg=chain.getArg(0);
                                        emit("PUSH_FATAL_OBJECT","ARG_ENTER",
                                             directReferenceReadiness(arg));
                                        emit("PUSH_FATAL_OBJECT","RECEIVER_ENTER",
                                             directReferenceReadiness(chain.getThisObject()));
                                        emit("PUSH_FATAL_OBJECT_LOADER","PUSH_ARG",
                                            arg==null ? "LOADER_UNKNOWN"
                                            : arg.getClass().getClassLoader()==cloneAppClassLoader
                                            ? "LOADER_MATCH":"LOADER_DIFFERENT");
                                        for (int i=0;i<directFields.length && i<8;i++)
                                            emit("PUSH_FATAL_READ_FIELD_ENTER","CASE_"+i,
                                                exactReceiverFieldState(chain.getThisObject(),
                                                    directFields[i]));
                                    }
                                    ExactPushFrame previous=scopedPushCall.get();
                                    ExactPushFrame frame=new ExactPushFrame();
                                    scopedPushCall.set(frame);
                                    try {
                                        Object result=chain.proceed();
                                        if (hit<=8) {
                                            emit("PUSH_FATAL_GUARD_RETURN","PUSH_ARG",
                                                 frameCategory(frame));
                                            emit("PUSH_FATAL_OBJECT_OUTCOME","PUSH_ARG","RETURN");
                                        }
                                        return result;
                                    } catch (Throwable failure) {
                                        if (hit<=8) {
                                            emit("PUSH_FATAL_GUARD_THROW","PUSH_ARG",
                                                 frameCategory(frame));
                                            emit("PUSH_FATAL_PROVIDER_LINK","PUSH_ARG",
                                                 frame.providerThrewAfterTrue
                                                     ? "SAME_CALL_PROVIDER_THROW"
                                                     : "NO_PROVIDER_THROW_OBSERVED");
                                            String constructorOrder=frame.constructed.get(failure);
                                            emit("PUSH_FATAL_CONSTRUCTOR_ORDER","PUSH_ARG",
                                                 constructorOrder!=null ? constructorOrder
                                                 : frame.constructed.isEmpty()
                                                 ? "CTOR_NOT_IN_SCOPE"
                                                 : "CTOR_OTHER_IDENTITY");
                                            emit("PUSH_FATAL_OBJECT","ARG_THROW",
                                                 directReferenceReadiness(chain.getArg(0)));
                                            emit("PUSH_FATAL_OBJECT","RECEIVER_THROW",
                                                 directReferenceReadiness(chain.getThisObject()));
                                            for (int i=0;i<directFields.length && i<8;i++)
                                                emit("PUSH_FATAL_READ_FIELD_THROW","CASE_"+i,
                                                    exactReceiverFieldState(chain.getThisObject(),
                                                        directFields[i]));
                                            emit("PUSH_FATAL_OBJECT_OUTCOME","PUSH_ARG",
                                                 "DIRECT_METRICA".equals(
                                                     throwableIdentityCategory(failure))
                                                     ? "DIRECT_METRICA":"OTHER_THROW");
                                        }
                                        throw failure;
                                    } finally {
                                        if (previous==null) scopedPushCall.remove();
                                        else scopedPushCall.set(previous);
                                    }
                                });
                            registered++;
                        }
                    } catch (Throwable ignored) { }
                }
            }
        } catch (Throwable ignored) { }
        exactFatalObjectReady=registered>0;
        emit("PUSH_FATAL_OBJECT_HOOK","PUSH_ARG",
             registered>0 ? "REGISTERED":"NO_HOOK");
    }

    // SDK internal markers might be renamed by R8; NO_HOOK is inconclusive.
    // Read-only hooks: only fixed enums, no internal object/config inspection.
    private synchronized void installMetricaStateProbe(ClassLoader loader) {
        if (metricaStateProbeReady || loader==null) return;
        int registered=0;
        try {
            Class<?> cls=Class.forName(
                "io.appmetrica.analytics.impl.AppMetricaFacade", false, loader);
            for (Method method : cls.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(method.getModifiers()) ||
                    method.getParameterTypes().length!=0) continue;
                final String label;
                switch (method.getName()) {
                    case "markActivated": label="STATE_MARK_ACTIVATED"; break;
                    case "markFullyInitialized": label="STATE_MARK_FULL"; break;
                    case "killInstance": label="STATE_KILL"; break;
                    case "isActivated": label="STATE_CHECK_ACTIVATED"; break;
                    case "isFullyInitialized": label="STATE_CHECK_FULL"; break;
                    case "isInitializedForApp": label="STATE_CHECK_APP"; break;
                    default: continue;
                }
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        if (stateHits.incrementAndGet()<=55)
                            emit("METRICA_STATE",label,"ENTER");
                        try {
                            Object result=chain.proceed();
                            if (stateHits.get()<=55)
                                emit("METRICA_STATE",label,
                                    result instanceof Boolean
                                        ? (Boolean.TRUE.equals(result)?"TRUE":"FALSE")
                                        : "RETURN");
                            return result;
                        } catch (Throwable failure) {
                            if (stateHits.get()<=55)
                                emit("METRICA_STATE",label,"THROW");
                            throw failure;
                        }
                    });
                registered++;
            }
        } catch (Throwable ignored) { }
        metricaStateProbeReady=registered>0;
        emit("METRICA_STATE_HOOK","METRICA_SDK",
            registered>0 ? "REGISTERED" : "NO_HOOK");
    }

    // Identify the public SDK call producing the failed initialization
    // without inspecting any method argument, return value or exception.
    private synchronized void installMetricaPublicProbe(ClassLoader loader) {
        if (metricaPublicProbeReady || loader==null) return;
        int registered=0;
        try {
            Class<?> cls=Class.forName("io.appmetrica.analytics.AppMetrica", false, loader);
            for (Method method : cls.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                final String label;
                switch (method.getName()) {
                    case "getReporter": label="API_GET_REPORTER"; break;
                    case "activateReporter": label="API_ACTIVATE_REPORTER"; break;
                    case "reportEvent": label="API_REPORT_EVENT"; break;
                    case "reportError": label="API_REPORT_ERROR"; break;
                    case "reportUnhandledException": label="API_REPORT_FATAL"; break;
                    case "enableActivityAutoTracking": label="API_ACTIVITY_TRACK"; break;
                    case "getDeviceId": label="API_DEVICE_ID"; break;
                    default: continue;
                }
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        if (publicHits.incrementAndGet()<=55)
                            emit("METRICA_API",label,"ENTER");
                        try {
                            Object result=chain.proceed();
                            // Only observe actual returned SDK reporter objects.
                            if ("API_GET_REPORTER".equals(label)) {
                                try { installReturnedReporterWitness(result); }
                                catch (Throwable ignored) { }
                            }
                            if (publicHits.get()<=55)
                                emit("METRICA_API",label,"RETURN");
                            return result;
                        } catch (Throwable failure) {
                            if (publicHits.get()<=55)
                                emit("METRICA_API",label,"THROW");
                            throw failure;
                        }
                    });
                registered++;
            }
        } catch (Throwable ignored) { }
        metricaPublicProbeReady=registered>0;
        emit("METRICA_API_HOOK","METRICA_SDK",
            registered>0 ? "REGISTERED" : "NO_HOOK");
    }


    // Reporter interface returns successfully, but the later Kotlin coroutine
    // may fail inside its implementation. Observe ONLY fixed method families
    // of the concrete returned reporter, without calling it or reading args.
    private void installReturnedReporterWitness(Object reporter) {
        if (reporter==null) return;
        Class<?> type=reporter.getClass();
        synchronized (reporterClasses) {
            if (!reporterClasses.add(type) || reporterClasses.size()>12) return;
        }
        int registered=0;
        for (Class<?> scan=type;scan!=null && scan!=Object.class;
                scan=scan.getSuperclass()) {
            for (Method method : scan.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isAbstract(method.getModifiers()) ||
                    java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                final String kind;
                switch (method.getName()) {
                    case "reportEvent": kind="REPORTER_EVENT"; break;
                    case "reportError": kind="REPORTER_ERROR"; break;
                    case "reportUnhandledException": kind="REPORTER_FATAL"; break;
                    case "resumeSession":
                    case "pauseSession": kind="REPORTER_SESSION"; break;
                    case "reportRevenue":
                    case "reportECommerce": kind="REPORTER_REVENUE"; break;
                    case "setDataSendingEnabled": kind="REPORTER_DATA"; break;
                    default: continue;
                }
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            if (reporterHitCount.incrementAndGet()<=32)
                                emit("REPORTER_CALL",kind,"ENTER");
                            try {
                                Object result=chain.proceed();
                                if (reporterHitCount.get()<=32)
                                    emit("REPORTER_CALL",kind,"RETURN");
                                return result;
                            } catch (Throwable failure) {
                                if (reporterHitCount.get()<=32)
                                    emit("REPORTER_CALL",kind,"THROW");
                                throw failure;
                            }
                        });
                    registered++;
                } catch (Throwable ignored) { }
            }
        }
        emit("REPORTER_HOOK","METRICA_SDK",
            registered>0 ? "REGISTERED" : "NO_HOOK");
    }

    // Android callback observation ONLY. Calls original implementation once.
    private boolean observeApplicationOnCreate() {
        try {
            Method method=android.app.Instrumentation.class.getDeclaredMethod(
                "callApplicationOnCreate", Application.class);
            method.setAccessible(true);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        Object candidate = chain.getArg(0);
                        if (candidate instanceof Application) {
                            if (isPassportProcess())
                                preparePassportDiagnostics((Application) candidate);
                            else {
                                // A1-479: restore an explicitly authorized mode
                                // before publisher Application.onCreate(), not at
                                // the much later Activity.onResume() boundary.
                                bootstrapOwnerModeBeforeApplication((Application) candidate);
                                prepareOwnerDiagnostics((Application) candidate);
                            }
                            emit("APP_INSTALL_WINDOW", "CLONE",
                                cloneInstallAge((Application) candidate));
                        }
                    } catch (Throwable ignored) { }
                    // Diagnostics Context now exists in this process. Make
                    // hook-registration status observable and retry if
                    // package initialization happened before process naming.
                    try { installCloneAccountTypeBridge(); }
                    catch (Throwable ignored) { }
                    appOnCreateEntered=true;
                    emit("APP_LIFECYCLE","APPLICATION","ENTER");
                    try {
                        Object result=chain.proceed();
                        appOnCreateReturned=true;
                        emit("APP_LIFECYCLE","APPLICATION","RETURN");
                        return result;
                    } catch (Throwable failure) {
                        emit("APP_LIFECYCLE","APPLICATION","THROW");
                        throw failure;
                    }
                });
            return true;
        } catch (Throwable ignored) {
            emit("APP_LIFECYCLE","APPLICATION","NO_HOOK");
            return false;
        }
    }

    private boolean prefixHookInstalled;


    // Read-only provider metadata and actual SDK URI access. Never query any
    // provider ourselves, inspect cursor data, print authorities, or alter args.
    private static String privateProviderOwner(ProviderInfo provider) {
        if (provider == null) return "ABSENT";
        return PACKAGE.equals(provider.packageName) ? "CLONE_OWNER"
            : "ru.yandex.music".equals(provider.packageName) ? "STOCK_OWNER"
            : "OTHER_OWNER";
    }

    private static String privateAuthorityFamily(Uri uri) {
        if (uri == null) return "UNKNOWN_AUTH";
        String name;
        try { name=uri.getAuthority(); }
        catch (Throwable ignored) { return "UNKNOWN_AUTH"; }
        if (STOCK_AUTHORITY.equals(name)) return "STOCK_AUTH";
        if (CLONE_AUTHORITY.equals(name)) return "CLONE_AUTH";
        return "OTHER_AUTH";
    }

    private static boolean privateMetricaSdkCaller() {
        try {
            for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
                String name=frame.getClassName();
                if (name.startsWith("io.appmetrica.analytics.")
                        || name.startsWith("com.yandex.metrica."))
                    return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private void observeProviderRegistration(Context context) {
        try {
            ProviderInfo stock=context.getPackageManager()
                .resolveContentProvider(STOCK_AUTHORITY,0);
            emit("METRICA_PROVIDER_RESOLVE","STOCK_AUTH",
                privateProviderOwner(stock));
        } catch (Throwable ignored) {
            emit("METRICA_PROVIDER_RESOLVE","STOCK_AUTH","PROBE_ERROR");
        }
        try {
            ProviderInfo clone=context.getPackageManager()
                .resolveContentProvider(CLONE_AUTHORITY,0);
            emit("METRICA_PROVIDER_RESOLVE","CLONE_AUTH",
                privateProviderOwner(clone));
        } catch (Throwable ignored) {
            emit("METRICA_PROVIDER_RESOLVE","CLONE_AUTH","PROBE_ERROR");
        }
    }

    private synchronized void installPrivateMetricaProviderQueryWitness() {
        if (metricaProviderQueryHookReady) return;
        int registered=0;
        try {
            for (Method method : ContentResolver.class.getDeclaredMethods()) {
                if (!"query".equals(method.getName())) continue;
                Class<?>[] params=method.getParameterTypes();
                if (params.length<1 || params[0]!=Uri.class) continue;
                method.setAccessible(true);
                hook(method).setExceptionMode(
                    XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean sdk=privateMetricaSdkCaller();
                        int hit=sdk ? metricaProviderQueryHits.incrementAndGet() : 1000;
                        String family="UNKNOWN_AUTH";
                        if (sdk && hit<=32) {
                            try {
                                Object arg=chain.getArg(0);
                                if (arg instanceof Uri)
                                    family=privateAuthorityFamily((Uri)arg);
                            } catch (Throwable ignored) { }
                            emit("METRICA_PROVIDER_QUERY",family,"ENTER");
                        }
                        try {
                            Object result=chain.proceed();
                            if (sdk && hit<=32)
                                emit("METRICA_PROVIDER_QUERY",family,
                                    result == null ? "NULL_RESULT":"NONNULL_RESULT");
                            return result;
                        } catch (Throwable error) {
                            if (sdk && hit<=32)
                                emit("METRICA_PROVIDER_QUERY",family,"THROW");
                            throw error;
                        }
                    });
                registered++;
            }
        } catch (Throwable ignored) { }
        metricaProviderQueryHookReady=registered>0;
        emit("METRICA_PROVIDER_QUERY_HOOK","METRICA_SDK",
            registered>0 ? "REGISTERED":"NO_HOOK");
    }


    // Observe only target package identity on SDK service operations in
    // the disposable clone MAIN. Intent extras, actions and component
    // names, device/account data, and exceptions are never logged.
    private static String privateServiceIntentFamily(Intent intent) {
        if (intent==null) return "UNKNOWN_TARGET";
        try {
            ComponentName target=intent.getComponent();
            String destination=target!=null ? target.getPackageName()
                : intent.getPackage();
            if (destination==null || destination.isEmpty())
                return "IMPLICIT_TARGET";
            if (PACKAGE.equals(destination)) return "CLONE_TARGET";
            if ("ru.yandex.music".equals(destination)) return "STOCK_TARGET";
        } catch (Throwable ignored) { return "UNKNOWN_TARGET"; }
        return "OTHER_TARGET";
    }

    private synchronized void installPrivateMetricaServiceWitness() {
        if (metricaServiceHookReady) return;
        int installed=0;
        try {
            Class<?> impl=Class.forName("android.app.ContextImpl");
            for (Method method:impl.getDeclaredMethods()) {
                String name=method.getName();
                if (!"startService".equals(name)
                        && !"startForegroundService".equals(name)
                        && !"bindService".equals(name)
                        && !"bindServiceCommon".equals(name))
                    continue;
                Class<?>[] params=method.getParameterTypes();
                if (params.length==0 || params[0]!=Intent.class) continue;
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean sdk=privateMetricaSdkCaller();
                        int hit=sdk ? metricaServiceHitCount.incrementAndGet() : 1000;
                        String family="UNKNOWN_TARGET";
                        if (sdk && hit<=48) {
                            try {
                                Object arg=chain.getArg(0);
                                if (arg instanceof Intent)
                                    family=privateServiceIntentFamily((Intent)arg);
                            } catch (Throwable ignored) { }
                            emit("METRICA_SERVICE_CALL",family,"ENTER");
                        }
                        try {
                            Object value=chain.proceed();
                            if (sdk && hit<=48)
                                emit("METRICA_SERVICE_CALL",family,
                                    value==null ? "NULL_RESULT"
                                    : Boolean.FALSE.equals(value)
                                        ? "FALSE_RESULT":"SUCCESS_RESULT");
                            return value;
                        } catch (Throwable failure) {
                            if (sdk && hit<=48)
                                emit("METRICA_SERVICE_CALL",family,"THROW");
                            throw failure;
                        }
                    });
                installed++;
            }
        } catch (Throwable ignored) { }
        metricaServiceHookReady=installed>0;
        emit("METRICA_SERVICE_HOOK","METRICA_SDK",
            installed>0 ? "REGISTERED":"NO_HOOK");
    }

    /**
     * Single exactly resolved Firebase provider implementation call on the TRUE-normal,
     * catch-covered Push.a route.
     * Read-only source-grounded probe: original method runs exactly once.
     * No app/SDK values, config, exceptions, args or results ever changed.
     */
    // Read an existing Throwable message inside the observed exact provider
    // catch; emit only fixed categories. Never log keys, identifiers or text.
    private static String exactProviderFailureReason(Throwable failure) {
        try {
            String message=failure.getMessage();
            if (message==null) return "PROVIDER_MESSAGE_ABSENT";
            String s=message.toLowerCase(java.util.Locale.ROOT);
            if (s.contains("ymp_firebase_default_app_id") ||
                    s.contains("ymp_gcm_default_sender_id"))
                return "PROVIDER_DEFAULT_META_PAIR";
            if (s.contains("ymp_firebase_app_id") ||
                    s.contains("ymp_gcm_sender_id"))
                return "PROVIDER_CUSTOM_META_PAIR";
            if (s.contains("google_app_id") ||
                    s.contains("gcm_defaultsenderid"))
                return "PROVIDER_GOOGLE_RESOURCE_PAIR";
            if (s.contains("expected two identifiers"))
                return "PROVIDER_IDENTIFIERS_GENERIC";
            if (s.contains("push sdk") && s.contains("not activated correctly"))
                return "PROVIDER_NO_VALID_CONTROLLER";
            if (s.contains("firebase") &&
                    (s.contains("missing") || s.contains("invalid") ||
                     s.contains("not initialized") || s.contains("not configured")))
                return "PROVIDER_FIREBASE_OTHER";
            return "PROVIDER_REASON_OTHER";
        } catch (Throwable ignored) {
            return "PROVIDER_REASON_UNKNOWN";
        }
    }

    // The already failing provider is observed in a disposable clone only.
    // Presence categories are finite, no Firebase identifiers/values exported.
    private static boolean exactIdentifierPresent(Context context,Object raw) {
        try {
            if (raw instanceof String)
                return !((String)raw).trim().isEmpty();
            if (raw instanceof Integer) {
                int id=((Integer)raw).intValue();
                if (id<=0) return false;
                String resolved=context.getResources().getString(id);
                return resolved!=null && !resolved.trim().isEmpty();
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private static String exactPairCategory(boolean app,boolean sender) {
        if (app && sender) return "PAIR_BOTH";
        if (app) return "PAIR_APP_ONLY";
        if (sender) return "PAIR_SENDER_ONLY";
        return "PAIR_NONE";
    }


    // LSPatch v1.2 creates a second LoadedApk from the cached intact origin.
    // Read ONLY the existing Application.attach ContextImpl.mPackageInfo.mResDir;
    // compare it privately against the installed outer own APK and the
    // existing LSPatch private cache. Never emit paths or resource values.

    // CI-only own-loader resource experiment. The original LSPatch inner
    // sourceDir, original code, nested signed origin and all SDK return values
    // remain untouched. Select the own outer signed resource APK only before
    // the target LoadedApk constructs its first Resources object.
    private synchronized void installOwnedResourceRouteTrial() {
        if (ownRouteHooked || !BuildConfig.OWN_RESOURCE_ROUTE_TRIAL) return;
        try {
            Class<?> loadedClass=Class.forName("android.app.LoadedApk");
            Method getResources=loadedClass.getDeclaredMethod("getResources");
            getResources.setAccessible(true);
            hook(getResources).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object receiver=chain.getThisObject();
                    if (receiver==null) return chain.proceed();
                    try {
                        Field appInfoField=loadedClass.getDeclaredField("mApplicationInfo");
                        appInfoField.setAccessible(true);
                        Object rawInfo=appInfoField.get(receiver);
                        if (!(rawInfo instanceof android.content.pm.ApplicationInfo))
                            return chain.proceed();
                        android.content.pm.ApplicationInfo runtime=
                            (android.content.pm.ApplicationInfo)rawInfo;
                        if (!PACKAGE.equals(runtime.packageName)
                                || runtime.uid!=android.os.Process.myUid())
                            return chain.proceed();
                        String category="GUARD_REJECTED";
                        try {
                            Field resField=loadedClass.getDeclaredField("mResDir");
                            Field codeField=loadedClass.getDeclaredField("mAppDir");
                            Field cachedField=loadedClass.getDeclaredField("mResources");
                            resField.setAccessible(true);
                            codeField.setAccessible(true);
                            cachedField.setAccessible(true);
                            Object resDir=resField.get(receiver);
                            Object codeDir=codeField.get(receiver);
                            if (cachedField.get(receiver)!=null) {
                                category="LATE_ALREADY_CACHED";
                            } else if (resDir instanceof String
                                    && codeDir instanceof String
                                    && runtime.sourceDir!=null
                                    && runtime.dataDir!=null
                                    && resDir.equals(runtime.sourceDir)
                                    && codeDir.equals(runtime.sourceDir)
                                    && new java.io.File(runtime.sourceDir)
                                        .getCanonicalFile().toPath()
                                        .startsWith(new java.io.File(runtime.dataDir,
                                            "cache/lspatch/origin").getCanonicalFile().toPath())) {
                                Class<?> threadClass=Class.forName("android.app.ActivityThread");
                                Method current=threadClass.getDeclaredMethod("currentActivityThread");
                                current.setAccessible(true);
                                Object activityThread=current.invoke(null);
                                Method systemContext=threadClass.getDeclaredMethod("getSystemContext");
                                systemContext.setAccessible(true);
                                Object system=systemContext.invoke(activityThread);
                                if (system instanceof Context) {
                                    android.content.pm.ApplicationInfo installed=
                                        ((Context)system).getPackageManager()
                                        .getApplicationInfo(PACKAGE,0);
                                    if (installed!=null
                                            && PACKAGE.equals(installed.packageName)
                                            && installed.uid==runtime.uid
                                            && installed.sourceDir!=null
                                            && !installed.sourceDir.equals(runtime.sourceDir)
                                            && new java.io.File(installed.sourceDir).isFile()
                                            && installed.sourceDir.endsWith(".apk")) {
                                        // Preserve mAppDir and all code/classloader paths.
                                        resField.set(receiver,installed.sourceDir);
                                        category="APPLIED";
                                    }
                                }
                            }
                        } catch (Throwable ignored) { }
                        if (ownRouteEvents.incrementAndGet()<=8)
                            emit("OWN_RES_ROUTE","CLONE",category);
                    } catch (Throwable ignored) { }
                    // Always call the unmodified framework implementation.
                    return chain.proceed();
                });
            ownRouteHooked=true;
            emit("OWN_RES_ROUTE","CLONE","HOOKED");
        } catch (Throwable ignored) {
            emit("OWN_RES_ROUTE","CLONE","HOOK_UNAVAILABLE");
        }
    }

    private void observeActualLoadedApkResourceOrigin() {
        String category="UNKNOWN_PATH";
        try {
            Context c=exactCloneRuntimeContext;
            if (c!=null && PACKAGE.equals(c.getPackageName())) {
                android.content.pm.ApplicationInfo runtime=c.getApplicationInfo();
                android.content.pm.ApplicationInfo installed=
                    c.getPackageManager().getApplicationInfo(PACKAGE,0);
                Class<?> type=c.getClass();
                Field loadedField=null;
                while (type!=null && loadedField==null) {
                    try { loadedField=type.getDeclaredField("mPackageInfo"); }
                    catch (NoSuchFieldException ignored) { type=type.getSuperclass(); }
                }
                if (loadedField!=null && installed!=null && runtime!=null) {
                    loadedField.setAccessible(true);
                    Object loaded=loadedField.get(c);
                    if (loaded!=null) {
                        Field resField=loaded.getClass().getDeclaredField("mResDir");
                        resField.setAccessible(true);
                        Object value=resField.get(loaded);
                        if (value instanceof String && !((String)value).isEmpty()) {
                            String dir=(String)value;
                            // Independent PackageManager points to the owned outer
                            // installation. A runtime INNER_CACHE verdict also
                            // requires an exact match to the app's active code
                            // source and a location inside this clone's own cache.
                            if (installed.sourceDir!=null
                                    && dir.equals(installed.sourceDir)) {
                                category="OUTER_OWN";
                            } else if (runtime.sourceDir!=null
                                    && runtime.dataDir!=null
                                    && dir.equals(runtime.sourceDir)
                                    && !dir.equals(installed.sourceDir)
                                    && new java.io.File(dir).getCanonicalFile().toPath()
                                        .startsWith(new java.io.File(runtime.dataDir,
                                            "cache/lspatch/origin").getCanonicalFile().toPath())) {
                                category="INNER_CACHE";
                            } else {
                                category="OTHER_PATH";
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
        emit("LOADEDAPK_RESDIR","CLONE",category);
    }

    private void observeExactProviderFirebasePresence() {
        observeActualLoadedApkResourceOrigin();
        Context c=exactCloneRuntimeContext;
        if (c==null) {
            emit("PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_DEFAULT","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_RESOURCE","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_CLONE_ID","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_STOCK_ID","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_STOCK_VALUE","PUSH_PROVIDER","PAIR_UNKNOWN");
            return;
        }
        try {
            android.content.pm.ApplicationInfo info=c.getPackageManager()
                .getApplicationInfo(c.getPackageName(),
                    android.content.pm.PackageManager.GET_META_DATA);
            android.os.Bundle m=info==null ? null : info.metaData;
            emit("PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER",
                exactPairCategory(
                    m!=null && exactIdentifierPresent(c,m.get("ymp_firebase_app_id")),
                    m!=null && exactIdentifierPresent(c,m.get("ymp_gcm_sender_id"))));
            emit("PUSH_PROVIDER_CONFIG_DEFAULT","PUSH_PROVIDER",
                exactPairCategory(
                    m!=null && exactIdentifierPresent(c,m.get("ymp_firebase_default_app_id")),
                    m!=null && exactIdentifierPresent(c,m.get("ymp_gcm_default_sender_id"))));
        } catch (Throwable ignored) {
            emit("PUSH_PROVIDER_CONFIG_CUSTOM","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_DEFAULT","PUSH_PROVIDER","PAIR_UNKNOWN");
        }
        try {
            android.content.res.Resources res=c.getResources();
            String pkg=c.getPackageName();
            int app=res.getIdentifier("google_app_id","string",pkg);
            int sender=res.getIdentifier("gcm_defaultSenderId","string",pkg);
            emit("PUSH_PROVIDER_CONFIG_CLONE_ID","PUSH_PROVIDER",exactPairCategory(app>0,sender>0));
            int stockApp=res.getIdentifier("google_app_id","string","ru.yandex.music");
            int stockSender=res.getIdentifier("gcm_defaultSenderId","string","ru.yandex.music");
            emit("PUSH_PROVIDER_CONFIG_STOCK_ID","PUSH_PROVIDER",exactPairCategory(stockApp>0,stockSender>0));
            emit("PUSH_PROVIDER_CONFIG_STOCK_VALUE","PUSH_PROVIDER",
                exactPairCategory(
                    stockApp>0 && exactIdentifierPresent(c,Integer.valueOf(stockApp)),
                    stockSender>0 && exactIdentifierPresent(c,Integer.valueOf(stockSender))));
            emit("PUSH_PROVIDER_CONFIG_RESOURCE","PUSH_PROVIDER",
                exactPairCategory(
                    app>0 && exactIdentifierPresent(c,Integer.valueOf(app)),
                    sender>0 && exactIdentifierPresent(c,Integer.valueOf(sender))));
        } catch (Throwable ignored) {
            emit("PUSH_PROVIDER_CONFIG_RESOURCE","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_CLONE_ID","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_STOCK_ID","PUSH_PROVIDER","PAIR_UNKNOWN");
            emit("PUSH_PROVIDER_CONFIG_STOCK_VALUE","PUSH_PROVIDER","PAIR_UNKNOWN");
        }
    }

    private synchronized void installExactPostTruePushProvider(ClassLoader loader) {
        if (exactPushProviderReady || loader == null) return;
        try {
            Class<?> privateClass=Class.forName(
                "pro.celikom.a1exitwitness.PrivatePostTrueProviderTarget",false,
                ExitCallsiteWitness.class.getClassLoader());
            Object privateRow=privateClass.getDeclaredMethod("exact").invoke(null);
            if (!(privateRow instanceof String[])) {
                emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","NO_HOOK");
                return;
            }
            String[] target=(String[])privateRow;
            if (target.length!=2 ||
                !"getPushServiceController".equals(target[1])) {
                emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","NO_HOOK");
                return;
            }
            Class<?> provider=Class.forName(target[0],false,loader);
            Method exact=null;
            for (Method m:provider.getDeclaredMethods()) {
                if (!"getPushServiceController".equals(m.getName()) ||
                        m.getParameterCount()!=0) continue;
                if (exact!=null) {
                    emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","NO_HOOK");
                    return; // cannot pick a fuzzy overload
                }
                exact=m;
            }
            if (exact==null) {
                emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","NO_HOOK");
                return;
            }
            exact.setAccessible(true);
            hook(exact).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    int hit=exactPushProviderHits.incrementAndGet();
                    if (hit<=12) {
                        ExactPushFrame f=scopedPushCall.get();
                        emit("PUSH_PROVIDER_PHASE","PUSH_PROVIDER",
                            f==null ? "OUTSIDE_FATAL_CALL" :
                              f.yes>0 ? "AFTER_TRUE" : "BEFORE_TRUE");
                        emit("PUSH_PROVIDER_CALL","PUSH_PROVIDER","ENTER");
                    }
                    try {
                        Object result=chain.proceed();
                        if (hit<=12) {
                            emit("PUSH_PROVIDER_CALL","PUSH_PROVIDER","RETURN");
                            // Read-only: verify the *successful* provider's
                            // resource namespace. Previously only failures
                            // emitted lookup/path categories.
                            observeExactProviderFirebasePresence();
                        }
                        return result;
                    } catch (Throwable failure) {
                        ExactPushFrame frame=scopedPushCall.get();
                        if (frame!=null && frame.yes>0)
                            frame.providerThrewAfterTrue=true;
                        if (hit<=12) {
                            emit("PUSH_PROVIDER_CALL","PUSH_PROVIDER","THROW");
                            emit("PUSH_PROVIDER_ERROR","PUSH_PROVIDER",
                                failure instanceof IllegalStateException ?
                                    "ILLEGAL_STATE" :
                                failure instanceof SecurityException ?
                                    "SECURITY" : "OTHER_THROWABLE");
                            emit("PUSH_PROVIDER_REASON","PUSH_PROVIDER",
                                 exactProviderFailureReason(failure));
                            if (failure instanceof IllegalStateException)
                                observeExactProviderFirebasePresence();
                        }
                        throw failure;
                    }
                });
            exactPushProviderReady=true;
            emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","REGISTERED");
        } catch (Throwable ignored) {
            emit("PUSH_PROVIDER_HOOK","PUSH_PROVIDER","NO_HOOK");
        }
    }

    private static boolean isPinned2025Host(Context context) {
        if (context == null || !PACKAGE.equals(context.getPackageName())) return false;
        try {
            android.content.pm.PackageInfo info = context.getPackageManager().getPackageInfo(PACKAGE, 0);
            return info != null && FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(
                info.getLongVersionCode());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean hookApplicationAttach() {
        try {
            Method attach = Application.class.getDeclaredMethod("attach", Context.class);
            attach.setAccessible(true);
            hook(attach).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    // Install the publisher Retrofit proxy witness BEFORE attachBaseContext.
                    // The app may create/cache FileInfoApi proxies inside attachBaseContext.
                    try {
                        if (PACKAGE.equals(Application.getProcessName())) {
                            Object earlyContext = chain.getArg(0);
                            if (earlyContext instanceof Context) {
                                ClassLoader earlyLoader =
                                    ((Context) earlyContext).getClassLoader();
                                if (earlyLoader != null) {
                                    cloneAppClassLoader = earlyLoader;
                                    installPublisherTrackIdProxyWitness(earlyLoader);
                                    if (isPinned2025Host((Context) earlyContext)) {
                                        fckResponsePinnedHost = true;
                                        installFckFileInfoResponseWitnessFromApi(earlyLoader);
                                    }
                                }
                            }
                        }
                    } catch (Throwable ignored) { }
                    // The app may create Account objects in attachBaseContext.
                    // Install our scoped type mapping before that code runs.
                    try { installCloneAccountTypeBridge(); }
                    catch (Throwable ignored) { }
                    Object result = chain.proceed();
                    try { installCloneAccountTypeBridge(); }
                    catch (Throwable ignored) { }
                    try {
                        if (PACKAGE.equals(Application.getProcessName())) {
                            Object context = chain.getArg(0);
                            if (context instanceof Context) {
                                Context caller = (Context) context;
                                String rawInfo = caller.getApplicationInfo() == null
                                    ? null : caller.getApplicationInfo().packageName;
                                emit("APP_CONTEXT",
                                     packageIdentityCategory(caller.getPackageName()),
                                     "APPINFO_" + packageIdentityCategory(rawInfo));
                                ClassLoader loader = caller.getClassLoader();
                                cloneAppClassLoader = loader;
                                exactCloneRuntimeContext = caller;
                                observeProviderRegistration(caller);
                                if (isPinned2025Host(caller)) {
                                    // Explicit proof that the old #120 host, not #170,
                                    // armed its 2025 read-only observer route.
                                    emit("DIAGNOSTIC_HOST", "Y2025_PINNED", "ARMED");
                                    fckResponsePinnedHost = true;
                                    installFckFileInfoResponseWitnessFromApi(loader);
                                    installPrivateMetricaProviderQueryWitness();
                                    installPrivateMetricaServiceWitness();
                                    installExactPrefixWitness(loader);
                                    installExactRunModeWitness(loader);
                                    installMetricaActivationWitness(loader);
                                    installModulesActivationObserver(loader);
                                    installPushActivationObserver(loader);
                                    installPrivatePushBoolWitness(loader);
                                    installPrivatePushSiteWitness(loader);
                                    installAllFatalGuardWitness(loader);
                                    installExactFatalObjectWitness(loader);
                                    installExactPostTruePushProvider(loader);
                                    installPrivateMediaDataReadWitness(loader);
                                    installExactNativeSourceDtoWitness(loader);
                                    installExactNativeExoSourceWitness(loader);
                                    installPlatformAudioOutputWitness();
                                    installExact2025NativeRendererReadWitness(caller,loader);
                                    installMetricaStateProbe(loader);
                                    installMetricaPublicProbe(loader);
                                } else {
                                    emit("AUDIO_NATIVE_2025_WITNESS","PINNED_2025","NOT_APPLICABLE");
                                }
                            }
                        }
                    } catch (Throwable ignored) { }
                    return result;
                });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }



    /**
     * Exact 2025.10.4 native engine route (owner's NAV17 origin ONLY):
     * mQ8.catch(k,xh6,RFa,LLL2) -> b.package(Sr4[],R29,J,J,Sl6$b)
     * -> inherited b.attached-stream -> b.g(iA9,RF2,int) -> LR29.throw.
     *
     * No arguments/results/clock/audio are changed. Fail open on observation
     * exceptions, not on user authentication, rights, or vendor playback.
     * Never install against published original ru.yandex.music.
     */
    private synchronized void installExact2025NativeRendererReadWitness(
            Context caller, ClassLoader loader) {
        if (caller==null || loader==null
                || !PACKAGE.equals(Application.getProcessName())
                || !PACKAGE.equals(caller.getPackageName())) return;
        if (rendererAttachScopeHooked && rendererStreamSetHooked
                && rendererSampleReadHooked && rendererDetachHooked
                && rendererSecondaryCallerHooked && rendererEngineHolderScopeHooked
                && rendererComparatorHooked
                && nav29TrackPlayerScopeHooked && nav29NativeSourceSetterHooked
                && nav29PeriodFieldsReady && a1OriginalPeriodPrepareHookAttempted
                && nav30PeriodAdapterHooked
                && nav30PeriodFactoryHooked
                && nav31HolderSelectHooked) return;
        try {
            android.content.pm.PackageInfo info=caller.getPackageManager()
                .getPackageInfo(PACKAGE,0);
            if (info==null || !FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(
                    info.getLongVersionCode())) {
                emit("AUDIO_NATIVE_RENDERER_HOOK","PINNED_2025","WRONG_VERSION");
                return;
            }
        } catch (Throwable ignored) {
            emit("AUDIO_NATIVE_RENDERER_HOOK","PINNED_2025","NO_VERSION");
            return;
        }
        Class<?> nativeRenderer, holder, rendererBase, stream;
        Class<?> flags, runtimePayload, formats, selector, queueItem;
        Class<?> sampleFormat, buffer;
        try {
            nativeRenderer=Class.forName("androidx.media3.exoplayer.k",false,loader);
            rendererBase=Class.forName("androidx.media3.exoplayer.b",false,loader);
            holder=Class.forName("xh6",false,loader);
            stream=Class.forName("R29",false,loader);
            flags=Class.forName("RFa",false,loader);
            runtimePayload=Class.forName("LL2",false,loader);
            formats=Class.forName("[LSr4;",false,loader);
            queueItem=Class.forName("Sl6$b",false,loader);
            sampleFormat=Class.forName("iA9",false,loader);
            buffer=Class.forName("RF2",false,loader);
            selector=Class.forName("mQ8",false,loader);
            if (!nativeRenderer.isInterface() || !stream.isInterface()
                    || !nativeRenderer.isAssignableFrom(rendererBase)
) {
                emit("AUDIO_NATIVE_RENDERER_HOOK","PINNED_2025","TYPE_MISMATCH");
                return;
            }
        } catch (Throwable ignored) {
            emit("AUDIO_NATIVE_RENDERER_HOOK","PINNED_2025","NO_CLASSES");
            return;
        }
        if (!rendererAttachScopeHooked) {
            try {
                Method scope=selector.getDeclaredMethod("catch",
                    nativeRenderer,holder,flags,runtimePayload);
                if (scope.getReturnType()!=int.class) throw new NoSuchMethodException();
                scope.setAccessible(true);
                hook(scope).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeRendererStreamEvidence.Scope frame=null;
                        try {
                            frame=NATIVE_RENDERER_EVIDENCE.enter(
                                chain.getArg(0),chain.getArg(1));
                        } catch (Throwable ignored) { }
                        try { return chain.proceed(); }
                        finally {
                            try {
                                if (frame!=null) NATIVE_RENDERER_EVIDENCE.exit(frame);
                            } catch (Throwable ignored) { }
                        }
                    });
                rendererAttachScopeHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("QUEUE_SCOPE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","QUEUE_SCOPE","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("QUEUE_SCOPE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","QUEUE_SCOPE","NO_HOOK");
            }
        }
        if (!rendererEngineHolderScopeHooked) {
            // Exact publisher-signed 2025 engine e.catch(Lxh6;IZJ)V:
            // two native k.super caller instructions at PC 131/144.
            // Bind the holder only when its own typed [LR29 array contains
            // the SAME stream object used in subsequent b.super -> b.package.
            try {
                Class<?> engine=Class.forName("androidx.media3.exoplayer.e",false,loader);
                Class<?> streamArray=Class.forName("[LR29;",false,loader);
                Field exactArray=null;
                for(Field candidate:holder.getDeclaredFields()) {
                    if(candidate.getType()==streamArray) {
                        if(exactArray!=null)throw new NoSuchFieldException();
                        exactArray=candidate;
                    }
                }
                if(exactArray==null)throw new NoSuchFieldException();
                exactArray.setAccessible(true);
                Method currentPeriodEnable=engine.getDeclaredMethod("catch",
                    holder,int.class,boolean.class,long.class);
                if(currentPeriodEnable.getReturnType()!=void.class)
                    throw new NoSuchMethodException();
                currentPeriodEnable.setAccessible(true);
                NATIVE_RENDERER_EVIDENCE.setEngineHolderStreamArrayField(exactArray);
                // NAV28: optional, publisher-verified queue SLOT_B field
                // discovered only in private CI. No original class is modified.
                // A missing target, nonunique e->h field, or wrong type disables
                // only this new observer, not the already verified engine hook.
                try {
                    Class<?> queue=Class.forName(
                        "androidx.media3.exoplayer.h",false,loader);
                    Class<?> exact=Class.forName(
                        "pro.celikom.a1exitwitness.PrivateNativeQueueSlotTarget",
                        false,ExitCallsiteWitness.class.getClassLoader());
                    Field named=exact.getDeclaredField("QUEUE_SLOT_B_FIELD_NAME");
                    named.setAccessible(true);
                    Object namedValue=named.get(null);
                    if(!(namedValue instanceof String))throw new NoSuchFieldException();
                    Field slot=queue.getDeclaredField((String)namedValue);
                    if(slot.getType()!=holder)throw new NoSuchFieldException();
                    Field engineQueue=null;
                    for(Field candidate:engine.getDeclaredFields()) {
                        if(candidate.getType()!=queue)continue;
                        if(engineQueue!=null)throw new NoSuchFieldException();
                        engineQueue=candidate;
                    }
                    if(engineQueue==null)throw new NoSuchFieldException();
                    NATIVE_RENDERER_EVIDENCE.setLiveQueueSlotFields(engineQueue,slot);
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration("LIVE_QUEUE_SLOT_B",true);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","LIVE_QUEUE_SLOT_B","REGISTERED");
                } catch(Throwable ignored) {
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration("LIVE_QUEUE_SLOT_B",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","LIVE_QUEUE_SLOT_B","NO_HOOK");
                }

                // NAV41: use only seven exact original field names compiled
                // in private signed-XAPK CI. No new hook, no original call,
                // no MediaItem/ID/URL/audio serialization or mutation.
                try {
                    Class<?> privateFields=Class.forName(
                        "pro.celikom.a1exitwitness.PrivateNativePlayerPeriodTarget",
                        false,ExitCallsiteWitness.class.getClassLoader());
                    Class<?> playbackInfo=Class.forName("CD7",false,loader);
                    Class<?> periodInfo=Class.forName("yh6",false,loader);
                    String[] keys={
                        "ENGINE_PLAYBACK_INFO","PLAYBACK_INFO_CURRENT_ID",
                        "HOLDER_INFO","HOLDER_PERIOD_ID",
                        "PERIOD_UID","PERIOD_FIRST_INT","PERIOD_SECOND_INT"
                    };
                    Class<?>[] owners={
                        engine,playbackInfo,holder,periodInfo,
                        queueItem,queueItem,queueItem
                    };
                    Class<?>[] fieldTypes={
                        playbackInfo,queueItem,periodInfo,queueItem,
                        Object.class,int.class,int.class
                    };
                    Field[] exactFields=new Field[keys.length];
                    for(int i=0;i<keys.length;i++) {
                        Field key=privateFields.getDeclaredField(keys[i]);
                        key.setAccessible(true);
                        Object name=key.get(null);
                        if(!(name instanceof String))throw new NoSuchFieldException();
                        Field found=owners[i].getDeclaredField((String)name);
                        if(found.getType()!=fieldTypes[i])
                            throw new NoSuchFieldException();
                        exactFields[i]=found;
                    }
                    NATIVE_RENDERER_EVIDENCE.setCurrentPlaybackPeriodFields(
                        exactFields[0],exactFields[1],exactFields[2],exactFields[3],
                        exactFields[4],exactFields[5],exactFields[6]);
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                        "PLAYER_PERIOD_AT_AUDIO_READ",true);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","PLAYER_PERIOD_AT_AUDIO_READ",
                        "REGISTERED");
                } catch(Throwable ignored) {
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                        "PLAYER_PERIOD_AT_AUDIO_READ",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","PLAYER_PERIOD_AT_AUDIO_READ",
                        "NO_HOOK");
                }

                // NAV44: no new hook. Read only publisher-signed period
                // Timeline/Window MediaItem and same active-source MediaItem.
                // No values, IDs, audio bytes or URL access. Missing target
                // disables this observer, not original playback.
                try {
                    Class<?> privateItem=Class.forName(
                        "pro.celikom.a1exitwitness.PrivateNativeCurrentMediaItemTarget",
                        false,ExitCallsiteWitness.class.getClassLoader());
                    Class<?> info=Class.forName("CD7",false,loader);
                    Class<?> timeline=Class.forName("Tva",false,loader);
                    Class<?> period=Class.forName("Tva$b",false,loader);
                    Class<?> window=Class.forName("Tva$d",false,loader);
                    Class<?> item=Class.forName("Of6",false,loader);
                    Class<?> source=Class.forName("iLb",false,loader);
                    String[] names={
                        "PLAYBACK_TIMELINE","PERIOD_WINDOW_INDEX",
                        "WINDOW_MEDIA_ITEM","SOURCE_MEDIA_ITEM"
                    };
                    Class<?>[] owners={info,period,window,source};
                    Class<?>[] expected={timeline,int.class,item,item};
                    Field[] fields=new Field[names.length];
                    for(int i=0;i<names.length;i++) {
                        Field privateName=privateItem.getDeclaredField(names[i]);
                        privateName.setAccessible(true);
                        Object name=privateName.get(null);
                        if(!(name instanceof String))throw new NoSuchFieldException();
                        Field originalField=owners[i].getDeclaredField((String)name);
                        if(originalField.getType()!=expected[i])
                            throw new NoSuchFieldException();
                        fields[i]=originalField;
                    }
                    Method periodByUid=timeline.getDeclaredMethod(
                        "goto",Object.class,period);
                    Method windowByIndex=timeline.getDeclaredMethod(
                        "final",int.class,window,long.class);
                    NATIVE_RENDERER_EVIDENCE.setSelectedMediaItemSourceFields(
                        fields[0],fields[1],fields[2],fields[3],
                        periodByUid,windowByIndex,
                        period.getDeclaredConstructor(),window.getDeclaredConstructor());
                    try {
                        Method periodIndexByUid=resolveUniqueTimelinePeriodIndexByUid(timeline);
                        if(periodIndexByUid==null)throw new NoSuchMethodException();
                        NATIVE_RENDERER_EVIDENCE
                            .setSelectedPeriodIndexByUidMethod(periodIndexByUid);
                        // This is a read-only reflection capability, not a
                        // LibXposed callback hook. Report its availability as a
                        // diagnostic marker only; do not pass it to the callback
                        // hook-registration enum.
                        emit("AUDIO_NATIVE_RENDERER_HOOK",
                            "CURRENT_PERIOD_UID_INDEX","REGISTERED");
                    } catch(Throwable unavailableIndex) {
                        emit("AUDIO_NATIVE_RENDERER_HOOK",
                            "CURRENT_PERIOD_UID_INDEX","NO_HOOK");
                    }
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                        "CURRENT_MEDIAITEM_SOURCE",true);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","CURRENT_MEDIAITEM_SOURCE",
                        "REGISTERED");
                    // NAV45: exact publisher-signed final String MediaItem
                    // field. Never emit or retain the String or track metadata.
                    try {
                        Field idName=privateItem.getDeclaredField("ITEM_LOGICAL_ID");
                        idName.setAccessible(true);
                        Object name=idName.get(null);
                        if(!(name instanceof String))throw new NoSuchFieldException();
                        Field logicalId=item.getDeclaredField((String)name);
                        NATIVE_RENDERER_EVIDENCE
                            .setSelectedLogicalMediaIdField(logicalId);
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                            "CURRENT_MEDIAITEM_LOGICAL_ID",true);
                        emit("AUDIO_NATIVE_RENDERER_HOOK",
                            "CURRENT_MEDIAITEM_LOGICAL_ID","REGISTERED");
                    } catch(Throwable ignoredId) {
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                            "CURRENT_MEDIAITEM_LOGICAL_ID",false);
                        emit("AUDIO_NATIVE_RENDERER_HOOK",
                            "CURRENT_MEDIAITEM_LOGICAL_ID","NO_HOOK");
                    }
                } catch(Throwable ignored) {
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                        "CURRENT_MEDIAITEM_SOURCE",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","CURRENT_MEDIAITEM_SOURCE",
                        "NO_HOOK");
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                        "CURRENT_MEDIAITEM_LOGICAL_ID",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK",
                        "CURRENT_MEDIAITEM_LOGICAL_ID","NO_HOOK");
                }

                hook(currentPeriodEnable)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeRendererStreamEvidence.EngineFrame frame=null;
                        try {
                            frame=NATIVE_RENDERER_EVIDENCE.enterEngine(
                                    chain.getThisObject(),chain.getArg(0));
                        } catch (Throwable ignored) { }
                        try { return chain.proceed(); } // exact original, once
                        finally {
                            try {
                                if(frame!=null)NATIVE_RENDERER_EVIDENCE.exitEngine(frame);
                                // Actual holder/engine transition also wakes presentation.
                                // Unlike diagnostic renderer samples, this event is not budgeted.
                                queueApprovedUiPlaybackCheck();
                            } catch (Throwable ignored) { }
                        }
                    });
                rendererEngineHolderScopeHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("ENGINE_HOLDER_SCOPE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","ENGINE_HOLDER_SCOPE","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("ENGINE_HOLDER_SCOPE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","ENGINE_HOLDER_SCOPE","NO_HOOK");
            }
        }
        // NAV29: optional issuer-verified TrackWrapper->native source and
        // active Lo96 MediaPeriod identity. No value/URI/PCM/metadata access,
        // original methods always proceed once and are never replaced.
        if (!nav29PeriodFieldsReady) {
            try {
                Class<?> inner=Class.forName(
                    "pro.celikom.a1exitwitness.PrivateNativeActivePeriodTarget",
                    false,ExitCallsiteWitness.class.getClassLoader());
                Class<?> periodWrapper=Class.forName("up1",false,loader);
                Class<?> period=Class.forName("o96",false,loader);
                Class<?> nativeSource=Class.forName("Sl6",false,loader);
                Class<?> holderClass=Class.forName("xh6",false,loader);
                Field first=inner.getDeclaredField("HOLDER_WRAPPER_FIELD_NAME");
                Field second=inner.getDeclaredField("WRAPPER_PERIOD_FIELD_NAME");
                Field third=inner.getDeclaredField("PERIOD_SOURCE_FIELD_NAME");
                first.setAccessible(true);
                second.setAccessible(true);
                third.setAccessible(true);
                Field a=holderClass.getDeclaredField((String)first.get(null));
                Field b=periodWrapper.getDeclaredField((String)second.get(null));
                Field c=period.getDeclaredField((String)third.get(null));
                NATIVE_RENDERER_EVIDENCE.setExactActivePeriodFields(
                    a,b,c,periodWrapper,period,nativeSource);
                nav29PeriodFieldsReady=true;
                // NAV32 optional publisher interface check. If unavailable,
                // the known-good NAV29/NAV31 hooks remain unchanged.
                try {
                    Class<?> originalPeriodIface=Class.forName("wh6",false,loader);
                    NATIVE_RENDERER_EVIDENCE.setPublisherMediaPeriodInterface(originalPeriodIface);
                } catch(Throwable ignored) { }
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "LIVE_PERIOD_ORIGINAL_SOURCE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","LIVE_PERIOD_ORIGINAL_SOURCE","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "LIVE_PERIOD_ORIGINAL_SOURCE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","LIVE_PERIOD_ORIGINAL_SOURCE","NO_HOOK");
            }
        }
        // NAV47: the signed-original private target supplies the exact
        // Lup1 adapter-array and Lup1$a child-stream field names. At runtime
        // we compare Java references only; no bytes or metadata are read.
        if(nav29PeriodFieldsReady && !nav52PeriodConstructorHooked) {
            try {
                Class<?> period=Class.forName("o96",false,loader);
                Class<?> periodId=Class.forName("Sl6$b",false,loader);
                Class<?> allocator=Class.forName("rH2",false,loader);
                Constructor<?> constructor=period.getDeclaredConstructor(
                    periodId,allocator,long.class);
                constructor.setAccessible(true);
                NATIVE_RENDERER_EVIDENCE.setExactPeriodIdClass(periodId);
                hook(constructor).setExceptionMode(
                    XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // exact original ctor once
                        String status=NATIVE_RENDERER_EVIDENCE
                            .onNativePeriodConstructorReturn(
                                chain.getThisObject(),chain.getArg(0));
                        emitMode0Once(
                            "AUDIO_CHROMA120_MODE0_PERIOD_CONSTRUCTOR_BIRTH",
                            "ORIGINAL_O96",status);
                        return result;
                    });
                nav52PeriodConstructorHooked=true;
                emit("AUDIO_NATIVE_RENDERER_HOOK",
                    "ORIGINAL_PERIOD_CONSTRUCTOR_BIRTH","REGISTERED");
            } catch(Throwable unavailable) {
                emit("AUDIO_NATIVE_RENDERER_HOOK",
                    "ORIGINAL_PERIOD_CONSTRUCTOR_BIRTH","NO_HOOK");
            }
        }
        if (nav29PeriodFieldsReady && !nav47PeriodStreamAdapterFieldsReady) {
            try {
                Class<?> inner=Class.forName(
                    "pro.celikom.a1exitwitness.PrivateNativeActivePeriodTarget",
                    false,ExitCallsiteWitness.class.getClassLoader());
                Class<?> periodWrapper=Class.forName("up1",false,loader);
                Class<?> adapter=Class.forName("up1$a",false,loader);
                Class<?> sampleStream=Class.forName("R29",false,loader);
                Field fourth=inner.getDeclaredField("WRAPPER_ADAPTERS_FIELD_NAME");
                Field fifth=inner.getDeclaredField("ADAPTER_CHILD_STREAM_FIELD_NAME");
                fourth.setAccessible(true);
                fifth.setAccessible(true);
                Field adapters=periodWrapper.getDeclaredField((String)fourth.get(null));
                Field child=adapter.getDeclaredField((String)fifth.get(null));
                NATIVE_RENDERER_EVIDENCE.setExactActivePeriodStreamFields(
                    adapters,child,periodWrapper,adapter,sampleStream);
                nav47PeriodStreamAdapterFieldsReady=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("PERIOD_STREAM_ADAPTER",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","PERIOD_STREAM_ADAPTER","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("PERIOD_STREAM_ADAPTER",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","PERIOD_STREAM_ADAPTER","NO_HOOK");
            }
        }
        // NAV34: classify historical Track Flow->Album for the SAME tCa
        // wrapper only after strict live original source == scoped setter.
        // No Yandex/PCM/data mutation or metadata read.
        try {
            NATIVE_RENDERER_EVIDENCE.setScopedAlbumEvidence(
                STAGE_B_AUDIO::classifyNativeTrackAlbumForWrapper);
            // Same original creator Track+Album reference, resolved only at
            // the already verified live original PeriodID/SLOT_B source.
            // No ID guesses, no audio swapping, no additional player.
            NATIVE_RENDERER_EVIDENCE.setExactOriginalTrackAlbumEvidence(
                STAGE_B_AUDIO::exactOriginalTrackAlbumForWrapper);
            // Original creator identity is also available at the earlier
            // native Player source setter, without waiting for renderer read.
            // No semantic IDs/pre-prepare proof, consumer or replacement yet.
            NATIVE_RENDERER_EVIDENCE.setEarlyOriginalSourceEvidence(
                STAGE_B_AUDIO::exactCreatorTrackAlbumOrBetaBeforeSourceSet);
            // Real original @Query("trackId") proxy call, only within the
            // original Track request scope and matching same tCa String key.
            // Not an album/edition proof; never enable substitution from it.
            NATIVE_RENDERER_EVIDENCE.setExactPublisherTrackIdEvidence(
                (wrapper,track,albumOrBetaToken)->{
                    String candidate=STAGE_B_AUDIO.exactPublisherTrackIdForCreatorOrBeta(
                        wrapper,track,albumOrBetaToken);
                    emitPublicTrackIdCandidate("ORIGINAL_TRACK_SOURCE_CREATOR_ID","trackId",
                        candidate,candidate==null?"NO_EXACT_ID":"EXACT_CREATOR_ID",
                        null,null,null,null);
                    return candidate;
                });
            NATIVE_RENDERER_EVIDENCE.setPublisherTrackIdPendingEvidence(
                STAGE_B_AUDIO::mayResolvePublisherTrackIdAfterFlow);
            STAGE_B_AUDIO.setSourceBatchTrace(NATIVE_EARLY_ADMISSION.sourceBatchTrace());
            NATIVE_RENDERER_EVIDENCE.setEarlyOriginalSourceObserver(
                NATIVE_EARLY_ADMISSION);
            // Verified current-source callback is downstream from the early
            // Player setter. Only confirm the exact same source reference;
            // do NOT treat its late read as pre-prepare authorization.
            // Restore the original #120 S08 observer untouched. Mode0's
            // retrospective selected-source proof requires additional SAME
            // callback strict tests: wh6 + attached adapter + EOS==false.
            NATIVE_RENDERER_EVIDENCE.setActiveOriginalTrackObserver(
                NATIVE_EARLY_ADMISSION);
            NATIVE_RENDERER_EVIDENCE.setMode0StrictCurrentReadObserver(
                (originalTrack,originalAlbum,activeSource) -> {
                    long epoch=NATIVE_EARLY_ADMISSION.generation();
                    String late=STAGE_B_AUDIO.classifyMode0BirthAtCurrentRendererRead(
                        originalTrack,originalAlbum,activeSource,epoch);
                    if(late!=null && epoch!=NATIVE_EARLY_ADMISSION.generation())
                        late="MODE0_LATE_GENERATION_CHANGED_DURING_READ";
                    if(late!=null)
                        emitMode0Once("AUDIO_CHROMA120_MODE0_LATE_CURRENT_SOURCE",
                            "STRICT_SELECTED_RENDERER",late);
                });
            NATIVE_RENDERER_EVIDENCE.setCurrentPeriodSourceProbe((period,source,selectedMediaItem) -> {
                String relation=STAGE_B_AUDIO.classifyMode1CurrentPeriodSource(source);
                emitMode0Once("AUDIO_CHROMA120_MODE1_CURRENT_SOURCE",
                    "ACTIVE_PERIOD",relation);
                StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
                    STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
                // A1-516's prepared-period witness is recorded only when an
                // actually selected MediaItem from this exact renderer read exists.
                Object[] idbRead=null;
                if(selectedMediaItem!=null) {
                    idbRead=STAGE_B_AUDIO
                        .recordA1513IdBSelectedCurrentPeriodRead(period,source,identity);
                    A1530IdBSessionAudit.observeSelectedDataSource(
                        period,source,identity==null?-1L:identity.setterEpoch,
                        idbRead[1],(String)idbRead[0]);
                    emitA1513IdBDiagnostic("A1_516_IDB_SELECTED_READ_DATASOURCE",
                        "status="+safeDiagnosticToken((String)idbRead[0])
                        +";period_token="+currentPeriodObjectToken(period)
                        +";source_token="+currentPeriodObjectToken(source)
                        +";selected_media_item_token="+currentPeriodObjectToken(selectedMediaItem)
                        +";data_source_token="+currentPeriodObjectToken(idbRead[1])
                        +";setter_epoch="+(identity==null?-1L:identity.setterEpoch));
                }
                // A1-562 retry is woken by this exact live renderer read. Its proof
                // must match the earlier positive DataSource.read by object identity;
                // selectedMediaItem is deliberately not passed into the proof.
                Object lateReadDataSource=idbRead!=null?idbRead[1]
                    :(identity==null?null:
                        STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
                            identity.wrapper,source));
                retryA1562PendingReadForCurrentRendererSource(
                    period,source,identity,lateReadDataSource);
                // Publish the current-period join after any exact late A1-562
                // proof so the same renderer read can consume the new ID-B join.
                emitCurrentPeriodSourceTrackIdJoin(
                    period,source,identity,relation,selectedMediaItem,lateReadDataSource);
                queueApprovedUiPlaybackCheck();
            });
        installMediaItemSessionProducerWitness(loader);
            NATIVE_RENDERER_EVIDENCE.setCurrentCreatorReadProbe(
                NATIVE_EARLY_ADMISSION::observeRendererCurrentCreatorProbe);
            // Exact source-batch target ID for the direct Lo96 SAME-read
            // stream identity observer. No grant, source change or audio.
            NATIVE_RENDERER_EVIDENCE.setExactCurrentTargetSourceBatchEvidence(
                NATIVE_EARLY_ADMISSION::hasExactReadOnlyCurrentTargetSource);
            NATIVE_RENDERER_EVIDENCE.setOriginalPeriodBeforePrepareObserver(
                NATIVE_EARLY_ADMISSION);
            // Inspect the SAME publisher Lo96 pre-prepare before Exo opens
            // the original source. Original admission and veto are untouched.
            NATIVE_RENDERER_EVIDENCE.setMode0ExactCurrentItemObserverWithDataSource(
                (originalSource,selectedOriginalItem,openedDataSource) -> {
                    Object[] setter=NATIVE_RENDERER_EVIDENCE
                        .exactOriginalSetterGenerationAtMode0(originalSource);
                    if(setter==null || setter.length!=5
                            || !(setter[4] instanceof Long)) {
                        emitMode0Once("AUDIO_CHROMA120_MODE0_SELECTED_CHILD_ITEM",
                            "ORIGINAL_PERIOD","CURRENT_ITEM_SETTER_UNAVAILABLE");
                        return "MODE0_CURRENT_ITEM_SETTER_UNAVAILABLE";
                    }
                    long epoch=((Long)setter[4]).longValue();
                    if(epoch!=NATIVE_EARLY_ADMISSION.generation()) {
                        emitMode0Once("AUDIO_CHROMA120_MODE0_SELECTED_CHILD_ITEM",
                            "ORIGINAL_PERIOD","CURRENT_ITEM_SETTER_EPOCH_CHANGED");
                        return "MODE0_CURRENT_ITEM_SETTER_EPOCH_CHANGED";
                    }
                    String relation=STAGE_B_AUDIO
                        .classifyMode0OriginalChildAtCurrentTimelineItem(
                            epoch,setter[1],setter[2],setter[3],
                            selectedOriginalItem,openedDataSource);
                    if(epoch!=NATIVE_EARLY_ADMISSION.generation())
                        relation="CURRENT_ITEM_SETTER_CHANGED_DURING_JOIN";
                    emitMode0Once("AUDIO_CHROMA120_MODE0_SELECTED_CHILD_ITEM",
                        "ORIGINAL_PERIOD",relation);
                    return relation;
                });
            NATIVE_RENDERER_EVIDENCE.setMode0OriginalPrepareObserver(
                new NativeRendererStreamEvidence.OriginalPeriodBeforePrepareObserver() {
                    @Override public void beforeOriginalPeriodPrepare(
                            long generation,Object track,Object album,Object source,
                            Object period,Object originalDataSourceCandidate) {
                        rememberA1586Reference(A1_586_PERIOD_REFS,
                            source,period,generation);
                        String idbPreparedStatus=STAGE_B_AUDIO.recordA1513IdBPreparedPeriod(
                            period,source,track,album,originalDataSourceCandidate,generation);
                        emitA1513IdBDiagnostic("A1_513_IDB_PREPARED_PERIOD",
                            "status="+safeDiagnosticToken(idbPreparedStatus)
                            +";period_token="+currentPeriodObjectToken(period)
                            +";source_token="+currentPeriodObjectToken(source)
                            +";track_token="+currentPeriodObjectToken(track)
                            +";album_token="+currentPeriodObjectToken(album)
                            +";data_source_token="+currentPeriodObjectToken(originalDataSourceCandidate)
                            +";setter_epoch="+generation);
                        // The preceding production observer has already
                        // recorded the exact same original period. If a
                        // second/prefetch period poisoned this generation,
                        // suppress any seemingly positive stage relation.

                        // Existing original-period admission has already run.
                        // Probe SAME Lo96 against a currently attached live
                        // SLOT_B + PeriodID, with no grant or factory mutation.
                        String factoryPeriodId=NATIVE_RENDERER_EVIDENCE
                            .classifyMode0OriginalFactoryPeriodIdBeforePrepare(
                                period,source);
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            factoryPeriodId="MODE0_FACTORY_PERIOD_ID_GENERATION_CHANGED";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_FACTORY_PERIOD_ID",
                            "ORIGINAL_PERIOD",factoryPeriodId);
                        String factoryCurrent=NATIVE_RENDERER_EVIDENCE
                            .classifyMode0FactoryPeriodIdAtCurrentPrepare(
                                period,source);
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            factoryCurrent="MODE0_FACTORY_CURRENT_GENERATION_CHANGED";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_FACTORY_CURRENT",
                            "ORIGINAL_PERIOD",factoryCurrent);
                        String beforeSlot=NATIVE_RENDERER_EVIDENCE
                            .classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                                period,source);
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            beforeSlot="MODE0_FACTORY_PLAYER_SETTER_EPOCH_CHANGED";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT",
                            "ORIGINAL_PERIOD",beforeSlot);
                        String currentItem=NATIVE_RENDERER_EVIDENCE
                            .classifyMode0PublisherCurrentItemAtOriginalPrepare(
                                period,source);
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            currentItem="MODE0_EARLY_ITEM_SETTER_GENERATION_CHANGED";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_EARLY_SOURCE_MEDIAITEM",
                            "ORIGINAL_PERIOD",currentItem);
                        String prepareQueue=NATIVE_RENDERER_EVIDENCE
                            .classifyMode0CurrentOriginalPeriodBeforePrepare(
                                period,source);
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            prepareQueue="MODE0_PREPARE_QUEUE_READONLY_GENERATION_CHANGED";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_PREPARE_QUEUE",
                            "ORIGINAL_PERIOD",prepareQueue);
                        String status=NATIVE_EARLY_ADMISSION
                            .sawOriginalPeriodPrePrepare(generation,period)
                            ?STAGE_B_AUDIO.classifyMode0BirthAtOriginalPeriodPrepare(
                                generation,track,album,source,period,
                                originalDataSourceCandidate)
                            :"MODE0_PREPARE_EXISTING_LIFECYCLE_NOT_UNIQUE";
                        if(generation!=NATIVE_EARLY_ADMISSION.generation())
                            status="MODE0_PREPARE_GENERATION_CHANGED_DURING_OBSERVE";
                        emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_PREPARE",
                            "ORIGINAL_PERIOD",status);
                    }
                    @Override public void beforeUnverifiedOriginalPeriodPrepare() {
                        // Only the EXISTING production observer seals an
                        // unknown period. This debug observer never does.
                    }
                });
            // This is the already captured original creator->descriptor->
            // factory->DataSource Java lineage, still not selected/approved.
            NATIVE_RENDERER_EVIDENCE.setOriginalPrePrepareSourceInstanceEvidence(
                STAGE_B_AUDIO::exactFreshSourceInstanceForCreatorOrBeta);
            // NAV50: on the same live SLOT_B renderer callback, resolve the
            // current period wrapper's already-created DataSource and compare
            // it by object identity with the route that has returned bytes.
            // Read-only witness; never authorizes or changes audio routing.
            NATIVE_RENDERER_EVIDENCE.setAdmissionPeriodReadObserver(
                NATIVE_EARLY_ADMISSION::observeArmedPeriodRead);
            NATIVE_RENDERER_EVIDENCE.setB99ExactSourceInstance(
                STAGE_B_AUDIO::linkedSourceInstanceForCreatorOrBeta);
            NATIVE_RENDERER_EVIDENCE.setAlternateSourceReadEvidence((wrapper,playerSource) -> {
                Object dataSource=
                    STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(wrapper,playerSource);
                return dataSource==null ? -2
                    : NATIVE_ALT_EXO_BYTES.readStatusForSource(dataSource);
            });
        } catch(Throwable ignored) { }
        // One exact signed original concrete MediaPeriod before prepare.
        // Fail-closed: require exactly one declared MediaPeriod contract
        // void(callback,long) where callback is declared under original wh6,
        // plus a real concrete o96 override and its signed native source
        // field. Never hook a broad method search or an abstract interface.
        if(nav29PeriodFieldsReady && !a1OriginalPeriodPrepareHookAttempted) {
            a1OriginalPeriodPrepareHookAttempted=true;
            try {
                Class<?> mediaPeriod=Class.forName("wh6",false,loader);
                Class<?> concrete=Class.forName("o96",false,loader);
                if(!mediaPeriod.isInterface() || !mediaPeriod.isAssignableFrom(concrete))
                    throw new NoSuchMethodException("SIGNED_PERIOD_INTERFACE_MISMATCH");
                Method declared=null;
                for(Method candidate:mediaPeriod.getDeclaredMethods()) {
                    Class<?>[] p=candidate.getParameterTypes();
                    if(candidate.getReturnType()!=void.class
                        || p.length!=2 || p[1]!=long.class
                        || !p[0].getName().startsWith(mediaPeriod.getName()+"$")
                        || !p[0].isInterface())continue;
                    if(declared!=null)throw new NoSuchMethodException("AMBIGUOUS_PERIOD_PREPARE");
                    declared=candidate;
                }
                if(declared==null)throw new NoSuchMethodException("NO_EXACT_PERIOD_PREPARE");
                Method concretePrepare=concrete.getDeclaredMethod(
                    declared.getName(),declared.getParameterTypes());
                if(concretePrepare.getReturnType()!=void.class
                    || java.lang.reflect.Modifier.isStatic(concretePrepare.getModifiers())
                    || java.lang.reflect.Modifier.isAbstract(concretePrepare.getModifiers()))
                    throw new NoSuchMethodException("CONCRETE_PERIOD_PREPARE_SHAPE");
                concretePrepare.setAccessible(true);
                hook(concretePrepare).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean stageScope=false;
                        try {
                            Object[] exactSelection=NATIVE_RENDERER_EVIDENCE
                                .exactOriginalSelectionForPeriod(chain.getThisObject());
                            if(exactSelection!=null && exactSelection.length==2
                                    && exactSelection[0]!=null && exactSelection[1]!=null) {
                                STAGE_B_AUDIO.enterNativePlayerSourceSelection(
                                    exactSelection[0],exactSelection[1]);
                                stageScope=true;
                            }
                        } catch(Throwable ignored) { }
                        try {
                            try {
                                // Only exact owner-approved first-prepare gets
                                // bounded grace on a background Exo worker.
                                if(android.os.Looper.myLooper()
                                        !=android.os.Looper.getMainLooper())
                                    NATIVE_EARLY_ADMISSION
                                        .awaitLimitedBetaGrantAtPrepare(3000);
                                Object rawPreparePositionUs=chain.getArg(1);
                                long preparePositionUs=rawPreparePositionUs instanceof Long
                                    ?((Long)rawPreparePositionUs).longValue():Long.MIN_VALUE;
                                NATIVE_RENDERER_EVIDENCE.onOriginalPeriodBeforePrepare(
                                    chain.getThisObject(),preparePositionUs);
                            } catch(Throwable ignored) { }
                            return chain.proceed(); // publisher original exactly once
                        } finally {
                            try {
                                if(stageScope)STAGE_B_AUDIO.exitNativePlayerSourceSelection();
                            } catch(Throwable ignored) { }
                        }
                    });
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "ORIGINAL_PERIOD_PREPARE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","ORIGINAL_PERIOD_PREPARE","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "ORIGINAL_PERIOD_PREPARE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","ORIGINAL_PERIOD_PREPARE","NO_HOOK");
            }
        }
        // NAV31: observe ONLY the issuer-signed Lxh6.if field-read
        // boundary, exactly PC61 proven in the existing signed 2025 DEX
        // audit. The source-bearing holder Object field may have been
        // cleared by the time b.g() samples live started audio.
        // Before/after bins are finite and never authorize replacement.
        if (!nav31HolderSelectHooked && nav29PeriodFieldsReady) {
            try {
                Class<?> holderSelect=Class.forName("xh6",false,loader);
                Class<?> periodSelector=Class.forName("RFa",false,loader);
                Method select=holderSelect.getDeclaredMethod(
                    "if",periodSelector,long.class,boolean.class,boolean[].class);
                if(select.getReturnType()!=long.class)throw new NoSuchMethodException();
                select.setAccessible(true);
                hook(select).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object originalHolder=chain.getThisObject();
                        try {
                            NATIVE_RENDERER_EVIDENCE.onExactHolderSelectPhase(
                                originalHolder,false);
                        } catch(Throwable ignored) { }
                        try { return chain.proceed(); } // original once, unchanged
                        finally {
                            try {
                                NATIVE_RENDERER_EVIDENCE.onExactHolderSelectPhase(
                                    originalHolder,true);
                            } catch(Throwable ignored) { }
                        }
                    });
                nav31HolderSelectHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "HOLDER_SELECT_PHASE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK",
                    "HOLDER_SELECT_PHASE","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration(
                    "HOLDER_SELECT_PHASE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK",
                    "HOLDER_SELECT_PHASE","NO_HOOK");
            }
        }
        if (!nav29TrackPlayerScopeHooked) {
            try {
                Class<?> trackOwner=Class.forName("cA9",false,loader);
                Class<?> trackWrapper=Class.forName("tCa",false,loader);
                Class<?> player=Class.forName("A14",false,loader);
                Class<?> policy=Class.forName("n26",false,loader);
                Class<?> trackContext=Class.forName("nk0",false,loader);
                Method selection=trackOwner.getDeclaredMethod(
                    "extends",trackOwner,player,trackWrapper,Long.class,
                    long.class,long.class,boolean.class,policy,trackContext,String.class);
                if(selection.getReturnType()!=void.class
                        || !java.lang.reflect.Modifier.isStatic(selection.getModifiers()))
                    throw new NoSuchMethodException();
                selection.setAccessible(true);
                hook(selection).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean stageScope=false;
                        NativeRendererStreamEvidence.TrackPlayerScope frame=null;
                        try {
                            STAGE_B_AUDIO.enterNativePlayerSourceSelection(chain.getArg(2));
                            stageScope=true;
                        } catch(Throwable ignored) { }
                        try { frame=NATIVE_RENDERER_EVIDENCE.enterTrackPlayerSource(
                            chain.getArg(2)); } catch(Throwable ignored) { }
                        try { return chain.proceed(); }
                        finally {
                            try {
                                if(frame!=null)NATIVE_RENDERER_EVIDENCE.exitTrackPlayerSource(frame);
                            } catch(Throwable ignored) { }
                            try {
                                if(stageScope)STAGE_B_AUDIO.exitNativePlayerSourceSelection();
                            } catch(Throwable ignored) { }
                        }
                    });
                nav29TrackPlayerScopeHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("TRACK_PLAYER_SOURCE_SCOPE",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","TRACK_PLAYER_SOURCE_SCOPE","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("TRACK_PLAYER_SOURCE_SCOPE",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","TRACK_PLAYER_SOURCE_SCOPE","NO_HOOK");
            }
        }
        if (!nav29NativeSourceSetterHooked) {
            try {
                Class<?> nativePlayer=Class.forName(
                    "androidx.media3.exoplayer.d",false,loader);
                Class<?> nativeSource=Class.forName("Sl6",false,loader);
                // New optional source-setter bridge, not a new hook: only one
                // directly declared field with exact original engine class.
                // Absent/ambiguous signed shape silently disables this probe.
                try {
                    Class<?> nativeEngine=Class.forName(
                        "androidx.media3.exoplayer.e",false,loader);
                    Field engineField=null;
                    for(Field candidate:nativePlayer.getDeclaredFields()) {
                        if(candidate.getType()!=nativeEngine
                                || java.lang.reflect.Modifier.isStatic(
                                    candidate.getModifiers()))continue;
                        if(engineField!=null)throw new NoSuchFieldException(
                            "AMBIGUOUS_ORIGINAL_EXOPLAYER_ENGINE_FIELDS");
                        engineField=candidate;
                    }
                    if(engineField==null)throw new NoSuchFieldException(
                        "NO_DIRECT_ORIGINAL_EXOPLAYER_ENGINE_FIELD");
                    NATIVE_RENDERER_EVIDENCE.setOriginalPlayerEngineField(
                        engineField);
                    emit("AUDIO_NATIVE_ENGINE_FROM_PLAYER","TYPED_ORIGINAL","READY");
                } catch(Throwable unavailable) {
                    emit("AUDIO_NATIVE_ENGINE_FROM_PLAYER","TYPED_ORIGINAL","UNAVAILABLE");
                }
                Method sourceSetter=nativePlayer.getDeclaredMethod(
                    "e",nativeSource,long.class);
                if(sourceSetter.getReturnType()!=void.class)throw new NoSuchMethodException();
                sourceSetter.setAccessible(true);
                // The exact signed publisher setter is already observed below.
                // Keep its typed method, but NEVER call it without the owner
                // action and exact selected source/period/track identity gates.
                NATIVE_RENDERER_EVIDENCE.setOwnerOriginalSourceSetter(sourceSetter);
                // Do not guess an obfuscated method: accept only the actual
                // loaded publisher's public stop() ABI with void/no arguments.
                try {
                    Method exactStop=nativePlayer.getMethod("stop");
                    Method applicationLooper=findExactPlayerApplicationLooper(nativePlayer);
                    NATIVE_RENDERER_EVIDENCE.setOwnerExactPlayerStop(
                        exactStop,applicationLooper);
                    emit("AUDIO_NATIVE_PLAYER_STOP","SIGNED_RUNTIME_ABI","READY");
                } catch(Throwable unavailable) {
                    emit("AUDIO_NATIVE_PLAYER_STOP","SIGNED_RUNTIME_ABI","UNAVAILABLE");
                }
                hook(sourceSetter).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object originalSource=chain.getArg(0);
                        // Owner-requested same-source restart invokes this
                        // signed setter from the CELIKOM UI, not from Yandex's
                        // original TrackWrapper dispatch. Preserve the proven
                        // SAME source epoch; normal user track selections still
                        // flow through the unchanged full source lineage.
                        if(NATIVE_RENDERER_EVIDENCE.isExactOwnerSourceReprepareInvocation(
                                chain.getThisObject(),originalSource)) {
                            // Old committed alternative DataSource may still
                            // drain until vendor close, but cannot be reused
                            // by the new selected source after Stop/Start.
                            NATIVE_EARLY_ADMISSION.prepareExactOwnerSameSourceReprepare();
                            return chain.proceed();
                        }
                        NativeRendererStreamEvidence.EarlyOriginalSourceFrame frame=null;
                        try {frame=NATIVE_RENDERER_EVIDENCE.beginEarlyOriginalSourceSet(
                            originalSource);}
                        catch(Throwable ignored) { }
                        boolean success=false;
                        try {
                            Object result=chain.proceed(); // exact original once
                            success=true;
                            // A throwing vendor setter must NOT create a
                            // false successful source/TrackWrapper binding.
                            try {NATIVE_RENDERER_EVIDENCE.onNativePlayerSourceSetter(
                                originalSource);}
                            catch(Throwable ignored) { }
                            try {
                                NativeOwnerControlPlane a1476Control=nativeOwnerControl;
                                MODE_TRANSITION_READ_WITNESS.successfulPublisherSourceSetter(
                                    originalSource,a1476Control==null?-1L:a1476Control.ownerEpoch());
                            } catch(Throwable ignored) { }
                            return result;
                        } finally {
                            try {NATIVE_RENDERER_EVIDENCE.finishEarlyOriginalSourceSet(
                                frame,success);}
                            catch(Throwable ignored) { }
                            // The concrete original d owns the engine used
                            // by e.catch(holder...). Only retain a weak
                            // reference after the issuer setter succeeded.
                            if(success && frame!=null) {
                                try {
                                    NATIVE_RENDERER_EVIDENCE
                                        .observeOriginalPlayerEngineAfterSetter(
                                            chain.getThisObject(),originalSource);
                                    queueApprovedUiPlaybackCheck();
                                } catch(Throwable ignored) { }
                            }
                        }
                    });
                nav29NativeSourceSetterHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PLAYER_SOURCE_SETTER",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PLAYER_SOURCE_SETTER","REGISTERED");
            } catch(Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PLAYER_SOURCE_SETTER",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PLAYER_SOURCE_SETTER","NO_HOOK");
            }
        }
        // NAV30: exact signed Lp96.goto -> Lp96.transient native
        // period alias. This maps ONLY SAME-THREAD, SAME-RECEIVER
        // original return references. No source values/bytes or behavior
        // changes. The existing live renderer SLOT_B guard remains mandatory.
        if (!nav30PeriodAdapterHooked || !nav30PeriodFactoryHooked) {
            try {
                Class<?> sourceWrapper=Class.forName("p96",false,loader);
                Class<?> mediaPeriodId=Class.forName("Sl6$b",false,loader);
                Class<?> allocator=Class.forName("rH2",false,loader);
                Class<?> periodIface=Class.forName("wh6",false,loader);
                Class<?> originalPeriod=Class.forName("o96",false,loader);
                if(!nav30PeriodAdapterHooked) {
                    try {
                        Method adapter=sourceWrapper.getDeclaredMethod(
                            "goto",mediaPeriodId,allocator,long.class);
                        if(adapter.getReturnType()!=periodIface)throw new NoSuchMethodException();
                        adapter.setAccessible(true);
                        hook(adapter).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept(chain -> {
                                NativeRendererStreamEvidence.NativePeriodAdapterScope frame=null;
                                try {
                                    frame=NATIVE_RENDERER_EVIDENCE.enterNativePeriodAdapter(
                                        chain.getThisObject(),chain.getArg(0));
                                } catch(Throwable ignored) { }
                                try {
                                    Object original=chain.proceed(); // one unchanged original
                                    try {
                                        if(frame!=null)NATIVE_RENDERER_EVIDENCE
                                            .onNativePeriodAdapterReturn(frame,original);
                                    } catch(Throwable ignored) { }
                                    return original;
                                } finally {
                                    try {
                                        if(frame!=null)NATIVE_RENDERER_EVIDENCE
                                            .exitNativePeriodAdapter(frame);
                                    } catch(Throwable ignored) { }
                                }
                            });
                        nav30PeriodAdapterHooked=true;
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_ADAPTER",true);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_ADAPTER","REGISTERED");
                    } catch(Throwable ignored) {
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_ADAPTER",false);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_ADAPTER","NO_HOOK");
                    }
                }
                if(!nav30PeriodFactoryHooked) {
                    try {
                        Method factory=sourceWrapper.getDeclaredMethod(
                            "transient",mediaPeriodId,allocator,long.class);
                        if(factory.getReturnType()!=originalPeriod)throw new NoSuchMethodException();
                        factory.setAccessible(true);
                        hook(factory).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept(chain -> {
                                Object original=chain.proceed(); // once, unchanged
                                try {
                                    NATIVE_RENDERER_EVIDENCE.onNativePeriodFactoryResult(
                                        chain.getThisObject(),chain.getArg(0),original);
                                } catch(Throwable ignored) { }
                                return original;
                            });
                        nav30PeriodFactoryHooked=true;
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_FACTORY",true);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_FACTORY","REGISTERED");
                    } catch(Throwable ignored) {
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_FACTORY",false);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_FACTORY","NO_HOOK");
                    }
                }
            } catch(Throwable ignored) {
                if(!nav30PeriodAdapterHooked) {
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_ADAPTER",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_ADAPTER","NO_HOOK");
                }
                if(!nav30PeriodFactoryHooked) {
                    NATIVE_RENDERER_EVIDENCE.onHookRegistration("NATIVE_PERIOD_FACTORY",false);
                    emit("AUDIO_NATIVE_RENDERER_HOOK","NATIVE_PERIOD_FACTORY","NO_HOOK");
                }
            }
        }
        if (!rendererStreamSetHooked) {
            try {
                Method attach=rendererBase.getDeclaredMethod("package",
                    formats,stream,long.class,long.class,queueItem);
                if (attach.getReturnType()!=void.class) throw new NoSuchMethodException();
                attach.setAccessible(true);
                hook(attach).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // exactly once, unmodified
                        try {
                            MAINLINE_AUDIT.rendererAttached();
                            NATIVE_RENDERER_EVIDENCE.onAttach(
                                chain.getThisObject(),chain.getArg(1));
                            queueApprovedUiPlaybackCheck();
                        } catch (Throwable ignored) { }
                        return result;
                    });
                rendererStreamSetHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("STREAM_ATTACH",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","STREAM_ATTACH","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("STREAM_ATTACH",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","STREAM_ATTACH","NO_HOOK");
            }
        }
        if (!rendererSecondaryCallerHooked) {
            // The only other exact 2025.10.4 direct caller of k.package:
            // b.super(lQ8, Sr4[], R29, boolean, boolean, long, long, Sl6$b).
            // This observes the caller's receiver + stream identity ONLY.
            // No method arguments/results are replaced and no vendor code
            // path is skipped, caught, or rewritten.
            try {
                Class<?> secondaryOwner=Class.forName("lQ8",false,loader);
                Method secondary=rendererBase.getDeclaredMethod("super",
                    secondaryOwner,formats,stream,boolean.class,boolean.class,
                    long.class,long.class,queueItem);
                if (secondary.getReturnType()!=void.class)
                    throw new NoSuchMethodException();
                secondary.setAccessible(true);
                hook(secondary).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeRendererStreamEvidence.CallerFrame frame=null;
                        try {
                            frame=NATIVE_RENDERER_EVIDENCE.enterSecondaryCaller(
                                chain.getThisObject(),chain.getArg(2));
                        } catch (Throwable ignored) { }
                        try { return chain.proceed(); } // once, unchanged
                        finally {
                            try {
                                if(frame!=null)
                                    NATIVE_RENDERER_EVIDENCE.exitSecondaryCaller(frame);
                            } catch (Throwable ignored) { }
                        }
                    });
                rendererSecondaryCallerHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("SECONDARY_CALLER",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","SECONDARY_CALLER","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("SECONDARY_CALLER",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","SECONDARY_CALLER","NO_HOOK");
            }
        }
        if (!rendererSampleReadHooked) {
            try {
                Method read=rendererBase.getDeclaredMethod("g",
                    sampleFormat,buffer,int.class);
                if (read.getReturnType()!=int.class) throw new NoSuchMethodException();
                read.setAccessible(true);
                final Method getter=rendererBase.getDeclaredMethod("while");
                if (getter.getReturnType()!=stream) throw new NoSuchMethodException();
                getter.setAccessible(true);
                // NAV26: observe the exact signed LmQ8.try(holder, renderer)
                // reference-comparator result. Original executes once and its
                // boolean is returned unchanged. Only the exact attached stream
                // reference is retained weakly in the evidence model.
                if (!rendererComparatorHooked) {
                    try {
                        Method comparator=selector.getDeclaredMethod("try",holder,nativeRenderer);
                        if (comparator.getReturnType()!=boolean.class)
                            throw new NoSuchMethodException();
                        comparator.setAccessible(true);
                        hook(comparator).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept(chain -> {
                                Object holderObject=chain.getArg(0);
                                Object rendererObject=chain.getArg(1);
                                Object original=chain.proceed();
                                try {
                                    Object attached=rendererObject==null?null:getter.invoke(rendererObject);
                                    if(original instanceof Boolean && holderObject!=null
                                            && rendererObject!=null && attached!=null
                                            && stream.isInstance(attached)) {
                                        NATIVE_RENDERER_EVIDENCE.onRendererComparatorResult(
                                            holderObject,rendererObject,attached,
                                            ((Boolean)original).booleanValue());
                                    } else {
                                        NATIVE_RENDERER_EVIDENCE.onRendererComparatorUnavailable();
                                    }
                                } catch(Throwable ignored) {
                                    NATIVE_RENDERER_EVIDENCE.onRendererComparatorUnavailable();
                                }
                                return original;
                            });
                        rendererComparatorHooked=true;
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("RENDERER_COMPARATOR",true);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","RENDERER_COMPARATOR","REGISTERED");
                    } catch (Throwable ignored) {
                        NATIVE_RENDERER_EVIDENCE.onHookRegistration("RENDERER_COMPARATOR",false);
                        emit("AUDIO_NATIVE_RENDERER_HOOK","RENDERER_COMPARATOR","NO_HOOK");
                    }
                }
                // Pinned signed 2025 b.default()I returns the exact int field
                // fed from b.<init>(I); generic getTrackType() is obfuscated.
                // b.getState()I is also an exact field getter. Both optional:
                // failure must NEVER disable old b.g() read witness.
                Method resolvedType=null, resolvedState=null;
                try {
                    Method t=rendererBase.getDeclaredMethod("default");
                    Method state=rendererBase.getDeclaredMethod("getState");
                    if(t.getReturnType()!=int.class || state.getReturnType()!=int.class)
                        throw new NoSuchMethodException();
                    t.setAccessible(true);
                    state.setAccessible(true);
                    resolvedType=t;
                    resolvedState=state;
                } catch (Throwable ignored) { }
                final Method audioTypeGetter=resolvedType;
                final Method rendererStateGetter=resolvedState;
                // BETA83: signed issuer #120 RF2 extends exact hX0.
                // Its public hX0.catch(I)Z is statically proven to implement
                // (flags & requestedMask)==requestedMask. Media3 EOS is 0x4.
                // This reads ONE flag after unchanged b.g(), never any bytes.
                // Absent/changed ABI yields UNKNOWN, NEVER assumed non-EOS.
                Method resolvedEos=null;
                try {
                    Class<?> signedFlagsBase=buffer.getSuperclass();
                    if(signedFlagsBase==null ||
                            !"hX0".equals(signedFlagsBase.getName()))
                        throw new NoSuchMethodException();
                    Method candidate=signedFlagsBase.getDeclaredMethod(
                        "catch",int.class);
                    if(candidate.getReturnType()!=boolean.class ||
                            !java.lang.reflect.Modifier.isPublic(candidate.getModifiers()) ||
                            java.lang.reflect.Modifier.isStatic(candidate.getModifiers()))
                        throw new NoSuchMethodException();
                    candidate.setAccessible(true);
                    resolvedEos=candidate;
                } catch (Throwable ignored) { }
                final Method bufferEosGetter=resolvedEos;
                hook(read).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        // Sample only bounded original b.g() calls. Never inspect
                        // RF2 bytes, private values, IDs or active song metadata.
                        Object renderer=null, attached=null;
                        boolean sampled=false,lateSampled=false;
                        long lateEpoch=0;
                        try {
                            if (NATIVE_RENDERER_EVIDENCE.shouldSampleRead()) {
                                renderer=chain.getThisObject();
                                attached=getter.invoke(renderer);
                                NATIVE_RENDERER_EVIDENCE.onRead(renderer,attached);
                                sampled=true;
                            } else {
                                lateEpoch=NativeTrackIdBetaPolicy.lateDiagnosticEpoch();
                                if(NATIVE_RENDERER_EVIDENCE.shouldSampleLateDiagnosticRead(lateEpoch)) {
                                    lateSampled=true;
                                    renderer=chain.getThisObject();
                                    attached=getter.invoke(renderer);
                                }
                            }
                        } catch (Throwable ignored) {
                            if(lateSampled)NativeTrackIdBetaPolicy.mark(
                                NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_REFLECTION_FAILURE);
                            else try { NATIVE_RENDERER_EVIDENCE.onRead(null,null); }
                            catch (Throwable ignoredAgain) { }
                        }
                        Object original=chain.proceed(); // one unchanged original call
                        if ((sampled || lateSampled) && original instanceof Integer) {
                            if(sampled)try {
                                NATIVE_RENDERER_EVIDENCE.onReadReturn(
                                    renderer,attached,((Integer)original).intValue());
                            } catch (Throwable ignored) { }
                            if(audioTypeGetter!=null && rendererStateGetter!=null
                                    && renderer!=null && attached!=null) {
                                try {
                                    Object t=audioTypeGetter.invoke(renderer);
                                    Object s=rendererStateGetter.invoke(renderer);
                                    if(!(t instanceof Integer) || !(s instanceof Integer))
                                        throw new IllegalStateException();
                                    Boolean eos=null;
                                    // -4 may indicate a normal sample OR EOS.
                                    // Only a successful original isEndOfStream()
                                    // call may distinguish them; do not read data.
                                    if(((Integer)original).intValue()==-4 &&
                                            bufferEosGetter!=null) {
                                        try {
                                            Object nativeBuffer=chain.getArg(1);
                                            if(nativeBuffer!=null && buffer.isInstance(nativeBuffer)) {
                                                Object flag=bufferEosGetter.invoke(nativeBuffer,Integer.valueOf(4));
                                                if(flag instanceof Boolean)eos=(Boolean)flag;
                                            }
                                        } catch(Throwable ignoredBuffer) { }
                                    }
                                    if(lateSampled)
                                        NATIVE_RENDERER_EVIDENCE.onLateDiagnosticRead(
                                            renderer,attached,((Integer)t).intValue(),
                                            ((Integer)s).intValue(),((Integer)original).intValue(),eos,
                                            lateEpoch,NativeTrackIdBetaPolicy.lateDiagnosticEpoch());
                                    else NATIVE_RENDERER_EVIDENCE.onRendererTypeStateRead(
                                        renderer,attached,((Integer)t).intValue(),
                                        ((Integer)s).intValue(),((Integer)original).intValue(),eos);
                                } catch (Throwable ignored) {
                                    if(lateSampled)NativeTrackIdBetaPolicy.mark(
                                        NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_REFLECTION_FAILURE);
                                    else try {
                                        NATIVE_RENDERER_EVIDENCE
                                            .onRendererTypeStateUnavailable(renderer,attached);
                                    } catch (Throwable ignoredAgain) { }
                                }
                            } else if(lateSampled)NativeTrackIdBetaPolicy.mark(
                                NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_REFLECTION_FAILURE);
                        } else if(lateSampled)NativeTrackIdBetaPolicy.mark(
                            NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NOT_SAMPLE);
                        return original;
                    });
                rendererSampleReadHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("RENDERER_TYPE_STATE_ACCESS",
                    audioTypeGetter!=null && rendererStateGetter!=null);
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("BUFFER_EOS_ACCESS",
                    bufferEosGetter!=null);
                emit("AUDIO_NATIVE_RENDERER_HOOK","RENDERER_TYPE_STATE_ACCESS",
                    audioTypeGetter!=null && rendererStateGetter!=null ? "REGISTERED" : "NO_HOOK");
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("SAMPLE_READ",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","SAMPLE_READ","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("SAMPLE_READ",false);
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("RENDERER_TYPE_STATE_ACCESS",false);
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("BUFFER_EOS_ACCESS",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","SAMPLE_READ","NO_HOOK");
            }
        }
        if (!rendererDetachHooked) {
            try {
                Method detach=rendererBase.getDeclaredMethod("case");
                if (detach.getReturnType()!=void.class) throw new NoSuchMethodException();
                detach.setAccessible(true);
                hook(detach).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try { return chain.proceed(); }
                        finally {
                            try { NATIVE_RENDERER_EVIDENCE.onDetach(
                                chain.getThisObject()); }
                            catch (Throwable ignored) { }
                        }
                    });
                rendererDetachHooked=true;
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("STREAM_DETACH",true);
                emit("AUDIO_NATIVE_RENDERER_HOOK","STREAM_DETACH","REGISTERED");
            } catch (Throwable ignored) {
                NATIVE_RENDERER_EVIDENCE.onHookRegistration("STREAM_DETACH",false);
                emit("AUDIO_NATIVE_RENDERER_HOOK","STREAM_DETACH","NO_HOOK");
            }
        }
    }

    // Only the two exact, issuer-verified 2025 implementations are selected
    // by ephemeral CI. This is a read-only observation of readAt() calls.
    // No buffers, offsets, filenames, URLs, ids or byte payloads are read.
    private synchronized void installPrivateMediaDataReadWitness(ClassLoader appLoader) {
        if (mediaDataReadWitnessReady || appLoader==null
                || !PACKAGE.equals(Application.getProcessName())) return;
        int hooked=0;
        try {
            Class<?> own=Class.forName(
                "pro.celikom.a1exitwitness.PrivateMediaDataSourceTargets",
                false,ExitCallsiteWitness.class.getClassLoader());
            Method selector=own.getDeclaredMethod("classes");
            selector.setAccessible(true);
            Object raw=selector.invoke(null);
            if (!(raw instanceof String[])) {
                emit("MEDIA_DS_HOOK","MEDIA_DATA_SOURCE","NO_HOOK");
                return;
            }
            String[] candidates=(String[])raw;
            if (candidates.length!=2 || candidates[0].equals(candidates[1])) {
                emit("MEDIA_DS_HOOK","MEDIA_DATA_SOURCE","NO_HOOK");
                return;
            }
            for (int i=0;i<candidates.length;i++) {
                String className=candidates[i];
                // Candidate index is stable: exact sorted signed-2025 class table.
                // Never emit the real class name, object identity, or media data.
                final String privateReaderKind=i==0 ? "CANDIDATE_0":"CANDIDATE_1";
                final int privateReaderIndex=i;
                if (!className.matches("[A-Za-z0-9_$.]{2,180}")) break;
                Class<?> impl=Class.forName(className,false,appLoader);
                if (!android.media.MediaDataSource.class.isAssignableFrom(impl)) break;
                Method exact=impl.getDeclaredMethod("readAt",
                    long.class,byte[].class,int.class,int.class);
                exact.setAccessible(true);
                hook(exact).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        int count=mediaDataReadCalls.incrementAndGet();
                        // Diagnostic code is isolated from the vendor call:
                        // no observer exception may change playback behaviour.
                        try {
                            if (count<=12) {
                                emit("MEDIA_DS_SOURCE","MEDIA_DATA_SOURCE",privateReaderKind);
                                emit("MEDIA_DS_READ","MEDIA_DATA_SOURCE","ENTER");
                            }
                            boolean sameSource = readerWasPassedToExtractor(chain.getThisObject());
                            STAGE_B_AUDIO.onReader(privateReaderIndex, sameSource);
                            if (sameSource && mediaReaderIdentityMatches.incrementAndGet()<=8)
                                emit("MEDIA_DS_EXTRACTOR_LINK","MEDIA_DATA_SOURCE",privateReaderKind);
                        } catch (Throwable ignored) { }
                        Object result;
                        try {
                            // Exactly one unmodified original call.
                            result=chain.proceed();
                        } catch (Throwable failure) {
                            try {
                                STAGE_B_AUDIO.onReadException();
                                if (count<=12)
                                    emit("MEDIA_DS_READ","MEDIA_DATA_SOURCE","THROW");
                            } catch (Throwable ignored) { }
                            throw failure;
                        }
                        try {
                            STAGE_B_AUDIO.onReadReturn(
                                result instanceof Integer ? (Integer) result : Integer.MIN_VALUE);
                            if (count<=12)
                                emit("MEDIA_DS_READ","MEDIA_DATA_SOURCE","RETURN");
                        } catch (Throwable ignored) { }
                        return result;
                    });
                hooked++;
            }
            if (hooked==2) installExactMediaExtractorSourceWitness(candidates);
        } catch (Throwable ignored) { }
        mediaDataReadWitnessReady=hooked==2;
        emit("MEDIA_DS_HOOK","MEDIA_DATA_SOURCE",
             hooked==2 ? "TWO_REGISTERED" : "NO_HOOK");
    }

    /**
     * The signed 2025 DEX has exactly one direct invocation of Android's
     * MediaExtractor.setDataSource(MediaDataSource). Observe the *object*
     * supplied to that framework method, not its contents. A registered
     * observer or a method entry is NOT proof of music playback.
     */
    private synchronized void installExactMediaExtractorSourceWitness(String[] candidates) {
        if (mediaExtractorSourceHookReady
                || !PACKAGE.equals(Application.getProcessName())) return;
        boolean registered=false;
        try {
            if (candidates==null || candidates.length!=2
                    || candidates[0].equals(candidates[1])) {
                emit("MEDIA_EXTRACTOR_HOOK","MEDIA_EXTRACTOR","NO_HOOK");
                return;
            }
            final String[] expectedClasses=candidates.clone(); // private, never logged
            Method method=android.media.MediaExtractor.class.getDeclaredMethod(
                "setDataSource",android.media.MediaDataSource.class);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    int count=mediaExtractorSourceCalls.incrementAndGet();
                    try {
                        Object source=chain.getArg(0);
                        String category="OTHER_SOURCE";
                        if (source==null) category="NULL_SOURCE";
                        else if (expectedClasses[0].equals(source.getClass().getName()))
                            category="CANDIDATE_0";
                        else if (expectedClasses[1].equals(source.getClass().getName()))
                            category="CANDIDATE_1";
                        STAGE_B_AUDIO.onExtractorSource(
                            "CANDIDATE_0".equals(category) ? 0
                                : "CANDIDATE_1".equals(category) ? 1 : -1);
                        if ("CANDIDATE_0".equals(category) || "CANDIDATE_1".equals(category))
                            rememberMediaExtractorSource(source);
                        if (count<=8) {
                            emit("MEDIA_EXTRACTOR_SOURCE","MEDIA_EXTRACTOR",category);
                            emit("MEDIA_EXTRACTOR_CALL","MEDIA_EXTRACTOR","ENTER");
                        }
                    } catch (Throwable ignored) { }
                    Object result;
                    try {
                        result=chain.proceed(); // exactly one unmodified original call
                    } catch (Throwable problem) {
                        try {
                            if (count<=8)
                                emit("MEDIA_EXTRACTOR_CALL","MEDIA_EXTRACTOR","THROW");
                        } catch (Throwable ignored) { }
                        throw problem;
                    }
                    try {
                        if (count<=8)
                            emit("MEDIA_EXTRACTOR_CALL","MEDIA_EXTRACTOR","RETURN");
                    } catch (Throwable ignored) { }
                    return result;
                });
            registered=true;
        } catch (Throwable ignored) { }
        mediaExtractorSourceHookReady=registered;
        emit("MEDIA_EXTRACTOR_HOOK","MEDIA_EXTRACTOR",
            registered ? "REGISTERED":"NO_HOOK");
    }

    /**
     * Exactly the two DTO getters identified in the original 2025.10.4 DEX.
     * Their invocation is evidence of a file-info/download-info path ONLY,
     * not of the current audible song, album, edition or authorized replacement.
     * Returned objects, link Strings and network values are NEVER inspected.
     */
    private synchronized void installExactNativeSourceDtoWitness(ClassLoader loader) {
        if (loader == null || !PACKAGE.equals(Application.getProcessName())) return;
        if (!exactFileInfoGetterWitnessReady) {
            try {
                Class<?> dto = Class.forName(
                    "com.yandex.music.shared.player.content.remote.fileinfo.GetFileInfoDto",
                    false, loader);
                Method getter = dto.getDeclaredMethod("if");
                getter.setAccessible(true);
                hook(getter).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed(); // unmodified original once
                        try { if (result != null) STAGE_B_AUDIO.onFileInfoResult(); }
                        catch (Throwable ignored) { }
                        return result;
                    });
                exactFileInfoGetterWitnessReady = true;
                emit("AUDIO_FILEINFO_HOOK", "FILEINFO_DTO", "REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_FILEINFO_HOOK", "FILEINFO_DTO", "NO_HOOK");
            }
        }
        if (!exactDirectDownloadGetterWitnessReady) {
            try {
                Class<?> dto = Class.forName(
                    "com.yandex.music.shared.player.content.remote.downloadinfo.DownloadInfoDto",
                    false, loader);
                Method getter = dto.getDeclaredMethod("case");
                getter.setAccessible(true);
                hook(getter).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed(); // unmodified original once
                        try {
                            if (result instanceof String)
                                STAGE_B_AUDIO.onDirectDownloadInfoResult();
                        } catch (Throwable ignored) { }
                        return result;
                    });
                exactDirectDownloadGetterWitnessReady = true;
                emit("AUDIO_DOWNLOADINFO_HOOK", "DOWNLOADINFO_DTO", "REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_DOWNLOADINFO_HOOK", "DOWNLOADINFO_DTO", "NO_HOOK");
            }
        }
    }

    /**
     * Verified in the issuer-pinned 2025.10.4 DEX: GetFileInfoDto ->
     * native fileinfo model -> native download descriptor -> own Exo source
     * factory -> RetryingBalancingDataSource. Observe only successful
     * factory/open/read categories, never inspect the DataSpec, URI,
     * buffers, headers, source objects, track IDs or account credentials.
     *
     * A source factory can also serve prefetch/offline downloads. None
     * of these events proves audible current-song playback or grants an
     * alternate source. The real Yandex path executes unmodified.
     */

    /**
     * Read-only identity bridge from the app's native Track FlowCollector to
     * the main LtCa -> Exo descriptor path. Values and fields are never read.
     * Every intercepted vendor method is called exactly once, unchanged.
     */
    private static String dexDescriptorForClass(Class<?> type) {
        if(type.isArray())return type.getName().replace('.','/');
        if(type==void.class)return "V";
        if(type==boolean.class)return "Z";
        if(type==byte.class)return "B";
        if(type==char.class)return "C";
        if(type==short.class)return "S";
        if(type==int.class)return "I";
        if(type==long.class)return "J";
        if(type==float.class)return "F";
        if(type==double.class)return "D";
        return "L"+type.getName().replace('.','/')+";";
    }

    private static String dexDescriptorForMethod(java.lang.reflect.Method method) {
        StringBuilder out=new StringBuilder("(");
        for(Class<?> parameter:method.getParameterTypes())
            out.append(dexDescriptorForClass(parameter));
        return out.append(')').append(dexDescriptorForClass(method.getReturnType())).toString();
    }

    private static String binaryNameForDexClass(String descriptor) {
        if(descriptor==null || !descriptor.matches("L[A-Za-z0-9_/$]+;"))
            throw new IllegalArgumentException("PRIVATE_CREATOR_CLASS_DESCRIPTOR");
        return descriptor.substring(1,descriptor.length()-1).replace('/','.');
    }

    private void installNativeTcaCreatorScopeHook(ClassLoader loader) {
        if(nativeTcaCreatorHookAttempted)return;
        nativeTcaCreatorHookAttempted=true;
        if(loader==null)return;
        try {
            Class<?> target=Class.forName(
                "pro.celikom.a1exitwitness.PrivateTcaTrackCreatorTarget",
                false,ExitCallsiteWitness.class.getClassLoader());
            java.lang.reflect.Method ownerGetter=target.getDeclaredMethod("creatorOwnerDescriptor");
            java.lang.reflect.Method nameGetter=target.getDeclaredMethod("creatorMethodName");
            java.lang.reflect.Method descriptorGetter=target.getDeclaredMethod("creatorMethodDescriptor");
            java.lang.reflect.Method fieldOwnerGetter=target.getDeclaredMethod("trackFieldOwnerDescriptor");
            java.lang.reflect.Method fieldNameGetter=target.getDeclaredMethod("trackFieldName");
            java.lang.reflect.Method fieldTypeGetter=target.getDeclaredMethod("trackFieldDescriptor");
            java.lang.reflect.Method argIndexGetter=target.getDeclaredMethod("ownerArgumentIndex");
            ownerGetter.setAccessible(true);
            nameGetter.setAccessible(true);
            descriptorGetter.setAccessible(true);
            fieldOwnerGetter.setAccessible(true);
            fieldNameGetter.setAccessible(true);
            fieldTypeGetter.setAccessible(true);
            argIndexGetter.setAccessible(true);

            String creatorOwnerDescriptor=(String)ownerGetter.invoke(null);
            String creatorName=(String)nameGetter.invoke(null);
            String creatorDescriptor=(String)descriptorGetter.invoke(null);
            String trackFieldOwnerDescriptor=(String)fieldOwnerGetter.invoke(null);
            String trackFieldName=(String)fieldNameGetter.invoke(null);
            String trackFieldDescriptor=(String)fieldTypeGetter.invoke(null);
            int ownerArgumentIndex=((Integer)argIndexGetter.invoke(null)).intValue();

            Class<?> creatorOwner=Class.forName(
                binaryNameForDexClass(creatorOwnerDescriptor),false,loader);
            Class<?> trackFieldOwner=Class.forName(
                binaryNameForDexClass(trackFieldOwnerDescriptor),false,loader);
            if(!creatorName.matches("[A-Za-z_$][A-Za-z0-9_$]{0,180}")
                    || !trackFieldName.matches("[A-Za-z_$][A-Za-z0-9_$]{0,180}"))
                throw new NoSuchMethodException("PRIVATE_CREATOR_MEMBER_NAME");
            java.lang.reflect.Field trackField=trackFieldOwner.getDeclaredField(trackFieldName);
            if(java.lang.reflect.Modifier.isStatic(trackField.getModifiers())
                    || !dexDescriptorForClass(trackField.getType()).equals(trackFieldDescriptor))
                throw new NoSuchFieldException("PRIVATE_CREATOR_TRACK_FIELD_SHAPE");
            trackField.setAccessible(true);

            java.lang.reflect.Method creator=null;
            for(java.lang.reflect.Method candidate:creatorOwner.getDeclaredMethods()) {
                if(!candidate.getName().equals(creatorName)
                        || !dexDescriptorForMethod(candidate).equals(creatorDescriptor))
                    continue;
                if(creator!=null)throw new NoSuchMethodException("PRIVATE_CREATOR_METHOD_AMBIGUOUS");
                creator=candidate;
            }
            if(creator==null || java.lang.reflect.Modifier.isStatic(creator.getModifiers())
                    || java.lang.reflect.Modifier.isPrivate(creator.getModifiers()))
                throw new NoSuchMethodException("PRIVATE_CREATOR_METHOD_SHAPE");
            Class<?>[] parameters=creator.getParameterTypes();
            if(ownerArgumentIndex<0 || ownerArgumentIndex>=parameters.length
                    || parameters[ownerArgumentIndex]!=trackFieldOwner)
                throw new NoSuchMethodException("PRIVATE_CREATOR_OWNER_ARGUMENT_SHAPE");
            creator.setAccessible(true);
            nativeTcaCreatorTrackField=trackField;
            final int ownerArg=ownerArgumentIndex;
            hook(creator).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object ownerArgument=null;
                    try { ownerArgument=chain.getArg(ownerArg); }
                    catch(Throwable ignored) { }
                    boolean entered=false;
                    try {
                        STAGE_B_AUDIO.enterNativeTcaCreatorOwner(ownerArgument);
                        entered=true;
                    } catch(Throwable ignored) { }
                    try { return chain.proceed(); }
                    finally {
                        if(entered) {
                            try { STAGE_B_AUDIO.exitNativeTcaCreatorOwner(); }
                            catch(Throwable ignored) { }
                        }
                    }
                });
            nativeTcaCreatorHookReady=true;
            emit("AUDIO_NATIVE_TCA_CREATOR_HOOK","TRACK_CREATOR","REGISTERED");
        } catch(Throwable ignored) {
            nativeTcaCreatorTrackField=null;
            emit("AUDIO_NATIVE_TCA_CREATOR_HOOK","TRACK_CREATOR","NO_HOOK");
        }
    }


    /**
     * Original FileInfoApi/DownloadInfoApi are abstract Retrofit interfaces.
     * Their Java proxy classes are generated dynamically and are not a
     * dependable Xposed target. Instead, intercept the concrete original
     * InvocationHandler.invoke(Object,Method,Object[]) backing exactly
     * publisher-created Retrofit proxies. The vendor invoke executes once.
     *
     * An exact (handler instance + signed annotated interface method) pair
     * is required, so another service sharing the generated handler class
     * cannot claim a trackId. Never inspect/log credentials or request data.
     */
    private static final class IssuerTrackProxyLink {
        final java.lang.ref.WeakReference<Object> handler;
        final Method exactApiMethod;
        final int trackArgumentIndex;
        final boolean originalFileInfoApi;
        IssuerTrackProxyLink(Object object,Method method,int index,
                boolean originalFileInfoApi) {
            handler=new java.lang.ref.WeakReference<>(object);
            exactApiMethod=method;
            trackArgumentIndex=index;
            this.originalFileInfoApi=originalFileInfoApi;
        }
    }
    private final java.util.ArrayList<IssuerTrackProxyLink> issuerTrackProxyLinks=
        new java.util.ArrayList<>();

    private final FileInfoCallResponseCorrelation fckFileInfoCallResponseCorrelation =
        new FileInfoCallResponseCorrelation();

    private synchronized void rememberFileInfoCallRequest(Object call,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if(call==null || request==null)return;
        // Only exact Retrofit Call instances from the bounded delegate chain are accepted.
        for(Object delegate:FckOkHttpCallContract.callDelegateInstances(call)) {
            if(delegate!=null)
                fckFileInfoCallResponseCorrelation.rememberRetrofitCall(delegate,request);
        }
    }

    private synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            fileInfoRequestForCall(Object call) {
        return fckFileInfoCallResponseCorrelation.requestForRetrofitCall(call);
    }

    private synchronized void rememberFileInfoResponseRequest(Object response,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        fckFileInfoCallResponseCorrelation.rememberResponse(response,request);
    }

    private synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            fileInfoRequestForResponse(Object response) {
        return fckFileInfoCallResponseCorrelation.requestForResponse(response);
    }

    private void emitIssuerProxyInspection(
            PublisherTrackIdProxyContract.Inspection inspection) {
        if (inspection == null) return;
        for (String name : inspection.directInterfaceNames) {
            NativeTrackIdBetaPolicy.recordProxyShape("INTERFACE_DIRECT", name);
            emit("ISSUER_PROXY_INTERFACE", "DIRECT",
                safeDiagnosticToken(name.toUpperCase(java.util.Locale.ROOT)));
        }
        for (PublisherTrackIdProxyContract.AnnotatedParameter parameter
                : inspection.annotatedParameters) {
            String methodDetail = parameter.declaringInterfaceName + "#"
                + parameter.methodName;
            String annotationDetail = parameter.annotationValue + "_"
                + parameter.parameterTypeName;
            NativeTrackIdBetaPolicy.recordProxyShape(
                parameter.inherited ? "METHOD_INHERITED" : "METHOD_DECLARED",
                methodDetail);
            NativeTrackIdBetaPolicy.recordProxyShape(
                "ANNOTATION_" + parameter.annotationKind, annotationDetail);
            NativeTrackIdBetaPolicy.recordProxyShape(
                "METHOD_DECLARING_LOADER", parameter.declaringLoaderName);
            emit("ISSUER_PROXY_METHOD",
                parameter.inherited ? "INHERITED" : "DECLARED",
                safeDiagnosticToken(methodDetail.toUpperCase(java.util.Locale.ROOT)));
            emit("ISSUER_PROXY_ANNOTATION", parameter.annotationKind,
                safeDiagnosticToken(annotationDetail.toUpperCase(java.util.Locale.ROOT)));
            emit("ISSUER_PROXY_METHOD_LOADER", "DECLARING",
                safeDiagnosticToken(parameter.declaringLoaderName
                    .toUpperCase(java.util.Locale.ROOT)));
        }
        emit("ISSUER_PROXY_CLASSLOADER", "REQUESTED",
            safeDiagnosticToken(inspection.requestedProxyLoaderName
                .toUpperCase(java.util.Locale.ROOT)));
        emit("ISSUER_PROXY_CLASSLOADER", "PROXY_CLASS",
            safeDiagnosticToken(inspection.proxyClassLoaderName
                .toUpperCase(java.util.Locale.ROOT)));
        emit("ISSUER_PROXY_CLASSLOADER", "API_INTERFACE",
            safeDiagnosticToken(inspection.apiClassLoaderName
                .toUpperCase(java.util.Locale.ROOT)));
        NativeTrackIdBetaPolicy.recordProxyShape(
            "CLASSLOADER_REQUESTED", inspection.requestedProxyLoaderName);
        NativeTrackIdBetaPolicy.recordProxyShape(
            "CLASSLOADER_PROXY", inspection.proxyClassLoaderName);
        NativeTrackIdBetaPolicy.recordProxyShape(
            "CLASSLOADER_API", inspection.apiClassLoaderName);
        NativeTrackIdBetaPolicy.recordProxyShape(
            "LOADER_REQUESTED_TO_PROXY",
            inspection.proxyLoaderMatchesRequested ? "MATCH" : "DIFFERENT");
        NativeTrackIdBetaPolicy.recordProxyShape(
            "LOADER_REQUESTED_TO_API",
            inspection.apiLoaderMatchesRequested ? "MATCH" : "DIFFERENT");
        NativeTrackIdBetaPolicy.recordProxyShape(
            "LOADER_API_TO_PROXY",
            inspection.apiLoaderMatchesProxy ? "MATCH" : "DIFFERENT");
        NativeTrackIdBetaPolicy.recordProxyShape(
            "API_ROOT_IMPLEMENTED", inspection.apiImplemented ? "MATCH" : "DIFFERENT");
        NativeTrackIdBetaPolicy.recordProxyShape(
            "REQUESTED_INTERFACE_SET",
            inspection.proxyInterfacesMatchRequested ? "MATCH" : "DIFFERENT");
        String selectionStatus = inspection.method != null ? "SELECTED"
            : inspection.ambiguous ? "AMBIGUOUS"
            : inspection.unsupportedTrackIdParameter ? "UNSUPPORTED_TRACKID_TYPE"
            : !inspection.metadataComplete ? "METADATA_INCOMPLETE"
            : "NO_EXACT_TRACKID_ANNOTATION";
        NativeTrackIdBetaPolicy.recordProxyShape("METHOD_SELECTION", selectionStatus);
        emit("ISSUER_PROXY_LOADER_RELATION", "REQUESTED_TO_PROXY",
            inspection.proxyLoaderMatchesRequested ? "MATCH" : "DIFFERENT");
        emit("ISSUER_PROXY_LOADER_RELATION", "REQUESTED_TO_API",
            inspection.apiLoaderMatchesRequested ? "MATCH" : "DIFFERENT");
        emit("ISSUER_PROXY_LOADER_RELATION", "API_TO_PROXY",
            inspection.apiLoaderMatchesProxy ? "MATCH" : "DIFFERENT");
        emit("ISSUER_PROXY_INTERFACE_CHECK", "API_ROOT",
            inspection.apiImplemented ? "MATCH" : "DIFFERENT");
        emit("ISSUER_PROXY_INTERFACE_CHECK", "REQUESTED_SET",
            inspection.proxyInterfacesMatchRequested ? "MATCH" : "DIFFERENT");
    }

    private synchronized void hookConcretePublisherTrackIdProxy(
            Object originalProxy, Class<?> issuerApi,
            ClassLoader requestedProxyLoader, Class<?>[] requestedInterfaces) {
        if (originalProxy == null || issuerApi == null
                || !issuerApi.isInstance(originalProxy)
                || !java.lang.reflect.Proxy.isProxyClass(originalProxy.getClass()))
            return;

        PublisherTrackIdProxyContract.Inspection inspection =
            PublisherTrackIdProxyContract.inspect(
                originalProxy, issuerApi, requestedProxyLoader, requestedInterfaces);
        emitIssuerProxyInspection(inspection);
        if (inspection == null || !inspection.apiImplemented
                || !inspection.proxyInterfacesMatchRequested
                || !inspection.metadataComplete || inspection.ambiguous
                || inspection.unsupportedTrackIdParameter
                || inspection.method == null) return;

        Method publisherMethod = inspection.method;
        int selectedIndex = inspection.trackArgumentIndex;
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.ISSUER_METHOD_SELECTED);
        final Object handler;
        final Method concrete;
        try {
            handler = java.lang.reflect.Proxy.getInvocationHandler(originalProxy);
            if ("com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi"
                    .equals(issuerApi.getName())) {
                ClassLoader handlerLoader = handler.getClass().getClassLoader();
                ClassLoader returnLoader = publisherMethod.getReturnType().getClassLoader();
                ClassLoader apiLoader = issuerApi.getClassLoader();
                // Do not stop after the first successful registration. A split
                // or child loader can resolve a different retrofit2.Response
                // class from the one that actually constructs the network result.
                installFckFileInfoResponseWitness(handlerLoader, "RETROFIT_HANDLER_LOADER");
                if (returnLoader != handlerLoader)
                    installFckFileInfoResponseWitness(returnLoader, "RETROFIT_CALL_LOADER");
                if (apiLoader != handlerLoader && apiLoader != returnLoader)
                    installFckFileInfoResponseWitness(apiLoader, "RETROFIT_API_LOADER");
                if (requestedProxyLoader != handlerLoader
                        && requestedProxyLoader != returnLoader
                        && requestedProxyLoader != apiLoader)
                    installFckFileInfoResponseWitness(requestedProxyLoader, "RETROFIT_PROXY_LOADER");
            }
            concrete = handler.getClass().getMethod("invoke",
                Object.class, Method.class, Object[].class);
            if (java.lang.reflect.Modifier.isStatic(concrete.getModifiers())
                    || java.lang.reflect.Modifier.isAbstract(concrete.getModifiers()))
                return;
            concrete.setAccessible(true);
        } catch (Throwable ignored) {
            return;
        }
        // A new instance may reuse the same Retrofit handler class and hook.
        for (int i = issuerTrackProxyLinks.size() - 1; i >= 0; i--) {
            IssuerTrackProxyLink old = issuerTrackProxyLinks.get(i);
            Object previous = old.handler.get();
            if (previous == null) issuerTrackProxyLinks.remove(i);
            else if (previous == handler && old.exactApiMethod.equals(publisherMethod))
                return;
        }
        if (issuerTrackProxyLinks.size() >= 48) return;
        IssuerTrackProxyLink link = new IssuerTrackProxyLink(
            handler, publisherMethod, selectedIndex,
            "com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi"
                .equals(issuerApi.getName()));
        issuerTrackProxyLinks.add(link);
        if (!issuerTrackIdProxyMethods.add(concrete)) return;
        try {
            hook(concrete).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    boolean fileInfoCall = false;
                    NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request fileInfoRequest=null;
                    try {
                        Object receiver = chain.getThisObject();
                        Object invoked = chain.getArg(1);
                        Object args = chain.getArg(2);
                        if (invoked instanceof Method && args instanceof Object[]) {
                            NativeCurrentSong.Snapshot fileInfoObservedSong=
                                CURRENT_CUSTOMER_SONG.snapshot();
                            synchronized (ExitCallsiteWitness.this) {
                                for (IssuerTrackProxyLink known : issuerTrackProxyLinks) {
                                    if (known.handler.get() != receiver
                                            || !known.exactApiMethod.equals(invoked))
                                        continue;
                                    NativeTrackIdBetaPolicy.mark(
                                        NativeTrackIdBetaPolicy.Step.ISSUER_HANDLER_INVOKE);
                                    Object[] values = (Object[]) args;
                                    if (known.trackArgumentIndex >= 0
                                            && values.length > known.trackArgumentIndex) {
                                        NativeTrackIdBetaPolicy.mark(
                                            NativeTrackIdBetaPolicy.Step.ISSUER_HANDLER_ARGS_PRESENT);
                                        // Keep the accepted Stage B issuer witness on
                                        // the ORIGINAL signed proxy event; status
                                        // correlation must not suppress audio evidence.
                                        Object issuerTrackId=values[known.trackArgumentIndex];
                                        emitPublicTrackIdCandidate("FILEINFO_API_ARGUMENT","trackId",
                                            issuerTrackId,known.originalFileInfoApi
                                                ?"ORIGINAL_FILEINFO_API":"OTHER_ISSUER_API",
                                            null,null,null,fileInfoObservedSong);
                                        STAGE_B_AUDIO.onPublisherAnnotatedTrackId(issuerTrackId);
                                        if (known.originalFileInfoApi) {
                                            String idbIssuerStatus=
                                                STAGE_B_AUDIO.recordA1513IdBIssuerEvidence(issuerTrackId);
                                            emitA1513IdBDiagnostic("A1_513_IDB_ISSUER_EVIDENCE",
                                                "status="+safeDiagnosticToken(idbIssuerStatus)
                                                +";id="+(issuerTrackId instanceof String
                                                    ?publicTrackIdDiagnosticText((String)issuerTrackId):"NONE"));
                                            recordA1512IssuerCandidate(issuerTrackId);
                                            reconcileA1512LateIdBForLiveCurrentSource();
                                            fileInfoCall = true;
                                            Object signedTrackId=issuerTrackId;
                                            // MAINLINE-1 audio registration and grant warm-up
                                            // run BEFORE fallible MediaItem/status correlation.
                                            // A missing producer frame must not prevent sound.
                                            boolean trackIdRecorded=
                                                rememberPlaybackFileInfoRequestTrackId(signedTrackId);
                                            if(trackIdRecorded) {
                                                NativeTrackIdBetaPolicy.mark(
                                                    NativeTrackIdBetaPolicy.Step.FILEINFO_REQUEST_PREFETCH_CALL);
                                                NativeOwnerControlPlane prefetchOwner=nativeOwnerControl;
                                                if(prefetchOwner!=null)
                                                    prefetchOwner.warmFileInfoGrantFromPublisherTrackId(
                                                        String.valueOf(signedTrackId));
                                                else
                                                    NativeTrackIdBetaPolicy.mark(
                                                        NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_OWNER_MISSING);
                                            }
                                            try {
                                                fileInfoRequest=rememberFileInfoRequestTrackId(signedTrackId);
                                            } catch(Throwable statusUnavailable) {
                                                // Status is fail-closed; original audio stays alive.
                                                emit("CUSTOMER_CURRENT_SONG","FILEINFO_CAPTURE",
                                                    "UI_WITNESS_UNAVAILABLE");
                                            }
                                            int requestCount =
                                                fckFileInfoRequestEvents.incrementAndGet();
                                            if (requestCount <= 32)
                                                emit("AUDIO_FCK_REQUEST", "FILE_INFO_API",
                                                    trackIdRecorded ? "TRACK_ID_RECORDED"
                                                        : "TRACK_ID_UNAVAILABLE");
                                        }
                                        // BETA34: preserve the original publisher codec request.
                                        // BETA32's request-only MP3 override did not produce an observed
                                        // MPEG decoder configuration in the fresh phone TXT, and the
                                        // owner reported Yandex refusing to play «Ау». The helper is
                                        // deliberately fail-closed until codec and source are aligned.
                                        NativeOwnerControlPlane owner=nativeOwnerControl;
                                        if (NativeIssuerCodecPreference
                                                .preferMp3ForOwnedFileInfo(
                                                    known.exactApiMethod,values,
                                                    known.trackArgumentIndex,
                                                    owner!=null&&owner.enabled(),
                                                    known.originalFileInfoApi))
                                            NativeTrackIdBetaPolicy.mark(
                                                NativeTrackIdBetaPolicy.Step
                                                    .ISSUER_CODEC_MP3_REQUESTED);
                                    } else {
                                        NativeTrackIdBetaPolicy.mark(
                                            NativeTrackIdBetaPolicy.Step.ISSUER_HANDLER_ARGS_MISSING);
                                    }
                                    break;
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                        NativeTrackIdBetaPolicy.mark(
                            NativeTrackIdBetaPolicy.Step.ISSUER_PROCESSING_EXCEPTION);
                    }
                    boolean fileInfoRequestScopePushed =
                        fileInfoCall && fileInfoRequest != null;
                    if(fileInfoRequestScopePushed)
                        fckFileInfoCallResponseCorrelation.pushApiRequest(fileInfoRequest);
                    Object callResult;
                    try {
                        callResult = chain.proceed(); // original Retrofit handler ONCE
                    } finally {
                        if(fileInfoRequestScopePushed)
                            fckFileInfoCallResponseCorrelation.popApiRequest(fileInfoRequest);
                    }
                    if (fileInfoCall && callResult != null) {
                        try {
                            if(FckOkHttpCallContract.isRetrofitCallInstance(callResult)) {
                                rememberFileInfoCallRequest(callResult,fileInfoRequest);
                                installFckRetrofitCallResponseWitness(
                                    callResult, "RETROFIT_CALL_INSTANCE");
                                installFckOkHttpCallParseResponseWitness(
                                    callResult, "RETROFIT_CALL_INSTANCE");
                            }
                        } catch (Throwable ignored) { }
                    }
                    return callResult;
                });
        } catch (Throwable ignored) {
            issuerTrackIdProxyMethods.remove(concrete);
            issuerTrackProxyLinks.remove(link);
        }
    }

    /**
     * Independent API-102 reproduction of the F_ckCensor #120 response
     * boundary. The constructor hook is retained, with an additional
     * OkHttpCall.parseResponse return hook for runtimes that materialize the
     * Retrofit response through a different constructor/loader path.
     */
    private synchronized void installFckFileInfoResponseWitnessFromApi(ClassLoader appLoader) {
        if (appLoader == null || !fckResponsePinnedHost
                || !PACKAGE.equals(Application.getProcessName())) return;
        installFckCipherPassthroughHooks();
        // Match the competitor's app-loader entry point, but retain the
        // exact FileInfoApi and Retrofit Call loaders as independent candidates.
        installFckFileInfoResponseWitness(appLoader, "RETROFIT_APP_LOADER");
        try {
            Class<?> fileApi = Class.forName(
                "com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi",
                false, appLoader);
            ClassLoader apiLoader = fileApi.getClassLoader();
            if (apiLoader != appLoader)
                installFckFileInfoResponseWitness(apiLoader, "RETROFIT_API_LOADER");
            for (Method method : fileApi.getDeclaredMethods()) {
                Class<?> returnType = method.getReturnType();
                if ("retrofit2.Call".equals(returnType.getName()))
                    installFckFileInfoResponseWitness(
                        returnType.getClassLoader(), "RETROFIT_CALL_LOADER");
            }
        } catch (Throwable unavailable) {
            // Concrete proxy/handler loaders are retried when the API proxy is created.
        }
    }

    private synchronized void installFckCipherPassthroughHooks() {
        if(fckCipherHooksReady)return;
        for(Method method:javax.crypto.Cipher.class.getDeclaredMethods()) {
            String name=method.getName();
            Class<?>[] parameterTypes=method.getParameterTypes();
            if("init".equals(name) && parameterTypes.length>=2
                    && java.security.Key.class.isAssignableFrom(parameterTypes[1])) {
                if(fckCipherHookedMethods.contains(method))continue;
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result=chain.proceed();
                            try {
                                Object rawKey=chain.getArg(1);
                                Object receiver=chain.getThisObject();
                                if(receiver instanceof javax.crypto.Cipher
                                        && rawKey instanceof java.security.Key) {
                                    byte[] encoded=((java.security.Key)rawKey).getEncoded();
                                    javax.crypto.Cipher cipher=(javax.crypto.Cipher)receiver;
                                    if(CelikoCipherPassthrough.isMarkerKey(encoded)) {
                                        FCK_PASSTHROUGH_CIPHERS.put(cipher,Boolean.TRUE);
                                        fckCipherMarkerInitEvents.incrementAndGet();
                                        FileInfoPlaybackCorrelation.Binding binding =
                                            FILEINFO_CORRELATION.bindCipher(cipher);
                                        emitPlaybackCorrelation(binding.correlationId,
                                            "CIPHER_MARKER_INIT",binding.status);
                                    } else {
                                        FCK_PASSTHROUGH_CIPHERS.remove(cipher);
                                        FILEINFO_CORRELATION.clearCipher(cipher);
                                    }
                                }
                            } catch(Throwable ignored) { }
                            return result;
                        });
                    fckCipherHookedMethods.add(method);
                    fckCipherInitHooksRegistered.incrementAndGet();
                } catch(Throwable ignored) { }
            } else if((("update".equals(name) && parameterTypes.length>0)
                    || "doFinal".equals(name))
                    && (method.getReturnType()==byte[].class
                        || method.getReturnType()==int.class)) {
                if(fckCipherHookedMethods.contains(method))continue;
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object receiver=chain.getThisObject();
                            if(!(receiver instanceof javax.crypto.Cipher)
                                    || !Boolean.TRUE.equals(FCK_PASSTHROUGH_CIPHERS.get(
                                        (javax.crypto.Cipher)receiver)))
                                return chain.proceed();
                            Object[] arguments=new Object[parameterTypes.length];
                            for(int i=0;i<parameterTypes.length;i++)
                                arguments[i]=chain.getArg(i);
                            Object pass=CelikoCipherPassthrough.tryPassThrough(
                                name,method.getReturnType(),parameterTypes,arguments);
                            if(pass!=null) {
                                fckCipherPassThroughCalls.incrementAndGet();
                                FileInfoPlaybackCorrelation.Binding binding =
                                    FILEINFO_CORRELATION.noteCipherPassThrough(
                                        (javax.crypto.Cipher)receiver);
                                if("FIRST".equals(binding.status))
                                    emitPlaybackCorrelation(binding.correlationId,
                                        "CIPHER_PASSTHROUGH","FIRST");
                                return pass;
                            }
                            fckCipherUnsupportedCalls.incrementAndGet();
                            return chain.proceed();
                        });
                    fckCipherHookedMethods.add(method);
                    fckCipherTransformHooksRegistered.incrementAndGet();
                } catch(Throwable ignored) { }
            }
        }
        fckCipherHooksReady=fckCipherInitHooksRegistered.get()>0
            && fckCipherTransformHooksRegistered.get()>0;
        emit("AUDIO_FCK_CIPHER_HOOK","INIT",
            fckCipherInitHooksRegistered.get()>0?"REGISTERED":"NO_HOOK");
        emit("AUDIO_FCK_CIPHER_HOOK","UPDATE_DOFINAL",
            fckCipherTransformHooksRegistered.get()>0?"REGISTERED":"NO_HOOK");
    }

    private synchronized void installFckFileInfoResponseWitness(
            ClassLoader loader, String loaderOrigin) {
        if (loader == null || !fckResponsePinnedHost
                || !PACKAGE.equals(Application.getProcessName())) return;
        installFckOkHttpCallFactoryWitness(loader,loaderOrigin);
        final Class<?> response;
        try {
            response = Class.forName("retrofit2.Response", false, loader);
        } catch (ClassNotFoundException missing) {
            emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin, "RESPONSE_CLASS_MISSING");
            return;
        } catch (Throwable unavailable) {
            emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin, "CLASS_LOOKUP_FAILED");
            return;
        }
        // A loader may resolve the same parent-defined class as another
        // candidate. Hook each distinct Response class exactly once.
        for (Class<?> hooked : fckResponseHookedClasses)
            if (hooked == response) return;
        installFckResponseBodyGetterWitness(response, loaderOrigin);
        List<Constructor<?>> candidates =
            FckResponseConstructorContract.matchingConstructors(response);
        if (candidates.isEmpty()) {
            emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin, "NO_MATCHING_CONSTRUCTOR");
            return;
        }
        boolean registered = false;
        for (Constructor<?> candidate : candidates) {
            try {
                candidate.setAccessible(true);
                hook(candidate).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object rawResponse = null;
                        Object body = null;
                        Object fallbackBody = null;
                        String rawText = null;
                        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exactRequest = null;
                        try {
                            for (int i = 0; i < candidate.getParameterCount(); i++) {
                                Object argument = chain.getArg(i);
                                if (argument == null) continue;
                                boolean dtoCandidate =
                                    CelikoFileInfoResponsePatcher.hasFileInfoCandidate(argument);
                                String candidateText = dtoCandidate
                                    ? null : fckRawResponseUrlText(argument);
                                if (candidateText != null && isFckFileInfoUrl(candidateText)) {
                                    rawResponse = argument;
                                    rawText = candidateText;
                                    continue;
                                }
                                if (dtoCandidate) {
                                    body = argument;
                                    continue;
                                }
                                String argumentClass = argument.getClass().getName();
                                if (fallbackBody == null
                                        && !isOkHttpResponseBody(argument)
                                        && !argumentClass.startsWith("okhttp3.")
                                        && !argumentClass.startsWith("java.")
                                        && !argumentClass.startsWith("android.")
                                        && !argumentClass.startsWith("kotlin.")) {
                                    fallbackBody = argument;
                                }
                            }
                            if (rawText != null) {
                                if (body == null) body = fallbackBody;
                                exactRequest = fileInfoRequestForResponse(rawResponse);
                                processFckFileInfoResponse(rawResponse, body, rawText,
                                    "RESPONSE_CONSTRUCTOR",exactRequest);
                            }
                        } catch (Throwable ignored) {
                            // Best-effort response replacement must never throw through Retrofit.
                        }
                        // The original constructor is invoked exactly once, outside the
                        // best-effort diagnostic/patch block.
                        Object retrofitResponse=chain.proceed();
                        Object responseInstance=retrofitResponse!=null
                            ?retrofitResponse:chain.getThisObject();
                        if(responseInstance!=null && exactRequest!=null) {
                            try {
                                rememberFileInfoResponseRequest(responseInstance,exactRequest);
                            } catch(Throwable ignored) { }
                        }
                        return retrofitResponse;
                    });
                registered = true;
            } catch (Throwable ignored) {
                // A failed constructor does not prevent another declared constructor from registering.
            }
        }
        if (registered) {
            fckResponseHookedClasses.add(response);
            fckResponseConstructorHookReady = true;
            emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin, "REGISTERED");
        } else {
            emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin, "HOOK_REGISTRATION_FAILED");
        }
    }

    private synchronized void installFckResponseBodyGetterWitness(
            Class<?> responseClass, String loaderOrigin) {
        if (responseClass == null) return;
        boolean registered = false;
        for (Method method : FckResponseBodyContract.matchingBodyMethods(responseClass)) {
            if (fckResponseBodyGetterHookedMethods.contains(method)) {
                registered = true;
                continue;
            }
            try {
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object body = chain.proceed();
                        int calls = fckResponseBodyGetterCalls.incrementAndGet();
                        if (calls <= 16) {
                            emit("AUDIO_FCK_RESPONSE_BODY_GETTER",
                                "RETROFIT_RESPONSE", body == null ? "NULL" : "BODY");
                        }
                        try {
                            Object response = chain.getThisObject();
                            Object raw = fckRetrofitRawResponse(response);
                            String rawText = fckRawResponseUrlText(raw);
                            if (isFckFileInfoUrl(rawText))
                                processFckFileInfoResponse(raw, body, rawText,
                                    "RESPONSE_BODY_GETTER",
                                    fileInfoRequestForResponse(response));
                        } catch (Throwable ignored) { }
                        return body;
                    });
                fckResponseBodyGetterHookedMethods.add(method);
                registered = true;
            } catch (Throwable ignored) {
                // Constructor and concrete Call hooks remain independent fallbacks.
            }
        }
        if (registered) {
            fckResponseBodyGetterHookReady = true;
            emit("AUDIO_FCK_RESPONSE_BODY_HOOK", loaderOrigin, "REGISTERED");
        } else {
            emit("AUDIO_FCK_RESPONSE_BODY_HOOK", loaderOrigin, "NO_MATCHING_METHOD");
        }
    }

    /**
     * Retrofit's proxy returns a Call before OkHttp creates its raw Call.
     * Scope the exact Request around the later Retrofit enqueue/execute call,
     * because OkHttpClient.newCall() is normally invoked from that lifecycle.
     */
    private synchronized void installFckRetrofitCallResponseWitness(
            Object callInstance,String loaderOrigin) {
        if(callInstance==null || !FckOkHttpCallContract.isRetrofitCallInstance(callInstance))
            return;
        boolean enqueueRegistered=false;
        boolean executeRegistered=false;
        for(Object candidate:FckOkHttpCallContract.callDelegateInstances(callInstance)) {
            for(Method method:
                    FckOkHttpCallContract.matchingRetrofitEnqueueMethodsForInstance(candidate)) {
                if(fckRetrofitEnqueueHookedMethods.contains(method)) {
                    enqueueRegistered=true;
                    continue;
                }
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object exactCall=chain.getThisObject();
                            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
                                fileInfoRequestForCall(exactCall);
                            boolean pushed=request!=null;
                            if(pushed)fckFileInfoCallResponseCorrelation.pushApiRequest(request);
                            try {
                                return chain.proceed();
                            } finally {
                                if(pushed)fckFileInfoCallResponseCorrelation.popApiRequest(request);
                            }
                        });
                    fckRetrofitEnqueueHookedMethods.add(method);
                    enqueueRegistered=true;
                } catch(Throwable ignored) { }
            }
            for(Method method:
                    FckOkHttpCallContract.matchingRetrofitExecuteMethodsForInstance(candidate)) {
                if(fckRetrofitExecuteHookedMethods.contains(method)) {
                    executeRegistered=true;
                    continue;
                }
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object exactCall=chain.getThisObject();
                            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
                                fileInfoRequestForCall(exactCall);
                            boolean pushed=request!=null;
                            if(pushed)fckFileInfoCallResponseCorrelation.pushApiRequest(request);
                            try {
                                return chain.proceed();
                            } finally {
                                if(pushed)fckFileInfoCallResponseCorrelation.popApiRequest(request);
                            }
                        });
                    fckRetrofitExecuteHookedMethods.add(method);
                    executeRegistered=true;
                } catch(Throwable ignored) { }
            }
        }
        if(enqueueRegistered)
            emit("AUDIO_FCK_RETROFIT_ENQUEUE_HOOK",loaderOrigin,"REGISTERED");
        if(executeRegistered)
            emit("AUDIO_FCK_RETROFIT_EXECUTE_HOOK",loaderOrigin,"REGISTERED");
        if(!enqueueRegistered && !executeRegistered)
            emit("AUDIO_FCK_RETROFIT_CALL_HOOK",loaderOrigin,"NO_MATCHING_METHOD");
    }

    /**
     * Capture the exact OkHttp Call created while the exact Retrofit Call is executing.
     * The short-lived ThreadLocal is pushed around Retrofit enqueue/execute only;
     * Call -> Response identity is retained weakly across callback threads.
     */
    private synchronized void installFckOkHttpCallFactoryWitness(
            ClassLoader loader,String loaderOrigin) {
        if(loader==null || !fckResponsePinnedHost
                || !PACKAGE.equals(Application.getProcessName()))return;
        final Class<?> clientClass;
        try {
            clientClass=Class.forName("okhttp3.OkHttpClient",false,loader);
        } catch(Throwable unavailable) {
            emit("AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK",loaderOrigin,"CLIENT_CLASS_UNAVAILABLE");
            return;
        }
        List<Method> candidates=
            FckOkHttpCallContract.matchingOkHttpCallFactoryMethods(clientClass);
        if(candidates.isEmpty()) {
            emit("AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK",loaderOrigin,"NO_MATCHING_METHOD");
            return;
        }
        boolean registered=false;
        for(Method method:candidates) {
            if(fckOkHttpCallFactoryHookedMethods.contains(method)) {
                registered=true;
                continue;
            }
            try {
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request scopedRequest =
                            fckFileInfoCallResponseCorrelation.currentApiRequest();
                        Object call=chain.proceed();
                        if(scopedRequest!=null && call!=null) {
                            try {
                                boolean remembered=
                                    fckFileInfoCallResponseCorrelation.rememberOkHttpCall(
                                        call,scopedRequest);
                                if(remembered) {
                                    fckOkHttpCallFactoryEvents.incrementAndGet();
                                    installFckOkHttpCallResponseWitness(call,loaderOrigin);
                                    emit("AUDIO_FCK_OKHTTP_CALL","FILEINFO","EXACT_CALL_CAPTURED");
                                } else {
                                    emit("AUDIO_FCK_OKHTTP_CALL","FILEINFO","CALL_IDENTITY_CONFLICT");
                                }
                            } catch(Throwable ignored) { }
                        }
                        return call;
                    });
                fckOkHttpCallFactoryHookedMethods.add(method);
                registered=true;
            } catch(Throwable ignored) {
                // A failed factory overload does not block another exact overload.
            }
        }
        if(registered) {
            fckOkHttpCallFactoryHookReady=true;
            emit("AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK",loaderOrigin,"REGISTERED");
        } else {
            emit("AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK",loaderOrigin,"HOOK_REGISTRATION_FAILED");
        }
    }

    private synchronized void installFckOkHttpCallResponseWitness(
            Object call,String loaderOrigin) {
        if(call==null)return;
        boolean enqueueRegistered=false;
        boolean responseRegistered=false;
        for(Method method:FckOkHttpCallContract.matchingOkHttpEnqueueMethodsForInstance(call)) {
            if(fckOkHttpEnqueueHookedMethods.contains(method)) {
                enqueueRegistered=true;
                continue;
            }
            try {
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            Object callback=chain.getArg(0);
                            if(callback!=null)
                                installFckOkHttpCallbackResponseWitness(callback,loaderOrigin);
                        } catch(Throwable ignored) { }
                        return chain.proceed();
                    });
                fckOkHttpEnqueueHookedMethods.add(method);
                enqueueRegistered=true;
            } catch(Throwable ignored) { }
        }
        for(Method method:FckOkHttpCallContract.matchingOkHttpExecuteMethodsForInstance(call)) {
            if(fckOkHttpExecuteHookedMethods.contains(method)) {
                responseRegistered=true;
                continue;
            }
            try {
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object exactCall=chain.getThisObject();
                        Object response=chain.proceed();
                        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exactRequest =
                            fckFileInfoCallResponseCorrelation.requestForOkHttpCall(exactCall);
                        if(response!=null && exactRequest!=null) {
                            try {
                                if(fckFileInfoCallResponseCorrelation.rememberResponse(
                                        response,exactRequest)) {
                                    fckOkHttpResponseLinkEvents.incrementAndGet();
                                    emit("AUDIO_FCK_OKHTTP_RESPONSE_TRACK","EXECUTE",
                                        "REQUEST_TRACK_MATCH");
                                } else {
                                    emit("AUDIO_FCK_OKHTTP_RESPONSE_TRACK","EXECUTE",
                                        "REQUEST_RESPONSE_CONFLICT");
                                }
                            } catch(Throwable ignored) { }
                        }
                        return response;
                    });
                fckOkHttpExecuteHookedMethods.add(method);
                responseRegistered=true;
            } catch(Throwable ignored) { }
        }
        if(enqueueRegistered)
            emit("AUDIO_FCK_OKHTTP_ENQUEUE_HOOK",loaderOrigin,"REGISTERED");
        if(responseRegistered) {
            fckOkHttpResponseHookReady=true;
            emit("AUDIO_FCK_OKHTTP_RESPONSE_HOOK",loaderOrigin,"REGISTERED");
        } else if(!enqueueRegistered) {
            emit("AUDIO_FCK_OKHTTP_RESPONSE_HOOK",loaderOrigin,"NO_MATCHING_METHOD");
        }
    }

    private synchronized void installFckOkHttpCallbackResponseWitness(
            Object callback,String loaderOrigin) {
        if(callback==null)return;
        boolean registered=false;
        for(Method method:
                FckOkHttpCallContract.matchingOkHttpCallbackResponseMethodsForInstance(callback)) {
            if(fckOkHttpCallbackResponseHookedMethods.contains(method)) {
                registered=true;
                continue;
            }
            try {
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object call=chain.getArg(0);
                        Object response=chain.getArg(1);
                        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exactRequest =
                            fckFileInfoCallResponseCorrelation.requestForOkHttpCall(call);
                        if(response!=null && exactRequest!=null) {
                            try {
                                if(fckFileInfoCallResponseCorrelation.rememberResponse(
                                        response,exactRequest)) {
                                    fckOkHttpResponseLinkEvents.incrementAndGet();
                                    emit("AUDIO_FCK_OKHTTP_RESPONSE_TRACK","ENQUEUE_CALLBACK",
                                        "REQUEST_TRACK_MATCH");
                                } else {
                                    emit("AUDIO_FCK_OKHTTP_RESPONSE_TRACK","ENQUEUE_CALLBACK",
                                        "REQUEST_RESPONSE_CONFLICT");
                                }
                            } catch(Throwable ignored) { }
                        }
                        return chain.proceed();
                    });
                fckOkHttpCallbackResponseHookedMethods.add(method);
                registered=true;
            } catch(Throwable ignored) { }
        }
        if(registered) {
            fckOkHttpResponseHookReady=true;
            emit("AUDIO_FCK_OKHTTP_CALLBACK_RESPONSE_HOOK",loaderOrigin,"REGISTERED");
            emit("AUDIO_FCK_OKHTTP_RESPONSE_HOOK",loaderOrigin,"REGISTERED");
        } else {
            emit("AUDIO_FCK_OKHTTP_CALLBACK_RESPONSE_HOOK",loaderOrigin,"NO_MATCHING_METHOD");
        }
    }

    /**
     * Retrofit's OkHttpCall.parseResponse returns the fully materialized
     * retrofit2.Response immediately before Call/Coroutine delivery. Hooking
     * this exact return boundary is a fallback for runtime builds where a
     * constructor hook registers but does not observe the response instance.
     */
    private synchronized void installFckOkHttpCallParseResponseWitness(
            Object callInstance, String loaderOrigin) {
        if (callInstance == null || !fckResponsePinnedHost
                || !PACKAGE.equals(Application.getProcessName())
                || !FckOkHttpCallContract.isRetrofitCallInstance(callInstance)) return;
        List<Method> candidates =
            FckOkHttpCallContract.matchingParseResponseMethodsForInstance(callInstance);
        if (candidates.isEmpty()) {
            emit("AUDIO_FCK_PARSE_RESPONSE_HOOK", loaderOrigin, "NO_MATCHING_METHOD");
            return;
        }
        boolean registered = false;
        for (Method method : candidates) {
            if (fckOkHttpParseResponseHookedMethods.contains(method)) {
                registered = true;
                continue;
            }
            try {
                // The actual parsed-response type is the authoritative loader
                // for Response; the returned Call may itself be an executor wrapper.
                ClassLoader responseLoader = method.getReturnType().getClassLoader();
                if (responseLoader != null)
                    installFckFileInfoResponseWitness(
                        responseLoader, "RETROFIT_CALL_INSTANCE");
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object callObject=chain.getThisObject();
                        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exactRequest=
                            fileInfoRequestForCall(callObject);
                        Object response = chain.proceed();
                        if(response!=null && exactRequest!=null)
                            rememberFileInfoResponseRequest(response,exactRequest);
                        int calls = fckOkHttpParseResponseCalls.incrementAndGet();
                        if (calls <= 16) {
                            emit("AUDIO_FCK_PARSE_RESPONSE", "RETROFIT_OKHTTP_CALL",
                                response == null ? "RETURNED_NULL" : "RETURNED_RESPONSE");
                        }
                        try {
                            processFckRetrofitResponseObject(response,
                                "RETROFIT_PARSE_RESPONSE");
                        } catch (Throwable ignored) { }
                        return response;
                    });
                fckOkHttpParseResponseHookedMethods.add(method);
                registered = true;
            } catch (Throwable ignored) {
                // A failed overload does not block another exact overload.
            }
        }
        if (registered) {
            fckOkHttpParseResponseHookReady = true;
            emit("AUDIO_FCK_PARSE_RESPONSE_HOOK", loaderOrigin, "REGISTERED");
        } else {
            emit("AUDIO_FCK_PARSE_RESPONSE_HOOK", loaderOrigin, "HOOK_REGISTRATION_FAILED");
        }
    }

    private static boolean isFckRawResponseType(Class<?> type) {
        if (type == null) return false;
        for (Class<?> current = type;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            if ("okhttp3.Response".equals(current.getName())) return true;
            for (Method method : current.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(method.getModifiers())
                        && method.getName().equals("request")
                        && method.getParameterCount() == 0
                        && !method.getReturnType().isPrimitive()) return true;
            }
        }
        return false;
    }

    private static Object fckRetrofitRawResponse(Object response) {
        if (response == null) return null;
        try {
            Object raw = response.getClass().getMethod("raw").invoke(response);
            if (raw != null) return raw;
        } catch (Throwable ignored) { }
        for (Class<?> current = response.getClass();
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(method.getModifiers())
                        || method.getParameterCount() != 0
                        || !isFckRawResponseType(method.getReturnType())) continue;
                try {
                    method.setAccessible(true);
                    Object raw = method.invoke(response);
                    if (raw != null) return raw;
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static Object fckRetrofitBody(Object response) {
        if (response == null) return null;
        Object fallback = null;
        for (Method method : FckResponseBodyContract.matchingBodyMethods(response.getClass())) {
            try {
                method.setAccessible(true);
                Object body = method.invoke(response);
                if (body != null
                        && CelikoFileInfoResponsePatcher.hasFileInfoCandidate(body))
                    return body;
                if (fallback == null) fallback = body;
            } catch (Throwable ignored) { }
        }
        return fallback;
    }

    private void processFckRetrofitResponseObject(Object response, String origin) {
        if (response == null) return;
        try {
            Object raw = fckRetrofitRawResponse(response);
            if (raw == null) return;
            Object body = fckRetrofitBody(response);
            String rawText = fckRawResponseUrlText(raw);
            if (isFckFileInfoUrl(rawText))
                processFckFileInfoResponse(raw,body,rawText,origin,
                    fileInfoRequestForResponse(response));
        } catch (Throwable ignored) {
            // Reflection failures preserve the original publisher response.
        }
    }

    private void processFckFileInfoResponse(
            Object rawResponse,Object body,String rawText,String origin,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exactRequest) {
        if (!isFckFileInfoUrl(rawText)) return;

        int count = fckFileInfoResponseEvents.incrementAndGet();
        String trackId = responseTrackId(rawText);
        String bodyCategory = body == null ? "BODY_NULL" : responseBodyCategory(body);
        boolean recent = exactRequest!=null && trackId!=null
            && trackId.equals(exactRequest.publisherTrackId);
        emitPublicTrackIdCandidate("FILEINFO_RESPONSE_URL","trackId",trackId,
            recent?"REQUEST_TRACK_MATCH":"REQUEST_TRACK_UNSEEN",
            null,null,null,CURRENT_CUSTOMER_SONG.snapshot());
        if(recent)
            emitFileInfoCorrelation(trackId,"FILEINFO_RESPONSE","REQUEST_TRACK_MATCH");
        else
            emitPlaybackCorrelation(null,"FILEINFO_RESPONSE",
                trackId==null?"TRACK_ID_ABSENT":"REQUEST_TRACK_UNSEEN");
        int responseCode = originalResponseHttpCode(rawResponse);
        // Audio and status are deliberately independent: the selected-session
        // strict join is for DISPLAY/STATUS only. MAINLINE-1 already played
        // signed MP3 via a recent ORIGINAL FileInfoApi track ID and 2xx DTO.
        boolean playbackRecent=trackId!=null
            && hasRecentPlaybackFileInfoRequestTrackId(trackId);
        boolean eligible = FckResponseConstructorContract.eligibleForAudioReplacement(
            trackId, playbackRecent, responseCode, bodyCategory);
        if(count<=32)emit("AUDIO_FCK_PLAYBACK_REQUEST","ORIGINAL_FILEINFO_API",
            playbackRecent?"MATCHED":"MISSING_OR_EXPIRED");
        PublisherFileInfoRevisionJoin.Context responseJoinContext=recent
            ?currentPublisherFileInfoRevisionJoinContext(exactRequest,CURRENT_CUSTOMER_SONG.snapshot())
            :null;
        // Restore the original accepted selected-source evidence independently.
        // Its result never gates a FileInfo DTO patch or UI identity.
        boolean originalSourceReconciled=eligible
            && STAGE_B_AUDIO.onAcceptedOriginalFileInfoResponseForAudio(trackId);
        if(count<=32)emit("AUDIO_FCK_ORIGINAL_SOURCE_WITNESS",
            "MAINLINE_1",originalSourceReconciled?"RECONCILED":"UNAVAILABLE");
        boolean joined=eligible && recent
            && STAGE_B_AUDIO.onConfirmedOriginalFileInfoResponse(
                exactRequest,trackId,responseJoinContext);
        // A1-341 owner diagnostic: bounded read-only per-response reasons, never a DTO patch gate.
        if(eligible && recent) {
            String lateSourceTrackId=NATIVE_RENDERER_EVIDENCE
                .refreshLatePublisherTrackIdEvidence();
            emit("CUSTOMER_NATIVE_ORIGINAL_SOURCE","LATE_SOURCE_TRACK_ID",
                lateSourceTrackId);
            emitFileInfoCorrelation(trackId,"ORIGINAL_SOURCE_ID_RELATION",
                STAGE_B_AUDIO.classifyConfirmedFileInfoCurrentSourceId(trackId));
            emitFileInfoCorrelation(trackId,"ORIGINAL_SOURCE_JOIN_REASON",
                joined?"JOINED":"STRICT_JOIN_UNAVAILABLE");
        }
        if(recent)
            emitFileInfoCorrelation(trackId,"ORIGINAL_SOURCE_JOIN",
                joined?"JOINED":"NOT_JOINED");

        if (count <= 32) {
            emit("AUDIO_FCK_RESPONSE", origin, bodyCategory);
            emit("AUDIO_FCK_RESPONSE", "HTTP_STATUS",
                responseCode >= 200 && responseCode < 300 ? "HTTP_2XX"
                    : responseCode < 0 ? "HTTP_UNKNOWN" : "HTTP_NON_2XX");
            emit("AUDIO_FCK_RESPONSE", "BODY_CLASS", responseBodyClassToken(body));
            emit("AUDIO_FCK_RESPONSE_TRACK", "RETROFIT_RESPONSE",
                trackId == null ? "TRACK_ID_ABSENT"
                    : recent ? "REQUEST_TRACKID_MATCH" : "REQUEST_TRACKID_UNSEEN");
            emit("AUDIO_FCK_RESPONSE_JOIN", "RETROFIT_RESPONSE",
                joined ? "JOINED_CURRENT_SOURCE"
                    : eligible ? "NO_CURRENT_SOURCE" : "RESPONSE_NOT_ELIGIBLE");
        }

        // RESTORE MAINLINE-1: the strict UI join is read-only diagnostic here;
        // it must NEVER veto an approved audio DTO. Signed grant, owner epoch,
        // response shape, HTTP status and original request trackId still gate.
        if (!eligible || body == null) {
            // A1-469: if this exact response DTO was patched earlier in the
            // same process, return the actual publisher fields, never an old
            // CELIKOM signed URL. Unseen DTOs remain completely untouched.
            if(body!=null && CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)>0)
                emitFileInfoCorrelation(trackId,"ORIGINAL_FALLBACK","REUSED_DTO_RESTORED");
            if(recent)emitFileInfoCorrelation(trackId,"FILEINFO_RESPONSE",
                body==null?"BODY_NULL_ORIGINAL_FALLBACK":"NOT_ELIGIBLE");
            return;
        }
        NativeOwnerControlPlane owner = nativeOwnerControl;
        pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant grant =
            owner == null ? null : owner.grantForFileInfoResponse(trackId);
        if (grant == null) {
            // No CELIKOM version, expired grant or manual Stop must never
            // return a FileInfo object still carrying our prior signed URL.
            if(CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)>0)
                emitFileInfoCorrelation(trackId,"ORIGINAL_FALLBACK","REUSED_DTO_RESTORED");
            // A1-480: after restoring an original-only 2xx FileInfo DTO,
            // record exactly its audio URLs for STOP-scoped cache keys.
            // Never mutate publisher response, selected source or cache data.
            // Audio FileInfo request (not the UI status join) is the
            // authenticated playback scope: the same predicate is used by
            // MAINLINE-1 eligibility. UI may be late after a fresh restart.
            if(ownerManualStopped && eligible && playbackRecent) {
                long modeGeneration=ownerNextTrackIntentGeneration;
                long observed=android.os.SystemClock.elapsedRealtime();
                for(String originalUrl:NativeFileInfoUrlCapture.exactOriginalUrls(body))
                    NativeModeAudioCacheKeyScope.remember(originalUrl,trackId,
                        false,modeGeneration,observed);
            }
            if(joined)recordPublisherOriginalFileInfoResponse(
                trackId,eligible,recent,body!=null,responseCode);
            emitFileInfoCorrelation(trackId,"FILEINFO_GRANT","UNAVAILABLE");
            fckFileInfoReplacementMisses.incrementAndGet();
            if (count <= 32)
                emit("AUDIO_FCK_REPLACEMENT", "OWNER_GRANT", "PENDING_OR_UNAVAILABLE");
            return;
        }

        emitFileInfoCorrelation(trackId,"FILEINFO_GRANT","READY");
        // Do not let an unrelated constructor argument consume this response.
        // Mark only after the correlated DTO and signed CELIKOM grant are present.
        if (rawResponse != null && !markFckRawResponseProcessed(rawResponse)) return;

        // A1-478: an in-flight FileInfo response may race an explicit Stop.
        // Capture the exact authorized epoch and recheck AFTER patch, too.
        final long patchOwnerEpoch=owner.ownerEpoch();
        CelikoFileInfoResponsePatcher.Result patch =
            CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);
        if (patch.applied) {
            MODE_TRANSITION_RESPONSE_RESTORE.noteSuccessfulPatch(body);
            if(!owner.enabled() || owner.ownerEpoch()!=patchOwnerEpoch) {
                int revoked=CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body);
                emitFileInfoCorrelation(trackId,"STOP_RACE_RESTORE",
                    revoked>0?"PATCHED_DTO_REVOKED":"NOT_APPLICABLE");
                return;
            }
            // Only a SUCCESSFULLY patched, signed, epoch-stable FileInfo URL
            // may get a START-specific cache namespace. No grant -> unchanged.
            NativeModeAudioCacheKeyScope.remember(grant.audioUrl,trackId,
                true,patchOwnerEpoch,android.os.SystemClock.elapsedRealtime());
            FILEINFO_CORRELATION.markDtoPatched(trackId);
            try {
                MODE_TRANSITION_READ_WITNESS.successfulDtoPatch(
                    grant.audioUrl,patchOwnerEpoch,trackId);
            } catch(Throwable ignored) { }
            emitFileInfoCorrelation(trackId,"DTO_PATCH","APPLIED");
            fckFileInfoReplacementEvents.incrementAndGet();
            // A successful signed DTO patch is positive proof of an approved
            // current version; a racing negative presence response must not
            // enable Suggest/Upload for this SAME selected revision.
            NativeCurrentSong.Snapshot now=CURRENT_CUSTOMER_SONG.snapshot();
            if(joined && now!=null && trackId.equals(now.id)
                    && CURRENT_CUSTOMER_SONG.same(now,false))
                owner.markCurrentCustomerSongVersionApproved(trackId,now.revision);
            if (count <= 32)
                emit("AUDIO_FCK_REPLACEMENT", "FILEINFO_DTO", "PATCHED");
        } else {
            emitFileInfoCorrelation(trackId,"DTO_PATCH","SHAPE_OR_FIELD_MISMATCH");
            fckFileInfoReplacementMisses.incrementAndGet();
            if (count <= 32)
                emit("AUDIO_FCK_REPLACEMENT", "FILEINFO_DTO",
                    "DTO_SHAPE_OR_FIELD_MISMATCH");
        }
    }

    private synchronized boolean markFckRawResponseProcessed(Object rawResponse) {
        if (rawResponse == null) return true;
        if (fckProcessedRawResponses.containsKey(rawResponse)) return false;
        fckProcessedRawResponses.put(rawResponse, Boolean.TRUE);
        fckProcessedRawResponseOrder.addLast(rawResponse);
        while (fckProcessedRawResponseOrder.size() > 64) {
            Object oldest = fckProcessedRawResponseOrder.removeFirst();
            fckProcessedRawResponses.remove(oldest);
        }
        return true;
    }

    private static String fckRawResponseUrlText(Object rawResponse) {
        if (rawResponse == null) return null;
        try {
            Object request = rawResponse.getClass().getMethod("request")
                .invoke(rawResponse);
            if (request != null) {
                Object url = request.getClass().getMethod("url").invoke(request);
                if (url != null) return String.valueOf(url);
            }
        } catch (Throwable ignored) { }
        try {
            return String.valueOf(rawResponse);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isFckFileInfoUrl(String value) {
        return value != null
            && value.toLowerCase(java.util.Locale.ROOT).contains("file-info");
    }

    // Owner-accepted MAINLINE-1 request/response track ID evidence, audio only.
    // Exact current-song status continues to fail closed without its own join.
    private boolean hasRecentPlaybackFileInfoRequestTrackId(String trackId) {
        String digest=trackIdDigest(trackId);
        if(digest==null)return false;
        synchronized(playbackFileInfoRequestTrackIds) {
            Long seenAt=playbackFileInfoRequestTrackIds.get(digest);
            if(seenAt==null)return false;
            long age=android.os.SystemClock.elapsedRealtime()-seenAt.longValue();
            return age>=0L && age<=120000L;
        }
    }

    // Exact original signed FileInfoApi publisher argument, audio only.
    // No MediaSession snapshot, producer frame or status observer is consulted.
    private boolean rememberPlaybackFileInfoRequestTrackId(Object value) {
        String id=numericTrackId(value);
        if(id==null)return false;
        String digest=trackIdDigest(id);
        if(digest==null)return false;
        synchronized(playbackFileInfoRequestTrackIds) {
            playbackFileInfoRequestTrackIds.put(digest,
                android.os.SystemClock.elapsedRealtime());
            while(playbackFileInfoRequestTrackIds.size()>64) {
                String oldest=playbackFileInfoRequestTrackIds.keySet().iterator().next();
                playbackFileInfoRequestTrackIds.remove(oldest);
            }
        }
        return true;
    }

    private NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            rememberFileInfoRequestTrackId(Object value) {
        MediaItemProducerCallFrame producerFrame=currentMediaItemProducerCallFrame();
        String id=numericTrackId(value);
        if(id==null)return null;
        String digest=trackIdDigest(id);
        if(digest==null)return null;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        Object requestSession;
        NativeCurrentSong.Snapshot requestSong;
        long requestMetadataSequence,requestCallbackSequence,requestMetadataCallbackSequence;
        synchronized(customerMediaSessionLock) {
            requestSession=currentCustomerMediaSession;
            if(requestSession!=null&&!customerActiveMediaSessions.containsKey(requestSession))
                requestSession=null;
            requestSong=CURRENT_CUSTOMER_SONG.snapshot();
            NativeCurrentSong.Metadata sessionMetadata=requestSession==null?null:
                customerSessionMetadata.get(requestSession);
            if(requestSong==null||sessionMetadata==null
                    ||!requestSong.id.equals(sessionMetadata.id))requestSong=null;
            Long metadataSequence=requestSession==null?null:
                customerSessionMetadataSequences.get(requestSession);
            Long callbackSequence=requestSession==null?null:
                customerActiveMediaSessions.get(requestSession);
            Long metadataCallbackSequence=requestSession==null?null:
                customerSessionMetadataCallbackSequences.get(requestSession);
            requestMetadataSequence=metadataSequence==null?0L:metadataSequence.longValue();
            requestCallbackSequence=callbackSequence==null?0L:callbackSequence.longValue();
            requestMetadataCallbackSequence=metadataCallbackSequence==null
                ?0L:metadataCallbackSequence.longValue();
        }
        // This FileInfo proxy boundary has no exact next-song prefetch provenance.
        // Keep prefetchProven=false, but do not interpret that as proof of current source.
        long capturedAtMs=android.os.SystemClock.elapsedRealtime();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request recorded=
            recentFileInfoRequests.recordAndGet(digest,id,requestSession,ownerEpoch,
                requestMetadataSequence,requestSong==null?-1L:requestSong.revision,
                requestCallbackSequence,requestMetadataCallbackSequence,capturedAtMs,false);
        NativeCurrentSong.State capturedState=CURRENT_CUSTOMER_SONG.state();
        NativeCurrentSongStatusTrace.Context captureTrace=customerSongStatusTraceContext(
            recorded==null?0L:recorded.sequence,requestSong,ownerEpoch,
            capturedState==null?-1L:capturedState.stateSequence,requestSession,
            requestMetadataSequence,requestCallbackSequence,requestMetadataCallbackSequence,
            id,false,capturedAtMs);
        emitCustomerSongStatusTrace(captureTrace,"FILEINFO_CAPTURE","CAPTURED",0L,
            "PREFETCH_UNPROVEN");
        emitFileInfoCorrelation(id,"FILEINFO_REQUEST","TRACK_ID_CAPTURED");
        recordPublisherFileInfoRequest(id);
        if(recorded==null)return null;
        boolean mediaItemFrameAttached=producerFrame!=null
            &&producerFrame.ownerEpoch==recorded.ownerEpoch
            &&recentFileInfoRequests.attachMediaItemWitness(
                recorded,producerFrame.mediaItem,producerFrame.ownerEpoch,
                producerFrame.callSequence);
        if(recorded.sequence<=32L)
            emit("CUSTOMER_CURRENT_SONG","FILEINFO_MEDIAITEM_FRAME",
                mediaItemFrameAttached
                    ?"EXACT_PRODUCER_WITNESS_ATTACHED":"NO_EXACT_PRODUCER_WITNESS");

        // Pass the exact object created above. Stage B must not reconstruct it
        // from the raw ID or correlate it by a callback-time window.
        STAGE_B_AUDIO.onPublisherAnnotatedTrackId(recorded);
        boolean bound=bindPendingFileInfoRequestTrackId(
            requestSong,requestSession,null,recorded.sequence);
        if(bound)scheduleCustomerSongVersionStatusRefresh(false);
        return recorded;
    }

    private boolean bindPendingFileInfoRequestTrackId(
            NativeCurrentSong.Snapshot current,Object session,String previousPublisherTrackId) {
        return bindPendingFileInfoRequestTrackId(current,session,previousPublisherTrackId,0L);
    }

    private MediaItemProducerCallFrame currentMediaItemProducerCallFrame() {
        java.util.ArrayDeque<MediaItemProducerCallFrame> stack=mediaItemProducerCallStack.get();
        MediaItemProducerCallFrame active=stack==null||stack.isEmpty()?null:stack.peek();
        if(active!=null && captureCurrentSourceJoinForMediaItem(active)!=null) {
            emitCurrentMediaItemPublicTrackIdCandidates(active);
            return active;
        }

        // The producer call may have returned or the FileInfo/MediaSession
        // callback may be on another thread. Resolve only the item already
        // proven by the existing live SLOT_B + PeriodID renderer witness.
        Object[] currentSource=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness();
        if(currentSource==null || currentSource.length<8 || currentSource[2]==null)
            return null;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        MediaItemProducerWitnessRegistry.Witness retained=
            mediaItemProducerWitnessRegistry.findExact(currentSource[2],ownerEpoch,
                android.os.SystemClock.elapsedRealtime());
        if(retained==null)return null;
        MediaItemProducerCallFrame frame=new MediaItemProducerCallFrame(
            retained.mediaItem,retained.ownerEpoch,retained.callSequence);
        if(captureCurrentSourceJoinForMediaItem(frame)==null)return null;
        emitCurrentMediaItemPublicTrackIdCandidates(frame);
        emit("CUSTOMER_CURRENT_SONG","MEDIAITEM_SESSION_PRODUCER",
            "EXACT_CURRENT_SOURCE_HANDOFF");
        return frame;
    }

    private void rememberMediaItemProducerWitness(MediaItemProducerCallFrame frame) {
        if(frame==null || frame.mediaItem==null || frame.ownerEpoch<0L
                || frame.callSequence<=0L)return;
        boolean stored=mediaItemProducerWitnessRegistry.remember(
            frame.mediaItem,frame.ownerEpoch,frame.callSequence,
            android.os.SystemClock.elapsedRealtime());
        emit("CUSTOMER_CURRENT_SONG","MEDIAITEM_SESSION_PRODUCER",
            stored?"WITNESS_STORED_WEAK":"WITNESS_STORE_UNAVAILABLE");
        String idbProducerStatus=STAGE_B_AUDIO.recordA1513IdBProducerFrame(
            frame.mediaItem,frame.ownerEpoch,frame.callSequence);
        emitA1513IdBDiagnostic("A1_513_IDB_PRODUCER_FRAME",
            "status="+safeDiagnosticToken(idbProducerStatus)
            +";media_item_token="+currentPeriodObjectToken(frame.mediaItem)
            +";owner_epoch="+frame.ownerEpoch
            +";call_sequence="+frame.callSequence);
    }

    private synchronized void installMediaItemSessionProducerWitness(ClassLoader loader) {
        if(mediaItemSessionProducerHookReady)return;
        try {
            Method target=PrivateMediaItemSessionProducerTarget.resolve(loader);
            int mediaItemIndex=PrivateMediaItemSessionProducerTarget.mediaItemArgumentIndex();
            if(target==null||mediaItemIndex<0)throw new IllegalStateException();
            hook(target)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain->{
                    List<Object> args=chain.getArgs();
                    if(args==null||mediaItemIndex>=args.size()||args.get(mediaItemIndex)==null)
                        return chain.proceed();
                    NativeOwnerControlPlane owner=nativeOwnerControl;
                    long ownerEpoch=owner==null?0L:owner.ownerEpoch();
                    MediaItemProducerCallFrame frame=new MediaItemProducerCallFrame(
                        args.get(mediaItemIndex),ownerEpoch,
                        mediaItemProducerCallSequence.incrementAndGet());
                    java.util.ArrayDeque<MediaItemProducerCallFrame> stack=
                        mediaItemProducerCallStack.get();
                    if(stack==null) {
                        stack=new java.util.ArrayDeque<>();
                        mediaItemProducerCallStack.set(stack);
                    }
                    stack.push(frame);
                    Object result;
                    try {
                        result=chain.proceed();
                    } finally {
                        if(!stack.isEmpty()&&stack.peek()==frame)stack.pop();
                        else stack.remove(frame);
                        if(stack.isEmpty())mediaItemProducerCallStack.remove();
                    }
                    // Retain only a weak reference to the exact producer
                    // MediaItem after the original call has returned.
                    rememberMediaItemProducerWitness(frame);
                    return result;
                });
            mediaItemSessionProducerHookReady=true;
            emit("CUSTOMER_CURRENT_SONG","MEDIAITEM_SESSION_PRODUCER","OBSERVER_READY");
        } catch(Throwable ignored) {
            emit("CUSTOMER_CURRENT_SONG","MEDIAITEM_SESSION_PRODUCER","OBSERVER_UNAVAILABLE");
        }
    }

    private MediaItemSourceJoinCapture captureCurrentSourceJoinForMediaItem(
            MediaItemProducerCallFrame frame) {
        if(frame==null||frame.mediaItem==null||frame.callSequence<=0L)return null;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        if(ownerEpoch!=frame.ownerEpoch)return null;
        Object[] source=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness(frame.mediaItem);
        if(source==null||source.length<8||source[2]!=frame.mediaItem
                ||!(source[5] instanceof Long))return null;
        Object period=source[0],playerSource=source[1],mediaItem=source[2];
        Object playbackId=source[3],holderId=source[4];
        long generation=((Long)source[5]).longValue();
        Object engine=source[6],holder=source[7];
        Object[] identity=STAGE_B_AUDIO.exactCurrentSourceIdentity(playerSource,mediaItem);
        if(identity==null||identity.length<5||identity[3]!=playerSource
                ||identity[4]!=mediaItem)return null;
        Object track=identity[0],wrapper=identity[1],album=identity[2];
        if(track==null||wrapper==null||album==null||generation<0L)return null;
        return new MediaItemSourceJoinCapture(engine,holder,period,playerSource,mediaItem,
            playbackId,holderId,track,wrapper,album,generation,ownerEpoch,
            frame.callSequence,android.os.SystemClock.elapsedRealtime());
    }

    private boolean revalidateCurrentSourceJoinCapture(MediaItemSourceJoinCapture capture,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            NativeCurrentSong.Snapshot snapshot,long ownerEpoch) {
        if(capture==null||request==null||snapshot==null
                ||capture.ownerEpoch!=ownerEpoch||capture.ownerEpoch!=request.ownerEpoch
                ||capture.callSequence<=0L||request.mediaItemConflicted
                ||request.mediaItem==null
                ||request.mediaItemOwnerEpoch!=ownerEpoch
                ||request.mediaItemCallSequence!=capture.callSequence
                ||request.mediaItem.get()==null
                ||request.mediaItem.get()!=capture.mediaItem.get())return false;
        Object engine=capture.engine.get(),holder=capture.holder.get();
        Object period=capture.period.get(),source=capture.source.get();
        Object item=capture.mediaItem.get(),playbackId=capture.playbackId.get();
        Object holderId=capture.holderId.get(),track=capture.track.get();
        Object wrapper=capture.wrapper.get(),album=capture.album.get();
        if(engine==null||holder==null||period==null||source==null||item==null
                ||playbackId==null||holderId==null||track==null||wrapper==null||album==null)
            return false;
        Object[] current=NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness(item);
        if(current==null||current.length<8||current[0]!=period||current[1]!=source
                ||current[2]!=item||current[3]!=playbackId||current[4]!=holderId
                ||!(current[5] instanceof Long)
                ||((Long)current[5]).longValue()!=capture.sourceGeneration
                ||current[6]!=engine||current[7]!=holder)return false;
        Object[] identity=STAGE_B_AUDIO.exactCurrentSourceIdentity(source,item);
        return identity!=null&&identity.length>=5&&identity[0]==track
            &&identity[1]==wrapper&&identity[2]==album
            &&identity[3]==source&&identity[4]==item
            &&snapshot.revision>=0L;
    }

    private void pruneCustomerMetadataWitnessesLocked(long nowMs) {
        for(int i=customerMetadataReadbackWitnesses.size()-1;i>=0;i--) {
            MediaMetadataReadbackWitness witness=customerMetadataReadbackWitnesses.get(i);
            long age=nowMs-witness.capturedAtMs;
            if(witness.session.get()==null||witness.metadata.get()==null
                    ||age<0L||age>CUSTOMER_METADATA_WITNESS_TTL_MS)
                customerMetadataReadbackWitnesses.remove(i);
        }
        for(int i=customerMetadataRevisionWitnesses.size()-1;i>=0;i--) {
            MediaMetadataRevisionWitness witness=customerMetadataRevisionWitnesses.get(i);
            long age=nowMs-witness.capturedAtMs;
            if(witness.session.get()==null||witness.metadata.get()==null
                    ||age<0L||age>CUSTOMER_METADATA_WITNESS_TTL_MS)
                customerMetadataRevisionWitnesses.remove(i);
        }
        while(customerMetadataReadbackWitnesses.size()>16)
            customerMetadataReadbackWitnesses.remove(0);
        while(customerMetadataRevisionWitnesses.size()>16)
            customerMetadataRevisionWitnesses.remove(0);
    }

    private MediaMetadataReadbackCapture beginMediaControllerMetadataReadback(
            Object controller) {
        if(!(controller instanceof android.media.session.MediaController))return null;
        Object session;
        NativeCurrentSong.Metadata sessionMetadata;
        long metadataSequence,metadataCallbackSequence;
        NativeCurrentSong.Snapshot snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        synchronized(customerMediaSessionLock) {
            session=currentCustomerMediaSession;
            if(session==null||!customerActiveMediaSessions.containsKey(session))return null;
            sessionMetadata=customerSessionMetadata.get(session);
            Long metadata=sessionMetadata==null?null:customerSessionMetadataSequences.get(session);
            Long metadataCallback=sessionMetadata==null?null:
                customerSessionMetadataCallbackSequences.get(session);
            metadataSequence=metadata==null?0L:metadata.longValue();
            metadataCallbackSequence=metadataCallback==null?0L:metadataCallback.longValue();
        }
        if(!(session instanceof android.media.session.MediaSession)
                ||snapshot==null||sessionMetadata==null
                ||!snapshot.id.equals(sessionMetadata.id)
                ||metadataSequence<=0L||metadataCallbackSequence<=0L)return null;
        try {
            Object controllerToken=
                ((android.media.session.MediaController)controller).getSessionToken();
            Object selectedToken=
                ((android.media.session.MediaSession)session).getSessionToken();
            if(!PublisherFileInfoRevisionJoin.sameSessionToken(
                    controllerToken,selectedToken)) {
                emit("CUSTOMER_CURRENT_SONG","CONTROLLER_METADATA","TOKEN_DIFFERENT");
                return null;
            }
            return new MediaMetadataReadbackCapture(session,controllerToken,ownerEpoch,
                metadataSequence,metadataCallbackSequence,snapshot,sessionMetadata);
        } catch(Throwable ignored) {
            return null;
        }
    }

    private void finishMediaControllerMetadataReadback(
            MediaMetadataReadbackCapture capture,Object result) {
        if(capture==null||!(result instanceof android.media.MediaMetadata))return;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        NativeCurrentSong.Snapshot snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        NativeCurrentSong.Metadata sessionMetadata;
        long metadataSequence,metadataCallbackSequence;
        boolean selected,active;
        synchronized(customerMediaSessionLock) {
            selected=currentCustomerMediaSession==capture.session;
            active=customerActiveMediaSessions.containsKey(capture.session);
            sessionMetadata=customerSessionMetadata.get(capture.session);
            Long metadata=customerSessionMetadataSequences.get(capture.session);
            Long metadataCallback=
                customerSessionMetadataCallbackSequences.get(capture.session);
            metadataSequence=metadata==null?0L:metadata.longValue();
            metadataCallbackSequence=metadataCallback==null
                ?0L:metadataCallback.longValue();
        }
        Object selectedToken;
        try {
            selectedToken=((android.media.session.MediaSession)capture.session).getSessionToken();
        } catch(Throwable ignored) {return;}
        boolean stable=selected&&active&&ownerEpoch==capture.ownerEpoch
            &&sessionMetadata==capture.sessionMetadata
            &&metadataSequence==capture.metadataSequence
            &&metadataCallbackSequence==capture.metadataCallbackSequence
            &&snapshot!=null&&snapshot.revision==capture.snapshot.revision
            &&snapshot.id.equals(capture.snapshot.id)
            &&PublisherFileInfoRevisionJoin.sameSessionToken(
                capture.sessionToken,selectedToken);
        if(!stable) {
            emit("CUSTOMER_CURRENT_SONG","CONTROLLER_METADATA","READBACK_STALE");
            return;
        }
        synchronized(customerMetadataWitnessLock) {
            long nowMs=android.os.SystemClock.elapsedRealtime();
            pruneCustomerMetadataWitnessesLocked(nowMs);
            for(int i=customerMetadataReadbackWitnesses.size()-1;i>=0;i--) {
                MediaMetadataReadbackWitness previous=customerMetadataReadbackWitnesses.get(i);
                if(previous.session.get()==capture.session)
                    customerMetadataReadbackWitnesses.remove(i);
            }
            customerMetadataReadbackWitnesses.add(
                new MediaMetadataReadbackWitness(capture,result,nowMs));
        }
        emit("CUSTOMER_CURRENT_SONG","CONTROLLER_METADATA","READBACK_CAPTURED");
    }

    private MediaMetadataReadbackWitness consumeMediaMetadataReadbackWitness(
            Object session,Object setterCandidate) {
        if(session==null||!(setterCandidate instanceof android.media.MediaMetadata))return null;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        NativeCurrentSong.Snapshot snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        long metadataSequence,metadataCallbackSequence;
        boolean selected,active;
        synchronized(customerMediaSessionLock) {
            selected=currentCustomerMediaSession==session;
            active=customerActiveMediaSessions.containsKey(session);
            Long metadata=customerSessionMetadataSequences.get(session);
            Long metadataCallback=customerSessionMetadataCallbackSequences.get(session);
            metadataSequence=metadata==null?0L:metadata.longValue();
            metadataCallbackSequence=metadataCallback==null?0L:metadataCallback.longValue();
        }
        if(!(session instanceof android.media.session.MediaSession)||snapshot==null
                ||!selected||!active)return null;
        Object selectedToken;
        try {
            selectedToken=((android.media.session.MediaSession)session).getSessionToken();
        } catch(Throwable ignored) {return null;}
        synchronized(customerMetadataWitnessLock) {
            long nowMs=android.os.SystemClock.elapsedRealtime();
            pruneCustomerMetadataWitnessesLocked(nowMs);
            MediaMetadataReadbackWitness found=null;
            for(int i=customerMetadataReadbackWitnesses.size()-1;i>=0;i--) {
                MediaMetadataReadbackWitness witness=customerMetadataReadbackWitnesses.get(i);
                Object readbackSession=witness.session.get();
                Object readbackMetadata=witness.metadata.get();
                if(readbackSession!=session||readbackMetadata!=setterCandidate)continue;
                boolean match=PublisherFileInfoRevisionJoin.matchesMetadataReadback(
                    witness.sessionToken,selectedToken,readbackSession,session,
                    readbackMetadata,setterCandidate,witness.ownerEpoch,ownerEpoch,
                    witness.metadataSequence,metadataSequence,witness.snapshotRevision,
                    snapshot.revision,witness.metadataCallbackSequence,
                    metadataCallbackSequence,selected,active);
                if(!match)continue;
                if(found!=null)return null;
                found=witness;
            }
            if(found==null)return null;
            customerMetadataReadbackWitnesses.remove(found);
            return found;
        }
    }

    private void recordMediaMetadataRevisionWitness(
            MediaMetadataReadbackWitness readback,Object session,Object setterCandidate,
            NativeCurrentSong.Metadata metadata,MediaItemSourceJoinCapture sourceJoinCapture) {
        if(readback==null||session==null||metadata==null)return;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        NativeCurrentSong.Snapshot snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        NativeCurrentSong.Metadata storedMetadata;
        long metadataSequence,callbackSequence,metadataCallbackSequence;
        boolean selected,active;
        synchronized(customerMediaSessionLock) {
            selected=currentCustomerMediaSession==session;
            active=customerActiveMediaSessions.containsKey(session);
            storedMetadata=customerSessionMetadata.get(session);
            Long metadataValue=customerSessionMetadataSequences.get(session);
            Long callbackValue=customerActiveMediaSessions.get(session);
            Long metadataCallbackValue=customerSessionMetadataCallbackSequences.get(session);
            metadataSequence=metadataValue==null?0L:metadataValue.longValue();
            callbackSequence=callbackValue==null?0L:callbackValue.longValue();
            metadataCallbackSequence=metadataCallbackValue==null
                ?0L:metadataCallbackValue.longValue();
        }
        Object selectedToken;
        try {
            selectedToken=((android.media.session.MediaSession)session).getSessionToken();
        } catch(Throwable ignored) {return;}
        Object readbackSession=readback.session.get();
        Object readbackMetadata=readback.metadata.get();
        boolean stable=selected&&active&&readbackSession==session
            &&readbackMetadata!=null&&storedMetadata==metadata
            &&ownerEpoch==readback.ownerEpoch
            &&metadataSequence==readback.metadataSequence+1L
            &&metadataCallbackSequence>readback.metadataCallbackSequence
            &&snapshot!=null&&snapshot.id.equals(metadata.id)
            &&PublisherFileInfoRevisionJoin.matchesMetadataRevisionReceipt(
                readbackSession,session,readback.sessionToken,selectedToken,
                readback.ownerEpoch,ownerEpoch,metadataSequence,metadataSequence,
                snapshot.revision,snapshot.revision,metadataCallbackSequence,
                metadataCallbackSequence,selected,active,readbackMetadata!=null)
            &&PublisherFileInfoRevisionJoin.sameLocalMetadataReference(
                readbackMetadata,setterCandidate);
        if(!stable) {
            emit("CUSTOMER_CURRENT_SONG","METADATA_REVISION","READBACK_NOT_CURRENT");
            return;
        }
        synchronized(customerMetadataWitnessLock) {
            long nowMs=android.os.SystemClock.elapsedRealtime();
            pruneCustomerMetadataWitnessesLocked(nowMs);
            for(int i=customerMetadataRevisionWitnesses.size()-1;i>=0;i--) {
                MediaMetadataRevisionWitness previous=customerMetadataRevisionWitnesses.get(i);
                if(previous.session.get()==session)
                    customerMetadataRevisionWitnesses.remove(i);
            }
            customerMetadataRevisionWitnesses.add(new MediaMetadataRevisionWitness(
                readback,metadataSequence,metadataCallbackSequence,callbackSequence,
                snapshot.revision,nowMs,sourceJoinCapture));
        }
        emit("CUSTOMER_CURRENT_SONG","METADATA_REVISION","READBACK_SETTER_MATCH");
    }

    private MediaMetadataRevisionWitness currentMediaMetadataRevisionWitness(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
            NativeCurrentSong.Snapshot snapshot,Object selectedSession,long ownerEpoch,
            long metadataSequence,long callbackSequence,long metadataCallbackSequence) {
        if(request==null||snapshot==null||selectedSession==null
                ||request.mediaSession==null||request.mediaSession.get()!=selectedSession)
            return null;
        if(!(selectedSession instanceof android.media.session.MediaSession))return null;
        boolean selected,active;
        synchronized(customerMediaSessionLock) {
            selected=currentCustomerMediaSession==selectedSession;
            active=customerActiveMediaSessions.containsKey(selectedSession);
        }
        Object selectedToken;
        try {
            selectedToken=((android.media.session.MediaSession)selectedSession).getSessionToken();
        } catch(Throwable ignored) {return null;}
        synchronized(customerMetadataWitnessLock) {
            long nowMs=android.os.SystemClock.elapsedRealtime();
            pruneCustomerMetadataWitnessesLocked(nowMs);
            MediaMetadataRevisionWitness found=null;
            for(MediaMetadataRevisionWitness witness:customerMetadataRevisionWitnesses) {
                Object witnessSession=witness.session.get();
                Object metadata=witness.metadata.get();
                boolean receipt=PublisherFileInfoRevisionJoin.matchesMetadataRevisionReceipt(
                    witnessSession,selectedSession,witness.sessionToken,selectedToken,
                    witness.ownerEpoch,ownerEpoch,witness.metadataSequence,metadataSequence,
                    witness.snapshotRevision,snapshot.revision,
                    witness.metadataCallbackSequence,metadataCallbackSequence,
                    selected,active,metadata!=null);
                if(!receipt||request.ownerEpoch!=witness.ownerEpoch
                        ||request.metadataSequence!=witness.metadataSequence
                        ||request.songRevision!=witness.snapshotRevision
                        ||request.metadataCallbackSequence!=witness.metadataCallbackSequence
                        ||request.callbackSequence<witness.callbackSequence
                        ||request.callbackSequence>callbackSequence)continue;
                if(found!=null)return null;
                found=witness;
            }
            return found;
        }
    }

    private PublisherFileInfoRevisionJoin.Context
            currentPublisherFileInfoRevisionJoinContext(
                NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request,
                NativeCurrentSong.Snapshot snapshot) {
        Object selectedSession;
        long ownerEpoch;
        long metadataSequence=0L,callbackSequence=0L,metadataCallbackSequence=0L;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        ownerEpoch=owner==null?0L:owner.ownerEpoch();
        synchronized(customerMediaSessionLock) {
            selectedSession=currentCustomerMediaSession;
            if(selectedSession!=null && customerActiveMediaSessions.containsKey(selectedSession)) {
                Long metadata=customerSessionMetadataSequences.get(selectedSession);
                Long callback=customerActiveMediaSessions.get(selectedSession);
                Long metadataCallback=
                    customerSessionMetadataCallbackSequences.get(selectedSession);
                metadataSequence=metadata==null?0L:metadata.longValue();
                callbackSequence=callback==null?0L:callback.longValue();
                metadataCallbackSequence=metadataCallback==null
                    ?0L:metadataCallback.longValue();
            } else {
                selectedSession=null;
            }
        }
        MediaMetadataRevisionWitness metadataWitness=
            currentMediaMetadataRevisionWitness(request,snapshot,selectedSession,
                ownerEpoch,metadataSequence,callbackSequence,metadataCallbackSequence);
        boolean controllerTokenAvailable=metadataWitness!=null;
        boolean controllerTokenMatches=metadataWitness!=null;
        boolean metadataRevisionProven=metadataWitness!=null;
        MediaItemSourceJoinCapture sourceCapture=metadataWitness==null
            ?null:metadataWitness.sourceJoinCapture;
        boolean sourceMediaItemProven=revalidateCurrentSourceJoinCapture(
            sourceCapture,request,snapshot,ownerEpoch);
        boolean sourcePeriodLive=sourceMediaItemProven;
        Object track=sourceMediaItemProven?sourceCapture.track.get():null;
        Object wrapper=sourceMediaItemProven?sourceCapture.wrapper.get():null;
        Object album=sourceMediaItemProven?sourceCapture.album.get():null;
        Object source=sourceMediaItemProven?sourceCapture.source.get():null;
        Object mediaItem=sourceMediaItemProven?sourceCapture.mediaItem.get():null;
        long sourceGeneration=sourceMediaItemProven?sourceCapture.sourceGeneration:-1L;
        Object periodId=sourceMediaItemProven?sourceCapture.playbackId.get():null;
        return new PublisherFileInfoRevisionJoin.Context(
            selectedSession,ownerEpoch,metadataSequence,
            snapshot==null?-1L:snapshot.revision,callbackSequence,
            metadataCallbackSequence,controllerTokenAvailable,controllerTokenMatches,
            metadataRevisionProven,sourceMediaItemProven,sourcePeriodLive,
            track,wrapper,album,source,mediaItem,sourceGeneration,periodId);
    }

    private boolean bindPendingFileInfoRequestTrackId(
            NativeCurrentSong.Snapshot current,Object session,String previousPublisherTrackId,
            long triggeringRequestSequence) {
        long bindStartedAtMs=android.os.SystemClock.elapsedRealtime();
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long currentOwnerEpoch=owner==null?0L:owner.ownerEpoch();
        NativeCurrentSong.State bindState=CURRENT_CUSTOMER_SONG.state();
        if(current==null||session==null) {
            NativeCurrentSongStatusTrace.Context trace=customerSongStatusTraceContext(
                triggeringRequestSequence,current,currentOwnerEpoch,
                bindState==null?-1L:bindState.stateSequence,session,0L,0L,0L,
                null,false,bindStartedAtMs);
            emitCustomerSongStatusTrace(trace,"FILEINFO_BIND","REJECTED",
                android.os.SystemClock.elapsedRealtime()-bindStartedAtMs,
                "NO_CURRENT_SNAPSHOT_OR_SESSION");
            return false;
        }
        NativeCurrentSong.Metadata selectedMetadata;
        long metadataSequence,currentCallbackSequence,currentMetadataCallbackSequence;
        boolean sessionCurrent;
        synchronized(customerMediaSessionLock) {
            sessionCurrent=currentCustomerMediaSession==session
                &&customerActiveMediaSessions.containsKey(session);
            selectedMetadata=sessionCurrent?customerSessionMetadata.get(session):null;
            Long metadata=sessionCurrent?customerSessionMetadataSequences.get(session):null;
            Long callback=sessionCurrent?customerActiveMediaSessions.get(session):null;
            Long metadataCallback=sessionCurrent
                ?customerSessionMetadataCallbackSequences.get(session):null;
            metadataSequence=metadata==null?0L:metadata.longValue();
            currentCallbackSequence=callback==null?0L:callback.longValue();
            currentMetadataCallbackSequence=metadataCallback==null?0L:metadataCallback.longValue();
        }
        NativeCurrentSongStatusTrace.Context bindTrace=customerSongStatusTraceContext(
            triggeringRequestSequence,current,currentOwnerEpoch,
            bindState==null?-1L:bindState.stateSequence,session,metadataSequence,
            currentCallbackSequence,currentMetadataCallbackSequence,null,false,bindStartedAtMs);
        if(!sessionCurrent) {
            emitCustomerSongStatusTrace(bindTrace,"FILEINFO_BIND","REJECTED",
                android.os.SystemClock.elapsedRealtime()-bindStartedAtMs,"SESSION_NOT_CURRENT");
            return false;
        }
        if(selectedMetadata==null||!current.id.equals(selectedMetadata.id)
                ||metadataSequence<=0L) {
            emitCustomerSongStatusTrace(bindTrace,"FILEINFO_BIND","REJECTED",
                android.os.SystemClock.elapsedRealtime()-bindStartedAtMs,
                "MEDIASESSION_METADATA_MISMATCH");
            return false;
        }
        String currentPublisherTrackId=CURRENT_CUSTOMER_SONG.publisherTrackIdForRevision(
            current.revision,currentOwnerEpoch);
        long nowMs=android.os.SystemClock.elapsedRealtime();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=
            recentFileInfoRequests.claimForCurrentMetadata(session,metadataSequence,
                current.revision,currentOwnerEpoch,currentMetadataCallbackSequence,
                currentPublisherTrackId,nowMs);
        if(request==null) {
            emitCustomerSongStatusTrace(bindTrace,"FILEINFO_BIND","NO_MATCH",
                android.os.SystemClock.elapsedRealtime()-bindStartedAtMs,
                "NO_UNIQUE_CURRENT_REVISION_CANDIDATE");
            return false;
        }
        NativeCurrentSongStatusTrace.Context requestTrace=customerSongStatusTraceContext(
            request.sequence,current,request.ownerEpoch,bindState==null?-1L:bindState.stateSequence,
            session,request.metadataSequence,request.callbackSequence,
            request.metadataCallbackSequence,request.publisherTrackId,
            request.prefetchProven,request.capturedAtMs);
        if(owner!=nativeOwnerControl
                ||owner!=null&&owner.ownerEpoch()!=currentOwnerEpoch) {
            recentFileInfoRequests.reject(request);
            emitCustomerSongStatusTrace(requestTrace,"FILEINFO_BIND","REJECTED",
                android.os.SystemClock.elapsedRealtime()-request.capturedAtMs,
                "OWNER_EPOCH_CHANGED");
            return false;
        }

        PublisherFileInfoRevisionJoin.Context beforeContext=
            currentPublisherFileInfoRevisionJoinContext(request,current);
        String beforeJoin=STAGE_B_AUDIO.joinPublisherFileInfoRequest(request,beforeContext);
        if(!PublisherFileInfoRevisionJoin.MATCH.equals(beforeJoin)) {
            recentFileInfoRequests.restorePending(request,currentOwnerEpoch,
                android.os.SystemClock.elapsedRealtime());
            emitCustomerSongStatusTrace(requestTrace,"FILEINFO_BIND","PENDING",
                android.os.SystemClock.elapsedRealtime()-request.capturedAtMs,
                "STRICT_JOIN_"+beforeJoin);
            emitFileInfoCorrelation(request.publisherTrackId,"FILEINFO_BIND",
                "STRICT_JOIN_"+beforeJoin);
            return false;
        }

        boolean bound=CURRENT_CUSTOMER_SONG.setPublisherTrackId(
            current,request.publisherTrackId,request.ownerEpoch);
        boolean stillCurrent=false;
        if(bound&&owner==nativeOwnerControl
                &&(owner==null||owner.ownerEpoch()==currentOwnerEpoch)) {
            PublisherFileInfoRevisionJoin.Context afterContext=
                currentPublisherFileInfoRevisionJoinContext(request,current);
            String afterJoin=STAGE_B_AUDIO.joinPublisherFileInfoRequest(request,afterContext);
            if(PublisherFileInfoRevisionJoin.MATCH.equals(afterJoin)) {
                synchronized(customerMediaSessionLock) {
                    Long metadataNow=customerSessionMetadataSequences.get(session);
                    Long metadataCallbackNow=customerSessionMetadataCallbackSequences.get(session);
                    stillCurrent=currentCustomerMediaSession==session
                        &&customerActiveMediaSessions.containsKey(session)
                        &&metadataNow!=null&&metadataNow.longValue()==metadataSequence
                        &&metadataCallbackNow!=null
                        &&metadataCallbackNow.longValue()==currentMetadataCallbackSequence
                        &&customerSessionMetadata.get(session)==selectedMetadata
                        &&CURRENT_CUSTOMER_SONG.snapshot()==current;
                    if(stillCurrent)
                        stillCurrent=recentFileInfoRequests.markBound(
                            request,current.revision,currentOwnerEpoch);
                }
            }
        }
        if(!bound||!stillCurrent||owner!=nativeOwnerControl
                ||owner!=null&&owner.ownerEpoch()!=currentOwnerEpoch) {
            if(bound)CURRENT_CUSTOMER_SONG.clearPublisherTrackIdIfExact(
                current,request.publisherTrackId,currentOwnerEpoch);
            recentFileInfoRequests.reject(request);
            emitCustomerSongStatusTrace(requestTrace,"FILEINFO_BIND","REJECTED",
                android.os.SystemClock.elapsedRealtime()-request.capturedAtMs,
                !bound?"STATE_REJECTED":"POST_BIND_REVALIDATION_FAILED");
            return false;
        }
        emitPublicTrackIdCandidate("FILEINFO_STRICT_CURRENT_JOIN","trackId",
            request.publisherTrackId,"STRICT_JOIN_MATCH",null,null,null,current);
        emitCustomerSongStatusTrace(requestTrace,"FILEINFO_BIND","BOUND",
            android.os.SystemClock.elapsedRealtime()-request.capturedAtMs,"STRICT_JOIN_MATCH");
        long identityWaitMs=-1L;
        synchronized(customerIdentityTimingLock) {
            if(customerIdentityTimingRevision==current.revision
                    &&customerIdentityTimingStartedMs>=0L
                    &&request.capturedAtMs>=customerIdentityTimingStartedMs)
                identityWaitMs=request.capturedAtMs-customerIdentityTimingStartedMs;
        }
        emitCustomerSongStatusTrace(requestTrace,"FILEINFO_IDENTITY_WAIT","MEASURED",
            Math.max(0L,identityWaitMs),
            identityWaitMs<0L?"NO_METADATA_ANCHOR":
            identityWaitMs<1000L?"DELAY_LT_1S":
            identityWaitMs<3000L?"DELAY_1_3S":
            identityWaitMs<10000L?"DELAY_3_10S":"DELAY_OVER_10S");
        emitFileInfoCorrelation(request.publisherTrackId,"FILEINFO_REQUEST",
            "TRACK_ID_BOUND_TO_CURRENT_REVISION");
        return true;
    }

    private void discardPendingFileInfoRequestsForMediaSession(Object session) {
        recentFileInfoRequests.discardPendingForSession(session);
    }

    private long recentFileInfoRequestSongRevision(String id) {
        String digest=trackIdDigest(id);
        if(digest==null)return -1L;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long currentOwnerEpoch=owner==null?0L:owner.ownerEpoch();
        return recentFileInfoRequests.revisionFor(digest,currentOwnerEpoch,
            android.os.SystemClock.elapsedRealtime());
    }



    private static String numericTrackId(Object value) {
        if (!(value instanceof String) && !(value instanceof Number)) return null;
        String id = String.valueOf(value);
        return id.matches("[1-9][0-9]{0,23}") ? id : null;
    }

    private static String responseTrackId(String rawResponse) {
        if (rawResponse == null) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern
            .compile("[?&]trackId=([1-9][0-9]{0,23})").matcher(rawResponse);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String trackIdDigest(String id) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(id.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(64);
            for (byte value : digest) out.append(String.format(
                java.util.Locale.ROOT, "%02x", value & 0xff));
            return out.toString();
        } catch (Throwable unavailable) {
            return null;
        }
    }

    private static int originalResponseHttpCode(Object response) {
        return FckResponseConstructorContract.originalHttpCode(response);
    }

    private static boolean isOkHttpResponse(Object value) {
        if (value == null) return false;
        for (Class<?> type = value.getClass(); type != null; type = type.getSuperclass())
            if ("okhttp3.Response".equals(type.getName())) return true;
        return false;
    }

    private static boolean isOkHttpResponseBody(Object value) {
        if (value == null) return false;
        for (Class<?> type = value.getClass(); type != null; type = type.getSuperclass())
            if ("okhttp3.ResponseBody".equals(type.getName())) return true;
        return false;
    }

    private static boolean isFileInfoDto(Class<?> type) {
        if (type == null) return false;
        String name = type.getName();
        return "com.yandex.music.shared.player.content.remote.fileinfo.GetFileInfoDto"
                .equals(name)
            || "com.yandex.music.shared.player.content.remote.fileinfo.FileInfoDto"
                .equals(name);
    }

    private static String responseBodyCategory(Object body) {
        if (body == null) return "BODY_NULL";
        String name = body.getClass().getName();
        if ("com.yandex.music.shared.player.content.remote.fileinfo.GetFileInfoDto"
                .equals(name)) return "GET_FILE_INFO_DTO";
        if ("com.yandex.music.shared.player.content.remote.fileinfo.FileInfoDto"
                .equals(name)) return "FILE_INFO_DTO";
        return CelikoFileInfoResponsePatcher.hasFileInfoCandidate(body)
            ? "FILEINFO_SHAPE" : "BODY_OTHER";
    }

    private static String responseBodyClassToken(Object body) {
        if (body == null) return "BODY_CLASS_NULL";
        String name = body.getClass().getName();
        int split = name.lastIndexOf('.');
        String simple = split >= 0 ? name.substring(split + 1) : name;
        String token = simple.toUpperCase(java.util.Locale.ROOT)
            .replaceAll("[^A-Z0-9_]", "_");
        if (token.length() > 40) token = token.substring(0, 40);
        return "BODY_CLASS_" + (token.isEmpty() ? "UNKNOWN" : token);
    }

    private synchronized void installPublisherTrackIdProxyWitness(ClassLoader loader) {
        if(loader==null || issuerTrackIdProxyHookReady)return;
        try {
            Method make=java.lang.reflect.Proxy.class.getDeclaredMethod(
                "newProxyInstance",ClassLoader.class,Class[].class,
                java.lang.reflect.InvocationHandler.class);
            make.setAccessible(true);
            hook(make).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object requestedLoader = chain.getArg(0);
                    Object requestedInterfaces = chain.getArg(1);
                    Object real = chain.proceed(); // unchanged Java Proxy
                    ClassLoader proxyLoader = requestedLoader instanceof ClassLoader
                        ? (ClassLoader) requestedLoader : null;
                    Class<?>[] proxyInterfaces = requestedInterfaces instanceof Class[]
                        ? (Class<?>[]) requestedInterfaces : null;
                    try {
                        // Resolve from the actual requested Class[] rather than
                        // the early app loader. A child/split loader can define
                        // a different FileInfoApi Class with the same name.
                        Class<?> fileApi=PublisherTrackIdProxyContract.findApiRoot(
                            proxyInterfaces,
                            "com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi");
                        if(fileApi!=null&&fileApi.isInstance(real)) {
                            NativeTrackIdBetaPolicy.mark(
                                NativeTrackIdBetaPolicy.Step.ISSUER_PROXY_CREATED);
                            hookConcretePublisherTrackIdProxy(
                                real,fileApi,proxyLoader,proxyInterfaces);
                        }
                        Class<?> downloadApi=PublisherTrackIdProxyContract.findApiRoot(
                            proxyInterfaces,
                            "com.yandex.music.shared.player.content.remote.downloadinfo.DownloadInfoApi");
                        if(downloadApi!=null&&downloadApi.isInstance(real)) {
                            NativeTrackIdBetaPolicy.mark(
                                NativeTrackIdBetaPolicy.Step.ISSUER_PROXY_CREATED);
                            hookConcretePublisherTrackIdProxy(
                                real,downloadApi,proxyLoader,proxyInterfaces);
                        }
                    } catch(Throwable ignored) { }
                    return real;
                });
            issuerTrackIdProxyHookReady=true;
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.ISSUER_PROXY_HOOK_REGISTERED);
            emit("AUDIO_ISSUER_PROXY_HOOK","ISSUER_TRACKID_PROXY","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_ISSUER_PROXY_HOOK","ISSUER_TRACKID_PROXY","NO_HOOK");
        }
    }

    private synchronized void installNativeTrackSourceContinuityWitness(ClassLoader loader) {
        if (loader==null || !PACKAGE.equals(Application.getProcessName())) return;
        installPublisherTrackIdProxyWitness(loader);
        if (!nativeTrackAlbumHookAttempted) {
            nativeTrackAlbumHookAttempted=true;
            try {
                Class<?> track=Class.forName("ru.yandex.music.data.audio.o",false,loader);
                Class<?> album=Class.forName("ru.yandex.music.data.audio.Album",false,loader);
                Constructor<?>[] constructors=track.getDeclaredConstructors();
                java.util.ArrayList<Constructor<?>> albumConstructors=
                    new java.util.ArrayList<>();
                java.util.ArrayList<Integer> albumArguments=new java.util.ArrayList<>();
                for (Constructor<?> candidate:constructors) {
                    Class<?>[] parameters=candidate.getParameterTypes();
                    int found=-1,amount=0;
                    for (int i=0;i<parameters.length;i++) {
                        if (parameters[i]==album) { found=i; amount++; }
                    }
                    if (amount==0) continue; // ignore synthetic non-Album overloads
                    if (amount!=1)
                        throw new NoSuchMethodException("SIGNED_TRACK_ALBUM_ARGUMENT");
                    albumConstructors.add(candidate);
                    albumArguments.add(found);
                }
                if (albumConstructors.size()!=2)
                    throw new NoSuchMethodException("SIGNED_TRACK_ALBUM_CONSTRUCTOR_COUNT");
                for (int c=0;c<albumConstructors.size();c++) {
                    final int albumArgumentIndex=albumArguments.get(c);
                    Constructor<?> constructor=albumConstructors.get(c);
                    constructor.setAccessible(true);
                    hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result=chain.proceed(); // exact original constructor once
                            try {
                                STAGE_B_AUDIO.onNativeTrackAlbumConstructed(
                                    chain.getThisObject(),chain.getArg(albumArgumentIndex));
                            } catch (Throwable ignored) { }
                            return result;
                        });
                }
                nativeTrackAlbumHookReady=true;
                emit("AUDIO_NATIVE_TRACK_ALBUM_HOOK","TRACK_ALBUM","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_ALBUM_HOOK","TRACK_ALBUM","NO_HOOK");
            }
        }
        if (!nativeTrackAlbumFieldAttempted) {
            nativeTrackAlbumFieldAttempted=true;
            try {
                Class<?> track=Class.forName("ru.yandex.music.data.audio.o",false,loader);
                Class<?> album=Class.forName("ru.yandex.music.data.audio.Album",false,loader);
                NativeTrackAlbumFieldWitness.Result witness=
                    NativeTrackAlbumFieldWitness.findUniqueFinalField(track,album);
                String status=witness.status;
                if(witness.field!=null)
                    status=STAGE_B_AUDIO.setExactNativeTrackAlbumField(
                        witness.field,album);
                emit("AUDIO_NATIVE_TRACK_ALBUM_FIELD_WITNESS",
                    "TRACK_ALBUM",status);
            } catch(Throwable unavailable) {
                emit("AUDIO_NATIVE_TRACK_ALBUM_FIELD_WITNESS",
                    "TRACK_ALBUM","NO_HOOK");
            }
        }
        if (!nativeTrackAlbumCopyHookAttempted) {
            nativeTrackAlbumCopyHookAttempted=true;
            try {
                Class<?> track=Class.forName("ru.yandex.music.data.audio.o",false,loader);
                Class<?> album=Class.forName("ru.yandex.music.data.audio.Album",false,loader);
                Class<?> format=Class.forName("fCa",false,loader);
                Method copy=track.getDeclaredMethod("new",track,long.class,album,
                    java.util.List.class,format,int.class);
                copy.setAccessible(true);
                hook(copy).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // exact original copy path once
                        try {
                            if (result!=null && track.isInstance(result))
                                STAGE_B_AUDIO.onNativeTrackAlbumConstructed(
                                    result,chain.getArg(2));
                        } catch (Throwable ignored) { }
                        return result;
                    });
                nativeTrackAlbumCopyHookReady=true;
                emit("AUDIO_NATIVE_TRACK_ALBUM_COPY_HOOK","TRACK_ALBUM_COPY","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_ALBUM_COPY_HOOK","TRACK_ALBUM_COPY","NO_HOOK");
            }
        }
        if (!nativeTrackFlowHookReady) {
            try {
                Class<?> collector=Class.forName("Dp0",false,loader);
                Class<?> continuation=Class.forName(
                    "kotlin.coroutines.Continuation",false,loader);
                Method emit=collector.getDeclaredMethod("emit",Object.class,continuation);
                emit.setAccessible(true);
                hook(emit).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try { STAGE_B_AUDIO.onNativeTrackFlowEmission(chain.getArg(0)); }
                        catch (Throwable ignored) { }
                        Object result=chain.proceed();
                        // Re-evaluate only the still-current successful Player
                        // setter. Stage B has now observed this exact Track's
                        // Flow emission; the bridge rejects any post-prepare
                        // or superseded generation.
                        try {
                            NATIVE_RENDERER_EVIDENCE
                                .refreshEarlyOriginalPublisherTrackIdCandidate();
                        } catch(Throwable ignored) { }
                        return result;
                    });
                nativeTrackFlowHookReady=true;
                emit("AUDIO_NATIVE_TRACK_FLOW_HOOK","TRACK_FLOW","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_FLOW_HOOK","TRACK_FLOW","NO_HOOK");
            }
        }
        if (!nativeTrackContinuationHookReady) {
            try {
                // Signed 2025.10.4 Gp0.new invokes Fp0.<init>(Gp0,Oe2)
                // before its potentially suspending Hp0.const call.
                Class<?> owner=Class.forName("Fp0",false,loader);
                java.lang.reflect.Constructor<?> constructor=
                    owner.getDeclaredConstructor(
                        Class.forName("Gp0",false,loader),
                        Class.forName("Oe2",false,loader));
                constructor.setAccessible(true);
                hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // exactly one original ctor
                        try {
                            STAGE_B_AUDIO.onNativeTrackContinuationConstructed(
                                chain.getThisObject());
                        } catch (Throwable ignored) { }
                        return result;
                    });
                nativeTrackContinuationHookReady=true;
                emit("AUDIO_NATIVE_TRACK_CONTINUATION_HOOK",
                     "TRACK_CONTINUATION","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_CONTINUATION_HOOK",
                     "TRACK_CONTINUATION","NO_HOOK");
            }
        }
        if (!nativeTrackContinuationResumeHookReady) {
            try {
                Class<?> continuation=Class.forName("Fp0",false,loader);
                Method resume=continuation.getDeclaredMethod("invokeSuspend",Object.class);
                resume.setAccessible(true);
                hook(resume).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object current=chain.getThisObject();
                        boolean entered=false;
                        try {
                            STAGE_B_AUDIO.enterNativeTrackSourceRequest(null,current);
                            entered=true;
                        } catch(Throwable ignored) { }
                        try {
                            return chain.proceed();
                        } finally {
                            if(entered) {
                                try { STAGE_B_AUDIO.exitNativeTrackSourceRequest(); }
                                catch(Throwable ignored) { }
                            }
                        }
                    });
                nativeTrackContinuationResumeHookReady=true;
                emit("AUDIO_NATIVE_TRACK_RESUME_HOOK",
                     "TRACK_CONTINUATION_RESUME","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_RESUME_HOOK",
                     "TRACK_CONTINUATION_RESUME","NO_HOOK");
            }
        }
        if (!nativeTrackRequestHookReady) {
            try {
                Class<?> owner=Class.forName("Gp0",false,loader);
                Class<?> track=Class.forName("ru.yandex.music.data.audio.o",false,loader);
                Class<?> context=Class.forName("Oe2",false,loader);
                Method request=owner.getDeclaredMethod("new",owner,track,context);
                request.setAccessible(true);
                hook(request).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object selectedTrack=chain.getArg(1);
                        try {
                            STAGE_B_AUDIO.enterNativeTrackSourceRequest(
                                selectedTrack,chain.getArg(2));
                        }
                        catch (Throwable ignored) { }
                        try {
                            return chain.proceed();
                        } finally {
                            try { STAGE_B_AUDIO.exitNativeTrackSourceRequest(); }
                            catch (Throwable ignored) { }
                        }
                    });
                nativeTrackRequestHookReady=true;
                emit("AUDIO_NATIVE_TRACK_REQUEST_HOOK","TRACK_REQUEST","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_REQUEST_HOOK","TRACK_REQUEST","NO_HOOK");
            }
        }
        installNativeTcaCreatorScopeHook(loader);
        if (!nativeTrackWrapperHookReady) {
            try {
                Class<?> wrapper=Class.forName("tCa",false,loader);
                java.lang.reflect.Constructor<?> constructor=
                    wrapper.getDeclaredConstructor(String.class);
                constructor.setAccessible(true);
                hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean creatorScope=STAGE_B_AUDIO.hasNativeTcaCreatorOwnerScope();
                        boolean creatorTrackScope=false;
                        if(creatorScope) {
                            Object track=null;
                            int fieldStatus=3;
                            try {
                                Object ownerArgument=STAGE_B_AUDIO.currentNativeTcaCreatorOwner();
                                java.lang.reflect.Field field=nativeTcaCreatorTrackField;
                                if(ownerArgument!=null && field!=null
                                        && field.getDeclaringClass().isInstance(ownerArgument)) {
                                    track=field.get(ownerArgument);
                                    fieldStatus=track==null?2:
                                        (field.getType().isInstance(track)?1:3);
                                    if(fieldStatus!=1)track=null;
                                } else if(ownerArgument==null) {
                                    fieldStatus=2;
                                }
                            } catch(Throwable ignored) {
                                track=null;
                                fieldStatus=3;
                            }
                            try {
                                STAGE_B_AUDIO.enterNativeTcaCreatorTrackScope(track,fieldStatus);
                                creatorTrackScope=true;
                            } catch(Throwable ignored) { }
                        }
                        NativeCurrentSong.Snapshot constructorObservedSong=creatorScope
                            ?CURRENT_CUSTOMER_SONG.snapshot():null;
                        Object originalConstructorKey=chain.getArg(0);
                        try {
                            Object result=chain.proceed();
                            try { STAGE_B_AUDIO.onNativeTrackWrapperCreated(
                                chain.getThisObject(),originalConstructorKey); }
                            catch (Throwable ignored) { }
                            if(creatorScope)
                                emitPublicTrackIdCandidate("TCA_CREATOR_CONSTRUCTOR_KEY",
                                    "constructor.String",originalConstructorKey,
                                    "EXACT_TCA_CREATOR_SCOPE",null,null,null,
                                    constructorObservedSong);
                            return result;
                        } finally {
                            if(creatorTrackScope) {
                                try { STAGE_B_AUDIO.exitNativeTcaCreatorTrackScope(); }
                                catch(Throwable ignored) { }
                            }
                        }
                    });
                nativeTrackWrapperHookReady=true;
                emit("AUDIO_NATIVE_TRACK_WRAPPER_HOOK","TRACK_WRAPPER","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_TRACK_WRAPPER_HOOK","TRACK_WRAPPER","NO_HOOK");
            }
        }
        if (!nativeMainContinuationHookReady) {
            try {
                // Issuer-signed 2025.10.4 download2.o.for invokes
                // RAa.<init>(download2.o,Oe2) before coroutine suspension.
                Class<?> continuation=Class.forName("RAa",false,loader);
                java.lang.reflect.Constructor<?> ctor=continuation.getDeclaredConstructor(
                    Class.forName("com.yandex.music.shared.player.download2.o",false,loader),
                    Class.forName("Oe2",false,loader));
                ctor.setAccessible(true);
                hook(ctor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // original ctor exactly once
                        try {
                            STAGE_B_AUDIO.onNativeMainContinuationConstructed(
                                chain.getThisObject());
                        } catch (Throwable ignored) { }
                        return result;
                    });
                nativeMainContinuationHookReady=true;
                emit("AUDIO_NATIVE_MAIN_CONTINUATION_HOOK",
                     "MAIN_CONTINUATION","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_MAIN_CONTINUATION_HOOK",
                     "MAIN_CONTINUATION","NO_HOOK");
            }
        }
        if (!nativeMainContinuationResumeHookReady) {
            try {
                Class<?> continuation=Class.forName("RAa",false,loader);
                Method resume=continuation.getDeclaredMethod("invokeSuspend",Object.class);
                resume.setAccessible(true);
                hook(resume).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object current=chain.getThisObject();
                        boolean entered=false;
                        try {
                            STAGE_B_AUDIO.enterNativeMainSourceRequest(null,current);
                            entered=true;
                        } catch(Throwable ignored) { }
                        try {
                            return chain.proceed();
                        } finally {
                            if(entered) {
                                try { STAGE_B_AUDIO.exitNativeMainSourceRequest(); }
                                catch(Throwable ignored) { }
                            }
                        }
                    });
                nativeMainContinuationResumeHookReady=true;
                emit("AUDIO_NATIVE_MAIN_RESUME_HOOK",
                     "MAIN_CONTINUATION_RESUME","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_NATIVE_MAIN_RESUME_HOOK",
                     "MAIN_CONTINUATION_RESUME","NO_HOOK");
            }
        }
        if (!nativeMainSourceHookReady) {
            try {
                Class<?> owner=Class.forName(
                    "com.yandex.music.shared.player.download2.o",false,loader);
                Class<?> queueContext=Class.forName("qX8$d",false,loader);
                Class<?> wrapper=Class.forName("tCa",false,loader);
                Class<?> format=Class.forName("f6a",false,loader);
                Class<?> policy=Class.forName("n26",false,loader);
                Class<?> context=Class.forName("Oe2",false,loader);
                Method mainSource=owner.getDeclaredMethod(
                    "for",owner,queueContext,wrapper,format,policy,context);
                mainSource.setAccessible(true);
                hook(mainSource).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            STAGE_B_AUDIO.enterNativeMainSourceRequest(
                                chain.getArg(2),chain.getArg(5));
                        }
                        catch (Throwable ignored) { }
                        try {
                            return chain.proceed();
                        } finally {
                            try { STAGE_B_AUDIO.exitNativeMainSourceRequest(); }
                            catch (Throwable ignored) { }
                        }
                    });
                nativeMainSourceHookReady=true;
                emit("AUDIO_NATIVE_MAIN_SOURCE_HOOK","MAIN_SOURCE","REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_NATIVE_MAIN_SOURCE_HOOK","MAIN_SOURCE","NO_HOOK");
            }
        }
    }

    private void installExactOriginalChildCoroutineSourceWitness(ClassLoader loader) {
        if(originalChildCoroutineSourceHookReady)return;
        try {
            Class<?> targets=Class.forName("pro.celikom.a1exitwitness.PrivateOriginalChildSourceTarget",
                false,ExitCallsiteWitness.class.getClassLoader());
            Field ownerName=targets.getDeclaredField("OWNER"),fieldName=targets.getDeclaredField("SOURCE_FIELD");
            Field parameterNames=targets.getDeclaredField("CTOR_TYPES"),parameterIndex=targets.getDeclaredField("SOURCE_PARAMETER_INDEX");
            ownerName.setAccessible(true);fieldName.setAccessible(true);
            parameterNames.setAccessible(true);parameterIndex.setAccessible(true);
            Class<?> coroutine=Class.forName((String)ownerName.get(null),false,loader);
            Class<?> source=Class.forName("iLb",false,loader);
            Field capture=coroutine.getDeclaredField((String)fieldName.get(null));
            if(capture.getType()!=source || java.lang.reflect.Modifier.isStatic(capture.getModifiers())
                    || !java.lang.reflect.Modifier.isFinal(capture.getModifiers()))
                throw new NoSuchFieldException("SIGNED_CHILD_SOURCE_CAPTURE_REQUIRED");
            capture.setAccessible(true);
            String[] expected=(String[])parameterNames.get(null);
            int index=parameterIndex.getInt(null);
            java.lang.reflect.Constructor<?> exact=null;
            for(java.lang.reflect.Constructor<?> candidate:coroutine.getDeclaredConstructors()) {
                Class<?>[] actual=candidate.getParameterTypes();
                if(actual.length!=expected.length)continue;
                boolean same=true;
                for(int i=0;i<actual.length;i++)
                    if(!actual[i].getName().equals(expected[i]))same=false;
                if(!same)continue;
                if(exact!=null || index<0 || index>=actual.length || actual[index]!=source)
                    throw new NoSuchMethodException("SIGNED_CHILD_SOURCE_CTOR_AMBIGUOUS");
                exact=candidate;
            }
            if(exact==null)throw new NoSuchMethodException("SIGNED_CHILD_SOURCE_CTOR_REQUIRED");
            Method resume=coroutine.getDeclaredMethod("invokeSuspend",Object.class);
            if(resume.getReturnType()!=Object.class || java.lang.reflect.Modifier.isStatic(resume.getModifiers()))
                throw new NoSuchMethodException("SIGNED_CHILD_RESUME_REQUIRED");
            exact.setAccessible(true);resume.setAccessible(true);
            if(!originalChildCoroutineConstructorHookReady) {
                hook(exact).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed();
                        try {
                            Object instance=chain.getThisObject();
                            STAGE_B_AUDIO.onOriginalChildCoroutineConstructed(
                                instance,chain.getArg(index),capture.get(instance));
                        } catch(Throwable ignored) { }
                        return result;
                    });
                originalChildCoroutineConstructorHookReady=true;
            }
            hook(resume).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object instance=chain.getThisObject(),captured=null;
                    try {captured=capture.get(instance);} catch(Throwable ignored) { }
                    STAGE_B_AUDIO.enterOriginalChildCoroutineResume(instance,captured);
                    try {return chain.proceed();}
                    finally {STAGE_B_AUDIO.exitOriginalChildCoroutineResume();}
                });
            originalChildCoroutineSourceHookReady=true;
            emit("AUDIO_ORIGINAL_CHILD_COROUTINE_HOOK","SOURCE_CAPTURE","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_ORIGINAL_CHILD_COROUTINE_HOOK","SOURCE_CAPTURE","NO_HOOK");
        }
    }

    /**
     * The descriptor factory's return value is the exact factory instance
     * associated with the selected original descriptor. Do not assume it is
     * the receiver of the separately observed vendor nested factory method.
     * Resolve its unique zero-argument method returning the exact original
     * RetryingBalancingDataSource type, then hook that concrete product call.
     * Stage B still binds by Java identity: only this exact receiver can join
     * the descriptor's factory result to the newly created DataSource.
     */
    private void installExactExoFactoryProductWitness(Object factoryObject,
            ClassLoader loader) {
        if (factoryObject == null || loader == null) return;
        try {
            Class<?> source = Class.forName(
                "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource",
                false, loader);
            java.util.ArrayList<Class<?>> sourceContracts =
                new java.util.ArrayList<>();
            String[] contractNames = {
                "androidx.media3.datasource.DataSource",
                "com.google.android.exoplayer2.upstream.DataSource"
            };
            for (String contractName : contractNames) {
                try {
                    Class<?> contract = Class.forName(contractName, false, loader);
                    if (contract.isAssignableFrom(source))
                        sourceContracts.add(contract);
                } catch (Throwable ignored) { }
            }
            NativeExoFactoryProductWitness.Resolution resolution =
                NativeExoFactoryProductWitness.resolve(factoryObject, source,
                    sourceContracts.toArray(new Class<?>[0]));
            if (resolution.method == null) {
                emit("AUDIO_EXO_FACTORY_PRODUCT_HOOK", "METHOD",
                    resolution.candidateCount == 0 ? "NO_EXACT_METHOD" : "AMBIGUOUS");
                return;
            }
            Method product = resolution.method;
            product.setAccessible(true);
            synchronized (exactExoFactoryProductMethods) {
                if (!exactExoFactoryProductMethods.contains(product)) {
                    hook(product).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result = chain.proceed(); // original factory exactly once
                            try {
                                if (result != null && source.isInstance(result)) {
                                    Object exactFactory = chain.getThisObject();
                                    STAGE_B_AUDIO.onExoSourceInstanceCreated(
                                        result, exactFactory);
                                    // Construction does NOT mean playback.
                                    // Even this dynamically resolved factory
                                    // product may be a prefetched sibling.
                                    // The sole deferred-issue consumption is
                                    // at the exact first Exo open() hook below.
                                    // Never claim alternate bytes here.
                                }
                            } catch (Throwable ignored) { }
                            return result;
                        });
                    exactExoFactoryProductMethods.add(product);
                }
            }
            emit("AUDIO_EXO_FACTORY_PRODUCT_HOOK", "METHOD", "REGISTERED");
        } catch (Throwable ignored) {
            emit("AUDIO_EXO_FACTORY_PRODUCT_HOOK", "METHOD", "NO_HOOK");
        }
    }

    // Read-only platform decoder/output state. No PCM, buffer content,
    // paths, URLs, MediaFormat fields beyond finite MIME categories, or
    // audio mutation. These counts do not claim selected original source.
    private boolean platformAudioOutputWitnessAttempted;
    private boolean mediaSessionControlWitnessAttempted;
    private final Set<Method> mediaSessionSetCallbackHookedMethods = new HashSet<>();
    private final Set<Method> mediaSessionCallbackHookedMethods = new HashSet<>();
    private static boolean sameCustomerSongSnapshot(NativeCurrentSong.Snapshot left,
            NativeCurrentSong.Snapshot right) {
        return left!=null&&right!=null&&left.revision==right.revision
            &&left.id.equals(right.id);
    }

    private static boolean ownerPlayerStopDispatched(String result) {
        return "EXACT_ACTIVE_PLAYER_STOP_DISPATCHED".equals(result)
            ||"EXACT_MEDIASESSION_STOP_DISPATCHED".equals(result);
    }

    private static final class PublisherStartAttempt {
        final NativeCurrentSong.Snapshot pinned;
        final NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket;
        final NativeOwnerControlPlane control;
        final android.media.session.MediaSession selectedSession;
        final NativePublisherTransport.ReloadTicket reloadTicket;
        boolean positionSeekRequested;
        String lastSourceResult="WAITING_NEW_SOURCE_SETTER";
        PublisherStartAttempt(NativeCurrentSong.Snapshot pinned,
                NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket,
                NativeOwnerControlPlane control,
                android.media.session.MediaSession selectedSession,
                NativePublisherTransport.ReloadTicket reloadTicket) {
            this.pinned=pinned;this.sourceTicket=sourceTicket;this.control=control;
            this.selectedSession=selectedSession;this.reloadTicket=reloadTicket;
        }
    }
    private static final class PublisherRestoreAttempt {
        final NativeCurrentSong.Snapshot pinned;
        final Object selectedSession;
        final String mediaId,callbackName;
        final NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket;
        final NativePublisherTransport.ReloadTicket reloadTicket;
        final long armedAtMs;
        boolean callbackSeen,fileInfoRequestSeen,originalFileInfoResponseSeen,finished;
        boolean positionSeekRequested;
        long callbackAtMs,fileInfoRequestAtMs,fileInfoResponseAtMs;
        long sourceGenerationAtFileInfoResponse=-1L;
        String lastSourceResult="WAITING_NEW_SOURCE_SETTER";
        PublisherRestoreAttempt(NativeCurrentSong.Snapshot pinned,Object session,
                String mediaId,String callbackName,
                NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket,
                NativePublisherTransport.ReloadTicket reloadTicket) {
            this.pinned=pinned;this.selectedSession=session;this.mediaId=mediaId;
            this.callbackName=callbackName;this.sourceTicket=sourceTicket;
            this.reloadTicket=reloadTicket;
            armedAtMs=android.os.SystemClock.elapsedRealtime();
        }
    }
    // A1-598: only the exact already-selected song whose audio has JUST
    // become approved may request a single same-song publisher reprepare.
    private final NativeApprovedSongSourceRefreshGate approvedSourceRefreshGate=
        new NativeApprovedSongSourceRefreshGate();
    private NativeCelikomBackgroundPresence approvedRefreshBackground;
    private android.content.Context approvedRefreshContext;
    private final Runnable approvedRefreshListener=this::onApprovedSourceStatusChanged;
    private ApprovedSourceRefreshAttempt approvedRefreshAttempt;

    private static final class ApprovedSourceRefreshAttempt {
        final NativeCurrentSong.Snapshot song;
        final NativeOwnerControlPlane control;
        final NativeRendererStreamEvidence.FreshPublisherSourceTicket source;
        final android.media.session.MediaSession session;
        final String exactIdB,accountScope;
        final long ownerEpoch;
        NativePublisherTransport.ReloadTicket reload;
        boolean dispatched,positionSeekRequested;
        ApprovedSourceRefreshAttempt(NativeCurrentSong.Snapshot song,
                NativeOwnerControlPlane control,
                NativeRendererStreamEvidence.FreshPublisherSourceTicket source,
                android.media.session.MediaSession session,String exactIdB,
                String accountScope,long ownerEpoch) {
            this.song=song;this.control=control;this.source=source;
            this.session=session;this.exactIdB=exactIdB;
            this.accountScope=accountScope;this.ownerEpoch=ownerEpoch;
        }
    }

    /** Called on the existing background status MAIN callback, never audio I/O. */
    private void onApprovedSourceStatusChanged() {
        queueApprovedUiPlaybackCheck();
        try {observeApprovedUiCatalogueStatus();} catch(Throwable ignored) {}
        NativeCelikomBackgroundPresence background=approvedRefreshBackground;
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        if(background==null||control==null||state==null||state.song==null
                ||!state.signedIn||!control.hasSession()
                ||!control.enabled()||ownerManualStopped
                ||state.ownerEpoch!=control.ownerEpoch()) {
            approvedSourceRefreshGate.clear();
            return;
        }
        synchronized(ownerRestoreLock) {
            if(ownerRestoreAttempt!=null||ownerPublisherStartAttempt!=null
                    ||ownerManualRestartRequested||approvedRefreshAttempt!=null)
                return;
        }
        String exact=NATIVE_RENDERER_EVIDENCE.currentExactPublisherTrackIdForSource();
        if(exact==null||!NativeFileInfoReplacementPolicy.allowsTrackId(exact))
            return;
        String scope=NativeCelikomBackgroundPresence.sessionScope(
            approvedRefreshContext,control);
        if(scope==null||scope.isEmpty())return;
        NativeRendererStreamEvidence.FreshPublisherSourceTicket selected=
            NATIVE_RENDERER_EVIDENCE.armFreshPublisherSourceReload(exact);
        if(selected==null)return;
        NativeWindowSongPresence window=background.presence();
        NativeWindowSongPresence.View catalogue=window.view();
        NativeTrackContributionPresence.View contribution=
            background.contributionViewFor(state);
        boolean exactCatalogue=window.matchesPublisher(state.song.id,exact,
            state.revision,state.ownerEpoch);
        boolean exactContribution=exact.equals(currentA1513IdBForStatusRead(state));
        String status=null;
        if(exactCatalogue&&!catalogue.refreshing)
            status=catalogue.status;
        if(exactContribution&&contribution.available&&!contribution.refreshing) {
            String audio=contribution.audioStatus;
            if("approved".equals(audio)||status==null)status=audio;
        }
        if(status==null)return;
        String identity=scope+"|"+state.song.id+"|"+state.revision+"|"
            +state.ownerEpoch+"|"+exact;
        if(!approvedSourceRefreshGate.observe(identity,selected.previousSource,
                selected.previousGeneration,status))return;
        // A newer approved status can arrive after this same source has
        // already opened CELIKOM bytes. Never restart correct audio.
        if(MODE_TRANSITION_READ_WITNESS.hasSelectedCelikomPositiveRead(
                selected.previousGeneration,state.ownerEpoch)) {
            emitFileInfoCorrelation(exact,"A1_598_APPROVED_SOURCE_REFRESH",
                "ALREADY_SELECTED_CELIKOM_BYTES_NO_ACTION");
            return;
        }

        android.media.session.MediaSession session=selectedPublisherMediaSession();
        if(session==null||!isApprovedSourceSessionPlaying(session,false))return;
        ApprovedSourceRefreshAttempt attempt=new ApprovedSourceRefreshAttempt(
            state.song,control,selected,session,exact,scope,state.ownerEpoch);
        synchronized(ownerRestoreLock) {
            if(approvedRefreshAttempt!=null)return;
            approvedRefreshAttempt=attempt;
        }
        emitFileInfoCorrelation(exact,"A1_598_APPROVED_SOURCE_REFRESH",
            "CURRENT_SONG_NEW_APPROVAL_GRANT_REQUESTED");
        control.whenCurrentTrackAudioReady(exact,ready->
            onApprovedSourceGrantReady(attempt,ready));
        // Owner epoch invalidation intentionally suppresses stale network
        // callbacks. Do not retain an orphan attempt forever after Stop/logout.
        new android.os.Handler(Looper.getMainLooper()).postDelayed(()->{
            synchronized(ownerRestoreLock) {
                if(approvedRefreshAttempt!=attempt||attempt.dispatched)return;
            }
            finishApprovedSourceRefresh(attempt,false,
                "GRANT_WAIT_TIMEOUT_OR_OWNER_SUPERSEDED");
        },4500L);
    }

    // A1-603: UI-only wakeups, no extra source selection, reads, requests or
    // timer. The same latch is consumed by WebPanel and notification.
    private static final ModeTransitionSourceReadWitness.UiPlaybackLatch APPROVED_UI_PLAYBACK=
        new ModeTransitionSourceReadWitness.UiPlaybackLatch();
    private final java.util.concurrent.atomic.AtomicBoolean approvedUiCheckQueued=
        new java.util.concurrent.atomic.AtomicBoolean();

    // A1-611: a weak reference to the witness that established the existing
    // exact selected-read+PLAYING latch. It supplies the current MediaSession
    // for read-only rendering, not a new identity resolver or audio hook.
    private static volatile java.lang.ref.WeakReference<ExitCallsiteWitness> approvedUiWitnessOwner=
        new java.lang.ref.WeakReference<>(null);

    /** The proved playing publisher belongs to this exact selected snapshot,
     * session, account and owner. Never copy a metadata candidate or ID-B into
     * the action identity, nor confer permission to upload/suggest. */
    static String confirmedUiPlaybackPublisherFor(NativeCurrentSong.State state,String scope) {
        NativeOwnerControlPlane control=nativeOwnerControl;
        if(control==null||!control.enabled())return null;
        ExitCallsiteWitness witness=approvedUiWitnessOwner.get();
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(witness==null||witness.ownerManualStopped||state==null||state.song==null||live==null||live.song!=state.song
                ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch
                ||!state.signedIn||!live.signedIn||state.sessionSuspended||live.sessionSuspended
                ||control==null||!control.enabled()||!control.hasSession()
                ||control.ownerEpoch()!=state.ownerEpoch||witness==null
                ||scope==null||scope.isEmpty()
                ||!scope.equals(NativeCelikomBackgroundPresence.sessionScope(
                    witness.approvedRefreshContext,control)))return null;
        Object session=witness.selectedPublisherMediaSession();
        String id=APPROVED_UI_PLAYBACK.confirmedPublisherFor(state.song,state.revision,
            state.ownerEpoch,scope,session,live.hasPublisherIdentity()?live.publisherTrackId:null);
        NativeCurrentSong.State after=CURRENT_CUSTOMER_SONG.state();
        return id!=null&&after!=null&&after.song==state.song&&after.revision==state.revision
            &&after.ownerEpoch==state.ownerEpoch&&after.signedIn&&!after.sessionSuspended
            &&(!after.hasPublisherIdentity()||id.equals(after.publisherTrackId))
            &&control==nativeOwnerControl&&control.ownerEpoch()==state.ownerEpoch
            &&control.hasSession()&&control.enabled()&&!witness.ownerManualStopped
            &&session==witness.selectedPublisherMediaSession()?id:null;
    }

    // A1-604: track the actual audio moderation transition, independently of
    // whether either UI is open. Do not equate missing playback proof with
    // pending moderation for every already-approved catalogue song.
    private static final ModeTransitionSourceReadWitness.UiApprovalTransition APPROVED_UI_TRANSITION=
        new ModeTransitionSourceReadWitness.UiApprovalTransition();

    static boolean approvalUiWaitingForPlayback(NativeCurrentSong.State state,
            String publisherId,String scope,String audioStatus) {
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        if(state==null||live==null||live.song!=state.song
                ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch)return false;
        if(control==null||!control.hasSession()) {
            APPROVED_UI_TRANSITION.shouldHold(null,-1L,-1L,null,null,null,false);
            return false;
        }
        // Stop/Start or temporary MediaSession loss is not a moderation change.
        // Do not present or clear a wait while the owner/session is not active.
        // The real playback proof below remains strictly owner-epoch scoped.
        if(!live.signedIn||!control.enabled()||live.sessionSuspended
                ||control.ownerEpoch()!=state.ownerEpoch||scope==null||scope.isEmpty())return false;
        // The metadata catalogue can report UNKNOWN or the wrong edition's
        // NONE while the selected playback is already positively confirmed.
        // Use the independently proved ID only for the existing UI transition,
        // and never clear it on a metadata-only conflict.
        String confirmed=confirmedUiPlaybackPublisherFor(state,scope);
        return APPROVED_UI_TRANSITION.shouldHold(state.song,state.revision,state.ownerEpoch,
            confirmed!=null?confirmed:publisherId,scope,
            confirmed!=null?"approved":audioStatus,confirmed!=null);
    }

    private void observeApprovedUiCatalogueStatus() {
        if(ownerManualStopped)return; // A1-613: no approval playback UI observer in STOP.
        NativeCelikomBackgroundPresence background=approvedRefreshBackground;
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        if(background==null||control==null||state==null||state.song==null)return;
        NativeWindowSongPresence window=background.presence();
        String id=window.publisherForStatus(state.song.id,state.revision,state.ownerEpoch);
        NativeWindowSongPresence.View catalogue=window.view();
        String status=NativeWindowSongPresence.selectedVersionStatus(
            catalogue.refreshing?"unknown":catalogue.status,state.versionStatus,
            state.hasPublisherIdentity()&&!state.versionStatusRefreshing,
            CURRENT_CUSTOMER_SONG.hasSignedGrantApproval(state.song,state.ownerEpoch));
        approvalUiWaitingForPlayback(state,id,
            NativeCelikomBackgroundPresence.sessionScope(approvedRefreshContext,control),status);
    }

    private void queueApprovedUiPlaybackCheck() {
        // A1-613: STOP must not enqueue new playback-presentation work.
        if(ownerManualStopped)return;
        if(!approvedUiCheckQueued.compareAndSet(false,true))return;
        if(!new android.os.Handler(Looper.getMainLooper()).post(()->{
            approvedUiCheckQueued.set(false);
            try { checkApprovedUiPlayback(); } catch(Throwable ignored) { }
        }))approvedUiCheckQueued.set(false);
    }

    private ModeTransitionSourceReadWitness.UiOpenCall beginApprovedUiOpen(Object source,long epoch,
            boolean enabled) {
        try {
            if(enabled&&!ownerManualStopped)return MODE_TRANSITION_READ_WITNESS.beginUiOpen(source,epoch);
        }catch(Throwable ignored){}
        return null;
    }
    private void finishApprovedUiOpen(ModeTransitionSourceReadWitness.UiOpenCall call,long epoch,
            boolean enabled) {
        if(call==null)return;
        try {MODE_TRANSITION_READ_WITNESS.completeUiOpen(call,epoch,enabled&&!ownerManualStopped);}
        catch(Throwable ignored){}
        finally {MODE_TRANSITION_READ_WITNESS.abandonUiOpen(call);}
    }

    // A1-607: observe the existing synchronous read call only while an
    // unresolved moderation wait exists. Never call open/read/close ourselves.
    private ModeTransitionSourceReadWitness.UiReadCall beginApprovedUiRead(
            Object dataSource,Object buffer,int offset,int requested) {
        try {
            NativeOwnerControlPlane control=nativeOwnerControl;
            if(!ownerManualStopped&&control!=null&&control.enabled()&&(APPROVED_UI_TRANSITION.hasWaiting()
                    ||MODE_TRANSITION_READ_WITNESS.hasUnobservedUiOpen(dataSource,control.ownerEpoch())))
                return MODE_TRANSITION_READ_WITNESS.beginUiRead(
                    dataSource,buffer,offset,requested,control.ownerEpoch());
        }catch(Throwable ignored) {}
        return null;
    }

    private void finishApprovedUiRead(ModeTransitionSourceReadWitness.UiReadCall call,
            Object dataSource,Object result) {
        if(call==null)return;
        try {
            NativeOwnerControlPlane control=nativeOwnerControl;
            long epoch=control==null?-1L:control.ownerEpoch();
            int bytes=result instanceof Integer?(Integer)result:0;
            boolean uiEnabled=!ownerManualStopped&&control!=null&&control.enabled();
            MODE_TRANSITION_READ_WITNESS.completeUiRead(call,bytes,epoch,uiEnabled);
            if(uiEnabled&&bytes>0&&MODE_TRANSITION_READ_WITNESS.takeUiReadWake(dataSource,epoch))
                queueApprovedUiPlaybackCheck();
        }catch(Throwable ignored) {}
        finally {MODE_TRANSITION_READ_WITNESS.abandonUiRead(call);}
    }

    private String lastApprovedUiCheckReason="";
    private void traceApprovedUiCheck(NativeCurrentSong.State state,String reason) {
        if(state==null||!APPROVED_UI_TRANSITION.hasWaiting())return;
        String key=state.revision+"|"+state.ownerEpoch+"|"+reason;
        if(key.equals(lastApprovedUiCheckReason))return;
        lastApprovedUiCheckReason=key;
        emitCurrentSongStatusTrace(state,"A1_607_UI_PLAYBACK_RECHECK","WAITING",0L,reason);
    }

    // A1-610 independent UI-only anchor. Source selection can stay current
    // when an unrelated setter advances; keep only the exact song/session
    // whose concrete player/holder/period was already proved. Never use a
    // remembered ID alone, nor the contribution consumer's action anchor.
    private static final class UiSelectedSourceAnchor {
        final NativeCurrentSong.Snapshot song;
        final long revision,epoch;
        final String scope,id;
        final java.lang.ref.WeakReference<Object> session;
        final NativeRendererStreamEvidence.ContributionSelection selection;
        UiSelectedSourceAnchor(NativeCurrentSong.State state,String scope,String id,Object session,
                NativeRendererStreamEvidence.ContributionSelection selection) {
            song=state.song;revision=state.revision;epoch=state.ownerEpoch;
            this.scope=scope;this.id=id;this.session=new java.lang.ref.WeakReference<>(session);
            this.selection=selection;
        }
        boolean matches(NativeCurrentSong.State state,String scope,Object session) {
            return song==state.song&&revision==state.revision&&epoch==state.ownerEpoch
                &&this.scope.equals(scope)&&this.session.get()==session;
        }
    }
    private UiSelectedSourceAnchor approvedUiSelectionAnchor;
    private Object[] selectedSourceForApprovedUi(NativeCurrentSong.State state,String scope,Object session) {
        Object[] selected=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(selected!=null&&selected.length>=8&&"MATCH".equals(selected[0]))return selected;
        UiSelectedSourceAnchor saved=approvedUiSelectionAnchor;
        if(saved==null||!saved.matches(state,scope,session)
                ||!currentContributionSelectionMatches(state,saved.id,saved.selection))return selected;
        NativeRendererStreamEvidence.ContributionSelection a=saved.selection;
        return new Object[]{"MATCH",a.source.get(),a.wrapper.get(),a.track.get(),a.album.get(),
            Long.valueOf(a.setterEpoch),saved.id,a.holder.get()};
    }

    private void checkApprovedUiPlayback() {
        if(ownerManualStopped)return; // Also fence an already queued START callback.
        NativeOwnerControlPlane control=nativeOwnerControl;
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        android.media.session.MediaSession session=selectedPublisherMediaSession();
        String scope=NativeCelikomBackgroundPresence.sessionScope(approvedRefreshContext,control);
        APPROVED_UI_PLAYBACK.invalidateUnless(state==null?null:state.song,
            state==null?-1L:state.revision,state==null?-1L:state.ownerEpoch,scope,session);
        if(control==null||state==null||state.song==null||scope==null
                ||!state.signedIn||state.sessionSuspended||!control.enabled()
                ||!control.hasSession()||control.ownerEpoch()!=state.ownerEpoch) {
            traceApprovedUiCheck(state,"OWNER_SESSION_NOT_READY");
            return;
        }
        // Keep both playback fences. The cached snapshot flag resets at song
        // change, so the preceding item's PLAYING cannot release a fresh wait.
        CustomerMediaSessionIdentity sessionIdentity=selectedCustomerMediaSessionIdentity(state.song,true);
        if(sessionIdentity==null||sessionIdentity.session!=session
                ||!"playing".equals(state.playbackStatus)
                ||!isApprovedSourceSessionPlaying(session,false)) {
            traceApprovedUiCheck(state,"SELECTED_SESSION_NOT_PLAYING");
            return;
        }
        Object[] selected=selectedSourceForApprovedUi(state,scope,session);
        if(selected==null||selected.length<8||!"MATCH".equals(selected[0])
                ||!(selected[5] instanceof Long)) {
            traceApprovedUiCheck(state,"SELECTED_SOURCE_NOT_EXACT");
            return;
        }
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(selected[1]);
        if(identity==null||identity.source!=selected[1]||identity.wrapper!=selected[2]
                ||identity.track!=selected[3]||identity.album!=selected[4]
                ||identity.setterEpoch!=((Long)selected[5]).longValue()
                ||!NativeYandexTrackLink.isPublicTrackId(identity.creatorKey)
                ||identity.setterId!=null&&!identity.creatorKey.equals(identity.setterId)
                ||identity.candidateId!=null&&!identity.creatorKey.equals(identity.candidateId)) {
            traceApprovedUiCheck(state,"SOURCE_CREATOR_NOT_EXACT");
            return;
        }
        String id=identity.creatorKey;
        // A1-591 already proves the exact current creator when the original
        // setter has no public ID. Reuse that independently verified read-only
        // identity; never substitute a display/title/nearby prefetch candidate.
        if(selected[6]!=null&&!id.equals(selected[6])) {
            traceApprovedUiCheck(state,"SOURCE_ID_CONFLICT");
            return;
        }
        String exact=selected[6]==null||!state.hasPublisherIdentity()
            ?currentA1513IdBForStatusRead(state):state.publisherTrackId;
        UiSelectedSourceAnchor prior=approvedUiSelectionAnchor;
        if(exact==null&&prior!=null&&prior.matches(state,scope,session)
                &&id.equals(prior.id)&&currentContributionSelectionMatches(state,id,prior.selection))
            exact=id;
        if(!ModeTransitionSourceReadWitness.exactUiPublisher(id,selected[6],exact,
                state.hasPublisherIdentity()?state.publisherTrackId:null)) {
            traceApprovedUiCheck(state,"CURRENT_ID_NOT_EXACT");
            return;
        }
        if(APPROVED_UI_PLAYBACK.confirmedFor(state.song,state.revision,state.ownerEpoch,id,scope))return;
        if(prior==null||!prior.matches(state,scope,session)||!id.equals(prior.id)) {
            NativeRendererStreamEvidence.ContributionSelection anchor=captureContributionSelection(state,id);
            if(anchor!=null)approvedUiSelectionAnchor=new UiSelectedSourceAnchor(state,scope,id,session,anchor);
        }
        Object selectedDataSource=STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
            identity.wrapper,identity.source);
        if(!MODE_TRANSITION_READ_WITNESS.hasExactUiRead(
                selectedDataSource,id,state.ownerEpoch)) {
            traceApprovedUiCheck(state,selectedDataSource==null?"DATASOURCE_NOT_LINKED":
                MODE_TRANSITION_READ_WITNESS.uiReadRecheckReason(selectedDataSource,id,state.ownerEpoch));
            return;
        }
        // Re-read exactly the same active source, song and session before
        // publication, including any late setter ID and exact ID-B fallback.
        Object[] after=selectedSourceForApprovedUi(state,scope,session);
        NativeCurrentSong.State live=CURRENT_CUSTOMER_SONG.state();
        CustomerMediaSessionIdentity liveSession=selectedCustomerMediaSessionIdentity(state.song,true);
        if(after==null||after.length<8||!"MATCH".equals(after[0])
                ||after[1]!=selected[1]||after[2]!=selected[2]
                ||after[3]!=selected[3]||after[4]!=selected[4]
                ||!selected[5].equals(after[5])
                ||after[6]!=null&&!id.equals(after[6])
                ||selected[6]!=null&&!id.equals(after[6])
                ||after[7]!=selected[7]||live==null||live.song!=state.song
                ||live.revision!=state.revision||live.ownerEpoch!=state.ownerEpoch
                ||!live.signedIn||live.sessionSuspended
                ||live.hasPublisherIdentity()&&!id.equals(live.publisherTrackId)
                ||!"playing".equals(live.playbackStatus)
                ||control!=nativeOwnerControl||control.ownerEpoch()!=state.ownerEpoch
                ||!control.enabled()||!control.hasSession()
                ||selectedPublisherMediaSession()!=session
                ||liveSession==null||liveSession.session!=session
                ||liveSession.metadataSequence!=sessionIdentity.metadataSequence
                ||!isApprovedSourceSessionPlaying(session,false)
                ||!scope.equals(NativeCelikomBackgroundPresence.sessionScope(
                    approvedRefreshContext,control))) {
            traceApprovedUiCheck(state,"LIVE_SELECTION_CHANGED");
            return;
        }
        StageBAudioEvidence.CurrentPeriodSourceTrackId identityAfter=
            STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(after[1]);
        if(identityAfter==null||identityAfter.source!=identity.source
                ||identityAfter.wrapper!=identity.wrapper||identityAfter.track!=identity.track
                ||identityAfter.album!=identity.album||identityAfter.setterEpoch!=identity.setterEpoch
                ||!id.equals(identityAfter.creatorKey)
                ||identityAfter.setterId!=null&&!id.equals(identityAfter.setterId)
                ||identityAfter.candidateId!=null&&!id.equals(identityAfter.candidateId)
                ||STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(identity.wrapper,identity.source)
                    !=selectedDataSource
                ||!MODE_TRANSITION_READ_WITNESS.hasExactUiRead(
                    selectedDataSource,id,state.ownerEpoch)) {
            traceApprovedUiCheck(state,"SIGNED_READ_CHANGED");
            return;
        }
        if(APPROVED_UI_PLAYBACK.confirm(state.song,state.revision,state.ownerEpoch,
                id,scope,session,true,true)) {
            approvedUiWitnessOwner=new java.lang.ref.WeakReference<>(this);
            lastApprovedUiCheckReason="";
            emitCurrentSongStatusTrace(live,"A1_603_UI_PLAYBACK_GATE","CONFIRMED",
                0L,"SELECTED_EXACT_CELIKOM_READ_AND_PLAYING");
            approvalUiWaitingForPlayback(live,id,scope,"approved");
            NativeCelikomWebPanel.refreshApprovedPlaybackPresentation();
            if(customerNotification!=null)customerNotification.refresh();
        }
    }

    private boolean isApprovedSourceSessionPlaying(
            android.media.session.MediaSession session,boolean allowBuffering) {
        try {
            if(session==null||!session.isActive())return false;
            android.media.session.MediaController controller=session.getController();
            android.media.session.PlaybackState playing=
                controller==null?null:controller.getPlaybackState();
            return playing!=null&&(playing.getState()
                ==android.media.session.PlaybackState.STATE_PLAYING
                ||allowBuffering&&playing.getState()
                    ==android.media.session.PlaybackState.STATE_BUFFERING);
        }catch(Throwable ignored){return false;}
    }

    private boolean approvedRefreshCurrent(ApprovedSourceRefreshAttempt attempt,
            boolean originalSourceRequired) {
        if(attempt==null||attempt.control!=nativeOwnerControl
                ||!attempt.control.enabled()||ownerManualStopped
                ||attempt.ownerEpoch!=attempt.control.ownerEpoch()
                ||!attempt.control.hasSession()||ownerManualRestartRequested
                ||selectedPublisherMediaSession()!=attempt.session
                ||!isApprovedSourceSessionPlaying(attempt.session,!originalSourceRequired)
                ||!sameCustomerSongSnapshot(attempt.song,CURRENT_CUSTOMER_SONG.snapshot()))
            return false;
        String currentIdB=NATIVE_RENDERER_EVIDENCE
            .currentExactPublisherTrackIdForSource();
        if(currentIdB!=null&&!attempt.exactIdB.equals(currentIdB))return false;
        // A reprepare temporarily has no currently installed Source. Only
        // tolerate that temporary gap AFTER dispatch, never to authorize it.
        if(originalSourceRequired&&currentIdB==null)return false;
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        if(state==null||state.ownerEpoch!=attempt.ownerEpoch
                ||!state.signedIn)return false;
        NativeCelikomBackgroundPresence background=approvedRefreshBackground;
        if(background==null||!attempt.accountScope.equals(
                NativeCelikomBackgroundPresence.sessionScope(
                    approvedRefreshContext,attempt.control)))
            return false;
        synchronized(ownerRestoreLock) {
            if(approvedRefreshAttempt!=attempt
                    ||ownerRestoreAttempt!=null||ownerPublisherStartAttempt!=null)
                return false;
        }
        if(originalSourceRequired) {
            NativeRendererStreamEvidence.FreshPublisherSourceTicket selected=
                NATIVE_RENDERER_EVIDENCE.armFreshPublisherSourceReload(attempt.exactIdB);
            return selected!=null
                &&selected.previousSource==attempt.source.previousSource
                &&selected.previousGeneration==attempt.source.previousGeneration;
        }
        return true;
    }

    private void finishApprovedSourceRefresh(
            ApprovedSourceRefreshAttempt attempt,boolean success,String reason) {
        synchronized(ownerRestoreLock) {
            if(approvedRefreshAttempt!=attempt)return;
            approvedRefreshAttempt=null;
        }
        emitFileInfoCorrelation(attempt.exactIdB,
            "A1_598_APPROVED_SOURCE_REFRESH",
            success?"FRESH_CELIKOM_SELECTED_READ_AND_POSITION_VERIFIED":reason);
    }

    private void onApprovedSourceGrantReady(
            ApprovedSourceRefreshAttempt attempt,String result) {
        if(!approvedRefreshCurrent(attempt,true)) {
            finishApprovedSourceRefresh(attempt,false,"CANCELLED_CHANGED_SOURCE_OR_OWNER");
            return;
        }
        if(!"grant_ready".equals(result)
                ||!attempt.control.hasVerifiedCurrentTrackReplacement(attempt.exactIdB)) {
            finishApprovedSourceRefresh(attempt,false,"EXACT_AUDIO_GRANT_UNAVAILABLE");
            return;
        }
        NativePublisherTransport.ReloadTicket reload=
            NativePublisherTransport.prepareRestore(attempt.session,attempt.song);
        if(reload==null||!reload.canDispatch()||reload.callbackName()==null
                ||!hasPublisherCallbackForSession(
                    attempt.session,reload.callbackName())) {
            finishApprovedSourceRefresh(attempt,false,"CURRENT_SONG_REPREPARE_UNAVAILABLE");
            return;
        }
        if(!approvedRefreshCurrent(attempt,true)) {
            finishApprovedSourceRefresh(attempt,false,"CANCELLED_BEFORE_REPREPARE");
            return;
        }
        attempt.reload=reload;
        String dispatched=reload.dispatchOnce();
        if(!"REPREPARE_REQUESTED".equals(dispatched)
                &&!"PREPARE_AND_PLAY_REQUESTED".equals(dispatched)) {
            finishApprovedSourceRefresh(attempt,false,
                "SAME_SONG_REPREPARE_FAILED_"+dispatched);
            return;
        }
        attempt.dispatched=true;
        emitFileInfoCorrelation(attempt.exactIdB,"A1_598_APPROVED_SOURCE_REFRESH",
            "ONE_SAME_SONG_REPREPARE_DISPATCHED");
        verifyApprovedSourceRefresh(attempt,32);
    }

    private void verifyApprovedSourceRefresh(
            ApprovedSourceRefreshAttempt attempt,int remaining) {
        new android.os.Handler(Looper.getMainLooper()).postDelayed(()->{
            if(!attempt.dispatched||!approvedRefreshCurrent(attempt,false)) {
                finishApprovedSourceRefresh(attempt,false,
                    "CANCELLED_AFTER_SONG_OWNER_OR_PLAYBACK_CHANGE");
                return;
            }
            String selected=NATIVE_RENDERER_EVIDENCE
                .verifyFreshPublisherSourceReload(attempt.source);
            long generation=NATIVE_RENDERER_EVIDENCE.currentOriginalSourceGeneration();
            boolean celikomBytes="FRESH_SOURCE_CURRENT_TRACK_SELECTED".equals(selected)
                &&MODE_TRANSITION_READ_WITNESS.hasSelectedCelikomPositiveRead(
                    generation,attempt.ownerEpoch);
            if(celikomBytes&&attempt.control.hasVerifiedCurrentTrackReplacement(
                    attempt.exactIdB)) {
                if(!attempt.positionSeekRequested) {
                    String seek=attempt.reload.seekToOriginalPosition();
                    if(!"ORIGINAL_POSITION_SEEK_REQUESTED".equals(seek)) {
                        finishApprovedSourceRefresh(attempt,false,
                            "SAME_SONG_POSITION_RESTORE_UNAVAILABLE");
                        return;
                    }
                    attempt.positionSeekRequested=true;
                    verifyApprovedSourceRefresh(attempt,8);
                    return;
                }
                if(attempt.reload.isOriginalPositionRestored(
                        attempt.session,attempt.song)) {
                    finishApprovedSourceRefresh(attempt,true,selected);
                    return;
                }
            }
            if(remaining>1)verifyApprovedSourceRefresh(attempt,remaining-1);
            else finishApprovedSourceRefresh(attempt,false,
                "FRESH_CELIKOM_SOURCE_OR_POSITION_NOT_VERIFIED");
        },250L);
    }

    private final Object ownerRestoreLock=new Object();
    private PublisherRestoreAttempt ownerRestoreAttempt;
    private PublisherStartAttempt ownerPublisherStartAttempt;
    private NativePublisherTransport.ReloadTicket ownerManualRestartTicket;
    private Object ownerManualRestartSession;
    private String ownerManualRestartTrackId;
    private NativeCurrentSong.Snapshot ownerManualRestartSong;
    private NativeRendererStreamEvidence.FreshPublisherSourceTicket
        ownerManualRestartSourceTicket;
    private boolean ownerManualStopVerified;
    private final java.util.WeakHashMap<Object,Boolean> configuredAudioCodecs =
        new java.util.WeakHashMap<>();

    private static boolean ownerMediaPcm(android.media.AudioTrack track) {
        return track.getState()==android.media.AudioTrack.STATE_INITIALIZED
            && track.getAudioFormat()==android.media.AudioFormat.ENCODING_PCM_16BIT
            && track.getAudioAttributes()!=null
            && track.getAudioAttributes().getUsage()==android.media.AudioAttributes.USAGE_MEDIA;
    }
    private static long ownerPlaybackHead(android.media.AudioTrack track) {
        try {return Integer.toUnsignedLong(track.getPlaybackHeadPosition());}
        catch(Throwable ignored) {return -1;}
    }
    private static boolean ownerSinkPlaying(android.media.AudioTrack track) {
        try {return track.getPlayState()==android.media.AudioTrack.PLAYSTATE_PLAYING;}
        catch(Throwable ignored) {return false;}
    }
    private synchronized void installPlatformAudioOutputWitness() {
        if(platformAudioOutputWitnessAttempted
                || !PACKAGE.equals(Application.getProcessName()))return;
        platformAudioOutputWitnessAttempted=true;
        try {
            Method configure=android.media.MediaCodec.class.getDeclaredMethod(
                "configure",android.media.MediaFormat.class,
                android.view.Surface.class,android.media.MediaCrypto.class,int.class);
            hook(configure).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                Object result=chain.proceed(); // unchanged framework configure
                try {
                    Object value=chain.getArg(0);
                    if(value instanceof android.media.MediaFormat) {
                        String mime=((android.media.MediaFormat)value).getString(
                            android.media.MediaFormat.KEY_MIME);
                        if(mime!=null && mime.startsWith("audio/")) {
                            synchronized(configuredAudioCodecs) {
                                configuredAudioCodecs.put(chain.getThisObject(),Boolean.TRUE);
                            }
                            String mimeToken="OTHER_AUDIO";
                            if("audio/mpeg".equals(mime)) {
                                mimeToken="MPEG";
                                NativeTrackIdBetaPolicy.mark(
                                    NativeTrackIdBetaPolicy.Step.CODEC_CONFIG_MPEG);
                            } else if(mime.contains("mp4a") || mime.contains("aac")) {
                                mimeToken="AAC";
                                NativeTrackIdBetaPolicy.mark(
                                    NativeTrackIdBetaPolicy.Step.CODEC_CONFIG_AAC);
                            } else {
                                NativeTrackIdBetaPolicy.mark(
                                    NativeTrackIdBetaPolicy.Step.CODEC_CONFIG_OTHER_AUDIO);
                            }
                            FileInfoPlaybackCorrelation.Binding binding =
                                FILEINFO_CORRELATION.bindCodec(chain.getThisObject());
                            emitPlaybackCorrelation(binding.correlationId,
                                "CODEC_CONFIG",mimeToken+"_"+binding.status);
                        }
                    }
                } catch(Throwable ignored) { }
                return result;
            });
            emit("AUDIO_DECODE_WITNESS","CODEC_CONFIG","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","CODEC_CONFIG","NO_HOOK");
        }
        try {
            Method start=android.media.MediaCodec.class.getDeclaredMethod("start");
            hook(start).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                Object result=chain.proceed(); // no decoder control changes
                try {
                    boolean configured;
                    synchronized(configuredAudioCodecs) {
                        configured=Boolean.TRUE.equals(
                            configuredAudioCodecs.get(chain.getThisObject()));
                    }
                    if(configured) {
                        NativeTrackIdBetaPolicy.mark(
                            NativeTrackIdBetaPolicy.Step.CODEC_AUDIO_START);
                        FileInfoPlaybackCorrelation.Binding binding =
                            FILEINFO_CORRELATION.codecStarted(chain.getThisObject());
                        emitPlaybackCorrelation(binding.correlationId,
                            "CODEC_START",binding.status);
                    }
                } catch(Throwable ignored) { }
                return result;
            });
            emit("AUDIO_DECODE_WITNESS","CODEC_START","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","CODEC_START","NO_HOOK");
        }
        try {
            Method flush=android.media.MediaCodec.class.getDeclaredMethod("flush");
            hook(flush).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                Object result=chain.proceed();
                try {
                    boolean configured;
                    synchronized(configuredAudioCodecs) {
                        configured=Boolean.TRUE.equals(
                            configuredAudioCodecs.get(chain.getThisObject()));
                    }
                    if(configured) {
                        FileInfoPlaybackCorrelation.Binding binding =
                            FILEINFO_CORRELATION.codecEvent(chain.getThisObject(),"FLUSH");
                        emitPlaybackCorrelation(binding.correlationId,
                            "CODEC_FLUSH","LIKELY_SEEK_OR_RESET");
                    }
                } catch(Throwable ignored) { }
                return result;
            });
            emit("AUDIO_DECODE_WITNESS","CODEC_FLUSH","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","CODEC_FLUSH","NO_HOOK");
        }
        try {
            Method play=android.media.AudioTrack.class.getDeclaredMethod("play");
            hook(play).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                Object result=chain.proceed(); // unchanged platform AudioTrack
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.PLATFORM_AUDIOTRACK_PLAY);
                try {
                    if(chain.getThisObject() instanceof android.media.AudioTrack) {
                        android.media.AudioTrack track=(android.media.AudioTrack)chain.getThisObject();
                        FileInfoPlaybackCorrelation.Binding binding =
                            FILEINFO_CORRELATION.bindAudioTrack(track);
                        FILEINFO_CORRELATION.audioTrackEvent(track,"PLAY");
                        emitPlaybackCorrelation(binding.correlationId,
                            "AUDIOTRACK_PLAY",binding.status);
                        if(APPROVED_UI_TRANSITION.hasWaiting())queueApprovedUiPlaybackCheck();
                        long generation=NATIVE_EARLY_ADMISSION.approvedOwnerPcmGeneration();
                        if(!SOURCE_FIRST_BATCH_READ_ONLY && generation>=0
                                && ownerMediaPcm(track) && ownerSinkPlaying(track))
                            OWNER_ALT_PCM.sinkPlayed(track,track.getSampleRate(),
                                track.getChannelCount(),ownerPlaybackHead(track),generation);
                    }
                } catch(Throwable ignored) { }
                return result;
            });
            emit("AUDIO_DECODE_WITNESS","AUDIOTRACK_PLAY","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","AUDIOTRACK_PLAY","NO_HOOK");
        }
        // Keep the legacy alternate-sink observer gated; correlate real sink
        // lifecycle only after the original AudioTrack method has completed.
        for(String methodName:new String[]{"pause","flush","stop","release"}) {
            try {
                Method lifecycle=android.media.AudioTrack.class.getDeclaredMethod(methodName);
                hook(lifecycle).setExceptionMode(
                    XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                    try {
                        if(chain.getThisObject() instanceof android.media.AudioTrack) {
                            android.media.AudioTrack track=(android.media.AudioTrack)chain.getThisObject();
                            OWNER_ALT_PCM.sinkLifecycle(track,methodName.toUpperCase(java.util.Locale.ROOT),
                                ownerPlaybackHead(track));
                        }
                    } catch(Throwable ignored) { }
                    Object result=chain.proceed();
                    try {
                        if(chain.getThisObject() instanceof android.media.AudioTrack) {
                            FileInfoPlaybackCorrelation.Binding binding =
                                FILEINFO_CORRELATION.audioTrackEvent(chain.getThisObject(),
                                    methodName.toUpperCase(java.util.Locale.ROOT));
                            emitPlaybackCorrelation(binding.correlationId,
                                "AUDIOTRACK_"+methodName.toUpperCase(java.util.Locale.ROOT),
                                binding.status);
                        }
                    } catch(Throwable ignored) { }
                    return result;
                });
            } catch(Throwable ignored) { }
        }
        // Legacy PCM write observers remain behind SOURCE_FIRST_BATCH_READ_ONLY.
        // ONLY the later single-sink pinning in decoder for this bounded trial.
        try {
            Method write=android.media.AudioTrack.class.getDeclaredMethod(
                "write",java.nio.ByteBuffer.class,int.class,int.class);
            hook(write).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                boolean prepared=false;
                long generation=-1;
                int requested=0;
                android.media.AudioTrack observed=null;
                try {
                    if(chain.getThisObject() instanceof android.media.AudioTrack
                            && chain.getArg(0) instanceof java.nio.ByteBuffer
                            && chain.getArg(1) instanceof Integer) {
                        android.media.AudioTrack track=(android.media.AudioTrack)chain.getThisObject();
                        long current=NATIVE_EARLY_ADMISSION.approvedOwnerPcmGeneration();
                        if(!SOURCE_FIRST_BATCH_READ_ONLY && current>=0 && ownerMediaPcm(track)) {
                            generation=current; observed=track; requested=(Integer)chain.getArg(1);
                            prepared=OWNER_ALT_PCM.prepare((java.nio.ByteBuffer)chain.getArg(0),
                                requested,track.getSampleRate(),track.getChannelCount(),
                                generation,track,ownerPlaybackHead(track),ownerSinkPlaying(track));
                        }
                    }
                } catch(Throwable ignored) { }
                int nativeAccepted=-1;
                try {
                    Object result=chain.proceed();
                    if(result instanceof Integer)nativeAccepted=(Integer)result;
                    return result;
                } finally {
                    if(observed!=null) {
                        try {OWNER_ALT_PCM.outputWriteFinished(prepared,nativeAccepted,requested,
                                generation,observed,ownerPlaybackHead(observed),ownerSinkPlaying(observed));}
                        catch(Throwable ignored) { }
                    }
                }
            });
            emit("AUDIO_DECODE_WITNESS","OWNER_ALTERNATE_PCM16_BB_WRITE","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","OWNER_ALTERNATE_PCM16_BB_WRITE","NO_HOOK");
        }
        try {
            Method write=android.media.AudioTrack.class.getDeclaredMethod(
                "write",byte[].class,int.class,int.class,int.class);
            hook(write).setExceptionMode(
                XposedInterface.ExceptionMode.PROTECTIVE).intercept(chain -> {
                boolean prepared=false;
                long generation=-1;
                int requested=0;
                android.media.AudioTrack observed=null;
                try {
                    if(chain.getThisObject() instanceof android.media.AudioTrack
                            && chain.getArg(0) instanceof byte[]
                            && chain.getArg(1) instanceof Integer
                            && chain.getArg(2) instanceof Integer) {
                        android.media.AudioTrack track=(android.media.AudioTrack)chain.getThisObject();
                        long current=NATIVE_EARLY_ADMISSION.approvedOwnerPcmGeneration();
                        if(!SOURCE_FIRST_BATCH_READ_ONLY && current>=0 && ownerMediaPcm(track)) {
                            byte[] bytes=(byte[])chain.getArg(0);
                            int offset=(Integer)chain.getArg(1);
                            int length=(Integer)chain.getArg(2);
                            if(offset>=0 && length>0 && offset<=bytes.length-length) {
                                java.nio.ByteBuffer slice=java.nio.ByteBuffer.wrap(bytes);
                                slice.position(offset);slice.limit(offset+length);
                                generation=current;observed=track;requested=length;
                                prepared=OWNER_ALT_PCM.prepare(slice,length,track.getSampleRate(),
                                    track.getChannelCount(),generation,track,
                                    ownerPlaybackHead(track),ownerSinkPlaying(track));
                            }
                        }
                    }
                } catch(Throwable ignored) { }
                int nativeAccepted=-1;
                try {
                    Object result=chain.proceed();
                    if(result instanceof Integer)nativeAccepted=(Integer)result;
                    return result;
                } finally {
                    if(observed!=null) {
                        try {OWNER_ALT_PCM.outputWriteFinished(prepared,nativeAccepted,requested,
                                generation,observed,ownerPlaybackHead(observed),ownerSinkPlaying(observed));}
                        catch(Throwable ignored) { }
                    }
                }
            });
            emit("AUDIO_DECODE_WITNESS","OWNER_ALTERNATE_PCM16_ARRAY_WRITE","REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_DECODE_WITNESS","OWNER_ALTERNATE_PCM16_ARRAY_WRITE","NO_HOOK");
        }
        installMediaSessionTransportWitness();
    }

    private boolean hasPublisherCallbackForSession(Object session,String callbackName) {
        if(session==null||callbackName==null)return false;
        Object callback=null;
        synchronized(customerMediaSessionLock) {
            for(Map.Entry<Object,java.lang.ref.WeakReference<Object>> entry:
                    mediaSessionCallbackOwners.entrySet()) {
                java.lang.ref.WeakReference<Object> ref=entry.getValue();
                if(ref!=null && ref.get()==session) {
                    callback=entry.getKey();
                    break;
                }
            }
        }
        if(callback==null)return false;
        synchronized(this) {
            for(Method method:mediaSessionCallbackHookedMethods) {
                if(method.getName().equals(callbackName)
                        &&method.getDeclaringClass().isInstance(callback))return true;
            }
        }
        return false;
    }

    private void recordPublisherReloadCallback(
            Object callback,String methodName,List<?> args) {
        if(callback==null||args==null||args.size()<2
                ||!(args.get(0) instanceof String))return;
        Object session=null;
        synchronized(customerMediaSessionLock) {
            java.lang.ref.WeakReference<Object> ref=
                mediaSessionCallbackOwners.get(callback);
            if(ref!=null)session=ref.get();
        }
        if(session==null)return;
        String mediaId=(String)args.get(0);
        String trackId=NativeYandexTrackLink.trackId(mediaId);
        long now=android.os.SystemClock.elapsedRealtime();
        synchronized(ownerRestoreLock) {
            PublisherRestoreAttempt attempt=ownerRestoreAttempt;
            if(attempt==null||attempt.finished||attempt.callbackSeen
                    ||attempt.selectedSession!=session
                    ||!attempt.callbackName.equals(methodName)
                    ||!attempt.mediaId.equals(mediaId)
                    ||!attempt.pinned.id.equals(trackId)
                    ||now<attempt.armedAtMs)return;
            attempt.callbackSeen=true;
            attempt.callbackAtMs=now;
        }
    }

    private void recordPublisherFileInfoRequest(String trackId) {
        if(trackId==null)return;
        long now=android.os.SystemClock.elapsedRealtime();
        synchronized(ownerRestoreLock) {
            PublisherRestoreAttempt attempt=ownerRestoreAttempt;
            if(attempt==null||attempt.finished||!attempt.callbackSeen
                    ||!attempt.pinned.id.equals(trackId)
                    ||now<attempt.callbackAtMs)return;
            attempt.fileInfoRequestSeen=true;
            if(attempt.fileInfoRequestAtMs==0L)
                attempt.fileInfoRequestAtMs=now;
        }
    }

    private void recordPublisherOriginalFileInfoResponse(
            String trackId,boolean eligible,boolean recent,boolean bodyPresent,
            int responseCode) {
        if(trackId==null||!eligible||!recent||!bodyPresent
                ||responseCode<200||responseCode>=300)return;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        if(owner==null||owner.enabled())return;
        long now=android.os.SystemClock.elapsedRealtime();
        // Capture the source-setter generation at the moment the unpatched
        // original FileInfo response is observed. A Source installed before
        // this response (even after the reload callback) cannot satisfy Restore.
        long sourceGenerationAtResponse=
            NATIVE_RENDERER_EVIDENCE.currentOriginalSourceGeneration();
        synchronized(ownerRestoreLock) {
            PublisherRestoreAttempt attempt=ownerRestoreAttempt;
            if(attempt==null||attempt.finished||!attempt.callbackSeen
                    ||!attempt.fileInfoRequestSeen
                    ||!attempt.pinned.id.equals(trackId)
                    ||now<attempt.fileInfoRequestAtMs)return;
            if(!attempt.originalFileInfoResponseSeen) {
                attempt.originalFileInfoResponseSeen=true;
                attempt.fileInfoResponseAtMs=now;
                attempt.sourceGenerationAtFileInfoResponse=sourceGenerationAtResponse;
            }
        }
    }

    private void dispatchExactOwnerPlayerStop(String exactPublisherTrackId,
            android.media.session.MediaSession session,
            NativeCurrentSong.Snapshot pinned,
            java.util.function.Consumer<String> completion) {
        android.os.Handler mainHandler=new android.os.Handler(Looper.getMainLooper());
        Runnable sessionStopFallback=()->{
            String transport=NativePublisherTransport.stop(session,pinned);
            completion.accept("STOP_REQUESTED".equals(transport)
                ?"EXACT_MEDIASESSION_STOP_DISPATCHED"
                :"EXACT_STOP_UNAVAILABLE_"+transport);
        };
        Object appLooper=NATIVE_RENDERER_EVIDENCE.currentOwnerPlayerApplicationLooper();
        if(!(appLooper instanceof Looper)) {
            mainHandler.post(sessionStopFallback);
            return;
        }
        android.os.Handler target=new android.os.Handler((Looper)appLooper);
        boolean queued=target.post(()->{
            String result=NATIVE_RENDERER_EVIDENCE
                .stopExactCurrentPlayerOnApplicationLooper(exactPublisherTrackId);
            if(!"EXACT_ACTIVE_PLAYER_STOP_DISPATCHED".equals(result)) {
                String transport=NativePublisherTransport.stop(session,pinned);
                if("STOP_REQUESTED".equals(transport))
                    result="EXACT_MEDIASESSION_STOP_DISPATCHED";
                else result=result+"_SESSION_"+transport;
            }
            final String finalResult=result;
            mainHandler.post(()->completion.accept(finalResult));
        });
        if(!queued)mainHandler.post(sessionStopFallback);
    }

    private void finishPublisherRestoreAttempt(Activity activity,
            PublisherRestoreAttempt attempt,boolean success,String reason) {
        synchronized(ownerRestoreLock) {
            if(ownerRestoreAttempt!=attempt||attempt.finished)return;
            attempt.finished=true;
            ownerRestoreAttempt=null;
            if(sameCustomerSongSnapshot(ownerManualRestartSong,attempt.pinned)) {
                ownerManualRestartTicket=null;
                ownerManualRestartSession=attempt.selectedSession;
                ownerManualRestartTrackId=attempt.pinned.id;
                ownerManualRestartSourceTicket=null;
            }
            ownerManualStopVerified=false;
        }
        ownerAutoStartStatus=success?"ВЫКЛ":"ОШИБКА";
        syncCustomerSongState();
        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE",
            success?"FRESH_ORIGINAL_SOURCE_AND_POSITION_VERIFIED":reason);
        if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed()) {
            Toast.makeText(activity,success
                ?"Оригинальная версия восстановлена"
                :"Не удалось подтвердить возврат оригинала",
                Toast.LENGTH_SHORT).show();
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
        }
    }

    private void finishPublisherStartAttempt(
            Activity activity,PublisherStartAttempt attempt,boolean success,String reason) {
        synchronized(ownerRestoreLock) {
            if(ownerPublisherStartAttempt!=attempt)return;
            ownerPublisherStartAttempt=null;
            if(sameCustomerSongSnapshot(ownerManualStartSong,attempt.pinned))
                ownerManualStartSong=null;
        }
        ownerAutoStartStatus=success?"ВКЛ":"ОШИБКА";
        syncCustomerSongState();
        emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
            success?"FRESH_CELIKOM_SOURCE_AND_POSITION_VERIFIED":reason);
        if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed()) {
            if(!success)Toast.makeText(activity,
                "Не удалось подтвердить запуск версии CELIKOM",
                Toast.LENGTH_SHORT).show();
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
        }
    }

    private void schedulePublisherStartVerification(
            Activity activity,PublisherStartAttempt attempt,int remaining) {
        new android.os.Handler(Looper.getMainLooper()).postDelayed(()->{
            synchronized(ownerRestoreLock) {
                if(ownerPublisherStartAttempt!=attempt)return;
            }
            if(ownerManualStopped||!attempt.control.enabled()) {
                finishPublisherStartAttempt(activity,attempt,false,
                    "OWNER_DISABLED_DURING_START");
                return;
            }
            NativeCurrentSong.Snapshot current=CURRENT_CUSTOMER_SONG.snapshot();
            if(current!=null&&!sameCustomerSongSnapshot(attempt.pinned,current)) {
                finishPublisherStartAttempt(activity,attempt,false,
                    "CURRENT_TRACK_REVISION_CHANGED_DURING_START");
                return;
            }
            NATIVE_RENDERER_EVIDENCE.refreshLatePublisherTrackIdEvidence();
            String source=NATIVE_RENDERER_EVIDENCE
                .verifyFreshPublisherSourceReload(attempt.sourceTicket);
            attempt.lastSourceResult=source;
            boolean approved=attempt.control.hasFreshFileInfoGrant(
                attempt.pinned.id,attempt.pinned.revision)
                ||attempt.control.hasVerifiedCurrentTrackReplacement(attempt.pinned.id);
            if("FRESH_SOURCE_CURRENT_TRACK_SELECTED".equals(source)
                    &&approved&&sameCustomerSongSnapshot(attempt.pinned,current)) {
                if(!attempt.positionSeekRequested) {
                    String seek=attempt.reloadTicket.seekToOriginalPosition();
                    if(!"ORIGINAL_POSITION_SEEK_REQUESTED".equals(seek)) {
                        finishPublisherStartAttempt(activity,attempt,false,
                            "ORIGINAL_POSITION_RESTORE_FAILED_"+seek);
                        return;
                    }
                    attempt.positionSeekRequested=true;
                    schedulePublisherStartVerification(activity,attempt,8);
                    return;
                }
                if(attempt.reloadTicket.isOriginalPositionRestored(
                        attempt.selectedSession,attempt.pinned)) {
                    finishPublisherStartAttempt(activity,attempt,true,source);
                    return;
                }
                if(remaining<=1) {
                    finishPublisherStartAttempt(activity,attempt,false,
                        "ORIGINAL_POSITION_NOT_RESTORED");
                    return;
                }
            }
            if(remaining>1) {
                schedulePublisherStartVerification(activity,attempt,remaining-1);
                return;
            }
            finishPublisherStartAttempt(activity,attempt,false,
                "FRESH_CELIKOM_SOURCE_NOT_VERIFIED_"+source
                    +(approved?"":"_NO_APPROVED_REPLACEMENT"));
        },250L);
    }

    private void schedulePublisherRestoreVerification(
            Activity activity,PublisherRestoreAttempt attempt,int remaining) {
        new android.os.Handler(Looper.getMainLooper()).postDelayed(()->{
            synchronized(ownerRestoreLock) {
                if(ownerRestoreAttempt!=attempt||attempt.finished)return;
            }
            NativeCurrentSong.Snapshot current=CURRENT_CUSTOMER_SONG.snapshot();
            if(current!=null&&!sameCustomerSongSnapshot(attempt.pinned,current)) {
                finishPublisherRestoreAttempt(activity,attempt,false,
                    "CURRENT_TRACK_REVISION_CHANGED_DURING_RESTORE");
                return;
            }
            boolean callback,request,response;
            long sourceGenerationAtResponse;
            synchronized(ownerRestoreLock) {
                callback=attempt.callbackSeen;
                request=attempt.fileInfoRequestSeen;
                response=attempt.originalFileInfoResponseSeen;
                sourceGenerationAtResponse=attempt.sourceGenerationAtFileInfoResponse;
            }
            if(callback&&request&&response&&sourceGenerationAtResponse>=0L) {
                NATIVE_RENDERER_EVIDENCE.refreshLatePublisherTrackIdEvidence();
                String source=NATIVE_RENDERER_EVIDENCE
                    .verifyFreshPublisherSourceReload(
                        attempt.sourceTicket,sourceGenerationAtResponse);
                attempt.lastSourceResult=source;
                if("FRESH_SOURCE_CURRENT_TRACK_SELECTED".equals(source)
                        &&sameCustomerSongSnapshot(attempt.pinned,current)) {
                    if(!attempt.positionSeekRequested) {
                        String seek=attempt.reloadTicket.seekToOriginalPosition();
                        if(!"ORIGINAL_POSITION_SEEK_REQUESTED".equals(seek)) {
                            finishPublisherRestoreAttempt(activity,attempt,false,
                                "ORIGINAL_POSITION_RESTORE_FAILED_"+seek);
                            return;
                        }
                        attempt.positionSeekRequested=true;
                        schedulePublisherRestoreVerification(activity,attempt,8);
                        return;
                    }
                    if(attempt.reloadTicket.isOriginalPositionRestored(
                            (android.media.session.MediaSession)attempt.selectedSession,
                            attempt.pinned)) {
                        finishPublisherRestoreAttempt(activity,attempt,true,source);
                        return;
                    }
                    if(remaining<=1) {
                        finishPublisherRestoreAttempt(activity,attempt,false,
                            "ORIGINAL_POSITION_NOT_RESTORED");
                        return;
                    }
                }
            }
            if(remaining>1) {
                schedulePublisherRestoreVerification(activity,attempt,remaining-1);
                return;
            }
            String reason=!callback?"PUBLISHER_MEDIA_ID_CALLBACK_NOT_OBSERVED"
                :!request?"FRESH_FILEINFO_REQUEST_NOT_OBSERVED"
                :!response?"UNPATCHED_ORIGINAL_FILEINFO_RESPONSE_NOT_OBSERVED"
                :sourceGenerationAtResponse<0L
                    ?"ORIGINAL_RESPONSE_SOURCE_GENERATION_UNAVAILABLE"
                    :attempt.lastSourceResult;
            finishPublisherRestoreAttempt(activity,attempt,false,
                "FRESH_SOURCE_NOT_VERIFIED_"+reason);
        },250L);
    }

    private static Method findExactPlayerApplicationLooper(Class<?> playerClass)
            throws NoSuchMethodException {
        if(playerClass==null)throw new NoSuchMethodException("PLAYER_CLASS_MISSING");
        try {
            Method named=playerClass.getMethod("getApplicationLooper");
            if(!java.lang.reflect.Modifier.isStatic(named.getModifiers())
                    &&named.getParameterCount()==0&&named.getReturnType()==Looper.class)
                return named;
        } catch(NoSuchMethodException ignored) { }
        Method implementation=null;
        Method unique=null;
        int candidateCount=0;
        for(Method candidate:playerClass.getMethods()) {
            if(java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                    ||candidate.getParameterCount()!=0
                    ||candidate.getReturnType()!=Looper.class)continue;
            if(candidate.getDeclaringClass()==playerClass) {
                if(implementation!=null)throw new NoSuchMethodException(
                    "AMBIGUOUS_PLAYER_IMPLEMENTATION_LOOPER_ABI");
                implementation=candidate;
            }
            if(candidateCount==0)unique=candidate;
            else unique=null;
            candidateCount++;
        }
        // The signed class d implements the Player interface's obfuscated
        // switch():Looper ABI. Prefer its concrete implementation if reflection
        // exposes both that method and its interface declaration.
        if(implementation!=null)return implementation;
        if(candidateCount!=1||unique==null)throw new NoSuchMethodException(
            "PLAYER_APPLICATION_LOOPER_ABI_UNAVAILABLE_OR_AMBIGUOUS");
        return unique;
    }

    private synchronized void installMediaSessionTransportWitness() {
        if(mediaSessionControlWitnessAttempted
                || !PACKAGE.equals(Application.getProcessName()))return;
        mediaSessionControlWitnessAttempted=true;
        int hooked=0;
        try {
            for(Method method:android.media.session.MediaSession.class.getDeclaredMethods()) {
                Class<?>[] parameters=method.getParameterTypes();
                if(!"setCallback".equals(method.getName())
                        || parameters.length<1 || parameters.length>2
                        || parameters[0]!=android.media.session.MediaSession.Callback.class
                        || mediaSessionSetCallbackHookedMethods.contains(method))continue;
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object callback=chain.getArg(0);
                        Object session=chain.getThisObject();
                        try { MAINLINE_AUDIT.setCallbackCalled(); } catch(Throwable ignored) { }
                        synchronized(customerMediaSessionLock) {
                            mediaSessionCallbackOwners.entrySet().removeIf(entry ->
                                entry.getValue()==null || entry.getValue().get()==session);
                            if(callback!=null)
                                mediaSessionCallbackOwners.put(callback,
                                    new java.lang.ref.WeakReference<>(session));
                        }
                        if(callback!=null)
                            installMediaSessionCallbackWitness(callback.getClass());
                        return chain.proceed();
                    });
                mediaSessionSetCallbackHookedMethods.add(method);
                MAINLINE_AUDIT.setCallbackHooked();
                hooked++;
            }
        } catch(Throwable ignored) { }
        emit("AUDIO_PLAYER_CONTROL_WITNESS","MEDIASESSION_SET_CALLBACK",
            hooked>0?"REGISTERED":"NO_HOOK");
    }

    private synchronized void installMediaSessionCallbackWitness(Class<?> callbackType) {
        if(callbackType==null)return;
        int before=mediaSessionCallbackHookedMethods.size();
        Set<String> seen=new HashSet<>();
        for(Class<?> type=callbackType;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            for(Method method:type.getDeclaredMethods()) {
                if(!isMediaSessionTransportCallback(method))continue;
                String signature=method.getName()
                    +java.util.Arrays.toString(method.getParameterTypes());
                if(!seen.add(signature)
                        || mediaSessionCallbackHookedMethods.contains(method))continue;
                try {
                    method.setAccessible(true);
                    hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            String correlation=FILEINFO_CORRELATION.currentAudioCorrelationId();
                            emitPlaybackCorrelation(correlation,"PLAYER_CONTROL",
                                mediaSessionActionToken(method.getName()));
                            try {
                                recordPublisherReloadCallback(chain.getThisObject(),
                                    method.getName(),chain.getArgs());
                            } catch(Throwable ignored) { }
                            Object result=chain.proceed();
                            if(isTransportGenerationBoundary(method.getName()))
                                FILEINFO_CORRELATION.closeGeneration(correlation);
                            return result;
                        });
                    mediaSessionCallbackHookedMethods.add(method);
                    MAINLINE_AUDIT.callbackHooked();
                } catch(Throwable ignored) { }
            }
        }
        int total=mediaSessionCallbackHookedMethods.size();
        int added=total-before;
        emit("AUDIO_PLAYER_CONTROL_WITNESS","CALLBACK_METHODS",
            "TOTAL_"+total+"_NEW_"+added);
    }

    private static boolean isMediaSessionTransportCallback(Method method) {
        if(method==null || java.lang.reflect.Modifier.isStatic(method.getModifiers())
                || java.lang.reflect.Modifier.isAbstract(method.getModifiers()))return false;
        String name=method.getName();
        Class<?>[] p=method.getParameterTypes();
        if(("onPlay".equals(name) || "onPause".equals(name) || "onStop".equals(name)
                || "onSkipToNext".equals(name) || "onSkipToPrevious".equals(name)
                || "onFastForward".equals(name) || "onRewind".equals(name)))
            return p.length==0;
        if("onSeekTo".equals(name) || "onSkipToQueueItem".equals(name))
            return p.length==1 && p[0]==long.class;
        if("onSetPlaybackSpeed".equals(name))
            return p.length==1 && p[0]==float.class;
        if("onPlayFromMediaId".equals(name) || "onPrepareFromMediaId".equals(name)
                || "onPlayFromSearch".equals(name))
            return p.length==2 && p[0]==String.class && p[1]==android.os.Bundle.class;
        if("onPlayFromUri".equals(name))
            return p.length==2 && p[0]==android.net.Uri.class
                && p[1]==android.os.Bundle.class;
        return false;
    }

    private static String mediaSessionActionToken(String name) {
        if("onPlay".equals(name))return "PLAY";
        if("onPause".equals(name))return "PAUSE";
        if("onStop".equals(name))return "STOP";
        if("onSkipToNext".equals(name))return "NEXT";
        if("onSkipToPrevious".equals(name))return "PREVIOUS";
        if("onSeekTo".equals(name))return "SEEK";
        if("onFastForward".equals(name))return "FAST_FORWARD";
        if("onRewind".equals(name))return "REWIND";
        if("onSkipToQueueItem".equals(name))return "QUEUE_ITEM";
        if("onPlayFromMediaId".equals(name))return "PLAY_FROM_MEDIA_ID";
        if("onPrepareFromMediaId".equals(name))return "PREPARE_FROM_MEDIA_ID";
        if("onPlayFromSearch".equals(name))return "PLAY_FROM_SEARCH";
        if("onPlayFromUri".equals(name))return "PLAY_FROM_URI";
        return "SELECT";
    }

    private static boolean isTransportGenerationBoundary(String name) {
        return "onStop".equals(name) || "onSkipToNext".equals(name)
            || "onSkipToPrevious".equals(name) || "onSkipToQueueItem".equals(name)
            || "onPlayFromMediaId".equals(name) || "onPrepareFromMediaId".equals(name)
            || "onPlayFromSearch".equals(name) || "onPlayFromUri".equals(name);
    }

    private synchronized ClassLoader resolveNative120HostLinkedModuleLoader(
            ClassLoader originalHostLoader) {
        if(native120HostLinkedModuleLoader!=null)
            return native120HostLinkedModuleLoader;
        if(originalHostLoader==null) {
            native120HostLinkedModuleLoaderStatus=
                "MODE0_HOST_LINKED_HOST_CLASS_LOADER_MISSING";
            return null;
        }
        Context hostContext=exactCloneRuntimeContext;
        if(hostContext==null) {
            native120HostLinkedModuleLoaderStatus=
                "MODE0_HOST_LINKED_HOST_CONTEXT_MISSING";
            return null;
        }
        String step="MODULE_APPLICATION_INFO";
        try {
            ApplicationInfo moduleInfo=getModuleApplicationInfo();
            if(moduleInfo==null
                    || !"pro.celikom.a1exitwitness".equals(moduleInfo.packageName)) {
                native120HostLinkedModuleLoaderStatus=
                    "MODE0_HOST_LINKED_MODULE_APPLICATION_INFO_MISMATCH";
                return null;
            }
            step="MODULE_SOURCE_APK";
            String sourceDir=moduleInfo.sourceDir;
            if(sourceDir==null || sourceDir.length()==0) {
                native120HostLinkedModuleLoaderStatus=
                    "MODE0_HOST_LINKED_MODULE_SOURCE_PATH_MISSING";
                return null;
            }
            File moduleApk=new File(sourceDir);
            if(!moduleApk.isFile() || !moduleApk.canRead()) {
                native120HostLinkedModuleLoaderStatus=
                    "MODE0_HOST_LINKED_MODULE_SOURCE_NOT_READABLE";
                return null;
            }
            StringBuilder dexPath=new StringBuilder(moduleApk.getAbsolutePath());
            if(moduleInfo.splitSourceDirs!=null) {
                for(String split:moduleInfo.splitSourceDirs) {
                    if(split==null || split.length()==0)continue;
                    dexPath.append(File.pathSeparator).append(split);
                }
            }
            step="HOST_CODE_CACHE";
            File codeCache=hostContext.getCodeCacheDir();
            if(codeCache==null) {
                native120HostLinkedModuleLoaderStatus=
                    "MODE0_HOST_LINKED_OPTIMIZED_DIRECTORY_MISSING";
                return null;
            }
            File optimized=new File(codeCache,"celikom-a1-mode0-host-linked");
            if(!optimized.isDirectory() && !optimized.mkdirs()) {
                native120HostLinkedModuleLoaderStatus=
                    "MODE0_HOST_LINKED_OPTIMIZED_DIRECTORY_UNAVAILABLE";
                return null;
            }
            step="DEX_CLASS_LOADER";
            String nativeLibraryPath=moduleInfo.nativeLibraryDir;
            if(nativeLibraryPath!=null && nativeLibraryPath.length()==0)
                nativeLibraryPath=null;
            DexClassLoader linked=new DexClassLoader(
                dexPath.toString(),optimized.getAbsolutePath(),
                nativeLibraryPath,originalHostLoader);
            step="PUBLISHER_CLASS_IDENTITY";
            String identity=Native120Mode0Ir8ChildBridge
                .inspectPackagedSourceLoaderOnly(originalHostLoader,linked);
            native120HostLinkedModuleLoaderStatus=identity;
            if(!"MODE0_STARTUP_SIGNED_LOADER_SHARED_NO_OWN_CLASS_LOAD"
                    .equals(identity))return null;
            native120HostLinkedModuleLoader=linked;
            return linked;
        } catch(LinkageError incompatible) {
            native120HostLinkedModuleLoaderStatus=
                "MODE0_HOST_LINKED_LINKAGE_ERROR_AT_"+step;
            return null;
        } catch(Throwable unavailable) {
            native120HostLinkedModuleLoaderStatus=
                "MODE0_HOST_LINKED_UNAVAILABLE_AT_"+step;
            return null;
        }
    }

    // A1-480: additive, strictly URL-bound cache namespace hook. This only
    // decorates the STRING RESULT of the two issuer-attested DataSpec.key/URI
    // factory implementations. Never changes the vendor DataSpec, player,
    // cache contents, download service, DTO or Cipher.
    private final Set<Method> a1480CacheKeyFactories = new HashSet<>();
    private boolean a1480CacheKeyFactoryReady;
    private final java.util.concurrent.atomic.AtomicInteger a1480ScopedCacheKeyHits =
        new java.util.concurrent.atomic.AtomicInteger();

    // A1-615: bounded reporting only; never consulted for source or cache decisions.
    private final java.util.concurrent.atomic.AtomicInteger a1615CacheKeyDecisions=
        new java.util.concurrent.atomic.AtomicInteger();

    private synchronized void installA1480ExactAudioCacheKeyFactory(ClassLoader loader) {
        if(loader==null||a1480CacheKeyFactoryReady
                ||!PACKAGE.equals(Application.getProcessName()))return;
        try {
            Class<?> generated=Class.forName(
                "pro.celikom.a1exitwitness.PrivateA1480CacheKeyFactoryTarget",
                false,ExitCallsiteWitness.class.getClassLoader());
            Method resolve=generated.getDeclaredMethod("resolve",ClassLoader.class);
            resolve.setAccessible(true);
            Object result=resolve.invoke(null,loader);
            if(!(result instanceof Method[]))return;
            Method[] methods=(Method[])result;
            if(methods.length!=2||methods[0]==null||methods[1]==null
                    ||methods[0].equals(methods[1]))return;
            Class<?> spec=Class.forName("UC2",false,loader);
            Field uriField=null;
            for(Field candidate:spec.getDeclaredFields()) {
                if(java.lang.reflect.Modifier.isStatic(candidate.getModifiers()))continue;
                if(candidate.getType()==android.net.Uri.class) {
                    if(uriField!=null)return; // issuer DataSpec shape drift
                    candidate.setAccessible(true);
                    uriField=candidate;
                }
            }
            if(uriField==null)return;
            final Field exactUri=uriField;
            for(Method method:methods) {
                if(method.getReturnType()!=String.class
                        ||java.lang.reflect.Modifier.isStatic(method.getModifiers())
                        ||method.getParameterCount()!=1
                        ||method.getParameterTypes()[0]!=spec)return;
                method.setAccessible(true);
            }
            for(Method method:methods) {
                if(!a1480CacheKeyFactories.add(method))continue;
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object original=chain.proceed(); // original exactly once
                        if(!(original instanceof String))return original;
                        try {
                            NativeOwnerControlPlane owner=nativeOwnerControl;
                            boolean enabled=owner!=null&&owner.enabled();
                            if(!enabled&&!ownerManualStopped)return original;
                            Object dataSpec=chain.getArg(0);
                            if(dataSpec==null||!spec.isInstance(dataSpec))
                                return original;
                            Object uri=exactUri.get(dataSpec);
                            if(!(uri instanceof android.net.Uri))return original;
                            long scopeEpoch=enabled?owner.ownerEpoch()
                                :ownerNextTrackIntentGeneration;
                            String scoped=NativeModeAudioCacheKeyScope.scopedKey(
                                uri.toString(),(String)original,enabled,scopeEpoch,
                                android.os.SystemClock.elapsedRealtime());
                            if(a1615CacheKeyDecisions.get()<12&&a1615CacheKeyDecisions.incrementAndGet()<=12)try {
                                emit("A1_615_CACHE_KEY_DECISION",
                                    (enabled?"START_":"STOP_")+(original.equals(scoped)?"UNCHANGED":"SCOPED"),
                                    ModeTransitionSourceReadWitness.diagnosticCacheKeyDecision(
                                        uri.toString(),(String)original,scoped));
                            }catch(Throwable ignored){} // the factory result is unchanged
                            if(!original.equals(scoped)) {
                                if(enabled&&!ownerManualStopped)try {MODE_TRANSITION_READ_WITNESS.rememberUiCacheKey(
                                    uri.toString(),scoped,scopeEpoch);}catch(Throwable ignored){}
                                int hit=a1480ScopedCacheKeyHits.incrementAndGet();
                                if(hit<=12)
                                    emit("A1_480_MODE_CACHE_KEY","EXACT_FILEINFO_URI",
                                        enabled?"START_SCOPED":"STOP_SCOPED");
                            }
                            return scoped;
                        }catch(Throwable ignored){return original;}
                    });
            }
            a1480CacheKeyFactoryReady=a1480CacheKeyFactories.size()==2;
            emit("A1_480_MODE_CACHE_KEY","SIGNED_FACTORY_HOOK",
                a1480CacheKeyFactoryReady?"TWO_REGISTERED":"NOT_READY");
        }catch(Throwable unavailable){
            emit("A1_480_MODE_CACHE_KEY","SIGNED_FACTORY_HOOK","FAIL_OPEN");
        }
    }

    private synchronized void installExactNativeExoSourceWitness(ClassLoader loader) {
        if (loader == null || !PACKAGE.equals(Application.getProcessName())) return;
        installA1480ExactAudioCacheKeyFactory(loader);
        // Preflight on the already running #120 host, before music is played:
        // a child module loader delegates publisher types to this exact host
        // loader. No own class is initialized at startup.
        ClassLoader preflightLinked=resolveNative120HostLinkedModuleLoader(loader);
        if(preflightLinked!=null)
            Native120LiveChildFactory120.initializeFileStore(
                exactCloneRuntimeContext,preflightLinked);
        emitMode0Once("AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP",
            "HOST0",native120HostLinkedModuleLoaderStatus);
        installNativeTrackSourceContinuityWitness(loader);
        // Witness the unique original coroutine and its actual captured source.
        installExactOriginalChildCoroutineSourceWitness(loader);
        if (!originalMediaItemSourceAnchorHookReady) {
            try {
                Class<?> owner=Class.forName("iLb",false,loader);
                java.lang.reflect.Constructor<?> constructor=
                    owner.getDeclaredConstructor(
                        Class.forName("dA9",false,loader),
                        Class.forName("gA9",false,loader),
                        Class.forName("JI7",false,loader),
                        Class.forName("Of6",false,loader),
                        Class.forName("Fq1",false,loader),
                        Class.forName("Hy9$a",false,loader),
                        Class.forName("PAa",false,loader));
                constructor.setAccessible(true);
                hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // original constructor once
                        try {
                            STAGE_B_AUDIO.onOriginalMediaSourceConstructed(
                                chain.getThisObject(),chain.getArg(3),
                                chain.getArg(0),chain.getArg(1));
                        } catch(Throwable ignored) { }
                        return result;
                    });
                originalMediaItemSourceAnchorHookReady=true;
                emit("AUDIO_ORIGINAL_MEDIAITEM_HOOK","SOURCE_ANCHOR","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_ORIGINAL_MEDIAITEM_HOOK","SOURCE_ANCHOR","NO_HOOK");
            }
        }
        if (!originalMediaItemChildDescriptorHookReady) {
            try {
                Class<?> child=Class.forName("lLb",false,loader);
                Method method=child.getDeclaredMethod("if",
                    Class.forName("dA9",false,loader),
                    Class.forName("QAa",false,loader),
                    Class.forName("Of6",false,loader),
                    Class.forName("gA9",false,loader));
                if(!java.lang.reflect.Modifier.isStatic(method.getModifiers()))
                    throw new NoSuchMethodException("SIGNED_LLB_CHILD_STATIC_REQUIRED");
                method.setAccessible(true);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        StageBAudioEvidence.OriginalChildCallProof signedChildCallProof=null;
                        StageBAudioEvidence.OriginalChildCallProof idbSignedChildCallProof=null;
                        Object idbChildCreatorWrapper=null;
                        String idbPreProofStatus="NOT_ATTEMPTED";
                        String idbPreProofReason="NOT_ATTEMPTED";
                        String idbPostProofStatus="NOT_ATTEMPTED";
                        String idbPostProofReason="NOT_ATTEMPTED";
                        try {
                            STAGE_B_AUDIO.onOriginalChildEntered();
                            Object item=chain.getArg(2),descriptor=chain.getArg(1);
                            // Read-only BETA17: exact dA9/gA9 Java caller identity
                            // across constructor and coroutine child; never used
                            // to bypass original MediaItem identity authorization.
                            STAGE_B_AUDIO.onOriginalChildContextComparison(
                                chain.getArg(0),chain.getArg(3),item);
                            boolean coroutineRoute=originalChildCoroutineSourceHookReady;
                            Object[] creator=coroutineRoute
                                ? STAGE_B_AUDIO.exactOriginalChildCoroutineCreator(item)
                                : STAGE_B_AUDIO.exactOriginalMediaItemCreator(item);
                            if(creator!=null && creator.length>0)idbChildCreatorWrapper=creator[0];
                            STAGE_B_AUDIO.onOriginalChildCreatorMatch(creator!=null);
                            boolean childDescriptorLinked=false;
                            if(creator!=null) {
                                Object[] setter=NATIVE_RENDERER_EVIDENCE
                                    .exactSetterForFreshSourceCreator(
                                        creator[0],creator[1],creator[2]);
                                STAGE_B_AUDIO.onOriginalChildSetterMatch(setter!=null);
                                if(setter!=null) {
                                    // Same actual iLb object delivered by
                                    // Player setter, not merely shared ID.
                                    if(setter[1]==creator[3]) {
                                        if(coroutineRoute)
                                            childDescriptorLinked=STAGE_B_AUDIO.onOriginalChildCoroutineDescriptor(
                                                item,creator[0],descriptor,setter[1]);
                                        else childDescriptorLinked=STAGE_B_AUDIO.onOriginalMediaItemDescriptor(
                                                item,creator[0],descriptor,setter[1]);
                                    } else
                                        STAGE_B_AUDIO.onOriginalChildSetterSourceDifferent();
                                }
                            }
                            if(coroutineRoute) {
                                Object captured=STAGE_B_AUDIO.exactOriginalChildCoroutineSource();
                                Object[] childCreator=STAGE_B_AUDIO
                                    .exactOriginalChildCoroutineCreator(item);
                                Object[] selected=NATIVE_RENDERER_EVIDENCE
                                    .exactSelectedOriginalSetterForSource(captured);
                                if(childCreator!=null && childCreator.length>=4 &&
                                        selected!=null && selected.length>=4) {
                                    if(!childDescriptorLinked &&
                                            STAGE_B_AUDIO.onOriginalChildSelectedSetterDescriptor(
                                                chain.getArg(0),chain.getArg(3),item,
                                                captured,childCreator[0],childCreator[1],
                                                childCreator[2],descriptor,
                                                selected[0],selected[1],selected[2],selected[3])) {
                                        childDescriptorLinked=true;
                                        emit("AUDIO_ORIGINAL_CHILD_SETTER_SOURCE",
                                             "COROUTINE","EXACT_BOUND");
                                    }
                                    if(childDescriptorLinked) {
                                        String[] idbProofReason=new String[]{"EXACT_LEGACY_CHILD_PROOF"};
                                        String albumBridge=STAGE_B_AUDIO.onOriginalChildSetterAlbumBridge(
                                            chain.getArg(0),chain.getArg(3),item,
                                            captured,childCreator[0],childCreator[1],
                                            childCreator[2],descriptor,
                                            selected[0],selected[1],selected[2],selected[3]);
                                        if(albumBridge!=null)
                                            emit("AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE",
                                                "COROUTINE",albumBridge);
                                        // Preserve an exact pre-return witness ONLY in
                                        // this signed Child hook's invocation frame.
                                        // Revalidate the unchanged setter epoch after
                                        // chain.proceed(), never infer from a later Child.
                                        if("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(albumBridge)) {
                                            signedChildCallProof=STAGE_B_AUDIO
                                                .pinExactOriginalChildCallProof(
                                                    albumBridge,item,descriptor,
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .exactOriginalSetterGenerationAtMode0(
                                                            captured));
                                            idbSignedChildCallProof=signedChildCallProof;
                                        }
                                        // Reuse the already exact legacy proof when
                                        // available; run the independent ID-B bridge
                                        // only when the legacy publisher-ID gate cannot
                                        // provide a proof for this successful setter.
                                        if(idbSignedChildCallProof==null) {
                                            Object[] idbSetter=NATIVE_RENDERER_EVIDENCE
                                                .exactOriginalSetterGenerationAtMode0(captured);
                                            idbSignedChildCallProof=STAGE_B_AUDIO
                                                .pinA1513IdBOriginalChildCallProof(
                                                    item,descriptor,idbSetter,idbProofReason);
                                        }
                                        idbPreProofStatus=idbSignedChildCallProof==null?"UNAVAILABLE":"EXACT";
                                        idbPreProofReason=idbProofReason[0];
                                        emitA1513IdBDiagnostic("A1_513_IDB_CHILD_CALL_PROOF",
                                            "status="+(idbSignedChildCallProof!=null?"EXACT":"UNAVAILABLE")
                                            +";reason="+safeDiagnosticToken(idbProofReason[0])
                                            +";parent_item_token="+currentPeriodObjectToken(item)
                                            +";descriptor_token="+currentPeriodObjectToken(descriptor)
                                            +";setter_epoch="+(idbSignedChildCallProof!=null
                                                ?idbSignedChildCallProof.generation:-1L));
                                    }
                                }
                            }
                        } catch(Throwable ignored) { }
                        Object originalChild=chain.proceed(); // original child exactly once
                        Object liveMode0ReturnedChild=originalChild;
                        // Existing running #120 host: selected setter/Album
                        // provenance is checked at THIS original Ir8 boundary.
                        // No source switch while S02/S08, edition and queue
                        // are unproven; do not promote prefetch or wrapper ID.
                        try {
                            // This identity join must run for EVERY
                            // child, not only startup's first eight (which
                            // may all be prefetch). Only emitted enum reasons
                            // are bounded by emitMode0Once below.
                            mode0OriginalChildShapeEvents.incrementAndGet();
                             MAINLINE_AUDIT.childObserved();
                            {
                                // The source method receives the parent Of6,
                                // but the signed Ir8 stores its own derived Of6.
                                // All child-identity checks must use that exact
                                // child-owned object, never the parent argument.
                                Object derivedChildOf6=Native120Mode0Ir8ChildBridge
                                    .originalDerivedOf6OfSignedChild(loader,originalChild);
                                Native120Mode0Ir8ChildBridge.Verdict shape=
                                    derivedChildOf6==null
                                        ?Native120Mode0Ir8ChildBridge.Verdict.DENIED_DONOR_UNAVAILABLE
                                        :Native120Mode0Ir8ChildBridge.inspectOriginalChild(
                                            loader,originalChild,derivedChildOf6);
                                if(derivedChildOf6!=null)
                                    emitMode0Once(
                                        "AUDIO_CHROMA120_MODE0_ORIGINAL_DERIVED_OF6",
                                        "CHILD_SOURCE",
                                        derivedChildOf6==chain.getArg(2)
                                            ?"SIGNED_CHILD_SAME_AS_PARENT_READ_ONLY"
                                            :"SIGNED_CHILD_DISTINCT_FROM_PARENT_READ_ONLY");
                                emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD",
                                     "CHILD_SOURCE",
                                     shape==Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR
                                         ?"EXACT_SIGNED_SHAPE":"NOT_EXACT");
                                if(shape!=Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR)
                                    emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD_ABI_REASON",
                                        "CHILD_SOURCE",
                                        Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                                            loader,originalChild,derivedChildOf6));
                                Object source=STAGE_B_AUDIO.exactOriginalChildCoroutineSource();
                                Object[] setter=source==null?null:
                                    NATIVE_RENDERER_EVIDENCE
                                        .exactOriginalSetterGenerationAtMode0(source);
                                String join=STAGE_B_AUDIO.classifyMode0OriginalSetterAtChild(
                                    chain.getArg(2),chain.getArg(1),setter,
                                    signedChildCallProof);
                                // Next/replay may race the child callback:
                                // never publish a positive stale generation.
                                Object[] rechecked=source==null?null:
                                    NATIVE_RENDERER_EVIDENCE
                                        .exactOriginalSetterGenerationAtMode0(source);
                                boolean sameEpoch=setter!=null && rechecked!=null
                                    && setter.length==5 && rechecked.length==5
                                    && setter[0]==rechecked[0]
                                    && setter[1]==rechecked[1]
                                    && setter[2]==rechecked[2]
                                    && setter[3]==rechecked[3]
                                    && setter[4].equals(rechecked[4]);
                                // ID-B-only post-return retry. This uses the exact historical setter
                                // tuple before the legacy current-generation gate below; it does not
                                // modify that gate or any ID-A/production state.
                                boolean idbSetterFrameStable=sameEpoch;
                                boolean idbHadPreProof=idbSignedChildCallProof!=null;
                                if(idbSignedChildCallProof!=null) {
                                    idbPostProofStatus="SKIPPED_PRE_CALL_EXACT";
                                    idbPostProofReason="PRE_CALL_PROOF_ALREADY_EXACT";
                                } else if(!idbSetterFrameStable) {
                                    idbPostProofStatus="NOT_ATTEMPTED";
                                    idbPostProofReason="POST_RETURN_SETTER_FRAME_NOT_STABLE";
                                } else {
                                    String[] postReason=new String[]{"POST_RETURN_SETTER_FRAME_NOT_EXACT"};
                                    StageBAudioEvidence.OriginalChildCallProof postProof=
                                            STAGE_B_AUDIO.pinA1513IdBOriginalChildCallProof(
                                                chain.getArg(2),chain.getArg(1),setter,postReason);
                                    if(postProof!=null && setter!=null && setter.length>4
                                            && setter[4] instanceof Long
                                            && postProof.generation==((Long)setter[4]).longValue()) {
                                        idbSignedChildCallProof=postProof;
                                        idbPostProofStatus="EXACT";
                                        idbPostProofReason=postReason[0];
                                    } else {
                                        idbPostProofStatus="UNAVAILABLE";
                                        idbPostProofReason=postReason[0];
                                    }
                                }
                                if(idbHadPreProof && "NOT_ATTEMPTED".equals(idbPreProofStatus)) {
                                    idbPreProofStatus="EXACT";
                                    idbPreProofReason="EXACT_LEGACY_CHILD_PROOF_REUSED";
                                }
                                emitA1513IdBDiagnostic("A1_513_IDB_CHILD_PROOF_PHASE",
                                        "pre_status="+safeDiagnosticToken(idbPreProofStatus)
                                                +";pre_reason="+safeDiagnosticToken(idbPreProofReason)
                                                +";post_status="+safeDiagnosticToken(idbPostProofStatus)
                                                +";post_reason="+safeDiagnosticToken(idbPostProofReason)
                                                +";final_proof="+(idbSignedChildCallProof==null?"UNAVAILABLE":"EXACT")
                                                +";setter_frame_stable="+idbSetterFrameStable
                                                +";setter_epoch="+(setter!=null&&setter.length>4?setter[4]:"NONE")
                                                +";source_token="+currentPeriodObjectToken(source)
                                                +";track_token="+currentPeriodObjectToken(setter!=null&&setter.length>1?setter[1]:null)
                                                +";wrapper_token="+currentPeriodObjectToken(setter!=null&&setter.length>0?setter[0]:null)
                                                +";parent_item_token="+currentPeriodObjectToken(chain.getArg(2))
                                                +";descriptor_token="+currentPeriodObjectToken(chain.getArg(1))
                                                +";child_token="+currentPeriodObjectToken(derivedChildOf6)
                                                +";creator_wrapper_token="+currentPeriodObjectToken(idbChildCreatorWrapper));
                                if(!sameEpoch)
                                    join="ORIGINAL_SETTER_GENERATION_CHANGED_DURING_CHILD";
                                else if(!(setter[4] instanceof Long)
                                        || ((Long)setter[4]).longValue()
                                            !=NATIVE_EARLY_ADMISSION.generation()) {
                                    sameEpoch=false;
                                    join="SETTER_GENERATION_NOT_EARLY_LIFECYCLE";
                                }
                                if(sameEpoch && derivedChildOf6!=null
                                        && ("TRACK_ALBUM_SOURCE_CHILD_ONLY_NO_EDITION_QUEUE"
                                            .equals(join)
                                            || "REAL_ALBUM_CONSTRUCTOR_WITH_SETTER_TOKEN_NO_EDITION_QUEUE"
                                                .equals(join))) {
                                    Object originalFactory=Native120Mode0Ir8ChildBridge
                                        .originalFactoryOfExactChild(
                                            loader,originalChild,derivedChildOf6);
                                    String factoryRelation=STAGE_B_AUDIO
                                        .classifyMode0OriginalFactoryCandidate(
                                            chain.getArg(1),originalFactory);
                                    emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_FACTORY_LINK",
                                         "CHILD_SOURCE",factoryRelation);
                                    join=originalFactory==null
                                        ?"ORIGINAL_CHILD_FACTORY_MISSING"
                                        :("REAL_ALBUM_CONSTRUCTOR_WITH_SETTER_TOKEN_NO_EDITION_QUEUE"
                                            .equals(join)
                                            ?"REAL_ALBUM_FACTORY_SETTER_TOKEN_NO_EDITION_QUEUE"
                                            :"TRACK_ALBUM_SOURCE_FACTORY_NO_EDITION_QUEUE");
                                }
                                // LIVE Child return: same original successful
                                // setter epoch and invocation-scoped signed Child
                                // proof may install the class-backed deferred
                                // Factory, but cannot authorize ALT themselves.
                                ClassLoader hostLinkedLoader=
                                    resolveNative120HostLinkedModuleLoader(loader);
                                String sourceAbi=hostLinkedLoader==null
                                    ?native120HostLinkedModuleLoaderStatus
                                    :Native120Mode0Ir8ChildBridge.inspectPackagedSourceAbi(
                                        loader,hostLinkedLoader);
                                String staged="DEFERRED_NOT_ELIGIBLE";
                                if(shape==Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR
                                        && sameEpoch && signedChildCallProof!=null
                                        && "MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED"
                                            .equals(sourceAbi)) {
                                    MAINLINE_AUDIT.deferredAttempt();
                                    Object[] attempt=Native120LiveChildFactory120.prepare(
                                        loader,hostLinkedLoader,originalChild,
                                        derivedChildOf6,setter,signedChildCallProof,
                                        NATIVE_EARLY_ADMISSION,NATIVE_RENDERER_EVIDENCE);
                                    if(attempt!=null && attempt.length==2) {
                                        if(attempt[0]!=null && attempt[0]!=originalChild) {
                                            MAINLINE_AUDIT.returnedDifferentChild();
                                            liveMode0ReturnedChild=attempt[0];
                                        }
                                        staged=(String)attempt[1];
                                    }
                                }
                                emitMode0Once("AUDIO_CHROMA120_MODE0_STAGED_COUPLING",
                                     "CHILD_SOURCE",staged);
                                // Capture this ORIGINAL child's birth
                                // for a later same-PeriodID/SLOT_B audio read.
                                // Still no selected queue/edition in this
                                // construction callback; never substitute.
                                if(derivedChildOf6!=null && sameEpoch) {
                                    Object originalFactory=Native120Mode0Ir8ChildBridge
                                        .originalFactoryOfExactChild(
                                            loader,originalChild,derivedChildOf6);
                                    String born=STAGE_B_AUDIO
                                        .rememberOriginalMode0ChildForLaterCurrentRead(
                                            originalChild,chain.getArg(2),derivedChildOf6,
                                            chain.getArg(1),originalFactory,setter,
                                            signedChildCallProof);
                                    emitMode0Once("AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH",
                                         "CHILD_SOURCE",born);
                                }
                                // ID-B records the historical child proof even if a
                                // newer prefetch has already advanced the live epoch.
                                // Its own setter/frame references are checked exactly;
                                // the existing A1-512 birth path above remains unchanged.
                                if(derivedChildOf6!=null) {
                                    Object idbOriginalFactory=Native120Mode0Ir8ChildBridge
                                        .originalFactoryOfExactChild(
                                            loader,originalChild,derivedChildOf6);
                                    String idbChildBirthStatus=STAGE_B_AUDIO.recordA1513IdBChildBirth(
                                        originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,setter,
                                        idbSignedChildCallProof,chain.getArg(0),chain.getArg(3));
                                    if(idbSignedChildCallProof!=null
                                            &&idbChildBirthStatus!=null
                                            &&idbChildBirthStatus.startsWith("CHILD_BIRTH_STORED")
                                            &&setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long)
                                        rememberA1586Reference(A1_586_CHILD_REFS,
                                            source,derivedChildOf6,
                                            ((Long)setter[4]).longValue());
                                    A1530IdBSessionAudit.observeChild(
                                        source,setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L,
                                        originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,
                                        idbChildBirthStatus,idbSignedChildCallProof!=null);
                                    A1530IdBSessionAudit.observeChildLifecycleContext(
                                        source,setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L,
                                        idbChildCreatorWrapper,originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,
                                        "POST_RETURN",idbPreProofStatus,idbPreProofReason,
                                        idbPostProofStatus,idbPostProofReason,
                                        idbChildBirthStatus,idbSignedChildCallProof!=null);
                                    emitA1513IdBDiagnostic("A1_513_IDB_CHILD_BIRTH",
                                        "status="+safeDiagnosticToken(idbChildBirthStatus)
                                        +";child_token="+currentPeriodObjectToken(originalChild)
                                        +";parent_item_token="+currentPeriodObjectToken(chain.getArg(2))
                                        +";derived_item_token="+currentPeriodObjectToken(derivedChildOf6)
                                        +";descriptor_token="+currentPeriodObjectToken(chain.getArg(1))
                                        +";factory_token="+currentPeriodObjectToken(idbOriginalFactory)
                                        +";source_token="+currentPeriodObjectToken(source)
                                        +";track_token="+currentPeriodObjectToken(
                                            setter!=null&&setter.length>1?setter[1]:null)
                                        +";wrapper_token="+currentPeriodObjectToken(
                                            setter!=null&&setter.length>0?setter[0]:null)
                                        +";setter_epoch="+(setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L)
                                        +";idb_call_proof="+(idbSignedChildCallProof!=null?"EXACT":"UNAVAILABLE")
                                        +";proof_epoch_matches_setter="+(
                                            idbSignedChildCallProof!=null&&setter!=null
                                            &&setter.length>4&&setter[4] instanceof Long
                                            &&((Long)setter[4]).longValue()
                                                ==idbSignedChildCallProof.generation?"YES":"NO"));
                                }
                                String mode1Link=STAGE_B_AUDIO
                                    .classifyOriginalMode1ReturnAtMode0(chain.getArg(2));
                                emitMode0Once("AUDIO_CHROMA120_MODE1_TO_MODE0",
                                    "ORIGINAL_REF",mode1Link);
                                emitMode0Once("AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI",
                                     "CHILD_SOURCE",sourceAbi);
                                // Bounded diagnostics: never emit private track
                                // IDs, titles, source URLs, pointers or audio.
                                emitMode0Once("AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN",
                                     "CHILD_SOURCE",join);
                            }
                        } catch(Throwable ignored) { }
                        return liveMode0ReturnedChild;
                    });
                originalMediaItemChildDescriptorHookReady=true;
                STAGE_B_AUDIO.onOriginalChildHookRegistered();
                emit("AUDIO_ORIGINAL_MEDIAITEM_HOOK","CHILD_DESCRIPTOR","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_ORIGINAL_MEDIAITEM_HOOK","CHILD_DESCRIPTOR","NO_HOOK");
            }
        }
        // The other TWO exact ChromaSync #120 roles are NOT equivalent to
        // the Ir8 factory mutation. Register them in the EXISTING host for
        // their original read-only behavior, not as replacement selection.
        // mode 1 is the one-argument source/item route Oxa.goto(yEa).
        if(!originalMode1SourceHookReady) {
            try {
                Class<?> route=Class.forName("Oxa",false,loader);
                Class<?> mode0Of6=Class.forName("Of6",false,loader);
                Method source=route.getDeclaredMethod(
                    "goto",Class.forName("yEa",false,loader));
                if(source.getReturnType()!=Object.class)
                    throw new NoSuchMethodException("MODE1_EXACT_RETURN_REQUIRED");
                source.setAccessible(true);
                hook(source).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object original=chain.proceed(); // vendor exceptions propagate unchanged
                        try {
                            STAGE_B_AUDIO.onOriginalMode1Return(
                                original,mode0Of6.isInstance(original));
                            if(mode1OriginalSourceEvents.incrementAndGet()<=8)
                                emit("AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE",
                                    "ORIGINAL_SOURCE",
                                    original==null?"ORIGINAL_RETURN_NULL":
                                        mode0Of6.isInstance(original)
                                        ?"ORIGINAL_OF6_RETURNED":"ORIGINAL_NON_OF6_RETURN");
                        } catch(Throwable ignored) { } // observer never changes original return
                        return original;
                    });
                originalMode1SourceHookReady=true;
                emit("AUDIO_CHROMA120_MODE1_HOOK","ORIGINAL_SOURCE","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_CHROMA120_MODE1_HOOK","ORIGINAL_SOURCE","NO_HOOK");
            }
        }
        // mode 2 is the publisher's player-type decision VN7.if(aC7).
        // Never synthesize EXO_PLAYER or change a return value from our
        // source observer; retain the exact original player selection.
        if(!originalMode2PlayerTypeHookReady) {
            try {
                Class<?> decision=Class.forName("VN7",false,loader);
                Class<?> value=Class.forName("AA4$d",false,loader);
                Method playerType=decision.getDeclaredMethod(
                    "if",Class.forName("aC7",false,loader));
                if(playerType.getReturnType()!=value || !value.isEnum())
                    throw new NoSuchMethodException("MODE2_EXACT_ENUM_REQUIRED");
                playerType.setAccessible(true);
                hook(playerType).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object original=chain.proceed(); // vendor exceptions propagate unchanged
                        try {
                            if(mode2OriginalPlayerEvents.incrementAndGet()<=8)
                                emit("AUDIO_CHROMA120_MODE2_ORIGINAL_PLAYER",
                                    "ORIGINAL_GATE",
                                    original==null?"ORIGINAL_RESULT_NULL":
                                        !value.isInstance(original)
                                        ?"ORIGINAL_PLAYER_TYPE_UNEXPECTED":
                                        "EXO_PLAYER".equals(((Enum<?>)original).name())
                                        ?"ORIGINAL_EXO_PLAYER":"ORIGINAL_OTHER_PLAYER");
                        } catch(Throwable ignored) { } // original player type always preserved
                        return original;
                    });
                originalMode2PlayerTypeHookReady=true;
                emit("AUDIO_CHROMA120_MODE2_HOOK","ORIGINAL_GATE","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_CHROMA120_MODE2_HOOK","ORIGINAL_GATE","NO_HOOK");
            }
        }
        // The signed 2025 source census found six allocation callsites
        // sharing this one constructor. Observe its successful completion,
        // not stack traces, field contents, source arguments or audio.
        if (SOURCE_FIRST_BATCH_READ_ONLY && !exactExoDescriptorConstructorWitnessReady) {
            try {
                Class<?> descriptorType=Class.forName("QAa",false,loader);
                java.lang.reflect.Constructor<?>[] constructors=descriptorType.getDeclaredConstructors();
                if(constructors.length!=1)
                    throw new NoSuchMethodException("SIGNED_DESCRIPTOR_CTOR_COUNT");
                java.lang.reflect.Constructor<?> constructor=constructors[0];
                Class<?>[] params=constructor.getParameterTypes();
                if(params.length!=6 || params[0]!=Class.forName("tCa",false,loader)
                        || params[2]!=Class.forName("f6a",false,loader))
                    throw new NoSuchMethodException("SIGNED_DESCRIPTOR_CTOR_SHAPE");
                constructor.setAccessible(true);
                hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed(); // original constructor once, unchanged
                        try {
                            STAGE_B_AUDIO.onExoDescriptorConstructed(
                                chain.getThisObject(),chain.getArg(0));
                        } catch(Throwable ignored) { }
                        return result;
                    });
                exactExoDescriptorConstructorWitnessReady=true;
                emit("AUDIO_EXO_DESCRIPTOR_HOOK","EXO_DESCRIPTOR_CTOR","REGISTERED");
            } catch(Throwable ignored) {
                emit("AUDIO_EXO_DESCRIPTOR_HOOK","EXO_DESCRIPTOR_CTOR","NO_HOOK");
            }
        }
        if (!exactExoDescriptorWitnessReady) {
            try {
                Class<?> owner = Class.forName(
                    "com.yandex.music.shared.player.download2.o", false, loader);
                Method descriptor = owner.getDeclaredMethod("while",
                    Class.forName("QBa", false, loader),
                    Class.forName("f6a", false, loader),
                    Class.forName("n26", false, loader));
                descriptor.setAccessible(true);
                hook(descriptor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed(); // native descriptor unchanged
                        try {
                            STAGE_B_AUDIO.onExoDescriptorBuilt(result);
                            STAGE_B_AUDIO.onNativeExoDescriptorBuiltForCurrentWrapper(result);
                        } catch (Throwable ignored) { }
                        return result;
                    });
                exactExoDescriptorWitnessReady = true;
                emit("AUDIO_EXO_DESCRIPTOR_HOOK", "EXO_DESCRIPTOR", "REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_EXO_DESCRIPTOR_HOOK", "EXO_DESCRIPTOR", "NO_HOOK");
            }
        }
        if (!exactExoFactoryWitnessReady) {
            try {
                Class<?> target = Class.forName(
                    "com.yandex.music.shared.player.download2.exo.c", false, loader);
                Method factory = target.getDeclaredMethod("for",
                    Class.forName("dA9", false, loader),
                    Class.forName("QAa", false, loader),
                    Class.forName("mu3", false, loader),
                    Class.forName("gA9", false, loader));
                factory.setAccessible(true);
                hook(factory).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        StageBAudioEvidence.ExactNestedFactorySourceScope nestedScope=
                            STAGE_B_AUDIO.beginExactNestedFactorySourceScope();
                        // Exact original c.for entry, before the unchanged vendor call.
                        try { STAGE_B_AUDIO.onExoFactoryEntering(chain.getArg(1)); }
                        catch(Throwable ignored) { }
                        Object result;
                        try {
                            result=chain.proceed(); // vendor factory once, unchanged
                        } catch(Throwable failure) {
                            try {
                                STAGE_B_AUDIO.finishExactNestedFactorySourceScope(
                                    nestedScope,null,
                                    NativeExoFactoryProductWitness
                                        ::uniquelyReferencesNestedFactory,
                                        NativeExoFactoryProductWitness
                                            ::referencesNestedFactory);
                            } catch(Throwable ignored) { }
                            throw failure;
                        }
                        try {
                            if(result!=null)
                                STAGE_B_AUDIO.onExoFactoryCreated(
                                    chain.getArg(1),result);
                        } catch(Throwable ignored) { }
                        try {
                            int nestedBound=STAGE_B_AUDIO.finishExactNestedFactorySourceScope(
                                    nestedScope,result,
                                    NativeExoFactoryProductWitness
                                        ::uniquelyReferencesNestedFactory,
                                        NativeExoFactoryProductWitness
                                            ::referencesNestedFactory);
                            for(int i=0;i<nestedBound;i++)
                                emit("AUDIO_EXO_FACTORY_NESTED_LINK",
                                    "SOURCE_FACTORY","EXACT_BOUND");
                        } catch(Throwable ignored) { }
                        return result;
                    });
                exactExoFactoryWitnessReady = true;
                emit("AUDIO_EXO_FACTORY_HOOK", "EXO_FACTORY", "REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_EXO_FACTORY_HOOK", "EXO_FACTORY", "NO_HOOK");
            }
        }

        // This exact pinned-2025 factory constructs the native Exo source
        // instance subsequently used for open/read. The construction result
        // is observed only by Java object identity; never replaced.
        if (!exactExoSourceInstanceHookReady) {
            try {
                Class<?> factory = Class.forName(
                    "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                    false, loader);
                Method make = factory.getDeclaredMethod("for");
                make.setAccessible(true);
                hook(make).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed(); // exact vendor factory once
                        try {
                            if (result != null) {
                                boolean bound=STAGE_B_AUDIO.onExoNestedSourceInstanceCreated(
                                        result,chain.getThisObject(),
                                        NativeExoFactoryProductWitness
                                            ::uniquelyReferencesNestedFactory,
                                        NativeExoFactoryProductWitness
                                            ::referencesNestedFactory);
                                if(bound) {
                                    emit("AUDIO_EXO_FACTORY_NESTED_LINK",
                                        "SOURCE_FACTORY","EXACT_BOUND");
                                    installExactNestedSourceReadOnlyObserver(result,loader);
                                }
                                // Never arm the first *constructed* DataSource:
                                // it can be an unopened prefetch. Only the exact
                                // first actual open, below, may consume the
                                // already approved pre-prepare decision.
                            }
                        } catch (Throwable ignored) { }
                        return result;
                    });
                // If this is also the exact descriptor-returned factory method,
                // the later dynamic resolver must reuse this existing hook.
                synchronized (exactExoFactoryProductMethods) {
                    exactExoFactoryProductMethods.add(make);
                }
                exactExoSourceInstanceHookReady = true;
                emit("AUDIO_EXO_SOURCE_INSTANCE_HOOK", "EXO_DATASOURCE", "REGISTERED");
            } catch (Throwable ignored) {
                emit("AUDIO_EXO_SOURCE_INSTANCE_HOOK", "EXO_DATASOURCE", "NO_HOOK");
            }
        }

        if (!exactExoDataOpenWitnessReady || !exactExoDataReadWitnessReady
                || !exactExoDataCloseWitnessReady) {
            try {
                Class<?> source = Class.forName(
                    "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource",
                    false, loader);
                Class<?> dataSpec=Class.forName("UC2",false,loader);
                // Source 2025 UC2 constructor: (Uri,long,int,byte[],Map,
                // long position,long length,String,int). iput-wide in
                // order for/else/goto; toString reads else/goto and try(J)
                // reads only goto (length). Never choose a field heuristically.
                try {
                    dataSpec.getDeclaredConstructor(android.net.Uri.class,
                        long.class,int.class,byte[].class,java.util.Map.class,
                        long.class,long.class,String.class,int.class);
                    Field offset=dataSpec.getDeclaredField("for");
                    Field position=dataSpec.getDeclaredField("else");
                    Field length=dataSpec.getDeclaredField("goto");
                    if(offset.getType()==long.class && position.getType()==long.class
                            && length.getType()==long.class
                            && !java.lang.reflect.Modifier.isStatic(offset.getModifiers())
                            && !java.lang.reflect.Modifier.isStatic(position.getModifiers())
                            && !java.lang.reflect.Modifier.isStatic(length.getModifiers())) {
                        offset.setAccessible(true);
                        position.setAccessible(true);
                        length.setAccessible(true);
                        originalUc2UriOffsetField=offset;
                        originalUc2PositionField=position;
                        originalUc2LengthField=length;
                    }
                } catch(Throwable ignored) {
                    originalUc2PositionField=null; // original path unchanged
                    originalUc2LengthField=null;
                    originalUc2UriOffsetField=null;
                }
                if (!exactExoDataOpenWitnessReady) {
                    Method open = source.getDeclaredMethod("if",dataSpec);
                    open.setAccessible(true);
                    hook(open).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            STAGE_B_AUDIO.onExoFirstOpenHookEnter();
                            try {
                                Object[] creator=STAGE_B_AUDIO
                                    .exactFreshCreatorOrBetaAtFirstOpen(
                                        chain.getThisObject());
                                if(creator!=null) {
                                    Object[] setter=NATIVE_RENDERER_EVIDENCE
                                        .exactSetterForFreshSourceCreator(
                                            creator[0],creator[1],creator[2]);
                                    STAGE_B_AUDIO.onExoFirstOpenSetterResult(setter!=null);
                                    boolean sourceBound=STAGE_B_AUDIO.verifyFirstOpenPlayerSourceBinding(
                                        chain.getThisObject(),creator[0],
                                        setter==null?null:setter[1]);
                                    if(setter!=null && sourceBound) {
                                        try {
                                            MODE_TRANSITION_READ_WITNESS.exactSelectedSource(
                                                chain.getThisObject(),setter[1],
                                                ((Long)setter[0]).longValue());
                                        } catch(Throwable ignored) { }
                                        // Two original signed nested-Factory
                                        // attestations are the ONLY accepted
                                        // active Exo product relations. This
                                        // is independent of whether the
                                        // DataSource existed at pre-prepare.
                                        boolean exactOriginalNestedFactory=false;
                                        String factorySourceLink=
                                            "MODE0_FACTORY_SOURCE_LINK_UNAVAILABLE";
                                        try {
                                            factorySourceLink=STAGE_B_AUDIO
                                                .classifyMode0OriginalFactoryAtExactSourceOpen(
                                                    chain.getThisObject());
                                            exactOriginalNestedFactory=
                                                "MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY"
                                                    .equals(factorySourceLink)
                                                || "MODE0_CHILD_FACTORY_IS_UNIQUE_ACTIVE_NESTED_FACTORY_FIELD"
                                                    .equals(factorySourceLink)
                                                || "MODE0_CHILD_FACTORY_EXACT_DESCRIPTOR_NESTED_SOURCE_CHAIN"
                                                    .equals(factorySourceLink);
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK",
                                                "EXO_DATASOURCE",factorySourceLink);
                                        } catch(Throwable ignoredFactoryIdentity) {
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK",
                                                "EXO_DATASOURCE",factorySourceLink);
                                        }
                                        // Close the original #120 period->Child->
                                        // Factory->DataSource read-only proof at
                                        // the ACTUAL first open, not at the
                                        // first constructed prefetch instance.
                                        // Recheck the live publisher Timeline,
                                        // PeriodID, Track+source epoch and
                                        // exact pre-prepare DataSource. This
                                        // still cannot attest edition/grant,
                                        // authorize audio or change the decoder.
                                        // Even a signed owner grant may be
                                        // queued for an unselected prefetch
                                        // Factory. Never arm on setter/creator
                                        // lineage alone. Require the exact
                                        // publisher CURRENT Timeline item and
                                        // pre-prepare DataSource reference at
                                        // THIS first open, before any alternate
                                        // arm can touch a native source.
                                        boolean exactCurrentSourceAtFirstOpen=false;
                                        String firstOpenPreparePositionEvidence=
                                            "POSITION_PERIOD_UNAVAILABLE";
                                        String firstOpen=
                                            "MODE0_FIRST_OPEN_IDENTITY_PROBE_UNAVAILABLE";
                                        String firstOpenPublisherPeriodGate="PERIOD_UNAVAILABLE";
                                        String firstOpenPublisherItemGate="ITEM_UNAVAILABLE";
                                        String firstOpenUidChildRelation="NOT_PROBED";
                                        String firstOpenUidParentPair="NOT_PROBED";
                                        try {
                                            long epoch=((Long)setter[0]).longValue();
                                            Object originalPeriod=NATIVE_EARLY_ADMISSION
                                                .exactOriginalPeriodForFirstOpen(
                                                    epoch,creator[1],creator[2],
                                                    setter[1],chain.getThisObject());
                                            boolean existedAtPrepare=originalPeriod!=null;
                                            if(originalPeriod==null && exactOriginalNestedFactory) {
                                                // Exo can instantiate the
                                                // FIRST DataSource only AFTER
                                                // prepare. Retain the exact
                                                // original period candidate;
                                                // Factory and CURRENT Timeline
                                                // proof below remain mandatory.
                                                originalPeriod=NATIVE_EARLY_ADMISSION
                                                    .originalPeriodCandidateForFactoryFirstOpen(
                                                        epoch,creator[1],creator[2],
                                                        setter[1]);
                                            }
                                            if(originalPeriod==null) {
                                                String missing=NATIVE_EARLY_ADMISSION
                                                    .classifyMissingOriginalPeriodAtFirstOpen(
                                                        epoch,creator[1],creator[2],
                                                        setter[1],chain.getThisObject());
                                                emitMode0Once(
                                                    "AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON",
                                                    "EXO_DATASOURCE",missing);
                                            }
                                            if(originalPeriod!=null) {
                                                firstOpenPreparePositionEvidence=
                                                    NATIVE_EARLY_ADMISSION
                                                        .classifyOriginalPreparePositionAtFirstOpen(
                                                            epoch,creator[1],creator[2],
                                                            setter[1],originalPeriod);
                                                // Read-only publisher PlaybackInfo PeriodID
                                                // classification, not an ALT admission.
                                                firstOpenPublisherPeriodGate=
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                                                            originalPeriod,setter[1]);
                                            }
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_FIRST_OPEN_PREPARE_POSITION",
                                                "EXO_DATASOURCE",
                                                firstOpenPreparePositionEvidence);
                                            firstOpen=originalPeriod==null
                                                ?"MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE"
                                                :NATIVE_RENDERER_EVIDENCE
                                                    .classifyMode0PublisherCurrentItemAtOriginalPrepare(
                                                        originalPeriod,setter[1],chain.getThisObject());
                                            // Preserve raw publisher Period result
                                            // independently of the BETA97 pair-mapped
                                            // current Child; any mismatch still logged.
                                            firstOpenPublisherItemGate=firstOpen;
                                            if(originalPeriod!=null
                                                    && "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT"
                                                        .equals(firstOpenPublisherPeriodGate))
                                                firstOpenUidParentPair=
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .classifyMode0ParentPairCurrentChildAtFirstOpen(
                                                            originalPeriod,setter[1],
                                                            chain.getThisObject());
                                            if(originalPeriod!=null
                                                    && "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT"
                                                        .equals(firstOpenPublisherPeriodGate))
                                                firstOpenUidChildRelation=
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .classifyMode0CurrentUidChildAtFirstOpen(
                                                            originalPeriod,setter[1],
                                                            chain.getThisObject());
                                            if(originalPeriod!=null
                                                    && exactOriginalNestedFactory
                                                    && "MODE0_EARLY_ITEM_EXACT_CHILD_REF_NO_ISSUER_EDITION"
                                                        .equals(firstOpen)
                                                    && epoch==NATIVE_EARLY_ADMISSION.generation()
                                                    && (existedAtPrepare
                                                        || NATIVE_EARLY_ADMISSION
                                                            .originalPeriodCandidateForFactoryFirstOpen(
                                                                epoch,creator[1],creator[2],
                                                                setter[1])==originalPeriod)) {
                                                // Real first-open source is
                                                // associated with the UNIQUE
                                                // original Child→Factory and
                                                // exactly this currently chosen
                                                // publisher Timeline/PeriodID.
                                                // A source born after prepare
                                                // is allowed only with BOTH
                                                // independently verified joins,
                                                // not via an inferred URL/title.
                                                exactCurrentSourceAtFirstOpen=true;
                                                firstOpen=existedAtPrepare
                                                    ?"MODE0_FIRST_OPEN_EXACT_SELECTED_CHILD_DATASOURCE_NO_ISSUER_EDITION"
                                                    :"MODE0_FIRST_OPEN_SELECTED_CHILD_LATE_DATASOURCE_EXACT_FACTORY_NO_ISSUER_EDITION";
                                            }
                                            else if(originalPeriod!=null)
                                                firstOpen=
                                                    "MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED";
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN",
                                                "EXO_DATASOURCE",firstOpen);
                                        } catch(Throwable ignoredIdentity) {
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN",
                                                "EXO_DATASOURCE",
                                                "MODE0_FIRST_OPEN_IDENTITY_PROBE_UNAVAILABLE");
                                        }
                                        // No current selected Child at
                                        // FIRST OPEN means no ALT, regardless
                                        // of a warm signed server response.
                                        // Late-created original DataSources
                                        // are accepted ONLY when exact current
                                        // publisher Period/Timeline AND unique
                                        // original Child→Factory join agree.
                                        // Every missing/conflicting proof
                                        // keeps the entire publisher source.
                                        // Original publisher MP3 positions
                                        // belong to a DIFFERENT recording.
                                        // Only an untouched resource beginning
                                        // at zero can use ALT bytes. BETA91 opens
                                        // the complete signed owner asset at byte
                                        // zero and returns its actual length; the
                                        // finite publisher length belongs to the
                                        // different original MP3 and is not reused.
                                        // Nonzero position/URI offset or absent
                                        // signed UC2 fields remains ORIGINAL.
                                        boolean exactWholeFirstOpen=false;
                                        String firstOpenSpecGate="UC2_FIELDS_UNAVAILABLE";
                                        try {
                                            Field off=originalUc2UriOffsetField;
                                            Field pos=originalUc2PositionField;
                                            Field len=originalUc2LengthField;
                                            Object spec=chain.getArg(0);
                                            if(off==null || pos==null || len==null || spec==null
                                                    || off.getDeclaringClass()!=pos.getDeclaringClass()
                                                    || pos.getDeclaringClass()!=len.getDeclaringClass()
                                                    || !off.getDeclaringClass().isInstance(spec)) {
                                                firstOpenSpecGate="UC2_FIELDS_UNAVAILABLE";
                                            } else {
                                                long uriOffset=off.getLong(spec);
                                                long position=pos.getLong(spec);
                                                long length=len.getLong(spec);
                                                emitMode0Once(
                                                    "AUDIO_CHROMA120_MODE0_FIRST_OPEN_UC2_RANGE",
                                                    "EXO_DATASOURCE",
                                                    "URI_OFFSET_"+diagnosticLongToken(uriOffset)
                                                        +"_POSITION_"+diagnosticLongToken(position)
                                                        +"_LENGTH_"+diagnosticLongToken(length));
                                                if(uriOffset!=0)firstOpenSpecGate="URI_OFFSET_NONZERO";
                                                else if(position!=0)firstOpenSpecGate="POSITION_NONZERO";
                                                else if(length==0)firstOpenSpecGate="ZERO_LENGTH";
                                                else if(length < -1)firstOpenSpecGate="INVALID_LENGTH";
                                                else {
                                                    exactWholeFirstOpen=
                                                        NativeExoAlternateByteRoute.wholeStartSpec(
                                                            uriOffset,position,length);
                                                    firstOpenSpecGate=exactWholeFirstOpen
                                                        ?"WHOLE_START":"SPEC_REJECTED";
                                                }
                                            }
                                        } catch(Throwable unusableOriginalSpec) {
                                            exactWholeFirstOpen=false;
                                            firstOpenSpecGate="UC2_FIELDS_UNAVAILABLE";
                                        }
                                        emitMode0Once("AUDIO_EXO_FIRST_OPEN_SPEC_GATE",
                                            "EXO_DATASOURCE",firstOpenSpecGate);
                                        emitMode0Once("AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE",
                                            "EXO_DATASOURCE",exactCurrentSourceAtFirstOpen
                                                ?"EXACT_SELECTED_CHILD_PERIOD_FACTORY"
                                                :"CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED");
                                        boolean canArm=exactCurrentSourceAtFirstOpen
                                            && exactWholeFirstOpen;
                                        if(canArm)
                                            STAGE_B_AUDIO.onExoFirstOpenDeferredArmCalled();
                                        boolean armed=canArm
                                            && NATIVE_EARLY_ADMISSION.armDeferredOriginalDataSource(
                                                (Long)setter[0],creator[1],creator[2],
                                                setter[1],chain.getThisObject());
                                        STAGE_B_AUDIO.onExoFirstOpenDeferredArmResult(
                                            armed,chain.getThisObject(),setter[1],creator[0],
                                            creator[1],creator[2]);
                                        String firstOpenArmGate=armed?"ARMED":
                                            !exactCurrentSourceAtFirstOpen
                                                ?"CURRENT_SOURCE_NOT_ATTESTED":
                                            !exactWholeFirstOpen?firstOpenSpecGate:
                                                "DEFERRED_ADMISSION_REJECTED";
                                        emitMode0Once("AUDIO_EXO_FIRST_OPEN_ARM_GATE",
                                            "EXO_DATASOURCE",firstOpenArmGate);
                                        try {
                                            String sourceBatchLink=STAGE_B_AUDIO
                                                .onExoFirstOpenSourceDecision(
                                                    chain.getThisObject(),
                                                    ((Long)setter[0]).longValue(),
                                                    factorySourceLink,firstOpen,
                                                    firstOpenPublisherPeriodGate,
                                                    firstOpenPublisherItemGate,
                                                    firstOpenUidChildRelation,
                                                    firstOpenUidParentPair,
                                                    firstOpenSpecGate,firstOpenArmGate);
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK",
                                                "EXO_DATASOURCE",sourceBatchLink);
                                        } catch(Throwable ignoredSourceBatchLink) {
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK",
                                                "EXO_DATASOURCE","SOURCE_BATCH_PROBE_UNAVAILABLE");
                                        }
                                        if(armed)emit("AUDIO_EXO_FIRST_OPEN_ARM",
                                            "ORIGINAL_FACTORY","EXACT_BOUND");
                                    } else {
                                        STAGE_B_AUDIO.onExoFirstOpenSourceBindingRejected(
                                            chain.getThisObject());
                                    }
                                } else {
                                    STAGE_B_AUDIO.onExoFirstOpenSourceBindingRejected(
                                        chain.getThisObject());
                                }
                            } catch (Throwable ignored) {
                                STAGE_B_AUDIO.onExoFirstOpenSourceBindingRejected(
                                    chain.getThisObject());
                                STAGE_B_AUDIO.onExoFirstOpenArmException();
                            }
                            // The original open now starts; after this point
                            // no alternate can be newly authorized.
                            try {
                                STAGE_B_AUDIO.onExoSourceInstanceOpenAttempt(
                                    chain.getThisObject());
                            } catch (Throwable ignored) { }
                            try {
                                NativeOwnerControlPlane a1476ModeAtOpen=nativeOwnerControl;
                                long a1476EpochAtOpen=a1476ModeAtOpen==null
                                    ?-1L:a1476ModeAtOpen.ownerEpoch();
                                boolean a1476EnabledAtOpen=a1476ModeAtOpen!=null
                                    &&a1476ModeAtOpen.enabled();
                                Long alternateLength=null;
                                try {
                                    Field position=originalUc2PositionField;
                                    Field length=originalUc2LengthField;
                                    Object spec=chain.getArg(0);
                                    // Generic routes honor the finite vendor
                                    // DataSpec. For the exact one-owner 2010
                                    // replacement, the publisher length belongs
                                    // to a different encoding: at byte zero the
                                    // route opens the complete signed ALT resource
                                    // and returns its actual length. Later ranges
                                    // stay pinned to the same ALT DataSource.
                                    if(position!=null && length!=null && spec!=null
                                            && position.getDeclaringClass()==length.getDeclaringClass()
                                            && position.getDeclaringClass().isInstance(spec))
                                        alternateLength=NATIVE_ALT_EXO_BYTES.openIfApproved(
                                            chain.getThisObject(),position.getLong(spec),
                                            length.getLong(spec));
                                } catch(java.io.IOException sourceFailure) {
                                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.ALT_OPEN_FAILURE);
                                    // Once alternate was committed, never mix
                                    // same decoder with original Yandex bytes.
                                    throw sourceFailure;
                                } catch(Throwable ignored) { }
                                if(alternateLength!=null) {
                                    MAINLINE_AUDIT.alternateExoOpened();
                                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.AUDIO_OPEN);
                                }
                                // Once the original publisher DataSource
                                // has started its FIRST open, permanently
                                // pin that exact Java source to ORIGINAL.
                                // A late owner grant or a subsequent seek
                                // cannot silently upgrade this SAME cursor.
                                // Mark BEFORE publisher open() to prevent
                                // concurrent ALT admission during original I/O.
                                if(alternateLength==null)
                                    NATIVE_ALT_EXO_BYTES.notePublisherOriginalOpen(
                                        chain.getThisObject());
                                ModeTransitionSourceReadWitness.UiOpenCall uiOpen=beginApprovedUiOpen(
                                    chain.getThisObject(),a1476EpochAtOpen,a1476EnabledAtOpen);
                                Object result;
                                try {
                                    result=alternateLength!=null
                                        ?alternateLength
                                        :chain.proceed(); // exactly one publisher original open
                                }catch(Throwable failure) {
                                    if(uiOpen!=null)MODE_TRANSITION_READ_WITNESS.failUiOpen(uiOpen);
                                    throw failure;
                                }
                                try {
                                    String a1476Open=MODE_TRANSITION_READ_WITNESS.opened(
                                        chain.getThisObject(),a1476ExactUc2Uri(chain.getArg(0)),
                                        a1476EnabledAtOpen&&!ownerManualStopped?a1610ExactUc2Key(chain.getArg(0)):null,
                                        alternateLength!=null,a1476EpochAtOpen,a1476EnabledAtOpen,
                                        a1476EnabledAtOpen&&!ownerManualStopped,
                                        ()->a1610ExactUc2Key(chain.getArg(0))); // bounded diagnostic ONLY
                                    if(a1476Open!=null)
                                        emit("A1_476_SOURCE_OPEN","EXO_DATASOURCE",a1476Open);
                                } catch(Throwable ignored) { }
                                finishApprovedUiOpen(uiOpen,a1476EpochAtOpen,a1476EnabledAtOpen);
                                try {
                                    MAINLINE_AUDIT.stageBOpened();
                                     STAGE_B_AUDIO.onExoOpen();
                                    // Snapshot only the statically pinned ORIGINAL UC2 position/length
                                    // after unchanged native open. Raw offsets never leave memory.
                                    Long pos=null,len=null,actual=null;
                                    if(SOURCE_FIRST_BATCH_READ_ONLY && alternateLength==null) {
                                        try {
                                            Field p=originalUc2PositionField,l=originalUc2LengthField;
                                            Object spec=chain.getArg(0);
                                            if(p!=null && l!=null && spec!=null
                                                    && p.getDeclaringClass().isInstance(spec)
                                                    && l.getDeclaringClass()==p.getDeclaringClass()) {
                                                pos=Long.valueOf(p.getLong(spec));
                                                len=Long.valueOf(l.getLong(spec));
                                            }
                                            if(result instanceof Long)actual=(Long)result;
                                        } catch(Throwable ignored) {pos=null;len=null;}
                                    }
                                    STAGE_B_AUDIO.onExoSourceInstanceOpen(
                                        chain.getThisObject(),pos,len,actual);
                                }
                                catch (Throwable ignored) { }
                                return result;
                            } catch (Throwable failure) {
                                try {
                                    STAGE_B_AUDIO.onExoSourceInstanceOpenFailure(
                                        chain.getThisObject());
                                    STAGE_B_AUDIO.onExoFailure();
                                } catch (Throwable ignored) { }
                                throw failure; // real original failure, no suppression
                            }
                        });
                    synchronized(exactNestedSourceReadOnlyObserverMethods) {
                        exactNestedSourceReadOnlyObserverMethods.add(open);
                    }
                    exactExoDataOpenWitnessReady = true;
                    emit("AUDIO_EXO_OPEN_HOOK", "EXO_DATASOURCE", "REGISTERED");
                }
                if (!exactExoDataReadWitnessReady) {
                    Method read = source.getDeclaredMethod("read",
                        byte[].class, int.class, int.class);
                    read.setAccessible(true);
                    hook(read).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            ModeTransitionSourceReadWitness.UiReadCall a1607Call=ownerManualStopped?null:
                                beginApprovedUiRead(chain.getThisObject(),chain.getArg(0),
                                    (Integer)chain.getArg(1),(Integer)chain.getArg(2));
                            try {
                                try { STAGE_B_AUDIO.onExoSourceInstanceReadAttempt(
                                    chain.getThisObject()); } catch(Throwable ignored) { }
                                Integer alternate=null;
                                try {
                                    alternate=NATIVE_ALT_EXO_BYTES.readIfApproved(
                                        chain.getThisObject(),(byte[])chain.getArg(0),
                                        (Integer)chain.getArg(1),(Integer)chain.getArg(2));
                                } catch(java.io.IOException failure) {
                                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.ALT_READ_FAILURE);
                                    throw failure; // never mix original bytes
                                } catch(Throwable ignored) { }
                                if(alternate!=null && alternate>0) {
                                    MAINLINE_AUDIT.alternateExoRead();
                                    NativeTrackIdBetaPolicy.mark(
                                        NativeTrackIdBetaPolicy.Step.AUDIO_READ);
                                    // Read-only, bounded object-identity probe at the
                                    // positive ALT byte boundary, before ALT_CLOSE.
                                    try { NATIVE_RENDERER_EVIDENCE
                                        .onB99PositiveAlternateRead(chain.getThisObject()); }
                                    catch(Throwable ignored) { }
                                }
                                else if(alternate!=null && alternate==-1)
                                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.ALT_EOF);
                                Object result=alternate!=null
                                    ?alternate
                                    :chain.proceed(); // original read unless alt active
                                try {
                                    int bytes = result instanceof Integer
                                        ? (Integer) result : Integer.MIN_VALUE;
                                    STAGE_B_AUDIO.onExoReadResult(bytes);
                                    STAGE_B_AUDIO.onExoSourceInstanceRead(
                                        chain.getThisObject(), bytes);
                                } catch (Throwable ignored) { }
                                try {
                                    int a1476Bytes=result instanceof Integer
                                        ?((Integer)result).intValue():0;
                                    NativeOwnerControlPlane a1476Control=nativeOwnerControl;
                                    String a1476Read=MODE_TRANSITION_READ_WITNESS.firstPositiveRead(
                                        chain.getThisObject(),a1476Bytes,
                                        alternate!=null && alternate.intValue()>0,
                                        a1476Control==null?-1L:a1476Control.ownerEpoch(),
                                        a1476Control!=null&&a1476Control.enabled());
                                    if(!ownerManualStopped&&a1476Control!=null&&a1476Control.enabled()
                                            &&MODE_TRANSITION_READ_WITNESS.takeUiReadWake(
                                            chain.getThisObject(),a1476Control.ownerEpoch()))
                                        queueApprovedUiPlaybackCheck();
                                    if(a1476Read!=null) {
                                        emit("A1_476_FIRST_POSITIVE_READ","EXO_DATASOURCE",a1476Read);
                                        // A1-561: one read-only owner/Source correlation for
                                        // the same bounded first positive read. No audio edits.
                                        try {
                                            emitA1561FirstPositiveSourceJoin(
                                                chain.getThisObject(),a1476Read);
                                        } catch(Throwable ignored) { }
                                    }
                                } catch(Throwable ignored) { }
                                finishApprovedUiRead(a1607Call,chain.getThisObject(),result);
                                return result;
                            } catch (Throwable failure) {
                                try { STAGE_B_AUDIO.onExoFailure(); }
                                catch (Throwable ignored) { }
                                throw failure;
                            } finally {
                                if(a1607Call!=null)MODE_TRANSITION_READ_WITNESS.abandonUiRead(a1607Call);
                            }
                        });
                    synchronized(exactNestedSourceReadOnlyObserverMethods) {
                        exactNestedSourceReadOnlyObserverMethods.add(read);
                    }
                    exactExoDataReadWitnessReady = true;
                    emit("AUDIO_EXO_READ_HOOK", "EXO_DATASOURCE", "REGISTERED");
                }
                if (!exactExoDataCloseWitnessReady) {
                    // The exact zero-argument close()V method was verified
                    // in the publisher-signed 2025.10.4 DEX.
                    Method close=source.getDeclaredMethod("close");
                    close.setAccessible(true);
                    hook(close).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            try {
                                STAGE_B_AUDIO.onExoSourceInstanceClose(
                                    chain.getThisObject());
                            } catch (Throwable ignored) { }
                            boolean alternateClosed=NATIVE_ALT_EXO_BYTES.closeIfApproved(
                                chain.getThisObject());
                            if(alternateClosed)NativeTrackIdBetaPolicy.mark(
                                NativeTrackIdBetaPolicy.Step.ALT_CLOSE);
                            return alternateClosed?null:chain.proceed(); // original close only if vendor opened
                        });
                    synchronized(exactNestedSourceReadOnlyObserverMethods) {
                        exactNestedSourceReadOnlyObserverMethods.add(close);
                    }
                    exactExoDataCloseWitnessReady=true;
                    emit("AUDIO_EXO_CLOSE_HOOK", "EXO_DATASOURCE", "REGISTERED");
                }
            } catch (Throwable ignored) {
                emit("AUDIO_EXO_DATASOURCE_HOOK", "EXO_DATASOURCE", "NO_HOOK");
            }
        }
    }


    private boolean claimNestedSourceReadOnlyMethod(Method method) {
        synchronized(exactNestedSourceReadOnlyObserverMethods) {
            if(exactNestedSourceReadOnlyObserverMethods.contains(method))return false;
            exactNestedSourceReadOnlyObserverMethods.add(method);
            return true;
        }
    }

    private void releaseNestedSourceReadOnlyMethod(Method method) {
        synchronized(exactNestedSourceReadOnlyObserverMethods) {
            exactNestedSourceReadOnlyObserverMethods.remove(method);
        }
    }

    /**
     * The signed nested factory can return a DataSource implementation other
     * than RetryingBalancingDataSource. Observe that exact returned object via
     * its publisher CC2 contract. This observer is deliberately read-only:
     * original open/read/close are each invoked once, and no ALT route is used.
     */
    private synchronized void installExactNestedSourceReadOnlyObserver(
            Object sourceInstance,ClassLoader loader) {
        if(!SOURCE_FIRST_BATCH_READ_ONLY || sourceInstance==null || loader==null)
            return;
        try {
            Class<?> pinnedRetryingSource=Class.forName(
                "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource",
                false,loader);
            if(pinnedRetryingSource.isInstance(sourceInstance)) {
                emit("AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK","EXO_DATASOURCE",
                    "ALREADY_COVERED_BY_PINNED_RETRYING_HOOK");
                return;
            }
            Class<?> sourceContract=Class.forName("CC2",false,loader);
            Class<?> dataSpec=Class.forName("UC2",false,loader);
            NativeExoFactoryProductWitness.DataSourceMethods methods=
                NativeExoFactoryProductWitness.resolveDataSourceMethods(
                    sourceInstance,sourceContract,dataSpec);
            if(methods==null) {
                emit("AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK","EXO_DATASOURCE",
                    "EXACT_PUBLISHER_DATASOURCE_CONTRACT_UNAVAILABLE");
                return;
            }
            int registered=0;
            if(claimNestedSourceReadOnlyMethod(methods.open)) {
                try {
                    methods.open.setAccessible(true);
                    hook(methods.open)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            try {
                                STAGE_B_AUDIO.onExoFirstOpenHookEnter();
                                Object[] creator=STAGE_B_AUDIO
                                    .exactFreshCreatorOrBetaAtFirstOpen(
                                        chain.getThisObject());
                                if(creator!=null) {
                                    Object[] setter=NATIVE_RENDERER_EVIDENCE
                                        .exactSetterForFreshSourceCreator(
                                            creator[0],creator[1],creator[2]);
                                    STAGE_B_AUDIO.onExoFirstOpenSetterResult(setter!=null);
                                    boolean sourceBound=STAGE_B_AUDIO
                                        .verifyFirstOpenPlayerSourceBinding(
                                            chain.getThisObject(),creator[0],
                                            setter==null?null:setter[1]);
                                    if(setter!=null && sourceBound) {
                                        String factorySourceLink=STAGE_B_AUDIO
                                            .classifyMode0OriginalFactoryAtExactSourceOpen(
                                                chain.getThisObject());
                                        emitMode0Once(
                                            "AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK",
                                            "EXO_DATASOURCE",factorySourceLink);
                                        try {
                                            long epoch=((Long)setter[0]).longValue();
                                            Object originalPeriod=NATIVE_EARLY_ADMISSION
                                                .exactOriginalPeriodForFirstOpen(
                                                    epoch,creator[1],creator[2],
                                                    setter[1],chain.getThisObject());
                                            if(originalPeriod==null) {
                                                String missing=NATIVE_EARLY_ADMISSION
                                                    .classifyMissingOriginalPeriodAtFirstOpen(
                                                        epoch,creator[1],creator[2],
                                                        setter[1],chain.getThisObject());
                                                emitMode0Once(
                                                    "AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON",
                                                    "EXO_DATASOURCE",missing);
                                            }
                                            String firstOpen=originalPeriod==null
                                                ?"MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE"
                                                :NATIVE_RENDERER_EVIDENCE
                                                    .classifyMode0PublisherCurrentItemAtOriginalPrepare(
                                                        originalPeriod,setter[1]);
                                            if(originalPeriod!=null
                                                    && "MODE0_EARLY_ITEM_EXACT_CHILD_REF_NO_ISSUER_EDITION"
                                                        .equals(firstOpen)
                                                    && epoch==NATIVE_EARLY_ADMISSION.generation()
                                                    && NATIVE_EARLY_ADMISSION
                                                        .wasPrePrepareOriginalSourceInstance(
                                                            epoch,originalPeriod,
                                                            chain.getThisObject()))
                                                firstOpen=
                                                    "MODE0_FIRST_OPEN_EXACT_SELECTED_CHILD_DATASOURCE_NO_ISSUER_EDITION";
                                            else if(originalPeriod!=null)
                                                firstOpen=
                                                    "MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED";
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN",
                                                "EXO_DATASOURCE",firstOpen);
                                        } catch(Throwable ignoredIdentity) {
                                            emitMode0Once(
                                                "AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN",
                                                "EXO_DATASOURCE",
                                                "MODE0_FIRST_OPEN_IDENTITY_PROBE_UNAVAILABLE");
                                        }
                                    } else {
                                        STAGE_B_AUDIO.onExoFirstOpenSourceBindingRejected(
                                            chain.getThisObject());
                                    }
                                } else {
                                    STAGE_B_AUDIO.onExoFirstOpenSourceBindingRejected(
                                        chain.getThisObject());
                                }
                                STAGE_B_AUDIO.onExoSourceInstanceOpenAttempt(
                                    chain.getThisObject());
                            } catch(Throwable ignored) { }
                            NativeOwnerControlPlane a1607Control=nativeOwnerControl;
                            long a1607OpenEpoch=a1607Control==null?-1L:a1607Control.ownerEpoch();
                            boolean a1607OpenEnabled=a1607Control!=null&&a1607Control.enabled();
                            ModeTransitionSourceReadWitness.UiOpenCall uiOpen=beginApprovedUiOpen(
                                chain.getThisObject(),a1607OpenEpoch,a1607OpenEnabled);
                            Object result;
                            try {
                                result=chain.proceed();
                            } catch(Throwable failure) {
                                if(uiOpen!=null)MODE_TRANSITION_READ_WITNESS.failUiOpen(uiOpen);
                                try {
                                    STAGE_B_AUDIO.onExoSourceInstanceOpenFailure(
                                        chain.getThisObject());
                                    STAGE_B_AUDIO.onExoFailure();
                                } catch(Throwable ignored) { }
                                throw failure;
                            }
                            try {
                                if(a1607OpenEnabled&&!ownerManualStopped)
                                    MODE_TRANSITION_READ_WITNESS.observeUiOnlyOpen(chain.getThisObject(),
                                        a1476ExactUc2Uri(chain.getArg(0)),a1610ExactUc2Key(chain.getArg(0)),
                                        a1607OpenEpoch,a1607OpenEnabled);
                            }catch(Throwable ignored) {}
                            finishApprovedUiOpen(uiOpen,a1607OpenEpoch,a1607OpenEnabled);
                            try {
                                Long position=null,length=null,actual=null;
                                if(result instanceof Long)actual=(Long)result;
                                Field p=originalUc2PositionField;
                                Field l=originalUc2LengthField;
                                Object spec=chain.getArg(0);
                                if(p!=null && l!=null && spec!=null
                                        && p.getDeclaringClass().isInstance(spec)
                                        && l.getDeclaringClass()==p.getDeclaringClass()) {
                                    position=Long.valueOf(p.getLong(spec));
                                    length=Long.valueOf(l.getLong(spec));
                                }
                                MAINLINE_AUDIT.stageBOpened();
                                     STAGE_B_AUDIO.onExoOpen();
                                STAGE_B_AUDIO.onExoSourceInstanceOpen(
                                    chain.getThisObject(),position,length,actual);
                            } catch(Throwable ignored) { }
                            return result;
                        });
                    registered++;
                } catch(Throwable failure) {
                    releaseNestedSourceReadOnlyMethod(methods.open);
                    throw failure;
                }
            }
            if(claimNestedSourceReadOnlyMethod(methods.read)) {
                try {
                    methods.read.setAccessible(true);
                    hook(methods.read)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            ModeTransitionSourceReadWitness.UiReadCall a1607Call=ownerManualStopped?null:
                                beginApprovedUiRead(chain.getThisObject(),chain.getArg(0),
                                    (Integer)chain.getArg(1),(Integer)chain.getArg(2));
                            try {
                                STAGE_B_AUDIO.onExoSourceInstanceReadAttempt(
                                    chain.getThisObject());
                            } catch(Throwable ignored) { }
                            Object result;
                            try {
                                result=chain.proceed();
                            } catch(Throwable failure) {
                                if(a1607Call!=null)MODE_TRANSITION_READ_WITNESS.abandonUiRead(a1607Call);
                                try { STAGE_B_AUDIO.onExoFailure(); }
                                catch(Throwable ignored) { }
                                throw failure;
                            }
                            try {
                                int bytes=result instanceof Integer
                                    ?((Integer)result).intValue():Integer.MIN_VALUE;
                                STAGE_B_AUDIO.onExoReadResult(bytes);
                                STAGE_B_AUDIO.onExoSourceInstanceRead(
                                    chain.getThisObject(),bytes);
                            } catch(Throwable ignored) { }
                            finishApprovedUiRead(a1607Call,chain.getThisObject(),result);
                            return result;
                        });
                    registered++;
                } catch(Throwable failure) {
                    releaseNestedSourceReadOnlyMethod(methods.read);
                    throw failure;
                }
            }
            if(claimNestedSourceReadOnlyMethod(methods.close)) {
                try {
                    methods.close.setAccessible(true);
                    hook(methods.close)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            try {
                                STAGE_B_AUDIO.onExoSourceInstanceClose(
                                    chain.getThisObject());
                            } catch(Throwable ignored) { }
                            try {
                                return chain.proceed();
                            } catch(Throwable failure) {
                                try { STAGE_B_AUDIO.onExoFailure(); }
                                catch(Throwable ignored) { }
                                throw failure;
                            }
                        });
                    registered++;
                } catch(Throwable failure) {
                    releaseNestedSourceReadOnlyMethod(methods.close);
                    throw failure;
                }
            }
            emit("AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK","EXO_DATASOURCE",
                registered==0?"ALREADY_COVERED_BY_EXISTING_METHOD_HOOKS":
                    "EXACT_OPEN_READ_CLOSE_REGISTERED");
        } catch(Throwable ignored) {
            emit("AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK","EXO_DATASOURCE",
                "EXACT_NESTED_SOURCE_HOOK_UNAVAILABLE");
        }
    }

    private synchronized void installExactPrefixWitness(ClassLoader appLoader) {
        if (prefixHookInstalled || appLoader == null) return;
        try {
            // This exact method prototype was established in a signed
            // read-only DEX scan. No replacement, no arg changes.
            Class<?> kotlin = Class.forName("kotlin.text.c", false, appLoader);
            Method prefix = kotlin.getDeclaredMethod(
                "r", String.class, String.class, boolean.class);
            prefix.setAccessible(true);
            hook(prefix).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object result = chain.proceed();
                    try {
                        if (callerIsExactExitOwner()) {
                            String category = argumentGroup(chain.getArg(0));
                            if ("UNCLASSIFIED".equals(category))
                                category = argumentGroup(chain.getArg(1));
                            emit("PREFIX_CHECK", category,
                                 Boolean.TRUE.equals(result) ? "MATCH_TRUE" : "MATCH_FALSE");
                        }
                    } catch (Throwable ignored) { }
                    return result;
                });
            prefixHookInstalled = true;
            emit("PREFIX_HOOK", "REGISTERED", "NONE");
        } catch (Throwable ignored) {
            emit("PREFIX_HOOK", "NO_HOOK", "NONE");
        }
    }


    /**
     * A1 isolated read-only clone: constructor mode and Runnable enter marker.
     * Both original constructor and run always execute without alterations.
     */
    private synchronized void installExactRunModeWitness(ClassLoader appLoader) {
        if (appLoader == null || (exitCtorHooked && exitRunHooked)) return;
        try {
            Class<?> target = Class.forName("xx0", false, appLoader);
            if (!exitCtorHooked) {
                Constructor<?> constructor = target.getDeclaredConstructor(Context.class, int.class);
                constructor.setAccessible(true);
                hook(constructor).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed();
                        try {
                            Object owner = chain.getThisObject();
                            Object value = chain.getArg(1);
                            if (owner != null && value instanceof Integer) {
                                Integer mode = (Integer) value;
                                constructorModes.put(owner, mode);
                                emit("RUN_CTOR", "STATIC_RUN_B", modeCategory(mode));
                            }
                        } catch (Throwable ignored) { }
                        return result;
                    });
                exitCtorHooked = true;
            }
            if (!exitRunHooked) {
                Method run = target.getDeclaredMethod("run");
                run.setAccessible(true);
                hook(run).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            Integer mode = constructorModes.get(chain.getThisObject());
                            emit("RUN_ENTER", "STATIC_RUN_B", modeCategory(mode));
                        } catch (Throwable ignored) { }
                        return chain.proceed();
                    });
                exitRunHooked = true;
            }
            emit("RUN_HOOK", "REGISTERED", "NONE");
        } catch (Throwable ignored) {
            emit("RUN_HOOK", "NO_HOOK", "NONE");
        }
    }

    private static String modeCategory(Integer mode) {
        if (mode == null) return "CASE_UNKNOWN";
        switch (mode.intValue()) {
            case 0: return "CASE_0";
            case 1: return "CASE_1";
            case 2: return "CASE_2";
            case 3: return "CASE_3";
            case 4: return "CASE_4";
            case 5: return "CASE_5";
            case 6: return "CASE_6";
            case 7: return "CASE_7";
            default: return "CASE_OTHER";
        }
    }

    private static boolean callerIsExactExitOwner() {
        try {
            for (StackTraceElement frame : Thread.currentThread().getStackTrace())
                if ("xx0".equals(frame.getClassName()) &&
                        "run".equals(frame.getMethodName()))
                    return true;
        } catch (Throwable ignored) { }
        return false;
    }

    private static String argumentGroup(Object arg) {
        if (!(arg instanceof String)) return "UNCLASSIFIED";
        String s = (String) arg;
        if (PACKAGE.equals(s)) return "OWN_MAIN";
        if (s.startsWith(PACKAGE + ":")) return "OWN_AUX";
        if ("ru.yandex.music".equals(s)) return "ORIGINAL_MAIN";
        if (s.startsWith("ru.yandex.music:")) return "ORIGINAL_AUX";
        return "UNCLASSIFIED";
    }

    private static String callerGroup() {
        try {
            boolean vendor = false, platform = false;
            for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
                String name = frame.getClassName();
                // Four actual direct-exit owners from a prior scan of signed
                // 2026 host DEX. Emit only fixed family labels: no raw stack.
                if ("ck7".equals(name) && "uncaughtException".equals(frame.getMethodName()))
                    return "STATIC_HANDLER";
                if ("mi7".equals(name) && "run".equals(frame.getMethodName()))
                    return "STATIC_RUN_A";
                if ("xx0".equals(name) && "run".equals(frame.getMethodName()))
                    return "STATIC_RUN_B";
                if ("tn".equals(name) && "invoke".equals(frame.getMethodName()))
                    return "STATIC_INVOKER";
                if (name.startsWith("ru.yandex.") || name.startsWith("com.yandex."))
                    vendor = true;
                else if (name.startsWith("android.") || name.startsWith("java."))
                    platform = true;
            }
            return vendor ? "VENDOR" : platform ? "PLATFORM" : "UNKNOWN";
        } catch (Throwable ignored) {
            return "UNKNOWN";
        }
    }

    /**
     * Owner-phone diagnostic export. Events are finite enums and are stored
     * only inside the disposable clone's private files directory. The button
     * is an ordinary in-window view: no overlay permission or storage
     * permission is requested. The report is copied to MediaStore Downloads
     * only after the owner taps the button.
     */

    /** Exact 2025.10.4 real vendor master-token decoder outcome only.
     * Never call a decoder ourselves; the real invocation must occur naturally.
     * Reading just the exception field never reads ciphertext or plaintext.
     */

    /**
     * Exact publisher 2025.10.4 method-order repair for the independent clone
     * signer: its master token must use the private yandex_am_storage key.
     * Bring the vendor's OWN normal key initialization into clone MAIN before
     * :passport starts, only on a fresh (no own account, no key) installation.
     *
     * This neither reads/writes auth values nor manufactures login success.
     * Existing account/key states are strictly left untouched. SDK only.
     */
    private synchronized void preinitializeOriginalMasterKeyIfFresh(Application app) {
        if (masterKeyPreinitAttempted || app == null
                || !PACKAGE.equals(Application.getProcessName())
                || !PACKAGE.equals(app.getPackageName())) return;
        masterKeyPreinitAttempted = true;
        try {
            android.content.SharedPreferences prefs = app.getSharedPreferences(
                "yandex_am_storage", Context.MODE_PRIVATE);
            if (prefs.contains("master_token_key")) {
                emit("MASTER_KEY_PREINIT", "MAIN", "EXISTING_UNCHANGED");
                return;
            }
            Account[] ownAccounts = AccountManager.get(app).getAccountsByType(OWN_ACCOUNT_TYPE);
            if (ownAccounts == null) {
                emit("MASTER_KEY_PREINIT", "MAIN", "ACCOUNT_QUERY_UNAVAILABLE");
                return;
            }
            if (ownAccounts.length != 0) {
                // NEVER rotate the encryption key of an existing real account.
                emit("MASTER_KEY_PREINIT", "MAIN", "ACCOUNT_EXISTS_NO_KEY_UNCHANGED");
                return;
            }
            ClassLoader loader = app.getClass().getClassLoader();
            if (loader == null) loader = app.getClassLoader();
            if (loader == null) {
                emit("MASTER_KEY_PREINIT", "MAIN", "NO_LOADER");
                return;
            }
            Class<?> storeClass = Class.forName(
                "com.yandex.passport.internal.storage.a", false, loader);
            Class<?> cipherClass = Class.forName(
                "com.yandex.passport.internal.core.accounts.v", false, loader);
            Constructor<?> storageCtor = storeClass.getDeclaredConstructor(Context.class);
            storageCtor.setAccessible(true);
            Constructor<?> cryptoCtor = cipherClass.getDeclaredConstructor(
                Context.class, storeClass);
            cryptoCtor.setAccessible(true);
            Method originalKeyMethod = cipherClass.getDeclaredMethod("try");
            originalKeyMethod.setAccessible(true);
            Object originalStorage = storageCtor.newInstance(app);
            Object originalCipher = cryptoCtor.newInstance(app, originalStorage);
            // The issuer's real private method generates/persists its key as-is.
            // Its returned key object is not retained or inspected.
            originalKeyMethod.invoke(originalCipher);
            if (!prefs.contains("master_token_key")) {
                emit("MASTER_KEY_PREINIT", "MAIN", "SDK_DID_NOT_PERSIST");
                return;
            }
            // Serialization fence for the SDK's earlier Editor.apply(); there
            // are no new values in this Editor and no key values are read.
            boolean committed = prefs.edit().commit();
            emit("MASTER_KEY_PREINIT", "MAIN",
                committed ? "ORIGINAL_KEY_PERSISTED" : "PERSISTENCE_UNCONFIRMED");
        } catch (SecurityException failure) {
            emit("MASTER_KEY_PREINIT", "MAIN", "ACCOUNT_ACCESS_DENIED");
        } catch (Throwable failure) {
            // Do not force a key, touch an existing account or suppress SDK exceptions.
            emit("MASTER_KEY_PREINIT", "MAIN", "SDK_UNAVAILABLE");
        }
    }

    private synchronized void observeOriginalPassportDecryptOutcome(Application app) {
        if (passportDecryptOutcomeHooked || app == null
                || !PACKAGE.equals(app.getPackageName())) return;
        try {
            ClassLoader loader = app.getClass().getClassLoader();
            if (loader == null) loader = app.getClassLoader();
            if (loader == null) {
                emit("MASTER_TOKEN_DECRYPT_HOOK", "VENDOR", "NO_LOADER");
                return;
            }
            Class<?> decoder = Class.forName(
                "com.yandex.passport.internal.core.accounts.v", false, loader);
            Class<?> outcome = Class.forName(
                "com.yandex.passport.internal.core.accounts.v$c", false, loader);
            Field failureField = outcome.getDeclaredField("for");
            failureField.setAccessible(true);
            Method m = decoder.getDeclaredMethod("if", String.class);
            hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    String process = isPassportProcess() ? "PASSPORT" : "MAIN";
                    Object result;
                    try {
                        result = chain.proceed();
                    } catch (Throwable failure) {
                        if (passportDecryptOutcomeEvents.incrementAndGet() <= 12)
                            emit("MASTER_TOKEN_DECRYPT", process, "THREW");
                        throw failure;
                    }
                    if (passportDecryptOutcomeEvents.incrementAndGet() <= 12) {
                        String status = "UNAVAILABLE";
                        try {
                            if (outcome.isInstance(result))
                                status = failureField.get(result) == null
                                    ? "NO_EXCEPTION" : "DECRYPT_EXCEPTION";
                        } catch (Throwable ignored) { }
                        emit("MASTER_TOKEN_DECRYPT", process, status);
                    }
                    return result;
                });
            passportDecryptOutcomeHooked = true;
            emit("MASTER_TOKEN_DECRYPT_HOOK", "VENDOR", "REGISTERED");
        } catch (Throwable ignored) {
            emit("MASTER_TOKEN_DECRYPT_HOOK", "VENDOR", "NO_HOOK");
        }
    }

    private synchronized void preparePassportDiagnostics(Application app) {
        if (passportDiagnosticCallbacksReady || app == null || !isPassportProcess() ||
                !PACKAGE.equals(app.getPackageName())) return;
        try {
            Context c = app.getApplicationContext();
            activateDiagnosticContext(c == null ? app : c);
            observeOriginalPassportDecryptOutcome(app);
            emit("PASSPORT_PROCESS", "CLONE_PASSPORT", "APPLICATION_READY");
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle state) {
                    logActivityPhase(a,"CREATED");
                }
                @Override public void onActivityStarted(Activity a) {
                    logActivityPhase(a,"STARTED");
                }
                @Override public void onActivityResumed(Activity a) {
                    logActivityPhase(a,"RESUMED");
                    observeAccountSnapshot(a);
                }
                @Override public void onActivityPaused(Activity a) {
                    logActivityPhase(a,"PAUSED");
                }
                @Override public void onActivityStopped(Activity a) {
                    logActivityPhase(a,"STOPPED");
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {
                    logActivityPhase(a,"SAVE_STATE");
                }
                @Override public void onActivityDestroyed(Activity a) {
                    logActivityPhase(a, a != null && a.isFinishing()
                        ? "DESTROYED_FINISHING" : "DESTROYED_OTHER");
                }
            });
            passportDiagnosticCallbacksReady = true;
        } catch (Throwable ignored) {
            emit("PASSPORT_PROCESS", "CLONE_PASSPORT", "CALLBACKS_FAILED");
        }
    }

    /** A1-479: consume an OWN helper-authorized, one-time local mode handoff.
     * This hook is called before the original publisher Application.onCreate().
     * It never performs network I/O, touches vendor player/queue or removes
     * cached songs. The server already approved START in the previous process.
     */
    private synchronized void bootstrapOwnerModeBeforeApplication(Application app) {
        if(app==null || !PACKAGE.equals(app.getPackageName())
                || !PACKAGE.equals(Application.getProcessName()))return;
        try {
            loadNextTrackManualStop(app);
            android.content.SharedPreferences restart=app.getSharedPreferences(
                "celikom_restart_trial_v1",Context.MODE_PRIVATE);
            long token=restart.getLong("requested_token",-1L);
            if(token<=0L)return; // ordinary app launch; GOLDEN behavior unchanged
            String mode=restart.getString("requested_mode","");
            boolean ownerHasSession="START".equals(mode) && ownerControl(app).hasSession();
            CelikomModeBootstrapLease.Verdict verdict=CelikomModeBootstrapLease.inspect(
                token,restart.getLong("authorized_token",-1L),
                restart.getLong("consumed_token",-1L),
                restart.getLong("bootstrapped_token",-1L),
                restart.getLong("requested_at_wall_ms",0L),System.currentTimeMillis(),
                restart.getLong("requested_generation",0L),
                app.getSharedPreferences("celikom_next_track_buttons_v1",Context.MODE_PRIVATE)
                    .getLong("mode_generation",0L),
                restart.getInt("requested_main_pid",-1),android.os.Process.myPid(),
                mode,ownerManualStopped,ownerHasSession);
            if(verdict!=CelikomModeBootstrapLease.Verdict.ACCEPT_START
                    &&verdict!=CelikomModeBootstrapLease.Verdict.ACCEPT_STOP) {
                emit("OWNER_BOOTSTRAP","MODE_HANDOFF",verdict.name());
                return;
            }
            // Consume BEFORE enabling any grants. If the process dies after
            // this point, a later ordinary launch must not replay old authority.
            if(!restart.edit().putLong("bootstrapped_token",token).commit()) {
                emit("OWNER_BOOTSTRAP","MODE_HANDOFF","CONSUME_COMMIT_FAILED");
                return;
            }
            if(verdict==CelikomModeBootstrapLease.Verdict.ACCEPT_START) {
                boolean ready=ownerControl(app).bootstrapAfterAuthorizedRestart();
                emit("OWNER_BOOTSTRAP","MODE_HANDOFF",
                    ready?"EARLY_START_READY":"START_REJECTED");
            } else {
                // STOP is persisted and owner never becomes enabled here.
                emit("OWNER_BOOTSTRAP","MODE_HANDOFF","EARLY_STOP_READY");
            }
        } catch(Throwable failure) {
            emit("OWNER_BOOTSTRAP","MODE_HANDOFF","FAILED_CLOSED");
        }
    }

    private synchronized void prepareOwnerDiagnostics(Application app) {
        if (app == null || !PACKAGE.equals(app.getPackageName())) return;
        try {
            Context appContext = app.getApplicationContext();
            activateDiagnosticContext(appContext == null ? app : appContext);
            NativeA1481ForensicJournal.mainLaunch(app);
            observeOriginalPassportDecryptOutcome(app);
            preinitializeOriginalMasterKeyIfFresh(app);
            emit("DIAGNOSTIC_CAPTURE", "LOCAL_FILE", "READY");
            emit("DIAGNOSTIC_BUILD", DIAGNOSTIC_BUILD, "ACTIVE");
        } catch (Throwable ignored) { }
        ensureCustomerNotification(app);
        if (diagnosticUiReady) return;
        try {
            installReadOnlyCurrentSongMetadata();
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) {
                    logActivityPhase(activity,"CREATED");
                    observeOriginalPostLoginReceipts(activity);
                }
                @Override public void onActivityStarted(Activity activity) {
                    logActivityPhase(activity,"STARTED");
                }
                @Override public void onActivityResumed(Activity activity) {
                    logActivityPhase(activity,"RESUMED");
                    observeAccountSnapshot(activity);
                    observeOnboardingReadOnly(activity);
                    installCustomerNotificationIntentHook(activity.getClass());
                    attachDiagnosticExportButton(activity);
                    autoStartOwnerIfSession(activity);
                    // Application-scoped STATUS-only observer survives closed C dialogs,
                    // audio pause and Activity stop/screen lock without a new service.
                    NativeCelikomBackgroundPresence approvedBackground=
                        NativeCelikomBackgroundPresence.ensure(
                            activity.getApplicationContext(),ownerControl(activity),
                            CURRENT_CUSTOMER_SONG);
                    approvedRefreshBackground=approvedBackground;
                    approvedRefreshContext=activity.getApplicationContext();
                    approvedBackground.addListener(approvedRefreshListener);
                    syncCustomerSongState();
                    if(customerNotification!=null) {
                        customerNotification.refreshIfPermissionGranted();
                        customerNotification.refresh();
                    }
                    handleCustomerNotificationIntent(activity,activity.getIntent());
                }
                @Override public void onActivityPaused(Activity activity) {
                    logActivityPhase(activity,"PAUSED");
                }
                @Override public void onActivityStopped(Activity activity) {
                    logActivityPhase(activity,"STOPPED");
                }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {
                    logActivityPhase(activity,"SAVE_STATE");
                }
                @Override public void onActivityDestroyed(Activity activity) {
                    try {
                        logActivityPhase(activity,
                            activity != null && activity.isFinishing()
                                ? "DESTROYED_FINISHING":"DESTROYED_OTHER");
                    } catch (Throwable ignored) { }
                }
            });
            diagnosticUiReady = true;
        } catch (Throwable ignored) {
            emit("DIAGNOSTIC_UI", "ACTIVITY_CALLBACKS", "NO_HOOK");
        }
    }

    /**
     * Narrow, clone-only navigation witness, enabled by owner-device evidence
     * showing a single process session and no fatal dispatch. We observe
     * framework navigation and activity lifecycle phases without changing
     * intents, URLs, authentication, results or the app's exit behavior.
     */
    private static String activityFamily(Activity activity) {
        if (activity == null) return "UNKNOWN_ACTIVITY";
        try {
            String name = activity.getClass().getName();
            if ("ru.yandex.music.main.MainScreenActivity".equals(name))
                return "MAIN_ACTIVITY";
            if ("ru.yandex.music.entry.EntryScreenActivity".equals(name))
                return "ENTRY_ACTIVITY";
            if ("ru.yandex.music.wizard3.WizardActivity".equals(name)
                    || "ru.yandex.music.wizard.WizardActivityOld".equals(name))
                return "WIZARD_ACTIVITY";
            if (name.startsWith("com.yandex.passport.")
                    || name.startsWith("ru.yandex.passport."))
                return "PASSPORT_ACTIVITY";
            if (name.startsWith("ru.yandex.") || name.startsWith("com.yandex."))
                return "VENDOR_ACTIVITY";
            return "OTHER_ACTIVITY";
        } catch (Throwable ignored) {
            return "UNKNOWN_ACTIVITY";
        }
    }


    /**
     * Read-only exact Yandex_Music/onboarding write witness.
     *
     * Tracks only SharedPreferences instances requested under the exact
     * Yandex_Music filename, their Editor instances, and putBoolean("onboarding").
     * It records the caller class/method and whether the real Editor commit/apply
     * returns. No preference is read or written by this observer.
     */
    private static String onboardingWriterCaller() {
        try {
            for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
                String owner = frame.getClassName();
                if (owner == null || owner.isEmpty()
                        || owner.startsWith(ExitCallsiteWitness.class.getName())
                        || owner.startsWith("pro.celikom.a1exitwitness.")
                        || owner.startsWith("io.github.libxposed.")
                        || owner.startsWith("org.lsposed.")
                        || owner.startsWith("de.robv.android.xposed.")
                        || owner.startsWith("com.android.")
                        || owner.startsWith("android.")
                        || owner.startsWith("java.")
                        || owner.startsWith("dalvik.")
                        || owner.startsWith("sun.")) continue;
                String method = frame.getMethodName();
                if (method == null || method.isEmpty()) method = "UNKNOWN";
                return owner + "_" + method;
            }
        } catch (Throwable ignored) { }
        return "UNKNOWN";
    }

    private synchronized void installOnboardingWriterWitness() {
        if (onboardingWriterHooked) return;
        try {
            Class<?> contextImpl = Class.forName("android.app.ContextImpl", false, null);
            Method getPrefs = contextImpl.getDeclaredMethod(
                "getSharedPreferences", String.class, int.class);
            getPrefs.setAccessible(true);
            hook(getPrefs).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object result = chain.proceed();
                    try {
                        Object name = chain.getArg(0);
                        if ("Yandex_Music".equals(name) && result != null)
                            onboardingPreferenceStores.put(result, Boolean.TRUE);
                    } catch (Throwable ignored) { }
                    return result;
                });

            Class<?> prefsImpl = Class.forName("android.app.SharedPreferencesImpl", false, null);
            Method edit = prefsImpl.getDeclaredMethod("edit");
            edit.setAccessible(true);
            hook(edit).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object result = chain.proceed();
                    try {
                        if (onboardingPreferenceStores.containsKey(chain.getThisObject())
                                && result != null)
                            yandexMusicPreferenceEditors.put(result, Boolean.TRUE);
                    } catch (Throwable ignored) { }
                    return result;
                });

            Class<?> editorImpl = Class.forName(
                "android.app.SharedPreferencesImpl$EditorImpl", false, null);
            Method putBoolean = editorImpl.getDeclaredMethod(
                "putBoolean", String.class, boolean.class);
            putBoolean.setAccessible(true);
            hook(putBoolean).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object editor = chain.getThisObject();
                    Object key = chain.getArg(0);
                    boolean value = Boolean.TRUE.equals(chain.getArg(1));
                    Object result = chain.proceed();
                    try {
                        if (yandexMusicPreferenceEditors.containsKey(editor)
                                && "onboarding".equals(key)
                                && onboardingWriterEvents.incrementAndGet() <= 24) {
                            onboardingPreferenceEditors.put(editor, value);
                            emit("ONBOARDING_WRITE", onboardingWriterCaller(),
                                value ? "TRUE" : "FALSE");
                        }
                    } catch (Throwable ignored) { }
                    return result;
                });

            Method commit = editorImpl.getDeclaredMethod("commit");
            commit.setAccessible(true);
            hook(commit).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object editor = chain.getThisObject();
                    boolean tracked = onboardingPreferenceEditors.containsKey(editor);
                    Object result = chain.proceed();
                    if (tracked) {
                        onboardingPreferenceEditors.remove(editor);
                        yandexMusicPreferenceEditors.remove(editor);
                        emit("ONBOARDING_WRITE_PERSIST", "COMMIT",
                            Boolean.TRUE.equals(result) ? "TRUE" : "FALSE");
                    }
                    return result;
                });

            Method apply = editorImpl.getDeclaredMethod("apply");
            apply.setAccessible(true);
            hook(apply).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object editor = chain.getThisObject();
                    boolean tracked = onboardingPreferenceEditors.containsKey(editor);
                    Object result = chain.proceed();
                    if (tracked) {
                        onboardingPreferenceEditors.remove(editor);
                        yandexMusicPreferenceEditors.remove(editor);
                        emit("ONBOARDING_WRITE_PERSIST", "APPLY", "RETURN");
                    }
                    return result;
                });

            onboardingWriterHooked = true;
            emit("ONBOARDING_WRITER_HOOK", "ANDROID", "REGISTERED");
        } catch (Throwable ignored) {
            emit("ONBOARDING_WRITER_HOOK", "ANDROID", "NO_HOOK");
        }
    }

    /**
     * Real, clone-owned original Yandex startup gate. The exact issuer-signed
     * 2025 MainScreenActivity reads this boolean from Yandex_Music prefs;
     * an issuer onboarding callback also writes it. Observe it ONLY.
     * No preference edit, login change, forced navigation or account access.
     */
    private void observeOnboardingReadOnly(Activity activity) {
        if (activity==null || !PACKAGE.equals(activity.getPackageName())
                || !PACKAGE.equals(Application.getProcessName())
                || onboardingReads.incrementAndGet()>20) return;
        try {
            android.content.SharedPreferences prefs=activity.getSharedPreferences(
                "Yandex_Music", Context.MODE_PRIVATE);
            String state=!prefs.contains("onboarding") ? "UNSET"
                : prefs.getBoolean("onboarding",false) ? "TRUE" : "FALSE";
            emit("ONBOARDING_PREF",activityFamily(activity),state);
        } catch (Throwable ignored) {
            emit("ONBOARDING_PREF",activityFamily(activity),"UNAVAILABLE");
        }
    }


    /**
     * Return only a fixed category for the two exact original callers of qY5.if.
     * Stack contents and arbitrary class names are never emitted.
     */
    private static String originalPostLoginCallerCategory() {
        try {
            StackTraceElement[] frames = Thread.currentThread().getStackTrace();
            int limit = Math.min(frames.length, 48);
            for (int i = 0; i < limit; i++) {
                StackTraceElement frame = frames[i];
                String owner = frame.getClassName();
                String method = frame.getMethodName();
                if ("oY5$a".equals(owner) && "emit".equals(method))
                    return "PASSPORT_LOGIN_RESULT";
                if ("pY5$a".equals(owner) && "emit".equals(method))
                    return "AUTOLOGIN_UID_RESULT";
            }
        } catch (Throwable ignored) { }
        return "OTHER_CALLER";
    }

    /**
     * Exact immutable 2025.10.4 publisher result chain, read-only:
     * ZX5.if(WS3) -> hT3.try(Bundle,String) -> YS3.if(lw4,boolean).
     * Strict, version-pinned method signatures; no payload/extras/token reads.
     * Only armed in clone MAIN when a real Entry Activity is created.
     * There is NO synthetic Success(userInfo), preference write or launch.
     */
    /**
     * Closed, no-secret reason classes from the original coroutine's token
     * request. Never serialize the continuation result, token, exception,
     * message, stack, UID, account, or request arguments.
     */
    private static String tokenRequestErrorCategory(Throwable error) {
        if (error == null) return "NO_THROWABLE";
        if (error instanceof java.net.SocketTimeoutException) return "TIMEOUT";
        if (error instanceof java.net.UnknownHostException) return "DNS";
        // Only code-defined class identity is read. The exact known short
        // Passport SDK exception subclass is a closed enum, not a message.
        // Never read exception text, account data, tokens or request args.
        String name = error.getClass().getName();
        final String apiPrefix = "com.yandex.passport.api.exception.";
        if (name.startsWith(apiPrefix)) {
            String subclass = name.substring(apiPrefix.length());
            switch (subclass) {
            case "a": return "PASSPORT_API_LOWER_A";
            case "b": return "PASSPORT_API_LOWER_B";
            case "c": return "PASSPORT_API_LOWER_C";
            case "d": return "PASSPORT_API_LOWER_D";
            case "e": return "PASSPORT_API_LOWER_E";
            case "f": return "PASSPORT_API_LOWER_F";
            case "g": return "PASSPORT_API_LOWER_G";
            case "i": return "PASSPORT_API_LOWER_I";
            case "j": return "PASSPORT_API_LOWER_J";
            case "k": return "PASSPORT_API_LOWER_K";
            case "l": return "PASSPORT_API_LOWER_L";
            case "m": return "PASSPORT_API_LOWER_M";
            case "n": return "PASSPORT_API_LOWER_N";
            case "o": return "PASSPORT_API_LOWER_O";
            case "p": return "PASSPORT_API_LOWER_P";
            case "q": return "PASSPORT_API_LOWER_Q";
            case "r": return "PASSPORT_API_LOWER_R";
            case "s": return "PASSPORT_API_LOWER_S";
            case "t": return "PASSPORT_API_LOWER_T";
            case "u": return "PASSPORT_API_LOWER_U";
            case "v": return "PASSPORT_API_LOWER_V";
            case "w": return "PASSPORT_API_LOWER_W";
            case "x": return "PASSPORT_API_LOWER_X";
            case "y": return "PASSPORT_API_LOWER_Y";
            case "A": return "PASSPORT_API_UPPER_A";
            case "B": return "PASSPORT_API_UPPER_B";
            case "C": return "PASSPORT_API_UPPER_C";
            case "D": return "PASSPORT_API_UPPER_D";
            case "E": return "PASSPORT_API_UPPER_E";
            case "F": return "PASSPORT_API_UPPER_F";
                default: return "PASSPORT_API_OTHER_CLASS";
            }
        }
        if ("com.yandex.passport.data.exceptions.a".equals(name))
            return "PASSPORT_DATA_EXC_A";
        if ("com.yandex.passport.data.exceptions.b".equals(name))
            return "PASSPORT_DATA_EXC_B";
        if ("com.yandex.passport.data.exceptions.c".equals(name))
            return "PASSPORT_DATA_EXC_C";
        if ("com.yandex.passport.data.exceptions.d".equals(name))
            return "PASSPORT_DATA_EXC_D";
        if ("com.yandex.passport.data.exceptions.e".equals(name))
            return "PASSPORT_DATA_EXC_E";
        if ("com.yandex.passport.data.exceptions.f".equals(name))
            return "PASSPORT_DATA_EXC_F";
        if ("com.yandex.passport.data.exceptions.g".equals(name))
            return "PASSPORT_DATA_EXC_G";
        if ("com.yandex.passport.data.exceptions.h".equals(name))
            return "PASSPORT_DATA_EXC_H";
        if ("com.yandex.passport.data.exceptions.i".equals(name))
            return "PASSPORT_DATA_EXC_I";
        if ("com.yandex.passport.internal.core.accounts.s".equals(name))
            return "PASSPORT_INTERNAL_ACCOUNTS_S";
        if ("com.yandex.passport.internal.core.accounts.v$a".equals(name))
            return "PASSPORT_INTERNAL_ACCOUNTS_V_A";
        if ("com.yandex.passport.internal.link_auth.c".equals(name))
            return "PASSPORT_INTERNAL_LINK_AUTH_C";
        if ("com.yandex.passport.internal.sloth.credentialmanager.a$a".equals(name))
            return "PASSPORT_INTERNAL_CREDENTIAL_A_A";
        if ("com.yandex.passport.internal.sso.p".equals(name))
            return "PASSPORT_INTERNAL_SSO_P";
        if ("com.yandex.passport.internal.ui.social.gimap.b".equals(name))
            return "PASSPORT_INTERNAL_GIMAP_B";
        if ("com.yandex.passport.legacy.lx.p$a".equals(name))
            return "PASSPORT_LEGACY_LX_P_A";
        if ("com.yandex.passport.sloth.A".equals(name))
            return "PASSPORT_SLOTH_UPPER_A";
        if ("com.yandex.passport.sloth.command.d".equals(name))
            return "PASSPORT_SLOTH_COMMAND_D";
        if ("com.yandex.passport.sloth.d".equals(name))
            return "PASSPORT_SLOTH_LOWER_D";
        if ("com.yandex.passport.common.exception.a".equals(name))
            return "PASSPORT_COMMON_A";
        if ("com.yandex.passport.common.exception.b".equals(name))
            return "PASSPORT_COMMON_B";
        if ("com.yandex.passport.internal.network.exception.a".equals(name))
            return "PASSPORT_INTERNAL_NETWORK_A";
        if ("com.yandex.passport.common.network.BackendError".equals(name))
            return "PASSPORT_COMMON_BACKEND";
        if (name.startsWith("com.yandex.passport.internal.network."))
            return "PASSPORT_INTERNAL_NETWORK_OTHER";
        if (name.startsWith("com.yandex.passport.internal.core."))
            return "PASSPORT_INTERNAL_CORE_OTHER";
        if (name.startsWith("com.yandex.passport.internal."))
            return "PASSPORT_INTERNAL_OTHER";
        if (name.startsWith("com.yandex.passport.common."))
            return "PASSPORT_COMMON_OTHER";
        if (name.startsWith("com.yandex.passport.api."))
            return "PASSPORT_API_OTHER";
        if (name.startsWith("com.yandex.passport."))
            return "PASSPORT_SDK_OTHER";
        if (error instanceof java.io.IOException) return "NETWORK_OR_IO";
        if (error instanceof SecurityException) return "SECURITY";
        if (error instanceof IllegalStateException) return "ILLEGAL_STATE";
        return "OTHER_FAILURE";
    }

    private synchronized void observeOriginalPostLoginReceipts(Activity activity) {
        if (activity == null || !PACKAGE.equals(Application.getProcessName())
                || !"ENTRY_ACTIVITY".equals(activityFamily(activity))
                || (postLoginPipelineHooked && postLoginFlowHooked
                    && postLoginPublishHooked && postLoginConsumeHooked
                    && postLoginNativeRouteHooked)
                || postLoginHookAttempts.incrementAndGet() > 3) return;
        ClassLoader loader = activity.getClass().getClassLoader();
        if (loader == null) loader = activity.getClassLoader();
        if (loader == null) {
            emit("POSTLOGIN_HOOK", "ENTRY", "NO_LOADER");
            return;
        }
        // Original 2025 qY5 coroutine: observe the stage and terminal subtype.
        // At token-resume only, classify the return object's TYPE and a fixed
        // failure-family enum; never serialize, copy, log, or modify any token,
        // account, error message, userInfo, or callback payload.
        // No synthetic login or invocation of the vendor coroutine is allowed.
        if (!postLoginPipelineHooked) {
            try {
                Class<?> owner = Class.forName("qY5", false, loader);
                Class<?> passportUser =
                    Class.forName("com.yandex.passport.api.n0", false, loader);
                Class<?> continuation = Class.forName("Oe2", false, loader);
                Class<?> resumed = Class.forName("nY5", false, loader);
                Field stateField = resumed.getDeclaredField("continue");
                stateField.setAccessible(true);
                // Exact signed original: nY5.private holds zW8, NOT the
                // direct token or failure. qY5.if first reads zW8.default
                // at its resume site before checking String vs zW8$b.
                // Read only class identity; NEVER read or emit a token value.
                Field tokenResumeResult = resumed.getDeclaredField("private");
                tokenResumeResult.setAccessible(true);
                Class<?> tokenEnvelope = Class.forName("zW8", false, loader);
                Field tokenEnvelopePayload = tokenEnvelope.getDeclaredField("default");
                tokenEnvelopePayload.setAccessible(true);
                Class<?> tokenFailure = Class.forName("zW8$b", false, loader);
                Field tokenFailureCause = tokenFailure.getDeclaredField("default");
                tokenFailureCause.setAccessible(true);
                Method m = owner.getDeclaredMethod("if", owner, boolean.class,
                    passportUser, continuation);
                hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        String stage = "INITIAL";
                        boolean initialCall = true;
                        try {
                            Object frame = chain.getArg(3);
                            if (resumed.isInstance(frame)) {
                                initialCall = false;
                                int state = stateField.getInt(frame) & Integer.MAX_VALUE;
                                stage = state == 1 ? "AFTER_TOKEN_REQUEST" :
                                    state == 2 ? "AFTER_USERINFO_REQUEST" :
                                    state == 3 ? "AFTER_SYNC" : "OTHER_STAGE";
                            }
                        } catch (Throwable ignored) { stage = "UNKNOWN_STAGE"; }
                        if (initialCall &&
                                postLoginPipelineSourceEvents.incrementAndGet() <= 8) {
                            emit("LOGIN_PIPELINE_SOURCE", "ENTRY",
                                originalPostLoginCallerCategory());
                        }
                        if ("AFTER_TOKEN_REQUEST".equals(stage)
                                && postLoginTokenOutcomeEvents.incrementAndGet() <= 12) {
                            try {
                                Object frame = chain.getArg(3);
                                Object envelope = tokenResumeResult.get(frame);
                                if (!tokenEnvelope.isInstance(envelope)) {
                                    emit("LOGIN_TOKEN_OUTCOME", "ENTRY", "UNEXPECTED_ENVELOPE");
                                } else {
                                    // The field contains a real token String or
                                    // the SDK failure object. Only inspect type.
                                    Object payload = tokenEnvelopePayload.get(envelope);
                                    boolean isFailure = payload != null
                                        && tokenFailure.isInstance(payload);
                                    String category = payload == null ? "WRAPPED_NULL" :
                                        isFailure ? "WRAPPED_FAILURE" :
                                        payload instanceof String ? "WRAPPED_STRING" :
                                        "WRAPPED_OTHER";
                                    emit("LOGIN_TOKEN_OUTCOME", "ENTRY", category);
                                    if (isFailure) {
                                        Object cause = tokenFailureCause.get(payload);
                                        if (cause instanceof Throwable) {
                                            Throwable reason = (Throwable) cause;
                                            emit("LOGIN_TOKEN_ERROR_KIND", "ENTRY",
                                                tokenRequestErrorCategory(reason));
                                            // Only classify one immediate Throwable cause;
                                            // never inspect or output its message, values,
                                            // stack, UID, token or request metadata.
                                            try {
                                                Throwable nested = reason.getCause();
                                                if (nested != null && nested != reason)
                                                    emit("LOGIN_TOKEN_CAUSE_KIND", "ENTRY",
                                                        tokenRequestErrorCategory(nested));
                                            } catch (Throwable ignored) { }
                                        } else {
                                            emit("LOGIN_TOKEN_ERROR_KIND", "ENTRY",
                                                "NO_THROWABLE");
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                                emit("LOGIN_TOKEN_OUTCOME", "ENTRY", "UNAVAILABLE");
                            }
                        }
                        Object result;
                        try {
                            result = chain.proceed();
                        } catch (Throwable failure) {
                            if (postLoginPipelineEvents.incrementAndGet() <= 32)
                                emit("LOGIN_PIPELINE_RESULT", stage, "THREW");
                            throw failure;
                        }
                        try {
                            if (postLoginPipelineEvents.incrementAndGet() <= 32) {
                                String type = result == null ? "" :
                                    result.getClass().getName();
                                String category =
                                    "qY5$a$a".equals(type) ? "NO_USERINFO_RESULT" :
                                    "qY5$a$b".equals(type) ? "EXTERNAL_HANDOFF" :
                                    "qY5$a$c".equals(type) ? "USERINFO_READY" :
                                    "NONTERMINAL_OR_OTHER";
                                emit("LOGIN_PIPELINE_RESULT", stage, category);
                            }
                        } catch (Throwable ignored) { }
                        return result;
                    });
                postLoginPipelineHooked = true;
                emit("POSTLOGIN_HOOK", "PIPELINE", "REGISTERED");
            } catch (Throwable ignored) {
                emit("POSTLOGIN_HOOK", "PIPELINE", "NO_HOOK");
            }
        }
        // Original LoginFragment flow emission: only class identity, never
        // a user-info object, result payload, URL, token, account or exception.
        if (!postLoginFlowHooked) {
            try {
                Class<?> receiver = Class.forName("eY5$a", false, loader);
                Class<?> continuation =
                    Class.forName("kotlin.coroutines.Continuation", false, loader);
                Method m = receiver.getDeclaredMethod(
                    "emit", Object.class, continuation);
                hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            if (postLoginFlowEvents.incrementAndGet() <= 24) {
                                Object event = chain.getArg(0);
                                String type = event == null ? "" :
                                    event.getClass().getName();
                                String category =
                                    "qY5$a$a".equals(type) ? "NO_USERINFO_RESULT" :
                                    "qY5$a$b".equals(type) ? "EXTERNAL_HANDOFF" :
                                    "qY5$a$c".equals(type) ? "USERINFO_READY" :
                                    "OTHER_FLOW_STATE";
                                emit("LOGIN_FLOW_RESULT", "ENTRY", category);
                            }
                        } catch (Throwable ignored) { }
                        return chain.proceed();
                    });
                postLoginFlowHooked = true;
                emit("POSTLOGIN_HOOK", "FLOW", "REGISTERED");
            } catch (Throwable ignored) {
                emit("POSTLOGIN_HOOK", "FLOW", "NO_HOOK");
            }
        }
        if (!postLoginPublishHooked) {
            try {
                Class<?> receiver = Class.forName("ZX5", false, loader);
                Class<?> resultType = Class.forName("WS3", false, loader);
                Method m = receiver.getDeclaredMethod("if", resultType);
                hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            if (postLoginStageEvents.incrementAndGet() <= 32) {
                                Object event = chain.getArg(0);
                                // Exact type comparison only: no String from the event.
                                String kind = event != null
                                    && "WS3$b".equals(event.getClass().getName())
                                    ? "REAL_USERINFO_SUCCESS" : "OTHER_RESULT";
                                emit("POSTLOGIN_PUBLISH", "ENTRY", kind);
                            }
                        } catch (Throwable ignored) { }
                        return chain.proceed();
                    });
                postLoginPublishHooked = true;
                emit("POSTLOGIN_HOOK", "PUBLISH", "REGISTERED");
            } catch (Throwable ignored) {
                emit("POSTLOGIN_HOOK", "PUBLISH", "NO_HOOK");
            }
        }
        if (!postLoginConsumeHooked) {
            try {
                Class<?> receiver = Class.forName("hT3", false, loader);
                Method m = receiver.getDeclaredMethod("try", Bundle.class, String.class);
                hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            Object key = chain.getArg(1);
                            if ("EntryScreenCloseLoginKey".equals(key)
                                    && postLoginStageEvents.incrementAndGet() <= 32)
                                emit("POSTLOGIN_CONSUME", "ENTRY", "RESULT_KEY_DELIVERED");
                        } catch (Throwable ignored) { }
                        return chain.proceed();
                    });
                postLoginConsumeHooked = true;
                emit("POSTLOGIN_HOOK", "CONSUME", "REGISTERED");
            } catch (Throwable ignored) {
                emit("POSTLOGIN_HOOK", "CONSUME", "NO_HOOK");
            }
        }
        if (!postLoginNativeRouteHooked) {
            try {
                Class<?> receiver = Class.forName("YS3", false, loader);
                Class<?> info = Class.forName("lw4", false, loader);
                Method m = receiver.getDeclaredMethod("if", info, boolean.class);
                hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        boolean tracked = false;
                        try {
                            if (postLoginStageEvents.incrementAndGet() <= 32) {
                                Object flag = chain.getArg(1);
                                emit("POSTLOGIN_MAIN_ROUTE", "ENTRY",
                                    Boolean.TRUE.equals(flag) ? "MAIN_REQUESTED"
                                        : "OTHER_ROUTE");
                                tracked = true;
                            }
                        } catch (Throwable ignored) { }
                        try {
                            Object result = chain.proceed();
                            if (tracked) emit("POSTLOGIN_MAIN_ROUTE", "ENTRY", "RETURN");
                            return result;
                        } catch (Throwable failure) {
                            if (tracked) emit("POSTLOGIN_MAIN_ROUTE", "ENTRY", "THREW");
                            throw failure;
                        }
                    });
                postLoginNativeRouteHooked = true;
                emit("POSTLOGIN_HOOK", "NATIVE_ROUTE", "REGISTERED");
            } catch (Throwable ignored) {
                emit("POSTLOGIN_HOOK", "NATIVE_ROUTE", "NO_HOOK");
            }
        }
    }

    /** Only compare the Intent action against the known fixed result action.
     * Never inspect Intent fields, identity, URL, account or token extras. */
    private synchronized boolean observeLoginResultNewIntent() {
        if (newIntentObserverArmed) return true;
        try {
            Method m=android.app.Instrumentation.class.getDeclaredMethod(
                "callActivityOnNewIntent",Activity.class,Intent.class);
            hook(m).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        Object receiver=chain.getArg(0);
                        Object data=chain.getArg(1);
                        if (receiver instanceof Activity
                                && PACKAGE.equals(((Activity)receiver).getPackageName())
                                && newIntentObserved.incrementAndGet()<=24) {
                            String action=data instanceof Intent
                                ? ((Intent)data).getAction() : null;
                            emit("ACTIVITY_NEW_INTENT",
                                activityFamily((Activity)receiver),
                                "com.yandex.passport.ACTION_LOGIN_RESULT".equals(action)
                                    ? "LOGIN_RESULT" : "OTHER");
                        }
                    } catch (Throwable ignored) { }
                    return chain.proceed();
                });
            newIntentObserverArmed=true;
            return true;
        } catch (Throwable ignored) {
            emit("ACTIVITY_NEW_INTENT_HOOK","ANDROID","NO_HOOK");
            return false;
        }
    }

    private static String intentActionCategory(Intent intent) {
        if (intent == null) return "NULL";
        try {
            String action = intent.getAction();
            if (action == null) return "NONE";
            if (Intent.ACTION_VIEW.equals(action)) return "VIEW";
            if (Intent.ACTION_MAIN.equals(action)) return "MAIN";
            if (Intent.ACTION_SEND.equals(action)) return "SEND";
            if (Intent.ACTION_GET_CONTENT.equals(action)) return "GET_CONTENT";
            if (Intent.ACTION_CHOOSER.equals(action)) return "CHOOSER";
            return "OTHER";
        } catch (Throwable ignored) { return "UNKNOWN"; }
    }

    private static String intentDestinationCategory(Intent intent) {
        if (intent == null) return "NULL";
        try {
            ComponentName component = intent.getComponent();
            String target = component != null ? component.getPackageName() : intent.getPackage();
            if (target == null) return "IMPLICIT";
            if (PACKAGE.equals(target)) return "OWN";
            if ("ru.yandex.music".equals(target)) return "PUBLISHER";
            return "EXTERNAL";
        } catch (Throwable ignored) { return "UNKNOWN"; }
    }

    private void logActivityPhase(Activity activity, String phase) {
        try {
            if (activity == null || !PACKAGE.equals(activity.getPackageName())) return;
            if (activityPhasesLogged.incrementAndGet() <= 96)
                emit("ACTIVITY_PHASE", activityFamily(activity), phase);
        } catch (Throwable ignored) { }
    }

    // Emit no identifiers, URLs, extras or argument values from navigation.
    private static String ownActivityTargetShape(Intent intent) {
        // Only Intent's already-in-memory fields: no PackageManager IPC,
        // no package resolution, no Activity launch, no URL/extras.
        if (intent == null) return "NULL_INTENT";
        try {
            ComponentName component = intent.getComponent();
            if (component != null) {
                if (!PACKAGE.equals(component.getPackageName()))
                    return "EXPLICIT_OTHER_PACKAGE";
                String cls = component.getClassName();
                if ("ru.yandex.music.main.MainScreenActivity".equals(cls))
                    return "EXPLICIT_OWN_MAIN";
                if ("ru.yandex.music.entry.EntryScreenActivity".equals(cls))
                    return "EXPLICIT_OWN_ENTRY";
                if ("ru.yandex.music.wizard.WizardActivityOld".equals(cls) ||
                        "ru.yandex.music.wizard3.WizardActivity".equals(cls))
                    return "EXPLICIT_OWN_WIZARD";
                if (cls.startsWith("com.yandex.passport."))
                    return "EXPLICIT_OWN_PASSPORT";
                if (cls.startsWith("ru.yandex.music."))
                    return "EXPLICIT_OWN_MUSIC_OTHER";
                if (cls.startsWith("com.yandex.plus."))
                    return "EXPLICIT_OWN_PLUS";
                if (cls.startsWith("ru.yandex.") || cls.startsWith("com.yandex."))
                    return "EXPLICIT_OWN_VENDOR_OTHER";
                return "EXPLICIT_OWN_OTHER";
            }
            String target = intent.getPackage();
            if (PACKAGE.equals(target)) return "IMPLICIT_OWN_PACKAGE";
            if ("ru.yandex.music".equals(target)) return "IMPLICIT_PUBLISHER_PACKAGE";
            if (target != null) return "IMPLICIT_OTHER_PACKAGE";
            return "IMPLICIT_UNSCOPED";
        } catch (Throwable ignored) {
            return "INTENT_SHAPE_UNAVAILABLE";
        }
    }

    private static String ownActivityFlagsCategory(Intent intent) {
        if (intent == null) return "NO_INTENT";
        try {
            int flags = intent.getFlags();
            if ((flags & Intent.FLAG_ACTIVITY_CLEAR_TASK) != 0) return "CLEAR_TASK";
            if ((flags & Intent.FLAG_ACTIVITY_CLEAR_TOP) != 0) return "CLEAR_TOP";
            if ((flags & Intent.FLAG_ACTIVITY_NEW_TASK) != 0) return "NEW_TASK";
            if ((flags & Intent.FLAG_ACTIVITY_SINGLE_TOP) != 0) return "SINGLE_TOP";
            return "OTHER_OR_NONE";
        } catch (Throwable ignored) {
            return "FLAGS_UNAVAILABLE";
        }
    }

    private static String ownActivityStartErrorCategory(Throwable failure) {
        if (failure instanceof android.content.ActivityNotFoundException)
            return "ACTIVITY_NOT_FOUND";
        if (failure instanceof SecurityException) return "SECURITY_EXCEPTION";
        if (failure instanceof IllegalArgumentException) return "ILLEGAL_ARGUMENT";
        return "OTHER_THROW";
    }

    /** Only coarse RESULT_OK/CANCELED categories. Never inspect Intent,
     * extras, tokens, names or authorization data. */
    private synchronized boolean observePassportResultDelivery() {
        if (activityResultHooked) return true;
        int registered=0;
        // Only the result category is observed; no Intent fields or extras.
        for (Class<?>[] signature : new Class<?>[][] {
                new Class<?>[]{int.class},
                new Class<?>[]{int.class, Intent.class}}) {
            try {
                Method method=Activity.class.getDeclaredMethod("setResult",signature);
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        try {
                            Object receiver=chain.getThisObject();
                            if (receiver instanceof Activity
                                    && PACKAGE.equals(((Activity)receiver).getPackageName())
                                    && "PASSPORT_ACTIVITY".equals(activityFamily((Activity)receiver))
                                    && activityResultProducerObservations.incrementAndGet()<=32) {
                                Object result=chain.getArg(0);
                                String category=!(result instanceof Integer)
                                    ? "UNKNOWN" : ((Integer)result)==Activity.RESULT_OK
                                    ? "OK" : ((Integer)result)==Activity.RESULT_CANCELED
                                    ? "CANCELED" : "OTHER";
                                emit("ACTIVITY_RESULT",activityFamily((Activity)receiver),
                                    category);
                            }
                        } catch (Throwable ignored) { }
                        return chain.proceed();
                    });
                registered++;
            } catch (Throwable ignored) { }
        }
        activityResultHooked=registered==2;
        emit("ACTIVITY_RESULT_HOOK","ANDROID",
            registered==2 ? "BOTH" : registered==1 ? "PARTIAL" : "NO_HOOK");
        return registered>0;
    }

    /**
     * Observe framework delivery of an Activity result to the real Entry host.
     * setResult() in Passport is only the producer side; this hook records the
     * receiver-side dispatch category without inspecting who, request code,
     * Intent, extras or any authentication payload.
     */
    private synchronized boolean observeEntryActivityResultDelivery() {
        if (activityResultDeliveryHooked) return true;
        try {
            Method method = Activity.class.getDeclaredMethod(
                "dispatchActivityResult", String.class, int.class, int.class, Intent.class, String.class);
            method.setAccessible(true);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        Object receiver = chain.getThisObject();
                        if (receiver instanceof Activity
                                && PACKAGE.equals(((Activity) receiver).getPackageName())
                                && "ENTRY_ACTIVITY".equals(activityFamily((Activity) receiver))
                                && activityResultDeliveryObservations.incrementAndGet() <= 48) {
                            Object raw = chain.getArg(2);
                            String category = !(raw instanceof Integer) ? "UNKNOWN"
                                : ((Integer) raw) == Activity.RESULT_OK ? "OK"
                                : ((Integer) raw) == Activity.RESULT_CANCELED
                                    ? "CANCELED" : "OTHER";
                            emit("ACTIVITY_RESULT_DELIVERY", "ENTRY_ACTIVITY", category);
                        }
                    } catch (Throwable ignored) { }
                    return chain.proceed();
                });
            activityResultDeliveryHooked = true;
            emit("ACTIVITY_RESULT_DELIVERY_HOOK", "ANDROID", "REGISTERED");
            return true;
        } catch (Throwable ignored) {
            emit("ACTIVITY_RESULT_DELIVERY_HOOK", "ANDROID", "NO_HOOK");
            return false;
        }
    }

    /** A1-367: read-only install-window and finish-call attribution.
     * The old native-companion OTA receiver is NOT packaged inside this
     * independent Yandex 2025 clone. Never infer that its callback ran here.
     * No raw stack, package path, timestamps, account fields or exception text.
     */
    private static String cloneInstallAge(Context context) {
        try {
            android.content.pm.PackageInfo info=context.getPackageManager()
                .getPackageInfo(PACKAGE,0);
            long now=System.currentTimeMillis();
            long age=now-info.lastUpdateTime;
            if(age<0)return "CLOCK_UNCERTAIN";
            if(age<300000L)return "INSTALLED_WITHIN_5_MIN";
            if(age<3600000L)return "INSTALLED_WITHIN_1H";
            if(age<86400000L)return "INSTALLED_WITHIN_1D";
            return "INSTALLED_EARLIER";
        }catch(Throwable ignored){return "INSTALL_TIME_UNAVAILABLE";}
    }

    private static String finishCallerFamily() {
        try {
            StackTraceElement[] frames=Thread.currentThread().getStackTrace();
            for(StackTraceElement frame:frames) {
                String name=frame.getClassName();
                if(name==null || name.startsWith("java.lang.Thread")
                        || name.startsWith("pro.celikom.a1exitwitness.ExitCallsiteWitness")
                        || name.startsWith("org.lsposed") || name.startsWith("io.github.libxposed")
                        || name.startsWith("de.robv.android.xposed"))continue;
                String lower=name.toLowerCase(java.util.Locale.ROOT);
                // Only finite coarse categories. Even an update-shaped finish
                // is evidence to investigate, not proof the updater succeeded.
                if(lower.contains("update")||lower.contains("install"))
                    return "UPDATE_SHAPED_CALLER";
                if(name.startsWith("android.")||name.startsWith("com.android."))
                    continue;
                if(name.startsWith("pro.celikom."))return "CELIKOM_CALLER";
                if(name.startsWith("ru.yandex.")||name.startsWith("com.yandex."))
                    return "YANDEX_CALLER";
                return "OTHER_APP_CALLER";
            }
        }catch(Throwable ignored){}
        return "CALLER_UNKNOWN";
    }

    private boolean observeOwnActivityFinish(String methodName) {
        try {
            Method method = Activity.class.getDeclaredMethod(methodName);
            method.setAccessible(true);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    try {
                        Object receiver = chain.getThisObject();
                        if (receiver instanceof Activity &&
                                PACKAGE.equals(((Activity) receiver).getPackageName()) &&
                                activityFinishesLogged.incrementAndGet() <= 24) {
                            String action = "finish".equals(methodName) ? "FINISH"
                                : "finishAffinity".equals(methodName) ? "FINISH_AFFINITY"
                                : "finishAndRemoveTask".equals(methodName) ? "FINISH_REMOVE_TASK"
                                : "FINISH_AFTER_TRANSITION";
                            emit("ACTIVITY_FINISH", activityFamily((Activity) receiver), action);
                            emit("ACTIVITY_FINISH_CAUSE", finishCallerFamily(),
                                cloneInstallAge((Activity) receiver));
                        }
                    } catch (Throwable ignored) { }
                    return chain.proceed();
                });
            emit("ACTIVITY_FINISH_HOOK","ANDROID", "REGISTERED");
            return true;
        } catch (Throwable ignored) {
            emit("ACTIVITY_FINISH_HOOK","ANDROID", "NO_HOOK");
            return false;
        }
    }

    private boolean observeOwnActivityLaunch(String methodName, Class<?>[] args) {
        try {
            Method method = Activity.class.getDeclaredMethod(methodName,args);
            method.setAccessible(true);
            hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    boolean record = false;
                    try {
                        Object receiver = chain.getThisObject();
                        if (receiver instanceof Activity &&
                                PACKAGE.equals(((Activity) receiver).getPackageName()) &&
                                activityStartsLogged.incrementAndGet() <= 48) {
                            record = true;
                            Activity activity = (Activity) receiver;
                            Object raw = chain.getArg(0);
                            Intent intent = raw instanceof Intent ? (Intent) raw : null;
                            emit("ACTIVITY_START", intentActionCategory(intent),
                                intentDestinationCategory(intent));
                            // Minimal unconditional marker before any PackageManager
                            // call; exposes whether this exact new hook is running.
                            emit("NAV_V3_START", "CLONE_ACTIVITY", "SEEN");
                            emit("ACTIVITY_TARGET", ownActivityTargetShape(intent),
                                ownActivityFlagsCategory(intent));
                        }
                    } catch (Throwable ignored) { }
                    // The former observer only logged that a start was attempted.
                    // Preserve the result/exception, and distinguish a failed
                    // start from a resolved transition without modifying Intents.
                    try {
                        Object result = chain.proceed();
                        try {
                            if (record) emit("ACTIVITY_START_RESULT","ANDROID","RETURN");
                        } catch (Throwable ignored) { }
                        return result;
                    } catch (Throwable failure) {
                        try {
                            if (record) emit("ACTIVITY_START_RESULT","ANDROID",
                                ownActivityStartErrorCategory(failure));
                        } catch (Throwable ignored) { }
                        throw failure;
                    }
                });
            emit("ACTIVITY_START_HOOK","ANDROID","REGISTERED");
            return true;
        } catch (Throwable ignored) {
            emit("ACTIVITY_START_HOOK","ANDROID","NO_HOOK");
            return false;
        }
    }

    private static void capturePreviousProcessExits(Context context) {
        if (context == null) return;
        if (Build.VERSION.SDK_INT < 30) {
            emit("PREVIOUS_EXIT_INFO", "ANDROID", "API_UNAVAILABLE");
            return;
        }
        try {
            ActivityManager manager = (ActivityManager)
                context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) {
                emit("PREVIOUS_EXIT_INFO", "ANDROID", "SERVICE_UNAVAILABLE");
                return;
            }
            // Scan a bounded wider history for our EXACT own helper identity:
            // OTHER_CLONE is not proof of a restart-helper crash.
            List<ApplicationExitInfo> exits =
                manager.getHistoricalProcessExitReasons(PACKAGE, 0, 12);
            if (exits == null || exits.isEmpty()) {
                emit("PREVIOUS_EXIT_INFO", "ANDROID", "NONE");
                emit("OWN_HELPER_EXIT_IDENTITY", "HISTORY", "NOT_FOUND");
                return;
            }
            long requestWallMs = context.getSharedPreferences(
                "celikom_restart_trial_v1", Context.MODE_PRIVATE)
                .getLong("requested_at_wall_ms", 0L);
            boolean exactHelperSeen = false;
            int count = 0;
            for (ApplicationExitInfo info : exits) {
                if (info == null) continue;
                String process = info.getProcessName();
                boolean exactHelper = (PACKAGE + ":celikom_restart").equals(process);
                String family = PASSPORT_PROCESS.equals(process) ? "PASSPORT"
                    : PACKAGE.equals(process) ? "MAIN"
                    : exactHelper ? "OWN_RESTART_HELPER" : "OTHER_CLONE";
                String reason = exitReasonCategory(info.getReason());
                if (exactHelper && !exactHelperSeen) {
                    exactHelperSeen = true;
                    // Sanitized local PID and bounded time correlation, no stack,
                    // exception text, URLs, track IDs, or credentials.
                    emit("OWN_HELPER_EXIT_IDENTITY", "EXACT_HELPER",
                        "PID_" + info.getPid());
                    emit("OWN_HELPER_EXIT_REASON", "EXACT_HELPER", reason);
                    long delta = info.getTimestamp() - requestWallMs;
                    String join = requestWallMs <= 0L ? "NO_REQUEST_TIME"
                        : delta < -1000L ? "EXIT_BEFORE_REQUEST"
                        : delta <= 90000L ? "EXIT_WITHIN_90S_OF_REQUEST"
                        : "EXIT_AFTER_90S_OF_REQUEST";
                    emit("OWN_HELPER_EXIT_REQUEST_JOIN", "EXACT_HELPER", join);
                }
                if (count++ >= 4) continue;
                emit("PREVIOUS_PROCESS_EXIT", "ANDROID_EXIT_INFO", reason);
                emit("EXIT_PROCESS_FAMILY", family, reason);
                long age = System.currentTimeMillis() - info.getTimestamp();
                emit("EXIT_RECENCY", family,
                    age >= 0 && age <= 300000L ? "WITHIN_FIVE_MINUTES" : "OLDER");
            }
            if (!exactHelperSeen)
                emit("OWN_HELPER_EXIT_IDENTITY", "HISTORY", "NOT_FOUND_TOP_12");
        } catch (Throwable ignored) {
            emit("PREVIOUS_EXIT_INFO", "ANDROID", "UNAVAILABLE");
        }
    }

    private static String exitReasonCategory(int reason) {
        switch (reason) {
            case ApplicationExitInfo.REASON_EXIT_SELF: return "EXIT_SELF";
            case ApplicationExitInfo.REASON_SIGNALED: return "SIGNALED";
            case ApplicationExitInfo.REASON_LOW_MEMORY: return "LOW_MEMORY";
            case ApplicationExitInfo.REASON_CRASH: return "JAVA_CRASH";
            case ApplicationExitInfo.REASON_CRASH_NATIVE: return "NATIVE_CRASH";
            case ApplicationExitInfo.REASON_ANR: return "ANR";
            case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE: return "INIT_FAILURE";
            case ApplicationExitInfo.REASON_PERMISSION_CHANGE: return "PERMISSION_CHANGE";
            case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "RESOURCE_LIMIT";
            case ApplicationExitInfo.REASON_USER_REQUESTED: return "USER_REQUESTED";
            case ApplicationExitInfo.REASON_USER_STOPPED: return "USER_STOPPED";
            case ApplicationExitInfo.REASON_DEPENDENCY_DIED: return "DEPENDENCY_DIED";
            case ApplicationExitInfo.REASON_OTHER: return "OTHER";
            default: return "UNKNOWN";
        }
    }

    private static int diagnosticDp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Read metadata from the selected ACTIVE Yandex session; this remains MediaSession identity. */
    static NativeCurrentSong.Snapshot customerCurrentSong() {
        return CURRENT_CUSTOMER_SONG.snapshot();
    }

    /** Exact FileInfo publisher ID, separate from Snapshot.id and pinned to revision + owner epoch. */
    static String customerPublisherTrackIdForRevision(long metadataRevision,long ownerEpoch) {
        return CURRENT_CUSTOMER_SONG.publisherTrackIdForRevision(metadataRevision,ownerEpoch);
    }

    static boolean customerSongStillCurrent(NativeCurrentSong.Snapshot pinned,
            boolean requiresDuration) {
        return CURRENT_CUSTOMER_SONG.same(pinned,requiresDuration);
    }


    /**
     * A1-509 owner-only candidate journal. Values are read from existing
     * callbacks/objects and exported only in the user-requested diagnostic TXT.
     * This method never writes to NativeCurrentSong, a player, FileInfo request,
     * status resolver, button state or administrative payload.
     */
    private static String publicTrackIdDiagnosticCandidate(Object raw) {
        if(raw instanceof String || raw instanceof Number)
            return NativeYandexTrackLink.trackId(String.valueOf(raw));
        if(raw instanceof Uri)
            return NativeYandexTrackLink.trackId(raw.toString());
        return null;
    }

    private static String publicTrackIdDiagnosticRawHint(Object raw,String field) {
        if(raw==null)return "NONE";
        String value;
        if(raw instanceof Uri)value=raw.toString();
        else if(raw instanceof String || raw instanceof Number)value=String.valueOf(raw);
        else return "UNSUPPORTED";
        String lower=field==null?"":field.toLowerCase(java.util.Locale.ROOT);
        boolean uriLike=raw instanceof Uri || lower.contains("uri")
            || lower.contains("url") || lower.contains("link")
            || value.startsWith("https://") || value.startsWith("http://");
        if(uriLike) {
            try {
                Uri parsed=Uri.parse(value);
                if(parsed.getScheme()!=null && parsed.getHost()!=null) {
                    String path=parsed.getEncodedPath();
                    value=parsed.getScheme()+"://"+parsed.getHost()+(path==null?"":path);
                } else {
                    int query=value.indexOf('?');
                    if(query>=0)value=value.substring(0,query);
                    int fragment=value.indexOf('#');
                    if(fragment>=0)value=value.substring(0,fragment);
                }
            } catch(Throwable ignored) {
                int query=value.indexOf('?');
                if(query>=0)value=value.substring(0,query);
            }
        }
        if(value.length()>128)value=value.substring(0,128);
        return Uri.encode(value);
    }

    private static String publicTrackIdDiagnosticText(String value) {
        if(value==null || value.isEmpty())return "UNKNOWN";
        return Uri.encode(value.length()>96?value.substring(0,96):value);
    }

    private static void emitPublicTrackIdCandidate(String source,String field,Object raw,
            String scope,String title,String artist,String album,
            NativeCurrentSong.Snapshot snapshot) {
        String candidate=publicTrackIdDiagnosticCandidate(raw);
        String rawHint=publicTrackIdDiagnosticRawHint(raw,field);
        String kind=raw==null?"NULL":raw instanceof Uri?"URI":
            raw instanceof Number?"NUMBER":raw instanceof String?"STRING":"OTHER";
        long revision=snapshot==null?-1L:snapshot.revision;
        String snapshotId=snapshot==null?null:snapshot.id;
        String displayTitle=title!=null&&!title.isEmpty()?title:
            snapshot==null?null:snapshot.title;
        String displayArtist=artist!=null&&!artist.isEmpty()?artist:
            snapshot==null?null:snapshot.artist;
        String displayAlbum=album!=null&&!album.isEmpty()?album:
            snapshot==null?null:snapshot.album;
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        String titleToken=publicTrackIdDiagnosticText(displayTitle);
        String artistToken=publicTrackIdDiagnosticText(displayArtist);
        String albumToken=publicTrackIdDiagnosticText(displayAlbum);
        long observedAtMs=android.os.SystemClock.elapsedRealtime();
        boolean anonymousObservation=snapshot==null
            &&(displayTitle==null||displayTitle.isEmpty())
            &&(displayArtist==null||displayArtist.isEmpty());
        String key=safeDiagnosticToken(source)+"|"+safeDiagnosticToken(field)
            +"|"+(candidate==null?"NONE":candidate)+"|"+rawHint
            +"|"+kind+"|"+safeDiagnosticToken(scope)+"|"+revision+"|"
            +ownerEpoch+"|"+titleToken+"|"+artistToken+"|"+albumToken
            +"|obs="+(anonymousObservation?observedAtMs:0L);
        final int sequence;
        synchronized(PUBLIC_TRACK_ID_DIAGNOSTIC_LOCK) {
            if(PUBLIC_TRACK_ID_DIAGNOSTIC_KEYS.contains(key)
                    ||publicTrackIdDiagnosticEvents>=MAX_PUBLIC_TRACK_ID_DIAGNOSTIC_EVENTS)
                return;
            PUBLIC_TRACK_ID_DIAGNOSTIC_KEYS.add(key);
            publicTrackIdDiagnosticEvents++;
            sequence=publicTrackIdDiagnosticEvents;
        }
        String line="event=A1_PUBLIC_TRACK_ID_CANDIDATE"
            +";build="+PUBLIC_TRACK_ID_DIAGNOSTIC_BUILD
            +";seq="+sequence
            +";source="+safeDiagnosticToken(source)
            +";field="+safeDiagnosticToken(field)
            +";candidate="+(candidate==null?"NONE":candidate)
            +";public_shape="+(NativeYandexTrackLink.isPublicTrackId(candidate)?"YES":"NO")
            +";raw_kind="+kind
            +";raw_hint="+rawHint
            +";scope="+safeDiagnosticToken(scope)
            +";revision="+revision
            +";owner_epoch="+ownerEpoch
            +";observed_at_ms="+observedAtMs
            +";snapshot_id="+(snapshotId==null?"NONE":publicTrackIdDiagnosticText(snapshotId))
            +";title="+titleToken
            +";artist="+artistToken
            +";album="+albumToken;
        if(isA1512CriticalCandidateSource(source))archiveA1512CriticalEvent(line);
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
    }

    private static String currentPeriodObjectToken(Object value) {
        return value==null?"NONE":
            Integer.toHexString(System.identityHashCode(value)).toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * A1-512 owner-only correlation record. It is emitted only from the
     * existing strict current PeriodID + SLOT_B renderer read. The selected
     * renderer MediaItem must be the exact same object carried by A1-513's
     * resolution, which links it to the original parent/child, descriptor,
     * prepared DataSource and exact Track/Wrapper/Album/Source tuple.
     * Global MediaSession snapshot metadata is exported separately.
     */
    private static void emitCurrentPeriodSourceTrackIdJoin(Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,String mode1Relation,
            Object selectedMediaItem,Object selectedReadDataSource) {
        StageBAudioEvidence.A1513IdBMediaItemIdentity idbResolution=
            emitA1513IdBCurrentPeriodWitness(period,source,identity,selectedMediaItem);
        if(identity==null) {
            NativeCurrentSong.State missing=CURRENT_CUSTOMER_SONG.state();
            recordA1585Status("CURRENT_PERIOD_SOURCE","REJECTED",
                "SOURCE_IDENTITY_UNAVAILABLE",
                missing==null?-1L:missing.ownerEpoch,-1L,
                missing==null?-1L:missing.revision,source,true);
            return;
        }
        NativeCurrentSong.State statusState=CURRENT_CUSTOMER_SONG.state();
        long statusRevision=statusState==null?-1L:statusState.revision;
        long statusOwnerEpoch=statusState==null?-1L:statusState.ownerEpoch;
        Object[] statusOwner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(statusState!=null&&statusState.signedIn&&statusState.song!=null
                &&statusOwner!=null&&statusOwner.length>=8
                &&"MATCH".equals(statusOwner[0])
                &&statusOwner[1]==source&&statusOwner[2]==identity.wrapper
                &&statusOwner[3]==identity.track&&statusOwner[4]==identity.album
                &&statusOwner[5] instanceof Long
                &&((Long)statusOwner[5]).longValue()==identity.setterEpoch) {
            if(CURRENT_IDB_STATUS_READ.observeSourceGeneration(
                    statusOwnerEpoch,identity.setterEpoch,statusOwner,
                    statusState.song,statusRevision,identity.creatorKey))
                recordA1585Status("SOURCE_GENERATION_SEEN","OBSERVED",
                    "EXACT_RENDERER_READ",statusOwnerEpoch,identity.setterEpoch,
                    statusRevision,source,true);
        } else {
            recordA1585Status("SOURCE_GENERATION_SEEN","REJECTED",
                "OWNER_TUPLE_MISMATCH",statusOwnerEpoch,identity.setterEpoch,
                statusRevision,source,true);
        }
        if(selectedMediaItem==null)
            recordA1585Status("SELECTED_ITEM","MISSING",
                "SELECTED_MEDIAITEM_PENDING",statusOwnerEpoch,
                identity.setterEpoch,statusRevision,source,true);
        if(selectedMediaItem!=null) {
            String statusGate=rememberA1513StatusReadIdentity(statusState,
                period,source,identity,selectedMediaItem,idbResolution);
            recordA1585Status("A1513_STATUS_PROOF_GATE",
                "EXACT_PROOF_CAPTURED".equals(statusGate)?"ACCEPTED":"REJECTED",
                statusGate,statusOwnerEpoch,identity.setterEpoch,
                statusRevision,source,true);
            Object[] proofOwner=
                NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            A1512IdBJoin proofReadJoin=findA1562SignedReadJoin(
                proofOwner,identity,selectedReadDataSource);
            NativeCurrentSong.State proofState=CURRENT_CUSTOMER_SONG.state();
            NativeIdBCurrentSongIdentity.Proof submissionProof=
                captureCurrentIdBContributionProofAtRendererRead(
                    proofState,period,source,identity,selectedMediaItem,
                    idbResolution,proofOwner,proofReadJoin);
            if(submissionProof!=null&&rememberCurrentIdBSubmissionProof(submissionProof)) {
                emitA1513IdBDiagnostic("A1_571_IDB_SUBMISSION_PROOF_LATCHED",
                    "outcome=EXACT_A1512_A1513_PROOF"
                    +";idb_id="+publicTrackIdDiagnosticText(submissionProof.id)
                    +";period_token="+currentPeriodObjectToken(period)
                    +";source_token="+currentPeriodObjectToken(source)
                    +";track_token="+currentPeriodObjectToken(identity.track)
                    +";data_source_token="+currentPeriodObjectToken(
                        submissionProof.dataSource.get())
                    +";setter_epoch="+submissionProof.setterEpoch
                    +";owner_epoch="+submissionProof.ownerEpoch
                    +";media_item_latched=YES;media_item_revalidation=NOT_REQUIRED"
                    +";proof_ttl_ms="+A1_512_ISSUER_MAX_AGE_MS);
            }
        }
        String idbBindStatus=tryBindA1512LateIdBForCurrentSource(
            period,source,identity,selectedMediaItem,idbResolution);
        NativeSourceBatchTrace setterTrace=NATIVE_EARLY_ADMISSION.sourceBatchTrace();
        NativeSourceBatchTrace.SourceSetterIdentity setterProof=
            setterTrace==null || identity.wrapper==null || identity.track==null
                || identity.album==null?null:
            setterTrace.inspectSuccessfulSetterForSourceReadOnly(
                identity.wrapper,identity.track,identity.album,source);
        String setterIdOrigin=setterProof==null?"UNKNOWN":setterProof.idOrigin;
        NativeCurrentSong.Snapshot snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        NativeOwnerControlPlane owner=nativeOwnerControl;
        long ownerEpoch=owner==null?0L:owner.ownerEpoch();
        long revision=snapshot==null?-1L:snapshot.revision;
        String snapshotId=snapshot==null?null:snapshot.id;
        String periodToken=currentPeriodObjectToken(period);
        String sourceToken=currentPeriodObjectToken(source);
        String trackToken=currentPeriodObjectToken(identity.track);
        String wrapperToken=currentPeriodObjectToken(identity.wrapper);
        String albumToken=currentPeriodObjectToken(identity.album);
        String snapshotTitleToken=publicTrackIdDiagnosticText(snapshot==null?null:snapshot.title);
        String snapshotArtistToken=publicTrackIdDiagnosticText(snapshot==null?null:snapshot.artist);
        String snapshotAlbumToken=publicTrackIdDiagnosticText(snapshot==null?null:snapshot.album);
        String mediaItemStatus=selectedMediaItem==null
            ?"MEDIAITEM_WITNESS_UNAVAILABLE":"MEDIAITEM_IDB_RESOLUTION_NOT_EXACT";
        String metadataStatus="NOT_AVAILABLE";
        String mediaItemToken="NONE";
        String trackTitleToken="UNKNOWN",trackArtistToken="UNKNOWN",trackAlbumToken="UNKNOWN";
        boolean mediaItemExact=false,mediaItemMismatch=false,metadataUnavailable=false;
        Object exactMediaItem=null;
        try {
            if(StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
                    idbResolution,period,source,identity,selectedMediaItem)) {
                mediaItemExact=true;
                exactMediaItem=selectedMediaItem;
                mediaItemStatus="EXACT_SELECTED_MEDIAITEM_IDB_RESOLUTION";
                mediaItemToken=currentPeriodObjectToken(selectedMediaItem);
                Object metadata=publicTrackIdDiagnosticField(selectedMediaItem,"mediaMetadata");
                if(metadata!=null) {
                    String trackTitle=publicTrackIdDiagnosticLabel(metadata,"title");
                    if(trackTitle==null || trackTitle.isEmpty())
                        trackTitle=publicTrackIdDiagnosticLabel(metadata,"displayTitle");
                    String trackArtist=publicTrackIdDiagnosticLabel(metadata,"artist");
                    if(trackArtist==null || trackArtist.isEmpty())
                        trackArtist=publicTrackIdDiagnosticLabel(metadata,"displaySubtitle");
                    String trackAlbum=publicTrackIdDiagnosticLabel(metadata,"albumTitle");
                    if(trackAlbum==null || trackAlbum.isEmpty())
                        trackAlbum=publicTrackIdDiagnosticLabel(metadata,"album");
                    trackTitleToken=publicTrackIdDiagnosticText(trackTitle);
                    trackArtistToken=publicTrackIdDiagnosticText(trackArtist);
                    trackAlbumToken=publicTrackIdDiagnosticText(trackAlbum);
                    metadataStatus="EXACT_TRACK_MEDIAITEM_METADATA";
                } else {
                    metadataStatus="EXACT_MEDIAITEM_METADATA_UNAVAILABLE";
                    metadataUnavailable=true;
                }
            } else if(selectedMediaItem!=null) {
                mediaItemMismatch=true;
            }
        } catch(Throwable ignored) {
            mediaItemStatus="MEDIAITEM_WITNESS_READ_FAILED";
            mediaItemMismatch=true;
        }
        long observedAtMs=android.os.SystemClock.elapsedRealtime();
        A1512IdBJoin idbJoin=findA1512IdBJoin(period,source,identity,exactMediaItem,
            idbResolution==null?null:idbResolution.issuerId);
        // Keep the existing FileInfo route intact; join independently confirmed
        // first-read evidence only after a fresh owner SLOT_B/PeriodID check.
        A1512IdBJoin a1562Join=idbJoin!=null?null:findA1562SignedReadJoin(
            NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead(),
            identity,selectedReadDataSource);
        boolean idbConfirmed=idbJoin!=null||a1562Join!=null;
        if(a1562Join!=null)
            idbBindStatus="IDB_ALREADY_CONFIRMED_SIGNED_CURRENT_SOURCE_READ";
        String idbId=idbJoin!=null?idbJoin.idbId:
            a1562Join!=null?a1562Join.idbId:null;
        String candidate=idbConfirmed?idbId:
            "EXACT_CURRENT_PERIOD_CREATOR_ID".equals(identity.status)
                ?identity.candidateId:null;
        String key=periodToken+"|"+sourceToken+"|"+trackToken+"|"+wrapperToken
            +"|"+albumToken+"|"+identity.status+"|"+(candidate==null?"NONE":candidate)
            +"|"+identity.creatorKey+"|"+identity.setterId+"|"+identity.setterEpoch
            +"|"+revision+"|"+ownerEpoch+"|"+mediaItemToken+"|"+mediaItemStatus
            +"|"+metadataStatus+"|"+trackTitleToken+"|"+trackArtistToken+"|"+trackAlbumToken
            +"|"+idbBindStatus+"|"+setterIdOrigin;
        final int sequence;
        final long probeCall;
        synchronized(CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_LOCK) {
            probeCall=++currentPeriodSourceIdProbeCalls;
            if(mediaItemExact)currentPeriodSourceIdMediaItemExact++;
            else if(mediaItemMismatch)currentPeriodSourceIdMediaItemMismatch++;
            else currentPeriodSourceIdMediaItemUnavailable++;
            if(metadataUnavailable)currentPeriodSourceIdMetadataUnavailable++;
            if(CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_KEYS.contains(key)) {
                currentPeriodSourceIdDuplicateSuppressions++;
                return;
            }
            if(currentPeriodSourceIdDiagnosticEvents
                    >=MAX_CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_EVENTS) {
                currentPeriodSourceIdCapSuppressions++;
                return;
            }
            CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_KEYS.add(key);
            sequence=++currentPeriodSourceIdDiagnosticEvents;
        }
        String line="event=A1_CURRENT_PERIOD_TRACK_ID_JOIN"
            +";build="+A1_512_IDB_BUILD
            +";seq="+sequence
            +";probe_call="+probeCall
            +";outcome="+safeDiagnosticToken(identity.status)
            +";candidate="+(candidate==null?"NONE":candidate)
            +";public_shape="+(NativeYandexTrackLink.isPublicTrackId(candidate)?"YES":"NO")
            +";creator_key="+(identity.creatorKey==null?"NONE":identity.creatorKey)
            +";setter_id="+(identity.setterId==null?"NONE":identity.setterId)
            +";period_gate=EXACT_CURRENT_PERIOD_ID_SLOT_B"
            +";period_token="+periodToken
            +";source_token="+sourceToken
            +";track_token="+trackToken
            +";wrapper_token="+wrapperToken
            +";album_token="+albumToken
            +";media_item_token="+mediaItemToken
            +";media_item_status="+safeDiagnosticToken(mediaItemStatus)
            +";metadata_status="+safeDiagnosticToken(metadataStatus)
            +";track_title="+trackTitleToken
            +";track_artist="+trackArtistToken
            +";track_album="+trackAlbumToken
            +";creator_scope="+identity.creatorScope
            +";setter_epoch="+identity.setterEpoch
            +";setter_album_kind="+safeDiagnosticToken(identity.setterAlbumKind)
            +";id_origin="+safeDiagnosticToken(identity.idOrigin)
            +";setter_id_origin="+safeDiagnosticToken(setterIdOrigin)
            +";setter_frame_status="+safeDiagnosticToken(
                setterProof==null?"UNKNOWN":setterProof.status)
            +";idb_confirmed="+(idbConfirmed?"YES":"NO")
            +";idb_id="+(idbId==null?"NONE":idbId)
            +";idb_issuer_id="+(idbJoin==null || idbJoin.fileInfoId==null
                ?"NONE":idbJoin.fileInfoId)
            +";idb_fileinfo_status="+(idbJoin==null
                ?"NOT_CONFIRMED":safeDiagnosticToken(idbJoin.fileInfoStatus))
            +";idb_fileinfo_id="+(idbJoin==null
                ?"NONE":publicTrackIdDiagnosticText(idbJoin.fileInfoId))
            +";idb_proof="+(idbConfirmed
                ?"EXACT_CURRENT_PERIOD_SOURCE_TRACK_CREATOR_KEY_AND_MEDIAITEM_LINK"
                :"NONE")
            +";idb_status="+safeDiagnosticToken(idbBindStatus)
            +";mode1_relation="+safeDiagnosticToken(mode1Relation)
            +";revision="+revision
            +";snapshot_revision="+revision
            +";owner_epoch="+ownerEpoch
            +";observed_at_ms="+observedAtMs
            +";snapshot_id="+(snapshotId==null?"NONE":publicTrackIdDiagnosticText(snapshotId))
            +";snapshot_title="+snapshotTitleToken
            +";snapshot_artist="+snapshotArtistToken
            +";snapshot_album="+snapshotAlbumToken;
        archiveA1512CriticalEvent(line);
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
    }

    private static final Object A1_513_IDB_COVERAGE_LOCK = new Object();
    private static long a1_513IdbJoinAttempts;
    private static long a1_513IdbExactChains;
    private static long a1_513IdbJoinSuccesses;

    private static String a1513DiagnosticThreadToken() {
        try {
            if(Looper.getMainLooper()!=null
                    &&Thread.currentThread()==Looper.getMainLooper().getThread())
                return "MAIN";
        } catch(Throwable ignored) { }
        return "OTHER";
    }

    /**
     * A1-561 diagnostic at the existing FIRST POSITIVE Exo DataSource read.
     * Read-only bridge to the manual Start/Stop owner current-Source predicate,
     * without using MediaSession or a prefetched setter as identity proof.
     * Never binds ID-B, invokes player controls, or changes the audio route.
     */
    private static void emitA1561FirstPositiveSourceJoin(
            Object justReadDataSource,String readEvidence) {
        if(justReadDataSource==null || readEvidence==null)return;
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        String selected=owner==null||owner.length<8 || !(owner[0] instanceof String)
            ?"OWNER_SNAPSHOT_UNAVAILABLE":(String)owner[0];
        Object source=owner==null||owner.length<8?null:owner[1];
        Object wrapper=owner==null||owner.length<8?null:owner[2];
        Object track=owner==null||owner.length<8?null:owner[3];
        Object album=owner==null||owner.length<8?null:owner[4];
        Object epoch=owner==null||owner.length<8?null:owner[5];
        String setterId=owner!=null&&owner.length>=8&&owner[6] instanceof String
            ?(String)owner[6]:null;
        Object linkedDataSource=source!=null&&wrapper!=null
            ?STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(wrapper,source):null;
        StageBAudioEvidence.CurrentPeriodSourceTrackId creator=source==null
            ?null:STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
        String creatorId=creator==null?null:creator.creatorKey;
        boolean linked=linkedDataSource!=null&&linkedDataSource==justReadDataSource;
        boolean conflicting=linkedDataSource!=null&&linkedDataSource!=justReadDataSource;
        boolean selectedExact="MATCH".equals(selected);
        boolean candidateExact=creator!=null
            &&creatorId!=null&&creatorId.matches("[1-9][0-9]{0,23}")
            &&setterId!=null&&creatorId.equals(setterId);
        String outcome=!selectedExact?"OWNER_"+safeDiagnosticToken(selected)
            :conflicting?"DIFFERENT_DATASOURCE"
            :!linked?"DATASOURCE_LINEAGE_NOT_PROVEN"
            :candidateExact?"SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID"
            :"SAME_LIVE_SOURCE_READ_ID_PENDING";
        NativeCurrentSong.Snapshot media=CURRENT_CUSTOMER_SONG.snapshot();
        if(epoch instanceof Long&&((Long)epoch).longValue()==1L) {
            NativeCurrentSong.State atRead=CURRENT_CUSTOMER_SONG.state();
            recordA1585Status("A1587_FIRST_POSITIVE_READ","OBSERVED",
                "OWNER_"+safeDiagnosticToken(selected)+"_DATASOURCE_"
                    +(linked?"SAME":conflicting?"OTHER":"UNAVAILABLE"),
                atRead==null?-1L:atRead.ownerEpoch,1L,
                atRead==null?-1L:atRead.revision,source,true);
            recordA1585Status("A1587_FIRST_SESSION_GATE",
                atRead!=null&&atRead.signedIn&&atRead.song!=null
                    &&atRead.song.revision==atRead.revision?"READY":"PENDING",
                atRead==null?"NO_STATE":!atRead.signedIn?"NOT_SIGNED":
                    atRead.song==null?"NO_SESSION_SONG":
                    atRead.song.revision!=atRead.revision?"REVISION_MISMATCH":"READY",
                atRead==null?-1L:atRead.ownerEpoch,1L,
                atRead==null?-1L:atRead.revision,source,true);
        }
        emitA1513IdBDiagnostic("A1_561_FIRST_POSITIVE_READ_OWNER_JOIN",
            "outcome="+outcome
            +";owner_selection="+safeDiagnosticToken(selected)
            +";data_source_relation="+(linked?"SAME":conflicting?"OTHER":"UNAVAILABLE")
            +";creator_status="+safeDiagnosticToken(creator==null?"NO_SOURCE":creator.status)
            +";creator_key="+publicTrackIdDiagnosticText(creatorId)
            +";setter_id="+publicTrackIdDiagnosticText(setterId)
            +";setter_epoch="+(epoch instanceof Long?((Long)epoch).longValue():-1L)
            +";source_token="+currentPeriodObjectToken(source)
            +";track_token="+currentPeriodObjectToken(track)
            +";album_token="+currentPeriodObjectToken(album)
            +";read_ds_token="+currentPeriodObjectToken(justReadDataSource)
            +";linked_ds_token="+currentPeriodObjectToken(linkedDataSource)
            +";holder_token="+currentPeriodObjectToken(owner==null||owner.length<8?null:owner[7])
            +";media_session_id="+publicTrackIdDiagnosticText(media==null?null:media.id)
            +";metadata_revision="+(media==null?-1L:media.revision)
            +";source_read="+safeDiagnosticToken(readEvidence));

        // A1-586: first real positive DataSource.read may PRECEDE the selected
        // renderer read; record its Source generation without granting any
        // ID-B proof. This also fences B from consuming A's MediaSession.
        if(selectedExact&&linked&&epoch instanceof Long&&owner[7]!=null) {
            NativeCurrentSong.State observed=CURRENT_CUSTOMER_SONG.state();
            NativeOwnerControlPlane control=nativeOwnerControl;
            if(observed!=null&&observed.signedIn&&observed.song!=null
                    &&observed.song.revision==observed.revision
                    &&control!=null&&control.hasSession()
                    &&observed.ownerEpoch==control.ownerEpoch()
                    &&CURRENT_IDB_STATUS_READ.observeSourceGeneration(
                        observed.ownerEpoch,((Long)epoch).longValue(),
                        owner,observed.song,observed.revision,creatorId)) {
                recordA1585Status("A1586_FIRST_POSITIVE_SOURCE",
                    "OBSERVED","LIVE_OWNER_SAME_DATASOURCE",
                    observed.ownerEpoch,((Long)epoch).longValue(),
                    observed.revision,source,true);
                final Object selectedSource=source,selectedHolder=owner[7];
                final long observedEpoch=((Long)epoch).longValue();
                final long observedOwnerEpoch=observed.ownerEpoch;
                // Status-only read via the original live Timeline/Period gate.
                // No busy loop and never blocks the positive audio read.
                A1562_PENDING_READ_HANDLER.post(()->{
                    Object[] selectedCandidate=selectedA1586OriginalStatusCandidate(
                        selectedSource,observedEpoch);
                    Object[] live=NATIVE_RENDERER_EVIDENCE
                        .inspectA1561OwnerCurrentSourceAtRead();
                    if(live==null||live.length<8
                            ||!"MATCH".equals(live[0])
                            ||live[1]!=selectedSource||live[7]!=selectedHolder)
                        selectedCandidate=null;
                    recordA1585Status("A1586_EARLY_SELECTED_WITNESS",
                        selectedCandidate!=null?"EXACT":"UNAVAILABLE",
                        selectedCandidate!=null?"ORIGINAL_TIMELINE_SOURCE_MATCH":
                            "NO_EXACT_SELECTED_ITEM_YET",
                        observedOwnerEpoch,observedEpoch,
                        observed.revision,selectedSource,true);
                });
            }
        }
        // A1-562: create an independent, fail-closed read proof. Never use
        // the A1-561 diagnostic token or a neighbour's FileInfo API argument.
        if(selectedExact&&linked&&epoch instanceof Long&&owner[7]!=null) {
            StageBAudioEvidence.A1562SourceReadProof signed=
                STAGE_B_AUDIO.inspectA1562SignedCurrentSourceRead(
                    source,wrapper,track,album,justReadDataSource,
                    ((Long)epoch).longValue(),setterId);
            Object[] after=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
            String resolution=A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
                owner,after,signed,justReadDataSource);
            boolean exact="EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(resolution);
            emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_A1513_PROOF",
                "outcome="+safeDiagnosticToken(resolution)
                +";idb_complete="+(exact?"YES":"NO")
                +";stage_status="+safeDiagnosticToken(signed==null?"NO_STAGE":signed.status)
                +";signed_track_status="+safeDiagnosticToken(signed==null?"UNKNOWN":signed.signedStatus)
                +";idb_id="+(exact?publicTrackIdDiagnosticText(signed.id):"NONE")
                +";source_token="+currentPeriodObjectToken(source)
                +";read_ds_token="+currentPeriodObjectToken(justReadDataSource)
                +";holder_token="+currentPeriodObjectToken(owner[7])
                +";setter_epoch="+((Long)epoch).longValue()
                +";proof_source=SIGNED_ORIGINAL_TRACK_AND_LIVE_OWNER_DATASOURCE");
            if(exact) {
                String joined=recordA1562SignedReadJoin(
                    owner,after,signed,creator,justReadDataSource,"FIRST_POSITIVE_READ");
                boolean accepted="IDB_CONFIRMED_SIGNED_CURRENT_SOURCE_READ".equals(joined)
                    ||"IDB_ALREADY_CONFIRMED_SIGNED_CURRENT_SOURCE_READ".equals(joined);
                if(!accepted)
                    emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_A1512_REJECT",
                        "reason="+safeDiagnosticToken(joined)
                        +";source_token="+currentPeriodObjectToken(source));
                // A1-587: an immediately exact FIRST signed read may precede
                // the very first selected-child callback. Never promote
                // signed audio proof itself into read-only status proof.
                if(accepted&&((Long)epoch).longValue()==1L) {
                    String firstStatusOutcome=completeA1586LateExactStatusProof(
                        signed,source,owner[7],justReadDataSource,1L);
                    NativeCurrentSong.State statusAtRead=CURRENT_CUSTOMER_SONG.state();
                    recordA1585Status("A1587_FIRST_EXACT_READ_TO_STATUS",
                        "EXACT_PROOF_CAPTURED".equals(firstStatusOutcome)?"ACCEPTED":"REJECTED",
                        firstStatusOutcome,statusAtRead==null?-1L:statusAtRead.ownerEpoch,
                        1L,statusAtRead==null?-1L:statusAtRead.revision,source,true);
                }
            }
            boolean pendingEligible=signed!=null
                &&("SOURCE_CREATOR_OR_SETTER_UNPROVEN".equals(signed.status)
                    ||"INDEPENDENT_SIGNED_ORIGINAL_TRACK_ID_NOT_CONFIRMED".equals(signed.status));
            if(!exact&&pendingEligible
                    &&selectedExact&&linked&&epoch instanceof Long&&owner[7]!=null) {
                long pendingAt=android.os.SystemClock.elapsedRealtime();
                A1513IdBReadOnlyWitness.PendingSourceRead pending=
                    STAGE_B_AUDIO.recordA1562PendingSourceRead(
                        source,wrapper,track,album,justReadDataSource,owner[7],
                        ((Long)epoch).longValue(),setterId,readEvidence,pendingAt);
                String pendingStatus=pending==null?"REJECTED"
                    :(pending.observedAtMs==pendingAt?"STORED":"ALREADY_STORED");
                emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_PENDING",
                    "status="+pendingStatus
                    +";reason=SIGNED_ORIGINAL_TRACK_ID_NOT_CONFIRMED_AT_FIRST_POSITIVE_READ"
                    +";creator_status="+safeDiagnosticToken(
                        creator==null?"NO_SOURCE":creator.status)
                    +";source_token="+currentPeriodObjectToken(source)
                    +";read_ds_token="+currentPeriodObjectToken(justReadDataSource)
                    +";holder_token="+currentPeriodObjectToken(owner[7])
                    +";setter_epoch="+((Long)epoch).longValue()
                    +";first_read_at_ms="+pendingAt
                    +";first_read_evidence="+safeDiagnosticToken(readEvidence));
                if(((Long)epoch).longValue()==1L)
                    recordA1585Status("A1587_FIRST_PENDING_READ",
                        pending!=null?"STORED":"REJECTED",
                        "ORIGINAL_SIGNED_TRACK_NOT_READY",
                        CURRENT_CUSTOMER_SONG.state()==null?-1L:
                            CURRENT_CUSTOMER_SONG.state().ownerEpoch,1L,
                        CURRENT_CUSTOMER_SONG.state()==null?-1L:
                            CURRENT_CUSTOMER_SONG.state().revision,source,true);
                if(pending!=null)A1562_PENDING_READ_WAKEUP.start();
                emitA1562PendingReadLedgerDiagnostics();
            }
        }
    }

    /**
     * A1-562 late retry: the current renderer callback is only a wake-up.
     * The pending tuple is the original positive DataSource.read; no MediaItem,
     * FileInfo candidate, MediaSession title or neighbouring track is authority.
     */
    private static void emitA1562PendingReadLedgerDiagnostics() {
        String[] events=STAGE_B_AUDIO.drainA1562PendingSourceReadDiagnostics();
        for(String event:events)
            emitA1513IdBDiagnostic("A1_562_IDB_PENDING_LEDGER",event);
    }


    /**
     * A1-586: completion of a previously PENDING A1-562 exact current signed
     * read may occur after the only selected renderer callback for source s1.
     * Revalidate the ORIGINAL A1-513 selected MediaItem/Period/child graph
     * before capturing a status-only proof. The A1-562 proof alone never
     * authorizes GET or POST, and no title/MediaSession numeric ID is used.
     */
    private static String completeA1586LateExactStatusProof(
            StageBAudioEvidence.A1562SourceReadProof signed,
            Object source,Object holder,Object dataSource,long setterEpoch) {
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        long revision=state==null?-1L:state.revision;
        long ownerEpoch=state==null?-1L:state.ownerEpoch;
        String reason=null;
        if(signed==null||source==null||holder==null||dataSource==null
                ||signed.source!=source||signed.dataSource!=dataSource
                ||signed.epoch!=setterEpoch
                ||!NativeYandexTrackLink.isPublicTrackId(signed.id))
            reason="SIGNED_READ_INCOMPLETE";
        if(reason==null&&(state==null||!state.signedIn||state.song==null
                ||revision<0L||state.song.revision!=revision))
            reason="SESSION_NOT_READY";
        Object[] owner=reason==null
            ?NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead():null;
        if(reason==null&&(owner==null||owner.length<8
                ||!"MATCH".equals(owner[0])||owner[1]!=source
                ||owner[7]!=holder||!(owner[5] instanceof Long)
                ||((Long)owner[5]).longValue()!=setterEpoch))
            reason="CURRENT_OWNER_CHANGED";
        Object[] selected=null;
        if(reason==null) {
            selected=selectedA1586OriginalStatusCandidate(source,setterEpoch);
            if(selected==null||selected.length<3||selected[1]!=source
                    ||selected[0]==null||selected[2]==null)
                reason="CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN";
        }
        StageBAudioEvidence.CurrentPeriodSourceTrackId identity=null;
        if(reason==null) {
            identity=STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
            if(identity==null||identity.source!=source
                    ||identity.setterEpoch!=setterEpoch
                    ||identity.wrapper!=owner[2]||identity.track!=owner[3]
                    ||identity.album!=owner[4]
                    ||!signed.id.equals(identity.creatorKey)
                    ||(identity.setterId!=null&&!signed.id.equals(identity.setterId))
                    ||(identity.candidateId!=null&&!signed.id.equals(identity.candidateId)))
                reason="EXACT_SOURCE_IDENTITY_MISMATCH";
        }
        if(reason==null) {
            Object[] prepared=STAGE_B_AUDIO.recordA1513IdBSelectedCurrentPeriodRead(
                selected[0],source,identity);
            if(prepared==null||prepared.length<2||prepared[1]!=dataSource
                    ||!("PREPARED_PERIOD_STORED".equals(prepared[0])
                        ||"PREPARED_PERIOD_DUPLICATE_EXACT".equals(prepared[0])))
                reason="PREPARED_SELECTED_DATASOURCE_NOT_EXACT";
        }
        if(reason==null) {
            StageBAudioEvidence.A1513IdBMediaItemIdentity resolution=
                STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(
                    selected[0],source,selected[2],identity);
            if(resolution==null||
                    !StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
                        resolution,selected[0],source,identity,selected[2]))
                reason=resolution==null?"A1513_RESOLUTION_UNAVAILABLE":
                    "A1513_"+safeDiagnosticToken(resolution.status);
            else {
                String outcome=rememberA1513StatusReadIdentity(
                    state,selected[0],source,identity,selected[2],resolution);
                reason=outcome;
            }
        }
        recordA1585Status("A1586_LATE_SIGNED_TO_STATUS",
            "EXACT_PROOF_CAPTURED".equals(reason)?"ACCEPTED":"REJECTED",
            reason==null?"UNKNOWN":reason,ownerEpoch,setterEpoch,
            revision,source,true);
        // Retry only once a genuinely new current graph/Session event occurs.
        if(setterEpoch==1L&&reason!=null)
            stageA1587FirstLateStatus(source,holder,dataSource,setterEpoch,
                ownerEpoch,revision,reason);
        return reason==null?"UNKNOWN":reason;
    }

    private static void recheckA1562PendingSourceRead(
            A1513IdBReadOnlyWitness.PendingSourceRead pending,long now,String wakeSource) {
        if(pending==null||!STAGE_B_AUDIO.isA1562PendingSourceReadRetained(pending))return;
        if(!pending.referencesAvailable()) {
            STAGE_B_AUDIO.expireA1562PendingSourceRead(pending,"WEAK_REFERENCE_LOST",now);
            emitA1562PendingReadLedgerDiagnostics();
            return;
        }
        Object source=pending.source.get(),wrapper=pending.wrapper.get();
        Object track=pending.track.get(),album=pending.album.get();
        Object dataSource=pending.dataSource.get();
        Object[] before=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        Object linkedDataSource=STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
            wrapper,source);
        String ownerStatus=STAGE_B_AUDIO.pendingA1562SourceReadOwnerStatus(
            pending,before,linkedDataSource,now);
        if(!"PENDING_EXACT".equals(ownerStatus)) {
            if("PENDING_TTL_EXPIRED".equals(ownerStatus)
                    ||"PENDING_WEAK_REFERENCE_LOST".equals(ownerStatus)
                    ||"PENDING_CLOCK_REVERSED".equals(ownerStatus))
                STAGE_B_AUDIO.expireA1562PendingSourceRead(
                    pending,ownerStatus.substring("PENDING_".length()),now);
            else
                STAGE_B_AUDIO.rejectA1562PendingSourceRead(pending,ownerStatus,now);
            emitA1513IdBDiagnostic("A1_562_IDB_PENDING_WAKEUP",
                "outcome=REJECTED;reason="+safeDiagnosticToken(ownerStatus)
                +";wake_source="+safeDiagnosticToken(wakeSource)
                +";source_token="+currentPeriodObjectToken(source)
                +";read_ds_token="+currentPeriodObjectToken(dataSource)
                +";holder_token="+currentPeriodObjectToken(pending.holder.get())
                +";setter_epoch="+pending.setterEpoch
                +";first_read_at_ms="+pending.observedAtMs
                +";age_ms="+(now-pending.observedAtMs));
            emitA1562PendingReadLedgerDiagnostics();
            return;
        }
        String ownerSetterId=before[6] instanceof String?(String)before[6]:null;
        StageBAudioEvidence.A1562SourceReadProof signed=
            STAGE_B_AUDIO.inspectA1562SignedPendingSourceRead(
                source,wrapper,track,album,dataSource,pending.setterEpoch,ownerSetterId);
        if(signed==null||!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(signed.status)) {
            String reason=signed==null?"NO_SIGNED_TRACK_READ":signed.status;
            if(STAGE_B_AUDIO.isA1562PendingProofWaitStatus(reason)) {
                if(pending.shouldEmitDiagnostic(reason,now))
                    emitA1513IdBDiagnostic("A1_562_IDB_PENDING_WAKEUP",
                        "outcome=WAITING;reason="+safeDiagnosticToken(reason)
                        +";signed_track_status="+safeDiagnosticToken(
                            signed==null?"UNKNOWN":signed.signedStatus)
                        +";wake_source="+safeDiagnosticToken(wakeSource)
                        +";source_token="+currentPeriodObjectToken(source)
                        +";read_ds_token="+currentPeriodObjectToken(dataSource)
                        +";holder_token="+currentPeriodObjectToken(pending.holder.get())
                        +";setter_epoch="+pending.setterEpoch
                        +";first_read_at_ms="+pending.observedAtMs
                        +";age_ms="+(now-pending.observedAtMs));
                return;
            }
            STAGE_B_AUDIO.rejectA1562PendingSourceRead(pending,reason,now);
            emitA1513IdBDiagnostic("A1_562_IDB_PENDING_WAKEUP",
                "outcome=REJECTED;reason="+safeDiagnosticToken(reason)
                +";wake_source="+safeDiagnosticToken(wakeSource)
                +";source_token="+currentPeriodObjectToken(source)
                +";read_ds_token="+currentPeriodObjectToken(dataSource)
                +";holder_token="+currentPeriodObjectToken(pending.holder.get())
                +";setter_epoch="+pending.setterEpoch
                +";first_read_at_ms="+pending.observedAtMs
                +";age_ms="+(now-pending.observedAtMs));
            emitA1562PendingReadLedgerDiagnostics();
            return;
        }
        Object[] after=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        long proofAt=android.os.SystemClock.elapsedRealtime();
        String resolution=STAGE_B_AUDIO.resolveA1562PendingSourceRead(
            pending,before,after,signed,dataSource,proofAt);
        boolean exact="EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(resolution);
        String proofPhase="SCHEDULED_PENDING_SOURCE_RECHECK";
        if("CURRENT_RENDERER_CALLBACK".equals(wakeSource))
            proofPhase="CURRENT_RENDERER_CALLBACK_PENDING_RECHECK";
        emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_LATE_PROOF",
            "outcome="+safeDiagnosticToken(resolution)
            +";idb_complete="+(exact?"YES":"NO")
            +";stage_status="+safeDiagnosticToken(signed.status)
            +";signed_track_status="+safeDiagnosticToken(signed.signedStatus)
            +";idb_id="+(exact?publicTrackIdDiagnosticText(signed.id):"NONE")
            +";source_token="+currentPeriodObjectToken(source)
            +";read_ds_token="+currentPeriodObjectToken(dataSource)
            +";holder_token="+currentPeriodObjectToken(before==null||before.length<8
                ?null:before[7])
            +";setter_epoch="+pending.setterEpoch
            +";first_read_at_ms="+pending.observedAtMs
            +";first_read_evidence="+safeDiagnosticToken(pending.readEvidence)
            +";proof_phase="+proofPhase
            +";wake_source="+safeDiagnosticToken(wakeSource)
            +";proof_source=SIGNED_ORIGINAL_TRACK_AND_LIVE_OWNER_DATASOURCE");
        if(exact) {
            String joined=recordA1562PendingSignedReadJoin(
                before,after,signed,pending,dataSource,proofPhase,wakeSource);
            if("IDB_CONFIRMED_SIGNED_CURRENT_SOURCE_READ".equals(joined)
                    ||"IDB_ALREADY_CONFIRMED_SIGNED_CURRENT_SOURCE_READ".equals(joined)) {
                STAGE_B_AUDIO.consumeA1562PendingSourceRead(pending);
                // Only a fully accepted A1-562 original signed read may
                // trigger another independent A1-513 status-only proof.
                String statusOutcome=completeA1586LateExactStatusProof(
                    signed,source,before[7],dataSource,pending.setterEpoch);
                if(pending.setterEpoch==1L)
                    recordA1585Status("A1587_FIRST_LATE_PROOF_TO_STATUS",
                        "EXACT_PROOF_CAPTURED".equals(statusOutcome)?"ACCEPTED":"REJECTED",
                        statusOutcome,CURRENT_CUSTOMER_SONG.state()==null?-1L:
                            CURRENT_CUSTOMER_SONG.state().ownerEpoch,1L,
                        CURRENT_CUSTOMER_SONG.state()==null?-1L:
                            CURRENT_CUSTOMER_SONG.state().revision,source,true);
            } else {
                STAGE_B_AUDIO.rejectA1562PendingSourceRead(pending,joined,
                    android.os.SystemClock.elapsedRealtime());
                emitA1513IdBDiagnostic("A1_562_IDB_CURRENT_READ_A1512_REJECT",
                    "reason="+safeDiagnosticToken(joined)
                    +";proof_phase="+proofPhase
                    +";wake_source="+safeDiagnosticToken(wakeSource)
                    +";source_token="+currentPeriodObjectToken(source));
            }
        } else {
            STAGE_B_AUDIO.rejectA1562PendingSourceRead(pending,resolution,
                android.os.SystemClock.elapsedRealtime());
        }
        emitA1562PendingReadLedgerDiagnostics();
    }

    /**
     * A1-562 renderer callback remains an optional wake-up only. The exact
     * pending tuple and its original positive DataSource read remain authority.
     */
    private static void retryA1562PendingReadForCurrentRendererSource(
            Object period,Object source,
            StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object selectedReadDataSource) {
        if(period==null||source==null||identity==null||selectedReadDataSource==null
                ||identity.source!=source||identity.track==null||identity.wrapper==null
                ||identity.album==null)return;
        Object[] owner=NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead();
        if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[1]!=source||owner[2]!=identity.wrapper
                ||owner[3]!=identity.track||owner[4]!=identity.album
                ||!(owner[5] instanceof Long)||owner[7]==null)return;
        String ownerSetterId=owner[6] instanceof String?(String)owner[6]:null;
        long now=android.os.SystemClock.elapsedRealtime();
        A1513IdBReadOnlyWitness.PendingSourceRead pending=
            STAGE_B_AUDIO.findA1562PendingSourceRead(source,identity.wrapper,
                identity.track,identity.album,selectedReadDataSource,owner[7],
                ((Long)owner[5]).longValue(),ownerSetterId,now);
        emitA1562PendingReadLedgerDiagnostics();
        if(pending!=null)
            recheckA1562PendingSourceRead(pending,now,"CURRENT_RENDERER_CALLBACK");
    }

    private static void emitA1513IdBDiagnostic(String event,String fields) {
        String line="event="+safeDiagnosticToken(event)+";"+fields
            +";observed_at_ms="+android.os.SystemClock.elapsedRealtime()
            +";thread="+a1513DiagnosticThreadToken();
        archiveA1512CriticalEvent(line);
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
    }

    private static StageBAudioEvidence.A1513IdBMediaItemIdentity emitA1513IdBCurrentPeriodWitness(
            Object period,Object source,StageBAudioEvidence.CurrentPeriodSourceTrackId identity,
            Object selectedMediaItem) {
        StageBAudioEvidence.A1513IdBMediaItemIdentity resolved=
            STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(
                period,source,selectedMediaItem,identity);
        String status=resolved==null?"IDB_REFERENCE_RESOLUTION_UNAVAILABLE":resolved.status;
        // A1-530 independent read-only ledger; selected metadata is a witness,
        // never accepted as ID-B or used by ID-A, buttons or playback.
        Object a1530Metadata=publicTrackIdDiagnosticField(selectedMediaItem,"mediaMetadata");
        String a1530Title=publicTrackIdDiagnosticLabel(a1530Metadata,"title");
        if(a1530Title==null||a1530Title.isEmpty())
            a1530Title=publicTrackIdDiagnosticLabel(a1530Metadata,"displayTitle");
        String a1530Artist=publicTrackIdDiagnosticLabel(a1530Metadata,"artist");
        if(a1530Artist==null||a1530Artist.isEmpty())
            a1530Artist=publicTrackIdDiagnosticLabel(a1530Metadata,"displaySubtitle");
        String a1530Album=publicTrackIdDiagnosticLabel(a1530Metadata,"albumTitle");
        if(a1530Album==null||a1530Album.isEmpty())
            a1530Album=publicTrackIdDiagnosticLabel(a1530Metadata,"album");
        NativeCurrentSong.Snapshot a1530Snapshot=CURRENT_CUSTOMER_SONG.snapshot();
        A1530IdBSessionAudit.observeSelected(period,source,selectedMediaItem,
            identity==null?-1L:identity.setterEpoch,
            identity==null?null:identity.creatorKey,
            identity==null?null:identity.setterId,status,
            publicTrackIdDiagnosticLabel(selectedMediaItem,"mediaId"),
            a1530Title,a1530Artist,a1530Album,
            a1530Snapshot==null?null:a1530Snapshot.title,
            a1530Snapshot==null?null:a1530Snapshot.artist,
            a1530Snapshot==null?null:a1530Snapshot.album);
        // A1-535: bounded read-only original Track/Album shape, not an ID-B fallback.
        A1530IdBSessionAudit.observeTrackShape(period,source,
            identity==null?-1L:identity.setterEpoch,
            identity==null?null:identity.track,identity==null?null:identity.album);
        boolean signedSourceNoFileInfo="EXACT_SOURCE_TRACK_ONLY".equals(status);
        boolean exact="EXACT".equals(status)||signedSourceNoFileInfo;
        // A1-525 purely diagnostic, never used for ID-A, UI or audio.
        if(status!=null && status.startsWith(
                "ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_")) {
            emitA1513IdBDiagnostic("A1_525_IDB_FACTORY_FIELD_PROBE",
                "reason="+safeDiagnosticToken(status.substring(
                    "ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_".length()))
                +";period_token="+currentPeriodObjectToken(period)
                +";source_token="+currentPeriodObjectToken(source)
                +";selected_media_item_token="+currentPeriodObjectToken(selectedMediaItem)
                +";setter_epoch="+(identity==null?-1L:identity.setterEpoch));
        }
        long sequence;
        synchronized(A1_513_IDB_COVERAGE_LOCK) {
            sequence=++a1_513IdbJoinAttempts;
            if(exact)a1_513IdbExactChains++;
        }
        String metadataStatus="NOT_ATTRIBUTED";
        String title="UNKNOWN",artist="UNKNOWN",album="UNKNOWN";
        if(exact) {
            // A1-532 ID-B only: original selected Media3 item is signed Of6,
            // with gg6 media metadata, not Java's mediaMetadata field.
            A1530IdBSessionAudit.SignedOf6Metadata signed=
                A1530IdBSessionAudit.exactSignedOf6Metadata(selectedMediaItem);
            title=publicTrackIdDiagnosticText(signed.title);
            artist=publicTrackIdDiagnosticText(signed.artist);
            album=publicTrackIdDiagnosticText(signed.album);
            metadataStatus=signed.full()?"EXACT_SIGNED_SELECTED_OF6_METADATA"
                :safeDiagnosticToken(signed.status);
            // A1-537 ID-B only. Source Track/Artist/Album is read only after
            // exact selected Period/Source/Child/DataSource/issuer linkage.
            // Never use MediaSession title, timing, position or queue neighbors.
            A1530IdBSessionAudit.SignedOriginalTrackMetadata original=
                A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(
                    identity==null?null:identity.track,
                    identity==null?null:identity.album);
            if(!signed.full()&&original.matches(
                    identity==null?null:identity.creatorKey,
                    resolved==null?null:resolved.setterId)) {
                title=publicTrackIdDiagnosticText(original.title);
                artist=publicTrackIdDiagnosticText(original.artist);
                album=publicTrackIdDiagnosticText(original.album);
                metadataStatus="EXACT_ORIGINAL_SOURCE_TRACK_METADATA";
            } else if(signed.full()&&original.full()
                    &&(!signed.title.equals(original.title)
                    ||!signed.artist.equals(original.artist)
                    ||!signed.album.equals(original.album))) {
                metadataStatus="SOURCE_TRACK_AND_SELECTED_OF6_METADATA_DISAGREE";
            }
        }
        String creatorKey=identity==null?null:identity.creatorKey;
        String publicId=exact&&NativeYandexTrackLink.isPublicTrackId(creatorKey)
            ?publicTrackIdDiagnosticText(creatorKey):"NONE";
        // A1-544: Artist/title/album display metadata is supplementary.
        // Only a complete signed metadata contradiction blocks the core ID-B proof.
        boolean complete=exact
            &&resolved!=null&&(resolved.issuerEvidenceExact||signedSourceNoFileInfo)
            &&!"NONE".equals(publicId)
            &&!"SOURCE_TRACK_AND_SELECTED_OF6_METADATA_DISAGREE".equals(metadataStatus);
        if(complete) {
            synchronized(A1_513_IDB_COVERAGE_LOCK) {
                a1_513IdbJoinSuccesses++;
            }
        }
        String line="event=A1_513_IDB_CURRENT_PERIOD_MEDIAITEM"
            +";build="+A1_548_IDB_BUILD
            +";seq="+sequence
            +";outcome="+safeDiagnosticToken(status)
            +";idb_complete="+(complete?"YES":"NO")
            +";idb_id="+publicId
            +";creator_key_candidate="+(creatorKey==null?"NONE":publicTrackIdDiagnosticText(creatorKey))
            +";identity_status="+safeDiagnosticToken(identity==null?"UNKNOWN":identity.status)
            +";candidate_id="+(identity==null||identity.candidateId==null
                ?"NONE":publicTrackIdDiagnosticText(identity.candidateId))
            +";setter_id="+(identity==null||identity.setterId==null
                ?"NONE":publicTrackIdDiagnosticText(identity.setterId))
            +";source_setter_frame_status="+safeDiagnosticToken(resolved==null
                ?(identity==null?"NOT_OBSERVED":identity.setterFrameStatus):resolved.sourceSetterFrameStatus)
            +";idb_setter_id="+(resolved==null||resolved.setterId==null
                ?"NONE":publicTrackIdDiagnosticText(resolved.setterId))
            +";idb_setter_id_source="+safeDiagnosticToken(resolved==null?"NOT_RESOLVED":resolved.setterIdSource)
            +";fileinfo_issuer_id="+(resolved==null||resolved.issuerId==null
                ?"NONE":publicTrackIdDiagnosticText(resolved.issuerId))
            +";setter_album_kind="+safeDiagnosticToken(
                identity==null?"UNKNOWN":identity.setterAlbumKind)
            +";id_origin="+safeDiagnosticToken(identity==null?"UNKNOWN":identity.idOrigin)
            +";creator_scope="+(identity==null?-1:identity.creatorScope)
            +";creator_born_elapsed_ms="+(resolved==null?-1L:resolved.creatorBornElapsedMs)
            +";period_token="+currentPeriodObjectToken(period)
            +";source_token="+currentPeriodObjectToken(source)
            +";track_token="+currentPeriodObjectToken(identity==null?null:identity.track)
            +";wrapper_token="+currentPeriodObjectToken(identity==null?null:identity.wrapper)
            +";album_token="+currentPeriodObjectToken(identity==null?null:identity.album)
            +";selected_media_item_token="+currentPeriodObjectToken(selectedMediaItem)
            +";parent_media_item_token="+currentPeriodObjectToken(resolved==null?null:resolved.parentItem)
            +";original_child_token="+currentPeriodObjectToken(resolved==null?null:resolved.originalChild)
            +";descriptor_token="+currentPeriodObjectToken(resolved==null?null:resolved.descriptor)
            +";child_factory_token="+currentPeriodObjectToken(resolved==null?null:resolved.childFactory)
            +";outer_factory_token="+currentPeriodObjectToken(resolved==null?null:resolved.outerFactory)
            +";nested_factory_token="+currentPeriodObjectToken(resolved==null?null:resolved.nestedFactory)
            +";data_source_token="+currentPeriodObjectToken(resolved==null?null:resolved.dataSource)
            +";setter_epoch="+(identity==null?-1L:identity.setterEpoch)
            +";issuer_exact="+(resolved!=null&&resolved.issuerEvidenceExact?"YES":"NO")
            +";issuer_status="+safeDiagnosticToken(resolved==null?"NOT_CONFIRMED":resolved.issuerEvidenceStatus)
            +";producer_exact="+(resolved!=null&&resolved.producerFrameExact?"YES":"NO")
            +";producer_status="+safeDiagnosticToken(resolved==null?"NOT_CONFIRMED":resolved.producerFrameStatus)
            +";factory_chain_status="+safeDiagnosticToken(resolved==null?"NOT_CONFIRMED":resolved.factoryChainStatus)
            +";metadata_status="+metadataStatus
            +";track_title="+title
            +";track_artist="+artist
            +";track_album="+album
            +";proof="+(exact
                ?(signedSourceNoFileInfo
                    ?"EXACT_PERIOD_SOURCE_TRACK_CHILD_PREPARED_DATASOURCE_SIGNED_ORIGINAL_ID_NO_FILEINFO"
                    :"EXACT_PERIOD_SOURCE_TRACK_CHILD_PREPARED_DATASOURCE_FILEINFO_ORIGINAL_SETTER_ID_MATCH")
                :"NONE")
            +";observed_at_ms="+android.os.SystemClock.elapsedRealtime()
            +";thread="+a1513DiagnosticThreadToken();
        archiveA1512CriticalEvent(line);
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
        return resolved;
    }

    private static String a1513IdbReadOnlyCoverageLine() {
        final long attempts,exactChains,successes;
        synchronized(A1_513_IDB_COVERAGE_LOCK) {
            attempts=a1_513IdbJoinAttempts;
            exactChains=a1_513IdbExactChains;
            successes=a1_513IdbJoinSuccesses;
        }
        return "event=A1_513_IDB_READONLY_COVERAGE;origin=A1_513"
            +";join_attempts="+attempts
            +";exact_chains="+exactChains
            +";complete_successes="+successes
            +";join_rejected_or_metadata_incomplete="+(attempts-successes)
            +";"+STAGE_B_AUDIO.a1513IdbReadOnlySummary();
    }

    private static String currentPeriodSourceIdCoverageLine() {
        synchronized(CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_LOCK) {
            return "event=A1_CURRENT_PERIOD_TRACK_ID_JOIN_COVERAGE"
                +";origin=A1_512"
                +";calls="+currentPeriodSourceIdProbeCalls
                +";unique="+currentPeriodSourceIdDiagnosticEvents
                +";duplicate_suppressed="+currentPeriodSourceIdDuplicateSuppressions
                +";cap_suppressed="+currentPeriodSourceIdCapSuppressions
                +";mediaitem_exact="+currentPeriodSourceIdMediaItemExact
                +";mediaitem_unavailable="+currentPeriodSourceIdMediaItemUnavailable
                +";mediaitem_mismatch="+currentPeriodSourceIdMediaItemMismatch
                +";metadata_unavailable="+currentPeriodSourceIdMetadataUnavailable
                +";issuer_candidates_observed="+a1_512IssuerCandidateObserved
                +";issuer_candidates_evicted="+a1_512IssuerCandidateEvicted
                +";issuer_candidates_expired="+a1_512IssuerCandidatesExpired
                +";idb_join_attempts="+a1_512IdbJoinAttempts
                +";idb_join_successes="+a1_512IdbJoinSuccesses
                +";idb_bind_attempts="+a1_512IdbBindAttempts
                +";idb_bind_successes="+a1_512IdbBindSuccesses
                +";idb_bind_rejected="+a1_512IdbBindRejected
                +";idb_join_evicted="+a1_512IdbJoinEvicted
                +";idb_join_expired="+a1_512IdbJoinExpired
                +";issuer_key_mismatches="+a1_512IssuerKeyMismatches;
        }
    }

    private static Object publicTrackIdDiagnosticField(Object target,String name) {
        if(target==null || name==null)return null;
        for(Class<?> type=target.getClass();type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            try {
                Field field=type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch(NoSuchFieldException missing) {
                // Continue through the class hierarchy.
            } catch(Throwable unavailable) {
                return null;
            }
        }
        return null;
    }

    private static String publicTrackIdDiagnosticLabel(Object target,String field) {
        Object value=publicTrackIdDiagnosticField(target,field);
        return value instanceof CharSequence?value.toString():null;
    }

    private static boolean publicTrackIdDiagnosticBundleKey(String key) {
        if(key==null)return false;
        String normalized=key.toLowerCase(java.util.Locale.ROOT)
            .replaceAll("[^a-z0-9]","");
        return normalized.equals("id") || normalized.equals("uri")
            || normalized.equals("url") || normalized.equals("link")
            || normalized.endsWith("trackid") || normalized.endsWith("mediaid")
            || normalized.endsWith("trackuri") || normalized.endsWith("mediauri")
            || normalized.endsWith("trackurl") || normalized.endsWith("tracklink");
    }

    private static void emitPublicTrackIdBundleCandidates(String source,Object rawBundle,
            String title,String artist,String album) {
        if(!(rawBundle instanceof Bundle)) {
            emitPublicTrackIdCandidate(source,"BUNDLE_UNAVAILABLE",null,
                "EXACT_CURRENT_MEDIAITEM",title,artist,album,null);
            return;
        }
        boolean found=false;
        int emitted=0;
        try {
            Bundle extras=(Bundle)rawBundle;
            for(String key:extras.keySet()) {
                if(!publicTrackIdDiagnosticBundleKey(key))continue;
                Object value;
                try { value=extras.get(key); }
                catch(Throwable unavailable) { value=null; }
                emitPublicTrackIdCandidate(source,key,value,
                    "EXACT_CURRENT_MEDIAITEM",title,artist,album,null);
                found=true;
                if(++emitted>=16)break;
            }
        } catch(Throwable unavailable) {
            emitPublicTrackIdCandidate(source,"BUNDLE_READ_FAILED",null,
                "EXACT_CURRENT_MEDIAITEM",title,artist,album,null);
            return;
        }
        if(!found)
            emitPublicTrackIdCandidate(source,"NO_TRACK_ID_KEY",null,
                "EXACT_CURRENT_MEDIAITEM",title,artist,album,null);
    }

    private void emitCurrentMediaItemPublicTrackIdCandidates(
            MediaItemProducerCallFrame frame) {
        if(frame==null || frame.mediaItem==null)return;
        Object item=frame.mediaItem;
        Object metadata=publicTrackIdDiagnosticField(item,"mediaMetadata");
        Object requestMetadata=publicTrackIdDiagnosticField(item,"requestMetadata");
        Object localConfiguration=publicTrackIdDiagnosticField(item,"localConfiguration");
        String title=publicTrackIdDiagnosticLabel(metadata,"title");
        if(title==null)title=publicTrackIdDiagnosticLabel(metadata,"displayTitle");
        String artist=publicTrackIdDiagnosticLabel(metadata,"artist");
        String album=publicTrackIdDiagnosticLabel(metadata,"albumTitle");
        String scope="EXACT_CURRENT_TIMELINE_MEDIAITEM";
        emitPublicTrackIdCandidate("MEDIAITEM_MEDIA_ID","mediaId",
            publicTrackIdDiagnosticField(item,"mediaId"),scope,title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIAITEM_METADATA_TRACK_ID","mediaMetadata.trackId",
            publicTrackIdDiagnosticField(metadata,"trackId"),scope,title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIAITEM_METADATA_MEDIA_ID","mediaMetadata.mediaId",
            publicTrackIdDiagnosticField(metadata,"mediaId"),scope,title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIAITEM_REQUEST_URI","requestMetadata.mediaUri",
            publicTrackIdDiagnosticField(requestMetadata,"mediaUri"),scope,title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIAITEM_LOCAL_URI","localConfiguration.uri",
            publicTrackIdDiagnosticField(localConfiguration,"uri"),scope,title,artist,album,null);
        emitPublicTrackIdBundleCandidates("MEDIAITEM_METADATA_EXTRAS",
            publicTrackIdDiagnosticField(metadata,"extras"),title,artist,album);
        emitPublicTrackIdBundleCandidates("MEDIAITEM_REQUEST_EXTRAS",
            publicTrackIdDiagnosticField(requestMetadata,"extras"),title,artist,album);
    }

    private NativeCurrentSong.Metadata currentSongMetadata(Object candidate) {
        if(!(candidate instanceof android.media.MediaMetadata))return null;
        android.media.MediaMetadata metadata=(android.media.MediaMetadata)candidate;
        String mediaId=metadata.getString(android.media.MediaMetadata.METADATA_KEY_MEDIA_ID);
        String mediaUri=metadata.getString(android.media.MediaMetadata.METADATA_KEY_MEDIA_URI);
        String title=metadata.getString(android.media.MediaMetadata.METADATA_KEY_TITLE);
        if(title==null)title=metadata.getString(
            android.media.MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        String artist=metadata.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST);
        if(artist==null)artist=metadata.getString(
            android.media.MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        String album=metadata.getString(android.media.MediaMetadata.METADATA_KEY_ALBUM);
        long duration=metadata.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION);
        emitPublicTrackIdCandidate("MEDIASESSION_MEDIA_ID","METADATA_KEY_MEDIA_ID",
            mediaId,"MEDIASESSION_SET_METADATA",title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIASESSION_MEDIA_URI","METADATA_KEY_MEDIA_URI",
            mediaUri,"MEDIASESSION_SET_METADATA",title,artist,album,null);
        NativeCurrentSong.Metadata parsed=NativeCurrentSong.Metadata.from(
            mediaId,mediaUri,duration,title,artist,album);
        if(customerMediaUriIdentityEvents.getAndIncrement()<32) {
            String mediaIdTrack=NativeYandexTrackLink.trackId(mediaId);
            String mediaIdPublic=NativeYandexTrackLink.publicTrackIdFromUri(mediaId);
            String mediaUriPublic=NativeYandexTrackLink.publicTrackIdFromUri(mediaUri);
            String identity;
            if(mediaUriPublic!=null&&mediaIdPublic==null&&mediaIdTrack!=null)
                identity="NUMERIC_MEDIA_ID_WITH_PUBLIC_URI";
            else if(mediaUriPublic!=null&&mediaIdPublic!=null)
                identity=mediaUriPublic.equals(mediaIdPublic)
                    ?"PUBLIC_IDS_MATCH":"PUBLIC_IDS_CONFLICT";
            else if(mediaUriPublic!=null)identity="MEDIA_URI_PUBLIC_ID";
            else if(mediaIdPublic!=null)identity="MEDIA_ID_PUBLIC_ID";
            else if(mediaIdTrack!=null)identity="NUMERIC_MEDIA_ID_ONLY";
            else identity=mediaUri==null||mediaUri.isEmpty()
                ?"MEDIA_URI_ABSENT":"MEDIA_URI_NO_PUBLIC_ID";
            emit("CUSTOMER_CURRENT_SONG","MEDIA_URI_IDENTITY",identity);
        }
        return parsed;
    }

    private synchronized void installReadOnlyCurrentSongMetadata() {
        installMediaSessionTransportWitness();
        if(customerMetadataHookReady&&customerControllerMetadataHookReady
                &&customerActiveHookReady&&customerPlaybackStateHookReady)return;
        try {
            if(!customerMetadataHookReady) {
                Method metadataMethod=android.media.session.MediaSession.class
                    .getDeclaredMethod("setMetadata",android.media.MediaMetadata.class);
                hook(metadataMethod).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object session=chain.getThisObject();
                        Object candidate=chain.getArg(0);
                        MediaItemProducerCallFrame producerFrame=
                            currentMediaItemProducerCallFrame();
                        MediaItemSourceJoinCapture sourceJoinCapture=
                            captureCurrentSourceJoinForMediaItem(producerFrame);
                        MediaMetadataReadbackWitness readback=
                            consumeMediaMetadataReadbackWitness(session,candidate);
                        Object result=chain.proceed(); // exactly one unchanged vendor call.
                        NativeCurrentSong.Metadata metadata=null;
                        try {metadata=currentSongMetadata(candidate);}catch(Throwable ignored) {}
                        boolean active;
                        synchronized(customerMediaSessionLock) {
                            Long previousMetadataSequence=
                                customerSessionMetadataSequences.get(session);
                            customerSessionMetadataSequences.put(session,
                                previousMetadataSequence==null?1L:
                                    previousMetadataSequence.longValue()+1L);
                            if(metadata==null)customerSessionMetadata.remove(session);
                            else customerSessionMetadata.put(session,metadata);
                            active=customerActiveMediaSessions.containsKey(session);
                            if(active&&metadata!=null) {
                                long callbackSequence=++customerMediaSessionSequence;
                                customerActiveMediaSessions.put(session,callbackSequence);
                                customerSessionMetadataCallbackSequences.put(
                                    session,callbackSequence);
                            } else if(!customerSessionMetadataCallbackSequences.containsKey(session)) {
                                customerSessionMetadataCallbackSequences.put(
                                    session,customerMediaSessionSequence);
                            }
                        }
                        if(active)selectLatestActiveCustomerMediaSession();
                        if(readback!=null&&active)
                            recordMediaMetadataRevisionWitness(
                                readback,session,candidate,metadata,sourceJoinCapture);
                        return result;
                    });
                customerMetadataHookReady=true;
            }
        }catch(Throwable ignored) {
            emit("CUSTOMER_CURRENT_SONG","MEDIASESSION_METADATA","UNAVAILABLE");
        }
        try {
            if(!customerControllerMetadataHookReady) {
                Method controllerMetadataMethod=
                    android.media.session.MediaController.class.getDeclaredMethod("getMetadata");
                hook(controllerMetadataMethod)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        MediaMetadataReadbackCapture capture=
                            beginMediaControllerMetadataReadback(chain.getThisObject());
                        Object result=chain.proceed();
                        finishMediaControllerMetadataReadback(capture,result);
                        return result;
                    });
                customerControllerMetadataHookReady=true;
            }
        } catch(Throwable ignored) {
            emit("CUSTOMER_CURRENT_SONG","CONTROLLER_METADATA","OBSERVER_UNAVAILABLE");
        }
        try {
            if(!customerActiveHookReady) {
                Method activeMethod=android.media.session.MediaSession.class
                    .getDeclaredMethod("setActive",boolean.class);
                hook(activeMethod).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object session=chain.getThisObject();
                        boolean active=Boolean.TRUE.equals(chain.getArg(0));
                        Object result=chain.proceed();
                        if(active) {
                            synchronized(customerMediaSessionLock) {
                                boolean wasActive=customerActiveMediaSessions.containsKey(session);
                                long activeSequence=++customerMediaSessionSequence;
                                customerActiveMediaSessions.put(session,activeSequence);
                                // A newly activated session establishes the current metadata baseline.
                                // Repeated active callbacks only affect session-selection priority.
                                if(!wasActive&&customerSessionMetadata.containsKey(session))
                                    customerSessionMetadataCallbackSequences.put(session,activeSequence);
                            }
                            selectLatestActiveCustomerMediaSession();
                        } else {
                            boolean wasCurrent,hasOtherActive;
                            synchronized(customerMediaSessionLock) {
                                customerActiveMediaSessions.remove(session);
                                customerSessionPlaybackStates.remove(session);
                                wasCurrent=currentCustomerMediaSession==session;
                                hasOtherActive=!customerActiveMediaSessions.isEmpty();
                            }
                            if(wasCurrent&&!hasOtherActive) {
                                // Keep an in-flight exact FileInfo handoff alive while this
                                // selected session is merely suspended; release/selection
                                // changes still discard it.
                                CURRENT_CUSTOMER_SONG.setSessionSuspended(true);
                                emit("CUSTOMER_CURRENT_SONG","ACTIVE_SESSION","SUSPENDED");
                            } else {
                                discardPendingFileInfoRequestsForMediaSession(session);
                                if(wasCurrent)selectLatestActiveCustomerMediaSession();
                            }
                        }
                        return result;
                    });
                customerActiveHookReady=true;
            }
        }catch(Throwable ignored) {
            emit("CUSTOMER_CURRENT_SONG","ACTIVE_SESSION","UNAVAILABLE");
        }
        try {
            if(!customerReleaseHookReady) {
                Method releaseMethod=android.media.session.MediaSession.class
                    .getDeclaredMethod("release");
                hook(releaseMethod).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object session=chain.getThisObject();
                        Object result=chain.proceed();
                        boolean wasCurrent;
                        synchronized(customerMediaSessionLock) {
                            customerSessionMetadata.remove(session);
                            customerSessionMetadataSequences.remove(session);
                            customerSessionMetadataCallbackSequences.remove(session);
                            customerActiveMediaSessions.remove(session);
                            customerSessionPlaybackStates.remove(session);
                            wasCurrent=currentCustomerMediaSession==session;
                        }
                        discardPendingFileInfoRequestsForMediaSession(session);
                        if(wasCurrent)selectLatestActiveCustomerMediaSession();
                        return result;
                    });
                customerReleaseHookReady=true;
            }
        }catch(Throwable ignored) {
            // release() is optional cleanup; the metadata and active hooks are required.
        }
        // Read-only lifecycle observation. A stopped publisher MediaSession
        // must retire the separate CELIKOM status card, even if setActive(false)
        // or release() is delayed. Original playback is never intercepted.
        try {
            if(!customerPlaybackStateHookReady) {
                Method playback=android.media.session.MediaSession.class
                    .getDeclaredMethod("setPlaybackState",
                        android.media.session.PlaybackState.class);
                hook(playback).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object session=chain.getThisObject();
                        Object candidate=chain.getArg(0);
                        Object result=chain.proceed(); // exactly one vendor call.
                        Integer candidatePlaybackState=
                            candidate instanceof android.media.session.PlaybackState
                                ?Integer.valueOf(
                                    ((android.media.session.PlaybackState)candidate).getState())
                                :null;
                        boolean active,selected,suspended;
                        synchronized(customerMediaSessionLock) {
                            if(candidatePlaybackState!=null) {
                                customerSessionPlaybackStates.put(
                                    session,candidatePlaybackState.intValue());
                            } else {
                                customerSessionPlaybackStates.remove(session);
                            }
                            active=customerActiveMediaSessions.containsKey(session);
                            selected=currentCustomerMediaSession==session;
                            suspended=selected&&!active;
                            // Playback-state callbacks update selection priority only;
                            // they must not rewrite the current metadata baseline.
                            if(active)customerActiveMediaSessions.put(
                                session,++customerMediaSessionSequence);
                        }
                        recordA1548SessionPlaybackContext(session,active,selected,candidate,
                            "SET_PLAYBACK_STATE_CALLBACK");
                        // A temporarily inactive selected session remains suspended
                        // through PAUSED/PLAYING callbacks. STOPPED or release retires it.
                        boolean terminal="stopped".equals(
                            customerPlaybackSelectionStatus(candidatePlaybackState));
                        if(active||selected&&(!suspended||terminal))
                            selectLatestActiveCustomerMediaSession();
                        return result;
                    });
                customerPlaybackStateHookReady=true;
            }
        }catch(Throwable ignored) {
            emit("CUSTOMER_CURRENT_SONG","PLAYBACK_STATE","OBSERVER_UNAVAILABLE");
        }
        if(customerMetadataHookReady&&customerControllerMetadataHookReady
                &&customerActiveHookReady&&customerPlaybackStateHookReady)
            emit("CUSTOMER_CURRENT_SONG","ACTIVE_MEDIASESSION","OBSERVER_READY");
        else
            emit("CUSTOMER_CURRENT_SONG","ACTIVE_MEDIASESSION","OBSERVER_UNAVAILABLE");
    }

    private static String customerPlaybackStatus(Integer state) {
        if(state==null)return "unknown";
        if(state==android.media.session.PlaybackState.STATE_PAUSED)return "paused";
        if(state==android.media.session.PlaybackState.STATE_BUFFERING
                ||state==android.media.session.PlaybackState.STATE_CONNECTING)
            return "buffering";
        if(state==android.media.session.PlaybackState.STATE_PLAYING
                ||state==android.media.session.PlaybackState.STATE_FAST_FORWARDING
                ||state==android.media.session.PlaybackState.STATE_REWINDING)
            return "playing";
        return "unknown";
    }

    private static String customerPlaybackSelectionStatus(Integer state) {
        if(state==null)return "unknown";
        if(state==android.media.session.PlaybackState.STATE_NONE
                ||state==android.media.session.PlaybackState.STATE_STOPPED
                ||state==android.media.session.PlaybackState.STATE_ERROR)
            return "stopped";
        return customerPlaybackStatus(state);
    }

    /** Read-only snapshot: captures an existing MediaSession position without attributing its device of origin. */
    private void recordA1548SessionPlaybackContext(Object session,boolean active,boolean selected,
            Object candidatePlaybackState,String observation) {
        NativeCurrentSong.Metadata metadata;
        Integer cachedState;
        synchronized(customerMediaSessionLock) {
            metadata=session==null?null:customerSessionMetadata.get(session);
            cachedState=session==null?null:customerSessionPlaybackStates.get(session);
        }
        android.media.session.PlaybackState playbackState=
            candidatePlaybackState instanceof android.media.session.PlaybackState
                ?(android.media.session.PlaybackState)candidatePlaybackState:null;
        String readStatus=observation;
        if(playbackState==null&&session instanceof android.media.session.MediaSession) {
            try {
                playbackState=((android.media.session.MediaSession)session)
                    .getController().getPlaybackState();
                if(playbackState!=null)readStatus="CONTROLLER_PLAYBACK_STATE_SNAPSHOT";
            } catch(Throwable ignored) {
                readStatus="CONTROLLER_PLAYBACK_STATE_READ_FAILED";
            }
        }
        int state=playbackState!=null?playbackState.getState()
            :cachedState==null?-1:cachedState.intValue();
        long position=playbackState==null?-1L:playbackState.getPosition();
        long positionUpdate=playbackState==null?-1L:playbackState.getLastPositionUpdateTime();
        float speed=playbackState==null?0.0f:playbackState.getPlaybackSpeed();
        if(session==null)readStatus="NO_SELECTED_MEDIASESSION";
        else if(playbackState==null&&cachedState!=null&&"CONTROLLER_PLAYBACK_STATE_READ_FAILED".equals(readStatus))
            readStatus="CONTROLLER_READ_FAILED_CACHE_STATE_ONLY";
        else if(playbackState==null&&cachedState!=null)
            readStatus="CACHED_STATE_ONLY_POSITION_UNAVAILABLE";
        else if(playbackState==null&&"CONTROLLER_PLAYBACK_STATE_SNAPSHOT".equals(readStatus))
            readStatus="PLAYBACK_STATE_UNAVAILABLE";
        long duration=metadata==null?-1L:metadata.durationMs;
        A1530IdBSessionAudit.observePlaybackContext(null,null,-1L,session,active,selected,state,
            position,positionUpdate,speed,
            metadata==null?null:metadata.id,
            metadata==null?null:metadata.title,
            metadata==null?null:metadata.artist,
            metadata==null?null:metadata.album,
            duration,android.os.SystemClock.elapsedRealtime(),readStatus);
    }

    private void publishCurrentCustomerMediaSession(Object session,
            NativeCurrentSong.Metadata metadata,Object previousSession) {
        long snapshotStartedAtMs=android.os.SystemClock.elapsedRealtime();
        NativeCurrentSong.Snapshot before=CURRENT_CUSTOMER_SONG.snapshot();
        Integer playbackState;
        synchronized(customerMediaSessionLock) {
            if(session!=null&&!customerActiveMediaSessions.containsKey(session))return;
            playbackState=session==null?null:customerSessionPlaybackStates.get(session);
        }
        NativeOwnerControlPlane previousOwner=nativeOwnerControl;
        long previousOwnerEpoch=previousOwner==null?0L:previousOwner.ownerEpoch();
        String previousPublisherTrackId=previousSession==session&&before!=null
            ?CURRENT_CUSTOMER_SONG.publisherTrackIdForRevision(before.revision,previousOwnerEpoch)
            :null;
        syncCustomerSongState();
        recordA1548SessionPlaybackContext(session,session!=null,session!=null,null,
            "CURRENT_SESSION_SELECTED");
        boolean preserveStoppedTrack=false;
        synchronized(ownerRestoreLock) {
            preserveStoppedTrack=metadata==null&&before!=null
                &&(ownerManualStopped||ownerManualStartSong!=null
                    ||ownerManualRestartSong!=null
                    ||ownerPublisherStartAttempt!=null||ownerRestoreAttempt!=null);
            String selection=customerPlaybackSelectionStatus(playbackState);
            if("playing".equals(selection)||"buffering".equals(selection))
                ownerManualStopVerified=false;
        }
        if(!preserveStoppedTrack) {
            if(metadata!=null&&previousSession!=session&&before!=null)
                CURRENT_CUSTOMER_SONG.observeNewSession(metadata);
            else
                CURRENT_CUSTOMER_SONG.observe(metadata);
        }
        if(session!=null&&metadata!=null) {
            boolean wasSuspended=CURRENT_CUSTOMER_SONG.state().sessionSuspended;
            CURRENT_CUSTOMER_SONG.setSessionSuspended(false);
            if(wasSuspended)
                emit("CUSTOMER_CURRENT_SONG","ACTIVE_SESSION","RESUMED");
        }
        CURRENT_CUSTOMER_SONG.setPlaybackStatus(preserveStoppedTrack
            ?"stopped":customerPlaybackStatus(playbackState));
        NativeCurrentSong.Snapshot after=CURRENT_CUSTOMER_SONG.snapshot();
        if(after==null||before==null||before.revision!=after.revision) {
            synchronized(customerIdentityTimingLock) {
                customerIdentityTimingRevision=after==null?-1L:after.revision;
                customerIdentityTimingStartedMs=after==null?-1L:snapshotStartedAtMs;
            }
        }
        boolean rebound=!preserveStoppedTrack&&metadata!=null
            &&bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId);
        if(rebound)after=CURRENT_CUSTOMER_SONG.snapshot();
        if(after!=null) {
            synchronized(ownerRestoreLock) {
                if(ownerPublisherStartAttempt!=null
                        &&!sameCustomerSongSnapshot(after,ownerPublisherStartAttempt.pinned))
                    ownerPublisherStartAttempt=null;
                if(ownerRestoreAttempt!=null
                        &&!sameCustomerSongSnapshot(after,ownerRestoreAttempt.pinned)) {
                    ownerRestoreAttempt.finished=true;
                    ownerRestoreAttempt=null;
                }
                if(ownerManualStartSong!=null
                        &&!sameCustomerSongSnapshot(after,ownerManualStartSong))
                    ownerManualStartSong=null;
                if((ownerManualRestartTrackId!=null
                        &&!after.id.equals(ownerManualRestartTrackId))
                        ||(ownerManualRestartSong!=null
                            &&!sameCustomerSongSnapshot(after,ownerManualRestartSong))) {
                    ownerManualRestartTicket=null;
                    ownerManualRestartSession=null;
                    ownerManualRestartTrackId=null;
                    ownerManualRestartSong=null;
                    ownerManualRestartSourceTicket=null;
                }
                if(before!=null&&!sameCustomerSongSnapshot(before,after)) {
                    ownerManualStopVerified=false;
                    if("ЗАПУСК".equals(ownerAutoStartStatus)
                            ||"ОСТАНОВКА".equals(ownerAutoStartStatus)
                            ||"ВОЗВРАТ".equals(ownerAutoStartStatus)
                            ||"ОШИБКА".equals(ownerAutoStartStatus)) {
                        ownerAutoStartStatus=ownerManualStopped||nativeOwnerControl==null
                            ||!nativeOwnerControl.enabled()?"ВЫКЛ":"ВКЛ";
                    }
                }
            }
        }
        if(session!=null&&previousSession==session&&before!=null&&after!=null
                &&before.revision==after.revision) {
            CustomerMediaSessionIdentity selectedIdentity=
                selectedCustomerMediaSessionIdentity(after,false);
            Object requestSession=customerVersionStatusRequestMediaSession.get();
            if(selectedIdentity!=null&&selectedIdentity.session==requestSession
                    &&after.id.equals(customerVersionStatusRequestMediaSessionId)
                    &&after.revision==customerVersionStatusRequestRevision
                    &&customerVersionStatusRequestPublisherTrackId!=null)
                customerVersionStatusRequestMetadataSequence=selectedIdentity.metadataSequence;
        }
        if(after==null) {
            invalidateCustomerVersionStatusRequest();
            completeCustomerVersionStatusWaiters("unknown");
        } else if(before==null||before.revision!=after.revision) {
            invalidateCustomerVersionStatusRequest();
            completeCustomerVersionStatusWaiters("track_changed");
            if(rebound)scheduleCustomerSongVersionStatusRefresh(false);
            else refreshCustomerSongStatus(true);
        } else if(rebound) {
            scheduleCustomerSongVersionStatusRefresh(false);
        }
        queueApprovedUiPlaybackCheck();
        if(customerNotification!=null)customerNotification.refresh();
        syncCustomerSongState();
        emitCustomerMediaSessionSnapshotTrace(CURRENT_CUSTOMER_SONG.snapshot(),
            snapshotStartedAtMs);
        // Repeated PlaybackState/metadata callbacks must not evict the finite
        // diagnostic buffer's distinct song transitions.
        if(before==null&&after!=null || before!=null&&after==null
                || before!=null&&after!=null&&before.revision!=after.revision)
            emit("CUSTOMER_CURRENT_SONG","IDENTITY",
                after==null?"UNKNOWN":"EXACT_TRACK_ID");
    }

    private void selectLatestActiveCustomerMediaSession() {
        Object selected=null;
        Object previousSession;
        NativeCurrentSong.Metadata metadata=null;
        String selectedStatus="stopped";
        int selectedPriority=0;
        long newest=Long.MIN_VALUE;
        boolean ambiguous=false;
        synchronized(customerMediaSessionLock) {
            for(Map.Entry<Object,Long> entry:customerActiveMediaSessions.entrySet()) {
                Long sequence=entry.getValue();
                NativeCurrentSong.Metadata candidate=customerSessionMetadata.get(entry.getKey());
                if(sequence==null||candidate==null)continue;
                String candidateStatus=customerPlaybackSelectionStatus(
                    customerSessionPlaybackStates.get(entry.getKey()));
                int priority=NativeCurrentSong.mediaSessionPriority(candidateStatus);
                if(priority<=0)continue;
                if(selected==null||priority>selectedPriority) {
                    newest=sequence;
                    selected=entry.getKey();
                    metadata=candidate;
                    selectedStatus=candidateStatus;
                    selectedPriority=priority;
                    ambiguous=false;
                } else if(priority==selectedPriority) {
                    // Two equally active sessions reporting different exact
                    // Track IDs are ambiguous. Do not let map order or a
                    // metadata callback choose one and poison source identity.
                    if(!candidate.id.equals(metadata.id)) {
                        ambiguous=true;
                    } else if(!ambiguous
                            &&(entry.getKey()==currentCustomerMediaSession
                                ||selected!=currentCustomerMediaSession
                                    &&NativeCurrentSong.shouldSelectMediaSession(
                                        candidateStatus,sequence.longValue(),
                                        selectedStatus,newest))) {
                        newest=sequence;
                        selected=entry.getKey();
                        metadata=candidate;
                        selectedStatus=candidateStatus;
                    }
                }
            }
            if(ambiguous) {
                selected=null;
                metadata=null;
            }
            previousSession=currentCustomerMediaSession;
            currentCustomerMediaSession=selected;
        }
        if(ambiguous)emit("CUSTOMER_CURRENT_SONG","SELECTION","AMBIGUOUS_TRACK_IDS");
        publishCurrentCustomerMediaSession(selected,metadata,previousSession);
    }

    private synchronized void ensureCustomerNotification(Context context) {
        if(customerNotification!=null||context==null)return;
        try {
            customerNotification=new NativeCelikomNotification(context,CURRENT_CUSTOMER_SONG,()->nativeOwnerControl);
        }catch(Throwable ignored) {
            emit("CUSTOMER_NOTIFICATION","INIT","UNAVAILABLE");
        }
    }

    private void scheduleCustomerSongVersionStatusRefresh() {
        scheduleCustomerSongVersionStatusRefresh(true);
    }

    private void scheduleCustomerSongVersionStatusRefresh(boolean invalidate) {
        if(invalidate) {
            customerSongStatusRefreshNeedsInvalidation.set(true);
            customerVersionStatusRequestSequence.incrementAndGet();
        }
        customerSongStatusRefreshEvents.incrementAndGet();
        postCustomerSongVersionStatusRefresh();
    }

    private void postCustomerSongVersionStatusRefresh() {
        if(!customerSongStatusRefreshQueued.compareAndSet(false,true))return;
        try {
            boolean posted=new android.os.Handler(Looper.getMainLooper()).post(()->{
                long handled=customerSongStatusRefreshEvents.get();
                try {
                    boolean invalidate=customerSongStatusRefreshNeedsInvalidation.getAndSet(false);
                    if(invalidate)invalidateCustomerVersionStatusRequest();
                    refreshCustomerSongStatus(invalidate);
                    CURRENT_CUSTOMER_SONG.refresh();
                } finally {
                    customerSongStatusRefreshQueued.set(false);
                    if(handled!=customerSongStatusRefreshEvents.get())
                        postCustomerSongVersionStatusRefresh();
                }
            });
            if(!posted)customerSongStatusRefreshQueued.set(false);
        } catch(Throwable ignored) {
            customerSongStatusRefreshQueued.set(false);
            CURRENT_CUSTOMER_SONG.refresh();
        }
    }

    private static final class CustomerMediaSessionIdentity {
        final Object session;
        final long metadataSequence;
        CustomerMediaSessionIdentity(Object session,long metadataSequence) {
            this.session=session;
            this.metadataSequence=metadataSequence;
        }
    }

    private CustomerMediaSessionIdentity selectedCustomerMediaSessionIdentity(
            NativeCurrentSong.Snapshot pinned,boolean requireActive) {
        if(pinned==null)return null;
        synchronized(customerMediaSessionLock) {
            Object session=currentCustomerMediaSession;
            if(session==null||requireActive&&!customerActiveMediaSessions.containsKey(session))
                return null;
            NativeCurrentSong.Metadata metadata=customerSessionMetadata.get(session);
            Long sequence=customerSessionMetadataSequences.get(session);
            if(metadata==null||sequence==null||sequence.longValue()<=0L
                    ||!pinned.id.equals(metadata.id))return null;
            return new CustomerMediaSessionIdentity(session,sequence.longValue());
        }
    }

    private void completeCustomerVersionStatusWaiters(String status) {
        java.util.ArrayList<java.util.function.Consumer<String>> pending;
        synchronized(customerVersionStatusWaiters) {
            pending=new java.util.ArrayList<>(customerVersionStatusWaiters);
            customerVersionStatusWaiters.clear();
        }
        for(java.util.function.Consumer<String> waiter:pending) {
            try {
                new android.os.Handler(android.os.Looper.getMainLooper())
                    .post(()->{try {waiter.accept(status);}catch(Throwable ignored) {}});
            }catch(Throwable ignored) {}
        }
    }

    private synchronized void invalidateCustomerVersionStatusRequest() {
        customerVersionStatusRequestSequence.incrementAndGet();
        customerVersionStatusRequestPublisherTrackId=null;
        customerVersionStatusRequestMediaSessionId=null;
        customerVersionStatusRequestMediaSession=new java.lang.ref.WeakReference<>(null);
        customerVersionStatusRequestMetadataSequence=0L;
        customerVersionStatusRequestRevision=0L;
        customerVersionStatusRequestOwnerEpoch=-1L;
        customerVersionStatusVerifiedAt=0L;
        customerVersionStatusVerifiedOwnerEpoch=-1L;
    }

    private void syncCustomerSongState() {
        NativeOwnerControlPlane control=nativeOwnerControl;
        boolean signed=control!=null&&control.hasSession();
        if(!signed&&customerVersionStatusRequestPublisherTrackId!=null)
            invalidateCustomerVersionStatusRequest();
        if(control!=null)
            CURRENT_CUSTOMER_SONG.invalidatePublisherTrackIdForOwnerEpoch(control.ownerEpoch());
        CURRENT_CUSTOMER_SONG.invalidateSignedGrantApproval(
            control==null?Long.MIN_VALUE:control.ownerEpoch());
        CURRENT_CUSTOMER_SONG.setSignedIn(signed);
        String status=ownerAutoStartStatus;
        String connection;
        if("НЕТ ДОСТУПА".equals(status)||"СЕРВЕР".equals(status)
                ||"СБОЙ СЕТИ".equals(status)||"СБОЙ СЕССИИ".equals(status)
                ||"СБОЙ АКТИВАЦИИ".equals(status)||"ОШИБКА".equals(status))
            connection="error";
        else if(ownerAutoStartInFlight||ownerManualLoginInFlight
                ||"ПРОВЕРКА".equals(status)||"ВХОД".equals(status)
                ||"ОЖИДАНИЕ".equals(status)||"ЗАПУСК".equals(status)
                ||"ОСТАНОВКА".equals(status)||"ВОЗВРАТ".equals(status))
            connection="connecting";
        else if(control!=null&&control.enabled())connection="working";
        else connection="original";
        CURRENT_CUSTOMER_SONG.setConnectionStatus(connection);
        CURRENT_CUSTOMER_SONG.setOwnerEpoch(control==null?0L:control.ownerEpoch());
    }


    private NativeCurrentSongStatusTrace.Context currentCustomerSongStatusTraceContext(
            long correlationId,NativeCurrentSong.Snapshot pinned,String publisherTrackId,
            long ownerEpoch,long startedAtElapsedMs) {
        Object session=null;
        long metadataSequence=0L,callbackSequence=0L,metadataCallbackSequence=0L;
        synchronized(customerMediaSessionLock) {
            Object candidate=currentCustomerMediaSession;
            if(candidate!=null&&customerActiveMediaSessions.containsKey(candidate)) {
                NativeCurrentSong.Metadata metadata=customerSessionMetadata.get(candidate);
                if(pinned!=null&&metadata!=null&&pinned.id.equals(metadata.id)) {
                    session=candidate;
                    Long metadataValue=customerSessionMetadataSequences.get(candidate);
                    Long callbackValue=customerActiveMediaSessions.get(candidate);
                    Long metadataCallbackValue=
                        customerSessionMetadataCallbackSequences.get(candidate);
                    metadataSequence=metadataValue==null?0L:metadataValue.longValue();
                    callbackSequence=callbackValue==null?0L:callbackValue.longValue();
                    metadataCallbackSequence=metadataCallbackValue==null
                        ?0L:metadataCallbackValue.longValue();
                }
            }
        }
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        long stateSequence=state!=null&&state.song!=null&&pinned!=null
                &&state.song.revision==pinned.revision&&state.song.id.equals(pinned.id)
            ?state.stateSequence:-1L;
        return customerSongStatusTraceContext(correlationId,pinned,ownerEpoch,stateSequence,
            session,metadataSequence,callbackSequence,metadataCallbackSequence,
            publisherTrackId,false,startedAtElapsedMs);
    }

    private void emitCustomerMediaSessionSnapshotTrace(NativeCurrentSong.Snapshot snapshot,
            long startedAtElapsedMs) {
        NativeOwnerControlPlane owner=nativeOwnerControl;
        NativeCurrentSong.State state=CURRENT_CUSTOMER_SONG.state();
        NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
            state==null?0L:state.stateSequence,snapshot,
            state==null?null:state.publisherTrackId,
            owner==null?0L:owner.ownerEpoch(),startedAtElapsedMs);
        emitCustomerSongStatusTrace(trace,"MEDIASESSION_SNAPSHOT","PUBLISHED",
            android.os.SystemClock.elapsedRealtime()-startedAtElapsedMs,
            snapshot==null?"NO_CURRENT_SONG":"CURRENT_SNAPSHOT");
    }

    private void refreshCustomerSongStatus(boolean force) {
        refreshCustomerSongStatus(force,null);
    }

    private void refreshCustomerSongStatus(boolean force,
            java.util.function.Consumer<String> callback) {
        long decisionStartedAtMs=android.os.SystemClock.elapsedRealtime();
        syncCustomerSongState();
        NativeCurrentSong.Snapshot pinned=CURRENT_CUSTOMER_SONG.snapshot();
        if(pinned==null) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),null,null,0L,decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","SKIPPED",0L,
                "NO_CURRENT_SNAPSHOT");
            invalidateCustomerVersionStatusRequest();
            completeCustomerVersionStatusWaiters("unknown");
            if(callback!=null)callback.accept("unknown");
            return;
        }
        NativeOwnerControlPlane control=nativeOwnerControl;
        if(control==null||!control.hasSession()) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),pinned,null,
                control==null?0L:control.ownerEpoch(),decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","SKIPPED",0L,
                "NO_OWNER_SESSION");
            invalidateCustomerVersionStatusRequest();
            CURRENT_CUSTOMER_SONG.setVersionStatus(pinned,"unknown");
            completeCustomerVersionStatusWaiters("unknown");
            if(callback!=null)callback.accept("unknown");
            return;
        }
        String publisherTrackId=control.currentPublisherTrackIdForRevision(pinned.revision);
        if(publisherTrackId==null) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),pinned,null,
                control.ownerEpoch(),decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","SKIPPED",0L,
                "NO_EXACT_PUBLISHER_TRACK_ID");
            invalidateCustomerVersionStatusRequest();
            CURRENT_CUSTOMER_SONG.setVersionStatus(pinned,"unknown");
            completeCustomerVersionStatusWaiters("unknown");
            if(callback!=null)callback.accept("unknown");
            return;
        }
        CustomerMediaSessionIdentity selectedIdentity=
            selectedCustomerMediaSessionIdentity(pinned,true);
        if(selectedIdentity==null) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),pinned,publisherTrackId,
                control.ownerEpoch(),decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","SKIPPED",0L,
                "NO_ACTIVE_SELECTED_MEDIASESSION");
            if(callback!=null)callback.accept("unknown");
            return;
        }
        if(!CURRENT_CUSTOMER_SONG.same(pinned,false))return;
        final long requestOwnerEpoch=control.ownerEpoch();
        NativeCurrentSong.State current=CURRENT_CUSTOMER_SONG.state();
        // beginVersionStatus retains NONE/PENDING/APPROVED while refreshing.
        // Deduplicate by the in-flight flag, not the retained catalogue label.
        if(publisherTrackId.equals(customerVersionStatusRequestPublisherTrackId)
                &&pinned.id.equals(customerVersionStatusRequestMediaSessionId)
                &&pinned.revision==customerVersionStatusRequestRevision
                &&requestOwnerEpoch==customerVersionStatusRequestOwnerEpoch
                &&customerVersionStatusRequestMediaSession.get()==selectedIdentity.session
                &&customerVersionStatusRequestMetadataSequence==selectedIdentity.metadataSequence
                &&current.versionStatusRefreshing) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),pinned,publisherTrackId,
                requestOwnerEpoch,decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","DEDUPED",0L,
                "IN_FLIGHT_REQUEST");
            if(callback!=null)synchronized(customerVersionStatusWaiters) {
                customerVersionStatusWaiters.add(callback);
            }
            return;
        }
        if(!force&&publisherTrackId.equals(customerVersionStatusRequestPublisherTrackId)
                &&pinned.id.equals(customerVersionStatusRequestMediaSessionId)
                &&pinned.revision==customerVersionStatusRequestRevision
                &&requestOwnerEpoch==customerVersionStatusRequestOwnerEpoch
                &&requestOwnerEpoch==customerVersionStatusVerifiedOwnerEpoch
                &&customerVersionStatusRequestMediaSession.get()==selectedIdentity.session
                &&customerVersionStatusRequestMetadataSequence==selectedIdentity.metadataSequence
                &&customerVersionStatusVerifiedAt>0L) {
            NativeCurrentSongStatusTrace.Context trace=currentCustomerSongStatusTraceContext(
                customerVersionStatusRequestSequence.get(),pinned,publisherTrackId,
                requestOwnerEpoch,decisionStartedAtMs);
            emitCustomerSongStatusTrace(trace,"PRESENCE_DECISION","CACHE_HIT",0L,
                "VERIFIED_SAME_IDENTITY_RETAINED");
            if("none".equals(current.versionStatus)) {
                if(control.hasFreshFileInfoGrant(publisherTrackId,pinned.revision)
                        ||control.hasVerifiedCurrentTrackReplacement(publisherTrackId))
                    markCurrentCustomerSongVersionApprovedForRevision(
                        control,pinned.revision,requestOwnerEpoch);
                CURRENT_CUSTOMER_SONG.setVersionStatusFromPresence(
                    pinned,"none",requestOwnerEpoch);
                if(CURRENT_CUSTOMER_SONG.hasSignedGrantApproval(
                        pinned,requestOwnerEpoch))
                    emit("CUSTOMER_VERSION_STATUS","SIGNED_CURRENT_GRANT",
                        "EXACT_APPROVED");
                current=CURRENT_CUSTOMER_SONG.state();
            }
            if(callback!=null)callback.accept(current.versionStatus);
            return;
        }
        customerVersionStatusRequestPublisherTrackId=publisherTrackId;
        customerVersionStatusRequestMediaSessionId=pinned.id;
        customerVersionStatusRequestMediaSession=
            new java.lang.ref.WeakReference<>(selectedIdentity.session);
        customerVersionStatusRequestMetadataSequence=selectedIdentity.metadataSequence;
        customerVersionStatusRequestRevision=pinned.revision;
        customerVersionStatusRequestOwnerEpoch=requestOwnerEpoch;
        customerVersionStatusVerifiedAt=0L;
        customerVersionStatusVerifiedOwnerEpoch=-1L;
        synchronized(customerVersionStatusWaiters) {
            if(callback!=null)customerVersionStatusWaiters.add(callback);
        }
        CURRENT_CUSTOMER_SONG.beginVersionStatus(pinned,requestOwnerEpoch);
        final long requestSequence=customerVersionStatusRequestSequence.incrementAndGet();
        final long requestStartedAtMs=android.os.SystemClock.elapsedRealtime();
        final NativeCurrentSongStatusTrace.Context traceContext=
            currentCustomerSongStatusTraceContext(requestSequence,pinned,publisherTrackId,
                requestOwnerEpoch,requestStartedAtMs);
        emitCustomerSongStatusTrace(traceContext,"PRESENCE_REQUEST","STARTED",0L,
            "EXACT_PUBLISHER_ID");
        control.customerGet("tracks/version-status?service=yandex&track_id="+publisherTrackId,
            (data,error)->{
                if(requestSequence!=customerVersionStatusRequestSequence.get()) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "REQUEST_SEQUENCE_CHANGED");
                    return;
                }
                NativeCurrentSong.Snapshot now=CURRENT_CUSTOMER_SONG.snapshot();
                if(now==null) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "CURRENT_SNAPSHOT_MISSING");
                    return;
                }
                if(pinned.revision!=now.revision||!pinned.id.equals(now.id)) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "CURRENT_REVISION_CHANGED");
                    return;
                }
                CustomerMediaSessionIdentity callbackIdentity=
                    selectedCustomerMediaSessionIdentity(now,false);
                if(callbackIdentity==null
                        ||callbackIdentity.session!=customerVersionStatusRequestMediaSession.get()
                        ||callbackIdentity.metadataSequence
                            !=customerVersionStatusRequestMetadataSequence) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "MEDIASESSION_CONTEXT_CHANGED");
                    return;
                }
                String currentPublisherTrackId=
                    control.currentPublisherTrackIdForRevision(now.revision);
                if(!publisherTrackId.equals(currentPublisherTrackId)
                        ||!publisherTrackId.equals(customerVersionStatusRequestPublisherTrackId)
                        ||!pinned.id.equals(customerVersionStatusRequestMediaSessionId)
                        ||now.revision!=customerVersionStatusRequestRevision
                        ||requestOwnerEpoch!=customerVersionStatusRequestOwnerEpoch) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "PUBLISHER_OR_REQUEST_CONTEXT_CHANGED");
                    return;
                }
                if("cancelled".equals(error)) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","CANCELLED",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "OWNER_EPOCH_CHANGED");
                    invalidateCustomerVersionStatusRequest();
                    if(NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                            error,true,control.hasSession())) {
                        emit("CUSTOMER_VERSION_STATUS","PRESENCE_RETRY",
                            "OWNER_EPOCH_CHANGED");
                        refreshCustomerSongStatus(true);
                    } else {
                        CURRENT_CUSTOMER_SONG.setVersionFailureFromPresence(
                            now,"login_required",control.ownerEpoch());
                        completeCustomerVersionStatusWaiters(
                            CURRENT_CUSTOMER_SONG.state().versionStatus);
                    }
                    return;
                }
                if(control.ownerEpoch()!=requestOwnerEpoch||!control.hasSession()) {
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","STALE_DROP",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        "OWNER_SESSION_CHANGED");
                    return;
                }
                String status=(error==null||error.isEmpty())&&data!=null
                    ?data.optString("status",""):"";
                if(!"none".equals(status)&&!"pending".equals(status)
                        &&!"approved".equals(status)) {
                    invalidateCustomerVersionStatusRequest();
                    String failure=error==null||error.isEmpty()?"invalid_status":error;
                    CURRENT_CUSTOMER_SONG.setVersionFailureFromPresence(
                        now,failure,requestOwnerEpoch);
                    status=CURRENT_CUSTOMER_SONG.state().versionStatus;
                    emit("CUSTOMER_VERSION_STATUS","PRESENCE","FAILED");
                    emit("CUSTOMER_VERSION_STATUS","PRESENCE_FAILURE",
                        failure.toUpperCase(java.util.Locale.ROOT));
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","FAILED",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        failure.toUpperCase(java.util.Locale.ROOT));
                } else {
                    String serverStatus=status;
                    if("none".equals(serverStatus)
                            &&(control.hasFreshFileInfoGrant(
                                    publisherTrackId,now.revision)
                                ||control.hasVerifiedCurrentTrackReplacement(
                                    publisherTrackId))) {
                        markCurrentCustomerSongVersionApprovedForRevision(
                            control,now.revision,requestOwnerEpoch);
                        if(CURRENT_CUSTOMER_SONG.hasSignedGrantApproval(
                                now,requestOwnerEpoch))
                            emit("CUSTOMER_VERSION_STATUS","SIGNED_CURRENT_GRANT",
                                "EXACT_APPROVED");
                    }
                    customerVersionStatusVerifiedAt=System.currentTimeMillis();
                    customerVersionStatusVerifiedOwnerEpoch=requestOwnerEpoch;
                    CURRENT_CUSTOMER_SONG.setVersionStatusFromPresence(
                        now,serverStatus,requestOwnerEpoch);
                    emit("CUSTOMER_VERSION_STATUS","PRESENCE_OK",
                        serverStatus.toUpperCase(java.util.Locale.ROOT));
                    emitCustomerSongStatusTrace(traceContext,"PRESENCE_CALLBACK","APPLIED",
                        android.os.SystemClock.elapsedRealtime()-requestStartedAtMs,
                        serverStatus.toUpperCase(java.util.Locale.ROOT));
                    status=CURRENT_CUSTOMER_SONG.state().versionStatus;
                }
                completeCustomerVersionStatusWaiters(status);
            },traceContext);
    }

    private synchronized void installCustomerNotificationIntentHook(Class<?> activityType) {
        for(Class<?> type=activityType;type!=null&&Activity.class.isAssignableFrom(type);
                type=type.getSuperclass()) {
            try {
                Method method=type.getDeclaredMethod("onNewIntent",Intent.class);
                if(!customerNotificationIntentHooks.add(method))return;
                hook(method).setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain->{
                        Object result=chain.proceed();
                        try {
                            Activity activity=(Activity)chain.getThisObject();
                            Intent intent=(Intent)chain.getArg(0);
                            if(intent!=null&&PACKAGE.equals(activity.getPackageName())) {
                                activity.setIntent(intent);
                                handleCustomerNotificationIntent(activity,intent);
                            }
                        }catch(Throwable ignored) {}
                        return result;
                    });
                return;
            }catch(NoSuchMethodException ignored) {
            }catch(Throwable ignored) {
                return;
            }
        }
    }

    private void handleCustomerNotificationIntent(Activity activity,Intent intent) {
        if(activity==null||intent==null||!PACKAGE.equals(activity.getPackageName()))return;
        String action=intent.getStringExtra(NativeCelikomNotification.EXTRA_ACTION);
        if(action==null)return;
        String trackId=intent.getStringExtra(NativeCelikomNotification.EXTRA_TRACK_ID);
        long revision=intent.getLongExtra(NativeCelikomNotification.EXTRA_REVISION,-1L);
        intent.removeExtra(NativeCelikomNotification.EXTRA_ACTION);
        intent.removeExtra(NativeCelikomNotification.EXTRA_TRACK_ID);
        intent.removeExtra(NativeCelikomNotification.EXTRA_REVISION);
        activity.setIntent(intent);
        View decor=activity.getWindow()==null?null:activity.getWindow().getDecorView();
        if(decor==null)return;
        decor.post(()->{
            if(activity.isFinishing()||activity.isDestroyed())return;
            if("open".equals(action)) {
                openBrandedCelikomPanel(activity,null,null);
                return;
            }
            NativeCurrentSong.Snapshot pinned=CURRENT_CUSTOMER_SONG.snapshot();
            if(pinned==null||trackId==null||!trackId.equals(pinned.id)
                    ||revision!=pinned.revision||!sameCustomerSongSnapshot(pinned,CURRENT_CUSTOMER_SONG.snapshot())) {
                Toast.makeText(activity,
                    "Текущая песня изменилась. Обновите CELIKOM.",
                    Toast.LENGTH_LONG).show();
                refreshCustomerSongStatus(true);
                return;
            }
            if("suggest".equals(action)) {
                // A notification tap opens the checked proposal form; it never
                // submits a request without the owner's confirmation.
                openBrandedCelikomPanel(activity,null,"suggest");
                return;
            }
            if("upload".equals(action)) {
                syncCustomerSongState();
                if(!CURRENT_CUSTOMER_SONG.state().signedIn) {
                    Toast.makeText(activity,"Войдите в CELIKOM для загрузки версии.",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                openBrandedCelikomPanel(activity,null,"upload");
            }
        });
    }

    private void attachDiagnosticExportButton(Activity activity) {
        if(activity==null || !PACKAGE.equals(activity.getPackageName()))return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            if(!(decor instanceof FrameLayout))return;
            FrameLayout root=(FrameLayout)decor;
            View existing=root.findViewWithTag(DIAGNOSTIC_BUTTON_TAG);
            if(existing instanceof TextView) {
                installFloatingLogoDrag(activity,root,(TextView)existing);
                restoreFloatingLogoPosition(activity,root,(TextView)existing);
                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                return;
            }

            TextView button=new TextView(activity);
            button.setTag(DIAGNOSTIC_BUTTON_TAG);
            button.setText("C");
            button.setTextColor(Color.rgb(7,17,14));
            button.setTextSize(18.0f);
            button.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
            button.setGravity(Gravity.CENTER);
            button.setPadding(0,0,0,0);
            GradientDrawable background=new GradientDrawable();
            background.setColor(Color.rgb(102,224,191));
            background.setShape(GradientDrawable.OVAL);
            background.setStroke(diagnosticDp(activity,1),Color.rgb(132,252,217));
            button.setBackground(background);
            button.setElevation(diagnosticDp(activity,8));
            button.setClickable(true);
            button.setFocusable(true);
            button.setContentDescription("Открыть панель CELIKOM");
            button.setOnClickListener(view->openBrandedCelikomPanel(activity,button));

            FrameLayout.LayoutParams params=new FrameLayout.LayoutParams(
                diagnosticDp(activity,42),
                diagnosticDp(activity,42),
                Gravity.TOP|Gravity.LEFT);
            root.addView(button,params);
            installFloatingLogoDrag(activity,root,button);
            restoreFloatingLogoPosition(activity,root,button);

            NativeOwnerControlPlane control=ownerControl(activity);
            if(control.enabled())ownerAutoStartStatus="ВКЛ";
            else if(!control.hasSession())ownerAutoStartStatus="НЕТ СЕССИИ";
            else if(!ownerAutoStartInFlight && "ОЖИДАНИЕ".equals(ownerAutoStartStatus))
                ownerAutoStartStatus="ПРОВЕРКА";
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            emit("DIAGNOSTIC_UI","BUTTON","ATTACHED");
        } catch(Throwable ignored) {
            emit("DIAGNOSTIC_UI","BUTTON","ATTACH_FAILED");
        }
    }

    private static int clampFloatingLogoCoordinate(int value,int maximum) {
        return Math.max(0,Math.min(maximum,value));
    }

    private static float clampFloatingLogoRatio(float value) {
        if(Float.isNaN(value)||Float.isInfinite(value))return 0f;
        return Math.max(0f,Math.min(1f,value));
    }

    private static android.content.SharedPreferences floatingLogoPreferences(
            Activity activity) {
        return activity.getSharedPreferences(
            "celikom_a1_floating_logo",Context.MODE_PRIVATE);
    }

    private static void restoreFloatingLogoPosition(Activity activity,
            FrameLayout root,TextView button) {
        root.post(()->{
            if(button.getParent()!=root)return;
            int width=button.getWidth()>0?button.getWidth():diagnosticDp(activity,42);
            int height=button.getHeight()>0?button.getHeight():diagnosticDp(activity,42);
            int maxLeft=Math.max(0,root.getWidth()-width);
            int maxTop=Math.max(0,root.getHeight()-height);
            android.content.SharedPreferences preferences=floatingLogoPreferences(activity);
            boolean saved=preferences.contains("x_ratio")
                &&preferences.contains("y_ratio");
            int left,top;
            if(saved) {
                left=Math.round(maxLeft*clampFloatingLogoRatio(
                    preferences.getFloat("x_ratio",1f)));
                top=Math.round(maxTop*clampFloatingLogoRatio(
                    preferences.getFloat("y_ratio",0f)));
            } else {
                // Preserve the right-side default and move it down by 24dp.
                left=maxLeft-diagnosticDp(activity,8);
                top=diagnosticDp(activity,76);
            }
            FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)button.getLayoutParams();
            params.gravity=Gravity.TOP|Gravity.LEFT;
            params.leftMargin=clampFloatingLogoCoordinate(left,maxLeft);
            params.topMargin=clampFloatingLogoCoordinate(top,maxTop);
            button.setLayoutParams(params);
        });
    }

    private static void saveFloatingLogoPosition(Activity activity,
            FrameLayout root,View button) {
        if(!(button.getLayoutParams() instanceof FrameLayout.LayoutParams))return;
        FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)button.getLayoutParams();
        int maxLeft=Math.max(0,root.getWidth()-button.getWidth());
        int maxTop=Math.max(0,root.getHeight()-button.getHeight());
        float x=maxLeft==0?0f:clampFloatingLogoRatio(params.leftMargin/(float)maxLeft);
        float y=maxTop==0?0f:clampFloatingLogoRatio(params.topMargin/(float)maxTop);
        floatingLogoPreferences(activity).edit()
            .putFloat("x_ratio",x).putFloat("y_ratio",y).commit();
    }

    private void installFloatingLogoDrag(Activity activity,FrameLayout root,
            TextView button) {
        final int touchSlop=ViewConfiguration.get(activity).getScaledTouchSlop();
        final float[] downX={0f},downY={0f};
        final int[] startLeft={0},startTop={0};
        final boolean[] dragging={false};
        button.setOnTouchListener((view,event)->{
            switch(event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    if(!(view.getLayoutParams() instanceof FrameLayout.LayoutParams))
                        return false;
                    FrameLayout.LayoutParams params=
                        (FrameLayout.LayoutParams)view.getLayoutParams();
                    downX[0]=event.getRawX();
                    downY[0]=event.getRawY();
                    startLeft[0]=params.leftMargin;
                    startTop[0]=params.topMargin;
                    dragging[0]=false;
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    int dx=Math.round(event.getRawX()-downX[0]);
                    int dy=Math.round(event.getRawY()-downY[0]);
                    if(!dragging[0]&&Math.max(Math.abs(dx),Math.abs(dy))>touchSlop)
                        dragging[0]=true;
                    if(dragging[0]) {
                        FrameLayout.LayoutParams params=
                            (FrameLayout.LayoutParams)view.getLayoutParams();
                        params.gravity=Gravity.TOP|Gravity.LEFT;
                        params.leftMargin=clampFloatingLogoCoordinate(
                            startLeft[0]+dx,Math.max(0,root.getWidth()-view.getWidth()));
                        params.topMargin=clampFloatingLogoCoordinate(
                            startTop[0]+dy,Math.max(0,root.getHeight()-view.getHeight()));
                        view.setLayoutParams(params);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    if(dragging[0])saveFloatingLogoPosition(activity,root,view);
                    else view.performClick();
                    dragging[0]=false;
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if(dragging[0])saveFloatingLogoPosition(activity,root,view);
                    dragging[0]=false;
                    return true;
                default:
                    return true;
            }
        });
    }

    private void updateDiagnosticButtonStatus(Activity activity,String status) {
        syncCustomerSongState();
        if(customerNotification!=null)customerNotification.refresh();
        if(activity==null || status==null)return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            if(!(decor instanceof FrameLayout))return;
            View found=((FrameLayout)decor).findViewWithTag(DIAGNOSTIC_BUTTON_TAG);
            if(found instanceof TextView)
                ((TextView)found).setText("C");
        } catch(Throwable ignored) { }
    }

    /** The common CELIKOM popup is an offline copy of extension DOM + CSS. */
    private void openBrandedCelikomPanel(Activity activity,TextView button) {
        openBrandedCelikomPanel(activity,button,null);
    }

    private void openBrandedCelikomPanel(Activity activity,TextView button,
            String initialAction) {
        NativeOwnerControlPlane control=ownerControl(activity);
        loadNextTrackManualStop(activity);
        syncCustomerSongState();
        CelikomModeSwitchTrace.record(activity,"PANEL_OPEN",control.enabled(),
            ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
            "BUTTON_STATE_SNAPSHOT");
        // Native panel/entry form performs its own scoped catalogue check.
        // Never invalidate a verified status just for tapping a notification.
        boolean opened=NativeCelikomWebPanel.show(activity,control,
            CURRENT_CUSTOMER_SONG,new NativeCelikomWebPanel.Commands() {
                @Override public void startFromOwnerTap() {
                    // Flush audio-side read evidence only on explicit UI tap.
                    // No disk I/O or playback mutation inside data-source hooks.
                    CelikomModeSwitchTrace.recordSourceEvidenceAtModeTap(
                        activity,MODE_TRANSITION_READ_WITNESS.drainForModeBoundary());
                    CelikomModeSwitchTrace.record(activity,"START_TAP",control.enabled(),
                        ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
                        "EXPLICIT");
                    ownerManualRestartRequested=ownerManualStopped;
                    start();
                }
                @Override public void start() {
                    // Start changes permission for NEW sources only. Existing
                    // player/decoder, MediaPeriod and original position stay intact.
                    setNextTrackManualStop(activity,false);
                    CelikomModeSwitchTrace.record(activity,"START_MODE_APPLIED",control.enabled(),
                        ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
                        ownerManualRestartRequested?"RESTART_PENDING":"NO_RESTART");
                    ownerManualStartSong=null;
                    ownerStartRequiresLogin=false;
                    ownerAutoStartRetryAfterMs=0L;
                    ownerAutoStartStatus=control.enabled()?"ВКЛ":"ПРОВЕРКА";
                    syncCustomerSongState();
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                        "NEXT_TRACK_ONLY_NO_CURRENT_PLAYER_RESELECT");
                    autoStartOwnerIfSession(activity);
                }
                @Override public void stop() {
                    // Flush audio-side read evidence only on explicit UI tap.
                    // No disk I/O or playback mutation inside data-source hooks.
                    CelikomModeSwitchTrace.recordSourceEvidenceAtModeTap(
                        activity,MODE_TRANSITION_READ_WITNESS.drainForModeBoundary());
                    CelikomModeSwitchTrace.record(activity,"STOP_TAP",control.enabled(),
                        ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
                        "EXPLICIT");
                    // Stop cancels any in-flight own-process restart.
                    ownerManualRestartRequested=false;
                    CelikomOwnedRestartRequest.cancel(activity);
                    // Stop wins over pending owner activation and affects the
                    // NEXT FileInfo request, never Yandex Player.stop()/Pause.
                    // An already prepared CELIKOM stream can continue until
                    // the natural next track; do not pretend it became original.
                    setNextTrackManualStop(activity,true);
                    ownerManualStartSong=null;
                    ownerAutoStartInFlight=false;
                    ownerAutoStartRetryAfterMs=0L;
                    synchronized(ownerRestoreLock) {
                        ownerPublisherStartAttempt=null;
                        if(ownerRestoreAttempt!=null) {
                            ownerRestoreAttempt.finished=true;
                            ownerRestoreAttempt=null;
                        }
                        ownerManualRestartTicket=null;
                        ownerManualRestartSession=null;
                        ownerManualRestartTrackId=null;
                        ownerManualRestartSong=null;
                        ownerManualRestartSourceTicket=null;
                        ownerManualStopVerified=false;
                    }
                    control.stop();
                    // A1-478: restore only vendor DTO fields our own signed
                    // FileInfo patcher changed, without touching live Exo.
                    int restored=MODE_TRANSITION_RESPONSE_RESTORE.restoreAtStop();
                    emit("AUDIO_FILEINFO_MODE_REVOKE","OWNER_STOP",
                        restored>0?"PATCHED_DTO_RESTORED":"NO_RETAINED_DTO");
                    CelikomModeSwitchTrace.record(activity,"STOP_CONTROL_COMMITTED",
                        control.enabled(),ownerManualStopped,control.ownerEpoch(),
                        ownerNextTrackIntentGeneration,"NO_CURRENT_PLAYER_RESELECT");
                    ownerAutoStartStatus="ВЫКЛ";
                    syncCustomerSongState();
                    emit("CUSTOMER_PUBLISHER_TRANSPORT","STOP",
                        "NEXT_TRACK_ONLY_PLAYER_UNTOUCHED");
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    // A1-479: revoke prepared CELIKOM sources by terminating
                    // only our OWN verified MAIN process through the same
                    // already proven restart helper used for manual Start.
                    String outcome=CelikomOwnedRestartRequest.requestModeTransition(
                        activity,true,false,false,ownerNextTrackIntentGeneration);
                    CelikomModeSwitchTrace.record(activity,"STOP_RESTART_REQUEST",
                        control.enabled(),ownerManualStopped,control.ownerEpoch(),
                        ownerNextTrackIntentGeneration,outcome);
                    emit("CUSTOMER_PUBLISHER_TRANSPORT","OWN_FOREGROUND_STOP_RESTART",outcome);
                }
                @Override public void restore() {
                    NativeCurrentSong.Snapshot pinnedSnapshot=CURRENT_CUSTOMER_SONG.snapshot();
                    NativePublisherTransport.ReloadTicket reloadTicket=null;
                    NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket=null;
                    Object savedSession=null;
                    boolean alreadyStopped;
                    synchronized(ownerRestoreLock) {
                        if(pinnedSnapshot==null)pinnedSnapshot=ownerManualRestartSong;
                        ownerPublisherStartAttempt=null;
                        if(ownerRestoreAttempt!=null) {
                            ownerRestoreAttempt.finished=true;
                            ownerRestoreAttempt=null;
                        }
                        ownerAutoStartInFlight=false;
                        ownerAutoStartRetryAfterMs=0L;
                        boolean sameSaved=sameCustomerSongSnapshot(
                            pinnedSnapshot,ownerManualRestartSong);
                        alreadyStopped=ownerManualStopVerified&&ownerManualStopped&&sameSaved;
                        if(sameSaved) {
                            reloadTicket=ownerManualRestartTicket;
                            sourceTicket=ownerManualRestartSourceTicket;
                            savedSession=ownerManualRestartSession;
                        }
                    }
                    android.media.session.MediaSession publisher=selectedPublisherMediaSession();
                    if(publisher==null&&savedSession instanceof android.media.session.MediaSession)
                        publisher=(android.media.session.MediaSession)savedSession;
                    ownerManualStopped=true;
                    ownerManualStartSong=null;
                    control.stop();
                    ownerAutoStartStatus="ВОЗВРАТ";
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    if(pinnedSnapshot==null) {
                        ownerAutoStartStatus="ОШИБКА";
                        syncCustomerSongState();
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE","STALE_SNAPSHOT");
                        updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                        return;
                    }
                    final NativeCurrentSong.Snapshot pinned=pinnedSnapshot;
                    if(reloadTicket==null||!reloadTicket.canDispatch())
                        reloadTicket=NativePublisherTransport.prepareRestore(publisher,pinned);
                    if(!reloadTicket.available()||!reloadTicket.canDispatch()
                            ||reloadTicket.callbackName()==null) {
                        ownerAutoStartStatus="ОШИБКА";
                        syncCustomerSongState();
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE_PREPARE",
                            reloadTicket.unavailableReason());
                        Toast.makeText(activity,
                            "Яндекс не разрешает повторную загрузку текущей песни с сохранением позиции",
                            Toast.LENGTH_SHORT).show();
                        updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                        return;
                    }
                    if(!hasPublisherCallbackForSession(
                            publisher,reloadTicket.callbackName())) {
                        ownerAutoStartStatus="ОШИБКА";
                        syncCustomerSongState();
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE_PREPARE",
                            "EXACT_SESSION_CALLBACK_NOT_HOOKED");
                        Toast.makeText(activity,"Не удалось подтвердить обработчик Яндекса",
                            Toast.LENGTH_SHORT).show();
                        updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                        return;
                    }
                    NATIVE_RENDERER_EVIDENCE.refreshLatePublisherTrackIdEvidence();
                    String exactPublisherTrackId=NATIVE_RENDERER_EVIDENCE
                        .currentExactPublisherTrackIdForSource();
                    if(sourceTicket!=null&&(exactPublisherTrackId==null
                            ||!exactPublisherTrackId.equals(sourceTicket.trackId)))
                        sourceTicket=null;
                    if(sourceTicket==null&&exactPublisherTrackId!=null)
                        sourceTicket=NATIVE_RENDERER_EVIDENCE
                            .armFreshPublisherSourceReload(exactPublisherTrackId);
                    if(sourceTicket==null) {
                        ownerAutoStartStatus="ОШИБКА";
                        syncCustomerSongState();
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE_PREPARE",
                            "EXACT_CURRENT_SOURCE_TICKET_UNAVAILABLE");
                        Toast.makeText(activity,"Не удалось подтвердить текущий источник",
                            Toast.LENGTH_SHORT).show();
                        updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                        return;
                    }
                    final android.media.session.MediaSession restoreSession=publisher;
                    final NativePublisherTransport.ReloadTicket restoreTicket=reloadTicket;
                    final NativeRendererStreamEvidence.FreshPublisherSourceTicket
                        restoreSourceTicket=sourceTicket;
                    synchronized(ownerRestoreLock) {
                        ownerManualRestartSong=pinned;
                        ownerManualRestartTicket=null;
                        ownerManualRestartSession=restoreSession;
                        ownerManualRestartTrackId=pinned.id;
                        ownerManualRestartSourceTicket=restoreSourceTicket;
                        ownerManualStopVerified=alreadyStopped;
                    }
                    ownerAutoStartStatus="ВОЗВРАТ";
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    java.util.function.Consumer<String> afterExactStop=stopped->{
                        if(!sameCustomerSongSnapshot(
                                pinned,CURRENT_CUSTOMER_SONG.snapshot())
                                ||!"ВОЗВРАТ".equals(ownerAutoStartStatus))return;
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE_STOP",stopped);
                        if(!ownerPlayerStopDispatched(stopped)) {
                            ownerAutoStartStatus="ОШИБКА";
                            syncCustomerSongState();
                            emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE",
                                "NO_EXACT_ACTIVE_PLAYER_STOP");
                            if(!activity.isFinishing()&&!activity.isDestroyed()) {
                                Toast.makeText(activity,
                                    "Нельзя подтвердить остановку текущего плеера",
                                    Toast.LENGTH_SHORT).show();
                                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                            }
                            return;
                        }
                        synchronized(ownerRestoreLock) {ownerManualStopVerified=true;}
                        PublisherRestoreAttempt attempt=new PublisherRestoreAttempt(
                            pinned,restoreSession,restoreTicket.mediaId(),
                            restoreTicket.callbackName(),restoreSourceTicket,restoreTicket);
                        synchronized(ownerRestoreLock) {
                            ownerRestoreAttempt=attempt;
                        }
                        String reload=restoreTicket.dispatchOnce();
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE_RELOAD",reload);
                        boolean requested="REPREPARE_REQUESTED".equals(reload)
                            ||"PREPARE_AND_PLAY_REQUESTED".equals(reload);
                        if(!requested) {
                            finishPublisherRestoreAttempt(activity,attempt,false,
                                "FRESH_SOURCE_RELOAD_UNAVAILABLE_"+reload);
                            return;
                        }
                        emit("CUSTOMER_PUBLISHER_TRANSPORT","RESTORE",
                            "RELOAD_DISPATCHED_WAITING_FOR_NEW_FILEINFO_AND_SOURCE");
                        schedulePublisherRestoreVerification(activity,attempt,20);
                    };
                    if(alreadyStopped)afterExactStop.accept(
                        "EXACT_ACTIVE_PLAYER_STOP_DISPATCHED");
                    else dispatchExactOwnerPlayerStop(pinned.id,restoreSession,pinned,
                        afterExactStop);
                }
                @Override public void exportDiagnostics() {
                    exportDiagnosticReport(activity,true);
                }
                @Override public void refreshSongStatus() {
                    refreshCustomerSongStatus(false);
                }
                @Override public void forceRefreshSongStatus() {
                    refreshCustomerSongStatus(true);
                }
            },initialAction);
        if(opened&&customerNotification!=null) {
            customerNotification.refreshIfPermissionGranted();
            customerNotification.refresh();
        }
        if(!opened)Toast.makeText(activity,
            "Не удалось открыть панель CELIKOM",Toast.LENGTH_LONG).show();
    }

    /** Snapshot only the selected publisher session; transport rechecks ID/actions. */
    private android.media.session.MediaSession selectedPublisherMediaSession() {
        synchronized(customerMediaSessionLock) {
            Object selected=currentCustomerMediaSession;
            if(selected instanceof android.media.session.MediaSession
                    &&customerActiveMediaSessions.containsKey(selected))
                return (android.media.session.MediaSession)selected;
        }
        return null;
    }

    private void exportDiagnosticReport(Activity activity,boolean serverVerifiedAdmin) {
        if(!serverVerifiedAdmin || activity==null) return;
        try {
            // A1-477: Start kills the old MAIN process; A1-476 persisted its
            // pre-restart observations, but post-restart first reads stayed
            // only in RAM and truncated logcat. Persist them now, on the
            // owner export UI thread, BEFORE the private mode file snapshot.
            // Never do disk I/O, block or modify audio in Exo callbacks.
            CelikomModeSwitchTrace.recordSourceEvidenceAtExport(
                activity,MODE_TRANSITION_READ_WITNESS.drainForModeBoundary());
            emit("DIAGNOSTIC_EXPORT","DOWNLOADS","REQUESTED");
            // Owner can export while a specific My Wave song is still playing.
            // This preserves the exact privacy-safe revision/ID-bound state in
            // the diagnostic without track names, albums or raw IDs.
            NativeCurrentSong.State exportSong=CURRENT_CUSTOMER_SONG.state();
            long exportWaitMs=0L;
            synchronized(customerIdentityTimingLock) {
                if(exportSong.song!=null&&!exportSong.hasPublisherIdentity()
                        &&customerIdentityTimingRevision==exportSong.song.revision
                        &&customerIdentityTimingStartedMs>=0L)
                    exportWaitMs=Math.max(0L,
                        android.os.SystemClock.elapsedRealtime()
                            -customerIdentityTimingStartedMs);
            }
            emitCurrentSongStatusTrace(exportSong,"OWNER_EXPORT_SNAPSHOT",
                exportSong.song==null?"NO_SONG":
                    exportSong.hasPublisherIdentity()?"BOUND":"WAITING",
                exportWaitMs,
                exportSong.song==null?"NO_CURRENT_SNAPSHOT":
                    exportSong.hasPublisherIdentity()
                        ?"EXACT_PUBLISHER_TRACK_ID":"NO_EXACT_PUBLISHER_TRACK_ID");
            emit("DIAGNOSTIC_EXIT_SNAPSHOT","ANDROID","ON_EXPORT");
            capturePreviousProcessExits(activity);
            Uri saved=saveDiagnosticReportToDownloads(activity);
            if(saved!=null) {
                Toast.makeText(activity,
                    "Отчёт сохранён: Загрузки / CELIKOM A1",
                    Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(activity,
                    "Не удалось сохранить отчёт. Попробуй ещё раз.",
                    Toast.LENGTH_LONG).show();
            }
        } catch(Throwable ignored) {
            emit("DIAGNOSTIC_EXPORT","DOWNLOADS","FAILED");
            Toast.makeText(activity,
                "Не удалось сохранить отчёт. Попробуй ещё раз.",
                Toast.LENGTH_LONG).show();
        }
    }

    /** Network-worker bridge into the existing class-backed #120 file store. */
    static boolean materializeNative120OwnerApprovedFile(long generation,
            Object originalTrack,Object originalAlbum,Object originalSource,
            String originalTrackId,String originalAlbumId,
            String originalEditionId,long originalDurationMs,
            pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant grant,
            String ownerSessionId) {
        if(grant==null)return false;
        String status=Native120LiveChildFactory120.downloadApprovedFile(
            generation,originalTrack,originalAlbum,originalSource,
            originalTrackId,originalAlbumId,originalEditionId,originalDurationMs,
            grant.version,grant.approved,grant.entitled,grant.audioUrl,
            grant.expiresAtMs,grant.mimeType,ownerSessionId,
            NATIVE_EARLY_ADMISSION,NATIVE_RENDERER_EVIDENCE);
        emit("AUDIO_MODE0_OWNER_FILE_STORE","WORKER",status);
        return "SEALED_MP3_READY".equals(status);
    }

    /** Explicit owner-only activation in the CELIKOM clone, not stock Yandex. */
    private synchronized NativeOwnerControlPlane ownerControl(Context context) {
        if(nativeOwnerControl==null) {
            nativeOwnerControl=new NativeOwnerControlPlane(context,NATIVE_EARLY_ADMISSION,
                this::recentFileInfoRequestSongRevision);
            NATIVE_EARLY_ADMISSION.setAuthenticatedSourceGrantRequester(
                nativeOwnerControl::requestForCertifiedSource);
            NATIVE_EARLY_ADMISSION.setLimitedBetaGrantRequester(
                nativeOwnerControl::requestForTrackIdBeta);
            STAGE_B_AUDIO.setAuthenticatedPublisherTrackPrefetch(
                nativeOwnerControl::warmFileInfoGrantFromPublisherTrackId);
        }
        return nativeOwnerControl;
    }
    private synchronized void loadNextTrackManualStop(Context context) {
        if(ownerNextTrackStopLoaded||context==null)return;
        ownerNextTrackStopLoaded=true;
        try {
            android.content.SharedPreferences prefs=context.getApplicationContext()
                .getSharedPreferences("celikom_next_track_buttons_v1",Context.MODE_PRIVATE);
            // A1-467: after the rejected v24025590 Start/Stop experiment the
            // same private preference can still contain a persisted manual Stop.
            // Restoring GOLDEN source bytes does NOT reset Android app data.
            // Restore the owner-requested AUTO-ON audio baseline exactly once.
            // This changes only the CELIKOM button preference: no Yandex
            // player/queue/source, credentials or other application data change.
            // Later manual Stop remains persistent across ordinary relaunches.
            if(!prefs.getBoolean("owner_auto_on_reset_24025592",false)) {
                ownerManualStopped=false;
                prefs.edit().putBoolean("manual_stop",false)
                    .putBoolean("owner_auto_on_reset_24025587",true)
                    .putBoolean("owner_auto_on_reset_24025592",true).commit();
            } else {
                ownerManualStopped=prefs.getBoolean("manual_stop",false);
            }
            ownerNextTrackIntentGeneration=Math.max(ownerNextTrackIntentGeneration,
                prefs.getLong("mode_generation",0L));
        } catch(RuntimeException ignored) {
            // In-memory default is enabled; never replay an obsolete v67 preference.
        }
        NativeOwnerControlPlane observed=nativeOwnerControl;
        CelikomModeSwitchTrace.record(context,"PROCESS_MODE_LOADED",
            observed!=null&&observed.enabled(),ownerManualStopped,
            observed==null?-1L:observed.ownerEpoch(),ownerNextTrackIntentGeneration,
            "PRIVATE_PREF");
    }

    private synchronized void setNextTrackManualStop(Context context,boolean stop) {
        loadNextTrackManualStop(context);
        ownerManualStopped=stop;
        ownerNextTrackIntentGeneration++;
        if(context!=null) {
            try {
                context.getApplicationContext()
                    .getSharedPreferences("celikom_next_track_buttons_v1",Context.MODE_PRIVATE)
                    .edit().putBoolean("manual_stop",stop)
                    .putLong("mode_generation",ownerNextTrackIntentGeneration).apply();
            } catch(RuntimeException ignored) {
                // Memory intent still applies in this process.
            }
        }
    }

    /** A1-470: only explicit Start after Stop may restart our OWN MAIN process. */
    private void maybeRestartAfterExplicitManualStart(
            Activity activity,NativeOwnerControlPlane control) {
        if(!ownerManualRestartRequested || ownerManualStopped || control==null
                || !control.enabled())return;
        ownerManualRestartRequested=false; // consume before every side effect
        boolean persisted=false;
        try {
            persisted=activity!=null && activity.getSharedPreferences(
                "celikom_next_track_buttons_v1",Context.MODE_PRIVATE)
                .edit().putBoolean("manual_stop",false)
                    .putLong("mode_generation",ownerNextTrackIntentGeneration).commit();
        } catch(RuntimeException ignored) {
            // Fail closed: never kill MAIN with uncertain saved audio intent.
        }
        if(!persisted) {
            CelikomModeSwitchTrace.record(activity,"RESTART_GATE",control.enabled(),
                ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
                "MODE_PERSIST_FAILED");
            emit("CUSTOMER_PUBLISHER_TRANSPORT","OWN_FOREGROUND_RESTART",
                "MODE_PERSIST_FAILED_NO_RESTART");
            return;
        }
        CelikomModeSwitchTrace.record(activity,"RESTART_GATE",control.enabled(),
            ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,
            "PERSISTED_AND_AUTHORIZED");
        String outcome=CelikomOwnedRestartRequest.requestAfterExplicitAuthorizedStart(
            activity,true,true);
        CelikomModeSwitchTrace.record(activity,"RESTART_REQUEST",control.enabled(),
            ownerManualStopped,control.ownerEpoch(),ownerNextTrackIntentGeneration,outcome);
        emit("CUSTOMER_PUBLISHER_TRANSPORT","OWN_FOREGROUND_RESTART",outcome);
    }

    private synchronized void autoStartOwnerIfSession(Activity activity) {
        if(activity==null || !PACKAGE.equals(activity.getPackageName()))return;
        loadNextTrackManualStop(activity);
        NativeOwnerControlPlane control=ownerControl(activity);
        if(ownerManualStopped) {
            ownerAutoStartStatus="ВЫКЛ";
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            return;
        }
        if(ownerManualLoginInFlight || ownerStartRequiresLogin) {
            ownerManualRestartRequested=false; // login must never replay Start
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            return;
        }
        if(control.needsBootstrapRecheck()) {
            // The one-shot lease restored local permissions BEFORE vendor
            // Application startup; re-check the SAME authorized session on
            // our worker without clearing newly warming FileInfo grants.
            if(ownerAutoStartInFlight)return;
            ownerAutoStartInFlight=true;
            final long intent=ownerNextTrackIntentGeneration;
            ownerAutoStartStatus="ПРОВЕРКА";
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            control.recheckBootstrappedStart(code->{
                synchronized(ExitCallsiteWitness.this) {
                    if(ownerManualStopped || ownerNextTrackIntentGeneration!=intent)
                        return; // newer Stop/Start takes precedence
                    ownerAutoStartInFlight=false;
                    ownerAutoStartStatus="enabled".equals(code)?"ВКЛ":"ОШИБКА";
                    ownerStartRequiresLogin="login_required".equals(code);
                    ownerAutoStartRetryAfterMs="enabled".equals(code)?0L:
                        System.currentTimeMillis()+15000L;
                }
                emit("OWNER_BOOTSTRAP","SERVER_RECHECK",
                    "enabled".equals(code)?"VERIFIED":"REJECTED");
                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            });
            return;
        }
        if(control.enabled()) {
            ownerAutoStartStatus="ВКЛ";
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            emit("MAINLINE_OWNER_AUTO_START","CELIKOM_SESSION","ALREADY_ENABLED");
            // Explicit Stop->Start only; never restart on ordinary resume.
            maybeRestartAfterExplicitManualStart(activity,control);
            return;
        }
        if(!control.hasSession()) {
            ownerManualRestartRequested=false;
            ownerAutoStartStatus="НЕТ СЕССИИ";
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            emit("MAINLINE_OWNER_AUTO_START","CELIKOM_SESSION","NO_SESSION");
            return;
        }
        long now=System.currentTimeMillis();
        if(ownerAutoStartInFlight || now<ownerAutoStartRetryAfterMs) {
            ownerManualRestartRequested=false; // no delayed surprise restarts
            updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            return;
        }
        ownerAutoStartInFlight=true;
        final long nextTrackIntent=ownerNextTrackIntentGeneration;
        ownerAutoStartStatus="ПРОВЕРКА";
        updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
        emit("MAINLINE_OWNER_AUTO_START","CELIKOM_SESSION","START_REQUESTED");
        control.start(code->{
            String status="enabled".equals(code)?"ВКЛ"
                :"login_required".equals(code)?"НЕТ СЕССИИ"
                :"not_entitled".equals(code)?"НЕТ ДОСТУПА"
                :"service_unavailable".equals(code)?"СЕРВЕР"
                :"config_failed".equals(code)?"СБОЙ СЕТИ"
                :"refresh_failed".equals(code)?"СБОЙ СЕССИИ"
                :"activation_failed".equals(code)?"СБОЙ АКТИВАЦИИ"
                :"ОШИБКА";
            synchronized(ExitCallsiteWitness.this) {
                if(ownerManualStopped||ownerNextTrackIntentGeneration!=nextTrackIntent) {
                    emit("MAINLINE_OWNER_AUTO_START","CELIKOM_SESSION",
                        "SUPERSEDED_BY_NEWER_OWNER_INTENT");
                    return;
                }
                ownerAutoStartInFlight=false;
                // A failed refresh may already have rotated the token on the
                // server. Never automatically replay it from an activity resume.
                ownerStartRequiresLogin="login_required".equals(code)
                    || "refresh_failed".equals(code);
                ownerAutoStartStatus=status;
                ownerAutoStartRetryAfterMs="ВКЛ".equals(status)?0L
                    :System.currentTimeMillis()+15000L;
            }
            if("enabled".equals(code)) {
                // Capture the exact user-pinned snapshot before any replay. On
                // automatic owner activation (no manual Start), use the current
                // MediaSession snapshot; without one, do not replay a guessed key.
                NativeCurrentSong.Snapshot manual=ownerManualStartSong;
                NativeCurrentSong.Snapshot currentPin=manual!=null
                    ?manual:CURRENT_CUSTOMER_SONG.snapshot();
                NativeCurrentSong.Snapshot livePin=CURRENT_CUSTOMER_SONG.snapshot();
                boolean savedPinMatches=false;
                if(livePin==null&&manual!=null) {
                    synchronized(ownerRestoreLock) {
                        savedPinMatches=sameCustomerSongSnapshot(manual,ownerManualStartSong)
                            ||sameCustomerSongSnapshot(manual,ownerManualRestartSong);
                    }
                }
                boolean samePinnedTrack=livePin!=null
                    ?sameCustomerSongSnapshot(currentPin,livePin)
                    :savedPinMatches;
                boolean pinCurrent=currentPin!=null && !ownerManualStopped
                    && control.enabled() && samePinnedTrack;
                if(pinCurrent && manual==null) {
                    emitFileInfoCorrelation(currentPin.id,"CURRENT_MEDIASESSION_PIN",
                        "REVISION_"+currentPin.revision);
                    String lateTrackIdStatus=NATIVE_RENDERER_EVIDENCE
                        .refreshLatePublisherTrackIdEvidence();
                    String exactPublisherTrackId=NATIVE_RENDERER_EVIDENCE
                        .currentExactPublisherTrackIdForSource();
                    emitFileInfoCorrelation(currentPin.id,"LATE_SOURCE_TRACK_ID",
                        lateTrackIdStatus);
                    if(exactPublisherTrackId!=null) {
                        int replayed=STAGE_B_AUDIO.prefetchCurrentCreatorKey(
                            exactPublisherTrackId);
                        emit("AUDIO_FCK_CREATOR_PREFETCH","EXACT_CURRENT_SOURCE",
                            replayed>0?"REPLAYED":"NO_MATCHING_CREATOR_KEY");
                    } else {
                        emit("AUDIO_FCK_CREATOR_PREFETCH","EXACT_CURRENT_SOURCE",
                            "NO_EXACT_PUBLISHER_TRACK_ID");
                    }
                } else if(!pinCurrent) {
                    STAGE_B_AUDIO.prefetchCurrentCreatorKey(null);
                    String reason=ownerManualStopped || !control.enabled()
                        ?"OWNER_DISABLED_BEFORE_PREFETCH"
                        :currentPin==null?"NO_CURRENT_SNAPSHOT"
                        :currentSnapshotMismatch(currentPin);
                    emit("AUDIO_FCK_CREATOR_PREFETCH","EXACT_CURRENT_SOURCE",reason);
                }
                // The exact current creator warmup above preserves the accepted
                // automatic audio route; no forced reselect/seek on current song.
            } else {
                ownerManualStartSong=null;
            }
            updateDiagnosticButtonStatus(activity,status);
            if("enabled".equals(code))
                maybeRestartAfterExplicitManualStart(activity,control);
            else ownerManualRestartRequested=false;
            String event="enabled".equals(code)?"ENABLED"
                :"login_required".equals(code)?"LOGIN_REQUIRED"
                :"not_entitled".equals(code)?"NOT_ENTITLED"
                :"service_unavailable".equals(code)?"SERVICE_UNAVAILABLE"
                :"config_failed".equals(code)?"CONFIG_FAILED"
                :"refresh_failed".equals(code)?"REFRESH_FAILED"
                :"activation_failed".equals(code)?"ACTIVATION_FAILED":"FAILED";
            emit("MAINLINE_OWNER_AUTO_START","CELIKOM_SESSION",event);
        });
    }

    /**
     * Resolve a signed grant for the exact publisher TrackID bound to the
     * current original source setter. NativeCurrentSong ID+revision remains
     * only the UI/session pin and must never be used as a publisher TrackID.
     */
    private void requestManualCurrentTrackStart(
            Activity activity,NativeOwnerControlPlane control,
            NativeCurrentSong.Snapshot manual) {
        if(manual==null)return;
        if(ownerManualStopped||!control.enabled()) {
            if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                ownerManualStartSong=null;
            emit("CUSTOMER_PUBLISHER_TRANSPORT","START","OWNER_DISABLED_BEFORE_GRANT_WAIT");
            return;
        }
        NativeCurrentSong.Snapshot livePin=CURRENT_CUSTOMER_SONG.snapshot();
        boolean savedPinMatches=false;
        if(livePin==null) {
            synchronized(ownerRestoreLock) {
                savedPinMatches=sameCustomerSongSnapshot(manual,ownerManualStartSong)
                    ||sameCustomerSongSnapshot(manual,ownerManualRestartSong);
            }
        }
        if((livePin!=null&&!sameCustomerSongSnapshot(manual,livePin))
                ||(livePin==null&&!savedPinMatches)) {
            if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                ownerManualStartSong=null;
            emit("CUSTOMER_PUBLISHER_TRANSPORT","START",currentSnapshotMismatch(manual));
            return;
        }
        emitFileInfoCorrelation(manual.id,"CURRENT_MEDIASESSION_PIN",
            "REVISION_"+manual.revision);
        String lateBeforeWait=NATIVE_RENDERER_EVIDENCE
            .refreshLatePublisherTrackIdEvidence();
        String exactPublisherTrackId=NATIVE_RENDERER_EVIDENCE
            .currentExactPublisherTrackIdForSource();
        emitFileInfoCorrelation(manual.id,"LATE_SOURCE_TRACK_ID",lateBeforeWait);
        if(exactPublisherTrackId==null) {
            if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                ownerManualStartSong=null;
            ownerAutoStartStatus="ОШИБКА";
            emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                "EXACT_PUBLISHER_TRACK_ID_UNAVAILABLE");
            if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            return;
        }
        int prefetched=STAGE_B_AUDIO.prefetchCurrentCreatorKey(exactPublisherTrackId);
        emit("AUDIO_FCK_CREATOR_PREFETCH","MANUAL_START_EXACT_SOURCE",
            prefetched>0?"REPLAYED":"NO_MATCHING_CREATOR_KEY");
        control.whenCurrentTrackAudioReady(exactPublisherTrackId,ready->{
            if(ownerManualStopped||!control.enabled()) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START","OWNER_DISABLED_BEFORE_RESELECT");
                return;
            }
            NativeCurrentSong.Snapshot live=CURRENT_CUSTOMER_SONG.snapshot();
            boolean savedPinStillMatches=false;
            if(live==null) {
                synchronized(ownerRestoreLock) {
                    savedPinStillMatches=sameCustomerSongSnapshot(manual,ownerManualStartSong)
                        ||sameCustomerSongSnapshot(manual,ownerManualRestartSong);
                }
            }
            if((live!=null&&!sameCustomerSongSnapshot(manual,live))
                    ||(live==null&&!savedPinStillMatches)) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START",currentSnapshotMismatch(manual));
                return;
            }
            if(!"grant_ready".equals(ready)) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                ownerAutoStartStatus="ОШИБКА";
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START","CURRENT_GRANT_NOT_READY");
                if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                return;
            }
            NATIVE_RENDERER_EVIDENCE.refreshLatePublisherTrackIdEvidence();
            String callbackPublisherTrackId=NATIVE_RENDERER_EVIDENCE
                .currentExactPublisherTrackIdForSource();
            if(!exactPublisherTrackId.equals(callbackPublisherTrackId)) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                ownerAutoStartStatus="ОШИБКА";
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                    "CURRENT_PUBLISHER_TRACK_ID_CHANGED");
                if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                return;
            }
            NativePublisherTransport.ReloadTicket reloadTicket=null;
            Object reloadSession=null;
            NativeRendererStreamEvidence.FreshPublisherSourceTicket sourceTicket=null;
            synchronized(ownerRestoreLock) {
                if(sameCustomerSongSnapshot(manual,ownerManualRestartSong)) {
                    reloadTicket=ownerManualRestartTicket;
                    reloadSession=ownerManualRestartSession;
                    sourceTicket=ownerManualRestartSourceTicket;
                }
            }
            if(sourceTicket!=null&&!exactPublisherTrackId.equals(sourceTicket.trackId))
                sourceTicket=null;
            if(sourceTicket==null)
                sourceTicket=NATIVE_RENDERER_EVIDENCE
                    .armFreshPublisherSourceReload(exactPublisherTrackId);
            if(reloadSession==null)reloadSession=selectedPublisherMediaSession();
            if(reloadTicket==null||!reloadTicket.canDispatch())
                reloadTicket=NativePublisherTransport.prepareRestore(
                    (android.media.session.MediaSession)reloadSession,manual);
            if(!reloadTicket.available()||!reloadTicket.canDispatch()
                    ||reloadTicket.callbackName()==null
                    ||!hasPublisherCallbackForSession(
                        reloadSession,reloadTicket.callbackName())
                    ||sourceTicket==null) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                String unavailable=reloadTicket.unavailableReason();
                emitFileInfoCorrelation(manual.id,"START_FRESH_RELOAD",
                    "EXACT_RESELECT_UNAVAILABLE_"+unavailable);
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                    "EXACT_RESELECT_UNAVAILABLE_"+unavailable);
                ownerAutoStartStatus="ОШИБКА";
                if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                return;
            }
            String requested=reloadTicket.dispatchOnce();
            emitFileInfoCorrelation(manual.id,"START_FRESH_RELOAD",requested);
            boolean dispatched="REPREPARE_REQUESTED".equals(requested)
                ||"PREPARE_AND_PLAY_REQUESTED".equals(requested);
            if(!dispatched) {
                if(sameCustomerSongSnapshot(ownerManualStartSong,manual))
                    ownerManualStartSong=null;
                emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                    "EXACT_RESELECT_FAILED_"+requested);
                ownerAutoStartStatus="ОШИБКА";
                if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                return;
            }
            PublisherStartAttempt attempt=new PublisherStartAttempt(
                manual,sourceTicket,control,
                (android.media.session.MediaSession)reloadSession,reloadTicket);
            synchronized(ownerRestoreLock) {
                ownerManualStartSong=null;
                ownerManualRestartTicket=null;
                ownerManualRestartSession=null;
                ownerManualRestartTrackId=null;
                ownerManualRestartSong=null;
                ownerManualRestartSourceTicket=null;
                ownerManualStopVerified=false;
                ownerPublisherStartAttempt=attempt;
            }
            ownerAutoStartStatus="ЗАПУСК";
            emit("CUSTOMER_PUBLISHER_TRANSPORT","START",
                "RESELECT_DISPATCHED_WAITING_FOR_APPROVED_FRESH_SOURCE");
            if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed())
                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
            schedulePublisherStartVerification(activity,attempt,20);
        });
    }

    /**
     * The old unconditional TXT overlay has become a compact account control.
     * Only a server-verified administrator sees a diagnostics action. A second
     * independent identity check is mandatory before exporting anything.
     */
    private void showCelikomMenu(Activity activity,TextView button) {
        if(activity==null || activity.isFinishing() || activity.isDestroyed()
                || accountMenuOpening)return;
        NativeOwnerControlPlane control=ownerControl(activity);
        if(!control.hasSession()) {
            showCelikomMenuOptions(activity,button,control,false);
            return;
        }
        accountMenuOpening=true;
        control.checkDiagnosticAccess(decision->{
            accountMenuOpening=false;
            if(activity.isFinishing() || activity.isDestroyed())return;
            showCelikomMenuOptions(activity,button,control,
                "diagnostics_allowed".equals(decision));
        });
    }

    private void showCelikomMenuOptions(Activity activity,TextView button,
            NativeOwnerControlPlane control,boolean verifiedAdmin) {
        java.util.ArrayList<String> actions=new java.util.ArrayList<>();
        if(control.hasSession()) {
            actions.add("Мой аккаунт");
            actions.add("Мой доступ и подписка");
            actions.add("Активировать промокод");
            actions.add("Загрузить свою MP3");
            actions.add("Предложить отсутствующую песню");
            actions.add("Проверить статус версии");
            actions.add("Написать в поддержку");
            actions.add("Мои устройства");
            actions.add("Проверить подключение");
            actions.add("Войти в другой аккаунт");
            actions.add("Выйти из CELIKOM");
        } else {
            actions.add("Войти в CELIKOM");
            actions.add("Создать аккаунт");
            actions.add("Подтвердить email (уже есть код)");
            actions.add("Повторить код подтверждения");
            actions.add("Восстановить пароль");
        }
        if(verifiedAdmin) actions.add("Экспорт диагностики · TXT");
        final String[] items=actions.toArray(new String[0]);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("CELIKOM · аккаунт")
            .setMessage(control.hasSession()
                ?(control.verifiedAccountEmail().isEmpty()?"CELIKOM":control.verifiedAccountEmail())
                    +" · "+ownerAutoStartStatus+". Доступ к подмене проверяется сервером CELIKOM."
                :"Войдите или зарегистрируйтесь по email. Пока доступ не подтверждён, играет оригинальная Яндекс Музыка.")
            .setItems(items,(dialog,which)->{
                if(which<0 || which>=items.length)return;
                String choice=items[which];
                if("Мой аккаунт".equals(choice)) {
                    NativeCustomerScreens.showProfile(activity,control);
                } else if("Мой доступ и подписка".equals(choice)) {
                    NativeCustomerScreens.showAccess(activity,control);
                } else if("Загрузить свою MP3".equals(choice)) {
                    NativeCustomerScreens.showUpload(activity,control,
                        NativeCustomerFilePicker::launch);
                } else if("Проверить статус версии".equals(choice)) {
                    NativeCustomerScreens.showTrackStatus(activity,control);
                } else if("Написать в поддержку".equals(choice)) {
                    NativeCustomerScreens.showSupport(activity,control);
                } else if("Мои устройства".equals(choice)) {
                    NativeCustomerScreens.showSessions(activity,control);
                } else if("Проверить подключение".equals(choice)) {
                    ownerAutoStartRetryAfterMs=0L;
                    autoStartOwnerIfSession(activity);
                } else if("Активировать промокод".equals(choice)) {
                    showCustomerPromo(activity,control);
                } else if("Предложить отсутствующую песню".equals(choice)) {
                    showMissingTrackRequest(activity,control);
                } else if("Войти в CELIKOM".equals(choice)
                        || "Войти в другой аккаунт".equals(choice)) {
                    showOwnerLogin(activity,control,button);
                } else if("Создать аккаунт".equals(choice)) {
                    showOwnerLogin(activity,control,button,true);
                } else if("Подтвердить email (уже есть код)".equals(choice)) {
                    showCustomerVerificationPrompt(activity,control,button);
                } else if("Повторить код подтверждения".equals(choice)) {
                    NativeCustomerScreens.showResendVerification(activity,control,"");
                } else if("Восстановить пароль".equals(choice)) {
                    NativeCustomerScreens.showRecovery(activity,control);
                } else if("Выйти из CELIKOM".equals(choice)) {
                    confirmCustomerLogout(activity,control);
                } else if(verifiedAdmin && "Экспорт диагностики · TXT".equals(choice)) {
                    control.checkDiagnosticAccess(second->{
                        if(activity.isFinishing() || activity.isDestroyed())return;
                        if("diagnostics_allowed".equals(second))
                            exportDiagnosticReport(activity,true);
                        else Toast.makeText(activity,
                            "Диагностика доступна только администраторам",
                            Toast.LENGTH_SHORT).show();
                    });
                }
            })
            .setNegativeButton("Закрыть",null)
            .show();
    }

    private void confirmCustomerLogout(Activity activity,NativeOwnerControlPlane control) {
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Выйти из CELIKOM?")
            .setMessage("Подмена CELIKOM отключится. Оригинальная Яндекс Музыка продолжит работать.")
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Выйти",(d,w)->{
                ownerManualLoginInFlight=false;
                ownerAutoStartInFlight=false;
                ownerStartRequiresLogin=true;
                ownerAutoStartStatus="НЕТ СЕССИИ";
                ownerAutoStartRetryAfterMs=0L;
                control.logout(status->{
                    if(activity.isFinishing() || activity.isDestroyed())return;
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    Toast.makeText(activity,
                        "signed_out".equals(status)?"Вы вышли из CELIKOM"
                        :"Выход на этом устройстве выполнен. Серверный отзыв сессии не подтверждён.",
                        Toast.LENGTH_LONG).show();
                });
            }).show();
    }

    private void showCustomerVerificationPrompt(Activity activity,
            NativeOwnerControlPlane control,TextView button) {
        android.widget.EditText address=new android.widget.EditText(activity);
        address.setHint("Email CELIKOM");
        address.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            |android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Подтвердить email CELIKOM")
            .setView(address)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Продолжить",(dialog,which)->{
                String email=address.getText().toString().trim();
                if(!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                    Toast.makeText(activity,"Проверьте email",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                showOwnerVerification(activity,control,button,email);
            }).show();
    }

    /** Current grant source; never starts the trial or grants entitlement. */
    private void showCustomerAccess(Activity activity,NativeOwnerControlPlane control) {
        control.checkCustomerAccess(status->{
            if(activity.isFinishing() || activity.isDestroyed())return;
            String text="promo_lifetime".equals(status)
                ?"Доступ по промокоду: навсегда"
                :"promo_active".equals(status)
                ?"Доступ по промокоду активен"
                :"subscription_active".equals(status)
                ?"Подписка активна"
                :"trial_active".equals(status)
                ?"Пробный период активен"
                :"trial_not_started".equals(status)
                ?"Пробный период ещё не начался"
                :"trial_inactive".equals(status)
                ?"Пробный период завершён"
                :"email_unverified".equals(status)
                ?"Подтвердите email"
                :"service_incident".equals(status)
                ?"Временный сбой сервиса"
                :"access_denied".equals(status)
                ?"Сейчас нет действующего доступа"
                :"login_required".equals(status)
                ?"Войдите в CELIKOM"
                :"Не удалось проверить доступ, попробуйте позже";
            new android.app.AlertDialog.Builder(activity)
                .setTitle("Мой доступ · CELIKOM")
                .setMessage(text)
                .setPositiveButton("ОК",null)
                .show();
        });
    }

    /** Customer promotion belongs to the existing signed-in account. */
    private void showCustomerPromo(Activity activity,NativeOwnerControlPlane control) {
        android.widget.EditText code=new android.widget.EditText(activity);
        code.setHint("Промокод");
        code.setSingleLine(true);
        code.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Промокод CELIKOM")
            .setMessage("Промокод проверяется сервером. Доступ и срок действия определяются вашим аккаунтом.")
            .setView(code)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Активировать",(dialog,which)->{
                control.redeemPromo(code.getText().toString(),status->{
                    if(activity.isFinishing() || activity.isDestroyed())return;
                    String message="promo_activated".equals(status)
                        ?"Промокод активирован"
                        :"promo_existing".equals(status)
                        ?"Промокод уже активирован"
                        :"promo_revoked".equals(status)
                        ?"Промокод отозван"
                        :"invalid_promo".equals(status)
                        ?"Проверьте код промокода"
                        :"login_required".equals(status)
                        ?"Войдите в аккаунт CELIKOM"
                        :"Не удалось активировать промокод";
                    Toast.makeText(activity,message,Toast.LENGTH_LONG).show();
                    if("promo_activated".equals(status)
                            || "promo_existing".equals(status)) {
                        ownerAutoStartRetryAfterMs=0L;
                        autoStartOwnerIfSession(activity);
                    }
                });
            }).show();
    }

    /** Separate request for a missing Yandex song; audio upload is not here. */
    private void showMissingTrackRequest(Activity activity,
            NativeOwnerControlPlane control) {
        android.widget.LinearLayout fields=new android.widget.LinearLayout(activity);
        fields.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad=diagnosticDp(activity,16);
        fields.setPadding(pad,pad,pad,0);
        android.widget.EditText track=new android.widget.EditText(activity);
        track.setHint("Ссылка Яндекс Музыки или Track ID");
        track.setSingleLine(true);
        track.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        android.widget.EditText artist=new android.widget.EditText(activity);
        artist.setHint("Исполнитель (необязательно)");
        artist.setSingleLine(true);
        android.widget.EditText title=new android.widget.EditText(activity);
        title.setHint("Название (необязательно)");
        title.setSingleLine(true);
        fields.addView(track);
        fields.addView(artist);
        fields.addView(title);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Предложить песню")
            .setMessage("Укажите ссылку на оригинальную песню или точный Track ID. "
                +"Заявка отправится в общую очередь CELIKOM на рассмотрение.")
            .setView(fields)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Отправить",(dialog,which)->{
                control.requestTrack(track.getText().toString(),
                    artist.getText().toString(),title.getText().toString(),status->{
                        if(activity.isFinishing() || activity.isDestroyed())return;
                        Toast.makeText(activity,
                            "track_request_submitted".equals(status)
                                ?"Заявка на песню отправлена"
                                :"invalid_track_request".equals(status)
                                ?"Проверьте ссылку и данные песни"
                                :"login_required".equals(status)
                                ?"Войдите в CELIKOM"
                                :"Не удалось отправить заявку",
                            Toast.LENGTH_LONG).show();
                    });
            }).show();
    }

    private void showOwnerRecovery(Activity activity,TextView button) {
        if(activity.isFinishing() || activity.isDestroyed())return;
        if(ownerAutoStartInFlight || ownerManualLoginInFlight) {
            Toast.makeText(activity,"Проверка CELIKOM уже выполняется",Toast.LENGTH_SHORT).show();
            return;
        }
        NativeOwnerControlPlane control=ownerControl(activity);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("CELIKOM")
            .setMessage(ownerStartRequiresLogin
                ?"Сессия не подтверждена. Войди снова в CELIKOM."
                :"Можно повторить проверку CELIKOM или войти заново.")
            .setNegativeButton("Отмена",null)
            .setNeutralButton("Проверить",(dialog,which)->{
                if(ownerStartRequiresLogin || !control.hasSession())
                    showOwnerLogin(activity,control,button);
                else {
                    ownerAutoStartRetryAfterMs=0L;
                    autoStartOwnerIfSession(activity);
                }
            })
            .setPositiveButton("Войти",(dialog,which)->showOwnerLogin(activity,control,button))
            .show();
    }

    private void activateOwnerAudio(Activity activity,
            NativeOwnerControlPlane control,TextView button) {
        ownerManualStopped=false;
        ownerStartRequiresLogin=false;
        ownerAutoStartRetryAfterMs=0L;
        autoStartOwnerIfSession(activity);
    }
    private void showOwnerLogin(Activity activity,
            NativeOwnerControlPlane control,TextView button) {
        showOwnerLogin(activity,control,button,false);
    }

    private void showOwnerLogin(Activity activity,
            NativeOwnerControlPlane control,TextView button,boolean registering) {
        android.widget.LinearLayout fields=new android.widget.LinearLayout(activity);
        fields.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad=diagnosticDp(activity,16);
        fields.setPadding(pad,pad,pad,0);
        android.widget.EditText email=new android.widget.EditText(activity);
        email.setHint("Email CELIKOM");
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        android.widget.EditText password=new android.widget.EditText(activity);
        password.setHint("Пароль CELIKOM");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextView hint=new TextView(activity);
        hint.setText(registering
            ?"Создайте аккаунт CELIKOM. Пароль — минимум 12 символов; подтверждение придёт на почту."
            :"Используется только учётная запись CELIKOM. Данные Яндекса не используются.");
        hint.setTextSize(12.0f);
        fields.addView(hint);
        fields.addView(email);
        fields.addView(password);
        new android.app.AlertDialog.Builder(activity)
            .setTitle(registering?"Регистрация CELIKOM":"Войти в CELIKOM")
            .setView(fields)
            .setNegativeButton("Отмена",null)
            .setPositiveButton(registering?"Зарегистрироваться":"Войти",(dialog,which)->{
                String address=email.getText().toString();
                String secret=password.getText().toString();
                password.setText("");
                if(ownerAutoStartInFlight || ownerManualLoginInFlight)return;
                ownerManualLoginInFlight=true;
                ownerStartRequiresLogin=true;
                ownerAutoStartStatus="ВХОД";
                updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                NativeOwnerControlPlane.Status result=code->{
                    ownerManualLoginInFlight=false;
                    ownerAutoStartStatus="НЕТ СЕССИИ";
                    if("signed_in".equals(code)) {
                        ownerStartRequiresLogin=false;
                        ownerAutoStartRetryAfterMs=0L;
                    }
                    if(activity.isFinishing() || activity.isDestroyed())return;
                    updateDiagnosticButtonStatus(activity,ownerAutoStartStatus);
                    if("signed_in".equals(code))
                        activateOwnerAudio(activity,control,button);
                    else if("verification_required".equals(code))
                        showOwnerVerification(activity,control,button,address);
                    else Toast.makeText(activity,
                        registering?"Не удалось зарегистрироваться":"Не удалось войти в CELIKOM",
                        Toast.LENGTH_SHORT).show();
                };
                if(registering)control.register(address,secret,result);
                else control.login(address,secret,result);
            }).show();
    }
    private void showOwnerVerification(Activity activity,
            NativeOwnerControlPlane control,TextView button,String address) {
        android.widget.EditText code=new android.widget.EditText(activity);
        code.setHint("Код из письма");
        code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Подтверждение CELIKOM")
            .setView(code)
            .setNegativeButton("Отмена",null)
            .setNeutralButton("Повторить код",(dialog,which)->
                NativeCustomerScreens.showResendVerification(activity,control,address))
            .setPositiveButton("Подтвердить",(dialog,which)->{
                if(ownerAutoStartInFlight || ownerManualLoginInFlight)return;
                ownerManualLoginInFlight=true;
                control.verify(address,code.getText().toString(),status->{
                    ownerManualLoginInFlight=false;
                    if("signed_in".equals(status)) {
                        ownerStartRequiresLogin=false;
                        ownerAutoStartRetryAfterMs=0L;
                    }
                    if(activity.isFinishing() || activity.isDestroyed())return;
                    if("signed_in".equals(status))
                        activateOwnerAudio(activity,control,button);
                    else Toast.makeText(activity,
                        "Не удалось подтвердить CELIKOM",Toast.LENGTH_SHORT).show();
                });
            }).show();
    }

    private Uri saveDiagnosticReportToDownloads(Context context) throws IOException {
        if (context == null || Build.VERSION.SDK_INT < 29) return null;
        if (!MAINLINE_DIAGNOSTIC_SESSION.hasEvents()) {
            emit("DIAGNOSTIC_EXPORT", "SESSION_BUFFER", "MISSING");
            return null;
        }
        ContentResolver resolver = context.getContentResolver();
        String displayName = "CELIKOM-A1-Diagnostics-" +
            System.currentTimeMillis() + ".txt";
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
            Environment.DIRECTORY_DOWNLOADS + "/CELIKOM A1");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (target == null) throw new IOException("DOWNLOAD_INSERT_FAILED");
        boolean complete = false;
        try {
            try (OutputStream output = resolver.openOutputStream(target, "w")) {
                if (output == null) throw new IOException("DOWNLOAD_STREAM_UNAVAILABLE");
                MAINLINE_DIAGNOSTIC_SESSION.writeTo(output,"MAIN");
                output.write((currentPeriodSourceIdCoverageLine()+"\n")
                    .getBytes(StandardCharsets.UTF_8));
                output.write((a1513IdbReadOnlyCoverageLine()+"\n")
                    .getBytes(StandardCharsets.UTF_8));
                // A1-530 has its own bounded retained section; unaffected by
                // the main session tail or priority log eviction.
                A1530IdBSessionAudit.writeTo(output);
                writeA1512CriticalArchive(output);
                NativeA1481ForensicJournal.export(context,output);
                output.write(("event=MODE_SWITCH_DURABLE_SECTION;origin=OWN_PRIVATE_FILE;"
                    + "error=BEGIN;thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                DiagnosticFileSnapshot.read(new File(context.getFilesDir(),
                    CelikomModeSwitchTrace.FILE_NAME),128*1024)
                    .write(output,DiagnosticFileSnapshot.Section.MODE);
                output.write(("event=MODE_SWITCH_DURABLE_SECTION;origin=OWN_PRIVATE_FILE;"
                    + "error=END;thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=DIAGNOSTIC_EXPORT_QUALITY;origin=MAIN_PROCESS_LOCAL;"
                    + "error=WRITE_FAILURES_" + diagnosticWriteFailures.get()
                    + "_CONTEXT_BUFFERED_" + PENDING_DIAGNOSTIC_EVENTS.bufferedCount()
                    + "_CONTEXT_MISSING_" + PENDING_DIAGNOSTIC_EVENTS.droppedCount()
                    + "_CONTEXT_PENDING_" + PENDING_DIAGNOSTIC_EVENTS.pendingCount()
                    + "_FILTERED_" + diagnosticFiltered.get()
                    + ";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                // Keep the exact current build marker in the explicit owner export.
                output.write(("event=DIAGNOSTIC_BUILD;origin="+DIAGNOSTIC_BUILD
                    +";error=ACTIVE;thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=DIAGNOSTIC_BASELINE;origin=MAINLINE_1"
                    +";error=OWNER_ACCEPTED_SOURCE_3BE79DA;thread=OTHER\n")
                    .getBytes(StandardCharsets.UTF_8));
                // Preserve startup hook status explicitly even if the bounded
                // session later reports a dropped middle segment.
                output.write(("event=AUDIO_FCK_RESPONSE_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckResponseConstructorHookReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_PARSE_RESPONSE_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckOkHttpParseResponseHookReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckOkHttpCallFactoryHookReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_RETROFIT_CALL_HOOKS;origin=EXPORT_SUMMARY;error="
                    +(!fckRetrofitEnqueueHookedMethods.isEmpty() || !fckRetrofitExecuteHookedMethods.isEmpty()
                        ?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_OKHTTP_RESPONSE_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckOkHttpResponseHookReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int okHttpCallCount=fckOkHttpCallFactoryEvents.get();
                output.write(("event=AUDIO_FCK_OKHTTP_CALL_CAPTURE_COUNT;origin=EXPORT_SUMMARY;error="
                    +(okHttpCallCount==0?"NONE":okHttpCallCount==1?"ONE":okHttpCallCount<10?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int okHttpResponseCount=fckOkHttpResponseLinkEvents.get();
                output.write(("event=AUDIO_FCK_OKHTTP_RESPONSE_LINK_COUNT;origin=EXPORT_SUMMARY;error="
                    +(okHttpResponseCount==0?"NONE":okHttpResponseCount==1?"ONE":okHttpResponseCount<10?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_RESPONSE_BODY_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckResponseBodyGetterHookReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int bodyGetterCalls=fckResponseBodyGetterCalls.get();
                output.write(("event=AUDIO_FCK_RESPONSE_BODY_GETTER_CALLS;origin=EXPORT_SUMMARY;error="
                    +(bodyGetterCalls==0?"NONE":bodyGetterCalls==1?"ONE":bodyGetterCalls<10?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int parseResponseCalls=fckOkHttpParseResponseCalls.get();
                output.write(("event=AUDIO_FCK_PARSE_RESPONSE_CALLS;origin=EXPORT_SUMMARY;error="
                    +(parseResponseCalls==0?"NONE":parseResponseCalls==1?"ONE":parseResponseCalls<10?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int responseEventCount=fckFileInfoResponseEvents.get();
                output.write(("event=AUDIO_FCK_RESPONSE_OBSERVATIONS;origin=EXPORT_SUMMARY;error="
                    +(responseEventCount==0?"NONE":responseEventCount<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int replacementCount=fckFileInfoReplacementEvents.get();
                output.write(("event=AUDIO_FCK_FILEINFO_REPLACEMENT;origin=EXPORT_SUMMARY;error="
                    +(replacementCount==0?"NONE":replacementCount<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_CIPHER_HOOK;origin=EXPORT_SUMMARY;error="
                    +(fckCipherHooksReady?"REGISTERED":"NOT_REGISTERED")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int cipherCalls=fckCipherPassThroughCalls.get();
                output.write(("event=AUDIO_FCK_CIPHER_PASSTHROUGH;origin=EXPORT_SUMMARY;error="
                    +(cipherCalls==0?"NONE":cipherCalls<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int markerInits=fckCipherMarkerInitEvents.get();
                output.write(("event=AUDIO_FCK_CIPHER_MARKER_INIT;origin=EXPORT_SUMMARY;error="
                    +(markerInits==0?"NONE":markerInits<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int replacementMisses=fckFileInfoReplacementMisses.get();
                output.write(("event=AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES;origin=EXPORT_SUMMARY;error="
                    +(replacementMisses==0?"NONE":replacementMisses<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                int unsupportedCipherCalls=fckCipherUnsupportedCalls.get();
                output.write(("event=AUDIO_FCK_CIPHER_UNSUPPORTED;origin=EXPORT_SUMMARY;error="
                    +(unsupportedCipherCalls==0?"NONE":unsupportedCipherCalls<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_CIPHER_INIT_HOOKS;origin=EXPORT_SUMMARY;error="
                    +fckCipherInitHooksRegistered.get()+";thread=OTHER\n")
                    .getBytes(StandardCharsets.UTF_8));
                output.write(("event=AUDIO_FCK_CIPHER_TRANSFORM_HOOKS;origin=EXPORT_SUMMARY;error="
                    +fckCipherTransformHooksRegistered.get()+";thread=OTHER\n")
                    .getBytes(StandardCharsets.UTF_8));
                int appExceptionCount=musicMetricaExceptions.get();
                output.write(("event=METRICA_EXCEPTION_SUMMARY;origin=MUSIC_APP;error="
                    +(appExceptionCount==0?"NONE":appExceptionCount<=8?"FEW":"MANY")
                    +";thread=OTHER\n").getBytes(StandardCharsets.UTF_8));
                // These counters describe legacy source-first experiments only;
                // MAINLINE-1 playback is independently correlated below.
                for (String summary : NativeTrackIdBetaPolicy.diagnosticSummary()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : FILEINFO_CORRELATION.summaryLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : MAINLINE_AUDIT.summaryLines(SOURCE_FIRST_BATCH_READ_ONLY)) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : NativeTrackIdBetaPolicy.orderedDiagnosticSummary()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : NativeTrackIdBetaPolicy.proxyShapeSummary()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : STAGE_B_AUDIO.exportLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : NATIVE_RENDERER_EVIDENCE.exportLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : NATIVE_EARLY_ADMISSION.exportLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                // Owner-only export: one bounded, selection-scoped 2010 batch.
                for (String summary : NATIVE_EARLY_ADMISSION.sourceBatchTrace().exportLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                for (String summary : OWNER_ALT_PCM.diagnosticLines()) {
                    output.write(summary.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                }
                // The :passport process has its own private bounded log: no
                // cross-process file writes/locks and no account data collected.
                File passport = new File(context.getFilesDir(), PASSPORT_DIAGNOSTIC_FILE);
                output.write(("\nevent=PASSPORT_LOG_SECTION;origin=CLONE_PASSPORT;"
                    + "error=START;thread=MAIN\n").getBytes(StandardCharsets.UTF_8));
                DiagnosticFileSnapshot passportSnapshot = DiagnosticFileSnapshot.read(
                    passport, 128 * 1024);
                passportSnapshot.write(output, DiagnosticFileSnapshot.Section.PASSPORT);
                output.write(("event=DIAGNOSTIC_EXPORT_QUALITY;origin=PASSPORT_PROCESS_LOCAL;"
                    + "error=COUNTERS_NOT_OBSERVED;thread=OTHER\n")
                    .getBytes(StandardCharsets.UTF_8));
                // Include #170gpr read-only observer counters in this same owner TXT.
                // No sidecar, logcat export or second app is required.
                try {
                    for (String summary : pro.celikom.yandex.nativehooklab.NativeHookEntry.diagnosticSummary()) {
                        if (summary != null && summary.length() <= 2048) {
                            output.write(summary.getBytes(StandardCharsets.UTF_8));
                            output.write('\n');
                        }
                    }
                } catch (Throwable ignored) {
                    output.write("event=NATIVE_170GPR_OBSERVER;origin=EXPORT;error=SUMMARY_UNAVAILABLE;thread=OTHER\n".getBytes(StandardCharsets.UTF_8));
                }
                output.flush();
            }
            ContentValues ready = new ContentValues();
            ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(target, ready, null, null);
            complete = true;
            return target;
        } finally {
            if (!complete) {
                try { resolver.delete(target, null, null); }
                catch (Throwable ignored) { }
            }
        }
    }

    private static String diagnosticLongToken(long value) {
        if(value==Long.MIN_VALUE)return "UNKNOWN";
        return value<0L?"NEG_"+Long.toString(-value):Long.toString(value);
    }

    private static String safeDiagnosticToken(String value) {
        if (value == null) return "UNKNOWN";
        String clean = value.replaceAll("[^A-Z0-9_]", "_");
        if (clean.length() > 64) clean = clean.substring(0, 64);
        return clean.isEmpty() ? "UNKNOWN" : clean;
    }

    private static void activateDiagnosticContext(Context context) {
        if (context == null) return;
        diagnosticContext = context;
        if(diagnosticSessionStarted.compareAndSet(false,true)
                && !isPassportProcess()) {
            FILEINFO_CORRELATION.beginDiagnosticSession();
            MAINLINE_DIAGNOSTIC_SESSION.start();
        }
        // activate() is synchronized with append(): events emitted during the
        // handoff are either drained here in order or written directly after it.
        PENDING_DIAGNOSTIC_EVENTS.activate(
            line -> appendLocalDiagnosticEventNow(context, line));
    }

    private static void appendLocalDiagnosticEvent(String line) {
        if (line == null) return;
        PENDING_DIAGNOSTIC_EVENTS.append(line);
    }

    private static void appendLocalDiagnosticEventNow(Context context, String line) {
        if (context == null || line == null) return;
        if(!isPassportProcess()) {
            MAINLINE_DIAGNOSTIC_SESSION.append(line);
            return;
        }
        try {
            synchronized (DIAGNOSTIC_FILE_LOCK) {
                File file = new File(context.getFilesDir(), PASSPORT_DIAGNOSTIC_FILE);
                if (file.exists() && file.length() > MAX_DIAGNOSTIC_FILE_BYTES)
                    DiagnosticFileSnapshot.rotate(file, 32 * 1024);
                try (FileOutputStream output = new FileOutputStream(file, true)) {
                    output.write(line.getBytes(StandardCharsets.UTF_8));
                    output.write('\n');
                    output.flush();
                }
            }
        } catch (Throwable ignored) {
            diagnosticWriteFailures.incrementAndGet();
        }
    }

    private static String currentSnapshotMismatch(NativeCurrentSong.Snapshot pinned) {
        NativeCurrentSong.Snapshot current=CURRENT_CUSTOMER_SONG.snapshot();
        if(current==null)return "CURRENT_SNAPSHOT_MISSING";
        if(pinned==null)return "NO_PINNED_SNAPSHOT";
        if(!pinned.id.equals(current.id))return "CURRENT_TRACK_ID_CHANGED";
        if(pinned.revision!=current.revision)return "CURRENT_SNAPSHOT_REVISION_CHANGED";
        return "CURRENT_SNAPSHOT_CHANGED";
    }

    static void emitFileInfoCorrelation(String trackId,String stage,String outcome) {
        FileInfoPlaybackCorrelation.Binding binding =
            FILEINFO_CORRELATION.beginTrack(trackId);
        if("NEW".equals(binding.status))
            emitPlaybackCorrelation(binding.correlationId,
                "CORRELATION_GENERATION","NEW_CORRELATION_GENERATION");
        emitPlaybackCorrelation(binding.correlationId,stage,outcome);
    }

    private static void emitPlaybackCorrelation(String correlationId,
            String stage,String outcome) {
        try { MAINLINE_AUDIT.playback(stage,outcome,correlationId!=null); }
        catch(Throwable ignored) { }
        long sequence=FILEINFO_CORRELATION.recordEvent(correlationId,stage);
        long elapsed=FILEINFO_CORRELATION.elapsedRealtimeMs();
        String thread="OTHER";
        try {
            if(Looper.getMainLooper()!=null
                    && Thread.currentThread()==Looper.getMainLooper().getThread())
                thread="MAIN";
        } catch(Throwable ignored) { }
        String line="event=MAINLINE_PLAYBACK_TRACE;corr="
            +safeDiagnosticToken(correlationId==null?"UNBOUND":correlationId)
            +";seq="+(sequence<0L?"UNKNOWN":Long.toString(sequence))
            +";elapsed_ms="+elapsed
            +";stage="+safeDiagnosticToken(stage)
            +";outcome="+safeDiagnosticToken(outcome)+";thread="+thread;
        // A1-471: read-only, lock-free state on selected audio decisions.
        // Never consult disk, block, mutate an audio grant or change a player.
        if("DTO_PATCH".equals(stage)||"FILEINFO_GRANT".equals(stage)
                ||"FILEINFO_REQUEST".equals(stage)||"GRANT_CACHE".equals(stage)
                ||"PREFETCH".equals(stage)) {
            NativeOwnerControlPlane observed=nativeOwnerControl;
            line+=";owner_enabled="+(observed!=null&&observed.enabled()?"YES":"NO")
                +";owner_epoch="+(observed==null?-1L:observed.ownerEpoch());
        }
        Log.i(TAG,line);
        appendLocalDiagnosticEvent(line);
    }

    // UI-only boolean visibility trace; never logs a role token/account.
    static void emitA1481AdminDisplay(boolean visible,String reason) {
        String safe=reason==null?"UNKNOWN":reason.replaceAll("[^A-Z_]","_");
        emit("A1_481_ADMIN_UI",visible?"BUTTON_VISIBLE":"BUTTON_HIDDEN",safe);
    }

    private static void emit(String event, String origin, String error) {
        String process = Application.getProcessName();
        if (!PACKAGE.equals(process) && !PASSPORT_PROCESS.equals(process)) return;
        String thread = "OTHER";
        try {
            if (Looper.getMainLooper() != null &&
                    Thread.currentThread() == Looper.getMainLooper().getThread())
                thread = "MAIN";
        } catch (Throwable ignored) { }
        // Entire message is finite enums; never stringifies a Throwable.
        String line = "event=" + safeDiagnosticToken(event) +
            ";origin=" + safeDiagnosticToken(origin) +
            ";error=" + safeDiagnosticToken(error) + ";thread=" + thread;
        Log.i(TAG, line);
        // Keep readAt hot-path instrumentation memory-light: audio-read events
        // remain in logcat but are not synchronously written to flash storage.
        if (!"MEDIA_DS_READ".equals(event) &&
                !"MEDIA_DS_SOURCE".equals(event) &&
                !"MEDIA_DS_EXTRACTOR_LINK".equals(event) &&
                !"MEDIA_EXTRACTOR_SOURCE".equals(event))
            appendLocalDiagnosticEvent(line);
        else diagnosticFiltered.incrementAndGet();
    }
}
