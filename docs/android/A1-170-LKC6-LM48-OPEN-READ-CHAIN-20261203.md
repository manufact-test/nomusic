# CELIKOM Android A1 — Lkc6 → Lm48 wrapper/open-read trace (2026-12-03)

## Scope and evidence

This is a bounded continuation of the retained signed #170gpr reports. It uses only retained sanitized report **#15607792063** and the raw focused method-instruction artifact **#15645969107**. No publisher APK/XAPK/DEX was downloaded again; no broad DEX census, device access, Android runtime mutation, or official Yandex modification occurred.

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Offline validator: tools/android-native-gate1/a1_retained_lkc6_datasource_chain_gate.py
- Workflow: .github/workflows/android-a1-offline-ledj-selection-gate.yml
- **CI #47070267396 — SUCCESS**
- Sanitized artifact **#15701732796**: celikom-a1-offline-ledj-lkc6-datasource-chain-gate
- Verdict: STATIC_LKC6_SELECTOR_AND_LM48_WRAPPER_CHAIN_PROVEN
- Twelve static edges pass. Five runtime/identity edges remain UNKNOWN.

## 1. Lal8 creates Lkc6; selector and delegate register joins are now proven

The retained constructor/callsite evidence shows:

1. Lal8.<init> allocates a concrete Lkc6 object and passes that object as the Le48 argument to its own constructor.
2. Lkc6 implements Le48.
3. Lkc6(Context) allocates Laj8 and passes that exact object to Lkc6(Context,Leef).
4. Leef extends Le48; Laj8 implements Leef.
5. The constructors write selector field token 9f238b23f401fd934de9 to integer **2** and store the Leef constructor parameter in field slot 26191.

The raw Lkc6.a() trace in retained artifact #15645969107 closes the previously missing register edges:

| PC | Instruction-level evidence | Meaning |
|---:|---|---|
| 0 | Read field 26189 into v0 | Selector field |
| 2 | Read field 26191 into v1 | Stored Leef/Factory delegate |
| 4 | Read field 26190 into v2 | Context |
| 6 | packed-switch v0 | The switch consumes the exact selector register |
| 9 | new-instance Lkg8 | Default/fall-through branch |
| 15 | Le48.a() with receiver v1 | Exact stored Leef object is the Factory receiver |
| 19 | Lkg8.<init> with registers [v0, v2, v1] | The exact Le48.a() result in v1 becomes Lkg8's base Lm48 |

The packed-switch payload at PC 52 has keys 0 and 1:
- key 0 → PC 37 → Llc6;
- key 1 → PC 23 → Lyx6;
- selector value 2 matches neither key and therefore takes the default path at PC 9 → Lkg8.

**Conclusion:** for the Lal8-created Lkc6 instance using this constructor, the selected wrapper is **Lkg8**. The stored Leef object is the receiver of Le48.a(), and that call's exact result is passed into Lkg8. The previous “selected wrapper UNKNOWN” and “receiver NO_REACHING_DEFINITION” statements are superseded by this raw-register proof.

## 2. The exact base DataSource entering Lkg8 is Ldj8

The constructor/field evidence joins the chain:

- Lkc6's stored Leef field contains the exact Laj8 object allocated by Lkc6(Context).
- Laj8.a() returns a newly allocated Ldj8 as Lm48.
- Lkc6.a() invokes Le48.a() on that stored Laj8 reference.
- The exact returned Lm48 is passed as Lkg8 constructor parameter 1.
- Lkg8 stores that constructor parameter in base-source field token 806a0d93cb0f602841ae.

Therefore **Ldj8 is the exact base HTTP DataSource supplied to this Lkg8 wrapper**, not merely an unrelated candidate.

