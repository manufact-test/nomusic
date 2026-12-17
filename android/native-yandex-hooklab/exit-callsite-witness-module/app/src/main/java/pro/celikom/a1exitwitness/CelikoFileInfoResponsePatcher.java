package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

/**
 * Independent CELIKOM implementation of the competitor's FileInfo DTO rewrite.
 * It only accepts a currently signed CELIKOM audio URL and rewrites the
 * FileInfo-shaped object inside a successful Retrofit response.
 */
final class CelikoFileInfoResponsePatcher {
    private static final Set<String> CODECS = new HashSet<>(Arrays.asList(
        "mp3", "aac", "he-aac", "flac", "aac-mp4", "he-aac-mp4",
        "flac-mp4", "opus", "ogg"));

    static final class Result {
        final boolean applied;
        final int objects;
        final int urlLists;
        final int urlFields;
        final int codecFields;
        final int keyFields;
        final int bitrateFields;

        Result(boolean applied, int objects, int urlLists, int urlFields,
                int codecFields, int keyFields, int bitrateFields) {
            this.applied=applied;
            this.objects=objects;
            this.urlLists=urlLists;
            this.urlFields=urlFields;
            this.codecFields=codecFields;
            this.keyFields=keyFields;
            this.bitrateFields=bitrateFields;
        }

        static Result none() { return new Result(false,0,0,0,0,0,0); }
    }

    private static final class Change {
        final Field field;
        final Object owner;
        final Object before;
        Change(Field field,Object owner,Object before) {
            this.field=field; this.owner=owner; this.before=before;
        }
    }

    // The original publisher DTO is modified IN PLACE by the accepted patch.
    // Preserve its exact pre-patch fields for the explicit current-track
    // Stop/Start switch. Never persist URLs or touch another TrackID.
    // Keep only a SMALL bounded strong in-memory pin: a Retrofit DTO can be
    // collected immediately after the initial patch while its URL still plays.
    // A weak reference made every later owner Stop/Start unable to restore it.
    private static final long SNAPSHOT_TTL_MS=15L*60L*1000L;
    private static final int SNAPSHOT_LIMIT=16;
    private static final ArrayDeque<OwnerSnapshot> ownerSnapshots=new ArrayDeque<>();

    private static final class OwnerSnapshot {
        final String trackId;
        final Object owner;
        final Field[] fields;
        final Object[] original;
        final Object[] patched;
        final long createdAt;
        boolean active=true;
        OwnerSnapshot(String trackId,Object info,List<Change> changes)
                throws IllegalAccessException {
            this.trackId=trackId;
            owner=info;
            fields=new Field[changes.size()];
            original=new Object[changes.size()];
            patched=new Object[changes.size()];
            for(int i=0;i<changes.size();i++) {
                Change c=changes.get(i);
                fields[i]=c.field;
                original[i]=c.before;
                patched[i]=c.field.get(info);
            }
            createdAt=System.currentTimeMillis();
        }
        boolean valid(long now) {
            return now>=createdAt&&now-createdAt<=SNAPSHOT_TTL_MS;
        }
    }

    private static void prune(long now) {
        ownerSnapshots.removeIf(s->!s.valid(now));
        while(ownerSnapshots.size()>SNAPSHOT_LIMIT)ownerSnapshots.removeFirst();
    }

    private static void remember(String exactTrackId,Object info,List<Change> changes) {
        if(exactTrackId==null||!exactTrackId.matches("[0-9]{1,24}")
                ||changes.isEmpty())return;
        try {
            prune(System.currentTimeMillis());
            for(OwnerSnapshot s:ownerSnapshots)
                if(s.owner==info)return; // Never replace an ORIGINAL snapshot.
            ownerSnapshots.addLast(new OwnerSnapshot(exactTrackId,info,changes));
            prune(System.currentTimeMillis());
        }catch(Throwable ignored) { /* Bookkeeping never blocks the audio patch. */ }
    }

    private static boolean matches(OwnerSnapshot s,Object info,Object[] expected) {
        try {
            for(int i=0;i<s.fields.length;i++)
                if(!java.util.Objects.equals(s.fields[i].get(info),expected[i]))
                    return false;
            return true;
        }catch(Throwable ignored) {return false;}
    }

    private static Object alternateValue(Object original,String url) {
        if(original instanceof List<?>)
            return new ArrayList<String>(Collections.singletonList(url));
        if(original instanceof String) {
            String text=(String)original;
            if(text.startsWith("http"))return url;
            if(CODECS.contains(text))return "mp3";
            return CelikoCipherPassthrough.markerKey();
        }
        if(original instanceof Integer)return Integer.valueOf(320);
        throw new IllegalStateException("UNEXPECTED_PATCHED_FIELD_TYPE");
    }

