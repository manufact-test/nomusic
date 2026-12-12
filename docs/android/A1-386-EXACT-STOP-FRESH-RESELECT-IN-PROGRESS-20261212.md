# A1-386 — текущая песня, наличие версии и связь с аудиоподменой
Дата обновления: 12.12.2026

## Статус
Последняя приватная A1-386 APK проверена владельцем на HONOR 50. Результат отрицательный: во время слышимой CELIKOM-подмены интерфейс продолжает показывать «Версия песни CELIKOM ещё не загружена», кнопки «Предложить песню» и «Загрузить свою версию» остаются доступны.

Предыдущая попытка исправить привязку FileInfo grant к текущей песне (Android code commit `7338068d10041ec41335fb59f55e3170ba008ebc`) не решила проблему. Не выдавать ту же APK повторно и не считать задачу закрытой.

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `7338068d10041ec41335fb59f55e3170ba008ebc`
- Documentation HEAD до текущего обновления: `90b9acb7221c4500913fec169e7b80ed16918f0f`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- MAINLINE-1 не менять.

## Что доказывает последняя диагностика
Источник: `CELIKOM-A1-Diagnostics-1797087143238.txt`.

### Текущая песня
- `CUSTOMER_CURRENT_SONG / ACTIVE_MEDIASESSION / OBSERVER_READY`.
- Многократно: `CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID`.
- Это уже существующий источник идентичности песни. Новую систему определения трека создавать не нужно.

### Положительная цепочка аудиоподмены
В корреляции `3E00535172E24135` зафиксировано:
- Resolve approved и signed grant validated;
- FileInfo request/response track match;
- после одного неeligible response и source-join miss позднее grant принят: `FILEINFO_GRANT READY`;
- `DTO_PATCH APPLIED`, `AUDIO_FCK_REPLACEMENT PATCHED`;
- `CIPHER_MARKER_INIT UNIQUE_RECENT_PATCH`;
- `CODEC_CONFIG MPEG_UNIQUE_RECENT_CIPHER`;
- `CODEC_START BOUND`;
- `AUDIOTRACK_PLAY UNIQUE_RECENT_CODEC`.

Это сильное подтверждение, что в этом playback trace подменённый DTO дошёл до cipher/codec и вызова AudioTrack.play. Владелец также подтвердил слышимую подмену.

### Расхождение статуса
В диагностике ровно три записи:
`CUSTOMER_VERSION_STATUS / PRESENCE_OK / NONE`.

В `refreshCustomerSongStatus` событие `PRESENCE_OK` записывает полученный version status через поле `error`; поэтому здесь `NONE` — именно ответ «версии нет», а не ошибка сети.

Одна запись `PRESENCE_OK / NONE` расположена после `CODEC_START / BOUND`. При этом события `SIGNED_CURRENT_GRANT / EXACT_APPROVED` нет.

Сырые Track ID не включены в экспорт. Поэтому журнал подтверждает точный Track ID у MediaSession и успешную FileInfo/audio цепочку, но не показывает буквальное равенство ID между этими двумя источниками. Это равенство нужно проверить по существующему коду и связям объектов.

Также есть `ORIGINAL_SOURCE_JOIN NOT_JOINED` / `SOURCE_LINK_IDENTITY_MISMATCH`. Это отдельная проблема source-join в аудиотракте; не объявлять её причиной неправильного статуса без доказательства.

## Уже существующие точки кода
Проверено на Android code HEAD `7338068d`.

1. `ExitCallsiteWitness.publishCurrentCustomerMediaSession(...)` обновляет `CURRENT_CUSTOMER_SONG`.
2. `NativeCurrentSong.Metadata.from(...)` получает Track ID из MediaSession mediaId/mediaUri; title/artist не используются как идентификатор.
3. `NativeCelikomWebPanel.publishSongState(...)` публикует состояние этого же объекта в WebView.
4. JS `renderCurrentSong(...)` уже показывает текущую песню, версию и управляет видимостью Suggest/Upload. Для `pending/approved` действия скрываются; `none` допускает их по существующим условиям.
5. `ExitCallsiteWitness.refreshCustomerSongStatus(...)` вызывает `tracks/version-status?service=yandex&track_id=<current.id>`. При `none` он уже проверяет `control.hasVerifiedCurrentTrackReplacement(now.id)`; при положительном результате должен поставить `approved` и записать `SIGNED_CURRENT_GRANT / EXACT_APPROVED`.
6. `NativeCelikomWebPanel.publishSongState(...)` также проверяет `hasFreshFileInfoGrant(song.id,song.revision)` или `hasVerifiedCurrentTrackReplacement(song.id)` перед публикацией состояния.
7. `NativeOwnerControlPlane.warmFileInfoGrantFromPublisherTrackId(...)` получает Resolve grant, валидирует его, помещает в `fileInfoGrantCache`, вычисляет revision через `grantRevisionForCurrentSong(...)`, сохраняет `fileInfoGrantRevisions` и вызывает `markCurrentCustomerSongVersionApproved(...)`.
8. `hasFreshFileInfoGrant(...)` и `hasVerifiedCurrentTrackReplacement(...)` — существующие проверки положительного grant.

