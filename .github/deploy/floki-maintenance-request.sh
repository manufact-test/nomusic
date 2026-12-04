#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
# W216: strictly read-only identities for the two reported audio tracks.
# No source changes, catalog writes, session reads, tokens or private paths in output.
[[ $(id -u) == 0 ]]
php <<'W216_READ_ONLY'
<?php
declare(strict_types=1);
ini_set('display_errors','0');
try {
 $app='/srv/celikom/app/staging-20261122';
 if(!is_dir($app)||is_link($app))throw new RuntimeException('app');
 require $app.'/bootstrap.php';$config=require $app.'/config/app.php';
 $pdo=\Celikom\Database\Connection::open($config);
 $pdo->exec('SET TRANSACTION READ ONLY');$pdo->beginTransaction();
 $catalog=new \Celikom\Repositories\PdoCatalogRepository($pdo);
 $storage=new \Celikom\Storage\LocalStorageAdapter($config['storage_path']);
 $result=[];
 foreach(['48591588','48592437'] as $id){
  $q=$pdo->prepare("SELECT artist,title,duration_ms FROM tracks WHERE service='yandex' AND service_track_id=?");$q->execute([$id]);$meta=$q->fetch(PDO::FETCH_ASSOC);
  $row=$catalog->findActive('yandex',$id);if(!$row||!$meta)throw new RuntimeException('missing');
  $sources=['base'=>$row];$variant=\Celikom\Application\WindowsGainVariant::select($row,$storage);
  if($variant!==null)$sources['windows']=$variant;
  $item=['track_id'=>$id,'artist'=>$meta['artist'],'title'=>$meta['title'],'original_duration_ms'=>(int)$meta['duration_ms'],'replacement_id'=>(int)$row['replacement_id'],'version'=>(int)$row['version'],'gain_db'=>(float)$row['gain_db'],'sources'=>[]];
  foreach($sources as $kind=>$source){
   $stream=$storage->openStream($source['storage_key']);$info=stream_get_meta_data($stream);$path=$info['uri'];
   $hash=hash_init('sha256');hash_update_stream($hash,$stream);fclose($stream);$actual=hash_final($hash);
   if(!hash_equals($source['sha256'],$actual))throw new RuntimeException('digest');
   $probe=[];
   if(is_executable('/usr/bin/ffprobe')){
    $process=proc_open(['/usr/bin/timeout','15','/usr/bin/ffprobe','-v','error','-show_entries','format=duration:format_tags=title,artist','-of','json',$path],[0=>['pipe','r'],1=>['pipe','w'],2=>['pipe','w']],$pipes);
    if(!is_resource($process))throw new RuntimeException('probe');fclose($pipes[0]);
    $out=stream_get_contents($pipes[1],8192);fclose($pipes[1]);stream_get_contents($pipes[2],8192);fclose($pipes[2]);
    if(proc_close($process)!==0)throw new RuntimeException('probe_exit');$probe=json_decode($out,true,8,JSON_THROW_ON_ERROR)['format']??[];
   }
   $tags=[];foreach(($probe['tags']??[]) as $k=>$v)if(in_array(strtolower($k),['title','artist'],true))$tags[strtolower($k)]=mb_substr((string)$v,0,240);
   $item['sources'][$kind]=['sha256'=>$actual,'duration_ms'=>(int)($source['duration_ms']??0),'probe_duration_seconds'=>$probe['duration']??null,'tags'=>$tags];
  }
  $result[]=$item;
 }
 $pdo->rollBack();
 echo 'W216_READ_ONLY_AUDIO_IDENTITIES '.json_encode(['read_only'=>true,'database_writes'=>0,'tracks'=>$result],JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR).PHP_EOL;
}catch(Throwable $e){fwrite(STDERR,'W216_READ_ONLY_AUDIT_FAILED '.get_class($e).PHP_EOL);exit(1);}
W216_READ_ONLY
