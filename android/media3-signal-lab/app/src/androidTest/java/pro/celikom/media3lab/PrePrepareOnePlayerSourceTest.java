package pro.celikom.media3lab;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.exoplayer.DecoderReuseEvaluation;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.*;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;

/**
 * Locally owned encoded AAC/MP3 only. This test exercises the *shape* of an
 * authorized pre-prepare source choice with the exact ONE native Media3 player.
 * It is NOT hooked into the vendor application; no network/DRM/auth access.
 */
@UnstableApi
@RunWith(AndroidJUnit4.class)
public final class PrePrepareOnePlayerSourceTest {
    private static final String TAG = "Media3SignalLab";
    private final Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final PcmTap tap=new PcmTap();
    private final AtomicReference<PlaybackException> error=new AtomicReference<>();
    private final AtomicReference<String> decodedMime=new AtomicReference<>();
    private final AtomicInteger seekEvents=new AtomicInteger();
    private ExoPlayer player;

    private record Track(String id,String album,String edition,long durationMs) {}
    private record Offer(String id,String album,String edition,File file,String mime,
                         long durationMs,long verifiedBytes,boolean approved) {}
    private record Decision(String kind,Offer offer,int epoch) {
        boolean replacement() { return "ALTERNATE".equals(kind); }
    }

    /** Test-only finite generation gate. Delivery never calls any Player API. */
    private static final class PrePrepareGate {
        private int epoch;
        private boolean sealed;
        private Track track;
        private Offer ready;
        private int stale, accepted;
        synchronized int begin(Track next) {
            epoch++;
            sealed=false;
            ready=null;
            track=next;
            return epoch;
        }
        void prewarm(int requested,CompletableFuture<Offer> completion) {
            completion.whenComplete((offer,failure)->{
                synchronized(this) {
                    if(failure!=null || requested!=epoch || sealed) {
                        stale++;
                        return;
                    }
                    if(valid(track,offer)) {
                        ready=offer;
                        accepted++;
                    }
                }
            });
        }
        private static boolean valid(Track track,Offer offer) {
            return track!=null && offer!=null && offer.approved()
                && track.id().equals(offer.id())
                && track.album().equals(offer.album())
                && track.edition().equals(offer.edition())
                && offer.file()!=null && offer.file().isFile()
                && offer.verifiedBytes()==offer.file().length()
                && offer.verifiedBytes()>0
                && ("audio/mp4".equals(offer.mime()) || "audio/mpeg".equals(offer.mime()))
                && Math.abs(offer.durationMs()-track.durationMs())<=2000;
        }
        synchronized Decision selectAtPrepare(int requested) {
            if(requested!=epoch || sealed) return null;
            sealed=true;
            return ready==null
                ?new Decision("ORIGINAL",null,epoch)
                :new Decision("ALTERNATE",ready,epoch);
        }
        synchronized int accepted() { return accepted; }
        synchronized int stale() { return stale; }
        synchronized boolean sealed() { return sealed; }
    }

