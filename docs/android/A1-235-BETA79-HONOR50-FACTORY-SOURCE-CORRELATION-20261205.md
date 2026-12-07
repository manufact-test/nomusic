> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# A1-235 — BETA79 HONOR50 owner diagnostic → exact active factory correlation, 05.12.2026

## 1. Полученная диагностика BETA79

Файл владельца: `CELIKOM-A1-Diagnostics-1796455218042.txt` (HONOR 50, Android 13). Файл был приложен в текущем чате и полностью разобран; повторно запрашивать его не нужно.

Подтверждено:
- Host-linked ClassLoader работает: original publisher loader/API relations совпадают; прежний блокер видимости `CC2` больше не проявляется.
- CELIKOM owner resolve, подписанный MPEG и диапазон аудио валидны.
- Track→Album теперь доказан: `S02_TRACK_ALBUM_PROOF=EXACT_CHILD_FLOW_BIRTH`.
- Source batch S01–S07 проходит для одной selection; Child/descriptor/factory/first-open/album/instance refs совпадают, nested factory birth и open exact.

Не подтверждено:
- `GRANT_ADMITTED=NONE`
- `DECISION_ALTERNATE=NONE`
- `DATASOURCE_ARMED=NONE`
- `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`
- `CODEC_CONFIG_MPEG=NONE`
- `AUDIO_OWNER_PCM_TRIAL=IDLE`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=MISSING`
- `CURRENT_CREATOR_EXACT_TUPLE=MISSING`
- `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`

Renderer evidence: `ENGINE_HOLDER_TYPE1_STATE_NOT2=MANY`, `ENGINE_HOLDER_READ_RETURN_MINUS3=MANY`, `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY`, `PERIOD_ADAPTER_CHILD_STREAM_PRESENT=NONE`; no ready non-EOS buffer read (-4). Thus source opens/reads, but no proof that its samples reach the active original renderer/decoder.

Additional #120 evidence:
- Original child Factory was reported as `IR8_FACTORY_NOT_REACHABLE_FROM_OUTER` at child callback.
- The exact nested factory/source batch link is separately observed as `EXACT_BOUND`.
- The original PeriodID is captured at constructor birth but was not yet selected at the early factory observation; the current player UID differed and no live queue slot was attached.
- A later prepare observed setter-generation change.
- First open reported `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE`.

**Conclusion:** BETA79 fixed ClassLoader and proves Track→Album/Child lineage plus the source chain through first DataSource open. It does NOT prove the original #120 Child Factory is the same object as the nested Factory that actually created the opened DataSource, and it does NOT prove a ready renderer sample. No real alternate playback.

## 2. Read-only code change

Current code commit: `2eb43264ef23a70a81d6d1ce0dbf89e7f884c5e9`.

Added `StageBAudioEvidence.classifyMode0OriginalFactoryAtExactSourceOpen` and invoked it at the exact first DataSource open, only when the original creator/setter/source binding is already exact.

New diagnostic event:
- `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`

It compares, by Java object identity:
1. the original #120 Child's retained Factory;
2. the exact nested Factory recorded as the creator of this DataSource instance;
3. the same descriptor, Track/source tuple and current setter generation.

It emits only finite diagnostic statuses. It does not modify the source, install an alternate, change the host, or weaken any admission/identity guard. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains unchanged.

Added JVM regression coverage for both:
- Child Factory is the exact active nested Factory;
- Child Factory differs from the active nested Factory.

## 3. CI status for commit 2eb43264

- [Native renderer observer JVM regressions #47506366504](https://github.com/manufact-test/nomusic/actions/runs/47506366504) — **SUCCESS**.
- [A1 #170 read-only module compile #47506366467](https://github.com/manufact-test/nomusic/actions/runs/47506366467) — **SUCCESS**.
- [Clone-alone differential ARM13 #47506366419](https://github.com/manufact-test/nomusic/actions/runs/47506366419) — **SUCCESS** (differential only, not product/audio acceptance).
- [Main BETA79 publisher-first ARM13 #47506366566](https://github.com/manufact-test/nomusic/actions/runs/47506366566) — **SUCCESS**: JVM gate SUCCESS; no-suppression native Android 13 ARM64/ARMv7 publisher-first 75s test SUCCESS; cleanup SUCCESS.

BETA79 owner APK export steps were **SKIPPED** because the run was not explicitly opted in. No BETA79 APK was delivered by this run.

## 4. Next actions

1. Prepare BETA80 with the same persistent owner signer and unchanged #120 HOST0.
2. Include the exact Child Factory ↔ opened DataSource nested Factory identity event; keep every admission guard and `SOURCE_FIRST_BATCH_READ_ONLY=true`.
3. Run the full JVM + native ARM13 gate again. Only if it passes may the workflow export the owner-only APK as a private draft release on `main`.
4. Install BETA80 over BETA79 on HONOR 50; verify ordinary playback and test the exact target track. Keep it playing 20–30 seconds and export diagnostics while it is playing.
5. Inspect `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`, S08 and renderer state/read (-4). Do not call this audio acceptance.

If the new event reports:
- `MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY`: continue with selected PeriodID/current queue/generation and renderer activation.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`: trace the actual source Factory path; do not keep replacing an unrelated Ir8 Factory.
- `MODE0_FACTORY_SOURCE_CHILD_SETTER_EPOCH_REVOKED` or `CHILD_BIRTH_NOT_FOUND`: fix the exact current-generation Child/descriptor join; do not reuse stale births.

## 5. Guardrails

- Keep #120, HOST0, persistent owner signer and existing one-APK topology.
- Do not change main/backend/Windows/OTA/stable.
- Do not bypass publisher signatures or weaken Track/Album/Factory/PeriodID/queue checks.
- Do not enable `SOURCE_FIRST_BATCH_READ_ONLY`.
Архивное требование отдельного разрешения на тестовую APK отменено. Выпускать приватные DRAFT самостоятельно после CI, не менять подпись.
- No APK is considered accepted until the same original decoder receives the approved alternate and the owner confirms it on HONOR 50.
