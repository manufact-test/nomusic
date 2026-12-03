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

## 3. Factory paths — keep the instances separate

### Inner content-type-selected provider

- Lwk8 stores a Le48 Factory field (slot 45388); its get() reads that same field.
- Lwk8.get() passes the value to Lal8.f(Class,Le48) in its provider branches.
- Lal8.f uses reflective construction and returns a Q9j provider.
- Lm98.i(contentType) selects a provider through its content-type map and obtains the Q9j instance.
- Outer Lal8.c(Wzi) calls Q9j.c(Wzi) on that selected provider; the returned Lt9j source becomes source-child slot 0.

The sanitized evidence does not establish the concrete class passed to the reflective constructor or prove that this inner provider's Le48 object is reference-identical to the outer Lal8 object's factory.

### Outer Lnro and Lvus branches

- The outer Lal8 constructor stores its own Le48 field (slot 823).
- Lal8.c passes that exact field reference into both Lnro.<init> and Lvus.<init>.
- Lnro.o reads its stored Le48, calls Le48.a() to obtain Lm48, then passes that DataSource into Lkro.<init>.
- Lvus.o passes its stored Le48 into Luus.<init>; Luus.q later calls Le48.a() to obtain Lm48 and invokes Lm48.p(...).

These are two additional statically visible Factory→DataSource paths. Their presence does not mean either is the selected audio source.

## 4. What is proven and what is not

**Static chain closed**

- Lal8 child source array → Gdj stored source array.
- Source array index i → same-index Lv1j period.
- Ledj child period → exact SampleStream identity → child index i.
- Three candidate Factory paths are identified and kept separate.

Still UNKNOWN:

- Runtime-selected child index for the current audio session.
- Exact source object selected at that index.
- Whether inner and outer Le48 Factory references are the same object.
- Which Le48 instance created the first active Lm48 DataSource.
- Exact first DataSource open/read object for the selected stream.
- Track → queue item → local file exact identity.
- Strict selected-stream → decoder boundary.

**Proxy activation remains NO-GO.** No new runtime hook or audio mutation was activated in this pass.

## 5. Next exact work

1. A supported runtime host is still required to observe Ledj.a on the exact #170gpr playback process. The compiled read-only LibXposed module cannot attach to the unmodified official app by ordinary installation. The previous Rootless LSPatch test was a separate CELIKOM test app; it does not authorize patching/reinstalling official Yandex. Do not touch the owner's installed Yandex or Play Protect.
2. When a permitted host exists, observe Ledj.a after the original call: map non-null SampleStream identities through the exact IdentityHashMap to child index, then resolve that index against the Lgdj source-child array. Record only counts and indices.
3. Follow only the selected source object's exact Le48 reference to the first Lm48 DataSource open/read. Do not assume the three Factory paths share identity.
4. Until those runtime joins are available, continue only with bounded analysis of the retained artifacts. No broad DEX census and no new publisher download.

BETA74 baseline and BETA48 NAV68 acoustic archive remain untouched.
