import java.io.File;
import android.net.Uri;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

    

public final class Native120SourceFirstAdapterTest {
    private static int checks;
    private static void yes(boolean condition,String reason) {
        checks++;
        if(!condition)throw new AssertionError(reason+" at #"+checks);
    }
    private static Object invoke(Method m,Object receiver,Object... args) throws Throwable {
        try { return m.invoke(receiver,args); }
        catch(InvocationTargetException e) {throw e.getCause();}
    }
    private static final NativeProxyDataSourceFactory.UriFactory URI_FACTORY =
            f -> Uri.parse(f.toURI().toString());
    private static final Method MAKE,OPEN,READ,CLOSE,URI,LISTEN,HEADERS;
    static {
        try {
            MAKE=CC2.a.class.getMethod("for");
            OPEN=CC2.class.getMethod("if",UC2.class);
            READ=CC2.class.getMethod("read",byte[].class,int.class,int.class);
            CLOSE=CC2.class.getMethod("close");
            URI=CC2.class.getMethod("new");
            LISTEN=CC2.class.getMethod("else",VJa.class);
            HEADERS=CC2.class.getMethod("for");
        } catch(NoSuchMethodException e) {throw new ExceptionInInitializerError(e);}
    }

    private static final class Publisher {
        final byte[] original="original-music".getBytes(StandardCharsets.UTF_8);
        int creates,opens,reads;
        CC2.a factory() {
            return (CC2.a)Proxy.newProxyInstance(CC2.a.class.getClassLoader(),
                    new Class<?>[]{CC2.a.class},(p,m,a)-> {
                        if (m.getDeclaringClass()==Object.class)
                            return objectMethod(p,m,a);
                        creates++;
                        return source();
                    });
        }
        private CC2 source() {
            return (CC2)Proxy.newProxyInstance(CC2.class.getClassLoader(),
                    new Class<?>[]{CC2.class},new java.lang.reflect.InvocationHandler() {
                        int position;
                        boolean closed;
                        public Object invoke(Object proxy,Method method,Object[] args) {
                            if (method.getDeclaringClass()==Object.class)
                                return objectMethod(proxy,method,args);
                            switch(method.getName()) {
                                case "if":
                                    opens++;closed=false;
                                    position=(int)((UC2)args[0]).position;
                                    return (long)(original.length-position);
                                case "read":
                                    reads++;
                                    if(closed)return -1;
                                    int count=Math.min((int)args[2],original.length-position);
                                    if(count<=0)return -1;
                                    System.arraycopy(original,position,(byte[])args[0],
                                            (int)args[1],count);
                                    position+=count;
                                    return count;
                                case "new":return Uri.parse(new File("original").toURI().toString());
                                case "for":return Map.of("publisher",List.of("yes"));
                                case "else":return null;
                                case "close":closed=true;return null;
                                default:throw new AssertionError("Unexpected "+method);
                            }
                        }
                    });
        }
    }

    private static Object objectMethod(Object object,Method method,Object[] args) {
        switch(method.getName()) {
            case "hashCode":return System.identityHashCode(object);
            case "toString":return "publisher-test-double";
            case "equals":return object==(args==null?null:args[0]);
            default:throw new AssertionError();
        }
    }

    private static String hash(File file) throws Exception {
        byte[] bytes=Files.readAllBytes(file.toPath());
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder out=new StringBuilder();
        for(byte b:digest)out.append(String.format("%02x",b&0xff));
        return out.toString();
    }

    private static final class Events
            implements NativeProxyDataSourceFactory.TransferListenerBridge {
        int init,start,bytes,end;
        @Override public void onInitializing(Object l,Object s,Object spec){init++;}
        @Override public void onStart(Object l,Object s,Object spec){start++;}
        @Override public void onBytesTransferred(Object l,Object s,Object spec,int n){bytes+=n;}
        @Override public void onEnd(Object l,Object s,Object spec){end++;}
    }

