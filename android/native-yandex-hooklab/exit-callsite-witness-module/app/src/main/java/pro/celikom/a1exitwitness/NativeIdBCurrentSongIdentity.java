package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.Objects;

/**
 * Binds a server-status lookup to a current ID-B already proven by the
 * A1-512 same-read Source/DataSource join and the exact A1-513 MediaItem join.
 *
 * This class never derives an ID from display/session metadata, title,
 * artist, or a neighbouring item.
 */
final class NativeIdBCurrentSongIdentity {
    interface Resolver {
        Proof capture(NativeCurrentSong.State state);
        boolean isCurrent(Proof proof, NativeCurrentSong.State state);
        default Proof captureForSubmission(NativeCurrentSong.State state) {
            return capture(state);
        }
    }

    static final class Proof {
        final String id;
        final long revision;
        final long ownerEpoch;
        final long setterEpoch;
        final WeakReference<NativeCurrentSong.Snapshot> snapshot;
        final WeakReference<Object> period;
        final WeakReference<Object> source;
        final WeakReference<Object> track;
        final WeakReference<Object> wrapper;
        final WeakReference<Object> album;
        final WeakReference<Object> mediaItem;
        final WeakReference<Object> dataSource;

        Proof(String id,NativeCurrentSong.Snapshot snapshot,long revision,long ownerEpoch,
                Object period,Object source,Object track,Object wrapper,Object album,
                Object mediaItem,Object dataSource,long setterEpoch) {
            if(!isExactId(id)||snapshot==null||period==null||source==null
                    ||track==null||wrapper==null||album==null||mediaItem==null
                    ||dataSource==null||revision<0L||ownerEpoch<0L||setterEpoch<0L)
                throw new IllegalArgumentException("incomplete exact ID-B proof");
            this.id=id;
            this.snapshot=new WeakReference<>(snapshot);
            this.revision=revision;
            this.ownerEpoch=ownerEpoch;
            this.period=new WeakReference<>(period);
            this.source=new WeakReference<>(source);
            this.track=new WeakReference<>(track);
            this.wrapper=new WeakReference<>(wrapper);
            this.album=new WeakReference<>(album);
            this.mediaItem=new WeakReference<>(mediaItem);
            this.dataSource=new WeakReference<>(dataSource);
            this.setterEpoch=setterEpoch;
        }

        boolean matches(NativeCurrentSong.State state) {
            return state!=null&&state.signedIn&&state.song!=null
                    &&state.revision==revision&&state.song.revision==revision
                    &&state.ownerEpoch==ownerEpoch&&state.song==snapshot.get()
                    &&period.get()!=null&&source.get()!=null&&track.get()!=null
                    &&wrapper.get()!=null&&album.get()!=null&&dataSource.get()!=null;
        }

        boolean sameProof(Proof other) {
            if(other==null)return false;
            NativeCurrentSong.Snapshot thisSnapshot=snapshot.get();
            NativeCurrentSong.Snapshot otherSnapshot=other.snapshot.get();
            Object thisPeriod=period.get(),otherPeriod=other.period.get();
            Object thisSource=source.get(),otherSource=other.source.get();
            Object thisTrack=track.get(),otherTrack=other.track.get();
            Object thisWrapper=wrapper.get(),otherWrapper=other.wrapper.get();
            Object thisAlbum=album.get(),otherAlbum=other.album.get();
            Object thisMediaItem=mediaItem.get(),otherMediaItem=other.mediaItem.get();
            Object thisDataSource=dataSource.get(),otherDataSource=other.dataSource.get();
            boolean sameMediaItem=thisMediaItem==null||otherMediaItem==null
                    ||thisMediaItem==otherMediaItem;
            return thisSnapshot!=null&&otherSnapshot!=null&&thisPeriod!=null&&otherPeriod!=null
                    &&thisSource!=null&&otherSource!=null&&thisTrack!=null&&otherTrack!=null
                    &&thisWrapper!=null&&otherWrapper!=null&&thisAlbum!=null&&otherAlbum!=null
                    &&thisDataSource!=null&&otherDataSource!=null&&sameMediaItem
                    &&id.equals(other.id)&&revision==other.revision
                    &&ownerEpoch==other.ownerEpoch&&setterEpoch==other.setterEpoch
                    &&thisSnapshot==otherSnapshot&&thisPeriod==otherPeriod
                    &&thisSource==otherSource&&thisTrack==otherTrack
                    &&thisWrapper==otherWrapper&&thisAlbum==otherAlbum
                    &&thisDataSource==otherDataSource;
        }
    }

    static final class Submission {
        final NativeCurrentSong.Snapshot snapshot;
        final long revision;
        final long ownerEpoch;
        final String accountScope;
        final long startedAtElapsedMs;
        Proof proof;
        boolean resolved;
        boolean finished;

        Submission(NativeCurrentSong.State state,String accountScope,long startedAtElapsedMs) {
            this.snapshot=state.song;
            this.revision=state.revision;
            this.ownerEpoch=state.ownerEpoch;
            this.accountScope=accountScope;
            this.startedAtElapsedMs=startedAtElapsedMs;
        }

