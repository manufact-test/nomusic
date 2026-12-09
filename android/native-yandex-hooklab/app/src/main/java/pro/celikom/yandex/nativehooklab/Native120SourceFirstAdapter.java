package pro.celikom.yandex.nativehooklab;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Objects;
import java.util.Map;

/**
 * #120 (Yandex 2025.10.4) source-first ABI bridge. NOT installed in a hook.
 *
 * Uses the existing tested CELIKOM deferred Factory and local DataSource
 * implementations. Only exact #120 CC2$a -> CC2 -> UC2 contracts are accepted;
 * obfuscated #170 descriptors must never enter this path.
 *
 * Constructing a Factory or DataSource does NOT select alternative bytes.
 * At FIRST open, require exact current publisher object references, generation,
 * semantic track/album/edition and an independently approved signed-file grant.
 * An unproved selection delegates the ENTIRE source to original publisher data.
 */
public final class Native120SourceFirstAdapter {
    private Native120SourceFirstAdapter() {}

    public interface LiveSelection {
        Selected current();
        /** Must validate issuer/backend signature, entitlement and file ownership. */
        SignedAsset verifiedSignedAsset(Selected exactCurrent);
    }

    /** Publisher byte positions are NOT automatically valid local-file offsets. */
    public interface LocalRangeMap {
        NativeProxyDataSourceFactory.Range map(Object originalDataSpec,
                Selected exactCurrent, SignedAsset approved) throws IOException;

        /**
         * Before any local bytes reach the original host, DataSpec coordinates
         * still describe the publisher resource. After the same class-backed
         * source has delivered positive local bytes, later coordinates are
         * derived from the local extractor's seek map.
         */
        default NativeProxyDataSourceFactory.Range map(Object originalDataSpec,
                Selected exactCurrent, SignedAsset approved,
                boolean localCoordinatesConfirmed) throws IOException {
            return map(originalDataSpec,exactCurrent,approved);
        }
    }

    public static final class Selected {
        public final Object track, album, editionObject, queueItem, period, child, factory;
        /** Exact original Exo source; null only for legacy non-owner fixtures. */
        public final Object source;
        public final long generation;
        public final String trackId, albumId, editionId;

        public Selected(Object track, Object album, Object editionObject,
                Object queueItem, Object period, Object child, Object factory,
                long generation, String trackId, String albumId, String editionId) {
            this(track,album,editionObject,queueItem,period,child,factory,
                    generation,trackId,albumId,editionId,null);
        }

        public Selected(Object track, Object album, Object editionObject,
                Object queueItem, Object period, Object child, Object factory,
                long generation, String trackId, String albumId, String editionId,
                Object source) {
            if (track == null || album == null || editionObject == null
                    || queueItem == null || period == null || child == null
                    || factory == null || generation < 0 || !valid(trackId)
                    || !valid(albumId) || !valid(editionId)) {
                throw new IllegalArgumentException("NATIVE120_EXACT_SELECTION_REQUIRED");
            }
            this.track=track;
            this.album=album;
            this.editionObject=editionObject;
            this.queueItem=queueItem;
            this.period=period;
            this.child=child;
            this.factory=factory;
            this.generation=generation;
            this.trackId=trackId;
            this.albumId=albumId;
            this.editionId=editionId;
            this.source=source;
        }

        public boolean same(Selected other) {
            return other!=null && generation==other.generation
                    && track==other.track && album==other.album
                    && editionObject==other.editionObject
                    && queueItem==other.queueItem && period==other.period
                    && child==other.child && factory==other.factory
                    && source==other.source
                    && trackId.equals(other.trackId)
                    && albumId.equals(other.albumId)
                    && editionId.equals(other.editionId);
        }

        private static boolean valid(String text) {
            if (text==null || text.isEmpty() || text.length()>128
                    || !text.trim().equals(text))return false;
            for (int i=0;i<text.length();i++)
                if (Character.isISOControl(text.charAt(i)))return false;
            return true;
        }
    }

    /** Input from an already VERIFIED signed-asset store, not a raw URL/title. */
    public static final class SignedAsset {
        public final NativeProxyDataSourceFactory.Binding binding;
        public final long bytes, expiresAtMs;
        public final String sha256, mime;

        public SignedAsset(NativeProxyDataSourceFactory.Binding binding,
                long bytes, String sha256, String mime, long expiresAtMs) {
            if (binding==null || bytes<=0 || sha256==null
                    || !sha256.matches("[a-f0-9]{64}") || mime==null
                    || !("audio/mpeg".equals(mime) || "audio/mp4".equals(mime))
                    || expiresAtMs<=0) {
                throw new IllegalArgumentException("NATIVE120_SIGNED_ASSET_REQUIRED");
            }
            this.binding=binding;
            this.bytes=bytes;
            this.sha256=sha256;
            this.mime=mime;
            this.expiresAtMs=expiresAtMs;
        }
    }

