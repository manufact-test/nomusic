package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Resolves the exact zero-argument product method on the factory instance
 * returned by the signed original Exo descriptor factory. The caller hooks
 * this method only after the factory instance has been linked to that exact
 * descriptor. Ambiguous or absent methods are rejected.
 */
final class NativeExoFactoryProductWitness {
    static final class Resolution {
        final Method method;
        final int candidateCount;

        Resolution(Method method, int candidateCount) {
            this.method = method;
            this.candidateCount = candidateCount;
        }
    }

    private NativeExoFactoryProductWitness() { }

    static final class DataSourceMethods {
        final Method open;
        final Method read;
        final Method close;
        DataSourceMethods(Method open,Method read,Method close) {
            this.open=open;this.read=read;this.close=close;
        }
    }

    /**
     * Resolve the exact open/read/close implementation of one object returned
     * by the signed nested Factory. The object must implement the publisher
     * DataSource interface, and every method must be uniquely derived from
     * that interface's own method signatures.
     */
    static DataSourceMethods resolveDataSourceMethods(
            Object source,Class<?> sourceInterface,Class<?> dataSpecType) {
        if(source==null || sourceInterface==null || dataSpecType==null
                || !sourceInterface.isInterface()
                || !sourceInterface.isInstance(source))return null;
        Method openContract=uniqueInterfaceMethod(sourceInterface,null,
            new Class<?>[]{dataSpecType},long.class);
        Method readContract=uniqueInterfaceMethod(sourceInterface,null,
            new Class<?>[]{byte[].class,int.class,int.class},int.class);
        Method closeContract=uniqueInterfaceMethod(sourceInterface,"close",
            new Class<?>[0],void.class);
        if(openContract==null || readContract==null || closeContract==null)
            return null;
        Method open=findImplementationMethod(source.getClass(),openContract);
        Method read=findImplementationMethod(source.getClass(),readContract);
        Method close=findImplementationMethod(source.getClass(),closeContract);
        if(open==null || read==null || close==null)return null;
        return new DataSourceMethods(open,read,close);
    }

    private static Method uniqueInterfaceMethod(Class<?> root,String requiredName,
            Class<?>[] parameters,Class<?> returnType) {
        Map<String,Method> matches=new LinkedHashMap<>();
        collectInterfaceMethods(root,requiredName,parameters,returnType,
            matches,new HashSet<Class<?>>());
        return matches.size()==1?matches.values().iterator().next():null;
    }

    private static void collectInterfaceMethods(Class<?> type,String requiredName,
            Class<?>[] parameters,Class<?> returnType,Map<String,Method> matches,
            Set<Class<?>> visited) {
        if(type==null || !visited.add(type))return;
        for(Method method:type.getDeclaredMethods()) {
            if(Modifier.isStatic(method.getModifiers()) || method.isBridge()
                    || method.isSynthetic() || method.getReturnType()!=returnType
                    || !java.util.Arrays.equals(method.getParameterTypes(),parameters)
                    || (requiredName!=null && !requiredName.equals(method.getName())))
                continue;
            String key=method.getName()+"#"+method.getReturnType().getName()
                +"#"+java.util.Arrays.toString(method.getParameterTypes());
            Method prior=matches.get(key);
            if(prior==null || prior.getDeclaringClass()
                    .isAssignableFrom(method.getDeclaringClass()))
                matches.put(key,method);
        }
        for(Class<?> parent:type.getInterfaces())
            collectInterfaceMethods(parent,requiredName,parameters,returnType,
                matches,visited);
    }

    private static Method findImplementationMethod(Class<?> actualClass,
            Method contract) {
        for(Class<?> type=actualClass;type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            Method found=null;
            for(Method method:type.getDeclaredMethods()) {
                int modifiers=method.getModifiers();
                if(!method.getName().equals(contract.getName())
                        || method.getReturnType()!=contract.getReturnType()
                        || !java.util.Arrays.equals(method.getParameterTypes(),
                            contract.getParameterTypes())
                        || Modifier.isStatic(modifiers) || Modifier.isAbstract(modifiers)
                        || method.isBridge() || method.isSynthetic())continue;
                if(found!=null)return null;
                found=method;
            }
            if(found!=null)return found;
        }
        return null;
    }


