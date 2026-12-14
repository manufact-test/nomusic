#!/usr/bin/env python3
"""A1-405 source-only audit of the embedded Passport SyncAdapter/Auth­enticator boundary.

Reads only the pinned public-source XAPK and Android manifest/resource metadata.
It never prints account names, phone/email values, tokens, cookies, passwords,
or vendor DEX/source code. This is static evidence, not HONOR 50 runtime proof.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import subprocess
import tempfile
import zipfile
from pathlib import Path
import xml.etree.ElementTree as ET

BRANCH = "experiment/android-a1-405-combined-owner-honor50-20261214"
EXPECTED_LEN = 45961661
EXPECTED_SHA = "8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053"
ORIGINAL_PACKAGE = "ru.yandex.music"
CLONE_PACKAGE = "pro.celikom.yandex.nativeclonelab"
STOCK_ACCOUNT_TYPE = "com.yandex.passport"
CLONE_ACCOUNT_TYPE = "com.yandex.passport." + CLONE_PACKAGE
STOCK_SYNC_AUTHORITY = "com.yandex.passport.sync." + ORIGINAL_PACKAGE
CLONE_SYNC_AUTHORITY = "com.yandex.passport.sync." + CLONE_PACKAGE
ANDROID = "{http://schemas.android.com/apk/res/android}"


class AuditError(RuntimeError):
    pass


def _local(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def classify_account_type(value: str | None) -> str:
    if value == STOCK_ACCOUNT_TYPE:
        return "STOCK_PUBLISHER"
    if value == CLONE_ACCOUNT_TYPE:
        return "CLONE_OWNED"
    return "UNKNOWN" if not value else "OTHER"


def classify_authority(value: str | None) -> str:
    if value == STOCK_SYNC_AUTHORITY:
        return "STOCK_PUBLISHER"
    if value == CLONE_SYNC_AUTHORITY:
        return "CLONE_OWNED"
    return "UNKNOWN" if not value else "OTHER"


def resolve_resource_ref(raw: str | None, strings: dict[str, list[str]]) -> str | None:
    if raw is None:
        return None
    value = raw.strip()
    if not value.startswith("@string/"):
        return value
    name = value.split("/", 1)[1]
    seen = set()
    for _ in range(4):
        if name in seen:
            return None
        seen.add(name)
        candidates = strings.get(name, [])
        unique = sorted(set(candidates))
        if len(unique) != 1:
            return None
        value = unique[0].strip()
        if not value.startswith("@string/"):
            return value
        name = value.split("/", 1)[1]
    return None


def _read_strings(decoded: Path) -> dict[str, list[str]]:
    result: dict[str, list[str]] = {}
    res = decoded / "res"
    if not res.exists():
        raise AuditError("DECODED_RESOURCES_MISSING")
    for path in sorted(res.glob("values*/*.xml")):
        try:
            root = ET.parse(path).getroot()
        except (ET.ParseError, OSError):
            continue
        for node in list(root):
            if _local(node.tag) != "string":
                continue
            name = node.attrib.get("name")
            if not name:
                continue
            text = "".join(node.itertext()).strip()
            result.setdefault(name, []).append(text)
    return result


def _resolve(raw: str | None, strings: dict[str, list[str]]) -> str | None:
    return resolve_resource_ref(raw, strings)


def _manifest_metadata(decoded: Path, strings: dict[str, list[str]]) -> dict:
    manifest = decoded / "AndroidManifest.xml"
    if not manifest.is_file():
        raise AuditError("DECODED_MANIFEST_MISSING")
    root = ET.parse(manifest).getroot()

    providers = []
    services = []
    for node in root.iter():
        kind = _local(node.tag)
        if kind == "provider":
            name = node.attrib.get(ANDROID + "name", "")
            if "SyncProvider" in name:
                raw = node.attrib.get(ANDROID + "authorities")
                providers.append({
                    "name": name,
                    "authority_raw": raw,
                    "authority": _resolve(raw, strings),
                })
        elif kind == "service":
            service_name = node.attrib.get(ANDROID + "name", "")
            metadata = []
            for child in list(node):
                if _local(child.tag) != "meta-data":
                    continue
                metadata.append({
                    "name": child.attrib.get(ANDROID + "name", ""),
                    "resource": child.attrib.get(ANDROID + "resource", ""),
                })
            if metadata:
                services.append({"name": service_name, "metadata": metadata})

    sync_meta = [
        {"service": service["name"], **meta}
        for service in services for meta in service["metadata"]
        if meta["name"] == "android.content.SyncAdapter"
    ]
    auth_meta = [
        {"service": service["name"], **meta}
        for service in services for meta in service["metadata"]
        if meta["name"] == "android.accounts.AccountAuthenticator"
    ]
    if len(providers) != 1 or len(sync_meta) != 1 or len(auth_meta) != 1:
        raise AuditError("PASSPORT_MANIFEST_COMPONENTS_NOT_UNIQUE")

    return {
        "provider": providers[0],
        "sync_meta": sync_meta[0],
        "auth_meta": auth_meta[0],
        "source_package": root.attrib.get("package", ""),
    }


def _xml_configs(decoded: Path, strings: dict[str, list[str]]) -> tuple[list[dict], list[dict]]:
    syncs: list[dict] = []
    authenticators: list[dict] = []
    xml_root = decoded / "res" / "xml"
    if not xml_root.exists():
        raise AuditError("XML_RESOURCES_MISSING")
    for path in sorted(xml_root.rglob("*.xml")):
        try:
            root = ET.parse(path).getroot()
        except (ET.ParseError, OSError):
            continue
        kind = _local(root.tag)
        if kind == "sync-adapter":
            account_raw = root.attrib.get(ANDROID + "accountType")
            authority_raw = root.attrib.get(ANDROID + "contentAuthority")
            syncs.append({
                "file": path.relative_to(decoded).as_posix(),
                "account_raw": account_raw,
                "account_type": _resolve(account_raw, strings),
                "authority_raw": authority_raw,
                "authority": _resolve(authority_raw, strings),
            })
        elif kind == "account-authenticator":
            account_raw = root.attrib.get(ANDROID + "accountType")
            authenticators.append({
                "file": path.relative_to(decoded).as_posix(),
                "account_raw": account_raw,
                "account_type": _resolve(account_raw, strings),
            })
    return syncs, authenticators


def _resource_name(raw: str | None) -> str | None:
    if not raw:
        return None
    if raw.startswith("@xml/"):
        return raw.split("/", 1)[1]
    return None


def _select_component_config(manifest: dict, syncs: list[dict], authenticators: list[dict]) -> tuple[dict, dict]:
    provider_authority = manifest["provider"]["authority"]
    sync_candidates = [
        item for item in syncs
        if item["authority"] == provider_authority
    ]
    if len(sync_candidates) != 1:
        raise AuditError("SYNC_ADAPTER_CONFIG_NOT_UNIQUE_FOR_PROVIDER")
    sync = sync_candidates[0]

    auth_candidates = [
        item for item in authenticators
        if item["account_type"] == sync["account_type"]
    ]
    if len(auth_candidates) != 1:
        raise AuditError("AUTHENTICATOR_CONFIG_NOT_UNIQUE_FOR_SYNC_TYPE")
    auth = auth_candidates[0]

    sync_meta_name = _resource_name(manifest["sync_meta"]["resource"])
    auth_meta_name = _resource_name(manifest["auth_meta"]["resource"])
    if sync_meta_name and Path(sync["file"]).stem != sync_meta_name:
        raise AuditError("SYNC_ADAPTER_META_RESOURCE_MISMATCH")
    if auth_meta_name and Path(auth["file"]).stem != auth_meta_name:
        raise AuditError("AUTHENTICATOR_META_RESOURCE_MISMATCH")
    return sync, auth


def _find_manifest_apk(xapk: Path, work: Path) -> Path:
    with zipfile.ZipFile(xapk) as archive:
        entries = [
            item for item in archive.infolist()
            if item.filename.lower().endswith(".apk") and item.file_size <= 60_000_000
        ]
        if not entries:
            raise AuditError("XAPK_HAS_NO_APK_PARTS")
        for index, item in enumerate(sorted(entries, key=lambda x: x.file_size, reverse=True)):
            apk = work / f"source-part-{index}.apk"
            apk.write_bytes(archive.read(item))
            proc = subprocess.run(
                ["aapt", "dump", "xmltree", str(apk), "AndroidManifest.xml"],
                capture_output=True, text=True, check=False, timeout=60,
            )
            if proc.returncode == 0 and (
                "android.content.SyncAdapter" in proc.stdout
                and "android.accounts.AccountAuthenticator" in proc.stdout
            ):
                return apk
    raise AuditError("PASSPORT_MANIFEST_APK_NOT_FOUND")


def audit(xapk: Path) -> dict:
    if (
        os.getenv("GITHUB_ACTIONS") != "true"
        or os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"
        or os.getenv("GITHUB_REF_NAME") != BRANCH
    ):
        raise AuditError("CI_BRANCH_ISOLATION")

    if not xapk.is_file() or xapk.is_symlink() or xapk.stat().st_size != EXPECTED_LEN:
        raise AuditError("SOURCE_XAPK_LENGTH")
    digest = hashlib.sha256(xapk.read_bytes()).hexdigest()
    if digest != EXPECTED_SHA:
        raise AuditError("SOURCE_XAPK_SHA256")

    if shutil.which("aapt") is None or shutil.which("apktool") is None:
        raise AuditError("ANDROID_XML_TOOLS_MISSING")

    with tempfile.TemporaryDirectory(prefix="celikom-a1-405-audit-") as temp:
        work = Path(temp)
        apk = _find_manifest_apk(xapk, work)
        decoded = work / "decoded"
        proc = subprocess.run(
            ["apktool", "d", "-f", "--no-src", "-o", str(decoded), str(apk)],
            capture_output=True, text=True, check=False, timeout=240,
        )
        if proc.returncode != 0:
            raise AuditError("APKTOOL_DECODE_FAILED")

        strings = _read_strings(decoded)
        manifest = _manifest_metadata(decoded, strings)
        syncs, authenticators = _xml_configs(decoded, strings)
        sync, auth = _select_component_config(manifest, syncs, authenticators)

        source_provider_authority = manifest["provider"]["authority"]
        source_sync_authority = sync["authority"]
        source_sync_type = sync["account_type"]
        source_auth_type = auth["account_type"]

        passport_trial = os.getenv("CELIKOM_A1_PASSPORT_SYNC_TRIAL") == "1"
        own_type_trial = os.getenv("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL") == "1"

        final_authority = (
            CLONE_SYNC_AUTHORITY if passport_trial else source_provider_authority
        )
        final_sync_type = CLONE_ACCOUNT_TYPE if own_type_trial else source_sync_type
        final_auth_type = CLONE_ACCOUNT_TYPE if own_type_trial else source_auth_type

        account_refs_are_resources = (
            bool(sync["account_raw"] and sync["account_raw"].startswith("@"))
            and bool(auth["account_raw"] and auth["account_raw"].startswith("@"))
        )
        authority_refs_are_resources = (
            bool(manifest["provider"]["authority_raw"]
                 and manifest["provider"]["authority_raw"].startswith("@"))
            and bool(sync["authority_raw"] and sync["authority_raw"].startswith("@"))
        )
        shared_account_ref = sync["account_raw"] == auth["account_raw"]
        same_source_type = source_sync_type == source_auth_type
        same_source_authority = source_provider_authority == source_sync_authority

        return {
            "source_xapk_sha256_verified": True,
            "source_package": manifest["source_package"],
            "clone_package_after_manifest_rewrite": CLONE_PACKAGE,
            "sync_provider_component_present": True,
            "sync_adapter_component_present": True,
            "authenticator_component_present": True,
            "source_sync_provider_authority": classify_authority(source_provider_authority),
            "source_sync_adapter_authority": classify_authority(source_sync_authority),
            "source_sync_adapter_account_type": classify_account_type(source_sync_type),
            "source_authenticator_account_type": classify_account_type(source_auth_type),
            "source_provider_and_sync_authority_match": same_source_authority,
            "source_sync_and_authenticator_account_type_match": same_source_type,
            "sync_and_authenticator_account_type_use_resource_refs": account_refs_are_resources,
            "sync_and_authenticator_share_same_account_type_resource": shared_account_ref,
            "provider_and_sync_authority_use_resource_refs": authority_refs_are_resources,
            "passport_sync_trial_enabled": passport_trial,
            "own_account_type_trial_enabled": own_type_trial,
            "expected_final_sync_provider_authority": classify_authority(final_authority),
            "expected_final_sync_adapter_authority": classify_authority(
                CLONE_SYNC_AUTHORITY if passport_trial else source_sync_authority
            ),
            "expected_final_sync_adapter_account_type": classify_account_type(final_sync_type),
            "expected_final_authenticator_account_type": classify_account_type(final_auth_type),
            "expected_final_crosses_stock_account_boundary": (
                classify_authority(final_authority) == "CLONE_OWNED"
                and classify_account_type(final_sync_type) == "STOCK_PUBLISHER"
            ),
            "own_account_type_trial_would_be_effective": (
                account_refs_are_resources
                and source_sync_type == STOCK_ACCOUNT_TYPE
                and source_auth_type == STOCK_ACCOUNT_TYPE
                and shared_account_ref
            ),
            "runtime_prompt_observed": False,
            "static_only_not_owner_runtime_proof": True,
        }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    parser.add_argument("--require-isolated-account-type", action="store_true")
    args = parser.parse_args()
    try:
        result = audit(args.xapk)
        if args.require_isolated_account_type and (
            not result["own_account_type_trial_would_be_effective"]
            or result["expected_final_sync_adapter_account_type"] != "CLONE_OWNED"
            or result["expected_final_authenticator_account_type"] != "CLONE_OWNED"
            or result["expected_final_crosses_stock_account_boundary"]
        ):
            raise AuditError("ACCOUNT_TYPE_TRIAL_NOT_ISOLATING")
        print("A1_405_ACCOUNT_PROMPT_AUDIT " + json.dumps(result, sort_keys=True), flush=True)
        return 0
    except (AuditError, OSError, ValueError, zipfile.BadZipFile, subprocess.TimeoutExpired) as exc:
        # Never echo tool output or source content; only a finite failure code.
        reason = str(exc) if isinstance(exc, AuditError) else "AUDIT_IO_OR_PARSE_FAILED"
        print("A1_405_ACCOUNT_PROMPT_AUDIT " + json.dumps({
            "status": "INCONCLUSIVE",
            "reason": reason,
            "vendor_source_disclosed": False,
        }, sort_keys=True), flush=True)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
