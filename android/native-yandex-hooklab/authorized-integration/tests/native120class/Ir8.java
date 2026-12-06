/**
 * CELIKOM-owned synthetic #120 child-source ABI fixture only.
 * Shape verified against publisher 2025 #120: no publisher bytes copied.
 */
public final class Ir8 {
    // Synthetic regression switch ONLY: assert the integration refuses a
    // constructor that ignores or rewrites the supplied CC2 Factory.
    // The genuine signed Yandex class has no such test control.
    static CC2.a testOverrideNextFactory;
    public final Of6 originalItem;
    public final CC2.a factory;
    public final lC2 chain;
    public final PF3 platform;
    public final NP5 report;
    public final int flags;
    public final Sr4 audio;
    public Ir8(Of6 originalItem,CC2.a factory,lC2 chain,PF3 platform,
               NP5 report,int flags,Sr4 audio) {
        this.originalItem=originalItem;
        CC2.a overridden=testOverrideNextFactory;
        testOverrideNextFactory=null;
        this.factory=overridden==null?factory:overridden;
        this.chain=chain;
        this.platform=platform;
        this.report=report;
        this.flags=flags;
        this.audio=audio;
    }
}
final class Of6 { }
final class lC2 { }
final class PF3 { }
final class NP5 { }
final class Sr4 { }
