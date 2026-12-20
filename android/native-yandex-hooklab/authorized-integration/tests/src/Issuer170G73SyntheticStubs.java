import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// SYNTHETIC ABI-ONLY fixtures. They are NEVER included in an Android APK.
// Original publisher-signed #170gpr ABI was validated in read-only CI:
// g73: public abstract class, public constructor(Z),
// final public g(a58),h(a58),d(int),f(),p(cuv).
// c/i/y take (m48,a58,boolean); a takes (g73,a58,boolean,int).
interface m48 {
    long b(a58 spec) throws IOException;
    int read(byte[] out,int offset,int size) throws IOException;
    void close() throws IOException;
    android.net.Uri getUri();
    Map c();
    void p(cuv listener);
}
interface e48 { m48 a(); }
interface cuv {
    void c(m48 source,a58 spec,boolean network);
    void y(m48 source,a58 spec,boolean network);
    void a(g73 source,a58 spec,boolean network,int count);
    void i(m48 source,a58 spec,boolean network);
}
final class a58 {
    final long position,length;
    a58(long position,long length) {
        this.position=position;this.length=length;
    }
}
abstract class g73 implements m48 {
    private final boolean network;
    private final List<cuv> listeners=new ArrayList<>();
    private a58 active;
    public g73(boolean network){this.network=network;}
    public final void p(cuv item){
        if(item!=null && !listeners.contains(item))listeners.add(item);
    }
    public final void g(a58 spec) {
        for(cuv listener:new ArrayList<>(listeners))
            listener.c(this,spec,network);
    }
    public final void h(a58 spec) {
        active=spec;
        for(cuv listener:new ArrayList<>(listeners))
            listener.y(this,spec,network);
    }
    public final void d(int count) {
        for(cuv listener:new ArrayList<>(listeners))
            listener.a(this,active,network,count);
    }
    public final void f() {
        a58 old=active;active=null;
        for(cuv listener:new ArrayList<>(listeners))
            listener.i(this,old,network);
    }
}
