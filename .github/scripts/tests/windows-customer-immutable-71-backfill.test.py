#!/usr/bin/env python3
"""W230: test customer immutable staging on isolated mock data, no production."""
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import tempfile
import types
from unittest.mock import patch

SRC = Path(".github/scripts/windows-customer-immutable-71-backfill.py")
spec = importlib.util.spec_from_file_location("customer71", SRC)
stage = importlib.util.module_from_spec(spec)
spec.loader.exec_module(stage)

with tempfile.TemporaryDirectory() as td:
    root = Path(td)
    customer = root / "public"
    signed = root / "signed"
    (customer / "versions").mkdir(parents=True)
    (signed / "0.24.70").mkdir(parents=True)
    (signed / "0.24.71").mkdir(parents=True)
    (customer / ".publish.lock").touch()
    old_manifest = b"old-public-signed-70"
    old_signature = b"old-public-p256-signature-70"
    receipt = json.dumps({
        "version": "0.24.70", "sequence": 17, "sha256": stage.FLOOR_SHA,
        "https_verified": True
    }).encode()
    for path, data in [
        (customer / "latest.json", old_manifest),
        (customer / "latest.json.sig", old_signature),
        (customer / "accepted.json", receipt),
        (signed / "0.24.70/manifest.json", old_manifest),
        (signed / "0.24.70/manifest.json.sig", old_signature),
        (signed / "0.24.71/manifest.json", b"signed-71"),
        (signed / "0.24.71/manifest.json.sig", b"sig-71"),
        (signed / "0.24.71/CELIKOM-Windows-0.24.71.exe", b"synthetic-image-71"),
    ]:
        path.write_bytes(data)
    expected_exe_sha = stage.hash_file(signed / "0.24.71/CELIKOM-Windows-0.24.71.exe")
    stage.CUSTOMER = customer
    stage.SIGNED = signed
    stage.EXE_SHA = expected_exe_sha
    approval = {"version": "0.24.70", "sequence": 17,
                "sha256": stage.FLOOR_SHA, "owner_accepted": True}

    class MockVerifiedConsumer:
        def secure_directory(self, path):
            assert path.is_dir() and not path.is_symlink()
        def approved(self):
            return approval.copy()
        def regular(self, path, size):
            assert path.is_file() and not path.is_symlink()
            data = path.read_bytes()
            assert 0 < len(data) <= size
            return data
        def verify_signed(self, version, expected):
            assert expected["version"] == version
            assert expected["sequence"] == (17 if version == "0.24.70" else 18)
            if version == "0.24.70":
                return {}
            return {name: (signed / version / name).read_bytes() if not name.endswith(".exe") else None
                    for name in ("manifest.json", "manifest.json.sig", "CELIKOM-Windows-0.24.71.exe")}
        def atomic_immutable_copy(self, source, dest, expected_hash, size):
            if dest.exists():
                assert not dest.is_symlink()
                assert stage.hash_file(dest) == expected_hash
                return
            data = source.read_bytes()
            assert len(data) == size and hashlib.sha256(data).hexdigest() == expected_hash
            dest.write_bytes(data)
            dest.chmod(0o644)

    mock = MockVerifiedConsumer()
    with patch.object(stage, "verified_customer_consumer", lambda: mock):
        stage.stage_immutable(root_uid=os.getuid())
        stage.stage_immutable(root_uid=os.getuid())  # idempotent
        target = customer / "versions/0.24.71"
        assert set(p.name for p in target.iterdir()) == {
            "manifest.json", "manifest.json.sig", "CELIKOM-Windows-0.24.71.exe"
        }
        assert all((customer / name).read_bytes() == value for name, value in [
            ("latest.json", old_manifest), ("latest.json.sig", old_signature), ("accepted.json", receipt)])
        (target / "manifest.json").write_bytes(b"evil")
        try:
            stage.stage_immutable(root_uid=os.getuid())
            raise AssertionError("IMMUTABLE_OVERWRITE_NOT_REFUSED")
        except AssertionError as exc:
            assert "IMMUTABLE_OVERWRITE_NOT_REFUSED" not in str(exc)
        (target / "manifest.json").write_bytes(b"signed-71")
        (customer / "latest.json").write_bytes(b"wrong-latest")
        try:
            stage.stage_immutable(root_uid=os.getuid())
            raise AssertionError("PUBLIC_FLOOR_CHANGE_NOT_REFUSED")
        except RuntimeError as exc:
            assert "PUBLIC_LATEST_NOT_SIGNED_70" in str(exc)

print("W230_WINDOWS_CUSTOMER_71_IMMUTABLE_COPY_TEST_PASS")
