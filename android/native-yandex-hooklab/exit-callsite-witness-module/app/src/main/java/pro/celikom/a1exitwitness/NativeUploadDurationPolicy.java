package pro.celikom.a1exitwitness;

/**
 * Shared Android file-duration gate, matching the desktop extension's 1.5 s
 * policy. This is a preflight UX decision: server-side validation is authoritative.
 * Never loosen the server upload contract or infer identity from a filename.
 */
final class NativeUploadDurationPolicy {
    static final long TOLERANCE_MS = 1500L;

    static final class Verdict {
        final boolean accepted;
        final String message;
        Verdict(boolean accepted, String message) {
            this.accepted=accepted;
            this.message=message;
        }
    }

    private NativeUploadDurationPolicy() {}

    static Verdict evaluate(long originalMs, long fileMs) {
        if(originalMs<1000 || originalMs>86400000
                || fileMs<1000 || fileMs>86400000)
            return new Verdict(false,
                "Не удалось прочитать аудиофайл и проверить его длительность. "
                +"Выберите настоящий MP3 или M4A (AAC). Непроверенный файл не отправляется.");
        long delta=fileMs-originalMs;
        long diff=Math.abs(delta);
        String description="Оригинал: "+time(originalMs)+" · файл: "+time(fileMs)+".";
        if(diff<=TOLERANCE_MS)
            return new Verdict(true,description+" Длительность подходит для подмены.");
        String mismatch=" Файл "+(delta>0?"длиннее":"короче")
            +" на "+Math.round(diff/1000.0)+"\u00a0с.";
        return new Verdict(false,description+mismatch
            +(diff>5000?" Разница больше 5\u00a0секунд.":"")
            +" Допуск подмены — 1,5\u00a0с. Выберите версию подходящей длительности.");
    }

    private static String time(long millis) {
        long seconds=millis/1000L;
        return (seconds/60)+":"+String.format(java.util.Locale.ROOT,"%02d",seconds%60);
    }
}
