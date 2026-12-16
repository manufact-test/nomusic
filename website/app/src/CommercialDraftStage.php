<?php
declare(strict_types=1);
namespace Celikom\Website;

use PDO;
use RuntimeException;

/** Stage only: never updates the published revision, media or release markers. */
final class CommercialDraftStage
{
    private static function assertStaging(string $app):void
    {
        if(!CmsStagingGate::approved($app) ||
           file_exists($app.'/release-approved.php') || is_link($app.'/release-approved.php')){
            throw new RuntimeException('Only a protected staging CMS is allowed');
        }
    }

    private static function canonical(array $value):array
    {
        if(!array_is_list($value))ksort($value,SORT_STRING);
        foreach($value as &$item)if(is_array($item))$item=self::canonical($item);
        unset($item);
        return $value;
    }

    private static function digest(array $value):string
    {
        return hash('sha256',json_encode(self::canonical($value),JSON_THROW_ON_ERROR|JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES));
    }

    /** Caller holds the same exclusive CMS gate as backup. No SQL writes. */
    public static function plan(PDO $pdo,CmsWriteQuiescence $gate,string $app,
        string $template,string $manifest,string $seed,array $candidate,bool $preserveUnpublished=false):array
    {
        $gate->assertExclusive();
        self::assertStaging($app);
        if($pdo->inTransaction())throw new RuntimeException('Unexpected open DB transaction');
        $draft=CmsDraftStore::get($pdo);
        $row=$pdo->query('SELECT s.published_revision_id,r.snapshot_json FROM site_state s LEFT JOIN content_revisions r ON r.id=s.published_revision_id WHERE s.id=1')->fetch(PDO::FETCH_ASSOC);
        if(!$row || (int)$row['published_revision_id']<1 || !is_string($row['snapshot_json']) || $draft['version']<1)
            throw new RuntimeException('Existing reviewed publication and draft required');
        $snapshot=json_decode($row['snapshot_json'],true,512,JSON_THROW_ON_ERROR);
        // Existing revision compatibility is enforced by the canonical reader.
        $publishedPage=CmsRevisions::publishedPage($pdo,$template,$manifest,$seed);
        if(CmsRevisions::publishedId($pdo)!==(int)$row['published_revision_id'])
            throw new RuntimeException('Published revision changed during preflight');
        $published=['content'=>$snapshot['content'],'faq'=>$snapshot['faq']];
        if(CmsEditor::validate($template,$manifest,$seed,$published)!==$publishedPage)
            throw new RuntimeException('Published snapshot changed during preflight');
        $current=['content'=>$draft['content'],'faq'=>$draft['faq']];
        $hasUnpublished=self::digest($published)!==self::digest($current);
        if($hasUnpublished&&!$preserveUnpublished)
            throw new RuntimeException('Owner has unpublished draft edits; reconcile separately');
        $merged=CommercialDraftMerge::merge($template,$manifest,$seed,$current,$candidate);
        $nextHtml=CmsV10OwnerMotion::apply(CmsEditor::validate($template,$manifest,$seed,$merged));
        if(!str_contains($nextHtml,'/downloads/windows/CELIKOM-Windows-stable.exe'))
            throw new RuntimeException('Existing stable installation link missing');
        $report=[
            'draft_version'=>$draft['version'],
            'published_id'=>(int)$row['published_revision_id'],
            'changed'=>self::digest($merged)!==self::digest($current),
            'unpublished_owner_edits'=>$hasUnpublished,
            'draft_only'=>true,
            'plan_sha256'=>self::digest([
                'version'=>$draft['version'],'published_id'=>(int)$row['published_revision_id'],
                'published'=>$published,'current'=>$current,'merged'=>$merged,'candidate'=>$candidate,
                'preserve_unpublished'=>$preserveUnpublished,
                'template_sha'=>hash('sha256',$template),'manifest_sha'=>hash('sha256',$manifest),
                'seed_sha'=>hash('sha256',$seed)
            ])
        ];
        return ['report'=>$report,'merged'=>$merged];
    }

    /** Explicit preflight digest + active CMS actor + optimistic save. NEVER publishes. */
    public static function save(PDO $pdo,CmsWriteQuiescence $gate,string $app,
        string $template,string $manifest,string $seed,array $candidate,string $expected,int $actor,
        string $backupDirectory,string $mediaDirectory,string $publicDirectory,string $backupKey,bool $preserveUnpublished=false):array
    {
        $plan=self::plan($pdo,$gate,$app,$template,$manifest,$seed,$candidate,$preserveUnpublished);
        if(!preg_match('/^[a-f0-9]{64}$/D',$expected)||!hash_equals($plan['report']['plan_sha256'],$expected))
            throw new RuntimeException('Stale or invalid preflight digest');
        $q=$pdo->prepare('SELECT id FROM admin_users WHERE id=? AND is_active=1');
        $q->execute([$actor]);
        if($actor<1 || (int)$q->fetchColumn()!==$actor)throw new RuntimeException('Active CMS actor required');
        if(!$plan['report']['changed'])return ['saved'=>false,'draft_version'=>$plan['report']['draft_version'],'published_id'=>$plan['report']['published_id']];
        // Capture and reverify complete site DB + private CMS media under the
        // same exclusive gate, before any draft write. A failed backup is a stop.
        $backup=CmsConsistentBackup::capture($pdo,$backupDirectory,$mediaDirectory,$publicDirectory,$backupKey,$gate);
        if(($backup['report']['consistent']??false)!==true ||
            ($backup['report']['published_id']??null)!==$plan['report']['published_id'])
            throw new RuntimeException('Backup does not match planned publication');
        $fresh=self::plan($pdo,$gate,$app,$template,$manifest,$seed,$candidate,$preserveUnpublished);
        if(!hash_equals($expected,$fresh['report']['plan_sha256']))
            throw new RuntimeException('CMS changed after backup; no write');
        if(CmsRevisions::publishedId($pdo)!==$plan['report']['published_id'])
            throw new RuntimeException('Publication changed before draft save');
        $version=CmsDraftStore::save($pdo,$actor,$plan['report']['draft_version'],$plan['merged']);
        if($version===null)throw new RuntimeException('Concurrent draft save refused');
        return ['saved'=>true,'draft_version'=>$version,'published_id'=>$plan['report']['published_id'],'backup_manifest'=>basename($backup['manifest'])];
    }
}
