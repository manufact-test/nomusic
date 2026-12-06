package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public final class NativeExoAlternateByteRouteTest {
    private static void check(boolean b,String message) {
        if(!b)throw new AssertionError(message);
    }
    private static final class MemoryCursor implements NativeExoAlternateByteRoute.Cursor {
        final byte[] data;
        final boolean failOnOpen;
        int position;
        boolean closed;
        MemoryCursor(byte[] data,boolean fail) {this.data=data;failOnOpen=fail;}
        public long open(long start) throws IOException {
            if(failOnOpen)throw new IOException("offline");
            if(start<0 || start>=data.length)throw new IOException("range");
            position=(int)start;
            return data.length-start;
        }
        public int read(byte[] out,int offset,int length) {
            if(position>=data.length)return -1;
            int n=Math.min(length,data.length-position);
            System.arraycopy(data,position,out,offset,n);
            position+=n;
            return n;
        }
        public void close() {closed=true;}
    }
    private static final class Factory implements NativeExoAlternateByteRoute.CursorFactory {
        byte[] data="CELIKOM-ALTERNATE".getBytes(StandardCharsets.US_ASCII);
        boolean fail;
        final ArrayList<MemoryCursor> instances=new ArrayList<>();
        public NativeExoAlternateByteRoute.Cursor create(String url,String mime) {
            check(url.startsWith("https://audio.example/"),"URL_NEVER_REWRITTEN");
            check("audio/mpeg".equals(mime),"MIME_UNCHANGED");
            MemoryCursor cursor=new MemoryCursor(data,fail);
            instances.add(cursor);
            return cursor;
        }
    }

    private static final class BlockingCursor implements NativeExoAlternateByteRoute.Cursor {
        final java.util.concurrent.CountDownLatch entered=new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch resume=new java.util.concurrent.CountDownLatch(1);
        final boolean blockOpen;
        final byte value;
        volatile boolean closed;
        BlockingCursor(boolean blockOpen,byte value) {
            this.blockOpen=blockOpen;this.value=value;
        }
        private void block() throws IOException {
            entered.countDown();
            try {
                if(!resume.await(8,java.util.concurrent.TimeUnit.SECONDS))
                    throw new IOException("fixture_timeout");
            } catch(InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IOException("fixture_interrupted",ex);
            }
        }
        public long open(long start) throws IOException {
            if(blockOpen)block();
            return 32-start;
        }
        public int read(byte[] out,int offset,int length) throws IOException {
            if(!blockOpen)block();
            if(length==0)return 0;
            out[offset]=value;
            return 1;
        }
        public void close() {closed=true;}
    }
    private static void waitEntered(BlockingCursor c) throws Exception {
        check(c.entered.await(5,java.util.concurrent.TimeUnit.SECONDS),"CURSOR_ACTUALLY_BLOCKED");
    }
    private static void joinThread(Thread t) throws Exception {
        if(t!=null) {
            t.join(5000);
            check(!t.isAlive(),"FIXTURE_THREAD_FINISHED");
        }
    }

    private static void overlappingPendingOpen(NativeGrantContract.Grant grant,
            NativeGrantContract.Grant nextGrant,long now) throws Exception {
        BlockingCursor a=new BlockingCursor(true,(byte)65);
        BlockingCursor b=new BlockingCursor(true,(byte)66);
        java.util.concurrent.atomic.AtomicInteger creations=new java.util.concurrent.atomic.AtomicInteger();
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(
            (url,mime)->creations.getAndIncrement()==0?a:b);
        Object previous=new Object(),next=new Object(),unrelated=new Object();
        check(route.armApproved(10,previous,"42884423","41","main",180000,
            grant,"https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
            "PENDING_A_EXACT_GRANT");
        java.util.concurrent.atomic.AtomicReference<Throwable> oldFailure=new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<Throwable> nextFailure=new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<Long> nextLength=new java.util.concurrent.atomic.AtomicReference<>();
        Thread oldThread=new Thread(()->{
            try {
                route.openIfApproved(previous,0);
                oldFailure.set(new AssertionError("OLD_OPEN_MUST_THROW"));
            } catch(Throwable ex){oldFailure.set(ex);}
        });
        Thread nextThread=null;
        oldThread.start();
        try {
            waitEntered(a);
            route.supersedeSelection();
            check(!route.armApproved(11,next,"42884423","41","main",180000,
                nextGrant,"https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "INDEPENDENT_OPEN_DOES_NOT_WEAKEN_GRANT_VALIDATION");
            check(route.armApproved(11,next,"39949113","42","main",180000,
                nextGrant,"https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "PENDING_OLD_OPEN_MUST_NOT_BLOCK_NEW_EXACT_GRANT");
            nextThread=new Thread(()->{
                try {nextLength.set(route.openIfApproved(next,0));}
                catch(Throwable ex){nextFailure.set(ex);}
            });
            nextThread.start();
            waitEntered(b);
            a.resume.countDown();
            joinThread(oldThread);
            check(oldFailure.get() instanceof IOException && a.closed,
                "STALE_A_COMPLETION_REJECTED_AND_CLOSED");
            boolean pendingReadRejected=false,duplicateOpenRejected=false;
            try {route.readIfApproved(next,new byte[1],0,1);}
            catch(IOException expected){pendingReadRejected=true;}
            try {route.openIfApproved(next,0);}
            catch(IOException expected){duplicateOpenRejected=true;}
            check(pendingReadRejected && duplicateOpenRejected && !b.closed
                    && creations.get()==2,
                "STALE_A_COMPLETION_MUST_NOT_CLEAR_PENDING_B");
            check(route.openIfApproved(unrelated,0)==null,
                "UNRELATED_SOURCE_NOT_ADMITTED");
            b.resume.countDown();
            joinThread(nextThread);
            check(nextFailure.get()==null && Long.valueOf(32).equals(nextLength.get()),
                "B_OPEN_PUBLISHES_ITS_OWN_CURSOR");
            byte[] data=new byte[1];
            check(route.readIfApproved(next,data,0,1)==1 && data[0]==66,
                "B_ONLY_ITS_OWN_BYTES");
            check(route.readIfApproved(unrelated,data,0,1)==null,
                "UNRELATED_NEVER_READS_B");
            check(route.closeIfApproved(next) && b.closed,"B_OWNS_ITS_CLOSE");
        } finally {
            a.resume.countDown();b.resume.countDown();
            joinThread(oldThread);joinThread(nextThread);
            route.cancelForNext();
        }
    }

    private static void cancelledRead(NativeGrantContract.Grant grant,long now) throws Exception {
        BlockingCursor cursor=new BlockingCursor(false,(byte)65);
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute((url,mime)->cursor);
        Object source=new Object();
        check(route.armApproved(20,source,"42884423","41","main",180000,
            grant,"https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
            "READ_RACE_EXACT_GRANT");
        check(route.openIfApproved(source,0)!=null,"READ_RACE_OPEN");
        java.util.concurrent.atomic.AtomicReference<Throwable> failure=new java.util.concurrent.atomic.AtomicReference<>();
        Thread reading=new Thread(()->{
            try {
                route.readIfApproved(source,new byte[1],0,1);
                failure.set(new AssertionError("STALE_READ_MUST_THROW"));
            } catch(Throwable ex){failure.set(ex);}
        });
        reading.start();
        try {
            waitEntered(cursor);
            route.cancelForNext();
            check(cursor.closed,"READ_RACE_CURSOR_CLOSED");
            cursor.resume.countDown();
            joinThread(reading);
            check(failure.get() instanceof IOException,
                "LATE_READ_MUST_NOT_RETURN_SUCCESS_AFTER_CANCELLATION");
            check(route.readStatusForSource(source)==0,"CANCELLED_READ_NOT_EVIDENCE");
        } finally {
            cursor.resume.countDown();
            joinThread(reading);
            route.cancelForNext();
        }
    }


    // Exercise the real Java HTTPS cursor without network or credentials.
    // The test process is isolated by the JVM workflow.
    private static final class FixtureHttps extends javax.net.ssl.HttpsURLConnection {
        final String contentRange;
        final long contentLength;
        final byte[] payload;
        boolean disconnected,inputRequested;
        FixtureHttps(java.net.URL url,String range,long length,byte[] bytes) {
            super(url);contentRange=range;contentLength=length;payload=bytes;
        }
        @Override public int getResponseCode(){return 206;}
        @Override public String getContentType(){return "audio/mp4";}
        @Override public long getContentLengthLong(){return contentLength;}
        @Override public String getHeaderField(String name){
            return "Content-Range".equalsIgnoreCase(name)?contentRange:null;
        }
        @Override public java.io.InputStream getInputStream(){
            inputRequested=true;
            return new java.io.ByteArrayInputStream(payload);
        }
        @Override public void connect(){}
        @Override public void disconnect(){disconnected=true;}
        @Override public boolean usingProxy(){return false;}
        @Override public String getCipherSuite(){return "TEST_ONLY";}
        @Override public java.security.cert.Certificate[] getLocalCertificates(){return null;}
        @Override public java.security.cert.Certificate[] getServerCertificates(){return null;}
    }
    private static void boundedDataSpecRegression(
            NativeGrantContract.Grant grant,long now) throws Exception {
        Factory factory=new Factory();
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(factory);
        Object source=new Object();
        check(route.armApproved(21,source,"42884423","41","main",
                180000,grant,"https://audio.example",now,
                NativeSourceGate.Choice.ALTERNATE),
                "BOUNDED_SIGNED_GRANT");
        byte[] bytes=new byte[64];
        check(route.openIfApproved(source,3,4)==4,
                "DATASPEC_FINITE_LENGTH_RETURNED");
        check(route.readIfApproved(source,bytes,0,bytes.length)==4
                && "IKOM".equals(new String(bytes,0,4,StandardCharsets.US_ASCII)),
                "DATASPEC_BOUNDED_READ_EXACT_BYTES");
        check(route.readIfApproved(source,bytes,0,8)==-1,
                "DATASPEC_BOUNDED_EOF_NOT_FULL_HTTP_SUFFIX");
        check(route.closeIfApproved(source),"DATASPEC_BOUNDED_CLOSE");
        check(route.openIfApproved(source,5,0)==0,
                "DATASPEC_ZERO_LENGTH_OPEN");
        check(route.readIfApproved(source,bytes,0,0)==0
                && route.readIfApproved(source,bytes,0,1)==-1,
                "DATASPEC_ZERO_LENGTH_EOF");
        check(route.closeIfApproved(source),"DATASPEC_ZERO_CLOSE");
        boolean invalid=false;
        try {route.openIfApproved(source,1,-2);}
        catch(IOException expected) {invalid=true;}
        check(invalid,"DATASPEC_INVALID_NEGATIVE_LENGTH_REJECTED");
        check(route.openIfApproved(source,7,-1)==factory.data.length-7,
                "DATASPEC_LENGTH_UNSET_TO_REAL_EOF");
        check(route.readIfApproved(source,bytes,0,bytes.length)
                ==factory.data.length-7,
                "DATASPEC_UNBOUNDED_READ_TO_EOF");
        check(route.closeIfApproved(source),"DATASPEC_UNBOUNDED_CLOSE");
        check(route.openIfApproved(source,factory.data.length-1,4096)==1,
                "DATASPEC_TOO_LONG_CLAMPED_TO_REAL_EOF");
        check(route.readIfApproved(source,bytes,0,bytes.length)==1
                && route.readIfApproved(source,bytes,0,1)==-1,
                "DATASPEC_TOO_LONG_READ_CLAMPED");
        check(route.closeIfApproved(source),"DATASPEC_TOO_LONG_CLOSE");

        // Supersession may drain exactly the committed old cursor, but must
        // never read bytes past its *own* bounded DataSpec or open again.
        check(route.openIfApproved(source,0,2)==2,"BOUNDED_DRAIN_FIRST_OPEN");
        route.supersedeSelection();
        check(route.readIfApproved(source,bytes,0,64)==2,
                "RETIRED_CURSOR_CAN_DRAIN_OWN_TWO_BYTES");
        check(route.readIfApproved(source,bytes,0,64)==-1,
                "RETIRED_CURSOR_CANNOT_READ_EXTRA_SUFFIX");
        boolean stale=false;
        try {route.openIfApproved(source,0,2);}
        catch(IOException expected) {stale=true;}
        check(stale,"RETIRED_CURSOR_CANNOT_REOPEN_AFTER_NEXT");
        check(route.closeIfApproved(source),"RETIRED_CURSOR_CLOSED");
        System.out.println("NATIVE_EXO_DATASPEC_BOUNDED_RANGE_PASS");
    }

    /**
     * HONOR BETA88 original UC2 begins at zero but sends a POSITIVE request
     * length. A complete owner MPEG smaller than that finite bound may open.
     * A larger MPEG must fall back to ORIGINAL before any ALT byte is read.
     * Original publisher offsets cannot be used to seek the distinct MP3.
     */
    private static void owner2010FiniteFirstOpen(
            String signedUrl,long expiration,long now) throws Exception {
        check(NativeExoAlternateByteRoute.wholeStartSpec(0,0,-1),
            "WHOLE_UNBOUNDED_ZERO_START");
        check(NativeExoAlternateByteRoute.wholeStartSpec(0,0,8192),
            "HONOR_POSITIVE_LENGTH_IS_CANDIDATE");
        check(!NativeExoAlternateByteRoute.wholeStartSpec(0,0,0)
                && !NativeExoAlternateByteRoute.wholeStartSpec(0,0,-2)
                && !NativeExoAlternateByteRoute.wholeStartSpec(1,0,8192)
                && !NativeExoAlternateByteRoute.wholeStartSpec(0,1,8192),
            "CHUNK_AND_INVALID_UC2_NEVER_ARM");
        NativeGrantContract.Grant trial=new NativeGrantContract.Grant(
            NativeTrackIdBetaPolicy.TATEM_2010,
            NativeTrackIdBetaPolicy.BETA_ALBUM,
            NativeTrackIdBetaPolicy.BETA_EDITION,
            180000,2,true,true,signedUrl,expiration,"audio/mpeg");
        Factory fitFactory=new Factory();
        NativeExoAlternateByteRoute fit=new NativeExoAlternateByteRoute(fitFactory);
        Object exact=new Object(),prefetch=new Object();
        check(fit.armApproved(55,exact,trial.trackId,trial.albumId,trial.editionId,
            180000,trial,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "OWNER_2010_EXACT_SIGNED_GRANTED");
        check(fit.openIfApproved(prefetch,0,8192)==null,
            "OTHER_FACTORY_PRODUCT_REMAINS_ORIGINAL");
        int completeSize=fitFactory.data.length;
        check(fit.openIfApproved(exact,0,1)==completeSize,
            "OWNER_TRIAL_FULL_ALT_IGNORES_DIFFERENT_PUBLISHER_LENGTH");
        byte[] read=new byte[128];
        check(fit.readIfApproved(exact,read,0,read.length)==completeSize
                && fit.readIfApproved(exact,read,0,1)==-1,
            "OWNER_TRIAL_READS_COMPLETE_ALT_RESOURCE");
        check(fit.openIfApproved(exact,2,4)==4,
            "COMMITTED_OWNER_RANGE_REOPENS_FROM_ALT_SEEK_OFFSET");
        byte[] seekBytes=new byte[4];
        check(fit.readIfApproved(exact,seekBytes,0,seekBytes.length)==4
                && "LIKO".equals(new String(seekBytes,0,4,StandardCharsets.US_ASCII)),
            "COMMITTED_OWNER_RANGE_RETURNS_ALT_BYTES_ONLY");
        check(fit.readStatusForSource(exact)==1,
            "COMMITTED_OWNER_SOURCE_RETAINS_ALT_READ_WITNESS");
        check(fit.closeIfApproved(exact),"EXACT_ALT_CURSOR_CLOSED");

        Factory larger=new Factory();
        NativeExoAlternateByteRoute rejected=new NativeExoAlternateByteRoute(larger);
        Object original=new Object();
        check(rejected.armApproved(56,original,trial.trackId,trial.albumId,
            trial.editionId,180000,trial,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "FINITE_OVERSIZE_PRECOMMIT_ATTEMPT");
        check(rejected.openIfApproved(original,0,3)==null
                && larger.instances.size()==1 && larger.instances.get(0).closed
                && rejected.readIfApproved(original,new byte[1],0,1)==null,
            "TRUNCATED_ALT_REJECTED_BEFORE_COMMIT_AND_ORIGINAL_UNTOUCHED");
        rejected.notePublisherOriginalOpen(original);
        check(!rejected.armApproved(57,original,trial.trackId,trial.albumId,
            trial.editionId,180000,trial,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "ORIGINAL_ALREADY_OPENED_NEVER_UPGRADES");
        System.out.println("NATIVE_EXO_OWNER_2010_FINITE_FIRST_OPEN_FAIL_CLOSED_PASS");
    }

    private static void originalOpenedSourceNeverUpgrades(
            NativeGrantContract.Grant signed,long now) throws Exception {
        Factory factory=new Factory();
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(factory);
        Object originalOpened=new Object(),unopened=new Object();
        // One original first-open can be an original encoded chunk, or the
        // exact owner ticket can be missing at source creation. The next
        // successful owner grant cannot change that same DataSource's bytes.
        check(route.openIfApproved(originalOpened,0)==null,
                "PUBLISHER_UNARMED_SOURCE_IS_ORIGINAL");
        route.notePublisherOriginalOpen(originalOpened);
        route.notePublisherOriginalOpen(originalOpened);
        check(!route.armApproved(41,originalOpened,
                "42884423","41","main",180000,signed,
                "https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "ALREADY_OPENED_VENDOR_SOURCE_CANNOT_LATER_ARM_ALT");
        check(route.openIfApproved(originalOpened,4)==null
                    && route.readIfApproved(originalOpened,new byte[6],0,6)==null
                    && !route.closeIfApproved(originalOpened),
                "ORIGINAL_ONLY_TOMBSTONE_PRESERVES_PUBLISHER_REOPEN_READ_CLOSE");
        check(route.armApproved(42,unopened,
                "42884423","41","main",180000,signed,
                "https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "UNTOUCHED_OTHER_DATASOURCE_CAN_USE_ITS_OWN_SIGNED_GRANT");
        check(route.openIfApproved(unopened,0)==factory.data.length,
                "UNTOUCHED_ALT_SOURCE_FIRST_OPEN_ACCEPTED");
        byte[] raw=new byte[7];
        check(route.readIfApproved(unopened,raw,0,raw.length)==7
                    && "CELIKOM".equals(new String(raw,StandardCharsets.US_ASCII)),
                "NEW_ALT_SOURCE_ONLY_ITS_OWN_BYTES");
        check(route.closeIfApproved(unopened),"ALT_SOURCE_CLOSE_ONLY");

        // A source already armed may still choose complete original if its
        // signed network open failed before any ALT commit. A later reopen
        // must never use its pending owner grant or switch mid-stream.
        NativeExoAlternateByteRoute pending=new NativeExoAlternateByteRoute(
            (url,mime)->new MemoryCursor(factory.data,true));
        Object failed=new Object();
        check(pending.armApproved(71,failed,"42884423","41","main",
                180000,signed,"https://audio.example",now,
                NativeSourceGate.Choice.ALTERNATE),
                "FAILED_FIRST_OPEN_OWNER_GRANT_INITIAL_ARM");
        check(pending.openIfApproved(failed,0)==null,
                "OWNER_ALT_NETWORK_FAILURE_MAY_FALL_BACK_BEFORE_COMMIT");
        pending.notePublisherOriginalOpen(failed);
        check(pending.openIfApproved(failed,0)==null
                    && !pending.armApproved(72,failed,
                        "42884423","41","main",180000,signed,
                        "https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "PUBLISHER_AFTER_FAILED_ALT_OPEN_NEVER_UPGRADES");

        // Bounded ledger must fail closed even under a pathological number
        // of active source identities; never evict a still-live original.
        NativeExoAlternateByteRoute saturated=new NativeExoAlternateByteRoute(factory);
        Object[] originals=new Object[130];
        for(int i=0;i<originals.length;i++) {
            originals[i]=new Object();
            saturated.notePublisherOriginalOpen(originals[i]);
        }
        check(!saturated.armApproved(90,new Object(),
                "42884423","41","main",180000,signed,
                "https://audio.example",now,NativeSourceGate.Choice.ALTERNATE),
                "FULL_LIVE_ORIGINAL_TOMBSTONE_LEDGER_FAILS_CLOSED");
    }

    private static void actualHttpsSuffixContract() throws Exception {
        final java.util.concurrent.atomic.AtomicReference<FixtureHttps> next=new java.util.concurrent.atomic.AtomicReference<>();
        java.net.URL.setURLStreamHandlerFactory(protocol->!"https".equals(protocol)?null:new java.net.URLStreamHandler(){
            @Override protected java.net.URLConnection openConnection(java.net.URL url) throws IOException {
                FixtureHttps fixture=next.getAndSet(null);
                if(fixture==null)throw new IOException("unexpected fixture connection");
                return fixture;
            }
        });
        String url="https://audio.example.invalid/fixture";
        java.net.URL parsed=new java.net.URL(url);
        FixtureHttps exact=new FixtureHttps(parsed,"bytes 2-5/6",4,new byte[]{3,4,5,6});
        next.set(exact);
        NativeExoAlternateByteRoute.HttpsCursor valid=new NativeExoAlternateByteRoute.HttpsCursor(url,"audio/mp4");
        try {
            check(valid.open(2)==4,"HTTPS_EXACT_SUFFIX_LENGTH");
            check("bytes=2-".equals(exact.getRequestProperty("Range")),"HTTPS_REQUESTS_FULL_SUFFIX");
            byte[] data=new byte[8];
            check(valid.read(data,0,0)==0,"HTTPS_ZERO_LENGTH_READ");
            check(valid.read(data,0,8)==4,"HTTPS_VALID_SUFFIX_READ");
            check(data[0]==3 && data[3]==6,"HTTPS_VALID_SUFFIX_PAYLOAD");
            check(valid.read(data,0,8)==-1,"HTTPS_EXACT_EOF");
        } finally {valid.close();}
        check(exact.disconnected,"HTTPS_VALID_CURSOR_CLOSED");

        // All header fields are mutually consistent, but the response is a
        // short subset of the requested open-ended suffix.
        FixtureHttps partial=new FixtureHttps(parsed,"bytes 2-3/6",2,new byte[]{3,4});
        next.set(partial);
        NativeExoAlternateByteRoute.HttpsCursor shortRange=new NativeExoAlternateByteRoute.HttpsCursor(url,"audio/mp4");
        boolean partialRejected=false;
        try {shortRange.open(2);}
        catch(IOException expected){partialRejected=true;}
        finally {shortRange.close();}
        check(partialRejected && !partial.inputRequested && partial.disconnected,
            "HTTPS_SHORT_SUFFIX_MUST_NOT_BE_PUBLISHED_AS_FULL_LENGTH");

        FixtureHttps early=new FixtureHttps(parsed,"bytes 0-5/6",6,new byte[]{1,2});
        next.set(early);
        NativeExoAlternateByteRoute.HttpsCursor truncated=new NativeExoAlternateByteRoute.HttpsCursor(url,"audio/mp4");
        boolean prematureEofRejected=false;
        try {
            check(truncated.open(0)==6,"HTTPS_DECLARED_LENGTH");
            byte[] data=new byte[8];
            check(truncated.read(data,0,8)==2,"HTTPS_PREFIX_READ");
            try {truncated.read(data,0,8);}
            catch(IOException expected){prematureEofRejected=true;}
        } finally {truncated.close();}
        check(prematureEofRejected,"HTTPS_PREMATURE_EOF_MUST_NOT_BE_REPORTED_AS_SUCCESS");
        System.out.println("NATIVE_EXO_HTTPS_EXACT_SUFFIX_AND_EOF_PASS");
    }

    /** A committed ALT read may never silently expose original vendor bytes. */
    private static void unexpectedCommittedReadNeverFallsBack(
            NativeGrantContract.Grant grant,long now) throws Exception {
        final java.util.concurrent.atomic.AtomicBoolean closed=
            new java.util.concurrent.atomic.AtomicBoolean();
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(
            (url,mime)->new NativeExoAlternateByteRoute.Cursor() {
                public long open(long start) {return 8-start;}
                public int read(byte[] out,int offset,int length) {
                    throw new IllegalStateException("synthetic_committed_cursor_bug");
                }
                public void close() {closed.set(true);}
            });
        Object current=new Object(),prefetch=new Object();
        check(route.armApproved(31,current,"42884423","41","main",
                180000,grant,"https://audio.example",now,
                NativeSourceGate.Choice.ALTERNATE),
            "UNEXPECTED_READ_SIGNED_SOURCE_ADMITTED");
        check(route.openIfApproved(current,0)==8,
            "UNEXPECTED_READ_ALT_SOURCE_COMMITTED");
        check(route.readIfApproved(prefetch,new byte[1],0,1)==null,
            "UNRELATED_PREFETCH_STILL_ORIGINAL");
        boolean rejected=false;
        try {
            route.readIfApproved(current,new byte[1],0,1);
        } catch(IOException expected) {
            rejected="alternate_cursor_read_failed".equals(expected.getMessage())
                && expected.getCause() instanceof IllegalStateException;
        }
        check(rejected,"COMMITTED_ALT_RUNTIME_FAILURE_MUST_THROW_NOT_FALL_BACK");
        check(route.readStatusForSource(current)==2,
            "FAILED_ALT_READ_NOT_REPORTED_AS_POSITIVE_BYTES");
        check(route.closeIfApproved(current) && closed.get(),
            "FAILED_ALT_CURSOR_CLOSED_WITHOUT_VENDOR_OPEN");
    }

    public static void main(String[] args) throws Exception {
        final long now=1795160000000L,expiration=(now / 1000 + 500)*1000;
        final String url="https://audio.example/api/v1/audio/42?token="
            +"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
            +"&expires="+expiration/1000+"&sid=8";
        NativeGrantContract.Grant grant=new NativeGrantContract.Grant(
            "42884423","41","main",180000,2,true,true,url,
            expiration,"audio/mpeg");
        Object yandexDataSource=new Object(),prefetch=new Object();
        Factory factory=new Factory();
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(factory);
        check(route.readStatusForSource(yandexDataSource)==0,
            "NO_ROUTE_HAS_NO_SOURCE_READ_STATUS");
        check(route.openIfApproved(yandexDataSource,0)==null,
            "NEVER_REPLACE_WITHOUT_APPROVED_GRANT");
        check(!route.armApproved(1,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ORIGINAL),"ORIGINAL_DECISION_CANNOT_ARM");
        check(!route.armApproved(1,yandexDataSource,"42884424","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"WRONG_TRACK_CANNOT_ARM");
        check(route.armApproved(1,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"VALID_REAL_SIGNED_GRANT_ARMS");
        check(route.readStatusForSource(yandexDataSource)==2
                && route.readStatusForSource(prefetch)==-1,
            "STATUS_DISTINGUISHES_ARMED_SOURCE_FROM_PREFETCH");
        check(route.openIfApproved(prefetch,0)==null,
            "PREFETCH_SOURCE_NOT_ROUTED");
        check(route.openIfApproved(yandexDataSource,0)==factory.data.length,
            "ONE_EXO_DECODER_SEES_REAL_ALTERNATE_LENGTH");
        check(route.readStatusForSource(yandexDataSource)==2,
            "OPEN_WITHOUT_POSITIVE_READ_IS_NOT_MISREPORTED");
        byte[] b=new byte[50];
        check(route.readIfApproved(prefetch,b,0,b.length)==null,
            "PREFETCH_BYTES_OWNED_BY_VENDOR");
        check(route.readIfApproved(yandexDataSource,b,0,7)==7,
            "EXO_READ_ALT_BYTES");
        check("CELIKOM".equals(new String(b,0,7,StandardCharsets.US_ASCII)),
            "ACTUAL_ALT_BYTES_READ_BY_SAME_EXO_SOURCE");
        check(route.readStatusForSource(yandexDataSource)==1,
            "POSITIVE_READ_IS_BOUND_TO_EXACT_DATASOURCE");
        check(route.closeIfApproved(yandexDataSource),
            "ALTERNATE_OPEN_NEVER_CLOSE_UNOPENED_VENDOR");
        check(factory.instances.get(0).closed,"ALT_STREAM_CLOSED");
        check(route.openIfApproved(yandexDataSource,8)==factory.data.length-8,
            "SEEK_REOPENS_APPROVED_RANGE_AT_EXACT_BYTE_OFFSET");
        check(route.readIfApproved(yandexDataSource,b,0,3)==3,
            "SEEK_STREAM_READ");
        route.cancelForNext(); // strict cancellation contract
        check(factory.instances.get(1).closed,"NEXT_CLOSES_ALT_CURSOR");
        check(route.readStatusForSource(yandexDataSource)==0,
            "NEXT_REVOKES_OLD_SOURCE_READ_WITNESS");
        boolean staleOpenRejected=false,staleReadRejected=false;
        try {route.openIfApproved(yandexDataSource,0);}
        catch(IOException expected) {staleOpenRejected=true;}
        try {route.readIfApproved(yandexDataSource,b,0,8);}
        catch(IOException expected) {staleReadRejected=true;}
        check(staleOpenRejected && staleReadRejected,
            "NEXT_RETIRED_ALT_NEVER_FALLS_THROUGH_TO_VENDOR_BYTES");
        check(route.closeIfApproved(yandexDataSource),
            "RETIRED_ALT_OWNS_CLOSE_WITHOUT_OPENING_VENDOR");
        Object nextSource=new Object();
        NativeGrantContract.Grant nextGrant=new NativeGrantContract.Grant(
            "39949113","42","main",180000,2,true,true,url,
            expiration,"audio/mpeg");
        check(route.armApproved(2,nextSource,"39949113","42","main",
            180000,nextGrant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "NEXT_EXACT_DIFFERENT_SOURCE_CAN_ARM");
        check(route.readStatusForSource(yandexDataSource)==-1
                && route.readStatusForSource(nextSource)==2,
            "NEXT_SOURCE_IDENTITY_REPLACES_OLD_ROUTE");
        check(route.openIfApproved(nextSource,0)==factory.data.length,
            "NEXT_NEW_SOURCE_READS_ITS_OWN_ALTERNATE_BYTES");
        check(route.readIfApproved(nextSource,b,0,7)==7,
            "NEXT_ALTERNATE_READS");
        check(route.readStatusForSource(nextSource)==1,
            "NEXT_POSITIVE_READ_IS_SOURCE_SCOPED");
        check(route.closeIfApproved(nextSource),"NEXT_ALTERNATE_CLOSES");
        check(!route.armApproved(1,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "NEXT_CANNOT_REUSE_OLD_SIGNED_SELECTION_GENERATION");

        // Regression: a new setter may run before the previous renderer
        // closes its exact, already approved DataSource. Keep only the
        // existing cursor, never a new open or grant on the old identity.
        Factory overlapFactory=new Factory();
        NativeExoAlternateByteRoute overlap=new NativeExoAlternateByteRoute(overlapFactory);
        Object previous=new Object(),next=new Object(),unrelated=new Object();
        check(overlap.armApproved(10,previous,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"OVERLAP_FIRST_GRANT");
        check(overlap.openIfApproved(previous,0)==overlapFactory.data.length,
            "OVERLAP_FIRST_OPEN");
        check(overlap.readIfApproved(previous,b,0,3)==3,"OVERLAP_FIRST_READ");
        NativeEarlySourceLifecycleBridge originalSelection=new NativeEarlySourceLifecycleBridge(
            ()->100L,overlap,()->now);
        originalSelection.invalidated(11);
        check(!overlapFactory.instances.get(0).closed,
            "SETTER_SUPERSESSION_DOES_NOT_TRUNCATE_COMMITTED_CURSOR");
        check(overlap.readStatusForSource(previous)==1,
            "SUPERSEDED_EXACT_READ_WITNESS_RETAINED");
        boolean reopenRejected=false;
        try {overlap.openIfApproved(previous,0);}
        catch(IOException expected) {reopenRejected=true;}
        check(reopenRejected,"SUPERSEDED_SOURCE_CANNOT_REOPEN");
        check(!overlap.armApproved(11,previous,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"SUPERSEDED_SOURCE_CANNOT_REARM");
        check(overlap.armApproved(11,next,"39949113","42","main",
            180000,nextGrant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"OVERLAP_INDEPENDENT_EXACT_NEXT_GRANT");
        check(overlap.openIfApproved(next,0)==overlapFactory.data.length,
            "OVERLAP_SECOND_OPEN");
        check(overlap.readIfApproved(previous,b,0,3)==3
                && "IKO".equals(new String(b,0,3,StandardCharsets.US_ASCII)),
            "OLD_CURSOR_CONTINUES_ITS_OWN_BYTES");
        check(overlap.readIfApproved(next,b,0,3)==3
                && "CEL".equals(new String(b,0,3,StandardCharsets.US_ASCII)),
            "NEXT_CURSOR_INDEPENDENT");
        check(overlap.readIfApproved(unrelated,b,0,3)==null,
            "UNRELATED_NEVER_GETS_ALTERNATE_BYTES");
        check(overlap.closeIfApproved(previous)
                && overlapFactory.instances.get(0).closed
                && !overlapFactory.instances.get(1).closed,
            "NATIVE_CLOSE_RETIRES_ONLY_ITS_OWN_CURSOR");
        boolean closedReadRejected=false;
        try {overlap.readIfApproved(previous,b,0,3);}
        catch(IOException expected){closedReadRejected=true;}
        check(closedReadRejected,"CLOSED_DRAIN_NEVER_FALLS_BACK");
        check(overlap.closeIfApproved(next),"OVERLAP_NEXT_CLOSE");

        Factory broken=new Factory();
        broken.fail=true;
        NativeExoAlternateByteRoute beforeAnyByte=
            new NativeExoAlternateByteRoute(broken);
        check(beforeAnyByte.armApproved(3,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"SIGNED_GRANT_ACCEPTED");
        check(beforeAnyByte.openIfApproved(yandexDataSource,0)==null,
            "FAILED_FIRST_ALT_OPEN_RETURNS_CONTROL_TO_ORIGINAL");
        check(beforeAnyByte.openIfApproved(yandexDataSource,0)==null,
            "FAILED_ALT_SOURCE_NOT_REARMED");
        check(!beforeAnyByte.armApproved(3,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),
            "FAILED_OPEN_CANNOT_REARM_SAME_SELECTION");
        Factory drop=new Factory();
        NativeExoAlternateByteRoute afterAudio=new NativeExoAlternateByteRoute(drop);
        check(afterAudio.armApproved(4,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"GRANT_ACCEPTED");
        check(afterAudio.openIfApproved(yandexDataSource,0)!=null,
            "ALTERNATE_OPENED");
        drop.fail=true;
        boolean threw=false;
        try {afterAudio.openIfApproved(yandexDataSource,2);}
        catch(IOException expected){threw=true;}
        check(threw,"AFTER_ALT_BYTES_NO_UNSAFE_ORIGINAL_MIXING");
        boolean noOriginalMix=false;
        try {afterAudio.readIfApproved(yandexDataSource,b,0,2);}
        catch(IOException expected) {noOriginalMix=true;}
        // Failed seek cancels old alternate; caller must never silently
        // claim fresh original bytes inside that same decoder stream.
        boolean staleSeekRejected=false;
        try {afterAudio.openIfApproved(yandexDataSource,0);}
        catch(IOException expected){staleSeekRejected=true;}
        check(staleSeekRejected && noOriginalMix,
            "FAILED_SEEK_CAN_NEVER_RESUME_ORIGINAL_AUDIO_BYTES");
        check(afterAudio.closeIfApproved(yandexDataSource),
            "FAILED_SEEK_ALT_STILL_OWNS_VENDOR_CLOSE");

        // A slow alternate HTTPS open may be in progress while Next/Stop
        // invalidates the old native selection. Never resume original bytes
        // into the superseded decoder after that cancellation.
        final java.util.concurrent.CountDownLatch insideOpen=
            new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch releaseOpen=
            new java.util.concurrent.CountDownLatch(1);
        NativeExoAlternateByteRoute pending=new NativeExoAlternateByteRoute(
            (urlValue,mime)->new NativeExoAlternateByteRoute.Cursor() {
                public long open(long start) throws IOException {
                    insideOpen.countDown();
                    try {
                        if(!releaseOpen.await(3,java.util.concurrent.TimeUnit.SECONDS))
                            throw new IOException("fixture_timeout");
                    } catch(InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        throw new IOException("fixture_interrupted",ex);
                    }
                    return 32;
                }
                public int read(byte[] buffer,int start,int length) {return -1;}
                public void close() {}
            });
        check(pending.armApproved(5,yandexDataSource,"42884423","41","main",
            180000,grant,"https://audio.example",now,
            NativeSourceGate.Choice.ALTERNATE),"PENDING_GRANT_ARMED");
        final java.util.concurrent.atomic.AtomicBoolean cancelledOpenThrew=
            new java.util.concurrent.atomic.AtomicBoolean();
        final java.util.concurrent.atomic.AtomicBoolean staleOriginalFallback=
            new java.util.concurrent.atomic.AtomicBoolean();
        Thread slow=new Thread(()->{
            try {
                Long opened=pending.openIfApproved(yandexDataSource,0);
                staleOriginalFallback.set(opened==null || opened>=0);
            } catch(IOException expected) {
                cancelledOpenThrew.set(true);
            }
        });
        slow.start();
        check(insideOpen.await(3,java.util.concurrent.TimeUnit.SECONDS),
            "ALT_OPEN_ACTUALLY_PENDING");
        pending.cancelForNext();
        releaseOpen.countDown();
        slow.join(3000);
        check(!slow.isAlive() && cancelledOpenThrew.get()
                && !staleOriginalFallback.get(),
            "NEXT_CANCELLED_OPEN_NEVER_FALLS_THROUGH_TO_STALE_VENDOR");

        originalOpenedSourceNeverUpgrades(grant,now);
        unexpectedCommittedReadNeverFallsBack(grant,now);
        boundedDataSpecRegression(grant,now);
        owner2010FiniteFirstOpen(url,expiration,now);
        overlappingPendingOpen(grant,nextGrant,now);
        cancelledRead(grant,now);
        System.out.println("NATIVE_EXO_PENDING_OPEN_AND_CANCELLED_READ_PASS");
        actualHttpsSuffixContract();
        System.out.println("NATIVE_EXO_SINGLE_PLAYER_ENCODED_BYTES_ROUTE_PASS");
    }
}
