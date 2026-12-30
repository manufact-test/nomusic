package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A1-478: exact own-patched DTO only; no player or vendor cache changes. */
public final class ModeTransitionResponseRestoreTest {
    private static void check(boolean ok,String name) {
        if(!ok)throw new AssertionError(name);
    }

    private static final String GRANT_1=
        "https://api.celikom.com/api/v1/audio/123456?token=a&expires=1900000000&sid=7";
    private static final String GRANT_2=
        "https://api.celikom.com/api/v1/audio/123457?token=b&expires=1900000000&sid=7";

    private static final class Body { final Info info=new Info(); }
    private static final class Info {
        private List<String> urls=new ArrayList<>(Arrays.asList(
            "https://storage.yandex.net/track/original-1"));
        private String url="https://storage.yandex.net/track/original-1";
        private String codec="aac";
        private String key="0123456789abcdef0123456789abcdef";
        private Integer bitrate=192;
        private final String unrelated="untouched";
    }

    private static void assertOriginal(Body body,String label) {
        check(body.info.urls.equals(Arrays.asList(
            "https://storage.yandex.net/track/original-1")),label+"_URLS");
        check("https://storage.yandex.net/track/original-1".equals(
            body.info.url),label+"_URL");
        check("aac".equals(body.info.codec),label+"_CODEC");
        check("0123456789abcdef0123456789abcdef".equals(
            body.info.key),label+"_KEY");
        check(Integer.valueOf(192).equals(body.info.bitrate),label+"_BITRATE");
        check("untouched".equals(body.info.unrelated),label+"_UNRELATED");
    }

    public static void main(String[] args) {
        ModeTransitionResponseRestore registry=new ModeTransitionResponseRestore();
        Body a=new Body(),b=new Body();
        check(CelikoFileInfoResponsePatcher.patch(a,GRANT_1).applied,
            "FIRST_SIGNED_PATCH");
        registry.noteSuccessfulPatch(a);
        check(CelikoFileInfoResponsePatcher.patch(b,GRANT_1).applied,
            "SECOND_SIGNED_PATCH");
        registry.noteSuccessfulPatch(b);
        check(registry.restoreAtStop()==2,"STOP_REVOKES_TWO_OWN_PATCHES");
        assertOriginal(a,"STOP_A");
        assertOriginal(b,"STOP_B");
        check(registry.restoreAtStop()==0,"STOP_IDEMPOTENT");

        // A Yandex mutation after our patch must not be overwritten.
        Body vendor=new Body();
        check(CelikoFileInfoResponsePatcher.patch(vendor,GRANT_1).applied,
            "VENDOR_CASE_PATCH");
        registry.noteSuccessfulPatch(vendor);
        vendor.info.url="https://storage.yandex.net/vendor-new";
        check(registry.restoreAtStop()==0,"VENDOR_CHANGED_NOT_RESTORED");
        check("https://storage.yandex.net/vendor-new".equals(vendor.info.url),
            "VENDOR_NEW_VALUE_PRESERVED");

        // Same reused FileInfo body can get another new signed grant.
        Body repeat=new Body();
        check(CelikoFileInfoResponsePatcher.patch(repeat,GRANT_1).applied,
            "REPATCH_FIRST");
        registry.noteSuccessfulPatch(repeat);
        check(CelikoFileInfoResponsePatcher.patch(repeat,GRANT_2).applied,
            "REPATCH_SECOND");
        registry.noteSuccessfulPatch(repeat);
        check(registry.restoreAtStop()==1,"SAME_DTO_DEDUP");
        assertOriginal(repeat,"REPATCH_ORIGINAL");

        // Never patch an unseen original DTO or a foreign-host URL.
        Body untouched=new Body();
        registry.noteSuccessfulPatch(null);
        check(registry.restoreAtStop()==0,"NO_UNKNOWN_DTO_CHANGED");
        assertOriginal(untouched,"NEVER_PATCHED");

        // The Stop sweep is bounded at 64 distinct registered responses.
        for(int i=0;i<70;i++) {
            Body bulk=new Body();
            check(CelikoFileInfoResponsePatcher.patch(bulk,GRANT_1).applied,
                "BULK_PATCH_"+i);
            registry.noteSuccessfulPatch(bulk);
        }
        check(registry.restoreAtStop()<=64,"BOUNDED_STOP_RESTORE");
        check(registry.restoreAtStop()==0,"BULK_IDEMPOTENT");
        System.out.println("CELIKOM_A1_478_STOP_DTO_REVOKE_JVM_PASS");
    }
}
