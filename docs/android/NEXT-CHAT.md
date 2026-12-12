## A1-386 owner APK delivered — 12.12.2026

- Workflow run: `48962842098` — completed **success**.
- Private draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-9ab454b6c1e1adab5dcd
- APK: [CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-9ab454b6c1e1adab5dcd/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk)
- APK size: `71,966,700` bytes.
- APK SHA-256: `129c092a4b043d0efe1b2fdcfa6fa52965f06cbb34b8da8f804a3912e57df668`.
- Source branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; workflow source HEAD: `f202a1c8c1acefd5be37995508762f6928d57fb5`; Android implementation commit: `0ee29570bfe935491ccb5861d2afd45557e38b1f`.
- Persistent owner signer verified: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode is **UPDATE_EXISTING only**.
- Frozen audio baseline remains `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.

**Important runtime qualification:** the run completed using the owner-approved manual-test exception, not a native PASS. Runtime verdict remains `METRICA_READONLY_NATIVE_MAIN_NO_GO` / `NO_GO_MANUAL_OWNER_TEST`: 25 observations, 0 resumed observations, no observed fatal crash or main exit, but FileInfo and Host-0 native playback hooks were `NOT_SEEN`. No sound or account flow was tested in CI. The APK is only a private owner-test candidate; it is not a product release and the audio task is not accepted until the owner tests actual sound on HONOR 50.

Owner test: install over existing CELIKOM only. Do not uninstall, clear data or log out. Check Start (CELIKOM version), true Stop, Restore original, Next/Previous and Suggest/Upload states. Test for as long as needed; there is no five-minute limit. Russian checklist is attached as `README-A1-386-RU.txt` in the draft release.

---

## Latest owner-test gate / export correction — 12.12.2026

- Owner ARM13 run `48961358489`: `METRICA_READONLY_NATIVE_MAIN_NO_GO`. No crash or exit was observed; 25 samples, 0 resumed observations; publisher-first and persistent signer / UPDATE_EXISTING checks passed. FileInfo/Host-0 hooks were not seen. This is **not PASS** and not audio proof.
- The exact outcome matches the existing owner-approved manual-test exception for one private HONOR 50 APK. The runtime report must remain `NO_GO_MANUAL_OWNER_TEST`.
- First A1-386 export run `48962603578` failed only at the CI contract assertion because it still expected the A1-384 step and filenames. The assertion and workflow note are now aligned to A1-386; rerun with the same explicit private-export and owner-approval flags.
- No APK was created by run `48962603578`; do not reuse A1-384.

# CURRENT HANDOFF — CELIKOM Android A1 — 12.12.2026

Не начинать с нуля и не повторять карту MAINLINE-1. Продолжать с текущей ветки и code HEAD.

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `0ee29570bfe935491ccb5861d2afd45557e38b1f`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — frozen.
- Latest Restore fix: source-setter generation is captured when the unpatched original FileInfo response is observed; only a later successful setter for a different Source on the same Track ID/current selected Period/SLOT_B can complete Restore.
- Renderer JVM regressions PASS: run 48961358393.
- Account/UI policy checks PASS: run 48961358375.
- Full scoped module build PASS in owner ARM13 workflow; owner runtime gate still needs its result.
- Do not use or reinstall A1-384. The only owner candidate is a new private A1-386 draft APK produced by the updated workflow.
- Export workflow commit uses explicit owner-test flags. If ARM13 is NO_GO, manual export is constrained to the existing exact no-crash/no-resume/no-exit, publisher-first, persistent-signer, UPDATE_EXISTING exception. Any such export remains NO_GO and is only for HONOR 50 owner verification.
- No publication, no backend changes, no signer/package identity changes, no frozen baseline changes.
- Do not call the task complete until the owner confirms actual sound for Start, true Stop, original Restore, track switching and statuses.

First read:
1. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md`
2. `docs/android/A1-385-REAL-PLAYBACK-OWNER-SOURCE-RESTORE-20261212.md`
3. `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`

