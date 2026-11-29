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
    private long acceptedBytes, sourceOffsetFrames;
    // Read-only comparison of genuinely accepted PCM after the 700ms tone.
    // No original/alternate samples are retained in diagnostics.
    private long comparedSamples, comparedDiff, comparedOriginal, comparedOutput;
    private int acceptedWrites, partialWrites, zeroWrites, failedWrites, attempts;
    private boolean completed;
    private String transition = "NONE";
    // Scratch retains pristine caller bytes so rejected/unaccepted writes are restored.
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
        acceptedBytes=0; sourceOffsetFrames=0; acceptedWrites=partialWrites=zeroWrites=failedWrites=attempts=0;
        comparedSamples=comparedDiff=comparedOriginal=comparedOutput=0;
        completed=false; transition="NONE"; partialFrameValid=false;
    }
    synchronized void revoke() {
        generation=-1; source=null; completed=true;
        if(!"FADED_TO_ORIGINAL".equals(transition))transition="REVOKED";
    }
    synchronized long generation() {return generation;}
    synchronized boolean isReady(long expected) {
        return generation==expected && source!=null && !completed;
    }
    synchronized boolean load(long expected,byte[] pcm,int rate,int channels) {
        if(expected!=generation || completed || pcm==null || pcm.length<4096
                || rate<8000 || rate>192000 || (channels!=1 && channels!=2)
                || pcm.length%(2*channels)!=0 || source!=null)return false;
        source=pcm; sourceRate=rate; sourceChannels=channels;
        return true;
    }
    synchronized boolean startAtFrame(long expected,long offset,int rate,int channels) {
        if(!isReady(expected) || acceptedBytes!=0 || pendingBuffer!=null
                || offset<0 || rate<8000 || rate>192000
                || (channels!=1 && channels!=2))return false;
        sinkRate=rate; sinkChannels=channels; sourceOffsetFrames=offset;
        if(totalFrames()<=offset+rate*FADE_MS/1000) {
            source=null; completed=true; transition="OPENING_WINDOW_EXPIRED";
            return false;
        }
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
    /** Coarse difference only for bytes AudioTrack actually accepted, after tone. */
    synchronized String acceptedPcmContrast() {
        if(comparedSamples<64)return "INSUFFICIENT";
        double ratio=comparedDiff/(double)Math.max(1,comparedOriginal+comparedOutput);
        return ratio<0.08?"VERY_CLOSE":ratio<0.35?"MODERATE":"LARGE";
    }
    synchronized String acceptedPcmLevel() {
        if(comparedSamples<64)return "INSUFFICIENT";
        double relative=(comparedOutput+1.0)/(comparedOriginal+1.0);
        return relative<0.2?"MUCH_QUIETER":relative<0.6?"QUIETER":
            relative>5?"MUCH_LOUDER":relative>1.7?"LOUDER":"SIMILAR";
    }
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
        short alternate=(short)Math.round(u+(v-u)*(index-a));
        // BETA54 positive control: BETA48's known 1000 Hz / 5300 amplitude
        // signal for 700ms in the SAME accepted-byte-driven PCM path.
        // Unlike the old one-shot hook, zero/partial native writes cannot
        // consume the tone before AudioTrack accepts the bytes.
        long toneEnd=7L*sinkRate/10L;
        if(outFrame>=toneEnd)return alternate;
        long blend=Math.max(1,3L*sinkRate/100L);
        double alternateWeight=Math.max(0,Math.min(1,
                (outFrame-(toneEnd-blend))/(double)blend));
        double tone=5300.0*Math.sin(2*Math.PI*1000*outFrame/sinkRate);
        return clamp(tone*(1-alternateWeight)+alternate*alternateWeight);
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
        if(sourceOffsetFrames+acceptedBytes/frameBytes>=total) {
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
            long frame=sourceOffsetFrames+(pendingStart+offset)/frameBytes;
            if(frame>=total)break; // remainder is original in SAME write
            double in=Math.min(1.0,(frame-sourceOffsetFrames)/(double)fadeFrames);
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
                && sourceOffsetFrames+(pendingStart+offset)/frameBytes<total) {
            ByteBuffer peek=output.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            peek.limit(output.capacity());
            long frame=sourceOffsetFrames+(pendingStart+offset)/frameBytes;
            double in=Math.min(1.0,(frame-sourceOffsetFrames)/(double)fadeFrames);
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
                    // Compare only the *accepted* modified PCM against the
                    // captured original, skipping the initial diagnostic tone.
                    // Bounded stride: no raw sample is recorded/exported.
                    if(sinkRate>0 && pendingFrameBytes>=2) {
                        int stride=pendingFrameBytes*64;
                        for(int j=0;j+1<accepted;j+=stride) {
                            long frame=(pendingStart+j)/pendingFrameBytes;
                            if(frame<8L*sinkRate/10L)continue;
                            int p=pendingPosition+j;
                            short modified=(short)((pendingBuffer.get(p)&255)
                                |((pendingBuffer.get(p+1)&255)<<8));
                            short pristine=(short)((original[j]&255)
                                |((original[j+1]&255)<<8));
                            comparedSamples++;
                            comparedDiff+=Math.abs((int)modified-pristine);
                            comparedOriginal+=Math.abs((int)pristine);
                            comparedOutput+=Math.abs((int)modified);
                        }
                    }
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
                    if(source!=null && sourceOffsetFrames+acceptedBytes/pendingFrameBytes>=totalFrames()) {
                        completed=true; source=null; transition="FADED_TO_ORIGINAL";
                    } else if(!completed)transition="ALTERNATE_RUNNING";
                }
            }
        } finally {
            // BETA53: match BETA48's persistent PCM mutation on bytes that
            // AudioTrack actually accepted. BETA49-52 restored those bytes
            // before the caller could reuse/read its own PCM buffer.
            // Failed, zero and superseded writes still restore everything.
            // For short writes, restore the unaccepted suffix to avoid
            // repeatedly crossfading caller data on retry.
            int kept=pendingGeneration==generation && result>0
                    && result<=pendingSize ? result : 0;
            ByteBuffer restore=pendingBuffer.duplicate();
            restore.position(pendingPosition+kept);
            restore.put(original,kept,pendingSize-kept);
            pendingBuffer=null; pendingSize=0;
        }
    }

    /** Track only a fresh, advancing output clock within the admitted grant. */
    static final class SinkGate {
        private static final int MAX_SINKS=8;
        private static final class Sink {
            final int id, rate, channels;
            long accepted, head;
            boolean played, playing, invalid;
            Sink(int id,int rate,int channels,long head) {
                this.id=id;this.rate=rate;this.channels=channels;this.head=head;
                invalid=head!=0;
            }
        }
        private final java.util.IdentityHashMap<Object,Sink> sinks=new java.util.IdentityHashMap<>();
        private long generation=-1, startFrame=-1, playedFrames;
        private Object selected;
        private int selectedId, rejectedPrebuffer, blockedOther, invalidated, playEvents;
        private String terminal="NONE", last="NONE", lastLifecycle="NONE";
        void reset(long gen) {
            sinks.clear();generation=gen;selected=null;selectedId=0;startFrame=-1;
            playedFrames=0;rejectedPrebuffer=blockedOther=invalidated=playEvents=0;
            terminal=last=lastLifecycle="NONE";
        }
        private void end(String reason) {
            if("NONE".equals(terminal))terminal=reason;
        }
        private Sink sample(long gen,Object key,int rate,int channels,long head,boolean playing) {
            if(gen!=generation || gen<0 || key==null || head<0 || rate<8000
                    || rate>192000 || (channels!=1 && channels!=2))return null;
            Sink s=sinks.get(key);
            if(s==null) {
                if(sinks.size()>=MAX_SINKS) {end("SINK_LIMIT");return null;}
                s=new Sink(sinks.size()+1,rate,channels,head);
                sinks.put(key,s);
            }
            if(s.rate!=rate || s.channels!=channels || head<s.head) {
                s.invalid=true;
                if(key==selected)end("CLOCK_DISCONTINUITY");
            }
            s.head=head;s.playing=playing;
            if(key==selected && startFrame>=0)
                playedFrames=Math.max(playedFrames,Math.max(0,head-startFrame));
            return s;
        }
        void play(long gen,Object key,int rate,int channels,long head) {
            Sink s=sample(gen,key,rate,channels,head,true);
            if(s==null || s.invalid)return;
            s.played=true;playEvents++;last="PLAY_OBSERVED";
            if(selected!=null && selected!=key)end("COMPETING_PLAY");
        }
        void lifecycle(Object key,String method,long head) {
            Sink s=sinks.get(key);
            if(s==null)return;
            if(head>=s.head) {
                s.head=head;
                if(key==selected && startFrame>=0)
                    playedFrames=Math.max(playedFrames,Math.max(0,head-startFrame));
            }
            s.playing=false;lastLifecycle="S"+s.id+"_"+method;
            if("PAUSE".equals(method))return;
            s.invalid=true;invalidated++;
            if(key==selected)end("SINK_"+method);
        }
        void revoke() {end("OWNER_REVOKE");generation=-1;}
        long choose(long gen,Object key,int rate,int channels,long head,boolean playing,boolean ready) {
            Sink s=sample(gen,key,rate,channels,head,playing);
            if(s==null || s.invalid || ended())return -1;
            if(selected!=null) {
                if(selected!=key) {blockedOther++;last="OTHER_SINK_BLOCKED";return -1;}
                if(!playing)return -1;
                return startFrame;
            }
            if(!playing || !s.played || head==0) {
                rejectedPrebuffer++;last="WAIT_PLAY_HEAD";return -1;
            }
            for(java.util.Map.Entry<Object,Sink> item:sinks.entrySet()) {
                Sink other=item.getValue();
                if(item.getKey()!=key && other.played && other.playing && !other.invalid) {
                    blockedOther++;last="AMBIGUOUS_PLAYING_SINKS";return -1;
                }
            }
            long frames=s.accepted/(2*channels);
            if(s.accepted%(2*channels)!=0 || head>frames || frames>2L*rate) {
                s.invalid=true;last="OPENING_CLOCK_UNVERIFIED";return -1;
            }
            if(!ready) {last="WAIT_PCM_READY";return -1;}
            selected=key;selectedId=s.id;startFrame=frames;last="ACTIVE_SINK_SELECTED";
            return frames;
        }
        void accepted(long gen,Object key,int result,int requested,long head,boolean playing) {
            if(gen!=generation || gen<0)return;
            Sink s=sinks.get(key);
            if(s==null || s.invalid)return;
            if(result<0 || result>requested) {
                s.invalid=true;
                if(key==selected)end("WRITE_FAILURE");
                return;
            }
            s.accepted+=result;
            sample(gen,key,s.rate,s.channels,head,playing);
        }
        void unmixedWrite(Object key,int result) {
            if(selected(key) && result>0)end("UNMIXED_GAP_AFTER_SELECTION");
        }
        void completed(String reason) {end(reason);}
        boolean selected(Object key) {return selected!=null && selected==key;}
        boolean hasSelection() {return selected!=null;}
        boolean ended() {return !"NONE".equals(terminal);}
        String terminal() {return terminal;}
        String last() {return last;}
        String lifecycle() {return lastLifecycle;}
        int selectedId() {return selectedId;}
        int sinkCount() {return sinks.size();}
        int playEvents() {return playEvents;}
        int blockedOther() {return blockedOther;}
        int prebuffer() {return rejectedPrebuffer;}
        int invalidated() {return invalidated;}
        long startFrame() {return startFrame;}
        long playedFrames() {return playedFrames;}
    }
}
