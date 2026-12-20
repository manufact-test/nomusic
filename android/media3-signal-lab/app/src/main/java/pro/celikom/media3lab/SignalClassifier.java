package pro.celikom.media3lab;

/** Pure PCM classifier: fixed 100 ms windows, phase independent. */
public final class SignalClassifier {
    public static final int UNKNOWN = 0, A = 440, B = 1000;
    private SignalClassifier() {}
    public static int classify(short[] pcm, int rate) {
        if (rate <= 0 || pcm.length != rate / 10) throw new IllegalArgumentException("100 ms window required");
        double power = 0, aSin = 0, aCos = 0, bSin = 0, bCos = 0;
        for (int i = 0; i < pcm.length; i++) {
            double v = pcm[i] / 32768.0;
            double a = 2 * Math.PI * A * i / rate, b = 2 * Math.PI * B * i / rate;
            power += v * v;
            aSin += v * Math.sin(a); aCos += v * Math.cos(a);
            bSin += v * Math.sin(b); bCos += v * Math.cos(b);
        }
        if (power / pcm.length < 0.0004) return UNKNOWN;
        double norm = 2.0 / (pcm.length * power);
        double pa = norm * (aSin * aSin + aCos * aCos);
        double pb = norm * (bSin * bSin + bCos * bCos);
        if (pa >= .75 && pb < .10) return A;
        if (pb >= .75 && pa < .10) return B;
        return UNKNOWN;
    }
}
