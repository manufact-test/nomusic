package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.Instrumentation;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Test-only: generated audio, own AudioTrack, no service, grant or hooks. */
public final class OwnPcmInstrumentation extends Instrumentation {
    private static final String TAG = "CELIKOM_OWN_PCM";
    private static void require(boolean value,String reason) {
        if(!value)throw new AssertionError(reason);
    }
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }
    @Override public void onStart() {
        Bundle result=new Bundle();
        try {
            runTest();
            result.putString("stream","OWN_PCM_ANDROID_PASS");
            Log.i(TAG,"OWN_PCM_ANDROID_PASS");
            finish(Activity.RESULT_OK,result);
        } catch(Throwable failure) {
            Log.e(TAG,"OWN_PCM_ANDROID_FAIL",failure);
            result.putString("stream","OWN_PCM_ANDROID_FAIL: "+failure);
            finish(Activity.RESULT_CANCELED,result);
        }
    }
    private static Object field(Object o,String name)throws Exception {
        Field f=o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }
    private byte[] fixture() throws Exception {
        try(InputStream in=getContext().getAssets().open("owned-tone.mp3");
            ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] buf=new byte[8192];
            int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
            return out.toByteArray();
        }
    }
    private static double magnitude(byte[] pcm,int rate,int channels,int hz,int start,int count) {
        ByteBuffer b=ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);
        double re=0,im=0;
        for(int i=0;i<count;i++) {
            double sample=b.getShort((start+i)*channels*2);
            double angle=2*Math.PI*hz*i/rate;
            re+=sample*Math.cos(angle);im+=sample*Math.sin(angle);
        }
        return Math.hypot(re,im)*2/count;
    }
    private void runTest() throws Exception {
        // Invoke only the pure decode routine in the test process. No grant,
        // download, lifecycle, clone or service is involved.
        Method decode=NativePcmAlternateDecoder.class.getDeclaredMethod("decode",byte[].class);
        decode.setAccessible(true);
        Object decoded=decode.invoke(null,(Object)fixture());
        byte[] pcm=(byte[])field(decoded,"pcm");
        int rate=(Integer)field(decoded,"rate"),ch=(Integer)field(decoded,"channels");
        require(rate==44100 && ch==2,"DECODE_FORMAT");
        require(pcm.length>=rate*ch*2*3,"DECODE_DURATION");
        double desired=magnitude(pcm,rate,ch,1000,rate/2,rate);
        double wrong=magnitude(pcm,rate,ch,440,rate/2,rate);
        require(desired>1500 && desired>30*Math.max(1,wrong),"DECODE_SIGNAL");
        Log.i(TAG,"DECODE_PCM rate="+rate+" channels="+ch+" frames="+pcm.length/(ch*2)
            +" magnitude1000="+desired+" magnitude440="+wrong);

        int frameBytes=ch*2,frames=rate*2;
        byte[] original=new byte[frames*frameBytes];
        ByteBuffer source=ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<frames;i++) {
            short s=(short)Math.round(3500*Math.sin(2*Math.PI*440*i/rate));
            for(int c=0;c<ch;c++)source.putShort(s);
        }
        byte[] proposed=new byte[original.length];
        ByteBuffer caller=ByteBuffer.allocateDirect(original.length);
        caller.put(original).flip();
        NativePcmAlternateMixer mixer=new NativePcmAlternateMixer();
        mixer.reset(1);
        require(mixer.load(1,pcm,rate,ch),"MIX_LOAD");
        int min=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT);
        require(min>0,"AUDIO_MIN_BUFFER");
        AudioTrack track=new AudioTrack.Builder()
            .setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(Math.max(min,8192)).build();
        try {
            require(track.getState()==AudioTrack.STATE_INITIALIZED,"AUDIO_INIT");
            track.play();
            int offset=0,zeros=0;
            while(offset<original.length) {
                int n=Math.min(4096,caller.remaining());
                int before=caller.position();
                require(mixer.prepare(caller,n,rate,ch,1),"MIX_PREPARE");
                ByteBuffer snapshot=caller.duplicate();
                byte[] chunk=new byte[n];
                snapshot.get(chunk);
                int accepted=-1;
                try {
                    accepted=track.write(caller,n,AudioTrack.WRITE_BLOCKING);
                } finally {
                    mixer.finish(accepted);
                }
                require(accepted>=0 && accepted<=n,"AUDIO_WRITE");
                require(caller.position()==before+accepted,"AUDIO_POSITION");
                ByteBuffer restored=caller.duplicate();
                restored.position(before);
                byte[] restoredBytes=new byte[n];restored.get(restoredBytes);
                require(Arrays.equals(Arrays.copyOfRange(restoredBytes,0,accepted),
                        Arrays.copyOfRange(chunk,0,accepted)),"ACCEPTED_PCM_PERSISTS");
                require(Arrays.equals(Arrays.copyOfRange(restoredBytes,accepted,n),
                        Arrays.copyOfRange(original,before+accepted,before+n)),
                    "UNACCEPTED_PCM_RESTORED");
                if(accepted==0) {
                    require(++zeros<20,"AUDIO_STALLED");
                    continue;
                }
                zeros=0;
                System.arraycopy(chunk,0,proposed,offset,accepted);
                offset+=accepted;
            }
            require(mixer.acceptedBytes()==original.length,"MIX_ACCEPTED");
            double mixed=magnitude(proposed,rate,ch,1000,rate/2,rate);
            double residual=magnitude(proposed,rate,ch,440,rate/2,rate);
            require(mixed>1500 && mixed>30*Math.max(1,residual),"MIX_SIGNAL");
            long deadline=SystemClock.elapsedRealtime()+5000;
            long head=0;
            while(SystemClock.elapsedRealtime()<deadline) {
                head=Integer.toUnsignedLong(track.getPlaybackHeadPosition());
                if(head>=frames-rate/10)break;
                SystemClock.sleep(20);
            }
            require(head>=frames-rate/10,"AUDIO_HEAD_NOT_ADVANCING");
            Log.i(TAG,"MIX_PCM magnitude1000="+mixed+" magnitude440="+residual
                +" accepted="+mixer.acceptedBytes()+" head="+head);
        } finally {
            try {track.stop();} finally {track.release();}
        }
    }
}
