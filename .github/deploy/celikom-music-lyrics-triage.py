#!/usr/bin/env python3
"""CELIKOM lyrical risk triage, 874 IDs. Read-only; lyrics are only inspected, not redistributed."""
import csv
import json
import re
import collections
import unicodedata
from pathlib import Path
from datetime import datetime, timezone

BASE=Path("competitor-lyrics/lyrics")
IN=Path("lyric-filter-input/01-candidates-for-validation.csv")
OUT=Path("lyric-filter-output")
OUT.mkdir(exist_ok=True)
assert BASE.is_dir()
with IN.open(encoding="utf-8-sig",newline="") as f: candidates=list(csv.DictReader(f))
assert len(candidates)==874 and len(set(x["yandex_track_id"] for x in candidates))==874
# Strong signals in Russian-language lyrics: rooted expressions avoid substring matches in innocent words.
PATTERNS = {
 "мат": [
    r"\b(?:бля(?:д(?:ь|и|ей|ью|ям|ями|ха|ху|т)?|ть)|блядк|сук(?:а|и|ой|у|е|ин|ами|ам|арь)|суч(?:ка|ки|ий|ара)|пизд\w*|пезд\w*|пёзд\w*|оху\w*|аху\w*|ху[йяюиёем]\w*|нахуй|похуй|нихуя|ниху\w*|хер\w*|ебан\w*|ёбан\w*|ебат\w*|ёбат\w*|заеб\w*|заёб\w*|поеб\w*|поёб\w*|проеб\w*|проёб\w*|выеб\w*|выёб\w*|отъеб\w*|отъёб\w*|съеб\w*|съёб\w*|уеб\w*|уёб\w*|доеб\w*|доёб\w*|ебл\w*|ёбл\w*|ебал\w*|ёбал\w*|ёбн\w*|ебн\w*|муд(?:ак|ила|оёб|оеб)\w*|шлюх\w*|гандон\w*|долбо[её]б\w*|пидор\w*|пидар\w*|чмо)\b",
 ],
 "наркотики": [
    r"\b(?:наркот\w*|кокаин\w*|кокосик\w*|героин\w*|мефедрон\w*|меф(?:а|ом|чик|чике)\b|амфетамин\w*|метамфетамин\w*|экстази|мдма|лсд|марихуан\w*|каннаб\w*|гашиш\w*|гандж\w*|шмаль\w*|бошк\w*|наркота|наркоти|обдолб\w*|обкур\w*|торч\w*|дозняк\w*|наркоша\w*|крек|крэк|героинщик\w*|тгк)\b",
    r"\b(?:weed|cocaine|heroin|marijuana|ecstasy|methamphetamine|amphetamine|molly|mdma|lsd|ketamine|hashish|cannabis|fentanyl)\b"
 ],
 "алкоголь": [
    r"\b(?:алкогол\w*|водк\w*|виски|коньяк\w*|текил\w*|шампанск\w*|пив(?:о|а|ом|ка|ко|у)|бух(?:аю|аем|ать|ал|али|ой|ло|аешь|алово|ать)|похмел\w*|пьян\w*|опьян\w*|напь(?:юсь|емся|ёшься|ется|ются)|спирт\w*|вино|вина|вином|вину|джин|самогон\w*|ромом)\b",
    r"\b(?:vodka|whiskey|whisky|tequila|cognac|champagne|drunk|beer|alcohol)\b",
 ],
 "секс/откровенное": [
    r"\b(?:секс\w*|порн\w*|минет\w*|мастурб\w*|проститут\w*|эскортниц\w*|стриптиз\w*|изнасил\w*|сношен\w*|оргазм\w*|эрекци\w*|сос(?:ала|ала бы|ать член)|траха\w*|трахни|оттраха\w*)\b",
    r"\b(?:porn|nudes|orgasm|masturbat\w*|blowjob|pussy|dick|bitch|motherfuck\w*)\b",
 ],
 "английский мат": [
    r"\b(?:fuck\w*|shit\w*|motherfuck\w*|asshole\w*|bullshit|cunt\w*|fucked|fucker\w*)\b"
 ],
 "чувствительные темы": [
    r"\b(?:суицид\w*|самоубийств\w*|теракт\w*|терроризм\w*|экстремизм\w*|расстрел\w*|войн(?:а|ы|е|ой|у)|оккупац\w*|фашист\w*|мобилизац\w*|бомбёж\w*|путин\w*|кремл(?:ь|я|ём|е)|пропаганд\w*)\b",
    r"\b(?:suicide|terrorism|terrorist|genocide|warcrime)\b",
 ],
 "сомнительные выражения": [
    r"\b(?:косяк\w*|стафф|травк\w*|травой|кури(?:м|л|лa|шь|ть)|наркобарон\w*|таблетк\w*|порошок|шприц\w*|сигарет\w*|дым\w*|курев\w*|пластинк\w*|пья(?:н|ны))\b",
    r"\b(?:joint|blunt|smoke|high|pills|lean)\b"
 ]
}
REG={category:[re.compile(p,re.I|re.U) for p in variants] for category,variants in PATTERNS.items()}
def normalize(s):
    s=unicodedata.normalize("NFKC",s).lower().replace("ё","е")
    s=re.sub(r"\[(?:\d{1,2}:)?\d{1,2}:\d{1,2}(?:\.\d{1,3})?\]"," ",s)
    s=re.sub(r"\[(?:chorus|verse|intro|outro|куплет|припев)[^\]]*\]"," ",s,flags=re.I)
    s=re.sub(r"(?m)^\s*\[.*?\]\s*$"," ",s)
    return s
