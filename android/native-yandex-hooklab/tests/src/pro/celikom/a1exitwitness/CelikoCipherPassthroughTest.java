package pro.celikom.a1exitwitness;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class CelikoCipherPassthroughTest {
    private static void check(boolean value,String label) {
        if(!value)throw new AssertionError(label);
    }

    public static void main(String[] args) {
        String marker=CelikoCipherPassthrough.markerKey();
        byte[] decoded=new byte[16];
        for(int i=0;i<decoded.length;i++)
            decoded[i]=(byte)Integer.parseInt(marker.substring(i*2,i*2+2),16);
        check(CelikoCipherPassthrough.isMarkerKey(decoded),"HEX_KEY_RECOGNIZED");
        check(CelikoCipherPassthrough.isMarkerKey(
            marker.getBytes(StandardCharsets.UTF_8)),"RAW_KEY_RECOGNIZED");
        check(!CelikoCipherPassthrough.isMarkerKey(new byte[16]),"NORMAL_KEY_REJECTED");

        byte[] input=new byte[]{9,1,2,3,8};
        Object copied=CelikoCipherPassthrough.tryPassThrough(
            "update",byte[].class,new Class<?>[]{byte[].class},new Object[]{input});
        check(Arrays.equals((byte[])copied,input),"BYTE_ARRAY_PASSTHROUGH");

        byte[] output=new byte[8];
        Object written=CelikoCipherPassthrough.tryPassThrough(
            "update",int.class,
            new Class<?>[]{byte[].class,int.class,int.class,byte[].class},
            new Object[]{input,Integer.valueOf(1),Integer.valueOf(3),output});
        check(Integer.valueOf(3).equals(written),"OUTPUT_ARRAY_LENGTH");
        check(Arrays.equals(Arrays.copyOfRange(output,0,3),new byte[]{1,2,3}),
            "OUTPUT_ARRAY_COPY");

        byte[] offsetOutput=new byte[8];
        Object offsetWritten=CelikoCipherPassthrough.tryPassThrough(
            "doFinal",int.class,
            new Class<?>[]{byte[].class,int.class,int.class,byte[].class,int.class},
            new Object[]{input,Integer.valueOf(1),Integer.valueOf(3),
                offsetOutput,Integer.valueOf(2)});
        check(Integer.valueOf(3).equals(offsetWritten),"OUTPUT_OFFSET_LENGTH");
        check(Arrays.equals(Arrays.copyOfRange(offsetOutput,2,5),new byte[]{1,2,3}),
            "OUTPUT_OFFSET_COPY");

        ByteBuffer in=ByteBuffer.wrap(new byte[]{4,5,6});
        ByteBuffer out=ByteBuffer.allocate(3);
        Object count=CelikoCipherPassthrough.tryPassThrough(
            "update",int.class,
            new Class<?>[]{ByteBuffer.class,ByteBuffer.class},
            new Object[]{in,out});
        check(Integer.valueOf(3).equals(count),"BYTEBUFFER_LENGTH");
        check(in.position()==3 && out.position()==3,"BYTEBUFFER_POSITIONS");
        check(Arrays.equals(out.array(),new byte[]{4,5,6}),"BYTEBUFFER_COPY");

        Object empty=CelikoCipherPassthrough.tryPassThrough(
            "doFinal",byte[].class,new Class<?>[0],new Object[0]);
        check(empty instanceof byte[] && ((byte[])empty).length==0,
            "EMPTY_FINAL_PASSTHROUGH");
        Object outputOnly=CelikoCipherPassthrough.tryPassThrough(
            "doFinal",int.class,new Class<?>[]{byte[].class,int.class},
            new Object[]{new byte[8],Integer.valueOf(0)});
        check(Integer.valueOf(0).equals(outputOnly),"OUTPUT_ONLY_FINAL_ZERO");
        check(CelikoCipherPassthrough.tryPassThrough(
            "update",byte[].class,new Class<?>[]{String.class},new Object[]{"x"})==null,
            "UNSUPPORTED_SIGNATURE_NOT_HANDLED");

        System.out.println("CELIKOM_CIPHER_PASSTHROUGH_SHAPES_PASS");
    }
}
