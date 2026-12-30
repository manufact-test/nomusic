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
import java.util.function.Supplier;
import org.json.JSONObject;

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
    private final Supplier<NativeOwnerControlPlane> ownerSupplier;
    private final NativeWindowSongPresence catalogue;
    private NativeCelikomBackgroundPresence background;
    private final Runnable contributionListener;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final NotificationManager manager;
    private final Icon smallIcon;
    private volatile boolean active;
    private volatile boolean closed;

    NativeCelikomNotification(Context app,NativeCurrentSong songState,
            Supplier<NativeOwnerControlPlane> ownerSupplier) {
        Context target=app==null?null:app.getApplicationContext();
        targetContext=target==null?app:target;
        this.songState=songState;
        this.ownerSupplier=ownerSupplier;
        // Notification uses the SAME status-only catalogue rules as the panel,
        // but has its own lifecycle because the panel can be closed.
        // No player/decoder/FileInfo or Start/Stop access is introduced.
        this.catalogue=new NativeWindowSongPresence(
            new NativeWindowSongPresence.Provider() {
                @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                    NativeOwnerControlPlane owner=currentOwner();
                    if(owner==null||!owner.hasSession()) {
                        reply.done(null,"login_required");return;
                    }
                    owner.customerGet("tracks/version-status?service=yandex&track_id="+id,
                        (data,error)->reply.done(data==null?null:
                            NativeWindowSongPresence.exactCatalogueStatus(
                                data.optString("status",""),data.optString("request_status",""),
                                data.optString("state","")),error));
                }
                @Override public void resolve(String title,String artist,String album,
                        long durationMs,NativeWindowSongPresence.MetadataReply reply) {
                    NativeWindowSongPresence.resolveMetadata((path,response)->{
                        NativeOwnerControlPlane owner=currentOwner();
                        if(owner==null||!owner.hasSession()) {
                            response.done(null,null,"login_required");return;
                        }
                        owner.customerGet(path,(data,error)->{
                            String status=data==null?null:
                                NativeWindowSongPresence.exactCatalogueStatus(
                                    data.optString("status",""),
                                    data.optString("request_status",""),
                                    data.optString("state",""));
                            String lookupError=error==null?"":error;
                            if(data==null&&lookupError.isEmpty())
                                lookupError="network_or_response_error";
                            else if("unknown".equals(status)&&lookupError.isEmpty())
                                lookupError=data.optString("reason","identity_pending");
                            response.done(data==null?null:data.optString("track_id",""),
                                status,lookupError);
                        });
                    },title,artist,album,durationMs,reply);
                }
            },
            ()->main.post(()->update(songState==null?null:songState.state())));
        manager=targetContext==null?null
            :(NotificationManager)targetContext.getSystemService(Context.NOTIFICATION_SERVICE);
        smallIcon=makeSmallIcon();
        contributionListener=()->main.post(()->{
            if(!closed)update(songState==null?null:songState.state());
        });
        ensureContributionBackground();
        if(songState!=null)songState.addObserver(this);
    }

    /** Never open a system permission prompt automatically; publish only if already granted. */
    void refreshIfPermissionGranted() {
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
        // Use the latest snapshot; queued observer callbacks must not resurrect
        // previous-track actions in Android's persistent notification.
        main.post(()->update(songState==null?null:songState.state()));
    }

    private void ensureContributionBackground() {
        if(targetContext==null||songState==null)return;
        NativeOwnerControlPlane owner=currentOwner();
        if(owner==null)return;
        NativeCelikomBackgroundPresence next=
            NativeCelikomBackgroundPresence.ensure(targetContext,owner,songState);
        if(next!=background) {
            if(background!=null)background.removeListener(contributionListener);
            background=next;
            if(background!=null)background.addListener(contributionListener);
        }
    }

    private NativeOwnerControlPlane currentOwner() {
        try {return ownerSupplier==null?null:ownerSupplier.get();}
        catch(RuntimeException unavailable) {return null;}
    }

    /** Fail closed until catalogue status and ID for this exact revision are verified. */
    static boolean showActions(NativeCurrentSong.State state,
            NativeWindowSongPresence.View view,boolean exactMatch,
            boolean conflictingGrant,boolean currentOwner) {
        return state!=null&&state.song!=null&&view!=null
            &&NativeWindowSongPresence.allowsSuggest(
                view.status,view.refreshing,state.song.canSuggest(),
                state.signedIn,state.sessionSuspended,currentOwner,
                exactMatch,conflictingGrant);
    }

    private void update(NativeCurrentSong.State state) {
        if(closed||targetContext==null||manager==null||songState==null)return;
        state=songState.state();
        if(state==null)return;
        ensureContributionBackground();
        // Keep the exact selected Yandex song visible even when CELIKOM is
        // disabled, so the owner can distinguish "Отключено" from "Пауза".
        // Yandex's own player notification stays under Yandex's control.
        if(state.song==null) {
            active=false;
            catalogue.observe(null,null,state.revision,state.ownerEpoch,false);
            try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
            return;
        }
        if(!active||!permissionGranted())return;
        NativeOwnerControlPlane owner=currentOwner();
        boolean session=state.signedIn&&owner!=null&&owner.hasSession();
        String exact=state.hasPublisherIdentity()?state.publisherTrackId:null;
        // Reuse the background's already verified current-song catalogue.
        // Do not run a second metadata/HTTP identity lookup just to show
        // the SAME notification actions. Its own fallback is only for a
        // missing background controller, and remains fail-closed.
        NativeWindowSongPresence catalogue=
            background==null?this.catalogue:background.presence();
        if(background==null)
            catalogue.observe(state.song.id,exact,state.song.revision,state.ownerEpoch,
                session,state.song.title,state.song.artist,state.song.album,
                state.song.durationMs);
        NativeWindowSongPresence.View view=catalogue.view();
        String catalogueId=catalogue.publisherForStatus(
            state.song.id,state.song.revision,state.ownerEpoch);
        boolean matched=catalogueId!=null&&catalogue.matchesPublisher(
            state.song.id,catalogueId,state.song.revision,state.ownerEpoch);
        String playbackScope=NativeCelikomBackgroundPresence.sessionScope(targetContext,owner);
        boolean confirmedPlayback=ExitCallsiteWitness.confirmedUiPlaybackPublisherFor(
            state,playbackScope)!=null;
        boolean positiveEvidence="approved".equals(state.versionStatus)
            ||confirmedPlayback
            ||"pending".equals(state.versionStatus)
            ||songState.hasSignedGrantApproval(state.song,state.ownerEpoch)
            ||exact!=null&&owner!=null&&(owner.hasFreshFileInfoGrant(
                exact,state.song.revision)
                ||owner.hasVerifiedCurrentTrackReplacement(exact));
        boolean currentOwner=session&&owner.ownerEpoch()==state.ownerEpoch;
        String status=NativeWindowSongPresence.selectedVersionStatus(
            view.status,state.versionStatus,state.hasPublisherIdentity()
                &&!state.versionStatusRefreshing,
            confirmedPlayback||songState.hasSignedGrantApproval(state.song,state.ownerEpoch));
        boolean playbackNotConfirmed=ExitCallsiteWitness.approvalUiWaitingForPlayback(
            state,matched?catalogueId:null,
            playbackScope,status);
        boolean approvalPendingPlayback=matched&&playbackNotConfirmed
            &&"approved".equals(status);
        // Pending/approved-but-not-playing actions reopen read-only status cards.
        // The native panel still enforces the unchanged actual version and POST gates.
        boolean readOnlyPending=matched&&currentOwner&&!state.sessionSuspended
            &&state.song.canSuggest()
            &&("pending".equals(status)||approvalPendingPlayback);
        boolean actions=showActions(state,view,matched,positiveEvidence,currentOwner)
            ||readOnlyPending;
        ensureChannel();

        String content=state.song==null?"Текущая песня не определена":state.song.display();
        NativeTrackContributionPresence.View contributionView=
            background==null?null:background.contributionViewFor(state);
        // The notification uses the same presentation decision as WebPanel.
        // Never mutate the verified request or audio status used by submission.
        String contributionLabel=contributionView==null?""
            :contributionView.notificationLabel();
        // The independent contribution GET can report approval before the
        // catalogue view catches up. Never let it bypass the same playback latch.
        if(confirmedPlayback) {
            String requestLabel=contributionView==null?"":contributionView.suggestionLabel();
            contributionLabel=requestLabel.isEmpty()?"Версия доступна":
                requestLabel+" · Версия доступна";
        } else if(playbackNotConfirmed&&contributionView!=null
                &&"approved".equals(contributionView.audioStatus))
            contributionLabel=new NativeTrackContributionPresence.View(
                contributionView.available,contributionView.refreshing,
                contributionView.requestStatus,"pending",contributionView.revision,
                contributionView.ownerEpoch,contributionView.accountScope,0L)
                    .notificationLabel();
        // Contribution state is separate from the playback/connection line.
        String header="Яндекс Музыка • CELIKOM";

        Notification.Builder builder=Build.VERSION.SDK_INT>=26
            ?new Notification.Builder(targetContext,CHANNEL_ID)
            :new Notification.Builder(targetContext);
        builder.setSmallIcon(smallIcon)
            .setContentTitle(header)
            .setContentText(content)
            .setContentInfo(contributionLabel.isEmpty()?null:contributionLabel)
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

        // Verified NONE permits the original actions; pending opens only the
        // existing read-only cards. Confirmed active audio disables the actions.
        // The panel still rechecks the exact song and server gates on tap.
        if(actions) {
            PendingIntent action=activityIntent("suggest",state.song,REQUEST_SUGGEST);
            if(action!=null) {
                builder.addAction(new Notification.Action.Builder(
                    Icon.createWithResource(targetContext,android.R.drawable.ic_menu_send),"Предложить",action).build());
            }
        }
        if(actions&&state.song.canUpload()) {
            PendingIntent action=activityIntent("upload",state.song,REQUEST_UPLOAD);
            if(action!=null) {
                builder.addAction(new Notification.Action.Builder(
                    Icon.createWithResource(targetContext,android.R.drawable.ic_menu_upload),"Загрузить",action).build());
            }
        }
        // Show readable labeled actions in expanded Android notifications.
        // MediaStyle replaced both action labels with small CELIKOM icons.
        builder.setStyle(new Notification.BigTextStyle().bigText(content));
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
        closed=true;
        if(background!=null)background.removeListener(contributionListener);
        catalogue.close();
        if(songState!=null)songState.removeObserver(this);
        if(manager!=null)try {manager.cancel(NOTIFICATION_ID);}catch(Throwable ignored) {}
    }

}
