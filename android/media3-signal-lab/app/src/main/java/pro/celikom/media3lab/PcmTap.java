package pro.celikom.media3lab;

import androidx.media3.common.C;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;
import androidx.media3.common.util.UnstableApi;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/** Pass-through processor in the actual ExoPlayer audio sink, before AudioTrack. */
@UnstableApi
public final class PcmTap extends BaseAudioProcessor {
    public record Window(int epoch, int frequency) {}
    private final List<Window> windows = new ArrayList<>();
    private short[] samples = new short[0];
    private int used, epoch;
    @Override public AudioFormat onConfigure(AudioFormat format) throws AudioProcessor.UnhandledAudioFormatException {
        if (format.encoding != C.ENCODING_PCM_16BIT || format.channelCount != 1)
            throw new AudioProcessor.UnhandledAudioFormatException(format);
        return format;
    }
    @Override protected synchronized void onFlush() {
        epoch++;
        used = 0;
        samples = inputAudioFormat.sampleRate > 0 ? new short[inputAudioFormat.sampleRate / 10] : new short[0];
    }
    @Override public synchronized void queueInput(ByteBuffer input) {
        // Media3 polls with the shared EMPTY_BUFFER; never put a buffer into itself.
        if (!input.hasRemaining()) return;
        ByteBuffer view = input.duplicate().order(ByteOrder.nativeOrder());
        if (samples.length == 0 || view.remaining() % 2 != 0) throw new IllegalStateException("PCM format");
        while (view.hasRemaining()) {
            samples[used++] = view.getShort();
            if (used == samples.length) {
                windows.add(new Window(epoch, SignalClassifier.classify(samples, inputAudioFormat.sampleRate)));
                used = 0;
            }
        }
        ByteBuffer out = replaceOutputBuffer(input.remaining());
        out.put(input).flip();
    }
    public synchronized int epoch() { return epoch; }
    public synchronized int mark() { return windows.size(); }
    public synchronized List<Window> since(int mark) {
        return new ArrayList<>(windows.subList(mark, windows.size()));
    }
}
