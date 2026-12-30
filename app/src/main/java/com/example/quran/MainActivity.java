package com.example.quran;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.io.*;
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
    private TextView play;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() {
            if (player == null) return;
            seek.setProgress(player.getCurrentPosition());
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

    private static final int GREEN = Color.rgb(20, 92, 72);
    private static final int GOLD = Color.rgb(214, 175, 90);

    private int fg() { return night ? Color.rgb(232, 228, 215) : Color.rgb(35, 35, 35); }
    private int bg() { return night ? Color.rgb(16, 22, 20) : Color.rgb(248, 244, 232); }
    private int card() { return night ? Color.rgb(29, 39, 36) : Color.WHITE; }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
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
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        getWindow().setStatusBarColor(GREEN);
        setContentView(root);
        return root;
    }

    private LinearLayout header(LinearLayout root, String title) {
        LinearLayout h = row();
        h.setBackgroundColor(GREEN);
        h.setPadding(dp(8), dp(10), dp(8), dp(10));
        TextView t = text(title, 22, Color.WHITE);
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

    private void showHome() {
        inSura = false;
        stopAudio();
        LinearLayout root = screen();

        LinearLayout h = header(root, "القرآن الكريم");
        h.addView(pill(night ? "نهاري" : "ليلي", GOLD, Color.BLACK, v -> {
            night = !night;
            prefs.edit().putBoolean("night", night).apply();
            showHome();
        }), new LinearLayout.LayoutParams(dp(84), -2));

        final int ms = prefs.getInt("markSura", 0), ma = prefs.getInt("markAya", 0);
        if (ms > 0) root.addView(pill("متابعة القراءة: " + NAMES[ms - 1] + " آية " + ma,
                GREEN, Color.WHITE, v -> showSura(ms, ma)), margins(-1, -2, 0));

        EditText search = new EditText(this);
        search.setHint("ابحث في الآيات");
        search.setTextColor(fg());
        search.setHintTextColor(Color.GRAY);
        search.setSingleLine(true);
        search.setPadding(dp(20), dp(12), dp(20), dp(12));
        search.setBackground(round(card(), 24));
        root.addView(search, margins(-1, -2, 0));

        ListView list = list(root);
        final List<Aya> results = new ArrayList<>();
        final Runnable refresh = () -> {
            String q = normalize(search.getText().toString());
            results.clear();
            List<String> rows = new ArrayList<>();
            if (q.length() < 2) {
                for (int i = 0; i < NAMES.length; i++)
                    rows.add((i + 1) + ".  سورة " + NAMES[i] + (i + 1 >= 67 ? "   ♪" : ""));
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
            if (normalize(search.getText().toString()).length() < 2) showSura(pos + 1, 1);
            else if (pos < results.size()) showSura(results.get(pos).sura, results.get(pos).num);
        });
    }

    private void showSura(int sura, int aya) {
        inSura = true;
        stopAudio();
        LinearLayout root = screen();
        LinearLayout h = header(root, "سورة " + NAMES[sura - 1]);
        h.addView(pill("رجوع", GOLD, Color.BLACK, v -> showHome()), new LinearLayout.LayoutParams(dp(84), -2));

        TextView hint = text("اضغط مطولاً على آية لحفظ العلامة", 13, Color.GRAY);
        hint.setGravity(Gravity.CENTER);
        root.addView(hint);

        List<String> rows = new ArrayList<>();
        for (Aya a : all) if (a.sura == sura) rows.add(a.text + " ﴿" + a.num + "﴾");
        ListView list = list(root);
        list.setAdapter(adapter(rows, 24));
        list.setSelection(aya - 1);
        list.setOnItemLongClickListener((p, v, pos, id) -> {
            prefs.edit().putInt("markSura", sura).putInt("markAya", pos + 1).apply();
            toast("تم حفظ العلامة");
            return true;
        });

        if (sura >= 67) addPlayer(root, sura); // الصوت لجزء تبارك وجزء عم فقط
    }

    private void addPlayer(LinearLayout root, int sura) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(card());
        panel.setPadding(0, dp(8), 0, dp(8));

        seek = new SeekBar(this);
        panel.addView(seek, margins(-1, -2, 0));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                if (fromUser && player != null) player.seekTo(value);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        LinearLayout buttons = row();
        TextView prev = pill("السابقة", bg(), fg(), v -> playSura(sura - 1));
        play = pill("تشغيل", GREEN, Color.WHITE, v -> toggleAudio(sura, play));
        TextView next = pill("التالية", bg(), fg(), v -> playSura(sura + 1));
        prev.setVisibility(sura > 67 ? View.VISIBLE : View.INVISIBLE);
        next.setVisibility(sura < 114 ? View.VISIBLE : View.INVISIBLE);
        buttons.addView(prev, margins(0, -2, 1));
        buttons.addView(play, margins(0, -2, 1.4f));
        buttons.addView(next, margins(0, -2, 1));
        panel.addView(buttons);
        root.addView(panel, new LinearLayout.LayoutParams(-1, -2));
    }

    private void playSura(int sura) {
        showSura(sura, 1);
        toggleAudio(sura, play);
    }

    private void toggleAudio(int sura, TextView play) {
        if (player != null) {
            if (player.isPlaying()) { player.pause(); play.setText("تشغيل"); }
            else { player.start(); play.setText("إيقاف مؤقت"); }
            return;
        }
        try (android.content.res.AssetFileDescriptor f =
                 getAssets().openFd(String.format(Locale.US, "audio/%03d.ogg", sura))) {
            player = new MediaPlayer();
            player.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            player.prepare();
            player.setOnCompletionListener(m -> {
                if (sura < 114) playSura(sura + 1);
                else play.setText("تشغيل");
            });
            player.start();
            play.setText("إيقاف مؤقت");
            seek.setMax(player.getDuration());
            handler.post(tick);
        } catch (IOException e) {
            stopAudio();
            toast("ملف الصوت غير موجود، راجع ملف README");
        }
    }

    private void stopAudio() {
        handler.removeCallbacks(tick);
        if (player != null) { player.release(); player = null; }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override public void onBackPressed() {
        if (inSura) showHome(); else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        stopAudio();
        super.onDestroy();
    }
}
