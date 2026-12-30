#!/usr/bin/env python3
"""Read-only static audit of the exact embedded ChromaSync MyWave module.

The workflow downloads the pinned owner-provided APK. This script extracts
only the embedded module into memory, parses its DEX, and emits a sanitized
hypothesis matrix. It never executes, installs, patches, or exports binaries.
"""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import os
import re
import sys
import zipfile
from collections import deque
from pathlib import Path
from urllib.parse import urlparse

HERE = Path(__file__).resolve().parent
HOOKLAB = HERE.parent
REPO_ROOT = HERE.parents[2]
sys.path.insert(0, str(REPO_ROOT / "tools" / "android-native-gate1"))
sys.path.insert(0, str(HOOKLAB))
from inspect_android_host import Dex, DexError
from audit_native_register_bridge import instructions

EXPECTED_OUTER_BYTES = 102572843
EXPECTED_OUTER_SHA256 = "4e6edb1c471f6b3715eae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d"
MODULE_PATH = "assets/lspatch/modules/app.mywave.injector.apk"
MAX_OUTER_BYTES = 120 * 1024 * 1024
MAX_MODULE_BYTES = 32 * 1024 * 1024
MAX_DEX_BYTES = 16 * 1024 * 1024
MAX_DEX_COUNT = 4
MAX_METHODS = 100000
INVOKE_OPS = set(range(0x6e, 0x73)) | set(range(0x74, 0x79)) | {0xfa, 0xfb}
FIELD_OPS = set(range(0x52, 0x6e))
TYPE_OPS = {0x1c, 0x1f, 0x20, 0x22, 0x23}

SAFE_TERMS = (
    "yandex", "music", "player", "source", "datasource", "mediasource",
    "mediaitem", "dataspec", "audio", "track", "album", "edition",
    "codec", "fileinfo", "seek", "pause", "resume", "next", "previous",
    "playlist", "queue", "http", "https", "ed25519", "signature",
    "update", "release", "mywave", "injector", "quality", "bitrate",
    "duration", "exoplayer", "media3", "xposed", "hook", "interceptor",
)
SECRET_TERMS = (
    "password", "passwd", "access_token", "refresh_token", "oauth",
    "authorization", "cookie", "private_key", "client_secret", "bearer ",
    "leasetoken=", "tickettoken=", "signaturebase64=", "encryptedrefreshtoken=",
    "accesstoken=", "token=",
)


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def read_uleb(dex: Dex, offset: int) -> tuple[int, int]:
    result = 0
    for shift in range(0, 35, 7):
        dex.bounds(offset, 1)
        value = int(dex.data[offset])
        offset += 1
        result |= (value & 0x7f) << shift
        if value < 0x80:
            return result, offset
    raise DexError("ULEB128_OVERFLOW")


def method_definitions(dex: Dex):
    """Yield every code-bearing method defined by the DEX class_data tables."""
    seen = 0
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(base))
        data_off = dex.u32(base + 24)
        if not data_off:
            continue
        static_fields, pos = read_uleb(dex, data_off)
        instance_fields, pos = read_uleb(dex, pos)
        direct_methods, pos = read_uleb(dex, pos)
        virtual_methods, pos = read_uleb(dex, pos)
        if max(static_fields, instance_fields, direct_methods, virtual_methods) > MAX_METHODS:
            raise DexError("CLASS_DATA_LIMIT")
        for count in (static_fields, instance_fields):
            previous = 0
            for _ in range(count):
                delta, pos = read_uleb(dex, pos)
                previous += delta
                _, pos = read_uleb(dex, pos)
        for count in (direct_methods, virtual_methods):
            previous = 0
            for _ in range(count):
                delta, pos = read_uleb(dex, pos)
                previous += delta
                flags, pos = read_uleb(dex, pos)
                code_off, pos = read_uleb(dex, pos)
                if previous >= dex.method_count:
                    raise DexError("METHOD_INDEX_OOB")
                method = dex.method(previous)
                if method[0] != owner:
                    raise DexError("METHOD_OWNER_MISMATCH")
                if code_off:
                    seen += 1
                    if seen > MAX_METHODS:
                        raise DexError("METHOD_DEFINITION_LIMIT")
                    yield method, flags, code_off


def field_ref(dex: Dex, index: int) -> tuple[str, str, str]:
    count, table = dex.table(80, 8)
    if index < 0 or index >= count:
        raise DexError("FIELD_INDEX_OOB")
    pos = table + index * 8
    return (
        dex.descriptor(dex.u16(pos)),
        dex.string(dex.u32(pos + 4)),
        dex.descriptor(dex.u16(pos + 2)),
    )


def extract_lsparanoid_chunks(dex: Dex, defined: dict) -> list[str]:
    owner = "Lorg/lsposed/lsparanoid/Deobfuscator$MyWaveInjector$app;"
    target = next((method for method in defined if method[0] == owner and method[1] == "<clinit>"), None)
    if target is None:
        return []
    code_off = defined[target]["code_off"]
    registers = {}
    chunks = None
    for _pc, op, words in instructions(dex, code_off):
        if 0x12 <= op <= 0x19:
            dest = (words[0] >> 8) & (0x0f if op == 0x12 else 0xff)
            registers[dest] = const_literal(op, words)
        elif op == 0x1a:
            registers[(words[0] >> 8) & 0xff] = dex.string(words[1])
        elif op == 0x1b:
            registers[(words[0] >> 8) & 0xff] = dex.string(words[1] | (words[2] << 16))
        elif op in (0x01, 0x07):
            registers[(words[0] >> 8) & 0x0f] = registers.get((words[0] >> 12) & 0x0f)
        elif op in (0x02, 0x08):
            registers[(words[0] >> 8) & 0xff] = registers.get(words[1])
        elif op in (0x03, 0x09):
            registers[words[1]] = registers.get(words[2])
        elif op == 0x23:  # new-array
            dest = (words[0] >> 8) & 0x0f
            size_reg = (words[0] >> 12) & 0x0f
            size = registers.get(size_reg)
            if isinstance(size, int) and 0 <= size <= 4096:
                registers[dest] = [None] * size
        elif op == 0x4d:  # aput-object
            value_reg = (words[0] >> 8) & 0xff
            array_reg = words[1] & 0xff
            index_reg = (words[1] >> 8) & 0xff
            array = registers.get(array_reg)
            index_value = registers.get(index_reg)
            if isinstance(array, list) and isinstance(index_value, int) and 0 <= index_value < len(array):
                array[index_value] = registers.get(value_reg)
        elif op == 0x69:  # sput-object
            source_reg = (words[0] >> 8) & 0xff
            ref = field_ref(dex, words[1])
            if ref[0] == owner and ref[1] == "chunks":
                candidate = registers.get(source_reg)
                if isinstance(candidate, list):
                    chunks = candidate
    if not chunks or any(not isinstance(value, str) for value in chunks):
        return []
    return chunks


