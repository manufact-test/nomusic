package pro.celikom.yandex.nativehooklab;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/** Synthetic authenticated-server response fixtures, not a publisher runtime test. */
public final class NativeAuthorizedLocalAssetStoreTest {
    private static final long NOW=1796300000000L;
    private static final long EXPIRY=NOW+120000L;
    private static final byte[] MEDIA="CELIKOM-authorized-audio-test".getBytes(StandardCharsets.US_ASCII);
    private static final String ORIGIN="https://audio.example";
    private static final String SESSION="42";
    private static final String TRACK="132465315";
    private static final String ALBUM="123";
    private static final String EDITION="original";
    private static final String TOKEN="a".repeat(64);

    private static void check(boolean value,String reason) {
        if(!value)throw new AssertionError(reason);
    }
    private static String etag(byte[] bytes,long version) throws Exception {
        byte[] hash=MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder out=new StringBuilder("\"");
        for(byte b:hash)out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
        return out.append('-').append(version).append('"').toString();
    }
    private static NativeGrantContract.Grant grant(String track,String album,
            String edition,String session,long expires,boolean entitled) {
        return new NativeGrantContract.Grant(track,album,edition,180000L,3,
                true,entitled,ORIGIN+"/api/v1/audio/7?token="+TOKEN+
                "&expires="+expires/1000L+(session==null?"":"&sid="+session),
                expires,"audio/mpeg");
    }
    private static NativeGrantContract.Grant correctGrant() {
        return grant(TRACK,ALBUM,EDITION,SESSION,EXPIRY,true);
    }
    private static final class Reply implements NativeAuthorizedLocalAssetStore.Response {
        final InputStream stream;
        final long length;
        final String mime,tag;
        boolean closed;
        Reply(InputStream stream,long length,String mime,String tag) {
            this.stream=stream;this.length=length;this.mime=mime;this.tag=tag;
        }
        @Override public InputStream body(){return stream;}
        @Override public long length(){return length;}
        @Override public String mime(){return mime;}
        @Override public String etag(){return tag;}
        @Override public void close()throws IOException{closed=true;stream.close();}
    }
    private static Reply reply(byte[] bytes,long length,String mime,String tag) {
        return new Reply(new ByteArrayInputStream(bytes),length,mime,tag);
    }
    private static final class Fixture implements AutoCloseable {
        final Object session=new Object(),track=new Object(),
                album=new Object(),source=new Object(),engine=new Object(),
                player=new Object(),nzi=new Object();
        Object queue=new Object();
        NativeCurrentSourceIdentityWitness.SelectedSourceProof proof;
        final NativeCurrentSourceIdentityWitness publisher=
                new NativeCurrentSourceIdentityWitness();
        final AtomicLong now=new AtomicLong(NOW);
        final File cache;
        final NativeAuthorizedLocalAssetStore store;
        Reply pending;
        int requests;
        Fixture()throws Exception{
            cache=Files.createTempDirectory("celikom-authorized-fixture").toFile();
            store=new NativeAuthorizedLocalAssetStore(cache,ORIGIN,now::get,g->{
                requests++;
                if(pending==null)throw new IOException("FIXTURE_RESPONSE_MISSING");
                Reply response=pending;pending=null;return response;
            });
        }
        NativeAuthorizedLocalAssetStore.Selection select(){
            NativeCurrentSourceIdentityWitness.Scope scope=
                    publisher.begin(player,queue,engine);
            publisher.routerStarted(queue,nzi);
            publisher.nziCompared(new Object(),nzi,true);
            publisher.routerReturned(queue,source);
            publisher.finish(scope,true,engine);
            publisher.compositeItemReturned(source,queue);
            publisher.currentItemReturned(player,queue);
            publisher.engineObserved(player,engine);
            publisher.queuePayloadObserved(engine,java.util.List.of(queue));
            proof=publisher.verifiedSelectedSource(player,engine,queue,queue,source);
            check(proof!=null && publisher.stillVerified(proof),
                    "fixture original selected queue/Exo/Gdj source was proven");
            return store.selectVerified(publisher,proof,session,SESSION,
                    queue,track,album,source,TRACK,ALBUM,EDITION,180000L);
        }
        NativeProxyDataSourceFactory.Binding bind(NativeAuthorizedLocalAssetStore.Selection selection){
            return store.binding(selection,session,queue,track,album,source);
        }
        int files(){
            File[] files=new File(cache,"authorized-source").listFiles();
            if(files==null)return 0;
            int count=0;
            for(File f:files)
                if(!".celikom-store.lock".equals(f.getName()))count++;
            return count;
        }
        @Override public void close()throws IOException{
            store.close();
            File dir=new File(cache,"authorized-source");
            File[] files=dir.listFiles();
            if(files!=null)for(File file:files)Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(dir.toPath());
            Files.deleteIfExists(cache.toPath());
        }
    }

