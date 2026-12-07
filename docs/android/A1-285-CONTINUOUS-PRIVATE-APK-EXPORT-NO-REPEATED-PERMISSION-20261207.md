# CELIKOM Android A1 — постоянный рабочий порядок приватных тестовых APK
Дата: 07.12.2026. **Владелец прямо отменил все прежние требования отдельно спрашивать разрешение перед каждой новой тестовой сборкой, экспортом и повтором CI.**

Это распоряжение распространяется на все Android A1 handoff, чеклисты, README, старые A1-### и дальнейшие чаты. Если прежний документ требует нового «да» перед следующей приватной диагностической APK, такое требование **не действует**. Не отвлекать владельца формальными согласованиями, работать автономно.

После готовности точечного исправления: пройти JVM и Android #170 compile (по применимости), настоящий Native Android 13 ARM64/ARMv7, сохранить постоянную owner-подпись и `UPDATE_EXISTING` без переустановки и стирания данных; сформировать только **неопубликованный owner-only DRAFT Release** с provenance, SHA-256 и прямой ссылкой на APK после подтверждения выгрузки. При нестабильном CI самостоятельно диагностировать и повторять, без обхода fail-closed проверок и подмены их результата. Флаг `[export-beta-audio]` — исключительно внутренний технический триггер workflow, **не запрос на разрешение владельца**.

**Не меняется:** нельзя публиковать публичный релиз, отправлять Chrome Web Store на модерацию, менять статус репозитория, использовать новую подпись, обнулять пользовательские данные или утверждать реальную подмену звука без прослушивания HONOR 50 и диагностического TXT. Это отдельные действия, которых владелец не поручал. Рабочая архитектура #120/HOST0, A1-204, `SOURCE_FIRST_BATCH_READ_ONLY` и исходные защитные проверки сохраняются.

