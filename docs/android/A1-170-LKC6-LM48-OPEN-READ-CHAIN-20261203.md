# CELIKOM Android A1 — Lkc6 → Lm48 wrapper/open-read trace (2026-12-03)

## Scope and evidence

This is a bounded continuation of the retained signed #170gpr source-renderer report. It uses only the already-retained sanitized JSON artifact **#15607792063** (170gpr-source-renderer-boundary.json). No publisher APK/XAPK/DEX was downloaded again; no broad DEX census, device access, Android runtime mutation, or official Yandex modification occurred.

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Offline validator: tools/android-native-gate1/a1_retained_lkc6_datasource_chain_gate.py
- Workflow: .github/workflows/android-a1-offline-ledj-selection-gate.yml
- **CI #47066787663 — SUCCESS**
- Sanitized artifact **#15699747601**: celikom-a1-offline-ledj-lkc6-datasource-chain-gate
- Verdict: STATIC_LKC6_LM48_WRAPPER_CHAIN_PARTIALLY_PROVEN
- Nine static edges passed. Seven exact identity/runtime edges remain UNKNOWN.

## 1. Lal8 creates the concrete Lkc6 Factory

The retained constructor/callsite evidence shows:

1. Lal8.<init> allocates a concrete Lkc6 object and passes that object as the Le48 argument to its own constructor.
2. Lkc6 implements Le48.
3. The Lkc6(Context) constructor creates Laj8, then calls Lkc6(Context,Leef) with that exact new Laj8 object.
4. Leef extends Le48; Laj8 implements Leef.
5. The two constructors write selector field token 9f238b23f401fd934de9 to integer **2**. Lkc6.a() reads that same field and contains a packed switch with keys 0 and 1.
6. The retained return-origin summary lists three concrete Lm48 wrapper return candidates: Lkg8, Lyx6, and Llc6.

**Important limit:** the retained sanitized report does not join the selector field read to the switch's register 0, nor map switch target PCs 37/23 to the three return sites. So the Lal8-created instance's selector value is proven as 2, but the selected Lkc6.a() wrapper is still **UNKNOWN**. Do not silently assume that it returns Lkg8.

## 2. Lkg8 is a real Lm48 wrapper with a dynamic delegate

One Lkc6.a() branch is statically shown to:

- call Le48.a(), receiving an Lm48;
- pass that exact call result into Lkg8.<init>(Context,Lm48).

The receiver of the Le48.a() call itself has NO_REACHING_DEFINITION in the retained report. The constructor proves that Laj8 was installed as the Leef/Le48 delegate of Lkc6, but the current report does **not** prove that this stored Laj8 field is the receiver register at that Le48.a() call. Keep that join open.

The Lkg8 class implements Lm48 and has two distinct source fields:

- Base source field: 806a0d93cb0f602841ae, written by its constructor from parameter 1 (Lm48).
- Current delegate field: d493a638a019b628ed5f, used by the open/read/close methods.

Exact wrapper-level calls:

- Lkg8.b(La58;)J — open; delegates Lm48.b(La58) at PC 311 through current-delegate field d493...
- Lkg8.read([BII)I — delegates Lv38.read([BII)I at PC 5 through the **same** field d493.... Lm48 extends Lv38.
- Lkg8.close() — delegates Lm48.close() through that same field d493....

The current-delegate field is not a fixed alias of the base-source field:

- Lkg8.b() writes the current-delegate field nine times.
- It reads the incoming DataSpec URI scheme twice and branches through multiple wrapper/source candidates before the final Lm48.b() call.
- Therefore the exact underlying DataSource object is chosen during open-time URI dispatch; the retained static report does not identify which delegate object was active for a real track.

This closes the **wrapper method/field contract**, not the runtime object identity.

## 3. Concrete DataSource implementations found in the wrapper family

### HTTP candidate: Laj8 → Ldj8

Laj8.a() returns a newly allocated Ldj8 as Lm48. The Ldj8 method summaries show:

- HTTP connection creation through URL.openConnection();
- connection setup and input-stream acquisition;
- byte reads through InputStream.read([BII);
- close/disconnect handling.

This is a concrete HTTP DataSource candidate. However, because the receiver of Lkc6.a()'s Le48.a() call is not joined to the stored Laj8 field, do **not** claim that Ldj8 is the actual base object returned on the current path.

### Local-file candidate: Llc6

Llc6 is another concrete Lm48 implementation. Its open method constructs a FileInputStream(File), and its read method delegates to InputStream.read([BII). It also has an Lm48 fallback path.

This proves that a local-file DataSource implementation exists among the Lkc6.a() return candidates. It does not prove that the current track or selected child uses it.

### Additional wrapper: Lyx6

Lyx6 is also a concrete Lm48 implementation. It stores an Lm48 delegate and routes open/read/close through that delegate with its own Lfy6 state.

## 4. What is now closed

- The concrete Lkc6 Factory created by Lal8 and its selector-field value are identified.
- Lkc6.a()'s three possible concrete Lm48 return wrappers are identified.
- One branch's Le48.a() result is proven to flow into the Lkg8 constructor.
- Lkg8 open/read/close use the same current-delegate field slot.
- The Lkg8 open path can replace that delegate based on URI scheme.
- Concrete HTTP and local-file DataSource implementations are identified in the candidate wrapper family.

## 5. Exact unresolved edges — do not fill by inference

1. Lkc6 stored Leef field → exact receiver register of Le48.a() in Lkc6.a() (reported as NO_REACHING_DEFINITION).
2. Selector field read → packed-switch register 0 → target PC → exact Lkg8/Lyx6/Llc6 return-site mapping.
3. Runtime-selected Lkc6.a() wrapper branch.
4. Actual Lkg8 current-delegate object after URI-scheme dispatch.
5. Runtime-selected Lavn timeline child and Ledj.a() SampleStream/MediaPeriod child.
6. First active DataSource open/read object belonging to that selected SampleStream.
7. ChromaSync-equivalent Track → Queue item → local file exact reference identity.

The existing sanitized artifact contains method/callsite summaries but not the raw Lkc6.a() instruction/register stream needed for items 1–2. The repository and current working directory contain no retained publisher APK/DEX. Per the explicit guardrail, **do not download Yandex again** just to recover these instructions.

## 6. Next action

- Do not repeat this static pass or broaden the DEX census.
- If the already-downloaded signed DEX becomes available locally without a new publisher acquisition, trace only the two missing Lkc6.a() register joins above.
- Otherwise, the next meaningful proof requires a permitted read-only runtime host: observe Ledj.a() after the original call, resolve returned SampleStream identity to child index through its IdentityHashMap, then observe Lkg8.b() and Lkg8.read() object identity for that same selected child. Record only object/class identity and child index; no title, URI, headers, media bytes or private song data.
- Keep the original Factory fallback and Proxy dormant until selected-child identity and Track/Queue/local-file identity are proven.
- No APK build or installation is authorized by this static gate. The existing read-only module-only APK remains a packaging artifact, not a usable audio trial.
- ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 remains baseline; BETA48 NAV68 remains untouched. No second player, PCM/AudioTrack path, Play Protect/signature/auth/DRM bypass, or official Yandex modification.
