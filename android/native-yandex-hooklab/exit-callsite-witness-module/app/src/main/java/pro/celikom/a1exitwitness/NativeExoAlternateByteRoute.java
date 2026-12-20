package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;

/**
 * Actual alternate encoded-byte transport for ONE original Exo DataSource
 * instance. There is no CELIKOM MediaPlayer, AudioTrack or playback clock.
 *
 * The owner-consented limited BETA path in NativeEarlySourceLifecycleBridge
 * can issue an ALTERNATE decision for its exact allowlisted source lineage.
 * This route proves byte-source ownership only; it does NOT prove that the
 * armed DataSource is the one consumed by the currently selected renderer.
 *
 * The existing native Exo open/read/close hooks may delegate here only when
 * this precise source has been armed BEFORE its very first open. Never mix
 * original and alternative byte streams within a committed DataSource.
 */
final class NativeExoAlternateByteRoute {
    interface Cursor {
        long open(long start) throws IOException;
        int read(byte[] out,int offset,int length) throws IOException;
        void close();
    }
    interface CursorFactory {
        Cursor create(String url,String expectedMime);
    }

    /**
     * Generic routes remain bounded by their DataSpec length. The one-owner
     * 2010 trial deliberately treats the publisher's finite length as belonging
     * to a different encoded file: its zero-offset ALT open uses the complete
     * signed owner resource and returns that resource's actual length. Later
     * ranges on the committed source are still bounded and ALT-only.
     */
    private static final class BoundedCursor implements Cursor {
        private final Cursor delegate;
        private final long requestedLength;
        private final boolean fullFirstOpenRequired;
        private long remaining=-1;
        BoundedCursor(Cursor delegate,long requestedLength,
                boolean fullFirstOpenRequired) {
            if(delegate==null || requestedLength<-1)
                throw new IllegalArgumentException("alternate_range_invalid");
            this.delegate=delegate;
            this.requestedLength=requestedLength;
            this.fullFirstOpenRequired=fullFirstOpenRequired;
        }
        @Override public long open(long start) throws IOException {
            long available=delegate.open(start);
            if(available<0)throw new IOException("alternate_unknown_source_length");
            // Generic routes preserve the publisher's finite DataSpec bound.
            // The one-owner 2010 route passes LENGTH_UNSET for its full-resource
            // start, because the publisher length belongs to a different MP3.
            if(fullFirstOpenRequired && (start!=0 || requestedLength<=0
                    || available>requestedLength))
                throw new IOException("alternate_first_open_would_truncate");
            remaining=requestedLength<0 ? available
                : Math.min(requestedLength,available);
            return remaining;
        }
        @Override public synchronized int read(byte[] out,int offset,int size)
                throws IOException {
            if(out==null)throw new NullPointerException("buffer");
            if(offset<0 || size<0 || offset>out.length-size)
                throw new IndexOutOfBoundsException("buffer_range");
            if(remaining<0)throw new IOException("alternate_not_open");
            if(size==0)return 0;
            if(remaining==0)return -1;
            int request=(int)Math.min((long)size,remaining);
            int read=delegate.read(out,offset,request);
            if(read<=0 || read>request)
                throw new IOException("alternate_range_premature_eof_or_invalid_read");
            remaining-=read;
            return read;
        }
        @Override public void close() {
            delegate.close();
        }
    }

