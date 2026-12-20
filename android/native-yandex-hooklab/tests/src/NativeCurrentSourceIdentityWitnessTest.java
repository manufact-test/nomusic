import pro.celikom.yandex.nativehooklab.HookSpec;
import pro.celikom.yandex.nativehooklab.NativeCurrentSourceIdentityWitness;
import pro.celikom.yandex.nativehooklab.NativeCurrentSourceIdentityWitness.Scope;
import pro.celikom.yandex.nativehooklab.NativeCurrentSourceIdentityWitness.Snapshot;
import pro.celikom.yandex.nativehooklab.NativeCurrentSourceIdentityWitness.SelectedSourceProof;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;
import pro.celikom.yandex.nativehooklab.NativeActiveChildSelectionWitness;
import pro.celikom.yandex.nativehooklab.NativeOuterTimelineIndexWitness;
import pro.celikom.yandex.nativehooklab.NativeKc6ReadWitness;
import pro.celikom.yandex.nativehooklab.NativeFactorySourceLineageWitness;
import pro.celikom.yandex.nativehooklab.NativeOriginalSelectedChildFactory;

import java.lang.reflect.Method;

// Synthetic exact-host method SHAPES only; NEVER a publisher API substitute.
final class nzi {
    @Override public boolean equals(Object other){return this==other;}
}
final class wzi {
    private final nzi selection=new nzi();
    ezi a(){return new ezi(this);}
}
final class ezi {
    final wzi from;
    ezi(wzi from){this.from=from;}
    wzi a(){return new wzi();}
}
interface t9j {}
// Synthetic signed host shapes: exact Lnro/Lvus-held Le48 object refs.
final class nro implements t9j {
    final e48 factory;
    nro(e48 factory){this.factory=factory;}
}
final class vus implements t9j {
    final e48 factory;
    vus(e48 factory){this.factory=factory;}
}
interface v1j {}
// A synthetic Lnro child-period that holds the exact original Kg8.
final class kro implements v1j {
    final m48 dataSource;
    kro(m48 source){dataSource=source;}
}
final class g5v {}
final class h5v {}
final class xkw {
    static int d(int[] mapping,int index,boolean a,boolean b) {
        return index>=0 && index<mapping.length?mapping[index]:-1;
    }
}
final class avn {
    private final int[] mapping={0,2,1};
    private final h5v[] children={new h5v(),new h5v(),new h5v()};
    g5v m(int index,g5v window,long projection){return window;}
}
final class iyc {}
final class SyntheticFormatHolder {}
final class SyntheticDecoderBuffer {}
interface tuq {
    int a(SyntheticFormatHolder holder,SyntheticDecoderBuffer buffer,int flags);
}
final class SyntheticSelectedStream implements tuq {
    @Override public int a(SyntheticFormatHolder holder,
            SyntheticDecoderBuffer buffer,int flags){return -4;}
}
final class edj implements v1j {
    final v1j[] originalChildPeriods={new v1j(){},new v1j(){},new v1j(){}};
    final java.util.IdentityHashMap<tuq,Integer> selected=new java.util.IdentityHashMap<>();
    long a(iyc[] groups,boolean[] present,tuq[] streams,
            boolean[] resets,long position){return position;}
}
final class gdj implements t9j {
    private final wzi item;
    private final t9j[] children;
    gdj(wzi item){
        this(item,new t9j() {},new t9j() {});
    }
    gdj(wzi item,t9j childOne,t9j childTwo){
        this.item=item;
        this.children=new t9j[]{new t9j() {},childOne,childTwo};
    }
    wzi e(){return item;}
    v1j o(Object id,Object allocator,long position){return new edj();}
}
interface q9j { t9j c(wzi item); }
interface c0n {}
abstract class s93 implements c0n {}
final class fxc extends s93 {}
final class z4j {
    final java.util.List<wzi> items;
    z4j(wzi... items) {this.items=java.util.Arrays.asList(items);}
}
// Synthetic bridge fixture deliberately uses a COMPATIBLE transfer source
// type (m48) to prove the app-private local Proxy mechanics in JVM only.
 // Real signed #170 cuv.a() takes abstract concrete Lg73 instead and
 // CANNOT be admitted by a Proxy implementing only Lm48.
interface cuv {
    void i(m48 source,a58 spec,boolean network);
    void s(m48 source,a58 spec,boolean network);
    void b(m48 source,a58 spec,boolean network,int bytes);
    void e(m48 source,a58 spec,boolean network);
}
interface e48 { m48 a(); }
interface m48 {
    long b(a58 spec) throws java.io.IOException;
    int read(byte[] buffer,int offset,int length) throws java.io.IOException;
    void close() throws java.io.IOException;
    android.net.Uri getUri();
    java.util.Map<?,?> c();
    void p(cuv listener);
}
final class kg8 implements m48 {
    final m48 base=new m48(){
        @Override public long b(a58 spec){return 9;}
        @Override public int read(byte[] out,int offset,int len) {
            if(len==0)return 0;
            out[offset]=42;
            return 1;
        }
        @Override public void close(){}
        @Override public android.net.Uri getUri(){return null;}
        @Override public java.util.Map<?,?> c(){return java.util.Collections.emptyMap();}
        @Override public void p(cuv listener){}
    };
    m48 current;
    @Override public long b(a58 spec) throws java.io.IOException {
        current=base;
        return current.b(spec);
    }
    @Override public int read(byte[] out,int offset,int length) throws java.io.IOException {
        return current==null?-1:current.read(out,offset,length);
    }
    @Override public void close() throws java.io.IOException {if(current!=null)current.close();current=null;}
    @Override public android.net.Uri getUri(){return null;}
    @Override public java.util.Map<?,?> c(){return java.util.Collections.emptyMap();}
    @Override public void p(cuv listener){}
}
final class kc6 implements e48 {
    @Override public m48 a(){return new kg8();}
}
final class a58 {
    private final long uriOffset;
    private final long position;
    private final long length;
    a58(android.net.Uri uri,long uriOffset,int method,byte[] body,
            java.util.Map<?,?> headers,long position,long length,
            String key,int flags) {
        this.uriOffset=uriOffset;
        this.position=position;
        this.length=length;
    }
}
final class zaj {
    static void f(c0n player,z4j queue) {}
}
final class yzt implements c0n {
    private final fxc engine=new fxc();
    void U(wzi item) {}
    void y(wzi item,long startUs) {}
    wzi M0() {return null;}
}
// Signed #170 wrapper TYPES, simulated with exact references, not metadata.
final class iln implements c0n {
    c0n delegate;
    iln(c0n source) {delegate=source;}
}
final class wxc implements c0n {
    s93 delegate;
    wxc(s93 source) {delegate=source;}
}
final class foreignOwner implements c0n {
    final s93 coincidentalEngine;
    foreignOwner(s93 source){coincidentalEngine=source;}
}
final class al8 implements q9j {
    static q9j f(Class<?> factoryClass,e48 dataFactory) {return null;}
    @Override public t9j c(wzi item) {return null;}
}

/** Pure JVM. No Android app, network, player or copyrighted source. */
public final class NativeCurrentSourceIdentityWitnessTest {
    private static int checks;
    private static void yes(boolean condition,String name) {
        checks++;
        if(!condition)throw new AssertionError(name+" (#"+checks+")");
    }
    private static void eq(int expected,int got,String name) {
        yes(expected==got,name+" expected="+expected+" actual="+got);
    }
    private static final class EqualsOnly {
        @Override public boolean equals(Object other) {
            return other instanceof EqualsOnly;
        }
        @Override public int hashCode(){return 1;}
    }
    private static final Object SOURCE=new Object();
    private static final Object PLAYER=new Object();

    private static final Object NZI=new Object();

    private static void directRouter(
            NativeCurrentSourceIdentityWitness witness,Object input) {
        witness.routerStarted(input,NZI);
        witness.nziCompared(new Object(),NZI,true);
    }
    private static void normalizedRouter(
            NativeCurrentSourceIdentityWitness witness,Object input) {
        witness.routerStarted(input,NZI);
        witness.nziCompared(new Object(),NZI,false);
    }

