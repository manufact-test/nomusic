package pro.celikom.media3lab;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.Format;
import androidx.media3.common.Timeline;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.datasource.TransferListener;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.exoplayer.DecoderReuseEvaluation;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.MediaSourceEventListener;
import androidx.media3.exoplayer.source.LoadEventInfo;
import androidx.media3.exoplayer.source.MediaLoadData;
import androidx.media3.exoplayer.source.MediaPeriod;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.source.WrappingMediaSource;
import androidx.media3.exoplayer.upstream.Allocator;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;

@UnstableApi
@RunWith(AndroidJUnit4.class)
public class SignalLabTest {
    private static final String TAG = "Media3SignalLab";
    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private void main(Runnable action) { InstrumentationRegistry.getInstrumentation().runOnMainSync(action); }
    private void await(String name, BooleanSupplier condition) {
        long end = SystemClock.elapsedRealtime() + 20000;
        while (!condition.getAsBoolean() && SystemClock.elapsedRealtime() < end) SystemClock.sleep(25);
        assertTrue("timeout: " + name, condition.getAsBoolean());
    }
    private File fixture(int hz) throws IOException {
        File f = new File(context.getCacheDir(), hz+".m4a");
        try (InputStream in = context.getAssets().open(hz+".m4a"); OutputStream out = new FileOutputStream(f)) {
            byte[] buf = new byte[8192]; int n;
            while ((n=in.read(buf))!=-1) out.write(buf,0,n);
        }
        return f;
    }
    // A real loader-thread barrier, not merely two prepare() calls.
    private static final class Gate {
        final Set<String> arrived = ConcurrentHashMap.newKeySet();
        final CountDownLatch all, release = new CountDownLatch(1);
        final AtomicBoolean interrupted = new AtomicBoolean();
        final long packetStart;
        final int packetSize;
        final BitSet packetCoverage = new BitSet();
        final AtomicLong bytesRead = new AtomicLong();
        final AtomicInteger opens = new AtomicInteger(), closes = new AtomicInteger(), eof = new AtomicInteger();
        Gate(int n) { this(n,-1,0); }
        Gate(int n,long packetStart,int packetSize) {
            all = new CountDownLatch(n);
            this.packetStart=packetStart;
            this.packetSize=packetSize;
            if(packetStart>=0 && packetSize<=0) throw new IllegalArgumentException("packet range");
        }
        boolean afterPacket() { return packetStart>=0; }
        synchronized void record(long position,int count) {
            bytesRead.addAndGet(count);
            if(!afterPacket()) return;
            long from=Math.max(position,packetStart), to=Math.min(position+count,packetStart+packetSize);
            if(from<to) packetCoverage.set((int)(from-packetStart),(int)(to-packetStart));
        }
        synchronized int coveredPacketBytes() { return packetCoverage.cardinality(); }
        boolean hasPacket() { return afterPacket() && coveredPacketBytes()==packetSize; }
        void enter(String id) throws IOException {
            if (!arrived.add(id)) return;
            all.countDown();
            try {
                if (!release.await(15, TimeUnit.SECONDS)) throw new IOException("gate timeout: "+id);
            } catch (InterruptedException ex) {
                interrupted.set(true);
                Thread.currentThread().interrupt();
                throw new InterruptedIOException("cancelled "+id);
            }
        }
    }
    private static final class GatedFile implements DataSource {
        final FileDataSource inner = new FileDataSource();
        final Gate gate; final String id;
        private long position;
        GatedFile(Gate gate,String id) { this.gate=gate; this.id=id; }
        @Override public void addTransferListener(TransferListener listener) { inner.addTransferListener(listener); }
        @Override public long open(DataSpec spec) throws IOException {
            if(gate!=null && !gate.afterPacket()) gate.enter(id);
            position=spec.position;
            long length=inner.open(spec);
            if(gate!=null) gate.opens.incrementAndGet();
            return length;
        }
        @Override public int read(byte[] b,int offset,int len) throws IOException {
            if(gate!=null && gate.hasPacket()) gate.enter(id);
            int n=inner.read(b,offset,len);
            if(n>0) {
                if(gate!=null) gate.record(position,n);
                position+=n;
            } else if(n==-1 && gate!=null) gate.eof.incrementAndGet();
            return n;
        }
        @Override public Uri getUri() { return inner.getUri(); }
        @Override public void close() throws IOException {
            inner.close();
            if(gate!=null) gate.closes.incrementAndGet();
        }
    }
    private static final class Source extends WrappingMediaSource {
        final String id;
        final AtomicInteger callbacks = new AtomicInteger(), replays = new AtomicInteger(), creates = new AtomicInteger(), releases = new AtomicInteger();
        final Set<MediaPeriod> active = Collections.newSetFromMap(new IdentityHashMap<>());
        final AtomicReference<Throwable> error = new AtomicReference<>();
        final AtomicReference<MediaSource.MediaPeriodId> lastPeriod = new AtomicReference<>();
        final AtomicReference<LoadWitness> started = new AtomicReference<>(), cancelled = new AtomicReference<>(), completed = new AtomicReference<>();
        Source(String id, File file, Gate gate) { this(id,id,file,gate); }
        Source(String id, String mediaId, File file, Gate gate) {
            super(new ProgressiveMediaSource.Factory(() -> new GatedFile(gate,id))
                .createMediaSource(new MediaItem.Builder().setUri(Uri.fromFile(file)).setMediaId(mediaId).build()));
            this.id=id;
            // Direct child listener survives playlist detachment so cancellation is observable.
            mediaSource.addEventListener(new Handler(Looper.getMainLooper()), new MediaSourceEventListener() {
                @Override public void onLoadStarted(int w, MediaSource.MediaPeriodId p, LoadEventInfo info, MediaLoadData data) {
                    if(p!=null) started.set(new LoadWitness(Source.this,p,info.loadTaskId));
                }
                @Override public void onLoadCompleted(int w, MediaSource.MediaPeriodId p, LoadEventInfo info, MediaLoadData data) {
                    if(p!=null) completed.set(new LoadWitness(Source.this,p,info.loadTaskId));
                }
                @Override public void onLoadCanceled(int w, MediaSource.MediaPeriodId p, LoadEventInfo info, MediaLoadData data) {
                    if(p!=null) cancelled.set(new LoadWitness(Source.this,p,info.loadTaskId));
                }
            });
        }
        @Override protected void onChildSourceInfoRefreshed(Timeline timeline) {
            callbacks.incrementAndGet();
            super.onChildSourceInfoRefreshed(timeline);
            // Intentionally replay the same timeline on the playback thread.
            super.onChildSourceInfoRefreshed(timeline);
            replays.incrementAndGet();
        }
        @Override public MediaPeriod createPeriod(MediaSource.MediaPeriodId periodId, Allocator allocator, long positionUs) {
            MediaPeriod p=super.createPeriod(periodId,allocator,positionUs);
            if(!active.add(p)) error.set(new AssertionError("duplicate period "+id));
            lastPeriod.set(periodId);
            creates.incrementAndGet();
            return p;
        }
        @Override public void releasePeriod(MediaPeriod p) {
            if(!active.remove(p)) error.set(new AssertionError("foreign period "+id));
            super.releasePeriod(p); releases.incrementAndGet();
        }
    }
    // Test-only attribution of real Media3 events, not a production source selector.
    private record LoadWitness(Source source, MediaSource.MediaPeriodId period, long loadTaskId) {}
    private static boolean belongsTo(Source expected, LoadWitness event) {
        return event!=null && event.source()==expected && event.period().equals(expected.lastPeriod.get());
    }
    // Public Media3 analytics identifies the reading period, not a byte buffer.
    // Keep this separate from PCM; a valid association requires both.
    private record RendererEvent(MediaSource.MediaPeriodId reading,
            MediaSource.MediaPeriodId playing, long elapsedMs, boolean advancing) {}
    private final class Session {
        final PcmTap tap = new PcmTap();
        final AtomicInteger decoders = new AtomicInteger();
        final AtomicBoolean aac = new AtomicBoolean();
        final List<RendererEvent> rendererEvents = new CopyOnWriteArrayList<>();
        final AtomicReference<Throwable> error = new AtomicReference<>();
        ExoPlayer player;
        Session(Source... sources) {
            main(() -> {
                DefaultRenderersFactory factory = new DefaultRenderersFactory(context) {
                    @Override protected AudioSink buildAudioSink(Context c, boolean floats, boolean params) {
                        return new DefaultAudioSink.Builder(c)
                            .setEnableFloatOutput(false).setEnableAudioTrackPlaybackParams(false)
                            .setAudioProcessors(new AudioProcessor[]{tap}).build();
                    }
                };
                player = new ExoPlayer.Builder(context,factory).setUseLazyPreparation(false).build();
                player.addListener(new Player.Listener() {
                    @Override public void onPlayerError(androidx.media3.common.PlaybackException e) { error.set(e); Log.e(TAG,"player error",e); }
                });
                player.addAnalyticsListener(new AnalyticsListener() {
                    @Override public void onAudioDecoderInitialized(EventTime time, String name, long initializedMs, long durationMs) {
                        decoders.incrementAndGet(); Log.i(TAG,"decoder="+name);
                    }
                    @Override public void onAudioInputFormatChanged(EventTime time, Format format, DecoderReuseEvaluation reuse) {
                        if ("audio/mp4a-latm".equals(format.sampleMimeType)) {
                            aac.set(true);
                            rendererEvents.add(new RendererEvent(time.mediaPeriodId,
                                time.currentMediaPeriodId,time.realtimeMs,false));
                        }
                    }
                    @Override public void onAudioPositionAdvancing(EventTime time,long startMs) {
                        rendererEvents.add(new RendererEvent(time.mediaPeriodId,
                            time.currentMediaPeriodId,time.realtimeMs,true));
                    }
                });
                player.setVolume(0f);
                player.setMediaSources(Arrays.asList(sources));
            });
        }
        void prepare() { main(player::prepare); }
        void play() { main(player::play); }
        void seek(int index) { main(() -> player.seekTo(index,0)); }
        void release() { main(player::release); }
        Object currentUid() {
            AtomicReference<Object> uid=new AtomicReference<>();
            main(() -> uid.set(player.getCurrentTimeline().getUidOfPeriod(player.getCurrentPeriodIndex())));
            return uid.get();
        }
        int index() {
            AtomicInteger index=new AtomicInteger();
            main(() -> index.set(player.getCurrentMediaItemIndex()));
            return index.get();
        }
        Object queuedUid(int windowIndex) {
            AtomicReference<Object> uid=new AtomicReference<>();
            main(() -> {
                Timeline t=player.getCurrentTimeline();
                uid.set(t.getUidOfPeriod(t.getWindow(windowIndex,new Timeline.Window()).firstPeriodIndex));
            });
            return uid.get();
        }
        void healthy() { Throwable e=error.get(); if(e!=null) throw new AssertionError("player error",e); }
        boolean ready() {
            AtomicBoolean r=new AtomicBoolean();
            main(() -> r.set(player.getPlaybackState()==Player.STATE_READY));
            healthy(); return r.get();
        }
        boolean playing(String id) {
            AtomicBoolean r=new AtomicBoolean();
            main(() -> r.set(player.isPlaying() && player.getCurrentMediaItem()!=null && id.equals(player.getCurrentMediaItem().mediaId)));
            healthy(); return r.get();
        }
    }
    private void signal(Session s, String id, int hz, int mark, int afterEpoch) {
        await("PCM "+id, () -> {
            s.healthy();
            return s.playing(id) && s.tap.since(mark).stream().filter(w -> w.epoch()>afterEpoch && w.epoch()==s.tap.epoch()).count()>=8;
        });
        int epoch=s.tap.epoch();
        List<PcmTap.Window> windows=s.tap.since(mark);
        int good=0, unknown=0, wrong=0;
        for(PcmTap.Window w:windows) if(w.epoch()==epoch && w.epoch()>afterEpoch) {
            if(w.frequency()==hz) good++;
            else if(w.frequency()==0 && good==0) unknown++;
            else wrong++;
        }
        assertEquals("wrong or mixed PCM "+id,0,wrong);
        assertTrue("too much initial silence "+id,unknown<=2);
        assertTrue("insufficient correct PCM "+id,good>=6);
        assertTrue("AAC decoder not observed",s.aac.get() && s.decoders.get()>0);
        Log.i(TAG,"PCM_PASS id="+id+" hz="+hz+" epoch="+epoch+" correct="+good+" initialUnknown="+unknown+" wrong="+wrong);
    }
    private void periodEvidence(Session s,Source expected,int eventMark,String phase) {
        MediaSource.MediaPeriodId local=expected.lastPeriod.get();
        assertNotNull("source-created period "+phase,local);
        Object uid=s.currentUid();
        long sequence=local.windowSequenceNumber;
        // The child's UID is scoped to its timeline. The player's global UID
        // is used for analytics; the window sequence is propagated unchanged.
        await("reading and playing period "+phase,()->s.rendererEvents.stream()
            .skip(eventMark).anyMatch(e->matchesPeriod(e,uid,sequence)));
        long matching=s.rendererEvents.stream().skip(eventMark)
            .filter(e->matchesPeriod(e,uid,sequence)).count();
        assertEquals("current period stable during evidence",uid,s.currentUid());
        Log.i(TAG,"PERIOD_PCM_ASSOCIATION_PASS phase="+phase+
            " sequence="+sequence+" events="+matching);
    }
    private static boolean matchesPeriod(RendererEvent e,Object uid,long sequence) {
        return e.reading()!=null && e.playing()!=null
            && e.reading().equals(e.playing())
            && e.reading().periodUid.equals(uid)
            && e.reading().windowSequenceNumber==sequence;
    }
    private void balanced(Source... sources) {
        for(Source s:sources) {
            assertNull(s.id,s.error.get());
            assertTrue(s.id+" no period",s.creates.get()>0);
            assertEquals(s.id+" release balance",s.creates.get(),s.releases.get());
            assertTrue(s.id+" no replay",s.callbacks.get()>0 && s.callbacks.get()==s.replays.get());
            Log.i(TAG,"SOURCE_PASS "+s.id+" create="+s.creates+" release="+s.releases+" callbacks="+s.callbacks+" replay="+s.replays);
        }
    }
    @Test public void parallelPrepareAndRepeatedPeriodSwitches() throws Exception {
        File a=fixture(440), b=fixture(1000);
        for(int round=0;round<3;round++) {
            Gate gate=new Gate(2), nextGate=new Gate(1);
            nextGate.release.countDown();
            Source a1=new Source("A1",a,gate), b1=new Source("B1",b,nextGate), b2=new Source("B2",b,gate);
            Session first=new Session(a1,b1), second=new Session(b2);
            try {
                first.prepare(); second.prepare();
                assertTrue("both loaders must overlap",gate.all.await(10,TimeUnit.SECONDS));
                assertEquals(new HashSet<>(Arrays.asList("A1","B2")),gate.arrived);
                gate.release.countDown();
                await("both ready",()->first.ready() && second.ready());
                first.play(); second.play();
                signal(first,"A1",440,0,-1);
                signal(second,"B2",1000,0,-1);
                await("overlapping periods within same playlist", () -> nextGate.arrived.contains("B1") && a1.creates.get()>a1.releases.get() && b1.creates.get()>b1.releases.get());
                assertTrue(first.playing("A1"));
                Log.i(TAG,"OVERLAP_PASS A1 active; B1 loader entered; B2 independent");
                for(int i=0;i<4;i++) {
                    int m=first.tap.mark(), peer=second.tap.mark(), old=first.tap.epoch();
                    boolean toB=i%2==0;
                    first.seek(toB?1:0);
                    signal(first,toB?"B1":"A1",toB?1000:440,m,old);
                    signal(second,"B2",1000,peer,-1);
                }
            } finally { gate.release.countDown(); first.release(); second.release(); }
            balanced(a1,b1,b2);
            Log.i(TAG,"ROUND_PASS "+round);
        }
    }
    @Test public void cancelBlockedLoadThenUseFreshSource() throws Exception {
        File a=fixture(440), b=fixture(1000);
        Gate gate=new Gate(1);
        Source blocked=new Source("cancel-A",a,gate);
        Source fresh=new Source("fresh-B",b,null);
        Session s=new Session(blocked);
        try {
            s.prepare();
            assertTrue("blocked loader never entered",gate.all.await(10,TimeUnit.SECONDS));
            main(s.player::stop);
            await("loader interruption",gate.interrupted::get);
            assertEquals("cancelled source emitted PCM",0,s.tap.mark());
            await("cancelled period released",()->blocked.creates.get()>0 && blocked.creates.get()==blocked.releases.get());
            main(() -> s.player.setMediaSource(fresh));
            s.prepare(); await("fresh ready",s::ready); s.play();
            signal(s,"fresh-B",1000,0,-1);
            Log.i(TAG,"CANCELLATION_PASS blocked A interrupted; same player decoded fresh B");
        } finally { gate.release.countDown(); s.release(); }
        balanced(blocked,fresh);
    }

