#!/usr/bin/env python3
"""Root-only: expose EXACT signed owner 0.24.71 immutable bytes in the
customer-visible version tree. NEVER change approved/latest/current.
"""
import fcntl
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import stat

CUSTOMER = Path("/srv/celikom-releases/public/windows-customer-stable")
SIGNED = Path("/srv/celikom-releases/windows/stable/versions")
CONSUMER = Path("/usr/local/lib/celikom-windows-intake/customer-stable-consumer.py")
CONSUMER_BLOB = "e705c71c94b02727c7eb81de791b061075306b6b"
VERSION = "0.24.71"
SEQUENCE = 18
EXE_SHA = "9fe40856d0ab6c2fc29edce10902d8d2b34152e039012f2b09be05eca65c8a7d"
FLOOR_VERSION = "0.24.70"
FLOOR_SEQUENCE = 17
FLOOR_SHA = "31ce83943318f64bda2c4e416c244856fd0c4aefbda00bd0e3248452b3822690"

def require(ok, code):
    if not ok:
        raise RuntimeError("WIN_71_CUSTOMER_IMMUTABLE_" + code)

def hash_file(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()

def verified_customer_consumer():
    s = CONSUMER.lstat()
    require(stat.S_ISREG(s.st_mode) and s.st_uid == 0 and not s.st_mode & 0o022,
            "UNTRUSTED_CONSUMER")
    raw = CONSUMER.read_bytes()
    blob = hashlib.sha1(b"blob " + str(len(raw)).encode() + b"\0" + raw).hexdigest()
    require(blob == CONSUMER_BLOB, "CHANGED_CONSUMER")
    spec = importlib.util.spec_from_file_location("celikom_trusted_customer", CONSUMER)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    require(module.CUSTOMER == CUSTOMER and module.SIGNED_ROOT == SIGNED,
            "CUSTOMER_PATH_CHANGED")
    return module

def stage_immutable(root_uid=0):
    require(os.geteuid() == root_uid, "ROOT_ONLY")
    consumer = verified_customer_consumer()
    consumer.secure_directory(CUSTOMER)
    consumer.secure_directory(CUSTOMER / "versions")
    consumer.secure_directory(SIGNED / VERSION)

    lock = os.open(CUSTOMER / ".publish.lock",
                   os.O_RDWR | os.O_CREAT | os.O_NOFOLLOW, 0o600)
    try:
        s = os.fstat(lock)
        require(stat.S_ISREG(s.st_mode) and s.st_uid == root_uid and not s.st_mode & 0o022,
                "UNSAFE_LOCK")
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        approval = consumer.approved()
        require(approval == {"version": FLOOR_VERSION, "sequence": FLOOR_SEQUENCE,
                            "sha256": FLOOR_SHA, "owner_accepted": True},
                "PUBLIC_APPROVAL_NOT_70")
        # Compare customer public signed metadata against the independently
        # verified 70 signed root; never infer public floor from a JSON field.
        consumer.verify_signed(FLOOR_VERSION, approval)
        floor_manifest = consumer.regular(SIGNED / FLOOR_VERSION / "manifest.json", 16384)
        floor_sig = consumer.regular(SIGNED / FLOOR_VERSION / "manifest.json.sig", 80)
        latest = CUSTOMER / "latest.json"
        latest_sig = CUSTOMER / "latest.json.sig"
        accepted = CUSTOMER / "accepted.json"
        first = {p: consumer.regular(p, 16384) for p in (latest, latest_sig, accepted)}
        require(first[latest] == floor_manifest and first[latest_sig] == floor_sig,
                "PUBLIC_LATEST_NOT_SIGNED_70")
        receipt = json.loads(first[accepted])
        require(receipt.get("version") == FLOOR_VERSION and
                receipt.get("sequence") == FLOOR_SEQUENCE and
                receipt.get("sha256") == FLOOR_SHA and receipt.get("https_verified") is True,
                "PUBLIC_RECEIPT_NOT_70")
        # Verification calls pinned P-256 public key, hash, expiry and exact
        # original 71 package; does not approve or publish this version.
        expected = {"version": VERSION, "sequence": SEQUENCE,
                    "sha256": EXE_SHA, "owner_accepted": True}
        signed_files = consumer.verify_signed(VERSION, expected)
        names = {"manifest.json", "manifest.json.sig", "CELIKOM-Windows-0.24.71.exe"}
        require(set(signed_files) == names, "UNEXPECTED_VERIFIED_FILES")
        dest = CUSTOMER / "versions" / VERSION
        if dest.exists() or dest.is_symlink():
            consumer.secure_directory(dest)
            require(set(os.listdir(dest)).issubset(names), "UNEXPECTED_DESTINATION_FILES")
        else:
            dest.mkdir(mode=0o755)
            os.chmod(dest, 0o755)  # root's umask=0077 must not hide files from nginx
            consumer.secure_directory(dest)

        for name in sorted(names):
            src = SIGNED / VERSION / name
            source_stat = src.lstat()
            require(stat.S_ISREG(source_stat.st_mode) and source_stat.st_uid == root_uid and
                    not source_stat.st_mode & 0o022, "UNSAFE_SIGNED_SOURCE")
            expected_sha = EXE_SHA if name.endswith(".exe") else hashlib.sha256(signed_files[name]).hexdigest()
            require(hash_file(src) == expected_sha, "SOURCE_HASH_CHANGED")
            consumer.atomic_immutable_copy(src, dest / name, expected_sha, source_stat.st_size)
            require(hash_file(dest / name) == expected_sha, "CUSTOMER_HASH_MISMATCH")

        require(set(os.listdir(dest)) == names, "INCOMPLETE_VERSION")
        require(all(consumer.regular(p, 16384) == old for p, old in first.items()),
                "PUBLIC_LATEST_OR_RECEIPT_CHANGED")
        require(consumer.approved() == approval, "PUBLIC_APPROVAL_CHANGED")
        print("WIN_71_CUSTOMER_IMMUTABLE_READY_UNCHANGED_PUBLIC_70", VERSION, SEQUENCE, EXE_SHA)
    finally:
        os.close(lock)

if __name__ == "__main__":
    stage_immutable()
