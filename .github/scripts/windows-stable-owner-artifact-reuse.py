#!/usr/bin/env python3
"""Verify the exact prior signed owner artifacts, without a signing secret."""
import base64
import hashlib
import os
from pathlib import Path
import runpy
import tempfile

def main():
    mod = runpy.run_path(str(Path(__file__).with_name("windows-stable-private-import.py")))
    root = Path(os.environ["RUNNER_TEMP"])
    stable = root / "celikom-stable-ready"
    bundle = root / "CELIKOM-Windows-P256-transfer.zip"
    version = os.environ["RELEASE_VERSION"]
    sequence = int(os.environ["RELEASE_SEQUENCE"])
    pin = stable / "manifest-public-key.der"
    mod["bounded_file"](pin, 64, 256)
    key = pin.read_bytes()
    if hashlib.sha256(key).hexdigest() != "46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95":
        raise ValueError("OWNER_ARTIFACT_TRUST_PIN_MISMATCH")
    mod["bounded_file"](bundle, 22, mod["MAX_BUNDLE"])
    mod["verify"](stable, version, sequence, pin)
    with tempfile.TemporaryDirectory() as work:
        stage = Path(work) / "verified"
        mod["unpack_verified"](bundle, stage, version, sequence, pin)
        for name in mod["entries"](version):
            if mod["sha"](stable / name) != mod["sha"](stage / name):
                raise ValueError("OWNER_ARTIFACT_TRANSFER_MISMATCH")
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as out:
        out.write("public_key_der_base64=" + base64.b64encode(key).decode("ascii") + "\n")
    print("OWNER_ARTIFACT_EXACT_SIGNED_BYTES_VERIFIED", version, sequence)

if __name__ == "__main__":
    main()
