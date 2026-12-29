package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Android CELIKOM customer popup: EXACT extension markup + CSS copied from
 * extension/popup/popup.html and popup.css on 2026-12-10, with native event
 * adapter in place of chrome.runtime popup.ts. Native audio route untouched.
 * Local-only WebView: no network loads, no remote page, no credentials stored
 * in JS persistence. All real decisions remain on existing CELIKOM API.
 */
final class NativeCelikomWebPanel {
    interface Commands {
        void start();
        default void startFromOwnerTap() {start();} // direct UI only
        void stop();
        void restore();
        void exportDiagnostics();
        void refreshSongStatus();
        void forceRefreshSongStatus();
    }

    private static final String ORIGINAL_HTML = "<!doctype html>\n<html lang=\"ru\">\n  <head>\n    <meta charset=\"utf-8\">\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n    <title>CELIKOM</title>\n    <meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; font-src 'none'\">\n  </head>\n  <body>\n    <main>\n      <header>\n        <span class=\"mark\" aria-hidden=\"true\"></span>\n        <strong>CELIKOM</strong>\n        <span class=\"status\" data-status>Проверка…</span>\n        <button class=\"panel-close\" type=\"button\" data-action=\"close\" aria-label=\"Закрыть панель\">×</button>\n      </header>\n      <section class=\"incident-banner\" data-incident-banner hidden role=\"status\" aria-live=\"polite\" aria-atomic=\"true\">\n        <strong>Подмена временно приостановлена</strong>\n        <p>Интеграция с Яндекс Музыкой временно недоступна. Мы восстанавливаем её работу.</p>\n        <p>Время действующего доступа заморожено. Оригинальная музыка доступна.</p>\n      </section>\n      <div class=\"music-controls\" data-music-controls>\n      <div class=\"primary-actions\" aria-label=\"Управление CELIKOM\">\n        <button class=\"primary\" type=\"button\" data-action=\"start\">Старт</button>\n        <button type=\"button\" data-action=\"stop\">Стоп</button>\n      </div>\n      <p class=\"mode-note\" data-mode-note role=\"status\" aria-live=\"polite\" hidden></p>\n      <button class=\"wide add-track-action\" type=\"button\" data-action=\"add\" aria-expanded=\"false\" aria-controls=\"celikom-upload-panel\">Загрузить версию</button>\n      <section class=\"upload-panel\" id=\"celikom-upload-panel\" data-upload-panel hidden aria-label=\"Добавить версию\">\n        <strong>Загрузить версию</strong>\n        <p class=\"track\" data-upload-track-label>Определяем текущую песню…</p>\n        <div class=\"upload-result\" data-upload-result hidden role=\"status\" aria-live=\"polite\">\n          <strong data-upload-result-title>Отправлено на проверку</strong>\n          <p data-upload-result-note>Версия ожидает модерации.</p>\n        </div>\n        <form data-upload-form hidden novalidate>\n          <label class=\"stage\" for=\"upload-file\">Аудиофайл · MP3 или M4A (AAC) до&#160;30&#160;МиБ</label>\n          <input class=\"upload-file-native\" id=\"upload-file\" data-upload-file type=\"file\" accept=\".mp3,.m4a,audio/mpeg,audio/mp4,audio/x-m4a\" required>\n          <label class=\"upload-file-picker\" data-file-picker for=\"upload-file\">\n            <span class=\"upload-file-icon\" aria-hidden=\"true\">\n              <svg viewBox=\"0 0 24 24\" width=\"22\" height=\"22\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.8\" stroke-linecap=\"round\" stroke-linejoin=\"round\">\n                <path d=\"M12 16V4m0 0-4 4m4-4 4 4\"/>\n                <path d=\"M5 15v4a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-4\"/>\n              </svg>\n            </span>\n            <span class=\"upload-file-copy\">\n              <strong data-file-title>Выбрать MP3 или M4A</strong>\n              <span data-file-name>Нажмите, чтобы выбрать файл</span>\n            </span>\n          </label>\n        <p class=\"upload-duration-note\" data-upload-duration hidden role=\"status\" aria-live=\"polite\"></p>\n          <label class=\"upload-rights\"><input data-upload-rights type=\"checkbox\" required><span class=\"upload-rights-copy\">Подтверждаю права на этот аудиофайл.</span></label>\n          <div class=\"upload-transfer-slot\" data-upload-transfer-slot hidden aria-label=\"Ход загрузки\">\n            <progress data-upload-progress max=\"100\" value=\"0\" hidden aria-label=\"Загрузка\"></progress>\n          </div>\n          <button class=\"primary wide\" data-upload-submit type=\"submit\">Отправить на проверку</button>\n        </form>\n          <section class=\"celikom-confirm\" data-upload-confirm hidden role=\"alertdialog\" aria-labelledby=\"upload-confirm-title\" aria-modal=\"true\">\n            <strong id=\"upload-confirm-title\">Отменить загрузку?</strong>\n            <p>Передача файла остановится. Уже отправленные данные не получится продолжить с того же места.</p>\n            <div class=\"celikom-confirm-actions\">\n              <button class=\"quiet\" type=\"button\" data-upload-continue>Продолжить загрузку</button>\n              <button class=\"danger\" type=\"button\" data-upload-stop>Да, отменить</button>\n            </div>\n          </section>\n        <p class=\"upload-feedback\" data-upload-status role=\"status\" aria-live=\"polite\" hidden></p>\n      </section>\n      <button class=\"wide\" type=\"button\" data-action=\"suggest\" aria-expanded=\"false\" aria-controls=\"celikom-suggest-panel\">Предложить песню</button>\n      <section class=\"upload-panel\" id=\"celikom-suggest-panel\" data-suggest-panel hidden aria-label=\"Предложить песню\">\n        <strong>Предложить песню</strong>\n        <p class=\"version-status contribution-status\" data-contribution-suggest hidden role=\"status\" aria-live=\"polite\"></p>\n        <p class=\"track\" data-suggest-track>Укажите песню из Яндекс Музыки</p>\n\n        <div class=\"upload-result\" data-suggest-result hidden role=\"status\" aria-live=\"polite\"><strong data-suggest-result-title></strong><p data-suggest-result-note></p></div>\n        <div class=\"suggest-action-slot\" data-suggest-action-slot>\n          <button class=\"primary wide\" type=\"button\" data-suggest-submit>Отправить предложение</button>\n          <p class=\"upload-feedback\" data-suggest-note role=\"status\" aria-live=\"polite\" hidden></p>\n        </div>\n      </section>\n      </div>\n      <div class=\"music-details\" data-music-details>\n      <p class=\"access-status\" data-access-status role=\"status\" aria-live=\"polite\">&#160;</p>\n      <p class=\"track\" data-track>Запустите трек в Яндекс Музыке</p>\n      <p class=\"version-status\" data-version-status aria-live=\"polite\">Загрузка версии песни…</p>\n      </div>\n      <details class=\"account-panel\" data-auth-panel>\n        <summary data-auth-summary>Аккаунт</summary>\n        <div class=\"account-content\">\n          <form data-auth-form class=\"account-form\" novalidate>\n            <label for=\"auth-email\">Email</label>\n            <input id=\"auth-email\" data-auth-email type=\"email\" name=\"username\" inputmode=\"email\" maxlength=\"254\" autocomplete=\"username\" autocapitalize=\"off\" spellcheck=\"false\" aria-describedby=\"auth-email-helper\" required>\n            <button class=\"auth-email-suggestion\" data-auth-email-suggestion type=\"button\" id=\"auth-email-helper\" hidden aria-label=\"Подставить ранее использованный email\"></button>\n            <label for=\"auth-password\">Пароль</label>\n            <div class=\"auth-password-field\">\n              <input id=\"auth-password\" data-auth-password type=\"password\" minlength=\"12\" maxlength=\"128\" autocomplete=\"current-password\" required>\n              <button class=\"auth-eye\" data-auth-eye type=\"button\" aria-label=\"Показать пароль\" aria-pressed=\"false\" title=\"Показать пароль\">\n                <svg viewBox=\"0 0 24 24\" width=\"18\" height=\"18\" aria-hidden=\"true\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.7\" stroke-linecap=\"round\" stroke-linejoin=\"round\">\n                  <path d=\"M2 12s3.6-6 10-6 10 6 10 6-3.6 6-10 6S2 12 2 12Z\"/>\n                  <circle cx=\"12\" cy=\"12\" r=\"3\"/>\n                </svg>\n              </button>\n            </div>\n            <label data-auth-referral-field hidden>Код приглашения (необязательно)\n              <input data-auth-referral maxlength=\"32\" autocomplete=\"off\" spellcheck=\"false\">\n            </label>\n            <button class=\"primary wide\" data-auth-submit type=\"submit\">Войти</button>\n            <button class=\"quiet wide\" data-auth-mode type=\"button\">Создать аккаунт</button>\n            <button class=\"auth-link\" data-auth-forgot type=\"button\">Забыли пароль?</button>\n          </form>\n          <form data-auth-verify-form class=\"account-form\" novalidate hidden>\n            <p class=\"auth-caption\">Мы отправили на почту шестизначный код. Введите его, чтобы подтвердить адрес.</p>\n            <label for=\"auth-code\">Код из письма</label>\n            <input id=\"auth-code\" data-auth-code type=\"text\" inputmode=\"numeric\" pattern=\"[0-9]{6}\" maxlength=\"6\" autocomplete=\"one-time-code\" spellcheck=\"false\">\n            <button class=\"primary wide\" data-auth-confirm type=\"submit\">Подтвердить почту</button>\n            <button class=\"quiet wide\" data-auth-resend type=\"button\">Отправить код ещё раз</button>\n            <button class=\"auth-link\" data-auth-back type=\"button\">Вернуться ко входу</button>\n          </form>\n          <form data-auth-recovery-form class=\"account-form\" novalidate hidden>\n            <p class=\"auth-caption\">Мы отправим код для восстановления пароля, если email зарегистрирован.</p>\n            <label for=\"auth-recovery-email\">Email</label>\n            <input id=\"auth-recovery-email\" name=\"email\" data-auth-recovery-email type=\"email\" inputmode=\"email\" maxlength=\"254\" autocomplete=\"email\" autocapitalize=\"off\">\n            <button class=\"primary wide\" data-auth-recovery-request type=\"submit\">Получить код</button>\n            <button class=\"auth-link\" data-auth-recovery-back type=\"button\">Вернуться ко входу</button>\n          </form>\n          <form data-auth-new-password-form class=\"account-form\" novalidate hidden>\n            <p class=\"auth-caption\">Введите код из письма и новый пароль.</p>\n            <label for=\"auth-reset-code\">Код из письма</label>\n            <input id=\"auth-reset-code\" data-auth-reset-code type=\"text\" inputmode=\"numeric\" maxlength=\"6\" autocomplete=\"one-time-code\">\n            <label for=\"auth-reset-password\">Новый пароль</label>\n            <div class=\"auth-password-field\">\n              <input id=\"auth-reset-password\" data-auth-reset-password type=\"password\" minlength=\"12\" maxlength=\"128\" autocomplete=\"new-password\">\n              <button class=\"auth-eye\" data-auth-reset-eye type=\"button\" aria-label=\"Показать пароль\" aria-pressed=\"false\" title=\"Показать пароль\">\n                <svg viewBox=\"0 0 24 24\" width=\"18\" height=\"18\" aria-hidden=\"true\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.7\" stroke-linecap=\"round\" stroke-linejoin=\"round\">\n                  <path d=\"M2 12s3.6-6 10-6 10 6 10 6-3.6 6-10 6S2 12 2 12Z\"/>\n                  <circle cx=\"12\" cy=\"12\" r=\"3\"/>\n                </svg>\n              </button>\n            </div>\n            <button class=\"primary wide\" data-auth-reset-submit type=\"submit\">Изменить пароль</button>\n            <button class=\"auth-link\" data-auth-reset-back type=\"button\">Вернуться ко входу</button>\n          </form>\n          <div data-auth-signed class=\"account-signed\" hidden>\n            <details data-auth-promo-panel hidden><summary>Промокод</summary><form><label>Промокод<input type=\"text\" minlength=\"8\" maxlength=\"64\" autocomplete=\"off\" autocapitalize=\"characters\" required></label><button type=\"submit\">Активировать</button></form><p data-promo-note aria-live=\"polite\"></p></details>\n            <p class=\"account-identity\" data-auth-identity></p>\n            <details data-benefits-panel hidden>\n              <summary>Бонусы и друзья</summary>\n              <div class=\"benefits-content\">\n                <p data-benefits-rewards hidden></p>\n                <p data-benefits-friend-rewards hidden></p>\n                <p data-benefits-total hidden></p>\n                <p data-benefits-progress>Подписка и приглашения пока недоступны.</p>\n                <p class=\"referral-code\" data-benefits-code hidden></p>\n                <button class=\"quiet wide\" type=\"button\" data-benefits-create hidden>Создать код приглашения</button>\n                <button class=\"quiet wide\" type=\"button\" data-benefits-copy hidden>Скопировать код</button>\n                <button class=\"quiet wide\" type=\"button\" data-benefits-share hidden>Поделиться</button>\n                <p data-benefits-note role=\"status\" aria-live=\"polite\" hidden></p>\n              </div>\n            </details>\n            <button class=\"quiet wide\" type=\"button\" data-auth-logout>Выйти</button>\n          </div>\n          <p class=\"auth-feedback\" data-auth-note role=\"status\" aria-live=\"polite\" hidden></p>\n        <button type=\"button\" class=\"quiet wide\" data-auth-network-copy hidden>Скопировать диагностику</button>\n        </div>\n      </details>\n      <details data-support-panel>\n        <summary>Связь с поддержкой</summary>\n        <div class=\"support-content\">\n          <label for=\"support-kind\">Вид обращения</label>\n          <select id=\"support-kind\" data-support-kind><option value=\"general\">Обычное обращение · ответ по почте</option><option value=\"song\">Проблема с текущей песней</option></select>\n          <div data-support-song-fields hidden>\n            <p class=\"track\" data-support-track>Текущая песня будет приложена автоматически.</p>\n            <label for=\"support-category\">Что произошло?</label>\n            <select id=\"support-category\" data-support-category><option value=\"not_replacing\">Не включается версия CELIKOM</option><option value=\"wrong_version\">Играет неправильная версия</option><option value=\"audio_issue\">Звук обрывается или рассинхронизируется</option><option value=\"other\">Другая проблема</option></select>\n            <p class=\"stage\">Песня и техническая диагностика приложатся автоматически. Ответ по почте не требуется.</p>\n          </div>\n          <label for=\"support-description\" data-support-label>Опишите проблему</label>\n          <textarea id=\"support-description\" data-support-description maxlength=\"2000\" rows=\"4\"></textarea>\n          <button class=\"quiet wide\" type=\"button\" data-support-send>Отправить</button>\n          <p data-support-note role=\"status\" aria-live=\"polite\" hidden></p>\n        </div>\n      </details>\n      <div class=\"diagnostics-slot\"><button class=\"diagnostics\" type=\"button\" data-action=\"diagnostics\" hidden>Сохранить диагностику</button></div>\n    </main>\n    <script>/* Native CELIKOM event adapter injected by NativeCelikomWebPanel */</script>\n  </body>\n</html>\n";
    private static final String UPDATE_HTML = "<details class=\"account-panel\" data-update-panel><summary>Обновления</summary>\n<div class=\"support-content\">\n<p data-update-note role=\"status\" aria-live=\"polite\">Проверьте наличие новой версии CELIKOM.</p>\n<progress data-update-progress max=\"100\" value=\"0\" hidden aria-label=\"Загрузка обновления\"></progress>\n<button class=\"quiet wide\" type=\"button\" data-update-check>Проверить обновления</button>\n<button class=\"primary wide\" type=\"button\" data-update-download hidden>Скачать и установить</button>\n</div></details>\n</div></details>";
    private static final String UPDATE_JS = "(()=>{\n\"use strict\";\nconst section=document.querySelector('[data-update-panel]');\nif(!section)return;\nconst status=section.querySelector('[data-update-note]');\nconst button=section.querySelector('[data-update-check]');\nconst download=section.querySelector('[data-update-download]');\nconst progress=section.querySelector('[data-update-progress]');\nlet checked=false,available=false,timeoutId=null;\nconst clearWatchdog=()=>{if(timeoutId!==null){clearTimeout(timeoutId);timeoutId=null;}};\nconst post=(action,payload)=>{try{window.Celikom.post(action,JSON.stringify(payload||{}));}catch(_){clearWatchdog();button.disabled=false;status.textContent=\"Не удалось связаться с CELIKOM (U17).\";}};\nconst reset=()=>{\n checked=true;available=false;download.hidden=true;progress.hidden=true;\n status.textContent=\"Проверяем наличие обновлений…\";\n button.disabled=true;\n clearWatchdog();\n timeoutId=setTimeout(()=>{if(button.disabled){button.disabled=false;status.textContent=\"Нет ответа от проверки обновления. Попробуйте ещё раз (U16).\";}},28000);\n};\nbutton.addEventListener(\"click\",()=>{reset();post(\"update-check\");});\ndownload.addEventListener(\"click\",()=>{if(available)post(\"update-download\");});\nsection.addEventListener(\"toggle\",()=>{if(section.open&&!checked){reset();post(\"update-check\");}});\nconst previous=window.celikomNativeResult;\nwindow.celikomNativeResult=(name,data)=>{\n if(name!==\"update-state\"){if(typeof previous===\"function\")previous(name,data);return;}\n const state=data&&data.state||\"error\";\n if(state!==\"checking\")clearWatchdog();\n const code=Number(data&&data.code)||0;\n const percent=Math.max(0,Math.min(100,Number(data&&data.percent)||0));\n status.textContent=String(data&&data.message||\"Не удалось проверить обновления.\");\n if([\"available\",\"ready\",\"permission\"].includes(state))available=code>0;\n if(state===\"latest\"||state===\"error\")available=false;\n download.hidden=!available||![\"available\",\"ready\",\"permission\"].includes(state);\ndownload.textContent=state===\"ready\"?\"Установить обновление\":\"Скачать и установить\";\n button.disabled=[\"checking\",\"preparing\",\"downloading\",\"verifying\",\"installing\"].includes(state);\n   download.disabled=![\"available\",\"ready\",\"permission\"].includes(state);\n progress.hidden=state!==\"downloading\";\n progress.value=percent;\n};\n})();";
    private static final String EXTENSION_CSS = "*, *::before, *::after {\n  -webkit-tap-highlight-color: transparent !important;\n}\n\n:root {\n  color-scheme: dark;\n  font-family: Inter, ui-sans-serif, system-ui, sans-serif;\n  background: #0b1013;\n  color: #f4f7f8;\n}\n\nbody {\n  margin: 0;\n  min-width: 292px;\n}\n\nmain {\n  display: grid;\n  gap: 10px;\n  padding: 16px;\n}\n\nheader {\n  display: grid;\n  grid-template-columns: auto 1fr auto;\n  align-items: center;\n  gap: 8px;\n  margin-bottom: 4px;\n}\n\n.mark {\n  width: 10px;\n  height: 10px;\n  border-radius: 50%;\n  background: #858b8e;\n  box-shadow: none;\n}\n\n.status {\n  color: #8fa0a8;\n  font-size: 11px;\n}\n\n.status[data-active=\"true\"] {\n  color: #66e0bf;\n}\n\n.primary-actions {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 8px;\n}\n\nbutton {\n  min-height: 40px;\n  border: 1px solid #2a3439;\n  border-radius: 10px;\n  background: #141b1f;\n  color: inherit;\n  font: inherit;\n  cursor: pointer;\n}\n\nbutton.primary {\n  border-color: #66e0bf;\n  background: #66e0bf;\n  color: #07110e;\n  font-weight: 700;\n}\n\nbutton:disabled {\n  cursor: default;\n  opacity: 0.42;\n}\n\n.wide {\n  width: 100%;\n}\n\n.track {\n  min-height: 32px;\n  margin: 4px 2px 0;\n  color: #aab8be;\n  font-size: 12px;\n  line-height: 1.35;\n}\n\n.track[data-detected=\"true\"] {\n  color: #f4f7f8;\n}\n\n.diagnostics {\n  min-height: auto;\n  border: 0;\n  background: transparent;\n  color: #788991;\n  font-size: 11px;\n  text-align: left;\n}\n\n.stage {\n  margin: 2px 2px 0;\n  color: #788991;\n  font-size: 11px;\n  line-height: 1.45;\n}\n\n.upload-panel { border: 1px solid #2a3439; padding: 12px; border-radius: 10px; display: grid; gap: 9px; }\n.upload-panel form { display: grid; gap: 5px; }\n.upload-panel form[hidden] { display: none !important; }\n.upload-feedback { margin: 4px 0 0; font-size: 13px; line-height: 1.5; font-weight: 600; color: #f4f7f8; }\n.upload-feedback[data-kind=\"error\"] { color: #ffb1a8; }\n.upload-feedback[data-kind=\"checking\"] { color: #c5d2d7; }\n.upload-result { padding: 14px 12px; background: #123429; border: 1px solid #66e0bf; border-radius: 10px; color: #e5fff5; }\n.upload-result strong { display: block; font-size: 15px; line-height: 1.4; color: #8fffd2; }\n.upload-result p { margin: 6px 0 0; font-size: 12px; line-height: 1.55; color: #e5fff5; }\n.upload-panel button:disabled { opacity: 0.7; }\n.upload-rights { display: flex; gap: 8px; align-items: flex-start; font-size: 11px; line-height: 1.5; color: #aab8be; }\n.upload-rights input { width: auto; margin: 2px 0; }\n.upload-panel progress { width: 100%; height: 10px; accent-color: #66e0bf; }\n[hidden] { display: none !important; }\nsummary { cursor: pointer; color: #aab8be; font-size: 11px; padding: 8px 2px; }\ndetails[open] { display: grid; gap: 8px; }\ninput { box-sizing: border-box; width: 100%; margin: 6px 0; border: 1px solid #55666d; border-radius: 8px; padding: 10px; background: #141b1f; color: #f4f7f8; }\nbutton:focus-visible, input:focus-visible, summary:focus-visible {\n  outline: none;\n  border-color: #66e0bf;\n  box-shadow: inset 0 0 0 1px rgb(102 224 191 / 22%);\n}\nbutton:focus-visible { border-color: #66e0bf; }\n\n/* Stage 7: the popup never displays an unfinished form while awaiting the server. */\n.add-track-action { position: relative; transition: background-color .18s ease, border-color .18s ease; }\n.add-track-action[data-loading=\"true\"] { color: #d6fff3; border-color: #3e8779; cursor: wait; }\n.add-track-action[data-loading=\"true\"]::before {\n  content: \"\"; display: inline-block; vertical-align: -2px;\n  width: 11px; height: 11px; border: 2px solid #567a73;\n  border-top-color: #66e0bf; border-radius: 50%; margin-right: 8px;\n  animation: celikom-spin .75s linear infinite;\n}\n@keyframes celikom-spin { to { transform: rotate(360deg); } }\n\n.upload-panel {\n  overflow: hidden;\n  background: linear-gradient(160deg, #121c20, #0f1619);\n  border-color: #30474b;\n  will-change: auto;\n}\n.upload-panel > strong { font-size: 13px; line-height: 1.45; }\n.upload-panel > .stage { margin-bottom: 2px; }\n.upload-panel form { gap: 7px; }\n.upload-panel form > .stage { margin-top: 5px; color: #a0b0b7; font-size: 11px; }\n.upload-panel form > input:not([type=\"file\"]) { margin: 1px 0 5px; }\n.upload-panel .upload-feedback { color: #c7d8d8; margin: 2px 0; }\n.upload-panel .upload-feedback[hidden] { display: none !important; }\n.upload-result {\n  background: linear-gradient(135deg, #123b31 0%, #102a26 100%);\n  border-color: #4bbd9b;\n  padding: 16px 13px;\n}\n.upload-result strong { color: #8affcf; font-size: 15px; }\n.upload-result p { font-size: 12px; line-height: 1.6; color: #e3f7ed; }\n\n/* Keep the native file input fully functional, but visually replace its OS widget. */\n.upload-file-native {\n  position: absolute !important;\n  width: 1px !important; height: 1px !important;\n  padding: 0 !important; margin: 0 !important;\n  opacity: 0 !important; overflow: hidden !important;\n  border: 0 !important; clip-path: inset(50%);\n}\n.upload-file-picker {\n  display: flex; align-items: center; gap: 12px;\n  min-height: 78px;\n  padding: 12px 13px;\n  border: 1px dashed #52756e;\n  border-radius: 11px;\n  background: #101f21;\n  cursor: pointer;\n  transition: border-color .18s ease, background-color .18s ease, box-shadow .18s ease;\n}\n.upload-file-picker:hover,\n.upload-file-picker[data-dragging=\"true\"] {\n  border-color: #66e0bf;\n  background: #19302d;\n  box-shadow: inset 0 0 0 1px rgb(102 224 191 / 10%);\n}\n.upload-file-native:focus-visible + .upload-file-picker {\n  outline: none; border-color: #66e0bf; box-shadow: inset 0 0 0 1px rgb(102 224 191 / 20%);\n}\n.upload-file-picker[data-selected=\"true\"] {\n  border-style: solid; border-color: #54b99c;\n  background: #142e29;\n}\n.upload-file-icon {\n  display: grid; place-items: center; flex: 0 0 38px;\n  width: 38px; height: 38px; color: #78eac6;\n  background: #1c3b34; border-radius: 10px;\n}\n.upload-file-copy { display: grid; gap: 5px; min-width: 0; flex: 1; }\n.upload-file-copy strong { font-size: 13px; color: #f4f7f8; font-weight: 650; }\n.upload-file-copy [data-file-name] {\n  font-size: 11px; line-height: 1.4; color: #a8c4bf;\n  overflow-wrap: anywhere; max-height: 48px; overflow: hidden;\n}\n.upload-panel [data-upload-submit] { margin-top: 6px; min-height: 44px; }\n.upload-panel [data-upload-progress] { margin-top: 5px; }\n@media (prefers-reduced-motion: reduce) {\n  .add-track-action, .upload-file-picker { transition: none; }\n  .add-track-action[data-loading=\"true\"]::before { animation: none; }\n}\n\n/* Stage 9: compact accessible account panel, aligned to the existing popup grid. */\n.account-panel {\n  width: 100%;\n  box-sizing: border-box;\n  min-width: 0;\n  border: 1px solid #2a3439;\n  border-radius: 10px;\n  padding: 0 10px;\n  background: #0b1013;\n}\n.account-panel > summary {\n  min-height: 42px;\n  box-sizing: border-box;\n  display: flex;\n  align-items: center;\n  padding: 0 2px;\n  margin: 0;\n  color: #ffffff;\n  font-size: 12px;\n  font-weight: 600;\n  cursor: pointer;\n}\n.account-panel > summary:hover, .account-panel > summary:focus-visible { color: #ffffff; }\n.account-panel[open] { padding-bottom: 12px; }\n.account-content { display: grid; gap: 10px; min-width: 0; padding-top: 4px; }\n.account-form, .account-signed { display: grid; gap: 9px; min-width: 0; }\n.account-form[hidden], .account-signed[hidden] { display: none !important; }\n.account-form label { font-size: 11px; line-height: 1.3; color: #aab8be; }\n.account-form input {\n  min-width: 0;\n  width: 100%;\n  margin: -4px 0 2px;\n  box-sizing: border-box;\n  border: 1px solid #55666d;\n  border-radius: 9px;\n  background: #141b1f;\n  color: #f4f7f8;\n  min-height: 41px;\n}\n.account-form input:focus { border-color: #66e0bf; outline: 0; box-shadow: inset 0 0 0 1px rgb(102 224 191 / 12%); }\n.account-form input[aria-invalid=\"true\"] { border-color: #ff918b; }\n.account-form button.primary { margin-top: 3px; }\n.account-form .quiet, .account-signed .quiet { min-height: 38px; background: transparent; font-size: 12px; }\n.account-form button + button { margin-top: 3px; }\n.auth-password-field { position: relative; min-width: 0; }\n.auth-password-field input { margin: -4px 0 2px; padding-right: 46px; }\n.auth-password-field .auth-eye {\n  position: absolute;\n  top: 0;\n  right: 3px;\n  width: 38px;\n  height: 36px;\n  min-height: 36px;\n  border: 0;\n  border-radius: 8px;\n  background: transparent;\n  color: #afc7c6;\n  display: grid;\n  place-items: center;\n}\n.auth-password-field .auth-eye:focus-visible { outline: none; color: #66e0bf; background: #20342f; }\n.auth-password-field .auth-eye:hover { color: #66e0bf; }\n.auth-link {\n  min-height: 26px;\n  border: 0;\n  background: none;\n  color: #91c7b9;\n  font-size: 11px;\n  text-decoration: underline;\n  text-underline-offset: 2px;\n}\n.auth-link:focus-visible { box-shadow: none; text-decoration-color: #66e0bf; }\n.auth-caption { margin: 0 0 5px; font-size: 11px; line-height: 1.5; color: #bdcdd0; }\n.account-identity { margin: 0 0 4px; overflow-wrap: anywhere; font-size: 12px; color: #8fffd2; }\n.auth-feedback {\n  box-sizing: border-box;\n  margin: 2px 0 0;\n  border: 1px solid #44655f;\n  border-radius: 8px;\n  padding: 10px 11px;\n  font-size: 12px;\n  font-weight: 550;\n  line-height: 1.4;\n  background: #143329;\n  color: #b5f5d7;\n}\n.auth-feedback[data-kind=\"error\"] { background: #301c20; border-color: #8f4b50; color: #ffbdb7; }\n.auth-feedback[data-kind=\"loading\"] { background: #14272b; color: #c9e2df; border-color: #365a5c; }\n.account-panel .auth-feedback[hidden] { display: none !important; }\n\n/* Stage 9 final polish: prevent popup height oscillation between auth steps.\n   Scroll only inside the open auth content, never reflow the whole browser popup. */\n.account-panel[open]:not([data-auth-screen=\"signed\"]) .account-content {\n  height: auto;\n  min-height: 0;\n  max-height: 315px;\n  overflow-y: auto;\n  overflow-x: hidden;\n  overscroll-behavior: contain;\n  align-content: start;\n}\n.account-panel[open] .account-content {\n  scroll-behavior: auto;\n}\n.account-panel > summary { color: #fff; }\n.account-form .auth-email-suggestion {\n  width: 100%;\n  min-height: 32px;\n  margin: -3px 0 4px;\n  padding: 6px 10px;\n  border: 1px solid #3b5f5a;\n  border-radius: 8px;\n  text-align: left;\n  background: #172824;\n  color: #e2fff6;\n  font-size: 11px;\n  font-weight: 550;\n  overflow-wrap: anywhere;\n}\n.account-form .auth-email-suggestion:hover,\n.account-form .auth-email-suggestion:focus-visible {\n  border-color: #66e0bf;\n  background: #1b3430;\n  outline: none;\n}\n.account-form .auth-email-suggestion[hidden] { display: none !important; }\n.auth-password-field .auth-eye svg {\n  display: block;\n  flex-shrink: 0;\n  width: 18px;\n  height: 18px;\n}\n@media (prefers-reduced-motion: reduce) {\n  .account-panel, .account-form, .account-content { scroll-behavior: auto; transition: none; }\n}\n\n.access-status { margin: 10px 0; color: #bdcdd0; font-size: 11px; line-height: 1.4; }\n\n.version-status{margin:4px 0 12px;font-size:12px;line-height:1.45;color:var(--muted,#9cb9b2)}\n\n.referral-code { overflow-wrap: anywhere; user-select: text; font-family: monospace; }\n\n/* Reserve the access line while its background request completes. */\n.access-status { min-height: 31px; }\n.account-panel[open][data-auth-screen=\"signed\"] .account-content {\n  max-height: 220px; overflow-y: auto; overflow-x: hidden;\n  overscroll-behavior: contain; align-content: start;\n}\n.benefits-content { display: grid; gap: 8px; padding-top: 8px; font-size: 12px; line-height: 1.5; }\n.benefits-content p { margin: 0; }\n[data-benefits-panel][open] .benefits-content { animation: benefits-appear 160ms ease-out; }\n@keyframes benefits-appear { from { opacity: 0; } to { opacity: 1; } }\n@media (prefers-reduced-motion: reduce) { [data-benefits-panel][open] .benefits-content { animation: none; } }\n/* Chromium interpolates the expanded content height instead of snapping it. */\n@supports (interpolate-size: allow-keywords) {\n  [data-benefits-panel] { interpolate-size: allow-keywords; }\n  [data-benefits-panel]::details-content {\n    block-size: 0; overflow: clip;\n    transition: block-size 180ms ease-out, content-visibility 180ms;\n    transition-behavior: allow-discrete;\n  }\n  [data-benefits-panel][open]::details-content { block-size: auto; }\n}\n@media (prefers-reduced-motion: reduce) { [data-benefits-panel]::details-content { transition: none; } }\n\n/* Applicable status rows retain two lines; hidden song status takes no space. */\n.access-status { height: 32px; min-height: 32px; display: grid; align-content: center; }\n.version-status { height: 36px; min-height: 36px; display: grid; align-content: center; }\n\n/* A denied Start makes the required account action visible immediately. */\n.account-panel[data-auth-required=\"true\"] { border-color: #ff918b; }\n.account-panel[data-auth-required=\"true\"] > summary,\n.access-status[data-kind=\"error\"] { color: #ff918b; }\n\n.music-controls,.music-details{display:contents}\n.incident-banner{display:grid;gap:10px;padding:14px;border:2px solid #ff817a;border-radius:12px;background:#29191c;color:#ffe4e1}\n.incident-banner strong{font-size:14px;line-height:1.4}\n.incident-banner p{margin:0;font-size:12px;line-height:1.55}\n\n/* Match the gap on both sides of a visible inner scrollbar. */\n.account-panel[open] .account-content{box-sizing:border-box;padding-inline-end:0;scrollbar-width:thin;scrollbar-color:#45565f transparent}\n.account-panel[open] .account-content[data-scroll-overflow=\"true\"]{padding-inline-end:10px}\nhtml{scrollbar-width:thin;scrollbar-color:#45565f transparent}\n[data-auth-promo-panel]>summary{cursor:pointer;font-size:12px;line-height:1.5}\n[data-auth-promo-panel]>form{display:grid;gap:8px;margin-top:10px}\n[data-auth-promo-panel] label{display:grid;gap:6px;font-size:11px;line-height:1.4;color:#aab8be}\n[data-auth-promo-panel] input{width:100%;box-sizing:border-box;min-width:0}\n[data-auth-promo-panel] button{justify-self:start}\n[data-auth-promo-panel] [data-promo-note]{margin:8px 0 0;font-size:11px;line-height:1.5;overflow-wrap:anywhere}\n\n.support-content { display: grid; gap: 12px; padding-top: 12px; }\n.support-content p { margin: 0; line-height: 1.5; overflow-wrap: anywhere; }\n.support-content textarea { box-sizing: border-box; width: 100%; min-width: 0; resize: vertical; border: 1px solid #2a3439; border-radius: 10px; padding: 12px; color: inherit; background: #141b1f; font: inherit; }\n.support-content textarea:focus-visible { outline: 2px solid #66e0bf; outline-offset: 2px; }\n\n[data-support-note] { color: #66e0bf; font-size: 13px; }\n[data-support-note][hidden], [data-developer-controls][hidden] { display: none !important; }\n\n.support-content { display: grid; gap: 8px; }\n.support-content select { width: 100%; box-sizing: border-box; border: 1px solid #55666d; border-radius: 8px; padding: 10px; background: #141b1f; color: #f4f7f8; font: inherit; font-size: 12px; }\n.upload-duration-note { margin: 4px 0; padding: 10px; border: 1px solid #ad873f; border-radius: 8px; color: #ffe1a1; background: #30291b; font-size: 12px; line-height: 1.45; }\n.upload-duration-note[data-kind=\"ok\"] { color: #9ceacb; border-color: #387459; background: #142b22; }\n\n.upload-duration-note[data-kind=\"error\"]{background:#fff0ec;border:2px solid #d44832;color:#8c2417;font-weight:600;padding:12px;border-radius:12px}\n\n.mark[data-active=\"true\"]{background:#66e0bf;box-shadow:0 0 16px rgb(102 224 191 / 55%)}\n\n.upload-panel .upload-feedback[data-kind=\"error\"] {\n  color: #ffdad4; background: #321d20; border: 1px solid #a44d47;\n  border-radius: 12px; padding: 12px; overflow-wrap: anywhere;\n}\n.upload-panel .upload-feedback[data-kind=\"checking\"] {\n  color: #d5eee7; background: #152a28; border: 1px solid #305951;\n  border-radius: 10px; padding: 10px;\n}\n.upload-cancel { margin-top: 4px; border-color: #9b6464; color: #ffb8b2; }\n.celikom-confirm {\n  padding: 15px; border: 1px solid #a45c55; border-radius: 12px;\n  background: #231c20; box-shadow: 0 15px 32px rgb(0 0 0 / 22%);\n  display: grid; gap: 10px; color: #f4f7f8;\n}\n.celikom-confirm[hidden] { display: none !important; }\n.celikom-confirm strong { font-size: 15px; }\n.celikom-confirm p { margin: 0; color: #c9c4c7; font-size: 12px; line-height: 1.55; }\n.celikom-confirm-actions { display: flex; gap: 8px; flex-wrap: wrap; }\n.celikom-confirm-actions button { flex: 1 1 160px; }\n.celikom-confirm .danger { background: #572c31; color: #ffdcd7; border: 1px solid #b75d59; }\n.celikom-confirm .danger:hover { background: #693438; }\n@media (prefers-reduced-motion: reduce) { .celikom-confirm { transition: none; } }\n\n/* A single full-width primary action changes to Cancel only during upload.\n   The progress row collapses completely when no transfer is in progress. */\n.upload-panel [data-upload-submit][data-upload-mode=\"cancel\"] {\n  color: #fff2f0;\n  background: #ba3f45;\n  border-color: #db6266;\n  font-weight: 700;\n  opacity: 1;\n}\n.upload-panel [data-upload-submit][data-upload-mode=\"cancel\"]:hover {\n  background: #c74b51;\n  border-color: #ec7d81;\n}\n.upload-panel [data-upload-submit][data-upload-mode=\"cancel\"]:focus-visible {\n  outline: 2px solid #ffa1a3; outline-offset: 2px;\n}\n.upload-transfer-slot {\n  display: grid;\n  min-width: 0;\n  gap: 0;\n  padding: 0;\n  margin: 0;\n}\n.upload-transfer-slot[hidden] { display: none !important; }\n.upload-transfer-slot progress {\n  display: block;\n  width: 100%;\n  height: 9px;\n  margin: 2px 0 0;\n  accent-color: #66e0bf;\n}\n.upload-transfer-slot progress[hidden] { display: none !important; }\n.upload-panel [data-upload-status] { margin: 0; }\n.upload-panel [data-upload-status][data-kind=\"success\"] { color: #9ceacb; }\n@media (prefers-reduced-motion: reduce) {\n  .upload-panel [data-upload-submit] { transition: none; }\n}\n";
    private static final String SUGGESTION_CSS = "[data-contribution-suggest]{display:none!important}";
    private static final String MOBILE_CSS = "\n/* CELIKOM Android: same extension palette/components, touch-friendly overlay. */html{height:100%;width:100%;min-width:0!important;overflow-y:auto!important;overflow-x:hidden!important;overscroll-behavior:contain}\nbody{height:auto!important;min-height:100%;min-width:0!important;overflow:visible!important;-webkit-text-size-adjust:100%;background:#0b1013}\n.primary-actions{grid-template-columns:repeat(2,minmax(0,1fr))!important}\n.primary-actions>button{width:100%;min-width:0}\nmain{width:100%;box-sizing:border-box;min-width:0;padding:16px 16px 28px}\nheader{position:sticky;top:0;z-index:5;min-height:44px;background:#0b1013;padding:2px 0 10px}\nbutton,input,textarea,select{font-size:15px;touch-action:manipulation}\nbutton{min-height:44px}\ninput,textarea,select{font-size:16px!important}\n.panel-close{min-width:38px;min-height:38px;width:38px;padding:0;border:1px solid #2a3439;background:#141b1f;border-radius:12px;font-size:23px}\nheader{grid-template-columns:auto 1fr auto auto}\n.upload-panel input[type=text],.upload-panel input:not([type=file]){width:100%;box-sizing:border-box}\n.upload-panel label{display:block;color:#aab8be;font-size:12px}\n.account-panel{width:100%;max-width:none}\n[data-support-panel] .support-content{max-height:none}\n[data-auth-signed] details{margin:8px 0}\n.wide{min-height:44px}\n.celikom-native-note{border:1px solid #30474b;border-radius:10px;background:#111b20;color:#b9d1d1;padding:10px;font-size:12px;line-height:1.55}\n.upload-file-picker{display:flex;align-items:center;width:100%;box-sizing:border-box}\n.upload-file-native{pointer-events:none}\n[hidden]{display:none!important}\n\n/* Scoped HONOR/mobile parity: the popup controls and support form use extension typography. */\nbody{background:#0b1013}\nmain{border-radius:18px}\n.support-content{font-size:13px;line-height:1.5}\n.support-content label{display:block;font-size:12px!important;line-height:1.5;margin:6px 0}\n.support-content textarea{font:400 14px/1.5 Inter,system-ui,sans-serif!important;box-sizing:border-box;width:100%;padding:10px 12px;min-height:96px}\n.support-content button,.account-panel button{font-size:13px!important;line-height:1.35;padding:9px 12px}\n[data-auth-promo-panel] form{display:grid;gap:6px;align-items:start}\n[data-auth-promo-panel] form button{width:auto!important;min-height:36px!important;justify-self:start;border-radius:9px;font-size:13px!important;padding:7px 12px!important}\n[data-auth-promo-panel] form input{font-size:14px!important;min-height:38px;box-sizing:border-box;width:100%}\n.account-panel label{font-size:12px!important;line-height:1.45}\n.celikom-native-select{position:relative;width:100%;margin:4px 0 10px}\n.celikom-native-select-trigger{width:100%;text-align:left;min-height:42px!important;display:flex;align-items:center;justify-content:space-between;gap:10px;overflow-wrap:break-word;word-break:normal;white-space:normal;font:400 13px/1.4 Inter,system-ui,sans-serif!important;padding:10px 12px!important;border-radius:10px}\n.celikom-native-select-trigger::after{content:\"⌄\";color:#66e0bf;font-size:15px;flex-shrink:0}\n.celikom-native-select-options{display:grid;gap:5px;margin:6px 0 0;padding:6px;background:#111b20;border:1px solid #30474b;border-radius:10px}\n.celikom-native-select-options[hidden]{display:none!important}\n.celikom-native-select-option{width:100%;height:auto;min-height:40px!important;text-align:left;white-space:normal;font:400 13px/1.45 Inter,system-ui,sans-serif!important;padding:9px 11px!important;border-radius:8px}\n.celikom-native-select-option[aria-selected=\"true\"]{border-color:#66e0bf;color:#a8ffe5;background:#183029}\n[data-action=add]:disabled,[data-action=suggest]:disabled{opacity:.48;cursor:default}\n\n/* A1-367: mobile-only forms. Keep the desktop extension stylesheet intact. */\n.upload-panel label.upload-rights{display:flex!important;align-items:flex-start!important;gap:11px!important;flex-wrap:nowrap;color:#c6d6d4!important;font-size:13px!important;line-height:1.55!important;margin:10px 0 6px!important;padding:0!important;cursor:pointer}\n.upload-panel .upload-rights input[type=checkbox]{display:block!important;box-sizing:border-box!important;flex:0 0 20px!important;width:20px!important;height:20px!important;min-width:20px!important;margin:1px 0 0!important;padding:0!important;accent-color:#66e0bf}\n.upload-panel label.upload-file-picker{display:flex!important;flex-direction:row!important;align-items:center!important;gap:12px!important;box-sizing:border-box!important;width:100%!important;padding:13px!important;min-height:84px;border-radius:12px}\n.upload-file-picker .upload-file-icon{flex:0 0 38px;min-width:38px}\n.upload-file-picker .upload-file-copy{display:grid;min-width:0;gap:5px;text-align:left}\n.upload-file-picker .upload-file-copy strong{font-size:13px!important}\n.upload-panel{gap:10px;padding:14px;border-radius:12px}\n.upload-panel form{gap:10px}\n.upload-panel .track{min-height:0;margin:3px 0 5px}\n.upload-panel .stage{margin:0;line-height:1.5}\n.upload-panel input[type=checkbox]:focus-visible{outline:2px solid #66e0bf;outline-offset:3px}\n[data-suggest-submit][hidden],[data-upload-submit][hidden]{display:none!important}\n[data-action=restore]{border-color:#37675b;background:linear-gradient(120deg,#172e2b,#1b3331);color:#c3ffe8}\n[data-action=add],[data-action=suggest]{border-color:#395e56;background:linear-gradient(120deg,#172925,#1b322e);color:#c8fbed}\n[data-action=stop]{border-color:#35474b;background:#182328;color:#f4f7f8}\n[data-action=stop]:not(:disabled){border-color:#35474b;background:#182328;color:#f4f7f8}\n[data-action=stop]:disabled{background:#12191d;border-color:#263037;color:#809098;opacity:.65}\n[data-action=start]:disabled{opacity:.55}\n.upload-result{border-radius:11px;border-color:#66e0bf;background:linear-gradient(135deg,#113e31,#102c27)}\n.upload-result strong{color:#8effce}\n.diagnostics-slot{height:24px;min-height:24px;display:flex;align-items:center;overflow:hidden}\n.diagnostics-slot .diagnostics{height:24px;min-height:24px;padding:0}\n.access-status{height:31px;min-height:31px;max-height:31px;box-sizing:border-box;overflow:hidden;display:-webkit-box;-webkit-box-orient:vertical;-webkit-line-clamp:2}\n\n/* A1-437 next-track-only controls: explicit mode explanation; no false audible badge. */\n.mode-note{margin:0 2px 2px;color:#aab8be;font-size:12px;line-height:1.4;min-height:0}\n.mode-note[data-kind=\"error\"]{color:#ffb1a8}\n\n/* A1-443: readable Russian typography and natural mobile word wrapping.\n   Never force mid-word breaks just because a flex/grid child is narrow. */\nmain, main button, main label, main summary, main p, main strong, main span,\nmain .upload-panel, main .support-content, main .celikom-native-select-option {\n  min-width:0;\n  word-break:normal;\n  overflow-wrap:break-word;\n  -webkit-hyphens:auto;\n  hyphens:auto;\n  text-wrap:pretty;\n}\n.celikom-native-select-trigger,.celikom-native-select-option,\n.upload-result strong,.upload-result p,.upload-panel .stage,\n.support-content p,.upload-rights,.upload-file-copy {\n  word-break:normal!important;\n  overflow-wrap:break-word!important;\n  white-space:normal;\n  -webkit-hyphens:auto;\n  hyphens:auto;\n  line-height:1.55;\n}\n.celikom-native-select-trigger{line-height:1.5!important}\n.upload-panel .stage,.upload-result p{line-height:1.6!important}\n.upload-file-picker .upload-file-copy{min-width:0}\n.upload-panel,.support-content,.account-panel{min-width:0;max-width:100%;box-sizing:border-box}\n[data-suggest-note][hidden]{display:none!important}\n\n/* A1-480: mobile typography, without unwanted automatic Russian hyphens. */\n.upload-panel,.upload-panel p,.upload-panel label,.upload-panel span,\n.upload-panel strong,.upload-panel button {\n  word-break:normal!important;\n  overflow-wrap:normal!important;\n  -webkit-hyphens:none!important;\n  hyphens:none!important;\n}\n.upload-duration-note{white-space:normal;line-height:1.55!important}\n.upload-duration-note[data-kind=\"checking\"]{color:#c5d2d7;border-color:#506065;background:#1a2529}\n.upload-duration-note[data-kind=\"ok\"]{color:#9ceacb;border-color:#387459;background:#142b22}\n.upload-duration-note[data-kind=\"error\"]{color:#ffb1a8;border-color:#b75f55;background:#2c201e}\n.upload-panel .upload-transfer-slot[hidden],.upload-panel [data-upload-progress][hidden]{display:none!important}\n.upload-file-picker[data-selected=\"true\"]{border-color:#66e0bf;background:#153329}\n.upload-feedback[data-kind=\"error\"]{color:#ffb1a8!important}\n\n/* A1-481: only the chosen file name may break a long underscore chain. */\n.upload-panel [data-file-name]{display:block!important;min-width:0!important;max-height:none!important;overflow:visible!important;white-space:normal!important;overflow-wrap:anywhere!important;word-break:normal!important;-webkit-hyphens:none!important;hyphens:none!important}\n.upload-panel label.upload-rights{gap:7px!important}\n\n/* A1-486: full rights row; retain 13px font and full checkbox target. */\n.upload-panel form > label.upload-rights{grid-column:1/-1!important;width:100%!important;max-width:100%!important;min-width:0!important;justify-self:stretch!important;box-sizing:border-box!important;display:grid!important;grid-template-columns:20px minmax(0,1fr)!important;column-gap:7px!important;align-items:start!important;text-wrap:wrap!important}\n.upload-panel .upload-rights-copy{display:block!important;min-width:0!important;max-width:100%!important;white-space:normal!important;text-wrap:wrap!important;word-break:normal!important;overflow-wrap:normal!important;-webkit-hyphens:none!important;hyphens:none!important}\n.account-panel [data-benefits-panel]{display:block;min-width:0}\n.account-panel [data-benefits-panel][hidden]{display:none!important}\n.account-panel .benefits-content{display:grid;gap:8px;padding-top:8px;min-width:0}\n.account-panel .benefits-group{display:block;border:1px solid #304046;border-radius:9px;padding:8px 10px;min-width:0}\n.account-panel .benefits-group[open]{padding-bottom:10px}\n.account-panel .benefits-group>summary{cursor:pointer;font-size:13px;font-weight:600;line-height:1.45;color:#d9ece7}\n.account-panel .benefits-group>p{margin:8px 0 0;font-size:12px;line-height:1.5;white-space:pre-line;overflow-wrap:break-word}\n.account-panel .benefits-group button{margin-top:8px}\n\n/* A1-499: consistent compact vertical rhythm across all owner panels. */\nmain > details[open]{gap:4px!important}\nmain > details:not(.account-panel) > summary{padding:4px 2px!important}\nmain > details.account-panel[open]{padding-bottom:6px!important}\nmain > details.account-panel[open] > .support-content,\nmain > details.account-panel[open] > .account-content{padding-top:4px!important;gap:6px!important}\n[data-update-panel][open],\n[data-auth-panel][open],\n[data-support-panel][open],\n[data-auth-promo-panel][open],\n[data-benefits-panel][open]{gap:4px!important}\n[data-update-panel] > .support-content,\n[data-support-panel] > .support-content{padding-top:4px!important;gap:6px!important}\n[data-auth-panel] > .account-content{padding-top:2px!important;gap:4px!important}\n[data-auth-signed]{gap:4px!important}\n[data-auth-signed] details{margin:2px 0!important}\n[data-auth-promo-panel] > summary,\n[data-benefits-panel] > summary{padding:4px 2px!important}\n[data-auth-promo-panel] > form{margin-top:4px!important;gap:6px!important}\n[data-auth-promo-panel] > [data-promo-note]{margin-top:2px!important}\n[data-auth-panel][open] .benefits-content{padding-top:4px!important;gap:6px!important}\n[data-auth-panel][open] .benefits-group{padding:6px 8px!important}\n[data-update-panel] [data-update-note] {\n display:block!important;width:100%!important;max-width:none!important;min-width:0!important;\n box-sizing:border-box!important;justify-self:stretch!important;margin:0!important;\n white-space:normal!important;word-break:normal!important;overflow-wrap:normal!important;\n -webkit-hyphens:none!important;hyphens:none!important;text-wrap:wrap!important\n}\n[data-update-panel] > .support-content > [data-update-progress]{\n display:block!important;width:100%!important;max-width:none!important;min-width:0!important;\n height:10px!important;box-sizing:border-box!important;margin:0!important;padding:0!important;\n border:0!important;border-radius:999px!important;overflow:hidden!important;\n appearance:none!important;-webkit-appearance:none!important;accent-color:#66e0bf!important;\n background:#172a25!important;align-self:stretch!important\n}\n[data-update-panel] > .support-content > [data-update-progress]::-webkit-progress-bar{\n background:#172a25!important;border-radius:999px!important\n}\n[data-update-panel] > .support-content > [data-update-progress]::-webkit-progress-value{\n background:linear-gradient(90deg,#66e0bf 0%,#8fffd2 100%)!important;\n border-radius:999px!important;transition:width 180ms ease!important\n}\n[data-update-panel] > .support-content > [data-update-progress]::-moz-progress-bar{\n background:linear-gradient(90deg,#66e0bf 0%,#8fffd2 100%)!important;border-radius:999px!important\n}\n[data-update-panel] > .support-content > [data-update-progress][hidden]{display:none!important}\n.app-version{\n margin:0!important;padding:2px 0 0!important;color:#73878c!important;\n font-size:11px!important;line-height:1.4!important;letter-spacing:.02em!important;opacity:.9\n}\n\n.contribution-button-status{display:inline-block;margin-left:8px;font-size:11px;font-weight:600;opacity:.9;white-space:nowrap}\n.contribution-status{margin:4px 0 10px;font-size:12px;line-height:1.45;color:var(--muted,#9cb9b2)}\n[data-suggest-action-slot]{display:block}\n[data-suggest-action-slot] [data-suggest-submit]{min-height:44px}\n[data-suggest-action-slot] [data-suggest-note]{min-height:44px;margin:0;box-sizing:border-box;align-items:center}\n[data-suggest-action-slot] [data-suggest-note]:not([hidden]){display:flex}\n[data-suggest-action-slot] [hidden]{display:none!important}\n/* Upload moderation card: no redundant explanatory paragraph. */\n[data-upload-panel] [data-upload-result-note]{display:none!important}\n";
    private static final String NATIVE_JS = "(()=>{\n\"use strict\";\nconst q=(s)=>document.querySelector(s), qa=(s)=>[...document.querySelectorAll(s)];\nconst str=(el)=>el?el.value.trim():\"\";\nconst send=(name,data={})=>{try{window.Celikom.post(name,JSON.stringify(data));}catch(_){notice(\"Нет связи с приложением CELIKOM.\",\"error\");}};\nconst text=(selector,value)=>{const el=q(selector);if(el)el.textContent=String(value??\"\");};\nconst show=(selector,value)=>{const el=q(selector);if(el)el.hidden=!value;};\nconst note=(selector,value,kind=\"info\")=>{const el=q(selector);if(!el)return;el.textContent=value;el.hidden=!value;el.dataset.kind=kind;};\nconst notice=(message,kind=\"info\")=>note(\"[data-access-status]\",message,kind);\nlet signed=false, enabled=false, authScreen=\"login\", identity=\"\", chosen=false, uploading=false, checkingFile=false, verifyEmail=\"\", recoveryEmail=\"\", pendingVerifyPassword=\"\", referralsAvailable=false;\nlet adminRoleVerified=false;\nfunction renderAdminRole(reason){\n const button=q(\"[data-action=diagnostics]\");if(!button)return;\n const visible=signed&&adminRoleVerified;\n if(button.hidden===!visible)return;\n show(\"[data-action=diagnostics]\",visible);\n send(\"admin-ui\",{visible,reason});\n}\n\nfunction setUploadProgress(visible,percent=0){\n const slot=q(\"[data-upload-transfer-slot]\"),bar=q(\"[data-upload-progress]\");\n if(slot)slot.hidden=!visible;\n if(bar){bar.hidden=!visible;bar.value=Math.max(0,Math.min(100,Number(percent)||0));}\n}\nfunction updateUploadSubmit(){\n const submit=q(\"[data-upload-submit]\");\n if(submit)submit.disabled=!chosen||checkingFile||uploading\n  ||!q(\"[data-upload-rights]\")?.checked\n  ||currentSongState.versionStatus!==\"none\"||!currentSongState.canUpload;\n}\nlet currentSongState={hasTrack:false,id:\"\",trackId:\"\",revision:0,ownerEpoch:0,stateSequence:0,publisherTrackIdOwnerEpoch:-1,title:\"\",artist:\"\",duration:\"\",signed:false,versionStatus:\"unknown\",statusIdentityVerified:false,connectionStatus:\"original\",playbackStatus:\"unknown\",connectionLabel:\"Отключено\",versionLabel:\"\",suggestionReceiptStatus:\"\",canSuggest:false,canUpload:false};\nlet pendingNotificationUpload=false, pendingNotificationSuggest=false;\n// Exact-session proof: allow opening a pending card AFTER server upload acceptance.\nlet uploadingIdentity=\"\", acceptedUploadIdentity=\"\";\nlet suggestionSubmitting=false, suggestionStage=\"\", suggestionFailure=\"\";\nlet suggestionRequestIdentity=\"\", suggestionRequestToken=\"\", suggestionSubmittedIdentity=\"\", suggestionResultStatus=\"\", suggestionSubmittedVerifiedSerial=0;\nlet suggestionRequestSerial=0;\nlet suggestionReadIdentity=\"\", suggestionReadBaseline=0;\nlet suggestionPrimeKey=\"\", suggestionReuseValidUntil=0;\nlet suggestionWatchdog=null;\nfunction clearSuggestionWatchdog(){\n if(suggestionWatchdog!==null){clearTimeout(suggestionWatchdog);suggestionWatchdog=null;}\n}\nfunction failSuggestionWithoutCallback(token,identity){\n if(!suggestionSubmitting||token!==suggestionRequestToken\n    ||identity!==suggestionRequestIdentity)return;\n clearSuggestionWatchdog();\n suggestionSubmitting=false;suggestionStage=\"\";\n suggestionRequestToken=\"\";suggestionRequestIdentity=\"\";\n suggestionFailure=\"Нет ответа на отправку. Проверяем статус заявки — попробуйте ещё раз.\";\n suggestionReadIdentity=suggestionReadKey();\n suggestionReadBaseline=Number(currentSongState.contribution?.verifiedSerial)||0;\n renderCurrentSong(currentSongState);\n send(\"suggest-presence\");\n}\nconst suggestionIdentity=()=>[currentSongState.id,currentSongState.trackId,currentSongState.revision,currentSongState.ownerEpoch].join(\"|\");\nconst suggestionReadKey=()=>suggestionIdentity()+\"|\"+(currentSongState.contribution?.accountKey||\"\");\nconst suggestionFreshForSubmit=state=>suggestionReadIdentity===suggestionReadKey()\n &&Number(state.contribution?.verifiedSerial)>suggestionReadBaseline\n &&(suggestionReuseValidUntil===0||Date.now()<suggestionReuseValidUntil)\n &&suggestionServerStateAllowsSubmit(state);\nfunction suggestionServerStateAllowsSubmit(state){\n const contribution=state&&state.contribution||{};\n return contribution.available===true\n  &&contribution.refreshing!==true\n  &&Number(contribution.revision)===Number(state.revision)\n  &&Number(contribution.ownerEpoch)===Number(state.ownerEpoch)\n  &&contribution.requestStatus===\"none\"\n  &&contribution.audioStatus===\"none\";\n}\n// Pre-validate one already verified GET while the Suggest form is closed.\nfunction primeSuggestionRead(){\n if(!q(\"[data-suggest-panel]\").hidden)return;\n const serial=Number(currentSongState.contribution?.verifiedSerial)||0;\n if(!serial||!currentSongState.hasTrack||currentSongState.signed!==true\n     ||currentSongState.versionStatus!==\"none\"\n     ||currentSongState.canSuggest!==true\n     ||!currentSongState.trackId\n     ||Number(currentSongState.publisherTrackIdOwnerEpoch)!==Number(currentSongState.ownerEpoch)\n     ||!suggestionServerStateAllowsSubmit(currentSongState))return;\n const key=suggestionReadKey()+\"|\"+serial;\n if(key===suggestionPrimeKey||suggestionFreshForSubmit(currentSongState))return;\n suggestionPrimeKey=key;\n send(\"suggest-presence\",{prime:true,requestIdentity:suggestionIdentity(),\n  verifiedSerial:serial});\n}\nfunction checkSuggestionRequest(){\n suggestionFailure=\"\";\n note(\"[data-suggest-note]\",\"\");\n if(suggestionReuseValidUntil>Date.now()\n     &&suggestionFreshForSubmit(currentSongState)){\n  renderCurrentSong(currentSongState);\n  return;\n }\n suggestionReadIdentity=suggestionReadKey();\n const serial=Number(currentSongState.contribution?.verifiedSerial)||0;\n suggestionReadBaseline=Number(currentSongState.contribution?.verifiedSerial)||0;\n suggestionReuseValidUntil=0;\n renderCurrentSong(currentSongState);\n // Native still verifies the exact current ID-B/account/owner/60s gate.\n send(\"suggest-presence\",{requestIdentity:suggestionIdentity(),\n  verifiedSerial:suggestionServerStateAllowsSubmit(currentSongState)?serial:0});\n}\nlet pendingModeIntent=null;\n// This status describes a grant MODE for future FileInfo, never a proof of\n// the currently heard source. Never stop/reseek the Yandex player from UI.\nlet modeFeedback=\"\";\nlet modeFeedbackKind=\"info\";\n// Start acknowledgement only follows native owner activation. A Stop\n// acknowledgement follows an actual native-disabled snapshot, not an optimistic\n// click. Never claim that current playback changed.\nfunction settleModeResult() {\n if(enabled&&modeFeedbackKind===\"error\"){\n  modeFeedback=\"\";modeFeedbackKind=\"info\";\n }\n if(pendingModeIntent===\"start\"){\n  if(signed&&enabled) {\n   modeFeedback=\"CELIKOM заработает со следующего трека.\";\n   modeFeedbackKind=\"info\";pendingModeIntent=null;\n  } else if(!signed) {\n   modeFeedback=\"Не удалось включить CELIKOM.\";\n   modeFeedbackKind=\"error\";pendingModeIntent=null;\n  }\n } else if(pendingModeIntent===\"stop\"&&!enabled){\n  modeFeedback=\"Оригинал заиграет со следующего трека.\";\n  modeFeedbackKind=\"info\";pendingModeIntent=null;\n }\n}\nfunction failManualStart(message) {\n if(pendingModeIntent===\"start\"&&!enabled) {\n  pendingModeIntent=null;\n  modeFeedback=message||\"Не удалось подтвердить включение CELIKOM.\";\n  modeFeedbackKind=\"error\";renderMode();\n }\n}\nfunction renderMode() {\n const connecting=signed&&!enabled&&(pendingModeIntent===\"start\"||currentSongState.connectionStatus===\"connecting\");\n let label;\n if(!signed)label=\"Войти в CELIKOM\";\n else if(enabled)label=\"Режим включён\";\n else if(connecting)label=\"Подключаем CELIKOM\";\n else label=\"Режим выключен\";\n text(\"[data-status]\",label);\n note(\"[data-mode-note]\",modeFeedback,modeFeedbackKind);\n const badge=q(\"[data-status]\");if(badge)badge.dataset.active=enabled?\"true\":\"false\";\n const mark=q(\".mark\");if(mark)mark.style.background=enabled?\"#66e0bf\":\"#858b8e\";\n const start=q(\"[data-action=start]\"),stop=q(\"[data-action=stop]\");\n if(start){start.textContent=\"Старт\";start.disabled=enabled||connecting;}\n if(stop){stop.textContent=\"Стоп\";stop.disabled=!enabled&&!connecting;}\n}\nfunction maybeOpenNotificationUpload() {\n if(!pendingNotificationUpload)return;\n const allowedSigned=typeof currentSongState.signed===\"boolean\"?currentSongState.signed:signed;\n if(!allowedSigned) {\n  pendingNotificationUpload=false;\n  notice(\"Войдите в CELIKOM, чтобы загрузить версию.\",\"error\");return;\n }\n if(currentSongState.versionStatus===\"checking\")return;\n pendingNotificationUpload=false;\n if(currentSongState.versionStatus===\"unknown\"||!currentSongState.hasTrack) {\n  notice(\"Не удалось подтвердить текущую песню и статус версии. Попробуйте позже.\",\"error\");return;\n }\n const viewExisting=currentSongState.versionStatus===\"pending\"\n  &&currentSongState.statusIdentityVerified===true;\n if(!currentSongState.canUpload&&!viewExisting\n    &&currentSongState.approvedAudioWaiting!==true) {\n  notice(\"Статус версии не подтверждён либо загрузка недоступна.\",\"error\");return;\n }\n const button=q(\"[data-action=add]\"),panel=q(\"[data-upload-panel]\");\n if(panel){panel.hidden=false;if(button)button.setAttribute(\"aria-expanded\",\"true\");\n  if(currentSongState.approvedAudioWaiting!==true)send(\"upload-config\");\n  renderCurrentSong(currentSongState);}\n}\nfunction maybeOpenNotificationSuggest(){\n if(!pendingNotificationSuggest)return;\n if(currentSongState.versionStatus===\"checking\")return;\n pendingNotificationSuggest=false;\n if(!currentSongState.hasTrack){notice(\"Сначала запустите песню в Яндекс Музыке.\",\"error\");return;}\n const viewExisting=currentSongState.versionStatus===\"pending\"\n  &&currentSongState.statusIdentityVerified===true;\n if(!currentSongState.canSuggest&&!viewExisting\n    &&currentSongState.approvedAudioWaiting!==true)return;\n const button=q(\"[data-action=suggest]\"),panel=q(\"[data-suggest-panel]\");\n if(panel){panel.hidden=false;if(button)button.setAttribute(\"aria-expanded\",\"true\");\n  if(currentSongState.approvedAudioWaiting!==true)checkSuggestionRequest();\n  renderCurrentSong(currentSongState);}\n}\nfunction renderCurrentSong(data) {\n if(data){\n  const incomingOwnerEpoch=Number(data.ownerEpoch)||0;\n  const currentOwnerEpoch=Number(currentSongState.ownerEpoch)||0;\n  const incomingSequence=Number(data.stateSequence)||0;\n  const currentSequence=Number(currentSongState.stateSequence)||0;\n  if(incomingOwnerEpoch<currentOwnerEpoch)return;\n  if(incomingOwnerEpoch===currentOwnerEpoch&&incomingSequence<currentSequence)return;\n  if(incomingOwnerEpoch===currentOwnerEpoch&&incomingSequence===currentSequence\n    &&Number(data.revision)<Number(currentSongState.revision))return;\n }\n const previousSuggestionIdentity=suggestionIdentity();\n const previousSuggestionReadKey=suggestionReadKey();\n currentSongState=Object.assign({},currentSongState,data||{});\n if(previousSuggestionIdentity!==suggestionIdentity()\n    ||previousSuggestionReadKey!==suggestionReadKey()){\n  suggestionReadIdentity=\"\";\n  suggestionReadBaseline=0;\n  suggestionPrimeKey=\"\";\n  suggestionReuseValidUntil=0;\n  const submissionCancelled=suggestionSubmitting\n   &&suggestionRequestIdentity!==\"\"\n   &&suggestionRequestIdentity===previousSuggestionIdentity;\n  clearSuggestionWatchdog();\n  suggestionSubmitting=false;\n  suggestionStage=\"\";\n  suggestionFailure=submissionCancelled\n   ?\"Текущая песня изменилась во время проверки. Предложение не отправлено.\"\n   :\"\";\n  suggestionRequestIdentity=\"\";\n  suggestionRequestToken=\"\";\n  suggestionSubmittedIdentity=\"\";\n  suggestionResultStatus=\"\";\n  suggestionSubmittedVerifiedSerial=0;\n }\n primeSuggestionRead();\n const contribution=currentSongState.contribution||{};\n const contributionMatchesCurrent=Number(contribution.revision)===Number(currentSongState.revision)\n  &&Number(contribution.ownerEpoch)===Number(currentSongState.ownerEpoch);\n const contributionCurrent=contribution.available===true&&contributionMatchesCurrent;\n const authoritativeNoRequest=contributionCurrent&&contribution.refreshing!==true\n  &&contribution.requestStatus===\"none\"&&contribution.audioStatus===\"none\"\n  &&Number(contribution.verifiedSerial)>0;\n if(authoritativeNoRequest&&suggestionSubmittedIdentity===suggestionIdentity()\n     &&Number(contribution.verifiedSerial)>suggestionSubmittedVerifiedSerial){\n  suggestionSubmittedIdentity=\"\";\n  suggestionResultStatus=\"\";\n  suggestionSubmittedVerifiedSerial=0;\n }\n const contributionRefreshing=contributionMatchesCurrent&&contribution.refreshing===true;\n const receiptWasClearedByNewerRead=authoritativeNoRequest\n  &&Number(contribution.verifiedSerial)>\n    (Number(currentSongState.suggestionReceiptVerifiedSerial)||0);\n const suggestionReceiptStatus=receiptWasClearedByNewerRead?\"\"\n  :([\"track_request_submitted\",\"track_pending\",\"track_reviewed\"]\n   .includes(currentSongState.suggestionReceiptStatus)\n   ?currentSongState.suggestionReceiptStatus:\"\");\n const suggestionReceiptPresent=suggestionReceiptStatus!==\"\";\n const serverRequestPending=contributionCurrent&&contribution.requestStatus===\"pending\";\n const serverRequestReviewed=contributionCurrent&&contribution.requestStatus===\"reviewed\";\n const suggestionBadge=contributionCurrent\n  ?(contribution.requestStatus===\"pending\"?\"Песня уже предложена\"\n    :contribution.requestStatus===\"reviewed\"?\"Предложение рассмотрено\":\"\"):\"\";\n text(\"[data-contribution-suggest]\",suggestionBadge);show(\"[data-contribution-suggest]\",!!suggestionBadge);\n if(data&&typeof data.modeEnabled===\"boolean\"){\n  enabled=data.modeEnabled;\n  settleModeResult();\n }\n const hasTrack=!!currentSongState.hasTrack;\n const label=hasTrack?(currentSongState.title||\"Песня Яндекс Музыки\")+\n  (currentSongState.artist?\" — \"+currentSongState.artist:\"\"):\"Текущая песня не определена\";\n const allowedSigned=typeof currentSongState.signed===\"boolean\"?currentSongState.signed:signed;\n const refreshing=!!currentSongState.versionStatusRefreshing;\n const effectiveStatus=refreshing?\"checking\":currentSongState.versionStatus;\n const displayedTrackId=hasTrack?(currentSongState.id||\"\"):\"\";\n const canSuggest=!refreshing&&effectiveStatus===\"none\"&&!!currentSongState.canSuggest&&allowedSigned;\n const canUpload=!refreshing&&effectiveStatus===\"none\"&&!!currentSongState.canUpload&&allowedSigned;\n // An openable CTA is either a valid new action, or a status card\n // for a separately verified catalogue identity. A title alone is never permission.\n // Audio approval closes BOTH actions. Only actual pending audio may be\n // reopened as a read-only green card; mere proposals never block Upload.\n const approved=effectiveStatus===\"approved\";\n const approvedWaiting=approved&&currentSongState.approvedAudioWaiting===true\n  &&currentSongState.approvedAudioPlaybackConfirmed!==true;\n const approvedPlaybackConfirmed=approved&&currentSongState.approvedAudioPlaybackConfirmed===true;\n const locallyAcceptedUpload=effectiveStatus===\"pending\"\n  &&acceptedUploadIdentity!==\"\"&&acceptedUploadIdentity===suggestionIdentity();\n const canViewPending=hasTrack&&allowedSigned&&!refreshing&&effectiveStatus===\"pending\"\n  &&(currentSongState.statusIdentityVerified===true||locallyAcceptedUpload);\n const canOpenSuggest=approvedWaiting?hasTrack&&allowedSigned&&!refreshing:!approved&&(canSuggest||canViewPending);\n const canOpenUpload=approvedWaiting?hasTrack&&allowedSigned&&!refreshing:!approved&&(canUpload||canViewPending);\n const track=q(\"[data-track]\");if(track){track.dataset.detected=String(hasTrack);track.dataset.trackId=displayedTrackId;}\n text(\"[data-track]\",hasTrack?label:\"Определяем текущую песню…\");\n text(\"[data-suggest-track]\",hasTrack?label:\"Текущая песня не определена\");\n text(\"[data-upload-track-label]\",label+(currentSongState.duration?\" · \"+currentSongState.duration:\"\"));\n text(\"[data-support-track]\",hasTrack?label:\"Текущая песня не определена\");\n // GOLDEN restored: status text is produced by NativeWindowSongPresence,\n // independent from request/upload CTA result cards.\n // The under-song status is GOLDEN versionLabel only. CTA permission,\n // proposal/admin moderation and upload-duration hints belong inside forms.\n let version=refreshing?\"Проверяем наличие версии CELIKOM…\":(currentSongState.versionLabel||\"\");\n text(\"[data-version-status]\",hasTrack?version:\"\");\n show(\"[data-version-status]\",hasTrack);\n renderMode();\n const presence=effectiveStatus;\n const duplicate=!refreshing&&[\"pending\"].includes(presence);\n const suggestDuplicate=duplicate;\n // Close both forms only after CELIKOM bytes and PLAYING were confirmed.\n if(approvedPlaybackConfirmed){\n  for(const [panel,action] of [[\"[data-upload-panel]\",\"[data-action=add]\"],[\"[data-suggest-panel]\",\"[data-action=suggest]\"]]){\n   const p=q(panel),b=q(action);\n   if(p)p.hidden=true;\n   if(b)b.setAttribute(\"aria-expanded\",\"false\");\n  }\n }\n const suggestButton=q(\"[data-action=suggest]\"),uploadButton=q(\"[data-action=add]\");\n // Approved blocks both actions; pending shows a read-only card.\n if(suggestButton){suggestButton.hidden=false;suggestButton.disabled=!canOpenSuggest;suggestButton.setAttribute(\"aria-disabled\",String(!canOpenSuggest));suggestButton.dataset.version=presence;}\n if(uploadButton){uploadButton.hidden=false;uploadButton.disabled=!canOpenUpload;uploadButton.setAttribute(\"aria-disabled\",String(!canOpenUpload));uploadButton.dataset.version=presence;}\n // Start/Stop availability comes only from the session mode, not the\n // catalogue/version check or the already prepared audio decoder.\n renderMode();\n const suggestPanel=q(\"[data-suggest-panel]\");\n if(suggestPanel&&!suggestPanel.hidden){\n  const suggestionSubmitted=suggestionReceiptPresent\n   ||suggestionSubmittedIdentity===suggestionIdentity()\n   ||serverRequestPending||serverRequestReviewed;\n  const suggestionDisplayStatus=serverRequestPending?\"track_pending\"\n   :serverRequestReviewed?\"track_reviewed\"\n   :suggestionSubmittedIdentity===suggestionIdentity()?suggestionResultStatus\n   :suggestionReceiptPresent?suggestionReceiptStatus:\"\";\n  const serverStateAllowsSuggest=suggestionServerStateAllowsSubmit(currentSongState);\n  const freshSuggestAllowed=suggestionFreshForSubmit(currentSongState);\n  // One stable button slot, even through a missing current ID-B read.\n  // It remains disabled until a fresh exact NONE/NONE server response.\n  const showSubmitSlot=hasTrack&&allowedSigned&&!approved\n   &&!duplicate&&!suggestionSubmitted;\n  show(\"[data-suggest-result]\",duplicate||suggestionSubmitted);\n  if(suggestionSubmitted){\n   text(\"[data-suggest-result-title]\",\n    suggestionDisplayStatus===\"track_pending\"?\"Предложение уже на\\u00a0проверке\":\n    suggestionDisplayStatus===\"track_reviewed\"?\"Предложение рассмотрено\":\n    \"Предложение отправлено\");\n   text(\"[data-suggest-result-note]\",\n    suggestionDisplayStatus===\"track_pending\"?\"Эта песня уже находится у\\u00a0администраторов на\\u00a0рассмотрении.\":\n    suggestionDisplayStatus===\"track_reviewed\"?\"Администраторы уже рассмотрели это предложение.\":\n    \"Песня передана администраторам на\\u00a0рассмотрение.\");\n  }else if(duplicate){\n   text(\"[data-suggest-result-title]\",\"Версия уже на\\u00a0проверке\");\n   text(\"[data-suggest-result-note]\",\"Версия этой песни уже у\\u00a0администраторов на\\u00a0проверке. Повторно предлагать её не нужно.\");\n  }\n  const submit=q(\"[data-suggest-submit]\");\n  if(submit){\n   submit.hidden=!showSubmitSlot;\n   submit.style.visibility=\"\";\n   submit.disabled=!canSuggest||!freshSuggestAllowed||suggestionSubmitting||duplicate||suggestionSubmitted;\n   submit.textContent=suggestionSubmitting?(suggestionStage===\"post\"?\"Отправляем…\":\"Проверяем песню…\"):\"Отправить предложение\";\n   submit.setAttribute(\"aria-busy\",String(suggestionSubmitting));\n  }\n  // No reserved blank note. Existing verified button is always first-frame.\n  if(suggestionFailure&&!suggestionSubmitting)\n   note(\"[data-suggest-note]\",suggestionFailure,\"error\");\n  else if(suggestionSubmitting||showSubmitSlot||duplicate||suggestionSubmitted)\n   note(\"[data-suggest-note]\",\"\");\n  else if(!serverRequestPending&&!serverRequestReviewed)\n   note(\"[data-suggest-note]\",contributionRefreshing\n    ?\"Проверяем статус существующей заявки…\"\n    :!contributionCurrent?\"Статус заявки сейчас недоступен. Переключите трек и попробуйте снова.\"\n    :\"Проверяем возможность отправки предложения…\",\n    contributionRefreshing?\"checking\":\"info\");\n  else note(\"[data-suggest-note]\",\"\");\n }\n const uploadPanel=q(\"[data-upload-panel]\");\n if(uploadPanel&&!uploadPanel.hidden){\n  show(\"[data-upload-result]\",duplicate);\n  if(duplicate){\n   text(\"[data-upload-result-title]\",\"Версия уже на\\u00a0проверке\");\n   text(\"[data-upload-result-note]\",\"Версия этой песни уже у\\u00a0администраторов на\\u00a0проверке. Повторная загрузка не нужна.\");\n  }\n  show(\"[data-upload-form]\",!duplicate&&(canUpload||uploading));\n  const submit=q(\"[data-upload-submit]\");if(submit){submit.hidden=!canUpload&&!uploading;submit.disabled=!canUpload||!chosen||checkingFile||uploading||!q(\"[data-upload-rights]\")?.checked;}\n  if(!canUpload)note(\"[data-upload-status]\",\"\");\n }\n maybeOpenNotificationUpload();\n maybeOpenNotificationSuggest();\n}\nfunction applySuggestionResult(status,requestToken,requestIdentity) {\n if(!requestToken||requestToken!==suggestionRequestToken\n    ||!requestIdentity||requestIdentity!==suggestionRequestIdentity\n    ||requestIdentity!==suggestionIdentity())return;\n clearSuggestionWatchdog();\n suggestionSubmitting=false;\n suggestionStage=\"\";\n suggestionRequestToken=\"\";\n suggestionRequestIdentity=\"\";\n suggestionFailure=\"\";\n if(status===\"track_request_submitted\"||status===\"track_pending\"\n    ||status===\"track_reviewed\"){\n  suggestionSubmittedIdentity=requestIdentity;\n  suggestionResultStatus=status;\n  suggestionSubmittedVerifiedSerial=Number(currentSongState.contribution?.verifiedSerial)||0;\n }else{\n  suggestionSubmittedIdentity=\"\";\n  suggestionResultStatus=\"\";\n  suggestionSubmittedVerifiedSerial=0;\n  suggestionReadIdentity=suggestionReadKey();\n  suggestionReadBaseline=Number(currentSongState.contribution?.verifiedSerial)||0;\n  send(\"suggest-presence\");\n  suggestionFailure=status===\"track_changed\"\n   ?\"Текущая песня изменилась. Откройте форму заново.\"\n   :status===\"idb_unavailable\"\n   ?\"Не удалось проверить песню. Попробуйте ещё раз.\"\n   :status===\"track_audio_pending\"\n   ?\"Версия этой песни уже находится на\\u00a0проверке. Предложение не отправлено.\"\n   :status===\"track_already_approved\"\n   ?\"Песня уже доступна в CELIKOM. Предложение не отправлено.\"\n   :\"Не удалось отправить предложение.\";\n }\n renderCurrentSong(currentSongState);\n}\n\nfunction accountView(screen) {\n authScreen=screen;\n const form=q(\"[data-auth-form]\"), verify=q(\"[data-auth-verify-form]\"), recovery=q(\"[data-auth-recovery-form]\"), reset=q(\"[data-auth-new-password-form]\");\n if(form)form.hidden=screen!==\"login\"&&screen!==\"register\";\n if(verify)verify.hidden=screen!==\"verify\";\n if(recovery)recovery.hidden=screen!==\"recovery\";\n if(reset)reset.hidden=screen!==\"reset\";\n show(\"[data-auth-signed]\",screen===\"signed\");\n text(\"[data-auth-summary]\",screen===\"signed\"?\"Аккаунт · подключён\":\"Аккаунт · войти\");\n text(\"[data-auth-submit]\",screen===\"register\"?\"Зарегистрироваться\":\"Войти\");\n text(\"[data-auth-mode]\",screen===\"register\"?\"У меня уже есть аккаунт\":\"Создать аккаунт\");\n show(\"[data-auth-promo-panel]\",screen===\"signed\");\n show(\"[data-benefits-panel]\",screen===\"signed\");\n const panel=q(\"[data-auth-panel]\");if(panel){panel.dataset.authRequired=screen!==\"signed\"?\"true\":\"false\";panel.dataset.authScreen=screen;}\n const referral=q(\"[data-auth-referral-field]\");if(referral)referral.hidden=!(screen===\"register\"&&referralsAvailable);\n}\nfunction applySnapshot(x) {\n signed=!!x.signed;enabled=!!x.enabled;\n settleModeResult();\n if(!signed){\n  clearSuggestionWatchdog();suggestionSubmitting=false;suggestionStage=\"\";\n  suggestionRequestToken=\"\";suggestionRequestIdentity=\"\";\n  identity=\"\";adminRoleVerified=false;renderAdminRole(\"SIGNED_OUT\");\n }\n renderMode();\n if(!signed){\n  accountView(\"login\");show(\"[data-benefits-panel]\",false);\n  notice(\"Войдите в аккаунт, чтобы включить CELIKOM.\");\n } else {\n  if(authScreen!==\"signed\")accountView(\"signed\");\n  show(\"[data-benefits-panel]\",true);\n  send(\"benefits\");\n }\n if(x.email) {\n  identity=x.email;text(\"[data-auth-identity]\",identity);\n }\n if(x.message)notice(x.message);\n renderCurrentSong(Object.assign({},currentSongState,{signed}));\n}\nfunction openAccount() {const p=q(\"[data-auth-panel]\");if(p){p.open=true; p.scrollIntoView({block:\"nearest\",behavior:\"auto\"});}}\nqa(\"[data-action]\").forEach(b=>b.addEventListener(\"click\",()=>{\n const a=b.dataset.action;\n if(a===\"close\")return send(\"close\");\n if(a===\"diagnostics\")return send(\"diagnostics\");\n if([\"start\",\"stop\"].includes(a)){\n  if(a===\"start\"&&!signed){openAccount();return;}\n  pendingModeIntent=a;\n  modeFeedback=\"\";modeFeedbackKind=\"info\";\n  // Wait for the native snapshot before claiming a successful Stop or Start.\n  renderMode();\n  send(a);return;\n }\n if(a===\"add\"){\n  if(b.disabled)return;\n  if(!signed){openAccount();return;}\n  if(!currentSongState.hasTrack){notice(\"Сначала запустите песню в Яндекс Музыке.\");send(\"refresh-song\");return;}\n  const p=q(\"[data-upload-panel]\");p.hidden=!p.hidden;\n  b.setAttribute(\"aria-expanded\",String(!p.hidden));\n  if(!p.hidden){\n   if(currentSongState.approvedAudioWaiting!==true){\n    send(\"upload-config\");if(currentSongState.versionStatus===\"unknown\")send(\"refresh-song\");\n   }\n   renderCurrentSong(currentSongState);\n  }\n  return;\n }\n if(a===\"suggest\"){\n  if(b.disabled)return;\n  if(!signed){openAccount();return;}\n  if(!currentSongState.hasTrack){notice(\"Сначала запустите песню в Яндекс Музыке.\");send(\"refresh-song\");return;}\n  const p=q(\"[data-suggest-panel]\");p.hidden=!p.hidden;\n  b.setAttribute(\"aria-expanded\",String(!p.hidden));\n  if(!p.hidden){\n   if(currentSongState.approvedAudioWaiting!==true)checkSuggestionRequest();\n   renderCurrentSong(currentSongState);\n  }\n  return;\n }\n}));\nq(\"[data-auth-mode]\")?.addEventListener(\"click\",()=>accountView(authScreen===\"register\"?\"login\":\"register\"));\nq(\"[data-auth-forgot]\")?.addEventListener(\"click\",()=>accountView(\"recovery\"));\nqa(\"[data-auth-back],[data-auth-recovery-back],[data-auth-reset-back]\").forEach(x=>x.addEventListener(\"click\",()=>accountView(\"login\")));\nq(\"[data-auth-form]\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();const email=str(q(\"[data-auth-email]\")),password=q(\"[data-auth-password]\")?.value||\"\";\n if(!/^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(email)||password.length<12){note(\"[data-auth-note]\",\"Проверьте email и пароль (не менее 12 символов).\",\"error\");return;}\n verifyEmail=email;pendingVerifyPassword=password;\n const action=authScreen===\"register\"?\"register\":\"login\";\n send(action,{email,password,referral:authScreen===\"register\"?str(q(\"[data-auth-referral]\")):\"\"});\n if(q(\"[data-auth-password]\"))q(\"[data-auth-password]\").value=\"\";\n note(\"[data-auth-note]\",\"Проверяем…\",\"loading\");\n});\nq(\"[data-auth-verify-form]\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();send(\"verify\",{email:verifyEmail,code:str(q(\"[data-auth-code]\"))});\n note(\"[data-auth-note]\",\"Подтверждаем почту…\",\"loading\");\n});\nq(\"[data-auth-resend]\")?.addEventListener(\"click\",()=>{\n if(!verifyEmail||!pendingVerifyPassword){\n  note(\"[data-auth-note]\",\"Введите пароль снова через форму входа.\",\"error\");\n  accountView(\"login\");return;\n }\n send(\"resend\",{email:verifyEmail,password:pendingVerifyPassword});\n note(\"[data-auth-note]\",\"Повторно отправляем код…\",\"loading\");\n});\nq(\"[data-auth-recovery-form]\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();recoveryEmail=str(q(\"[data-auth-recovery-email]\"));\n send(\"recover\",{email:recoveryEmail});note(\"[data-auth-note]\",\"Отправляем код…\",\"loading\");\n});\nq(\"[data-auth-new-password-form]\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();const password=q(\"[data-auth-reset-password]\")?.value||\"\";\n send(\"reset\",{email:recoveryEmail,code:str(q(\"[data-auth-reset-code]\")),password});\n if(q(\"[data-auth-reset-password]\"))q(\"[data-auth-reset-password]\").value=\"\";\n note(\"[data-auth-note]\",\"Проверяем код…\",\"loading\");\n});\nqa(\"[data-auth-eye],[data-auth-reset-eye]\").forEach(x=>x.addEventListener(\"click\",()=>{\n const p=x.hasAttribute(\"data-auth-eye\")?q(\"[data-auth-password]\"):q(\"[data-auth-reset-password]\");\n if(!p)return;p.type=p.type===\"password\"?\"text\":\"password\";\n x.setAttribute(\"aria-label\",p.type===\"text\"?\"Скрыть пароль\":\"Показать пароль\");\n}));\nq(\"[data-auth-logout]\")?.addEventListener(\"click\",()=>send(\"logout\"));\nq(\"[data-auth-promo-panel] form\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();send(\"promo\",{code:str(q(\"[data-auth-promo-panel] input\"))});\n text(\"[data-promo-note]\",\"Проверяем промокод…\");\n});\n\nq(\"[data-upload-rights]\")?.addEventListener(\"change\",()=>{\n // Rights are required only for sending; selection stays valid.\n updateUploadSubmit();\n});\nq(\"[data-file-picker]\")?.addEventListener(\"click\",e=>{\n e.preventDefault();e.stopPropagation();\n if(!signed||uploading||checkingFile||currentSongState.versionStatus!==\"none\")return;\n if(!currentSongState.canUpload){\n  note(\"[data-upload-status]\",\"Текущая песня или её длительность пока не подтверждены.\",\"error\");return;\n }\n chosen=false;\n updateUploadSubmit();\n note(\"[data-upload-duration]\",\"\");\n note(\"[data-upload-status]\",\"\");\n setUploadProgress(false);\n send(\"choose-file\");\n});\nq(\"[data-file-picker]\")?.addEventListener(\"keydown\",e=>{if(e.key===\"Enter\"||e.key===\" \"){e.preventDefault();q(\"[data-file-picker]\")?.click();}});\n\nq(\"[data-upload-form]\")?.addEventListener(\"submit\",e=>{\n e.preventDefault();\n if(uploading||checkingFile||currentSongState.versionStatus!==\"none\"||!currentSongState.canUpload)return;\n if(!chosen){note(\"[data-upload-status]\",\"Сначала выберите подходящий файл.\",\"error\");return;}\n if(!q(\"[data-upload-rights]\")?.checked){\n  note(\"[data-upload-status]\",\"Подтвердите права на аудиофайл перед отправкой.\",\"error\");return;\n }\n uploading=true;\n uploadingIdentity=suggestionIdentity();\n setUploadProgress(true,0);\n note(\"[data-upload-status]\",\"Подготавливаем файл к отправке…\",\"checking\");\n updateUploadSubmit();\n send(\"upload-submit\",{rights:true});\n});\nq(\"[data-suggest-submit]\")?.addEventListener(\"click\",()=>{\n if(suggestionSubmitting||suggestionSubmittedIdentity===suggestionIdentity())return;\n const serverStateAllowsSuggest=suggestionFreshForSubmit(currentSongState);\n if(currentSongState.versionStatus!==\"none\"||!currentSongState.canSuggest||!serverStateAllowsSuggest){\n  note(\"[data-suggest-note]\",serverStateAllowsSuggest?\"Не удалось подтвердить песню. Откройте форму ещё раз.\":\"Не удалось подтвердить статус заявки. Отправка временно недоступна.\",\"error\");return;\n }\n suggestionSubmitting=true;\n  suggestionStage=\"idb_wait\";\n  suggestionFailure=\"\";\n  suggestionRequestIdentity=suggestionIdentity();\n suggestionRequestToken=Date.now().toString(36)+\"-\"+(++suggestionRequestSerial).toString(36);\n note(\"[data-suggest-note]\",\"\");\n renderCurrentSong(currentSongState);\n clearSuggestionWatchdog();\n const requestToken=suggestionRequestToken,requestIdentity=suggestionRequestIdentity;\n suggestionWatchdog=setTimeout(()=>failSuggestionWithoutCallback(requestToken,requestIdentity),20_000);\n send(\"suggest\",{requestToken,requestIdentity,\n  verifiedSerial:Number(currentSongState.contribution?.verifiedSerial)||0});\n});\n// Native Android HTML <select> opens an oversized platform picker. Use compact\n// in-panel buttons while retaining the canonical <select> values for submission.\nfunction compactSelect(selector) {\n const original=q(selector);\n if(!original||!original.options.length)return;\n const box=document.createElement(\"div\");box.className=\"celikom-native-select\";\n const trigger=document.createElement(\"button\");trigger.type=\"button\";\n trigger.className=\"celikom-native-select-trigger\";trigger.setAttribute(\"aria-haspopup\",\"listbox\");\n trigger.setAttribute(\"aria-expanded\",\"false\");\n const menu=document.createElement(\"div\");menu.className=\"celikom-native-select-options\";menu.hidden=true;\n menu.setAttribute(\"role\",\"listbox\");\n const update=()=>{\n  const selected=original.options[original.selectedIndex];\n  trigger.textContent=selected?selected.textContent:\"Выберите вариант\";\n  Array.from(menu.children).forEach(button=>button.setAttribute(\"aria-selected\",String(button.dataset.value===original.value)));\n };\n Array.from(original.options).forEach(option=>{\n  const button=document.createElement(\"button\");button.type=\"button\";\n  button.className=\"celikom-native-select-option\";button.dataset.value=option.value;\n  button.textContent=option.textContent;button.setAttribute(\"role\",\"option\");\n  button.addEventListener(\"click\",()=>{\n   original.value=option.value;\n   original.dispatchEvent(new Event(\"change\",{bubbles:true}));\n   menu.hidden=true;trigger.setAttribute(\"aria-expanded\",\"false\");update();\n  });menu.append(button);\n });\n trigger.addEventListener(\"click\",()=>{\n  menu.hidden=!menu.hidden;trigger.setAttribute(\"aria-expanded\",String(!menu.hidden));\n });\n original.addEventListener(\"change\",update);\n box.append(trigger,menu);original.hidden=true;original.setAttribute(\"aria-hidden\",\"true\");\n original.insertAdjacentElement(\"afterend\",box);update();\n}\ncompactSelect(\"[data-support-kind]\");\ncompactSelect(\"[data-support-category]\");\nconst kind=q(\"[data-support-kind]\");\nfunction clearSupportDraft(){\n const description=q(\"[data-support-description]\");\n if(description)description.value=\"\";\n note(\"[data-support-note]\",\"\");\n}\nkind?.addEventListener(\"change\",()=>{\n show(\"[data-support-song-fields]\",kind.value===\"song\");\n clearSupportDraft();\n});\nq(\"[data-support-category]\")?.addEventListener(\"change\",clearSupportDraft);\nq(\"[data-support-send]\")?.addEventListener(\"click\",()=>{\n const message=str(q(\"[data-support-description]\"));\n if(message.length<3){note(\"[data-support-note]\",\"Опишите проблему (минимум 3 символа).\",\"error\");return;}\n send(\"support\",{kind:kind?.value||\"general\",message,\n category:q(\"[data-support-category]\")?.value||\"other\"});\n note(\"[data-support-note]\",\"Отправляем…\");\n});\nq(\"[data-benefits-panel]\")?.addEventListener(\"toggle\",e=>{\n if(e.target.open)send(\"benefits\");\n});\nq(\"[data-benefits-create]\")?.addEventListener(\"click\",()=>send(\"referral-create\"));\nq(\"[data-benefits-copy]\")?.addEventListener(\"click\",()=>send(\"referral-copy\"));\nq(\"[data-benefits-share]\")?.addEventListener(\"click\",()=>send(\"referral-share\"));\nwindow.celikomNativeResult=function(event,data){\n data=data||{};\n if(event===\"snapshot\"){applySnapshot(data);return;}\n if(event===\"current-song\"){renderCurrentSong(data);return;}\n if(event===\"suggest-presence-reused\"){\n  const serial=Number(data.verifiedSerial)||0;\n  const validFor=Number(data.freshForMs)||0;\n  if(serial>0&&validFor>0&&data.requestIdentity===suggestionIdentity()\n      &&Number(currentSongState.contribution?.verifiedSerial)===serial\n      &&suggestionServerStateAllowsSubmit(currentSongState)){\n    suggestionReadIdentity=suggestionReadKey();\n    suggestionReadBaseline=serial-1;\n    suggestionReuseValidUntil=Date.now()+validFor;\n    renderCurrentSong(currentSongState);\n  }\n  return;\n }\n if(event===\"notification-action\"){\n  if(data.action===\"upload\"){\n   pendingNotificationUpload=true;\n   maybeOpenNotificationUpload();\n  }else if(data.action===\"suggest\"){\n   pendingNotificationSuggest=true;\n   maybeOpenNotificationSuggest();\n  }\n  return;\n }\n if(event===\"profile\"){if(data?.user?.email){identity=data.user.email;text(\"[data-auth-identity]\",identity);}return;}\n if(event===\"access\"){\n  const allowed=data.allowed===true,reason=data.reason||\"\";\n  let caption=\"\";\n  if(allowed&&data.source===\"promo\"&&data.valid_until===null)caption=\"Промокод · доступ навсегда\";\n  else if(allowed&&data.valid_until){\n   const prefix=data.source===\"promo\"?\"Промокод до \":data.source===\"subscription\"?\"Подписка до \":\"Пробный период до \";\n   caption=prefix+new Date(data.valid_until).toLocaleString(\"ru-RU\",{timeZone:\"Europe/Moscow\",day:\"numeric\",month:\"long\",hour:\"2-digit\",minute:\"2-digit\"})+\" (Москва)\";\n  }else if(reason===\"trial_not_started\")caption=\"3 дня пробного периода начнутся после «Старт»\";\n  else if(reason===\"email_unverified\")caption=\"Подтвердите почту, чтобы начать\";\n  else if(reason===\"service_incident\")caption=\"Сбой интеграции · время доступа будет компенсировано\";\n  else if(reason===\"account_disabled\")caption=\"Доступ к аккаунту отключён\";\n  else caption=data.source===\"subscription\"?\"Подписка завершена\":\"Пробный период завершён\";\n  text(\"[data-access-status]\",caption);return;\n }\n if(event===\"auth\"){\n  const code=data.status||\"\";\n  if(code===\"signed_in\"){pendingVerifyPassword=\"\";accountView(\"signed\");note(\"[data-auth-note]\",\"Аккаунт подключён. Нажмите «Старт», чтобы включить CELIKOM.\");adminRoleVerified=false;renderAdminRole(\"LOGIN_NEW_SESSION\");send(\"snapshot\");send(\"refresh-song\");return;}\n  if(code===\"verification_required\"){accountView(\"verify\");note(\"[data-auth-note]\",\"Проверьте почту: пришёл код подтверждения.\");return;}\n  if(code===\"verification_resent\"){note(\"[data-auth-note]\",\"Новый код отправлен.\");return;}\n  if(code===\"password_reset\"){accountView(\"login\");note(\"[data-auth-note]\",\"Пароль изменён. Войдите заново.\");return;}\n  if(code===\"reset_requested\"){accountView(\"reset\");note(\"[data-auth-note]\",\"Если адрес зарегистрирован, код отправлен.\");return;}\n  if(code===\"signed_out\"||code===\"signed_out_local\"){pendingVerifyPassword=\"\";applySnapshot({signed:false,enabled:false});send(\"refresh-song\");note(\"[data-auth-note]\",code===\"signed_out\"?\"Вы вышли из CELIKOM.\":\"Вы вышли на устройстве. Серверный отзыв не подтверждён.\");return;}\n  note(\"[data-auth-note]\",\"Не удалось выполнить действие. Проверьте данные и соединение.\",\"error\");return;\n }\n if(event===\"state\"){applySnapshot(data);return;}\n if(event===\"mode-state\"){\n  signed=!!data.signed;enabled=!!data.enabled;\n  settleModeResult();renderMode();return;\n }\n if(event===\"mode-error\"){failManualStart(data.message);return;}\n if(event===\"promo\"){\n  text(\"[data-promo-note]\",data.status===\"promo_activated\"?\"Промокод активирован.\":data.status===\"promo_existing\"?\"Вы уже активировали этот код.\":data.status===\"promo_revoked\"?\"Промокод отозван.\":\"Не удалось активировать промокод.\");\n  if(data.status===\"promo_activated\")send(\"snapshot\");return;\n }\n if(event===\"suggest-stage\"){\n  if(!suggestionSubmitting||!suggestionRequestToken\n     ||data.requestToken!==suggestionRequestToken\n     ||data.requestIdentity!==suggestionRequestIdentity\n     ||suggestionRequestIdentity!==suggestionIdentity())return;\n  suggestionStage=data.stage===\"post\"?\"post\":\"idb_wait\";\n  renderCurrentSong(currentSongState);\n  return;\n }\n if(event===\"suggest\"){\n  applySuggestionResult(data.status||\"\",data.requestToken||\"\",data.requestIdentity||\"\");\n  return;\n }\n if(event===\"support\"){\n  note(\"[data-support-note]\",data.ticket_id?\"Обращение #\"+data.ticket_id+\" отправлено.\":\"Не удалось отправить обращение.\",data.ticket_id?\"info\":\"error\");return;\n }\n if(event===\"upload-config\"){\n  if(data.allowed===false){\n   note(\"[data-upload-status]\",\"Приём файлов пока отключён. Подмена музыки работает отдельно.\",\"error\");\n   const picker=q(\"[data-file-picker]\");if(picker){picker.style.pointerEvents=\"none\";picker.style.opacity=\".4\";}\n  }return;\n }\n \nif(event===\"file-progress\"){\n checkingFile=true;chosen=false;\n setUploadProgress(true,data.percent||0);\n note(\"[data-upload-duration]\",\"Проверяем аудиофайл и его длительность…\",\"checking\");\n updateUploadSubmit();\n return;\n}\nif(event===\"file\"){\n checkingFile=false;chosen=!!data.ok;\n setUploadProgress(false);\n text(\"[data-file-title]\",chosen?\"Файл проверен\":\"Выбрать MP3 или M4A\");\n text(\"[data-file-name]\",chosen?(data.name||\"Файл готов к отправке\"):\"Нажмите для выбора файла\");\n const picker=q(\"[data-file-picker]\");if(picker)picker.dataset.selected=String(chosen);\n note(\"[data-upload-duration]\",data.message||(chosen?\"Длительность подходит.\":\"Файл не прошёл проверку.\"),chosen?\"ok\":\"error\");\n note(\"[data-upload-status]\",chosen?\"\":\"Выберите подходящую версию.\",\"error\");\n updateUploadSubmit();\n return;\n}\nif(event===\"upload-progress\"){\n const stage=data.stage||\"preparing\",percent=data.percent||0;\n setUploadProgress(true,percent);\n note(\"[data-upload-status]\",stage===\"server_wait\"\n  ?\"Файл передан. Ждём подтверждения сервера…\"\n  :stage===\"transfer\"?\"Загружаем файл: \"+percent+\" %…\"\n  :stage===\"idb_wait\"?\"Проверяем публичный ID песни…\"\n  :\"Подготавливаем файл к отправке…\",\"checking\");\n return;\n}\nif(event===\"upload\"){\n uploading=false;checkingFile=false;\n setUploadProgress(false);\n if(data.status===\"pending\"&&uploadingIdentity!==\"\"&&uploadingIdentity===suggestionIdentity()){\n  chosen=false;\n  acceptedUploadIdentity=uploadingIdentity;\n  currentSongState.versionStatus=\"pending\";\n  show(\"[data-upload-result]\",true);show(\"[data-upload-form]\",false);\n  text(\"[data-upload-result-title]\",\"Версия отправлена на проверку\");\n  text(\"[data-upload-result-note]\",\"Файл принят сервером. Ожидается модерация.\");\n  note(\"[data-upload-status]\",\"\");\n }else if(data.status===\"idb_unavailable\"){\n  note(\"[data-upload-status]\",data.message||\"Публичный ID песни ещё не подтверждён.\",\"error\");\n }else{\n  note(\"[data-upload-status]\",data.message||\"Не удалось отправить версию.\",\"error\");\n  chosen=false;\n  const picker=q(\"[data-file-picker]\");if(picker)picker.dataset.selected=\"false\";\n  text(\"[data-file-title]\",\"Выбрать MP3 или M4A\");\n  text(\"[data-file-name]\",\"Выберите файл для повторной отправки\");\n }\n uploadingIdentity=\"\";\n renderCurrentSong(currentSongState);\n updateUploadSubmit();\n return;\n}\nif(event===\"admin\"){adminRoleVerified=data.allowed===true;renderAdminRole(data.allowed===true?\"SERVER_VERIFIED\":\"SERVER_DENIED\");return;}\n if(event===\"notice\"){notice(data.message||\"Проверка завершена.\");return;}\n if(event===\"config\"){\n  referralsAvailable=!!data.features?.referrals;\n  const field=q(\"[data-auth-referral-field]\");if(field)field.hidden=!(authScreen===\"register\"&&referralsAvailable);\n  return;\n }\n if(event===\"benefits\"){\n  const p=q(\"[data-benefits-panel]\");if(!signed||!p)return;\n  p.hidden=false;\n  const code=data.available?(data.code||\"\"):\"\";\n  text(\"[data-benefits-progress]\",data.available\n   ?\"Зарегистрировались по коду: \"+Math.max(0,Number(data.registered)||0)+\".\"\n   :\"Подписка и приглашения пока недоступны.\");\n  show(\"[data-benefits-progress]\",!!data.available);\n  text(\"[data-benefits-code]\",code);\n  show(\"[data-benefits-code]\",!!code);\n  show(\"[data-benefits-create]\",!!data.available&&!code);\n  show(\"[data-benefits-copy]\",!!code);\n  show(\"[data-benefits-share]\",!!code);\n  return;\n }\n if(event===\"benefits-rewards\"){\n  if(!signed)return;\n  const number=(x)=>Math.max(0,Math.floor(Number(x)||0));\n  const earned=number(data.earned_contributions),percent=number(data.earned_discount_percent);\n  const available=number(data.available_discount_percent),carried=number(data.carried_discount_percent);\n  const showRewards=!!data.available&&(!!data.issuance_enabled||earned>0);\n  text(\"[data-benefits-rewards]\",!showRewards?\"\":earned\n   ?\"За одобренные песни: \"+percent+\"%.\\nНа этот месяц: \"+available+\"%.\\nНа следующие месяцы: \"+carried+\"%.\\nСрок скидки начнётся с оплаты.\"\n   :\"Загрузите версию песни. После одобрения бонус начислится автоматически.\");\n  show(\"[data-benefits-rewards]\",showRewards);\n  const friends=data.available?data.friend_rewards:null;\n  const showFriends=!!friends;\n  text(\"[data-benefits-friend-rewards]\",showFriends\n   ?\"За приглашённых друзей: \"+number(friends.earned_discount_percent)+\"%.\\nНа этот месяц: \"+number(friends.available_discount_percent)+\"%.\\nНа следующие месяцы: \"+number(friends.carried_discount_percent)+\"%.\":\"\");\n  show(\"[data-benefits-friend-rewards]\",showFriends);\n  text(\"[data-benefits-total]\",showFriends\n   ?\"Всего на этот месяц: \"+number(data.combined_available_discount_percent)+\"% (максимум 40%).\":\"\");\n  show(\"[data-benefits-total]\",showFriends);\n  return;\n }\n};\naccountView(\"login\");\nif(q(\"[data-upload-submit]\"))q(\"[data-upload-submit]\").disabled=true;\nsend(\"config\");\nsend(\"snapshot\");\n})();\n";

