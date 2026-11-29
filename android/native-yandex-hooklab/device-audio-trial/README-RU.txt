CELIKOM A1 — BETA58 NAV78, Honor 50, 30.11.2026
Это пакетная READ-ONLY диагностика исходной цепи Яндекс Музыки. Не отдельный плеер, не новая подмена звука. BETA56/BETA57 сохранены; PCM и encoded byte substitution отключены.
Контрольный трек: исходная «Как в 2010» — Татем, Ямыч Восточный Округ. Сначала слушаем первые секунды, НЕ «Ау».
Установка поверх существующего CELIKOM как обычное обновление: НЕ удалять приложение и НЕ очищать данные. Открыть CELIKOM, нажать Старт вручную, запустить Яндекс Музыку, включить «Как в 2010», послушать 15–30 секунд. Затем один раз Next и возврат для нового epoch (по желанию), экспортировать один TXT.
В TXT искать A1_SOURCE_BATCH (S01..S08) плюс НОВОЕ A1_SOURCE_PROBE. BUILDER_NO_WRAPPER_SCOPE, BUILDER_NO_WRAPPER_LINK, BUILDER_EXACT_REOBSERVED, BUILDER_CHILD_DESCRIPTOR_EXACT_BOUND — процессные причины отсутствия S02, а не доказательство одного конкретного трека.
SESSION_N_CURRENT_CREATOR проверяет независимый exact original setter на same-callback current PeriodID+SLOT_B+source, показывает категорию позднего Flow/Album; НЕ разрешает замену и НЕ подтверждает S08. Для непроверенного issuer ID используется UNVERIFIED_SESSION.
Если Яндекс играет оригинал — это ожидаемо: SOURCE_FIRST=NOT_CONNECTED, SEEK=NOT_VERIFIED. Не делать вывод о починенном seek по этой диагностике.
Если кнопка Старт снова включилась сама, это отдельный зафиксированный UI-баг; сейчас его не исправляли. В любом случае прислать один TXT, а не много проб.
Это owner-only draft, не публиковать. Основной Яндекс, Windows, BETA48/BETA56, backend, main/stable/OTA и аудиоданные не меняются.
