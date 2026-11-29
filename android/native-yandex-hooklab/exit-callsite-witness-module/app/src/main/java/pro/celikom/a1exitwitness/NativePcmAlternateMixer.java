package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Owner-only finite decoded-audio clip. All rendering is on the existing player AudioTrack. */
final class NativePcmAlternateMixer {
    static final int MAX_CLIP_MS = 3000;
    private static final int FADE_MS = 18;
    private volatile long generation = -1;
    private byte[] source;
    private int sourceRate, sourceChannels;
    private int sinkRate, sinkChannels;
    private long emitted;
    private boolean completed;
    private int acceptedWrites;

    synchronized void reset(long nextGeneration) {
        generation=nextGeneration;
        source=null;
        sourceRate=sourceChannels=sinkRate=sinkChannels=0;
        emitted=0;
        completed=false;
        acceptedWrites=0;
    }
    synchronized void revoke() {generation=-1;source=null;completed=true;}
    synchronized long generation() {return generation;}
    synchronized boolean isReady(long expected) {
        return generation==expected && source!=null && !completed;
    }
    synchronized boolean load(long expected,byte[] pcm,int rate,int channels) {
        if(expected!=generation || pcm==null || pcm.length<4096
                || rate<8000 || rate>192000 || (channels!=1 && channels!=2)
                || pcm.length%(2*channels)!=0 || source!=null)return false;
        source=pcm; sourceRate=rate;sourceChannels=channels;
        return true;
    }
    synchronized int writes() {return acceptedWrites;}
    synchronized long frames() {return emitted;}
    synchronized boolean completed() {return completed;}

    synchronized int replace(ByteBuffer output,int byteCount,int rate,int channels,
            long expectedGeneration) {
        if(!isReady(expectedGeneration) || output==null || output.isReadOnly()
                || rate<8000 || rate>192000 || (channels!=1 && channels!=2)
                || byteCount<=0 || byteCount>output.remaining())return 0;
        if(sinkRate!=0 && (sinkRate!=rate || sinkChannels!=channels))return 0;
        int availableFrames=source.length/(2*sourceChannels);
        int requestedFrames=byteCount/(2*channels);
        if(requestedFrames<=0)return 0;
        long maxFrames=(long)rate*MAX_CLIP_MS/1000;
        double step=(double)sourceRate/rate;
        long availableOutputFrames=(long)Math.floor((availableFrames-1)/step);
        long limit=Math.min(maxFrames,availableOutputFrames);
        if(limit<=emitted) {completed=true;source=null;return 0;}
        int frames=(int)Math.min((long)requestedFrames,limit-emitted);
        ByteBuffer dst=output.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int start=output.position();
        int fadeFrames=Math.max(1,rate*FADE_MS/1000);
        for(int frame=0;frame<frames;frame++) {
            long outputFrame=emitted+frame;
            double inputFrame=outputFrame*step;
            int first=(int)inputFrame;
            int next=Math.min(availableFrames-1,first+1);
            double fraction=inputFrame-first;
            double fade=Math.min(1.0,
                    Math.min((double)outputFrame/fadeFrames,
                             (double)(limit-outputFrame-1)/fadeFrames));
            for(int ch=0;ch<channels;ch++) {
                int srcCh=sourceChannels==1?0:Math.min(ch,sourceChannels-1);
                int p=2*(first*sourceChannels+srcCh);
                int q=2*(next*sourceChannels+srcCh);
                short x=(short)((source[p]&255)|source[p+1]<<8);
                short y=(short)((source[q]&255)|source[q+1]<<8);
                int value=(int)Math.round(((1-fraction)*x+fraction*y)*fade);
                short signed=(short)Math.max(-32768,Math.min(32767,value));
                dst.putShort(start+(frame*channels+ch)*2,signed);
            }
        }
        sinkRate=rate;sinkChannels=channels;
        emitted+=frames;acceptedWrites++;
        if(emitted>=limit){completed=true;source=null;}
        return frames*channels*2;
    }
}
