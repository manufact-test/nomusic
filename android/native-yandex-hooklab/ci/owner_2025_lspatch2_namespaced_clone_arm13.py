#!/usr/bin/env python3
"""Build the namespaced CELIKOM APK from verified publisher input.

The normal ARM13 runtime experiment remains separate. Explicit build-only mode
packages and signs the current module but makes no runtime or audio claim.
"""
from __future__ import annotations
import hashlib
import json
import os
import shutil
from pathlib import Path
import platform
import re
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
import zipfile

HERE=Path(__file__).resolve().parent
ROOT=HERE.parent
sys.path.insert(0,str(ROOT))
import clone_native_splits_ephemeral as source
from clone_native_splits_arsclib_ephemeral import download_editor
from clone_main_crash_buffer import classify_main_exit_status, classify_main_crash_buffer
from ci.a1_metrica_witness_private_parser import (
    scoped_metrica_witness,host0_complete_original_harness_registration,mode0_packaged_source_startup_status
)
from ci.a1_metrica_service_snapshot import classify_metrica_service_snapshot
from merge_lab_splits_ephemeral import verify_merged_payloads
from clone_lspatch_loader_zero import verify_native_loader_elf_offsets
from ci.owner_2025_lspatch2_resigned_native_arm13 import wrap_lab_base
from ci.owner_2025_gpr_lab_clone_no_bypass_arm13 import (
    guest,cmd,stop,verified_orig_paths,apk_name,install_clones,lab_sdk_tool,
    ORIGINAL,SPLITS,CODE
)
from ci.owner_2025_same_name_own_key_arm13_control import sign_same_name
from ci.a1_resource_package_rename import (
    rewrite_exact_namespace,package_names,InvalidResourceTable,
    classify_outer_signing_change,only_expected_own_v1_signing_changes
)
from ci.a1_passport_sync_exact import (
    rewrite_exact_sync_authority, rewrite_exact_owned_account_type,
    PassportResourceMismatch)
import ci.owner_2025_gpr_arm13_signed_control as publisher_control
from owner_phone_diagnostic_artifact import (
    export_after_native_acceptance, export_after_owner_approved_manual_test,
    export_after_build_only)
from ci.a1_persistent_owner_signer import prepare_persistent_owner_keystore, normalize_sha256
from ci.a1_405_clone_manifest_version import (
    bump_owned_clone_manifest_version, CloneVersionMismatch
)
from ci.a1_463_host_trampoline_manifest import append_restart_activity, UnsafeManifest
from ci.a1_496_update_install_manifest import add_update_install_permission, UnsafeUpdateManifest
from ci.a1_463_own_dex_additive import append_owned_dex, UnsafeOwnedDex

# Scoped native verification: exact signing helper is now restored, no payload allowlist broadened.
BRANCH="recovery/android-a1-437-next-track-safe-buttons-20261218"
RESTART_TRIAL=(os.getenv("CELIKOM_A1_RESTART_TRIAL")=="1")
RESTART_BRANCH="experiment/android-a1-471-switch-diagnostic-v24025596-20261219"
A1_472_RESTART_BRANCH="experiment/android-a1-472-switch-restart-forensics-v24025598-20261219"
A1_474_RESTART_BRANCH="experiment/android-a1-474-framework-activity-restart-v24025600-20261219"
A1_476_RESTART_BRANCH="experiment/android-a1-476-convergence-source-proof-v24025602-20261219"
A1_477_RESTART_BRANCH="experiment/android-a1-477-source-read-export-v24025603-20261219"
A1_478_RESTART_BRANCH="experiment/android-a1-478-stop-dto-revoke-v24025603-20261219"
A1_479_RESTART_BRANCH="experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219"
# A1-480: one exact owner-authorized single APK with scoped cache-key mode
# and upload UI. No generic branch allowance or downgrade. A first install is
# permitted only through the explicitly marked private build-only path below.
A1_480_RESTART_BRANCH="work/android-a1-480-upload-ui-and-single-player-20261219"
A1_481_BRANCH="work/android-a1-481-ui-forensic-stop-start-20261220"
A1_482_BRANCH="work/android-a1-482-ui-status-forensics-restart-cover-20261220"
A1_483_BRANCH="work/android-a1-483-status-runtime-cover-20261220"
A1_484_BRANCH="work/android-a1-484-restore-playback-status-and-upload-card-20261220"
A1_485_BRANCH="work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220"
A1_486_BRANCH="work/android-a1-486-trial-benefits-rights-20261220"
A1_487_BRANCH="work/android-a1-487-notification-benefits-copy-20261220"
A1_488_BRANCH="investigate/android-a1-488-false-none-root-cause-20261220"
A1_489_BRANCH="work/android-a1-489-status-resolution-20261220"
A1_491_BRANCH="fix/android-a1-491-floki-catalogue-identity-20261220"
A1_492_BRANCH="fix/android-a1-492-diagnostics-krylya-20261220"
A1_493_BRANCH="fix/android-a1-493-status-benefits-coldstart-20261220"
A1_494_BRANCH="fix/android-a1-494-unified-20261220"
A1_495_BRANCH="fix/android-a1-495-background-status-lifecycle-20261220"
A1_496_BRANCH="feature/android-main-update-center-20261220"
A1_502_MAIN_BRANCH="main"
UPDATE_CENTER=(os.getenv("CELIKOM_A1_UPDATE_CENTER_ENABLED")=="1")
DEST=source.DEST
VERSION=os.getenv("CELIKOM_A1_SOURCE_VERSION_CODE","24025542")
if not VERSION.isascii() or not VERSION.isdigit() or int(VERSION)<24025542:
    raise RuntimeError("OWNER_SOURCE_VERSION_CODE_NOT_MONOTONIC")
ANDROID="{http://schemas.android.com/apk/res/android}"
KNOWN_SIGNATURE_PERMISSIONS={
    "com.yandex.permission.READ_CREDENTIALS",
    "com.yandex.music.RELAY_PERMISSION",
}
# Globally unique in this clone; original Yandex remains the owner of its
# original provider and signature-protected permission declarations.
GLOBAL_PROVIDER="com.yandex.preinstallsatellite.appmetrica.provider"

# The original Passport SDK forms these own-content-provider authorities at
# runtime from Context.getPackageName(). The generic hash-only provider rewrite
# broke that SDK contract: its client looked up an authority that the cloned
# Manifest did not declare and received a null ContentProviderClient.
# These are CELIKOM-owned, package-specific authorities, never publisher ones.
PASSPORT_OWN_PROVIDER_PREFIXES = {
    "com.yandex.passport.internal.provider.InternalProvider":
        "com.yandex.passport.internal.provider.",
    "com.yandex.passport.internal.authsdk.AuthSdkProvider":
        "com.yandex.passport.authsdk.provider.",
    "com.yandex.passport.internal.sso.SsoContentProvider":
        "com.yandex.passport.internal.sso.",
}


def _own_passport_provider_authority(component, current):
    """Exact original SDK-generated own authority, with fail-closed input."""
    prefix = PASSPORT_OWN_PROVIDER_PREFIXES.get(component)
    if prefix is None:
        return None
    original = prefix + ORIGINAL
    previous_hashed = (DEST + ".provider."
                       + hashlib.sha256(original.encode("utf-8")).hexdigest()[:16])
    expected = prefix + DEST
    if not current or ";" in current or current.startswith("@"):
        stop("PASSPORT_OWN_PROVIDER_SINGLE_LITERAL_REQUIRED")
    if current not in (original, previous_hashed, expected):
        stop("PASSPORT_OWN_PROVIDER_SOURCE_AUTHORITY_MISMATCH")
    return expected



def require_guest():
    if (os.getenv("GITHUB_ACTIONS")!="true"
        or os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"
        or os.getenv("GITHUB_REF_NAME")!=BRANCH
        or os.getenv("CELIKOM_CLEAN_ANDROID_NATIVE_REDDROID")!="1"
        or platform.machine()!="aarch64"):
        stop("NAMESPACED_LSPATCH2_DISPOSABLE_ARM13_ONLY")
    if (guest("getprop","ro.build.version.sdk").stdout.strip()!="33"
        or guest("getprop","sys.boot_completed").stdout.strip()!="1"
        or guest("pm","path",ORIGINAL).stdout.strip()
        or guest("pm","path",DEST).stdout.strip()):
        stop("NAMESPACED_LSPATCH2_FRESH_ANDROID13_REQUIRED")


def digest_bytes(data):
    return hashlib.sha256(data).hexdigest()



def _outer_signer_cert_sha256(apk):
    """Verify exactly one APK signer and return its SHA-256, without logging."""
    result=cmd([lab_sdk_tool("apksigner"),"verify","--verbose",
                "--print-certs","--min-sdk-version","24",str(apk)],timeout=100)
    if result.returncode:
        stop("NAMESPACE_OWN_SIGNING_CERT_VERIFY_FAILED")
    fingerprints=re.findall(
        r"(?im)^\s*Signer #1 certificate SHA-256 digest:\s*([0-9a-f]{64})\s*$",
        result.stdout or "")
    if len(fingerprints)!=1:
        stop("NAMESPACE_OWN_SIGNING_CERT_UNIQUE_FAILED")
    return fingerprints[0].lower()


