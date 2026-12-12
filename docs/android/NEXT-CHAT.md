# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля.

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Android code HEAD:** `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`  
**Documentation HEAD:** актуальный HEAD ветки после этого docs-only обновления  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN

## Прочитать только один документ

`docs/android/A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HANDOFF-20261213.md`

Все нужные факты из последней диагностики, точный существующий источник publisher Track ID, места кода, причина провала A1-391, конкретные правки и критерии APK находятся там.

## Что делать

1. Не повторять A1-392: реализация и APK уже готовы.
2. Дождаться результата установки APK владельцем в режиме `UPDATE_EXISTING`.
3. Проверить только нижний статус и две кнопки на песне с состояниями approved/pending/none.
4. Если проверка не пройдёт, продолжать от Android code HEAD `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256` и фактического результата телефона. Не начинать новый аудит и не просить диагностику без конкретной необходимости.
5. Не менять аудио, MAINLINE-1, Start, Stop, «Вернуть оригинал», аккаунт, backend, signer, package identity и frozen baseline.

## Не читать и не повторять

- A1-391 handoff и manual test помечены устаревшими: runtime-проверка A1-391 провалилась.
- A1-390 / A1-389 / A1-388 / A1-386 — история, не открывать для повторного исследования.
- Не исправлять audio source-setter generation guard ради этой задачи и не ослаблять audio safety checks.
- Не добавлять detector, observer, player, polling, новый источник ID или дополнительные запросы к Яндексу.
- Не публиковать продуктовый релиз.

**Цель следующего чата — получить результат проверки владельца на телефоне по нижнему статусу и двум кнопкам; реализацию и APK повторно не делать.**
