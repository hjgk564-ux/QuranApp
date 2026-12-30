#!/bin/sh
cd "$(dirname "$0")" || exit 1
out=app/src/main/assets/audio
mkdir -p "$out"
i=67
while [ $i -le 114 ]; do
  n=$(printf %03d $i)
  ffmpeg -y -i "https://server8.mp3quran.net/afs/$n.mp3" -vn -ac 1 -c:a libopus -b:a 48k "$out/$n.ogg" || { rm -f "$out/$n.ogg"; echo "فشل تنزيل $n"; exit 1; }
  i=$((i+1))
done
du -sh "$out"