## Главная задача
Не создавать новый детектор песни, новый объект статуса, новый UI или второй Player. Найти, почему уже существующее положительное подтверждение FileInfo/audio grant не связывается с тем же `CURRENT_CUSTOMER_SONG` и не доходит до `NativeCelikomWebPanel.publishSongState`.

Проверить в первую очередь:
- один ли и тот же экземпляр `NativeOwnerControlPlane` обслуживает audio path, status handler и WebPanel;
- совпадает ли точный Track ID MediaSession с ID Resolve/FileInfo grant;
- как и когда устанавливается `fileInfoGrantRevisions`, совпадает ли metadata revision;
- одинаковы ли owner epoch, `enabled`, TTL и cache entry на момент проверки;
- срабатывает ли `markCurrentCustomerSongVersionApproved` для актуального snapshot;
- не удерживает ли 15-секундное кеширование старый отрицательный presence status после прихода grant;
- почему после успешного grant/DTO patch не появляется `SIGNED_CURRENT_GRANT`.

Не предполагать заранее, что виноват серверный endpoint, UI или source-join. Доказать конкретную точку расхождения.

## Порядок следующей работы
1. Проверить актуальную ветку/HEAD и прочитать `NEXT-CHAT.md`; не повторять архитектурные исследования.
2. Проследить один трек по цепочке: MediaSession → `CURRENT_CUSTOMER_SONG` → FileInfo request/Resolve/cache → DTO patch → presence status → `publishSongState` → JS `renderCurrentSong`.
3. Сверить ID, revision, owner epoch, enabled/session, cache instance и TTL на каждом переходе.
4. Найти одну доказанную причину и исправить существующую связь/порядок обновления состояния.
5. Добавить адресные регрессионные тесты для совпадающего ID/grant и для чужого ID, устаревшей revision, другого epoch, истёкшего grant и разных порядков прихода MediaSession/grant.
6. Прогнать тесты и сборку; падения исправлять.
7. Собрать следующую приватную `UPDATE_EXISTING` APK для HONOR 50 и передать владельцу на проверку.

## Ожидаемое поведение
- Текущая песня и её ID остаются из существующего `CURRENT_CUSTOMER_SONG`.
- Подтверждённая версия для того же Track ID: показать «Версия песни CELIKOM доступна для подмены», скрыть предложение и загрузку.
- Подтверждённое отсутствие версии без положительного grant: предложение и загрузка доступны по существующим правилам.
- `pending`: повторное предложение/загрузка недоступны.
- `unknown/checking/error`: не выдавать за отсутствие версии.
- «Подмена играет» не выводить только из `control.enabled()` или обычного playback state. Для этого нужен уже существующий положительный audio-path факт, привязанный к тому же треку.

## Ограничения
- Текущая задача — статус и связь с уже работающим аудиотрактом. Start/Stop/Original сейчас не менять.
- Не менять MAINLINE-1 и frozen baseline.
- Не переписывать FileInfo/Cipher audio path, не создавать второй Player.
- Не менять backend, signer, package identity, оригинальный Яндекс, stable Android/Windows.
- Не удалять приложение, не очищать данные, не force-stop Яндекс.
- Не создавать диагностические TXT, новую диагностическую APK или глобальную диагностику без доказанной необходимости.
- Не публиковать приложение.

## Последняя APK (ручная проверка провалена; повторно не выдавать)
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- UPDATE_EXISTING; результат по статусу отрицательный.

Исторические проверки кода: `NativeCurrentSongTest` 78 cases PASS; account UI/security contract, renderer observer JVM и module compile PASS. Owner ARM13 runtime verdict — `NO_GO_MANUAL_OWNER_TEST`. Эти проверки не заменяют ручную проверку HONOR 50.
