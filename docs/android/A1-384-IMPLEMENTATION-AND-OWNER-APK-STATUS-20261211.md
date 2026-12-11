# A1-384 — implementation and owner-test status

Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Latest CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Branch/documentation HEAD before this status update:** `9b7dfdad38360553085bf24ac0fbf006fb1beb16`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Реализовано в коде

- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384: привязка FileInfo grant к точной metadata revision, native duplicate guards на границах Suggest/Upload, защита approved/pending от позднего NONE/error, Stop точной MediaSession, guarded Restore с source reprepare/retry и regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — при смене metadata revision grant прежней ревизии не переиспользуется: запускается новый Resolve для той же Track ID.
- `3768627767812a278d109e36bed2b25491ac5fec` — Start/Stop/Restore дополнительно привязаны к актуальному snapshot revision; устаревшая команда не отправляется.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — CI delivery-test assertion исправлен на фактическое имя A1-384 APK.

A1-381/A1-382 не переписывались и не откатывались. MAINLINE-1 и frozen audio baseline не менялись.

## Последние подтверждённые проверки

- A1 #170 read-only module compile #426: PASS, run `48873498085`, source `0a94e33...`.
- Account/diagnostic UI isolated #94: PASS, run `48873237504`.
- Native renderer observer JVM regressions #810: PASS, run `48873237513`.
- A1-384 owner-test workflow #1444: IN PROGRESS, run `48873498103`. JVM issuer/proxy contract job — PASS; ARM13 job `actual-2025-own-lspatch2-disposable-native-arm13` ещё выполнялся при последней проверке.
- x64 full private module compile #140: QUEUED, run `48873498498`.
- Предыдущий A1-384 workflow #1443 падал из-за устаревшего ожидания старого имени APK в тесте доставки. Исправление внесено в `0a94e33...`, после чего запущен #1444.
- Предыдущий clone-alone ARM13 differential #888 завершился failure на no-suppression fresh Android13 differential. ARM13 PASS не подтверждён.
- APK пока не экспортирована.

## Что осталось

1. Обновить статусы уже запущенных #1444 и #140; не создавать дублирующие workflow.
2. Если #1444 упадёт — посмотреть только конкретный failing step и устранить именно этот блокер. Не начинать широкую диагностику заново.
3. Дождаться полной x64-компиляции и подтвердить обязательные compile/DEX/source-safety/signer/UPDATE_EXISTING gates.
4. При ARM13 NO_GO допускается только уже предусмотренный pipeline owner-test exception, если его точные условия выполнены. Статус остаётся `NO_GO_MANUAL_OWNER_TEST`; никакого переименования в PASS и обхода обязательных проверок.
5. После прохождения допустимых gates сформировать одну приватную A1-384 UPDATE_EXISTING APK для HONOR 50 с SHA256, provenance, runtime-gate report и краткой инструкцией.

## Проверка владельцем

Пять шагов в `A1-384-HONOR50-OWNER-MANUAL-TEST-RU.txt` — только короткая первоначальная smoke-проверка, а не лимит времени или количества песен. Владелец вправе тестировать сколько угодно треков и сколько угодно времени, включая паузы, перемотку, смену песен, Stop, Restore, Start, уход из приложения и повторное подключение. Не ограничивать проверку пятью минутами или одним треком.

Не требовать повторного прогона всего альбома до передачи APK; не просить повторную диагностику, смену VPN/сети, удаление приложения или очистку данных. A1-378 не устанавливать.

**Не считать задачу завершённой, пока владелец не получил APK для установки поверх текущей версии.** Не выдавать очередной документ вместо сборки.
