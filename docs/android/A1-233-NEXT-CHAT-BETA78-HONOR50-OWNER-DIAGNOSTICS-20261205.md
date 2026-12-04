# CELIKOM Android A1 №233 — BETA78 приватно выпущена, ожидается диагностика HONOR 50

Дата: 05.12.2026. Прямое продолжение №231, №232 и утверждённого плана №204.

## Приёмка выполненной CI-работы

Рабочий репозиторий `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

- **Исходный APK-коммит:** `d2dbd766b29041317afaf3fb3147f62bce0ffda4`.
- **CI:** https://github.com/manufact-test/nomusic/actions/runs/47442604865 — **SUCCESS**, JVM, read-only module, native Android13 ARM64/ARMv7, publisher-first 75s и проверка постоянной подписи.
- **Приватный draft release:** https://github.com/manufact-test/nomusic/releases/tag/untagged-c0d954884e8ec4b3d3e9; draft release ID `469820021`, четыре проверенных файла, не stable.
- **APK:** `CELIKOM-A1-BETA78-HOST0-Y2025-HONOR50-20261205.apk`, 71 765 996 байт; SHA256 `c76ed8c3fabd365bc6c28f458bcfed482e9769d61175677c042cd2e9fe0a4005`.
- `README-RU.txt` и `BUILD-PROVENANCE.json` в том же draft. Реальный источник APK — указанная экспериментальная ветка, выпуск в GitHub Releases через main — только метаданные доставки, исходники main НЕ трогали.
- Нативный CI действительно поднял Android 13 на ARM64+ARMv7 и проверил штатную регистрацию/совместный запуск. Это **не подтверждение слышимой подмены**.

## Реализовано из BETA77 → BETA78

Исходный `Ir8` сохраняет отдельно parent `Of6` и собственный derived Child `Of6`; прежняя проверка ошибочно отбрасывала этот случай как `ORIGINAL_IR8_OF6_REFERENCE_DIFFERENT`. В `Native120Mode0Ir8ChildBridge`, `StageBAudioEvidence`, `ExitCallsiteWitness` привязка учитывает два оригинальных объекта и продолжает fail-closed удостоверение Track / real Album / Factory / setter epoch / current Timeline. CI-тесты включают отрицательные случаи parent/derived mismatch, foreign child, incomplete donor, sibling prefetch.

Отдельно починен **инфраструктурный CI-блокер**: не диагностировались ранние падения временного Redroid Android13; теперь stderr классифицируется фиксированными безопасными enum, контейнер сохраняется до инспекции и затем очищается. После первой ошибочной версии Shell был добавлен обязательный `bash -n` gate; итоговый native Android13 — SUCCESS.

## Следующий шаг строго по плану №204

1. Получить **именно BETA78** диагностику с HONOR 50 после воспроизведения разрешённого «Как в 2010-м». Требовать `DIAGNOSTIC_BUILD=NAV_V78_Y2025_ORIGINAL_DERIVED_CHILD_SOURCE_FIRST` и `DIAGNOSTIC_BETA_BUILD=A1_BETA78_ORIGINAL_DERIVED_CHILD_SOURCE_FIRST_20261205`, иначе это старые V76/V77 строки.
2. Отдельно изучить `AUDIO_CHROMA120_MODE0_ORIGINAL_DERIVED_OF6`, `AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD_ABI_REASON`, `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH`, `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN` и наличие `Flow` реального Album; не выдавать факт derived-объекта за факт выбранного трека.
3. Продолжить решать неустранённый ClassLoader compatibility `CC2` в существующей #120, не трогая LSPatch/host, новые подписи, модификацию издательского DEX.
4. Реально подтвердить exact `Factory → Period ID → preprepare → DataSource → first open/read`. В BETA77 были `MODE0_FACTORY_PERIOD_ID_NO_ORIGINAL_FACTORY_LINK`, `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`; настоящая альтернатива не доходила до `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`.
5. **Не отключать `SOURCE_FIRST_BATCH_READ_ONLY`** ради положительных счётчиков. Нельзя создавать второй player или PCM-mixing, менять #170 основной, backend, Windows, main, OTA, stable, схему host и подписей. До доказанной selected Track + real Album + edition + queue + approved signed audio все источники строго fail-closed.

Исходный рабочий запуск/авторизация/обычные песни BETA76 подтверждены владельцем; BETA78 пока требует живую приёмку на устройстве. Документы для следующего шага: №204 (главный план), №229 (приоритеты владельца), №230, №231 (BETA77 диагностика), №232 (реализованный derived fix), настоящий №233.
