package pro.celikom.yandex.nativehooklab;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/** Authorized-host fixture only: no Yandex DEX, tokens or actual audio. */
public final class Native120OwnerApprovedFileStoreTest {
    private static final String ORIGIN="https://api.celikom.com";
    private static final String TRACK="132465315",ALBUM="issuer-album-true",
            EDITION="edition-true",SID="11";
    private static final byte[] MEDIA="owner-approved-byte-stream"
            .getBytes(StandardCharsets.US_ASCII);
    private static int assertions;
    private static void yes(boolean condition,String name) {
        assertions++;
        if(!condition)throw new AssertionError(name+" (#"+assertions+")");
    }
    private static String hex(byte[] bytes) throws Exception {
        byte[] raw=MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder chars=new StringBuilder(64);
        for(byte b:raw)chars.append(String.format("%02x",b&255));
        return chars.toString();
    }
    private static long expiry() {
        return (System.currentTimeMillis()/1000L+120L)*1000L;
    }
    private static NativeGrantContract.Grant grant(
            String track,String album,String edition,String sid,long expires,
            boolean approved,boolean entitled) {
        String url=ORIGIN+"/api/v1/audio/123?token="
                +"a".repeat(64)+"&expires="+expires/1000L+"&sid="+sid;
        return new NativeGrantContract.Grant(track,album,edition,180000L,3,
                approved,entitled,url,expires,"audio/mpeg");
    }
    private static NativeGrantContract.Grant valid() {
        return grant(TRACK,ALBUM,EDITION,SID,expiry(),true,true);
    }
    private static final class Reply implements Native120OwnerApprovedFileStore.Response {
        final byte[] bytes;
        final long length;
        final String mime,tag;
        boolean closed;
        Runnable onFirstRead;
        Reply(byte[] data,long size,String type,String etag) {
            bytes=data;length=size;mime=type;tag=etag;
        }
        @Override public InputStream body() {
            return new ByteArrayInputStream(bytes) {
                boolean first=true;
                @Override public synchronized int read(byte[] b,int off,int len) {
                    if(first) {
                        first=false;
                        if(onFirstRead!=null)onFirstRead.run();
                    }
                    return super.read(b,off,len);
                }
            };
        }
        @Override public long length() {return length;}
        @Override public String mime() {return mime;}
        @Override public String etag() {return tag;}
        @Override public void close() {closed=true;}
    }
    private static final class Scope implements AutoCloseable {
        final File dir;
        final AtomicLong now=new AtomicLong(System.currentTimeMillis());
        final Object track=new Object(),album=new Object(),edition=new Object(),
                queue=new Object(),period=new Object(),child=new Object(),factory=new Object();
        final Native120SourceFirstAdapter.Selected selected=
                new Native120SourceFirstAdapter.Selected(
                    track,album,edition,queue,period,child,factory,71,
                    TRACK,ALBUM,EDITION);
        final Native120SourceFirstAdapter.Selected[] current={selected};
        final Native120SourceFirstAdapter.LiveSelection live=
                new Native120SourceFirstAdapter.LiveSelection() {
                    @Override public Native120SourceFirstAdapter.Selected current() {
                        return current[0];
                    }
                    @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected s) {
                        return store.verifiedSignedAsset(s);
                    }
                };
        final Native120OwnerApprovedFileStore store;
        Reply next;
        int requests;
        Scope() throws Exception {
            dir=Files.createTempDirectory("celikom-owner-120").toFile();
            store=new Native120OwnerApprovedFileStore(
                dir,ORIGIN,now::get,grant->{
                    requests++;
                    return next;
                });
        }
        void reply() throws Exception {
            next=new Reply(MEDIA,MEDIA.length,"audio/mpeg",
                    "\""+hex(MEDIA)+"-3\"");
        }
        boolean download(NativeGrantContract.Grant signed)throws IOException {
            return store.download(selected,live,signed,180000L,SID);
        }
        int files() {
            File[] files=new File(dir,"native120-owner-approved").listFiles();
            int count=0;
            if(files!=null)for(File f:files)
                if(!f.getName().equals(".owner.lock"))count++;
            return count;
        }
        @Override public void close() throws Exception {
            store.close();
            File root=new File(dir,"native120-owner-approved");
            File[] files=root.listFiles();
            if(files!=null)for(File f:files)Files.deleteIfExists(f.toPath());
            Files.deleteIfExists(root.toPath());
            Files.deleteIfExists(dir.toPath());
        }
    }
    private static void successfulOwnerSignedSource()throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            Native120SourceFirstAdapter.LiveSelection deferred=
                    f.store.asDeferredSourceView(f.live);
            yes(deferred.current()==f.selected
                    && deferred.verifiedSignedAsset(f.selected)==null,
                    "original issuer scope is available before owner file materializes");
            yes(f.live.verifiedSignedAsset(f.selected)==null,
                    "before materialization there is no approved local file");
            yes(f.download(valid()),"complete exact source signed MPEG published");
            yes(f.next.closed && f.requests==1 && f.files()==1,
                    "one full response closed and only one complete file");
            Native120SourceFirstAdapter.SignedAsset approved=
                    f.live.verifiedSignedAsset(f.selected);
            yes(deferred.verifiedSignedAsset(f.selected)!=null
                    && deferred.verifiedSignedAsset(f.selected).binding.file
                        .equals(approved.binding.file),
                    "deferred view supplies exactly its current sealed owner file");
            yes(approved!=null && approved.bytes==MEDIA.length
                    && "audio/mpeg".equals(approved.mime)
                    && hex(MEDIA).equals(approved.sha256),
                    "signed asset retains exact bytes, file hash and MPEG");
            yes(approved.binding.isCurrent()
                    && Native120SourceFirstAdapter
                        .approvedSignedAsset(approved,f.selected),
                    "original current scoped SHA256 file admissible at first open");
            yes(java.util.Arrays.equals(MEDIA,
                    Files.readAllBytes(approved.binding.file.toPath())),
                    "owner file contains the exact signed full body");
            yes(!f.download(valid()) && f.requests==1,
                    "second grant does not overwrite already selected source");
            Native120SourceFirstAdapter.Selected wrongSource=
                    new Native120SourceFirstAdapter.Selected(
                        f.track,f.album,f.edition,new Object(),f.period,f.child,
                        f.factory,71,TRACK,ALBUM,EDITION);
            yes(f.live.verifiedSignedAsset(wrongSource)==null
                    && deferred.verifiedSignedAsset(wrongSource)==null,
                    "sibling prefetch with same IDs cannot borrow selected file");
            f.current[0]=wrongSource;
            yes(!approved.binding.isCurrent()
                    && f.live.verifiedSignedAsset(f.selected)==null
                    && deferred.verifiedSignedAsset(f.selected)==null,
                    "Next revokes deferred live-source owner bytes without a new resolve");
            f.store.invalidate();
            yes(f.files()==0,"Next/Stop removes old generation's file");
            f.current[0]=f.selected;
            yes(!approved.binding.isCurrent(),
                    "old DataSource binding does not resurrect after same selection");
        }
    }
    private static void rejectOwnerOrPublisherMismatch()throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            NativeGrantContract.Grant v=valid();
            yes(!f.download(grant("1",ALBUM,EDITION,SID,expiry(),true,true)),
                    "wrong publisher track ID cannot claim local file");
            yes(!f.download(grant(TRACK,"wrong-album",EDITION,SID,expiry(),true,true)),
                    "wrong album ID cannot claim local file");
            yes(!f.download(grant(TRACK,ALBUM,"other-edition",SID,expiry(),true,true)),
                    "wrong edition cannot claim local file");
            yes(!f.download(grant(TRACK,ALBUM,EDITION,"12",expiry(),true,true)),
                    "signed grant for other owner SID cannot claim file");
            yes(!f.download(grant(TRACK,ALBUM,EDITION,SID,expiry(),false,true)),
                    "unapproved resource cannot download");
            yes(!f.download(grant(TRACK,ALBUM,EDITION,SID,expiry(),true,false)),
                    "owner entitlement mandatory");
            yes(!f.download(grant(TRACK,ALBUM,EDITION,SID,
                            f.now.get()-1000,true,true)),
                    "expired signed resource rejected");
            yes(f.requests==0 && f.files()==0,
                    "rejected issuer and owner grants never touch transport");
            Native120SourceFirstAdapter.Selected forged=
                    new Native120SourceFirstAdapter.Selected(
                        f.track,f.album,f.edition,f.queue,f.period,f.child,f.factory,71,
                        TRACK,"BETA_ALBUM","BETA_EDITION");
            f.current[0]=forged;
            yes(!f.store.download(forged,f.live,v,180000L,SID),
                    "CELIKOM trial placeholders never assert real issuer edition");
            f.current[0]=f.selected;
            yes(!f.store.download(f.selected,f.live,v,180000L,"bad-sid"),
                    "unknown session ID cannot use signed resource");
            yes(f.requests==0 && f.files()==0,
                    "invalid session and trial identities never download");
        }
    }
    private static void rejectsBadFullResponse()throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            f.next=new Reply(MEDIA,MEDIA.length+1,"audio/mpeg",
                    "\""+hex(MEDIA)+"-3\"");
            boolean truncated=false;
            try {f.download(valid());}catch(IOException expected){truncated=true;}
            yes(truncated && f.files()==0 && f.next.closed,
                    "truncated response never publishes a file");
            f.next=new Reply(MEDIA,MEDIA.length-1,"audio/mpeg",
                    "\""+hex(MEDIA)+"-3\"");
            boolean extra=false;
            try {f.download(valid());}catch(IOException expected){extra=true;}
            yes(extra && f.files()==0 && f.next.closed,
                    "extra response bytes never publish");
            f.next=new Reply(MEDIA,MEDIA.length,"audio/mp4",
                    "\""+hex(MEDIA)+"-3\"");
            boolean mime=false;
            try {f.download(valid());}catch(IOException expected){mime=true;}
            yes(mime && f.files()==0,
                    "MIME swap cannot publish resource");
            f.next=new Reply(MEDIA,MEDIA.length,"audio/mpeg",
                    "\""+hex(MEDIA)+"-4\"");
            boolean version=false;
            try {f.download(valid());}catch(IOException expected){version=true;}
            yes(version && f.files()==0,
                    "owner catalog ETag version is mandatory");
            f.next=new Reply(MEDIA,MEDIA.length,"audio/mpeg",
                    "\""+("0".repeat(64))+"-3\"");
            boolean digest=false;
            try {f.download(valid());}catch(IOException expected){digest=true;}
            yes(digest && f.files()==0,
                    "tampered full body is never approved");
            f.reply();
            yes(f.download(valid()) && f.files()==1,
                    "failed partial downloads may retry exact same source");
        }
    }
    private static void nextInFlightAndExpiry()throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            Native120SourceFirstAdapter.Selected other=
                    new Native120SourceFirstAdapter.Selected(
                        new Object(),new Object(),new Object(),new Object(),
                        new Object(),new Object(),new Object(),72,TRACK,ALBUM,EDITION);
            f.next.onFirstRead=()->f.current[0]=other;
            yes(!f.download(valid()) && f.files()==0,
                    "Next while streaming signed file cannot publish old bytes");
            yes(f.next.closed,"source response is closed after supersession");
            f.current[0]=f.selected;
            f.reply();
            yes(f.download(valid()),"new valid request after supersession succeeds");
            Native120SourceFirstAdapter.SignedAsset signed=
                    f.live.verifiedSignedAsset(f.selected);
            yes(signed!=null,"before expiration a valid file is readable");
            f.now.set(signed.expiresAtMs);
            yes(f.live.verifiedSignedAsset(f.selected)==null
                    && !signed.binding.isCurrent(),
                    "expiry revokes signed file without new resolver");
        }
    }
    private static void permit(CountDownLatch latch,String name) {
        try {
            if(!latch.await(8,TimeUnit.SECONDS))
                throw new AssertionError("NATIVE120_TEST_LATCH_TIMEOUT_"+name);
        } catch(InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new AssertionError("NATIVE120_TEST_INTERRUPTED_"+name,stopped);
        }
    }

    /**
     * A native Next/Stop can invalidate an in-flight download, then authorize
     * the SAME publisher Java objects again (Pause/Play or replay). The
     * canceled response must NOT be able to publish itself merely because
     * the selected IDs and LiveSelection reference have returned to equality.
     */
    private static void revokedFlightCannotClaimReusedSelectedScope()
            throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            Reply abandoned=f.next;
            CountDownLatch oldReading=new CountDownLatch(1);
            CountDownLatch releaseOld=new CountDownLatch(1);
            CountDownLatch newReading=new CountDownLatch(1);
            CountDownLatch releaseNew=new CountDownLatch(1);
            abandoned.onFirstRead=()->{
                oldReading.countDown();
                permit(releaseOld,"RELEASE_OLD");
            };
            AtomicReference<Boolean> oldResult=new AtomicReference<>();
            AtomicReference<Throwable> oldFailure=new AtomicReference<>();
            Thread first=new Thread(()->{
                try {oldResult.set(f.download(valid()));}
                catch(Throwable failure) {oldFailure.set(failure);}
            },"owner-120-revoked");
            first.start();
            permit(oldReading,"OLD_STARTED");

            // Invalidate the old worker WITHOUT changing the selected
            // object: a same-track retry can use identical references.
            f.store.invalidate();
            f.reply();
            Reply replacement=f.next;
            replacement.onFirstRead=()->{
                newReading.countDown();
                permit(releaseNew,"RELEASE_NEW");
            };
            AtomicReference<Boolean> freshResult=new AtomicReference<>();
            AtomicReference<Throwable> freshFailure=new AtomicReference<>();
            Thread second=new Thread(()->{
                try {freshResult.set(f.download(valid()));}
                catch(Throwable failure) {freshFailure.set(failure);}
            },"owner-120-retry");
            second.start();
            permit(newReading,"NEW_STARTED");

            // Both selected and live reference identities compare equal!
            // A cancellation checked only by those references will let old
            // work steal the newly reserved slot before its second EOF read.
            releaseOld.countDown();
            first.join(8000);
            yes(!first.isAlive() && oldFailure.get()==null
                    && Boolean.FALSE.equals(oldResult.get()),
                    "revoked HTTP response cannot publish under same live source");
            yes(f.store.verifiedSignedAsset(f.selected)==null,
                    "new owner attempt still pending; no canceled bytes visible");
            releaseNew.countDown();
            second.join(8000);
            yes(!second.isAlive() && freshFailure.get()==null
                    && Boolean.TRUE.equals(freshResult.get()),
                    "new attempt wins exclusively after old response revocation");
            yes(abandoned.closed && replacement.closed && f.files()==1,
                    "both response streams closed; only current full file retained");
            yes(f.store.verifiedSignedAsset(f.selected)!=null,
                    "new, not abandoned, signed local asset remains usable");
        }
    }

    private static void refreshExpiredCurrentOwnerFile()throws Exception {
        try(Scope f=new Scope()) {
            f.reply();
            yes(f.download(valid()),"initial signed selected source is published");
            Native120SourceFirstAdapter.SignedAsset stale=
                    f.store.verifiedSignedAsset(f.selected);
            yes(stale!=null && stale.binding.isCurrent(),
                    "initial current selected source has a ready signed file");
            f.now.set(stale.expiresAtMs);
            yes(!stale.binding.isCurrent()
                    && f.store.verifiedSignedAsset(f.selected)==null,
                    "expired owner grant stops old read without selecting another song");
            f.reply();
            long refreshedUntil=f.now.get()+120_000L;
            NativeGrantContract.Grant refreshed=grant(
                    TRACK,ALBUM,EDITION,SID,refreshedUntil,true,true);
            yes(f.download(refreshed),
                    "renewed signed grant can replace expired same selected source");
            Native120SourceFirstAdapter.SignedAsset current=
                    f.store.verifiedSignedAsset(f.selected);
            yes(current!=null && current!=stale
                    && current.binding.isCurrent()
                    && current.expiresAtMs==refreshedUntil
                    && !stale.binding.isCurrent(),
                    "same source gets new signed file, old bound cursor stays revoked");
            yes(f.requests==2 && f.files()==1,
                    "refresh leaves only one ready app-private owner file");
        }
    }

    private static void crossProcessOwnerFileLease()throws Exception {
        try(Scope first=new Scope()) {
            first.reply();
            boolean denied=false;
            try(Native120OwnerApprovedFileStore second=
                    new Native120OwnerApprovedFileStore(
                        first.dir,ORIGIN,first.now::get)) {
                // not reachable: same app-private file root must be exclusive
            } catch(IOException expected) {denied=true;}
            yes(denied,"second process/store cannot purge live owner's file");
        }
    }
    public static void main(String[] args) throws Exception {
        successfulOwnerSignedSource();
        rejectOwnerOrPublisherMismatch();
        rejectsBadFullResponse();
        nextInFlightAndExpiry();
        crossProcessOwnerFileLease();
        revokedFlightCannotClaimReusedSelectedScope();
        refreshExpiredCurrentOwnerFile();
        System.out.println("NATIVE120_OWNER_SIGNED_LOCAL_ASSET_STORE_PASS checks="
                +assertions);
    }
}
