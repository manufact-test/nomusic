package pro.celikom.a1exitwitness;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A1-530: bounded, read-only ID-B evidence. Never used to accept an ID,
 * select a track, control audio, change buttons or call publisher methods.
 * It records observations only from an already-selected renderer Period.
 */
final class A1530IdBSessionAudit {
    private static final int MAX_FRAMES = 96;
    private static final int MAX_FIELDS_PER_OBJECT = 24;
    private static final int MAX_GRAPH_EDGES = 48;
    private static final LinkedHashMap<String, Frame> FRAMES = new LinkedHashMap<>();
    private static long reads, selectedReads, factoryProbes, framesEvicted, graphScanErrors;
    private static long childEvents, childEvictions, preparedEvents;
    private static final LinkedHashMap<String, String> CHILD_EVIDENCE = new LinkedHashMap<>();
    private static final LinkedHashMap<String, Long> FAILURES = new LinkedHashMap<>();

    private static final class Frame {
        final String key, period, source;
        final long epoch;
        long reads;
        String firstStatus = "NONE", lastStatus = "NONE", candidate = "NONE", setter = "NONE";
        String selected = "NONE", selectedMediaId = "NONE";
        String selectedTitle = "NONE", selectedArtist = "NONE", selectedAlbum = "NONE";
        String snapshotTitle = "NONE", snapshotArtist = "NONE", snapshotAlbum = "NONE";
        String topology = "NOT_REACHED";
        String selectedDataSource = "NONE", selectedDataSourceStatus = "NOT_REACHED";
        Frame(Object p, Object s, long e) {
            period = token(p); source = token(s); epoch = e;
            key = e + ":" + period + ":" + source;
        }
        String result() {
            return "event=A1_530_IDB_PERIOD_EVIDENCE;origin=SELECTED_RENDERER_READ"
                + ";epoch=" + epoch + ";period=" + period + ";source=" + source
                + ";read_count=" + reads + ";first_gate=" + firstStatus
                + ";last_gate=" + lastStatus + ";candidate=" + candidate
                + ";setter=" + setter + ";selected_item=" + selected
                + ";selected_ds=" + selectedDataSource
                + ";selected_ds_status=" + selectedDataSourceStatus
                + ";selected_media_id=" + selectedMediaId
                + ";selected_title=" + selectedTitle
                + ";selected_artist=" + selectedArtist
                + ";selected_album=" + selectedAlbum
                + ";snapshot_title=" + snapshotTitle
                + ";snapshot_artist=" + snapshotArtist
                + ";snapshot_album=" + snapshotAlbum
                + ";metadata_relation=" + metadataRelation()
                + ";metadata_proof=UNATTRIBUTED_UNTIL_FULL_IDB_GATE"
                + ";thread=OTHER";
        }
        String metadataRelation() {
            if ("NONE".equals(selectedTitle) || "NONE".equals(selectedArtist)
                || "NONE".equals(snapshotTitle) || "NONE".equals(snapshotArtist)) return "INSUFFICIENT";
            return selectedTitle.equals(snapshotTitle) && selectedArtist.equals(snapshotArtist)
                ? "DISPLAY_MATCH_NOT_PROOF" : "DISPLAY_DIFFERENT_NOT_PROOF";
        }
        String graph() {
            return "event=A1_530_IDB_FACTORY_TOPOLOGY;origin=READ_ONLY_REFERENCE_SCAN"
                + ";epoch=" + epoch + ";period=" + period + ";source=" + source
                + ";" + topology + ";proof=NONE;thread=OTHER";
        }
    }

    private A1530IdBSessionAudit() { }

    private static String token(Object x) {
        return x == null ? "NONE" : Integer.toHexString(System.identityHashCode(x)).toUpperCase(java.util.Locale.ROOT);
    }
    private static String word(String x) {
        if (x == null || x.isEmpty()) return "NONE";
        String clipped = x.length() > 120 ? x.substring(0, 120) : x;
        return clipped.replaceAll("[^A-Za-z0-9_.$-]", "_");
    }
    private static String label(String x) {
        if (x == null || x.isEmpty()) return "NONE";
        String clipped = x.length() > 80 ? x.substring(0, 80) : x;
        try { return URLEncoder.encode(clipped, "UTF-8"); }
        catch (java.io.UnsupportedEncodingException unavailable) { return "NONE"; }
    }
    private static String name(Object x) {
        return x == null ? "NONE" : word(x.getClass().getName());
    }
    private static Frame frame(Object period, Object source, long epoch) {
        Frame probe = new Frame(period, source, epoch);
        Frame result = FRAMES.get(probe.key);
        if (result != null) return result;
        if (FRAMES.size() >= MAX_FRAMES) {
            FRAMES.remove(FRAMES.keySet().iterator().next());
            framesEvicted++;
        }
        FRAMES.put(probe.key, probe);
        return probe;
    }

