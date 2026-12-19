# A1-482 — результаты испытаний владельца и сохранённые факты, 20.12.2026

**Статус:** Android Stop/Start — OWNER ACCEPTED, практически рабочий в многократных испытаниях; точная телеметрическая атрибуция текущего decoder = UNPROVEN. UI song-status и branded restart = OPEN / НЕ ПРОШЛИ ПРИЁМКУ. **Никаких следующих изменений аудио.**

## Установленная APK и контрольные точки

- Установленная A1-482: versionCode 24025608, это не 24025607. В первой TXT: stage=MAIN_LAUNCH; first_launch_after_version_update=YES; wall_ms=1797719207906 (~01:26:47 по UTC+3), затем main launch ordinal 2,3,4,5 после переключений.
- Приватный source APK commit: 4b1a06825256d4b7e2e295021b95e5e1d175d768; branch work/android-a1-482-ui-status-forensics-restart-cover-20261220; GitHub workflow 50546575598, artifact 17332958580, package pro.celikom.yandex.nativeclonelab.
- APK SHA256 05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e; owner signer SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf; UPDATE_EXISTING.
- Аудио заморозить на фактически принятом A1-482 24025608: protected A1-481 audio source frozen against 4fbd01d4694b2c59b1806519e6859f49e80d5322, GOLDEN 8bd2a7cc278f32ded8a262bb14a4026bf42847b7. Предшествующая подписанная v24025607 source af47048ddba73ffa292f3a5d76c689519ee1fb1f.
- Для восстановления логики интерфейса использовать кодовую рабочую точку **A1-480 v24025606 panel NativeCelikomWebPanel.java из 43204f7e548223ce0686a9b7b5d05f72c9814e5e** как референс ТОЛЬКО для статусов и CTA. Не откатывать целиком проект к этой версии: это сломает принятый Stop/Start и позже внесённые настройки A1-481 (админ-доступ, формы, права, длинные имена).

## Четыре прикреплённых владельцем TXT (не коммитить сырой контент с чувствительными журналами)

1. CELIKOM-A1-Diagnostics-1797719253463.txt, SHA256 f82d6f5e03a1ca853d958323217228b14406daac4c0231a562bb55f2f3debdee, 423941 байт. Первый main launch v24025608; mode_switch_ordinal 0.
2. CELIKOM-A1-Diagnostics-1797719299007.txt, SHA256 a64b1c6a8536e025c8541ea2b3c12f3522304f69eb1f08a91f5352bfb05f0518, 322523 байта. Первый свежий STOP после апдейта; main launch ordinal 2; 1 mode switch.
3. CELIKOM-A1-Diagnostics-1797719334926.txt, SHA256 faa7614df5da983fb53e9f23b6068db6bf5e60000f090c4fd10a1f5a911052cd, 341862 байта. START после STOP, ordinal 3; 2 mode switches.
4. CELIKOM-A1-Diagnostics-1797719375073.txt, SHA256 3b4da2682bca8b808a8c35f8c7b83d8751aa445f990a560f21201bdca8b6153f, 295585 байт. Ordinal 5, 4 свежих mode switches; START, одобренная песня.

## Stop/Start — проверка и решение

- На HONOR 50 владелец вручную проверил много циклов, быстрые последовательные нажатия, перемотки/очередь: субъективно Stop приводит к оригиналу, Start к CELIKOM без прежнего прогревания 6–10 песен. Функциональную P0 считаем практически принятой, без новых правок.
- Есть переходы MAIN_CONTROL STOP_TAP/START_TAP → OWN_HELPER HELPER_ONCREATE_ACK → MAIN_PID_VERIFIED → MAIN_TERMINATION_REQUESTED → LAUNCHER_START_ACTIVITY_RETURNED → MAIN_LAUNCH. Для свежих 4 mode switch не видно helper abort и отмены, подтверждены version_code 24025608, mode intent и launch_ordinal 1→5.
- Имеются успешные signed grants, original disabled mode и положительные read/source hints; но A1_481_FORENSIC_SUMMARY явно сообщает verdict=UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN. Не выдавать источник PCM/decoder или акустический результат за доказанный только логами. Не трогать источник подмены, ModeCacheKeyScope, FileInfo/Cipher, launcher/mode pipeline, signed audio issuer, очередь/сессию, хранение музыки.

## BUG 1: под песней «Источник звука уточняется» вместо наличия версии

