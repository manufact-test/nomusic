import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * Isolated class-backed #120 contract: exact signed-shape *fixture*, never
 * real Yandex host/decoder. The fixture and CELIKOM's own bytecode are renamed
 * to reserved Dalvik method names (for/if/new/else) AFTER javac.
 */
public final class CelikomLocalFB0DataSource120Test {
    private static int assertions;
    private static void yes(boolean condition,String name) {
        assertions++;
        if(!condition)throw new AssertionError(name+" (#"+assertions+")");
    }
    private static final class Scope {
        final boolean[] current={true};
        final File file;
        final NativeProxyDataSourceFactory.Binding binding;
        Scope() throws Exception {
            file=File.createTempFile("celikom-fb0-120-",".bin");
            file.deleteOnExit();
            Files.write(file.toPath(),"ABCDEFGHIJ".getBytes(StandardCharsets.UTF_8));
            binding=new NativeProxyDataSourceFactory.Binding(
                    file,1,"track-real","album-real","edition-real",()->current[0]);
        }
        CelikomLocalFB0DataSource120 source() {
            return new CelikomLocalFB0DataSource120(
                    binding, request -> {
                        UC2 spec=(UC2)request;
                        return new NativeProxyDataSourceFactory.Range(
                                spec.position,spec.length);
                    },f->android.net.Uri.parse(f.toURI().toString()));
        }
    }

    private static final class Listener implements VJa {
        final List<String> events=new ArrayList<>();
        CC2 lastSource;
        UC2 lastSpec;
        boolean networkSeen;
        Runnable onInit,onStart,onBytes,onEnd;
        @Override public void cLass(CC2 source,UC2 spec,boolean network) {
            events.add("end");lastSource=source;lastSpec=spec;
            networkSeen=network;
            if(onEnd!=null)onEnd.run();
        }
        @Override public void cOnst(fB0 source,UC2 spec,boolean network) {
            events.add("init");lastSource=source;lastSpec=spec;
            networkSeen=network;
            if(onInit!=null)onInit.run();
        }
        @Override public void sTrictfp(fB0 source,UC2 spec,boolean network) {
            events.add("start");lastSource=source;lastSpec=spec;
            networkSeen=network;
            if(onStart!=null)onStart.run();
        }
        @Override public void tHrow(fB0 source,UC2 spec,boolean network,int bytes) {
            events.add("bytes:"+bytes);lastSource=source;lastSpec=spec;
            networkSeen=network;
            if(onBytes!=null)onBytes.run();
        }
    }

    private static Object invoke(Method method,Object receiver,Object... args)
            throws Throwable {
        try {
            return method.invoke(receiver,args);
        } catch(InvocationTargetException err) {
            throw err.getCause();
        }
    }

    private static final Method OPEN,URI,HEADERS,REGISTER;
    static {
        try {
            OPEN=CC2.class.getMethod("if",UC2.class);
            URI=CC2.class.getMethod("new");
            HEADERS=CC2.class.getMethod("for");
            REGISTER=CC2.class.getMethod("else",VJa.class);
        } catch(NoSuchMethodException err) {
            throw new ExceptionInInitializerError(err);
        }
    }

