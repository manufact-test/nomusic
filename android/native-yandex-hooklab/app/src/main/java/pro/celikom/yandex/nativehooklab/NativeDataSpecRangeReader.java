package pro.celikom.yandex.nativehooklab;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Exact #170gpr DataSpec range adapter.
 *
 * Retained signed callsites pin La58's constructor shape:
 * (Uri, uriPositionOffset, httpMethod, httpBody, headers, position, length, key, flags).
 * The two long values after headers are also passed, in order, as position/length
 * to the HTTP DataSource open implementation.
 *
 * Rather than relying on obfuscated field names or reflection field order, this
 * class calibrates the position/length Field objects using a synthetic in-memory
 * DataSpec with three distinct sentinel long values. No URI is opened and no
 * network call is made. Failure is closed: no guessed range is returned.
 */
public final class NativeDataSpecRangeReader
        implements NativeProxyDataSourceFactory.DataSpecRangeReader {
    private static final long URI_OFFSET_SENTINEL=101L;
    private static final long POSITION_SENTINEL=202L;
    private static final long LENGTH_SENTINEL=407L;
    private static final String PROBE_KEY="CELIKOM_DATASPEC_FIELD_PROBE";

    /** A valid publisher DataSpec whose URI byte coordinates cannot be reused
     * for a distinct local asset. Safe to delegate the WHOLE unopened source
     * back to the original Factory; never switch after local open succeeded. */
    public static final class IncompatibleLocalDataSpec extends IOException {
        public IncompatibleLocalDataSpec() {
            super("DATASPEC_ORIGINAL_URI_OFFSET_UNSUPPORTED");
        }
    }

    private final Class<?> dataSpecClass;
    private final Field positionField;
    private final Field lengthField;
    private final Field uriOffsetField;

    private NativeDataSpecRangeReader(Class<?> dataSpecClass,Field position,
            Field length,Field uriOffset) {
        this.dataSpecClass=dataSpecClass;
        this.positionField=position;
        this.lengthField=length;
        this.uriOffsetField=uriOffset;
    }

    /** Runtime entry point. Uri.parse creates only a value object; it does not open it. */
    public static NativeDataSpecRangeReader resolve(
            ClassLoader loader,Class<?> dataSpecClass) throws Exception {
        if(loader==null || dataSpecClass==null) {
            throw new NoSuchMethodException("DATASPEC_CONTRACT_UNAVAILABLE");
        }
        Class<?> uriClass=Class.forName("android.net.Uri",false,loader);
        Method parse=uriClass.getMethod("parse",String.class);
        Object probeUri=parse.invoke(null,"https://celikom.invalid/dataspec-probe");
        return resolveWithProbe(dataSpecClass,probeUri);
    }

    /** JVM-testable calibration entry point; probeUri must match constructor arg 0. */
    static NativeDataSpecRangeReader resolveWithProbe(
            Class<?> dataSpecClass,Object probeUri) throws Exception {
        if(dataSpecClass==null || probeUri==null) {
            throw new NoSuchMethodException("DATASPEC_PROBE_UNAVAILABLE");
        }
        Constructor<?> constructor=findConstructor(dataSpecClass,probeUri.getClass());
        constructor.setAccessible(true);
        Object probe=constructor.newInstance(probeUri,URI_OFFSET_SENTINEL,1,
                null,Collections.emptyMap(),POSITION_SENTINEL,LENGTH_SENTINEL,
                PROBE_KEY,0);

        List<Field> positionMatches=new ArrayList<>();
        List<Field> lengthMatches=new ArrayList<>();
        List<Field> offsetMatches=new ArrayList<>();
        for(Class<?> type=dataSpecClass;type!=null;type=type.getSuperclass()) {
            for(Field field:type.getDeclaredFields()) {
                if(Modifier.isStatic(field.getModifiers()) || field.getType()!=long.class) {
                    continue;
                }
                field.setAccessible(true);
                long value=field.getLong(probe);
                if(value==POSITION_SENTINEL)positionMatches.add(field);
                if(value==LENGTH_SENTINEL)lengthMatches.add(field);
                if(value==URI_OFFSET_SENTINEL)offsetMatches.add(field);
            }
        }
        if(positionMatches.size()!=1 || lengthMatches.size()!=1
                || positionMatches.get(0)==lengthMatches.get(0)
                || offsetMatches.size()>1) {
            throw new NoSuchFieldException("DATASPEC_RANGE_FIELDS_AMBIGUOUS");
        }
        return new NativeDataSpecRangeReader(dataSpecClass,
                positionMatches.get(0),lengthMatches.get(0),
                offsetMatches.isEmpty()?null:offsetMatches.get(0));
    }

    private static Constructor<?> findConstructor(
            Class<?> owner,Class<?> uriProbeType) throws NoSuchMethodException {
        List<Constructor<?>> matches=new ArrayList<>();
        for(Constructor<?> constructor:owner.getDeclaredConstructors()) {
            Class<?>[] p=constructor.getParameterTypes();
            if(p.length==9 && p[0].isAssignableFrom(uriProbeType)
                    && p[1]==long.class
                    && p[2]==int.class
                    && p[3]==byte[].class
                    && Map.class.isAssignableFrom(p[4])
                    && p[5]==long.class
                    && p[6]==long.class
                    && p[7]==String.class
                    && p[8]==int.class) {
                matches.add(constructor);
            }
        }
        if(matches.size()!=1) {
            throw new NoSuchMethodException("EXACT_DATASPEC_CONSTRUCTOR_NOT_UNIQUE");
        }
        return matches.get(0);
    }

    @Override public NativeProxyDataSourceFactory.Range read(Object dataSpec)
            throws IOException {
        if(dataSpec==null || !dataSpecClass.isInstance(dataSpec)) {
            throw new IOException("DATASPEC_TYPE_MISMATCH");
        }
        try {
            // The local CELIKOM file is a different byte resource. A nonzero
            // URI-position offset belongs to the publisher DataSpec and must
            // not be silently applied to local-file seek/range coordinates.
            // Until an independently constructed local descriptor is proven,
            // decline this request rather than deliver the wrong audio bytes.
            if(uriOffsetField!=null && uriOffsetField.getLong(dataSpec)!=0L)
                throw new IncompatibleLocalDataSpec();
            long position=positionField.getLong(dataSpec);
            long length=lengthField.getLong(dataSpec);
            return new NativeProxyDataSourceFactory.Range(position,length);
        } catch(IllegalAccessException | IllegalArgumentException failure) {
            throw new IOException("DATASPEC_RANGE_READ_FAILED",failure);
        }
    }

    /** Exposed for bounded diagnostics/tests; never used to infer other fields. */
    public boolean hasUriPositionOffsetField() {
        return uriOffsetField!=null;
    }
}
