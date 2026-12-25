package com.pranay.interviewmasterclass;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import org.json.JSONArray;

/** Home screen widget: shows the question of the day, a tap opens it in the app. */
public class QuestionWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        String question = "Open Interview Masterclass and switch on the daily question to see it here.";
        try {
            String raw = Reminder.prefs(context).getString("list", null);
            if (raw != null) {
                JSONArray list = new JSONArray(raw);
                if (list.length() > 0) {
                    int idx = (int) ((System.currentTimeMillis() / 86400000L) % list.length());
                    question = list.getJSONArray(idx).getString(0);
                }
            }
        } catch (Exception ignored) {
            // keep the default text
        }
        Intent open = new Intent(context, MainActivity.class);
        open.putExtra("q", question);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 3, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_question);
            v.setTextViewText(R.id.wq_text, question);
            v.setOnClickPendingIntent(R.id.wq_root, pi);
            manager.updateAppWidget(id, v);
        }
    }
}
