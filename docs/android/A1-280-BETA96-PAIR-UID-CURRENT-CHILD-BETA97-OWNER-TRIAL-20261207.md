**Правило экспорта (актуально с 07.12.2026):** для очередной приватной диагностической APK CELIKOM Android A1 не требуется спрашивать владельца о новом разрешении. Самостоятельно проводи CI и выпускай неопубликованный DRAFT при готовности; повторные попытки после сбоя CI допустимы. Проверка Android 13 ARM64/ARMv7, неизменная подпись владельца, \`UPDATE_EXISTING\` и запрет удаления данных обязательны. Публичная публикация, отправка в Chrome Web Store и изменение доступа к репозиторию — отдельные решения, к тестовым APK не относятся.

# A1-280 — BETA96 exact current Child identity; BETA97 guarded parent Pair UID remediation
Date: 2026-12-07

## Owner BETA96 live HONOR 50 diagnostics
Uploaded `CELIKOM-A1-Diagnostics-1796633040048.txt`: 2082 lines, 170551 bytes. BETA96 build `A1_BETA96_2010_OWNER_UID_CHILD_FIRST_OPEN_READONLY_NATIVE_EXO_TRIAL_20261207` active. Export quality WRITE_FAILURES_0_CONTEXT_BUFFERED_111_CONTEXT_MISSING_0_CONTEXT_PENDING_0_FILTERED_0.

Target SESSION_1 S01–S08 SAME_SELECTION, source exact Java refs across original Child/Factory/nested Factory/DataSource, setter generation SAME, current frame LATEST, count ONE conflict NO. First open spec WHOLE_START, UC2 URI_OFFSET_0_POSITION_0_LENGTH_524288. Original publisher open ORIGINAL_OPEN_RETURNED. Signed MPEG READY, grant admitted, DECISION_ALTERNATE=ONE, DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE, SOURCE_FIRST=NOT_CONNECTED.
**New breakthrough**: `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION=UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`. Real original source-bound factory UID is ABSENT from current parent Timeline, current publisher PlaybackInfo UID PRESENT, two original PeriodID ints SAME, and current publisher Timeline MediaItem is exactly the original source-bound Child Java object (`==`), not just title/string. Old period test remains `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`; audio blocked by `CURRENT_SOURCE_NOT_ATTESTED`. This is evidence of a source wrapper UID namespace mismatch, but NOT yet proof of the required parent/child UID mapping or a safe active period.

## BETA97 narrow, fail-closed mapping correction
A platform Exo concatenated Timeline can encode a current parent PeriodUID as `android.util.Pair` whose `second` is the factory-local child UID. BETA97 adds one new **exact positive alternate structural proof**, only if:
1. One original player/engine/current PlaybackInfo parent UID is present in current Timeline; factory local UID absent.
2. Runtime current UID is EXACT `android.util.Pair` (not any app-defined Pair), and its `second` chain (at most depth 4, no cycles, nonnull distinct parent components) contains **the exact original factory UID by Java reference**; no equals/hashCode/string comparisons.
3. The original source-bound PeriodID and current PlaybackInfo PeriodID have identical two integer fields; source/track/Album/edition-signing/owner grant and setter generation stable across foreign calls.
4. Existing BETA96 real publisher current Window MediaItem maps to exact original source-bound derived Child and nested factory/DataSource `SAME_REF`. `classifyMode0CurrentUidChildAtFirstOpen` rechecked, including epoch stability.
5. The existing first-open gate still requires the source-bound original preprepare period, original nested factory, exact Child/Factory source, unchanged epoch, unmodified `UC2` at URI offset=0, position=0, and currently approved owner grant. No new PCM, no fallback after commit, no mixing original and ALT, no second player, other tracks untouched.
6. The no-DataSource original period.prepare path NEVER accepts the Pair alternative. A platform Pair without exact nested child UID, another current MediaItem, other PeriodID ints, or changed source still fails original gate.

Added `SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR` for exactly the selected first-open source frame; new JVM test covers genuine nested Pair, wrong child, Next/current MediaItem change, index mismatch, wrong source, lack of DataSource. JVM test-only `android.util.Pair` stub is never packaged in APK.

Ранее описанный порядок отдельного согласования приватных диагностических APK отменён. Действует актуальное правило выше.

Related A1-279, A1-278, docs/android/NEXT-CHAT.md.

## Final BETA97 source CI and current delivery gate
- Source SHA `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`. GitHub Actions exact run [#47783861027](https://github.com/manufact-test/nomusic/actions/runs/47783861027) **COMPLETED SUCCESS on attempt 2**; `jvm-issuer-proxy-contract` SUCCESS and `actual-2025-own-lspatch2-disposable-native-arm13` SUCCESS with 75s publisher-first no-suppression. Code/native run success does not prove audible audio replacement.
- Attempt 1 Native ARM13 failed **before Android guest boot**, with `GUEST_EXITED_BEFORE_BOOT`, `guest_exit_code=129`, after two clean attempts; `issuer_apk_installed=false`. This was a guest/container environment blocker, not a compilation or code test failure. Reran **only failed workflow jobs** using GitHub, no new code commit; attempt 2 successfully booted and passed the native gate.
- Independent [NativeRenderer JVM #47783861044](https://github.com/manufact-test/nomusic/actions/runs/47783861044) SUCCESS, [Android #170 compile #47783860971](https://github.com/manufact-test/nomusic/actions/runs/47783860971) SUCCESS, [Track/Album static audit #47783861006](https://github.com/manufact-test/nomusic/actions/runs/47783861006) SUCCESS, [separate clone ARM13 differential #47783861051](https://github.com/manufact-test/nomusic/actions/runs/47783861051) SUCCESS. All pinned to same source SHA.
- Прежний порядок разовых согласований отменён; проверять CI и выпускать приватный DRAFT самостоятельно, сохраняя подпись и данные.
- After authorized private BETA97 export, install in place over BETA96 on HONOR 50 without clearing data, reproduce the selected approved song from byte zero, and inspect `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR`, `PUBLISHER_ITEM_GATE`, `ARM_GATE`, and `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ`. Only actual phone audio confirms success. If no pair, the branch safely remains ORIGINAL.
