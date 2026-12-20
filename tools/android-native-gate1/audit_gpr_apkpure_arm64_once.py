#!/usr/bin/env python3
"""Fetch and verify the exact #170gpr ARM64 XAPK for a read-only audit.

APKPure is only an untrusted transport source. Every APK split is checked
against the independently pinned Yandex signing certificate before any DEX
inspection. The archive and extracted APKs are ephemeral CI inputs only.
"""
from __future__ import annotations

import hashlib
import os
import re
import shutil
import subprocess
import tempfile
import urllib.parse
import urllib.request
import zipfile
from pathlib import Path, PurePosixPath

PKG = "ru.yandex.music"
VERSION = "2026.10.3 #170gpr"
CODE = 24026531
ARCH = "arm64-v8a"

# Exact APKPure ARM64 variant linked from the version-specific page.
XAPK_URL = (
    "https://d.apkpure.net/b/XAPK/ru.yandex.music"
    "?nc=arm64-v8a&sv=24&versionCode=24026531"
)
EXPECTED_XAPK_BYTES = 34825939
EXPECTED_XAPK_SHA1 = "6da70ea0e4810a795b347b08071dd63cefff0c78"
EXPECTED_APK_ENTRY_BASENAMES = {
    "ru.yandex.music.apk",
    "config.arm64_v8a.apk",
    "config.en.apk",
    "config.ru.apk",
    "config.xhdpi.apk",
}
BASE_APK_NAME = "ru.yandex.music.apk"

# SHA-256 is the official Yandex certificate pinned by the previous
# RuStore/GPR audit. SHA-1 is the matching fingerprint published by APKPure.
OFFICIAL_CERT_SHA256 = "aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba"
OFFICIAL_CERT_SHA1 = "5d224274d9377c35da777ad934c65c8cca6e7a20"

MAX_XAPK_BYTES = 100 * 1024 * 1024
MAX_APK_BYTES = 100 * 1024 * 1024
ALLOWED_HOSTS = {"d.apkpure.net", "data.winudf.com"}


def guarded_url(url: str) -> str:
    parsed = urllib.parse.urlsplit(url)
    host = (parsed.hostname or "").lower()
    if (
        parsed.scheme != "https"
        or not host
        or parsed.username
        or parsed.password
        or parsed.port not in (None, 443)
    ):
        raise ValueError("APKPURE_URL_INVALID")
    if host not in ALLOWED_HOSTS:
        raise ValueError("APKPURE_REDIRECT_HOST_NOT_ALLOWED:" + host)
    return url


class StrictRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        guarded_url(newurl)
        return super().redirect_request(req, fp, code, msg, headers, newurl)


OPENER = urllib.request.build_opener(StrictRedirect())


def metadata() -> str:
    """Return only the exact, architecture- and version-pinned download URL."""
    guarded_url(XAPK_URL)
    print(
        "APKPURE_PINNED_TARGET: package="
        + PKG
        + " version="
        + VERSION
        + " version_code="
        + str(CODE)
        + " abi="
        + ARCH
        + " expected_bytes="
        + str(EXPECTED_XAPK_BYTES)
        + " expected_sha1="
        + EXPECTED_XAPK_SHA1
    )
    return XAPK_URL


def download(url: str, destination: Path) -> tuple[int, str, str]:
    if url != XAPK_URL:
        raise ValueError("APKPURE_URL_NOT_EXACT_PIN")
    guarded_url(url)
    destination.parent.mkdir(parents=True, exist_ok=True)
    total = 0
    sha256 = hashlib.sha256()
    sha1 = hashlib.sha1()
    request = urllib.request.Request(
        guarded_url(url),
        headers={
            "User-Agent": (
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
                "(KHTML, like Gecko) Chrome/131.0 Safari/537.36"
            ),
            "Referer": (
                "https://apkpure.net/de/yandex-music-books-podcasts-app/"
                "ru.yandex.music/download/2026.10.3%20%23170gpr"
            ),
        },
    )
    with OPENER.open(request, timeout=120) as response, destination.open("wb") as out:
        if response.status != 200:
            raise ValueError("APKPURE_DOWNLOAD_HTTP_" + str(response.status))
        declared = int(response.headers.get("Content-Length") or "0")
        if declared and declared != EXPECTED_XAPK_BYTES:
            raise ValueError("APKPURE_CONTENT_LENGTH_MISMATCH")
        while True:
            block = response.read(1024 * 1024)
            if not block:
                break
            total += len(block)
            if total > MAX_XAPK_BYTES:
                raise ValueError("APKPURE_XAPK_SIZE_LIMIT")
            out.write(block)
            sha256.update(block)
            sha1.update(block)

    if total != EXPECTED_XAPK_BYTES:
        raise ValueError("APKPURE_XAPK_BYTES_MISMATCH")
    digest_sha1 = sha1.hexdigest()
    if digest_sha1 != EXPECTED_XAPK_SHA1:
        raise ValueError("APKPURE_XAPK_SHA1_MISMATCH")
    if not zipfile.is_zipfile(destination):
        raise ValueError("APKPURE_RESPONSE_NOT_XAPK")
    with zipfile.ZipFile(destination) as archive:
        bad_member = archive.testzip()
        if bad_member is not None:
            raise ValueError("APKPURE_XAPK_CRC_FAILURE")
        apk_entry_basenames(archive)
    return total, sha256.hexdigest(), digest_sha1