    /** Data from the actually selected read; metadata remains unverified. */
    static synchronized void observeSelected(Object period, Object source, Object selected,
        long epoch, String creator, String setterId, String gate, String mediaId,
        String title, String artist, String album,
        String snapshotTitle, String snapshotArtist, String snapshotAlbum) {
        reads++;
        if (selected != null) selectedReads++;
        Frame f = frame(period, source, epoch);
        f.reads++;
        if (f.reads == 1) f.firstStatus = word(gate);
        f.lastStatus = word(gate);
        f.candidate = word(creator);
        f.setter = word(setterId);
        if (selected != null) {
            f.selected = token(selected);
            f.selectedMediaId = label(mediaId);
            f.selectedTitle = label(title);
            f.selectedArtist = label(artist);
            f.selectedAlbum = label(album);
        }
        f.snapshotTitle = label(snapshotTitle);
        f.snapshotArtist = label(snapshotArtist);
        f.snapshotAlbum = label(snapshotAlbum);
        String category = word(gate);
        FAILURES.put(category, FAILURES.getOrDefault(category, 0L) + 1);
        if (FAILURES.size() > 24)
            FAILURES.remove(FAILURES.keySet().iterator().next());
    }

    /** Exact child-birth observation is captured before a selected Period exists. */
    static synchronized void observeChild(Object source, long epoch, Object child,
        Object parent, Object derived, Object descriptor, Object factory,
        String birthStatus, boolean callProofExact) {
        childEvents++;
        String key = epoch + ":" + token(source);
        if (CHILD_EVIDENCE.containsKey(key)) return;
        if (CHILD_EVIDENCE.size() >= MAX_FRAMES) {
            CHILD_EVIDENCE.remove(CHILD_EVIDENCE.keySet().iterator().next());
            childEvictions++;
        }
        CHILD_EVIDENCE.put(key, "event=A1_530_IDB_CHILD_EVIDENCE;epoch=" + epoch
            + ";source=" + token(source) + ";child=" + token(child)
            + ";parent=" + token(parent) + ";derived=" + token(derived)
            + ";descriptor=" + token(descriptor) + ";factory=" + token(factory)
            + ";birth_status=" + word(birthStatus)
            + ";call_proof_exact=" + callProofExact + ";proof=OBSERVED_ONLY;thread=OTHER");
    }

    /** Dedicated source/Period/DataSource state, separate from the noisy main trace. */
    static synchronized void observeSelectedDataSource(Object period, Object source, long epoch,
        Object dataSource, String status) {
        preparedEvents++;
        Frame f = frame(period, source, epoch);
        f.selectedDataSource = token(dataSource);
        f.selectedDataSourceStatus = word(status);
    }

