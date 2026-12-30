#!/usr/bin/env python3
"""Split a dynamic CELIKOM scan artifact into downloadable metadata and audio batches."""
import hashlib
import json
import os
import shutil
from pathlib import Path

SOURCE = Path("dynamic-source-scan")
OUTPUT = Path("repack")
RUN_ID = os.environ.get("GITHUB_RUN_ID", "unknown")
REPOSITORY = os.environ.get("GITHUB_REPOSITORY", "manufact-test/nomusic")
BUCKET_COUNT = 8
MAX_BUCKET_BYTES = 380 * 1024 * 1024


def sha256(path):
    digest = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def main():
    if OUTPUT.exists():
        shutil.rmtree(OUTPUT)
    (OUTPUT / "metadata").mkdir(parents=True, exist_ok=True)

    audio_files = sorted(
        (p for p in (SOURCE / "downloads").rglob("*") if p.is_file() and p.suffix.lower() == ".mp3"),
        key=lambda p: p.stat().st_size,
        reverse=True,
    )
    buckets = [[] for _ in range(BUCKET_COUNT)]
    sizes = [0 for _ in range(BUCKET_COUNT)]
    for path in audio_files:
        index = min(range(BUCKET_COUNT), key=lambda i: sizes[i])
        buckets[index].append(path)
        sizes[index] += path.stat().st_size

    audio_manifest = []
    bucket_counts = []
    for index, bucket in enumerate(buckets, 1):
        folder = OUTPUT / f"audio-{index:02d}"
        folder.mkdir(parents=True, exist_ok=True)
        bucket_counts.append(len(bucket))
        artifact_name = f"celikom-dynamic-source-scan-synthetic-230-{RUN_ID}-audio-{index:02d}"
        for path in bucket:
            relative = path.relative_to(SOURCE)
            destination = folder / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(path, destination)
            audio_manifest.append({
                "path": str(relative),
                "bytes": path.stat().st_size,
                "sha256": sha256(path),
                "artifact_name": artifact_name,
            })

    metadata_files = []
    for path in sorted(SOURCE.rglob("*")):
        if path.is_file() and path.suffix.lower() != ".mp3":
            relative = path.relative_to(SOURCE)
            destination = OUTPUT / "metadata" / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(path, destination)
            metadata_files.append({"path": str(relative), "bytes": path.stat().st_size})

    summary_path = SOURCE / "summary.json"
    summary = json.loads(summary_path.read_text(encoding="utf-8")) if summary_path.exists() else {}
    manifest = {
        "run_id": RUN_ID,
        "run_url": f"https://github.com/{REPOSITORY}/actions/runs/{RUN_ID}",
        "source_directory": str(SOURCE),
        "audio_file_count": len(audio_files),
        "audio_bucket_count": BUCKET_COUNT,
        "audio_bucket_file_counts": bucket_counts,
        "audio_bucket_sizes_bytes": sizes,
        "max_bucket_size_bytes": MAX_BUCKET_BYTES,
        "all_audio_sha256_recorded": True,
        "metadata_files": metadata_files,
        "audio_files": audio_manifest,
    }
    if max(sizes or [0]) > MAX_BUCKET_BYTES:
        raise SystemExit(f"Audio bucket exceeds safe artifact transfer limit: {sizes}")
    expected = int(summary.get("unique_downloaded_audio_files", len(audio_files)))
    if len(audio_files) != expected:
        raise SystemExit(f"MP3 count mismatch: {len(audio_files)} vs summary {expected}")

    (OUTPUT / "metadata" / "repack-manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(json.dumps({
        "audio_file_count": len(audio_files),
        "audio_bucket_file_counts": bucket_counts,
        "audio_bucket_sizes_bytes": sizes,
        "metadata_file_count": len(metadata_files),
        "run_url": manifest["run_url"],
    }, ensure_ascii=False))


if __name__ == "__main__":
    main()
