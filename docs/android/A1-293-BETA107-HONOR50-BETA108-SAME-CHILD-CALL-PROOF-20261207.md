# A1-293 — HONOR 50 BETA107 failure → BETA108 exact same-Child-call proof

Date: 2026-12-07. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## BETA107 owner diagnostic: FAIL (acoustic)

Owner confirmed "не работает". The private TXT was analyzed locally; do not commit, publish or quote its private raw contents.

- Authentic build `NAV_V107_Y2025_CHILD_IDENTITY_ACTIVE_NESTED_COROUTINE_READONLY` seen. ALT open one, 29,379 positive reads, close one, no ALT I/O failure; signed MP3 grant valid.
- `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE=EXACT_SUCCESSFUL_SETTER_ALBUM` was seen **before** original Child returned.
- On the same child return: `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` and `CHILD_MEDIAITEM_IDENTITY_MISSING` persist. `ORIGINAL_CHILD_COROUTINE_ITEM_EXACT_CURRENT_SCOPE=FEW`; `EXACT_NESTED_SCOPE=NONE`, `ITEM_MISSING=FEW`.
- B107 scoped downstream Renderer: `LIVE_PERIOD_OTHER_SOURCE_OTHER=FEW`, `LIVE_PERIOD_EXACT=NONE`, `S08_RENDERER=MISSING` for both sessions, `SOURCE_FIRST=NOT_CONNECTED`. Codec AAC observed; MPEG decoder config NONE.
- The first open is original, and the producer's alternate reads are **not** verified as the currently consumed SampleStream. Do not equate ALT read counts or platform AudioTrack play with audible ALT.

## Narrow BETA108 change

The original `lLb.if` hook intercept already executes the signed pre-return Child descriptor and successful selected setter/Album bridge, then calls `chain.proceed()` exactly once and observes its returned Ir8 child. A cross-frame or historical coroutine lookup is unnecessary and failed on the phone: the *same invocation frame* can carry a strictly authenticated local witness.

- Mint `StageBAudioEvidence.OriginalChildCallProof` **only** after `EXACT_SUCCESSFUL_SETTER_ALBUM`, with the exact current successful setter generation and same original item, descriptor, wrapper, Track, Album/token and source.
- Hold this proof only in the signed original Child hook's local variable across the unchanged `chain.proceed()`. After return, the Mode0 setter/child and original birth checks accept it **only** if all Java references and generation still match the exact current successful original setter tuple. A different item, descriptor, source, Track, Album/token, generation, missing bridge, ambiguous source or changed tuple fails closed.
- The old coroutine identity path remains unchanged as fallback for its strictly valid active frame. No new hooks, no global identity authority or latest-item heuristic. No change to source/byte admission, publisher current Period/Timeline, queue, edition, DataSource, PCM/AudioTrack or decoder. `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- New finite counters: `B108_CHILD_CALL_PROOF_PINNED`, `B108_CHILD_CALL_PROOF_ACCEPTED`, `B108_CHILD_CALL_PROOF_REJECTED`. This is a **read-only provenance fix**, not a claim of audible substitution.
- Java regression: proof survives a closed coroutine under a different same-source frame, and the same birth without proof, a different descriptor and a later generation remain rejected. Old BETA107 duplicate active-frame rejection remains in place.

## Gates and owner release

- Source implementation and tests committed on the existing branch; verify JVM Java+Python regressions, Android #170 compile (if relevant), genuine Android13 ARM64/ARMv7 publisher-first/clone-second, stable owner signer and `UPDATE_EXISTING`.
- If and only if all required gates pass, use the existing autonomous `[export-beta-audio]` workflow to deliver `CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk` in a **private unpublished DRAFT** with verified SHA/provenance.
- Install over BETA107 on HONOR 50; no uninstall or app data wipe. Play target «Как в 2010-м» and send private TXT plus audible result. Compare B108 proof counters and B107 original-birth failure against S08 and SOURCE_FIRST. Native CI PASS alone is not acoustic proof.
- No changes to Windows, main, payment, Chrome Store, architecture #120/HOST0, public release or repo visibility.

**At document creation: source/CI and private delivery still require verification. Never present BETA108 APK as ready before a verified CI/export receipt.**

## VERIFIED BETA108 PRIVATE DRAFT OWNER DELIVERY — 2026-12-07

- Export-trigger and exact built source SHA: `00ab75624d8e9075f3c79b3c0f8ecb5119be9e9a`.
- Main GitHub Actions [#47875825550](https://github.com/manufact-test/nomusic/actions/runs/47875825550), attempt 1: **completed/success**, JVM issuer/Stage B/fail-closed gate PASS; actual native Android 13 ARM64/ARMv7 publisher-first/clone-second gate PASS; owner signing same certificate confirmed (`same_own_signing_certificate=true`). Separate renderer JVM [#47875562127](https://github.com/manufact-test/nomusic/actions/runs/47875562127) **SUCCESS**; Android #170 read-only compile [#47875562402](https://github.com/manufact-test/nomusic/actions/runs/47875562402) **SUCCESS**.
- Native runtime verdict remains `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`: source/build/native success does **not** prove acoustic replacement.
- Verified private **unpublished DRAFT release ID `472653686`**, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-bf58d1ce2d5f19a1196c
- Verified exact asset [CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-bf58d1ce2d5f19a1196c/CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk); size `71,811,052` bytes; GitHub digest and runner SHA-256 both `3245919fe93f00859624e9c6f246628959055a77b9fb1d0ab8a2729f13e92386`.
- Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. No public release and no repo visibility change.
- Install **UPDATE_EXISTING over BETA107** on HONOR 50, without uninstall or clearing data. Play exact track «Как в 2010-м» from the start; owner reports audible original vs alternate and sends new PRIVATE diagnostic TXT. Never store phone TXT in GitHub.
- **Next step is owner-side listening and B108 diagnostic analysis; do not claim acoustic success or start BETA109 until that new TXT is received.**
