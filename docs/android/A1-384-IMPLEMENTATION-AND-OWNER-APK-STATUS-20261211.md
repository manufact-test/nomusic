# A1-384 — implementation and owner APK status

Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Latest CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Owner APK export workflow HEAD:** `f994c59ca51294ad1c6ae6ebf40399815d8b2a2f` (documentation-only; Android code unchanged)  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Реализовано в коде

- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384: привязка FileInfo grant к точной metadata revision, native duplicate guards на границах Suggest/Upload, защита approved/pending от позднего NONE/error, Stop точной MediaSession, guarded Restore с source reprepare/retry и regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — при смене metadata revision grant прежней ревизии не переиспользуется: запускается новый Resolve для той же Track ID.
- `3768627767812a278d109e36bed2b25491ac5fec` — Start/Stop/Restore дополнительно привязаны к актуальному snapshot revision; устаревшая команда не отправляется.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — CI delivery-test assertion исправлен на фактическое имя A1-384 APK.

A1-381/A1-382 не переписывались и не откатывались. MAINLINE-1 и frozen audio baseline не менялись.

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

## Приватная APK — передана в draft release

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

APK собрана, подписана постоянным owner signer, SHA/provenance/runtime report включены в приватный draft release. Это готовая сборка для ручной проверки владельцем, но не подтверждение исправности аудио и не публичный релиз. Финальный функциональный результат A1-384 определяется реальным поведением на HONOR 50.

Не менять MAINLINE-1, package identity, signer, backend, аккаунт, VPN/сеть или frozen audio baseline. Не публиковать draft release.
