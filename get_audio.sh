#!/bin/sh
cd "$(dirname "$0")" || exit 1
out=audiopack/src/main/assets/audio
mkdir -p "$out"
i=1
while [ $i -le 114 ]; do
  n=$(printf %03d $i)
  [ -s "$out/$n.ogg" ] && { i=$((i+1)); continue; }
  ffmpeg -nostdin -y -i "https://server8.mp3quran.net/afs/$n.mp3" -vn -ac 1 -c:a libopus -b:a 12k "$out/$n.tmp.ogg" && mv "$out/$n.tmp.ogg" "$out/$n.ogg" || { rm -f "$out/$n.tmp.ogg"; echo "فشل تنزيل $n"; exit 1; }
  i=$((i+1))
done
du -sh "$out"
