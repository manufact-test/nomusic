package pro.celikom.yandex.nativehooklab;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Dormant ChromaSync-style two-level Proxy source implementation.
 *
 * The Factory proxy returns a fresh DataSource proxy. Each DataSource owns
 * its own read-only RandomAccessFile and obeys DataSpec position/length,
 * read, URI, response-header, transfer-listener and close operations.
 *
 * This class is deliberately NOT wired into NativeHookEntry. The #170
 * DataSpec position/length adapter now exists as NativeDataSpecRangeReader.
 * Exact Lal8.f Factory injection and Track/Queue/local-file identity binding
 * still need to be proven and wired before this can be enabled.
 */
public final class NativeProxyDataSourceFactory implements InvocationHandler {
    public interface BindingResolver {
        Binding resolve();
    }

    public interface DataSpecRangeReader {
        Range read(Object dataSpec) throws IOException;

        /** Called only after positive local bytes survive the real fB0 callbacks
         * and are about to be returned to the original host. */
        default void onPositiveReadDeliveredToHost() { }
    }

    public interface UriFactory {
        Object fromFile(File file) throws Exception;
    }

    public interface TransferListenerBridge {
        void onInitializing(Object listener, Object source, Object dataSpec);
        void onStart(Object listener, Object source, Object dataSpec);
        void onBytesTransferred(Object listener, Object source, Object dataSpec, int bytes);
        void onEnd(Object listener, Object source, Object dataSpec);
    }

    public static final TransferListenerBridge NO_TRANSFER_EVENTS =
            new TransferListenerBridge() {
                @Override public void onInitializing(Object listener, Object source, Object dataSpec) {}
                @Override public void onStart(Object listener, Object source, Object dataSpec) {}
                @Override public void onBytesTransferred(
                        Object listener, Object source, Object dataSpec, int bytes) {}
                @Override public void onEnd(Object listener, Object source, Object dataSpec) {}
            };

    public static final class Binding {
        public final File file;
        public final long generation;
        public final String trackId;
        public final String albumId;
        public final String edition;
        private final BooleanSupplier current;

        public Binding(File file, long generation, String trackId,
                       String albumId, String edition, BooleanSupplier current) {
            if (file == null || generation < 0 || !validIdentity(trackId)
                    || !validIdentity(albumId) || !validIdentity(edition)
                    || current == null) {
                throw new IllegalArgumentException("EXACT_SOURCE_BINDING_REQUIRED");
            }
            this.file = file;
            this.generation = generation;
            this.trackId = trackId;
            this.albumId = albumId;
            this.edition = edition;
            this.current = current;
        }

        public boolean isCurrent() {
            try {
                return current.getAsBoolean();
            } catch (Throwable ignored) {
                return false;
            }
        }

        private static boolean validIdentity(String value) {
            if (value == null || value.isEmpty() || value.length() > 128
                    || !value.equals(value.trim())) return false;
            for (int i = 0; i < value.length(); i++) {
                if (Character.isISOControl(value.charAt(i))) return false;
            }
            return true;
        }
    }

    public static final class Range {
        public static final long LENGTH_UNSET = -1L;
        public final long position;
        public final long length;

        public Range(long position, long length) {
            if (position < 0 || length < LENGTH_UNSET) {
                throw new IllegalArgumentException("INVALID_DATASPEC_RANGE");
            }
            this.position = position;
            this.length = length;
        }
    }

    /**
     * The original DataSpec is valid for publisher bytes, but a different
     * local file cannot honor its original URI-relative byte coordinates.
     * Only an UNOPENED DataSource may delegate the whole request to publisher.
     * Defined at Proxy level so independent range adapters can signal it.
     */
    public static final class IncompatibleLocalDataSpec extends IOException {
        public IncompatibleLocalDataSpec() {
            super("DATASPEC_ORIGINAL_URI_OFFSET_UNSUPPORTED");
        }
    }

    private static final class Layout {
        final Method factoryCreate;
        final Method open;
        final Method read;
        final Method close;
        final Method getUri;
        final Method getHeaders;
        final Method addTransferListener;

        private Layout(Method factoryCreate, Method open, Method read, Method close,
                       Method getUri, Method getHeaders, Method addTransferListener) {
            this.factoryCreate = factoryCreate;
            this.open = open;
            this.read = read;
            this.close = close;
            this.getUri = getUri;
            this.getHeaders = getHeaders;
            this.addTransferListener = addTransferListener;
        }

