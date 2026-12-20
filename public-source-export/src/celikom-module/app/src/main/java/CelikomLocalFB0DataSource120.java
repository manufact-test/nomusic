import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * Staged issuer-ABI-compatible #120 local source for a lawful native host.
 * Packaged in the EXISTING CELIKOM #120 diagnostic Android module since
 * 04.12.2026, but never installed into a proven owner Yandex APK and never
 * activated as the selected audio source. Original bytes remain untouched.
 *
 * The ORIGINAL signed #120 fB0 is a PUBLIC ABSTRACT CLASS with fB0(boolean),
 * not an interface. VJa transfer callbacks require an actual fB0 receiver.
 * A CC2 interface-only Proxy cannot satisfy those callbacks.
 *
 * This source extends the exact publisher base. Its final helper methods
 * dispatch genuine publisher VJa events, while the separate local CC2 Proxy
 * reads bytes with NO duplicate synthetic events.
 *
 * Java cannot spell obfuscated method names 'if', 'new', 'for'. For the
 * isolated contract build, iF/nEw/fOr are verified and renamed in CELIKOM's
 * OWN compiled classfile only. Never rewrite a Yandex publisher APK.
 *
 * WARNING: not a playback/host/signing/identity proof. Requires exact
 * original selected Track/Album/edition+queue, authorized signed local file
 * and a permitted publisher integration point before any production use.
 */
public final class CelikomLocalFB0DataSource120 extends fB0 {
    private static final Method INIT,START,BYTES,END,OPEN,GET_URI,GET_HEADERS,MAKE;

    static {
        try {
            // Signed #120 fB0 helper mapping established by bounded DEX
            // callsites / DataSpec field writes. Never guess listener method
            // order from their obfuscated names.
            INIT=fB0.class.getMethod("throw",UC2.class);
            START=fB0.class.getMethod("while",UC2.class);
            BYTES=fB0.class.getMethod("final",int.class);
            END=fB0.class.getMethod("super");
            OPEN=CC2.class.getMethod("if",UC2.class);
            GET_URI=CC2.class.getMethod("new");
            GET_HEADERS=CC2.class.getMethod("for");
            MAKE=CC2.a.class.getMethod("for");
            for(Method exact:new Method[]{INIT,START,BYTES,END,
                    OPEN,GET_URI,GET_HEADERS,MAKE})exact.setAccessible(true);
        } catch(NoSuchMethodException unavailable) {
            throw new ExceptionInInitializerError(unavailable);
        }
    }

    private final NativeProxyDataSourceFactory.Binding binding;
    private final NativeProxyDataSourceFactory.DataSpecRangeReader ranges;
    private final CC2 local;
    private boolean opened,started,inOpen,inRead;
    private long epoch;

    public CelikomLocalFB0DataSource120(
            NativeProxyDataSourceFactory.Binding verifiedBinding,
            NativeProxyDataSourceFactory.DataSpecRangeReader ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        super(false); // Local file, never pretend it is a network transfer.
        if(verifiedBinding==null || !verifiedBinding.isCurrent()
                || ranges==null || uriFactory==null)
            throw new IllegalArgumentException("NATIVE120_VERIFIED_LOCAL_REQUIRED");
        binding=verifiedBinding;
        this.ranges=ranges;
        Object factory=NativeProxyDataSourceFactory.create(
                CC2.a.class.getClassLoader(),CC2.a.class,CC2.class,UC2.class,
                () -> binding.isCurrent()?binding:null,
                ranges,uriFactory,NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS);
        try {
            Object value=MAKE.invoke(factory);
            if (!(value instanceof CC2))
                throw new IllegalArgumentException("NATIVE120_LOCAL_SOURCE_ABI_MISMATCH");
            local=(CC2)value;
        } catch(ReflectiveOperationException error) {
            throw new IllegalArgumentException("NATIVE120_LOCAL_FACTORY_FAILED",error);
        }
    }

    private static Object invoke(Method method,Object receiver,Object... args)
            throws IOException {
        try {
            return method.invoke(receiver,args);
        } catch(InvocationTargetException error) {
            Throwable failure=error.getCause();
            if(failure instanceof IOException)throw (IOException)failure;
            if(failure instanceof Error)throw (Error)failure;
            throw new IOException("NATIVE120_PUBLISHER_CALLBACK_FAILED",failure);
        } catch(IllegalAccessException | IllegalArgumentException error) {
            throw new IOException("NATIVE120_PUBLISHER_METHOD_MISMATCH",error);
        }
    }

