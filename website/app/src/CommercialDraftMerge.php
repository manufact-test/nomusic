<?php
declare(strict_types=1);
namespace Celikom\Website;

/** Offline candidate merge only; never imports, writes or publishes CMS data. */
final class CommercialDraftMerge
{
    public static function merge(string $template,string $manifest,string $seed,array $current,array $candidate):array
    {
        CmsEditor::validate($template,$manifest,$seed,$current);
        CmsEditor::validate($template,$manifest,$seed,$candidate);
        $fields=CmsEditor::fields($manifest);
        $rows=[];
        foreach(json_decode($seed,true,512,JSON_THROW_ON_ERROR)['items'] as $row){
            $rows[$row['id']]=[
                'question'=>$row['question'],'answer'=>substr($row['answer_html'],3,-4),
                'category'=>$row['category'],'sort_order'=>$row['sort_order'],'is_visible'=>$row['is_visible']
            ];
        }
        $out=$current;
        foreach($candidate['content'] as $key=>$value){
            if(array_key_exists($key,$out['content']) && $out['content'][$key]!==$value &&
                trim($out['content'][$key])!==trim($fields[$key]['default'])){
                throw new \RuntimeException('Owner content conflict: '.$key);
            }
            $out['content'][$key]=$value;
        }
        foreach($candidate['faq']['updates']??[] as $id=>$changes){
            foreach($changes as $field=>$value){
                $existing=$out['faq']['updates'][$id][$field]??$rows[$id][$field];
                if($existing!==$value && $existing!==$rows[$id][$field]){
                    throw new \RuntimeException('Owner FAQ conflict: '.$id.'/'.$field);
                }
                $out['faq']['updates'][$id][$field]=$value;
            }
        }
        $new=[];
        foreach($out['faq']['new_items']??[] as $row)$new[$row['id']]=$row;
        foreach($candidate['faq']['new_items']??[] as $row){
            $id=$row['id'];
            if(isset($new[$id])){
                $a=$new[$id];$b=$row;ksort($a);ksort($b);
                if($a!==$b)throw new \RuntimeException('Owner FAQ ID conflict: '.$id);
            }else{
                $new[$id]=$row;
            }
        }
        if($new!==[])$out['faq']['new_items']=array_values($new);
        CmsEditor::validate($template,$manifest,$seed,$out);
        return $out;
    }
}