---

> **A1-386, продолжение 12.12.2026 (последняя проверенная точка входа).**
> Последний Android code HEAD: `25a5f64a93d4c66cfd73962ad6b31c310c63121e`; последний focused test HEAD: `448acff515df2ad811873667fffb15837a18c4e0`. Подтверждена SIGNED ExoPlayer `d.stop():void` в классе `androidx.media3.exoplayer.d` с собственным телом в pinned Yandex #120 (static-only run 48955814061). У оригинальной signed сборки есть по два конкретных callback body `onPlayFromMediaId` и `onPrepareFromMediaId` (static-only run 48955978309); НЕ доказано, что выбранная MediaSession запускает именно их или создаёт новый оригинальный Source. Теперь Restore захватывает `ReloadTicket` (строго exact media ID, advertised action) ДО `Player.stop()` и вызывает его ровно один раз после `NativeOwnerControlPlane.stop()`. Код `25a5f64`, отдельный JVM test `448acff` — PASS (run 48956172250), JVM renderer/current song/UI — PASS. Старую `d.e(source,position)` Start/Restore не используют. ARM13 гостевая среда с kernel 7.0.0-1020-azure завершилась до Android boot с exit 129 (3 попытки), поэтому нативная проверка/новая APK не подтверждены. **A1-384 отклонена, A1-386 НЕ ПРИНЯТА, новую APK не выдавать пока не закрыт runtime gate и fresh-source mechanism.** Не ходить по прежним обходам: следующий шаг — доказать конкретно original reload to fresh FileInfo/Source и реальную смену текущего Track ID/selection, затем один приватный APK HONOR50. Frozen baseline/signing/backend не трогать.
>
> **A1-386 CODE-FIRST UPDATE (12.12.2026):** Новые Android коммиты 4747551 → 6a9b6ca → 3653bd0 → 4cdcb3e; тестовые/CI коммиты 6d3995f и d9fe958. Текущий кодовый HEAD **4cdcb3e97a6b93e8c84e51f0ade9782f0ca1fb5a**. Детали: [A1-386](A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md). Реализована адресная попытка direct Exo Stop с live SLOT_B/Period/Source/Track ID, больше не reprepare того же Source на Start/Restore, UI блокирует дубли по approved grant. Pure-Java exact Stop/current-song и isolated UI тесты PASS; owner audio НЕ проверен. **ВАЖНО: подписанный Yandex runtime stop() ABI и создание действительно свежего FileInfo/Source после playFromMediaId ещё НЕ доказаны; никаких заявлений об исправленном звуке и никакой новой APK.** Следующий шаг — именно эти два узких механизма, затем один приватный APK, не очередной census.

# CELIKOM Android A1 — NEXT CHAT HANDOFF (A1-384 OWNER REJECTED)

> **Handoff A1-385 (12.12.2026) — CODE-FIRST.** Карта воспроизведения уже составлена: `docs/android/A1-385-REAL-PLAYBACK-OWNER-SOURCE-RESTORE-20261212.md`. **Не повторять этапы A/B и не выдавать новый диагностический отчёт.** Следующий чат обязан идти в конкретные `ExitCallsiteWitness.java`, `NativeRendererStreamEvidence.java`, `NativeCurrentSong.java`, `NativeOwnerControlPlane.java` и внести минимальный проверяемый кодовый патч: exact active ExoPlayer Stop → fresh Yandex original FileInfo/Source Restore → next/previous → version/playback UI state. `CelikoFileInfoResponsePatcher` меняет DTO **in-place**, поэтому старый Source не доказывает оригинал. Методы Player и поток вызова подтвердить по подписанному контракту, а не угадать. Frozen audio baseline не трогать. Последний Android code HEAD: `3768627767812a278d109e36bed2b25491ac5fec`. A1-384 OWNER REJECTED, новый APK не собран. При реальной неопределённости не выдумывать успех и не делать destructive workaround.

