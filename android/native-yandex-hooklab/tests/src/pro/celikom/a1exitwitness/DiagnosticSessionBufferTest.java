package pro.celikom.a1exitwitness;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class DiagnosticSessionBufferTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        DiagnosticSessionBuffer small = new DiagnosticSessionBuffer();
        small.start();
        small.append("event=FIRST;origin=TEST;error=ONE;thread=OTHER");
        small.append("event=LAST;origin=TEST;error=TWO;thread=OTHER");
        ByteArrayOutputStream smallOut = new ByteArrayOutputStream();
        small.writeTo(smallOut, "MAIN");
        String smallText = new String(smallOut.toByteArray(), StandardCharsets.UTF_8);
        check(smallText.contains("MAINLINE_DIAGNOSTIC_SESSION"), "SESSION_MARKER");
        check(smallText.indexOf("event=FIRST") < smallText.indexOf("event=LAST"),
            "SMALL_SESSION_ORDER");
        check(smallText.contains("_TAIL_DROPPED_BYTES_0_"), "NO_DROP_SUMMARY");
        check(!smallText.contains("SESSION_GAP"), "NO_GAP_FOR_SMALL_SESSION");

        DiagnosticSessionBuffer bounded = new DiagnosticSessionBuffer();
        bounded.start();
        bounded.append("event=PREFIX_SENTINEL;origin=TEST;error=FIRST;thread=OTHER");
        for (int i = 0; i < 7000; i++) {
            bounded.append(String.format(java.util.Locale.ROOT,
                "event=FILL_%05d;origin=TEST;error=%0100d;thread=OTHER", i, i));
        }
        bounded.append("event=TAIL_SENTINEL;origin=TEST;error=LAST;thread=OTHER");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bounded.writeTo(out, "MAIN");
        byte[] bytes = out.toByteArray();
        String text = new String(bytes, StandardCharsets.UTF_8);
        check(text.contains("event=PREFIX_SENTINEL"), "PRESERVE_SESSION_BEGINNING");
        check(text.contains("event=TAIL_SENTINEL"), "PRESERVE_SESSION_END");
        check(text.contains("MAINLINE_DIAGNOSTIC_SESSION_GAP"), "EXPLICIT_GAP");
        check(text.contains("_TAIL_DROPPED_EVENTS_"), "DROPPED_EVENT_COUNT");
        check(text.contains("_SESSION_CAP_BYTES_262144"), "BOUNDED_CAP_REPORTED");
        check(bytes.length <= DiagnosticSessionBuffer.SESSION_CAP_BYTES + 1024,
            "BOUNDED_EXPORT_SIZE");
        check(text.indexOf("event=PREFIX_SENTINEL")
            < text.indexOf("MAINLINE_DIAGNOSTIC_SESSION_GAP"), "PREFIX_BEFORE_GAP");
        check(text.indexOf("MAINLINE_DIAGNOSTIC_SESSION_GAP")
            < text.indexOf("event=TAIL_SENTINEL"), "GAP_BEFORE_TAIL");
        check(!text.contains("event=FILL_01000"), "MIDDLE_TAIL_WAS_TRIMMED");
        System.out.println("MAINLINE_DIAGNOSTIC_SESSION_BUFFER_PASS");
    }
}