- По скриншоту панели старое выражение остаётся, пользователь сообщает, что не меняется. Но время на скриншоте **00:46**; APK A1-482 перезапущена после апдейта только ~01:26:47 (UTC+3). Следовательно именно снимок не доказывает текущий дефект A1-482; не отвергать сообщение владельца, проверить runtime identity без разрушительного reinstall.
- Во всех 4 диагностических экспортах WINDOW_STATUS_PAYLOAD фактически переходит CHECKING→APPROVED, а A1-482 journal отмечает SELECTED_CATALOGUE_UPDATE; issuer_track_id=VERIFIED_CATALOGUE; catalogue_status=APPROVED. Значит ответ каталога есть; проблема UI-render / загрузки актуального JS или неверной семантики подписи, а не отсутствие server APPROVED.
- В source v24025608 NativeCelikomWebPanel.java встроенный NATIVE_JS уже содержит точные строки «Версия песни CELIKOM доступна» / «Версия песни CELIKOM недоступна» и **не** содержит «Источник звука уточняется». В A1-481 source (4fbd01...) старое выражение ещё было. APK v24025608 внутри assets/lspatch/modules/pro.celikom.a1exitwitness.apk → classes3.dex содержит новый текст и NativeCelikomWebPanel, старой строки в нём нет. Поэтому разница screenshot / runtime / package требует расследования; не менять server или audio API наугад.
- Строгий requirement: под песней status именно наличия версии, не происхождения звука и не статус модерации; approved → «Версия песни CELIKOM доступна», none/pending → «Версия песни CELIKOM недоступна», checking → «Проверяем наличие версии CELIKOM…», unknown/error → нейтральная ошибка без ложных обещаний. Подробность pending/approved и запрет дублирующих POST — только зелёные карточки внутри разрешённых CTA.
- Точно проверить UI session/current selected identity при 10–12 сменах A/B/A/Wave, старые callback/revision/ownerEpoch и verified publisher match. Не делать кнопки безусловно активными; длительность/права/админ/MP3/M4A и file-first workflow сохранить.

## BUG 2: белый helper «Перезапуск CELIKOM…»

- Визуальный скриншот в **01:30** уже после установки A1-482 показывает старый белый экран, при Stop и Start Яндекс закрывается и открывается заново; музыка ставится на паузу (известный побочный эффект принятого restart-механизма, не изменять аудиоповедение).
- Исходник A1-482 CelikomRestartTrampolineActivity.java содержит showRestartCover(), зелёный тёмный fullscreen и enum BRANDED_RESTART_COVER_SHOWN. В доставленной APK v24025608 корневой classes2.dex содержит «Обновляем воспроизведение…», «Возвращаем оригинальный звук» и BRANDED_RESTART_COVER_SHOWN. В v24025607 classes2.dex наоборот содержит старый «Перезапуск CELIKOM…».
- В четырёх TXT helper реально проходит HELPER_ONCREATE_ACK/MAIN_PID_VERIFIED/LAUNCHER_START_ACTIVITY_RETURNED, **но ни разу не фиксируется BRANDED_RESTART_COVER_SHOWN**. Это сильный сигнал расхождения runtime helper со свежим host DEX (или неисполнения новой showRestartCover), а не ошибки отрисовки цвета. Причина НЕ ДОКАЗАНА. Искать в Android package DexPathList/manifest component, split/host dex conflict/class loading и lifecycle/реальный PID — не стирать data/cache в ходе расследования.
- Пример инварианта: request helper и current main PID, 300/600/1400 ms delays, nonce/TTL, restartOnce(), restart owner process/launcher, same cert/version; визуальный wrapper можно менять, а остальное запрещено. No SYSTEM_ALERT_WINDOW, no duplicate player.

## Разделение и приемка следующей версии

- Для новой A1-483 проверить built APK → source SHA → installed version и runtime marker UI/helper, вместо очередных слепых рефакторингов. Одну owner-signed private UPDATE_EXISTING v24025609, поверх 24025608 без uninstall; если packaging/manifest нельзя подтвердить, NO-GO без APK.
- Заморозить звук: не открывать закрытую P0 из-за UI. Отдельно закрыть визуальный helper и восстановить song-status по стабильной A1-480 цепочке. Только после всех CI/legacy/real Java HTTP→JS/host-Dex тестов отдать одну APK владельцу; Stop/Start короткая регрессия, затем UI и splash.
- Актуальное полное ДЗ в docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md. До подтверждения owner: UI and cover NOT ACCEPTED, audio OWNER ACCEPTED.
