<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
use Celikom\Website\AndroidOwnerReleaseInfo;

$dir=sys_get_temp_dir().'/celikom-a1-owner-'.bin2hex(random_bytes(6));
mkdir($dir,0700);
$reader=new AndroidOwnerReleaseInfo($dir);
$checks=0;
$check=static function(bool $ok,string $label)use(&$checks):void{
    if(!$ok)throw new RuntimeException('FAIL '.$label);
    ++$checks;echo 'PASS '.$label."\n";
};
$write=static function(string $p,string $bytes):void{file_put_contents($p,$bytes);chmod($p,0644);};
$publish=static function(int $code)use($dir,$write):array{
    $apk=str_repeat('a',1048576);
    $sha=hash('sha256',$apk);
    $immutable=$dir.'/CELIKOM-A1-owner-'.$code.'-'.$sha.'.apk';
    $write($immutable,$apk);
    if(file_exists($dir.'/CELIKOM-A1-owner-latest.apk'))unlink($dir.'/CELIKOM-A1-owner-latest.apk');
    link($immutable,$dir.'/CELIKOM-A1-owner-latest.apk');
    $m=[
        'schemaVersion'=>1,'enabled'=>true,'channel'=>'owner',
        'packageName'=>'pro.celikom.yandex.nativeclonelab',
        'signerSha256'=>'048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf',
        'versionCode'=>$code,'versionName'=>($code>=24025630?'100.'.max(0,$code-24025628):(string)$code),'sizeBytes'=>strlen($apk),
        'apkSha256'=>$sha,'minSdk'=>29,
        'apkUrl'=>'https://celikom.com/downloads/android/a1-owner/'.$code.'-'.$sha.'.apk',
        'notesRu'=>'Тестовая версия CELIKOM'
    ];
    $write($dir.'/a1-owner.json',json_encode($m,JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR));
    return [$m,$immutable];
};
try{
    $check($reader->version()===null,'no owner APK never shown');
    [$m,$apk]=$publish(24025629);
    $check($reader->version()==='100.1','legacy owner manifest maps to friendly version');
    $m['channel']='stable';
    $write($dir.'/a1-owner.json',json_encode($m,JSON_THROW_ON_ERROR));
    $check($reader->version()===null,'stable cannot masquerade as owner test');
    $m['channel']='owner';
    $m['signerSha256']=str_repeat('f',64);
    $write($dir.'/a1-owner.json',json_encode($m,JSON_THROW_ON_ERROR));
    $check($reader->version()===null,'wrong owner signer denied');
    $m['signerSha256']='048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf';
    $write($dir.'/a1-owner.json',json_encode($m,JSON_THROW_ON_ERROR));
    unlink($dir.'/CELIKOM-A1-owner-latest.apk');
    $write($dir.'/CELIKOM-A1-owner-latest.apk',str_repeat('b',1048576));
    $check($reader->version()===null,'latest owner link cannot point at different APK');
    [$m,$apk]=$publish(24025630);
    $check($reader->version()==='100.2','next private version updates friendly label');
    unlink($dir.'/a1-owner.json');
    symlink($dir.'/CELIKOM-A1-owner-latest.apk',$dir.'/a1-owner.json');
    $check($reader->version()===null,'symlink metadata not trusted');
}finally{
    foreach(glob($dir.'/*')?:[] as $file)unlink($file);
    rmdir($dir);
}
echo 'ANDROID_OWNER_RELEASE_INFO_PASS '.$checks."\n";
