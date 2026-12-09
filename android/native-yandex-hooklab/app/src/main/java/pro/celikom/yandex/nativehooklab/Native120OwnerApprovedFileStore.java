package pro.celikom.yandex.nativehooklab;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.function.LongSupplier;
import javax.net.ssl.HttpsURLConnection;

/**
 * #120 owner-only, single-current-generation signed MPEG file materialization.
 *
 * The issuer-proven CURRENT Selected (including original edition/queue/child/
 * factory references and semantic IDs) MUST be supplied by an authorized host.
 * Neither a warm trackId grant, a title, nor a synthetic selected object alone
 * proves publisher identity. Never call download() on a player/decoder thread.
 *
 * No hooks, DRM, publisher code, audio player or signing modifications here.
 * No global file lookup and no upgrade of a source after its first open.
 */
public final class Native120OwnerApprovedFileStore implements AutoCloseable {
    private static final long MAX_BYTES=64L*1024L*1024L;

    public interface Transport {
        Response open(NativeGrantContract.Grant approved) throws IOException;
    }
    public interface Response extends AutoCloseable {
        InputStream body() throws IOException;
        long length();
        String mime();
        String etag();
        @Override void close() throws IOException;
    }
    /** Callback invoked only after the complete file has been published and verified. */
    public interface DownloadReadyListener {
        void onDownloadReady();
    }

