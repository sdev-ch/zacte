#!/usr/bin/env bash
# Synthetic test media only. Run after the ARM64 distribution APK has been copied.
set -euo pipefail
root="$(realpath gecko-lab/src/main/assets)"
out="$root/streams/extra"
mkdir -p "$out"
ff(){ ffmpeg -nostdin -hide_banner -loglevel error -y "$@"; }
ff -i "$root/fixture.mp4" -t 8 -vn -c:a flac "$out/radio.flac"
ff -i "$root/fixture.mp4" -t 8 -vn -c:a libopus -b:a 64k "$out/radio.opus"
ff -i "$root/fixture.mp4" -t 8 -vn -c:a libvorbis -q:a 3 "$out/radio.ogg"
ff -i "$root/fixture.mp4" -t 8 -vn -c:a pcm_s16le "$out/radio.wav"
ff -i "$root/fixture.mp4" -t 8 -vn -c:a aac -f adts "$out/radio.aac"
ff -i "$root/fixture.mp4" -t 8 -c copy "$out/video.mkv"
ff -i "$root/fixture.mp4" -t 8 -c copy "$out/video.flv"
for f in "$out"/radio.*; do
  ff -i "$f" -map 0:a:0 -t 2 -f null -
done
for f in "$out"/video.*; do
  ff -i "$f" -map 0:v:0 -map 0:a:0 -t 2 -f null -
done
echo "PASS: 7 additional original fixtures generated and independently decoded by FFmpeg"
