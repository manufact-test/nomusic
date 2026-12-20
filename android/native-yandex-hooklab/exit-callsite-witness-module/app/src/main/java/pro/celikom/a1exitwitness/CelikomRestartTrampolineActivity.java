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
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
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
    private static final int PANEL_DARK=Color.rgb(11,16,19);
    private static final int PANEL_MINT=Color.rgb(93,219,179);
    private static final int PANEL_TEXT=Color.rgb(239,246,244);
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}

    /** This activity has a separate PID and remains alive while MAIN restarts.
     * Only the visual cover changes; no player/cache/restart timings change. */
    private void showRestartCover(){
        getWindow().setBackgroundDrawable(new ColorDrawable(PANEL_DARK));
        getWindow().setStatusBarColor(PANEL_DARK);
        getWindow().setNavigationBarColor(PANEL_DARK);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        FrameLayout root=new FrameLayout(this);
        root.setBackgroundColor(PANEL_DARK);
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(28),dp(30),dp(28),dp(30));
        TextView brand=new TextView(this);
        brand.setText("●  CELIKOM");
        brand.setTextColor(PANEL_MINT);
        brand.setTextSize(26f);
        brand.setGravity(Gravity.CENTER);
        brand.setTypeface(null,android.graphics.Typeface.BOLD);
        content.addView(brand);
        TextView heading=new TextView(this);
        String mode=getSharedPreferences(PREFS,MODE_PRIVATE).getString("requested_mode","");
        heading.setText("STOP".equals(mode)?"Возвращаем оригинальный звук":"Включаем CELIKOM");
        heading.setTextSize(20f);
        heading.setTextColor(PANEL_TEXT);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headLayout=new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        headLayout.topMargin=dp(32);
        content.addView(heading,headLayout);
        ProgressBar spinner=new ProgressBar(this);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(PANEL_MINT));
        LinearLayout.LayoutParams spinnerLayout=new LinearLayout.LayoutParams(dp(42),dp(42));
        spinnerLayout.topMargin=dp(28);
        content.addView(spinner,spinnerLayout);
        TextView status=new TextView(this);
        status.setText("Обновляем воспроизведение…");
        status.setTextSize(15f);
        status.setTextColor(Color.rgb(171,194,187));
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusLayout=new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLayout.topMargin=dp(18);
        content.addView(status,statusLayout);
        FrameLayout.LayoutParams centered=new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,Gravity.CENTER);
        root.addView(content,centered);
        setContentView(root);
        note("BRANDED_RESTART_COVER_SHOWN");
    }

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
        showRestartCover();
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
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(26),dp(25),dp(26),dp(25));
        content.setBackgroundColor(PANEL_DARK);
        TextView label = new TextView(this);
        label.setText("Автоматический возврат не удался. Откройте Яндекс Музыку.");
        label.setTextColor(PANEL_TEXT);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(6),dp(16),dp(6),dp(20));
        Button open = new Button(this);
        open.setText("Открыть Яндекс Музыку");
        open.setTextColor(PANEL_DARK);
        open.setBackgroundTintList(ColorStateList.valueOf(PANEL_MINT));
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
