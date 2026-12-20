package pro.celikom.a1exitwitness;

import android.content.Context;
import android.os.Process;
import android.os.SystemClock;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * A1-471: private, owner-export-only control timeline. This class is called
 * ONLY from UI/control-plane transition points, never an audio, cipher,
 * DataSource or renderer hook. Files survive our own-process restart.
 *
 * No credentials, original song IDs, titles, URLs or content are stored.
 */
final class CelikomModeSwitchTrace {
    static final String FILE_NAME = "celikom_mode_switch_trace_v1.log";
    private static final Object LOCK = new Object();
    private static final long ROTATE_AT_BYTES = 112L * 1024L;

    private CelikomModeSwitchTrace() {}

    static void record(Context context, String stage, boolean enabled,
            boolean manualStopped, long ownerEpoch, long intentGeneration,
            String detail) {
        if (context == null) return;
        try {
            Context own = context.getApplicationContext();
            if (own == null
                    || !"pro.celikom.yandex.nativeclonelab".equals(own.getPackageName())
                    || !"pro.celikom.yandex.nativeclonelab".equals(
                        android.app.Application.getProcessName())) return;
            String line = "event=CELIKOM_MODE_SWITCH"
                + ";origin=MAIN_CONTROL"
                + ";stage=" + safe(stage)
                + ";mode=" + (manualStopped ? "STOP" : "START")
                + ";enabled=" + (enabled ? "YES" : "NO")
                + ";owner_epoch=" + ownerEpoch
                + ";intent_generation=" + intentGeneration
                + ";detail=" + safe(detail)
                + ";wall_ms=" + System.currentTimeMillis()
                + ";elapsed_ms=" + SystemClock.elapsedRealtime()
                + ";pid=" + Process.myPid()
                + ";thread=MAIN";
            synchronized (LOCK) {
                File file = new File(own.getFilesDir(), FILE_NAME);
                if (file.exists() && file.length() > ROTATE_AT_BYTES)
                    DiagnosticFileSnapshot.rotate(file, 32 * 1024);
                try (FileOutputStream out = new FileOutputStream(file, true)) {
                    out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Exception ignored) {
            // Diagnostics may never block switching, reset a mode or crash playback.
        }
    }

    /**
     * A1-476 UI-only bulk flush of in-RAM first-source/positive-read enums.
     * Called on manual Stop/Start tap, NEVER in an Exo audio callback.
     * The same private, bounded mode file already survives Start's full PID
     * replacement and is included in the owner's diagnostic export.
     */
    static void recordSourceEvidenceAtModeTap(Context context,String[] events) {
        recordSourceEvidence(context,events,"OWN_UI_MODE_BOUNDARY");
    }

    /** A1-477: capture new MAIN process readings BEFORE snapshot is exported. */
    static void recordSourceEvidenceAtExport(Context context,String[] events) {
        recordSourceEvidence(context,events,"OWN_UI_EXPORT");
    }

    private static void recordSourceEvidence(Context context,String[] events,String origin) {
        if(context==null || events==null || events.length==0)return;
        try {
            Context own=context.getApplicationContext();
            if(own==null
                    || !"pro.celikom.yandex.nativeclonelab".equals(own.getPackageName())
                    || !"pro.celikom.yandex.nativeclonelab".equals(
                        android.app.Application.getProcessName()))return;
            synchronized(LOCK) {
                File file=new File(own.getFilesDir(),FILE_NAME);
                if(file.exists() && file.length()>ROTATE_AT_BYTES)
                    DiagnosticFileSnapshot.rotate(file,32*1024);
                try(FileOutputStream out=new FileOutputStream(file,true)) {
                    int retained=0;
                    for(String event:events) {
                        if(event==null || event.length()>190
                                ||!event.matches("[A-Z0-9_-]+"))continue;
                        if(++retained>128)break;
                        String line="event=A1_476_DURABLE_SOURCE_READ"
                            +";origin="+origin+";error="+event
                            +";wall_ms="+System.currentTimeMillis()
                            +";pid="+Process.myPid()+";thread=MAIN";
                        out.write((line+"\n").getBytes(StandardCharsets.UTF_8));
                    }
                }
            }
        } catch(Exception ignored) {
            // Diagnostics may never block playback or mode transitions.
        }
    }

    private static String safe(String value) {
        if (value == null) return "UNKNOWN";
        String clean = value.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        return clean.isEmpty() ? "UNKNOWN" : clean.substring(0, Math.min(60, clean.length()));
    }
}
