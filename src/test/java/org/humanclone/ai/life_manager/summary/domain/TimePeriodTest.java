package org.humanclone.ai.life_manager.summary.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class TimePeriodTest {

    private static final LocalTime START_OF_DAY = LocalTime.of(0, 0, 0);
    private static final LocalTime END_OF_DAY = LocalTime.of(23, 59, 59);

    // Fixed clock: Wednesday, 2025-07-16 at 14:30:00 UTC
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2025-07-16T14:30:00Z"), ZoneOffset.UTC);

    @Test
    void today_returnsCurrentUtcDayBoundaries() {
        TimePeriod period = TimePeriod.today(FIXED_CLOCK);

        assertEquals(LocalDateTime.of(2025, 7, 16, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 7, 16, 23, 59, 59), period.getEnd());
    }

    @Test
    void thisWeek_returnsMondayToSundayBoundaries() {
        // 2025-07-16 is a Wednesday
        TimePeriod period = TimePeriod.thisWeek(FIXED_CLOCK);

        // Monday = 2025-07-14
        assertEquals(LocalDateTime.of(2025, 7, 14, 0, 0, 0), period.getStart());
        assertEquals(DayOfWeek.MONDAY, period.getStart().getDayOfWeek());
        // Sunday = 2025-07-20
        assertEquals(LocalDateTime.of(2025, 7, 20, 23, 59, 59), period.getEnd());
        assertEquals(DayOfWeek.SUNDAY, period.getEnd().getDayOfWeek());
    }

    @Test
    void thisWeek_onMonday_returnsSameWeek() {
        // 2025-07-14 is a Monday
        Clock mondayClock = Clock.fixed(
                Instant.parse("2025-07-14T10:00:00Z"), ZoneOffset.UTC);
        TimePeriod period = TimePeriod.thisWeek(mondayClock);

        assertEquals(LocalDateTime.of(2025, 7, 14, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 7, 20, 23, 59, 59), period.getEnd());
    }

    @Test
    void thisWeek_onSunday_returnsSameWeek() {
        // 2025-07-20 is a Sunday
        Clock sundayClock = Clock.fixed(
                Instant.parse("2025-07-20T10:00:00Z"), ZoneOffset.UTC);
        TimePeriod period = TimePeriod.thisWeek(sundayClock);

        assertEquals(LocalDateTime.of(2025, 7, 14, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 7, 20, 23, 59, 59), period.getEnd());
    }

    @Test
    void thisMonth_returnsFirstToLastDayBoundaries() {
        // July 2025 has 31 days
        TimePeriod period = TimePeriod.thisMonth(FIXED_CLOCK);

        assertEquals(LocalDateTime.of(2025, 7, 1, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 7, 31, 23, 59, 59), period.getEnd());
    }

    @Test
    void thisMonth_february_handlesShortMonth() {
        // February 2025 has 28 days (non-leap year)
        Clock febClock = Clock.fixed(
                Instant.parse("2025-02-15T10:00:00Z"), ZoneOffset.UTC);
        TimePeriod period = TimePeriod.thisMonth(febClock);

        assertEquals(LocalDateTime.of(2025, 2, 1, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 2, 28, 23, 59, 59), period.getEnd());
    }

    @Test
    void thisMonth_februaryLeapYear_handles29Days() {
        // February 2024 has 29 days (leap year)
        Clock febLeapClock = Clock.fixed(
                Instant.parse("2024-02-15T10:00:00Z"), ZoneOffset.UTC);
        TimePeriod period = TimePeriod.thisMonth(febLeapClock);

        assertEquals(LocalDateTime.of(2024, 2, 1, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2024, 2, 29, 23, 59, 59), period.getEnd());
    }

    @Test
    void custom_validRange_returnsCorrectBoundaries() {
        LocalDate start = LocalDate.of(2025, 3, 10);
        LocalDate end = LocalDate.of(2025, 3, 20);

        TimePeriod period = TimePeriod.custom(start, end);

        assertEquals(LocalDateTime.of(2025, 3, 10, 0, 0, 0), period.getStart());
        assertEquals(LocalDateTime.of(2025, 3, 20, 23, 59, 59), period.getEnd());
    }

    @Test
    void custom_sameDay_returnsFullDayBoundaries() {
        LocalDate date = LocalDate.of(2025, 5, 1);

        TimePeriod period = TimePeriod.custom(date, date);

        assertEquals(date.atTime(START_OF_DAY), period.getStart());
        assertEquals(date.atTime(END_OF_DAY), period.getEnd());
    }

    @Test
    void custom_startAfterEnd_throwsIllegalArgumentException() {
        LocalDate start = LocalDate.of(2025, 6, 15);
        LocalDate end = LocalDate.of(2025, 6, 10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> TimePeriod.custom(start, end));
        assertTrue(ex.getMessage().contains("Start date must be before or equal to end date"));
    }

    @Test
    void fromPeriodString_today_delegatesToToday() {
        TimePeriod period = TimePeriod.fromPeriodString("today", FIXED_CLOCK);
        TimePeriod expected = TimePeriod.today(FIXED_CLOCK);

        assertEquals(expected, period);
    }

    @Test
    void fromPeriodString_thisWeek_delegatesToThisWeek() {
        TimePeriod period = TimePeriod.fromPeriodString("this_week", FIXED_CLOCK);
        TimePeriod expected = TimePeriod.thisWeek(FIXED_CLOCK);

        assertEquals(expected, period);
    }

    @Test
    void fromPeriodString_thisMonth_delegatesToThisMonth() {
        TimePeriod period = TimePeriod.fromPeriodString("this_month", FIXED_CLOCK);
        TimePeriod expected = TimePeriod.thisMonth(FIXED_CLOCK);

        assertEquals(expected, period);
    }

    @Test
    void fromPeriodString_unrecognized_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> TimePeriod.fromPeriodString("yesterday"));
        assertTrue(ex.getMessage().contains("Invalid period"));
        assertTrue(ex.getMessage().contains("today, this_week, this_month"));
    }

    @Test
    void fromPeriodString_null_throwsException() {
        assertThrows(NullPointerException.class,
                () -> TimePeriod.fromPeriodString(null));
    }

    @Test
    void equals_sameValues_areEqual() {
        TimePeriod a = TimePeriod.today(FIXED_CLOCK);
        TimePeriod b = TimePeriod.today(FIXED_CLOCK);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentValues_areNotEqual() {
        TimePeriod today = TimePeriod.today(FIXED_CLOCK);
        TimePeriod week = TimePeriod.thisWeek(FIXED_CLOCK);

        assertNotEquals(today, week);
    }

    @Test
    void toString_containsStartAndEnd() {
        TimePeriod period = TimePeriod.today(FIXED_CLOCK);
        String str = period.toString();

        assertTrue(str.contains("2025-07-16"));
        assertTrue(str.contains("TimePeriod"));
    }
}
