> **Исторический source-only этап.** A1-522 включён в опубликованную CELIKOM 100.17 / 24025645, [A1-524 final release](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). Устаревший запрет на выпуск в тексте ниже был снят отдельным разрешением владельца. ID-B runtime всё ещё требует диагностики HONOR 50.

# CELIKOM A1-522 — ID-B exact Source parent / distinct Child MediaItem; SOURCE ONLY

**Дата:** 24.12.2026
**Репозиторий:** `manufact-test/nomusic`, только `main`
**Public Stable:** **100.16 / versionCode `24025644`**; владелец подтвердил OTA на HONOR 50.
**Статус:** подготовлено **только source-only read-only исправление ID-B**, новая версия не создана. Перед подписанием, OTA, Floki и админкой **СТОП: отдельное решение владельца**.

## Проверенная диагностика 100.16

Полный TXT: `CELIKOM-A1-Diagnostics-1798105296412.txt` (владелец передал 24.12.2026).
- Runtime: `WINDOW_BUILD_VERSION=V24025644`; `A1_481_FORENSIC.version_code=24025644`.
- Coverage: **84** attempts, **0** exact chains, **0** complete ID-B; 13 prepared periods observed; 14 issuer evidence; 15 producer items; `child_births_observed=0`.
- В архиве: **266** записей ID-B, `dropped=0`; архив содержит копии основного журнала. Начальный основной журнал имел один большой gap (308816 bytes / 1203 events), поэтому нельзя считать физическое количество строк уникальными вызовами.
- `A1_513_IDB_CHILD_CALL_PROOF`: 13 уникальных успешных Child с `PROVISIONAL_IDB_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR`; ещё один Child отклонён `A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT`. С учётом архивных копий это 20 SUCCESS и 2 UNAVAILABLE в файле.
- Все **13** уникальных успешных Child упирались в `CHILD_BIRTH_ORIGINAL_PARENT_LINK_NOT_EXACT`. Их `derived_item_token` и `source_token` равны токенам `selected_media_item_token` и `source_token` поздних `A1_516_IDB_SELECTED_READ_DATASOURCE=PREPARED_PERIOD_STORED`, но этого недостаточно для полного ID-B.
- Вывод: A1-518 исправил ошибку Wrapper equality; следующий конкретный блокер находится в сохранении исходного родительского MediaItem.

## Установленная причина и узкая коррекция

В `StageBAudioEvidence.recordA1513IdBChildBirth` Child-вызов передавал `chain.getArg(2)` как parent MediaItem и одновременно требовал равенство с `OriginalMediaSourceItemLink.item`, закреплённым за **конструктором исходного Source**. Это разные роли объектов. Уже существующий код `onOriginalChildSelectedSetterDescriptor` специально допускает отдельный Child item при точной связке Source+Wrapper+owner+configuration; производный MediaItem Child отдельно привязывается к выбранному Period.

Изменено **только для ID-B**:
1. `StageBAudioEvidence.java`: отдельный `classifyA1522IdbSourceParent` строго проверяет исходный Source, Wrapper, owner/configuration по Java `==`, существование живого parent item, отсутствие конфликта. При точной связи ledger хранит **реальный родительский item Source**, а исходный Child argument остаётся отдельно проверен прежним `OriginalChildCallProof.item` и `hasExactOriginalChildMediaItem`. Никаких lookup по названию, времени, порядку, snapshot или ID-A.
2. Если source parent и Child item различаются при доказанном точном контексте — диагностический статус `CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT`. Если связи нет, явные fail-closed причины: missing/ambiguous, conflict, source/wrapper/context mismatch или weak expiry.
3. `ExitCallsiteWitness.java`: только в вызов read-only ID-B передаются исходные аргументы `chain.getArg(0)` (owner) и `chain.getArg(3)` (configuration).
4. `NativeSourceBatchTraceTest.java`: JVM проверки допускают только exact distinct parent; отклоняют чужой Source/Wrapper, чужие owner/config, conflict и умершие weak references.
5. `test_a1_495_status.py`: посимвольная golden-audio нормализация учитывает два новых аргумента только внутри удаляемого ID-B diagnostic блока. Сам audio-код не менялся.

**Не изменялись:** ID-A, `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, воспроизведение/Player/audio, FileInfo strict join, кнопки/статусы, API/backend/админка, Windows и A1-514.

## Проверки и дальнейшее решение

- Source-only + JVM + golden safety: [run 51562284372](https://github.com/manufact-test/nomusic/actions/runs/51562284372) — **SUCCESS**. `NativeSourceBatchTraceTest` и защищённые status/CTA и audio assertions прошли.
- Независимая source/Android проверка: [run 51562284186](https://github.com/manufact-test/nomusic/actions/runs/51562284186) — запуск инициирован, конечный статус проверить до объявления готовности к release.
- Private owner workflow validation: [run 51562284126](https://github.com/manufact-test/nomusic/actions/runs/51562284126) — `validate-private-target-generators=SUCCESS`; `build-and-deliver=SKIPPED`, **APK не создавался** (никаких build-only маркеров).

**Следующий шаг — сверка с владельцем.** Нельзя самостоятельно выпускать 100.17 или поднимать versionCode. Только при отдельном разрешении владельца перейти к штатной A1-497 signed OTA, затем собрать полный TXT HONOR 50 и проверить реальные `A1_513_IDB_CHILD_BIRTH`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, точный issuer, producer и metadata одной играющей песни. До этого подтверждённых публичных ID-B нет; админку не трогать.
