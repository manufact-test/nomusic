# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не повторять общую диагностику.

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний Android code HEAD:** `b1d3f7997556c9d3b05e43e748de8b531201faf4`  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Прочитать только один документ

**`docs/android/A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md`**

[Открыть полное ТЗ A1-396](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-metrica-init-state-observer-arm13-20261112/docs/android/A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md)

В документе:
- разобраны две полезные поведенческие точки A1-392 и A1-394/A1-395;
- указана верхнеуровневая цепочка MediaSession → существующий FileInfo publisher ID → revision → CELIKOM status;
- найдена конкретная несогласованность metadata callback sequence и playback-state/session sequence;
- отдельно описаны промокод (он прыгает) и уже исправленная кнопка «Сохранить диагностику» (её не трогать);
- зафиксированы системные account prompts после A1-395 и точные ограничения расследования;
- пошаговый план реализации, регрессионные тесты, ограничения и точный процесс сборки/передачи одной APK.

## Первое действие

1. Получить live HEAD рабочей ветки.
2. Убедиться, что последний Android code HEAD всё ещё `b1d3f7997556c9d3b05e43e748de8b531201faf4`; новые коммиты после него — docs/workflow/packaging, если не доказано обратное.
3. Следовать только A1-396 handoff. Старые A1-392/A1-394/A1-395 читать только по конкретной ссылке из нового документа, если нужно подтвердить деталь.
4. Сначала добавить поведенческие тесты на callback/metadata interleaving и A→B→A, затем исправлять код.

## Жёсткая граница

Работать только в уже существующей верхнеуровневой CELIKOM-интеграции. Не изменять внутренний патч оригинальной Яндекс Музыки, original player, аудиотракт, MAINLINE-1, Start, Stop, «Вернуть оригинал», сервер/backend, account type, signer, package identity и frozen baseline. Не добавлять detector, observer, player, polling, новый источник ID или запросы к Яндексу.

## Итог обязателен

Не заканчивать очередным анализом или передачей работы. Нужно исправить код, пройти обязательный CI и передать одну owner-test APK через существующий `.github/workflows/android-a1-388-owner-build-only.yml` в одном новом приватном GitHub Draft Release. Только UPDATE_EXISTING, без удаления приложения/очистки данных/выхода из аккаунта. Продуктовый релиз не публиковать.
