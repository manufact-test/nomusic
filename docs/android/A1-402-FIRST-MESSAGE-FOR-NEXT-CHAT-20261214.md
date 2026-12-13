# CELIKOM Android A1 — первое сообщение для следующего чата (A1-402, 14.12.2026)

Продолжаем CELIKOM Android A1. Это прямое продолжение разработки, не новый проект. Работаем ТОЛЬКО в существующей ветке, MAINLINE-1 и frozen audio не трогаем. Не ограничивайся отчётом или новой диагностикой: цель — довести две нерешённые задачи до работающего состояния, пройти настоящие проверки и передать мне ОДНУ подписанную UPDATE_EXISTING APK для HONOR 50. Промежуточных диагностических APK не надо.

**Репозиторий:** manufact-test/nomusic
**Ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112
**HEAD до документационных коммитов A1-402:** 5b67779d0ec179093635f97a30236ebaf60de66a
**Последний runtime application code commit:** 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
**Замороженная audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
После обновления документов HEAD будет новее: всегда сначала получай live branch ref и сравнивай коммиты.

### Сначала прочитать ОБЯЗАТЕЛЬНО
1. docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md — новая главная передача, доказательства, открытые вопросы, строгий план.
2. docs/android/A1-402-HONOR50-ACCEPTANCE-PLAN-RU-20261214.txt — ручной acceptance-план владельца для одной будущей APK.
3. docs/android/A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md — предыдущий полный handoff, исторические ограничения; старые CI статусы там устарели.
4. docs/android/A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md — исходное согласованное ТЗ.
5. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md — неустранённые production-boundary риски.
6. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md — реальное owner rejection, 9 FileInfo request / 1 binding и AccountManager prompts.
7. docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md — исторический не принятый A1-397.
8. docs/android/NEXT-CHAT.md — обновлённый индекс.
Для ранней Android-истории: docs/android/ANDROID-A1-METRICA-INIT-STATE-OBSERVER-20261112.md, ANDROID-A1-FIREBASE-PROVIDER-NAMESPACE-HANDOFF-20261113.md, ANDROID-A1-NATIVE-STARTUP-25X25-20261113.md, ANDROID-A1-OWNER-ONBOARDING-CRASH-TRIAGE-20261113.md, ANDROID-A1-NAV17-PASSPORT-PROVIDER-AUTHORITY-FIX-20261114.md и NEXT-CHAT-ANDROID-A1-METRICA-NOSUPPRESSION-ARM13-20261112.md.

### Что уже сделано (не откатывать без failing evidence)
**Android startup:** автоматический POST_NOTIFICATIONS request, вызываемый в onActivityResumed(), удалён узким коммитом 8bf7deacfbab089a590f76ef12f1995ba7c8546d. Нотификация публикуется только при заранее выданном разрешении. Парные native ARM13 проверки #49165088601, #49168239711, #49169235820 успешно прошли с 25/25, оригинальная Яндекс Музыка установлена первой и стабильна, клон жив, permanent owner signer в paired test подтверждён, FCK boundary PASS. #49173073481 clone-alone на ded7f040 — SUCCESS 25/25 с disposable signer, НЕ product acceptance. Старые #48630847986 и #48666419494 — реальные NO_GO; не путать с boot/compile failures. Доказан факт восстановления текущего gate, но прямое снятие системного Android/AccountManager prompt на HONOR 50 ещё НЕ доказано. Stage A NO_GO в отчётах относится к аудио, не называть его audio PASS.

**Song→UI:** сохранены f37774e, 8995ea8, c7a2fbf (metadata callback correlation, immutable ownerEpoch/stateSequence, owner guard). В 517147c9bbf8d9fcb7c472e23d9f50b75a89cf52 WebPanel переключён на сохранённый в NativeCurrentSong.State Publisher Track ID, который не пропадает при истечении 120-секундного TTL запроса FileInfo. 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae вводит требование точной identity для разблокировки кнопок. Однозначный current ID используется в существующем потоке, ambiguous prefetch НЕ привязывается к другой песне. Не выдумывай prefetchProven: production record() не передаёт точного признака next prefetch.

**Тесты:** 6ed7377 проходил JVM 190 NativeCurrentSong cases и paired native. a2924faa + ded7f040 добавили реальное исполнение embedded NATIVE_JS renderCurrentSong(), а не только статические asserts. 5b67779d0ec179093635f97a30236ebaf60de66a — новые проверки 12 A-B-A/Wave переключений с поздними callback, reopen panel, fresh process restart, Android 13 запрета auto permission и проверки granted-permission gate. На run #49174332336 JVM job 151272226605 SUCCESS: все 7 A1-397 suite tests и 190 NativeCurrentSong cases прошли. Это НЕ доказательство реального Android song playback.