    public interface Factory { Source create(); }
    public interface Listener {}
    public static final class Spec {
        final long position,length;
        Spec(long position,long length){this.position=position;this.length=length;}
    }
    public interface Source {
        long open(Spec spec)throws IOException;
        int read(byte[] out,int offset,int size)throws IOException;
        void close()throws IOException;
        URI getUri();
        Map<String,java.util.List<String>> getResponseHeaders();
        void addTransferListener(Listener l);
    }
    private static final class Original implements Source {
        @Override public long open(Spec spec){return 0;}
        @Override public int read(byte[] out,int offset,int size){return -1;}
        @Override public void close(){}
        @Override public URI getUri(){return null;}
        @Override public Map<String,java.util.List<String>> getResponseHeaders(){return Map.of();}
        @Override public void addTransferListener(Listener l){}
    }
    private static Factory factory(Fixture f,NativeAuthorizedLocalAssetStore.Selection selection,
            int[] originals) {
        Factory original=()->{originals[0]++;return new Original();};
        return (Factory)NativeProxyDataSourceFactory.createWithOriginalFallback(
                Factory.class.getClassLoader(),Factory.class,Source.class,Spec.class,
                original,()->f.bind(selection),spec->{
                    Spec r=(Spec)spec;
                    return new NativeProxyDataSourceFactory.Range(r.position,r.length);
                },File::toURI,NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS);
    }