    private static final class Fixture {
        final Publisher publisher=new Publisher();
        final CC2.a original=publisher.factory();
        final Object track=new Object(),album=new Object(),edition=new Object(),
                     queue=new Object(),period=new Object(),child=new Object();
        final Native120SourceFirstAdapter.Selected expected=new Native120SourceFirstAdapter.Selected(
                track,album,edition,queue,period,child,original,42L,"track-real",
                "album-real","edition-real");
        final Native120SourceFirstAdapter.Selected[] current={expected};
        final Native120SourceFirstAdapter.SignedAsset[] grant={null};
        final File file;
        final Events events=new Events();
        final Native120SourceFirstAdapter.LiveSelection scope=new Native120SourceFirstAdapter.LiveSelection(){
            @Override public Native120SourceFirstAdapter.Selected current(){return current[0];}
            @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                    Native120SourceFirstAdapter.Selected target) {return grant[0];}
        };
        Fixture() throws Exception {
            file=File.createTempFile("celikom120-",".bin");
            Files.write(file.toPath(),"ABCDEFGHIJ".getBytes(StandardCharsets.UTF_8));
            file.deleteOnExit();
            allow(hash(file),42L,"album-real",System.currentTimeMillis()+100000L);
        }
        void allow(String sha,long generation,String albumId,long expiry) {
            NativeProxyDataSourceFactory.Binding b=new NativeProxyDataSourceFactory.Binding(
                    file,generation,"track-real",albumId,"edition-real",
                    ()->current[0]!=null && expected.same(current[0]));
            grant[0]=new Native120SourceFirstAdapter.SignedAsset(
                    b,10,sha,"audio/mpeg",expiry);
        }
        Object wrap() {
            return Native120SourceFirstAdapter.create(CC2.class.getClassLoader(),
                    original,expected,scope,
                    (spec,s,a)->{
                        UC2 request=(UC2)spec;
                        if(!request.localCoordinatesConfirmed)
                            throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                        return new NativeProxyDataSourceFactory.Range(request.position,request.length);
                    },
                    URI_FACTORY,events);
        }
        Object source() throws Throwable{return invoke(MAKE,wrap());}
        String playback(Object source,UC2 spec) throws Throwable {
            invoke(OPEN,source,spec);
            byte[] buf=new byte[32];
            int got=(int)invoke(READ,source,buf,0,buf.length);
            return got<0?"":new String(buf,0,got,StandardCharsets.UTF_8);
        }
        Native120SourceFirstAdapter.Selected altered(Object albumRef) {
            return new Native120SourceFirstAdapter.Selected(
                track,albumRef,edition,queue,period,child,original,42L,
                "track-real","album-real","edition-real");
        }
    }

    public static void main(String[] args) throws Throwable {
        yes(MAKE.getReturnType()==CC2.class,"exact #120 factory method");
        yes(OPEN.getReturnType()==long.class,"exact #120 open method");
        yes(vC2.class.isAssignableFrom(CC2.class),"inherited #120 read method");
        yes(URI.getReturnType()==Uri.class,"exact Android #120 URI getter");
        yes(LISTEN.getParameterTypes()[0]==VJa.class,"obfuscated transfer listener");
        yes(Map.class.isAssignableFrom(HEADERS.getReturnType()),
                "exact #120 response headers method name");

        Fixture f=new Fixture();
        Object first=f.source();
        yes(f.publisher.creates==0,"Factory not selected until FIRST open");
        VJa listener=new VJa(){};
        invoke(LISTEN,first,listener);
        yes("CDE".equals(f.playback(first,new UC2(2,3,true)))
                ,"verified alternate reads from mapped local byte offset");
        yes(f.publisher.creates==0,"local selected source never constructs original");
        yes(f.events.init==1&&f.events.start==1&&f.events.bytes==3,
                "local transfer starts and reads are observed");
        yes(Uri.parse(f.file.toURI().toString()).toString()
                .equals(invoke(URI,first).toString()),"local Android URI");
        yes(((Map<?,?>)invoke(HEADERS,first)).isEmpty(),
                "alternate headers retained under exact #120 method");
        invoke(CLOSE,first);
        yes(f.events.end==1,"balanced transfer end");

        Fixture late=new Fixture();
        late.grant[0]=null;
        Object pending=late.source();
        yes(late.publisher.creates==0,"late grant does not force premature publisher");
        late.allow(hash(late.file),42L,"album-real",System.currentTimeMillis()+100000L);
        yes("ABC".equals(late.playback(pending,new UC2(0,3,true)))
                ,"asset arriving after Factory creates DataSource is admitted at open");
        invoke(CLOSE,pending);

        Fixture wrongAlbum=new Fixture();
        wrongAlbum.current[0]=wrongAlbum.altered(new Object());
        Object original=wrongAlbum.source();
        yes(wrongAlbum.playback(original,new UC2(0,-1,true)).startsWith("original"),
                "wrong Album reference retains whole publisher source");
        yes(wrongAlbum.publisher.creates==1,"publisher factory called once");
        wrongAlbum.current[0]=wrongAlbum.expected;
        yes(wrongAlbum.playback(original,new UC2(0,-1,true)).startsWith("original"),
                "late matching track cannot switch pinned original to local");
        invoke(CLOSE,original);

        Fixture noGrant=new Fixture();
        noGrant.grant[0]=null;
        Object noGrantSource=noGrant.source();
        yes(noGrant.playback(noGrantSource,new UC2(0,-1,true)).startsWith("original"),
                "no verified signed grant chooses original");
        invoke(CLOSE,noGrantSource);

        Fixture wrongDigest=new Fixture();
        wrongDigest.allow("0".repeat(64),42L,"album-real",System.currentTimeMillis()+100000L);
        Object wrongHashSource=wrongDigest.source();
        yes(wrongDigest.playback(wrongHashSource,new UC2(0,-1,true)).startsWith("original"),
                "file digest mismatch never selects local");
        invoke(CLOSE,wrongHashSource);

        Fixture wrongEdition=new Fixture();
        wrongEdition.current[0]=new Native120SourceFirstAdapter.Selected(
                wrongEdition.track,wrongEdition.album,new Object(),wrongEdition.queue,
                wrongEdition.period,wrongEdition.child,wrongEdition.original,42L,
                "track-real","album-real","edition-real");
        Object wrongEditionSource=wrongEdition.source();
        yes(wrongEdition.playback(wrongEditionSource,new UC2(0,-1,true)).startsWith("original"),
                "different edition object cannot borrow file");
        invoke(CLOSE,wrongEditionSource);

        Fixture prefetch=new Fixture();
        prefetch.current[0]=new Native120SourceFirstAdapter.Selected(
                prefetch.track,prefetch.album,prefetch.edition,prefetch.queue,
                prefetch.period,new Object(),prefetch.original,42L,
                "track-real","album-real","edition-real");
        Object prefetchSource=prefetch.source();
        yes(prefetch.playback(prefetchSource,new UC2(0,-1,true)).startsWith("original"),
                "different selected child/pre-fetch cannot borrow current source");
        invoke(CLOSE,prefetchSource);

        Fixture wrongGeneration=new Fixture();
        wrongGeneration.allow(hash(wrongGeneration.file),43L,"album-real",
                System.currentTimeMillis()+100000L);
        Object wrongGenSource=wrongGeneration.source();
        yes(wrongGeneration.playback(wrongGenSource,new UC2(0,-1,true)).startsWith("original"),
                "queue generation mismatch rejected");
        invoke(CLOSE,wrongGenSource);

        Fixture incompatible=new Fixture();
        Object incompatibleSource=incompatible.source();
        yes(incompatible.playback(incompatibleSource,new UC2(0,-1,false)).startsWith("original"),
                "original DataSpec coordinates unproven: original whole stream");
        invoke(CLOSE,incompatibleSource);

        Fixture next=new Fixture();
        Object active=next.source();
        yes("AB".equals(next.playback(active,new UC2(0,2,true))),"alternate committed");
        next.current[0]=next.altered(new Object());
        boolean staleRejected=false;
        try {invoke(READ,active,new byte[4],0,4);}
        catch(IOException expected){staleRejected=true;}
        yes(staleRejected,"Next invalidates local bytes before returning a read");
        invoke(CLOSE,active);
        boolean noMix=false;
        try {next.playback(active,new UC2(0,2,true));}
        catch(IOException expected){noMix=true;}
        yes(noMix,"stale stream cannot reopen or fall back while another child is selected");
        next.current[0]=next.expected;
        yes("AB".equals(next.playback(active,new UC2(0,2,true))),
                "same selected source on resume remains pinned to alternate");
        yes(next.publisher.creates==0,"alternate never falls back to original after commit");

        Fixture wrongHost=new Fixture();
        boolean refused=false;
        try {Native120SourceFirstAdapter.create(CC2.class.getClassLoader(),
                wrongHost.publisher.factory(),wrongHost.expected,wrongHost.scope,
                (a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                URI_FACTORY,wrongHost.events);}
        catch(IllegalArgumentException expected){refused=true;}
        yes(refused,"Factory must be same original selected instance");

        // The mapper is foreign owner code. Re-reading even a completely
        // valid but DIFFERENT mapping before the first byte selects the wrong
        // section of the song. Freeze the first admitted range for first open.
        Fixture rangeRace=new Fixture();
        final int[] mapCalls={0};
        Object raceFactory=Native120SourceFirstAdapter.create(
                CC2.class.getClassLoader(),rangeRace.original,rangeRace.expected,
                rangeRace.scope,(spec,selected,asset)->{
                    if(++mapCalls[0]>=2)
                        throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                    UC2 data=(UC2)spec;
                    return new NativeProxyDataSourceFactory.Range(data.position,data.length);
                },URI_FACTORY,rangeRace.events);
        Object raceSource=invoke(MAKE,raceFactory);
        invoke(LISTEN,raceSource,new VJa(){});
        yes("ABCDEFGHIJ".equals(rangeRace.playback(
                raceSource,new UC2(0,-1,true))),
                "initial verified range is pinned and delivered, no second mapper call");
        yes(mapCalls[0]==1 && rangeRace.publisher.creates==0
                && rangeRace.events.start==1,
                "approved first open neither remaps nor invokes original Factory");
        invoke(CLOSE,raceSource);
        boolean subsequentSeekDenied=false;
        try {rangeRace.playback(raceSource,new UC2(4,2,true));}
        catch(IOException expected) {subsequentSeekDenied=true;}
        yes(subsequentSeekDenied && mapCalls[0]==2
                && rangeRace.publisher.creates==0,
                "an incompatible later seek fails local without mixing original");

        Fixture mappedSeek=new Fixture();
        final int[] seekMaps={0};
        Object seekFactory=Native120SourceFirstAdapter.create(
                CC2.class.getClassLoader(),mappedSeek.original,mappedSeek.expected,
                mappedSeek.scope,(spec,selected,asset)->{
                    seekMaps[0]++;
                    UC2 data=(UC2)spec;
                    return new NativeProxyDataSourceFactory.Range(data.position,data.length);
                },URI_FACTORY,mappedSeek.events);
        Object seekSource=invoke(MAKE,seekFactory);
        yes("ABC".equals(mappedSeek.playback(seekSource,new UC2(0,3,true)))
                && seekMaps[0]==1,
                "first open calls approved mapper once");
        yes("EFG".equals(mappedSeek.playback(seekSource,new UC2(4,3,true)))
                && seekMaps[0]==2,
                "subsequent seek maps NEW DataSpec within immutable approved asset");
        yes(mappedSeek.publisher.creates==0,
                "source retains one alternate across seek");
        invoke(CLOSE,seekSource);

        Fixture fileRace=new Fixture();
        Object fileRaceFactory=Native120SourceFirstAdapter.create(
                CC2.class.getClassLoader(),fileRace.original,fileRace.expected,
                fileRace.scope,(spec,selected,asset)->{
                    UC2 request=(UC2)spec;
                    yes(fileRace.file.delete(),"file removed during preopen mapping");
                    return new NativeProxyDataSourceFactory.Range(
                            request.position,request.length);
                },URI_FACTORY,fileRace.events);
        Object fileRaceSource=invoke(MAKE,fileRaceFactory);
        yes("original-music".equals(fileRace.playback(
                fileRaceSource,new UC2(0,-1,true))),
                "verified file removed before alternate commit uses original source");
        yes(fileRace.publisher.creates==1,"lost file creates original only once");
        invoke(CLOSE,fileRaceSource);

        Fixture expiry=new Fixture();
        expiry.allow(hash(expiry.file),42L,"album-real",
                System.currentTimeMillis()-1000L);
        Object expired=expiry.source();
        yes(expiry.playback(expired,new UC2(0,-1,true)).startsWith("original"),
                "expired signed asset cannot admit a local source");
        invoke(CLOSE,expired);

        Fixture wrongQueue=new Fixture();
        wrongQueue.current[0]=new Native120SourceFirstAdapter.Selected(
                wrongQueue.track,wrongQueue.album,wrongQueue.edition,
                new Object(),wrongQueue.period,wrongQueue.child,wrongQueue.original,42L,
                "track-real","album-real","edition-real");
        Object neighbor=wrongQueue.source();
        yes(wrongQueue.playback(neighbor,new UC2(0,-1,true)).startsWith("original"),
                "different original queue-item reference cannot borrow approved file");
        invoke(CLOSE,neighbor);

        Fixture wrongTrack=new Fixture();
        wrongTrack.current[0]=new Native120SourceFirstAdapter.Selected(
                new Object(),wrongTrack.album,wrongTrack.edition,
                wrongTrack.queue,wrongTrack.period,wrongTrack.child,wrongTrack.original,42L,
                "track-real","album-real","edition-real");
        Object wrongTrackSource=wrongTrack.source();
        yes(wrongTrack.playback(wrongTrackSource,new UC2(0,-1,true))
                .startsWith("original"),
                "same semantic track ID with different Track object is not proof");
        invoke(CLOSE,wrongTrackSource);

        Fixture wrongPeriod=new Fixture();
        wrongPeriod.current[0]=new Native120SourceFirstAdapter.Selected(
                wrongPeriod.track,wrongPeriod.album,wrongPeriod.edition,
                wrongPeriod.queue,new Object(),wrongPeriod.child,
                wrongPeriod.original,42L,"track-real","album-real","edition-real");
        Object wrongPeriodSource=wrongPeriod.source();
        yes(wrongPeriod.playback(wrongPeriodSource,new UC2(0,-1,true))
                .startsWith("original"),
                "same holder and MediaItem with a different Period cannot borrow the prior selection");
        invoke(CLOSE,wrongPeriodSource);

        Fixture requireTransfer=new Fixture();
        boolean dummyBridgeRejected=false;
        try {
            Native120SourceFirstAdapter.create(CC2.class.getClassLoader(),
                    requireTransfer.original,requireTransfer.expected,
                    requireTransfer.scope,
                    (a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                    URI_FACTORY,NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS);
        } catch(IllegalArgumentException denied) {dummyBridgeRejected=true;}
        yes(dummyBridgeRejected,
                "production #120 admission cannot accept dummy transfer listeners");

        boolean controlIdRejected=false;
        try {
            new Native120SourceFirstAdapter.Selected(requireTransfer.track,
                    requireTransfer.album,requireTransfer.edition,
                    requireTransfer.queue,requireTransfer.period,requireTransfer.child,
                    requireTransfer.original,42L,"track-real",
                    "album-real","edition\rwrong");
        } catch(IllegalArgumentException denied) {controlIdRejected=true;}
        yes(controlIdRejected,"control characters cannot become edition identity");

        Fixture symlink=new Fixture();
        java.nio.file.Path alias=Files.createTempFile("celikom120-link-",".bin");
        Files.delete(alias);
        Files.createSymbolicLink(alias,symlink.file.toPath());
        alias.toFile().deleteOnExit();
        symlink.grant[0]=new Native120SourceFirstAdapter.SignedAsset(
                new NativeProxyDataSourceFactory.Binding(alias.toFile(),
                    42L,"track-real","album-real","edition-real",()->true),
                10,hash(symlink.file),"audio/mpeg",System.currentTimeMillis()+100000L);
        Object aliasSource=symlink.source();
        yes(symlink.playback(aliasSource,new UC2(0,-1,true)).startsWith("original"),
                "signed media path symlink cannot impersonate sealed local file");
        yes(symlink.publisher.creates==1,
                "symlink denial preserves one complete original DataSource");
        invoke(CLOSE,aliasSource);

        System.out.println("NATIVE120_EXACT_ABI_SOURCE_FIRST_PASS checks="+checks);
    }
}