    private static final class Ready {
        final Native120SourceFirstAdapter.Selected expected;
        final Native120SourceFirstAdapter.LiveSelection liveSelection;
        final File file;
        final String hash;
        final long length,expires,modified;
        final Object fileKey;
        Ready(Native120SourceFirstAdapter.Selected selected,
                Native120SourceFirstAdapter.LiveSelection live,File source,
                long expiry,String sha) throws IOException {
            expected=selected;liveSelection=live;file=source;expires=expiry;hash=sha;
            BasicFileAttributes a=Files.readAttributes(source.toPath(),
                    BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if(!a.isRegularFile() || a.size()<1 || a.size()>MAX_BYTES)
                throw new IOException("NATIVE120_ASSET_NOT_REGULAR");
            length=a.size();modified=a.lastModifiedTime().toMillis();
            fileKey=a.fileKey();
        }
        boolean unchanged() {
            try {
                BasicFileAttributes a=Files.readAttributes(file.toPath(),
                        BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
                return a.isRegularFile() && a.size()==length
                        && a.lastModifiedTime().toMillis()==modified
                        && Objects.equals(a.fileKey(),fileKey) && file.canRead();
            } catch(IOException | RuntimeException unavailable) {
                return false;
            }
        }
    }

    private final File root;
    private final String origin;
    private final LongSupplier unixClock;
    private final Transport transport;
    private final FileChannel leaseChannel;
    private final FileLock lease;
    private Ready ready;
    private Native120SourceFirstAdapter.Selected downloading;
    private Native120SourceFirstAdapter.LiveSelection downloadingLive;
    // A selected original source may be invalidated and RESELECTED using the
    // same Java references. Source identity is not a unique download attempt.
    // Pin a separate nonce so a canceled network call cannot steal the new
    // generation's in-flight slot or publish its old response.
    private Object downloadingAttempt;
    private boolean closed;

    public Native120OwnerApprovedFileStore(
            File appPrivateCache,String trustedOrigin,LongSupplier clock)
            throws IOException {
        this(appPrivateCache,trustedOrigin,clock,
                Native120OwnerApprovedFileStore::https);
    }

    // Package-private only for deterministic tests; never a runtime host API.
    Native120OwnerApprovedFileStore(
            File appPrivateCache,String trustedOrigin,LongSupplier clock,
            Transport source) throws IOException {
        if(appPrivateCache==null || trustedOrigin==null || clock==null
                || source==null)
            throw new IllegalArgumentException("NATIVE120_OWNER_FILE_CONFIG_REQUIRED");
        File cache=appPrivateCache.getCanonicalFile();
        if(!cache.isDirectory() && !cache.mkdirs())
            throw new IOException("NATIVE120_APP_PRIVATE_CACHE_MISSING");
        if(!cache.isDirectory() || !cache.canWrite())
            throw new IOException("NATIVE120_APP_PRIVATE_CACHE_INVALID");
        root=new File(cache,"native120-owner-approved");
        if(!root.isDirectory() && !root.mkdir())
            throw new IOException("NATIVE120_OWNER_CACHE_UNAVAILABLE");
        if(!root.equals(root.getCanonicalFile())
                || Files.isSymbolicLink(root.toPath()))
            throw new IOException("NATIVE120_CACHE_REDIRECT");
        FileChannel channel=null;
        FileLock acquired=null;
        try {
            channel=FileChannel.open(
                    new File(root,".owner.lock").toPath(),
                    StandardOpenOption.CREATE,StandardOpenOption.WRITE,
                    LinkOption.NOFOLLOW_LINKS);
            acquired=channel.tryLock();
            if(acquired==null)
                throw new IOException("NATIVE120_CACHE_ALREADY_LEASED");
            // Clean ONLY our temporary files while holding a process-wide
            // exclusive lease; never delete unrelated app-private data.
            File[] files=root.listFiles();
            if(files==null)throw new IOException("NATIVE120_CACHE_SCAN_FAILED");
            for(File f:files) {
                String name=f.getName();
                if(name.startsWith("source-")
                        && (name.endsWith(".part") || name.endsWith(".part.ready")))
                    Files.deleteIfExists(f.toPath());
            }
        } catch(IOException | OverlappingFileLockException failure) {
            if(acquired!=null)try{acquired.release();}catch(IOException ignored){}
            if(channel!=null)try{channel.close();}catch(IOException ignored){}
            throw new IOException("NATIVE120_CACHE_LEASE_UNAVAILABLE",failure);
        }
        leaseChannel=channel;lease=acquired;
        origin=trustedOrigin;unixClock=clock;transport=source;
    }

    private static boolean current(Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.LiveSelection live) {
        try {
            return selected!=null && live!=null && selected.same(live.current());
        } catch(RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean authenticatedSid(String url,String sid) {
        if(sid==null || !sid.matches("[1-9][0-9]{0,17}") || url==null)return false;
        try {
            String query=URI.create(url).getRawQuery();
            if(query==null)return false;
            for(String part:query.split("&",-1))
                if(part.equals("sid="+sid))return true;
        } catch(RuntimeException ignored) {}
        return false;
    }

    private static boolean publisherIssuerScope(Native120SourceFirstAdapter.Selected s) {
        return s!=null && NativeGrantContract.isExactTrackId(s.trackId)
                && validIssuer(s.albumId) && validIssuer(s.editionId);
    }
    private static boolean validIssuer(String value) {
        return value!=null && !value.isEmpty()
                && !value.startsWith("BETA_")
                && !value.startsWith("CELIKOM_BETA_");
    }

    /**
     * Module and host-linked source-first classes may live in distinct
     * loaders. The proof class and method names are exact; the method checks
     * every object reference, setter generation and all signed grant fields.
     */
    private static boolean ownerGrantScopeMatches(
            Native120SourceFirstAdapter.Selected selected,
            NativeGrantContract.Grant grant,long assetDurationMs) {
        if(selected==null || selected.editionObject==null)return false;
        if(selected.editionObject instanceof NativeGrantContract.OwnerGrantSourceBinding) {
            return ((NativeGrantContract.OwnerGrantSourceBinding)selected.editionObject)
                .matches(selected.track,selected.album,selected.source,selected.generation,
                    selected.trackId,selected.albumId,selected.editionId,assetDurationMs,grant);
        }
        if(!"pro.celikom.a1exitwitness.NativeEarlySourceLifecycleBridge$OwnerGrantSource"
                .equals(selected.editionObject.getClass().getName()))return false;
        try {
            java.lang.reflect.Method method=selected.editionObject.getClass().getDeclaredMethod(
                "matches",Object.class,Object.class,Object.class,long.class,
                String.class,String.class,String.class,long.class,Object.class);
            method.setAccessible(true);
            return Boolean.TRUE.equals(method.invoke(selected.editionObject,
                selected.track,selected.album,selected.source,selected.generation,
                selected.trackId,selected.albumId,selected.editionId,assetDurationMs,grant));
        } catch(Throwable unavailable) {
            return false;
        }
    }

    private boolean accepts(
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.LiveSelection live,
            NativeGrantContract.Grant grant,long expectedDurationMs,
            String ownerSessionId) {
        if(closed || !current(selected,live) || grant==null
                || !"audio/mpeg".equals(grant.mimeType)
                || !authenticatedSid(grant.audioUrl,ownerSessionId))return false;
        long now=unixClock.getAsLong();
        if(expectedDurationMs==grant.durationMs
                && ownerGrantScopeMatches(selected,grant,expectedDurationMs)
                && NativeGrantContract.isOwnerGrantAcceptable(
                    grant,selected.trackId,origin,now))
            return true;
        return publisherIssuerScope(selected)
                && NativeGrantContract.isAcceptable(grant,selected.trackId,
                    selected.albumId,selected.editionId,expectedDurationMs,origin,now);
    }

    private static String hashFromEtag(String etag,long version) throws IOException {
        if(etag==null || !etag.matches("\"[a-f0-9]{64}-"+version+"\""))
            throw new IOException("NATIVE120_OWNER_ETAG_NOT_SIGNED");
        return etag.substring(1,65);
    }

    private static String hex(byte[] digest) {
        StringBuilder chars=new StringBuilder(64);
        for(byte b:digest)
            chars.append(Character.forDigit((b>>>4)&15,16))
                .append(Character.forDigit(b&15,16));
        return chars.toString();
    }

    /**
     * A worker-only materialization after original issuer semantic identity
     * AND CELIKOM owner entitlement have been independently confirmed.
     * Retains exactly one complete, digest-checked current local file.
     */
    public boolean download(
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.LiveSelection live,
            NativeGrantContract.Grant signedGrant,long expectedDurationMs,
            String ownerSessionId) throws IOException {
        final Object attempt=new Object();
        synchronized(this) {
            if(!accepts(selected,live,signedGrant,
                    expectedDurationMs,ownerSessionId)
                    || downloadingAttempt!=null)return false;
            if(ready!=null) {
                if(live(ready))return false;
                // The old publisher selection may STILL be exact while a
                // previous short-lived owner ticket has expired. Clear only
                // the DEAD asset before accepting a new independently
                // approved grant; no previously issued cursor is revived.
                Ready expired=ready;
                ready=null;
                delete(expired.file);
            }
            downloading=selected;downloadingLive=live;
            downloadingAttempt=attempt;
        }
        File partial=null,complete=null;
        boolean published=false;
        try {
            partial=File.createTempFile("source-",".part",root);
            complete=new File(root,partial.getName()+".ready");
            MessageDigest digest;
            try {digest=MessageDigest.getInstance("SHA-256");}
            catch(NoSuchAlgorithmException failure) {
                throw new IOException("NATIVE120_DIGEST_UNAVAILABLE",failure);
            }
            long expected,total=0;
            String expectedHash;
            try(Response response=transport.open(signedGrant)) {
                if(response==null)
                    throw new IOException("NATIVE120_OWNER_RESPONSE_MISSING");
                expected=response.length();
                if(expected<=0 || expected>MAX_BYTES
                        || !"audio/mpeg".equals(response.mime()))
                    throw new IOException("NATIVE120_OWNER_RESPONSE_INVALID");
                expectedHash=hashFromEtag(response.etag(),signedGrant.version);
                try(InputStream input=response.body();
                        FileOutputStream output=new FileOutputStream(partial)) {
                    if(input==null)
                        throw new IOException("NATIVE120_OWNER_BODY_MISSING");
                    byte[] buffer=new byte[32768];
                    for(;;) {
                        synchronized(this) {
                            if(!accepts(selected,live,signedGrant,
                                    expectedDurationMs,ownerSessionId)
                                    || downloadingAttempt!=attempt
                                    || downloading!=selected
                                    || downloadingLive!=live)
                                return false;
                        }
                        int n=input.read(buffer);
                        if(n==-1)break;
                        if(n<=0 || n>expected-total)
                            throw new IOException("NATIVE120_OWNER_LENGTH_MISMATCH");
                        output.write(buffer,0,n);
                        digest.update(buffer,0,n);
                        total+=n;
                    }
                    if(total!=expected)
                        throw new IOException("NATIVE120_OWNER_INCOMPLETE");
                    output.getFD().sync();
                }
            }
            if(!expectedHash.equals(hex(digest.digest())))
                throw new IOException("NATIVE120_OWNER_SHA256_MISMATCH");
            synchronized(this) {
                if(!accepts(selected,live,signedGrant,
                        expectedDurationMs,ownerSessionId)
                        || downloadingAttempt!=attempt
                        || downloading!=selected || downloadingLive!=live
                        || ready!=null)return false;
                Files.move(partial.toPath(),complete.toPath(),
                        StandardCopyOption.ATOMIC_MOVE);
                if(!complete.setReadOnly())
                    throw new IOException("NATIVE120_OWNER_FILE_NOT_SEALED");
                ready=new Ready(selected,live,complete,
                        signedGrant.expiresAtMs,expectedHash);
                published=true;
                if(live instanceof DownloadReadyListener) {
                    try { ((DownloadReadyListener)live).onDownloadReady(); }
                    catch(RuntimeException ignored) {}
                }
                return true;
            }
        } finally {
            delete(partial);
            if(!published)delete(complete);
            synchronized(this) {
                if(downloadingAttempt==attempt) {
                    downloadingAttempt=null;
                    downloading=null;downloadingLive=null;
                }
            }
        }
    }

    /**
     * Source-first bridge for the EXISTING #120 deferred Factory:
     * original issuer proof owns current(), this store owns local file
     * admission. The bridge can be created BEFORE download completes.
     * No new identity is inferred here: the original/issuer caller MUST
     * independently attest the same selected queue/source/edition.
     */
    public Native120SourceFirstAdapter.LiveSelection asDeferredSourceView(
            Native120SourceFirstAdapter.LiveSelection originalIssuer) {
        if(originalIssuer==null)
            throw new IllegalArgumentException("NATIVE120_ISSUER_SCOPE_REQUIRED");
        return new Native120SourceFirstAdapter.LiveSelection() {
            @Override public Native120SourceFirstAdapter.Selected current() {
                try {
                    return originalIssuer.current();
                } catch(RuntimeException unavailable) {
                    return null;
                }
            }

            @Override public Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
                    Native120SourceFirstAdapter.Selected expected) {
                Native120SourceFirstAdapter.Selected source=current();
                if(expected==null || source==null
                        || !expected.same(source))return null;
                return Native120OwnerApprovedFileStore.this
                        .verifiedSignedAsset(expected);
            }
        };
    }

    /** Package-safe first-open resolver; never upgrades after first open. */
    public synchronized Native120SourceFirstAdapter.SignedAsset verifiedSignedAsset(
            Native120SourceFirstAdapter.Selected selected) {
        Ready r=ready;
        if(!live(r) || selected!=r.expected
                || !selected.same(r.expected))return null;
        NativeProxyDataSourceFactory.Binding b=
                new NativeProxyDataSourceFactory.Binding(
                    r.file,r.expected.generation,r.expected.trackId,
                    r.expected.albumId,r.expected.editionId,()->isLive(r));
        return new Native120SourceFirstAdapter.SignedAsset(
                b,r.length,r.hash,"audio/mpeg",r.expires);
    }

    private synchronized boolean isLive(Ready r) {
        return live(r);
    }
    private boolean live(Ready r) {
        long now=unixClock.getAsLong();
        return !closed && r!=null && ready==r
                && now>=0 && now<r.expires
                && current(r.expected,r.liveSelection)
                && r.unchanged();
    }

    /** Stop/logout/Next must invalidate; old readers also recheck binding. */
    public synchronized void invalidate() {
        downloadingAttempt=null;
        downloading=null;downloadingLive=null;
        Ready old=ready;ready=null;
        if(old!=null)delete(old.file);
    }

    @Override public synchronized void close() {
        if(closed)return;
        try {
            invalidate();
        } finally {
            closed=true;
            try {lease.release();}catch(IOException ignored){}
            try {leaseChannel.close();}catch(IOException ignored){}
        }
    }

    private static void delete(File f) {
        if(f==null)return;
        try {Files.deleteIfExists(f.toPath());}
        catch(IOException | RuntimeException ignored) { }
    }

    private static Response https(NativeGrantContract.Grant grant)
            throws IOException {
        HttpsURLConnection conn;
        try {
            conn=(HttpsURLConnection)URI.create(grant.audioUrl)
                    .toURL().openConnection();
        } catch(RuntimeException | IOException failure) {
            throw new IOException("NATIVE120_OWNER_CONNECT_FAILED",failure);
        }
        try {
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept-Encoding","identity");
            conn.setUseCaches(false);
            if(conn.getResponseCode()!=200)
                throw new IOException("NATIVE120_OWNER_FULL_RESPONSE_REQUIRED");
            String encoding=conn.getContentEncoding();
            if(encoding!=null && !"identity".equalsIgnoreCase(encoding))
                throw new IOException("NATIVE120_OWNER_ENCODING_INVALID");
            final long size=conn.getContentLengthLong();
            final String etag=conn.getHeaderField("ETag");
            final String mime=conn.getContentType()==null?""
                    :conn.getContentType().split(";",2)[0].trim();
            return new Response() {
                @Override public InputStream body() throws IOException {
                    return conn.getInputStream();
                }
                @Override public long length() {return size;}
                @Override public String mime() {return mime;}
                @Override public String etag() {return etag;}
                @Override public void close() {conn.disconnect();}
            };
        } catch(IOException | RuntimeException failure) {
            conn.disconnect();
            throw new IOException("NATIVE120_OWNER_RESPONSE_FAILED",failure);
        }
    }
}
