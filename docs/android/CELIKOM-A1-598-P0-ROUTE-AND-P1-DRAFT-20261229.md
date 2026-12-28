# CELIKOM — A1-598 промежуточный разбор, 29.12.2026 (НЕ РЕЛИЗ)

Исходный main: `7860889ce1bb1c19e67ba02fbde17fa7095a8689`.
Рабочая ветка: `fix/android-a1-598-source-join-notification-20261229`. Изменения НЕ в main; package/versionCode по-прежнему 100.59 / 24025687. APK 100.60 НЕ СОЗДАНА.

## P0: важное исправление интерпретации диагностики

`ExitCallsiteWitness.java` явно устанавливает `SOURCE_FIRST_BATCH_READ_ONLY = true` и в static initialization вызывает `NATIVE_EARLY_ADMISSION.enableSourceBatchReadOnly()`, *не* включая экспериментальный `enableOneOwner2010NativeExoTrial()`. В комментарии указано: рабочий путь MAINLINE-1 — FileInfo/Cipher; GOLDEN/Exo/Renderer/Child/Factory эксперименты остаются read-only. Следовательно, `AUDIO_EXO_FIRST_OPEN_ARM_GATE CURRENT_SOURCE_NOT_ATTESTED` — НЕ доказанная причина невключения пользовательской версии для ID 53151327. Ослабление этого gate не восстановит рабочую FileInfo-подмену и небезопасно.

Реальная MAINLINE-1 цепочка:
`ExitCallsiteWitness.processFckFileInfoResponse` (ориентировочно строки 7217–7355) обрабатывает исходный FileInfo API request, HTTP 2xx, recent same-track ID-B, подписанный owner grant и патчит FileInfo DTO. Комментарии и код специально разделяют `FILEINFO_BIND/STRICT_JOIN` (status/UI read-only) и разрешение DTO патча для audio; не надо ошибочно считать `STRICT_JOIN_UNAVAILABLE` единственной причиной оригинального звука. `DTO_PATCH APPLIED` доказывает изменение именно DTO, но не что текущий выбранный период/DataSource прочитал URL из этого DTO.

`ModeTransitionSourceReadWitness` уже наблюдает фактический Exo open/positive read, различая `KIND_CELIKOM/UNKNOWN`, setter epoch, source ordinal, patch ordinal; `FileInfoPlaybackCorrelation` связывает этапы DTO/Cipher/Codec/AudioTrack, но часть связей по уникальному кандидату, не по доказанному факту декодирования альтернативного файла. Для P0 нужно сопоставить SAME track 53151327 и 53151325, source token/owner epoch, GET→DTO patched URL→selected actual first open URI→first positive bytes→decoder; обязательно отделить prefetch от выбранного источника. В предыдущем полном диагностическом txt `CELIKOM-A1-Diagnostics-1798491966717.txt` сообщалось о позднем A1_561 join на setter_epoch=3, но первичные raw события доступны только владельцу; статический код и краткие выдержки из ТЗ не доказывают root cause. Нельзя выпускать 100.60, пока не найден безопасный точный P0 fix.

### P0: исходный FileInfo/Start/Stop оставлен без изменений

После дополнительного анализа обнаружен существенный риск от прежнего кандидата `unmarkFckRawResponseProcessed`: изменение identity-дедупликации одного raw Retrofit Response затрагивало не только первый старт, но и восстановление оригинала при Stop, повторный Start и обработку уже встреченных объектов. Отсутствует достоверная диагностика, связывающая этот повторный DTO с исходной задержкой для 53151325/53151327. Нельзя объявлять кандидат доказанным P0 fix.