    private static final Pattern CONTENT_RANGE=
        Pattern.compile("bytes ([0-9]+)-([0-9]+)/([0-9]+)");
    static final class HttpsCursor implements Cursor {
        private final String signedUrl,expectedMime;
        private HttpsURLConnection connection;
        private volatile InputStream stream;
        private long bytesRemaining;
        HttpsCursor(String signedUrl,String expectedMime) {
            this.signedUrl=signedUrl;
            this.expectedMime=expectedMime;
        }
        public long open(long start) throws IOException {
            if(start<0)throw new IOException("invalid_range");
            try {
                URL url=new URL(signedUrl);
                HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
                connection=c;
                c.setConnectTimeout(5000);
                c.setReadTimeout(9000);
                c.setInstanceFollowRedirects(false);
                c.setUseCaches(false);
                c.setRequestProperty("Accept",expectedMime);
                c.setRequestProperty("Range","bytes="+start+"-");
                int status=c.getResponseCode();
                if(status!=206)
                    throw new IOException("alternate_range_response_required");
                if(!expectedMime.equals(c.getContentType()))
                    throw new IOException("alternate_mime_mismatch");
                String range=c.getHeaderField("Content-Range");
                Matcher m=CONTENT_RANGE.matcher(range==null?"":range);
                if(!m.matches())throw new IOException("alternate_range_missing");
                long first=Long.parseLong(m.group(1));
                long last=Long.parseLong(m.group(2));
                long total=Long.parseLong(m.group(3));
                // An open-ended Range must cover the whole requested suffix.
                // A shorter 206 must never be advertised as the full length.
                if(first!=start || total<=0 || last<first || last!=total-1
                        || c.getContentLengthLong()!=total-start)
                    throw new IOException("alternate_range_inconsistent");
                bytesRemaining=total-start;
                stream=c.getInputStream();
                return bytesRemaining;
            } catch(RuntimeException | IOException ex) {
                close();
                if(ex instanceof IOException)throw (IOException)ex;
                throw new IOException("alternate_response_invalid",ex);
            }
        }
        public int read(byte[] out,int offset,int length) throws IOException {
            InputStream in=stream;
            if(in==null)throw new IOException("alternate_not_open");
            if(out==null)throw new NullPointerException("buffer");
            if(offset<0 || length<0 || offset>out.length-length)
                throw new IndexOutOfBoundsException("buffer_range");
            if(length==0)return 0;
            if(bytesRemaining==0)return -1;
            int limit=(int)Math.min((long)length,bytesRemaining);
            int count=in.read(out,offset,limit);
            if(count<0)throw new IOException("alternate_premature_eof");
            if(count==0 || count>limit)throw new IOException("alternate_read_length_invalid");
            bytesRemaining-=count;
            return count;
        }
        public void close() {
            InputStream in=stream;
            stream=null;
            if(in!=null)try {in.close();}catch(IOException ignored) { }
            HttpsURLConnection c=connection;
            connection=null;
            if(c!=null)c.disconnect();
        }
    }

    private final CursorFactory factory;
    // A superseded selection must never authorize an old instance to open
    // again or fall back to vendor bytes. An already committed loader can
    // finish its own cursor until the native player actually closes it.
    private static final class RetiredSource {
        final WeakReference<Object> source;
        Cursor drainingCursor;
        Object drainingToken;
        long positiveReads;
        RetiredSource(Object source) {this.source=new WeakReference<>(source);}
    }
    private final ArrayList<RetiredSource> retiredSources=new ArrayList<>();
    // The vendor may first OPEN an original source on a partial/unaligned
    // DataSpec, or before the owner grant finishes. Even if a grant becomes
    // available later, this SAME DataSource must never switch from publisher
    // bytes to ALT on a subsequent reopen/seek. Keep bounded weak source
    // identity tombstones; no song IDs, audio or URLs are retained.
    private static final int MAX_ORIGINAL_OPENED_SOURCES=128;
    private final ArrayList<WeakReference<Object>> originalOpenedSources=
        new ArrayList<>();
    private boolean originalAlreadyOpened(Object candidate) {
        if(candidate==null)return false;
        boolean found=false;
        for(int i=originalOpenedSources.size()-1;i>=0;i--) {
            Object old=originalOpenedSources.get(i).get();
            if(old==null)originalOpenedSources.remove(i);
            else if(old==candidate)found=true;
        }
        return found;
    }
    synchronized void notePublisherOriginalOpen(Object source) {
        if(source==null || originalAlreadyOpened(source))return;
        if(originalOpenedSources.size()>=MAX_ORIGINAL_OPENED_SOURCES) {
            // Evict only cleared refs: never silently remove a LIVE original
            // source and later allow its source switching. Saturation is
            // fail closed: disable all new alternate arming until reset.
            originalOpenedSourcesSaturated=true;
            return;
        }
        originalOpenedSources.add(new WeakReference<>(source));
    }
    private boolean originalOpenedSourcesSaturated;
    private RetiredSource findRetired(Object source) {
        if(source==null)return null;
        RetiredSource found=null;
        for(int i=retiredSources.size()-1;i>=0;i--) {
            RetiredSource retired=retiredSources.get(i);
            Object saved=retired.source.get();
            if(saved==null) {
                if(retired.drainingCursor!=null)retired.drainingCursor.close();
                retiredSources.remove(i);
            } else if(saved==source)found=retired;
        }
        return found;
    }
    private RetiredSource retire(Object source) {
        if(source==null)return null;
        RetiredSource retired=findRetired(source);
        if(retired==null) {
            retired=new RetiredSource(source);
            retiredSources.add(retired);
        }
        return retired;
    }
    private boolean wasRetired(Object source) {
        return findRetired(source)!=null;
    }
    private WeakReference<Object> originalSource;
    private String signedUrl,expectedMime;
    private long revision=-1;
    private long highestAcceptedGeneration=-1;
    private Cursor openedCursor;
    // An in-flight open owns only its own attempt token; a superseded
    // operation may finish later but must never clear a new operation.
    private Object pendingOpen,openedToken;
    private boolean everCommitted,aborted;
    // The first owner-trial open must start at byte zero. Once the full ALT
    // file is committed, Exo's extractor/SeekMap is built from ALT bytes, so
    // later ranges on this same DataSource are also served from ALT only.
    // They can never fall back to publisher bytes or another source.
    private boolean oneOwner2010NativeExoTrial;
    // Positive alternate reads are scoped to this exact DataSource identity.
    // They are retained after close so a buffered live renderer can be joined
    // to the same source; selection supersession preserves only the exact
    // retired source's own read witness, never a new grant or an open right.
    private long positiveReadCount;
    NativeExoAlternateByteRoute() {
        this((url,mime)->new HttpsCursor(url,mime));
    }
    NativeExoAlternateByteRoute(CursorFactory factory) {
        if(factory==null)throw new IllegalArgumentException("FACTORY_REQUIRED");
        this.factory=factory;
    }

