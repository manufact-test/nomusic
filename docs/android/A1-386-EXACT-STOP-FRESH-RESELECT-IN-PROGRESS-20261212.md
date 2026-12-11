# A1-386 — direct Exo Stop и безопасная повторная загрузка трека: НЕ ЗАКОНЧЕНО

Дата: 12.12.2026. Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Последний Android code HEAD: `4cdcb3e97a6b93e8c84e51f0ade9782f0ca1fb5a`.
Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — без изменений.
A1-384 **OWNER REJECTED**.

## Реально внесённый код

- `4747551`: `NativeRendererStreamEvidence.stopExactCurrentPlayer` допускает команду только на оригинальном Player, захваченном после успешного source setter, если текущий Track ID, engine, SLOT_B, Period ID и Source совпадают. Не использует произвольную MediaSession для Stop. На несовпадении — отказ без остановки чужого Player.
- При загрузке signed `androidx.media3.exoplayer.d` `ExitCallsiteWitness` ищет и проверяет `stop()` как публичный void/no-args метод. Если ABI недоступен — fail-closed. **Отсутствует статическое доказательство, что конкретная подписанная версия имеет этот метод и что поток исполнения подходит.**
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
