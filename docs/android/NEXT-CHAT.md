# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля.

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Android code HEAD:** `525671a495e1dff305aeaee22db932252139f062`  
**Documentation HEAD:** актуальный HEAD ветки после этого docs-only обновления  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN

## Прочитать только один документ

`docs/android/A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HANDOFF-20261213.md`

Все нужные факты из последней диагностики, точный существующий источник publisher Track ID, места кода, причина провала A1-391, конкретные правки и критерии APK находятся там.

## Что делать

1. Сразу выполнять A1-392. Не начинать новый аудит и не просить новую диагностику.
2. Использовать только существующий FileInfo API proxy hook и точный аргумент `values[known.trackArgumentIndex]`, разрешённый через `PublisherTrackIdProxyContract` / `Query("trackId")`.
3. Передать этот publisher Track ID во внутреннее состояние текущей песни как revision-bound `data-track-id`; не показывать ID пользователю.
4. Подключить этот ID к уже существующему `refreshCustomerSongStatus()`, presence-запросу и grant cache checks. Не использовать MediaSession ID как publisher ID и не блокировать UI-проверку обязательным audio source-setter bridge.
5. Сохранить готовые правила нижнего статуса и двух кнопок. Не менять аудио, MAINLINE-1, Start, Stop, «Вернуть оригинал», аккаунт, backend, signer, package identity и frozen baseline.
6. Добавить узкие регрессионные тесты, выполнить CI и собрать одну приватную owner APK A1-392 с прежней подписью и режимом `UPDATE_EXISTING`.
7. Передать владельцу APK, SHA-256 и короткую инструкцию проверки только нижнего статуса и двух кнопок.

## Не читать и не повторять

- A1-391 handoff и manual test помечены устаревшими: runtime-проверка A1-391 провалилась.
- A1-390 / A1-389 / A1-388 / A1-386 — история, не открывать для повторного исследования.
- Не исправлять audio source-setter generation guard ради этой задачи и не ослаблять audio safety checks.
- Не добавлять detector, observer, player, polling, новый источник ID или дополнительные запросы к Яндексу.
- Не публиковать продуктовый релиз.

**Цель следующего чата — законченная правка и одна новая APK для проверки владельцем, а не ещё один круг диагностики.**
