<?php
declare(strict_types=1);
namespace Celikom\Support;

/** Self-declared support provenance; never grants authorization. */
final class SupportClient
{
 public const LABELS=['extension'=>'Расширение','windows'=>'Windows','android'=>'Android'];
 public static function normalize(mixed $value):?array {
  if($value===null)return null;
  if(!is_array($value)||!is_string($value['platform']??null)||!isset(self::LABELS[$value['platform']])||!is_string($value['version']??null)||
    !preg_match('/^\d{1,5}(?:\.\d{1,5}){1,3}(?:\.r\d{1,12})?$/D',$value['version']))
   throw new \InvalidArgumentException('invalid_request');
  return ['platform'=>$value['platform'],'version'=>$value['version']];
 }
 public static function fromReport(?array $report):?array {
  if($report===null)return null;
  if(isset($report['client']))return self::normalize($report['client']);
  $windows=($report['platform']??null)==='windows'?($report['diagnostics']??[]):($report['diagnostics']['windows']??null);
  if(is_array($windows)){
   $version=$windows['appVersion']??($report['version']??'');
   if(is_string($version)&&preg_match('/^\d{1,5}(?:\.\d{1,5}){1,3}(?:\.r\d{1,12})?$/D',$version))
    return ['platform'=>'windows','version'=>$version];
  }
  if(($report['platform']??null)==='chromium'&&isset($report['version']))
   return self::normalize(['platform'=>'extension','version'=>$report['version']]);
  return null;
 }
 public static function canonical(?array $report):?array {
  if($report!==null&&($client=self::fromReport($report))!==null)$report['client']=$client;
  return $report;
 }
}
