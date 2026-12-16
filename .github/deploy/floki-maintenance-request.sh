#!/bin/bash
# Bounded read-only host/audio audit. No config, account, trial or release writes.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 && $# == 0 ]] || { echo AUDIO_AUDIT_ROOT_NO_ARGS_REQUIRED; exit 64; }
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
python3 - <<'PY_AUDIO_SETTINGS'
import glob,hashlib,json,os,re,subprocess,time
from pathlib import Path
def emit(kind,**data):
    print(json.dumps({'check':kind,**data},sort_keys=True),flush=True)
emit('audio_audit_start',at=int(time.time()),read_only=True)
app=Path('/srv/celikom/app/staging-20261122')
expected={'src/Http/AudioController.php':'d49a69e556635b29e179f261508be567ec3f2eb6',
 'src/Http/Response.php':'6757ef9500a44d0ad89f480b5d4dbbae9271fa99',
 'src/Entitlement/AudioAccessService.php':'a64a9bd387bbc182686334e3cee064ce9ef5cf13',
 'src/Http/ByteRange.php':'bfdc05ba8adb0ca20177523c73aad324ecfa9b3b'}
for name,want in expected.items():
    p=app/name
    if not p.is_file():
        emit('deployed_source',file=name,present=False);continue
    b=p.read_bytes()
    sha=hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()
    emit('deployed_source',file=name,baseline_match=sha==want,git_blob=sha,mode=oct(p.stat().st_mode&0o777))
emit('host_load',load=[float(v) for v in Path('/proc/loadavg').read_text().split()[:3]])
mem={}
for line in Path('/proc/meminfo').read_text().splitlines():
    k,_,v=line.partition(':')
    if k in {'MemAvailable','MemTotal','SwapFree','SwapTotal'}:mem[k]=int(v.strip().split()[0])
emit('host_memory_kib',**mem)
fs=os.statvfs('/srv/celikom');emit('host_disk',available_bytes=fs.f_bavail*fs.f_frsize)
for prefix in ['php-fpm','nginx']:
    count=rss=0
    for f in glob.glob('/proc/[0-9]*/comm'):
        try:
            if not Path(f).read_text().strip().startswith(prefix):continue
            count+=1
            for line in Path(f).with_name('status').read_text().splitlines():
                if line.startswith('VmRSS:'):rss+=int(line.split()[1])
        except (OSError,ValueError):pass
    emit('host_workers',name=prefix,count=count,rss_kib=rss)
allowed={'worker_processes','worker_connections','sendfile','tcp_nopush','tcp_nodelay','keepalive_timeout',
 'fastcgi_buffering','fastcgi_request_buffering','fastcgi_buffers','fastcgi_buffer_size',
 'fastcgi_busy_buffers_size','fastcgi_max_temp_file_size','fastcgi_read_timeout','fastcgi_send_timeout',
 'fastcgi_pass','gzip','limit_rate','limit_rate_after','limit_req','limit_conn','output_buffers'}
r=subprocess.run(['nginx','-T'],capture_output=True,text=True,timeout=20)
emit('nginx_syntax',ok=r.returncode==0)
section=''
for line in r.stdout.splitlines():
    if line.startswith('# configuration file '):section=line[len('# configuration file '):].rstrip(':')
    if not section.startswith('/etc/nginx/'):continue
    m=re.fullmatch(r'\s*([a-z_]+)\s+([^;{}\r\n]{1,160});\s*(?:#.*)?',line)
    if m and m[1] in allowed:emit('nginx_directive',scope='api' if section.endswith('/celikom-api-https') else section.removeprefix('/etc/nginx/'),name=m[1],value=m[2].strip())
for path in sorted(glob.glob('/etc/php/*/fpm/php.ini')+glob.glob('/etc/php/*/fpm/pool.d/*.conf')):
    for line in Path(path).read_text().splitlines():
        m=re.fullmatch(r'\s*((?:php_admin_value\[)?(?:output_buffering|implicit_flush|zlib.output_compression|memory_limit|max_execution_time)\]?|pm(?:\.max_children|\.max_requests|\.start_servers|\.min_spare_servers|\.max_spare_servers)?|request_terminate_timeout)\s*=\s*([A-Za-z0-9_. -]{1,80})\s*',line)
        if m:emit('fpm_setting',scope=Path(path).parent.name,name=m[1],value=m[2].strip())
