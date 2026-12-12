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

## Owner ARM13 gate result — 12.12.2026

Run `48961358489` completed with `METRICA_READONLY_NATIVE_MAIN_NO_GO`. The publisher-first setup and persistent owner signer/update-existing checks passed; the disposable clone had 25 observations, 0 resumed observations, no observed fatal crash and no exit record. The FileInfo response/Host-0 native hooks were NOT_SEEN, so this remains **NO_GO**, not an acceptance pass and not audio proof.

This exact no-crash/no-resume/no-exit, publisher-first, persistent-signer, UPDATE_EXISTING result matches the pre-existing owner-approved manual-test exception. It may be used for one private HONOR 50 test APK only; the bundled runtime report must retain `NO_GO_MANUAL_OWNER_TEST`.

The first A1-386 export workflow run `48962603578` stopped before ARM13 because a CI contract test still expected the old A1-384 delivery-step name. The workflow and contract test are being aligned to A1-386; no APK was created by that failed run.


---

## Implementation update — 12.12.2026

**Android code HEAD:** `0ee29570bfe935491ccb5861d2afd45557e38b1f`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — unchanged.

### Реализация
- Stop: direct `ExoPlayer.stop()` на exact active Yandex Player после проверки текущего Track ID, SLOT_B, Period и Source; вызов выполняется на application Looper Player.
- Restore: точный Media ID сохраняется до Stop; CELIKOM FileInfo patch выключается; штатный Yandex MediaSession reselect запускает новый FileInfo/Source.
- Дополнительная защита Restore: фиксируется generation Source-setter в момент получения непатченного оригинального FileInfo. Restore принимается только если после этого ответа успешно установлен другой Source для того же Track ID и выбранного Period/SLOT_B. Source, созданный до оригинального ответа, больше не может дать ложный PASS.
- Start: после получения текущего signed grant выполняется точный reselect; проверяется новый Source для той же песни.
- Track switching/status: используются актуальные metadata/Track ID; старые Start/Restore attempts инвалидируются при смене трека.
- Suggest/Upload: блокируются для текущей revision при approved/pending или действующем signed grant; поздний NONE не должен понижать approved.

