import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import pro.celikom.a1exitwitness.Native120Mode0Ir8ChildBridge;

public final class Native120Mode0Ir8ChildBridgeTest {
    private static int checked;
    private static void yes(boolean value,String what) {
        checked++;
        if(!value)throw new AssertionError(what);
    }
    private static CC2.a factory() {
        return (CC2.a)Proxy.newProxyInstance(CC2.a.class.getClassLoader(),
            new Class<?>[]{CC2.a.class},(p,m,a)->null);
    }
    public static void main(String[] args) {
        final Of6 item=new Of6();
        final CC2.a originalFactory=factory();
        final CC2.a alternateFactory=factory();
        final lC2 chain=new lC2();
        final PF3 platform=new PF3();
        final NP5 report=new NP5();
        final Sr4 audio=new Sr4();
        final Ir8 original=new Ir8(item,originalFactory,chain,platform,
            report,27,audio);
        final ClassLoader loader=Ir8.class.getClassLoader();
        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
            loader,original,item)==
            Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "original Ir8 donor is EXACT signed shape");
        yes("ORIGINAL_IR8_ABI_EXACT_DONOR".equals(
            Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                loader,original,item)),
            "complete original constructor and one-to-one donor field ABI");
        yes("ORIGINAL_IR8_RETURN_NOT_EXACT_CLASS".equals(
            Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                loader,new Object(),item)),
            "foreign mode0 child must never be treated as signed Ir8");
        final Of6 parentOf6=new Of6();
        yes("ORIGINAL_IR8_OF6_REFERENCE_DIFFERENT".equals(
            Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                loader,original,parentOf6)),
            "parent and signed derived Child Of6 must remain distinct");
        yes(Native120Mode0Ir8ChildBridge.originalDerivedOf6OfSignedChild(
                loader,original)==item,
            "read-only signed Ir8 donor retains actual derived Of6, not parent");
        yes(Native120Mode0Ir8ChildBridge.originalDerivedOf6OfSignedChild(
                loader,new Object())==null,
            "foreign child cannot supply a derived Of6");
        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
                loader,original,parentOf6)!=
                Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "derived Of6 reading must not weaken strict replacement guard");
        Ir8 incomplete=new Ir8(item,null,chain,platform,report,27,audio);
        yes("ORIGINAL_IR8_DONOR_FIELD_NULL_1".equals(
            Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                loader,incomplete,item)),
            "null original factory cannot be replaced by an inferred factory");
        yes(Native120Mode0Ir8ChildBridge.originalDerivedOf6OfSignedChild(
                loader,incomplete)==item,
            "read-only derived Of6 remains observable even if original Factory is absent");
        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
                loader,incomplete,item)!=
                Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "missing original Factory still blocks donor approval");
        yes(Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                loader,incomplete,item)==null,
            "missing original Factory cannot be inferred");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                loader,incomplete,item,alternateFactory,()->true).child==incomplete,
            "missing original Factory keeps original child unchanged");
        Ir8 nullableContext=new Ir8(item,originalFactory,null,null,null,27,null);
        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
                loader,nullableContext,item)==
                Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "unique original donor fields remain exact when optional context references are null");
        yes("ORIGINAL_IR8_ABI_EXACT_DONOR".equals(
                Native120Mode0Ir8ChildBridge.inspectOriginalChildAbiReason(
                    loader,nullableContext,item)),
            "null optional context is not confused with missing/ambiguous donor structure");
        Native120Mode0Ir8ChildBridge.Result nullableResult=
            Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                loader,nullableContext,item,alternateFactory,()->true);
        yes(nullableResult.verdict==
                Native120Mode0Ir8ChildBridge.Verdict.REBUILT_EXACT_CHILD,
            "exact donor rebuild preserves legitimate null context values");
        Ir8 nullableUpdated=(Ir8)nullableResult.child;
        yes(nullableUpdated.originalItem==item
                && nullableUpdated.chain==null && nullableUpdated.platform==null
                && nullableUpdated.report==null && nullableUpdated.audio==null
                && nullableUpdated.flags==27,
            "all nullable context fields and original Of6/int are copied exactly");

        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
            loader,original,new Of6())!=
            Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "sibling item is not the selected original donor");
        yes(Native120Mode0Ir8ChildBridge.inspectOriginalChild(
            loader,new Object(),item)!=
            Native120Mode0Ir8ChildBridge.Verdict.OBSERVED_EXACT_DONOR,
            "alien child fails structural check");
        Native120Mode0Ir8ChildBridge.Result valid=
            Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                loader,original,item,alternateFactory,()->true);
        yes(valid.verdict==Native120Mode0Ir8ChildBridge.Verdict.REBUILT_EXACT_CHILD,
            "exact signed-shape mode0 child accepted");
        yes(valid.child instanceof Ir8 && valid.child!=original,
            "new original-class child (not second player)");
        Ir8 updated=(Ir8)valid.child;
        yes(updated.originalItem==item,"same original Of6");
        yes(updated.factory==alternateFactory,"only factory changed");
        yes(updated.chain==chain && updated.platform==platform
            && updated.report==report && updated.audio==audio,
            "all original host dependencies preserved");
        yes(updated.flags==27,"original int field preserved");
        yes(original.factory==originalFactory,"donor stays untouched");
        Ir8.testOverrideNextFactory=originalFactory;
        Native120Mode0Ir8ChildBridge.Result ignoredReplacement=
            Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                loader,original,item,alternateFactory,()->true);
        yes(ignoredReplacement.child==original
                && ignoredReplacement.verdict==
                    Native120Mode0Ir8ChildBridge.Verdict.DENIED_CONSTRUCTOR_FAILURE,
            "constructor ignoring replacement Factory must NOT be returned to host");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,null,()->true).child==original,
            "missing signed Factory fails to original");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,alternateFactory,()->false).child==original,
            "unselected child rejects");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,new Of6(),alternateFactory,()->true).child==original,
            "sibling Of6 cannot borrow selected Factory");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,new Object(),()->true).child==original,
            "non-CC2 Factory rejects");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,new Object(),item,alternateFactory,()->true).child!=null,
            "unrelated donor remains unchanged");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,alternateFactory,()->{throw new RuntimeException();})
            .child==original,"verifier exception preserves original");
        AtomicInteger callCount=new AtomicInteger();
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,alternateFactory,
            ()->callCount.incrementAndGet()<3).child==original,
            "post-construction selection invalidation rejects");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            new ClassLoader(null){},original,item,alternateFactory,()->true)
            .child==original,"alien host class loader rejects");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,null,item,alternateFactory,()->true).child==null,
            "null child is never constructed");
        yes(Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
            loader,original,item,alternateFactory,null).child==original,
            "missing current-source gate denies");
        // Read-only packaged-ABI probe: the real publisher and module must
        // resolve exactly the SAME class objects. The JVM fixture has its
        // keyword aliases rewritten just as the Android module does.
        yes("MODE0_STARTUP_SIGNED_LOADER_SHARED_NO_OWN_CLASS_LOAD".equals(
            Native120Mode0Ir8ChildBridge.inspectPackagedSourceLoaderOnly(loader,loader)),
            "native host startup checks signed class identity without loading own source");
        yes("MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED".equals(
            Native120Mode0Ir8ChildBridge.inspectPackagedSourceAbi(loader,loader)),
            "full own #120 class-backed ABI initializes in same loader");
        ClassLoader missingModuleCc2=new ClassLoader(loader) {
            @Override protected Class<?> loadClass(String name,boolean resolve)
                    throws ClassNotFoundException {
                if("CC2".equals(name))throw new ClassNotFoundException(name);
                return super.loadClass(name,resolve);
            }
        };
        yes("MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_MODULE_CC2".equals(
            Native120Mode0Ir8ChildBridge.inspectPackagedSourceAbi(
                loader,missingModuleCc2)),
            "module cannot resolve host CC2: exact diagnostic, no fallback");
        ClassLoader rejectedOwnDex=new ClassLoader(loader) {
            @Override protected Class<?> loadClass(String name,boolean resolve)
                    throws ClassNotFoundException {
                if("CelikomLocalFB0DataSource120".equals(name))
                    throw new VerifyError("synthetic verifier failure");
                return super.loadClass(name,resolve);
            }
        };
        yes("MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR_AT_OWN_LOCAL_CLASS_LOAD_VERIFY_ERROR"
                .equals(Native120Mode0Ir8ChildBridge.inspectPackagedSourceAbi(
                    loader,rejectedOwnDex)),
            "own class verification failure reports exact boundary and error type");
        System.out.println("NATIVE120_MODE0_IR8_EXACT_CHILD_TESTS="+checked);
    }
}
