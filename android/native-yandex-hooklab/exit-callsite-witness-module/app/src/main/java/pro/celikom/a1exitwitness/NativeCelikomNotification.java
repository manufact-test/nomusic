package pro.celikom.a1exitwitness;

import android.Manifest;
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

    private final Context targetContext;
    private final NativeCurrentSong songState;
    private final NativeOwnerControlPlane control;
    private final NativeWindowSongPresence presence;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final NotificationManager manager;
    private final Icon smallIcon;
    private volatile boolean active;
    private volatile boolean closed;

    NativeCelikomNotification(Context app,NativeCurrentSong songState,
            NativeOwnerControlPlane control) {
        Context target=app==null?null:app.getApplicationContext();
        targetContext=target==null?app:target;
        this.songState=songState;
        this.control=control;
        presence=new NativeWindowSongPresence(new NativeWindowSongPresence.Provider() {
            @Override public void query(String publisherId,
                    NativeWindowSongPresence.Reply reply) {
                if(control==null){reply.done(null,"owner_unavailable");return;}
                control.customerGet("tracks/version-status?service=yandex&track_id="+publisherId,
                    (data,error)->reply.done(data==null?null:
                        NativeWindowSongPresence.exactCatalogueStatus(
                            data.optString("status",""),
                            data.optString("request_status",""),
                            data.optString("state","")),error));
            }
            @Override public void resolve(String title,String artist,String album,
                    long durationMs,NativeWindowSongPresence.MetadataReply reply) {
                if(control==null){reply.done(null,null,"owner_unavailable");return;}
                NativeWindowSongPresence.resolveMetadata((path,response)->
                    control.customerGet(path,(data,error)->{
                        String status=data==null?null:
                            NativeWindowSongPresence.exactCatalogueStatus(
                                data.optString("status",""),
                                data.optString("request_status",""),
                                data.optString("state",""));
                        String id=data==null?null:data.optString("track_id","");
                        String reason=error!=null&&!error.isEmpty()?error
                            :data==null?"network_or_response_error"
                            :"unknown".equals(status)
                                ?data.optString("reason","identity_pending"):"";
                        response.done(id,status,reason);
                    }),title,artist,album,durationMs,reply);
            }
        },()->main.post(()->{
            if(songState!=null)update(songState.state());
        }));
        manager=targetContext==null?null
            :(NotificationManager)targetContext.getSystemService(Context.NOTIFICATION_SERVICE);
        smallIcon=makeSmallIcon();
        if(songState!=null)songState.addObserver(this);
    }

    /** Never open a system permission prompt automatically; publish only if already granted. */
    void refreshIfPermissionGranted() {
        if(closed)return;
        active=true;
        if(targetContext==null||manager==null)return;
        if(Build.VERSION.SDK_INT>=33
                &&targetContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    !=PackageManager.PERMISSION_GRANTED)return;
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
        if(closed)return;
        if(state==null||targetContext==null||manager==null)return;
        // Keep the exact selected Yandex song visible even when CELIKOM is
        // disabled, so the owner can distinguish "Отключено" from "Пауза".
        // Yandex's own player notification stays under Yandex's control.
        if(state.song==null) {
            active=false;
            try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
            return;
        }
        if(control!=null) {
            String publisherId=state.publisherTrackIdOwnerEpoch==state.ownerEpoch
                ?state.publisherTrackId:null;
            presence.observe(state.song.id,publisherId,state.revision,state.ownerEpoch,
                control.hasSession(),state.song.title,state.song.artist,
                state.song.album,state.song.durationMs);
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

        // Same status-only resolver and exact owner/revision/grant checks as
        // the panel. Actions stay absent for CHECKING/PENDING/APPROVED/UNKNOWN.
        boolean suggest=canSuggestFor(state.song);
        if(suggest&&state.song.canUpload()) {
            PendingIntent action=activityIntent("upload",state.song,REQUEST_UPLOAD);
            if(action!=null)builder.addAction(new Notification.Action.Builder(
                smallIcon,"Загрузить",action).build());
        }
        if(suggest) {
            PendingIntent action=activityIntent("suggest",state.song,REQUEST_SUGGEST);
            if(action!=null)builder.addAction(new Notification.Action.Builder(
                smallIcon,"Предложить",action).build());
        }
        try {manager.notify(NOTIFICATION_ID,builder.build());}catch(Throwable ignored) {}
    }

    /** Status-only ID, never an audio/MediaSession control identifier. */
    String publisherForNotification(NativeCurrentSong.Snapshot pinned) {
        if(pinned==null||control==null||!canSuggestFor(pinned))return null;
        NativeCurrentSong.State current=songState.state();
        return presence.publisherForStatus(pinned.id,pinned.revision,current.ownerEpoch);
    }

    boolean canSuggestFor(NativeCurrentSong.Snapshot pinned) {
        if(pinned==null||songState==null||control==null
                ||!songState.same(pinned,false))return false;
        NativeCurrentSong.State current=songState.state();
        if(current.song==null||current.revision!=pinned.revision
                ||current.ownerEpoch!=control.ownerEpoch()
                ||current.sessionSuspended)return false;
        NativeWindowSongPresence.View view=presence.view();
        String publisherId=presence.publisherForStatus(
            pinned.id,pinned.revision,current.ownerEpoch);
        boolean matched=publisherId!=null&&presence.matchesPublisher(
            pinned.id,publisherId,pinned.revision,current.ownerEpoch);
        boolean grant=matched&&(control.hasFreshFileInfoGrant(
            publisherId,pinned.revision)
            ||control.hasVerifiedCurrentTrackReplacement(publisherId)
            ||songState.hasSignedGrantApproval(pinned,current.ownerEpoch));
        return NativeWindowSongPresence.allowsSuggest(view.status,view.refreshing,
            pinned.canSuggest(),control.hasSession(),current.sessionSuspended,
            current.ownerEpoch==control.ownerEpoch(),matched,grant)
            &&!"approved".equals(current.versionStatus)
            &&!"pending".equals(current.versionStatus);
    }

    void markPending(NativeCurrentSong.Snapshot pinned) {
        if(pinned!=null&&control!=null)presence.markPending(
            pinned.id,pinned.revision,control.ownerEpoch());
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
        closed=true;
        active=false;
        presence.close();
        if(songState!=null)songState.removeObserver(this);
        if(manager!=null)try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
    }

}
