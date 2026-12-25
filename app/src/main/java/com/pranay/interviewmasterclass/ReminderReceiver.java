package com.pranay.interviewmasterclass;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    static final String ACTION_KNOWN = "com.pranay.interviewmasterclass.KNOWN";
    static final String ACTION_SNOOZE = "com.pranay.interviewmasterclass.SNOOZE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_KNOWN.equals(intent.getAction())) Reminder.markKnown(context, intent.getStringExtra("q"));
        else if (intent != null && ACTION_SNOOZE.equals(intent.getAction())) Reminder.snooze(context);
        else Reminder.notifyNow(context);
    }
}
