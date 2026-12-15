package retrofit2;
public interface Callback {
    void onResponse(Call call, Response response);
    void onFailure(Call call, Throwable error);
}