    /**
     * Called only by the trusted exact original-player pre-prepare coordinator
     * after the existing admission model commits ALTERNATE. This class repeats
     * server grant, entitlement, origin and exact triple validation.
     */
    synchronized boolean armApproved(long selectionGeneration,Object nativeSource,
            String trackId,String albumId,String editionId,long originalDurationMs,
            NativeGrantContract.Grant grant,String origin,long unixNowMs,
            NativeSourceGate.Choice nativeDecision) {
        if(nativeDecision!=NativeSourceGate.Choice.ALTERNATE
                || selectionGeneration<=highestAcceptedGeneration || nativeSource==null
                || originalOpenedSourcesSaturated || originalAlreadyOpened(nativeSource)
                || wasRetired(nativeSource)
                || originalSource!=null || pendingOpen!=null || openedCursor!=null
                || !NativeGrantContract.isAcceptable(grant,trackId,albumId,
                    editionId,originalDurationMs,origin,unixNowMs))
            return false;
        revision=selectionGeneration;
        highestAcceptedGeneration=selectionGeneration;
        originalSource=new WeakReference<>(nativeSource);
        signedUrl=grant.audioUrl;
        expectedMime=grant.mimeType;
        oneOwner2010NativeExoTrial=
            NativeTrackIdBetaPolicy.TATEM_2010.equals(trackId)
            && NativeTrackIdBetaPolicy.BETA_ALBUM.equals(albumId)
            && NativeTrackIdBetaPolicy.BETA_EDITION.equals(editionId);
        aborted=false;
        everCommitted=false;
        positiveReadCount=0;
        return true;
    }
    // Selection callbacks can precede the actual renderer switch. Never
    // truncate an already opened exact stream merely because another
    // selection started. Pending/unopened grants are still invalidated.
    synchronized void supersedeSelection() {
        resetForNext(true);
    }
    synchronized void cancelForNext() {
        resetForNext(false);
        for(RetiredSource retired:retiredSources) {
            if(retired.drainingCursor!=null)retired.drainingCursor.close();
            retired.drainingCursor=null;
            retired.drainingToken=null;
            retired.positiveReads=0;
        }
    }
    private void resetForNext(boolean drainCommitted) {
        Object previous=originalSource==null?null:originalSource.get();
        if(everCommitted || pendingOpen!=null) {
            RetiredSource retired=retire(previous);
            if(retired!=null && drainCommitted && everCommitted && pendingOpen==null) {
                retired.drainingCursor=openedCursor;
                retired.drainingToken=openedToken;
                retired.positiveReads=positiveReadCount;
                openedCursor=null;
                openedToken=null;
            }
        }
        // Detach only the previous attempt. Its own completion closes its cursor.
        pendingOpen=null;
        revision=-1;
        aborted=true;
        originalSource=null;
        signedUrl=null;
        expectedMime=null;
        oneOwner2010NativeExoTrial=false;
        positiveReadCount=0;
        Cursor open=openedCursor;
        openedCursor=null;
        openedToken=null;
        if(open!=null)open.close();
        // An in-flight open tests revision and closes itself before publish.
    }
    /** Returns null: caller invokes original vendor open once, unchanged. */
    Long openIfApproved(Object source,long offset) throws IOException {
        return openIfApproved(source,offset,-1L);
    }

