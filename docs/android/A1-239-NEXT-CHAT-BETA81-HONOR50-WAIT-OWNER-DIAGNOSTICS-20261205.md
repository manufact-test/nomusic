# CELIKOM Android A1 — №239: BETA81 HONOR 50, WAIT OWNER DIAGNOSTICS — 05.12.2026

> **АКТУАЛИЗАЦИЯ ПОСЛЕ ПОЛУЧЕНИЯ BETA81 TXT (05.12.2026):** файл `CELIKOM-A1-Diagnostics-1796475561106.txt` уже получен и разобран. Дальнейший статус и точные ограничения — [№240: BETA81, target ID не подтверждён](A1-240-BETA81-HONOR50-TARGET-ID-MISSING-NO-PREMATURE-BETA82-20261205.md). Старое указание «ждать первый TXT BETA81» ниже историческое. Для следующей проверки **именно «Как в 2010-м»**, а не контрольный «Рамиль — Ау»: текущий экспорт не содержит target `132465315`. Не утверждать, какую песню слушал владелец, по одному TXT. Не начинать новую сборку без конкретно установленной причины.


## СТОП: новый чат, ПОКА ТОЛЬКО ПРОЧИТАТЬ ДОКУМЕНТАЦИЮ

Это прямая передача разработки CELIKOM Android A1 после BETA81. Владелец устанавливает / проверяет BETA81 на HONOR 50 и **сам отправит свежую полную диагностику TXT в следующем чате**.

**До получения именно BETA81 TXT разрешено только ознакомиться с перечисленными ниже документами и подтвердить готовность принимать файл.**

Строго запрещено до получения TXT:
- Исследовать/анализировать/менять исходники, делать новые патчи, тесты, коммиты и правки документов.
- Запускать CI, сборки, APK, workflows или новые эксперименты.
- Менять архитектуру, host, подписывающий ключ, admission/identity guards, `SOURCE_FIRST_BATCH_READ_ONLY`.
- Продолжать задачи из №204 преждевременно; открывать новые направления, возвращаться к поиску подписей или начинать всё заново.
- Трогать `main`, Windows, backend, OTA, stable либо данные владельца.
- Объявлять успешную подмену по зелёному CI или по старой диагностике.

Не просить заново BETA80: файл уже разобран и результаты записаны в №238. БЕЗ нового BETA81 TXT новых технических выводов делать нельзя.

## Контрольная точка: source, CI, APK

