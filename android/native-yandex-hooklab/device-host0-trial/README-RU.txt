# CELIKOM A1 BETA79 HOST-0 — проверка source-first #120, HONOR 50

Это обновление BETA78 на той же базе #120, с прежним host и постоянной подписью. Приложение, авторизация и обычная музыка должны остаться рабочими. Ничего удалять или очищать не требуется.

**Подмена «Как в 2010-м» пока не доказана и принудительно не включена.** Диагностика BETA78 показала три конкретных разрыва: проверка оригинального Child сравнивала derived `Of6` с parent `Of6`; модульный ClassLoader не видел publisher `CC2`; связь Track→Album и PeriodID не подтверждалась в нужной точке цепочки.

BETA79 добавляет диагностические мосты: host-linked ClassLoader с original host в качестве parent; раздельную проверку derived Child `Of6`; read-only чтение единственного final Track→Album field; фиксацию PeriodID при рождении оригинального `o96`. Это проверки идентичности, а не заявление о готовой подмене.

Критически важно отдельно подтвердить точную цепочку `Child → Factory → PeriodID → DataSource → first open`. Если pre-prepare DataSource не доказан, не обходить проверку и не включать альтернативу. `SOURCE_FIRST_BATCH_READ_ONLY` остаётся включённым.

1. Установить BETA79 поверх BETA78, не удаляя приложение и данные. BETA76/BETA77 также обновлять только поверх с тем же постоянным ключом.
2. Запустить обычную музыку, затем проверить разрешённую версию «Как в 2010-м». Не считать подмену рабочей только по статусу.
3. Экспортировать свежий TXT. Проверить маркеры `NAV_V79_Y2025_HOST_LINKED_TRACK_ALBUM_PERIODID_SOURCE_FIRST` и `A1_BETA79_HOST_LINKED_TRACK_ALBUM_PERIODID_SOURCE_FIRST_20261205`.
4. Особенно важны `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP`, `AUDIO_CHROMA120_MODE0_ORIGINAL_DERIVED_OF6`, `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH`, `AUDIO_NATIVE_TRACK_ALBUM_FIELD_WITNESS`, `AUDIO_CHROMA120_MODE0_PERIOD_CONSTRUCTOR_BIRTH`, `AUDIO_CHROMA120_MODE0_FACTORY_PERIOD_ID`, `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON` и `AUDIO_TRACKID_BETA`.

Это приватная диагностическая APK, не stable. Native ARM13 CI подтверждает запуск и оригинальную цепочку, **не** акустическую подмену.