### Что сейчас проверять первым
1. Получи live HEAD. Тестовый checkpoint до docs — 5b67779d; последний production runtime code — 43b6bd2. Сравни: после 43b6 только tests/docs, ни одной новой модификации audio или runtime.
2. Получи окончательные результаты workflows на 5b67779d: paired #49174332336; clone-alone #49174332196; x64 #49174332245; #170 compile #49174332256. Проверь каждый job/step, logs, 25/25, native gate verdict, signer и artifacts. Paired #49173073502 на ded7f040 уже SUCCESS: 25/25, permanent owner signer, FCK PASS, UPDATE_EXISTING (Stage A audio NOT PASS); старый x64 #49173073577 всё ещё перепроверь. #170 compile #49174332256 SUCCESS, но owner-update SKIPPED и это не full x64 compile. #49174332217 owner APK build-only SKIPPED — ожидаемо, APK НЕ СОБРАНА.
3. Если CI NO_GO/FAIL: сначала точный лог и bounded root cause. Никаких общих откатов, никаких снижения gate требований. Если инфраструктурная ошибка — отдели от runtime.
4. Проследи реальный production path: Yandex MediaSession → FileInfo proxy → rememberFileInfoRequestTrackId()/bindPendingFileInfoRequestTrackId() → NativeCurrentSong.State → NativeOwnerControlPlane → refreshCustomerSongStatus() → NativeCelikomWebPanel.publishSongState() → embedded NATIVE_JS renderCurrentSong(). Проверь, что title/artist, Publisher ID, ownerEpoch, revision, stateSequence, presence и кнопки относятся к одной текущей песне. Найди и исправь ТОЛЬКО реально подтверждённый разрыв; не создавай новый источник ID или polling.
5. Реальная негативная история: у владельца на HONOR 50 A1-397 не прошла — My Wave/наши песни давали противоречивые статусы после чередования и рестарта; также появлялись системные account-access окна. Исключение auto POST_NOTIFICATIONS НЕ доказывает исчезновение AccountManager prompt! Если prompt повторится — acceptance FAIL, без обхода Android security.

### Оставшиеся обязательные этапы до APK
- Закрыть все JVM/static/security contracts; получить x64 full private module compile PASS на текущем runtime source; standard original-first paired Android 13 native ARM13 25/25 PASS и отдельный clone-alone differential PASS, FCK hooks registered, signer provenance; без suppression/manual exception. Протоколировать отдельный Stage A audio NO_GO без вмешательства в frozen audio.
- Выполнить максимально доступную production-chain проверку без реального логина в CI. Без доказательства на песнях не объявлять song feature ACCEPTED.
- Когда весь технический preflight станет зелёным, один раз использовать существующий .github/workflows/android-a1-388-owner-build-only.yml для **ОДНОЙ** private owner APK. Не отправляй промежуточную диагностическую APK.
- Проверить APK: applicationId pro.celikom.yandex.nativeclonelab; permanent owner signing cert SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf (перепроверить против установленной версии); UPDATE_EXISTING, original-first coexistence, ABI, SHA-256, compiled source SHA и delivery receipt. Только приватный НЕОПУБЛИКОВАННЫЙ Draft Release, не product release; скачать назад и перепроверить checksum.
- Передай именно APK владельцу и инструкции. Реальную owner-приёмку HONOR 50 нельзя провести до установки этой APK: A→B→A, My Wave↔наша песня, 12+ переключений, reopen, full app restart, статусы/кнопки, отсутствие системных AccountManager запросов, отсутствие регрессии промокода и диагностики. После телефона дождаться явного owner PASS/FAIL; не объявлять его заранее.
- Не удалять приложение, данные или аккаунт, не просить непонятные permissions. Запрещены изменения MAINLINE-1/audio/Cipher/decoder/Start/Stop/Restore/backend, package/signer/Passport/Firebase/NAV17 без подтверждённой причины.

**Финальная цель:** закрыть обе задачи, весь технический CI PASS, одна подписанная UPDATE_EXISTING APK для HONOR 50 и честно отделённая последующая ручная приёмка. Не отвечай очередным общим отчётом вместо рабочего результата.