def decode_lsparanoid_module_strings(dex: Dex, defined: dict) -> tuple[list[str], list[str], int, dict]:
    chunks = extract_lsparanoid_chunks(dex, defined)
    if not chunks:
        return [], [], 0, {}
    helper_owner = "Lorg/lsposed/lsparanoid/Deobfuscator$MyWaveInjector$app;"
    ids = set()
    for _method, row in defined.items():
        if any(c[0] == helper_owner and c[1] == "getString" for c in row["calls"]):
            ids.update(row.get("long_constants", []))
    decoded_by_id = {}
    for string_id in sorted(ids):
        try:
            value = lsparanoid_decode(string_id, chunks)
        except (ValueError, IndexError):
            value = None
        if value is not None:
            decoded_by_id[string_id] = value
    decoded = list(decoded_by_id.values())
    safe = {
        cleaned for value in decoded
        if (cleaned := safe_deobfuscated_string(value)) is not None
    }
    relevant = sorted(
        value for value in safe
        if re.search(
            r"core|audio|materializ|hook|intercept|invocation|yandex|track|album|"
            r"player|seek|pause|queue|source|stream|cache|media|decoder|"
            r"ed25519|signature|manifest|update|remote|replacement|policy|"
            r"classloader|package|version|/v[0-9]+/|/api/|https?://|\.(com|net|ru)\b|"
            r"^L[^;]+;$|^app\.",
            value,
            re.I,
        )
    )
    return relevant[:1200], decoded, len(chunks), decoded_by_id


def class_profiles(dex: Dex) -> dict:
    result = {}
    for i in range(dex.class_count):
        base = dex.class_offset + i * 32
        owner = dex.descriptor(dex.u32(base))
        super_index = dex.u32(base + 8)
        superclass = None if super_index == 0xffffffff else dex.descriptor(super_index)
        interfaces_off = dex.u32(base + 12)
        interfaces = []
        if interfaces_off:
            count = dex.u32(interfaces_off)
            if count > 256:
                raise DexError("INTERFACE_COUNT_LIMIT")
            dex.bounds(interfaces_off + 4, count * 2)
            interfaces = [dex.descriptor(dex.u16(interfaces_off + 4 + j * 2))
                          for j in range(count)]
        result[owner] = {
            "access_flags": dex.u32(base + 4),
            "superclass": superclass,
            "interfaces": interfaces,
        }
    return result


def method_label(method: tuple[str, str, str]) -> str:
    return f"{method[0]}->{method[1]}{method[2]}"


def const_literal(op: int, words: list[int]):
    if op == 0x12:
        value = (words[0] >> 12) & 0x0f
        return value - 16 if value & 0x08 else value
    if op == 0x13:
        value = words[1] & 0xffff
        return value - 0x10000 if value & 0x8000 else value
    if op == 0x14:
        value = words[1] | (words[2] << 16)
        return value - 0x100000000 if value & 0x80000000 else value
    if op == 0x15:
        value = (words[1] << 16) & 0xffffffff
        return value - 0x100000000 if value & 0x80000000 else value
    if op == 0x16:
        value = words[1] & 0xffff
        return value - 0x10000 if value & 0x8000 else value
    if op == 0x17:
        value = words[1] | (words[2] << 16)
        return value - 0x100000000 if value & 0x80000000 else value
    if op == 0x18:
        value = sum(words[j] << (16 * (j - 1)) for j in range(1, 5))
        return value - (1 << 64) if value & (1 << 63) else value
    if op == 0x19:
        value = words[1] << 48
        return value - (1 << 64) if value & (1 << 63) else value
    return None


def entry_descriptor(name: str) -> str:
    name = name.strip()
    if not name:
        return ""
    if name.startswith("L") and name.endswith(";"):
        return name
    return "L" + name.replace(".", "/") + ";"


def method_family(method: tuple[str, str, str]) -> str | None:
    owner, name, _sig = method
    lowered = owner.lower()
    if "io/github/libxposed/" in lowered or "de/robv/android/xposed/" in lowered:
        return "xposed"
    if any(x in lowered for x in (
        "androidx/media3", "google/android/exoplayer", "android/media/",
        "audiotrack", "mediacodec", "mediaextractor", "mediasource",
        "datasource", "mediaitem", "dataspec", "mediaplayer",
    )):
        return "audio"
    if any(x in lowered for x in (
        "ru/yandex/", "com/yandex/", "app/chromasync/", "app/mywave/"
    )):
        return "yandex_or_module"
    if "java/lang/reflect/" in lowered or name in {
        "forName", "getDeclaredMethod", "getDeclaredField",
        "getMethod", "getConstructor", "setAccessible"
    }:
        return "reflection"
    if any(x in lowered for x in (
        "okhttp", "retrofit", "okio", "java/net/", "org/apache/http/",
        "ktor", "websocket", "httpurlconnection"
    )):
        return "network"
    if any(x in lowered for x in (
        "java/security/", "javax/crypto/", "x509encodedkeyspec",
        "android/util/base64"
    )):
        return "crypto"
    return None


def safe_string(value: str) -> str | None:
    value = value.strip()
    if not value or len(value) > 180:
        return None
    lowered = value.lower()
    if value.startswith(("http://", "https://")):
        host = urlparse(value).hostname
        return f"https://{host}/[path-redacted]" if host else "<redacted-url>"
    if any(term in lowered for term in SECRET_TERMS):
        return "<redacted-secret-like-string>"
    if not any(term in lowered for term in SAFE_TERMS):
        return None
    return value


def safe_deobfuscated_string(value: str) -> str | None:
    value = value.strip()
    if not value or len(value) > 220:
        return None
    lowered = value.lower()
    if any(term in lowered for term in SECRET_TERMS):
        return "<redacted-secret-like-string>"
    if value.startswith(("http://", "https://")):
        host = urlparse(value).hostname
        return f"https://{host}/[path-redacted]" if host else "<redacted-url>"
    if re.fullmatch(r"[A-Za-z0-9+/=_-]{48,}", value):
        return "<redacted-opaque-encoded-value>"
    if sum(1 for char in value if char.isprintable()) / len(value) < 0.95:
        return None
    return value


def signed_short(value: int) -> int:
    value &= 0xffff
    return value - 0x10000 if value & 0x8000 else value


def lsparanoid_seed(value: int) -> int:
    mask = (1 << 64) - 1
    x = value & mask
    z = ((x ^ (x >> 33)) * 0x62a9d9ed799705f5) & mask
    return (((z ^ (z >> 28)) * 0xcb24d0a5c88c35b3) & mask) >> 32


