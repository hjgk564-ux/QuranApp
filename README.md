# تطبيق القرآن الكريم

## قبل البناء: تجهيز الصوت (مرة واحدة)
ثبّت ffmpeg، ثم شغّل من فولدر المشروع:
- ويندوز: `get_audio.bat`
- ماك أو لينكس: `sh get_audio.sh`

سيضع 114 سورة في `audiopack/src/main/assets/audio/`.

## خطوات التشغيل
1. افتح tanzil.net/download من المتصفح.
2. اختر: Quran text = **Simple**، و Output file format = **Text (with aya numbers)**، ثم Download.
3. غيّر اسم الملف إلى `quran.txt` وضعه في `app/src/main/assets/`. لا تعدّل في النص، واحتفظ بحقوق Tanzil المكتوبة آخر الملف.
4. ثبّت Android Studio، ثم Open واختر فولدر `QuranApp`، وانتظر انتهاء المزامنة.
5. وصّل موبايلك (مع تفعيل USB debugging) واضغط Run.
6. لملف APK: من قائمة Build اختر Build APK(s).

## ملاحظات
- التطبيق يعمل بدون إنترنت تماماً ولا يطلب إذن الإنترنت.
- القراءة والبحث للمصحف كله، والصوت للمصحف كله.
- قبل النشر: تأكد من إذن ناشر التلاوة، واذكر Tanzil.net.

## البناء على GitHub (بدون Android Studio)
1. ارفع محتويات فولدر `QuranApp` (ومعها `.github` وملف `quran.txt`) إلى مستودع جديد.
2. افتح تبويب Actions وانتظر انتهاء "Build APK".
3. من صفحة التشغيل نزّل `QuranApp-apk`، وفك الضغط، وثبّت `app-debug.apk`.

ملف `quran.txt` يمكن رفعه في الصفحة الرئيسية للمستودع، والبناء ينقله لمكانه.

## ملفات اختيارية (في الصفحة الرئيسية للمستودع)
- `tafsir.txt`: من tanzil.net/trans اختر العربية "تفسير المیسر" بصيغة Text (with aya numbers).
- `azkar.txt`: من مصدر موثوق، كل سطر: `صباح|نص الذكر|العدد` أو `مساء|نص الذكر|العدد`.

## مصادر الصوت
- صوت الأذكار مولّد آلياً بمحرك Piper والنموذج ar_JO-clartts-medium، المدرّب على بيانات ClArTTS (https://www.clartts.com) برخصة CC BY 4.0.
- الأذان: Beautiful adhan.ogg من Adam-synagda على ويكيميديا كومنز (CC0).
- التلاوة: مشاري العفاسي (mp3quran.net و everyayah.com).
