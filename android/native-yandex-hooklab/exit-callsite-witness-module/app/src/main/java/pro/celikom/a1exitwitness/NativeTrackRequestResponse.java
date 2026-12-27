package pro.celikom.a1exitwitness;

final class NativeTrackRequestResponse {
    private NativeTrackRequestResponse() {}

    static String resolve(int httpStatus,boolean duplicate,String responseStatus,
            long requestId,String audioStatus,String requestStatus,String error) {
        String result=responseStatus==null?"":responseStatus;
        String audio=audioStatus==null?"":audioStatus;
        String request=requestStatus==null?"":requestStatus;
        String failure=error==null?"":error;

        if(httpStatus==401)return "login_required";
        if(httpStatus==429)return "rate_limited";
        if(httpStatus==409) {
            if("track_already_approved".equals(failure)
                    ||"already_approved".equals(failure))return "track_already_approved";
            if("track_pending".equals(failure))return "track_version_pending";
            return "track_request_failed";
        }
        if(httpStatus!=202||requestId<=0L)return "track_request_failed";
        if(duplicate) {
            if("approved".equals(audio))return "track_already_approved";
            if("pending".equals(audio))return "track_version_pending";
            if("pending".equals(request)||"pending".equals(result))return "track_pending";
            if("reviewed".equals(request)||"reviewed".equals(result))return "track_reviewed";
            return "track_request_failed";
        }
        if("pending".equals(result)&&"none".equals(audio)&&"pending".equals(request))
            return "track_request_submitted";
        return "track_request_failed";
    }
}
