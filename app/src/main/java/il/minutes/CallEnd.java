package il.minutes;

import android.content.*;
import android.os.Handler;
import android.telephony.TelephonyManager;

public class CallEnd extends BroadcastReceiver {
    @Override public void onReceive(final Context c, Intent i) {
        if (!TelephonyManager.EXTRA_STATE_IDLE.equals(i.getStringExtra(TelephonyManager.EXTRA_STATE))) return;
        final PendingResult r = goAsync();
        // wait for the system to write the call to the log
        new Handler().postDelayed(new Runnable() {
            public void run() {
                try { Store.sync(c); } catch (Exception ignored) { }
                r.finish();
            }
        }, 3000);
    }
}