> **A1-385 update (12.12.2026):** Added `docs/android/A1-385-REAL-PLAYBACK-OWNER-SOURCE-RESTORE-20261212.md`. Source-backed finding: `CelikoFileInfoResponsePatcher` rewrites FileInfo **in place** and does not retain original URL/key/codec on success; reusing the same Source is NOT a proven original Restore. Real output is original Yandex ExoPlayer; selected MediaSession control path is not proven the exact owner. Exact direct Player Stop needs current SLOT_B/Period/MediaItem identity; Restore additionally needs proven fresh original Source construction. A1-384 remains owner-rejected. No new code or APK accepted. Owner baseline frozen.


Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Current branch HEAD before this handoff update:** `605396c7ee2a98641911f62754838c2fdcc4c764`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Last CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Owner APK export workflow:** #1446 / run `48880239268`, documentation-trigger HEAD `f994c59ca51294ad1c6ae6ebf40399815d8b2a2f`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## 0. First understand the current truth

**A1-384 owner APK was installed and tested on HONOR 50. OWNER REJECTED IT. The main audio controls are still broken.**

Owner's actual result:
- Floating CELIKOM circle now moves and remains in the correct position. This is the only confirmed user-visible fix.
- Pressing Stop causes Pause, not a real stop of CELIKOM replacement playback.
- Restore original does not switch audible playback back to the original Yandex version.
- CELIKOM replacement audio remains the active/audible version and cannot be reliably switched off.
- Track switching remains broken.
- UI status is wrong: while CELIKOM audio is playing, the song is represented as unknown/not approved and Suggest/Upload remain available.
- Owner reports the core behavior is essentially unchanged from the rejected earlier build.

Do not describe A1-384 as functionally ready, do not ask the owner to repeat the same test, and do not send the same APK again as a fix. The only accepted A1-384 change so far is the floating-circle positioning/drag behavior.

## 1. Critical correction to previous work

Earlier chats repeatedly inspected individual observers, MediaSession helpers and status code, but never established the complete ownership/control chain for the audio that the owner actually hears. Do not continue that loop.

The previous assistant overstated the Stop diagnosis. The Pause-before-Stop preference is a real code defect, but it is **not yet proven to be the complete root cause** of the owner failure. Fixing that line alone is not sufficient.

The next developer must answer this before changing code:

**Which exact live object is producing the CELIKOM replacement audio, and which exact command stops or replaces audio on that same object?**

No claim of understanding or fix is acceptable until this is traced end-to-end from actual source code and compared with the frozen working audio baseline.

## 2. Verified architecture facts and exact current dispatch

### Existing playback architecture

The existing MAINLINE-1 path uses the original Yandex Player/Exo/Media3 pipeline. CELIKOM replaces eligible FileInfo response data with its signed audio URL and marker key; the marker Cipher is passed through so the original Yandex decoder/output path continues. CELIKOM is not established as owning a separate ExoPlayer/MediaSession for the replacement audio.

The broad path is:

`FileInfo request/response → eligibility + signed grant → DTO patch (signed CELIKOM URL + marker) → marker Cipher passthrough → original Yandex source/player → original decoder → AudioTrack`.

Use the exact details and limits in `A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`. Do not mistake static DEX callsites or observer events for proof of the active Player receiver in the current playback session.

### Current Stop route — source-confirmed

1. `NativeCelikomWebPanel` JS bridge receives action `stop` and calls `commands.stop()`.
2. The anonymous `NativeCelikomWebPanel.Commands` implementation is wired in `ExitCallsiteWitness.openBrandedCelikomPanel(...)`.
3. `stop()` snapshots `CURRENT_CUSTOMER_SONG`, selects `selectedPublisherMediaSession()`, sets `ownerManualStopped=true`, clears `ownerManualStartSong`, sets status OFF.
4. It calls `NativePublisherTransport.stop(publisher,pinned)`.
5. It then calls `control.stop()`; the comment explicitly says this revokes future CELIKOM grants.
6. It emits `CUSTOMER_PUBLISHER_TRANSPORT/STOP`.

