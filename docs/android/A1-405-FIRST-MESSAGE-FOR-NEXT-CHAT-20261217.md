Продолжаем CELIKOM Android A1-405. Это продолжение существующей задачи, не начинай с нуля.

Сначала прочитай:
1. `docs/android/A1-405-NEXT-CHAT-HANDOFF-20261217.md` — актуальное ДЗ.
2. `docs/android/A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md` — история и запрещённые регрессии.
3. `docs/android/A1-405-OWNER-24025562-TWO-CASE-EVIDENCE-20261217.md` — доказательство расхождения metadata для «Хлоп-Хлоп».

**Repo:** https://github.com/manufact-test/nomusic  
**Branch:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
Перед действиями проверь live HEAD, последние commits и protected diff.

## Что уже работает и что сломано

После APK 24025563 владелец сообщает:
- Обычная отсутствующая песня в «Моей волне» — статус NONE, Suggest/Upload доступны: правильно.
- Известная собственная песня CELIKOM, найденная в «Моей волне» / «Наши песни», определяется как доступная; кнопки закрыты: правильно.
- «Хлоп-Хлоп — Птаха, GUF» ошибочно показывает «Версия песни CELIKOM ещё не загружена» и активные Suggest/Upload, хотя в каталоге есть approved-запись. Скриншот приложен в текущем чате; build marker на нём не виден, но это результат после выдачи 24025563.

На 24025562 diagnostic уже доказал точную причину metadata miss:
- Android artist: `Птаха, GUF`;
- известная approved catalogue row: `GUF, Птаха`;
- title «Хлоп-Хлоп», album «Город дорог», duration 163360 ms совпадают;
- audit `K42498648_T1_A0_L1_D1_E0`, HTTP `UNKNOWN/NOT_INDEXED`;
- catalogue service_track_id `42498648`, historical status approved.

## Почему 24025563 дал ложный NONE

Текущий status-only flow: exact Publisher ID → строгий metadata lookup (raw/NFC/NFD) → при NOT_INDEXED fallback на numeric MediaSession song ID → exact status GET. Это включило кнопки для отсутствующей песни из My Wave, но на «Хлоп-Хлоп» strict lookup пропустил approved row из-за artist order, после чего fallback дал NONE. Не считать syntactically valid MediaSession ID доказательством того, что существующая catalogue row отсутствует.

Текущие тесты не покрывают этот exact сценарий: есть проверка NOT_INDEXED с неканоническим `media-session-...` ID, но нет теста, где реальная approved row пропускается из-за порядка двух артистов, а numeric fallback открывает CTA.

## Что нужно сделать

Только status-only исправление в `NativeWindowSongPresence` и тестах:

1. Сохранить текущие точные metadata-запросы и NFC/NFD/whitespace варианты.
2. После их NOT_INDEXED добавить один дополнительный запрос с обратным порядком ровно двух artist-компонентов, разделённых одной запятой: `Птаха, GUF` → `GUF, Птаха`.
3. Не менять title, album, duration; не менять регистр и сами имена. Не переставлять 3+ исполнителей.
4. Использовать тот же серверный `tracks/version-status-by-metadata`. Сервер должен вернуть ровно одну строку; использовать только возвращённый service_track_id. Конфликт ID/status или ambiguous → UNKNOWN.
5. Если reverse-order запрос также NOT_INDEXED, сохранить текущий fallback, чтобы не сломать My Wave. Ошибки/ambiguous/stale не превращать в NONE.
6. Все запросы выполнять последовательно, не делать parallel fan-out.

Это не возврат старого широкого эксперимента: старый код включал дополнительные перестановки/регистр и искусственный fixture. Теперь есть реальный owner diagnostic, который доказывает именно один порядоковой mismatch. Никакого fuzzy/title-only/lowercase/album removal/duration relaxation. Production server/DB не менять.

## Тесты

- «Хлоп-Хлоп»: raw/NFC/NFD miss → reversed artist query → unique `42498648 / approved`; итог APPROVED, кнопки закрыты, current-ID fallback не вызывается.
- «Как в 2010»: прежний APPROVED не меняется.
- Отсутствующая песня My Wave: metadata miss включая reverse → existing fallback exact NONE → кнопки открыты.
- Ambiguous/conflicting IDs, HTTP 429/5xx, login, stale A→B→A, ownerEpoch: fail closed.
- Ограничить reverse только двумя непустыми artist parts и одной запятой.
- HTTP → Java Presence → CTA → embedded JS, сохранённые A1-392/393/396/397/privacy tests, Android source compile.
- Protected diff: только status resolver/tests/workflow/docs; ни одного изменения audio/FileInfo/Cipher/source setter/renderer/reselect/playback.

Не использовать синтетический fixture как доказательство, что production row существует. Проверить известную read-only catalogue row/ответ exact endpoint без production writes.

## Сборка и проверка владельцем

Не собирать APK до зелёных тестов и source compile. Затем одна UPDATE_EXISTING APK поверх 24025563, без промежуточных diagnostic builds.

Один owner pass:
1. «Как в 2010» — APPROVED, кнопки закрыты.
2. Обычная отсутствующая песня в My Wave — NONE, кнопки открыты.
3. «Хлоп-Хлоп» — APPROVED, кнопки закрыты.
4. Известная собственная песня в My Wave / My Songs — APPROVED, кнопки закрыты.

## Запреты

Не трогать аудиоподмену, FileInfo, Cipher, source setter, renderer, MediaSession producer, grant cache, reselect/playback; A1-404 UI/buttons; Account/Passport P0; Windows/Chrome; original Yandex; production server/DB; payments/release. Не делать whole-branch rollback, не создавать ветки/PR, не чистить данные и не переустанавливать приложение. Raw owner TXT не коммитить.

Аудиоподмена последний раз явно подтверждена владельцем на 24025560. APK 24025563 не проходила отдельное owner audio acceptance. Аудиокод заморожен.

Начни с проверки текущего кода и тестов, затем сделай минимальный status-only diff. Не проси владельца повторять уже проведённые проверки и не выдавай промежуточную APK.
