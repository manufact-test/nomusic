"""A1-496: additive, strictly isolated OS APK install permission on OWN outer clone only."""
from xml.etree import ElementTree as ET
ANDROID = "{http://schemas.android.com/apk/res/android}"
PACKAGE = "pro.celikom.yandex.nativeclonelab"
PERMISSION = "android.permission.REQUEST_INSTALL_PACKAGES"

class UnsafeUpdateManifest(ValueError):
    pass

def add_update_install_permission(xml: bytes, *, base_split: bool) -> bytes:
    if not base_split or not isinstance(xml, bytes) or len(xml)>4_000_000:
        raise UnsafeUpdateManifest("EXPECTED_OWN_BASE_SPLIT")
    try:
        root=ET.fromstring(xml)
    except ET.ParseError as exc:
        raise UnsafeUpdateManifest("MANIFEST_NOT_XML") from exc
    if root.tag!="manifest" or root.get("package")!=PACKAGE:
        raise UnsafeUpdateManifest("EXPECTED_OWN_CLONE")
    applications=root.findall("application")
    if len(applications)!=1:
        raise UnsafeUpdateManifest("EXPECTED_ONE_APPLICATION")
    entries=[entry for entry in root if entry.tag=="uses-permission"
             and entry.get(ANDROID+"name")==PERMISSION]
    if entries:
        raise UnsafeUpdateManifest("DUPLICATE_INSTALL_PERMISSION")
    permission=ET.Element("uses-permission",{ANDROID+"name":PERMISSION})
    root.insert(list(root).index(applications[0]),permission)
    ET.register_namespace("android","http://schemas.android.com/apk/res/android")
    output=ET.tostring(root,encoding="utf-8",xml_declaration=True)
    parsed=ET.fromstring(output)
    if len(parsed.findall("uses-permission"))!=len(root.findall("uses-permission")) or (
        len([p for p in parsed.findall("uses-permission")
             if p.get(ANDROID+"name")==PERMISSION])!=1):
        raise UnsafeUpdateManifest("UPDATE_PERMISSION_VERIFY_FAILED")
    return output