    static Resolution resolve(Object factory, Class<?> sourceType,
            Class<?>... sourceContracts) {
        if (factory == null || sourceType == null)
            return new Resolution(null, 0);
        Map<String, Method> candidates = new LinkedHashMap<>();
        for (Class<?> type = factory.getClass(); type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods())
                addCandidate(candidates, method, sourceType, sourceContracts);
        }
        collectDefaultInterfaceMethods(factory.getClass(), sourceType,
            sourceContracts, candidates, new HashSet<Class<?>>());
        if (candidates.size() != 1)
            return new Resolution(null, candidates.size());
        return new Resolution(candidates.values().iterator().next(), 1);
    }

    private static void collectDefaultInterfaceMethods(Class<?> type,
            Class<?> sourceType, Class<?>[] sourceContracts,
            Map<String, Method> candidates, Set<Class<?>> visited) {
        if (type == null) return;
        for (Class<?> iface : type.getInterfaces()) {
            if (!visited.add(iface)) continue;
            for (Method method : iface.getDeclaredMethods()) {
                if (!Modifier.isAbstract(method.getModifiers()))
                    addCandidate(candidates, method, sourceType, sourceContracts);
            }
            collectDefaultInterfaceMethods(iface, sourceType, sourceContracts,
                candidates, visited);
        }
        collectDefaultInterfaceMethods(type.getSuperclass(), sourceType,
            sourceContracts, candidates, visited);
    }

    private static void addCandidate(Map<String, Method> candidates,
            Method method, Class<?> sourceType, Class<?>[] sourceContracts) {
        int modifiers = method.getModifiers();
        if (method.getParameterTypes().length != 0
                || Modifier.isStatic(modifiers)
                || Modifier.isAbstract(modifiers)
                || method.isBridge() || method.isSynthetic()
                || !isAllowedSourceReturn(method.getReturnType(), sourceType,
                    sourceContracts))
            return;
        String key = method.getName() + "()";
        Method prior = candidates.get(key);
        if (prior == null || prior.getDeclaringClass()
                .isAssignableFrom(method.getDeclaringClass()))
            candidates.put(key, method);
    }

    private static boolean isAllowedSourceReturn(Class<?> returnType,
            Class<?> sourceType, Class<?>[] sourceContracts) {
        if (sourceType.isAssignableFrom(returnType)) return true;
        if (returnType == Object.class || !returnType.isAssignableFrom(sourceType))
            return false;
        for (Class<?> contract : sourceContracts) {
            if (contract != null && contract.isAssignableFrom(returnType))
                return true;
        }
        return false;
    }

    /**
     * A signed original c.for result is an obfuscated wrapper, not a direct
     * DataSource factory. Inspect only bounded Java fields; never call vendor
     * methods. "References" deliberately includes ambiguous paths so a
     * second outer factory cannot be ignored when enforcing unique ownership.
     */
    static boolean referencesNestedFactory(Object outer,Object nested) {
        int matches=nestedFactoryReferenceCount(outer,nested);
        return matches!=0; // unknown reflection shape is fail-closed as "may reference"
    }

    static boolean uniquelyReferencesNestedFactory(Object outer,Object nested) {
        return nestedFactoryReferenceCount(outer,nested)==1;
    }

    private static int nestedFactoryReferenceCount(Object outer,Object nested) {
        if(outer==null || nested==null || outer==nested)return 0;
        ClassLoader loader=nested.getClass().getClassLoader();
        if(loader==null || outer.getClass().getClassLoader()!=loader)return 0;
        ArrayList<Object> first=new ArrayList<>();
        if(!collectReferences(outer,loader,first))return -1;
        int matches=0;
        for(Object child:first) {
            if(child==nested)matches++;
            if(child==null || child==outer || child==nested
                    || child.getClass().getClassLoader()!=loader)continue;
            ArrayList<Object> second=new ArrayList<>();
            if(!collectReferences(child,loader,second))return -1;
            for(Object grandchild:second)if(grandchild==nested)matches++;
            if(matches>1)return matches;
        }
        return matches;
    }


    /**
     * Exact typed-field identity proof for a wrapper around the original
     * publisher Factory. The field type must be the same loaded interface,
     * and exactly one non-static, non-synthetic instance field may match.
     */
    static boolean uniquelyReferencesTypedInstanceField(
            Object owner,Object expected,Class<?> fieldType) {
        if(owner==null || expected==null || fieldType==null || owner==expected)
            return false;
        ClassLoader loader=owner.getClass().getClassLoader();
        if(loader==null || expected.getClass().getClassLoader()!=loader
                || fieldType.getClassLoader()!=loader)
            return false;
        Field match=null;
        int matches=0;
        for(Class<?> type=owner.getClass();type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            if(type.getClassLoader()!=loader)break;
            for(Field field:type.getDeclaredFields()) {
                if(Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                        || field.getType()!=fieldType)continue;
                if(++matches>1)return false;
                match=field;
            }
        }
        if(matches!=1 || match==null)return false;
        try {
            match.setAccessible(true);
            return match.get(owner)==expected;
        } catch(Throwable ignored) {
            return false;
        }
    }

    /**
     * Signed #120 RetryingBalancingDataSource$b is a Factory decorator:
     * it implements CC2$a and owns one declared instance field of that exact
     * interface type. Compare the selected Ir8 Factory with that field by ==.
     * This is not permission to replace or arm the DataSource.
     */
    static boolean uniquelyReferencesOriginalChildFactory(
            Object nestedFactory,Object originalChildFactory) {
        if(nestedFactory==null || originalChildFactory==null)return false;
        ClassLoader loader=nestedFactory.getClass().getClassLoader();
        if(loader==null)return false;
        try {
            Class<?> expectedOwner=Class.forName(
                "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                false,loader);
            Class<?> factoryContract=Class.forName("CC2$a",false,loader);
            return nestedFactory.getClass()==expectedOwner
                && factoryContract.isInstance(originalChildFactory)
                && uniquelyReferencesTypedInstanceField(
                    nestedFactory,originalChildFactory,factoryContract);
        } catch(Throwable ignored) {
            return false;
        }
    }


    // A1-525: read-only classification of why the unchanged ID-B nested
    // factory reference gate rejected. No vendor calls, bytes, IDs or values.
    static String diagnoseOriginalChildFactoryReference(Object nested,Object child) {
        if(nested==null || child==null)return "MISSING_FACTORY_REFERENCE";
        if(nested==child)return "DIRECT_REFERENCE_UNEXPECTED";
        ClassLoader loader=nested.getClass().getClassLoader();
        if(loader==null || child.getClass().getClassLoader()!=loader)
            return "FACTORY_CLASSLOADER_MISMATCH";
        final Class<?> requiredOwner,contract;
        try {
            requiredOwner=Class.forName(
                "com.yandex.music.shared.player.download2.exo.RetryingBalancingDataSource$b",
                false,loader);
        } catch(Throwable ignored) {return "PINNED_NESTED_OWNER_CLASS_UNAVAILABLE";}
        try {
            contract=Class.forName("CC2$a",false,loader);
        } catch(Throwable ignored) {return "PINNED_CHILD_FACTORY_CONTRACT_UNAVAILABLE";}
        if(nested.getClass()!=requiredOwner)return "NESTED_FACTORY_CLASS_NOT_PINNED_OWNER";
        if(!contract.isInstance(child))return "CHILD_FACTORY_NOT_PINNED_CONTRACT";
        return diagnoseUniqueTypedInstanceReference(nested,child,contract);
    }

    // Diagnose the same exact interface-typed, unique, instance-field check.
    // The existing uniquelyReferencesTypedInstanceField gate stays intact.
    static String diagnoseUniqueTypedInstanceReference(
            Object owner,Object expected,Class<?> fieldType) {
        if(owner==null || expected==null || fieldType==null || owner==expected)
            return "TYPED_REFERENCE_INPUT_INVALID";
        ClassLoader loader=owner.getClass().getClassLoader();
        if(loader==null || expected.getClass().getClassLoader()!=loader
                || fieldType.getClassLoader()!=loader)
            return "TYPED_REFERENCE_CLASSLOADER_MISMATCH";
        Field fieldFound=null;
        int matched=0;
        for(Class<?> type=owner.getClass();type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            if(type.getClassLoader()!=loader)break;
            for(Field field:type.getDeclaredFields()) {
                if(Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                        || field.getType()!=fieldType)continue;
                if(++matched>1)return "MULTIPLE_INTERFACE_TYPED_FIELDS";
                fieldFound=field;
            }
        }
        if(fieldFound==null)return "NO_INTERFACE_TYPED_FIELD";
        try {
            fieldFound.setAccessible(true);
            Object value=fieldFound.get(owner);
            return value==null?"INTERFACE_TYPED_FIELD_NULL"
                :value==expected?"EXACT_TYPED_REF_BUT_ORIGINAL_GATE_REJECTED"
                :"INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE";
        } catch(Throwable ignored) {return "INTERFACE_TYPED_FIELD_UNREADABLE";}
    }

    private static boolean collectReferences(Object obj,ClassLoader loader,
            ArrayList<Object> values) {
        int examined=0;
        for(Class<?> type=obj.getClass();type!=null && type!=Object.class;
                type=type.getSuperclass()) {
            if(type.getClassLoader()!=loader)break;
            for(Field field:type.getDeclaredFields()) {
                if(Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                        || field.getType().isPrimitive())continue;
                if(++examined>32)return false;
                try {
                    field.setAccessible(true);
                    Object value=field.get(obj);
                    if(value!=null && value.getClass().getClassLoader()==loader) {
                        if(values.size()>=32)return false;
                        values.add(value);
                    }
                } catch(Throwable ignored) {return false;}
            }
        }
        return true;
    }
}
