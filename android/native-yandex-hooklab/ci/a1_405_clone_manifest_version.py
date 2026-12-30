"""Exact, fail-closed AndroidManifest version update for the OWN clone only.

Does not touch the publisher-signed source or any nested LSPatch origin APK.
Only Android namespace versionCode is changed, with all other XML attributes
and elements preserved.
"""
from __future__ import annotations

import re
import xml.etree.ElementTree as ET

_ANDROID_URI = "http://schemas.android.com/apk/res/android"
_VERSION_ATTR = "{"+_ANDROID_URI+"}versionCode"


class CloneVersionMismatch(ValueError):
    """Finite error; never contains vendor binary, raw identifiers or secrets."""


def bump_owned_clone_manifest_version(xml_data: bytes, source_code: str,
                                      target_code: str, clone_package: str) -> bytes:
    if not isinstance(xml_data, bytes) or not xml_data:
        raise CloneVersionMismatch("CLONE_VERSION_MANIFEST_UNAVAILABLE")
    if any(not isinstance(value, str) or re.fullmatch(r"[1-9][0-9]{0,9}", value) is None
           for value in (source_code, target_code)):
        raise CloneVersionMismatch("CLONE_VERSION_CODE_INVALID")
    if int(target_code) < int(source_code):
        raise CloneVersionMismatch("CLONE_VERSION_DOWNGRADE_FORBIDDEN")
    if not isinstance(clone_package, str) or not clone_package.startswith("pro.celikom."):
        raise CloneVersionMismatch("CLONE_VERSION_TARGET_PACKAGE_UNEXPECTED")
    try:
        root = ET.fromstring(xml_data)
    except ET.ParseError as exc:
        raise CloneVersionMismatch("CLONE_VERSION_XML_INVALID") from exc
    if root.tag != "manifest" or root.get("package") != clone_package:
        raise CloneVersionMismatch("CLONE_VERSION_NOT_OWN_PACKAGE")
    old_text = root.get(_VERSION_ATTR)
    if old_text is None:
        raise CloneVersionMismatch("CLONE_VERSION_SOURCE_MISSING")
    try:
        old_numeric = (int(old_text, 16) if re.fullmatch(r"0[xX][0-9a-fA-F]+", old_text)
                       else int(old_text, 10) if re.fullmatch(r"[0-9]+", old_text)
                       else -1)
    except ValueError:
        old_numeric = -1
    if old_numeric != int(source_code):
        raise CloneVersionMismatch("CLONE_VERSION_SOURCE_DRIFT")
    root.set(_VERSION_ATTR, target_code)
    ET.register_namespace("android", _ANDROID_URI)
    return ET.tostring(root, encoding="utf-8", xml_declaration=True)
