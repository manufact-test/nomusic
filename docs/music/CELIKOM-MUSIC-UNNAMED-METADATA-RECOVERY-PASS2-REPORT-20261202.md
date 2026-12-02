# CELIKOM — unnamed MANUAL_RECOVERY metadata recovery, pass 2

Дата: 2 декабря 2026  
Репозиторий: manufact-test/nomusic  
Ветка: main  
Старт pass 2: **72 неопознанные строки**.

## Результат

**16/72 записей получили исполнителя и название: 15 HIGH + 1 MEDIUM. Осталось 56 строк без artist/title.**

### Что было сделано

1. Расширен read-only ID3 probe на 11 ранее не восстановленных audio-backed Yandex source IDs.
2. Проверены 16 файлов из pinned GitHub snapshots: 11 новых ID + отдельный orphan-файл 108484223; 4 пары файлов из зеркальных репозиториев сравнены по SHA-256.
3. Все 16 файлов содержали читаемые ID3v2/ID3v1 метаданные после корректного декодирования; 4 пары зеркальных файлов совпали побайтно.
4. Четыре более ранние ID3-находки из CELIKOM-MUSIC-ID3-METADATA-RECOVERY-20261201.csv повторно сверены с независимыми каталогами и объединены с текущим реестром.
5. Для orphan 108484223 исправлено декодирование UTF-16 endian mismatch: ID3v2 и ID3v1 согласованно дают **Элджей — Нелегал**, альбом «Бошки Дымятся». Qobuz, Zvuk и Shahboz подтверждают название/исполнителя и длительность 2:48. Storage metadata по-прежнему отсутствует; ID не повышен до подтверждённого Yandex Track ID.

### Восстановленные записи

| Source Track ID | Исполнитель | Название | Длительность источника | Подтверждение |
|---:|---|---|---:|---|
| 40498611 | GONE.Fludd | СКВАД | 173.067 s | HIGH; catalogue 2:53, delta 67 ms |
| 57340475 | гнилаялирика | Кодеиновый рай | 199.448 s | MEDIUM; ID3v2+ID3v1 only; external match pending |
| 103080185 | CUPREOUS | Nicotine | 149.264 s | HIGH; catalogue 2:29, delta 264 ms |
| 106844308 | Роки | Чтобы девочки плакали | 153.234 s | HIGH; catalogue 2:33, delta 234 ms |
| 107482028 | Джизус | Твои глаза | 158.029 s | HIGH; catalogue 2:38, delta 29 ms |
| 107827233 | курящих нет | Очнись | 157.283 s | HIGH; catalogue 2:37, delta 283 ms |
| 111888125 | f0lk | крутятся | 155.745 s | HIGH; catalogue 2:35, delta 745 ms |
| 112873872 | LUFNAEL | Выродок трапа | 162.506 s | HIGH; catalogue 2:42, delta 506 ms |
| 126054904 | SLIMUS | Эмбраер | 174.318 s | HIGH; catalogue 2:54, delta 318 ms |
| 131240179 | нэнси холод | Тату | 102.792 s | HIGH; catalogue 1:42, delta 792 ms |
| 132521805 | паранойя | домокун <3 | 81.110 s | HIGH; catalogue 1:21, delta 110 ms |
| 105628871 | NoLuvv.47 | РАССВЕТ | 144.901 s | HIGH; catalogue 2:24, delta 901 ms |
| 113903143 | NEEL, Logmarin, Nebezao | Заплаканный Лондон | 144.118 s | HIGH; catalogue 2:24, delta 118 ms |
| 116665949 | 2kizz | Напиться | 123.402 s | HIGH; catalogue 2:03, delta 402 ms |
| 72676433 | курящих нет | Hellboy | 152.973 s | HIGH; catalogue 2:33, delta 27 ms |
| 108484223 | Элджей | Нелегал | 168.362 s | HIGH; catalogue 2:48, delta 362 ms |

### Дубликаты исходных копий

Четыре ID присутствуют в двух pinned repositories и имеют одинаковый SHA-256 в обеих копиях:
- 40498611 — e8663fe2d329dfb1c933a0df032f9726f53e1b8391e257e6cd40b8c1877ca039
- 57340475 — db83f896b567352caacdfb41b989e6fd5521891b4d76074e9db5c0259c4a7943
- 103080185 — 9637e307bd79fdbf3927dfb5ecbcf8222ff673ffae14783b35a724cff0461a13
- 126054904 — 7bc78bae1507fba256ece290482beea4303ee9caf6a90390dbbb45210b9845ab

Это подтверждает идентичность зеркальных файлов, а не идентичность с другими аудиофайлами каталога.

### Запись со средней уверенностью

57340475 — гнилаялирика — «Кодеиновый рай»:
- ID3v2 и ID3v1 содержат одинаковые artist/title.
- Два pinned repository copies совпадают по SHA-256.
- Независимую публичную карточку записи в этом pass найти не удалось.
- Метаданные сохранены с уровнем **MEDIUM**, не повышать до HIGH без внешнего подтверждения.

## Счётчики после pass 2

| Показатель | Значение |
|---|---:|
| Изначально неопознанных строк | 94 |
| Pass 1 — восстановлено HIGH | 22 |
| Pass 2 — восстановлено HIGH | 15 |
| Pass 2 — восстановлено MEDIUM | 1 |
| Всего строк с восстановленными метаданными | 38 |
| Осталось без artist/title | **56** |
| Всего строк MANUAL_RECOVERY | 346 |
| AUDIO_READY | 115 файлов / 106 Yandex Track IDs |
| IMPORTABLE | 0 |

## Ограничения и неизменённые состояния

- 16 source audio files были временно скачаны в GitHub Actions только для чтения ID3/длительности/SHA; в репозиторий аудиофайлы не добавлялись.
- Новые записи внесены только в metadata-поля MANUAL_RECOVERY.
- Никакие файлы не продвигались в AUDIO_READY.
- Не выполнялись imports, approvals, production DB writes, requests, tombstones или exceptions-ledger changes.
- IMPORTABLE = 0.
- Неопознанные 49 community-report IDs не отправлялись в слепой поиск.
- Audio consolidation и итоговые списки не начинались.

## Артефакты

- Evidence CSV: docs/music/CELIKOM-MUSIC-UNNAMED-METADATA-RECOVERY-PASS2-20261202.csv
- Central MANUAL_RECOVERY: docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv
- Artifact receipt: docs/music/CELIKOM-MUSIC-UNNAMED-METADATA-RECOVERY-PASS2-ARTIFACT-RECEIPT-20261202.json

## Следующий шаг

Продолжить Phase 2 для оставшихся **56** записей с artist/title recovery. Приоритет:
1. 7 audio-backed rows без подтверждённых ID3 artist/title — искать другие embedded metadata/fingerprint/manifest references без повторного сканирования уже обработанных файлов.
2. 49 community-report rows — искать независимые публичные metadata crosswalks по exact Yandex IDs; не делать fuzzy guesses.
3. Orphan/storage metadata cases держать отдельно от подтверждённых Yandex Track IDs.

Не переходить к audio consolidation/final lists до завершения metadata recovery.
