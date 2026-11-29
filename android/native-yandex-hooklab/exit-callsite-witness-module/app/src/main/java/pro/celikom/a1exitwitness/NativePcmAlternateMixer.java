package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Owner-only PCM16 crossfade on the publisher's existing AudioTrack clock. */
final class NativePcmAlternateMixer {
    static final int FADE_MS = 90;
    private static final int MAX_WRITE_BYTES = 65536;
    private long generation = -1;
    private byte[] source;
    private int sourceRate, sourceChannels, sinkRate, sinkChannels;
    private long acceptedBytes;
    private int acceptedWrites, partialWrites, zeroWrites, failedWrites, attempts;
    private boolean completed;
    private String transition = "NONE";
    // Reused scratch: restore caller bytes even when a native write is partial.
    private byte[] original = new byte[0];
    private ByteBuffer pendingBuffer;
    private int pendingPosition, pendingSize, pendingFrameBytes;
    private long pendingStart, pendingGeneration;
    private final byte[] partialFrame = new byte[4];
    private final byte[] pendingTail = new byte[4];
    private int pendingTailStart = -1;
    private boolean partialFrameValid;

    synchronized void reset(long nextGeneration) {
        generation=nextGeneration; source=null;
        sourceRate=sourceChannels=sinkRate=sinkChannels=0;
        acceptedBytes=0; acceptedWrites=partialWrites=zeroWrites=failedWrites=attempts=0;
        completed=false; transition="NONE"; partialFrameValid=false;
    }
    synchronized void revoke() {
        generation=-1; source=null; completed=true; transition="REVOKED";
    }
    synchronized long generation() {return generation;}
    synchronized boolean isReady(long expected) {
        return generation==expected && source!=null && !completed;
    }
    synchronized boolean load(long expected,byte[] pcm,int rate,int channels) {
        if(expected!=generation || pcm==null || pcm.length<4096
                || rate<8000 || rate>192000 || (channels!=1 && channels!=2)
                || pcm.length%(2*channels)!=0 || source!=null)return false;
        source=pcm; sourceRate=rate; sourceChannels=channels;
        return true;
    }
    synchronized int writes() {return acceptedWrites;}
    synchronized int partialWrites() {return partialWrites;}
    synchronized int zeroWrites() {return zeroWrites;}
    synchronized int failedWrites() {return failedWrites;}
    synchronized int attempts() {return attempts;}
    synchronized long frames() {
        return sinkChannels==0?0:acceptedBytes/(sinkChannels*2);
    }
    synchronized long acceptedBytes() {return acceptedBytes;}
    synchronized boolean completed() {return completed;}
    synchronized String transition() {return transition;}
    synchronized String format() {
        return sourceRate+"HZ_"+sourceChannels+"CH_TO_"+sinkRate+"HZ_"+sinkChannels+"CH";
    }
    private long totalFrames() {
        long frames=source.length/(2*sourceChannels);
        return (long)Math.floor((frames-1)*(double)sinkRate/sourceRate);
    }
    private short sample(long outFrame,int channel) {
        double index=outFrame*((double)sourceRate/sinkRate);
        int a=(int)index, b=Math.min(source.length/(2*sourceChannels)-1,a+1);
        int sc=sourceChannels==1?0:Math.min(channel,sourceChannels-1);
        int x=2*(a*sourceChannels+sc), y=2*(b*sourceChannels+sc);
        short u=(short)((source[x]&255)|((source[x+1]&255)<<8));
        short v=(short)((source[y]&255)|((source[y+1]&255)<<8));
        return (short)Math.round(u+(v-u)*(index-a));
    }
    private static short clamp(double value) {
        return (short)Math.max(-32768,Math.min(32767,Math.round(value)));
    }
    /**
     * Render only to the caller's requested slice. No source cursor advances
     * until finish() observes the actual native AudioTrack.write result.
     * The owner thread must call finish() in finally after chain.proceed().
     */
    synchronized boolean prepare(ByteBuffer output,int byteCount,int rate,int channels,
            long expectedGeneration) {
        if(!isReady(expectedGeneration) || pendingBuffer!=null || output==null
                || output.isReadOnly() || rate<8000 || rate>192000
                || (channels!=1 && channels!=2) || byteCount<=0
                || byteCount>output.remaining() || byteCount>MAX_WRITE_BYTES)return false;
        if(sinkRate!=0 && (sinkRate!=rate || sinkChannels!=channels)) {
            transition="FORMAT_CHANGED"; return false;
        }
        int frameBytes=channels*2;
        if(sinkRate==0) {sinkRate=rate; sinkChannels=channels;}
        long total=totalFrames();
        if(acceptedBytes/frameBytes>=total) {
            completed=true; source=null; transition="FADED_TO_ORIGINAL"; return false;
        }
        if(original.length<byteCount) original=new byte[byteCount];
        int start=output.position();
        ByteBuffer copy=output.duplicate();
        copy.get(original,0,byteCount);
        pendingBuffer=output; pendingPosition=start; pendingSize=byteCount;
        pendingStart=acceptedBytes; pendingFrameBytes=frameBytes;
        pendingGeneration=generation;
        attempts++;
        pendingTailStart=-1;
        try {
        ByteBuffer dst=output.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int offset=0;
        int offsetWithinFrame=(int)(acceptedBytes%frameBytes);
        if(offsetWithinFrame!=0) {
            if(!partialFrameValid) {transition="PARTIAL_FRAME_UNKNOWN";return true;}
            int take=Math.min(byteCount,frameBytes-offsetWithinFrame);
            for(int j=0;j<take;j++)
                dst.put(start+j,partialFrame[offsetWithinFrame+j]);
            offset=take;
        }
        int fadeFrames=Math.max(1,rate*FADE_MS/1000);
        for(;offset+frameBytes<=byteCount;offset+=frameBytes) {
            long frame=(pendingStart+offset)/frameBytes;
            if(frame>=total)break; // remainder is original in SAME write
            double in=Math.min(1.0,frame/(double)fadeFrames);
            double out=Math.min(1.0,(total-1-frame)/(double)fadeFrames);
            double weight=Math.max(0,Math.min(in,out));
            for(int ch=0;ch<channels;ch++) {
                int position=start+offset+ch*2;
                short regular=dst.getShort(position);
                short alternate=sample(frame,ch);
                dst.putShort(position,clamp(regular*(1-weight)+alternate*weight));
            }
        }
        // A short native write may leave the caller at a non-frame boundary.
        // When a subsequent request ends mid-frame, peek at its next bytes
        // (never modify them) to render an identical partial sample.
        if(offset<byteCount && offset+frameBytes>byteCount
                && start+offset+frameBytes<=output.capacity()
                && (pendingStart+offset)/frameBytes<total) {
            ByteBuffer peek=output.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            peek.limit(output.capacity());
            long frame=(pendingStart+offset)/frameBytes;
            double in=Math.min(1.0,frame/(double)fadeFrames);
            double out=Math.min(1.0,(total-1-frame)/(double)fadeFrames);
            double weight=Math.max(0,Math.min(in,out));
            for(int ch=0;ch<channels;ch++) {
                short regular=peek.getShort(start+offset+ch*2);
                short alternate=sample(frame,ch);
                short mixed=clamp(regular*(1-weight)+alternate*weight);
                pendingTail[ch*2]=(byte)mixed;
                pendingTail[ch*2+1]=(byte)(mixed>>>8);
            }
            pendingTailStart=offset;
            for(int j=0;j<byteCount-offset;j++)
                dst.put(start+offset+j,pendingTail[j]);
        }
        if("NONE".equals(transition))transition="CROSSFADE_IN";
        return true;
        } catch(RuntimeException failure) {
            // Fail open even if rendering rejects an unusual direct ByteBuffer.
            try {
                ByteBuffer restore=output.duplicate();
                restore.position(start);
                restore.put(original,0,byteCount);
            } catch(RuntimeException ignored) { }
            pendingBuffer=null; pendingSize=0;
            source=null; completed=true; transition="RENDER_FAILED";
            return false;
        }
    }
    /**
     * result is native accepted byte count; a negative result or exception
     * revokes the experiment rather than pretending the write succeeded.
     */
    synchronized void finish(int result) {
        if(pendingBuffer==null)return;
        try {
            // A blocking native write can finish after Stop/Next/another grant.
            // Always restore its caller buffer, never charge its bytes to a
            // different source generation.
            if(pendingGeneration!=generation)return;
            int accepted=result<0?0:Math.min(result,pendingSize);
            if(result<0 || result>pendingSize) {
                failedWrites++; completed=true; source=null; transition="WRITE_FAILURE";
            } else {
                if(result==0)zeroWrites++;
                else {
                    acceptedWrites++;
                    if(result<pendingSize)partialWrites++;
                    long newBytes=acceptedBytes+accepted;
                    int remainder=(int)(newBytes%pendingFrameBytes);
                    if(remainder!=0) {
                        int frameStart=result-remainder;
                        if(frameStart>=0 && frameStart+pendingFrameBytes<=pendingSize) {
                            ByteBuffer from=pendingBuffer.duplicate();
                            for(int j=0;j<pendingFrameBytes;j++)
                                partialFrame[j]=from.get(pendingPosition+frameStart+j);
                            partialFrameValid=true;
                        } else if(frameStart==pendingTailStart && pendingTailStart>=0) {
                            System.arraycopy(pendingTail,0,partialFrame,0,pendingFrameBytes);
                            partialFrameValid=true;
                        } else if(!partialFrameValid) {
                            completed=true; source=null; transition="PARTIAL_FRAME_UNKNOWN";
                        }
                    } else partialFrameValid=false;
                    acceptedBytes=newBytes;
                    if(source!=null && acceptedBytes/pendingFrameBytes>=totalFrames()) {
                        completed=true; source=null; transition="FADED_TO_ORIGINAL";
                    } else if(!completed)transition="ALTERNATE_RUNNING";
                }
            }
        } finally {
            // Restore the exact original bytes, preserving position/limit/order,
            // including the unconsumed suffix after a partial/nonblocking write.
            ByteBuffer restore=pendingBuffer.duplicate();
            restore.position(pendingPosition);
            restore.put(original,0,pendingSize);
            pendingBuffer=null; pendingSize=0;
        }
    }
}
