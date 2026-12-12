# A1-391 — подключить существующий publisher Track ID к статусу версии и кнопкам

Дата: 13.12.2026

## Задача

Продолжить существующую реализацию. Текущая песня уже правильно определяется и целиком показывается в окне CELIKOM. Не искать песню заново и не строить новые механизмы.

Нужно соединить уже существующий точный publisher Track ID текущего оригинального трека с уже существующей проверкой наличия версии CELIKOM. Результат должен попасть в уже готовое состояние интерфейса, которое управляет нижним статусом и двумя кнопками.

**Цель:** если для текущей песни версия CELIKOM уже есть (approved) или ожидает проверки (pending), обе кнопки скрыты. Если версии нет (none), кнопки доступны по существующим правилам.

## Рабочая точка

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Android code HEAD: 44154108c0414c91e8c76d31eb5a715b903b8eb9
- Текущий документационный HEAD: актуальный HEAD этой ветки.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Последний документальный HEAD до этого handoff: 868d3fb784758dde742ad729d8e699e89c0bbdca.
- Код после Android code HEAD не менялся; текущая задача — минимальная правка связки статуса.

## Что уже готово — не переделывать

### 1. Текущая песня и её отображение

- ExitCallsiteWitness.CURRENT_CUSTOMER_SONG — существующее состояние выбранной текущей песни.
- NativeCurrentSong.Metadata.from() получает MediaSession metadata; название, исполнитель и длительность уже отображаются правильно.
- NativeCurrentSong.Observer и NativeCelikomWebPanel.publishSongState() уже передают состояние в окно CELIKOM.
- Не менять источник названия/исполнителя, MediaSession observer и механизм определения текущей песни.

### 2. Точный publisher Track ID уже существует

Использовать существующую связку, не искать другой источник:

- NativeEarlySourceLifecycleBridge.currentPublisherTrackIdForUi() возвращает source-bound publisher Track ID только при подтверждённом оригинальном setter, совпадающем поколении и отсутствии конфликтов.
- В существующем FileInfo API proxy hook точный аргумент уже берётся из values[known.trackArgumentIndex].
- rememberFileInfoRequestTrackId() уже сохраняет связь digest точного publisher Track ID с revision текущей песни.
- recentFileInfoRequestSongRevision() и переданный в NativeOwnerControlPlane resolver уже позволяют связать принятый grant с revision.
- Stage B и FileInfo grant cache уже работают с publisher Track ID. Не менять их алгоритмы и не создавать параллельную систему.

**Важно различать два ID:**
- NativeCurrentSong.Snapshot.id — ID из MediaSession, нужен существующему состоянию песни.
- publisher Track ID из currentPublisherTrackIdForUi() / существующего FileInfo API — точный ID оригинального трека для owner grant cache и серверной проверки версии.

Не использовать MediaSession ID вместо publisher Track ID в owner/API-проверках. Не показывать publisher ID пользователю.

### 3. Интерфейс и кнопки уже готовы

Цепочка уже существует:

NativeCurrentSong.State → NativeCelikomWebPanel.publishSongState() → событие current-song → JS renderCurrentSong().

В событии уже передаются versionStatus, versionLabel, canSuggest, canUpload. JS уже обновляет data-version-status, data-action=suggest и data-action=add.

Правила уже реализованы:
- approved — обе кнопки скрыты;
- pending — обе кнопки скрыты;
- none — кнопки доступны по существующим правилам;
- unknown/checking — действия не открываются.

Не добавлять новые элементы, строки ID, кнопки, рендереры или отдельный UI. Нужно передать правильное состояние в существующую цепочку.

## Где сейчас разорвана связка

### A. Изменение publisher ID обновляет только UI

В статическом блоке ExitCallsiteWitness сейчас:

NATIVE_EARLY_ADMISSION.setCurrentSongUiRefresh(CURRENT_CUSTOMER_SONG::refresh)

Это только повторно публикует состояние текущей песни через observer. Оно само по себе не запускает повторную проверку refreshCustomerSongStatus(), когда для текущего оригинального source становится доступен точный publisher Track ID.

Нужно подключить к этому же существующему событию обновление статуса текущей песни. При invalidation/rejection старый ID и незавершённый запрос не должны переноситься на следующую source generation. При появлении подтверждённого ID нужно запустить существующую проверку для текущей snapshot revision.

Не выполнять сетевой запрос внутри synchronized callback/критической секции bridge: передать вызов в уже существующий безопасный UI/worker executor. Не добавлять polling или новый observer.

### B. Presence-запрос использует не тот ID

В ExitCallsiteWitness.refreshCustomerSongStatus() сейчас запрос строится так:

tracks/version-status?service=yandex&track_id= + pinned.id

Здесь pinned.id — MediaSession ID. Для этой проверки нужно использовать точный publisher Track ID из уже существующего source-bound источника.

Исправить существующий запрос, а не создавать новый endpoint или дополнительный параллельный запрос.

Сохранить:
- текущую snapshot revision;
- проверку, что эта же песня всё ещё текущая;
- owner epoch;
- sequence/cancellation guard;
- дедупликацию одинакового запроса.

