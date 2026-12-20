import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * #192 dormant ORIGINAL-class-compatible local source for an issuer-authorized
 * publisher integration ONLY. It is intentionally excluded from app/src/main.
 *
 * The signed #170 Lcuv.a() bytes callback needs a REAL g73 instance, not a
 * java.lang.reflect.Proxy implementing m48. The publisher's public abstract
 * g73(Z) has public final event helpers g(a58), h(a58), d(int), f() and p(cuv).
 * Extending it supplies the exact publisher listener source runtime type.
 *
 * No production hook, no signature bypass, no authorization, no standalone
 * publisher launcher. Only a genuinely authorized host with original g73,
 * m48, e48, a58 and cuv in the original ClassLoader may load this class.
 * The Binding MUST already be signed and current before construction.
 */
public final class CelikomLocalG73DataSource170 extends g73 {
    private final NativeProxyDataSourceFactory.Binding binding;
    private final m48 local;
    private boolean opened,started,inOpen,inRead;
    private long epoch;

    public CelikomLocalG73DataSource170(
            NativeProxyDataSourceFactory.Binding verifiedBinding,
            NativeProxyDataSourceFactory.DataSpecRangeReader rangeReader,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        super(false); // original BaseDataSource isNetwork=false for app-private audio.
        if(verifiedBinding==null || !verifiedBinding.isCurrent()
                || rangeReader==null || uriFactory==null)
            throw new IllegalArgumentException("ORIGINAL_G73_SELECTED_ASSET_REQUIRED");
        this.binding=verifiedBinding;
        // A dormant local-byte engine: it validates open, ranges, generation,
        // truncation and read, and NEVER generates fake transfer events.
        // Transfer events come only from the actual original g73 base class.
        e48 factory=(e48)NativeProxyDataSourceFactory.create(
                e48.class.getClassLoader(),e48.class,m48.class,a58.class,
                ()->binding.isCurrent()?binding:null,
                rangeReader,uriFactory,
                NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS);
        local=factory.a();
    }

    private void closeCurrent() throws IOException {
        boolean notifyEnd=started;
        opened=false;
        started=false;
        try {
            local.close();
        } finally {
            // g73.f sends REAL cuv.i(m48,a58,boolean) for the exact g73
            // object already used by the active publisher transfer listeners.
            if(notifyEnd)f();
        }
    }

    private void check(long attempt) throws IOException {
        if(epoch!=attempt)
            throw new IOException("ORIGINAL_G73_OPEN_SUPERSEDED");
        // The current-source callback is external code. It may synchronously
        // close/advance the selected stream while still returning true. Do
        // not dispatch initializing, start or bytes for that old epoch.
        boolean stillCurrent=binding.isCurrent();
        if(epoch!=attempt)
            throw new IOException("ORIGINAL_G73_OPEN_SUPERSEDED");
        if(!stillCurrent) {
            close();
            throw new IOException("ORIGINAL_G73_BINDING_NOT_CURRENT");
        }
    }

    @Override public synchronized long b(a58 spec) throws IOException {
        if(inOpen)throw new IOException("REENTRANT_ORIGINAL_G73_OPEN");
        inOpen=true;
        long attempt=++epoch;
        try {
            // A seek closes the previous native stream FIRST. Owner callbacks
            // from f() may request Stop; the epoch then aborts this new seek.
            closeCurrent();
            check(attempt);
            if(spec==null)throw new IOException("ORIGINAL_G73_DATASPEC_REQUIRED");
            // Signed g73.g(a58) dispatches initializing; callbacks can close
            // this DataSource, so check the same epoch again before opening.
            g(spec);
            check(attempt);
            long count=local.b(spec);
            check(attempt);
            // Signed g73.h(a58) dispatches start. Mark source before dispatch
            // so a callback-triggered Stop sends exactly one matching end.
            opened=true;
            started=true;
            h(spec);
            check(attempt);
            if(!opened || !started)
                throw new IOException("ORIGINAL_G73_SOURCE_CLOSED_DURING_START");
            return count;
        } catch(Throwable failure) {
            // A cancelled older open may NOT close a newer selected source.
            // Reentrant open is rejected; a genuine owner close advances
            // epoch and has already shut this selected source.
            if(epoch==attempt) {
                epoch++;
                try {closeCurrent();}catch(Throwable ignored){}
            }
            if(failure instanceof IOException)throw (IOException)failure;
            throw new IOException("ORIGINAL_G73_SELECTED_OPEN_FAILED",failure);
        } finally {
            inOpen=false;
        }
    }

    @Override public synchronized int read(byte[] out,int offset,int size)
            throws IOException {
        if(inOpen || !opened)
            throw new IOException("ORIGINAL_G73_NOT_OPEN");
        if(inRead)
            throw new IOException("REENTRANT_ORIGINAL_G73_READ");
        inRead=true;
        long reading=epoch;
        try {
            check(reading);
            int count=local.read(out,offset,size);
            check(reading);
            if(!opened)
                throw new IOException("ORIGINAL_G73_READ_CANCELLED");
            if(count>0)d(count); // native cuv.a(g73,a58,boolean,int), not m48.
            check(reading);
            if(!opened)
                throw new IOException("ORIGINAL_G73_READ_CANCELLED");
            return count;
        } catch(Throwable failure) {
            // A publisher byte callback may throw AFTER the local delegate
            // advanced its file cursor but BEFORE the decoder got a return.
            // Keeping this source open would silently skip those bytes on the
            // next read. Fail closed and balance the original g73 end event.
            // A reentrant Stop/seek owns a different epoch: never close it.
            if(epoch==reading) {
                try {close();}
                catch(Throwable closing) {
                    if(closing!=failure)failure.addSuppressed(closing);
                }
            }
            if(failure instanceof IOException)throw (IOException)failure;
            if(failure instanceof Error)throw (Error)failure;
            throw new IOException("ORIGINAL_G73_SELECTED_READ_FAILED",failure);
        } finally {
            inRead=false;
        }
    }

    @Override public synchronized void close() throws IOException {
        epoch++;
        closeCurrent();
    }

    @Override public synchronized android.net.Uri getUri() {
        return opened?local.getUri():null;
    }

    @Override public synchronized Map c() {
        return opened?local.c():Collections.emptyMap();
    }
}
