package il.minutes;

import android.app.*;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    private ListView list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        list = new ListView(this);
        list.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> a, View v, int pos, long id) {
                if (pos == 1) askDay();
            }
        });
        setContentView(list);
    }

    @Override protected void onResume() { super.onResume(); show(); }

    private static String time(long sec) {
        return String.format(Locale.US, "%d:%02d", sec / 60, sec % 60);
    }

    private void show() {
        String error = null;
        try { Store.sync(this); } catch (Exception e) { error = "אין גישה ליומן השיחות"; }
        int day = Store.prefs(this).getInt("day", 1);
        long start = Store.cycleStart(day), total = 0;
        List<String> calls = new ArrayList<>(Store.prefs(this).getStringSet("calls", new HashSet<String>()));
        Collections.sort(calls, Collections.reverseOrder());
        List<String> rows = new ArrayList<>();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM HH:mm", Locale.US);
        for (String s : calls) {
            String[] p = s.split("\t", 3);
            long date = Long.parseLong(p[0]), sec = Long.parseLong(p[1]);
            if (date < start) continue;
            total += sec;
            rows.add(p[2] + "\n" + f.format(new Date(date)) + "  |  " + time(sec) + " דק׳");
        }
        rows.add(0, "נוצלו: " + time(total) + " דקות\nמאז " + new SimpleDateFormat("dd/MM", Locale.US).format(new Date(start)));
        rows.add(1, "יום איפוס: " + day + " בחודש (לשינוי לחץ)");
        if (error != null) rows.add(2, error);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }

    private void askDay() {
        final EditText in = new EditText(this);
        in.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle("יום איפוס (1-31)").setView(in)
            .setPositiveButton("שמור", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    try {
                        int day = Integer.parseInt(in.getText().toString());
                        if (day < 1 || day > 31) throw new NumberFormatException();
                        Store.prefs(Main.this).edit().putInt("day", day).commit();
                        show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(Main.this, "יש להזין מספר בין 1 ל-31", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("ביטול", null).show();
    }
}
