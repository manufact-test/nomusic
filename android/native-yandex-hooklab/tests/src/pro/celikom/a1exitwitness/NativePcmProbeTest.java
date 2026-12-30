package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class NativePcmProbeTest {
    private static void ok(boolean b,String message) {
        if(!b)throw new AssertionError(message);
    }
    private static void testOneShot(int channels) {
        NativePcmProbe p=new NativePcmProbe();
        ByteBuffer data=ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<4096;i++)data.put(i,(byte)0x55);
        data.position(16);
        data.limit(4016);
        ok(p.replacePcm16(data,4000,48000,channels)==0,"REQUIRES_OWNER_ARM");
        p.armOnce();
        int n=p.replacePcm16(data,4000,48000,channels);
        ok(n==4000,"STEREO_OR_MONO_WRITES_ALL_FRAMES");
        ok(data.position()==16 && data.limit()==4016
                && data.order()==ByteOrder.LITTLE_ENDIAN,"CALLER_BUFFER_UNCHANGED");
        ok(data.get(0)==0x55 && data.duplicate().clear().get(4016)==0x55,"NEVER_TOUCH_OUTSIDE_RANGE");
        ok(data.getShort(16)==0,"STARTS_SINE_AT_ZERO");
        ok(data.getShort(16+channels*2*12)!=0,"SIGNAL_PRESENT");
        if(channels==2)ok(data.getShort(16)==data.getShort(18),"STEREO_CHANNELS_EQUAL");
        long old=p.writtenFrames();
        ok(p.replacePcm16(ByteBuffer.allocate(9),10,48000,channels)==0,
                "INVALID_SIZE_REJECTED");
        ok(p.writtenFrames()==old,"REJECT_DID_NOT_SPEND_FRAMES");
        ok(p.replacePcm16(ByteBuffer.allocate(128).asReadOnlyBuffer(),
                128,48000,channels)==0,"READ_ONLY_REJECTED");
        p.stop();
        ok(p.replacePcm16(ByteBuffer.allocate(128),128,48000,channels)==0,
                "STOP_REVOKES_SIGNAL");
        p.armOnce();
        int rounds=0;
        while(!p.finished() && rounds++<1000)
            p.replacePcm16(ByteBuffer.allocate(4096),4096,48000,channels);
        ok(p.finished(),"BOUNDED_SEVEN_HUNDRED_MILLISECONDS");
        ok(p.writtenFrames()==33600,"EXACT_FRAME_BOUND");
        p.armOnce();
        ok(p.replacePcm16(ByteBuffer.allocate(256),256,48000,channels)==0,
                "NEVER_REARMS_FINISHED_SESSION");
    }
    public static void main(String[] args) {
        testOneShot(1);
        testOneShot(2);
        NativePcmProbe p=new NativePcmProbe();
        p.armOnce();
        ok(p.replacePcm16(ByteBuffer.allocate(32),32,0,2)==0,
                "RATE_REQUIRED");
        ok(p.replacePcm16(ByteBuffer.allocate(32),32,48000,0)==0,
                "CHANNEL_COUNT_REQUIRED");
        ok(p.replacePcm16(ByteBuffer.allocate(32),32,48000,9)==0,
                "CHANNEL_BOUND");
        ok(p.replacePcm16(ByteBuffer.allocate(32),32,48000,2)==32,
                "VALID_AFTER_REJECT");
        ok(p.replacePcm16(ByteBuffer.allocate(32),32,44100,2)==0,
                "NO_MID_OUTPUT_RATE_CHANGE");
        System.out.println("NATIVE_PCM_PROBE_BOUNDED_OWNER_SIGNAL_PASS");
    }
}
