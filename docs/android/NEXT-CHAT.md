# CELIKOM Android A1 — NEXT CHAT

**Первое сообщение для следующего чата:**  
[A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)

**Единственное актуальное ДЗ:**  
[A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md)

**Полная история решений и регрессий:**  
[A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md)

## Текущее состояние — 17.12.2026

- Repo: manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Последний проверенный HEAD до обновления этих документов: `fd209de4e1c58af5db53aceb4415c612124c8c4a`; обязательно проверить live HEAD.
- Последний status source commit: `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.
- Status contract tests: `1040df192d90030b2d333e5535ab4f074e8ceebd`.
- APK 24025563 собрана успешно: workflow [#50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896), artifact 17092189410.
- Owner сообщает: отсутствующая песня в «Моей волне» — NONE/кнопки доступны (PASS); известная approved-песня CELIKOM — APPROVED/кнопки закрыты (PASS); «Хлоп-Хлоп — Птаха, GUF» — ложный NONE/кнопки доступны (FAIL).
- Для «Хлоп-Хлоп» diagnostic 24025562 доказал: Android artist `Птаха, GUF`, catalog artist `GUF, Птаха`; title/album/duration совпадают. Следующая работа — один exact lookup с обратным порядком ровно двух артистов до текущего ID fallback.
- Не удалять current-ID fallback целиком: он нужен для рабочего My Wave missing-song сценария. Не возвращать старый широкий permutation/case experiment и fake fixture.
- Последний явно подтверждённый владельцем слышимый audio PASS — 24025560. Аудиокод заморожен; 24025563 не проходила отдельное owner audio acceptance.

## Главные ограничения

Не менять audio/FileInfo/Cipher/source setter/renderer/MediaSession producer/grant cache/reselect/playback; A1-404 UI/buttons; Account/Passport P0; Windows/Chrome; original Yandex; production server/DB; payments/release. Не делать whole-branch rollback, новые ветки/PR, очистку данных или серию промежуточных APK. Raw owner TXT не коммитить.

**Главное:** исправить только точное сопоставление двух артистов в status-only metadata resolver, сохранив My Wave и все уже работающие сценарии. Не начинать новую диагностику и не собирать APK до полного тестового и compile gate.
