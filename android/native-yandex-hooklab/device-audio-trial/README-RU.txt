CELIKOM A1 — BETA74 NAV94 · Honor 50 · 01.12.2026

Это приватная READ-ONLY диагностическая сборка оригинального Яндекс Музыки. Оригинальные ExoPlayer, MediaSource и DataSource остаются единственным трактом воспроизведения. Подмена CELIKOM выключена. Нет отдельного плеера, PCM, AudioTrack, ручного переключения звука или подмены посреди песни.

BETA74 исправляет ошибочную проверку идентичности MediaItem в Child/Setter Album bridge. Source anchor хранит исходный родительский MediaItem, а Child callback может получать производный MediaItem. Теперь точный Child MediaItem, Wrapper и Descriptor фиксируются раздельно в активной coroutine-сессии и сверяются по ссылке между привязкой Child Descriptor и Album bridge. Несовпадающий Child MediaItem, конфликтующая coroutine, потерянные weak refs, другой Source/Track/Wrapper/Descriptor, неоднозначный anchor или Setter tuple отклоняются. Owner/configuration остаются строго идентичными Source anchor.

Настоящий Album берётся только из точного успешного Player Setter tuple. Проверка допускает ровно один успешный target Track+Source epoch и не подменяет Child creator token настоящим Album. Это только read-only наблюдение: оно НЕ продвигает S02/S08 и НЕ включает подмену.

Предыдущая строгая цепочка Descriptor Child / Factory Entry / Factory Return / первого успешного Open сохраняется. S02 и S08 остаются fail-closed. Никаких изменений маршрута звука, выдачи grant, prepare/decode или управления штатным плеером нет.

Установить только UPDATE_EXISTING поверх BETA73. Не удалять приложение, не очищать данные и не выполнять fresh install.

Проверка на Honor 50:
1. Открыть CELIKOM и запустить оригинальную Яндекс Музыку.
2. Запустить контрольный трек «Как в 2010» и дать ему нормально воспроизводиться около 20 секунд.
3. Не нужно специально перематывать, переключать треки или создавать ошибки — сейчас проверяем только точную связку Child/Setter Album.
4. Экспортировать один приватный TXT из CELIKOM и передать его для разбора.

Ожидается только оригинальное воспроизведение. SOURCE_FIRST остаётся NOT_CONNECTED, alternate seek — NOT_VERIFIED; это диагностическая сборка, не готовая подмена.

Не публиковать APK и черновики. Не менять main/stable/Windows/OTA/backend/production/архивы. Сырые TXT в GitHub не загружать.

Запрос приватной выдачи BETA74: только после успешных JVM + native ARM13 gate допускается owner-only draft release. Черновик не публиковать; публичный релиз не создавать.