    private void fire(Method helper,Object... args) throws IOException {
        invoke(helper,this,args);
    }

    private void closeCurrent() throws IOException {
        boolean notifyEnd=started;
        opened=false;
        started=false;
        IOException failure=null;
        try {
            local.close();
        } catch(IOException error) {
            failure=error;
        } finally {
            if(notifyEnd) {
                try {fire(END);}
                catch(IOException callbackError) {
                    if(failure==null)failure=callbackError;
                    else failure.addSuppressed(callbackError);
                }
            }
        }
        if(failure!=null)throw failure;
    }

    private void check(long attempt) throws IOException {
        if(epoch!=attempt)throw new IOException("NATIVE120_SOURCE_SUPERSEDED");
        boolean current=binding.isCurrent();
        if(epoch!=attempt)throw new IOException("NATIVE120_SOURCE_SUPERSEDED");
        if(!current) {
            close();
            throw new IOException("NATIVE120_SELECTED_SOURCE_STALE");
        }
    }

    // The test-only source uses iF as a legal Java alias; the own classfile
    // is renamed to match the REAL CC2.if(UC2) ABI before any test execution.
    @Override public synchronized long iF(UC2 spec) throws IOException {
        if(inOpen)throw new IOException("NATIVE120_REENTRANT_OPEN");
        inOpen=true;
        long attempt=++epoch;
        try {
            closeCurrent();
            check(attempt);
            if(spec==null)throw new IOException("NATIVE120_DATASPEC_REQUIRED");
            fire(INIT,spec);
            check(attempt);
            long count=(Long)invoke(OPEN,local,spec);
            check(attempt);
            opened=true;
            started=true;
            fire(START,spec);
            check(attempt);
            if(!opened || !started)
                throw new IOException("NATIVE120_CLOSED_IN_START");
            return count;
        } catch(Throwable failure) {
            if(epoch==attempt) {
                epoch++;
                try {closeCurrent();}
                catch(Throwable closing) {
                    if(closing!=failure)failure.addSuppressed(closing);
                }
            }
            if(failure instanceof IOException)throw (IOException)failure;
            if(failure instanceof Error)throw (Error)failure;
            throw new IOException("NATIVE120_LOCAL_OPEN_FAILED",failure);
        } finally {
            inOpen=false;
        }
    }

    @Override public synchronized int read(byte[] out,int offset,int size)
            throws IOException {
        if(inOpen || !opened)
            throw new IOException("NATIVE120_NOT_OPEN");
        if(inRead)throw new IOException("NATIVE120_REENTRANT_READ");
        inRead=true;
        long reading=epoch;
        try {
            check(reading);
            int count=local.read(out,offset,size);
            check(reading);
            if(!opened)throw new IOException("NATIVE120_READ_CANCELLED");
            if(count>0)fire(BYTES,count);
            check(reading);
            if(!opened)throw new IOException("NATIVE120_READ_CANCELLED");
            if(count>0)ranges.onPositiveReadDeliveredToHost();
            return count;
        } catch(Throwable failure) {
            if(epoch==reading) {
                try {close();}
                catch(Throwable closing) {
                    if(closing!=failure)failure.addSuppressed(closing);
                }
            }
            if(failure instanceof IOException)throw (IOException)failure;
            if(failure instanceof Error)throw (Error)failure;
            throw new IOException("NATIVE120_LOCAL_READ_FAILED",failure);
        } finally {
            inRead=false;
        }
    }

    @Override public synchronized void close() throws IOException {
        epoch++;
        closeCurrent();
    }

    @Override public synchronized android.net.Uri nEw() {
        if(!opened)return null;
        try {
            return (android.net.Uri)invoke(GET_URI,local);
        } catch(IOException inaccessible) {
            return null;
        }
    }

    @Override public synchronized Map fOr() {
        if(!opened)return Collections.emptyMap();
        try {
            return (Map)invoke(GET_HEADERS,local);
        } catch(IOException inaccessible) {
            return Collections.emptyMap();
        }
    }
}