def _firebase_resource_table_parity(original_apk,clone_apk):
    """Name/package only from aapt resource table; no values leave CI."""
    def scan(apk):
        result=cmd(["aapt","dump","resources",str(apk)],timeout=120)
        if result.returncode!=0 or not result.stdout:
            return {"pair":"UNKNOWN","namespace":"UNKNOWN"}
        raw=result.stdout
        names=("google_app_id","gcm_defaultSenderId")
        has=[bool(re.search(r"(?:^|[\\s:])string/"+re.escape(name)+
                             r"(?=[:\\s])",raw,re.MULTILINE))
             for name in names]
        pair="BOTH" if all(has) else "PARTIAL" if any(has) else "NONE"
        packages=set(re.findall(r"(?m)^\\s*Package(?: Group)?\\s+\\d+[^\\n]*?\\bname=([^\\s]+)",raw))
        own=DEST in packages
        stock=ORIGINAL in packages
        namespace=("BOTH_NAMES" if own and stock else "CLONE_ONLY"
                   if own else "ORIGINAL_ONLY" if stock else
                   "UNKNOWN" if not packages else "OTHER")
        return {"pair":pair,"namespace":namespace}
    stock=scan(original_apk)
    clone=scan(clone_apk)
    return {"publisher_resource_names":stock["pair"],
            "clone_resource_names":clone["pair"],
            "publisher_table_namespace":stock["namespace"],
            "clone_table_namespace":clone["namespace"],
            "source_strings_or_values_logged":False,
            "original_or_clone_apk_modified_by_audit":False}


def _rename_only_owned_outer_resource_package(single, work, key):
    """One opt-in A/B: rewrite one outer ARSC package-name field only.

    All other ZIP member payloads must match, including the byte-identical
    nested publisher original and LSPatch loader. Do not touch publisher XAPK.
    """
    unsigned=work/"celikom-namespace-only-unsigned.apk"
    aligned=work/"celikom-namespace-only-aligned.apk"
    try:
        with zipfile.ZipFile(single,"r") as old:
            entries=old.infolist()
            if len(entries)!=len({info.filename for info in entries}):
                stop("NAMESPACE_DUPLICATE_ZIP_ENTRIES")
            if "resources.arsc" not in {info.filename for info in entries}:
                stop("NAMESPACE_OUTER_RESOURCE_TABLE_ABSENT")
            before=old.read("resources.arsc")
            source_names=package_names(before)
            if source_names.count(ORIGINAL)!=1 or DEST in source_names:
                stop("NAMESPACE_RESOURCE_PACKAGE_NOT_EXACT_SOURCE")
            after=rewrite_exact_namespace(before,ORIGINAL,DEST)
            if tuple(x for x in package_names(after) if x!=DEST) != tuple(
                x for x in source_names if x!=ORIGINAL):
                stop("NAMESPACE_NON_SOURCE_RESOURCE_PACKAGE_CHANGED")
            with zipfile.ZipFile(unsigned,"w",allowZip64=True) as new:
                new.comment=old.comment
                for info in entries:
                    # Copy every other entry unmodified, including actual
                    # nested signed original, code, libs, keys and assets.
                    member=(after if info.filename=="resources.arsc"
                            else old.read(info.filename))
                    new.writestr(info,member)
        done=cmd([lab_sdk_tool("zipalign"),"-f","-p","4",
                  str(unsigned),str(aligned)],timeout=120)
        if done.returncode:
            stop("NAMESPACE_PATCH_ZIPALIGN_FAILED")
        resign_own(aligned,key)
        if apk_name(aligned).get("name")!=DEST:
            stop("NAMESPACE_PATCH_APK_IDENTITY_DRIFT")
        changed_names=[]
        diff_counts={label:0 for label in (
            "V1_MANIFEST","V1_SIGNATURE_FILE","V1_SIGNATURE_BLOCK",
            "OTHER_META_INF","NON_META_INF_APP_CONTENT")}
        # Both independently signed ZIPs must have an identical member set,
        # order and contents, except exact ARSC bytes and *three* outer
        # signing metadata members determined by the prior A/B native audit.
        with zipfile.ZipFile(single) as old,zipfile.ZipFile(aligned) as new:
            if old.namelist()!=new.namelist() or new.testzip() is not None:
                stop("NAMESPACE_PATCH_ZIP_STRUCTURE_DRIFT")
            for name in old.namelist():
                if name=="resources.arsc":
                    if new.read(name)!=after:
                        stop("NAMESPACE_PATCH_ARSCTABLE_DRIFT")
                elif digest_bytes(old.read(name))!=digest_bytes(new.read(name)):
                    changed_names.append(name)
                    diff_counts[classify_outer_signing_change(name)]+=1
        if not only_expected_own_v1_signing_changes(changed_names):
            print("NAMESPACE_OUTER_DIFF_REJECTED "+json.dumps({
                "changed_member_types":diff_counts,
                "member_names_or_payloads_logged":False,
                "vendor_content_exempted":False},sort_keys=True),flush=True)
            stop("NAMESPACE_PATCH_NON_RESOURCE_PAYLOAD_CHANGED")
        # The prepatch and postpatch outer APK must BOTH cryptographically
        # verify with the EXACT SAME independently generated CELIKOM signer.
        # This is never the embedded publisher signature or signing key.
        if _outer_signer_cert_sha256(single)!=_outer_signer_cert_sha256(aligned):
            stop("NAMESPACE_PATCH_OWN_SIGNING_CERT_CHANGED")
        own_signing_entries_updated=len(changed_names)
        print("NAMESPACE_SIGNER_DIFF_CONFIRMED "+json.dumps({
            "modified_signer_members":own_signing_entries_updated,
            "modified_app_members":0,
            "same_own_signing_certificate":True,
            "member_names_or_payloads_logged":False},sort_keys=True),flush=True)
        aligned_elf=verify_native_loader_elf_offsets(aligned)
        if not all(row["page_aligned_4096"] for row in aligned_elf.values()):
            stop("NAMESPACE_PATCH_NATIVE_LOADER_ALIGNMENT_INVALID")
    except (OSError,ValueError,InvalidResourceTable,zipfile.BadZipFile):
        stop("NAMESPACE_PATCH_VERIFIED_RESOURCE_FAILED")
    return aligned, min(own_signing_entries_updated,16)



def _repair_only_owned_passport_sync(single, work, key):
    """One verified clone-only resource-string fix; no Passport code or auth bypass."""
    unsigned=work/"passport-sync-own-unsigned.apk"
    aligned=work/"passport-sync-own-aligned.apk"
    try:
        with zipfile.ZipFile(single) as old:
            entries=old.infolist()
            if len(entries)!=len({info.filename for info in entries}):
                stop("PASSPORT_PATCH_DUPLICATE_ZIP_ENTRIES")
            before=old.read("resources.arsc")
            after=rewrite_exact_sync_authority(before,ORIGINAL,DEST)
            if os.getenv("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL")=="1":
                after=rewrite_exact_owned_account_type(after,ORIGINAL,DEST)
            with zipfile.ZipFile(unsigned,"w",allowZip64=True) as out:
                out.comment=old.comment
                for info in entries:
                    out.writestr(info,after if info.filename=="resources.arsc"
                                 else old.read(info.filename))
        if cmd([lab_sdk_tool("zipalign"),"-f","-p","4",
                str(unsigned),str(aligned)],timeout=120).returncode:
            stop("PASSPORT_PATCH_ZIPALIGN_FAILED")
        resign_own(aligned,key)
        changed=[]
        with zipfile.ZipFile(single) as old,zipfile.ZipFile(aligned) as new:
            if old.namelist()!=new.namelist() or new.testzip() is not None:
                stop("PASSPORT_PATCH_ZIP_STRUCTURE_DRIFT")
            for name in old.namelist():
                if name=="resources.arsc":
                    if new.read(name)!=after:
                        stop("PASSPORT_PATCH_RESOURCE_DRIFT")
                elif digest_bytes(old.read(name))!=digest_bytes(new.read(name)):
                    changed.append(name)
        if not only_expected_own_v1_signing_changes(changed):
            stop("PASSPORT_PATCH_NON_RESOURCE_PAYLOAD_CHANGED")
        if _outer_signer_cert_sha256(single)!=_outer_signer_cert_sha256(aligned):
            stop("PASSPORT_PATCH_OWN_CERT_CHANGED")
        if apk_name(aligned).get("name")!=DEST:
            stop("PASSPORT_PATCH_APP_ID_CHANGED")
        elf=verify_native_loader_elf_offsets(aligned)
        if not all(x["page_aligned_4096"] for x in elf.values()):
            stop("PASSPORT_PATCH_NATIVE_ALIGNMENT_CHANGED")
        # The signed embedded publisher input is preserved byte-for-byte.
        with zipfile.ZipFile(single) as old,zipfile.ZipFile(aligned) as new:
            if old.read("assets/lspatch/origin.apk")!=new.read("assets/lspatch/origin.apk"):
                stop("PASSPORT_PATCH_INNER_ORIGIN_CHANGED")
    except (OSError,ValueError,PassportResourceMismatch,zipfile.BadZipFile):
        stop("PASSPORT_PATCH_VERIFICATION_FAILED")
    print("PASSPORT_SYNC_OWN_RESOURCE_PARITY_OK",flush=True)
    if os.getenv("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL")=="1":
        print("PASSPORT_ACCOUNT_OWN_TYPE_RESOURCE_PARITY_OK",flush=True)
    return aligned


