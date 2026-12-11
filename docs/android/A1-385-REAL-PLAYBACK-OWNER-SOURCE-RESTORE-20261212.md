# A1-385 — реальный владелец звука и невосстановленный оригинальный Source

Дата: 12.12.2026
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Изученный Android code HEAD: `3768627767812a278d109e36bed2b25491ac5fec`
Baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
Owner A1-384: REJECTED. Никакой новой APK в рамках этого анализа нет.

## Подтверждённая по исходникам цепочка

1. `ExitCallsiteWitness.processFckFileInfoResponse` → `NativeOwnerControlPlane.grantForFileInfoResponse(trackId)`.
2. `CelikoFileInfoResponsePatcher.patch` меняет **тот же объект FileInfo**: поля списков/одиночных URL, codec, marker key, bitrate. Предыдущие значения удерживаются только локально в `Change` для отката **при исключении**. При успешном результате исходные данные нигде в этом классе не сохраняются.
3. `CelikoCipherPassthrough` пропускает marker-key данные как MP3 в исходный Yandex decoder.
4. Оригинальный publisher setter: `androidx.media3.exoplayer.d.e(Sl6 source,long position)`; hook находится в `ExitCallsiteWitness` возле `observeOriginalPlayerEngineAfterSetter`. На успехе сохраняются weak Player/Engine/Source ссылки **только если есть exact source frame**.
5. `NativeRendererStreamEvidence` видит original ExoPlayer Engine → Queue SLOT_B → текущий Period → Source, а исходный renderer/decoder → AudioTrack принадлежит Yandex pipeline. Но статическое наличие этих ссылок не доказывает, что в момент нажатия кнопки сохранённый last-setter Source == active selected Source.

## Проверенное расхождение Stop

`NativeCelikomWebPanel` → `ExitCallsiteWitness.Commands.stop` → `NativePublisherTransport.stop(selectedPublisherMediaSession,pinned)` → `MediaController.TransportControls`.

`NativeCurrentSong.preferredStopAction` предпочитает `ACTION_PAUSE` перед `ACTION_STOP`, поэтому при двух доступных действиях результат Pause. `NativeOwnerControlPlane.stop()` отключает и отзывает будущие grants; он не закрывает активный decoder/DataSource. Нет верифицированной связи между выбранной `MediaSession` и конкретным Player, который сейчас выводит подменённый звук.

Предпочтительный Stop: на активном Player, связанном через успешный Yandex source-setter, получить *сейчас* SLOT_B/Period/Source, подтвердить текущий Track ID из Yandex Timeline/MediaItem и совпадение идентичности, затем вызвать настоящий `Player.stop()` (не транспорт случайной сессии). При неоднозначности не останавливать другие плееры.

## Дополнительная критическая проблема Restore

Текущий `NativePublisherTransport.restore` отправляет `playFromMediaId` или prepare+play к MediaSession; затем `NativeRendererStreamEvidence.reprepareCurrentOriginalSource` пытается повторно поставить **тот же** original publisher Source через `d.e(source,position)`.

Это не гарантирует оригинальные байты:
- FileInfo DTO уже изменён на signed CELIKOM URL в исходном объекте; оригинальный URL/key/codec после успеха patcher не сохраняет.
- Не доказано, что повторный setter того же Source вызывает новый оригинальный FileInfo request, а не переиспользует созданный ранее DataSource/URL.
- Даже выполнение `d.e(source,position)` не равно доказанному `prepare + play` или слышимому оригиналу.
- Старые owner evidence: `ORIGINAL_SOURCE_JOIN=NOT_JOINED`, `SOURCE_TRACK_ID_MISMATCH`, `NO_EXACT_CURRENT_SOURCE`. Они относятся к предыдущей диагностике, не к новой A1-384 сессии.

Правильный Restore обязан (1) остановить exact active Player, (2) отключить будущий CELIKOM patch, (3) заставить Yandex **создать новый Source из оригинального FileInfo**, (4) подготовить и запустить именно его. Нельзя называть один и тот же уже подменённый Source «оригинальным». Требуется доказать, какая точная команда publisher осуществляет fresh MediaItem/Source construction и каким образом она адресует тот же Player, либо найти минимальную безопасную альтернативу в существующем Exo lifecycle. Без этого APK с «Restore fix» не собирать.

## Отдельная связь статуса и доступности Upload/Suggest