    @Test public void readAheadCancelledAndSameIdReplaced() throws Exception {
        File a=fixture(440), b=fixture(1000);
        // All four source instances intentionally share the same logical media ID.
        String logical="same-track";
        long packetStart;
        int packetSize;
        try (Scanner metadata=new Scanner(context.getAssets().open("1000.packet"))) {
            packetStart=metadata.nextLong();
            packetSize=metadata.nextInt();
        }
        assertTrue("fixture packet must fit file",packetStart>0 && packetSize>0 && packetStart+packetSize<=b.length());
        for(int round=0;round<3;round++) {
            Gate blockedAfterRead=new Gate(1,packetStart,packetSize), freshRead=new Gate(1);
            freshRead.release.countDown();
            Source active=new Source("active-A",logical,a,null);
            Source stale=new Source("prefetch-B",logical,b,blockedAfterRead);
            Source replacement=new Source("replacement-A",logical,a,null);
            Source fresh=new Source("fresh-B",logical,b,freshRead);
            Session s=new Session(active,stale);
            try {
                s.prepare(); await("active ready",s::ready); s.play();
                assertTrue("prefetch never read then blocked",blockedAfterRead.all.await(10,TimeUnit.SECONDS));
                long read=blockedAfterRead.bytesRead.get();
                assertEquals("entire known AAC packet must have been returned by stale B",packetSize,blockedAfterRead.coveredPacketBytes());
                assertTrue("AAC packet bytes must be included in total bytes",read>=packetSize);
                assertTrue("prefetch period active",stale.creates.get()>stale.releases.get());
                Object activeUid=s.currentUid(), staleUid=s.queuedUid(1);
                assertNotEquals(activeUid,staleUid);
                // The initial sink configuration may happen after prefetch starts.
                // Establish the active PCM baseline before testing epoch stability.
                signal(s,logical,440,s.tap.mark(),-1);
                int activeEpoch=s.tap.epoch();
                signal(s,logical,440,s.tap.mark(),activeEpoch-1);
                assertEquals(0,s.index());
                assertEquals(activeUid,s.currentUid());
                assertEquals("active PCM epoch must stay stable after baseline",activeEpoch,s.tap.epoch());
                periodEvidence(s,active,0,"active-A");
                MediaSource.MediaPeriodId stalePeriod=stale.lastPeriod.get();
                assertNotNull(stalePeriod);
                assertNotEquals(active.lastPeriod.get().windowSequenceNumber,stalePeriod.windowSequenceNumber);
                assertFalse("read-ahead cannot be a matching active renderer event",
                    s.rendererEvents.stream().anyMatch(e->matchesPeriod(e,activeUid,stalePeriod.windowSequenceNumber)));
                Log.i(TAG,"READ_AHEAD_PCM_PASS bytes="+read+" packetStart="+packetStart+" packetBytes="+blockedAfterRead.coveredPacketBytes()+" activeHz=440 queuedHz=1000");

                // Remove the still-blocked next period; replace it with a new object with same media ID.
                main(() -> { s.player.removeMediaItem(1); s.player.addMediaSource(1,replacement); });
                await("stale loader cancelled",blockedAfterRead.interrupted::get);
                await("actual old cancellation event",()->stale.cancelled.get()!=null);
                await("stale period released",()->stale.creates.get()==stale.releases.get());
                LoadWitness delayed=stale.cancelled.get();
                assertTrue("cancel event must name old period",belongsTo(stale,delayed));
                assertEquals("cancel must match original load",stale.started.get().loadTaskId(),delayed.loadTaskId());
                assertEquals(activeUid,s.currentUid());
                int mark=s.tap.mark(), old=s.tap.epoch(), eventMark=s.rendererEvents.size();
                s.seek(1);
                signal(s,logical,440,mark,old);
                assertEquals(1,s.index());
                Object replacementUid=s.currentUid();
                assertNotEquals(activeUid,replacementUid);
                assertNotEquals(staleUid,replacementUid);
                assertFalse(belongsTo(replacement,delayed));
                periodEvidence(s,replacement,eventMark,"replacement-A");

                // A new B uses the identical logical ID and URI as stale B but has a different source instance.
                mark=s.tap.mark(); old=s.tap.epoch(); eventMark=s.rendererEvents.size();
                main(() -> s.player.setMediaSource(fresh));
                s.prepare(); s.play();
                signal(s,logical,1000,mark,old);
                assertNotEquals(replacementUid,s.currentUid());
                assertNotEquals(staleUid,s.currentUid());
                periodEvidence(s,fresh,eventMark,"fresh-B");
                assertNotEquals(stalePeriod.windowSequenceNumber,fresh.lastPeriod.get().windowSequenceNumber);
                assertTrue("fresh B must itself return bytes",freshRead.bytesRead.get()>0);
                await("fresh real load event",()->belongsTo(fresh,fresh.started.get()));
                // Deliver the recorded old cancellation twice to the test attribution guard
                // only now; this deliberately simulates late application delivery, not a second Media3 callback.
                assertFalse(belongsTo(fresh,delayed));
                assertFalse(belongsTo(fresh,delayed));
                assertTrue(belongsTo(fresh,fresh.started.get()));
                signal(s,logical,1000,s.tap.mark(),-1);
                Log.i(TAG,"SAME_ID_LATE_EVENT_PASS round="+round+" oldRead="+read+" freshRead="+freshRead.bytesRead.get()+" staleRejected=2");
            } finally { blockedAfterRead.release.countDown(); s.release(); }
            balanced(active,stale,replacement,fresh);
        }
    }

