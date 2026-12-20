> **АРХИВ. A1-493 / 24025618 — NO-GO по проверке владельца.** Этот документ описывает прошлую попытку и **не является текущим ДЗ**. Следующему чату поручена **ОДНА ОБЪЕДИНЁННАЯ ЗАДАЧА из пунктов 1+2+3**: [вернуть «Мою волну», устранить торможение песен и исправить «Бонусы и друзья»](A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md). Другие задачи отложены.

# CELIKOM A1-493 — четыре задачи в одной owner-test APK (20.12.2026)

## Решение владельца
Состав A1-493: **(1) ускорение определения «Крылья (Другая версия)»; (2) холодная задержка первого аудиотрека — доказать причину и лечить только после доказательства; (3) «Бонусы и друзья» как расширение; (5) дополнительно очистить диагностику**. Фоновая активность/restart/pause (№4), Update Center (№6) и лицензии/public GitHub (№7) отложены. Один кандидат `24025618`, подписать тем же сертификатом, `UPDATE_EXISTING`, прямой файл APK, без смешивания с public rollout.

Защита: **GOLDEN A1-487 24025613** `f54cb32711ae50d95a9e7706f433f9d68b318bf5` не изменять. Последняя проверенная владельцем рабочая A1-491 `24025616` source `07544c3df993e0ed7f02bf7a690a422f62880fd7`. A1-492 `24025617` — кандидат, физические диагностики без доказанного полного owner GO. В A1-493 нельзя менять audio hook, cipher, decoder, FileInfo, Stop/Start helper, аккаунт, платежи и начисления.

## Подтверждённое A1-492 устройство / три owner diagnostics
Файлы `CELIKOM-A1-Diagnostics-1797779445976.txt` (cold/initial), `1797779491578.txt` (Stop), `1797779537621.txt` (Start). Для «Крылья (Другая версия)» наблюдалось: cold `2297 ms`, после Stop `516 ms`, после Start `539/532 ms`. Во всех случаях 24 strict metadata HTTP probes, статус `APPROVED`. Холодное воспроизведение аудио — отдельная причинная цепочка, **HTTP status duration не равна Play-to-heard-audio**. В предыдущем отчёте первые audio preparation `PREFETCH→AUDIOTRACK_PLAY` приблизительно 1.81 s vs 1.18 s после Start; exact Play-button timestamp неизвестен. Ошибка пользователя воспроизведена как разница по времени, но конкретная первопричина cold-start ещё не доказана.

### Дополнительный сравнительный анализ холодного аудио (из трёх owner diagnostic файлов)

Для единственного полного first-track correlation в каждом режиме в выгруженных MAINLINE_PLAYBACK_TRACE:

| От первой PREFETCH REQUESTED | Первый запуск (Start) | После повторного Start |
|---|---:|---:|
| RESOLVE APPROVED | 95 ms | 83 ms |
| DTO_PATCH APPLIED | 281 ms | 234 ms |
| CODEC_START | 884 ms | 707 ms |
| AUDIOTRACK_PLAY | 1809 ms | 1177 ms |
| CODEC_START→AUDIOTRACK_PLAY | 925 ms | 470 ms |

Это **ровно один полный correlation на каждом запуске**, статистической уверенности нет. Ускорение server status lookup не объясняет 632 ms разницу первого аудио pipeline. На этапе CODEC_START→PLAY наблюдался наибольший прирост, что совместимо с холодной инициализацией плеера/буферизацией/декодером, но **не доказывает первопричину**. Не путать `AUDIOTRACK_PLAY` Android callback с моментом начала слышимого звука и не утверждать подтверждённое Play-to-sound. Первый Stop mode относится к оригинальному аудиомаршруту и не подходит как warm comparison подмены.

## Реализовано в ветке A1-493 (не считать развёрнутым до реальной проверки)
- Backend: narrow `GET tracks/version-status-by-metadata-batch?service=yandex&candidates=<base64url>`; только авторизованные аккаунты, не playback grant. Батч — последовательность существующих *точных* metadata URL, ограничена 36 вариантами/5800 raw bytes. Первый raw exact ответ авторитетен; когда он not_indexed, все допустимые алиасы должны дать одну пару publisher ID + status. Конфликт → UNKNOWN/ambiguous, отсутствие → UNKNOWN/not_indexed, никакого ложного NONE. PHP tests SQLite.
- Android: `NativeWindowSongPresence.resolveMetadataBatched` делает **один** status-only HTTP запрос к Floki, не меняет аудио и publisher/permission checks. Пока Floki не развернут, HTTP 404 → старый безопасный bounded parallel fanout; отсутствие маршрута **не гарантирует ускорения**. `METADATA_FANOUT_SUMMARY` сохраняет HTTP probe count и duration.
- «Бонусы и друзья»: текст и данные выровнены с `extension/src/auth/benefits-popup.ts`; вывод `monthly_cap_percent` из существующего `GET rewards`, накопленные/доступные/перенесённые проценты; зарегистрированные друзья, честно указано, что бонусы за оплату друзей пока не доступны. Денежная/серверная логика rewards/referral полностью заморожена.
- Диагностика: компактирование повторяющихся `METRICA_API API_REPORT_EVENT/API_DEVICE_ID`, `REPORTER_CALL REPORTER_EVENT`, `OWN_RES_ROUTE LATE_ALREADY_CACHED` на этапе append; counters в export, сохраняются critical audio/status/crash/StopStart и timestamps.
- Холодный audio: сохраняется неизменным, пока исследование не подтвердит причину. Следующий owner экспорт собирает `MAINLINE_PLAYBACK_TRACE` `PREFETCH`, `RESOLVE`, `FILEINFO_GRANT`, `CODEC_START`, `AUDIOTRACK_PLAY`; сравнивать одинаковые условия cold vs warm. НЕ называть 1.81 s фактическим временем от нажатия Play.

## CRITICAL DEPENDENCY: actual Floki deployment
**Коммит в GitHub != развертывание production API**. Floki production `https://api.celikom.com/api/v1/` единственный каталог, Hostinger old Test.60 неактуален. Из подключённых инструментов в этом чате доступна GitHub source/build интеграция, но не подтверждённый Floki deployment. Нельзя деплоить новый PHP обработчик на старый Test.60 и выдавать это за production. До доступного Floki деплоя Android остаётся на fallback 24 probes; любой замер ускорения утверждать только после test HTTP на live API. Не менять production наугад.

## Owner QA после signed APK
1. Обновить поверх текущей версии; проверить Yandex audio первые 3-5 песен после **холодного** старта, аналогичный после Stop/Start; прежняя подмена и оригинал строго верны.
2. Обе «Крылья»: ID `50163052` / альбом «Мимими» / 4:32 и ID `50163063` / «Холодно» / 4:44, не смешивать. Метаданные/APPROVED/PENDING/NONE/UNKNOWN и HTTP_PROBES.
3. «Бонусы и друзья»: этот месяц, лимит, перенесённые бонусы, код, число друзей, нулевой аккаунт.
4. Экспорт owner diagnostics: `COMPACT_SUMMARY`, dropped и critical traces.
5. Владельческий GO/NO-GO только после реальных проверок на HONOR 50. Публичный релиз и Update Center не выполнять.

Контроль: все изменения журналировать в `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, хранить original immutable SHA/build owner cert/hash и полный diff/rollback относительно GOLDEN и A1-491. Не утверждать что 24025618 собрана, пока CI signing/verification не прошло.
