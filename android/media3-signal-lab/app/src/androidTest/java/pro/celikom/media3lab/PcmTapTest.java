package pro.celikom.media3lab;

import androidx.media3.common.C;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.util.UnstableApi;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@UnstableApi
@RunWith(AndroidJUnit4.class)
public class PcmTapTest {
    @Test public void sharedEmptyBufferAndExactPassthrough() throws Exception {
        PcmTap tap = new PcmTap();
        tap.configure(new AudioProcessor.AudioFormat(48000,1,C.ENCODING_PCM_16BIT));
        tap.flush();
        tap.queueInput(AudioProcessor.EMPTY_BUFFER);
        assertFalse(tap.getOutput().hasRemaining());
        byte[] raw = new byte[9600];
        ByteBuffer samples = ByteBuffer.wrap(raw).order(ByteOrder.nativeOrder());
        for(int i=0;i<4800;i++) samples.putShort((short)(4000*Math.sin(2*Math.PI*440*i/48000)));
        for(int offset=0;offset<raw.length;offset+=1600) {
            ByteBuffer input=ByteBuffer.allocateDirect(1600).order(ByteOrder.nativeOrder());
            input.put(raw,offset,1600).flip();
            tap.queueInput(input);
            assertFalse(input.hasRemaining());
            ByteBuffer output=tap.getOutput();
            byte[] actual=new byte[output.remaining()]; output.get(actual);
            assertArrayEquals(java.util.Arrays.copyOfRange(raw,offset,offset+1600),actual);
            tap.queueInput(AudioProcessor.EMPTY_BUFFER);
            assertFalse(tap.getOutput().hasRemaining());
        }
        assertEquals(1,tap.since(0).size());
        assertEquals(440,tap.since(0).get(0).frequency());
        tap.flush();
        tap.queueInput(AudioProcessor.EMPTY_BUFFER);
        assertFalse(tap.getOutput().hasRemaining());
    }
}
