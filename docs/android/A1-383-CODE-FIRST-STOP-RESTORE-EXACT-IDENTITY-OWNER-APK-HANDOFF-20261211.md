# A1-383 — CODE-FIRST HANDOFF: EXACT TRACK IDENTITY, STOP/RESTORE AND OWNER APK

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Last verified branch HEAD before this handoff document:** `ab8886241823261cb09f5dd31019ea960f423afb`  
**Latest Android code HEAD:** `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

This document supersedes the old first-message instructions in A1-380. It is an execution handoff, not a request to repeat the investigation.

## 1. What the owner actually needs

A1-378 was tested and rejected. The owner reports four linked failures:

1. The correct current song title is visible in the CELIKOM panel and Android notification shade, but the app says the song is unknown/not loaded.
2. Suggest/Upload are still offered for a song that already exists in CELIKOM. Duplicate submissions must be impossible in both UI and native handlers.
3. Stop does not stop the replacement audio.
4. Restore original does not restore the original Yandex version.

The floating logo also needed adjustment, but the current A1-381 source already implements dragging and persisted coordinates. Do not spend the next session redoing the logo.

The owner does **not** need another report explaining these failures. The owner needs a corrected private APK that can be installed as an update to the existing HONOR 50 installation and tested once.

## 2. Existing evidence — do not start the investigation again

The complete owner diagnostic is already in the private Library:

`CELIKOM-A1-Diagnostics-1797013354274.txt` — 2,613 lines, about 236 KB.

The raw file must stay in the private Library; the GitHub repository is public. Do not ask the owner to upload it again.

The verified evidence and line references are recorded in `A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`:

- L123: current-song MediaSession observer is ready.
- L401: identity is UNKNOWN; L404: an EXACT_TRACK_ID appears later. Correct metadata display therefore does not prove that every subsystem uses the same identity.
- L419: one PRESENCE_OK exists; L823–824: a later presence request fails as CANCELLED.
- L608/L618/L719/L797: FileInfo requests/responses can report REQUEST_TRACKID_MATCH while the response is RESPONSE_NOT_ELIGIBLE; body categories include BODY_OTHER / BODY_CLASS_QU8 with HTTP_2XX. L608 also reports AUDIO_FCK_PARSE_RESPONSE_HOOK = NO_MATCHING_METHOD.
- L503/L618/L719/L797: original source join is NOT_JOINED.
- L439–440: current child Period/factory/source and first-open DataSource are not attested.
- L822–824: Stop/Restore report SOURCE_TRACK_ID_MISMATCH and NO_EXACT_CURRENT_SOURCE.
- L841: a related Start flow also reports CURRENT_GRANT_NOT_READY.

These are already established facts. Do not spend another chat re-listing them or rebuilding a generic diagnostic matrix. Inspect only the exact code methods needed to fix the path below.

## 3. What has changed since the owner supplied 6cc4905

The owner-provided starting point was `6cc4905bbf27aa3e022387fe44b5fe1445d16b92`. Four Android source commits are now on the branch:

- `0dfa398fc14859dcef206ef23268a7119b1e5047` — A1-381: prefer the actually playing MediaSession over a stale paused session; implement draggable/persisted CELIKOM logo placement without changing circle size (default moved down 24dp).
- `b1bba27f45e010afb8a30f0c380014937271b821` — make presence-request generation atomic so cancelled/stale work cannot win a race.
- `9d487a1e7739baaa3f38b9a24b90963a2a8d25a5` — only label playback as «Работает» for confirmed Yandex PLAYING; unknown playback is not falsely labelled working.
- `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8` — A1-382: bind version presence to the exact NativeCurrentSong metadata revision. A metadata revision change resets presence to unknown even when numeric Track ID stays the same; late results for the older revision must not unlock actions.

A CI-contract update is at `53c5e247423d18ab63a70cd3d1cae0dea886207a`. Handoff-document commits follow it. Check the live branch HEAD before any write. Do not reset to `6cc4905...`, `e2a4396...` or any earlier checkpoint.

**Important:** A1-381/A1-382 are useful source fixes, not owner acceptance and not proof that the full Track ID-to-source chain is fixed. Keep them. Do not revert or duplicate them.

## 4. Validation state — be exact, do not overclaim

- Local JDK 21 regression runs passed for the A1-382 changes: 56 current-song/revision cases and 16 strict Yandex Track ID link cases.
- Account/diagnostic UI CI for the A1-382 code/contract passed: run #89 (`48860998436`).
- A1-381 account/UI, read-only compile and renderer observer JVM checks have passing runs (#88, #421, and the preceding renderer JVM checks).
- Full private x64 module compile for A1-382 was queued at last check: run #135 (`48860470472`).
- The targeted publisher-first ARM13 owner-test workflow was still in progress at last check: run #1437 (`48860471343`). Its JVM issuer/proxy contract passed; native ARM13 gate had not yet completed.
- The previous ARM13 differential is **NO_GO**. Do not relabel it PASS.
- The earlier A1-378 targeted owner-test runs failed the native publisher-first gate and did not deliver a new owner APK.
- The only delivered owner candidate remains A1-378, which the owner rejected. It is a private draft, not a product release.

Before relying on any pending run, fetch its latest status. A queued/in-progress job is not a pass. If a workflow fails, fix the concrete failing check; do not suppress it or rename the verdict.

## 5. Required execution — code first, no wandering

The next chat must follow this order and produce implementation progress, not another diagnosis-only handoff.

### Step A — verify the working tree and read only the required references

1. Read this file, `docs/android/NEXT-CHAT.md`, A1-380, A1-376, the operating rules, and the existing MAINLINE-1 control-dispatch map A1-337.
2. Check the live branch HEAD and the latest workflow states. Keep the existing branch and package.
3. Inspect the diffs from `6cc4905...` through A1-382. Do not re-read every historical document or re-run the full diagnostic unless a specific missing fact blocks a code change.

### Step B — close the exact identity and presence defect

Work on the existing implementation, not a new architecture.

The invariant is one exact current-song identity, including both:
- the numeric Yandex Track ID;
- the exact `NativeCurrentSong.Snapshot.revision` that owns the visible metadata and presence result.

That identity must remain consistent through:

`selected playing MediaSession → NativeCurrentSong.Snapshot → version-status request/result → FileInfo request/response → Resolve/cache/grant → successful publisher setter → selected current Period/SLOT_B/source`.

The A1-382 UI snapshot revision guard is only the first part. Carry or validate the same revision at the relevant async boundaries so an old FileInfo/Resolve/cache/grant or presence callback cannot be attached to a newer snapshot. Keep grants isolated by exact Track ID and owner generation.

Inspect and fix the concrete FileInfo response recognition/eligibility path indicated by the existing evidence (BODY_OTHER / BODY_CLASS_QU8, NO_MATCHING_METHOD, HTTP_2XX). Do not just change a label, force a response to eligible, or hide buttons in JavaScript. Identify the actual response/body contract used by this build and make the narrowest safe parser/adapter change with regression tests. If the response cannot be safely identified, fail closed.

Presence/action contract:
- `unknown` and `checking` are not proof that no version exists; they must not enable Suggest/Upload.
- A current exact Track ID with an existing/pending/approved catalogue entry must not expose duplicate Suggest/Upload.
- Only a fresh result for the current Track ID **and current metadata revision** may decide whether an action is available.
- Native handlers must enforce the same rule as the UI. UI hiding alone is insufficient.
- Never reuse an approved grant/status from another Track ID or an older owner generation.

### Step C — make Stop and Restore operate on the exact current source

Use the existing control path and source ownership model. Do not invent a parallel player, choose a random receiver, or call a stale source.

For the exact currently playing replacement track, establish and preserve:
- current publisher Track ID;
- successful setter lineage/generation;
- selected PeriodID;
- SLOT_B;
- exact source reference;
- owner generation.

Then:
- Stop must actually stop/pause the replacement audio, not only change a UI flag or permission flag.
- Restore original must reprepare/select the original publisher source for that same exact current track and make the original audio audible.
- Verify Start/Resume in the same one-track flow so Stop does not leave playback unrecoverable.

Keep every existing fail-closed PeriodID, SLOT_B, source-reference and owner-generation guard. Do not weaken a guard merely to make a command return success. If a guard blocks the operation, fix the missing exact identity/lineage that caused the block.

### Step D — test only the acceptance scenario that matters

Add/update focused regression tests for:
- same Track ID with a new metadata revision;
- stale presence/FileInfo/Resolve response arriving after a new revision or owner epoch;
- FileInfo response body/DTO variants observed in the real diagnostic;
- exact current Track ID vs a different Track ID;
- already-present / pending / approved vs absent / unknown;
- Stop, Restore and Start dispatch requiring the same exact current source/Period.

Do not ask the owner to replay the full album. The already accepted album/audio baseline remains accepted and frozen. No VPN, mobile-network, DNS or competitor research in this task.

### Step E — deliver one private owner-test APK when the code is ready

The goal is a real testable APK, not another diagnostic APK.

Do not package until the source fix is implemented and focused tests, relevant JVM/static checks, module compilation, signer/package checks and actual DEX audit pass. Run the existing owner-test workflow and obey its release gate. If the workflow explicitly permits a manual owner-test exception while ARM13 remains NO_GO, the artifact must be clearly labelled **private owner-test / NO_GO_MANUAL_OWNER_TEST**; never present ARM13 as PASS. Do not bypass a failed compile, signer, DEX or source-safety check.

When eligible, produce exactly one unpublished private UPDATE_EXISTING candidate for the existing HONOR 50 installation. Include build provenance, SHA-256, concise Russian test instructions and the exact code commit. No publish, no merge to global main, no production rollout.

The owner should only need one focused test:
1. open Yandex Music and confirm the current track/status;
2. confirm an already-present track has no duplicate Suggest/Upload;
3. play the replacement, press Stop and confirm it is actually silent/stopped;
4. press Restore original and confirm the original version is audible;
5. press Start/Resume and confirm the replacement can be started again.

Do not ask for a new diagnostic before this test. Ask for one only if this candidate fails and its failure evidence is necessary to fix a newly exposed blocker.

## 6. Strict scope and forbidden detours

- Do not redesign MAINLINE-1, create a parallel architecture, or revisit the already accepted audio baseline.
- Do not restart the ChromaSync/competitor research or inspect more APKs. That was a separate fallback research task and is not the current blocker.
- Do not produce another long diagnosis, counter inventory, generic architecture map, or speculative list of possible causes.
- Do not change global `main`, backend/server, package identity `pro.celikom.yandex.nativeclonelab`, owner account, signer, installer/update lifecycle or production release configuration.
- Do not clear app data, uninstall, log out, create another Yandex installation, or ask the owner to repeat the same A1-378 test.
- Do not change VPN/mobile network/DNS in this cycle.
- Do not weaken PeriodID, SLOT_B, source-reference, Track ID, revision or owner-generation guards.
- Do not claim a fix from a button click, a UI label, a passing static scan or a successful build alone. Stop/Restore need real owner-device audible confirmation.
- Do not publish or deploy. Only a private owner-test update is in scope.

## 7. Definition of done for the next chat

The next chat is not done when it has explained the problem again. It is done when:

1. the source has a narrow, reviewed fix for exact Track ID + revision and FileInfo/presence;
2. duplicate Suggest/Upload is blocked in both UI and native handlers for already-present tracks;
3. Stop/Restore/Start are wired to the exact current source and all ownership guards remain intact;
4. focused regression tests and relevant CI/compile/DEX/signing gates pass;
5. one eligible private UPDATE_EXISTING APK is produced with SHA-256 and owner test instructions;
6. the owner confirms the focused audible test.

If the next chat encounters a genuine blocker, it must state the exact file/method, failing test or gate, and the smallest next code change. It must not retreat into another broad diagnostic cycle.
