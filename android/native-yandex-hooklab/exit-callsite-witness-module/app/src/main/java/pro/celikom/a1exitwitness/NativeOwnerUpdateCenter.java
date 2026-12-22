package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.ClipData;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import com.android.apksig.ApkVerifier;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import org.json.JSONObject;
import java.io.*;
import java.net.URL;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;

/** Isolated, opt-in, system-confirmed APK update. Never interacts with audio. */
final class NativeOwnerUpdateCenter {
    interface Events { void update(String state, String message, long code, int percent); }
    private static final String HOST="celikom.com";
    private static final String FEED="https://"+HOST+"/updates/android/a1-stable.json";
    private static final String PACKAGE="pro.celikom.yandex.nativeclonelab";
    private static final String SIGNER="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf";
    // Unique marker for the 100.4 owner candidate; monotonic versionCode is pinned by CI.
    private static final String BUILD_ID="A1502_PUBLIC_TRACK_ID_SEPARATION_UI_20261222";
    private static final long MAX_BYTES=200L*1024*1024;
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final Handler UI=new Handler(Looper.getMainLooper());
    private final Activity host;
    private final Context app;
    private final Events events;
    private volatile Offer offer;
    private volatile boolean busy, closed;
    private volatile long activeDownload=-1;

    private static final class Offer {
        final long code,size;
        final String version,url,sha,notes;
        Offer(long code,long size,String version,String url,String sha,String notes) {
            this.code=code;this.size=size;this.version=version;
            this.url=url;this.sha=sha;this.notes=notes;
        }
    }
    private static final class SignerFailure extends SecurityException {
        final String reason;
        SignerFailure(String reason) { super(reason);this.reason=reason; }
        SignerFailure(String reason,Throwable cause) {
            super(reason,cause);this.reason=reason;
        }
    }
    private static final class HttpStatusFailure extends IOException {
        final int status;
        HttpStatusFailure(int status) { super("HTTP "+status);this.status=status; }
    }

