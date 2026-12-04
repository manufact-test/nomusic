import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;
import pro.celikom.yandex.nativehooklab.NativeDeferredDataSourceFactory;
import pro.celikom.yandex.nativehooklab.NativeExactTransferListenerBridge;

public final class NativeProxyDataSourceFactoryTest {
    public interface SyntheticFactory {
        SyntheticDataSource a();
    }
    public interface SyntheticReader {
        int read(byte[] buffer, int offset, int length) throws IOException;
    }
    public interface SyntheticDataSource extends SyntheticReader {
        long b(SyntheticDataSpec spec) throws IOException;
        Map<String, List<String>> c();
        void close() throws IOException;
        URI getUri();
        void p(SyntheticListener listener);
    }
    public interface SyntheticListener {}
    // Exo-like four transfer callbacks; names are deliberately opaque and
    // not distinguishable for init/start/end by method signatures.
    public interface SyntheticAncestorIssuerListener extends SyntheticListener {
        void q(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
        void r(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
        void s(SyntheticReader source,SyntheticDataSpec spec,
                boolean network,int count);
        void t(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
    }
    public interface SyntheticIssuerListener extends SyntheticListener {
        void q(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
        void r(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
        void s(SyntheticDataSource source,SyntheticDataSpec spec,
                boolean network,int count);
        void t(SyntheticDataSource source,SyntheticDataSpec spec,boolean network);
    }
    public static final class SyntheticDataSpec {
        final long position;
        final long length;
        SyntheticDataSpec(long position,long length) {
            this.position=position;
            this.length=length;
        }
    }

    private static int tests;
    private static void yes(boolean value,String reason) {
        tests++;
        if(!value)throw new AssertionError(reason+" (#"+tests+")");
    }
    private static void bytes(byte[] actual,String expected,String reason) {
        yes(new String(actual).equals(expected),reason);
    }

    private static final class Events
            implements NativeProxyDataSourceFactory.TransferListenerBridge {
        int initializing;
        int starts;
        int bytes;
        int ends;
        final List<String> order=new ArrayList<>();
        @Override public void onInitializing(Object listener,Object source,Object spec) {
            initializing++;order.add("init");
        }
        @Override public void onStart(Object listener,Object source,Object spec) {
            starts++;order.add("start");
        }
        @Override public void onBytesTransferred(
                Object listener,Object source,Object spec,int count) {
            bytes+=count;order.add("bytes:"+count);
        }
        @Override public void onEnd(Object listener,Object source,Object spec) {
            ends++;order.add("end");
        }
    }


    /** Deterministic owner Next/pause callbacks at transfer boundaries. */
    private static final class RacyEvents
            implements NativeProxyDataSourceFactory.TransferListenerBridge {
        final Runnable nextOnStart, nextOnBytes;
        int initializing,starts,bytes,ends;
        RacyEvents(Runnable nextOnStart,Runnable nextOnBytes) {
            this.nextOnStart=nextOnStart;
            this.nextOnBytes=nextOnBytes;
        }
        @Override public void onInitializing(Object listener,Object source,Object spec) {
            initializing++;
        }
        @Override public void onStart(Object listener,Object source,Object spec) {
            starts++;
            if(nextOnStart!=null)nextOnStart.run();
        }
        @Override public void onBytesTransferred(
                Object listener,Object source,Object spec,int count) {
            bytes+=count;
            if(nextOnBytes!=null)nextOnBytes.run();
        }
        @Override public void onEnd(Object listener,Object source,Object spec) {
            ends++;
        }
    }

    private static File file(byte[] content) throws Exception {
        File file=File.createTempFile("celikom-proxy-source-",".bin");
        Files.write(file.toPath(),content);
        file.deleteOnExit();
        return file;
    }

    private static SyntheticFactory factory(File file, long generation,
            java.util.function.BooleanSupplier current, Events events) {
        return (SyntheticFactory) NativeProxyDataSourceFactory.create(
                SyntheticFactory.class.getClassLoader(),
                SyntheticFactory.class,SyntheticDataSource.class,SyntheticDataSpec.class,
                () -> new NativeProxyDataSourceFactory.Binding(
                        file,generation,"track-1","album-1","edition-1",current),
                spec -> {
                    SyntheticDataSpec data=(SyntheticDataSpec)spec;
                    return new NativeProxyDataSourceFactory.Range(
                            data.position,data.length);
                },
                File::toURI,events);
    }

    public static void main(String[] args) throws Exception {
        File file=file("abcdefghij".getBytes());
        Events events=new Events();
        final boolean[] current={true};
        SyntheticFactory factory=factory(file,1,()->current[0],events);

        SyntheticDataSource first=factory.a();
        SyntheticDataSource second=factory.a();
        yes(first!=second,"Factory returns a fresh DataSource proxy per call");

        SyntheticListener listener=new SyntheticListener(){};
        first.p(listener);
        long opened=first.b(new SyntheticDataSpec(2,3));
        yes(opened==3,"open returns bounded remaining bytes");
        yes(first.getUri().equals(file.toURI()),"getUri returns local file URI");
        yes(first.c().isEmpty(),"response headers are empty for local file");

        byte[] buffer=new byte[8];
        int n1=first.read(buffer,0,2);
        yes(n1==2,"first read returns requested bounded chunk");
        bytes(new byte[]{buffer[0],buffer[1]},"cd","read begins at DataSpec position");
        int n2=first.read(buffer,2,4);
        yes(n2==1,"read never crosses DataSpec length");
        bytes(new byte[]{buffer[2]},"e","bounded final byte is correct");
        yes(first.read(buffer,0,1)==-1,"end of DataSpec returns end-of-input");
        first.close();
        first.close();
        yes(events.initializing==1&&events.starts==1&&events.bytes==3&&events.ends==1,
                "transfer listener lifecycle is balanced and byte counts exact");
        yes(events.order.equals(List.of("init","start","bytes:2","bytes:1","end")),
                "transfer listener event order follows source lifecycle");

        try {
            first.read(buffer,0,1);
            throw new AssertionError("read after close unexpectedly accepted");
        } catch(IOException expected) { tests++; }

        long rest=second.b(new SyntheticDataSpec(7,-1));
        yes(rest==3,"unknown DataSpec length reads to file EOF");
        yes(second.read(buffer,0,8)==3,"unknown length read is capped by file EOF");
        yes(new String(buffer,0,3).equals("hij"),"seek position is honored on second source");
        yes(second.read(buffer,0,1)==-1,"EOF is stable");
        second.close();

        SyntheticDataSource beyond=factory.a();
        try {
            beyond.b(new SyntheticDataSpec(100,1));
            throw new AssertionError("open beyond EOF unexpectedly accepted");
        } catch(EOFException expected) { tests++; }

        SyntheticDataSource zero=factory.a();
        yes(zero.b(new SyntheticDataSpec(4,0))==0,"zero-length range opens empty");
        yes(zero.read(buffer,0,1)==-1,"zero-length range immediately ends");
        zero.close();

        current[0]=false;
        try {
            factory.a();
            throw new AssertionError("factory created a source for a stale binding");
        } catch(IllegalStateException expected) { tests++; }

        current[0]=true;
        SyntheticDataSource staleBeforeOpen=factory.a();
        current[0]=false;
        try {
            staleBeforeOpen.b(new SyntheticDataSpec(0,-1));
            throw new AssertionError("stale binding unexpectedly opened");
        } catch(IOException expected) { tests++; }

        current[0]=true;
        SyntheticDataSource staleAfterOpen=factory.a();
        staleAfterOpen.b(new SyntheticDataSpec(0,-1));
        current[0]=false;
        try {
            staleAfterOpen.read(buffer,0,1);
            throw new AssertionError("binding changed during read unexpectedly accepted");
        } catch(IOException expected) { tests++; }
        staleAfterOpen.close();

        // Source-first admission must not damage the original playback
        // when there is no exact Track/queue/file match. The original factory
        // is invoked only on the absent or stale binding path.
        final int[] originalCalls={0};
        SyntheticDataSource publisherDataSource=
                (SyntheticDataSource)java.lang.reflect.Proxy.newProxyInstance(
                        SyntheticDataSource.class.getClassLoader(),
                        new Class<?>[]{SyntheticDataSource.class},
                        (proxy,method,callArgs) -> {
                            if (method.getName().equals("toString")) return "publisher";
                            if (method.getName().equals("hashCode"))
                                return System.identityHashCode(proxy);
                            if (method.getName().equals("equals"))
                                return proxy==callArgs[0];
                            if (method.getReturnType()==long.class) return 0L;
                            if (method.getReturnType()==int.class) return -1;
                            if (method.getReturnType()==URI.class) return file.toURI();
                            if (Map.class.isAssignableFrom(method.getReturnType()))
                                return java.util.Collections.emptyMap();
                            return null;
                        });
        SyntheticFactory publisherFactory=() -> {
            originalCalls[0]++;
            return publisherDataSource;
        };
        NativeProxyDataSourceFactory.DataSpecRangeReader rangeReader =
                spec -> new NativeProxyDataSourceFactory.Range(
                        ((SyntheticDataSpec)spec).position,
                        ((SyntheticDataSpec)spec).length);
        SyntheticFactory unmatched=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,() -> null,
                        rangeReader,File::toURI,events);
        yes(unmatched.a()==publisherDataSource,
                "unmatched selection delegates to exact original source");
        yes(originalCalls[0]==1,
                "fallback creates original once without extra check/retry");
        SyntheticFactory throwing=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> { throw new IllegalStateException("unknown selection"); },
                        rangeReader,File::toURI,events);
        yes(throwing.a()==publisherDataSource,
                "resolver failure falls back to original without stopping music");
        yes(originalCalls[0]==2,
                "resolver failure invokes original exactly once");
        SyntheticFactory approved=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,5,"track-1","album-1","edition-1",()->true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource alternate=approved.a();
        yes(alternate!=publisherDataSource,
                "only approved exact selection creates a replacement source");
        yes(originalCalls[0]==2,
                "approved replacement never invokes publisher fallback");
        alternate.b(new SyntheticDataSpec(1,2));
        yes(alternate.read(buffer,0,2)==2
                && new String(buffer,0,2).equals("bc"),
                "approved replacement DataSpec position and read remain correct");
        alternate.close();
        SyntheticFactory stale=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,6,"track-1","album-1","edition-1",()->false),
                        rangeReader,File::toURI,events);
        yes(stale.a()==publisherDataSource,
                "superseded generation returns original instead of throwing");
        yes(originalCalls[0]==3,
                "superseded generation does not re-open or retry source");

        // A missing/empty local asset must be declined at Factory admission,
        // not selected and then failed after DataSource.open().
        File missing=File.createTempFile("celikom-missing-source-",".bin");
        yes(missing.delete(),"missing fixture path removed before admission");
        File empty=File.createTempFile("celikom-empty-source-",".bin");
        empty.deleteOnExit();
        SyntheticFactory missingSource=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                missing,7,"track-1","album-1","edition-1",()->true),
                        rangeReader,File::toURI,events);
        yes(missingSource.a()==publisherDataSource,
                "missing local file selects original source before open");
        SyntheticFactory emptySource=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                empty,8,"track-1","album-1","edition-1",()->true),
                        rangeReader,File::toURI,events);
        yes(emptySource.a()==publisherDataSource,
                "zero-byte local file selects original source before open");
        yes(originalCalls[0]==5,"each absent asset causes exactly one fallback");

        // Source may become stale BETWEEN Factory.a() and DataSource.open().
        // A whole-source publisher fallback is safe here because no alternate
        // open/read has ever succeeded on this DataSource instance.
        final boolean[] preOpenCurrent={true};
        SyntheticFactory preOpenStale=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,9,"track-1","album-1","edition-1",
                                () -> preOpenCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource preOpenCandidate=preOpenStale.a();
        yes(originalCalls[0]==5,"local Factory does not eagerly call publisher");
        preOpenCurrent[0]=false;
        yes(preOpenCandidate.b(new SyntheticDataSpec(0,-1))==0,
                "stale after factory admission reverts to whole original source");
        yes(preOpenCandidate.getUri().equals(file.toURI())
                && preOpenCandidate.read(buffer,0,1)==-1,
                "fallback URI and read forwarded to publisher");
        preOpenCandidate.close();
        yes(originalCalls[0]==6,"publisher fallback constructed once at first open");

        File disappeared=file("before-open".getBytes());
        SyntheticFactory disappearing=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                disappeared,10,"track-1","album-1","edition-1",
                                () -> true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource disappearingSource=disappearing.a();
        yes(disappeared.delete(),"fixture disappears after factory admission");
        yes(disappearingSource.b(new SyntheticDataSpec(0,-1))==0,
                "disappeared file before open selects one original source");
        disappearingSource.close();
        yes(originalCalls[0]==7,"file race invokes original factory once");

        final boolean[] committedCurrent={true};
        SyntheticFactory committedFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,11,"track-1","album-1","edition-1",
                                () -> committedCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource committed=committedFactory.a();
        yes(committed.b(new SyntheticDataSpec(0,-1))==file.length(),
                "alternate opened successfully before queue change");
        yes(committed.read(buffer,0,1)==1,
                "alternate bytes already entered one decoder stream");
        committed.close();
        committedCurrent[0]=false;
        try {
            committed.b(new SyntheticDataSpec(0,-1));
            throw new AssertionError("post-alternate-open source switched to publisher");
        } catch(IOException expected) { tests++; }
        yes(originalCalls[0]==7,
                "after alternate commit no publisher fallback can mix streams");


        // Race at first open: binding expired only AFTER factory admission
        // and the immediate pre-open test, before the actual source opened.
        final int[] validityChecks={0};
        SyntheticFactory expiresDuringOpen=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,12,"track-1","album-1","edition-1",
                                () -> ++validityChecks[0] <= 2),
                        rangeReader,File::toURI,events);
        SyntheticDataSource expiresCandidate=expiresDuringOpen.a();
        yes(expiresCandidate.b(new SyntheticDataSpec(0,-1))==0,
                "generation expires during first open: whole publisher fallback");
        expiresCandidate.close();
        yes(originalCalls[0]==8,"stale at open creates exactly one original source");

        // Deliberately change the file during the original DataSpec parsing
        // callback: it was present during both admission checks.
        File missingAtOpen=file("truncated-test".getBytes());
        SyntheticFactory deleteBetweenChecks=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                missingAtOpen,13,"track-1","album-1",
                                "edition-1",()->true),
                        spec -> {
                            if(!missingAtOpen.delete())
                                throw new IOException("FIXTURE_DELETE_FAILED");
                            return rangeReader.read(spec);
                        },
                        File::toURI,events);
        SyntheticDataSource missingAtOpenCandidate=deleteBetweenChecks.a();
        yes(missingAtOpenCandidate.b(new SyntheticDataSpec(0,-1))==0,
                "asset removed inside source open: whole publisher fallback");
        missingAtOpenCandidate.close();
        yes(originalCalls[0]==9,
                "race at source open delegates original Factory exactly once");

        File truncatedAtOpen=file("long-alternate".getBytes());
        SyntheticFactory truncateBetweenChecks=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                truncatedAtOpen,14,"track-1","album-1",
                                "edition-1",()->true),
                        spec -> {
                            Files.write(truncatedAtOpen.toPath(),new byte[0]);
                            return rangeReader.read(spec);
                        },
                        File::toURI,events);
        SyntheticDataSource truncatedAtOpenCandidate=truncateBetweenChecks.a();
        yes(truncatedAtOpenCandidate.b(new SyntheticDataSpec(3,-1))==0,
                "file truncated before first open: original source wins as one stream");
        truncatedAtOpenCandidate.close();
        yes(originalCalls[0]==10,
                "truncated asset race invokes original Factory exactly once");


        // #179: A signed local file shorter than the exact publisher
        // DataSpec length must not report a shortened SUCCESS. That would
        // produce silent partial audio or premature clean EOS. Only a source
        // that has never committed local bytes can use whole original audio.
        File shortAsset=file("abc".getBytes());
        final int[] shortOriginalCreates={0};
        SyntheticFactory shortPublisher=() -> {
            shortOriginalCreates[0]++;
            return publisherDataSource;
        };
        SyntheticFactory shortSourceFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,shortPublisher,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                shortAsset,297,"track-short","album-short",
                                "edition-short",()->true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource shortBeforeCommit=shortSourceFactory.a();
        yes(shortBeforeCommit.b(new SyntheticDataSpec(1,4))==0
                && shortOriginalCreates[0]==1
                && shortBeforeCommit.read(buffer,0,1)==-1,
                "short local file must fall back to whole publisher before commit");
        shortBeforeCommit.close();
        SyntheticDataSource shortAfterCommit=shortSourceFactory.a();
        yes(shortAfterCommit.b(new SyntheticDataSpec(1,2))==2
                && shortAfterCommit.read(buffer,0,2)==2
                && new String(buffer,0,2).equals("bc"),
                "exact in-bounds local range commits and reads correctly");
        shortAfterCommit.close();
        boolean shortAfterCommitRejected=false;
        try {shortAfterCommit.b(new SyntheticDataSpec(0,4));}
        catch(EOFException expected) {
            shortAfterCommitRejected="AUTHORIZED_LOCAL_SOURCE_TOO_SHORT_FOR_DATASPEC"
                    .equals(expected.getMessage());
        }
        yes(shortAfterCommitRejected && shortOriginalCreates[0]==1,
                "short fixed range AFTER local commit cannot switch to publisher");
        shortAfterCommit.close();
        SyntheticFactory noFallbackShort=(SyntheticFactory)
                NativeProxyDataSourceFactory.create(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                shortAsset,298,"track-short","album-short",
                                "edition-short",()->true),
                        rangeReader,File::toURI,events);
        boolean sourceWithoutFallbackRejected=false;
        try {noFallbackShort.a().b(new SyntheticDataSpec(0,8));}
        catch(EOFException expected) {sourceWithoutFallbackRejected=true;}
        yes(sourceWithoutFallbackRejected && shortOriginalCreates[0]==1,
                "short exact range with no original fallback fails closed");

        // Range parsing errors are not missing-file errors. Never mask them
        // by falling back to the publisher or initiating a second open.
        SyntheticFactory malformedDataSpec=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,15,"track-1","album-1","edition-1",()->true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource malformedCandidate=malformedDataSpec.a();
        boolean malformedRejected=false;
        try {
            malformedCandidate.b(new SyntheticDataSpec(-1,4));
        } catch(IllegalArgumentException expected) {
            malformedRejected=true;
        }
        yes(malformedRejected && originalCalls[0]==10,
                "malformed DataSpec never invokes original fallback");
        malformedCandidate.close();

        // A nonzero publisher uriPositionOffset is a VALID original DataSpec,
        // but cannot safely address a different local asset. Preserve normal
        // Yandex playback by delegating the whole source before first local
        // open. Never delegate it AFTER an alternate source has succeeded.
        final int[] incompatibleFallbackCalls={0};
        SyntheticFactory incompatibleOriginal=() -> {
            incompatibleFallbackCalls[0]++;
            return publisherDataSource;
        };
        NativeProxyDataSourceFactory.DataSpecRangeReader incompatibleReader =
                spec -> {
                    SyntheticDataSpec item=(SyntheticDataSpec)spec;
                    if(item.position==9)
                        throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                    return rangeReader.read(spec);
                };
        SyntheticFactory incompatibleFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,incompatibleOriginal,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,151,"track-1","album-1","edition-1",
                                () -> true),
                        incompatibleReader,File::toURI,events);
        SyntheticDataSource validPublisherSpec=incompatibleFactory.a();
        yes(validPublisherSpec.b(new SyntheticDataSpec(9,-1))==0,
                "incompatible local coordinates use intact publisher source");
        yes(validPublisherSpec.read(buffer,0,1)==-1,
                "publisher receives read calls after unsupported local offset");
        validPublisherSpec.close();
        yes(incompatibleFallbackCalls[0]==1,
                "unsupported local DataSpec creates original exactly once");

        SyntheticDataSource alternateCommitted=incompatibleFactory.a();
        yes(alternateCommitted.b(new SyntheticDataSpec(1,2))==2,
                "independent local stream opens with valid local coordinates");
        yes(alternateCommitted.read(buffer,0,2)==2,
                "local bytes enter decoder-facing source before second open");
        boolean incompatibleAfterCommitRejected=false;
        try {
            alternateCommitted.b(new SyntheticDataSpec(9,-1));
        } catch(IOException expected) {
            incompatibleAfterCommitRejected=true;
        }
        yes(incompatibleAfterCommitRejected,
                "unsupported DataSpec after local open cannot switch to publisher");
        alternateCommitted.close();
        yes(incompatibleFallbackCalls[0]==1,
                "after alternate commit no publisher bytes can mix into stream");


        // Next may happen while the alternate file is being opened,
        // after both early checks but before committing the source.
        final int[] openEpochChecks={0};
        SyntheticFactory nextDuringOpen=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,16,"track-1","album-1","edition-1",
                                () -> ++openEpochChecks[0] <= 3),
                        rangeReader,File::toURI,events);
        SyntheticDataSource nextAtOpen=nextDuringOpen.a();
        yes(nextAtOpen.b(new SyntheticDataSpec(1,3))==0,
                "generation changed before publishing alternate open: original source");
        nextAtOpen.close();
        yes(originalCalls[0]==11,
                "late open epoch invalidation makes one whole-source fallback");

        final int[] readEpochChecks={0};
        SyntheticFactory nextDuringRead=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,17,"track-1","album-1","edition-1",
                                () -> ++readEpochChecks[0] <= 7),
                        rangeReader,File::toURI,events);
        SyntheticDataSource nextAtRead=nextDuringRead.a();
        yes(nextAtRead.b(new SyntheticDataSpec(0,4))==4,
                "source opens while first playback epoch is still selected");
        boolean staleReadRejected=false;
        try {
            nextAtRead.read(buffer,0,4);
        } catch(IOException expected) {
            staleReadRejected=true;
        }
        yes(staleReadRejected,
                "Next between file read and return rejects stale alternate bytes");
        nextAtRead.close();
        yes(originalCalls[0]==11,
                "Next during a committed read must never mix publisher bytes");

        // Never retry the original Factory when it throws: the error is from
        // the original source creation, not from resolving the binding.
        final int[] failedOriginalCalls={0};
        final IllegalStateException originalFailure=
                new IllegalStateException("ORIGINAL_SOURCE_FAILED");
        SyntheticFactory failingOriginal=() -> {
            failedOriginalCalls[0]++;
            throw originalFailure;
        };
        SyntheticFactory failingFallback=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,failingOriginal,() -> null,
                        rangeReader,File::toURI,events);
        try {
            failingFallback.a();
            throw new AssertionError("original exception unexpectedly hidden");
        } catch(IllegalStateException expected) {
            yes(expected==originalFailure,
                    "original Factory exception identity is preserved");
        }
        yes(failedOriginalCalls[0]==1,
                "original Factory is not retried on its RuntimeException");

        try {
            NativeProxyDataSourceFactory.createWithOriginalFallback(
                    SyntheticFactory.class.getClassLoader(),
                    SyntheticFactory.class,SyntheticDataSource.class,
                    SyntheticDataSpec.class,new Object(),() -> null,
                    rangeReader,File::toURI,events);
            throw new AssertionError("incorrect original factory accepted");
        } catch(IllegalArgumentException expected) { tests++; }



        // #181: onInitializing can synchronously close the source. It must
        // never be followed by onStart, and onEnd is illegal before start.
        final SyntheticDataSource[] initCloseSource={null};
        final int[] initCloseCounts={0,0,0};
        NativeProxyDataSourceFactory.TransferListenerBridge closeDuringInit=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {
                initCloseCounts[0]++;
                try {initCloseSource[0].close();}
                catch(IOException unexpected) {throw new IllegalStateException(unexpected);}
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                initCloseCounts[1]++;
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                initCloseCounts[2]++;
            }
        };
        int beforeInitCancellationOriginal=originalCalls[0];
        SyntheticFactory initCloseFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,299,"track-init-close","album-init-close",
                                "edition-init-close",()->true),
                        rangeReader,File::toURI,closeDuringInit);
        initCloseSource[0]=initCloseFactory.a();
        initCloseSource[0].p(new SyntheticListener(){});
        initCloseSource[0].p(new SyntheticListener(){});
        boolean initCloseRejected=false;
        try {initCloseSource[0].b(new SyntheticDataSpec(1,3));}
        catch(IOException expected) {initCloseRejected=true;}
        yes(initCloseRejected && initCloseCounts[0]==1
                && initCloseCounts[1]==0 && initCloseCounts[2]==0,
                "close during initializing sends neither start nor premature end");
        yes(originalCalls[0]==beforeInitCancellationOriginal,
                "onInitializing close cannot revert to publisher source");
        initCloseSource[0].close();

        // #181: Next during initializing invalidates source before start
        // even when a second listener is queued.
        final boolean[] initNextCurrent={true};
        final int[] initNextCounts={0,0,0};
        NativeProxyDataSourceFactory.TransferListenerBridge nextDuringInit=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {
                initNextCounts[0]++;initNextCurrent[0]=false;
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                initNextCounts[1]++;
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                initNextCounts[2]++;
            }
        };
        SyntheticFactory initNextFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,300,"track-init-next","album-init-next",
                                "edition-init-next",()->initNextCurrent[0]),
                        rangeReader,File::toURI,nextDuringInit);
        SyntheticDataSource initNextSource=initNextFactory.a();
        initNextSource.p(new SyntheticListener(){});
        initNextSource.p(new SyntheticListener(){});
        boolean initNextRejected=false;
        try {initNextSource.b(new SyntheticDataSpec(0,3));}
        catch(IOException expected) {initNextRejected=true;}
        yes(initNextRejected && initNextCounts[0]==1
                && initNextCounts[1]==0 && initNextCounts[2]==0,
                "Next during initializing cannot notify a stale listener or start");
        yes(originalCalls[0]==beforeInitCancellationOriginal,
                "Next during initializing cannot activate original audio");
        initNextSource.close();

        // #181: A close inside the FIRST onStart should send that listener
        // one balanced end but should not start/end a second listener.
        final SyntheticDataSource[] firstStartCloser={null};
        final int[] firstStartCounts={0,0,0};
        NativeProxyDataSourceFactory.TransferListenerBridge closeAtFirstStart=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {
                firstStartCounts[0]++;
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                firstStartCounts[1]++;
                if(firstStartCounts[1]==1) {
                    try {firstStartCloser[0].close();}
                    catch(IOException unexpected) {throw new IllegalStateException(unexpected);}
                }
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                firstStartCounts[2]++;
            }
        };
        SyntheticFactory firstStartFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,301,"track-start-close","album-start-close",
                                "edition-start-close",()->true),
                        rangeReader,File::toURI,closeAtFirstStart);
        firstStartCloser[0]=firstStartFactory.a();
        firstStartCloser[0].p(new SyntheticListener(){});
        firstStartCloser[0].p(new SyntheticListener(){});
        boolean firstStartRejected=false;
        try {firstStartCloser[0].b(new SyntheticDataSpec(0,3));}
        catch(IOException expected) {firstStartRejected=true;}
        yes(firstStartRejected && firstStartCounts[0]==2
                && firstStartCounts[1]==1 && firstStartCounts[2]==1,
                "onStart reentrant close balances only actually started listener");
        yes(originalCalls[0]==beforeInitCancellationOriginal,
                "multi-listener close cannot mix publisher bytes");
        firstStartCloser[0].close();


        // #182: transfer callbacks are inside DataSource.open(). A callback
        // must never read positive alternate bytes before the outer open has
        // returned a verified current source (even after onStart is emitted).
        final SyntheticDataSource[] earlyReadSource={null};
        final boolean[] initReadDenied={false},startReadDenied={false};
        final int[] earlyReadEvents={0,0,0};
        NativeProxyDataSourceFactory.TransferListenerBridge callbackEarlyRead=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {
                earlyReadEvents[0]++;
                try {earlyReadSource[0].read(new byte[2],0,2);}
                catch(IOException expected) {
                    initReadDenied[0]="DATASOURCE_LOCAL_OPEN_INCOMPLETE"
                            .equals(expected.getMessage());
                }
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                earlyReadEvents[1]++;
                try {earlyReadSource[0].read(new byte[2],0,2);}
                catch(IOException expected) {
                    startReadDenied[0]="DATASOURCE_LOCAL_OPEN_INCOMPLETE"
                            .equals(expected.getMessage());
                }
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                earlyReadEvents[2]++;
            }
        };
        SyntheticFactory callbackReadFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,302,"track-read-open","album-read-open",
                                "edition-read-open",()->true),
                        rangeReader,File::toURI,callbackEarlyRead);
        earlyReadSource[0]=callbackReadFactory.a();
        earlyReadSource[0].p(new SyntheticListener(){});
        yes(earlyReadSource[0].b(new SyntheticDataSpec(1,3))==3
                && initReadDenied[0] && startReadDenied[0],
                "callbacks cannot expose local bytes before successful outer open");
        byte[] completedOpenBytes=new byte[3];
        yes(earlyReadSource[0].read(completedOpenBytes,0,3)==3
                && new String(completedOpenBytes).equals("bcd"),
                "same selected DataSource exposes exact bytes after open returns");
        earlyReadSource[0].close();
        yes(earlyReadEvents[0]==1 && earlyReadEvents[1]==1
                && earlyReadEvents[2]==1,
                "rejected callback reads leave balanced transfer lifecycle");
        yes(originalCalls[0]==beforeInitCancellationOriginal,
                "callback early-read guard cannot invoke original publisher");


        // #183: A transfer callback can synchronously invoke read() on the
        // SAME DataSource. Such a nested read must not consume bytes that the
        // native decoder has not requested. An outer read is still committed
        // and must retain the exact in-order stream.
        final SyntheticDataSource[] callbackNestedRead={null};
        final boolean[] nestedReadDenied={false};
        final int[] nestedBytesCallback={0};
        NativeProxyDataSourceFactory.TransferListenerBridge nestedReadEvents=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {}
            @Override public void onStart(Object l,Object source,Object spec) {}
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {
                nestedBytesCallback[0]++;
                try {
                    callbackNestedRead[0].read(new byte[4],0,4);
                } catch(IOException expected) {
                    nestedReadDenied[0]="REENTRANT_LOCAL_READ"
                            .equals(expected.getMessage());
                }
            }
            @Override public void onEnd(Object l,Object source,Object spec) {}
        };
        SyntheticFactory nestedReadFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,303,"track-nested-read","album-nested-read",
                                "edition-nested-read",()->true),
                        rangeReader,File::toURI,nestedReadEvents);
        callbackNestedRead[0]=nestedReadFactory.a();
        callbackNestedRead[0].p(new SyntheticListener(){});
        yes(callbackNestedRead[0].b(new SyntheticDataSpec(1,6))==6,
                "nested read fixture opens exact local byte source");
        byte[] firstReadChunk=new byte[3],secondReadChunk=new byte[3];
        yes(callbackNestedRead[0].read(firstReadChunk,0,3)==3
                && new String(firstReadChunk).equals("bcd")
                && nestedReadDenied[0] && nestedBytesCallback[0]==1,
                "nested read during bytes callback rejected before consuming bytes");
        nestedReadDenied[0]=false;
        yes(callbackNestedRead[0].read(secondReadChunk,0,3)==3
                && new String(secondReadChunk).equals("efg")
                && nestedReadDenied[0] && nestedBytesCallback[0]==2,
                "next decoder read receives contiguous bytes, not nested-skip");
        yes(callbackNestedRead[0].read(new byte[1],0,1)==-1,
                "nested callback reads cannot advance local DataSpec EOF");
        callbackNestedRead[0].close();


        // #185: Re-opening the same DataSource can notify onEnd for the old
        // stream, and that callback can synchronously perform a NEW seek.
        // The outer open must not overwrite/leak the reentrant new handle.
        final SyntheticDataSource[] onEndReopenSource={null};
        final boolean[] onEndSeekAccepted={false};
        final int[] onEndReopenCount={0};
        NativeProxyDataSourceFactory.TransferListenerBridge onEndReopenEvents=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {}
            @Override public void onStart(Object l,Object source,Object spec) {}
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                if(++onEndReopenCount[0]==1) {
                    try {
                        onEndSeekAccepted[0]=onEndReopenSource[0]
                                .b(new SyntheticDataSpec(7,3))==3;
                    } catch(IOException unexpected) {
                        throw new IllegalStateException(unexpected);
                    }
                }
            }
        };
        int beforeOnEndOriginal=originalCalls[0];
        SyntheticFactory onEndReopenFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,304,"track-end-seek","album-end-seek",
                                "edition-end-seek",()->true),
                        rangeReader,File::toURI,onEndReopenEvents);
        onEndReopenSource[0]=onEndReopenFactory.a();
        onEndReopenSource[0].p(new SyntheticListener(){});
        yes(onEndReopenSource[0].b(new SyntheticDataSpec(0,4))==4,
                "initial local stream ready for onEnd reentrant seek");
        boolean staleOuterSeekDenied=false;
        try {onEndReopenSource[0].b(new SyntheticDataSpec(4,2));}
        catch(IOException expected) {
            staleOuterSeekDenied="DATASOURCE_LOCAL_OPEN_SUPERSEDED"
                    .equals(expected.getMessage());
        }
        byte[] endReopenedBytes=new byte[3];
        yes(staleOuterSeekDenied && onEndSeekAccepted[0]
                && onEndReopenSource[0].read(endReopenedBytes,0,3)==3
                && new String(endReopenedBytes).equals("hij"),
                "onEnd reentrant seek wins; interrupted outer seek preserves new bytes");
        onEndReopenSource[0].close();
        yes(originalCalls[0]==beforeOnEndOriginal,
                "onEnd reentrant seek never requests publisher fallback");

        // #185: Stop from onEnd without a nested seek must also cancel the
        // interrupted open, not restart audio after a synchronous Pause.
        final SyntheticDataSource[] onEndStopSource={null};
        final int[] endStopCount={0};
        NativeProxyDataSourceFactory.TransferListenerBridge onEndStopEvents=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {}
            @Override public void onStart(Object l,Object source,Object spec) {}
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                if(++endStopCount[0]==1) {
                    try {onEndStopSource[0].close();}
                    catch(IOException unexpected) {
                        throw new IllegalStateException(unexpected);
                    }
                }
            }
        };
        SyntheticFactory onEndStopFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,305,"track-end-stop","album-end-stop",
                                "edition-end-stop",()->true),
                        rangeReader,File::toURI,onEndStopEvents);
        onEndStopSource[0]=onEndStopFactory.a();
        onEndStopSource[0].p(new SyntheticListener(){});
        yes(onEndStopSource[0].b(new SyntheticDataSpec(0,2))==2,
                "initial local stream ready for onEnd stop callback");
        boolean endStopCancelledOuter=false;
        try {onEndStopSource[0].b(new SyntheticDataSpec(4,2));}
        catch(IOException expected) {
            endStopCancelledOuter="DATASOURCE_LOCAL_OPEN_SUPERSEDED"
                    .equals(expected.getMessage());
        }
        boolean endStopNoRead=true;
        try {onEndStopSource[0].read(new byte[1],0,1);endStopNoRead=false;}
        catch(IOException expected) {}
        yes(endStopCancelledOuter && endStopNoRead,
                "owner close inside onEnd cancels outer seek without resurrecting audio");
        byte[] resumedEndStop=new byte[2];
        yes(onEndStopSource[0].b(new SyntheticDataSpec(5,2))==2
                && onEndStopSource[0].read(resumedEndStop,0,2)==2
                && new String(resumedEndStop).equals("fg"),
                "a later explicit open can resume cleanly after onEnd-stop");
        onEndStopSource[0].close();
        yes(originalCalls[0]==beforeOnEndOriginal,
                "onEnd stop/resume cannot mix publisher audio");


        // #186: An additional listener registered AFTER the local
        // DataSource.open returned used to remain in listeners but never
        // receive any transfer bytes, because it wasn't in startedLocalListeners.
        final Events addedAfterOpen=new Events();
        SyntheticFactory addedAfterOpenFactory=factory(file,306,()->true,addedAfterOpen);
        SyntheticDataSource afterOpenSource=addedAfterOpenFactory.a();
        SyntheticListener initialListener=new SyntheticListener(){};
        SyntheticListener lateListener=new SyntheticListener(){};
        afterOpenSource.p(initialListener);
        yes(afterOpenSource.b(new SyntheticDataSpec(1,4))==4,
                "post-open listener fixture commits source");
        afterOpenSource.p(lateListener);
        afterOpenSource.p(lateListener);
        byte[] lateRead=new byte[4];
        yes(afterOpenSource.read(lateRead,0,4)==4
                && new String(lateRead).equals("bcde"),
                "late listener does not change decoder byte ordering");
        afterOpenSource.close();
        yes(addedAfterOpen.initializing==2 && addedAfterOpen.starts==2
                && addedAfterOpen.bytes==8 && addedAfterOpen.ends==2,
                "late transfer listener joins current local stream exactly once");
        yes(addedAfterOpen.order.equals(List.of(
                        "init","start","init","start",
                        "bytes:4","bytes:4","end","end")),
                "late listener joins without duplicates or unpaired end");

        // #186: If an owner triggers Stop during the late listener's
        // onInitializing, it must NOT get a start or end for a closed source.
        final SyntheticDataSource[] lateStopSource={null};
        final int[] lateStopEvents={0,0,0};
        NativeProxyDataSourceFactory.TransferListenerBridge lateStopBridge=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            @Override public void onInitializing(Object l,Object source,Object spec) {
                lateStopEvents[0]++;
                if(lateStopEvents[0]==2) {
                    try {lateStopSource[0].close();}
                    catch(IOException unexpected) {
                        throw new IllegalStateException(unexpected);
                    }
                }
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                lateStopEvents[1]++;
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {}
            @Override public void onEnd(Object l,Object source,Object spec) {
                lateStopEvents[2]++;
            }
        };
        SyntheticFactory lateStopFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,307,"track-late-stop","album-late-stop",
                                "edition-late-stop",()->true),
                        rangeReader,File::toURI,lateStopBridge);
        lateStopSource[0]=lateStopFactory.a();
        lateStopSource[0].p(new SyntheticListener(){});
        yes(lateStopSource[0].b(new SyntheticDataSpec(0,2))==2,
                "late-stop fixture opens local source");
        lateStopSource[0].p(new SyntheticListener(){});
        yes(lateStopEvents[0]==2 && lateStopEvents[1]==1
                && lateStopEvents[2]==1,
                "Stop from late initializing ends only previously started listener");
        boolean lateStopReadDenied=false;
        try {lateStopSource[0].read(new byte[1],0,1);}
        catch(IOException expected) {lateStopReadDenied=true;}
        yes(lateStopReadDenied,
                "Stop during late registration cannot resurrect local decoder read");
        lateStopSource[0].close();


        // #188: Four publisher transfer callbacks share a version-pinned ABI.
        // Init/start/end have identical descriptors, so guessing their names
        // would silently permute lifecycle events and break the selected
        // DataSource's transfer observers. Require exact independent mapping.
        NativeExactTransferListenerBridge issuerBridge=
                NativeExactTransferListenerBridge.resolve(
                        SyntheticIssuerListener.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,"q","r","s","t");
        final List<String> issuerTransferOrder=new ArrayList<>();
        SyntheticIssuerListener issuerListener=new SyntheticIssuerListener() {
            @Override public void q(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("local file marked network");
                issuerTransferOrder.add("init");
            }
            @Override public void r(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("local file marked network");
                issuerTransferOrder.add("start");
            }
            @Override public void s(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network,int n) {
                if(network)throw new AssertionError("local file marked network");
                issuerTransferOrder.add("bytes:"+n);
            }
            @Override public void t(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("local file marked network");
                issuerTransferOrder.add("end");
            }
        };
        SyntheticFactory issuerFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,309,"track-issuer-events","album-issuer-events",
                                "edition-issuer-events",()->true),
                        rangeReader,File::toURI,issuerBridge);
        SyntheticDataSource issuerSource=issuerFactory.a();
        issuerSource.p(issuerListener);
        yes(issuerSource.b(new SyntheticDataSpec(1,3))==3
                && issuerSource.read(new byte[3],0,3)==3,
                "exact original-style transfer bridge supports selected local bytes");
        issuerSource.close();
        yes(issuerTransferOrder.equals(List.of(
                        "init","start","bytes:3","end")),
                "explicit issuer mapping preserves start/bytes/end and local network=false");
        boolean issuerAmbiguousDenied=false;
        try {
            NativeExactTransferListenerBridge.resolve(
                    SyntheticIssuerListener.class,SyntheticDataSource.class,
                    SyntheticDataSpec.class,"q","q","s","t");
        } catch(IllegalArgumentException expected) {issuerAmbiguousDenied=true;}
        yes(issuerAmbiguousDenied,
                "ambiguous identical-shaped publisher methods must never be guessed");
        boolean issuerMissingDenied=false;
        try {
            NativeExactTransferListenerBridge.resolve(
                    SyntheticIssuerListener.class,SyntheticDataSource.class,
                    SyntheticDataSpec.class,"q","r","not-original","t");
        } catch(IllegalArgumentException expected) {issuerMissingDenied=true;}
        yes(issuerMissingDenied,
                "unverified publisher transfer method descriptor fails closed");


        // #189: A late listener may register during onInitializing, and
        // another during onStart. The first is not in the original init
        // snapshot; the second is not in the start snapshot. Both must
        // receive one complete lifecycle BEFORE any local decoder bytes.
        final SyntheticDataSource[] nestedAddedSource={null};
        final SyntheticListener listenerA=new SyntheticListener(){};
        final SyntheticListener listenerB=new SyntheticListener(){};
        final SyntheticListener listenerC=new SyntheticListener(){};
        final List<String> nestedAddedOrder=new ArrayList<>();
        NativeProxyDataSourceFactory.TransferListenerBridge nestedAddEvents=
                new NativeProxyDataSourceFactory.TransferListenerBridge() {
            private String tag(Object listener) {
                return listener==listenerA?"A":listener==listenerB?"B":"C";
            }
            @Override public void onInitializing(Object l,Object source,Object spec) {
                nestedAddedOrder.add(tag(l)+":init");
                if(l==listenerA)
                    nestedAddedSource[0].p(listenerB);
            }
            @Override public void onStart(Object l,Object source,Object spec) {
                nestedAddedOrder.add(tag(l)+":start");
                if(l==listenerB)
                    nestedAddedSource[0].p(listenerC);
            }
            @Override public void onBytesTransferred(
                    Object l,Object source,Object spec,int n) {
                nestedAddedOrder.add(tag(l)+":bytes:"+n);
            }
            @Override public void onEnd(Object l,Object source,Object spec) {
                nestedAddedOrder.add(tag(l)+":end");
            }
        };
        SyntheticFactory nestedAddedFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,310,"track-nested-listeners","album-nested-listeners",
                                "edition-nested-listeners",()->true),
                        rangeReader,File::toURI,nestedAddEvents);
        nestedAddedSource[0]=nestedAddedFactory.a();
        nestedAddedSource[0].p(listenerA);
        yes(nestedAddedSource[0].b(new SyntheticDataSpec(1,2))==2,
                "reentrantly registered listeners can join selected local open");
        byte[] nestedAddedBytes=new byte[2];
        yes(nestedAddedSource[0].read(nestedAddedBytes,0,2)==2
                && new String(nestedAddedBytes).equals("bc"),
                "added listeners never consume decoder bytes during incomplete open");
        nestedAddedSource[0].close();
        yes(nestedAddedOrder.equals(List.of(
                        "A:init","A:start","B:init","B:start","C:init","C:start",
                        "A:bytes:2","B:bytes:2","C:bytes:2",
                        "A:end","B:end","C:end")),
                "late onInitializing/onStart registrations have exact balanced lifecycle");


        // #190: The exact signed cuv interface has an unexpected *different*
        // original callback source type for bytes (g73), not m48 like
        // init/start/end. Pin its assignable ancestor without a guessed cast.
        NativeExactTransferListenerBridge ancestorBridge=
                NativeExactTransferListenerBridge.resolve(
                        SyntheticAncestorIssuerListener.class,
                        SyntheticDataSource.class,SyntheticDataSpec.class,
                        SyntheticReader.class,"q","r","s","t");
        final List<String> ancestorEventOrder=new ArrayList<>();
        SyntheticAncestorIssuerListener ancestorListener=
                new SyntheticAncestorIssuerListener() {
            @Override public void q(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("incorrect network");
                ancestorEventOrder.add("init");
            }
            @Override public void r(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("incorrect network");
                ancestorEventOrder.add("start");
            }
            @Override public void s(SyntheticReader source,
                    SyntheticDataSpec spec,boolean network,int n) {
                if(network)throw new AssertionError("incorrect network");
                ancestorEventOrder.add("bytes:"+n);
            }
            @Override public void t(SyntheticDataSource source,
                    SyntheticDataSpec spec,boolean network) {
                if(network)throw new AssertionError("incorrect network");
                ancestorEventOrder.add("end");
            }
        };
        SyntheticFactory ancestorIssuerFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,311,"track-ancestor","album-ancestor",
                                "edition-ancestor",()->true),
                        rangeReader,File::toURI,ancestorBridge);
        SyntheticDataSource ancestorSource=ancestorIssuerFactory.a();
        ancestorSource.p(ancestorListener);
        yes(ancestorSource.b(new SyntheticDataSpec(1,2))==2
                && ancestorSource.read(new byte[2],0,2)==2,
                "issuer bytes callback accepts proven DataSource ancestor");
        ancestorSource.close();
        yes(ancestorEventOrder.equals(List.of(
                        "init","start","bytes:2","end")),
                "exact ancestor descriptor preserves local transfer callbacks");
        boolean unrelatedAncestorDenied=false;
        try {
            NativeExactTransferListenerBridge.resolve(
                    SyntheticAncestorIssuerListener.class,
                    SyntheticDataSource.class,SyntheticDataSpec.class,
                    String.class,"q","r","s","t");
        } catch(IllegalArgumentException expected) {
            unrelatedAncestorDenied=true;
        }
        yes(unrelatedAncestorDenied,
                "unassignable issuer bytes source type fails closed");

        // #10/#13/#14: Next INSIDE a transfer listener is a synchronous
        // source change, not a harmless notification. A successful local open
        // must never silently become an original-source open after the event.
        final boolean[] selectedAtStart={true};
        RacyEvents changedDuringStart=new RacyEvents(
                () -> selectedAtStart[0]=false,null);
        SyntheticFactory startRace=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,21,"track-start","album-start","edition-start",
                                () -> selectedAtStart[0]),
                        rangeReader,File::toURI,changedDuringStart);
        SyntheticDataSource afterStart=startRace.a();
        afterStart.p(new SyntheticListener(){});
        try {
            afterStart.b(new SyntheticDataSpec(1,3));
            throw new AssertionError("Next from onStart returned a stale local open");
        } catch(IOException expected) { tests++; }
        yes(changedDuringStart.initializing==1
                && changedDuringStart.starts==1 && changedDuringStart.ends==1,
                "Next from onStart closes committed local stream exactly once");
        yes(originalCalls[0]==11,
                "Next from onStart never starts original playback on same stream");
        afterStart.close();
        yes(changedDuringStart.ends==1,
                "repeated close after callback Next does not duplicate onEnd");

        // #10/#11/#14: Next INSIDE onBytesTransferred must also revoke the
        // already-read chunk before a positive read result reaches decoder.
        final boolean[] selectedAtBytes={true};
        RacyEvents changedDuringBytes=new RacyEvents(
                null,() -> selectedAtBytes[0]=false);
        SyntheticFactory byteRace=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,22,"track-bytes","album-bytes","edition-bytes",
                                () -> selectedAtBytes[0]),
                        rangeReader,File::toURI,changedDuringBytes);
        SyntheticDataSource afterBytes=byteRace.a();
        afterBytes.p(new SyntheticListener(){});
        yes(afterBytes.b(new SyntheticDataSpec(2,4))==4,
                "local onStart with stable selected queue opens exact range");
        try {
            afterBytes.read(buffer,0,2);
            throw new AssertionError("Next from onBytes returned stale positive read");
        } catch(IOException expected) { tests++; }
        yes(changedDuringBytes.bytes==2 && changedDuringBytes.ends==1,
                "Next from transfer callback refuses the read and closes once");
        afterBytes.close();
        yes(originalCalls[0]==11,
                "no original bytes are mixed after transfer callback Next");

        // #11/#13: Reopen and seek use one local source identity. A missing
        // asset AFTER the first successful local open must NOT downgrade to
        // the publisher on this same DataSource instance.
        File seekFile=file("ABCDEFGHIJKLMNOP".getBytes());
        SyntheticFactory seeks=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                seekFile,23,"track-seek","album-seek","edition-seek",
                                () -> true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource seeked=seeks.a();
        yes(seeked.b(new SyntheticDataSpec(8,3))==3,
                "first seek range has exact remaining length");
        yes(seeked.read(buffer,0,3)==3
                && new String(buffer,0,3).equals("IJK"),
                "first seek returns exact local bytes");
        seeked.close();
        yes(seeked.b(new SyntheticDataSpec(1,2))==2,
                "reopening the same valid selection is supported");
        yes(seeked.read(buffer,0,2)==2
                && new String(buffer,0,2).equals("BC"),
                "reopen seeks without retained file cursor");
        seeked.close();
        yes(seekFile.delete(),"seek fixture deleted after committed local opens");
        try {
            seeked.b(new SyntheticDataSpec(0,3));
            throw new AssertionError("committed replacement downgraded after delete");
        } catch(IOException expected) { tests++; }
        yes(originalCalls[0]==11,
                "deleted committed file cannot trigger original source mixing");

        // #14: Distinct selected tracks never share a DataSource or queue
        // validity; Next revokes only the superseded source.
        File trackB=file("123456".getBytes());
        final boolean[] trackACurrent={true},trackBCurrent={true};
        SyntheticFactory previousTrack=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,24,"track-A","album-A","edition-A",
                                () -> trackACurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticFactory followingTrack=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                trackB,25,"track-B","album-B","edition-B",
                                () -> trackBCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource oldTrack=previousTrack.a();
        SyntheticDataSource newTrack=followingTrack.a();
        yes(oldTrack.b(new SyntheticDataSpec(0,2))==2
                && newTrack.b(new SyntheticDataSpec(2,2))==2,
                "two independently admitted sources retain separate ranges");
        trackACurrent[0]=false;
        try {
            oldTrack.read(buffer,0,1);
            throw new AssertionError("superseded track continued playback");
        } catch(IOException expected) { tests++; }
        yes(newTrack.read(buffer,0,2)==2
                && new String(buffer,0,2).equals("34"),
                "newly selected track continues with its own local bytes");
        oldTrack.close();
        newTrack.close();
        yes(originalCalls[0]==11,
                "no fallback or cross-track byte mixing after Next");


        // #11: A callback can synchronously close the source itself without
        // changing its generation. Open must not report a live handle then.
        final SyntheticDataSource[] closingFromStart={null};
        RacyEvents closeOnStart=new RacyEvents(() -> {
            try { closingFromStart[0].close(); }
            catch(IOException error) { throw new IllegalStateException(error); }
        },null);
        SyntheticFactory startClose=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,26,"track-close","album-close","edition-close",
                                () -> true),
                        rangeReader,File::toURI,closeOnStart);
        closingFromStart[0]=startClose.a();
        closingFromStart[0].p(new SyntheticListener(){});
        try {
            closingFromStart[0].b(new SyntheticDataSpec(1,2));
            throw new AssertionError("onStart close returned a successful open");
        } catch(IOException expected) { tests++; }
        yes(closeOnStart.starts==1 && closeOnStart.ends==1,
                "callback close during open balances listener and rejects handle");
        yes(originalCalls[0]==11,
                "reentrant onStart close never switches to original");

        // #11: A transfer callback closing its own DataSource invalidates
        // the in-flight read even if the Track/queue generation is unchanged.
        final SyntheticDataSource[] closingFromBytes={null};
        RacyEvents closeOnBytes=new RacyEvents(null,() -> {
            try { closingFromBytes[0].close(); }
            catch(IOException error) { throw new IllegalStateException(error); }
        });
        SyntheticFactory byteClose=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,27,"track-closebytes","album-closebytes",
                                "edition-closebytes",() -> true),
                        rangeReader,File::toURI,closeOnBytes);
        closingFromBytes[0]=byteClose.a();
        closingFromBytes[0].p(new SyntheticListener(){});
        yes(closingFromBytes[0].b(new SyntheticDataSpec(0,4))==4,
                "reentrant-read fixture begins with an admitted local source");
        try {
            closingFromBytes[0].read(buffer,0,2);
            throw new AssertionError("read returned positive bytes after callback close");
        } catch(IOException expected) { tests++; }
        yes(closeOnBytes.bytes==2 && closeOnBytes.ends==1,
                "callback close rejects in-flight read and closes once");
        yes(originalCalls[0]==11,
                "reentrant callback close never mixes publisher bytes");

        // Source-first timing: the original factory can exist BEFORE a signed
        // asset is ready. Resolving at Factory.a() loses that still-valid
        // opportunity; the deferred adapter chooses only at the FIRST open.
        final boolean[] deferredReady={false};
        final int[] deferredResolves={0};
        int originalBeforeDeferred=originalCalls[0];
        SyntheticFactory deferred=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> {
                            deferredResolves[0]++;
                            return deferredReady[0]
                                    ? new NativeProxyDataSourceFactory.Binding(
                                            file,280,"track-deferred","album-deferred",
                                            "edition-deferred",()->deferredReady[0])
                                    : null;
                        },rangeReader,File::toURI,events);
        SyntheticDataSource deferredLocal=deferred.a();
        yes(deferredResolves[0]==0 && originalCalls[0]==originalBeforeDeferred,
                "Factory.a creates neither publisher nor alternate before DataSource.open");
        boolean deferredReadBeforeOpenRejected=false;
        try {deferredLocal.read(buffer,0,1);}
        catch(IOException expected) {deferredReadBeforeOpenRejected=true;}
        yes(deferredReadBeforeOpenRejected,
                "deferred source never fabricates bytes before its first open");
        deferredReady[0]=true;
        yes(deferredLocal.b(new SyntheticDataSpec(2,3))==3,
                "asset ready after Factory.a but before first open is admitted");
        yes(deferredResolves[0]==1
                && originalCalls[0]==originalBeforeDeferred,
                "first open resolves once without touching publisher Factory");
        yes(deferredLocal.read(buffer,0,3)==3
                && new String(buffer,0,3).equals("cde"),
                "deferred local source delivers exact signed-file byte range");
        deferredLocal.close();
        deferredReady[0]=false;
        boolean noSourceFlipAfterLocal=false;
        try {deferredLocal.b(new SyntheticDataSpec(0,2));}
        catch(IOException expected) {noSourceFlipAfterLocal=true;}
        yes(noSourceFlipAfterLocal
                && originalCalls[0]==originalBeforeDeferred
                && deferredResolves[0]==1,
                "after local commit, neither a late re-open nor Next switches to publisher");

        SyntheticDataSource deferredPublisher=deferred.a();
        yes(deferredPublisher.b(new SyntheticDataSpec(0,-1))==0,
                "without ready asset the first open uses complete publisher source");
        yes(originalCalls[0]==originalBeforeDeferred+1
                && deferredResolves[0]==2,
                "deferred publisher factory constructs one original source");
        deferredReady[0]=true;
        yes(deferredPublisher.b(new SyntheticDataSpec(1,2))==0
                && originalCalls[0]==originalBeforeDeferred+1
                && deferredResolves[0]==2,
                "late asset after first original open never upgrades or remixes audio");
        deferredPublisher.close();

        final int[] failedDeferredOriginalCalls={0};
        SyntheticFactory failedDeferred=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,
                        (SyntheticFactory)() -> {
                            failedDeferredOriginalCalls[0]++;
                            throw new IllegalStateException("ORIGINAL_FAILED");
                        },
                        () -> null,rangeReader,File::toURI,events);
        SyntheticDataSource failedDeferredSource=failedDeferred.a();
        boolean failedCreation=false;
        try {failedDeferredSource.b(new SyntheticDataSpec(0,-1));}
        catch(IllegalStateException expected) {failedCreation=true;}
        boolean refusedRetry=false;
        try {failedDeferredSource.b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {refusedRetry=true;}
        yes(failedCreation && refusedRetry && failedDeferredOriginalCalls[0]==1,
                "deferred source never retries a failed publisher factory creation");

        // First-open admission is one logical source decision even if two
        // Android load threads enter the same DataSource concurrently.
        // The resolver is held until the second thread has started to
        // reproduce the once-rare first-track and pause/reopen race.
        final java.util.concurrent.CountDownLatch resolverEntered=
                new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch releaseResolver=
                new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch secondStarted=
                new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.atomic.AtomicInteger concurrentResolves=
                new java.util.concurrent.atomic.AtomicInteger();
        final java.util.concurrent.atomic.AtomicInteger concurrentOriginals=
                new java.util.concurrent.atomic.AtomicInteger();
        SyntheticFactory concurrentPublisher=() -> {
            concurrentOriginals.incrementAndGet();
            throw new IllegalStateException("ORIGINAL_MUST_NOT_BE_CREATED");
        };
        SyntheticFactory concurrentFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,concurrentPublisher,
                        () -> {
                            concurrentResolves.incrementAndGet();
                            resolverEntered.countDown();
                            try {
                                if(!releaseResolver.await(5,
                                        java.util.concurrent.TimeUnit.SECONDS))
                                    throw new IllegalStateException("OPEN_RESOLVER_TIMEOUT");
                            } catch(InterruptedException interrupted) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException(interrupted);
                            }
                            return new NativeProxyDataSourceFactory.Binding(
                                    file,29,"track-concurrent","album-concurrent",
                                    "edition-concurrent",()->true);
                        },rangeReader,File::toURI,events);
        SyntheticDataSource concurrent=concurrentFactory.a();
        final long[] concurrentOpenLengths={-1,-1};
        final Throwable[] concurrentFailures=new Throwable[2];
        Thread openOne=new Thread(() -> {
            try {concurrentOpenLengths[0]=concurrent.b(
                    new SyntheticDataSpec(1,4));}
            catch(Throwable failure) {concurrentFailures[0]=failure;}
        },"celikom-test-open-one");
        Thread openTwo=new Thread(() -> {
            secondStarted.countDown();
            try {concurrentOpenLengths[1]=concurrent.b(
                    new SyntheticDataSpec(2,3));}
            catch(Throwable failure) {concurrentFailures[1]=failure;}
        },"celikom-test-open-two");
        openOne.start();
        yes(resolverEntered.await(5,java.util.concurrent.TimeUnit.SECONDS),
                "first deferred open reaches gated source admission");
        openTwo.start();
        yes(secondStarted.await(5,java.util.concurrent.TimeUnit.SECONDS),
                "second decoder thread attempts simultaneous first open");
        releaseResolver.countDown();
        openOne.join(5000);
        openTwo.join(5000);
        yes(!openOne.isAlive() && !openTwo.isAlive()
                && concurrentFailures[0]==null && concurrentFailures[1]==null,
                "concurrent opens finish without duplicate-source failure");
        yes(concurrentOpenLengths[0]==4 && concurrentOpenLengths[1]==3
                && concurrentResolves.get()==1 && concurrentOriginals.get()==0,
                "both opens share one admitted source and one authorized resolution");
        byte[] concurrentBytes=new byte[3];
        yes(concurrent.read(concurrentBytes,0,3)==3
                && new String(concurrentBytes).equals("cde"),
                "after concurrent seek/open only the last authorized local range is read");
        concurrent.close();

        // An authenticated local asset may be truncated by a concurrent
        // cache cleaner or storage failure after DataSource.open(). It must
        // never look like the song ended naturally or switch mid-stream to
        // an unrelated publisher byte source.
        File truncatedDuringRead=file("authenticated-track".getBytes());
        int publisherBeforeTruncation=originalCalls[0];
        SyntheticFactory truncatedReadFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                truncatedDuringRead,30,"track-truncated",
                                "album-truncated","edition-truncated",()->true),
                        rangeReader,File::toURI,events);
        SyntheticDataSource truncatedRead=truncatedReadFactory.a();
        yes(truncatedRead.b(new SyntheticDataSpec(0,-1))==19,
                "verified local source opens full declared length");
        Files.write(truncatedDuringRead.toPath(),new byte[0]);
        boolean earlyEofRejected=false;
        try {truncatedRead.read(buffer,0,4);}
        catch(EOFException expected) {
            earlyEofRejected="AUTHORIZED_LOCAL_SOURCE_TRUNCATED".equals(
                    expected.getMessage());
        }
        yes(earlyEofRejected,
                "truncated original-length local file is an error, never clean EOF");
        boolean closedAfterTruncate=false;
        try {truncatedRead.read(buffer,0,1);}
        catch(IOException expected) {closedAfterTruncate=true;}
        yes(closedAfterTruncate,
                "corrupt local source is closed and cannot leak a second read");
        truncatedRead.close();
        yes(originalCalls[0]==publisherBeforeTruncation,
                "no publisher fallback after alternate bytes had been admitted");

        // Pause/seek can arrive from a transfer listener during onStart.
        // Its second open supersedes the first. The first open must fail,
        // but must NOT clear the new open's DataSpec and remaining bytes.
        final SyntheticDataSource[] reopenedFromStart={null};
        final boolean[] triggerReopen={true};
        final long[] reopenedRange={-1};
        int publisherBeforeReopen=originalCalls[0];
        RacyEvents reentrantSeekEvents=new RacyEvents(() -> {
            if(!triggerReopen[0])return;
            triggerReopen[0]=false;
            try {
                reopenedRange[0]=reopenedFromStart[0].b(
                        new SyntheticDataSpec(4,2));
            } catch(IOException failure) {
                throw new IllegalStateException(failure);
            }
        },null);
        SyntheticFactory reentrantSeekFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,31,"track-reentrant-seek","album-reentrant-seek",
                                "edition-reentrant-seek",()->true),
                        rangeReader,File::toURI,reentrantSeekEvents);
        reopenedFromStart[0]=reentrantSeekFactory.a();
        reopenedFromStart[0].p(new SyntheticListener(){});
        boolean oldOpenAborted=false;
        try {reopenedFromStart[0].b(new SyntheticDataSpec(0,4));}
        catch(IOException expected) {oldOpenAborted=true;}
        yes(oldOpenAborted && reopenedRange[0]==2,
                "old open aborts when listener reopens same source at seek offset");
        byte[] resumedBytes=new byte[3];
        yes(reopenedFromStart[0].read(resumedBytes,0,2)==2
                && new String(resumedBytes,0,2).equals("ef"),
                "newer reentrant seek retains its own live file/range");
        reopenedFromStart[0].close();
        yes(reentrantSeekEvents.starts==2 && reentrantSeekEvents.ends==2,
                "both old and newer local opens balance transfer lifecycle");
        yes(originalCalls[0]==publisherBeforeReopen,
                "reentrant seek never falls back to original publisher bytes");

        // Reentrant seek during the bytes callback must invalidate the old
        // read result without destroying the *new* admitted local source.
        final SyntheticDataSource[] reopenedFromBytes={null};
        final boolean[] triggerBytesSeek={true};
        final long[] bytesReopenedRange={-1};
        int publisherBeforeBytesSeek=originalCalls[0];
        RacyEvents reentrantBytesEvents=new RacyEvents(null,() -> {
            if(!triggerBytesSeek[0])return;
            triggerBytesSeek[0]=false;
            try {
                bytesReopenedRange[0]=reopenedFromBytes[0].b(
                        new SyntheticDataSpec(6,2));
            } catch(IOException failure) {
                throw new IllegalStateException(failure);
            }
        });
        SyntheticFactory reentrantBytesFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,publisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,32,"track-byte-seek","album-byte-seek",
                                "edition-byte-seek",()->true),
                        rangeReader,File::toURI,reentrantBytesEvents);
        reopenedFromBytes[0]=reentrantBytesFactory.a();
        reopenedFromBytes[0].p(new SyntheticListener(){});
        yes(reopenedFromBytes[0].b(new SyntheticDataSpec(0,4))==4,
                "original local source is open before bytes-triggered seek");
        boolean earlierReadCancelled=false;
        try {reopenedFromBytes[0].read(new byte[4],0,2);}
        catch(IOException expected) {earlierReadCancelled=true;}
        yes(earlierReadCancelled && bytesReopenedRange[0]==2,
                "old in-flight bytes are rejected when onBytes causes seek");
        byte[] redirected=new byte[3];
        yes(reopenedFromBytes[0].read(redirected,0,2)==2
                && new String(redirected,0,2).equals("gh"),
                "new seek continues on its own valid range after old read abort");
        reopenedFromBytes[0].close();
        yes(reentrantBytesEvents.starts==2 && reentrantBytesEvents.ends==2
                && originalCalls[0]==publisherBeforeBytesSeek,
                "bytes-triggered seek has balanced events and no publisher mixing");

        // #202–203: even a successful owner verifier can synchronously
        // seek/reopen while the old RandomAccessFile.read() is in progress.
        // Old read MUST NOT decrement the newer selected stream's remaining
        // byte count or return its discarded bytes to the old decoder.
        for(int reopenOnCheck:new int[]{2,3}) {
            final SyntheticDataSource[] verifierReopened={null};
            final int[] readChecks={0};
            final boolean[] checkingRead={false},reopenedDuringRead={false};
            final long[] approvedNewRange={-1};
            final int originalBeforeReadVerifier=originalCalls[0];
            SyntheticFactory verifierFactory=(SyntheticFactory)
                    NativeProxyDataSourceFactory.createWithOriginalFallback(
                            SyntheticFactory.class.getClassLoader(),
                            SyntheticFactory.class,SyntheticDataSource.class,
                            SyntheticDataSpec.class,publisherFactory,
                            ()->new NativeProxyDataSourceFactory.Binding(
                                    file,202+reopenOnCheck,"track-read-verifier",
                                    "album-read-verifier","edition-read-verifier",
                                    ()->{
                                        if(checkingRead[0]
                                                && ++readChecks[0]==reopenOnCheck) {
                                            checkingRead[0]=false;
                                            reopenedDuringRead[0]=true;
                                            try {
                                                approvedNewRange[0]=verifierReopened[0].b(
                                                        new SyntheticDataSpec(6,2));
                                            } catch(IOException unexpected) {
                                                throw new IllegalStateException(unexpected);
                                            }
                                        }
                                        return true;
                                    }),
                            rangeReader,File::toURI,events);
            verifierReopened[0]=verifierFactory.a();
            yes(verifierReopened[0].b(new SyntheticDataSpec(0,4))==4,
                    "original local stream starts before verification seek");
            checkingRead[0]=true;
            boolean discardedReadRejected=false;
            try {verifierReopened[0].read(new byte[4],0,2);}
            catch(IOException expected) {discardedReadRejected=true;}
            checkingRead[0]=false;
            yes(reopenedDuringRead[0] && discardedReadRejected
                    && approvedNewRange[0]==2,
                    "reentrant seek at read binding checkpoint invalidates old bytes");
            byte[] afterVerifiedSeek=new byte[3];
            yes(verifierReopened[0].read(afterVerifiedSeek,0,2)==2
                    && new String(afterVerifiedSeek,0,2).equals("gh"),
                    "new source range survives old read with no dropped bytes");
            yes(verifierReopened[0].read(afterVerifiedSeek,0,1)==-1,
                    "new source EOF remains exact after old verifier callback");
            verifierReopened[0].close();
            yes(originalCalls[0]==originalBeforeReadVerifier,
                    "reentrant read verifier never switches to publisher bytes");
        }

        // Listener registration after FIRST open must be retryable if the
        // exact selected original source rejects it transiently. A stale
        // dedupe entry would permanently suppress all later transfer events.
        final int[] registrationAttempts={0}, selectedOriginalCreates={0};
        SyntheticDataSource listenerFlakyOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {return 0;}
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                registrationAttempts[0]++;
                if(registrationAttempts[0]==1)
                    throw new IllegalStateException("TRANSIENT_LISTENER_REGISTRATION");
            }
        };
        SyntheticFactory listenerFlakyFactory=() -> {
            selectedOriginalCreates[0]++;
            return listenerFlakyOriginal;
        };
        SyntheticFactory deferredListenerFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,listenerFlakyFactory,
                        () -> null,rangeReader,File::toURI,events);
        SyntheticDataSource delayedListener=deferredListenerFactory.a();
        yes(delayedListener.b(new SyntheticDataSpec(0,-1))==0,
                "deferred fixture pins original source at first open");
        SyntheticListener flakyListener=new SyntheticListener(){};
        boolean listenerRejected=false;
        try {delayedListener.p(flakyListener);}
        catch(IllegalStateException expected) {listenerRejected=true;}
        yes(listenerRejected && registrationAttempts[0]==1,
                "first original listener registration failure propagates");
        delayedListener.p(flakyListener);
        delayedListener.p(flakyListener);
        yes(registrationAttempts[0]==2 && selectedOriginalCreates[0]==1,
                "failed listener is retryable, successful registration deduped "
                        +"without reselecting publisher source");
        delayedListener.close();

        // A listener registered BEFORE the first open may fail while the
        // deferred source is replaying its listener list. Reopening must
        // retry only that listener; original Factory creation stays one-shot.
        final int[] pendingReplayAttempts={0}, pendingSourceCreates={0};
        final int[] pendingOpenCalls={0};
        SyntheticDataSource pendingListenerOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                pendingOpenCalls[0]++;
                return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                pendingReplayAttempts[0]++;
                if(pendingReplayAttempts[0]==1)
                    throw new IllegalStateException("TRANSIENT_PREOPEN_LISTENER");
            }
        };
        SyntheticFactory pendingOriginalFactory=() -> {
            pendingSourceCreates[0]++;
            return pendingListenerOriginal;
        };
        SyntheticFactory pendingListenerFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,pendingOriginalFactory,
                        () -> null,rangeReader,File::toURI,events);
        SyntheticDataSource pendingListenerSource=pendingListenerFactory.a();
        SyntheticListener pendingListener=new SyntheticListener(){};
        pendingListenerSource.p(pendingListener);
        yes(pendingReplayAttempts[0]==0 && pendingSourceCreates[0]==0,
                "pre-open listener registers without constructing publisher");
        boolean pendingFirstOpenRejected=false;
        try {pendingListenerSource.b(new SyntheticDataSpec(0,-1));}
        catch(IllegalStateException expected) {pendingFirstOpenRejected=true;}
        yes(pendingFirstOpenRejected && pendingReplayAttempts[0]==1
                && pendingSourceCreates[0]==1 && pendingOpenCalls[0]==0,
                "failed replay never opens unregistered source or retries factory");
        yes(pendingListenerSource.b(new SyntheticDataSpec(0,-1))==0
                && pendingReplayAttempts[0]==2
                && pendingSourceCreates[0]==1 && pendingOpenCalls[0]==1,
                "second open replays missing listener to same original source");
        pendingListenerSource.p(pendingListener);
        yes(pendingReplayAttempts[0]==2,
                "successful pre-open listener replay is identity-deduplicated");
        pendingListenerSource.close();


        // #176: Two listeners queued on an admitted local source; after a
        // pre-open Next, publisher fallback must retry only the listener that
        // failed registration. Do not duplicate the one already accepted.
        final SyntheticListener acceptedBeforeFallback=new SyntheticListener(){};
        final SyntheticListener flakyBeforeFallback=new SyntheticListener(){};
        final int[] acceptedReplay={0},flakyReplay={0};
        final int[] originalReplayCreates={0},originalReplayOpens={0};
        SyntheticDataSource fallbackReplayOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                originalReplayOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                if(item==acceptedBeforeFallback)acceptedReplay[0]++;
                if(item==flakyBeforeFallback && ++flakyReplay[0]==1)
                    throw new IllegalStateException("TRANSIENT_FALLBACK_REPLAY");
            }
        };
        final boolean[] fallbackReplayCurrent={true};
        SyntheticFactory replayOriginalFactory=() -> {
            originalReplayCreates[0]++;return fallbackReplayOriginal;
        };
        SyntheticFactory replayFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,replayOriginalFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,291,"track-replay","album-replay",
                                "edition-replay",()->fallbackReplayCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource replayCandidate=replayFactory.a();
        replayCandidate.p(acceptedBeforeFallback);
        replayCandidate.p(flakyBeforeFallback);
        fallbackReplayCurrent[0]=false;
        boolean fallbackReplayRejected=false;
        try {replayCandidate.b(new SyntheticDataSpec(0,-1));}
        catch(IllegalStateException expected) {fallbackReplayRejected=true;}
        yes(fallbackReplayRejected && originalReplayCreates[0]==1
                && originalReplayOpens[0]==0 && acceptedReplay[0]==1
                && flakyReplay[0]==1,
                "fallback replay failure cannot open publisher with missing listener");
        yes(replayCandidate.b(new SyntheticDataSpec(0,-1))==0
                && originalReplayCreates[0]==1 && originalReplayOpens[0]==1
                && acceptedReplay[0]==1 && flakyReplay[0]==2,
                "next original open retries only unacknowledged listener");
        replayCandidate.p(acceptedBeforeFallback);
        replayCandidate.p(flakyBeforeFallback);
        yes(replayCandidate.b(new SyntheticDataSpec(2,2))==0
                && acceptedReplay[0]==1 && flakyReplay[0]==2
                && originalReplayCreates[0]==1 && originalReplayOpens[0]==2,
                "accepted listeners remain identity-deduped on publisher seek");
        replayCandidate.close();

        // #176: A publisher source already opened after local admission can
        // reject a newly added listener once. Immediate retry must reach the
        // same original DataSource, not silently lose all transfer events.
        final int[] laterAttempts={0},laterCreates={0},laterOpens={0};
        SyntheticDataSource laterOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                laterOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                if(++laterAttempts[0]==1)
                    throw new IllegalStateException("TRANSIENT_POSTOPEN_LISTENER");
            }
        };
        final boolean[] laterCurrent={true};
        SyntheticFactory laterOriginalFactory=() -> {
            laterCreates[0]++;return laterOriginal;
        };
        SyntheticFactory laterFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,laterOriginalFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,292,"track-late","album-late",
                                "edition-late",()->laterCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource laterCandidate=laterFactory.a();
        laterCurrent[0]=false;
        yes(laterCandidate.b(new SyntheticDataSpec(0,-1))==0
                && laterCreates[0]==1 && laterOpens[0]==1,
                "publisher fallback is pinned before post-open listener");
        SyntheticListener laterListener=new SyntheticListener(){};
        boolean laterRejected=false;
        try {laterCandidate.p(laterListener);}
        catch(IllegalStateException expected) {laterRejected=true;}
        yes(laterRejected && laterAttempts[0]==1,
                "post-open listener failure propagates without false ack");
        laterCandidate.p(laterListener);
        laterCandidate.p(laterListener);
        yes(laterCandidate.b(new SyntheticDataSpec(1,-1))==0
                && laterAttempts[0]==2 && laterCreates[0]==1
                && laterOpens[0]==2,
                "post-open retry succeeds, duplicate registration suppressed");
        laterCandidate.close();


        // #177: A publisher Factory can synchronously re-enter the wrapper
        // while it has not yet returned its DataSource. The nested call must
        // neither open a local stream nor construct a second original source.
        final int[] creatingOriginalCalls={0},creatingOriginalOpens={0};
        final boolean[] nestedFactoryDenied={false};
        final boolean[] nestedListenerDenied={false};
        final SyntheticDataSource[] recursiveSource={null};
        final SyntheticDataSource recursivePublisher=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                creatingOriginalOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                try {recursiveSource[0].b(new SyntheticDataSpec(1,-1));}
                catch(IOException expected) {
                    nestedListenerDenied[0]="REENTRANT_ORIGINAL_OPEN"
                            .equals(expected.getMessage());
                }
            }
        };
        SyntheticFactory recursivePublisherFactory=() -> {
            creatingOriginalCalls[0]++;
            try {recursiveSource[0].b(new SyntheticDataSpec(1,-1));}
            catch(IOException expected) {
                nestedFactoryDenied[0]="REENTRANT_ORIGINAL_OPEN"
                        .equals(expected.getMessage());
            }
            return recursivePublisher;
        };
        final boolean[] recursiveCurrent={true};
        SyntheticFactory recursiveFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,recursivePublisherFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,293,"track-recursive","album-recursive",
                                "edition-recursive",()->recursiveCurrent[0]),
                        rangeReader,File::toURI,events);
        recursiveSource[0]=recursiveFactory.a();
        recursiveSource[0].p(new SyntheticListener(){});
        recursiveCurrent[0]=false;
        yes(recursiveSource[0].b(new SyntheticDataSpec(0,-1))==0
                && nestedFactoryDenied[0] && nestedListenerDenied[0],
                "original Factory creation and listener replay deny nested open");
        yes(creatingOriginalCalls[0]==1 && creatingOriginalOpens[0]==1,
                "original recursion cannot create extra publisher or local stream");
        recursiveSource[0].close();

        // #177: On an admitted local instance, failed original Factory.a()
        // remains a one-shot terminal creation attempt. The caller can make a
        // NEW Factory product, but must not repeat side effects on this one.
        final int[] failingPinnedCreates={0};
        SyntheticFactory failingPinnedPublisher=() -> {
            failingPinnedCreates[0]++;
            throw new IllegalStateException("ORIGINAL_CREATION_FAILURE");
        };
        final boolean[] failingPinnedCurrent={true};
        SyntheticFactory failingPinnedFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,failingPinnedPublisher,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,294,"track-failed","album-failed",
                                "edition-failed",()->failingPinnedCurrent[0]),
                        rangeReader,File::toURI,events);
        SyntheticDataSource failingPinned=failingPinnedFactory.a();
        failingPinnedCurrent[0]=false;
        boolean initialFailureSeen=false;
        try {failingPinned.b(new SyntheticDataSpec(0,-1));}
        catch(IllegalStateException expected) {initialFailureSeen=true;}
        boolean refusedDuplicateCreate=false;
        try {failingPinned.b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            refusedDuplicateCreate="ORIGINAL_SOURCE_CREATION_ALREADY_FAILED"
                    .equals(expected.getMessage());
        }
        yes(initialFailureSeen && refusedDuplicateCreate
                && failingPinnedCreates[0]==1,
                "failed publisher Factory creation cannot replay on same DataSource");
        failingPinnedCurrent[0]=true;
        boolean refusedLateLocalUpgrade=false;
        try {failingPinned.b(new SyntheticDataSpec(1,2));}
        catch(IOException expected) {
            refusedLateLocalUpgrade="ORIGINAL_SOURCE_CREATION_ALREADY_FAILED"
                    .equals(expected.getMessage());
        }
        yes(refusedLateLocalUpgrade && failingPinnedCreates[0]==1,
                "failed original first-open cannot upgrade to late local bytes");


        // #177: Pause/Stop can be reentrant even while publisher Factory.a()
        // is creating its DataSource. Such a close must not be discarded
        // merely because the source object has not been assigned yet.
        final int[] cancelledCreates={0},cancelledOpens={0},cancelledCloses={0};
        final SyntheticDataSource[] closingInFactory={null};
        SyntheticDataSource cancelOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                cancelledOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {cancelledCloses[0]++;}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {}
        };
        SyntheticFactory cancelFactory=() -> {
            cancelledCreates[0]++;
            try {closingInFactory[0].close();}
            catch(IOException impossible) {throw new IllegalStateException(impossible);}
            return cancelOriginal;
        };
        final boolean[] cancelCurrent={true};
        SyntheticFactory cancellationWrapper=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,cancelFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,295,"track-cancel","album-cancel",
                                "edition-cancel",()->cancelCurrent[0]),
                        rangeReader,File::toURI,events);
        closingInFactory[0]=cancellationWrapper.a();
        cancelCurrent[0]=false;
        boolean cancelledFactoryOpen=false;
        try {closingInFactory[0].b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            cancelledFactoryOpen="ORIGINAL_OPEN_CANCELLED_BY_CLOSE"
                    .equals(expected.getMessage());
        }
        yes(cancelledFactoryOpen && cancelledCreates[0]==1
                && cancelledOpens[0]==0 && cancelledCloses[0]==1,
                "close during original factory creation aborts open and closes source");
        yes(closingInFactory[0].b(new SyntheticDataSpec(0,-1))==0
                && cancelledCreates[0]==1 && cancelledOpens[0]==1,
                "post-cancellation fresh open uses same pinned publisher source");
        closingInFactory[0].close();

        // #177: Listener registration may synchronously request close.
        // No publisher open may occur afterwards in that same attempt.
        final int[] listenerCancelCreates={0},listenerCancelOpens={0};
        final int[] listenerCancelCloses={0},listenerCancelRegs={0};
        final SyntheticDataSource[] closingInListener={null};
        SyntheticDataSource listenerCancelPublisher=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                listenerCancelOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {listenerCancelCloses[0]++;}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                listenerCancelRegs[0]++;
                try {closingInListener[0].close();}
                catch(IOException impossible) {throw new IllegalStateException(impossible);}
            }
        };
        SyntheticFactory listenerCancelOriginalFactory=()->{
            listenerCancelCreates[0]++;return listenerCancelPublisher;
        };
        final boolean[] listenerCancelCurrent={true};
        SyntheticFactory listenerCancelWrapper=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,listenerCancelOriginalFactory,
                        () -> new NativeProxyDataSourceFactory.Binding(
                                file,296,"track-cancel-p","album-cancel-p",
                                "edition-cancel-p",()->listenerCancelCurrent[0]),
                        rangeReader,File::toURI,events);
        closingInListener[0]=listenerCancelWrapper.a();
        closingInListener[0].p(new SyntheticListener(){});
        listenerCancelCurrent[0]=false;
        boolean cancelledReplayOpen=false;
        try {closingInListener[0].b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            cancelledReplayOpen="ORIGINAL_OPEN_CANCELLED_BY_CLOSE"
                    .equals(expected.getMessage());
        }
        yes(cancelledReplayOpen && listenerCancelCreates[0]==1
                && listenerCancelOpens[0]==0 && listenerCancelRegs[0]==1
                && listenerCancelCloses[0]==1,
                "close during publisher listener replay aborts original open");
        yes(closingInListener[0].b(new SyntheticDataSpec(0,-1))==0
                && listenerCancelCreates[0]==1 && listenerCancelRegs[0]==1
                && listenerCancelOpens[0]==1,
                "cancelled listener replay resumes only on new open");
        closingInListener[0].close();


        // #180: Stop/close during deferred Factory.a must cancel the pending
        // open even though the original publisher DataSource has not yet been
        // assigned to the wrapper. A new legitimate open may reuse it later.
        final SyntheticDataSource[] deferredStopAtFactory={null};
        final int[] deferredStopCreates={0},deferredStopOpens={0};
        final int[] deferredStopCloses={0};
        final boolean[] stopOnceAtFactory={true};
        SyntheticDataSource deferredStopOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                deferredStopOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {deferredStopCloses[0]++;}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {}
        };
        SyntheticFactory deferredStopPublisher=() -> {
            deferredStopCreates[0]++;
            if(stopOnceAtFactory[0]) {
                stopOnceAtFactory[0]=false;
                try {deferredStopAtFactory[0].close();}
                catch(IOException impossible) {throw new IllegalStateException(impossible);}
            }
            return deferredStopOriginal;
        };
        SyntheticFactory deferredStopFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,deferredStopPublisher,
                        () -> null,rangeReader,File::toURI,events);
        deferredStopAtFactory[0]=deferredStopFactory.a();
        boolean deferredFactoryCancelled=false;
        try {deferredStopAtFactory[0].b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            deferredFactoryCancelled="DEFERRED_OPEN_CANCELLED_BY_CLOSE"
                    .equals(expected.getMessage());
        }
        yes(deferredFactoryCancelled && deferredStopCreates[0]==1
                && deferredStopOpens[0]==0 && deferredStopCloses[0]==1,
                "deferred Factory callback close cancels selected first-open");
        yes(deferredStopAtFactory[0].b(new SyntheticDataSpec(0,-1))==0
                && deferredStopCreates[0]==1 && deferredStopOpens[0]==1,
                "deferred reopen reuses one original Factory source");
        deferredStopAtFactory[0].close();

        // #180: Listener registration may synchronously request stop after
        // the inner source was assigned. Do not call publisher open anyway.
        final SyntheticDataSource[] deferredStopAtListener={null};
        final int[] delayedStopCreates={0},delayedStopOpens={0};
        final int[] delayedStopCloses={0},delayedStopRegistrations={0};
        final boolean[] stopOnceAtListener={true};
        SyntheticDataSource delayedStopOriginal=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                delayedStopOpens[0]++;return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {delayedStopCloses[0]++;}
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {
                delayedStopRegistrations[0]++;
                if(stopOnceAtListener[0]) {
                    stopOnceAtListener[0]=false;
                    try {deferredStopAtListener[0].close();}
                    catch(IOException impossible) {throw new IllegalStateException(impossible);}
                }
            }
        };
        SyntheticFactory delayedStopPublisher=() -> {
            delayedStopCreates[0]++;return delayedStopOriginal;
        };
        SyntheticFactory delayedStopFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,delayedStopPublisher,
                        () -> null,rangeReader,File::toURI,events);
        deferredStopAtListener[0]=delayedStopFactory.a();
        deferredStopAtListener[0].p(new SyntheticListener(){});
        boolean deferredListenerCancelled=false;
        try {deferredStopAtListener[0].b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            deferredListenerCancelled="DEFERRED_OPEN_CANCELLED_BY_CLOSE"
                    .equals(expected.getMessage());
        }
        yes(deferredListenerCancelled && delayedStopCreates[0]==1
                && delayedStopOpens[0]==0 && delayedStopCloses[0]==1
                && delayedStopRegistrations[0]==1,
                "deferred listener-triggered close prevents stale open");
        yes(deferredStopAtListener[0].b(new SyntheticDataSpec(0,-1))==0
                && delayedStopCreates[0]==1 && delayedStopOpens[0]==1
                && delayedStopRegistrations[0]==1,
                "fresh deferred open preserves accepted listener registration");
        deferredStopAtListener[0].close();

        // #180: A close inside the original DataSource.open callback must
        // prevent the outer deferred wrapper from returning a successful open.
        final SyntheticDataSource[] deferredStopInOpen={null};
        final int[] stopInOpenCreates={0},stopInOpenOpens={0};
        final int[] stopInOpenCloses={0};
        final boolean[] stopOnceInOpen={true};
        final boolean[] underlyingStillOpen={false};
        SyntheticDataSource stopInOpenPublisher=new SyntheticDataSource() {
            @Override public long b(SyntheticDataSpec spec) {
                stopInOpenOpens[0]++;
                if(stopOnceInOpen[0]) {
                    stopOnceInOpen[0]=false;
                    try {deferredStopInOpen[0].close();}
                    catch(IOException impossible) {throw new IllegalStateException(impossible);}
                }
                // The original implementation may acquire/open a new
                // native handle *after* the synchronous owner's close.
                underlyingStillOpen[0]=true;
                return 0;
            }
            @Override public int read(byte[] b,int at,int len) {return -1;}
            @Override public Map<String,List<String>> c() {return Map.of();}
            @Override public void close() {
                stopInOpenCloses[0]++;
                underlyingStillOpen[0]=false;
            }
            @Override public URI getUri() {return null;}
            @Override public void p(SyntheticListener item) {}
        };
        SyntheticFactory stopInOpenFactory=(SyntheticFactory)
                NativeDeferredDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,(SyntheticFactory)() -> {
                            stopInOpenCreates[0]++;return stopInOpenPublisher;
                        },() -> null,rangeReader,File::toURI,events);
        deferredStopInOpen[0]=stopInOpenFactory.a();
        boolean deferredOpenCancelled=false;
        try {deferredStopInOpen[0].b(new SyntheticDataSpec(0,-1));}
        catch(IOException expected) {
            deferredOpenCancelled="DEFERRED_OPEN_CANCELLED_BY_CLOSE"
                    .equals(expected.getMessage());
        }
        yes(deferredOpenCancelled && stopInOpenCreates[0]==1
                && stopInOpenOpens[0]==1 && stopInOpenCloses[0]==2
                && !underlyingStillOpen[0],
                "deferred cancellation closes original even if it reopened after callback");
        yes(deferredStopInOpen[0].b(new SyntheticDataSpec(0,-1))==0
                && stopInOpenCreates[0]==1 && stopInOpenOpens[0]==2
                && underlyingStillOpen[0],
                "fresh open may reuse original after deferred cancellation");
        deferredStopInOpen[0].close();
        yes(stopInOpenCloses[0]==3 && !underlyingStillOpen[0],
                "explicit close after new open shuts publisher stream once");

        // #199: DataSpec calibration is an external owner callback, not an
        // atomic operation. A Stop inside it must cancel the OPEN before any
        // transfer init/start; the first attempt must never leave a phantom
        // local stream or emit bytes after Pause.
        Events rangeStopEvents=new Events();
        final SyntheticDataSource[] stopInsideRange={null};
        final boolean[] rangeStopOnce={true};
        SyntheticFactory rangeStopFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.create(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,
                        ()->new NativeProxyDataSourceFactory.Binding(
                                file,199,"range-stop","album","edition",()->true),
                        spec->{
                            if(rangeStopOnce[0]) {
                                rangeStopOnce[0]=false;
                                stopInsideRange[0].close();
                            }
                            return rangeReader.read(spec);
                        },File::toURI,rangeStopEvents);
        stopInsideRange[0]=rangeStopFactory.a();
        stopInsideRange[0].p(new SyntheticListener(){});
        boolean cancelledDuringRange=false;
        try {stopInsideRange[0].b(new SyntheticDataSpec(0,3));}
        catch(IOException expected) {cancelledDuringRange=true;}
        yes(cancelledDuringRange && rangeStopEvents.initializing==0
                && rangeStopEvents.starts==0 && rangeStopEvents.ends==0,
                "Stop during DataSpec parsing aborts before local transfer starts");
        boolean noReadAfterRangeStop=false;
        try {stopInsideRange[0].read(new byte[1],0,1);}
        catch(IOException expected) {noReadAfterRangeStop=true;}
        yes(noReadAfterRangeStop,
                "DataSpec callback cancellation cannot expose decoder bytes");
        yes(stopInsideRange[0].b(new SyntheticDataSpec(0,3))==3
                && rangeStopEvents.initializing==1
                && rangeStopEvents.starts==1,
                "fresh explicit open after DataSpec Stop keeps same selected source");
        stopInsideRange[0].close();

        // #201: If a grant callback closes the source and returns "stale",
        // that is an OWNER STOP, not a reason to start publisher fallback.
        final SyntheticDataSource[] stopAtGrant={null};
        final boolean[] cancelInsideGrant={false};
        final int[] originalStartsAfterStop={0};
        SyntheticFactory stopAtGrantPublisher=()->{
            originalStartsAfterStop[0]++;
            return publisherDataSource;
        };
        SyntheticFactory stopAtGrantFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.createWithOriginalFallback(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,stopAtGrantPublisher,
                        ()->new NativeProxyDataSourceFactory.Binding(
                                file,201,"grant-stop","album","edition",()->{
                                    if(cancelInsideGrant[0]) {
                                        cancelInsideGrant[0]=false;
                                        try {stopAtGrant[0].close();}
                                        catch(IOException unexpected) {
                                            throw new IllegalStateException(unexpected);
                                        }
                                        return false;
                                    }
                                    return true;
                                }),
                        rangeReader,File::toURI,events);
        stopAtGrant[0]=stopAtGrantFactory.a();
        cancelInsideGrant[0]=true;
        boolean deniedOriginalRestart=false;
        try {stopAtGrant[0].b(new SyntheticDataSpec(0,3));}
        catch(IOException expected) {
            deniedOriginalRestart="DATASOURCE_LOCAL_OPEN_SUPERSEDED"
                    .equals(expected.getMessage());
        }
        yes(deniedOriginalRestart && originalStartsAfterStop[0]==0,
                "Stop from stale grant callback must never start original audio");
        yes(stopAtGrant[0].b(new SyntheticDataSpec(0,3))==3
                && originalStartsAfterStop[0]==0,
                "after cancelled first open owner may explicitly resume local source");
        stopAtGrant[0].close();

        // #200: getUri is not allowed to publish a stale selected source
        // after a current-grant or file-URI callback synchronously closes it.
        final SyntheticDataSource[] stopInsideUri={null};
        final boolean[] stopAtVerifier={false},stopAtUriFactory={false};
        Events uriStopEvents=new Events();
        SyntheticFactory uriStopFactory=(SyntheticFactory)
                NativeProxyDataSourceFactory.create(
                        SyntheticFactory.class.getClassLoader(),
                        SyntheticFactory.class,SyntheticDataSource.class,
                        SyntheticDataSpec.class,
                        ()->new NativeProxyDataSourceFactory.Binding(
                                file,200,"uri-stop","album","edition",()->{
                                    if(stopAtVerifier[0]) {
                                        stopAtVerifier[0]=false;
                                        try {stopInsideUri[0].close();}
                                        catch(IOException unexpected) {
                                            throw new IllegalStateException(unexpected);
                                        }
                                    }
                                    return true;
                                }),
                        rangeReader,f->{
                            if(stopAtUriFactory[0]) {
                                stopAtUriFactory[0]=false;
                                stopInsideUri[0].close();
                            }
                            return f.toURI();
                        },uriStopEvents);
        stopInsideUri[0]=uriStopFactory.a();
        stopInsideUri[0].p(new SyntheticListener(){});
        yes(stopInsideUri[0].b(new SyntheticDataSpec(0,2))==2,
                "URI callback race fixture opens one correct local source");
        stopAtVerifier[0]=true;
        yes(stopInsideUri[0].getUri()==null && uriStopEvents.ends==1,
                "close during current-binding check cannot leak stale audio URI");
        yes(stopInsideUri[0].b(new SyntheticDataSpec(0,2))==2,
                "URI race permits explicit fresh seek");
        stopAtUriFactory[0]=true;
        yes(stopInsideUri[0].getUri()==null && uriStopEvents.ends==2,
                "close during file-URI mapping cannot leak stale audio URI");
        boolean noBytesAfterUriStop=false;
        try {stopInsideUri[0].read(new byte[1],0,1);}
        catch(IOException expected) {noBytesAfterUriStop=true;}
        yes(noBytesAfterUriStop,
                "closed URI callback source never emits stale decoder bytes");
        System.out.println("PASS: "+tests+" NativeProxyDataSourceFactory assertions");
    }
}
