# CELIKOM Android A1 — NEXT CHAT
Дата: 12.12.2026

## Сначала прочитать
1. Этот файл.
2. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md` — актуальная передача по проблеме статуса и связи с аудиоподменой. Имя файла историческое; содержание полностью обновлено.

## Рабочая точка
- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Текущий Android code HEAD: `7338068d10041ec41335fb59f55e3170ba008ebc`
- Documentation HEAD до этого handoff: `90b9acb7221c4500913fec169e7b80ed16918f0f`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — не менять.
- MAINLINE-1 — не менять.

## Фактический результат последней проверки
Последняя приватная A1-386 APK проверена владельцем на HONOR 50. Проверка НЕ ПРОЙДЕНА:
- для песни, где слышна CELIKOM-подмена, интерфейс по-прежнему пишет «Версия песни CELIKOM ещё не загружена»;
- кнопки «Предложить песню» и «Загрузить свою версию» остаются доступными.

Не просить владельца повторно проверять ту же APK. Не считать status-only patch решением.

## Что уже подтверждает диагностика
Файл: `CELIKOM-A1-Diagnostics-1797087143238.txt`.

1. Активная MediaSession-наблюдательская цепочка готова: `CUSTOMER_CURRENT_SONG / ACTIVE_MEDIASESSION / OBSERVER_READY`. Много раз фиксируется `CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID`.
2. В аудиокорреляции `3E00535172E24135` есть успешная цепочка:
   - `RESOLVE / APPROVED`;
   - `SIGNED_GRANT / VALIDATED`;
   - запрос и ответ FileInfo с `REQUEST_TRACK_MATCH`;
   - `FILEINFO_GRANT / READY`;
   - `DTO_PATCH / APPLIED` и `AUDIO_FCK_REPLACEMENT / PATCHED`;
   - `CIPHER_MARKER_INIT / UNIQUE_RECENT_PATCH`;
   - `CODEC_CONFIG / MPEG_UNIQUE_RECENT_CIPHER`;
   - `CODEC_START / BOUND`;
   - `AUDIOTRACK_PLAY / UNIQUE_RECENT_CODEC`.
   Это подтверждает, что аудиопуть получил и обработал подменённый DTO, дошёл до декодирования и вызова воспроизведения.
3. При этом три раза записано `CUSTOMER_VERSION_STATUS / PRESENCE_OK / NONE`. Важно: в этом событии поле `error=NONE` содержит именно значение статуса, потому что код передаёт туда `status.toUpperCase()`. Это не сетевой error.
4. Один из ответов `PRESENCE_OK / NONE` зафиксирован уже после `CODEC_START / BOUND`. События `SIGNED_CURRENT_GRANT / EXACT_APPROVED` в диагностике нет.
5. Сырые Track ID намеренно не записаны. Поэтому экспорт подтверждает наличие точного ID у MediaSession и успешную FileInfo/audio-цепочку, но сам по себе не доказывает, что ID текущей MediaSession и ID grant в этой корреляции совпали.

Вывод: текущую песню мы уже определяем; аудиоподмена уже проходит по существующему тракту; разрыв находится между положительным FileInfo/audio grant и статусом этой же песни в интерфейсе. Точное место разрыва ещё нужно установить в коде. Не придумывать причину заранее.

## Существующая цепочка — использовать её, не создавать новую
1. **Текущая песня:** `ExitCallsiteWitness.publishCurrentCustomerMediaSession(...)` обновляет единый `CURRENT_CUSTOMER_SONG`; `NativeCurrentSong.Metadata.from(...)` получает точный Track ID из MediaSession mediaId/mediaUri.
2. **Интерфейс:** `NativeCelikomWebPanel.publishSongState(...)` отправляет состояние того же `CURRENT_CUSTOMER_SONG` в существующий JS `renderCurrentSong(...)`. Там уже показываются название/исполнитель и управляются кнопки Suggest/Upload. `pending` и `approved` скрывают действия; `none` разрешает их по текущим условиям.
3. **Проверка наличия:** `ExitCallsiteWitness.refreshCustomerSongStatus(...)` запрашивает `tracks/version-status?service=yandex&track_id=<текущий ID>`. Для ответа `none` код уже пытается проверить положительный grant через `hasVerifiedCurrentTrackReplacement(currentTrackId)` и повысить статус до `approved`.
4. **Положительное подтверждение файла:** `NativeOwnerControlPlane.warmFileInfoGrantFromPublisherTrackId(...)` → Resolve → signed grant → `fileInfoGrantCache.complete(...)` → `NativeCurrentSong.grantRevisionForCurrentSong(...)` → `fileInfoGrantRevisions` и `markCurrentCustomerSongVersionApproved(...)`. Также существуют `hasFreshFileInfoGrant(...)` и `hasVerifiedCurrentTrackReplacement(...)`.
5. **Публикация в UI:** `NativeCelikomWebPanel.publishSongState(...)` дополнительно проверяет эти grant helpers перед отправкой состояния в WebView.

В коде уже есть нужные места и проверки. Предыдущий patch в commit `7338068d` пытался привязать grant к snapshot/revision, но ручная проверка показала, что этого недостаточно. Не повторять тот же patch вслепую.

## Порядок работы следующего чата
1. Проверить ветку и HEAD, прочитать два документа. Не начинать с глобальной диагностики и не повторять старые архитектурные исследования.
2. Проследить один и тот же трек по существующим точкам: MediaSession → `CURRENT_CUSTOMER_SONG` → FileInfo request/Resolve/grant cache → DTO patch → статус presence → `publishSongState` → `renderCurrentSong`.
3. На каждом переходе проверить точное равенство Track ID, revision, owner epoch, enabled/session и срок жизни grant. Отдельно убедиться, что audio path и status/UI используют один и тот же `NativeOwnerControlPlane` и тот же grant cache, а не разные экземпляры.
4. Найти конкретную причину, почему после успешного grant/DTO patch проверка для текущей песни всё ещё возвращает `none` и почему не появляется `SIGNED_CURRENT_GRANT`. Проверить также порядок событий и 15-секундное кеширование presence-ответа. Не угадывать и не менять backend.
5. Исправить только существующую связь/момент обновления состояния. Не создавать второй детектор песни, второй статусный объект, новый Player или новый UI.
6. Добавить адресные тесты: тот же Track ID + действительный grant → `approved`; другой ID, устаревшая revision, другой owner epoch или истёкший grant не дают ложного `approved`; учесть grant до/после публикации MediaSession.
7. Запустить релевантные тесты и сборку. Не обходить падения.
8. Подготовить одну приватную `UPDATE_EXISTING` APK для HONOR 50. Не публиковать. Владелец проверяет результат; до его подтверждения задача не закрыта.

## Целевое поведение
- Название и исполнитель берутся из уже существующего `CURRENT_CUSTOMER_SONG`.
- Если для этого же Track ID есть подтверждённая CELIKOM-версия, показывать, что версия доступна, и скрывать «Предложить песню» / «Загрузить свою версию».
- Если сервер подтвердил отсутствие версии и нет положительного grant, оставлять предложение/загрузку доступными по существующим правилам.
- `pending` — версия уже отправлена, повторно предлагать/загружать нельзя.
- `unknown/checking/error` не трактовать как отсутствие версии.
- Отдельно не путать «версия существует» с «подмена прямо сейчас играет». Текущий `connectionStatus` частично отражает `control.enabled()` и состояние MediaSession; сам по себе он не доказывает, что именно подменённый звук дошёл до AudioTrack. Для надписи «Подмена играет» опираться только на уже существующее подтверждение аудиотракта для того же трека, не создавать новый механизм.

## Что не делать
- Не менять MAINLINE-1 и frozen audio baseline.
- Не переписывать FileInfo/Cipher audio path; не создавать второй Player.
- Не менять backend, signer, package identity, оригинальный Яндекс, stable Android или Windows.
- Не менять Start/Stop/Original в рамках текущей задачи статуса.
- Не удалять приложение, не очищать пользовательские данные, не force-stop Яндекс.
- Не создавать диагностические TXT, новую диагностическую APK или глобальные счётчики без доказанной необходимости.
- Не публиковать приложение и не отправлять его в Store/модерацию.

## Последняя APK — проверена и не принята, повторно не выдавать
- [Приватный draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa)
- [APK](https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk)
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Установлена поверх существующего приложения; результат по статусу отрицательный.

Исторические автоматические проверки предыдущего patch: `NativeCurrentSongTest` — 78 cases PASS; account UI contract, renderer observer JVM и module compile — PASS. Owner ARM13 runtime verdict оставался `NO_GO_MANUAL_OWNER_TEST`. Эти результаты не отменяют провал ручной проверки на HONOR 50.
