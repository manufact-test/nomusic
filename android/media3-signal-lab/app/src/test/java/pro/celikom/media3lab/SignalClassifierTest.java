package pro.celikom.media3lab;
import org.junit.Test;
import static org.junit.Assert.*;
public class SignalClassifierTest {
    private short[] make(int a, int b, double phase) {
        short[] pcm = new short[4800];
        for (int i=0; i<pcm.length; i++) pcm[i]=(short)(a*Math.sin(2*Math.PI*440*i/48000+phase)+b*Math.sin(2*Math.PI*1000*i/48000+phase));
        return pcm;
    }
    @Test public void acceptsEitherToneAtDifferentPhases() {
        for(double phase : new double[]{0, .7, 2.1}) {
            assertEquals(440, SignalClassifier.classify(make(4000,0,phase),48000));
            assertEquals(1000, SignalClassifier.classify(make(0,4000,phase),48000));
        }
    }
    @Test public void rejectsSilenceQuietAndMixtures() {
        for(short[] pcm : new short[][]{make(0,0,0),make(100,0,0),make(4000,4000,0),make(4000,2000,0)})
            assertEquals(0, SignalClassifier.classify(pcm,48000));
    }
}