    private static final Set<String> ACTIONS = java.util.Collections.unmodifiableSet(
        new java.util.HashSet<>(java.util.Arrays.asList(
        "close","snapshot","refresh-song","refresh-song-force","start","stop","login","register","verify",
        "recover","reset","resend","logout","promo","suggest","suggest-presence","support","choose-file","discard-file","upload-submit",
        "upload-config","diagnostics","admin-check","admin-ui","benefits","referral-create","referral-copy",
        "referral-share","config","profile","subscription","update-check","update-download")));

    // Presentation-only cache: last successful entitlement display, scoped to owner epoch.
    // It is never consulted for authorization, subscription checks or button availability.
    private static final String SUGGESTION_RECEIPTS_PREFS="celikom-a1-suggestion-receipts-v1";
    // Process-scoped, display-only memory survives WebPanel/WebView recreation.
    // Restored views always carry verifiedSerial=0 and can never authorize a POST.
    private static final VerifiedContributionDisplayCache VERIFIED_CONTRIBUTION_DISPLAY =
        new VerifiedContributionDisplayCache();
    private static final Object ACCESS_CACHE_LOCK=new Object();
    private static String cachedAccessJson;
    private static long cachedAccessOwnerEpoch=-1L;

    // UI-only: a fresh auth/me result may be displayed immediately on reopen
    // for the SAME authenticated session. Export still rechecks access live.
    private static final Object ADMIN_DISPLAY_LOCK=new Object();
    private static String cachedAdminScope;
    private static Boolean cachedAdminAllowed;
     private static Boolean cachedAdminFor(String accountScope) {
        if(accountScope==null)return null;
        synchronized(ADMIN_DISPLAY_LOCK) {
            // Session-scoped, server-verified display only. Revalidate on every
            // reopen, but never let a 60-second local TTL flicker the button.
            return accountScope.equals(cachedAdminScope)?cachedAdminAllowed:null;
        }
    }
    private static void rememberAdminFor(String accountScope,boolean allowed) {
        if(accountScope==null)return;
        synchronized(ADMIN_DISPLAY_LOCK) {
            cachedAdminScope=accountScope;
            cachedAdminAllowed=allowed;
        }
    }
    private static void clearAdminDisplay() {
        synchronized(ADMIN_DISPLAY_LOCK) {
            cachedAdminScope=null;cachedAdminAllowed=null;
        }
    }

