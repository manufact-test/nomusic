package pro.celikom.media3lab;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.DecoderReuseEvaluation;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;

/** Owned fixtures only. One real Media3 player, no vendor process or runtime hook. */
@UnstableApi
@RunWith(AndroidJUnit4.class)
public final class SinglePlayerSourceContractTest {
    private static final String TAG="Media3SignalLab";
    private final Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final PcmTap tap=new PcmTap();
    private final AtomicReference<PlaybackException> error=new AtomicReference<>();
    private final AtomicReference<String> decoderMime=new AtomicReference<>();
    private final AtomicInteger decoderCount=new AtomicInteger();
    private final AtomicInteger seekEvents=new AtomicInteger();
    private ExoPlayer player;

    private void main(Runnable r) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(r);
    }
    private void healthy() {
        if(error.get()!=null)throw new AssertionError("owned Media3 player failure",error.get());
    }
    private void await(String name,BooleanSupplier condition) {
        long end=SystemClock.elapsedRealtime()+20000;
        while(SystemClock.elapsedRealtime()<end) {
            healthy();
            if(condition.getAsBoolean())return;
            SystemClock.sleep(25);
        }
        healthy();
        fail("timeout "+name);
    }
    private File fixture(String name) throws IOException {
        File f=new File(context.getCacheDir(),name);
        try(InputStream in=context.getAssets().open(name);OutputStream out=new FileOutputStream(f)) {
            byte[] buf=new byte[8192];
            int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }
        assertTrue(f.length()>0);
        return f;
    }
    private MediaSource source(File f,String id,String mime) {
        MediaItem item=new MediaItem.Builder().setUri(Uri.fromFile(f))
                .setMimeType(mime).setMediaId(id).build();
        return new ProgressiveMediaSource.Factory(FileDataSource::new).createMediaSource(item);
    }
    private boolean playingAt(String id,long requested) {
        AtomicBoolean ok=new AtomicBoolean();
        main(()->{
            MediaItem item=player.getCurrentMediaItem();
            long pos=player.getCurrentPosition();
            ok.set(item!=null && id.equals(item.mediaId) && player.isPlaying()
                    && pos>=requested-250 && pos<=requested+2500);
        });
        return ok.get();
    }
    private void pause() {
        main(player::pause);
        await("paused",()->{
            AtomicBoolean paused=new AtomicBoolean();
            main(()->paused.set(!player.isPlaying()));
            return paused.get();
        });
    }
    private void assertCurrentDescriptor(String id,String mime) {
        main(()->{
            assertNotNull(player.getCurrentMediaItem());
            assertEquals(id,player.getCurrentMediaItem().mediaId);
            assertNotNull(player.getCurrentMediaItem().localConfiguration);
            assertEquals(mime,player.getCurrentMediaItem().localConfiguration.mimeType);
            assertTrue("duration",Math.abs(player.getDuration()-16000L)<250L);
            assertTrue("seekable",player.isCurrentMediaItemSeekable());
        });
    }
    private void signal(String id,String containerMime,String sampleMime,int hz,long position,
                        int mark,int oldEpoch) {
        await(id+" fresh PCM at "+position,()->{
            int epoch=tap.epoch();
            return epoch>oldEpoch && sampleMime.equals(decoderMime.get())
                && decoderCount.get()>0 && playingAt(id,position)
                && tap.since(mark).stream().filter(w->w.epoch()==epoch).count()>=8;
        });
        int epoch=tap.epoch();
        int good=0,bad=0,initialUnknown=0;
        for(PcmTap.Window w:tap.since(mark)) {
            if(w.epoch()!=epoch)continue;
            if(w.frequency()==hz)good++;
            else if(w.frequency()==0 && good==0)initialUnknown++;
            else bad++;
        }
        assertEquals("wrong or mixed PCM "+id,0,bad);
        assertTrue("initial codec priming",initialUnknown<=2);
        assertTrue("fresh correct PCM",good>=6);
        assertCurrentDescriptor(id,containerMime);
        Log.i(TAG,"OWNED_SOURCE_CONTRACT_PCM_PASS id="+id+" timeMs="+position+
                " hz="+hz+" mime="+sampleMime+" epoch="+epoch+" correct="+good);
    }
    private void seekAndCheck(String id,String container,String sample,int hz,long position) {
        pause();
        int mark=tap.mark(), epoch=tap.epoch(), before=seekEvents.get();
        main(()->{ player.seekTo(position); player.play(); });
        await("native seek discontinuity",()->seekEvents.get()>before);
        signal(id,container,sample,hz,position,mark,epoch);
    }

    @Test public void onePlayerOwnsFormatDurationAndSeekAcrossSources() throws Exception {
        File a=fixture("contract-a.m4a"), b=fixture("contract-b.mp3");
        assertNotEquals("independent encoded lengths",a.length(),b.length());
        main(()->{
            DefaultRenderersFactory factory=new DefaultRenderersFactory(context) {
                @Override protected AudioSink buildAudioSink(Context c,boolean floats,boolean params) {
                    return new DefaultAudioSink.Builder(c)
                        .setEnableFloatOutput(false).setEnableAudioTrackPlaybackParams(false)
                        .setAudioProcessors(new AudioProcessor[]{tap}).build();
                }
            };
            player=new ExoPlayer.Builder(context,factory).build();
            player.setVolume(0f);
            player.addListener(new Player.Listener(){
                @Override public void onPlayerError(PlaybackException ex) {error.set(ex);}
                @Override public void onPositionDiscontinuity(Player.PositionInfo old,
                        Player.PositionInfo next,int reason) {
                    if(reason==Player.DISCONTINUITY_REASON_SEEK)seekEvents.incrementAndGet();
                }
            });
            player.addAnalyticsListener(new AnalyticsListener(){
                @Override public void onAudioDecoderInitialized(EventTime t,String name,
                        long at,long duration) {decoderCount.incrementAndGet();}
                @Override public void onAudioInputFormatChanged(EventTime t,Format f,
                        DecoderReuseEvaluation reuse) {decoderMime.set(f.sampleMimeType);}
            });
        });
        try {
            // Complete source descriptors supplied BEFORE prepare. The test
            // never substitutes encoded bytes inside the other file's source.
            main(()->{
                player.setMediaSources(java.util.Arrays.asList(
                    source(a,"owned-aac","audio/mp4"),
                    source(b,"owned-mp3","audio/mpeg")));
                player.prepare();
                player.play();
            });
            signal("owned-aac","audio/mp4","audio/mp4a-latm",440,0,0,-1);
            seekAndCheck("owned-aac","audio/mp4","audio/mp4a-latm",1000,5500);
            seekAndCheck("owned-aac","audio/mp4","audio/mp4a-latm",440,9500);
            seekAndCheck("owned-aac","audio/mp4","audio/mp4a-latm",440,1000);

            pause();
            int mark=tap.mark(), epoch=tap.epoch();
            main(()->{player.seekToNextMediaItem();player.play();});
            signal("owned-mp3","audio/mpeg","audio/mpeg",1000,0,mark,epoch);
            seekAndCheck("owned-mp3","audio/mpeg","audio/mpeg",440,5500);
            seekAndCheck("owned-mp3","audio/mpeg","audio/mpeg",1000,9500);
            seekAndCheck("owned-mp3","audio/mpeg","audio/mpeg",440,13500);
            seekAndCheck("owned-mp3","audio/mpeg","audio/mpeg",1000,1000);
            pause();
            mark=tap.mark(); epoch=tap.epoch();
            main(()->{player.seekToPreviousMediaItem();player.play();});
            signal("owned-aac","audio/mp4","audio/mp4a-latm",440,0,mark,epoch);
            assertTrue("AAC and MP3 decoder initialization",decoderCount.get()>=2);
            Log.i(TAG,"OWNED_SINGLE_PLAYER_SOURCE_CONTRACT_PASS");
        } finally {
            if(player!=null)main(player::release);
        }
    }
}
