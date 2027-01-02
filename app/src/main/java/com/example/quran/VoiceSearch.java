package com.example.quran;

import java.util.*;

/** مطابقة ما سمعه الهاتف مع الآيات، وتتسامح مع اختلاف الرسم وبعض الأخطاء */
final class VoiceSearch {
    private VoiceSearch() {}

    static String key(String s) {
        return s.replaceAll("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640ء]", "")
                .replace('ؤ', 'و').replace('ئ', 'ي').replace('ى', 'ي').replace('ة', 'ه')
                .replaceAll("[أإآٱا]", "").replaceAll("\\s+", " ").trim();
    }

    /** أرقام أقرب الآيات (بالترتيب)، keys هي نصوص الآيات بعد key() */
    static List<Integer> rank(List<String> keys, List<String> heard, int limit) {
        final int[] score = new int[keys.size()];
        for (String spoken : heard) {
            String q = key(spoken);
            if (q.length() < 2) continue;
            String[] words = q.split(" ");
            int need = (words.length * 3 + 4) / 5; // ستون بالمئة من الكلمات على الأقل
            for (int i = 0; i < keys.size(); i++) {
                String aya = " " + keys.get(i) + " ";
                int found = 0;
                for (String w : words) if (aya.contains(" " + w + " ")) found++;
                boolean phrase = aya.contains(" " + q + " ");
                if (!phrase && found < need) continue;
                int coverage = Math.min(99, q.length() * 100 / aya.length());
                int s = (phrase ? 100000 : 0) + found * 100 / words.length * 100 + coverage;
                score[i] = Math.max(score[i], s);
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < score.length; i++) if (score[i] > 0) out.add(i);
        Collections.sort(out, (a, b) -> score[b] - score[a]);
        return out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
    }
}
