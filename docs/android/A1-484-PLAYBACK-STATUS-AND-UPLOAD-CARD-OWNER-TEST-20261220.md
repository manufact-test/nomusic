# A1-484 — восстановление статуса режима и Upload-карточки, 20.12.2026

**Основа:** принятая A1-483 v24025609, exact source 1a13046846ac17565fcec9ba0bcad87d50a1de76. Отдельная ветка work/android-a1-484-restore-playback-status-and-upload-card-20261220. Target v24025610 UPDATE_EXISTING only. P0 Stop/Start заморожена.

## Owner evidence
Скриншоты 20.12.2026 11:49 показывают «Всем берегам — Баста, CENTR» со строкой «Версия песни CELIKOM недоступна» и «Как в 2010 — Татем, Ямыч Восточный Округ» со строкой «Версия песни CELIKOM доступна». Это статусы **каталога**, ошибочно поставленные в поле статуса звука. Кнопки при APPROVED/PENDING могут открываться, показывая зелёные карточки без возможности повторной отправки; при NONE они открывают разрешённые формы.
Owner TXT CELIKOM-A1-Diagnostics-1797756572328.txt подтверждает реальную A1-483 v24025609, события BRANDED_RESTART_COVER_SHOWN для Stop и Start. Песня 1: METADATA_HTTP_RESULT APPROVED, WINDOW_STATUS_PAYLOAD APPROVED, CTA_S0_U0. Песня 2: NOT_INDEXED→WINDOW_EXACT_RESULT NONE, WINDOW_STATUS_PAYLOAD NONE, CTA_S1_U1. Это НЕ доказательство актуального источника декодера. По source join в диагностике UNPROVEN.

## Исправления UI
- NativeCelikomWebPanel.java: строка под песней теперь отражает состояние выбранного режима — при STOP и playing «Играет оригинал Яндекса», при START и playing «Режим CELIKOM включён · воспроизведение идёт». Пауза/буферизация показывают соответствующий статус. Каталог APPROVED/NONE/PENDING/CHECKING не может писать текст под названием песни. Для START сознательно не утверждается точный источник декодера — его current-track join не доказан.
- Зелёные карточки Suggest/Upload сохраняются. После реального server accepted upload:pending запоминается ключ текущих MediaSession+publisherTrackId+revision+ownerEpoch только для повторного ОТКРЫТИЯ Upload-card. Submit по-прежнему запрещён до нового NONE, подтверждения прав и т.д. Не наследовать доступ при переходе на другую песню.
- Java versionLabel compatibility field использует прежний connectionLabel, а не каталог. Никаких изменений audio, FileInfo/Cipher, cache, NativeWindowSongPresence, NativeCurrentSong, host restart Activity, helper, manifest, original Yandex и server.
- JS DOM regressions webpanel-current-song.test.mjs и новый CI test_a1_484_playback_status_and_upload_card_contract.py, byte exact 18 protected audio+restart classes.

## Owner test
1. Установить APK 24025610 ТОЛЬКО ПОВЕРХ 24025609. Без удаления, очистки данных/кэша.
2. Песни 2010 (APPROVED) и Всем берегам (NONE): снизу статус режима/воспроизведения, НЕ наличие файла или модерация. В обеих кнопках только правильная серверная карточка/форма.
3. При успешной загрузке новой законной версии другого трека: Upload открывается с зелёной карточкой «на проверке», повторная отправка невозможна; контекст другой песни не получает это разрешение.
4. Stop → Start: прежний звук и брендированный экран не изменены; статус режима сменяется. Сохранить диагностический TXT и скриншоты.

**CI / APK SHA / сертификат / телефон:** заполняется только после реальной успешной сборки; до Owner HONOR50 acceptance не считать проверенным runtime.
**Rollback:** вернуть только UI A1-484 к exact A1-483 source 1a13046846ac17565fcec9ba0bcad87d50a1de76, выпускать новым более высоким versionCode с прежним signer/package, UPDATE_EXISTING; не откатывать целиком проект и не очищать данные.


## Выпущена одна A1-484 signed APK (CI PASS, HONOR 50 pending)
Exact APK CELIKOM-A1-484-24025610-PLAYBACK-STATUS-UPLOAD-CARD.apk, SHA256 0eebd06a73401473ad9b0f508ae4d9de520888e30d17442821a8503b09b9b3ec; 72 081 446 bytes. Same persistent signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf; package pro.celikom.yandex.nativeclonelab; versionCode 24025610; UPDATE_EXISTING. CI SUCCESS run https://github.com/manufact-test/nomusic/actions/runs/50604956820, artifact ID 17356764540. Source SHA b30e76efa931fbb280552be3cbf7d5e3f11c33d4. ZIP provenance/checksums verified independently, APK/module CRC PASS, live module DEX markers present. Owner HONOR 50 native runtime, audible mode and pending-card workflow NOT TESTED; no acceptance claim.
