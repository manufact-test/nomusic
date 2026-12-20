package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Sentinel-key plaintext pass-through used only for CELIKOM's signed MP3 URL.
 * The public Cipher instance is marked by the Xposed hook after init() receives
 * this exact key. All unrelated Cipher instances keep their original behavior.
 */
final class CelikoCipherPassthrough {
    private static final String MARKER_KEY="ce11c0a1f0e2d3c4b5a6978877665544";

    private CelikoCipherPassthrough() {}

    static String markerKey() { return MARKER_KEY; }

    static boolean isMarkerKey(byte[] encoded) {
        if(encoded==null)return false;
        if(Arrays.equals(encoded,MARKER_KEY.getBytes(StandardCharsets.UTF_8)))
            return true;
        if(encoded.length!=MARKER_KEY.length()/2)return false;
        byte[] decoded=new byte[MARKER_KEY.length()/2];
        try {
            for(int i=0;i<decoded.length;i++)
                decoded[i]=(byte)Integer.parseInt(
                    MARKER_KEY.substring(i*2,i*2+2),16);
        } catch(RuntimeException invalid) { return false; }
        return Arrays.equals(encoded,decoded);
    }

    /**
     * Return a pass-through result for the standard Cipher.update/doFinal
     * overloads. Null means the signature is not one of the supported shapes.
     */
    static Object tryPassThrough(String methodName,Class<?> returnType,
            Class<?>[] parameterTypes,Object[] arguments) {
        if("doFinal".equals(methodName) && arguments.length==0
                && returnType==byte[].class)return new byte[0];

        if(arguments.length>=2 && arguments[0] instanceof ByteBuffer
                && arguments[1] instanceof ByteBuffer
                && (returnType==int.class || returnType==Integer.class)) {
            ByteBuffer input=(ByteBuffer)arguments[0];
            ByteBuffer output=(ByteBuffer)arguments[1];
            int length=input.remaining();
            if(output.remaining()<length)return null;
            if(input==output) {
                input.position(input.limit());
                return Integer.valueOf(length);
            }
            output.put(input);
            return Integer.valueOf(length);
        }

        if(arguments.length==0 || !(arguments[0] instanceof byte[]))return null;
        byte[] input=(byte[])arguments[0];
        int offset=0;
        int length=input.length;
        if(arguments.length>1 && parameterTypes.length>1
                && parameterTypes[1]==int.class) {
            if(!(arguments[1] instanceof Integer))return null;
            offset=((Integer)arguments[1]).intValue();
        }
        if(arguments.length>2 && parameterTypes.length>2
                && parameterTypes[2]==int.class) {
            if(!(arguments[2] instanceof Integer))return null;
            length=((Integer)arguments[2]).intValue();
        }
        if(offset<0 || length<0 || offset>input.length
                || length>input.length-offset)return null;

        if(returnType==byte[].class)
            return Arrays.copyOfRange(input,offset,offset+length);

        if(returnType==int.class || returnType==Integer.class) {
            int outputIndex=-1;
            for(int i=1;i<arguments.length;i++) {
                if(parameterTypes[i]==byte[].class && arguments[i] instanceof byte[]) {
                    outputIndex=i;
                    break;
                }
            }
            if(outputIndex<0) {
                // Cipher.doFinal(byte[] output, int outputOffset) has no input;
                // all input was already passed through update().
                if("doFinal".equals(methodName) && arguments.length==2
                        && parameterTypes[0]==byte[].class
                        && parameterTypes[1]==int.class)
                    return Integer.valueOf(0);
                return null;
            }
            byte[] output=(byte[])arguments[outputIndex];
            int outputOffset=0;
            if(outputIndex+1<arguments.length
                    && parameterTypes[outputIndex+1]==int.class) {
                if(!(arguments[outputIndex+1] instanceof Integer))return null;
                outputOffset=((Integer)arguments[outputIndex+1]).intValue();
            }
            if(outputOffset<0 || outputOffset>output.length
                    || length>output.length-outputOffset)return null;
            System.arraycopy(input,offset,output,outputOffset,length);
            return Integer.valueOf(length);
        }
        return null;
    }
}