def sdk_tool(name: str) -> str:
    android = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not android:
        raise ValueError("ANDROID_SDK_UNAVAILABLE")
    build_tools = Path(android) / "build-tools"
    candidates = sorted(build_tools.glob("*/" + name), reverse=True)
    if not candidates:
        raise ValueError(name.upper() + "_UNAVAILABLE")
    return str(candidates[0])


def normalize_digest(value: str) -> str:
    return value.replace(":", "").strip().lower()


def parse_signer_digests(signer_text: str) -> tuple[set[str], set[str]]:
    """Read only the APK signer, never the independent Source Stamp signer."""
    def collect(algorithm: str) -> set[str]:
        numbered = re.findall(
            rf"Signer #(\d+) certificate {algorithm} digest:\s*([A-Fa-f0-9:]+)",
            signer_text,
            flags=re.I,
        )
        if numbered:
            if {number for number, _ in numbered} != {"1"}:
                raise ValueError("APK_SIGNER_SET_NOT_SINGLE")
            return {normalize_digest(value) for _, value in numbered}

        # Newer apksigner versions emit a V3.0 Signer block and separately
        # print Source Stamp Signer. The latter is not the APK publisher.
        counts = re.findall(
            r"^Number of signers:\s*(\d+)\s*$",
            signer_text,
            flags=re.I | re.M,
        )
        modern = re.findall(
            rf"^V3(?:\.\d+)? Signer:\s*certificate {algorithm} digest:\s*([A-Fa-f0-9:]+)\s*$",
            signer_text,
            flags=re.I | re.M,
        )
        if counts != ["1"] or not modern:
            raise ValueError("APK_SIGNER_CERTIFICATE_DIGEST_MISSING")
        return {normalize_digest(value) for value in modern}

    return collect("SHA-256"), collect("SHA-1")


def verify_signature(apk: Path) -> dict:
    result = subprocess.run(
        [
            sdk_tool("apksigner"),
            "verify",
            "--verbose",
            "--print-certs",
            str(apk),
        ],
        capture_output=True,
        text=True,
        timeout=60,
    )
    if result.returncode:
        raise ValueError("Yandex APK signature verification failed")
    sha256_values, sha1_values = parse_signer_digests(result.stdout)
    if sha256_values != {OFFICIAL_CERT_SHA256}:
        observed = ",".join(sorted(sha256_values)) or "MISSING"
        raise ValueError("Yandex APK signer SHA-256 mismatch; observed=" + observed)
    if sha1_values != {OFFICIAL_CERT_SHA1}:
        observed = ",".join(sorted(sha1_values)) or "MISSING"
        raise ValueError("Yandex APK signer SHA-1 mismatch; observed=" + observed)
    if not (
        "Verified using v2 scheme (APK Signature Scheme v2): true" in result.stdout
        or "Verified using v3 scheme (APK Signature Scheme v3): true" in result.stdout
    ):
        raise ValueError("Yandex APK lacks a verified v2/v3 signature")
    return {
        "certificate_sha256": OFFICIAL_CERT_SHA256,
        "certificate_sha1": OFFICIAL_CERT_SHA1,
    }

def parse_manifest_output(output: str) -> dict:
    match = re.search(
        r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'",
        output,
        re.MULTILINE,
    )
    if not match:
        raise ValueError("APK_MANIFEST_PACKAGE_VERSION_MISSING")
    package, version_code, version = match.groups()
    return {
        "package": package,
        "version_code": int(version_code),
        "version": version,
    }