        static Layout resolve(Class<?> factoryInterface, Class<?> sourceInterface,
                              Class<?> dataSpecClass) {
            if (factoryInterface == null || !factoryInterface.isInterface()
                    || sourceInterface == null || !sourceInterface.isInterface()
                    || dataSpecClass == null) {
                throw new IllegalArgumentException("FACTORY_DATASOURCE_INTERFACE_REQUIRED");
            }

            Method factoryCreate = unique(factoryInterface.getMethods(), method ->
                    method.getParameterCount() == 0
                            && method.getReturnType() == sourceInterface,
                    "FACTORY_CREATE_METHOD_AMBIGUOUS_OR_MISSING");

            Method open = unique(sourceInterface.getMethods(), method ->
                    method.getParameterCount() == 1
                            && method.getParameterTypes()[0] == dataSpecClass
                            && method.getReturnType() == long.class,
                    "DATASOURCE_OPEN_METHOD_AMBIGUOUS_OR_MISSING");

            Method read = unique(sourceInterface.getMethods(), method -> {
                Class<?>[] p = method.getParameterTypes();
                return p.length == 3 && p[0] == byte[].class
                        && p[1] == int.class && p[2] == int.class
                        && method.getReturnType() == int.class;
            }, "DATASOURCE_READ_METHOD_AMBIGUOUS_OR_MISSING");

            Method close = unique(sourceInterface.getMethods(), method ->
                    method.getName().equals("close")
                            && method.getParameterCount() == 0
                            && method.getReturnType() == void.class,
                    "DATASOURCE_CLOSE_METHOD_AMBIGUOUS_OR_MISSING");

            Method getUri = unique(sourceInterface.getMethods(), method ->
                    (method.getName().equals("getUri") || method.getName().equals("new"))
                            && method.getParameterCount() == 0
                            && !method.getReturnType().isPrimitive()
                            && method.getReturnType() != void.class,
                    "DATASOURCE_URI_METHOD_AMBIGUOUS_OR_MISSING");

            Method getHeaders = unique(sourceInterface.getMethods(), method ->
                    method.getParameterCount() == 0
                            && Map.class.isAssignableFrom(method.getReturnType()),
                    "DATASOURCE_HEADERS_METHOD_AMBIGUOUS_OR_MISSING");

            Method addTransferListener = unique(sourceInterface.getMethods(), method ->
                    method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isInterface()
                            && method.getReturnType() == void.class,
                    "DATASOURCE_TRANSFER_LISTENER_METHOD_AMBIGUOUS_OR_MISSING");

            // The exact #170 interfaces may be obfuscated/non-public.
            // A reflected original Factory/DataSource call must retain
            // access even when invoked from CELIKOM's different package.
            for(Method exact:new Method[]{factoryCreate,open,read,close,
                    getUri,getHeaders,addTransferListener})
                exact.setAccessible(true);
            return new Layout(factoryCreate, open, read, close, getUri,
                    getHeaders, addTransferListener);
        }

        private interface MethodPredicate {
            boolean matches(Method method);
        }

        private static Method unique(Method[] methods, MethodPredicate predicate, String error) {
            Method found = null;
            for (Method method : methods) {
                if (!predicate.matches(method)) continue;
                if (found != null && !found.equals(method)) {
                    throw new IllegalArgumentException(error);
                }
                found = method;
            }
            if (found == null) throw new IllegalArgumentException(error);
            return found;
        }
    }

    private final Class<?> sourceInterface;
    private final Layout layout;
    private final BindingResolver bindingResolver;
    private final DataSpecRangeReader rangeReader;
    private final UriFactory uriFactory;
    private final TransferListenerBridge transferEvents;
    // The *original* publisher Factory: used only to preserve normal playback
    // when an exact binding has not been admitted for this selection.
    private final Object originalFactory;

    private NativeProxyDataSourceFactory(Class<?> sourceInterface, Layout layout,
            BindingResolver bindingResolver, DataSpecRangeReader rangeReader,
            UriFactory uriFactory, TransferListenerBridge transferEvents,
            Object originalFactory) {
        this.sourceInterface = sourceInterface;
        this.layout = layout;
        this.bindingResolver = bindingResolver;
        this.rangeReader = rangeReader;
        this.uriFactory = uriFactory;
        this.transferEvents = transferEvents;
        this.originalFactory = originalFactory;
    }

    /**
     * Explicit construction only. No global hook, no player mutation and no
     * source selection occurs here; the caller must supply a verified binding.
     */
    public static Object create(ClassLoader loader, Class<?> factoryInterface,
            Class<?> sourceInterface, Class<?> dataSpecClass,
            BindingResolver bindingResolver, DataSpecRangeReader rangeReader,
            UriFactory uriFactory, TransferListenerBridge transferEvents) {
        if (loader == null || bindingResolver == null || rangeReader == null
                || uriFactory == null) {
            throw new IllegalArgumentException("PROXY_DEPENDENCIES_REQUIRED");
        }
        Layout layout = Layout.resolve(factoryInterface, sourceInterface, dataSpecClass);
        NativeProxyDataSourceFactory handler = new NativeProxyDataSourceFactory(
                sourceInterface, layout, bindingResolver, rangeReader, uriFactory,
                transferEvents == null ? NO_TRANSFER_EVENTS : transferEvents, null);
        return Proxy.newProxyInstance(loader, new Class<?>[]{factoryInterface}, handler);
    }

