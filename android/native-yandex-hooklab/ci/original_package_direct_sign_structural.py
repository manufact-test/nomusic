#!/usr/bin/env python3
"""Disposable structural A/B: directly re-sign pinned #170 splits, no ZIP rebuild.

Distinguishes the previous full ZIP rebuild from the unavoidable independent
signer. No APK is installed, uploaded or distributed, no signature bypass or
publisher credential/DRM access, no private owner signer and no device used.
"""
from __future__ import annotations

import contextlib
import io
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile
import zipfile

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import clone_native_splits_ephemeral as source
import clone_native_splits_arsclib_ephemeral as arsc

def fail(reason: str) -> None:
    if not re.fullmatch(r"[A-Z][A-Z0-9_]{5,96}",reason):
        reason="DIRECT_SIGN_STRUCTURAL_UNKNOWN"
    raise ValueError(reason)

def run() -> dict:
    if (os.getenv("GITHUB_ACTIONS")!="true"
            or os.getenv("CELIKOM_170_DIRECT_SIGN_STRUCTURAL")!="1"):
        fail("DIRECT_SIGN_STRUCTURAL_GITHUB_CI_ONLY")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-direct-sign-only-") as directory:
        work=Path(directory)
        archive=work/"original-170.xapk"
        size,digest=source.gpr.download(archive)
        if size!=60433885 or digest!=source.ARCHIVE_SHA:
            fail("DIRECT_SIGN_STRUCTURAL_SOURCE_PIN_MISMATCH")
        original=source.gpr.split_apks(archive,work)
        if len(original)!=5:
            fail("DIRECT_SIGN_STRUCTURAL_FIVE_SPLITS_REQUIRED")
        with contextlib.redirect_stdout(io.StringIO()):
            source.gpr.inspect_publisher(original)
        key=work/"lab-only.jks"
        arsc.run([
            "keytool","-genkeypair","-storetype","JKS",
            "-keystore",str(key),"-storepass","ephemeral-170-direct",
            "-keypass","ephemeral-170-direct","-alias","lab",
            "-keyalg","RSA","-keysize","2048","-validity","1",
            "-dname","CN=CELIKOM Direct-Signing Lab, O=CELIKOM, C=XX"
        ],"DIRECT_SIGN_STRUCTURAL_KEYGEN",90)
        modes={}
        for mode,opts in (
            ("default",[]),
            ("v2_only",["--v1-signing-enabled","false"]),
        ):
            cert=None
            signed=[]
            mode_error="NONE"
            altered_counts={"added":0,"removed":0,"changed":0}
            source_stamp_removed=False
            for index,apk in enumerate(original):
                trial=work/("direct-"+mode+"-"+str(index)+".apk")
                shutil.copyfile(apk,trial)
                try:
                    arsc.run([
                        source.sdk_tool("apksigner"),"sign",
                        "--ks",str(key),"--ks-pass","pass:ephemeral-170-direct",
                        "--ks-key-alias","lab","--key-pass","pass:ephemeral-170-direct",
                        "--min-sdk-version","28","--v4-signing-enabled","false",
                        *opts,str(trial)
                    ],"DIRECT_SIGN_STRUCTURAL_RESIGN",120)
                    result=arsc.run([
                        source.sdk_tool("apksigner"),"verify",
                        "--print-certs",str(trial)
                    ],"DIRECT_SIGN_STRUCTURAL_VERIFY",90)
                except Exception:
                    mode_error="SIGN_OR_VERIFY_REJECTED"
                    break
                values=[
                    re.sub(r"[^a-f0-9]","",x.lower())
                    for x in re.findall(
                        r"certificate SHA-256 digest:\s*([0-9a-fA-F:]+)",result)
                ]
                if len(values)!=1 or len(values[0])!=64:
                    mode_error="CERTIFICATE_PARSE_FAILED"
                    break
                if values[0]==source.RUSTORE_SHA256_CERT:
                    fail("DIRECT_SIGN_STRUCTURAL_PUBLISHER_CERT_UNEXPECTED")
                if cert is not None and cert!=values[0]:
                    mode_error="LAB_CERTIFICATE_MISMATCH"
                    break
                cert=values[0]
                if source.apkmeta(trial)!=source.apkmeta(apk):
                    mode_error="PACKAGE_METADATA_CHANGED"
                    break
                if source.native_payload_hashes(trial)!=source.native_payload_hashes(apk):
                    mode_error="DEX_OR_NATIVE_PAYLOAD_CHANGED"
                    break
                try:
                    with zipfile.ZipFile(apk) as old, zipfile.ZipFile(trial) as newer:
                        immutable=("AndroidManifest.xml","resources.arsc")
                        for n in immutable:
                            old_exists=n in old.namelist()
                            new_exists=n in newer.namelist()
                            if old_exists!=new_exists or (
                                    old_exists and old.read(n)!=newer.read(n)):
                                fail("DIRECT_SIGN_STRUCTURAL_IMMUTABLE_RESOURCE_DRIFT")
                        before={
                            n:old.read(n) for n in old.namelist()
                            if not n.startswith("META-INF/")
                        }
                        after={
                            n:newer.read(n) for n in newer.namelist()
                            if not n.startswith("META-INF/")
                        }
                        if before!=after:
                            oldnames=set(before)
                            newnames=set(after)
                            added=newnames-oldnames
                            removed=oldnames-newnames
                            changed={name for name in oldnames&newnames
                                     if before[name]!=after[name]}
                            altered_counts={
                                "added":min(99,len(added)),
                                "removed":min(99,len(removed)),
                                "changed":min(99,len(changed)),
                            }
                            # Source Stamp records its own publisher signing
                            # identity. A new independent signer must remove
                            # that STAMP; keeping it would misrepresent issuer
                            # trust. All other non-signature payload bytes
                            # remain exact. Never forge or reissue the stamp.
                            if not added and not changed and removed=={
                                    "stamp-cert-sha256"}:
                                source_stamp_removed=True
                            else:
                                mode_error="NON_SIGNATURE_ZIP_MEMBER_DIFFERENCE"
                                break
                except (OSError,zipfile.BadZipFile):
                    mode_error="ZIP_VERIFY_UNAVAILABLE"
                    break
                signed.append(trial)
            modes[mode]={
                "all_five_structurally_signed":len(signed)==5 and mode_error=="NONE",
                "failure_category":mode_error,
                "non_signature_diff_counts_bounded":altered_counts,
                "publisher_source_stamp_removed_not_spoofed":source_stamp_removed,
                "original_namespace_preserved":True,
                "issuer_certificate_not_used":True,
            }
        return {
            "verdict": ("DIRECT_SIGN_STRUCTURAL_OPTION_EXISTS"
                if any(v["all_five_structurally_signed"] for v in modes.values())
                else "DIRECT_SIGN_STRUCTURAL_NO_SUPPORTED_OPTION"),
            "modes":modes,"no_apk_export":True,"no_vendor_payload_modification":True,
            "no_signature_bypass":True,"no_owner_device":True,
        }

if __name__=="__main__":
    try:
        print(json.dumps(run(),sort_keys=True))
    except Exception as exc:
        reason=str(exc)
        if not re.fullmatch(r"[A-Z][A-Z0-9_]{5,96}",reason):
            reason="DIRECT_SIGN_STRUCTURAL_RUN_FAILED"
        print(json.dumps({"result":reason,"no_apk_export":True,"no_owner_device":True}))
        raise SystemExit(2)
