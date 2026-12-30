package retrofit2;
public final class Response {
    public Response(okhttp3.Response raw, Object body, okhttp3.ResponseBody error) {}
    public Response(String raw, Object body, okhttp3.ResponseBody error) {}
    public Response(okhttp3.Response raw, String body, okhttp3.ResponseBody error) {}
    public Response(okhttp3.Response raw, Object body) {}
}
