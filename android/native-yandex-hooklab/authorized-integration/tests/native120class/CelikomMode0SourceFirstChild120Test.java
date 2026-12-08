import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.Native120OwnerApprovedFileStore;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/** Exact ChromaSync MODE-0 child -> class-backed fB0 -> local bytes, OWN fixtures. */
public final class CelikomMode0SourceFirstChild120Test {
    private static int checked;
    private static void yes(boolean condition,String message) {
        checked++;
        if(!condition)throw new AssertionError(message+" (#"+checked+")");
    }
    private static final class Fixture {
        int originalCreates;
        final Of6 item=new Of6();
        final CC2.a originalFactory=(CC2.a)Proxy.newProxyInstance(
                CC2.a.class.getClassLoader(),new Class<?>[]{CC2.a.class},
                (p,m,args)->{
                    if(m.getDeclaringClass()==Object.class)
                        return m.getName().equals("hashCode")
                                ?System.identityHashCode(p)
                                :m.getName().equals("equals")?p==args[0]:"original";
                    originalCreates++;
                    final byte[] originalBytes="publisher-music"
                            .getBytes(StandardCharsets.UTF_8);
                    return (CC2)Proxy.newProxyInstance(
                            CC2.class.getClassLoader(),new Class<?>[]{CC2.class},
                            new java.lang.reflect.InvocationHandler() {
                                int pos;
                                boolean closed;
                                public Object invoke(Object ds,Method action,Object[] a)
                                        throws Exception {
                                    if(action.getDeclaringClass()==Object.class)
                                        return action.getName().equals("hashCode")
                                                ?System.identityHashCode(ds)
                                                :action.getName().equals("equals")
                                                    ?ds==a[0]:"original-source";
                                    switch(action.getName()) {
                                        case "if":
                                            UC2 request=(UC2)a[0];
                                            if(request.position<0
                                                    || request.position>originalBytes.length)
                                                throw new java.io.IOException(
                                                        "invalid_original_range");
                                            pos=(int)request.position;
                                            closed=false;
                                            return (long)(originalBytes.length-pos);
                                        case "read":
                                            if(closed)return -1;
                                            int n=Math.min((Integer)a[2],
                                                    originalBytes.length-pos);
                                            if(n<=0)return -1;
                                            System.arraycopy(originalBytes,pos,
                                                    (byte[])a[0],(Integer)a[1],n);
                                            pos+=n;
                                            return n;
                                        case "else":return null;
                                        case "new":
                                            return android.net.Uri.parse(
                                                    "content://publisher/original");
                                        case "for":return java.util.Collections.emptyMap();
                                        case "close":closed=true;return null;
                                        default:throw new AssertionError(
                                                "unexpected original method "+action);
                                    }
                                }
                            });
                });
        final Ir8 child=new Ir8(item,originalFactory,new lC2(),new PF3(),
                new NP5(),12,new Sr4());
        final Object track=new Object(),album=new Object(),edition=new Object(),
                queue=new Object(),period=new Object();
        final File file;
        final Native120SourceFirstAdapter.Selected expected;
        final Native120SourceFirstAdapter.Selected[] current=new Native120SourceFirstAdapter.Selected[1];
        final Native120SourceFirstAdapter.SignedAsset[] approved=new Native120SourceFirstAdapter.SignedAsset[1];
        int ownerAssetQueries;
        final Native120SourceFirstAdapter.LiveSelection live=
                new Native120SourceFirstAdapter.LiveSelection(){
                    public Native120SourceFirstAdapter.Selected current(){return current[0];}
                    public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected ignored){
                        ownerAssetQueries++;
                        return approved[0];
                    }
                };
        Fixture() throws Exception {
            file=File.createTempFile("celikom-chroma120-mode0-",".bin");
            file.deleteOnExit();
            Files.write(file.toPath(),"ABCDEFGHIJ".getBytes(StandardCharsets.UTF_8));
            expected=new Native120SourceFirstAdapter.Selected(
                track,album,edition,queue,period,child,originalFactory,71,
                "501","601","701");
            current[0]=expected;
            NativeProxyDataSourceFactory.Binding binding=
                new NativeProxyDataSourceFactory.Binding(file,71,"501","601","701",
                        ()->expected.same(current[0]));
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(
                    Files.readAllBytes(file.toPath()));
            StringBuilder sha=new StringBuilder(64);
            for(byte b:digest)sha.append(String.format("%02x",b&0xff));
            approved[0]=new Native120SourceFirstAdapter.SignedAsset(
                binding,10,sha.toString(),"audio/mpeg",System.currentTimeMillis()+100000L);
        }
        Object choose(){
            return CelikomMode0SourceFirstChild120.chooseAtOriginalChild(
                Ir8.class.getClassLoader(),child,item,expected,live,
                (originalSpec,selected,asset)->{
                    UC2 spec=(UC2)originalSpec;
                    return new NativeProxyDataSourceFactory.Range(spec.position,spec.length);
                },file->android.net.Uri.parse(file.toURI().toString()));
        }
        Native120SourceFirstAdapter.Selected wrongAlbum(){
            return new Native120SourceFirstAdapter.Selected(
                track,new Object(),edition,queue,period,child,originalFactory,71,
                "501","601","701");
        }
    }

    private static void fallbackOriginalOnFirstOpen(Fixture f,String reason)
            throws Throwable {
        Object candidate=f.choose();
        yes(candidate instanceof Ir8 && candidate!=f.child,
                reason+" staged selected identity is not asset approval");
        Method make=CC2.a.class.getMethod("for");
        Object source=make.invoke(((Ir8)candidate).factory);
        yes(f.originalCreates==0 && f.ownerAssetQueries==0,
                reason+" owner grant is not queried at child construction");
        Method open=CC2.class.getMethod("if",UC2.class);
        long length=(Long)open.invoke(source,new UC2(0,-1));
        byte[] raw=new byte[32];
        int n=(Integer)CC2.class.getMethod("read",
                        byte[].class,int.class,int.class)
                .invoke(source,raw,0,raw.length);
        yes(length==15 && n==15
                && "publisher-music".equals(
                        new String(raw,0,n,StandardCharsets.UTF_8)),
                reason+" invalid signed asset keeps whole publisher recording");
        yes(f.originalCreates==1 && f.ownerAssetQueries==1,
                reason+" publisher Factory and asset query each run once");
        CC2.class.getMethod("close").invoke(source);
    }

    private static Object deferredChild(
            Fixture f,Object exactOriginalSource,boolean[] setterStillCurrent,
            java.util.function.Supplier<CelikomOriginalFB0Factory120.SourceBoundSelected>
                    firstOpenSource) {
        return CelikomMode0SourceFirstChild120
                .chooseDeferredIdentityAtOriginalChild(
                    Ir8.class.getClassLoader(),f.child,f.item,f.track,
                    exactOriginalSource,71L,firstOpenSource,
                    () -> setterStillCurrent[0],f.live,
                    (originalSpec,selected,asset)->{
                        UC2 spec=(UC2)originalSpec;
                        return new NativeProxyDataSourceFactory.Range(
                                spec.position,spec.length);
                    },file->android.net.Uri.parse(file.toURI().toString()));
    }

    private static void verifiedIssuerReceivesExactReturnedChildFactoryAtOpen()
            throws Throwable {
        // The signed publisher selection must certify THIS returned Ir8 and
        // installed CC2$a. The old donor references must never be accepted.
        Method make=CC2.a.class.getMethod("for");
        Method open=CC2.class.getMethod("if",UC2.class);
        Method read=CC2.class.getMethod("read",byte[].class,int.class,int.class);
        Method close=CC2.class.getMethod("close");
        Fixture f=new Fixture();
        final Object sourceIdentity=new Object();
        final Object[] issuerChild={null},issuerFactory={null};
        final boolean[] exactSetter={true};
        f.current[0]=null;
        f.approved[0]=null;
        Object rebuilt=CelikomMode0SourceFirstChild120
                .chooseDeferredVerifiedIssuerAtOriginalChild(
                    Ir8.class.getClassLoader(),f.child,f.item,f.track,
                    sourceIdentity,71L,(child,factory)->{
                        issuerChild[0]=child;issuerFactory[0]=factory;
                        Native120SourceFirstAdapter.Selected selected=f.current[0];
                        return selected==null?null:
                            new CelikomOriginalFB0Factory120.SourceBoundSelected(
                                sourceIdentity,selected);
                    },()->exactSetter[0],f.live,
                    (originalSpec,chosen,asset)->{
                        UC2 spec=(UC2)originalSpec;
                        return new NativeProxyDataSourceFactory.Range(
                            spec.position,spec.length);
                    },file->android.net.Uri.parse(file.toURI().toString()));
        yes(rebuilt instanceof Ir8 && rebuilt!=f.child
                && issuerChild[0]==null && issuerFactory[0]==null,
                "no early issuer resolution at original child return");
        Object installedFactory=((Ir8)rebuilt).factory;
        Object data=make.invoke(installedFactory);
        yes(f.originalCreates==0,
                "one deferred real factory installed without opening original");
        Native120SourceFirstAdapter.Selected selected=
            new Native120SourceFirstAdapter.Selected(f.track,f.album,f.edition,
                f.queue,f.period,rebuilt,installedFactory,71,"501","601","701");
        f.current[0]=selected;
        Native120SourceFirstAdapter.SignedAsset signed=f.expected==null?null:
            new Native120SourceFirstAdapter.SignedAsset(
                new NativeProxyDataSourceFactory.Binding(
                    f.file,71,"501","601","701",
                    ()->f.current[0]==selected && exactSetter[0]),
                10,f.expected==null?"":f.approved[0]==null
                    ?sha256(f.file):f.approved[0].sha256,
                "audio/mpeg",System.currentTimeMillis()+100000L);
        f.approved[0]=signed;
        long len=(Long)open.invoke(data,new UC2(0,-1));
        byte[] bytes=new byte[20];
        int n=(Integer)read.invoke(data,bytes,0,bytes.length);
        yes(issuerChild[0]==rebuilt && issuerFactory[0]==installedFactory,
                "issuer resolver gets the exact returned Child and installed Factory");
        yes(len==10 && n==10
                && "ABCDEFGHIJ".equals(new String(bytes,0,n,StandardCharsets.UTF_8))
                && f.originalCreates==0,
                "first open admits only exactly certified original child and factory");
        close.invoke(data);
        Fixture none=new Fixture();
        Object missing=CelikomMode0SourceFirstChild120
            .chooseDeferredVerifiedIssuerAtOriginalChild(
                Ir8.class.getClassLoader(),none.child,none.item,none.track,
                new Object(),71L,(child,factory)->null,()->true,none.live,
                (originalSpec,chosen,asset)->{
                    UC2 spec=(UC2)originalSpec;
                    return new NativeProxyDataSourceFactory.Range(
                        spec.position,spec.length);
                },file->android.net.Uri.parse(file.toURI().toString()));
        Object fallback=make.invoke(((Ir8)missing).factory);
        long oldLen=(Long)open.invoke(fallback,new UC2(0,-1));
        int oldRead=(Integer)read.invoke(fallback,bytes,0,bytes.length);
        yes(oldLen==15 && oldRead==15 && none.originalCreates==1,
                "missing independent issuer returns untouched publisher bytes");
        close.invoke(fallback);

        Fixture wrong=new Fixture();
        Object originalTrackSource=new Object();
        Object[] returned={null,null};
        Object candidate=CelikomMode0SourceFirstChild120
            .chooseDeferredVerifiedIssuerAtOriginalChild(
                Ir8.class.getClassLoader(),wrong.child,wrong.item,wrong.track,
                originalTrackSource,71L,(child,factory)->{
                    returned[0]=child;returned[1]=factory;
                    // Deliberately substitute the ORIGINAL donor references,
                    // while the string IDs and issuer live selection agree.
                    return new CelikomOriginalFB0Factory120.SourceBoundSelected(
                        originalTrackSource,wrong.expected);
                },()->true,wrong.live,
                (originalSpec,chosen,asset)->{
                    UC2 spec=(UC2)originalSpec;
                    return new NativeProxyDataSourceFactory.Range(
                        spec.position,spec.length);
                },file->android.net.Uri.parse(file.toURI().toString()));
        Object rejected=make.invoke(((Ir8)candidate).factory);
        long oldLength=(Long)open.invoke(rejected,new UC2(0,-1));
        int size=(Integer)read.invoke(rejected,bytes,0,bytes.length);
        yes(returned[0]==candidate && returned[1]==((Ir8)candidate).factory
                && oldLength==15 && size==15 && wrong.originalCreates==1,
                "same string IDs but donor Child/Factory cannot take ALT");
        close.invoke(rejected);
    }

    private static String sha256(File f) throws Exception {
        byte[] digest=MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(f.toPath()));
        StringBuilder s=new StringBuilder(64);
        for(byte b:digest)s.append(String.format("%02x",b&255));
        return s.toString();
    }

    private static void deferredIssuerAndQueueIdentityAtFirstOpen()
            throws Throwable {
        Method make=CC2.a.class.getMethod("for");
        Method open=CC2.class.getMethod("if",UC2.class);
        Method read=CC2.class.getMethod(
                "read",byte[].class,int.class,int.class);
        Method close=CC2.class.getMethod("close");

        Fixture arriving=new Fixture();
        Object originalSource=new Object();
        Native120SourceFirstAdapter.Selected[] selectedAtOpen={null};
        boolean[] currentSetter={true};
        Native120SourceFirstAdapter.SignedAsset verified=arriving.approved[0];
        arriving.approved[0]=null;
        arriving.current[0]=null;
        Object staged=deferredChild(arriving,originalSource,currentSetter,()->
                selectedAtOpen[0]==null?null:
                        new CelikomOriginalFB0Factory120.SourceBoundSelected(
                                originalSource,selectedAtOpen[0]));
        yes(staged instanceof Ir8 && staged!=arriving.child
                && arriving.originalCreates==0,
                "exact original Ir8 may stage before issuer album/edition/queue");
        Object source=make.invoke(((Ir8)staged).factory);
        yes(arriving.ownerAssetQueries==0
                && arriving.originalCreates==0,
                "staging never probes signed grant or opens another player");
        selectedAtOpen[0]=new Native120SourceFirstAdapter.Selected(
                arriving.track,arriving.album,arriving.edition,
                arriving.queue,arriving.period,staged,((Ir8)staged).factory,71,
                "501","601","701");
        arriving.current[0]=selectedAtOpen[0];
        arriving.approved[0]=new Native120SourceFirstAdapter.SignedAsset(
                new NativeProxyDataSourceFactory.Binding(
                    arriving.file,71,"501","601","701",
                    ()->selectedAtOpen[0]==arriving.current[0]),
                verified.bytes,verified.sha256,verified.mime,verified.expiresAtMs);
        long bytes=(Long)open.invoke(source,new UC2(0,-1));
        byte[] raw=new byte[32];
        int n=(Integer)read.invoke(source,raw,0,raw.length);
        yes(bytes==10 && n==10
                && "ABCDEFGHIJ".equals(new String(raw,0,n,StandardCharsets.UTF_8))
                && arriving.originalCreates==0,
                "late issuer+queue proof selects signed ALT at first actual open");
        currentSetter[0]=false;
        boolean revoked=false;
        try {
            read.invoke(source,new byte[2],0,2);
        } catch(java.lang.reflect.InvocationTargetException denied) {
            revoked=denied.getCause() instanceof java.io.IOException;
        }
        yes(revoked && arriving.originalCreates==0,
                "revoked original setter invalidates committed ALT reads");
        close.invoke(source);

        Fixture wrongSource=new Fixture();
        Object trackSource=new Object(),siblingSource=new Object();
        Object wrongChild=deferredChild(wrongSource,trackSource,
                new boolean[]{true},()->
                    new CelikomOriginalFB0Factory120.SourceBoundSelected(
                        siblingSource,wrongSource.expected));
        Object siblingData=make.invoke(((Ir8)wrongChild).factory);
        long orig=(Long)open.invoke(siblingData,new UC2(0,-1));
        int count=(Integer)read.invoke(siblingData,raw,0,raw.length);
        yes(orig==15 && count==15
                && "publisher-music".equals(
                        new String(raw,0,count,StandardCharsets.UTF_8))
                && wrongSource.originalCreates==1,
                "sibling prefetch Source cannot claim current owner's ALT");
        close.invoke(siblingData);

        Fixture beforeProof=new Fixture();
        Object sourceRef=new Object();
        CelikomOriginalFB0Factory120.SourceBoundSelected[] later={null};
        Object prepared=deferredChild(beforeProof,sourceRef,
                new boolean[]{true},()->later[0]);
        Object publisher=make.invoke(((Ir8)prepared).factory);
        open.invoke(publisher,new UC2(0,-1));
        count=(Integer)read.invoke(publisher,raw,0,raw.length);
        later[0]=new CelikomOriginalFB0Factory120.SourceBoundSelected(
                sourceRef,new Native120SourceFirstAdapter.Selected(
                    beforeProof.track,beforeProof.album,beforeProof.edition,
                    beforeProof.queue,beforeProof.period,prepared,
                    ((Ir8)prepared).factory,71,"501","601","701"));
        // The entire current Selected and its signed asset can appear after
        // first open. Original must stay pinned across the next open.
        beforeProof.current[0]=later[0].selected;
        Native120SourceFirstAdapter.SignedAsset latest=beforeProof.approved[0];
        beforeProof.approved[0]=new Native120SourceFirstAdapter.SignedAsset(
                new NativeProxyDataSourceFactory.Binding(
                    beforeProof.file,71,"501","601","701",
                    ()->beforeProof.current[0]==later[0].selected),
                latest.bytes,latest.sha256,latest.mime,latest.expiresAtMs);
        open.invoke(publisher,new UC2(0,-1));
        int repeat=(Integer)read.invoke(publisher,raw,0,raw.length);
        yes(count==15 && repeat==15
                && beforeProof.originalCreates==1,
                "issuer proof appearing AFTER first open cannot upgrade ORIGINAL");
        close.invoke(publisher);

        Fixture changedSetter=new Fixture();
        boolean[] epoch={true};
        Object currentSource=new Object();
        Object preparedBeforeNext=deferredChild(
                changedSetter,currentSource,epoch,()->
                    new CelikomOriginalFB0Factory120.SourceBoundSelected(
                            currentSource,changedSetter.expected));
        epoch[0]=false;
        Object stopped=make.invoke(((Ir8)preparedBeforeNext).factory);
        open.invoke(stopped,new UC2(0,-1));
        count=(Integer)read.invoke(stopped,raw,0,raw.length);
        yes(count==15 && changedSetter.originalCreates==1,
                "Next before first open keeps entire ORIGINAL despite stale issuer proof");
        close.invoke(stopped);

        Fixture obsoleteDonor=new Fixture();
        Object donorSource=new Object();
        Object replaced=deferredChild(obsoleteDonor,donorSource,
                new boolean[]{true},()->
                    new CelikomOriginalFB0Factory120.SourceBoundSelected(
                            donorSource,obsoleteDonor.expected));
        Object mismatchedChild=make.invoke(((Ir8)replaced).factory);
        open.invoke(mismatchedChild,new UC2(0,-1));
        count=(Integer)read.invoke(mismatchedChild,raw,0,raw.length);
        yes(count==15 && obsoleteDonor.originalCreates==1,
                "returned Ir8 is NOT donor: stale original Child source proof cannot grant ALT");
        close.invoke(mismatchedChild);

        Fixture obsoleteFactory=new Fixture();
        Object factorySource=new Object();
        final Native120SourceFirstAdapter.Selected[] staleFactory={null};
        Object newChild=deferredChild(obsoleteFactory,factorySource,
                new boolean[]{true},()->
                    new CelikomOriginalFB0Factory120.SourceBoundSelected(
                            factorySource,staleFactory[0]));
        staleFactory[0]=new Native120SourceFirstAdapter.Selected(
                obsoleteFactory.track,obsoleteFactory.album,
                obsoleteFactory.edition,obsoleteFactory.queue,obsoleteFactory.period,
                newChild,obsoleteFactory.originalFactory,71,"501","601","701");
        obsoleteFactory.current[0]=staleFactory[0];
        Object factoryMiss=make.invoke(((Ir8)newChild).factory);
        open.invoke(factoryMiss,new UC2(0,-1));
        count=(Integer)read.invoke(factoryMiss,raw,0,raw.length);
        yes(count==15 && obsoleteFactory.originalCreates==1,
                "original donor Factory is NOT returned Factory; stale factory cannot grant ALT");
        close.invoke(factoryMiss);

        Fixture noOriginalSetter=new Fixture();
        yes(deferredChild(noOriginalSetter,new Object(),
                new boolean[]{false},()->null)==noOriginalSetter.child,
                "unconfirmed original source setter never stages a replacement Child");

        Fixture missingMetadata=new Fixture();
        Object liveOriginalSource=new Object();
        final Native120SourceFirstAdapter.Selected[] otherTrack={null};
        Object guarded=deferredChild(missingMetadata,liveOriginalSource,
                new boolean[]{true},()->
                    new CelikomOriginalFB0Factory120.SourceBoundSelected(
                            liveOriginalSource,otherTrack[0]));
        otherTrack[0]=new Native120SourceFirstAdapter.Selected(
                new Object(),missingMetadata.album,missingMetadata.edition,
                missingMetadata.queue,missingMetadata.period,guarded,
                ((Ir8)guarded).factory,71,"501","601","701");
        missingMetadata.current[0]=otherTrack[0];
        Object isolated=make.invoke(((Ir8)guarded).factory);
        open.invoke(isolated,new UC2(0,-1));
        count=(Integer)read.invoke(isolated,raw,0,raw.length);
        yes(count==15 && missingMetadata.originalCreates==1,
                "original Track Java identity conflict cannot route bytes to ALT");
        close.invoke(isolated);

        Fixture throwingProof=new Fixture();
        Object original=new Object();
        Object thrown=deferredChild(throwingProof,original,
                new boolean[]{true},()->{
                    throw new IllegalStateException("missing issuer scope");
                });
        Object untouched=make.invoke(((Ir8)thrown).factory);
        open.invoke(untouched,new UC2(0,-1));
        count=(Integer)read.invoke(untouched,raw,0,raw.length);
        yes(count==15 && throwingProof.originalCreates==1,
                "throwing issuer resolver fails closed to whole ORIGINAL");
        close.invoke(untouched);
    }

    private static void deferredResultPinsExactFactoryAndDownloadWindow()
            throws Throwable {
        Fixture f=new Fixture();
        Object sourceIdentity=new Object();
        boolean[] sourceCurrent={true};
        CelikomMode0SourceFirstChild120.DeferredResult deferred=
                CelikomMode0SourceFirstChild120.prepareDeferredVerifiedIssuerAtOriginalChild(
                    Ir8.class.getClassLoader(),f.child,f.item,f.track,sourceIdentity,71L,
                    (child,factory)->new Native120SourceFirstAdapter.Selected(
                        f.track,f.album,f.edition,f.queue,f.period,child,factory,71,
                        "501","601","701"),
                    selected->{
                        f.current[0]=selected;
                        return new Native120SourceFirstAdapter.SignedAsset(
                            new NativeProxyDataSourceFactory.Binding(
                                f.file,71,"501","601","701",
                                ()->selected.same(f.current[0])),
                            10,f.approved[0].sha256,"audio/mpeg",
                            System.currentTimeMillis()+100000L);
                    },
                    ()->sourceCurrent[0],
                    (spec,selected,asset)->{
                        UC2 request=(UC2)spec;
                        return new NativeProxyDataSourceFactory.Range(
                            request.position,request.length);
                    },file->android.net.Uri.parse(file.toURI().toString()));
        yes(deferred!=null && deferred.child() instanceof Ir8
                && deferred.child()!=f.child
                && deferred.factory()!=f.originalFactory,
                "live bridge installs a new class-backed Factory on the exact Child");
        Native120SourceFirstAdapter.Selected selected=deferred.prepareSelection();
        yes(selected!=null && selected.child==deferred.child()
                && selected.factory==deferred.factory(),
                "pre-open queue selection is bound to the returned Child and Factory");
        yes(deferred.current()==selected,
                "runtime LiveSelection preserves one exact Selected identity");
        Native120SourceFirstAdapter.LiveSelection downloadLive=
                deferred.downloadLiveSelection();
        yes(downloadLive.current()==selected,
                "file download is allowed before first-open");
        CelikomOriginalFB0Factory120.SourceBoundSelected bound=
                deferred.resolve(deferred.child(),deferred.factory());
        yes(bound!=null && bound.exactOriginalSource==sourceIdentity
                && bound.selected==selected && deferred.firstOpenAttempted(),
                "first-open issuer bridge binds the exact source and selection");
        yes(downloadLive.current()==null,
                "download is cancelled when first-open beats an incomplete file");
        ((Native120OwnerApprovedFileStore.DownloadReadyListener)downloadLive)
                .onDownloadReady();
        yes(downloadLive.current()==selected && deferred.current()==selected,
                "a fully published file remains live after first-open");
        yes(deferred.verifiedSignedAsset(selected)!=null,
                "runtime factory sees the verified asset only for the cached selection");
        sourceCurrent[0]=false;
        yes(deferred.current()==null && downloadLive.current()==null
                && deferred.verifiedSignedAsset(selected)==null,
                "source change revokes runtime and file-download bindings");
    }


    public static void main(String[] args) throws Throwable {
        Fixture f=new Fixture();
        Object chosen=f.choose();
        yes(chosen instanceof Ir8 && chosen!=f.child,
                "verified exact selected Ir8 child constructed");
        Ir8 child=(Ir8)chosen;
        yes(child.originalItem==f.item && child.factory!=f.originalFactory,
                "only original Factory replaced; same Of6");
        yes(child.chain==f.child.chain && child.platform==f.child.platform
                && child.report==f.child.report && child.audio==f.child.audio
                && child.flags==f.child.flags,
                "five non-factory host dependencies and flags unchanged");
        yes(f.child.factory==f.originalFactory,"original child untouched");
        Method make=CC2.a.class.getMethod("for");
        Object source=make.invoke(child.factory);
        yes(f.originalCreates==0,"no publisher fallback before first local open");
        Method open=CC2.class.getMethod("if",UC2.class);
        long amount=(Long)open.invoke(source,new UC2(1,3));
        yes(amount==3L,"exact DataSpec bound range length");
        byte[] buffer=new byte[16];
        int n=(Integer)CC2.class.getMethod("read",byte[].class,int.class,int.class)
            .invoke(source,buffer,0,buffer.length);
        yes(n==3 && "BCD".equals(new String(buffer,0,n,StandardCharsets.UTF_8)),
                "Chroma mode0 child -> deferred signed fB0 -> selected file bytes");
        yes(f.originalCreates==0,"single native decoder source, no original stream mixing");
        CC2.class.getMethod("close").invoke(source);

        // Child/Factory can be staged BEFORE the owner file arrives.
        // Admission remains pinned to the FIRST real open, never child birth.
        Fixture late=new Fixture();
        Native120SourceFirstAdapter.SignedAsset arriving=late.approved[0];
        late.approved[0]=null;
        Object staged=late.choose();
        yes(staged instanceof Ir8 && staged!=late.child,
                "same selected source stages deferred Factory before asset exists");
        Object lateSource=make.invoke(((Ir8)staged).factory);
        yes(late.originalCreates==0,
                "no original Factory is opened during pending owner materialization");
        late.approved[0]=arriving;
        long lateLength=(Long)open.invoke(lateSource,new UC2(0,-1));
        byte[] lateBuffer=new byte[20];
        int lateRead=(Integer)CC2.class.getMethod(
                "read",byte[].class,int.class,int.class)
                .invoke(lateSource,lateBuffer,0,lateBuffer.length);
        yes(lateLength==10 && lateRead==10
                        && "ABCDEFGHIJ".equals(new String(
                                lateBuffer,0,lateRead,StandardCharsets.UTF_8)),
                "asset arriving before first open selects exact approved ALT");
        yes(late.originalCreates==0,
                "late signed admission never constructs publisher source");
        CC2.class.getMethod("close").invoke(lateSource);

        Fixture missing=new Fixture();
        Native120SourceFirstAdapter.SignedAsset afterOpen=missing.approved[0];
        missing.approved[0]=null;
        Object unapprovedChild=missing.choose();
        yes(unapprovedChild instanceof Ir8 && unapprovedChild!=missing.child,
                "source-only staged Child does not pretend to approve ALT");
        Object originalSource=make.invoke(((Ir8)unapprovedChild).factory);
        long originalLength=(Long)open.invoke(originalSource,new UC2(0,-1));
        byte[] publisherBuffer=new byte[32];
        int publisherRead=(Integer)CC2.class.getMethod(
                "read",byte[].class,int.class,int.class)
                .invoke(originalSource,publisherBuffer,0,publisherBuffer.length);
        yes(originalLength==15L && publisherRead==15
                && "publisher-music".equals(new String(
                        publisherBuffer,0,publisherRead,StandardCharsets.UTF_8)),
                "missing signed asset selects WHOLE original source at first open");
        yes(missing.originalCreates==1,
                "original Factory invoked exactly once after failed first-open grant");
        missing.approved[0]=afterOpen;
        open.invoke(originalSource,new UC2(0,-1));
        publisherRead=(Integer)CC2.class.getMethod(
                "read",byte[].class,int.class,int.class)
                .invoke(originalSource,publisherBuffer,0,publisherBuffer.length);
        yes(publisherRead==15
                && "publisher-music".equals(new String(
                        publisherBuffer,0,publisherRead,StandardCharsets.UTF_8))
                && missing.originalCreates==1,
                "file granted AFTER first open cannot upgrade pinned ORIGINAL");
        CC2.class.getMethod("close").invoke(originalSource);
        Fixture stale=new Fixture();
        stale.current[0]=stale.wrongAlbum();
        yes(stale.choose()==stale.child,"same IDs wrong original Album cannot switch child");
        Fixture wrongHash=new Fixture();
        NativeProxyDataSourceFactory.Binding binding=wrongHash.approved[0].binding;
        wrongHash.approved[0]=new Native120SourceFirstAdapter.SignedAsset(
            binding,10,"0".repeat(64),"audio/mpeg",System.currentTimeMillis()+100000);
        fallbackOriginalOnFirstOpen(wrongHash,"invalid SHA");
        Fixture expired=new Fixture();
        expired.approved[0]=new Native120SourceFirstAdapter.SignedAsset(
            expired.approved[0].binding,10,expired.approved[0].sha256,
            "audio/mpeg",System.currentTimeMillis()-1000);
        fallbackOriginalOnFirstOpen(expired,"expired grant");
        Fixture vanished=new Fixture();
        yes(vanished.file.delete(),"fixture local file removed");
        fallbackOriginalOnFirstOpen(vanished,"missing local file");
        Fixture owner=new Fixture();
        yes(CelikomMode0SourceFirstChild120.chooseAtOriginalChild(
            Ir8.class.getClassLoader(),owner.child,new Of6(),owner.expected,
            owner.live,(a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
            file->android.net.Uri.parse(file.toURI().toString()))==owner.child,
            "wrong exact Of6 refuses mode0 transplant");
        yes(CelikomMode0SourceFirstChild120.chooseAtOriginalChild(
            Ir8.class.getClassLoader(),owner.child,owner.item,null,
            owner.live,(a,b,c)->new NativeProxyDataSourceFactory.Range(0,-1),
            file->android.net.Uri.parse(file.toURI().toString()))==owner.child,
            "no selected proof keeps unchanged host child");
        Fixture supersededAtOpen=new Fixture();
        Object earlier=supersededAtOpen.choose();
        yes(earlier instanceof Ir8 && earlier!=supersededAtOpen.child,
                "selected child can be staged before queue changes");
        supersededAtOpen.current[0]=supersededAtOpen.wrongAlbum();
        Object staleAtFirst=make.invoke(((Ir8)earlier).factory);
        open.invoke(staleAtFirst,new UC2(0,-1));
        byte[] staleBytes=new byte[24];
        int staleCount=(Integer)CC2.class.getMethod(
                "read",byte[].class,int.class,int.class)
                .invoke(staleAtFirst,staleBytes,0,staleBytes.length);
        yes(staleCount==15 && "publisher-music".equals(new String(
                staleBytes,0,staleCount,StandardCharsets.UTF_8))
                && supersededAtOpen.originalCreates==1,
                "queue change BEFORE first open pins original not stale ALT bytes");
        CC2.class.getMethod("close").invoke(staleAtFirst);

        Fixture noUc2Proof=new Fixture();
        yes(CelikomMode0SourceFirstChild120.chooseAtOriginalChild(
            Ir8.class.getClassLoader(),noUc2Proof.child,noUc2Proof.item,
            noUc2Proof.expected,noUc2Proof.live,null,null)==noUc2Proof.child,
            "no signed full UC2 field proof keeps original Ir8 unchanged");

        Fixture derivedUri=new Fixture();
        Object uriSelected=CelikomMode0SourceFirstChild120.chooseAtOriginalChild(
            Ir8.class.getClassLoader(),derivedUri.child,derivedUri.item,
            derivedUri.expected,derivedUri.live,
            (request,sel,asset)->{
                UC2 spec=(UC2)request;
                return new NativeProxyDataSourceFactory.Range(
                        spec.position,spec.length);
            },null);
        yes(uriSelected instanceof Ir8 && uriSelected!=derivedUri.child,
            "signed exact selection allows derived app-private file Uri");
        Object uriSource=make.invoke(((Ir8)uriSelected).factory);
        yes(Long.valueOf(10L).equals(open.invoke(uriSource,new UC2(0,-1))),
            "default local Uri does not change file length at first open");
        byte[] whole=new byte[20];
        int bytes=(Integer)CC2.class.getMethod("read",byte[].class,int.class,int.class)
                .invoke(uriSource,whole,0,whole.length);
        yes(bytes==10 && "ABCDEFGHIJ".equals(new String(
                whole,0,bytes,StandardCharsets.UTF_8))
                && derivedUri.originalCreates==0,
            "default local Uri sends only approved bytes via existing fB0");
        CC2.class.getMethod("close").invoke(uriSource);

        // Full producer -> authorized app-private materialization ->
        // actual Ir8 / CC2 deferred Factory -> fB0 decoder-facing bytes.
        // This is a SYNTHETIC issuer/owner fixture, not runtime Yandex admission.
        Fixture issued=new Fixture();
        byte[] approvedBytes="SIGNED-OWNER-LOCAL-MPEG".getBytes(
                StandardCharsets.UTF_8);
        StringBuilder signedHash=new StringBuilder(64);
        for(byte b:MessageDigest.getInstance("SHA-256").digest(approvedBytes))
            signedHash.append(String.format("%02x",b&255));
        final boolean[] transportClosed={false};
        Native120OwnerApprovedFileStore.Transport approvedTransport=grant->
                new Native120OwnerApprovedFileStore.Response() {
                    public java.io.InputStream body() {
                        return new java.io.ByteArrayInputStream(approvedBytes);
                    }
                    public long length() {return approvedBytes.length;}
                    public String mime() {return "audio/mpeg";}
                    public String etag() {return "\""+signedHash+"-3\"";}
                    public void close() {transportClosed[0]=true;}
                };
        java.lang.reflect.Constructor<Native120OwnerApprovedFileStore> storeCtor=
                Native120OwnerApprovedFileStore.class.getDeclaredConstructor(
                    File.class,String.class,java.util.function.LongSupplier.class,
                    Native120OwnerApprovedFileStore.Transport.class);
        storeCtor.setAccessible(true);
        File ownerCache=Files.createTempDirectory("celikom-chroma-120-file").toFile();
        // Source identity comes from the independently attested issuer
        // callback; owner file permission is supplied by its separate
        // app-private store, combined only at first-open admission.
        final Native120SourceFirstAdapter.LiveSelection issuerOnly=
                new Native120SourceFirstAdapter.LiveSelection() {
                    public Native120SourceFirstAdapter.Selected current() {
                        return issued.current[0];
                    }
                    public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                            Native120SourceFirstAdapter.Selected exact) {
                        return null;
                    }
                };
        long signedExpiry=(System.currentTimeMillis()/1000L+120)*1000L;
        String signedUrl="https://api.celikom.com/api/v1/audio/123?token="
                +"a".repeat(64)+"&expires="+(signedExpiry/1000L)+"&sid=11";
        NativeGrantContract.Grant approvedGrant=new NativeGrantContract.Grant(
                "501","601","701",180000L,3,true,true,signedUrl,
                signedExpiry,"audio/mpeg");
        try(Native120OwnerApprovedFileStore fileStore=storeCtor.newInstance(
                ownerCache,"https://api.celikom.com",
                (java.util.function.LongSupplier)System::currentTimeMillis,
                approvedTransport)) {
            Native120SourceFirstAdapter.LiveSelection signedLive=
                    fileStore.asDeferredSourceView(issuerOnly);
            Object beforeDownload=CelikomMode0SourceFirstChild120
                    .chooseAtOriginalChild(
                        Ir8.class.getClassLoader(),issued.child,issued.item,
                        issued.expected,signedLive,
                        (request,sel,asset)->{
                            UC2 part=(UC2)request;
                            return new NativeProxyDataSourceFactory.Range(
                                    part.position,part.length);
                        },file->android.net.Uri.parse(file.toURI().toString()));
            yes(beforeDownload instanceof Ir8 && beforeDownload!=issued.child
                    && issued.originalCreates==0,
                    "real owner-file producer may arrive after deferred child birth");
            Object pendingFirst=make.invoke(((Ir8)beforeDownload).factory);
            yes(issued.originalCreates==0,
                    "signed owner file not required until actual DataSource open");
            yes(fileStore.download(issued.expected,signedLive,approvedGrant,
                    180000L,"11") && transportClosed[0],
                    "exact issuer/owner triple downloads and seals app-private MPEG");
            Native120SourceFirstAdapter.SignedAsset signed=
                    fileStore.verifiedSignedAsset(issued.expected);
            yes(signed!=null && Native120SourceFirstAdapter
                    .approvedSignedAsset(signed,issued.expected),
                    "signed store provides exact selected source private-file binding");
            long signedLength=(Long)open.invoke(pendingFirst,new UC2(0,-1));
            byte[] arrived=new byte[64];
            int signedRead=(Integer)CC2.class.getMethod(
                    "read",byte[].class,int.class,int.class)
                    .invoke(pendingFirst,arrived,0,arrived.length);
            yes(signedLength==approvedBytes.length
                    && signedRead==approvedBytes.length
                    && java.util.Arrays.equals(approvedBytes,
                            java.util.Arrays.copyOf(arrived,signedRead))
                    && issued.originalCreates==0,
                    "download -> signed file -> existing fB0 -> exact local bytes");
            issued.current[0]=issued.wrongAlbum();
            boolean stopped=false;
            try {
                CC2.class.getMethod("read",byte[].class,int.class,int.class)
                        .invoke(pendingFirst,new byte[4],0,4);
            } catch(java.lang.reflect.InvocationTargetException failure) {
                stopped=failure.getCause() instanceof java.io.IOException;
            }
            yes(stopped && issued.originalCreates==0,
                    "Next revokes signed store source, never mixes publisher bytes");
            CC2.class.getMethod("close").invoke(pendingFirst);
        }
        File ownerRoot=new File(ownerCache,"native120-owner-approved");
        File[] stagedFiles=ownerRoot.listFiles();
        if(stagedFiles!=null)for(File temporary:stagedFiles)Files.deleteIfExists(temporary.toPath());
        Files.deleteIfExists(ownerRoot.toPath());
        Files.deleteIfExists(ownerCache.toPath());


        deferredResultPinsExactFactoryAndDownloadWindow();
        deferredIssuerAndQueueIdentityAtFirstOpen();
        verifiedIssuerReceivesExactReturnedChildFactoryAtOpen();
        System.out.println("NATIVE120_CHROMA_MODE0_FULL_SOURCE_FIRST_JVM="+checked);
    }
}