    private static Class<?> exact(ClassLoader loader, String name)
            throws ClassNotFoundException {
        return Class.forName(name, false, loader);
    }

    private static Method method(Class<?> type, String name, Class<?>... args)
            throws NoSuchMethodException {
        Method m=type.getMethod(name,args);
        m.setAccessible(true);
        return m;
    }

    /** Reject a lookalike or incompatible SDK before ever creating a Proxy. */
    public static Object create(ClassLoader loader, Object originalFactory,
            Selected expected, LiveSelection scope, LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uri,
            NativeProxyDataSourceFactory.TransferListenerBridge events) {
        if (loader==null || originalFactory==null || expected==null
                || expected.factory!=originalFactory || scope==null
                || ranges==null || uri==null || events==null
                || events==NativeProxyDataSourceFactory.NO_TRANSFER_EVENTS)
            throw new IllegalArgumentException("NATIVE120_DEPENDENCIES_REQUIRED");
        try {
            Class<?> factory=exact(loader,"CC2$a");
            Class<?> source=exact(loader,"CC2");
            Class<?> reader=exact(loader,"vC2");
            Class<?> spec=exact(loader,"UC2");
            Class<?> listener=exact(loader,"VJa");
            Class<?> listenerSource=exact(loader,"fB0");
            if (!factory.isInterface() || !source.isInterface()
                    || !reader.isInterface() || !reader.isAssignableFrom(source)
                    || !factory.isInstance(originalFactory) || !listener.isInterface())
                throw new IllegalArgumentException("NATIVE120_ABI_CLASS_MISMATCH");
            // Signed #120 fB0 is a CLASS, not an interface. The old CC2
            // Proxy cannot be passed into three original VJa callbacks
            // requiring an fB0 object. It would crash during byte transfer
            // or suppress real publisher events. Fail BEFORE constructing
            // a proxy until a signed-ABI-compatible fB0 subclass is supplied.
            // Synthetic JVM fixtures may exercise this scaffold with an
            // interface-only fB0; this is NEVER a production host proof.
            if (!listenerSource.isInterface()
                    || !listenerSource.isAssignableFrom(source))
                throw new IllegalArgumentException(
                        "NATIVE120_CLASS_BACKED_LISTENER_SOURCE_REQUIRED");
            Method make=method(factory,"for");
            Method open=method(source,"if",spec);
            Method read=method(source,"read",byte[].class,int.class,int.class);
            Method close=method(source,"close");
            Method getUri=method(source,"new");
            Class<?> uriType=exact(loader,"android.net.Uri");
            Method addListener=method(source,"else",listener);
            Method eventInitializing=method(listener,"class",
                    source,spec,boolean.class);
            Method eventA=method(listener,"const",
                    listenerSource,spec,boolean.class);
            Method eventB=method(listener,"strictfp",
                    listenerSource,spec,boolean.class);
            Method eventBytes=method(listener,"throw",
                    listenerSource,spec,boolean.class,int.class);
            if (eventInitializing.getReturnType()!=void.class
                    || eventA.getReturnType()!=void.class
                    || eventB.getReturnType()!=void.class
                    || eventBytes.getReturnType()!=void.class)
                throw new IllegalArgumentException("NATIVE120_LISTENER_ABI_MISMATCH");
            if (make.getReturnType()!=source || open.getReturnType()!=long.class
                    || read.getReturnType()!=int.class || close.getReturnType()!=void.class
                    || addListener.getReturnType()!=void.class
                    || getUri.getReturnType()!=uriType)
                throw new IllegalArgumentException("NATIVE120_ABI_METHOD_MISMATCH");
            Method headers=method(source,"for");
            if (!Map.class.isAssignableFrom(headers.getReturnType()))
                throw new IllegalArgumentException("NATIVE120_HEADERS_ABI_MISMATCH");

            // The chosen source is created only inside the FIRST actual open.
            // DeferredSource owns its single pinned choice across seeks/close.
            return NativeDeferredDataSourceFactory.createWithVerifiedSourceSelector(
                    loader,factory,source,spec,originalSpec -> {
                        SignedAsset approved=null;
                        try {
                            Selected now=scope.current();
                            if (expected.same(now)) {
                                approved=scope.verifiedSignedAsset(expected);
                                if (approved!=null && approvedSignedAsset(approved,expected)
                                        && expected.same(scope.current())) {
                                    NativeProxyDataSourceFactory.Range range=
                                            ranges.map(originalSpec,expected,approved);
                                    if (range!=null && range.position<=approved.bytes
                                            && (range.length==-1L
                                                || range.length<=approved.bytes-range.position)
                                            && expected.same(scope.current())) {
                                        SignedAsset pinned=approved;
                                        // The first DataSpec range was already verified.
                                        // Never call a mutable/foreign mapper a second
                                        // time before delivering first decoder bytes:
                                        // two different valid ranges could silently
                                        // read the WRONG part of the local recording.
                                        // A later seek is a NEW request and gets its
                                        // own bounded validation, without switching
                                        // to original after alternate commit.
                                        final Object firstSpec=originalSpec;
                                        final NativeProxyDataSourceFactory.Range firstRange=range;
                                        final boolean[] firstOpen={true};
                                        NativeProxyDataSourceFactory.DataSpecRangeReader
                                                pinnedRanges=request -> {
                                            if (firstOpen[0]) {
                                                firstOpen[0]=false;
                                                if (request!=firstSpec)
                                                    throw new NativeProxyDataSourceFactory
                                                            .IncompatibleLocalDataSpec();
                                                return firstRange;
                                            }
                                            if (!expected.same(scope.current()))
                                                throw new IOException(
                                                        "NATIVE120_SELECTED_SOURCE_SUPERSEDED");
                                            NativeProxyDataSourceFactory.Range updated=
                                                    ranges.map(request,expected,pinned);
                                            if (updated==null || updated.position>pinned.bytes
                                                    || (updated.length!=-1L
                                                        && updated.length>
                                                           pinned.bytes-updated.position))
                                                throw new NativeProxyDataSourceFactory
                                                        .IncompatibleLocalDataSpec();
                                            return updated;
                                        };
                                        Object altFactory=NativeProxyDataSourceFactory.createWithOriginalFallback(
                                                loader,factory,source,spec,originalFactory,
                                                () -> pinnedBinding(scope,expected,pinned),
                                                pinnedRanges,uri,events);
                                        return invoke(make,altFactory);
                                    }
                                }
                            }
                        } catch (IOException | RuntimeException incompatible) {
                            // Before choosing any alternate DataSource, preserve
                            // the original source for a rejected/nonlocal spec.
                        }
                        return invoke(make,originalFactory);
                    });
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("NATIVE120_ABI_NOT_LOADABLE",error);
        }
    }

