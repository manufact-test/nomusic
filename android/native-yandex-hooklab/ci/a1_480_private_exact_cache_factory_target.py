#!/usr/bin/env python3
"""Generate PRIVATE own Java reflection target after exact signed DEX proof.

Only two factory implementations that read DataSpec.key OR Uri.toString
can be considered. A mismatch fails closed; raw vendor symbols never
appear in CI logs, repository sources or downloadable reports.
"""
from __future__ import annotations
import argparse
import json
import os
from pathlib import Path
import re
import tempfile
import zipfile
import lft2_class_inspection as trusted
import a1_private_uc2_dataspec_position_contract as previous

audit=trusted.audit
UC2="LUC2;"
PROTO="(LUC2;)Ljava/lang/String;"

def targets(dexes):
    keys=[]
    classes={}
    methods=[]
    for dex in dexes:
        for i in range(dex.class_count):
            at=dex.class_offset+i*32
            owner=dex.descriptor(dex.u32(at))
            if owner==UC2:
                keys.extend(name for kind,name,typ in previous.fields_for(dex,i)
                            if kind=="instance" and typ=="Ljava/lang/String;")
            interface_off=dex.u32(at+12)
            if interface_off and dex.u32(interface_off)<=12:
                classes[owner]=tuple(dex.descriptor(dex.u16(interface_off+4+j*2))
                                     for j in range(dex.u32(interface_off)))
    if len(keys)!=1:raise ValueError("A1_480_UC2_ONE_KEY_FIELD_REQUIRED")
    for dex in dexes:
        for method,flags,code in audit.method_definitions_with_flags(dex):
            owner,name,proto=method
            if proto!=PROTO or not code:continue
            shape={"key":0,"uri":0,"url":0,"null":0}
            for _pc,op,words in audit.instructions(dex,code):
                if 0x38<=op<=0x3d:shape["null"]+=1
                if op==0x54 and len(words)>1:
                    f_owner,f_name,f_type=audit.field_id(dex,words[1])
                    if f_owner==UC2 and f_type=="Ljava/lang/String;" and f_name==keys[0]:
                        shape["key"]+=1
                    if f_owner==UC2 and f_type=="Landroid/net/Uri;":
                        shape["uri"]+=1
                if op in audit.INVOKES and len(words)>1:
                    callee=dex.method(words[1])
                    if callee[0]=="Landroid/net/Uri;" and callee[1]=="toString":
                        shape["url"]+=1
            if all(shape.values()) and not(flags&0x0008):
                # Signed implementation must declare an interface with the
                # same method; runtime will require exactly the signed class.
                if not classes.get(owner):
                    raise ValueError("A1_480_KEY_IMPLEMENTER_INTERFACE_ABSENT")
                methods.append(method)
    methods=sorted(set(methods))
    if len(methods)!=2:
        raise ValueError("A1_480_CACHE_FACTORY_EXACT_TWO_SHAPES_REQUIRED:"+str(len(methods)))
    return methods

def generate(methods):
    names=[]
    for owner,name,proto in methods:
        if not (owner.startswith("L") and owner.endswith(";") and proto==PROTO):
            raise ValueError("A1_480_PRIVATE_CLASS_SHAPE_DRIFT")
        names.append((owner[1:-1].replace("/","."),name))
    lines=[
        "package pro.celikom.a1exitwitness;",
        "final class PrivateA1480CacheKeyFactoryTarget {",
        "  static java.lang.reflect.Method[] resolve(ClassLoader loader) throws Exception {",
        '    Class<?> spec=Class.forName("UC2",false,loader);',
        "    if(spec==null)throw new NoSuchMethodException();",
        "    java.lang.reflect.Method[] targets=new java.lang.reflect.Method[2];",
    ]
    for i,(owner,name) in enumerate(names):
        lines += [
            f"    Class<?> owner{i}=Class.forName({json.dumps(owner)},false,loader);",
            f"    java.lang.reflect.Method target{i}=owner{i}.getDeclaredMethod({json.dumps(name)},spec);",
            f"    if(target{i}.getReturnType()!=String.class)",
            '      throw new NoSuchMethodException("SIGNED_CACHE_FACTORY_RETURN");',
            f"    target{i}.setAccessible(true);",
            f"    targets[{i}]=target{i};"
        ]
    lines += ["    return targets;","  }","  private PrivateA1480CacheKeyFactoryTarget() {}","}"]
    return "\n".join(lines)+"\n"

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",type=Path,required=True)
    parser.add_argument("--private-java",type=Path,required=True)
    args=parser.parse_args()
    if os.getenv("GITHUB_ACTIONS")!="true" or os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("PRIVATE_SIGNED_GITHUB_CI_ONLY")
    if args.private_java.exists():
        raise ValueError("A1_480_PRIVATE_TARGET_ALREADY_EXISTS")
    if args.xapk.stat().st_size!=trusted.PINNED_XAPK_BYTES or trusted.sha256_file(args.xapk)!=trusted.PINNED_XAPK_SHA256:
        raise ValueError("PINNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-480-private-cache-") as temp:
        splits=audit.unbundle_candidate(args.xapk,Path(temp))
        if len(splits)!=16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16:
            raise ValueError("SIGNED_XAPK_16_SPLITS_REQUIRED")
        dexes=[]
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if re.fullmatch(r"classes[0-9]*\.dex",member.filename):
                        if member.file_size>audit.DEX_MAX:raise ValueError("SIGNED_DEX_TOO_BIG")
                        dexes.append(audit.Dex(archive.read(member.filename)))
        if len(dexes)!=6:raise ValueError("SIGNED_SIX_DEX_REQUIRED")
        exact=targets(dexes)
    args.private_java.parent.mkdir(parents=True,exist_ok=True)
    args.private_java.write_text(generate(exact),encoding="utf-8")
    print("A1_480_PRIVATE_EXACT_TWO_CACHE_FACTORY_TARGETS_PASS")

if __name__=="__main__":main()
