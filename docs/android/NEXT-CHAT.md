# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Android code HEAD:** 44154108c0414c91e8c76d31eb5a715b903b8eb9  
**Documentation HEAD:** актуальный HEAD рабочей ветки после последнего docs-only коммита  
**Frozen audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN

## Прочитать только один документ

docs/android/A1-391-EXISTING-TRACK-ID-TO-VERSION-STATUS-BUTTONS-HANDOFF-20261213.md

Старые A1-388 / A1-389 / A1-390 и A1-386 документы — история. Не открывать их для повторного исследования. В A1-391 уже собраны нужные места кода, текущий дефект, точная связка и критерии.

## Что делать

1. Сразу выполнять A1-391. Не проводить новый аудит, не искать песню или ID, не придумывать архитектуру.
2. Использовать существующий NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi() и существующий FileInfo API hook. Не использовать MediaSession Snapshot.id в запросах/проверках, рассчитанных на publisher Track ID.
3. Подключить появление/смену уже существующего publisher ID к уже существующей refreshCustomerSongStatus(). Сейчас callback только повторно публикует UI-состояние.
4. Исправить ID в presence-запросе и grant cache checks, сохранив привязку к текущей snapshot revision, source generation и owner epoch.
5. Не менять готовый UI: NativeCurrentSong.State → publishSongState() → renderCurrentSong() уже управляет нижним статусом и двумя кнопками.
6. Добавить узкие тесты, собрать одну приватную owner APK и передать её владельцу.

## Что проверить владельцу

Только нижний статус и две кнопки на текущей песне:
- approved — обе кнопки скрыты;
- pending — обе кнопки скрыты;
- none — обе кнопки доступны по существующим правилам.

Не проверять и не менять аудио, Start, Stop, Original, аккаунт, диагностику и другие функции.

**Важно:** A1-390 была собрана, но не подтверждена владельцем. Не считать её завершённой и не просить повторно проверять старую APK. Цель следующего чата — конкретная правка связки и новая рабочая APK.

Не публиковать релиз. Сохранить прежнюю подпись, package identity и режим установки UPDATE_EXISTING. Не менять MAINLINE-1 и frozen audio baseline.