PY_AUDIO_SETTINGS
php <<'PHP_AUDIO_PROBE'
<?php
declare(strict_types=1);
ini_set('display_errors','0');ini_set('log_errors','0');
function auditEmit(string $name,array $data=[]):void{echo json_encode(['check'=>$name]+$data,JSON_THROW_ON_ERROR|JSON_UNESCAPED_SLASHES),PHP_EOL;}
function auditCheck(bool $ok,string $reason):void{if(!$ok)throw new RuntimeException($reason);}
$pdo=null;
try{
 auditCheck(extension_loaded('curl'),'curl_required');
 require '/srv/celikom/app/staging-20261122/bootstrap.php';
 $config=require '/srv/celikom/app/staging-20261122/config/app.php';
 $pdo=Celikom\Database\Connection::open($config);
 $pdo->exec('SET TRANSACTION READ ONLY');$pdo->beginTransaction();
 auditCheck($pdo->query('SELECT DATABASE()')->fetchColumn()==='celikom_cutover_20261124','database_mismatch');
 $access=new Celikom\Entitlement\AudioAccessService($pdo,(bool)($config['paid_entitlement_enabled']??false));
 $session=null;
 foreach($pdo->query('SELECT id FROM user_sessions WHERE revoked_at IS NULL AND refresh_expires_at>UTC_TIMESTAMP(6) ORDER BY id DESC LIMIT 100')->fetchAll(PDO::FETCH_COLUMN)as$id){
  if($access->allowed((int)$id)){$session=(int)$id;break;}
 }
 auditCheck($session!==null,'existing_authorized_session_required');
 $row=(new Celikom\Repositories\PdoCatalogRepository($pdo))->findActive('yandex','132465315');
 auditCheck(is_array($row)&&$row['mime_type']==='audio/mpeg'&&(int)$row['size_bytes']>589824,'target_approved_mp3_required');
 auditCheck(is_dir($config['storage_path']),'existing_storage_required');
 $storage=new Celikom\Storage\LocalStorageAdapter($config['storage_path']);
 $tokens=new Celikom\Application\AudioTokenService($config['audio_signing_key'],(int)$config['audio_token_ttl']);
 auditEmit('audio_sample',['track_id'=>'132465315','size_bytes'=>(int)$row['size_bytes'],'duration_ms'=>(int)$row['duration_ms'],'existing_session'=>true,'db_transaction_read_only'=>true]);
 $deadline=microtime(true)+180;$allVerified=true;$completed=0;
 foreach([1,2]as$round)foreach(['loopback','public_dns']as$route)foreach([[0,65535],[0,524287],[65536,131071],[65536,589823]]as[$from,$last]){
  $remaining=(int)(($deadline-microtime(true))*1000);if($remaining<1000)break 3;
  $last=min($last,(int)$row['size_bytes']-1);$length=$last-$from+1;
  $f=$storage->openStream($row['storage_key']);auditCheck(fseek($f,$from)===0,'sample_seek_failed');
  $expected=hash_init('sha256');$left=$length;
  while($left>0){$chunk=fread($f,min(65536,$left));auditCheck(is_string($chunk)&&$chunk!=='','sample_read_failed');hash_update($expected,$chunk);$left-=strlen($chunk);}fclose($f);$expected=hash_final($expected);
  $expires=time()+min(120,$tokens->ttl);
  $query=http_build_query(['expires'=>$expires,'token'=>$tokens->sign((int)$row['replacement_id'],(int)$row['version'],$expires,$session),'sid'=>$session],arg_separator:'&',encoding_type:PHP_QUERY_RFC3986);
  $url='https://api.celikom.com/api/v1/audio/'.(int)$row['replacement_id'].'?'.$query;
  $started=microtime(true);$bytes=0;$first=null;$progress=[];$headers=[];$digest=hash_init('sha256');$next=65536;
  $ch=curl_init($url);
  $options=[CURLOPT_FOLLOWLOCATION=>false,CURLOPT_PROXY=>'',CURLOPT_CONNECTTIMEOUT_MS=>4000,CURLOPT_TIMEOUT_MS=>min(12000,$remaining),
   CURLOPT_SSL_VERIFYPEER=>true,CURLOPT_SSL_VERIFYHOST=>2,CURLOPT_USERAGENT=>'CELIKOM-Audio-Readonly-Audit/1',
   CURLOPT_HTTPHEADER=>['Range: bytes='.$from.'-'.$last,'Accept-Encoding: identity'],
   CURLOPT_HEADERFUNCTION=>static function($ch,string $line)use(&$headers):int{$parts=explode(':',$line,2);if(count($parts)===2)$headers[strtolower(trim($parts[0]))]=trim($parts[1]);return strlen($line);},
   CURLOPT_WRITEFUNCTION=>static function($ch,string $chunk)use(&$bytes,&$first,&$progress,&$next,$started,$length,$digest):int{
    $n=strlen($chunk);if($bytes+$n>$length)return 0;
    $first??=round((microtime(true)-$started)*1000,2);$bytes+=$n;hash_update($digest,$chunk);
    while($bytes>=$next){$progress[]=['bytes'=>$bytes,'ms'=>round((microtime(true)-$started)*1000,2)];$next+=65536;}return $n;
   }];
  if($route==='loopback')$options[CURLOPT_RESOLVE]=['api.celikom.com:443:127.0.0.1'];
  curl_setopt_array($ch,$options);$ok=curl_exec($ch);$info=curl_getinfo($ch);$errno=curl_errno($ch);curl_close($ch);
  $actual=hash_final($digest);
  $verified=$ok!==false&&$info['http_code']===206&&$bytes===$length&&hash_equals($expected,$actual)
   &&($headers['content-range']??'')==='bytes '.$from.'-'.$last.'/'.$row['size_bytes']
   &&($headers['etag']??'')==='"'.$row['sha256'].'-'.$row['version'].'"';
  $allVerified=$allVerified&&$verified;$completed++;
  auditEmit('audio_range',['round'=>$round,'route'=>$route,'offset'=>$from,'requested_bytes'=>$length,'received_bytes'=>$bytes,
   'http_status'=>(int)$info['http_code'],'curl_errno'=>$errno,'verified'=>$verified,
   'dns_ms'=>round($info['namelookup_time']*1000,2),'connect_ms'=>round($info['connect_time']*1000,2),
   'ttfb_ms'=>round($info['starttransfer_time']*1000,2),'first_body_ms'=>$first,'total_ms'=>round($info['total_time']*1000,2),
   'progress_64k'=>$progress,'body_sha256'=>$actual,'ip_family'=>str_contains($info['primary_ip'],':')?'ipv6':'ipv4']);
 }
 auditEmit('audio_audit_complete',['requests'=>$completed,'expected_requests'=>16,'all_verified'=>$allVerified&&$completed===16]);
}catch(Throwable $error){
 $safe=['curl_required','database_mismatch','existing_authorized_session_required','target_approved_mp3_required','existing_storage_required','sample_seek_failed','sample_read_failed'];
 auditEmit('audio_audit_failed',['reason'=>in_array($error->getMessage(),$safe,true)?$error->getMessage():'probe_failed']);exit(1);
}finally{if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();}
PHP_AUDIO_PROBE

