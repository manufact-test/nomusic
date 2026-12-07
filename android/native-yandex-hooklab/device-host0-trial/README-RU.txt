# CELIKOM Android A1 BETA107 — active nested coroutine Child identity trial

BETA106 на HONOR 50 не дал слышимой подмены. Диагностика зафиксировала успешную предварительную связку Child/Album, но после возврата исходного Child потеряла точную привязку MediaItem: `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` / `CHILD_MEDIAITEM_IDENTITY_MISSING`. Живой Renderer по-прежнему не подтвердил наш источник. ALT DataSource открывался и читал данные, но это не доказывает воспроизведение ALT.

## Что изменено в BETA107

- Точный weak tuple Child (MediaItem + wrapper + descriptor + source) ищется во всех **активных вложенных coroutine resume frames**, а не только в верхнем frame.
- Верхний frame всё равно обязан быть валидным и принадлежать тому же exact source. Пустой/чужой inner frame не даёт обратиться к внешнему.
- Ровно одна точная запись обязательна. Повторная активная запись, другой source, wrapper или descriptor остаются fail-closed.
- Новых хуков нет. Не менялись #120/HOST0, очередь/edition, issuer grant, DataSource routing, codec, PCM и AudioTrack.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён. BETA107 — диагностическая итерация, не подтверждение слышимой подмены.

## Проверка на HONOR 50

1. Установить BETA107 обновлением поверх BETA106 (`UPDATE_EXISTING`). Не удалять приложение и не очищать данные.
2. Запустить CELIKOM обычным способом и воспроизвести тот же целевой трек «Как в 2010…».
3. Дождаться окончания попытки воспроизведения и выгрузить новый диагностический TXT.
4. Передать TXT для проверки.

APK: `CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk`.

Публичный релиз запрещён. До отдельного доказательства по exact live Period/Renderer и слышимому результату нельзя объявлять замену рабочей.
