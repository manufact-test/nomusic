import pro.celikom.a1exitwitness.Native120Mode0Ir8ChildBridge;
import pro.celikom.yandex.nativehooklab.Native120SourceFirstAdapter;
import pro.celikom.yandex.nativehooklab.NativeProxyDataSourceFactory;

/**
 * CELIKOM-owned ChromaSync MODE-0 architectural handoff on issuer #120.
 *
 * One original selected child Ir8 -> exact original CC2$a ->
 * class-backed fB0 deferred Factory -> same Ir8 constructor with ONLY
 * CC2$a replaced. No new player, audio renderer, source identity guess,
 * publisher code copy, signature change or DRM/auth bypass.
 *
 * This is the first source-level joining of the previously separate #120
 * signed-mode0 constructor and CELIKOM's tested fB0 source-first Factory.
 * The product hook must still supply an independently verified real
 * Track/Album/edition+queue selection and approved private asset. Without
 * that proof the method returns the unchanged original child.
 */
public final class CelikomMode0SourceFirstChild120 {
    private CelikomMode0SourceFirstChild120() {}

    public static Object chooseAtOriginalChild(
            ClassLoader originalHostLoader,Object originalChild,Object exactOf6,
            Native120SourceFirstAdapter.Selected selected,
            Native120SourceFirstAdapter.LiveSelection live,
            Native120SourceFirstAdapter.LocalRangeMap ranges,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(originalChild==null)return null;
        if(originalHostLoader==null || exactOf6==null || selected==null
                || live==null || ranges==null || uriFactory==null
                || selected.child!=originalChild)
            return originalChild;
        try {
            // The original Factory is read from THIS exact Ir8 child, never
            // inferred from a title/URI or current whole-app source.
            Object original=Native120Mode0Ir8ChildBridge.originalFactoryOfExactChild(
                    originalHostLoader,originalChild,exactOf6);
            if(!(original instanceof CC2.a) || selected.factory!=original
                    || !selected.same(live.current()))
                return originalChild;

            // Mode0 may create a replacement child ONLY when an approved
            // signed file already exists for the exact ORIGINAL selected
            // Track + Album + edition + queue + child + Factory generation.
            Native120SourceFirstAdapter.SignedAsset asset=
                    live.verifiedSignedAsset(selected);
            if(!Native120SourceFirstAdapter.approvedSignedAsset(asset,selected)
                    || !selected.same(live.current()))
                return originalChild;

            CC2.a replacement=CelikomOriginalFB0Factory120.prepare(
                    (CC2.a)original,selected,live,ranges,uriFactory);
            if(replacement==null || replacement==original)
                return originalChild;

            Native120Mode0Ir8ChildBridge.Result rebuilt=
                Native120Mode0Ir8ChildBridge.replaceExactSelectedChild(
                    originalHostLoader,originalChild,exactOf6,replacement,
                    () -> selected.same(live.current()));
            return rebuilt.verdict==Native120Mode0Ir8ChildBridge.Verdict.REBUILT_EXACT_CHILD
                    ?rebuilt.child:originalChild;
        } catch(RuntimeException | LinkageError incompatible) {
            return originalChild;
        }
    }
}
