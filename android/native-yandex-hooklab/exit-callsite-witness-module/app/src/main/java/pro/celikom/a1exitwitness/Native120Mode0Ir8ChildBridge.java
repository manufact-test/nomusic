package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Exact ChromaSync MODE-0 child-source integration boundary for original
 * publisher-signed Yandex #120.1gpr (2025.10.4).
 *
 * The original LlBb/Ir8 name is intentionally version-pinned; NEVER use
 * this constructor for #170, arbitrary media items or a prefetched child.
 *
 * The genuine #120 DEX proves one public Ir8 ctor:
 * (Of6, CC2$a, lC2, PF3, NP5, int, Sr4).
 * All seven non-Factory constructor arguments have exactly one corresponding
 * Ir8 instance field in the signed original. Read those exact donor fields,
 * instead of constructing fabricated vendor objects or copying competitor code.
 *
 * NO local factory or grant is generated here. The selected, authorized
 * caller must provide a real CC2$a backed by the class-shaped fB0 path only
 * after Track+Album+edition+queue/source and signed asset admission.
 *
 * This class never modifies Yandex code, signatures, packages, accounts,
 * codecs, DRM, or original child fields. If ANY evidence is unavailable,
 * return the ORIGINAL vendor child unchanged.
 */
public final class Native120Mode0Ir8ChildBridge {
    private static final String[] CTOR_TYPES = {
        "Of6", "CC2$a", "lC2", "PF3", "NP5", "int", "Sr4"
    };
    public enum Verdict {
        REBUILT_EXACT_CHILD,
        OBSERVED_EXACT_DONOR,
        DENIED_NO_APPROVAL,
        DENIED_ABI_MISMATCH,
        DENIED_DONOR_UNAVAILABLE,
        DENIED_FACTORY_TYPE,
        DENIED_SELECTION_CHANGED,
        DENIED_CONSTRUCTOR_FAILURE
    }
    public static final class Result {
        public final Object child;
        public final Verdict verdict;
        private Result(Object child,Verdict verdict) {
            this.child=child;
            this.verdict=verdict;
        }
    }

    private Native120Mode0Ir8ChildBridge() { }

    private static Result unchanged(Object original,Verdict reason) {
        return new Result(original,reason);
    }

    /** Exactly one declared instance field of the *exact* signed type. */
    private static Object uniqueField(Object donor,Class<?> expected) throws Exception {
        Field match=null;
        for(Field field:donor.getClass().getDeclaredFields()) {
            if(Modifier.isStatic(field.getModifiers()) || field.getType()!=expected)
                continue;
            if(match!=null)
                throw new IllegalStateException("MODE0_AMBIGUOUS_DONOR_FIELD");
            match=field;
        }
        if(match==null)
            throw new NoSuchFieldException("MODE0_DONOR_FIELD_NOT_FOUND");
        match.setAccessible(true);
        return match.get(donor);
    }

