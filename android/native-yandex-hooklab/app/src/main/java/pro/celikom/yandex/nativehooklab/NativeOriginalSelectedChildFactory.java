package pro.celikom.yandex.nativehooklab;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Read-only exact original Gdj->selected Ledj INNER child Lnro/Lvus,
 * its stored Le48 Factory and a SAME-factory original Kg8 positive-read
 * candidate. The Factory may be shared by prefetch/background loaders,
 * so this NEVER proves Kg8->SampleStream->decoder and NEVER arms audio.
 */
public final class NativeOriginalSelectedChildFactory {
    private final HookSpec.CompositeChildContract layout;
    private final HookSpec.SelectedChildContract selectedLayout;
    private final Class<?> lnro,lvus,factoryType;
    private final Field lnroFactory,lvusFactory;

    private NativeOriginalSelectedChildFactory(
            HookSpec.CompositeChildContract layout,
            HookSpec.SelectedChildContract selectedLayout,
            Class<?> lnro,Class<?> lvus,Class<?> factoryType,
            Field lnroFactory,Field lvusFactory) {
        this.layout=layout;
        this.selectedLayout=selectedLayout;
        this.lnro=lnro;
        this.lvus=lvus;
        this.factoryType=factoryType;
        this.lnroFactory=lnroFactory;
        this.lvusFactory=lvusFactory;
    }

    public static NativeOriginalSelectedChildFactory resolve(
            ClassLoader originalLoader,
            HookSpec.CompositeChildContract layout,
            HookSpec.SelectedChildContract selectedLayout) throws Exception {
        if(originalLoader==null || layout==null || selectedLayout==null
                || layout.compositeClass!=selectedLayout.compositeClass
                || layout.compositeClass.getClassLoader()!=originalLoader)
            throw new IllegalArgumentException("ORIGINAL_COMPOSITE_LOADER_REQUIRED");
        Class<?> lnro=Class.forName("nro",false,originalLoader);
        Class<?> lvus=Class.forName("vus",false,originalLoader);
        Class<?> factory=Class.forName("e48",false,originalLoader);
        if(!factory.isInterface()
                || !layout.childClass.isAssignableFrom(lnro)
                || !layout.childClass.isAssignableFrom(lvus))
            throw new NoSuchFieldException("ORIGINAL_NATIVE_CHILD_TYPES_MISMATCH");
        return new NativeOriginalSelectedChildFactory(
                layout,selectedLayout,lnro,lvus,
                factory,uniqueFactoryField(lnro,factory),
                uniqueFactoryField(lvus,factory));
    }

    private static Field uniqueFactoryField(
            Class<?> childClass,Class<?> factoryType) throws Exception {
        Field found=null;
        for(Class<?> c=childClass;c!=null && c!=Object.class;
                c=c.getSuperclass()) {
            for(Field f:c.getDeclaredFields()) {
                if(Modifier.isStatic(f.getModifiers())
                        || f.getType()!=factoryType)continue;
                if(found!=null)
                    throw new NoSuchFieldException("CHILD_DATA_FACTORY_AMBIGUOUS");
                found=f;
            }
        }
        if(found==null)
            throw new NoSuchFieldException("CHILD_DATA_FACTORY_MISSING");
        found.setAccessible(true);
        return found;
    }

    /**
     * A factory-scoped CANDIDATE only. Requires unique original selected
     * Gdj/Ledj inner child and original stream readData status, but never
     * assumes same-factory Kg8 belongs to that stream.
     */
    public Object factoryScopedPositiveReadCandidate(
            NativeActiveChildSelectionWitness selected,
            NativeKc6ReadWitness dataSources) {
        if(selected==null || dataSources==null)return null;
        NativeActiveChildSelectionWitness.OriginalChildSelection active=
                selected.uniqueCurrentChildWithReadStatus();
        if(active==null
                || selectedLayout.exactOriginalChildPeriod(
                        active.originalCompositePeriod,active.innerChildIndex)==null)
            return null;
        Object child=layout.originalChildAt(
                active.composite,active.innerChildIndex);
        if(child==null)return null;
        try {
            Field f;
            if(child.getClass()==lnro)f=lnroFactory;
            else if(child.getClass()==lvus)f=lvusFactory;
            else return null;
            Object factory=f.get(child);
            if(!factoryType.isInstance(factory))return null;
            return dataSources.uniqueFactoryScopedPositiveReadCandidate(factory);
        } catch(IllegalAccessException | RuntimeException invalid) {
            return null;
        }
    }
}
