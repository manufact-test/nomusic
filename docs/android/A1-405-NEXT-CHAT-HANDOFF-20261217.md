# CELIKOM Android A1-405 — актуальное ДЗ следующему чату

> **Owner override (17.12.2026, current chat):** A1-405 is ONE general status-only task,
> not a one-song patch and not an audio/identity-collector project. Existing UI
> already has the displayed song. The immediate implementation broadens the
> existing exact metadata resolver for generic comma-separated artist-credit
> order (two/three unique nonempty credits) with strictly pinned title/album/
> duration, NFC/NFD and sequential unique-server-row validation. All existing
> My Wave fallback, stale and error gates remain. No guarantee for arbitrary
> renamed titles or four-plus artists without new authoritative catalogue data:
> these cases must not be misrepresented as solved. No audio/FileInfo/Cipher/
> source setter/renderer/MediaSession producer, JS UI, production API/DB changes.
> Older instructions below calling for *exactly one two-artist reverse* are
> superseded by this bounded generalized rule. No new APK before green test
> and Android source compile, and owner pass remains one batch.

**Дата:** 17.12.2026  
**Статус:** аудиоподмена ранее подтверждена владельцем на 24025560 и заморожена. APK 24025563 собрана; владелец сообщает, что сценарий отсутствующей песни в «Моей волне» и известная собственная песня работают правильно, но «Хлоп-Хлоп» ошибочно получает NONE и активные кнопки. Следующая работа — только status-only correction.  
**Repo:** https://github.com/manufact-test/nomusic  
**Единственная рабочая ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**HEAD перед этим обновлением документации:** `fd209de4e1c58af5db53aceb4415c612124c8c4a` — сверить live HEAD перед работой.  
**Последний status source commit:** `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.  
**Последний status contract test commit:** `1040df192d90030b2d333e5535ab4f074e8ceebd`.  
**История и регрессии:** [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md).  
**Owner evidence 24025562:** [A1-405-OWNER-24025562-TWO-CASE-EVIDENCE-20261217.md](A1-405-OWNER-24025562-TWO-CASE-EVIDENCE-20261217.md).

> Сначала прочитать это ДЗ, HISTORY ledger и owner evidence. Не выполнять старые инструкции из исторических handoff-файлов, если они расходятся с этим документом.

## 0. Главная задача

Исправить только неверное распознавание уже существующей записи каталога «Хлоп-Хлоп». Не переписывать поиск текущей песни: правильные title/artist уже приходят в окно CELIKOM. Не трогать аудиоподмену и всё, что уже работает.

## 1. Последний результат владельца после APK 24025563

По контексту это проверка выданной APK 24025563; сам скриншот не показывает build marker.

- Обычная песня без версии CELIKOM в «Моей волне»: показывает «Версия песни CELIKOM ещё не загружена», Suggest/Upload доступны — **правильно**.
- Известная собственная песня CELIKOM, найденная в «Моей волне» / «Наши песни»: версия распознаётся, кнопки закрыты — **правильно**.
- «Хлоп-Хлоп — Птаха, GUF»: показывает «Версия песни CELIKOM ещё не загружена», обе кнопки доступны — **НЕПРАВИЛЬНО**. У этой песни уже есть approved-запись в каталоге CELIKOM.

Пока не нажимать Suggest/Upload на «Хлоп-Хлоп»: при текущем ложном NONE действие может уйти с неверным ID и создать повторную заявку/загрузку.

Нового diagnostic TXT от 24025563 пока нет. Поэтому UI-результат подтверждён скриншотом и сообщением владельца, а точный внутренний HTTP trace именно этой попытки ещё не получен.

## 2. Доказанная причина на стороне metadata

Owner diagnostic APK 24025562, revision 5 / corr 36:
- title: «Хлоп-Хлоп» — совпадает;
- artist в Android: `Птаха, GUF`;
- artist в сохранённой read-only записи каталога: `GUF, Птаха`;
- album: «Город дорог» — совпадает;
- duration: 163360 ms — совпадает;
- audit: `K42498648_T1_A0_L1_D1_E0`;
- строгий metadata endpoint вернул `UNKNOWN / NOT_INDEXED`.

Это точное доказательство несовпадения порядка двух исполнителей, а не отсутствия альбома или длительности. Известная каталожная запись: service_track_id `42498648`, статус `approved`. См. owner evidence; raw TXT остаётся вне Git.

## 3. Что делает текущий код и почему 24025563 дал ложный NONE

В `NativeWindowSongPresence` текущий порядок такой:
1. exact source-bound Publisher Track ID, если он есть;
2. иначе строгий metadata resolver: исходный tuple, затем Unicode/whitespace NFC/NFD варианты;
3. только после `NOT_INDEXED` код берёт `NativeYandexTrackLink.trackId(songId)` из уже имеющегося MediaSession snapshot и делает exact `tracks/version-status?service=yandex&track_id=...`;
4. полученный `NONE` разрешает Suggest/Upload; `publisherForStatus()` передаёт этот fallback ID дальше в action path.

Это помогло обычной песне из «Моей волны», которой действительно нет в каталоге. Но на «Хлоп-Хлоп» metadata-поиск не нашёл запись из-за порядка артистов, а fallback вернул NONE. Следовательно, syntactically valid MediaSession track ID нельзя считать доказательством того, что metadata lookup не пропустил существующую approved-запись.

Текущие тесты не закрывают этот сценарий: тестируют NOT_INDEXED с неканоническим `media-session-...` ID, но не проверяют numeric current-song ID против существующей approved-каталожной записи. Это и есть пропущенная регрессия.

## 4. Предлагаемое минимальное исправление

Внести изменение только в status-only metadata resolver, до срабатывания текущего MediaSession-ID fallback:

- Сохранить все существующие попытки: исходные точные 4 поля, затем NFC/NFD и whitespace normalization.
- Если они все дали `NOT_INDEXED`, добавить **один** дополнительный точный запрос с обратным порядком ровно двух comma-separated artist components. Для контрольного случая: `Птаха, GUF` → `GUF, Птаха`.
- Менять только порядок двух компонентов artist. Сохранить исходные title, album и duration; регистр, пунктуацию и сами имена не менять.
- Запросить тот же `tracks/version-status-by-metadata`. Сервер и дальше обязан найти ровно одну строку по точным title/artist/album и duration ±1500 ms. Использовать только возвращённый сервером service_track_id.
- Если reverse-order запрос вернул уникальную запись 42498648 со статусом APPROVED — показать APPROVED и закрыть обе кнопки. До current-ID fallback дело не доходит.
- Если reverse-order запрос вернул NOT_INDEXED, оставить текущий fallback, чтобы не сломать рабочий сценарий обычной отсутствующей песни в «Моей волне».
- Если запрос ambiguous, дал конфликтующий ID/status, HTTP error или stale response — fail closed; не превращать это в NONE и не открывать CTA.
- Выполнять запросы последовательно, не запускать fan-out/параллельные пачки.

Это **не** возврат старого широкого эксперимента. Ранее удалённый вариант включал дополнительные перестановки/изменения регистра и искусственный локальный fixture. Его не восстанавливать. Сейчас есть реальный owner diagnostic, который доказывает конкретно один перевёрнутый порядок двух исполнителей. Никакого title-only, fuzzy matching, lowercasing, удаления album, ослабления duration или перебора произвольных permutations.

**Сервер/БД не менять.** Resolver должен использовать существующий exact endpoint и его unique-row guard.

## 5. Обязательные тесты до APK

1. **«Хлоп-Хлоп» regression:** первые строгие metadata варианты → NOT_INDEXED; reverse двух артистов → уникальный server result `track_id=42498648`, `approved`; итог APPROVED, `publisherForStatus` возвращает именно серверный ID, Suggest/Upload disabled; current-ID fallback не вызывается.
2. **Approved control «Как в 2010»:** прежний exact match остаётся APPROVED; никаких изменений поведения.
3. **My Wave missing track:** все metadata-варианты, включая reverse candidate, дают NOT_INDEXED; существующий current-ID fallback получает точный NONE; обе кнопки остаются enabled.
4. **Fail-closed:** ambiguous, конфликт двух catalogue IDs/statuses, HTTP 429/5xx, login error, stale callback, A→B→A и ownerEpoch не должны открывать кнопки.
5. **Scope:** reverse candidate добавляется только для ровно двух непустых компонентов, разделённых одной запятой. Не переставлять 3+ исполнителей и не менять регистр/имена.
6. HTTP → Java Presence → CTA → embedded JS integration, все сохранённые A1-392/393/396/397/privacy/owner-artifact tests и Android source compile.
7. Проверить protected diff относительно аудиоконтрольной точки: допустимы только status resolver, его тесты и нужные test/workflow/docs файлы. Никаких audio/FileInfo/Cipher/source setter/renderer/reselect/playback изменений.

Не использовать искусственный fixture как доказательство production-каталога. Если для теста нужен fixture, он подтверждает только логику resolver; реальный каталог должен быть подтверждён существующей read-only записью/ответом endpoint, без production writes.

## 6. Выпуск и owner acceptance

До полного зелёного набора тестов новую APK не собирать. После зелёных тестов и protected diff — максимум одна новая UPDATE_EXISTING APK поверх установленной 24025563. Никаких промежуточных diagnostic-only APK.

Один owner pass:
1. «Как в 2010» — APPROVED, обе кнопки disabled.
2. Обычная отсутствующая песня в «Моей волне» — NONE, обе кнопки enabled.
3. «Хлоп-Хлоп» — APPROVED, обе кнопки disabled.
4. Известная собственная песня из «Моей волны» / «Наши песни» — APPROVED, обе кнопки disabled.

После установки — одна диагностика, только если результат отличается или нужна проверка trace. Не просить повторять уже пройденные сценарии без причины.

## 7. Жёсткие запреты

- Не менять audio substitution, FileInfo prefetch/join, Cipher, source setter, renderer, MediaSession producer, grant cache, reselect, playback.
- Не менять A1-404 current-song UI/buttons.
- Не менять Account/Passport P0, package, signer, original Yandex Music, Windows/Chrome extension.
- Не менять production server/DB, платежи и релиз.
- Не делать whole-branch rollback, не переключаться на frozen audio baseline целиком, не создавать новую ветку/PR/merge/rebase/cherry-pick.
- Не очищать данные, не удалять приложение, не выходить из аккаунта.
- Raw owner diagnostics не коммитить в Git.

## 8. Проверенная база и артефакты

- Repo/branch указаны выше. Live HEAD и source diffs перепроверить.
- Audio owner-positive checkpoint: APK 24025560; это последняя явно зафиксированная версия с подтверждённой владельцем слышимой CELIKOM-подменой. Аудиокод заморожен.
- Status implementation: commit `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.
- Status contract tests: commit `1040df192d90030b2d333e5535ab4f074e8ceebd`.
- APK 24025563: build workflow [#50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896), artifact `17092189410`; package `pro.celikom.yandex.nativeclonelab`; SHA-256 `101961d91b1965d739239dc8026968586344a0e84030490a9d272244d31374c3`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Сравнение от 24025560 source checkpoint `167e17cd...` до status source `98fc50e...` показало изменения только в status-related Java, status tests/workflow и документации; audio source paths не менялись.
- Build 24025563 не проходил owner audio acceptance заново; не объявлять его новым audio PASS. Redroid runtime gate упал до установки из-за guest APEX/infra, APK build/provenance прошли.

**Главная мысль:** уже работающие сценарии сохранить. Исправить только один пропущенный вариант metadata matching — точный reverse порядка двух исполнителей — до существующего fallback, без нового детектора песни и без касания музыки.

## Implementation checkpoint — safe status-only catalogue matching (17.12.2026)

- Source commit: `30a3137857cbcb17109be1b22dea8d2d99dee6e0`.
- Integration-test expectation fix: `1cb263405498d104fd8a7f14851cbb38d4ca6277`.
- Generic, sequential exact resolver covers two or three distinct comma-separated
  artist credits in any order, with raw/NFC/NFD/whitespace variants. It preserves
  title, album, duration and original artist spelling/case; server remains
  authoritative and conflicts fail closed. No hardcoded track ID in production.
- Validated status/HTTP/Java/CTA/embedded-JS and retained regressions:
  [GitHub Actions 50012631402](https://github.com/manufact-test/nomusic/actions/runs/50012631402), SUCCESS.
- **Limit:** This is not a proof of universal matching for arbitrary renamed
  titles, aliases or artist strings without unambiguous exact catalogue evidence.
  Do not claim that all existing catalogue songs are covered; protect false NONE.
- Android source compile and single owner APK proceed only after green gating.

## Final owner APK 24025564 — one status-only update (17.12.2026)

- Build source commit: `833aa35583d81e4e4e683382c74763c2ca451594` (build trigger only after CI and Android source compile passed).
- Actions workflow [50013456404](https://github.com/manufact-test/nomusic/actions/runs/50013456404) — **SUCCESS**.
- Exactly one APK in Actions artifact `celikom-a1-405-honor50-apk` (ID `17095639272`).
- VersionCode `24025564`, package `pro.celikom.yandex.nativeclonelab`.
- SHA-256 APK `43f4fb4df581b41d3643d7136466f8aeb1a55d37442164104650b42dfe3414ef`; 72,019,948 bytes.
- Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` verified against installed signer.
- `UPDATE_EXISTING` over 24025563, no clearing, uninstall, sign-out, or new package.
- Build, signing, source tests, A1-405 status integration, A1-392/393/396/397 and privacy gates all passed.
- Actual HONOR 50 owner runtime pass **PENDING**. Not proof of audible audio acceptance for 24025564; owner-confirmed audio remains last at 24025560.
- The owner should check one batch: «Как в 2010» APPROVED; My Wave absent NONE; «Хлоп-Хлоп» APPROVED; known own song in My Wave APPROVED. One diagnostic only if the result differs.
- Generalized matching covers safely reversible comma-separated two/three artist credit order, not arbitrary renamed title/artist aliases; do not claim universal coverage until owner/catalogue evidence supports it.
- No production API/DB, audio, FileInfo, Cipher, source setter, renderer, MediaSession producer, JS UI, Account/Passport, payment/release changes.