    // Unlike the blocked-packet regression, this tests a completed, closed load
    // while another period is actually producing PCM. It uses only local fixtures.
    @Test public void completedReadAheadThenPlayOrDiscard() throws Exception {
        File a=fixture(440), b=fixture(1000);
        for(boolean discard : new boolean[]{false,true}) {
            String logical="completed-prefetch";
            Gate read=new Gate(1);
            read.release.countDown();
            Source active=new Source("active-A",logical,a,null);
            Source queued=new Source("queued-B",logical,b,read);
            Source replacement=discard?new Source("replacement-A",logical,a,null):null;
            Session s=new Session(active,queued);
            try {
                s.prepare(); await("active ready",s::ready); s.play();
                await("queued load completed and closed",()->belongsTo(queued,queued.completed.get())
                    && read.opens.get()>0 && read.closes.get()>=read.opens.get());
                assertNotNull(queued.started.get());
                assertEquals(queued.started.get().loadTaskId(),queued.completed.get().loadTaskId());
                assertNull(queued.cancelled.get());
                assertTrue("queued file returned bytes",read.bytesRead.get()>0);
                assertEquals("queued period must not be current",0,s.index());
                Object activeUid=s.currentUid(), queuedUid=s.queuedUid(1);
                assertNotEquals(activeUid,queuedUid);
                signal(s,logical,440,s.tap.mark(),-1);
                assertEquals(activeUid,s.currentUid());
                periodEvidence(s,active,0,"closed-prefetch-active-A");
                int opens=read.opens.get();
                long bytes=read.bytesRead.get();
                Log.i(TAG,"COMPLETED_PREFETCH_PASS discard="+discard+" activeHz=440"
                    +" queuedBytes="+bytes+" opens="+opens+" closes="+read.closes.get()+" eof="+read.eof.get());
                if(discard) {
                    main(()->{s.player.removeMediaItem(1);s.player.addMediaSource(1,replacement);});
                    await("completed queued period released",()->queued.creates.get()==queued.releases.get());
                    assertEquals(activeUid,s.currentUid());
                }
                int mark=s.tap.mark(), old=s.tap.epoch(), events=s.rendererEvents.size();
                s.seek(1);
                signal(s,logical,discard?440:1000,mark,old);
                Source expected=discard?replacement:queued;
                assertEquals(1,s.index());
                if(discard) assertNotEquals(queuedUid,s.currentUid());
                else assertEquals(queuedUid,s.currentUid());
                periodEvidence(s,expected,events,"closed-prefetch-"+(discard?"discard":"consume"));
                Log.i(TAG,"CLOSED_PREFETCH_PCM_PASS discard="+discard+" pcmHz="+(discard?440:1000)
                    +" reopenDelta="+(read.opens.get()-opens)+" readDelta="+(read.bytesRead.get()-bytes));
            } finally { s.release(); }
            if(discard) balanced(active,queued,replacement);
            else balanced(active,queued);
        }
    }

