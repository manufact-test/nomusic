package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Read-only, bounded DTO URL witness. The caller first validates that this
 * body belongs to a successful exact original publisher FileInfo request.
 * No object fields are written; tokens and URLs never enter diagnostics.
 */
final class NativeFileInfoUrlCapture {
    private static final int MAX_NODES=64;
    private static final int MAX_URLS=16;
    private NativeFileInfoUrlCapture() {}

    static String[] exactOriginalUrls(Object body) {
        if(body==null)return new String[0];
        LinkedHashSet<String> urls=new LinkedHashSet<>();
        IdentityHashMap<Object,Boolean> seen=new IdentityHashMap<>();
        visit(body,0,seen,urls);
        return urls.toArray(new String[0]);
    }

    private static void visit(Object item,int depth,
            IdentityHashMap<Object,Boolean> seen,LinkedHashSet<String> urls) {
        if(item==null||depth>4||seen.size()>=MAX_NODES||urls.size()>=MAX_URLS
                ||seen.put(item,Boolean.TRUE)!=null)return;
        if(item instanceof List<?>) {
            List<?> list=(List<?>)item;
            if(list.size()>MAX_URLS)return;
            boolean allUris=!list.isEmpty();
            for(Object value:list) {
                if(!(value instanceof String)||!isHttpUrl((String)value)) {
                    allUris=false;break;
                }
            }
            if(allUris) {
                for(Object value:list) {
                    if(urls.size()>=MAX_URLS)break;
                    urls.add((String)value);
                }
            }else{
                for(Object value:list)visit(value,depth+1,seen,urls);
            }
            return;
        }
        Class<?> type=item.getClass();
        if(type.isPrimitive()||type.isArray()||item instanceof String
                ||item instanceof Number||item instanceof Boolean)return;
        String name=type.getName();
        if(name.startsWith("java.")||name.startsWith("android.")
                ||name.startsWith("kotlin."))return;
        int scanned=0;
        for(Class<?> cls=type;cls!=null&&cls!=Object.class;cls=cls.getSuperclass()) {
            Field[] fields=cls.getDeclaredFields();
            if(fields.length>48)return;
            for(Field f:fields) {
                if(scanned++>96||urls.size()>=MAX_URLS)return;
                if(Modifier.isStatic(f.getModifiers()))continue;
                try {
                    f.setAccessible(true);
                    visit(f.get(item),depth+1,seen,urls);
                }catch(Throwable ignored){/* Original DTO remains unchanged. */}
            }
        }
    }

    private static boolean isHttpUrl(String value) {
        if(value==null||value.length()>2048)return false;
        try {
            java.net.URI u=new java.net.URI(value);
            String scheme=u.getScheme(),host=u.getHost();
            if(host==null||u.getRawUserInfo()!=null||u.getRawFragment()!=null
                    ||(!"https".equalsIgnoreCase(scheme)
                        &&!"http".equalsIgnoreCase(scheme)))
                return false;
            String path=u.getRawPath();
            return path!=null && !path.matches("(?i).*\\.(png|jpe?g|webp|gif|svg|ico)");
        }catch(Exception invalid){return false;}
    }
}
