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
import java.util.Objects;
import java.util.function.LongSupplier;
import javax.net.ssl.HttpsURLConnection;

/**
 * Local, app-private source materialization for an authorized single-player
 * integration. No vendor hooks, player creation, DRM or credentials.
 *
 * The authorized host must supply its real selected queue/Track/Album/source
 * references and independently verified semantic IDs. Merely constructing
 * Selection is not evidence that a third-party host has been identified.
 * The URL is the existing CELIKOM signed, session-bound resource; the
 * CELIKOM server, not this structural client, verifies its token.
 *
 * Run materialize() on a worker, never on a player or decoder callback.
 * Only one completely downloaded, exact-generation asset is published.
 */
public final class NativeAuthorizedLocalAssetStore implements AutoCloseable {
    private static final long MAX_BYTES=64L*1024L*1024L;

    public static final class Selection {
        public final long generation;
        public final String track,album,edition;
        public final long durationMs;
        private final Object session,queueItem,trackRef,albumRef,sourceRef;
        private final String sessionId;
        private final NativeCurrentSourceIdentityWitness original;
        private final NativeCurrentSourceIdentityWitness.SelectedSourceProof proof;
        private Selection(long generation,
                NativeCurrentSourceIdentityWitness original,
                NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
                Object session,String sessionId,Object queueItem,
                Object trackRef,Object albumRef,Object sourceRef,
                String track,String album,String edition,long durationMs) {
            this.generation=generation;
            this.original=original;
            this.proof=proof;
            this.session=session;
            this.sessionId=sessionId;
            this.queueItem=queueItem;
            this.trackRef=trackRef;
            this.albumRef=albumRef;
            this.sourceRef=sourceRef;
            this.track=track;
            this.album=album;
            this.edition=edition;
            this.durationMs=durationMs;
        }

        boolean currentSelectedSource() {
            return original!=null && proof!=null
                    && proof.sameOriginalQueueAndSource(queueItem,sourceRef)
                    && original.stillVerified(proof);
        }
    }

