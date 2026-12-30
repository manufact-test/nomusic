package pro.celikom.a1exitwitness;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Bounded, complete-line snapshot of CELIKOM's own local diagnostic files.
 * No new observations, identifiers or external data. Rotation is atomic within
 * the private directory so the other process can read the previous inode.
 */
final class DiagnosticFileSnapshot {
    enum Section { MAIN, PASSPORT, MODE }
    private enum State { OK, MISSING, IO_ERROR, SHORT_READ }
    private final State state;
    private final byte[] retained;
    private final long prefix, tail, unread;
    private DiagnosticFileSnapshot(State state, byte[] retained, long prefix,
                                   long tail, long unread) {
        this.state = state; this.retained = retained; this.prefix = prefix;
        this.tail = tail; this.unread = unread;
    }
    static DiagnosticFileSnapshot read(File file, int cap) {
        if (cap < 1 || cap > 128 * 1024) throw new IllegalArgumentException("cap");
        if (!file.isFile()) return empty(State.MISSING);
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            long length = in.length();
            long start = Math.max(0, length - cap);
            boolean boundary = start == 0;
            if (start > 0) {
                in.seek(start - 1);
                boundary = in.read() == '\n';
            }
            in.seek(start);
            byte[] data = new byte[(int) (length - start)];
            int count = 0;
            while (count < data.length) {
                int n = in.read(data, count, data.length - count);
                if (n <= 0) break;
                count += n;
            }
            int first = 0;
            if (!boundary) {
                while (first < count && data[first] != '\n') first++;
                if (first < count) first++;
            }
            int last = count;
            while (last > first && data[last - 1] != '\n') last--;
            return new DiagnosticFileSnapshot(count == data.length ? State.OK : State.SHORT_READ,
                Arrays.copyOfRange(data, first, last), start + first,
                count - last, data.length - count);
        } catch (IOException ex) {
            return empty(State.IO_ERROR);
        }
    }
    private static DiagnosticFileSnapshot empty(State state) {
        return new DiagnosticFileSnapshot(state, new byte[0], 0, 0, 0);
    }
    private static void line(OutputStream out, String line) throws IOException {
        out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
    }
    void write(OutputStream out, Section section) throws IOException {
        out.write(retained);
        line(out, "event=DIAGNOSTIC_FILE_SNAPSHOT;origin=" + section
            + ";error=" + state + ";thread=OTHER");
        line(out, "event=DIAGNOSTIC_FILE_SNAPSHOT_BYTES;origin=" + section
            + ";error=RETAINED_" + retained.length + "_PREFIX_" + prefix
            + "_TAIL_" + tail + "_UNREAD_" + unread + ";thread=OTHER");
    }
    static void rotate(File file, int cap) throws IOException {
        DiagnosticFileSnapshot snapshot = read(file, cap);
        if (snapshot.state != State.OK) throw new IOException("diagnostic snapshot unavailable");
        File temp = File.createTempFile("diag-rotate-", ".tmp", file.getParentFile());
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                line(out, "event=LOG_TRIMMED;origin=LOCAL_FILE;error=KEEP_LAST_32KB;thread=OTHER");
                line(out, "event=DIAGNOSTIC_TRIM_BYTES;origin=LOCAL_FILE;error=LAST_ROTATION_"
                    + (snapshot.prefix + snapshot.tail) + ";thread=OTHER");
                out.write(snapshot.retained);
                out.flush();
            }
            if (!temp.renameTo(file)) throw new IOException("diagnostic rotation failed");
        } finally {
            if (temp.exists()) temp.delete();
        }
    }
}
