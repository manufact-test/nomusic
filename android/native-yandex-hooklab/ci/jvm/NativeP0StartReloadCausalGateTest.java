package pro.celikom.a1exitwitness;

final class NativeP0StartReloadCausalGateTest {
    private static int checked;
    private static void expect(String label,String result,String expected) {
        checked++;
        if(!expected.equals(result))
            throw new AssertionError(label+" expected="+expected+" actual="+result);
    }
    private static String check(boolean owner,boolean epoch,boolean song,
            boolean callback,boolean newRequest,boolean patch,
            boolean signedOpen,boolean selected) {
        return NativeP0StartReloadCausalGate.verdict(owner,epoch,song,
            callback,newRequest,patch,signedOpen,selected);
    }
    public static void main(String[] args) {
        expect("new publisher request + signed MP3 source",check(
            true,true,true,true,true,true,true,true),
            "FRESH_SIGNED_SOURCE_CHAIN_VERIFIED");
        expect("stop-era original FileInfo cached after Start",check(
            true,true,true,true,false,false,false,true),
            "CACHED_ORIGINAL_FILEINFO_NOT_REFRESHED");
        expect("grant/GUI flag but original DTO",check(
            true,true,true,true,true,false,false,true),
            "NEW_SIGNED_DTO_PATCH_NOT_OBSERVED");
        expect("signed DTO but original DataSource",check(
            true,true,true,true,true,true,false,true),
            "SIGNED_URL_FIRST_OPEN_NOT_OBSERVED");
        expect("unselected prefetch DataSource",check(
            true,true,true,true,true,true,true,false),
            "FRESH_CURRENT_SOURCE_NOT_SELECTED");
        expect("button tap didn't run publisher callback",check(
            true,true,true,false,false,false,false,false),
            "RESELECT_CALLBACK_NOT_OBSERVED");
        expect("account switched while signed URL arrives",check(
            true,false,true,true,true,true,true,true),
            "OWNER_DISABLED_OR_CHANGED");
        expect("Stop races with first MP3 open",check(
            false,true,true,true,true,true,true,true),
            "OWNER_DISABLED_OR_CHANGED");
        expect("skip to a different song during reload",check(
            true,true,false,true,true,true,true,true),
            "SELECTED_SONG_CHANGED");
        expect("offline grant unavailable after new request",check(
            true,true,true,true,true,false,false,false),
            "NEW_SIGNED_DTO_PATCH_NOT_OBSERVED");
        expect("duplicate Start reselect not observed",check(
            true,true,true,false,true,true,true,true),
            "RESELECT_CALLBACK_NOT_OBSERVED");
        System.out.println("P0_RESELECT_CHAIN_JVM_PASS "+checked+" cases");
    }
}
