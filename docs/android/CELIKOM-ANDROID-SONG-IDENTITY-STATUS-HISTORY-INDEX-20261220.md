# CELIKOM Android — история определения песни, статусов и двух кнопок

**Дата:** 20.12.2026. Только исторический справочник перед новым замечанием владельца; **не ТЗ на новый рефакторинг**.

## Текущая GOLDEN

**Принята владельцем A1-486, versionCode 24025612**; точный APK-source SHA `544df47796842040001b95eec92c65f5df743568`, snapshot-ветка `golden/android-a1-v24025612-a1-486-accepted-20261220`, пакет `pro.celikom.yandex.nativeclonelab`, owner certificate SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Сохранены A1-485 и более ранний audio GOLDEN как предыдущие контрольные точки. От пользователя 20.12.2026: текущая версия «вроде бы ... всё нормально» и просьба объявить её GOLDEN. Это не означает, что каждая отдельная комбинация новой матрицы тестов доказана на устройстве.

**Правила:** никаких новых изменений аудио, Stop/Start, исходного Yandex Player, FileInfo/Cipher/decoder/cache/restart, не менять код A1-486 GOLDEN. Пока пользователь не описал большой нюанс — только изучение. Бонусы и друзья отложены.

## Где находятся те тяжёлые задачи и прежние неудачные попытки

1. **12–13 декабря, A1-388—A1-391**:
   - [A1-388](A1-388-CURRENT-TRACK-ID-UI-20261212.md), [A1-389](A1-389-PUBLISHER-TRACK-ID-UI-20261212.md), [A1-390](A1-390-CURRENT-SONG-VERSION-STATUS-UI-20261212.md), [A1-391](A1-391-EXISTING-TRACK-ID-TO-VERSION-STATUS-BUTTONS-HANDOFF-20261213.md).
   - `MediaSession Snapshot.id/mediaId` — это идентичность выбранного UI-трека, но не гарантированно точный `publisher Track ID` из запроса FileInfo. Вывод ID в интерфейс не решил проблему; строку позже убрали. Presence query и аудиогранты нельзя запрашивать по чужому/неподтверждённому MediaSession ID. A1-391 помечен как устаревший.
2. **13 декабря, A1-392—A1-399**:
   - [A1-392](A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HANDOFF-20261213.md), [A1-393](A1-393-PRESENCE-STATE-UI-STABILITY-HANDOFF-20261213.md), [A1-394](A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md), [A1-396](A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md), [A1-397](A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md), [A1-398](A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md), [A1-399](A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md).
   - Уже есть источник настоящего publisher TrackId: аргумент `Query("trackId")` в существующем FileInfo API proxy. Ошибка A1-393: `publisherTrackId.equals(current.id)` — два разных пространства ID, сравнение ломает статус. Другой риск: prefetch запроса A при metadata B, A→B→A и старые HTTP callbacks, наследование статуса другой песни. Надо строго учитывать metadata revision, owner epoch, generation/sequence. A1-393/A1-397 owner-FAILED. Старые ТЗ по переписыванию native hook отменены; **не использовать их как разрешение трогать защищённый audio path**.
3. **14 декабря, A1-400—A1-404**:
   - [A1-404 current-song audit](A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md) и [A1-399 handoff](A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md).
   - `NativeCurrentSong.State` уже объединяет title/artist, publisher id, revision, ownerEpoch, stateSequence, versionStatus, refreshing и CTA flags. Старый `versionStatus` мог сохраняться на refresh, когда кнопки уже disabled: расходились статусная строка и кнопки. UI должен читать **один согласованный snapshot** и не применять stale callback.
4. **15–17 декабря, A1-405, длинная серия аудита статусов**:
   - [Хронология попыток и регрессий](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md), [три варианта](A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md), [ложный NONE 24025564](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md), [последний handoff A1-405](A1-405-NEXT-CHAT-HANDOFF-20261217.md).
   - Вариант 1: точный проверенный publisher Track ID — хорошо, когда он доступен, но не охватывает некоторые текущие песни.
   - Вариант 2: read-only metadata resolver по title+artist+album+duration (длительность ±1500 мс, ровно одна каталожная строка). Для неоднозначности или отсутствия совпадения нужен `UNKNOWN/NOT_INDEXED`, **не `NONE`**. История «Хлоп-Хлоп» (GUF/Птаха, TrackId 42498648) показала проблему порядка исполнителей. Широкое fuzzy/permutations с искусственными фикстурами откатили — оно не доказывало production-статус.
   - Вариант 3: alias index оставался резервным, не принят как самовольный следующий шаг.
   - 24025564 owner-FAIL: при `METADATA_RESOLUTION UNKNOWN/NOT_INDEXED` fallback запрос по числовому MediaSession ID давал `WINDOW_EXACT_RESULT=NONE`, после чего UI ошибочно открывал обе кнопки `CTA_S1_U1`. Числовой формат ID не доказывает его происхождение. Предыдущий `DTO_PATCH`, HTTP 200 и успешная сборка не являются доказательством правильной идентичности.
