package pro.celikom.yandex.nativehooklab;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Version-locked verified structural reflection contract from native Yandex
 * 2026.10.3 #170gpr code 24026531, NOT a general-purpose injection engine.
 */
public final class HookSpec {
    public static final String TARGET_PACKAGE = "ru.yandex.music";
    public static final String CLONE_TARGET_PACKAGE = "pro.celikom.yandex.nativeclonelab";
    public static final String TARGET_VERSION = "2026.10.3 #170gpr";
    public static final long TARGET_VERSION_CODE = 24026531L;
    public static final String OBFUSCATED_CONVERTER = "sw7";
    public static final String FILE_DTO =
            "com.yandex.music.shared.player.content.remote.fileinfo.FileInfoDto";
    public static final String OLD_FILE_DTO =
            "com.yandex.music.shared.player.content.remote.fileinfo.OldGetFileInfoDto";

    private HookSpec() {}
    // Exact signed DEX interface Lemb;->t(Ldmb;)V and remove()V, factory
    // Lkvs;->A(Lzcb;Lgmb;)Lemb;. Source class names are intentionally pinned;
    // do not hook approximate/overloaded methods or infer active decoder.
    public static final String[] SOURCE_IMPLEMENTORS={
            "alt","chg","ero","ocv","ojz","t67","t6f","xq7"
    };
    public static Method findSourceFactory(ClassLoader loader)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> holder=Class.forName("kvs",false,loader);
        Class<?> first=Class.forName("zcb",false,loader);
        Class<?> second=Class.forName("gmb",false,loader);
        Class<?> result=Class.forName("emb",false,loader);
        for(Method method:holder.getDeclaredMethods()) {
            if("A".equals(method.getName())
                    && !Modifier.isAbstract(method.getModifiers())
                    && method.getReturnType()==result
                    && method.getParameterCount()==2
                    && method.getParameterTypes()[0]==first
                    && method.getParameterTypes()[1]==second) return method;
        }
        throw new NoSuchMethodException("EXACT_LEMB_FACTORY_UNAVAILABLE");
    }

    public static Method findSourceLifecycle(ClassLoader loader,String implementor,
                                             String operation)
            throws ClassNotFoundException, NoSuchMethodException {
        boolean pinned=false;
        for(String name:SOURCE_IMPLEMENTORS)if(name.equals(implementor))pinned=true;
        if(!pinned || (!"t".equals(operation)&&!"remove".equals(operation)))
            throw new NoSuchMethodException("NOT_A_PINNED_LEMB_OPERATION");
        Class<?> contract=Class.forName("emb",false,loader);
        Class<?> holder=Class.forName(implementor,false,loader);
        if(!contract.isAssignableFrom(holder))
            throw new NoSuchMethodException("NOT_AN_EXACT_LEMB_IMPLEMENTOR");
        Class<?> parameter="t".equals(operation)
                ?Class.forName("dmb",false,loader):null;
        // Signed #170gpr: alt, ojz and t6f inherit BOTH methods from mir.
        // Declared-method-only lookup silently skipped 6 out of 16 expected
        // class/operation pairs. Walk strictly the concrete superclass
        // chain. Do not follow arbitrary interfaces or method name matches.
        for(Class<?> current=holder;
                current!=null && current!=Object.class;
                current=current.getSuperclass()) {
            Method selected=null;
            for(Method method:current.getDeclaredMethods()) {
                if(!method.getName().equals(operation)
                        ||Modifier.isStatic(method.getModifiers())
                        ||Modifier.isAbstract(method.getModifiers())
                        ||method.getReturnType()!=void.class
                        ||method.getParameterCount()!=(parameter==null?0:1)
                        ||(parameter!=null&&method.getParameterTypes()[0]!=parameter))
                    continue;
                if(selected!=null)
                    throw new NoSuchMethodException("AMBIGUOUS_LEMB_LIFECYCLE");
                selected=method;
            }
            if(selected!=null)return selected;
        }
        throw new NoSuchMethodException("EXACT_LEMB_LIFECYCLE_UNAVAILABLE");
    }


    /**
     * Exact typed Lero -> Lmb4 field. Never reflect into URI/DataSpec,
     * track metadata, credentials or other arbitrary fields.
     */
    public static Field findLeroReaderField(ClassLoader loader)
            throws ClassNotFoundException, NoSuchFieldException {
        Class<?> source=Class.forName("ero",false,loader);
        Class<?> reader=Class.forName("mb4",false,loader);
        Field found=null;
        for(Field field:source.getDeclaredFields()) {
            if(field.getType()!=reader||Modifier.isStatic(field.getModifiers()))
                continue;
            if(found!=null)throw new NoSuchFieldException("MULTIPLE_LERO_READER_FIELDS");
            found=field;
        }
        if(found==null)throw new NoSuchFieldException("EXACT_LERO_READER_FIELD_MISSING");
        found.setAccessible(true);
        return found;
    }

    /** Signed Lmb4.a():void, exact reader execution. */
    public static Method findReaderExecution(ClassLoader loader)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> holder=Class.forName("mb4",false,loader);
        Method method=holder.getDeclaredMethod("a");
        if(Modifier.isStatic(method.getModifiers())
                ||Modifier.isAbstract(method.getModifiers())
                ||method.getReturnType()!=void.class
                ||method.getParameterCount()!=0)
            throw new NoSuchMethodException("EXACT_LMB4_A_UNAVAILABLE");
        return method;
    }

    /**
     * Exact signed Lha4.b(La58):long / read(byte[],int,int):int /
     * close():void. Reflection checks SHAPE ONLY. No DataSpec is read.
     */
    public static Method findReaderSourceMethod(ClassLoader loader,String operation)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> holder=Class.forName("ha4",false,loader);
        Method method;
        switch(operation){
            case "b":
                method=holder.getDeclaredMethod("b",Class.forName("a58",false,loader));
                if(method.getReturnType()!=long.class)throw new NoSuchMethodException(
                        "EXACT_HA4_OPEN_RETURN_MISMATCH");
                break;
            case "read":
                method=holder.getDeclaredMethod("read",byte[].class,int.class,int.class);
                if(method.getReturnType()!=int.class)throw new NoSuchMethodException(
                        "EXACT_HA4_READ_RETURN_MISMATCH");
                break;
            case "close":
                method=holder.getDeclaredMethod("close");
                if(method.getReturnType()!=void.class)throw new NoSuchMethodException(
                        "EXACT_HA4_CLOSE_RETURN_MISMATCH");
                break;
            default:throw new NoSuchMethodException("UNKNOWN_HA4_OPERATION");
        }
        if(Modifier.isStatic(method.getModifiers())
                ||Modifier.isAbstract(method.getModifiers()))
            throw new NoSuchMethodException("NONINSTANCE_HA4_OPERATION");
        return method;
    }

    /**
     * Lero has two distinct signed source-construction paths:
     * (wzi,ga4) and (wzi,ga4,one reference argument). The long constructor
     * can be reached directly from Locv.i0 without returning from Lkvs.A;
     * observing that factory alone therefore misses possible Lero sources.
     *
     * This is ONLY an object identity witness, never a selected player proof.
     * Reflection never invokes either constructor and never reads its params.
     * Fail closed on any signature drift or ambiguity.
     */
    public static Constructor<?>[] findLeroConstructors(ClassLoader loader)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> holder=Class.forName("ero",false,loader);
        Class<?> wzi=Class.forName("wzi",false,loader);
        Class<?> ga4=Class.forName("ga4",false,loader);
        Constructor<?> shortCtor=null,longCtor=null;
        for(Constructor<?> ctor:holder.getDeclaredConstructors()){
            Class<?>[] types=ctor.getParameterTypes();
            if(types.length<2 || types[0]!=wzi || types[1]!=ga4)continue;
            if(types.length==2){
                if(shortCtor!=null)throw new NoSuchMethodException(
                        "AMBIGUOUS_LERO_SHORT_CTOR");
                shortCtor=ctor;
            }else if(types.length==3
                    &&!types[2].isPrimitive() &&!types[2].isArray()){
                if(longCtor!=null)throw new NoSuchMethodException(
                        "AMBIGUOUS_LERO_LONG_CTOR");
                longCtor=ctor;
            }else throw new NoSuchMethodException("UNEXPECTED_LERO_CTOR_SHAPE");
        }
        if(shortCtor==null || longCtor==null)
            throw new NoSuchMethodException("EXACT_LERO_CTOR_PAIR_UNAVAILABLE");
        return new Constructor<?>[]{shortCtor,longCtor};
    }

    /**
     * Exact publisher-defined ocv.i0():void; this method constructs a direct
     * Lero source on a conditional path. Observation only, never a player
     * selection or a source-swapping entry point.
     */
    public static Method findLocvSourceBuilder(ClassLoader loader)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> owner=Class.forName("ocv",false,loader);
        Method method=owner.getDeclaredMethod("i0");
        if(Modifier.isStatic(method.getModifiers())
                ||Modifier.isAbstract(method.getModifiers())
                ||method.getReturnType()!=void.class
                ||method.getParameterCount()!=0)
            throw new NoSuchMethodException("EXACT_LOCV_I0_UNAVAILABLE");
        return method;
    }

    public static boolean isTargetPackage(String packageName) {
        return TARGET_PACKAGE.equals(packageName) || CLONE_TARGET_PACKAGE.equals(packageName);
    }

    public static boolean isTargetProcess(String processName) {
        return processName != null && (isTargetPackage(processName)
                || processName.startsWith(TARGET_PACKAGE + ":")
                || processName.startsWith(CLONE_TARGET_PACKAGE + ":"));
    }

    public static boolean isApprovedHost(String packageName, String versionName, long versionCode) {
        return isTargetPackage(packageName)
                && TARGET_VERSION.equals(versionName)
                && TARGET_VERSION_CODE == versionCode;
    }

    public static Method findConversion(ClassLoader loader, String name, String firstParameter)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> holder = Class.forName(OBFUSCATED_CONVERTER, false, loader);
        Class<?> input = Class.forName(firstParameter, false, loader);
        Class<?> result = Class.forName("eed", false, loader);
        for (Method method : holder.getDeclaredMethods()) {
            if (method.getName().equals(name)
                    && Modifier.isStatic(method.getModifiers())
                    && method.getReturnType().equals(result)
                    && method.getParameterCount() == 2
                    && method.getParameterTypes()[0].equals(input)
                    && method.getParameterTypes()[1].equals(boolean.class)) {
                return method;
            }
        }
        throw new NoSuchMethodException(
                "No exact native converter found (refusing approximate hook): " + name);
    }
    /**
     * Two structural source-model conversions must resolve in the SAME host
     * classloader before either is hooked. Prefer Xposed PackageReady loader,
     * but tolerate split/classloader timing by retrying the verified host
     * Context loader; never mix types from unrelated loaders.
     */
    public static final class ResolvedPair {
        public final ClassLoader loader;
        public final Method modern;
        public final Method legacy;

        private ResolvedPair(ClassLoader loader, Method modern, Method legacy) {
            this.loader = loader;
            this.modern = modern;
            this.legacy = legacy;
        }
    }

    public static ResolvedPair findConversionPair(ClassLoader preferred, ClassLoader fallback)
            throws ClassNotFoundException, NoSuchMethodException {
        ClassLoader first = preferred != null ? preferred : fallback;
        if (first == null) throw new ClassNotFoundException("NO_NATIVE_HOST_CLASSLOADER");
        try {
            return new ResolvedPair(first,
                    findConversion(first, "y0", FILE_DTO),
                    findConversion(first, "z0", OLD_FILE_DTO));
        } catch (ClassNotFoundException | NoSuchMethodException miss) {
            if (fallback == null || fallback == first) throw miss;
            return new ResolvedPair(fallback,
                    findConversion(fallback, "y0", FILE_DTO),
                    findConversion(fallback, "z0", OLD_FILE_DTO));
        }
    }

    /**
     * Exact downstream model accessor observed in the signed #170gpr DEX:
     * Leed;->a()Ljava/lang/String;. No inference about contents: do not
     * read, persist or log the returned String.
     */
    public static Method findModelStringAccessor(ClassLoader loader)
            throws ClassNotFoundException, NoSuchMethodException {
        Class<?> model=Class.forName("eed", false, loader);
        Method method=model.getDeclaredMethod("a");
        if (Modifier.isStatic(method.getModifiers())
                || method.getParameterCount()!=0
                || !method.getReturnType().equals(String.class))
            throw new NoSuchMethodException("EXACT_MODEL_ACCESSOR_NOT_PRESENT");
        return method;
    }

    /**
     * Version-pinned read-only setter/outer-router/getter contract.
     * Exact signed #170gpr DEX descriptors:
     *   Lyzt.U(Lwzi;)V
     *   Lyzt.y(Lwzi;J)V
     *   Lyzt.M0()Lwzi;
     *   Lal8.c(Lwzi;)Lt9j;
     *
     * The static DEX confirms these method shapes; runtime reflection must
     * still resolve ALL FOUR on a single verified host ClassLoader before
     * any method is hooked. This does not select an active audio child.
     */
    public static final class CurrentSourceContract {
        public final Method setterU, setterY, getterM0, outerRouterC;

        private CurrentSourceContract(Method u,Method y,Method m,Method c) {
            setterU=u;
            setterY=y;
            getterM0=m;
            outerRouterC=c;
        }
    }

    private static Method exactInstanceMethod(Class<?> owner,String name,
            Class<?> expectedReturn,Class<?>... arguments)
            throws NoSuchMethodException {
        Method method=owner.getDeclaredMethod(name,arguments);
        if(Modifier.isStatic(method.getModifiers())
                || Modifier.isAbstract(method.getModifiers())
                || method.getReturnType()!=expectedReturn
                || method.getParameterCount()!=arguments.length) {
            throw new NoSuchMethodException("EXACT_WZI_CONTRACT_MISMATCH:"+name);
        }
        return method;
    }

    public static CurrentSourceContract findCurrentSourceContract(
            ClassLoader loader) throws ClassNotFoundException,NoSuchMethodException {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_WZI_CLASSLOADER_UNAVAILABLE");
        Class<?> player=Class.forName("yzt",false,loader);
        Class<?> sourceRouter=Class.forName("al8",false,loader);
        Class<?> wzi=Class.forName("wzi",false,loader);
        Class<?> t9j=Class.forName("t9j",false,loader);
        return new CurrentSourceContract(
                exactInstanceMethod(player,"U",void.class,wzi),
                exactInstanceMethod(player,"y",void.class,wzi,long.class),
                exactInstanceMethod(player,"M0",wzi),
                exactInstanceMethod(sourceRouter,"c",t9j,wzi));
    }



    /**
     * #170 Lal8 conditional Wzi normalization observed at original methods.
     * Lal8.c compares Nzi, then either forwards its input Wzi unchanged or
     * invokes Wzi.a() -> Ezi followed by Ezi.a() -> fresh Wzi.
     * Gdj.e() returns the child-0 Wzi from the resulting composite.
     *
     * No mutable source/URI/metadata is inspected. These are passive,
     * version-pinned method references, not source-replacement hooks.
     */
    public static final class WziNormalizationContract {
        public final Method toBuilder, buildWzi, compositeWzi,nziEquals;
        public final Field itemNzi;
        private WziNormalizationContract(Method toBuilder,
                Method buildWzi,Method compositeWzi,
                Method nziEquals,Field itemNzi) {
            this.toBuilder=toBuilder;
            this.buildWzi=buildWzi;
            this.compositeWzi=compositeWzi;
            this.nziEquals=nziEquals;
            this.itemNzi=itemNzi;
        }
    }

    public static WziNormalizationContract findWziNormalizationContract(
            ClassLoader loader) throws ClassNotFoundException,NoSuchMethodException {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_WZI_NORMALIZATION_LOADER_MISSING");
        Class<?> wzi=Class.forName("wzi",false,loader);
        Class<?> ezi=Class.forName("ezi",false,loader);
        Class<?> gdj=Class.forName("gdj",false,loader);
        Class<?> nzi=Class.forName("nzi",false,loader);
        Class<?> source=Class.forName("t9j",false,loader);
        if(!source.isAssignableFrom(gdj))
            throw new NoSuchMethodException("GDJ_NOT_NATIVE_MEDIA_SOURCE");
        Field selectedNzi=null;
        for(Field candidate:wzi.getDeclaredFields()) {
            if(Modifier.isStatic(candidate.getModifiers())
                    || candidate.getType()!=nzi)continue;
            if(selectedNzi!=null)throw new NoSuchMethodException(
                    "WZI_NZI_FIELD_NOT_UNIQUE");
            selectedNzi=candidate;
        }
        if(selectedNzi==null)throw new NoSuchMethodException(
                "WZI_NZI_FIELD_MISSING");
        selectedNzi.setAccessible(true);
        return new WziNormalizationContract(
                exactInstanceMethod(wzi,"a",ezi),
                exactInstanceMethod(ezi,"a",wzi),
                exactInstanceMethod(gdj,"e",wzi),
                exactInstanceMethod(nzi,"equals",boolean.class,Object.class),
                selectedNzi);
    }

    /**
     * The returned Lal8.c composite Gdj owns a typed Lt9j[] array:
     * child[0] is the MIME provider source, later sibling sources are
     * independent and MUST NOT be treated as the selected audio child.
     *
     * Reading array identity is passive. This does not claim that Ledj's
     * dynamic TrackGroup/SampleStream selection chooses child 0.
     */
    public static final class CompositeChildContract {
        public final Class<?> compositeClass,childClass;
        public final Field children;
        private CompositeChildContract(Class<?> composite,Class<?> child,
                Field children) {
            compositeClass=composite;
            childClass=child;
            this.children=children;
        }
        /** Exact original Gdj child at the selected INNER index. */
        public Object originalChildAt(Object composite,int index) {
            if(index<0 || index>=sourceChildCount(composite))return null;
            try {
                Object[] items=(Object[])children.get(composite);
                return childClass.isInstance(items[index])?items[index]:null;
            } catch(IllegalAccessException | RuntimeException error) {
                return null;
            }
        }

        public Object exactProviderChildZero(Object source) {
            if(sourceChildCount(source)<1)return null;
            try {
                Object[] items=(Object[])children.get(source);
                return items[0];
            } catch(IllegalAccessException | RuntimeException unavailable) {
                return null;
            }
        }

        public int sourceChildCount(Object source) {
            if(source==null || source.getClass()!=compositeClass)return -1;
            try {
                Object raw=children.get(source);
                if(!(raw instanceof Object[]))return -1;
                Object[] items=(Object[])raw;
                if(items.length<1 || items.length>8)return -1;
                for(Object item:items)
                    if(item==null || !childClass.isInstance(item))return -1;
                return items.length;
            } catch(IllegalAccessException | RuntimeException unavailable) {
                return -1;
            }
        }
    }

    public static CompositeChildContract findCompositeChildContract(
            ClassLoader loader) throws ClassNotFoundException,NoSuchFieldException {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_GDJ_COMPOSITE_LOADER_MISSING");
        Class<?> gdj=Class.forName("gdj",false,loader);
        Class<?> t9j=Class.forName("t9j",false,loader);
        if(!t9j.isAssignableFrom(gdj))
            throw new NoSuchFieldException("GDJ_NOT_NATIVE_SOURCE");
        Field selected=null;
        for(Class<?> type=gdj;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            for(Field candidate:type.getDeclaredFields()) {
                if(Modifier.isStatic(candidate.getModifiers())
                        || candidate.getType()!=java.lang.reflect.Array.newInstance(
                                t9j,0).getClass())continue;
                if(selected!=null)throw new NoSuchFieldException(
                        "GDJ_CHILD_ARRAY_AMBIGUOUS");
                selected=candidate;
            }
        }
        if(selected==null)throw new NoSuchFieldException(
                "GDJ_CHILD_ARRAY_MISSING");
        selected.setAccessible(true);
        return new CompositeChildContract(gdj,t9j,selected);
    }

    /**
     * Original composite Gdj creates an Ledj MediaPeriod, and Ledj.a maps
     * concrete selected SampleStreams to their INNER child indices via its
     * IdentityHashMap. This is NOT the outer Lavn timeline child index.
     *
     * No sample bytes, Track metadata, provider URLs or decoder state.
     */
    public static final class SelectedChildContract {
        public final Method compositeCreatePeriod,periodSelectTracks;
        public final Field streamToChildMap,originalChildPeriods;
        public final Class<?> compositeClass,periodClass;
        private SelectedChildContract(Class<?> composite,Class<?> period,
                Method create,Method select,Field map,Field children) {
            compositeClass=composite;
            periodClass=period;
            compositeCreatePeriod=create;
            periodSelectTracks=select;
            streamToChildMap=map;
            originalChildPeriods=children;
        }

        /**
         * A selected INNER child index only belongs to its exact original
         * Lv1j period when Ledj retains a unique original Lv1j[] array.
         * A runtime mapping alone cannot prove this child period identity.
         */
        public Object exactOriginalChildPeriod(Object compositePeriod,int innerIndex) {
            if(exactPeriod(compositePeriod)==null || originalChildPeriods==null
                    || innerIndex<0 || innerIndex>7)return null;
            try {
                Object[] children=(Object[])originalChildPeriods.get(compositePeriod);
                if(children==null || children.length<1
                        || children.length>8 || innerIndex>=children.length)return null;
                for(Object child:children)
                    if(child==null || !originalChildPeriods.getType()
                            .getComponentType().isInstance(child))return null;
                return children[innerIndex];
            } catch(IllegalAccessException | RuntimeException error) {
                return null;
            }
        }

        public Object exactPeriod(Object period) {
            return period!=null && period.getClass()==periodClass?period:null;
        }

        /** One unique inner child or null. No inference from stream index. */
        /**
         * Only a SINGLE original selected SampleStream (typical audio-only
         * source) can receive a one-to-one predecoder read witness. Reject
         * multiple non-null streams rather than guessing which is audio.
         */
        public Object uniqueSelectedStream(Object period,Object streams,
                int sourceChildCount) {
            if(uniqueStreamChild(period,streams,sourceChildCount)==null)
                return null;
            Object[] items=(Object[])streams;
            Object chosen=null;
            for(Object item:items) {
                if(item==null)continue;
                if(chosen!=null)return null;
                chosen=item;
            }
            return chosen;
        }

        public Integer uniqueStreamChild(Object period,Object streams,
                int sourceChildCount) {
            if(exactPeriod(period)==null
                    || !(streams instanceof Object[])
                    || sourceChildCount<1 || sourceChildCount>8)return null;
            Object[] items=(Object[])streams;
            if(items.length==0 || items.length>128)return null;
            try {
                Object found=streamToChildMap.get(period);
                if(!(found instanceof java.util.IdentityHashMap<?,?>))
                    return null;
                java.util.IdentityHashMap<?,?> mapping=
                        (java.util.IdentityHashMap<?,?>)found;
                Integer chosen=null;
                for(Object stream:items) {
                    if(stream==null)continue;
                    Object index=mapping.get(stream);
                    if(!(index instanceof Integer))return null;
                    int child=((Integer)index).intValue();
                    if(child<0 || child>=sourceChildCount)return null;
                    if(chosen!=null && chosen.intValue()!=child)return null;
                    chosen=child;
                }
                return chosen;
            } catch(IllegalAccessException | RuntimeException unavailable) {
                return null;
            }
        }
    }

    public static SelectedChildContract findSelectedChildContract(
            ClassLoader loader) throws Exception {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_SELECTED_CHILD_LOADER_MISSING");
        Class<?> gdj=Class.forName("gdj",false,loader);
        Class<?> edj=Class.forName("edj",false,loader);
        Class<?> source=Class.forName("t9j",false,loader);
        Class<?> period=Class.forName("v1j",false,loader);
        Class<?> group=Class.forName("iyc",false,loader);
        Class<?> stream=Class.forName("tuq",false,loader);
        if(!source.isAssignableFrom(gdj) || !period.isAssignableFrom(edj))
            throw new NoSuchMethodException("NOT_PINNED_COMPOSITE_PERIOD");
        Method create=null;
        for(Method method:gdj.getDeclaredMethods()) {
            if(!"o".equals(method.getName())
                    || Modifier.isStatic(method.getModifiers())
                    || Modifier.isAbstract(method.getModifiers())
                    || method.getReturnType()!=period)continue;
            if(create!=null)throw new NoSuchMethodException(
                    "AMBIGUOUS_COMPOSITE_PERIOD_CREATE");
            create=method;
        }
        if(create==null)throw new NoSuchMethodException(
                "COMPOSITE_PERIOD_CREATE_MISSING");
        create.setAccessible(true);
        Method select=edj.getDeclaredMethod("a",
                java.lang.reflect.Array.newInstance(group,0).getClass(),
                boolean[].class,
                java.lang.reflect.Array.newInstance(stream,0).getClass(),
                boolean[].class,long.class);
        if(Modifier.isStatic(select.getModifiers())
                || select.getReturnType()!=long.class)
            throw new NoSuchMethodException("LEDJ_SELECT_TRACKS_SHAPE_MISMATCH");
        select.setAccessible(true);
        Field map=null;
        for(Class<?> type=edj;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            for(Field candidate:type.getDeclaredFields()) {
                if(Modifier.isStatic(candidate.getModifiers())
                        || candidate.getType()!=java.util.IdentityHashMap.class)
                    continue;
                if(map!=null)throw new NoSuchFieldException(
                        "LEDJ_SAMPLE_STREAM_MAP_AMBIGUOUS");
                map=candidate;
            }
        }
        if(map==null)throw new NoSuchFieldException(
                "LEDJ_SAMPLE_STREAM_MAP_MISSING");
        map.setAccessible(true);
        // Some editions may wrap child periods differently. Keep the existing
        // read-only stream witness, but the stricter period join then denies.
        Field children=null;
        Class<?> arrayType=java.lang.reflect.Array.newInstance(period,0).getClass();
        boolean ambiguous=false;
        for(Class<?> type=edj;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            for(Field candidate:type.getDeclaredFields()) {
                if(Modifier.isStatic(candidate.getModifiers())
                        || candidate.getType()!=arrayType)continue;
                if(children!=null)ambiguous=true;
                else children=candidate;
            }
        }
        if(ambiguous)children=null;
        if(children!=null)children.setAccessible(true);
        return new SelectedChildContract(gdj,edj,create,select,map,children);
    }

    /**
     * Pinned #170 SampleStream boundary: T U Q is the exact Stream type
     * used in original Ledj.a's third array parameter. The readData
     * signature returns an Exo read status, not proof of audio rendering.
     * This contract NEVER reads Buffer fields or assumes -4 is non-EOS.
     *
     * If there are multiple candidate methods, decline all observers.
     * The concrete implementation is resolved only on an original
     * post-Ledj.a selected stream; abstract interface methods are not
     * hooked directly.
     */
    public static final class SampleStreamReadContract {
        public final Class<?> streamType;
        public final Method streamRead;
        private SampleStreamReadContract(Class<?> type,Method read) {
            streamType=type;
            streamRead=read;
        }
        public Method exactConcreteRead(Object stream) {
            if(stream==null || !streamType.isInstance(stream))return null;
            Class<?> type=stream.getClass();
            if(type.isInterface() || Modifier.isAbstract(type.getModifiers()))
                return null;
            try {
                Method concrete=type.getMethod(streamRead.getName(),
                        streamRead.getParameterTypes());
                if(Modifier.isStatic(concrete.getModifiers())
                        || Modifier.isAbstract(concrete.getModifiers())
                        || concrete.getReturnType()!=int.class)return null;
                concrete.setAccessible(true);
                return concrete;
            } catch(ReflectiveOperationException | RuntimeException unavailable) {
                return null;
            }
        }
    }

    public static SampleStreamReadContract findSampleStreamReadContract(
            ClassLoader loader) throws Exception {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_SAMPLESTREAM_LOADER_MISSING");
        Class<?> stream=Class.forName("tuq",false,loader);
        if(!stream.isInterface())throw new NoSuchMethodException(
                "SAMPLESTREAM_EXPECTED_INTERFACE");
        Method selected=null;
        for(Method method:stream.getMethods()) {
            Class<?>[] args=method.getParameterTypes();
            if(method.getDeclaringClass()==Object.class
                    || Modifier.isStatic(method.getModifiers())
                    || method.getReturnType()!=int.class
                    || args.length!=3 || args[2]!=int.class
                    || args[0].isPrimitive() || args[1].isPrimitive()
                    || args[0].isArray() || args[1].isArray())continue;
            if(selected!=null)throw new NoSuchMethodException(
                    "SAMPLESTREAM_READDATA_AMBIGUOUS");
            selected=method;
        }
        if(selected==null)throw new NoSuchMethodException(
                "SAMPLESTREAM_READDATA_MISSING");
        return new SampleStreamReadContract(stream,selected);
    }

    /**
     * Pinned original engine-level Lavn window selection. Lxkw.d maps the
     * Lavn-owned int[] to a dynamic child index into Lavn's H5v[] timeline.
     * This index is distinct from Ledj's inner SampleStream child index.
     */
    public static final class OuterTimelineContract {
        public final Method window,childIndex;
        public final Field mapping,childTimelines;
        private OuterTimelineContract(Method window,Method childIndex,
                Field mapping,Field childTimelines) {
            this.window=window;this.childIndex=childIndex;
            this.mapping=mapping;this.childTimelines=childTimelines;
        }
        public Object originalMapping(Object timeline) {
            if(timeline==null || !mapping.getDeclaringClass().isInstance(timeline))
                return null;
            try {
                Object raw=mapping.get(timeline);
                return raw instanceof int[]?raw:null;
            } catch(IllegalAccessException | RuntimeException ignored) {
                return null;
            }
        }
        public int childCount(Object timeline) {
            if(timeline==null ||
                    !childTimelines.getDeclaringClass().isInstance(timeline))
                return -1;
            try {
                Object raw=childTimelines.get(timeline);
                if(!(raw instanceof Object[]))return -1;
                Object[] items=(Object[])raw;
                if(items.length<1 || items.length>128)return -1;
                for(Object item:items)if(item==null)return -1;
                return items.length;
            } catch(IllegalAccessException | RuntimeException ignored) {
                return -1;
            }
        }
    }

    public static OuterTimelineContract findOuterTimelineContract(
            ClassLoader loader) throws Exception {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_LAVN_TIMELINE_LOADER_MISSING");
        Class<?> avn=Class.forName("avn",false,loader);
        Class<?> xkw=Class.forName("xkw",false,loader);
        Class<?> g5v=Class.forName("g5v",false,loader);
        Class<?> h5v=Class.forName("h5v",false,loader);
        Method window=exactInstanceMethod(avn,"m",g5v,
                int.class,g5v,long.class);
        Method childIndex=xkw.getDeclaredMethod("d",
                int[].class,int.class,boolean.class,boolean.class);
        if(!Modifier.isStatic(childIndex.getModifiers())
                || childIndex.getReturnType()!=int.class)
            throw new NoSuchMethodException("EXACT_LXKW_D_INDEX_MISMATCH");
        childIndex.setAccessible(true);
        Field mapping=null,childTimelines=null;
        Class<?> childArray=java.lang.reflect.Array.newInstance(h5v,0).getClass();
        for(Field field:avn.getDeclaredFields()) {
            if(Modifier.isStatic(field.getModifiers()))continue;
            if(field.getType()==int[].class) {
                if(mapping!=null)throw new NoSuchFieldException(
                        "LAVN_MAPPING_AMBIGUOUS");
                mapping=field;
            } else if(field.getType()==childArray) {
                if(childTimelines!=null)throw new NoSuchFieldException(
                        "LAVN_TIMELINES_AMBIGUOUS");
                childTimelines=field;
            }
        }
        if(mapping==null || childTimelines==null)
            throw new NoSuchFieldException("LAVN_TIMELINE_FIELDS_MISSING");
        mapping.setAccessible(true);
        childTimelines.setAccessible(true);
        return new OuterTimelineContract(window,childIndex,
                mapping,childTimelines);
    }

    /**
     * Original Lal8-owned Lkc6 selector=2 creates the Lkg8 wrapper.
     * The current Lkg8 Lm48 delegate is mutable and distinct from its
     * constructor base Lm48 DataSource. Never claim that it is the active
     * selected audio stream merely because its read() returns bytes.
     */
    public static final class NativeKc6ReadContract {
        public final Method factoryCreate,open,read,close;
        public final Field currentDelegate,baseDelegate;
        public final Class<?> factoryClass,sourceClass,sourceInterface;
        private NativeKc6ReadContract(Class<?> factory,Class<?> source,
                Class<?> dataSource,Method create,Method open,Method read,
                Method close,Field current,Field base) {
            factoryClass=factory;sourceClass=source;sourceInterface=dataSource;
            factoryCreate=create;this.open=open;this.read=read;this.close=close;
            currentDelegate=current;baseDelegate=base;
        }

        public Object current(Object source) {
            if(source==null || source.getClass()!=sourceClass)return null;
            try {
                Object result=currentDelegate.get(source);
                return sourceInterface.isInstance(result)?result:null;
            } catch(IllegalAccessException | RuntimeException ignored) {
                return null;
            }
        }

        public Object originalBase(Object source) {
            if(source==null || source.getClass()!=sourceClass)return null;
            try {
                Object result=baseDelegate.get(source);
                return sourceInterface.isInstance(result)?result:null;
            } catch(IllegalAccessException | RuntimeException ignored) {
                return null;
            }
        }
    }

    public static NativeKc6ReadContract findKc6ReadContract(
            ClassLoader loader) throws Exception {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_KC6_LOADER_MISSING");
        Class<?> kc6=Class.forName("kc6",false,loader);
        Class<?> kg8=Class.forName("kg8",false,loader);
        Class<?> factory=Class.forName("e48",false,loader);
        Class<?> source=Class.forName("m48",false,loader);
        Class<?> spec=Class.forName("a58",false,loader);
        if(!factory.isAssignableFrom(kc6) || !source.isAssignableFrom(kg8))
            throw new NoSuchMethodException("KC6_KG8_NOT_NATIVE_SOURCE_TYPES");
        Method create=exactInstanceMethod(kc6,"a",source);
        Method open=exactInstanceMethod(kg8,"b",long.class,spec);
        Method read=kg8.getMethod("read",byte[].class,int.class,int.class);
        Method close=kg8.getMethod("close");
        if(Modifier.isStatic(read.getModifiers())
                || read.getReturnType()!=int.class
                || Modifier.isStatic(close.getModifiers())
                || close.getReturnType()!=void.class)
            throw new NoSuchMethodException("KG8_READ_CLOSE_CONTRACT_MISMATCH");
        read.setAccessible(true);close.setAccessible(true);
        Field current=null,base=null;
        for(Class<?> type=kg8;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            for(Field edge:type.getDeclaredFields()) {
                if(Modifier.isStatic(edge.getModifiers())
                        || edge.getType()!=source)continue;
                if(Modifier.isFinal(edge.getModifiers())) {
                    if(base!=null)throw new NoSuchFieldException(
                            "KG8_BASE_DATASOURCE_AMBIGUOUS");
                    base=edge;
                } else {
                    if(current!=null)throw new NoSuchFieldException(
                            "KG8_CURRENT_DATASOURCE_AMBIGUOUS");
                    current=edge;
                }
            }
        }
        // Do not infer the delegate from an arbitrary field name. The
        // unique final base/nonfinal active shape is a strict hypothesis.
        if(current==null || base==null)
            throw new NoSuchFieldException("KG8_CURRENT_BASE_FIELDS_UNVERIFIED");
        current.setAccessible(true);base.setAccessible(true);
        return new NativeKc6ReadContract(kc6,kg8,source,create,
                open,read,close,current,base);
    }

    /**
     * Exact #170gpr ChromaSync-equivalent Factory/DataSource contract.
     * Lal8.f(Class,Le48) constructs the selected MediaSource.Factory (Q9j)
     * with the shared Le48 DataSource.Factory. The Proxy remains dormant;
     * this contract only resolves and validates the signed method shapes.
     */
    public static final class SourceFactoryContract {
        public final Method mediaSourceFactoryBuilder;
        public final Method createMediaSource;
        public final Method createDataSource;
        public final Method open;
        public final Method read;
        public final Method close;
        public final Method getUri;
        public final Method responseHeaders;
        public final Method addTransferListener;
        public final Class<?> mediaSourceFactoryInterface;
        public final Class<?> dataSourceFactoryInterface;
        public final Class<?> dataSourceInterface;
        public final Class<?> dataSpecClass;
        public final NativeDataSpecRangeReader dataSpecRangeReader;

        /**
         * Resolve the ORIGINAL concrete Q9j.c implementation, not the
         * non-executable interface declaration. A missing or ambiguous
         * implementation is never an inferred source lineage.
         */
        public Method exactConcreteMediaSourceCreate(Object provider) {
            if(provider==null || !mediaSourceFactoryInterface.isInstance(provider))
                return null;
            try {
                Method method=provider.getClass().getMethod(
                        createMediaSource.getName(),
                        createMediaSource.getParameterTypes());
                if(method.getReturnType()!=createMediaSource.getReturnType()
                        || Modifier.isStatic(method.getModifiers())
                        || Modifier.isAbstract(method.getModifiers())
                        || method.getDeclaringClass().isInterface())
                    return null;
                method.setAccessible(true);
                return method;
            } catch(ReflectiveOperationException | RuntimeException missing) {
                return null;
            }
        }

        private SourceFactoryContract(Method builder,Method mediaSource,
                Method createDataSource,Method open,Method read,Method close,
                Method getUri,Method headers,Method transfer,
                Class<?> mediaFactory,Class<?> dataFactory,Class<?> dataSource,
                Class<?> dataSpec,NativeDataSpecRangeReader rangeReader) {
            mediaSourceFactoryBuilder=builder;
            this.createMediaSource=mediaSource;
            this.createDataSource=createDataSource;
            this.open=open;
            this.read=read;
            this.close=close;
            this.getUri=getUri;
            responseHeaders=headers;
            addTransferListener=transfer;
            mediaSourceFactoryInterface=mediaFactory;
            dataSourceFactoryInterface=dataFactory;
            dataSourceInterface=dataSource;
            dataSpecClass=dataSpec;
            dataSpecRangeReader=rangeReader;
        }
    }

    private static Method exactPublicInstanceMethod(Class<?> owner,String name,
            Class<?> expectedReturn,Class<?>... arguments)
            throws NoSuchMethodException {
        Method method=owner.getMethod(name,arguments);
        if(Modifier.isStatic(method.getModifiers())
                || method.getReturnType()!=expectedReturn) {
            throw new NoSuchMethodException("EXACT_PUBLIC_INSTANCE_CONTRACT_MISMATCH:"+name);
        }
        method.setAccessible(true);
        return method;
    }

    public static SourceFactoryContract findSourceFactoryContract(
            ClassLoader loader) throws Exception {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_SOURCE_FACTORY_CLASSLOADER_UNAVAILABLE");
        Class<?> lal8=Class.forName("al8",false,loader);
        Class<?> mediaFactory=Class.forName("q9j",false,loader);
        Class<?> dataFactory=Class.forName("e48",false,loader);
        Class<?> dataSource=Class.forName("m48",false,loader);
        Class<?> dataSpec=Class.forName("a58",false,loader);
        Class<?> mediaItem=Class.forName("wzi",false,loader);
        Class<?> mediaSource=Class.forName("t9j",false,loader);
        Class<?> uri=Class.forName("android.net.Uri",false,loader);
        Class<?> transferListener=Class.forName("cuv",false,loader);
        if(!mediaFactory.isInterface() || !dataFactory.isInterface()
                || !dataSource.isInterface()) {
            throw new NoSuchMethodException("SOURCE_FACTORY_INTERFACES_NOT_INTERFACES");
        }

        Method builder=lal8.getDeclaredMethod("f",Class.class,dataFactory);
        if(!Modifier.isStatic(builder.getModifiers())
                || builder.getReturnType()!=mediaFactory
                || Modifier.isAbstract(builder.getModifiers())) {
            throw new NoSuchMethodException("EXACT_LAL8_FACTORY_BUILDER_MISMATCH");
        }
        builder.setAccessible(true);

        Method createMediaSource=exactPublicInstanceMethod(
                mediaFactory,"c",mediaSource,mediaItem);
        Method createDataSource=exactPublicInstanceMethod(
                dataFactory,"a",dataSource);
        Method open=exactPublicInstanceMethod(
                dataSource,"b",long.class,dataSpec);
        Method read=exactPublicInstanceMethod(
                dataSource,"read",int.class,byte[].class,int.class,int.class);
        Method close=exactPublicInstanceMethod(dataSource,"close",void.class);
        Method getUri=exactPublicInstanceMethod(dataSource,"getUri",uri);
        Method headers=exactPublicInstanceMethod(
                dataSource,"c",Map.class);
        Method transfer=exactPublicInstanceMethod(
                dataSource,"p",void.class,transferListener);

        NativeDataSpecRangeReader rangeReader=
                NativeDataSpecRangeReader.resolve(loader,dataSpec);
        return new SourceFactoryContract(builder,createMediaSource,
                createDataSource,open,read,close,getUri,headers,transfer,
                mediaFactory,dataFactory,dataSource,dataSpec,rangeReader);
    }

    /**
     * Independent queue-side read-only owner contract.
     *
     * Signed #170gpr: Lzaj.f(Lc0n;Lz4j;)V calls C0n.J0(list)
     * and later C0n.U/y(Wzi). Lfxc extends Ls93, which implements Lc0n.
     * Lyzt.M0 reads a concrete Lfxc field. No selected queue ITEM/file is
     * derived from an owner/engine reference match alone.
     */
    public static final class QueueEngineContract {
        public final Method queueCaller;
        public final Field currentEngine;
        // Optional: only if a unique original queue field implements List.
        // Never synthesize a current queue item from an unrelated list.
        public final Field queueListField;
        private final Class<?> mediaItemClass;
        private final Class<?> engineClass;
        private final Field[] verifiedWrapperFields;

        private QueueEngineContract(Method caller,Field engine,
                Field queueListField,Class<?> mediaItemClass,
                Class<?> engineClass,Field[] wrapperFields) {
            queueCaller=caller;
            currentEngine=engine;
            this.queueListField=queueListField;
            this.mediaItemClass=mediaItemClass;
            this.engineClass=engineClass;
            verifiedWrapperFields=wrapperFields;
        }

        /**
         * #170 Zaj.f receives Lc0n; it is NOT guaranteed to be Lfxc.
         * Accept only the actual Lfxc or a bounded exact-reference chain
         * through a signed, version-pinned wrapper class. Never follow
         * arbitrary fields from an unknown receiver or infer from equals().
         *
         * This is a read-only player-type discriminator; the queue Wzi item
         * and decoder-selected source still require separate evidence.
         */
        public Object exactEngineForQueueReceiver(Object receiver) {
            java.util.IdentityHashMap<Object,Boolean> seen=
                    new java.util.IdentityHashMap<>();
            Object current=receiver;
            for(int depth=0;depth<=verifiedWrapperFields.length;depth++) {
                if(current==null || seen.put(current,Boolean.TRUE)!=null)
                    return null;
                if(engineClass.isInstance(current))return current;
                Field edge=null;
                for(Field candidate:verifiedWrapperFields) {
                    if(candidate!=null
                            && candidate.getDeclaringClass()==current.getClass()) {
                        edge=candidate;
                        break;
                    }
                }
                if(edge==null)return null;
                try {current=edge.get(current);}
                catch(IllegalAccessException | RuntimeException unavailable) {
                    return null;
                }
            }
            return null;
        }

        public java.util.List<?> exactQueueItems(Object queue) {
            if(queueListField==null || queue==null
                    || !queueListField.getDeclaringClass().isInstance(queue))
                return null;
            try {
                Object raw=queueListField.get(queue);
                if(!(raw instanceof java.util.List<?>))return null;
                java.util.List<?> items=(java.util.List<?>)raw;
                if(items.isEmpty() || items.size()>256)return null;
                java.util.ArrayList<Object> result=new java.util.ArrayList<>(items.size());
                for(Object item:items) {
                    if(item==null || !mediaItemClass.isInstance(item))return null;
                    result.add(item);
                }
                return result;
            } catch(RuntimeException | IllegalAccessException unavailable) {
                // A changing/unreadable collection gives NO identity proof.
                return null;
            }
        }
    }

    public static QueueEngineContract findQueueEngineContract(
            ClassLoader loader) throws ClassNotFoundException,NoSuchMethodException,
            NoSuchFieldException {
        if(loader==null)throw new ClassNotFoundException(
                "EXACT_QUEUE_CLASSLOADER_UNAVAILABLE");
        Class<?> player=Class.forName("yzt",false,loader);
        Class<?> engine=Class.forName("fxc",false,loader);
        Class<?> base=Class.forName("s93",false,loader);
        Class<?> bridge=Class.forName("c0n",false,loader);
        Class<?> queue=Class.forName("z4j",false,loader);
        Class<?> queueCaller=Class.forName("zaj",false,loader);

        if(!base.isAssignableFrom(engine)
                || !bridge.isAssignableFrom(engine)) {
            throw new NoSuchMethodException("FXC_NOT_EXACT_QUEUE_ENGINE");
        }
        Method f=queueCaller.getDeclaredMethod("f",bridge,queue);
        if(f.getReturnType()!=void.class
                || Modifier.isAbstract(f.getModifiers())
                || f.getParameterCount()!=2) {
            throw new NoSuchMethodException("QUEUE_CALLER_SHAPE_MISMATCH");
        }
        Field found=null;
        for(Field field:player.getDeclaredFields()) {
            if(Modifier.isStatic(field.getModifiers())
                    || field.getType()!=engine)continue;
            if(found!=null) {
                throw new NoSuchFieldException("AMBIGUOUS_LYZT_ENGINE_FIELD");
            }
            found=field;
        }
        if(found==null)throw new NoSuchFieldException(
                "LYZT_ENGINE_FIELD_MISSING");
        found.setAccessible(true);
        Field queueList=null;
        for(Field candidate:queue.getDeclaredFields()) {
            if(Modifier.isStatic(candidate.getModifiers())
                    || !java.util.List.class.isAssignableFrom(candidate.getType()))
                continue;
            if(queueList!=null) {
                queueList=null; // ambiguous shape is never an identity proof
                break;
            }
            queueList=candidate;
        }
        if(queueList!=null)queueList.setAccessible(true);
        // #170 signed wrapper candidates: Liln owns Lc0n delegate and
        // Lwxc owns an ExoPlayer delegate. A structurally UNIQUE typed
        // field may refer to Lfxc. Anything ambiguous/absent is unsupported,
        // never repaired by scanning unknown classes at invocation time.
        Field[] wrappers=new Field[3];
        wrappers[0]=found;
        for(int i=1;i<wrappers.length;i++) {
            final String pinned=i==1?"iln":"wxc";
            try {
                Class<?> wrapper=Class.forName(pinned,false,loader);
                if(!bridge.isAssignableFrom(wrapper))continue;
                Field only=null;
                boolean ambiguous=false;
                for(Field edge:wrapper.getDeclaredFields()) {
                    Class<?> type=edge.getType();
                    if(Modifier.isStatic(edge.getModifiers())
                            || type==Object.class
                            || !type.isAssignableFrom(engine))continue;
                    if(only!=null){ambiguous=true;break;}
                    only=edge;
                }
                if(!ambiguous && only!=null) {
                    only.setAccessible(true);
                    wrappers[i]=only;
                }
            } catch(ClassNotFoundException | RuntimeException unavailable) {
                // Optional wrapper is unusable, not an engine assertion.
            }
        }
        return new QueueEngineContract(f,found,queueList,
                Class.forName("wzi",false,loader),engine,wrappers);
    }

}
