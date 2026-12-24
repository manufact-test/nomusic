# CELIKOM — сообщения для Android и Windows: источник обращений
24 декабря2026. Общий API/админка установлены; расширение0.4.117 выдано владельцу.
В этой задаче исходники и сборки Android/Windows НЕ менялись.

## Android — скопировать в его чат

Для Android подготовлен и уже установлен общий API/админка поддержки. Нужно только добавить источник в клиенте; сервер повторно менять не нужно.

В android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/MobileActions.java, в MobileActions.support, добавь в корневой JSON поле client с platform="android" и version=AppVersion.NAME ДО ветки target!=null, чтобы оно уходило и при kind=general, и при kind=song:
j.put("client", new JSONObject().put("platform","android").put("version",AppVersion.NAME));

report.version для песни должен совпадать с client.version. Сохрани существующие kind/message/request_key/report/SupportTrace и ограничение NativeApi 8 KiB. При повторе запроса оставляй тот же request_key и тот же снимок тела; не создавай новое обращение из-за сетевого повтора. Не прикладывай пароли, коды, токены, URL аудио или сырые логи. Не меняй IDA/IDB, распознавание песен, аудио, авторизацию или обновлятор ради этой задачи.

Добавь проверку payload для обоих видов обращений. Сервер уже принимает Android-версии вида100.24, показывает Android/версию/тип в админке и не склеивает обращения разных приложений. Старые клиенты принимаются по-прежнему. Контракт: docs/api/SUPPORT-CLIENT-PROVENANCE.md в свежем main. Выпуск Android — по существующему согласованному процессу этого чата.

## Windows — скопировать в его чат

Для Windows подготовлен и уже установлен общий API/админка поддержки. Нужно добавить явный источник в двух запросах клиента; сервер повторно менять не нужно.

В windows-companion/w15/Celikom.Companion/CelikomApi.cs, в SendSupportAsync и SendSongSupportAsync, добавь в КОРЕНЬ отправляемого JSON:
client = new { platform = "windows", version = AppUpdateManager.RunningVersion.ToString(3) }

Для песни report.version должен совпадать с client.version. Сохрани существующие general diagnostics и report.diagnostics.windows, kind/message/request_key/report, Bearer-авторизацию и ограничения. Повтор запроса должен использовать тот же request_key и тот же снимок тела, без дублирования обращений. Не отправляй пароли, коды, токены, URL аудио или сырые логи. Аудио, обновлятор и остальные функции не меняй ради этой задачи.

Добавь проверки обоих payload. Админка уже отображает приложение/версию/тип и различает одинаковые сообщения из разных приложений. Старые известные Windows-диагностики также распознаются; неизвестные исторические источники не угадываются. Контракт: docs/api/SUPPORT-CLIENT-PROVENANCE.md в свежем main. Выпуск Windows — по существующему согласованному процессу этого чата.
