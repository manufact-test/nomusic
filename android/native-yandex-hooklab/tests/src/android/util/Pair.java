package android.util;
/** JVM fixture only; platform android.util.Pair at runtime is supplied by Android. */
public final class Pair<F,S> {
    public final F first; public final S second;
    public Pair(F first,S second){this.first=first;this.second=second;}
}
