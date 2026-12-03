# CELIKOM Android A1 — Wzi normalization and M0 identity (2026-12-03)

## Scope and retained evidence

This is a bounded static continuation using only retained sanitized #170gpr reports:
- #15607792063 — focused method/callsite/field-origin report;
- #15645969107 — raw instruction/register traces.

No publisher APK/XAPK/DEX was downloaded again. No device access, Android runtime mutation, official Yandex modification, or Proxy activation occurred.

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Validator: tools/android-native-gate1/a1_retained_wzi_normalization_identity_gate.py
- Workflow: .github/workflows/android-a1-offline-ledj-selection-gate.yml
- **CI #47073221108 — SUCCESS**
- Sanitized artifact **#15702752582**: celikom-a1-offline-ledj-lkc6-datasource-chain-gate
- Verdict: STATIC_WZI_IDENTITY_CONDITIONAL_ON_LAL8_NORMALIZATION

## 1. Exact conditional branch inside Lal8.c

The Wzi passed into Lyzt.y/U reaches Lal8.c as its Wzi parameter in register v1. Lal8.c does not unconditionally preserve that reference.

Raw instructions from #15645969107 show:

1. PC 155 constructs a configured Lnzi object from the current Llzi value.
2. PC 158 reads the incoming Wzi object's Lnzi field.
3. PC 160 calls Lnzi.equals(configuredLnzi, inputWzi.Lnzi).
4. PC 164 executes if-nez and branches directly to PC 180 when the comparison is true.
5. PC 180 calls the selected Lq9j.c(Wzi) provider with register v1.

There are therefore two paths:

### Lnzi values are equal

The branch jumps directly from PC 164 to PC 180. Register v1 still contains the original setter Wzi. The provider receives the exact same object reference.

### Lnzi values differ

Execution falls through to PC 166:
- Wzi.a() converts the original Wzi into a Lezi adapter;
- Lal8 updates the Lezi object's Llzi configuration;
- Lezi.a() allocates a new Lwzi object at PC 60, initializes it at PC 102, and returns it at PC 105;
- the new Wzi replaces register v1 and is passed to the provider at PC 180.

**This is a real object reconstruction, not just a changed field on the original object.** The provider argument can be either the original setter Wzi or a newly allocated Wzi, depending on the Lnzi.equals result.

## 2. Provider source classes preserve the Wzi they receive

The retained constructor and getter evidence proves that each of these provider source classes stores its Wzi constructor parameter and returns the same field from e():

| Provider source | Constructor receives Wzi | e() returns same field |
|---|---:|---:|
| Lf7f — HLS | Proven | Proven |
| Lp28 — DASH | Proven | Proven |
| Lllt — SmoothStreaming | Proven | Proven |
| Lgpq — RTSP | Proven | Proven |

This means the source's e() result is the exact Wzi object received from Lal8's provider call. The provider does not reconstruct another Wzi in this getter path.

## 3. M0 timeline path — HLS, SmoothStreaming and RTSP

For HLS, SmoothStreaming and RTSP, the retained callsite/field evidence closes the timeline path:

1. The source's B()/z() timeline builder calls its own e() getter.
2. That exact Wzi return is passed into an Lnts timeline-window constructor.
3. Lnts stores the Wzi in field token 481e975c7fe0c582c56d.
4. Lnts.m() reads that same field and passes it as parameter 1 to Lg5v.b().
5. The raw Lg5v.b() trace checks the Wzi parameter for null. When non-null, it copies the exact parameter register into the Lg5v Wzi field; only a null value uses the static default.
6. That Lg5v field has identity token 34322aa1892b4c1e932f.
7. Ls93.M0() reads that exact field and returns the Wzi.
8. Lyzt.M0() returns the result from Ls93.M0().

Therefore, for these three provider paths, M0 returns the exact Wzi reference carried by the source timeline, provided the source Wzi is non-null.

## 4. What this proves about setter → M0 identity

For HLS, SmoothStreaming and RTSP:

- If Lal8.c's Lnzi comparison is equal, the provider receives the original setter Wzi, and the M0 path returns that same reference.
- If the Lnzi comparison is unequal, Lal8.c constructs a new Wzi, the provider stores that new reference, and the M0 path returns the reconstructed reference instead of the original setter object.

So **M0 Wzi === setter Wzi is conditional, not guaranteed**.

For DASH, the source constructor/e() getter identity is proven, but the DASH timeline-to-M0 Wzi path has not yet been closed.

## 5. Still UNKNOWN

1. Which Lnzi.equals branch is taken for the actual test track **«Как в 2010-м» — Тотемы и Ямыч, «Восточный округ»**.
2. Which provider type is selected for that playback.
3. DASH timeline-to-M0 Wzi propagation.
4. Runtime-selected Lavn source item and its index.
5. Runtime-selected Ledj SampleStream/MediaPeriod child.
6. Exact Track → Queue item → local file identity.
7. Active Lkg8 current-delegate object after URI-scheme dispatch and first open/read.
8. Strict selected-SampleStream → Extractor/Renderer/DecoderInputBuffer boundary.

## 6. Next action

- Do not repeat the broad DEX census or the now-closed Lal8/Lezi/provider e() static pass.
- Continue the Track → Queue item → local-file identity bridge using retained artifacts.
- The remaining runtime fact is the Lnzi.equals branch and actual provider type for the current playback. A compatible read-only runtime host would be needed to observe those object identities. The current module-only LibXposed APK cannot attach to the unmodified official Yandex through ordinary installation.
- Keep Factory fallback and Proxy dormant until selected-child, current-delegate, and Track/Queue/local-file identities are proven.
- No APK build or installation is authorized by this static gate. Do not send an unusable module-only APK for an ordinary install.
- ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 remains baseline; BETA48 NAV68 remains untouched. No second player, PCM/AudioTrack path, Play Protect/signature/auth/DRM bypass, or official Yandex modification.
