# A1-488 — исследование ложного NONE и проверки идентичности песни (20.12.2026)

## Статус и неизменная база

- RESEARCH ONLY. Не реализована исправляющая APK, не запускалась сборка и не выполнялись запросы/изменения к production DB.
- Единственная принятая GOLDEN: A1-487, versionCode 24025613; branch `golden/android-a1-v24025613-a1-487-owner-accepted-20261220`; exact commit `f54cb32711ae50d95a9e7706f433f9d68b318bf5`.
- Эта документация находится ТОЛЬКО в `investigate/android-a1-488-false-none-root-cause-20261220`, созданной от exact GOLDEN; никакой модификации GOLDEN.
- Исторические `docs/android/README.md` и `NEXT-CHAT.md` помечают старые этапы как CURRENT, не являются актуальным разрешением на откат. Указанный при передаче файл `A1-488-EXACT-DIFF-AND-ROLLBACK-PROTOCOL-20261220.md` отсутствовал на exact GOLDEN и создан отдельно в исследовательской ветке.

## Доказанный классовый дефект в исходниках GOLDEN

1. `NativeCurrentSong.Metadata.from()` принимает числовой `METADATA_KEY_MEDIA_ID` либо canonical Media URI и записывает в `Snapshot.id`. Историческая owner-проверка A1-388 зафиксировала MediaSession ID `1` для известной «Как в 2010», то есть числовой формат сам по себе НЕ подтверждает Yandex publisher ID.
2. `NativeWindowSongPresence.observe()` предпочитает source-bound publisher, затем строгий `resolveMetadata`. PHP `TrackUploadStatusService::resolveMetadata()` требует HEX-exact title/artist/album и длительность ±1500 ms; при нуле строк возвращает `unknown/not_indexed`, а не `none`. Клиент проверяет NFC/NFD, до трёх перестановок имён, ограниченные feat/remaster-варианты, но реестр официальных alias/edition ID отсутствует.
3. После `NOT_INDEXED` Java `NativeWindowSongPresence.applyMetadata()` делает `currentTrackFallbackId=NativeYandexTrackLink.trackId(songId)` и вызывает `tracks/version-status?track_id=...`. `NativeYandexTrackLink.trackId()` считает любую строку из 1–24 положительных цифр допустимой. PHP `TrackUploadStatusService::state()` отвечает `none`, когда для ТОГО ИМЕННО ID нет активной approved/pending записи; он не проверяет, не зарегистрирована ли та же версия под другим ID.
4. `publisherForStatus()` возвращает этот запасной ID, а `matchesPublisher()` сравнивает его с результатом ПОВТОРНОГО `NativeYandexTrackLink.trackId(publisherId)`; независимого подтверждения происхождения ID нет. `NativeCelikomWebPanel.matchesPublisherForAction` и `NativeCelikomNotification.showActions` используют данное совпадение как разрешающий признак. В результате возможно `NOT_INDEXED → numeric fallback → NONE → CTA_S1_U1`. Это подтверждённая кодовая причинная цепочка, но не доказательство конкретных значений ID у трёх новых owner-кейсов.
5. WebPanel `windowVersionStatus()` безусловно возвращает `windowPresence.view().status`. Signed grant / actual substitution сейчас преимущественно подавляют действия, но не обязательно исправляют ошибочную подпись «ещё не загружена». Отдельные краткоживущие статус-кэши могут сохранить ошибочный NONE на 60 секунд в рамках их ключа. Generation/revision/ownerEpoch уже защищают ряд stale-кейсов: их нельзя удалять.

### Факты из исторических проверок

- A1-405 / 24025562: «Хлоп-Хлоп» — displayed `Птаха, GUF` против каталога `GUF, Птаха`, title/album/duration совпадали; verified catalog publisher ID `42498648`, 163360 ms. Отсюда `NOT_INDEXED` при строгом поиске. Owner 24025563: ошибочный NONE и доступные CTA после numeric fallback. Позднее порядок артистов скорректировали; это НЕ гарантирует другие треки.
- A1-405 / 24025564: зафиксирован trace `NOT_INDEXED → exact NONE → CTA_S1_U1`, но privacy-safe raw без title/ID не позволяет однозначно связать corr с конкретной песней.
- A1-487 документирует проблему `NOT_INDEXED→numeric fallback→NONE` как открытый будущий этап. Принятая A1-487 исправляла шторку и тексты, НЕ устраняла системную причину.

