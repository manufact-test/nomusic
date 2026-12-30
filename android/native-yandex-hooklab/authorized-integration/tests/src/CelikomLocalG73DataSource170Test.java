import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;
import pro.celikom.yandex.nativehooklab.NativeDeferredDataSourceFactory;

/** Synthetic JVM only. Tests actual Java subclass type, not a signed APK. */
public final class CelikomLocalG73DataSource170Test {
    private static int assertions;
    private static void yes(boolean value,String what){
        assertions++;
        if(!value)throw new AssertionError(what+" (#"+assertions+")");
    }
    private static final class PublisherEvents implements cuv {
        final List<String> events=new ArrayList<>();
        CelikomLocalG73DataSource170 source;
        boolean stopAtInit,stopAtStart,stopAtBytes,readDuringStart,throwAtBytes;
        boolean deniedEarlyRead;
        private void exact(m48 sender,boolean network){
            yes(sender==source && sender instanceof g73 && !network,
                    "publisher observer sees SAME genuine subclass of g73 and isNetwork=false");
        }
        @Override public void c(m48 s,a58 spec,boolean n){
            exact(s,n);events.add("init");
            if(stopAtInit)try{source.close();}
            catch(IOException x){throw new IllegalStateException(x);}
        }
        @Override public void y(m48 s,a58 spec,boolean n){
            exact(s,n);events.add("start");
            if(readDuringStart){
                try{source.read(new byte[1],0,1);}
                catch(IOException expected){deniedEarlyRead=true;}
            }
            if(stopAtStart)try{source.close();}
            catch(IOException x){throw new IllegalStateException(x);}
        }
        @Override public void a(g73 s,a58 spec,boolean n,int count){
            yes(s==source && !n && count>0,
                    "actual bytes listener accepts concrete g73, never m48-only Proxy");
            events.add("bytes:"+count);
            if(throwAtBytes)throw new IllegalStateException(
                    "SYNTHETIC_G73_BYTES_CALLBACK_FAILED");
            if(stopAtBytes)try{source.close();}
            catch(IOException x){throw new IllegalStateException(x);}
        }
        @Override public void i(m48 s,a58 spec,boolean n){
            exact(s,n);events.add("end");
        }
    }
    private static CelikomLocalG73DataSource170 source(
            File file,boolean[] current) {
        return source(file,()->current[0]);
    }

    private static CelikomLocalG73DataSource170 source(
            File file,java.util.function.BooleanSupplier current) {
        return new CelikomLocalG73DataSource170(
                new NativeProxyDataSourceFactory.Binding(
                    file,1,"track","album","edition",current),
                input->{
                    a58 spec=(a58)input;
                    return new NativeProxyDataSourceFactory.Range(
                            spec.position,spec.length);
                },f->android.net.Uri.parse(f.toURI().toString()));
    }
    private static boolean rejected(Throwing action){
        try{action.run();return false;}
        catch(IOException expected){return true;}
    }
    private interface Throwing {void run()throws IOException;}

