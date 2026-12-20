package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.ClipData;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import java.io.*;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;

/** Isolated, opt-in, system-confirmed APK update. Never interacts with audio. */
final class NativeOwnerUpdateCenter {
    interface Events { void update(String state, String message, long code, int percent); }
    private static final String HOST="celikom.com";
    private static final String FEED="https://"+HOST+"/updates/android/a1-stable.json";
    private static final String OWNER_FEED="https://"+HOST+"/updates/android/a1-owner.json";
    private static final String PACKAGE="pro.celikom.yandex.nativeclonelab";
    private static final String SIGNER="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf";
    private static final long MAX_BYTES=200L*1024*1024;
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final Handler UI=new Handler(Looper.getMainLooper());
    private final Activity host;
    private final Context app;
    private final Events events;
    private volatile Offer offer;
    private volatile boolean busy, closed;
    private volatile long activeDownload=-1;
    private volatile String ownerAuthorization;
    private volatile boolean ownerMode;

    private static final class Offer {
        final long code,size;
        final String version,url,sha,notes,authorization;
        final boolean ownerOnly;
        Offer(long code,long size,String version,String url,String sha,String notes,
              boolean ownerOnly,String authorization) {
            this.code=code;this.size=size;this.version=version;
            this.url=url;this.sha=sha;this.notes=notes;
            this.ownerOnly=ownerOnly;this.authorization=authorization;
        }
    }