    /**
     * Source-first fail-open construction. When the current selection cannot
     * be bound to the exact Track/queue/local-file triple, leave the original
     * Factory completely untouched. The caller must pass the original Factory
     * instance from the SAME verified #170 host and selection. This is an
     * unarmed helper and must not be used as evidence of playback selection.
     */
    public static Object createWithOriginalFallback(ClassLoader loader,
            Class<?> factoryInterface, Class<?> sourceInterface,
            Class<?> dataSpecClass, Object originalFactory,
            BindingResolver bindingResolver, DataSpecRangeReader rangeReader,
            UriFactory uriFactory, TransferListenerBridge transferEvents) {
        if (loader == null || originalFactory == null
                || bindingResolver == null || rangeReader == null
                || uriFactory == null
                || factoryInterface == null
                || !factoryInterface.isInstance(originalFactory)) {
            throw new IllegalArgumentException("ORIGINAL_FACTORY_REQUIRED");
        }
        Layout layout = Layout.resolve(
                factoryInterface, sourceInterface, dataSpecClass);
        NativeProxyDataSourceFactory handler = new NativeProxyDataSourceFactory(
                sourceInterface, layout, bindingResolver, rangeReader, uriFactory,
                transferEvents == null ? NO_TRANSFER_EVENTS : transferEvents,
                originalFactory);
        return Proxy.newProxyInstance(
                loader, new Class<?>[]{factoryInterface}, handler);
    }

    private Object delegateToOriginal() throws Throwable {
        if (originalFactory == null) {
            throw new IllegalStateException("STALE_OR_MISSING_SOURCE_BINDING");
        }
        try {
            // Not a proxy around the original DataSource: we give the host the
            // exact object that its own Factory creates. No implicit retries.
            return layout.factoryCreate.invoke(originalFactory);
        } catch (java.lang.reflect.InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            switch (method.getName()) {
                case "toString": return "CELIKOM-ProxyDataSourceFactory";
                case "hashCode": return System.identityHashCode(proxy);
                case "equals": return proxy == (args == null ? null : args[0]);
                default: throw new UnsupportedOperationException("FACTORY_OBJECT_METHOD");
            }
        }
        if (!method.equals(layout.factoryCreate)) {
            throw new UnsupportedOperationException("UNSUPPORTED_FACTORY_METHOD");
        }
        Binding binding = null;
        boolean admitted = false;
        try {
            binding = bindingResolver.resolve();
            // The local path may have gone missing while the user was paused
            // or offline. Reject before constructing the replacement source.
            // A zero-byte file is not a playable media asset.
            admitted = binding != null && binding.isCurrent()
                    && binding.file.isFile() && binding.file.canRead()
                    && binding.file.length() > 0;
        } catch (RuntimeException admissionError) {
            // Errors while checking the binding must not affect original music.
            // But without an original Factory, preserve the explicit failure.
            if (originalFactory == null) throw admissionError;
        }
        // IMPORTANT: call the original outside the admission catch. If the
        // original Factory itself throws RuntimeException, retrying it here
        // would duplicate native source creation and mask the real failure.
        if (!admitted) return delegateToOriginal();
        DataSourceHandler dataSource = new DataSourceHandler(
                binding, layout, rangeReader, uriFactory, transferEvents,
                originalFactory);
        ClassLoader sourceLoader = sourceInterface.getClassLoader();
        if (sourceLoader == null) sourceLoader = proxy.getClass().getClassLoader();
        Object sourceProxy = Proxy.newProxyInstance(
                sourceLoader, new Class<?>[]{sourceInterface}, dataSource);
        dataSource.attachProxy(sourceProxy);
        return sourceProxy;
    }