    private static void sourceFactoryAdmission() throws Exception {
        File file=File.createTempFile("celikom-original-g73-factory-",".bin");
        try {
            Files.write(file.toPath(),"abcdefghij".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            final boolean[] current={true},ready={false};
            final int[] publisherCreates={0};
            m48 publisher=new m48() {
                @Override public long b(a58 spec) {return 77L;}
                @Override public int read(byte[] out,int offset,int size) {
                    if(size==0)return 0;
                    out[offset]=42;
                    return 1;
                }
                @Override public void close() {}
                @Override public android.net.Uri getUri() {return null;}
                @Override public java.util.Map c(){return java.util.Collections.emptyMap();}
                @Override public void p(cuv listener) {}
            };
            e48 original=()->{
                publisherCreates[0]++;
                return publisher;
            };
            CelikomOriginalG73Factory170 factory=new CelikomOriginalG73Factory170(
                    original,()->ready[0]?
                        new NativeProxyDataSourceFactory.Binding(
                            file,2,"track","album","edition",()->current[0]):null,
                    spec->{
                        a58 item=(a58)spec;
                        return new NativeProxyDataSourceFactory.Range(
                                item.position,item.length);
                    },f->android.net.Uri.parse(f.toURI().toString()));
            m48 beforeGrant=factory.a();
            yes(beforeGrant==publisher && publisherCreates[0]==1
                    && beforeGrant.b(new a58(0,2))==77L,
                    "no signed grant delegates EXACT original Factory product once");
            ready[0]=true;
            yes(beforeGrant.b(new a58(0,2))==77L
                    && publisherCreates[0]==1,
                    "late grant cannot switch original source already chosen");
            m48 authorized=factory.a();
            yes(authorized instanceof CelikomLocalG73DataSource170
                    && authorized instanceof g73 && publisherCreates[0]==1,
                    "ready grant selects true original g73 subclass and no publisher source");
            PublisherEvents events=new PublisherEvents();
            events.source=(CelikomLocalG73DataSource170)authorized;
            authorized.p(events);
            byte[] out=new byte[3];
            yes(authorized.b(new a58(3,3))==3
                    && authorized.read(out,0,3)==3
                    && new String(out).equals("def"),
                    "Factory -> signed-class-compatible source -> decoder bytes");
            authorized.close();
            yes(events.events.equals(List.of("init","start","bytes:3","end")),
                    "g73 concrete factory produces one genuine native listener stream");
            current[0]=false;
            m48 afterNext=factory.a();
            yes(afterNext==publisher && publisherCreates[0]==2,
                    "native Next rejects current local binding, uses original once");
            boolean oldFailed=false;
            try {authorized.b(new a58(0,1));}
            catch(IOException expected) {oldFailed=true;}
            yes(oldFailed,"old g73 DataSource cannot resurrect bytes after Next");
            beforeGrant.close();
            afterNext.close();

            // Publisher Factory exceptions are not a failed local admission.
            // Retrying publisher Factory.a() could create two native sources
            // and break the selected decoder/source relationship.
            int[] throwingPublisherCreates={0};
            e48 throwingPublisher=()->{
                throwingPublisherCreates[0]++;
                throw new IllegalStateException("ORIGINAL_FACTORY_FAULT");
            };
            CelikomOriginalG73Factory170 throwingFactory=
                    new CelikomOriginalG73Factory170(
                        throwingPublisher,()->null,field->null,
                        value->android.net.Uri.parse(value.toURI().toString()));
            boolean originalFaultObserved=false;
            try {throwingFactory.a();}
            catch(IllegalStateException expected) {originalFaultObserved=true;}
            yes(originalFaultObserved && throwingPublisherCreates[0]==1,
                    "failure of publisher Factory.a propagates without double-create");
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }


    private static void deferredClassBackedFirstOpen() throws Exception {
        File file=File.createTempFile("celikom-original-g73-deferred-",".bin");
        try {
            Files.write(file.toPath(),"abcdefghij".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            final boolean[] ready={false},current={true};
            final int[] publisherCreates={0};
            m48 publisher=new m48() {
                @Override public long b(a58 spec) {return 77L;}
                @Override public int read(byte[] out,int offset,int size) {
                    if(size==0)return 0;
                    out[offset]=42;
                    return 1;
                }
                @Override public void close(){}
                @Override public android.net.Uri getUri(){return null;}
                @Override public java.util.Map c(){return java.util.Collections.emptyMap();}
                @Override public void p(cuv listener){}
            };
            e48 signedOriginal=()->{
                publisherCreates[0]++;
                return publisher;
            };
            NativeProxyDataSourceFactory.BindingResolver verified=()->{
                return ready[0]?new NativeProxyDataSourceFactory.Binding(
                        file,3,"track","album","edition",()->current[0]):null;
            };
            CelikomOriginalG73Factory170 sourceFirstFactory=
                    new CelikomOriginalG73Factory170(
                        signedOriginal,verified,
                        value->{
                            a58 spec=(a58)value;
                            return new NativeProxyDataSourceFactory.Range(
                                    spec.position,spec.length);
                        },f->android.net.Uri.parse(f.toURI().toString()));
            e48 deferred=(e48)NativeDeferredDataSourceFactory
                    .createWithVerifiedSourceSelector(
                        e48.class.getClassLoader(),e48.class,m48.class,
                        a58.class,originalSpec->
                            sourceFirstFactory.selectForOriginalDataSpec(
                                    (a58)originalSpec));
            m48 beforeGrant=deferred.a();
            yes(publisherCreates[0]==0,
                    "deferred g73 factory opens neither publisher nor local on Factory.a");
            final List<String> events=new ArrayList<>();
            final boolean[] realG73ByteSource={false};
            cuv observer=new cuv() {
                @Override public void c(m48 src,a58 spec,boolean network){
                    yes(!network, "deferred local init remains non-network");
                    events.add("init");
                }
                @Override public void y(m48 src,a58 spec,boolean network){
                    events.add("start");
                }
                @Override public void a(g73 src,a58 spec,boolean network,int n){
                    realG73ByteSource[0]=!network && n==3
                            && src instanceof CelikomLocalG73DataSource170;
                    events.add("bytes:"+n);
                }
                @Override public void i(m48 src,a58 spec,boolean network){
                    events.add("end");
                }
            };
            beforeGrant.p(observer);
            ready[0]=true;
            yes(beforeGrant.b(new a58(2,3))==3
                    && publisherCreates[0]==0,
                    "grant ready after Factory.a but before first open selects g73 local");
            byte[] out=new byte[3];
            yes(beforeGrant.read(out,0,3)==3 && new String(out).equals("cde"),
                    "deferred interface wrapper delivers exact concrete g73 local audio");
            beforeGrant.close();
            yes(realG73ByteSource[0]
                    && events.equals(List.of("init","start","bytes:3","end")),
                    "g73 deferred selected source emits concrete original bytes ABI");
            ready[0]=false;
            m48 originalSelected=deferred.a();
            yes(publisherCreates[0]==0,
                    "unavailable file still does not select publisher until open");
            yes(originalSelected.b(new a58(0,3))==77
                    && publisherCreates[0]==1
                    && originalSelected.read(new byte[2],0,2)==1,
                    "missing local file selects whole original publisher once");
            ready[0]=true;
            yes(originalSelected.b(new a58(0,3))==77
                    && publisherCreates[0]==1,
                    "late authorized asset cannot upgrade already original source");
            originalSelected.close();
            m48 nextSelected=deferred.a();
            current[0]=false;
            yes(nextSelected.b(new a58(0,2))==77
                    && publisherCreates[0]==2,
                    "native Next after Factory.a rejects stale grant and preserves original");
            nextSelected.close();
            current[0]=true;
            m48 invalidInput=deferred.a();
            boolean malformedFactoryRejected=false;
            try {
                NativeDeferredDataSourceFactory.createWithVerifiedSourceFactory(
                        e48.class.getClassLoader(),e48.class,m48.class,a58.class,
                        new Object());
            } catch(IllegalArgumentException expected) {
                malformedFactoryRejected=true;
            }
            yes(malformedFactoryRejected,
                    "deferred class-backed selection rejects unrelated non-e48 factory");
            invalidInput.close();
            // Publisher URI offset may be valid even when it cannot refer
            // to an independently authorized local byte resource.
            final int[] publisherOnlyCreates={0};
            e48 publisherOnly=()->{
                publisherOnlyCreates[0]++;
                return publisher;
            };
            CelikomOriginalG73Factory170 offsetFactory=
                    new CelikomOriginalG73Factory170(publisherOnly,
                            ()->new NativeProxyDataSourceFactory.Binding(
                                file,5,"track","album","edition",()->true),
                            spec->{
                                a58 item=(a58)spec;
                                if(item.position==9)
                                    throw new NativeProxyDataSourceFactory
                                            .IncompatibleLocalDataSpec();
                                return new NativeProxyDataSourceFactory.Range(
                                        item.position,item.length);
                            },f->android.net.Uri.parse(f.toURI().toString()));
            e48 offsetDeferred=(e48)NativeDeferredDataSourceFactory
                    .createWithVerifiedSourceSelector(
                        e48.class.getClassLoader(),e48.class,m48.class,
                        a58.class,originalSpec->
                            offsetFactory.selectForOriginalDataSpec(
                                    (a58)originalSpec));
            m48 publisherOnlySource=offsetDeferred.a();
            yes(publisherOnlyCreates[0]==0,
                    "incompatible publisher DataSpec still waits until actual open");
            yes(publisherOnlySource.b(new a58(9,1))==77
                    && publisherOnlyCreates[0]==1,
                    "unsupported local URI offset chooses one whole original source");
            publisherOnlySource.close();
            m48 tooLong=offsetDeferred.a();
            yes(tooLong.b(new a58(8,10))==77
                    && publisherOnlyCreates[0]==2,
                    "local asset too short for fixed original DataSpec chooses publisher");
            tooLong.close();
            m48 safe=offsetDeferred.a();
            yes(safe.b(new a58(3,3))==3 && publisherOnlyCreates[0]==2,
                    "local class-backed DataSource still used when original range is safe");
            safe.close();
            // Negative positions are malformed coordinates, NOT a valid
            // original-only URI offset. Never create a publisher DataSource
            // as a fallback for malformed local range calibration.
            m48 malformed=offsetDeferred.a();
            boolean malformedSpecDenied=false;
            try {malformed.b(new a58(-1,2));}
            catch(IllegalStateException expected) {malformedSpecDenied=true;}
            yes(malformedSpecDenied && publisherOnlyCreates[0]==2,
                    "malformed DataSpec cannot silently downgrade to publisher audio");
            malformed.close();

            // #196: A real g73.h(a58) callback can trigger owner Pause while
            // the outer deferred DataSource is still inside FIRST open.
            // Neither the outer Proxy nor the genuine signed-class source may
            // expose stale bytes after that synchronous cancellation.
            final m48[] closingOuter={null};
            final List<String> closeOrder=new ArrayList<>();
            cuv stopDuringNativeStart=new cuv() {
                @Override public void c(m48 src,a58 spec,boolean network) {
                    closeOrder.add("init");
                }
                @Override public void y(m48 src,a58 spec,boolean network) {
                    closeOrder.add("start");
                    try {closingOuter[0].close();}
                    catch(IOException unexpected) {
                        throw new IllegalStateException(unexpected);
                    }
                }
                @Override public void a(g73 src,a58 spec,boolean network,int n) {
                    closeOrder.add("bytes:"+n);
                }
                @Override public void i(m48 src,a58 spec,boolean network) {
                    closeOrder.add("end");
                }
            };
            closingOuter[0]=offsetDeferred.a();
            closingOuter[0].p(stopDuringNativeStart);
            boolean cancelledNativeFirstOpen=false;
            try {closingOuter[0].b(new a58(0,3));}
            catch(IOException expected) {cancelledNativeFirstOpen=true;}
            boolean noStaleBytes=false;
            try {closingOuter[0].read(new byte[1],0,1);}
            catch(IOException expected) {noStaleBytes=true;}
            yes(cancelledNativeFirstOpen && noStaleBytes
                    && closeOrder.equals(List.of("init","start","end"))
                    && publisherOnlyCreates[0]==2,
                    "deferred owner Pause during genuine g73 start aborts local decoder bytes");
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    public static void main(String[] args)throws Exception {
        deferredClassBackedFirstOpen();
        sourceFactoryAdmission();
        File file=File.createTempFile("celikom-original-g73-source-",".bin");
        try{
            Files.write(file.toPath(),"abcdefghij".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            boolean[] current={true};
            CelikomLocalG73DataSource170 selected=source(file,current);
            PublisherEvents transfer=new PublisherEvents();transfer.source=selected;
            ((m48)selected).p(transfer);
            yes(selected instanceof g73 && selected instanceof m48,
                    "concrete selected source satisfies original abstract g73 + m48");
            yes(selected.b(new a58(2,4))==4,
                    "same original selected local concrete class opens exact source");
            byte[] out=new byte[4];
            yes(selected.read(out,0,4)==4 && new String(out).equals("cdef"),
                    "same decoder-facing DataSource emits exact approved bytes");
            yes(selected.read(new byte[1],0,1)==-1,
                    "end of bounded DataSpec remains exact");
            selected.close();
            yes(transfer.events.equals(List.of("init","start","bytes:4","end")),
                    "g73 base dispatches balanced original ABI on selected source");
            yes(selected.getUri()==null && selected.c().isEmpty(),
                    "source closed and does not expose previous URI or headers");

            // New seek uses SAME original g73 object with no second player
            // and cannot mix bytes from the publisher's original source.
            yes(selected.b(new a58(7,-1))==3,"g73 source seeks in same file");
            byte[] resumed=new byte[3];
            yes(selected.read(resumed,0,3)==3 && new String(resumed).equals("hij"),
                    "seek returns same approved file tail");
            selected.close();

            boolean[] pauseCurrent={true};
            CelikomLocalG73DataSource170 pause=source(file,pauseCurrent);
            PublisherEvents pauseEvents=new PublisherEvents();
            pauseEvents.source=pause;pauseEvents.stopAtInit=true;
            pause.p(pauseEvents);
            yes(rejected(()->pause.b(new a58(0,2))),
                    "Stop during original g73 initializing cancels pending open");
            yes(pauseEvents.events.equals(List.of("init")),
                    "onInitializing Stop cannot emit spurious start/end");
            pauseEvents.stopAtInit=false;
            yes(pause.b(new a58(0,2))==2,
                    "explicit fresh open after initialization Stop succeeds");
            pause.close();

            boolean[] nextCurrent={true};
            CelikomLocalG73DataSource170 next=source(file,nextCurrent);
            PublisherEvents nextEvents=new PublisherEvents();
            nextEvents.source=next;nextEvents.stopAtStart=true;
            next.p(nextEvents);
            yes(rejected(()->next.b(new a58(1,2))),
                    "owner close inside original g73 start rejects outer open");
            yes(nextEvents.events.equals(List.of("init","start","end")),
                    "onStart callback cancellation balances original g73 event sequence");
            nextEvents.stopAtStart=false;
            nextEvents.readDuringStart=true;
            yes(next.b(new a58(1,2))==2 && nextEvents.deniedEarlyRead,
                    "g73 callback cannot read selected bytes before outer open returns");
            nextEvents.stopAtBytes=true;
            yes(rejected(()->next.read(new byte[1],0,1)),
                    "g73 bytes callback Stop cancels read rather than returning stale bytes");
            next.close();

            // A native transfer callback may fault after the underlying
            // file cursor advanced. The decoder received no count, so
            // allowing another read would silently skip original bytes.
            boolean[] faultCurrent={true};
            CelikomLocalG73DataSource170 fault=source(file,faultCurrent);
            PublisherEvents faultEvents=new PublisherEvents();
            faultEvents.source=fault;
            faultEvents.throwAtBytes=true;
            fault.p(faultEvents);
            yes(fault.b(new a58(0,3))==3,
                    "g73 callback failure fixture opens a real local source");
            yes(rejected(()->fault.read(new byte[1],0,1)),
                    "g73 bytes callback exception fails the decoder-facing read");
            yes(faultEvents.events.equals(
                    List.of("init","start","bytes:1","end")),
                    "g73 bytes callback exception closes once and balances end");
            yes(rejected(()->fault.read(new byte[1],0,1)),
                    "g73 callback failure cannot resume after lost decoder bytes");
            faultEvents.throwAtBytes=false;
            yes(fault.b(new a58(0,3))==3,
                    "explicit fresh seek after observer failure can reopen");
            byte[] replay=new byte[3];
            yes(fault.read(replay,0,3)==3
                    && new String(replay).equals("abc"),
                    "retry starts at exact first byte, never after skipped byte");
            fault.close();

            // A live binding/current-source verifier can synchronously
            // receive owner Stop and close the very source it is verifying,
            // then report a stale success. Epoch must be checked AGAIN after
            // the callback, before native g73 initializes anything.
            final CelikomLocalG73DataSource170[] reentrant={null};
            final boolean[] stopInsideVerification={false};
            reentrant[0]=source(file,()->{
                if(stopInsideVerification[0]) {
                    stopInsideVerification[0]=false;
                    try {reentrant[0].close();}
                    catch(IOException unexpected) {
                        throw new IllegalStateException(unexpected);
                    }
                }
                return true;
            });
            PublisherEvents verifyEvents=new PublisherEvents();
            verifyEvents.source=reentrant[0];
            reentrant[0].p(verifyEvents);
            stopInsideVerification[0]=true;
            yes(rejected(()->reentrant[0].b(new a58(0,3))),
                    "native Stop within isCurrent invalidates pending g73 open");
            yes(verifyEvents.events.isEmpty(),
                    "no initializing/start callback after verifier already closed source");
            yes(reentrant[0].b(new a58(0,3))==3,
                    "explicit fresh g73 open allowed after verification cancellation");
            reentrant[0].close();

            current[0]=false;
            yes(rejected(()->selected.b(new a58(0,2))),
                    "Next invalidates earlier selected concrete g73 source");
            boolean staleConstructorRejected=false;
            try {source(file,current);}
            catch(IllegalArgumentException expected) {staleConstructorRejected=true;}
            yes(staleConstructorRejected,
                    "stale binding cannot construct another authorized g73 source");
            System.out.println("PASS: "+assertions
                    +" original g73-compatible class-backed selected local-source JVM assertions"
                    +" (NO publisher APK, NO live decoder)");
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }
}
