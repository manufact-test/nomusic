package pro.celikom.yandex.nativehooklab;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

/** Pure JVM checks for #170 DataSpec field calibration; no Android or network. */
public final class NativeDataSpecRangeReaderTest {
    private static int checks;
    private static void yes(boolean condition,String name) {
        checks++;
        if(!condition)throw new AssertionError(name+" (#"+checks+")");
    }
    private static void fails(Runnable action,String name) {
        checks++;
        try {action.run();}
        catch(Throwable expected) {return;}
        throw new AssertionError(name+" did not fail (#"+checks+")");
    }

    private static final class FakeUri {}

    // Deliberately declare fields in a different order from constructor args.
    private static final class FakeDataSpec {
        private final long length;
        private final long uriOffset;
        private final long position;
        private final int httpMethod;
        private final byte[] body;
        private final Map<?,?> headers;
        private final String key;
        private final int flags;
        private final FakeUri uri;

        FakeDataSpec(FakeUri uri,long uriOffset,int httpMethod,byte[] body,
                Map<?,?> headers,long position,long length,String key,int flags) {
            this.uri=uri;
            this.uriOffset=uriOffset;
            this.httpMethod=httpMethod;
            this.body=body;
            this.headers=headers;
            this.position=position;
            this.length=length;
            this.key=key;
            this.flags=flags;
        }
    }

    private static final class NoOffsetDataSpec {
        private final long length;
        private final long position;
        NoOffsetDataSpec(FakeUri uri,long uriOffset,int method,byte[] body,
                Map<?,?> headers,long position,long length,String key,int flags) {
            this.position=position;
            this.length=length;
        }
    }

    private static final class MissingLengthDataSpec {
        private final long position;
        MissingLengthDataSpec(FakeUri uri,long uriOffset,int method,byte[] body,
                Map<?,?> headers,long position,long length,String key,int flags) {
            this.position=position;
        }
    }

    private static void exactSentinelCalibrationIgnoresFieldOrder() throws Exception {
        NativeDataSpecRangeReader reader=NativeDataSpecRangeReader.resolveWithProbe(
                FakeDataSpec.class,new FakeUri());
        yes(reader.hasUriPositionOffsetField(),"optional URI offset field discovered");
        FakeDataSpec spec=new FakeDataSpec(new FakeUri(),0L,1,null,
                Collections.emptyMap(),37L,91L,"track",0);
        NativeProxyDataSourceFactory.Range range=reader.read(spec);
        yes(range.position==37L,"position field identified by constructor sentinel");
        yes(range.length==91L,"length field identified by constructor sentinel");

        // A publisher URI offset cannot safely be reused when seeking an
        // independently authorized local file, even if position is valid.
        FakeDataSpec publisherOffset=new FakeDataSpec(new FakeUri(),11L,1,null,
                Collections.emptyMap(),37L,91L,"original-uri-offset",0);
        try {
            reader.read(publisherOffset);
            throw new AssertionError("nonzero publisher URI offset accepted");
        } catch(IOException expected) {
            yes(expected instanceof NativeProxyDataSourceFactory.IncompatibleLocalDataSpec
                    && "DATASPEC_ORIGINAL_URI_OFFSET_UNSUPPORTED".equals(
                            expected.getMessage()),
                    "valid original URI offset must carry typed local-incompatibility");
        }
        yes(reader.read(spec).position==37L,
                "rejected request does not poison later zero-offset seek");
    }

    private static void optionalUriOffsetDoesNotShiftRange() throws Exception {
        NativeDataSpecRangeReader reader=NativeDataSpecRangeReader.resolveWithProbe(
                NoOffsetDataSpec.class,new FakeUri());
        yes(!reader.hasUriPositionOffsetField(),"URI offset may be optimized away");
        NoOffsetDataSpec spec=new NoOffsetDataSpec(new FakeUri(),11L,1,null,
                Collections.emptyMap(),5L,-1L,"unknown-length",0);
        NativeProxyDataSourceFactory.Range range=reader.read(spec);
        yes(range.position==5L,"position retained");
        yes(range.length==NativeProxyDataSourceFactory.Range.LENGTH_UNSET,
                "unknown DataSpec length preserved");
    }

    private static void invalidObjectsAndMissingFieldsFailClosed() throws Exception {
        NativeDataSpecRangeReader reader=NativeDataSpecRangeReader.resolveWithProbe(
                FakeDataSpec.class,new FakeUri());
        fails(() -> {
            try {reader.read(new Object());}
            catch(IOException expected) {throw new IllegalStateException(expected);}
        },"wrong DataSpec class");
        fails(() -> {
            try {
                reader.read(new FakeDataSpec(new FakeUri(),0,1,null,
                        Collections.emptyMap(),-2,10,"bad",0));
            } catch(IOException expected) {throw new IllegalStateException(expected);}
        },"negative position");
        fails(() -> {
            try {
                reader.read(new FakeDataSpec(new FakeUri(),0,1,null,
                        Collections.emptyMap(),0,-2,"bad",0));
            } catch(IOException expected) {throw new IllegalStateException(expected);}
        },"invalid negative length");
        fails(() -> {
            try {
                NativeDataSpecRangeReader.resolveWithProbe(
                        MissingLengthDataSpec.class,new FakeUri());
            } catch(Exception expected) {
                throw new IllegalStateException(expected);
            }
        },"constructor without identifiable length field");
    }

    public static void main(String[] args) throws Exception {
        exactSentinelCalibrationIgnoresFieldOrder();
        optionalUriOffsetDoesNotShiftRange();
        invalidObjectsAndMissingFieldsFailClosed();
        System.out.println("PASS: "+checks
                +" exact DataSpec range field-calibration assertions");
    }
}