def token_count(s):return len(re.findall(r"\w+",s,re.U))
def classify(row):
    id=row["yandex_track_id"]
    file=next((x for x in [BASE/(id+".lrc"),BASE/(id+".txt")] if x.is_file()),None)
    base={"ID":id,"Исполнитель":row["artist"],"Песня":row["title"],
          "Яндекс Музыка":row["yandex_url"],"Аудио конкурента":row["source_file_url"],
          "Источник текста":("https://github.com/fcensor-data/FkCensorData/blob/main/lyrics/"+file.name) if file else "",
          "Текст найден":"да" if file else "нет",
          "Количество слов":0,"Слова-сигналы":"","Признаки":"","Оценка":0,
          "Результат":"","Комментарий":"","Проверка Яндекса":"не подтверждена",
          "Право на загрузку":"не подтверждено"}
    if not file:
        base.update({"Результат":"Без текста — ручная проверка","Комментарий":"В доступной базе конкурента нет текста для автоматического анализа."})
        return base
    try: raw=file.read_text(encoding="utf-8-sig",errors="replace")
    except OSError:
        base.update({"Результат":"Без текста — ручная проверка","Комментарий":"Не удалось прочитать файл текста."})
        return base
    s=normalize(raw)
    wc=token_count(s)
    base["Количество слов"]=wc
    if wc<18:
        base.update({"Результат":"Без текста — ручная проверка","Комментарий":"Текст слишком короткий, чтобы сделать вывод."})
        return base
    found={}
    for cat,regs in REG.items():
        matches=[]
        for reg in regs:
            matches.extend(m.group(0) for m in reg.finditer(s))
        if matches:
            # Compact examples only; not full lyric lines.
            c=collections.Counter(w.lower() for w in matches)
            found[cat]={"count":sum(c.values()),"examples":list(c)[:3]}
    strong=found.get("мат",{}).get("count",0)
    drugs=found.get("наркотики",{}).get("count",0)
    alcohol=found.get("алкоголь",{}).get("count",0)
    sexual=found.get("секс/откровенное",{}).get("count",0)
    english=found.get("английский мат",{}).get("count",0)
    sensitive=found.get("чувствительные темы",{}).get("count",0)
    weak=found.get("сомнительные выражения",{}).get("count",0)
    cyr=len(re.findall(r"[а-яё]",s,re.I))
    latin=len(re.findall(r"[a-z]",s,re.I))
    rus=cyr>latin*0.55
    score=(min(strong,8)*4+min(drugs,6)*3+min(sexual,6)*2+
       min(alcohol,5)*1.5+min(sensitive,4)*1+min(english,5)*(1 if rus else 0.35)+min(weak,5)*.25)
    base["Оценка"]=round(score,1)
    base["Признаки"]="; ".join(cat+f" ({v['count']})" for cat,v in found.items())
    base["Слова-сигналы"]="; ".join(cat+": "+", ".join(v["examples"]) for cat,v in found.items() if cat!="сомнительные выражения")[:280]
    if strong>=2 or (strong and (drugs or sexual or alcohol)) or drugs>=2 or (strong>=1 and score>=4):
        base["Результат"]="Приоритет 1 — вероятная цензура"
        base["Комментарий"]="Есть явные сигналы для проверки версии без цензуры. Наличие цензуры в Яндексе ещё не подтверждено."
    elif strong>=1 or drugs>=1 or sexual>=1 or (alcohol>=2) or (sensitive>=2) or (rus and english>=2):
        base["Результат"]="Приоритет 2 — возможная цензура"
        base["Комментарий"]="Есть признаки спорного содержания, но нужна проверка версии трека."
    elif alcohol or weak or sensitive or english:
        base["Результат"]="Низкий приоритет — слабые сигналы"
        base["Комментарий"]="Обнаружены общие/неоднозначные слова; они не доказывают, что песня цензурирована."
    else:
        base["Результат"]="Нет явных сигналов"
        base["Комментарий"]="В доступном тексте не выявлены предусмотренные словарём признаки. Это не исключает другие причины замены."
    return base