    NativeOwnerUpdateCenter(Activity host,Events events) {
        this.host=host;this.app=host.getApplicationContext();this.events=events;
        diagnostic("BUILD_MARKER","ACTIVE",BUILD_ID);
    }
    /**
     * Persist only fixed, privacy-safe OTA stages through the existing diagnostic session.
     * The same events remain visible in Logcat, but the owner export is now authoritative.
     */
    static void diagnostic(String stage,String outcome,String reason) {
        String s=diagnosticToken(stage),o=diagnosticToken(outcome),r=diagnosticToken(reason);
        try {
            // Reflect into the already-existing owner diagnostic sink so this updater
            // remains independently javac-compilable by the source-only CI gate.
            Class<?> witness=Class.forName("pro.celikom.a1exitwitness.ExitCallsiteWitness");
            java.lang.reflect.Method factory=null;
            for(java.lang.reflect.Method method:witness.getDeclaredMethods()){
                if("customerSongStatusTraceContext".equals(method.getName())
                        &&method.getParameterCount()==11){
                    factory=method;
                    break;
                }
            }
            if(factory!=null){
                factory.setAccessible(true);
                Object context=factory.invoke(null,0L,null,0L,0L,null,0L,0L,0L,null,false,
                    android.os.SystemClock.elapsedRealtime());
                if(context!=null){
                    java.lang.reflect.Method emitter=witness.getDeclaredMethod(
                        "emitCustomerSongStatusTrace",context.getClass(),
                        String.class,String.class,long.class,String.class);
                    emitter.setAccessible(true);
                    emitter.invoke(null,context,"OTA_"+s,o,0L,r);
                }
            }
        } catch(Throwable ignored) { }
        try {
            android.util.Log.i("CELIKOM_OTA",
                "build="+BUILD_ID+" stage="+s+" outcome="+o+" reason="+r);
        } catch(Throwable ignored) { }
    }
    private static String diagnosticToken(String value) {
        if(value==null)return "NONE";
        String token=value.toUpperCase(Locale.ROOT);
        return token.matches("[A-Z0-9_]{1,32}")?token:"OTHER";
    }
    private void report(String state,String message,long code,int percent) {
        diagnostic("NATIVE_REPORT",state,"UI_QUEUE");
        UI.post(()->{if(!closed)events.update(state,message,code,percent);});
    }
    void close() {
        diagnostic("CENTER","CLOSED","PANEL_DISMISSED");
        closed=true;
        offer=null;
        // A system download survives dismissal; it can be reused on next open.
    }
    private static android.content.SharedPreferences downloadPrefs(Context ctx) {
        return ctx.getSharedPreferences("celikom-a1-ota-download",Context.MODE_PRIVATE);
    }
    private static long savedDownloadId(Context ctx,Offer next) {
        android.content.SharedPreferences p=downloadPrefs(ctx);
        long id=p.getLong("id",-1);
        return id>=0&&next!=null&&p.getLong("code",-1)==next.code
            &&next.sha.equals(p.getString("sha",""))?id:-1;
    }
    private static void rememberDownload(Context ctx,Offer next,long id)throws IOException {
        if(!downloadPrefs(ctx).edit().putLong("id",id).putLong("code",next.code)
                .putString("sha",next.sha).commit())throw new IOException("download record not saved");
    }
    private static void removeDownload(Context ctx,long id) {
        if(id<0)return;
        android.content.SharedPreferences p=downloadPrefs(ctx);
        if(p.getLong("id",-1)==id)p.edit().clear().commit();
        DownloadManager manager=(DownloadManager)ctx.getSystemService(Context.DOWNLOAD_SERVICE);
        if(manager!=null)manager.remove(id);
    }
    private static void removeObsoleteDownload(Context ctx,Offer next) {
        android.content.SharedPreferences p=downloadPrefs(ctx);
        long id=p.getLong("id",-1);
        if(id>=0&&savedDownloadId(ctx,next)!=id)removeDownload(ctx,id);
    }
    private static int downloadStatus(DownloadManager dm,long id) {
        if(dm==null||id<0)return DownloadManager.STATUS_FAILED;
        try(Cursor cursor=dm.query(new DownloadManager.Query().setFilterById(id))) {
            if(cursor==null||!cursor.moveToFirst())return DownloadManager.STATUS_FAILED;
            return cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
        }catch(Exception ignored){return DownloadManager.STATUS_FAILED;}
    }
    private static boolean downloaded(Context ctx,Offer next) {
        long id=savedDownloadId(ctx,next);
        DownloadManager dm=(DownloadManager)ctx.getSystemService(Context.DOWNLOAD_SERVICE);
        if(downloadStatus(dm,id)!=DownloadManager.STATUS_SUCCESSFUL)return false;
        Uri uri=dm.getUriForDownloadedFile(id);
        return uri!=null&&"content".equals(uri.getScheme());
    }
    // Safe stage/reason labels only: never expose certificate bytes, URLs or response bodies.
    private static String failureReason(String phase,Exception failure) {
        if("signature".equals(phase)) {
            if(failure instanceof SignerFailure)return ((SignerFailure)failure).reason;
            if(failure instanceof PackageManager.NameNotFoundException)return "PACKAGE_NOT_FOUND";
            if(failure instanceof SecurityException)return "PACKAGE_LOOKUP_DENIED";
            return "PACKAGE_LOOKUP_ERROR";
        }
        if(failure instanceof HttpStatusFailure)return "HTTP_"+((HttpStatusFailure)failure).status;
        if(failure instanceof javax.net.ssl.SSLException)return "TLS";
        if(failure instanceof java.net.UnknownHostException)return "DNS";
        if(failure instanceof java.net.SocketTimeoutException)return "TIMEOUT";
        if(failure instanceof org.json.JSONException)return "JSON";
        if(failure instanceof SecurityException)return "MANIFEST";
        if(failure instanceof IOException)return "IO";
        return "OTHER";
    }
    // Do not collapse local signer, transport and manifest failures into one message.
    static String checkFailureMessage(String phase,Exception failure) {
        if("signature".equals(phase)) {
            String reason=failureReason(phase,failure);
            if("PACKAGE_NAME".equals(reason))
                return "Внутренняя ошибка CELIKOM: package приложения не совпадает (U01-PKG).";
            if("PACKAGE_NOT_FOUND".equals(reason))
                return "Android не нашёл установленный пакет CELIKOM (U01-NOT-FOUND).";
            if("PACKAGE_LOOKUP_DENIED".equals(reason))
                return "Android запретил системную проверку подписи CELIKOM (U01-LOOKUP).";
            if("SYSTEM_SIGNER_API_UNAVAILABLE".equals(reason))
                return "Android не поддерживает системную проверку сертификата CELIKOM (U01-SYSTEM-SIGNER).";
            if("SYSTEM_SIGNER_QUERY_FAILED".equals(reason))
                return "Не удалось получить подтверждение сертификата CELIKOM от Android (U01-SYSTEM-SIGNER).";
            if("SIGNER_PIN_INVALID".equals(reason))
                return "Внутренняя ошибка закреплённого сертификата CELIKOM (U01-SIGNER-PIN).";
            if("PACKAGE_INFO_MISSING".equals(reason))
                return "Android не вернул сведения об установленном CELIKOM (U01-INFO).";
            if("SYSTEM_PACKAGE_SERVICE_MISSING".equals(reason))
                return "Android не предоставил системный сервис пакетов для проверки CELIKOM (U01-SYSTEM).";
            if("SYSTEM_PACKAGE_LOOKUP_FAILED".equals(reason))
                return "Не удалось получить системные сведения об установленном CELIKOM (U01-SYSTEM-LOOKUP).";
            if("INSTALLED_APK_PATH_MISSING".equals(reason))
                return "Android не предоставил файл установленного CELIKOM для проверки (U01-APK-PATH).";
            if("INSTALLED_APK_PATH_SHADOWED".equals(reason))
                return "Не удалось получить внешний APK CELIKOM для проверки подписи (U01-APK-SOURCE).";
            if("APK_FILE_INVALID".equals(reason))
                return "Не удалось прочитать APK CELIKOM для проверки подписи (U01-APK-FILE).";
            if("APK_SIGNATURE_INVALID".equals(reason))
                return "Криптографическая проверка подписи APK CELIKOM не пройдена (U01-APK-SIGNATURE).";
            if("SIGNER_COUNT".equals(reason))
                return "У CELIKOM неожиданное число сертификатов подписи (U01-SIGNER-COUNT).";
            if("DIGEST_ERROR".equals(reason))
                return "Не удалось вычислить отпечаток сертификата CELIKOM (U01-DIGEST).";
            if("CERT_MISMATCH".equals(reason))
                return "Сертификат установленного CELIKOM не совпадает с ожидаемым (U01-CERT).";
            return "Не удалось проверить подпись установленного CELIKOM (U01-OTHER).";
        }
        if(failure instanceof javax.net.ssl.SSLException)
            return "Ошибка защищённого соединения с сервером обновлений (U11).";
        if(failure instanceof java.net.UnknownHostException)
            return "Не удаётся найти сервер обновлений (U12).";
        if(failure instanceof java.net.SocketTimeoutException)
            return "Сервер обновлений не ответил вовремя (U13).";
        if(failure instanceof HttpStatusFailure) {
            int status=((HttpStatusFailure)failure).status;
            return "Сервер обновлений ответил HTTP "+status+" (U15-H"+status+").";
        }
        if(failure instanceof org.json.JSONException)
            return "Ответ сервера не является корректным JSON (U14-JSON).";
        if(failure instanceof SecurityException)
            return "Manifest не прошёл проверку безопасности (U14-MANIFEST).";
        if(failure instanceof IOException)
            return "Ошибка чтения manifest с сервера (U15-IO).";
        return "Не удалось получить обновление с сервера (U15-OTHER).";
    }
    void check() {
        if(closed)return;
        diagnostic("CHECK","START","USER_ACTION");
        if(busy){
            diagnostic("CHECK","SKIPPED","ALREADY_BUSY");
            report("checking","Проверка обновлений уже выполняется…",0,0);
            return;
        }
        busy=true;
        report("checking","Проверяем обновления…",0,0);
        IO.execute(()->{
            String phase="signature";
            try {
                diagnostic("CHECK_PHASE","START","SIGNATURE");
                android.util.Log.i("CELIKOM_OTA","check phase=signature started");
                ensureSigner(app);
                diagnostic("CHECK_PHASE","PASS","SIGNATURE");
                android.util.Log.i("CELIKOM_OTA","check phase=signature passed");
                phase="feed";
                diagnostic("CHECK_PHASE","START","FEED");
                android.util.Log.i("CELIKOM_OTA","check phase=feed started");
                Offer next=readOffer(app);
                if(closed)return;
                offer=next;
                diagnostic("CHECK_RESULT",next==null?"LATEST":"AVAILABLE","FEED_COMPLETED");
                android.util.Log.i("CELIKOM_OTA","check phase=feed completed outcome="+
                    (next==null?"latest":"available"));
                removeObsoleteDownload(app,next);
                if(next==null)report("latest","У вас установлена последняя версия CELIKOM.",0,0);
                else if(downloaded(app,next))
                    report("ready","Обновление "+displayVersion(next.code)+" уже скачано и готово к установке.",next.code,100);
                else report("available","Доступна новая версия "+displayVersion(next.code),next.code,0);
            }catch(Exception failure){
                offer=null;
                String reason=failureReason(phase,failure);
                diagnostic("CHECK_FAILURE",phase,reason);
                // Fixed stage/reason/type only: no URL, certificate digest, account or response body.
                android.util.Log.w("CELIKOM_OTA","check phase="+phase+
                    " reason="+reason+
                    " type="+failure.getClass().getSimpleName());
                report("error",checkFailureMessage(phase,failure),0,0);
            }finally{busy=false;}
        });
    }
    void download() {
        Offer target=offer;
        if(target==null||busy||closed)return;
        if(Build.VERSION.SDK_INT>=26&&!app.getPackageManager().canRequestPackageInstalls()) {
            report("permission","Разрешите установку обновлений из CELIKOM в настройках.",target.code,0);
            try {
                host.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:"+app.getPackageName())));
            }catch(RuntimeException failure){
                report("error","Не удалось открыть настройки установки.",target.code,0);
            }
            return;
        }
        busy=true;
        report("preparing","Готовим обновление…",target.code,0);
        IO.execute(()->{
            long id=-1;
            String phase="signature";
            try {
                ensureSigner(app);
                if(target.code<=installed(app))throw new SecurityException("not newer");
                if(!trusted(target.url))throw new SecurityException("untrusted URL");
                phase="download";
                DownloadManager dm=(DownloadManager)app.getSystemService(Context.DOWNLOAD_SERVICE);
                if(dm==null)throw new IOException("download manager unavailable");
                id=savedDownloadId(app,target);
                if(id>=0&&downloadStatus(dm,id)==DownloadManager.STATUS_FAILED){
                    removeDownload(app,id);
                    id=-1;
                }
                if(id<0) {
                    File dir=app.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if(dir==null||!dir.isDirectory()||dir.getUsableSpace()<target.size*2)
                        throw new IOException("insufficient space");
                    DownloadManager.Request request=new DownloadManager.Request(Uri.parse(target.url));
                    request.setMimeType("application/vnd.android.package-archive");
                    request.setAllowedOverRoaming(false);
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
                    request.setDestinationInExternalFilesDir(app,Environment.DIRECTORY_DOWNLOADS,
                        "CELIKOM-"+target.code+"-"+target.sha+".apk");
                    id=dm.enqueue(request);
                    try {
                        rememberDownload(app,target,id);
                    }catch(IOException failure){
                        dm.remove(id);
                        throw failure;
                    }
                }
                activeDownload=id;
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
                        if(previous!=percent){
                            report("downloading","Скачиваем обновление…",target.code,percent);
                            previous=percent;
                        }
                    }
                    Thread.sleep(800);
                }
                if(closed)return; // Keep OS-managed download for the next panel.
                if(!finished)throw new IOException("timeout");
                Uri uri=dm.getUriForDownloadedFile(id);
                if(uri==null||!"content".equals(uri.getScheme()))throw new SecurityException("unsafe URI");
                phase="verify";
                report("verifying","Проверяем обновление…",target.code,100);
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
                phase="install";
                report("installing","Обновление готово. Подтвердите установку в\u00A0окне\u00A0Android.",target.code,100);
                Intent intent=new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri,"application/vnd.android.package-archive");
                intent.setClipData(ClipData.newRawUri("CELIKOM",uri));
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
                app.startActivity(intent);
                // Installed download is retained for retries until the next version check.
            }catch(Exception failure){
                android.util.Log.w("CELIKOM_OTA","download phase="+phase+
                    " reason="+failureReason(phase,failure)+
                    " type="+failure.getClass().getSimpleName());
                if("download".equals(phase)||"verify".equals(phase))
                    removeDownload(app,id);
                if("install".equals(phase))
                    report("ready","Не удалось открыть установку. Нажмите «Установить обновление», чтобы повторить.",target.code,100);
                else report("error","Не удалось загрузить или проверить обновление. Текущая версия не затронута.",target.code,0);
            }finally{
                activeDownload=-1;
                busy=false;
            }
        });
    }
    private static long installed(Context ctx)throws Exception {
        PackageInfo info=ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0);
        return Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
    }
    /** Stable human-facing 100.x labels; Android versionCode remains monotonic. */
    static String displayVersion(long code) {
        long minor=Math.max(0L,code-24025628L);
        return "100."+minor;
    }
    private static String hex(byte[] digest){
        StringBuilder out=new StringBuilder(digest.length*2);
        for(byte b:digest)out.append(String.format(Locale.ROOT,"%02x",b&255));
        return out.toString();
    }
    private static String hash(byte[] bytes)throws Exception{
        return hex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    /**
     * LSPatch v1.2 level 2 enables a native openat hook that redirects reads
     * from the patched APK path to the cached publisher-origin APK. Therefore
     * ApkVerifier on sourceDir can verify the nested publisher APK, not the
     * installed CELIKOM wrapper.
     *
     * Ask Android PackageManager's system service to verify the pinned owner
     * certificate instead. This boolean API avoids PackageInfo signer fields
     * rewritten by LSPatch and avoids opening the redirected APK path. The
     * owner signer is permanent; signer rotation is not authorized.
     *
     * ApkVerifier remains mandatory for every downloaded update archive in
     * verifyArchive(), where it checks the actual staged APK bytes.
     */
    private static byte[] signerDigestBytes()throws SignerFailure{
        if(SIGNER==null||!SIGNER.matches("[0-9a-f]{64}"))
            throw new SignerFailure("SIGNER_PIN_INVALID");
        byte[] digest=new byte[32];
        for(int i=0;i<digest.length;i++){
            int high=Character.digit(SIGNER.charAt(i*2),16);
            int low=Character.digit(SIGNER.charAt(i*2+1),16);
            if(high<0||low<0)throw new SignerFailure("SIGNER_PIN_INVALID");
            digest[i]=(byte)((high<<4)|low);
        }
        return digest;
    }
    private static void ensureSigner(Context ctx)throws Exception{
        diagnostic("SIGNER_CHECK","START","SYSTEM_PACKAGE_MANAGER");
        if(!PACKAGE.equals(ctx.getPackageName()))throw new SignerFailure("PACKAGE_NAME");
        if(Build.VERSION.SDK_INT<28){
            diagnostic("SYSTEM_SIGNER_CHECK","FAIL","API_UNAVAILABLE");
            throw new SignerFailure("SYSTEM_SIGNER_API_UNAVAILABLE");
        }
        final boolean matches;
        try{
            diagnostic("SYSTEM_SIGNER_CHECK","START","CERT_INPUT_SHA256");
            matches=ctx.getPackageManager().hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256);
        }catch(SecurityException failure){
            diagnostic("SYSTEM_SIGNER_CHECK","FAIL","ACCESS_DENIED");
            throw new SignerFailure("PACKAGE_LOOKUP_DENIED",failure);
        }catch(RuntimeException failure){
            diagnostic("SYSTEM_SIGNER_CHECK","FAIL","QUERY_ERROR");
            throw new SignerFailure("SYSTEM_SIGNER_QUERY_FAILED",failure);
        }
        if(!matches){
            diagnostic("SYSTEM_SIGNER_CHECK","FAIL","CERT_MISMATCH");
            diagnostic("SIGNER_CHECK","FAIL","CERT_MISMATCH");
            throw new SignerFailure("CERT_MISMATCH");
        }
        diagnostic("SYSTEM_SIGNER_CHECK","PASS","PIN_MATCH");
        diagnostic("SIGNER_CHECK","PASS","PIN_MATCH");
    }
    private static File checkedApkFile(File file)throws Exception{
        if(file==null||!file.isFile()||!file.canRead()
                ||file.length()<=0L||file.length()>MAX_BYTES)
            throw new SignerFailure("APK_FILE_INVALID");
        return file;
    }
    /** Verify downloaded APK bytes directly; never trust archive PackageInfo signer fields. */
    private static String verifyApkSigner(File file)throws Exception{
        diagnostic("APKSIG","START","APK_BYTES");
        File apk=checkedApkFile(file);
        final ApkVerifier.Result result;
        try{
            result=new ApkVerifier.Builder(apk).build().verify();
        }catch(Exception failure){
            throw new SignerFailure("APK_SIGNATURE_INVALID",failure);
        }
        if(result==null||!result.isVerified()){
            diagnostic("APKSIG","FAIL","SIGNATURE_INVALID");
            throw new SignerFailure("APK_SIGNATURE_INVALID");
        }
        final List<X509Certificate> signers=result.getSignerCertificates();
        if(signers==null||signers.size()!=1){
            diagnostic("APKSIG","FAIL","SIGNER_COUNT");
            throw new SignerFailure("SIGNER_COUNT");
        }
        diagnostic("APKSIG","PASS","ONE_SIGNER");
        try{
            return hash(signers.get(0).getEncoded());
        }catch(Exception failure){
            throw new SignerFailure("DIGEST_ERROR",failure);
        }
    }
    private static void verifyArchive(Context ctx,File file,Offer next)throws Exception{
        // Metadata only: PackageManager may rewrite signature fields under LSPatch.
        PackageInfo info=ctx.getPackageManager().getPackageArchiveInfo(
            file.getAbsolutePath(),0);
        if(info==null||!PACKAGE.equals(info.packageName)
                ||(Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode)!=next.code)
            throw new SecurityException("wrong APK identity");
        String actual=verifyApkSigner(file);
        if(!SIGNER.equals(actual))
            throw new SignerFailure("CERT_MISMATCH");
    }
    private static boolean trusted(String string){
        try {
            URL url=new URL(string);
            return "https".equals(url.getProtocol())&&HOST.equals(url.getHost())
                &&url.getPort()==-1&&url.getUserInfo()==null&&url.getRef()==null;
        }catch(Exception invalid){return false;}
    }
    private static Offer readOffer(Context ctx)throws Exception{
        String feed=FEED;
        if(!trusted(feed))throw new SecurityException("wrong feed");
        HttpsURLConnection http=(HttpsURLConnection)new URL(feed).openConnection();
        http.setInstanceFollowRedirects(false);
        http.setConnectTimeout(8000);http.setReadTimeout(12000);
        http.setRequestProperty("Accept-Encoding","identity");
        try {
            int httpStatus=http.getResponseCode();
            diagnostic("FEED_HTTP","STATUS","HTTP_"+httpStatus);
            android.util.Log.i("CELIKOM_OTA","feed HTTP status="+httpStatus);
            if(httpStatus!=200)throw new HttpStatusFailure(httpStatus);
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            try(InputStream input=http.getInputStream()){
                byte[] block=new byte[4096];int n;
                while((n=input.read(block))!=-1){
                    data.write(block,0,n);if(data.size()>16384)throw new IOException("oversize feed");
                }
            }
            JSONObject j=new JSONObject(data.toString("UTF-8"));
            if(j.getInt("schemaVersion")!=1||!j.getBoolean("enabled")
                    ||!"stable".equals(j.getString("channel"))
                    ||!PACKAGE.equals(j.getString("packageName"))
                    ||!SIGNER.equals(j.getString("signerSha256")))
                throw new SecurityException("untrusted feed");
            long code=j.getLong("versionCode");
            if(code<=installed(ctx)){
                diagnostic("FEED_RESULT","LATEST","NOT_NEWER");
                return null;
            }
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
                    ||!url.equals("https://"+HOST+"/releases/android/a1/"+code+"-"+sha+".apk"))
                throw new SecurityException("invalid release");
            diagnostic("FEED_RESULT","AVAILABLE","VALID_MANIFEST");
            return new Offer(code,bytes,version,url,sha,notes);
        }finally{http.disconnect();}
    }
}
