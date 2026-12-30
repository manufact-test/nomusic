package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

public final class NativePcmAlternateMixerTest {
    private static void ok(boolean v,String message) {
        if(!v)throw new AssertionError(message);
    }
    private static byte[] fixture(int frames,int channels) {
        ByteBuffer b=ByteBuffer.allocate(frames*channels*2).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<frames;i++)for(int c=0;c<channels;c++)
            b.putShort((short)(i<30?1200:(c==0?2800:-2800)));
        return b.array();
    }
    private static void testOneClip(int channels,int srcRate,int outRate) {
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(51);
        ok(!m.load(52,fixture(srcRate*4,channels),srcRate,channels),"STALE_LOAD_BLOCKED");
        ok(m.load(51,fixture(srcRate*4,channels),srcRate,channels),"LOAD_PASS");
        ByteBuffer sink=ByteBuffer.allocate(8192).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<sink.capacity();i++)sink.put(i,(byte)0x55);
        sink.position(16);sink.limit(4016);
        ok(!m.prepare(sink,4000,outRate,channels,52),"WRONG_GENERATION_BLOCKED");
        ok(m.prepare(sink,4000,outRate,channels,51),"PREPARED");
        ok(sink.position()==16 && sink.limit()==4016,"EXACT_OUTPUT_BOUNDS");
        ok(sink.get(0)==0x55 && sink.duplicate().clear().get(4016)==0x55,"SENTINELS_UNTOUCHED");
        ok(sink.getShort(16)==(short)0x5555,"CROSSFADE_BEGINS_WITH_ORIGINAL");
        ok(sink.getShort(16+200*channels*2)!=(short)0x5555,"ALTERNATE_PCM_MIXED");
        m.finish(0);
        ok(m.acceptedBytes()==0 && m.zeroWrites()==1,"ZERO_WRITES_DO_NOT_ADVANCE");
        ok(sink.get(16)==0x55,"ORIGINAL_RESTORED_ON_ZERO");
        ok(m.prepare(sink,4000,outRate,channels,51),"RETRY_PREPARED");
        m.finish(1000);
        ok(m.acceptedBytes()==1000 && m.partialWrites()==1,"PARTIAL_ADVANCES_ONLY_ACCEPTED");
        ok(sink.getShort(16+100*channels*2)!=(short)0x5555,
                "ACCEPTED_PCM_REMAINS_ALTERNATE");
        ok(sink.get(2000)==0x55,"UNACCEPTED_SUFFIX_RESTORED");
        sink.position(1016);
        ok(m.prepare(sink,3000,outRate,channels,51),"REMAINDER_PREPARED");
        m.finish(3000);
        ok(m.acceptedBytes()==4000 && m.writes()==2,"ACCEPTED_CURSOR_CONTINUOUS");
        ok(m.frames()==4000L/(channels*2),"FRAMES_NOT_PROPOSED");
        if(outRate!=48000)
            ok(!m.prepare(sink,128,48000,channels,51),"FORMAT_REJECT");
        m.reset(52);
        ok(!m.isReady(51),"NEW_SOURCE_REVOKES_OLD_PCM");
        ok(m.load(52,fixture(srcRate*4,channels),srcRate,channels),"NEW_GRANT");
        m.revoke();
        ok(!m.prepare(ByteBuffer.allocate(64),64,outRate,channels,52),"STOP_REVOKES");
    }

    private static byte[] run(int[] accept,int rate) {
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(7);
        ok(m.load(7,fixture(rate*2,2),rate,2),"FIXTURE_LOAD");
        ByteBuffer stream=ByteBuffer.allocate(rate*2*4).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<stream.capacity()/2;i++)stream.putShort(i*2,(short)1200);
        byte[] heard=new byte[stream.capacity()];
        int output=0,iter=0;
        while(output<heard.length && iter++<10000) {
            int amount=Math.min(512,stream.remaining());
            boolean prepared=m.prepare(stream,amount,rate,2,7);
            ok(prepared || m.completed(),"CONTIGUOUS_PREPARE_OR_FINISHED");
            int accepted=Math.min(amount,accept[(iter-1)%accept.length]);
            ByteBuffer read=stream.duplicate();
            read.get(heard,output,accepted);
            stream.position(stream.position()+accepted);
            if(prepared)m.finish(accepted);
            output+=accepted;
        }
        ok(output==heard.length,"ALL_BYTES_DELIVERED");
        ok(Arrays.equals(stream.array(),heard),"CALLER_ACCEPTED_BYTES_REMAIN_ALTERNATE");
        ok(m.acceptedBytes()==heard.length,"NATIVE_ACCEPTED_TOTAL");
        ok(m.completed() && "FADED_TO_ORIGINAL".equals(m.transition()),"END_FADED");
        ok("LARGE".equals(m.acceptedPcmContrast()),"ACCEPTED_SIGNED_PCM_DIFFERS_FROM_ORIGINAL");
        ok(!"INSUFFICIENT".equals(m.acceptedPcmLevel()),"ACCEPTED_SIGNED_PCM_LEVEL_MEASURED");
        return heard;
    }
    private static byte[] original(int length) {
        byte[] data=new byte[length];
        for(int i=0;i<length;i+=2){data[i]=(byte)1200;data[i+1]=(byte)(1200>>8);}
        return data;
    }
    private static void testNonAlignedPartialAndZeroWrite() {
        int rate=8000;
        byte[] full=run(new int[]{512},rate);
        byte[] fragmented=run(new int[]{0,3,7,1,128,512},rate);
        ok(Arrays.equals(full,fragmented),"PARTIAL_AND_ZERO_WRITE_BYTE_IDENTICAL");
        for(int i=0;i<4;i++)ok(full[i]==original(4)[i],"NO_START_CLICK");
        byte[] original=original(full.length);
        for(int i=full.length-4;i<full.length;i++)
            ok(full[i]==original[i],"NO_END_CLICK");
        ok(!Arrays.equals(full,original),"ALTERNATE_AUDIBLE_WINDOW");
    }
    private static void testWriteFailureAndFormat() {
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(10);
        ok(m.load(10,fixture(12000,2),8000,2),"LOAD");
        ByteBuffer source=ByteBuffer.allocate(1024);
        ok(!m.prepare(source.asReadOnlyBuffer(),1024,8000,2,10),"READ_ONLY_FAIL_OPEN");
        ok(!m.prepare(source,1025,8000,2,10),"NO_OVERRUN");
        ok(m.prepare(source,1024,8000,2,10),"PREPARE");
        m.finish(-6);
        ok(m.failedWrites()==1 && m.acceptedBytes()==0,"FAILED_NATIVE_WRITE_NOT_COUNTED");
        ok(m.completed(),"FAIL_CLOSED_AFTER_WRITE_ERROR");
        m.reset(11);
        ok(m.load(11,fixture(12000,2),8000,2),"RELOAD");
        ok(m.prepare(source,1024,8000,2,11),"FIRST_FORMAT");
        m.finish(1024);
        ok(!m.prepare(source,1024,48000,2,11),"RATE_SWITCH_BLOCKED");
    }
    private static void testStopNextDuringOutstandingWrite() {
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(50);
        ok(m.load(50,fixture(16000,2),8000,2),"FIRST_GRANT");
        ByteBuffer buffer=ByteBuffer.allocate(1024);
        for(int i=0;i<buffer.capacity();i++)buffer.put(i,(byte)0x55);
        ok(m.prepare(buffer,512,8000,2,50),"PREPARE_BEFORE_STOP");
        m.revoke();
        m.reset(51);
        ok(m.load(51,fixture(16000,2),8000,2),"NEXT_GRANT");
        m.finish(256);
        ok(m.acceptedBytes()==0 && m.writes()==0,"STALE_WRITE_NOT_CHARGED_TO_NEXT");
        for(int i=0;i<512;i++)ok(buffer.get(i)==0x55,"STALE_WRITE_RESTORED");
        ok(m.prepare(buffer,512,8000,2,51),"NEXT_TRACK_NOT_LOCKED");
        m.finish(512);
        ok(m.acceptedBytes()==512,"NEXT_GENERATION_STARTS_AT_ZERO");
    }
    private static void testActiveSinkGate() {
        NativePcmAlternateMixer.SinkGate g=new NativePcmAlternateMixer.SinkGate();
        Object discarded=new Object(), active=new Object(), other=new Object();
        g.reset(71);
        ok(g.choose(71,discarded,44100,2,0,false,true)<0,"PREBUFFER_NOT_SELECTED");
        g.accepted(71,discarded,8000,8000,0,false);
        g.lifecycle(discarded,"FLUSH",0);
        ok(!g.ended(),"UNSELECTED_FLUSH_DOES_NOT_REVOKE");
        g.play(71,active,44100,2,0);
        ok(g.choose(71,active,44100,2,0,true,true)<0,"PLAY_WITHOUT_HEAD_NOT_SELECTED");
        g.accepted(71,active,16000,16000,400,true);
        ok(g.choose(71,active,44100,2,400,true,false)<0,"WAIT_READY_WITH_CLOCK");
        ok(g.choose(71,active,44100,2,400,true,true)==4000,"ACTIVE_OFFSET_FROM_ACCEPTED_ORIGINAL");
        ok(g.choose(71,other,44100,2,0,false,true)<0,"OTHER_SINK_BLOCKED");
        g.accepted(71,active,8000,8000,5000,true);
        ok(g.playedFrames()==1000,"HEAD_ADVANCE_DISTINCT_FROM_ACCEPTED");
        g.lifecycle(active,"FLUSH",5000);
        ok(g.ended() && "SINK_FLUSH".equals(g.terminal()),"TERMINAL_FLUSH");
        g.play(71,other,44100,2,0);
        ok(g.choose(71,other,44100,2,1,true,true)<0,"NO_TRANSFER_WITHOUT_POSITION");
        g.revoke();
        ok("SINK_FLUSH".equals(g.terminal()),"TERMINAL_STICKY");
        g.reset(72);
        ok(g.choose(71,active,44100,2,0,true,true)<0,"NEXT_FENCES_OLD_GENERATION");
        g.play(72,active,44100,2,0);g.play(72,other,44100,2,0);
        g.accepted(72,active,8000,8000,100,true);
        ok(g.choose(72,active,44100,2,100,true,true)<0,"TWO_PLAYING_AMBIGUOUS");
        g.lifecycle(other,"RELEASE",0);
        ok(g.choose(72,active,44100,2,100,true,true)==2000,"UNAMBIGUOUS_ACTIVE");
        g.unmixedWrite(active,0);
        ok(!g.ended(),"ZERO_UNMIXED_WRITE_NO_GAP");
        g.unmixedWrite(other,400);
        ok(!g.ended(),"OTHER_SINK_ORIGINAL_UNAFFECTED");
        g.unmixedWrite(active,400);
        ok("UNMIXED_GAP_AFTER_SELECTION".equals(g.terminal()),"UNMIXED_GAP_TERMINATES");
        g.reset(73);g.play(73,active,44100,2,0);
        g.accepted(73,active,400,400,200,true);
        ok(g.choose(73,active,44100,2,200,true,true)<0,"UNKNOWN_OPENING_CLOCK_REJECTED");
    }
    private static void testOffsetCrossfade() {
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(71);ok(m.load(71,fixture(16000,2),8000,2),"OFFSET_LOAD");
        ok(m.startAtFrame(71,4000,8000,2),"OFFSET_SET");
        ByteBuffer b=ByteBuffer.wrap(original(4096)).order(ByteOrder.LITTLE_ENDIAN);
        ok(m.prepare(b,4096,8000,2,71),"OFFSET_PREPARE");
        ok(b.getShort(0)==1200,"OFFSET_FADE_IN_ORIGINAL");
        ok(b.getShort(4000)!=2800,"BETA54_TONE_CONTROL_IN_OFFSET_WINDOW");
        m.finish(4096);ok(m.frames()==1024,"ONLY_ALTERNATE_WRITE_COUNTED");
    }
    public static void main(String[] args) {
        testActiveSinkGate();
        testOffsetCrossfade();
        testStopNextDuringOutstandingWrite();
        testOneClip(1,44100,48000);
        testOneClip(2,48000,44100);
        testNonAlignedPartialAndZeroWrite();
        testWriteFailureAndFormat();
        System.out.println("NATIVE_PCM_BETA55_EXTENDED_CONTRAST_PASS");
    }
}
