package pro.celikom.a1exitwitness;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A1-481: bounded, private, read-only Stop/Start forensic window.
 * No vendor player/data-source hooks, audio bytes, tokens or raw track metadata.
 * Writes run only at app startup, the authorized helper, and a WebPanel UI
 * snapshot (never inside a decoder, DataSource.open/read or AudioTrack callback).
 * UNKNOWN is not original: without selected Period -> decoder witness the
 * verdict remains UNPROVEN, including a real user's acoustic success.
 */
final class NativeA1481ForensicJournal {
    private static final String STORE="celikom_a1_481_forensic_v1";
    private static final int MAX_LINES=18;
    private static final int MAX_CHARS=5500;
    private static final AtomicBoolean MAIN_SEEN=new AtomicBoolean();
    private NativeA1481ForensicJournal(){}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(STORE,Context.MODE_PRIVATE);
    }
    private static long installedVersion(Context context) {
        try {
            return context.getPackageManager()
                .getPackageInfo(context.getPackageName(),0).getLongVersionCode();
        } catch(Exception missing) { return -1L; }
    }
    private static String append(String previous,String event) {
        String[] parts=(previous==null?"":previous).split("\\n");
        StringBuilder next=new StringBuilder();
        int from=Math.max(0,parts.length-(MAX_LINES-1));
        for(int i=from;i<parts.length;i++) if(!parts[i].isEmpty())
            next.append(parts[i]).append('\n');
        next.append(event).append('\n');
        if(next.length()>MAX_CHARS)
            return next.substring(next.length()-MAX_CHARS);
        return next.toString();
    }
    private static String stamp(String event) {
        return "event=A1_481_FORENSIC;"+event+";wall_ms="+System.currentTimeMillis()
            +";pid="+Process.myPid()+";thread=NON_AUDIO";
    }
    static synchronized void mainLaunch(Application app) {
        if(app==null||!app.getPackageName().equals(Application.getProcessName())
                ||!MAIN_SEEN.compareAndSet(false,true))return;
        try {
            SharedPreferences p=prefs(app);
            long version=installedVersion(app);
            boolean updated=p.getLong("version_code",-1L)!=version;
            long ordinal=updated?1L:p.getLong("launch_ordinal",0L)+1L;
            int previousPid=p.getInt("last_main_pid",-1);
            String event=stamp("stage=MAIN_LAUNCH;version_code="+version
                +";first_launch_after_version_update="+(updated?"YES":"NO")
                +";launch_ordinal_since_update="+ordinal
                +";restarted_process_id="+previousPid
                +";source_join=UNPROVEN_NO_CURRENT_DECODER_LINK");
            p.edit().putLong("version_code",version)
                .putLong("launch_ordinal",ordinal)
                .putInt("last_main_pid",Process.myPid())
                .putLong("switch_ordinal",updated?0:p.getLong("switch_ordinal",0))
                .putLong("seen_generation",updated?-1:p.getLong("seen_generation",-1))
                .putInt("selected_after_switch",updated?0:p.getInt("selected_after_switch",0))
                .putString("last_selected",updated?"":p.getString("last_selected",""))
                .putString("events",append(updated?"":p.getString("events",""),event))
                .commit(); // process may be restarted soon; not an audio thread
        } catch(Throwable ignored) { }
    }
    static synchronized void authorizedModeBoundary(Context context,String mode,long generation) {
        if(context==null||generation<=0||(!"START".equals(mode)&&!"STOP".equals(mode)))return;
        try {
            SharedPreferences p=prefs(context);
            if(p.getLong("seen_generation",-1)==generation)return;
            long ordinal=p.getLong("switch_ordinal",0)+1;
            String event=stamp("stage=AUTHORIZED_MODE_BOUNDARY;mode="+mode
                +";generation="+generation
                +";mode_switch_ordinal_since_update="+ordinal
                +";first_mode_switch_since_update="+(ordinal==1?"YES":"NO")
                +";warm_repeat_cycle="+(ordinal>1?"YES":"NO")
                +";source_join=UNPROVEN_NO_EXACT_SELECTED_PERIOD_DECODER");
            p.edit().putLong("seen_generation",generation)
                .putLong("switch_ordinal",ordinal)
                .putInt("selected_after_switch",0)
                .putString("last_selected","")
                .putString("events",append(p.getString("events",""),event))
                .commit();
        } catch(Throwable ignored) { }
    }
    private static String fingerprint(String salt,String mediaId,String publisherId) {
        if(mediaId==null||mediaId.isEmpty())return "";
        try {
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            byte[] bytes=md.digest((salt+"|"+mediaId+"|"+
                (publisherId==null?"":publisherId)).getBytes(StandardCharsets.UTF_8));
            StringBuilder result=new StringBuilder();
            for(int i=0;i<8;i++)result.append(String.format(Locale.ROOT,"%02x",bytes[i]&255));
            return result.toString();
        }catch(Exception failure){return "";}
    }
    static synchronized void selectedUiSnapshot(Context context,String mediaId,String publisherId,
            long ownerEpoch,long revision,String playback,boolean enabled) {
        if(context==null||mediaId==null||mediaId.isEmpty())return;
        try {
            SharedPreferences p=prefs(context);
            if(p.getLong("switch_ordinal",0)<1)return;
            int ordinal=p.getInt("selected_after_switch",0);
            if(ordinal>=3)return;
            String salt=p.getString("salt","");
            if(salt.isEmpty()){
                byte[] random=new byte[16];new SecureRandom().nextBytes(random);
                StringBuilder hex=new StringBuilder();
                for(byte b:random)hex.append(String.format(Locale.ROOT,"%02x",b&255));
                salt=hex.toString();
            }
            String digest=fingerprint(salt,mediaId,publisherId);
            if(digest.isEmpty()||digest.equals(p.getString("last_selected","")))return;
            ordinal++;
            String safePlayback="paused".equals(playback)?"PAUSED":
                "playing".equals(playback)?"PLAYING":
                "buffering".equals(playback)?"BUFFERING":"UNKNOWN";
            String event=stamp("stage=SELECTED_UI_SNAPSHOT;selected_vs_prefetch=UI_SELECTED_ONLY"
                +";first_selected_snapshot_after_switch="+(ordinal==1?"YES":"NO")
                +";first_datasource_open_after_switch=UNPROVEN"
                +";selected_ordinal="+ordinal+";track_fingerprint="+digest
                +";issuer_track_id="+(publisherId==null||publisherId.isEmpty()?"UNPROVEN":"HASHED_ONLY")
                +";issuer_edition=UNPROVEN;period_uid=UNPROVEN"
                +";fileinfo_signed_grant=UNJOINED;cachekey_factory=UNJOINED"
                +";datasource_open_read=UNJOINED;decoder_binding=UNJOINED"
                +";mode_intent="+(enabled?"START":"STOP")
                +";playback="+safePlayback+";owner_epoch="+ownerEpoch
                +";song_revision="+revision
                +";verdict=UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN");
            p.edit().putString("salt",salt).putString("last_selected",digest)
                .putInt("selected_after_switch",ordinal)
                .putString("events",append(p.getString("events",""),event))
                .apply(); // UI snapshot, no decoder/audio callback
        }catch(Throwable ignored) { }
    }
    static void export(Context context,OutputStream output) throws IOException {
        if(context==null||output==null)return;
        SharedPreferences p=prefs(context);
        String events=p.getString("events","");
        String summary="event=A1_481_FORENSIC_SUMMARY;first_launch_after_version_update="
            +(p.getLong("launch_ordinal",0)==1?"YES":"NO")
            +";launch_ordinal_since_update="+p.getLong("launch_ordinal",0)
            +";mode_switch_ordinal_since_update="+p.getLong("switch_ordinal",0)
            +";selected_window="+p.getInt("selected_after_switch",0)
            +";verdict=UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN;thread=OTHER\n";
        output.write(summary.getBytes(StandardCharsets.UTF_8));
        output.write(events.getBytes(StandardCharsets.UTF_8));
    }
}