    private static void exactReflectionContract() throws Exception {
        HookSpec.CurrentSourceContract contract=HookSpec.findCurrentSourceContract(
                NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(contract.setterU.equals(yzt.class.getDeclaredMethod("U",wzi.class)),
                "exact signed setter U descriptor");
        yes(contract.setterY.equals(yzt.class.getDeclaredMethod(
                "y",wzi.class,long.class)),"exact signed setter y descriptor");
        yes(contract.getterM0.equals(yzt.class.getDeclaredMethod("M0")),
                "exact signed M0 getter");
        yes(contract.outerRouterC.equals(al8.class.getDeclaredMethod("c",wzi.class)),
                "exact signed router");
        for(Method m:new Method[]{
                contract.setterU,contract.setterY,
                contract.getterM0,contract.outerRouterC}) {
            yes(!java.lang.reflect.Modifier.isStatic(m.getModifiers()),
                    "no static method admitted");
        }
        HookSpec.QueueEngineContract queue=HookSpec.findQueueEngineContract(
                NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(queue.queueCaller.equals(
                zaj.class.getDeclaredMethod("f",c0n.class,z4j.class)),
                "exact Zaj.f queue caller");
        yes(queue.currentEngine.getType()==fxc.class,
                "exact Lyzt.Lfxc engine type");
        wzi first=new wzi(),second=new wzi();
        java.util.List<?> exact=queue.exactQueueItems(new z4j(first,second));
        yes(queue.queueListField!=null && exact!=null && exact.size()==2
                && exact.get(0)==first && exact.get(1)==second,
                "unique original z4j List<Wzi> field returns exact identities");
        HookSpec.WziNormalizationContract normal=
                HookSpec.findWziNormalizationContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(normal.toBuilder.equals(wzi.class.getDeclaredMethod("a")),
                "exact Wzi.a returns Ezi builder");
        yes(normal.buildWzi.equals(ezi.class.getDeclaredMethod("a")),
                "exact Ezi.a returns distinct Wzi");
        yes(normal.compositeWzi.equals(gdj.class.getDeclaredMethod("e")),
                "exact Gdj.e returns child0 Wzi");
        yes(normal.nziEquals.equals(nzi.class.getDeclaredMethod("equals",Object.class)),
                "exact Nzi.equals branch predicate");
        yes(normal.itemNzi.getType()==nzi.class
                && normal.itemNzi.get(new wzi()) instanceof nzi,
                "unique selected Wzi.Nzi original typed field");
        HookSpec.CompositeChildContract childContract=
                HookSpec.findCompositeChildContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        gdj exactComposite=new gdj(new wzi());
        Object originalProviderChild=childContract.exactProviderChildZero(exactComposite);
        yes(originalProviderChild!=null && originalProviderChild instanceof t9j
                && originalProviderChild!=exactComposite
                && childContract.exactProviderChildZero(new Object())==null,
                "Gdj exact typed child0 is neither composite nor another source");
        HookSpec.SelectedChildContract selectedChild=
                HookSpec.findSelectedChildContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(selectedChild.compositeCreatePeriod.equals(
                    gdj.class.getDeclaredMethod("o",Object.class,Object.class,long.class)),
                "exact original Gdj.o creates one V1j period");
        yes(selectedChild.periodSelectTracks.equals(edj.class.getDeclaredMethod(
                    "a",iyc[].class,boolean[].class,tuq[].class,
                    boolean[].class,long.class)),
                "exact Ledj.a selected SampleStream dispatch");
        yes(selectedChild.streamToChildMap.getType()==java.util.IdentityHashMap.class,
                "selected stream index comes from original IdentityHashMap");
        HookSpec.SampleStreamReadContract reads=
                HookSpec.findSampleStreamReadContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(reads.streamRead.equals(tuq.class.getMethod("a",
                        SyntheticFormatHolder.class,SyntheticDecoderBuffer.class,
                        int.class)),
                "T U Q original readData has unique 2-object,int -> int signature");
        yes(reads.exactConcreteRead(new SyntheticSelectedStream()).equals(
                    SyntheticSelectedStream.class.getMethod("a",
                            SyntheticFormatHolder.class,SyntheticDecoderBuffer.class,
                            int.class)),
                "hook must target actual concrete selected Stream, not abstract interface");
        yes(reads.exactConcreteRead(new Object())==null,
                "unselected/unrelated class is never a Stream read callback");
        HookSpec.OuterTimelineContract outer=
                HookSpec.findOuterTimelineContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(outer.window.equals(avn.class.getDeclaredMethod(
                "m",int.class,g5v.class,long.class)),
                "Lavn.m exact original window method");
        yes(outer.childIndex.equals(xkw.class.getDeclaredMethod(
                "d",int[].class,int.class,boolean.class,boolean.class)),
                "Lxkw.d dynamic outer child mapper");
        avn timeline=new avn();
        yes(outer.originalMapping(timeline) instanceof int[]
                && outer.childCount(timeline)==3,
                "original outer mapping and child array resolved without index guesses");
        HookSpec.NativeKc6ReadContract kc6Contract=
                HookSpec.findKc6ReadContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(kc6Contract.factoryCreate.equals(kc6.class.getDeclaredMethod("a")),
                "exact original Kc6.Factory source construction");
        yes(kc6Contract.open.equals(kg8.class.getDeclaredMethod("b",a58.class)),
                "exact original Kg8.open source data spec");
        yes(kc6Contract.read.equals(kg8.class.getMethod(
                    "read",byte[].class,int.class,int.class)),
                "exact original Kg8.read source byte method");
        yes(kc6Contract.baseDelegate.getType()==m48.class
                && kc6Contract.currentDelegate.getType()==m48.class,
                "distinct exact base and mutable Kg8 delegate fields");
        HookSpec.SourceFactoryContract source=
                HookSpec.findSourceFactoryContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(source.mediaSourceFactoryBuilder.equals(
                al8.class.getDeclaredMethod("f",Class.class,e48.class)),
                "exact Lal8.f(Class,Le48) injection point");
        yes(source.createMediaSource.equals(q9j.class.getMethod("c",wzi.class)),
                "exact Q9j.createMediaSource(Wzi)");
        yes(source.createDataSource.equals(e48.class.getMethod("a")),
                "exact Le48.createDataSource()");
        yes(source.open.equals(m48.class.getMethod("b",a58.class)),
                "exact Lm48.open(La58)");
        yes(source.read.equals(m48.class.getMethod(
                "read",byte[].class,int.class,int.class)),
                "exact Lm48.read(byte[],int,int)");
        yes(source.close.equals(m48.class.getMethod("close")),
                "exact Lm48.close()");
        yes(source.dataSpecClass==a58.class,
                "exact La58 DataSpec class");
        yes(source.dataSpecRangeReader!=null,
                "DataSpec position/length adapter resolved");
        NativeProxyDataSourceFactory.Range range=
                source.dataSpecRangeReader.read(new a58(
                        android.net.Uri.parse("https://celikom.invalid/test"),
                        0,1,null,java.util.Collections.emptyMap(),
                        17,31,"test",0));
        yes(range.position==17 && range.length==31,
                "DataSpec adapter reads exact zero-offset position and length");
        try {
            source.dataSpecRangeReader.read(new a58(
                    android.net.Uri.parse("https://celikom.invalid/test"),
                    9,1,null,java.util.Collections.emptyMap(),
                    17,31,"publisher-offset",0));
            throw new AssertionError("original URI offset leaked to local asset");
        } catch(java.io.IOException expected) {
            yes("DATASPEC_ORIGINAL_URI_OFFSET_UNSUPPORTED".equals(
                    expected.getMessage()),
                    "exact #170 DataSpec cannot reuse publisher URI offset");
        }
        Object owner=new yzt();
        Object engine=queue.currentEngine.get(owner);
        yes(engine instanceof fxc && engine instanceof c0n,
                "exact engine implements original queue interface");
    }

    private static void factoryLineageMustBeExactAndRevoked() throws Exception {
        HookSpec.SourceFactoryContract contract=HookSpec.findSourceFactoryContract(
                NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yes(contract.exactConcreteMediaSourceCreate(new al8())!=null,
                "Q9j.c concrete implementation, never abstract interface");
        yes(contract.exactConcreteMediaSourceCreate(new Object())==null,
                "foreign media factory cannot provide a source callback");
        NativeFactorySourceLineageWitness lineage=new NativeFactorySourceLineageWitness();
        NativeCurrentSourceIdentityWitness original=new NativeCurrentSourceIdentityWitness();
        wzi item=new wzi(),other=new wzi();
        fxc engine=new fxc();
        Object player=new Object();
        gdj composite=new gdj(item);
        Object child=HookSpec.findCompositeChildContract(
                NativeCurrentSourceIdentityWitnessTest.class.getClassLoader())
                .exactProviderChildZero(composite);
        e48 factory=new kc6();
        q9j provider=new al8();
        lineage.builderReturned(factory,provider);
        lineage.childCreated(provider,item,child);
        lineage.compositeReturned(composite,child);
        yes(lineage.originalFactoryForSelected(original,null,item,item,
                        composite,child)==null,
                "builder/child identity alone is not selected queue proof");
        Scope scope=original.begin(player,item,engine);
        directRouter(original,item);
        original.routerReturned(item,composite);
        original.finish(scope,true,engine);
        original.compositeItemReturned(composite,item);
        original.currentItemReturned(player,item);
        original.engineObserved(player,engine);
        original.queuePayloadObserved(engine,java.util.List.of(item));
        SelectedSourceProof proof=original.verifiedSelectedSource(
                player,engine,item,item,composite);
        yes(proof!=null && lineage.originalFactoryForSelected(original,proof,
                item,item,composite,child)==factory,
                "same Lal8.f provider Q9j.c item and Gdj child0 owns original Factory");
        yes(lineage.originalFactoryForSelected(original,proof,
                item,other,composite,child)==null,
                "other timeline Wzi must never borrow Factory");
        yes(lineage.originalFactoryForSelected(original,proof,
                item,item,composite,new Object())==null,
                "other child/prefetch must never borrow Factory");
        yes(lineage.originalFactoryForSelected(original,proof,
                other,item,composite,child)==null,
                "neighboring queue item must never borrow Factory");
        NativeFactorySourceLineageWitness foreign=new NativeFactorySourceLineageWitness();
        foreign.builderReturned(new kc6(),new al8());
        foreign.childCreated(new al8(),item,child);
        foreign.compositeReturned(composite,child);
        yes(foreign.originalFactoryForSelected(original,proof,
                item,item,composite,child)==null,
                "unrelated builder return does not authenticate selected source");
        lineage.childCreated(provider,item,child);
        yes(lineage.originalFactoryForSelected(original,proof,
                item,item,composite,child)==null,
                "duplicate exact Factory product is ambiguous and denied");
        NativeFactorySourceLineageWitness clean=new NativeFactorySourceLineageWitness();
        clean.builderReturned(factory,provider);
        clean.childCreated(provider,item,child);
        clean.compositeReturned(composite,child);

        // A long-playing session may observe more than 24 conflicting
        // publisher provider identities. Evicting a live poison entry would
        // silently allow an old/reused provider to relink to wrong audio.
        NativeFactorySourceLineageWitness exhausted=
                new NativeFactorySourceLineageWitness();
        Object[] heldConflicts=new Object[25*3];
        for(int i=0;i<25;i++){
            q9j p=new al8();
            e48 oldFactory=new kc6(),differentFactory=new kc6();
            heldConflicts[i*3]=p;
            heldConflicts[i*3+1]=oldFactory;
            heldConflicts[i*3+2]=differentFactory;
            exhausted.builderReturned(oldFactory,p);
            exhausted.builderReturned(differentFactory,p);
        }
        exhausted.builderReturned(factory,provider);
        exhausted.childCreated(provider,item,child);
        exhausted.compositeReturned(composite,child);
        yes(exhausted.originalFactoryForSelected(original,proof,
                item,item,composite,child)==null,
                "after 25 live conflicting Factories, never evict poison and rearm");

        original.begin(player,other,engine);
        yes(clean.originalFactoryForSelected(original,proof,
                item,item,composite,child)==null,
                "Next invalidates Factory lineage even if old references survive");
    }

    private static void queueReceiverMustResolveOnlyPinnedPlayer() throws Exception {
        HookSpec.QueueEngineContract contract=HookSpec.findQueueEngineContract(
                NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        yzt realPlayer=new yzt(), otherPlayer=new yzt();
        Object original=contract.currentEngine.get(realPlayer);
        Object other=contract.currentEngine.get(otherPlayer);
        yes(original!=other,"two players own distinct exact Lfxc objects");
        yes(contract.exactEngineForQueueReceiver(original)==original,
                "original engine is an accepted queue receiver");
        yes(contract.exactEngineForQueueReceiver(realPlayer)==original,
                "original Lyzt owner unwraps only its pinned Lfxc field");
        iln direct=new iln((c0n)original);
        yes(contract.exactEngineForQueueReceiver(direct)==original,
                "unique Liln C0n delegate can resolve current Exo engine");
        wxc wrapped=new wxc((s93)original);
        yes(contract.exactEngineForQueueReceiver(wrapped)==original,
                "unique Lwxc Exo delegate can resolve current Exo engine");
        iln nested=new iln(wrapped);
        yes(contract.exactEngineForQueueReceiver(nested)==original,
                "a bounded chain of known wrappers preserves Java identity");
        yes(contract.exactEngineForQueueReceiver(otherPlayer)==other,
                "second player's engine never becomes first player's engine");
        yes(contract.exactEngineForQueueReceiver(new foreignOwner((s93)original))==null,
                "unknown C0n implementor cannot borrow a field of engine type");
        yes(contract.exactEngineForQueueReceiver(new Object())==null,
                "arbitrary host object cannot be treated as player owner");
        yes(contract.exactEngineForQueueReceiver(null)==null,
                "null queue owner is always unbound");
        yes(contract.exactEngineForQueueReceiver(new iln(new iln(null)))==null,
                "unbound nested wrapper cannot be promoted");
        iln switched=new iln((c0n)original);
        Object before=contract.exactEngineForQueueReceiver(switched);
        switched.delegate=(c0n)other;
        Object after=contract.exactEngineForQueueReceiver(switched);
        yes(before==original && after==other && before!=after,
                "queue receiver delegate changed during callback: fail closed");

        NativeCurrentSourceIdentityWitness proof=new NativeCurrentSourceIdentityWitness();
        wzi item=new wzi();
        Scope scope=proof.begin(realPlayer,item,original);
        directRouter(proof,item);
        proof.routerReturned(item,SOURCE);
        proof.finish(scope,true,original);
        proof.compositeItemReturned(SOURCE,item);
        proof.currentItemReturned(realPlayer,item);
        proof.engineObserved(realPlayer,original);
        proof.queueCallerObserved(contract.exactEngineForQueueReceiver(nested));
        proof.queueCallerObserved(contract.exactEngineForQueueReceiver(otherPlayer));
        proof.queueCallerObserved(contract.exactEngineForQueueReceiver(
                new foreignOwner((s93)original)));
        Snapshot snap=proof.snapshot();
        eq(1,snap.queueSameEngine,"one concrete matching queue player type");
        eq(1,snap.queueOtherEngine,"other player's queue rejected");
        eq(1,snap.queueUnbound,"unverified c0n wrapper rejected");

        // One queue callback returning from the actual original engine must
        // remain associated with the current exact Wzi, NOT any other item.
        proof.queuePayloadObserved(
                contract.exactEngineForQueueReceiver(nested),
                java.util.List.of(new wzi(),item));
        eq(1,proof.snapshot().queueSelectedExact,
                "wrapped same exact Exo engine and current Wzi prove membership");
        proof.queuePayloadObserved(
                contract.exactEngineForQueueReceiver(otherPlayer),
                java.util.List.of(item));
        eq(1,proof.snapshot().queueSelectedExact,
                "foreign Exo engine cannot claim same Wzi entry");
        proof.queuePayloadObserved(
                contract.exactEngineForQueueReceiver(new foreignOwner((s93)original)),
                java.util.List.of(item));
        eq(1,proof.snapshot().queueSelectedExact,
                "unknown wrapper cannot claim current Wzi");
        proof.queuePayloadObserved(
                contract.exactEngineForQueueReceiver(nested),
                java.util.List.of(new wzi()));
        eq(1,proof.snapshot().queueSelectedExact,
                "adjacent Wzi cannot claim current selection");
        proof.begin(realPlayer,new wzi());
        proof.queuePayloadObserved(
                contract.exactEngineForQueueReceiver(nested),
                java.util.List.of(item));
        eq(1,proof.snapshot().queueSelectedExact,
                "Next invalidates earlier accepted queue owner membership");
    }

    private static void normalCurrentReferenceAndRebuiltWzi() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new EqualsOnly(), rebuilt=new EqualsOnly();
        Object engine=new fxc();
        Scope scope=w.begin(PLAYER,item,engine);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(scope,true,engine);
        w.compositeItemReturned(SOURCE,item);
        w.currentItemReturned(PLAYER,item);
        w.currentItemReturned(PLAYER,rebuilt);
        Snapshot s=w.snapshot();
        eq(1,s.uniqueRouterLinks,"setter nested exactly one router");
        eq(1,s.routerIdentityMatches,"same object not equals");
        eq(1,s.getterSameReference,"M0 original same reference");
        eq(1,s.getterDifferentReference,"M0 rebuilt Wzi has new reference");
        eq(0,s.ambiguous,"no ambiguity");
    }

    private static void equalityMustNeverBeAnIdentityProof() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new EqualsOnly(), equalButOther=new EqualsOnly();
        yes(item.equals(equalButOther),"fixture intentional equals equality");
        Scope scope=w.begin(PLAYER,item);
        directRouter(w,equalButOther);
        w.routerReturned(equalButOther,SOURCE);
        w.finish(scope,true);
        w.currentItemReturned(PLAYER,item);
        Snapshot s=w.snapshot();
        eq(0,s.uniqueRouterLinks,"equals is not reference identity");
        eq(1,s.ambiguous,"wrong router argument invalidates candidate");
        eq(1,s.getterUnbound,"wrong argument never admitted");
    }

    private static void brokenAndMissingSettersFailClosed() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new Object();
        Scope s=w.begin(PLAYER,item);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(s,false);
        w.currentItemReturned(PLAYER,item);
        eq(1,w.snapshot().setterThrown,"original setter exception counted");
        eq(0,w.snapshot().uniqueRouterLinks,"thrown setter not admitted");

        s=w.begin(PLAYER,item);
        w.finish(s,true);
        eq(0,w.snapshot().uniqueRouterLinks,"missing Lal8 call rejected");

        s=w.begin(PLAYER,item);
        directRouter(w,item);
        w.routerReturned(item,null);
        w.finish(s,true);
        eq(0,w.snapshot().uniqueRouterLinks,"null Factory return rejected");

        s=w.begin(PLAYER,item);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(s,true);
        eq(0,w.snapshot().uniqueRouterLinks,"multiple routers ambiguous");

        s=w.begin(null,item);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(s,true);
        eq(0,w.snapshot().uniqueRouterLinks,"missing owner not admitted");
        eq(5,w.snapshot().ambiguous,"all invalid setters retained as ambiguous");
    }

    private static void nestedCallbacksAreNotCurrentSessionProof() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object outer=new Object(),inner=new Object();
        Scope a=w.begin(PLAYER,outer);
        Scope b=w.begin(PLAYER,inner);
        directRouter(w,inner);
        w.routerReturned(inner,SOURCE);
        w.finish(b,true);
        directRouter(w,outer);
        w.routerReturned(outer,SOURCE);
        w.finish(a,true);
        eq(0,w.snapshot().uniqueRouterLinks,"nested setter never admitted");
        eq(1,w.snapshot().nested,"reentrancy explicitly tracked");
    }