- Repo: `manufact-test/nomusic`.
- Только рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- **Проверенный исходный HEAD BETA81 перед документационной передачей:** `e2535119d6136d9058e1ea0b354ecc2d3eec6306`.
- Этот документ — **только документационный коммит**, поэтому при открытии нового чата HEAD может быть новее source commit. Проверить HEAD только после получения TXT, перед будущей работой; не путать документационный commit со сборочным.
- Base: `#120`, `HOST0`, одна APK, постоянная owner signature; сохранять `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- **BETA81 Workflow:** [#47519294247, attempt 1](https://github.com/manufact-test/nomusic/actions/runs/47519294247) — **SUCCESS**, все jobs завершены.
- Проверены JVM + Android 13 ARM64/ARMv7 + native guest + 75-секундный publisher-first side-by-side test + owner signer + packaging + cleanup.
- GitHub draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-6ac050290de5558621aa
- **Прямая BETA81 APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-6ac050290de5558621aa/CELIKOM-A1-BETA81-HOST0-Y2025-HONOR50-20261205.apk
- Exact filename: `CELIKOM-A1-BETA81-HOST0-Y2025-HONOR50-20261205.apk`
- Asset size: `71,774,188` bytes; release includes `SHA256SUMS.txt` and `BUILD-PROVENANCE.json`.
- **Полевой тест BETA81 / реальная подмена: ещё НЕ подтверждены.**

## Читать в новом чате СЕЙЧАС, не изменяя ничего

1. **[№239 — этот документ, режим ожидания BETA81](A1-239-NEXT-CHAT-BETA81-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261205.md).**
2. [№238 — полный разбор BETA80, изменения BETA81, финальная сборка и ограничения](A1-238-BETA81-CURRENT-SOURCE-BATCH-TO-RENDERER-JOIN-20261205.md).
3. [№237 — историческая передача BETA80](A1-237-NEXT-CHAT-BETA80-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261205.md); раздел «ждать BETA80» **устарел**, BETA80 уже получена.
4. [№236 — exact Child Factory ↔ opened DataSource проверка BETA80](A1-236-BETA80-HONOR50-EXACT-FACTORY-SOURCE-LINK-20261205.md).
5. [№235 — диагностика BETA79 и Factory/source correlation](A1-235-BETA79-HONOR50-FACTORY-SOURCE-CORRELATION-20261205.md).
6. [№204 — УТВЕРЖДЁННЫЙ ГЛАВНЫЙ ПЛАН](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md); не переписывать и не заменять.
7. [№229 — source-first, no signing detour, зафиксированные приоритеты](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).

## Что известно из уже прочитанной BETA80 (НЕ считать результатом BETA81)

Из `CELIKOM-A1-Diagnostics-1796469697324.txt`:
- Для одной target selection S01–S07 коррелированы; Track→Album→Child и original descriptor/Factory/DataSource first open связаны; positive original read есть.
- Повторные `open()` для источника происходили на том же DataSource instance с одинаковыми положительными длинами; переменные позиции сами по себе не доказывают подмену.
- `CURRENT_CREATOR_EXACT_TUPLE=MISSING`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=MISSING`: связь *выбранного* Renderer с этим Track/Album/Source ещё не доказана.
- Глобальный `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY` нельзя автоматически приписать target selection; отдельно наблюдался `SETTER_NOT_TARGET_TRACK`.
- `OWNER_RESOLVE_APPROVED` и `SIGNED_AUDIO_READY` встречались, но `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ` альтернативы НЕ подтверждены.
- Реальный active SampleStream → оригинальный decoder и звук альтернативы НЕ доказаны.

BETA81 исправляет **read-only корреляцию current Source → точный Track/Album текущего setter generation** на уже существующем guarded original PeriodID/SLOT_B renderer read. Дополнительно корректно различает безопасные same-instance reopen и смену DataSource/длины. Это диагностический шаг, **не включение альтернативного аудио**.

Важно для тестов: контрольный трек по №237 — **Рамиль — «Ау»**, album `38902809`, track `144530503`. Отдельный `132465315` в №238 — диагностический target candidate «Как в 2010», чья реальная publisher ID/album identity не устанавливается одним этим числом. Не смешивать события разных треков, selection, сессий или накопленные логи.

## Только ПОСЛЕ получения владельцем BETA81 TXT

1. Прочитать **весь** новый файл; идентифицировать реальную версию `NAV_V81`, timestamp/session/selection; отделить события BETA81 от накопленных BETA80/BETA79 и старых версий.
2. Проверить новые статусы `CURRENT_CREATOR_SOURCE_JOIN`, `FIRST_OPEN_REOPEN_CONTRACT`, `CURRENT_CREATOR_EXACT_TUPLE`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN`, `S08_RENDERER` строго для **одного того же** выбранного трека/source/setter generation.
3. Сопоставить результаты с №238 и более ранними доказанными исправлениями. Установить **точный первый оставшийся разрыв**, не принимать pass S08 за готовую подмену.
4. Только после этого продолжать исправления **по существующему №204** в рабочей ветке, сохраняя #120/HOST0/подпись/read-only guard/все права и проверки, не затрагивая другие продукты.
5. Если для работы понадобится проверить HEAD — делать это **после TXT**, не до него.

**Текущее состояние передачи:** BETA81 APK подтверждена CI, private draft доступен; диагностика владельца BETA81 ещё не поступила. **Никакой дальнейшей работы до нового TXT.**
