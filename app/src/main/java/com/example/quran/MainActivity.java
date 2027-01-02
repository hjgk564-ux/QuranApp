package com.example.quran;

import android.app.Activity;
import android.app.AlertDialog;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.app.AlarmManager;
import android.content.pm.ApplicationInfo;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.provider.Settings;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.WindowManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    private static final String[] NAMES = ("الفاتحة,البقرة,آل عمران,النساء,المائدة,الأنعام,الأعراف,الأنفال,التوبة,يونس,"
        + "هود,يوسف,الرعد,إبراهيم,الحجر,النحل,الإسراء,الكهف,مريم,طه,الأنبياء,الحج,المؤمنون,النور,الفرقان,الشعراء,النمل,"
        + "القصص,العنكبوت,الروم,لقمان,السجدة,الأحزاب,سبأ,فاطر,يس,الصافات,ص,الزمر,غافر,فصلت,الشورى,الزخرف,الدخان,الجاثية,"
        + "الأحقاف,محمد,الفتح,الحجرات,ق,الذاريات,الطور,النجم,القمر,الرحمن,الواقعة,الحديد,المجادلة,الحشر,الممتحنة,الصف,"
        + "الجمعة,المنافقون,التغابن,الطلاق,التحريم,الملك,القلم,الحاقة,المعارج,نوح,الجن,المزمل,المدثر,القيامة,الإنسان,"
        + "المرسلات,النبأ,النازعات,عبس,التكوير,الانفطار,المطففين,الانشقاق,البروج,الطارق,الأعلى,الغاشية,الفجر,البلد,الشمس,"
        + "الليل,الضحى,الشرح,التين,العلق,القدر,البينة,الزلزلة,العاديات,القارعة,التكاثر,العصر,الهمزة,الفيل,قريش,الماعون,"
        + "الكوثر,الكافرون,النصر,المسد,الإخلاص,الفلق,الناس").split(",");

    private static class Aya {
        int sura, num; String text, plain;
    }

    private final List<Aya> all = new ArrayList<>();
    private SharedPreferences prefs;
    private boolean night, inSura;
    private MediaPlayer player;
    private SeekBar seek;
    // الإذاعات الأربع في الرئيسية
    private static final String[][] MAIN_RADIOS = {
        {"إذاعة مصر", "http://stream.radiojar.com/8s5u5tpdtwzuv"},
        { "إذاعة السعودية", "http://stream.radiojar.com/0tpy1h0kxtzuv" },
        {"الحرم المكي", "https://win.holol.com/live/quran/playlist.m3u8"},
        {"المسجد النبوي", "https://win.holol.com/live/sunnah/playlist.m3u8"} };
    private static final int VOICE = 7;
    private static final String INSTAPAY = "https://ipn.eg/S/yousef1351976/instapay/7PBMrm";
    private static final String CONTACT_EMAIL = "";
    private static final String[][] DONATIONS = { {"رقم المحفظة", "01117497275"} };
    private static final String RECITERS_API = "https://www.mp3quran.net/api/v3/reciters?language=ar";
    private final List<String> voiceKeys = new ArrayList<>();
    private static final String RADIOS_API = "https://mp3quran.net/api/v3/radios?language=ar";
    private boolean onPlayer;
    private int playingSura, screenId, radioRequest;
    private String radioName, radioState;
    private TextView radioView;
    private TextView elapsed, total;
    private SensorManager sensors;
    private SensorEventListener compass;
    private boolean qiblaOpen;
    private static final int[][] JUZ = {
        {1,1},{2,142},{2,253},{3,93},{4,24},{4,148},{5,82},{6,111},{7,88},{8,41},{9,93},{11,6},{12,53},{15,1},{17,1},
        {18,75},{21,1},{23,1},{25,21},{27,56},{29,46},{33,31},{36,28},{39,32},{41,47},{46,1},{51,31},{58,1},{67,1},{78,1}};
    private static final String[] CITIES = { "القاهرة", "الإسكندرية", "المنصورة", "طنطا", "الزقازيق", "بورسعيد",
        "الإسماعيلية", "السويس", "الفيوم", "المنيا", "أسيوط", "سوهاج", "الأقصر", "أسوان", "الغردقة", "مرسى مطروح" };
    static final double[][] COORDS = { {30.044,31.236}, {31.200,29.919}, {31.041,31.380}, {30.787,31.000},
        {30.587,31.502}, {31.265,32.302}, {30.604,32.272}, {29.967,32.549}, {29.309,30.842}, {28.110,30.750},
        {27.181,31.184}, {26.557,31.695}, {25.687,32.640}, {24.089,32.900}, {27.258,33.812}, {31.354,27.237} };
    static final String[] DHIKR = {
        "اللهم صلِّ وسلِّم على نبينا محمد", "سبحان الله", "الحمد لله", "لا إله إلا الله", "الله أكبر",
        "أستغفر الله", "سبحان الله وبحمده", "سبحان الله العظيم", "لا حول ولا قوة إلا بالله" };
    private int dhikrIndex;
    private TextView reminder;
    private final Runnable rotate = new Runnable() {
        public void run() {
            dhikrIndex = (dhikrIndex + 1) % DHIKR.length;
            reminder.setText(DHIKR[dhikrIndex]);
            handler.postDelayed(this, 15000);
        }
    };
    private boolean repeat;
    private int sleepMinutes;
    private final Runnable sleepStop = () -> {
        sleepMinutes = 0;
        if (radioName != null) {
            stopAudio();
            if (radioView != null) radioView.setText("توقفت بمؤقت النوم");
        } else if (player != null && player.isPlaying()) {
            player.pause();
            if (this.play != null) this.play.setText("تشغيل");
        }
    };
    private TextView play;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() {
            if (player == null) return;
            seek.setProgress(player.getCurrentPosition());
            if (elapsed != null) elapsed.setText(clock(player.getCurrentPosition()));
            handler.postDelayed(this, 500);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("quran", MODE_PRIVATE);
        night = prefs.getBoolean("night", false);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        try {
            load();
            Adhan.schedule(this);
            showHome();
        } catch (Exception e) {
            TextView t = text("ملف المصحف ناقص أو غير كامل.\nراجع ملف README.\n" + e.getMessage(), 18, fg());
            LinearLayout root = screen();
            root.addView(t);
        }
    }

    private void load() throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                getAssets().open("quran.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.replace("\uFEFF", "").split("\\|", 3);
                if (p.length < 3 || p[0].startsWith("#")) continue;
                Aya a = new Aya();
                a.sura = Integer.parseInt(p[0]);
                a.num = Integer.parseInt(p[1]);
                a.text = p[2];
                a.plain = normalize(p[2]);
                all.add(a);
            }
        }
        if (all.size() != 6236) throw new IOException("عدد الآيات " + all.size() + " بدل 6236");
    }

    // للبحث فقط: النص المعروض لا يتغير
    private static String normalize(String s) {
        return s.replaceAll("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]", "")
                .replaceAll("[أإآٱ]", "ا").replace('ى', 'ي').replace('ة', 'ه').trim();
    }

    private static final int GREEN = Color.rgb(10, 77, 58);
    private static final int IVORY = Color.rgb(255, 253, 240);

    private int main() { return night ? IVORY : GREEN; }
    private int on() { return night ? GREEN : IVORY; }
    private int fg() { return main(); }
    private int bg() { return on(); }
    private int card() { return on(); }
    private int muted() { return main(); }

    // العناوين بالأبيض الناصع على الخلفية الخضراء
    private int heading() { return night ? GREEN : Color.WHITE; }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    // الأزرار الممتلئة لها إطار أبيض خفيف داخل حافتها
    private Drawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), main());
        if (color != main()) return d;
        GradientDrawable ring = new GradientDrawable();
        ring.setColor(Color.TRANSPARENT);
        ring.setCornerRadius(dp(Math.max(2, radius - 4)));
        ring.setStroke(dp(1), night ? GREEN : Color.WHITE);
        LayerDrawable framed = new LayerDrawable(new Drawable[] { d, ring });
        framed.setLayerInset(1, dp(4), dp(4), dp(4), dp(4));
        return framed;
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(12), dp(8), dp(12), dp(8));
        return t;
    }

    private TextView pill(String s, int back, int color, View.OnClickListener l) {
        TextView t = text(s, 16, color);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(48));
        t.setBackground(round(back, 24));
        t.setOnClickListener(l);
        return t;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private LinearLayout.LayoutParams margins(int width, int height, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height, weight);
        p.setMargins(dp(12), dp(6), dp(12), dp(6));
        return p;
    }

    private LinearLayout screen() {
        stopCompass();
        qiblaOpen = false;
        onPlayer = false;
        screenId++;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        handler.removeCallbacks(rotate);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        getWindow().setStatusBarColor(GREEN);
        // الإمضاء ثابت أسفل كل شاشة
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(main());
        // أندرويد 15 وما بعده يرسم تحت أشرطة النظام، فنترك مسافة لها
        page.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        page.addView(root, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView sign = text("حقوق التصميم والتطوير محفوظة – خالد عمر\nAll Design & Development Rights Reserved – Khaled Omar", 11, on());
        sign.setGravity(Gravity.CENTER);
        sign.setBackgroundColor(main());
        sign.setPadding(dp(8), dp(4), dp(8), dp(4));
        page.addView(sign, new LinearLayout.LayoutParams(-1, -2));
        setContentView(page);
        return root;
    }

    private LinearLayout header(LinearLayout root, String title) {
        LinearLayout h = row();
        h.setBackgroundColor(main());
        h.setPadding(dp(8), dp(10), dp(8), dp(10));
        TextView t = text(title, 22, heading());
        h.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(h, new LinearLayout.LayoutParams(-1, -2));
        return h;
    }

    private ListView list(LinearLayout root) {
        ListView l = new ListView(this);
        l.setDivider(new ColorDrawable(Color.TRANSPARENT));
        l.setDividerHeight(dp(8));
        l.setPadding(dp(12), dp(8), dp(12), dp(8));
        l.setClipToPadding(false);
        root.addView(l, new LinearLayout.LayoutParams(-1, 0, 1));
        return l;
    }

    private ArrayAdapter<String> adapter(List<String> items, final int size) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items) {
            @Override public View getView(int pos, View v, ViewGroup parent) {
                TextView t = (TextView) super.getView(pos, v, parent);
                t.setTextColor(fg());
                t.setTextSize(size);
                t.setLineSpacing(0, 1.3f);
                t.setPadding(dp(16), dp(12), dp(16), dp(12));
                t.setBackground(round(card(), 14));
                return t;
            }
        };
    }

    // الرئيسية: الإذاعات أولاً، ثم القرآن بدون إنترنت، ثم باقي الوظائف
    private void showHome() {
        inSura = false;
        if (radioName == null) {
            stopAudio();
            handler.removeCallbacks(sleepStop);
            sleepMinutes = 0;
            radioState = null;
        }
        repeat = false;
        LinearLayout root = screen();

        LinearLayout h = header(root, "القرآن الكريم");
        h.addView(pill("ادعمنا", card(), fg(), v -> showSupport()), new LinearLayout.LayoutParams(dp(84), -2));
        h.addView(pill(night ? "نهاري" : "ليلي", card(), fg(), v -> {
            night = !night;
            prefs.edit().putBoolean("night", night).apply();
            showHome();
        }), new LinearLayout.LayoutParams(dp(84), -2));

        // القسم الأول: إذاعات القرآن الكريم
        LinearLayout radios = section(root, 3);
        TextView band = title("إذاعات القرآن الكريم", 20);
        band.setTextColor(heading());
        band.setBackground(round(main(), 16));
        radios.addView(band, margins(-1, -2, 0));
        for (int i = 0; i < MAIN_RADIOS.length; i += 2) {
            LinearLayout line = row();
            for (int k = i; k < i + 2; k++) {
                final String[] station = MAIN_RADIOS[k];
                line.addView(pill(station[0], main(), on(), v -> playRadio(station[0], station[1])), margins(0, -1, 1));
            }
            radios.addView(line, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        radioView = title(radioState != null ? radioState : "اختر إذاعة (تحتاج إنترنت)", 13);
        radios.addView(radioView);
        LinearLayout controls = row();
        solid(controls, "إيقاف", v -> {
            stopAudio();
            radioStatus("متوقفة");
        });
        solid(controls, "باقي الإذاعات", v -> showRadios());
        radios.addView(controls);

        // القسم الثاني: القرآن الكريم بدون إنترنت بأيقونة كبيرة
        LinearLayout quran = section(root, 5);
        LinearLayout mushaf = new LinearLayout(this);
        mushaf.setOrientation(LinearLayout.VERTICAL);
        mushaf.setGravity(Gravity.CENTER);
        mushaf.setBackground(round(main(), 20));
        mushaf.setOnClickListener(v -> showMushaf(false));
        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.mushaf);
        art.setColorFilter(on());
        mushaf.addView(art, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView name = text("القرآن الكريم بدون إنترنت", 20, heading());
        name.setGravity(Gravity.CENTER);
        mushaf.addView(name, new LinearLayout.LayoutParams(-1, -2));
        quran.addView(mushaf, margins(-1, 0, 1));
        LinearLayout under = row();
        solid(under, "الاستماع للتلاوة", v -> showMushaf(true));
        under.addView(pill("ابحث بالميكروفون", main(), on(), v -> voiceSearch()), margins(0, -2, 1));
        quran.addView(under);
        final int ls = prefs.getInt("lastSura", 0), la = prefs.getInt("lastAya", 1);
        if (ls > 0) quran.addView(pill("متابعة: " + NAMES[ls - 1] + " آية " + la, card(), fg(),
                v -> showSura(ls, la)), margins(-1, -2, 0));

        // باقي الوظائف: أزرار صغيرة
        LinearLayout small = row();
        solid(small, "الأذكار", v -> showDhikr());
        solid(small, "الصلاة والقبلة", v -> showPrayer());
        solid(small, "القرّاء", v -> showReciters());
        solid(small, "حفظي وختمتي", v -> showMine());
        root.addView(small);
        reminder = title(DHIKR[dhikrIndex], 14);
        root.addView(reminder);
        handler.postDelayed(rotate, 15000);
    }

    private LinearLayout section(LinearLayout root, int weight) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(round(card(), 20));
        root.addView(box, margins(-1, 0, weight));
        return box;
    }

    private TextView title(String label, int size) {
        TextView t = text(label, size, fg());
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(4), dp(8), dp(4));
        return t;
    }

    private TextView big(String label, int back, int color, View.OnClickListener l) {
        TextView t = pill(label, back, color, l);
        t.setTextSize(20);
        return t;
    }

    private void grid(LinearLayout line, String label, View.OnClickListener l) {
        line.addView(big(label, card(), fg(), l), margins(0, -1, 1));
    }

    // الدعاء والملاحظات والتبرع
    private void showSupport() {
        LinearLayout outer = page("ادعمنا");
        ScrollView scroll = new ScrollView(this);
        outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root);

        root.addView(title("هذا العمل لوجه الله تعالى", 22), margins(-1, -2, 0));
        root.addView(title("فضلًا لا أمرًا، لا تنسوا المطوّر وفريق العمل ووالديهم من صالح دعائكم.", 19),
                margins(-1, -2, 0));
        root.addView(title("ادعمنا بملاحظاتك وتعليقاتك، فبها يكبر العمل ويتحسن.", 18), margins(-1, -2, 0));
        if (!CONTACT_EMAIL.isEmpty())
            root.addView(big("أرسل ملاحظاتك", main(), on(), v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse(
                            "mailto:" + CONTACT_EMAIL + "?subject=" + Uri.encode("ملاحظات على تطبيق القرآن الكريم"))));
                } catch (ActivityNotFoundException e) {
                    toast("لا يوجد تطبيق بريد. راسلنا على " + CONTACT_EMAIL);
                }
            }), margins(-1, -2, 0));

        // متجر Play لا يسمح بروابط التبرع للمطوّر، فتظهر في نسخة التثبيت المباشر فقط
        boolean direct = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (direct && DONATIONS.length > 0) {
            root.addView(title("ومن أحب المساهمة في تطوير العمل، فهذه حساباتنا. (اضغط للنسخ)", 18),
                    margins(-1, -2, 0));
            for (String[] account : DONATIONS)
                root.addView(big(account[0] + "\n" + account[1], card(), fg(), v -> {
                    ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                            .setPrimaryClip(ClipData.newPlainText(account[0], account[1]));
                    toast("تم النسخ");
                }), margins(-1, -2, 0));
            root.addView(big("ادعمنا عبر إنستاباي\nyousef1351976@instapay", main(), on(), v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(INSTAPAY)));
                } catch (ActivityNotFoundException e) {
                    toast("لا يوجد تطبيق يفتح الرابط");
                }
            }), margins(-1, -2, 0));
        }
        root.addView(title("جزاكم الله خيرًا، وجعله في ميزان حسناتكم.", 18), margins(-1, -2, 0));
    }

    private void showMine() {
        LinearLayout root = page("حفظي وختمتي");
        root.addView(big("خطة الختمة", card(), fg(), v -> showKhatma()), margins(-1, -2, 0));
        root.addView(big("المراجعة", card(), fg(), v -> showReview()), margins(-1, -2, 0));
        final List<Integer> due = memorized();
        if (!due.isEmpty()) {
            final int old = due.get(0);
            long days = today() - prefs.getLong("rev" + old, 0);
            if (days >= 7) root.addView(pill("بقالك " + days + " يوم ما راجعتش سورة " + NAMES[old - 1],
                    card(), fg(), v -> showSura(old, 1, true)), margins(-1, -2, 0));
        }
    }

    private void showMushaf(final boolean listen) {
        LinearLayout root = page(listen ? "الاستماع" : "المصحف");
        if (!listen) {
            LinearLayout tools = row();
            tile(tools, "الأجزاء", v -> showJuz());
            final int ms = prefs.getInt("markSura", 0), ma = prefs.getInt("markAya", 0);
            if (ms > 0) tile(tools, "العلامة: " + NAMES[ms - 1] + " " + ma, v -> showSura(ms, ma));
            root.addView(tools);
        }

        if (listen) root.addView(pill("مكتبة القرّاء", main(), on(), v -> showReciters()), margins(-1, -2, 0));

        EditText search = new EditText(this);
        search.setHint("ابحث في الآيات");
        search.setTextColor(fg());
        search.setHintTextColor(muted());
        search.setSingleLine(true);
        search.setPadding(dp(20), dp(12), dp(20), dp(12));
        search.setBackground(round(card(), 24));
        root.addView(search, margins(-1, -2, 0));
        if (!listen) root.addView(pill("ابحث بالميكروفون", main(), on(), v -> voiceSearch()), margins(-1, -2, 0));

        ListView list = list(root);
        final List<Aya> results = new ArrayList<>();
        final Runnable refresh = () -> {
            String q = normalize(search.getText().toString());
            results.clear();
            List<String> rows = new ArrayList<>();
            if (q.length() < 2) {
                for (int i = 0; i < NAMES.length; i++)
                    rows.add((i + 1) + ".  سورة " + NAMES[i]);
            } else {
                for (Aya a : all) if (a.plain.contains(q)) {
                    results.add(a);
                    rows.add(a.text + "\n[" + NAMES[a.sura - 1] + " " + a.num + "]");
                }
                if (rows.isEmpty()) rows.add("لا توجد نتائج");
            }
            list.setAdapter(adapter(rows, 20));
        };
        refresh.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { refresh.run(); }
        });
        list.setOnItemClickListener((p, v, pos, id) -> {
            if (normalize(search.getText().toString()).length() < 2) {
                if (listen) showPlayer(pos + 1); else showSura(pos + 1, 1);
            } else if (pos < results.size()) showSura(results.get(pos).sura, results.get(pos).num);
        });
    }

    // البحث بالصوت: خدمة التعرف على الكلام في الهاتف تحوّل الصوت إلى نص
    private void voiceSearch() {
        stopAudio();
        Intent listen = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                .putExtra(RecognizerIntent.EXTRA_PROMPT, "اقرأ الآية أو جزءًا منها")
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        try {
            startActivityForResult(listen, VOICE);
        } catch (ActivityNotFoundException e) {
            toast("الهاتف لا يوفر التعرف على الصوت. ثبّت تطبيق Google.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != VOICE || result != RESULT_OK || data == null) return;
        List<String> heard = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (heard != null && !heard.isEmpty()) showVoiceResults(heard);
    }

    private void showVoiceResults(List<String> heard) {
        LinearLayout root = page("البحث بالصوت");
        TextView said = text("سمعت: " + heard.get(0), 16, fg());
        said.setGravity(Gravity.CENTER);
        root.addView(said);
        root.addView(pill("تكلم مرة أخرى", main(), on(), v -> voiceSearch()), margins(-1, -2, 0));

        if (voiceKeys.isEmpty()) for (Aya a : all) voiceKeys.add(VoiceSearch.key(a.text));
        Map<String, String> tafsir = new HashMap<>();
        for (String line : lines("tafsir.txt")) {
            String[] p = line.split("\\|", 3);
            if (p.length == 3) tafsir.put(p[0] + "|" + p[1], p[2]);
        }
        final List<Aya> found = new ArrayList<>();
        List<String> rows = new ArrayList<>();
        for (int i : VoiceSearch.rank(voiceKeys, heard, 10)) {
            Aya a = all.get(i);
            found.add(a);
            String meaning = tafsir.get(a.sura + "|" + a.num);
            rows.add(a.text + " ﴿" + NAMES[a.sura - 1] + ": " + a.num + "﴾\n\nالتفسير الميسر: "
                    + (meaning != null ? meaning : "غير متوفر في هذه النسخة"));
        }
        if (rows.isEmpty()) rows.add("لم أجد آية قريبة. أعد القراءة بوضوح.");
        ListView list = list(root);
        list.setAdapter(adapter(rows, 19));
        list.setOnItemClickListener((p, v, pos, id) -> {
            if (pos < found.size()) showSura(found.get(pos).sura, found.get(pos).num);
        });
    }

    private void showSura(int sura, int aya) {
        showSura(sura, aya, false);
    }

    private void showSura(int sura, int aya, boolean test) {
        inSura = true;
        if (playingSura != sura) stopAudio();
        LinearLayout root = screen();
        LinearLayout h = header(root, "سورة " + NAMES[sura - 1]);
        h.addView(pill("رجوع", card(), fg(), v -> showHome()), new LinearLayout.LayoutParams(dp(84), -2));

        TextView hint = text("اضغط مطولاً على آية: علامة، نسخ، مشاركة، تفسير", 13, muted());
        hint.setGravity(Gravity.CENTER);
        root.addView(hint);

        final boolean[] hidden = { test };
        final List<String> full = new ArrayList<>();
        for (Aya a : all) if (a.sura == sura) full.add(a.text + " ﴿" + a.num + "﴾");
        final List<String> rows = new ArrayList<>(full);
        final Runnable mask = () -> {
            for (int k = 0; k < full.size(); k++)
                rows.set(k, hidden[0] ? "﴿" + (k + 1) + "﴾  اضغط لإظهار الآية" : full.get(k));
        };
        mask.run();

        LinearLayout tools = row();
        root.addView(tools);
        ListView list = list(root);
        final int size = prefs.getInt("font", 24);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        final ArrayAdapter<String> items = adapter(rows, size);
        list.setAdapter(items);

        final TextView testButton = pill(test ? "إظهار الكل" : "وضع التسميع", card(), fg(), null);
        testButton.setOnClickListener(v -> {
            hidden[0] = !hidden[0];
            testButton.setText(hidden[0] ? "إظهار الكل" : "وضع التسميع");
            mask.run();
            items.notifyDataSetChanged();
        });
        tools.addView(testButton, margins(0, -2, 1));
        final int step = 3;
        tools.addView(pill("أ+", card(), fg(), v -> resize(sura, list, Math.min(42, size + step))),
                new LinearLayout.LayoutParams(dp(48), -2));
        tools.addView(pill("أ-", card(), fg(), v -> resize(sura, list, Math.max(18, size - step))),
                new LinearLayout.LayoutParams(dp(48), -2));

        final boolean known = prefs.getLong("rev" + sura, 0) > 0;
        final TextView saved = pill(known ? "راجعتها اليوم" : "حفظتها", card(), fg(), null);
        saved.setOnClickListener(v -> {
            prefs.edit().putLong("rev" + sura, today()).apply();
            saved.setText("راجعتها اليوم");
            toast("تم تسجيلها في المراجعة");
        });
        tools.addView(saved, margins(0, -2, 1));

        list.setOnItemClickListener((p, v, pos, id) -> {
            if (hidden[0]) {
                rows.set(pos, full.get(pos));
                items.notifyDataSetChanged();
            }
        });
        list.setSelection(aya - 1);
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            public void onScrollStateChanged(AbsListView view, int state) {
                if (state == 0) savePlace(sura, view.getFirstVisiblePosition() + 1);
            }
            public void onScroll(AbsListView view, int a, int b, int c) {}
        });
        savePlace(sura, aya);
        list.setOnItemLongClickListener((p, v, pos, id) -> {
            ayaMenu(sura, pos + 1);
            return true;
        });

        root.addView(pill("استماع للسورة", main(), on(), v -> showPlayer(sura)), margins(-1, -2, 0));
    }

    private TextView circle(String label, int size, int back, int color, View.OnClickListener l) {
        TextView t = text(label, size >= 80 ? 18 : 13, color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 0, 0, 0);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(back);
        d.setStroke(dp(1), main());
        t.setBackground(d);
        t.setOnClickListener(l);
        return t;
    }

    private LinearLayout.LayoutParams square(int size) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(size), dp(size));
        p.setMargins(dp(5), dp(8), dp(5), dp(8));
        return p;
    }

    private static String clock(int ms) {
        return String.format(Locale.US, "%02d:%02d", ms / 60000, ms / 1000 % 60);
    }

    // شاشة التشغيل
    private void showPlayer(int sura) {
        if (playingSura != sura) stopAudio();
        LinearLayout root = page("سورة " + NAMES[sura - 1]);
        onPlayer = true;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(round(card(), 28));
        root.addView(box, margins(-1, 0, 1));

        TextView name = circle(NAMES[sura - 1], 150, on(), main(), null);
        name.setTextSize(30);
        box.addView(name, square(150));
        TextView reader = text("مشاري راشد العفاسي", 20, fg());
        reader.setGravity(Gravity.CENTER);
        box.addView(reader);
        int count = 0;
        for (Aya a : all) if (a.sura == sura) count++;
        TextView info = text("عدد الآيات: " + count + "  •  بدون إنترنت", 14, muted());
        info.setGravity(Gravity.CENTER);
        box.addView(info);

        LinearLayout times = row();
        elapsed = text("00:00", 14, fg());
        total = text("00:00", 14, fg());
        total.setGravity(Gravity.END);
        times.addView(elapsed, new LinearLayout.LayoutParams(0, -2, 1));
        times.addView(total, new LinearLayout.LayoutParams(0, -2, 1));
        box.addView(times, margins(-1, -2, 0));

        seek = new SeekBar(this);
        seek.setProgressTintList(ColorStateList.valueOf(main()));
        seek.setThumbTintList(ColorStateList.valueOf(main()));
        box.addView(seek, margins(-1, -2, 0));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                if (fromUser && player != null) player.seekTo(value);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        box.addView(pill("المتابعة في المصحف", card(), main(), v -> showSura(sura, 1)), margins(-1, -2, 0));

        LinearLayout buttons = row();
        buttons.setGravity(Gravity.CENTER);
        TextView prev = circle("السابقة", 64, card(), main(), v -> playSura(sura - 1));
        play = circle("تشغيل", 88, main(), on(), v -> toggleAudio(sura, play));
        TextView next = circle("التالية", 64, card(), main(), v -> playSura(sura + 1));
        prev.setVisibility(sura > 1 ? View.VISIBLE : View.INVISIBLE);
        next.setVisibility(sura < 114 ? View.VISIBLE : View.INVISIBLE);
        buttons.addView(prev, square(64));
        buttons.addView(play, square(88));
        buttons.addView(next, square(64));
        box.addView(buttons);

        LinearLayout extra = row();
        final TextView again = pill(repeat ? "تكرار: شغال" : "تكرار: متوقف", card(), fg(), null);
        again.setOnClickListener(v -> {
            repeat = !repeat;
            again.setText(repeat ? "تكرار: شغال" : "تكرار: متوقف");
        });
        extra.addView(again, margins(0, -2, 1));
        extra.addView(sleepButton(), margins(0, -2, 1));
        box.addView(extra);

        if (player != null) {
            seek.setMax(player.getDuration());
            total.setText(clock(player.getDuration()));
            play.setText(player.isPlaying() ? "إيقاف" : "تشغيل");
            handler.removeCallbacks(tick);
            handler.post(tick);
        }
    }

    private TextView sleepButton() {
        final TextView sleep = pill(sleepLabel(), card(), fg(), null);
        sleep.setOnClickListener(v -> {
            sleepMinutes = sleepMinutes >= 30 ? 0 : sleepMinutes + 10;
            handler.removeCallbacks(sleepStop);
            if (sleepMinutes > 0) handler.postDelayed(sleepStop, sleepMinutes * 60000L);
            sleep.setText(sleepLabel());
        });
        return sleep;
    }

    // الإذاعات تحتاج إنترنت
    private void showRadios() {
        stopAudio();
        LinearLayout root = page("إذاعات القرآن الكريم");
        final int id = screenId;
        final TextView status = text("الإذاعة تحتاج إنترنت. اختر إذاعة.", 15, fg());
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        radioView = status;
        LinearLayout controls = row();
        controls.addView(pill("إيقاف", main(), on(), v -> {
            stopAudio();
            status.setText("متوقف");
        }), margins(0, -2, 1));
        controls.addView(sleepButton(), margins(0, -2, 1));
        root.addView(controls);

        final ListView list = list(root);
        final List<String> names = new ArrayList<>(), urls = new ArrayList<>();
        final ArrayAdapter<String> items = adapter(names, 18);
        list.setAdapter(items);
        final Runnable fill = () -> {
            names.clear();
            urls.clear();
            for (String[] station : MAIN_RADIOS) { // الأربع الرئيسية أولاً
                names.add(station[0]);
                urls.add(station[1]);
            }
            try {
                JSONArray radios = new JSONObject(prefs.getString("radios", "{}")).getJSONArray("radios");
                for (int i = 0; i < radios.length(); i++) {
                    JSONObject r = radios.getJSONObject(i);
                    String url = r.getString("url");
                    if (!url.startsWith("http") || urls.contains(url)) continue;
                    names.add(r.getString("name").trim());
                    urls.add(url);
                }
            } catch (JSONException e) {
                // لا توجد قائمة محفوظة بعد
            }
            items.notifyDataSetChanged();
        };
        fill.run();
        list.setOnItemClickListener((p, v, pos, ignored) -> playRadio(names.get(pos), urls.get(pos)));

        new Thread(() -> {
            final String json = fetch(RADIOS_API);
            runOnUiThread(() -> {
                if (id != screenId) return;
                if (json != null) {
                    prefs.edit().putString("radios", json).apply();
                    fill.run();
                } else if (names.size() == MAIN_RADIOS.length) toast("تعذر تحميل قائمة الإذاعات");
            });
        }).start();
    }

    private String fetch(String address) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(15000);
            if (c.getResponseCode() != 200) return null;
            StringBuilder out = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(
                    c.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) out.append(line);
            }
            return out.toString();
        } catch (IOException e) {
            return null;
        }
    }

    private void radioStatus(String state) {
        radioState = state;
        if (radioView != null) radioView.setText(state);
    }

    private void playRadio(String name, String url) {
        stopAudio();
        radioName = name;
        final int request = radioRequest;
        radioStatus("جاري الاتصال: " + name);
        new Thread(() -> {
            final String target = resolve(url);
            runOnUiThread(() -> {
                if (request == radioRequest) startStream(name, target);
            });
        }).start();
    }

    // بعض الإذاعات تحوّل من https إلى http، ومشغّل أندرويد لا يتبع هذا التحويل وحده
    private String resolve(String address) {
        String current = address;
        try {
            for (int hop = 0; hop < 5; hop++) {
                HttpURLConnection c = (HttpURLConnection) new URL(current).openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                int code = c.getResponseCode();
                String next = c.getHeaderField("Location");
                c.disconnect();
                if (code < 300 || code >= 400 || next == null) break;
                current = new URL(new URL(current), next).toString();
            }
        } catch (IOException e) {
            return current;
        }
        return current;
    }

    private void startStream(String name, String url) {
        try {
            player = new MediaPlayer();
            player.setDataSource(url);
            player.setOnPreparedListener(m -> {
                m.start();
                radioStatus("يعمل الآن: " + name);
            });
            player.setOnErrorListener((m, what, extra) -> {
                stopAudio();
                radioStatus("تعذر تشغيل الإذاعة (" + what + "/" + extra + ")");
                return true;
            });
            player.prepareAsync();
        } catch (IOException e) {
            stopAudio();
            radioStatus("تعذر تشغيل الإذاعة");
        }
    }

    private String sleepLabel() {
        return sleepMinutes == 0 ? "مؤقت النوم" : "يقف بعد " + sleepMinutes + " د";
    }

    private long today() {
        long now = System.currentTimeMillis();
        return (now + TimeZone.getDefault().getOffset(now)) / 86400000L;
    }

    private List<Integer> memorized() {
        List<Integer> out = new ArrayList<>();
        for (int i = 1; i <= 114; i++) if (prefs.getLong("rev" + i, 0) > 0) out.add(i);
        Collections.sort(out, (a, b) -> Long.compare(prefs.getLong("rev" + a, 0), prefs.getLong("rev" + b, 0)));
        return out;
    }

    private LinearLayout page(String title) {
        inSura = true;
        LinearLayout root = screen();
        LinearLayout h = header(root, title);
        h.addView(pill("رجوع", card(), fg(), v -> showHome()), new LinearLayout.LayoutParams(dp(84), -2));
        return root;
    }

    private String remindLabel() {
        int hours = prefs.getInt("remind", 0);
        if (hours == 0) return "إشعار الأذكار: متوقف";
        return "إشعار الأذكار: " + (hours == 1 ? "كل ساعة" : "كل " + hours + " ساعات");
    }

    private void solid(LinearLayout line, String label, View.OnClickListener l) {
        line.addView(pill(label, main(), on(), l), margins(0, -2, 1));
    }

    private void tile(LinearLayout line, String label, View.OnClickListener l) {
        line.addView(pill(label, card(), fg(), l), margins(0, -2, 1));
    }

    private void savePlace(int sura, int aya) {
        prefs.edit().putInt("lastSura", sura).putInt("lastAya", aya).apply();
    }

    private void resize(int sura, ListView list, int size) {
        int at = list.getFirstVisiblePosition() + 1;
        prefs.edit().putInt("font", size).apply();
        showSura(sura, at);
    }

    private void ayaMenu(int sura, int aya) {
        String text = "";
        for (Aya a : all) if (a.sura == sura && a.num == aya) text = a.text;
        final String full = text + " ﴿" + NAMES[sura - 1] + ": " + aya + "﴾";
        String[] choices = { "حفظ علامة", "نسخ الآية", "مشاركة الآية", "التفسير الميسر" };
        new AlertDialog.Builder(this).setItems(choices, (d, which) -> {
            if (which == 0) {
                prefs.edit().putInt("markSura", sura).putInt("markAya", aya).apply();
                toast("تم حفظ العلامة");
            } else if (which == 1) {
                ClipboardManager clip = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                clip.setPrimaryClip(ClipData.newPlainText("آية", full));
                toast("تم النسخ");
            } else if (which == 2) {
                Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, full);
                startActivity(Intent.createChooser(send, "مشاركة"));
            } else showTafsir(sura, aya);
        }).show();
    }

    private void showTafsir(int sura, int aya) {
        String found = null, start = sura + "|" + aya + "|";
        for (String line : lines("tafsir.txt"))
            if (line.startsWith(start)) found = line.substring(start.length());
        new AlertDialog.Builder(this)
                .setMessage(found != null ? found : "ملف التفسير غير مضاف. راجع ملف README.")
                .setPositiveButton("إغلاق", null).show();
    }

    private List<String> lines(String asset) {
        List<String> out = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                getAssets().open(asset), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) out.add(line.replace("\uFEFF", "").trim());
        } catch (IOException e) {
            out.clear();
        }
        return out;
    }

    private void showJuz() {
        LinearLayout root = page("الأجزاء");
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < JUZ.length; i++)
            rows.add("الجزء " + (i + 1) + "\nمن سورة " + NAMES[JUZ[i][0] - 1] + " آية " + JUZ[i][1]);
        ListView list = list(root);
        list.setAdapter(adapter(rows, 20));
        list.setOnItemClickListener((p, v, pos, id) -> showSura(JUZ[pos][0], JUZ[pos][1]));
    }

    // أذكار الصباح والمساء من ملف azkar.txt: القسم|الذكر|العدد
    private void showAzkar(String part) {
        LinearLayout root = page("أذكار " + (part.equals("صباح") ? "الصباح" : "المساء"));
        final List<String> texts = new ArrayList<>(), rows = new ArrayList<>();
        final List<Integer> left = new ArrayList<>();
        for (String line : lines("azkar.txt")) {
            String[] f = line.split("\\|");
            if (f.length < 3 || !f[0].trim().equals(part)) continue;
            int count;
            try { count = Integer.parseInt(f[2].trim()); } catch (NumberFormatException e) { count = 1; }
            f[1] = expand(f[1].trim());
            texts.add(f[1]);
            left.add(count);
            rows.add(f[1] + "\nالمتبقي: " + count);
        }
        if (rows.isEmpty()) {
            root.addView(text("ملف الأذكار غير مضاف. راجع ملف README.", 18, fg()));
            return;
        }
        ListView list = list(root);
        final ArrayAdapter<String> items = adapter(rows, 20);
        list.setAdapter(items);
        list.setOnItemClickListener((p, v, pos, id) -> {
            int n = Math.max(0, left.get(pos) - 1);
            left.set(pos, n);
            rows.set(pos, texts.get(pos) + (n == 0 ? "\n✓ تم" : "\nالمتبقي: " + n));
            items.notifyDataSetChanged();
        });
    }

    // @112 سورة كاملة، و @2:255 آية واحدة، من ملف المصحف نفسه
    private String expand(String value) {
        if (!value.startsWith("@")) return value;
        String[] ref = value.substring(1).split(":");
        int sura = Integer.parseInt(ref[0]), aya = ref.length > 1 ? Integer.parseInt(ref[1]) : 0;
        StringBuilder out = new StringBuilder();
        for (Aya a : all) if (a.sura == sura && (aya == 0 || a.num == aya))
            out.append(a.text).append(" ﴿").append(a.num).append("﴾ ");
        return out.toString().trim();
    }

    private int city() {
        return Math.max(0, Math.min(CITIES.length - 1, prefs.getInt("city", 0)));
    }

    private void chooseCity(Runnable after) {
        new AlertDialog.Builder(this).setItems(CITIES, (d, which) -> {
            prefs.edit().putInt("city", which).apply();
            Adhan.schedule(this);
            after.run();
        }).show();
    }

    private void showPrayer() {
        LinearLayout outer = page("مواقيت الصلاة");
        ScrollView scroll = new ScrollView(this);
        outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root);
        root.addView(pill("المدينة: " + CITIES[city()] + " (تغيير)", card(), fg(),
                v -> chooseCity(this::showPrayer)), margins(-1, -2, 0));
        Calendar now = Calendar.getInstance();
        double zone = TimeZone.getDefault().getOffset(now.getTimeInMillis()) / 3600000.0;
        double[] t = PrayerCalc.times(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH), COORDS[city()][0], COORDS[city()][1], zone);
        String[] names = { "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء" };
        for (int i = 0; i < names.length; i++) {
            int minutes = (int) Math.round(t[i] * 60);
            int h = minutes / 60 % 24, h12 = h % 12 == 0 ? 12 : h % 12;
            TextView line = text(names[i] + "    " + String.format(Locale.US, "%d:%02d", h12, minutes % 60)
                    + (h < 12 ? " ص" : " م"), 22, fg());
            line.setBackground(round(card(), 14));
            root.addView(line, margins(-1, -2, 0));
        }
        root.addView(big("اتجاه القبلة", main(), on(), v -> showQibla()), margins(-1, -2, 0));
        boolean adhan = prefs.getBoolean("adhan", false);
        root.addView(pill(adhan ? "الأذان بالصوت: شغال" : "الأذان بالصوت: متوقف",
                adhan ? main() : card(), adhan ? on() : fg(), v -> toggleAdhan()), margins(-1, -2, 0));
        LinearLayout test = row();
        tile(test, "تجربة الأذان", v -> testAdhan());
        tile(test, "إيقاف", v -> stopAudio());
        root.addView(test);
        root.addView(text("طريقة الهيئة المصرية للمساحة. راجعها مع أذان منطقتك.", 13, muted()));
    }

    private void toggleAdhan() {
        boolean on = !prefs.getBoolean("adhan", false);
        prefs.edit().putBoolean("adhan", on).apply();
        if (on && Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[] { "android.permission.POST_NOTIFICATIONS" }, 1);
        Adhan.schedule(this);
        showPrayer();
        // أندرويد 12 وما بعده يحتاج موافقة حتى يأتي التنبيه في موعده بالضبط
        if (on && Build.VERSION.SDK_INT >= 31
                && !((AlarmManager) getSystemService(ALARM_SERVICE)).canScheduleExactAlarms())
            new AlertDialog.Builder(this)
                    .setMessage("اسمح بالمنبهات الدقيقة حتى يؤذن في الموعد بالضبط.")
                    .setPositiveButton("فتح الإعدادات", (d, w) -> startActivity(new Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + getPackageName()))))
                    .setNegativeButton("لاحقاً", null).show();
    }

    private void testAdhan() {
        stopAudio();
        int sound = getResources().getIdentifier("adhan", "raw", getPackageName());
        if (sound != 0) player = MediaPlayer.create(this, sound);
        if (player != null) player.start(); else toast("ملف الأذان غير موجود في هذه النسخة");
    }

    // مكتبة القرّاء من mp3quran.net
    private void showReciters() {
        stopAudio();
        LinearLayout root = page("مكتبة القرّاء");
        final int id = screenId;
        EditText search = new EditText(this);
        search.setHint("ابحث باسم القارئ");
        search.setTextColor(fg());
        search.setHintTextColor(muted());
        search.setSingleLine(true);
        search.setPadding(dp(20), dp(12), dp(20), dp(12));
        search.setBackground(round(card(), 24));
        root.addView(search, margins(-1, -2, 0));
        final ListView list = list(root);
        final List<String> names = new ArrayList<>(), folders = new ArrayList<>(),
                servers = new ArrayList<>(), suras = new ArrayList<>();
        final List<Integer> shown = new ArrayList<>();
        final Runnable filter = () -> {
            String q = normalize(search.getText().toString());
            shown.clear();
            List<String> rows = new ArrayList<>();
            for (int i = 0; i < names.size(); i++)
                if (normalize(names.get(i)).contains(q)) {
                    shown.add(i);
                    boolean saved = Library.file(this, folders.get(i)).exists();
                    rows.add(names.get(i) + (saved ? "\nفيه تلاوات منزّلة" : ""));
                }
            list.setAdapter(adapter(rows, 18));
        };
        final Runnable fill = () -> {
            names.clear(); folders.clear(); servers.clear(); suras.clear();
            try {
                JSONArray readers = new JSONObject(prefs.getString("reciters", "{}")).getJSONArray("reciters");
                for (int i = 0; i < readers.length(); i++) {
                    JSONObject r = readers.getJSONObject(i);
                    JSONArray m = r.getJSONArray("moshaf");
                    for (int k = 0; k < m.length(); k++) {
                        JSONObject one = m.getJSONObject(k);
                        names.add(r.getString("name") + " - " + one.getString("name"));
                        folders.add("reciters/" + r.getInt("id") + "-" + one.getInt("id"));
                        servers.add(one.getString("server"));
                        suras.add(one.getString("surah_list"));
                    }
                }
            } catch (JSONException e) {
                // لا توجد قائمة محفوظة بعد
            }
            filter.run();
        };
        fill.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { filter.run(); }
        });
        list.setOnItemClickListener((p, v, pos, ignored) -> {
            int i = shown.get(pos);
            showReciter(names.get(i), folders.get(i), servers.get(i), suras.get(i));
        });
        new Thread(() -> {
            final String json = fetch(RECITERS_API);
            runOnUiThread(() -> {
                if (id != screenId) return;
                if (json != null) {
                    prefs.edit().putString("reciters", json).apply();
                    fill.run();
                } else if (names.isEmpty()) toast("أول مرة تحتاج إنترنت لتحميل قائمة القرّاء");
            });
        }).start();
    }

    private void showReciter(String name, String folder, String server, String surahList) {
        stopAudio();
        LinearLayout root = page(name);
        final int id = screenId;
        final List<String> files = new ArrayList<>(), urls = new ArrayList<>(), labels = new ArrayList<>();
        for (String part : surahList.split(",")) {
            int n;
            try { n = Integer.parseInt(part.trim()); } catch (NumberFormatException e) { continue; }
            if (n < 1 || n > 114) continue;
            String mp3 = String.format(Locale.US, "%03d.mp3", n);
            files.add(folder + "/" + mp3);
            urls.add(server + (server.endsWith("/") ? "" : "/") + mp3);
            labels.add("سورة " + NAMES[n - 1]);
        }
        final TextView status = text("اضغط على سورة للاستماع", 14, fg());
        status.setGravity(Gravity.CENTER);
        final TextView count = text("", 14, fg());
        count.setGravity(Gravity.CENTER);
        root.addView(count);
        root.addView(status);
        LinearLayout first = row();
        tile(first, "معاينة", v -> { if (!files.isEmpty()) playQueue(files, urls, labels, 0, status, false); });
        tile(first, "إيقاف", v -> { stopAudio(); status.setText("متوقف"); });
        root.addView(first);
        LinearLayout second = row();
        tile(second, "تنزيل المصحف كاملاً", v -> new AlertDialog.Builder(this)
                .setMessage("سيتم تنزيل " + files.size() + " سورة. الحجم كبير وقد يتجاوز 1 جيجا، ويفضل الواي فاي.")
                .setPositiveButton("تنزيل", (d, w) -> Library.download(this, files, urls))
                .setNegativeButton("إلغاء", null).show());
        tile(second, "حذف التلاوة", v -> new AlertDialog.Builder(this)
                .setMessage("حذف كل ما تم تنزيله لهذا القارئ؟")
                .setPositiveButton("حذف", (d, w) -> {
                    stopAudio();
                    Library.delete(this, files);
                    Library.file(this, folder).delete();
                })
                .setNegativeButton("إلغاء", null).show());
        root.addView(second);
        ListView list = list(root);
        list.setAdapter(adapter(labels, 18));
        list.setOnItemClickListener((p, v, pos, x) -> playQueue(files, urls, labels, pos, status, true));
        final Runnable progress = new Runnable() {
            @Override public void run() {
                if (id != screenId) return;
                count.setText("المنزّل: " + Library.ready(MainActivity.this, files).size() + " من " + files.size());
                handler.postDelayed(this, 2000);
            }
        };
        progress.run();
    }

    // يشغل الملف المنزّل إن وجد، وإلا من الإنترنت، ثم ينتقل للتالي
    private void playQueue(List<String> files, List<String> urls, List<String> labels, int at,
            TextView status, boolean goOn) {
        stopAudio();
        boolean bundled = urls.get(at) == null;
        boolean local = bundled || Library.ready(this, Collections.singletonList(files.get(at))).size() == 1;
        status.setText("جاري التشغيل: " + labels.get(at));
        try {
            player = new MediaPlayer();
            if (bundled) {
                try (android.content.res.AssetFileDescriptor f = getAssets().openFd(files.get(at))) {
                    player.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
                }
            } else {
                player.setDataSource(local ? Library.file(this, files.get(at)).getAbsolutePath() : urls.get(at));
            }
            player.setOnPreparedListener(m -> {
                m.start();
                status.setText(labels.get(at) + (local ? " (بدون إنترنت)" : " (من الإنترنت)"));
            });
            player.setOnCompletionListener(m -> {
                if (goOn && at + 1 < files.size()) playQueue(files, urls, labels, at + 1, status, true);
                else status.setText("انتهى التشغيل");
            });
            player.setOnErrorListener((m, what, extra) -> {
                stopAudio();
                status.setText("تعذر التشغيل. تأكد من الإنترنت.");
                return true;
            });
            player.prepareAsync();
        } catch (IOException e) {
            stopAudio();
            status.setText("تعذر التشغيل");
        }
    }

    private void showAudioAzkar() {
        stopAudio();
        LinearLayout root = page("الأذكار بالصوت");
        final List<String> files = new ArrayList<>(), urls = new ArrayList<>(),
                labels = new ArrayList<>(), rows = new ArrayList<>();
        for (String line : lines("azkar_audio.txt")) {
            String[] p = line.split("\\|", 3);
            if (p.length < 3) continue;
            files.add("adhkar/" + p[0] + ".ogg");
            urls.add(null); // مدمج داخل التطبيق
            labels.add("الذكر " + (labels.size() + 1));
            rows.add(p[2] + "\nالتكرار: " + p[1]);
        }
        final TextView status = text("بدون إنترنت، بصيغة الصباح. الأذكار بصوت آلي (ClArTTS، CC BY 4.0) والآيات بصوت العفاسي.", 13, fg());
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        LinearLayout controls = row();
        tile(controls, "تشغيل الكل", v -> { if (!files.isEmpty()) playQueue(files, urls, labels, 0, status, true); });
        tile(controls, "إيقاف", v -> { stopAudio(); status.setText("متوقف"); });
        root.addView(controls);
        ListView list = list(root);
        list.setAdapter(adapter(rows, 20));
        list.setOnItemClickListener((p, v, pos, x) -> playQueue(files, urls, labels, pos, status, true));
    }

    private void showQibla() {
        LinearLayout root = page("القبلة");
        qiblaOpen = true;
        root.addView(pill("المدينة: " + CITIES[city()] + " (تغيير)", card(), fg(),
                v -> chooseCity(this::showQibla)), margins(-1, -2, 0));
        final double lat = COORDS[city()][0], lng = COORDS[city()][1];
        final float target = (float) PrayerCalc.qibla(lat, lng);
        root.addView(text("امسك الموبايل مستوي، ولف لحد ما السهم يشير لأعلى.", 16, fg()));
        // سهم طويل وكبير داخل دائرة
        final ImageView arrow = new ImageView(this);
        arrow.setImageResource(R.drawable.needle);
        arrow.setColorFilter(main());
        root.addView(arrow, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(text("القبلة على " + Math.round(target) + " درجة من الشمال", 16, muted()));

        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        Sensor sensor = sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (sensor == null) {
            arrow.setVisibility(View.GONE);
            root.addView(text("موبايلك لا يدعم البوصلة، استخدم الدرجة مع أي بوصلة.", 16, fg()));
            return;
        }
        final float north = new GeomagneticField((float) lat, (float) lng, 0, System.currentTimeMillis())
                .getDeclination();
        compass = new SensorEventListener() {
            public void onSensorChanged(SensorEvent event) {
                float[] matrix = new float[9], angles = new float[3];
                SensorManager.getRotationMatrixFromVector(matrix, event.values);
                SensorManager.getOrientation(matrix, angles);
                arrow.setRotation(target - ((float) Math.toDegrees(angles[0]) + north));
            }
            public void onAccuracyChanged(Sensor x, int accuracy) {}
        };
        sensors.registerListener(compass, sensor, SensorManager.SENSOR_DELAY_UI);
    }

    private void stopCompass() {
        if (compass != null) { sensors.unregisterListener(compass); compass = null; }
    }

    private void showDhikr() {
        LinearLayout root = page("الأذكار والتسبيح");
        final TextView remind = pill(remindLabel(), card(), fg(), null);
        remind.setOnClickListener(v -> {
            int hours = prefs.getInt("remind", 0);
            hours = hours == 0 ? 1 : hours == 1 ? 3 : hours == 3 ? 6 : 0;
            if (hours > 0 && Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[] { "android.permission.POST_NOTIFICATIONS" }, 1);
            prefs.edit().putInt("remind", hours).apply();
            Reminder.schedule(this, hours);
            remind.setText(remindLabel());
        });
        root.addView(remind, margins(-1, -2, 0));
        root.addView(pill("أذكار الصباح والمساء بالصوت", main(), on(), v -> showAudioAzkar()), margins(-1, -2, 0));
        LinearLayout times = row();
        tile(times, "أذكار الصباح", v -> showAzkar("صباح"));
        tile(times, "أذكار المساء", v -> showAzkar("مساء"));
        root.addView(times);
        root.addView(text("اضغط على الذكر للعدّ، ومطولاً لتصفير العداد.", 14, muted()));
        final List<String> rows = new ArrayList<>();
        for (int i = 0; i < DHIKR.length; i++) rows.add(DHIKR[i] + "\n" + prefs.getInt("dhikr" + i, 0));
        ListView list = list(root);
        final ArrayAdapter<String> items = adapter(rows, 22);
        list.setAdapter(items);
        list.setOnItemClickListener((p, v, pos, id) -> {
            int n = prefs.getInt("dhikr" + pos, 0) + 1;
            prefs.edit().putInt("dhikr" + pos, n).apply();
            rows.set(pos, DHIKR[pos] + "\n" + n);
            items.notifyDataSetChanged();
        });
        list.setOnItemLongClickListener((p, v, pos, id) -> {
            prefs.edit().remove("dhikr" + pos).apply();
            rows.set(pos, DHIKR[pos] + "\n0");
            items.notifyDataSetChanged();
            return true;
        });
    }

    private void showReview() {
        LinearLayout root = page("المراجعة");
        final List<Integer> suras = memorized();
        if (suras.isEmpty()) {
            root.addView(text("افتح أي سورة حفظتها واضغط «حفظتها».", 18, fg()));
            return;
        }
        root.addView(text("الأقدم مراجعةً أولاً. اضغط للتسميع، ومطولاً للحذف.", 14, muted()));
        List<String> rows = new ArrayList<>();
        for (int n : suras) {
            long days = today() - prefs.getLong("rev" + n, 0);
            rows.add("سورة " + NAMES[n - 1] + (days == 0 ? "\nراجعتها اليوم" : "\nمن " + days + " يوم"));
        }
        ListView list = list(root);
        list.setAdapter(adapter(rows, 20));
        list.setOnItemClickListener((p, v, pos, id) -> showSura(suras.get(pos), 1, true));
        list.setOnItemLongClickListener((p, v, pos, id) -> {
            prefs.edit().remove("rev" + suras.get(pos)).apply();
            showReview();
            return true;
        });
    }

    private String place(int index) {
        Aya a = all.get(index);
        return "سورة " + NAMES[a.sura - 1] + " آية " + a.num;
    }

    private void showKhatma() {
        LinearLayout root = page("خطة الختمة");
        final int days = prefs.getInt("khDays", 0), done = prefs.getInt("khDone", 0);
        if (days == 0 || done >= all.size()) {
            root.addView(text(done >= all.size() && days > 0 ? "مبارك، أتممت الختمة!" : "عايز تختم في كام يوم؟", 20, fg()));
            final EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setHint("30");
            input.setTextColor(fg());
            input.setHintTextColor(muted());
            root.addView(input, margins(-1, -2, 0));
            root.addView(pill("ابدأ الختمة", main(), on(), v -> {
                String value = input.getText().toString();
                int n = 30;
                if (value.length() > 0) n = value.length() > 4 ? 0 : Integer.parseInt(value);
                if (n < 1) { toast("اكتب عدد أيام صحيح"); return; }
                prefs.edit().putInt("khDays", n).putInt("khDone", 0)
                        .putLong("khStart", today()).remove("khLast").apply();
                showKhatma();
            }), margins(-1, -2, 0));
            return;
        }

        root.addView(text("أنجزت " + (done * 100 / all.size()) + "٪ من المصحف", 22, fg()));
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(ColorStateList.valueOf(main()));
        bar.setMax(all.size());
        bar.setProgress(done);
        root.addView(bar, margins(-1, -2, 0));

        if (prefs.getLong("khLast", -1) == today()) {
            root.addView(text("تم ورد النهارده، نكمل بكرة إن شاء الله.", 18, fg()));
        } else {
            long left = Math.max(1, days - (today() - prefs.getLong("khStart", today())));
            int amount = (int) ((all.size() - done + left - 1) / left);
            final int end = Math.min(all.size(), done + amount);
            root.addView(text("ورد النهارده\nمن " + place(done) + "\nإلى " + place(end - 1), 20, fg()));
            root.addView(pill("اقرأ الورد", main(), on(),
                    v -> showSura(all.get(done).sura, all.get(done).num)), margins(-1, -2, 0));
            root.addView(pill("خلصت ورد النهارده", card(), fg(), v -> {
                prefs.edit().putInt("khDone", end).putLong("khLast", today()).apply();
                showKhatma();
            }), margins(-1, -2, 0));
        }
        root.addView(pill("خطة جديدة", card(), fg(), v ->
            new AlertDialog.Builder(this)
                .setMessage("تمسح الخطة الحالية؟")
                .setPositiveButton("مسح", (d, w) -> {
                    prefs.edit().remove("khDays").remove("khDone").remove("khLast").apply();
                    showKhatma();
                })
                .setNegativeButton("إلغاء", null)
                .show()), margins(-1, -2, 0));
    }

    private void playSura(int sura) {
        stopAudio();
        showPlayer(sura);
        toggleAudio(sura, play);
    }

    private void toggleAudio(int sura, TextView play) {
        if (player != null) {
            if (player.isPlaying()) { player.pause(); play.setText("تشغيل"); }
            else { player.start(); play.setText("إيقاف"); }
            return;
        }
        try (android.content.res.AssetFileDescriptor f =
                 getAssets().openFd(String.format(Locale.US, "audio/%03d.ogg", sura))) {
            player = new MediaPlayer();
            player.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            player.prepare();
            player.setOnCompletionListener(m -> {
                if (repeat) { player.seekTo(0); player.start(); }
                else if (onPlayer && sura < 114) playSura(sura + 1);
                else play.setText("تشغيل");
            });
            player.start();
            playingSura = sura;
            play.setText("إيقاف");
            seek.setMax(player.getDuration());
            total.setText(clock(player.getDuration()));
            handler.post(tick);
        } catch (IOException e) {
            stopAudio();
            toast("ملف الصوت غير موجود، راجع ملف README");
        }
    }

    private void stopAudio() {
        handler.removeCallbacks(tick);
        playingSura = 0;
        radioName = null;
        radioRequest++;
        if (player != null) { player.release(); player = null; }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override protected void onPause() {
        stopCompass();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        // أعد تشغيل البوصلة لو كانت شاشة القبلة مفتوحة
        if (qiblaOpen) showQibla();
    }

    @Override public void onBackPressed() {
        if (inSura) showHome(); else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        stopAudio();
        handler.removeCallbacks(sleepStop);
        handler.removeCallbacks(rotate);
        super.onDestroy();
    }
}