def lsparanoid_rotl(value: int, shift: int) -> int:
    x = signed_short(value) & 0xffffffff
    rotated = ((x << shift) | (x >> (32 - shift))) & 0xffffffff
    return signed_short(rotated)


def lsparanoid_next(state: int) -> int:
    mask = (1 << 64) - 1
    s0 = signed_short(state)
    s1 = signed_short(state >> 16)
    nxt = signed_short(s0 + s1)
    nxt = lsparanoid_rotl(nxt, 9)
    nxt = signed_short(nxt + s0)
    s1 = signed_short(s1 ^ s0)
    s0 = lsparanoid_rotl(s0, 13)
    s0 = signed_short(s0 ^ s1)
    s0 = signed_short(s0 ^ (s1 << 5))
    s1 = lsparanoid_rotl(s1, 10)
    result = nxt & mask
    result = ((result << 16) | (s1 & mask)) & mask
    result = ((result << 16) | (s0 & mask)) & mask
    return result


def lsparanoid_get_char(index: int, chunks: list[str], state: int) -> int:
    if index < 0 or index >= len(chunks) * 0x1fff:
        raise ValueError("LS_PARANOID_INDEX_OOB")
    next_state = lsparanoid_next(state)
    chunk = chunks[index // 0x1fff]
    return (next_state ^ (ord(chunk[index % 0x1fff]) << 32)) & ((1 << 64) - 1)


def lsparanoid_decode(string_id: int, chunks: list[str]) -> str | None:
    mask = (1 << 64) - 1
    state = lsparanoid_seed(string_id & 0xffffffff)
    state = lsparanoid_next(state)
    low = (state >> 32) & 0xffff
    state = lsparanoid_next(state)
    high = (state >> 16) & 0xffff0000
    index = (((string_id & mask) >> 32) ^ low ^ high) & 0xffffffff
    if index & 0x80000000:
        index -= 0x100000000
    if index < 0 or index >= len(chunks) * 0x1fff:
        return None
    state = lsparanoid_get_char(index, chunks, state)
    length = (state >> 32) & 0xffff
    if length > 4096 or index + length >= len(chunks) * 0x1fff:
        return None
    chars = []
    for i in range(length):
        state = lsparanoid_get_char(index + i + 1, chunks, state)
        chars.append(chr((state >> 32) & 0xffff))
    decoded = "".join(chars)
    if any(not (char.isprintable() or char in "\r\n\t") for char in decoded):
        return None
    return decoded


def domains_from_strings(strings: list[str]) -> list[str]:
    hosts = set()
    for value in strings:
        for match in re.findall(r"https?://[^\s\"'<>]+", value):
            host = urlparse(match).hostname
            if host:
                hosts.add(host.lower())
    return sorted(hosts)


def read_metadata(z: zipfile.ZipFile) -> dict:
    metadata_files = []
    properties = {}
    host_properties = {}
    entrypoints = []
    scopes = []
    candidates = [
        "META-INF/xposed/module.prop",
        "META-INF/chromasync/host.properties",
        "META-INF/xposed/java_init.list",
        "META-INF/xposed/native_init.list",
        "META-INF/xposed/scope.list",
        "assets/xposed_init",
        "assets/xposed_scope",
        "assets/xposed_init.txt",
        "assets/xposed_scope.txt",
    ]
    names = set(z.namelist())
    for name in candidates:
        if name not in names:
            continue
        info = z.getinfo(name)
        if info.file_size > 256 * 1024:
            raise ValueError("MODULE_METADATA_SIZE_LIMIT")
        text = z.read(name).decode("utf-8", errors="replace")
        metadata_files.append(name)
        if name.endswith(".properties") or name.endswith("module.prop"):
            for line in text.splitlines():
                if "=" not in line:
                    continue
                key, value = line.split("=", 1)
                key, value = key.strip(), value.strip()
                lowered = key.lower()
                if any(term in lowered for term in ("key", "secret", "token", "url", "feed")):
                    safe_value = "<present>" if value else "<empty>"
                else:
                    cleaned = safe_string(value)
                    safe_value = cleaned if cleaned is not None else (
                        value[:80] if key.lower() in {
                            "minapiversion", "targetapiversion", "staticscope",
                            "hostversion", "hostpackage", "package", "version",
                            "host.package", "host.version", "core.version",
                            "core.apiversion", "entrypoint"
                        } else "<value-present>"
                    )
                properties[key] = safe_value
                if name.endswith("host.properties"):
                    host_properties[key] = safe_value
        if "init" in name:
            entrypoints.extend(
                line.strip() for line in text.splitlines()
                if line.strip() and not line.lstrip().startswith("#")
            )
        if "scope" in name:
            scopes.extend(
                line.strip() for line in text.splitlines()
                if line.strip() and not line.lstrip().startswith("#")
            )
    return {
        "metadata_files": sorted(metadata_files),
        "properties": properties,
        "host_properties": host_properties,
        "entrypoints": sorted(set(entrypoints)),
        "scope": sorted(set(scopes)),
    }


def analyze_dex(dex_bytes: bytes, dex_name: str, entrypoints: list[str]) -> dict:
    if len(dex_bytes) > MAX_DEX_BYTES:
        raise ValueError("MODULE_DEX_SIZE_LIMIT")
    dex = Dex(dex_bytes)
    profiles = class_profiles(dex)
    defined = {}
    body_errors = []
    for method, _flags, code_off in method_definitions(dex):
        calls = []
        strings = []
        types = []
        fields = []
        constants = []
        long_constants = []
        complete = True
        try:
            for _pc, op, words in instructions(dex, code_off):
                if 0x12 <= op <= 0x19:
                    constants.append(const_literal(op, words))
                if 0x16 <= op <= 0x19:
                    long_constants.append(const_literal(op, words))
                if op == 0x1a:
                    strings.append(dex.string(words[1]))
                elif op == 0x1b:
                    strings.append(dex.string(words[1] | (words[2] << 16)))
                elif op in TYPE_OPS:
                    types.append(dex.descriptor(words[1]))
                elif op in INVOKE_OPS:
                    calls.append(dex.method(words[1]))
                elif op in FIELD_OPS:
                    fields.append(field_ref(dex, words[1]))
        except (DexError, IndexError, ValueError) as error:
            complete = False
            body_errors.append({"method": method_label(method), "reason": type(error).__name__})
        defined[method] = {
            "calls": calls, "strings": strings, "types": types,
            "fields": fields, "constants": constants,
            "long_constants": long_constants, "code_off": code_off,
            "complete": complete
        }

    entry_classes = {entry_descriptor(x) for x in entrypoints}
    entry_classes.update(owner for owner in profiles if owner.endswith("/MainHook;"))
    entry_methods = [method for method in defined if method[0] in entry_classes]

    queue = deque((method, 0) for method in entry_methods)
    reachable = {}
    while queue and len(reachable) < 5000:
        method, depth = queue.popleft()
        if method in reachable or depth > 8:
            continue
        row = defined.get(method)
        if row is None:
            continue
        reachable[method] = row
        for callee in row["calls"]:
            if callee in defined and callee not in reachable:
                queue.append((callee, depth + 1))

    all_method_refs = [dex.method(i) for i in range(dex.method_count)]
    all_strings = [dex.string(i) for i in range(dex.string_count)]
    decoded_strings, decoded_strings_raw, decoded_chunk_count, decoded_by_id = decode_lsparanoid_module_strings(dex, defined)
    core_api_classes = [
        {"class": owner, **profile}
        for owner, profile in sorted(profiles.items())
        if owner.startswith("Lapp/mywave/injector/coreapi/")
    ]
    core_api_method_refs = sorted({
        method_label(method) for method in all_method_refs
        if method[0].startswith("Lapp/mywave/injector/coreapi/")
    })
    core_api_contract_strings = sorted({
        value for value in all_strings if "app/mywave/injector/coreapi/" in value.lower()
        or "materializeruntimeaudio" in value.lower()
    })
    core_api_implementors = [
        {"class": owner, **profile}
        for owner, profile in sorted(profiles.items())
        if any(
            iface.startswith("Lapp/mywave/injector/coreapi/ProtectedCoreHost")
            or iface.startswith("Lapp/mywave/injector/coreapi/ProtectedCoreEntrypoint")
            or iface.startswith("Lapp/mywave/injector/coreapi/ProtectedRemote")
            or iface.startswith("Lapp/mywave/injector/coreapi/ProtectedLocal")
            for iface in profile["interfaces"]
        )
    ]
    families = {
        family: sorted({method_label(m) for m in all_method_refs
                        if method_family(m) == family})[:120]
        for family in ("xposed", "audio", "yandex_or_module", "reflection", "network", "crypto")
    }
    reachable_calls = [callee for row in reachable.values() for callee in row["calls"]]
    reachable_strings = [value for row in reachable.values() for value in row["strings"]]
    reachable_types = [value for row in reachable.values() for value in row["types"]]
    relevant_strings = sorted({
        cleaned for value in (all_strings + reachable_strings + decoded_strings_raw)
        if (cleaned := safe_string(value)) is not None
    })[:220]
    all_domains = domains_from_strings(all_strings + reachable_strings + decoded_strings_raw)

    xposed_classes = [
        {"class": owner, **profile}
        for owner, profile in sorted(profiles.items())
        if ("xposed" in owner.lower() or "hook" in owner.lower())
        or any("libxposed" in x.lower() for x in profile["interfaces"])
        or (profile["superclass"] and "libxposed" in profile["superclass"].lower())
    ][:100]
    hooker_interface = "Lio/github/libxposed/api/XposedInterface$Hooker;"
    invocation_handler_interface = "Ljava/lang/reflect/InvocationHandler;"
    hooker_classes = [
        {"class": owner, **profile}
        for owner, profile in sorted(profiles.items())
        if hooker_interface in profile["interfaces"] or profile["superclass"] == hooker_interface
    ][:100]
    invocation_handler_classes = [
        {"class": owner, **profile}
        for owner, profile in sorted(profiles.items())
        if invocation_handler_interface in profile["interfaces"]
        or profile["superclass"] == invocation_handler_interface
    ][:100]

    hook_registration_methods = [
        (method, row) for method, row in defined.items()
        if any(c[0] == "Lio/github/libxposed/api/XposedModule;" and c[1] == "hook"
               for c in row["calls"])
    ]
    hook_delegate_callers = [
        (method, row) for method, row in defined.items()
        if any(c[0] == "Lapp/mywave/injector/MainHook;" and c[1] == "v"
               for c in row["calls"])
    ]
    proxy_factory_methods = [
        (method, row) for method, row in defined.items()
        if any(c[0] == "Ljava/lang/reflect/Proxy;" and c[1] == "newProxyInstance"
               for c in row["calls"])
    ]

    callback_types = set()
    for method, row in hook_registration_methods + hook_delegate_callers + proxy_factory_methods:
        callback_types.update(row["types"])
        callback_types.update(c[0] for c in row["calls"] if c[0].startswith("Lc/"))
        callback_types.update(re.findall(r"L[^;]+;", method[2]))
    callback_type_profiles = [
        {"class": owner, **profiles[owner]}
        for owner in sorted(callback_types) if owner in profiles
    ][:160]

    def method_summary(method, row):
        selected_calls = [
            method_label(c) for c in row["calls"]
            if method_family(c) in {"xposed", "audio", "yandex_or_module",
                                    "reflection", "network", "crypto"}
        ][:48]
        selected_strings = sorted({
            cleaned for value in row["strings"]
            if (cleaned := safe_string(value)) is not None
        })[:32]
        return {
            "method": method_label(method),
            "calls": selected_calls,
            "calls_all": [method_label(c) for c in row["calls"]][:100],
            "strings": selected_strings,
            "types": sorted(set(row["types"]))[:32],
            "fields": sorted({f"{x[0]}->{x[1]}:{x[2]}" for x in row["fields"]})[:48],
            "numeric_constants": row["constants"][:100],
            "decoded_literals_in_order": [
                cleaned for string_id in row.get("long_constants", [])
                if string_id in decoded_by_id
                if (cleaned := safe_deobfuscated_string(decoded_by_id[string_id])) is not None
            ][:180],
            "decoded_literals": sorted({
                cleaned for string_id in row.get("long_constants", [])
                if string_id in decoded_by_id
                if (cleaned := safe_deobfuscated_string(decoded_by_id[string_id])) is not None
            })[:120],
            "body_complete": row["complete"],
        }

    hook_registration_summaries = [
        method_summary(method, row) for method, row in hook_registration_methods
    ][:160]
    hook_delegate_summaries = [
        method_summary(method, row) for method, row in hook_delegate_callers
    ][:160]
    proxy_factory_summaries = [
        method_summary(method, row) for method, row in proxy_factory_methods
    ][:100]

    method_summaries = []
    for method, row in sorted(reachable.items(), key=lambda item: method_label(item[0])):
        selected_calls = [
            method_label(c) for c in row["calls"]
            if method_family(c) in {"xposed", "audio", "yandex_or_module",
                                    "reflection", "network", "crypto"}
        ][:32]
        selected_strings = sorted({
            cleaned for value in row["strings"]
            if (cleaned := safe_string(value)) is not None
        })[:24]
        if selected_calls or selected_strings or any(
            term in method[0].lower() for term in ("hook", "player", "audio", "source")
        ):
            method_summaries.append(method_summary(method, row))
    method_summaries = method_summaries[:160]
    focus_owners = {
        "Lapp/mywave/injector/MainHook;",
        "Lapp/mywave/injector/distribution/ModuleInstallReceiver;",
        "Lapp/mywave/injector/distribution/ModuleUpdateActivity;",
        "Lapp/mywave/injector/service/MediaSessionSyncService;",
        "Lorg/lsposed/lsparanoid/Deobfuscator$MyWaveInjector$app;",
        "Lc/mx;",
        "Lc/zn;", "Lc/sv;", "Lc/vs;", "Lc/t1;",
    }
    focus_owners.update(row["class"] for row in core_api_implementors)
    focus_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if method[0] in focus_owners
    ][:320]
    hooker_owners = {row["class"] for row in hooker_classes}
    invocation_handler_owners = {row["class"] for row in invocation_handler_classes}
    hooker_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if method[0] in hooker_owners
    ][:240]
    invocation_handler_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if method[0] in invocation_handler_owners
    ][:160]
    native_bridge_owners = {
        "Lc/pr;", "Lc/rr;", "Lc/w9;", "Lc/mr;", "Lc/am;", "Lc/cg;",
        "Lc/nr;", "Lc/qr;", "Lc/ly;", "Lc/aq;", "Lc/sr;", "Lc/kr;",
        "Lc/tm;", "Lc/q8;", "Lc/yn;", "Lc/pt;", "Lc/nt;", "Lc/zn;",
        "Lc/g1;", "Lc/or;", "Lc/wp;", "Lc/lc;", "Lc/lr;",
    }
    native_bridge_class_profiles = [
        {"class": owner, **profiles[owner]}
        for owner in sorted(native_bridge_owners) if owner in profiles
    ]
    native_bridge_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if method[0] in native_bridge_owners
    ][:360]
    core_loader_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if method[0] in {"Lc/jo;", "Lc/ir;", "Lc/iz;", "Lc/b2;", "Lc/vs;"}
    ][:240]
    deobfuscator_methods = [
        method_summary(method, row) for method, row in defined.items()
        if "lsparanoid" in method[0].lower() or method[0] == "Lc/mx;"
    ][:120]
    loader_method_summaries = [
        method_summary(method, row) for method, row in defined.items()
        if any(
            ("ClassLoader;" in c[0] and c[1] == "loadClass")
            or (c[0] == "Ljava/lang/Class;" and c[1] == "forName")
            or (c[0] == "Ljava/lang/Class;" and c[1] == "getResourceAsStream")
            or (c[0] == "Ljava/lang/ClassLoader;" and c[1] == "getResourceAsStream")
            for c in row["calls"]
        )
    ][:160]
    deobfuscator_instruction_traces = []
    trace_owners = {
        "Lorg/lsposed/lsparanoid/Deobfuscator$MyWaveInjector$app;",
        "Lc/mx;",
    }
    trace_methods = [
        method for method in defined
        if method[0] in trace_owners
        or (method[0] == "Lapp/mywave/injector/MainHook;" and method[1] == "O")
    ][:40]
    for method in trace_methods:
        code_off = next(
            off for candidate, _flags, off in method_definitions(dex)
            if candidate == method
        )
        events = []
        for pc, op, words in instructions(dex, code_off):
            event = {"pc": pc, "opcode": f"0x{op:02x}", "words": words}
            if op == 0x1a:
                event["string"] = safe_string(dex.string(words[1]))
            elif op == 0x1b:
                event["string"] = safe_string(dex.string(words[1] | (words[2] << 16)))
            elif op in INVOKE_OPS:
                event["invoke"] = method_label(dex.method(words[1]))
            elif op in FIELD_OPS:
                ref = field_ref(dex, words[1])
                event["field"] = f"{ref[0]}->{ref[1]}:{ref[2]}"
            elif op in TYPE_OPS:
                event["type"] = dex.descriptor(words[1])
            elif 0x12 <= op <= 0x19:
                event["literal"] = const_literal(op, words)
            events.append(event)
            if len(events) >= 300:
                break
        deobfuscator_instruction_traces.append({
            "method": method_label(method),
            "instructions": events,
            "truncated": len(events) >= 300,
        })

    native_bridge_instruction_traces = []
    native_trace_targets = {
        ("Lc/pr;", "<init>"),
        ("Lc/rr;", "b"),
        ("Lc/rr;", "a"),
        ("Lc/rr;", "c"),
        ("Lc/mr;", "b"),
        ("Lc/w9;", "b"),
        ("Lc/am;", "invoke"),
        ("Lc/cg;", "invoke"),
        ("Lc/jo;", "b"),
        ("Lc/iz;", "l"),
        ("Lc/zn;", "materializeRuntimeAudio"),
        ("Lc/zn;", "executeRuntimeRequest"),
        ("Lc/zn;", "registerHook"),
    }
    native_trace_owners = {
        "Lc/pr;", "Lc/nr;", "Lc/qr;", "Lc/ly;", "Lc/tm;",
        "Lc/g1;", "Lc/or;", "Lc/wp;", "Lc/lc;", "Lc/lr;",
    }
    for method, row in defined.items():
        if (method[0], method[1]) not in native_trace_targets and method[0] not in native_trace_owners:
            continue
        events = []
        for pc, op, words in instructions(dex, row["code_off"]):
            event = {"pc": pc, "opcode": f"0x{op:02x}", "words": words}
            if 0x16 <= op <= 0x19:
                value = const_literal(op, words)
                event["long_literal"] = value
                if value in decoded_by_id:
                    event["decoded_string"] = safe_deobfuscated_string(decoded_by_id[value])
            elif op in (0x12, 0x13, 0x14, 0x15):
                event["literal"] = const_literal(op, words)
            elif op == 0x1a:
                event["string"] = safe_deobfuscated_string(dex.string(words[1]))
            elif op == 0x1b:
                event["string"] = safe_deobfuscated_string(dex.string(words[1] | (words[2] << 16)))
            elif op in INVOKE_OPS:
                event["invoke"] = method_label(dex.method(words[1]))
            elif op in FIELD_OPS:
                ref = field_ref(dex, words[1])
                event["field"] = f"{ref[0]}->{ref[1]}:{ref[2]}"
            elif op in TYPE_OPS:
                event["type"] = dex.descriptor(words[1])
            events.append(event)
            if len(events) >= 600:
                break
        native_bridge_instruction_traces.append({
            "method": method_label(method),
            "instructions": events,
            "truncated": len(events) >= 600,
        })

    reachable_families = sorted({
        family for callee in reachable_calls
        if (family := method_family(callee)) is not None
    })
    reachable_owner_methods = sorted({
        method_label(callee) for callee in reachable_calls
        if method_family(callee) in {"xposed", "audio", "yandex_or_module",
                                     "reflection", "network", "crypto"}
    })
    reachable_text = " ".join(reachable_strings + decoded_strings_raw).lower()
    reachable_reflection = "reflection" in reachable_families
    reachable_audio = "audio" in reachable_families
    reachable_xposed = "xposed" in reachable_families
    yandex_targets = [
        value for value in sorted(set(all_strings + reachable_strings + reachable_types + decoded_strings_raw))
        if "/yandex/" in value.lower() or "com/yandex/" in value.lower()
    ][:200]
    audio_refs = [
        value for value in reachable_owner_methods
        if any(term in value.lower() for term in (
            "media3", "exoplayer", "mediasource", "datasource",
            "mediaitem", "dataspec", "audiotrack", "mediacodec",
            "mediaextractor", "mediaplayer"
        ))
    ][:120]
    source_boundary_markers = (
        "androidx/media3/common/mediaitem",
        "androidx/media3/exoplayer/source/mediasource",
        "androidx/media3/datasource/",
        "google/android/exoplayer2/source/mediasource",
        "google/android/exoplayer2/upstream/datasource",
        "google/android/exoplayer2/mediaitem",
    )
    source_boundary_refs = [
        value for value in audio_refs
        if any(term in value.lower() for term in source_boundary_markers)
    ]
    all_audio_refs = families["audio"]
    all_source_boundary_refs = [
        value for value in all_audio_refs
        if any(term in value.lower() for term in source_boundary_markers)
    ]
    decoder_refs_all = [
        value for value in all_audio_refs
        if any(term in value.lower() for term in (
            "audiotrack", "mediacodec", "mediaextractor", "mediaplayer"
        ))
    ]
    media_session_refs_all = [
        value for value in all_audio_refs
        if "android/media/session/" in value.lower()
        or "android/media/mediacontroller" in value.lower()
    ]
    player_control = any(
        term in value.lower() for value in reachable_owner_methods
        for term in ("seekto", "pause", "play", "setmediaitem", "setmediasource",
                     "getcurrentmediaitem", "prepare")
    ) or any(term in reachable_text for term in ("seek", "pause", "next", "previous"))

    complete = not body_errors and all(row["complete"] for row in defined.values())
    return {
        "dex_name": dex_name,
        "dex_bytes": len(dex_bytes),
        "class_count": dex.class_count,
        "method_reference_count": dex.method_count,
        "string_count": dex.string_count,
        "defined_code_method_count": len(defined),
        "method_body_scan_complete": complete,
        "method_body_scan_errors": body_errors[:40],
        "entrypoint_classes": sorted(entry_classes),
        "entrypoint_method_count": len(entry_methods),
        "entrypoint_call_reachable_method_count": len(reachable),
        "entrypoint_call_graph_capped": bool(queue),
        "reachable_method_scan_complete": all(row["complete"] for row in reachable.values()),
        "api_reference_families_all_dex": families,
        "api_reference_families_entry_reachable": reachable_families,
        "entry_reachable_method_summaries": method_summaries,
        "core_api_defined_classes": core_api_classes,
        "core_api_method_references": core_api_method_refs,
        "core_api_contract_strings": core_api_contract_strings,
        "core_api_implementors": core_api_implementors,
        "focus_method_summaries": focus_method_summaries,
        "hooker_method_summaries": hooker_method_summaries,
        "invocation_handler_method_summaries": invocation_handler_method_summaries,
        "native_bridge_class_profiles": native_bridge_class_profiles,
        "native_bridge_method_summaries": native_bridge_method_summaries,
        "native_bridge_instruction_traces": native_bridge_instruction_traces,
        "core_loader_method_summaries": core_loader_method_summaries,
        "deobfuscator_method_summaries": deobfuscator_methods,
        "loader_method_summaries": loader_method_summaries,
        "deobfuscator_instruction_traces": deobfuscator_instruction_traces,
        "hook_registration_method_count": len(hook_registration_methods),
        "hook_registration_method_summaries": hook_registration_summaries,
        "hook_delegate_caller_count": len(hook_delegate_callers),
        "hook_delegate_caller_summaries": hook_delegate_summaries,
        "proxy_factory_method_count": len(proxy_factory_methods),
        "proxy_factory_method_summaries": proxy_factory_summaries,
        "xposed_related_classes": xposed_classes,
        "xposed_hooker_classes": hooker_classes,
        "invocation_handler_classes": invocation_handler_classes,
        "callback_type_profiles": callback_type_profiles,
        "yandex_or_obfuscated_target_candidates": yandex_targets,
        "audio_pipeline_method_references": audio_refs,
        "source_boundary_method_references": source_boundary_refs,
        "audio_api_references_all_dex": all_audio_refs,
        "source_boundary_references_all_dex": all_source_boundary_refs,
        "decoder_api_references_all_dex": decoder_refs_all,
        "media_session_api_references_all_dex": media_session_refs_all,
        "player_control_candidate_found": player_control,
        "network_domains": all_domains,
        "interesting_strings": relevant_strings,
        "lsparanoid_chunk_count": decoded_chunk_count,
        "lsparanoid_decoded_string_count": len(decoded_strings_raw),
        "lsparanoid_decoded_strings": decoded_strings,
        "reflection_reachable": reachable_reflection,
        "xposed_reachable": reachable_xposed,
        "audio_api_reachable": reachable_audio,
        "network_api_reachable": "network" in reachable_families,
        "crypto_api_reachable": "crypto" in reachable_families,
        "identity_marker_reachable": any(
            term in reachable_text for term in (
                "trackid", "track_id", "albumid", "album_id",
                "edition", "generation", "duration", "bitrate", "quality"
            )
        ),
        "update_marker_reachable": any(
            term in reachable_text for term in (
                "update", "version", "release", "feed", "ed25519"
            )
        ),
        "dynamic_loader_reachable": any(
            "dexclassloader" in value.lower()
            or "pathclassloader" in value.lower()
            for value in reachable_owner_methods
        ),
    }


