package pro.celikom.restartlab;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import java.util.List;

/**
 * Synthetic *foreground* secondary process. Fails closed if process identity,
 * request token, foreground or launch target cannot be validated.
 *
 * Not connected to CELIKOM/Yandex, never kills Passport or external packages.
 */
public final class TrampolineActivity extends Activity {
    private static final String TAG = "CELIKOM_RESTART_LAB";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean started;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        Log.i(TAG, "HELPER_CREATED pid=" + Process.myPid()
                + " process=" + android.app.Application.getProcessName());
    }

    @Override public void onResume() {
        super.onResume();
        if (started) return;
        started = true;
        handler.postDelayed(this::restartOnce, 300L);
    }

    private void restartOnce() {
        final int sourcePid = getIntent().getIntExtra("main_pid", -1);
        final long token = getIntent().getLongExtra("token", 0L);
        final String pkg = getPackageName();
        if (sourcePid <= 1 || sourcePid == Process.myPid() || token <= 0L
                || ! (pkg + ":restart").equals(android.app.Application.getProcessName())
                || isFinishing()) {
            abort("IDENTITY_INVALID");
            return;
        }
        SharedPreferences prefs = getSharedPreferences("synthetic_state", MODE_PRIVATE);
        if (prefs.getLong("requested_token", -1L) != token
                || prefs.getLong("consumed_token", -1L) == token) {
            abort("TOKEN_INVALID");
            return;
        }
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> running =
                am == null ? null : am.getRunningAppProcesses();
        int exactMainCount = 0;
        if (running != null) {
            for (ActivityManager.RunningAppProcessInfo info : running) {
                if (info != null && info.pid == sourcePid
                        && info.uid == Process.myUid()
                        && pkg.equals(info.processName)) {
                    exactMainCount++;
                }
            }
        }
        if (exactMainCount != 1) {
            abort("MAIN_PROCESS_NOT_PROVEN");
            return;
        }
        Intent returnToMain = getPackageManager().getLaunchIntentForPackage(pkg);
        if (returnToMain == null) {
            abort("LAUNCH_INTENT_UNAVAILABLE");
            return;
        }
        if (!prefs.edit().putLong("consumed_token", token).commit()) {
            abort("ONESHOT_PERSIST_FAILED");
            return;
        }
        Log.i(TAG, "MAIN_KILL_REQUESTED source=" + sourcePid
                + " helper=" + Process.myPid());
        Process.killProcess(sourcePid);
        handler.postDelayed(() -> {
            try {
                returnToMain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(returnToMain); // Secondary Activity stays visible.
                Log.i(TAG, "MAIN_RELAUNCH_REQUESTED");
                handler.postDelayed(() -> { finish(); Process.killProcess(Process.myPid()); }, 1200L);
            } catch (RuntimeException failure) {
                abort("RELAUNCH_DENIED");
            }
        }, 600L);
    }

    private void abort(String reason) {
        Log.e(TAG, "HELPER_ABORT " + reason);
        finish();
        handler.postDelayed(() -> Process.killProcess(Process.myPid()), 400L);
    }
}