    private static final class DataSourceHandler implements InvocationHandler {
        private final Binding binding;
        private final Layout layout;
        private final DataSpecRangeReader rangeReader;
        private final UriFactory uriFactory;
        private final TransferListenerBridge transferEvents;
        private final Object originalFactory;
        private final List<Object> listeners = new ArrayList<>();
        // Local transfer callbacks are scoped to one opened stream. A close
        // inside onInitializing must not emit onEnd before onStart; a close
        // inside the first onStart must not notify a second listener that
        // never received start. Keep per-stream identity, not global listeners.
        private final List<Object> startedLocalListeners = new ArrayList<>();
        private final List<Object> initializedLocalListeners = new ArrayList<>();
        // Registration is an acknowledgement from the pinned publisher source.
        // A failed callback must not poison deduplication or skip a pre-open
        // listener on the next open. Identity, not equals(), is the contract.
        private final List<Object> registeredOriginalListeners = new ArrayList<>();
        private final List<Object> registeringOriginalListeners = new ArrayList<>();
        private Object originalDataSource;
        // Reject publisher factory/open recursion on the SAME DataSource.
        // A callback invoked by Factory.a(), listener p() or original open
        // must not open another stream before the outer transition commits.
        private boolean inOriginalOpen;
        private boolean originalOpenCancelled;
        private boolean originalCreationAttempted;
        // Once any alternate open succeeded, this instance must never
        // switch back to publisher bytes, including after seek/close.
        private boolean alternateEverOpened;
        private Object proxy;
        private RandomAccessFile file;
        // A callback can reenter read() while onInitializing/onStart runs,
        // before the decoder-facing open() actually returns success. Only
        // the exact successfully completed RandomAccessFile may emit bytes.
        private RandomAccessFile completedFile;
        // Transfer events can synchronously re-enter the same source. A
        // nested read must not consume decoder bytes out of order while an
        // earlier read's transfer callback is still being delivered.
        private boolean readingLocal;
        // A verified original candidate may Stop us during the very first
        // isCurrent() preflight, BEFORE a local open has entered its epoch.
        // Track that synchronous admission too; otherwise it resurrects the
        // publisher fallback even after an explicit Stop.
        private boolean inPreOpenAdmission;
        // A transfer onEnd callback fires while a local seek's previous
        // stream is being closed. It may synchronously reopen or stop this
        // DataSource. The interrupted seek must NOT then open another handle
        // over the new one or resurrect audio after the owner has stopped it.
        private long localOpenEpoch;
        private int localOpenDepth;
        private Object activeDataSpec;
        private long remaining;
        private boolean opened;
        private boolean transferStarted;

        DataSourceHandler(Binding binding, Layout layout,
                DataSpecRangeReader rangeReader, UriFactory uriFactory,
                TransferListenerBridge transferEvents, Object originalFactory) {
            this.binding = binding;
            this.layout = layout;
            this.rangeReader = rangeReader;
            this.uriFactory = uriFactory;
            this.transferEvents = transferEvents;
            this.originalFactory = originalFactory;
        }

        void attachProxy(Object proxy) {
            this.proxy = proxy;
        }