    private static void asyncRouterIsNeverInventedAsSynchronous() throws Exception {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new Object();
        Scope s=w.begin(PLAYER,item);
        Thread other=new Thread(() -> w.routerReturned(item,SOURCE));
        other.start();other.join();
        w.finish(s,true);
        eq(0,w.snapshot().uniqueRouterLinks,"async Lal8 is not same thread");
        eq(1,w.snapshot().unscopedFactory,"async Lal8 unscoped");
    }

    private static void queueOwnerEqualityDoesNotProveQueueItem() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        fxc engine=new fxc(),other=new fxc();
        Object item=new Object(),oldM0=new Object();
        w.queueCallerObserved(engine); // no original setter
        w.engineObserved(PLAYER,engine); // no verified Wzi
        w.queueCallerObserved(engine);

        Scope current=w.begin(PLAYER,item,engine);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(current,true,engine);
        w.compositeItemReturned(SOURCE,item);
        w.engineObserved(PLAYER,engine); // no M0 confirmation yet
        w.queueCallerObserved(engine);

        w.currentItemReturned(PLAYER,item);
        w.engineObserved(PLAYER,engine);
        w.queueCallerObserved(other);
        w.queueCallerObserved(engine);

        w.currentItemReturned(PLAYER,oldM0); // normalized or different Wzi
        w.queueCallerObserved(engine);
        w.currentItemReturned(PLAYER,item);
        w.engineObserved(new Object(),engine); // wrong Lyzt instance
        w.queueCallerObserved(engine);
        w.engineObserved(PLAYER,engine);
        w.queueCallerObserved(engine);

