# CELIKOM Android A1 — Lavn timeline child dispatch (2026-12-03)

## Scope

Bounded analysis of the already-retained signed #170gpr sanitized report #15607792063. No publisher package/DEX download, no broad census, no runtime changes, no APK build and no device access.

## Exact timeline-side child dispatch

The retained method/callsite evidence identifies the timeline-side dispatch point:

- Method: Lavn.m(int, Lg5v, long): Lg5v
- Descriptor: (ILg5v;J)Lg5v;
- The method calls Lxkw.d(int[], int, boolean, boolean): int at PC 5.
- Its first argument is the Lavn-owned int[] field token 581bb624991eeca8ae17.
- The returned integer is used as the index into the Lavn-owned Lh5v[] child-timeline field token e4d8fd023ab16b3aecff.
- At PC 20, that exact array element receives the Lh5v.m(int, Lg5v, long) call.
- The same returned index is used to read the Lavn-owned Object[] child-UID field token 2df0c620d3573b8714e0 when constructing the child/global UID Pair.

Therefore, Lavn.m does not simply forward the incoming global window index. It maps the global index through Lxkw.d and uses the returned dynamic child index to select the concrete child timeline and its UID.

## Relationship to the MediaPeriod/SampleStream side

The already-proven MediaPeriod path is separate:

1. Lgdj.o iterates the source-child array Lt9j[] using index i.
2. It calls Lt9j.o for that child and stores the returned Lv1j MediaPeriod at the same index i.
3. It reads the corresponding Lh5v timeline child using the same loop index i.
4. It passes the resulting period array into Ledj.
5. Ledj.a maps each returned SampleStream object to its exact MediaPeriod child index i in an IdentityHashMap.

This proves that the Lgdj source/timeline/MediaPeriod construction preserves its own child index. It does **not** by itself prove that the separately maintained Lavn child index is numerically or referentially identical to the Ledj child index. Lavn is constructed from the Lfxc child ArrayList and its own Lbns mapping state; no direct static reference join from that list to the Ledj child-period array is present in the retained report.

Do not equate Lavn child index and Ledj child index merely because both are integers or happen to have the same value in a synthetic test.

## Exact runtime observation point

A read-only observation can capture the timeline-side child index without logging track metadata:

- Enter Lavn.m and retain the Lavn receiver plus its exact int[] mapping-array reference (field token 581b).
- During that same call/thread, observe Lxkw.d only when its first argument is reference-identical to that captured mapping array; record its returned integer as the timeline child index.
- Observe Ledj.a after the original call and map non-null SampleStream objects through the exact IdentityHashMap to MediaPeriod child indices.
- Correlate these two values only after proving the actual Lavn child list and Ledj period array refer to the same source-child lineage for the session. Use Wzi/child object reference evidence where available; do not use title, URI or equals() as a substitute.
- Observe Lkg8.b/read only after the selected Ledj child and its source path are known, recording DataSource class/object identity and open/read counts only.

The exact runtime-selected Lavn index, Ledj index and their cross-composite identity remain **UNKNOWN**. No HookSpec or runtime hook is activated by this document.

## Next action and constraints

The next useful step requires a permitted read-only runtime host. The existing module-only LibXposed APK cannot attach to the unmodified official Yandex merely by ordinary installation. Do not patch/reinstall official Yandex or touch Play Protect. Do not download Yandex again to recover already-missing raw instructions.

Keep Proxy dormant until the current-track Wzi identity, selected Lavn child, selected Ledj SampleStream child, active DataSource first open/read, and ChromaSync Track → Queue item → local-file identity are all proven.

ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 remains baseline; BETA48 NAV68 remains untouched. No second player, PCM/AudioTrack path, signature/auth/DRM bypass or official Yandex modification.
