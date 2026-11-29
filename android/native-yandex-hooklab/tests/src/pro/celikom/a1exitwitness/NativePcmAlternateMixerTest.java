package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
public final class NativePcmAlternateMixerTest {
    private static void ok(boolean v,String message){if(!v)throw new AssertionError(message);}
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
        ByteBuffer sink=ByteBuffer.allocate(4096);
        for(int i=0;i<sink.capacity();i++)sink.put(i,(byte)0x55);
        sink.position(16);sink.limit(4016);
        ok(m.replace(sink,4000,outRate,channels,52)==0,"WRONG_GENERATION_BLOCKED");
        int n=m.replace(sink,4000,outRate,channels,51);
        ok(n==4000,"REAL_PCM_WRITTEN");
        ok(sink.position()==16 && sink.limit()==4016,"EXACT_OUTPUT_BOUNDS");
        ok(sink.get(0)==0x55 && sink.duplicate().clear().get(4016)==0x55,
                "SENTINELS_UNTOUCHED");
        ok(sink.duplicate().order(ByteOrder.LITTLE_ENDIAN).getShort(16)==0,
                "FADE_START_ZERO");
        ok(sink.duplicate().order(ByteOrder.LITTLE_ENDIAN).getShort(16+20*channels*2)!=0,
                "NOT_TONE_OR_SILENCE");
        int spin=0;
        while(!m.completed() && spin++<500)
            m.replace(ByteBuffer.allocate(8192),8192,outRate,channels,51);
        ok(m.completed(),"FINITE_3_SECOND_CLIP");
        ok(m.frames()<=outRate*3L && m.frames()>outRate*2L,"CLIP_FRAME_LIMIT");
        ok(m.replace(ByteBuffer.allocate(64),64,outRate,channels,51)==0,"ONE_SHOT");
        m.reset(52);
        ok(!m.isReady(51),"NEW_SOURCE_REVOKES_OLD_PCM");
        ok(m.load(52,fixture(srcRate*4,channels),srcRate,channels),"NEW_GRANT");
        m.revoke();
        ok(m.replace(ByteBuffer.allocate(64),64,outRate,channels,52)==0,
                "OWNER_STOP_REVOKES");
    }
    public static void main(String[] args) {
        testOneClip(1,44100,48000);
        testOneClip(2,48000,44100);
        NativePcmAlternateMixer m=new NativePcmAlternateMixer();
        m.reset(6);
        ok(!m.load(6,new byte[3000],44100,2),"SMALL_PCM_NOT_ACCEPTED");
        ok(m.load(6,fixture(5000,2),44100,2),"VALID_AFTER_REJECTION");
        ok(m.replace(ByteBuffer.allocate(1024).asReadOnlyBuffer(),
                1024,44100,2,6)==0,"READ_ONLY_REJECTED");
        ok(m.replace(ByteBuffer.allocate(1024),1025,44100,2,6)==0,"NO_OVERRUN");
        ok(m.replace(ByteBuffer.allocate(1024),1024,44100,2,6)>0,"VALID_PCM");
        ok(m.replace(ByteBuffer.allocate(1024),1024,48000,2,6)==0,
                "RATE_CHANGE_NOT_ALLOWED");
        System.out.println("NATIVE_PCM_ALTERNATE_FINITE_RESAMPLE_PASS");
    }
}