def patch_manifest(data):
    raw,stats=source.rewrite_manifest(data.decode("utf-8"))
    root=ET.fromstring(raw)
    permissions_removed=0
    providers_rewritten=0
    passport_providers_seen=set()
    for entry in list(root):
        if entry.tag=="permission":
            name=entry.attrib.get(ANDROID+"name","")
            if name in KNOWN_SIGNATURE_PERMISSIONS:
                # Do not shadow the publisher's system signature permission.
                if entry.attrib.get(ANDROID+"protectionLevel")!="signature":
                    stop("NAMESPACED_CLONE_PERMISSION_PROTECTION_DRIFT")
                root.remove(entry)
                permissions_removed+=1
    for provider in root.iter("provider"):
        auth=provider.attrib.get(ANDROID+"authorities","")
        if not auth: continue
        # This provider's authority is a resource reference, not an independent
        # literal. Keep the reference; the own-outer clone string is updated
        # separately and must equal the Android SyncAdapter authority.
        name=provider.attrib.get(ANDROID+"name","")
        if name.endswith(".core.sync.SyncProvider"):
            if not auth.startswith("@"):
                stop("PASSPORT_SYNC_PROVIDER_RESOURCE_REFERENCE_REQUIRED")
            continue
        passport_own=_own_passport_provider_authority(name,auth)
        if passport_own is not None:
            if name in passport_providers_seen:
                stop("PASSPORT_OWN_PROVIDER_DUPLICATE_COMPONENT")
            passport_providers_seen.add(name)
            if passport_own != auth:
                providers_rewritten+=1
                provider.set(ANDROID+"authorities",passport_own)
            continue
        values=auth.split(";")
        # ALL provider authorities must be globally unique for Android
        # PackageManager to install the CELIKOM clone next to publisher Yandex.
        # Original Yandex retained every authority; never mutate it.
        updated=[value if value.startswith(DEST+".") else
                 DEST+".provider."+hashlib.sha256(value.encode("utf-8")).hexdigest()[:16]
                 for value in values]
        if updated!=values:
            providers_rewritten+=sum(a!=b for a,b in zip(values,updated))
            provider.set(ANDROID+"authorities",";".join(updated))
    return ET.tostring(root,encoding="utf-8",xml_declaration=True),{
        "source_scoped_provider_rewrites":stats["provider_authorities"],
        "global_appmetrica_provider_rewrites":providers_rewritten,
        "passport_sdk_own_provider_components_seen":len(passport_providers_seen),
        "duplicate_publisher_permission_declarations_removed":permissions_removed,
        "optional_metrica_components_excluded":0,
    }


def resign_own(apk, keystore):
    done=cmd([lab_sdk_tool("apksigner"),"sign",
              "--ks",str(keystore),"--ks-pass","pass:ephemeral-lab-only",
              "--ks-key-alias","own-key","--key-pass","pass:ephemeral-lab-only",
              "--min-sdk-version","24","--v4-signing-enabled","false",
              str(apk)],timeout=130)
    if done.returncode:
        stop("NAMESPACED_OWN_SIGNATURE_FAILED")
    checked=cmd([lab_sdk_tool("apksigner"),"verify","--verbose",
                 "--min-sdk-version","24",str(apk)],timeout=100)
    if checked.returncode:
        stop("NAMESPACED_OWN_APK_VERIFY_FAILED")


def name_one(apk,editor,root,index,keystore):
    decoded=root/("clone-manifest-"+str(index))
    out=cmd(["java","-Xmx3g","-jar",str(editor),"d","-t","xml","-dex",
             "-i",str(apk),"-o",str(decoded)],timeout=330)
    if out.returncode:
        stop("NAMESPACED_APKEDITOR_DECODE_FAILED")
    manifest=decoded/"AndroidManifest.xml"
    if not manifest.is_file():
        stop("NAMESPACED_DECODED_MANIFEST_ABSENT")
    payload=manifest.read_bytes()
    if not payload.lstrip().startswith(b"<"):
        stop("NAMESPACED_DECODED_MANIFEST_NOT_XML")
    changed,stats=patch_manifest(payload)
    # The publisher-signed original and the LSPatch embedded origin stay
    # untouched. Bump ONLY the outer cloned manifest versionCode, and require
    # the exact pinned source version on every one of the 16 input splits.
    original_meta=apk_name(apk)
    if original_meta.get("versionCode")!=CODE:
        stop("NAMESPACED_CLONE_SOURCE_VERSION_DRIFT")
    try:
        changed=bump_owned_clone_manifest_version(changed,CODE,VERSION,DEST)
    except CloneVersionMismatch:
        stop("NAMESPACED_CLONE_VERSION_UPDATE_REJECTED")
    # Publisher base has exactly three named Passport content providers. They
    # MUST be present under the unique CELIKOM package authority, otherwise
    # getToken's ContentResolver lookup returns null after successful Passport.
    is_base=apk_name(apk).get("split","")==""
    if RESTART_TRIAL and is_base:
        try:
            changed=append_restart_activity(changed,base_split=True)
        except UnsafeManifest:
            stop("A1_463_OWN_COMPONENT_MANIFEST_REJECTED")
    if UPDATE_CENTER and is_base:
        if not (RESTART_TRIAL and os.getenv("GITHUB_REF_NAME") in (A1_496_BRANCH,A1_502_MAIN_BRANCH) and int(VERSION) in (24025621, 24025622, 24025623, 24025624, 24025625, 24025626, 24025629, 24025630, 24025631, 24025632, 24025633, 24025634, 24025635, 24025636, 24025637, 24025638, 24025639, 24025640, 24025641, 24025642, 24025643, 24025644, 24025645, 24025646, 24025647, 24025648, 24025649, 24025650, 24025651, 24025652, 24025653, 24025655, 24025656, 24025657, 24025658, 24025659, 24025660, 24025661, 24025662, 24025663, 24025664, 24025665, 24025666, 24025667, 24025668, 24025669, 24025670, 24025671, 24025672, 24025673, 24025674, 24025675, 24025676, 24025677, 24025678, 24025679, 24025680, 24025681, 24025682, 24025683, 24025684, 24025685, 24025686, 24025687, 24025688, 24025689, 24025690, 24025691, 24025692, 24025693, 24025694, 24025695, 24025696, 24025697, 24025698, 24025699, 24025700, 24025701, 24025702, 24025703)):
            stop("A1_496_PERMISSION_BRANCH_VERSION_GUARD")
        try:
            changed=add_update_install_permission(changed,base_split=True)
        except UnsafeUpdateManifest:
            stop("A1_496_REQUEST_INSTALL_PACKAGES_REJECTED")
    if stats["passport_sdk_own_provider_components_seen"]!=(3 if is_base else 0):
        stop("PASSPORT_OWN_PROVIDER_COMPONENT_SET_MISMATCH")
    manifest.write_bytes(changed)
    output=root/("clone-rebuilt-"+str(index)+".apk")
    built=cmd(["java","-Xmx3g","-jar",str(editor),"b","-t","xml",
               "-i",str(decoded),"-o",str(output)],timeout=340)
    if built.returncode or not output.is_file():
        stop("NAMESPACED_APKEDITOR_REBUILD_FAILED")
    aligned=root/("clone-aligned-"+str(index)+".apk")
    a=cmd([lab_sdk_tool("zipalign"),"-f","-p","4",str(output),str(aligned)],timeout=120)
    if a.returncode:
        stop("NAMESPACED_APK_ALIGNMENT_FAILED")
    resign_own(aligned,keystore)
    meta=apk_name(aligned)
    original=apk_name(apk)
    if meta.get("name")!=DEST or meta.get("versionCode")!=VERSION or \
       meta.get("split","")!=original.get("split",""):
        stop("NAMESPACED_SIGNED_CLONE_PACKAGE_OR_SPLIT_DRIFT")
    with zipfile.ZipFile(apk) as old,zipfile.ZipFile(aligned) as new:
        if new.testzip() is not None:
            stop("NAMESPACED_REBUILT_ZIP_CRC_INVALID")
        protected=[e for e in old.namelist() if
                   e.startswith("assets/lspatch/") and
                   (e=="assets/lspatch/origin.apk" or
                    e.endswith(".dex") or e.endswith("liblspatch.so"))]
        for name in protected:
            if name not in new.namelist() or digest_bytes(old.read(name))!=digest_bytes(new.read(name)):
                stop("NAMESPACED_LSPATCH_NESTED_ORIGIN_OR_LOADER_CHANGED")
        if source.native_payload_hashes(apk)!=source.native_payload_hashes(aligned):
            stop("NAMESPACED_DEX_OR_NATIVE_LIB_CHANGED")
    return aligned,stats


