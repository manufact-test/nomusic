package pro.celikom.a1exitwitness;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.OpenableColumns;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.net.ssl.HttpsURLConnection;

/**
 * Customer MP3 submission to the existing, moderated CELIKOM upload endpoint.
 * Only caller-provided SAF content URIs are opened. Audio is bounded and
 * spooled on a network worker; never loaded into RAM or used for playback.
 * No signing, local music player or publisher TrackId guessing.
 */
final class NativeCustomerUpload {
    static final long HARD_LIMIT = 30L * 1024L * 1024L; // Desktop upload limit: 30 MiB.
    static final String ORIGIN = "https://api.celikom.com";
    private NativeCustomerUpload() {}

    interface Progress {
        void changed(String stage,int percent);
    }
    static final class Inspection {
        final boolean accepted;
        final String message;
        Inspection(boolean accepted,String message) {
            this.accepted=accepted;this.message=message;
        }
    }

    /**
     * A file is selected before the rights declaration. Verify real media
     * type, bounded size and duration on a worker; never POST here. The
     * visible green success means preflight only, NOT moderator approval.
     */
    static Inspection inspect(Context context,Uri selected,long originalDurationMs,
            BooleanSupplier stillCurrent,Progress progress) throws IOException {
        AudioType type=permittedSize(context,selected,HARD_LIMIT);
        if(stillCurrent==null || !stillCurrent.getAsBoolean())
            throw new IOException("cancelled");
        long count=0;
        long declaredLength=-1;
        try(Cursor cursor=context.getContentResolver().query(selected,
                new String[]{OpenableColumns.SIZE},null,null,null)) {
            if(cursor!=null && cursor.moveToFirst()) {
                int col=cursor.getColumnIndex(OpenableColumns.SIZE);
                if(col>=0 && !cursor.isNull(col))declaredLength=cursor.getLong(col);
            }
        } catch(SecurityException failure) {
            throw new IOException("file_permission_denied");
        }
        if(declaredLength>HARD_LIMIT)throw new IOException("upload_too_large");
        if(progress!=null)progress.changed("checking",0);
        int lastStep=-1;
        try(InputStream input=context.getContentResolver().openInputStream(selected)) {
            if(input==null)throw new IOException("file_unavailable");
            byte[] buf=new byte[32768];
            for(int n;(n=input.read(buf))!=-1;) {
                if(n<=0)continue;
                if(!stillCurrent.getAsBoolean())throw new IOException("cancelled");
                count+=n;
                if(count>HARD_LIMIT)throw new IOException("upload_too_large");
                if(declaredLength>0) {
                    int percent=(int)Math.min(100,count*100/declaredLength);
                    int step=percent/5;
                    if(step>lastStep) {
                        lastStep=step;
                        if(progress!=null)progress.changed("checking",percent);
                    }
                }
            }
        } catch(SecurityException failure) {
            throw new IOException("file_permission_denied");
        }
        if(count<1024)throw new IOException("invalid_audio");
        if(!stillCurrent.getAsBoolean())throw new IOException("cancelled");

        MediaExtractor extractor=new MediaExtractor();
        long audioMs=-1L;
        try {
            extractor.setDataSource(context,selected,null);
            int audioTracks=0;
            for(int i=0;i<extractor.getTrackCount();i++) {
                MediaFormat format=extractor.getTrackFormat(i);
                String mime=format.getString(MediaFormat.KEY_MIME);
                if(mime!=null && mime.startsWith("video/"))
                    throw new IOException("invalid_audio");
                if(mime==null || !mime.startsWith("audio/"))continue;
                if(++audioTracks!=1
                        || ("mp3".equals(type.extension) && !mime.equals("audio/mpeg"))
                        || ("m4a".equals(type.extension) && !mime.equals("audio/mp4a-latm")))
                    throw new IOException("invalid_audio");
                if(format.containsKey(MediaFormat.KEY_DURATION))
                    audioMs=format.getLong(MediaFormat.KEY_DURATION)/1000L;
            }
            if(audioTracks!=1)throw new IOException("invalid_audio");
        } catch(RuntimeException failure) {
            throw new IOException("invalid_audio",failure);
        } finally {
            extractor.release();
        }
        if(audioMs<1000) {
            MediaMetadataRetriever retriever=new MediaMetadataRetriever();
            try {
                retriever.setDataSource(context,selected);
                String raw=retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                if(raw!=null)audioMs=Long.parseLong(raw);
            } catch(RuntimeException failure) {
                throw new IOException("invalid_audio",failure);
            } finally {
                retriever.release();
            }
        }
        if(!stillCurrent.getAsBoolean())throw new IOException("cancelled");
        NativeUploadDurationPolicy.Verdict verdict=
            NativeUploadDurationPolicy.evaluate(originalDurationMs,audioMs);
        if(progress!=null)progress.changed("checking",100);
        return new Inspection(verdict.accepted,verdict.message);
    }