    // Only overwrite fields when EVERY field still has the state CELIKOM
    // last installed. A publisher mutation vetoes the entire transition.
    private static boolean toggle(OwnerSnapshot s,boolean alternate,String url) {
        Object info=s.owner;
        if(info==null||s.active==alternate)return false;
        Object[] expected=alternate?s.original:s.patched;
        if(!matches(s,info,expected))return false;
        Object[] next=new Object[s.fields.length];
        try {
            for(int i=0;i<next.length;i++)
                next[i]=alternate?alternateValue(s.original[i],url):s.original[i];
            int applied=0;
            try {
                for(int i=0;i<next.length;i++) {
                    s.fields[i].set(info,next[i]);
                    applied++;
                }
            }catch(Throwable writeError) {
                for(int i=applied-1;i>=0;i--)
                    try{s.fields[i].set(info,expected[i]);}
                    catch(Throwable ignored){}
                return false;
            }
            if(alternate)System.arraycopy(next,0,s.patched,0,next.length);
            s.active=alternate;
            return true;
        }catch(Throwable ignored) {return false;}
    }

    static synchronized int restoreOriginalForCurrentTrack(String signedTrackId) {
        if(signedTrackId==null)return 0;
        prune(System.currentTimeMillis());
        int count=0;
        for(OwnerSnapshot s:ownerSnapshots)
            if(signedTrackId.equals(s.trackId)&&toggle(s,false,null))count++;
        return count;
    }

    static synchronized int reapplyAlternateForCurrentTrack(
            String signedTrackId,String signedUrl) {
        if(signedTrackId==null||!isCelikoAudioUrl(signedUrl))return 0;
        prune(System.currentTimeMillis());
        int count=0;
        for(OwnerSnapshot s:ownerSnapshots)
            if(signedTrackId.equals(s.trackId)&&toggle(s,true,signedUrl))count++;
        return count;
    }


    // Read-only, bounded error classification. Fixed reasons only: no TrackID,
    // URLs, keys, tokens, object values or user metadata in diagnostic logs.
    static synchronized String currentTrackToggleFailureReason(
            String signedTrackId,boolean targetAlternate) {
        if(signedTrackId==null)return "SIGNED_CURRENT_TRACK_UNAVAILABLE";
        prune(System.currentTimeMillis());
        if(ownerSnapshots.isEmpty())return "NO_RETAINED_PATCHED_DTO";
        for(OwnerSnapshot s:ownerSnapshots) {
            if(!signedTrackId.equals(s.trackId))continue;
            if(s.active==targetAlternate)return "DTO_ALREADY_IN_TARGET_MODE";
            if(!matches(s,s.owner,targetAlternate?s.original:s.patched))
                return "DTO_FIELDS_CHANGED_AFTER_PATCH";
            return "DTO_PRESENT_BUT_WRITE_FAILED";
        }
        return "NO_SNAPSHOT_FOR_CURRENT_SIGNED_TRACK";
    }

    static synchronized boolean currentOriginalDtoRestored(String exactTrackId) {
        if(exactTrackId==null)return false;
        prune(System.currentTimeMillis());
        for(OwnerSnapshot s:ownerSnapshots) {
            Object info=s.owner;
            if(exactTrackId.equals(s.trackId)&&!s.active&&info!=null
                    &&matches(s,info,s.original))
                return true;
        }
        return false;
    }

    private CelikoFileInfoResponsePatcher() {}

    static boolean hasFileInfoCandidate(Object body) {
        if(body==null)return false;
        List<Object> candidates=new ArrayList<>();
        find(body,0,candidates,new IdentityHashMap<Object,Boolean>());
        return !candidates.isEmpty();
    }

    static Result patch(Object body,String replacementUrl) {
        return patch(body,replacementUrl,null);
    }

    static synchronized Result patch(
            Object body,String replacementUrl,String signedTrackId) {
        if(body==null || !isCelikoAudioUrl(replacementUrl))return Result.none();
        List<Object> candidates=new ArrayList<>();
        find(body,0,candidates,new IdentityHashMap<Object,Boolean>());
        int objects=0,urlLists=0,urlFields=0,codecs=0,keys=0,bitrates=0;
        for(Object info:candidates) {
            Result one=rewrite(info,replacementUrl,signedTrackId);
            if(!one.applied)continue;
            objects+=one.objects; urlLists+=one.urlLists;
            urlFields+=one.urlFields; codecs+=one.codecFields;
            keys+=one.keyFields; bitrates+=one.bitrateFields;
        }
        return new Result(objects>0,objects,urlLists,urlFields,codecs,keys,bitrates);
    }

    private static boolean isCelikoAudioUrl(String value) {
        if(value==null || value.length()>2048)return false;
        try {
            URI uri=new URI(value);
            return uri.isAbsolute()
                && "https".equalsIgnoreCase(uri.getScheme())
                && "api.celikom.com".equalsIgnoreCase(uri.getHost())
                && uri.getRawUserInfo()==null
                && uri.getRawFragment()==null
                && uri.getRawPath()!=null
                && uri.getRawPath().matches("/api/v1/audio/[1-9][0-9]{0,17}")
                && uri.getRawQuery()!=null
                && !uri.getRawQuery().isEmpty()
                && uri.getRawQuery().length()<=512;
        } catch(Exception invalid) { return false; }
    }