def hypothesis(status: str, point: str, evidence: str, next_step: str) -> dict:
    if status not in {"PASS", "FAIL", "UNKNOWN"}:
        raise ValueError("INVALID_HYPOTHESIS_STATUS")
    return {"status": status, "point": point, "evidence": evidence, "next": next_step}


def build_matrix(metadata: dict, dex_reports: list[dict], module_files: list[str]) -> list[dict]:
    complete = bool(dex_reports) and all(row["method_body_scan_complete"] for row in dex_reports)
    reachable_xposed = any(row["xposed_reachable"] for row in dex_reports)
    reachable_audio = any(row["audio_api_reachable"] for row in dex_reports)
    reachable_network = any(row["network_api_reachable"] for row in dex_reports)
    reachable_identity = any(row["identity_marker_reachable"] for row in dex_reports)
    reachable_update = any(row["update_marker_reachable"] for row in dex_reports)
    reachable_crypto = any(row["crypto_api_reachable"] for row in dex_reports)
    reachable_reflection = any(row["reflection_reachable"] for row in dex_reports)
    has_scope = bool(metadata.get("scope"))
    has_entrypoint = bool(metadata.get("entrypoints"))
    has_audio_boundary = any(row["source_boundary_method_references"] for row in dex_reports)
    has_player_control = any(row["player_control_candidate_found"] for row in dex_reports)
    has_yandex_targets = any(row["yandex_or_obfuscated_target_candidates"] for row in dex_reports)
    has_domains = any(row["network_domains"] for row in dex_reports)
    has_dynamic_loader = any(row["dynamic_loader_reachable"] for row in dex_reports)
    has_native = any(name.endswith(".so") for name in module_files)
    has_assets = any(name.lower().startswith(("assets/", "canvas/")) for name in module_files)

    def found(value: bool) -> str:
        return "PASS" if value else ("FAIL" if complete else "UNKNOWN")

    return [
        {"id": "M01", "group": "ENTRY", **hypothesis(
            "PASS" if has_entrypoint else found(False),
            "LibXposed Java entrypoint declared",
            f"entrypoints={metadata.get('entrypoints', [])}",
            "Trace the declared entry class and lifecycle callbacks",
        )},
        {"id": "M02", "group": "ENTRY", **hypothesis(
            "PASS" if has_scope else found(False),
            "Module package scope declared",
            f"scope={metadata.get('scope', [])}",
            "Keep scope isolated; do not transplant loader or signer configuration",
        )},
        {"id": "M03", "group": "HOOK", **hypothesis(
            found(reachable_xposed),
            "Entry-reachable code calls LibXposed/Xposed hook APIs",
            f"entry_reachable_xposed={reachable_xposed}",
            "Map each registration call to its callback class/method",
        )},
        {"id": "M04", "group": "HOOK", **hypothesis(
            "PASS" if has_yandex_targets else ("UNKNOWN" if reachable_reflection else found(False)),
            "Reflection resolves Yandex or obfuscated host targets",
            f"reflection={reachable_reflection}; target_candidates={has_yandex_targets}; reflective/obfuscated target names may not appear as direct strings",
            "Resolve candidate class/method strings against the exact embedded host version",
        )},
        {"id": "M05", "group": "PLAYER", **hypothesis(
            "PASS" if reachable_audio else ("UNKNOWN" if reachable_reflection else found(False)),
            "Entry-reachable code references native player/audio APIs",
            f"audio_api_reachable={reachable_audio}",
            "Identify whether the target is Player, MediaItem, MediaSource, DataSource, or decoder",
        )},
        {"id": "M06", "group": "SOURCE", **hypothesis(
            "PASS" if any(r["source_boundary_references_all_dex"] for r in dex_reports) else ("UNKNOWN" if reachable_reflection else found(False)),
            "MediaItem/MediaSource/DataSource/DataSpec boundary is referenced",
            f"source_boundary_refs={sum(len(r['source_boundary_method_references']) for r in dex_reports)}",
            "Trace the exact source object and its pre-prepare handoff",
        )},
        {"id": "M07", "group": "DECODER", **hypothesis(
            "PASS" if any(r["decoder_api_references_all_dex"] for r in dex_reports)
            else ("UNKNOWN" if reachable_reflection else found(False)),
            "Direct decoder/AudioTrack/MediaCodec APIs are referenced",
            "Counts are from entry-reachable method references only",
            "Distinguish source selection from forbidden late PCM/AudioTrack mixing",
        )},
        {"id": "M08", "group": "PLAYER", **hypothesis(
            "PASS" if has_player_control else ("UNKNOWN" if reachable_reflection else found(False)),
            "Player lifecycle controls include pause/seek/Next/prepare candidates",
            f"player_control_candidate={has_player_control}",
            "Map callbacks to the same player and selected-item generation",
        )},
        {"id": "M09", "group": "IDENTITY", **hypothesis(
            "PASS" if reachable_identity else ("UNKNOWN" if reachable_reflection else found(False)),
            "Track/Album/edition/generation identity markers are reachable",
            f"identity_marker_reachable={reachable_identity}",
            "Require exact identity and fail-open to the original source",
        )},
        {"id": "M10", "group": "NETWORK", **hypothesis(
            "PASS" if reachable_network and has_domains else ("UNKNOWN" if reachable_network else found(False)),
            "Entry-reachable network code and remote hostnames are present",
            f"network_api_reachable={reachable_network}; hostnames_present={has_domains}",
            "Separate update traffic from audio/source resolution traffic",
        )},
        {"id": "M11", "group": "UPDATE", **hypothesis(
            "PASS" if reachable_update and reachable_crypto and has_domains else ("UNKNOWN" if reachable_crypto or reachable_network else found(False)),
            "Remote update/feed and cryptographic verification path",
            f"update_markers={reachable_update}; crypto_api={reachable_crypto}; hostnames_present={has_domains}",
            "Verify signature-check call order and pinned public-key provenance",
        )},
        {"id": "M12", "group": "LOADER", **hypothesis(
            "PASS" if has_dynamic_loader else ("UNKNOWN" if reachable_reflection else found(False)),
            "Module dynamically loads additional DEX/code",
            f"dynamic_loader_reachable={has_dynamic_loader}",
            "If present, identify loaded code source and integrity gate",
        )},
        {"id": "M13", "group": "STRINGS", **hypothesis(
            "PASS" if any(row["lsparanoid_decoded_string_count"] > 0 for row in dex_reports) else "UNKNOWN",
            "LSParanoid encrypted string table is decoded",
            f"chunks={sum(row['lsparanoid_chunk_count'] for row in dex_reports)}; decoded={sum(row['lsparanoid_decoded_string_count'] for row in dex_reports)}",
            "Use recovered class/method names to resolve the actual Yandex hook targets",
        )},
        {"id": "M14", "group": "ORDER", **hypothesis(
            "UNKNOWN",
            "Source replacement occurs before native decoder prepare",
            "Static DEX cannot prove runtime ordering or the active selected item",
            "Correlate callback order with the exact native prepare event in an isolated runtime",
        )},
        {"id": "M15", "group": "RUNTIME", **hypothesis(
            "UNKNOWN",
            "Competitor actually plays substituted audio with native pause/seek/Next",
            "The existing 75-second test measured process/Activity stability only; no audio was played",
            "Only a controlled acoustic test can promote this to PASS",
        )},
        {"id": "M16", "group": "HOOK", **hypothesis(
            "PASS" if any(row["hook_registration_method_count"] > 0 for row in dex_reports) else found(False),
            "Module registers Xposed hooks against reflected Executable objects",
            f"hook_registration_methods={sum(row['hook_registration_method_count'] for row in dex_reports)}",
            "Trace the exact Executable argument and associated callback adapter",
        )},
        {"id": "M17", "group": "HOOK", **hypothesis(
            "PASS" if any(row["proxy_factory_method_count"] > 0 for row in dex_reports) else found(False),
            "Module creates dynamic Java Proxy callback adapters",
            f"proxy_factory_methods={sum(row['proxy_factory_method_count'] for row in dex_reports)}",
            "Identify InvocationHandler classes and callback dispatch methods",
        )},
        {"id": "M18", "group": "LIFECYCLE", **hypothesis(
            "PASS" if any(any("onPackageReady" in m["method"] for m in row["entry_reachable_method_summaries"]) for row in dex_reports) else "UNKNOWN",
            "Module has a package-ready lifecycle callback",
            "The declared MainHook implements the LibXposed package-ready callback",
            "Trace package and class-loader gating without touching user credentials",
        )},
        {"id": "M19", "group": "INTEGRITY", **hypothesis(
            "PASS" if any(any("Signature;->verify" in x for x in row["api_reference_families_all_dex"]["crypto"]) for row in dex_reports) else "UNKNOWN",
            "Module includes a cryptographic signature-verification path",
            "A Signature.verify call exists; signed payload purpose is not yet established",
            "Trace verifier inputs and identify whether this protects updates or host integrity",
        )},
        {"id": "M20", "group": "CORE", **hypothesis(
            "PASS" if any("CoreAudioMaterializationV4" in value or "ProtectedCoreEntrypointV5" in value for row in dex_reports for value in row["core_api_contract_strings"]) else "UNKNOWN",
            "Versioned protected-core contract exposes runtime audio materialization",
            "CoreAudioMaterializationV4 and ProtectedCoreHostV4.materializeRuntimeAudio are present in the module API",
            "Find the protected-core implementation and trace the opaque cache handle into the Yandex source hook",
        )},
    ]