    static final class Metadata {
        final String trackId, artist, title, album, durationMs, requestId;
        Metadata(String rawTrack,String rawArtist,String rawTitle,String rawAlbum,
                String originalDuration,boolean ownsRights) {
            trackId=NativeYandexTrackLink.trackId(rawTrack);
            artist=label(rawArtist);
            title=label(rawTitle);
            album=label(rawAlbum);
            long duration=durationMs(originalDuration);
            if(!ownsRights || trackId==null || duration<1000 || duration>86400000)
                throw new IllegalArgumentException("invalid_upload_metadata");
            durationMs=Long.toString(duration);
            requestId=UUID.randomUUID().toString();
        }
    }

    private static String label(String value) {
        if(value==null)throw new IllegalArgumentException("invalid_upload_metadata");
        String trimmed=value.trim();
        if(trimmed.getBytes(StandardCharsets.UTF_8).length>240
                || trimmed.matches("(?s).*[\\p{Cntrl}].*"))
            throw new IllegalArgumentException("invalid_upload_metadata");
        return trimmed;
    }

    /** Exact whole-second Yandex duration. Display accepts MM:SS or HH:MM:SS. */
    static long durationMs(String raw) {
        if(raw==null || !raw.matches("[0-9]{1,3}:[0-5][0-9](:[0-5][0-9])?"))
            return -1;
        String[] parts=raw.split(":");
        try {
            long seconds=parts.length==2
                ?Long.parseLong(parts[0])*60+Long.parseLong(parts[1])
                :Long.parseLong(parts[0])*3600+Long.parseLong(parts[1])*60
                    +Long.parseLong(parts[2]);
            return seconds>=1 && seconds<=86400?seconds*1000L:-1;
        }catch(NumberFormatException ignored) {return -1;}
    }

    private static String field(String boundary,String key,String value) {
        return "--"+boundary+"\r\nContent-Disposition: form-data; name=\""+
            key+"\"\r\n\r\n"+value+"\r\n";
    }

    private static final class AudioType {
        final String extension, mime;
        AudioType(String extension,String mime) {this.extension=extension;this.mime=mime;}
    }

