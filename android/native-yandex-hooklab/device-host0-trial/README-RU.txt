# CELIKOM A1 BETA116 — FileInfo response + Cipher replacement

Это тестовая сборка для **единственной существующей установки CELIKOM / Yandex Music** на HONOR 50 (Android 13), уже авторизованной основным аккаунтом. BETA116 обновляет эту же установку; вторую копию Яндекс Музыки создавать или устанавливать не нужно.

В BETA116 исправлено чтение HTTP-кода: сначала используется `code()`, а при недоступности метода статус извлекается из стандартного представления raw OkHttp Response (`code=200`), как в реализации конкурента.
После обновления в диагностике обычный успешный ответ должен отображаться как `HTTP_STATUS=HTTP_2XX`; если статус не распознан, CELIKOM сохраняет исходный ответ без подмены.

Основной путь подмены — конкурентная схема F_ckCensor: CELIKOM перехватывает успешный Retrofit FileInfo Response, извлекает TrackId из того же реального запроса и получает подписанный MP3 grant от CELIKOM. BETA116 перехватывает все объявленные конструкторы фактического retrofit2.Response и определяет raw response и DTO по аргументам во время вызова, не предполагая один фиксированный ABI. Возвращаемый Retrofit Call раскрывается через typed delegate до реального OkHttpCall; его parse-response метод и return-classloader используются как дополнительные границы. Body getter ищется сначала по имени body(), затем по единственному структурно подходящему DTO-return getter, если имя обфусцировано. Старый жёсткий список TrackId не используется: точный числовой ID проверяется сервером, а отсутствие подходящей замены оставляет исходный ответ без изменений. В DTO меняются URL/codec/key/bitrate; Cipher пропускает MP3-байты только для установленного маркерного ключа. До 3 секунд response-hook на фоновом потоке ждёт уже запущенный параллельный запрос signed grant, чтобы не проиграть гонку между CELIKOM resolve и быстрым ответом Яндекса; UI-поток не блокируется. Старый Child/Factory/DataSource маршрут в этом эксперименте отключён.

1. Установить APK обычным обновлением **поверх текущей единственной тестовой установки** (`UPDATE_EXISTING`). Не удалять приложение, не очищать данные, не выходить из основного аккаунта и не переавторизовываться.
2. Запустить контрольный трек «Как в 2010-м» с начала и послушать 20–30 секунд.
3. Сообщить, звучит исходный трек или альтернативный звук CELIKOM. Если подмены нет, сохранить один TXT диагностики и передать его напрямую в чат; не загружать его в GitHub.

Маркеры: AUDIO_FCK_RESPONSE_HOOK, AUDIO_FCK_PARSE_RESPONSE_HOOK, AUDIO_FCK_PARSE_RESPONSE, AUDIO_FCK_RESPONSE_BODY_HOOK, AUDIO_FCK_RESPONSE_BODY_GETTER, AUDIO_FCK_RESPONSE, AUDIO_FCK_REPLACEMENT, AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES, AUDIO_FCK_CIPHER_HOOK, AUDIO_FCK_CIPHER_INIT_HOOKS, AUDIO_FCK_CIPHER_TRANSFORM_HOOKS, AUDIO_FCK_CIPHER_MARKER_INIT, AUDIO_FCK_CIPHER_PASSTHROUGH, AUDIO_FCK_CIPHER_UNSUPPORTED. PATCHED подтверждает только изменение FileInfo DTO; реальный критерий — слышимый альтернативный трек.

APK: CELIKOM-A1-BETA116-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk. Сохраняется прежняя owner-подпись. GitHub Draft Release — черновой статус доставки файла, а не отдельное приложение или вторая установка Яндекс Музыки.

**CI не доказывает, что звук уже подменяется.** Акустический результат подтверждается только на HONOR 50 после прослушивания.