def merge_publisher_input_lspatch_clone_splits(renamed, editor, work, key):
    """One APK: genuine signed publisher BASE -> LSPatch2 -> clone name -> merge.

    The inner signed issuer-derived origin is preserved byte-for-byte as a
    LSPatch asset. Never modify the genuine publisher original or its signer.
    """
    if len(renamed)!=16 or len({name for name,_ in renamed})!=16:
        stop("SINGLEAPK_2025_EXACT_16_CLONED_SPLITS_REQUIRED")
    merge_dir=work/"single-verified-2025-split-input"
    merge_dir.mkdir()
    base=None
    source_files=[]
    for name,part in renamed:
        if not re.fullmatch(r"[A-Za-z0-9_.-]+",name):
            stop("SINGLEAPK_2025_UNSAFE_SPLIT_NAME")
        meta=apk_name(part)
        split="" if name=="base" else name
        if (meta.get("name")!=DEST or meta.get("versionCode")!=VERSION or
                meta.get("split","")!=split):
            stop("SINGLEAPK_2025_INPUT_METADATA_DRIFT")
        if name=="base":
            base=part
        shutil.copyfile(part,merge_dir/("base.apk" if name=="base" else "split_"+name+".apk"))
        source_files.append(part)
    if base is None:
        stop("SINGLEAPK_2025_CLONE_BASE_ABSENT")
    unsigned=work/"lspatch-2025-single-unsigned.apk"
    built=cmd(["java","-Xmx3g","-jar",str(editor),"m",
               "-i",str(merge_dir),"-o",str(unsigned)],timeout=600)
    if built.returncode or not unsigned.is_file():
        stop("SINGLEAPK_2025_MERGE_FAILED")
    aligned=work/"lspatch-2025-single-owned.apk"
    done=cmd([lab_sdk_tool("zipalign"),"-f","-p","4",
              str(unsigned),str(aligned)],timeout=120)
    if done.returncode:
        stop("SINGLEAPK_2025_ZIPALIGN_FAILED")
    resign_own(aligned,key)
    meta=apk_name(aligned)
    if (meta.get("name")!=DEST or meta.get("versionCode")!=VERSION
            or meta.get("split","")):
        stop("SINGLEAPK_2025_SIGNED_METADATA_DRIFT")
    try:
        parity=verify_merged_payloads(source_files,aligned)
        with zipfile.ZipFile(base) as src,zipfile.ZipFile(aligned) as dst:
            protected=("assets/lspatch/config.json","assets/lspatch/origin.apk",
                       "assets/lspatch/loader.dex")
            if any(member not in dst.namelist() for member in protected):
                stop("SINGLEAPK_2025_LSPATCH_BOOTSTRAP_LOST")
            if any(digest_bytes(src.read(member))!=digest_bytes(dst.read(member))
                   for member in protected):
                stop("SINGLEAPK_2025_NESTED_PUBLISHER_INPUT_DRIFT")
            if dst.testzip() is not None:
                stop("SINGLEAPK_2025_OUTPUT_CRC_INVALID")
        elf=verify_native_loader_elf_offsets(aligned)
        if not all(x["page_aligned_4096"] for x in elf.values()):
            stop("SINGLEAPK_2025_SIGNED_LOADER_ALIGNMENT_INVALID")
    except (ValueError,KeyError,zipfile.BadZipFile,OSError):
        stop("SINGLEAPK_2025_VERIFIED_ASSET_OR_PAYLOAD_DRIFT")
    if not parity["payload_byte_hashes_match"]:
        stop("SINGLEAPK_2025_DEX_NATIVE_PAYLOAD_MISMATCH")
    print(json.dumps({"single_apk_structural":True,
                      "publisher_input_nested_origin_preserved":True,
                      "source_split_count":16,"output_count":1,
                      "dex_count":parity["single_apk_payload_dex_count"],
                      "native_lib_count":parity["single_apk_payload_native_library_count"],
                      "all_signed_loader_abis_page_aligned":True,
                      "consumer_release":False},sort_keys=True))
    return aligned




def a1_463_append_signed_own_host_dex(single,work,key):
    """Opt-in only: additional OWN host DEX, original code/assets byte-identical.

    This is exclusively the final combined CLONE after all original Yandex
    split merge parity checks. Never applies to publisher or embedded origin.
    """
    if not RESTART_TRIAL:
        stop("A1_463_NOT_OPTED_IN")
    owned_dex=Path(os.getenv("CELIKOM_A1_RESTART_OWN_HOST_DEX_PATH","")).resolve()
    runner=Path(os.getenv("RUNNER_TEMP","/nonexistent")).resolve()
    expected=os.getenv("CELIKOM_A1_RESTART_OWN_HOST_DEX_SHA256","").strip().lower()
    if (not owned_dex.is_file() or owned_dex.is_symlink() or
            runner not in owned_dex.parents or not re.fullmatch(r"[a-f0-9]{64}",expected)):
        stop("A1_463_OWN_DEX_EPHEMERAL_HASH_REQUIRED")
    unsigned=work/"a1-463-own-dex-unresigned.apk"
    try:
        dex_slot=append_owned_dex(single,owned_dex.read_bytes(),unsigned,
                                   expected_sha256=expected)
    except (UnsafeOwnedDex,OSError,zipfile.BadZipFile,ValueError):
        stop("A1_463_OWN_DEX_ADDITIVE_REJECTED")
    aligned=work/"a1-463-own-dex-aligned.apk"
    if cmd([lab_sdk_tool("zipalign"),"-f","-p","4",str(unsigned),str(aligned)],
           timeout=120).returncode:
        stop("A1_463_OWN_DEX_ZIPALIGN_FAILED")
    resign_own(aligned,key)
    with zipfile.ZipFile(single) as before,zipfile.ZipFile(aligned) as after:
        if (after.testzip() is not None or dex_slot not in after.namelist() or
                digest_bytes(after.read(dex_slot))!=expected):
            stop("A1_463_ADDED_OWN_DEX_MISMATCH")
        # Only known signer metadata is allowed to be re-generated. Original
        # vendor origin/module resources/native/shared libs stay byte-identical.
        for name in before.namelist():
            if name.startswith("META-INF/"):
                continue
            if name not in after.namelist() or before.read(name)!=after.read(name):
                stop("A1_463_SIGNED_OUTER_OR_VENDOR_MEMBER_DRIFT")
    meta=apk_name(aligned)
    if (meta.get("name")!=DEST or meta.get("versionCode")!=VERSION or
            meta.get("split","")):
        stop("A1_463_SIGNED_CLONE_IDENTITY_DRIFT")
    manifest=cmd(["aapt","dump","xmltree",str(aligned),"AndroidManifest.xml"],
                 timeout=100)
    if manifest.returncode:
        stop("A1_463_SIGNED_MANIFEST_DUMP_UNAVAILABLE")
    component="android.app.Activity"
    # aapt xmltree prints both a typed string AND "(Raw: \"...\")"
    # on ONE attribute line. Counting substring occurrences would reject a
    # correctly registered single Activity (observed in Android aapt format).
    rows=manifest.stdout.splitlines()
    name_attributes=[line for line in rows
                     if "A: android:name(" in line and component in line]
    process_attributes=[line for line in rows
                        if "A: android:process(" in line
                        and ":celikom_restart" in line]
    print("A1_463_SIGNED_HELPER_XMLTREE_ATTRIBUTE_COUNTS "+json.dumps({
        "name_attribute_rows":len(name_attributes),
        "process_attribute_rows":len(process_attributes),
        "name_substring_occurrences":manifest.stdout.count(component),
        "process_substring_occurrences":manifest.stdout.count(":celikom_restart"),
        "raw_manifest_logged":False},sort_keys=True),flush=True)
    if len(name_attributes)!=1 or len(process_attributes)!=1:
        stop("A1_463_OWN_HELPER_NOT_REGISTERED_IN_SIGNED_HOST")
    print("A1_463_SIGNED_OUTER_HELPER_COMPONENT_AND_DEX_VERIFIED",flush=True)
    return aligned,dex_slot

# Exact original vendor master-key initialization gate on a clean Android13.
# Parse only the one finite CELIKOM enum, never expose raw logcat/token data.
def _fresh_master_key_init_status(raw_logcat: str) -> str:
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    statuses = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}event=MASTER_KEY_PREINIT;origin=MAIN;error=([A-Z0-9_]{3,55})(?:;|\s)',
        raw_logcat)
    if "ORIGINAL_KEY_PERSISTED" in statuses:
        return "ORIGINAL_KEY_PERSISTED"
    if "EXISTING_UNCHANGED" in statuses:
        return "EXISTING_UNCHANGED"
    if statuses:
        return "NOT_PERSISTED_OR_NOT_FRESH"
    return "NOT_OBSERVED"


# Verify that all exact Android13 SharedPreferences hooks actually registered.
# This is an instrumentation admission check, not proof that onboarding is written.
def _onboarding_writer_hook_status(raw_logcat: str) -> str:
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    statuses = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\\n]{0,700}event=ONBOARDING_WRITER_HOOK;origin=ANDROID;error=(REGISTERED|NO_HOOK)(?:;|\\s)',
        raw_logcat)
    if "REGISTERED" in statuses:
        return "REGISTERED"
    if "NO_HOOK" in statuses:
        return "NO_HOOK"
    return "NOT_OBSERVED"