    interface Transport {
        Response open(NativeGrantContract.Grant grant) throws IOException;
    }
    interface Response extends AutoCloseable {
        InputStream body() throws IOException;
        long length();
        String mime();
        String etag();
        @Override void close() throws IOException;
    }
    private static final class Asset {
        final Selection selection;
        final File file;
        final long expires,length,modified;
        final Object fileKey;
        Asset(Selection selection,File file,long expires)
                throws IOException {
            this.selection=selection;
            this.file=file;
            this.expires=expires;
            BasicFileAttributes a=Files.readAttributes(file.toPath(),
                    BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
            if(!a.isRegularFile() || a.size()<=0)
                throw new IOException("ASSET_NOT_REGULAR");
            length=a.size();
            modified=a.lastModifiedTime().toMillis();
            fileKey=a.fileKey();
        }
        boolean unchanged() {
            try {
                BasicFileAttributes a=Files.readAttributes(file.toPath(),
                        BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
                return a.isRegularFile() && a.size()==length
                        && a.lastModifiedTime().toMillis()==modified
                        && Objects.equals(a.fileKey(),fileKey);
            } catch(IOException | RuntimeException unavailable) {
                return false;
            }
        }
    }

    private final File root;
    private final String origin;
    private final LongSupplier clock;
    private final Transport transport;
    // Serialize all stores sharing the app-private source root, including
    // remote service processes. A second store must never delete the live
    // first store's file while purging crash leftovers on startup.
    private final FileChannel rootLockChannel;
    private final FileLock rootLock;
    private long generation;
    private Selection current;
    private Selection inFlight;
    private Asset ready;
    private boolean closed;

    public NativeAuthorizedLocalAssetStore(File appPrivateCache,String origin,
            LongSupplier unixClock) throws IOException {
        this(appPrivateCache,origin,unixClock,
                NativeAuthorizedLocalAssetStore::https);
    }

    // Package-private transport injection is for deterministic JVM tests.
    NativeAuthorizedLocalAssetStore(File appPrivateCache,String origin,
            LongSupplier unixClock,Transport transport) throws IOException {
        if(appPrivateCache==null || origin==null || unixClock==null
                || transport==null)throw new IllegalArgumentException("ASSET_CONFIG");
        File privateRoot=appPrivateCache.getCanonicalFile();
        if(!privateRoot.isDirectory() && !privateRoot.mkdirs())
            throw new IOException("ASSET_DIRECTORY_UNAVAILABLE");
        if(!privateRoot.isDirectory() || !privateRoot.canWrite())
            throw new IOException("ASSET_DIRECTORY_UNAVAILABLE");
        // Use an isolated subdirectory under a real app-private cache.
        root=new File(privateRoot,"authorized-source");
        if(!root.isDirectory() && !root.mkdir())
            throw new IOException("ASSET_DIRECTORY_UNAVAILABLE");
        if(!root.equals(root.getCanonicalFile())
                || Files.isSymbolicLink(root.toPath()))
            throw new IOException("ASSET_DIRECTORY_REDIRECT");
        FileChannel channel=null;
        FileLock acquired=null;
        try {
            // FileLock is an OS-visible exclusive lease; unlike a static
            // in-process set it also protects against Android :remote
            // processes using the same signed audio directory.
            channel=FileChannel.open(new File(root,".celikom-store.lock").toPath(),
                    StandardOpenOption.CREATE,StandardOpenOption.WRITE,
                    LinkOption.NOFOLLOW_LINKS);
            acquired=channel.tryLock();
            if(acquired==null)throw new IOException("ASSET_STORE_ALREADY_ACTIVE");
            purgeOrphanSourceFiles(root);
        } catch(IOException | OverlappingFileLockException failure) {
            if(acquired!=null)try {acquired.release();}catch(IOException ignored){}
            if(channel!=null)try {channel.close();}catch(IOException ignored){}
            throw new IOException("ASSET_STORE_STARTUP_UNAVAILABLE",failure);
        } catch(RuntimeException failure) {
            if(acquired!=null)try {acquired.release();}catch(IOException ignored){}
            if(channel!=null)try {channel.close();}catch(IOException ignored){}
            throw failure;
        }
        rootLockChannel=channel;
        rootLock=acquired;
        this.origin=origin;
        clock=unixClock;
        this.transport=transport;
    }

    /**
     * A process crash cannot call invalidate()/close(), leaving .part and
     * sealed .ready files behind. This directory is reserved exclusively
     * for this cache, so delete ONLY our recognized generated source names
     * under a held cross-process lock. Never follow symlinks or delete
     * arbitrary neighboring files.
     */
    private static void purgeOrphanSourceFiles(File root) throws IOException {
        File[] entries=root.listFiles();
        if(entries==null)throw new IOException("ASSET_ORPHAN_SCAN_FAILED");
        for(File entry:entries) {
            String name=entry.getName();
            if(name.startsWith("source-")
                    && (name.endsWith(".part")
                        || name.endsWith(".part.ready")))
                Files.deleteIfExists(entry.toPath());
        }
    }

    /**
     * Exact selected publisher queue->composite evidence is required before
     * the authorized owner-signed file can even be considered. Independent
     * original TrackId/AlbumId/edition semantic attestation is STILL a
     * separate upstream requirement. This must not derive IDs from a title.
     */
    public synchronized Selection selectVerified(
            NativeCurrentSourceIdentityWitness original,
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
            Object session,String sessionId,Object queueItem,
            Object trackRef,Object albumRef,Object sourceRef,String track,
            String album,String edition,long durationMs) {
        if(closed)throw new IllegalStateException("ASSET_STORE_CLOSED");
        // A re-observed *identical* selected original (e.g. pause/resume,
        // queue getter or restored foreground) must not delete the already
        // verified local file and interrupt an existing decoder read.
        // Match ALL publisher references, semantic IDs, session and epoch.
        // A new native setter/Next has a different proof generation/revision.
        if(current!=null && original!=null && proof!=null
                && current.original==original
                && current.proof.sameOriginalSelection(proof)
                && original.stillVerified(proof)
                && current.currentSelectedSource()
                && current.session==session
                && current.sessionId.equals(sessionId)
                && current.queueItem==queueItem
                && current.trackRef==trackRef
                && current.albumRef==albumRef
                && current.sourceRef==sourceRef
                && current.track.equals(track)
                && current.album.equals(album)
                && current.edition.equals(edition)
                && current.durationMs==durationMs) {
            // Stable Pause/Resume must retain the current approved file.
            // But a signed asset whose grant expired (or whose file became
            // invalid) is NOT playable and must not permanently block a
            // new grant for the same still-selected native Track/Album.
            // Fresh selection advances the generation; existing DataSource
            // bindings remain revoked even after a renewed file arrives.
            if(ready==null || live(ready))return current;
        }
        boolean verified=original!=null && proof!=null
                && proof.sameOriginalQueueAndSource(queueItem,sourceRef)
                && original.stillVerified(proof)
                && session!=null && sessionId!=null
                && sessionId.matches("[1-9][0-9]{0,17}")
                && queueItem!=null && trackRef!=null && albumRef!=null
                && sourceRef!=null && NativeGrantContract.isExactTrackId(track)
                && exact(album) && exact(edition) && durationMs>0
                && durationMs<=86_400_000L;
        if(!verified) {
            // A rejected prefetch or incomplete identity observer is NOT a
            // verified queue transition. Never delete an already current
            // signed asset merely because an unrelated proposal is invalid.
            // Genuine Next already revokes it through the original witness;
            // clear that stale asset when this path notices the transition.
            if(current!=null && !current.currentSelectedSource())
                invalidateLocked();
            return null;
        }
        // A DIFFERENT VERIFIED selection (including a changed semantic
        // edition) is the only selection proposal that can replace an
        // otherwise live asset. Explicit invalidate()/close() still revoke.
        invalidateLocked();
        current=new Selection(generation,original,proof,
                session,sessionId,queueItem,trackRef,albumRef,
                sourceRef,track,album,edition,durationMs);
        return current;
    }

    /** Stop/logout must call invalidate; no new asset survives that boundary. */
    public synchronized void invalidate() {
        invalidateLocked();
    }

    private void invalidateLocked() {
        if(generation==Long.MAX_VALUE)
            throw new IllegalStateException("ASSET_GENERATION_EXHAUSTED");
        generation++;
        current=null;
        inFlight=null;
        Asset old=ready;
        ready=null;
        if(old!=null)delete(old.file);
    }

    private static boolean exact(String s) {
        if(s==null || s.isEmpty() || s.length()>128 || !s.equals(s.trim())
                || s.startsWith("CELIKOM_BETA_"))return false;
        for(int i=0;i<s.length();i++)
            if(Character.isISOControl(s.charAt(i)))return false;
        return true;
    }

    private boolean accepts(Selection s,NativeGrantContract.Grant grant) {
        return !closed && s!=null && current==s
                && s.currentSelectedSource()
                && NativeGrantContract.isAcceptable(grant,s.track,s.album,
                        s.edition,s.durationMs,origin,clock.getAsLong())
                && hasSessionTicket(grant.audioUrl,s.sessionId);
    }

    private static boolean hasSessionTicket(String url,String expectedSession) {
        try {
            for(String part:URI.create(url).getRawQuery().split("&"))
                if(part.equals("sid="+expectedSession))return true;
        } catch(RuntimeException ignored) {}
        return false;
    }

    /**
     * Fetch the whole authorized response to a unique partial file and commit
     * only after exact length, MIME, current generation and grant revalidation.
     * There is no global title/path lookup, stale cache reuse or partial audio.
     */
    public boolean materialize(Selection selection,NativeGrantContract.Grant grant)
            throws IOException {
        synchronized(this) {
            if(!accepts(selection,grant) || ready!=null || inFlight!=null)
                return false;
            inFlight=selection;
        }
        File partial=null,complete=null;
        boolean published=false;
        try {
            partial=File.createTempFile("source-",".part",root);
            complete=new File(root,partial.getName()+".ready");
            MessageDigest digest;
            try {digest=MessageDigest.getInstance("SHA-256");}
            catch(java.security.NoSuchAlgorithmException impossible) {
                throw new IOException("ASSET_DIGEST_UNAVAILABLE");
            }
            long total=0,expected;
            byte[] expectedDigest;
            try(Response response=transport.open(grant)) {
                if(response==null)throw new IOException("ASSET_RESPONSE_MISSING");
                expected=response.length();
                if(expected<=0 || expected>MAX_BYTES
                        || !grant.mimeType.equals(response.mime()))
                    throw new IOException("ASSET_RESPONSE_INVALID");
                // AudioController.php serves an authenticated strong ETag
                // of "sha256-version". Require the approved version and
                // verify all downloaded bytes against the catalog digest.
                expectedDigest=etagDigest(response.etag(),grant.version);
                try(InputStream input=response.body();
                        FileOutputStream output=new FileOutputStream(partial)) {
                    if(input==null)throw new IOException("ASSET_BODY_MISSING");
                    byte[] buffer=new byte[32768];
                    for(;;) {
                        synchronized(this) {
                            if(!accepts(selection,grant))return false;
                        }
                        int n=input.read(buffer);
                        if(n==-1)break;
                        if(n<=0 || n>expected-total)
                            throw new IOException("ASSET_LENGTH_MISMATCH");
                        output.write(buffer,0,n);
                        digest.update(buffer,0,n);
                        total+=n;
                    }
                    if(total!=expected)throw new IOException("ASSET_TRUNCATED");
                    output.getFD().sync();
                }
            }
            if(!MessageDigest.isEqual(expectedDigest,digest.digest()))
                throw new IOException("ASSET_DIGEST_MISMATCH");
            synchronized(this) {
                if(!accepts(selection,grant) || inFlight!=selection || ready!=null)
                    return false;
                Files.move(partial.toPath(),complete.toPath(),
                        StandardCopyOption.ATOMIC_MOVE);
                if(!complete.setReadOnly())throw new IOException("ASSET_NOT_SEALED");
                Asset asset=new Asset(selection,complete,grant.expiresAtMs);
                if(asset.length!=expected)throw new IOException("ASSET_LENGTH_MISMATCH");
                ready=asset;
                published=true;
                return true;
            }
        } finally {
            delete(partial);
            if(!published)delete(complete);
            synchronized(this) {
                if(inFlight==selection)inFlight=null;
            }
        }
    }

    /**
     * A caller may obtain a file only for all exact original references.
     * Queue equality, title equality and even the same numeric IDs are
     * insufficient to borrow another source's local asset.
     */
    public synchronized NativeProxyDataSourceFactory.Binding binding(
            Selection selection,Object session,Object queueItem,Object trackRef,
            Object albumRef,Object sourceRef) {
        Asset asset=ready;
        if(asset==null || selection==null || asset.selection!=selection
                || selection.session!=session || selection.queueItem!=queueItem
                || selection.trackRef!=trackRef || selection.albumRef!=albumRef
                || selection.sourceRef!=sourceRef || !live(asset))return null;
        return new NativeProxyDataSourceFactory.Binding(asset.file,
                selection.generation,selection.track,selection.album,selection.edition,
                () -> isLive(asset));
    }

    private synchronized boolean isLive(Asset asset) {
        return live(asset);
    }

    private boolean live(Asset asset) {
        long now=clock.getAsLong();
        return !closed && asset!=null && ready==asset
                && current==asset.selection
                && asset.selection.currentSelectedSource()
                && now>=0 && now<asset.expires
                && asset.unchanged();
    }

    @Override public synchronized void close() {
        if(closed)return;
        try {
            invalidateLocked();
        } finally {
            closed=true;
            try {rootLock.release();}catch(IOException ignored){}
            try {rootLockChannel.close();}catch(IOException ignored){}
        }
    }

    private static void delete(File f) {
        if(f==null)return;
        try {Files.deleteIfExists(f.toPath());}
        catch(IOException | RuntimeException ignored) {}
    }

    private static byte[] etagDigest(String etag,long version) throws IOException {
        if(etag==null || !etag.matches("\"[a-f0-9]{64}-"+version+"\""))
            throw new IOException("ASSET_ETAG_VERSION_MISMATCH");
        byte[] bytes=new byte[32];
        for(int i=0;i<bytes.length;i++)
            bytes[i]=(byte)Integer.parseInt(etag.substring(1+i*2,3+i*2),16);
        return bytes;
    }

    private static Response https(NativeGrantContract.Grant grant) throws IOException {
        final HttpsURLConnection conn;
        try {
            conn=(HttpsURLConnection)URI.create(grant.audioUrl).toURL().openConnection();
        } catch(RuntimeException | IOException failure) {
            throw new IOException("ASSET_CONNECTION_FAILED");
        }
        try {
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept-Encoding","identity");
            conn.setUseCaches(false);
            if(conn.getResponseCode()!=200)
                throw new IOException("ASSET_FULL_RESPONSE_REQUIRED");
            String encoding=conn.getContentEncoding();
            if(encoding!=null && !"identity".equalsIgnoreCase(encoding))
                throw new IOException("ASSET_ENCODING_UNSUPPORTED");
            final long length=conn.getContentLengthLong();
            final String etag=conn.getHeaderField("ETag");
            final String contentType=conn.getContentType();
            final String mime=contentType==null?"":contentType.split(";",2)[0].trim();
            return new Response() {
                @Override public InputStream body() throws IOException {
                    try {return conn.getInputStream();}
                    catch(IOException failure) {throw new IOException("ASSET_BODY_FAILED");}
                }
                @Override public long length() {return length;}
                @Override public String mime() {return mime;}
                @Override public String etag() {return etag;}
                @Override public void close() {conn.disconnect();}
            };
        } catch(RuntimeException | IOException failure) {
            conn.disconnect();
            throw new IOException("ASSET_FULL_RESPONSE_UNAVAILABLE");
        }
    }
}