    /**
     * Point sweep on OWN Media3 only: identical blank logical IDs cannot
     * identify the selected source. Every candidate is isolated in a fresh
     * player, and only the PCM tap can claim an audible result.
     */
    @Test public void isolatedSelectionPointSweepBlankIds() throws Exception {
        File original=fixture(440), alternate=fixture(1000);

        // POINT 1: a candidate injected into the selected factory's source.
        Source selectedAtFactory=new Source("POINT_FACTORY_SELECTED","",alternate,null);
        Session factory=new Session(selectedAtFactory);
        try {
            factory.prepare(); await("factory selected ready",factory::ready); factory.play();
            signal(factory,"",1000,0,-1);
            periodEvidence(factory,selectedAtFactory,0,"point-factory-selected");
            Log.i(TAG,"POINT_SWEEP_PASS point=FACTORY_SELECTED pcmHz=1000");
        } finally {factory.release();}
        balanced(selectedAtFactory);

        // POINT 2: the exact same candidate on a queued source is read ahead
        // while the player continues to output the current ORIGINAL 440 Hz.
        Gate queuedReads=new Gate(1);
        queuedReads.release.countDown();
        Source current=new Source("POINT_CURRENT_ORIGINAL","",original,null);
        Source queued=new Source("POINT_QUEUED_ALTERNATE","",alternate,queuedReads);
        Session ahead=new Session(current,queued);
        try {
            ahead.prepare(); await("current ready",ahead::ready); ahead.play();
            signal(ahead,"",440,0,-1);
            Object activeUid=ahead.currentUid();
            await("queued alternate read-ahead",()->queuedReads.bytesRead.get()>0);
            assertNotEquals("queued PeriodID must differ",activeUid,ahead.queuedUid(1));
            assertEquals("read-ahead cannot change current selection",0,ahead.index());
            signal(ahead,"",440,ahead.tap.mark(),-1);
            assertEquals(activeUid,ahead.currentUid());
            periodEvidence(ahead,current,0,"point-queued-not-selected");
            Log.i(TAG,"POINT_SWEEP_PASS point=FACTORY_QUEUED queuedBytesPositive=true currentPcmHz=440");
            int mark=ahead.tap.mark(), old=ahead.tap.epoch(), events=ahead.rendererEvents.size();
            ahead.seek(1);
            signal(ahead,"",1000,mark,old);
            periodEvidence(ahead,queued,events,"point-queued-now-selected");
            Log.i(TAG,"POINT_SWEEP_PASS point=QUEUED_AFTER_SELECTION pcmHz=1000");
        } finally {ahead.release();}
        balanced(current,queued);

        // POINT 3: rebind the actually selected Player source to a fresh
        // alternate instance; both MediaItem IDs stay blank, but the live
        // period and PCM must switch. This is not a third-party hook.
        Source before=new Source("POINT_BEFORE_REBIND","",original,null);
        Source after=new Source("POINT_SELECTED_REBIND","",alternate,null);
        Session rebinding=new Session(before);
        try {
            rebinding.prepare(); await("original ready",rebinding::ready); rebinding.play();
            signal(rebinding,"",440,0,-1);
            Object previousUid=rebinding.currentUid();
            int mark=rebinding.tap.mark(), old=rebinding.tap.epoch(), events=rebinding.rendererEvents.size();
            main(()->rebinding.player.setMediaSource(after));
            rebinding.prepare(); await("new selected ready",rebinding::ready); rebinding.play();
            signal(rebinding,"",1000,mark,old);
            assertNotEquals("selection must create a different period",previousUid,rebinding.currentUid());
            periodEvidence(rebinding,after,events,"point-selected-rebind");
            Log.i(TAG,"POINT_SWEEP_PASS point=PLAYER_SELECTED_SOURCE pcmHz=1000 logicalIds=BLANK_BOTH");
        } finally {rebinding.release();}
        balanced(before,after);
    }

