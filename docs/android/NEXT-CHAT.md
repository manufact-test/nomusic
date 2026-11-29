# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Актуально: 2026-11-29.

## Состояние

Последняя проверенная владельцем версия — **BETA42 NAV62, NO_GO**. Слышимой подмены нет. BETA43 NAV63 готовится как явно запрошенная владельцем диагностическая сборка; не рабочий релиз.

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

## Подтверждённый стенд Media3 (завершён)

- `android/media3-signal-lab/`, Media3 1.5.1, Android 13 x86_64, собственные AAC 440/1000 Гц, PCM до AudioTrack; не доказательство работы стороннего приложения.
- [CI #46251741669 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46251741669), commit `4ac4db28e295001d47be723b922bf9b15a492ba1`: JVM 2/2, Android 4/4, 368/368 окон PCM, 0 wrong/unknown, 12 переключений. Три раунда: B прочитал полный AAC-пакет (269 байт, позиция 6695, всего 6964 байта), активный A остался 440 Гц; после отмены и активации нового B с тем же mediaId/URI получен PCM 1000 Гц. Повтор старого события отклонён тестовым guard 6/6. [Артефакт](https://github.com/manufact-test/nomusic/actions/runs/46251741669/artifacts/15306487721).
- Предыдущий green CI #46251194755 читал лишь 8 байт заголовка; не использовать как AAC-доказательство. Стенд не расширять без новой конкретной гипотезы.

## Исправление реального транспорта A1

- `NativeExoAlternateByteRoute`: глобальный флаг opening удерживал следующую независимо допущенную генерацию, пока старый open не завершался. Воспроизведено на неизменённом коде: [RED #46252794737](https://github.com/manufact-test/nomusic/actions/runs/46252794737), `PENDING_OLD_OPEN_MUST_NOT_BLOCK_NEW_EXACT_GRANT`, тестовый commit `2d941c2b68cca394b670c9eb11bf147e27c4d1ef`.
- Исправлено в `113136a34d4f1b5c5767046eeb23c037561e3203`: токен операции open/cursor; отменённая операция не меняет новую, поздний read после закрытия/отмены бросает IOException; текущий и штатно дренируемый cursor сохраняют независимость. Проверки grant, identity, signature не менялись.
- [JVM #46252901627 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46252901627), `NATIVE_EXO_PENDING_OPEN_AND_CANCELLED_READ_PASS`, остальные регрессии PASS.
- `fb9214d183b6aecb3f0192186db444c5a1cfe34d`: **A1_TRANSPORT_RACE_PASS**, [CI #46253170828 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46253170828), JVM 2/2, Android 5/5. Реальный production-класс транспорта в androidTest собственного приложения, локальные AAC и фиктивные структурные гранты (без сети). 3/3 гонки, 48/48 PCM-окон 1000 Гц вместо оригинальных 440 Гц до и после позднего завершения A, `oldFallback=0 newFallback=0`; реальный `c2.android.aac.decoder`. [Артефакт](https://github.com/manufact-test/nomusic/actions/runs/46253170828/artifacts/15306139801). [ARM13 differential #46252901729 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46252901729), [native gate #46252901667 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46252901667), verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`, `audio_or_account_tested=false`, без экспорта.
- Дефект транспорта подтверждён, но **не доказано**, что он является причиной BETA42: её диагностика показывает успешный arm/open/read, а не зависший open.

## Исправление HTTP-транспорта

- `HttpsCursor` принимал неполный open-ended 206, но возвращал размер всего остатка; преждевременный EOF не отличался от полного окончания. [RED #46254158458](https://github.com/manufact-test/nomusic/actions/runs/46254158458), `HTTPS_SHORT_SUFFIX_MUST_NOT_BE_PUBLISHED_AS_FULL_LENGTH`.
- `874ee133f1bcf2efb284f952c4ca7eb47f78a6b9`: точное покрытие до EOF, ограничение чтения заявленным размером, ранний EOF -> IOException. Проверки подписи, grant, identity не менялись. [JVM #46254232575 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46254232575), `NATIVE_EXO_HTTPS_EXACT_SUFFIX_AND_EOF_PASS`, реальный класс с синтетическим HTTPS-ответом, без сети. Связь с BETA42 не доказана.
- [PCM #46254232573 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46254232573), Android 5/5, JVM 2/2, 48/48 PCM transport, 3/3 гонки; [артефакт](https://github.com/manufact-test/nomusic/actions/runs/46254232573/artifacts/15307172342). [ARM differential #46254232683 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46254232683), [ARM native #46254232572 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46254232572) — только запуск, не звук. Не выпускать BETA43 на основании HTTP-исправления.
- В существующий own-app same-ID тест добавлена конкретная проверка `AnalyticsListener.EventTime.mediaPeriodId == currentMediaPeriodId` (значения полного ID), UID текущего Timeline и windowSequenceNumber созданного source period, плюс независимое PCM. Media3 DefaultAnalyticsCollector маркирует эти события reading period, не конкретный PCM buffer. [CI #46254758188 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46254758188), commit `2ff0030a10064fbe0d3be2e3cce2bdc7e66da52b`: 5/5 Android, 9/9 соответствий reading/playing period (18 событий), 3/3 same-ID, [артефакт](https://github.com/manufact-test/nomusic/actions/runs/46254758188/artifacts/15307971828). Только собственный Media3; конкретный источник PCM в стороннем приложении не доказан.

## Недостающая связь admission period → live period (read-only)

- `cd65fe4b00402758af64942286bda4057f148ab9`, тестовый follow-up `a0ac514381979598e785c7a254466d93bb6b5005`: при успешном arm сохраняются слабые ссылки на admission-period, Player Source и DataSource; при уже доказанном текущем holder/PeriodID и renderer read сравниваются exact period/source независимо от StageB lookup. Учитываются только источники с положительным readStatus. Бины `ARM_ADMISSION_PERIOD_*` не экспортируют идентификаторы/байты, не меняют admission/маршрутизацию и не являются доказательством PCM. Косвенный adapter без точной повторной проверки пропускается.
- [JVM #46258185180 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46258185180): exact match, другой период того же источника, другой источник, отсутствие reads, supersession, отмена, EOS/format-only и независимость от unresolved StageB. [ARM #46258185218 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46258185218), без экспорта; прежние #46258111664 и #46258111698 также SUCCESS.
- Это инструмент локализации основной проблемы, **не исправление звучания BETA42**. CI не выполняет авторизованное реальное воспроизведение. Без новой независимой runtime-информации причина расхождения неизвестна; дальнейшие гипотетические изменения admission запрещены. Владелец явно запросил одну расширенную диагностику на своём устройстве. Допущена диагностическая BETA43 без изменения проверок доступа.

## Следующая задача

- Own Media3 завершён, транспортные исправления проверены. ARM #46258185218 PASS. BETA43 NAV63 объединяет проверенные исправления и ограниченный ordered trace. Owner export только после CI; требуется новый TXT с маркером A1_TRACKID_BETA43_NAV63_TRANSPORT_PERIOD_ORDERED_DIAGNOSTIC_20261129.
- Главный нерешённый вопрос A1: фактический активный Player Source/MediaPeriod не связан с committed DataSource. Координатор admission хранит последнее поколение setter; параллельность не доказывает конкретную причину BETA42. Не переносить результаты синтетических тестов на сторонний плеер.
- Не повторять NAV55–NAV62, codec override, MP3/AAC эксперименты без новых данных. Не менять существующие проверки авторизации, идентичности и подписи. Windows, main, stable/OTA не трогать. После готовности BETA43 владелец проверяет на своём устройстве и присылает свежий TXT.

## Последняя сборка / CI

- BETA42: [JVM PASS](https://github.com/manufact-test/nomusic/actions/runs/46243845396), [owner export SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46247022331).
- Export commit: `7757cfb3c649379e18b2bac93bd5f3538acf871c`. Предыдущий push прошёл ARM13, но пропустил экспорт (не было `[export-beta-audio]`).
- [Private draft BETA42](https://github.com/manufact-test/nomusic/releases/tag/untagged-569dcc3a3852331a0cee), SHA-256 APK `91498b1e91b28fde88688611a1aa38581baa9265ccbafba4a55b3a463a840ce7`.
- Native gate: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` — стабильность запуска, не проверка звука. `acoustic_replacement_proven=false`.
- BETA42 повторно владельцу не выдавать.