    private final Activity activity;
    private final NativeOwnerControlPlane control;
    private final NativeCurrentSong songState;
    private final Commands commands;
    private final NativeWindowSongPresence windowPresence;
    private final NativeCelikomBackgroundPresence background;
    private final String initialAction;
    private final NativeOwnerUpdateCenter updateCenter;
    private String pendingNotificationAction;
    // One live WebView/Dialog per CELIKOM application UI, including notification taps.
    private static final Object PANEL_LOCK=new Object();
    private static NativeCelikomWebPanel activePanel;
    private static final Object APPROVED_AUDIO_READ_LOCK=new Object();
    private static NativeCurrentSong.Snapshot approvedAudioReadSong;
    private static String approvedAudioReadPublisherId="";
    private static long approvedAudioReadOwnerEpoch=-1L;
    private static String approvedAudioReadAccountScope;
    private static boolean approvedAudioPlayingConfirmed;
    private static Runnable approvedAudioReadUiListener;

    static void setApprovedAudioReadProofListener(Runnable listener) {
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            approvedAudioReadUiListener=listener;
        }
    }

    static void clearApprovedAudioReadProofListener(Runnable listener) {
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            if(approvedAudioReadUiListener==listener)
                approvedAudioReadUiListener=null;
        }
    }

    static void markApprovedAudioReadProof(
            NativeCurrentSong.Snapshot song,String publisherTrackId,long ownerEpoch,
            String accountScope) {
        if(song==null||publisherTrackId==null
                ||!publisherTrackId.matches("[1-9][0-9]{0,23}")
                ||ownerEpoch<0L||accountScope==null||accountScope.isEmpty())return;
        Runnable listener;
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            boolean same=approvedAudioReadSong==song
                &&approvedAudioReadOwnerEpoch==ownerEpoch
                &&publisherTrackId.equals(approvedAudioReadPublisherId)
                &&accountScope.equals(approvedAudioReadAccountScope);
            if(!same)approvedAudioPlayingConfirmed=false;
            approvedAudioReadSong=song;
            approvedAudioReadPublisherId=publisherTrackId;
            approvedAudioReadOwnerEpoch=ownerEpoch;
            approvedAudioReadAccountScope=accountScope;
            listener=approvedAudioReadUiListener;
        }
        if(listener!=null) {
            try {listener.run();}catch(Throwable ignored) {}
        }
    }

    static void clearApprovedAudioReadProof(
            NativeCurrentSong.Snapshot song,String publisherTrackId,long ownerEpoch,
            String accountScope) {
        Runnable listener=null;
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            if(approvedAudioReadSong==song&&approvedAudioReadOwnerEpoch==ownerEpoch
                    &&accountScope!=null&&accountScope.equals(approvedAudioReadAccountScope)
                    &&(publisherTrackId==null
                        ||publisherTrackId.equals(approvedAudioReadPublisherId))) {
                clearApprovedAudioReadProofLocked();
                listener=approvedAudioReadUiListener;
            }
        }
        if(listener!=null) {
            try {listener.run();}catch(Throwable ignored) {}
        }
    }

    private static void clearApprovedAudioReadProofLocked() {
        approvedAudioReadSong=null;
        approvedAudioReadPublisherId="";
        approvedAudioReadOwnerEpoch=-1L;
        approvedAudioReadAccountScope=null;
        approvedAudioPlayingConfirmed=false;
    }

    private static boolean hasApprovedAudioReadProof(
            NativeCurrentSong.State state,String accountScope) {
        return state!=null&&state.song!=null&&state.signedIn&&!state.sessionSuspended
            &&state.hasPublisherIdentity()&&accountScope!=null
            &&state.song==approvedAudioReadSong
            &&state.ownerEpoch==approvedAudioReadOwnerEpoch
            &&state.publisherTrackId.equals(approvedAudioReadPublisherId)
            &&accountScope.equals(approvedAudioReadAccountScope);
    }

    private static void invalidateApprovedAudioReadProof(
            NativeCurrentSong.State state,String accountScope,boolean enabled) {
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            if(approvedAudioReadSong!=null
                    &&(!hasApprovedAudioReadProof(state,accountScope)||!enabled
                        ||(!state.versionStatusRefreshing
                            &&!"approved".equals(state.versionStatus)))) {
                clearApprovedAudioReadProofLocked();
            }
        }
    }

    /** One exact song/account Source read AND an observed PLAYING are required. */
    static boolean approvedAudioPlaybackConfirmed(
            NativeCurrentSong.State state,String accountScope,
            boolean displayedApproved,boolean identityVerified,boolean enabled) {
        invalidateApprovedAudioReadProof(state,accountScope,enabled);
        synchronized(APPROVED_AUDIO_READ_LOCK) {
            if(!displayedApproved||!identityVerified||!enabled
                    ||!hasApprovedAudioReadProof(state,accountScope))return false;
            if(!approvedAudioPlayingConfirmed
                    &&"working".equals(state.connectionStatus)
                    &&"playing".equals(state.playbackStatus)) {
                approvedAudioPlayingConfirmed=true;
            }
            return approvedAudioPlayingConfirmed;
        }
    }
    private final Handler ui=new Handler(Looper.getMainLooper());
    private Dialog dialog;
    private WebView web;
    private Uri chosenUri;
    private NativeCustomerUpload.Metadata chosenMetadata;
    private NativeCurrentSong.Snapshot chosenSong;
    private String validatedReferralCode;
    private boolean uploadBusy;
    private volatile boolean inspectingFile;
    private volatile long fileInspectionGeneration;
    private final SuggestionRequestGate suggestionRequests=new SuggestionRequestGate();
    static final class VerifiedContributionDisplayCache {
        private NativeTrackContributionPresence.View lastVerifiedContributionDisplay;
        private Object lastVerifiedContributionSong;
        private long lastVerifiedContributionRevision=-1L;
        private long lastVerifiedContributionOwnerEpoch=-1L;
        private String lastVerifiedContributionAccountScope;

        synchronized NativeTrackContributionPresence.View resolve(
                Object song,long revision,long ownerEpoch,
                NativeTrackContributionPresence.View live) {
            if(song==null||live==null||live.accountScope==null
                    ||live.accountScope.isEmpty()
                    ||live.revision!=revision||live.ownerEpoch!=ownerEpoch) {
                clear();
                return live;
            }
            if(live.available) {
                lastVerifiedContributionDisplay=live;
                lastVerifiedContributionSong=song;
                lastVerifiedContributionRevision=revision;
                lastVerifiedContributionOwnerEpoch=ownerEpoch;
                lastVerifiedContributionAccountScope=live.accountScope;
                return live;
            }
            NativeTrackContributionPresence.View verified=lastVerifiedContributionDisplay;
            if(verified!=null&&lastVerifiedContributionSong==song
                    &&lastVerifiedContributionRevision==revision
                    &&lastVerifiedContributionOwnerEpoch==ownerEpoch
                    &&java.util.Objects.equals(
                        lastVerifiedContributionAccountScope,live.accountScope)) {
                return new NativeTrackContributionPresence.View(true,false,
                    verified.requestStatus,verified.audioStatus,
                    revision,ownerEpoch,live.accountScope,0L);
            }
            clear();
            return live;
        }

        synchronized void clear() {
            lastVerifiedContributionDisplay=null;
            lastVerifiedContributionSong=null;
            lastVerifiedContributionRevision=-1L;
            lastVerifiedContributionOwnerEpoch=-1L;
            lastVerifiedContributionAccountScope=null;
        }
    }

    static final class SuggestionRequestGate {
        static final class Ticket {
            final long generation;
            final String identity;
            private Ticket(long generation,String identity) {
                this.generation=generation;
                this.identity=identity;
            }
        }
        private long generation;
        private Ticket active;
        synchronized Ticket begin(String identity) {
            if(identity==null||identity.isEmpty())return null;
            if(active!=null&&active.identity.equals(identity))return null;
            Ticket next=new Ticket(++generation,identity);
            active=next;
            return next;
        }
        synchronized boolean isCurrent(Ticket ticket) {
            return ticket!=null&&active==ticket;
        }
        synchronized void finish(Ticket ticket) {
            if(ticket!=null&&active==ticket)active=null;
        }
    }

    private boolean pageReady;
    private String lastWindowStatusTraceKey;
    private String lastContributionStatusTraceKey;
    private boolean initialHydrationInProgress;
    private boolean initialActionDispatchAllowed;
    private boolean initialActionSent;
    private long manualModeActionGeneration;
    private long adminRequestSerial;
    private final Runnable statusListener;
    private final Runnable approvedAudioReadProofListener;
    private final NativeCurrentSong.Observer songObserver=state->{
        long queuedAt=android.os.SystemClock.elapsedRealtime();
        ExitCallsiteWitness.emitCurrentSongStatusTrace(state,
            "WEB_OBSERVER_ENQUEUE","QUEUED",0L,"STATE_OBSERVER");
        ui.post(()->{
            ExitCallsiteWitness.emitCurrentSongStatusTrace(state,
                "WEB_OBSERVER_DISPATCH","STARTED",
                android.os.SystemClock.elapsedRealtime()-queuedAt,"UI_QUEUE");
            publishSongState(state);
        });
    };

    private NativeCelikomWebPanel(Activity activity,NativeOwnerControlPlane control,
            NativeCurrentSong songState,Commands commands,String initialAction) {
        this.activity=activity;
        this.control=control;
        this.songState=songState;
        this.approvedAudioReadProofListener=songState::refresh;
        setApprovedAudioReadProofListener(this.approvedAudioReadProofListener);
        this.commands=commands;
        this.initialAction=initialAction;
        this.updateCenter=new NativeOwnerUpdateCenter(activity,(state,message,code,percent)->
            send("update-state",json("state",state,"message",message,"code",code,"percent",percent)));
        // Final songState is initialized before this asynchronous observer.
        this.statusListener=()->{
            if(pageReady)ui.post(()->publishSongState(this.songState.state()));
        };
        try {
            android.content.pm.PackageInfo info=activity.getPackageManager()
                .getPackageInfo(activity.getPackageName(),0);
            long versionCode=info.getLongVersionCode();
            android.util.Log.i("CELIKOM_STATUS_UI",
                "versionCode="+versionCode+";scope=STATUS_ONLY");
            ExitCallsiteWitness.emitCustomerSongStatusTrace(
                windowStatusTraceContext(null),"WINDOW_BUILD_VERSION","CAPTURED",
                0L,"V"+versionCode);
        }catch(Exception ignored) { }
        this.background=NativeCelikomBackgroundPresence.ensure(
            activity.getApplicationContext(),control,songState);
        this.windowPresence=background.presence();
        background.addListener(statusListener);
        
    }

    private String appVersionFooter() {
        try {
            android.content.pm.PackageInfo info=activity.getPackageManager()
                .getPackageInfo(activity.getPackageName(),0);
            return "<p class='app-version' data-app-version>CELIKOM "+
                NativeOwnerUpdateCenter.displayVersion(info.getLongVersionCode())+"</p>";
        } catch(Exception ignored) {
            return "<p class='app-version' data-app-version>CELIKOM</p>";
        }
    }

    /** Status-only trace; no audio or identity hook is altered. */
    private NativeCurrentSongStatusTrace.Context windowStatusTraceContext(String publisherId) {
        NativeCurrentSong.State current=songState.state();
        return ExitCallsiteWitness.customerSongStatusTraceContext(
            current.stateSequence,current.song,current.ownerEpoch,current.stateSequence,
            null,0L,0L,0L,publisherId,false,
            android.os.SystemClock.elapsedRealtime());
    }

    private void traceWindowReply(NativeCurrentSongStatusTrace.Context trace,
            long requestGeneration,String stage,String status,String error,String verifiedId) {
        boolean semanticUnknown="unknown".equals(status)&&(
            "not_indexed".equals(error)||"ambiguous".equals(error)
                ||"identity_pending".equals(error)||"invalid_catalogue_id".equals(error)
                ||"invalid_status".equals(error));
        String outcome=error!=null&&!error.isEmpty()&&!semanticUnknown
            ?"FAILED":status==null?"FAILED":status.toUpperCase(java.util.Locale.ROOT);
        String traceReason=error==null||error.isEmpty()?"STATUS_ONLY":error;
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,stage,outcome,
            Math.max(0L,android.os.SystemClock.elapsedRealtime()
                -trace.startedAtElapsedMs),traceReason);
        NativeCurrentSong.State current=songState.state();
        boolean applied=windowPresence.generation()==requestGeneration
            &&current.ownerEpoch==trace.ownerEpoch&&current.revision==trace.revision
            &&windowPresence.matches(current.song==null?null:current.song.id,
                trace.revision,trace.ownerEpoch);
        if(applied&&(error==null||error.isEmpty())
                &&("approved".equals(status)||"pending".equals(status)
                    ||"none".equals(status))
                &&verifiedId!=null&&!verifiedId.isEmpty()
                &&windowPresence.matchesPublisher(
                    current.song==null?null:current.song.id,verifiedId,
                    trace.revision,trace.ownerEpoch)) {
            NativeCurrentSongStatusTrace.Context matched=
                ExitCallsiteWitness.customerSongStatusTraceContext(
                    trace.correlationId,current.song,trace.ownerEpoch,current.stateSequence,
                    null,0L,0L,0L,verifiedId,false,trace.startedAtElapsedMs);
            ExitCallsiteWitness.emitCustomerSongStatusTrace(matched,
                "WINDOW_MATCHED_ID","VERIFIED",0L,"CATALOGUE_STATUS_ONLY");
        }
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
            "WINDOW_STATUS_APPLY",applied?"APPLIED":"STALE_DROP",0L,traceReason);
    }

    static boolean show(Activity activity,NativeOwnerControlPlane control,
            NativeCurrentSong songState,Commands commands,String initialAction) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed()
                ||control==null||songState==null||commands==null)return false;
        synchronized(PANEL_LOCK) {
            NativeCelikomWebPanel existing=activePanel;
            if(existing!=null && existing.activity==activity && existing.dialog!=null) {
                existing.receiveNotificationAction(initialAction);
                // Repeated logo/shade taps reuse the live dialog, not a second WebView.
                return true;
            }
            if(existing!=null&&existing.dialog!=null) {
                try {existing.dialog.dismiss();}catch(Throwable ignored) {}
            }
            NativeCelikomWebPanel panel=new NativeCelikomWebPanel(
                activity,control,songState,commands,initialAction);
            activePanel=panel;
            try {
                panel.open();
                return true;
            }catch(Throwable failed) {
                if(activePanel==panel)activePanel=null;
                panel.background.removeListener(panel.statusListener);
                clearApprovedAudioReadProofListener(panel.approvedAudioReadProofListener);
                return false; // Preserve original app if WebView provider is unavailable.
            }
        }
    }

    private void receiveNotificationAction(String action) {
        if(!"upload".equals(action)&&!"suggest".equals(action))return;
        if(!pageReady||web==null) {
            pendingNotificationAction=action;
            return;
        }
        send("notification-action",json("action",action));
    }

    private void open() {
        dialog=new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        web=new WebView(activity);
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // Rounded native surface; CSS alone cannot clip an opaque Android WebView.
        GradientDrawable panelBackground=new GradientDrawable();
        panelBackground.setColor(Color.rgb(11,16,19));
        panelBackground.setCornerRadius(
            18f*activity.getResources().getDisplayMetrics().density);
        web.setBackground(panelBackground);
        web.setClipToOutline(true);
        web.setOverScrollMode(android.view.View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request) {
                return true; // HTML links never navigate outside the local UI.
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request) {
                return new WebResourceResponse("text/plain","utf-8",
                    new ByteArrayInputStream(new byte[0]));
            }
            @Override public void onPageFinished(WebView view,String url) {
                // A1-394: hydrate the native song and local account-session snapshot
                // while the Dialog is hidden. Existing auth/me and entitlement reads
                // stay asynchronous and never hold the first frame hostage.
                if(dialog==null||activity.isFinishing()||activity.isDestroyed()||pageReady)return;
                initialHydrationInProgress=true;
                pageReady=true;
                // Hydrate from the current native snapshot; lifecycle/UI restoration
                // is not a reason to re-run the catalogue presence request.
                ui.post(()->{
                    if(dialog==null||web==null||activity.isFinishing()
                            ||activity.isDestroyed()||!initialHydrationInProgress)return;
                    songState.addObserver(songObserver);
                    publishSongState(songState.state(),()->snapshot(()->{
                        String entryAction=pendingNotificationAction!=null
                            ?pendingNotificationAction:initialAction;
                        pendingNotificationAction=null;
                        if(entryAction!=null&&!initialActionSent) {
                            initialActionSent=true;
                            initialActionDispatchAllowed=true;
                            send("notification-action",json("action",entryAction),
                                NativeCelikomWebPanel.this::revealInitialPanel);
                        } else {
                            revealInitialPanel();
                        }
                    }));
                });
            }
        });
        web.addJavascriptInterface(new Bridge(),"Celikom");
        String page=ORIGINAL_HTML
            .replace("<details data-support-panel>",UPDATE_HTML+"<details data-support-panel>")
            // Keep the extension's two independent Start/Stop buttons.
            .replace("</head>","<style>"+EXTENSION_CSS+"\n"+MOBILE_CSS+"\n"+SUGGESTION_CSS+"</style></head>")
            .replace("<script>/* Native CELIKOM event adapter injected by NativeCelikomWebPanel */</script>",
                "<script>"+NATIVE_JS+"</script>")
            .replace("</main>",appVersionFooter()+"</main>")
            .replace("</body>","<script>"+UPDATE_JS+"</script></body>");
        dialog.setContentView(web);
        Window window=dialog.getWindow();
        if(window!=null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(.65f);
            window.setGravity(Gravity.CENTER);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.setOnDismissListener(ignored->{
            updateCenter.close();
            pageReady=false;
            initialHydrationInProgress=false;
            initialActionDispatchAllowed=false;
            synchronized(PANEL_LOCK) {
                if(activePanel==NativeCelikomWebPanel.this)activePanel=null;
            }
            songState.removeObserver(songObserver);
            background.removeListener(statusListener);
            clearApprovedAudioReadProofListener(approvedAudioReadProofListener);
            chosenUri=null;
            chosenMetadata=null;
            chosenSong=null;
            WebView discarded=web;
            web=null;
            if(discarded!=null) {
                discarded.removeJavascriptInterface("Celikom");
                discarded.stopLoading();
                discarded.loadUrl("about:blank");
                discarded.destroy();
            }
        });
        // Page load and first current-song/account render occur offscreen.
        // Allow only the initial read-only config bridge message until reveal.
        initialHydrationInProgress=true;
        web.loadDataWithBaseURL(null,page,"text/html","UTF-8",null);
    }

    private final class Bridge {
        @JavascriptInterface public void post(String action,String payload) {
            boolean updateCheck="update-check".equals(action);
            if(updateCheck){
                android.util.Log.i("CELIKOM_OTA","bridge update-check received");
                NativeOwnerUpdateCenter.diagnostic("BRIDGE","RECEIVED","UPDATE_CHECK");
            }
            if(action==null || !ACTIONS.contains(action)
                    || payload==null || payload.length()>8192) {
                if(updateCheck){
                    android.util.Log.w("CELIKOM_OTA","bridge update-check rejected");
                    NativeOwnerUpdateCenter.diagnostic("BRIDGE","REJECTED","INVALID_ACTION_OR_PAYLOAD");
                }
                return;
            }
            final JSONObject data;
            try {data=new JSONObject(payload);}catch(Exception invalid){
                if(updateCheck){
                    android.util.Log.w("CELIKOM_OTA","bridge update-check invalid-payload");
                    NativeOwnerUpdateCenter.diagnostic("BRIDGE","REJECTED","INVALID_JSON");
                }
                return;
            }
            ui.post(()->{
                if(updateCheck){
                    android.util.Log.i("CELIKOM_OTA","bridge update-check dispatched");
                    NativeOwnerUpdateCenter.diagnostic("BRIDGE","DISPATCHED","UPDATE_CHECK");
                }
                dispatch(action,data);
            });
        }
    }

    private static JSONObject json(Object... fields) {
        JSONObject o=new JSONObject();
        try {
            for(int i=0;i+1<fields.length;i+=2)o.put(String.valueOf(fields[i]),fields[i+1]);
        }catch(Exception ignored){}
        return o;
    }

    private void send(String event,JSONObject value) {
        send(event,value,null,null);
    }

    private void send(String event,JSONObject value,Runnable after) {
        send(event,value,after,null);
    }

    private void send(String event,JSONObject value,Runnable after,
            NativeCurrentSong.State traceState) {
        if(web==null||dialog==null
                ||(!dialog.isShowing()&&!initialHydrationInProgress)
                ||activity.isFinishing()||activity.isDestroyed()) {
            if("update-state".equals(event)){
                android.util.Log.w("CELIKOM_OTA","callback skipped reason=panel-not-ready");
                NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","SKIPPED","PANEL_NOT_READY");
            }
            if(traceState!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(
                traceState,"WEB_PAYLOAD","SKIPPED",0L,"PANEL_NOT_READY");
            return;
        }
        final String code="window.celikomNativeResult("
            +JSONObject.quote(event)+","+(value==null?"{}":value.toString())+");";
        final long enqueueAt=android.os.SystemClock.elapsedRealtime();
        if("update-state".equals(event)){
            String state=value==null?"unknown":value.optString("state","unknown");
            android.util.Log.i("CELIKOM_OTA","callback queued state="+state);
            NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","QUEUED",state);
        }
        if(traceState!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(
            traceState,"WEB_PAYLOAD","ENQUEUED",0L,"CURRENT_SONG");
        ui.post(()->{
            if(web!=null&&dialog!=null
                    &&(dialog.isShowing()||initialHydrationInProgress)
                    &&!activity.isFinishing()&&!activity.isDestroyed()) {
                if("update-state".equals(event)){
                    String state=value==null?"unknown":value.optString("state","unknown");
                    android.util.Log.i("CELIKOM_OTA","callback evaluateJavascript started");
                    NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","EVALUATE_STARTED",state);
                }
                if(traceState!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(
                    traceState,"WEB_UI_DISPATCH","STARTED",
                    android.os.SystemClock.elapsedRealtime()-enqueueAt,"UI_QUEUE");
                web.evaluateJavascript(code,ignored->{
                    if("update-state".equals(event)){
                        String state=value==null?"unknown":value.optString("state","unknown");
                        android.util.Log.i("CELIKOM_OTA","callback evaluateJavascript completed");
                        NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","EVALUATE_COMPLETED",state);
                    }
                    if(traceState!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(
                        traceState,"WEB_EVAL_CALLBACK","COMPLETED",
                        android.os.SystemClock.elapsedRealtime()-enqueueAt,
                        "JAVASCRIPT_EVALUATED");
                    if(after!=null)after.run();
                });
            } else {
                if("update-state".equals(event)){
                    android.util.Log.w("CELIKOM_OTA","callback skipped reason=panel-not-ready-at-dispatch");
                    NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","SKIPPED_AT_DISPATCH","PANEL_NOT_READY");
                }
                if(traceState!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(traceState,
                    "WEB_UI_DISPATCH","SKIPPED",
                    android.os.SystemClock.elapsedRealtime()-enqueueAt,"PANEL_NOT_READY");
            }
        });
    }

    private void revealInitialPanel() {
        if(!initialHydrationInProgress)return;
        if(dialog==null||web==null||activity.isFinishing()||activity.isDestroyed()) {
            initialHydrationInProgress=false;
            pageReady=false;
            return;
        }
        initialActionDispatchAllowed=false;
        initialHydrationInProgress=false;
        if(!dialog.isShowing()) {
            dialog.show();
            Window readyWindow=dialog.getWindow();
            if(readyWindow!=null) {
                int width=activity.getResources().getDisplayMetrics().widthPixels;
                int height=activity.getResources().getDisplayMetrics().heightPixels;
                int maxWidth=(int)(460*activity.getResources().getDisplayMetrics().density);
                int side=(int)(24*activity.getResources().getDisplayMetrics().density);
                readyWindow.setLayout(Math.min(Math.max(290,width-side),maxWidth),
                    Math.max(300,(int)(height*.89)));
            }
        }
    }

    private static String publisherTrackIdForState(NativeCurrentSong.State state) {
        if(state==null||state.song==null||state.revision!=state.song.revision
                ||state.publisherTrackIdOwnerEpoch!=state.ownerEpoch)return null;
        return state.publisherTrackId;
    }

    /** Status/action-only ID tied to the already displayed revision. */
    /**
     * A1-590: a server-confirmed status belongs to the displayed song, not
     * to the temporary availability of audio proof during seeks. Retain
     * only for the SAME immutable song, revision, owner and account. A held
     * copy carries verifiedSerial=0: never grants a fresh POST proof.
     */
    private NativeTrackContributionPresence.View contributionDisplayFor(
            NativeCurrentSong.State state,
            NativeTrackContributionPresence.View live) {
        // A dismissed WebPanel may still receive a late callback during teardown.
        // It must not overwrite or clear the process-scoped cache owned by the active panel.
        synchronized(PANEL_LOCK) {
            if(activePanel!=this)return live;
        }
        boolean valid=state!=null&&state.song!=null&&state.signedIn
            &&control.hasSession()&&state.ownerEpoch==control.ownerEpoch()
            &&live!=null&&live.accountScope!=null
            &&!live.accountScope.isEmpty()&&live.revision==state.revision
            &&live.ownerEpoch==state.ownerEpoch;
        if(!valid) {
            VERIFIED_CONTRIBUTION_DISPLAY.clear();
            return live;
        }
        return VERIFIED_CONTRIBUTION_DISPLAY.resolve(
            state.song,state.revision,state.ownerEpoch,live);
    }

    private String publisherForAction(NativeCurrentSong.Snapshot pinned) {
        if(pinned==null)return null;
        NativeCurrentSong.State state=songState.state();
        if(state.song==null||!songState.same(pinned,false)
                ||state.revision!=pinned.revision
                ||state.ownerEpoch!=control.ownerEpoch())return null;
        String exact=publisherTrackIdForState(state);
        return exact!=null?exact:windowPresence.publisherForStatus(
            pinned.id,pinned.revision,state.ownerEpoch);
    }

    private boolean matchesPublisherForAction(NativeCurrentSong.Snapshot pinned,
            String publisherId) {
        return publisherId!=null&&publisherId.equals(publisherForAction(pinned))
            &&windowPresence.matchesPublisher(pinned.id,publisherId,pinned.revision,
                control.ownerEpoch());
    }

    private void publishSongState(NativeCurrentSong.State state) {
        publishSongState(state,null);
    }

    private void publishSongState(NativeCurrentSong.State state,Runnable after) {
        if(!pageReady||state==null)return;
        long ownerEpoch=control.ownerEpoch();
        // The observer callback is a wake-up only: always publish the latest
        // immutable NativeCurrentSong snapshot, never the callback's stale copy.
        state=songState.state();
        if(state.ownerEpoch!=ownerEpoch)return;
        String approvedAudioAccountScope=catalogueStatusSessionScope();
        invalidateApprovedAudioReadProof(state,approvedAudioAccountScope,control.enabled());
        NativeCurrentSong.Snapshot song=state.song;
        String exactPublisherTrackId=publisherTrackIdForState(state);
        String publisherTrackId=exactPublisherTrackId;
        // UI current-song drives an isolated status request, not the audio route.
        windowPresence.observe(song==null?null:song.id,publisherTrackId,
            state.revision,state.ownerEpoch,control.hasSession(),
            song==null?"":song.title,song==null?"":song.artist,
            song==null?"":song.album,song==null?0L:song.durationMs,
            approvedAudioAccountScope);
        NativeCurrentSong.State latest=songState.state();
        if(latest.ownerEpoch!=ownerEpoch||control.ownerEpoch()!=ownerEpoch)return;
        if(latest.stateSequence!=state.stateSequence) {
            ui.post(()->publishSongState(latest,after));
            return;
        }
        // Status-only A1-587 event: the first exact signed Source may have
        // completed before the initial selected child/session became ready.
        ExitCallsiteWitness.wakeA1587FirstLateStatus("CURRENT_SONG_STATE");
        state=latest;
        song=state.song;
        exactPublisherTrackId=publisherTrackIdForState(state);
        publisherTrackId=exactPublisherTrackId;
        if(publisherTrackId==null&&song!=null)
            publisherTrackId=windowPresence.publisherForStatus(
                song.id,state.revision,state.ownerEpoch);
        NativeWindowSongPresence.View presence=windowPresence.view();
        NativeTrackContributionPresence.View actualContribution=background.contributionViewFor(state);
        NativeTrackContributionPresence.View contribution=
            contributionDisplayFor(state,actualContribution);
        boolean presentationHeld=contribution!=actualContribution;
        String contributionStatusTraceKey=state.ownerEpoch+"|"+state.revision+"|"
            +contribution.available+"|"+contribution.refreshing+"|"
            +contribution.requestStatus+"|"+contribution.audioStatus+"|"+presentationHeld;
        if(!contributionStatusTraceKey.equals(lastContributionStatusTraceKey)) {
            lastContributionStatusTraceKey=contributionStatusTraceKey;
            String outcome=contribution.available
                ?contribution.requestStatus.toUpperCase(java.util.Locale.ROOT)
                :contribution.refreshing?"REFRESHING":"UNKNOWN";
            String reason=presentationHeld?"SAME_SONG_VERIFIED_PRESENTATION_NO_POST":
                contribution.available?"VERIFIED_SERVER_STATUS":
                contribution.refreshing?"REQUEST_IN_PROGRESS":"NO_VERIFIED_IDB_STATUS";
            ExitCallsiteWitness.emitCurrentSongStatusTrace(
                state,"IDB_PRESENCE_WEBVIEW_PAYLOAD",outcome,0L,reason);
        }
        String suggestionReceiptStatus=suggestionReceiptStatusFor(
            publisherTrackId,song,exactPublisherTrackId!=null);
        long suggestionReceiptVerifiedSerial=suggestionReceiptStatus.isEmpty()?0L:
            suggestionReceiptVerifiedSerialFor(
                publisherTrackId,song,exactPublisherTrackId!=null);
        if(contribution.available&&"reviewed".equals(contribution.requestStatus)) {
            clearSuggestionReceipt(publisherTrackId,song,exactPublisherTrackId!=null);
            suggestionReceiptStatus="";
            suggestionReceiptVerifiedSerial=0L;
        } else if(!suggestionReceiptStatus.isEmpty()
                &&contribution.available&&!presentationHeld
                &&contribution.verifiedSerial>suggestionReceiptVerifiedSerial
                &&"none".equals(contribution.requestStatus)
                &&"none".equals(contribution.audioStatus)) {
            // A fresh exact-ID-B NONE/NONE GET is authoritative: the admin
            // request was removed, so an old local receipt must not survive.
            clearSuggestionReceipt(publisherTrackId,song,exactPublisherTrackId!=null);
            suggestionReceiptStatus="";
            suggestionReceiptVerifiedSerial=0L;
        }
        JSONObject contributionPayload=new JSONObject();
        try {
            contributionPayload.put("available",contribution.available);
            contributionPayload.put("requestStatus",contribution.requestStatus);
            contributionPayload.put("audioStatus",contribution.audioStatus);
            contributionPayload.put("revision",state.revision);
            contributionPayload.put("ownerEpoch",state.ownerEpoch);
            contributionPayload.put("refreshing",contribution.refreshing);
            contributionPayload.put("verifiedSerial",contribution.verifiedSerial);
            contributionPayload.put("accountKey",contribution.accountScope==null?"":
                Integer.toHexString(contribution.accountScope.hashCode()));
        } catch(org.json.JSONException ignored) {}
        String displayedStatus=windowVersionStatus(state,presence);
        boolean refreshing=presence.refreshing
            &&!"approved".equals(displayedStatus)
            &&!"pending".equals(displayedStatus);
        boolean identityVerified=song!=null&&publisherTrackId!=null
            &&windowPresence.matchesPublisher(song.id,publisherTrackId,
                state.revision,state.ownerEpoch);
        // A1-482: UI-selected first-three track windows, never audio-thread writes.
        if(song!=null)NativeA1481ForensicJournal.selectedUiSnapshot(activity,
            song.id,publisherTrackId,state.ownerEpoch,state.revision,
            state.playbackStatus,control.enabled(),displayedStatus,
            identityVerified,identityVerified&&control.hasFreshFileInfoGrant(
                publisherTrackId,state.revision));
        boolean canSuggest=canSuggestWindow(state,displayedStatus,refreshing);
        boolean canUpload=canSuggest&&song!=null&&song.canUpload();
        String statusTraceKey=state.ownerEpoch+"|"+state.revision+"|"
            +windowPresence.generation()+"|"+displayedStatus+"|"
            +refreshing+"|"+canSuggest+"|"+canUpload;
        if(!statusTraceKey.equals(lastWindowStatusTraceKey)) {
            lastWindowStatusTraceKey=statusTraceKey;
            // Second owner case: distinguish an unproven My Wave identity from
            // a real HTTP error or a unique verified no-version result. No raw
            // metadata/IDs leave the status-only diagnostic, no state changes.
            ExitCallsiteWitness.emitCustomerSongStatusTrace(
                windowStatusTraceContext(publisherTrackId),
                "WINDOW_IDENTITY_AUDIT","OBSERVED",song==null?0L:song.durationMs,
                NativeWindowSongPresence.statusInputAudit(
                    control.hasSession(),song!=null,publisherTrackId!=null,
                    song==null?"":song.title,song==null?"":song.artist,
                    song==null?"":song.album,song==null?0L:song.durationMs));
            ExitCallsiteWitness.emitCurrentSongStatusTrace(state,
                "WINDOW_STATUS_PAYLOAD",displayedStatus.toUpperCase(java.util.Locale.ROOT),
                0L,"CTA_S"+(canSuggest?"1":"0")+"_U"+(canUpload?"1":"0"));
        }
        boolean playbackConfirmed=approvedAudioPlaybackConfirmed(
            state,approvedAudioAccountScope,"approved".equals(displayedStatus),
            identityVerified,control.enabled()&&control.hasSession()
                &&state.ownerEpoch==control.ownerEpoch());
        boolean approvedWaiting=!refreshing&&"approved".equals(displayedStatus)
            &&identityVerified&&state.signedIn&&!state.sessionSuspended
            &&control.hasSession()&&state.ownerEpoch==control.ownerEpoch()
            &&!playbackConfirmed;
        String versionLabel=new NativeWindowSongPresence.View(
            displayedStatus,refreshing,presence.error).label(control.hasSession());
        if(!refreshing&&"approved".equals(displayedStatus)) {
            versionLabel=playbackConfirmed?"CELIKOM-аудио поступает в плеер"
                :"Версия песни CELIKOM одобрена · ожидаем подключения";
        }
        send("current-song",json(
            "hasTrack",song!=null,
            "id",song==null?"":song.id,
            "trackId",publisherTrackId==null?"":publisherTrackId,
            "publisherTrackIdOwnerEpoch",state.publisherTrackIdOwnerEpoch,
            "revision",state.revision,
            "ownerEpoch",state.ownerEpoch,
            "stateSequence",state.stateSequence,
            "title",song==null?"":song.title,
            "artist",song==null?"":song.artist,
            "duration",song==null?"":song.durationText(),
            "signed",control.hasSession(),
            "versionStatus",displayedStatus,
            "versionStatusRefreshing",refreshing,
            "statusIdentityVerified",identityVerified,
            "approvedAudioPlaybackConfirmed",playbackConfirmed,
            "approvedAudioWaiting",approvedWaiting,
            "versionLabel",versionLabel,
            "connectionStatus",state.connectionStatus,
            "playbackStatus",state.playbackStatus,
            "connectionLabel",state.connectionLabel(),
            "modeEnabled",control.enabled(),
            "canSuggest",canSuggest,
            "canUpload",canUpload,
            "contribution",contributionPayload,
            "suggestionReceiptStatus",suggestionReceiptStatus,
            "suggestionReceiptVerifiedSerial",suggestionReceiptVerifiedSerial),after,state);
    }

    /** Explicit window-only status refresh: never invokes FileInfo or playback. */
    private void refreshWindowSongStatus() {
        NativeCurrentSong.State state=songState.state();
        if(state.ownerEpoch!=control.ownerEpoch())return;
        boolean observed=windowPresence.observe(state.song==null?null:state.song.id,
            publisherTrackIdForState(state),state.revision,state.ownerEpoch,
            control.hasSession(),state.song==null?"":state.song.title,
            state.song==null?"":state.song.artist,state.song==null?"":state.song.album,
            state.song==null?0L:state.song.durationMs,
            catalogueStatusSessionScope());
        if(!observed)windowPresence.refresh();
    }

    private String windowVersionStatus(NativeCurrentSong.State state,
            NativeWindowSongPresence.View presence) {
        // The working source-bound Publisher status or accepted signed grant
        // for THIS selected revision beats an independent metadata/numeric miss.
        boolean selected=state!=null&&state.song!=null&&state.signedIn
            &&state.revision==state.song.revision
            &&state.ownerEpoch==control.ownerEpoch();
        return NativeWindowSongPresence.selectedVersionStatus(
            presence.status,state==null?"unknown":state.versionStatus,
            selected&&state.hasPublisherIdentity()
                &&!state.versionStatusRefreshing,
            selected&&songState.hasSignedGrantApproval(
                state.song,state.ownerEpoch));
    }

    private boolean canSuggestWindow(NativeCurrentSong.State state,String status,
            boolean refreshing) {
        if(state.song==null)return false;
        String publisherId=publisherForAction(state.song);
        boolean matched=publisherId!=null&&windowPresence.matchesPublisher(
            state.song.id,publisherId,state.revision,state.ownerEpoch);
        boolean grant=matched&&(control.hasFreshFileInfoGrant(
            publisherId,state.revision)
            ||control.hasVerifiedCurrentTrackReplacement(publisherId)
            ||songState.hasSignedGrantApproval(state.song,state.ownerEpoch));
        return NativeWindowSongPresence.allowsSuggest(status,refreshing,
            state.song.canSuggest(),control.hasSession(),state.sessionSuspended,
            state.ownerEpoch==control.ownerEpoch(),matched,grant);
    }

    private boolean canSuggestWindow(NativeCurrentSong.Snapshot pinned) {
        NativeCurrentSong.State state=songState.state();
        NativeWindowSongPresence.View presence=windowPresence.view();
        return pinned!=null&&songState.same(pinned,false)
            &&windowPresence.matches(pinned.id,pinned.revision,state.ownerEpoch)
            &&canSuggestWindow(state,windowVersionStatus(state,presence),
                presence.refreshing);
    }

    private boolean canUploadWindow(NativeCurrentSong.Snapshot pinned) {
        return canSuggestWindow(pinned)&&pinned.canUpload();
    }

    private void snapshot() {
        snapshot(null);
    }


    /**
     * Cache scope for UI-only already-verified catalogue/role display. The owner
     * session remains encrypted: hash only the sealed at-rest ciphertext.
     * Each new login/refresh is encrypted with a new IV, so different sessions
     * cannot inherit a prior status. No audio owner file is changed and no
     * digest or token is persisted, sent over network or written to diagnostics.
     */
    /**
     * UI-only receipt for a server-confirmed Suggest response. It is scoped to
     * the encrypted account session and existing ID-A publisher track ID.
     * It never changes ID-A detection, native action gates, ID-B proof or API.
     */
    private static boolean isAcceptedSuggestionStatus(String status) {
        return NativeSuggestionReceiptScope.isAcceptedStatus(status);
    }

    private NativeSuggestionReceiptScope.Preferences suggestionReceiptPreferences() {
        final SharedPreferences prefs=activity.getApplicationContext()
            .getSharedPreferences(SUGGESTION_RECEIPTS_PREFS,0);
        return new NativeSuggestionReceiptScope.Preferences() {
            @Override public String get(String key) {
                try { return prefs.getString(key,""); }
                catch(RuntimeException unavailable) { return ""; }
            }
            @Override public boolean put(String key,String status) {
                try { return prefs.edit().putString(key,status).commit(); }
                catch(RuntimeException unavailable) { return false; }
            }
            @Override public boolean remove(String key) {
                try { return prefs.edit().remove(key).commit(); }
                catch(RuntimeException unavailable) { return false; }
            }
        };
    }

    private java.util.LinkedHashSet<String> suggestionReceiptLegacyScopes() {
        java.util.LinkedHashSet<String> scopes=new java.util.LinkedHashSet<>();
        String current=catalogueStatusSessionScope();
        if(current!=null&&!current.isEmpty())scopes.add(current);
        for(String legacy:NativeOwnerSession.suggestionReceiptLegacyScopes(activity))
            if(legacy!=null&&!legacy.isEmpty())scopes.add(legacy);
        return scopes;
    }

    private String[] suggestionReceiptLegacyScopeArray() {
        return suggestionReceiptLegacyScopes().toArray(new String[0]);
    }

    private String suggestionReceiptStatusFor(
            String publisherId,NativeCurrentSong.Snapshot song,boolean allowLegacyIdOnly) {
        String fingerprint=song==null?null:NativeSuggestionReceiptScope.songFingerprint(
            song.title,song.artist,song.durationMs);
        return NativeSuggestionReceiptScope.read(
            suggestionReceiptPreferences(),
            NativeOwnerSession.suggestionReceiptAccountScope(activity),
            catalogueStatusSessionScope(),
            suggestionReceiptLegacyScopeArray(),
            publisherId,fingerprint,allowLegacyIdOnly);
    }

    private long suggestionReceiptVerifiedSerialFor(
            String publisherId,NativeCurrentSong.Snapshot song,boolean allowLegacyIdOnly) {
        String fingerprint=song==null?null:NativeSuggestionReceiptScope.songFingerprint(
            song.title,song.artist,song.durationMs);
        return NativeSuggestionReceiptScope.verifiedSerial(
            suggestionReceiptPreferences(),
            NativeOwnerSession.suggestionReceiptAccountScope(activity),
            catalogueStatusSessionScope(),
            suggestionReceiptLegacyScopeArray(),
            publisherId,fingerprint,allowLegacyIdOnly);
    }

    private void rememberSuggestionReceipt(
            NativeCurrentSong.Snapshot song,String publisherId,String status,long verifiedSerial) {
        if(!isAcceptedSuggestionStatus(status))return;
        String fingerprint=song==null?null:NativeSuggestionReceiptScope.songFingerprint(
            song.title,song.artist,song.durationMs);
        String accountScope=NativeOwnerSession.suggestionReceiptAccountScope(activity);
        String sessionScope=catalogueStatusSessionScope();
        boolean stored=NativeSuggestionReceiptScope.remember(
            suggestionReceiptPreferences(),accountScope,sessionScope,
            suggestionReceiptLegacyScopeArray(),publisherId,fingerprint,status,verifiedSerial);
        traceSuggestion("SUGGEST_RECEIPT",stored?"STORED":"FAILED",
            accountScope==null?"PROVISIONAL_SESSION_SCOPE":"ACCOUNT_SCOPE");
        if(!stored||accountScope!=null||!control.hasSession())return;
        final long receiptOwnerEpoch=control.ownerEpoch();
        control.customerGet("auth/me",(data,error)->{
            if(data==null||receiptOwnerEpoch!=control.ownerEpoch())return;
            NativeOwnerSession.rememberSuggestionReceiptAccount(activity,data);
            String resolvedScope=NativeOwnerSession.suggestionReceiptAccountScope(activity);
            if(resolvedScope==null)return;
            String migrated=NativeSuggestionReceiptScope.read(
                suggestionReceiptPreferences(),resolvedScope,catalogueStatusSessionScope(),
                suggestionReceiptLegacyScopeArray(),publisherId,fingerprint,false);
            if(isAcceptedSuggestionStatus(migrated))
                traceSuggestion("SUGGEST_RECEIPT","MIGRATED","LEGACY_TO_ACCOUNT_SCOPE");
            NativeCurrentSong.State current=songState.state();
            if(current!=null&&current.ownerEpoch==receiptOwnerEpoch)publishSongState(current);
        });
    }

    private void clearSuggestionReceipt(
            String publisherId,NativeCurrentSong.Snapshot song,boolean clearLegacyIdOnly) {
        String fingerprint=song==null?null:NativeSuggestionReceiptScope.songFingerprint(
            song.title,song.artist,song.durationMs);
        NativeSuggestionReceiptScope.clear(
            suggestionReceiptPreferences(),
            NativeOwnerSession.suggestionReceiptAccountScope(activity),
            catalogueStatusSessionScope(),
            suggestionReceiptLegacyScopeArray(),
            publisherId,fingerprint,clearLegacyIdOnly);
    }

    private String catalogueStatusSessionScope() {
        if(!control.hasSession())return null;
        try {
            String sealed=activity.getApplicationContext().getSharedPreferences(
                "celikom-a1-owner-session",0).getString("encrypted","");
            if(sealed==null||sealed.isEmpty())return null;
            byte[] fingerprint=java.security.MessageDigest.getInstance("SHA-256")
                .digest(sealed.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            StringBuilder hex=new StringBuilder(fingerprint.length*2);
            for(byte b:fingerprint) {
                hex.append(Character.forDigit((b>>>4)&15,16));
                hex.append(Character.forDigit(b&15,16));
            }
            return hex.toString();
        } catch(java.security.NoSuchAlgorithmException|RuntimeException unavailable) {
            return null;
        }
    }

    private static void clearCachedAccess() {
        synchronized(ACCESS_CACHE_LOCK) {
            cachedAccessJson=null;
            cachedAccessOwnerEpoch=-1L;
        }
    }

    private void rememberAccess(JSONObject data,long ownerEpoch) {
        if(data==null||ownerEpoch!=control.ownerEpoch())return;
        Object validUntil=data.opt("valid_until");
        JSONObject display=json(
            "allowed",data.optBoolean("allowed"),
            "source",data.optString("source",""),
            "valid_until",validUntil==null?JSONObject.NULL:validUntil,
            "reason",data.optString("reason",""));
        synchronized(ACCESS_CACHE_LOCK) {
            if(ownerEpoch!=control.ownerEpoch())return;
            cachedAccessOwnerEpoch=ownerEpoch;
            cachedAccessJson=display.toString();
        }
    }

    private void sendCachedAccess(Runnable after) {
        long ownerEpoch=control.ownerEpoch();
        String cached;
        synchronized(ACCESS_CACHE_LOCK) {
            if(cachedAccessOwnerEpoch!=ownerEpoch) {
                cachedAccessJson=null;
                cachedAccessOwnerEpoch=ownerEpoch;
            }
            cached=cachedAccessJson;
        }
        if(cached==null||ownerEpoch!=control.ownerEpoch()) {
            if(after!=null)after.run();
            return;
        }
        try {
            send("access",new JSONObject(cached),after);
        } catch(Exception ignored) {
            if(after!=null)after.run();
        }
    }

    private boolean currentAdminRequest(long serial,long epoch,String scope) {
        return serial==adminRequestSerial&&epoch==control.ownerEpoch()
            &&control.hasSession()
            &&java.util.Objects.equals(scope,catalogueStatusSessionScope());
    }

    private void snapshot(Runnable afterInitial) {
        final long adminSerial=++adminRequestSerial;
        // A slow VPN or stalled auth/me must never trap the C panel behind a
        // network request. The role remains hidden unless separately verified.
        // Keep initial reveal idempotent even if the late HTTP callback wins.
        final java.util.concurrent.atomic.AtomicBoolean revealed=
            new java.util.concurrent.atomic.AtomicBoolean();
        final Runnable revealOnce=()->{
            if(afterInitial!=null&&revealed.compareAndSet(false,true))
                afterInitial.run();
        };
        send("snapshot",json("signed",control.hasSession(),"enabled",control.enabled()),()->{
            if(!control.hasSession()) {
                clearCachedAccess();
                clearAdminDisplay();
                send("admin",json("allowed",false),revealOnce);
                return;
            }
            final long ownerEpoch=control.ownerEpoch();
            final String accountScope=catalogueStatusSessionScope();
            final Boolean previousAdmin=cachedAdminFor(accountScope);
            // The reserved diagnostics slot stays invisible to unverified
            // accounts; on a first encounter hydrate the server role if quick.
            // Always reveal at most once if network/VPN stalls.
            if(afterInitial!=null)
                ui.postDelayed(revealOnce,1800L);
            sendCachedAccess(()->{
                if(previousAdmin!=null&&currentAdminRequest(adminSerial,ownerEpoch,accountScope))
                    send("admin",json("allowed",previousAdmin.booleanValue()),revealOnce);
                control.customerGet("auth/me",(data,error)->{
                    // Token refresh rotates the encrypted-session fingerprint without
                    // changing the authenticated account or owner epoch. Hydrate the
                    // stable receipt scope before the admin-only session-fingerprint
                    // fence below, otherwise this valid auth/me result is discarded.
                    if(data!=null&&adminSerial==adminRequestSerial
                            &&ownerEpoch==control.ownerEpoch()&&control.hasSession()) {
                        NativeOwnerSession.rememberSuggestionReceiptAccount(activity,data);
                        NativeCurrentSong.State current=songState.state();
                        if(current!=null)publishSongState(current);
                    }
                    if(!currentAdminRequest(adminSerial,ownerEpoch,accountScope))return;
                    if(data!=null) {
                        send("profile",data);
                        boolean allowed=control.diagnosticAccessAllowedForAccount(data);
                        rememberAdminFor(accountScope,allowed);
                        send("admin",json("allowed",allowed),
                            previousAdmin==null?revealOnce:null);
                    } else {
                        if("login_required".equals(error)) {
                            clearCachedAccess();
                            clearAdminDisplay();
                            send("notice",json("message","Повторите вход в CELIKOM."));
                            send("admin",json("allowed",false),
                                previousAdmin==null?revealOnce:null);
                        } else if(previousAdmin==null) {
                            // No prior verified permission, so fail closed.
                            send("admin",json("allowed",false),revealOnce);
                        }
                        // Transient VPN/HTTP failures must not erase a fresh,
                        // same-session server-confirmed display decision.
                        // Every actual diagnostic export still verifies live.
                    }
                });
                control.customerGet("entitlement",(data,error)->{
                    if(data!=null&&ownerEpoch==control.ownerEpoch()) {
                        rememberAccess(data,ownerEpoch);
                        send("access",data);
                    }
                });
            });
        });
    }
    /**
     * UI-only mode probe: no auth/network request, no source/decoder/player work.
     * Each Stop/new Start supersedes prior probes. A failed/slow VPN cannot
     * leave a permanent optimistic "connecting" state on an open panel.
     */
    private void pollManualStartMode(long action,int attempt) {
        if(action!=manualModeActionGeneration || dialog==null
                || !dialog.isShowing() || !pageReady)return;
        boolean active=control.enabled();
        send("mode-state",json("signed",control.hasSession(),"enabled",active));
        if(active){snapshot();return;}
        if(attempt>=6) {
            send("mode-error",json("message",
                "Не удалось подтвердить включение CELIKOM."));
            return;
        }
        final long[] delaysMs={500L,1000L,2000L,4000L,8000L,16000L};
        ui.postDelayed(()->pollManualStartMode(action,attempt+1),
            delaysMs[attempt]);
    }

    private void traceSuggestion(String stage,String outcome,String reason) {
        NativeCurrentSong.State current=songState.state();
        if(current!=null)ExitCallsiteWitness.emitCurrentSongStatusTrace(current,stage,outcome,0L,reason);
    }

    private void sendSuggestionStage(
            String stage,String requestToken,String requestIdentity) {
        traceSuggestion("SUGGEST_STAGE","SENT",stage);
        NativeCurrentSong.State current=songState.state();
        send("suggest-stage",json("stage",stage,
            "requestToken",requestToken,"requestIdentity",requestIdentity),null,current);
    }

    private void sendSuggestionResult(
            String status,String requestToken,String requestIdentity) {
        traceSuggestion("SUGGEST_RESULT","QUEUED",status);
        NativeCurrentSong.State current=songState.state();
        send("suggest",json("status",status,
            "requestToken",requestToken,"requestIdentity",requestIdentity),null,current);
    }

    private void dispatch(String action,JSONObject d) {
        boolean initialConfig="config".equals(action)||"admin-ui".equals(action);
        // A notification Suggest sends its verified status read before the
        // offscreen WebView is revealed. Treat it like notification Upload:
        // never discard this bounded, read-only action during hydration.
        boolean initialActionBridge=initialActionDispatchAllowed
            &&("upload-config".equals(action)||"suggest-presence".equals(action)
                ||"refresh-song-force".equals(action));
        // Current-song hydration may prevalidate a read-only Suggest GET
        // before the dialog is shown. Never allow this exception for POST or
        // an unverified refresh; the prime branch cannot issue another GET.
        boolean initialSuggestPrime=initialHydrationInProgress
            &&"suggest-presence".equals(action)&&d.optBoolean("prime",false);
        if(web==null||dialog==null
                ||(!dialog.isShowing()
                    &&(!initialHydrationInProgress
                        ||(!initialConfig&&!initialActionBridge&&!initialSuggestPrime)))) {
            if("update-check".equals(action)){
                android.util.Log.w("CELIKOM_OTA","dispatch update-check skipped reason=panel-not-ready");
                NativeOwnerUpdateCenter.diagnostic("DISPATCH","SKIPPED","PANEL_NOT_READY");
            }
            return;
        }
        String email=d.optString("email","").trim();
        String password=d.optString("password","");
        switch(action) {
            case "close":
                dialog.dismiss();
                return;
            case "update-check":
                android.util.Log.i("CELIKOM_OTA","dispatch update-check accepted");
                NativeOwnerUpdateCenter.diagnostic("DISPATCH","ACCEPTED","UPDATE_CHECK");
                updateCenter.check();
                return;

            case "update-download":
                updateCenter.download();
                return;
            case "snapshot":
                snapshot();
                return;
            case "refresh-song":
            case "refresh-song-force":
                refreshWindowSongStatus();
                return;
            case "start":
                if(!control.hasSession()) {
                    send("mode-error",json("message","Войдите в аккаунт CELIKOM."));
                    return;
                }
                commands.startFromOwnerTap();
                final long startAction=++manualModeActionGeneration;
                ui.postDelayed(()->pollManualStartMode(startAction,0),500L);
                ui.postDelayed(this::snapshot,1300L);
                return;
            case "stop":
                ++manualModeActionGeneration;
                commands.stop();
                snapshot();
                return;
            case "login":
                control.login(email,password,status->{
                    send("auth",json("status",status));
                    if("signed_in".equals(status)) {
                        // A1-486: trial activation requires an explicit Start after email verification.
                        snapshot();
                    }
                });
                return;
            case "register":
                control.register(email,password,d.optString("referral",""),
                    status->send("auth",json("status",status)));
                return;
            case "verify":
                control.verify(email,d.optString("code",""),status->{
                    send("auth",json("status",status));
                    if("signed_in".equals(status)) {
                        // A1-486: trial activation requires an explicit Start after email verification.
                        snapshot();
                    }
                });
                return;
            case "recover":
                control.requestPasswordReset(email,status->send("auth",json("status",status)));
                return;
            case "reset":
                control.confirmPasswordReset(email,d.optString("code",""),password,
                    status->send("auth",json("status",status)));
                return;
            case "resend":
                control.resendVerification(email,password,status->{
                    send("auth",json("status",status));
                });
                return;
            case "logout":
                commands.stop();
                control.logout(status->{
                    send("auth",json("status",status));
                    snapshot();
                });
                return;
            case "promo":
                if(!control.hasSession())return;
                control.redeemPromo(d.optString("code",""),status->{
                    send("promo",json("status",status));
                    if("promo_activated".equals(status)) {
                        control.customerGet("entitlement",(result,error)->{
                            if(result!=null)send("access",result);
                        });
                    }
                });
                return;
            case "suggest-presence": {
                traceSuggestion("SUGGEST_PRESENCE_FORM","OPENED","REQUEST_STATUS_READ");
                final NativeCurrentSong.Snapshot pinnedRead=songState.snapshot();
                final long requestedSerial=d.optLong("verifiedSerial",0L);
                final boolean primeOnly=d.optBoolean("prime",false);
                final String requestedIdentity=d.optString("requestIdentity","");
                final String publisherReadId=publisherForAction(pinnedRead);
                final String expectedReadIdentity=pinnedRead==null?"":pinnedRead.id+"|"
                    +(publisherReadId==null?"":publisherReadId)+"|"
                    +pinnedRead.revision+"|"+control.ownerEpoch();
                if(requestedSerial<=0L||!requestedIdentity.equals(expectedReadIdentity)) {
                    if(!primeOnly)background.refreshContributionStatusForRead();
                    return;
                }
                // Reuse the EXISTING native 60s/same-account/exact-source gate.
                // A failed proof follows the unchanged GET path. Never post here.
                background.resolveVerifiedContributionForSuggest(
                    pinnedRead,requestedSerial,(verified,reason)->{
                    if(verified!=null&&songState.same(pinnedRead,false)
                            &&matchesPublisherForAction(pinnedRead,publisherReadId)) {
                        traceSuggestion("SUGGEST_PRESENCE_FORM","REUSED","NATIVE_VERIFIED_NONE_GET");
                        long age=android.os.SystemClock.elapsedRealtime()
                            -verified.verifiedAtElapsedMs;
                        long freshForMs=Math.max(0L,59000L-Math.max(0L,age));
                        if(freshForMs>0L)
                            send("suggest-presence-reused",json(
                                "requestIdentity",requestedIdentity,
                                "verifiedSerial",verified.verifiedSerial,
                                "freshForMs",freshForMs));
                        else if(!primeOnly)background.refreshContributionStatusForRead();
                    } else if(!primeOnly) {
                        background.refreshContributionStatusForRead();
                    }
                });
                return;
            }
            case "suggest": {
                final String suggestionRequestToken=d.optString("requestToken","").trim();
                final String clientSuggestionIdentity=d.optString("requestIdentity","");
                if(!suggestionRequestToken.matches("[A-Za-z0-9_-]{1,80}")
                        ||clientSuggestionIdentity.isEmpty()
                        ||clientSuggestionIdentity.length()>512) {
                    traceSuggestion("SUGGEST_GATE","REJECTED","INVALID_REQUEST_CORRELATION");
                    return;
                }
                if(!control.hasSession()) {
                    sendSuggestionResult("login_required",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                NativeCurrentSong.Snapshot suggested=songState.snapshot();
                if(suggested==null) {
                    sendSuggestionResult("track_changed",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                final String suggestionPublisherId=publisherForAction(suggested);
                String expectedSuggestionIdentity=suggested.id+"|"
                    +(suggestionPublisherId==null?"":suggestionPublisherId)+"|"
                    +suggested.revision+"|"+control.ownerEpoch();
                if(!clientSuggestionIdentity.equals(expectedSuggestionIdentity)) {
                    traceSuggestion("SUGGEST_GATE","REJECTED","UI_IDENTITY_MISMATCH");
                    sendSuggestionResult("track_changed",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                String actionIdentity=suggested.id+"|"+suggested.revision+"|"
                    +control.ownerEpoch()+"|"+(suggestionPublisherId==null?"":suggestionPublisherId);
                SuggestionRequestGate.Ticket requestTicket=
                    suggestionRequests.begin(actionIdentity);
                if(requestTicket==null) {
                    traceSuggestion("SUGGEST_GATE","REJECTED","REQUEST_ALREADY_ACTIVE");
                    sendSuggestionResult("track_request_failed",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                final long requiredVerifiedSerial=d.optLong("verifiedSerial",0L);
                if(suggestionPublisherId!=null&&songState.same(suggested,false)
                        &&(control.hasFreshFileInfoGrant(suggestionPublisherId,suggested.revision)
                            ||control.hasVerifiedCurrentTrackReplacement(suggestionPublisherId)
                            ||songState.hasSignedGrantApproval(suggested,control.ownerEpoch()))) {
                    suggestionRequests.finish(requestTicket);
                    control.markCurrentCustomerSongVersionApproved(suggestionPublisherId,suggested.revision);
                    background.refreshContributionStatus();
                    refreshWindowSongStatus();
                    sendSuggestionResult("track_already_approved",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                if(!songState.same(suggested,false)
                        ||!matchesPublisherForAction(suggested,suggestionPublisherId)
                        ||!canSuggestWindow(suggested)) {
                    suggestionRequests.finish(requestTicket);
                    refreshWindowSongStatus();
                    sendSuggestionResult("track_changed",suggestionRequestToken,clientSuggestionIdentity);
                    return;
                }
                background.resolveVerifiedContributionForSuggest(
                    suggested,requiredVerifiedSerial,(verified,reason)->{
                    if(!suggestionRequests.isCurrent(requestTicket))return;
                    if(verified==null) {
                        traceSuggestion("SUGGEST_IDB_REUSE","REJECTED",
                            reason==null?"NO_CURRENT_VERIFIED_GET":reason);
                        suggestionRequests.finish(requestTicket);
                        sendSuggestionResult(
                            "TRACK_OR_ACCOUNT_CHANGED".equals(reason)?"track_changed":"idb_unavailable",
                            suggestionRequestToken,clientSuggestionIdentity);
                        background.refreshContributionStatusForRead();
                        return;
                    }
                    if(!songState.same(suggested,false)) {
                        traceSuggestion("SUGGEST_IDB_REUSE","REJECTED","TRACK_OR_ACCOUNT_CHANGED");
                        suggestionRequests.finish(requestTicket);
                        sendSuggestionResult("track_changed",suggestionRequestToken,clientSuggestionIdentity);
                        return;
                    }
                    traceSuggestion("SUGGEST_IDB_REUSE","GET_VERIFIED","NONE_NONE");
                    traceSuggestion("SUGGEST_IDB_REUSE","CURRENT_MATCH","SAME_SONG_ACCOUNT_REVISION");
                    sendSuggestionStage("post",suggestionRequestToken,clientSuggestionIdentity);
                    traceSuggestion("SUGGEST_POST","STARTED","VERIFIED_GET_FINAL_IDB_CHECK");
                    control.requestTrack(verified.trackIdB,suggested.artist,suggested.title,
                    ()->songState.same(suggested,false)
                        &&matchesPublisherForAction(suggested,suggestionPublisherId)
                        &&canSuggestWindow(suggested)
                        &&background.currentSuggestSourceMatches(suggested,verified),status->{
                        traceSuggestion("SUGGEST_POST","COMPLETED",status);
                        if(!suggestionRequests.isCurrent(requestTicket)) {
                            traceSuggestion("SUGGEST_RESULT","IGNORED","SUPERSEDED_REQUEST");
                            if(isAcceptedSuggestionStatus(status))
                                rememberSuggestionReceipt(suggested,suggestionPublisherId,status,
                                    verified.verifiedSerial);
                            return;
                        }
                        suggestionRequests.finish(requestTicket);
                        if(!songState.same(suggested,false)
                                ||!matchesPublisherForAction(suggested,suggestionPublisherId)
                                ||!windowPresence.matches(suggested.id,
                                    suggested.revision,control.ownerEpoch())) {
                            if(isAcceptedSuggestionStatus(status))
                                rememberSuggestionReceipt(suggested,suggestionPublisherId,status,
                                    verified.verifiedSerial);
                            refreshWindowSongStatus();
                            traceSuggestion("SUGGEST_RESULT","IGNORED","TRACK_OR_ACCOUNT_CHANGED");
                            sendSuggestionResult("track_changed",suggestionRequestToken,clientSuggestionIdentity);
                            return;
                        }
                        if(control.hasFreshFileInfoGrant(suggestionPublisherId,suggested.revision)
                                ||control.hasVerifiedCurrentTrackReplacement(suggestionPublisherId)
                                ||songState.hasSignedGrantApproval(suggested,control.ownerEpoch())) {
                            control.markCurrentCustomerSongVersionApproved(suggestionPublisherId,suggested.revision);
                            refreshWindowSongStatus();
                            sendSuggestionResult("track_already_approved",suggestionRequestToken,clientSuggestionIdentity);
                            return;
                        }
                        if(isAcceptedSuggestionStatus(status))
                            rememberSuggestionReceipt(suggested,suggestionPublisherId,status,
                                    verified.verifiedSerial);
                        if(isAcceptedSuggestionStatus(status)
                                ||"track_audio_pending".equals(status)
                                ||"track_already_approved".equals(status))
                            background.refreshContributionStatus();
                        if(!"track_request_submitted".equals(status))
                            refreshWindowSongStatus();
                        traceSuggestion("SUGGEST_RESULT","DELIVERED",status);
                        sendSuggestionResult(status,suggestionRequestToken,clientSuggestionIdentity);
                    });
                });
                return;
            }
            case "support":
                if(!control.hasSession())return;
                String message=d.optString("message","");
                if("song".equals(d.optString("kind","general"))) {
                    NativeCurrentSong.Snapshot pinned=songState.snapshot();
                    if(pinned==null||!songState.same(pinned,false)) {
                        send("support",json("ticket_id",0,"error","track_changed"));
                        return;
                    }
                    control.customerSupportSong(message,pinned,
                        d.optString("category","other"),songState.state(),
                        ()->songState.same(pinned,false),(data,error)->{
                            send("support",json("ticket_id",
                                data==null?0:data.optLong("ticket_id",0),"error",error));
                        });
                }else {
                    control.customerSupport(message,(data,error)->send("support",
                        json("ticket_id",data==null?0:data.optLong("ticket_id",0))));
                }
                return;
            case "upload-config":
                background.refreshContributionStatusForRead();
                control.customerGet("config",(config,error)->send("upload-config",
                    json("allowed",config!=null && config.optBoolean("upload_enabled"))));
                return;
            case "choose-file":
                if(!control.hasSession()||uploadBusy||inspectingFile)return;
                NativeCurrentSong.Snapshot pinned=songState.snapshot();
                final String pickerPublisherId=publisherForAction(pinned);
                boolean existingGrant=pickerPublisherId!=null
                    &&(control.hasFreshFileInfoGrant(pickerPublisherId,pinned.revision)
                        ||control.hasVerifiedCurrentTrackReplacement(pickerPublisherId)
                        ||songState.hasSignedGrantApproval(pinned,control.ownerEpoch()));
                if(existingGrant) {
                    control.markCurrentCustomerSongVersionApproved(pickerPublisherId,pinned.revision);
                    // No synthetic NONE: the guarded native action rechecks catalogue status.
                }
                if(pinned==null||!songState.same(pinned,true)||existingGrant
                        ||!matchesPublisherForAction(pinned,pickerPublisherId)
                        ||!canUploadWindow(pinned)) {
                    send("file",json("ok",false));
                    send("upload",json("message",
                        "Текущая песня изменилась либо её длительность не подтверждена."));
                    refreshWindowSongStatus();
                    return;
                }
                try {
                    NativeCustomerUpload.Metadata metadata=new NativeCustomerUpload.Metadata(
                        pickerPublisherId,pinned.artist,pinned.title,pinned.album,
                        pinned.durationText(),true); // No POST until rights checked on Submit.
                    NativeCustomerFilePicker.launch(activity,metadata,control,uri->{
                        boolean grantArrived=matchesPublisherForAction(pinned,pickerPublisherId)
                            &&(control.hasFreshFileInfoGrant(
                                pickerPublisherId,pinned.revision)
                            ||control.hasVerifiedCurrentTrackReplacement(pickerPublisherId)
                            ||songState.hasSignedGrantApproval(pinned,control.ownerEpoch()));
                        if(grantArrived) {
                            control.markCurrentCustomerSongVersionApproved(pickerPublisherId,pinned.revision);
                            refreshWindowSongStatus(); // Verify presence after an arriving grant.
                        }
                        if(grantArrived||!songState.same(pinned,true)
                                ||!matchesPublisherForAction(pinned,pickerPublisherId)
                                ||!canUploadWindow(pinned)) {
                            send("file",json("ok",false));
                            send("upload",json("message",
                                "Песня изменилась во время выбора файла. Выберите версию заново."));
                            return;
                        }
                        // Verify file bytes/type/duration off the UI thread.
                        final long generation=++fileInspectionGeneration;
                        final long pickerEpoch=control.ownerEpoch();
                        inspectingFile=true;
                        chosenUri=null;
                        chosenMetadata=null;
                        chosenSong=null;
                        send("file-progress",json("stage","checking","percent",0));
                        new Thread(()->{
                            NativeCustomerUpload.Inspection inspected=null;
                            String failure=null;
                            try {
                                inspected=NativeCustomerUpload.inspect(activity,uri,
                                    NativeCustomerUpload.durationMs(pinned.durationText()),
                                    ()->generation==fileInspectionGeneration
                                        &&pickerEpoch==control.ownerEpoch()
                                        &&songState.same(pinned,true),
                                    (stage,percent)->ui.post(()->{
                                        if(generation==fileInspectionGeneration
                                                &&pickerEpoch==control.ownerEpoch())
                                            send("file-progress",json("stage",stage,
                                                "percent",percent));
                                    }));
                            }catch(Exception error) {
                                failure=error.getMessage();
                            }
                            final NativeCustomerUpload.Inspection answer=inspected;
                            final String problem=failure;
                            ui.post(()->{
                                if(generation!=fileInspectionGeneration)return;
                                inspectingFile=false;
                                if(pickerEpoch!=control.ownerEpoch()
                                        ||!songState.same(pinned,true)
                                        ||!canUploadWindow(pinned)) {
                                    send("file",json("ok",false,"message",
                                        "Песня или аккаунт изменились. Выберите файл заново."));
                                    return;
                                }
                                if(answer==null||!answer.accepted) {
                                    send("file",json("ok",false,"message",
                                        answer!=null?answer.message:
                                            describeUpload(problem)));
                                    return;
                                }
                                chosenUri=uri;
                                chosenMetadata=metadata;
                                chosenSong=pinned;
                                send("file",json("ok",true,"name",displayName(uri),
                                    "message",answer.message));
                            });
                        },"celikom-upload-preflight").start();
                    });
                }catch(IllegalArgumentException invalid) {
                    send("file",json("ok",false));
                    send("upload",json("message",
                        "Подтвердите права на файл и проверьте текущую песню."));
                }
                return;
            case "discard-file":
                if(!uploadBusy) {
                    chosenUri=null;
                    chosenMetadata=null;
                    chosenSong=null;
                }
                return;
            case "upload-submit":
                if(!d.optBoolean("rights",false)) {
                    send("upload",json("status","rights_required",
                        "message","Подтвердите права на аудиофайл перед отправкой."));
                    return;
                }
                if(uploadBusy||inspectingFile||chosenUri==null
                        ||chosenMetadata==null||chosenSong==null) {
                    send("upload",json("status","file_required",
                        "message","Выберите файл и дождитесь проверки его длительности."));
                    return;
                }
                if(!control.hasSession()) {
                    send("upload",json("status","login_required",
                        "message","Войдите в CELIKOM перед отправкой."));
                    return;
                }
                final NativeCurrentSong.Snapshot pinnedUpload=chosenSong;
                final String uploadPublisherId=chosenMetadata.trackId;
                final long uploadOwnerEpoch=control.ownerEpoch();
                boolean exactUploadIdentity=matchesPublisherForAction(
                    pinnedUpload,uploadPublisherId);
                boolean existingUploadGrant=exactUploadIdentity
                    &&(control.hasFreshFileInfoGrant(
                            uploadPublisherId,pinnedUpload.revision)
                    ||control.hasVerifiedCurrentTrackReplacement(uploadPublisherId)
                    ||songState.hasSignedGrantApproval(pinnedUpload,control.ownerEpoch()));
                if(existingUploadGrant) {
                    control.markCurrentCustomerSongVersionApproved(uploadPublisherId,pinnedUpload.revision);
                    // No synthetic NONE: the guarded native action rechecks catalogue status.
                }
                if(!exactUploadIdentity||existingUploadGrant
                        ||!songState.same(pinnedUpload,true)
                        ||!canUploadWindow(pinnedUpload)) {
                    chosenUri=null;chosenMetadata=null;chosenSong=null;
                    send("upload",json("message",
                        "Песня изменилась либо версия уже существует. Выберите файл заново."));
                    refreshWindowSongStatus();
                    return;
                }
                uploadBusy=true;
                // The exact current Source and server ID-B GET were already verified.
                // Do not invalidate them before starting this explicit Upload.
                send("upload-progress",json("stage","idb_wait","percent",0));
                final Uri chosen=chosenUri;
                final NativeCustomerUpload.Metadata metadata=chosenMetadata;
                background.resolveVerifiedContributionForUpload(pinnedUpload,(verified,reason)->{
                    final String trackIdB=verified==null?null:verified.trackIdB;
                    if(trackIdB==null) {
                        uploadBusy=false;
                        traceSuggestion("UPLOAD_IDB_REUSE","REJECTED",
                            reason==null?"NO_CURRENT_VERIFIED_GET":reason);
                        boolean stale="TRACK_OR_ACCOUNT_CHANGED".equals(reason);
                        boolean exists="SERVER_AUDIO_EXISTS".equals(reason);
                        send("upload",json("status",stale?"track_changed":exists?"track_pending":"idb_unavailable",
                            "message",stale
                                ?"Песня или аккаунт изменились во время проверки. Выберите файл заново."
                                :exists?"Для этой песни уже есть версия на\u00a0проверке или доступная версия."
                                :"Не удалось подтвердить ID песни. Повторите отправку."));
                        if(!exists&&!stale)background.refreshContributionStatusForRead();
                        return;
                    }
                    traceSuggestion("UPLOAD_IDB_REUSE","GET_VERIFIED","AUDIO_NONE");
                    if(uploadOwnerEpoch!=control.ownerEpoch()
                            ||chosenUri!=chosen||chosenMetadata!=metadata
                            ||chosenSong!=pinnedUpload
                            ||!songState.same(pinnedUpload,true)
                            ||!matchesPublisherForAction(pinnedUpload,uploadPublisherId)
                            ||!canUploadWindow(pinnedUpload)
                            ||!background.currentSuggestSourceMatches(pinnedUpload,verified)) {
                        uploadBusy=false;
                        send("upload",json("status","track_changed",
                            "message","Песня изменилась во время подготовки отправки."));
                        return;
                    }
                    final NativeCustomerUpload.Metadata contributionMetadata;
                    try {
                        contributionMetadata=new NativeCustomerUpload.Metadata(
                            trackIdB,metadata.artist,metadata.title,metadata.album,
                            pinnedUpload.durationText(),true);
                    } catch(IllegalArgumentException invalid) {
                        uploadBusy=false;
                        send("upload",json("status","idb_unavailable",
                            "message","Не удалось подтвердить данные песни."));
                        return;
                    }
                    control.customerUpload(activity,chosen,contributionMetadata,
                    ()->songState.same(pinnedUpload,true)
                        &&matchesPublisherForAction(pinnedUpload,uploadPublisherId)
                        &&background.currentSuggestSourceMatches(pinnedUpload,verified)
                        &&canUploadWindow(pinnedUpload)
                        &&!control.hasFreshFileInfoGrant(
                            uploadPublisherId,pinnedUpload.revision)
                        &&!control.hasVerifiedCurrentTrackReplacement(uploadPublisherId)
                        &&!songState.hasSignedGrantApproval(pinnedUpload,control.ownerEpoch()),
                    (stage,percent)->ui.post(()->{
                        if(uploadBusy&&uploadOwnerEpoch==control.ownerEpoch()
                                &&songState.same(pinnedUpload,true))
                            send("upload-progress",json("stage",stage,"percent",percent));
                    }),
                    (result,error)->{
                    uploadBusy=false;
                    chosenUri=null;
                    chosenMetadata=null;
                    chosenSong=null;
                    // A late upload response must not update a different owner/song.
                    if(uploadOwnerEpoch!=control.ownerEpoch()
                            ||!matchesPublisherForAction(pinnedUpload,uploadPublisherId)
                            ||!windowPresence.matches(pinnedUpload.id,
                                pinnedUpload.revision,uploadOwnerEpoch)
                            ||!songState.same(pinnedUpload,true)) {
                        send("upload",json("status","track_changed",
                            "message","Текущая песня или аккаунт изменились."));
                        return;
                    }
                    String status=result==null?"error":result.optString("status","");
                    if(error==null&&result!=null)
                        background.refreshContributionStatus();
                    if(control.hasFreshFileInfoGrant(
                            uploadPublisherId,pinnedUpload.revision)
                            ||control.hasVerifiedCurrentTrackReplacement(uploadPublisherId)
                            ||songState.hasSignedGrantApproval(pinnedUpload,control.ownerEpoch())) {
                        control.markCurrentCustomerSongVersionApproved(uploadPublisherId,pinnedUpload.revision);
                        refreshWindowSongStatus(); // Verify presence after confirmed grant.
                    }
                    else if("pending".equals(status)) {
                        songState.setVersionStatus(pinnedUpload,"pending");
                        windowPresence.markPending(pinnedUpload.id,pinnedUpload.revision,
                            control.ownerEpoch());
                    } else refreshWindowSongStatus();
                    send("upload",json("status",status,
                        "message",describeUpload(error)));
                });
                });
                return;
            case "diagnostics":
                control.checkDiagnosticAccess(status->{
                    if("diagnostics_allowed".equals(status))commands.exportDiagnostics();
                    else {
                        rememberAdminFor(catalogueStatusSessionScope(),false);
                        send("admin",json("allowed",false));
                    }
                });
                return;
            case "admin-check": {
                final long adminEpoch=control.ownerEpoch();
                final String adminScope=catalogueStatusSessionScope();
                final long serial=++adminRequestSerial;
                control.checkDiagnosticAccess(status->{
                    if(!currentAdminRequest(serial,adminEpoch,adminScope))return;
                    boolean allowed="diagnostics_allowed".equals(status);
                    rememberAdminFor(adminScope,allowed);
                    send("admin",json("allowed",allowed));
                });
                return;
            }
            case "admin-ui":
                ExitCallsiteWitness.emitA1481AdminDisplay(
                    d.optBoolean("visible",false),d.optString("reason","UNKNOWN"));
                return;
            case "config":
                control.customerPublicConfig((data,error)->{
                    if(data!=null)send("config",data);
                });
                return;
            case "benefits":
                if(!control.hasSession())return;
                final long benefitsOwnerEpoch=control.ownerEpoch();
                control.customerGet("referrals",(data,error)->{
                    if(benefitsOwnerEpoch!=control.ownerEpoch()||!control.hasSession())return;
                    if(data!=null)updateReferralPanel(data);
                    else send("benefits",json("available",false));
                });
                control.customerGet("rewards",(data,error)->{
                    if(benefitsOwnerEpoch!=control.ownerEpoch()||!control.hasSession())return;
                    if(data==null){send("benefits-rewards",json("available",false));return;}
                    send("benefits-rewards",json("available",true,
                        "earned_contributions",data.optInt("earned_contributions",0),
                        "earned_discount_percent",data.optInt("earned_discount_percent",0),
                        "available_discount_percent",data.optInt("available_discount_percent",0),
                        "carried_discount_percent",data.optInt("carried_discount_percent",0),
                        "pending_contributions",data.optInt("pending_contributions",0),
                        "monthly_cap_percent",data.optInt("monthly_cap_percent",0),
                        "issuance_enabled",data.optBoolean("issuance_enabled",false),
                        "friend_rewards",data.optJSONObject("friend_rewards"),
                        "combined_available_discount_percent",
                        data.optInt("combined_available_discount_percent",0)));
                });
                return;
            case "referral-create":
                if(!control.hasSession())return;
                control.createCustomerReferral((data,error)->updateReferralPanel(data));
                return;
            case "referral-copy":
                if(validatedReferralCode==null)return;
                try {
                    android.content.ClipboardManager clipboard=
                        (android.content.ClipboardManager)activity.getSystemService(
                            android.content.Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                        "CELIKOM",validatedReferralCode));
                    send("notice",json("message","Код приглашения скопирован."));
                }catch(Exception ignored) {
                    send("notice",json("message","Не удалось скопировать код."));
                }
                return;
            case "referral-share":
                if(validatedReferralCode==null)return;
                try {
                    android.content.Intent share=new android.content.Intent(
                        android.content.Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(android.content.Intent.EXTRA_TEXT,
                        "Мой код приглашения в CELIKOM: "+validatedReferralCode);
                    activity.startActivity(android.content.Intent.createChooser(
                        share,"Поделиться CELIKOM"));
                }catch(Exception ignored){
                    send("notice",json("message","Не удалось поделиться кодом."));
                }
                return;
            case "profile":
                if(control.hasSession())control.customerGet("auth/me",(user,error)->{
                    if(user!=null)send("profile",user);
                });
                return;
            case "subscription":
                if(control.hasSession())control.customerGet("subscription",(data,error)->{
                    if(data!=null)send("subscription",data);
                });
                return;
            default: return;
        }
    }

    /** Only backend-issued 32-hex referral codes are ever shared. */
    private void updateReferralPanel(JSONObject data) {
        if(data==null)return;
        String code=data.optString("code","");
        validatedReferralCode=code.matches("[A-Fa-f0-9]{32}")?code:null;
        send("benefits",json("available",true,
            "code",validatedReferralCode==null?"":validatedReferralCode,
            "registered",data.optInt("registered_count",0)));
    }

    private String displayName(Uri uri) {
        try(android.database.Cursor cursor=activity.getContentResolver()
                .query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                    null,null,null)) {
            if(cursor!=null && cursor.moveToFirst()) {
                String name=cursor.getString(0);
                if(name!=null && name.length()>120)name=name.substring(0,120);
                if(name!=null)return name;
            }
        }catch(Exception ignored){}
        return "Выбранный аудиофайл";
    }

    private static String describeUpload(String status) {
        if("upload_too_large".equals(status))return "Файл больше 30\u00a0МиБ. Выберите файл меньшего размера.";
        if("mp3_required".equals(status)||"audio_format_required".equals(status)
                ||"invalid_audio".equals(status)||"invalid_mp3".equals(status))
            return "Не удалось проверить аудиофайл. Выберите настоящий MP3 или M4A (AAC).";
        if("uploads_disabled".equals(status))return "Приём файлов отключён.";
        if("access_denied".equals(status))return "Нужен действующий доступ CELIKOM.";
        if("track_conflict".equals(status)||"track_pending".equals(status))
            return "Версия уже есть или ожидает модерации.";
        if("track_changed".equals(status))return "Текущая песня изменилась. Выберите файл заново.";
        if("file_permission_denied".equals(status)||"file_unavailable".equals(status))
            return "Не удалось прочитать файл. Разрешите доступ или выберите другой.";
        if("rate_limited".equals(status))return "Лимит загрузок исчерпан.";
        if("login_required".equals(status))return "Войдите в CELIKOM.";
        if("cancelled".equals(status))return "Загрузка отменена после смены аккаунта.";
        return "Не удалось загрузить. Проверьте данные и сеть.";
    }
}
