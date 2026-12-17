# CELIKOM Android — A1-411 / private 24025573 Start–Stop candidate

**P0 still OPEN — no acoustic confirmation on HONOR 50.** This is a narrow correction after owner-rejected 24025572, not a player redesign.

## Evidence
The owner-provided private `CELIKOM-A1-Diagnostics-1797538759564.txt` (not committed) confirms `V24025572`, an ordinary successful current FileInfo DTO PATCHED, followed by two failed STOP DTO restores and two failed START DTO reapplies. The button path reselected Source anyway, causing AudioTrack/codec flushes and owner-reported audible jumps; the new selected positive ORIGINAL/ALT reads were not observed. See [verified analysis](A1-410-24025572-OWNER-DIAGNOSTIC-FAIL-20261217.md). Do **not** substitute the earlier diagnostic.

## Minimal A1-411 changes
1. `CelikoFileInfoResponsePatcher.java`: retain only a bounded strong in-memory reference to patched original FileInfo DTO for current-song toggle, maximum 16 snapshots with TTL 15 minutes. A Retrofit response DTO is otherwise eligible for garbage collection as soon as its callback ends, despite its committed CELIKOM URL continuing to play. Keep original exact signed numeric TrackID, field-change conflict protection and signed URL validation.
2. `ExitCallsiteWitness.java`: after explicit STOP, reselect the **existing publisher** Source only if restoration returned a positive count. After START and a signed grant, reselect only if repatching returned a positive count. If no DTO changed, never cause the purposeless source reset/codec flush; report click failure without inventing success. Gate/future-track semantics kept.
3. Fixed category `A1_411_DTO_TOGGLE_BLOCKER` on failed current song clicks distinguishes no retained DTO, mismatched exact signed TrackID, already toggled state, mutated fields, and failed write without logging TrackID, URL, token or account data.
4. Added JVM GC/DTO restoration and negative tests; updated source contract tests. No changes to native audio engine, decoder, PCM, playback position, Source/DataSource construction, authorization, other A1-404/A1-405 work, Wave, notifications, or web panel.

## Unresolved criterion
This patch can make the original in-memory FileInfo reversible. It does **NOT** prove that the original publisher Source selector re-reads this DTO into the currently selected new stream. Even successful new Source selection can flush the codec. The required same-song **audible** ORIGINAL ↔ CELIKOM at current continually advancing position remains unverified until owner HONOR 50 listening. If this candidate fails, diagnose the exact `A1_411_DTO_TOGGLE_BLOCKER`, `A1_410_OWNER_DTO_SWITCH`, new Source/Period and positive opened URL read; do not call the issue solved or use a new audio pipeline.

## Build and installation
Private signed UPDATE_EXISTING **24025573** of `pro.celikom.yandex.nativeclonelab`; no uninstall/reset, no publication. Signer must match SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Only distribute on build+tests+signer success. Private GitHub Actions artifact; raw diagnostic and XAPK stay local.

**Manual owner test:** while confirmed CELIKOM audio is audible, Stop must immediately reveal actual Yandex original on the same continually advancing song; Start must reveal CELIKOM without reset or jump. Verify after several toggles, not just status label. If either fails, P0 remains open.

The Actions build is intentionally opt-in only, triggered by an explicit owner test marker. No production or Store.