In `NativePublisherTransport.stop()`, the code calls:

`NativeCurrentSong.preferredStopAction(state.getActions(), ACTION_PAUSE, ACTION_STOP)`.

Thus when both actions are available it prefers PAUSE. This matches the owner's observed Pause result. More importantly, this method dispatches a publisher MediaSession TransportControls command; it does not directly stop the actual Exo/Media3 Player receiver, active CELIKOM source, decoder, or AudioTrack. `control.stop()` revokes future grants; it is not proof that already active replacement audio was terminated.

### Current Restore route — source-confirmed

1. Snapshot current track and selected publisher MediaSession.
2. Set manual stopped state and call `control.stop()` to disable future replacement grants.
3. Read the publisher's exact current position.
4. `NativePublisherTransport.restore()` sends `playFromMediaId` or prepare+play only if the selected session advertises those actions and its exact mediaId matches the pinned Track ID.
5. Then `NativeRendererStreamEvidence.reprepareCurrentOriginalSource(trackId,position)` tries to reprepare the original source.
6. That source reprepare requires the exact source setter lineage, current setter generation, same player/engine/source object, queue Slot B, selected Period identity and other guards. It fails closed if any link is missing.

The code's own comments say a TransportControls dispatch is not proof that original bytes became audible. A successful command return is not acoustic proof.

### Important old owner evidence — do not request it again

The previously reviewed private Library diagnostic `CELIKOM-A1-Diagnostics-1797013354274.txt` and A1-380 summary already recorded:
- `ORIGINAL_SOURCE_JOIN=NOT_JOINED`;
- `SOURCE_TRACK_ID_MISMATCH`;
- `NO_EXACT_CURRENT_SOURCE`;
- current source/Period/factory/DataSource attribution was not established for the relevant control attempt.

These are prior-run observations, not a fresh A1-384 runtime trace. Do not present them as if they were newly measured in the rejected APK. Do not ask the owner to upload the same file again.

### Status/Suggest/Upload separation

The panel's Suggest/Upload decisions use `NativeCurrentSong` state, presence and revision-bound FileInfo grant state (`canSuggest()`, `canUpload()`, `hasFreshFileInfoGrant(...)`). Those gates do not themselves prove which bytes are currently audible at AudioTrack. The current UI state and actual replacement-output state can therefore diverge. Trace and correct this separately; do not assume that fixing the Stop command automatically fixes the status/duplicate actions.

## 3. What the next chat must do — in this order

### Step A — map the actual audio owner, not another observer

