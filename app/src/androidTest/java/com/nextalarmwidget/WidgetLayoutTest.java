package com.nextalarmwidget;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.Configuration;
import android.text.Layout;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Renders the real widget layout at 1x1 sizes in every supported locale and checks
 * that the time and day labels are never truncated (e.g. "09:0" instead of "09:00").
 */
@RunWith(AndroidJUnit4.class)
public class WidgetLayoutTest {

    private static final String[] LOCALES =
            {"en-US", "fr-FR", "de-DE", "es-ES", "it-IT", "pt-PT", "pt-BR", "nl-NL", "pl-PL"};

    /** Widget sizes in dp: small and typical 1x1 cells, plus a wider resize. */
    private static final int[][] SIZES_DP = {{50, 50}, {57, 57}, {73, 80}, {110, 57}};

    /** Hours and minutes always shown in full, e.g. "09:00", "9:00 AM", "9.00". */
    private static final Pattern FULL_TIME = Pattern.compile(".*\\d{1,2}[:.h]\\d{2}.*");

    private final Context baseContext =
            InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void timeAlwaysHasTwoDigitMinutes() {
        for (String tag : LOCALES) {
            Context context = localized(tag);
            for (boolean is24Hour : new boolean[]{true, false}) {
                for (long alarm : alarms()) {
                    String time = AlarmFormat.time(context, alarm, is24Hour);
                    assertTrue(tag + " 24h=" + is24Hour + ": \"" + time + "\"",
                            FULL_TIME.matcher(time).matches());
                }
            }
        }
    }

    /** Problems found by the current test, reported together at the end. */
    private final List<String> failures = new ArrayList<>();

    @Test
    public void textIsNeverTruncated() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            long now = System.currentTimeMillis();
            for (String tag : LOCALES) {
                Context context = localized(tag);
                for (boolean is24Hour : new boolean[]{true, false}) {
                    for (int[] size : SIZES_DP) {
                        String where = tag + " 24h=" + is24Hour + " " + size[0] + "x" + size[1] + "dp";
                        for (long alarm : alarms()) {
                            checkRendering(context, alarm, now, is24Hour, size, where);
                        }
                        checkRendering(context, null, now, is24Hour, size, where + " no-alarm");
                    }
                }
            }
        });
        assertTrue(failures.size() + " truncated label(s):\n" + String.join("\n", failures),
                failures.isEmpty());
    }

    private void checkRendering(Context context, Long alarm, long now, boolean is24Hour,
                                int[] sizeDp, String where) {
        RemoteViews views = NextAlarmWidget.buildViews(context, alarm, now, is24Hour);
        View root = views.apply(context, new FrameLayout(context));
        int width = dp(context, sizeDp[0]);
        int height = dp(context, sizeDp[1]);
        for (int pass = 0; pass < 2; pass++) { // second pass picks up the auto-sized text
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
        }
        assertFits(root.findViewById(R.id.alarm_time), where + " time");
        assertFits(root.findViewById(R.id.alarm_day), where + " day");
    }

    private void assertFits(TextView view, String where) {
        CharSequence text = view.getText();
        Layout layout = view.getLayout();
        if (text.length() == 0) return;
        if (layout == null) {
            failures.add(where + ": no layout");
            return;
        }
        String msg = where + ": \"" + text + "\" at " + view.getTextSize() + "px";

        if (layout.getLineEnd(0) != text.length()) {
            failures.add(msg + " is cut after \"" + text.subSequence(0, layout.getLineEnd(0)) + "\"");
        }
        int availableWidth = view.getWidth()
                - view.getCompoundPaddingLeft() - view.getCompoundPaddingRight();
        if (layout.getLineWidth(0) > availableWidth + 1) {
            failures.add(msg + " is wider than " + availableWidth + "px");
        }
        int availableHeight = view.getHeight()
                - view.getCompoundPaddingTop() - view.getCompoundPaddingBottom();
        if (layout.getHeight() > availableHeight + 1) {
            failures.add(msg + " is taller than " + availableHeight + "px");
        }
    }

    /** Alarms covering today, tomorrow, this week, later, and wide times like 12:59 / 23:59. */
    private static long[] alarms() {
        return new long[]{
                at(0, 9, 0), at(1, 23, 59), at(1, 12, 59), at(3, 10, 10), at(20, 8, 0)};
    }

    private static long at(int daysFromNow, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, daysFromNow);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private Context localized(String tag) {
        Configuration config = new Configuration(baseContext.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag(tag));
        return baseContext.createConfigurationContext(config);
    }

    private static int dp(Context context, int dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics()));
    }
}
