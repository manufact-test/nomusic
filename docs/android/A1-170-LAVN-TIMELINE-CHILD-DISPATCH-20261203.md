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

## Static source-object lineage from Lavn to Ledj — now proven

The retained raw instructions close the object lineage between the outer Lavn timeline and the inner Ledj MediaPeriod tree:

1. Lyzt.S0 passes the exact Lwxo object returned by Lyzt.f1 into Lfxc.S0.
2. Lfxc.S0 places its exact Lt9j parameter into Collections.singletonList and passes that same list to Lfxc.E1.
3. Lfxc.E1 forwards the same list parameter to Lfxc.k1.
4. Lfxc.k1 retrieves the exact Lt9j list element and passes it to Liaj.<init>.
5. Liaj constructs Lwmi from that exact Lt9j object.
6. Lwmi calls Lt9j.s() and Lt9j.e() on the same source reference to obtain its timeline and Wzi.
7. Lexc stores that Lwmi instance and its Lumi timeline; Lexc.a() returns the stored timeline.
8. Lfxc stores Lexc in its child list and Lfxc.H passes that exact list into the Lavn constructor.
9. Lavn's constructor calls Laaj.a() on each Lexc entry to populate its child-timeline array. Lavn.m() later chooses one of those timelines through Lxkw.d() and the returned dynamic child index.
10. The already-proven Lwxo wrapper stores the exact original Lgdj source and delegates source operations to it. Lgdj.o() creates the inner MediaPeriod array and passes it to Ledj; Ledj.a() maps SampleStream object identity to the inner child index.

Therefore the outer Lavn timeline child and the inner Ledj MediaPeriod tree are linked by the **same source-object lineage**:

\`Lavn child → Lexc → Lwmi → exact Lwxo → exact original Lgdj → Ledj child MediaPeriods\`

This does not make the two child indices equal. They belong to different layers: Lavn selects an engine-level source item; Ledj selects a child source/MediaPeriod inside that item's Lgdj composite.

Offline retained-artifact gate:
- **CI #47073933269 — SUCCESS**
- Artifact **#15703725324**
- Verdict: STATIC_LAVN_TO_LEDj_SOURCE_LINEAGE_PROVEN
- Eleven static edges passed.
- Runtime-selected Lavn child, runtime-selected Ledj child, and their active playback correlation remain UNKNOWN.

Do not equate Lavn child index and Ledj child index merely because both are integers.

## Exact runtime observation point

A read-only observation can capture the timeline-side child index without logging track metadata:

- Enter Lavn.m and retain the Lavn receiver plus its exact int[] mapping-array reference (field token 581b).
- During that same call/thread, observe Lxkw.d only when its first argument is reference-identical to that captured mapping array; record its returned integer as the timeline child index.
- Observe Ledj.a after the original call and map non-null SampleStream objects through the exact IdentityHashMap to MediaPeriod child indices.
- Correlate these two values only after proving the actual Lavn child list and Ledj period array refer to the same source-child lineage for the session. Use Wzi/child object reference evidence where available; do not use title, URI or equals() as a substitute.
- Observe Lkg8.b/read only after the selected Ledj child and its source path are known, recording DataSource class/object identity and open/read counts only.

The exact runtime-selected Lavn index and Ledj index remain **UNKNOWN**. Their static source-object lineage is proven, but the runtime-selected outer child has not yet been correlated with the active inner SampleStream child. No HookSpec or runtime hook is activated by this document.

## Next action and constraints

The next useful step requires a permitted read-only runtime host. The existing module-only LibXposed APK cannot attach to the unmodified official Yandex merely by ordinary installation. Do not patch/reinstall official Yandex or touch Play Protect. Do not download Yandex again to recover already-missing raw instructions.

Keep Proxy dormant until the current-track Wzi identity, selected Lavn child, selected Ledj SampleStream child, active DataSource first open/read, and ChromaSync Track → Queue item → local-file identity are all proven.

ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 remains baseline; BETA48 NAV68 remains untouched. No second player, PCM/AudioTrack path, signature/auth/DRM bypass or official Yandex modification.
