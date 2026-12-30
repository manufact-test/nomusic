> **A1-585 FOLLOW-UP / HONOR 50 100.50 PARTIAL RUNTIME:** 28.12.2026 владелец прислал `CELIKOM-A1-Diagnostics-1798449894661.txt` и `Screenshot_20261228_122413.webp`. A1-584 успешно запустила exact GET/серверные статусы для rev3–8, но первая «Нахуй — Зануда» вернула недоступный статус и setter s1 не оставил source proof. При возвращении к ней rev8 exact `1944608` → GET → `PENDING` → WebView прошли. Есть diagnostic gap 499 событий. **100.50 runtime stability НЕ PASS.** Не повторять A1-583/584; новое [A1-585 ПОЛНОЕ ТЗ](./CELIKOM-A1-585-10050-FIRST-TRACK-TRANSITION-IDB-FORENSICS-AND-IMPLEMENTATION-TZ-20261228.md) определяет новый предмет работ. Никаких новых APK этим docs-only коммитом.

# CELIKOM — A1-584 / PRIVATE Android 100.50 (24025678) — HONOR 50 RUNTIME WAIT

**28.12.2026.** Репозиторий `manufact-test/nomusic`, `main`.

## Текущее состояние и происхождение версии

- **100.49 / 24025677 провалилась на HONOR 50** даже без VPN. В Suggest бесконечно отображалось «Проверяем статус существующей заявки…»; на известной «Нахуй — Зануда» тоже не показывалось корректное состояние. Скриншот `Screenshot_20261228_114529.webp`; исходная полная диагностика `CELIKOM-A1-Diagnostics-1798447535393.txt`.
- **100.50 / 24025678** приватная owner-signed **UPDATE_EXISTING** APK **фактически собрана**: исходный код `1bf9e499a47faf619903cdfe76702558e84cb09a`; фактический APK build commit `557182820c2927584930c278f23444dfc8d95f53`; [GitHub owner-only Actions 52262689695 — validate/build SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52262689695); приватный artifact **18035069717** (`celikom-a1-497-24025678-update-center-owner-test-private`).
- В artifact ровно один установочный `CELIKOM-A1-497-24025678-UPDATE-CENTER-OWNER-CANDIDATE.apk`; владельцу передан **один APK, без ZIP** под именем `CELIKOM-A1-584-10050-UPDATE_EXISTING.apk`. Размер **72 646 694 байта**, SHA-256 `f07b1d81aff91a607b8d43baef1ed022229e6e8da0d49873d9f45e09035917aa`, сверено с реальными bytes, `SHA256SUMS.txt`, `BUILD-PROVENANCE.json`. Package `pro.celikom.yandex.nativeclonelab`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`: независимо извлечён из APK v2/v3, совпадает с 100.49. `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.
- **HONOR 50 runtime 100.50 пока НЕ ПРОВЕРЕН**. Нет подтверждения, что статус теперь устойчиво работает при реальном слушании, с VPN, быстрой сменой треков и сменой аккаунта. Нет публичной Stable/OTA публикации. Public Stable остаётся 100.31 / 24025659.

## Доказанная причина 100.49 из реальной диагностики

`CELIKOM-A1-Diagnostics-1798447535393.txt`: 19 записей `A1_583_SOURCE_PROOF_CAPTURED` **включают 8 архивных повторов**, реальных уникальных захватов 11 (setter 2–12). При этом **0** `SESSION_JOIN_CONFIRMED`, **53** `IDB_PRESENCE_GET=SKIPPED / SOURCE_READY_SESSION_NOT_JOINED`, нет успешных статусных GET ID-B. `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM` и `A1_CURRENT_PERIOD_TRACK_ID_JOIN` подтверждали точный original Source ID-B, включая ID `1944608` для «Нахуй — Зануда». Однако статусный A1-583 код требовал `NativeCurrentSong.State.publisherTrackId`, который не появлялся из защищённого `FILEINFO_BIND / STRICT_JOIN_STALE`. Это искусственно блокировало все GET. **Не трогать защищённый ID-A/FILEINFO_BIND ради статуса.**

Отдельная ошибка: открытие Suggest в WebView локально устанавливает `contribution.refreshing=true`, а при `idb==null` в native не происходило обязательного уведомления WebView, если состояние UNKNOWN не изменилось. В результате надпись «Проверяем…» висела бесконечно, даже когда никакого GET не выполнялось.

## A1-584 — точные исходные исправления

