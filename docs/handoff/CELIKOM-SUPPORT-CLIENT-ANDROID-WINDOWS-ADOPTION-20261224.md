# CELIKOM — Support client provenance adoption status

**Обновлено 25.12.2026.** Общий API и админка поддержки подготовлены ранее. Extension 0.4.117 уже передан владельцу.

## Android — DONE, included in CELIKOM 100.26

В \`android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/MobileActions.java\`, методе \`MobileActions.support\`, top-level поле \`client\` добавляется до ветки \`target != null\`:

\`\`\`java
j.put("client", new JSONObject().put("platform","android").put("version",AppVersion.NAME));
\`\`\`

Проверено в исходниках сборки 100.26 (source commit \`792b3264ed3d1fe8e7a14b59a46a444b5ed49bf7\`):
- Поле отправляется и для \`kind=general\`, и для \`kind=song\`.
- \`report.version == client.version == AppVersion.NAME\`.
- Существующие \`kind/message/request_key/report/SupportTrace\`, retries и NativeApi 8 KiB limit сохранены.
- \`android/native-companion/addon/TestMobileActions.java\` содержит проверки Android source для обоих видов обращения, равенства версий, request key и bounded diagnostics.
- Owner-signed 100.26 build [51679810878](https://github.com/manufact-test/nomusic/actions/runs/51679810878) и source/JVM [51679810909](https://github.com/manufact-test/nomusic/actions/runs/51679810909) завершились SUCCESS.

**Android-клиентская правка завершена.** Не повторять её и не менять shared API/admin ради неё. Отдельная live-проверка реального general/song обращения из установленной 100.26 в админке пока не подтверждена; её можно провести отдельно, если владелец захочет.

## Windows — PENDING, передать в Windows-чат

Для Windows общий API/админка уже подготовлены. Нужно добавить явный источник в двух запросах клиента; сервер повторно менять не нужно.

В \`windows-companion/w15/Celikom.Companion/CelikomApi.cs\`, в \`SendSupportAsync\` и \`SendSongSupportAsync\`, добавь в корень отправляемого JSON:

\`\`\`csharp
client = new { platform = "windows", version = AppUpdateManager.RunningVersion.ToString(3) }
\`\`\`

Для song \`report.version\` должен совпадать с \`client.version\`. Сохрани существующие general diagnostics и \`report.diagnostics.windows\`, \`kind/message/request_key/report\`, Bearer-авторизацию и ограничения. Повтор запроса должен использовать тот же \`request_key\` и тот же снимок тела, без дублирования обращений. Не отправляй пароли, коды, токены, URL аудио или сырые логи. Аудио, обновлятор и остальные функции не меняй ради этой задачи.

Добавь проверки обоих payload. Админка уже отображает приложение/версию/тип и различает одинаковые сообщения из разных приложений. Старые известные Windows-диагностики распознаются; неизвестные исторические источники не угадываются. Контракт: \`docs/api/SUPPORT-CLIENT-PROVENANCE.md\`. Выпуск Windows — по существующему согласованному процессу Windows-чата.