Start from the frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` and current code HEAD `3768627767812a278d109e36bed2b25491ac5fec`.

Produce one concise, source-backed call graph that identifies:
- the exact FileInfo response/DTO patch point;
- the exact marker Cipher passthrough and source/player setter;
- the exact live Player/Engine/Queue/Period/Source objects for the active playback route;
- how the selected publisher MediaSession is created/selected and whether its transport receiver is the same Player that owns the active source;
- the actual output owner that continues playing CELIKOM bytes;
- the concrete callback/method that can stop that exact owner and the concrete operation that can replace the active CELIKOM source with the original Yandex source.

Compare current code and history with the frozen accepted audio baseline. Identify which part of the working audio chain was changed or bypassed by A1-381/A1-384 control changes. Do not just reread the same files and paste excerpts; trace caller → callee → object identity and explain what is still unknown.

### Step B — choose the correct control strategy from evidence

Preferred outcome: control the actual existing Yandex Player/source that owns the CELIKOM replacement, using its exact active object and existing MAINLINE-1 lifecycle.

If the original publisher MediaSession is not the same active Player owner, stop treating it as the authoritative CELIKOM output control. Find the real dispatch/owner instead.

If the original source cannot be reliably restored through the existing Yandex player/source setter, assess an alternative design only after proving the current ownership:
- a CELIKOM-owned playback/output route with its own explicit lifecycle and session, or
- a narrowly scoped direct stop/revoke of the actual replacement output owner followed by reattachment of the original source.

These are alternatives to evaluate, not permission to implement blindly. Do not globally stop all AudioTracks, kill Yandex, force-stop the app, clear app data, destroy unrelated MediaSessions, or mutate the frozen audio baseline. No destructive workaround.

### Step C — separate four acceptance requirements

1. **Stop:** the currently audible CELIKOM replacement is actually silenced/stopped; not merely a status change or publisher pause.
2. **Restore:** the original Yandex version becomes audible again for the exact same track/edition and correct position.
3. **Start/Resume and switching:** CELIKOM replacement starts again only when requested and follows track changes without stale source/identity reuse.
4. **Status:** UI state agrees with actual track identity and replacement ownership; Suggest/Upload are unavailable whenever the current version is already present/approved/pending, including races.

Write focused regression tests for the actual control dispatch and stale-generation cases. Tests must verify the command reaches the same playback owner identified in Step A, not merely that a helper returns `STOP_REQUESTED`.

### Step D — build only after the control owner is proven

Do not produce another APK while the actual control target is unknown. Do not rerun already-passing workflows without a concrete reason. Once the code path is corrected and focused tests prove the intended dispatch, build one private UPDATE_EXISTING APK using the existing persistent owner signer and unchanged package identity. Keep the release draft/private. Do not publish.

The owner should receive a working build, not another diagnostic APK. Owner testing is unlimited in songs and time; the five-step README was never a time cap.

## 4. Non-negotiable constraints

- Do not redesign MAINLINE-1 unless the evidence proves the existing route cannot support the required controls.
- Do not change frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` without explicit owner approval.
- Do not change package identity, signer, backend, owner account, VPN/network, install lifecycle or existing Yandex installation.
- Do not re-open old diagnostic loops, add counters without a specific unanswered question, or research competitors as a substitute for source tracing.
- Do not claim Stop/Restore works from CI compile, DEX presence, a successful MediaSession dispatch or a status label. Only real owner-observed audio behavior can confirm it.
- Keep the floating circle fix; do not redo it.
- Keep the A1-384 grant/revision guards unless a concrete conflict with the actual audio owner is demonstrated.
- No public release, no store publication, no moderation submission.

## 5. Existing APK and CI — record only, not owner acceptance

A1-384 private APK:
https://github.com/manufact-test/nomusic/releases/tag/untagged-237332141e8a6d1bf44d

APK: `CELIKOM-A1-384-TRACK-IDENTITY-STOP-RESTORE-HONOR50-20261211.apk`  
SHA-256: `99424a08bf47007b59cc71742eab2dca681c044da9b426d87f8e51cbe629f743`  
Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`  
Workflow #1446 / run `48880239268`: SUCCESS for CI/export only.  
ARM13 runtime gate: `NO_GO_MANUAL_OWNER_TEST`, not PASS.  
CI did not test audio. Owner did test the APK and rejected its core audio behavior.

Do not resend this APK as the solution. It is retained as a private failed owner-test artifact.

## 6. Required reading

Read these documents for existing architecture/evidence, not to repeat the old investigations:
1. `docs/android/A1-384-IMPLEMENTATION-AND-OWNER-APK-STATUS-20261211.md` — updated with owner rejection and current code facts.
2. `docs/android/A1-384-HONOR50-OWNER-MANUAL-TEST-RU.txt` — updated to record failed owner result; not an instruction to retest this APK.
3. `docs/android/A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md`.
4. `docs/android/A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`.
5. `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`.
6. `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`.

**Next deliverable:** minimal code-first repair with focused checks for exact active Player Stop, fresh original Source Restore, track switching and correct statuses. The source-backed map is already done in A1-385; do not redo it. Do not build an APK until the control mechanism is clear.
