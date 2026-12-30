<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
use Celikom\Website\AndroidReleaseInfo;
use Celikom\Website\CmsV10OwnerMotion;

$base=sys_get_temp_dir().'/celikom-a1-release-'.bin2hex(random_bytes(6));
mkdir($base,0700);
mkdir($base.'/versions',0755);
$reader=new AndroidReleaseInfo($base);
$checks=0;
$check=static function(bool $truth,string $name)use(&$checks):void{
    if(!$truth)throw new RuntimeException('FAIL '.$name);
    ++$checks;
    echo 'PASS '.$name."\n";
};
$write=static function(string $p,string $bytes):void{file_put_contents($p,$bytes);chmod($p,0644);};
$site=dirname(__DIR__);
try {
    $check($reader->version()===null,'unpublished stable gives no download');
    $markup=file_get_contents($site.'/app/Templates/site-v10.html');
    $check(is_string($markup),'site fixture exists');
    $html=CmsV10OwnerMotion::apply($markup,null,$reader);
    $check(str_contains($html,'Скачать для Android — после публикации') &&
        !str_contains($html,'href="/downloads/android/CELIKOM-Android-stable.apk"'),
        'test APK never appears as public download');

    $publish=static function(int $code)use($base,$write):array{
        $payload=str_pad('verified-test-'.$code,1000000,'z');
        $sha=hash('sha256',$payload);
        $immutable=$base.'/versions/'.$code.'-'.$sha.'.apk';
        $write($immutable,$payload);
        $generic=$base.'/CELIKOM-Android-stable.apk';
        if(file_exists($generic))unlink($generic);
        link($immutable,$generic);
        $data=['schemaVersion'=>1,'enabled'=>true,'channel'=>'stable',
            'packageName'=>'pro.celikom.yandex.nativeclonelab',
            'signerSha256'=>'048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf',
            'versionCode'=>$code,'versionName'=>($code>=24025630?'100.'.max(0,$code-24025628):(string)$code),'minSdk'=>24,
            'sizeBytes'=>strlen($payload),'apkSha256'=>$sha,
            'apkUrl'=>'https://celikom.com/releases/android/a1/'.$code.'-'.$sha.'.apk',
            'notesRu'=>($code>=24025630?'':'Обновление CELIKOM')];
        $write($base.'/a1-stable.json',json_encode($data,JSON_THROW_ON_ERROR|JSON_UNESCAPED_UNICODE));
        $receipt=['schema'=>1,'channel'=>'stable','https_verified'=>true,
            'versionCode'=>$code,'versionName'=>$data['versionName'],'sha256'=>$sha,'sizeBytes'=>strlen($payload)];
        $write($base.'/accepted.json',json_encode($receipt,JSON_THROW_ON_ERROR));
        return [$data,$receipt,$immutable];
    };
    [$manifest,$receipt,$immutable]=$publish(24025629);
    $check($reader->version()==='100.1','legacy stable manifest maps to friendly version');
    $html=CmsV10OwnerMotion::apply($markup,null,$reader);
    $check(str_contains($html,'href="/downloads/android/CELIKOM-Android-stable.apk"')
        && str_contains($html,'CELIKOM для Android 100.1')
        && str_contains($html,'Скачать для Windows'),
        'new Android card does not replace Windows');

    $write($base.'/accepted.json',json_encode([...$receipt,'https_verified'=>false]));
    $check($reader->version()===null,'unverified HTTPS fails closed');
    $write($base.'/accepted.json',json_encode($receipt));
    $write($base.'/a1-stable.json',json_encode([...$manifest,'apkSha256'=>str_repeat('f',64)]));
    $check($reader->version()===null,'fake digest fails closed');
    $write($base.'/a1-stable.json',json_encode($manifest));
    unlink($base.'/CELIKOM-Android-stable.apk');
    $write($base.'/CELIKOM-Android-stable.apk',str_repeat('a',1000000));
    $check($reader->version()===null,'wrong generic APK cannot be advertised');
    unlink($base.'/CELIKOM-Android-stable.apk');
    link($immutable,$base.'/CELIKOM-Android-stable.apk');
    [$new,$newReceipt,$newFile]=$publish(24025630);
    $check($reader->version()==='100.2','next accepted release changes immediately');
    $write($base.'/accepted.json',json_encode($receipt));
    $check($reader->version()===null,'mixed acceptance and manifest hidden');
    $write($base.'/accepted.json',json_encode($newReceipt));
    unlink($base.'/accepted.json');
    symlink($base.'/versions',$base.'/accepted.json');
    $check($reader->version()===null,'symlink receipt rejected');
} finally {
    $it=new RecursiveIteratorIterator(new RecursiveDirectoryIterator($base,FilesystemIterator::SKIP_DOTS),RecursiveIteratorIterator::CHILD_FIRST);
    foreach($it as $file){if($file->isDir()&&!$file->isLink())rmdir($file->getPathname());else unlink($file->getPathname());}
    rmdir($base);
}
echo 'ANDROID_A1_RELEASE_INFO_PASS '.$checks."\n";
