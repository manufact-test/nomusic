# CELIKOM Android A1 BETA105 — MODE1 current-source identity + first-open descriptor lifetime

BETA104 на HONOR 50 не заменил звук: владелец слышал оригинал. ALT DataSource открылся и прочитал 29 379 операций, но B101 показывал пустые owner streams; B102 подтвердил поздний attach NEXT_SOURCE; B104 увидел только state=1 и pre-start read -3. STARTED non-EOS для exact NEXT_SOURCE не доказан, S08 MISSING, SOURCE_FIRST NOT_CONNECTED. AAC decoder продолжал работать; MPEG decoder config отсутствовал.

## Что изменено в BETA105

- Дескриптор исходного потока больше не освобождается при входе в open(). Он сохраняется до закрытия/ошибки точного pending/committed DataSource или rebind descriptor.
- Добавлена bounded identity-only запись всех оригинальных MODE1 return objects (включая non-Of6).
- На существующем строгом callback текущего renderer сравнивается активный Period Source с MODE1 return по ==.
- Никаких новых hooks, source routing/admission, codec override, PCM/AudioTrack изменений. SOURCE_FIRST_BATCH_READ_ONLY=true.

## Проверка на HONOR 50

1. Установить BETA105 обновлением поверх BETA104 (UPDATE_EXISTING). Не удалять приложение и не очищать данные.
2. Запустить Яндекс Музыку и проверить тот же тестовый трек — «Как в 2010».
3. Отдельно отметить, звучит ли альтернативная версия или оригинал.
4. Экспортировать диагностический TXT штатной кнопкой CELIKOM и прислать его сюда приватно. Не загружать телефонный TXT в GitHub.

BETA105 остаётся диагностической сборкой. Реальная слышимая подмена не доказана. Не менять #120/HOST0 и не начинать следующую итерацию до анализа TXT. Публичный релиз запрещён.