        boolean matches(NativeCurrentSong.State state,String scope) {
            return !finished&&state!=null&&state.signedIn&&state.song==snapshot
                    &&state.revision==revision&&state.song.revision==revision
                    &&state.ownerEpoch==ownerEpoch&&Objects.equals(accountScope,scope);
        }
    }

    private static final long RETRY_INTERVAL_MS=1000L;
    private final Resolver resolver;
    private Proof proof;
    private String accountScope;
    private long retryAtMs;
    private int activeSubmissions;

    NativeIdBCurrentSongIdentity(Resolver resolver) {
        if(resolver==null)throw new IllegalArgumentException("resolver");
        this.resolver=resolver;
    }

    synchronized String currentId(NativeCurrentSong.State state,String scope,long nowElapsedMs) {
        if(scope==null||scope.isEmpty()||state==null||!state.signedIn||state.song==null
                ||state.revision!=state.song.revision||state.ownerEpoch<0L) {
            clearLocked();
            return null;
        }
        if(!Objects.equals(accountScope,scope)) {
            proof=null;
            retryAtMs=0L;
            accountScope=scope;
        }
        if(proof!=null) {
            if(proof.matches(state)&&safeIsCurrent(proof,state))return proof.id;
            proof=null;
            retryAtMs=0L;
        }
        if(activeSubmissions>0)return null;
        if(nowElapsedMs<retryAtMs)return null;
        retryAtMs=nowElapsedMs+RETRY_INTERVAL_MS;
        Proof candidate=safeCapture(state);
        if(candidate==null||!candidate.matches(state)||!safeIsCurrent(candidate,state))return null;
        proof=candidate;
        return candidate.id;
    }

    synchronized Submission beginSubmission(
            NativeCurrentSong.State state,String scope,long nowElapsedMs) {
        if(scope==null||scope.isEmpty()||state==null||!state.signedIn||state.song==null
                ||state.revision!=state.song.revision||state.ownerEpoch<0L)return null;
        if(!Objects.equals(accountScope,scope)) {
            proof=null;
            retryAtMs=0L;
            accountScope=scope;
        } else if(proof!=null&&!proof.matches(state)) {
            proof=null;
            retryAtMs=0L;
        }
        Submission submission=new Submission(state,scope,nowElapsedMs);
        if(proof!=null) {
            submission.proof=proof;
            proof=null;
        }
        activeSubmissions++;
        return submission;
    }

    synchronized String currentIdForSubmission(
            Submission submission,NativeCurrentSong.State state,String scope,long nowElapsedMs) {
        if(submission==null||!submission.matches(state,scope))return null;
        if(submission.resolved)
            return submission.proof!=null&&submission.proof.matches(state)
                    &&safeIsCurrent(submission.proof,state)?submission.proof.id:null;

        if(submission.proof!=null) {
            if(submission.proof.matches(state)&&safeIsCurrent(submission.proof,state)) {
                submission.resolved=true;
                return submission.proof.id;
            }
            submission.proof=null;
        }
        if(!Objects.equals(accountScope,scope)) {
            proof=null;
            retryAtMs=0L;
            accountScope=scope;
        }
        if(proof!=null) {
            if(proof.matches(state)&&safeIsCurrent(proof,state)) {
                submission.proof=proof;
                proof=null;
                submission.resolved=true;
                return submission.proof.id;
            }
            proof=null;
            retryAtMs=0L;
        }
        if(nowElapsedMs<retryAtMs)return null;
        retryAtMs=nowElapsedMs+RETRY_INTERVAL_MS;
        Proof candidate=safeCaptureForSubmission(state);
        if(candidate==null||!candidate.matches(state)||!safeIsCurrent(candidate,state))return null;
        submission.proof=candidate;
        submission.resolved=true;
        return candidate.id;
    }

    synchronized boolean isCurrentSubmission(
            Submission submission,NativeCurrentSong.State state,String scope) {
        if(submission==null||!submission.matches(state,scope))return false;
        if(!submission.resolved) {
            if(submission.proof!=null&&(!submission.proof.matches(state)
                    ||!safeIsCurrent(submission.proof,state)))submission.proof=null;
            return true;
        }
        return submission.proof!=null&&submission.proof.matches(state)
                &&safeIsCurrent(submission.proof,state);
    }

    synchronized void finishSubmission(Submission submission) {
        if(submission==null||submission.finished)return;
        submission.finished=true;
        submission.proof=null;
        submission.resolved=false;
        if(activeSubmissions>0)activeSubmissions--;
    }

    synchronized void clear() {
        clearLocked();
    }

    private void clearLocked() {
        proof=null;
        accountScope=null;
        retryAtMs=0L;
    }

    private Proof safeCapture(NativeCurrentSong.State state) {
        try{return resolver.capture(state);}catch(RuntimeException ignored){return null;}
    }

    private Proof safeCaptureForSubmission(NativeCurrentSong.State state) {
        try{return resolver.captureForSubmission(state);}catch(RuntimeException ignored){return null;}
    }

    private boolean safeIsCurrent(Proof value,NativeCurrentSong.State state) {
        try{return resolver.isCurrent(value,state);}catch(RuntimeException ignored){return false;}
    }

    private static boolean isExactId(String value) {
        return value!=null&&value.matches("[1-9][0-9]{0,23}");
    }
}