# Confirm Android's receiver-side Activity result hook really registers in
# the clone MAIN process. Registration is not evidence that a login result ran.
def _activity_result_delivery_hook_status(raw_logcat: str) -> str:
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    statuses = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}event=ACTIVITY_RESULT_DELIVERY_HOOK;origin=ANDROID;error=(REGISTERED|NO_HOOK)(?:;|\s)',
        raw_logcat)
    if "REGISTERED" in statuses:
        return "REGISTERED"
    if "NO_HOOK" in statuses:
        return "NO_HOOK"
    return "NOT_OBSERVED"


# Registration-only checks for the exact token receipt observers.
# These do not imply that a token read/decrypt happened.
def _master_token_read_hook_status(raw_logcat: str) -> str:
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    statuses = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}event=MASTER_TOKEN_HOOK;origin=ANDROID;error=(REGISTERED|NO_HOOK)(?:;|\s)',
        raw_logcat)
    if "REGISTERED" in statuses:
        return "REGISTERED"
    if "NO_HOOK" in statuses:
        return "NO_HOOK"
    return "NOT_OBSERVED"


def _master_token_decrypt_hook_status(raw_logcat: str) -> str:
    if not isinstance(raw_logcat, str):
        return "UNAVAILABLE"
    statuses = re.findall(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}event=MASTER_TOKEN_DECRYPT_HOOK;origin=VENDOR;error=(REGISTERED|NO_HOOK)(?:;|\s)',
        raw_logcat)
    if "REGISTERED" in statuses:
        return "REGISTERED"
    if "NO_HOOK" in statuses:
        return "NO_HOOK"
    return "NOT_OBSERVED"


# Exact original LoginFragment hook-registration admission (not real login).
def _postlogin_hook_status(raw_logcat: str, kind: str) -> str:
    if not isinstance(raw_logcat, str) or kind not in ("FLOW", "PIPELINE"):
        return "UNAVAILABLE"
    statuses = re.findall(
        rf'CELIKOM_A1_EXIT_WITNESS[^\n]{{0,700}}event=POSTLOGIN_HOOK;origin={kind};error=(REGISTERED|NO_HOOK)(?:;|\s)',
        raw_logcat)
    if "REGISTERED" in statuses:
        return "REGISTERED"
    if "NO_HOOK" in statuses:
        return "NO_HOOK"
    return "NOT_OBSERVED"


# Entry-scoped observers cannot register in an idle MAIN-only 25/25 test.
# Require registration when actual Entry activity was created. A no-Entry
# idle run can legitimately report NOT_OBSERVED, but never NO_HOOK.
def _postlogin_entry_seen(raw_logcat: str) -> bool:
    return isinstance(raw_logcat, str) and bool(re.search(
        r'CELIKOM_A1_EXIT_WITNESS[^\n]{0,700}event=ACTIVITY_PHASE;origin=ENTRY_ACTIVITY;error=CREATED(?:;|\s)',
        raw_logcat))


def _postlogin_registration_accepted(
        raw_logcat: str, flow_status: str, pipeline_status: str) -> bool:
    if not isinstance(raw_logcat, str):
        return False
    states=(flow_status,pipeline_status)
    if any(s in ("NO_HOOK", "UNAVAILABLE") for s in states):
        return False
    if _postlogin_entry_seen(raw_logcat):
        return all(s == "REGISTERED" for s in states)
    return all(s in ("REGISTERED", "NOT_OBSERVED") for s in states)


def observe_entry_hook_registration():
    # No extras: the exact 2025 EntryScreenActivity has a verified vendor
    # fallback-to-login path when entry_type is absent. No taps, text input,
    # Passport approval or OTP are performed by this smoke.
    component=DEST+"/ru.yandex.music.entry.EntryScreenActivity"
    launched=guest("am","start","--user","0","-n",component,timeout=45)
    accepted=(launched.returncode==0 and
              ("Starting:" in launched.stdout or
               "Warning: Activity not started" in launched.stdout))
    time.sleep(5)
    activities=guest("dumpsys","activity","activities",timeout=35)
    raw_logcat=guest("logcat","-v","threadtime","-d",timeout=45).stdout
    entry_created=_postlogin_entry_seen(raw_logcat)
    flow_status=_postlogin_hook_status(raw_logcat,"FLOW")
    pipeline_status=_postlogin_hook_status(raw_logcat,"PIPELINE")
    return {
        "launch_accepted":accepted,
        "entry_activity_visible":component in activities.stdout,
        "entry_created":entry_created,
        "flow_hook_status":flow_status,
        "pipeline_hook_status":pipeline_status,
        "registration_pass":bool(accepted and entry_created and
            flow_status=="REGISTERED" and pipeline_status=="REGISTERED"),
        "no_login_interaction":True,
    }


