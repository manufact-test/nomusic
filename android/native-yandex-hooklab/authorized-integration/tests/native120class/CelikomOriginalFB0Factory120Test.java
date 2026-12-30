import java.io.File;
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

/**
 * Two-level exact #120 staged factory -> deferred CC2 -> actual fB0 data
 * stream. All test media and host interfaces are synthetic.
 */
public final class CelikomOriginalFB0Factory120Test {
    private static int assertions;
    private static void yes(boolean condition,String name) {
        assertions++;
        if(!condition)throw new AssertionError(name+" (#"+assertions+")");
    }
    private static final Method MAKE,OPEN,REGISTER;
    static {
        try {
            MAKE=CC2.a.class.getMethod("for");
            OPEN=CC2.class.getMethod("if",UC2.class);
            REGISTER=CC2.class.getMethod("else",VJa.class);
        } catch(NoSuchMethodException err) {
            throw new ExceptionInInitializerError(err);
        }
    }
    private static Object invoke(Method method,Object receiver,Object... args)
            throws Throwable {
        try{return method.invoke(receiver,args);}
        catch(InvocationTargetException err){throw err.getCause();}
    }
    private static Object objectCall(Object proxy,Method method,Object[] args) {
        if(method.getName().equals("hashCode"))
            return System.identityHashCode(proxy);
        if(method.getName().equals("equals"))
            return proxy==(args==null?null:args[0]);
        return "CELIKOM-TestOriginal";
    }

    private static final class Publisher {
        int creates,opens,reads;
        final byte[] original="publisher-music".getBytes(StandardCharsets.UTF_8);
        CC2.a factory() {
            return (CC2.a)Proxy.newProxyInstance(CC2.a.class.getClassLoader(),
                    new Class<?>[]{CC2.a.class},(p,m,a)-> {
                        if(m.getDeclaringClass()==Object.class)
                            return objectCall(p,m,a);
                        creates++;
                        return (CC2)Proxy.newProxyInstance(CC2.class.getClassLoader(),
                                new Class<?>[]{CC2.class},new java.lang.reflect.InvocationHandler(){
                                    int pos;
                                    boolean closed;
                                    @Override public Object invoke(Object source,Method method,Object[] args) {
                                        if(method.getDeclaringClass()==Object.class)
                                            return objectCall(source,method,args);
                                        switch(method.getName()) {
                                            case "if":
                                                opens++;closed=false;
                                                pos=(int)((UC2)args[0]).position;
                                                return (long)(original.length-pos);
                                            case "read":
                                                reads++;
                                                if(closed)return -1;
                                                int got=Math.min((int)args[2],original.length-pos);
                                                if(got<=0)return -1;
                                                System.arraycopy(original,pos,(byte[])args[0],
                                                        (int)args[1],got);
                                                pos+=got;
                                                return got;
                                            case "else":return null;
                                            case "new":
                                                return android.net.Uri.parse(
                                                        "content://publisher/track");
                                            case "for":return Map.of("publisher",List.of("yes"));
                                            case "close":closed=true;return null;
                                            default:throw new AssertionError("method "+method);
                                        }
                                    }
                                });
                    });
        }
    }

    private static String hash(File file) throws Exception {
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(
                Files.readAllBytes(file.toPath()));
        StringBuilder builder=new StringBuilder(64);
        for(byte b:digest)builder.append(String.format("%02x",b&0xff));
        return builder.toString();
    }