    /**
     * Read-only reason for an original signed-child rejection. BETA76 observed
     * NOT_EXACT at the real mode-0 return; distinguish wrong return class,
     * exact Of6 mismatch, missing constructor, ambiguous/null donor fields.
     * This routine cannot build a child, replace a Factory or select a source.
     * Only bounded category names are exported: never class names or values.
     */
    public static String inspectOriginalChildAbiReason(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6) {
        if(originalHostLoader==null)return "ORIGINAL_IR8_HOST_LOADER_MISSING";
        if(originalChild==null)return "ORIGINAL_IR8_CHILD_NULL";
        if(exactOf6==null)return "ORIGINAL_IR8_OF6_NULL";
        try {
            Class<?> exact=Class.forName("Ir8",false,originalHostLoader);
            if(originalChild.getClass()!=exact)
                return "ORIGINAL_IR8_RETURN_NOT_EXACT_CLASS";
            Class<?>[] types=new Class<?>[CTOR_TYPES.length];
            for(int i=0;i<types.length;i++) {
                types[i]="int".equals(CTOR_TYPES[i])?int.class
                    :Class.forName(CTOR_TYPES[i],false,originalHostLoader);
            }
            if(!types[0].isInstance(exactOf6))
                return "ORIGINAL_IR8_OF6_TYPE_NOT_SIGNED";
            if(!Modifier.isPublic(exact.getConstructor(types).getModifiers()))
                return "ORIGINAL_IR8_CONSTRUCTOR_NOT_PUBLIC";
            for(int i=0;i<types.length;i++) {
                Object value;
                try {
                    value=uniqueField(originalChild,types[i]);
                } catch(NoSuchFieldException missing) {
                    return "ORIGINAL_IR8_DONOR_FIELD_MISSING_"+i;
                } catch(IllegalStateException ambiguous) {
                    return "ORIGINAL_IR8_DONOR_FIELD_AMBIGUOUS_"+i;
                }
                // Only the selected Of6 and original Factory are required
                // for a trusted replacement. Other constructor context
                // references may legitimately be null; preserve them exactly.
                if(value==null && i<=1)
                    return "ORIGINAL_IR8_DONOR_FIELD_NULL_"+i;
                if(i==0 && value!=exactOf6)
                    return "ORIGINAL_IR8_OF6_REFERENCE_DIFFERENT";
            }
            return "ORIGINAL_IR8_ABI_EXACT_DONOR";
        } catch(NoSuchMethodException unavailable) {
            return "ORIGINAL_IR8_CONSTRUCTOR_NOT_FOUND";
        } catch(ClassNotFoundException unavailable) {
            return "ORIGINAL_IR8_SIGNED_CLASS_MISSING";
        } catch(LinkageError incompatible) {
            return "ORIGINAL_IR8_SIGNED_LINKAGE_ERROR";
        } catch(Throwable denied) {
            return "ORIGINAL_IR8_INSPECTION_UNAVAILABLE";
        }
    }

