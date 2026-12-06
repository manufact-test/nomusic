# CELIKOM Android A1 №252 — реальная BETA86 диагностика HONOR 50 и строгое позднее issuer-сопоставление

**Дата:** 06.12.2026. **Продолжаем только утверждённые №204 и №229; №248 (ChromaSync) закрыт.** Это контрольная точка BETA86, не новый план.

## Полученная диагностика

Владелец прислал `CELIKOM-A1-Diagnostics-1796553614068.txt` (1982 строки). **Приватный TXT не коммитить.** Активная MAIN-сессия подтверждена `NAV_V86_Y2025_ISSUER_CURRENT_SOURCE_TICKET_READONLY` и экспортом `A1_BETA86_ISSUER_CURRENT_SOURCE_TICKET_READONLY_20261206`. Паспортные секции после MAIN и старые вращающиеся журналы не смешивать с MAIN.

- Настоящий выбранный путь сохранился: `SESSION_1_S01_FILEINFO`–`S08_RENDERER=SAME_SELECTION`, `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`, `DIRECT_LO96_TARGET_STREAM_NON_EOS=FEW`; `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY` **оригинального** звука.
- **Прогресс против BETA85:** `SESSION_1_WARM_AT_PREPARE=MPEG_READY` (в BETA85 было `PENDING`), но это только готовность разрешённого локального файла, НЕ его включение.
- **Оставшийся первый разрыв:** `ISSUER_VALUE_OTHER_NUMERIC=FEW`, `ISSUER_ASYNC_ID_OBSERVED=FEW`, но `ISSUER_ASYNC_CREATOR_BOUND=NONE`, `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`. Нельзя утверждать, что какой-либо асинхронный API `trackId` соответствует именно выбранному Source; соседний prefetch остаётся допустимым объяснением.
- `ORIGINAL_ALBUM_REF` — это реальный Java Album объект, **не доказательство независимого издательского AlbumId или editionId**.
- `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `SIGNED_MPEG_READY=ONE`; **но** `GRANT_ADMITTED/DECISION_ALTERNATE/DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. Утверждений об альтернативном звуке нет.
- `FIRST_OPEN_CANDIDATE_ACCEPTED=FEW`, `FIRST_OPEN_DEFERRED_ARM_REJECTED=FEW`, `DEFERRED_ARM_ENTER=NONE`; `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён. Не выдавать отклонение при read-only за доказанный дефект оригинального DataSource.

## Узкое исправление в коде после BETA86 TXT

На исходном BETA86 коде обнаружен **конкретный пропуск времени событий**: unscoped issuer `FileInfoApi @Query(trackId)` сохранял ticket, но когда ticket поступал **ПОСЛЕ** setter и последней first-open проверки, никто больше не пытался строго связать его с текущим источником. Кроме того, first-open требовал предварительно созданного `PublisherTrackIdLink`, которого при асинхронном вызове могло не существовать.

Только в `StageBAudioEvidence` добавлена повторная **read-only** сверка на уже существующем issuer API callback и убрана избыточная зависимость first-open от глобального `PublisherTrackIdLink`. Условие повышения provenance всё ещё жёсткое: один оригинальный tCa creator key, тот же wrapper/Track/реальный Album/Player Source, живой original Flow, свежее `@Query(trackId)`, **последний успешный setter epoch с тем же точным ID**. Иной prefetch, истёкшее окно, другой source или Next — отказ. Никаких новых hook, новых ID-полей, сырых ID в TXT, grants или ALT.

Отдельный JVM regression проверяет поздний ticket, чужую предзагрузку, истёкший ticket и Next. **Рабочий source checkpoint:** `3d84b323d9b03116c43940b7fe30cbd4695a838f` (два исправления теста/кода). [JVM observer CI #47640059791](https://github.com/manufact-test/nomusic/actions/runs/47640059791) SUCCESS, [JVM + native Android CI #47640059771](https://github.com/manufact-test/nomusic/actions/runs/47640059771): JVM SUCCESS, native **ещё проверяется на момент записи**. Не считать phone/audio proven.

## Дальше строго №204

1. Получить итог native gate и только затем принимать решение об owner-only BETA87 APK с осмысленной повторной проверкой этой конкретной гонки.
2. Если выбранный source получит `SESSION_1_ID_PROVENANCE=ISSUER_ASYNC`, переходить к независимым publisher AlbumId/editionId, grant и существующему deferred Factory→DataSource→decoder. Если нет — не подставлять догадки и не размножать диагностики; зафиксировать, что именно этот FileInfo issuer ticket отсутствует для выбранного трека.
3. Не трогать #120/HOST0/постоянную owner подпись, `SOURCE_FIRST_BATCH_READ_ONLY=true`, main, Windows, backend, OTA, stable; не возвращаться к исследованию конкурента, глобальным DEX sweep, новому host или #170 APK.

**Статус:** реальная подмена аудио пока НЕ подтверждена; это не рабочий продуктовый релиз.
