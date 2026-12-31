package pro.celikom.a1exitwitness;

import org.json.JSONObject;
import org.json.JSONArray;
import java.nio.charset.StandardCharsets;

public final class NativeSupportEvidenceTest {
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    private static final String READ="READ_SRC_7_SEL_11_OPEN_STOP_OPEN_EPOCH_4_BIRTH_EPOCH_-1_READ_STOP_READ_EPOCH_4_KIND_UNKNOWN_PATCH_0_PATCH_EPOCH_-1_JOIN_EXACT_A615_R_FILE_UABCDEF123456_KP123ABC456DEF";
    private static String trace(long rev,long epoch,String digest,String stage,String reason,long at){
        return "event=CELIKOM_SONG_STATUS_TRACE;revision="+rev+";owner_epoch="+epoch
            +";media_digest="+digest+";prefetch_proven=0;stage="+stage
            +";outcome=FAILED;reason="+reason+";elapsed_ms="+at+";duration_ms=80;thread=OTHER\n";
    }
    private static JSONObject request(boolean song,String body)throws Exception{
        JSONObject request=new JSONObject().put("kind",song?"song":"general").put("message",body)
            .put("request_key","00000000-0000-4000-8000-000000000001");
        if(song)request.put("report",new JSONObject().put("category","wrong_version")
            .put("version","1.0.0").put("track",new JSONObject().put("id","12345"))
            .put("diagnostics",new JSONObject().put("enabled",false)));
        return request;
    }
    public static void main(String[] args)throws Exception{
        NativeCurrentSong.Snapshot pinned=new NativeCurrentSong.Snapshot("12345","title","artist","album",100000L,9);
        NativeCurrentSong.State state=new NativeCurrentSong.State(pinned,"11111","approved","",
            "working","playing",true,false,9,4,0,4,false);
        String raw=READ.substring(5).replaceAll("[^A-Z0-9_]","_");
        String prefix=raw.substring(0,Math.min(64,raw.length()));
        String join="event=A1_561_FIRST_POSITIVE_READ_OWNER_JOIN;media_session_id=12345;metadata_revision=9"
            +";owner_selection=MATCH;data_source_relation=SAME;observed_at_ms=900;source_read="+prefix+"\n";
        String main=trace(8,4,"abcdef0123456789","HTTP","LOGIN_REQUIRED",900)
            +trace(9,3,"abcdef0123456789","HTTP","LOGIN_REQUIRED",900)
            +trace(9,4,"different_digest","HTTP","LOGIN_REQUIRED",900)
            +trace(9,4,"abcdef0123456789","HTTP","HTTP_404",950)
            +trace(9,4,"abcdef0123456789","SUGGEST_RESULT","IDB_SOURCE_GAP",980)
            +trace(9,4,"abcdef0123456789","SUGGEST_RESULT","SECRET_TOKEN_ID",985)
            +join+"event=A1_615_CACHE_KEY_DECISION;origin=STOP_UNCHANGED;error=UABCDEF123456_I123ABC456DEF_O123ABC456DEF;thread=OTHER\n"
            +"event=MAINLINE_SWITCH_PRIORITY_SECTION;origin=MAIN;error=BEGIN\n"
            +trace(9,4,"abcdef0123456789","HTTP","LOGIN_REQUIRED",998);
        String mode="event=CELIKOM_MODE_SWITCH;origin=MAIN_CONTROL;stage=STOP_TAP;mode=STOP;"
            +"enabled=NO;detail=EXPLICIT;wall_ms=700;pid=12345;thread=MAIN\n";
        JSONObject evidence=NativeSupportEvidence.collect(34,false,true,false,"stop",state,pinned,4,
            "abcdef0123456789",main,new String[]{READ},mode,1000,1000);
        check(evidence.getJSONArray("status").length()==3,"Only same revision/epoch/digest, no priority duplicates");
        check(evidence.getJSONArray("status").getJSONObject(0).getString("reason").equals("HTTP_404"),"Network result retained");
        JSONObject source=evidence.getJSONObject("source");
        check(source.getString("route").equals("FILE")&&source.getString("keyKind").equals("P")
            &&source.getString("keyDecision").equals("STOP_UNCHANGED"),"A615 source joined without leaking fingerprints");
        check(evidence.getJSONArray("modes").length()==1,"Mode transition retained");
        for(String forbidden:new String[]{"SECRET","ABCDEF123456","123ABC456DEF","abcdef0123456789","12345","11111","title","artist","album","wall_ms","pid"})
            check(!evidence.toString().contains(forbidden),"No private value "+forbidden);
        JSONObject conflict=NativeSupportEvidence.collect(34,false,true,false,"stop",state,pinned,4,
            "abcdef0123456789",main,new String[]{READ,READ.replace("_R_FILE_","_R_OTHER_NET_")},mode,1000,1000);
        check(!conflict.has("source"),"Conflicting source observations fail closed");
        JSONObject wrong=NativeSupportEvidence.collect(34,false,true,false,"stop",state,pinned,4,
            "abcdef0123456789",main.replace(";metadata_revision=9",";metadata_revision=8"),new String[]{READ},mode,1000,1000);
        check(!wrong.has("source"),"Other revision cannot be associated");
        JSONObject general=NativeSupportEvidence.collect(34,false,true,false,"stop",state,null,4,
            "abcdef0123456789",main,new String[]{READ},mode,1000,1000);
        for(String field:new String[]{"playback","catalogue","status","source","publisherIdentity"})
            check(!general.has(field),"General report never includes "+field);
        JSONObject payload=request(true,"message");
        NativeSupportEvidence.attach(payload,evidence,true,"100.75");
        check(payload.getJSONObject("client").getString("platform").equals("android")
            &&payload.getJSONObject("report").getString("version").equals("100.75"),"Actual version for song");
        JSONObject gp=request(false,"message");
        NativeSupportEvidence.attach(gp,general,false,"100.75");
        check(gp.getJSONObject("support_diagnostics").getJSONObject("diagnostics").getJSONObject("android").getString("scope").equals("general"),"General report envelope");
        JSONObject huge=request(true,"я".repeat(2800));
        NativeSupportEvidence.attach(huge,new JSONObject(evidence.toString()),true,"100.75");
        check(huge.getString("message").equals("я".repeat(2800)),"Message retained");
        check(huge.toString().getBytes(StandardCharsets.UTF_8).length<=8192,"Bounded request");
        // Verify that optional evidence is trimmed before the message.
        JSONObject noisy=new JSONObject(evidence.toString());
        JSONArray many=new JSONArray();
        for(int i=0;i<16;i++)many.put(new JSONObject().put("stage","SUGGEST_RESULT").put("result","FAILED")
            .put("reason","NETWORK_OR_RESPONSE_ERROR").put("ageMs",300000).put("durationMs",300000));
        noisy.put("status",many);
        JSONObject tight=request(true,"я".repeat(3000));
        NativeSupportEvidence.attach(tight,noisy,true,"100.75");
        check(tight.toString().getBytes(StandardCharsets.UTF_8).length<=7500&&tight.getString("message").length()==3000,"Trim oldest rows first");
        check(tight.getJSONObject("client").getString("version").equals("100.75"),"Version survives diagnostic trimming");
        System.out.println("A1_616_SUPPORT_EVIDENCE_PAYLOAD_PRIVACY_BOUNDARY_PASS");
        if(args.length>0){
            java.nio.file.Files.writeString(java.nio.file.Path.of(args[0]),payload.toString());
            java.nio.file.Files.writeString(java.nio.file.Path.of(args[0]+".general"),gp.toString());
        }
    }
}