5. **19–20 декабря, A1-480—A1-485, UI и модерация**:
   - [A1-480 upload/UI follow-ups](A1-480-POST-TEST-UPLOAD-UI-FOLLOWUPS-20261219.md), [A1-481 handoff](A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md), [A1-482 audit](A1-482-OWNER-RUNTIME-AUDIT-20261220.md), [A1-483 handoff](A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md), [A1-484 regression](A1-484-PLAYBACK-STATUS-AND-UPLOAD-CARD-OWNER-TEST-20261220.md), [A1-485 accepted](A1-485-GOLDEN-STATUS-WINDOWS-CONTRIBUTIONS-OWNER-TEST-20261220.md), [A1-486 UI](A1-486-TRIAL-BENEFITS-RIGHTS-OWNER-TEST-20261220.md).
   - A1-482 UI строка «Источник звука уточняется» не соответствовала уже подтверждённому каталожному статусу. A1-484 самовольно заменил GOLDEN статус под песней на «Режим CELIKOM включён · воспроизведение идёт» и дал возможность открывать карточку approved. Владелец отклонил.
   - A1-485 восстановил GOLDEN `NativeWindowSongPresence.View.label()` и согласовал UI с исходной таблицей состояний, сохранил separate `request_status` (предложенная песня) и `versionStatus` (версия/аудиофайл на модерации). A1-486 изменил только вход, подпись чекбокса, раздел бонусов и друзей; статусы и правила кнопок A1-485 остаются.

## Актуальная принятая матрица A1-485/486

| Каталожное состояние | «Предложить песню» | «Загрузить версию» | Под песней |
| --- | --- | --- | --- |
| `approved` — есть готовая версия | Disabled | Disabled | «Версия песни CELIKOM доступна для подмены» |
| `pending` — аудиоверсия на модерации | Только информационная карточка | Только информационная карточка | «Версия песни CELIKOM на проверке» |
| `none + request_status=pending` — лишь предложена песня | Карточка предложения, без повторного POST | Форма загрузки, если все server/ID/duration gates пройдены | «Версия песни CELIKOM ещё не загружена» |
| `none + request_status=none` | Форма предложения | Форма загрузки | «Версия песни CELIKOM ещё не загружена» |
| `checking/unknown/mismatch/no session` | Небезопасные действия отключены | Небезопасные действия отключены | Проверка/неопределённость, никакой ложной готовности |

**Ключевые разделения:** наблюдаемая MediaSession песня != publisher Track ID != версия в каталоге != реально выбранный воспроизводимый аудиоисточник; «песню предложили» != «аудиофайл загружен и проходит модерацию». Кнопка открытия информационной карточки != разрешение отправить повторный POST. Все действия только для подтверждённого текущего трека; чужие/stale callback не могут открывать действия.

## Кодовые ориентиры (не менять до нового ДЗ)

- Android consumer/UI: `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`.
- Состояния/версионные подписи: `NativeCurrentSong.java`, `NativeWindowSongPresence.java` в том же пакете; единственный native hook boundary `ExitCallsiteWitness.java` **защищён GOLDEN**.
- Сервер: `server/src/Application/TrackUploadStatusService.php`, `server/src/Application/TrackRequestService.php`, `server/src/Application/UploadService.php` (не менять без отдельного согласованного ДЗ).
- Обязательный append-only журнал: `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.

**СТОП:** задача пользователя на этом этапе — ознакомиться с историей перед отдельным описанием большого нюанса. Не собирать новую APK, не исправлять историю и не придумывать решение заранее.


## 20.12.2026 — новое owner evidence после принятия A1-486

По трём скриншотам уже загруженных песен с ложным «ещё не загружена» и одному скриншоту системной шторки с лишними кнопками произведён **только read-only разбор**, без изменений исходников и APK. Основной технический отчёт: [A1-487 owner false NONE + notification CTA forensics](A1-487-OWNER-3-FALSE-NONE-NOTIFICATION-CTA-FORENSICS-20261220.md). Суть: нотификация безусловно показывает действия при signedIn, а статусный fallback после `NOT_INDEXED` допускает `NONE/CTA_S1_U1` по неаттестованному числовому MediaSession ID. Production catalog metadata и ID трёх песен пока не сверены, поэтому точные field-level mismatches не заявлять. GOLDEN v24025612 не менялся.
