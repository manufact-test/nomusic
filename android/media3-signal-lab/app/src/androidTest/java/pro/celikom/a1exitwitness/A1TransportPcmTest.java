package pro.celikom.a1exitwitness;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Format;
import androidx.media3.common.Player;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.FileDataSource;
import androidx.media3.datasource.TransferListener;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.DecoderReuseEvaluation;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import pro.celikom.media3lab.PcmTap;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;
import java.io.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;

/** Actual A1 transport under own Media3 loader/decoder, with only synthetic local AAC. */
@UnstableApi
@RunWith(AndroidJUnit4.class)
public class A1TransportPcmTest {
    private static final String TAG="Media3SignalLab", ORIGIN="https://audio.example.invalid";
    private static final long NOW=1795160000000L, EXPIRES=NOW+60000;
    private final Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
    private void main(Runnable action) {InstrumentationRegistry.getInstrumentation().runOnMainSync(action);}
    private void await(String name,BooleanSupplier condition) {
        long end=SystemClock.elapsedRealtime()+20000;
        while(!condition.getAsBoolean() && SystemClock.elapsedRealtime()<end) SystemClock.sleep(20);
        assertTrue("timeout "+name,condition.getAsBoolean());
    }
    private File fixture(int hz) throws IOException {
        File f=new File(context.getCacheDir(),"route-"+hz+".m4a");
        try(InputStream in=context.getAssets().open(hz+".m4a"); OutputStream out=new FileOutputStream(f)) {
            byte[] buf=new byte[8192]; int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }
        return f;
    }
    private File fixtureMp3(int hz) throws IOException {
        File f=new File(context.getCacheDir(),"route-"+hz+".mp3");
        try(InputStream in=context.getAssets().open(hz+".mp3"); OutputStream out=new FileOutputStream(f)) {
            byte[] buf=new byte[8192]; int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }
        return f;
    }
    private static NativeGrantContract.Grant fixtureGrant(String track,String album) {
        return fixtureGrant(track,album,"audio/mp4");
    }
    private static NativeGrantContract.Grant fixtureGrant(String track,String album,String mime) {
        // Structurally valid fake fixture. No network or real signature/token.
        String url=ORIGIN+"/api/v1/audio/"+track+
            "?token=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"+
            "&expires="+EXPIRES/1000+"&sid=1";
        return new NativeGrantContract.Grant(track,album,"main",24000,1,true,true,url,EXPIRES,mime);
    }
    private static final class Block {
        final CountDownLatch entered=new CountDownLatch(1), resume=new CountDownLatch(1);
        final AtomicBoolean closed=new AtomicBoolean();
    }
    private static final class LocalCursor implements NativeExoAlternateByteRoute.Cursor {
        private final File file;
        private final Block block;
        private RandomAccessFile input;
        LocalCursor(File file,Block block) {this.file=file;this.block=block;}
        public long open(long offset) throws IOException {
            if(block!=null) {
                block.entered.countDown();
                try {
                    if(!block.resume.await(25,TimeUnit.SECONDS))throw new IOException("fixture_timeout");
                } catch(InterruptedException ex) {
                    Thread.currentThread().interrupt();throw new InterruptedIOException("fixture_interrupted");
                }
            }
            if(offset<0 || offset>file.length())throw new IOException("fixture_range");
            input=new RandomAccessFile(file,"r");input.seek(offset);
            return file.length()-offset;
        }
        public int read(byte[] out,int offset,int size) throws IOException {
            RandomAccessFile local=input;
            if(local==null)throw new IOException("fixture_closed");
            return local.read(out,offset,size);
        }
        public void close() {
            RandomAccessFile local=input;input=null;
            if(local!=null)try {local.close();}catch(IOException ignored){}
            if(block!=null)block.closed.set(true);
        }
    }
    private static final class RoutedFile implements DataSource {
        final NativeExoAlternateByteRoute route;
        final FileDataSource original=new FileDataSource();
        final AtomicInteger fallbackOpens=new AtomicInteger();
        final AtomicReference<IOException> staleOpen=new AtomicReference<>();
        private Uri uri;
        private boolean fallback;
        RoutedFile(NativeExoAlternateByteRoute route) {this.route=route;}
        public void addTransferListener(TransferListener listener){original.addTransferListener(listener);}
        public long open(DataSpec spec) throws IOException {
            uri=spec.uri;
            try {
                Long size=route.openIfApproved(this,spec.position);
                if(size!=null) {fallback=false;return size;}
            } catch(IOException ex) {
                staleOpen.compareAndSet(null,ex);throw ex;
            }
            fallback=true;fallbackOpens.incrementAndGet();
            return original.open(spec);
        }
        public int read(byte[] out,int offset,int size) throws IOException {
            if(fallback)return original.read(out,offset,size);
            Integer n=route.readIfApproved(this,out,offset,size);
            if(n==null)throw new IOException("no alternate after committed open");
            return n;
        }
        public Uri getUri(){return uri;}
        public void close() throws IOException {
            if(fallback)original.close();
            else route.closeIfApproved(this);
            uri=null;fallback=false;
        }
    }
    private final class Session {
        final PcmTap tap=new PcmTap();
        final AtomicReference<Throwable> error=new AtomicReference<>();
        final AtomicReference<String> decodedMime=new AtomicReference<>();
        final AtomicInteger decoderCount=new AtomicInteger();
        ExoPlayer player;
        Session(RoutedFile file,File originalFixture,String id) {
            main(()->{
                DefaultRenderersFactory renderers=new DefaultRenderersFactory(context) {
                    @Override protected AudioSink buildAudioSink(Context c,boolean floats,boolean params) {
                        return new DefaultAudioSink.Builder(c)
                            .setEnableFloatOutput(false).setEnableAudioTrackPlaybackParams(false)
                            .setAudioProcessors(new AudioProcessor[]{tap}).build();
                    }
                };
                player=new ExoPlayer.Builder(context,renderers).build();
                player.addListener(new Player.Listener(){
                    @Override public void onPlayerError(androidx.media3.common.PlaybackException e){error.set(e);}
                });
                player.addAnalyticsListener(new AnalyticsListener(){
                    @Override public void onAudioInputFormatChanged(EventTime t,Format f,DecoderReuseEvaluation r) {
                        decodedMime.set(f.sampleMimeType);
                    }
                    @Override public void onAudioDecoderInitialized(EventTime t,String name,long at,long duration) {
                        decoderCount.incrementAndGet();Log.i(TAG,"A1_TRANSPORT_DECODER "+id+" "+name);
                    }
                });
                player.setVolume(0);
                player.setMediaSource(new ProgressiveMediaSource.Factory(()->file).createMediaSource(
                    new MediaItem.Builder().setUri(Uri.fromFile(originalFixture)).setMediaId(id).build()));
            });
        }
        void start(){main(()->{player.prepare();player.play();});}
        void release(){main(player::release);}
        void checkPcm(int mark) {checkPcm(mark,"audio/mp4a-latm");}
        void checkPcm(int mark,String expectedMime) {
            await("B PCM",()->{
                if(error.get()!=null)throw new AssertionError("B player error",error.get());
                AtomicBoolean playing=new AtomicBoolean();
                main(()->playing.set(player.isPlaying()));
                return playing.get() && tap.since(mark).size()>=8;
            });
            assertEquals("decoded alternate container codec",expectedMime,decodedMime.get());
            assertTrue("real audio decoder required",decoderCount.get()>0);
            int checked=0;
            for(PcmTap.Window w:tap.since(mark)) {
                assertEquals("B must decode alternate 1000 Hz, not original 440 Hz",1000,w.frequency());
                checked++;
            }
            assertTrue("eight PCM windows",checked>=8);
            Log.i(TAG,"A1_TRANSPORT_PCM_PASS correct="+checked+" wrong=0 hz=1000");
        }
    }
    /** Unresolved BETA45 question: product grants audio/mpeg while original
     * ProgressiveMediaSource URI/metadata can indicate AAC. Does *own* Media3
     * sniff and decode alternate MPEG bytes without any MIME rewrite?
     */
    @Test public void actualMpegAlternateOnAacLabeledOriginal() throws Exception {
        File original=fixture(440), alternate=fixtureMp3(1000);
        NativeGrantContract.Grant grant=fixtureGrant("3","30","audio/mpeg");
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute((url,mime)->{
            if(!grant.audioUrl.equals(url) || !"audio/mpeg".equals(mime))
                throw new AssertionError("synthetic signed grant or MIME mismatch");
            return new LocalCursor(alternate,null);
        });
        RoutedFile file=new RoutedFile(route);
        Session session=new Session(file,original,"AAC_URI_MPEG_ALTERNATE");
        try {
            assertTrue("strict MPEG grant accepted",route.armApproved(1,file,"3","30","main",
                24000,grant,ORIGIN,NOW,NativeSourceGate.Choice.ALTERNATE));
            session.start();
            session.checkPcm(0,"audio/mpeg");
            assertEquals("no fallback to original AAC",0,file.fallbackOpens.get());
            assertEquals("alternate source read",1,route.readStatusForSource(file));
            Log.i(TAG,"A1_TRANSPORT_MPEG_ON_AAC_URI_PCM_PASS codec=audio/mpeg expected=1000");
        } finally {
            session.release();
            route.cancelForNext();
        }
    }

