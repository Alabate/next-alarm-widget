package com.nextalarmwidget;

import android.content.Context;
import android.text.format.DateFormat;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Locale;

/** Formats the alarm time and day label shown by the widget. */
final class AlarmFormat {

    /** How far away the alarm day is, which decides the label format. */
    enum DayKind { TODAY, TOMORROW, THIS_WEEK, LATER }

    private AlarmFormat() {}

    /** Pure date logic, unit-tested on the JVM. */
    static DayKind dayKind(LocalDate today, LocalDate alarmDay) {
        long days = ChronoUnit.DAYS.between(today, alarmDay);
        if (days <= 0) return DayKind.TODAY;
        if (days == 1) return DayKind.TOMORROW;
        if (days < 7) return DayKind.THIS_WEEK;
        return DayKind.LATER;
    }

    /** Localized time ("09:00", "9:00 AM"…) following the given 12/24-hour setting. */
    static String time(Context context, long triggerTime, boolean is24Hour) {
        String pattern = DateFormat.getBestDateTimePattern(locale(context), is24Hour ? "Hm" : "hm");
        return DateFormat.format(pattern, calendar(triggerTime)).toString();
    }

    /** "Today", "Tomorrow", a short weekday ("Mon") within a week, else a short date ("Nov 30"). */
    static String day(Context context, long triggerTime, long now) {
        Calendar alarm = calendar(triggerTime);
        LocalDate alarmDay = LocalDate.of(alarm.get(Calendar.YEAR),
                alarm.get(Calendar.MONTH) + 1, alarm.get(Calendar.DAY_OF_MONTH));
        Calendar current = calendar(now);
        LocalDate today = LocalDate.of(current.get(Calendar.YEAR),
                current.get(Calendar.MONTH) + 1, current.get(Calendar.DAY_OF_MONTH));

        switch (dayKind(today, alarmDay)) {
            case TODAY:
                return context.getString(R.string.today);
            case TOMORROW:
                return context.getString(R.string.tomorrow);
            case THIS_WEEK:
                return DateFormat.format(
                        DateFormat.getBestDateTimePattern(locale(context), "EEE"), alarm).toString();
            default:
                return DateFormat.format(
                        DateFormat.getBestDateTimePattern(locale(context), "dMMM"), alarm).toString();
        }
    }

    private static Calendar calendar(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return c;
    }

    private static Locale locale(Context context) {
        return context.getResources().getConfiguration().getLocales().get(0);
    }
}
