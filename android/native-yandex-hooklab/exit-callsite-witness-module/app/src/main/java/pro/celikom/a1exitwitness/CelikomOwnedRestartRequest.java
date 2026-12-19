package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Process;
import java.security.SecureRandom;

/**
 * A1-463 — OWN opt-in source-side request for the auxiliary host Activity.
 * Not called by GOLDEN and not wired into Start until the actual host build
 * and runtime safety gates pass. No vendor methods / playback mutations.
 */
final class CelikomOwnedRestartRequest {
    private static final String PACKAGE = "pro.celikom.yandex.nativeclonelab";
    private static final String TARGET =
            "pro.celikom.a1exitwitness.CelikomRestartTrampolineActivity";
    private static final String PREFS = "celikom_restart_trial_v1";

    private CelikomOwnedRestartRequest() {}

    static String requestAfterExplicitAuthorizedStart(Activity activity,
            boolean userPressedStart, boolean signedOwnerEnabled) {
        if (activity == null || !userPressedStart || !signedOwnerEnabled)
            return "NOT_EXPLICIT_AUTHORIZED_START";
        if (!PACKAGE.equals(activity.getPackageName())
                || !PACKAGE.equals(Application.getProcessName())
                || activity.isFinishing() || activity.getWindow() == null
                || activity.getWindow().getDecorView() == null
                || !activity.getWindow().getDecorView().isShown())
            return "FOREGROUND_MAIN_REQUIRED";
        Intent helper = new Intent().setClassName(PACKAGE, TARGET);
        if (activity.getPackageManager().resolveActivity(helper, 0) == null)
            return "OWN_HELPER_NOT_REGISTERED";
        long nonce = new SecureRandom().nextLong() & Long.MAX_VALUE;
        if (nonce <= 0L) return "NONCE_UNAVAILABLE";
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        final long requestWallMs = System.currentTimeMillis();
        final int requestPid = Process.myPid();
        // Keep only our own launch metadata. Never touch song, account or player state.
        if (!prefs.edit().remove("helper_ack_token")
                .putLong("requested_at_wall_ms", requestWallMs)
                .putInt("requested_main_pid", requestPid)
                .putLong("requested_token", nonce)
                .putLong("authorized_token", nonce).commit())
            return "ONE_SHOT_PERSIST_FAILED";
        helper.putExtra("main_pid", Process.myPid());
        helper.putExtra("restart_nonce", nonce);
        try {
            activity.startActivity(helper);
            // startActivity() is a REQUEST, not proof the helper ever ran.
            // If MAIN is still alive after the bounded one-shot window, preserve
            // all original audio and emit a privacy-safe diagnostic only.
            final Context own = activity.getApplicationContext();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                if (Process.myPid() != requestPid) return;
                try {
                    SharedPreferences state = own.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    if (state.getLong("requested_token", -1L) != nonce) return;
                    final String outcome = state.getLong("helper_ack_token", -1L) == nonce
                            ? "HELPER_ACK_MAIN_STILL_ALIVE"
                            : "HELPER_NO_ONCREATE_ACK";
                    CelikomModeSwitchTrace.record(own, "RESTART_WATCHDOG",
                            true, false, -1L, -1L, outcome);
                } catch (RuntimeException ignored) {
                    // A watchdog must never interrupt the approved audio.
                }
            }, 3000L);
            return "OWN_FOREGROUND_RESTART_REQUESTED";
        } catch (RuntimeException failure) {
            cancel(activity);
            return "OWN_HELPER_LAUNCH_REJECTED";
        }
    }

    /** Must be called on Stop/logout/account switch before helper verifies token. */
    static void cancel(Context context) {
        if (context == null) return;
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .remove("requested_token").remove("authorized_token").commit();
        } catch (RuntimeException ignored) {
            // Fail-open: no new destructive request is initiated here.
        }
    }
}
