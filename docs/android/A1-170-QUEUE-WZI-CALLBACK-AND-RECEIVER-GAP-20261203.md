# CELIKOM Android A1 — queue Wzi callback and receiver identity gap (2026-12-03)

## Scope and retained reports

Bounded review of already-retained artifacts #15598775487, #15607792063, #15645969107 and #15654275911. No publisher package/DEX download, no broad census, no device access, no Android runtime mutation and no official Yandex modification.

## 1. Lzaj.f is a queue-Wzi-to-player callback candidate

The focused report #15607792063 shows:

- Lzaj.f receives parameter 0 as an interface object of type Lc0n.
- It receives parameter 1 as an Lz4j container.
- It reads Wzi elements from the Lz4j.Lglf list through List.get() at two callsites. The list field identity token is 65f9cc194d319589d19c; Lz4j also has a separately read int field token f4662ae996ef199bdb6e and long field token 0e256b55cd78588ec9f9.
- It passes the same list to Lc0n.J0(List) and Lc0n.q0(List,int,long), and passes individual Wzi elements to Lc0n.U(Wzi) and Lc0n.y(Wzi,long).
- It calls Lc0n.T0(20) twice as part of the same callback.
- All these calls use the exact same parameter-0 Lc0n receiver.

This is a queue-update payload path, not merely an isolated Wzi setter. It proves that Wzi list entries from Lz4j are forwarded to a player-contract object. It does **not** prove where the list was populated or which concrete player object is passed as parameter 0.

## 2. Lc0n hierarchy and current-item engine

The retained class hierarchy shows:

- Ls93 is an abstract implementation of Lc0n and defines the current-item M0 path.
- Lfxc is a concrete final engine class extending Ls93.
- Lyzt stores an Lfxc instance returned by Lawc.a() in its player-engine field.
- Lyzt.M0() delegates to Ls93.M0() on that stored Lfxc object.
- Lyzt.U(Wzi) and Lyzt.y(Wzi,long) pass their exact Wzi method parameter into the Lq9j.c(Wzi) provider field, then route the resulting source into the same Lfxc engine.

The bounded signed #170gpr census in #15654275911 reports eight classes assignable to Lc0n: La1n, Lfxc, Liln, Lnwi, Lro7, Lwxc, Lyzt and Lzs8. The interface type alone therefore cannot identify Lzaj.f's concrete receiver.

There are also wrapper candidates:
- Liln delegates M0 and U/y through the same stored Lc0n field token cd1c99b6fae6b99ea180.
- Lwxc delegates M0 and U/y through the same stored ExoPlayer field token cb23c8e5c72a7e6c6d3e.

These wrappers preserve a single underlying delegate for getter and setter calls. However, the retained report does not identify which wrapper, if any, is the actual Lzaj.f parameter-0 object.

## 3. Exact missing receiver edge

Artifact #15598775487 reports no proven method-handle invocation path for Lzaj.f. Its method-handle path list is empty and actual runtime invocation is false.

Therefore the critical join remains open:

\`Lzaj.f parameter-0 (Lc0n) → actual runtime object → Lyzt/Lfxc current-item engine\`

Do not infer that the receiver is Lfxc merely because Lfxc extends Ls93 and implements Lc0n. Do not infer that it is Liln or Lwxc merely because those wrappers forward getter and setter methods through the same field.

The second missing edge is the writer/producer of Lz4j.Lglf. The retained focus shows reads and setter forwarding, but not the list's construction or the origin of its Wzi elements.

## 4. Separate Lo4y → Lnro Wzi path — do not mistake it for the main audio item

Artifact #15598775487 identifies a direct caller of Lo4y.c(Lxfs,Ljgv,Wzi): Llky.invokeSuspend. Its Wzi argument comes from Lo4y.d(Ljgv).

The focused method summary for Lo4y.d shows it reads fields from Ljgv and URI/configuration objects, then calls Lwzi.c(Uri) and allocates a new Wzi on a separate path. Lo4y.c passes that Wzi into Lnro.<init>, and Lnro stores the exact Wzi parameter; Lnro.e() returns that stored reference.

This is a real sibling source path, but it is not proof of the main provider child:
- Lal8/Lgdj child slot 0 is the selected content-type provider source.
- Lnro is an additional sibling child in the Lgdj composite.
- Lgdj.e() returns child slot 0's e() result, not Lnro.e().

So the Lo4y/Lnro Wzi must not be substituted for the current-item Wzi from M0 or the Wzi passed into Lyzt.y/U.

## 5. Wzi identity string and local-file binding requirements

The retained Wzi model census (#15598775487) shows that Lwzi is a custom value object, not a Media3 MediaItem subclass. Its constructor accepts a String as parameter 0 and stores it in field token 5201c32f69ff02a2ef8d. The equals() and hashCode() methods both read that same String field.

The Lal8 normalization copy path preserves the original Wzi String field while rebuilding the Wzi object. This makes the string a stable value component across the clone path, but the retained evidence does **not** establish that it is the CELIKOM track ID, Yandex track ID, album ID or edition. Do not label it trackId without a runtime or source-level semantic join.

The current NativeProxyDataSourceFactory.Binding contract requires an exact triple:
- trackId
- albumId
- edition

The active playback Wzi has not yet been linked to that triple or to a concrete local file path.

Prior diagnostics contained a mismatch between a TRACK_CHANGED ID (78608850) and the ID processed by the replacement path (48592121). Neither value is verified as the Yandex/CELIKOM library ID for **«Как в 2010-м»**. Do not reuse either as this track's binding.

## 6. What remains to close Track → Queue → local file

1. Identify the writer/producer of Lz4j.Lglf and the origin of its Wzi elements.
2. Prove the concrete object supplied as Lzaj.f parameter 0, and whether it is the same Lfxc engine or a wrapper delegating to that engine.
3. Link the selected queue Wzi to the exact Lwxo/Lgdj source object used for the active track.
4. Link that track/queue identity to the local file record used by CELIKOM.
5. Link the selected Lavn child, selected Ledj SampleStream child, Lkg8 current delegate and first active open/read for that same playback.

Current acoustic verification track when a real test APK is available: **«Как в 2010-м» — Тотемы и Ямыч, «Восточный округ»**.

## 7. Constraints

- Do not repeat closed source-child, Ledj, Lkc6 selector, or Lal8/Lezi Wzi-normalization passes.
- Do not download Yandex again to recover absent method-handle or Lz4j writer instructions.
- Keep Proxy dormant until Track → Queue → local-file identity and the selected active DataSource are proven.
- The current module-only LibXposed APK cannot attach to unmodified official Yandex by ordinary installation. Do not send it as a normal installable diagnostic APK.
- ChromaSync Clone 3.0.1 remains the architecture reference. BETA74 baseline and BETA48 NAV68 archive remain untouched. No second player, PCM/AudioTrack path, Play Protect/signature/auth/DRM bypass, or official Yandex modification.
