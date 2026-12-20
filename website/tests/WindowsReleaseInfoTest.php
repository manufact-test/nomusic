<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
use Celikom\Website\CmsEditor;
use Celikom\Website\CmsV10OwnerMotion;
use Celikom\Website\WindowsReleaseInfo;

$root=sys_get_temp_dir().'/celikom-release-info-'.bin2hex(random_bytes(8));
mkdir($root,0700);
$key=openssl_pkey_new(['private_key_type'=>OPENSSL_KEYTYPE_EC,'curve_name'=>'prime256v1']);
if($key===false)throw new RuntimeException('fixture_key_unavailable');
$details=openssl_pkey_get_details($key);
$public=preg_replace('/-----[^-]+-----|\s/','',$details['key']);
$reader=new WindowsReleaseInfo($root,$public);
$checks=0;
$check=static function(bool $ok,string $label)use(&$checks):void{
    if(!$ok)throw new RuntimeException('FAIL '.$label);
    $checks++;echo 'PASS '.$label."\n";
};
$write=static function(string $path,string $bytes):void{file_put_contents($path,$bytes);chmod($path,0644);};
$publish=static function(string $version,int $sequence)use($root,$key,$write):array{
    $dir=$root.'/versions/'.$version;
    if(!is_dir($dir))mkdir($dir,0755,true);
    $exe='CELIKOM-Windows-'.$version.'.exe';
    $payload=str_pad('published-'.$version,10000,'x');
    $write($dir.'/'.$exe,$payload);
    $data=['schema'=>2,'channel'=>'stable','publisher'=>'CELIKOM','version'=>$version,'sequence'=>$sequence,
        'packageSize'=>strlen($payload),'sha256'=>hash('sha256',$payload),
        'packageUrl'=>'https://celikom.com/CELIKOM/Windows/Updates/stable/'.$version.'/'.$exe];
    $bytes=json_encode($data,JSON_THROW_ON_ERROR|JSON_UNESCAPED_SLASHES);
    if(!openssl_sign($bytes,$sig,$key,OPENSSL_ALGO_SHA256))throw new RuntimeException('sign_fixture');
    foreach(['latest.json'=>$bytes,'latest.json.sig'=>$sig] as $name=>$content)$write($root.'/'.$name,$content);
    $write($dir.'/manifest.json',$bytes);$write($dir.'/manifest.json.sig',$sig);
    $write($root.'/accepted.json',json_encode(['version'=>$version,'sequence'=>$sequence,'sha256'=>$data['sha256'],'https_verified'=>true],JSON_THROW_ON_ERROR));
    if(file_exists($root.'/CELIKOM-Windows-stable.exe'))unlink($root.'/CELIKOM-Windows-stable.exe');
    link($dir.'/'.$exe,$root.'/CELIKOM-Windows-stable.exe');
    return $data;
};
try {
    $check($reader->version()===null,'missing release does not invent a version');
    $publish('0.24.95',42);
    $check($reader->version()==='0.24.95','accepted signed public release is shown');
    $site=dirname(__DIR__);
    $rendered=CmsEditor::validate(file_get_contents($site.'/app/Templates/site-v10.html'),
        file_get_contents($site.'/app/Config/content-fields-v10.json'),file_get_contents($site.'/database/seeds/faq-v10.json'),['content'=>[],'faq'=>[]]);
    $page=CmsV10OwnerMotion::apply($rendered,$reader);
    $check(substr_count($page,'0.24.95')===3 && str_contains($page,'/downloads/windows/CELIKOM-Windows-stable.exe'),
        'all three labels share one accepted source and keep the stable download');
    $data=$publish('0.24.96',43);
    $page=CmsV10OwnerMotion::apply($rendered,$reader);
    $check($reader->version()==='0.24.96' && substr_count($page,'0.24.96')===3 && !str_contains($page,'0.24.95'),
        'next accepted release changes all labels without code edits or stale stat cache');
    $receipt=file_get_contents($root.'/accepted.json');
    $write($root.'/accepted.json',str_replace('true','false',$receipt));
    $check($reader->version()===null,'pending HTTPS verification is never advertised');
    $write($root.'/accepted.json',str_replace('0.24.96','0.24.95',$receipt));
    $check($reader->version()===null,'mixed receipt and latest pair during promotion is ignored');
    $write($root.'/accepted.json',$receipt);
    $sig=file_get_contents($root.'/latest.json.sig');
    $write($root.'/latest.json.sig',str_repeat('x',70));
    $check($reader->version()===null,'unverified signature cannot control website labels');
    $write($root.'/latest.json.sig',$sig);
    $manifest=file_get_contents($root.'/latest.json');
    $write($root.'/versions/0.24.96/manifest.json',$manifest.' ');
    $check($reader->version()===null,'immutable and latest mismatch cannot announce a partial release');
    $write($root.'/versions/0.24.96/manifest.json',$manifest);
    unlink($root.'/CELIKOM-Windows-stable.exe');
    $write($root.'/CELIKOM-Windows-stable.exe',str_repeat('x',10000));
    $check($reader->version()===null,'stable download must point at the same accepted immutable installer');
    $page=CmsV10OwnerMotion::apply($rendered,$reader);
    $check(str_contains($page,'Скачать для Windows') && !str_contains($page,'0.24.96') && !str_contains($page,'0.24.95'),
        'temporarily unavailable release metadata keeps page and download usable without stale labels');
    unlink($root.'/CELIKOM-Windows-stable.exe');
    link($root.'/versions/0.24.96/CELIKOM-Windows-0.24.96.exe',$root.'/CELIKOM-Windows-stable.exe');
    rename($root.'/accepted.json',$root.'/receipt-real.json');
    symlink($root.'/receipt-real.json',$root.'/accepted.json');
    $check($reader->version()===null,'symlink metadata is not accepted');
} finally {
    $files=new RecursiveIteratorIterator(new RecursiveDirectoryIterator($root,FilesystemIterator::SKIP_DOTS),RecursiveIteratorIterator::CHILD_FIRST);
    foreach($files as $file){if($file->isDir()&&!$file->isLink())rmdir($file->getPathname());else unlink($file->getPathname());}
    rmdir($root);
}
echo 'WINDOWS_RELEASE_INFO_PASS '.$checks."\n";