    private static void exactAssetFactoryLifecycle()throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection s=f.select();
            check(f.store.selectVerified(f.publisher,f.proof,f.session,SESSION,
                    f.queue,f.track,f.album,f.source,TRACK,ALBUM,EDITION,
                    180000L)==s,
                    "same live publisher source re-observed before download is idempotent");
            int[] originals={0};
            Factory factory=factory(f,s,originals);
            check(factory.create() instanceof Original && originals[0]==1,
                    "no asset must preserve exact original Factory");
            check(!f.store.materialize(s,grant("1",ALBUM,EDITION,SESSION,EXPIRY,true)),
                    "wrong track rejected");
            check(!f.store.materialize(s,grant(TRACK,"999",EDITION,SESSION,EXPIRY,true)),
                    "wrong album rejected");
            check(!f.store.materialize(s,grant(TRACK,ALBUM,"remix",SESSION,EXPIRY,true)),
                    "wrong edition rejected");
            check(!f.store.materialize(s,grant(TRACK,ALBUM,EDITION,"99",EXPIRY,true)),
                    "another authenticated session's ticket rejected");
            check(!f.store.materialize(s,grant(TRACK,ALBUM,EDITION,null,EXPIRY,true)),
                    "unscoped test ticket rejected");
            check(!f.store.materialize(s,grant(TRACK,ALBUM,EDITION,SESSION,EXPIRY,false)),
                    "not entitled rejected");
            check(!f.store.materialize(s,grant(TRACK,ALBUM,EDITION,SESSION,NOW-1000,true)),
                    "expired grant rejected");
            check(f.requests==0 && f.files()==0,"no rejected grant reaches the transport");

            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            Reply issued=f.pending;
            check(f.store.materialize(s,correctGrant()) && issued.closed,
                    "full response digest/version verified and closed");
            check(f.requests==1 && f.files()==1,"only complete asset remains");
            NativeCurrentSourceIdentityWitness.SelectedSourceProof freshProof=
                    f.publisher.verifiedSelectedSource(f.player,f.engine,
                            f.queue,f.queue,f.source);
            check(freshProof!=null && freshProof!=f.proof
                    && f.proof.sameOriginalSelection(freshProof),
                    "new proof instance identifies unchanged original source epoch");
            NativeAuthorizedLocalAssetStore.Selection repeated=f.store.selectVerified(
                    f.publisher,freshProof,f.session,SESSION,f.queue,f.track,
                    f.album,f.source,TRACK,ALBUM,EDITION,180000L);
            check(repeated==s && f.bind(s)!=null && f.files()==1
                    && f.requests==1,
                    "pause/resume observer must preserve approved file and generation");
            check(f.store.binding(s,new Object(),f.queue,f.track,f.album,f.source)==null,
                    "different session object rejected");
            check(f.store.binding(s,f.session,new Object(),f.track,f.album,f.source)==null,
                    "wrong queue reference rejected despite same semantic ID");
            check(f.store.binding(s,f.session,f.queue,new Object(),f.album,f.source)==null,
                    "wrong Track ref rejected");
            check(f.store.binding(s,f.session,f.queue,f.track,new Object(),f.source)==null,
                    "wrong Album ref rejected");
            check(f.store.binding(s,f.session,f.queue,f.track,f.album,new Object())==null,
                    "wrong Source ref rejected");
            NativeProxyDataSourceFactory.Binding bound=f.bind(s);
            check(bound!=null && bound.isCurrent(),"same exact tuple owns local file");
            check(Arrays.equals(MEDIA,Files.readAllBytes(bound.file.toPath())),
                    "materialized bytes match authenticated complete response");
            check(!f.store.materialize(s,correctGrant()) && f.requests==1,
                    "same generation cannot replace published asset");