python3 - <<'PY_SOURCE_COMPARE'
from pathlib import Path
import hashlib,base64,json
root=Path('/srv/celikom/app/staging-20261122')
p=root/'src/Application.php'; b=p.read_bytes(); addition=base64.b64decode('ICAgICAgICBpZiAoJG1ldGhvZCA9PT0gJ0dFVCcgJiYgJHBhdGggPT09ICcvYXBpL3YxL3RyYWNrcy92ZXJzaW9uLXN0YXR1cy1ieS1tZXRhZGF0YScpIHsKICAgICAgICAgICAgLy8gU3RhdHVzLW9ubHkgbG9va3VwOyBubyBwbGF5YmFjaywgZ3JhbnQsIHVwbG9hZCBvciBzZXNzaW9uIG11dGF0aW9ucy4KICAgICAgICAgICAgaWYgKCEoJHRoaXMtPmNvbmZpZ1snYXV0aF9lbmFibGVkJ10gPz8gZmFsc2UpKSByZXR1cm4gUmVzcG9uc2U6Ompzb24oNDA0LCBbJ2Vycm9yJyA9PiAnbm90X2ZvdW5kJ10pOwogICAgICAgICAgICAkcGRvID0gJHRoaXMtPmRhdGFiYXNlKCk7CiAgICAgICAgICAgIGlmICgobmV3IEJlYXJlckF1dGhlbnRpY2F0b3IoJHBkbykpLT5zZXNzaW9uKCRoZWFkZXJzKSA9PT0gbnVsbCkgewogICAgICAgICAgICAgICAgcmV0dXJuIFJlc3BvbnNlOjpqc29uKDQwMSwgWydlcnJvcicgPT4gJ2ludmFsaWRfc2Vzc2lvbiddKTsKICAgICAgICAgICAgfQogICAgICAgICAgICBmb3JlYWNoIChbJ3NlcnZpY2UnLCAndGl0bGUnLCAnYXJ0aXN0JywgJ2FsYnVtJywgJ2R1cmF0aW9uX21zJ10gYXMgJG5hbWUpIHsKICAgICAgICAgICAgICAgIGlmICghaXNfc3RyaW5nKCRxdWVyeVskbmFtZV0gPz8gbnVsbCkpIHsKICAgICAgICAgICAgICAgICAgICByZXR1cm4gUmVzcG9uc2U6Ompzb24oNDAwLCBbJ2Vycm9yJyA9PiAnaW52YWxpZF9tZXRhZGF0YSddKTsKICAgICAgICAgICAgICAgIH0KICAgICAgICAgICAgfQogICAgICAgICAgICBpZiAoIXByZWdfbWF0Y2goJy9eWzEtOV1cZHswLDd9JC9EJywgJHF1ZXJ5WydkdXJhdGlvbl9tcyddKSkgewogICAgICAgICAgICAgICAgcmV0dXJuIFJlc3BvbnNlOjpqc29uKDQwMCwgWydlcnJvcicgPT4gJ2ludmFsaWRfbWV0YWRhdGEnXSk7CiAgICAgICAgICAgIH0KICAgICAgICAgICAgdHJ5IHsKICAgICAgICAgICAgICAgICRkYXRhID0gKG5ldyBUcmFja1VwbG9hZFN0YXR1c1NlcnZpY2UoJHBkbykpCiAgICAgICAgICAgICAgICAgICAgLT5yZXNvbHZlTWV0YWRhdGEoJHF1ZXJ5WydzZXJ2aWNlJ10sICRxdWVyeVsndGl0bGUnXSwgJHF1ZXJ5WydhcnRpc3QnXSwKICAgICAgICAgICAgICAgICAgICAgICAgJHF1ZXJ5WydhbGJ1bSddLCAoaW50KSAkcXVlcnlbJ2R1cmF0aW9uX21zJ10pOwogICAgICAgICAgICAgICAgJHJlc3BvbnNlID0gUmVzcG9uc2U6Ompzb24oMjAwLCAkZGF0YSk7CiAgICAgICAgICAgICAgICAkcmVzcG9uc2UtPmhlYWRlcnNbJ0NhY2hlLUNvbnRyb2wnXSA9ICduby1zdG9yZSc7CiAgICAgICAgICAgICAgICByZXR1cm4gJHJlc3BvbnNlOwogICAgICAgICAgICB9IGNhdGNoIChcSW52YWxpZEFyZ3VtZW50RXhjZXB0aW9uKSB7CiAgICAgICAgICAgICAgICByZXR1cm4gUmVzcG9uc2U6Ompzb24oNDAwLCBbJ2Vycm9yJyA9PiAnaW52YWxpZF9tZXRhZGF0YSddKTsKICAgICAgICAgICAgfQogICAgICAgIH0K'); normalized=b.replace(addition,b'',1)
print(json.dumps({'check':'status_only_live_diff','file':'src/Application.php','insertions':b.count(addition),'baseline_after_removing_exact_insertion':hashlib.sha256(normalized).hexdigest()=='2fa6519f651f009798d1676a8ef2f5229a992645ea115c80a38c7a30a8940c56','mtime':int(p.stat().st_mtime)}))
p=root/'src/Application/TrackUploadStatusService.php'; b=p.read_bytes(); addition=base64.b64decode('ICAgIC8qKgogICAgICogTWF0Y2ggb25seSB0aGUgc29uZyBtZXRhZGF0YSBhbHJlYWR5IGRpc3BsYXllZCBieSBBbmRyb2lkLgogICAgICogT25lIGV4YWN0IGNhdGFsb2d1ZSByb3c6IHJldHVybiBwdWJsaXNoZXIgSUQvc3RhdHVzOyB1bmtub3duIG90aGVyd2lzZS4KICAgICAqIE5vIHBsYXliYWNrLCBzb3VyY2UgZGV0ZWN0aW9uLCBtZWRpYSByZWFkcyBvciBjYXRhbG9ndWUgd3JpdGVzLgogICAgICovCiAgICBwdWJsaWMgZnVuY3Rpb24gcmVzb2x2ZU1ldGFkYXRhKHN0cmluZyAkc2VydmljZSwgc3RyaW5nICR0aXRsZSwgc3RyaW5nICRhcnRpc3QsCiAgICAgICAgc3RyaW5nICRhbGJ1bSwgaW50ICRkdXJhdGlvbk1zKTogYXJyYXkKICAgIHsKICAgICAgICBpZiAoJHNlcnZpY2UgIT09ICd5YW5kZXgnIHx8ICRkdXJhdGlvbk1zIDwgMTAwMCB8fCAkZHVyYXRpb25NcyA+IDg2NDAwMDAwKSB7CiAgICAgICAgICAgIHRocm93IG5ldyBcSW52YWxpZEFyZ3VtZW50RXhjZXB0aW9uKCdpbnZhbGlkX21ldGFkYXRhJyk7CiAgICAgICAgfQogICAgICAgIGZvcmVhY2ggKFskdGl0bGUsICRhcnRpc3QsICRhbGJ1bV0gYXMgJHZhbHVlKSB7CiAgICAgICAgICAgIGlmIChzdHJsZW4oJHZhbHVlKSA+IDI0MCB8fCAhcHJlZ19tYXRjaCgnLy91JywgJHZhbHVlKQogICAgICAgICAgICAgICAgfHwgcHJlZ19tYXRjaCgnL1tceDAwLVx4MUZceDdGXS8nLCAkdmFsdWUpKSB7CiAgICAgICAgICAgICAgICB0aHJvdyBuZXcgXEludmFsaWRBcmd1bWVudEV4Y2VwdGlvbignaW52YWxpZF9tZXRhZGF0YScpOwogICAgICAgICAgICB9CiAgICAgICAgfQogICAgICAgICR0aXRsZSA9IHRyaW0oJHRpdGxlKTsKICAgICAgICAkYXJ0aXN0ID0gdHJpbSgkYXJ0aXN0KTsKICAgICAgICAkYWxidW0gPSB0cmltKCRhbGJ1bSk7CiAgICAgICAgaWYgKCR0aXRsZSA9PT0gJycgfHwgJGFydGlzdCA9PT0gJycpIHsKICAgICAgICAgICAgdGhyb3cgbmV3IFxJbnZhbGlkQXJndW1lbnRFeGNlcHRpb24oJ2ludmFsaWRfbWV0YWRhdGEnKTsKICAgICAgICB9CiAgICAgICAgJHN0bXQgPSAkdGhpcy0+cGRvLT5wcmVwYXJlKCJTRUxFQ1QgdC5zZXJ2aWNlX3RyYWNrX2lkCiAgICAgICAgICAgIEZST00gdHJhY2tzIHQKICAgICAgICAgICAgV0hFUkUgdC5zZXJ2aWNlID0gPyBBTkQgSEVYKHQudGl0bGUpID0gSEVYKD8pCiAgICAgICAgICAgICAgQU5EIEhFWCh0LmFydGlzdCkgPSBIRVgoPykgQU5EIEhFWCh0LmFsYnVtKSA9IEhFWCg/KQogICAgICAgICAgICAgIEFORCBBQlMoQ0FTVCh0LmR1cmF0aW9uX21zIEFTIFNJR05FRCkgLSA/KSA8PSAxNTAwCiAgICAgICAgICAgIExJTUlUIDIiKTsKICAgICAgICAkc3RtdC0+ZXhlY3V0ZShbJHNlcnZpY2UsICR0aXRsZSwgJGFydGlzdCwgJGFsYnVtLCAkZHVyYXRpb25Nc10pOwogICAgICAgICRpZHMgPSAkc3RtdC0+ZmV0Y2hBbGwoXFBETzo6RkVUQ0hfQ09MVU1OKTsKICAgICAgICBpZiAoY291bnQoJGlkcykgIT09IDEpIHsKICAgICAgICAgICAgcmV0dXJuIFsnc3RhdHVzJyA9PiAndW5rbm93bicsICdyZWFzb24nID0+IGNvdW50KCRpZHMpID8gJ2FtYmlndW91cycgOiAnbm90X2luZGV4ZWQnXTsKICAgICAgICB9CiAgICAgICAgJGlkID0gKHN0cmluZykgJGlkc1swXTsKICAgICAgICBpZiAoIXByZWdfbWF0Y2goJy9eWzEtOV1cZHswLDIzfSQvRCcsICRpZCkpIHsKICAgICAgICAgICAgcmV0dXJuIFsnc3RhdHVzJyA9PiAndW5rbm93bicsICdyZWFzb24nID0+ICdpbnZhbGlkX2NhdGFsb2d1ZV9pZCddOwogICAgICAgIH0KICAgICAgICAkc3RhdGUgPSAkdGhpcy0+c3RhdGUoJHNlcnZpY2UsICRpZCk7CiAgICAgICAgJHN0YXR1cyA9ICRzdGF0ZVsnc3RhdHVzJ107CiAgICAgICAgLy8gRXhpc3RpbmcgRmxva2kgY2F0YWxvZ3VlIHRyYWNrcyBwZW5kaW5nIHN1Z2dlc3Rpb25zIHNlcGFyYXRlbHkuCiAgICAgICAgaWYgKCRzdGF0dXMgPT09ICdub25lJyAmJiAoJHN0YXRlWydyZXF1ZXN0X3N0YXR1cyddID8/ICdub25lJykgPT09ICdwZW5kaW5nJykgewogICAgICAgICAgICAkc3RhdHVzID0gJ3BlbmRpbmcnOwogICAgICAgIH0KICAgICAgICByZXR1cm4gWydzdGF0dXMnID0+ICRzdGF0dXMsICd0cmFja19pZCcgPT4gJGlkLAogICAgICAgICAgICAnbWF0Y2gnID0+ICd1bmlxdWVfY2F0YWxvZ3VlX21ldGFkYXRhJ107CiAgICB9Cgo='); normalized=b.replace(addition,b'',1)
print(json.dumps({'check':'status_only_live_diff','file':'src/Application/TrackUploadStatusService.php','insertions':b.count(addition),'baseline_after_removing_exact_insertion':hashlib.sha256(normalized).hexdigest()=='cfab299c784d87d676cb6456a795f1beea6cb14fb6a2443009cdfc914144f3bb','mtime':int(p.stat().st_mtime)}))
PY_SOURCE_COMPARE