1. **Только read-only GET статуса:** `NativeIdBStatusReadLatch.captureForStatus(...)` хранит уже доказанный исходным A1-513 callback оригинальный Source, selected MediaItem, owner/setter поколение и наблюдённый MediaSession snapshot/revision. `resolveCurrentStatusId(...)` позволяет GET по точному ID-B того же **живого original Source**. Поле `publisherTrackId` НЕ обязательно для GET, но его противоречивое известное значение запрещает join; title/artist, соседние source, числовой MediaSession ID или приблизительное совпадение не становятся ID-B.
2. **Безопасность переключения:** MediaSession revision применяется только как временной барьер, не как доказательство трекового ID. Запрещены join B к ещё отображаемой A, возврат A → B → A к старому B snapshot; `minimumSessionRevision` учитывает несколько быстрых A → B → C source generations даже если session ещё на A/B. Неверные, сменившие owner/epoch/account, setter, source значения fail-closed. Никаких новых POST/Upload разрешений.
3. **Завершение проверки:** `NativeCelikomBackgroundPresence` гарантированно вызывает `notifyListeners()` после отсутствующего ID-B GET, чтобы локальное `refreshing=true` в WebView сменилось на недоступный статус вместо вечного «Проверяем…». `NONE` не подставляется при непроверенном ID-B, отправка Suggest не разрешается по UNKNOWN.
4. **Тесты:** новые `NativeIdBStatusReadLatchTest` покрывают `publisherTrackId=null` при exact source, первую песню, metadata-first, A→B→A, A→B→C, переключения/выскакивание старых ответов, выбранный MediaItem, setter/owner conflicts. Отдельный JS тест покрывает обновление открытого Suggest после неудачной read-only проверки. Предыдущий JVM прогон **поймал реальный провал A→B→A** — исправлено до финального source PASS.

**Категорически не изменяли:** ID-A и `NativeCurrentSong`, `NativeWindowSongPresence`, ID-A action gates, Golden audio, ExoPlayer, Source/DataSource, PCM, FileInfo, аудиоподмену, защищённые A1-512/A1-513/A1-562/A1-571 POST/Upload, Backend/API/админку, Windows, Chrome, Floki и сайт, сертификаты и публичный OTA/Stable.

## Проверки

- [A1-563 полный source-only Android/Java/JVM/JS/Golden/ID-A — SUCCESS на code commit 1bf9e499a47faf619903cdfe76702558e84cb09a](https://github.com/manufact-test/nomusic/actions/runs/52261973500).
- [A1-562 независимый source/JVM — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52260988162).
- [Owner prebuild PASS на финальном коде](https://github.com/manufact-test/nomusic/actions/runs/52261973489).
- [Private owner APK build SUCCESS на build commit 557182820c2927584930c278f23444dfc8d95f53](https://github.com/manufact-test/nomusic/actions/runs/52262689695). `BUILD-PROVENANCE.json` подтверждает `native_runtime_tested=false`, `audio_tested=false` — это честное ограничение, а не повод объявлять проблему решённой.

## HONOR 50 — следующий этап

Установить 100.50 **поверх 100.49**, не удаляя приложение и не очищая данные. Без VPN проверить первую песню, «Нахуй — Зануда» (должен разрешиться точный ID-B `1944608`), другие песни, статусы `none/pending/reviewed`, возвращение A→B→A и серию быстрых A→B→C, не допуская чужого статуса и POST. Повторить с VPN, переключить VPN во время GET/воспроизведения, проверить отсутствие аудиорегрессий, паузу и возобновление, переключение аккаунта, устаревшие HTTP ответы. Сохранить **полный TXT** диагностики и скриншоты.

В TXT сравнить число `A1_583_SOURCE_PROOF_CAPTURED`, `SESSION_JOIN_CONFIRMED_SOURCE_REVISION`, `NEXT_SOURCE_AWAIT_SESSION_ADVANCE`, `IDB_PRESENCE_ID_RESOLVE READY`, `IDB_PRESENCE_GET STARTED/SKIPPED`, `IDB_PRESENCE_RESPONSE`, `IDB_PRESENCE_WEBVIEW_PAYLOAD`, ошибки и серверные статусы. Цель: стабильная проверка **всех текущих песен с доказанным exact ID-B** без неправильных заявок.

**НЕ объявлять runtime PASS до нового реального HONOR 50 TXT. НЕ выпускать публичные Stable/OTA.** Исходное [A1-583 техническое задание](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md) сохраняется как историческая постановка; A1-583 handoff ошибочно считал проблему не проявившейся и теперь помечен как FAILED RUNTIME.
