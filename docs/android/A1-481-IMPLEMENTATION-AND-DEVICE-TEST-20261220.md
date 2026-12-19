# CELIKOM Android A1-481 — реализация, доказательные границы и испытания

**Исполнительная ветка:** `work/android-a1-481-ui-forensic-stop-start-20261220`, создана точно от A1-480 HEAD `43204f7e548223ce0686a9b7b5d05f72c9814e5e`. Исходник установленной APK v24025606: `be6cc6dce0892acc8a96a43faab969100c956c49`. Protected GOLDEN v24025593: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

## Выполненные изменения

1. **UI длинного имени MP3/M4A:** CSS только `[data-file-name]` разрешает `overflow-wrap:anywhere`, отключает обрезку по высоте. Остальной русский интерфейс не получает навязанных дефисов.
2. **Подтверждение прав:** точный текст `Подтверждаю права на этот аудиофайл.`, компактный gap; файл выбирается и валидируется до обязательной галочки, а POST остаётся gated.
3. **Pending / approved:** первичные кнопки Upload/Suggest остаются доступны подписанному пользователю с текущим треком. Формы и final submit остаются заблокированными при повторной загрузке/предложении; серверная проверка не ослаблялась. Зелёная карточка состояния остаётся в панели.
4. **Диагностика администратора:** удалён истекающий на 60-й секунде UI-only TTL; результат `auth/me` кэшируется только для **той же sealed authenticated session**, и на каждом открытии сверяется с сервером заново. Добавлен serial+epoch+session-scope guard всех ответов для подавления старых callbacks; первоначальное раскрытие UI от сети не зависит. При logout/session switch — скрытие немедленно; при отказе в экспорте display cache обнуляется. `exportDiagnostics` по-прежнему требует **живой серверной проверки**.
5. **Аудиоиндикатор:** нижний статус более не зависит от `versionLabel`, `pending`, `approved`, `none`. Пока точный current decoder не удостоверен, показывает «Источник звука уточняется» (с отдельным состоянием паузы/загрузки); нет ложного заявления о звучании CELIKOM от одного `modeEnabled`.

## Узкий journal без новых audio writes

`NativeA1481ForensicJournal.java` сохраняет до 18 событий / 5500 символов в PRIVATE `SharedPreferences`: version marker, first launch after update, launch ordinal, прошлый MAIN pid, authorized helper mode/generation, ordinal переключений, first/warm, первые три **UI-selected** отпечатка трека после switch. Отпечаток — 8 байт SHA-256 от salt+ID (salt приватный), без сырых publisher ID, имени/автора, FileInfo URL и байтов аудио. Письмо только вне decoder/audio callback. Краткая секция включена в существующий owner-only TXT export.

**Граница доказательств:** `selected_vs_prefetch=UI_SELECTED_ONLY` подтверждает только выбранную песню в WebPanel; не доказано, что конкретный `Period UID` или `FileInfo`, factory key, `DataSource.open/read` связан с фактически слышимым decoder. Поэтому `issuer_edition=UNPROVEN`, `period_uid=UNPROVEN`, `...=UNJOINED`, `first_datasource_open_after_switch=UNPROVEN`, verdict `UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN` до появления реального источника. Уже имеющиеся отдельные FileInfo/cache/read/decoder witnesses сохранены без аудиоповеденческих вмешательств. **Это наблюдательная диагностика; она не гарантирует обнаружение причины редкого отставания «2010».**

## Критерии проверки / не считать CI акустикой

- CI: old GOLDEN nine byte-for-byte, v24025606 frozen audio policy/owner code, whitelist изменений, actual embedded JavaScript syntax/DOM tests, Android compile, signed pinned XAPK clone, one APK, owner signature, provenance SHA, update-existing gate.
- HONOR 50: при первом `UPDATE_EXISTING` запуске **до перелистывания десятка треков** проверить «2010» и 2–3 контрольных; сохранить TXT в START, затем Stop → первая «2010» и контрольные → сохранить TXT, затем Start → первые песни → сохранить TXT. Далее 2–3 обычных переключения и сравнить cold/warm.
- В UI: длинный Unicode filename с нижними подчёркиваниями; галочка после проверки длительности; pending/approved открывают обе панели, но не дают повторно отправить; диагностика видна только подтверждённому администратору при повторном открытии и после 60 секунд; смена аккаунта скрывает кнопку; нижний индикатор не содержит модерации.
- Тестировать также паузу с тем же треком после restart, ошибочную/верную длительность MP3/M4A (±1,5 сек), 30 MiB, upload progress, ожидание сервера, логин и реальный оригинальный Yandex UI.

**Статус проверки на устройстве до передачи APK:** NOT TESTED. Редкий Stop/«2010» остаётся open, даже если подписанный APK/CI успешен.

## Rollback без удаления данных

Вернуть точные файлы A1-481 к `43204f7e548223ce0686a9b7b5d05f72c9814e5e` (включает код v24025606 и актуальные docs), проверить diff относительно exact installed audio source `be6cc6dce0892acc8a96a43faab969100c956c49`; при необходимости GOLDEN — `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Создать новую приватную owner-signed APK с `versionCode>24025607` и прежним package/cert, использовать **UPDATE_EXISTING**. Старую APK v24025606 нельзя устанавливать поверх новой с меньшим code. Ни uninstall, ни Clear data, ни очистка vendor cache не допускаются.