    private static void find(Object value,int depth,List<Object> out,
            Map<Object,Boolean> seen) {
        if(value==null || depth>4 || seen.put(value,Boolean.TRUE)!=null)return;
        Class<?> type=value.getClass();
        if(type.isPrimitive() || type.isArray() || value instanceof String
                || value instanceof Number || value instanceof Boolean)return;
        String name=type.getName();
        if(name.startsWith("java.") || name.startsWith("android.")
                || name.startsWith("kotlin.")) {
            if(value instanceof List<?>)
                for(Object item:(List<?>)value)find(item,depth+1,out,seen);
            return;
        }
        if(looksLikeFileInfo(value)) {
            out.add(value);
            return;
        }
        for(Field field:fields(type)) {
            try { find(field.get(value),depth+1,out,seen); }
            catch(Throwable ignored) { }
        }
    }

    private static boolean looksLikeFileInfo(Object value) {
        boolean urls=false,codec=false;
        for(Field field:fields(value.getClass())) {
            try {
                Object item=field.get(value);
                if(item instanceof List<?> && isUrlList((List<?>)item))urls=true;
                else if(item instanceof String && CODECS.contains(item))codec=true;
            } catch(Throwable ignored) { }
        }
        return urls && codec;
    }

    private static Result rewrite(Object info,String replacementUrl,
            String signedTrackId) {
        List<Field> urlLists=new ArrayList<>();
        List<Field> urlFields=new ArrayList<>();
        List<Field> codecFields=new ArrayList<>();
        List<Field> keyFields=new ArrayList<>();
        List<Field> bitrateFields=new ArrayList<>();
        List<Field> all=fields(info.getClass());

        for(Field field:all) {
            try {
                Object value=field.get(info);
                if(value instanceof List<?> && isUrlList((List<?>)value)) {
                    urlLists.add(field);
                } else if(value instanceof String) {
                    String text=(String)value;
                    if(text.startsWith("http"))urlFields.add(field);
                    else if(CODECS.contains(text))codecFields.add(field);
                    else if(text.isEmpty() || isHexKey(text))keyFields.add(field);
                } else if(value instanceof Integer && field.getType()==Integer.class
                        && isBitrate(((Integer)value).intValue())) {
                    bitrateFields.add(field);
                }
            } catch(Throwable ignored) { }
        }

        // A usable replacement must carry all three pieces: URL list, codec and
        // key. Do not leave a half-mutated DTO for the publisher to consume.
        if(urlLists.isEmpty() || codecFields.isEmpty() || keyFields.isEmpty())
            return Result.none();

        List<Change> changed=new ArrayList<>();
        try {
            for(Field field:urlLists) {
                changed.add(new Change(field,info,field.get(info)));
                field.set(info,new ArrayList<String>(Collections.singletonList(replacementUrl)));
            }
            for(Field field:urlFields) {
                changed.add(new Change(field,info,field.get(info)));
                field.set(info,replacementUrl);
            }
            for(Field field:codecFields) {
                changed.add(new Change(field,info,field.get(info)));
                field.set(info,"mp3");
            }
            for(Field field:keyFields) {
                changed.add(new Change(field,info,field.get(info)));
                field.set(info,CelikoCipherPassthrough.markerKey());
            }
            for(Field field:bitrateFields) {
                changed.add(new Change(field,info,field.get(info)));
                field.set(info,Integer.valueOf(320));
            }
        } catch(Throwable failure) {
            for(int i=changed.size()-1;i>=0;i--) {
                Change change=changed.get(i);
                try { change.field.set(change.owner,change.before); }
                catch(Throwable ignored) { }
            }
            return Result.none();
        }
        if(signedTrackId!=null)remember(signedTrackId,info,changed);
        return new Result(true,1,urlLists.size(),urlFields.size(),
            codecFields.size(),keyFields.size(),bitrateFields.size());
    }

    private static boolean isUrlList(List<?> values) {
        if(values.isEmpty())return false;
        for(Object value:values)
            if(!(value instanceof String) || !((String)value).startsWith("http"))
                return false;
        return true;
    }

    private static boolean isHexKey(String value) {
        if(value.length()!=32)return false;
        for(int i=0;i<value.length();i++) {
            char c=value.charAt(i);
            if(!((c>='0'&&c<='9')||(c>='a'&&c<='f')||(c>='A'&&c<='F')))
                return false;
        }
        return true;
    }

    private static boolean isBitrate(int value) {
        return value==0 || value==64 || value==128 || value==192
            || value==256 || value==320;
    }

    private static List<Field> fields(Class<?> type) {
        List<Field> result=new ArrayList<>();
        for(Class<?> current=type;current!=null && current!=Object.class;
                current=current.getSuperclass()) {
            for(Field field:current.getDeclaredFields()) {
                if(Modifier.isStatic(field.getModifiers()))continue;
                try {
                    field.setAccessible(true);
                    result.add(field);
                } catch(Throwable ignored) { }
            }
        }
        return result;
    }
}
