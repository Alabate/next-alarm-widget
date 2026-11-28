package com.nextalarmwidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.AlarmClock;
import android.text.format.DateFormat;
import android.widget.RemoteViews;

import java.util.Calendar;

/**
 * Home screen widget showing the next scheduled alarm (AlarmManager#getNextAlarmClock).
 * Tapping it opens the alarm list of the default Clock app.
 */
public class NextAlarmWidget extends AppWidgetProvider {

    /** Internal broadcast: refresh at midnight so "Today" / "Tomorrow" stay correct. */
    static final String ACTION_MIDNIGHT_REFRESH = "com.nextalarmwidget.MIDNIGHT_REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context, manager, ids);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (action == null || AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(action)) {
            return; // already handled by onUpdate()
        }
        refreshAll(context);
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(midnightIntent(context));
    }

    /** Updates every instance of the widget. */
    static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, NextAlarmWidget.class));
        if (ids.length > 0) updateAll(context, manager, ids);
    }

    private static void updateAll(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = buildViews(context);
        for (int id : ids) manager.updateAppWidget(id, views);
        scheduleMidnightRefresh(context);
    }

    private static RemoteViews buildViews(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        AlarmManager.AlarmClockInfo next = am != null ? am.getNextAlarmClock() : null;
        return buildViews(context, next != null ? next.getTriggerTime() : null,
                System.currentTimeMillis(), DateFormat.is24HourFormat(context));
    }

    /** Builds the widget views for an alarm time (null when no alarm is set). */
    static RemoteViews buildViews(Context context, Long triggerTime, long now, boolean is24Hour) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_next_alarm);

        if (triggerTime == null) {
            // The icon and "--:--" say it all; the full text is kept for screen readers.
            views.setTextViewText(R.id.alarm_time, context.getString(R.string.no_alarm_short));
            views.setTextViewText(R.id.alarm_day, "");
            views.setContentDescription(R.id.widget_root, context.getString(R.string.no_alarm));
        } else {
            String time = AlarmFormat.time(context, triggerTime, is24Hour);
            String day = AlarmFormat.day(context, triggerTime, now);
            views.setTextViewText(R.id.alarm_time, time);
            views.setTextViewText(R.id.alarm_day, day);
            views.setContentDescription(R.id.widget_root,
                    context.getString(R.string.next_alarm_description, day, time));
        }

        views.setOnClickPendingIntent(R.id.widget_root, openClockIntent(context));
        return views;
    }

    /** Opens the alarm list of the default Clock app. */
    private static PendingIntent openClockIntent(Context context) {
        Intent intent = new Intent(AlarmClock.ACTION_SHOW_ALARMS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent midnightIntent(Context context) {
        Intent intent = new Intent(context, NextAlarmWidget.class).setAction(ACTION_MIDNIGHT_REFRESH);
        return PendingIntent.getBroadcast(context, 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Inexact alarm (no permission required) just after midnight. */
    private static void scheduleMidnightRefresh(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        Calendar midnight = Calendar.getInstance();
        midnight.add(Calendar.DAY_OF_YEAR, 1);
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 5);
        midnight.set(Calendar.MILLISECOND, 0);
        am.setWindow(AlarmManager.RTC, midnight.getTimeInMillis(),
                10 * 60 * 1000L, midnightIntent(context));
    }
}