Текущая BETA100: JVM + настоящий native ARM13 SUCCESS, signed APK private unpublished DRAFT delivery SUCCESS [#47813957896](https://github.com/manufact-test/nomusic/actions/runs/47813957896), source `6c7ceb050c2af31b3f48900b4c742a31e658e7c7`, release ID `472236015`. Дальше только проба HONOR 50 с приватным диагностическим TXT: акустическая подмена не доказана. Новых вопросов об отдельном разрешении на тестовые APK не задавать.

## Последняя доставка — BETA104 (07.12.2026)

JVM #47834258519 PASS; Android #170 compile #47834258581 PASS; Native Android 13 ARM64/ARMv7 #47834258591 PASS; clone-alone differential #47834258544 PASS. Постоянная owner-подпись проверена. Экспорт workflow #47837038840 SUCCESS.

Приватный неопубликованный DRAFT release ID `472397879`: https://github.com/manufact-test/nomusic/releases/tag/untagged-f98bf2706a01e0e871a6
APK: https://github.com/manufact-test/nomusic/releases/download/untagged-f98bf2706a01e0e871a6/CELIKOM-A1-BETA104-HOST0-Y2025-HONOR50-20261207.apk
SHA-256: `4fa4616478ba075522bd674ee089ed85f60ab3c120bcaf997cda7a8e3335d45a`
Размер: 71,811,052 bytes. DRAFT оставлен неопубликованным. BETA104 диагностическая: METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO; акустическая подмена не подтверждена. Следующий шаг — UPDATE_EXISTING на HONOR 50, прослушивание и приватный TXT.

## Latest private delivery — BETA105 (2026-12-07)

- Source-code commit: `c4984c9e27fcc8be9fe941fb0753dd0d6c83583f`; export-trigger/current branch HEAD: `afb42a425b23dd8efb4b65ad219b8fcb8c575717`.
- GitHub Actions [#47847956784](https://github.com/manufact-test/nomusic/actions/runs/47847956784), attempt 1, COMPLETED SUCCESS: JVM descriptor/fail-closed checks PASS; scoped diagnostic module Gradle build PASS; native Android 13 ARM64/ARMv7 guest and publisher-first/clone-second 75s test PASS; persistent owner signer unchanged and verified.
- Runtime verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The build provenance states `acoustic_replacement_proven=false`; do not present this as audible replacement.
- Private owner-only DRAFT release ID `472472583`, `draft=true`, unpublished: https://github.com/manufact-test/nomusic/releases/tag/untagged-aeb6380c31087a2f89a2
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-aeb6380c31087a2f89a2/CELIKOM-A1-BETA105-HOST0-Y2025-HONOR50-20261207.apk
- SHA-256: `068f14413617055daa4e01b69c466fa52c50e844d5ef9b8a84f3164ce73190ff`; size 71,811,052 bytes; GitHub asset digest independently matches.
- Safe install: **UPDATE_EXISTING over BETA104**, same persistent owner signer; no uninstall/data wipe. Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt.

The only next step is owner-side HONOR 50 playback and a fresh private TXT. Do not start another build or claim acoustic success before that evidence.


## 2026-12-07 — BETA106 failure and BETA107 continuation

The owner tested the private APK whose source commit was BETA106, although the exported APK filename was incorrectly left at BETA105. The HONOR 50 diagnostic showed:

- `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE=EXACT_SUCCESSFUL_SETTER_ALBUM` before the original Child returned.
- The later Mode0 birth then reported `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` / `CHILD_MEDIAITEM_IDENTITY_MISSING`.
- ALT DataSource open/read activity was present, but the live Renderer still reported another source; acoustic replacement remained unproven.

BETA107 addresses only the identity lookup gap: inspect all currently-active nested coroutine resume frames, require a valid top frame on the exact same source, and accept exactly one weak MediaItem+wrapper+descriptor tuple. Duplicate active captures and cross-source/identity conflicts remain fail-closed. No new hooks and no source, issuer, queue, codec, PCM or AudioTrack admission changes. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains unchanged.

BETA107 private APK name is `CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk`; install mode remains `UPDATE_EXISTING` over BETA106. The export remains private and draft-only. No public release or audible-replacement claim.


## VERIFIED BETA107 PRIVATE OWNER APK — 2026-12-07

- Exact source/CI HEAD: `5de6aca7706fe5a1f349d28a1a4f0deb888c011a`.
- Main workflow [#47865653291](https://github.com/manufact-test/nomusic/actions/runs/47865653291), attempt 1: `completed/success`. JVM contract job PASS; native Android 13 ARM gate PASS; approved owner signing and private artifact delivery checked by gate. Separate JVM [#47864618829](https://github.com/manufact-test/nomusic/actions/runs/47864618829) PASS and Android #170 compile [#47864890480](https://github.com/manufact-test/nomusic/actions/runs/47864890480) PASS.
- Verified private unpublished GitHub DRAFT release ID `472590367`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-e8b36413bdb4ced11295
- Exact APK asset: https://github.com/manufact-test/nomusic/releases/download/untagged-e8b36413bdb4ced11295/CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk
- APK size: `71811052` bytes; release asset SHA-256: `0198e7fe6bebfbb180775e9a783eb9229f65cfa39cff3af940216073ee1cc8d8`.
- Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. No public release.
- Install **UPDATE_EXISTING** over BETA106 on HONOR 50: do not uninstall or clear app data. Play the exact target track; send a new *private* diagnostic TXT and listening result. Do not upload phone TXT to GitHub.
- CI/ARM success validates build/run only. **Acoustic replacement remains unproven**; existing safety/admission guards and `SOURCE_FIRST_BATCH_READ_ONLY=true` must remain.

## VERIFIED BETA108 private delivery — 2026-12-07

HONOR 50 BETA107 failed audible substitution; BETA108 records an exact original Child invocation proof across the unchanged Child return. Source/export commit `00ab75624d8e9075f3c79b3c0f8ecb5119be9e9a`; main Actions [#47875825550](https://github.com/manufact-test/nomusic/actions/runs/47875825550) SUCCESS (JVM/native Android13 ARM64/ARMv7, same owner signer). Renderer JVM [#47875562127](https://github.com/manufact-test/nomusic/actions/runs/47875562127) PASS and Android #170 compile [#47875562402](https://github.com/manufact-test/nomusic/actions/runs/47875562402) PASS. Private unpublished DRAFT release ID `472653686`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-bf58d1ce2d5f19a1196c

Owner APK: https://github.com/manufact-test/nomusic/releases/download/untagged-bf58d1ce2d5f19a1196c/CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk ; 71,811,052 bytes; SHA-256 `3245919fe93f00859624e9c6f246628959055a77b9fb1d0ab8a2729f13e92386`, verified against runner and release asset digest. Only four DRAFT assets; no public publication. UPDATE_EXISTING over BETA107. Native gate is NOT audible replacement proof; await private phone TXT before further change. See `A1-293-BETA107-HONOR50-BETA108-SAME-CHILD-CALL-PROOF-20261207.md`.