        w.begin(PLAYER,new Object()); // Next invalidates prior epoch
        w.queueCallerObserved(engine);

        Snapshot snapshot=w.snapshot();
        eq(9,snapshot.queueCalls,"all queue callbacks accounted for");
        eq(6,snapshot.queueUnbound,
                "unconfirmed, rebuilt, wrong player and Next are unbound");
        eq(1,snapshot.queueOtherEngine,"other queue engine not matching");
        eq(2,snapshot.queueSameEngine,"only verified M0+Lyzt+engine matches");
        eq(1,snapshot.uniqueRouterLinks,"setter-router link, not selected stream");
        // Even a matched queue owner is NOT a selected queue item proof.
    }

    private static void selectedQueueListMustMatchCurrentM0() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        fxc engine=new fxc(),otherEngine=new fxc();
        Object item=new Object(),neighbor=new Object(),nextItem=new Object();
        // Queue snapshot older than setter cannot be borrowed by new epoch.
        w.queuePayloadObserved(engine,java.util.List.of(item,neighbor));
        Scope scope=w.begin(PLAYER,item,engine);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(scope,true,engine);
        w.compositeItemReturned(SOURCE,item);
        w.currentItemReturned(PLAYER,item);
        w.engineObserved(PLAYER,engine);
        eq(0,w.snapshot().queueSelectedExact,
                "pre-setter queue snapshot never proves active selection");

        w.queuePayloadObserved(engine,java.util.List.of(item,neighbor));
        eq(1,w.snapshot().queueSelectedExact,
                "selected M0 Wzi is exactly one entry of returned queue");
        SelectedSourceProof originalSelection=w.verifiedSelectedSource(
                PLAYER,engine,item,item,SOURCE);
        yes(originalSelection!=null && w.stillVerified(originalSelection),
                "one exact original queue/M0/composite/source generation certified");
        yes(w.verifiedSelectedSource(PLAYER,otherEngine,item,item,SOURCE)==null,
                "foreign Exo cannot borrow the selected source proof");
        yes(w.verifiedSelectedSource(PLAYER,engine,neighbor,item,SOURCE)==null,
                "neighboring queue item cannot borrow the selected source");
        yes(w.verifiedSelectedSource(PLAYER,engine,item,item,new Object())==null,
                "other Gdj composite cannot borrow selected source");
        w.queuePayloadObserved(otherEngine,java.util.List.of(item));
        eq(1,w.snapshot().queueSelectedExact,
                "different original queue engine fails closed");
        yes(!w.stillVerified(originalSelection),
                "a later callback from different engine revokes old queue proof");
        w.queuePayloadObserved(engine,java.util.List.of(neighbor));
        eq(1,w.snapshot().queueSelectedExact,
                "queue lacking selected Wzi fails closed");
        w.queuePayloadObserved(engine,java.util.List.of(item,item));
        eq(1,w.snapshot().queuePayloadRejected,
                "duplicate Wzi identity is ambiguous");
        w.queuePayloadObserved(engine,java.util.List.of(item,neighbor));
        eq(2,w.snapshot().queueSelectedExact,
                "new callback from same engine can reprove unique membership");

        w.currentItemReturned(PLAYER,new Object());
        w.engineObserved(PLAYER,engine);
        w.queuePayloadObserved(engine,java.util.List.of(item));
        eq(2,w.snapshot().queueSelectedExact,
                "different M0 reference revokes queue-item proof");
        scope=w.begin(PLAYER,nextItem,engine);
        w.queuePayloadObserved(engine,java.util.List.of(item));
        eq(2,w.snapshot().queueSelectedExact,
                "new Next epoch cannot inherit previous queue-item proof");
        directRouter(w,nextItem);
        w.routerReturned(nextItem,SOURCE);
        w.finish(scope,true,engine);
        w.compositeItemReturned(SOURCE,nextItem);
        w.currentItemReturned(PLAYER,nextItem);
        w.engineObserved(PLAYER,engine);
        eq(2,w.snapshot().queueSelectedExact,
                "queue list from earlier Next attempt cannot promote new item");
    }

    private static void rebuiltWziMustMatchOriginalSourceAndQueue() {
        NativeCurrentSourceIdentityWitness witness=
                new NativeCurrentSourceIdentityWitness();
        Object player=new Object(),engine=new fxc();
        wzi original=new wzi(), normalized=new wzi(), neighbor=new wzi();
        Object composite=new Object(),builder=new Object();
        Scope scope=witness.begin(player,original,engine);
        normalizedRouter(witness,original);
        witness.builderReturned(original,builder);
        witness.rebuiltWziReturned(builder,normalized);
        witness.routerReturned(original,composite);
        witness.finish(scope,true,engine);
        witness.compositeItemReturned(composite,normalized);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original,neighbor));
        eq(0,witness.snapshot().queueSelectedExact,
                "original setter Wzi is not M0 when Gdj returned normalized item");
        witness.currentItemReturned(player,normalized);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original,neighbor));
        eq(1,witness.snapshot().queueSelectedExact,
                "exact Wzi->Ezi->normalized Wzi->Gdj.e->M0 maps back to original queue");
        SelectedSourceProof normalizedSelection=witness.verifiedSelectedSource(
                player,engine,original,normalized,composite);
        yes(normalizedSelection!=null && witness.stillVerified(normalizedSelection),
                "distinct original queue and timeline Wzi references carry one certificate");
        yes(witness.verifiedSelectedSource(player,engine,normalized,normalized,
                        composite)==null,
                "reconstructed timeline item is never treated as original queue item");
        eq(1,witness.snapshot().getterNormalizedReference,
                "reconstructed M0 reference counted independently from original");
        eq(1,witness.snapshot().rebuiltRouterWzi,
                "reconstruction was observed from original source router");
        witness.currentItemReturned(player,neighbor);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original,neighbor));
        eq(1,witness.snapshot().queueSelectedExact,
                "other M0 item cannot borrow normalized selection");
        yes(!witness.stillVerified(normalizedSelection),
                "different current M0 reference revokes normalized source certificate");
        scope=witness.begin(player,original,engine);
        normalizedRouter(witness,original);
        witness.builderReturned(original,builder);
        witness.rebuiltWziReturned(builder,normalized);
        witness.routerReturned(original,composite);
        witness.finish(scope,true,engine);
        witness.compositeItemReturned(composite,neighbor);
        witness.currentItemReturned(player,normalized);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "wrong Gdj.e Wzi must reject even if M0 returns candidate");
        witness.compositeItemReturned(composite,normalized);
        witness.currentItemReturned(player,normalized);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "conflicted source Wzi cannot resurrect on later getter");

        scope=witness.begin(player,original,engine);
        normalizedRouter(witness,original);
        witness.builderReturned(original,builder);
        // Missing Ezi.a must fail closed instead of treating input as direct.
        witness.routerReturned(original,composite);
        witness.finish(scope,true,engine);
        witness.compositeItemReturned(composite,original);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "partially normalized Lal8 is never a direct item");
    }

    private static void lateSourceWziProofAndNextCannotBorrowPriorGetter() {
        NativeCurrentSourceIdentityWitness witness=
                new NativeCurrentSourceIdentityWitness();
        Object player=new Object(),engine=new fxc();
        Object original=new Object(),source=new Object();
        Scope scope=witness.begin(player,original,engine);
        directRouter(witness,original);
        witness.routerReturned(original,source);
        witness.finish(scope,true,engine);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(0,witness.snapshot().queueSelectedExact,
                "M0/queue/Exo without source.e must not authorize current item");
        witness.compositeItemReturned(source,original);
        eq(1,witness.snapshot().queueSelectedExact,
                "Gdj.e after M0 completes exact same-generation source identity");
        witness.compositeItemReturned(source,original);
        eq(1,witness.snapshot().queueSelectedExact,
                "same source.e callback cannot count one queue callback twice");

        scope=witness.begin(player,new Object(),engine);
        witness.compositeItemReturned(source,original);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "Next invalidates pending source.e and prior M0/queue proof");
    }

    private static void earlySourceWziWitnessAndConflictFailClosed() {
        NativeCurrentSourceIdentityWitness witness=
                new NativeCurrentSourceIdentityWitness();
        Object player=new Object(),engine=new fxc();
        Object original=new Object(),source=new Object(),foreign=new Object();
        Scope scope=witness.begin(player,original,engine);
        directRouter(witness,original);
        witness.routerReturned(original,source);
        // Original Gdj.e can run inside original setter before it returns.
        witness.compositeItemReturned(source,original);
        witness.finish(scope,true,engine);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "Gdj.e before setter finish also proves exact original source");
        witness.compositeItemReturned(source,foreign);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "a conflicting Gdj.e permanently revokes queue source proof");
        witness.compositeItemReturned(source,original);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "a conflicted source cannot be resurrected by later matching e");

        scope=witness.begin(player,original,engine);
        directRouter(witness,original);
        witness.routerThrew();
        witness.finish(scope,false,engine);
        witness.compositeItemReturned(source,original);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "Lal8 throwing cannot leave prior source identity");
    }

    private static void exactCompositeProviderChildIsNotSelectedAudio() throws Exception {
        NativeCurrentSourceIdentityWitness witness=
                new NativeCurrentSourceIdentityWitness();
        HookSpec.CompositeChildContract contract=
                HookSpec.findCompositeChildContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        Object player=new Object(),engine=new fxc();
        wzi original=new wzi(),other=new wzi();
        gdj composite=new gdj(original),neighbor=new gdj(other);
        Object provider=contract.exactProviderChildZero(composite);
        yes(provider!=null && provider!=contract.exactProviderChildZero(neighbor),
                "two composites have different provider source objects");
        Scope scope=witness.begin(player,original,engine);
        directRouter(witness,original);
        witness.routerReturned(original,composite);
        witness.compositeChildObserved(composite,provider);
        witness.finish(scope,true,engine);
        eq(1,witness.snapshot().providerChildBound,
                "only same Lal8 returned Gdj child0 bound to original setter");
        witness.compositeItemReturned(composite,original);
        witness.currentItemReturned(player,original);
        witness.engineObserved(player,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(original));
        eq(1,witness.snapshot().queueSelectedExact,
                "provider child0 observation never substitutes for M0/queue proof");

        scope=witness.begin(player,other,engine);
        directRouter(witness,other);
        witness.routerReturned(other,neighbor);
        witness.compositeChildObserved(composite,provider);
        witness.finish(scope,true,engine);
        eq(1,witness.snapshot().providerChildBound,
                "other composite child cannot bind new selection");

        scope=witness.begin(player,other,engine);
        directRouter(witness,other);
        witness.routerReturned(other,neighbor);
        Object otherProvider=contract.exactProviderChildZero(neighbor);
        witness.compositeChildObserved(neighbor,otherProvider);
        witness.compositeChildObserved(neighbor,otherProvider);
        witness.finish(scope,true,engine);
        eq(1,witness.snapshot().providerChildBound,
                "duplicate constructor witness must not promote provider child");
        yes(witness.snapshot().providerChildAmbiguous>0,
                "multiple provider callbacks are explicitly ambiguous");
    }

    private static void activeLedjSelectionCannotConfuseInnerChildWithTimeline()
            throws Exception {
        HookSpec.CompositeChildContract layout=
                HookSpec.findCompositeChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.SelectedChildContract contract=
                HookSpec.findSelectedChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        NativeCurrentSourceIdentityWitness source=
                new NativeCurrentSourceIdentityWitness();
        NativeActiveChildSelectionWitness child=
                new NativeActiveChildSelectionWitness(source);
        Object player=new Object(),engine=new fxc();
        wzi item=new wzi(),neighbor=new wzi();
        gdj composite=new gdj(item);
        edj period=(edj)composite.o(new Object(),new Object(),0);
        Scope scope=source.begin(player,item,engine);
        directRouter(source,item);
        source.routerReturned(item,composite);
        source.compositeChildObserved(
                composite,layout.exactProviderChildZero(composite));
        source.finish(scope,true,engine);
        child.periodCreated(composite,period,layout.sourceChildCount(composite));
        yes(child.childCountForPeriod(period)==3,
                "Gdj original source composite ties to exactly three inner children");
        tuq stream=new SyntheticSelectedStream();
        period.selected.put(stream,1);
        Integer inner=contract.uniqueStreamChild(period,new tuq[]{stream},3);
        yes(inner!=null && inner==1,"Ledj reads actual SampleStream identity map");
        yes(!child.streamChildSelected(period,inner),
                "period/stream alone cannot assert current audio without queue item");
        source.compositeItemReturned(composite,item);
        source.currentItemReturned(player,item);
        source.engineObserved(player,engine);
        source.queuePayloadObserved(engine,java.util.List.of(item,neighbor));
        yes(child.streamChildSelected(period,inner),
                "Ledj exact period, unique inner child and current original queue source join");
        yes(child.snapshot().selectedChildCurrent==1,
                "only strict current original source increments child selection");
        yes(contract.uniqueStreamChild(period,new tuq[]{new SyntheticSelectedStream()},3)==null,
                "different SampleStream cannot borrow active child's map entry");
        tuq other=new SyntheticSelectedStream();
        period.selected.put(other,2);
        yes(contract.uniqueStreamChild(period,new tuq[]{stream,other},3)==null,
                "two distinct inner children cannot be collapsed into one");
        yes(contract.uniqueStreamChild(period,new tuq[]{stream},1)==null,
                "child index outside actual composite bounds is invalid");
        source.begin(player,new wzi(),engine);
        yes(!child.streamChildSelected(period,inner),
                "Next revokes active child even when old Ledj period still exists");
        yes(child.snapshot().selectedChildCurrent==1,
                "no stale selected child counts after Next");
        child.periodCreated(new gdj(neighbor),period,3);
        yes(child.snapshot().periodRejected>0 || child.snapshot().periodAmbiguous>0,
                "old Ledj period cannot be rebound to another composite epoch");
    }

    private static void originalPeriodBornInsideSourceSetterIsOnlyProvisional()
            throws Exception {
        HookSpec.CompositeChildContract layout=
                HookSpec.findCompositeChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.SelectedChildContract contract=
                HookSpec.findSelectedChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        NativeCurrentSourceIdentityWitness source=
                new NativeCurrentSourceIdentityWitness();
        NativeActiveChildSelectionWitness child=
                new NativeActiveChildSelectionWitness(source);
        Object player=new Object(),engine=new fxc();
        wzi item=new wzi();
        gdj composite=new gdj(item);
        edj period=(edj)composite.o(new Object(),new Object(),0);
        Scope scope=source.begin(player,item,engine);
        directRouter(source,item);
        source.routerReturned(item,composite);
        long pending=source.originalEpochForComposite(composite);
        yes(pending>0,"same synchronous setter may birth Gdj period provisionally");
        child.periodCreated(composite,period,layout.sourceChildCount(composite));
        tuq stream=new SyntheticSelectedStream();period.selected.put(stream,2);
        Integer inner=contract.uniqueStreamChild(period,new tuq[]{stream},3);
        yes(inner!=null && inner==2,
                "original Ledj inner child can be structurally selected before setter returns");
        yes(!child.streamChildSelected(period,inner),
                "pending setter period is NEVER a verified current selection");
        source.finish(scope,true,engine);
        source.compositeItemReturned(composite,item);
        source.currentItemReturned(player,item);
        source.engineObserved(player,engine);
        source.queuePayloadObserved(engine,java.util.List.of(item));
        yes(source.originalEpochForComposite(composite)==pending,
                "same successful setter preserves provisional Gdj period generation");
        yes(child.streamChildSelected(period,inner),
                "only completed setter and verified M0/queue may accept selected child");
        scope=source.begin(player,new wzi(),engine);
        gdj unrelated=new gdj(item);
        child.periodCreated(unrelated,period,3);
        yes(!child.streamChildSelected(period,inner),
                "Next cancels provisional and verified child epochs");
        source.finish(scope,false,engine);
        yes(source.originalEpochForComposite(composite)<0,
                "failed Next setter cannot restore old period lineage");
    }

    private static void exactSelectedStreamReadDataMustNotFakeAudio() throws Exception {
        HookSpec.SelectedChildContract contract=
                HookSpec.findSelectedChildContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.CompositeChildContract layout=
                HookSpec.findCompositeChildContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.SampleStreamReadContract read=
                HookSpec.findSampleStreamReadContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        NativeCurrentSourceIdentityWitness source=
                new NativeCurrentSourceIdentityWitness();
        NativeActiveChildSelectionWitness witness=
                new NativeActiveChildSelectionWitness(source);
        Object player=new Object(),engine=new fxc();
        wzi original=new wzi();
        gdj composite=new gdj(original);
        edj period=(edj)composite.o(new Object(),new Object(),0);
        Scope scope=source.begin(player,original,engine);
        directRouter(source,original);
        source.routerReturned(original,composite);
        witness.periodCreated(composite,period,layout.sourceChildCount(composite));
        source.finish(scope,true,engine);
        SyntheticSelectedStream stream=new SyntheticSelectedStream();
        period.selected.put(stream,1);
        tuq[] one=new tuq[]{stream};
        Integer child=contract.uniqueStreamChild(period,one,3);
        Object selected=contract.uniqueSelectedStream(period,one,3);
        yes(selected==stream && child==1,
                "exact selected stream is the same original Ledj identity");
        yes(!witness.selectedStreamObserved(period,selected,child),
                "source not verified: selected read cannot imply current playback");
        witness.streamReadReturned(selected,-4);
        eq(0,witness.snapshot().selectedReadBufferStatus,
                "readData BUFFER_READ before M0+queue must not become audio proof");
        source.compositeItemReturned(composite,original);
        source.currentItemReturned(player,original);
        source.engineObserved(player,engine);
        source.queuePayloadObserved(engine,java.util.List.of(original));
        yes(source.isVerifiedComposite(composite),
                "same original queue->Gdj source epoch became current");
        yes(witness.selectedStreamObserved(period,selected,child),
                "exact Ledj selected stream remains same Java object after setter");
        Method actual=read.exactConcreteRead(selected);
        yes(actual!=null,"real concrete Stream.readData method is resolved");
        int result=(Integer)actual.invoke(selected,new SyntheticFormatHolder(),
                new SyntheticDecoderBuffer(),0);
        eq(-4,result,"original concrete selected stream returned BUFFER_READ status");
        witness.streamReadReturned(selected,result);
        eq(1,witness.snapshot().selectedReadBufferStatus,
                "only same current selected SampleStream readData status counted");
        witness.streamReadReturned(new SyntheticSelectedStream(),-4);
        eq(1,witness.snapshot().selectedReadBufferStatus,
                "another Stream with same return code never borrows current source");
        witness.streamReadReturned(selected,-5);
        eq(1,witness.snapshot().selectedReadFormatStatus,
                "FORMAT_READ counted separately; not a decoded audio sample");
        tuq another=new SyntheticSelectedStream();
        period.selected.put(another,2);
        yes(contract.uniqueSelectedStream(period,new tuq[]{stream,another},3)==null,
                "two selected streams are ambiguous; never guess audio from first");
        yes(!witness.selectedStreamObserved(period,another,2),
                "different stream on same period permanently invalidates it");
        witness.streamReadReturned(stream,-4);
        eq(1,witness.snapshot().selectedReadBufferStatus,
                "conflicted selected stream cannot feed apparent decoder");
        source.begin(player,new wzi(),engine);
        witness.streamReadReturned(stream,-4);
        eq(1,witness.snapshot().selectedReadBufferStatus,
                "new original playback generation revokes all old readData claims");

        NativeCurrentSourceIdentityWitness after=
                new NativeCurrentSourceIdentityWitness();
        NativeActiveChildSelectionWitness stale=
                new NativeActiveChildSelectionWitness(after);
        gdj otherComposite=new gdj(new wzi());
        edj otherPeriod=(edj)otherComposite.o(new Object(),new Object(),0);
        stale.periodCreated(otherComposite,otherPeriod,3);
        stale.streamReadReturned(stream,-4);
        eq(0,stale.snapshot().selectedReadBufferStatus,
                "unscoped, never-selected stream cannot become predecoder witness");
    }

    private static void outerTimelineIndexIndependentFromLedjInnerChild()
            throws Exception {
        HookSpec.OuterTimelineContract contract=
                HookSpec.findOuterTimelineContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        NativeOuterTimelineIndexWitness witness=new NativeOuterTimelineIndexWitness();
        avn outer=new avn();
        int[] mapping=(int[])contract.originalMapping(outer);
        int count=contract.childCount(outer);
        NativeOuterTimelineIndexWitness.Frame normal=
                witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,2);
        witness.finish(normal,true,contract.originalMapping(outer),
                contract.childCount(outer));
        eq(1,witness.snapshot().selected,
                "same outer Lavn.m window and exact Xkw.d map select outer child");
        NativeOuterTimelineIndexWitness.Frame wrong=witness.begin(outer,mapping,count);
        witness.indexReturned(new int[]{0,2,1},2);
        witness.finish(wrong,true,mapping,count);
        eq(1,witness.snapshot().selected,
                "equal contents of another index mapping never prove outer child");
        NativeOuterTimelineIndexWitness.Frame bad=witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,5);
        witness.finish(bad,true,mapping,count);
        eq(1,witness.snapshot().selected,
                "out-of-range outer child never promoted");
        NativeOuterTimelineIndexWitness.Frame multiple=
                witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,2);
        witness.indexReturned(mapping,2);
        witness.finish(multiple,true,mapping,count);
        eq(1,witness.snapshot().selected,
                "repeated original mapping callbacks are ambiguous");
        NativeOuterTimelineIndexWitness.Frame nested=
                witness.begin(outer,mapping,count);
        NativeOuterTimelineIndexWitness.Frame sibling=
                witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,2);
        witness.finish(sibling,true,mapping,count);
        witness.indexReturned(mapping,2);
        witness.finish(nested,true,mapping,count);
        eq(1,witness.snapshot().selected,
                "nested Lavn mapping callbacks cannot share a selected child");
        NativeOuterTimelineIndexWitness.Frame threw=
                witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,2);
        witness.finish(threw,false,mapping,count);
        eq(1,witness.snapshot().selected,
                "throwing original Lavn.m never promotes selected window");
        NativeOuterTimelineIndexWitness.Frame mutable=
                witness.begin(outer,mapping,count);
        witness.indexReturned(mapping,2);
        witness.finish(mutable,true,new int[]{0,2,1},count);
        eq(1,witness.snapshot().selected,
                "mapping array changed during original Lavn.m invalidates index");
    }

    private static void originalKc6FactorySourceAndCurrentDelegateFirstRead()
            throws Exception {
        HookSpec.NativeKc6ReadContract contract=
                HookSpec.findKc6ReadContract(
                        NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        NativeKc6ReadWitness observer=new NativeKc6ReadWitness();
        kc6 factory=new kc6();
        kg8 source=(kg8)factory.a();
        observer.factoryCreated(factory,source);
        yes(observer.snapshot().factoryProducts==1,
                "original Kc6 Factory creates exact Kg8 data source");
        observer.opened(source,contract.current(source),contract.originalBase(source));
        yes(observer.snapshot().opens==0,
                "open before original Kg8 selects current delegate cannot prove I/O");
        a58 spec=new a58(android.net.Uri.parse("https://celikom.invalid"),0,1,
                null,java.util.Collections.emptyMap(),0,-1,"test",0);
        yes(source.b(spec)==9,"original Kg8 source open executes");
        observer.opened(source,contract.current(source),contract.originalBase(source));
        yes(observer.snapshot().opens==1,
                "same Kg8 returned from Factory has one exact current delegate");
        byte[] bytes=new byte[4];
        int n=source.read(bytes,0,bytes.length);
        observer.read(source,contract.current(source),n);
        yes(n==1 && bytes[0]==42 && observer.snapshot().positiveReads==1,
                "same actual current delegate gives positive original bytes");
        observer.read(new kg8(),contract.current(source),n);
        yes(observer.snapshot().positiveReads==1,
                "unrelated Kg8 cannot borrow original factory/source read");
        source.current=new kc6().a();
        observer.read(source,contract.current(source),1);
        yes(observer.snapshot().positiveReads==1
                && observer.snapshot().delegateChanges==1,
                "Kg8 switched current delegate after open: fail closed");
        source.close();
        observer.closed(source);
        yes(observer.snapshot().closed==1,
                "close is tracked separately from selected audio status");
        observer.factoryCreated(factory,source);
        yes(observer.snapshot().rejectedProducts==1,
                "same factory product cannot be registered twice");
    }


    /**
     * This is a true SAME original factory identity bridge across the two
     * independently observed branches. It deliberately refuses to infer
     * Kg8->SampleStream->decoder from factory equality or read counters.
     */
    private static void factoryScopedKg8CandidateIsNotDecoderProof()
            throws Exception {
        NativeCurrentSourceIdentityWitness original=
                new NativeCurrentSourceIdentityWitness();
        NativeFactorySourceLineageWitness factoryLineage=
                new NativeFactorySourceLineageWitness();
        NativeActiveChildSelectionWitness active=
                new NativeActiveChildSelectionWitness(original);
        NativeKc6ReadWitness nativeReads=new NativeKc6ReadWitness();
        HookSpec.CompositeChildContract childContract=
                HookSpec.findCompositeChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.SelectedChildContract selectionContract=
                HookSpec.findSelectedChildContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        HookSpec.NativeKc6ReadContract kc6Contract=
                HookSpec.findKc6ReadContract(
                    NativeCurrentSourceIdentityWitnessTest.class.getClassLoader());
        Object player=new Object(),engine=new fxc();
        wzi item=new wzi(),next=new wzi();
        gdj composite=new gdj(item);
        Object providerChild=childContract.exactProviderChildZero(composite);
        kc6 exactFactory=new kc6();
        al8 provider=new al8();
        factoryLineage.builderReturned(exactFactory,provider);
        factoryLineage.childCreated(provider,item,providerChild);
        factoryLineage.compositeReturned(composite,providerChild);
        edj period=(edj)composite.o(new Object(),new Object(),0);
        Scope scope=original.begin(player,item,engine);
        directRouter(original,item);
        original.routerReturned(item,composite);
        original.compositeChildObserved(composite,providerChild);
        original.finish(scope,true,engine);
        active.periodCreated(composite,period,childContract.sourceChildCount(composite));
        SyntheticSelectedStream selected=new SyntheticSelectedStream();
        period.selected.put(selected,0);
        tuq[] one=new tuq[]{selected};
        Integer child=selectionContract.uniqueStreamChild(period,one,3);
        yes(child!=null && child==0,
                "original Ledj selects inner Gdj child0, not timeline child index");
        yes(!active.selectedStreamObserved(period,selected,child),
                "child0 is not an active selection before original M0+queue proof");
        yes(factoryLineage.factoryScopedPositiveReadCandidate(
                original,active,nativeReads)==null,
                "unverified queue and selected Stream never identify a candidate");
        original.compositeItemReturned(composite,item);
        original.currentItemReturned(player,item);
        original.engineObserved(player,engine);
        original.queuePayloadObserved(engine,java.util.List.of(item,next));
        yes(active.selectedStreamObserved(period,selected,child),
                "original active period+child0 joined after selected queue evidence");
        kg8 source=(kg8)exactFactory.a();
        nativeReads.factoryCreated(exactFactory,source);
        a58 spec=new a58(android.net.Uri.parse("https://celikom.invalid"),0,1,
                null,java.util.Collections.emptyMap(),0,-1,"test",0);
        source.b(spec);
        nativeReads.opened(source,kc6Contract.current(source),
                kc6Contract.originalBase(source));
        byte[] content=new byte[3];
        int n=source.read(content,0,content.length);
        nativeReads.read(source,kc6Contract.current(source),n);
        yes(n>0 && factoryLineage.factoryScopedPositiveReadCandidate(
                original,active,nativeReads)==null,
                "positive original Kg8 read still has NO selected Stream proof");
        active.streamReadReturned(selected,-4);
        yes(active.uniqueCurrentChildZeroCompositeWithReadStatus()==composite,
                "one selected original child0 with readData status proven");
        yes(factoryLineage.factoryScopedPositiveReadCandidate(
                original,active,nativeReads)==source,
                "same Lal8.f/Kc6 factory identifies one original positive Kg8 candidate only");
        // False positives: unrelated original DataSource factory, foreign
        // selected stream and a second prefetch from the SAME Factory.
        kg8 foreign=(kg8)new kc6().a();
        NativeKc6ReadWitness foreignReads=new NativeKc6ReadWitness();
        foreignReads.factoryCreated(new kc6(),foreign);
        yes(factoryLineage.factoryScopedPositiveReadCandidate(
                original,active,foreignReads)==null,
                "different original Factory cannot borrow Kg8 positive reads");
        kg8 prefetch=(kg8)exactFactory.a();
        nativeReads.factoryCreated(exactFactory,prefetch);
        yes(factoryLineage.factoryScopedPositiveReadCandidate(
                original,active,nativeReads)==null,
                "two Kg8 products from one factory: possible prefetch, no unique candidate");
        original.begin(player,next,engine);
        yes(active.uniqueCurrentChildZeroCompositeWithReadStatus()==null
                && factoryLineage.factoryScopedPositiveReadCandidate(
                        original,active,nativeReads)==null,
                "Next revokes even an exact factory-scoped candidate");
    }


    /** Actual Ledj index, not automatic Q9j child0, controls Factory scope. */
    private static void dynamicSelectedNativeChildFactoryIsExactCandidate()
            throws Exception {
        ClassLoader loader=NativeCurrentSourceIdentityWitnessTest.class.getClassLoader();
        HookSpec.CompositeChildContract layout=HookSpec.findCompositeChildContract(loader);
        HookSpec.SelectedChildContract contract=HookSpec.findSelectedChildContract(loader);
        HookSpec.NativeKc6ReadContract kc6Contract=HookSpec.findKc6ReadContract(loader);
        NativeOriginalSelectedChildFactory join=
                NativeOriginalSelectedChildFactory.resolve(loader,layout,contract);
        NativeCurrentSourceIdentityWitness original=
                new NativeCurrentSourceIdentityWitness();
        NativeActiveChildSelectionWitness selected=
                new NativeActiveChildSelectionWitness(original);
        NativeKc6ReadWitness reads=new NativeKc6ReadWitness();
        Object player=new Object(),engine=new fxc();
        wzi item=new wzi(),next=new wzi();
        kc6 selectedFactory=new kc6(),otherFactory=new kc6();
        gdj composite=new gdj(item,new nro(selectedFactory),new vus(otherFactory));
        yes(layout.originalChildAt(composite,1) instanceof nro
                && layout.originalChildAt(composite,2) instanceof vus
                && layout.originalChildAt(composite,3)==null,
                "Gdj original children resolve dynamic Lnro/Lvus slots");
        edj period=(edj)composite.o(new Object(),new Object(),0);
        Scope scope=original.begin(player,item,engine);
        directRouter(original,item);
        original.routerReturned(item,composite);
        original.finish(scope,true,engine);
        selected.periodCreated(composite,period,layout.sourceChildCount(composite));
        SyntheticSelectedStream stream=new SyntheticSelectedStream();
        period.selected.put(stream,1);
        tuq[] one=new tuq[]{stream};
        Integer child=contract.uniqueStreamChild(period,one,3);
        yes(child!=null && child==1,"Ledj selects Lnro at real inner index1");
        yes(!selected.selectedStreamObserved(period,stream,child)
                && join.factoryScopedPositiveReadCandidate(selected,reads)==null,
                "unverified original queue never admits factory-scoped source");
        original.compositeItemReturned(composite,item);
        original.currentItemReturned(player,item);
        original.engineObserved(player,engine);
        original.queuePayloadObserved(engine,java.util.List.of(item,next));
        yes(selected.selectedStreamObserved(period,stream,child),
                "current selected Lnro child joins original queue/Gdj epoch");
        kg8 ds=(kg8)selectedFactory.a();
        reads.factoryCreated(selectedFactory,ds);
        a58 spec=new a58(android.net.Uri.parse("https://celikom.invalid"),0,1,
                null,java.util.Collections.emptyMap(),0,-1,"test",0);
        ds.b(spec);
        reads.opened(ds,kc6Contract.current(ds),kc6Contract.originalBase(ds));
        int n=ds.read(new byte[4],0,4);
        reads.read(ds,kc6Contract.current(ds),n);
        yes(join.factoryScopedPositiveReadCandidate(selected,reads)==null,
                "original Kg8 positive read alone never proves selected Stream");
        selected.streamReadReturned(stream,-4);
        NativeActiveChildSelectionWitness.OriginalChildSelection witness=
                selected.uniqueCurrentChildWithReadStatus();
        yes(witness!=null && witness.composite==composite
                && witness.innerChildIndex==1
                && contract.exactOriginalChildPeriod(
                        witness.originalCompositePeriod,witness.innerChildIndex)
                    ==period.originalChildPeriods[1],
                "retains actual inner child1 rather than assuming child0");
        yes(join.factoryScopedPositiveReadCandidate(selected,reads)==ds,
                "same original selected Lnro Factory yields one Kg8 candidate");
        yes(join.exactSelectedPeriodKg8PositiveRead(selected,reads)==null,
                "factory-scoped candidate is not the selected period DataSource");
        period.originalChildPeriods[1]=new kro(ds);
        yes(join.exactSelectedPeriodKg8PositiveRead(selected,reads)==ds,
                "actual selected Lv1j child1 Lkro stores SAME original positive Kg8");
        period.originalChildPeriods[1]=new kro(new kg8());
        yes(join.exactSelectedPeriodKg8PositiveRead(selected,reads)==null,
                "different Kg8 from same-shaped child-period cannot borrow read");
        period.originalChildPeriods[1]=new kro(ds);
        NativeKc6ReadWitness foreignReads=new NativeKc6ReadWitness();
        kg8 foreign=(kg8)otherFactory.a();
        foreignReads.factoryCreated(otherFactory,foreign);
        foreign.b(spec);
        foreignReads.opened(foreign,kc6Contract.current(foreign),
                kc6Contract.originalBase(foreign));
        foreignReads.read(foreign,kc6Contract.current(foreign),1);
        yes(join.factoryScopedPositiveReadCandidate(selected,foreignReads)==null,
                "neighboring Lvus Kg8 cannot borrow active Lnro Factory");
        reads.factoryCreated(selectedFactory,selectedFactory.a());
        yes(join.factoryScopedPositiveReadCandidate(selected,reads)==null,
                "multiple same-Factory Kg8 prefetch candidates are ambiguous");
        yes(join.exactSelectedPeriodKg8PositiveRead(selected,reads)==ds,
                "exact selected period Kg8 survives unrelated same-factory prefetch");
        original.begin(player,next,engine);
        yes(selected.uniqueCurrentChildWithReadStatus()==null
                && join.factoryScopedPositiveReadCandidate(selected,reads)==null
                && join.exactSelectedPeriodKg8PositiveRead(selected,reads)==null,
                "Next revokes exact selected period/Factory/DataSource join");
    }

    private static void unpinnedSetterMustNotProduceCurrentItemProof() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new Object(),player=new Object(),engine=new fxc();
        Scope unknown=w.begin(player,item); // old unarmed 2-arg API
        directRouter(w,item);
        w.routerReturned(item,SOURCE);
        w.finish(unknown,true);
        w.currentItemReturned(player,item);
        w.engineObserved(player,engine);
        w.queuePayloadObserved(engine,java.util.List.of(item));
        eq(1,w.snapshot().uniqueRouterLinks,
                "setter-router nesting is an observation, not engine proof");
        eq(1,w.snapshot().setterEngineMissing,
                "missing original pinned player type must be explicit");
        eq(1,w.snapshot().getterUnbound,
                "M0 cannot promote unpinned setter even for exact Wzi");
        eq(0,w.snapshot().queueSelectedExact,
                "unverified player type cannot authorize any queue item");
    }

    private static void replacedEngineBetweenSetterAndGetterNeverProvesQueue() {
        NativeCurrentSourceIdentityWitness witness=
                new NativeCurrentSourceIdentityWitness();
        fxc engine=new fxc(),otherEngine=new fxc();
        Object item=new Object();
        // Source setter is accepted, but the engine was replaced while
        // original setter ran. Later M0 returning the exact Wzi is NOT
        // enough to authenticate a queue belonging to the other player.
        Scope scope=witness.begin(PLAYER,item,engine);
        directRouter(witness,item);
        witness.routerReturned(item,SOURCE);
        witness.finish(scope,true,otherEngine);
        witness.currentItemReturned(PLAYER,item);
        witness.engineObserved(PLAYER,otherEngine);
        witness.queuePayloadObserved(otherEngine,java.util.List.of(item));
        witness.queueCallerObserved(otherEngine);
        eq(1,witness.snapshot().setterEngineChanged,
                "engine changed across source setter must be recorded");
        eq(0,witness.snapshot().queueSameEngine,
                "late getter engine cannot borrow a new underlying player");
        eq(0,witness.snapshot().queueSelectedExact,
                "no queue item authorization after engine swap");

        scope=witness.begin(PLAYER,item,null);
        directRouter(witness,item);
        witness.routerReturned(item,SOURCE);
        witness.finish(scope,true,null);
        witness.currentItemReturned(PLAYER,item);
        witness.engineObserved(PLAYER,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(item));
        eq(1,witness.snapshot().setterEngineMissing,
                "no exact engine at setter remains explicitly missing");
        eq(0,witness.snapshot().queueSelectedExact,
                "unarmed reference-only setter cannot promote queue engine");

        scope=witness.begin(PLAYER,item,engine);
        directRouter(witness,item);
        witness.routerReturned(item,SOURCE);
        witness.finish(scope,true,engine);
        witness.compositeItemReturned(SOURCE,item);
        witness.currentItemReturned(PLAYER,item);
        witness.engineObserved(PLAYER,otherEngine);
        witness.queuePayloadObserved(otherEngine,java.util.List.of(item));
        eq(1,witness.snapshot().setterEngineMatched,
                "original setter engine proven across method boundary");
        eq(0,witness.snapshot().queueSelectedExact,
                "different engine at getter still fails closed");
        witness.engineObserved(PLAYER,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(item));
        eq(1,witness.snapshot().queueSelectedExact,
                "matching exact engine before setter, after setter and M0 passes");
        witness.begin(PLAYER,new Object(),otherEngine);
        witness.engineObserved(PLAYER,engine);
        witness.queuePayloadObserved(engine,java.util.List.of(item));
        eq(1,witness.snapshot().queueSelectedExact,
                "Next revokes committed engine and item witness");
    }

    private static void factoryBuilderWitnessCountsOnlyAndNeverAuthorizesProxy() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        w.factoryBuilderReturned(new Object(),new Object());
        w.factoryBuilderReturned(null,null);
        w.factoryBuilderThrew();
        Snapshot s=w.snapshot();
        eq(2,s.factoryBuilderCalls,"factory builder calls counted");
        eq(1,s.factoryBuilderNullArgs,"null factory argument counted");
        eq(1,s.factoryBuilderNullResults,"null provider result counted");
        eq(1,s.factoryBuilderThrown,"thrown original builder counted");
        eq(0,s.uniqueRouterLinks,"factory builder never authenticates track source");
    }

    private static void supersededAndWrongPlayerAreNotCurrent() {
        NativeCurrentSourceIdentityWitness w=new NativeCurrentSourceIdentityWitness();
        Object item=new Object(),another=new Object();
        Object engine=new fxc();
        Scope s=w.begin(PLAYER,item,engine);
        directRouter(w,item);
        w.routerReturned(item,SOURCE);w.finish(s,true,engine);
        w.currentItemReturned(new Object(),item);
        eq(1,w.snapshot().getterUnbound,"wrong player never authenticated");

        s=w.begin(PLAYER,another,engine);
        // Earlier candidate invalidated immediately when Next begins.
        w.currentItemReturned(PLAYER,item);
        eq(2,w.snapshot().getterUnbound,"stale M0 cannot inherit last setter");
        directRouter(w,another);
        w.routerReturned(another,SOURCE);w.finish(s,true,engine);
        w.currentItemReturned(PLAYER,item);
        eq(1,w.snapshot().getterDifferentReference,
                "old Wzi not current candidate after Next");
    }

    public static void main(String[] args) throws Exception {
        exactReflectionContract();
        factoryLineageMustBeExactAndRevoked();
        queueReceiverMustResolveOnlyPinnedPlayer();
        normalCurrentReferenceAndRebuiltWzi();
        equalityMustNeverBeAnIdentityProof();
        brokenAndMissingSettersFailClosed();
        nestedCallbacksAreNotCurrentSessionProof();
        asyncRouterIsNeverInventedAsSynchronous();
        supersededAndWrongPlayerAreNotCurrent();
        queueOwnerEqualityDoesNotProveQueueItem();
        selectedQueueListMustMatchCurrentM0();
        rebuiltWziMustMatchOriginalSourceAndQueue();
        lateSourceWziProofAndNextCannotBorrowPriorGetter();
        earlySourceWziWitnessAndConflictFailClosed();
        exactCompositeProviderChildIsNotSelectedAudio();
        activeLedjSelectionCannotConfuseInnerChildWithTimeline();
        originalPeriodBornInsideSourceSetterIsOnlyProvisional();
        exactSelectedStreamReadDataMustNotFakeAudio();
        outerTimelineIndexIndependentFromLedjInnerChild();
        originalKc6FactorySourceAndCurrentDelegateFirstRead();
        factoryScopedKg8CandidateIsNotDecoderProof();
        dynamicSelectedNativeChildFactoryIsExactCandidate();
        unpinnedSetterMustNotProduceCurrentItemProof();
        replacedEngineBetweenSetterAndGetterNeverProvesQueue();
        factoryBuilderWitnessCountsOnlyAndNeverAuthorizesProxy();
        System.out.println("PASS: "+checks
                +" read-only exact Lyzt/Lal8/M0 identity assertions"
                +" (JVM only; selected Ledj/DataSource NOT PROVEN)");
    }
}
