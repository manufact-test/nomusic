package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Bounded, read-only witness for one exact final Track -> Album object field.
 * It never reads a field name/value into diagnostics and never infers IDs.
 */
final class NativeTrackAlbumFieldWitness {
    static final class Result {
        final Field field;
        final String status;
        Result(Field field,String status) {
            this.field=field;
            this.status=status;
        }
    }

    static Result findUniqueFinalField(Class<?> trackClass,Class<?> albumClass) {
        if(trackClass==null || albumClass==null)
            return new Result(null,"TRACK_OR_ALBUM_CLASS_MISSING");
        Field match=null;
        try {
            for(Field candidate:trackClass.getDeclaredFields()) {
                int modifiers=candidate.getModifiers();
                if(Modifier.isStatic(modifiers) || !Modifier.isFinal(modifiers)
                        || candidate.getType()!=albumClass)continue;
                if(match!=null)
                    return new Result(null,"AMBIGUOUS_FINAL_TYPED_FIELD");
                match=candidate;
            }
            if(match==null)
                return new Result(null,"NO_UNIQUE_FINAL_TYPED_FIELD");
            match.setAccessible(true);
            return new Result(match,"UNIQUE_FINAL_TYPED_FIELD");
        } catch(Throwable unavailable) {
            return new Result(null,"TRACK_ALBUM_FIELD_NOT_ACCESSIBLE");
        }
    }

    static Object read(Field field,Class<?> albumClass,Object track) {
        if(field==null || albumClass==null || track==null
                || !field.getDeclaringClass().isInstance(track)
                || field.getType()!=albumClass)return null;
        try {
            Object first=field.get(track);
            if(first==null || !albumClass.isInstance(first))return null;
            Object second=field.get(track);
            return first==second?first:null;
        } catch(Throwable unavailable) {
            return null;
        }
    }

    private NativeTrackAlbumFieldWitness() { }
}
