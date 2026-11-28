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
import java.util.Locale;

/**
 * Widget affichant le prochain réveil programmé (AlarmManager#getNextAlarmClock).
 * Un appui ouvre la liste des alarmes de l'application Horloge par défaut.
 */
public class NextAlarmWidget extends AppWidgetProvider {

    /** Diffusion interne : rafraîchissement à minuit pour « Aujourd'hui » / « Demain ». */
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
            return; // déjà géré par onUpdate()
        }
        refreshAll(context);
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(midnightIntent(context));
    }

    /** Met à jour toutes les instances du widget. */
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
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_next_alarm);

        AlarmManager am = context.getSystemService(AlarmManager.class);
        AlarmManager.AlarmClockInfo next = am != null ? am.getNextAlarmClock() : null;

        if (next == null) {
            views.setTextViewText(R.id.alarm_time, context.getString(R.string.no_alarm));
            views.setTextViewText(R.id.alarm_day, context.getString(R.string.no_alarm_hint));
        } else {
            Calendar alarm = Calendar.getInstance();
            alarm.setTimeInMillis(next.getTriggerTime());
            views.setTextViewText(R.id.alarm_time,
                    DateFormat.getTimeFormat(context).format(alarm.getTime()));
            views.setTextViewText(R.id.alarm_day, dayLabel(context, alarm));
        }

        views.setOnClickPendingIntent(R.id.widget_root, openClockIntent(context));
        return views;
    }

    /** « Aujourd'hui », « Demain », ou « lun. 30 nov. ». */
    private static String dayLabel(Context context, Calendar alarm) {
        Calendar today = Calendar.getInstance();
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);

        if (sameDay(alarm, today)) return context.getString(R.string.today);
        if (sameDay(alarm, tomorrow)) return context.getString(R.string.tomorrow);

        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        String pattern = DateFormat.getBestDateTimePattern(locale, "EEEdMMM");
        return DateFormat.format(pattern, alarm).toString();
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    /** Ouvre l'écran des alarmes de l'application Horloge par défaut. */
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

    /** Alarme inexacte (aucune permission requise) juste après minuit. */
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
