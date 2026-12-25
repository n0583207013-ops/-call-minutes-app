package il.minutes;

import android.content.*;
import android.database.Cursor;
import android.provider.CallLog.Calls;
import java.util.*;

/** Keeps its own copy of outgoing calls, because the phone's call log is limited. */
class Store {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("m", 0); }

    static void sync(Context c) {
        Set<String> all = new HashSet<>(prefs(c).getStringSet("calls", new HashSet<String>()));
        Cursor q = c.getContentResolver().query(Calls.CONTENT_URI,
                new String[]{Calls.DATE, Calls.DURATION, Calls.CACHED_NAME, Calls.NUMBER},
                Calls.TYPE + "=" + Calls.OUTGOING_TYPE + " AND " + Calls.DURATION + ">0", null, null);
        if (q == null) return;
        long oldest = System.currentTimeMillis() - 70L * 24 * 3600 * 1000;
        while (q.moveToNext()) {
            String who = q.getString(2);
            if (who == null || who.length() == 0) who = q.getString(3);
            if (q.getLong(0) > oldest)
                all.add(q.getLong(0) + "\t" + q.getLong(1) + "\t" + String.valueOf(who).replace('\t', ' '));
        }
        q.close();
        // one entry per call start time (a contact name may change later)
        Map<String, String> unique = new HashMap<>();
        for (String s : all) {
            String date = s.split("\t")[0];
            if (Long.parseLong(date) > oldest) unique.put(date, s);
        }
        prefs(c).edit().putStringSet("calls", new HashSet<>(unique.values())).commit();
    }

    /** Midnight of the most recent reset day. Day 31 means the last day in shorter months. */
    static long cycleStart(int day) {
        Calendar now = Calendar.getInstance();
        Calendar s = (Calendar) now.clone();
        s.set(Calendar.HOUR_OF_DAY, 0); s.set(Calendar.MINUTE, 0);
        s.set(Calendar.SECOND, 0); s.set(Calendar.MILLISECOND, 0);
        s.set(Calendar.DAY_OF_MONTH, 1);
        s.set(Calendar.DAY_OF_MONTH, Math.min(day, s.getActualMaximum(Calendar.DAY_OF_MONTH)));
        if (s.after(now)) {
            s.set(Calendar.DAY_OF_MONTH, 1);
            s.add(Calendar.MONTH, -1);
            s.set(Calendar.DAY_OF_MONTH, Math.min(day, s.getActualMaximum(Calendar.DAY_OF_MONTH)));
        }
        return s.getTimeInMillis();
    }
}
