package pro.celikom.a1exitwitness;

/*
 * A1-333 RETIREMENT CANDIDATE: intentionally excluded from the MAINLINE-1
 * owner APK. Source and isolated JVM tests remain in the repository so the
 * next cleanup pass can review/delete them with provenance. Do not re-enable
 * by widening the Gradle include filters.
 */

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * BETA48 owner-only one-shot acoustic path experiment. Only a small PCM16
 * output window is replaced. No URLs, metadata, input decoding or network.
 * An approved source alone is not proof of actual selected PCM; hearing the
 * tone establishes only that this platform sink path is reachable.
 */
final class NativePcmProbe {
    static final int TONE_HZ=1000;
    private static final int DURATION_MS=700;
    private static final int AMPLITUDE=5300;
    private boolean armed,finished;
    private long writtenFrames;
    private int sampleRate;

    synchronized void armOnce() {
        if(!finished)armed=true;
    }
    synchronized void stop() {
        armed=false;
    }
    synchronized boolean finished() {return finished;}
    synchronized long writtenFrames() {return writtenFrames;}

    // Only overwrite bytes the caller explicitly asked AudioTrack to consume.
    // Buffer position/limit/order must never be changed.
    synchronized int replacePcm16(ByteBuffer buffer,int bytes,int rate,int channels) {
        if(!armed || finished || buffer==null || buffer.isReadOnly()
                || rate<8000 || rate>192000 || channels<1 || channels>8
                || bytes<=0 || bytes>buffer.remaining()
                || writtenFrames>0 && sampleRate!=rate)return 0;
        int frameSize=channels*2;
        long maxFrames=(long)rate*DURATION_MS/1000;
        if(writtenFrames>=maxFrames) {finished=true;armed=false;return 0;}
        int frames=(int)Math.min(bytes/frameSize,maxFrames-writtenFrames);
        if(frames<=0)return 0;
        sampleRate=rate;
        try {
            ByteBuffer out=buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            int start=buffer.position();
            for(int f=0;f<frames;f++) {
                long n=writtenFrames+f;
                short pcm=(short)Math.round(AMPLITUDE*Math.sin(
                    (2.0*Math.PI*TONE_HZ*n)/rate));
                for(int ch=0;ch<channels;ch++)
                    out.putShort(start+(f*channels+ch)*2,pcm);
            }
            writtenFrames+=frames;
            if(writtenFrames>=maxFrames) {finished=true;armed=false;}
            return frames*frameSize;
        } catch(RuntimeException rejected) {
            // This is a private test signal. Never fail a real player write.
            armed=false;
            return 0;
        }
    }
}
