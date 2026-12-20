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

    // A1-469: when the vendor reuses one response DTO, Stop / NOT_FOUND must
    // restore its original fields instead of returning a stale CELIKOM URL.
    // Identity, not equals(): two distinct FileInfo DTOs may compare equal.
    // Bounded to avoid retaining an unbounded vendor playback object graph.
    private static final int MAX_ORIGINAL_SNAPSHOTS=64;
    private static final IdentityHashMap<Object,List<SavedField>> savedOriginals=
        new IdentityHashMap<>();
    private static final ArrayDeque<Object> savedOrder=new ArrayDeque<>();

    private static final class SavedField {
        final Field field;
        final Object before;
        final Object patched;
        SavedField(Field field,Object before,Object patched) {
            this.field=field;
            this.before=before;
            this.patched=patched instanceof List<?>
                ?new ArrayList<Object>((List<?>)patched):patched;
        }
        boolean stillPatched(Object owner) throws IllegalAccessException {
            // Compare list contents rather than mutable list identity.
            Object current=field.get(owner);
            return java.util.Objects.equals(current,patched);
        }
    }

    private static void forget(Object info) {
        savedOriginals.remove(info);
        for(java.util.Iterator<Object> it=savedOrder.iterator();it.hasNext();) {
            if(it.next()==info) { it.remove(); break; }
        }
    }

    /**
     * Only restores an object this *process* actually patched, and only if
     * every patched field still contains our own value. If Yandex has changed
     * the object since then, never overwrite its new legitimate fields.
     * Returning zero is the normal unchanged-original fallback.
     */
    static synchronized int restorePreviouslyPatched(Object body) {
        if(body==null || savedOriginals.isEmpty())return 0;
        List<Object> candidates=new ArrayList<>();
        find(body,0,candidates,new IdentityHashMap<Object,Boolean>());
        int restored=0;
        for(Object info:candidates) {
            List<SavedField> saved=savedOriginals.get(info);
            if(saved==null)continue;
            boolean ourValues=true;
            for(SavedField field:saved) {
                try { if(!field.stillPatched(info)) { ourValues=false;break; } }
                catch(Throwable failure) { ourValues=false;break; }
            }
            if(ourValues) {
                boolean ok=true;
                for(int i=saved.size()-1;i>=0;i--) {
                    SavedField f=saved.get(i);
                    try { f.field.set(info,f.before); }
                    catch(Throwable failure) { ok=false; }
                }
                if(ok)restored++;
            }
            forget(info);
        }
        return restored;
    }

    private static void rememberSuccessfulPatch(Object info,List<Change> changes)
            throws IllegalAccessException {
        List<SavedField> saved=new ArrayList<>(changes.size());
        for(Change c:changes)
            saved.add(new SavedField(c.field,c.before,c.field.get(info)));
        // A reissued response may be patched with a newly signed URL.
        // Never keep a snapshot of the *previous CELIKOM patch* as original.
        forget(info);
        savedOriginals.put(info,saved);
        savedOrder.addLast(info);
        while(savedOrder.size()>MAX_ORIGINAL_SNAPSHOTS) {
            Object oldest=savedOrder.removeFirst();
            savedOriginals.remove(oldest);
        }
    }

    private CelikoFileInfoResponsePatcher() {}

    static boolean hasFileInfoCandidate(Object body) {
        if(body==null)return false;
        List<Object> candidates=new ArrayList<>();
        find(body,0,candidates,new IdentityHashMap<Object,Boolean>());
        return !candidates.isEmpty();
    }

    static synchronized Result patch(Object body,String replacementUrl) {
        if(body==null || !isCelikoAudioUrl(replacementUrl))return Result.none();
        // If the same DTO is reissued with a new grant, first recover the true
        // original fields so the next snapshot cannot inherit a prior ticket.
        restorePreviouslyPatched(body);
        List<Object> candidates=new ArrayList<>();
        find(body,0,candidates,new IdentityHashMap<Object,Boolean>());
        int objects=0,urlLists=0,urlFields=0,codecs=0,keys=0,bitrates=0;
        for(Object info:candidates) {
            Result one=rewrite(info,replacementUrl);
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

    private static Result rewrite(Object info,String replacementUrl) {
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
            rememberSuccessfulPatch(info,changed);
        } catch(Throwable failure) {
            for(int i=changed.size()-1;i>=0;i--) {
                Change change=changed.get(i);
                try { change.field.set(change.owner,change.before); }
                catch(Throwable ignored) { }
            }
            return Result.none();
        }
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
