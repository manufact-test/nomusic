# CELIKOM A1 — #207: #120 first-open DataSpec + signed-file integrity

Дата: 04.12.2026. Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Продолжение [#206](A1-206-NATIVE120-SOURCE-FIRST-ADAPTER-IMPLEMENTATION-20261204.md). **Действующий план: #204. Не APK, не утверждение о live native аудиоподмене.**

## Исправленная ошибка: первая DataSpec mapping выполнялась дважды

Ранее `Native120SourceFirstAdapter` вызывал `LocalRangeMap.map(originalDataSpec)` при решении FIRST open, проверял этот диапазон, а потом `NativeProxyDataSourceFactory.DataSourceHandler.openLocal()` **снова** вызывал foreign `LocalRangeMap.map` для того же `DataSpec`. Два разных, но формально допустимых mapped range могли пройти проверки и дать **чужой фрагмент локального файла** — не тот, который допущен по границе first-open.

Теперь:
- На FIRST open закрепляются **тот же объект original DataSpec** и **точно один уже проверенный Range**. Внутреннему DataSource возвращается сохранённый Range без второго вызова небезопасного mapper.
- Subsequent **seek** получает новый bounded mapped Range. Некорректный диапазон отклоняется. После успешного alternate commit нельзя переключиться на байты publisher original.
- Проверка актуальности выбранного Track/Album/edition/queue/child и signed grant по-прежнему обязательна, old selected source не получает чужой grant.
- Исправление в [Native120SourceFirstAdapter.java](../../android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/Native120SourceFirstAdapter.java), код `fce0d35` и unit tests `3b0f683`→`4532ebf`.

## Локальный файл

- `validAsset` читает перед и после SHA-проверки `BasicFileAttributes` с `NOFOLLOW_LINKS`. Symbolic link и непостоянный fileKey/size/mtime отклоняются, без открытия alternate stream.
- Не ослаблены signed-file SHA-256, Track/Album/edition/generation, MIME/expiry и source-first fallback.
- Код `a42572f`, регрессия со ссылкой на идентичный файл — `ab3906c`.

## Проверки

- `#120 exact ABI JVM`: [#47351644314](https://github.com/manufact-test/nomusic/actions/runs/47351644314) **SUCCESS / 44 checks**, включая first-open pinned range и valid seek; Android compile также SUCCESS.
- `#120 current check`: [#47351901277](https://github.com/manufact-test/nomusic/actions/runs/47351901277): isolated JVM job **SUCCESS / 46 checks**, включая symlink rejection. Android compile job — статус уточнить по завершении (не объявлять PASS без CI).
- Прежние [#170 Proxy JVM #47348814034](https://github.com/manufact-test/nomusic/actions/runs/47348814034) и [source-first JVM #47348813969](https://github.com/manufact-test/nomusic/actions/runs/47348813969) **SUCCESS** до нового #120 hardening.
- Новая механика всё ещё **не подключена** к `NativeHookEntry`, original Yandex ни разу не изменён и не пересобирался.

## Самый важный нерешённый блокер

**HOST-0 BLOCKED**: отсутствует разрешённый independently signed native #120 Yandex host с собственным полноценным UI и допущенной source-first интеграцией без обхода issuer signature/Passport/DRM/Play Protect. Historический BETA75 запуск с LSPatch level2 не является production admissible. Без live `selected Track/Album/edition → current source/Factory → actual CC2 open/read → Yandex decoder` 19 gates NO-GO, one owner APK НЕ выпускается. Переупаковка издательского оригинала другим ключом без обхода проверок уже давала `JAVA_CRASH`. Не повторять те же A/B без новой независимой допустимой гипотезы.

Все архивы и текущая установка Honor50 сохранены; `main`, backend, Windows, OTA, stable, official APKs и private releases не тронуты.
