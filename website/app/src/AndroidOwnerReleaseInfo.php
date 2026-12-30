<?php
declare(strict_types=1);
namespace Celikom\Website;

/** Private CMS view of the root-verified Android owner-test APK, never public stable. */
final class AndroidOwnerReleaseInfo
{
    public const DIRECTORY='/srv/celikom-releases/owner-downloads';
    private const CERT='048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf';
    public function __construct(private readonly string $directory=self::DIRECTORY){}
    private static function friendlyVersion(int $code):string{return "100.".max(0,$code-24025628);}
    private static function validVersionName(int $code,mixed $name):bool{
        return is_string($name)&&($name===(string)$code||$name===self::friendlyVersion($code));
    }
    public function version(): ?string
    {
        try {
            $file=$this->directory.'/a1-owner.json';
            $before=$this->regular($file);
            if($before['size']<100||$before['size']>16384)return null;
            $bytes=@file_get_contents($file,false,null,0,16385);
            $after=$this->regular($file);
            if(!is_string($bytes)||strlen($bytes)!==$before['size']||
               $before['ino']!==$after['ino']||$before['mtime']!==$after['mtime'])return null;
            $m=json_decode($bytes,true,12,JSON_THROW_ON_ERROR);
            $code=$m['versionCode']??null;$hash=$m['apkSha256']??null;
            $size=$m['sizeBytes']??null;
            if(($m['schemaVersion']??null)!==1||($m['enabled']??null)!==true||
               ($m['channel']??null)!=='owner'||
               ($m['packageName']??null)!=='pro.celikom.yandex.nativeclonelab'||
               ($m['signerSha256']??null)!==self::CERT||
               !is_int($code)||$code<24025622||$code>2147483647||
               !self::validVersionName($code,$m['versionName']??null)||
               !is_string($hash)||!preg_match('/\A[a-f0-9]{64}\z/D',$hash)||
               !is_int($size)||$size<1048576||$size>209715200||
               ($m['apkUrl']??null)!=='https://celikom.com/downloads/android/a1-owner/'.$code.'-'.$hash.'.apk')return null;
            $immutable=$this->regular($this->directory.'/CELIKOM-A1-owner-'.$code.'-'.$hash.'.apk');
            $latest=$this->regular($this->directory.'/CELIKOM-A1-owner-latest.apk');
            if($immutable['size']!==$size||$latest['size']!==$size||
               $immutable['dev']!==$latest['dev']||$immutable['ino']!==$latest['ino'])return null;
            return self::friendlyVersion($code);
        }catch(\Throwable){return null;}
    }
    private function regular(string $path):array
    {
        clearstatcache(true,$path);
        $stat=@lstat($path);
        if(!is_array($stat)||($stat['mode']&0170000)!==0100000||($stat['mode']&0022)!==0)
            throw new \RuntimeException('Untrusted Android owner release file');
        return $stat;
    }
}