out=[classify(x) for x in candidates]
cnt=collections.Counter(x["Результат"] for x in out)
p1=sorted([x for x in out if x["Результат"].startswith("Приоритет 1")],key=lambda x:-x["Оценка"])
p2=sorted([x for x in out if x["Результат"].startswith("Приоритет 2")],key=lambda x:-x["Оценка"])
other=sorted([x for x in out if x not in p1 and x not in p2],key=lambda x:-x["Оценка"])
ordered=p1+p2+other
assert len(ordered)==874 and len(set(x["ID"] for x in ordered))==874
fields=list(ordered[0])
def save(filename,rs):
    with (OUT/filename).open("w",encoding="utf-8-sig",newline="") as f:
        w=csv.DictWriter(f,fieldnames=fields);w.writeheader();w.writerows(rs)
save("01-priority-1-swears-drugs.csv",p1)
save("02-priority-2-possible.csv",p2)
save("03-all-874-results.csv",ordered)
save("04-not-prioritized-internal.csv",other)
summary={
 "timestamp":datetime.now(timezone.utc).isoformat(),
 "total":874,"counts":dict(cnt),"priority1":len(p1),"priority2":len(p2),
 "shortlist":len(p1)+len(p2),"not_prioritized":len(other),
 "lyrics_found":sum(x["Текст найден"]=="да" for x in out),
 "lyrics_sufficient":sum(x["Количество слов"]>=18 for x in out),
 "repo_lyrics_count":len(list(BASE.glob("*.lrc")))+len(list(BASE.glob("*.txt"))),
 "original_access_verified":0,"actual_censorship_verified":0,
 "audio_decoded":0,"rights_verified":0,
 "sample_priority1":[{"id":x["ID"],"artist":x["Исполнитель"],"title":x["Песня"],"signals":x["Признаки"]} for x in p1[:12]],
 "sample_priority2":[{"id":x["ID"],"artist":x["Исполнитель"],"title":x["Песня"],"signals":x["Признаки"]} for x in p2[:12]],
 "no_import":True,"no_server_writes":True,
 "method":"Lexical triage of competitor-provided LRC/TXT only, not a finding of actual Yandex censorship."
}
(OUT/"00-summary.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")
print("CELIKOM_LYRICS_TRIAGE_SUMMARY "+json.dumps(summary,ensure_ascii=False,separators=(",",":")))

