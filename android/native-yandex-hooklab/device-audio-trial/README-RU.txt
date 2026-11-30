CELIKOM A1 — BETA70 NAV90 · Honor 50 · 30.11.2026

Это приватная READ-ONLY диагностическая сборка оригинального Яндекс Музыки. Оригинальные ExoPlayer, MediaSource и DataSource остаются единственным трактом воспроизведения. Подмена CELIKOM выключена. Нет отдельного плеера, PCM, AudioTrack, ручного переключения звука или подмены посреди песни.

BETA70 добавляет точную атрибуцию событий по Track + Source с учётом GC и, когда доступен, строгий Track + Album + Source tuple. Отдельно проверяются Creator, Descriptor constructor с его исходными Track/Album, идентичность Descriptor на Child / Factory Entry / Factory Return / первом успешном Open, реальный порядок Factory Entry → Child → Return, связь вложенного Factory с тем же DataSource, первый положительный Read и текущий guarded renderer callback.

S02 продвигается только при доказанной идентичности Descriptor и constructor Track/Album lineage. S08 продвигается только в существующем renderer read callback при точном текущем Track + Album + Source, актуальном PeriodID и SLOT_B, полной цепочке Child/Factory/Open/Read и совпадении вложенного Factory/DataSource. Потерянные weak refs, повторные tuple, конкурирующий Source с утраченным Album, разные Descriptor и неполные цепочки остаются MISSING/AMBIGUOUS — без подстановок и догадок.

Установить только UPDATE_EXISTING поверх BETA69 NAV89. Не удалять приложение, не очищать данные и не выполнять fresh install.

Проверка на Honor 50:
1. Открыть CELIKOM и запустить оригинальную Яндекс Музыку.
2. Включить контрольный трек «Как в 2010» и дать ему нормально воспроизводиться.
3. Проверить перемотку вперёд и назад, переключить Next и вернуться к контрольному треку.
4. Продолжить обычное использование. Не нужно специально создавать ошибки или менять VPN одновременно с переключением песни.
5. Экспортировать один приватный TXT из CELIKOM и передать его для разбора.

Ожидается только оригинальное воспроизведение. SOURCE_FIRST остаётся NOT_CONNECTED, alternate seek — NOT_VERIFIED; это диагностическая сборка, не готовая подмена.

Не публиковать APK и черновики. Не менять main/stable/Windows/OTA/backend/production/архивы. Сырые TXT в GitHub не загружать.
