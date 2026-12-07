> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM Android A1 №263 — передача в следующий чат: BETA88 HONOR 50, строго ждать TXT

**06.12.2026. Сохранено по просьбе владельца после выпуска BETA88.** Это продолжение проекта в рабочей ветке, НЕ новый план.

## Строгое правило начала следующего чата

**ПОКА НИЧЕГО НЕ ДЕЛАТЬ.** Владелец перенесёт первое текстовое сообщение, затем отдельно пришлёт диагностический TXT с реального HONOR 50 после установки BETA88. До появления нового TXT разрешено ТОЛЬКО знакомство с этими документами/контрольной точкой. Запрещены изменения исходников, коммиты, CI, новая APK, эксперименты, попытки «чинить» по старой диагностике и новые подписи. Никаких запросов повторно скинуть уже предоставленный документ. На первое сообщение достаточно коротко подтвердить ознакомление и готовность принять TXT.

**Только когда пользователь пришлёт свежую диагностику:** прочитать TXT целиком и немедленно приступить к её анализу, сопоставив с BETA87 и BETA88 gates. Затем без частых промежуточных отчётов выполнять выявленную конкретную задачу до проверяемого результата. При отсутствии доказательства ALT не объявлять подмену готовой. Если не подтверждён даже маркер BETA88 — прежде чем менять код проверить, относится ли файл к установленной BETA88.

## Текущая проверенная контрольная точка

- Репозиторий: `manufact-test/nomusic`.
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Исходный commit APK: `355dbe427cec5da7a88a57bc82761179b7bae16a`. Последняя сохранённая ветка до документа №263: `9a750a52e03f94f7c41c385ae88fe0c1ea0680d4`. Перед работой после TXT проверить актуальный HEAD.
- BETA88 для одного владельца, подписана **старой постоянной подписью**, собиралась на #120/HOST0; CI [#47654948240](https://github.com/manufact-test/nomusic/actions/runs/47654948240) — **JVM PASS + native ARM13 75s PASS**, private draft release ID `471216183`. Это подтверждает сборку/запуск и доставку, **НЕ слышимую подмену на HONOR 50**.
- Прямой APK из приватного черновика: [CELIKOM-A1-BETA88-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-0c9f82c45fe7fd1bba88/CELIKOM-A1-BETA88-HOST0-Y2025-HONOR50-20261206.apk). SHA256: `8f0bc0eed35b216015c6fe7e0befa0555b5f53b94f29a79f6f4bd497002694be`. Private draft, не публиковать.
- В BETA88 owner-authenticated signed CELIKOM grant для ровно одного трека «Как в 2010-м» может впервые попробовать ALT в **штатном Exo** по точному текущему original Source/Track/Child→Factory/PeriodID и full-file `UC2(uriOffset=0,position=0,length=-1)`. Для остальных треков `SOURCE_FIRST_BATCH_READ_ONLY=true`; исходный original-opened DataSource никогда позже не переключать на ALT. Никакого второго плеера.
- Publisher `AlbumId/editionId` выбранного оригинального source не доказаны; `BETA_ALBUM/BETA_EDITION` — это разрешения каталога CELIKOM, не издательские идентификаторы. Не подделывать доказательства. Seek native MP3 по исходным encoded byte offsets ещё не решён.

## Как разбирать пришедший TXT

1. Убедиться, что это свежая BETA88 на HONOR 50: `DIAGNOSTIC_BETA_BUILD=A1_BETA88_2010_OWNER_FIRSTOPEN_NATIVE_EXO_TRIAL_20261206` или аналогичный `event` внутри полного экспорта. Проверить owner activation/session, source target «Как в 2010-м» и успешный настоящий setter.
2. Отделить оригинальные `S01–S08`, source/current Timeline/PeriodID, исходную factory-product lineage, первый `UC2` open, origin-issuer proof от независимого CELIKOM grant/preflight. Не путать `WARM_AT_PREPARE=MPEG_READY` с `GRANT_ADMITTED`, `DATASOURCE_ARMED` или читаемыми ALT bytes.
3. Искать в порядке: `GRANT_ADMITTED` → `DECISION_ALTERNATE` → `DATASOURCE_ARMED` → `AUDIO_OPEN` → `AUDIO_READ` и identity of exact current source. Уточнить из фактов пользователя, слышался ли именно CELIKOM/ORIGINAL. Отрицательные и отсутствующие события — NO-GO, не считать автоматический JVM успех доказательством звука.
4. Искать реальные причины отказа: grant опоздал до первого open; current PeriodID/Child/Factory не совпал; первый UC2 — chunk/offset, а не полный file; уже открыт ORIGINAL; owner-session не активна; ошибка URL/Open/Read; Next/Prev/seek изменили поколение. Фокус — один конкретный блокер, не недели сторонней диагностики.
5. Если фактический ALT sound подтверждён — проверять Next/Prev/seek/pause, без смешивания source и двойного плеера; если нет — реализовать короткий точечный фикс с fail-closed regression и CI, только затем обсуждать очередную приватную APK. **Без промежуточной болтовни.**

## Обязательно сохранить

`docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md` — главная неизменяемая дорожная карта.

`docs/android/A1-255-PRE-ALT-OWNER-TRIAL-CHECKLIST-EXISTING-SOURCE-20261206.md` — согласованный список ограничений до звука.

`docs/android/A1-262-BETA88-ONE-OWNER-2010-NATIVE-FIRSTOPEN-TRIAL-20261206.md` — реализация, gates, ссылки и статус BETA88.

`docs/android/NEXT-CHAT.md` — индекс передачи.

**Важно: следующая реплика после этого документа должна быть ожиданием TXT, не началом кода.**
