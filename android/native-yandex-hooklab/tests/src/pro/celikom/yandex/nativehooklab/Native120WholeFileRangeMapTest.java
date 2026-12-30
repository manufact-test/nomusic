package pro.celikom.yandex.nativehooklab;

import android.net.Uri;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Map;

/** Synthetic UC2 byte-offset proof only. No publisher DEX, hook, or playback. */
public final class Native120WholeFileRangeMapTest {
    private static int assertions;
    private static void yes(boolean condition,String name) {
        assertions++;
        if(!condition)throw new AssertionError(name+" (#"+assertions+")");
    }
    public static final class SyntheticUc2 {
        public final long uriOffset,absolutePosition,contentLength;
        public SyntheticUc2(Uri uri,long offset,int method,byte[] body,
                Map<String,String> headers,long position,long length,
                String key,int flags) {
            uriOffset=offset;absolutePosition=position;contentLength=length;
        }
    }
    public static final class MissingOffsetUc2 {
        public final long absolutePosition,contentLength;
        public MissingOffsetUc2(Uri uri,long offset,int method,byte[] body,
                Map<String,String> headers,long position,long length,
                String key,int flags) {
            absolutePosition=position;contentLength=length;
        }
    }

    private static SyntheticUc2 spec(long offset,long position,long length) {
        return new SyntheticUc2(Uri.parse("https://publisher.invalid/original"),
                offset,1,null,Collections.emptyMap(),position,length,"key",0);
    }
    private static void rejects(Native120WholeFileRangeMap map,
            Object request,Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.SignedAsset signed,String name)
            throws Exception {
        boolean denied=false;
        try {map.map(request,selected,signed);}
        catch(IOException expected) {denied=true;}
        yes(denied,name);
    }
    private static void rejectsAfterLocalRead(Native120WholeFileRangeMap map,
            Object request,Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.SignedAsset signed,String name)
            throws Exception {
        boolean denied=false;
        try {map.map(request,selected,signed,true);}
        catch(IOException expected) {denied=true;}
        yes(denied,name);
    }
    private static String hash(File file) throws Exception {
        byte[] raw=MessageDigest.getInstance("SHA-256").digest(
                Files.readAllBytes(file.toPath()));
        StringBuilder h=new StringBuilder(64);
        for(byte b:raw)h.append(String.format("%02x",b&0xff));
        return h.toString();
    }
    public static void main(String[] args) throws Exception {
        NativeDataSpecRangeReader reader=NativeDataSpecRangeReader
                .resolveWithProbe(SyntheticUc2.class,
                        Uri.parse("https://celikom.invalid/shape"));
        Native120WholeFileRangeMap map=
                Native120WholeFileRangeMap.fromCalibratedReader(reader);
        File file=File.createTempFile("celikom-uc2-local-",".mp3");
        file.deleteOnExit();
        Files.write(file.toPath(),"1234567890".getBytes(StandardCharsets.US_ASCII));
        Object track=new Object(),album=new Object(),edition=new Object(),
                queue=new Object(),period=new Object(),child=new Object(),factory=new Object();
        Native120SourceFirstAdapter.Selected selected=
                new Native120SourceFirstAdapter.Selected(
                    track,album,edition,queue,period,child,factory,32,
                    "42884423","41","edition-one");
        final boolean[] current={true};
        NativeProxyDataSourceFactory.Binding b=
                new NativeProxyDataSourceFactory.Binding(file,32,
                    "42884423","41","edition-one",()->current[0]);
        long expiry=System.currentTimeMillis()+100000L;
        Native120SourceFirstAdapter.SignedAsset signed=
                new Native120SourceFirstAdapter.SignedAsset(
                    b,10,hash(file),"audio/mpeg",expiry);
        NativeProxyDataSourceFactory.Range full=map.map(
                spec(0,0,-1),selected,signed);
        yes(full.position==0 && full.length==-1,
                "exact original unbounded whole-file request maps to local file zero");
        NativeProxyDataSourceFactory.Range finiteFirst=map.map(
                spec(0,0,1),selected,signed);
        yes(finiteFirst.position==0 && finiteFirst.length==-1,
                "positive publisher length cannot truncate the distinct signed MP3");
        rejects(map,spec(1,0,-1),selected,signed,
                "original URI-position-offset must not index another MP3");
        rejects(map,spec(0,1,-1),selected,signed,
                "publisher seek bytes cannot become local MP3 byte offset");
        rejects(map,spec(0,0,0),selected,signed,
                "zero-length original chunk cannot select local audio");
        rejects(map,spec(0,-1,-1),selected,signed,
                "negative publisher position rejected");
        rejects(map,spec(0,0,-2),selected,signed,
                "invalid publisher length rejected");

        NativeProxyDataSourceFactory.Range localSeek=map.map(
                spec(0,3,4),selected,signed,true);
        yes(localSeek.position==3 && localSeek.length==4,
                "after positive local bytes reach host, seek uses local MP3 coordinates");
        NativeProxyDataSourceFactory.Range localTail=map.map(
                spec(0,8,-1),selected,signed,true);
        yes(localTail.position==8 && localTail.length==-1,
                "local open-ended seek reads exact suffix to EOF");
        NativeProxyDataSourceFactory.Range localEmpty=map.map(
                spec(0,10,0),selected,signed,true);
        yes(localEmpty.position==10 && localEmpty.length==0,
                "zero-length local range at EOF preserves DataSpec semantics");
        rejectsAfterLocalRead(map,spec(0,9,2),selected,signed,
                "local finite range beyond signed EOF is rejected");
        rejectsAfterLocalRead(map,spec(0,11,-1),selected,signed,
                "local position after signed EOF is rejected");
        rejectsAfterLocalRead(map,spec(1,3,4),selected,signed,
                "nonzero URI-position-offset remains rejected after local commit");
        rejectsAfterLocalRead(map,spec(0,3,-2),selected,signed,
                "invalid local negative length remains rejected");
        rejects(map,new Object(),selected,signed,
                "foreign DataSpec cannot select local file");
        rejects(map,spec(0,0,-1),null,signed,
                "no exact current selection is not authorization");
        rejects(map,spec(0,0,-1),selected,null,
                "no approved local file is not authorization");
        Native120SourceFirstAdapter.SignedAsset mp4=
                new Native120SourceFirstAdapter.SignedAsset(
                        b,10,hash(file),"audio/mp4",expiry);
        rejects(map,spec(0,0,-1),selected,mp4,
                "owner-only MP3 map does not silently select MP4");
        Native120SourceFirstAdapter.Selected otherEdition=
                new Native120SourceFirstAdapter.Selected(
                    track,album,new Object(),queue,period,child,factory,32,
                    "42884423","41","different-edition");
        rejects(map,spec(0,0,-1),otherEdition,signed,
                "same track and Album Java ref but different edition cannot borrow asset");
        Native120SourceFirstAdapter.Selected nextGeneration=
                new Native120SourceFirstAdapter.Selected(
                    track,album,edition,queue,period,child,factory,33,
                    "42884423","41","edition-one");
        rejects(map,spec(0,0,-1),nextGeneration,signed,
                "stale source generation cannot borrow current file");
        current[0]=false;
        rejects(map,spec(0,0,-1),selected,signed,
                "revoked owner grant cannot select file");
        current[0]=true;
        Files.write(file.toPath(),"CHANGED___".getBytes(StandardCharsets.US_ASCII));
        rejects(map,spec(0,0,-1),selected,signed,
                "modified local bytes cannot pass digest verification");
        NativeDataSpecRangeReader noOffset=NativeDataSpecRangeReader
                .resolveWithProbe(MissingOffsetUc2.class,
                        Uri.parse("https://celikom.invalid/shape"));
        boolean missingRejected=false;
        try {Native120WholeFileRangeMap.fromCalibratedReader(noOffset);}
        catch(IllegalArgumentException expected) {missingRejected=true;}
        yes(missingRejected,
                "original UC2 missing uri-offset proof cannot map source");
        System.out.println("NATIVE120_WHOLE_FILE_UC2_RANGE_MAP_JVM_PASS checks="
                +assertions);
    }
}
