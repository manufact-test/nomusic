"""A1-463 — fail-closed additive manifest patch of OWN outer clone only.

This function does not modify signed publisher XAPK, Yandex dex, audio hooks,
account data or golden builder. Requires explicit later opt-in integration.
"""
from __future__ import annotations
from xml.etree import ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
PKG = "pro.celikom.yandex.nativeclonelab"
# The LSPatch-origin ClassLoader cannot see extra host DEX classes.
# Android framework Activity is bootclasspath-visible; own module hook handles it.
ACTIVITY = "android.app.Activity"
PROCESS = ":celikom_restart"


class UnsafeManifest(ValueError):
    pass


def append_restart_activity(xml: bytes, *, base_split: bool) -> bytes:
    if not base_split or not isinstance(xml, bytes) or len(xml) > 4_000_000:
        raise UnsafeManifest("EXPECTED_BASE_CLONE_XML")
    try:
        root = ET.fromstring(xml)
    except ET.ParseError as exc:
        raise UnsafeManifest("NOT_XML") from exc
    if root.tag != "manifest" or root.get("package") != PKG:
        raise UnsafeManifest("NOT_OWN_CLONE")
    apps = root.findall("application")
    if len(apps) != 1:
        raise UnsafeManifest("APPLICATION_COUNT_UNEXPECTED")
    app = apps[0]
    for node in list(app):
        if node.get(ANDROID + "name") == ACTIVITY:
            raise UnsafeManifest("RESTART_COMPONENT_ALREADY_DECLARED")
        if node.get(ANDROID + "process") == PROCESS:
            raise UnsafeManifest("RESTART_PROCESS_COLLISION")
    ET.SubElement(app, "activity", {
        ANDROID + "name": ACTIVITY,
        ANDROID + "process": PROCESS,
        ANDROID + "exported": "false",
        ANDROID + "theme": "@android:style/Theme.Material.Light.NoActionBar",
    })
    ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
    result = ET.tostring(root, encoding="utf-8", xml_declaration=True)
    after_app = ET.fromstring(result).find("application")
    if after_app is None or len(after_app) != len(app) or after_app[-1].tag != "activity":
        raise UnsafeManifest("ADDITIVE_VERIFICATION_FAILED")
    return result
