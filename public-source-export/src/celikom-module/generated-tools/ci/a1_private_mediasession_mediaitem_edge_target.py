#!/usr/bin/env python3
"""Generate one ephemeral exact MediaItem-bearing producer call target from pinned signed DEX."""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
sys.path.insert(0,str(HERE))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_405_signed_mediasession_source_producer_audit as producer_audit

TARGET_METHOD_TOKEN="612d87030ce047ac"
TARGET_LOGICAL_ARGUMENT_POSITION=1
TARGET_MEDIAITEM_DESCRIPTOR=producer_audit.ITEM
ACC_ABSTRACT=0x0400


def xposed_argument_index(is_static: bool,logical_position: int) -> int:
    if logical_position<0:
        raise ValueError("MEDIAITEM_LOGICAL_POSITION_INVALID")
    return logical_position if is_static else logical_position-1


def mediaitem_parameter(method,flags: int,logical_position: int):
    is_static=bool(flags & audit.ACC_STATIC)
    index=xposed_argument_index(is_static,logical_position)
    parameters=audit.parse_types(method[2])
    if index<0 or index>=len(parameters):
        raise ValueError("MEDIAITEM_PARAMETER_INDEX_OUT_OF_RANGE")
    descriptor=parameters[index]
    if descriptor!=TARGET_MEDIAITEM_DESCRIPTOR:
        raise ValueError("SIGNED_MEDIAITEM_PARAMETER_TYPE_MISMATCH")
    return index,descriptor,is_static


def is_dex_member(name: str) -> bool:
    return bool(re.fullmatch(r"classes(?:[2-9]|[1-9][0-9]+)?\.dex",name))


def locate_target(splits):
    found=[]
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for member in archive.infolist():
                if not is_dex_member(member.filename):
                    continue
                dex=audit.Dex(archive.read(member.filename))
                for method,flags,code_off in audit.method_definitions_with_flags(dex):
                    if producer_audit.token_parts(*method)!=TARGET_METHOD_TOKEN:
                        continue
                    if code_off==0 or flags & ACC_ABSTRACT:
                        raise ValueError("SIGNED_MEDIAITEM_TARGET_HAS_NO_BODY")
                    index,parameter_descriptor,is_static=mediaitem_parameter(
                        method,flags,TARGET_LOGICAL_ARGUMENT_POSITION)
                    found.append({
                        "owner_descriptor":method[0],
                        "method_name":method[1],
                        "method_descriptor":method[2],
                        "mediaitem_parameter_index":index,
                        "mediaitem_parameter_descriptor":parameter_descriptor,
                        "is_static":is_static,
                    })
    if len(found)!=1:
        raise ValueError("SIGNED_MEDIAITEM_TARGET_NOT_UNIQUE")
    return found[0]


def write_target(target,destination:Path):
    def literal(value):
        return json.dumps(value,ensure_ascii=True)
    owner_name=target["owner_descriptor"][1:-1].replace("/",".")
    content="""package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;

/** Ephemeral exact target generated only from the pinned publisher-signed 2025 DEX. */
final class PrivateMediaItemSessionProducerTarget {
    private PrivateMediaItemSessionProducerTarget() {}
    static String methodToken() { return %s; }
    static String ownerClassName() { return %s; }
    static String methodName() { return %s; }
    static String methodDescriptor() { return %s; }
    static String mediaItemParameterDescriptor() { return %s; }
    static int mediaItemArgumentIndex() { return %d; }
    static boolean isStatic() { return %s; }

    static Method resolve(ClassLoader loader) throws Exception {
        Class<?> owner=Class.forName(ownerClassName(),false,loader);
        Method found=null;
        for(Method method:owner.getDeclaredMethods()) {
            if(!methodName().equals(method.getName())
                    ||!methodDescriptor().equals(descriptor(method)))continue;
            if(found!=null)throw new IllegalStateException("MEDIAITEM_TARGET_AMBIGUOUS");
            found=method;
        }
        if(found==null)throw new NoSuchMethodException("MEDIAITEM_TARGET_NOT_FOUND");
        found.setAccessible(true);
        return found;
    }

    private static String descriptor(Method method) {
        StringBuilder value=new StringBuilder("(");
        for(Class<?> parameter:method.getParameterTypes())value.append(typeDescriptor(parameter));
        return value.append(")").append(typeDescriptor(method.getReturnType())).toString();
    }

    private static String typeDescriptor(Class<?> type) {
        if(type.isArray())return type.getName().replace('.','/');
        if(type==void.class)return "V";
        if(type==boolean.class)return "Z";
        if(type==byte.class)return "B";
        if(type==char.class)return "C";
        if(type==short.class)return "S";
        if(type==int.class)return "I";
        if(type==long.class)return "J";
        if(type==float.class)return "F";
        if(type==double.class)return "D";
        return "L"+type.getName().replace('.','/')+";";
    }
}
""" % (
        literal(TARGET_METHOD_TOKEN),
        literal(owner_name),
        literal(target["method_name"]),
        literal(target["method_descriptor"]),
        literal(target["mediaitem_parameter_descriptor"]),
        target["mediaitem_parameter_index"],
        "true" if target["is_static"] else "false",
    )
    destination.parent.mkdir(parents=True,exist_ok=True)
    destination.write_text(content,encoding="utf-8")


def run(xapk:Path,private_java:Path):
    if os.environ.get("GITHUB_ACTIONS")!="true":
        raise RuntimeError("EPHEMERAL_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES:
        raise ValueError("SIGNED_MEDIAITEM_XAPK_SIZE_MISMATCH")
    if trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256:
        raise ValueError("SIGNED_MEDIAITEM_XAPK_SHA_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-405-mediaitem-target-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if len(splits)!=16:
            raise ValueError("SIGNED_MEDIAITEM_SPLIT_COUNT_MISMATCH")
        signer=audit.verify_split_set(splits)
        if signer.get("verified_issuer_signed_splits")!=16:
            raise ValueError("SIGNED_MEDIAITEM_ISSUER_SIGNER_MISMATCH")
        bases=[]
        for apk in splits:
            meta=trusted.package_metadata(apk)
            if meta.get("name")!="ru.yandex.music" or meta.get("versionCode")!="24025542":
                raise ValueError("SIGNED_MEDIAITEM_PACKAGE_VERSION_MISMATCH")
            if not meta.get("split"):
                bases.append(apk)
        if len(bases)!=1 or trusted.sha256_file(bases[0])!=trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("SIGNED_MEDIAITEM_BASE_APK_MISMATCH")
        target=locate_target(splits)
        write_target(target,private_java)
        return target


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    parser.add_argument("--private-java",required=True,type=Path)
    args=parser.parse_args()
    run(args.xapk,args.private_java)
    print("A1_405_MEDIAITEM_SESSION_EDGE_TARGET_GENERATED")


if __name__=="__main__":
    main()
