# CELIKOM — A1-598 промежуточный разбор, 29.12.2026 (НЕ РЕЛИЗ)

Исходный main: `7860889ce1bb1c19e67ba02fbde17fa7095a8689`.
Рабочая ветка: `fix/android-a1-598-source-join-notification-20261229`. Изменения НЕ в main; package/versionCode по-прежнему 100.59 / 24025687. APK 100.60 НЕ СОЗДАНА.

## P0: важное исправление интерпретации диагностики

`ExitCallsiteWitness.java` явно устанавливает `SOURCE_FIRST_BATCH_READ_ONLY = true` и в static initialization вызывает `NATIVE_EARLY_ADMISSION.enableSourceBatchReadOnly()`, *не* включая экспериментальный `enableOneOwner2010NativeExoTrial()`. В комментарии указано: рабочий путь MAINLINE-1 — FileInfo/Cipher; GOLDEN/Exo/Renderer/Child/Factory эксперименты остаются read-only. Следовательно, `AUDIO_EXO_FIRST_OPEN_ARM_GATE CURRENT_SOURCE_NOT_ATTESTED` — НЕ доказанная причина невключения пользовательской версии для ID 53151327. Ослабление этого gate не восстановит рабочую FileInfo-подмену и небезопасно.

Реальная MAINLINE-1 цепочка:
`ExitCallsiteWitness.processFckFileInfoResponse` (ориентировочно строки 7217–7355) обрабатывает исходный FileInfo API request, HTTP 2xx, recent same-track ID-B, подписанный owner grant и патчит FileInfo DTO. Комментарии и код специально разделяют `FILEINFO_BIND/STRICT_JOIN` (status/UI read-only) и разрешение DTO патча для audio; не надо ошибочно считать `STRICT_JOIN_UNAVAILABLE` единственной причиной оригинального звука. `DTO_PATCH APPLIED` доказывает изменение именно DTO, но не что текущий выбранный период/DataSource прочитал URL из этого DTO.

`ModeTransitionSourceReadWitness` уже наблюдает фактический Exo open/positive read, различая `KIND_CELIKOM/UNKNOWN`, setter epoch, source ordinal, patch ordinal; `FileInfoPlaybackCorrelation` связывает этапы DTO/Cipher/Codec/AudioTrack, но часть связей по уникальному кандидату, не по доказанному факту декодирования альтернативного файла. Для P0 нужно сопоставить SAME track 53151327 и 53151325, source token/owner epoch, GET→DTO patched URL→selected actual first open URI→first positive bytes→decoder; обязательно отделить prefetch от выбранного источника. В предыдущем полном диагностическом txt `CELIKOM-A1-Diagnostics-1798491966717.txt` сообщалось о позднем A1_561 join на setter_epoch=3, но первичные raw события доступны только владельцу; статический код и краткие выдержки из ТЗ не доказывают root cause. Нельзя выпускать 100.60, пока не найден безопасный точный P0 fix.

## P1: подготовлен ограниченный код, БЕЗ релиза

- `NativeCelikomNotification.java`: если общий `NativeCelikomBackgroundPresence` уже существует, показывать действия из его `presence()`, а не делать независимый повторный HTTP/metadata probe. Private `catalogue` остаётся только при отсутствии background; действующие action/owner/track gates не менялись.
- `NativeCelikomBackgroundPresence.java`: новый read-only `hasFreshVerifiedNoneForSuggest` использует прежний `isCurrentContributionSubmission` и `verifiedNoneForSubmit` с существующим 60s TTL. Нет новой идентификации и POST.
- `NativeCelikomWebPanel.java`: native отправляет только булевый `suggestionGetReusable` для того же current/owner/account/revision; JS `checkSuggestionRequest` не принуждает новый GET, если он ещё действителен и у сервера NONE/NONE. Иначе прежний безопасный GET; actual Suggest POST по-прежнему пересверяет текущий Source и serial.
- `webpanel-current-song.test.mjs`: новые сценарии fresh NONE from shade/menu, expired GET, pending even if flag, A→B identity reset; source contracts общего catalogue. JS literal разобран и синтаксически компилируется в V8, но полные CI/Android build пока НЕ запускались.

P2: отдельного доказанного моргания нет; не менялся.
Protected audio/ID-A/ID-B/POST/Upload/API/Renderer/Cipher/Floki/Windows/Chrome не тронуты.
Никаких Stable/OTA/Store/Floki, никаких изменений main, никакой подписи или APK.

**Не объявлять P0 FIX или APK READY**. После доказанного P0 fix и source/JVM/DOM/GOLDEN/owner CI — только ОДНА signed PRIVATE UPDATE_EXISTING 100.60 / 24025688, если номер свободен. HONOR 50 playback подтверждает владелец.
