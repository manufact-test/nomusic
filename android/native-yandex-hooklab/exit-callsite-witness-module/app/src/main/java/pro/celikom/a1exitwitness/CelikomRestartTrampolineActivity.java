package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * A1-463 opt-in, OWN Android component for the outer CELIKOM clone.
 * Currently NOT registered in the production/GOLDEN manifest, NOT invoked.
 * Must be packaged in an additional OWN host DEX (nested Xposed module
 * classloader is NOT assumed to load Android manifest components).
 *
 * No Yandex internal calls, root, privileges, account data or audio logic.
 * One-shot visible trampoline; kill only the verified original MAIN PID.
 */
public final class CelikomRestartTrampolineActivity extends Activity {
    private static final String TAG = "CELIKOM_OWN_RESTART";
    private static final String PREFS = "celikom_restart_trial_v1";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean began;

    // Own HOST DEX cannot depend on the nested module classloader.
    // Append only finite enum events to the same private diagnostic file.
    private void note(String step) {
        try {
            if (!(getPackageName() + ":celikom_restart").equals(
                    android.app.Application.getProcessName())) return;
            String value=step==null?"UNKNOWN":step.replaceAll("[^A-Z0-9_]","_");
            String line="event=CELIKOM_MODE_SWITCH"
                +";origin=OWN_HELPER;stage="+value
                +";wall_ms="+System.currentTimeMillis()
                +";elapsed_ms="+android.os.SystemClock.elapsedRealtime()
                +";pid="+Process.myPid()
                +";task_id="+getTaskId()
                +";main_mode_stop="+getSharedPreferences(
                    "celikom_next_track_buttons_v1",MODE_PRIVATE)
                    .getBoolean("manual_stop",false)
                +";thread=MAIN";
            try(FileOutputStream out=new FileOutputStream(
                    new File(getFilesDir(),"celikom_mode_switch_trace_v1.log"),true)) {
                out.write((line+"\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch(Exception ignored) {
            // Diagnostics must not interrupt own-process relaunch.
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        // Durable onCreate proof from the actual OWN helper process; a request
        // from MAIN is never counted as helper activation.
        try {
            if ((getPackageName() + ":celikom_restart").equals(
                    android.app.Application.getProcessName())) {
                long nonce = getIntent().getLongExtra("restart_nonce", 0L);
                if (nonce > 0L) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putLong("helper_ack_token", nonce).commit();
                }
            }
        } catch (RuntimeException ignored) {
            // Diagnostics must not change restart semantics.
        }
        note("HELPER_ONCREATE_ACK");
        TextView message = new TextView(this);
        message.setText("Перезапуск CELIKOM…");
        message.setTextSize(18f);
        message.setPadding(24, 48, 24, 24);
        setContentView(message);
        Log.i(TAG, "HELPER_CREATED");
        note("HELPER_CREATED");
    }

    @Override public void onResume() {
        super.onResume();
        note("HELPER_RESUMED");
        if (began) return;
        began = true;
        handler.postDelayed(this::restartOnce, 300L);
    }

    private void restartOnce() {
        final String pkg = getPackageName();
        final int mainPid = getIntent().getIntExtra("main_pid", -1);
        final long token = getIntent().getLongExtra("restart_nonce", 0L);
        if (mainPid <= 1 || mainPid == Process.myPid() || token <= 0L
                || !(pkg + ":celikom_restart").equals(
                        android.app.Application.getProcessName())
                || isFinishing()) {
            abort("IDENTITY_REJECTED");
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getLong("authorized_token", -1L) != token
                || prefs.getLong("requested_token", -1L) != token
                || prefs.getLong("consumed_token", -1L) == token) {
            abort("ONESHOT_AUTHORIZATION_REJECTED");
            return;
        }
        // A1-479: reject stale, inconsistent START/STOP requests before
        // terminating the original MAIN process. Host DEX stays standalone.
        String requestedMode=prefs.getString("requested_mode","");
        long modeGeneration=prefs.getLong("requested_generation",0L);
        long requestedAt=prefs.getLong("requested_at_wall_ms",0L);
        long now=System.currentTimeMillis();
        SharedPreferences ownerMode=getSharedPreferences(
            "celikom_next_track_buttons_v1",MODE_PRIVATE);
        boolean manualStopped=ownerMode.getBoolean("manual_stop",false);
        if (!(("START".equals(requestedMode) && !manualStopped)
                    || ("STOP".equals(requestedMode) && manualStopped))
                || modeGeneration<=0L
                || modeGeneration!=ownerMode.getLong("mode_generation",-1L)
                || requestedAt<=0L || now<requestedAt
                || now-requestedAt>20000L) {
            abort("MODE_GENERATION_OR_TTL_REJECTED");
            return;
        }
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> running =
                am == null ? null : am.getRunningAppProcesses();
        int exactMainCount = 0;
        if (running != null) {
            for (ActivityManager.RunningAppProcessInfo info : running) {
                if (info != null && info.pid == mainPid
                        && info.uid == Process.myUid()
                        && pkg.equals(info.processName)) {
                    exactMainCount++;
                }
            }
        }
        note(exactMainCount==1?"MAIN_PID_VERIFIED":"MAIN_PID_REJECTED");
        if (exactMainCount != 1) {
            abort("VERIFIED_MAIN_PID_REQUIRED");
            return;
        }
        final Intent launcher = getPackageManager().getLaunchIntentForPackage(pkg);
        if (launcher == null) {
            abort("LAUNCHER_MISSING");
            return;
        }
        if (!prefs.edit().putLong("consumed_token", token).commit()) {
            abort("ONESHOT_COMMIT_REJECTED");
            return;
        }
        try {
            note("MAIN_TERMINATION_REQUESTED");
            Log.i(TAG, "VERIFIED_MAIN_TERMINATION_REQUESTED");
            Process.killProcess(mainPid);
            handler.postDelayed(() -> {
                try {
                    launcher.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(launcher);
                    note("LAUNCHER_START_ACTIVITY_RETURNED");
                    Log.i(TAG, "FOREGROUND_RELAUNCH_REQUESTED");
                    handler.postDelayed(() -> {
                        note("HELPER_FINISH_AFTER_RELAUNCH");
                        finish();
                        // Terminate only the verified helper, never main.
                        terminateOnlyVerifiedHelper(0L);
                    }, 1400L);
                } catch (RuntimeException failed) {
                    showManualLaunchFallback(launcher);
                }
            }, 600L);
        } catch (RuntimeException refused) {
            abort("MAIN_TERMINATION_REJECTED");
        }
    }

    private void terminateOnlyVerifiedHelper(long delayMs) {
        final int helperPid=Process.myPid();
        if (!(getPackageName() + ":celikom_restart").equals(
                android.app.Application.getProcessName()))return;
        handler.postDelayed(() -> {
            // Never terminate a wrongly registered MAIN process on abort.
            if (Process.myPid()==helperPid
                    && (getPackageName() + ":celikom_restart").equals(
                            android.app.Application.getProcessName())) {
                Process.killProcess(helperPid);
            }
        }, delayMs);
    }

    private void abort(String reason) {
        note("ABORT_"+reason);
        Log.w(TAG, "ABORT_" + reason);
        finish();
        terminateOnlyVerifiedHelper(400L);
    }

    @Override public void onPause() {
        note("HELPER_PAUSED");
        super.onPause();
    }

    @Override public void onStop() {
        note("HELPER_STOPPED");
        super.onStop();
    }

    /** User action remains available if an OEM blocks the automatic relaunch. */
    private void showManualLaunchFallback(Intent launcher) {
        note("USER_LAUNCH_REQUIRED");
        Log.w(TAG, "USER_LAUNCH_REQUIRED");
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        TextView label = new TextView(this);
        label.setText("Нажмите, чтобы открыть CELIKOM.");
        label.setPadding(24, 48, 24, 24);
        Button open = new Button(this);
        open.setText("Открыть CELIKOM");
        open.setOnClickListener(v -> {
            try {
                startActivity(launcher);
                note("USER_LAUNCH_RETURNED");
                finish();
                terminateOnlyVerifiedHelper(1200L);
            } catch (RuntimeException ignored) {
                Log.w(TAG, "USER_LAUNCH_FAILED");
            }
        });
        content.addView(label);
        content.addView(open);
        setContentView(content);
    }
}
