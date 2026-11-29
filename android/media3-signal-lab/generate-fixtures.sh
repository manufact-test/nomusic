#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out=app/build/generated/synthetic-assets
mkdir -p "$out"
for hz in 440 1000; do
  ffmpeg -hide_banner -loglevel error -y -f lavfi -i "sine=frequency=${hz}:sample_rate=48000:duration=24" -ac 1 -c:a aac -b:a 96k "$out/$hz.m4a"
done
