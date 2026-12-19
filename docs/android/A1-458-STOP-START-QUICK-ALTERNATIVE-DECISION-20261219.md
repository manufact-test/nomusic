# A1-458 — Stop/Start: временно закрыть глубокий source-first аудит; быстрый обходной кандидат

19.12.2026. По прямому уточнению владельца: **Stop в GOLDEN 24025588 работает**, проблема только Start. Сроки не позволяют месяцы reverse engineering оригинального Exo/MediaPeriod. Исследование future-only source rebind A1-439/440/441 и стратегии №1–3 не начинать заново без новой конкретной улики.

## Поднятые старые результаты
- A1-368/385: guarded current-source reprepare/restore и MediaSession запрос не доказали new original FileInfo; old DTO/source нельзя считать очищенным.
- A1-438/439/440/441: при Stop исходные будущие FileInfo уже потреблены, signed grant после Start не вызывает refetch. Прямая цепочка до depth=4 безопасной операции не выявила (асинхронность остаётся неаттестованной).
- A1-P0 experimental, APK 24025589: current MediaSession reselect (REPREPARE_REQUESTED) — HONOR 50 owner audible FAIL.
- NativePcmAlternateDecoder/Mixer в golden: исторический эксперимент с ограниченной PCM 12-sec clip, не full-song toggle. Отдельный MediaPlayer/WebView/двое часов отвергнуты владельцем (ANDROID-NATIVE-YANDEX-RESTART-OWNER-OVERRIDE-2026-11-09).

## Единственный малозатратный обходной кандидат для проверки, НЕ доказанный фикс
Проверить существующей установленной APK (без новой сборки): Stop → Start, затем **полностью остановить процесс** приложения, повторно открыть его и запустить ранее не стоявший в очереди approved track. Если CELIKOM вновь звучит — возможно упираемся в in-memory original source/DTO; тогда оценить отдельный, явно разрешённый UX-вариант "Start → controlled process/session restart", с правильным восстановлением current track/queue и без потери данных. Сначала негативная проверка playback/queue/session preservation и повторного настоящего FileInfo. Нельзя считать Activity.recreate() полным сбросом player/service или обещать, что restart приложения гарантирует повторную загрузку (возможен disk cache).
Если после полного process restart нет новой подмены — отклонить эту ветку сразу; не выпускать серию APK/повторных reselect и не модифицировать GOLDEN runtime. В таком случае автоматически и прозрачно переключить уже потреблённый FileInfo без безопасной точки выбора пока НЕ доказано.

## Статус
Golden branch, signed owner ZIP и его два Library экземпляра защищены (A1-457). Новая рабочая ветка исключительно документальная. Никаких APK, Java/JS/HTTP/Android runtime изменений и акустических PASS данным документом не сделано. False NONE остаётся отдельной задачей A1-405.
