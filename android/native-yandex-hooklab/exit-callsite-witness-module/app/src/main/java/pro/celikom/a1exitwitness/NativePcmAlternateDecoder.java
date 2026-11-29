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
 * BETA50, private owner-only: decode the authenticated signed ALTERNATE MP3
 * into a bounded PCM clip OFF the AudioTrack thread. Then the existing
 * publisher AudioTrack.write remains the sole output clock. No second player,
 * audio session, network request or decoder work on the output callback.
 *
 * Bounded PCM proof; crossfades are driven by ACTUALLY accepted AudioTrack bytes.
 * If PCM is late at the first eligible output write, never inject mid-song.
 */
final class NativePcmAlternateDecoder {
    static final int MAX_ENCODED_BYTES=14_000_000;
    private static final int MAX_PCM_BYTES=2_400_000;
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
    private volatile String stage="IDLE";
    private volatile int pcmWrites;
    private volatile long decoderGeneration=-1;
    private boolean missedOpening, started;
    private Object selectedSink;

    /**
     * Owner-authenticated early predecode: inert until exact source lineage
     * admits the SAME signed grant and its current setter generation.
     */
    void warm(NativeGrantContract.Grant grant) {
        if(grant==null || !NativeTrackIdBetaPolicy.RAMIL_AU.equals(grant.trackId)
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
                            && !missedOpening && !mixer.isReady(decoderGeneration)
                            && mixer.load(decoderGeneration,decoded.pcm,decoded.rate,
                                decoded.channels))stage="PCM_READY";
                }
            }catch(Throwable ignored) { /* Fail open; signed URL never logged. */ }
        });
    }

    void approved(NativeGrantContract.Grant grant,long generation) {
        if(grant==null || !NativeTrackIdBetaPolicy.RAMIL_AU.equals(grant.trackId)
                || !"audio/mpeg".equals(grant.mimeType)
                || grant.audioUrl==null || grant.audioUrl.isEmpty()
                || generation<0)return;
        long token=epoch.incrementAndGet();
        decoderGeneration=generation;
        synchronized(this) {
            mixer.reset(generation);
            missedOpening=false; started=false; selectedSink=null; pcmWrites=0;
            activeUrl=grant.audioUrl;
            if(grant.audioUrl.equals(warmUrl) && warmDecoded!=null
                    && android.os.SystemClock.elapsedRealtime()-warmAtMs<30000
                    && mixer.load(generation,warmDecoded.pcm,warmDecoded.rate,
                        warmDecoded.channels)) {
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
                if(epoch.get()!=token)return;
                stage="DECODE_STARTED";
                DecodedAudio decoded=decode(encoded);
                if(epoch.get()!=token)return;
                if(mixer.isReady(generation))return; // identical early warm already loaded
                if(mixer.load(generation,decoded.pcm,decoded.rate,decoded.channels))
                    stage="PCM_READY";
                else if(!mixer.completed())stage="DECODE_FAILED";
            } catch(Throwable failure) {
                if(epoch.get()==token)stage=encoded==null
                    ?"DOWNLOAD_REJECTED":"DECODE_FAILED";
            }
        });
    }

    synchronized void revoke() {
        epoch.incrementAndGet();
        decoderGeneration=-1;
        mixer.revoke();
        selectedSink=null; activeUrl=null;
        warmEpoch.incrementAndGet();
        warmUrl=null; warmDecoded=null;
        stage="REVOKED";
    }
    synchronized void sinkInvalidated(Object sink) {
        if(sink==null || sink!=selectedSink)return;
        mixer.revoke();
        selectedSink=null;
        missedOpening=true;
        stage="SINK_FLUSH_STOP_RELEASE";
    }
    long expectedGeneration(){return decoderGeneration;}
    /**
     * Only the first eligible, ready write may begin a clip. No retroactive
     * beginning after a late download. One exact AudioTrack object per grant.
     */
    synchronized boolean prepare(ByteBuffer audio,int size,int rate,int channels,
            long currentGeneration,Object sink) {
        if(currentGeneration!=decoderGeneration || decoderGeneration<0 || sink==null)
            return false;
        if(!started) {
            if(missedOpening)return false;
            if(!mixer.isReady(currentGeneration)) {
                missedOpening=true; stage="NOT_READY_AT_FIRST_WRITE";
                return false;
            }
            selectedSink=sink;
        }
        if(sink!=selectedSink) {
            stage="OTHER_SINK_BLOCKED"; return false;
        }
        boolean prepared=mixer.prepare(audio,size,rate,channels,currentGeneration);
        if(prepared) {
            started=true;
            stage="PCM_PREPARED";
        } else if(!started) {
            // Unsupported first output buffer must never cause a late start.
            missedOpening=true; selectedSink=null;
            stage="OUTPUT_SHAPE_UNSUPPORTED_AT_START";
        }
        return prepared;
    }
    synchronized void finish(int nativeResult) {
        mixer.finish(nativeResult);
        pcmWrites=mixer.writes();
        if(nativeResult<0 || mixer.failedWrites()>0)stage="WRITE_FAILED";
        else if(mixer.completed())stage="PCM_DONE";
        else if(nativeResult==0)stage="WRITE_ZERO_RETRY";
        else if(mixer.partialWrites()>0)stage="WRITE_PARTIAL";
        else stage="PCM_USED";
    }
    String[] diagnosticLines(){
        long f=mixer.frames();
        String count=f==0?"NONE":f<48000?"FEW":"MANY";
        return new String[]{
            "event=AUDIO_OWNER_PCM_TRIAL;origin=STAGE;error="+stage+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=OUTPUT_WRITES;error="+
                (pcmWrites==0?"NONE":pcmWrites<5?"FEW":"MANY")+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=OUTPUT_FRAMES;error="+count+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ACCEPTED_BYTES;error="+mixer.acceptedBytes()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=WRITE_ATTEMPTS;error="+mixer.attempts()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=PARTIAL_WRITES;error="+mixer.partialWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=ZERO_WRITES;error="+mixer.zeroWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=FAILED_WRITES;error="+mixer.failedWrites()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=TRANSITION;error="+mixer.transition()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=FORMAT;error="+mixer.format()+";thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=START_POSITION;error=UNKNOWN;thread=OTHER",
            "event=AUDIO_OWNER_PCM_TRIAL;origin=COMPLETED;error="+
                (mixer.completed()?"TRUE":"FALSE")+";thread=OTHER"
        };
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
                            (long)rate*channels*2*4);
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
                    if(eos || rate>0 && out.size()>=rate*channels*2*4)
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