    /**
     * First owner-trial UC2 must address byte zero. Its finite publisher
     * length is not a bound for a different signed ALT asset: the route opens
     * the complete ALT resource and reports its actual length. Subsequent
     * ranges are bounded against ALT itself. Generic routes keep the original
     * finite-length/full-fit contract.
     */
    static boolean wholeStartSpec(long uriOffset,long position,long length) {
        return uriOffset==0 && position==0 && (length==-1 || length>0);
    }

    /** Length -1 means DataSpec.LENGTH_UNSET; all other negatives are invalid. */
    Long openIfApproved(Object source,long offset,long dataSpecLength)
            throws IOException {
        final Cursor cursor;
        final long token;
        final Object attempt=new Object();
        synchronized(this) {
            if(wasRetired(source))throw new IOException("stale_alternate_source");
            if(originalAlreadyOpened(source))return null;
            if(aborted || source==null || offset<0
                    || originalSource==null || originalSource.get()!=source
                    || signedUrl==null)return null;
            if(dataSpecLength<-1)
                throw new IOException("alternate_dataspec_length_invalid");
            // BETA91 invariant: before the first owner ALT commit, only byte
            // zero can be proven against the signed full-resource grant. If
            // the first request is already offset, leave publisher untouched.
            if(oneOwner2010NativeExoTrial && !everCommitted && offset!=0)
                return null;
            if(pendingOpen!=null)throw new IOException("alternate_open_overlap");
            pendingOpen=attempt;
            token=revision;
            // A positive publisher length describes the original encoding,
            // not the distinct owner MP3. At ALT byte zero use the complete
            // signed resource and report its real length. Later nonzero ranges
            // are generated after the extractor has read ALT and remain
            // bounded by their own DataSpec length. Every range stays ALT-only.
            long effectiveDataSpecLength=
                oneOwner2010NativeExoTrial && offset==0 && dataSpecLength>0
                    ?-1L:dataSpecLength;
            try {cursor=new BoundedCursor(factory.create(signedUrl,expectedMime),
                    effectiveDataSpecLength,!everCommitted && offset==0
                        && effectiveDataSpecLength>0);}
            catch(RuntimeException error) {
                if(everCommitted)retire(source);
                pendingOpen=null;
                aborted=true;
                originalSource=null;
                signedUrl=null;
                expectedMime=null;
                if(everCommitted)throw new IOException("alternate_factory_failed",error);
                return null;
            }
            Cursor old=openedCursor;
            openedCursor=null;
            openedToken=null;
            if(old!=null)old.close();
        }
        try {
            long remaining=cursor.open(offset);
            synchronized(this) {
                if(pendingOpen!=attempt || revision!=token || aborted
                        || originalSource==null || originalSource.get()!=source)
                    throw new IOException("stale_alternate_source");
                openedCursor=cursor;
                openedToken=attempt;
                everCommitted=true;
                pendingOpen=null;
                return remaining;
            }
        } catch(IOException | RuntimeException failure) {
            cursor.close();
            synchronized(this) {
                // A stale completion owns neither the new pending operation
                // nor its source, committed flag or grant.
                boolean stale=pendingOpen!=attempt || revision!=token
                    || aborted || originalSource==null || originalSource.get()!=source;
                if(stale)
                    throw failure instanceof IOException
                        ?(IOException)failure:new IOException("alternate_open_failed",failure);
                pendingOpen=null;
                if(everCommitted)retire(source);
                aborted=true;
                signedUrl=null;
                expectedMime=null;
                originalSource=null;
                if(everCommitted)
                    throw failure instanceof IOException
                        ?(IOException)failure:new IOException("alternate_open_failed",failure);
            }
            return null;
        }
    }
    /** Null: no alternate committed, so execute real original read. */
    Integer readIfApproved(Object source,byte[] buffer,int start,int size)
            throws IOException {
        Cursor cursor;
        Object readToken;
        synchronized(this) {
            RetiredSource retired=findRetired(source);
            if(retired!=null) {
                if(retired.drainingCursor==null)
                    throw new IOException("stale_alternate_source");
                cursor=retired.drainingCursor;
                readToken=retired.drainingToken;
            } else {
                if(source==null || originalSource==null
                        || originalSource.get()!=source)return null;
                if(pendingOpen!=null)throw new IOException("alternate_open_in_progress");
                if(openedCursor==null) {
                    if(everCommitted)throw new IOException("alternate_read_without_open");
                    return null;
                }
                cursor=openedCursor;
                readToken=openedToken;
            }
        }
        // Blocking I/O stays outside the monitor. A concurrent Close or
        // cancellation can detach the cursor before it returns.
        // Once ALT owns the selected DataSource, an unexpected cursor bug
        // must be reported as a failed ALT read. The host hook catches
        // IOException and must not proceed to the original source bytes.
        final int count;
        try {
            count=cursor.read(buffer,start,size);
        } catch(RuntimeException unexpected) {
            throw new IOException("alternate_cursor_read_failed",unexpected);
        }
        synchronized(this) {
            if(!aborted && originalSource!=null && originalSource.get()==source
                    && openedCursor==cursor && openedToken==readToken) {
                if(count>0 && positiveReadCount<Long.MAX_VALUE)positiveReadCount++;
                return count;
            }
            RetiredSource retired=findRetired(source);
            if(retired!=null && retired.drainingCursor==cursor
                    && retired.drainingToken==readToken) {
                if(count>0 && retired.positiveReads<Long.MAX_VALUE)retired.positiveReads++;
                return count;
            }
            // Never publish late bytes or return null (original fallback).
            throw new IOException("stale_alternate_read");
        }
    }
    /** True: alternate owned open, so do NOT close unopened vendor delegate. */
    boolean closeIfApproved(Object source) {
        Cursor cursor;
        synchronized(this) {
            RetiredSource retired=findRetired(source);
            if(retired!=null) {
                cursor=retired.drainingCursor;
                retired.drainingCursor=null;
                retired.drainingToken=null;
                if(cursor==null)return true; // vendor was never opened
            } else {
                if(originalSource==null || originalSource.get()!=source)
                    return false;
                if(pendingOpen!=null) {
                    // A concurrent close invalidates the in-flight alternate
                    // before it can publish a stream for the old DataSource.
                    retire(source);
                    pendingOpen=null;
                    aborted=true;
                    revision=-1;
                    originalSource=null;
                    signedUrl=null;
                    expectedMime=null;
                    return true;
                }
                if(openedCursor==null)return everCommitted;
                cursor=openedCursor;
                openedCursor=null;
                openedToken=null;
            }
        }
        cursor.close();
        return true;
    }
    synchronized boolean isArmed(Object source) {
        return source!=null && !aborted && originalSource!=null
                && originalSource.get()==source;
    }

    /**
     * Read-only identity witness for the live renderer.
     * 1 = same source has returned positive alternate bytes;
     * 2 = same source is armed but has not returned bytes;
     * -1 = another source owns the active route;
     * 0 = no live route/source is available.
     */
    synchronized int readStatusForSource(Object source) {
        RetiredSource retired=findRetired(source);
        if(retired!=null) {
            if(retired.positiveReads>0)return 1;
            if(retired.drainingCursor!=null)return 2;
        }
        if(source==null || aborted || originalSource==null)return 0;
        Object active=originalSource.get();
        if(active==null)return 0;
        if(active!=source)return -1;
        return positiveReadCount>0?1:2;
    }
}
