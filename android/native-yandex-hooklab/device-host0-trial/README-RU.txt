# CELIKOM Android A1 BETA108 — точная привязка Child через его исходный вызов

BETA107 на HONOR 50: подмена звука не произошла. Диагностика сохранила ORIGINAL Child Album bridge до возврата метода, но после возврата снова показала MODE0_BIRTH_MEDIAITEM_NOT_PINNED / CHILD_MEDIAITEM_IDENTITY_MISSING. ALT MP3 открывался и читался, а S08_RENDERER не подтвердился.

## Что изменено

- Сохраняется точная проверенная связка оригинального Child и успешного setter/Album **в пределах одного исходного вызова** до и после оригинального chain.proceed().
- Повторная проверка совпадения MediaItem, descriptor, wrapper, Track, Album/token, Source и setter generation. Чужой descriptor, другая генерация или неподтверждённая привязка отклоняются.
- B108_CHILD_CALL_PROOF_PINNED / ACCEPTED / REJECTED и прежние S08_RENDERER, SOURCE_FIRST позволяют отделить восстановление идентичности от реального воспроизведения.
- Штатный плеер, #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, оригинальные защиты, codec/PCM/AudioTrack и схема owner-подписи без изменений. Это диагностика, **не доказанная слышимая подмена**.

## Проверка на HONOR 50

1. Установить BETA108 обновлением поверх BETA107 (UPDATE_EXISTING). Не удалять приложение и не сбрасывать данные.
2. Запустить тот же трек «Как в 2010-м» с начала, послушать 20–30 секунд без перемотки/Next.
3. Сообщить, слышался оригинал или CELIKOM, и отправить новый приватный TXT. Не размещать TXT в GitHub.

APK: CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk.
Приватный неопубликованный DRAFT. Не публиковать.
