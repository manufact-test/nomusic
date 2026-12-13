# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля.

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Android code HEAD:** `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`  
**Documentation HEAD:** актуальный HEAD ветки после этого docs-only обновления  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN

## Прочитать только один документ

`docs/android/A1-393-PRESENCE-STATE-UI-STABILITY-HANDOFF-20261213.md`

В нём уже разобрана диагностика `CELIKOM-A1-Diagnostics-1797151082456.txt`, зафиксированы наблюдения владельца, точные места кода и пошаговое ТЗ. A1-392 — готовая базовая реализация; её повторять не нужно.

## Что сделать

1. Продолжить прямо от Android code HEAD `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`.
2. Исправить привязку существующего FileInfo publisher Track ID к актуальной MediaSession revision после переключения песен. Не искать новый источник ID и не ослаблять revision/owner guards.
3. Исправить initial hydration NativeCelikomWebPanel: известные song/account/version данные должны применяться до визуального показа окна; убрать начальные заглушки и скачки. Не сбрасывать подтверждённый статус в `checking` без необходимости.
4. В `NATIVE_JS.renderCurrentSong()` оставить две основные кнопки «Загрузить версию» и «Предложить песню» видимыми при всех состояниях; использовать `disabled`, а не `hidden`, когда действие недоступно. Внутренние submit-формы при duplicate/unknown остаются защищёнными.
5. Полностью убрать action «Проверить версию» из `NativeCelikomNotification`; не заменять его другой кнопкой проверки.
6. Добавить/обновить точечные тесты на status → visibility/disabled, отсутствие notification action, начальную гидратацию и возврат к песне после переключения.
7. Запустить обязательный workflow, исправить все провалы и собрать одну приватную owner-test APK `CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk`.
8. Передать APK, SHA-256, commit SHA и короткую инструкцию. Установка только поверх существующей версии (`UPDATE_EXISTING`), без удаления приложения и очистки данных.

## Не делать

- Не повторять диагностику A1-392 и не просить владельца присылать её повторно.
- Не ограничиваться исследованием или новым отчётом: требуется исправление кода и APK.
- Не менять звук, MAINLINE-1, Start, Stop, «Вернуть оригинал», оригинальный player, backend, сервер, аккаунт, signer, package identity и frozen baseline.
- Не трогать `NativeEarlySourceLifecycleBridge`, source-setter/Child generation guards и аудио safety checks.
- Не добавлять detector, observer, player, polling, новый источник ID или дополнительные запросы к Яндексу.
- Не публиковать продуктовый релиз.

**Цель следующего чата — законченная реализация A1-393 и одна APK для проверки владельцем, без нового круга диагностики.**
