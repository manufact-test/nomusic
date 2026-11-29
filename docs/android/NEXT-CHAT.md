# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Актуально: 2026-11-29.

## Состояние

Последняя проверенная владельцем версия — **BETA42 NAV62, NO_GO**. Слышимой подмены нет. BETA43 не создана.

- BETA40 NAV60: first-open arm/commit есть, связь с текущим renderer period не подтверждена.
- BETA41 NAV61 (`314e2db5f70be5e38ca1c76ed3c3693afe600805`): точная привязка descriptor к Player Source и проверка first-open. Подмены нет.
- BETA42 NAV62 (`1d0119381d04055c5e09d4b3d51db1d034057d32`): устранён сброс связи при повторном descriptor/factory callback; старый продукт не принимается при смене descriptor даже с тем же factory. Регрессии прошли, подмены нет. Полный рефакторинг параллельных источников не выполнен.

## Последняя диагностика

Файл: `CELIKOM-A1-Diagnostics-1795944964430.txt`.
Маркер: `A1_TRACKID_BETA42_NAV62_DESCRIPTOR_GENERATION_REPLAY_GUARD_20261129`.

- `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=MANY`.
- `FIRST_OPEN_DEFERRED_ARM_ACCEPTED=ONE`, `FIRST_OPEN_COMMITTED_LINK_SAVED=ONE`, `FIRST_OPEN_FACTORY_LINK_MISMATCH=NONE`.
- `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH=NONE`, `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING=FEW`, `LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED=NONE`.
- `LIVE_QUEUE_SLOT_B_TYPE1_NOT2_PERIOD_ID_SAME=MANY`, `ENGINE_HOLDER_TYPE1_STATE2=NONE`.
- `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD=NONE`, `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD=FEW`.
- `CODEC_CONFIG_MPEG=NONE`, `CODEC_CONFIG_AAC=FEW`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`.

BETA41 и BETA42 подтверждают чтение, но не прохождение альтернативного аудио через активный декодер. Причина не доказана: агрегированные счётчики не различают предварительную загрузку, иной период или устаревшую связь; FEW/MANY нельзя сравнивать как частоты.

## Следующая задача — смена подхода

1. Самостоятельный стенд Media3 создан; результат ниже.
2. При следующем исследовании сохранять доказательство фактического PCM и контроль независимых состояний. Не переносить результаты стенда на другие плееры автоматически.
3. Новая версия A1 возможна только при новых проверяемых основаниях; старые эксперименты не повторять.
4. Не выпускать очередную owner APK только ради новых счётчиков или неподтверждённой гипотезы. Сначала получить проверяемый результат на стенде.

От владельца ничего не требуется на этапе стенда. Не повторять NAV55–NAV62, codec override и MP3/AAC эксперименты без новых данных. Не менять существующие проверки авторизации, идентичности и подписи. Windows, main, stable/OTA не трогать.

## Стенд Media3 — текущая работа

- Создан изолированный проект `android/media3-signal-lab/`, package `pro.celikom.media3lab`, Media3 1.5.1. Код: `3b92ac5193bd9d4f11b0d2f5ad61665ea28a8228`.
- Синтетические AAC 440/1000 Гц; PCM pass-through AudioProcessor после декодера, классификация окон 100 мс, отрицательные тесты тишины/смеси.
- Локальная проверка **FFmpeg → PCM → Java classifier: 240/240 окон каждого сигнала, 0 ошибок**, отрицательные контроли PASS. Это не результат Media3.
- Android регрессии: барьер одновременного открытия, перекрытие периодов в плейлисте, повторы timeline callbacks, 3 раунда по 4 переключения с независимым вторым плеером, отмена заблокированного источника и новый источник в том же плеере.
- CI #46249113426: отсутствовал ffmpeg, исправлено. [CI #46249205681](https://github.com/manufact-test/nomusic/actions/runs/46249205681): сборка/JVM PASS; Android 2/2 FAIL после инициализации `c2.android.aac.decoder`. Logcat из artifact #15305367015 подтвердил `IllegalArgumentException` в `PcmTap.queueInput` при копировании общего пустого буфера в себя. Это дефект стенда, не доказательство проблемы стороннего приложения.
- Исправлено в `6d5726483302018dee7ecc56edb0318eb1a52bf6`: пропуск пустого PCM, регрессия побайтового pass-through и пустых буферов. [CI #46249665146 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46249665146), JVM 2/2 и Android 3/3 PASS. [Артефакт с PCM-логом и тестами](https://github.com/manufact-test/nomusic/actions/runs/46249665146/artifacts/15305427635).
- **OWN_MEDIA3_PCM_PASS**: реальный `c2.android.aac.decoder`, 3/3 раунда, 12 переключений A/B, 3 подтверждённых перекрытия периодов, 31 PCM_PASS × 8 окон = 248 корректно классифицированных окон (0 wrong, 0 initialUnknown). Независимый B2 сохранял 1000 Гц и epoch=1. Создание/освобождение 23/23, 21 callback + 21 replay. CANCELLATION_PASS: отменён A, тот же плеер декодировал B. Результат ограничен собственным стендом Android 13 x86_64, PCM до AudioTrack.
- Расширен стенд: [CI #46251194755 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46251194755), 4/4 Android, 2/2 JVM, 368/368 PCM, 3/3 same-ID, отмена и повторная доставка события в тестовый guard PASS. Но stale B прочитал лишь 8 байт заголовка; это не доказывает чтение AAC. [Артефакт](https://github.com/manufact-test/nomusic/actions/runs/46251194755/artifacts/15306007438). Первый прогон #46250507226 упал из-за измерения epoch до инициализации PCM; исправлено в cc42d3835a9b18dd9470f97d7b8cba8293a0dd0c.
- **OWN_MEDIA3_AAC_READ_AHEAD_PASS**: [CI #46251741669 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46251741669), commit `4ac4db28e295001d47be723b922bf9b15a492ba1`, Android 4/4, JVM 2/2. [Артефакт](https://github.com/manufact-test/nomusic/actions/runs/46251741669/artifacts/15306487721). Во всех 3 раундах B прочитал 6964 байта, включая весь AAC-пакет 269 байт (позиция 6695, ffprobe), но PCM активного A остался 440 Гц; после отмены и активации нового B с тем же mediaId/URI получен PCM 1000 Гц. 368/368 окон, 0 wrong/unknown, повтор старого события отклонён тестовым guard 6/6. Это доказательство различия между чтением AAC и активным декодированием только в собственном стенде; не доказательство конкретной причины BETA42. Стенд завершён; не расширять его без новой конкретной гипотезы.
- BETA43 не создана. Не переносить выводы стенда на стороннее приложение. Владелец ничего не тестирует.

## Последняя сборка / CI

- BETA42: [JVM PASS](https://github.com/manufact-test/nomusic/actions/runs/46243845396), [owner export SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46247022331).
- Export commit: `7757cfb3c649379e18b2bac93bd5f3538acf871c`. Предыдущий push прошёл ARM13, но пропустил экспорт (не было `[export-beta-audio]`).
- [Private draft BETA42](https://github.com/manufact-test/nomusic/releases/tag/untagged-569dcc3a3852331a0cee), SHA-256 APK `91498b1e91b28fde88688611a1aa38581baa9265ccbafba4a55b3a463a840ce7`.
- Native gate: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` — стабильность запуска, не проверка звука. `acoustic_replacement_proven=false`.
- BETA42 повторно владельцу не выдавать.