def manifest_identity(apk: Path) -> dict:
    result = subprocess.run(
        [sdk_tool("aapt"), "dump", "badging", str(apk)],
        capture_output=True,
        text=True,
        timeout=60,
    )
    if result.returncode:
        raise ValueError("APK_MANIFEST_INVALID")
    return parse_manifest_output(result.stdout)


def verify(apk: Path) -> dict:
    if not apk.is_file() or apk.stat().st_size > MAX_APK_BYTES:
        raise ValueError("PUBLISHER_APK_SIZE_OR_PATH_INVALID")
    signer = verify_signature(apk)
    identity = manifest_identity(apk)
    if (
        identity["package"] != PKG
        or identity["version_code"] != CODE
        or identity["version"] != VERSION
    ):
        raise ValueError("PUBLISHER_APK_NOT_EXACT_170GPR")
    return {**identity, **signer}


def apk_entry_basenames(archive: zipfile.ZipFile) -> list[str]:
    infos = [
        info
        for info in archive.infolist()
        if info.filename.lower().endswith(".apk")
    ]
    basenames = [PurePosixPath(info.filename).name for info in infos]
    if len(infos) != len(EXPECTED_APK_ENTRY_BASENAMES):
        raise ValueError("APKPURE_XAPK_SPLIT_COUNT_MISMATCH")
    if len(set(basenames)) != len(basenames):
        raise ValueError("APKPURE_XAPK_DUPLICATE_APK_BASENAME")
    if set(basenames) != EXPECTED_APK_ENTRY_BASENAMES:
        raise ValueError("APKPURE_XAPK_SPLIT_LAYOUT_MISMATCH")
    return basenames


def extract_and_verify(xapk: Path, base_apk: Path) -> dict:
    """Verify every split, then retain only the verified base APK for DEX audit."""
    if not xapk.is_file() or not zipfile.is_zipfile(xapk):
        raise ValueError("PUBLISHER_XAPK_INVALID")
    base_apk.parent.mkdir(parents=True, exist_ok=True)
    verified_signers = set()
    base_identity = None

    with zipfile.ZipFile(xapk) as archive:
        apk_entry_basenames(archive)
        infos = {
            PurePosixPath(info.filename).name: info
            for info in archive.infolist()
            if info.filename.lower().endswith(".apk")
        }
        with tempfile.TemporaryDirectory(prefix="celikom-170gpr-splits-") as temp:
            temp_dir = Path(temp)
            for index, basename in enumerate(sorted(infos)):
                info = infos[basename]
                if info.file_size > MAX_APK_BYTES:
                    raise ValueError("PUBLISHER_SPLIT_APK_SIZE_LIMIT")
                split_path = temp_dir / ("split-" + str(index) + ".apk")
                with archive.open(info) as source, split_path.open("wb") as target:
                    shutil.copyfileobj(source, target)
                signer = verify_signature(split_path)
                verified_signers.add(signer["certificate_sha256"])
                identity = manifest_identity(split_path)
                if (
                    identity["package"] != PKG
                    or identity["version_code"] != CODE
                ):
                    raise ValueError("PUBLISHER_SPLIT_PACKAGE_OR_VERSION_MISMATCH")
                if basename == BASE_APK_NAME:
                    if identity["version"] != VERSION:
                        raise ValueError("PUBLISHER_BASE_APK_VERSION_MISMATCH")
                    shutil.copyfile(split_path, base_apk)
                    base_identity = identity

    if verified_signers != {OFFICIAL_CERT_SHA256}:
        raise ValueError("PUBLISHER_SPLIT_SIGNER_SET_MISMATCH")
    if base_identity is None:
        raise ValueError("PUBLISHER_BASE_APK_MISSING")
    base_report = verify(base_apk)
    base_digest = hashlib.sha256(base_apk.read_bytes()).hexdigest()
    return {
        "signed_split_count": len(EXPECTED_APK_ENTRY_BASENAMES),
        "split_signer_sha256": OFFICIAL_CERT_SHA256,
        "split_signer_sha1": OFFICIAL_CERT_SHA1,
        "base_apk_bytes": base_apk.stat().st_size,
        "base_apk_sha256": base_digest,
        "base_identity": base_report,
    }
