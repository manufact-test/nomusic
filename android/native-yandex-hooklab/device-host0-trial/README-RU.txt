# CELIKOM A1 BETA112 — FileInfo response + Cipher replacement

Основной путь подмены — конкурентная схема F_ckCensor: CELIKOM перехватывает успешный Retrofit FileInfo Response, извлекает TrackId из того же реального запроса и получает подписанный MP3 grant от CELIKOM. Старый жёсткий список TrackId не используется: точный числовой ID проверяется сервером, а отсутствие подходящей замены оставляет оригинальный ответ без изменений. В DTO меняются URL/codec/key/bitrate; Cipher пропускает MP3-байты только для установленного маркерного ключа. До 3 секунд response-hook на фоновом потоке ждёт уже запущенный параллельный запрос signed grant, чтобы не проиграть гонку между CELIKOM resolve и быстрым ответом Яндекса; UI-поток не блокируется. Старый Child/Factory/DataSource маршрут в этом эксперименте отключён.

**Это частная экспериментальная APK. Успешный запуск в CI не доказывает, что звук уже подменяется.**

1. Установить APK обычным обновлением **поверх текущей CELIKOM** (UPDATE_EXISTING). Не удалять приложение, не очищать данные, не выходить из основного аккаунта. Оригинальную Яндекс Музыку не трогать.
2. Запустить контрольный трек «Как в 2010-м» с начала и послушать 20–30 секунд.
3. Сообщить, звучит оригинал или CELIKOM. Если подмены нет, сохранить и прислать один приватный TXT диагностики; в GitHub его не загружать.

Маркеры: AUDIO_FCK_RESPONSE, AUDIO_FCK_REPLACEMENT, AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES, AUDIO_FCK_CIPHER_HOOK, AUDIO_FCK_CIPHER_INIT_HOOKS, AUDIO_FCK_CIPHER_TRANSFORM_HOOKS, AUDIO_FCK_CIPHER_MARKER_INIT, AUDIO_FCK_CIPHER_PASSTHROUGH, AUDIO_FCK_CIPHER_UNSUPPORTED. PATCHED подтверждает только изменение FileInfo DTO; реальный критерий — слышимый альтернативный трек.

APK: CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk. Сохраняется прежняя owner-подпись. Только закрытый DRAFT, не публичный релиз.