The Ldj8 method summaries show:
- HTTP connection creation through URL.openConnection();
- connection setup and input-stream acquisition;
- byte reads through InputStream.read([BII);
- close/disconnect handling.

## 3. Lkg8 open/read/close and URI-scheme dispatch

Lkg8 implements Lm48 and has two distinct Lm48 fields:

- Base source field: 806a0d93cb0f602841ae, initialized from the Laj8.a() result (Ldj8).
- Current delegate field: d493a638a019b628ed5f, used by open/read/close.

Exact wrapper-level calls:

- Lkg8.b(La58;)J — open; delegates Lm48.b(La58) at PC 311 through current-delegate field d493...
- Lkg8.read([BII)I — delegates Lv38.read([BII)I at PC 5 through the same field d493.... Lm48 extends Lv38.
- Lkg8.close() — delegates Lm48.close() through the same field d493....

The current-delegate field is not a fixed alias of the base-source field:

- Lkg8.b() writes the current-delegate field nine times.
- It reads the incoming DataSpec URI scheme twice and branches through multiple wrapper/source candidates before the final Lm48.b() call.
- Thus the **base source is known (Ldj8), but the actual current delegate after open-time URI dispatch remains UNKNOWN** for the target playback.

## 4. Alternate local-file branch — do not confuse it with selector 2

Llc6 is a concrete Lm48 implementation. Its open method constructs a FileInputStream(File), and its read method delegates to InputStream.read([BII).

However, Llc6 is reached by packed-switch key **0**, not selector value 2. It is an alternate local-file-capable branch in Lkc6.a(), not the wrapper selected by the Lal8-created Lkc6 instance described above. Do not claim that selector 2 selects Llc6.

Lyx6 is the key-1 alternate wrapper. Its open/read/close methods delegate through its own Lm48 state.

The local-file DataSource path needed for ChromaSync's Track → Queue → local-file binding must still be established for the actual selected source. The mere presence of Llc6 does not close that identity bridge.

## 5. What is now closed

- Lal8 creates the concrete Lkc6 Factory implementing Le48.
- Lkc6(Context) creates and stores the exact Laj8 Leef delegate and sets selector 2.
- Lkc6.a() reads selector field 26189 into v0 and packed-switch consumes v0.
- Selector 2 takes the default branch and returns Lkg8; key 0 returns Llc6; key 1 returns Lyx6.
- Lkc6.a() reads the stored Leef field 26191 into v1 and invokes Le48.a() on v1.
- The exact Le48.a() result is passed in v1 to Lkg8.<init>.
- Laj8.a() returns Ldj8, so Ldj8 is the exact base Lm48 stored by Lkg8.
- Lkg8 open/read/close use the same current-delegate field slot, distinct from its base-source field.
- Lkg8 can replace its current delegate during URI-scheme dispatch.

## 6. Exact unresolved edges — do not fill by inference

1. Runtime-selected Lavn timeline child and Ledj.a() SampleStream/MediaPeriod child, including their cross-composite identity.
2. Actual Lkg8 current-delegate object after URI-scheme dispatch for the target playback.
3. First active DataSource open/read object belonging to the selected SampleStream.
4. ChromaSync-equivalent Track → Queue item → local file exact reference identity.
5. Strict selected-SampleStream → Extractor/Renderer/DecoderInputBuffer boundary.
6. Same-object current-item M0() Wzi → setter Wzi identity.

The retained artifacts now contain the raw Lkc6.a() instruction/register stream; this part is closed. Do not repeat it or download Yandex again.

## 7. Next action

- Do not repeat the Lkc6 selector/delegate pass or broaden the DEX census.
- Continue from the remaining selected-child and queue/file identity gaps using retained artifacts only.
- A runtime proof, if later authorized through a compatible host, should observe Ledj.a() after the original call, resolve SampleStream identity to child index through its IdentityHashMap, then observe Lkg8.b()/read() object identity for that same selected source. Record only object/class identity and child index; no title, URI, headers, media bytes or private song data.
- Keep the original Factory fallback and Proxy dormant until selected-child identity and Track/Queue/local-file identity are proven.
- No APK build or installation is authorized by this static gate. The existing read-only module-only APK remains a packaging artifact, not a usable audio trial.
- ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 remains baseline; BETA48 NAV68 remains untouched. No second player, PCM/AudioTrack path, Play Protect/signature/auth/DRM bypass, or official Yandex modification.
