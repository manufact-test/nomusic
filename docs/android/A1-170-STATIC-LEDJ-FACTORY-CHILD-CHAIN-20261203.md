# CELIKOM Android A1 — #170 static source-child → SampleStream → Factory paths (2026-12-03)

## Scope

This is a focused continuation of the retained signed #170gpr reports. It does not re-download publisher binaries and does not change the official Yandex app, BETA74, BETA48 NAV68, Play Protect, authentication, DRM, or playback.

Evidence inputs already retained in GitHub Actions:
- #15607792063 — 170gpr-source-renderer-boundary.json.
- #15645969107 — chromasync-identity-edges.json.
- #15654275911 — earlier retained copy of the same focused identity report.

The offline validator is tools/android-native-gate1/a1_retained_ledj_selection_gate.py, workflow .github/workflows/android-a1-offline-ledj-selection-gate.yml. It verifies the seven core index/selection edges from those JSON artifacts only. CI #47059308784 passed; a follow-up #47059394377 is fixing retained report artifact publication.

## 1. Exact source-child array created by Lal8.c

Lal8.c(Wzi) creates one Lt9j[] source-child array and passes that same array to Lgdj.<init>(Lt9j[]):

- Slot 0 is written from the return of Q9j.c(Wzi) (the content-type-selected inner provider). This is an exact return-to-array write, not a URI/name guess.
- The same array also receives new Lnro and Lvus source objects at additional computed indices.
- The array register passed to Lgdj.<init> is the same register used by all three array writes.
- Lgdj stores the constructor's Lt9j[] argument in its own exact source-child field (slot 21940).

This means the inner Q9j source, Lnro and Lvus are siblings in one composite source, not interchangeable names for one source.

## 2. Exact child-index propagation into playback streams

The static edge is now closed:

