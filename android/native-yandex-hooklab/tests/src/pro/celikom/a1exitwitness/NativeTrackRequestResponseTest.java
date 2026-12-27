package pro.celikom.a1exitwitness;

public final class NativeTrackRequestResponseTest {
    public static void main(String[] args) {
        equal("track_request_submitted",NativeTrackRequestResponse.resolve(202,false,"pending",91L,"none","pending",""),"new record");
        equal("track_pending",NativeTrackRequestResponse.resolve(202,true,"pending",91L,"none","pending",""),"duplicate pending");
        equal("track_reviewed",NativeTrackRequestResponse.resolve(202,true,"reviewed",91L,"none","reviewed",""),"reviewed duplicate");
        equal("track_already_approved",NativeTrackRequestResponse.resolve(202,true,"pending",91L,"approved","none",""),"approved audio");
        equal("track_version_pending",NativeTrackRequestResponse.resolve(409,false,"",0L,"","","track_pending"),"pending audio conflict");
        equal("track_already_approved",NativeTrackRequestResponse.resolve(409,false,"",0L,"","","track_already_approved"),"approved conflict");
        equal("login_required",NativeTrackRequestResponse.resolve(401,false,"",0L,"","",""),"401");
        equal("rate_limited",NativeTrackRequestResponse.resolve(429,false,"",0L,"","",""),"429");
        equal("track_request_failed",NativeTrackRequestResponse.resolve(202,false,"pending",0L,"none","pending",""),"missing ID");
        equal("track_request_failed",NativeTrackRequestResponse.resolve(202,false,"pending",91L,"none","none",""),"inconsistent state");
        equal("track_request_failed",NativeTrackRequestResponse.resolve(500,false,"pending",91L,"none","pending",""),"server failure");
        System.out.println("NATIVE_TRACK_REQUEST_RESPONSE_TEST_PASS");
    }
    private static void equal(String expected,String actual,String message) {
        if(!expected.equals(actual))throw new AssertionError(message+" expected="+expected+" actual="+actual);
    }
}
