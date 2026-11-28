package com.nextalarmwidget;

import static org.junit.Assert.assertEquals;

import com.nextalarmwidget.AlarmFormat.DayKind;

import org.junit.Test;

import java.time.LocalDate;

public class AlarmFormatTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Test
    public void dayKind() {
        assertEquals(DayKind.TODAY, AlarmFormat.dayKind(TODAY, TODAY));
        assertEquals(DayKind.TOMORROW, AlarmFormat.dayKind(TODAY, TODAY.plusDays(1)));
        assertEquals(DayKind.THIS_WEEK, AlarmFormat.dayKind(TODAY, TODAY.plusDays(2)));
        assertEquals(DayKind.THIS_WEEK, AlarmFormat.dayKind(TODAY, TODAY.plusDays(6)));
        assertEquals(DayKind.LATER, AlarmFormat.dayKind(TODAY, TODAY.plusDays(7)));
    }

    @Test
    public void dayKind_acrossYearBoundary() {
        assertEquals(DayKind.TOMORROW, AlarmFormat.dayKind(TODAY, LocalDate.of(2027, 1, 1)));
    }
}
