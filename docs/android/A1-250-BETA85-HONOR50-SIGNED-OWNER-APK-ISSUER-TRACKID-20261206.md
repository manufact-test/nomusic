# CELIKOM Android A1 №250 — BETA85 для HONOR 50: exact issuer TrackId → original Source (READ-ONLY), 06.12.2026

**Статус:** приватная owner APK BETA85 реально собрана, обе CI jobs прошли. На самом HONOR 50 BETA85 **ещё не проверена**. Альтернативный звук **не включён и не подтверждён**. №204 остаётся единственным главным планом, №229 — актуальные технические приоритеты, №248 — закрытый узкий анализ конкурента, №249 — детали исправления.

## Проверенная точка

- Репозиторий: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- **Точный source SHA APK:** `e72222f7f1b656ea830b5391823b52df0164f58b`. Это отдельная точка от HEAD с последующей документацией и проверкой JVM workflow.
- CI: [#47635722214](https://github.com/manufact-test/nomusic/actions/runs/47635722214), **SUCCESS**. `jvm-issuer-proxy-contract` SUCCESS; `actual-2025-own-lspatch2-disposable-native-arm13` SUCCESS; Android 13 native/publisher-first 75s gate SUCCESS.
- Отдельная JVM-проверка read-only renderer при последующем HEAD: [#47635789949](https://github.com/manufact-test/nomusic/actions/runs/47635789949) SUCCESS.
- Непубликованный GitHub draft release: ID `471078404`, [owner draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-cf3e4d00b7e6f3d1a29b), `draft=true`, НЕ публиковать.
- **Прямая owner APK:** [CELIKOM-A1-BETA85-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-cf3e4d00b7e6f3d1a29b/CELIKOM-A1-BETA85-HOST0-Y2025-HONOR50-20261206.apk).
- Размер APK: `71778284` байт; SHA256: `d5c931be3f963e678d72d46e5bebe5b730ed72c43f5fa129c9a28e22f3cce5e6`.
- В draft также доступны `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.
- Сохранены #120/HOST0, оригинальная постоянная подпись владельца, update-in-place. Не искать новую подпись; не менять Windows/backend/OTA/main/stable.
- **Продуктовый статус:** `SOURCE_FIRST_BATCH_READ_ONLY=true`; ALT DataSource всё ещё не подключён, акустического доказательства нет. Native CI не равен owner audio acceptance.

## Реальное исправление относительно BETA84

1. `StageBAudioEvidence.onPublisherAnnotatedTrackId` сохраняет реальные issuer-numeric IDs, даже если они отсутствуют в четырёх тестовых ID CELIKOM. Только in-memory bounded наблюдение (max 16, 30 секунд), не grant.
2. Только точный issuer ticket + оригинальный tCa creator key + Track + реальный Java Album + Flow + Player Source создают read-only source-bound issuer provenance; отсутствующий, другой или устаревший ticket не принимается.
3. `NativeSourceBatchTrace.identified` сравнивает точные publisher ID в одном setter epoch: два разных не-allowlisted ID больше не проходят как одинаковый `target=false`. Разные ID инвалидируют эпизод. Значения ID не экспортируются в TXT.
4. Ограничения на owner trial prefetch/допуск на ALT не ослаблены; `SOURCE_FIRST_BATCH_READ_ONLY` не выключался, decoder/подпись не менялись.
5. Native и Java-проверки проходят с реальным исходным #120 ABI; этот результат **не утверждает**, что publisher AlbumId и editionId известны.

## Инструкция владельцу (следующий шаг — ТОЛЬКО эта проверка)

1. Установить BETA85 поверх BETA84 на HONOR 50 без uninstall/очистки данных.
2. Запустить `Как в 2010-м`, слушать 20–30 секунд.
3. Пока трек воспроизводится, экспортировать **полный** TXT диагностики и отправить в этот/следующий чат.
4. Только после получения файла исследовать уже предусмотренные существующей диагностикой пункты: `DIAGNOSTIC_BETA_BUILD` BETA85, `ISSUER_VALUE_OTHER_NUMERIC`, `ISSUER_ASYNC_ID_OBSERVED`, `ISSUER_ASYNC_CREATOR_BOUND`, `ORIGINAL_CREATOR_KEY_CONFIRMED`, `ID_PROVENANCE`, current `SLOT_B`/PeriodID и source-first связь. Отделить новый текущий процесс от истории предыдущих процессов. **Не начинать** новый competitor/DEX sweep или другой план.
5. Если exact publisher ID всё ещё не совпал с текущим source, зафиксировать первый конкретный разрыв и чинить его только в рамках №204. Если совпал, перейти по №204 к независимым publisher AlbumId/editionId, grant и существующей deferred Factory → DataSource → native decoder цепочке. Ни в одном случае не выдавать зелёную CI за аудиоподмену.

## Жёсткие ограничения

- План №204 не менять, конкурента повторно не исследовать, №248 не разворачивать в новый проект.
- Не использовать альтернативный MediaPlayer/AudioTrack/PCM/UI-симуляцию, не «включать для демонстрации» ALT с неизвестным альбомом/edition.
- Не объявлять следующий релиз рабочей подменой до фактического owner test аудиобайтов и слышимого звука в оригинальном Exo.
- Не выполнять новую сборку или повторную диагностику без нового конкретного смысла. Сначала получить owner TXT BETA85.

**Это handoff-чекпоинт, а не новый план.**