**РЕШЕНИЕ:** весь экспериментальный P0 патч `ExitCallsiteWitness.java` откатан *побайтно* к актуальной версии `main` (`0de09eb32dd1db4f1822809fe675bb33ab9eac9a`), а временные изменения `test_a1_495_status.py` также откатаны *побайтно* к `main` (`3ffc1ff6550ffce776e543be40dfe12f601dd737`). В рабочей ветке не осталось изменений FileInfo/Start/Stop/GOLDEN/Exo/Cipher/Renderer. Никакой APK 100.60 не выпускалось. P0 остаётся открытым, требуется доказать именно место разрыва между `DTO_PATCH APPLIED` и действительно выбранным live DataSource/декодером перед любым аудиоизменением.

Ранее прошедший source-only CI относится к состоянию ветки **до** отката аудио; после отката повторно проверить P1-only branch gates, прежде чем передавать на выпуск. Физических результатов HONOR 50 для новой версии нет.
## P1: точная причина найдена, ограниченный код подготовлен (НЕ РЕЛИЗ)

В `NativeCelikomWebPanel.dispatch` скрытая WebView-панель первоначально пропускала action только для `upload-config`/`refresh-song-force`, но не для `suggest-presence`. После нажатия «Предложить» в шторке `onPageFinished -> notification-action -> maybeOpenNotificationSuggest -> checkSuggestionRequest` отправлял status-read **до** показа окна. Native bridge иногда молча отбрасывал этот read, после чего submit ждал стороннего обновления. Это воспроизводимый по коду явный race и объясняет различие с рабочим «Загрузить» из шторки.

Точные P1 изменения:
- `NativeCelikomWebPanel.java`: `suggest-presence` добавлен к *уже существующему* ограниченному `initialActionDispatchAllowed` для скрытой начальной гидратации. Флаг снимается при `revealInitialPanel`, POST/Upload других разрешений не получает.
- Тот же WebPanel: при открытии Suggest native `resolveVerifiedContributionForSuggest` сначала проверяет уже успешный GET той же песни, Source ID-B, owner/account и прежнюю 60-секундную свежесть; только если доказательство подходит — отвечает `suggest-presence-reused` с serial/identity и JS включает submit. Если не подходит — прежний безопасный `refreshContributionStatusForRead`. Автоматического POST нет.
- `NativeCelikomNotification.java`: читает существующий shared background catalogue для действий, не заводя вторую независимую проверку для той же песни; fallback и fail-closed сохранены.
- `NativeCelikomBackgroundPresence.java` и `NativeTrackContributionPresence.java` **побайтно восстановлены к утверждённым immutable A1-580 baseline**; вся P1 правка вынесена за защищённые файлы после обязательного CI gate.
- Обновлены JavaScript source/DOM unit tests: скрытое открытие уведомления, асинхронный ответ native, stale serial и A→B, pending, прежние POST/Upload. Старые позитивные тесты не удалялись.

CI: первая попытка PR 177 упала на `A1_580_STATUS_READ_SOURCE_DRIFT`; восстановлено без ослабления gate. Следующая попытка прошла этот gate, но обнаружила `test_a1_498_ota_diagnostics.py` с закреплённой лексемой `String catalogueId=catalogue.publisherForStatus(`; сохранён тот же source contract через локальный alias `catalogue`, логика выбора shared provider не менялась. Source-only PR CI run `52392181458` прошёл, включая original ID-A/ID-B, source & JVM regression tests; общий CI и Windows CI ещё проверяются отдельно.
P2: отдельного доказанного моргания нет; не менялся.
Protected audio/ID-A/ID-B/POST/Upload/API/Renderer/Cipher/Floki/Windows/Chrome не тронуты.
Никаких Stable/OTA/Store/Floki, никаких изменений main, никакой подписи или APK.

**Не объявлять P0 FIX или APK READY**. По последнему прямому распоряжению владельца: **НИ сборки, НИ подписанной APK до его отдельного подтверждения после отчёта о всех правках**. Даже при зелёном CI не выпускать одну лишь косметическую 100.60 без доказанного P0. HONOR 50 playback подтверждает владелец после его разрешения на выпуск.