def audit(apk_path: Path) -> dict:
    if not apk_path.is_file():
        raise ValueError("OUTER_APK_MISSING")
    if apk_path.stat().st_size != EXPECTED_OUTER_BYTES or apk_path.stat().st_size > MAX_OUTER_BYTES:
        raise ValueError("OUTER_APK_SIZE_MISMATCH")
    outer_bytes = apk_path.read_bytes()
    outer_sha = sha256(outer_bytes)
    if outer_sha != EXPECTED_OUTER_SHA256:
        raise ValueError("OUTER_APK_SHA256_MISMATCH")

    with zipfile.ZipFile(io.BytesIO(outer_bytes)) as outer:
        if outer.testzip() is not None:
            raise ValueError("OUTER_APK_ZIP_CORRUPT")
        if MODULE_PATH not in outer.namelist():
            raise ValueError("EMBEDDED_MODULE_NOT_FOUND")
        module_bytes = outer.read(MODULE_PATH)
    if len(module_bytes) > MAX_MODULE_BYTES:
        raise ValueError("MODULE_APK_SIZE_LIMIT")
    module_sha = sha256(module_bytes)

    with zipfile.ZipFile(io.BytesIO(module_bytes)) as module:
        if module.testzip() is not None:
            raise ValueError("MODULE_APK_ZIP_CORRUPT")
        names = sorted(module.namelist())
        dex_names = sorted(name for name in names if re.fullmatch(r"classes[0-9]*\.dex", name))
        if not 1 <= len(dex_names) <= MAX_DEX_COUNT:
            raise ValueError("MODULE_DEX_COUNT_OUT_OF_RANGE")
        metadata = read_metadata(module)
        dex_reports = [
            analyze_dex(module.read(name), name, metadata["entrypoints"])
            for name in dex_names
        ]
        matrix = build_matrix(metadata, dex_reports, names)

    result = {
        "verdict": "CHROMASYNC_MODULE_STATIC_AUDIT_COMPLETE",
        "outer_artifact": {
            "bytes": len(outer_bytes),
            "sha256": outer_sha,
            "module_path": MODULE_PATH,
            "module_bytes": len(module_bytes),
            "module_sha256": module_sha,
        },
        "module_metadata": {
            "metadata_files": metadata["metadata_files"],
            "properties": metadata["properties"],
            "host_properties": metadata["host_properties"],
            "entrypoints": metadata["entrypoints"],
            "scope": metadata["scope"],
            "module_zip_entry_count": len(names),
            "module_zip_entries": names,
        },
        "dex_reports": dex_reports,
        "hypothesis_matrix": matrix,
        "limits": {
            "read_only": True,
            "third_party_binary_modified": False,
            "third_party_binary_exported": False,
            "module_code_copied_to_repository": False,
            "module_installed_or_executed": False,
            "user_account_or_credentials_accessed": False,
            "audio_or_network_runtime_tested": False,
            "raw_urls_or_secret_like_strings_logged": False,
        },
    }
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a", encoding="utf-8") as out:
            out.write("\n### ChromaSync MyWave module — static hypothesis matrix\n\n")
            out.write("| ID | Group | Status | Point | Evidence | Next |\n|---|---|---|---|---|---|\n")
            for row in matrix:
                out.write(
                    f"| {row['id']} | {row['group']} | {row['status']} | {row['point']} | "
                    f"{row['evidence']} | {row['next']} |\n"
                )
            out.write("\n### Entry-reachable API families\n\n")
            for dex_row in dex_reports:
                out.write(
                    f"- {dex_row['dex_name']}: "
                    f"{', '.join(dex_row['api_reference_families_entry_reachable']) or 'none identified'}\n"
                )
            out.write("\nNo binary, raw URL, account data, or audio was exported.\n")
    return result


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    args = parser.parse_args()
    try:
        report = audit(args.apk)
        print(json.dumps(report, sort_keys=True))
        return 0
    except (OSError, ValueError, zipfile.BadZipFile, DexError) as error:
        print(json.dumps({
            "verdict": "CHROMASYNC_MODULE_STATIC_AUDIT_FAILED",
            "reason": str(error) if isinstance(error, ValueError) else type(error).__name__,
            "third_party_binary_modified": False,
            "third_party_binary_exported": False,
        }, sort_keys=True))
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