            Source replacement=factory.create();
            check(!(replacement instanceof Original),"exact binding provides alternate source");
            byte[] out=new byte[32];
            check(replacement.open(new Spec(3,5))==5,"bounded local open");
            check(replacement.read(out,0,out.length)==5 &&
                    Arrays.equals(Arrays.copyOfRange(MEDIA,3,8),Arrays.copyOf(out,5)),
                    "Factory -> DataSource -> exact downloaded bytes");
            check(replacement.read(out,0,1)==-1,"bounded EOF");
            replacement.close();
            check(replacement.open(new Spec(7,-1))==MEDIA.length-7,"seek same asset");
            NativeAuthorizedLocalAssetStore.Selection next=f.select();
            check(next.generation>s.generation && !bound.isCurrent() && f.bind(s)==null
                    && f.bind(next)==null,"same ID replay invalidates previous file");
            boolean stale=false;
            try {replacement.read(out,0,1);}catch(IOException expected){stale=true;}
            replacement.close();
            check(stale && originals[0]==1,"committed old source never mixes original bytes");
            check(factory.create() instanceof Original && originals[0]==2,
                    "stale Factory cannot obtain new asset");
            check(f.files()==0,"old complete asset cleaned up");
        }
    }

    private static void assertBadResponse(Fixture f,
            NativeAuthorizedLocalAssetStore.Selection s,Reply reply)throws Exception {
        f.pending=reply;
        boolean rejected=false;
        try {f.store.materialize(s,correctGrant());}catch(IOException expected){rejected=true;}
        check(rejected && reply.closed && f.bind(s)==null && f.files()==0,
                "invalid response leaves no playable or partial file");
    }
    private static void invalidResponseAndRetry()throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection s=f.select();
            assertBadResponse(f,s,reply(MEDIA,MEDIA.length+1,"audio/mpeg",etag(MEDIA,3)));
            assertBadResponse(f,s,reply(MEDIA,MEDIA.length-1,"audio/mpeg",etag(MEDIA,3)));
            assertBadResponse(f,s,reply(MEDIA,0,"audio/mpeg",etag(MEDIA,3)));
            assertBadResponse(f,s,reply(MEDIA,MEDIA.length,"audio/mp4",etag(MEDIA,3)));
            assertBadResponse(f,s,reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,4)));
            assertBadResponse(f,s,reply(MEDIA,MEDIA.length,"audio/mpeg",null));
            byte[] other=MEDIA.clone();other[0]^=1;
            assertBadResponse(f,s,reply(other,other.length,"audio/mpeg",etag(MEDIA,3)));
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(s,correctGrant()),"retry after failed response");
            NativeProxyDataSourceFactory.Binding bound=f.bind(s);
            check(bound!=null,"successful retry ready");
            f.now.set(EXPIRY);
            check(!bound.isCurrent() && f.bind(s)==null,
                    "grant expiration forbids new/current alternate source use");
            f.store.invalidate();
            check(f.files()==0,"logout/Stop cleans local authorized asset");
        }
    }
    private static void selectionChangesDuringDownload()throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection before=f.select();
            final NativeAuthorizedLocalAssetStore.Selection[] next={null};
            InputStream body=new ByteArrayInputStream(MEDIA) {
                @Override public synchronized int read(byte[] out,int offset,int length) {
                    if(next[0]==null)next[0]=f.select();
                    return super.read(out,offset,length);
                }
            };
            Reply old=new Reply(body,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            f.pending=old;
            check(!f.store.materialize(before,correctGrant()) && old.closed,
                    "Next during full download cannot publish old generation");
            check(next[0]!=null && f.files()==0 && f.bind(next[0])==null,
                    "cancelled download removed its unique partial file");
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(next[0],correctGrant()) &&
                    f.bind(before)==null && f.bind(next[0])!=null,
                    "next generation owns only its separately validated asset");
        }
    }
    private static void actualNextWithoutNewDownloadRevokesExistingAsset()
            throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection s=f.select();
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(s,correctGrant()),
                    "correct original selected source and signed grant ready");
            NativeProxyDataSourceFactory.Binding bound=f.bind(s);
            check(bound!=null && bound.isCurrent(),
                    "asset bound to exact current original queue and source");
            // Native player moves to another item WITHOUT calling the
            // CELIKOM store. The native witness itself must revoke bytes.
            f.publisher.begin(f.player,new Object(),f.engine);
            check(!bound.isCurrent() && f.bind(s)==null,
                    "real native Next invalidates already created local file binding");
            check(!f.store.materialize(s,correctGrant()),
                    "stale native original queue cannot download a new source");
            check(f.store.binding(s,f.session,f.queue,f.track,f.album,f.source)==null,
                    "stale selected native source cannot be republished");
        }
    }

    private static void invalidOriginalSelectionRejectedBeforeAnyDownload()
            throws Exception {
        try(Fixture f=new Fixture()){
            check(f.store.selectVerified(f.publisher,null,f.session,SESSION,
                    f.queue,f.track,f.album,f.source,TRACK,ALBUM,EDITION,
                    180000L)==null,
                    "no real original selected proof means no local asset selection");
            check(f.requests==0 && f.files()==0,
                    "missing original selection must never touch signed audio endpoint");
        }
    }

    /**
     * Synthetic signed-asset and exact original Q9j.c/Gdj child identity.
     * This tests preparation only; it is NOT live native hook activation.
     */
    private static void productionFactoryGateUsesOnlySelectedOriginal()throws Exception {
        try(Fixture f=new Fixture()){
            ClassLoader loader=NativeAuthorizedLocalAssetStoreTest.class.getClassLoader();
            HookSpec.SourceFactoryContract contract=HookSpec.findSourceFactoryContract(loader);
            java.lang.reflect.Constructor<?> itemCtor=
                    Class.forName("wzi",false,loader).getDeclaredConstructor();
            itemCtor.setAccessible(true);
            f.queue=itemCtor.newInstance();
            NativeAuthorizedLocalAssetStore.Selection selection=f.select();
            java.lang.reflect.Constructor<?> originalCtor=
                    Class.forName("kc6",false,loader).getDeclaredConstructor();
            originalCtor.setAccessible(true);
            Object originalFactory=originalCtor.newInstance();
            java.lang.reflect.Constructor<?> providerCtor=
                    Class.forName("al8",false,loader).getDeclaredConstructor();
            providerCtor.setAccessible(true);
            Object provider=providerCtor.newInstance();
            Object child=java.lang.reflect.Proxy.newProxyInstance(loader,
                    new Class<?>[]{contract.createMediaSource.getReturnType()},
                    (proxy,method,args)->null);
            NativeFactorySourceLineageWitness lineage=
                    new NativeFactorySourceLineageWitness();
            lineage.builderReturned(originalFactory,provider);
            lineage.childCreated(provider,f.queue,child);
            lineage.compositeReturned(f.source,child);
            NativeProxyDataSourceFactory.TransferListenerBridge events=
                    NativeExactTransferListenerBridge.resolve(
                            contract.addTransferListener.getParameterTypes()[0],
                            contract.dataSourceInterface,contract.dataSpecClass,
                            "i","s","b","e");
            NativeProxyDataSourceFactory.TransferListenerBridge fakeEvents=
                    new NativeProxyDataSourceFactory.TransferListenerBridge() {
                @Override public void onInitializing(Object l,Object s,Object d){}
                @Override public void onStart(Object l,Object s,Object d){}
                @Override public void onBytesTransferred(Object l,Object s,Object d,int b){}
                @Override public void onEnd(Object l,Object s,Object d){}
            };
            NativeProxyDataSourceFactory.UriFactory uri=
                    file->android.net.Uri.parse(file.toURI().toString());
            Object before=NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,events);
            check(before==originalFactory,
                    "no admitted authorized file means exact original Factory unchanged");
            // This JVM suite intentionally has NO original g73 and no
            // authorized class-backed bridge installed. Unlike the new
            // isolated #192 synthetic fixture, real production must
            // preserve the publisher Factory when that class is absent.
            check(NativeProductionFactoryProxyGate.prepareOriginalG73Deferred(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri)==originalFactory,
                    "without signed g73 compatible host exact issuer Factory stays original");
            check(NativeProductionFactoryProxyGate.prepareDeferred(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,fakeEvents)==originalFactory,
                    "arbitrary no-op transfer callbacks cannot arm production source");
            // Factory.a() can precede completion of an authorized download.
            // A deferred typed source must not call the publisher Factory or
            // choose an alternate until its first open, after the grant is ready.
            Object deferred=NativeProductionFactoryProxyGate.prepareDeferred(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,events);
            check(deferred!=originalFactory && java.lang.reflect.Proxy.isProxyClass(
                    deferred.getClass()),
                    "exact current original Factory supports deferred authorized admission");
            Object earlySource=contract.createDataSource.invoke(deferred);
            check(f.store.binding(selection,f.session,f.queue,f.track,
                    f.album,f.source)==null,
                    "deferred Factory.a does not invent a local file or grant");
            check(NativeProductionFactoryProxyGate.prepareDeferred(
                    loader,contract,lineage,f.publisher,null,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,events)==originalFactory,
                    "deferred factory still refuses missing selected publisher proof");
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(selection,correctGrant()),
                    "exact signed local materialized asset ready");
            java.lang.reflect.Constructor<?> deferredSpecCtor=
                    contract.dataSpecClass.getDeclaredConstructors()[0];
            deferredSpecCtor.setAccessible(true);
            Object deferredSpec=deferredSpecCtor.newInstance(
                    android.net.Uri.parse("https://celikom.invalid/deferred"),
                    0L,1,null,Map.of(),2L,4L,"local-after-factory",0);
            check(((Long)contract.open.invoke(earlySource,deferredSpec))==4L,
                    "signed asset completes AFTER Factory.a but BEFORE selected open");
            byte[] earlyBytes=new byte[16];
            check(((Integer)contract.read.invoke(earlySource,earlyBytes,0,16))==4
                    && Arrays.equals(Arrays.copyOfRange(MEDIA,2,6),
                            Arrays.copyOf(earlyBytes,4)),
                    "deferred exact selected Factory delivers real verified local bytes");
            contract.close.invoke(earlySource);
            check(NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,new Object(),f.source,child,f.session,
                    f.track,f.album,uri,events)==originalFactory,
                    "other timeline Wzi must retain original factory");
            check(NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,new Object(),f.session,
                    f.track,f.album,uri,events)==originalFactory,
                    "wrong selected child must retain original factory");
            check(NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,new Object(),
                    f.track,f.album,uri,events)==originalFactory,
                    "foreign session cannot use approved local file");
            check(NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS)
                    ==originalFactory,
                    "unverified transfer-listener bridge cannot arm production Factory");
            check(NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,fakeEvents)==originalFactory,
                    "even non-singleton fake listener callbacks must preserve original Factory");
            Object prepared=NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,events);
            check(prepared!=originalFactory && java.lang.reflect.Proxy.isProxyClass(
                    prepared.getClass()),
                    "exact lineage and approved asset can prepare typed Factory Proxy");
            Object local=contract.createDataSource.invoke(prepared);
            java.lang.reflect.Constructor<?> specCtor=
                    contract.dataSpecClass.getDeclaredConstructors()[0];
            specCtor.setAccessible(true);
            Object spec=specCtor.newInstance(
                    android.net.Uri.parse("https://celikom.invalid/test"),
                    0L,1,null,Map.of(),3L,5L,"local",0);
            check(((Long)contract.open.invoke(local,spec))==5L,
                    "Factory product handles original DataSpec with exact local range");
            byte[] out=new byte[32];
            check(((Integer)contract.read.invoke(local,out,0,20))==5
                    && Arrays.equals(Arrays.copyOfRange(MEDIA,3,8),
                    Arrays.copyOf(out,5)),
                    "selected Factory Proxy reads exactly approved audio file bytes");
            Object pendingOnNext=contract.createDataSource.invoke(deferred);
            f.publisher.begin(f.player,new Object(),f.engine);
            // Deferred DataSource existed before Next but was never opened.
            // Its first open after Next must choose the ORIGINAL current
            // publisher Factory, not borrow this old signed CELIKOM file.
            check(((Long)contract.open.invoke(pendingOnNext,spec))==9L,
                    "deferred old-queue source chooses original after native Next");
            byte[] publisherBytes=new byte[4];
            check(((Integer)contract.read.invoke(pendingOnNext,
                    publisherBytes,0,4))==1 && publisherBytes[0]==42,
                    "post-Next source returns publisher marker, never stale local bytes");
            contract.close.invoke(pendingOnNext);
            Object stale=NativeProductionFactoryProxyGate.prepare(
                    loader,contract,lineage,f.publisher,f.proof,f.store,selection,
                    originalFactory,f.queue,f.queue,f.source,child,f.session,
                    f.track,f.album,uri,events);
            check(stale==originalFactory,
                    "Next revokes prepared Factory and uses original instance");
            boolean oldReadRejected=false;
            try {
                contract.read.invoke(local,out,0,1);
            } catch(java.lang.reflect.InvocationTargetException failure) {
                oldReadRejected=failure.getCause() instanceof IOException;
            }
            check(oldReadRejected,"Next refuses old alternate source bytes");
            contract.close.invoke(local);
        }
    }

    private static void changedIdentityRevokesEvenIfSourceReferenceIsReused()
            throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection s=f.select();
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(s,correctGrant()) && f.bind(s)!=null,
                    "authorized source exists before identity drift");
            NativeCurrentSourceIdentityWitness.SelectedSourceProof fresh=
                    f.publisher.verifiedSelectedSource(f.player,f.engine,
                            f.queue,f.queue,f.source);
            check(fresh!=null && s==f.store.selectVerified(
                    f.publisher,fresh,f.session,SESSION,f.queue,f.track,
                    f.album,f.source,TRACK,ALBUM,EDITION,180000L),
                    "fresh equivalent native proof does not reset asset");
            NativeAuthorizedLocalAssetStore.Selection changed=f.store.selectVerified(
                    f.publisher,fresh,f.session,SESSION,f.queue,f.track,
                    f.album,f.source,TRACK,ALBUM,"different-edition",180000L);
            check(changed!=null && changed!=s && f.bind(s)==null
                    && f.files()==0,
                    "edition change always invalidates old asset despite same source ref");
            check(f.bind(changed)==null,
                    "different semantic edition requires separately approved grant");
        }
    }


    private static void invalidCandidateDoesNotDestroyCurrentAuthorizedAsset()
            throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection s=f.select();
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(s,correctGrant()) && f.bind(s)!=null,
                    "validated current audio file starts available");
            NativeProxyDataSourceFactory.Binding saved=f.bind(s);
            check(f.store.selectVerified(f.publisher,null,f.session,SESSION,
                    f.queue,f.track,f.album,f.source,TRACK,ALBUM,EDITION,
                    180000L)==null,
                    "incomplete observer never obtains a new selection");
            check(f.store.selectVerified(f.publisher,f.proof,f.session,SESSION,
                    f.queue,f.track,f.album,new Object(),TRACK,ALBUM,EDITION,
                    180000L)==null,
                    "unselected prefetch source reference cannot borrow approved file");
            check(f.store.selectVerified(f.publisher,f.proof,f.session,SESSION,
                    f.queue,f.track,f.album,f.source,"",ALBUM,EDITION,
                    180000L)==null,
                    "invalid semantic ID cannot replace selection");
            check(saved.isCurrent() && f.bind(s)!=null && f.files()==1,
                    "failed observer/pre-fetch calls do not interrupt selected audio");
            // A REAL native queue transition revokes the existing selected
            // source independently of any CELIKOM store update.
            f.publisher.begin(f.player,new Object(),f.engine);
            check(!saved.isCurrent(),
                    "publisher Next revokes old source even before store call");
            check(f.store.selectVerified(f.publisher,null,f.session,SESSION,
                    f.queue,f.track,f.album,f.source,TRACK,ALBUM,EDITION,
                    180000L)==null && f.bind(s)==null && f.files()==0,
                    "stale proof cleanup removes asset after genuine Next");
        }
    }


    private static void expiredSameSelectionCanRefreshSignedAssetWithoutResurrectingOld()
            throws Exception {
        try(Fixture f=new Fixture()){
            NativeAuthorizedLocalAssetStore.Selection first=f.select();
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(first,correctGrant()),
                    "initial selected signed asset is available before expiration");
            NativeProxyDataSourceFactory.Binding old=f.bind(first);
            check(old!=null && old.isCurrent(),
                    "initial signed data source is live before expiry");
            f.now.set(EXPIRY);
            check(!old.isCurrent() && f.bind(first)==null,
                    "expired grant revokes old decoder binding");
            // Re-observation from the very SAME original queue and Track
            // must allow a genuinely new signed grant rather than returning
            // an expired Selection forever.
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof=
                    f.publisher.verifiedSelectedSource(f.player,f.engine,
                            f.queue,f.queue,f.source);
            NativeAuthorizedLocalAssetStore.Selection renewed=
                    f.store.selectVerified(f.publisher,proof,f.session,SESSION,
                            f.queue,f.track,f.album,f.source,TRACK,ALBUM,EDITION,
                            180000L);
            check(renewed!=null && renewed!=first
                    && renewed.generation>first.generation
                    && f.bind(first)==null && f.files()==0,
                    "expired current asset advances generation for same exact selected source");
            long renewedExpiry=EXPIRY+120_000L;
            NativeGrantContract.Grant refreshed=grant(
                    TRACK,ALBUM,EDITION,SESSION,renewedExpiry,true);
            f.pending=reply(MEDIA,MEDIA.length,"audio/mpeg",etag(MEDIA,3));
            check(f.store.materialize(renewed,refreshed)
                    && f.requests==2 && f.files()==1,
                    "same native selection can publish independently authorized renewed file");
            NativeProxyDataSourceFactory.Binding current=f.bind(renewed);
            check(current!=null && current.isCurrent()
                    && f.bind(first)==null && !old.isCurrent(),
                    "refreshed new asset cannot resurrect previous signed decoder binding");
            int[] originals={0};
            Source decoder=factory(f,renewed,originals).create();
            byte[] afterRenew=new byte[4];
            check(decoder.open(new Spec(2,4))==4
                    && decoder.read(afterRenew,0,4)==4
                    && Arrays.equals(afterRenew,Arrays.copyOfRange(MEDIA,2,6))
                    && originals[0]==0,
                    "renewed native selection reads exact verified local bytes");
            decoder.close();
        }
    }


    private static void orphanAudioCleanupIsProcessExclusive() throws Exception {
        File cache=Files.createTempDirectory("celikom-cache-crash-fixture").toFile();
        File reserved=new File(cache,"authorized-source");
        check(reserved.mkdir(),"can create dedicated startup fixture directory");
        File stalePart=new File(reserved,"source-orphan.part");
        File staleComplete=new File(reserved,"source-orphan.part.ready");
        File neighboring=new File(reserved,"unrelated-user-file.txt");
        Files.write(stalePart.toPath(),MEDIA);
        Files.write(staleComplete.toPath(),MEDIA);
        Files.write(neighboring.toPath(),"keep".getBytes(StandardCharsets.US_ASCII));
        NativeAuthorizedLocalAssetStore first=null;
        NativeAuthorizedLocalAssetStore second=null;
        String approvedTag=etag(MEDIA,3);
        try {
            first=new NativeAuthorizedLocalAssetStore(cache,ORIGIN,()->NOW,
                    g->reply(MEDIA,MEDIA.length,"audio/mpeg",approvedTag));
            check(!stalePart.exists() && !staleComplete.exists()
                    && neighboring.isFile(),
                    "startup purges only previous crashed signed source files");
            // Another Android process serving the same app-private path
            // must NOT run its constructor cleanup over a live source.
            boolean overlapDenied=false;
            try(NativeAuthorizedLocalAssetStore impossible=
                    new NativeAuthorizedLocalAssetStore(cache,ORIGIN,()->NOW,
                        g->reply(MEDIA,MEDIA.length,"audio/mpeg",approvedTag))) {
                // Unexpected: would delete a live file from first store.
            } catch(IOException expected) {
                overlapDenied=true;
            }
            check(overlapDenied,
                    "live cache owner holds exclusive cross-process file lease");
            first.close();
            first=null;
            Files.write(stalePart.toPath(),MEDIA);
            second=new NativeAuthorizedLocalAssetStore(cache,ORIGIN,()->NOW,
                    g->reply(MEDIA,MEDIA.length,"audio/mpeg",approvedTag));
            check(!stalePart.exists() && neighboring.isFile(),
                    "new process may clean crash files after prior owner closed");
        } finally {
            if(first!=null)first.close();
            if(second!=null)second.close();
            File[] left=reserved.listFiles();
            if(left!=null)for(File item:left)Files.deleteIfExists(item.toPath());
            Files.deleteIfExists(reserved.toPath());
            Files.deleteIfExists(cache.toPath());
        }
    }

    public static void main(String[] args)throws Exception {
        orphanAudioCleanupIsProcessExclusive();
        expiredSameSelectionCanRefreshSignedAssetWithoutResurrectingOld();
        invalidCandidateDoesNotDestroyCurrentAuthorizedAsset();
        changedIdentityRevokesEvenIfSourceReferenceIsReused();
        exactAssetFactoryLifecycle();
        productionFactoryGateUsesOnlySelectedOriginal();
        invalidResponseAndRetry();
        selectionChangesDuringDownload();
        actualNextWithoutNewDownloadRevokesExistingAsset();
        invalidOriginalSelectionRejectedBeforeAnyDownload();
        System.out.println("AUTHORIZED_LOCAL_ASSET_EXACT_BINDING_AND_FACTORY_PASS");
    }
}