## Публичные ориентиры Яндекс Музыки; НЕ равны доказанным ID на HONOR 50

| Пример | Публичный ориентир | Вывод/ограничение |
| --- | --- | --- |
| «Ау» — 10AGE, Ramil' | `144530503`, около 3:00, альбом «Ау» (2019): https://musictracker.ru/track/144530503 | Есть также отдельное название «Ау (мне без тебя никак)»; не объединять по одному исполнителю/хронометражу. Ни ID текущего MediaSession, ни catalog ID CELIKOM здесь не подтверждены. |
| «Крылья (Другая версия)» — SLIMUS, Ай-Q, IGNAT BEATZ | публичная запись с тремя исполнителями `50163063` / 4:44: https://musictracker.ru/track/50163063; в том же альбоме другая «Крылья» `50163052` / 4:32: https://musictracker.ru/track/50163052 | Одинаковое базовое название НЕ делает записи одной редакцией. Подтверждение связи пользовательского варианта «Другая версия» с публичным ID пока отсутствует. |
| «Всем берегам» — Баста, CENTR | публичный `48591944`, 5:03, «Баста+»: https://musictracker.ru/track/48591944 | Подтверждён внешний пример; неизвестно, какой трек/альбом выбран на HONOR 50 и под каким ID реально лежит CELIKOM approved. |
| «Хлоп-Хлоп» — GUF, Птаха | исторический реальный CELIKOM catalog service_track_id `42498648`, 163360 ms; https://wbsale.ru/track/42498648 | Конкретное расхождение порядка артистов доказано A1-405, а не предположено. |

**Важный пробел доказательства:** доступа к live CELIKOM DB и новому privacy-safe телефону export в этом исследовании не было. Поэтому реальные текущие `tracks` / `track_replacements` для первых трёх случаев и точные `MediaSession/FileInfo` tuple остаются UNVERIFIED. Запрещается объявлять эти публичные ID фактическими ID в телефоне или создавать для них hardcoded exceptions.

## Защита сервера: доказанный предел существующего dedup

- `tracks` уникален по `(service, service_track_id)`, `track_replacements` — один active approved на `track_id` (migration 001), но нет DB-эквивалентности из нескольких publisher IDs одной подтверждённой версии.
- `TrackRequestService::submit` проверяет approved/pending и ON DUPLICATE KEY только относительно присланного ID. Неверный alias ID может пройти как новая заявка.
- `UploadService::upload` защищает `request_id`, одинаковые байты `sha256` и pending/approved для присланного `track_id`; неверный второй ID, особенно с другим аудиофайлом, не обязательно сопоставит с существующей версией. Факт реальной отправки дубликата НЕ установлен.
- `reward_ledger` уникален по `audio_asset_id` и `replacement_id`; не по доказанному canonical song identity. Значит две разные фонограммы/хеши под alias ID могут при последующей модерации оказаться двумя бонусными кандидатами; это архитектурный риск, а не факт ошибочного начисления.

## Проверяемое исправление (только после live read-only evidence)

