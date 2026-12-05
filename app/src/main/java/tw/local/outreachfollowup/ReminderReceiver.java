package tw.local.outreachfollowup;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Reminds once a day at about 9:00 when someone is due. */
public class ReminderReceiver extends BroadcastReceiver {
    private static final String REMIND = "tw.local.outreachfollowup.REMIND";

    @Override
    public void onReceive(Context c, Intent intent) {
        if (REMIND.equals(intent.getAction())) notifyDue(c);
        schedule(c);
    }

    static void schedule(Context c) {
        LocalDateTime next = LocalDateTime.now().with(LocalTime.of(9, 0));
        if (!next.isAfter(LocalDateTime.now())) next = next.plusDays(1);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0,
                new Intent(c, ReminderReceiver.class).setAction(REMIND),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), pi);
    }

    private static void notifyDue(Context c) {
        JSONArray list = Store.load(c);
        int due = 0;
        for (int i = 0; i < list.length(); i++) {
            if (Store.isDue(list.optJSONObject(i))) due++;
        }
        if (due == 0) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "due", "Follow-up reminders", NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        nm.notify(1, new Notification.Builder(c, "due")
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Outreach Follow Up")
                .setContentText(due == 1 ? "1 person to follow up today"
                        : due + " people to follow up today")
                .setContentIntent(open)
                .setAutoCancel(true)
                .build());
    }
}