    /**
     * Own Media3 selected-source recovery: a fully prefetched ORIGINAL B
     * is not upgraded in-place. Replace its entire media source before
     * selecting B; the newly selected source must decode the alternate.
     * Blank MediaItem IDs deliberately cannot distinguish the two B instances.
     */
    @Test public void completedOriginalPrefetchReplacedBeforeSelectionBlankIds() throws Exception {
        File original=fixture(440), alternate=fixture(1000);
        Gate originalRead=new Gate(1);
        originalRead.release.countDown();
        Source active=new Source("ACTIVE_A","",original,null);
        Source stale=new Source("PREFETCH_B_ORIGINAL","",original,originalRead);
        Source approved=new Source("SELECTED_B_ALTERNATE","",alternate,null);
        Session s=new Session(active,stale);
        try {
            s.prepare(); await("original active ready",s::ready); s.play();
            await("original B fully prefetched and closed",()->
                belongsTo(stale,stale.completed.get()) && originalRead.bytesRead.get()>0
                && originalRead.opens.get()>0
                && originalRead.closes.get()>=originalRead.opens.get());
            Object activeUid=s.currentUid(), staleUid=s.queuedUid(1);
            assertNotEquals("prefetched B must not be current",activeUid,staleUid);
            assertEquals(0,s.index());
            signal(s,"",440,s.tap.mark(),-1);
            periodEvidence(s,active,0,"original-A-before-approved-selection");
            int staleOpens=originalRead.opens.get();
            long staleBytes=originalRead.bytesRead.get();
            main(()->{s.player.removeMediaItem(1);s.player.addMediaSource(1,approved);});
            await("unselected original B period released",
                ()->stale.creates.get()==stale.releases.get());
            assertEquals("player must still select original A",0,s.index());
            assertEquals(activeUid,s.currentUid());
            int mark=s.tap.mark(), old=s.tap.epoch(), events=s.rendererEvents.size();
            s.seek(1);
            signal(s,"",1000,mark,old);
            assertEquals(1,s.index());
            assertNotEquals("replaced B must not reuse stale PeriodID",staleUid,s.currentUid());
            periodEvidence(s,approved,events,"approved-selected-B-after-prefetch");
            assertEquals("stale original B must never reopen",staleOpens,originalRead.opens.get());
            assertEquals("stale original B must never return more bytes",staleBytes,originalRead.bytesRead.get());
            Log.i(TAG,"SELECTED_SOURCE_RECOVERY_PASS currentHz=1000 stalePrefetchHz=440"
                +" logicalIds=BLANK_BOTH staleReopen=0 staleReadDelta=0");
        } finally {s.release();}
        balanced(active,stale,approved);
    }
}