    private static NativeProxyDataSourceFactory.Binding pinnedBinding(
            LiveSelection live, Selected expected, SignedAsset asset) {
        NativeProxyDataSourceFactory.Binding b=asset.binding;
        return new NativeProxyDataSourceFactory.Binding(b.file,b.generation,
                b.trackId,b.albumId,b.edition,
                () -> expected.same(live.current()) && b.isCurrent()
                        && System.currentTimeMillis()<asset.expiresAtMs);
    }

    /** Signed file + semantic identity check shared with staged fB0 class-backed source. */
    public static boolean approvedSignedAsset(SignedAsset asset, Selected expected) {
        if(asset==null || expected==null)return false;
        NativeProxyDataSourceFactory.Binding b=asset.binding;
        if (b.generation!=expected.generation
                || !expected.trackId.equals(b.trackId)
                || !expected.albumId.equals(b.albumId)
                || !expected.editionId.equals(b.edition) || !b.isCurrent()
                || System.currentTimeMillis()>=asset.expiresAtMs)return false;
        File file=b.file;
        try {
            // Approved CELIKOM assets live in an app-private, atomically
            // published regular file. Reject symbolic links and metadata
            // changes during digest verification: a path alias must not
            // switch the decoder to unapproved bytes.
            BasicFileAttributes before=Files.readAttributes(file.toPath(),
                    BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if (!before.isRegularFile() || before.size()!=asset.bytes
                    || !file.canRead())return false;
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            try (FileInputStream input=new FileInputStream(file)) {
            byte[] buf=new byte[32768];
            int n;
            long total=0;
            while ((n=input.read(buf))!=-1) {
                total+=n;
                if (total>asset.bytes)return false;
                digest.update(buf,0,n);
            }
            if (total!=asset.bytes)return false;
            }
            BasicFileAttributes after=Files.readAttributes(file.toPath(),
                    BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if (!after.isRegularFile() || after.size()!=before.size()
                    || !before.lastModifiedTime().equals(after.lastModifiedTime())
                    || !Objects.equals(before.fileKey(),after.fileKey()))
                return false;
            byte[] hash=digest.digest();
            StringBuilder result=new StringBuilder(64);
            for (byte value:hash)result.append(String.format("%02x", value & 0xff));
            return result.toString().equals(asset.sha256);
        } catch(Exception failure) {
            return false;
        }
    }

    private static Object invoke(Method method,Object receiver) throws Throwable {
        try {
            return method.invoke(receiver);
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }
}