    private static final class Refs {
        final ArrayList<Object> values = new ArrayList<>();
        int matching, visited, unavailable;
        String sample = "NONE";
    }
    private static Refs references(Object owner, Object expected, int cap) {
        Refs r = new Refs();
        if (owner == null) return r;
        int edges = 0;
        StringBuilder sample = new StringBuilder();
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                    || field.getType().isPrimitive()) continue;
                if (++edges > cap) { r.unavailable++; break; }
                r.visited++;
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (value == expected && expected != null) r.matching++;
                    if (value != null && value != owner && r.values.size() < cap) r.values.add(value);
                    if (sample.length() < 490) {
                        if (sample.length() > 0) sample.append(',');
                        sample.append(word(field.getName())).append(':').append(token(value));
                    }
                } catch (Throwable ignored) { r.unavailable++; }
            }
            if (edges > cap) break;
        }
        if (sample.length() > 0) r.sample = sample.toString();
        return r;
    }

    /** Inspects only recorded, exact-source reference witnesses; no method calls on vendor objects. */
    static synchronized void observeFactory(Object period, Object source, long epoch,
        Object nested, Object childFactory, Object outer, Object descriptor,
        Object dataSource, Object parentItem, Object derivedItem,
        boolean issuerExact, boolean producerExact) {
        factoryProbes++;
        Frame f = frame(period, source, epoch);
        if (!"NOT_REACHED".equals(f.topology)) return;
        Object typedTarget = null;
        int typedFields = 0;
        int inaccessible = 0;
        try {
            ClassLoader loader = nested == null ? null : nested.getClass().getClassLoader();
            Class<?> contract = loader == null ? null : Class.forName("CC2$a", false, loader);
            if (contract != null) {
                for (Class<?> c=nested.getClass(); c != null && c != Object.class; c=c.getSuperclass()) {
                    for (Field field : c.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()
                            || field.getType() != contract) continue;
                        if (++typedFields > 1) break;
                        try { field.setAccessible(true); typedTarget = field.get(nested); }
                        catch (Throwable ignored) { inaccessible++; }
                    }
                    if (typedFields > 1) break;
                }
            }
        } catch (Throwable ignored) { inaccessible++; }
        Refs nestedRefs = references(nested, childFactory, MAX_FIELDS_PER_OBJECT);
        Refs outerRefs = references(outer, nested, MAX_FIELDS_PER_OBJECT);
        Refs targetRefs = references(typedTarget, childFactory, MAX_FIELDS_PER_OBJECT);
        int depth2Paths = 0, depth2Inspected = 0, depth2Truncated = 0;
        for (Object neighbor : nestedRefs.values) {
            if (depth2Inspected >= MAX_GRAPH_EDGES) { depth2Truncated++; break; }
            if (neighbor == childFactory || neighbor == nested) continue;
            Refs second = references(neighbor, childFactory,
                Math.min(12, MAX_GRAPH_EDGES - depth2Inspected));
            depth2Inspected += second.visited;
            depth2Paths += second.matching;
            depth2Truncated += second.unavailable;
        }
        graphScanErrors += inaccessible + nestedRefs.unavailable + outerRefs.unavailable
            + targetRefs.unavailable + depth2Truncated;
        f.topology = "nested=" + token(nested) + ";nested_type=" + name(nested)
            + ";child_factory=" + token(childFactory) + ";child_type=" + name(childFactory)
            + ";outer=" + token(outer) + ";outer_type=" + name(outer)
            + ";typed_target=" + token(typedTarget) + ";typed_target_type=" + name(typedTarget)
            + ";typed_fields=" + typedFields + ";typed_equals_child=" + (typedTarget == childFactory)
            + ";nested_direct_child_edges=" + nestedRefs.matching
            + ";typed_target_direct_child_edges=" + targetRefs.matching
            + ";nested_two_hop_child_paths=" + depth2Paths
            + ";outer_direct_nested_edges=" + outerRefs.matching
            + ";nested_sample=" + nestedRefs.sample + ";typed_sample=" + targetRefs.sample
            + ";outer_sample=" + outerRefs.sample
            + ";descriptor=" + token(descriptor) + ";data_source=" + token(dataSource)
            + ";parent_item=" + token(parentItem) + ";derived_item=" + token(derivedItem)
            + ";issuer_exact=" + issuerExact + ";producer_exact=" + producerExact
            + ";unreadable_or_truncated=" + (inaccessible + nestedRefs.unavailable
                + outerRefs.unavailable + targetRefs.unavailable + depth2Truncated)
            + ";reference_scope=BOUNDED_DEPTH_2_NOT_ACCEPTANCE";
    }

    /** Export bypasses the routine log tail and priority-ring eviction. */
    static void writeTo(OutputStream out) throws IOException {
        ArrayList<String> copy = new ArrayList<>();
        synchronized (A1530IdBSessionAudit.class) {
            copy.add("event=A1_530_IDB_AUDIT_SECTION;origin=OWNER_EXPORT;status=BEGIN;thread=OTHER");
            copy.add("event=A1_530_IDB_AUDIT_SUMMARY;reads=" + reads
                + ";selected_reads=" + selectedReads + ";factory_probes=" + factoryProbes
                + ";child_events=" + childEvents + ";child_retained=" + CHILD_EVIDENCE.size()
                + ";child_evicted=" + childEvictions + ";selected_ds_events=" + preparedEvents
                + ";retained_frames=" + FRAMES.size() + ";evicted_frames=" + framesEvicted
                + ";graph_scan_inaccessible=" + graphScanErrors
                + ";proof=NONE_UNTIL_EXISTING_EXACT_GATE;thread=OTHER");
            for (Map.Entry<String, Long> failure : FAILURES.entrySet())
                copy.add("event=A1_530_IDB_GATE_HISTOGRAM;gate=" + failure.getKey()
                    + ";calls=" + failure.getValue() + ";thread=OTHER");
            for (String child : CHILD_EVIDENCE.values()) copy.add(child);
            for (Frame f : FRAMES.values()) { copy.add(f.result()); copy.add(f.graph()); }
            copy.add("event=A1_530_IDB_AUDIT_SECTION;origin=OWNER_EXPORT;status=END;thread=OTHER");
        }
        for (String line : copy) out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
    }
}