        @Override
        public synchronized Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString": return "CELIKOM-ProxyDataSource";
                    case "hashCode": return System.identityHashCode(proxy);
                    case "equals": return proxy == (args == null ? null : args[0]);
                    default: throw new UnsupportedOperationException("DATASOURCE_OBJECT_METHOD");
                }
            }
            if (method.equals(layout.open)) return open(args);
            if (method.equals(layout.read)) {
                return originalDataSource == null ? read(args)
                        : invokeOriginal(method, args);
            }
            if (method.equals(layout.close)) {
                // A reentrant close from Factory.a()/listener registration
                // cancels the enclosing publisher open. Without this marker,
                // the outer call could OPEN after Pause/Stop had closed it.
                if (inOriginalOpen) originalOpenCancelled=true;
                if (originalDataSource != null) return invokeOriginal(method,args);
                if (localOpenDepth>0) localOpenEpoch++;
                closeCurrent();
                return null;
            }
            if (method.equals(layout.getUri)) {
                if (originalDataSource != null) return invokeOriginal(method,args);
                // Both the grant verifier and UriFactory are untrusted
                // callbacks: either may synchronously Stop/seek the player.
                // A stale URI must never identify the newer/closed source.
                if(!opened || file==null || completedFile!=file)return null;
                RandomAccessFile uriSource=file;
                Object uriSpec=activeDataSpec;
                if(!binding.isCurrent() || !opened || file!=uriSource
                        || completedFile!=uriSource
                        || activeDataSpec!=uriSpec)return null;
                Object uri = uriFactory.fromFile(binding.file);
                if(!opened || file!=uriSource || completedFile!=uriSource
                        || activeDataSpec!=uriSpec)return null;
                if(!binding.isCurrent() || !opened || file!=uriSource
                        || completedFile!=uriSource
                        || activeDataSpec!=uriSpec)return null;
                if (uri != null && !method.getReturnType().isInstance(uri)) {
                    throw new IllegalStateException("DATASOURCE_URI_TYPE_MISMATCH");
                }
                return uri;
            }
            if (method.equals(layout.getHeaders)) {
                return originalDataSource == null ? Collections.emptyMap()
                        : invokeOriginal(method,args);
            }
            if (method.equals(layout.addTransferListener)) {
                Object listener = args == null ? null : args[0];
                if (listener != null) {
                    boolean alreadyKnown = containsIdentity(listener);
                    if (!alreadyKnown) listeners.add(listener);
                    try {
                        if (originalDataSource != null)
                            registerOriginalListenerOnce(listener);
                        else if(!alreadyKnown && opened && completedFile==file)
                            registerStartedLocalListenerOnce(listener);
                    } catch (Throwable failure) {
                        // Only a new post-selection registration rolls back.
                        // Pre-open listeners remain pending for openOriginal().
                        if (!alreadyKnown) removeIdentity(listeners,listener);
                        throw failure;
                    }
                }
                return null;
            }
            throw new UnsupportedOperationException("UNSUPPORTED_DATASOURCE_METHOD");
        }

        private Object invokeOriginal(Method method,Object[] args) throws Throwable {
            try {
                // Original interfaces may be package-private even when this
                // proxy has the exact publisher Method descriptor.
                method.setAccessible(true);
                return method.invoke(originalDataSource,args);
            } catch(java.lang.reflect.InvocationTargetException failure) {
                throw failure.getCause();
            }
        }

        // All publisher delegation begins BEFORE the first successful
        // alternate open. The original factory is invoked exactly once for
        // this instance; subsequent read/seek/close go to that same object.
        private long openOriginal(Object[] args) throws Throwable {
            if(inOriginalOpen || !registeringOriginalListeners.isEmpty())
                throw new IOException("REENTRANT_ORIGINAL_OPEN");
            inOriginalOpen=true;
            originalOpenCancelled=false;
            try {
                if(originalDataSource==null) {
                    if(originalCreationAttempted)
                        throw new IOException("ORIGINAL_SOURCE_CREATION_ALREADY_FAILED");
                    if(originalFactory==null)
                        throw new IOException("ORIGINAL_SOURCE_UNAVAILABLE");
                    originalCreationAttempted=true;
                    final Object created;
                    try {
                        created=layout.factoryCreate.invoke(originalFactory);
                    } catch(java.lang.reflect.InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                    if(!layout.factoryCreate.getReturnType().isInstance(created))
                        throw new IOException("ORIGINAL_DATASOURCE_TYPE_MISMATCH");
                    originalDataSource=created;
                }
                if(originalOpenCancelled) {
                    // A close inside the original Factory callback preceded
                    // object creation. Now close the one just-created source.
                    invokeOriginal(layout.close,null);
                    throw new IOException("ORIGINAL_OPEN_CANCELLED_BY_CLOSE");
                }
                // Retry unacknowledged listeners on the same pinned source,
                // never opening publisher bytes from inside registration.
                for(Object listener:snapshotListeners())
                    registerOriginalListenerOnce(listener);
                if(originalOpenCancelled)
                    throw new IOException("ORIGINAL_OPEN_CANCELLED_BY_CLOSE");
                long openedBytes=((Long)invokeOriginal(layout.open,args)).longValue();
                if(originalOpenCancelled) {
                    // close() may happen inside publisher open callback and
                    // the original may reopen after the callback returns.
                    invokeOriginal(layout.close,null);
                    throw new IOException("ORIGINAL_OPEN_CANCELLED_BY_CLOSE");
                }
                return openedBytes;
            } finally {
                inOriginalOpen=false;
            }
        }

        private static final class UnavailableLocalSource extends IOException {
            UnavailableLocalSource() {super("REPLACEMENT_FILE_UNAVAILABLE");}
        }
        private static final class StaleSourceBinding extends IOException {
            StaleSourceBinding() {super("STALE_SOURCE_BINDING");}
        }

        private long open(Object[] args) throws Throwable {
            // The original Factory may invoke callbacks before returning
            // its DataSource. Do not select local bytes in that gap.
            if(inOriginalOpen || !registeringOriginalListeners.isEmpty())
                throw new IOException("REENTRANT_ORIGINAL_OPEN");
            if(originalDataSource!=null)
                return openOriginal(args);
            // After a publisher Factory creation attempt fails, this exact
            // DataSource cannot later switch to newly available local bytes.
            // Source selection starts at FIRST open, including failed opens.
            if(originalCreationAttempted)
                throw new IOException("ORIGINAL_SOURCE_CREATION_ALREADY_FAILED");
            if(!alternateEverOpened && originalFactory!=null) {
                if(inPreOpenAdmission)
                    throw new IOException("REENTRANT_LOCAL_ADMISSION");
                long beforePreflight=localOpenEpoch;
                boolean current;
                inPreOpenAdmission=true;
                localOpenDepth++;
                try {
                    current=binding.isCurrent();
                } finally {
                    localOpenDepth--;
                    inPreOpenAdmission=false;
                }
                if(beforePreflight!=localOpenEpoch)
                    throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED");
                if(!current || !binding.file.isFile()
                        || !binding.file.canRead() || binding.file.length()==0)
                    return openOriginal(args);
            }
            try {
                return openLocal(args);
            } catch(FileNotFoundException | EOFException
                    | UnavailableLocalSource | StaleSourceBinding
                    | IncompatibleLocalDataSpec failure) {
                // A race may remove/truncate the approved local asset AFTER
                // Factory precheck, or a valid publisher DataSpec may carry
                // URI-relative coordinates unsafe for a different local file.
                // Before an alternate open, delegate the WHOLE original source.
                // Never retry malformed DataSpec or mix after local commit.
                if(!alternateEverOpened && originalFactory!=null)
                    return openOriginal(args);
                throw failure;
            }
        }

        private long openLocal(Object[] args) throws IOException {
            long thisOpenEpoch=++localOpenEpoch;
            localOpenDepth++;
            try {
                return openLocalOnce(args,thisOpenEpoch);
            } catch(IOException failure) {
                // Source admission may throw a normal "stale/unavailable"
                // failure AFTER a grant verifier also invoked owner Stop.
                // The caller's generic publisher fallback must NOT resurrect
                // original playback for an already cancelled selection.
                if(thisOpenEpoch!=localOpenEpoch)
                    throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED",failure);
                throw failure;
            } finally {
                localOpenDepth--;
            }
        }

        private long openLocalOnce(Object[] args,long thisOpenEpoch) throws IOException {
            closeCurrent();
            // The previous stream's onEnd may have opened a NEW stream or
            // invoked close while this seek was waiting to begin. Preserve
            // that callback decision, not a stale outer seek.
            if(thisOpenEpoch!=localOpenEpoch || file!=null || opened)
                throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED");
            ensureCurrent();
            // The grant/current-source verifier is owner-controlled. It may
            // synchronously Stop or reopen during isCurrent() yet return true.
            // Never go on to emit g73/Exo initializing for a cancelled open.
            if(thisOpenEpoch!=localOpenEpoch || file!=null || opened)
                throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED");
            if (args == null || args.length != 1 || args[0] == null) {
                throw new IOException("DATASPEC_REQUIRED");
            }
            Range range = rangeReader.read(args[0]);
            // DataSpec calibration can call back into owner Stop/Next/seek
            // before any RandomAccessFile exists. Check its epoch BEFORE
            // opening a file or announcing an active transfer.
            if(thisOpenEpoch!=localOpenEpoch || file!=null || opened)
                throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED");
            if (range == null) throw new IOException("DATASPEC_RANGE_UNAVAILABLE");
            if (!binding.file.isFile() || !binding.file.canRead()) {
                throw new UnavailableLocalSource();
            }

            activeDataSpec = args[0];
            final RandomAccessFile openedFile;
            try {
                openedFile=new RandomAccessFile(binding.file,"r");
            } catch(FileNotFoundException failure) {
                activeDataSpec=null;
                throw failure;
            }
            try {
                long fileLength = openedFile.length();
                if (range.position > fileLength) {
                    throw new EOFException("DATASPEC_POSITION_AFTER_EOF");
                }
                openedFile.seek(range.position);
                long available = fileLength - range.position;
                // A fixed DataSpec length is an exact byte requirement, not
                // a suggested maximum. Clamping to physical file EOF turns
                // a truncated alternate recording into clean EOS and can
                // produce the wrong song duration without any failure.
                // Before local commit, let the caller use one WHOLE original
                // source instead. After local commit this exception remains
                // fatal for this DataSource; never mix sources.
                if (range.length != Range.LENGTH_UNSET
                        && range.length > available)
                    throw new EOFException("AUTHORIZED_LOCAL_SOURCE_TOO_SHORT_FOR_DATASPEC");
                remaining = range.length == Range.LENGTH_UNSET
                        ? available : range.length;
                // Next may race with file open or DataSpec calibration. A
                // stale generation must never publish an alternate stream.
                ensureCurrent();
                // ensureCurrent() also runs a foreign BooleanSupplier. Closing
                // inside it must not resurrect the already stopped source.
                if(thisOpenEpoch!=localOpenEpoch || file!=null || opened)
                    throw new IOException("DATASOURCE_LOCAL_OPEN_SUPERSEDED");
                file = openedFile;
                opened = true;
                // Listener callbacks are externally observable and can themselves
                // change the active queue. Commit to one local source BEFORE they
                // run: a callback-triggered Next must not cause publisher fallback.
                alternateEverOpened = true;
                notifyInitializing();
                // An owner Next/close during initializing invalidates this
                // stream BEFORE any onStart. No start-after-end and no clean
                // successful open after synchronous cancellation.
                if (thisOpenEpoch!=localOpenEpoch || !opened
                        || file != openedFile || activeDataSpec != args[0])
                    throw new IOException("DATASOURCE_CHANGED_DURING_INITIALIZING");
                ensureCurrent();
                transferStarted = true;
                notifyStart();
                // A listener registered synchronously by another listener's
                // onStart was not in notifyStart()'s original snapshot.
                // Complete its init/start without exposing decoder bytes
                // before the enclosing open returns; bound callbacks to
                // prevent an untrusted listener recursively adding forever.
                finishPendingLocalStarts(openedFile,args[0]);
                // Re-entrant listener callbacks may close or reopen this
                // DataSource without changing the owner generation.
                if (thisOpenEpoch!=localOpenEpoch || !opened
                        || file != openedFile || activeDataSpec != args[0])
                    throw new IOException("DATASOURCE_CHANGED_DURING_OPEN");
                ensureCurrent();
                completedFile = openedFile;
                return remaining;
            } catch (Throwable failure) {
                if (file == openedFile) {
                    try { closeCurrent(); } catch (IOException ignored) {}
                } else {
                    try { openedFile.close(); } catch (Throwable ignored) {}
                    // A listener can synchronously close AND reopen the same
                    // DataSource while the old open is notifying start.
                    // The older failing open must not wipe the NEW accepted
                    // handle's DataSpec/range; that would silently turn the
                    // restarted song into premature EOS after pause/seek.
                    if (file == null && !opened) {
                        activeDataSpec = null;
                        remaining = 0;
                    }
                }
                if (failure instanceof IOException) throw (IOException) failure;
                throw new IOException("DATASOURCE_OPEN_FAILED", failure);
            }
        }

        private int read(Object[] args) throws IOException {
            if (readingLocal) throw new IOException("REENTRANT_LOCAL_READ");
            readingLocal = true;
            try {
                return readOnce(args);
            } finally {
                readingLocal = false;
            }
        }

        private int readOnce(Object[] args) throws IOException {
            ensureCurrent();
            if (file == null || !opened) throw new IOException("DATASOURCE_NOT_OPEN");
            if (completedFile != file)
                throw new IOException("DATASOURCE_LOCAL_OPEN_INCOMPLETE");
            if (args == null || args.length != 3
                    || !(args[0] instanceof byte[])
                    || !(args[1] instanceof Integer)
                    || !(args[2] instanceof Integer)) {
                throw new IOException("INVALID_READ_ARGUMENTS");
            }
            byte[] buffer = (byte[]) args[0];
            int offset = (Integer) args[1];
            int length = (Integer) args[2];
            if (offset < 0 || length < 0 || offset > buffer.length - length) {
                throw new IndexOutOfBoundsException("INVALID_READ_RANGE");
            }
            if (length == 0) return 0;
            if (remaining == 0) return -1;
            int requested = (int) Math.min((long) length, remaining);
            final RandomAccessFile readingFile = file;
            final Object readingSpec = activeDataSpec;
            int count = readingFile.read(buffer, offset, requested);
            if (count < 0) {
                // We opened a bounded, previously verified local asset.
                // ExoSource EOF is only valid when remaining==0 (handled
                // above). An early -1 means the underlying file was
                // shortened/removed while decoding and is NOT clean EOS.
                // Fail the alternate source rather than silently produce a
                // clipped song or fall back to unrelated publisher bytes.
                try { closeCurrent(); } catch(IOException ignored) {}
                throw new EOFException("AUTHORIZED_LOCAL_SOURCE_TRUNCATED");
            }
            // The exact selection may be superseded concurrently with the
            // local file read. Refuse to return these bytes to the old decoder
            // after Next; no original-byte fallback is ever attempted here.
            ensureCurrent();
            // The verification callback can synchronously close/reopen this
            // source and still return TRUE. Do not decrement the NEW stream's
            // range or report the old transfer after it was superseded.
            if(!opened || file!=readingFile || completedFile!=readingFile
                    || activeDataSpec!=readingSpec)
                throw new IOException("DATASOURCE_CHANGED_DURING_READ");
            remaining -= count;
            if (count > 0) notifyBytes(count);
            // A transfer listener may synchronously advance the queue, close,
            // or seek/reopen this instance. Never return bytes from a handle
            // that is no longer the same active decoder-facing DataSource.
            if (!opened || file != readingFile
                    || completedFile != readingFile
                    || activeDataSpec != readingSpec)
                throw new IOException("DATASOURCE_CHANGED_DURING_READ");
            ensureCurrent();
            // This final binding.isCurrent() also calls foreign owner code.
            // It is not safe to return stale bytes merely because it said
            // true after it reopened the selected source.
            if(!opened || file!=readingFile || completedFile!=readingFile
                    || activeDataSpec!=readingSpec)
                throw new IOException("DATASOURCE_CHANGED_DURING_READ");
            return count;
        }

        private void ensureCurrent() throws IOException {
            if (!binding.isCurrent()) {
                try { closeCurrent(); } catch (IOException ignored) {}
                throw new StaleSourceBinding();
            }
        }

        private void closeCurrent() throws IOException {
            IOException failure = null;
            RandomAccessFile closing = file;
            boolean started = transferStarted;
            List<Object> completed = new ArrayList<>(startedLocalListeners);
            Object oldSpec = activeDataSpec;
            file = null;
            completedFile = null;
            opened = false;
            transferStarted = false;
            startedLocalListeners.clear();
            initializedLocalListeners.clear();
            remaining = 0;
            activeDataSpec = null;
            if (closing != null) {
                try { closing.close(); }
                catch (IOException error) { failure = error; }
            }
            if (started) notifyEnd(oldSpec,completed);
            if (failure != null) throw failure;
        }

        private static boolean containsIdentity(List<Object> values,Object listener) {
            for (Object current : values) if (current == listener) return true;
            return false;
        }

        private boolean containsIdentity(Object listener) {
            return containsIdentity(listeners,listener);
        }

        private static void removeIdentity(List<Object> values,Object listener) {
            for (int i=values.size()-1;i>=0;i--)
                if (values.get(i)==listener) { values.remove(i); break; }
        }

        private void registerOriginalListenerOnce(Object listener) throws Throwable {
            if (containsIdentity(registeredOriginalListeners,listener)
                    || containsIdentity(registeringOriginalListeners,listener))
                return;
            registeringOriginalListeners.add(listener);
            try {
                invokeOriginal(layout.addTransferListener,new Object[]{listener});
                registeredOriginalListeners.add(listener);
            } finally {
                removeIdentity(registeringOriginalListeners,listener);
            }
        }

        private boolean sameLocalStream(RandomAccessFile source,Object spec) {
            return opened && file==source && activeDataSpec==spec
                    && binding.isCurrent();
        }

        private void initializeLocalListenerOnce(
                Object listener,RandomAccessFile source,Object spec) {
            if(containsIdentity(initializedLocalListeners,listener)
                    || !sameLocalStream(source,spec))return;
            initializedLocalListeners.add(listener);
            try {transferEvents.onInitializing(listener,proxy,spec);}
            catch(Throwable ignored) {}
        }

        private void startLocalListenerOnce(
                Object listener,RandomAccessFile source,Object spec) {
            if(containsIdentity(startedLocalListeners,listener))return;
            // A listener registered while another listener's init was
            // running has not yet been initialized. Preserve init -> start
            // order before it receives any bytes or an end event.
            initializeLocalListenerOnce(listener,source,spec);
            if(!sameLocalStream(source,spec))return;
            // Record BEFORE callback: a synchronous close must emit end to
            // this listener but never to the next unstarted listener.
            startedLocalListeners.add(listener);
            try {transferEvents.onStart(listener,proxy,spec);}
            catch(Throwable ignored) {}
        }

        /**
         * A listener added AFTER a successful open joins once. A listener
         * added DURING initializing/start is joined before open completes
         * by finishPendingLocalStarts(), without leaking decoder bytes.
         */
        private void registerStartedLocalListenerOnce(Object listener) {
            RandomAccessFile source=file;
            Object spec=activeDataSpec;
            if(source==null || completedFile!=source
                    || !sameLocalStream(source,spec))return;
            startLocalListenerOnce(listener,source,spec);
        }

        private void notifyInitializing() {
            RandomAccessFile source=file;
            Object spec=activeDataSpec;
            for(Object listener:snapshotListeners()) {
                if(!sameLocalStream(source,spec))break;
                initializeLocalListenerOnce(listener,source,spec);
            }
        }

        private void notifyStart() {
            RandomAccessFile source=file;
            Object spec=activeDataSpec;
            for(Object listener:snapshotListeners()) {
                if(!sameLocalStream(source,spec))break;
                startLocalListenerOnce(listener,source,spec);
            }
        }

        private void finishPendingLocalStarts(
                RandomAccessFile source,Object spec) throws IOException {
            // Callback additions cannot be allowed to create an unbounded
            // initialization loop on the player/decoder thread.
            for(int step=0;step<64;step++) {
                if(!sameLocalStream(source,spec))return;
                Object missing=null;
                for(Object listener:snapshotListeners()) {
                    if(!containsIdentity(startedLocalListeners,listener)) {
                        missing=listener;
                        break;
                    }
                }
                if(missing==null)return;
                startLocalListenerOnce(missing,source,spec);
            }
            throw new IOException("LOCAL_TRANSFER_LISTENER_REENTRANCY_LIMIT");
        }

        private void notifyBytes(int count) {
            RandomAccessFile source=file;
            Object spec=activeDataSpec;
            for (Object listener : new ArrayList<>(startedLocalListeners)) {
                if(!sameLocalStream(source,spec))break;
                try { transferEvents.onBytesTransferred(listener, proxy, spec, count); }
                catch (Throwable ignored) {}
            }
        }

        private void notifyEnd(Object dataSpec,List<Object> started) {
            for (Object listener : started) {
                try { transferEvents.onEnd(listener, proxy, dataSpec); }
                catch (Throwable ignored) {}
            }
        }

        private List<Object> snapshotListeners() {
            return new ArrayList<>(listeners);
        }
    }
}