`NativeCurrentSong.State.canSuggest/canUpload` зависят от `versionStatus`, metadata revision, FileInfo grant/presence; это не наблюдение AudioTrack. `publishCurrentCustomerMediaSession` обновляет playback state по MediaSession, даже если его receiver ещё не привязан к активному ExoPlayer. CELIKOM-аудио может быть слышно, когда UI указывает NONE/UNKNOWN. Не выводить `playing CELIKOM` из `control.enabled()` и не оставлять Suggest/Upload доступными при достоверно утверждённой версии. Сохранить строгие guards против stale revision и late NONE.

## Сравнение baseline

`CelikoFileInfoResponsePatcher.java` идентичен frozen audio baseline. `NativePublisherTransport.java` и `NativeCurrentSong.java` появились позже. `NativeOwnerControlPlane.stop()` существовал как выключатель grants, но не как stop живого Player. Не изменять FileInfo/Cipher/baseline в попытке починить управление.

## Статус и запреты

- Карта исходников составлена. **Runtime identity active Yandex Player ↔ MediaSession ↔ текущий Source остаётся недоказанной.**
- Доказанного original-Source refresh/reconstruction на Restore пока нет.
- **Ни Stop, ни Restore не исправлены/не подтверждены на HONOR 50; A1-384 остаётся rejected.**
- Никакой APK, CI owner export или релиза; не переустанавливать A1-384.
- Не создавать второй плеер, не force-stop Yandex, не чистить данные, не трогать frozen baseline.
- Следующая кодовая правка должна быть адресной: exact direct Player stop + fresh original Source construction, с проверкой изменения песни, stale generation и сохранённым поведением переключения. Нужен реальный owner audio test, а не одно лишь успешное CI.


## Короткий исполняемый план для следующего чата (зафиксировано при передаче)

**Не начинать новый виток исследования. Сразу работать от уже найденных мест кода.**

1. `ExitCallsiteWitness.java` — `openBrandedCelikomPanel(...).Commands.stop/restore/start`, success-hook `androidx.media3.exoplayer.d.e(Sl6,long)`. На успехе hook вызывается `observeOriginalPlayerEngineAfterSetter` только если `frame!=null`; расширять доступ к текущему player/engine можно лишь при проверенной идентичности, без подмены или ослабления audio-admission.
2. `NativeRendererStreamEvidence.java` — уже есть `originalPlayerEngineLink`, `ownerSelectedPeriodStatus`, `liveQueueSlotMatches`, `originalPeriodIdStillCurrent`, `holderStillHasOriginalSource`, setter `reprepareCurrentOriginalSource`. Доработать управление **текущим** holder/source, а не last-successful setter. Прежде чем вызывать Player.stop/prepare/play, проверить по подписанному build реальное имя/дескриптор и допустимый поток вызова этих методов; не предполагать публичного `getMethod("stop")`.
3. **Stop:** текущий Track ID из `NativeCurrentSong` + active SLOT_B/Period + actual ExoPlayer. Отозвать новые grants и остановить *тот же* Player/Source; исключить неверный/устаревший receiver. Если точная identity не определена, нельзя гасить чужой Player.
4. **Restore:** не использовать старый подменённый Source как доказательство оригинала. Путь должен инициировать **новый оригинальный FileInfo/Source** при выключенном CELIKOM, после чего работать через тот же штатный Yandex Player. Найти существующий Yandex queue/MediaItem reselect/reload для той же песни, проверить, что реально приводит к новому FileInfo и не рушит next/previous. Только если этот механизм конструктивно недоступен — документированно оценить отдельный CELIKOM output; не внедрять его «на удачу».
5. **Status:** `NativeCurrentSong`, `NativeOwnerControlPlane.hasFreshFileInfoGrant`, `refreshCustomerSongStatus`, `NativeCelikomWebPanel`. Разделить «CELIKOM enabled», «signed approved grant», «активно играет ALT» и «текущий Yandex playback state». Stop/Restore и смена трека обязаны инвалидировать устаревшие состояния; Suggest/Upload не видны при verified approved/pending, включая race.
6. Сделать **маленький связный кодовый патч + адресные регрессионные проверки**, затем один private owner APK лишь после достаточной уверенности в механизме. Никаких новых долгих census/диагностических обходов, циклов «пробуем то же ещё раз» и повторной A1-384.

**Что ещё не сделано:** в этом чате **не было кодовых коммитов и не было сборки APK**, только карта исходников. Старый Android code HEAD — `3768627767812a278d109e36bed2b25491ac5fec`. A1-384 отклонена владельцем. Не выдавать compile / dispatch за акустическую приёмку.

**Критерии приёмки:** CELIKOM играет; Stop выключает нашу версию, не просто Pause; Restore возвращает слышимый оригинал; переключение следующего/предыдущего и актуальные статусы работают.
