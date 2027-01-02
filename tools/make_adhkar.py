#!/usr/bin/env python3
"""يولّد صوت الأذكار وقت البناء.

الأذكار: صوت آلي من Piper بالنموذج ar_JO-clartts-medium (بيانات ClArTTS، رخصة CC BY 4.0).
الآيات لا تُقرأ بصوت آلي: تلاوة العفاسي (آية الكرسي، والإخلاص والفلق والناس).
"""
import pathlib, re, subprocess, sys, tempfile

MODEL = sys.argv[1]
OUT = pathlib.Path("app/src/main/assets/adhkar")
SURAS = pathlib.Path("audiopack/src/main/assets/audio")
KURSI = "https://everyayah.com/data/Alafasy_128kbps/002255.mp3"


def opus(inputs, out):
    args = ["ffmpeg", "-nostdin", "-loglevel", "error", "-y"]
    for i in inputs:
        args += ["-i", str(i)]
    if len(inputs) > 1:
        args += ["-filter_complex", "concat=n=%d:v=0:a=1" % len(inputs)]
    subprocess.run(args + ["-vn", "-ac", "1", "-c:a", "libopus", "-b:a", "12k", str(out)], check=True)


OUT.mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory() as tmp:
    for line in open("azkar_audio.txt", encoding="utf-8"):
        ident, _, text = line.strip().split("|", 2)
        out = OUT / (ident + ".ogg")
        if ident == "1":  # آية الكرسي
            mp3 = pathlib.Path(tmp) / "kursi.mp3"
            subprocess.run(["curl", "-fsSL", "--retry", "3", KURSI, "-o", str(mp3)], check=True)
            opus([mp3], out)
        elif ident == "2":  # المعوذات
            opus([SURAS / ("%d.ogg" % n) for n in (112, 113, 114)], out)
        else:
            # يُنطق نص الذكر فقط، دون تعليمات العدد التي بعده
            found = re.findall(r"\(\((.*?)\)\)", text)
            if not found:
                sys.exit("لا يوجد نص بين القوسين في الذكر " + ident)
            wav = pathlib.Path(tmp) / (ident + ".wav")
            subprocess.run([sys.executable, "-m", "piper", "-m", MODEL, "--length-scale", "1.15",
                            "-f", str(wav)], input=" ".join(found), text=True, check=True)
            opus([wav], out)
print("تم توليد", len(list(OUT.glob("*.ogg"))), "ملفاً")