### Проверки
- Native renderer JVM regressions — PASS: [run 48961358393](https://github.com/manufact-test/nomusic/actions/runs/48961358393). Включает точный Stop и новый тест «Source setter обязан быть после оригинального FileInfo response».
- Account/UI policy checks — PASS: [run 48961358375](https://github.com/manufact-test/nomusic/actions/runs/48961358375).
- Полная сборка scoped module в owner ARM13 workflow — BUILD SUCCESSFUL.
- Owner ARM13 publisher-first gate — в отдельном workflow run; его результат не равен акустической приёмке.
- Отдельный clone-only differential run 48961358408 завершился NO_GO на clone-alone main/FCK boundary; это diagnostic-only experiment, не owner-product acceptance.
- A1-384 APK не переиспользуется. APK A1-386 создаётся отдельным приватным owner-test workflow и остаётся draft; публикации нет.

### Owner acceptance
**Не считать задачу принятой до реальной проверки звука на HONOR 50.** Требуются Start CELIKOM, настоящий Stop, Restore оригинала, Next/Previous и корректные статусы/Suggest/Upload. Frozen baseline, signer, package identity и backend не менялись.

---

# A1-386 — direct Exo Stop и безопасная повторная загрузка трека: НЕ ЗАКОНЧЕНО

Дата: 12.12.2026. Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Последний Android code HEAD: `25a5f64a93d4c66cfd73962ad6b31c310c63121e`.
Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — без изменений.
A1-384 **OWNER REJECTED**.

## Реально внесённый код

- `4747551`: `NativeRendererStreamEvidence.stopExactCurrentPlayer` допускает команду только на оригинальном Player, захваченном после успешного source setter, если текущий Track ID, engine, SLOT_B, Period ID и Source совпадают. Не использует произвольную MediaSession для Stop. На несовпадении — отказ без остановки чужого Player.
- При загрузке signed `androidx.media3.exoplayer.d` `ExitCallsiteWitness` ищет `stop()` как public void/no-args метод; если метод недоступен — fail-closed. **Точный `d.stop():void` с code body в закреплённой подписанной версии подтверждён статически**, run `48955814061`. Наличие public visibility, runtime receiver/Looper и фактического аудиостопа на HONOR 50 всё ещё не доказано.
- Start/Restore больше не вызывают `reprepareCurrentOriginalSource` для того же уже потенциально пропатченного Source. Используется `NativePublisherTransport.restore` с точным идентификатором текущего трека: `playFromMediaId` или `prepareFromMediaId + play` только если команда объявлена оригинальной MediaSession. Этот dispatch **не доказывает новый FileInfo и оригинальные байты**.
- `6a9b6ca`: Android Looper проверяется без зависимости на Android классы при JVM-компиляции; `NativeCurrentSongTest` предпочитает Stop над Pause.
- `3653bd0`: адресный unit test через synthetic Player: Stop ровно у активного Player, отказ при изменённом Track ID, Slot, Period, Source и невалидном потоке.
- `4cdcb3e`: сначала late Track ID resolution перед Stop/Restore; при verified approved grant блокируются Suggest/Upload даже если metadata revision сменился. Ничего в FileInfo/Cipher и frozen baseline не изменялось.
- `6d3995f`, `d9fe958`: старый статический CI контракт переписан под новую схему (без старого paused-session/old Source).

## Полученные проверенные результаты

- `NativeRendererStreamEvidence` Java regression на `3653bd0` — SUCCESS: https://github.com/manufact-test/nomusic/actions/runs/48901806739 .
- Isolated customer UI/current song на `d9fe958` — SUCCESS: https://github.com/manufact-test/nomusic/actions/runs/48901630008 (64 version/current-song checks).
- Более широкая x64/ARM13/owner CI на полном code HEAD во время фиксации ещё не завершена. Compilation != real playback.
- НОВОЙ OWNER APK и acoustic acceptance НЕТ. Отклонённую A1-384 не передавать владельцу.

## Что необходимо доказать до owner APK

1. **Точный Player method contract** в подписанном Yandex build: `stop()` должен быть реальным вызовом на current original ExoPlayer, а не только попыткой Java reflection; thread/Looper guard должен совпадать с publisher-owned thread. Нет API — не обходить проверку чужим Player.
2. **Fresh FileInfo/Source**: доказать, что publisher `playFromMediaId` или `prepareFromMediaId + play` реально создаёт НОВЫЙ Source и заново получает нетронутый original FileInfo после `NativeOwnerControlPlane.stop()`. Без этого нельзя обещать Restore. Никакого повторного `d.e` на старом Source.
3. Подтвердить новое current Track ID/selection при Next/Previous без сохранения stale generation, затем отражение текущего проигрывания в UI (не смешивать connection enabled с слышимым ALT).
4. После доказанных механизмов — адресные проверки, **одна** private owner APK HONOR 50; не релиз и не публикация. Лишь владелец подтверждает 4 аудиофункции.

Не повторять старые FileInfo/Exo исследования, не увеличивать диагностику без необходимости. Не менять `MAINLINE-1`, audio baseline, signer, package identity, backend. 


## Продолжение в этом чате: A1-386, 12.12.2026

**Кодовый коммит:** `25a5f64a93d4c66cfd73962ad6b31c310c63121e`.

- В `NativePublisherTransport` добавлен `ReloadTicket`. В Restore `ExitCallsiteWitness` строго валидирует MediaSession mediaId и разрешённые publisher `ACTION_PLAY_FROM_MEDIA_ID` или `ACTION_PREPARE_FROM_MEDIA_ID + ACTION_PLAY` **до** прямого `Player.stop()`, а после остановки/revoke grants выполняет захваченный one-shot `dispatchOnce()`. Синхронно очищенная MediaSession metadata больше не лишает нас исходного mediaId. Не выполняется прежний reprepare уже пропатченного Source.
- Изолированная регрессия `NativePublisherReloadTicketTest`: exact mediaId, изменившийся Track ID, противоречивый media URI, неподдерживаемые действия, одноразовая отправка и deactivated session after stop. `448acff515df2ad811873667fffb15837a18c4e0`, CI `48956172250` — SUCCESS.
- Signed-only audit `babeeb3`, CI `48955814061`: у оригинального `androidx.media3.exoplayer.d` есть `stop():void`, свой method body; Play/Pause аналогично. Идентичность Receiver/Looper — runtime guard, не факт аудиостопа.
- Signed-only audit `40247ab`, CI `48955978309`: у исходного Yandex есть две конкретные реализации `onPlayFromMediaId` и две `onPrepareFromMediaId`. Но какие MediaSession действительно связаны с текущим источником, и инициируют ли callback повторный оригинальный FileInfo/Source, НЕ ДОКАЗАНО.
- JVM renderer/current song/UI и A1-386 one-shot тесты PASS. Широкая x64 module compile для нового кода запускалась, результат пока не зафиксирован. ARM13 guest в предыдущем прогоне на kernel 7.0.0-1020-azure трижды `GUEST_EXITED_BEFORE_BOOT`, exit 129, без issuer APK и без проверки звука; native gate НЕ PASS.
- НОВОЙ OWNER APK нет. A1-384 owner rejected; не переименовывать её в успешную. Оригинальный аудиобазис, CelikoFileInfoResponsePatcher, Cipher, signer, package identity и backend не изменялись.

**Следующая узкая задача:** не новый census, а гарантировать связь конкретной selected MediaSession `playFromMediaId` → создание NEW same-track Yandex FileInfo/Source → активный Player; при отсутствии такого пути заменить reload на доказанный publisher reselect, не копировать патченный Source. Затем проверить реальный current Track ID при Next/Previous, native ARM13 gate и один приватный APK для HONOR 50. Если ARM13 гость остаётся недоступным, не подменять native PASS результатом JVM compile.
