#!/usr/bin/env python3
"""A1-498: diagnostic-only OTA recovery, never touches the audio path."""
import json,re,subprocess,unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")

class RecoverFromSilentOtaCheck(unittest.TestCase):
    def test_errors_are_classified_without_sensitive_details(self):
        for needle in ('checkFailureMessage(String phase,Exception failure)',
                       'failureReason(String phase,Exception failure)',
                       'String phase="signature";','phase="feed";',
                       'ensureSigner(app);','Offer next=readOffer(app);',
                       'check phase=signature started','check phase=signature passed',
                       'check phase=feed started','feed HTTP status=',
                       'class SignerFailure extends SecurityException',
                       'PACKAGE_NAME','PACKAGE_NOT_FOUND','PACKAGE_LOOKUP_DENIED',
                       'PACKAGE_INFO_MISSING','SYSTEM_PACKAGE_SERVICE_MISSING','SYSTEM_PACKAGE_LOOKUP_FAILED','INSTALLED_APK_PATH_MISSING',
                       'INSTALLED_APK_PATH_SHADOWED','APK_FILE_INVALID',
                       'APK_SIGNATURE_INVALID','SIGNER_COUNT','DIGEST_ERROR','CERT_MISMATCH',
                       'new ApkVerifier.Builder(apk).build().verify()',
                       'result.isVerified()','result.getSignerCertificates()',
                       'hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',
                       'SYSTEM_SIGNER_API_UNAVAILABLE','SYSTEM_SIGNER_QUERY_FAILED',
                       'diagnostic("SYSTEM_SIGNER_CHECK","PASS","PIN_MATCH")',
                       'new HttpStatusFailure(httpStatus)',
                       'U01-PKG','U01-NOT-FOUND','U01-LOOKUP','U01-INFO',
                       'U01-SYSTEM','U01-SYSTEM-LOOKUP','U01-APK-PATH','U01-APK-SOURCE','U01-APK-FILE',
                       'U01-APK-SIGNATURE','U01-SIGNER-COUNT','U01-DIGEST','U01-CERT','U11','U12','U13','U14-JSON',
                       'U14-MANIFEST','U15-H','U15-IO','U15-OTHER'):
            self.assertIn(needle,UPDATER,needle)
        self.assertNotIn('failure.printStackTrace(',UPDATER)
        self.assertNotIn('failure.getMessage()',UPDATER)
        self.assertNotIn('Log.w("CELIKOM_OTA",failure)',UPDATER)
        self.assertNotIn('actual+',UPDATER)
        self.assertNotIn('import android.content.pm.Signature;',UPDATER)
        self.assertNotIn('info.signingInfo.getApkContentsSigners()',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNING_CERTIFICATES',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNATURES',UPDATER)
        self.assertNotIn('getPackageInfo(PACKAGE,signingFlag())',UPDATER)

    def test_signer_verification_uses_system_package_manager_and_apksig_archive_gate(self):
        gradle=(ROOT/"exit-callsite-witness-module/app/build.gradle.kts").read_text(encoding="utf-8")
        self.assertIn('build-tools/35.0.0/lib/apksigner.jar', gradle)
        self.assertIn('implementation(files(apksignerJar))',gradle)
        self.assertIn('hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',UPDATER)
        self.assertIn('new ApkVerifier.Builder(apk).build().verify()',UPDATER)
        self.assertIn('verifyArchive(app,staging,target);',UPDATER)
        self.assertNotIn('systemApplicationInfo(PACKAGE)',UPDATER)
        self.assertNotIn('hiddenApiInvoke',UPDATER)
        self.assertNotIn('installedApkFile(ctx)',UPDATER)
        self.assertNotIn('getPackageManager().getApplicationInfo(PACKAGE,0)',UPDATER)
        self.assertIn('getPackageArchiveInfo(\n            file.getAbsolutePath(),0)',UPDATER)
        self.assertNotIn('getPackageArchiveInfo(\n            file.getAbsolutePath(),signingFlag())',UPDATER)
        self.assertNotIn('getPackageInfo(PACKAGE,signingFlag())',UPDATER)
        ensure=re.search(r'private static void ensureSigner\(Context ctx\)throws Exception\{(.*?)\n    \}',UPDATER,re.S)
        self.assertIsNotNone(ensure)
        self.assertIn('hasSigningCertificate',ensure.group(1))
        self.assertNotIn('ApkVerifier',ensure.group(1))
        archive=re.search(r'private static void verifyArchive\(Context ctx,File file,Offer next\)throws Exception\{(.*?)\n    \}',UPDATER,re.S)
        self.assertIsNotNone(archive)
        self.assertIn('verifyApkSigner(file)',archive.group(1))
        self.assertIn('SIGNER.equals(actual)',archive.group(1))

    def test_exported_owner_diagnostics_prove_build_and_system_signer_gate(self):
        for needle in (
            'BUILD_ID="A1498_R4_20261221"',
            'diagnostic("BUILD_MARKER","ACTIVE",BUILD_ID)',
            'Class.forName("pro.celikom.a1exitwitness.ExitCallsiteWitness")',
            '"customerSongStatusTraceContext".equals(method.getName())',
            '"emitCustomerSongStatusTrace"',
            'diagnostic("SYSTEM_SIGNER_CHECK","START","CERT_INPUT_SHA256")',
            'diagnostic("SYSTEM_SIGNER_CHECK","PASS","PIN_MATCH")',
            'hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',
            'new ApkVerifier.Builder(apk).build().verify()',
            'diagnostic("CHECK_FAILURE",phase,reason)',
            'diagnostic("FEED_HTTP","STATUS","HTTP_"+httpStatus)',
        ):
            self.assertIn(needle,UPDATER,needle)
        # No raw APK path, canonical path or certificate fingerprint enters the export.
        self.assertNotIn('systemApplicationInfo(PACKAGE)',UPDATER)
        self.assertNotIn('installedApkFile(ctx)',UPDATER)
        self.assertNotIn('hiddenApiInvoke',UPDATER)
        self.assertNotIn('diagnostic("SYSTEM_SIGNER_CHECK","PASS",SIGNER)',UPDATER)
        self.assertNotIn('diagnostic("SIGNER_CHECK","PASS",actual)',UPDATER)
        self.assertNotIn('diagnostic("APKSIG","PASS",actual)',UPDATER)

    def test_mobile_owner_panels_use_compact_top_spacing_and_full_width_update_status(self):
        match = re.search(r'(?m)^    private static final String MOBILE_CSS = ("(?:\\\\.|[^"\\\\])*");
        for needle in ('bridge update-check received',
                       'bridge update-check dispatched',
                       'dispatch update-check accepted',
                       'dispatch update-check skipped reason=panel-not-ready',
                       'callback queued state=',
                       'callback evaluateJavascript started',
                       'callback evaluateJavascript completed',
                       'callback skipped reason=panel-not-ready',
                       'callback skipped reason=panel-not-ready-at-dispatch'):
            self.assertIn(needle,WEB,needle)
        self.assertNotIn('Log.i("CELIKOM_OTA",payload)',WEB)
        self.assertNotIn('Log.w("CELIKOM_OTA",payload)',WEB)
        self.assertNotIn('Log.i("CELIKOM_OTA",email)',WEB)
        self.assertNotIn('Log.i("CELIKOM_OTA",password)',WEB)

    def test_still_pins_exact_signed_stable_and_never_uses_owner_api(self):
        for needle in ('/updates/android/a1-stable.json',
                       'pro.celikom.yandex.nativeclonelab',
                       '048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf',
                       'verifyArchive(app,staging,target);', 'if(!trusted(target.url))',
                       'http.setInstanceFollowRedirects(false)'):
            self.assertIn(needle,UPDATER,needle)
        for forbidden in ('/a1-owner.json','ownerAuthorization','/downloads/android/a1-owner'):
            self.assertNotIn(forbidden,UPDATER,forbidden)

    def test_button_reports_action_even_before_native_response(self):
        m=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(m)
        script=json.loads(m.group(1))
        self.assertIn('status.textContent="Проверяем наличие обновлений…";',script)
        self.assertIn('Нет ответа от проверки обновления',script)
        self.assertIn('button.disabled=false',script)
        runtime=r"""
const vm=require('vm'), assert=require('assert'), fs=require('fs');
const src=fs.readFileSync(0,'utf8');
const handlers={}, actions=[], timeouts={};
let tid=0, prev=0;
function element(){return {hidden:false,disabled:false,textContent:'',value:0,handlers:{},addEventListener(event,fn){this.handlers[event]=fn;}};}
const status=element(), button=element(), download=element(),progress=element();
const section={open:false,querySelector(sel){return {'[data-update-note]':status,'[data-update-check]':button,'[data-update-download]':download,'[data-update-progress]':progress}[sel];},addEventListener(name,fn){handlers[name]=fn;}};
const window={Celikom:{post(action,body){actions.push({action,body});}},celikomNativeResult(name,data){prev++;}};
const ctx={window,document:{querySelector(sel){return sel==='[data-update-panel]'?section:null;}},setTimeout(fn,ms){timeouts[++tid]=fn;return tid;},clearTimeout(id){delete timeouts[id];}};
vm.runInNewContext(src,ctx,{timeout:1000});
button.handlers.click();
assert.match(status.textContent,/Проверяем/);
assert.strictEqual(button.disabled,true);
assert.strictEqual(actions[0].action,'update-check');
window.celikomNativeResult('update-state',{state:'checking',message:'Проверяем…'});
assert.strictEqual(button.disabled,true);
assert.ok(timeouts[tid],'checking response must not cancel the no-response watchdog');
window.celikomNativeResult('update-state',{state:'error',message:'Ошибка подписи CELIKOM (U01)'});
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U01/);
window.celikomNativeResult('other',{});
assert.strictEqual(prev,1);
button.handlers.click();
assert.match(status.textContent,/Проверяем/);
assert.strictEqual(button.disabled,true);
window.celikomNativeResult('update-state',{state:'checking',message:'Проверяем…'});
const latest=tid;timeouts[latest]();
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U16/);
button.handlers.click();
window.Celikom.post=()=>{throw new Error('bridge unavailable');};
button.handlers.click();
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U17/);
console.log('A1498_OTA_BUTTON_IMMEDIATE_RETRY_ERROR_WATCHDOG_PASS');
"""
        p=subprocess.run(["node","-e",runtime],input=script,text=True,capture_output=True,timeout=10)
        self.assertEqual(p.returncode,0,p.stderr)
        self.assertIn("A1498_OTA_BUTTON_IMMEDIATE_RETRY_ERROR_WATCHDOG_PASS",p.stdout)
if __name__=="__main__":unittest.main()
, WEB)
        self.assertIsNotNone(match, "MOBILE_CSS Java string must remain parseable")
        css = json.loads(match.group(1))
        for selector in ('[data-update-panel][open]',
                         '[data-auth-panel][open]',
                         '[data-support-panel][open]',
                         '[data-auth-promo-panel][open]'):
            self.assertIn(selector, css)
        self.assertIn('gap:4px!important', css)
        self.assertIn('[data-update-panel] > .support-content', css)
        self.assertIn('[data-support-panel] > .support-content', css)
        self.assertIn('padding-top:6px!important', css)
        self.assertIn('[data-auth-panel] > .account-content', css)
        self.assertIn('padding-top:2px!important', css)
        self.assertIn('[data-auth-promo-panel] > form', css)
        self.assertIn('margin-top:4px!important', css)
        status = re.search(r'\\[data-update-panel\\] \\[data-update-note\\]\\s*\\{([^}]*)\\}', css)
        self.assertIsNotNone(status, "update status must have a dedicated full-width rule")
        for declaration in ('width:100%!important', 'max-width:none!important',
                            'justify-self:stretch!important', 'text-wrap:wrap!important',
                            'overflow-wrap:normal!important', '-webkit-hyphens:none!important'):
            self.assertIn(declaration, status.group(1))
        # Benefits/friends spacing was already accepted and must remain untouched.
        self.assertNotIn('[data-benefits-panel][open]', css)

    def test_native_bridge_trace_is_safe_and_scoped(self):
        for needle in ('bridge update-check received',
                       'bridge update-check dispatched',
                       'dispatch update-check accepted',
                       'dispatch update-check skipped reason=panel-not-ready',
                       'callback queued state=',
                       'callback evaluateJavascript started',
                       'callback evaluateJavascript completed',
                       'callback skipped reason=panel-not-ready',
                       'callback skipped reason=panel-not-ready-at-dispatch'):
            self.assertIn(needle,WEB,needle)
        self.assertNotIn('Log.i("CELIKOM_OTA",payload)',WEB)
        self.assertNotIn('Log.w("CELIKOM_OTA",payload)',WEB)
        self.assertNotIn('Log.i("CELIKOM_OTA",email)',WEB)
        self.assertNotIn('Log.i("CELIKOM_OTA",password)',WEB)

    def test_still_pins_exact_signed_stable_and_never_uses_owner_api(self):
        for needle in ('/updates/android/a1-stable.json',
                       'pro.celikom.yandex.nativeclonelab',
                       '048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf',
                       'verifyArchive(app,staging,target);', 'if(!trusted(target.url))',
                       'http.setInstanceFollowRedirects(false)'):
            self.assertIn(needle,UPDATER,needle)
        for forbidden in ('/a1-owner.json','ownerAuthorization','/downloads/android/a1-owner'):
            self.assertNotIn(forbidden,UPDATER,forbidden)

    def test_button_reports_action_even_before_native_response(self):
        m=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(m)
        script=json.loads(m.group(1))
        self.assertIn('status.textContent="Проверяем наличие обновлений…";',script)
        self.assertIn('Нет ответа от проверки обновления',script)
        self.assertIn('button.disabled=false',script)
        runtime=r"""
const vm=require('vm'), assert=require('assert'), fs=require('fs');
const src=fs.readFileSync(0,'utf8');
const handlers={}, actions=[], timeouts={};
let tid=0, prev=0;
function element(){return {hidden:false,disabled:false,textContent:'',value:0,handlers:{},addEventListener(event,fn){this.handlers[event]=fn;}};}
const status=element(), button=element(), download=element(),progress=element();
const section={open:false,querySelector(sel){return {'[data-update-note]':status,'[data-update-check]':button,'[data-update-download]':download,'[data-update-progress]':progress}[sel];},addEventListener(name,fn){handlers[name]=fn;}};
const window={Celikom:{post(action,body){actions.push({action,body});}},celikomNativeResult(name,data){prev++;}};
const ctx={window,document:{querySelector(sel){return sel==='[data-update-panel]'?section:null;}},setTimeout(fn,ms){timeouts[++tid]=fn;return tid;},clearTimeout(id){delete timeouts[id];}};
vm.runInNewContext(src,ctx,{timeout:1000});
button.handlers.click();
assert.match(status.textContent,/Проверяем/);
assert.strictEqual(button.disabled,true);
assert.strictEqual(actions[0].action,'update-check');
window.celikomNativeResult('update-state',{state:'checking',message:'Проверяем…'});
assert.strictEqual(button.disabled,true);
assert.ok(timeouts[tid],'checking response must not cancel the no-response watchdog');
window.celikomNativeResult('update-state',{state:'error',message:'Ошибка подписи CELIKOM (U01)'});
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U01/);
window.celikomNativeResult('other',{});
assert.strictEqual(prev,1);
button.handlers.click();
assert.match(status.textContent,/Проверяем/);
assert.strictEqual(button.disabled,true);
window.celikomNativeResult('update-state',{state:'checking',message:'Проверяем…'});
const latest=tid;timeouts[latest]();
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U16/);
button.handlers.click();
window.Celikom.post=()=>{throw new Error('bridge unavailable');};
button.handlers.click();
assert.strictEqual(button.disabled,false);
assert.match(status.textContent,/U17/);
console.log('A1498_OTA_BUTTON_IMMEDIATE_RETRY_ERROR_WATCHDOG_PASS');
"""
        p=subprocess.run(["node","-e",runtime],input=script,text=True,capture_output=True,timeout=10)
        self.assertEqual(p.returncode,0,p.stderr)
        self.assertIn("A1498_OTA_BUTTON_IMMEDIATE_RETRY_ERROR_WATCHDOG_PASS",p.stdout)
if __name__=="__main__":unittest.main()
