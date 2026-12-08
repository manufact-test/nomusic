# CELIKOM Android A1 — Next Chat

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest code checkpoint (source/test changes): `fe16fdc4ec191901c608d241198b0fbd07556adb`  
The current branch tip is this documentation handoff, committed after that code checkpoint.

## Read first

1. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`
2. `docs/android/A1-309-MODE0-FINITE-FIRSTOPEN-LOCAL-SEEK-MAPPING-20261208.md`
2. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`
3. `docs/android/A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md`
4. `docs/android/A1-308-EXACT-MEDIAPLAYER-URI-PRODUCER-NEGATIVE-RESULT-20261208.md`
5. `docs/android/A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md`
6. `docs/android/A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`

## Verified current state

- F_ckCensor's exact #120 Retrofit response-constructor strategy has been compared with CELIKOM. LibXposed API 102 can hook constructors, but the competitor's audio mutation depends on a prohibited Cipher pass-through and its TrackId is not bound to CELIKOM's exact selected Track/Album/edition/source generation. No response mutation, error rescue, cache/SQL patch or counter-only observer was added. See A1-310.
- ARM13 runs `48131574511` and `48132026693` have now completed SUCCESS; their verdict remains `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. No owner APK was published and the owner handset was untouched.
- The live #120 mode-0 Child → class-backed Factory → DataSource → local-file path was compared with the retained ChromaSync 3.0.1 implementation.
- The concrete finite-first-open and local-seek mismatch is fixed in code commit `dae06e602f2ffd7cf6be6314dfd26d18f076506e`.
- Focused JVM and packaged Android module compile gates passed; exact run IDs are in A1-309.
- ARM13 smoke runs `48131574511` and `48132026693` were still in progress at the time this handoff was written. Check their status before repeating them.
- No owner APK was exported or published. The owner acoustic path is not accepted.

## The only remaining product blocker

A production publisher-side producer is still missing for the complete original receipt:

- original publisher Track ID;
- semantic Album ID;
- edition ID;
- original duration;
- all tied to the same exact original Track, Album, Player Source and generation.

The current selected-source provider fails closed without that receipt. ChromaSync's queue/file mapping does not provide these Yandex-specific publisher fields. Do not invent them or treat server album/edition data as original publisher proof.

## Work rules

- Continue from the current live HEAD. Never reset to an older checkpoint or discard existing changes.
- Work competitor-led: inspect the exact ChromaSync node, port the smallest corresponding behavior into the existing architecture, then run the focused tests. If a real defect remains, return to the competitor instead of inventing another design.
- Do not repeat the completed mode-0/Factory/DataSource comparison or the finite-first-open/seek fix.
- Do not weaken identity, source, generation, signed-grant, sealed-file or receipt gates.
- Do not start a broad DEX/MediaPlayer/MediaExtractor metadata audit. Do not create diagnostic APKs or BETA109 until the publisher receipt producer and source admission are real.
- No progress reports to the owner; continue implementation and testing, and return only when there is a concrete result or the single precise blocker.


## Supplementary competitor reference — F_ckCensor Android

Compatibility result: `A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`. Keep the F_ckCensor response hook as a research reference only; do not port its Cipher pass-through, synthetic error rescue or SQLite mutation.

Before any F_ckCensor-specific module work, read:
- `docs/android/A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md`
- `docs/android/CELIKOM-COMPETITOR-ANDROID-RESEARCH-DOSSIER-20261208.md` sections 5–7.

This is a supplementary competitor path, not a replacement for the mandatory A1-299 execution contract. Evaluate the exact #120 Retrofit/file-info response boundary and whether it can be connected to the existing authorized local-file/DataSource route while preserving every identity, publisher receipt, signed grant, sealed-file, ORIGINAL fallback, Next, seek and selected-Renderer gate. Start with a read-only witness; do not copy F_ckCensor GPL code or its LSPatch wrapper. Do not implement its sentinel-key/Cipher pass-through path under the current A1 restrictions. Do not broaden into metadata/account features or cache/SQL mutation without a demonstrated defect and focused regression.

## Deferred post-mobile legal/source-copy gate — do not execute yet

After the owner confirms a fully working Android replacement in the original Yandex player, freeze the exact release APK/component manifest and reopen `docs/android/A1-POST-MOBILE-GPL-REVIEW-AND-MANUAL-SOURCE-COPY-GATE.md` **before any public release or distribution**. The chosen workflow is one static, versioned folder copied manually by the owner to a separate GitHub repository. No mirror, no sync, no second working copy. This is a future release-preparation gate, not a current technical task or reason to stop A1 development.