def observe_clone(seconds=75):
    component=DEST+"/ru.yandex.music.main.MainScreenActivity"
    launched=guest("am","start","--user","0","-n",component,timeout=65)
    accepted=launched.returncode==0 and ("Starting:" in launched.stdout or
                     "Warning: Activity not started" in launched.stdout)
    pids=[]
    resumed=0
    for _ in range(seconds//3):
        time.sleep(3)
        ps=guest("pidof",DEST)
        pid=ps.stdout.strip()
        pids.append(pid if re.fullmatch(r"\d+",pid) else None)
        activities=guest("dumpsys","activity","activities")
        resumed+=int(any(DEST+"/" in line and
            ("mResumedActivity" in line or "topResumedActivity" in line)
            for line in activities.stdout.splitlines()))
    stable=bool(accepted and all(pids) and len(set(pids))==1 and resumed==len(pids))
    summary={"stable":stable,"resumed_observations":resumed,
             "observed_samples":len(pids)}
    if not stable:
        exit_info=guest("dumpsys","activity","exit-info",DEST,timeout=45)
        if exit_info.returncode==0:
            summary["exit"]=classify_main_exit_status(exit_info.stdout,target_package=DEST)
            crash=guest("logcat","-d","-b","crash",timeout=50)
            if crash.returncode==0:
                raw=classify_main_crash_buffer(exit_info.stdout,crash.stdout,
                                                target_package=DEST)
                summary["crash"]={
                    "fatal_category":raw["fatal_category"],
                    "java_top_exception_enum":raw["java_top_exception_enum"],
                    "java_exception_security_markers":raw["java_exception_security_markers"],
                    "java_top_stack_family":raw["java_top_stack_family"],
                    "application_component_factory_failure":raw["application_component_factory_failure"],
                    "java_fatal_background_role":raw["java_fatal_background_role"],
                    "java_top_frame_subsystem":raw["java_top_frame_subsystem"],
                    "java_startup_message_shape":raw["java_startup_message_shape"],
                    "java_startup_message_finite_hint":raw["java_startup_message_finite_hint"],
                    "java_exception_message_hint_enum":raw["java_exception_message_hint_enum"],
                }
    return summary


def _finite_service_snapshot(package):
    ps=guest("ps","-A",timeout=35)
    services=guest("dumpsys","activity","services",package,timeout=45)
    return classify_metrica_service_snapshot(
        ps.stdout,services.stdout,package,
        ps_ok=ps.returncode==0,services_ok=services.returncode==0)


def run(xapk):
    build_only=os.getenv("CELIKOM_A1_BUILD_ONLY")=="1"
    fresh_install_requested=os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL","0")=="1"
    if os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL","0") not in ("0","1"):
        stop("FRESH_INSTALL_FLAG_INVALID")
    if fresh_install_requested and (
            not build_only
            or os.getenv("CELIKOM_A1_FIRST_INSTALL_PRIVATE")!="1"
            or os.getenv("GITHUB_REF_NAME")!="main"
            or VERSION!="24025641"
            or os.getenv("CELIKOM_A1_INSTALLED_CERT_SHA256","").strip()):
        stop("FRESH_INSTALL_PRIVATE_SCOPE_INVALID")
    if RESTART_TRIAL and (not build_only or
            (os.getenv("GITHUB_REF_NAME"),int(VERSION)) not in (
                (RESTART_BRANCH, 24025596),
                (A1_472_RESTART_BRANCH, 24025598),
                (A1_474_RESTART_BRANCH, 24025600),
                (A1_476_RESTART_BRANCH, 24025602),
                (A1_477_RESTART_BRANCH, 24025603),
                (A1_478_RESTART_BRANCH, 24025603),
                (A1_479_RESTART_BRANCH, 24025604),
                (A1_480_RESTART_BRANCH, 24025606),
                (A1_481_BRANCH, 24025607),
                (A1_482_BRANCH, 24025608),
                (A1_483_BRANCH, 24025609),
                (A1_484_BRANCH, 24025610),
                (A1_485_BRANCH, 24025611),
                (A1_486_BRANCH, 24025612),
                (A1_487_BRANCH, 24025613),
                (A1_488_BRANCH, 24025614),
                (A1_489_BRANCH, 24025615),
                (A1_491_BRANCH, 24025616),
                (A1_492_BRANCH, 24025617),
                (A1_493_BRANCH, 24025618),
                (A1_494_BRANCH, 24025619),
                (A1_495_BRANCH, 24025620),
                (A1_496_BRANCH, 24025621),
                (A1_496_BRANCH, 24025622),
                (A1_496_BRANCH, 24025623),
                (A1_496_BRANCH, 24025624),
                (A1_496_BRANCH, 24025625),
                (A1_496_BRANCH, 24025626),
                (A1_496_BRANCH, 24025629),
                (A1_496_BRANCH, 24025630),
                (A1_496_BRANCH, 24025631),
                (A1_496_BRANCH, 24025632),
                (A1_496_BRANCH, 24025633),
                (A1_502_MAIN_BRANCH, 24025636),
                (A1_502_MAIN_BRANCH, 24025637),
                (A1_502_MAIN_BRANCH, 24025638),
                (A1_502_MAIN_BRANCH, 24025639),
                (A1_502_MAIN_BRANCH, 24025640),
                (A1_502_MAIN_BRANCH, 24025641),
                (A1_502_MAIN_BRANCH, 24025642),
                (A1_502_MAIN_BRANCH, 24025643),
                (A1_502_MAIN_BRANCH, 24025644),
                (A1_502_MAIN_BRANCH, 24025645),
                (A1_502_MAIN_BRANCH, 24025646),
                (A1_502_MAIN_BRANCH, 24025647),
                (A1_502_MAIN_BRANCH, 24025648),
                (A1_502_MAIN_BRANCH, 24025649),
                (A1_502_MAIN_BRANCH, 24025650),
                (A1_502_MAIN_BRANCH, 24025651),
                (A1_502_MAIN_BRANCH, 24025652),
                (A1_502_MAIN_BRANCH, 24025653),
                (A1_502_MAIN_BRANCH, 24025655),
                (A1_502_MAIN_BRANCH, 24025656),
                (A1_502_MAIN_BRANCH, 24025657),
                (A1_502_MAIN_BRANCH, 24025658),
                (A1_502_MAIN_BRANCH, 24025659),
                (A1_502_MAIN_BRANCH, 24025660),
                (A1_502_MAIN_BRANCH, 24025661),
                (A1_502_MAIN_BRANCH, 24025662),
                (A1_502_MAIN_BRANCH, 24025663),
                (A1_502_MAIN_BRANCH, 24025664),
                (A1_502_MAIN_BRANCH, 24025665),
                (A1_502_MAIN_BRANCH, 24025666),
                (A1_502_MAIN_BRANCH, 24025667),
                (A1_502_MAIN_BRANCH, 24025668),
                (A1_502_MAIN_BRANCH, 24025669),
                (A1_502_MAIN_BRANCH, 24025670),
                (A1_502_MAIN_BRANCH, 24025671),
                (A1_502_MAIN_BRANCH, 24025672),
                (A1_502_MAIN_BRANCH, 24025673),
                (A1_502_MAIN_BRANCH, 24025674),
                (A1_502_MAIN_BRANCH, 24025675),
                (A1_502_MAIN_BRANCH, 24025676),
                (A1_502_MAIN_BRANCH, 24025677),
                (A1_502_MAIN_BRANCH, 24025678),
                (A1_502_MAIN_BRANCH, 24025679),
                (A1_502_MAIN_BRANCH, 24025680),
                (A1_502_MAIN_BRANCH, 24025681),
                (A1_502_MAIN_BRANCH, 24025682),
    (A1_502_MAIN_BRANCH, 24025683),
                (A1_502_MAIN_BRANCH, 24025684),
                (A1_502_MAIN_BRANCH, 24025685),
                (A1_502_MAIN_BRANCH, 24025686),
    (A1_502_MAIN_BRANCH, 24025687),
    (A1_502_MAIN_BRANCH, 24025688),
    (A1_502_MAIN_BRANCH, 24025689),
    (A1_502_MAIN_BRANCH, 24025690),
    (A1_502_MAIN_BRANCH, 24025691),
    (A1_502_MAIN_BRANCH, 24025692),
    (A1_502_MAIN_BRANCH, 24025693),
    (A1_502_MAIN_BRANCH, 24025694),
    (A1_502_MAIN_BRANCH, 24025695),
    (A1_502_MAIN_BRANCH, 24025696),
    (A1_502_MAIN_BRANCH, 24025697),
    (A1_502_MAIN_BRANCH, 24025698),
    (A1_502_MAIN_BRANCH, 24025699),
    (A1_502_MAIN_BRANCH, 24025700),
    (A1_502_MAIN_BRANCH, 24025701),
    (A1_502_MAIN_BRANCH, 24025702),
    (A1_502_MAIN_BRANCH, 24025703),
                (A1_502_MAIN_BRANCH, 24025635),
                (A1_502_MAIN_BRANCH, 24025634),
            ) or
            os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic" or
            int(VERSION)<=24025634):
        stop("A1_463_EXPERIMENT_BRANCH_BUILD_ONLY_VERSION_AND_UPDATE_REQUIRED")
    if not build_only:
        require_guest()
    with tempfile.TemporaryDirectory(prefix="celikom-2025-namespaced-lspatch2-") as tmp:
        work=Path(tmp)
        originals=verified_orig_paths(xapk,work)
        export_requested=os.getenv("CELIKOM_A1_EXPORT_DIAGNOSTIC_APK")=="1"
        signer_secret_names=(
            "CELIKOM_A1_OWNER_KEYSTORE_BASE64",
            "CELIKOM_A1_OWNER_KEYSTORE_PASSWORD",
            "CELIKOM_A1_OWNER_KEY_ALIAS",
            "CELIKOM_A1_OWNER_KEY_PASSWORD",
            "CELIKOM_A1_OWNER_CERT_SHA256",
        )
        signer_secrets_present=any(os.getenv(name) for name in signer_secret_names)
        if export_requested and not signer_secrets_present:
            stop("OWNER_SIGNER_SECRETS_REQUIRED")
        owner_signer=(prepare_persistent_owner_keystore(work)
                      if signer_secrets_present else None)
        supplied_keystore=(Path(owner_signer["keystore_path"])
                           if owner_signer is not None else None)
        independent,signer=sign_same_name(originals,work,supplied_keystore)
        publisher_base=[p for p in originals if not apk_name(p).get("split","")]
        own_base=[p for name,p in independent if name=="base"]
        if len(publisher_base)!=1 or len(own_base)!=1:
            stop("NAMESPACED_2025_BASE_SPLIT_SET_INCOMPLETE")
        # The key causal result: keep actual publisher-signed source as input,
        # never feed already own-signed original to the LSPatch compatibility loader.
        own_witness=Path(os.getenv("CELIKOM_A1_METRICA_OWN_MODULE_PATH","")).resolve()
        runner=Path(os.getenv("RUNNER_TEMP","/nonexistent")).resolve()
        if (not own_witness.is_file() or own_witness.is_symlink() or
                runner not in own_witness.parents):
            stop("METRICA_WITNESS_EPHEMERAL_OWN_MODULE_REQUIRED")
        loader=wrap_lab_base(publisher_base[0],work,own_base[0],
                             witness_module=own_witness)
        editor=work/"pinned-owned-manifest-editor.jar"
        download_editor(editor)
        renamed=[]
        rewrite_summary={"total_source_scoped_providers":0,
                         "total_global_provider_rewrites":0,
                         "total_duplicate_permissions_removed":0,
                         "total_optional_metrica_components_excluded":0}
        source_splits={name for name,_ in independent}
        if len(source_splits)!=16:
            stop("NAMESPACED_EXPECTED_SIXTEEN_SIGNED_SPLITS")
        for index,(name,part) in enumerate(independent):
            input_apk=loader if name=="base" else part
            signed,stats=name_one(input_apk,editor,work,index,
                                   work/"unique-own-key.jks")
            renamed.append((name,signed))
            rewrite_summary["total_source_scoped_providers"]+=stats["source_scoped_provider_rewrites"]
            rewrite_summary["total_global_provider_rewrites"]+=stats["global_appmetrica_provider_rewrites"]
            rewrite_summary["total_duplicate_permissions_removed"]+=stats["duplicate_publisher_permission_declarations_removed"]
            rewrite_summary["total_optional_metrica_components_excluded"]+=stats["optional_metrica_components_excluded"]
        if rewrite_summary["total_optional_metrica_components_excluded"] != 0:
            stop("METRICA_DETAIL_ORIGINAL_COMPONENTS_NOT_PRESERVED")
        single=merge_publisher_input_lspatch_clone_splits(
            renamed,editor,work,work/"unique-own-key.jks")
        own_restart_dex_slot=None
        firebase_resource_parity=_firebase_resource_table_parity(publisher_base[0],single)
        namespace_trial=os.getenv("CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL")=="1"
        own_signing_entries_updated=0
        if namespace_trial:
            single,own_signing_entries_updated=_rename_only_owned_outer_resource_package(
                single,work,work/"unique-own-key.jks")
        passport_trial=os.getenv("CELIKOM_A1_PASSPORT_SYNC_TRIAL")=="1"
        if passport_trial:
            single=_repair_only_owned_passport_sync(single,work,work/"unique-own-key.jks")
        # Host DEX must be the LAST mutation after namespace and Passport
        # resource passes; those passes may rebuild the outer archive.
        if RESTART_TRIAL:
            single,own_restart_dex_slot=a1_463_append_signed_own_host_dex(
                single,work,work/"unique-own-key.jks")
        firebase_resource_after=_firebase_resource_table_parity(publisher_base[0],single)
        with zipfile.ZipFile(single) as packaged:
            own_modules=[name for name in packaged.namelist()
                         if name.startswith("assets/lspatch/modules/") and name.endswith(".apk")]
            if len(own_modules)!=1 or packaged.read(own_modules[0])!=own_witness.read_bytes():
                stop("METRICA_WITNESS_SINGLE_APK_MODULE_LOST")
        owner_apk_signer_sha256=_outer_signer_cert_sha256(single)
        owner_apk_signer_verified=bool(
            owner_signer is not None
            and owner_apk_signer_sha256==owner_signer["certificate_sha256"]
            and signer.get("own_signer_sha256")==owner_signer["certificate_sha256"]
        )
        if owner_signer is not None and not owner_apk_signer_verified:
            stop("OWNER_SIGNER_FINAL_APK_CERTIFICATE_MISMATCH")
        installed_signer_sha256=normalize_sha256(
            os.getenv("CELIKOM_A1_INSTALLED_CERT_SHA256",""))
        if (os.getenv("CELIKOM_A1_INSTALLED_CERT_SHA256","").strip()
                and not installed_signer_sha256):
            stop("OWNER_INSTALLED_CERT_SHA256_INVALID")
        fresh_install_authorized=os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")=="1"
        if owner_apk_signer_verified:
            if installed_signer_sha256 and installed_signer_sha256==owner_apk_signer_sha256:
                owner_apk_install_mode="UPDATE_EXISTING"
            elif fresh_install_authorized:
                owner_apk_install_mode="FRESH_INSTALL_AUTHORIZED"
            else:
                owner_apk_install_mode="BLOCKED"
        else:
            owner_apk_install_mode="DISPOSABLE"
        if export_requested and owner_apk_install_mode not in (
                "UPDATE_EXISTING","FRESH_INSTALL_AUTHORIZED"):
            stop("OWNER_INSTALL_MODE_NOT_AUTHORIZED")
        report={
            "verified_publisher_source_splits":16,
            "a1_463_own_host_restart_trial":RESTART_TRIAL,
            "a1_463_own_host_restart_dex_slot":own_restart_dex_slot,
            "firebase_resource_table_parity":firebase_resource_parity,
            "firebase_resource_table_after":firebase_resource_after,
            "resource_namespace_trial_only":namespace_trial,
            "passport_sync_config_trial_only":passport_trial,
            "independent_clone_owned_account_type_trial_only":(
                os.getenv("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL")=="1"),
            "own_signature_metadata_entries_regenerated_bounded":own_signing_entries_updated,
            "clone_provider_namespace_rewrites":rewrite_summary,
            "own_signed_cloned_splits":len(renamed),
            "LSPatch_level":2,
            "LSPatch_direct_input_publisher_verified":True,
            "signed_clone_package":DEST,
            "single_apk_achieved":True,
            "preserves_publisher_metrica_manifest_components_in_clone":True,
            "readonly_no_metrica_fatal_suppression":True,
            "diagnostic_only_not_product_or_releasable":True,
            "owner_apk_signer_provenance":(
                "PERSISTENT_OWNER_SIGNER" if owner_apk_signer_verified
                else "DISPOSABLE_PER_CI_RUN"),
            "owner_apk_signer_verified":owner_apk_signer_verified,
            "owner_apk_signer_sha256":owner_apk_signer_sha256,
            "owner_apk_install_mode":owner_apk_install_mode,
            "owner_apk_installed_cert_sha256":installed_signer_sha256 or None,
            "owner_apk_fresh_install_authorized":fresh_install_authorized,
            "own_readonly_witness_module_embedded":True,
            "test_order":"PUBLISHER_FIRST_CLONE_SECOND",
            "publisher_app_and_clone_can_be_concurrently_installed":False,
            "native_clone_main_75s":False,
            "audio_or_account_tested":False,
            "owner_phone_touched":False,
            "binary_published":False,
            "stage_a":"NO_GO",
            "host0_priority":"ONLY_CURRENT_TASK",
        }
        if build_only:
            if not export_requested:
                stop("BUILD_ONLY_EXPORT_NOT_REQUESTED")
            report.update({
                "verdict":"OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED",
                "build_only":True,
                "native_runtime_tested":False,
                "stage_a":"NOT_RUN_BUILD_ONLY",
                "owner_phone_touched":False,
                "binary_published":False,
            })
            report["owner_build_only_artifact"]=export_after_build_only(
                single,report,os.environ["RUNNER_TEMP"])
            report["owner_build_only_export"]=True
            return report
        # ONE strictly isolated differential: without the publisher installed,
        # does the exact same independently signed clone still crash?
        # This is *not* a product acceptance path. Default remains untouched.
        if os.getenv("CELIKOM_A1_CLONE_ONLY_CONTROL")=="1":
            report["control"]="CLONE_ALONE_FRESH_ANDROID13"
            report["publisher_intentionally_absent"]=not bool(
                guest("pm","path",ORIGINAL).stdout.strip())
            if not report["publisher_intentionally_absent"]:
                stop("CLONE_ONLY_ORIGINAL_PRESENT")
            report["clone_install"]=install_clones([("base",single)])
            if report["clone_install"]!="INSTALLED":
                report["verdict"]="CLONE_ONLY_INSTALL_NO_GO"
                return report
            report["original_splits_installed_before_clone"]=0
            report["single_clone_installed_after_original"]=False
            guest("logcat","-c")
            observed=observe_clone()
            report["clone_lifecycle"]=observed
            report["native_clone_main_75s"]=observed["stable"]
            report["clone_metrica_service_snapshot"]=_finite_service_snapshot(DEST)
            stable_pid=None
            if observed["stable"]:
                live=guest("pidof",DEST,timeout=30).stdout.strip()
                if re.fullmatch(r"[1-9][0-9]{0,8}",live):
                    stable_pid=live
            report["postlogin_entry_hook_smoke"]=observe_entry_hook_registration()
            report["postlogin_entry_hook_smoke_pass"]=report[
                "postlogin_entry_hook_smoke"]["registration_pass"]
            raw_logcat=guest("logcat","-v","threadtime","-d",timeout=55).stdout
            report["mode0_packaged_source_startup"]=mode0_packaged_source_startup_status(raw_logcat)
            report["master_key_init_runtime_status"]=_fresh_master_key_init_status(raw_logcat)
            report["onboarding_writer_hook_status"]=_onboarding_writer_hook_status(raw_logcat)
            report["activity_result_delivery_hook_status"]=_activity_result_delivery_hook_status(raw_logcat)
            report["master_token_read_hook_status"]=_master_token_read_hook_status(raw_logcat)
            report["master_token_decrypt_hook_status"]=_master_token_decrypt_hook_status(raw_logcat)
            report["postlogin_flow_hook_status"]=_postlogin_hook_status(raw_logcat, "FLOW")
            report["postlogin_pipeline_hook_status"]=_postlogin_hook_status(raw_logcat, "PIPELINE")
            report["postlogin_entry_created_observed"]=_postlogin_entry_seen(raw_logcat)
            report["postlogin_registration_accepted"]=_postlogin_registration_accepted(
                raw_logcat, report["postlogin_flow_hook_status"],
                report["postlogin_pipeline_hook_status"])
            report["scoped_own_readonly_witness"]=scoped_metrica_witness(
                guest("dumpsys","activity","exit-info",DEST,timeout=45).stdout,
                raw_logcat,
                stable_live_main_pid=stable_pid)
            report["fck_response_hook_status"]=report["scoped_own_readonly_witness"].get(
                "fck_response_hook_status","NOT_SEEN")
            report["fck_response_hook_failure_reasons"]=report[
                "scoped_own_readonly_witness"].get("fck_response_hook_failure_reasons",[])
            report["fck_response_boundary_gate"]="PASS" if (
                report["fck_response_hook_status"]=="REGISTERED") else "NO_GO"
            report["verdict"]=(
                "CLONE_ONLY_STABLE_DIFFERENTIAL_NOT_PRODUCT_PASS"
                if observed["stable"] and report["fck_response_boundary_gate"]=="PASS" and
                report["master_key_init_runtime_status"] in (
                    "ORIGINAL_KEY_PERSISTED", "EXISTING_UNCHANGED") and report["onboarding_writer_hook_status"] == "REGISTERED" and
                    report["activity_result_delivery_hook_status"] == "REGISTERED" and
                    report["master_token_read_hook_status"] == "REGISTERED" and
                    report["master_token_decrypt_hook_status"] == "REGISTERED" and
                    report["postlogin_registration_accepted"] and
                    report["postlogin_entry_hook_smoke_pass"]
                else "CLONE_ONLY_MASTER_KEY_INIT_OR_MAIN_NO_GO")
            # No change to any original-first acceptance verdict.
            report["stage_a"]="NO_GO"
            return report
        # Actual owner condition: original publisher app already installed
        # BEFORE CELIKOM is installed. Earlier native test did the reverse.
        publisher_parts = [(apk_name(p).get("split","") or "base", p)
                           for p in originals]
        report["publisher_install"] = install_clones(publisher_parts)
        report["original_splits_installed_before_clone"] = sum(
            row.startswith("package:") for row in
            guest("pm","path",ORIGINAL).stdout.splitlines())
        if (report["publisher_install"] != "INSTALLED" or
                report["original_splits_installed_before_clone"] != 16):
            report["verdict"] = "ORIGINAL_FIRST_PUBLISHER_INSTALL_NO_GO"
            return report
        source_launch = publisher_control.launch_main()
        report["publisher_launch_status"] = source_launch["launch_status"]
        if report["publisher_launch_status"] != "NATIVE_MAIN_ACTIVITY_ACCEPTED":
            report["verdict"] = "ORIGINAL_FIRST_PUBLISHER_START_NO_GO"
            return report
        source_seen = publisher_control.observe()
        report["publisher_stable_75s_before_clone"] = bool(
            source_seen["same_exact_main_pid_all_samples"] and
            source_seen["resumed_activity_samples"] == 25 and
            source_seen["sample_count"] == 25)
        if not report["publisher_stable_75s_before_clone"]:
            report["verdict"] = "ORIGINAL_FIRST_PUBLISHER_NATIVE_GATE_NO_GO"
            return report
        report["publisher_metrica_service_snapshot"]=_finite_service_snapshot(ORIGINAL)
        # Never uninstall or change the real publisher package.
        report["clone_install"] = install_clones([("base", single)])
        report["single_clone_installed_after_original"] = sum(
            row.startswith("package:") for row in
            guest("pm","path",DEST).stdout.splitlines()) == 1
        report["publisher_app_and_clone_can_be_concurrently_installed"] = bool(
            report["clone_install"] == "INSTALLED" and
            report["single_clone_installed_after_original"] and
            sum(row.startswith("package:") for row in
                guest("pm","path",ORIGINAL).stdout.splitlines()) == 16)
        if not report["publisher_app_and_clone_can_be_concurrently_installed"]:
            report["verdict"] = "ORIGINAL_FIRST_SIDE_BY_SIDE_INSTALL_NO_GO"
            return report
        guest("logcat","-c")
        observed = observe_clone()
        report["native_clone_main_75s"] = observed["stable"]
        report["clone_lifecycle"] = observed
        report["clone_metrica_service_snapshot"]=_finite_service_snapshot(DEST)
        # A stable foreground MAIN has *no* exit-info record. Only admit its
        # current exact native pidof if the prior 25/25 lifecycle gate passed.
        stable_pid=None
        if observed["stable"] and report["single_clone_installed_after_original"]:
            live=guest("pidof",DEST,timeout=30).stdout.strip()
            if re.fullmatch(r"[1-9][0-9]{0,8}",live):
                stable_pid=live
        report["postlogin_entry_hook_smoke"]=observe_entry_hook_registration()
        report["postlogin_entry_hook_smoke_pass"]=report[
            "postlogin_entry_hook_smoke"]["registration_pass"]
        raw_logcat=guest("logcat","-v","threadtime","-d",timeout=55).stdout
        report["mode0_packaged_source_startup"]=mode0_packaged_source_startup_status(raw_logcat)
        report["master_key_init_runtime_status"]=_fresh_master_key_init_status(raw_logcat)
        report["onboarding_writer_hook_status"]=_onboarding_writer_hook_status(raw_logcat)
        report["activity_result_delivery_hook_status"]=_activity_result_delivery_hook_status(raw_logcat)
        report["master_token_read_hook_status"]=_master_token_read_hook_status(raw_logcat)
        report["master_token_decrypt_hook_status"]=_master_token_decrypt_hook_status(raw_logcat)
        report["postlogin_flow_hook_status"]=_postlogin_hook_status(raw_logcat, "FLOW")
        report["postlogin_pipeline_hook_status"]=_postlogin_hook_status(raw_logcat, "PIPELINE")
        report["postlogin_entry_created_observed"]=_postlogin_entry_seen(raw_logcat)
        report["postlogin_registration_accepted"]=_postlogin_registration_accepted(
            raw_logcat, report["postlogin_flow_hook_status"],
            report["postlogin_pipeline_hook_status"])
        report["scoped_own_readonly_witness"]=scoped_metrica_witness(
            guest("dumpsys","activity","exit-info",DEST,timeout=45).stdout,
            raw_logcat,
            stable_live_main_pid=stable_pid)
        # HOST-0 must be measured in the ACTUAL assembled and running APK.
        # Neither JVM tests nor merely bundling the module count as a hook.
        observed_host=report["scoped_own_readonly_witness"]
        report["fck_response_hook_status"]=observed_host.get(
            "fck_response_hook_status","NOT_SEEN")
        report["fck_response_hook_failure_reasons"]=observed_host.get(
            "fck_response_hook_failure_reasons",[])
        report["fck_response_boundary_gate"]="PASS" if (
            report["fck_response_hook_status"]=="REGISTERED") else "NO_GO"
        report["host0_native_mode0_hooks_registered"]=observed_host[
            "host0_current_apk_all_mode0_hooks_registered"]
        report["host0_native_mode0_hook_results"]=observed_host[
            "host0_current_apk_mode0_native_registration"]
        report["host0_original_yandex_and_celikom_same_main_registration"]=(
            host0_complete_original_harness_registration(observed_host))
        report["host0_registration_gate"]="PASS" if (
            report["native_clone_main_75s"]
            and report["host0_original_yandex_and_celikom_same_main_registration"]
            and report["single_clone_installed_after_original"]
            and report["fck_response_boundary_gate"]=="PASS"
        ) else "NO_GO"
        report["host0_task_1_completed"]=False # live integrated controls not proven
        report["publisher_still_installed_after_clone_start"] = sum(
            row.startswith("package:") for row in
            guest("pm","path",ORIGINAL).stdout.splitlines()) == 16
        report["verdict"] = (
            "METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO"
            if report["native_clone_main_75s"] and
               report["fck_response_boundary_gate"]=="PASS" and
               report["master_key_init_runtime_status"] in (
                   "ORIGINAL_KEY_PERSISTED", "EXISTING_UNCHANGED") and
               report["onboarding_writer_hook_status"] == "REGISTERED" and
               report["activity_result_delivery_hook_status"] == "REGISTERED" and
               report["master_token_read_hook_status"] == "REGISTERED" and
               report["master_token_decrypt_hook_status"] == "REGISTERED" and
               report["postlogin_registration_accepted"] and
               report["postlogin_entry_hook_smoke_pass"] and
               report["host0_registration_gate"]=="PASS" and
               report["publisher_still_installed_after_clone_start"] and
               report["scoped_own_readonly_witness"]["read_only_witness_arm_marker_seen"] and
               not report["scoped_own_readonly_witness"]["lab_only_metrica_fatal_suppression_observed"]
            else "METRICA_READONLY_NATIVE_MAIN_NO_GO")
        if os.getenv("CELIKOM_A1_EXPORT_DIAGNOSTIC_APK") == "1":
            if (report.get("verdict") == "METRICA_READONLY_NATIVE_MAIN_NO_GO"
                    and os.getenv("CELIKOM_A1_OWNER_APPROVED_MANUAL_TEST_EXPORT") == "1"):
                report["owner_phone_diagnostic_artifact"] = export_after_owner_approved_manual_test(
                    single, report, os.environ["RUNNER_TEMP"], owner_approved=True)
                report["owner_manual_test_export"] = True
                print("::warning::OWNER_APPROVED_A1_362_MANUAL_TEST_EXPORT_WITH_NATIVE_NO_GO")
            else:
                report["owner_phone_diagnostic_artifact"] = export_after_native_acceptance(
                    single, report, os.environ["RUNNER_TEMP"])
        return report


if __name__=="__main__":
    import argparse
    p=argparse.ArgumentParser()
    p.add_argument("--xapk",type=Path,required=True)
    args=p.parse_args()
    try:
        result=run(args.xapk)
        print(json.dumps(result,sort_keys=True))
        control=os.getenv("CELIKOM_A1_CLONE_ONLY_CONTROL")=="1"
        manual_owner_test_export = (
            result.get("owner_phone_diagnostic_artifact", {}).get("owner_manual_test_only") is True
        )
        build_only_owner_test_export = (
            result.get("owner_build_only_artifact", {}).get("owner_build_only_test_only") is True
        )
        allowed=(result["verdict"]=="METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO" or
                 manual_owner_test_export or build_only_owner_test_export or
                 (control and result["verdict"]==
                  "CLONE_ONLY_STABLE_DIFFERENTIAL_NOT_PRODUCT_PASS"))
        sys.exit(0 if allowed else 1)
    except Exception as e:
        code=str(e)
        if not re.fullmatch(r"[A-Z][A-Z0-9_]{4,92}",code):
            code="NAMESPACED_PRIVATE_DISPOSABLE_ERROR"
        print(json.dumps({"verdict":"NAMESPACED_LSPATCH2_EXPERIMENT_ABORTED",
            "reason":code,"owner_phone_touched":False,"stage_a":"NO_GO",
            "vendor_apk_published":False},sort_keys=True))
        sys.exit(2)