    private static final class Fixture {
        final Publisher publisher=new Publisher();
        final CC2.a original=publisher.factory();
        final Object track=new Object(),album=new Object(),edition=new Object(),
                     queue=new Object(),period=new Object(),child=new Object();
        final File file;
        final Native120SourceFirstAdapter.Selected expected;
        final Native120SourceFirstAdapter.Selected[] current=new Native120SourceFirstAdapter.Selected[1];
        final Native120SourceFirstAdapter.SignedAsset[] approved=new Native120SourceFirstAdapter.SignedAsset[1];
        final Native120SourceFirstAdapter.LiveSelection live=
                new Native120SourceFirstAdapter.LiveSelection() {
                    public Native120SourceFirstAdapter.Selected current() {return current[0];}
                    public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected selection) {
                        return approved[0];
                    }
                };
        int mappings;
        Fixture() throws Exception {
            file=File.createTempFile("celikom-fb0-factory-120-",".bin");
            file.deleteOnExit();
            Files.write(file.toPath(),"ABCDEFGHIJ".getBytes(StandardCharsets.UTF_8));
            expected=new Native120SourceFirstAdapter.Selected(
                    track,album,edition,queue,period,child,original,42,
                    "track-id","album-id","edition-id");
            current[0]=expected;
            allow(hash(file),System.currentTimeMillis()+100000L);
        }
        void allow(String sha,long expiry) {
            NativeProxyDataSourceFactory.Binding b=
                    new NativeProxyDataSourceFactory.Binding(file,42,
                            "track-id","album-id","edition-id",
                            ()->expected.same(current[0]));
            approved[0]=new Native120SourceFirstAdapter.SignedAsset(
                    b,10,sha,"audio/mpeg",expiry);
        }
        CC2.a prepare() {
            return prepareWith((spec,selection,asset)->{
                mappings++;
                UC2 request=(UC2)spec;
                return new NativeProxyDataSourceFactory.Range(
                        request.position,request.length);
            });
        }
        CC2.a prepareWith(Native120SourceFirstAdapter.LocalRangeMap ranges) {
            return CelikomOriginalFB0Factory120.prepare(original,expected,live,ranges,
                    file->android.net.Uri.parse(file.toURI().toString()));
        }
        Object source(CC2.a factory) throws Throwable{return invoke(MAKE,factory);}
        String playback(Object source,UC2 spec) throws Throwable {
            invoke(OPEN,source,spec);
            byte[] buf=new byte[32];
            int count=(int)invoke(CC2.class.getMethod("read",
                    byte[].class,int.class,int.class),source,buf,0,buf.length);
            return count<0?"<EOS>":new String(buf,0,count,StandardCharsets.UTF_8);
        }
        Native120SourceFirstAdapter.Selected wrongAlbum() {
            return new Native120SourceFirstAdapter.Selected(
                    track,new Object(),edition,queue,period,child,original,42,
                    "track-id","album-id","edition-id");
        }
    }

    private static final class Events implements VJa {
        final List<String> events=new ArrayList<>();
        CC2 source;
        int original;
        @Override public void cLass(CC2 source,UC2 spec,boolean network) {
            this.source=source;events.add("end");
        }
        @Override public void cOnst(fB0 source,UC2 spec,boolean network) {
            this.source=source;events.add("init");
        }
        @Override public void sTrictfp(fB0 source,UC2 spec,boolean network) {
            this.source=source;events.add("start");
        }
        @Override public void tHrow(fB0 source,UC2 spec,boolean network,int bytes) {
            this.source=source;events.add("bytes:"+bytes);
        }
    }

    public static void main(String[] args) throws Throwable {
        Fixture f=new Fixture();
        CC2.a factory=f.prepare();
        Object source=f.source(factory);
        yes(f.publisher.creates==0,"original is not constructed on Factory or DataSource create");
        Events e=new Events();
        invoke(REGISTER,source,e);
        yes("BCD".equals(f.playback(source,new UC2(1,3))),
                "actual fB0 selected at FIRST open, exact local bytes returned");
        yes(e.source instanceof CelikomLocalFB0DataSource120,
                "listener sees concrete signed-ABI fB0 not deferred CC2 proxy");
        yes(e.events.equals(List.of("init","start","bytes:3")),
                "native fB0 transfer events pass through deferred outer proxy");
        yes(f.mappings==1 && f.publisher.creates==0,
                "first original DataSpec is mapped once without publisher Factory");
        yes("FGH".equals(f.playback(source,new UC2(5,3))),
                "seek within same selected source maps correct local bytes");
        yes(f.mappings==2 && f.publisher.creates==0,
                "seek rechecks mapping without switching to publisher");
        invoke(CC2.class.getMethod("close"),source);
        yes(e.events.equals(List.of("init","start","bytes:3","end",
                    "init","start","bytes:3","end")),
                "publisher's genuine fB0 helper event pairs balanced on seek/close");

        // The real #120 first open can carry a positive publisher length.
        // That length belongs to the original encoding, so the complete signed
        // local MP3 must be exposed; after its first positive read is delivered
        // through fB0, subsequent seeks use the local MP3 byte coordinates.
        Fixture finiteFirstOpen=new Fixture();
        List<Boolean> coordinateModes=new ArrayList<>();
        Native120SourceFirstAdapter.LocalRangeMap finiteMap=
                new Native120SourceFirstAdapter.LocalRangeMap() {
                    @Override public NativeProxyDataSourceFactory.Range map(
                            Object spec,Native120SourceFirstAdapter.Selected selected,
                            Native120SourceFirstAdapter.SignedAsset signed)
                            throws IOException {
                        return map(spec,selected,signed,false);
                    }
                    @Override public NativeProxyDataSourceFactory.Range map(
                            Object spec,Native120SourceFirstAdapter.Selected selected,
                            Native120SourceFirstAdapter.SignedAsset signed,
                            boolean localCoordinatesConfirmed) throws IOException {
                        coordinateModes.add(localCoordinatesConfirmed);
                        UC2 request=(UC2)spec;
                        if(!localCoordinatesConfirmed) {
                            if(request.position!=0
                                    || (request.length!=-1 && request.length<=0))
                                throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                            return new NativeProxyDataSourceFactory.Range(0,-1);
                        }
                        return new NativeProxyDataSourceFactory.Range(
                                request.position,request.length);
                    }
                };
        Object finiteSource=finiteFirstOpen.source(finiteFirstOpen.prepareWith(finiteMap));
        yes("ABCDEFGHIJ".equals(
                finiteFirstOpen.playback(finiteSource,new UC2(0,1))),
                "positive publisher first-open length does not truncate the signed MP3");
        yes(coordinateModes.equals(List.of(false)),
                "first local open uses publisher-origin coordinates");
        yes("DEFG".equals(
                finiteFirstOpen.playback(finiteSource,new UC2(3,4))),
                "post-read seek uses local MP3 coordinates");
        yes(coordinateModes.equals(List.of(false,true)),
                "local coordinates are enabled only after positive bytes reach original host");
        invoke(CC2.class.getMethod("close"),finiteSource);

        // A seek before any positive local byte reaches the host still carries
        // publisher coordinates and must fail closed, even after open returned.
        Fixture preReadSeek=new Fixture();
        List<Boolean> preReadModes=new ArrayList<>();
        Native120SourceFirstAdapter.LocalRangeMap preReadMap=
                new Native120SourceFirstAdapter.LocalRangeMap() {
                    @Override public NativeProxyDataSourceFactory.Range map(
                            Object spec,Native120SourceFirstAdapter.Selected selected,
                            Native120SourceFirstAdapter.SignedAsset signed)
                            throws IOException {
                        return map(spec,selected,signed,false);
                    }
                    @Override public NativeProxyDataSourceFactory.Range map(
                            Object spec,Native120SourceFirstAdapter.Selected selected,
                            Native120SourceFirstAdapter.SignedAsset signed,
                            boolean localCoordinatesConfirmed) throws IOException {
                        preReadModes.add(localCoordinatesConfirmed);
                        UC2 request=(UC2)spec;
                        if(!localCoordinatesConfirmed) {
                            if(request.position!=0
                                    || (request.length!=-1 && request.length<=0))
                                throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                            return new NativeProxyDataSourceFactory.Range(0,-1);
                        }
                        return new NativeProxyDataSourceFactory.Range(
                                request.position,request.length);
                    }
                };
        Object preReadSource=preReadSeek.source(preReadSeek.prepareWith(preReadMap));
        invoke(OPEN,preReadSource,new UC2(0,1));
        boolean preReadSeekRejected=false;
        try {invoke(OPEN,preReadSource,new UC2(3,4));}
        catch(IOException expected) {preReadSeekRejected=true;}
        yes(preReadSeekRejected && preReadModes.equals(List.of(false,false)),
                "nonzero seek before positive host read remains publisher-origin and is rejected");
        yes(preReadSeek.publisher.creates==0,
                "pre-read seek rejection never switches to original after local commit");
        invoke(CC2.class.getMethod("close"),preReadSource);

        Fixture late=new Fixture();
        late.approved[0]=null;
        Object pending=late.source(late.prepare());
        yes(late.publisher.creates==0,"no grant at factory time still deferred");
        late.allow(hash(late.file),System.currentTimeMillis()+100000L);
        yes("ABC".equals(late.playback(pending,new UC2(0,3))),
                "signed file arriving before first open can be admitted");
        invoke(CC2.class.getMethod("close"),pending);

        Fixture missing=new Fixture();
        missing.approved[0]=null;
        Object original=missing.source(missing.prepare());
        yes(missing.playback(original,new UC2(0,-1)).equals("publisher-music"),
                "no signed grant chooses entire ORIGINAL song");
        yes(missing.publisher.creates==1,"publisher factory called exactly once");
        missing.allow(hash(missing.file),System.currentTimeMillis()+100000L);
        yes(missing.playback(original,new UC2(0,-1)).equals("publisher-music"),
                "late grant cannot upgrade pinned original DataSource");
        yes(missing.publisher.creates==1,"late grant does not create second publisher");
        invoke(CC2.class.getMethod("close"),original);

        Fixture album=new Fixture();
        Object albumSource=album.source(album.prepare());
        album.current[0]=album.wrongAlbum();
        yes(album.playback(albumSource,new UC2(0,-1)).equals("publisher-music"),
                "same numeric Album but different ORIGINAL Album object falls back");
        yes(album.publisher.creates==1,"wrong Album only one original Factory");
        invoke(CC2.class.getMethod("close"),albumSource);

        Fixture wrongHash=new Fixture();
        wrongHash.allow("0".repeat(64),System.currentTimeMillis()+100000L);
        Object wrongHashSource=wrongHash.source(wrongHash.prepare());
        yes(wrongHash.playback(wrongHashSource,new UC2(0,-1))
                .equals("publisher-music"),
                "tampered signed asset never becomes local fB0 source");
        invoke(CC2.class.getMethod("close"),wrongHashSource);

        Fixture expired=new Fixture();
        expired.allow(hash(expired.file),System.currentTimeMillis()-1000L);
        Object expiredSource=expired.source(expired.prepare());
        yes(expired.playback(expiredSource,new UC2(0,-1))
                .equals("publisher-music"),
                "expired signed asset never becomes local fB0 source");
        invoke(CC2.class.getMethod("close"),expiredSource);

        Fixture sourceChanged=new Fixture();
        Object selected=sourceChanged.source(sourceChanged.prepare());
        yes("AB".equals(sourceChanged.playback(selected,new UC2(0,2))),
                "selected local source initially reads correct bytes");
        sourceChanged.current[0]=sourceChanged.wrongAlbum();
        boolean staleReadRejected=false;
        try {CC2.class.getMethod("read",byte[].class,int.class,int.class)
                .invoke(selected,new byte[4],0,4);}
        catch(InvocationTargetException err){
            staleReadRejected=err.getCause() instanceof IOException;
        }
        yes(staleReadRejected,"Next invalidates stale selected fB0 without original mixing");
        yes(sourceChanged.publisher.creates==0,
                "no publisher fallback after alternate committed");
        invoke(CC2.class.getMethod("close"),selected);

        Fixture incompatible=new Fixture();
        Object incompatibleSource=incompatible.source(incompatible.prepareWith(
                (spec,selection,asset)->{
                    throw new NativeProxyDataSourceFactory.IncompatibleLocalDataSpec();
                }));
        yes(incompatible.playback(incompatibleSource,new UC2(0,-1))
                .equals("publisher-music"),
                "unmapped publisher byte positions keep complete original");
        invoke(CC2.class.getMethod("close"),incompatibleSource);

        Fixture badFactory=new Fixture();
        boolean mismatch=false;
        try {
            CelikomOriginalFB0Factory120.prepare(
                new Publisher().factory(),badFactory.expected,badFactory.live,
                (a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                file->android.net.Uri.parse(file.toURI().toString()));
        } catch(IllegalArgumentException rejected){mismatch=true;}
        yes(mismatch,"prepared Factory must be exact current publisher object");

        Fixture brokenObserver=new Fixture();
        Native120SourceFirstAdapter.LiveSelection throwingOwner=
                new Native120SourceFirstAdapter.LiveSelection() {
                    public Native120SourceFirstAdapter.Selected current() {
                        throw new IllegalStateException("synthetic stale queue owner");
                    }
                    public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected selected) {
                        throw new AssertionError("grant must not be queried");
                    }
                };
        CC2.a originalOnOwnerLoss=CelikomOriginalFB0Factory120.prepare(
                brokenObserver.original,brokenObserver.expected,
                throwingOwner,(a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                file->android.net.Uri.parse(file.toURI().toString()));
        Object lost=brokenObserver.source(originalOnOwnerLoss);
        yes("publisher-music".equals(brokenObserver.playback(lost,new UC2(0,-1))),
                "missing current identity observer cannot promote local source");
        yes(brokenObserver.publisher.creates==1,
                "observer exception still delegates to exact original once");
        invoke(CC2.class.getMethod("close"),lost);

        // First-open admission is still BEFORE the ALT decision. A
        // host resolver exception must choose the entire original source.
        Fixture rangeIOException=new Fixture();
        Object rangeIOExceptionSource=rangeIOException.source(rangeIOException.prepareWith(
                (spec,selection,asset)->{
                    throw new IOException("synthetic original DataSpec unavailable");
                }));
        yes("publisher-music".equals(
                rangeIOException.playback(rangeIOExceptionSource,new UC2(0,-1))),
                "precommit original DataSpec IOException keeps full publisher playback");
        yes(rangeIOException.publisher.creates==1,
                "precommit IO rejection creates exactly one original source");
        invoke(CC2.class.getMethod("close"),rangeIOExceptionSource);

        Fixture rangeRuntime=new Fixture();
        Object rangeRuntimeSource=rangeRuntime.source(rangeRuntime.prepareWith(
                (spec,selection,asset)->{
                    throw new IllegalStateException("synthetic mapper source was replaced");
                }));
        yes("publisher-music".equals(
                rangeRuntime.playback(rangeRuntimeSource,new UC2(0,-1))),
                "precommit mapper RuntimeException keeps entire publisher original");
        invoke(CC2.class.getMethod("close"),rangeRuntimeSource);

        Fixture recheckedOwner=new Fixture();
        java.util.concurrent.atomic.AtomicInteger identityCalls=
                new java.util.concurrent.atomic.AtomicInteger();
        Native120SourceFirstAdapter.LiveSelection racingOwner=
                new Native120SourceFirstAdapter.LiveSelection() {
                    public Native120SourceFirstAdapter.Selected current() {
                        if(identityCalls.incrementAndGet()==2)
                            throw new IllegalStateException("synthetic Next between probes");
                        return recheckedOwner.expected;
                    }
                    public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected selected) {
                        return recheckedOwner.approved[0];
                    }
                };
        CC2.a racingFactory=CelikomOriginalFB0Factory120.prepare(
                recheckedOwner.original,recheckedOwner.expected,racingOwner,
                (a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                file->android.net.Uri.parse(file.toURI().toString()));
        Object racingSource=recheckedOwner.source(racingFactory);
        yes("publisher-music".equals(
                recheckedOwner.playback(racingSource,new UC2(0,-1))),
                "selected owner failure after grant never cuts the original stream");
        yes(recheckedOwner.publisher.creates==1,
                "racing selection cannot create a second source");
        invoke(CC2.class.getMethod("close"),racingSource);

        Fixture bindingError=new Fixture();
        NativeProxyDataSourceFactory.Binding rejectingBinding=
                new NativeProxyDataSourceFactory.Binding(bindingError.file,42,
                    "track-id","album-id","edition-id",
                    ()->{throw new IllegalStateException("synthetic revoked scope");});
        bindingError.approved[0]=new Native120SourceFirstAdapter.SignedAsset(
                rejectingBinding,10,hash(bindingError.file),
                "audio/mpeg",System.currentTimeMillis()+100000L);
        Object bindingErrorSource=bindingError.source(bindingError.prepare());
        yes("publisher-music".equals(
                bindingError.playback(bindingErrorSource,new UC2(0,-1))),
                "throwing signed binding probe is never accepted as ALT");
        invoke(CC2.class.getMethod("close"),bindingErrorSource);

        Fixture seekMappingFailure=new Fixture();
        java.util.concurrent.atomic.AtomicInteger seeks=
                new java.util.concurrent.atomic.AtomicInteger();
        Object pinnedLocal=seekMappingFailure.source(seekMappingFailure.prepareWith(
                (spec,selection,asset)->{
                    if(seeks.incrementAndGet()>1)
                        throw new IOException("synthetic seek mapper invalidated");
                    UC2 request=(UC2)spec;
                    return new NativeProxyDataSourceFactory.Range(
                        request.position,request.length);
                }));
        yes("AB".equals(seekMappingFailure.playback(pinnedLocal,new UC2(0,2))),
                "ALT file is selected before tested seek mapping failure");
        boolean failedSeek=false;
        try {invoke(OPEN,pinnedLocal,new UC2(3,2));}
        catch(IOException expected) {failedSeek=true;}
        yes(failedSeek && seekMappingFailure.publisher.creates==0,
                "postcommit seek failure must not switch the decoder to publisher");
        invoke(CC2.class.getMethod("close"),pinnedLocal);

        Fixture guardFixture=new Fixture();
        boolean simpleProxyForbidden=false;
        try {
            Native120SourceFirstAdapter.create(
                    CC2.class.getClassLoader(),guardFixture.original,
                    guardFixture.expected,guardFixture.live,
                    (a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
                    file->android.net.Uri.parse(file.toURI().toString()),
                    new NativeProxyDataSourceFactory.TransferListenerBridge() {
                        public void onInitializing(Object l,Object s,Object spec){}
                        public void onStart(Object l,Object s,Object spec){}
                        public void onBytesTransferred(Object l,Object s,Object spec,int count){}
                        public void onEnd(Object l,Object s,Object spec){}
                    });
        } catch(IllegalArgumentException incompatibility) {
            simpleProxyForbidden="NATIVE120_CLASS_BACKED_LISTENER_SOURCE_REQUIRED"
                    .equals(incompatibility.getMessage());
        }
        yes(simpleProxyForbidden,
                "real signed fB0 class forbids old interface-only source Proxy");
        yes(guardFixture.publisher.creates==0,
                "ABI rejection never touches original factory or player");

        Fixture missingFile=new Fixture();
        Object disappeared=missingFile.source(missingFile.prepare());
        yes(missingFile.file.delete(),"local file disappears before first open");
        yes(missingFile.playback(disappeared,new UC2(0,-1))
                .equals("publisher-music"),
                "file removed before first source choice keeps entire publisher original");
        invoke(CC2.class.getMethod("close"),disappeared);

        System.out.println("NATIVE120_STAGED_CLASS_FACTORY_JVM_PASS checks="+assertions);
    }
}