    private static AudioType permittedSize(Context context,Uri selected,long maxBytes)
            throws IOException {
        String declaredName=null;
        if(selected==null || !"content".equals(selected.getScheme()))
            throw new IOException("invalid_file");
        long claimed=-1;
        try(Cursor cursor=context.getContentResolver().query(selected,
                new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE},
                null,null,null)) {
            if(cursor!=null && cursor.moveToFirst()) {
                int nameColumn=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if(nameColumn>=0) {
                    String name=cursor.getString(nameColumn);
                    declaredName=name;
                }
                int sizeColumn=cursor.getColumnIndex(OpenableColumns.SIZE);
                if(sizeColumn>=0 && !cursor.isNull(sizeColumn))
                    claimed=cursor.getLong(sizeColumn);
            }
        } catch(SecurityException failure) {
            throw new IOException("file_permission_denied");
        }
        if(claimed>maxBytes)throw new IOException("upload_too_large");
        String name=declaredName==null?"":declaredName.toLowerCase(java.util.Locale.ROOT);
        if(name.endsWith(".mp3"))return new AudioType("mp3","audio/mpeg");
        if(name.endsWith(".m4a"))return new AudioType("m4a","audio/mp4");
        // Some Android providers hide the document name. Type may still
        // identify an audio file. Server validates every audio byte.
        String type=context.getContentResolver().getType(selected);
        if(type!=null) {
            type=type.toLowerCase(java.util.Locale.ROOT);
            if(type.equals("audio/mpeg") || type.equals("audio/mp3"))
                return new AudioType("mp3","audio/mpeg");
            if(type.equals("audio/mp4") || type.equals("audio/x-m4a"))
                return new AudioType("m4a","audio/mp4");
        }
        throw new IOException("audio_format_required");
    }

    /** Explicit file picker returns a transient URI; private spool always removed. */
    static JSONObject send(Context context,Uri selected,Metadata metadata,
            String accessToken,long configuredLimit,BooleanSupplier stillCurrent) throws Exception {
        return send(context,selected,metadata,accessToken,configuredLimit,stillCurrent,null);
    }

    static JSONObject send(Context context,Uri selected,Metadata metadata,
            String accessToken,long configuredLimit,BooleanSupplier stillCurrent,
            Progress progress) throws Exception {
        if(context==null || metadata==null || accessToken==null
                || !accessToken.matches("[a-f0-9]{64}"))
            throw new IOException("invalid_session");
        long maxBytes=Math.min(HARD_LIMIT,configuredLimit);
        if(maxBytes<1024)throw new IOException("uploads_disabled");
        if(stillCurrent==null || !stillCurrent.getAsBoolean())
            throw new IOException("cancelled");
        AudioType type=permittedSize(context,selected,maxBytes);
        // Best effort: clear only our own stranded private upload spools.
        File[] old=context.getCacheDir().listFiles();
        if(old!=null)for(File file:old) {
            if(file.getName().startsWith("celikom-saf-audio-")
                    && file.getName().endsWith(".tmp")
                    && file.lastModified()<System.currentTimeMillis()-86400000L)
                file.delete();
        }
        File temp=File.createTempFile("celikom-saf-audio-", ".tmp",
            context.getCacheDir());
        try {
            long bytes=0;
            try(InputStream source=context.getContentResolver().openInputStream(selected);
                OutputStream target=new FileOutputStream(temp)) {
                if(source==null)throw new IOException("file_unavailable");
                byte[] chunk=new byte[32768];
                for(int count;(count=source.read(chunk))!=-1;) {
                    if(count==0)continue;
                    if(!stillCurrent.getAsBoolean())throw new IOException("cancelled");
                    bytes+=count;
                    if(bytes>maxBytes)throw new IOException("upload_too_large");
                    target.write(chunk,0,count);
                }
            }catch(SecurityException failure) {
                throw new IOException("file_permission_denied");
            }
            if(bytes<1024)throw new IOException("invalid_mp3");
            if(temp.length()!=bytes)throw new IOException("file_unavailable");
            if(!stillCurrent.getAsBoolean())throw new IOException("cancelled");
            if(progress!=null)progress.changed("transfer",0);
            return post(temp,bytes,metadata,accessToken,type,progress);
        }finally {
            if(temp.exists() && !temp.delete())temp.deleteOnExit();
        }
    }

    private static JSONObject post(File temp,long size,Metadata meta,
            String token,AudioType type,Progress progress) throws Exception {
        String boundary="celikom-"+UUID.randomUUID();
        StringBuilder fields=new StringBuilder();
        fields.append(field(boundary,"service","yandex"));
        fields.append(field(boundary,"track_id",meta.trackId));
        fields.append(field(boundary,"duration_ms",meta.durationMs));
        fields.append(field(boundary,"artist",meta.artist));
        fields.append(field(boundary,"title",meta.title));
        fields.append(field(boundary,"album",meta.album));
        fields.append(field(boundary,"declaration","1"));
        fields.append(field(boundary,"request_id",meta.requestId));
        String intro=fields.toString()+"--"+boundary
            +"\r\nContent-Disposition: form-data; name=\"file\";"
            +" filename=\"celikom-upload."+type.extension+"\"\r\n"
            +"Content-Type: "+type.mime+"\r\n\r\n";
        String tail="\r\n--"+boundary+"--\r\n";
        byte[] prefix=intro.getBytes(StandardCharsets.UTF_8);
        byte[] suffix=tail.getBytes(StandardCharsets.UTF_8);
        if(prefix.length>4096)throw new IOException("invalid_upload_metadata");
        long total=prefix.length+size+suffix.length;
        HttpsURLConnection c=(HttpsURLConnection)new URL(
            ORIGIN+"/api/v1/uploads").openConnection();
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(30000);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("Authorization","Bearer "+token);
            c.setRequestProperty("Cache-Control","no-store");
            c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
            c.setRequestProperty("X-Celikom-Upload-Attempt",meta.requestId);
            c.setFixedLengthStreamingMode(total);
            try(OutputStream out=c.getOutputStream();
                InputStream audio=new FileInputStream(temp)) {
                out.write(prefix);
                byte[] chunk=new byte[32768];
                long transmitted=0L;
                int lastStep=-1;
                for(int count;(count=audio.read(chunk))!=-1;) {
                    if(count>0) {
                        out.write(chunk,0,count);
                        transmitted+=count;
                        int percent=(int)Math.min(100,transmitted*100/size);
                        int step=percent/5;
                        if(progress!=null && step>lastStep) {
                            lastStep=step;
                            progress.changed("transfer",percent);
                        }
                    }
                }
                out.write(suffix);
                if(progress!=null)progress.changed("server_wait",100);
            }
            int status=c.getResponseCode();
            if(status!=202)throw new IOException(httpError(status));
            String responseType=c.getContentType();
            if(responseType==null || !responseType.toLowerCase(java.util.Locale.ROOT)
                    .startsWith("application/json"))throw new IOException("invalid_server_response");
            try(InputStream in=c.getInputStream()) {
                ByteArrayOutputStream buffer=new ByteArrayOutputStream();
                byte[] part=new byte[2048];
                for(int n;(n=in.read(part))!=-1;) {
                    if(buffer.size()+n>4096)throw new IOException("invalid_server_response");
                    buffer.write(part,0,n);
                }
                JSONObject result=new JSONObject(new String(
                    buffer.toByteArray(),StandardCharsets.UTF_8));
                if(!"pending".equals(result.optString("status")))
                    throw new IOException("invalid_server_response");
                return result;
            }
        }finally {c.disconnect();}
    }

    private static String httpError(int status) {
        if(status==401)return "login_required";
        if(status==403)return "access_denied";
        if(status==404 || status==503)return "uploads_disabled";
        if(status==413)return "upload_too_large";
        if(status==415)return "invalid_audio";
        if(status==409)return "track_conflict";
        if(status==429)return "rate_limited";
        return "upload_failed";
    }
}
