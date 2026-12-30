package com.example.quran;

// حساب المواقيت بدون إنترنت بطريقة الهيئة المصرية للمساحة (الفجر 19.5، العشاء 17.5)
public final class PrayerCalc {
    private static double sin(double d) { return Math.sin(Math.toRadians(d)); }
    private static double cos(double d) { return Math.cos(Math.toRadians(d)); }
    private static double fix(double a, double m) { a %= m; return a < 0 ? a + m : a; }

    // { ميل الشمس، معادلة الزمن بالساعات }
    private static double[] sun(double jd) {
        double d = jd - 2451545.0;
        double g = fix(357.529 + 0.98560028 * d, 360), q = fix(280.459 + 0.98564736 * d, 360);
        double l = fix(q + 1.915 * sin(g) + 0.020 * sin(2 * g), 360), e = 23.439 - 0.00000036 * d;
        double ra = fix(Math.toDegrees(Math.atan2(cos(e) * sin(l), cos(l))) / 15, 24);
        double eq = q / 15 - ra;
        if (eq > 12) eq -= 24;
        if (eq < -12) eq += 24;
        return new double[] { Math.toDegrees(Math.asin(sin(e) * sin(l))), eq };
    }

    private static double angle(double deg, double lat, double decl) {
        double x = (-sin(deg) - sin(decl) * sin(lat)) / (cos(decl) * cos(lat));
        return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, x)))) / 15;
    }

    /** الفجر، الشروق، الظهر، العصر، المغرب، العشاء — بالساعات حسب التوقيت المحلي */
    public static double[] times(int year, int month, int day, double lat, double lng, double zone) {
        if (month <= 2) { year--; month += 12; }
        int a = year / 100;
        double jd = Math.floor(365.25 * (year + 4716)) + Math.floor(30.6001 * (month + 1))
                + day + 2 - a + a / 4 - 1524.5 - lng / 360;
        double[] s = sun(jd + 0.5);
        double decl = s[0], noon = 12 - s[1] + zone - lng / 15;
        double asrAlt = Math.toDegrees(Math.atan(1 / (1 + Math.tan(Math.toRadians(Math.abs(lat - decl))))));
        return new double[] {
            noon - angle(19.5, lat, decl), noon - angle(0.833, lat, decl), noon,
            noon + angle(-asrAlt, lat, decl), noon + angle(0.833, lat, decl), noon + angle(17.5, lat, decl) };
    }

    /** اتجاه القبلة بالدرجات من الشمال */
    public static double qibla(double lat, double lng) {
        double dl = 39.8262 - lng, k = 21.4225;
        return fix(Math.toDegrees(Math.atan2(sin(dl),
                cos(lat) * Math.tan(Math.toRadians(k)) - sin(lat) * cos(dl))), 360);
    }
}
