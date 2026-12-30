package pro.celikom.a1exitwitness;

public final class NativeUploadDurationPolicyTest {
    private static void expect(boolean accepted, long expected, long actual, String part) {
        NativeUploadDurationPolicy.Verdict verdict=NativeUploadDurationPolicy.evaluate(expected,actual);
        if(verdict.accepted!=accepted || !verdict.message.contains(part))
            throw new AssertionError("Unexpected duration verdict: "+verdict.message);
    }
    public static void main(String[] args) {
        expect(true,200000,200000,"подходит");
        expect(true,200000,201500,"подходит");
        expect(true,200000,198500,"подходит");
        expect(false,200000,201501,"длиннее");
        expect(false,200000,198499,"короче");
        expect(false,200000,190000,"Разница больше");
        expect(false,200000,-1,"Непроверенный файл");
        expect(false,0,200000,"Непроверенный файл");
        System.out.println("NATIVE_UPLOAD_DURATION_POLICY_PASS");
    }
}
