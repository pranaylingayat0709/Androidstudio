package com.pranay.interviewmasterclass;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;

import java.util.Calendar;

/** Daily "question of the day" notification. The question list is saved by the page when the reminder is switched on. */
final class Reminder {
    static final String CHANNEL = "daily_question";
    private static final String PREFS = "im_reminder";

    private Reminder() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void save(Context c, boolean enabled, int hour, int minute, String listJson) {
        SharedPreferences.Editor e = prefs(c).edit().putBoolean("enabled", enabled).putInt("h", hour).putInt("m", minute);
        if (listJson != null && listJson.length() > 2) e.putString("list", listJson);
        e.apply();
        try {
            android.appwidget.AppWidgetManager m = android.appwidget.AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new android.content.ComponentName(c, QuestionWidget.class));
            if (ids.length > 0) new QuestionWidget().onUpdate(c, m, ids);
        } catch (Exception ignored) { }
        if (enabled) schedule(c); else cancel(c);
    }

    private static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("enabled", false)) return;
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, p.getInt("h", 8));
        t.set(Calendar.MINUTE, p.getInt("m", 0));
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        if (t.getTimeInMillis() <= System.currentTimeMillis()) t.add(Calendar.DAY_OF_YEAR, 1);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), AlarmManager.INTERVAL_DAY, alarmIntent(c));
    }

    /** One-off reminder one hour from now, used by the "Remind me in 1 hour" button. */
    static void snooze(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, 5, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 3600000L, pi);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(7);
    }

    /** Remembers a question the user marked as known from the notification; the page applies it on next launch. */
    static void markKnown(Context c, String question) {
        if (question == null) return;
        try {
            SharedPreferences p = prefs(c);
            JSONArray a = new JSONArray(p.getString("known", "[]"));
            a.put(question);
            p.edit().putString("known", a.toString()).apply();
        } catch (Exception ignored) {
            // never crash the receiver
        }
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(7);
    }

    static String takeKnown(Context c) {
        SharedPreferences p = prefs(c);
        String v = p.getString("known", "[]");
        p.edit().remove("known").apply();
        return v;
    }

    /** Same pick the notification and the widget use. */
    static String todayQuestion(Context c) {
        try {
            String raw = prefs(c).getString("list", null);
            if (raw == null) return null;
            JSONArray list = new JSONArray(raw);
            if (list.length() == 0) return null;
            int idx = (int) ((System.currentTimeMillis() / 86400000L) % list.length());
            return list.getJSONArray(idx).getString(0);
        } catch (Exception e) {
            return null;
        }
    }

    static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarmIntent(c));
    }

    static void notifyNow(Context c) {
        try {
            String raw = prefs(c).getString("list", null);
            if (raw == null) return;
            JSONArray list = new JSONArray(raw);
            if (list.length() == 0) return;
            int idx = (int) ((System.currentTimeMillis() / 86400000L) % list.length());
            JSONArray item = list.getJSONArray(idx);
            String question = item.getString(0);
            String where = item.length() > 1 ? item.getString(1) : "";

            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Daily question", NotificationManager.IMPORTANCE_DEFAULT));
            }
            Intent open = new Intent(c, MainActivity.class);
            open.putExtra("q", question);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(c, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Intent snooze = new Intent(c, ReminderReceiver.class);
            snooze.setAction(ReminderReceiver.ACTION_SNOOZE);
            PendingIntent snoozePi = PendingIntent.getBroadcast(c, 4, snooze, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Intent known = new Intent(c, ReminderReceiver.class);
            known.setAction(ReminderReceiver.ACTION_KNOWN);
            known.putExtra("q", question);
            PendingIntent knownPi = PendingIntent.getBroadcast(c, 6, known, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
            b.setSmallIcon(R.drawable.ic_notify)
                    .setContentTitle("Question of the day")
                    .setContentText(question)
                    .setStyle(new Notification.BigTextStyle().bigText(question + (where.isEmpty() ? "" : "\n" + where)))
                    .setContentIntent(pi)
                    .addAction(new Notification.Action.Builder(null, "Answer now", pi).build())
                    .addAction(new Notification.Action.Builder(null, "I know this", knownPi).build())
                    .addAction(new Notification.Action.Builder(null, "Remind me in 1 hour", snoozePi).build())
                    .setAutoCancel(true);
            nm.notify(7, b.build());
        } catch (Exception ignored) {
            // a bad list or a missing permission must never crash the receiver
        }
    }
}