    @Test public void actualTransportOldPendingOpenDoesNotBlockNewDecoder() throws Exception {
        File original=fixture(440),alternate=fixture(1000);
        for(int round=0;round<3;round++) {
            Block blocked=new Block();
            NativeGrantContract.Grant ga=fixtureGrant("1","10"),gb=fixtureGrant("2","20");
            NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute((url,mime)->{
                if(!"audio/mp4".equals(mime))throw new AssertionError("fixture MIME");
                if(ga.audioUrl.equals(url))return new LocalCursor(original,blocked);
                if(gb.audioUrl.equals(url))return new LocalCursor(alternate,null);
                throw new AssertionError("unknown fixture grant");
            });
            RoutedFile old=new RoutedFile(route),next=new RoutedFile(route);
            Session a=new Session(old,original,"A"), b=new Session(next,original,"B");
            try {
                assertTrue(route.armApproved(1,old,"1","10","main",24000,ga,ORIGIN,NOW,NativeSourceGate.Choice.ALTERNATE));
                a.start();
                assertTrue("actual Media3 loader A in open",blocked.entered.await(10,TimeUnit.SECONDS));
                route.supersedeSelection();
                assertFalse("wrong grant still rejected",route.armApproved(2,next,"1","10","main",24000,gb,ORIGIN,NOW,NativeSourceGate.Choice.ALTERNATE));
                assertTrue("old pending open must not block B",route.armApproved(2,next,"2","20","main",24000,gb,ORIGIN,NOW,NativeSourceGate.Choice.ALTERNATE));
                b.start();b.checkPcm(0);
                assertEquals("old open still blocked",1,blocked.resume.getCount());
                assertEquals("no fallback in active B",0,next.fallbackOpens.get());
                assertEquals(1,route.readStatusForSource(next));
                assertEquals(0,a.tap.mark());
                blocked.resume.countDown();
                await("old cursor closed and stale failure",()->blocked.closed.get() && old.staleOpen.get()!=null);
                assertEquals("stale_alternate_source",old.staleOpen.get().getMessage());
                assertEquals("old source never falls back",0,old.fallbackOpens.get());
                assertEquals(0,a.tap.mark());
                b.checkPcm(b.tap.mark());
                assertEquals(1,route.readStatusForSource(next));
                assertEquals(0,next.fallbackOpens.get());
                Log.i(TAG,"A1_TRANSPORT_RACE_PASS round="+round+" oldPendingDuringB=true oldFallback=0 newFallback=0");
            } finally {
                blocked.resume.countDown();
                a.release();b.release();route.cancelForNext();
            }
        }
    }
}
