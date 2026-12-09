# CELIKOM Android A1 — MAINLINE-1 / CURRENT HANDOFF

**Актуально: 9 декабря 2026. MAINLINE-1 — первая подтверждённая рабочая версия CELIKOM Android A1.** Владелец на HONOR 50 (Android 13) услышал реальную подмену; перемотка и пауза не обрывали её. Это больше не экспериментальная бета. Единственная основная рабочая база — MAINLINE-1.

Первая рабочая APK исторически собрана под именем BETA120. Это только имя уже подписанного артефакта для provenance; в актуальном статусе продукта BETA120 не является отдельной активной веткой или «текущей бетой». Все BETA-документы до этого момента — исторический архив. Они не имеют приоритета над этим handoff и A1-325.

Repository: `manufact-test/nomusic`  
Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 1. Единственная рабочая база

См. [A1-325 — первая рабочая версия MAINLINE-1 и план стабилизации](A1-325-FIRST-WORKING-VERSION-ACCEPTANCE-AND-STABILIZATION-PLAN-20261209.md).

Зафиксированный исходный APK:

- Историческое имя: `CELIKOM-A1-BETA120-FCK-FILEINFO-RESPONSE-PREFETCH-WAIT-HONOR50-20261209.apk`
- SHA-256: `027deeeecadfec8fdc843741ff782cf5ffb0aac3862e166e38744c951536224c`
- Source/build commit: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`
- Owner workflow: [48358786906 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48358786906)
- Historical Draft Release: [untagged-ca1c74cdb371aa270faa](https://github.com/manufact-test/nomusic/releases/tag/untagged-ca1c74cdb371aa270faa), оставить unpublished.

Не переименовывать APK и не менять её SHA/provenance задним числом. В новых исходниках, документах и интерфейсе использовать имя MAINLINE-1 / CELIKOM Android A1 — первая рабочая версия.

## 2. Что подтверждено

Owner TXT: `CELIKOM-A1-Diagnostics-1796838615659.txt` (207,109 bytes; 2,527 lines).

Подтверждённая рабочая цепочка:

`CELIKOM signed Resolve → signed grant + Range validation → FileInfoGrantCache → Retrofit Response/FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder → AudioTrack`.

В логе есть реальный `FILEINFO_DTO PATCHED`, зарегистрированный Cipher hook, многократный Cipher passthrough и ordered trace:
`FILEINFO_RESPONSE_CACHE_HIT (SEQ 83) → CODEC_CONFIG_MPEG (SEQ 84) → CODEC_AUDIO_START (SEQ 85) → PLATFORM_AUDIOTRACK_PLAY (SEQ 86)`.

Владелец дополнительно вручную подтвердил звук, перемотку и паузу без обрыва. Это первый реальный PASS, не просто зелёный CI.

## 3. Важные ограничения и запреты

- Не начинать проект заново, не откатывать MAINLINE-1 и не выбирать старые BETA как базу.
- Не трогать рабочий FileInfo/Cipher путь без воспроизводимого дефекта.
- Не возвращаться к отдельному PCM, Native Renderer/SampleStream или старому Child → Factory → DataSource пути как к обязательной архитектуре.
- Не удалять экспериментальные узлы вслепую: сначала аудит и доказательство, что они не участвуют в MAINLINE-1.
- Только одна существующая установка CELIKOM/Yandex Music на HONOR 50, Android 13, основной аккаунт; VPN РФ обязателен.
- Никаких uninstall, очистки данных, повторной авторизации, второго аккаунта или второй копии Яндекс Музыки.
- Не публиковать историческую Draft Release.
- Не писать в диагностику raw TrackId, URL, токены, почту, данные аккаунта или аудиобайты.

## 4. Следующий утверждаемый план

До согласования плана не менять рабочий аудиокод и не запускать новую сборку.

1. Добавить минимальную read-only диагностику с ephemeral correlation ID / playback generation, чтобы связать request → Resolve → grant → cache → DTO patch → Cipher → codec → AudioTrack.
2. Исправить сохранение диагностик: текущий TXT содержит `LOG_TRIMMED` и потерю 32,840 bytes предыдущей ротации. Следующий тестовый session log должен экспортироваться полностью.
3. Проверить минимум три разных трека с существующими заменами, обычный трек без замены и переключения целевой/обычный через Next/Previous.
4. Повторно проверить pause/resume, seek вперёд/назад, Next/Previous, фон/возврат, длительное воспроизведение и VPN reconnect.
5. После PASS провести аудит кода: отделить рабочую FileInfo/Cipher цепочку от ненужных диагностических/старых Renderer/PCM экспериментов; удалять только доказанно неиспользуемое.
6. После стабилизации подключить существующую админку и entitlement: бесплатные 3 дня при первом «Старт», серверная фиксация срока без сброса при переустановке, проверка прав при каждом Resolve, платный доступ по аккаунту/почте, отзыв при возврате платежа.
7. Подключить реальный платёжный сервис и подтвердившиеся оплаты к серверной проверке. Только после этого готовить публичный релиз.

Полная детализация критериев, событий диагностики и порядка работ находится в A1-325.

## 5. Что сделать прямо сейчас

Ознакомиться с этим handoff и A1-325. Дождаться подтверждения владельцем плана. Не просить повторно BETA119/BETA117 TXT и не начинать очередную экспериментальную реализацию.

Исторические документы A1-317, A1-322, A1-324 и предыдущие BETA handoffs использовать только для понимания происхождения исправления. Они superseded текущим статусом MAINLINE-1.
