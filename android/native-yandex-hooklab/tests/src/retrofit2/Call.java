package retrofit2;
public interface Call {
    void enqueue(Callback callback);
    Response execute();
}