# A1-384 — implementation and owner APK status

Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Latest CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Owner APK export workflow HEAD:** `f994c59ca51294ad1c6ae6ebf40399815d8b2a2f` (documentation-only; Android code unchanged)  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Owner acceptance — FAILED (12.12.2026)

A1-384 APK was installed and tested on HONOR 50. The owner **rejected** the build for the main audio task.

Observed by owner:
- Floating CELIKOM circle now moves and stays in the correct position. This is the only confirmed user-visible improvement.
- Stop pauses instead of actually stopping the CELIKOM replacement playback.
- Restore original does not switch audible playback back to the original Yandex version.
- CELIKOM replacement audio remains active and cannot be reliably switched off.
- Track switching remains broken.
- Status is incorrect: while CELIKOM replacement plays, the current song is treated as unknown/not approved and Suggest/Upload remain available.

Do not describe this APK as functionally ready. Do not ask the owner to repeat the same test and do not resend this APK as a fix. CI/export success was not audio acceptance.

## Реализовано в коде

- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384: привязка FileInfo grant к точной metadata revision, native duplicate guards на границах Suggest/Upload, защита approved/pending от позднего NONE/error, Stop точной MediaSession, guarded Restore с source reprepare/retry и regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — при смене metadata revision grant прежней ревизии не переиспользуется: запускается новый Resolve для той же Track ID.
- `3768627767812a278d109e36bed2b25491ac5fec` — Start/Stop/Restore дополнительно привязаны к актуальному snapshot revision; устаревшая команда не отправляется.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — CI delivery-test assertion исправлен на фактическое имя A1-384 APK.

A1-381/A1-382 не переписывались и не откатывались. MAINLINE-1 и frozen audio baseline не менялись.

## Текущая control chain — source-confirmed facts, not a complete fix

The owner-visible Stop/Restore bridge is wired through:
`NativeCelikomWebPanel` action → `commands.stop()/restore()` → anonymous `NativeCelikomWebPanel.Commands` in `ExitCallsiteWitness.openBrandedCelikomPanel(...)`.

Stop currently:
1. snapshots `CURRENT_CUSTOMER_SONG`;
2. selects `selectedPublisherMediaSession()`;
3. marks `ownerManualStopped=true`, clears manual start and sets status OFF;
4. calls `NativePublisherTransport.stop(publisher,pinned)`;
5. calls `control.stop()` (comment: revoke future CELIKOM grants);
6. emits `CUSTOMER_PUBLISHER_TRANSPORT/STOP`.

`NativePublisherTransport.stop()` chooses its action with:
`preferredStopAction(state.getActions(), ACTION_PAUSE, ACTION_STOP)`.
When both are available, PAUSE wins. This is a confirmed code defect and matches the owner's observed Pause. However, the method dispatches publisher MediaSession TransportControls; it does not directly stop the exact active Exo/Media3 Player/source/decoder/AudioTrack that outputs CELIKOM bytes. `control.stop()` revokes future grants; it does not prove that already-active replacement output is stopped.

Restore currently:
1. disables future replacement grants through `control.stop()`;
2. reads the publisher position;
3. asks the selected MediaSession to `playFromMediaId` or prepare+play the exact mediaId;
4. calls `NativeRendererStreamEvidence.reprepareCurrentOriginalSource(trackId,position)`, guarded by exact setter generation, Player/Engine/Source references, Queue Slot B and selected Period identity.

A successful MediaSession dispatch is explicitly not acoustic proof. The actual relation between `selectedPublisherMediaSession()` and the live Player that owns the active source has not been proven.

The MAINLINE-1 map describes the replacement path as the original Yandex Player/Exo/Media3 pipeline: eligible FileInfo DTO patch to signed CELIKOM URL/marker → marker Cipher passthrough → original decoder/output. CELIKOM is not established as owning a separate ExoPlayer. Therefore the next fix must target the actual owner of the audible replacement, not just revoke future grants or send an unverified publisher transport command.

The previously reviewed A1-380 owner diagnostic recorded `ORIGINAL_SOURCE_JOIN=NOT_JOINED`, `SOURCE_TRACK_ID_MISMATCH` and `NO_EXACT_CURRENT_SOURCE`. These are prior-run observations, not fresh measurements from A1-384. Do not request that same diagnostic again.

Suggest/Upload gates use `NativeCurrentSong` state and revision-bound presence/FileInfo grant state (`canSuggest()`, `canUpload()`, `hasFreshFileInfoGrant(...)`). Those are not themselves proof of the actual audible output owner. Treat status/duplicate-action mismatch as a separate acceptance requirement.

