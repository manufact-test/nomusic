# A1-562: 100.38 / 24025666 private owner candidate version guard; no product-source change.
# A1-562: rerun CI after preserving the exact DataSource in the A1-512 late-join lookup.
# A1-562: rerun CI after fixing the manual scheduler's task/delay pairing in the wake-up regression.
# A1-562: source-only verification checkpoint after the 90-second pending-read expiry test correction.
#!/usr/bin/env python3
"""A1-498: diagnostic-only OTA recovery, never touches the audio path."""
import json,re,subprocess,unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")
NOTIFICATION=(SRC/"NativeCelikomNotification.java").read_text(encoding="utf-8")
SONG=(SRC/"NativeCurrentSong.java").read_text(encoding="utf-8")
PRESENCE=(SRC/"NativeWindowSongPresence.java").read_text(encoding="utf-8")
WITNESS=(SRC/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
STAGE=(SRC/"StageBAudioEvidence.java").read_text(encoding="utf-8")
BUILDER=(ROOT/"ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
GATE=(ROOT/"ci/a1_497_prebuild_gate.py").read_text(encoding="utf-8")
OWNER_WORKFLOW=(ROOT.parents[1]/".github/workflows/android-a1-497-owner-private.yml").read_text(encoding="utf-8")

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
            'BUILD_ID="A1502_PUBLIC_TRACK_ID_SEPARATION_UI_20261222"',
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
    def test_mobile_owner_panels_use_compact_spacing_and_full_width_green_update_progress(self):
        for needle in (
            '[data-update-panel][open]',
            '[data-auth-panel][open]',
            '[data-support-panel][open]',
            '[data-auth-promo-panel][open]',
            'gap:4px!important',
            '[data-update-panel] > .support-content',
            '[data-support-panel] > .support-content',
            'padding-top:4px!important',
            '[data-auth-panel] > .account-content',
            'padding-top:2px!important',
            '[data-auth-signed] details',
            'margin:2px 0!important',
            '[data-auth-promo-panel] > form',
            'margin-top:4px!important',
            '[data-update-progress]',
            'width:100%!important',
            '::-webkit-progress-value',
            'linear-gradient(90deg,#66e0bf 0%,#8fffd2 100%)',
            'data-app-version',
        ):
            self.assertIn(needle, WEB, needle)
        status = WEB.split('[data-update-panel] [data-update-note] {', 1)[1].split('}', 1)[0]
        for declaration in ('width:100%!important', 'max-width:none!important',
                            'justify-self:stretch!important', 'margin:0!important', 'text-wrap:wrap!important',
                            'overflow-wrap:normal!important', '-webkit-hyphens:none!important'):
            self.assertIn(declaration, status)

    def test_friendly_app_version_and_progress_markup(self):
        self.assertIn('static String displayVersion(long code)',UPDATER)
        self.assertIn('Math.max(0L,code-24025628L)',UPDATER)
        self.assertIn('return "100."+minor;',UPDATER)
        self.assertIn('Доступна новая версия "+displayVersion(next.code)',UPDATER)
        self.assertIn('BUILD_ID="A1502_PUBLIC_TRACK_ID_SEPARATION_UI_20261222"',UPDATER)
        self.assertIn('appVersionFooter()',WEB)
        self.assertIn('NativeOwnerUpdateCenter.displayVersion(info.getLongVersionCode())',WEB)
        self.assertIn('data-app-version',WEB)
        html_line=next(line for line in WEB.splitlines() if 'private static final String UPDATE_HTML =' in line)
        html=json.loads(html_line.split('= ',1)[1].rstrip(';'))
        self.assertIn('aria-label="Загрузка обновления"',html)
        css_line=next(line for line in WEB.splitlines() if 'private static final String MOBILE_CSS =' in line)
        css=json.loads(css_line.split('= ',1)[1].rstrip(';'))
        self.assertIn('width:100%!important',css)
        self.assertIn('accent-color:#66e0bf!important',css)
        self.assertIn('::-webkit-progress-bar',css)
        self.assertIn('::-webkit-progress-value',css)
        self.assertIn('::-moz-progress-bar',css)
        self.assertEqual(f"100.{max(0,24025629-24025628)}","100.1")
        self.assertEqual(f"100.{max(0,24025630-24025628)}","100.2")
        self.assertEqual(f"100.{max(0,24025631-24025628)}","100.3")
        self.assertEqual(f"100.{max(0,24025632-24025628)}","100.4")
        self.assertEqual(f"100.{max(0,24025633-24025628)}","100.5")
        self.assertEqual(f"100.{max(0,24025635-24025628)}","100.7")
        self.assertIn('Обновление готово. Подтвердите установку в\\u00A0окне\\u00A0Android.',UPDATER)
        self.assertIn('CELIKOM "+',WEB)
        self.assertNotIn("Версия CELIKOM",WEB)
        self.assertIn("new Notification.BigTextStyle()",NOTIFICATION)
        self.assertNotIn("new Notification.MediaStyle()",NOTIFICATION)
        self.assertIn("ic_menu_send",NOTIFICATION)
        self.assertIn("ic_menu_upload",NOTIFICATION)
        self.assertIn("String exact=state.hasPublisherIdentity()?state.publisherTrackId:null;",NOTIFICATION)
        self.assertIn("String catalogueId=catalogue.publisherForStatus(",NOTIFICATION)
        self.assertIn("String idFromMediaUri=NativeYandexTrackLink.trackId(mediaUri);",SONG)
        self.assertIn('currentTrackFallbackId',PRESENCE)
        self.assertIn('view=new View("checking",true,"")',PRESENCE)


    def test_a1_509_public_track_id_candidates_are_observed_without_changing_id_a(self):
        for needle in (
            'A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223',
            'event=A1_PUBLIC_TRACK_ID_CANDIDATE',
            'MEDIASESSION_MEDIA_ID',
            'MEDIASESSION_MEDIA_URI',
            'FILEINFO_API_ARGUMENT',
            'FILEINFO_RESPONSE_URL',
            'FILEINFO_STRICT_CURRENT_JOIN',
            'TCA_CREATOR_CONSTRUCTOR_KEY',
            'ORIGINAL_TRACK_SOURCE_CREATOR_ID',
            'MEDIAITEM_MEDIA_ID',
            'MEDIAITEM_METADATA_TRACK_ID',
            'MEDIAITEM_METADATA_MEDIA_ID',
            'MEDIAITEM_REQUEST_URI',
            'MEDIAITEM_LOCAL_URI',
            'MEDIAITEM_METADATA_EXTRAS',
            'MEDIAITEM_REQUEST_EXTRAS',
            'appendLocalDiagnosticEvent(line)',
            'NativeYandexTrackLink.trackId',
            'NativeYandexTrackLink.isPublicTrackId',
        ):
            self.assertIn(needle,WITNESS,needle)
        self.assertIn('NativeCurrentSong.Metadata parsed=NativeCurrentSong.Metadata.from(',WITNESS)
        self.assertIn('CURRENT_CUSTOMER_SONG.setPublisherTrackId(',WITNESS)
        self.assertIn('publisherForStatus(',PRESENCE)
        self.assertIn('private boolean canSuggestWindow(',WEB)
        self.assertIn('private boolean canUploadWindow(',WEB)
        self.assertNotIn('A1_PUBLIC_TRACK_ID_CANDIDATE',SONG)
        self.assertNotIn('A1_PUBLIC_TRACK_ID_CANDIDATE',PRESENCE)
        self.assertNotIn('A1_PUBLIC_TRACK_ID_CANDIDATE',WEB)

    def test_a1_512_idb_uses_the_same_exact_selected_mediaitem_and_track_bound_issuer(self):
        for needle in (
            'NativeYandexTrackLink.isPublicTrackId(identity.creatorKey)',
            'StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(',
            'A1513IdBReadOnlyWitness.isExactSameTrackIssuerEvidence(issuerEvidenceStatus)',
            'identity.setterEpoch',
            'event=A1_IDB_EXACT_CURRENT_TRACK_CREATOR_JOIN',
            'proof=EXACT_CURRENT_PERIOD_SOURCE_TRACK_CREATOR_KEY_AND_MEDIAITEM_LINK',
            'fileinfo_issuer_status=',
            'fileinfo_issuer_id=',
            'String fileInfoId=exactTrackBoundIssuer?resolution.issuerId:null;',
            '"IDB_CONFIRMED_FILEINFO_"+fileInfoStatus;',
            '"IDB_CONFIRMED_SIGNED_ORIGINAL_SOURCE_NO_FILEINFO"',
            '"EXACT_SOURCE_TRACK_NO_FILEINFO".equals(fileInfoStatus)',
            '"EXACT_SOURCE_TRACK_ONLY".equals(resolution.status)',
        ):
            self.assertIn(needle,WITNESS,needle)
        for needle in (
            'resolution.selectedMediaItem==selectedMediaItem',
            'resolution.period==period',
            'resolution.parentItem!=null',
            'resolution.originalChild!=null',
            'resolution.descriptor!=null',
            'resolution.dataSource!=null',
            'resolution.setterEpoch==identity.setterEpoch',
            'resolution.issuerEvidenceExact',
            'identity.creatorKey.equals(resolution.setterId)',
        ):
            self.assertIn(needle,STAGE,needle)
        bind = WITNESS.split(
            'private static String tryBindA1512LateIdBForCurrentSource(', 1
        )[1].split('private static String reconcileA1512LateIdBForLiveCurrentSource()', 1)[0]
        join = WITNESS.split(
            'private static void emitCurrentPeriodSourceTrackIdJoin(', 1
        )[1].split('private static final Object A1_513_IDB_COVERAGE_LOCK', 1)[0]
        self.assertNotIn('currentExactSourceMediaItemWitness()', bind)
        self.assertNotIn('STAGE_B_AUDIO.classifyA1513IdBCurrentPeriodItem(', bind)
        self.assertNotIn('STAGE_B_AUDIO.exactCurrentSourceIdentity(', bind)
        self.assertNotIn('STAGE_B_AUDIO.exactCurrentSourceIdentity(', join)
        self.assertIn('StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(', bind)
        self.assertIn('StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(', join)
        self.assertIn('EXACT_SELECTED_MEDIAITEM_IDB_RESOLUTION', join)
        self.assertIn('String fileInfoId=exactTrackBoundIssuer?resolution.issuerId:null;', bind)
        self.assertIn('idbResolution==null?null:idbResolution.issuerId', join)
        self.assertIn('fileInfoId.equals(join.fileInfoId)', WITNESS)
        self.assertNotIn('identity.creatorKey.equals(fileInfoId)',WITNESS)
        self.assertIn('selectedMediaItem,idbResolution', WITNESS)
        self.assertNotIn('A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH', WITNESS)
        self.assertNotIn('return "NO_RECENT_FILEINFO_ISSUER"',WITNESS)
        self.assertNotIn('return "ISSUER_KEY_MISMATCH"',WITNESS)

    def test_a1_525_factory_reason_is_not_truncated_by_64char_diagnostic_cap(self):
        prefix="ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_"
        self.assertIn('status.substring(', WITNESS)
        self.assertIn('"ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_".length()', WITNESS)
        self.assertIn('A1_525_IDB_FACTORY_FIELD_PROBE', WITNESS)
        self.assertLessEqual(len("INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE"),64)
        self.assertGreater(len(prefix+"INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE"),64)

    def test_a1_615_source_origin_diagnostic_higher_code_build_is_monotonic_and_not_public(self):
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025703'",OWNER_WORKFLOW)
        self.assertIn('int(version_code) > 24025702',OWNER_WORKFLOW)
        self.assertIn('A1-584',OWNER_WORKFLOW)  # historical fixes retained
        self.assertIn('A1-585',OWNER_WORKFLOW)  # historical fixes retained
        self.assertIn('A1-588',OWNER_WORKFLOW)
        self.assertIn('A1-589',OWNER_WORKFLOW)
        self.assertIn('higher-versionCode private UPDATE_EXISTING build',OWNER_WORKFLOW)
        self.assertNotIn('same-versionCode rebuild',OWNER_WORKFLOW)
        self.assertIn('no first-install or public release',OWNER_WORKFLOW)
        self.assertIn('private Floki intake is staging only',OWNER_WORKFLOW)
        self.assertIn('100.50',OWNER_WORKFLOW)
        self.assertIn('100.49',OWNER_WORKFLOW)
        self.assertIn('24025659',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025664)',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025665)',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025666)',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025667)',BUILDER)
        self.assertIn('(A1_502_MAIN_BRANCH, 24025670)',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025671)',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025673)',BUILDER)  # previous private candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025676)',BUILDER)  # previous candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025677)',BUILDER)  # previous candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025678)',BUILDER)  # previous candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025679)',BUILDER)  # previous candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025680)',BUILDER)  # previous A1-586 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025681)',BUILDER)  # previous A1-587 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025682)',BUILDER)  # prior A1-588 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025683)',BUILDER)  # prior A1-589 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025684)',BUILDER)  # previous A1-591 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025685)',BUILDER)  # prior A1-592 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025686)',BUILDER)  # prior A1-593 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025687)',BUILDER)  # prior A1-594 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025688)',BUILDER)  # previous A1-598 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025690)',BUILDER)  # installed A1-600 base
        self.assertIn('(A1_502_MAIN_BRANCH, 24025691)',BUILDER)  # previous A1-601 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025692)',BUILDER)  # previous A1-602 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025693)',BUILDER)  # previous A1-603 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025694)',BUILDER)  # previous A1-604 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025696)',BUILDER)  # previous A1-607/608 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025697)',BUILDER)  # previous A1-609/610 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025698)',BUILDER)  # previous A1-611 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025699)',BUILDER)  # previous A1-612 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025700)',BUILDER)  # previous A1-613 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025701)',BUILDER)  # previous A1-614 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025702)',BUILDER)  # previous A1-615 candidate
        self.assertIn('(A1_502_MAIN_BRANCH, 24025703)',BUILDER)  # current A1-616 candidate
        version_guard=next(line for line in BUILDER.splitlines() if 'int(VERSION) in (' in line)
        self.assertIn('24025664',version_guard)
        self.assertIn('24025665',version_guard)
        self.assertIn('24025666',version_guard)
        self.assertIn('24025667',version_guard)
        self.assertIn('24025668',version_guard)
        self.assertIn('24025670',version_guard)
        self.assertIn('24025671',version_guard)
        self.assertIn('24025673',version_guard)
        self.assertIn('24025676',version_guard)
        self.assertIn('24025677',version_guard)
        self.assertIn('24025678',version_guard)
        self.assertIn('24025679',version_guard)
        self.assertIn('24025680',version_guard)
        self.assertIn('24025681',version_guard)
        self.assertIn('24025682',version_guard)
        self.assertIn('24025683',version_guard)
        self.assertIn('24025684',version_guard)
        self.assertIn('24025685',version_guard)
        self.assertIn('24025686',version_guard)
        self.assertIn('24025687',version_guard)
        self.assertIn('24025688',version_guard)
        self.assertIn('24025689',version_guard)
        self.assertIn('24025690',version_guard)
        self.assertIn('24025691',version_guard)
        self.assertIn('24025692',version_guard)
        self.assertIn('24025693',version_guard)
        self.assertIn('24025694',version_guard)
        self.assertIn('24025695',version_guard)
        self.assertIn('24025696',version_guard)
        self.assertIn('24025697',version_guard)
        self.assertIn('24025698',version_guard)
        self.assertIn('24025699',version_guard)
        self.assertIn('24025700',version_guard)
        self.assertIn('24025702',version_guard)
        self.assertIn('24025703',version_guard)
        self.assertIn('24025659',GATE)
        self.assertIn('24025671',GATE)
        self.assertIn('candidate_versionCode":24025703',GATE)
        self.assertIn('10075-24025703-update-existing-private-encrypted',OWNER_WORKFLOW)
        self.assertIn('PLAINTEXT_APK_MUST_NOT_BE_UPLOADED',OWNER_WORKFLOW)
        self.assertIn('openssl cms -encrypt -binary -aes-256-cbc',OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_DELIVERY_MODE: 'UPDATE_EXISTING'",OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'",OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_FIRST_INSTALL_PRIVATE: '0'",OWNER_WORKFLOW)
        self.assertIn("устанавливать ТОЛЬКО поверх установленной CELIKOM 100.74",OWNER_WORKFLOW)
        self.assertNotIn('Review deployments',OWNER_WORKFLOW)
        self.assertNotIn('24025640',UPDATER)
        self.assertIn('готово к\u00a0установке.',UPDATER)

    def test_a1_542_build_uses_sha256_pinned_local_temurin_when_api_is_unavailable(self):
        self.assertIn("distribution: jdkfile",OWNER_WORKFLOW)
        self.assertIn("jdkFile: ${{ runner.temp }}/temurin-17.0.21-aarch64.tar.gz",OWNER_WORKFLOW)
        self.assertIn("1d808f4b558e9de63d8ba3ead21ffc8b9de204894eff3c19d52c1480aa17cc58",OWNER_WORKFLOW)
        self.assertIn("OpenJDK17U-jdk_aarch64_linux_hotspot_17.0.21.1_2.tar.gz",OWNER_WORKFLOW)
        self.assertIn("jdkFile: ${{ runner.temp }}/temurin-21.0.13-aarch64.tar.gz",OWNER_WORKFLOW)
        self.assertIn("8c72816a6b308842d5ed1f13e5826b69c567da4784f7238d7e800efa71fe54b1",OWNER_WORKFLOW)
        self.assertIn("OpenJDK21U-jdk_aarch64_linux_hotspot_21.0.13.1_2.tar.gz",OWNER_WORKFLOW)

    def test_a1_562_late_signed_track_recheck_is_bounded_and_joins_a1512(self):
        pending=(SRC/"A1513IdBReadOnlyWitness.java").read_text(encoding="utf-8")
        for marker in ("MAX_PENDING_SOURCE_READS=16",
                       "PENDING_SOURCE_READ_MAX_AGE_MS=90_000L",
                       "final class A1562PendingSourceReadWakeup",
                       "DEFAULT_RECHECK_INTERVAL_MS=1_000L"):
            self.assertIn(marker,pending)
        for marker in ("inspectA1562SignedPendingSourceRead",
                       "exactSignedOriginalTrackMetadata(track,album)",
                       "PENDING_DATASOURCE_MISMATCH",
                       "PENDING_SIGNED_TRACK_OWNER_SETTER_ID_CONFLICT"):
            self.assertIn(marker,STAGE)
        for marker in ("A1_562_IDB_CURRENT_READ_LATE_PROOF",
                       "recordA1562PendingSignedReadJoin(",
                       "A1_562_IDB_CURRENT_READ_A1512_JOIN",
                       "STAGE_B_AUDIO.consumeA1562PendingSourceRead(pending)",
                       "proof.dataSource!=actualDataSource",
                       "proof.epoch!=pending.setterEpoch"):
            self.assertIn(marker,WITNESS+pending)
        method=STAGE.split(
            "synchronized A1562SourceReadProof inspectA1562SignedPendingSourceRead(",1)[1].split(
            "synchronized CurrentPeriodSourceTrackId inspectCurrentPeriodSourceTrackId(",1)[0]
        self.assertNotIn("MediaSession",method)
        self.assertNotIn("MediaItem",method)
        for marker in ("final Object periodOrHolder,source,track,wrapper,album,mediaItem,dataSource;",
                       "join.dataSource==selectedReadDataSource",
                       "existing.dataSource==dataSource",
                       "findA1562SignedReadJoin(after,identity,justReadDataSource)",
                       "selectedReadDataSource==null"):
            self.assertIn(marker,WITNESS)

if __name__=="__main__":unittest.main()