1. Протокол независимых идентичностей: `selected MediaSession ID` ≠ `source-bound publisher ID` ≠ `catalogue resolved ID` ≠ `numeric fallback`. Для каждого сохранять происхождение/доверие и привязку к song revision, account/owner epoch, edition и duration. Самосравнение fallback не считается verification.
2. Сначала получить READ-ONLY пару из snapshot (`mediaId/mediaUri`, exact source publisher если уже имеется, title/artist/album/duration), catalog `tracks` + approved/pending `track_replacements` + status API на каждый допустимый ID. Доказать, что numeric fallback является тем же canonical publisher/edition, прежде чем отдавать `none` с активными действиями.
3. На Android разграничить `PRESENT_VERIFIED`, `ABSENT_VERIFIED`, `UNRESOLVED`, `CHECKING` (или эквивалентные proof flags поверх сохранённых A1-487 текстов). Ошибка metadata / иной edition / неизвестный ID НИКОГДА не разрешает submit. При signed positive current-song evidence подавлять false NONE; displayed status и шторка должны следовать одному подтверждённому результату. Существующую возможность настоящего NONE в «Моей волне» сохранить при независимой авторитетной ID-проверке.
4. Не делать fuzzy title-only matching, автоматических перестановок 4+ артистов и слияния ремикса с оригиналом; alias/equivalence создавать только по подтверждённому издательскому ID или однозначному read-only каталожному доказательству с edition/duration. Ambiguity => закрытые CTA и нейтральное сообщение.
5. На сервере проверять каноническую identity/alias-группу ПЕРЕД Suggest/Upload под транзакционной блокировкой; approved/pending alias => не создавать новую запись, не инициировать бонус. Защитить итоговую модерацию/reward на уровне canonical version identity, а не только asset SHA; сохранить нынешние idempotency, уникальности и правила начислений для реальных новых песен.
6. Сохранить А1-487 WebPanel/notification/cards/rights/moderation/benefits. Не трогать audio/FileInfo/Cipher/decoder/cache/restart/StopStart/owner Yandex player/signing. Только status/action read-only consumer и при необходимости изолированный server endpoint/transaction.

## Обязательная read-only диагностическая таблица перед кодом

Для каждого из четырёх кейсов и контроля «Моя волна» получить без личных токенов: `selected_media_id`, `selected_media_uri_id`, `snapshot_revision`, `owner_epoch`, `publisher_id_if_strictly_bound`, `title`, `artist`, `album`, `duration_ms`, `status_metadata_reply + reason`, `status_exact_reply`, `server tracks.service_track_id`, `track_replacements.status/is_active/disabled_at`, `identity_provenance`, `CTA before/after`. Не выгружать личные raw owner TXT / cookie / asset paths в GitHub. Результат в GitHub — обезличенные доказательства и SHA raw диагностического файла без его содержимого.

## Матрица приёмочных тестов до единственной кандидатной APK

- Все три новые false-NONE + исторический «Хлоп-Хлоп»: наличие версии распознаётся, нет ни формы повторной загрузки, ни Suggest POST.
- Реально не загруженная обычная песня и новая в «Моей волне»: после независимого подтверждения точного ID — `none`, обе формы по действующей A1-487 логике, upload при валидной длительности.
- «Крылья» 4:32 vs 4:44, «Ау» vs «Ау (мне без тебя никак)», remix/remaster, 2/3 артистов, 4+ артистов, альтернативные альбомы и editorial feat: никакого ложного cross-edition APPROVED.
- stale/HTTP 404/429/5xx, rapid A→B→A, закрытие/открытие панели, шторка при закрытой панели, Stop/Start и ownerEpoch, старые callback: закрытые кнопки; последняя ревизия побеждает.
- Параллельные POST с одинаковым и разными `request_id`, с одинаковым/разными аудио на один canonical alias-set, гонка moderation, два alias ID и одинаковый SHA / разный SHA: одна pending/approved сущность и не более одного бонусного события на каноническую версию; совершенно новая версия не блокируется.
- Обязательно полный diff/hashes/file-by-file rollback gate согласно A1-488 EXACT-DIFF protocol ДО сборки; затем compile, PHP/Java/JS/state/protocol tests и реальный HONOR 50 audio/UI owner acceptance. Никакого GO по одним CI.

## Текущая оценка

**Причинная архитектурная цепочка доказана исходниками. Конкретное несовпадение metadata/ID для каждого из трёх новых треков ещё не доказано live данными.** Следующий допустимый шаг: read-only cross-check и тест-контракты; не делать APK по одной эвристике. GOLDEN A1-487 остаётся единственной основной версией.