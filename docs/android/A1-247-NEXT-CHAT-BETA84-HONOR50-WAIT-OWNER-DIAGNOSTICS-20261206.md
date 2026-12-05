# CELIKOM Android A1 — №247: BETA84 HONOR 50 — WAIT OWNER DIAGNOSTICS — 06.12.2026

> **Следующий чат: пока ничего не делать.** Владелец отправит свежий полный TXT диагностики BETA84 **в следующий чат**. До получения этого файла нужно только ознакомиться с документацией, подтвердить ознакомление и ждать. Не начинать анализ исходников, исправления, коммиты, CI, тесты, сборки или эксперименты.

## 1. Контрольная точка

- Репозиторий: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- HEAD перед этим документационным обновлением: `dca6ffbf23842e5e0ed11cc025baf05e147f2a9f`.
- BETA84 source commit: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa`.
- Главный утверждённый план: [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md) — не менять.
- Архитектурные приоритеты: [№229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md) — сохранять.
- Техническая история BETA84: [№246](A1-246-NEXT-CHAT-BETA84-NESTED-DATASOURCE-HONOR50-WAIT-DIAGNOSTICS-20261205.md).
- Более ранняя диагностика и Factory evidence: [№244](A1-244-BETA83-SIGNED-HX0-EOS-DIRECT-LO96-NEXT-20261205.md).

## 2. BETA84 APK и подтверждённые CI результаты

- Приватная APK: [CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-09d206821894c59f7183/CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk).
- Размер: 71,778,284 bytes.
- SHA256: `e3a8c189ddd92a842bcd8b529f477cdaca8fbfb48e10aaccf2d0aafbed296738`.
- Приватный draft: [GitHub release](https://github.com/manufact-test/nomusic/releases/tag/untagged-09d206821894c59f7183), release ID `470672751`, `draft=true`.
- Полный export-enabled CI [#47570483373](https://github.com/manufact-test/nomusic/actions/runs/47570483373) — SUCCESS; APK, provenance и SHA256 receipt сверены.
- APK предназначена для установки поверх BETA83 без удаления приложения/данных.
- BETA84 — диагностическая сборка. **Реальная подмена музыки пока не подтверждена.**

## 3. Что реализовано в BETA84

- Signed DEX audit подтвердил, что `RetryingBalancingDataSource$b` — Factory wrapper, реализующий `CC2$a`, с одним declared instance field точного типа `CC2$a`.
- Связь original Child Factory проверяется через unique typed field и точную object identity.
- Добавлен read-only observer open/read/close на точном DataSource product вложенной Factory, если контракт разрешён однозначно.
- Оригинальные open/read/close вызываются без изменения аргументов и без чтения содержимого аудиобуфера.
- Никакой ALT route или подмена в BETA84 не включены.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` сохраняется.

## 4. До получения TXT — строгий запрет на работу

Следующий чат обязан:

1. Прочитать этот документ №247.
2. Прочитать №246, №244, главный план №204 и приоритеты №229.
3. Подтвердить, что ознакомился.
4. **Ждать TXT, который владелец отправит именно в этот следующий чат.**

До получения TXT запрещено:
- анализировать или изменять исходники;
- делать коммиты или менять документацию;
- запускать CI, тесты, сборки или выпускать APK;
- проводить эксперименты или придумывать новые задачи;
- трогать #120/HOST0, архитектуру, постоянную подпись и защитные проверки;
- трогать `main`, Windows, backend, OTA или stable.

Не просить владельца отправлять диагностику в предыдущий чат. Файл придёт в следующий чат после этого handoff.

## 5. Действия после получения BETA84 TXT

Когда владелец приложит полный TXT **в следующем чате**:

1. Прочитать весь файл, не ограничиваться концом или отдельными строками.
2. Подтвердить активные BETA84 build markers и выделить события именно BETA84 main process; старые накопленные события предыдущих версий не смешивать с новой сессией.
3. Проверить:
   - `AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK` — REGISTERED / ALREADY_COVERED / CONTRACT_UNAVAILABLE;
   - `MODE0_FACTORY_SOURCE_LINK` — direct same ref или unique typed nested field;
   - фактически выбранный Source и его связь с selected Track/Album/edition;
   - PeriodID и SLOT_B;
   - S01–S08, особенно S02 descriptor, S07 DataSource open и S08 renderer;
   - все `DIRECT_LO96_TARGET_STREAM_*` статусы/счётчики;
   - `CURRENT_CREATOR_SOURCE_JOIN`;
   - `WARM_AT_PREPARE`, owner grant/signature/range, DataSource armed, AUDIO_OPEN и AUDIO_READ.
4. Сопоставить результаты с BETA83 baseline в №244/№246.
5. Назвать **первый фактически оставшийся разрыв**. Не перепрыгивать через неподтверждённые связи и не делать вывод по одной регистрации hook.
6. Только после этого продолжить работу строго по порядку плана №204 и ограничениям №229. Не начинать с нуля, не менять архитектуру и не искать новые подписи.

Регистрация hook, совпадение Factory field или сам факт source read не доказывают, что звучит CELIKOM-файл. Критерий цели — слышимая альтернативная «Как в 2010-м» через исходный Yandex decoder без второго player, PCM/AudioTrack и двойного старта.

## 6. Обязательные неизменные ограничения

- `SOURCE_FIRST_BATCH_READ_ONLY=true` — сохранять до доказанного выполнения условий плана.
- Не включать ALT route и не снимать защиту ради демонстрации.
- Сохранять #120, HOST0, существующую архитектуру и постоянную подпись.
- Не искать новые подписи и не переписывать host/LSPatch.
- Не трогать `main`, Windows, backend, OTA или stable.
- Не менять главный план №204.
- Не выпускать публичный релиз из приватного диагностического draft.

**Текущий статус:** BETA84 приватно собрана и выдана; ожидается свежая диагностика владельца. Следующий чат должен только ознакомиться с документами и ждать TXT. После TXT — анализ и продолжение разработки по первому доказанному разрыву.
