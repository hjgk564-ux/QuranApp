package com.example.quran;

import android.app.DownloadManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import java.io.File;
import java.util.*;

/** تنزيل الصوتيات بخدمة التنزيل في أندرويد، ثم تعمل بدون إنترنت */
final class Library {
    private Library() {}

    private static DownloadManager manager(Context c) {
        return (DownloadManager) c.getSystemService(Context.DOWNLOAD_SERVICE);
    }

    static File file(Context c, String name) {
        return new File(c.getExternalFilesDir(null), name);
    }

    /** التنزيلات المسجلة: الاسم ثم {رقم التنزيل، حالته} */
    private static Map<String, long[]> downloads(Context c) {
        Map<String, long[]> out = new HashMap<>();
        try (Cursor q = manager(c).query(new DownloadManager.Query())) {
            if (q == null) return out;
            int id = q.getColumnIndex(DownloadManager.COLUMN_ID);
            int title = q.getColumnIndex(DownloadManager.COLUMN_TITLE);
            int status = q.getColumnIndex(DownloadManager.COLUMN_STATUS);
            while (q.moveToNext())
                out.put(q.getString(title), new long[] { q.getLong(id), q.getInt(status) });
        }
        return out;
    }

    /** الملفات المكتملة من القائمة */
    static Set<String> ready(Context c, List<String> names) {
        Map<String, long[]> all = downloads(c);
        Set<String> out = new HashSet<>();
        for (String name : names) {
            long[] d = all.get(name);
            if (file(c, name).length() > 0 && (d == null || d[1] == DownloadManager.STATUS_SUCCESSFUL))
                out.add(name);
        }
        return out;
    }

    /** ينزّل الناقص فقط، ويعيد المحاولة للفاشل */
    static void download(Context c, List<String> names, List<String> urls) {
        Map<String, long[]> all = downloads(c);
        Set<String> done = ready(c, names);
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            if (done.contains(name)) continue;
            long[] d = all.get(name);
            if (d != null) {
                if (d[1] != DownloadManager.STATUS_FAILED && d[1] != DownloadManager.STATUS_SUCCESSFUL) continue;
                manager(c).remove(d[0]);
            }
            file(c, name).delete();
            file(c, name).getParentFile().mkdirs();
            manager(c).enqueue(new DownloadManager.Request(Uri.parse(urls.get(i)))
                    .setTitle(name)
                    .setDestinationInExternalFilesDir(c, null, name));
        }
    }

    static void delete(Context c, List<String> names) {
        Map<String, long[]> all = downloads(c);
        for (String name : names) {
            long[] d = all.get(name);
            if (d != null) manager(c).remove(d[0]);
            file(c, name).delete();
        }
    }
}