В корреляции запроса учитывать и publisher Track ID, и snapshot revision. В callback повторно проверить, что текущий publisher ID и revision всё ещё те же. Ответ для старого ID/source/revision не должен менять статус новой песни.

Если currentPublisherTrackIdForUi() возвращает null, **не подставлять pinned.id как fallback** и не отправлять запрос с заведомо другим типом ID. Оставить статус неподтверждённым существующим безопасным состоянием до появления уже предусмотренного точного source-bound ID.

### C. Проверки grant cache тоже получают MediaSession ID

В NativeCelikomWebPanel.publishSongState() сейчас используются:

- control.hasFreshFileInfoGrant(song.id,song.revision)
- control.hasVerifiedCurrentTrackReplacement(song.id)

Обе owner-проверки работают с точным publisher Track ID. Передавать туда тот же publisher ID, который привязан к этой текущей snapshot revision. Не брать ID из названия, MediaSession или «последнего найденного» трека.

Есть важная защита: markCurrentCustomerSongVersionApproved() внутри ExitCallsiteWitness сравнивает переданный ID с current.id (MediaSession ID). Не передавать туда publisher ID вслепую. Для подтверждённого publisher grant использовать уже существующий revision-bound путь:
- markCurrentCustomerSongVersionApprovedFromAcceptedGrant();
- markCurrentCustomerSongVersionApprovedForRevision();
- NativeCurrentSong signed-grant proof, привязанный к revision и owner epoch.

Не ослаблять проверку ID/revision/owner и не переносить proof между песнями.

## Порядок выполнения

1. Открыть только указанные выше методы в NativeEarlySourceLifecycleBridge.java, ExitCallsiteWitness.java, NativeOwnerControlPlane.java, NativeCurrentSong.java и NativeCelikomWebPanel.java. Это не аудит архитектуры: места уже найдены.
2. Подключить существующий currentPublisherTrackIdForUi() к уже существующему refreshCustomerSongStatus() через существующий callback обновления source ID.
3. В существующем presence-запросе заменить MediaSession ID на publisher Track ID; сохранить revision/source-generation/owner guards.
4. В существующих grant cache checks использовать тот же точный publisher Track ID и revision. Применить существующий revision-bound signed-grant путь, не сравнивая publisher ID с MediaSession ID.
5. Оставить без изменений NativeCurrentSong.State, HTML/JS-рендеринг и правила двух кнопок, если только не потребуется минимально передать внутренний ID между уже существующими слоями. Никакого отображения ID.
6. Добавить узкие регрессионные тесты на разницу MediaSession ID и publisher Track ID, обновление статуса при появлении source-bound ID, сброс при смене source generation, отбрасывание устаревшего ответа и состояния approved/pending/none.
7. Собрать одну приватную owner APK. Не выдавать прохождение unit/source tests за подтверждение работы на телефоне.
8. Отдать APK и попросить проверить только нижний статус и две кнопки.

## Что показывает последняя диагностика владельца

Диагностика, приложенная в чате 13.12.2026:

- CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID — текущая песня определяется через существующий MediaSession путь. Это не доказывает, что MediaSession ID является publisher Track ID.
- CUSTOMER_VERSION_STATUS / PRESENCE_OK / NONE — текущая presence-проверка получила none. Сейчас запрос использует pinned.id, поэтому этот ответ нельзя считать доказательством отсутствия версии для точного publisher ID.
- В сводных счётчиках этого экспорта ISSUER_HANDLER_INVOKE, ISSUER_TRACKID и FILEINFO_REQUEST_PREFETCH_CALL имеют NONE; в этом конкретном сеансе FileInfo request hook не дал нового захвата. Не придумывать ID и не считать событие EXACT_TRACK_ID подтверждением publisher ID.
- Эти строки не требуют нового исследования аудиотракта. Они подтверждают, что текущая песня отображается, presence-статус приходит, но корректная идентичность для этой проверки не подключена.

## Критерии готовности

- Название, исполнитель и текущая песня отображаются ровно как сейчас.
- Проверка наличия версии использует точный publisher Track ID текущего source, связанный с текущей snapshot revision.
- При смене песни/source старый ID, запрос и положительный proof не переходят на новую песню.
- approved и pending скрывают обе кнопки.
- none показывает обе кнопки по существующим правилам.
- При отсутствии подтверждённого publisher ID нет ложного none от запроса с MediaSession ID.
- Никакой ID не показывается в интерфейсе.
- Никаких изменений аудио, Start / Stop / Original или MAINLINE-1.

## Жёсткие запреты

- Не начинать новый поиск текущей песни или publisher ID.
- Не создавать detector, observer, player, polling, дополнительные источники идентичности или новые запросы к Яндексу.
- Не использовать MediaSession ID как publisher Track ID.
- Не выводить ID в интерфейс.
- Не менять аудиотракт, MAINLINE-1, frozen audio baseline, backend, signer, package identity.
- Не заниматься диагностикой ради диагностики и не просить владельца снова собирать диагностический TXT.
- Не собирать промежуточные диагностические APK. Сначала внести конкретную правку, выполнить обязательные тесты, собрать одну проверочную APK.
- Не публиковать продуктовый релиз. Только приватная owner-test APK с прежней подписью и UPDATE_EXISTING.
