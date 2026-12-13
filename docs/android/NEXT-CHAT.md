# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не повторять общую диагностику.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Live branch HEAD:** перед работой получить из GitHub; не использовать сохранённый SHA как текущий.  
**Последний Android runtime code HEAD:** 705e0b1117fa263a344f721b7d67ae3d39d4977c  
**Frozen audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

## Прочитать только один документ

**docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md**

[Открыть полное ТЗ A1-397](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-metrica-init-state-observer-arm13-20261112/docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md)

В нём зафиксированы:
- фактический результат A1-396 на HONOR 50: промокод PASS, системные prompts не повторились, song identity/status FAIL;
- точный опасный путь, где FileInfo request A после playback-state callback может привязаться к следующей песне B;
- почему существующий тест не проверяет этот порядок событий;
- конкретные значения sequence для failing regression test;
- обязательные тесты A→B→A, «Моя волна» и серии 10+ песен;
- строгие ограничения по архитектуре и границы работ.

## Первое действие

1. Получить live HEAD ветки и проверить, что runtime code HEAD всё ещё 705e0b1117fa263a344f721b7d67ae3d39d4977c.
2. Следовать только A1-397 handoff. A1-396 handoff читать только для истории, если понадобится.
3. Сначала добавить failing behavioral test для FileInfo request A, захваченного ПОСЛЕ playback-state callback, затем metadata B.
4. Отдельно доказать, что настоящий prefetch B остаётся корректным. Не исправлять один сценарий ценой второго.
5. Только после failing test менять существующую верхнеуровневую CELIKOM-корреляцию.

## Жёсткая граница

Работать только в уже существующей верхнеуровневой CELIKOM-интеграции. Не изменять внутренний патч оригинальной Яндекс Музыки, original player, аудиотракт, MAINLINE-1, Start, Stop, «Вернуть оригинал», сервер/backend, account type, signer, package identity и frozen baseline. Не добавлять detector, observer, player, polling, новый источник ID или запросы к Яндексу.

Промокод на A1-396 стабилен — не переделывать. «Сохранить диагностику» стабильна — не трогать. Новых Android account prompts на A1-396 не было; владелец закрыл эту тему с наблюдением. Не открывать её без повторения.

## Итог обязателен

Нужно исправить корреляцию, пройти поведенческие регрессии и обязательный CI, затем передать одну owner-test APK через существующий .github/workflows/android-a1-388-owner-build-only.yml в одном новом приватном GitHub Draft Release. Только UPDATE_EXISTING. Продуктовый релиз не публиковать. CI GREEN не заменяет ручную проверку на HONOR 50.
