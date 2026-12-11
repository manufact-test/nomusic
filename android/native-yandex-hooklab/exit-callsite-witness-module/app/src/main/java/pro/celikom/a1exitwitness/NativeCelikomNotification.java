package pro.celikom.a1exitwitness;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

/**
 * Separate silent CELIKOM status notification. It never creates or controls a
 * MediaSession/player and never replaces Yandex media controls.
 */
public final class NativeCelikomNotification implements NativeCurrentSong.Observer {
    static final String EXTRA_ACTION="celikom_a1_notification_action";
    static final String EXTRA_TRACK_ID="celikom_a1_notification_track_id";
    static final String EXTRA_REVISION="celikom_a1_notification_revision";
    private static final String CHANNEL_ID="celikom_current_song_v1";
    private static final int NOTIFICATION_ID=362;
    private static final int REQUEST_OPEN=3621;
    private static final int REQUEST_SUGGEST=3622;
    private static final int REQUEST_UPLOAD=3623;
    private static final int REQUEST_PERMISSION=3624;

    private final Context targetContext;
    private final NativeCurrentSong songState;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final NotificationManager manager;
    private final Icon smallIcon;
    private volatile boolean active;
    private boolean permissionPromptRequested;

    NativeCelikomNotification(Context app,NativeCurrentSong songState) {
        Context target=app==null?null:app.getApplicationContext();
        targetContext=target==null?app:target;
        this.songState=songState;
        manager=targetContext==null?null
            :(NotificationManager)targetContext.getSystemService(Context.NOTIFICATION_SERVICE);
        smallIcon=makeSmallIcon();
        if(songState!=null)songState.addObserver(this);
    }

    /** Permission is checked and requested in the target CELIKOM clone package context. */
    void ensurePermission(Activity activity) {
        active=true;
        if(targetContext==null||manager==null)return;
        if(Build.VERSION.SDK_INT>=33
                &&targetContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    !=PackageManager.PERMISSION_GRANTED) {
            if(permissionPromptRequested||activity==null
                    ||activity.isFinishing()||activity.isDestroyed())return;
            permissionPromptRequested=true;
            try {
                activity.requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},REQUEST_PERMISSION);
            }catch(Throwable ignored) {
                // Some publisher builds do not declare POST_NOTIFICATIONS.
                // Notification remains unavailable; playback and CELIKOM stay untouched.
            }
            return;
        }
        update(songState==null?null:songState.state());
    }

    void refresh() {
        if(songState==null)return;
        NativeCurrentSong.State state=songState.state();
        if(state.song!=null)active=true;
        update(state);
    }

    private boolean permissionGranted() {
        return targetContext!=null&&(Build.VERSION.SDK_INT<33
            ||targetContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                ==PackageManager.PERMISSION_GRANTED)
            &&manager!=null&&manager.areNotificationsEnabled();
    }

    @Override public void onChanged(NativeCurrentSong.State state) {
        if(state!=null&&state.song!=null)active=true;
        main.post(()->update(state));
    }

    private void update(NativeCurrentSong.State state) {
        if(state==null||targetContext==null||manager==null)return;
        // CELIKOM status is relevant only while its bridge is active and
        // an exact Yandex song remains selected. Stop closes this extra card;
        // Yandex's own player notification stays under Yandex's control.
        if(state.song==null||"original".equals(state.connectionStatus)) {
            active=false;
            try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
            return;
        }
        if(!active||!permissionGranted())return;
        ensureChannel();

        String content=state.song==null?"Текущая песня не определена":state.song.display();
        // One song line; the OS controls notification font colors.
        String header="Яндекс Музыка • CELIKOM";

        Notification.Builder builder=Build.VERSION.SDK_INT>=26
            ?new Notification.Builder(targetContext,CHANNEL_ID)
            :new Notification.Builder(targetContext);
        builder.setSmallIcon(smallIcon)
            .setContentTitle(header)
            .setContentText(content)
            .setSubText(state.connectionLabel())
            .setStyle(new Notification.BigTextStyle().bigText(content))
            .setContentIntent(activityIntent("open",state.song,REQUEST_OPEN))
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            // The status card is not a foreground-service notification.
            // Honor/Android must allow dismissing it when Yandex is closed.
            .setOngoing(false)
            .setLocalOnly(true)
            .setColor(Color.rgb(0,146,123))
            .setCategory(Notification.CATEGORY_STATUS)
            .setVisibility(Notification.VISIBILITY_PRIVATE);

        // Presence is not confirmed: never send a real request or upload
        // from the shade. Offer a safe way to retry the read-only check.
        if(state.song!=null
                &&("unknown".equals(state.versionStatus)
                    ||"checking".equals(state.versionStatus))) {
            PendingIntent check=activityIntent("open",state.song,REQUEST_OPEN);
            if(check!=null)builder.addAction(new Notification.Action.Builder(
                smallIcon,"Проверить версию",check).build());
        }
        if(state.canSuggest()&&state.song!=null) {
            PendingIntent action=activityIntent("suggest",state.song,REQUEST_SUGGEST);
            if(action!=null)builder.addAction(new Notification.Action.Builder(
                smallIcon,"Предложить песню",action).build());
        }
        if(state.canUpload()&&state.song!=null) {
            PendingIntent action=activityIntent("upload",state.song,REQUEST_UPLOAD);
            if(action!=null)builder.addAction(new Notification.Action.Builder(
                smallIcon,"Загрузить версию",action).build());
        }
        try {manager.notify(NOTIFICATION_ID,builder.build());}catch(Throwable ignored) {}
    }

    private void ensureChannel() {
        if(Build.VERSION.SDK_INT<26)return;
        try {
            if(manager.getNotificationChannel(CHANNEL_ID)!=null)return;
            // Keep the notification silent through public channel controls.
            // Notification.Builder.setSilent(boolean) is hidden from the SDK.
            NotificationChannel channel=new NotificationChannel(CHANNEL_ID,
                "CELIKOM — текущая песня",NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Текущая песня и состояние CELIKOM");
            channel.setShowBadge(false);
            channel.setSound(null,null);
            channel.enableVibration(false);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
            manager.createNotificationChannel(channel);
        }catch(Throwable ignored) {}
    }

    private PendingIntent activityIntent(String action,NativeCurrentSong.Snapshot song,
            int requestCode) {
        try {
            Intent intent=targetContext.getPackageManager()
                .getLaunchIntentForPackage(targetContext.getPackageName());
            if(intent==null)return null;
            intent.putExtra(EXTRA_ACTION,action);
            if(song!=null) {
                intent.putExtra(EXTRA_TRACK_ID,song.id);
                intent.putExtra(EXTRA_REVISION,song.revision);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                |Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
            return PendingIntent.getActivity(targetContext,requestCode,intent,
                PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        }catch(Throwable ignored) {return null;}
    }

    private static Icon makeSmallIcon() {
        Bitmap bitmap=Bitmap.createBitmap(48,48,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        paint.setTextSize(42f);
        paint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics metrics=paint.getFontMetrics();
        canvas.drawText("C",24f,(48f-(metrics.ascent+metrics.descent))/2f,paint);
        return Icon.createWithBitmap(bitmap);
    }

    void close() {
        if(songState!=null)songState.removeObserver(this);
        if(manager!=null)try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
    }

}