## CI — финальный результат

- A1 #170 read-only module compile #426: **PASS**, run `48873498085`, source `0a94e33...`.
- Account/diagnostic UI isolated #94: **PASS**, run `48873237504`.
- Native renderer observer JVM regressions #810: **PASS**, run `48873237513`.
- x64 full private module compile #140: **PASS**, run `48873498498`, 24 steps, no failed steps.
- A1-384 owner-test workflow #1446: **SUCCESS**, run `48880239268`, source `f994c59...`. JVM issuer/proxy contract: 19 steps, PASS. ARM13 job: 34 steps, completed; explicit owner-test exception accepted and private owner APK exported.
- Previous A1-384 #1444 ended FAILURE because native ARM13 acceptance gate was NO_GO and the explicit owner-test exception was not enabled in that run. It is not evidence of an Android code compile failure.
- Earlier clone-alone ARM13 differential #888 also did not establish ARM13 PASS.

### ARM13 — honest gate status

The native Android13 runtime gate remains **`NO_GO_MANUAL_OWNER_TEST`**, not PASS.

Observed in the owner-test run:
- 25 bounded observations; `resumed_observations=0`.
- Clone did not meet the native main 75-second stability gate.
- No uncaught exception or fatal crash was observed in the bounded report.
- Original publisher app was installed and accepted launch; it remained installed after clone start.
- No audio/account test was performed by CI.
- Owner phone was not touched by CI.

The pipeline's explicitly approved manual-owner-test exception allowed export only. It does not relabel ARM13 as PASS and does not prove acoustic correctness.

## Приватная APK — draft artifact, OWNER REJECTED

**Draft release:**  
https://github.com/manufact-test/nomusic/releases/tag/untagged-237332141e8a6d1bf44d

**Release tag:** `celikom-a1-384-owner-test-48880239268-1`  
**Release ID:** `478874582`  
**Draft:** `true` — not published, not a product release.  
**Workflow:** #1446 / `48880239268`  
**Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Export source commit:** `f994c59ca51294ad1c6ae6ebf40399815d8b2a2f` (README/documentation trigger only).

APK: `CELIKOM-A1-384-TRACK-IDENTITY-STOP-RESTORE-HONOR50-20261211.apk`  
Size: `71,954,412` bytes  
SHA-256: `99424a08bf47007b59cc71742eab2dca681c044da9b426d87f8e51cbe629f743`

Owner signer certificate SHA-256:  
`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`

CI confirmed:
- signer provenance: `PERSISTENT_OWNER_SIGNER`;
- owner signer verified: `true`;
- installed certificate matches owner signer;
- install mode: `UPDATE_EXISTING`;
- fresh install authorization: `false`;
- product release: `false`;
- audio tested by CI: `false`.

Draft release contains exactly five assets:
1. APK above.
2. `README-A1-384-RU.txt`.
3. `A1-362-CI-RUNTIME-GATE.json`.
4. `BUILD-PROVENANCE.json`.
5. `SHA256SUMS.txt`.

GitHub release asset digest for the APK is also `sha256:99424a08bf47007b59cc71742eab2dca681c044da9b426d87f8e51cbe629f743`, matching the CI export report. The release asset list, sizes and digests were checked after workflow completion.

## Инструкция владельцу

1. Установить APK **поверх текущего CELIKOM** на HONOR 50.
2. Не удалять приложение, не очищать данные, не выходить из аккаунта.
3. Выполнить короткую первичную проверку из `A1-384-HONOR50-OWNER-MANUAL-TEST-RU.txt`.
4. Затем тестировать сколько угодно песен и сколько угодно времени: пауза/продолжение, перемотка, переключение треков, Stop, Restore, Start, уход из приложения и повторное подключение.
5. Если что-то не сработало — сообщить номер шага, трек и фактическое поведение. Смена VPN/сети и повторная общая диагностика не требуются.

Пять шагов README — это только начальный smoke-test, не лимит времени и не ограничение количества песен.

## Что означает готовность

APK была технически собрана, подписана постоянным owner signer и помещена в приватный draft release. Но после реального теста на HONOR 50 владелец отклонил её: Stop/Restore/track switching/status не исправлены. Это failed owner-test artifact, а не готовая рабочая версия. Не публиковать draft release.

Не менять MAINLINE-1, package identity, signer, backend, аккаунт, VPN/сеть или frozen audio baseline. Не публиковать draft release.
