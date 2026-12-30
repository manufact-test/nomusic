#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out=app/build/generated/synthetic-assets
mkdir -p "$out"
for hz in 440 1000; do
  ffmpeg -hide_banner -loglevel error -y -f lavfi -i "sine=frequency=${hz}:sample_rate=48000:duration=24" -ac 1 -c:a aac -b:a 96k -movflags +faststart "$out/$hz.m4a"
  # Packet 6 is an actual encoded AAC packet, beyond initial priming.
  ffprobe -v error -select_streams a:0 -show_packets -show_entries packet=pos,size -of json "$out/$hz.m4a" |
    python3 -c 'import json,sys; p=json.load(sys.stdin)["packets"][5]; print(p["pos"],p["size"])' > "$out/$hz.packet"
done
# BETA45 signed alternate is MPEG; test that real decoder can switch
# from an original AAC-labelled URI to synthetic MP3 bytes.
ffmpeg -hide_banner -loglevel error -y -f lavfi -i "sine=frequency=1000:sample_rate=48000:duration=24" -ac 1 -c:a libmp3lame -b:a 128k "$out/1000.mp3"

# Two independently encoded, owned tracks with alternating 4-second tones.
# Different ordering allows source identity AND intra-source seek to be tested.
# No source data from another application, and no reuse of AAC byte offsets.
ffmpeg -hide_banner -loglevel error -y \
  -f lavfi -i "sine=frequency=440:sample_rate=48000:duration=4" \
  -f lavfi -i "sine=frequency=1000:sample_rate=48000:duration=4" \
  -filter_complex "[0:a][1:a][0:a][1:a]concat=n=4:v=0:a=1[a]" \
  -map "[a]" -ac 1 -c:a aac -b:a 96k -movflags +faststart "$out/contract-a.m4a"
ffmpeg -hide_banner -loglevel error -y \
  -f lavfi -i "sine=frequency=1000:sample_rate=48000:duration=4" \
  -f lavfi -i "sine=frequency=440:sample_rate=48000:duration=4" \
  -filter_complex "[0:a][1:a][0:a][1:a]concat=n=4:v=0:a=1[a]" \
  -map "[a]" -ac 1 -c:a libmp3lame -q:a 3 "$out/contract-b.mp3"