    private static String read(CelikomLocalFB0DataSource120 source,int limit)
            throws IOException {
        byte[] buffer=new byte[limit];
        int n=source.read(buffer,0,buffer.length);
        return n<0?"<EOS>":new String(buffer,0,n,StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Throwable {
        yes(fB0.class.isAssignableFrom(CelikomLocalFB0DataSource120.class),
                "ACTUAL CLASS-BASED interface source, not a pure CC2 Proxy");
        yes(!fB0.class.isInterface(),"fB0 is class-based exact publisher shape");
        yes(CC2.class.isAssignableFrom(CelikomLocalFB0DataSource120.class),
                "actual fB0 source also implements publisher CC2");

        Scope s=new Scope();
        CelikomLocalFB0DataSource120 source=s.source();
        Listener listener=new Listener();
        invoke(REGISTER,source,listener);
        yes(invoke(URI,source)==null,"no URI before native first open");
        yes(((Map<?,?>)invoke(HEADERS,source)).isEmpty(),
                "no response headers before source selection");
        UC2 spec=new UC2(2,3);
        yes((long)invoke(OPEN,source,spec)==3L,"exact data range length");
        yes(source==listener.lastSource,"publisher callbacks receive real fB0 object");
        yes(listener.lastSpec==spec,"callback receives exact DataSpec reference");
        yes(!listener.networkSeen,"selected local source is not network");
        yes(listener.events.equals(List.of("init","start")),
                "native fB0 helper ordering for first source open");
        yes("CDE".equals(read(source,32)),"decoder-facing bytes are exact local CDE");
        yes(listener.events.equals(List.of("init","start","bytes:3")),
                "one byte callback from signed fB0 helper, not duplicate proxy events");
        yes("<EOS>".equals(read(source,8)),"bounded EOF");
        yes(s.file.toURI().toString().equals(invoke(URI,source).toString()),
                "source URI belongs to exact local asset");
        yes(((Map<?,?>)invoke(HEADERS,source)).isEmpty(),
                "local headers empty after approved open");
        source.close();
        source.close();
        yes(listener.events.equals(List.of("init","start","bytes:3","end")),
                "native events balance, idempotent close");

        UC2 seek=new UC2(7,-1);
        yes((long)invoke(OPEN,source,seek)==3L,"repeat/seek opens mapped local range");
        yes("HIJ".equals(read(source,4)),"seek returns correct new byte position");
        source.close();
        yes(listener.events.equals(List.of("init","start","bytes:3","end",
                    "init","start","bytes:3","end")),
                "seek closes only previous transfer, no double start/end");

        Scope nextScope=new Scope();
        CelikomLocalFB0DataSource120 next=nextScope.source();
        Listener stopped=new Listener();
        invoke(REGISTER,next,stopped);
        yes((long)invoke(OPEN,next,new UC2(0,-1))==10L,
                "selected source initially admitted for correct queue");
        yes("AB".equals(read(next,2)),"first selected bytes");
        nextScope.current[0]=false;
        boolean denied=false;
        try {next.read(new byte[4],0,4);}
        catch(IOException expected) {denied=true;}
        yes(denied,"Next invalidates stale selected local stream");
        yes(stopped.events.equals(List.of("init","start","bytes:2","end")),
                "stale Next balances end and no original byte mixing");
        next.close();

        Scope duringInit=new Scope();
        CelikomLocalFB0DataSource120 cancelled=duringInit.source();
        Listener initStop=new Listener();
        initStop.onInit=()->{
            try {cancelled.close();}
            catch(IOException err){throw new IllegalStateException(err);}
        };
        invoke(REGISTER,cancelled,initStop);
        boolean initRejected=false;
        try {invoke(OPEN,cancelled,new UC2(0,3));}
        catch(IOException err){initRejected=true;}
        yes(initRejected,"Stop inside initializing cancels entire first open");
        yes(initStop.events.equals(List.of("init")),
                "Stop before transfer-start emits no bogus start/end/bytes");

        Scope duringStart=new Scope();
        CelikomLocalFB0DataSource120 startCancelled=duringStart.source();
        Listener startStop=new Listener();
        startStop.onStart=()->{
            try {startCancelled.close();}
            catch(IOException err){throw new IllegalStateException(err);}
        };
        invoke(REGISTER,startCancelled,startStop);
        boolean startRejected=false;
        try {invoke(OPEN,startCancelled,new UC2(0,3));}
        catch(IOException err){startRejected=true;}
        yes(startRejected,"Stop inside start cancels initial open");
        yes(startStop.events.equals(List.of("init","start","end")),
                "start cancellation sends exactly one end");

        Scope duringRead=new Scope();
        CelikomLocalFB0DataSource120 readCancelled=duringRead.source();
        Listener bytesStop=new Listener();
        bytesStop.onBytes=()->{
            try {readCancelled.close();}
            catch(IOException err){throw new IllegalStateException(err);}
        };
        invoke(REGISTER,readCancelled,bytesStop);
        invoke(OPEN,readCancelled,new UC2(1,4));
        boolean bytesRejected=false;
        try {readCancelled.read(new byte[4],0,4);}
        catch(IOException err){bytesRejected=true;}
        yes(bytesRejected,"synchronous Stop during byte callback rejects stale data return");
        yes(bytesStop.events.equals(List.of("init","start","bytes:4","end")),
                "read cancellation balances single publisher transfer lifecycle");
        readCancelled.close();

        Scope badRange=new Scope();
        CelikomLocalFB0DataSource120 beyond=badRange.source();
        boolean outside=false;
        try {invoke(OPEN,beyond,new UC2(15,1));}
        catch(IOException err){outside=true;}
        yes(outside,"out-of-file offset cannot be accepted by decoder");
        boolean notOpen=false;
        try {beyond.read(new byte[2],0,2);}
        catch(IOException err){notOpen=true;}
        yes(notOpen,"failed local open gives no phantom bytes");
        beyond.close();

        System.out.println("NATIVE120_CLASS_BACKED_F_B0_JVM_PASS checks="+assertions);
    }
}
