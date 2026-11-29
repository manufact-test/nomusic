package pro.celikom.a1exitwitness;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DiagnosticFileSnapshotTest {
    private static void check(boolean b) { if (!b) throw new AssertionError(); }
    private static String snapshot(File file, int cap) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DiagnosticFileSnapshot.read(file, cap).write(out, DiagnosticFileSnapshot.Section.MAIN);
        return out.toString(StandardCharsets.UTF_8);
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("celikom-owned-diagnostics");
        File file = dir.resolve("log.txt").toFile();
        try {
            check(snapshot(file, 64).contains("error=MISSING"));
            Files.writeString(file.toPath(), "abc\ndef\n");
            check(snapshot(file, 64).startsWith("abc\ndef\n"));
            check(snapshot(file, 4).startsWith("def\n"));
            check(snapshot(file, 5).contains("PREFIX_4_TAIL_0_UNREAD_0"));
            Files.writeString(file.toPath(), "abc\ndef");
            String partial = snapshot(file, 64);
            check(partial.startsWith("abc\n") && !partial.contains("def"));
            check(partial.contains("TAIL_3"));
            Files.writeString(file.toPath(), "one\ntwo\nthree\n");
            DiagnosticFileSnapshot.rotate(file, 6);
            String rotated = Files.readString(file.toPath());
            check(rotated.contains("LAST_ROTATION_8") && rotated.endsWith("three\n"));
            check(!rotated.contains("one\n") && !rotated.contains("two\n"));
            System.out.println("OWN_DIAGNOSTIC_FILE_PASS 6/6");
        } finally {
            Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(dir);
        }
    }
}
