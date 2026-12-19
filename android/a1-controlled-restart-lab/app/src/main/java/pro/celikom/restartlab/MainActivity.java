package pro.celikom.restartlab;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Process;
import android.util.Log;
import android.widget.Button;

/**
 * Synthetic app with no Yandex code, account, audio player or network.
 * Full-screen button simulates an explicit foreground owner Start action.
 */
public final class MainActivity extends Activity {
    private static final String TAG = "CELIKOM_RESTART_LAB";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("synthetic_state", MODE_PRIVATE);
        int count = prefs.getInt("launch_count", 0) + 1;
        SharedPreferences.Editor editor = prefs.edit().putInt("launch_count", count);
        if (count == 1) editor.putString("queue_marker", "preserved");
        if (!editor.commit()) {
            throw new IllegalStateException("LAB_PERSIST_FAILED");
        }
        Log.i(TAG, "MAIN_READY pid=" + Process.myPid() + " count=" + count
                + " marker=" + prefs.getString("queue_marker", "missing"));
        Button start = new Button(this);
        start.setText("Start: controlled restart lab");
        start.setOnClickListener(v -> {
            long token = android.os.SystemClock.elapsedRealtime();
            if (!prefs.edit().putLong("requested_token", token).commit()) {
                Log.e(TAG, "START_REJECTED_PERSIST");
                return;
            }
            Log.i(TAG, "START_CLICK pid=" + Process.myPid());
            Intent intent = new Intent(MainActivity.this, TrampolineActivity.class);
            intent.putExtra("main_pid", Process.myPid());
            intent.putExtra("token", token);
            startActivity(intent); // Must happen while this Activity is visible.
        });
        setContentView(start);
    }
}
