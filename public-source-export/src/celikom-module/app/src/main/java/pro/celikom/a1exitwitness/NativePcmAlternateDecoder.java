package pro.celikom.a1exitwitness;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaDataSource;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BETA56, private owner-only: decode the authenticated signed ALTERNATE MP3
 * into a bounded PCM clip OFF the AudioTrack thread. Then the existing
 * publisher AudioTrack.write remains the sole output clock. No second player,
 * audio session, network request or decoder work on the output callback.
 *
 * Bounded PCM proof; crossfades are driven by ACTUALLY accepted AudioTrack bytes.
 * BETA56 keeps 12 seconds and preserves the publisher Exo seek.
 */
final class NativePcmAlternateDecoder {
    static final int MAX_ENCODED_BYTES=14_000_000;
    private static final int CLIP_SECONDS=12;
    private static final int MAX_PCM_BYTES=5_000_000;
    private static final String[] STAGES={
        "IDLE","DOWNLOAD_STARTED","DOWNLOAD_REJECTED","DECODE_STARTED",
        "DECODE_FAILED","PCM_READY","PCM_USED","PCM_DONE","REVOKED"
    };
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{
        Thread thread=new Thread(r,"CELIKOM-private-pcm-decode");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicLong epoch=new AtomicLong();
    private final AtomicLong warmEpoch=new AtomicLong();
    private String warmUrl, activeUrl;
    private DecodedAudio warmDecoded;
    private long warmAtMs;
    private final NativePcmAlternateMixer mixer=new NativePcmAlternateMixer();
    private Object activeSink;
    private long observedHead;
    private String pcmSinkLifecycle="NONE";
    private volatile String stage="IDLE";
    private volatile String signedPcmLevel="UNKNOWN";
    private volatile int pcmWrites;
    private volatile long decoderGeneration=-1;
    private final NativePcmAlternateMixer.SinkGate sinkGate=new NativePcmAlternateMixer.SinkGate();

    /**
     * Owner-authenticated early predecode: inert until exact source lineage
     * admits the SAME signed grant and its current setter generation.
     */
    void warm(NativeGrantContract.Grant grant) {
        if(grant==null || !NativeTrackIdBetaPolicy.audiblePcmTrial(grant.trackId)
                || !"audio/mpeg".equals(grant.mimeType) || grant.audioUrl==null)return;
        final long token=warmEpoch.incrementAndGet();
        final String signedUrl=grant.audioUrl;
        worker.execute(()->{
            try {
                byte[] encoded=readSignedAudio(signedUrl,grant.mimeType);
                DecodedAudio decoded=decode(encoded);
                if(warmEpoch.get()!=token)return;
                synchronized(this) {
                    if(warmEpoch.get()!=token)return;
                    warmUrl=signedUrl; warmDecoded=decoded;
                    warmAtMs=android.os.SystemClock.elapsedRealtime();
                    if(signedUrl.equals(activeUrl) && decoderGeneration>=0
                            && !mixer.isReady(decoderGeneration)
                            && mixer.load(decoderGeneration,decoded.pcm,decoded.rate,
                                decoded.channels)) {
                        signedPcmLevel=pcmEnergyBand(decoded);
                        stage="PCM_READY";
                    }
                }
            }catch(Throwable ignored) { /* Fail open; signed URL never logged. */ }
        });
    }

    synchronized void approved(NativeGrantContract.Grant grant,long generation) {
        if(grant==null || !NativeTrackIdBetaPolicy.audiblePcmTrial(grant.trackId)
                || !"audio/mpeg".equals(grant.mimeType)
                || grant.audioUrl==null || grant.audioUrl.isEmpty()
                || generation<0)return;
        if(generation==decoderGeneration) {
            if(!grant.audioUrl.equals(activeUrl))revoke();
            return;
        }
        long token=epoch.incrementAndGet();
        decoderGeneration=generation;
        synchronized(this) {
            mixer.reset(generation); sinkGate.reset(generation);
            activeSink=null; observedHead=0; pcmSinkLifecycle="NONE";
            pcmWrites=0; signedPcmLevel="UNKNOWN";
            activeUrl=grant.audioUrl;
            if(grant.audioUrl.equals(warmUrl) && warmDecoded!=null
                    && android.os.SystemClock.elapsedRealtime()-warmAtMs<30000
                    && mixer.load(generation,warmDecoded.pcm,warmDecoded.rate,
                        warmDecoded.channels)) {
                signedPcmLevel=pcmEnergyBand(warmDecoded);
                stage="PCM_READY_PREWARMED";
                return;
            }
        }
        stage="DOWNLOAD_STARTED";
        worker.execute(()->{
            if(mixer.isReady(generation))return;
            byte[] encoded=null;
            try {
                encoded=readSignedAudio(grant.audioUrl,grant.mimeType);
                synchronized(this) {
                    if(epoch.get()!=token)return;
                    stage="DECODE_STARTED";
                }
                DecodedAudio decoded=decode(encoded);
                synchronized(this) {
                    if(epoch.get()!=token)return;
                    if(mixer.isReady(generation))return;
                    if(mixer.load(generation,decoded.pcm,decoded.rate,decoded.channels)) {
                        signedPcmLevel=pcmEnergyBand(decoded);
                        stage="PCM_READY";
                    }
                    else if(!mixer.completed())stage="DECODE_FAILED";
                }
            } catch(Throwable failure) {
                synchronized(this) {
                    if(epoch.get()==token)stage=encoded==null
                        ?"DOWNLOAD_REJECTED":"DECODE_FAILED";
                }
            }
        });
    }

    synchronized void revoke() {
        epoch.incrementAndGet();
        decoderGeneration=-1;
        mixer.revoke();
        activeSink=null; observedHead=0;
        sinkGate.revoke(); activeUrl=null;
        warmEpoch.incrementAndGet();
        warmUrl=null; warmDecoded=null;
        signedPcmLevel="UNKNOWN"; stage="REVOKED";
    }
    // BETA53 keeps the BETA52 routing unchanged; only accepted-byte restore changed.
    // The BETA48 positive acoustic test mutated the first authenticated PCM16
    // write, without requiring that a playback-head-selected sink be pinned.
    // Keep the BETA51 signed grant/generation, PCM decoder, mixer, fade and
    // original grant and route unchanged; accepted bytes now persist after write.
    // This is a bounded 12-second trial, NOT a full-track replacement.
    synchronized void sinkPlayed(Object sink,int rate,int channels,long head,long generation) {
        // Observations are intentionally not used as audio authorization.
    }
    synchronized void sinkLifecycle(Object sink,String method,long head) {
        // After seek the original clock changes; never restart the bounded
        // beginning-only clip at the middle of the publisher's track.
        if(sink!=null && sink==activeSink
                && ("FLUSH".equals(method) || "STOP".equals(method)
                    || "RELEASE".equals(method))
                && mixer.acceptedBytes()>0 && !mixer.completed()) {
            mixer.revoke();
            pcmSinkLifecycle="ACTIVE_"+method+"_ORIGINAL";
            stage="PCM_SEEK_BYPASS";
            activeSink=null;
        }
    }
    long expectedGeneration(){return decoderGeneration;}
    synchronized boolean prepare(ByteBuffer audio,int size,int rate,int channels,
            long currentGeneration,Object sink,long head,boolean playing) {
        if(currentGeneration!=decoderGeneration || decoderGeneration<0 || sink==null)
            return false;
        // Do not mix across competing/recreated AudioTracks. A rollback of
        // the pinned output head also indicates a seek/recreated output clock.
        if(activeSink!=null && activeSink!=sink)return false;
        if(activeSink==sink && head>=0 && observedHead>head) {
            mixer.revoke();
            pcmSinkLifecycle="ACTIVE_HEAD_RESET_ORIGINAL";
            stage="PCM_SEEK_BYPASS";
            activeSink=null;
            return false;
        }
        // Never substitute MP3/Exo byte offsets from the original source.
        boolean prepared=mixer.prepare(audio,size,rate,channels,currentGeneration);
        if(prepared) {
            activeSink=sink;
            observedHead=Math.max(observedHead,head);
            stage="PCM_DIRECT_PREPARED";
        } else if(mixer.completed() && !"PCM_SEEK_BYPASS".equals(stage))
            stage="PCM_DIRECT_DONE";
        return prepared;
    }
    synchronized void outputWriteFinished(boolean prepared,int nativeResult,int requested,
            long generation,Object sink,long head,boolean playing) {
        if(prepared)mixer.finish(nativeResult);
        if(activeSink==sink && head>=0)observedHead=Math.max(observedHead,head);
        if(generation!=decoderGeneration || generation<0)return;
        if(prepared) {
            pcmWrites=mixer.writes();
            if(nativeResult<0 || mixer.failedWrites()>0)stage="WRITE_FAILED";
            else if("FADED_TO_ORIGINAL".equals(mixer.transition()))stage="PCM_DONE";
            else if(nativeResult==0)stage="WRITE_ZERO_RETRY";
            else if(nativeResult<requested)stage="WRITE_PARTIAL";
            else stage="PCM_DIRECT_USED";
        }
    }
    synchronized String[] diagnosticLines(){
        long f=mixer.frames();
        String count=f==0?"NONE":f<48000?"FEW":"MANY";
        return new String[]{
            "event=AUDIO_OWNER_PCM_TRIAL;origin=STAGE;error="+stage+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SIGNED_PCM_ENERGY;error="+signedPcmLevel+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ACCEPTED_PCM_CONTRAST;error="+mixer.acceptedPcmContrast()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ACCEPTED_PCM_RELATIVE_LEVEL;error="+mixer.acceptedPcmLevel()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=OUTPUT_WRITES;error="+
                (pcmWrites==0?"NONE":pcmWrites<5?"FEW":"MANY")+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=OUTPUT_FRAMES;error="+count+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ACCEPTED_BYTES;error="+mixer.acceptedBytes()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=WRITE_ATTEMPTS;error="+mixer.attempts()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=PARTIAL_WRITES;error="+mixer.partialWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ZERO_WRITES;error="+mixer.zeroWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=FAILED_WRITES;error="+mixer.failedWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=TRANSITION;error="+mixer.transition()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_TERMINAL;error=DIRECT_UNPINNED;thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_LAST;error=ALL_SIGNED_PCM16_WRITES;thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_LIFECYCLE;error="+pcmSinkLifecycle+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_SELECTED;error="+sinkGate.selectedId()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_COUNT;error="+sinkGate.sinkCount()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_PLAY_EVENTS;error="+sinkGate.playEvents()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_PREBUFFER_SKIPS;error="+sinkGate.prebuffer()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_OTHER_BLOCKED;error="+sinkGate.blockedOther()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_INVALIDATED;error="+sinkGate.invalidated()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_START_FRAME;error="+sinkGate.startFrame()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=SINK_HEAD_ADVANCE;error="+sinkGate.playedFrames()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=CLIP_WINDOW_HEAD_FRAMES;error="+
                Math.min(sinkGate.playedFrames(),mixer.frames())+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=CLIP_FINISHED;error="+
                ("FADED_TO_ORIGINAL".equals(mixer.transition())?"TRUE":"FALSE")+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=FORMAT;error="+mixer.format()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=START_POSITION;error=FIRST_PCM_READY_WRITE;thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=COMPLETED;error="+
                (mixer.completed()?"TRUE":"FALSE")+";thread=OTHER"
        };
    }

    /** Coarse audio energy: no samples or signed URL logged. */
    private static String pcmEnergyBand(DecodedAudio decoded) {
        byte[] pcm=decoded.pcm;
        long squareSum=0;
        int sampled=0, peak=0;
        for(int i=0;i+1<pcm.length;i+=64) {
            short sample=(short)((pcm[i]&255)|((pcm[i+1]&255)<<8));
            int a=Math.abs((int)sample);
            peak=Math.max(peak,a);
            squareSum+=(long)a*a;
            sampled++;
        }
        double rms=Math.sqrt(squareSum/(double)Math.max(1,sampled));
        if(peak<64 || rms<20)return "NEAR_SILENT";
        if(rms<300)return "LOW";
        if(rms<3000)return "MID";
        return "HIGH";
    }

    private static byte[] readSignedAudio(String url,String mime) throws IOException {
        NativeExoAlternateByteRoute.HttpsCursor cursor=
            new NativeExoAlternateByteRoute.HttpsCursor(url,mime);
        try {
            long length=cursor.open(0);
            if(length<4096 || length>MAX_ENCODED_BYTES)
                throw new IOException("bounded_owner_audio_only");
            byte[] out=new byte[(int)length];
            int pos=0;
            while(pos<out.length) {
                int n=cursor.read(out,pos,Math.min(32768,out.length-pos));
                if(n<=0)throw new IOException("signed_audio_incomplete");
                pos+=n;
            }
            return out;
        } finally {cursor.close();}
    }

    private static final class MemoryMediaSource extends MediaDataSource {
        private final byte[] data;
        MemoryMediaSource(byte[] bytes){data=bytes;}
        @Override public int readAt(long offset,byte[] buffer,int dest,int len) {
            if(offset<0 || dest<0 || len<0 || dest>buffer.length-len
                    || offset>data.length)return -1;
            if(offset==data.length)return -1;
            int n=(int)Math.min((long)len,data.length-offset);
            System.arraycopy(data,(int)offset,buffer,dest,n);
            return n;
        }
        @Override public long getSize(){return data.length;}
        @Override public void close(){}
    }
    private static final class DecodedAudio {
        final byte[] pcm;
        final int rate,channels;
        DecodedAudio(byte[] pcm,int rate,int channels) {
            this.pcm=pcm;this.rate=rate;this.channels=channels;
        }
    }

    private static DecodedAudio decode(byte[] audio) throws Exception {
        MediaExtractor extractor=new MediaExtractor();
        MediaCodec decoder=null;
        try {
            extractor.setDataSource(new MemoryMediaSource(audio));
            MediaFormat track=null;
            for(int i=0;i<extractor.getTrackCount();i++) {
                MediaFormat f=extractor.getTrackFormat(i);
                String mime=f.getString(MediaFormat.KEY_MIME);
                if(mime!=null && mime.startsWith("audio/")) {
                    extractor.selectTrack(i);
                    track=f;
                    break;
                }
            }
            if(track==null)throw new IOException("no_audio_track");
            String mime=track.getString(MediaFormat.KEY_MIME);
            if(mime==null || !mime.startsWith("audio/"))
                throw new IOException("audio_decoder_missing");
            decoder=MediaCodec.createDecoderByType(mime);
            decoder.configure(track,null,null,0);
            decoder.start();
            MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            ByteArrayOutputStream out=new ByteArrayOutputStream(800_000);
            boolean inputEnded=false;
            int rate=0,channels=0,rounds=0;
            long deadline=android.os.SystemClock.elapsedRealtime()+18000;
            while(out.size()<MAX_PCM_BYTES && rounds++<2500
                    && android.os.SystemClock.elapsedRealtime()<deadline) {
                if(!inputEnded) {
                    int inIndex=decoder.dequeueInputBuffer(5000);
                    if(inIndex>=0) {
                        ByteBuffer input=decoder.getInputBuffer(inIndex);
                        if(input==null)throw new IOException("input_missing");
                        input.clear();
                        int bytes=extractor.readSampleData(input,0);
                        if(bytes<0) {
                            decoder.queueInputBuffer(inIndex,0,0,0,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputEnded=true;
                        } else {
                            long timestamp=extractor.getSampleTime();
                            decoder.queueInputBuffer(inIndex,0,bytes,
                                Math.max(0,timestamp),0);
                            extractor.advance();
                        }
                    }
                }
                int outIndex=decoder.dequeueOutputBuffer(info,5000);
                if(outIndex==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED
                        || outIndex>=0 && rate==0) {
                    MediaFormat format=decoder.getOutputFormat();
                    rate=format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    channels=format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    int encoding=format.containsKey(MediaFormat.KEY_PCM_ENCODING)
                        ?format.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        :AudioFormat.ENCODING_PCM_16BIT;
                    if(rate<8000 || rate>192000
                            || (channels!=1 && channels!=2)
                            || encoding!=AudioFormat.ENCODING_PCM_16BIT)
                        throw new IOException("unsupported_decoded_pcm");
                }
                if(outIndex>=0) {
                    ByteBuffer output=decoder.getOutputBuffer(outIndex);
                    if(output!=null && info.size>0 && rate>0) {
                        int maxClipBytes=(int)Math.min((long)MAX_PCM_BYTES,
                            (long)rate*channels*2*CLIP_SECONDS);
                        int left=maxClipBytes-out.size();
                        int count=Math.min(info.size,Math.max(0,left));
                        count-=count%(channels*2);
                        if(count>0) {
                            output.position(info.offset);
                            byte[] bytes=new byte[count];
                            output.get(bytes);
                            out.write(bytes);
                        }
                    }
                    boolean eos=(info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                    decoder.releaseOutputBuffer(outIndex,false);
                    if(eos || rate>0 && out.size()>=(long)rate*channels*2*CLIP_SECONDS)
                        break;
                }
            }
            if(rate<=0 || channels<=0 || out.size()<rate*channels*2)
                throw new IOException("insufficient_decoded_pcm");
            return new DecodedAudio(out.toByteArray(),rate,channels);
        } finally {
            if(decoder!=null) {
                try {decoder.stop();}catch(Exception ignored){}
                decoder.release();
            }
            extractor.release();
        }
    }
}
