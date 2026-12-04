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
            for(Class<?> type:types) {
                Object value=uniqueField(originalChild,type);
                if(value==null && type!=int.class)
                    return Verdict.DENIED_DONOR_UNAVAILABLE;
                if(type==types[0] && value!=exactOf6)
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
    public static String inspectPackagedSourceAbi(
            ClassLoader originalHostLoader,ClassLoader ownModuleLoader) {
        if(originalHostLoader==null || ownModuleLoader==null)
            return "MODE0_ABI_LOADER_MISSING";
        try {
            Class<?> cc2=Class.forName("CC2",false,originalHostLoader);
            Class<?> spec=Class.forName("UC2",false,originalHostLoader);
            Class<?> base=Class.forName("fB0",false,originalHostLoader);
            Class<?> signedFactory=Class.forName("CC2$a",false,originalHostLoader);
            // Force ONLY CELIKOM-owned static method-ABI lookups to run.
            // These initializers resolve CC2/fB0 methods but never construct
            // a publisher source, select audio or invoke a DataSpec open.
            // false would incorrectly call an uninitializable class "ready".
            Class<?> own=Class.forName(
                "CelikomLocalFB0DataSource120",true,ownModuleLoader);
            Class<?> ownFactory=Class.forName(
                "CelikomOriginalFB0Factory120",true,ownModuleLoader);
            Class<?> ownCoordinator=Class.forName(
                "CelikomMode0SourceFirstChild120",true,ownModuleLoader);
            if(base.isInterface() || !cc2.isInterface() || !signedFactory.isInterface()
                    || !base.isAssignableFrom(own)
                    || !cc2.isAssignableFrom(own)
                    || ownFactory.isInterface() || ownCoordinator.isInterface())
                return "MODE0_OWN_CLASS_PUBLISHER_HIERARCHY_MISMATCH";
            // getMethod() could silently resolve an abstract CC2 method
            // inherited by the OWN class even when our own bytecode still
            // contains javac-safe aliases (iF/nEw/fOr). Declared methods are
            // required to prove the actual own-APK ABI rewrite succeeded.
            if(own.getDeclaredMethod("if",spec).getReturnType()!=long.class
                    || own.getDeclaredMethod("read",byte[].class,int.class,int.class)
                        .getReturnType()!=int.class
                    || own.getDeclaredMethod("close").getReturnType()!=void.class
                    || own.getDeclaredMethod("new").getReturnType()
                        !=Class.forName("android.net.Uri",false,originalHostLoader)
                    || !java.util.Map.class.isAssignableFrom(
                        own.getDeclaredMethod("for").getReturnType()))
                return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISMATCH";
            // Initializers completed under the actual original/module
            // loaders. No Factory instance, file handle, decoder or audio.
            return "MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED";
        } catch(NoSuchMethodException unavailable) {
            return "MODE0_OWN_CLASS_PUBLISHER_METHOD_MISSING";
        } catch(ClassNotFoundException unavailable) {
            return "MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING";
        } catch(LinkageError incompatible) {
            return "MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR";
        } catch(Throwable denied) {
            return "MODE0_OWN_CLASS_PUBLISHER_CHECK_UNAVAILABLE";
        }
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
        try {
            // All fields are version-verified in real signed #120 DEX; never
            // guess their obfuscated names, re-order, read a parent/sibling,
            // or borrow another selected Track's source.
            for(int i=0;i<types.length;i++) {
                if(i==1)continue;
                args[i]=uniqueField(originalChild,types[i]);
                if(args[i]==null && i!=5)
                    return unchanged(originalChild,Verdict.DENIED_DONOR_UNAVAILABLE);
            }
            if(args[0]!=expectedOf6)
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
            return new Result(replacement,Verdict.REBUILT_EXACT_CHILD);
        } catch(Throwable failure) {
            return unchanged(originalChild,Verdict.DENIED_CONSTRUCTOR_FAILURE);
        }
    }
}
