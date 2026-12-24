package pro.celikom.a1exitwitness;
public final class NativeExoFactoryProductWitnessTest {
    private interface Contract {}
    private static final class Factory implements Contract {}
    private static final class One {final Contract field; One(Contract value){field=value;}}
    private static final class None {final Object field; None(Object value){field=value;}}
    private static final class Two {
        final Contract first,second;
        Two(Contract a,Contract b){first=a;second=b;}
    }
    private static void v(boolean pass,String what){if(!pass)throw new AssertionError(what);}
    private static String probe(Object owner,Object expected){
        return NativeExoFactoryProductWitness.diagnoseUniqueTypedInstanceReference(
            owner,expected,Contract.class);
    }
    public static void main(String[] args) {
        Factory exact=new Factory();
        v("EXACT_TYPED_REF_BUT_ORIGINAL_GATE_REJECTED".equals(
            probe(new One(exact),exact)),"exact");
        v(NativeExoFactoryProductWitness.uniquelyReferencesTypedInstanceField(
            new One(exact),exact,Contract.class),"unchanged gate exact");
        v("INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE".equals(
            probe(new One(new Factory()),exact)),"wrong instance");
        v("INTERFACE_TYPED_FIELD_NULL".equals(probe(new One(null),exact)),"null");
        v("NO_INTERFACE_TYPED_FIELD".equals(probe(new None(exact),exact)),"absent");
        v("MULTIPLE_INTERFACE_TYPED_FIELDS".equals(
            probe(new Two(exact,new Factory()),exact)),"ambiguous");
        v("TYPED_REFERENCE_INPUT_INVALID".equals(probe(null,exact)),"null owner");
        v(!NativeExoFactoryProductWitness.uniquelyReferencesOriginalChildFactory(
            new One(exact),exact),"pinned vendor only");
        v("PINNED_NESTED_OWNER_CLASS_UNAVAILABLE".equals(
            NativeExoFactoryProductWitness.diagnoseOriginalChildFactoryReference(
                new One(exact),exact)),"no invented vendor owner");
        System.out.println("A1-525 read-only factory probe JVM PASS");
    }
}