    private void main(Runnable action) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(action);
    }
    private void await(String tag, BooleanSupplier predicate) {
        long end=SystemClock.elapsedRealtime()+20000L;
        while(SystemClock.elapsedRealtime()<end) {
            PlaybackException failure=error.get();
            if(failure!=null)throw new AssertionError("Owned Media3 decode",failure);
            if(predicate.getAsBoolean())return;
            SystemClock.sleep(25L);
        }
        fail("Timed out: "+tag+"; error="+error.get());
    }
    private File fixture(String name) throws IOException {
        File file=new File(context.getCacheDir(),name);
        try(InputStream input=context.getAssets().open(name);
            OutputStream output=new FileOutputStream(file)) {
            byte[] buf=new byte[8192];
            int n;
            while((n=input.read(buf))!=-1)output.write(buf,0,n);
        }
        assertTrue(file.length()>0);
        return file;
    }
    private Offer offer(Track track,File file,String mime) {
        return new Offer(track.id(),track.album(),track.edition(),file,mime,
                track.durationMs(),file.length(),true);
    }
    private MediaSource source(File file,String id,String mime) {
        MediaItem item=new MediaItem.Builder().setUri(Uri.fromFile(file))
                .setMediaId(id).setMimeType(mime).build();
        return new ProgressiveMediaSource.Factory(FileDataSource::new).createMediaSource(item);
    }
    private void createOnePlayer() {
        main(()->{
            DefaultRenderersFactory renderers=new DefaultRenderersFactory(context) {
                @Override protected AudioSink buildAudioSink(Context c,boolean floats,boolean params) {
                    return new DefaultAudioSink.Builder(c)
                        .setEnableFloatOutput(false)
                        .setEnableAudioTrackPlaybackParams(false)
                        .setAudioProcessors(new AudioProcessor[]{tap}).build();
                }
            };
            player=new ExoPlayer.Builder(context,renderers).build();
            player.setVolume(0f);
            player.addListener(new Player.Listener(){
                @Override public void onPlayerError(PlaybackException ex) {error.set(ex);}
                @Override public void onPositionDiscontinuity(Player.PositionInfo before,
                        Player.PositionInfo after,int reason) {
                    if(reason==Player.DISCONTINUITY_REASON_SEEK)seekEvents.incrementAndGet();
                }
            });
            player.addAnalyticsListener(new AnalyticsListener(){
                @Override public void onAudioInputFormatChanged(EventTime t,Format f,
                        DecoderReuseEvaluation evaluation) {
                    decodedMime.set(f.sampleMimeType);
                }
            });
        });
    }
    private void assertCurrent(String id,String container) {
        main(()->{
            MediaItem item=player.getCurrentMediaItem();
            assertNotNull(item);
            assertEquals(id,item.mediaId);
            assertNotNull(item.localConfiguration);
            assertEquals(container,item.localConfiguration.mimeType);
            assertTrue(Math.abs(player.getDuration()-16000L)<250L);
            assertTrue(player.isCurrentMediaItemSeekable());
        });
    }
    private boolean playingAt(String id,long requested) {
        AtomicBoolean playing=new AtomicBoolean();
        main(()->{
            MediaItem current=player.getCurrentMediaItem();
            long position=player.getCurrentPosition();
            playing.set(current!=null && id.equals(current.mediaId) &&
                player.isPlaying() && position>=requested-250L
                && position<=requested+2500L);
        });
        return playing.get();
    }
    private void verifyPcm(String id,String mime,String decoded,int frequency,
                           long requested,int mark,int oldEpoch) {
        await(id+" fresh decoded PCM",()->{
            int epoch=tap.epoch();
            return epoch>oldEpoch && decoded.equals(decodedMime.get())
                && playingAt(id,requested)
                && tap.since(mark).stream().filter(w->w.epoch()==epoch).count()>=8;
        });
        int epoch=tap.epoch(),good=0,bad=0,unknown=0;
        for(PcmTap.Window window:tap.since(mark)) {
            if(window.epoch()!=epoch)continue;
            if(window.frequency()==frequency)good++;
            else if(window.frequency()==0 && good==0)unknown++;
            else bad++;
        }
        assertEquals("mixed own PCM "+id,0,bad);
        assertTrue("codec priming",unknown<=2);
        assertTrue("real decoded source output",good>=6);
        assertCurrent(id,mime);
        Log.i(TAG,"OWNED_PREPREPARE_PCM_PASS id="+id+" timeMs="+requested+
            " mime="+decoded+" hz="+frequency+" epoch="+epoch);
    }
    private void pause() {
        main(player::pause);
        await("paused",()->{
            AtomicBoolean paused=new AtomicBoolean();
            main(()->paused.set(!player.isPlaying()));
            return paused.get();
        });
    }
    private void seekAndVerify(String id,String container,String sample,int hz,long pos) {
        pause();
        int mark=tap.mark(),before=tap.epoch(),seekBefore=seekEvents.get();
        main(()->{ player.seekTo(pos); player.play(); });
        await("native seek",()->seekEvents.get()>seekBefore);
        verifyPcm(id,container,sample,hz,pos,mark,before);
    }

    @Test public void delayedOfferCannotSwitchOriginalAndReadyNextUsesOneNativePlayer()
        throws Exception {
        File original=fixture("contract-a.m4a");
        File alternate=fixture("contract-b.mp3");
        assertNotEquals("independent physical files",original.length(),alternate.length());
        Track track=new Track("owned-track","owned-album","owned-edition",16000);
        PrePrepareGate gate=new PrePrepareGate();
        createOnePlayer();
        try {
            // Epoch 1: the source is NOT ready. The host chooses the complete
            // original AAC source synchronously, with NO wait/no late swap.
            int first=gate.begin(track);
            CompletableFuture<Offer> late=new CompletableFuture<>();
            gate.prewarm(first,late);
            int mark=tap.mark(),oldEpoch=tap.epoch();
            Decision originalChoice=gate.selectAtPrepare(first);
            assertEquals("ORIGINAL",originalChoice.kind());
            assertTrue(gate.sealed());
            assertNull(gate.selectAtPrepare(first));
            main(()->{
                player.setMediaSource(source(original,"epoch1-original","audio/mp4"));
                player.prepare();
                player.play();
            });
            verifyPcm("epoch1-original","audio/mp4","audio/mp4a-latm",
                440,0,mark,oldEpoch);
            late.complete(offer(track,alternate,"audio/mpeg"));
            assertEquals("late completion never accepted",0,gate.accepted());
            assertEquals("late discarded",1,gate.stale());
            seekAndVerify("epoch1-original","audio/mp4","audio/mp4a-latm",
                1000,5500);
            Log.i(TAG,"OWNED_PREPREPARE_LATE_ORIGINAL_PASS");

            // Epoch 2: the alternative is independently READY before source
            // choice. The SAME player takes its full MP3 MediaSource before
            // prepare, so native seek uses MP3's own indexing and duration.
            int second=gate.begin(track);
            CompletableFuture<Offer> ready=CompletableFuture.completedFuture(
                offer(track,alternate,"audio/mpeg"));
            gate.prewarm(second,ready);
            assertEquals(1,gate.accepted());
            Decision alternateChoice=gate.selectAtPrepare(second);
            assertTrue(alternateChoice.replacement());
            assertEquals("audio/mpeg",alternateChoice.offer().mime());
            assertEquals(alternate.length(),alternateChoice.offer().verifiedBytes());
            assertNull(gate.selectAtPrepare(second));
            pause();
            mark=tap.mark(); oldEpoch=tap.epoch();
            main(()->{
                player.setMediaSources(Arrays.asList(
                    source(alternateChoice.offer().file(),"epoch2-alternate",
                           alternateChoice.offer().mime()),
                    source(original,"next-original","audio/mp4")));
                player.prepare();
                player.play();
            });
            verifyPcm("epoch2-alternate","audio/mpeg","audio/mpeg",
                1000,0,mark,oldEpoch);
            seekAndVerify("epoch2-alternate","audio/mpeg","audio/mpeg",
                440,5500);
            seekAndVerify("epoch2-alternate","audio/mpeg","audio/mpeg",
                1000,9500);
            pause();
            mark=tap.mark(); oldEpoch=tap.epoch();
            main(()->{ player.seekToNextMediaItem();player.play(); });
            verifyPcm("next-original","audio/mp4","audio/mp4a-latm",
                440,0,mark,oldEpoch);
            pause();
            mark=tap.mark(); oldEpoch=tap.epoch();
            main(()->{ player.seekToPreviousMediaItem();player.play(); });
            verifyPcm("epoch2-alternate","audio/mpeg","audio/mpeg",
                1000,0,mark,oldEpoch);
            Log.i(TAG,"OWNED_PREPREPARE_ONE_PLAYER_READY_SEEK_NEXT_PREVIOUS_PASS");

            // Epoch 3: wrong edition/length is not a trusted selected source.
            int third=gate.begin(track);
            gate.prewarm(third,CompletableFuture.completedFuture(
                new Offer(track.id(),track.album(),"wrong-edition",alternate,
                          "audio/mpeg",16000,alternate.length(),true)));
            assertEquals("ORIGINAL",gate.selectAtPrepare(third).kind());
            assertEquals("trusted ready count only",1,gate.accepted());
            Log.i(TAG,"OWNED_PREPREPARE_IDENTITY_FAIL_CLOSED_PASS");
        } finally {
            if(player!=null)main(player::release);
        }
    }
}