1. Lgdj.o(Lr9j,Lud8,J) reads its stored Lt9j[] source array.
2. For each index i, it calls that source child's Lt9j.o(...) and stores the returned Lv1j MediaPeriod in the period array at the same index i.
3. That exact Lv1j[] array is passed to Ledj.<init>(Lr47,[J,Lv1j[]) and stored as Ledj’s all-child period array (field slot 19023).
4. Ledj.a(TrackSelection[],...,SampleStream[],...,position) calls Lv1j.a(...) on child periods taken from that array.
5. For each non-null returned SampleStream, Ledj.a writes an IdentityHashMap entry mapping the exact stream object to child index i (map field slot 19025).
6. The same index i is used to add the corresponding child period to an active-child list; Ledj.a persists that list as a separate active Lv1j[] field (slot 19031).

The key point: **a runtime SampleStream can be mapped to its exact source-child index by object identity and the IdentityHashMap value**. No title, artist, URI, queue label or equals() comparison is needed.

This is static code evidence. It does not tell us which child index was selected in an actual playback session.

The timeline-side composite uses a separate dynamic mapping: Lavn.m(ILg5v;J)Lg5v calls Lxkw.d([IIZZ)I with its own int[] mapping field, then uses the returned child index to select an Lh5v child timeline and the corresponding child UID. The exact callsite and field origins are documented in [A1-170-LAVN-TIMELINE-CHILD-DISPATCH-20261203.md](A1-170-LAVN-TIMELINE-CHILD-DISPATCH-20261203.md). A separate retained-artifact gate now proves the static source-object lineage from Lyzt.S0/Lwxo through Lfxc → Liaj/Lwmi → Lexc → Lavn child timeline, and from the same Lwxo to its original Lgdj → Ledj MediaPeriods. The two index spaces remain different layers; the runtime-selected Lavn child has not yet been correlated with the active inner Ledj SampleStream child.

## 3. Shared Le48 Factory instance and source paths

### Exact shared Factory identity

The previous uncertainty about whether the inner provider and outer branches use the same Le48 object is now resolved by the retained #170 constructor trace:

- Lal8 constructs one concrete Lkc6 instance (which implements Le48) and stores it in its own Le48 field (slot 823).
- During the same Lal8 constructor, the exact Lm98 field used later by Lm98.i is read and compared by reference with the Lal8 Le48 value. If the references differ, the same register holding the Lal8 Le48 value is written into that Lm98 field; if they are already identical, the write is skipped. Provider caches are cleared on the update path.
- Lm98.i reads that exact field (same stable field identity token) and passes it into Lwk8 constructors. Lwk8.get reads its stored Le48 field and passes it to Lal8.f(Class,Le48).
- Therefore the inner content-type-selected MediaSource.Factory path and the outer Lnro/Lvus branches share the **same original Lkc6/Le48 object reference**. This is reference-flow proof, not a same-type assumption.

### Inner content-type-selected MediaSource.Factory

- Lm98.i(contentType) selects a provider from its content-type map. The retained class constants identify HLS, SmoothStreaming, DASH and RTSP MediaSource.Factory branches.
- Lwk8.get passes the shared Le48 object to Lal8.f(Class,Le48). Lal8.f uses reflective construction and returns the Q9j MediaSource.Factory interface.
- Lal8.c(Wzi) calls Q9j.c(Wzi) on the selected provider; the returned Lt9j source becomes source-child slot 0.

The exact concrete class parameter chosen at runtime is still not observed. The static hook candidate for the ChromaSync-style Factory Proxy is Lal8.f(Class,Le48).

### Outer Lnro and Lvus branches

- Lal8.c passes the same original Le48/Lkc6 reference into both Lnro.<init> and Lvus.<init>.
- Lnro.o reads its stored Le48, calls Le48.a() to obtain Lm48, then passes that DataSource into Lkro.<init>.
- Lvus.o passes its stored Le48 into Luus.<init>; Luus.q later calls Le48.a() to obtain Lm48 and invokes Lm48.p(...).

These are sibling source-creation paths using the same original Factory object. However, replacing the Le48 argument only at Lal8.f would wrap the inner MediaSource.Factory path; it would not automatically replace the Le48 reference already held by the outer Lnro/Lvus siblings. Do not choose broader mutation scope until the runtime-selected child is known.

### DataSource and DataSpec contract

The bounded wrapper/open-read continuation is recorded separately in [A1-170-LKC6-LM48-OPEN-READ-CHAIN-20261203.md](A1-170-LKC6-LM48-OPEN-READ-CHAIN-20261203.md). Raw instructions from retained artifact #15645969107 now prove selector 2 → Lkg8, the stored Laj8 delegate receiver, and the exact Ldj8 base DataSource passed into Lkg8. The active Lkg8 current-delegate object after URI-scheme dispatch remains UNKNOWN.

- Le48.a() returns Lm48. The #170 DataSource contract exposes open as b(La58):long, read(byte[],int,int):int, close(), getUri(), response headers and a transfer-listener method.
- La58's retained constructor shape is (Uri, uriPositionOffset, httpMethod, httpBody, headers, position, length, key, flags). The two longs after headers are passed in order into the HTTP open path as position and length.
- NativeDataSpecRangeReader now resolves the obfuscated position/length fields by constructing a synthetic in-memory DataSpec with distinct sentinel values. It opens no URI and performs no network I/O. JVM CI #47061333314 passed its exact field-calibration tests.
- NativeProxyDataSourceFactory already matches the Le48/Lm48 factory/DataSource method shapes. The new DataSpec adapter is not yet wired into NativeHookEntry, and the Proxy remains dormant.

## 4. What is proven and what is not

**Static chain closed**

- Lal8 child source array → Gdj stored source array.
- Source array index i → same-index Lv1j period.
- Ledj child period → exact SampleStream identity → child index i.
- Inner MediaSource.Factory and outer Lnro/Lvus source paths share the same exact original Lkc6/Le48 Factory reference.

Still UNKNOWN:

- Runtime-selected child index for the current audio session.
- Exact source object selected at that index.
- Which source child is selected in an actual playback session.
- Which runtime-selected child reaches Lkc6.a(), and which current delegate Lkg8 installs after URI-scheme dispatch for that playback.
- Exact first DataSource open/read object for the selected stream.
- Exact first DataSource open/read object for the selected stream.
- Track → queue item → local file exact identity.
- Strict selected-stream → decoder boundary.

**Proxy activation remains NO-GO.** No new runtime hook or audio mutation was activated in this pass.

## 5. Next exact work

1. A supported runtime host is still required to observe Ledj.a on the exact #170gpr playback process. The compiled read-only LibXposed module cannot attach to the unmodified official app by ordinary installation. The previous Rootless LSPatch test was a separate CELIKOM test app; it does not authorize patching/reinstalling official Yandex. Do not touch the owner's installed Yandex or Play Protect.
2. When a permitted host exists, observe Ledj.a after the original call: map non-null SampleStream identities through the exact IdentityHashMap to child index, then resolve that index against the Lgdj source-child array. Record only counts and indices.
3. The bounded Lkc6.a() → Lm48 wrapper/open-read pass is now closed at the static register level: selector 2 → Lkg8; stored Laj8 → Le48.a(); exact base DataSource Ldj8 → Lkg8. See [A1-170-LKC6-LM48-OPEN-READ-CHAIN-20261203.md](A1-170-LKC6-LM48-OPEN-READ-CHAIN-20261203.md). Do not repeat it. Only the runtime current-delegate choice after URI-scheme dispatch remains open.
4. Add the exact Lal8.f(Class,Le48) HookSpec contract and wire NativeDataSpecRangeReader only as a dormant dependency. Keep the actual Factory replacement disabled until Track→Queue→local-file identity and the selected child are proven.
5. Until a permitted runtime host exists, continue only with retained sanitized artifacts. No broad DEX census, no new publisher download and no patch/reinstall of official Yandex.

BETA74 baseline and BETA48 NAV68 acoustic archive remain untouched.