    /**
     * Live BETA75 hook observation: confirm the original returned child has
     * the exact signed constructor donor layout. This is strictly structural
     * and cannot authorize a song/source, grant, or mode-0 substitution.
     */
    public static Verdict inspectOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6) {
        if(originalHostLoader==null || originalChild==null || exactOf6==null)
            return Verdict.DENIED_DONOR_UNAVAILABLE;
        try {
            Class<?> exact=Class.forName("Ir8",false,originalHostLoader);
            Class<?>[] types=new Class<?>[CTOR_TYPES.length];
            for(int i=0;i<types.length;i++) {
                types[i]="int".equals(CTOR_TYPES[i])?int.class
                    :Class.forName(CTOR_TYPES[i],false,originalHostLoader);
            }
            if(originalChild.getClass()!=exact || !types[0].isInstance(exactOf6))
                return Verdict.DENIED_ABI_MISMATCH;
            if(!Modifier.isPublic(exact.getConstructor(types).getModifiers()))
                return Verdict.DENIED_ABI_MISMATCH;
            for(int i=0;i<types.length;i++) {
                Object value=uniqueField(originalChild,types[i]);
                if(value==null && i<=1)
                    return Verdict.DENIED_DONOR_UNAVAILABLE;
                if(i==0 && value!=exactOf6)
                    return Verdict.DENIED_DONOR_UNAVAILABLE;
            }
            return Verdict.OBSERVED_EXACT_DONOR; // strictly structural observation
        } catch(ReflectiveOperationException | LinkageError incompatible) {
            return Verdict.DENIED_ABI_MISMATCH;
        } catch(Exception unavailable) {
            return Verdict.DENIED_DONOR_UNAVAILABLE;
        }
    }

    /**
     * Observe the REAL Of6 stored by the original Ir8, independently of
     * the parent Of6 supplied to the original child constructor call.
     *
     * Signed #120 can return a derived Child Of6 distinct from the parent.
     * This method checks the entire genuine Ir8 field/constructor shape and
     * returns only the original object reference. It never picks a selected
     * track, authorizes a source, or builds a replacement child.
     */
    public static Object originalDerivedOf6OfSignedChild(
            ClassLoader originalHostLoader,Object originalChild) {
        if(originalHostLoader==null || originalChild==null)return null;
        try {
            Class<?> exact=Class.forName("Ir8",false,originalHostLoader);
            if(originalChild.getClass()!=exact)return null;
            Class<?>[] types=new Class<?>[CTOR_TYPES.length];
            for(int i=0;i<types.length;i++)
                types[i]="int".equals(CTOR_TYPES[i])?int.class
                    :Class.forName(CTOR_TYPES[i],false,originalHostLoader);
            if(!Modifier.isPublic(exact.getConstructor(types).getModifiers()))
                return null;
            Object childItem=null;
            for(int i=0;i<types.length;i++) {
                Object value=uniqueField(originalChild,types[i]);
                // This is a read-only Of6 observation. The original Factory
                // and optional context may be null at this boundary; a null
                // Of6 itself or an absent/ambiguous field still rejects.
                if(value==null && i==0)return null;
                if(i==0)childItem=value;
            }
            return childItem;
        } catch(Exception | LinkageError unavailable) {
            // The signed donor reflection helper declares Exception; reject
            // any missing/ambiguous/inaccessible field, never borrow a parent.
            return null;
        }
    }

    /**
     * Return ONLY the exact original Ir8-owned CC2$a Factory. This binds
     * ChromaSync mode0 to the Factory the original signed host would use;
     * never select a global/latest Factory or a player prefetch sibling.
     */
    public static Object originalFactoryOfExactChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6) {
        if(inspectOriginalChild(originalHostLoader,originalChild,exactOf6)
                !=Verdict.OBSERVED_EXACT_DONOR)return null;
        try {
            Class<?> type=Class.forName("CC2$a",false,originalHostLoader);
            Object candidate=uniqueField(originalChild,type);
            return type.isInstance(candidate)?candidate:null;
        } catch(Exception | LinkageError unavailable) {
            return null;
        }
    }

    /**
     * Exercise OWN packaged subclass linkage against the LIVE original #120
     * classes. This goes beyond coordinator reflection with a null Selected:
     * it resolves the real issuer fB0/CC2 types, our subclass, and the OWN
     * keyword-named CC2.if(UC2) compiled method. Read-only and bounded enums.
     * Successful class linkage is NOT source admission or alternate audio.
     */
    /**
     * Runtime linkage failures must identify the exact FIRST failed boundary.
     * Android may turn the initial missing dependency into a cached
     * NoClassDefFoundError on later calls. Never print throwable messages:
     * they can contain runtime file paths, URLs or classloader internals.
     */
    private static String ownAbiFailureType(Throwable failure) {
        if(failure instanceof VerifyError)return "VERIFY_ERROR";
        if(failure instanceof NoClassDefFoundError)return "NO_CLASS_DEF";
        if(failure instanceof ExceptionInInitializerError)return "INIT_ERROR";
        if(failure instanceof NoSuchMethodError)return "NO_SUCH_METHOD";
        if(failure instanceof IllegalAccessError)return "ILLEGAL_ACCESS";
        if(failure instanceof IncompatibleClassChangeError)return "INCOMPATIBLE_CLASS";
        return failure instanceof LinkageError?"OTHER_LINKAGE":"OTHER_ERROR";
    }

    private static String ownAbiFailureCause(Throwable failure) {
        Throwable cause=failure instanceof ExceptionInInitializerError
            ?((ExceptionInInitializerError)failure).getException()
            :failure.getCause();
        if(cause==null || cause==failure)return "";
        if(cause instanceof ClassNotFoundException)return "_CAUSE_CLASS_MISSING";
        if(cause instanceof NoClassDefFoundError)return "_CAUSE_NO_CLASS_DEF";
        if(cause instanceof NoSuchMethodException)return "_CAUSE_NO_SUCH_METHOD";
        if(cause instanceof VerifyError)return "_CAUSE_VERIFY_ERROR";
        if(cause instanceof LinkageError)return "_CAUSE_LINKAGE";
        if(cause instanceof IllegalAccessException)return "_CAUSE_ACCESS";
        return "_CAUSE_OTHER";
    }

    /**
     * Startup-only Class identity probe. It MUST NOT initialize any own
     * classes: doing so before the host attaches its final class loader may
     * poison static initialization for the subsequent selected song.
     * Full initializer/method ABI is checked at the actual mode-0 callback.
     */
    public static String inspectPackagedSourceLoaderOnly(
            ClassLoader originalHostLoader,ClassLoader ownModuleLoader) {
        if(originalHostLoader==null || ownModuleLoader==null)
            return "MODE0_STARTUP_LOADER_MISSING";
        String step="HOST_CC2";
        try {
            Class<?> cc2=Class.forName("CC2",false,originalHostLoader);
            step="HOST_UC2";
            Class<?> spec=Class.forName("UC2",false,originalHostLoader);
            step="HOST_FB0";
            Class<?> base=Class.forName("fB0",false,originalHostLoader);
            step="HOST_FACTORY";
            Class<?> factory=Class.forName("CC2$a",false,originalHostLoader);
            step="MODULE_CC2";
            if(Class.forName("CC2",false,ownModuleLoader)!=cc2)
                return "MODE0_STARTUP_SPLIT_CC2";
            step="MODULE_UC2";
            if(Class.forName("UC2",false,ownModuleLoader)!=spec)
                return "MODE0_STARTUP_SPLIT_UC2";
            step="MODULE_FB0";
            if(Class.forName("fB0",false,ownModuleLoader)!=base)
                return "MODE0_STARTUP_SPLIT_FB0";
            step="MODULE_FACTORY";
            if(Class.forName("CC2$a",false,ownModuleLoader)!=factory)
                return "MODE0_STARTUP_SPLIT_FACTORY";
            // No OWN class loading here. Even initialize=false may force
            // Android verifier linkage and cache a failed class before the
            // genuine playback callback. Final DEX presence is checked by
            // CI; full runtime linkage stays at real original mode-0.
            return "MODE0_STARTUP_SIGNED_LOADER_SHARED_NO_OWN_CLASS_LOAD";
        } catch(ClassNotFoundException missing) {
            return "MODE0_STARTUP_CLASS_MISSING_AT_"+step;
        } catch(LinkageError incompatible) {
            return "MODE0_STARTUP_LINKAGE_ERROR_AT_"+step+"_"
                +ownAbiFailureType(incompatible)+ownAbiFailureCause(incompatible);
        } catch(Throwable denied) {
            return "MODE0_STARTUP_CHECK_UNAVAILABLE_AT_"+step;
        }
    }

    public static String inspectPackagedSourceAbi(
            ClassLoader originalHostLoader,ClassLoader ownModuleLoader) {
        if(originalHostLoader==null || ownModuleLoader==null)
            return "MODE0_ABI_LOADER_MISSING";
        String step="HOST_CC2";
        try {
            Class<?> cc2=Class.forName("CC2",false,originalHostLoader);
            step="HOST_UC2";
            Class<?> spec=Class.forName("UC2",false,originalHostLoader);
            step="HOST_FB0";
            Class<?> base=Class.forName("fB0",false,originalHostLoader);
            step="HOST_CC2_FACTORY";
            Class<?> signedFactory=Class.forName("CC2$a",false,originalHostLoader);

            // A compiled CELIKOM class cannot implement the publisher ABI
            // when its module loader resolves a DIFFERENT copy of CC2/UC2
            // or cannot see the original fB0 at all. Test Class identity,
            // not matching names, before initializing any own class.
            step="MODULE_CC2";
            Class<?> moduleCc2=Class.forName("CC2",false,ownModuleLoader);
            if(moduleCc2!=cc2)
                return "MODE0_OWN_CLASS_PUBLISHER_SPLIT_LOADER_CC2";
            step="MODULE_UC2";
            Class<?> moduleSpec=Class.forName("UC2",false,ownModuleLoader);
            if(moduleSpec!=spec)
                return "MODE0_OWN_CLASS_PUBLISHER_SPLIT_LOADER_UC2";
            step="MODULE_FB0";
            Class<?> moduleBase=Class.forName("fB0",false,ownModuleLoader);
            if(moduleBase!=base)
                return "MODE0_OWN_CLASS_PUBLISHER_SPLIT_LOADER_FB0";
            step="MODULE_CC2_FACTORY";
            Class<?> moduleFactory=Class.forName("CC2$a",false,ownModuleLoader);
            if(moduleFactory!=signedFactory)
                return "MODE0_OWN_CLASS_PUBLISHER_SPLIT_LOADER_CC2_FACTORY";

            step="OWN_LOCAL_CLASS_LOAD";
            Class<?> own=Class.forName(
                "CelikomLocalFB0DataSource120",false,ownModuleLoader);
            step="OWN_FACTORY_CLASS_LOAD";
            Class<?> ownFactory=Class.forName(
                "CelikomOriginalFB0Factory120",false,ownModuleLoader);
            step="OWN_COORDINATOR_CLASS_LOAD";
            Class<?> ownCoordinator=Class.forName(
                "CelikomMode0SourceFirstChild120",false,ownModuleLoader);
            step="OWN_HIERARCHY";
            if(base.isInterface() || !cc2.isInterface() || !signedFactory.isInterface()
                    || !base.isAssignableFrom(own)
                    || !cc2.isAssignableFrom(own)
                    || ownFactory.isInterface() || ownCoordinator.isInterface())
                return "MODE0_OWN_CLASS_PUBLISHER_HIERARCHY_MISMATCH";

            // Force real static initializer linkage only after all referenced
            // publisher types are confirmed SAME Class objects. No source
            // instances, Factories, opens, listener registration or playback.
            step="OWN_LOCAL_CLASS_INIT";
            Class.forName("CelikomLocalFB0DataSource120",true,ownModuleLoader);
            step="OWN_FACTORY_CLASS_INIT";
            Class.forName("CelikomOriginalFB0Factory120",true,ownModuleLoader);
            step="OWN_COORDINATOR_CLASS_INIT";
            Class.forName("CelikomMode0SourceFirstChild120",true,ownModuleLoader);

            // An inherited interface method does NOT prove that the own
            // classfile's javac keyword aliases were rewritten before D8.
            step="OWN_METHOD_IF";
            if(own.getDeclaredMethod("if",spec).getReturnType()!=long.class)
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            step="OWN_METHOD_READ";
            if(own.getDeclaredMethod("read",byte[].class,int.class,int.class)
                    .getReturnType()!=int.class)
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            step="OWN_METHOD_CLOSE";
            if(own.getDeclaredMethod("close").getReturnType()!=void.class)
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            step="OWN_METHOD_NEW";
            if(own.getDeclaredMethod("new").getReturnType()
                    !=Class.forName("android.net.Uri",false,originalHostLoader))
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            step="OWN_METHOD_FOR";
            if(!java.util.Map.class.isAssignableFrom(
                    own.getDeclaredMethod("for").getReturnType()))
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            return "MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED";
        } catch(NoSuchMethodException missing) {
            return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISSING_AT_"+step;
        } catch(ClassNotFoundException missing) {
            return "MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_"+step;
        } catch(LinkageError incompatible) {
            return "MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR_AT_"+step+"_"
                +ownAbiFailureType(incompatible)+ownAbiFailureCause(incompatible);
        } catch(Throwable denied) {
            return "MODE0_OWN_CLASS_PUBLISHER_CHECK_UNAVAILABLE_AT_"+step+"_"
                +ownAbiFailureType(denied)+ownAbiFailureCause(denied);
        }
    }

    private static boolean sameDonorSnapshot(
            Object donor,Class<?>[] types,Object[] expected,
            Object originalFactorySnapshot) throws Exception {
        for(int i=0;i<types.length;i++) {
            Object current=uniqueField(donor,types[i]);
            if(i==1) {
                if(current!=originalFactorySnapshot)return false;
                continue;
            }
            if(types[i]==int.class) {
                if(!(current instanceof Integer) || !(expected[i] instanceof Integer)
                        || ((Integer)current).intValue()!=((Integer)expected[i]).intValue())
                    return false;
            } else if(current!=expected[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * The original constructor may transform, ignore or replace an argument.
     * Returning a new Ir8 CLASS is NOT proof that the returned child actually
     * owns our exact new Factory or unchanged original context. Inspect all
     * seven signed fields after construction and fail to the donor if any
     * differs (including int value and the new installed Factory).
     */
    private static boolean returnedExactFactoryAndContext(
            Object returned,Class<?>[] types,Object[] constructorArgs)
            throws Exception {
        if(returned==null || constructorArgs==null || types==null
                || types.length!=CTOR_TYPES.length
                || constructorArgs.length!=types.length)return false;
        for(int i=0;i<types.length;i++) {
            Object value=uniqueField(returned,types[i]);
            Object expected=constructorArgs[i];
            if(types[i]==int.class) {
                if(!(value instanceof Integer) || !(expected instanceof Integer)
                        || ((Integer)value).intValue()!=((Integer)expected).intValue())
                    return false;
            } else if(value!=expected) {
                return false;
            }
        }
        return true;
    }

    /**
     * Reconstruct an Ir8 only if the caller has ALREADY verified its selected
     * source and supplied its real issuer-compatible replacement Factory.
     * The donor must be the exact original child returned by lLb.if and the
     * Of6 input must be the SAME object (==), not a queue sibling or preview.
     *
     * This is a conservative mechanical mode0 adapter, not an authorization
     * mechanism. A "true" selected callback does not substitute for the
     * real selected Track+Album+edition+asset proof upstream.
     */
    public static Result replaceExactSelectedChild(
            ClassLoader originalHostLoader,Object originalChild,Object expectedOf6,
            Object approvedReplacementFactory,BooleanSupplier stillCurrent) {
        if(originalChild==null)
            return unchanged(null,Verdict.DENIED_DONOR_UNAVAILABLE);
        if(approvedReplacementFactory==null || expectedOf6==null
                || stillCurrent==null || originalHostLoader==null)
            return unchanged(originalChild,Verdict.DENIED_NO_APPROVAL);
        try {
            if(!stillCurrent.getAsBoolean())
                return unchanged(originalChild,Verdict.DENIED_SELECTION_CHANGED);
        } catch(RuntimeException denial) {
            return unchanged(originalChild,Verdict.DENIED_SELECTION_CHANGED);
        }

        final Class<?>[] types=new Class<?>[CTOR_TYPES.length];
        final Class<?> signedChild;
        final Constructor<?> constructor;
        try {
            signedChild=Class.forName("Ir8",false,originalHostLoader);
            for(int i=0;i<types.length;i++) {
                types[i]="int".equals(CTOR_TYPES[i])?int.class
                    :Class.forName(CTOR_TYPES[i],false,originalHostLoader);
            }
            if(originalChild.getClass()!=signedChild || !types[0].isInstance(expectedOf6))
                return unchanged(originalChild,Verdict.DENIED_ABI_MISMATCH);
            constructor=signedChild.getConstructor(types);
            if(!Modifier.isPublic(constructor.getModifiers()))
                return unchanged(originalChild,Verdict.DENIED_ABI_MISMATCH);
        } catch(ReflectiveOperationException | LinkageError incompatible) {
            return unchanged(originalChild,Verdict.DENIED_ABI_MISMATCH);
        }

        if(!types[1].isInstance(approvedReplacementFactory))
            return unchanged(originalChild,Verdict.DENIED_FACTORY_TYPE);

        final Object[] args=new Object[types.length];
        args[1]=approvedReplacementFactory;
        final Object originalFactorySnapshot;
        try {
            // The original Factory must exist even though only that one field
            // will be replaced. All other fields are copied by exact type and
            // identity; optional null context is preserved, never synthesized.
            originalFactorySnapshot=uniqueField(originalChild,types[1]);
            if(originalFactorySnapshot==null)
                return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
            for(int i=0;i<types.length;i++) {
                if(i==1)continue;
                args[i]=uniqueField(originalChild,types[i]);
                if(args[i]==null && i==0)
                    return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
            }
            if(args[0]!=expectedOf6
                    || !sameDonorSnapshot(originalChild,types,args,
                        originalFactorySnapshot))
                return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
        } catch(Exception unavailable) {
            return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
        }

        try {
            if(!stillCurrent.getAsBoolean())
                return unchanged(originalChild,Verdict.DENIED_SELECTION_CHANGED);
        } catch(RuntimeException denial) {
            return unchanged(originalChild,Verdict.DENIED_SELECTION_CHANGED);
        }
        try {
            Object replacement=constructor.newInstance(args);
            if(replacement==null || replacement.getClass()!=signedChild)
                return unchanged(originalChild,Verdict.DENIED_CONSTRUCTOR_FAILURE);
            // Once the new child has been constructed, the verifier must
            // remain true. If selection changed, return the original child;
            // this method does not start playback or open either DataSource.
            if(!stillCurrent.getAsBoolean())
                return unchanged(originalChild,Verdict.DENIED_SELECTION_CHANGED);
            if(!sameDonorSnapshot(originalChild,types,args,originalFactorySnapshot))
                return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
            if(!returnedExactFactoryAndContext(replacement,types,args))
                return unchanged(originalChild,Verdict.DENIED_CONSTRUCTOR_FAILURE);
            return new Result(replacement,Verdict.REBUILT_EXACT_CHILD);
        } catch(Throwable failure) {
            return unchanged(originalChild,Verdict.DENIED_CONSTRUCTOR_FAILURE);
        }
    }
}
