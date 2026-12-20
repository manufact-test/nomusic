import java.io.IOException;
import android.net.Uri;
import java.util.List;
import java.util.Map;
public interface CC2 extends vC2, fB0 {
    interface a { CC2 fOr(); }
    long iF(UC2 spec) throws IOException;
    void eLse(VJa listener);
    Uri nEw();
    Map<String,List<String>> fOr();
    void close() throws IOException;
}
