package pro.celikom.a1exitwitness;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
/** Standalone JVM: owner export is independent and never certifies ID-B. */
public final class A1530IdBSessionAuditTest {
    interface Contract {}
    static final class Child implements Contract {}
    static final class Delegate implements Contract { final Contract child; Delegate(Contract c) {child=c;} }
    static final class Nested {final Contract target; Nested(Contract t) {target=t;} }
    static final class Outer {final Object nested; Outer(Object n) {nested=n;} }
    static void check(boolean yes,String why) {if(!yes)throw new AssertionError(why);}
    public static void main(String[] args) throws Exception {
        Object period=new Object(),source=new Object(),selected=new Object();
        Child child=new Child(); Delegate delegate=new Delegate(child);
        Nested nested=new Nested(delegate); Outer outer=new Outer(nested);
        A1530IdBSessionAudit.observeChild(source,5,new Object(),new Object(),selected,new Object(),child,"CHILD_BIRTH_STORED",true);
        A1530IdBSessionAudit.observeSelectedDataSource(period,source,5,new Object(),"PREPARED_PERIOD_STORED");
        A1530IdBSessionAudit.observeSelected(period,source,selected,5,"123456789","123456789",
            "ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE",
            "17","Song","Artist","Album","Song","Artist","Album");
        A1530IdBSessionAudit.observeFactory(period,source,5,nested,child,outer,
            new Object(),new Object(),new Object(),selected,true,false);
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        A1530IdBSessionAudit.writeTo(out);
        String txt=new String(out.toByteArray(),StandardCharsets.UTF_8);
        check(txt.contains("A1_530_IDB_AUDIT_SUMMARY"),"summary");
        check(txt.contains("child_events=1"),"child");
        check(txt.contains("selected_ds_status=PREPARED_PERIOD_STORED"),"source");
        check(txt.contains("selected_title=Song"),"metadata");
        check(txt.contains("typed_equals_child=false"),"no false direct link");
        check(txt.contains("nested_two_hop_child_paths=1"),"inner delegate");
        check(txt.contains("outer_direct_nested_edges=1"),"outer");
        check(txt.contains("metadata_proof=UNATTRIBUTED_UNTIL_FULL_IDB_GATE"),"no metadata proof");
        check(txt.contains("proof=NONE"),"no ID-B admission");
        System.out.println("A1_530_COMPREHENSIVE_IDB_READONLY_JVM_PASS");
    }
}
