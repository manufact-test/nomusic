package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Cross-witnesses signed CELIKOM metadata against values already present in
 * the exact original Yandex Track and Album model objects.
 *
 * The grant is only an expected-value comparator. Every admitted value is
 * read back from the original model object, and each field match must be
 * unique. A grant by itself can never mint a publisher receipt.
 *
 * No field names or values are emitted or persisted.
 */
final class NativeTrackAlbumModelValueWitness {
    static final class Result {
        final String status;
        final String albumId;
        final String editionId;
        final long durationMs;
        final int albumIdMatchCount;
        final int editionIdMatchCount;
        final int durationMatchCount;

        private Result(String status, String albumId, String editionId,
                long durationMs, int albumMatches, int editionMatches,
                int durationMatches) {
            this.status=status;
            this.albumId=albumId;
            this.editionId=editionId;
            this.durationMs=durationMs;
            albumIdMatchCount=albumMatches;
            editionIdMatchCount=editionMatches;
            durationMatchCount=durationMatches;
        }

        boolean matched() { return "MATCHED".equals(status); }
    }

    private static final class TextMatch {
        final int count;
        final String value;
        TextMatch(int count,String value) { this.count=count;this.value=value; }
    }

    private static final class DurationMatch {
        final int count;
        final long value;
        DurationMatch(int count,long value) { this.count=count;this.value=value; }
    }

    static Result match(Object originalTrack,Object originalAlbum,
            String originalPublisherTrackId,String expectedAlbumId,
            String expectedEditionId,long expectedDurationMs) {
        if(originalTrack==null || originalAlbum==null)
            return failure("ORIGINAL_MODEL_MISSING",0,0,0);
        if(expectedAlbumId==null || expectedAlbumId.isEmpty()
                || expectedEditionId==null || expectedEditionId.isEmpty()
                || expectedDurationMs<=0 || expectedDurationMs>86_400_000L)
            return failure("EXPECTED_METADATA_INVALID",0,0,0);

        final Field albumLink;
        try {
            NativeTrackAlbumFieldWitness.Result relation =
                NativeTrackAlbumFieldWitness.findUniqueFinalField(
                    originalTrack.getClass(),originalAlbum.getClass());
            if(!"UNIQUE_FINAL_TYPED_FIELD".equals(relation.status)
                    || relation.field==null)
                return failure("ORIGINAL_ALBUM_LINK_NOT_UNIQUE",0,0,0);
            if(NativeTrackAlbumFieldWitness.read(
                    relation.field,originalAlbum.getClass(),originalTrack)
                    !=originalAlbum)
                return failure("ORIGINAL_ALBUM_LINK_MISMATCH",0,0,0);
            albumLink=relation.field;
        } catch(Throwable unavailable) {
            return failure("ORIGINAL_ALBUM_LINK_UNAVAILABLE",0,0,0);
        }
        if(albumLink==null)
            return failure("ORIGINAL_ALBUM_LINK_UNAVAILABLE",0,0,0);

        TextMatch album=uniqueTextOrIntegralMatch(originalAlbum,expectedAlbumId);
        if(album.count!=1 || album.value==null)
            return failure("ALBUM_ID_MODEL_MATCH_NOT_UNIQUE",
                album.count,0,0);

        final TextMatch edition;
        // A signed grant may explicitly declare editionId == the exact
        // publisher @Query(trackId). In that case the original API argument
        // itself is the independent source; do not guess a second model field.
        if(originalPublisherTrackIdIdMatches(originalPublisherTrackId,
                expectedEditionId)) {
            edition=new TextMatch(1,originalPublisherTrackId);
        } else {
            edition=uniqueTextOrIntegralMatch(originalTrack,expectedEditionId);
        }
        if(edition.count!=1 || edition.value==null)
            return failure("EDITION_ID_MODEL_MATCH_NOT_UNIQUE",
                album.count,edition.count,0);

        DurationMatch duration=uniqueDurationMatch(
            originalTrack,expectedDurationMs);
        if(duration.count!=1)
            return failure("DURATION_MODEL_MATCH_NOT_UNIQUE",
                album.count,edition.count,duration.count);

        return new Result("MATCHED",album.value,edition.value,duration.value,
            album.count,edition.count,duration.count);
    }

    private static boolean originalPublisherTrackIdIdMatches(
            String originalTrackId,String expectedEditionId) {
        return originalTrackId!=null
            && originalTrackId.matches("[1-9][0-9]{0,23}")
            && originalTrackId.equals(expectedEditionId);
    }

    private static TextMatch uniqueTextOrIntegralMatch(
            Object target,String expected) {
        int matches=0;
        String matched=null;
        try {
            for(Field field:target.getClass().getDeclaredFields()) {
                int modifiers=field.getModifiers();
                if(Modifier.isStatic(modifiers) || field.isSynthetic()
                        || Modifier.isTransient(modifiers))continue;
                Class<?> type=field.getType();
                if(type!=String.class && !isIntegralType(type))continue;
                field.setAccessible(true);
                Object raw=field.get(target);
                String value=asExactText(raw,type);
                if(value!=null && expected.equals(value)) {
                    matches++;
                    matched=value;
                }
            }
        } catch(Throwable unavailable) {
            return new TextMatch(-1,null);
        }
        return new TextMatch(matches,matches==1?matched:null);
    }

    private static DurationMatch uniqueDurationMatch(
            Object target,long expected) {
        int matches=0;
        long matched=0;
        try {
            for(Field field:target.getClass().getDeclaredFields()) {
                int modifiers=field.getModifiers();
                if(Modifier.isStatic(modifiers) || field.isSynthetic()
                        || Modifier.isTransient(modifiers)
                        || !isIntegralType(field.getType()))continue;
                field.setAccessible(true);
                Object raw=field.get(target);
                if(!(raw instanceof Number))continue;
                long value=((Number)raw).longValue();
                if(value==expected) {
                    matches++;
                    matched=value;
                }
            }
        } catch(Throwable unavailable) {
            return new DurationMatch(-1,0);
        }
        return new DurationMatch(matches,matches==1?matched:0);
    }

    private static String asExactText(Object value,Class<?> type) {
        if(value==null)return null;
        if(type==String.class)return (String)value;
        if(!isIntegralType(type) || !(value instanceof Number))return null;
        return Long.toString(((Number)value).longValue());
    }

    private static boolean isIntegralType(Class<?> type) {
        return type==byte.class || type==Byte.class
            || type==short.class || type==Short.class
            || type==int.class || type==Integer.class
            || type==long.class || type==Long.class;
    }

    private static Result failure(String status,int albumMatches,
            int editionMatches,int durationMatches) {
        return new Result(status,null,null,0,
            albumMatches,editionMatches,durationMatches);
    }

    private NativeTrackAlbumModelValueWitness() { }
}