    NativeOwnerUpdateCenter(Activity host,Events events) {
        this.host=host;this.app=host.getApplicationContext();this.events=events;
    }
    private void report(String state,String message,long code,int percent) {
        UI.post(()->{if(!closed)events.update(state,message,code,percent);});
    }
    void close() {
        closed=true;
        ownerAuthorization=null;
        offer=null;
        long id=activeDownload;
        if(id>=0) {
            DownloadManager manager=(DownloadManager)app.getSystemService(Context.DOWNLOAD_SERVICE);
            if(manager!=null)manager.remove(id);
        }
    }
    void stableCheck() {
        if(busy||closed)return;
        ownerMode=false;ownerAuthorization=null;offer=null;
        check();
    }
    void ownerCheck(String username,String password) {
        if(busy||closed)return;
        if(username==null||password==null||username.length()<1||username.length()>128
                ||password.length()<8||password.length()>200
                ||!username.matches("[A-Za-z0-9@._+-]+")||username.contains(":")) {
            report("error","Укажите отдельные данные доступа к тестовым обновлениям.",0,0);
            return;
        }
        ownerAuthorization="Basic "+Base64.encodeToString(
            (username+":"+password).getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP);
        ownerMode=true;offer=null;
        check();
    }
    void check() {
        if(busy||closed)return;
        final boolean test=ownerMode;
        final String auth=ownerAuthorization;
        busy=true;
        report("checking","Проверяем обновления…",0,0);
        IO.execute(()->{
            try {
                ensureSigner(app);
                Offer next=readOffer(app,test,auth);
                if(closed)return;
                offer=next;
                if(next==null)report("latest",test?"Тестовый канал: новых версий нет.":"У вас установлена последняя версия CELIKOM.",0,0);
                else report("available",(test?"Тестовая версия ":"Доступна версия ")+next.version+
                    (next.notes.isEmpty()?"":" · "+next.notes),next.code,0);
            }catch(Exception failure){
                offer=null;
                report("error","Не удалось проверить обновления. Попробуйте позже.",0,0);
            }finally{busy=false;}
        });
    }
    void download() {
        Offer target=offer;
        if(target==null||busy||closed)return;
        if(Build.VERSION.SDK_INT>=26&&!app.getPackageManager().canRequestPackageInstalls()) {
            report("permission","Разрешите установку из CELIKOM в настройках Android.",target.code,0);
            try {
                host.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:"+app.getPackageName())));
            }catch(RuntimeException failure){
                report("error","Не удалось открыть настройки установки APK.",target.code,0);
            }
            return;
        }
        busy=true;
        report("downloading","Скачиваем обновление…",target.code,0);
        IO.execute(()->{
            long id=-1;
            try {
                ensureSigner(app);
                if(target.code<=installed(app))throw new SecurityException("not newer");
                if(!trusted(target.url))throw new SecurityException("untrusted URL");
                File dir=app.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if(dir==null||!dir.isDirectory()||dir.getUsableSpace()<target.size*2)
                    throw new IOException("insufficient space");
                DownloadManager dm=(DownloadManager)app.getSystemService(Context.DOWNLOAD_SERVICE);
                if(dm==null)throw new IOException("download manager unavailable");
                DownloadManager.Request request=new DownloadManager.Request(Uri.parse(target.url));
                // Owner-only Basic credential never enters the public stable request.
                if(target.ownerOnly)request.addRequestHeader("Authorization",target.authorization);
                request.setMimeType("application/vnd.android.package-archive");
                request.setAllowedOverRoaming(false);
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
                request.setDestinationInExternalFilesDir(app,Environment.DIRECTORY_DOWNLOADS,
                    "CELIKOM-"+target.code+"-"+target.sha+".apk");
                id=dm.enqueue(request);activeDownload=id;
                long deadline=android.os.SystemClock.elapsedRealtime()+20*60*1000L;
                int previous=-1;
                boolean finished=false;
                while(!closed&&android.os.SystemClock.elapsedRealtime()<deadline){
                    try(Cursor cursor=dm.query(new DownloadManager.Query().setFilterById(id))){
                        if(cursor==null||!cursor.moveToFirst())throw new IOException("download missing");
                        int state=cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                        if(state==DownloadManager.STATUS_FAILED)throw new IOException("download failed");
                        if(state==DownloadManager.STATUS_SUCCESSFUL){finished=true;break;}
                        long received=cursor.getLong(cursor.getColumnIndexOrThrow(
                            DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        if(received>target.size)throw new IOException("too many bytes");
                        int percent=(int)Math.min(99,received*100/target.size);
                        if(previous!=percent){report("downloading","Скачиваем обновление…",target.code,percent);previous=percent;}
                    }
                    Thread.sleep(800);
                }
                if(closed)return;
                if(!finished)throw new IOException("timeout");
                Uri uri=dm.getUriForDownloadedFile(id);
                if(uri==null||!"content".equals(uri.getScheme()))throw new SecurityException("unsafe URI");
                report("verifying","Проверяем контрольную сумму и подпись…",target.code,100);
                File staging=File.createTempFile("celikom-apk-",".apk",app.getCacheDir());
                try {
                    MessageDigest hash=MessageDigest.getInstance("SHA-256");
                    long bytes=0;
                    try(ParcelFileDescriptor pfd=dm.openDownloadedFile(id);
                        InputStream input=new FileInputStream(pfd.getFileDescriptor());
                        FileOutputStream output=new FileOutputStream(staging)){
                        byte[] block=new byte[32768];int n;
                        while((n=input.read(block))!=-1){
                            bytes+=n;if(bytes>target.size||bytes>MAX_BYTES)throw new SecurityException("large APK");
                            hash.update(block,0,n);output.write(block,0,n);
                        }
                        output.getFD().sync();
                    }
                    if(bytes!=target.size||!target.sha.equals(hex(hash.digest())))
                        throw new SecurityException("SHA-256 mismatch");
                    verifyArchive(app,staging,target);
                }finally{staging.delete();}
                if(closed)return;
                report("installing","APK проверена. Подтвердите установку в Android.",target.code,100);
                Intent intent=new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri,"application/vnd.android.package-archive");
                intent.setClipData(ClipData.newRawUri("CELIKOM",uri));
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
                app.startActivity(intent);
                id=-1; // Preserve system-managed download until OS installer finishes.
            }catch(Exception failure){
                report("error","Загрузка или проверка APK не удалась. Текущая версия не затронута.",target.code,0);
            }finally{
                if(id>=0) {
                    DownloadManager dm=(DownloadManager)app.getSystemService(Context.DOWNLOAD_SERVICE);
                    if(dm!=null)dm.remove(id);
                }
                activeDownload=-1;busy=false;
            }
        });
    }
    private static long installed(Context ctx)throws Exception {
        PackageInfo info=ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0);
        return Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
    }
    private static String hex(byte[] digest){
        StringBuilder out=new StringBuilder(digest.length*2);
        for(byte b:digest)out.append(String.format(Locale.ROOT,"%02x",b&255));
        return out.toString();
    }
    private static String hash(byte[] bytes)throws Exception{
        return hex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private static Signature[] signers(PackageInfo info)throws Exception{
        if(Build.VERSION.SDK_INT>=28) {
            if(info.signingInfo==null)return null;
            return info.signingInfo.getApkContentsSigners();
        }
        return info.signatures;
    }
    private static int signingFlag(){
        return Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:
            PackageManager.GET_SIGNATURES;
    }
    private static void ensureSigner(Context ctx)throws Exception{
        if(!PACKAGE.equals(ctx.getPackageName()))throw new SecurityException("wrong app");
        PackageInfo info=ctx.getPackageManager().getPackageInfo(PACKAGE,signingFlag());
        Signature[] sig=signers(info);
        if(sig==null||sig.length!=1||!SIGNER.equals(hash(sig[0].toByteArray())))
            throw new SecurityException("wrong signer");
    }
    private static void verifyArchive(Context ctx,File file,Offer next)throws Exception{
        PackageInfo info=ctx.getPackageManager().getPackageArchiveInfo(
            file.getAbsolutePath(),signingFlag());
        if(info==null||!PACKAGE.equals(info.packageName)
                ||(Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode)!=next.code)
            throw new SecurityException("wrong APK identity");
        Signature[] sig=signers(info);
        if(sig==null||sig.length!=1||!SIGNER.equals(hash(sig[0].toByteArray())))
            throw new SecurityException("wrong APK signer");
    }
    private static boolean trusted(String string){
        try {
            URL url=new URL(string);
            return "https".equals(url.getProtocol())&&HOST.equals(url.getHost())
                &&url.getPort()==-1&&url.getUserInfo()==null&&url.getRef()==null;
        }catch(Exception invalid){return false;}
    }
    private static Offer readOffer(Context ctx,boolean privateTest,String auth)throws Exception{
        String feed=privateTest?OWNER_FEED:FEED;
        if(!trusted(feed)||(privateTest&&(auth==null||!auth.startsWith("Basic "))))
            throw new SecurityException("wrong feed");
        HttpsURLConnection http=(HttpsURLConnection)new URL(feed).openConnection();
        http.setInstanceFollowRedirects(false);
        http.setConnectTimeout(8000);http.setReadTimeout(12000);
        http.setRequestProperty("Accept-Encoding","identity");
        if(privateTest)http.setRequestProperty("Authorization",auth);
        try {
            if(http.getResponseCode()!=200)throw new IOException("HTTP feed error");
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            try(InputStream input=http.getInputStream()){
                byte[] block=new byte[4096];int n;
                while((n=input.read(block))!=-1){
                    data.write(block,0,n);if(data.size()>16384)throw new IOException("oversize feed");
                }
            }
            JSONObject j=new JSONObject(data.toString("UTF-8"));
            if(j.getInt("schemaVersion")!=1||!j.getBoolean("enabled")
                    ||!(privateTest?"owner":"stable").equals(j.getString("channel"))
                    ||!PACKAGE.equals(j.getString("packageName"))
                    ||!SIGNER.equals(j.getString("signerSha256")))
                throw new SecurityException("untrusted feed");
            long code=j.getLong("versionCode");
            if(code<=installed(ctx))return null;
            long bytes=j.getLong("sizeBytes");
            String version=j.getString("versionName");
            String sha=j.getString("apkSha256").toLowerCase(Locale.ROOT);
            String url=j.getString("apkUrl");
            String notes=j.optString("notesRu","");
            if(code<=0||code>99999999||bytes<100000||bytes>MAX_BYTES
                    ||!sha.matches("[0-9a-f]{64}")
                    ||!version.matches("[0-9]+(\\.[0-9]+){0,3}")
                    ||notes.length()>300||notes.contains("<")||notes.contains(">")
                    ||j.getInt("minSdk")>Build.VERSION.SDK_INT
                    ||!url.equals("https://"+HOST+(privateTest?"/downloads/android/a1-owner/":"/releases/android/a1/")+code+"-"+sha+".apk"))
                throw new SecurityException("invalid release");
            return new Offer(code,bytes,version,url,sha,notes,privateTest,privateTest?auth:null);
        }finally{http.disconnect();}
    }
}
