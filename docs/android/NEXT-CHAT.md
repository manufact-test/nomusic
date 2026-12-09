# CELIKOM Android A1 — MAINLINE-1 / NEXT CHAT HANDOFF

**Актуально: 9 декабря 2026. MAINLINE-1 — первая рабочая версия CELIKOM Android A1.** Владелец подтвердил не только одну песню: на существующей установке HONOR 50 / Android 13 работает целый альбом примерно из 10–20 композиций, включая «Ау» и «Метамфетамир». По сообщению владельца работают пауза/возобновление, перемотки и возврат назад; заметных лагов нет.

**Не просить владельца повторно проходить весь альбом.** Теперь задача — точно связать уже работающие узлы диагностикой, разобраться в коде и удалить доказанно ненужные старые эксперименты, не повредив рабочий звук.

## Обязательные документы

1. [A1-326 — owner album PASS, diagnostics and code cleanup handoff](A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md) — главный актуальный план следующей работы.
2. [A1-325 — первая рабочая версия MAINLINE-1](A1-325-FIRST-WORKING-VERSION-ACCEPTANCE-AND-STABILIZATION-PLAN-20261209.md) — исходная фиксация механизма и артефакта.
3. [README Android](README.md) — индекс.
4. [Инструкция владельцу](../../android/native-yandex-hooklab/device-host0-trial/README-RU.txt).

Старые BETA handoffs и документы до MAINLINE-1 — только история, не текущие инструкции.

## Репозиторий и checkpoints

Repository: `manufact-test/nomusic`  
Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

- Рабочая APK MAINLINE-1 исторически собрана как BETA120.
- APK source/build commit: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Текущий branch HEAD на момент handoff: `359b6bd2b8e2df375457cf34a69978f33abb1146`; коммиты после code checkpoint — документация, не изменения рабочего Android-кода.
- APK SHA-256: `027deeeecadfec8fdc843741ff782cf5ffb0aac3862e166e38744c951536224c`.
- Workflow [48358786906 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48358786906).
- Историческая Draft Release остаётся unpublished.

Не менять/не переименовывать уже подписанный исходный APK, его подпись или SHA. Новые сборки и актуальные маркеры именовать MAINLINE-1, без BETA.

## Что уже подтверждено

Рабочий путь:

`original Yandex TrackId context → CELIKOM signed Resolve → signed grant + Range validation → FileInfoGrantCache → Retrofit Response / FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder / ExoPlayer → Android AudioTrack`.

Последний owner TXT: `CELIKOM-A1-Diagnostics-1796838615659.txt`. В нём есть реальный DTO patch, Cipher marker init/passthrough и упорядоченная последовательность FileInfo cache hit → MPEG codec → AudioTrack play. Ключевое исправление — запуск exact TrackId Resolve до возврата исходного DTO при отсутствии cache/pending; ожидание не на main thread.

Новый ручной PASS владельца: альбом примерно из 10–20 композиций, включая «Ау» и «Метамфетамир», pause/resume, seek, возврат назад; заметных лагов нет. Это owner-reported manual acceptance, но ещё не полная корреляционная трасса.

## Что делать — начинай сразу, план уже подтверждён

### 1. Аудит рабочей архитектуры

Сначала обнови branch и проверь diff от `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Прочитай A1-326 целиком.

Исследуй реальные call sites, регистрацию hooks, Resolve/cache/grant, DTO patch, Cipher passthrough, codec/AudioTrack, control events и diagnostic export. Главные исходники и ориентировочные линии перечислены в A1-326.

Составь короткую карту узлов: `ACTIVE_REQUIRED / ACTIVE_SUPPORT / OBSERVABILITY / LEGACY_CANDIDATE / UNUSED_PROVEN`. Учитывай реальные вызовы, тесты и runtime evidence. Ноль событий сам по себе не доказывает, что код мёртв.

### 2. Расширь только read-only диагностику

Не переписывай рабочий механизм. Добавь недостающий ephemeral correlation ID / playback generation, чтобы связать:

`request → prefetch → Resolve → grant → Range → cache → Response → DTO patch → Cipher → codec → AudioTrack`

Плюс pause/resume, seek, next/previous и смену поколения трека. Не логируй raw TrackId, URL, grant, ключи, токены, email или account data.

Отдельно исправь неполноту экспорта: сейчас есть 64 KiB log cap, ротация до 32 KiB и `LOG_TRIMMED`; прошлый TXT потерял 32,840 bytes. Сделай bounded session export, который сохраняет начало и конец сессии и явно сообщает overflow/dropped/truncated. Не убирай лимиты без безопасной bounded замены.

Диагностика не должна делать network calls, ждать, спать, блокировать main thread, менять порядок hooks, DTO или декодирование.

### 3. Проверки и APK

Добавь/обнови unit, static, JVM и ARM13 проверки. Затем собери следующую owner APK с именем MAINLINE-1, проверь подпись/provenance/SHA и приложи прямую ссылку на APK и ссылку на CI run.

Не проси владельца тестировать все 10–20 песен заново. После установки новой диагностической APK нужен только один короткий capture на уже известной песне: запуск → pause/resume → одна перемотка → при необходимости соседний трек → экспорт полного TXT.

### 4. Очистка после карты и диагностики

После анализа нового TXT классифицируй старые PCM, Native Renderer/SampleStream, Child→Factory→DataSource и другие экспериментальные узлы. Удаляй только доказанно неиспользуемое, маленькими партиями, с тестами после каждой. Не делай массовый рефакторинг огромного `ExitCallsiteWitness.java` одним коммитом.

### 5. Затем продуктовая подготовка и админка

После чистки — короткий smoke test уже известной песни, если изменения затронули playback. Затем вернуться к существующей админке и согласованной логике 3-дневного trial, серверного entitlement, оплаты и отзыва доступа. Не создавать параллельную систему.

## Неприкосновенные ограничения

- MAINLINE-1 — единственная рабочая база. Не начинать новую архитектуру и не возвращаться к старым BETA.
- Не трогать FileInfo/Cipher без конкретного воспроизводимого дефекта.
- Одна существующая установка на HONOR 50 / Android 13, основной аккаунт, VPN РФ.
- Не uninstall, не очищать данные, не выходить из аккаунта, не создавать вторую копию Яндекс Музыки.
- Все APK — обновлением поверх текущей установки.
- Не публиковать историческую Draft Release.
- Не говорить «готово» до завершения CI и проверки APK.

**Владелец уже подтвердил план и дал разрешение сразу начинать аудит, диагностику и очистку доказанно ненужного кода. Не запрашивай повторное согласование каждого шага. Сначала карта реально работающей архитектуры, затем read-only диагностика и полный export, после — безопасная очистка.**
