package com.example.quran;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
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

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("quran", MODE_PRIVATE);
        night = prefs.getBoolean("night", false);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        try {
            load();
            showHome();
        } catch (Exception e) {
            TextView t = text("ملف المصحف ناقص أو غير كامل.\nراجع ملف README.\n" + e.getMessage(), 18);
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

    private int fg() { return night ? Color.rgb(230, 225, 210) : Color.rgb(30, 30, 30); }
    private int bg() { return night ? Color.rgb(18, 18, 18) : Color.rgb(253, 249, 238); }

    private TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(fg());
        t.setPadding(32, 24, 32, 24);
        return t;
    }

    private Button button(String s, View.OnClickListener l) {
        Button x = new Button(this);
        x.setText(s);
        x.setOnClickListener(l);
        return x;
    }

    private LinearLayout screen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        setContentView(root);
        return root;
    }

    private ArrayAdapter<String> adapter(List<String> items, final int size) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items) {
            @Override public View getView(int pos, View v, ViewGroup parent) {
                TextView t = (TextView) super.getView(pos, v, parent);
                t.setTextColor(fg());
                t.setTextSize(size);
                t.setPadding(32, 24, 32, 24);
                return t;
            }
        };
    }

    private void showHome() {
        inSura = false;
        stopAudio();
        LinearLayout root = screen();

        root.addView(button(night ? "الوضع النهاري" : "الوضع الليلي", v -> {
            night = !night;
            prefs.edit().putBoolean("night", night).apply();
            showHome();
        }));
        final int ms = prefs.getInt("markSura", 0), ma = prefs.getInt("markAya", 0);
        if (ms > 0) root.addView(button("متابعة: " + NAMES[ms - 1] + " آية " + ma, v -> showSura(ms, ma)));

        EditText search = new EditText(this);
        search.setHint("ابحث في الآيات");
        search.setTextColor(fg());
        search.setHintTextColor(Color.GRAY);
        search.setSingleLine(true);
        root.addView(search);

        ListView list = new ListView(this);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        final List<Aya> results = new ArrayList<>();
        final Runnable refresh = () -> {
            String q = normalize(search.getText().toString());
            results.clear();
            List<String> rows = new ArrayList<>();
            if (q.length() < 2) {
                for (int i = 0; i < NAMES.length; i++) rows.add((i + 1) + ". " + NAMES[i]);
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
        root.addView(text("سورة " + NAMES[sura - 1], 24));
        if (sura >= 67) { // الصوت لجزء تبارك وجزء عم فقط
            Button play = button("تشغيل التلاوة", null);
            play.setOnClickListener(v -> toggleAudio(sura, play));
            root.addView(play);
        }
        root.addView(text("اضغط مطولاً على آية لحفظ العلامة", 13));

        List<String> rows = new ArrayList<>();
        for (Aya a : all) if (a.sura == sura) rows.add(a.text + " ﴿" + a.num + "﴾");
        ListView list = new ListView(this);
        list.setAdapter(adapter(rows, 24));
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setSelection(aya - 1);
        list.setOnItemLongClickListener((p, v, pos, id) -> {
            prefs.edit().putInt("markSura", sura).putInt("markAya", pos + 1).apply();
            toast("تم حفظ العلامة");
            return true;
        });
    }

    private void toggleAudio(int sura, Button play) {
        if (player != null) {
            if (player.isPlaying()) { player.pause(); play.setText("تشغيل التلاوة"); }
            else { player.start(); play.setText("إيقاف مؤقت"); }
            return;
        }
        try (android.content.res.AssetFileDescriptor f =
                 getAssets().openFd(String.format(Locale.US, "audio/%03d.ogg", sura))) {
            player = new MediaPlayer();
            player.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            player.prepare();
            player.setOnCompletionListener(m -> play.setText("تشغيل التلاوة"));
            player.start();
            play.setText("إيقاف مؤقت");
        } catch (IOException e) {
            stopAudio();
            toast("ملف الصوت غير موجود، راجع ملف README");
        }
    }

    private void stopAudio() {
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
